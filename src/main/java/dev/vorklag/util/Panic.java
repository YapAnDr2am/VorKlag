package dev.vorklag.util;

import dev.vorklag.gui.ClickGui;
import dev.vorklag.gui.HudEditor;
import dev.vorklag.module.Module;
import dev.vorklag.module.ModuleManager;
import dev.vorklag.module.client.ClientSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;

/** Panic: switch every module off, close the menus and hide the HUD. Press again to bring everything back. */
public final class Panic {
    public static boolean active;
    private static final List<Module> restore = new ArrayList<>();

    private Panic() {
    }

    public static void toggle() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!active) {
            restore.clear();
            for (Module m : ModuleManager.MODULES) {
                if (m.alwaysOn || !m.enabled) continue;
                if (m.name.equals("HUD")) continue;
                restore.add(m);
                m.setEnabledSilent(false);
            }
            if (mc.currentScreen instanceof ClickGui || mc.currentScreen instanceof HudEditor) mc.setScreen(null);
            Notifications.clear();
            active = true;
        } else {
            active = false;
            ClientSettings cs = ClientSettings.INSTANCE;
            if (cs != null && cs.restoreAfterPanic.value) {
                for (Module m : restore) m.setEnabledSilent(true);
            }
            restore.clear();
        }
    }
}
