package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.sound.DreamScore;
import net.minecraft.client.sound.MusicTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Where the mod has music of its own the game's keeps silent, and begins again some while after the place is left. */
@Mixin(MusicTracker.class)
public abstract class MusicTrackerMixin {
    @Shadow
    private int timeUntilNextSong;

    @Shadow
    public abstract void stop();

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void dreamrift$waits(CallbackInfo ci) {
        if (DreamScore.rules()) {
            this.stop();
            this.timeUntilNextSong = 1200;                 // (stop() puts a little to it every time it is called)
            ci.cancel();
        }
    }
}
