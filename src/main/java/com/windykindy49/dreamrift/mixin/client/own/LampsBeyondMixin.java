package com.windykindy49.dreamrift.mixin.client.own;

import com.windykindy49.dreamrift.hotel.own.client.Lamps;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What is drawn of another world, through a door or in a window, is lit by the lamps and the sky of that world. */
@Mixin(LightmapTextureManager.class)
public abstract class LampsBeyondMixin {
    @Shadow
    private float flickerIntensity;

    @Inject(method = "enable", at = @At("HEAD"), cancellable = true)
    private void dreamrift$lamps(CallbackInfo ci) {
        if (Lamps.laid(this.flickerIntensity)) {
            ci.cancel();
        }
    }
}
