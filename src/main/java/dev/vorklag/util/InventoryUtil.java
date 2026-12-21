package dev.vorklag.util;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class InventoryUtil {
    private InventoryUtil() {
    }

    public static int findHotbar(ClientPlayerEntity p, Item item) {
        for (int i = 0; i < 9; i++) if (p.getInventory().getStack(i).isOf(item)) return i;
        return -1;
    }

    /** Inventory index 0..35 (0-8 hotbar, 9-35 main) or -1. */
    public static int findAny(ClientPlayerEntity p, Item item) {
        for (int i = 9; i < 36; i++) if (p.getInventory().getStack(i).isOf(item)) return i;
        for (int i = 0; i < 9; i++) if (p.getInventory().getStack(i).isOf(item)) return i;
        return -1;
    }

    /** Slot id inside the player screen handler. */
    public static int toHandlerSlot(int invIndex) {
        return invIndex < 9 ? 36 + invIndex : invIndex;
    }

    public static void select(ClientPlayerEntity p, int slot) {
        if (slot >= 0 && slot < 9 && p.getInventory().getSelectedSlot() != slot) p.getInventory().setSelectedSlot(slot);
    }

    public static ItemStack stack(ClientPlayerEntity p, int slot) {
        return p.getInventory().getStack(slot);
    }
}
