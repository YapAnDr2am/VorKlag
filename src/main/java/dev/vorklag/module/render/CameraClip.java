package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;

/** Third-person camera no longer gets pushed in by walls (see CameraClipMixin). */
public class CameraClip extends Module {
    public static CameraClip INSTANCE;

    public CameraClip() {
        super("Camera Clip", Category.RENDER);
        INSTANCE = this;
    }

    public static boolean active() {
        return INSTANCE != null && INSTANCE.enabled;
    }
}
