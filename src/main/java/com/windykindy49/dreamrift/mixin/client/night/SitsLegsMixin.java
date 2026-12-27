package com.windykindy49.dreamrift.mixin.client.night;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.guard.strange.client.StrangeGuardsClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** And has their legs before them, as one has them in a boat. */
@Mixin(LivingEntityRenderer.class)
public abstract class SitsLegsMixin {
    @ModifyExpressionValue(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;hasVehicle()Z", ordinal = 0))
    private boolean dreamrift$sits(boolean rides, LivingEntity entity, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        return rides || StrangeGuardsClient.sits(entity);
    }
}
