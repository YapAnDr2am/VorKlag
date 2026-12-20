package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;

/** Cancels server knockback packets (see ClientPlayNetworkHandlerMixin). */
public class Velocity extends Module {
    public static Velocity INSTANCE;

    public Velocity() {
        super("Velocity", Category.COMBAT);
        INSTANCE = this;
    }
}
