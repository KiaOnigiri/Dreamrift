package com.windykindy49.dreamrift.block;

import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;

/**
 * A bed of sleep wood. It is a bed in every way; whoever falls asleep in it under a headboard sleeps a deep sleep, which no noise and no
 * alarm breaks, only a blow, and which gathers more dreams.
 */
public class SleepBedBlock extends BedBlock {
    public SleepBedBlock(Settings settings) {
        super(DyeColor.PURPLE, settings);
    }

    // drawn as an ordinary model: it is not one of the sixteen dyed beds
    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }
}
