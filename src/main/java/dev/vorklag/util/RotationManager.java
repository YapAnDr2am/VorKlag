package dev.vorklag.util;

import dev.vorklag.module.movement.NoFall;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;

/**
 * Silent rotations: while movement packets are being built the player's yaw/pitch are
 * swapped for the "server" rotation, then restored, so the camera never moves.
 */
public final class RotationManager {
    public static boolean hooked;
    public static boolean silentActive;
    public static boolean moveFix;
    public static float fakeYaw, fakePitch;

    private static float realYaw, realPitch;
    private static boolean swapped;
    private static boolean nfSwapped, nfPrev;
    private static float jumpYaw;
    private static boolean jumpSwapped;

    private RotationManager() {
    }

    public static void reset() {
        silentActive = false;
    }

    public static float gcdStep() {
        double s = MinecraftClient.getInstance().options.getMouseSensitivity().getValue() * 0.6 + 0.2;
        return (float) (s * s * s * 8.0 * 0.15);
    }

    /** Snaps (target) to the mouse-sensitivity grid relative to cur, like a real mouse would. */
    public static float gcd(float cur, float target) {
        float step = gcdStep();
        if (step <= 0.0001f) return target;
        return cur + Math.round((target - cur) / step) * step;
    }

    /** Quantises rotation deltas to mouse steps, carrying the remainder (no flip-flopping near the target). */
    public static final class Quant {
        private float res;

        public float step(float delta) {
            float s = gcdStep();
            if (s <= 0.0001f) return delta;
            res += delta;
            int n = (int) (res / s);
            res -= n * s;
            return n * s;
        }

        public void clear() {
            res = 0f;
        }
    }

    public static void pre(ClientPlayerEntity p) {
        hooked = true;
        if (silentActive) {
            realYaw = p.getYaw();
            realPitch = p.getPitch();
            p.setYaw(fakeYaw);
            p.setPitch(fakePitch);
            swapped = true;
        }
        NoFall nf = NoFall.INSTANCE;
        if (nf != null && nf.enabled && p.fallDistance > 2.5f && !p.isOnGround()) {
            nfPrev = p.isOnGround();
            p.setOnGround(true);
            nfSwapped = true;
        }
    }

    public static void post(ClientPlayerEntity p) {
        if (swapped) {
            p.setYaw(realYaw);
            p.setPitch(realPitch);
            swapped = false;
        }
        if (nfSwapped) {
            p.setOnGround(nfPrev);
            nfSwapped = false;
        }
    }

    public static void preJump(LivingEntity e) {
        if (!silentActive || !moveFix || !(e instanceof ClientPlayerEntity p)) return;
        jumpYaw = p.getYaw();
        p.setYaw(fakeYaw);
        jumpSwapped = true;
    }

    public static void postJump(LivingEntity e) {
        if (jumpSwapped && e instanceof ClientPlayerEntity p) {
            p.setYaw(jumpYaw);
            jumpSwapped = false;
        }
    }
}
