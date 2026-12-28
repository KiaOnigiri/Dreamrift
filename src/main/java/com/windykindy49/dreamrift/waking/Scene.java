package com.windykindy49.dreamrift.waking;

import net.minecraft.server.network.ServerPlayerEntity;

/** What makes one false morning unlike another: what it does to the home before anybody sees it, what goes on in it, and how one sees through it. */
abstract class Scene {
    /** The home has been looked over and lies still: now is the time to change it. */
    void bake(Morning m) {
    }

    /** Whether it has anything to show in this home, once it is laid out. One that has not would come again every night, and nobody would ever see through it. */
    boolean shows() {
        return true;
    }

    /** Where the dreamer is when they come to, in the coordinates of the home; null: by the bed, as on any morning. */
    net.minecraft.util.math.Vec3d wakes(Morning m) {
        return null;
    }

    /** Whether this one of those who live by the house, or of the things that hang and stand there, is there from the beginning. */
    boolean brings(Morning m, java.util.UUID id, net.minecraft.nbt.NbtCompound one) {
        return true;
    }

    /** Which way one looks when one comes to; {@code yaw} is as one lies down at home. */
    float looks(Morning m, float yaw) {
        return yaw;
    }

    /** One of those who live by the house comes into the dream: it is about to be there. */
    void comes(Morning m, net.minecraft.entity.Entity one) {
    }

    /** Whether the dreamer has copies of their things on them. */
    boolean pockets() {
        return true;
    }

    /** The rooster is about to crow. */
    void crows(Morning m, ServerPlayerEntity p) {
        m.crow(p);
    }

    /** The dreamer stands by the bed. Also called when everything begins anew within the same morning. */
    void begin(Morning m, ServerPlayerEntity p) {
    }

    /** Every tick of it. */
    void tick(Morning m, ServerPlayerEntity p) {
    }

    /** What the game of the dreamer must know of it besides what is wrong. */
    net.minecraft.nbt.NbtCompound told(Morning m) {
        return new net.minecraft.nbt.NbtCompound();
    }

    /** Whether the dreamer may not open this door now. */
    boolean holds(Morning m, net.minecraft.util.math.BlockPos at) {
        return false;
    }

    /** The dreamer has laid a hand on somebody with their own face. */
    void touched(Morning m, ServerPlayerEntity p, WakingDoubleEntity whom) {
    }

    /** The dreamer has seen something that is wrong. */
    void noticed(Morning m, Odd odd, ServerPlayerEntity p) {
    }

    /** It is over, one way or another. */
    void end(Morning m) {
    }
}
