package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.sound.DreamEcho;
import com.windykindy49.dreamrift.client.sound.Hearing;
import net.minecraft.client.sound.Source;
import org.lwjgl.openal.AL10;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A sound that begins in a place of the mod is answered by the place; and one that goes on while its listener falls asleep sinks with them. All of it on the thread of sounds. */
@Mixin(Source.class)
public abstract class SourceMixin implements Hearing.Ears {
    @Shadow
    @Final
    private int pointer;
    /** How far the listener had sunk when this sound was last told. */
    @Unique
    private float dreamrift$deep;

    @Inject(method = "play", at = @At("HEAD"))
    private void dreamrift$answered(CallbackInfo ci) {
        DreamEcho.dress(this.pointer);
        if (this.dreamrift$deep > 0.0F) {
            DreamEcho.sink(this.pointer, this.dreamrift$deep);
        }
    }

    @Override
    public void dreamrift$sink(float deep) {
        if (deep != this.dreamrift$deep) {
            float pitch = AL10.alGetSourcef(this.pointer, AL10.AL_PITCH) / Hearing.slow(this.dreamrift$deep);
            this.dreamrift$deep = deep;
            DreamEcho.sink(this.pointer, deep);
            AL10.alSourcef(this.pointer, AL10.AL_PITCH, pitch * Hearing.slow(deep));
        }
    }

    /** (The game sets the pitch of some sounds anew at every tick.) */
    @ModifyVariable(method = "setPitch", at = @At("HEAD"), argsOnly = true)
    private float dreamrift$slower(float pitch) {
        return this.dreamrift$deep > 0.0F ? pitch * Hearing.slow(this.dreamrift$deep) : pitch;
    }
}
