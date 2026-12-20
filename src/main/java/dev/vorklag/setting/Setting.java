package dev.vorklag.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Locale;

public abstract class Setting {
    public final String name;

    protected Setting(String name) {
        this.name = name;
    }

    public abstract void save(JsonObject o);

    public abstract void load(JsonObject o);

    public static class Bool extends Setting {
        public boolean value;
        public float anim;

        public Bool(String name, boolean def) {
            super(name);
            this.value = def;
            this.anim = def ? 1f : 0f;
        }

        @Override
        public void save(JsonObject o) {
            o.addProperty(name, value);
        }

        @Override
        public void load(JsonObject o) {
            JsonElement e = o.get(name);
            if (e != null && e.isJsonPrimitive()) value = e.getAsBoolean();
            anim = value ? 1f : 0f;
        }
    }

    public static class Num extends Setting {
        public double value;
        public float shown;
        public final double min, max, step;

        public Num(String name, double def, double min, double max, double step) {
            super(name);
            this.min = min;
            this.max = max;
            this.step = step;
            set(def);
            this.shown = (float) value;
        }

        public void set(double v) {
            v = Math.max(min, Math.min(max, v));
            v = Math.round((v - min) / step) * step + min;
            v = Math.round(v * 10000.0) / 10000.0;
            this.value = Math.max(min, Math.min(max, v));
        }

        public float f() {
            return (float) value;
        }

        public int i() {
            return (int) Math.round(value);
        }

        public String display() {
            if (step >= 1) return String.valueOf((int) Math.round(value));
            return String.format(Locale.ROOT, step >= 0.1 ? "%.1f" : "%.2f", value);
        }

        @Override
        public void save(JsonObject o) {
            o.addProperty(name, value);
        }

        @Override
        public void load(JsonObject o) {
            JsonElement e = o.get(name);
            if (e != null && e.isJsonPrimitive()) set(e.getAsDouble());
            shown = (float) value;
        }
    }

    public static class Mode extends Setting {
        public final String[] modes;
        public int index;

        public Mode(String name, int def, String... modes) {
            super(name);
            this.modes = modes;
            this.index = def;
        }

        public String get() {
            return modes[index];
        }

        public boolean is(String s) {
            return modes[index].equalsIgnoreCase(s);
        }

        public void next() {
            index = (index + 1) % modes.length;
        }

        public void prev() {
            index = (index - 1 + modes.length) % modes.length;
        }

        @Override
        public void save(JsonObject o) {
            o.addProperty(name, get());
        }

        @Override
        public void load(JsonObject o) {
            JsonElement e = o.get(name);
            if (e == null || !e.isJsonPrimitive()) return;
            String s = e.getAsString();
            for (int i = 0; i < modes.length; i++) if (modes[i].equalsIgnoreCase(s)) index = i;
        }
    }

    /** A keyboard key (GLFW code, -1 = none). */
    public static class Key extends Setting {
        public int value;

        public Key(String name, int def) {
            super(name);
            this.value = def;
        }

        @Override
        public void save(JsonObject o) {
            o.addProperty(name, value);
        }

        @Override
        public void load(JsonObject o) {
            JsonElement e = o.get(name);
            if (e != null && e.isJsonPrimitive()) value = e.getAsInt();
        }
    }
}
