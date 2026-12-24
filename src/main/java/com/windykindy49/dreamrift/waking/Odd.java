package com.windykindy49.dreamrift.waking;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/** One thing that is wrong with one false morning: which kind of wrong it is, where it is to be seen, and whether the dreamer has seen it. */
final class Odd {
    final Oddity what;
    /** Where it is, in the coordinates of the home; in the dream it lies as far aside as the dream does. */
    final List<Box> where = new ArrayList<>();
    /** Whom it is about, if it is about somebody: who they are in the waking world, and, once they have come, who they are in the dream. */
    final List<UUID> home = new ArrayList<>(), whom = new ArrayList<>();
    /** It hangs in the air: one sees it by looking through where it is, and not at a block. */
    boolean airy;
    /** What the game of the dreamer has to know to show it. */
    final NbtCompound told = new NbtCompound();
    boolean seen;
    /** For how long it has been looked at. */
    float gaze;

    Odd(Oddity what) {
        this.what = what;
    }

    Odd at(BlockPos p) {
        this.where.add(new Box(p));
        return this;
    }

    Odd at(BlockPos a, BlockPos b) {
        this.where.add(new Box(a).union(new Box(b)));
        return this;
    }

    Odd at(Box box) {
        this.where.add(box);
        return this;
    }
}
