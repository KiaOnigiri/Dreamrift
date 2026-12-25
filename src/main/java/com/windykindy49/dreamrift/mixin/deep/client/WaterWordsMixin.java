package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.client.DeepClient;
import net.minecraft.client.sound.AmbientSoundPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What the game lets be heard now and then in every water is not heard in the deep, where something else is. */
@Mixin(AmbientSoundPlayer.class)
public abstract class WaterWordsMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void dreamrift$quiet(CallbackInfo ci) {
        if (DeepClient.here()) {
            ci.cancel();
        }
    }
}
