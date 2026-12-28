package com.windykindy49.dreamrift.mixin.quiet;

import com.windykindy49.dreamrift.quiet.Restless;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Somebody who has slept badly is cross in the morning, and dear; one who is rested is neither. */
@Mixin(VillagerEntity.class)
public abstract class RestedPricesMixin {
    @Inject(method = "prepareOffersFor", at = @At("TAIL"))
    private void dreamrift$slept(PlayerEntity player, CallbackInfo ci) {
        Restless.prices((VillagerEntity)(Object)this);
    }
}
