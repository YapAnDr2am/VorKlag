package dev.vorklag.mixin;

import dev.vorklag.module.render.ESP;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true, require = 0)
    private void vorklag$espColor(CallbackInfoReturnable<Integer> cir) {
        ESP esp = ESP.INSTANCE;
        if (esp == null || !esp.enabled) return;
        Entity self = (Entity) (Object) this;
        if (esp.shouldGlow(self)) cir.setReturnValue(esp.colorFor(self));
    }
}
