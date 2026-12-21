package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.TextColor;

public class Teams extends Module {
    public static Teams INSTANCE;
    public final Setting.Bool scoreboard = add(new Setting.Bool("Scoreboard Team", true));
    public final Setting.Bool nameColor = add(new Setting.Bool("Name Color", false));

    public Teams() {
        super("Teams", Category.COMBAT);
        INSTANCE = this;
    }

    public boolean sameTeam(PlayerEntity other) {
        if (mc.player == null || other == mc.player) return false;
        if (scoreboard.value && mc.player.isTeammate(other)) return true;
        if (nameColor.value) {
            TextColor a = mc.player.getDisplayName().getStyle().getColor();
            TextColor b = other.getDisplayName().getStyle().getColor();
            return a != null && a.equals(b);
        }
        return false;
    }
}
