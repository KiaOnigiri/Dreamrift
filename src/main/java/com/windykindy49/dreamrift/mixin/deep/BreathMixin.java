package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.Deep;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** In the deep one breathes; what the water takes is something else. A helmet of the diving suit breathes in any water. */
@Mixin(LivingEntity.class)
public abstract class BreathMixin {
    @Inject(method = "canBreatheInWater", at = @At("HEAD"), cancellable = true)
    private void dreamrift$breathes(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity)(Object)this;
        if (Deep.is(self.getWorld()) || com.windykindy49.dreamrift.deep.item.DeepItems.Suit.has(self, net.minecraft.item.ArmorItem.Type.HELMET)) {
            cir.setReturnValue(true);
        }
    }
}
