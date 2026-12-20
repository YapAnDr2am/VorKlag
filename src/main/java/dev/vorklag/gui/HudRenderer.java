package dev.vorklag.gui;

import dev.vorklag.hud.HudManager;
import dev.vorklag.module.ModuleManager;
import dev.vorklag.module.render.Hud;
import dev.vorklag.util.Cps;
import dev.vorklag.util.Panic;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public final class HudRenderer {
    private static boolean failed;

    private HudRenderer() {
    }

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        if (failed) return;
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            Cps.update(mc);
            if (mc.player == null || Panic.active || mc.options.hudHidden) return;
            Hud h = Hud.INSTANCE;
            if (h == null || !h.enabled) return;
            if (mc.currentScreen instanceof HudEditor) return;
            HudManager.renderAll(ctx, false);
        } catch (Throwable t) {
            failed = true;
            ModuleManager.LOG.error("HUD renderer failed and was disabled", t);
        }
    }
}
