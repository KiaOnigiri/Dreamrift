package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.Senses;
import com.windykindy49.dreamrift.waking.client.WakingClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Doors and lids that are heard when they have long been shut. */
@Mixin(SoundManager.class)
public abstract class LateDoorMixin {
    @Shadow
    public abstract void play(SoundInstance sound, int delay);

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$late(SoundInstance sound, CallbackInfo ci) {
        if (WakingClient.kind != 0 && Senses.late(sound)) {
            this.play(sound, Senses.LATE);
            ci.cancel();
        }
    }
}
