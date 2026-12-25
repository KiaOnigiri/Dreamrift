package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.registry.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.WaterFluid;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** What a ball of water that hangs in a dream is filled with: water to whoever swims in it, but it never runs, has no stream, and is not drawn block by block: the ball is drawn whole. */
public final class WonderFluid extends WaterFluid {
    public static final WonderFluid WATER = new WonderFluid();

    private WonderFluid() {
    }

    @Override
    public Fluid getFlowing() {
        return this;
    }

    @Override
    public Fluid getStill() {
        return this;
    }

    @Override
    public boolean matchesType(Fluid fluid) {
        return fluid == this;
    }

    @Override
    public Item getBucketItem() {
        return Items.AIR;
    }

    @Override
    public int getLevel(FluidState state) {
        return 8;
    }

    @Override
    public boolean isStill(FluidState state) {
        return true;
    }

    @Override
    protected boolean isInfinite(World world) {
        return false;
    }

    @Override
    public void onScheduledTick(World world, BlockPos pos, FluidState state) {
    }

    @Override
    public Vec3d getVelocity(BlockView world, BlockPos pos, FluidState state) {
        return Vec3d.ZERO;
    }

    @Override
    public boolean canBeReplacedWith(FluidState state, BlockView world, BlockPos pos, Fluid fluid, Direction direction) {
        return false;
    }

    @Override
    public BlockState toBlockState(FluidState state) {
        return ModBlocks.WONDER_WATER.getDefaultState();
    }
}
