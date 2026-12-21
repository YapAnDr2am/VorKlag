package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.InventoryUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/** Puts on the best armour from your inventory (best = most durable tier). */
public class AutoArmor extends Module {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 4, 1, 20, 1));
    private int timer;

    public AutoArmor() {
        super("AutoArmor", Category.PLAYER);
    }

    private static int score(ItemStack s, EquipmentSlot slot) {
        if (s.isEmpty() || s.isOf(Items.ELYTRA) || s.getMaxDamage() <= 0) return -1;
        EquippableComponent eq = s.get(DataComponentTypes.EQUIPPABLE);
        if (eq == null || eq.slot() != slot) return -1;
        return s.getMaxDamage() * 2 - s.getDamage();
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null || mc.interactionManager == null) return;
        if (--timer > 0) return;
        timer = delay.i();
        int sync = p.playerScreenHandler.syncId;
        for (int i = 0; i < 4; i++) {
            EquipmentSlot slot = SLOTS[i];
            ItemStack cur = p.getEquippedStack(slot);
            if (slot == EquipmentSlot.CHEST && cur.isOf(Items.ELYTRA)) continue;
            int curScore = score(cur, slot);
            int best = -1, bestScore = curScore;
            for (int j = 0; j < 36; j++) {
                int sc = score(p.getInventory().getStack(j), slot);
                if (sc > bestScore) {
                    bestScore = sc;
                    best = j;
                }
            }
            if (best < 0) continue;
            int hs = InventoryUtil.toHandlerSlot(best);
            int armorSlot = 5 + i;
            if (cur.isEmpty()) {
                mc.interactionManager.clickSlot(sync, hs, 0, SlotActionType.QUICK_MOVE, p);
            } else {
                mc.interactionManager.clickSlot(sync, hs, 0, SlotActionType.PICKUP, p);
                mc.interactionManager.clickSlot(sync, armorSlot, 0, SlotActionType.PICKUP, p);
                mc.interactionManager.clickSlot(sync, hs, 0, SlotActionType.PICKUP, p);
            }
            return;
        }
    }
}
