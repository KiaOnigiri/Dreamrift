package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Nobody is put out of the game for floating in a dream. The water of the deep is no block, in a dream within a dream one falls upwards, and here and there somebody is held in the air:
 * a server on which one may not fly saw nothing but air about them, and after four seconds they were gone.
 */
@Mixin(ServerPlayNetworkHandler.class)
public abstract class AfloatMixin {
    @Inject(method = "isEntityOnAir", at = @At("HEAD"), cancellable = true)
    private void dreamrift$afloat(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity.getWorld().getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID)) {
            cir.setReturnValue(false);
        }
    }
}
