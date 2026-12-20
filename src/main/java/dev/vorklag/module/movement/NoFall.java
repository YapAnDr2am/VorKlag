package dev.vorklag.module.movement;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;

/** Reports "on ground" to the server while falling (see RotationManager.pre). */
public class NoFall extends Module {
    public static NoFall INSTANCE;

    public NoFall() {
        super("NoFall", Category.MOVEMENT);
        INSTANCE = this;
    }
}
