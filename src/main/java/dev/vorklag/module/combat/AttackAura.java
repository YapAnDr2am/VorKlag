package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.RotationManager;
import dev.vorklag.util.Session;
import java.util.Optional;
import java.util.Random;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AttackAura extends Module {
    public static AttackAura INSTANCE;

    public final Setting.Num range = add(new Setting.Num("Range", 3.1, 2.0, 6.0, 0.05));
    public final Setting.Num fov = add(new Setting.Num("FOV", 110, 30, 360, 5));
    public final Setting.Mode rotation = add(new Setting.Mode("Rotation", 0, "Silent", "Smooth", "Snap"));
    public final Setting.Num yawSpeed = add(new Setting.Num("Yaw Speed", 55, 10, 180, 5));
    public final Setting.Num pitchSpeed = add(new Setting.Num("Pitch Speed", 38, 10, 180, 1));
    public final Setting.Bool onlyCrits = add(new Setting.Bool("Only Crits", true));
    public final Setting.Bool smartCrits = add(new Setting.Bool("Smart Crits", true));
    public final Setting.Bool moveFix = add(new Setting.Bool("Move Fix", true));
    public final Setting.Bool gcdFix = add(new Setting.Bool("GCD Fix", true));
    public final Setting.Bool sprintReset = add(new Setting.Bool("Sprint Reset", true));
    public final Setting.Bool randomPoint = add(new Setting.Bool("Random Point", true));
    public final Setting.Num minCooldown = add(new Setting.Num("Min Cooldown", 0.93, 0.5, 1.0, 0.01));
    public final Setting.Mode priority = add(new Setting.Mode("Priority", 0, "Distance", "Health", "FOV"));
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", true));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    public final Setting.Bool invisible = add(new Setting.Bool("Invisible", false));
    public final Setting.Bool walls = add(new Setting.Bool("Through Walls", false));

    public LivingEntity target;

    private final Random rnd = new Random();
    private double ox, oy = 0.1, oz, tx, ty = 0.6, tz;
    private int aimTicks, lastId = -1, activeTicks;
    private boolean reroll = true;

    public AttackAura() {
        super("AttackAura", Category.COMBAT);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        aimTicks = 0;
        lastId = -1;
        activeTicks = 0;
        reroll = true;
    }

    @Override
    public void onDisable() {
        target = null;
        RotationManager.reset();
    }

    @Override
    public String suffix() {
        return rotation.get();
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        target = null;
        if (p == null || mc.world == null || mc.interactionManager == null) return;
        if (!p.isAlive() || p.isSpectator() || mc.currentScreen != null) {
            RotationManager.reset();
            return;
        }

        activeTicks++;
        boolean silent = rotation.is("Silent");
        // If the silent-rotation mixin failed to hook, fall back to Smooth so the aura still works.
        if (silent && activeTicks > 40 && !RotationManager.hooked) {
            rotation.index = 1;
            silent = false;
        }
        if (!silent && RotationManager.silentActive) RotationManager.reset();
        RotationManager.moveFix = moveFix.value;

        target = findTarget(p);
        if (target == null) {
            lastId = -1;
            release(p);
            return;
        }
        if (target.getId() != lastId) {
            lastId = target.getId();
            reroll = true;
        }

        boolean useFake = silent && RotationManager.silentActive;
        float cy = useFake ? RotationManager.fakeYaw : p.getYaw();
        float cp = useFake ? RotationManager.fakePitch : p.getPitch();

        // 1) attack with the rotation that was already sent to the server this tick
        attack(p, target, cy, cp);
        // 2) then turn towards the target for the next tick
        rotate(p, target, silent, cy, cp);
    }

    // ---------------------------------------------------------------- targeting

    private LivingEntity findTarget(ClientPlayerEntity p) {
        Vec3d eye = p.getEyePos();
        Vec3d look = Vec3d.fromPolar(p.getPitch(), p.getYaw());
        double r = range.value;
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == p || !le.isAlive() || e instanceof ArmorStandEntity) continue;
            if (le.isInvisible() && !invisible.value) continue;
            if (le instanceof PlayerEntity pe) {
                if (!players.value || pe.isSpectator()) continue;
            } else if (le instanceof Monster) {
                if (!mobs.value) continue;
            } else if (le instanceof PassiveEntity) {
                if (!animals.value) continue;
            } else if (!mobs.value) {
                continue;
            }

            Box box = le.getBoundingBox();
            double dist = eye.distanceTo(closest(eye, box));
            if (dist > r) continue;

            Vec3d to = box.getCenter().subtract(eye).normalize();
            double ang = Math.toDegrees(Math.acos(MathHelper.clamp(look.dotProduct(to), -1.0, 1.0)));
            if (fov.value < 360 && ang > fov.value / 2.0) continue;
            if (!walls.value && !p.canSee(le)) continue;

            double score = switch (priority.index) {
                case 1 -> le.getHealth();
                case 2 -> ang;
                default -> dist;
            };
            if (score < bestScore) {
                bestScore = score;
                best = le;
            }
        }
        return best;
    }

    private static Vec3d closest(Vec3d p, Box b) {
        return new Vec3d(
                MathHelper.clamp(p.x, b.minX, b.maxX),
                MathHelper.clamp(p.y, b.minY, b.maxY),
                MathHelper.clamp(p.z, b.minZ, b.maxZ));
    }

    // ---------------------------------------------------------------- attack

    private boolean rayHit(ClientPlayerEntity p, LivingEntity t, float yaw, float pitch) {
        Vec3d eye = p.getEyePos();
        Vec3d end = eye.add(Vec3d.fromPolar(pitch, yaw).multiply(range.value + 0.5));
        Box box = t.getBoundingBox().expand(0.08);
        if (box.contains(eye)) return true;
        Optional<Vec3d> hit = box.raycast(eye, end);
        return hit.isPresent() && hit.get().distanceTo(eye) <= range.value + 0.05;
    }

    private boolean canCrit(ClientPlayerEntity p) {
        return p.fallDistance > 0.0
                && !p.isOnGround()
                && !p.isClimbing()
                && !p.isTouchingWater()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS)
                && !p.hasVehicle()
                && (sprintReset.value || !p.isSprinting());
    }

    private void attack(ClientPlayerEntity p, LivingEntity t, float cy, float cp) {
        if (!rayHit(p, t, cy, cp)) return;
        if (p.getAttackCooldownProgress(0.5f) < minCooldown.f()) return;
        if (onlyCrits.value && !canCrit(p)) {
            // Smart Crits: on the ground we are not going to fall, so don't hang - just hit.
            if (!(smartCrits.value && p.isOnGround())) return;
        }

        boolean resetSprint = sprintReset.value && p.isSprinting();
        if (resetSprint) {
            p.networkHandler.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            p.setSprinting(false);
        }
        mc.interactionManager.attackEntity(p, t);
        p.swingHand(Hand.MAIN_HAND);
        Session.onAttack(t);
        if (resetSprint) {
            p.networkHandler.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.START_SPRINTING));
            p.setSprinting(true);
        }
        reroll = true;
    }

    // ---------------------------------------------------------------- rotation

    private Vec3d aimPoint(LivingEntity t) {
        Box b = t.getBoundingBox();
        if (!randomPoint.value) return new Vec3d(b.getCenter().x, b.minY + b.getLengthY() * 0.7, b.getCenter().z);

        if (reroll || --aimTicks <= 0) {
            tx = (rnd.nextDouble() - 0.5) * 0.76;
            ty = 0.2 + rnd.nextDouble() * 0.72;
            tz = (rnd.nextDouble() - 0.5) * 0.76;
            aimTicks = 4 + rnd.nextInt(9);
            reroll = false;
        }
        ox += (tx - ox) * 0.3;
        oy += (ty - oy) * 0.3;
        oz += (tz - oz) * 0.3;
        return new Vec3d(
                b.minX + b.getLengthX() * (0.5 + ox),
                b.minY + b.getLengthY() * oy,
                b.minZ + b.getLengthZ() * (0.5 + oz));
    }

    private void rotate(ClientPlayerEntity p, LivingEntity t, boolean silent, float cy, float cp) {
        Vec3d eye = p.getEyePos();
        Vec3d aim = aimPoint(t);
        double dx = aim.x - eye.x, dy = aim.y - eye.y, dz = aim.z - eye.z;
        double hd = Math.sqrt(dx * dx + dz * dz);
        float wantYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float wantPitch = (float) -Math.toDegrees(Math.atan2(dy, hd));

        float diffYaw = MathHelper.wrapDegrees(wantYaw - cy);
        float diffPitch = wantPitch - cp;
        float ny, np;
        if (rotation.is("Snap")) {
            ny = cy + diffYaw;
            np = wantPitch;
        } else {
            float ys = yawSpeed.f() * (0.85f + rnd.nextFloat() * 0.3f);
            float ps = pitchSpeed.f() * (0.85f + rnd.nextFloat() * 0.3f);
            ny = cy + MathHelper.clamp(diffYaw * 0.75f, -ys, ys);
            np = cp + MathHelper.clamp(diffPitch * 0.75f, -ps, ps);
        }
        if (gcdFix.value) {
            ny = RotationManager.gcd(cy, ny);
            np = RotationManager.gcd(cp, np);
        }
        np = MathHelper.clamp(np, -90f, 90f);
        apply(p, silent, ny, np);
    }

    private void apply(ClientPlayerEntity p, boolean silent, float yaw, float pitch) {
        if (silent) {
            if (!RotationManager.silentActive) {
                RotationManager.silentActive = true;
                RotationManager.fakeYaw = p.getYaw();
                RotationManager.fakePitch = p.getPitch();
            }
            RotationManager.fakeYaw = yaw;
            RotationManager.fakePitch = pitch;
        } else {
            p.setYaw(yaw);
            p.setPitch(pitch);
        }
    }

    /** No target: ease the silent rotation back to the camera instead of snapping. */
    private void release(ClientPlayerEntity p) {
        if (!RotationManager.silentActive) return;
        float dy = MathHelper.wrapDegrees(p.getYaw() - RotationManager.fakeYaw);
        float dp = p.getPitch() - RotationManager.fakePitch;
        if (Math.abs(dy) < 1.5f && Math.abs(dp) < 1.5f) {
            RotationManager.reset();
            return;
        }
        float ny = RotationManager.fakeYaw + MathHelper.clamp(dy, -yawSpeed.f(), yawSpeed.f());
        float np = RotationManager.fakePitch + MathHelper.clamp(dp, -pitchSpeed.f(), pitchSpeed.f());
        if (gcdFix.value) {
            ny = RotationManager.gcd(RotationManager.fakeYaw, ny);
            np = RotationManager.gcd(RotationManager.fakePitch, np);
        }
        RotationManager.fakeYaw = ny;
        RotationManager.fakePitch = MathHelper.clamp(np, -90f, 90f);
    }
}
