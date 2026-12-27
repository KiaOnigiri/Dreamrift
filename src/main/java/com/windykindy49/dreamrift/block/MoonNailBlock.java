package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.core.BorrowedNight;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/**
 * A nail as long as an arm. Set on the ground it stands askew; three blows drive it home, and if the moon is over it then, the moon hangs by it.
 * What comes of that is {@link BorrowedNight}'s business.
 */
public class MoonNailBlock extends Block {
    /** What a nail is made after, and with that how long it can hold the moon and how hard it is to draw. The last of them does not sleep, and needs nobody to watch by it. */
    public enum Grade {
        BAD, MIDNIGHT, EATER, SLEEPLESS;

        /** The longest it holds, in ticks. */
        public int holds() {
            return switch (this) {
                case BAD -> BorrowedNight.BAD_HOLDS;
                case MIDNIGHT -> BorrowedNight.MIDNIGHT_HOLDS;
                case EATER -> BorrowedNight.EATER_HOLDS;
                case SLEEPLESS -> BorrowedNight.SLEEPLESS_HOLDS;
            };
        }

        /** One pair of hands draws it by a notch in so many ticks. */
        public int notch() {
            return switch (this) {
                case BAD -> BorrowedNight.BAD_NOTCH;
                case MIDNIGHT -> BorrowedNight.MIDNIGHT_NOTCH;
                case EATER -> BorrowedNight.EATER_NOTCH;
                case SLEEPLESS -> BorrowedNight.SLEEPLESS_NOTCH;
            };
        }
    }

    /** How deep it is: 0 it is only set on the ground, 3 it is all the way in. */
    public static final IntProperty DRIVEN = IntProperty.of("driven", 0, BorrowedNight.NOTCHES);
    /** Whether the moon hangs by it. */
    public static final BooleanProperty HOLDS = BooleanProperty.of("holds");
    private static final double[] HEAD = {13.0, 9.5, 6.0, 2.5};
    private static final VoxelShape[] SHAPES = new VoxelShape[HEAD.length];

    static {
        // set on the ground and not struck yet, it leans
        SHAPES[0] = createCuboidShape(2.5, 0.0, 4.5, 12.0, 15.0, 11.5);
        for (int i = 1; i < HEAD.length; i++) {
            SHAPES[i] = VoxelShapes.union(createCuboidShape(5.5, 0.0, 5.5, 10.5, HEAD[i], 10.5), createCuboidShape(4.0, HEAD[i], 4.0, 12.0, HEAD[i] + 2.5, 12.0));
        }
    }

    public final Grade grade;

    public MoonNailBlock(Grade grade, Settings settings) {
        super(settings);
        this.grade = grade;
        this.setDefaultState(this.stateManager.getDefaultState().with(DRIVEN, 0).with(HOLDS, false));
    }

    /** How high over the ground its head is, in blocks: that is where the thread is tied. */
    public static double head(BlockState state) {
        return (HEAD[state.get(DRIVEN)] - 1.0) / 16.0;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(DRIVEN, HOLDS);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPES[state.get(DRIVEN)];
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return sideCoversSmallSquare(world, pos.down(), Direction.UP);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
        return direction == Direction.DOWN && !this.canPlaceAt(state, world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, neighbour, world, pos, from);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (player instanceof ServerPlayerEntity p) {
            BorrowedNight.strike((ServerWorld)world, pos, state, p);
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public void onBlockBreakStart(BlockState state, World world, BlockPos pos, PlayerEntity player) {
        if (player instanceof ServerPlayerEntity p && !player.getAbilities().creativeMode) {
            BorrowedNight.strike((ServerWorld)world, pos, state, p);
        }
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
        if (!now.isOf(this) && world instanceof ServerWorld w && state.get(HOLDS)) {
            BorrowedNight.broken(w, pos);
        }
        super.onStateReplaced(state, world, pos, now, moved);
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (state.get(HOLDS) && random.nextInt(2) == 0) {
            world.addParticle(ModParticles.EDGE_SHARD, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5, pos.getY() + head(state) + random.nextDouble() * 1.2, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
                0.0, 0.03 + random.nextDouble() * 0.02, 0.0);
        }
    }
}
