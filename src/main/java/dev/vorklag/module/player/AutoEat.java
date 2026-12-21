package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.InventoryUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Eats when hungry. While it eats, AttackAura/AutoWeapon stay off the slot and don't hit with the food. */
public class AutoEat extends Module {
    public static AutoEat INSTANCE;
    public final Setting.Num hunger = add(new Setting.Num("Eat At Hunger", 14, 1, 19, 1));
    public final Setting.Bool gapples = add(new Setting.Bool("Allow Golden Apples", false));

    private boolean eating;
    private int prevSlot = -1, ticks;

    public AutoEat() {
        super("AutoEat", Category.PLAYER);
        INSTANCE = this;
    }

    public static boolean eating() {
        return INSTANCE != null && INSTANCE.enabled && INSTANCE.eating;
    }

    @Override
    public void onDisable() {
        stop();
    }

    private void stop() {
        if (eating) {
            mc.options.useKey.setPressed(false);
            if (prevSlot >= 0 && mc.player != null) InventoryUtil.select(mc.player, prevSlot);
        }
        eating = false;
        prevSlot = -1;
    }

    private int bestFood(ClientPlayerEntity p) {
        int best = -1, bestScore = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = p.getInventory().getStack(i);
            FoodComponent f = s.get(DataComponentTypes.FOOD);
            if (f == null) continue;
            if (s.isOf(Items.ROTTEN_FLESH) || s.isOf(Items.SPIDER_EYE) || s.isOf(Items.PUFFERFISH)
                    || s.isOf(Items.POISONOUS_POTATO) || s.isOf(Items.SUSPICIOUS_STEW) || s.isOf(Items.CHORUS_FRUIT)) continue;
            if (!gapples.value && (s.isOf(Items.GOLDEN_APPLE) || s.isOf(Items.ENCHANTED_GOLDEN_APPLE))) continue;
            if (f.nutrition() > bestScore) {
                bestScore = f.nutrition();
                best = i;
            }
        }
        return best;
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null) {
            stop();
            return;
        }
        if (eating) {
            ticks++;
            boolean done = !p.isAlive() || p.getHungerManager().getFoodLevel() >= 20 || ticks > 90 || (ticks > 4 && !p.isUsingItem());
            if (done) stop();
            else mc.options.useKey.setPressed(true);
            return;
        }
        if (p.isUsingItem() || p.getHungerManager().getFoodLevel() > hunger.i()) return;
        int slot = bestFood(p);
        if (slot < 0) return;
        prevSlot = p.getInventory().getSelectedSlot();
        InventoryUtil.select(p, slot);
        eating = true;
        ticks = 0;
        mc.options.useKey.setPressed(true);
    }
}
