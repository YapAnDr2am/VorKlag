package dev.vorklag.util;

import dev.vorklag.module.client.ClientSettings;

public final class Theme {
    public static final String[] NAMES = {"Orange", "Purple", "Ocean", "Sunset", "Rainbow"};
    private static final int[][] C = {
            {0xFF6A00, 0xFFB347},
            {0x8B5CF6, 0x22D3EE},
            {0x2563EB, 0x67E8F9},
            {0xF43F5E, 0xFB923C},
            {0xFF6A00, 0xFFB347}
    };

    private Theme() {
    }

    public static int index() {
        ClientSettings cs = ClientSettings.INSTANCE;
        return cs == null ? 0 : cs.theme.index;
    }

    public static int a() {
        return C[index()][0];
    }

    public static int b() {
        return C[index()][1];
    }

    public static boolean rainbow() {
        return index() == 4;
    }
}
