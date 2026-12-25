package com.windykindy49.dreamrift.mixin.hotel;

import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Which way somebody lies in a bed of the hotel: with their head where the pillow is. */
@Mixin(LivingEntity.class)
public abstract class HotelPillowMixin {
    @Inject(method = "getSleepingDirection", at = @At("HEAD"), cancellable = true)
    private void dreamrift$lies(CallbackInfoReturnable<Direction> ci) {
        Direction feet = HotelSeatEntity.feet((LivingEntity)(Object)this);
        if (feet != null) {
            ci.setReturnValue(feet.getOpposite());
        }
    }
}
