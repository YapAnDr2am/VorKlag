package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Projection;
import net.minecraft.client.gui.DrawContext;

/** Replaces the vanilla crosshair with a static custom one. */
public class Crosshair extends Module {
    public static Crosshair INSTANCE;
    public final Setting.Mode style = add(new Setting.Mode("Style", 0, "Cross", "Dot", "Circle", "Cross + Dot"));
    public final Setting.Mode color = add(new Setting.Mode("Color", 0, "Theme", "White", "Red", "Green"));
    public final Setting.Num size = add(new Setting.Num("Size", 5, 2, 14, 1));
    public final Setting.Num gap = add(new Setting.Num("Gap", 3, 0, 10, 1));
    public final Setting.Num thickness = add(new Setting.Num("Thickness", 1, 1, 3, 1));
    public final Setting.Bool outline = add(new Setting.Bool("Outline", true));

    public Crosshair() {
        super("Crosshair", Category.RENDER);
        INSTANCE = this;
        screenOverlay = true;
    }

    public static boolean hideVanilla() {
        return INSTANCE != null && INSTANCE.enabled;
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        if (mc.currentScreen != null) return;
        float cx = pr.w / 2f, cy = pr.h / 2f;
        int col = switch (color.index) {
            case 1 -> 0xFFFFFFFF;
            case 2 -> 0xFFFF4D4D;
            case 3 -> 0xFF4DFF88;
            default -> Colors.accent();
        };
        int th = thickness.i();
        float s = size.f(), g = gap.f();
        boolean cross = style.index == 0 || style.index == 3;
        boolean dot = style.index == 1 || style.index == 3;
        if (cross) {
            float[][] seg = {{cx - g - s, cy, cx - g, cy}, {cx + g, cy, cx + g + s, cy}, {cx, cy - g - s, cx, cy - g}, {cx, cy + g, cx, cy + g + s}};
            if (outline.value) for (float[] q : seg) Gfx.line(ctx, q[0], q[1], q[2], q[3], 0xAA000000, th + 2);
            for (float[] q : seg) Gfx.line(ctx, q[0], q[1], q[2], q[3], col, th);
        }
        if (dot) {
            int x = Math.round(cx), y = Math.round(cy);
            if (outline.value) ctx.fill(x - th - 1, y - th - 1, x + th + 1, y + th + 1, 0xAA000000);
            ctx.fill(x - th + 1, y - th + 1, x + th, y + th, col);
        }
        if (style.index == 2) {
            float r = g + s;
            int n = 20;
            for (int i = 0; i < n; i++) {
                double a1 = i * Math.PI * 2 / n, a2 = (i + 1) * Math.PI * 2 / n;
                float x1 = cx + (float) Math.cos(a1) * r, y1 = cy + (float) Math.sin(a1) * r;
                float x2 = cx + (float) Math.cos(a2) * r, y2 = cy + (float) Math.sin(a2) * r;
                if (outline.value) Gfx.line(ctx, x1, y1, x2, y2, 0xAA000000, th + 2);
                Gfx.line(ctx, x1, y1, x2, y2, col, th);
            }
        }
    }
}
