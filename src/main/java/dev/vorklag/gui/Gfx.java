package dev.vorklag.gui;

import dev.vorklag.hud.HudElement;
import dev.vorklag.module.client.ClientSettings;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Fonts;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class Gfx {
    private Gfx() {
    }

    public static void text(DrawContext ctx, TextRenderer tr, String s, int x, int y, int color) {
        ctx.drawText(tr, Fonts.of(s), x, y, color, true);
    }

    public static void textRight(DrawContext ctx, TextRenderer tr, String s, int right, int y, int color) {
        ctx.drawText(tr, Fonts.of(s), right - Fonts.width(tr, s), y, color, true);
    }

    public static void textCenter(DrawContext ctx, TextRenderer tr, String s, int cx, int y, int color) {
        ctx.drawText(tr, Fonts.of(s), cx - Fonts.width(tr, s) / 2, y, color, true);
    }

    public static int gradientText(DrawContext ctx, TextRenderer tr, String s, int x, int y, float phase, float step) {
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String c = String.valueOf(s.charAt(i));
            ctx.drawText(tr, Fonts.of(c), cx, y, Colors.gradient(phase + i * step), true);
            cx += Fonts.width(tr, c);
        }
        return cx - x;
    }

    /** Push a translate+scale transform. NOTE: 1.21.6+ DrawContext uses a 2D matrix stack. */
    public static void push(DrawContext ctx, float x, float y, float s) {
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(x, y);
        m.scale(s, s);
    }

    public static void pop(DrawContext ctx) {
        ctx.getMatrices().popMatrix();
    }

    public static void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        ctx.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            ctx.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
    }

    public static void border(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    /** Horizontal theme gradient strip. */
    public static void hgrad(DrawContext ctx, int x, int y, int w, int h, float phase, float span, int alpha) {
        if (ClientSettings.low()) {
            ctx.fill(x, y, x + w, y + h, Colors.alpha(Colors.accent(), alpha));
            return;
        }
        for (int i = 0; i < w; i += 2) {
            int e = Math.min(w, i + 2);
            ctx.fill(x + i, y, x + e, y + h, Colors.alpha(Colors.gradient(phase + (i / (float) w) * span), alpha));
        }
    }

    public static void accentLine(DrawContext ctx, int x, int y, int w, int h) {
        float t = (System.currentTimeMillis() % 5000L) / 5000f;
        hgrad(ctx, x, y, w, h, t, 0.5f, 255);
    }

    /** HUD panel honouring the element's background mode (0 solid, 1 gradient, 2 animated gradient). */
    public static void panel(DrawContext ctx, HudElement e, int x, int y, int w, int h) {
        round(ctx, x, y, w, h, 3, Colors.bg(e.bgAlpha));
        if (e.bgMode >= 1 && !ClientSettings.low()) {
            float shift = e.bgMode == 2 ? (System.currentTimeMillis() % 4000L) / 4000f : 0f;
            hgrad(ctx, x + 2, y + 1, w - 4, h - 2, shift, 0.5f, 48);
        }
    }
}
