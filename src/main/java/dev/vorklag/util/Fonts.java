package dev.vorklag.util;

import dev.vorklag.module.client.ClientSettings;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Selectable HUD/menu fonts (vorklag:<id> font definitions in assets/vorklag/font/). */
public final class Fonts {
    public static final String[] NAMES = {"Default", "Anton", "Poppins", "Russo One", "Custom"};
    private static final String[] IDS = {null, "anton", "poppins", "russoone", "custom"};
    private static final Style[] STYLES = new Style[NAMES.length];

    private Fonts() {
    }

    private static int index() {
        ClientSettings cs = ClientSettings.INSTANCE;
        int i = cs == null ? 0 : cs.font.index;
        return i < 0 || i >= NAMES.length ? 0 : i;
    }

    private static Style style(int i) {
        if (i == 0) return Style.EMPTY;
        if (STYLES[i] == null) {
            STYLES[i] = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("vorklag", IDS[i])));
        }
        return STYLES[i];
    }

    public static Text of(String s) {
        int i = index();
        return i == 0 ? Text.literal(s) : Text.literal(s).setStyle(style(i));
    }

    public static int width(TextRenderer tr, String s) {
        return tr.getWidth(of(s));
    }
}
