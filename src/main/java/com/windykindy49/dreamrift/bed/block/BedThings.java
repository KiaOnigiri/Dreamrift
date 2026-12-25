package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Gifts;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.item.Mending;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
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
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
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
import net.minecraft.world.WorldView;

/** The blocks of the chapter that do something: what stands in the room for everybody, and what one builds there oneself. */
public final class BedThings {
    // ---------------------------------------------------------------- what is there from the start
    /** One of the three hollows in the shoe box: what is laid there lies under one's bed in the morning. */
    public static final Block SHOEBOX = BedBlocks.add("bed_shoebox", new Nest(BedBlocks.room(MapColor.OFF_WHITE, BedSounds.CARD).nonOpaque()));
    public static final Block MUSIC_BOX = BedBlocks.add("bed_music_box", new MusicBox(BedBlocks.room(MapColor.DARK_RED, BedSounds.BOARD).nonOpaque()));
    public static final Block PINCUSHION = BedBlocks.add("bed_pincushion", new Pincushion(BedBlocks.room(MapColor.RED, BedSounds.WOOL).nonOpaque()));
    public static final Block CLOCK = BedBlocks.add("bed_clock", new Clock(BedBlocks.room(MapColor.OFF_WHITE, BedSounds.TIN).nonOpaque().noCollision()));
    public static final Block BUCKET = BedBlocks.add("bed_bucket", new Bucket(BedBlocks.room(MapColor.BLUE, BedSounds.PLASTIC).nonOpaque()));

    // ---------------------------------------------------------------- what one builds with
    public static final Block DOMINO = BedBlocks.add("bed_domino", new Domino(own(MapColor.BLACK, BedSounds.BOARD).nonOpaque()));
    public static final Block BOOK_PILE = BedBlocks.add("bed_book_pile", new Block(own(MapColor.RED, BedSounds.CARD).nonOpaque()));
    public static final Block CALTROPS = BedBlocks.add("bed_caltrops", new Caltrops(own(MapColor.YELLOW, BedSounds.PLASTIC).nonOpaque().noCollision()));
    public static final Block GARLAND = BedBlocks.add("bed_garland", new Garland(own(MapColor.GOLD, BlockSoundGroup.GLASS).nonOpaque().noCollision().luminance(s -> 14)));
    public static final Block SPOOL_TABLE = BedBlocks.add("bed_spool_table", new Holder(own(MapColor.OAK_TAN, BedSounds.BOARD).nonOpaque()));
    public static final Block MATCHBOX_BED = BedBlocks.add("bed_matchbox_bed", new Matchbox(own(MapColor.YELLOW, BedSounds.CARD).nonOpaque()));
    public static final Block PENCIL_CASE = BedBlocks.add("bed_pencil_case", new PencilCase(own(MapColor.LIGHT_BLUE, BedSounds.TIN).nonOpaque()));

    public static final BlockEntityType<HolderEntity> HOLDER = type("bed_holder", HolderEntity::new, SHOEBOX, SPOOL_TABLE);
    public static final BlockEntityType<MusicBoxEntity> MUSIC = type("bed_music_box", MusicBoxEntity::new, MUSIC_BOX);
    public static final BlockEntityType<PincushionEntity> MENDER = type("bed_pincushion", PincushionEntity::new, PINCUSHION);
    public static final BlockEntityType<ClockEntity> HANDS = type("bed_clock", ClockEntity::new, CLOCK);
    public static final BlockEntityType<PencilCaseEntity> CASE = type("bed_pencil_case", PencilCaseEntity::new, PENCIL_CASE);

    private BedThings() {
    }

    static void init() {
        BedBlocks.CUTOUT.addAll(List.of(CALTROPS, GARLAND, BOOK_PILE, MATCHBOX_BED, PINCUSHION, BUCKET));
        Fort.init();
        Candle.init();
        Switches.init();
        StarLamp.init();
        Bricks.init();
    }

    /** What one has set down oneself, and takes up again at a touch. */
    static FabricBlockSettings own(MapColor color, BlockSoundGroup sounds) {
        return FabricBlockSettings.create().mapColor(color).strength(0.05F, 1.0F).sounds(sounds).allowsSpawning((s, w, p, t) -> false).solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false);
    }

    static <T extends BlockEntity> BlockEntityType<T> type(String name, FabricBlockEntityTypeBuilder.Factory<T> make, Block... blocks) {
        return Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id(name), FabricBlockEntityTypeBuilder.create(make, blocks).build());
    }

    /** A block entity that tells the client all it knows. */
    abstract static class Told extends BlockEntity {
        Told(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        void tell() {
            this.markDirty();
            if (this.world instanceof ServerWorld sw) {
                sw.getChunkManager().markForUpdate(this.pos);
            }
        }

        @Override
        public BlockEntityUpdateS2CPacket toUpdatePacket() {
            return BlockEntityUpdateS2CPacket.create(this);
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            return this.createNbt();
        }
    }

    /** Turned to one of the four sides. */
    abstract static class Turned extends Block {
        Turned(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(Mats.FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Mats.FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return Mats.facing(this, ctx);
        }

        @Override
        public BlockState rotate(BlockState state, net.minecraft.util.BlockRotation rotation) {
            return state.with(Mats.FACING, rotation.rotate(state.get(Mats.FACING)));
        }

        @Override
        public BlockState mirror(BlockState state, net.minecraft.util.BlockMirror mirror) {
            return state.rotate(mirror.getRotation(state.get(Mats.FACING)));
        }
    }

    static VoxelShape turned(BlockState state, VoxelShape alongX, VoxelShape alongZ) {
        return state.get(Mats.FACING).getAxis() == Direction.Axis.Z ? alongX : alongZ;
    }

    // ---------------------------------------------------------------- a place for one thing
    /** Something one thing can be laid on, to be seen: a table made of a spool, and a hollow of the shoe box. */
    static class Holder extends Block implements BlockEntityProvider {
        private static final VoxelShape TABLE = VoxelShapes.union(Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 2.0, 15.0), Block.createCuboidShape(4.0, 2.0, 4.0, 12.0, 11.0, 12.0), Block.createCuboidShape(0.0, 11.0, 0.0, 16.0, 13.0, 16.0));

        Holder(Settings settings) {
            super(settings);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new HolderEntity(pos, state);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return TABLE;
        }

        boolean takes(World world, BlockPos pos, PlayerEntity player, ItemStack stack) {
            return true;
        }

        int most() {
            return 1;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!(world.getBlockEntity(pos) instanceof HolderEntity be)) {
                return ActionResult.PASS;
            }
            ItemStack held = player.getStackInHand(hand);
            if (be.stack.isEmpty()) {
                if (held.isEmpty()) {
                    return ActionResult.PASS;
                }
                if (world.isClient()) {
                    return ActionResult.SUCCESS;
                }
                if (!this.takes(world, pos, player, held)) {
                    return ActionResult.FAIL;
                }
                be.stack = held.split(this.most());
                be.by = player.getUuid();
                be.turn = -player.getYaw();
                be.tell();
                world.playSound(null, pos, BedSounds.PUT, SoundCategory.BLOCKS, 0.7F, 0.9F + world.random.nextFloat() * 0.2F);
                return ActionResult.SUCCESS;
            }
            if (hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                ItemStack out = be.stack;
                be.stack = ItemStack.EMPTY;
                be.tell();
                give(player, out);
                world.playSound(null, pos, BedSounds.PICK, SoundCategory.BLOCKS, 0.7F, 0.9F + world.random.nextFloat() * 0.2F);
            }
            return ActionResult.SUCCESS;
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
            if (!state.isOf(newState.getBlock()) && world.getBlockEntity(pos) instanceof HolderEntity be) {
                ItemScatterer.spawn(world, pos.getX(), pos.getY(), pos.getZ(), be.stack);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }

    public static void give(PlayerEntity player, ItemStack stack) {
        // (of a stack that is put into pockets nothing is left; who gives may still want to know what it was)
        ItemStack s = stack.copy();
        if (!s.isEmpty() && !player.getInventory().insertStack(s)) {
            player.dropItem(s, false);
        }
    }

    static final class Nest extends Holder {
        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 5.0, 16.0);

        Nest(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        int most() {
            return 64;
        }

        @Override
        boolean takes(World world, BlockPos pos, PlayerEntity player, ItemStack stack) {
            return player instanceof ServerPlayerEntity sp && Gifts.mayLay(sp, stack);
        }
    }

    public static final class HolderEntity extends Told {
        public ItemStack stack = ItemStack.EMPTY;
        public UUID by;
        public float turn;

        public HolderEntity(BlockPos pos, BlockState state) {
            super(HOLDER, pos, state);
        }

        /** Takes what lies here, if it is this one's. */
        public ItemStack take(UUID whose) {
            if (this.stack.isEmpty() || this.by != null && !this.by.equals(whose)) {
                return ItemStack.EMPTY;
            }
            ItemStack out = this.stack;
            this.stack = ItemStack.EMPTY;
            this.tell();
            return out;
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            this.stack = ItemStack.fromNbt(nbt.getCompound("item"));
            this.by = nbt.containsUuid("by") ? nbt.getUuid("by") : null;
            this.turn = nbt.getFloat("turn");
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            nbt.put("item", this.stack.writeNbt(new NbtCompound()));
            if (this.by != null) {
                nbt.putUuid("by", this.by);
            }
            nbt.putFloat("turn", this.turn);
        }
    }

    // ---------------------------------------------------------------- the music box
    /** Wound by its key; while it plays the child sleeps the easier. A winding is a tune, and it holds three. */
    public static int TUNE = 480;
    public static final int TUNES = 3;

    static final class MusicBox extends Turned implements BlockEntityProvider {
        private static final VoxelShape X = Block.createCuboidShape(-10.0, 0.0, -4.0, 26.0, 16.0, 20.0), Z = Block.createCuboidShape(-4.0, 0.0, -10.0, 20.0, 16.0, 26.0);

        MusicBox(Settings settings) {
            super(settings);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new MusicBoxEntity(pos, state);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.INVISIBLE;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return turned(state, X, Z);
        }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return type == MUSIC ? (w, p, s, be) -> ((MusicBoxEntity)be).tick() : null;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient() && world.getBlockEntity(pos) instanceof MusicBoxEntity be) {
                be.wind(player);
            }
            return ActionResult.SUCCESS;
        }
    }

    public static final class MusicBoxEntity extends Told {
        /** How long it plays yet, and how long its key has been let alone. */
        public int wound, still;
        private int next;
        /** For the client: how far the key and the dancer have turned. */
        public float key, dance, keyWas, danceWas;
        /** For the client: when one was last heard to play. Nothing else plays then. */
        public static long heard = -1000L;

        public MusicBoxEntity(BlockPos pos, BlockState state) {
            super(MUSIC, pos, state);
        }

        void wind(PlayerEntity player) {
            int most = TUNE * TUNES;
            if (this.wound >= most) {
                return;
            }
            this.wound = Math.min(most, this.wound + Math.max(1, TUNE / 8));
            this.still = 0;
            this.world.playSound(null, this.pos, BedSounds.WIND_UP, SoundCategory.BLOCKS, 0.8F, 0.85F + this.wound / (float)most * 0.4F);
            this.tell();
            if (player instanceof ServerPlayerEntity sp) {
                BedLearn.learn(sp, "bed_child");
            }
        }

        public boolean plays() {
            return this.wound > 0 && this.still > 12;
        }

        void tick() {
            this.still++;
            if (this.world.isClient()) {
                this.keyWas = this.key;
                this.danceWas = this.dance;
                if (this.plays()) {
                    heard = this.world.getTime();
                    this.key -= 3.0F;
                    this.dance += 5.0F;
                    this.wound--;
                } else if (this.still < 6) {
                    this.key += 22.0F;
                }
                return;
            }
            if (!this.plays()) {
                this.next = 0;
                return;
            }
            if (this.next-- <= 0) {
                NightRun run = Rooms.is(this.world) ? Rooms.run(Rooms.plotAt(this.pos.getX())) : null;
                // the more afraid the child, the fainter it is heard, and at last it is out of tune
                float fear = run == null ? 0.0F : run.fear() / 100.0F;
                this.world.playSound(null, this.pos, fear > 0.55F ? BedSounds.LULLABY_SOUR : BedSounds.LULLABY, SoundCategory.RECORDS, 1.6F - 1.15F * fear, 1.0F);
                this.next = 480;
            }
            if (--this.wound % 40 == 0) {
                this.markDirty();
            }
            if (this.wound == 0) {
                this.tell();
            }
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            this.wound = nbt.getInt("wound");
            this.still = nbt.getInt("still");
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            nbt.putInt("wound", this.wound);
            nbt.putInt("still", this.still);
        }
    }

    // ---------------------------------------------------------------- the pincushion: broken toys are mended on it
    static final class Pincushion extends Block implements BlockEntityProvider {
        private static final VoxelShape SHAPE = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 9.0, 15.0);

        Pincushion(Settings settings) {
            super(settings);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new PincushionEntity(pos, state);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand == Hand.OFF_HAND || !(world.getBlockEntity(pos) instanceof PincushionEntity be)) {
                return ActionResult.PASS;
            }
            ItemStack held = player.getStackInHand(hand);
            Mending on = be.on();
            if (on == null) {
                if (Mending.of(held) == null) {
                    return ActionResult.PASS;
                }
                if (!world.isClient()) {
                    be.toy = held.split(1);
                    be.given = new int[Mending.of(be.toy).parts().size()];
                    be.tell();
                    world.playSound(null, pos, BedSounds.PUT, SoundCategory.BLOCKS, 0.8F, 1.0F);
                }
                return ActionResult.SUCCESS;
            }
            if (!world.isClient()) {
                be.mend(player, held);
            }
            return ActionResult.SUCCESS;
        }
    }

    public static final class PincushionEntity extends Told {
        public ItemStack toy = ItemStack.EMPTY;
        /** How many of each part it needs have been given. */
        public int[] given = {};

        public PincushionEntity(BlockPos pos, BlockState state) {
            super(MENDER, pos, state);
        }

        public Mending on() {
            return Mending.of(this.toy);
        }

        void mend(PlayerEntity player, ItemStack held) {
            Mending m = this.on();
            if (this.given.length != m.parts().size()) {
                this.given = new int[m.parts().size()];
            }
            boolean used = false;
            // with a part in hand that part is sewn in; with an empty hand all that is in one's pockets and is needed; else the toy is taken back
            for (int i = 0; i < m.parts().size(); i++) {
                ItemStack part = m.parts().get(i);
                int need = part.getCount() - this.given[i];
                if (need <= 0) {
                    continue;
                }
                if (held.isOf(part.getItem())) {
                    int n = Math.min(need, held.getCount());
                    held.decrement(player.getAbilities().creativeMode ? 0 : n);
                    this.given[i] += n;
                    used = true;
                } else if (held.isEmpty()) {
                    for (int s = 0; s < player.getInventory().size() && need > 0; s++) {
                        ItemStack in = player.getInventory().getStack(s);
                        if (in.isOf(part.getItem())) {
                            int n = Math.min(need, in.getCount());
                            in.decrement(n);
                            this.given[i] += n;
                            need -= n;
                            used = true;
                        }
                    }
                }
            }
            boolean whole = true;
            for (int i = 0; i < m.parts().size(); i++) {
                whole &= this.given[i] >= m.parts().get(i).getCount();
            }
            if (whole) {
                ItemStack done = m.result().copy();
                this.toy = ItemStack.EMPTY;
                this.given = new int[0];
                give(player, done);
                this.world.playSound(null, this.pos, BedSounds.MENDED, SoundCategory.BLOCKS, 1.0F, 1.0F);
                if (this.world instanceof ServerWorld sw) {
                    sw.spawnParticles(net.minecraft.particle.ParticleTypes.WAX_ON, this.pos.getX() + 0.5, this.pos.getY() + 0.9, this.pos.getZ() + 0.5, 14, 0.4, 0.3, 0.4, 0.0);
                }
                if (player instanceof ServerPlayerEntity sp) {
                    BedLearn.mended(sp, m.result());
                }
            } else if (used) {
                this.world.playSound(null, this.pos, BedSounds.MEND, SoundCategory.BLOCKS, 0.9F, 0.9F + this.world.random.nextFloat() * 0.2F);
            } else if (held.isEmpty()) {
                // nothing to mend it with: it is taken back, and the parts with it
                give(player, this.toy);
                for (int i = 0; i < m.parts().size(); i++) {
                    if (this.given[i] > 0) {
                        give(player, m.parts().get(i).copyWithCount(this.given[i]));
                    }
                }
                this.toy = ItemStack.EMPTY;
                this.given = new int[0];
                this.world.playSound(null, this.pos, BedSounds.PICK, SoundCategory.BLOCKS, 0.8F, 1.0F);
            }
            this.tell();
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            this.toy = ItemStack.fromNbt(nbt.getCompound("toy"));
            this.given = nbt.getIntArray("given");
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            nbt.put("toy", this.toy.writeNbt(new NbtCompound()));
            nbt.putIntArray("given", this.given);
        }
    }

    // ---------------------------------------------------------------- the clock of the town
    /** The middle of the clock's face. The hand is drawn on the client, by how much of the evening or of the dark has gone. */
    static final class Clock extends Turned implements BlockEntityProvider {
        Clock(Settings settings) {
            super(settings);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new ClockEntity(pos, state);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.INVISIBLE;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }
    }

    public static final class ClockEntity extends BlockEntity {
        public ClockEntity(BlockPos pos, BlockState state) {
            super(HANDS, pos, state);
        }
    }

    // ---------------------------------------------------------------- the bucket of bricks
    /** How many handfuls of bricks can be taken from the bucket in a night. */
    public static int HANDFULS = 12;

    static final class Bucket extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(-10.0, 0.0, -10.0, 26.0, 16.0, 26.0);

        Bucket(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (world.isClient()) {
                return ActionResult.SUCCESS;
            }
            NightRun run = Rooms.is(world) ? Rooms.run(Rooms.plotAt(pos.getX())) : null;
            if (run != null) {
                NbtCompound r = run.record();
                if (r.getInt("bucket_night") != run.count()) {
                    r.putInt("bucket_night", run.count());
                    r.putInt("bucket", 0);
                }
                if (r.getInt("bucket") >= HANDFULS) {
                    player.sendMessage(Text.translatable("message.dreamrift.bed.bucket_empty"), true);
                    return ActionResult.CONSUME;
                }
                r.putInt("bucket", r.getInt("bucket") + 1);
            }
            give(player, Bricks.handful(world.random));
            world.playSound(null, pos, BedSounds.BRICK_OFF, SoundCategory.BLOCKS, 1.0F, 0.8F + world.random.nextFloat() * 0.3F);
            if (player instanceof ServerPlayerEntity sp) {
                BedLearn.learn(sp, "bed_bricks");
            }
            return ActionResult.CONSUME;
        }
    }

    // ---------------------------------------------------------------- dominoes
    static final class Domino extends Turned {
        static final BooleanProperty FALLEN = BooleanProperty.of("fallen");
        private static final VoxelShape UP_X = Block.createCuboidShape(4.0, 0.0, 6.0, 12.0, 16.0, 10.0), UP_Z = Block.createCuboidShape(6.0, 0.0, 4.0, 10.0, 16.0, 12.0),
            DOWN_X = Block.createCuboidShape(4.0, 0.0, 0.0, 12.0, 4.0, 16.0), DOWN_Z = Block.createCuboidShape(0.0, 0.0, 4.0, 16.0, 4.0, 12.0);

        Domino(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(FALLEN, false).with(Mats.PIPS, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Mats.FACING, FALLEN, Mats.PIPS);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return Mats.facing(this, ctx).with(Mats.PIPS, ctx.getWorld().random.nextInt(7));
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(FALLEN) ? turned(state, DOWN_X, DOWN_Z) : turned(state, UP_X, UP_Z);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(FALLEN) ? turned(state, DOWN_X, DOWN_Z) : VoxelShapes.empty();
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, net.minecraft.world.WorldAccess world, BlockPos pos, BlockPos fromPos) {
            return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
        }

        /** Whoever walks into one pushes it over, away from them, and it the next. */
        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (world.isClient() || state.get(FALLEN) || !(entity instanceof LivingEntity)) {
                return;
            }
            Direction along = state.get(Mats.FACING);
            double push = (pos.getX() + 0.5 - entity.getX()) * along.getOffsetX() + (pos.getZ() + 0.5 - entity.getZ()) * along.getOffsetZ();
            this.fall(world, pos, state.with(Mats.FACING, push >= 0.0 ? along : along.getOpposite()));
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!player.getStackInHand(hand).isEmpty() || hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                if (state.get(FALLEN)) {
                    // set up again
                    world.setBlockState(pos, state.with(FALLEN, false));
                    world.playSound(null, pos, BedSounds.DOMINO, SoundCategory.BLOCKS, 0.5F, 1.3F);
                } else {
                    Direction look = player.getHorizontalFacing();
                    this.fall(world, pos, look.getAxis() == state.get(Mats.FACING).getAxis() ? state.with(Mats.FACING, look) : state);
                }
            }
            return ActionResult.SUCCESS;
        }

        private void fall(World world, BlockPos pos, BlockState state) {
            world.setBlockState(pos, state.with(FALLEN, true));
            world.playSound(null, pos, BedSounds.DOMINO, SoundCategory.BLOCKS, 0.8F, 0.85F + world.random.nextFloat() * 0.3F);
            world.scheduleBlockTick(pos, this, 3);
            Direction to = state.get(Mats.FACING);
            Box reach = new Box(pos).stretch(to.getOffsetX() * 1.2, 0.4, to.getOffsetZ() * 1.2);
            for (Foe foe : world.getEntitiesByClass(Foe.class, reach, LivingEntity::isAlive)) {
                foe.damage(world.getDamageSources().generic(), DOMINO_HURTS);
                foe.addVelocity(to.getOffsetX() * 0.5, 0.25, to.getOffsetZ() * 0.5);
            }
        }

        /** The one that has fallen has reached the next: the one before it, or, where the row bends, one of those beside that. */
        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            Direction to = state.get(Mats.FACING);
            BlockPos next = pos.offset(to);
            for (BlockPos p : new BlockPos[]{next, next.offset(to.rotateYClockwise()), next.offset(to.rotateYCounterclockwise())}) {
                BlockState s = world.getBlockState(p);
                if (s.isOf(this) && !s.get(FALLEN)) {
                    Direction way = s.get(Mats.FACING);
                    this.fall(world, p, s.with(Mats.FACING, way.getAxis() == to.getAxis() ? to : p.equals(next) ? way : p.equals(next.offset(way)) ? way : way.getOpposite()));
                }
            }
        }
    }

    /** How hard a falling domino hits what it falls on, in half hearts. */
    public static float DOMINO_HURTS = 5.0F;

    // ---------------------------------------------------------------- bricks underfoot
    /** What everybody knows who ever crossed a child's room barefoot in the dark. */
    static final class Caltrops extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 3.0, 15.0);

        Caltrops(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, net.minecraft.world.WorldAccess world, BlockPos pos, BlockPos fromPos) {
            return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (!(entity instanceof LivingEntity living) || entity.isSneaking() && entity instanceof PlayerEntity || entity.getY() > pos.getY() + 0.3) {
                return;
            }
            entity.slowMovement(state, new net.minecraft.util.math.Vec3d(0.6, 1.0, 0.6));
            if (!world.isClient() && living.getVelocity().horizontalLengthSquared() + living.getPos().squaredDistanceTo(living.lastRenderX, living.lastRenderY, living.lastRenderZ) > 0.0004 && world.getTime() % 10 == 0) {
                living.damage(world.getDamageSources().generic(), entity instanceof PlayerEntity ? 1.0F : CALTROPS_HURT);
                world.playSound(null, pos, BedSounds.BRICK_ON, SoundCategory.BLOCKS, 0.5F, 1.5F);
            }
        }
    }

    /** How hard scattered bricks hurt what walks over them in the dark, in half hearts, twice a second. */
    public static float CALTROPS_HURT = 2.0F;

    // ---------------------------------------------------------------- a garland
    static final class Garland extends Turned {
        private static final java.util.Map<Direction, VoxelShape> SHAPES = java.util.Map.of(Direction.NORTH, Block.createCuboidShape(0.0, 8.0, 12.0, 16.0, 16.0, 16.0), Direction.SOUTH, Block.createCuboidShape(0.0, 8.0, 0.0, 16.0, 16.0, 4.0),
            Direction.WEST, Block.createCuboidShape(12.0, 8.0, 0.0, 16.0, 16.0, 16.0), Direction.EAST, Block.createCuboidShape(0.0, 8.0, 0.0, 4.0, 16.0, 16.0));

        Garland(Settings settings) {
            super(settings);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            Direction side = ctx.getSide();
            return this.getDefaultState().with(Mats.FACING, side.getAxis().isHorizontal() ? side : ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.get(state.get(Mats.FACING));
        }
    }

    // ---------------------------------------------------------------- the bed of a matchbox
    static final class Matchbox extends Turned {
        private static final VoxelShape X = Block.createCuboidShape(2.0, 0.0, -8.0, 14.0, 7.0, 24.0), Z = Block.createCuboidShape(-8.0, 0.0, 2.0, 24.0, 7.0, 14.0);

        Matchbox(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return turned(state, X, Z);
        }

        /** Lying in it one does not notice how the evening goes: when everybody in the room has lain down, it has gone. */
        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient() && player instanceof ServerPlayerEntity sp && Rooms.is(world) && Rooms.run(player) != null) {
                Rooms.run(player).rest(sp, pos);
            }
            return ActionResult.SUCCESS;
        }
    }

    // ---------------------------------------------------------------- the pencil case
    static final class PencilCase extends Turned implements BlockEntityProvider {
        private static final VoxelShape X = Block.createCuboidShape(0.0, 0.0, 3.0, 16.0, 9.0, 13.0), Z = Block.createCuboidShape(3.0, 0.0, 0.0, 13.0, 9.0, 16.0);

        PencilCase(Settings settings) {
            super(settings);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new PencilCaseEntity(pos, state);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return turned(state, X, Z);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && world.getBlockEntity(pos) instanceof PencilCaseEntity be) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(id, inv, be.in), Text.translatable("block.dreamrift.bed_pencil_case")));
                world.playSound(null, pos, BedSounds.PICK, SoundCategory.BLOCKS, 0.7F, 0.7F);
            }
            return ActionResult.SUCCESS;
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
            if (!state.isOf(newState.getBlock()) && world.getBlockEntity(pos) instanceof PencilCaseEntity be) {
                ItemScatterer.spawn(world, pos, be.in);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }

    public static final class PencilCaseEntity extends BlockEntity {
        final SimpleInventory in = new SimpleInventory(27) {
            @Override
            public void markDirty() {
                super.markDirty();
                PencilCaseEntity.this.markDirty();
            }

            @Override
            public boolean canPlayerUse(PlayerEntity player) {
                return !PencilCaseEntity.this.isRemoved() && player.squaredDistanceTo(PencilCaseEntity.this.pos.toCenterPos()) < 64.0;
            }
        };

        public PencilCaseEntity(BlockPos pos, BlockState state) {
            super(CASE, pos, state);
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            DefaultedList<ItemStack> all = DefaultedList.ofSize(27, ItemStack.EMPTY);
            Inventories.readNbt(nbt, all);
            for (int i = 0; i < 27; i++) {
                this.in.stacks.set(i, all.get(i));
            }
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            Inventories.writeNbt(nbt, this.in.stacks);
        }
    }
}
