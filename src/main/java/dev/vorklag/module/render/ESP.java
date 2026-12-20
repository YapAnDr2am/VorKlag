package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

/** Outline ESP through walls using the vanilla glow outline, with custom colours. */
public class ESP extends Module {
    public static ESP INSTANCE;

    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", true));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    public final Setting.Bool invisible = add(new Setting.Bool("Invisible", true));
    public final Setting.Mode color = add(new Setting.Mode("Color", 0, "Type", "Rainbow", "Custom"));
    public final Setting.Num hue = add(new Setting.Num("Hue", 0.75, 0.0, 1.0, 0.01));

    private final Set<Integer> glowing = new HashSet<>();

    public ESP() {
        super("ESP", Category.RENDER);
        INSTANCE = this;
    }

    public boolean shouldGlow(Entity e) {
        if (!(e instanceof LivingEntity) || e == mc.player || e instanceof ArmorStandEntity) return false;
        if (e.isInvisible() && !invisible.value) return false;
        if (e instanceof PlayerEntity pe) return players.value && !pe.isSpectator();
        if (e instanceof Monster) return mobs.value;
        if (e instanceof PassiveEntity) return animals.value;
        return mobs.value;
    }

    public int colorFor(Entity e) {
        switch (color.index) {
            case 1:
                return Colors.hsb(((System.currentTimeMillis() / 20L + e.getId() * 17L) % 360L) / 360f, 0.7f, 1f);
            case 2:
                return Colors.hsb(hue.f(), 0.75f, 1f);
            default:
                if (e instanceof PlayerEntity) return 0xFFFF5C8A;
                if (e instanceof Monster) return 0xFFFFB454;
                if (e instanceof PassiveEntity) return 0xFF6EE7A0;
                return 0xFFFFFFFF;
        }
    }

    @Override
    public void onTick() {
        if (mc.world == null) {
            glowing.clear();
            return;
        }
        Set<Integer> now = new HashSet<>();
        for (Entity e : mc.world.getEntities()) {
            if (shouldGlow(e)) {
                if (!e.isGlowing()) e.setGlowing(true);
                now.add(e.getId());
            }
        }
        for (int id : glowing) {
            if (!now.contains(id)) {
                Entity e = mc.world.getEntityById(id);
                if (e != null) e.setGlowing(false);
            }
        }
        glowing.clear();
        glowing.addAll(now);
    }

    @Override
    public void onDisable() {
        if (mc.world != null) {
            for (int id : glowing) {
                Entity e = mc.world.getEntityById(id);
                if (e != null) e.setGlowing(false);
            }
        }
        glowing.clear();
    }
}
