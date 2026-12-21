package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.slot.SlotActionType;

/** While your inventory is open: throws out junk food and spare swords/axes. */
public class InvCleaner extends Module {
    public final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 3, 1, 15, 1));
    public final Setting.Bool junkFood = add(new Setting.Bool("Junk Food", true));
    public final Setting.Bool spareWeapons = add(new Setting.Bool("Spare Swords/Axes", true));
    private int timer;

    public InvCleaner() {
        super("InvCleaner", Category.PLAYER);
    }

    private static boolean weapon(ItemStack s) {
        return s.isIn(ItemTags.SWORDS) || s.isIn(ItemTags.AXES);
    }

    private static int wscore(ItemStack s) {
        return (s.isIn(ItemTags.SWORDS) ? 100000 : 0) + s.getMaxDamage() * 2 - s.getDamage();
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || !(mc.currentScreen instanceof InventoryScreen)) return;
        if (--timer > 0) return;
        timer = delay.i();

        int bestW = -1, bestScore = -1;
        if (spareWeapons.value) {
            for (int i = 0; i < 36; i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (weapon(s) && wscore(s) > bestScore) {
                    bestScore = wscore(s);
                    bestW = i;
                }
            }
        }
        int sync = p.playerScreenHandler.syncId;
        for (int i = 0; i < 36; i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (s.isEmpty()) continue;
            boolean junk = junkFood.value && (s.isOf(Items.ROTTEN_FLESH) || s.isOf(Items.SPIDER_EYE)
                    || s.isOf(Items.POISONOUS_POTATO) || s.isOf(Items.PUFFERFISH));
            if (spareWeapons.value && weapon(s) && i != bestW) junk = true;
            if (junk) {
                int hs = i < 9 ? 36 + i : i;
                mc.interactionManager.clickSlot(sync, hs, 1, SlotActionType.THROW, p);
                return;
            }
        }
    }
}
