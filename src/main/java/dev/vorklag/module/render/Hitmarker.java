package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Projection;
import net.minecraft.client.gui.DrawContext;

/** Four little ticks around the crosshair when you damage something. */
public class Hitmarker extends Module {
    private static long lastHit;
    public static Hitmarker INSTANCE;
    public final Setting.Num size = add(new Setting.Num("Size", 6, 3, 14, 1));

    public Hitmarker() {
        super("Hitmarker", Category.RENDER);
        INSTANCE = this;
        screenOverlay = true;
    }

    public static void onHit() {
        lastHit = System.currentTimeMillis();
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        long age = System.currentTimeMillis() - lastHit;
        if (age > 300) return;
        float f = 1f - age / 300f;
        int a = (int) (255 * f);
        int col = (a << 24) | 0xFFFFFF;
        float cx = pr.w / 2f, cy = pr.h / 2f, g = 4 + (1f - f) * 3f, s = size.f();
        Gfx.line(ctx, cx - g, cy - g, cx - g - s, cy - g - s, col, 2);
        Gfx.line(ctx, cx + g, cy - g, cx + g + s, cy - g - s, col, 2);
        Gfx.line(ctx, cx - g, cy + g, cx - g - s, cy + g + s, col, 2);
        Gfx.line(ctx, cx + g, cy + g, cx + g + s, cy + g + s, col, 2);
    }
}
