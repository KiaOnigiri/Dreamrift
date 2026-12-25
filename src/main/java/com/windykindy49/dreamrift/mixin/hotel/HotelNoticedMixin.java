package com.windykindy49.dreamrift.mixin.hotel;

import com.windykindy49.dreamrift.hotel.waking.Waking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The lighter of some guest is seen from twice as far; whoever walks in slippers is noticed a little later. */
@Mixin(LivingEntity.class)
public abstract class HotelNoticedMixin {
    @Inject(method = "getAttackDistanceScalingFactor", at = @At("RETURN"), cancellable = true)
    private void dreamrift$noticed(Entity entity, CallbackInfoReturnable<Double> cir) {
        double k = Waking.noticed((LivingEntity)(Object)this);
        if (k != 1.0) {
            cir.setReturnValue(cir.getReturnValue() * k);
        }
    }
}
