package dev.vorklag.module;

import dev.vorklag.setting.Setting;
import dev.vorklag.util.Notifications;
import dev.vorklag.util.Panic;
import dev.vorklag.util.Sounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;

public abstract class Module {
    public final String name;
    public final Category category;
    public boolean enabled;
    public boolean alwaysOn;
    public int bind = -1;
    public boolean hold;
    public boolean bindDown;
    public float anim;
    public float listAnim;
    public final List<Setting> settings = new ArrayList<>();
    protected final MinecraftClient mc = MinecraftClient.getInstance();

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    protected <S extends Setting> S add(S s) {
        settings.add(s);
        return s;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    /** Normal toggle: notification + sound. */
    public void setEnabled(boolean v) {
        if (alwaysOn && !v) return;
        if (v == enabled) return;
        setEnabledSilent(v);
        if (!Panic.active) {
            Notifications.push(name, enabled);
            Sounds.toggle(enabled);
        }
    }

    public void setEnabledSilent(boolean v) {
        if (alwaysOn && !v) return;
        if (v == enabled) return;
        enabled = v;
        try {
            if (v) onEnable();
            else onDisable();
        } catch (Throwable ignored) {
        }
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onTick() {
    }

    public String suffix() {
        return null;
    }
}
