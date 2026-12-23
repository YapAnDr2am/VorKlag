package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.RotationManager;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Detached camera. Your real body stays where it is (its input is switched off and the server keeps seeing
 * your old rotation), while you fly the camera around. The camera itself is moved by CameraFreecamMixin.
 */
public class Freecam extends Module {
    public static Freecam INSTANCE;
    public final Setting.Num speed = add(new Setting.Num("Speed", 0.6, 0.1, 3.0, 0.1));

    private Vec3d prev, cur;
    private Input savedInput;
    private ClientPlayerEntity savedPlayer;
    private float savedYaw, savedPitch;

    public Freecam() {
        super("Freecam", Category.RENDER);
        INSTANCE = this;
    }

    public static boolean active() {
        return INSTANCE != null && INSTANCE.enabled && INSTANCE.cur != null;
    }

    public static Vec3d pos(float t) {
        Freecam f = INSTANCE;
        if (f == null || f.cur == null) return Vec3d.ZERO;
        return f.prev.add(f.cur.subtract(f.prev).multiply(t));
    }

    @Override
    public void onEnable() {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        savedPlayer = p;
        savedYaw = p.getYaw();
        savedPitch = p.getPitch();
        prev = cur = p.getEyePos();
        savedInput = p.input;
        p.input = new Input();
        RotationManager.silentActive = true;
        RotationManager.fakeYaw = savedYaw;
        RotationManager.fakePitch = savedPitch;
    }

    @Override
    public void onDisable() {
        ClientPlayerEntity p = mc.player;
        if (p != null && p == savedPlayer) {
            if (savedInput != null) p.input = savedInput;
            p.setYaw(savedYaw);
            p.setPitch(savedPitch);
            RotationManager.reset();
        }
        savedInput = null;
        savedPlayer = null;
        cur = null;
        prev = null;
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || p != savedPlayer) {
            setEnabledSilent(false);
            return;
        }
        // keep the server believing we still look the old way
        RotationManager.silentActive = true;
        RotationManager.fakeYaw = savedYaw;
        RotationManager.fakePitch = savedPitch;
        p.setVelocity(0, p.getVelocity().y, 0);

        if (mc.currentScreen == null) {
            Vec3d fwd = Vec3d.fromPolar(0f, p.getYaw());
            Vec3d right = Vec3d.fromPolar(0f, p.getYaw() + 90f);
            Vec3d move = Vec3d.ZERO;
            var o = mc.options;
            if (o.forwardKey.isPressed()) move = move.add(fwd);
            if (o.backKey.isPressed()) move = move.subtract(fwd);
            if (o.rightKey.isPressed()) move = move.add(right);
            if (o.leftKey.isPressed()) move = move.subtract(right);
            if (o.jumpKey.isPressed()) move = move.add(0, 1, 0);
            if (o.sneakKey.isPressed()) move = move.subtract(0, 1, 0);
            if (move.lengthSquared() > 0) move = move.normalize().multiply(speed.value);
            prev = cur;
            cur = cur.add(move);
        } else {
            prev = cur;
        }
    }
}
