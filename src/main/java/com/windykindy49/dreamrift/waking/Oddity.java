package com.windykindy49.dreamrift.waking;

import java.util.Random;

/**
 * One way in which a dream of one's own home can be wrong. Each asks first whether this home has what it takes: water rises in a well only where
 * there is a well. Then it is done to the copy of the home, or told to the game of the dreamer to be shown there; never said.
 */
abstract class Oddity {
    /** How one lets the dream know that one has seen it. */
    enum How {
        /** One stands still and looks at it. */
        LOOK,
        /** One looks at that place in the sky. */
        SKY,
        /** One's own game knows: it is in the sound of one's steps, in one's hands, in what is written. */
        OWN
    }

    final String id;
    final How how;
    /** From how far off one can see it. */
    final double reach;
    /** How many mornings one has to have seen through before it comes. */
    int from;

    Oddity(String id, How how, double reach) {
        this.id = id;
        this.how = how;
        this.reach = reach;
    }

    Oddity from(int stage) {
        this.from = stage;
        return this;
    }

    /** Does it to this home; null if this home is not one it can be done to. */
    abstract Odd make(Morning m, Home h, Random r);

    /** The dreamer has come to. */
    void begin(Morning m, Odd odd, net.minecraft.server.network.ServerPlayerEntity p) {
    }

    /** Every tick, for those that go on by the server's hand. */
    void tick(Morning m, Odd odd, net.minecraft.server.network.ServerPlayerEntity p) {
    }

    @Override
    public String toString() {
        return this.id;
    }
}
