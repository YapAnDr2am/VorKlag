package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.MoveUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Walk at normal speed while eating, drawing a bow or blocking. */
public class NoSlow extends Module {
    public final Setting.Num percent = add(new Setting.Num("Speed %", 100, 40, 120, 5));

    public NoSlow() {
        super("NoSlow", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null) return;
        if (!p.isUsingItem() || p.hasVehicle() || !p.isOnGround() || p.isTouchingWater()) return;
        double[] d = MoveUtil.dir(p);
        if (d == null) return;
        double sp = 0.2158 * percent.value / 100.0;
        Vec3d v = p.getVelocity();
        p.setVelocity(d[0] * sp, v.y, d[1] * sp);
    }
}
