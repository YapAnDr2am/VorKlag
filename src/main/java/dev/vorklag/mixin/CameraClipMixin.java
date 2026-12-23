package dev.vorklag.mixin;

import dev.vorklag.module.render.CameraClip;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraClipMixin {
    @Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true, require = 0)
    private void vorklag$noClip(float distance, CallbackInfoReturnable<Float> cir) {
        if (CameraClip.active()) cir.setReturnValue(distance);
    }
}
