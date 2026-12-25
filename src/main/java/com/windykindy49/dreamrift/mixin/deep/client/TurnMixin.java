package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.client.DeepClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** When the last of memory goes, up and down change places; and when he who sleeps turns his head, it leans over. */
@Mixin(GameRenderer.class)
public abstract class TurnMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"))
    private void dreamrift$turnsOver(MatrixStack matrices, float delta, CallbackInfo ci) {
        float turned = DeepClient.turned(delta) + DeepClient.leans(delta);
        if (turned > 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(turned));
        }
    }
}
