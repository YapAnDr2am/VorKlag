package dev.vorklag.util;

import dev.vorklag.module.client.ClientSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

public final class Sounds {
    private Sounds() {
    }

    public static void toggle(boolean on) {
        ClientSettings cs = ClientSettings.INSTANCE;
        if (cs == null || !cs.sounds.value || Panic.active) return;
        try {
            MinecraftClient.getInstance().getSoundManager()
                    .play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), on ? 1.35f : 0.8f));
        } catch (Throwable ignored) {
        }
    }
}
