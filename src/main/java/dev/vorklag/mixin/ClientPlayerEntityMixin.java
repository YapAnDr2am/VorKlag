package dev.vorklag.mixin;

import dev.vorklag.util.RotationManager;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
    @Inject(method = "sendMovementPackets", at = @At("HEAD"), require = 0)
    private void vorklag$pre(CallbackInfo ci) {
        RotationManager.pre((ClientPlayerEntity) (Object) this);
    }

    @Inject(method = "sendMovementPackets", at = @At("RETURN"), require = 0)
    private void vorklag$post(CallbackInfo ci) {
        RotationManager.post((ClientPlayerEntity) (Object) this);
    }
}
