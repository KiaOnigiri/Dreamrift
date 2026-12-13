package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** What a nightmare leaves lying about: its traces, by which its rule can be guessed, and the flames it puts out. They exist only in dreams. */
public final class NightmareBlocks {
    private NightmareBlocks() {
    }

    /** A mark on the floor of a dream: the footprints of those who ran, or the shadow a thing casts. */
    public static class Trace extends Block {
        public static final int FOOTPRINTS = 0, SHADOW = 1;
        public static final IntProperty KIND = IntProperty.of("kind", 0, 1);
        public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 0.5, 16.0);

        public Trace(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(KIND, 0).with(FACING, net.minecraft.util.math.Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(KIND, FACING);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }
    }

    /** A flame of a dream. In the nightmare of darkness it goes out when no one looks at it. */
    public static class Flame extends Block {
        public static final BooleanProperty LIT = Properties.LIT;
        private static final VoxelShape SHAPE = Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 12.0, 11.0);

        public Flame(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(LIT, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LIT);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(LIT)) {
                world.addParticle(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.75, pos.getZ() + 0.5, 0.0, 0.005, 0.0);
                if (random.nextInt(3) == 0) {
                    world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4, pos.getY() + 0.9, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4, 0.0, 0.02, 0.0);
                }
            } else if (random.nextInt(4) == 0) {
                world.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 0.0, 0.01, 0.0);
            }
        }
    }
}
