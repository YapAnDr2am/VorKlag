package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;

/** Narrows the field of view while enabled (bind it with Hold mode). */
public class Zoom extends Module {
    public final Setting.Num fov = add(new Setting.Num("Zoom FOV", 30, 30, 80, 1));
    public final Setting.Num speed = add(new Setting.Num("Smoothness", 0.35, 0.1, 1.0, 0.05));
    private int orig = -1;

    public Zoom() {
        super("Zoom", Category.RENDER);
    }

    @Override
    public void onEnable() {
        orig = mc.options.getFov().getValue();
    }

    @Override
    public void onDisable() {
        if (orig > 0) mc.options.getFov().setValue(orig);
        orig = -1;
    }

    @Override
    public void onTick() {
        int cur = mc.options.getFov().getValue();
        int target = fov.i();
        if (cur == target) return;
        int step = (int) Math.round((target - cur) * speed.value);
        if (step == 0) step = target > cur ? 1 : -1;
        mc.options.getFov().setValue(cur + step);
    }
}
