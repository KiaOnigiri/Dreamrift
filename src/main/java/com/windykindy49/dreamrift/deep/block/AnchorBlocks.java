package com.windykindy49.dreamrift.deep.block;

import com.windykindy49.dreamrift.deep.Anchorage;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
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

/** What there is in the Forest of Anchors: thin chains, the dreams they hold, anchors, and the book in which it is written whose dream is on which chain. */
public final class AnchorBlocks {
    private AnchorBlocks() {
    }

    /**
     * A chain as thick as a finger, from an anchor up to somebody's dream. There are tens of thousands of these blocks in an ocean, so three of them that lie one on another are drawn as one: the
     * middle one has the picture of all three. Where a neighbour is missing each is drawn by itself.
     */
    public static class Tether extends Block {
        /** 0 the lowest of three, 1 the middle one, 2 the uppermost, 3 by itself, 4 by itself and the last: a shackle that has come open. */
        public static final IntProperty LINK = IntProperty.of("link", 0, 4);
        public static final int ALONE = 3, OPEN = 4;
        private static final VoxelShape SHAPE = Block.createCuboidShape(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);

        public Tether(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(LINK, ALONE));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LINK);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        private static boolean is(WorldAccess world, BlockPos pos, int link) {
            BlockState s = world.getBlockState(pos);
            return s.getBlock() instanceof Tether && s.get(LINK) == link;
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
            boolean whole = switch (state.get(LINK)) {
                case 0 -> is(world, pos.up(), 1);
                case 1 -> is(world, pos.up(), 2) && is(world, pos.down(), 0);
                case 2 -> is(world, pos.down(), 1);
                default -> true;
            };
            return whole ? state : state.with(LINK, ALONE);
        }
    }

    /**
     * Somebody's dream on its chain: a ball of glass as large as an armchair with a small place in it, lit by itself. Touched, it lets one hear what is going on in there; the first of each kind in a
     * sleep reminds whoever touches it of something of their own.
     */
    public static class Dream extends Block {
        /** A house in the rain, a tree with a swing, a boat, a bed, a lighthouse, a cat on a window sill, a train, a mountain; and one that is the ferrywoman's. */
        public static final int KINDS = 8, HERS = 8;
        public static final IntProperty KIND = IntProperty.of("kind", 0, HERS);
        private static final VoxelShape SHAPE = Block.createCuboidShape(-6.0, 0.0, -6.0, 22.0, 30.0, 22.0);

        public Dream(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(KIND, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(KIND);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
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
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            // which dream one gets is not for one to choose; the same place always has the same
            return this.getDefaultState().with(KIND, (int)Math.floorMod(net.minecraft.util.math.MathHelper.hashCode(ctx.getBlockPos()) >> 7, (long)KINDS));
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand != Hand.MAIN_HAND) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld server) {
                int kind = state.get(KIND);
                world.playSound(null, pos, DeepSounds.DREAMS[kind], SoundCategory.BLOCKS, 1.0F, 1.0F);
                server.spawnParticles(DeepThings.MOTH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 7, 0.05, 0.4, 0.05, 0.0);
                if (player instanceof ServerPlayerEntity diver && Deep.is(world)) {
                    Anchorage.heard(diver, kind);
                }
            }
            return ActionResult.success(world.isClient());
        }

        /** Pale moths go round each of them, as they do round a lamp. */
        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(3) == 0) {
                double a = random.nextDouble() * Math.PI * 2.0;
                double far = 1.15 + random.nextDouble() * 0.5;
                world.addParticle(DeepThings.MOTH, pos.getX() + 0.5 + Math.cos(a) * far, pos.getY() + 0.3 + random.nextDouble() * 1.3, pos.getZ() + 0.5 + Math.sin(a) * far, Math.cos(a) * far, 0.0, Math.sin(a) * far);
            }
        }
    }

    /** An anchor no taller than a man, sunk to its flukes or lying on its side. The one a crab has been carrying about holds nothing yet: whatever dream comes near is tied to it. */
    public static class Anchor extends HorizontalFacingBlock {
        public static final BooleanProperty LIES = BooleanProperty.of("lies"), FREE = BooleanProperty.of("free");
        private static final VoxelShape STANDS = VoxelShapes.union(Block.createCuboidShape(6.5, 0.0, 6.5, 9.5, 16.0, 9.5), Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 5.0, 15.0)),
            FLAT = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 5.0, 15.0);

        public Anchor(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(LIES, false).with(FREE, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, LIES, FREE);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(LIES) ? FLAT : STANDS;
        }

        /** Set down on the ground it stands; set down with one's knees bent it is laid on its side. */
        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite()).with(LIES, ctx.getPlayer() != null && ctx.getPlayer().isSneaking());
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return new ItemStack(this);
        }
    }

    /** The book of the office: whose dream is on which chain. One line of it has been torn out. */
    public static class Ledger extends HorizontalFacingBlock {
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 11.0, 11.0), Block.createCuboidShape(1.0, 11.0, 2.0, 15.0, 15.0, 14.0));

        public Ledger(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand != Hand.MAIN_HAND) {
                return ActionResult.PASS;
            }
            if (player instanceof ServerPlayerEntity reader) {
                world.playSound(null, pos, DeepSounds.LEDGER, SoundCategory.BLOCKS, 0.8F, 0.97F + world.getRandom().nextFloat() * 0.06F);
                com.windykindy49.dreamrift.deep.net.DeepNet.ledger(reader, Anchorage.kept(reader, pos));
            }
            return ActionResult.success(world.isClient());
        }
    }

    /**
     * A telephone on a small round table, alone on the floor of the Silence. It rings for whoever has not yet answered it, and since nothing is heard down there, one only sees it: the receiver trembles.
     * Lifted, it is the one thing in the layer that has a voice.
     */
    public static class Phone extends HorizontalFacingBlock {
        /** 0 at rest, 1 and 2 as it trembles, 3 the receiver is lifted. */
        public static final IntProperty POSE = IntProperty.of("pose", 0, 3);
        public static final int LIFTED = 3;
        /** How long one holds it to one's ear, in ticks. */
        public static int LISTENS = 220;
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(6.0, 0.0, 6.0, 10.0, 10.0, 10.0), Block.createCuboidShape(2.0, 10.0, 2.0, 14.0, 12.0, 14.0), Block.createCuboidShape(4.0, 12.0, 4.0, 12.0, 18.0, 12.0));

        public Phone(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(POSE, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, POSE);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand != Hand.MAIN_HAND) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld server && state.get(POSE) != LIFTED && player instanceof ServerPlayerEntity listener) {
                server.setBlockState(pos, state.with(POSE, LIFTED));
                server.scheduleBlockTick(pos, this, LISTENS);
                com.windykindy49.dreamrift.deep.Stillness.lifted(listener, pos);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (state.get(POSE) == LIFTED) {
                world.setBlockState(pos, state.with(POSE, 0));
                world.playSound(null, pos, DeepSounds.PHONE_DOWN, SoundCategory.BLOCKS, 0.7F, 1.0F);
            }
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return !world.getBlockState(pos.down()).isOf(Blocks.AIR) && world.getBlockState(pos.down()).isSideSolidFullSquare(world, pos.down(), Direction.UP);
        }
    }
}
