package dev.vorklag.util;

import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;

public final class Cps {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static boolean pl, pr;

    private Cps() {
    }

    public static void update(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        boolean l = mc.options.attackKey.isPressed();
        boolean r = mc.options.useKey.isPressed();
        if (l && !pl) LEFT.addLast(now);
        if (r && !pr) RIGHT.addLast(now);
        pl = l;
        pr = r;
        while (!LEFT.isEmpty() && now - LEFT.peekFirst() > 1000L) LEFT.pollFirst();
        while (!RIGHT.isEmpty() && now - RIGHT.peekFirst() > 1000L) RIGHT.pollFirst();
    }

    /** Count an attack made by a module (packets, not mouse clicks). */
    public static void hit() {
        LEFT.addLast(System.currentTimeMillis());
    }

    public static int left() {
        return LEFT.size();
    }

    public static int right() {
        return RIGHT.size();
    }
}
