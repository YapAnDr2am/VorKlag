package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.util.MoveUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Stops you at the edge of a block instead of walking off it. */
public class SafeWalk extends Module {
    public SafeWalk() {
        super("SafeWalk", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.currentScreen != null || !p.isOnGround() || p.isTouchingWater()) return;
        double[] d = MoveUtil.dir(p);
        if (d == null) return;
        Box ahead = p.getBoundingBox().offset(d[0] * 0.3, -0.6, d[1] * 0.3);
        if (mc.world.isSpaceEmpty(p, ahead)) {
            Vec3d v = p.getVelocity();
            p.setVelocity(0, v.y, 0);
        }
    }
}
