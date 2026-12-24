package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.WakingClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.texture.NativeImage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The light in a false morning is a little warmer than it ought to be. One sees it only when one has come to for true. */
@Mixin(LightmapTextureManager.class)
public abstract class WarmLightMixin {
    @Shadow
    @Final
    private NativeImage image;

    @Inject(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/texture/NativeImageBackedTexture;upload()V"))
    private void dreamrift$warm(float delta, CallbackInfo ci) {
        if (WakingClient.kind == 0) {
            return;
        }
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = this.image.getColor(x, y);
                int r = c & 255, g = c >> 8 & 255, b = c >> 16 & 255;
                this.image.setColor(x, y, 0xFF000000 | (int)(b * 0.9F) << 16 | (int)(g * 0.985F) << 8 | Math.min(255, (int)(r * 1.035F) + 1));
            }
        }
    }
}
