package dev.vorklag.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.vorklag.module.ModuleManager;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

/** Named settings profiles: config/vorklag/profiles/<name>.json (client keys/theme are not part of profiles). */
public final class ConfigManager {
    public static String active = "";

    private ConfigManager() {
    }

    private static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("vorklag").resolve("profiles");
    }

    public static String clean(String name) {
        if (name == null) return "";
        String s = name.trim().replaceAll("[^A-Za-z0-9_-]", "");
        return s.length() > 24 ? s.substring(0, 24) : s;
    }

    public static List<String> list() {
        List<String> out = new ArrayList<>();
        try {
            Path d = dir();
            if (!Files.isDirectory(d)) return out;
            try (Stream<Path> s = Files.list(d)) {
                s.forEach(p -> {
                    String n = p.getFileName().toString();
                    if (n.endsWith(".json")) out.add(n.substring(0, n.length() - 5));
                });
            }
            Collections.sort(out);
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean save(String name) {
        String n = clean(name);
        if (n.isEmpty()) return false;
        try {
            Files.createDirectories(dir());
            Files.writeString(dir().resolve(n + ".json"), ModuleManager.pretty(ModuleManager.toJson(false)));
            active = n;
            return true;
        } catch (Throwable t) {
            ModuleManager.LOG.error("Profile save failed", t);
            return false;
        }
    }

    public static boolean load(String name) {
        String n = clean(name);
        try {
            Path f = dir().resolve(n + ".json");
            if (n.isEmpty() || !Files.exists(f)) return false;
            JsonObject o = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            ModuleManager.fromJson(o, false, true);
            active = n;
            ModuleManager.save();
            return true;
        } catch (Throwable t) {
            ModuleManager.LOG.error("Profile load failed", t);
            return false;
        }
    }

    public static boolean delete(String name) {
        try {
            boolean ok = Files.deleteIfExists(dir().resolve(clean(name) + ".json"));
            if (ok && active.equals(clean(name))) active = "";
            return ok;
        } catch (Throwable t) {
            return false;
        }
    }

    public static String nextName() {
        List<String> l = list();
        for (int i = 1; i < 100; i++) if (!l.contains("profile" + i)) return "profile" + i;
        return "profile";
    }
}
