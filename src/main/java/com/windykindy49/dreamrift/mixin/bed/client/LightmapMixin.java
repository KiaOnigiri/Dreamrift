package com.windykindy49.dreamrift.mixin.bed.client;

import com.windykindy49.dreamrift.bed.client.Night;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.texture.NativeImage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** In the child's room light is what the hour of its evening makes it. Everywhere else it is as the game has it. */
@Mixin(LightmapTextureManager.class)
public class LightmapMixin {
    @Shadow
    @Final
    private NativeImage image;
    @Shadow
    @Final
    private MinecraftClient client;

    @Inject(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/texture/NativeImageBackedTexture;upload()V"))
    private void dreamrift$room(float delta, CallbackInfo ci) {
        if (!Night.in(this.client.world)) {
            return;
        }
        float gamma = this.client.options.getGamma().getValue().floatValue();
        for (int sky = 0; sky < 16; sky++) {
            for (int block = 0; block < 16; block++) {
                this.image.setColor(block, sky, Night.colour(block, sky, gamma, delta));
            }
        }
    }
}
