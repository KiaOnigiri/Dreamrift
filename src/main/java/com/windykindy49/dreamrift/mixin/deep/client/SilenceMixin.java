package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.client.Hush;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.sound.SoundCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Where there is no sound, there is none of any kind: what begins there is not begun, and what is going on is let down to nothing. */
@Mixin(SoundSystem.class)
public abstract class SilenceMixin {
    /** The sound that is being begun or gone over just now: how loud it may be is asked by its kind alone. */
    @Unique
    private SoundInstance dreamrift$now;

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$notHere(SoundInstance sound, CallbackInfo ci) {
        if (Hush.mutes(sound)) {
            ci.cancel();
            return;
        }
        this.dreamrift$now = sound;
    }

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("RETURN"))
    private void dreamrift$begun(SoundInstance sound, CallbackInfo ci) {
        this.dreamrift$now = null;
    }

    @Inject(method = "getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F", at = @At("HEAD"))
    private void dreamrift$ofWhich(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
        this.dreamrift$now = sound;
    }

    @Inject(method = "getAdjustedVolume(FLnet/minecraft/sound/SoundCategory;)F", at = @At("RETURN"), cancellable = true)
    private void dreamrift$letDown(float volume, SoundCategory category, CallbackInfoReturnable<Float> cir) {
        float left = Hush.left(this.dreamrift$now, category);
        if (left < 1.0F && cir.getReturnValueF() > 0.0F) {
            cir.setReturnValue(Math.max(0.0001F, cir.getReturnValueF() * left));
        }
    }
}
