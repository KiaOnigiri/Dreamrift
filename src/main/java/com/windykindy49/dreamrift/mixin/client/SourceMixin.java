package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.sound.DreamEcho;
import net.minecraft.client.sound.Source;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A sound that begins in a place of the mod is answered by the place. */
@Mixin(Source.class)
public abstract class SourceMixin {
    @Shadow
    @Final
    private int pointer;

    @Inject(method = "play", at = @At("HEAD"))
    private void dreamrift$answered(CallbackInfo ci) {
        DreamEcho.dress(this.pointer);
    }
}
