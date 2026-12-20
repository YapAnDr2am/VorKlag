package dev.vorklag.util;

public final class Colors {
    private Colors() {
    }

    public static int rgb(int r, int g, int b) {
        return 0xFF000000 | (r & 255) << 16 | (g & 255) << 8 | (b & 255);
    }

    public static int alpha(int color, int a) {
        return (Math.max(0, Math.min(255, a)) & 255) << 24 | (color & 0xFFFFFF);
    }

    public static int mulAlpha(int color, float f) {
        int a = (int) (((color >>> 24) & 255) * Math.max(0f, Math.min(1f, f)));
        return a << 24 | (color & 0xFFFFFF);
    }

    public static int lerp(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (((c1 >> 16) & 255) * (1 - t) + ((c2 >> 16) & 255) * t);
        int g = (int) (((c1 >> 8) & 255) * (1 - t) + ((c2 >> 8) & 255) * t);
        int b = (int) ((c1 & 255) * (1 - t) + (c2 & 255) * t);
        return rgb(r, g, b);
    }

    /** Theme gradient, loops smoothly. phase can be any float. */
    public static int gradient(float phase) {
        phase = phase - (float) Math.floor(phase);
        if (Theme.rainbow()) return hsb(phase, 0.65f, 1f);
        float t = phase < 0.5f ? phase * 2f : (1f - phase) * 2f;
        return lerp(0xFF000000 | Theme.a(), 0xFF000000 | Theme.b(), t);
    }

    public static int accent() {
        if (Theme.rainbow()) return gradient((System.currentTimeMillis() % 6000L) / 6000f);
        return 0xFF000000 | Theme.a();
    }

    /** Dark panel base tinted a little with the theme colour (opaque). */
    public static int base() {
        return lerp(0x0E0C0A, 0xFF000000 | Theme.a(), 0.06f);
    }

    public static int bg(int alpha) {
        return alpha(base(), alpha);
    }

    /** Base blended towards white by amt (opaque). */
    public static int shade(float amt) {
        return lerp(base(), 0xFFFFFFFF, amt);
    }

    public static int hsb(float h, float s, float v) {
        h = h - (float) Math.floor(h);
        float hh = h * 6f;
        int i = (int) hh;
        float f = hh - i;
        float p = v * (1 - s);
        float q = v * (1 - s * f);
        float t = v * (1 - s * (1 - f));
        float r, g, b;
        switch (i % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return rgb((int) (r * 255 + 0.5f), (int) (g * 255 + 0.5f), (int) (b * 255 + 0.5f));
    }
}
