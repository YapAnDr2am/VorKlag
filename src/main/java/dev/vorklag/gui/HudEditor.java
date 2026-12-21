package dev.vorklag.gui;

import dev.vorklag.hud.HudElement;
import dev.vorklag.hud.HudManager;
import dev.vorklag.module.ModuleManager;
import dev.vorklag.module.client.ClientSettings;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Fonts;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

/** Drag blocks, resize them (corner handle, wheel, buttons), toggle and style them. */
public class HudEditor extends MouseScreen {
    private HudElement sel, drag;
    private boolean resizing;
    private int grabX, grabY;
    private boolean prevLeft = true;
    private DrawContext ctx;
    private TextRenderer tr;
    private int mx, my;
    private boolean clickL, left;

    public HudEditor() {
        super(Text.literal("HUD Editor"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        ModuleManager.save();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (sel != null) sel.scale = MathHelper.clamp(sel.scale + (float) verticalAmount * 0.05f, 0.5f, 2f);
        return true;
    }

    private boolean btn(int x, int y, int w, int h, String label, boolean active) {
        boolean hov = mx >= x && mx < x + w && my >= y && my < y + h;
        int bg = active ? Colors.lerp(Colors.shade(0.1f), Colors.accent(), 0.55f)
                : hov ? Colors.shade(0.16f) : Colors.shade(0.08f);
        Gfx.round(ctx, x, y, w, h, 3, bg);
        Gfx.textCenter(ctx, tr, label, x + w / 2, y + (h - 8) / 2, active ? 0xFF1A0F05 : 0xFFE6D5C0);
        return hov && clickL;
    }

    private void place(HudElement e, int x, int y, int pw, int ph) {
        int sw = width, sh = height;
        boolean right = x + pw / 2 > sw / 2;
        boolean bottom = y + ph / 2 > sh / 2;
        e.anchor = (right ? 1 : 0) | (bottom ? 2 : 0);
        e.ox = right ? sw - (x + pw) : x;
        e.oy = bottom ? sh - (y + ph) : y;
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        this.ctx = c;
        this.tr = mc.textRenderer;
        this.mx = mouseX;
        this.my = mouseY;
        left = heldL;
        clickL = pendL;
        pendL = false;
        pendR = false;
        if (!left) {
            drag = null;
            resizing = false;
        }

        ctx.fill(0, 0, width, height, 0x55000000);
        ctx.fill(width / 2, 0, width / 2 + 1, height, 0x22FFFFFF);
        ctx.fill(0, height / 2, width, height / 2 + 1, 0x22FFFFFF);

        // toolbar geometry (needed first so clicks on it don't grab blocks)
        int tw = Math.min(width - 12, 460), tx = (width - tw) / 2;
        int rowsN = 1, cx = 0;
        for (HudElement e : HudManager.ELEMENTS) {
            int cw = Fonts.width(tr, e.name) + 10;
            if (cx + cw > tw - 12) {
                rowsN++;
                cx = 0;
            }
            cx += cw + 3;
        }
        int th = 10 + rowsN * 17 + 2 * 21 + 6;
        int ty = height - th - 6;

        // draw blocks
        for (HudElement e : HudManager.ELEMENTS) {
            if (e.enabled) HudManager.drawElement(ctx, tr, e, true, width, height);
        }

        // interaction with blocks
        boolean overToolbar = mx >= tx && mx < tx + tw && my >= ty && my < ty + th;
        if (clickL && !overToolbar) {
            boolean handled = false;
            if (sel != null && sel.enabled) {
                int[] r = sel.rect(width, height);
                int hx = (sel.anchor & 1) != 0 ? r[0] - 4 : r[0] + r[2] - 4;
                int hy = (sel.anchor & 2) != 0 ? r[1] - 4 : r[1] + r[3] - 4;
                if (mx >= hx && mx < hx + 10 && my >= hy && my < hy + 10) {
                    resizing = true;
                    handled = true;
                }
            }
            if (!handled) {
                HudElement hit = null;
                for (int i = HudManager.ELEMENTS.size() - 1; i >= 0; i--) {
                    HudElement e = HudManager.ELEMENTS.get(i);
                    if (!e.enabled || e.w <= 0) continue;
                    int[] r = e.rect(width, height);
                    if (mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3]) {
                        hit = e;
                        grabX = mx - r[0];
                        grabY = my - r[1];
                        break;
                    }
                }
                sel = hit;
                drag = hit;
            }
        }
        if (left && drag != null && !resizing) {
            int[] r = drag.rect(width, height);
            int nx = MathHelper.clamp(mx - grabX, 0, Math.max(0, width - r[2]));
            int ny = MathHelper.clamp(my - grabY, 0, Math.max(0, height - r[3]));
            if (Math.abs(nx) < 6) nx = 0;
            if (Math.abs(nx + r[2] - width) < 6) nx = width - r[2];
            if (Math.abs(nx + r[2] / 2 - width / 2) < 5) nx = width / 2 - r[2] / 2;
            if (Math.abs(ny) < 6) ny = 0;
            if (Math.abs(ny + r[3] - height) < 6) ny = height - r[3];
            if (Math.abs(ny + r[3] / 2 - height / 2) < 5) ny = height / 2 - r[3] / 2;
            place(drag, nx, ny, r[2], r[3]);
        }
        if (left && resizing && sel != null && sel.w > 0) {
            int[] r = sel.rect(width, height);
            int cornerX = (sel.anchor & 1) != 0 ? r[0] + r[2] : r[0];
            float ns = Math.abs(mx - cornerX) / (sel.w * HudManager.globalScale());
            sel.scale = MathHelper.clamp(ns, 0.5f, 2f);
        }

        // outlines + handle
        int accent = Colors.accent();
        for (HudElement e : HudManager.ELEMENTS) {
            if (!e.enabled || e.w <= 0) continue;
            int[] r = e.rect(width, height);
            boolean hov = mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
            int col = e == sel ? accent : hov ? 0xAAFFFFFF : 0x55FFFFFF;
            Gfx.border(ctx, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, col);
            if (e == sel) {
                int hx = (e.anchor & 1) != 0 ? r[0] - 4 : r[0] + r[2] - 4;
                int hy = (e.anchor & 2) != 0 ? r[1] - 4 : r[1] + r[3] - 4;
                ctx.fill(hx, hy, hx + 8, hy + 8, accent);
                Gfx.text(ctx, tr, e.name, r[0], Math.max(2, r[1] - 11), 0xFFFFFFFF);
            }
        }

        // toolbar
        Gfx.round(ctx, tx, ty, tw, th, 5, Colors.bg(235));
        Gfx.accentLine(ctx, tx + 3, ty, tw - 6, 1);
        int px = tx + 6, py = ty + 7, rowX = 0;
        for (HudElement e : HudManager.ELEMENTS) {
            int cw = Fonts.width(tr, e.name) + 10;
            if (rowX + cw > tw - 12) {
                rowX = 0;
                py += 17;
            }
            if (btn(px + rowX, py, cw, 15, e.name, e.enabled)) {
                e.enabled = !e.enabled;
                sel = e;
            }
            rowX += cw + 3;
        }
        py += 19;

        if (sel == null) {
            Gfx.text(ctx, tr, "Drag blocks. Tap a block to select. Tap a name to show/hide.", px, py + 5, 0xFF9A8A78);
        } else {
            HudElement e = sel;
            Gfx.text(ctx, tr, e.name, px, py + 6, 0xFFFFFFFF);
            int bx = px + 96;
            if (btn(bx, py, 16, 17, "-", false)) e.scale = Math.max(0.5f, e.scale - 0.05f);
            Gfx.textCenter(ctx, tr, String.format("%.2f", e.scale), bx + 38, py + 5, 0xFFFFFFFF);
            if (btn(bx + 60, py, 16, 17, "+", false)) e.scale = Math.min(2f, e.scale + 0.05f);
            if (btn(bx + 84, py, 78, 17, "BG: " + HudElement.BG_MODES[e.bgMode], false)) e.bgMode = (e.bgMode + 1) % 3;
            if (btn(bx + 166, py, 16, 17, "-", false)) e.bgAlpha = Math.max(0, e.bgAlpha - 15);
            Gfx.textCenter(ctx, tr, String.valueOf(e.bgAlpha), bx + 194, py + 5, 0xFFFFFFFF);
            if (btn(bx + 208, py, 16, 17, "+", false)) e.bgAlpha = Math.min(255, e.bgAlpha + 15);
        }
        py += 21;

        int x = px;
        if (btn(x, py, 50, 17, "Reset", false) && sel != null) sel.reset();
        x += 54;
        if (btn(x, py, 62, 17, "Reset all", false)) HudManager.resetAll();
        x += 66;
        ClientSettings cs = ClientSettings.INSTANCE;
        if (btn(x, py, 16, 17, "-", false) && cs != null) cs.hudScale.set(cs.hudScale.value - 0.05);
        Gfx.textCenter(ctx, tr, "Global " + (cs == null ? "1.00" : cs.hudScale.display()), x + 52, py + 5, 0xFFE6D5C0);
        if (btn(x + 88, py, 16, 17, "+", false) && cs != null) cs.hudScale.set(cs.hudScale.value + 0.05);
        if (btn(tx + tw - 56, py, 50, 17, "Done", true)) MinecraftClient.getInstance().setScreen(new ClickGui());
    }
}
