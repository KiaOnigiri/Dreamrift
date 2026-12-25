package com.windykindy49.dreamrift.mixin.deep.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.deep.client.Forgetting;
import com.windykindy49.dreamrift.deep.client.HeldModels;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** With a camera at one's eye there are no hands to be seen; and to one who has forgotten oneself they, and what is in them, are only shapes. */
@Mixin(HeldItemRenderer.class)
public abstract class HandMixin {
    @Inject(method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$shape(float delta, MatrixStack matrices, VertexConsumerProvider.Immediate to, ClientPlayerEntity player, int light, CallbackInfo ci) {
        if (HeldModels.hidden()) {
            ci.cancel();
            return;
        }
        float gone = Forgetting.self();
        if (gone > 0.0F) {
            to.draw();
            float v = 1.0F - gone * 0.97F;
            RenderSystem.setShaderColor(v, v, Math.min(1.0F, v + 0.02F), 1.0F);
        }
    }

    @Inject(method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V", at = @At("RETURN"))
    private void dreamrift$shapeDrawn(float delta, MatrixStack matrices, VertexConsumerProvider.Immediate to, ClientPlayerEntity player, int light, CallbackInfo ci) {
        if (Forgetting.self() > 0.0F) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
