package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;

/** Changes how long your hand swing animation takes (vanilla is 6 ticks). */
public class SwingSpeed extends Module {
    public static SwingSpeed INSTANCE;
    public final Setting.Num ticks = add(new Setting.Num("Swing Ticks", 12, 2, 24, 1));

    public SwingSpeed() {
        super("Swing Animation", Category.RENDER);
        INSTANCE = this;
    }
}
