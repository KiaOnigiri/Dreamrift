package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.registry.ModEffects;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A creature that sleeps does not think: no goals, no path, no looking around, until it wakes. */
@Mixin(MobEntity.class)
public abstract class MobSleepMixin {
    @Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
    private void dreamrift$sleep(CallbackInfo ci) {
        MobEntity self = (MobEntity)(Object)this;
        if (self.hasStatusEffect(ModEffects.SLEEP)) {
            self.getNavigation().stop();
            self.setTarget(null);
            self.forwardSpeed = 0.0F;
            self.sidewaysSpeed = 0.0F;
            if (self.hasStatusEffect(ModEffects.SLEEPWALKING) && !self.getWorld().isClient()) {
                com.windykindy49.dreamrift.core.SleepWalk.stepMob(self);
            } else {
                self.setJumping(false);
            }
            ci.cancel();
        }
    }
}
