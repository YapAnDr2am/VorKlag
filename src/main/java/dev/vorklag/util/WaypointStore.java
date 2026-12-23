package dev.vorklag.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;

public final class WaypointStore {
    public static final class Waypoint {
        public String name, dim;
        public double x, y, z;
    }

    public static final List<Waypoint> LIST = new ArrayList<>();

    private WaypointStore() {
    }

    public static String dimension() {
        var w = MinecraftClient.getInstance().world;
        return w == null ? "" : w.getRegistryKey().getValue().toString();
    }

    public static boolean add(String name, double x, double y, double z) {
        if (name == null || name.isBlank()) return false;
        remove(name);
        Waypoint w = new Waypoint();
        w.name = name;
        w.x = x;
        w.y = y;
        w.z = z;
        w.dim = dimension();
        LIST.add(w);
        return true;
    }

    public static boolean remove(String name) {
        return LIST.removeIf(w -> w.name.equalsIgnoreCase(name) && w.dim.equals(dimension()));
    }

    public static JsonArray toJson() {
        JsonArray a = new JsonArray();
        for (Waypoint w : LIST) {
            JsonObject o = new JsonObject();
            o.addProperty("name", w.name);
            o.addProperty("dim", w.dim);
            o.addProperty("x", w.x);
            o.addProperty("y", w.y);
            o.addProperty("z", w.z);
            a.add(o);
        }
        return a;
    }

    public static void fromJson(JsonArray a) {
        LIST.clear();
        for (JsonElement e : a) {
            if (!e.isJsonObject()) continue;
            JsonObject o = e.getAsJsonObject();
            try {
                Waypoint w = new Waypoint();
                w.name = o.get("name").getAsString();
                w.dim = o.get("dim").getAsString();
                w.x = o.get("x").getAsDouble();
                w.y = o.get("y").getAsDouble();
                w.z = o.get("z").getAsDouble();
                LIST.add(w);
            } catch (Throwable ignored) {
            }
        }
    }
}
