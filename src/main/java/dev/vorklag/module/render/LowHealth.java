package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Projection;
import net.minecraft.client.gui.DrawContext;

/** A pulsing red edge of the screen when your health is low. */
public class LowHealth extends Module {
    public final Setting.Num health = add(new Setting.Num("Health", 6, 2, 12, 1));
    public final Setting.Num strength = add(new Setting.Num("Strength", 1.0, 0.3, 2.0, 0.1));

    public LowHealth() {
        super("Low Health Warning", Category.RENDER);
        screenOverlay = true;
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        if (mc.player == null || mc.player.getHealth() > health.value || !mc.player.isAlive()) return;
        double pulse = 0.55 + 0.45 * Math.sin(System.currentTimeMillis() / 160.0);
        double need = 1.0 - mc.player.getHealth() / (health.value + 1.0);
        int base = (int) Math.min(200, 70 * strength.value * pulse * (0.6 + need));
        int w = pr.w, h = pr.h, steps = 12, th = Math.max(4, Math.min(w, h) / 22);
        for (int i = 0; i < steps; i++) {
            int a = base * (steps - i) / steps;
            int col = (a << 24) | 0xE02020;
            int o = i * th / 3;
            ctx.fill(0, o, w, o + th / 3 + 1, col);
            ctx.fill(0, h - o - th / 3 - 1, w, h - o, col);
            ctx.fill(o, 0, o + th / 3 + 1, h, col);
            ctx.fill(w - o - th / 3 - 1, 0, w - o, h, col);
        }
    }
}
