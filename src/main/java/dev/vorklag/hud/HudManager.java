package dev.vorklag.hud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.vorklag.gui.Gfx;
import dev.vorklag.module.ModuleManager;
import dev.vorklag.module.client.ClientSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class HudManager {
    public static final List<HudElement> ELEMENTS = new ArrayList<>();

    private HudManager() {
    }

    public static void init() {
        ELEMENTS.add(new HudElements.Watermark());
        ELEMENTS.add(new HudElements.Info());
        ELEMENTS.add(new HudElements.ModuleList());
        ELEMENTS.add(new HudElements.Armor());
        ELEMENTS.add(new HudElements.Effects());
        ELEMENTS.add(new HudElements.TargetHud());
        ELEMENTS.add(new HudElements.Keystrokes());
        ELEMENTS.add(new HudElements.SessionStats());
        ELEMENTS.add(new HudElements.ComboCounter());
        ELEMENTS.add(new HudElements.Clock());
        ELEMENTS.add(new HudElements.InventoryHud());
        ELEMENTS.add(new HudElements.Compass());
        ELEMENTS.add(new HudElements.EntityList());
        ELEMENTS.add(new HudElements.NotificationsBlock());
    }

    public static float globalScale() {
        ClientSettings cs = ClientSettings.INSTANCE;
        return cs == null ? 1f : cs.hudScale.f();
    }

    public static void renderAll(DrawContext ctx, boolean preview) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = mc.textRenderer;
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        for (HudElement e : ELEMENTS) {
            if (e.enabled) drawElement(ctx, tr, e, preview, sw, sh);
        }
    }

    public static void drawElement(DrawContext ctx, TextRenderer tr, HudElement e, boolean preview, int sw, int sh) {
        if (e.broken) return;
        try {
            e.measure(tr, preview);
            if (e.w <= 0 || e.h <= 0) return;
            int[] r = e.rect(sw, sh);
            Gfx.push(ctx, r[0], r[1], e.totalScale());
            try {
                e.render(ctx, tr, preview);
            } finally {
                Gfx.pop(ctx);
            }
        } catch (Throwable t) {
            e.broken = true;
            ModuleManager.LOG.error("HUD block {} failed and was disabled for this session", e.name, t);
        }
    }

    public static JsonObject toJson() {
        JsonObject root = new JsonObject();
        for (HudElement e : ELEMENTS) {
            JsonObject o = new JsonObject();
            e.save(o);
            root.add(e.id, o);
        }
        return root;
    }

    public static void fromJson(JsonObject root) {
        for (HudElement e : ELEMENTS) {
            JsonElement el = root.get(e.id);
            if (el != null && el.isJsonObject()) {
                try {
                    e.load(el.getAsJsonObject());
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static void resetAll() {
        for (HudElement e : ELEMENTS) e.reset();
        ClientSettings cs = ClientSettings.INSTANCE;
        if (cs != null) cs.hudScale.set(1.0);
    }
}
