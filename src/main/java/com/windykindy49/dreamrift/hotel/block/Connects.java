package com.windykindy49.dreamrift.hotel.block;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

/** A block whose shape depends on those beside it. The builders of the hotel tell no block of its neighbours; when a room stands, they ask each of these once. */
public interface Connects {
    BlockState connected(BlockState state, BlockView world, BlockPos pos);
}
