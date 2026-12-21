package dev.vorklag.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Receives clicks through the normal screen events (works on desktop and on touch launchers). */
public abstract class MouseScreen extends Screen {
    protected boolean pendL, pendR, heldL, heldR;

    protected MouseScreen(Text title) {
        super(title);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int b = click.button();
        if (b == 0) {
            pendL = true;
            heldL = true;
        } else if (b == 1) {
            pendR = true;
            heldR = true;
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        int b = click.button();
        if (b == 0) heldL = false;
        else if (b == 1) heldR = false;
        return true;
    }
}
