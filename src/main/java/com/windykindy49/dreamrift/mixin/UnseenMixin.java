package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.item.MidnightItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The cloak of midnight: in the dark, creatures notice its wearer from less far. And whoever has drunk of the vial marked «Small» they hardly notice at all. */
@Mixin(LivingEntity.class)
public abstract class UnseenMixin {
    @Inject(method = "getAttackDistanceScalingFactor", at = @At("RETURN"), cancellable = true)
    private void dreamrift$unseen(Entity entity, CallbackInfoReturnable<Double> cir) {
        double k = MidnightItems.unseen((LivingEntity)(Object)this) * (com.windykindy49.dreamrift.bed.item.Small.is((LivingEntity)(Object)this) ? com.windykindy49.dreamrift.bed.item.Small.NOTICED : 1.0)
            * (com.windykindy49.dreamrift.bed.item.Toys5.Shield.wall((LivingEntity)(Object)this) ? com.windykindy49.dreamrift.bed.item.Toys5.Shield.NOTICED : 1.0);
        if (k < 1.0) {
            cir.setReturnValue(cir.getReturnValue() * k);
        }
    }
}
