package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.Gifts;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** What the Forest of Anchors gave: in a dream one stands as if one lay at anchor, and is pushed only half as far. */
@Mixin(LivingEntity.class)
public abstract class SteadyMixin {
    @ModifyVariable(method = "takeKnockback(DDD)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double dreamrift$steady(double strength) {
        return strength * Gifts.pushed((LivingEntity)(Object)this);
    }
}
