package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;

/** Raises the vanilla step-height attribute so you walk up blocks without jumping. */
public class Step extends Module {
    public final Setting.Num height = add(new Setting.Num("Height", 1.5, 0.6, 3.0, 0.1));

    public Step() {
        super("Step", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        EntityAttributeInstance a = p.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (a != null && Math.abs(a.getBaseValue() - height.value) > 0.001) a.setBaseValue(height.value);
    }

    @Override
    public void onDisable() {
        if (mc.player == null) return;
        EntityAttributeInstance a = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (a != null) a.setBaseValue(0.6);
    }
}
