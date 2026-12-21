package dev.vorklag.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class Friends {
    private static final Set<String> SET = new LinkedHashSet<>();

    private Friends() {
    }

    public static boolean is(String name) {
        return name != null && SET.contains(name.toLowerCase(Locale.ROOT));
    }

    public static boolean add(String name) {
        return name != null && !name.isBlank() && SET.add(name.toLowerCase(Locale.ROOT));
    }

    public static boolean remove(String name) {
        return name != null && SET.remove(name.toLowerCase(Locale.ROOT));
    }

    public static List<String> list() {
        return new ArrayList<>(SET);
    }

    public static JsonArray toJson() {
        JsonArray a = new JsonArray();
        for (String s : SET) a.add(s);
        return a;
    }

    public static void fromJson(JsonArray a) {
        SET.clear();
        for (JsonElement e : a) if (e.isJsonPrimitive()) SET.add(e.getAsString().toLowerCase(Locale.ROOT));
    }
}
