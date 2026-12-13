package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.registry.ModEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** When vigour runs out, sleepiness comes back for ten seconds. */
@Mixin(LivingEntity.class)
public abstract class VigorMixin {
    @Inject(method = "onStatusEffectRemoved", at = @At("TAIL"))
    private void dreamrift$vigorEnds(StatusEffectInstance effect, CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;
        if (!self.getWorld().isClient() && effect.getEffectType() == ModEffects.VIGOR && self.isAlive()) {
            self.addStatusEffect(new StatusEffectInstance(ModEffects.DROWSINESS, 200, 0));
        }
    }
}
