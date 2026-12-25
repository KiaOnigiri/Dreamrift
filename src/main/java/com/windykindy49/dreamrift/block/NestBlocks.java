package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.plane.Nest;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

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

    /** A box that stands on the lower side of a block, seen as it lies when what it belongs to points another way. */
    private static VoxelShape turned(Direction way, double low, double high, double side) {
        double a = 8.0 - side / 2.0, b = 8.0 + side / 2.0;
        return switch (way) {
            case UP -> Block.createCuboidShape(a, low, a, b, high, b);
            case DOWN -> Block.createCuboidShape(a, 16.0 - high, a, b, 16.0 - low, b);
            case NORTH -> Block.createCuboidShape(a, a, 16.0 - high, b, b, 16.0 - low);
            case SOUTH -> Block.createCuboidShape(a, a, low, b, b, high);
            case WEST -> Block.createCuboidShape(16.0 - high, a, a, 16.0 - low, b, b);
            case EAST -> Block.createCuboidShape(low, a, a, high, b, b);
        };
    }

    /** What points some way: it grows out of the side it is set on. */
    public abstract static class Pointed extends Block {
        public static final DirectionProperty FACING = Properties.FACING;

        Pointed(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(FACING, Direction.UP));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext context) {
            return this.getDefaultState().with(FACING, context.getSide());
        }

        @Override
        public BlockState rotate(BlockState state, BlockRotation rotation) {
            return state.with(FACING, rotation.rotate(state.get(FACING)));
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            return state.rotate(mirror.getRotation(state.get(FACING)));
        }

        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
            return false;
        }
    }

    /** How thick a tooth is at some length of it. */
    public enum Thick implements StringIdentifiable {
        ROOT("root"), BASE("base"), MIDDLE("middle"), TIP("tip");

        private final String name;

        Thick(String name) {
            this.name = name;
        }

        @Override
        public String asString() {
            return this.name;
        }

        /** What a piece is that carries this one. */
        Thick under() {
            return this == TIP ? MIDDLE : this == MIDDLE ? BASE : ROOT;
        }
    }

    /** A tooth, or a length of one. Set one upon another and they are one tooth, thicker towards its root. */
    public static class Fang extends Pointed {
        public static final EnumProperty<Thick> THICK = EnumProperty.of("thick", Thick.class);
        private static final Map<Direction, VoxelShape[]> SHAPES = new EnumMap<>(Direction.class);

        static {
            for (Direction way : Direction.values()) {
                SHAPES.put(way, new VoxelShape[]{VoxelShapes.fullCube(), VoxelShapes.union(turned(way, 0.0, 8.0, 14.0), turned(way, 8.0, 16.0, 12.0)), turned(way, 0.0, 16.0, 10.0),
                    VoxelShapes.union(turned(way, 0.0, 6.0, 7.0), turned(way, 6.0, 14.0, 4.0))});
            }
        }

        public Fang(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(THICK, Thick.TIP));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            super.appendProperties(builder);
            builder.add(THICK);
        }

        private static Thick thick(BlockState state, BlockState ahead) {
            return ahead.isOf(state.getBlock()) && ahead.get(FACING) == state.get(FACING) ? ahead.get(THICK).under() : Thick.TIP;
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext context) {
            BlockState state = super.getPlacementState(context);
            return state.with(THICK, thick(state, context.getWorld().getBlockState(context.getBlockPos().offset(state.get(FACING)))));
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction from, BlockState other, WorldAccess world, BlockPos pos, BlockPos at) {
            return from == state.get(FACING) ? state.with(THICK, thick(state, other)) : state;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.get(state.get(FACING))[state.get(THICK).ordinal()];
        }

        @Override
        public void onLandedUpon(World world, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
            if (state.get(FACING) == Direction.UP && state.get(THICK) == Thick.TIP) {
                entity.handleFallDamage(fallDistance + 2.0F, 2.0F, world.getDamageSources().stalagmite());
            } else {
                super.onLandedUpon(world, state, pos, entity, fallDistance);
            }
        }
    }

    /** Ends of the withies a nest is woven of, that stick out of it. One goes through them. */
    public static class Twigs extends Pointed {
        private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

        static {
            for (Direction way : Direction.values()) {
                SHAPES.put(way, turned(way, 0.0, 13.0, 12.0));
            }
        }

        public Twigs(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.get(state.get(FACING));
        }

        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
            return true;
        }
    }

    /** Fleece that was dreams once: a fall ends softly in it. */
    public static class Matted extends Block {
        public Matted(Settings settings) {
            super(settings);
        }

        @Override
        public void onLandedUpon(World world, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
            entity.handleFallDamage(fallDistance, 0.2F, world.getDamageSources().fall());
        }
    }
}
