package dev.vorklag.util;

import dev.vorklag.module.client.ClientSettings;
import java.util.ArrayList;
import java.util.List;

public final class Notifications {
    public static final long LIFE = 2400L;

    public static final class Entry {
        public final String text;
        public final boolean on;
        public final long born = System.currentTimeMillis();

        Entry(String text, boolean on) {
            this.text = text;
            this.on = on;
        }
    }

    public static final List<Entry> LIST = new ArrayList<>();

    private Notifications() {
    }

    public static void push(String name, boolean on) {
        ClientSettings cs = ClientSettings.INSTANCE;
        if (cs == null || !cs.notifications.value || Panic.active) return;
        LIST.add(new Entry(name, on));
        while (LIST.size() > 6) LIST.remove(0);
    }

    public static void clear() {
        LIST.clear();
    }

    public static void prune() {
        long now = System.currentTimeMillis();
        LIST.removeIf(e -> now - e.born > LIFE);
    }
}
