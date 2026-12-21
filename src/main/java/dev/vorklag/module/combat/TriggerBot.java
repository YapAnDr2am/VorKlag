package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.CombatUtil;
import dev.vorklag.util.Targets;
import java.util.Random;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;

public class TriggerBot extends Module {
    public final Setting.Num range = add(new Setting.Num("Range", 3.0, 2.0, 6.0, 0.05));
    public final Setting.Num minCooldown = add(new Setting.Num("Min Cooldown", 0.92, 0.5, 1.0, 0.01));
    public final Setting.Num delay = add(new Setting.Num("Max Random Delay", 2, 0, 6, 1));
    public final Setting.Bool onlyCrits = add(new Setting.Bool("Only Crits", false));
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", true));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));

    private final Random rnd = new Random();
    private int wait = -1;

    public TriggerBot() {
        super("TriggerBot", Category.COMBAT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null || mc.interactionManager == null) return;
        AttackAura aa = AttackAura.INSTANCE;
        if (aa != null && aa.enabled && aa.target != null) return;
        if (CombatUtil.busyUsingItem(p)) return;

        LivingEntity e = CombatUtil.entityAt(p, p.getYaw(), p.getPitch(), range.value, HitboxExpand.extra());
        if (e == null || !Targets.type(e, players.value, mobs.value, animals.value) || !Targets.allowed(e)) {
            wait = -1;
            return;
        }
        if (!p.canSee(e) || !CombatUtil.ready(p, minCooldown.f())) return;
        if (onlyCrits.value && !(p.fallDistance > 0.0 && !p.isOnGround()) && !p.isOnGround()) return;

        if (wait < 0) wait = delay.i() > 0 ? rnd.nextInt(delay.i() + 1) : 0;
        if (wait-- > 0) return;
        wait = -1;
        CombatUtil.attack(p, e);
    }
}
