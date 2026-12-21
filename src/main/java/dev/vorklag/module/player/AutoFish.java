package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** Reels in when the bobber dips, then casts again. Hold a fishing rod. */
public class AutoFish extends Module {
    public final Setting.Num recast = add(new Setting.Num("Recast Delay (ticks)", 20, 5, 80, 1));
    private int age, wait;
    private double lastY;
    private boolean recasting;

    public AutoFish() {
        super("AutoFish", Category.PLAYER);
    }

    @Override
    public void onDisable() {
        age = 0;
        recasting = false;
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (!p.getMainHandStack().isOf(Items.FISHING_ROD)) return;
        FishingBobberEntity hook = p.fishHook;

        if (recasting) {
            if (hook == null && --wait <= 0) {
                mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
                p.swingHand(Hand.MAIN_HAND);
                recasting = false;
                age = 0;
            }
            return;
        }
        if (hook == null) {
            age = 0;
            return;
        }
        age++;
        double dy = hook.getY() - lastY;
        lastY = hook.getY();
        if (age > 30 && hook.isTouchingWater() && dy < -0.06) {
            mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
            p.swingHand(Hand.MAIN_HAND);
            recasting = true;
            wait = recast.i();
        }
    }
}
