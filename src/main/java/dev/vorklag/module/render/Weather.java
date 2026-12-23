package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;

/** Client-side weather only: you see it, the server does not change. */
public class Weather extends Module {
    public final Setting.Mode mode = add(new Setting.Mode("Weather", 0, "Clear", "Rain", "Thunder"));

    public Weather() {
        super("Weather", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc.world == null) return;
        mc.world.setRainGradient(mode.index == 0 ? 0f : 1f);
        mc.world.setThunderGradient(mode.index == 2 ? 1f : 0f);
    }
}
