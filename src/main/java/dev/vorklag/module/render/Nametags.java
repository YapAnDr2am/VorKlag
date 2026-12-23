package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.EntityTracker;
import dev.vorklag.util.Fonts;
import dev.vorklag.util.Projection;
import dev.vorklag.util.VisualUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** Name, health and distance above every entity. */
public class Nametags extends Module {
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", false));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    public final Setting.Bool distance = add(new Setting.Bool("Distance", true));
    public final Setting.Num range = add(new Setting.Num("Range", 64, 10, 200, 5));

    public Nametags() {
        super("Nametags", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        TextRenderer tr = mc.textRenderer;
        float[] o = new float[2];
        for (LivingEntity e : VisualUtil.living(pr, players.value, mobs.value, animals.value, range.value)) {
            Vec3d lp = EntityTracker.lerp(e, pr.partial);
            if (!pr.project(lp.add(0, e.getHeight() + 0.35, 0), o)) continue;
            float hp = e.getHealth() + e.getAbsorptionAmount();
            String text = e.getName().getString() + "  " + String.format("%.1f", hp)
                    + (distance.value ? "  " + (int) lp.distanceTo(pr.cam) + "m" : "");
            int w = Fonts.width(tr, text);
            int x = Math.round(o[0]) - w / 2, y = Math.round(o[1]) - 12;
            Gfx.round(ctx, x - 4, y - 2, w + 8, 14, 3, Colors.bg(205));
            float frac = Math.max(0f, Math.min(1f, e.getHealth() / Math.max(1f, e.getMaxHealth())));
            ctx.fill(x - 4, y + 11, x - 4 + Math.round((w + 8) * frac), y + 12, VisualUtil.hpColor(frac));
            Gfx.text(ctx, tr, text, x, y, VisualUtil.color(e));
        }
    }
}
