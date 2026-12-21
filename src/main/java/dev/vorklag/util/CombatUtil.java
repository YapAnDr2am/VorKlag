package dev.vorklag.util;

import dev.vorklag.module.combat.AutoWeapon;
import dev.vorklag.module.combat.Criticals;
import dev.vorklag.module.player.AutoEat;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class CombatUtil {
    private CombatUtil() {
    }

    public static boolean ready(ClientPlayerEntity p, float min) {
        return p.getAttackCooldownProgress(0.5f) >= min;
    }

    /** True while eating / drawing a bow etc. (a shield does not count). */
    public static boolean busyUsingItem(ClientPlayerEntity p) {
        if (AutoEat.eating()) return true;
        return p.isUsingItem() && !p.getActiveItem().isOf(Items.SHIELD);
    }

    /** The one place where we hit an entity: weapon swap, packet crits, swing, CPS and stats. */
    public static void attack(ClientPlayerEntity p, Entity target) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.interactionManager == null) return;
        AutoWeapon.apply(p);
        Criticals.apply(p);
        mc.interactionManager.attackEntity(p, target);
        p.swingHand(Hand.MAIN_HAND);
        Cps.hit();
        if (target instanceof LivingEntity le) Session.onAttack(le);
    }

    /** Nearest living entity hit by a ray from the eyes in the given direction. */
    public static LivingEntity entityAt(ClientPlayerEntity p, float yaw, float pitch, double range, double expand) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Vec3d eye = p.getEyePos();
        Vec3d end = eye.add(Vec3d.fromPolar(pitch, yaw).multiply(range));
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (e == p || !(e instanceof LivingEntity le) || !le.isAlive() || e instanceof ArmorStandEntity) continue;
            Box b = le.getBoundingBox().expand(expand);
            Optional<Vec3d> hit = b.raycast(eye, end);
            double d;
            if (hit.isPresent()) d = eye.squaredDistanceTo(hit.get());
            else if (b.contains(eye)) d = 0;
            else continue;
            if (d < bd) {
                bd = d;
                best = le;
            }
        }
        return best;
    }
}
