package com.windykindy49.dreamrift.mixin.bed.client;

import com.windykindy49.dreamrift.bed.client.Tremor;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** When somebody as high as a house sets down a foot, one feels it. */
@Mixin(GameRenderer.class)
public abstract class TremorMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"))
    private void dreamrift$tremor(MatrixStack matrices, float delta, CallbackInfo ci) {
        Tremor.shake(matrices, delta);
    }
}
