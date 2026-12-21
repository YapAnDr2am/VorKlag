package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

/** Takes everything out of an open chest / barrel / ender chest. */
public class ChestStealer extends Module {
    public final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 2, 0, 10, 1));
    public final Setting.Bool autoClose = add(new Setting.Bool("Auto Close", true));
    private int timer;

    public ChestStealer() {
        super("ChestStealer", Category.PLAYER);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (!(mc.currentScreen instanceof GenericContainerScreen gcs)) return;
        if (--timer > 0) return;
        timer = delay.i();
        GenericContainerScreenHandler h = gcs.getScreenHandler();
        int total = h.getRows() * 9;
        for (int i = 0; i < total; i++) {
            if (!h.getSlot(i).getStack().isEmpty()) {
                mc.interactionManager.clickSlot(h.syncId, i, 0, SlotActionType.QUICK_MOVE, p);
                return;
            }
        }
        if (autoClose.value) p.closeHandledScreen();
    }
}
