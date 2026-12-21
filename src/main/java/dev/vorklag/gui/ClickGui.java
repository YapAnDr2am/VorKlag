package dev.vorklag.gui;

import dev.vorklag.config.ConfigManager;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.module.ModuleManager;
import dev.vorklag.module.client.ClientSettings;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Fonts;
import dev.vorklag.util.Keys;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class ClickGui extends MouseScreen {
    private final Category[] cats = Category.values();
    private int tab = 0;                       // 0..cats-1 = categories, cats.length = Configs
    private Module open;
    private float scroll, maxScroll;
    private boolean prevLeft = true, prevRight = true, prevMenuKey = true, closing;
    private long closeStart;
    private Setting.Num dragging;
    private boolean scrollDrag;
    private int dragOffset;
    private Object listening;                  // Module (bind) or Setting.Key
    private boolean searchFocus;
    private String search = "";
    private final boolean[] prevKey = new boolean[350];
    private final long openedAt = System.currentTimeMillis();
    private Screen next;
    private List<String> profiles = new ArrayList<>();
    private long profilesAt;

    // per-frame state
    private DrawContext ctx;
    private TextRenderer tr;
    private int mx, my;
    private boolean clickL, clickR, left, inC, clip;
    private float t;

    public ClickGui() {
        super(Text.literal("VorKlag"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (closing && System.currentTimeMillis() - closeStart > 170) mc.setScreen(null);
        else if (next != null && !closing) mc.setScreen(next);
    }

    @Override
    public void removed() {
        ModuleManager.save();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = MathHelper.clamp(scroll - (float) verticalAmount * 18f, 0f, maxScroll);
        return true;
    }

    private void startClose() {
        if (!closing) {
            closing = true;
            closeStart = System.currentTimeMillis();
        }
    }

    // ------------------------------------------------------------ keyboard polling (no vanilla key events needed)
    private void syncKeys() {
        for (int k = 32; k <= 348; k++) prevKey[k] = Keys.down(k);
    }

    private void startListen(Object o) {
        listening = o;
        searchFocus = false;
        syncKeys();
    }

    private void pollListen() {
        for (int k = 32; k <= 348; k++) {
            boolean d = Keys.down(k);
            if (d && !prevKey[k]) {
                int v = k == 259 ? -1 : k;
                if (k != 256) {
                    if (listening instanceof Module m) m.bind = v;
                    else if (listening instanceof Setting.Key sk) sk.value = v;
                }
                listening = null;
                prevKey[k] = true;
                return;
            }
            prevKey[k] = d;
        }
    }

    private void pollSearch() {
        StringBuilder sb = new StringBuilder(search);
        int[][] ranges = {{65, 90}, {48, 57}, {32, 32}, {259, 259}, {256, 257}};
        for (int[] r : ranges) {
            for (int k = r[0]; k <= r[1]; k++) {
                boolean d = Keys.down(k);
                if (d && !prevKey[k]) {
                    if (k == 259) {
                        if (sb.length() > 0) sb.deleteCharAt(sb.length() - 1);
                    } else if (k == 256 || k == 257) {
                        searchFocus = false;
                    } else if (sb.length() < 20) {
                        sb.append(k >= 65 && k <= 90 ? Character.toLowerCase((char) k) : (char) k);
                    }
                }
                prevKey[k] = d;
            }
        }
        if (!sb.toString().equals(search)) {
            search = sb.toString();
            scroll = 0;
            open = null;
        }
    }

    // ------------------------------------------------------------ small widgets
    private boolean btn(int x, int y, int w, int h, String label, boolean active) {
        boolean hov = mx >= x && mx < x + w && my >= y && my < y + h && (!clip || inC);
        int bg = active ? Colors.lerp(Colors.shade(0.1f), Colors.accent(), 0.55f)
                : hov ? Colors.shade(0.17f) : Colors.shade(0.09f);
        Gfx.round(ctx, x, y, w, h, 3, bg);
        Gfx.textCenter(ctx, tr, label, x + w / 2, y + (h - 8) / 2, active ? 0xFF1A0F05 : 0xFFE6D5C0);
        return hov && clickL;
    }

    private void pill(int x, int y, float anim) {
        Gfx.round(ctx, x, y, 22, 10, 5, Colors.lerp(Colors.shade(0.12f), Colors.accent(), anim));
        int kx = x + 1 + (int) (12 * anim);
        Gfx.round(ctx, kx, y + 1, 8, 8, 4, 0xFFFFFFFF);
    }

    private String chip(Module m) {
        if (listening == m) return "[...]";
        if (m.bind <= 0) return "[-]";
        return "[" + Keys.name(m.bind) + (m.hold ? " H" : "") + "]";
    }

    // ------------------------------------------------------------ main render
    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        this.ctx = c;
        this.tr = mc.textRenderer;
        this.mx = mouseX;
        this.my = mouseY;
        long now = System.currentTimeMillis();
        t = (now % 6000L) / 6000f;
        float p = closing ? 1f - ease(Math.min(1f, (now - closeStart) / 170f)) : ease(Math.min(1f, (now - openedAt) / 220f));

        left = heldL;
        clickL = pendL;
        clickR = pendR;
        pendL = false;
        pendR = false;
        if (!left) dragging = null;
        if (closing) clickL = clickR = false;

        if (listening != null) pollListen();
        else if (searchFocus) pollSearch();

        ClientSettings cs = ClientSettings.INSTANCE;
        boolean mk = cs != null && Keys.down(cs.menuKey.value);
        if (mk && !prevMenuKey && listening == null && !searchFocus) startClose();
        prevMenuKey = mk;

        int w = Math.min(430, width - 12), h = Math.min(290, height - 12);
        int x = (width - w) / 2, y = (height - h) / 2 + (int) ((1f - p) * 16f);

        ctx.fill(0, 0, width, height, Colors.alpha(0x000000, (int) (140 * p)));
        Gfx.round(ctx, x - 1, y - 1, w + 2, h + 2, 6, Colors.alpha(Colors.accent(), 150));
        Gfx.round(ctx, x, y, w, h, 5, Colors.bg(248));
        int sbw = 92;
        ctx.fill(x + 1, y + 24, x + sbw, y + h - 1, Colors.lerp(Colors.base(), 0xFF000000, 0.35f));

        // ---- sidebar
        int ty = y + 32;
        boolean searching = !search.isEmpty();
        for (int i = 0; i < cats.length; i++) {
            ty = sideItem(x, ty, sbw, cats[i].label, tab == i && !searching, enabledCount(cats[i]), i);
        }
        ctx.fill(x + 8, ty + 2, x + sbw - 8, ty + 3, Colors.shade(0.12f));
        ty += 8;
        if (sideRaw(x, ty, sbw, "HUD Editor", false)) next = new HudEditor();
        ty += 22;
        if (sideRaw(x, ty, sbw, "Configs", tab == cats.length && !searching)) {
            tab = cats.length;
            open = null;
            scroll = 0;
            search = "";
        }
        Gfx.text(ctx, tr, "Menu: " + (cs == null ? "RSHIFT" : Keys.name(cs.menuKey.value)), x + 8, y + h - 24, 0xFF6F5E4B);
        Gfx.text(ctx, tr, "Panic: " + (cs == null ? "RCTRL" : Keys.name(cs.panicKey.value)), x + 8, y + h - 13, 0xFF6F5E4B);

        // ---- content
        int cx = x + sbw + 6, cy = y + 30, cw = w - sbw - 22, ch = h - 36;
        inC = mx >= cx && mx < cx + cw && my >= cy && my < cy + ch;
        int ry = cy - (int) scroll;
        int startRy = ry;
        ctx.enableScissor(cx, cy, cx + cw, cy + ch);
        clip = true;
        if (searching) {
            List<Module> found = new ArrayList<>();
            for (Module m : ModuleManager.MODULES) if (m.name.toLowerCase().contains(search)) found.add(m);
            ry = drawModules(found, cx, ry, cw);
            if (found.isEmpty()) Gfx.text(ctx, tr, "Nothing found", cx + 6, ry + 6, 0xFF9A8A78);
        } else if (tab == cats.length) {
            ry = drawConfigs(cx, ry, cw);
        } else if (open != null) {
            ry = drawSettings(open, cx, ry, cw);
        } else {
            ry = drawModules(ModuleManager.in(cats[tab]), cx, ry, cw);
        }
        clip = false;
        ctx.disableScissor();
        maxScroll = Math.max(0, (ry - startRy) - ch + 4);
        scroll = MathHelper.clamp(scroll, 0f, maxScroll);

        // ---- scrollbar: drag the thumb, tap the track to page, the wheel still works
        if (!left) scrollDrag = false;
        if (maxScroll > 0) {
            int bx = cx + cw + 5, bw = 7;
            int thumbH = Math.max(18, (int) (ch * (ch / (ch + maxScroll))));
            int travel = Math.max(1, ch - thumbH);
            int thumbY = cy + (int) (travel * (scroll / maxScroll));
            boolean overTrack = mx >= bx - 3 && mx < bx + bw + 3 && my >= cy && my < cy + ch;
            boolean overThumb = overTrack && my >= thumbY && my < thumbY + thumbH;
            if (clickL && overTrack) {
                if (overThumb) {
                    scrollDrag = true;
                    dragOffset = my - thumbY;
                } else {
                    scroll = MathHelper.clamp(scroll + (my < thumbY ? -ch * 0.8f : ch * 0.8f), 0f, maxScroll);
                }
            }
            if (scrollDrag && left) {
                float f = (my - dragOffset - cy) / (float) travel;
                scroll = MathHelper.clamp(f * maxScroll, 0f, maxScroll);
            }
            thumbY = cy + (int) (travel * (scroll / maxScroll));
            Gfx.round(ctx, bx, cy, bw, ch, 3, Colors.shade(0.06f));
            int thumbCol = scrollDrag || overThumb ? Colors.accent() : Colors.lerp(Colors.shade(0.28f), Colors.accent(), 0.4f);
            Gfx.round(ctx, bx, thumbY, bw, thumbH, 3, thumbCol);
        } else {
            scrollDrag = false;
        }

        // ---- title bar (on top)
        Gfx.round(ctx, x, y, w, 24, 5, Colors.lerp(Colors.base(), Colors.accent(), 0.16f));
        Gfx.accentLine(ctx, x + 2, y + 23, w - 4, 1);
        Gfx.gradientText(ctx, tr, "VorKlag Client", x + 9, y + 8, t, 0.05f);
        int sx = x + w - 176, sy = y + 4, sw = 120;
        boolean sHov = mx >= sx && mx < sx + sw && my >= sy && my < sy + 16;
        if (clickL) {
            if (sHov && !searchFocus) {
                searchFocus = true;
                listening = null;
                syncKeys();
            } else if (!sHov) {
                searchFocus = false;
            }
        }
        Gfx.round(ctx, sx, sy, sw, 16, 3, Colors.shade(searchFocus ? 0.12f : 0.05f));
        boolean caret = searchFocus && (now / 450L) % 2 == 0;
        String shown = search.isEmpty() && !searchFocus ? "Search..." : search + (caret ? "_" : "");
        Gfx.text(ctx, tr, shown, sx + 5, sy + 4, search.isEmpty() ? 0xFF8A7A68 : 0xFFFFFFFF);
        if (btn(x + w - 44, y + 4, 18, 16, "^", false)) scroll = MathHelper.clamp(scroll - 34f, 0f, maxScroll);
        if (btn(x + w - 24, y + 4, 18, 16, "v", false)) scroll = MathHelper.clamp(scroll + 34f, 0f, maxScroll);
    }

    private static float ease(float x) {
        return 1f - (1f - x) * (1f - x);
    }

    private int enabledCount(Category c) {
        int n = 0;
        for (Module m : ModuleManager.in(c)) if (m.enabled && !m.alwaysOn) n++;
        return n;
    }

    private int sideItem(int x, int ty, int sbw, String label, boolean sel, int count, int index) {
        if (sideRaw(x, ty, sbw, label, sel)) {
            tab = index;
            open = null;
            scroll = 0;
            search = "";
        }
        if (count > 0) Gfx.textRight(ctx, tr, String.valueOf(count), x + sbw - 8, ty + 7, Colors.accent());
        return ty + 22;
    }

    private boolean sideRaw(int x, int ty, int sbw, String label, boolean sel) {
        boolean hov = mx >= x && mx < x + sbw && my >= ty && my < ty + 20;
        if (sel) ctx.fill(x + 1, ty, x + sbw, ty + 20, Colors.lerp(Colors.base(), Colors.accent(), 0.2f));
        else if (hov) ctx.fill(x + 1, ty, x + sbw, ty + 20, Colors.shade(0.07f));
        if (sel) ctx.fill(x + 1, ty, x + 3, ty + 20, Colors.accent());
        Gfx.text(ctx, tr, label, x + 12, ty + 6, sel ? 0xFFFFFFFF : 0xFFB8A48E);
        return hov && clickL;
    }

    // ------------------------------------------------------------ module rows
    private int drawModules(List<Module> list, int cx, int ry, int cw) {
        for (Module m : list) {
            int rh = 22;
            boolean hov = inC && my >= ry && my < ry + rh - 2;
            m.anim += ((m.enabled ? 1f : 0f) - m.anim) * 0.22f;
            int bg = Colors.lerp(hov ? Colors.shade(0.09f) : Colors.shade(0.05f), Colors.lerp(Colors.base(), Colors.accent(), 0.28f), m.anim);
            Gfx.round(ctx, cx, ry, cw, rh - 2, 3, bg);
            if (m.anim > 0.02f) ctx.fill(cx, ry + 3, cx + 2, ry + rh - 5, Colors.mulAlpha(Colors.gradient(t + ry * 0.003f), m.anim));
            Gfx.text(ctx, tr, m.name, cx + 9, ry + 7, m.enabled || m.alwaysOn ? 0xFFFFFFFF : 0xFFB8A48E);

            boolean hasS = !m.settings.isEmpty();
            int gearX = cx + cw - 56;
            boolean gear = hasS && mx >= gearX - 4 && mx < gearX + 24;
            if (hasS) Gfx.text(ctx, tr, "...", gearX, ry + 5, hov && gear ? 0xFFFFFFFF : 0xFF8A7A68);
            boolean onChip = false;
            if (!m.alwaysOn) {
                String ch = chip(m);
                int cwid = Fonts.width(tr, ch);
                int chipX = cx + cw - 64 - cwid;
                onChip = mx >= chipX - 3 && mx < chipX + cwid + 3;
                Gfx.text(ctx, tr, ch, chipX, ry + 7, listening == m ? Colors.accent() : (hov && onChip ? 0xFFFFFFFF : 0xFF8A7A68));
                pill(cx + cw - 30, ry + 6, m.anim);
            }
            if (hov) {
                if (clickL) {
                    if (!m.alwaysOn && onChip) startListen(m);
                    else if (gear || m.alwaysOn) {
                        open = m;
                        scroll = 0;
                    } else m.toggle();
                } else if (clickR) {
                    if (!m.alwaysOn && onChip) m.hold = !m.hold;
                    else if (hasS) {
                        open = m;
                        scroll = 0;
                    }
                }
            }
            ry += rh;
        }
        return ry;
    }

    // ------------------------------------------------------------ settings view
    private int drawSettings(Module om, int cx, int ry, int cw) {
        boolean hovB = inC && my >= ry && my < ry + 20;
        Gfx.round(ctx, cx, ry, cw, 20, 3, hovB ? Colors.shade(0.14f) : Colors.shade(0.08f));
        Gfx.text(ctx, tr, "<  " + om.name, cx + 9, ry + 6, 0xFFFFFFFF);
        if (hovB && clickL) {
            open = null;
            scroll = 0;
        }
        ry += 24;
        boolean consumedR = false;
        for (Setting s : om.settings) {
            if (s instanceof Setting.Bool b) {
                boolean hov = inC && my >= ry && my < ry + 18;
                b.anim += ((b.value ? 1f : 0f) - b.anim) * 0.25f;
                Gfx.round(ctx, cx, ry, cw, 18, 3, hov ? Colors.shade(0.09f) : Colors.shade(0.05f));
                Gfx.text(ctx, tr, b.name, cx + 9, ry + 5, 0xFFE6D5C0);
                pill(cx + cw - 30, ry + 4, b.anim);
                if (hov && clickL) b.value = !b.value;
                ry += 20;
            } else if (s instanceof Setting.Mode md) {
                boolean hov = inC && my >= ry && my < ry + 18;
                Gfx.round(ctx, cx, ry, cw, 18, 3, hov ? Colors.shade(0.09f) : Colors.shade(0.05f));
                Gfx.text(ctx, tr, md.name, cx + 9, ry + 5, 0xFFE6D5C0);
                Gfx.textRight(ctx, tr, "< " + md.get() + " >", cx + cw - 8, ry + 5, Colors.gradient(t));
                if (hov && clickL) md.next();
                if (hov && clickR) {
                    md.prev();
                    consumedR = true;
                }
                ry += 20;
            } else if (s instanceof Setting.Key sk) {
                boolean hov = inC && my >= ry && my < ry + 18;
                Gfx.round(ctx, cx, ry, cw, 18, 3, hov ? Colors.shade(0.09f) : Colors.shade(0.05f));
                Gfx.text(ctx, tr, sk.name, cx + 9, ry + 5, 0xFFE6D5C0);
                String label = listening == sk ? "[...]" : "[" + Keys.name(sk.value) + "]";
                Gfx.textRight(ctx, tr, label, cx + cw - 8, ry + 5, listening == sk ? 0xFFFFFFFF : Colors.accent());
                if (hov && clickL) startListen(sk);
                ry += 20;
            } else if (s instanceof Setting.Num n) {
                int rh = 28;
                boolean hov = inC && my >= ry && my < ry + rh - 2;
                n.shown += ((float) n.value - n.shown) * 0.3f;
                Gfx.round(ctx, cx, ry, cw, rh - 2, 3, hov ? Colors.shade(0.09f) : Colors.shade(0.05f));
                Gfx.text(ctx, tr, n.name, cx + 9, ry + 4, 0xFFE6D5C0);
                Gfx.textRight(ctx, tr, n.display(), cx + cw - 8, ry + 4, 0xFFFFFFFF);
                int tx = cx + 9, tw = cw - 18, tY = ry + 17;
                ctx.fill(tx, tY, tx + tw, tY + 4, Colors.shade(0.13f));
                float frac = (float) ((n.shown - n.min) / (n.max - n.min));
                frac = MathHelper.clamp(frac, 0f, 1f);
                int fw = (int) (tw * frac);
                if (fw > 0) Gfx.hgrad(ctx, tx, tY, fw, 4, t, 0.5f, 255);
                ctx.fill(tx + fw - 2, tY - 2, tx + fw + 2, tY + 6, 0xFFFFFFFF);
                if (hov && clickL) dragging = n;
                if (dragging == n && left) {
                    float f = MathHelper.clamp((mx - tx) / (float) tw, 0f, 1f);
                    n.set(n.min + f * (n.max - n.min));
                }
                ry += rh;
            }
        }
        // right click anywhere else in the settings view closes it (mode rows use it for "previous")
        if (clickR && inC && !consumedR) {
            open = null;
            scroll = 0;
        }
        return ry;
    }

    // ------------------------------------------------------------ configs tab
    private int drawConfigs(int cx, int ry, int cw) {
        long now = System.currentTimeMillis();
        if (now - profilesAt > 800) {
            profiles = ConfigManager.list();
            profilesAt = now;
        }
        Gfx.text(ctx, tr, "Profiles" + (ConfigManager.active.isEmpty() ? "" : "   active: " + ConfigManager.active), cx + 4, ry + 3, 0xFFE6D5C0);
        ry += 16;
        if (btn(cx, ry, 130, 18, "Save as new profile", false)) {
            ConfigManager.save(ConfigManager.nextName());
            profilesAt = 0;
        }
        ry += 24;
        for (String name : profiles) {
            Gfx.round(ctx, cx, ry, cw, 20, 3, name.equals(ConfigManager.active) ? Colors.lerp(Colors.base(), Colors.accent(), 0.25f) : Colors.shade(0.05f));
            Gfx.text(ctx, tr, name, cx + 8, ry + 6, 0xFFFFFFFF);
            if (btn(cx + cw - 124, ry + 2, 38, 16, "Load", false)) ConfigManager.load(name);
            if (btn(cx + cw - 82, ry + 2, 38, 16, "Save", false)) ConfigManager.save(name);
            if (btn(cx + cw - 40, ry + 2, 36, 16, "Del", false)) {
                ConfigManager.delete(name);
                profilesAt = 0;
            }
            ry += 22;
        }
        if (profiles.isEmpty()) Gfx.text(ctx, tr, "No profiles yet", cx + 4, ry + 2, 0xFF9A8A78);
        ry += 14;
        Gfx.text(ctx, tr, "Chat: /vk config save|load|delete <name>", cx + 4, ry, 0xFF8A7A68);
        Gfx.text(ctx, tr, "Profiles do not include menu/panic keys or theme.", cx + 4, ry + 11, 0xFF8A7A68);
        return ry + 26;
    }
}
