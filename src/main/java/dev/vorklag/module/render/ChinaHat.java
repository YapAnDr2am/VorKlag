package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.EntityTracker;
import dev.vorklag.util.Projection;
import dev.vorklag.util.VisualUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** A glowing cone hat above other players' heads. */
public class ChinaHat extends Module {
    public final Setting.Num radius = add(new Setting.Num("Radius", 0.55, 0.3, 0.9, 0.05));
    public final Setting.Num height = add(new Setting.Num("Height", 0.35, 0.15, 0.7, 0.05));
    public final Setting.Num segments = add(new Setting.Num("Segments", 14, 8, 24, 2));
    public final Setting.Num range = add(new Setting.Num("Range", 40, 10, 100, 5));

    public ChinaHat() {
        super("China Hat", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        float t = (System.currentTimeMillis() % 4000L) / 4000f;
        int n = segments.i();
        for (LivingEntity e : VisualUtil.living(pr, true, false, false, range.value)) {
            Vec3d base = EntityTracker.lerp(e, pr.partial).add(0, e.getHeight() + 0.03, 0);
            Vec3d apex = base.add(0, height.value, 0);
            Vec3d prev = null;
            for (int i = 0; i <= n; i++) {
                double a = i * Math.PI * 2.0 / n;
                Vec3d p = base.add(Math.cos(a) * radius.value, 0, Math.sin(a) * radius.value);
                int col = Colors.gradient(t + i / (float) n);
                if (prev != null) pr.line3(ctx, prev, p, col, 1);
                if (i % 2 == 0) pr.line3(ctx, apex, p, Colors.mulAlpha(col, 0.8f), 1);
                prev = p;
            }
        }
    }
}
