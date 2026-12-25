package com.windykindy49.dreamrift.mixin.deep.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.client.DeepClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Going under and coming out has a voice of its own in the deep, and the noise the game gives to all water stays away: the deep has its own air (DeepPlaces). */
@Mixin(ClientPlayerEntity.class)
public abstract class UnderMixin {
    @ModifyExpressionValue(method = "updateWaterSubmersionState", at = @At(value = "FIELD", target = "Lnet/minecraft/sound/SoundEvents;AMBIENT_UNDERWATER_ENTER:Lnet/minecraft/sound/SoundEvent;"))
    private SoundEvent dreamrift$goesUnder(SoundEvent sound) {
        return DeepClient.here() ? DeepSounds.UNDER : sound;
    }

    @ModifyExpressionValue(method = "updateWaterSubmersionState", at = @At(value = "FIELD", target = "Lnet/minecraft/sound/SoundEvents;AMBIENT_UNDERWATER_EXIT:Lnet/minecraft/sound/SoundEvent;"))
    private SoundEvent dreamrift$comesOut(SoundEvent sound) {
        return DeepClient.here() ? DeepSounds.OUT : sound;
    }

    @WrapWithCondition(method = "updateWaterSubmersionState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sound/SoundManager;play(Lnet/minecraft/client/sound/SoundInstance;)V"))
    private boolean dreamrift$hasItsOwnAir(SoundManager manager, SoundInstance noise) {
        return !DeepClient.here();
    }
}
