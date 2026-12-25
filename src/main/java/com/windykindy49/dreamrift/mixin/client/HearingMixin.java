package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.sound.Hearing;
import java.util.Map;
import net.minecraft.client.sound.Channel;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Everything that sounds is told how far the one who hears it has sunk into sleep, and so is whatever begins to sound meanwhile. */
@Mixin(SoundSystem.class)
public abstract class HearingMixin implements Hearing.Ears {
    @Shadow
    private boolean started;
    @Shadow
    @Final
    private Map<SoundInstance, Channel.SourceManager> sources;

    @Override
    public void dreamrift$sink(float deep) {
        if (this.started) {
            this.sources.forEach((sound, manager) -> {
                if (Hearing.sinks(sound)) {
                    manager.run(source -> ((Hearing.Ears)source).dreamrift$sink(deep));
                }
            });
        }
    }

    /** (Before it is told to play, so that not even its first moment is heard as by one who is awake.) */
    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 1, shift = At.Shift.AFTER))
    private void dreamrift$begins(SoundInstance sound, CallbackInfo ci) {
        float deep = Hearing.deep();
        Channel.SourceManager manager = deep > 0.0F && Hearing.sinks(sound) ? this.sources.get(sound) : null;
        if (manager != null) {
            manager.run(source -> ((Hearing.Ears)source).dreamrift$sink(deep));
        }
    }
}
