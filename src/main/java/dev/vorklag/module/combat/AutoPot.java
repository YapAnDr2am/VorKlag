package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.CombatUtil;
import dev.vorklag.util.InventoryUtil;
import dev.vorklag.util.RotationManager;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** Throws a splash healing potion at your feet when your health is low. */
public class AutoPot extends Module {
    public final Setting.Num health = add(new Setting.Num("Health", 10, 2, 19, 1));
    public final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 30, 5, 100, 1));

    private int phase, cooldown, prevSlot;

    public AutoPot() {
        super("AutoPot", Category.COMBAT);
    }

    @Override
    public void onDisable() {
        phase = 0;
    }

    private static boolean isHealing(ItemStack s) {
        if (!s.isOf(Items.SPLASH_POTION)) return false;
        PotionContentsComponent pc = s.get(DataComponentTypes.POTION_CONTENTS);
        if (pc == null) return false;
        for (StatusEffectInstance e : pc.getEffects()) {
            if (e.getEffectType().equals(StatusEffects.INSTANT_HEALTH)) return true;
        }
        return false;
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null || mc.interactionManager == null) return;
        if (cooldown > 0) cooldown--;

        if (phase == 1) {
            mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
            p.swingHand(Hand.MAIN_HAND);
            InventoryUtil.select(p, prevSlot);
            AttackAura aa = AttackAura.INSTANCE;
            if (aa == null || !aa.enabled || aa.target == null) RotationManager.reset();
            phase = 0;
            cooldown = delay.i();
            return;
        }
        if (cooldown > 0 || p.getHealth() > health.i() || CombatUtil.busyUsingItem(p)) return;

        int slot = -1;
        for (int i = 0; i < 9; i++) {
            if (isHealing(p.getInventory().getStack(i))) {
                slot = i;
                break;
            }
        }
        if (slot < 0) return;
        prevSlot = p.getInventory().getSelectedSlot();
        InventoryUtil.select(p, slot);
        if (!RotationManager.silentActive) {
            RotationManager.silentActive = true;
            RotationManager.fakeYaw = p.getYaw();
        }
        RotationManager.fakePitch = 90f;
        phase = 1;
    }
}
