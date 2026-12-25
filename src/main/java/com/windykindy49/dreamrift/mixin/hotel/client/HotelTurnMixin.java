package com.windykindy49.dreamrift.mixin.hotel.client;

import com.windykindy49.dreamrift.hotel.client.UpperEyes;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Up the wall and on over the ceiling: the room goes round, and the hands do not. */
@Mixin(GameRenderer.class)
public abstract class HotelTurnMixin {
    @Inject(method = "renderWorld", at = @At("HEAD"))
    private void dreamrift$begins(float tickDelta, long limitTime, MatrixStack matrices, CallbackInfo ci) {
        UpperEyes.begins();
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"))
    private void dreamrift$goesRound(MatrixStack matrices, float delta, CallbackInfo ci) {
        Matrix4f by = UpperEyes.tilt(delta, true);
        if (by != null) {
            matrices.multiplyPositionMatrix(by);
        }
    }
}
