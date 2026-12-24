package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.Noticing;
import com.windykindy49.dreamrift.waking.client.WakingClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A beast that goes tail first, or is as big as a shed, or as small as a loaf; a painting that hangs head down. */
@Mixin(EntityRenderDispatcher.class)
public abstract class PoseMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/EntityRenderer;render(Lnet/minecraft/entity/Entity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private void dreamrift$turned(Entity entity, double x, double y, double z, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        if (WakingClient.kind == 0) {
            return;
        }
        if (WakingClient.isAbout("pet_backwards", entity)) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        } else if (WakingClient.isAbout("beast_big", entity)) {
            // of no size a beast is of
            matrices.scale(Noticing.BIG, Noticing.BIG, Noticing.BIG);
        } else if (WakingClient.isAbout("beast_small", entity)) {
            matrices.scale(Noticing.SMALL, Noticing.SMALL, Noticing.SMALL);
        } else if (entity instanceof PaintingEntity && WakingClient.isAbout("painting_down", entity)) {
            Direction out = entity.getHorizontalFacing();
            matrices.multiply(RotationAxis.of(new Vector3f(out.getOffsetX(), 0.0F, out.getOffsetZ())).rotationDegrees(180.0F));
        }
    }
}
