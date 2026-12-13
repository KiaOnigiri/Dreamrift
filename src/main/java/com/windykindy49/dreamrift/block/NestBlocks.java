package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.plane.Nest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** The things of the Eater's nest that are blocks. */
public final class NestBlocks {
    private NestBlocks() {
    }

    /** The bowl on the threshold of a nest: what the Eater is owed is put into it. */
    public static class Bowl extends Block {
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 3.0, 13.0), Block.createCuboidShape(1.0, 3.0, 1.0, 15.0, 5.0, 15.0),
            Block.createCuboidShape(1.0, 5.0, 1.0, 15.0, 9.0, 3.0), Block.createCuboidShape(1.0, 5.0, 13.0, 15.0, 9.0, 15.0), Block.createCuboidShape(1.0, 5.0, 3.0, 3.0, 9.0, 13.0),
            Block.createCuboidShape(13.0, 5.0, 3.0, 15.0, 9.0, 13.0));

        public Bowl(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand != Hand.MAIN_HAND) {
                return ActionResult.PASS;
            }
            if (player instanceof ServerPlayerEntity sp) {
                Nest.offer(sp, hand, pos);
            }
            return ActionResult.success(world.isClient());
        }
    }
}
