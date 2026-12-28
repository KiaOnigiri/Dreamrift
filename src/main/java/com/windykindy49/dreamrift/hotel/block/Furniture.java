package com.windykindy49.dreamrift.hotel.block;

import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.block.enums.StairShape;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.collection.DefaultedList;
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

/** The furniture of the hotel. Everything here faces the way its front looks, whatever stands behind it. */
public class Furniture extends Block {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    /** The cloth of a thing. */
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.of("color", DyeColor.class);
    public static final EnumProperty<StairShape> SHAPE = Properties.STAIR_SHAPE;
    public static final EnumProperty<DoubleBlockHalf> HALF = Properties.DOUBLE_BLOCK_HALF;
    public static final EnumProperty<Part> PART = EnumProperty.of("part", Part.class);
    public static final BooleanProperty OPEN = Properties.OPEN;

    /** Which piece of a longer thing a block is, seen from its front. */
    public enum Part implements StringIdentifiable {
        SINGLE("single"), LEFT("left"), MIDDLE("middle"), RIGHT("right");

        private final String name;

        Part(String name) {
            this.name = name;
        }

        @Override
        public String asString() {
            return this.name;
        }

        static Part of(boolean left, boolean right) {
            return left && right ? MIDDLE : left ? RIGHT : right ? LEFT : SINGLE;
        }

        Part turned() {
            return this == LEFT ? RIGHT : this == RIGHT ? LEFT : this;
        }
    }

    protected final Map<Direction, VoxelShape> shapes;

    public Furniture(Settings settings, double... boxes) {
        super(settings);
        this.shapes = Shapes.of(boxes);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return this.shapes.get(state.get(FACING));
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.with(FACING, mirror.apply(state.get(FACING)));
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    /** The side its back is on. */
    protected static Direction back(BlockState state) {
        return state.get(FACING).getOpposite();
    }

    // ------------------------------------------------------------------------------------------------ hung on a wall

    /** Something that hangs on a wall and falls with it. */
    public static class Hung extends Furniture {
        public Hung(Settings settings, double... boxes) {
            super(settings, boxes);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            for (Direction d : ctx.getPlacementDirections()) {
                if (d.getAxis().isHorizontal()) {
                    BlockState st = this.getDefaultState().with(FACING, d.getOpposite());
                    if (st.canPlaceAt(ctx.getWorld(), ctx.getBlockPos())) {
                        return st;
                    }
                }
            }
            return null;
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            BlockPos wall = pos.offset(back(state));
            return world.getBlockState(wall).isSideSolidFullSquare(world, wall, state.get(FACING)) || Block.sideCoversSmallSquare(world, wall, state.get(FACING));
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            return dir == back(state) && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, dir, other, world, pos, from);
        }
    }

    /** Iron with hot water in it: now and then it says so. */
    public static class Radiator extends Hung {
        public Radiator(Settings settings, double... boxes) {
            super(settings, boxes);
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, net.minecraft.util.math.random.Random random) {
            if (random.nextInt(70) == 0) {
                world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, HotelSounds.RADIATOR, SoundCategory.BLOCKS, 0.4F, 0.94F + random.nextFloat() * 0.12F, false);
            }
        }
    }

    /** A picture in a brass frame. A brush of the hand changes which one it is. */
    public static class Picture extends Hung {
        public static final int COUNT = 12;
        public static final IntProperty PICTURE = IntProperty.of("picture", 0, COUNT - 1);

        public Picture(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(PICTURE, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, PICTURE);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!player.getAbilities().allowModifyWorld || com.windykindy49.dreamrift.hotel.Hotel.is(world) && !player.isCreative()) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                world.setBlockState(pos, state.cycle(PICTURE), Block.NOTIFY_ALL);
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_FRAME_ROTATE_ITEM, SoundCategory.BLOCKS, 0.8F, 1.0F);
            }
            return ActionResult.success(world.isClient());
        }
    }

    // ------------------------------------------------------------------------------------------------ upholstered

    /** Something with cloth on it, which takes any dye. */
    public static class Coloured extends Furniture {
        public Coloured(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(COLOR, DyeColor.RED));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, COLOR);
        }

        /** The other blocks that are one thing with this one and are dyed along with it. */
        protected List<BlockPos> whole(BlockState state, World world, BlockPos pos) {
            return List.of(pos);
        }

        protected ActionResult dye(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand) {
            ItemStack held = player.getStackInHand(hand);
            if (held.getItem() instanceof DyeItem dye && state.get(COLOR) != dye.getColor() && player.getAbilities().allowModifyWorld
                && !(com.windykindy49.dreamrift.hotel.Hotel.is(world) && !player.isCreative())) {
                if (!world.isClient()) {
                    for (BlockPos p : this.whole(state, world, pos)) {
                        BlockState st = world.getBlockState(p);
                        if (st.isOf(this)) {
                            world.setBlockState(p, st.with(COLOR, dye.getColor()), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                        }
                    }
                    world.playSound(null, pos, SoundEvents.ITEM_DYE_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    if (!player.isCreative()) {
                        held.decrement(1);
                    }
                }
                return ActionResult.success(world.isClient());
            }
            return ActionResult.PASS;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            return this.dye(state, world, pos, player, hand);
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return dyed(new ItemStack(this), state.get(COLOR));
        }

        public static ItemStack dyed(ItemStack stack, DyeColor color) {
            if (color != own(stack)) {
                NbtCompound n = new NbtCompound();
                n.putString("color", color.asString());
                stack.setSubNbt("BlockStateTag", n);
            }
            return stack;
        }

        /** The colour of the thing this stack sets down. */
        public static DyeColor color(ItemStack stack) {
            NbtCompound n = stack.getSubNbt("BlockStateTag");
            return n == null || !n.contains("color") ? own(stack) : DyeColor.byName(n.getString("color"), own(stack));
        }

        /** The colour such a thing is made in. */
        private static DyeColor own(ItemStack stack) {
            BlockState st = Block.getBlockFromItem(stack.getItem()).getDefaultState();
            return st.contains(COLOR) ? st.get(COLOR) : DyeColor.RED;
        }
    }

    /** Something one can sit down on. */
    public static class Seat extends Coloured {
        private final double height;

        public Seat(Settings settings, double height, double... boxes) {
            super(settings, boxes);
            this.height = height;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ActionResult dyed = this.dye(state, world, pos, player, hand);
            if (dyed != ActionResult.PASS) {
                return dyed;
            }
            if (player.isSneaking() || player.hasVehicle() || hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                HotelSeatEntity.sit(player, pos, this.height, state.get(FACING), HotelSeatEntity.CHAIR);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** An armchair. A red carpet laid over it is a blanket to sit under; shears take it off again. */
    public static class Armchair extends Seat {
        public static final BooleanProperty PLAID = BooleanProperty.of("plaid");

        public Armchair(Settings settings, double height, double... boxes) {
            super(settings, height, boxes);
            this.setDefaultState(this.getDefaultState().with(PLAID, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, COLOR, PLAID);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ItemStack held = player.getStackInHand(hand);
            boolean on = state.get(PLAID);
            if (player.getAbilities().allowModifyWorld && !com.windykindy49.dreamrift.hotel.Hotel.is(world)
                && (!on && held.isOf(net.minecraft.item.Items.RED_CARPET) || on && held.isOf(net.minecraft.item.Items.SHEARS))) {
                if (!world.isClient()) {
                    world.setBlockState(pos, state.with(PLAID, !on), Block.NOTIFY_ALL);
                    world.playSound(null, pos, on ? SoundEvents.ENTITY_SHEEP_SHEAR : SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.BLOCKS, 0.8F, 1.0F);
                    if (!player.isCreative()) {
                        if (on) {
                            held.damage(1, player, p -> p.sendToolBreakStatus(hand));
                        } else {
                            held.decrement(1);
                        }
                    }
                    if (on) {
                        dropStack(world, pos, new ItemStack(net.minecraft.item.Items.RED_CARPET));
                    }
                }
                return ActionResult.success(world.isClient());
            }
            return super.onUse(state, world, pos, player, hand, hit);
        }
    }

    /** A bench that joins the bench beside it. */
    public static class Banquette extends Seat implements Connects {
        public Banquette(Settings settings, double height, double... boxes) {
            super(settings, height, boxes);
            this.setDefaultState(this.getDefaultState().with(PART, Part.SINGLE));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, COLOR, PART);
        }

        private boolean joins(BlockState state, BlockState other) {
            return other.isOf(this) && other.get(FACING) == state.get(FACING);
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            // from the front, the left hand is where the front turned clockwise looks
            Direction left = state.get(FACING).rotateYClockwise();
            return state.with(PART, Part.of(this.joins(state, world.getBlockState(pos.offset(left))), this.joins(state, world.getBlockState(pos.offset(left.getOpposite())))));
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.connected(super.getPlacementState(ctx), ctx.getWorld(), ctx.getBlockPos());
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            return dir.getAxis().isHorizontal() ? this.connected(state, world, pos) : state;
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            return super.mirror(state, mirror).with(PART, mirror == BlockMirror.NONE ? state.get(PART) : state.get(PART).turned());
        }
    }

    // ------------------------------------------------------------------------------------------------ what runs along a wall

    /** A strip along the foot or the head of a wall. It lies against its back and turns corners by itself, as stairs do. */
    public static class Trim extends Furniture implements Connects {
        private final double[] steps;
        private final Map<Direction, VoxelShape> straight, outer;

        /** Its profile by steps of three numbers each: from what height, to what height, how far out of the wall. */
        public Trim(Settings settings, double... steps) {
            super(settings, boxes(steps, false));
            this.steps = steps;
            this.straight = this.shapes;
            this.outer = Shapes.of(boxes(steps, true));
            this.setDefaultState(this.getDefaultState().with(SHAPE, StairShape.STRAIGHT));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, SHAPE);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            Direction f = state.get(FACING);
            return switch (state.get(SHAPE)) {
                case STRAIGHT -> this.straight.get(f);
                // (named as on stairs, by the back: left is where the back turned counterclockwise looks)
                case INNER_LEFT -> VoxelShapes.union(this.straight.get(f), this.straight.get(f.rotateYCounterclockwise()));
                case INNER_RIGHT -> VoxelShapes.union(this.straight.get(f), this.straight.get(f.rotateYClockwise()));
                case OUTER_LEFT -> this.outer.get(f.rotateYCounterclockwise());
                case OUTER_RIGHT -> this.outer.get(f);
            };
        }

        private static double[] boxes(double[] steps, boolean corner) {
            double[] out = new double[steps.length * 2];
            for (int i = 0; i < steps.length / 3; i++) {
                double low = steps[i * 3], high = steps[i * 3 + 1], deep = steps[i * 3 + 2];
                System.arraycopy(new double[]{0.0, low, 16.0 - deep, corner ? deep : 16.0, high, 16.0}, 0, out, i * 6, 6);
            }
            return out;
        }

        private boolean kin(BlockState st) {
            return st.getBlock() instanceof Trim t && java.util.Arrays.equals(t.steps, this.steps);
        }

        private boolean turns(BlockState state, BlockView world, BlockPos pos, Direction dir) {
            BlockState st = world.getBlockState(pos.offset(dir));
            return !this.kin(st) || st.get(FACING) != state.get(FACING);
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            Direction back = back(state);
            BlockState behind = world.getBlockState(pos.offset(back));
            if (this.kin(behind) && behind.get(FACING).getAxis() != state.get(FACING).getAxis()) {
                Direction b = back(behind);
                if (this.turns(state, world, pos, b.getOpposite())) {
                    return state.with(SHAPE, b == back.rotateYCounterclockwise() ? StairShape.OUTER_LEFT : StairShape.OUTER_RIGHT);
                }
            }
            BlockState front = world.getBlockState(pos.offset(back.getOpposite()));
            if (this.kin(front) && front.get(FACING).getAxis() != state.get(FACING).getAxis()) {
                Direction b = back(front);
                if (this.turns(state, world, pos, b)) {
                    return state.with(SHAPE, b == back.rotateYCounterclockwise() ? StairShape.INNER_LEFT : StairShape.INNER_RIGHT);
                }
            }
            return state.with(SHAPE, StairShape.STRAIGHT);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.connected(super.getPlacementState(ctx), ctx.getWorld(), ctx.getBlockPos());
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            return dir.getAxis().isHorizontal() ? this.connected(state, world, pos) : state;
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            if (mirror == BlockMirror.NONE) {
                return state;
            }
            StairShape s = state.get(SHAPE);
            return super.mirror(state, mirror).with(SHAPE, switch (s) {
                case INNER_LEFT -> StairShape.INNER_RIGHT;
                case INNER_RIGHT -> StairShape.INNER_LEFT;
                case OUTER_LEFT -> StairShape.OUTER_RIGHT;
                case OUTER_RIGHT -> StairShape.OUTER_LEFT;
                default -> s;
            });
        }
    }

    /** The counter of a reception desk: a full block to lean on, that turns corners. */
    public static class Counter extends Furniture implements Connects {
        public Counter(Settings settings) {
            super(settings, 0.0, 0.0, 2.0, 16.0, 14.0, 16.0, 0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
            this.setDefaultState(this.getDefaultState().with(SHAPE, StairShape.STRAIGHT));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, SHAPE);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(SHAPE) == StairShape.STRAIGHT ? super.getOutlineShape(state, world, pos, context) : VoxelShapes.fullCube();
        }

        private boolean turns(BlockState state, BlockView world, BlockPos pos, Direction dir) {
            BlockState st = world.getBlockState(pos.offset(dir));
            return !(st.getBlock() instanceof Counter) || st.get(FACING) != state.get(FACING);
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            Direction back = back(state);
            BlockState behind = world.getBlockState(pos.offset(back));
            if (behind.getBlock() instanceof Counter && behind.get(FACING).getAxis() != state.get(FACING).getAxis() && this.turns(state, world, pos, behind.get(FACING))) {
                return state.with(SHAPE, back(behind) == back.rotateYCounterclockwise() ? StairShape.OUTER_LEFT : StairShape.OUTER_RIGHT);
            }
            BlockState front = world.getBlockState(pos.offset(back.getOpposite()));
            if (front.getBlock() instanceof Counter && front.get(FACING).getAxis() != state.get(FACING).getAxis() && this.turns(state, world, pos, back(front))) {
                return state.with(SHAPE, back(front) == back.rotateYCounterclockwise() ? StairShape.INNER_LEFT : StairShape.INNER_RIGHT);
            }
            return state.with(SHAPE, StairShape.STRAIGHT);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.connected(super.getPlacementState(ctx), ctx.getWorld(), ctx.getBlockPos());
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            return dir.getAxis().isHorizontal() ? this.connected(state, world, pos) : state;
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            if (mirror == BlockMirror.NONE) {
                return state;
            }
            StairShape s = state.get(SHAPE);
            return super.mirror(state, mirror).with(SHAPE, switch (s) {
                case INNER_LEFT -> StairShape.INNER_RIGHT;
                case INNER_RIGHT -> StairShape.INNER_LEFT;
                case OUTER_LEFT -> StairShape.OUTER_RIGHT;
                case OUTER_RIGHT -> StairShape.OUTER_LEFT;
                default -> s;
            });
        }
    }

    // ------------------------------------------------------------------------------------------------ cloth that hangs

    /** A window curtain. All of it is drawn or opened at once; it hangs from its top piece and gathers to the outer sides. */
    public static class Curtain extends Coloured implements Connects {
        /** Where in its height a piece is: LEFT is the top one, RIGHT the lowest. */
        public static final EnumProperty<Height> HEIGHT = EnumProperty.of("height", Height.class);

        public enum Height implements StringIdentifiable {
            SINGLE("single"), TOP("top"), MIDDLE("middle"), BOTTOM("bottom");

            private final String name;

            Height(String name) {
                this.name = name;
            }

            @Override
            public String asString() {
                return this.name;
            }
        }

        public Curtain(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(OPEN, false).with(PART, Part.SINGLE).with(HEIGHT, Height.SINGLE));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, COLOR, OPEN, PART, HEIGHT);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        private boolean joins(BlockState state, BlockState other) {
            return other.isOf(this) && other.get(FACING) == state.get(FACING);
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            Direction left = state.get(FACING).rotateYClockwise();
            boolean up = this.joins(state, world.getBlockState(pos.up())), down = this.joins(state, world.getBlockState(pos.down()));
            return state.with(PART, Part.of(this.joins(state, world.getBlockState(pos.offset(left))), this.joins(state, world.getBlockState(pos.offset(left.getOpposite())))))
                .with(HEIGHT, up && down ? Height.MIDDLE : up ? Height.BOTTOM : down ? Height.TOP : Height.SINGLE);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.connected(super.getPlacementState(ctx), ctx.getWorld(), ctx.getBlockPos());
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            return this.connected(state, world, pos);
        }

        @Override
        protected List<BlockPos> whole(BlockState state, World world, BlockPos pos) {
            List<BlockPos> out = new java.util.ArrayList<>();
            out.add(pos.toImmutable());
            Direction left = state.get(FACING).rotateYClockwise();
            for (int i = 0; i < out.size() && out.size() < 96; i++) {
                for (BlockPos p : new BlockPos[]{out.get(i).up(), out.get(i).down(), out.get(i).offset(left), out.get(i).offset(left.getOpposite())}) {
                    if (!out.contains(p) && this.joins(state, world.getBlockState(p))) {
                        out.add(p.toImmutable());
                    }
                }
            }
            return out;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ActionResult dyed = this.dye(state, world, pos, player, hand);
            if (dyed != ActionResult.PASS) {
                return dyed;
            }
            if (!world.isClient()) {
                this.draw(state, world, pos, !state.get(OPEN));
            }
            return ActionResult.success(world.isClient());
        }

        public void draw(BlockState state, World world, BlockPos pos, boolean open) {
            for (BlockPos p : this.whole(state, world, pos)) {
                BlockState st = world.getBlockState(p);
                if (st.isOf(this)) {
                    world.setBlockState(p, st.with(OPEN, open), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
            }
            world.playSound(null, pos, HotelSounds.CURTAIN, SoundCategory.BLOCKS, 0.6F, open ? 1.1F : 0.95F);
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            return super.mirror(state, mirror).with(PART, mirror == BlockMirror.NONE ? state.get(PART) : state.get(PART).turned());
        }
    }

    /** A heavy curtain in a doorway. One walks through it, but nothing sees through it. */
    public static class Portiere extends Coloured {
        public Portiere(Settings settings, double... boxes) {
            super(settings.pistonBehavior(PistonBehavior.BLOCK), boxes);
            this.setDefaultState(this.getDefaultState().with(HALF, DoubleBlockHalf.LOWER));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, COLOR, HALF);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            BlockPos pos = ctx.getBlockPos();
            return pos.getY() < ctx.getWorld().getTopY() - 1 && ctx.getWorld().getBlockState(pos.up()).canReplace(ctx) ? super.getPlacementState(ctx) : null;
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            world.setBlockState(pos.up(), state.with(HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_ALL);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            boolean lower = state.get(HALF) == DoubleBlockHalf.LOWER;
            return dir == (lower ? Direction.UP : Direction.DOWN) && !(other.isOf(this) && other.get(HALF) != state.get(HALF)) ? Blocks.AIR.getDefaultState() : state;
        }

        @Override
        protected List<BlockPos> whole(BlockState state, World world, BlockPos pos) {
            return List.of(pos, state.get(HALF) == DoubleBlockHalf.LOWER ? pos.up() : pos.down());
        }

        @Override
        public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
            quietly(this, world, pos, state, player);
            super.onBreak(world, pos, state, player);
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, net.minecraft.entity.Entity entity) {
            if (!world.isClient() && state.get(HALF) == DoubleBlockHalf.LOWER && entity instanceof LivingEntity && entity.age % 8 == 0 && entity.getVelocity().horizontalLengthSquared() > 0.001) {
                world.playSound(null, pos, HotelSounds.CURTAIN, SoundCategory.BLOCKS, 0.35F, 1.0F);
            }
        }
    }

    /** Whoever creates has nothing of what they break: with the upper half the lower one goes, and leaves nothing either. */
    static void quietly(Block of, World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (!world.isClient() && player.isCreative() && state.get(HALF) == DoubleBlockHalf.UPPER && world.getBlockState(pos.down()).isOf(of)) {
            world.setBlockState(pos.down(), Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
        }
    }

    // ------------------------------------------------------------------------------------------------ two blocks high

    /** Something two blocks high. */
    public static class Tall extends Furniture {
        protected final Map<Direction, VoxelShape> upper;

        public Tall(Settings settings, double[] lower, double[] upper) {
            // (no piston takes one half of it away from the other)
            super(settings.pistonBehavior(PistonBehavior.BLOCK), lower);
            this.upper = Shapes.of(upper);
            this.setDefaultState(this.getDefaultState().with(HALF, DoubleBlockHalf.LOWER));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, HALF);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return (state.get(HALF) == DoubleBlockHalf.LOWER ? this.shapes : this.upper).get(state.get(FACING));
        }

        public static BlockPos base(BlockState state, BlockPos pos) {
            return state.get(HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            BlockPos pos = ctx.getBlockPos();
            return pos.getY() < ctx.getWorld().getTopY() - 1 && ctx.getWorld().getBlockState(pos.up()).canReplace(ctx) ? super.getPlacementState(ctx) : null;
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            world.setBlockState(pos.up(), state.with(HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_ALL);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            boolean lower = state.get(HALF) == DoubleBlockHalf.LOWER;
            return dir == (lower ? Direction.UP : Direction.DOWN) && !(other.isOf(this) && other.get(HALF) != state.get(HALF)) ? Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
            quietly(this, world, pos, state, player);
            super.onBreak(world, pos, state, player);
        }
    }

    // ------------------------------------------------------------------------------------------------ what things are kept in

    /** Something with an inside: a drawer, a suitcase. */
    public static class Holder extends Furniture implements BlockEntityProvider {
        public final int rows;
        private final boolean leather;

        public Holder(Settings settings, int rows, boolean leather, double... boxes) {
            super(settings, boxes);
            this.rows = rows;
            this.leather = leather;
            this.setDefaultState(this.getDefaultState().with(OPEN, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, OPEN);
        }

        public net.minecraft.sound.SoundEvent sound(boolean open) {
            return this.leather ? open ? HotelSounds.SUITCASE_OPENS : HotelSounds.SUITCASE_CLOSES : open ? HotelSounds.DRAWER_OPENS : HotelSounds.DRAWER_CLOSES;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && world.getBlockEntity(pos) instanceof Kept k) {
                player.openHandledScreen(k);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (stack.hasCustomName() && world.getBlockEntity(pos) instanceof Kept k) {
                k.setCustomName(stack.getName());
            }
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
            if (!state.isOf(now.getBlock())) {
                if (world.getBlockEntity(pos) instanceof Kept k && !com.windykindy49.dreamrift.hotel.Hotel.is(world)) {
                    ItemScatterer.spawn(world, pos, k);
                    world.updateComparators(pos, this);
                }
                super.onStateReplaced(state, world, pos, now, moved);
            }
        }

        @Override
        public boolean hasComparatorOutput(BlockState state) {
            return true;
        }

        @Override
        public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
            return ScreenHandler.calculateComparatorOutput(world.getBlockEntity(pos));
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (world.getBlockEntity(pos) instanceof Kept k) {
                k.settle();
            }
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Kept(pos, state);
        }
    }

    /** A wardrobe: things are kept in it, and somebody who has to can stand among the coats. */
    public static class Wardrobe extends Tall implements BlockEntityProvider {
        public Wardrobe(Settings settings) {
            super(settings, new double[]{0.0, 0.0, 1.0, 16.0, 16.0, 16.0}, new double[]{0.0, 0.0, 1.0, 16.0, 16.0, 16.0});
            this.setDefaultState(this.getDefaultState().with(OPEN, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, HALF, OPEN);
        }

        /** Both doors, both halves. */
        public static void open(World world, BlockPos base, boolean open) {
            for (BlockPos p : new BlockPos[]{base, base.up()}) {
                BlockState st = world.getBlockState(p);
                if (st.getBlock() instanceof Wardrobe && st.get(OPEN) != open) {
                    world.setBlockState(p, st.with(OPEN, open), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            BlockPos base = base(state, pos);
            if (!world.isClient()) {
                if (player.isSneaking() && player.getStackInHand(hand).isEmpty()) {
                    hide(player, world, base);
                } else if (world.getBlockEntity(base) instanceof Kept k) {
                    player.openHandledScreen(k);
                }
            }
            return ActionResult.success(world.isClient());
        }

        public static boolean hide(PlayerEntity player, World world, BlockPos base) {
            BlockState st = world.getBlockState(base);
            if (!(st.getBlock() instanceof Wardrobe) || player.hasVehicle() || HotelSeatEntity.taken(world, base)) {
                return false;
            }
            world.playSound(null, base, HotelSounds.WARDROBE, SoundCategory.BLOCKS, 0.7F, 1.0F);
            return HotelSeatEntity.sit(player, base, 0.05, st.get(FACING), HotelSeatEntity.WARDROBE);
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
            if (!state.isOf(now.getBlock())) {
                if (world.getBlockEntity(pos) instanceof Kept k && !com.windykindy49.dreamrift.hotel.Hotel.is(world)) {
                    ItemScatterer.spawn(world, pos, k);
                }
                super.onStateReplaced(state, world, pos, now, moved);
            }
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (world.getBlockEntity(pos) instanceof Kept k) {
                k.settle();
            }
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return state.get(HALF) == DoubleBlockHalf.LOWER ? new Kept(pos, state) : null;
        }
    }

    /** What lies in a drawer, a suitcase or a wardrobe. */
    public static class Kept extends LootableContainerBlockEntity {
        private DefaultedList<ItemStack> items;
        private int viewers;

        public Kept(BlockPos pos, BlockState state) {
            super(HotelBlocks.KEPT, pos, state);
            this.items = DefaultedList.ofSize(this.rows() * 9, ItemStack.EMPTY);
        }

        private int rows() {
            return this.getCachedState().getBlock() instanceof Holder h ? h.rows : 3;
        }

        @Override
        public int size() {
            return this.rows() * 9;
        }

        @Override
        protected DefaultedList<ItemStack> getInvStackList() {
            return this.items;
        }

        @Override
        protected void setInvStackList(DefaultedList<ItemStack> list) {
            this.items = list;
        }

        @Override
        protected Text getContainerName() {
            return this.getCachedState().getBlock().getName();
        }

        @Override
        protected ScreenHandler createScreenHandler(int syncId, PlayerInventory inv) {
            ScreenHandlerType<GenericContainerScreenHandler> type = switch (this.rows()) {
                case 1 -> ScreenHandlerType.GENERIC_9X1;
                case 2 -> ScreenHandlerType.GENERIC_9X2;
                default -> ScreenHandlerType.GENERIC_9X3;
            };
            return new GenericContainerScreenHandler(type, syncId, inv, this, this.rows());
        }

        @Override
        public void onOpen(PlayerEntity player) {
            if (this.world != null && !this.removed && !player.isSpectator()) {
                this.viewers++;
                this.show(true);
                this.world.scheduleBlockTick(this.pos, this.getCachedState().getBlock(), 5);
            }
        }

        @Override
        public void onClose(PlayerEntity player) {
            if (this.world != null && !this.removed && !player.isSpectator()) {
                this.viewers = Math.max(0, this.viewers - 1);
            }
        }

        /** Shuts it once nobody looks into it any more. */
        void settle() {
            if (this.world == null) {
                return;
            }
            int looking = 0;
            for (PlayerEntity p : this.world.getEntitiesByClass(PlayerEntity.class, new net.minecraft.util.math.Box(this.pos).expand(8.0), p -> true)) {
                if (p.currentScreenHandler instanceof GenericContainerScreenHandler h && h.getInventory() == this) {
                    looking++;
                }
            }
            this.viewers = looking;
            if (looking > 0) {
                this.world.scheduleBlockTick(this.pos, this.getCachedState().getBlock(), 5);
            } else {
                this.show(false);
            }
        }

        private void show(boolean open) {
            BlockState st = this.getCachedState();
            if (st.get(OPEN) == open) {
                return;
            }
            if (st.getBlock() instanceof Wardrobe) {
                Wardrobe.open(this.world, this.pos, open);
                this.world.playSound(null, this.pos, HotelSounds.WARDROBE, SoundCategory.BLOCKS, 0.6F, open ? 1.0F : 0.9F);
            } else if (st.getBlock() instanceof Holder h) {
                this.world.setBlockState(this.pos, st.with(OPEN, open), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                this.world.playSound(null, this.pos, h.sound(open), SoundCategory.BLOCKS, 0.6F, 1.0F);
            }
        }

        @Override
        protected void writeNbt(NbtCompound n) {
            super.writeNbt(n);
            if (!this.serializeLootTable(n)) {
                net.minecraft.inventory.Inventories.writeNbt(n, this.items);
            }
        }

        @Override
        public void readNbt(NbtCompound n) {
            super.readNbt(n);
            this.items = DefaultedList.ofSize(this.size(), ItemStack.EMPTY);
            if (!this.deserializeLootTable(n)) {
                net.minecraft.inventory.Inventories.readNbt(n, this.items);
            }
        }
    }

    /** Where somebody stands who gets up from here. */
    public static Vec3d before(BlockPos pos, Direction facing) {
        return Vec3d.ofBottomCenter(pos.offset(facing));
    }
}
