package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.RotationManager;
import dev.vorklag.util.Targets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** While a bow is drawn: aims with gravity drop and target movement taken into account. */
public class BowAimbot extends Module {
    public final Setting.Num range = add(new Setting.Num("Range", 40, 10, 80, 1));
    public final Setting.Num fov = add(new Setting.Num("FOV", 120, 20, 360, 5));
    public final Setting.Bool predict = add(new Setting.Bool("Predict Movement", true));
    public final Setting.Bool silent = add(new Setting.Bool("Silent", true));
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", true));

    private final Map<Integer, Vec3d> last = new HashMap<>();
    private final Map<Integer, Vec3d> vel = new HashMap<>();
    private boolean active;

    public BowAimbot() {
        super("BowAimbot", Category.COMBAT);
    }

    @Override
    public void onDisable() {
        if (active) RotationManager.reset();
        active = false;
        last.clear();
        vel.clear();
    }

    private static double simulate(double angle, double speed, double hd) {
        double h = 0, y = 0, vh = speed * Math.cos(angle), vy = speed * Math.sin(angle);
        for (int i = 0; i < 160; i++) {
            double nh = h + vh, ny = y + vy;
            if (nh >= hd && nh > h) {
                double f = (hd - h) / (nh - h);
                return y + (ny - y) * f;
            }
            h = nh;
            y = ny;
            vh *= 0.99;
            vy *= 0.99;
            vy -= 0.05;
        }
        return -1000.0;
    }

    private static float solvePitch(double speed, double hd, double dy) {
        double lo = -1.45, hi = 1.45;
        for (int i = 0; i < 26; i++) {
            double mid = (lo + hi) / 2.0;
            if (simulate(mid, speed, hd) < dy) lo = mid;
            else hi = mid;
        }
        return (float) -Math.toDegrees((lo + hi) / 2.0);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;

        // track entity movement every tick (client side positions of other entities)
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity) || e == p) continue;
            Vec3d now = new Vec3d(e.getX(), e.getY(), e.getZ());
            Vec3d old = last.put(e.getId(), now);
            if (old != null) vel.put(e.getId(), now.subtract(old));
        }

        AttackAura aa = AttackAura.INSTANCE;
        if (aa != null && aa.enabled && aa.target != null) return;
        if (!(p.isUsingItem() && p.getActiveItem().isOf(Items.BOW))) {
            if (active) {
                active = false;
                RotationManager.reset();
            }
            return;
        }
        float power = BowItem.getPullProgress(p.getItemUseTime());
        if (power < 0.12f) return;
        double speed = power * 3.0;

        Vec3d eye = p.getEyePos();
        Vec3d look = Vec3d.fromPolar(p.getPitch(), p.getYaw());
        LivingEntity best = null;
        double bestAng = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == p || !le.isAlive() || e instanceof ArmorStandEntity) continue;
            if (!Targets.type(le, players.value, mobs.value, false) || !Targets.allowed(le)) continue;
            Vec3d c = le.getBoundingBox().getCenter();
            if (eye.distanceTo(c) > range.value || !p.canSee(le)) continue;
            double ang = Math.toDegrees(Math.acos(MathHelper.clamp(look.dotProduct(c.subtract(eye).normalize()), -1.0, 1.0)));
            if (fov.value < 360 && ang > fov.value / 2.0) continue;
            if (ang < bestAng) {
                bestAng = ang;
                best = le;
            }
        }
        if (best == null) return;

        Box b = best.getBoundingBox();
        Vec3d tp = new Vec3d(b.getCenter().x, b.minY + b.getLengthY() * 0.55, b.getCenter().z);
        if (predict.value) {
            Vec3d v = vel.getOrDefault(best.getId(), Vec3d.ZERO);
            for (int i = 0; i < 3; i++) {
                double t = eye.distanceTo(tp) / Math.max(0.5, speed);
                tp = new Vec3d(b.getCenter().x, b.minY + b.getLengthY() * 0.55, b.getCenter().z).add(v.multiply(t));
            }
        }
        double dx = tp.x - eye.x, dz = tp.z - eye.z, hd = Math.sqrt(dx * dx + dz * dz), dy = tp.y - eye.y;
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = MathHelper.clamp(solvePitch(speed, hd, dy), -90f, 90f);

        if (silent.value) {
            if (!RotationManager.silentActive) {
                RotationManager.silentActive = true;
                RotationManager.fakeYaw = p.getYaw();
                RotationManager.fakePitch = p.getPitch();
            }
            RotationManager.fakeYaw = yaw;
            RotationManager.fakePitch = pitch;
            active = true;
        } else {
            p.setYaw(yaw);
            p.setPitch(pitch);
        }
    }
}
