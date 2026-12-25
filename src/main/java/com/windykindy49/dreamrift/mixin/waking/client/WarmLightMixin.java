package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.WakingClient;
import com.windykindy49.dreamrift.waking.client.WakingEffects;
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
        if (WakingEffects.white()) {
            // canvas has a light of its own: what is drawn on it lies in an even day, and is only a little darker where it would be dark at home
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    int c = x + y >= 28 ? 0xFFFFFFFF : this.image.getColor(x, y);
                    this.image.setColor(x, y, 0xFF000000 | dreamrift$lit(c >> 16 & 255) << 16 | dreamrift$lit(c >> 8 & 255) << 8 | dreamrift$lit(c & 255));
                }
            }
            return;
        }
        // in the halls there is light that comes from nowhere
        float glow = WakingClient.scene.getBoolean("glow") ? 0.34F : 0.0F;
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = this.image.getColor(x, y);
                int r = c & 255, g = c >> 8 & 255, b = c >> 16 & 255;
                if (glow > 0.0F) {
                    r += (int)((236 - Math.min(236, r)) * glow);
                    g += (int)((222 - Math.min(222, g)) * glow);
                    b += (int)((204 - Math.min(204, b)) * glow);
                }
                this.image.setColor(x, y, 0xFF000000 | (int)(b * 0.9F) << 16 | (int)(g * 0.985F) << 8 | Math.min(255, (int)(r * 1.035F) + 1));
            }
        }
    }

    private static int dreamrift$lit(int part) {
        return 255 - (255 - part) * 33 / 255;
    }
}
