package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.util.InventoryUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/** Bind a key to it: one press swaps chestplate <-> elytra, then it switches itself off. */
public class ElytraSwap extends Module {
    public ElytraSwap() {
        super("Elytra Swap", Category.PLAYER);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return;
        ItemStack chest = p.getEquippedStack(EquipmentSlot.CHEST);
        boolean wantElytra = !chest.isOf(Items.ELYTRA);
        int best = -1, bestScore = -1;
        for (int j = 0; j < 36; j++) {
            ItemStack s = p.getInventory().getStack(j);
            int sc = -1;
            if (wantElytra) {
                if (s.isOf(Items.ELYTRA)) sc = 1;
            } else {
                EquippableComponent eq = s.get(DataComponentTypes.EQUIPPABLE);
                if (eq != null && eq.slot() == EquipmentSlot.CHEST && !s.isOf(Items.ELYTRA) && s.getMaxDamage() > 0) {
                    sc = s.getMaxDamage() * 2 - s.getDamage();
                }
            }
            if (sc > bestScore) {
                bestScore = sc;
                best = j;
            }
        }
        if (best >= 0) {
            int sync = p.playerScreenHandler.syncId;
            int hs = InventoryUtil.toHandlerSlot(best);
            if (chest.isEmpty()) {
                mc.interactionManager.clickSlot(sync, hs, 0, SlotActionType.QUICK_MOVE, p);
            } else {
                mc.interactionManager.clickSlot(sync, hs, 0, SlotActionType.PICKUP, p);
                mc.interactionManager.clickSlot(sync, 6, 0, SlotActionType.PICKUP, p);
                mc.interactionManager.clickSlot(sync, hs, 0, SlotActionType.PICKUP, p);
            }
        }
        setEnabledSilent(false);
    }
}
