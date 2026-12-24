package com.windykindy49.dreamrift.client.sound;

import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.MathHelper;

/** Something that is heard from everywhere at once and comes and goes slowly: the air of a place, or a piece of music. */
final class Line extends MovingSoundInstance {
    final Place place;
    /** How loud it is to be, and how much of that it gains or loses in a tick. */
    float want;
    float step;
    int age;
    private boolean leaving;

    Line(Place place, SoundEvent sound, SoundCategory category, boolean round, float step) {
        super(sound, category, SoundInstance.createRandom());
        this.place = place;
        this.repeat = round;
        this.repeatDelay = 0;
        this.volume = 0.01F;
        this.step = step;
        this.relative = true;
        this.attenuationType = AttenuationType.NONE;
    }

    /** It fades and is over. */
    void leave(float step) {
        this.leaving = true;
        this.want = 0.0F;
        this.step = step;
    }

    boolean isLeaving() {
        return this.leaving;
    }

    @Override
    public void tick() {
        this.age++;
        this.volume = MathHelper.stepTowards(this.volume, this.want, this.step);
        if (this.leaving && this.volume <= 0.001F) {
            this.setDone();
        }
    }

    /** At first it is all but silent, and the game does not begin what is silent. */
    @Override
    public boolean shouldAlwaysPlay() {
        return true;
    }
}
