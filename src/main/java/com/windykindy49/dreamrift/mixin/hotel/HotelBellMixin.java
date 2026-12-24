package com.windykindy49.dreamrift.mixin.hotel;

import com.windykindy49.dreamrift.hotel.waking.Bell;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A creature that listens to a desk bell has no mind for a quarry. */
@Mixin(MobEntity.class)
public abstract class HotelBellMixin {
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void dreamrift$listens(LivingEntity target, CallbackInfo ci) {
        if (target != null && Bell.minds((MobEntity)(Object)this)) {
            ci.cancel();
        }
    }
}
