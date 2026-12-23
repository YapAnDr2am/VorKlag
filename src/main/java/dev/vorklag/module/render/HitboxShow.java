package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.EntityTracker;
import dev.vorklag.util.Projection;
import dev.vorklag.util.VisualUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Real hitboxes of every entity, plus the eye line and where the head is looking. */
public class HitboxShow extends Module {
    public final Setting.Num range = add(new Setting.Num("Range", 40, 8, 100, 4));

    public HitboxShow() {
        super("Hitbox Show", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        for (LivingEntity e : VisualUtil.living(pr, true, true, true, range.value)) {
            Box b = VisualUtil.box(pr, e);
            pr.box3(ctx, b, 0xFFFFFFFF, 1);
            double ey = b.minY + e.getStandingEyeHeight();
            Vec3d a = new Vec3d(b.minX, ey, b.minZ), c = new Vec3d(b.maxX, ey, b.minZ), d = new Vec3d(b.maxX, ey, b.maxZ), f = new Vec3d(b.minX, ey, b.maxZ);
            pr.line3(ctx, a, c, 0xFFFF4D4D, 1);
            pr.line3(ctx, c, d, 0xFFFF4D4D, 1);
            pr.line3(ctx, d, f, 0xFFFF4D4D, 1);
            pr.line3(ctx, f, a, 0xFFFF4D4D, 1);
            Vec3d eye = new Vec3d(EntityTracker.lerp(e, pr.partial).x, ey, EntityTracker.lerp(e, pr.partial).z);
            pr.line3(ctx, eye, eye.add(Vec3d.fromPolar(e.getPitch(), e.getHeadYaw()).multiply(2.0)), 0xFF4DA3FF, 2);
        }
    }
}
