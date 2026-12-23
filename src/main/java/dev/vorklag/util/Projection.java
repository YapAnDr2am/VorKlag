package dev.vorklag.util;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.render.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Our own world -> screen projection, so overlays do not depend on the (rewritten) world render events.
 * Coordinates are in scaled GUI pixels, the same space the HUD draws in.
 */
public final class Projection {
    private static final double NEAR = 0.05;

    public final Vec3d cam, fwd, right, up;
    public final double tanHalf, aspect;
    public final int w, h;
    public final float partial;
    public boolean firstPerson = true;

    private Projection(Vec3d cam, Vec3d fwd, Vec3d right, Vec3d up, double fov, int w, int h, float partial) {
        this.cam = cam;
        this.fwd = fwd;
        this.right = right;
        this.up = up;
        this.tanHalf = Math.tan(Math.toRadians(fov) / 2.0);
        this.aspect = w / (double) h;
        this.w = w;
        this.h = h;
        this.partial = partial;
    }

    public static Projection create(MinecraftClient mc, int w, int h, float partial) {
        if (mc.player == null || h <= 0) return null;
        Entity cam = mc.getCameraEntity();
        if (cam == null) cam = mc.player;
        Vec3d pos;
        float yaw, pitch;
        if (Freecam.active()) {
            pos = Freecam.pos(partial);
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
        } else {
            pos = EntityTracker.lerp(cam, partial).add(0, cam.getEyeY() - cam.getY(), 0);
            yaw = cam.getYaw();
            pitch = cam.getPitch();
        }
        double fov = mc.options.getFov().getValue();
        if (cam == mc.player) {
            var p = mc.player;
            double base = p.getAbilities().getWalkSpeed();
            double f = base > 0 ? (p.getAttributeValue(EntityAttributes.MOVEMENT_SPEED) / base + 1.0) / 2.0 : 1.0;
            if (p.isUsingItem() && p.getActiveItem().isOf(Items.BOW)) {
                double g = Math.min(p.getItemUseTime() / 20.0, 1.0);
                f *= 1.0 - g * g * 0.15;
            }
            f = 1.0 + (f - 1.0) * mc.options.getFovEffectScale().getValue();
            fov *= MathHelper.clamp(f, 0.1, 1.5);
        }
        Vec3d fwd = Vec3d.fromPolar(pitch, yaw);
        Vec3d right = Vec3d.fromPolar(0f, yaw + 90f);
        Vec3d up = right.crossProduct(fwd);
        Projection pr = new Projection(pos, fwd, right, up, fov, w, h, partial);
        pr.firstPerson = Freecam.active() || mc.options.getPerspective().isFirstPerson();
        return pr;
    }

    public boolean project(Vec3d p, float[] out) {
        Vec3d v = p.subtract(cam);
        double z = v.dotProduct(fwd);
        if (z < NEAR) return false;
        double x = v.dotProduct(right), y = v.dotProduct(up);
        out[0] = (float) (w * 0.5 + (x / z) / (tanHalf * aspect) * w * 0.5);
        out[1] = (float) (h * 0.5 - (y / z) / tanHalf * h * 0.5);
        return true;
    }

    /** Position on screen, or clamped to the screen border (pointing towards it) if it is off screen / behind. */
    public float[] edge(Vec3d p, int margin) {
        float[] o = new float[3];
        Vec3d v = p.subtract(cam);
        double z = v.dotProduct(fwd), x = v.dotProduct(right), y = v.dotProduct(up);
        boolean on = false;
        if (z >= NEAR) {
            o[0] = (float) (w * 0.5 + (x / z) / (tanHalf * aspect) * w * 0.5);
            o[1] = (float) (h * 0.5 - (y / z) / tanHalf * h * 0.5);
            on = o[0] >= margin && o[0] <= w - margin && o[1] >= margin && o[1] <= h - margin;
        }
        if (!on) {
            double dx = x, dy = -y;
            if (z < NEAR && Math.abs(dx) < 1e-6 && Math.abs(dy) < 1e-6) dx = 1;
            double len = Math.sqrt(dx * dx + dy * dy);
            dx /= len;
            dy /= len;
            double sx = (w * 0.5 - margin) / Math.max(1e-6, Math.abs(dx));
            double sy = (h * 0.5 - margin) / Math.max(1e-6, Math.abs(dy));
            double s = Math.min(sx, sy);
            o[0] = (float) (w * 0.5 + dx * s);
            o[1] = (float) (h * 0.5 + dy * s);
        }
        o[2] = on ? 1f : 0f;
        return o;
    }

    public double depth(Vec3d p) {
        return p.subtract(cam).dotProduct(fwd);
    }

    public void line3(DrawContext ctx, Vec3d a, Vec3d b, int color, int thick) {
        double za = a.subtract(cam).dotProduct(fwd), zb = b.subtract(cam).dotProduct(fwd);
        if (za < NEAR && zb < NEAR) return;
        if (za < NEAR) a = a.add(b.subtract(a).multiply((NEAR - za) / (zb - za)));
        else if (zb < NEAR) b = b.add(a.subtract(b).multiply((NEAR - zb) / (za - zb)));
        float[] pa = new float[2], pb = new float[2];
        if (project(a, pa) && project(b, pb)) Gfx.line(ctx, pa[0], pa[1], pb[0], pb[1], color, thick);
    }

    public void box3(DrawContext ctx, Box b, int color, int thick) {
        Vec3d[] c = corners(b);
        int[][] edges = {{0, 1}, {1, 3}, {3, 2}, {2, 0}, {4, 5}, {5, 7}, {7, 6}, {6, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        for (int[] e : edges) line3(ctx, c[e[0]], c[e[1]], color, thick);
    }

    private static Vec3d[] corners(Box b) {
        Vec3d[] c = new Vec3d[8];
        for (int i = 0; i < 8; i++) {
            c[i] = new Vec3d((i & 1) == 0 ? b.minX : b.maxX, (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ);
        }
        return c;
    }

    /** Screen bounding rectangle {minX, minY, maxX, maxY} of a box, or null if any corner is behind the camera. */
    public float[] rect(Box b) {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        float[] o = new float[2];
        for (Vec3d c : corners(b)) {
            if (!project(c, o)) return null;
            minX = Math.min(minX, o[0]);
            minY = Math.min(minY, o[1]);
            maxX = Math.max(maxX, o[0]);
            maxY = Math.max(maxY, o[1]);
        }
        if (maxX < -50 || minX > w + 50 || maxY < -50 || minY > h + 50) return null;
        return new float[]{minX, minY, maxX, maxY};
    }
}
