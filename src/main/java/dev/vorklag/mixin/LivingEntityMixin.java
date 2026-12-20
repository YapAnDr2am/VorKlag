package dev.vorklag.mixin;

import dev.vorklag.util.RotationManager;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "jump", at = @At("HEAD"), require = 0)
    private void vorklag$jumpPre(CallbackInfo ci) {
        RotationManager.preJump((LivingEntity) (Object) this);
    }

    @Inject(method = "jump", at = @At("RETURN"), require = 0)
    private void vorklag$jumpPost(CallbackInfo ci) {
        RotationManager.postJump((LivingEntity) (Object) this);
    }
}
