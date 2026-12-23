package dev.vorklag.mixin;

import dev.vorklag.module.render.TotemPop;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class EntityStatusMixin {
    @Inject(method = "onEntityStatus", at = @At("HEAD"), require = 0)
    private void vorklag$status(EntityStatusS2CPacket packet, CallbackInfo ci) {
        if (packet.getStatus() != 35) return;
        var w = MinecraftClient.getInstance().world;
        if (w == null) return;
        Entity e = packet.getEntity(w);
        if (e != null) TotemPop.onPop(e);
    }
}
