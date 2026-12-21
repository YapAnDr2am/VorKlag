package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Pushes you back up when you fall close to the bottom of the world. */
public class AntiVoid extends Module {
    public final Setting.Num margin = add(new Setting.Num("Trigger Height", 6, 2, 30, 1));
    private boolean pulling;

    public AntiVoid() {
        super("AntiVoid", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;
        double limit = mc.world.getBottomY() + margin.value;
        if (p.getY() < limit && p.getVelocity().y < 0.2 && !p.isOnGround()) pulling = true;
        if (pulling) {
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x * 0.5, 0.6, v.z * 0.5);
            p.fallDistance = 0;
            if (p.getY() > limit + 6) pulling = false;
        }
    }

    @Override
    public void onDisable() {
        pulling = false;
    }
}
