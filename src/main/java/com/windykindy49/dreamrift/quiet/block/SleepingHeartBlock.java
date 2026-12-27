package com.windykindy49.dreamrift.quiet.block;

import com.windykindy49.dreamrift.quiet.QuietMore;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/**
 * A heart out of the sculk, that sleeps. As long as it does it is quiet about it: no step is heard there, and no blow, by whatever listens as the sculk listens, and to everybody else it all comes from far away. A touch
 * wakes it, and another sends it to sleep again; so does a wire. On an island it only makes softer what is heard: it is asleep there itself, and dreams.
 */
public class SleepingHeartBlock extends BlockWithEntity {
    public static final BooleanProperty AWAKE = BooleanProperty.of("awake"), POWERED = Properties.POWERED;
    /** How far about it nothing is heard, in blocks; how much of a noise is left to those who have ears; and how much of it to whoever sleeps on an island. */
    public static double DEAFENS = 12.0, SOFTENS = 0.35, DREAMT = 0.6;
    private static final VoxelShape SHAPE = VoxelShapes.union(createCuboidShape(1.0, 0.0, 1.0, 15.0, 3.0, 15.0), createCuboidShape(3.0, 3.0, 3.0, 13.0, 13.0, 13.0));
    /** Where there are any, for each world that is there. */
    private static final Map<World, Set<BlockPos>> ALL = Collections.synchronizedMap(new WeakHashMap<>());

    public SleepingHeartBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(AWAKE, false).with(POWERED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(AWAKE, POWERED);
    }

    /** Whether it is quiet there, for one of them. */
    public static boolean near(World world, Vec3d at) {
        Set<BlockPos> all = ALL.get(world);
        if (all == null || all.isEmpty()) {
            return false;
        }
        for (BlockPos p : all) {
            if (at.squaredDistanceTo(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) <= DEAFENS * DEAFENS) {
                BlockState s = world.getBlockState(p);
                if (s.isOf(QuietMore.HEART) && !s.get(AWAKE)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        boolean on = context.getWorld().isReceivingRedstonePower(context.getBlockPos());
        return this.getDefaultState().with(POWERED, on).with(AWAKE, on);
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return sideCoversSmallSquare(world, pos.down(), Direction.UP);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbor, WorldAccess world, BlockPos pos, BlockPos from) {
        return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, neighbor, world, pos, from);
    }

    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block source, BlockPos from, boolean notify) {
        boolean on = world.isReceivingRedstonePower(pos);
        if (!world.isClient() && on != state.get(POWERED)) {
            turns(world, pos, state.with(POWERED, on), on);
        }
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!player.getAbilities().allowModifyWorld) {
            return ActionResult.PASS;
        }
        if (!world.isClient()) {
            turns(world, pos, state, !state.get(AWAKE));
        }
        return ActionResult.success(world.isClient());
    }

    private static void turns(World world, BlockPos pos, BlockState state, boolean awake) {
        if (state.get(AWAKE) != awake) {
            world.playSound(null, pos, awake ? QuietMore.HEART_WAKES : QuietMore.HEART_SLEEPS, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
        world.setBlockState(pos, state.with(AWAKE, awake), Block.NOTIFY_ALL);
    }

    /** What is heard about it goes into it: now and then one sees it do so. */
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (!state.get(AWAKE) && random.nextInt(4) == 0) {
            world.addParticle(ParticleTypes.SCULK_CHARGE_POP, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.75 + random.nextDouble() * 0.2, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.02, 0.0);
        }
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Beats(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient() ? checkType(type, QuietMore.HEART_IS, (w, p, s, b) -> b.tick(w, p, s)) : null;
    }

    /** It beats: once in three seconds as long as it sleeps, and quickly when it does not. */
    public static final class Beats extends BlockEntity {
        /** How far it is into a beat, from 1 down to 0, for whoever draws it. */
        public float beat, before;
        private int next = 20;

        public Beats(BlockPos pos, BlockState state) {
            super(QuietMore.HEART_IS, pos, state);
        }

        @Override
        public void setWorld(World world) {
            super.setWorld(world);
            ALL.computeIfAbsent(world, w -> ConcurrentHashMap.newKeySet()).add(this.pos.toImmutable());
        }

        @Override
        public void markRemoved() {
            super.markRemoved();
            this.keeps(false);
        }

        @Override
        public void cancelRemoval() {
            super.cancelRemoval();
            this.keeps(true);
        }

        private void keeps(boolean there) {
            Set<BlockPos> all = this.world == null ? null : ALL.computeIfAbsent(this.world, w -> ConcurrentHashMap.newKeySet());
            if (all != null && there) {
                all.add(this.pos.toImmutable());
            } else if (all != null) {
                all.remove(this.pos);
            }
        }

        private void tick(World world, BlockPos pos, BlockState state) {
            this.before = this.beat;
            this.beat = Math.max(0.0F, this.beat - 0.085F);
            if (--this.next <= 0) {
                boolean awake = state.get(AWAKE);
                this.next = awake ? 15 : 58;
                this.beat = 1.0F;
                world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, QuietMore.HEART_BEATS, SoundCategory.BLOCKS, awake ? 0.6F : 0.4F, awake ? 1.15F : 0.9F, false);
            }
        }
    }
}
