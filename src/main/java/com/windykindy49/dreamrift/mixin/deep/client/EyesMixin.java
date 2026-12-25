package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.client.Forgetting;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Eyes that shine go out with the faces they are in. */
@Mixin(EyesFeatureRenderer.class)
public abstract class EyesMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void dreamrift$shut(MatrixStack matrices, VertexConsumerProvider to, int light, Entity entity, float limbAngle, float limbDistance, float delta, float age, float headYaw, float headPitch, CallbackInfo ci) {
        if (Forgetting.faces() > 0.5F) {
            ci.cancel();
        }
    }
}
