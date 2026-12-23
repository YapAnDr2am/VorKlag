package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.EntityTracker;
import dev.vorklag.util.Fonts;
import dev.vorklag.util.Projection;
import dev.vorklag.util.Sounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/** Totem pop effects: a big animation on your own pops, "POP n" labels above other players. */
public class TotemPop extends Module {
    private static final class P {
        Entity e;
        int n;
        long born;
    }

    public static TotemPop INSTANCE;
    public final Setting.Bool self = add(new Setting.Bool("Own Animation", true));
    public final Setting.Bool others = add(new Setting.Bool("Others Label", true));
    public final Setting.Bool sound = add(new Setting.Bool("Sound", true));
    private final Map<Integer, Integer> counts = new HashMap<>();
    private final List<P> pops = new ArrayList<>();
    private long selfStart;

    public TotemPop() {
        super("Totem Pop", Category.RENDER);
        INSTANCE = this;
        screenOverlay = true;
    }

    public static void onPop(Entity e) {
        TotemPop t = INSTANCE;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (t == null || !t.enabled || e == null) return;
        if (e == mc.player) {
            if (t.self.value) t.selfStart = System.currentTimeMillis();
            if (t.sound.value) Sounds.playAny(SoundEvents.ITEM_TOTEM_USE, 1.2f);
            return;
        }
        int n = t.counts.merge(e.getId(), 1, Integer::sum);
        P p = new P();
        p.e = e;
        p.n = n;
        p.born = System.currentTimeMillis();
        t.pops.add(p);
        if (t.sound.value) Sounds.playAny(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f);
    }

    @Override
    public void onDisable() {
        pops.clear();
        counts.clear();
        selfStart = 0;
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        long now = System.currentTimeMillis();
        long age = now - selfStart;
        if (selfStart > 0 && age < 800) {
            float t = age / 800f;
            int a = (int) (110 * (1f - t));
            ctx.fill(0, 0, pr.w, pr.h, (a << 24) | 0xFFD84D);
            float bounce = t < 0.25f ? t / 0.25f * 1.15f : t < 0.4f ? 1.15f - (t - 0.25f) / 0.15f * 0.15f : 1f;
            float s = 7f * bounce * (t > 0.75f ? 1f - (t - 0.75f) / 0.25f : 1f);
            if (s > 0.2f) {
                Gfx.push(ctx, pr.w / 2f, pr.h / 2f, s);
                ctx.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), -8, -8);
                Gfx.pop(ctx);
            }
        }
        pops.removeIf(p -> now - p.born > 1800L);
        if (!others.value || !pr.firstPerson) return;
        float[] o = new float[2];
        for (P p : pops) {
            if (p.e == null || p.e.isRemoved()) continue;
            double ag = (now - p.born) / 1800.0;
            Vec3d at = EntityTracker.lerp(p.e, pr.partial).add(0, p.e.getHeight() + 0.9 + ag * 0.6, 0);
            if (!pr.project(at, o)) continue;
            String s = "POP " + p.n;
            Gfx.push(ctx, o[0], o[1], 1.3f);
            Gfx.text(ctx, mc.textRenderer, s, -Fonts.width(mc.textRenderer, s) / 2, -4, Colors.mulAlpha(0xFFFFD84D, (float) (1.0 - ag * ag)));
            Gfx.pop(ctx);
        }
    }
}
