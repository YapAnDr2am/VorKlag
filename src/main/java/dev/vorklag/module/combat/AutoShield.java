package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Targets;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.Items;

/** Raises the shield (holds "use") while an enemy next to you is swinging. */
public class AutoShield extends Module {
    public final Setting.Num range = add(new Setting.Num("Range", 4.5, 2.0, 8.0, 0.1));
    public final Setting.Num hold = add(new Setting.Num("Hold (ticks)", 6, 2, 20, 1));
    private int timer;
    private boolean pressed;

    public AutoShield() {
        super("AutoShield", Category.COMBAT);
    }

    @Override
    public void onDisable() {
        if (pressed) mc.options.useKey.setPressed(false);
        pressed = false;
        timer = 0;
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.currentScreen != null) return;
        boolean shield = p.getOffHandStack().isOf(Items.SHIELD) || p.getMainHandStack().isOf(Items.SHIELD);
        if (!shield) return;

        boolean threat = false;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == p || !le.isAlive() || e instanceof ArmorStandEntity) continue;
            if (!Targets.allowed(le) || p.distanceTo(le) > range.value) continue;
            if (le.handSwinging) {
                threat = true;
                break;
            }
        }
        if (threat) timer = hold.i();
        if (timer > 0) {
            timer--;
            mc.options.useKey.setPressed(true);
            pressed = true;
        } else if (pressed) {
            mc.options.useKey.setPressed(false);
            pressed = false;
        }
    }
}
