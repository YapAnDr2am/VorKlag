package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import java.util.Random;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

/** Every so often turns a little, swings and hops so the server doesn't kick you for being idle. */
public class AntiAFK extends Module {
    public final Setting.Num interval = add(new Setting.Num("Interval (s)", 45, 10, 180, 5));
    private final Random rnd = new Random();
    private int timer;

    public AntiAFK() {
        super("AntiAFK", Category.PLAYER);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null) return;
        if (timer <= 0) timer = (int) (interval.value * 20 * (0.8 + rnd.nextDouble() * 0.4));
        if (--timer > 0) return;
        p.setYaw(p.getYaw() + (rnd.nextFloat() - 0.5f) * 30f);
        p.swingHand(Hand.MAIN_HAND);
        if (p.isOnGround()) {
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, 0.42, v.z);
        }
    }
}
