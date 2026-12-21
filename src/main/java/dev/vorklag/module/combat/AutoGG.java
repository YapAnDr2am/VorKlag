package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Panic;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Sends one short chat message after a kill (with a cooldown). */
public class AutoGG extends Module {
    public static AutoGG INSTANCE;
    public final Setting.Mode message = add(new Setting.Mode("Message", 0, "gg", "GG", "good fight", "ez"));
    public final Setting.Num cooldown = add(new Setting.Num("Cooldown (s)", 4, 1, 30, 1));
    private long last;

    public AutoGG() {
        super("AutoGG", Category.COMBAT);
        INSTANCE = this;
    }

    public static void onKill() {
        AutoGG g = INSTANCE;
        if (g == null || !g.enabled || Panic.active) return;
        long now = System.currentTimeMillis();
        if (now - g.last < g.cooldown.value * 1000.0) return;
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null || p.networkHandler == null) return;
        g.last = now;
        p.networkHandler.sendChatMessage(g.message.get());
    }
}
