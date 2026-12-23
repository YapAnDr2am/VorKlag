package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;

/** No camera shake when you take damage. */
public class NoHurtCam extends Module {
    public NoHurtCam() {
        super("No Hurt Cam", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc.player != null) mc.player.hurtTime = 0;
    }
}
