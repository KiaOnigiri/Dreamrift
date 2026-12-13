package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.DreamLife;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A trade made by day: the one traded with will stand in tonight's dream. */
@Mixin(MerchantEntity.class)
public abstract class TradeMixin {
    @Inject(method = "trade", at = @At("HEAD"))
    private void dreamrift$traded(TradeOffer offer, CallbackInfo ci) {
        MerchantEntity self = (MerchantEntity)(Object)this;
        if (self.getCustomer() instanceof ServerPlayerEntity player) {
            DreamLife.onTraded(player, self);
        }
    }
}
