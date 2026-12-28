package com.windykindy49.dreamrift.hotel.block;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.waking.Bell;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** Walls, floors, lights and everything in a hotel that does something. */
public final class Fittings {
    private Fittings() {
    }

    // ------------------------------------------------------------------------------------------------ walls and floors

    /** Papered wall. Shears take a strip off it, paper mends it; in the hotel it can be torn by hand, and nothing that lives in the pattern crosses a tear. */
    public static class Wallpaper extends Block {
        public static final BooleanProperty TORN = BooleanProperty.of("torn");

        public Wallpaper(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(TORN, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(TORN);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ItemStack held = player.getStackInHand(hand);
            boolean torn = state.get(TORN);
            if (!player.getAbilities().allowModifyWorld || Hotel.is(world) && !player.isCreative() || !(held.isOf(Items.SHEARS) && !torn || held.isOf(Items.PAPER) && torn)) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                world.setBlockState(pos, state.with(TORN, !torn), Block.NOTIFY_ALL);
                world.playSound(null, pos, torn ? SoundEvents.ITEM_BOOK_PAGE_TURN : HotelSounds.PAPER_TEARS, SoundCategory.BLOCKS, 0.9F, 1.0F);
                if (!player.isCreative()) {
                    if (torn) {
                        held.decrement(1);
                    } else {
                        held.damage(1, player, p -> p.sendToolBreakStatus(hand));
                    }
                }
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** A runner of carpet with a border, that joins its own kind and turns corners. */
    public static class Runner extends CarpetBlock implements Connects {
        public static final BooleanProperty N = Properties.NORTH, E = Properties.EAST, S = Properties.SOUTH, W = Properties.WEST;
        public static final BooleanProperty NE = BooleanProperty.of("ne"), SE = BooleanProperty.of("se"), SW = BooleanProperty.of("sw"), NW = BooleanProperty.of("nw");

        public Runner(Settings settings) {
            super(settings);
            BlockState st = this.stateManager.getDefaultState();
            for (BooleanProperty p : List.of(N, E, S, W, NE, SE, SW, NW)) {
                st = st.with(p, false);
            }
            this.setDefaultState(st);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(N, E, S, W, NE, SE, SW, NW);
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            return bordered(state, world, pos);
        }

        /** A piece of carpet with its border where no more of it follows; {@code pos}: the cell the carpet is seen in. */
        static BlockState bordered(BlockState state, BlockView world, BlockPos pos) {
            boolean n = goesOn(world, pos.north()), e = goesOn(world, pos.east()), s = goesOn(world, pos.south()), w = goesOn(world, pos.west());
            // (a corner is only of interest where both sides beside it are joined: there the border turns inwards)
            return state.with(N, n).with(E, e).with(S, s).with(W, w).with(NE, n && e && goesOn(world, pos.north().east())).with(SE, s && e && goesOn(world, pos.south().east()))
                .with(SW, s && w && goesOn(world, pos.south().west())).with(NW, n && w && goesOn(world, pos.north().west()));
        }

        private static boolean goesOn(BlockView world, BlockPos pos) {
            return world.getBlockState(pos).getBlock() instanceof Runner || world.getBlockState(pos).getBlock() instanceof Upper.Climbing || world.getBlockState(pos.down()).getBlock() instanceof Laid;
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.connected(this.getDefaultState(), ctx.getWorld(), ctx.getBlockPos());
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            BlockState st = super.getStateForNeighborUpdate(state, dir, other, world, pos, from);
            return st.isOf(this) && dir.getAxis().isHorizontal() ? this.connected(st, world, pos) : st;
        }

        // a corner beyond a neighbour has changed: the game tells only the four beside a block, so the other four are told here
        @Override
        public void prepare(BlockState state, WorldAccess world, BlockPos pos, int flags, int depth) {
            for (int x = -1; x <= 1; x += 2) {
                for (int z = -1; z <= 1; z += 2) {
                    BlockPos p = pos.add(x, 0, z);
                    BlockState st = world.getBlockState(p);
                    if (st.getBlock() instanceof Runner r) {
                        BlockState to = r.connected(st, world, p);
                        if (to != st) {
                            world.setBlockState(p, to, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                        }
                    }
                }
            }
        }

        @Override
        public BlockState rotate(BlockState state, BlockRotation rotation) {
            return state;
        }
    }

    /**
     * The floor under a thing that stands on a carpet. Two blocks cannot be in one place, so an armchair would cut a hole in the carpet, with a border round it;
     * this floor carries the carpet on through the cell above it, under the legs of whatever is there. The house lays it by itself, see {@code hotel_rooms.py}.
     */
    public static class Laid extends Block implements Connects {
        private static final VoxelShape HIGH = VoxelShapes.union(VoxelShapes.fullCube(), Block.createCuboidShape(0.0, 16.0, 0.0, 16.0, 17.0, 16.0));
        private final DyeColor color;

        public Laid(DyeColor color, Settings settings) {
            super(settings);
            this.color = color;
            BlockState st = this.stateManager.getDefaultState();
            for (BooleanProperty p : List.of(Runner.N, Runner.E, Runner.S, Runner.W, Runner.NE, Runner.SE, Runner.SW, Runner.NW)) {
                st = st.with(p, false);
            }
            this.setDefaultState(st);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Runner.N, Runner.E, Runner.S, Runner.W, Runner.NE, Runner.SE, Runner.SW, Runner.NW);
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            return Runner.bordered(state, world, pos.up());
        }

        // (as high as the carpet beside it; and no full cube for whoever reckons the light, or the edge of the carpet would be black)
        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return HIGH;
        }

        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
            return false;
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return new ItemStack(HotelBlocks.RUNNERS.get(this.color));
        }

        @Override
        public String getTranslationKey() {
            return HotelBlocks.RUNNERS.get(this.color).getTranslationKey();
        }
    }

    /** Glass with the rain running down it, wherever it stands and whatever the weather is. By night one sees nothing through it but a light or two. */
    public static class RainPane extends PaneBlock implements Connects {
        public static final BooleanProperty NIGHT = BooleanProperty.of("night");

        public RainPane(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(NIGHT, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            super.appendProperties(builder);
            builder.add(NIGHT);
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            return state.with(NORTH, this.joins(world, pos, Direction.NORTH)).with(SOUTH, this.joins(world, pos, Direction.SOUTH)).with(EAST, this.joins(world, pos, Direction.EAST))
                .with(WEST, this.joins(world, pos, Direction.WEST));
        }

        private boolean joins(BlockView world, BlockPos pos, Direction d) {
            BlockState st = world.getBlockState(pos.offset(d));
            return this.connectsTo(st, st.isSideSolidFullSquare(world, pos.offset(d), d.getOpposite()));
        }
    }

    /** A tile of night sky that is there only under those who do not look for it. */
    public static class VoidFloor extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);

        public VoidFloor(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------ light

    static ActionResult toggle(BlockState state, World world, BlockPos pos) {
        if (!world.isClient()) {
            boolean on = !state.get(HotelLamp.LIT);
            world.setBlockState(pos, state.with(HotelLamp.LIT, on), Block.NOTIFY_ALL);
            com.windykindy49.dreamrift.hotel.entity.OversleeperEntity.lit(world, pos, world.getBlockState(pos));
            world.playSound(null, pos, HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.5F, on ? 1.1F : 0.9F);
        }
        return ActionResult.success(world.isClient());
    }

    /** A lamp on the wall. */
    public static class Sconce extends Furniture.Hung implements HotelLamp {
        public Sconce(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(LIT, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, LIT);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            return toggle(state, world, pos);
        }
    }

    /** The lamp over a door: it burns while there is somebody behind the door, on the side the lamp does not light. */
    public static class DoorLamp extends Furniture.Hung implements HotelLamp {
        public DoorLamp(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(LIT, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, LIT);
        }

        @Override
        public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState before, boolean moved) {
            if (!world.isClient() && !before.isOf(this)) {
                world.scheduleBlockTick(pos, this, 10);
            }
        }

        /** Those that somebody has rung for along a wire, and till when they burn for it. */
        private static final java.util.Map<net.minecraft.util.math.GlobalPos, Long> CALLED = new java.util.concurrent.ConcurrentHashMap<>();
        private static final int BURNS = 60;

        /** Somebody has pulled the cord at the other end of its wire. */
        static void call(ServerWorld world, BlockPos pos) {
            BlockState st = world.getBlockState(pos);
            if (st.getBlock() instanceof DoorLamp) {
                CALLED.put(net.minecraft.util.math.GlobalPos.create(world.getRegistryKey(), pos.toImmutable()), world.getTime() + BURNS);
                if (!st.get(LIT)) {
                    world.setBlockState(pos, st.with(LIT, true), Block.NOTIFY_ALL);
                    world.playSound(null, pos, HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.6F, 1.2F);
                }
            }
        }

        private static boolean called(ServerWorld world, BlockPos pos) {
            net.minecraft.util.math.GlobalPos at = net.minecraft.util.math.GlobalPos.create(world.getRegistryKey(), pos.toImmutable());
            Long till = CALLED.get(at);
            if (till == null || world.getTime() < till) {
                return till != null;
            }
            CALLED.remove(at);
            return false;
        }

        /** The room behind the wall the lamp hangs on: five blocks deep, five wide, as high as a door and a little over. */
        public static Box behind(BlockState state, BlockPos pos) {
            Direction in = state.get(FACING).getOpposite();
            Direction side = in.rotateYClockwise();
            BlockPos a = pos.offset(in, 2).offset(side, -2).down(3), b = pos.offset(in, 6).offset(side, 2).up(1);
            return new Box(a).union(new Box(b));
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (!Hotel.is(world)) {
                boolean somebody = called(world, pos) || !world.getEntitiesByClass(LivingEntity.class, behind(state, pos), e -> e.isAlive() && !e.isSpectator()).isEmpty();
                if (somebody != state.get(LIT)) {
                    world.setBlockState(pos, state.with(LIT, somebody), Block.NOTIFY_ALL);
                    world.playSound(null, pos, HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.4F, somebody ? 1.2F : 1.0F);
                }
                world.scheduleBlockTick(pos, this, 10);
            }
        }

        @Override
        public boolean emitsRedstonePower(BlockState state) {
            return true;
        }

        @Override
        public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return state.get(LIT) ? 15 : 0;
        }
    }

    /** A lamp with a shade of cloth. */
    public static class TableLamp extends Furniture.Coloured implements HotelLamp {
        public TableLamp(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(LIT, true).with(COLOR, DyeColor.WHITE));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, COLOR, LIT);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ActionResult dyed = this.dye(state, world, pos, player, hand);
            return dyed != ActionResult.PASS ? dyed : toggle(state, world, pos);
        }
    }

    /** What hangs from the ceiling and burns. */
    public static class Chandelier extends Block implements HotelLamp {
        private final VoxelShape shape;

        public Chandelier(Settings settings, VoxelShape shape) {
            super(settings);
            this.shape = shape;
            this.setDefaultState(this.stateManager.getDefaultState().with(LIT, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LIT);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.shape;
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return Block.sideCoversSmallSquare(world, pos.up(), Direction.DOWN) || world.getBlockState(pos.up()).isOf(Blocks.CHAIN);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            return dir == Direction.UP && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            return Hotel.is(world) ? ActionResult.PASS : toggle(state, world, pos);
        }
    }

    /** A fire in a grate. It warms and does not burn. */
    public static class Hearth extends Furniture implements HotelLamp {
        public Hearth(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(LIT, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, LIT);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (Hotel.is(world)) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                boolean on = !state.get(LIT);
                world.setBlockState(pos, state.with(LIT, on), Block.NOTIFY_ALL);
                world.playSound(null, pos, on ? SoundEvents.ITEM_FLINTANDSTEEL_USE : SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.7F, 1.0F);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(LIT)) {
                if (random.nextInt(6) == 0) {
                    world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BLOCK_CAMPFIRE_CRACKLE, SoundCategory.BLOCKS, 0.5F + random.nextFloat() * 0.3F, random.nextFloat() * 0.5F + 0.6F, false);
                }
                if (random.nextInt(4) == 0) {
                    world.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.25 + random.nextFloat() * 0.5, pos.getY() + 0.35 + random.nextFloat() * 0.2, pos.getZ() + 0.35 + random.nextFloat() * 0.3, 0.0, 0.01, 0.0);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ service

    /** The bell of a reception desk. What hears it forgets what it was after. */
    public static class DeskBell extends Block {
        public static final BooleanProperty POWERED = Properties.POWERED;
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(4.0, 0.0, 4.0, 12.0, 2.0, 12.0), Block.createCuboidShape(5.0, 2.0, 5.0, 11.0, 6.0, 11.0));

        public DeskBell(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(POWERED, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(POWERED);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient()) {
                Bell.ring((ServerWorld)world, pos.toCenterPos(), player);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void neighborUpdate(BlockState state, World world, BlockPos pos, Block source, BlockPos from, boolean notify) {
            boolean on = world.isReceivingRedstonePower(pos);
            if (on != state.get(POWERED)) {
                world.setBlockState(pos, state.with(POWERED, on), Block.NOTIFY_ALL);
                if (on && world instanceof ServerWorld w) {
                    Bell.ring(w, pos.toCenterPos(), null);
                }
            }
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            return dir == Direction.DOWN && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
        }
    }

    /** A board with nine hooks. What hangs on it is there for all to see. */
    public static class KeyRack extends Furniture.Hung implements BlockEntityProvider {
        public KeyRack(Settings settings, double... boxes) {
            super(settings, boxes);
        }

        /** Which hook a hand on the front of the board points to: 0 to 8, by rows from the top left; -1 off the front. */
        public static int hook(BlockState state, BlockPos pos, BlockHitResult hit) {
            Direction f = state.get(FACING);
            if (hit.getSide() != f) {
                return -1;
            }
            double x = hit.getPos().x - pos.getX(), y = hit.getPos().y - pos.getY(), z = hit.getPos().z - pos.getZ();
            double across = switch (f) {
                case NORTH -> 1.0 - x;
                case SOUTH -> x;
                case EAST -> 1.0 - z;
                default -> z;
            };
            return Math.min(2, (int)(across * 3.0)) + 3 * Math.min(2, (int)((1.0 - y) * 3.0));
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            int hook = hook(state, pos, hit);
            if (hook < 0 || !(world.getBlockEntity(pos) instanceof Hooks e)) {
                return ActionResult.PASS;
            }
            ItemStack held = player.getStackInHand(hand), hung = e.items.get(hook);
            if (hung.isEmpty() && held.isEmpty()) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                if (hung.isEmpty()) {
                    e.items.set(hook, player.isCreative() ? held.copyWithCount(1) : held.split(1));
                    world.playSound(null, pos, HotelSounds.KEYS, SoundCategory.BLOCKS, 0.6F, 1.1F);
                } else {
                    e.items.set(hook, ItemStack.EMPTY);
                    player.getInventory().offerOrDrop(hung);
                    world.playSound(null, pos, HotelSounds.KEYS, SoundCategory.BLOCKS, 0.6F, 0.95F);
                }
                e.show();
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
            if (!state.isOf(now.getBlock())) {
                if (world.getBlockEntity(pos) instanceof Hooks e && !Hotel.is(world)) {
                    ItemScatterer.spawn(world, pos, e.items);
                }
                super.onStateReplaced(state, world, pos, now, moved);
            }
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Hooks(pos, state);
        }
    }

    /** What hangs on the nine hooks. */
    public static class Hooks extends BlockEntity {
        public final DefaultedList<ItemStack> items = DefaultedList.ofSize(9, ItemStack.EMPTY);

        public Hooks(BlockPos pos, BlockState state) {
            super(HotelBlocks.HOOKS, pos, state);
        }

        public void show() {
            this.markDirty();
            if (this.world instanceof ServerWorld w) {
                w.getChunkManager().markForUpdate(this.pos);
            }
        }

        @Override
        protected void writeNbt(NbtCompound n) {
            super.writeNbt(n);
            Inventories.writeNbt(n, this.items, true);
        }

        @Override
        public void readNbt(NbtCompound n) {
            super.readNbt(n);
            this.items.clear();
            Inventories.readNbt(n, this.items);
        }

        @Override
        public Packet<ClientPlayPacketListener> toUpdatePacket() {
            return BlockEntityUpdateS2CPacket.create(this);
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            return this.createNbt();
        }
    }

    /** A brass plate with a number, for a wall. */
    public static class Plate extends Furniture.Hung implements BlockEntityProvider {
        public Plate(Settings settings, double... boxes) {
            super(settings, boxes);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!player.getStackInHand(hand).isOf(HotelItems.DIGIT) || !player.getAbilities().allowModifyWorld) {
                return ActionResult.PASS;
            }
            if (player instanceof ServerPlayerEntity p && world.getBlockEntity(pos) instanceof Numbered e) {
                HotelNet.askNumber(p, pos, e.number);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Numbered(pos, state);
        }
    }

    public static class Numbered extends BlockEntity {
        public String number = "";

        public Numbered(BlockPos pos, BlockState state) {
            super(HotelBlocks.NUMBERED, pos, state);
        }

        public void set(String number) {
            this.number = number;
            this.markDirty();
            if (this.world instanceof ServerWorld w) {
                w.getChunkManager().markForUpdate(this.pos);
            }
        }

        @Override
        protected void writeNbt(NbtCompound n) {
            super.writeNbt(n);
            n.putString("Number", this.number);
        }

        @Override
        public void readNbt(NbtCompound n) {
            super.readNbt(n);
            this.number = n.getString("Number");
        }

        @Override
        public Packet<ClientPlayPacketListener> toUpdatePacket() {
            return BlockEntityUpdateS2CPacket.create(this);
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            return this.createNbt();
        }
    }

    /** The guest book on its stand: who has been how far. */
    public static class GuestBook extends Furniture {
        public GuestBook(Settings settings, double... boxes) {
            super(settings, boxes);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (player instanceof ServerPlayerEntity p) {
                HotelNet.openBook(p);
                world.playSound(null, pos, SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 0.8F, 1.0F);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** A pile of booklets: House rules. */
    public static class Booklets extends Furniture {
        public Booklets(Settings settings, double... boxes) {
            super(settings, boxes);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (player instanceof ServerPlayerEntity p) {
                HotelNet.openRules(p);
                world.playSound(null, pos, SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 0.8F, 1.1F);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** The machine with drinks. In the waking world it wants a nugget of gold for one. */
    public static class Vending extends Furniture.Tall implements HotelLamp {
        public Vending(Settings settings) {
            super(settings, new double[]{0.0, 0.0, 1.0, 16.0, 16.0, 16.0}, new double[]{0.0, 0.0, 1.0, 16.0, 15.0, 16.0});
            this.setDefaultState(this.getDefaultState().with(LIT, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, HALF, LIT);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (Hotel.is(world)) {
                return ActionResult.PASS;
            }
            ItemStack held = player.getStackInHand(hand);
            if (!held.isOf(Items.GOLD_NUGGET)) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                if (!player.isCreative()) {
                    held.decrement(1);
                }
                dispense(state, world, pos, new ItemStack(world.random.nextBoolean() ? HotelItems.COCOA : HotelItems.TEA));
            }
            return ActionResult.success(world.isClient());
        }

        /** The drink falls into the tray and out of it. */
        public static void dispense(BlockState state, World world, BlockPos pos, ItemStack drink) {
            BlockPos base = base(state, pos);
            Direction f = state.get(FACING);
            world.playSound(null, base, HotelSounds.VENDING, SoundCategory.BLOCKS, 0.8F, 1.0F);
            net.minecraft.entity.ItemEntity e = new net.minecraft.entity.ItemEntity(world, base.getX() + 0.5 + f.getOffsetX() * 0.6, base.getY() + 0.3, base.getZ() + 0.5 + f.getOffsetZ() * 0.6, drink,
                f.getOffsetX() * 0.08, 0.05, f.getOffsetZ() * 0.08);
            e.setPickupDelay(12);
            world.spawnEntity(e);
        }
    }

    // ------------------------------------------------------------------------------------------------ comfort

    /** A hotel bed with a blanket that takes any dye. */
    public static class HotelBed extends BedBlock {
        public static final EnumProperty<DyeColor> COLOR = Furniture.COLOR;

        public HotelBed(Settings settings) {
            super(DyeColor.RED, settings);
            this.setDefaultState(this.getDefaultState().with(COLOR, DyeColor.RED));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, PART, OCCUPIED, COLOR);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.MODEL;
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (Hotel.is(world)) {
                // one does not fall asleep here, being asleep already; but one can lie down
                if (player.hasVehicle() || hand == Hand.OFF_HAND) {
                    return ActionResult.PASS;
                }
                if (!world.isClient()) {
                    BlockPos head = state.get(PART) == BedPart.HEAD ? pos : pos.offset(state.get(FACING));
                    if (com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity.lie(player, head, 0.5625, state.get(FACING))) {
                        world.playSound(null, head, HotelSounds.SHEET, SoundCategory.BLOCKS, 0.7F, 0.9F);
                    }
                }
                return ActionResult.success(world.isClient());
            }
            ItemStack held = player.getStackInHand(hand);
            if (held.getItem() instanceof DyeItem dye && dye.getColor() != state.get(COLOR) && player.getAbilities().allowModifyWorld) {
                if (!world.isClient()) {
                    BlockPos other = pos.offset(state.get(PART) == BedPart.FOOT ? state.get(FACING) : state.get(FACING).getOpposite());
                    for (BlockPos p : new BlockPos[]{pos, other}) {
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
            return super.onUse(state, world, pos, player, hand, hit);
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            // (the far half is set down by the game with the state of the near one, so the colour goes along)
            super.onPlaced(world, pos, world.getBlockState(pos), placer, stack);
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return Furniture.Coloured.dyed(new ItemStack(this), state.get(COLOR));
        }
    }

    /** Something two blocks wide: the left piece is the one it is set down by, seen from the front. */
    public static class Wide extends Furniture {
        protected final Map<Direction, VoxelShape> right;

        public Wide(Settings settings, double[] left, double[] right) {
            super(settings.pistonBehavior(net.minecraft.block.piston.PistonBehavior.BLOCK), left);
            this.right = Shapes.of(right);
            this.setDefaultState(this.getDefaultState().with(PART, Part.LEFT));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, PART);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return (state.get(PART) == Part.LEFT ? this.shapes : this.right).get(state.get(FACING));
        }

        /** In the hotel one can lie down in a bath, and be taken for one who sleeps. */
        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!state.isOf(HotelBlocks.BATH) || !Hotel.is(world) || player.hasVehicle() || hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                BlockPos left = state.get(PART) == Part.LEFT ? pos : pos.offset(other(state));
                Direction to = world.getBlockState(left).isOf(this) ? other(world.getBlockState(left)).getOpposite() : other(state);
                com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity.lie(player, left, 0.28, to);
            }
            return ActionResult.success(world.isClient());
        }

        /** Where the other piece is. Seen from the front, right is where the front turned counterclockwise looks. */
        public static Direction other(BlockState state) {
            Direction right = state.get(FACING).rotateYCounterclockwise();
            return state.get(PART) == Part.LEFT ? right : right.getOpposite();
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            BlockState st = super.getPlacementState(ctx);
            return ctx.getWorld().getBlockState(ctx.getBlockPos().offset(other(st))).canReplace(ctx) ? st : null;
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            world.setBlockState(pos.offset(other(state)), state.with(PART, Part.RIGHT), Block.NOTIFY_ALL);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
            return dir == other(state) && !(neighbour.isOf(this) && neighbour.get(PART) != state.get(PART)) ? Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
            if (!world.isClient() && player.isCreative() && state.get(PART) == Part.RIGHT) {
                BlockPos p = pos.offset(other(state));
                if (world.getBlockState(p).isOf(this)) {
                    world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
                }
            }
            super.onBreak(world, pos, state, player);
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            return super.mirror(state, mirror).with(PART, mirror == BlockMirror.NONE ? state.get(PART) : state.get(PART).turned());
        }
    }

    /** A piano: every key sounds, by where the hand falls on it. */
    public static class Piano extends Wide {
        public Piano(Settings settings, double[] left, double[] right) {
            super(settings, left, right);
        }

        /** The key under the hand, 0 to 23 from the left. */
        public static int key(BlockState state, BlockPos pos, net.minecraft.util.math.Vec3d hit) {
            double x = hit.x - pos.getX(), z = hit.z - pos.getZ();
            double across = switch (state.get(FACING)) {
                case NORTH -> 1.0 - x;
                case SOUTH -> x;
                case EAST -> 1.0 - z;
                default -> z;
            };
            int k = (int)(Math.max(0.0, Math.min(0.999, across)) * 12.0);
            return state.get(PART) == Part.LEFT ? k : 12 + k;
        }

        public static void play(World world, BlockPos pos, int key, float volume) {
            world.playSound(null, pos, HotelSounds.PIANO, SoundCategory.RECORDS, volume, (float)Math.pow(2.0, (key - 12) / 12.0));
            if (world instanceof ServerWorld w) {
                w.spawnParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5, 0, key / 24.0, 0.0, 0.0, 1.0);
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient()) {
                play(world, pos, key(state, pos, hit.getPos()), 1.0F);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** Tea is served. A cup of it can be had every now and then, and steadies the hands. */
    public static class TeaSet extends Furniture {
        public static final BooleanProperty FULL = BooleanProperty.of("full");

        public TeaSet(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(FULL, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, FULL);
        }

        @Override
        public boolean hasRandomTicks(BlockState state) {
            return !state.get(FULL);
        }

        @Override
        public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            world.setBlockState(pos, state.with(FULL, true), Block.NOTIFY_ALL);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!state.get(FULL)) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                world.setBlockState(pos, state.with(FULL, false), Block.NOTIFY_ALL);
                world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 0.6F, 1.0F);
                player.getHungerManager().add(2, 0.4F);
                Tremble.soothe(player, Tremble.TEA);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(FULL) && random.nextInt(3) != 0) {
                world.addParticle(com.windykindy49.dreamrift.waking.WakingThings.STEAM_PARTICLE, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.12, pos.getY() + 0.55, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.12, 0.0, 0.012, 0.0);
            }
        }
    }

    /** A wireless set: turned on, it whispers what the weather over the waking world will do. */
    public static class Radio extends Furniture implements HotelLamp {
        public Radio(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(LIT, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, LIT);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient()) {
                boolean on = !state.get(LIT);
                world.setBlockState(pos, state.with(LIT, on), Block.NOTIFY_ALL);
                world.playSound(null, pos, HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.6F, 1.0F);
                if (on) {
                    world.playSound(null, pos, HotelSounds.RADIO, SoundCategory.RECORDS, 0.7F, 1.0F);
                    player.sendMessage(forecast(world.getServer().getOverworld()), true);
                    world.scheduleBlockTick(pos, this, 160);
                }
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (state.get(LIT)) {
                world.setBlockState(pos, state.with(LIT, false), Block.NOTIFY_ALL);
            }
        }

        /** What the sky of the waking world will do next, and in how many minutes. */
        public static Text forecast(ServerWorld over) {
            net.minecraft.world.level.ServerWorldProperties p = over.getServer().getSaveProperties().getMainWorldProperties();
            int clear = p.getClearWeatherTime();
            int change = clear > 0 ? clear : p.isRaining() ? p.getRainTime() : p.getRainTime();
            int minutes = Math.max(1, Math.round(change / 1200.0F));
            return p.isRaining() ? Text.translatable(p.isThundering() ? "message.dreamrift.hotel.radio.storm" : "message.dreamrift.hotel.radio.rain", minutes)
                : Text.translatable("message.dreamrift.hotel.radio.clear", minutes);
        }
    }

    /** A thing with a face that a drawer by hand has to show moving: the clock with thirteen hours, the doll's house. */
    public static class Shown extends Furniture implements BlockEntityProvider {
        public Shown(Settings settings, double... boxes) {
            super(settings, boxes);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Face(pos, state);
        }
    }

    /** The same, hung on a wall. */
    public static class ShownHung extends Furniture.Hung implements BlockEntityProvider {
        public ShownHung(Settings settings, double... boxes) {
            super(settings, boxes);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Face(pos, state);
        }
    }

    public static class Face extends BlockEntity {
        /** Whatever the drawer has to know: for a doll's house, the corner and the size of the room it is a copy of. */
        public int[] data = new int[0];

        public Face(BlockPos pos, BlockState state) {
            super(HotelBlocks.FACE, pos, state);
        }

        public void set(int... data) {
            this.data = data;
            this.markDirty();
            if (this.world instanceof ServerWorld w) {
                w.getChunkManager().markForUpdate(this.pos);
            }
        }

        @Override
        protected void writeNbt(NbtCompound n) {
            super.writeNbt(n);
            n.putIntArray("Data", this.data);
        }

        @Override
        public void readNbt(NbtCompound n) {
            super.readNbt(n);
            this.data = n.getIntArray("Data");
        }

        @Override
        public Packet<ClientPlayPacketListener> toUpdatePacket() {
            return BlockEntityUpdateS2CPacket.create(this);
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            return this.createNbt();
        }
    }

    /** The house telephone. In the hotel it rings when the house likes; in the waking world every set has a number, and rings when that is dialled. */
    public static class Phone extends Furniture implements BlockEntityProvider {
        public static final BooleanProperty RINGS = Properties.POWERED;

        public Phone(Settings settings, double... boxes) {
            super(settings, boxes);
            this.setDefaultState(this.getDefaultState().with(RINGS, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, RINGS);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Numbered(pos, state);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (Hotel.is(world) || hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (player instanceof ServerPlayerEntity p) {
                if (player.getStackInHand(hand).isOf(HotelItems.DIGIT) && player.getAbilities().allowModifyWorld) {
                    HotelNet.askNumber(p, pos, world.getBlockEntity(pos) instanceof Numbered n ? n.number : "");
                } else {
                    com.windykindy49.dreamrift.hotel.waking.Phones.touch(p, pos);
                }
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
            if (!newState.isOf(this) && world instanceof ServerWorld w && !Hotel.is(world)) {
                com.windykindy49.dreamrift.hotel.waking.Phones.gone(w, pos);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }

        @Override
        public boolean emitsRedstonePower(BlockState state) {
            return true;
        }

        @Override
        public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return state.get(RINGS) ? 15 : 0;
        }

        @Override
        public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return state.get(RINGS) && direction == Direction.UP ? 15 : 0;
        }
    }

    /** The panel of the lift. */
    public static class LiftPanel extends Furniture.Hung {
        public LiftPanel(Settings settings, double... boxes) {
            super(settings, boxes);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (Hotel.is(world) || hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (player instanceof ServerPlayerEntity p) {
                com.windykindy49.dreamrift.hotel.waking.Lifts.ask(p, pos);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** The leaves of the lift slide into the wall. One stands alone, or two side by side. */
    public static class LiftDoor extends Furniture.Tall {
        public LiftDoor(Settings settings) {
            super(settings, new double[]{0.0, 0.0, 6.0, 16.0, 16.0, 10.0}, new double[]{0.0, 0.0, 6.0, 16.0, 16.0, 10.0});
            this.setDefaultState(this.getDefaultState().with(OPEN, false).with(PART, Part.LEFT));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, HALF, OPEN, PART);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(OPEN) ? VoxelShapes.empty() : super.getCollisionShape(state, world, pos, context);
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            return super.mirror(state, mirror).with(PART, mirror == BlockMirror.NONE ? state.get(PART) : state.get(PART).turned());
        }

        /** The two leaves of one door face the same way and meet in the middle: the one on the left of whoever looks at them slides to the left. */
        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            BlockState st = super.getPlacementState(ctx);
            if (st == null) {
                return null;
            }
            BlockState left = ctx.getWorld().getBlockState(ctx.getBlockPos().offset(st.get(FACING).rotateYClockwise()));
            boolean joins = left.isOf(this) && left.get(FACING) == st.get(FACING) && left.get(PART) == Part.LEFT;
            return st.with(PART, joins ? Part.RIGHT : Part.LEFT).with(OPEN, joins && left.get(OPEN));
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            super.onPlaced(world, pos, state, placer, stack);
            // (set down to the left of one that stood alone: that one is the right leaf now)
            BlockPos right = pos.offset(state.get(FACING).rotateYCounterclockwise());
            BlockState st = world.getBlockState(right);
            if (state.get(PART) == Part.LEFT && st.isOf(this) && st.get(FACING) == state.get(FACING) && st.get(PART) == Part.LEFT) {
                for (BlockPos p : new BlockPos[]{base(st, right), base(st, right).up()}) {
                    if (world.getBlockState(p).isOf(this)) {
                        world.setBlockState(p, world.getBlockState(p).with(PART, Part.RIGHT), Block.NOTIFY_LISTENERS);
                    }
                }
            }
        }

        /** From without a shut door is a call for the lift. Where there is no lift it is a door like any other, that slides. */
        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (Hotel.is(world) || hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (player instanceof ServerPlayerEntity p) {
                BlockPos low = base(state, pos);
                if (!com.windykindy49.dreamrift.hotel.waking.Lifts.call(p, low)) {
                    slide(world, low, !state.get(OPEN));
                }
            }
            return ActionResult.success(world.isClient());
        }

        /** Opens or shuts a leaf and the one that belongs to it. */
        private static void slide(World world, BlockPos low, boolean open) {
            BlockState st = world.getBlockState(low);
            if (!(st.getBlock() instanceof LiftDoor)) {
                // (an upper half that somebody has laid by itself)
                return;
            }
            Direction to = st.get(PART) == Part.RIGHT ? st.get(FACING).rotateYClockwise() : st.get(FACING).rotateYCounterclockwise();
            for (BlockPos p : new BlockPos[]{low, low.offset(to)}) {
                for (BlockPos q : new BlockPos[]{p, p.up()}) {
                    BlockState s = world.getBlockState(q);
                    if (s.getBlock() instanceof LiftDoor && s.get(FACING) == st.get(FACING) && (p.equals(low) || s.get(PART) != st.get(PART))) {
                        world.setBlockState(q, s.with(OPEN, open), Block.NOTIFY_ALL);
                    }
                }
            }
            world.playSound(null, low, HotelSounds.LIFT_DOORS, SoundCategory.BLOCKS, 0.6F, 1.1F);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            return state.get(HALF) == DoubleBlockHalf.LOWER && dir == Direction.UP || state.get(HALF) == DoubleBlockHalf.UPPER && dir == Direction.DOWN
                ? super.getStateForNeighborUpdate(state, dir, other, world, pos, from) : state;
        }
    }
}
