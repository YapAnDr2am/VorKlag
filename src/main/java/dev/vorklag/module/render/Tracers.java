package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.EntityTracker;
import dev.vorklag.util.Projection;
import dev.vorklag.util.VisualUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** Lines from the bottom of the screen (or the crosshair) to every entity. */
public class Tracers extends Module {
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", false));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    public final Setting.Mode from = add(new Setting.Mode("From", 0, "Bottom", "Crosshair"));
    public final Setting.Num range = add(new Setting.Num("Range", 80, 10, 200, 5));
    public final Setting.Num thickness = add(new Setting.Num("Thickness", 1, 1, 3, 1));

    public Tracers() {
        super("Tracers", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        float sx = pr.w / 2f, sy = from.index == 0 ? pr.h : pr.h / 2f;
        float[] o = new float[2];
        for (LivingEntity e : VisualUtil.living(pr, players.value, mobs.value, animals.value, range.value)) {
            Vec3d c = EntityTracker.lerp(e, pr.partial).add(0, e.getHeight() / 2.0, 0);
            if (!pr.project(c, o)) continue;
            Gfx.line(ctx, sx, sy, o[0], o[1], VisualUtil.color(e), thickness.i());
        }
    }
}
