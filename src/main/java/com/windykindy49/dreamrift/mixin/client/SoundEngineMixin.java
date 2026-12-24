package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.sound.DreamEcho;
import net.minecraft.client.sound.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What places answer with is made in the device the game opens, and goes with it. */
@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
    @Shadow
    private long devicePointer;

    @Inject(method = "init", at = @At("TAIL"))
    private void dreamrift$born(String device, boolean directional, CallbackInfo ci) {
        DreamEcho.born(this.devicePointer);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void dreamrift$gone(CallbackInfo ci) {
        DreamEcho.gone();
    }
}
