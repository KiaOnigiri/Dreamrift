package com.windykindy49.dreamrift.mixin.wing;

import com.windykindy49.dreamrift.hotel.wing.ChainEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A door with a chain on it does not open to anybody on the other side of the chain, nor to redstone. */
@Mixin(DoorBlock.class)
public abstract class DoorHoldsMixin {
    @Inject(method = "setOpen", at = @At("HEAD"), cancellable = true)
    private void dreamrift$held(Entity entity, World world, BlockState state, BlockPos pos, boolean open, CallbackInfo ci) {
        // (who opens it without being anybody has a key: the room behind it)
        if (open && entity != null && state.getBlock() instanceof DoorBlock && !state.get(DoorBlock.OPEN)) {
            BlockPos low = state.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
            if (ChainEntity.holds(world, low, entity)) {
                ChainEntity.pull(world, low);
                ci.cancel();
            }
        }
    }

    @Inject(method = "neighborUpdate", at = @At("HEAD"), cancellable = true)
    private void dreamrift$unpowered(BlockState state, World world, BlockPos pos, Block source, BlockPos from, boolean notify, CallbackInfo ci) {
        if (world.isClient() || state.get(DoorBlock.OPEN) || state.get(DoorBlock.POWERED) || source.getDefaultState().isOf((Block)(Object)this)) {
            return;
        }
        boolean lower = state.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
        if (!world.isReceivingRedstonePower(pos) && !world.isReceivingRedstonePower(lower ? pos.up() : pos.down())) {
            return;
        }
        BlockPos low = lower ? pos : pos.down();
        if (ChainEntity.holds(world, low, null)) {
            // the current is felt, and that is all
            world.setBlockState(pos, state.with(DoorBlock.POWERED, true), Block.NOTIFY_LISTENERS);
            ChainEntity.pull(world, low);
            ci.cancel();
        }
    }
}
