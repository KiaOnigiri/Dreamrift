package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.sound.Hearing;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Hands on to the system of sounds how far the listener has sunk. */
@Mixin(SoundManager.class)
public abstract class SoundManagerMixin implements Hearing.Ears, Hearing.Carrier {
    @Shadow
    @Final
    private SoundSystem soundSystem;

    @Override
    public void dreamrift$sink(float deep) {
        ((Hearing.Ears)this.soundSystem).dreamrift$sink(deep);
    }

    @Override
    public void dreamrift$carry() {
        ((Hearing.Carrier)this.soundSystem).dreamrift$carry();
    }

    @Override
    public void dreamrift$letGo() {
        ((Hearing.Carrier)this.soundSystem).dreamrift$letGo();
    }
}
