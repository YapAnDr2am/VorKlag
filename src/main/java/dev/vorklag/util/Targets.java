package dev.vorklag.util;

import dev.vorklag.module.combat.AntiBot;
import dev.vorklag.module.combat.Teams;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class Targets {
    private Targets() {
    }

    /** Friends, teammates and bots are never targets. */
    public static boolean allowed(Entity e) {
        if (e instanceof PlayerEntity pe) {
            if (Friends.is(pe.getName().getString())) return false;
            Teams t = Teams.INSTANCE;
            if (t != null && t.enabled && t.sameTeam(pe)) return false;
            AntiBot ab = AntiBot.INSTANCE;
            if (ab != null && ab.enabled && ab.isBot(pe)) return false;
        }
        return true;
    }

    public static boolean type(Entity e, boolean players, boolean mobs, boolean animals) {
        if (e instanceof PlayerEntity pe) return players && !pe.isSpectator();
        if (e instanceof Monster) return mobs;
        if (e instanceof PassiveEntity) return animals;
        return mobs;
    }
}
