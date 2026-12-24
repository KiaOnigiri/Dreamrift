package com.windykindy49.dreamrift.waking;

import net.minecraft.server.network.ServerPlayerEntity;

/** What makes one false morning unlike another: what it does to the home before anybody sees it, what goes on in it, and how one sees through it. */
abstract class Scene {
    /** The home has been looked over and lies still: now is the time to change it. */
    void bake(Morning m) {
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

    /** The dreamer has seen something that is wrong. */
    void noticed(Morning m, Odd odd, ServerPlayerEntity p) {
    }

    /** It is over, one way or another. */
    void end(Morning m) {
    }
}
