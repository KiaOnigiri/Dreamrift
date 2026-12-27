package com.windykindy49.dreamrift.mixin.guard;

import com.windykindy49.dreamrift.guard.strange.Tales;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever listens to a story has no thoughts of their own. */
@Mixin(MobEntity.class)
public abstract class ListensMixin {
    @Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
    private void dreamrift$listens(CallbackInfo ci) {
        if (Tales.leads((MobEntity)(Object)this)) {
            ci.cancel();
        }
    }
}
