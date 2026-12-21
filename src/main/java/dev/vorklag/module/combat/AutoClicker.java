package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.CombatUtil;
import dev.vorklag.util.Targets;
import java.util.Random;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;

/** Holds attack: hits whatever you are aiming at with a random CPS. */
public class AutoClicker extends Module {
    public final Setting.Num minCps = add(new Setting.Num("Min CPS", 8, 1, 20, 1));
    public final Setting.Num maxCps = add(new Setting.Num("Max CPS", 12, 1, 20, 1));
    public final Setting.Bool cooldownAware = add(new Setting.Bool("Cooldown Aware", true));

    private final Random rnd = new Random();
    private long next;

    public AutoClicker() {
        super("AutoClicker", Category.COMBAT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null || mc.interactionManager == null) return;
        if (!mc.options.attackKey.isPressed()) return;
        AttackAura aa = AttackAura.INSTANCE;
        if (aa != null && aa.enabled && aa.target != null) return;
        if (CombatUtil.busyUsingItem(p)) return;
        long now = System.currentTimeMillis();
        if (now < next) return;

        LivingEntity e = CombatUtil.entityAt(p, p.getYaw(), p.getPitch(), 3.0, HitboxExpand.extra());
        if (e == null || !Targets.allowed(e) || !p.canSee(e)) return;
        if (cooldownAware.value && !CombatUtil.ready(p, 0.9f)) return;

        CombatUtil.attack(p, e);
        double lo = Math.min(minCps.value, maxCps.value), hi = Math.max(minCps.value, maxCps.value);
        double cps = lo + rnd.nextDouble() * (hi - lo);
        next = now + (long) (1000.0 / Math.max(1.0, cps));
    }
}
