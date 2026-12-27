package com.windykindy49.dreamrift.mixin.client.night;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.guard.strange.client.StrangeGuardsClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Whoever sits on the ground is that much lower. */
@Mixin(EntityRenderDispatcher.class)
public abstract class SitsMixin {
    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/EntityRenderer;getPositionOffset(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d dreamrift$sits(Vec3d off, Entity entity, double x, double y, double z, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        double low = StrangeGuardsClient.low(entity, delta);
        return low == 0.0 ? off : off.add(0.0, -low, 0.0);
    }
}
