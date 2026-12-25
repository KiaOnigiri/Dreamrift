package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.Gifts;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** What the Silence gave: whoever goes softly in a dream is not heard by what hunts there; it has to come quite near to notice them. */
@Mixin(LivingEntity.class)
public abstract class UnheardMixin {
    @Inject(method = "getAttackDistanceScalingFactor", at = @At("RETURN"), cancellable = true)
    private void dreamrift$unheard(Entity hunter, CallbackInfoReturnable<Double> cir) {
        if (Gifts.unheard((LivingEntity)(Object)this)) {
            cir.setReturnValue(cir.getReturnValue() * Gifts.HEARD / 100.0);
        }
    }
}
