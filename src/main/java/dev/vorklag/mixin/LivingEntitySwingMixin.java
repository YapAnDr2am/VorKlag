package dev.vorklag.mixin;

import dev.vorklag.module.render.SwingSpeed;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntitySwingMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true, require = 0)
    private void vorklag$swing(CallbackInfoReturnable<Integer> cir) {
        SwingSpeed s = SwingSpeed.INSTANCE;
        if (s != null && s.enabled && (Object) this == MinecraftClient.getInstance().player) cir.setReturnValue(s.ticks.i());
    }
}
