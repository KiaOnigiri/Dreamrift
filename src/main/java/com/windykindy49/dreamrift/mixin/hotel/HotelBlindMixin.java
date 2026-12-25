package com.windykindy49.dreamrift.mixin.hotel;

import com.windykindy49.dreamrift.hotel.waking.Waking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.TargetPredicate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nothing looks for whoever stands in a wardrobe, or sleeps behind a door with "Do not disturb" on it. */
@Mixin(TargetPredicate.class)
public abstract class HotelBlindMixin {
    @Inject(method = "test", at = @At("RETURN"), cancellable = true)
    private void dreamrift$blind(LivingEntity base, LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && base != null && Waking.blind(base, target)) {
            cir.setReturnValue(false);
        }
    }
}
