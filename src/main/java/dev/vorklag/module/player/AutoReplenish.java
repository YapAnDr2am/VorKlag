package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.InventoryUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

/** When a hotbar stack runs out, refills the slot with the same item from your inventory. */
public class AutoReplenish extends Module {
    public final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 2, 1, 10, 1));
    private final Item[] last = new Item[9];
    private int timer;

    public AutoReplenish() {
        super("Auto Replenish", Category.PLAYER);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null || mc.interactionManager == null) return;
        if (--timer > 0) return;
        for (int i = 0; i < 9; i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (!s.isEmpty()) {
                last[i] = s.getItem();
                continue;
            }
            if (last[i] == null) continue;
            Item want = last[i];
            last[i] = null;
            for (int j = 9; j < 36; j++) {
                if (p.getInventory().getStack(j).isOf(want)) {
                    mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, InventoryUtil.toHandlerSlot(j), i, SlotActionType.SWAP, p);
                    timer = delay.i();
                    return;
                }
            }
        }
    }
}
