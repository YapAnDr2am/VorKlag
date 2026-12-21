package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.client.gui.screen.DeathScreen;

public class AutoRespawn extends Module {
    public final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 10, 0, 60, 1));
    private int t;

    public AutoRespawn() {
        super("AutoRespawn", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (mc.currentScreen instanceof DeathScreen) {
            if (++t > delay.i()) {
                mc.player.requestRespawn();
                t = 0;
            }
        } else {
            t = 0;
        }
    }
}
