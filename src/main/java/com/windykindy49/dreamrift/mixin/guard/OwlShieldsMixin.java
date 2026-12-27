package com.windykindy49.dreamrift.mixin.guard;

import com.windykindy49.dreamrift.guard.watch.Owls;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.TargetPredicate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No phantom looks for whoever has a stone owl near them. */
@Mixin(TargetPredicate.class)
public abstract class OwlShieldsMixin {
    @Inject(method = "test", at = @At("RETURN"), cancellable = true)
    private void dreamrift$owl(LivingEntity base, LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && base != null && Owls.shields(base, target)) {
            cir.setReturnValue(false);
        }
    }
}
