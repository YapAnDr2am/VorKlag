package dev.vorklag.util;

import dev.vorklag.module.render.Freecam;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class VisualUtil {
    private VisualUtil() {
    }

    public static int color(Entity e) {
        if (e instanceof PlayerEntity pe && Friends.is(pe.getName().getString())) return 0xFF66FF99;
        if (e instanceof PlayerEntity) return 0xFFFF5C8A;
        if (e instanceof Monster) return 0xFFFFB454;
        if (e instanceof PassiveEntity) return 0xFF6EE7A0;
        return 0xFFFFFFFF;
    }

    public static List<LivingEntity> living(Projection pr, boolean players, boolean mobs, boolean animals, double maxDist) {
        MinecraftClient mc = MinecraftClient.getInstance();
        List<LivingEntity> out = new ArrayList<>();
        if (mc.world == null) return out;
        boolean free = Freecam.active();
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || !le.isAlive() || e instanceof ArmorStandEntity) continue;
            if (e == mc.player && !free) continue;
            if (e == mc.getCameraEntity()) continue;
            if (e instanceof PlayerEntity pe && pe.isSpectator()) continue;
            if (!Targets.type(e, players, mobs, animals)) continue;
            Vec3d p = EntityTracker.lerp(e, pr.partial);
            if (p.distanceTo(pr.cam) > maxDist) continue;
            out.add(le);
        }
        return out;
    }

    /** The entity's hitbox moved to its interpolated position. */
    public static Box box(Projection pr, Entity e) {
        Vec3d lp = EntityTracker.lerp(e, pr.partial);
        return e.getBoundingBox().offset(lp.x - e.getX(), lp.y - e.getY(), lp.z - e.getZ());
    }

    public static int hpColor(float frac) {
        frac = Math.max(0f, Math.min(1f, frac));
        return frac > 0.5f ? Colors.lerp(0xFFE3B341, 0xFF4CAF50, (frac - 0.5f) * 2f) : Colors.lerp(0xFFE5484D, 0xFFE3B341, frac * 2f);
    }
}
