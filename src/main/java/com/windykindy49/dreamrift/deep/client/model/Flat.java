package com.windykindy49.dreamrift.deep.client.model;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.util.math.Direction;

/**
 * Which face of a sheet without thickness is drawn: fins, webs, blades of grass. A box of the game has all its six faces, and in a sheet two of them lie in one place, each lit in its own way; they flicker
 * through one another. As the skins of the deep are seen from both sides, one of the two is enough.
 */
final class Flat {
    /** Of one that has no breadth, no height, no depth. */
    static final Set<Direction> X = EnumSet.of(Direction.WEST), Y = EnumSet.of(Direction.DOWN), Z = EnumSet.of(Direction.NORTH);

    private Flat() {
    }
}
