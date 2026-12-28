package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.ClientDream;
import com.windykindy49.dreamrift.client.sound.DreamEcho;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.sound.SoundCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * On the common plane every sound of the world comes dulled, as through a wall of water: quieter and lower. The air of the plane itself
 * and its music do not. Where OpenAL can take the heights off a sound ({@link DreamEcho}) that is what dulls it, and here only a little is added.
 */
@Mixin(SoundSystem.class)
public abstract class MuffleMixin {
    private static boolean dreamrift$worldly(SoundCategory category) {
        return category != SoundCategory.MASTER && category != SoundCategory.MUSIC && category != SoundCategory.AMBIENT && category != SoundCategory.VOICE;
    }

    @Inject(method = "getAdjustedVolume(FLnet/minecraft/sound/SoundCategory;)F", at = @At("RETURN"), cancellable = true)
    private void dreamrift$quieter(float volume, SoundCategory category, CallbackInfoReturnable<Float> cir) {
        if (dreamrift$worldly(category) && ClientDream.muffled()) {
            cir.setReturnValue(cir.getReturnValueF() * (DreamEcho.dulls() ? 0.8F : 0.6F));
        }
    }

    /** (In one room of the chapter «Under the bed» somebody goes about near whom nothing at all is to be heard.) */
    @Inject(method = "getAdjustedVolume(FLnet/minecraft/sound/SoundCategory;)F", at = @At("RETURN"), cancellable = true)
    private void dreamrift$hushed(float volume, SoundCategory category, CallbackInfoReturnable<Float> cir) {
        float heard = com.windykindy49.dreamrift.bed.client.Abroad.heard();
        if (heard < 1.0F && category != SoundCategory.MASTER) {
            cir.setReturnValue(cir.getReturnValueF() * heard);
        }
    }

    /** (Whoever has plugs in their ears hears less of everything but their own dreams.) */
    @Inject(method = "getAdjustedVolume(FLnet/minecraft/sound/SoundCategory;)F", at = @At("RETURN"), cancellable = true)
    private void dreamrift$plugged(float volume, SoundCategory category, CallbackInfoReturnable<Float> cir) {
        if (dreamrift$worldly(category) && com.windykindy49.dreamrift.quiet.client.QuietClient.plugged()) {
            cir.setReturnValue(cir.getReturnValueF() * 0.4F);
        }
    }

    private SoundInstance dreamrift$now;

    /** (Near a heart that sleeps all is as if it were far away. What is begun there is asked for by how loud it is and not by where it is: so that is kept for as long as it takes.) */
    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"))
    private void dreamrift$begins(SoundInstance sound, CallbackInfo ci) {
        this.dreamrift$now = sound;
    }

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("RETURN"))
    private void dreamrift$begun(SoundInstance sound, CallbackInfo ci) {
        this.dreamrift$now = null;
    }

    @Inject(method = "getAdjustedVolume(FLnet/minecraft/sound/SoundCategory;)F", at = @At("RETURN"), cancellable = true)
    private void dreamrift$deadened(float volume, SoundCategory category, CallbackInfoReturnable<Float> cir) {
        if (this.dreamrift$now != null && dreamrift$worldly(category)) {
            cir.setReturnValue(cir.getReturnValueF() * com.windykindy49.dreamrift.quiet.client.QuietClient.deadened(this.dreamrift$now));
        }
    }

    @Inject(method = "getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F", at = @At("RETURN"), cancellable = true)
    private void dreamrift$deadenedStill(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
        if (this.dreamrift$now == null && dreamrift$worldly(sound.getCategory())) {
            cir.setReturnValue(cir.getReturnValueF() * com.windykindy49.dreamrift.quiet.client.QuietClient.deadened(sound));
        }
    }

    @Inject(method = "getAdjustedPitch", at = @At("RETURN"), cancellable = true)
    private void dreamrift$lower(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
        if (dreamrift$worldly(sound.getCategory()) && ClientDream.muffled()) {
            cir.setReturnValue(Math.max(0.5F, cir.getReturnValueF() * (DreamEcho.dulls() ? 0.93F : 0.84F)));
        }
    }
}
