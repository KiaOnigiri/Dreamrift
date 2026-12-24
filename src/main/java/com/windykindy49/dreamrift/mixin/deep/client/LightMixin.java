package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.client.DeepSky;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The light of the deep has no sun in it: under everything lies what comes down through the water, less and bluer the deeper one is, and lamps are laid over that. */
@Mixin(LightmapTextureManager.class)
public abstract class LightMixin {
    @Shadow
    @Final
    private NativeImageBackedTexture texture;
    @Shadow
    @Final
    private NativeImage image;
    @Shadow
    private boolean dirty;
    @Shadow
    private float flickerIntensity;
    @Shadow
    @Final
    private MinecraftClient client;

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void dreamrift$deepLight(float delta, CallbackInfo ci) {
        if (!this.dirty || !Deep.is(this.client.world) || this.client.player == null) {
            return;
        }
        this.dirty = false;
        float[] all = DeepSky.light();
        float night = this.client.player.hasStatusEffect(StatusEffects.NIGHT_VISION) ? GameRenderer.getNightVisionStrength(this.client.player, delta) : 0.0F, gamma = this.client.options.getGamma().getValue().floatValue();
        for (int block = 0; block < 16; block++) {
            float f = block / 15.0F, q = MathHelper.clamp(f / (4.0F - 3.0F * f) * (this.flickerIntensity * 0.6F + 1.45F), 0.0F, 1.0F);
            float r = q, g = q * ((q * 0.6F + 0.4F) * 0.6F + 0.4F), b = q * (q * q * 0.6F + 0.4F);
            float[] c = {r, g, b};
            int packed = 0xFF000000;
            for (int i = 0; i < 3; i++) {
                float v = 1.0F - (1.0F - all[i]) * (1.0F - c[i]);
                v = MathHelper.lerp(night * 0.5F, v, Math.max(v, 0.85F));
                float h = 1.0F - v;
                v = MathHelper.clamp(MathHelper.lerp(gamma * 0.55F, v, 1.0F - h * h * h), 0.0F, 1.0F);
                packed |= (int)(v * 255.0F) << i * 8;
            }
            for (int sky = 0; sky < 16; sky++) {
                this.image.setColor(block, sky, packed);
            }
        }
        this.texture.upload();
        ci.cancel();
    }
}
