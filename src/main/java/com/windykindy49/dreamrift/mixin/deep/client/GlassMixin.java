package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.client.DeepClient;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Behind the glass of the diving helmet one sees at once as clearly as eyes do that have long been used to the water; so does one with the gift of the Twilight, in a dream. */
@Mixin(ClientPlayerEntity.class)
public abstract class GlassMixin {
    @Inject(method = "getUnderwaterVisibility", at = @At("RETURN"), cancellable = true)
    private void dreamrift$sees(CallbackInfoReturnable<Float> cir) {
        ClientPlayerEntity self = (ClientPlayerEntity)(Object)this;
        if (cir.getReturnValueF() > 0.0F && cir.getReturnValueF() < 1.0F && (DeepItems.Suit.has(self, ArmorItem.Type.HELMET) || DeepClient.sharp())) {
            cir.setReturnValue(1.0F);
        }
    }
}
