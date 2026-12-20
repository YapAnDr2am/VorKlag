package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.MoveUtil;
import net.minecraft.client.network.ClientPlayerEntity;

public class Fly extends Module {
    public final Setting.Num hSpeed = add(new Setting.Num("Horizontal", 1.0, 0.1, 5.0, 0.1));
    public final Setting.Num vSpeed = add(new Setting.Num("Vertical", 0.6, 0.1, 3.0, 0.1));
    public final Setting.Bool antiKick = add(new Setting.Bool("Anti Kick", true));
    private int ticks;

    public Fly() {
        super("Fly", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null) return;
        double[] d = MoveUtil.dir(p);
        double vy = 0;
        if (mc.options.jumpKey.isPressed()) vy += vSpeed.value;
        if (mc.options.sneakKey.isPressed()) vy -= vSpeed.value;
        if (antiKick.value && vy == 0 && ++ticks % 20 == 0) vy = -0.04;
        p.setVelocity(d == null ? 0 : d[0] * hSpeed.value, vy, d == null ? 0 : d[1] * hSpeed.value);
        p.fallDistance = 0;
    }
}
