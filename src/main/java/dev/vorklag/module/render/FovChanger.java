package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;

/** Sets the FOV (vanilla range 30-110) and can switch off the sprint/speed FOV effect. */
public class FovChanger extends Module {
    public final Setting.Num fov = add(new Setting.Num("FOV", 100, 30, 110, 1));
    public final Setting.Bool noEffects = add(new Setting.Bool("No Speed Effects", true));
    private int origFov = -1;
    private double origEffects = -1;

    public FovChanger() {
        super("FOV Changer", Category.RENDER);
    }

    @Override
    public void onEnable() {
        origFov = mc.options.getFov().getValue();
        origEffects = mc.options.getFovEffectScale().getValue();
    }

    @Override
    public void onDisable() {
        if (origFov > 0) mc.options.getFov().setValue(origFov);
        if (origEffects >= 0) mc.options.getFovEffectScale().setValue(origEffects);
        origFov = -1;
        origEffects = -1;
    }

    @Override
    public void onTick() {
        if (mc.options.getFov().getValue() != fov.i()) mc.options.getFov().setValue(fov.i());
        if (noEffects.value && mc.options.getFovEffectScale().getValue() > 0.0) mc.options.getFovEffectScale().setValue(0.0);
    }
}
