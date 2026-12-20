package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.MoveUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Speed extends Module {
    public final Setting.Num speed = add(new Setting.Num("Speed", 0.32, 0.1, 1.5, 0.01));
    public final Setting.Bool bhop = add(new Setting.Bool("Bhop", true));

    public Speed() {
        super("Speed", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null) return;
        if (p.isTouchingWater() || p.isInLava() || p.isClimbing() || p.hasVehicle()) return;
        double[] d = MoveUtil.dir(p);
        if (d == null) return;
        if (!bhop.value && !p.isOnGround()) return;

        Vec3d v = p.getVelocity();
        double vy = v.y;
        if (bhop.value && p.isOnGround()) vy = 0.42;
        p.setVelocity(d[0] * speed.value, vy, d[1] * speed.value);
    }
}
