package com.windykindy49.dreamrift.mixin.hotel.client;

import com.windykindy49.dreamrift.hotel.client.UpperEyes;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** While the room goes round, what is to be drawn is what is seen then, and not what will be seen when it stands. */
@Mixin(WorldRenderer.class)
public abstract class HotelFrustumMixin {
    @ModifyVariable(method = "setupFrustum", at = @At("HEAD"), argsOnly = true)
    private Matrix4f dreamrift$goesRound(Matrix4f projection) {
        Matrix4f by = UpperEyes.tilt(MinecraftClient.getInstance().getTickDelta(), false);
        return by == null ? projection : new Matrix4f(projection).mul(by);
    }
}
