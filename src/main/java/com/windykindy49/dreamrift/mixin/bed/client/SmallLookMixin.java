package com.windykindy49.dreamrift.mixin.bed.client;

import com.windykindy49.dreamrift.bed.item.Small;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever is small is drawn as small as they are. */
@Mixin(PlayerEntityRenderer.class)
public abstract class SmallLookMixin {
    @Inject(method = "scale(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;F)V", at = @At("TAIL"))
    private void dreamrift$small(AbstractClientPlayerEntity player, MatrixStack matrices, float delta, CallbackInfo ci) {
        if (Small.is(player)) {
            matrices.scale(Small.SIZE, Small.SIZE, Small.SIZE);
        }
    }
}
