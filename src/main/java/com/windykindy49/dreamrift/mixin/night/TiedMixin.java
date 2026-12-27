package com.windykindy49.dreamrift.mixin.night;

import com.windykindy49.dreamrift.guard.night.NightGuards;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever has a loop of thread about them does not jump. */
@Mixin(LivingEntity.class)
public abstract class TiedMixin {
    @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
    private void dreamrift$tied(CallbackInfo ci) {
        if (((LivingEntity)(Object)this).hasStatusEffect(NightGuards.TIED)) {
            ci.cancel();
        }
    }
}
