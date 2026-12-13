package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlanePlaces;
import com.windykindy49.dreamrift.registry.ModBlockEntities;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** The blocks of the places of the plane: the lighthouse, the reading room, the mirror lake, the shoal of the lost. */
public final class PlaceBlocks {
    public static final BooleanProperty LIT = Properties.LIT;

    private PlaceBlocks() {
    }

    /** The hearth at the foot of a lighthouse. Fed with dreams, it lights the lamp at the top. */
    public static class Hearth extends Block {
        public Hearth(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(LIT, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LIT);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
                PlanePlaces.light(sp, pos);
            }
            return ActionResult.success(world.isClient());
        }

        /** After a while the light goes out. */
        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            PlanePlaces.goOut(world, pos);
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(LIT)) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0.0, 0.03, 0.0);
            }
        }
    }

    /** The lamp at the top of a lighthouse. Lit, it stands as a pillar of light seen from far off. */
    public static class Lamp extends BlockWithEntity {
        public Lamp(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(LIT, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LIT);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.MODEL;
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new LampEntity(pos, state);
        }
    }

    public static class LampEntity extends BlockEntity {
        public LampEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.LIGHTHOUSE_LAMP, pos, state);
        }
    }

    /** A shelf of a reading room whose books whisper. Read once by each dreamer, it teaches a page of the Sonnik. */
    public static class Shelf extends Block {
        public Shelf(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
                PlanePlaces.read(sp, pos);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(3) == 0) {
                world.addParticle(net.minecraft.particle.ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.6, pos.getZ() + 0.5, random.nextDouble() - 0.5, -0.6, random.nextDouble() - 0.5);
            }
            if (random.nextInt(60) == 0) {
                world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ModSounds.SHELF_WHISPER, SoundCategory.BLOCKS, 0.5F, 0.9F + random.nextFloat() * 0.2F, false);
            }
        }
    }

    /** The water of a mirror lake. It bears whoever steps on it, and there is no bottom to it: the waking world lies below, seen as from a height by whoever looks into it. */
    public static class MirrorWater extends TransparentBlock {
        public MirrorWater(Settings settings) {
            super(settings);
        }

        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(8) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + random.nextDouble(), pos.getY() + 0.95, pos.getZ() + random.nextDouble(), 0.0, 0.01, 0.0);
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && Plane.is(world)) {
                PlanePlaces.lookDown(sp, pos);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** A heap of things lost by others, washed up on a shoal. Rummaged through, it gives up what was in it; in time something else washes into it. */
    public static class LostHeap extends Block {
        public static final IntProperty KIND = IntProperty.of("kind", 0, 3);
        public static final BooleanProperty FULL = BooleanProperty.of("full");
        private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 9.0, 14.0);

        public LostHeap(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(KIND, 0).with(FULL, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(KIND, FULL);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
                PlanePlaces.rummage(sp, pos, state);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public boolean hasRandomTicks(BlockState state) {
            return !state.get(FULL);
        }

        @Override
        public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (random.nextInt(12) == 0) {
                world.setBlockState(pos, state.with(FULL, true), 3);
            }
        }

    }
}
