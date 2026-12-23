package dev.vorklag.hud;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.module.ModuleManager;
import dev.vorklag.module.combat.AttackAura;
import dev.vorklag.module.render.Hud;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Fonts;
import dev.vorklag.util.Cps;
import dev.vorklag.util.Notifications;
import dev.vorklag.util.Session;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

public final class HudElements {
    private HudElements() {
    }

    private static final int TXT = 0xFFE6D5C0;
    private static final int DARK = 0xFF1A0F05;

    private static float time() {
        return (System.currentTimeMillis() % 5000L) / 5000f;
    }

    // ------------------------------------------------------------------ Watermark
    public static class Watermark extends HudElement {
        public Watermark() {
            super("watermark", "Watermark", 0, 10, 10, true);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            w = Fonts.width(tr, "VorKlag Client") + 16;
            h = 20;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            Gfx.panel(ctx, this, 0, 0, w, h);
            Gfx.accentLine(ctx, 2, 0, w - 4, 2);
            Gfx.gradientText(ctx, tr, "VorKlag Client", 8, 7, time(), 0.05f);
        }
    }

    // ------------------------------------------------------------------ Info
    public static class Info extends HudElement {
        private String l1 = "", l2 = "", l3 = "";

        public Info() {
            super("info", "Info", 0, 10, 36, true);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            ClientPlayerEntity p = mc.player;
            if (p == null) {
                w = 0;
                h = 0;
                return;
            }
            int ping = 0;
            var nh = mc.getNetworkHandler();
            if (nh != null) {
                var e = nh.getPlayerListEntry(p.getUuid());
                if (e != null) ping = e.getLatency();
            }
            l1 = "FPS " + mc.getCurrentFps() + "   Ping " + ping;
            l2 = "XYZ " + (int) Math.floor(p.getX()) + " " + (int) Math.floor(p.getY()) + " " + (int) Math.floor(p.getZ());
            l3 = "Sprint " + (p.isSprinting() ? "ON" : "OFF");
            w = Math.max(Math.max(Fonts.width(tr, l1), Fonts.width(tr, l2)), Fonts.width(tr, l3)) + 16;
            h = 41;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            Gfx.panel(ctx, this, 0, 0, w, h);
            Gfx.text(ctx, tr, l1, 8, 6, TXT);
            Gfx.text(ctx, tr, l2, 8, 17, TXT);
            Gfx.text(ctx, tr, l3, 8, 28, l3.endsWith("ON") ? Colors.accent() : 0xFF9A8A78);
        }
    }

    // ------------------------------------------------------------------ Module list
    public static class ModuleList extends HudElement {
        private static final class Row {
            String label;
            int rw;
            float anim;
        }

        private final List<Row> rows = new ArrayList<>();

        public ModuleList() {
            super("modulelist", "Module List", 1, 8, 8, true);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            rows.clear();
            for (Module m : ModuleManager.MODULES) {
                if (m.category == Category.CLIENT || m instanceof Hud) continue;
                m.listAnim += ((m.enabled ? 1f : 0f) - m.listAnim) * 0.2f;
                if (m.listAnim < 0.02f) {
                    m.listAnim = 0f;
                    continue;
                }
                Row r = new Row();
                r.label = m.suffix() != null ? m.name + " " + m.suffix() : m.name;
                r.rw = Fonts.width(tr, r.label) + 10;
                r.anim = Math.min(1f, m.listAnim);
                rows.add(r);
            }
            if (rows.isEmpty() && preview) {
                for (String s : new String[]{"AttackAura Silent", "Scaffold", "ESP", "Sprint"}) {
                    Row r = new Row();
                    r.label = s;
                    r.rw = Fonts.width(tr, s) + 10;
                    r.anim = 1f;
                    rows.add(r);
                }
            }
            rows.sort((a, b) -> b.rw - a.rw);
            int mw = 0;
            float mh = 0;
            for (Row r : rows) {
                mw = Math.max(mw, r.rw);
                mh += 14 * r.anim;
            }
            w = mw;
            h = rows.isEmpty() ? 0 : Math.max(1, (int) Math.ceil(mh));
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            boolean right = alignRight();
            float t = time();
            float y = 0;
            int i = 0;
            for (Row r : rows) {
                int ry = (int) y;
                int x0 = right ? w - r.rw : 0;
                int off = (int) ((1f - r.anim) * (r.rw + 8) * (right ? 1 : -1));
                int col = Colors.mulAlpha(Colors.gradient(t + i * 0.07f), r.anim);
                ctx.fill(x0 + off, ry, x0 + off + r.rw, ry + 14, Colors.bg((int) (bgAlpha * r.anim)));
                if (right) ctx.fill(x0 + off + r.rw - 2, ry, x0 + off + r.rw, ry + 14, col);
                else ctx.fill(x0 + off, ry, x0 + off + 2, ry + 14, col);
                Gfx.text(ctx, tr, r.label, x0 + off + (right ? 4 : 6), ry + 3, col);
                y += 14 * r.anim;
                i++;
            }
        }
    }

    // ------------------------------------------------------------------ Armor
    public static class Armor extends HudElement {
        public Armor() {
            super("armor", "Armor", 0, 10, 76, true);
        }

        private ItemStack slot(int i) {
            ClientPlayerEntity p = mc.player;
            return switch (i) {
                case 0 -> p.getEquippedStack(EquipmentSlot.HEAD);
                case 1 -> p.getEquippedStack(EquipmentSlot.CHEST);
                case 2 -> p.getEquippedStack(EquipmentSlot.LEGS);
                case 3 -> p.getEquippedStack(EquipmentSlot.FEET);
                default -> p.getMainHandStack();
            };
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            if (mc.player == null) {
                w = 0;
                h = 0;
                return;
            }
            boolean any = false;
            for (int i = 0; i < 5; i++) any |= !slot(i).isEmpty();
            if (!any && !preview) {
                w = 0;
                h = 0;
                return;
            }
            w = 98;
            h = 5 * 18 + 6;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            Gfx.panel(ctx, this, 0, 0, w, h);
            for (int i = 0; i < 5; i++) {
                ItemStack s = slot(i);
                int y = 3 + i * 18;
                if (s.isEmpty()) {
                    ctx.fill(4, y, 20, y + 16, 0x22FFFFFF);
                    continue;
                }
                ctx.drawItem(s, 4, y);
                if (s.isDamageable()) {
                    int max = s.getMaxDamage();
                    int left = max - s.getDamage();
                    float f = Math.max(0f, Math.min(1f, left / (float) max));
                    int col = f > 0.5f ? 0xFF4CAF50 : f > 0.2f ? 0xFFE3B341 : 0xFFE5484D;
                    ctx.fill(24, y + 6, 62, y + 10, 0xFF3A2A1C);
                    ctx.fill(24, y + 6, 24 + (int) (38 * f), y + 10, col);
                    Gfx.text(ctx, tr, String.valueOf(left), 66, y + 4, f <= 0.2f ? 0xFFFF7A7A : TXT);
                } else if (s.getCount() > 1) {
                    Gfx.text(ctx, tr, "x" + s.getCount(), 26, y + 4, TXT);
                }
            }
        }
    }

    // ------------------------------------------------------------------ Effects
    public static class Effects extends HudElement {
        private static final class ERow {
            String name, time;
            int color;
            boolean low;
        }

        private final List<ERow> rows = new ArrayList<>();

        public Effects() {
            super("effects", "Effects", 1, 8, 150, true);
        }

        private static String fmt(int ticks) {
            int s = Math.max(0, ticks / 20);
            return (s / 60) + ":" + String.format("%02d", s % 60);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            rows.clear();
            if (mc.player != null) {
                List<StatusEffectInstance> list = new ArrayList<>(mc.player.getStatusEffects());
                list.sort((a, b) -> b.getDuration() - a.getDuration());
                for (StatusEffectInstance e : list) {
                    ERow r = new ERow();
                    var type = e.getEffectType().value();
                    r.name = type.getName().getString() + (e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "");
                    r.time = e.isInfinite() ? "inf" : fmt(e.getDuration());
                    r.color = 0xFF000000 | type.getColor();
                    r.low = !e.isInfinite() && e.getDuration() < 200;
                    rows.add(r);
                }
            }
            if (rows.isEmpty() && preview) {
                String[][] s = {{"Speed 2", "0:42"}, {"Strength", "1:05"}, {"Regeneration", "0:08"}};
                int[] c = {0xFF5CC8E8, 0xFFC0392B, 0xFFFF6FA5};
                for (int i = 0; i < 3; i++) {
                    ERow r = new ERow();
                    r.name = s[i][0];
                    r.time = s[i][1];
                    r.color = c[i];
                    r.low = i == 2;
                    rows.add(r);
                }
            }
            if (rows.isEmpty()) {
                w = 0;
                h = 0;
                return;
            }
            int mw = 0;
            for (ERow r : rows) mw = Math.max(mw, Fonts.width(tr, r.name) + Fonts.width(tr, r.time) + 40);
            w = Math.max(90, mw);
            h = rows.size() * 16 + 6;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            Gfx.panel(ctx, this, 0, 0, w, h);
            boolean blink = (System.currentTimeMillis() / 300L) % 2 == 0;
            for (int i = 0; i < rows.size(); i++) {
                ERow r = rows.get(i);
                int y = 4 + i * 16;
                ctx.fill(6, y + 1, 14, y + 9, r.color);
                Gfx.text(ctx, tr, r.name, 20, y + 1, TXT);
                int tc = r.low ? (blink ? 0xFFFF5C5C : 0xFFAA3A3A) : 0xFFFFFFFF;
                Gfx.textRight(ctx, tr, r.time, w - 6, y + 1, tc);
            }
        }
    }

    // ------------------------------------------------------------------ Target HUD
    public static class TargetHud extends HudElement {
        private LivingEntity last;
        private long lastSeen;
        private float shown = 1f;

        public TargetHud() {
            super("target", "Target HUD", 2, 10, 84, true);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            AttackAura aa = AttackAura.INSTANCE;
            LivingEntity t = aa != null && aa.enabled ? aa.target : null;
            long now = System.currentTimeMillis();
            if (t != null) {
                last = t;
                lastSeen = now;
            }
            boolean visible = preview || (last != null && last.isAlive() && now - lastSeen < 2500L);
            w = visible ? 150 : 0;
            h = visible ? 44 : 0;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            boolean fake = last == null || !last.isAlive() || System.currentTimeMillis() - lastSeen >= 2500L;
            String name = fake ? "Steve" : last.getName().getString();
            float hp = fake ? 14f : last.getHealth();
            float max = fake ? 20f : Math.max(1f, last.getMaxHealth());
            int armor = fake ? 12 : last.getArmor();
            float frac = Math.max(0f, Math.min(1f, hp / max));
            shown += (frac - shown) * 0.15f;
            ClientPlayerEntity p = mc.player;
            boolean winning = p == null || p.getHealth() >= hp;

            Gfx.panel(ctx, this, 0, 0, w, h);
            Gfx.accentLine(ctx, 2, 0, w - 4, 1);
            Gfx.text(ctx, tr, name, 8, 6, 0xFFFFFFFF);
            Gfx.textRight(ctx, tr, winning ? "Winning" : "Losing", w - 8, 6, winning ? Colors.accent() : 0xFFFF6B6B);
            ctx.fill(8, 19, w - 8, 25, 0xFF3A2A1C);
            Gfx.hgrad(ctx, 8, 19, Math.max(1, (int) ((w - 16) * shown)), 6, time(), 0.5f, 255);
            Gfx.text(ctx, tr, "HP " + String.format("%.1f", hp) + "   Armor " + armor, 8, 29, TXT);
        }
    }

    // ------------------------------------------------------------------ Keystrokes
    public static class Keystrokes extends HudElement {
        public Keystrokes() {
            super("keystrokes", "Keystrokes", 2, 10, 10, true);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            w = 84;
            h = 70;
        }

        private void key(DrawContext ctx, TextRenderer tr, int x, int y, int kw, int kh, String label, boolean down) {
            int bg = down ? Colors.alpha(Colors.gradient(time() + x * 0.01f), 240) : Colors.bg(bgAlpha);
            Gfx.round(ctx, x, y, kw, kh, 3, bg);
            Gfx.textCenter(ctx, tr, label, x + kw / 2, y + (kh - 8) / 2, down ? DARK : TXT);
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            var o = mc.options;
            key(ctx, tr, 29, 0, 26, 22, "W", o.forwardKey.isPressed());
            key(ctx, tr, 0, 25, 26, 22, "A", o.leftKey.isPressed());
            key(ctx, tr, 29, 25, 26, 22, "S", o.backKey.isPressed());
            key(ctx, tr, 58, 25, 26, 22, "D", o.rightKey.isPressed());
            key(ctx, tr, 0, 50, 40, 20, "LMB " + Cps.left(), mc.options.attackKey.isPressed());
            key(ctx, tr, 44, 50, 40, 20, "RMB " + Cps.right(), mc.options.useKey.isPressed());
        }
    }

    // ------------------------------------------------------------------ Session stats
    public static class SessionStats extends HudElement {
        public SessionStats() {
            super("session", "Session Stats", 3, 8, 8, true);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            w = 100;
            h = 56;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            Gfx.panel(ctx, this, 0, 0, w, h);
            Gfx.gradientText(ctx, tr, "Session", 8, 5, time(), 0.08f);
            Gfx.text(ctx, tr, "Kills   " + Session.kills, 8, 18, TXT);
            Gfx.text(ctx, tr, "Time   " + Session.time(), 8, 29, TXT);
            Gfx.text(ctx, tr, "Damage   " + (int) Session.damage, 8, 40, TXT);
        }
    }

    // ------------------------------------------------------------------ Combo counter
    public static class ComboCounter extends HudElement {
        public ComboCounter() {
            super("combo", "Combo Counter", 0, 10, 190, true);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            int c = Session.combo();
            if (c <= 0 && !preview) {
                w = 0;
                h = 0;
                return;
            }
            w = Fonts.width(tr, "Combo " + Math.max(c, 5)) + 18;
            h = 20;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            int c = Session.combo();
            Gfx.panel(ctx, this, 0, 0, w, h);
            Gfx.accentLine(ctx, 2, 0, w - 4, 1);
            Gfx.gradientText(ctx, tr, "Combo " + (c > 0 ? c : 5), 9, 6, time(), 0.06f);
        }
    }

    // ------------------------------------------------------------------ Inventory HUD
    public static class InventoryHud extends HudElement {
        public InventoryHud() {
            super("inventory", "Inventory", 0, 10, 240, false);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            if (mc.player == null) {
                w = 0;
                h = 0;
                return;
            }
            w = 9 * 18 + 8;
            h = 3 * 18 + 8;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            Gfx.panel(ctx, this, 0, 0, w, h);
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 9; c++) {
                    ItemStack s = mc.player.getInventory().getStack(9 + r * 9 + c);
                    int x = 4 + c * 18, y = 4 + r * 18;
                    ctx.fill(x, y, x + 16, y + 16, 0x18FFFFFF);
                    if (!s.isEmpty()) {
                        ctx.drawItem(s, x, y);
                        ctx.drawStackOverlay(tr, s, x, y);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ Compass
    public static class Compass extends HudElement {
        public Compass() {
            super("compass", "Compass", 0, 10, 270, false);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            w = mc.player == null ? 0 : 200;
            h = mc.player == null ? 0 : 20;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            Gfx.panel(ctx, this, 0, 0, w, h);
            float yaw = mc.player.getYaw();
            String[] letters = {"S", "W", "N", "E"};
            for (int a = 0; a < 360; a += 15) {
                float diff = MathHelper.wrapDegrees(a - yaw);
                if (Math.abs(diff) > 88) continue;
                int x = 100 + Math.round(diff / 90f * 94f);
                if (a % 90 == 0) Gfx.textCenter(ctx, tr, letters[a / 90], x, 6, a == 180 ? 0xFFFF6B6B : 0xFFFFFFFF);
                else ctx.fill(x, 10, x + 1, 14, 0xFF9A8A78);
            }
            ctx.fill(99, 1, 101, 5, Colors.accent());
        }
    }

    // ------------------------------------------------------------------ Entity list
    public static class EntityList extends HudElement {
        private final List<String> lines = new ArrayList<>();

        public EntityList() {
            super("entitylist", "Entity List", 1, 8, 240, false);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            lines.clear();
            if (mc.world != null && mc.player != null) {
                List<PlayerEntity> ps = new ArrayList<>();
                for (PlayerEntity e : mc.world.getPlayers()) if (e != mc.player && e.isAlive() && mc.player.distanceTo(e) < 120) ps.add(e);
                ps.sort((a, b2) -> Float.compare(mc.player.distanceTo(a), mc.player.distanceTo(b2)));
                for (int i = 0; i < Math.min(8, ps.size()); i++) {
                    PlayerEntity e = ps.get(i);
                    lines.add(e.getName().getString() + "  " + (int) Math.ceil(e.getHealth()) + "hp  " + (int) mc.player.distanceTo(e) + "m");
                }
            }
            if (lines.isEmpty() && preview) {
                lines.add("Steve  20hp  12m");
                lines.add("Alex  14hp  31m");
            }
            if (lines.isEmpty()) {
                w = 0;
                h = 0;
                return;
            }
            int mw = 0;
            for (String l : lines) mw = Math.max(mw, Fonts.width(tr, l));
            w = mw + 16;
            h = lines.size() * 11 + 8;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            Gfx.panel(ctx, this, 0, 0, w, h);
            for (int i = 0; i < lines.size(); i++) Gfx.text(ctx, tr, lines.get(i), 8, 5 + i * 11, TXT);
        }
    }

    // ------------------------------------------------------------------ Clock
    public static class Clock extends HudElement {
        private String text = "";

        public Clock() {
            super("clock", "Clock", 1, 8, 130, true);
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            if (mc.world == null) {
                w = 0;
                h = 0;
                return;
            }
            long t = mc.world.getTime();
            int hour = (int) ((t / 1000 + 6) % 24), min = (int) ((t % 1000) * 60 / 1000);
            text = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + "   Day " + (t / 24000)
                    + "  " + String.format("%02d:%02d", hour, min);
            w = Fonts.width(tr, text) + 16;
            h = 18;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            Gfx.panel(ctx, this, 0, 0, w, h);
            Gfx.text(ctx, tr, text, 8, 5, TXT);
        }
    }

    // ------------------------------------------------------------------ Notifications
    public static class NotificationsBlock extends HudElement {
        private final List<Notifications.Entry> list = new ArrayList<>();

        public NotificationsBlock() {
            super("notifications", "Notifications", 3, 8, 72, true);
        }

        private static int rowWidth(TextRenderer tr, Notifications.Entry e) {
            return Fonts.width(tr, e.text + (e.on ? " ON" : " OFF")) + 22;
        }

        @Override
        public void measure(TextRenderer tr, boolean preview) {
            Notifications.prune();
            list.clear();
            list.addAll(Notifications.LIST);
            if (list.isEmpty()) {
                if (!preview) {
                    w = 0;
                    h = 0;
                    return;
                }
                w = Fonts.width(tr, "AttackAura ON") + 22;
                h = 22;
                return;
            }
            int mw = 0;
            for (Notifications.Entry e : list) mw = Math.max(mw, rowWidth(tr, e));
            w = mw;
            h = list.size() * 22;
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, boolean preview) {
            boolean right = alignRight();
            if (list.isEmpty()) {
                if (!preview) return;
                int rw = w;
                int x0 = right ? w - rw : 0;
                Gfx.round(ctx, x0, 0, rw, 20, 3, Colors.bg(bgAlpha));
                ctx.fill(x0, 3, x0 + 2, 17, Colors.accent());
                Gfx.text(ctx, tr, "AttackAura", x0 + 10, 6, 0xFFFFFFFF);
                Gfx.textRight(ctx, tr, "ON", x0 + rw - 8, 6, Colors.accent());
                return;
            }
            long now = System.currentTimeMillis();
            for (int i = 0; i < list.size(); i++) {
                Notifications.Entry e = list.get(i);
                long age = now - e.born;
                float a = age < Notifications.LIFE - 300 ? 1f : Math.max(0f, (Notifications.LIFE - age) / 300f);
                if (a < 0.05f) continue;
                float t = Math.min(1f, age / 220f);
                float ease = 1f - (1f - t) * (1f - t) * (1f - t);
                int rw = rowWidth(tr, e);
                int x0 = right ? w - rw : 0;
                int off = (int) ((1f - ease) * (rw + 12) * (right ? 1 : -1));
                int y = i * 22;
                int accent = e.on ? Colors.accent() : 0xFF8A7A6A;
                Gfx.round(ctx, x0 + off, y, rw, 20, 3, Colors.bg((int) (bgAlpha * a)));
                ctx.fill(x0 + off, y + 3, x0 + off + 2, y + 17, Colors.mulAlpha(accent, a));
                Gfx.text(ctx, tr, e.text, x0 + off + 10, y + 6, Colors.mulAlpha(0xFFFFFFFF, a));
                Gfx.textRight(ctx, tr, e.on ? "ON" : "OFF", x0 + off + rw - 8, y + 6, Colors.mulAlpha(accent, a));
            }
        }
    }
}
