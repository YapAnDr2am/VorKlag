package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Circles around the AttackAura target. */
public class TargetStrafe extends Module {
    public final Setting.Num radius = add(new Setting.Num("Radius", 2.8, 1.5, 4.5, 0.1));
    public final Setting.Num speed = add(new Setting.Num("Speed", 0.27, 0.1, 0.6, 0.01));
    public final Setting.Bool needForward = add(new Setting.Bool("Only While Moving Forward", true));
    private int dir = 1, flipCooldown;

    public TargetStrafe() {
        super("Target Strafe", Category.COMBAT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        AttackAura aa = AttackAura.INSTANCE;
        if (p == null || mc.currentScreen != null || aa == null || !aa.enabled) return;
        LivingEntity t = aa.target;
        if (t == null || p.hasVehicle() || p.isTouchingWater() || p.isClimbing()) return;
        if (needForward.value && !mc.options.forwardKey.isPressed()) return;

        if (flipCooldown > 0) flipCooldown--;
        if (p.horizontalCollision && flipCooldown == 0) {
            dir = -dir;
            flipCooldown = 12;
        }
        double dx = p.getX() - t.getX(), dz = p.getZ() - t.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist < 0.01) return;
        double nx = dx / dist, nz = dz / dist;
        double err = MathHelper.clamp(dist - radius.value, -1.0, 1.0);
        double sp = speed.value;
        double vx = (-nz * dir) * sp - nx * err * sp * 0.8;
        double vz = (nx * dir) * sp - nz * err * sp * 0.8;
        Vec3d v = p.getVelocity();
        p.setVelocity(vx, v.y, vz);
    }
}
