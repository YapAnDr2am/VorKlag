package dev.vorklag.util;

import dev.vorklag.module.client.ClientSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

public final class Sounds {
    private Sounds() {
    }

    /** Plays a SoundEvents constant whether it is declared as a SoundEvent or a registry entry. */
    public static void playAny(Object ev, float pitch) {
        if (Panic.active) return;
        try {
            net.minecraft.sound.SoundEvent se = ev instanceof net.minecraft.registry.entry.RegistryEntry<?> re
                    ? (net.minecraft.sound.SoundEvent) re.value() : (net.minecraft.sound.SoundEvent) ev;
            MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(se, pitch));
        } catch (Throwable ignored) {
        }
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
