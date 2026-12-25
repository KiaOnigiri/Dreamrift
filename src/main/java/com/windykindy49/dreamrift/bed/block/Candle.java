package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.item.BedItems;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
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
 * The stub of a candle, on a button for a saucer. It burns as long as it stands: moths come to it from afar and think of nothing else, and each that flies
 * into the flame takes some of the wax with it. When there is no more wax there is no more candle.
 */
public final class Candle extends Block implements BlockEntityProvider {
    public static final IntProperty WAX = IntProperty.of("wax", 1, 4);
    public static final Block CANDLE = BedBlocks.add("bed_candle", new Candle(BedThings.own(MapColor.PALE_YELLOW, BedSounds.PLASTIC).nonOpaque().noCollision().luminance(s -> 11 + s.get(WAX))));
    public static final BlockEntityType<Flame> FLAME = BedThings.type("bed_candle", Flame::new, CANDLE);
    private static final Map<World, Set<Flame>> BURN = Collections.synchronizedMap(new WeakHashMap<>());

    private Candle(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState().with(WAX, 4));
    }

    static void init() {
        BedBlocks.CUTOUT.add(CANDLE);
    }

    private static Set<Flame> in(World world) {
        return BURN.computeIfAbsent(world, w -> Collections.newSetFromMap(new ConcurrentHashMap<>()));
    }

    /** The nearest one that burns within so many blocks of a place, or null. */
    public static BlockPos near(World world, Vec3d at, double far) {
        BlockPos best = null;
        double q = far * far;
        for (Flame f : in(world)) {
            double d = f.isRemoved() ? Double.MAX_VALUE : flame(f.getPos()).squaredDistanceTo(at);
            if (d < q) {
                q = d;
                best = f.getPos();
            }
        }
        return best;
    }

    /** Where the flame of it is. */
    public static Vec3d flame(BlockPos pos) {
        return new Vec3d(pos.getX() + 0.5, pos.getY() + 0.95, pos.getZ() + 0.5);
    }

    /** Something has flown into it: a quarter of what it was is gone. */
    public static void melts(ServerWorld world, BlockPos pos) {
        BlockState s = world.getBlockState(pos);
        if (!s.isOf(CANDLE)) {
            return;
        }
        Vec3d at = flame(pos);
        world.spawnParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 14, 0.18, 0.2, 0.18, 0.03);
        world.spawnParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.3, at.z, 6, 0.15, 0.2, 0.15, 0.01);
        if (s.get(WAX) > 1) {
            world.setBlockState(pos, s.with(WAX, s.get(WAX) - 1));
        } else {
            world.removeBlock(pos, false);
            world.playSound(null, pos, SoundEvents.BLOCK_CANDLE_EXTINGUISH, SoundCategory.BLOCKS, 1.0F, 0.8F);
        }
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(WAX);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Flame(pos, state);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        int h = 2 + state.get(WAX) * 2;
        return VoxelShapes.union(Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 1.5, 14.0), Block.createCuboidShape(5.0, 1.5, 5.0, 11.0, h, 11.0));
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, WorldAccess world, BlockPos pos, BlockPos fromPos) {
        return direction == Direction.DOWN && !this.canPlaceAt(state, world, pos) ? net.minecraft.block.Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, from, world, pos, fromPos);
    }

    /** An empty hand takes it up again, with what is left of it. */
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand == Hand.OFF_HAND || !player.getStackInHand(hand).isEmpty()) {
            return ActionResult.PASS;
        }
        if (!world.isClient()) {
            world.removeBlock(pos, false);
            BedThings.give(player, of(state.get(WAX)));
            world.playSound(null, pos, BedSounds.PICK, SoundCategory.BLOCKS, 0.7F, 1.0F);
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
        return of(state.get(WAX));
    }

    @Override
    public java.util.List<ItemStack> getDroppedStacks(BlockState state, net.minecraft.loot.context.LootContextParameterSet.Builder builder) {
        return java.util.List.of(of(state.get(WAX)));
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(4) == 0) {
            world.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 0.0, 0.01, 0.0);
        }
        if (random.nextInt(9) == 0) {
            world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BLOCK_CANDLE_AMBIENT, SoundCategory.BLOCKS, 0.8F, 0.9F + random.nextFloat() * 0.2F, false);
        }
    }

    /** One with so much wax. */
    public static ItemStack of(int wax) {
        ItemStack s = new ItemStack(BedItems.CANDLE);
        if (wax < 4) {
            s.getOrCreateNbt().putInt("wax", wax);
        }
        return s;
    }

    public static final class CandleItem extends BlockItem {
        public CandleItem(Settings settings) {
            super(CANDLE, settings);
        }

        static int wax(ItemStack stack) {
            NbtCompound n = stack.getNbt();
            return n == null || !n.contains("wax") ? 4 : Math.max(1, Math.min(4, n.getInt("wax")));
        }

        @Override
        protected BlockState getPlacementState(ItemPlacementContext ctx) {
            BlockState s = super.getPlacementState(ctx);
            return s == null ? null : s.with(WAX, wax(ctx.getStack()));
        }

        @Override
        public boolean isItemBarVisible(ItemStack stack) {
            return wax(stack) < 4;
        }

        @Override
        public int getItemBarStep(ItemStack stack) {
            return Math.round(13.0F * wax(stack) / 4.0F);
        }

        @Override
        public int getItemBarColor(ItemStack stack) {
            return 0xF6E6B4;
        }
    }

    /** That it burns, so that whoever looks for a flame need not look at every spot there is. */
    public static final class Flame extends BlockEntity {
        public Flame(BlockPos pos, BlockState state) {
            super(FLAME, pos, state);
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
    }
}
