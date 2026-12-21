package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.MoveUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;

/** With an elytra in the chest slot: controlled flight while you are in the air (jump twice to start gliding as usual). */
public class ElytraFly extends Module {
    public final Setting.Num speed = add(new Setting.Num("Speed", 1.2, 0.3, 3.0, 0.1));
    public final Setting.Num vertical = add(new Setting.Num("Vertical", 0.6, 0.1, 2.0, 0.1));
    private int ticks;

    public ElytraFly() {
        super("ElytraFly", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null) return;
        if (!p.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) return;
        if (p.isOnGround() || p.isTouchingWater() || p.hasVehicle() || p.fallDistance < 1.5f && p.getVelocity().y > -0.3) return;
        double[] d = MoveUtil.dir(p);
        double vy = -0.04;
        if (mc.options.jumpKey.isPressed()) vy = vertical.value;
        else if (mc.options.sneakKey.isPressed()) vy = -vertical.value;
        else if (++ticks % 2 == 0) vy = 0.0;
        p.setVelocity(d == null ? 0 : d[0] * speed.value, vy, d == null ? 0 : d[1] * speed.value);
        p.fallDistance = 0;
    }
}
