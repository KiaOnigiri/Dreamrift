package com.windykindy49.dreamrift.client.sound;

import net.minecraft.sound.SoundEvent;

/**
 * What a place sounds of: the air that goes round in it, what is heard far off now and then and is never found, the music that is
 * played there and the rests between, and how the place answers to every other sound. A place is written once, as a constant; which of
 * them the listener is in is decided by {@link DreamAir}.
 */
public final class Place {
    public final String name;
    SoundEvent air;
    float loud = 0.6F;
    SoundEvent far;
    int farLeast, farMost;
    double farFrom = 9.0, farTo = 18.0;
    /** Whether what is far off is always somewhere behind the listener. */
    boolean behind;
    SoundEvent[] music = {};
    int restLeast = 900, restMost = 2600;
    float musicLoud = 0.7F;
    /** Whether the music goes round without a rest, as it does in a fight. */
    boolean round;
    /** Whether the music of the game keeps silent here although there is none of ours. */
    boolean quiet;
    Echo echo;

    public Place(String name) {
        this.name = name;
    }

    /** The line that goes round here, and how loud. */
    public Place air(SoundEvent sound, float loud) {
        this.air = sound;
        this.loud = loud;
        return this;
    }

    /** What is heard now and then, and how many ticks lie between two of them at least and at most. */
    public Place far(SoundEvent sound, int least, int most) {
        this.far = sound;
        this.farLeast = least;
        this.farMost = most;
        return this;
    }

    public Place farAway(double from, double to, boolean behind) {
        this.farFrom = from;
        this.farTo = to;
        this.behind = behind;
        return this;
    }

    /** What is played here, any one of these at a time, with a rest of so many ticks after each. */
    public Place music(int restLeast, int restMost, SoundEvent... pieces) {
        this.music = pieces;
        this.restLeast = restLeast;
        this.restMost = restMost;
        return this;
    }

    /** One piece that goes round for as long as one is here. */
    public Place round(SoundEvent piece, float loud) {
        this.music = new SoundEvent[] {piece};
        this.round = true;
        this.musicLoud = loud;
        return this;
    }

    /** Nothing at all is played here, and not by the game either: here one listens. */
    public Place quiet() {
        this.quiet = true;
        return this;
    }

    public Place echo(Echo echo) {
        this.echo = echo;
        return this;
    }

    @Override
    public String toString() {
        return this.name;
    }

    /**
     * How a place answers.
     *
     * @param seconds how long a sound is still about after it has ended
     * @param dark    how much sooner its heights are gone than the rest: 1 not at all, 0.1 almost at once
     * @param send    how much of every sound is given to the place, 0 to 1
     * @param first   how strong the nearest walls answer
     * @param late    how strong all the rest of the place answers
     * @param wide    how many seconds the nearest wall is away, there and back
     * @param dull    what is left of the heights of a sound itself on its way to the ear: 1 all, 0 none
     * @param sway    how much what comes back is out of tune, 0 to 1
     */
    public record Echo(float seconds, float dark, float send, float first, float late, float wide, float dull, float sway) {
    }
}
