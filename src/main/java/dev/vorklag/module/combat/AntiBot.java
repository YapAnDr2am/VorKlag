package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.entity.player.PlayerEntity;

public class AntiBot extends Module {
    public static AntiBot INSTANCE;
    public final Setting.Bool tabList = add(new Setting.Bool("Tab List", true));
    public final Setting.Bool nameCheck = add(new Setting.Bool("Name Check", false));

    public AntiBot() {
        super("AntiBot", Category.COMBAT);
        INSTANCE = this;
    }

    public boolean isBot(PlayerEntity pe) {
        if (tabList.value) {
            var nh = mc.getNetworkHandler();
            if (nh != null && nh.getPlayerListEntry(pe.getUuid()) == null) return true;
        }
        if (nameCheck.value && !pe.getName().getString().matches("[A-Za-z0-9_]{1,16}")) return true;
        return false;
    }
}
