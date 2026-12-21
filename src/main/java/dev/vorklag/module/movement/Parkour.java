package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.util.MoveUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Jumps by itself when you run off the edge of a block. */
public class Parkour extends Module {
    public Parkour() {
        super("Parkour", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.currentScreen != null) return;
        if (!p.isOnGround() || p.isSneaking() || p.isTouchingWater() || p.isClimbing() || p.hasVehicle()) return;
        double[] d = MoveUtil.dir(p);
        if (d == null) return;
        Box ahead = p.getBoundingBox().offset(d[0] * 0.3, -0.6, d[1] * 0.3);
        if (mc.world.isSpaceEmpty(p, ahead)) {
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, 0.42, v.z);
        }
    }
}
