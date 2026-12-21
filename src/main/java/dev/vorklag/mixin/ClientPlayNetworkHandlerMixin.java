package dev.vorklag.mixin;

import dev.vorklag.module.combat.Velocity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true, require = 0)
    private void vorklag$velocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Velocity v = Velocity.INSTANCE;
        if (mc.player != null && v != null && v.shouldCancel() && packet.getEntityId() == mc.player.getId()) {
            ci.cancel();
        }
    }

    @Inject(method = "onEntityVelocityUpdate", at = @At("RETURN"), require = 0)
    private void vorklag$velocityScale(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Velocity v = Velocity.INSTANCE;
        if (mc.player != null && v != null && v.enabled && !v.shouldCancel() && packet.getEntityId() == mc.player.getId()) {
            v.scale(mc.player);
        }
    }
}
