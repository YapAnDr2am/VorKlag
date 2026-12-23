package dev.vorklag.util;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

/** Remembers each entity's position at the last two client ticks so overlays can interpolate between frames. */
public final class EntityTracker {
    private static final Map<Integer, double[]> POS = new HashMap<>();

    private EntityTracker() {
    }

    public static void tick(MinecraftClient mc) {
        if (mc.world == null) {
            POS.clear();
            return;
        }
        Set<Integer> seen = new HashSet<>();
        for (Entity e : mc.world.getEntities()) {
            int id = e.getId();
            seen.add(id);
            double[] a = POS.get(id);
            if (a == null) {
                POS.put(id, new double[]{e.getX(), e.getY(), e.getZ(), e.getX(), e.getY(), e.getZ()});
            } else {
                a[0] = a[3];
                a[1] = a[4];
                a[2] = a[5];
                a[3] = e.getX();
                a[4] = e.getY();
                a[5] = e.getZ();
            }
        }
        POS.keySet().retainAll(seen);
    }

    public static Vec3d lerp(Entity e, float t) {
        double[] a = POS.get(e.getId());
        if (a == null) return new Vec3d(e.getX(), e.getY(), e.getZ());
        return new Vec3d(a[0] + (a[3] - a[0]) * t, a[1] + (a[4] - a[1]) * t, a[2] + (a[5] - a[2]) * t);
    }
}
