package com.windykindy49.dreamrift.mixin.hotel;

import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** One steps into a wardrobe crouching, and does not fall out of it again before the key has been let go. */
@Mixin(PlayerEntity.class)
public abstract class HotelStaysMixin {
    @Inject(method = "shouldDismount", at = @At("RETURN"), cancellable = true)
    private void dreamrift$stays(CallbackInfoReturnable<Boolean> cir) {
        PlayerEntity self = (PlayerEntity)(Object)this;
        if (self.getVehicle() instanceof HotelSeatEntity seat && seat.keeps(self)) {
            cir.setReturnValue(false);
        }
    }
}
