package dev.vorklag.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

/** Session statistics (damage is approximate: health drops of the entity we attacked). */
public final class Session {
    public static int kills;
    public static int combo;
    private static long lastHit;
    private static int lastPlayerHurt;
    public static double damage;
    public static long start = System.currentTimeMillis();
    private static Object world;
    private static LivingEntity tracked;
    private static float hp;
    private static int ttl;

    private Session() {
    }

    public static void onAttack(LivingEntity t) {
        tracked = t;
        hp = t.getHealth();
        ttl = 40;
    }

    public static void tick(MinecraftClient mc) {
        if (mc.world != world) {
            world = mc.world;
            kills = 0;
            damage = 0;
            start = System.currentTimeMillis();
            tracked = null;
        }
        if (mc.player != null) {
            int hurt = mc.player.hurtTime;
            if (hurt > lastPlayerHurt) combo = 0;
            lastPlayerHurt = hurt;
        }
        if (tracked != null) {
            float now = tracked.getHealth();
            if (now < hp) {
                damage += hp - now;
                combo++;
                lastHit = System.currentTimeMillis();
                dev.vorklag.module.render.Hitmarker.onHit();
            }
            hp = now;
            if (!tracked.isAlive() || now <= 0f) {
                kills++;
                dev.vorklag.module.render.KillEffects.onKill(tracked);
                tracked = null;
                dev.vorklag.module.combat.AutoGG.onKill();
            } else if (--ttl <= 0) {
                tracked = null;
            }
        }
    }

    public static int combo() {
        return System.currentTimeMillis() - lastHit > 3000L ? 0 : combo;
    }

    public static String time() {
        long s = (System.currentTimeMillis() - start) / 1000L;
        long h = s / 3600, m = (s / 60) % 60, sec = s % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, sec) : String.format("%02d:%02d", m, sec);
    }
}
