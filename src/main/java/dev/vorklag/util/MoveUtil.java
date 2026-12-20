package dev.vorklag.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class MoveUtil {
    private MoveUtil() {
    }

    /** Returns {dx, dz} unit vector of the pressed movement keys, or null if standing still. */
    public static double[] dir(ClientPlayerEntity p) {
        var o = MinecraftClient.getInstance().options;
        float forward = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
        float strafe = (o.leftKey.isPressed() ? 1 : 0) - (o.rightKey.isPressed() ? 1 : 0);
        if (forward == 0 && strafe == 0) return null;
        double len = Math.sqrt(forward * forward + strafe * strafe);
        forward /= len;
        strafe /= len;
        double yaw = Math.toRadians(p.getYaw());
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        return new double[]{-sin * forward + cos * strafe, cos * forward + sin * strafe};
    }
}
