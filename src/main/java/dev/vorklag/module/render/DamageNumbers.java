package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Fonts;
import dev.vorklag.util.Projection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.Vec3d;

/** Floating damage numbers when an entity loses health. */
public class DamageNumbers extends Module {
    private static final class F {
        Vec3d pos;
        String text;
        long born;
        int color;
    }

    public final Setting.Num scale = add(new Setting.Num("Size", 1.3, 0.8, 2.5, 0.1));
    private final Map<Integer, Float> hp = new HashMap<>();
    private final List<F> floats = new ArrayList<>();
    private final Random rnd = new Random();

    public DamageNumbers() {
        super("Damage Numbers", Category.RENDER);
    }

    @Override
    public void onDisable() {
        hp.clear();
        floats.clear();
    }

    @Override
    public void onTick() {
        if (mc.world == null || mc.player == null) return;
        Set<Integer> seen = new HashSet<>();
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e instanceof ArmorStandEntity || !le.isAlive()) continue;
            if (le.distanceTo(mc.player) > 48) continue;
            seen.add(le.getId());
            float now = le.getHealth();
            Float old = hp.put(le.getId(), now);
            if (old != null && now < old - 0.4f) {
                F f = new F();
                f.pos = new Vec3d(le.getX() + (rnd.nextDouble() - 0.5) * 0.5, le.getY() + le.getHeight() + 0.2, le.getZ() + (rnd.nextDouble() - 0.5) * 0.5);
                f.text = "-" + String.format("%.1f", old - now);
                f.born = System.currentTimeMillis();
                f.color = le == mc.player ? 0xFFFF5C5C : 0xFFFFB347;
                floats.add(f);
            }
        }
        hp.keySet().retainAll(seen);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        long now = System.currentTimeMillis();
        float[] o = new float[2];
        floats.removeIf(f -> now - f.born > 1000L);
        for (F f : floats) {
            double age = (now - f.born) / 1000.0;
            if (!pr.project(f.pos.add(0, age * 0.9, 0), o)) continue;
            int col = Colors.mulAlpha(f.color, (float) (1.0 - age * age));
            Gfx.push(ctx, o[0], o[1], scale.f());
            Gfx.text(ctx, mc.textRenderer, f.text, -Fonts.width(mc.textRenderer, f.text) / 2, -4, col);
            Gfx.pop(ctx);
        }
    }
}
