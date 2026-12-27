package com.windykindy49.dreamrift.mixin.client.night;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.guard.night.client.NightGuardsClient;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** To whoever has drunk the tea of petals the sky of the night gives as much light as an overcast day. Where no light of the sky comes it is as dark as before. */
@Mixin(LightmapTextureManager.class)
public abstract class MoonsightMixin {
    @ModifyExpressionValue(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;getSkyBrightness(F)F"))
    private float dreamrift$moonsight(float bright, float delta) {
        float s = NightGuardsClient.sight(delta);
        return s <= 0.0F ? bright : Math.max(bright, bright + (0.66F - bright) * s);
    }
}
