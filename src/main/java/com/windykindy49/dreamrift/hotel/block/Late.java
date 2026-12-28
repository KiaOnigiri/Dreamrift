package com.windykindy49.dreamrift.hotel.block;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Tremble;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

/** What the floors above the sixtieth number are made of: suitcases as large as houses, coats one walks through, bell-pulls, clocks as tall as a man, the hall's own marble. */
public final class Late {
    private Late() {
    }

    // ------------------------------------------------------------------------------------------------ the left luggage

    /** Leather over a frame. However many of these stand together, they are one suitcase: it is bound with straps along its edges and has brass at its corners. */
    public static class Leather extends Block implements Connects {
        public static final BooleanProperty NORTH = Properties.NORTH, EAST = Properties.EAST, SOUTH = Properties.SOUTH, WEST = Properties.WEST, UP = Properties.UP, DOWN = Properties.DOWN;

        public Leather(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(NORTH, false).with(EAST, false).with(SOUTH, false).with(WEST, false).with(UP, false).with(DOWN, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
        }

        private static BooleanProperty side(Direction d) {
            return switch (d) {
                case NORTH -> NORTH;
                case EAST -> EAST;
                case SOUTH -> SOUTH;
                case WEST -> WEST;
                case UP -> UP;
                default -> DOWN;
            };
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            for (Direction d : Direction.values()) {
                state = state.with(side(d), world.getBlockState(pos.offset(d)).isOf(this));
            }
            return state;
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.connected(this.getDefaultState(), ctx.getWorld(), ctx.getBlockPos());
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            return state.with(side(dir), other.isOf(this));
        }

        @Override
        public BlockState rotate(BlockState state, BlockRotation rotation) {
            BlockState out = state;
            for (Direction d : Direction.Type.HORIZONTAL) {
                out = out.with(side(rotation.rotate(d)), state.get(side(d)));
            }
            return out;
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            BlockState out = state;
            for (Direction d : Direction.Type.HORIZONTAL) {
                out = out.with(side(mirror.apply(d)), state.get(side(d)));
            }
            return out;
        }
    }

    /** Suitcases put one upon another. Whoever looks into it looks into the uppermost. */
    public static class Stack extends Furniture.Holder {
        /** Which they are, from below: large, medium and small; large and medium; medium and small; a large one and two medium ones; large and small; two large ones. */
        public static final IntProperty LOOK = IntProperty.of("look", 0, 5);
        private static final int[] HIGH = {23, 18, 12, 25, 16, 22};
        private final java.util.List<java.util.Map<Direction, VoxelShape>> looks = new java.util.ArrayList<>();

        public Stack(Settings settings) {
            super(settings, 3, true, 0.0, 0.0, 2.0, 16.0, 16.0, 14.0);
            for (int h : HIGH) {
                this.looks.add(h == 12 ? Shapes.of(1.0, 0.0, 3.0, 15.0, h, 13.0) : Shapes.of(0.0, 0.0, 2.0, 16.0, h, 14.0));
            }
            this.setDefaultState(this.getDefaultState().with(LOOK, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, OPEN, LOOK);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.looks.get(state.get(LOOK)).get(state.get(FACING));
        }

        /** Never two alike side by side. */
        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            BlockPos p = ctx.getBlockPos();
            return super.getPlacementState(ctx).with(LOOK, Math.floorMod(p.getX() * 2 + p.getZ() * 3 + p.getY(), HIGH.length));
        }
    }

    /** A rail with coats on it, two blocks high, so close that nobody sees what is behind them. One walks through. */
    public static class Coats extends Furniture.Tall {
        public Coats(Settings settings) {
            super(settings, new double[]{0.0, 0.0, 1.0, 16.0, 16.0, 15.0}, new double[]{0.0, 0.0, 1.0, 16.0, 16.0, 15.0});
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
            return true;
        }

        @Override
        @SuppressWarnings("deprecation")
        public long getRenderingSeed(BlockState state, BlockPos pos) {
            return net.minecraft.util.math.MathHelper.hashCode(pos.getX(), base(state, pos).getY(), pos.getZ());
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (state.get(HALF) == DoubleBlockHalf.LOWER && entity.age % 11 == 0 && entity instanceof PlayerEntity && entity.getVelocity().horizontalLengthSquared() > 1.0E-4) {
                world.playSound(null, pos, HotelSounds.COATS, SoundCategory.BLOCKS, 0.45F, 0.95F + world.random.nextFloat() * 0.1F);
            }
        }
    }

    /** Brass on a wall of leather: a latch, or a buckle. */
    public static class Latch extends Furniture.Hung {
        public Latch(Settings settings, double... boxes) {
            super(settings, boxes);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient()) {
                world.playSound(null, pos, HotelSounds.SUITCASE_CLOSES, SoundCategory.BLOCKS, 0.5F, 0.7F);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** A door for somebody a great deal smaller, down in the skirting; or for somebody a little smaller. It has a number as every door has. */
    public static class SmallDoor extends Furniture.Hung implements BlockEntityProvider {
        public static final BooleanProperty HALF_SIZE = BooleanProperty.of("half_size");

        public SmallDoor(Settings settings) {
            super(settings, 3.0, 0.0, 14.0, 13.0, 16.0, 16.0);
            this.setDefaultState(this.getDefaultState().with(HALF_SIZE, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, HALF_SIZE);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Fittings.Numbered(pos, state);
        }
    }

    // ------------------------------------------------------------------------------------------------ yesterday

    /** A bell-pull: a cord by the wall with a tassel. Pulled, it goes down, and comes up again by itself. */
    public static class Cord extends Furniture.Hung {
        public static final BooleanProperty PULLED = BooleanProperty.of("pulled");
        private static final int COMES_UP = 9;

        public Cord(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(PULLED, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, PULLED);
        }

        public static void pull(World world, BlockPos pos) {
            BlockState st = world.getBlockState(pos);
            if (st.getBlock() instanceof Cord && !st.get(PULLED)) {
                world.setBlockState(pos, st.with(PULLED, true), Block.NOTIFY_ALL);
                world.scheduleBlockTick(pos, st.getBlock(), COMES_UP);
            }
        }

        /** In the waking world it is a button, and rings the bells of the house within sixteen blocks; and along a wire that goes up from it those at its ends, however far. */
        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && !state.get(PULLED)) {
                pull(world, pos);
                world.playSound(null, pos, HotelSounds.CORD, SoundCategory.BLOCKS, 0.9F, 1.0F);
                java.util.Set<BlockPos> bells = new java.util.LinkedHashSet<>();
                for (BlockPos w : Wire.along(world, pos.up(), state.get(FACING))) {
                    for (Direction d : Direction.values()) {
                        BlockPos p = w.offset(d);
                        if (Ground.lies(world, p) && world.getBlockState(p).isOf(HotelBlocks.BELL)) {
                            bells.add(p);
                        }
                    }
                    if (world.getBlockState(w).get(Wire.DOWN) == Wire.Reach.FURTHER && world instanceof ServerWorld sw) {
                        Fittings.DoorLamp.call(sw, w.down());
                    }
                }
                int near = bells.size() + 4;
                for (BlockPos p : BlockPos.iterateOutwards(pos, 16, 8, 16)) {
                    if (world.getBlockState(p).isOf(HotelBlocks.BELL) && bells.add(p.toImmutable()) && bells.size() >= near) {
                        break;
                    }
                }
                bells.forEach(p -> world.playSound(null, p, HotelSounds.BELL, SoundCategory.BLOCKS, 1.0F, 1.0F));
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (state.get(PULLED)) {
                world.setBlockState(pos, state.with(PULLED, false), Block.NOTIFY_ALL);
            }
        }

        @Override
        public boolean emitsRedstonePower(BlockState state) {
            return true;
        }

        @Override
        public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return state.get(PULLED) ? 15 : 0;
        }

        @Override
        public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return state.get(PULLED) && direction == state.get(FACING) ? 15 : 0;
        }
    }

    /** Boards nailed across a way, two blocks high. */
    public static class Boards extends Furniture.Tall {
        public Boards(Settings settings) {
            super(settings, new double[]{0.0, 0.0, 6.0, 16.0, 16.0, 10.0}, new double[]{0.0, 0.0, 6.0, 16.0, 16.0, 10.0});
        }
    }

    /** What has come down from the ceiling: a few pieces of it, or, where more has come down on them, so much that it bars the way. */
    public static class Rubble extends Furniture {
        public static final BooleanProperty HEAP = BooleanProperty.of("heap");

        public Rubble(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(HEAP, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, HEAP);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(HEAP) ? VoxelShapes.fullCube() : super.getOutlineShape(state, world, pos, context);
        }

        @Override
        public boolean canReplace(BlockState state, ItemPlacementContext ctx) {
            return !ctx.shouldCancelInteraction() && ctx.getStack().isOf(this.asItem()) && !state.get(HEAP) || super.canReplace(state, ctx);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            BlockState there = ctx.getWorld().getBlockState(ctx.getBlockPos());
            return there.isOf(this) ? there.with(HEAP, true) : super.getPlacementState(ctx);
        }
    }

    /** Cloth sewn down over wadding in lozenges. The chairs here are covered with it, and so is what lies on the beds. */
    public static class Quilted extends Furniture.Coloured {
        public Quilted(Settings settings) {
            super(settings, 0.0, 0.0, 0.0, 16.0, 16.0, 16.0);
        }
    }

    /** The wire of a bell-pull, along a wall: it goes on into the next one, round the corners of a room, and down to the cord it is pulled by and to the lamp it lights. */
    public static class Wire extends Furniture.Hung {
        /** How far it reaches to a side: not at all, to the edge of its block, or further: round a corner, and down to a lamp. */
        public enum Reach implements StringIdentifiable {
            NONE("none"), EDGE("edge"), FURTHER("further");

            private final String name;

            Reach(String name) {
                this.name = name;
            }

            @Override
            public String asString() {
                return this.name;
            }
        }

        public static final BooleanProperty UP = Properties.UP;
        /** The sides as they are to whoever looks at the wall. */
        public static final EnumProperty<Reach> DOWN = EnumProperty.of("down", Reach.class), LEFT = EnumProperty.of("left", Reach.class), RIGHT = EnumProperty.of("right", Reach.class);

        public Wire(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(UP, false).with(DOWN, Reach.NONE).with(LEFT, Reach.NONE).with(RIGHT, Reach.NONE));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, UP, DOWN, LEFT, RIGHT);
        }

        private static boolean wire(BlockView world, BlockPos pos, Direction facing) {
            BlockState st = world.getBlockState(pos);
            return st.getBlock() instanceof Wire && st.get(FACING) == facing;
        }

        private static Reach aside(BlockView world, BlockPos pos, Direction facing, Direction to) {
            // into the next one on this wall, or into the one in the corner, which hangs on the other wall
            if (wire(world, pos.offset(to), facing) || wire(world, pos.offset(to), to.getOpposite())) {
                return Reach.EDGE;
            }
            // in the corner: the way goes on along the other wall
            return wire(world, pos.offset(facing), to.getOpposite()) ? Reach.FURTHER : Reach.NONE;
        }

        private static BlockState joined(BlockState st, BlockView world, BlockPos pos) {
            Direction f = st.get(FACING);
            BlockState below = world.getBlockState(pos.down());
            boolean hangs = below.getBlock() instanceof Furniture && below.contains(FACING) && below.get(FACING) == f;
            return st.with(UP, wire(world, pos.up(), f)).with(LEFT, aside(world, pos, f, f.rotateYClockwise())).with(RIGHT, aside(world, pos, f, f.rotateYCounterclockwise()))
                .with(DOWN, hangs && (below.getBlock() instanceof Wire || below.getBlock() instanceof Cord) ? Reach.EDGE : hangs && below.getBlock() instanceof Fittings.DoorLamp ? Reach.FURTHER : Reach.NONE);
        }

        /** The longest wire a pull goes through. */
        private static final int LONGEST = 512;

        /** All of the wire that a pull at this end of it goes through. */
        static java.util.Set<BlockPos> along(World world, BlockPos end, Direction facing) {
            java.util.Set<BlockPos> all = new java.util.LinkedHashSet<>();
            java.util.Deque<BlockPos> open = new java.util.ArrayDeque<>();
            if (wire(world, end, facing)) {
                open.add(end);
                all.add(end);
            }
            while (!open.isEmpty() && all.size() < LONGEST) {
                BlockPos p = open.poll();
                BlockState st = world.getBlockState(p);
                Direction f = st.get(FACING);
                java.util.List<BlockPos> to = new java.util.ArrayList<>();
                if (st.get(UP)) {
                    to.add(p.up());
                }
                if (st.get(DOWN) == Reach.EDGE) {
                    to.add(p.down());
                }
                if (st.get(LEFT) != Reach.NONE) {
                    to.add(st.get(LEFT) == Reach.EDGE ? p.offset(f.rotateYClockwise()) : p.offset(f));
                }
                if (st.get(RIGHT) != Reach.NONE) {
                    to.add(st.get(RIGHT) == Reach.EDGE ? p.offset(f.rotateYCounterclockwise()) : p.offset(f));
                }
                for (BlockPos q : to) {
                    if (Ground.lies(world, q) && world.getBlockState(q).getBlock() instanceof Wire && all.add(q)) {
                        open.add(q);
                    }
                }
            }
            return all;
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            BlockState st = super.getPlacementState(ctx);
            return st == null ? null : joined(st, ctx.getWorld(), ctx.getBlockPos());
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            BlockState st = super.getStateForNeighborUpdate(state, dir, other, world, pos, from);
            return st.isOf(this) ? joined(st, world, pos) : st;
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            BlockState st = super.mirror(state, mirror);
            return mirror == BlockMirror.NONE ? st : st.with(LEFT, state.get(RIGHT)).with(RIGHT, state.get(LEFT));
        }
    }

    // ------------------------------------------------------------------------------------------------ everywhere

    /** A few words from the Porter on a card, folded once. */
    public static class Note extends Furniture {
        public static final int COUNT = 12;
        public static final IntProperty WORDS = IntProperty.of("words", 0, COUNT - 1);

        public Note(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(WORDS, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, WORDS);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (player instanceof ServerPlayerEntity p) {
                // (there are three of them for every such table, and which of them lies there tonight is up to the room)
                int words = state.get(WORDS);
                com.windykindy49.dreamrift.hotel.Lodger l = com.windykindy49.dreamrift.hotel.Stay.lodger(p);
                HotelNet.note(p, l == null || l.room == null ? words : words / 3 * 3 + Math.floorMod((int)(l.room.seed >> 9), 3));
                Tremble.soothe(p, 6.0F);
                world.playSound(null, pos, net.minecraft.sound.SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 0.6F, 1.1F);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** A clock as tall as a man: the dial above, and behind a glass door below it the pendulum, which goes. It shows the time of the world it stands in; in the hotel, whatever the house likes. */
    public static class GrandClock extends Furniture.Tall implements BlockEntityProvider {
        public GrandClock(Settings settings) {
            super(settings, new double[]{1.0, 0.0, 3.0, 15.0, 16.0, 16.0}, new double[]{1.0, 0.0, 3.0, 15.0, 15.0, 16.0});
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Fittings.Face(pos, state);
        }

        /** Asked, it strikes. */
        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient()) {
                world.playSound(null, base(state, pos), HotelSounds.CLOCK_STRIKES, SoundCategory.BLOCKS, 0.7F, 1.0F);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(HALF) == DoubleBlockHalf.UPPER && random.nextInt(9) == 0) {
                world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, HotelSounds.CLOCK_TICKS, SoundCategory.BLOCKS, 0.3F, 0.96F + random.nextFloat() * 0.08F, false);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the ballroom

    /** A baluster on a rail: a row of them runs along the edge of a gallery, and turns the corner with it. */
    public static class Balustrade extends net.minecraft.block.FenceBlock implements Connects {
        /** Whether it hangs head down, in the hall that is turned over. */
        public static final BooleanProperty OVER = BooleanProperty.of("over");

        public Balustrade(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(OVER, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            super.appendProperties(builder);
            builder.add(OVER);
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            for (Direction d : Direction.Type.HORIZONTAL) {
                BlockPos q = pos.offset(d);
                BlockState other = world.getBlockState(q);
                state = state.with(net.minecraft.block.ConnectingBlock.FACING_PROPERTIES.get(d), other.isOf(this) || other.isSideSolidFullSquare(world, q, d.getOpposite()));
            }
            return state;
        }

        @Override
        public boolean canConnect(BlockState state, boolean neighborIsFullSquare, Direction dir) {
            return state.isOf(this) || neighborIsFullSquare && !cannotConnect(state);
        }
    }

    /** One of the thirteen divisions of the dial in the floor. While its hour has not gone by it shines. */
    public static class Hour extends Block {
        public static final IntProperty HOUR = IntProperty.of("hour", 1, 13);
        public static final BooleanProperty LIT = Properties.LIT;

        public Hour(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(HOUR, 1).with(LIT, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(HOUR, LIT);
        }
    }

    /** Glass drops on wires, under a lamp or by themselves. */
    public static class Crystal extends Block {
        /** Whether it stands up from the floor, in the hall that is turned over. */
        public static final BooleanProperty OVER = BooleanProperty.of("over");
        private static final VoxelShape SHAPE = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

        public Crystal(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(OVER, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(OVER);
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

    /** The great clock under the ceiling of the ballroom: it is drawn, dial and hands and all, by whoever draws faces. */
    public static class GreatClock extends Block implements BlockEntityProvider {
        /** Whether it lies on the floor and looks up, in the hall that stands on its head. */
        public static final BooleanProperty OVER = BooleanProperty.of("over");
        private static final VoxelShape ABOVE = Block.createCuboidShape(0.0, 14.0, 0.0, 16.0, 16.0, 16.0), BELOW = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);

        public GreatClock(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(OVER, false));
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.block.ShapeContext ctx) {
            return state.get(OVER) ? BELOW : ABOVE;
        }

        /** One walks over it where it lies in the floor. */
        @Override
        public VoxelShape getCollisionShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.block.ShapeContext ctx) {
            return net.minecraft.util.shape.VoxelShapes.empty();
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(OVER);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Fittings.Face(pos, state);
        }
    }
}
