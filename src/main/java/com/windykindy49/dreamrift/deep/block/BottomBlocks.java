package com.windykindy49.dreamrift.deep.block;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Post;
import com.windykindy49.dreamrift.deep.vigil.Lullaby;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.SnowBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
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
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** What the last two layers are made of: letters that have lain long, and somebody who sleeps. */
public final class BottomBlocks {
    /** How far from the folded one no phantom comes, in blocks. */
    public static int KEEPS = 48;

    private BottomBlocks() {
    }

    // ---- the white plain
    /** Letters as they have come down, one on another: like snow, but it does not melt. */
    public static class Layer extends SnowBlock {
        public Layer(Settings settings) {
            super(settings);
        }

        @Override
        public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        }
    }

    /** Envelopes for leaves: they stay where they grew, whatever becomes of the trunk. */
    public static class Leaves extends LeavesBlock {
        public Leaves(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(PERSISTENT, true));
        }

        @Override
        public boolean hasRandomTicks(BlockState state) {
            return false;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(40) == 0 && world.getBlockState(pos.down()).isAir()) {
                world.addParticle(DeepThings.SCRAP_MOTE, pos.getX() + random.nextDouble(), pos.getY() - 0.05, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
            }
        }
    }

    /** A letter with something about somebody on it instead of a name. It lies there until it has been given to the right one. */
    public static class Envelope extends HorizontalFacingBlock {
        /** Whom it is for: the girl, the fisherman, the woman, the lamplighter, the postman; and oneself. */
        public static final IntProperty WHO = IntProperty.of("who", 0, 5);
        private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 4.0, 14.0);

        public Envelope(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(WHO, 0).with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(WHO, FACING);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (player instanceof ServerPlayerEntity sp && hand == Hand.MAIN_HAND) {
                Post.pick(sp, pos, state.get(WHO));
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** The box at the halt. When there is something in it the flag is up. */
    public static class Mailbox extends HorizontalFacingBlock {
        public static final BooleanProperty FULL = BooleanProperty.of("full");
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(6.5, 0.0, 6.5, 9.5, 10.0, 9.5), Block.createCuboidShape(3.0, 10.0, 1.0, 13.0, 20.0, 15.0));
        private static final VoxelShape SHAPE_X = VoxelShapes.union(Block.createCuboidShape(6.5, 0.0, 6.5, 9.5, 10.0, 9.5), Block.createCuboidShape(1.0, 10.0, 3.0, 15.0, 20.0, 13.0));

        public Mailbox(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FULL, false).with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FULL, FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(FACING).getAxis() == Direction.Axis.Z ? SHAPE : SHAPE_X;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (player instanceof ServerPlayerEntity sp && hand == Hand.MAIN_HAND) {
                Post.box(sp, pos, state);
            }
            return ActionResult.success(world.isClient());
        }
    }

    // ---- the one who sleeps
    /** His skin: how light it is where it lies, and whether blood or sleeplessness shows through. */
    public static class Skin extends Block {
        public static final IntProperty TONE = IntProperty.of("tone", 0, 7), HUE = IntProperty.of("hue", 0, 2);

        public Skin(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(TONE, 5).with(HUE, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(TONE, HUE);
        }
    }

    public static class Linen extends Block {
        public static final IntProperty TONE = Skin.TONE;

        public Linen(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(TONE, 6));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(TONE);
        }
    }

    public static class Flannel extends Block {
        public static final IntProperty TONE = IntProperty.of("tone", 0, 2);

        public Flannel(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(TONE, 1));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(TONE);
        }
    }

    /** Hair: which way it runs, and how light the lock is there. */
    public static class Hair extends Block {
        public static final IntProperty TONE = IntProperty.of("tone", 0, 6);
        public static final EnumProperty<Direction.Axis> AXIS = Properties.HORIZONTAL_AXIS;

        public Hair(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(TONE, 3).with(AXIS, Direction.Axis.Z));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(TONE, AXIS);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(AXIS, ctx.getHorizontalPlayerFacing().getAxis());
        }
    }

    /** One stitch of the quilt; and what it shows of somebody's world: see Quilt. */
    public static class Stitch extends Block {
        public static final int KINDS = 16;
        public static final IntProperty PATCH = IntProperty.of("patch", 0, KINDS - 1);

        public Stitch(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(PATCH, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(PATCH);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            // whoever sews with it has a patch of each kind, one after another
            return this.getDefaultState().with(PATCH, Math.floorMod(ctx.getBlockPos().getX() + ctx.getBlockPos().getZ() * 5 + ctx.getBlockPos().getY() * 3, KINDS - 1));
        }
    }

    /** What bears one where a lid is drawn: it is not to be seen, and gives way as the lid goes up. */
    public static class Bears extends Block {
        public Bears(Settings settings) {
            super(settings);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.INVISIBLE;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.fullCube();
        }

        @Override
        public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
            return true;
        }

        @Override
        public float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
            return 1.0F;
        }
    }

    // ---- the bells of the lullaby
    /** One of seven: each has the sign of a layer on it and a note of its own. Whoever strikes it, with a hand or with anything that flies, makes it sound. */
    public static class LullabyBell extends Block implements BlockEntityProvider {
        public static final IntProperty SIGN = IntProperty.of("sign", 0, 6);
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(0.0, 0.0, 6.0, 16.0, 1.0, 10.0), Block.createCuboidShape(2.0, 2.0, 2.0, 14.0, 17.0, 14.0), Block.createCuboidShape(0.0, 1.0, 7.0, 16.0, 19.0, 9.0));

        public LullabyBell(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(SIGN, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(SIGN);
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Rung(pos, state);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
            return type == DeepThings.RUNG ? (BlockEntityTicker<T>)(BlockEntityTicker<Rung>)Rung::tick : null;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(SIGN, Math.floorMod(ctx.getBlockPos().getX() + ctx.getBlockPos().getZ(), 7));
        }

        public static void ring(World world, BlockPos pos, BlockState state, PlayerEntity by) {
            if (world.isClient() || world.getBlockEntity(pos) instanceof Rung r && world.getTime() - r.at < 8L) {
                return;
            }
            world.addSyncedBlockEvent(pos, state.getBlock(), 1, 0);
            if (world.getBlockEntity(pos) instanceof Rung r) {
                r.at = world.getTime();
            }
            // the seven notes of the tune one has heard all the way down, told by how much faster the one sound is played
            world.playSound(null, pos, DeepSounds.LULLABY_BELL, SoundCategory.RECORDS, 1.6F, Lullaby.PITCH[state.get(SIGN)]);
            if (by instanceof ServerPlayerEntity player && Deep.is(world)) {
                Lullaby.rung((ServerWorld)world, player, pos, state.get(SIGN));
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand != Hand.MAIN_HAND) {
                return ActionResult.PASS;
            }
            ring(world, pos, state, player);
            return ActionResult.success(world.isClient());
        }

        @Override
        public void onBlockBreakStart(BlockState state, World world, BlockPos pos, PlayerEntity player) {
            ring(world, pos, state, player);
        }

        @Override
        public void onProjectileHit(World world, BlockState state, BlockHitResult hit, ProjectileEntity projectile) {
            ring(world, hit.getBlockPos(), state, projectile.getOwner() instanceof PlayerEntity p ? p : null);
        }

        @Override
        public boolean onSyncedBlockEvent(BlockState state, World world, BlockPos pos, int type, int data) {
            if (type == 1 && world.getBlockEntity(pos) instanceof Rung r) {
                r.swing = 1.0F;
                r.age = 0;
            }
            return type == 1;
        }
    }

    /** How such a bell swings. */
    public static class Rung extends BlockEntity {
        public float swing;
        public int age;
        long at;

        public Rung(BlockPos pos, BlockState state) {
            super(DeepThings.RUNG, pos, state);
        }

        static void tick(World world, BlockPos pos, BlockState state, Rung r) {
            r.age++;
            r.swing = Math.max(0.0F, r.swing * 0.955F - 0.002F);
        }
    }

    // ---- a trophy
    /** The sleepless one, folded: she hangs on a wall as moths do by day, and where she hangs nobody is troubled by those who come for the sleepless. */
    public static class Folded extends HorizontalFacingBlock {
        /** Whether it is she whom somebody has given to their dream. There she stays: whoever takes her down has nothing in the hand, or she could be had out of it every night. */
        public static final BooleanProperty DREAMT = BooleanProperty.of("dreamt");
        private static final VoxelShape N = Block.createCuboidShape(0.0, 0.0, 11.0, 16.0, 16.0, 16.0), S = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 16.0, 5.0), W = Block.createCuboidShape(11.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            E = Block.createCuboidShape(0.0, 0.0, 0.0, 5.0, 16.0, 16.0);
        /** Whether she hangs near enough to that spot. Asked once in a minute or two for each player: only those parts of the world are looked through in which she can be at all. */
        public static boolean keeps(ServerWorld world, BlockPos near) {
            for (int cx = near.getX() - KEEPS >> 4; cx <= near.getX() + KEEPS >> 4; cx++) {
                for (int cz = near.getZ() - KEEPS >> 4; cz <= near.getZ() + KEEPS >> 4; cz++) {
                    net.minecraft.world.chunk.WorldChunk chunk = world.getChunkManager().getWorldChunk(cx, cz);
                    if (chunk == null) {
                        continue;
                    }
                    for (int i = 0; i < chunk.getSectionArray().length; i++) {
                        net.minecraft.world.chunk.ChunkSection part = chunk.getSectionArray()[i];
                        if (part.isEmpty() || !part.hasAny(s -> s.isOf(DeepThings.FOLDED))) {
                            continue;
                        }
                        int by = chunk.sectionIndexToCoord(i) << 4;
                        for (int k = 0; k < 4096; k++) {
                            if (part.getBlockState(k & 15, k >> 8, k >> 4 & 15).isOf(DeepThings.FOLDED) && near.isWithinDistance(new BlockPos((cx << 4) + (k & 15), by + (k >> 8), (cz << 4) + (k >> 4 & 15)), KEEPS)) {
                                return true;
                            }
                        }
                    }
                }
            }
            return false;
        }

        public Folded(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(DREAMT, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, DREAMT);
        }

        @Override
        public java.util.List<net.minecraft.item.ItemStack> getDroppedStacks(BlockState state, net.minecraft.loot.context.LootContextParameterSet.Builder builder) {
            return state.get(DREAMT) ? java.util.List.of() : super.getDroppedStacks(state, builder);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            Direction side = ctx.getSide().getAxis().isHorizontal() ? ctx.getSide() : ctx.getHorizontalPlayerFacing().getOpposite();
            return this.getDefaultState().with(FACING, side);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return switch (state.get(FACING)) {
                case SOUTH -> S;
                case WEST -> W;
                case EAST -> E;
                default -> N;
            };
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }
    }
}
