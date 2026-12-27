package com.windykindy49.dreamrift.mixin.quiet.client;

import com.windykindy49.dreamrift.quiet.client.BothHands;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever draws up a quilt or rocks a bed does it with both hands, and has nothing else in them. */
@Mixin(HeldItemRenderer.class)
public abstract class BothHandsMixin {
    @Inject(method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$tends(float tickDelta, MatrixStack matrices, VertexConsumerProvider.Immediate consumers, ClientPlayerEntity player, int light, CallbackInfo ci) {
        if (BothHands.shown(tickDelta) > 0.001F) {
            BothHands.draw(matrices, consumers, player, light, tickDelta);
            consumers.draw();
            ci.cancel();
        }
    }
}
