package com.windykindy49.dreamrift.mixin.hotel;

import com.windykindy49.dreamrift.hotel.Things;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Steps in the slippers of the hotel are not heard, by ears or by sculk. */
@Mixin(Entity.class)
public abstract class HotelStepMixin {
    @Inject(method = "occludeVibrationSignals", at = @At("RETURN"), cancellable = true)
    private void dreamrift$soft(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && Things.Worn.quiet((Entity)(Object)this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "playStepSounds", at = @At("HEAD"), cancellable = true)
    private void dreamrift$silent(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, CallbackInfo ci) {
        if (Things.Worn.quiet((Entity)(Object)this)) {
            ci.cancel();
        }
    }
}
