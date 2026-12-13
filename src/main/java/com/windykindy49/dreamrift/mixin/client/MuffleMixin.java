package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.ClientDream;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.sound.SoundCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** On the common plane every sound of the world comes dulled, as through a wall of water: quieter and lower. The air of the plane itself and its music do not. */
@Mixin(SoundSystem.class)
public abstract class MuffleMixin {
    private static boolean dreamrift$worldly(SoundCategory category) {
        return category != SoundCategory.MASTER && category != SoundCategory.MUSIC && category != SoundCategory.AMBIENT && category != SoundCategory.VOICE;
    }

    @Inject(method = "getAdjustedVolume(FLnet/minecraft/sound/SoundCategory;)F", at = @At("RETURN"), cancellable = true)
    private void dreamrift$quieter(float volume, SoundCategory category, CallbackInfoReturnable<Float> cir) {
        if (dreamrift$worldly(category) && ClientDream.muffled()) {
            cir.setReturnValue(cir.getReturnValueF() * 0.6F);
        }
    }

    @Inject(method = "getAdjustedPitch", at = @At("RETURN"), cancellable = true)
    private void dreamrift$lower(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
        if (dreamrift$worldly(sound.getCategory()) && ClientDream.muffled()) {
            cir.setReturnValue(Math.max(0.5F, cir.getReturnValueF() * 0.84F));
        }
    }
}
