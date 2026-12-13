package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.core.Garden;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A garden bed of one's own dream. Set down by the bed of the dream, it is there again in every dream after, with what grows on it:
 * sleep grass and sleep trees grow on it while their owner sleeps.
 */
public class GardenBed extends Block {
    public GardenBed(Settings settings) {
        super(settings);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.onPlaced(world, pos, state, placer, stack);
        if (world instanceof ServerWorld sw && placer instanceof ServerPlayerEntity player) {
            Garden.placed(player, sw, pos);
        }
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        super.onBreak(world, pos, state, player);
        if (world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) {
            Garden.taken(sp, sw, pos);
        }
    }
}
