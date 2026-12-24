package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.client.DeepClient;
import com.windykindy49.dreamrift.deep.client.DeepLoops;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The noise the game gives to all water gives way, the deeper one is, to what the deep itself sounds like. */
@Mixin(targets = "net.minecraft.client.sound.AmbientSoundLoops$Underwater")
public abstract class WaterNoiseMixin extends MovingSoundInstance {
    protected WaterNoiseMixin(SoundEvent sound, SoundCategory category, Random random) {
        super(sound, category, random);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void dreamrift$gives(CallbackInfo ci) {
        if (DeepClient.here()) {
            this.volume *= DeepLoops.water();
        }
    }
}
