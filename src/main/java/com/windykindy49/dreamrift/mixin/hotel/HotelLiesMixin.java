package com.windykindy49.dreamrift.mixin.hotel;

import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever lies in a bed of the hotel lies in it, though they do not sleep. */
@Mixin(PlayerEntity.class)
public abstract class HotelLiesMixin {
    @Inject(method = "updatePose", at = @At("HEAD"), cancellable = true)
    private void dreamrift$lies(CallbackInfo ci) {
        PlayerEntity me = (PlayerEntity)(Object)this;
        if (HotelSeatEntity.feet(me) != null) {
            me.setPose(EntityPose.SLEEPING);
            ci.cancel();
        }
    }
}
