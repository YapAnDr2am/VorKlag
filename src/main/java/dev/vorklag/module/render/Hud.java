package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;

/** Master switch for the whole HUD. Individual blocks are edited in the HUD Editor. */
public class Hud extends Module {
    public static Hud INSTANCE;

    public Hud() {
        super("HUD", Category.RENDER);
        INSTANCE = this;
    }
}
