package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Fonts;
import dev.vorklag.util.Projection;
import dev.vorklag.util.Session;
import dev.vorklag.util.Sounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/** An expanding ring and a "KILL" text where you killed something, plus a sound. */
public class KillEffects extends Module {
    private static final class K {
        Vec3d pos;
        long born;
        int n;
    }

    public static KillEffects INSTANCE;
    public final Setting.Bool ring = add(new Setting.Bool("Ring", true));
    public final Setting.Bool text = add(new Setting.Bool("Text", true));
    public final Setting.Bool sound = add(new Setting.Bool("Sound", true));
    private final List<K> list = new ArrayList<>();

    public KillEffects() {
        super("Kill Effects", Category.RENDER);
        INSTANCE = this;
    }

    public static void onKill(Entity e) {
        KillEffects k = INSTANCE;
        if (k == null || !k.enabled || e == null) return;
        K x = new K();
        x.pos = new Vec3d(e.getX(), e.getY() + e.getHeight() / 2.0, e.getZ());
        x.born = System.currentTimeMillis();
        x.n = Session.kills;
        k.list.add(x);
        if (k.sound.value) Sounds.playAny(SoundEvents.ENTITY_PLAYER_LEVELUP, 1.4f);
    }

    @Override
    public void onDisable() {
        list.clear();
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        long now = System.currentTimeMillis();
        list.removeIf(k -> now - k.born > 1200L);
        float[] o = new float[2];
        for (K k : list) {
            double age = (now - k.born) / 1200.0;
            if (ring.value && pr.firstPerson) {
                double r = 0.3 + age * 1.6;
                int n = 18;
                Vec3d prev = null;
                for (int i = 0; i <= n; i++) {
                    double a = i * Math.PI * 2.0 / n;
                    Vec3d p = k.pos.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                    if (prev != null) pr.line3(ctx, prev, p, Colors.mulAlpha(Colors.gradient((float) age + i / (float) n), (float) (1.0 - age)), 2);
                    prev = p;
                }
            }
            if (text.value && pr.firstPerson && pr.project(k.pos.add(0, 0.8 + age * 0.8, 0), o)) {
                String s = "KILL +" + k.n;
                Gfx.push(ctx, o[0], o[1], 1.4f);
                Gfx.text(ctx, mc.textRenderer, s, -Fonts.width(mc.textRenderer, s) / 2, -4, Colors.mulAlpha(Colors.accent(), (float) (1.0 - age * age)));
                Gfx.pop(ctx);
            }
        }
    }
}
