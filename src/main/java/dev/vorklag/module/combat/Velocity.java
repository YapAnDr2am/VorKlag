package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Scales the knockback you take. 0/0 cancels it completely (see ClientPlayNetworkHandlerMixin). */
public class Velocity extends Module {
    public static Velocity INSTANCE;
    public final Setting.Num horizontal = add(new Setting.Num("Horizontal %", 0, 0, 100, 5));
    public final Setting.Num vertical = add(new Setting.Num("Vertical %", 0, 0, 100, 5));

    public Velocity() {
        super("Velocity", Category.COMBAT);
        INSTANCE = this;
    }

    @Override
    public String suffix() {
        return horizontal.i() + "% " + vertical.i() + "%";
    }

    public boolean shouldCancel() {
        return enabled && horizontal.value <= 0 && vertical.value <= 0;
    }

    public void scale(ClientPlayerEntity p) {
        Vec3d v = p.getVelocity();
        p.setVelocity(v.x * horizontal.value / 100.0, v.y * vertical.value / 100.0, v.z * horizontal.value / 100.0);
    }
}
