package com.windykindy49.dreamrift.mixin.waking;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.windykindy49.dreamrift.waking.Beast;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A cat leaps higher than a man. */
@Mixin(LivingEntity.class)
public abstract class BeastLeapMixin {
    @ModifyReturnValue(method = "getJumpVelocity", at = @At("RETURN"))
    private float dreamrift$leap(float leap) {
        Beast.Shape s = Beast.of((Entity)(Object)this);
        return s == null ? leap : leap * s.kind().leap / 0.42F;
    }
}
