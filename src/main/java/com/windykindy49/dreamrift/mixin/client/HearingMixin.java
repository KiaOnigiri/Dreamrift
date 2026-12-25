package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.sound.Hearing;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.sound.Channel;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.TickableSoundInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Everything that sounds is told how far the one who hears it has sunk into sleep, and so is whatever begins to sound meanwhile. */
@Mixin(SoundSystem.class)
public abstract class HearingMixin implements Hearing.Ears, Hearing.Carrier {
    @Shadow
    private boolean started;
    @Shadow
    @Final
    private Map<SoundInstance, Channel.SourceManager> sources;
    @Shadow
    @Final
    private Map<SoundInstance, Integer> startTicks;
    @Shadow
    @Final
    private List<TickableSoundInstance> soundsToPlayNextTick;
    /** What sounds on from the world one has just left, and how deep it has sunk: it does not come up again. */
    @Unique
    private final Set<SoundInstance> dreamrift$carried = Collections.newSetFromMap(new IdentityHashMap<>());
    @Unique
    private float dreamrift$low;

    @Shadow
    public abstract void stop(SoundInstance sound);

    @Override
    public void dreamrift$sink(float deep) {
        if (this.started) {
            this.dreamrift$low = Hearing.carrying() ? Math.max(this.dreamrift$low, deep) : deep;
            this.sources.forEach((sound, manager) -> {
                if (Hearing.sinks(sound)) {
                    float to = this.dreamrift$carried.contains(sound) || Hearing.fades(sound) ? this.dreamrift$low : deep;
                    manager.run(source -> ((Hearing.Ears)source).dreamrift$sink(to));
                }
            });
        }
    }

    @Override
    public void dreamrift$carry() {
        this.dreamrift$letGo();
        if (!this.started) {
            return;
        }
        for (SoundInstance sound : List.copyOf(this.sources.keySet())) {
            if (Hearing.again(sound)) {
                this.stop(sound);
            } else if (!Hearing.goesOn(sound)) {
                this.dreamrift$carried.add(sound);
            }
        }
        // what was only about to begin does not
        this.startTicks.clear();
        this.soundsToPlayNextTick.clear();
        this.dreamrift$low = Hearing.deep();
    }

    @Override
    public void dreamrift$letGo() {
        List.copyOf(this.dreamrift$carried).forEach(this::stop);
        this.dreamrift$carried.clear();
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
