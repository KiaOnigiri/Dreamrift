package com.windykindy49.dreamrift.mixin.client.seam;

import com.windykindy49.dreamrift.client.wonder.Skins;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Whoever sleeps has their eyes closed. */
@Mixin(PlayerEntityRenderer.class)
public abstract class ClosedEyesMixin {
    @Inject(method = "getTexture(Lnet/minecraft/client/network/AbstractClientPlayerEntity;)Lnet/minecraft/util/Identifier;", at = @At("RETURN"), cancellable = true, require = 0)
    private void dreamrift$closed(AbstractClientPlayerEntity player, CallbackInfoReturnable<Identifier> cir) {
        if (player.isSleeping() && cir.getReturnValue() != null) {
            cir.setReturnValue(Skins.asleep(cir.getReturnValue()));
        }
    }
}
