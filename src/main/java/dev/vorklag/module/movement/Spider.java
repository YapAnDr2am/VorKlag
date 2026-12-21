package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Spider extends Module {
    public final Setting.Num speed = add(new Setting.Num("Speed", 0.2, 0.05, 0.6, 0.01));

    public Spider() {
        super("Spider", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null || p.isClimbing() || p.isTouchingWater()) return;
        if (p.horizontalCollision && (mc.options.forwardKey.isPressed() || mc.options.jumpKey.isPressed())) {
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, speed.value, v.z);
        }
    }
}
