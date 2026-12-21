package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.util.MoveUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Full control of your direction in the air (keeps your current speed). */
public class Strafe extends Module {
    public Strafe() {
        super("Strafe", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null || p.isOnGround() || p.isTouchingWater() || p.isClimbing() || p.hasVehicle()) return;
        double[] d = MoveUtil.dir(p);
        if (d == null) return;
        Vec3d v = p.getVelocity();
        double sp = Math.max(0.2, Math.hypot(v.x, v.z));
        p.setVelocity(d[0] * sp, v.y, d[1] * sp);
    }
}
