package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.EntityTracker;
import dev.vorklag.util.Projection;
import dev.vorklag.util.VisualUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** A stick-figure skeleton through walls (built from body yaw, a fixed pose). */
public class SkeletonESP extends Module {
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", false));
    public final Setting.Num range = add(new Setting.Num("Range", 60, 10, 150, 5));
    public final Setting.Num thickness = add(new Setting.Num("Thickness", 1, 1, 3, 1));

    public SkeletonESP() {
        super("Skeleton ESP", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        for (LivingEntity e : VisualUtil.living(pr, true, mobs.value, false, range.value)) {
            Vec3d b = EntityTracker.lerp(e, pr.partial);
            double yaw = Math.toRadians(e.getBodyYaw());
            double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
            double k = e.getHeight() / 1.8 * (e.isSneaking() ? 0.88 : 1.0);
            Vec3d head = b.add(0, 1.62 * k, 0), neck = b.add(0, 1.45 * k, 0), pelvis = b.add(0, 0.95 * k, 0);
            Vec3d sl = j(b, rx, rz, -0.3, 1.4 * k), sr = j(b, rx, rz, 0.3, 1.4 * k);
            Vec3d hl = j(b, rx, rz, -0.3, 0.75 * k), hr = j(b, rx, rz, 0.3, 0.75 * k);
            Vec3d pl = j(b, rx, rz, -0.12, 0.95 * k), pr2 = j(b, rx, rz, 0.12, 0.95 * k);
            Vec3d fl = j(b, rx, rz, -0.12, 0), fr = j(b, rx, rz, 0.12, 0);
            int c = VisualUtil.color(e), t = thickness.i();
            pr.line3(ctx, head, neck, c, t);
            pr.line3(ctx, neck, pelvis, c, t);
            pr.line3(ctx, sl, sr, c, t);
            pr.line3(ctx, sl, hl, c, t);
            pr.line3(ctx, sr, hr, c, t);
            pr.line3(ctx, pl, pr2, c, t);
            pr.line3(ctx, pl, fl, c, t);
            pr.line3(ctx, pr2, fr, c, t);
        }
    }

    private static Vec3d j(Vec3d base, double rx, double rz, double side, double up) {
        return base.add(rx * side, up, rz * side);
    }
}
