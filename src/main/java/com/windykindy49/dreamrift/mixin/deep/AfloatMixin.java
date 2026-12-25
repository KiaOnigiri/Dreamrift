package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.Deep;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Whoever swims in the deep is not flying. The water there is no block, so a server on which one may not fly sees nothing but air about a swimmer, and would put them out after four seconds.
 */
@Mixin(ServerPlayNetworkHandler.class)
public abstract class AfloatMixin {
    @Inject(method = "isEntityOnAir", at = @At("HEAD"), cancellable = true)
    private void dreamrift$afloat(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Deep.is(entity.getWorld())) {
            cir.setReturnValue(false);
        }
    }
}
