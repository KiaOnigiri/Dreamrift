package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.Gifts;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** How far an explosion throws one: the same as with a blow, see {@link SteadyMixin}. */
@Mixin(ProtectionEnchantment.class)
public abstract class BlastMixin {
    @Inject(method = "transformExplosionKnockback(Lnet/minecraft/entity/LivingEntity;D)D", at = @At("RETURN"), cancellable = true)
    private static void dreamrift$steady(LivingEntity who, double push, CallbackInfoReturnable<Double> cir) {
        double k = Gifts.pushed(who);
        if (k != 1.0) {
            cir.setReturnValue(cir.getReturnValue() * k);
        }
    }
}
