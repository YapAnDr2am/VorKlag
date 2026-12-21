package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;

/** Client-side only: widens the boxes used by AttackAura/TriggerBot aiming. The server still uses real hitboxes. */
public class HitboxExpand extends Module {
    public static HitboxExpand INSTANCE;
    public final Setting.Num expand = add(new Setting.Num("Expand", 0.15, 0.0, 0.6, 0.01));

    public HitboxExpand() {
        super("Hitbox Expand", Category.COMBAT);
        INSTANCE = this;
    }

    public static double extra() {
        HitboxExpand h = INSTANCE;
        return h != null && h.enabled ? h.expand.value : 0.0;
    }
}
