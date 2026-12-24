package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.registry.ModEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** When vigour runs out, sleepiness comes back for ten seconds. */
@Mixin(LivingEntity.class)
public abstract class VigorMixin {
    /** All effects are being taken off at once (milk, a totem, the command). Till that is over nothing may be put among them: the game walks over them, and would stop. */
    @Unique
    private boolean dreamrift$clearing;
    @Unique
    private boolean dreamrift$owed;

    @Inject(method = "onStatusEffectRemoved", at = @At("TAIL"))
    private void dreamrift$vigorEnds(StatusEffectInstance effect, CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;
        if (!self.getWorld().isClient() && effect.getEffectType() == ModEffects.VIGOR && self.isAlive()) {
            if (this.dreamrift$clearing) {
                this.dreamrift$owed = true;
            } else {
                self.addStatusEffect(new StatusEffectInstance(ModEffects.DROWSINESS, 200, 0));
            }
        }
    }

    @Inject(method = "clearStatusEffects", at = @At("HEAD"))
    private void dreamrift$clearBegins(CallbackInfoReturnable<Boolean> cir) {
        this.dreamrift$clearing = true;
        this.dreamrift$owed = false;
    }

    @Inject(method = "clearStatusEffects", at = @At("RETURN"))
    private void dreamrift$clearEnds(CallbackInfoReturnable<Boolean> cir) {
        this.dreamrift$clearing = false;
        if (this.dreamrift$owed) {
            this.dreamrift$owed = false;
            LivingEntity self = (LivingEntity)(Object)this;
            if (self.isAlive()) {
                self.addStatusEffect(new StatusEffectInstance(ModEffects.DROWSINESS, 200, 0));
            }
        }
    }
}
