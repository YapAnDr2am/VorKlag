package dev.vorklag.module.client;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Fonts;
import dev.vorklag.util.Theme;

public class ClientSettings extends Module {
    public static ClientSettings INSTANCE;

    public final Setting.Mode theme = add(new Setting.Mode("Theme", 0, Theme.NAMES));
    public final Setting.Mode font = add(new Setting.Mode("Font", 0, Fonts.NAMES));
    public final Setting.Key menuKey = add(new Setting.Key("Menu Key", 344));
    public final Setting.Key panicKey = add(new Setting.Key("Panic Key", 345));
    public final Setting.Num hudScale = add(new Setting.Num("HUD Scale", 1.0, 0.5, 2.0, 0.05));
    public final Setting.Mode quality = add(new Setting.Mode("Quality", 0, "High", "Low"));
    public final Setting.Bool sounds = add(new Setting.Bool("Sounds", true));
    public final Setting.Bool notifications = add(new Setting.Bool("Notifications", true));
    public final Setting.Bool restoreAfterPanic = add(new Setting.Bool("Restore After Panic", true));

    public ClientSettings() {
        super("Client Settings", Category.CLIENT);
        INSTANCE = this;
        enabled = true;
        alwaysOn = true;
    }

    public static boolean low() {
        return INSTANCE != null && INSTANCE.quality.is("Low");
    }
}
