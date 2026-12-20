package dev.vorklag.hud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** A movable, scalable HUD block. Rendered in local coordinates (0,0 = top-left of the block). */
public abstract class HudElement {
    public static final String[] BG_MODES = {"Solid", "Gradient", "Animated"};

    public final String id, name;
    public boolean enabled;
    public int anchor;           // bit0 = right, bit1 = bottom
    public int ox, oy;           // offset from the anchor corner, in screen pixels
    public float scale = 1f;
    public int bgAlpha = 190;
    public int bgMode = 1;
    public int w, h;             // size in unscaled units, set by measure()
    public boolean broken;
    private final int defAnchor, defOx, defOy;
    private final boolean defEnabled;
    protected final MinecraftClient mc = MinecraftClient.getInstance();

    protected HudElement(String id, String name, int anchor, int ox, int oy, boolean enabled) {
        this.id = id;
        this.name = name;
        this.anchor = this.defAnchor = anchor;
        this.ox = this.defOx = ox;
        this.oy = this.defOy = oy;
        this.enabled = this.defEnabled = enabled;
    }

    public abstract void measure(TextRenderer tr, boolean preview);

    public abstract void render(DrawContext ctx, TextRenderer tr, boolean preview);

    public boolean alignRight() {
        return (anchor & 1) != 0;
    }

    public float totalScale() {
        return scale * HudManager.globalScale();
    }

    /** Screen rectangle {x, y, w, h} using the last measured size. */
    public int[] rect(int sw, int sh) {
        float s = totalScale();
        int pw = Math.round(w * s), ph = Math.round(h * s);
        int x = (anchor & 1) != 0 ? sw - ox - pw : ox;
        int y = (anchor & 2) != 0 ? sh - oy - ph : oy;
        x = Math.max(0, Math.min(Math.max(0, sw - pw), x));
        y = Math.max(0, Math.min(Math.max(0, sh - ph), y));
        return new int[]{x, y, pw, ph};
    }

    public void reset() {
        anchor = defAnchor;
        ox = defOx;
        oy = defOy;
        scale = 1f;
        bgAlpha = 190;
        bgMode = 1;
        enabled = defEnabled;
    }

    public void save(JsonObject o) {
        o.addProperty("enabled", enabled);
        o.addProperty("anchor", anchor);
        o.addProperty("ox", ox);
        o.addProperty("oy", oy);
        o.addProperty("scale", scale);
        o.addProperty("bgAlpha", bgAlpha);
        o.addProperty("bgMode", bgMode);
    }

    public void load(JsonObject o) {
        JsonElement e;
        if ((e = o.get("enabled")) != null) enabled = e.getAsBoolean();
        if ((e = o.get("anchor")) != null) anchor = e.getAsInt();
        if ((e = o.get("ox")) != null) ox = e.getAsInt();
        if ((e = o.get("oy")) != null) oy = e.getAsInt();
        if ((e = o.get("scale")) != null) scale = Math.max(0.5f, Math.min(2f, e.getAsFloat()));
        if ((e = o.get("bgAlpha")) != null) bgAlpha = Math.max(0, Math.min(255, e.getAsInt()));
        if ((e = o.get("bgMode")) != null) bgMode = Math.max(0, Math.min(2, e.getAsInt()));
    }
}
