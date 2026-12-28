package com.windykindy49.dreamrift.guard;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;

/**
 * Whoever stands guard, a block or a creature. Where somebody keeps a watch by the house it guards it is there as well, in its place, as everything is that stands there, and with all it has: its thread, its book, its spring as far as
 * it is wound. It is only dreamt of, and none the less at its work.
 */
public interface Dreamt {
    /**
     * One that is a creature: this is it as it is dreamt of, so far from where it stands awake. From here on it is nobody's debt: it is on no roll, there is no light in it that anybody would have back, and nothing it has is
     * anything.
     */
    default void dreamt(Vec3d off) {
    }

    /** One that is a block: this is what it has written down about itself, and is to know there. What holds only where it stands awake is taken out. */
    default void dreamt(NbtCompound kept) {
    }
}
