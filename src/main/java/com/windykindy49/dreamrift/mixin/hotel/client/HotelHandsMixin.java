package com.windykindy49.dreamrift.mixin.hotel.client;

import com.windykindy49.dreamrift.hotel.client.HotelEyes;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hands that shake with fright: only the hands, never the sight. The game's own setting for distortion says how much, and nothing at all if it says so. */
@Mixin(HeldItemRenderer.class)
public abstract class HotelHandsMixin {
    @Inject(method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V", at = @At("HEAD"))
    private void dreamrift$shake(float tickDelta, MatrixStack matrices, VertexConsumerProvider.Immediate consumers, ClientPlayerEntity player, int light, CallbackInfo ci) {
        float how = (HotelEyes.shaking(tickDelta) - 0.2F) / 0.8F * MinecraftClient.getInstance().options.getDistortionEffectScale().getValue().floatValue();
        if (how > 0.0F) {
            float t = player.age + tickDelta;
            matrices.translate((MathHelper.sin(t * 1.9F) + MathHelper.sin(t * 3.1F + 1.0F) * 0.6F) * 0.0055F * how, (MathHelper.sin(t * 2.3F + 2.0F) + MathHelper.sin(t * 3.7F) * 0.5F) * 0.0065F * how, 0.0F);
        }
    }
}
