package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Tent;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/**
 * The fort of blankets. Clothes-pegs are set up as posts, a blanket is thrown over them, and it hangs as blankets hang (see {@link Tent}).
 * Whoever sits under it with a light is nowhere, as far as anything in the dark is concerned, until it has pulled the blanket off. The
 * one for the way unfolds from the hand, posts and all, and one can sleep in it.
 */
public final class Fort {
    /** How many posts one blanket goes over, and how far apart two of them may stand, in blocks. */
    public static int POSTS = 8, APART = 6;
    /** How long a blanket holds against one that tugs at it, in seconds. */
    public static int HOLDS = 30;
    static final IntProperty PART = IntProperty.of("part", 0, 2), LEVEL = IntProperty.of("level", 0, 8);

    public static final Block PEG = BedBlocks.add("bed_peg", new Peg(BedThings.own(MapColor.OAK_TAN, BedSounds.BOARD).nonOpaque()));
    public static final Block CLOTH = BedBlocks.add("bed_fort_cloth", new Cloth(BedThings.own(MapColor.LIGHT_BLUE, BedSounds.WOOL).nonOpaque().dropsNothing()));
    public static final Block HUB = BedBlocks.add("bed_fort", new Hub(BedThings.own(MapColor.LIGHT_BLUE, BedSounds.WOOL).nonOpaque().noCollision().dropsNothing(), false));
    public static final Block TRAVEL = BedBlocks.add("bed_travel_fort", new Hub(BedThings.own(MapColor.LIGHT_BLUE, BedSounds.WOOL).nonOpaque().noCollision().dropsNothing(), true));
    public static final BlockEntityType<FortEntity> TENT = BedThings.type("bed_fort", FortEntity::new, HUB, TRAVEL);
    private static final Map<World, Set<FortEntity>> STAND = Collections.synchronizedMap(new WeakHashMap<>());

    private Fort() {
    }

    static void init() {
    }

    private static Set<FortEntity> in(World world) {
        return STAND.computeIfAbsent(world, w -> Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>()));
    }

    /** The fort this place is under, or null. */
    public static FortEntity over(World world, Vec3d p) {
        for (FortEntity f : in(world)) {
            if (!f.isRemoved() && f.covers(p)) {
                return f;
            }
        }
        return null;
    }

    /** Those that stand in this world just now. */
    public static Iterable<FortEntity> standing(World world) {
        return in(world);
    }

    /** Whether this one is out of sight: under a blanket, and in the room only if there is a light under it. */
    public static boolean hides(PlayerEntity who) {
        FortEntity f = over(who.getWorld(), who.getPos());
        return f != null && (f.travels() || who.getWorld().getLightLevel(net.minecraft.world.LightType.BLOCK, BlockPos.ofFloored(who.getEyePos())) >= 7);
    }

    // ---------------------------------------------------------------- the posts
    /** A clothes-peg set on end: three blocks high. */
    static final class Peg extends BedThings.Turned {
        private static final VoxelShape SHAPE = Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 16.0, 11.0);

        Peg(Settings settings) {
            super(settings.pistonBehavior(net.minecraft.block.piston.PistonBehavior.BLOCK));
            this.setDefaultState(this.getDefaultState().with(PART, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Mats.FACING, PART);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return state.get(PART) > 0 ? world.getBlockState(pos.down()).isOf(this) : Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            for (int k = 1; k < 3; k++) {
                BlockPos p = ctx.getBlockPos().up(k);
                if (!ctx.getWorld().getBlockState(p).canReplace(ctx) || ctx.getWorld().isOutOfHeightLimit(p)) {
                    return null;
                }
            }
            return super.getPlacementState(ctx);
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, net.minecraft.entity.LivingEntity placer, ItemStack stack) {
            for (int k = 1; k < 3; k++) {
                world.setBlockState(pos.up(k), state.with(PART, k), Block.NOTIFY_ALL);
            }
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, WorldAccess world, BlockPos pos, BlockPos fromPos) {
            int part = state.get(PART);
            if (direction == Direction.UP && part < 2 && !(from.isOf(this) && from.get(PART) == part + 1) || direction == Direction.DOWN && (part == 0 ? !state.canPlaceAt(world, pos) : !(from.isOf(this) && from.get(PART) == part - 1))) {
                return Blocks.AIR.getDefaultState();
            }
            return state;
        }

        /** Whoever creates has nothing of what they break, by whichever part of it. */
        @Override
        public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
            if (!world.isClient() && player.isCreative() && state.get(PART) > 0 && world.getBlockState(pos.down(state.get(PART))).isOf(this)) {
                world.setBlockState(pos.down(state.get(PART)), Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
            }
            super.onBreak(world, pos, state, player);
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
            super.onStateReplaced(state, world, pos, newState, moved);
            if (!newState.isOf(this) && world instanceof ServerWorld sw && state.get(PART) == 0) {
                // a post gone, and the blanket comes down
                for (FortEntity f : in(world)) {
                    if (f.standsOn(pos)) {
                        f.fall(sw, null);
                    }
                }
            }
        }
    }

    public static final class PegItem extends BlockItem {
        public PegItem(Block block, Settings settings) {
            super(block, settings);
        }
    }

    // ---------------------------------------------------------------- the blanket
    public static final class BlanketItem extends Item {
        public BlanketItem(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            World world = ctx.getWorld();
            BlockState at = world.getBlockState(ctx.getBlockPos());
            if (!at.isOf(PEG)) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld sw) {
                BlockPos foot = ctx.getBlockPos().down(at.get(PART));
                PlayerEntity player = ctx.getPlayer();
                String no = hinders(sw, foot);
                if (no != null || !cover(sw, foot, player == null ? Direction.NORTH : player.getHorizontalFacing().getOpposite())) {
                    if (player != null && no != null && !no.isEmpty()) {
                        player.sendMessage(Text.translatable(no), true);
                    }
                    return ActionResult.FAIL;
                }
                if (player == null || !player.getAbilities().creativeMode) {
                    ctx.getStack().decrement(1);
                }
                if (player instanceof ServerPlayerEntity sp) {
                    BedLearn.learn(sp, "bed_fort");
                    BedLearn.grant(sp, "bed_fort_built");
                }
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** The posts a blanket thrown over this one lies on: it and all that stand near it, and near those. */
    private static List<BlockPos> posts(ServerWorld world, BlockPos foot) {
        List<BlockPos> posts = new ArrayList<>();
        ArrayDeque<BlockPos> look = new ArrayDeque<>();
        look.add(foot);
        posts.add(foot);
        while (!look.isEmpty() && posts.size() < POSTS) {
            BlockPos p = look.poll();
            for (BlockPos q : BlockPos.iterate(p.add(-APART, 0, -APART), p.add(APART, 0, APART))) {
                BlockState s = world.getBlockState(q);
                if (posts.size() < POSTS && s.isOf(PEG) && s.get(PART) == 0 && !posts.contains(q) && Math.abs(q.getX() - foot.getX()) <= 9 && Math.abs(q.getZ() - foot.getZ()) <= 9) {
                    BlockPos found = q.toImmutable();
                    posts.add(found);
                    look.add(found);
                }
            }
        }
        return posts;
    }

    /** Why no blanket can be thrown over the post that stands here, as it is told; null when one can. */
    public static String hinders(ServerWorld world, BlockPos foot) {
        if (!world.getBlockState(foot.up(3)).isReplaceable()) {
            return "message.dreamrift.bed.no_space";
        }
        List<BlockPos> posts = posts(world, foot);
        for (FortEntity f : in(world)) {
            if (!f.isRemoved() && posts.stream().anyMatch(f::standsOn)) {
                // (there lies one already, as anybody can see)
                return "";
            }
        }
        return null;
    }

    /** Throws a blanket over the post that stands here and all that stand near it. {@code door}: the side that is left up. */
    public static boolean cover(ServerWorld world, BlockPos foot, Direction door) {
        if (hinders(world, foot) != null) {
            return false;
        }
        List<BlockPos> posts = posts(world, foot);
        BlockPos hub = foot.up(3);
        double[][] at = new double[posts.size()][];
        for (int i = 0; i < at.length; i++) {
            at[i] = new double[]{posts.get(i).getX() - hub.getX() + 0.5, posts.get(i).getZ() - hub.getZ() + 0.5};
        }
        world.setBlockState(hub, HUB.getDefaultState());
        if (world.getBlockEntity(hub) instanceof FortEntity f) {
            f.make(at, door, 3);
            f.lay(world);
        }
        world.playSound(null, hub, BedSounds.CLOTH, SoundCategory.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    /** What of the blanket one can bump into; it is not seen, the blanket is drawn whole by its hub. */
    static final class Cloth extends Block {
        private static final VoxelShape[] SHAPES = new VoxelShape[9];

        static {
            for (int i = 0; i < 8; i++) {
                SHAPES[i] = Block.createCuboidShape(0.0, i * 2.0, 0.0, 16.0, i * 2.0 + 2.0, 16.0);
            }
            SHAPES[8] = VoxelShapes.fullCube();
        }

        Cloth(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(LEVEL, 8));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LEVEL);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.INVISIBLE;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES[state.get(LEVEL)];
        }

        @Override
        public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
            return true;
        }

        @Override
        public float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
            return 1.0F;
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
            super.onStateReplaced(state, world, pos, newState, moved);
            if (!newState.isOf(this) && world instanceof ServerWorld sw) {
                for (FortEntity f : in(world)) {
                    if (f.cells.contains(pos)) {
                        f.fall(sw, null);
                    }
                }
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            for (FortEntity f : in(world)) {
                if (f.cells.contains(pos)) {
                    return f.used(player, hand);
                }
            }
            return ActionResult.PASS;
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return new ItemStack(BedItems.BLANKET);
        }
    }

    // ---------------------------------------------------------------- the one that travels
    public static final class TravelItem extends Item {
        public TravelItem(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            World world = ctx.getWorld();
            ItemPlacementContext place = new ItemPlacementContext(ctx);
            BlockPos at = place.getBlockPos();
            Direction door = ctx.getHorizontalPlayerFacing().getOpposite();
            if (ctx.getSide() == Direction.DOWN || !fits(world, at)) {
                if (!world.isClient() && ctx.getPlayer() != null) {
                    ctx.getPlayer().sendMessage(Text.translatable("message.dreamrift.bed.no_space"), true);
                }
                return ActionResult.FAIL;
            }
            if (world instanceof ServerWorld sw) {
                pitch(sw, at, door);
                if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().creativeMode) {
                    ctx.getStack().decrement(1);
                }
                if (ctx.getPlayer() instanceof ServerPlayerEntity sp) {
                    BedLearn.learn(sp, "bed_travel_fort");
                }
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** Whether there is room: level ground under the middle of it, nothing in the way above. */
    static boolean fits(World world, BlockPos at) {
        int firm = 0;
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                BlockPos p = at.add(x, 0, z);
                firm += world.getBlockState(p.down()).isSideSolidFullSquare(world, p.down(), Direction.UP) ? 1 : 0;
                for (int y = 0; y < 3; y++) {
                    BlockState s = world.getBlockState(p.up(y));
                    if (Math.abs(x) + Math.abs(z) < 4 && !s.isReplaceable() && !s.getCollisionShape(world, p.up(y)).isEmpty()) {
                        return false;
                    }
                }
            }
        }
        return firm >= 20;
    }

    public static void pitch(ServerWorld world, BlockPos at, Direction door) {
        world.setBlockState(at, TRAVEL.getDefaultState());
        if (world.getBlockEntity(at) instanceof FortEntity f) {
            f.make(new double[][]{{-1.05, -1.05}, {2.05, -1.05}, {2.05, 2.05}, {-1.05, 2.05}}, door, 0);
            f.lay(world);
        }
        world.playSound(null, at, BedSounds.CLOTH, SoundCategory.BLOCKS, 1.0F, 0.9F);
    }

    /** The middle of a fort. That of the one for the way is a mat to lie on. */
    static final class Hub extends Block implements BlockEntityProvider {
        private static final VoxelShape MAT = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
        private final boolean travels;

        Hub(Settings settings, boolean travels) {
            super(settings);
            this.travels = travels;
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new FortEntity(pos, state);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.INVISIBLE;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.travels ? MAT : VoxelShapes.empty();
        }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return type == TENT ? (w, p, s, be) -> ((FortEntity)be).tick() : null;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            return world.getBlockEntity(pos) instanceof FortEntity f ? f.used(player, hand) : ActionResult.PASS;
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
            if (!newState.isOf(this) && world instanceof ServerWorld sw && world.getBlockEntity(pos) instanceof FortEntity f) {
                f.fall(sw, null);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return new ItemStack(this.travels ? BedItems.TRAVEL_FORT : BedItems.BLANKET);
        }
    }

    public static final class FortEntity extends BedThings.Told {
        private double[][] posts = {{0.5, 0.5}};
        private Direction door = Direction.NORTH;
        /** How far below this block the ground is that the posts stand on. */
        private int down;
        private Tent tent;
        final Set<BlockPos> cells = new java.util.HashSet<>();
        private boolean falling;
        private float hold = HOLDS;
        /** For the client: how long it has stood, and how it shakes when it is tugged at. */
        public int age;
        public float shake, shakeWas;
        private int tugged;

        public FortEntity(BlockPos pos, BlockState state) {
            super(TENT, pos, state);
        }

        void make(double[][] posts, Direction door, int down) {
            this.posts = posts;
            this.door = door;
            this.down = down;
            this.tent = null;
            this.tell();
        }

        public boolean travels() {
            return this.getCachedState().isOf(TRAVEL);
        }

        /** The form of the blanket, measured from the corner of this block and the ground under it. */
        public Tent tent() {
            if (this.tent == null) {
                this.tent = new Tent(this.posts, this.door.getOffsetX(), this.door.getOffsetZ(), this.travels() ? 2.4 : Tent.POST);
            }
            return this.tent;
        }

        public double[][] posts() {
            return this.posts;
        }

        public Direction door() {
            return this.door;
        }

        public int down() {
            return this.down;
        }

        boolean covers(Vec3d p) {
            double y = p.y - this.pos.getY() + this.down;
            return y > -0.6 && y < 2.6 && this.tent().covers(p.x - this.pos.getX(), p.z - this.pos.getZ());
        }

        boolean standsOn(BlockPos post) {
            if (post.getY() != this.pos.getY() - this.down || this.travels()) {
                return false;
            }
            for (double[] p : this.posts) {
                if (post.getX() - this.pos.getX() == (int)Math.floor(p[0]) && post.getZ() - this.pos.getZ() == (int)Math.floor(p[1])) {
                    return true;
                }
            }
            return false;
        }

        /** Puts down what of the blanket one can bump into. */
        void lay(ServerWorld world) {
            this.falling = true;
            this.cells.clear();
            Tent t = this.tent();
            double[] r = t.reach();
            for (int x = (int)Math.floor(r[0]); x <= (int)Math.ceil(r[2]); x++) {
                for (int z = (int)Math.floor(r[1]); z <= (int)Math.ceil(r[3]); z++) {
                    double mid = t.high(x + 0.5, z + 0.5);
                    if (mid < 0.0) {
                        continue;
                    }
                    double low = mid, high = mid;
                    for (int c = 0; c < 4; c++) {
                        double h = t.high(x + (c & 1), z + (c >> 1));
                        low = Math.min(low, h < 0.0 ? 0.0 : h);
                        high = Math.max(high, h);
                    }
                    boolean steep = high - low > 0.75;
                    int from = steep ? (int)Math.floor(low) : (int)Math.floor(Math.max(0.0, mid - 0.05)), to = steep ? (int)Math.floor(mid) : from;
                    for (int y = from; y <= to; y++) {
                        BlockPos p = this.pos.add(x, y - this.down, z);
                        BlockState s = world.getBlockState(p);
                        if (p.equals(this.pos) || !s.isReplaceable() && !s.getCollisionShape(world, p).isEmpty() || s.isOf(PEG) || s.getBlock() instanceof BlockEntityProvider) {
                            continue;
                        }
                        world.setBlockState(p, CLOTH.getDefaultState().with(LEVEL, steep ? 8 : Math.max(0, Math.min(7, (int)((mid - 0.05 - from) * 8.0)))), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                        this.cells.add(p);
                    }
                }
            }
            this.falling = false;
            this.markDirty();
        }

        /** The blanket comes down, and lies there; or is in the hand of the one who took it. */
        void fall(ServerWorld world, PlayerEntity by) {
            if (this.falling) {
                return;
            }
            this.falling = true;
            for (BlockPos p : new ArrayList<>(this.cells)) {
                if (world.getBlockState(p).isOf(CLOTH)) {
                    world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
            }
            this.cells.clear();
            boolean travels = this.travels();
            ItemStack stack = new ItemStack(travels ? BedItems.TRAVEL_FORT : BedItems.BLANKET);
            if (world.getBlockState(this.pos).isOf(this.getCachedState().getBlock())) {
                world.setBlockState(this.pos, Blocks.AIR.getDefaultState());
            }
            if (by != null) {
                BedThings.give(by, stack);
            } else {
                world.spawnEntity(new ItemEntity(world, this.pos.getX() + 0.5, this.pos.getY() - this.down + 1.0, this.pos.getZ() + 0.5, this.gnawed ? new ItemStack(BedItems.SCRAP, 3 + world.random.nextInt(3)) : stack));
            }
            world.playSound(null, this.pos, BedSounds.CLOTH, SoundCategory.BLOCKS, 1.0F, 0.75F);
        }

        ActionResult used(PlayerEntity player, Hand hand) {
            if (hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (this.world.isClient()) {
                return ActionResult.SUCCESS;
            }
            if (player.isSneaking()) {
                this.fall((ServerWorld)this.world, player);
                return ActionResult.CONSUME;
            }
            if (this.travels() && player instanceof ServerPlayerEntity sp && this.covers(player.getPos()) && !SleepManager.isAsleep(sp)) {
                if (!SleepManager.fallAsleep(sp, false)) {
                    sp.sendMessage(Text.translatable("message.dreamrift.bed.no_sleep"), true);
                }
                return ActionResult.CONSUME;
            }
            return ActionResult.PASS;
        }

        /** Something eats of it: when it comes down there is no blanket any more, but scraps. */
        public void gnaw(float by) {
            this.gnawed = true;
            this.tug(by);
            this.gnawed = false;
        }

        private boolean gnawed;

        /** Something tugs at it. */
        public void tug(float by) {
            this.hold -= by;
            if (this.world.getTime() - this.tuggedAt > 8L) {
                this.tuggedAt = this.world.getTime();
                this.world.addSyncedBlockEvent(this.pos, this.getCachedState().getBlock(), 1, 0);
                this.world.playSound(null, this.pos, BedSounds.CLOTH, SoundCategory.BLOCKS, 0.35F, 1.3F);
            }
            if (this.hold <= 0.0F) {
                this.fall((ServerWorld)this.world, null);
            }
        }

        private long tuggedAt;

        @Override
        public boolean onSyncedBlockEvent(int type, int data) {
            if (type == 1) {
                this.tugged = 10;
                return true;
            }
            return super.onSyncedBlockEvent(type, data);
        }

        void tick() {
            this.age++;
            if (this.world.isClient()) {
                this.shakeWas = this.shake;
                this.tugged = Math.max(0, this.tugged - 1);
                this.shake += ((this.tugged > 0 ? 1.0F : 0.0F) - this.shake) * 0.3F;
                return;
            }
            if (this.age % 20 != 0) {
                return;
            }
            if (this.hold < HOLDS) {
                this.hold = Math.min(HOLDS, this.hold + 0.25F);
            }
            if (!Rooms.is(this.world)) {
                // whoever went after one who has slipped in here has lost them
                for (MobEntity m : this.world.getEntitiesByClass(MobEntity.class, new Box(this.pos).expand(18.0), m -> m.getTarget() instanceof PlayerEntity p && this.covers(p.getPos()))) {
                    m.setTarget(null);
                }
            }
        }

        @Override
        public void setWorld(World world) {
            super.setWorld(world);
            in(world).add(this);
        }

        @Override
        public void markRemoved() {
            super.markRemoved();
            if (this.world != null) {
                in(this.world).remove(this);
            }
        }

        @Override
        public void cancelRemoval() {
            super.cancelRemoval();
            if (this.world != null) {
                in(this.world).add(this);
            }
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            int[] p = nbt.getIntArray("posts");
            this.posts = new double[Math.max(1, p.length / 2)][2];
            for (int i = 0; i < p.length / 2; i++) {
                this.posts[i] = new double[]{p[i * 2] / 100.0, p[i * 2 + 1] / 100.0};
            }
            this.door = Direction.fromHorizontal(nbt.getInt("door"));
            this.down = nbt.getInt("down");
            this.hold = nbt.contains("hold") ? nbt.getFloat("hold") : HOLDS;
            this.cells.clear();
            for (long l : nbt.getLongArray("cells")) {
                this.cells.add(BlockPos.fromLong(l));
            }
            this.tent = null;
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            int[] p = new int[this.posts.length * 2];
            for (int i = 0; i < this.posts.length; i++) {
                p[i * 2] = (int)Math.round(this.posts[i][0] * 100.0);
                p[i * 2 + 1] = (int)Math.round(this.posts[i][1] * 100.0);
            }
            nbt.putIntArray("posts", p);
            nbt.putInt("door", this.door.getHorizontal());
            nbt.putInt("down", this.down);
            nbt.putFloat("hold", this.hold);
            nbt.putLongArray("cells", this.cells.stream().mapToLong(BlockPos::asLong).toArray());
        }
    }

    /** One that was after somebody who has slipped under a blanket comes and tugs at it. Returns where it goes, or null when there is nothing of the kind. */
    public static Vec3d tugs(Foe foe, PlayerEntity after) {
        FortEntity f = after == null || !hides(after) ? null : over(foe.getWorld(), after.getPos());
        NightRun run = foe.run();
        if (f == null || run == null || foe.squaredDistanceTo(after) > 400.0) {
            return null;
        }
        // near enough when it touches the cloth
        Box near = foe.getBoundingBox().expand(0.9);
        for (BlockPos p : f.cells) {
            if (near.intersects(new Box(p))) {
                if (foe.age % 20 == 0) {
                    f.tug(foe.dread());
                }
                return foe.getPos();
            }
        }
        return after.getPos();
    }
}
