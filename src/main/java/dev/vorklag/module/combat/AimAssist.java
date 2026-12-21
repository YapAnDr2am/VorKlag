package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.RotationManager;
import dev.vorklag.util.Targets;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Gentle camera help towards the closest target; no attacking. */
public class AimAssist extends Module {
    public final Setting.Num range = add(new Setting.Num("Range", 4.5, 2.0, 8.0, 0.1));
    public final Setting.Num fov = add(new Setting.Num("FOV", 80, 20, 180, 5));
    public final Setting.Num speed = add(new Setting.Num("Max Speed", 6, 1, 30, 1));
    public final Setting.Num strength = add(new Setting.Num("Strength", 0.35, 0.05, 1.0, 0.05));
    public final Setting.Bool onlyAttacking = add(new Setting.Bool("Only While Attacking", true));
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", true));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));

    private final RotationManager.Quant qy = new RotationManager.Quant(), qp = new RotationManager.Quant();

    public AimAssist() {
        super("Aim Assist", Category.COMBAT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.currentScreen != null) return;
        AttackAura aa = AttackAura.INSTANCE;
        if (aa != null && aa.enabled && aa.target != null) return;
        if (onlyAttacking.value && !mc.options.attackKey.isPressed()) return;

        Vec3d eye = p.getEyePos();
        Vec3d look = Vec3d.fromPolar(p.getPitch(), p.getYaw());
        LivingEntity best = null;
        double bestAng = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == p || !le.isAlive() || e instanceof ArmorStandEntity) continue;
            if (!Targets.type(le, players.value, mobs.value, animals.value) || !Targets.allowed(le)) continue;
            Box b = le.getBoundingBox();
            Vec3d c = new Vec3d(b.getCenter().x, b.minY + b.getLengthY() * 0.65, b.getCenter().z);
            if (eye.distanceTo(c) > range.value || !p.canSee(le)) continue;
            double ang = Math.toDegrees(Math.acos(MathHelper.clamp(look.dotProduct(c.subtract(eye).normalize()), -1.0, 1.0)));
            if (ang > fov.value / 2.0 || ang >= bestAng) continue;
            bestAng = ang;
            best = le;
        }
        if (best == null) {
            qy.clear();
            qp.clear();
            return;
        }
        Box b = best.getBoundingBox();
        Vec3d aim = new Vec3d(b.getCenter().x, b.minY + b.getLengthY() * 0.65, b.getCenter().z);
        double dx = aim.x - eye.x, dy = aim.y - eye.y, dz = aim.z - eye.z;
        double hd = Math.sqrt(dx * dx + dz * dz);
        float wy = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float wp = (float) -Math.toDegrees(Math.atan2(dy, hd));
        float sy = MathHelper.clamp(MathHelper.wrapDegrees(wy - p.getYaw()) * strength.f(), -speed.f(), speed.f());
        float sp = MathHelper.clamp((wp - p.getPitch()) * strength.f(), -speed.f(), speed.f());
        p.setYaw(p.getYaw() + qy.step(sy));
        p.setPitch(MathHelper.clamp(p.getPitch() + qp.step(sp), -90f, 90f));
    }
}
