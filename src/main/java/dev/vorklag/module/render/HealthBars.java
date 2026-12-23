package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Projection;
import dev.vorklag.util.VisualUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

/** A vertical health bar at the left edge of each entity. */
public class HealthBars extends Module {
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", true));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    public final Setting.Bool numbers = add(new Setting.Bool("Numbers", false));
    public final Setting.Num range = add(new Setting.Num("Range", 60, 10, 150, 5));

    public HealthBars() {
        super("Health Bars", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        for (LivingEntity e : VisualUtil.living(pr, players.value, mobs.value, animals.value, range.value)) {
            float[] r = pr.rect(VisualUtil.box(pr, e));
            if (r == null) continue;
            float frac = Math.max(0f, Math.min(1f, e.getHealth() / Math.max(1f, e.getMaxHealth())));
            int x = Math.round(r[0]) - 5, y1 = Math.round(r[1]), y2 = Math.round(r[3]);
            ctx.fill(x - 1, y1 - 1, x + 3, y2 + 1, 0xAA000000);
            int filled = Math.round((y2 - y1) * frac);
            ctx.fill(x, y2 - filled, x + 2, y2, VisualUtil.hpColor(frac));
            if (numbers.value) Gfx.text(ctx, mc.textRenderer, String.valueOf((int) Math.ceil(e.getHealth())), x - 10, y1, 0xFFFFFFFF);
        }
    }
}
