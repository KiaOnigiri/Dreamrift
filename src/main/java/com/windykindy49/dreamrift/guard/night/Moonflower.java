package com.windykindy49.dreamrift.guard.night;

import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.quiet.Firm;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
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
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldEvents;
import net.minecraft.world.WorldView;

/**
 * The moonflower. It grows out of a bulb in four stages, by night and under the sky only, and stands two blocks high; by day its bud hangs, at dusk it opens and turns after the moon. What it does when
 * it is open, and whom it shoots at, is {@link MoonflowerEntity}'s business; the head is drawn by the game, and here are only its stalk and its leaves.
 */
public class Moonflower extends BlockWithEntity {
    public static final EnumProperty<DoubleBlockHalf> HALF = Properties.DOUBLE_BLOCK_HALF;
    /** A sprout, a young one, one with a green bud, and one that flowers. The first two are one block high. */
    public static final IntProperty AGE = Properties.AGE_3;
    /** How far it is open, of the upper half: 0 it is shut, 4 it is open, 5 it is open and has been watered. */
    public static final IntProperty OPEN = IntProperty.of("open", 0, 5);
    /** Whether it stands in a tub. */
    public static final BooleanProperty TUB = BooleanProperty.of("tub");
    public static final int GROWN = 3, WIDE = 4;
    /** A young one grows a stage once in so many looks of the night at it (a look comes about once a minute). */
    public static int GROWS_ONE_IN = 4;
    private static final int[] LIGHT = {0, 3, 6, 9, 12, 15};
    private static final VoxelShape STALK = createCuboidShape(4.0, 0.0, 4.0, 12.0, 16.0, 12.0), HEAD = createCuboidShape(3.0, 0.0, 3.0, 13.0, 13.0, 13.0), SPROUT = createCuboidShape(5.0, 0.0, 5.0, 11.0, 7.0, 11.0),
        YOUNG = createCuboidShape(4.0, 0.0, 4.0, 12.0, 14.0, 12.0);

    public Moonflower(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(HALF, DoubleBlockHalf.LOWER).with(AGE, 0).with(OPEN, 0).with(TUB, false));
    }

    static int light(BlockState state) {
        return state.get(HALF) == DoubleBlockHalf.UPPER ? LIGHT[state.get(OPEN)] : 0;
    }

    /** Whether this is the head of one that is open: moths come to it, and a lantern gathers pollen by it. */
    public static boolean blooms(BlockState state) {
        return state.getBlock() instanceof Moonflower && state.get(HALF) == DoubleBlockHalf.UPPER && state.get(OPEN) >= WIDE;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(HALF, AGE, OPEN, TUB);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return state.get(HALF) == DoubleBlockHalf.LOWER ? new MoonflowerEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return state.get(HALF) == DoubleBlockHalf.UPPER || state.get(AGE) < GROWN ? null : checkType(type, NightGuards.MOONFLOWER_ENTITY, world.isClient() ? MoonflowerEntity::seen : MoonflowerEntity::tick);
    }

    // ---- where it stands
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        if (state.get(HALF) == DoubleBlockHalf.UPPER) {
            return HEAD;
        }
        VoxelShape s = state.get(AGE) == 0 ? SPROUT : state.get(AGE) == 1 ? YOUNG : STALK;
        return state.get(TUB) ? VoxelShapes.union(MoonTub.SHAPE, state.get(AGE) == 0 ? s.offset(0.0, 0.4375, 0.0) : STALK) : s;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(TUB) && state.get(HALF) == DoubleBlockHalf.LOWER ? MoonTub.SHAPE : VoxelShapes.empty();
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return !state.get(TUB) || state.get(HALF) == DoubleBlockHalf.UPPER;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        BlockState under = world.getBlockState(pos.down());
        if (state.get(HALF) == DoubleBlockHalf.UPPER) {
            return under.isOf(this) && under.get(HALF) == DoubleBlockHalf.LOWER && under.get(AGE) >= 2;
        }
        return state.get(TUB) ? sideCoversSmallSquare(world, pos.down(), Direction.UP) : under.isIn(NightGuards.SOIL);
    }

    /** Whether there is room over this spot for one of this age. */
    static boolean room(WorldView world, BlockPos pos, int age) {
        return age < 2 || !world.isOutOfHeightLimit(pos.up()) && world.getBlockState(pos.up()).isReplaceable();
    }

    /** Sets one of this age here, both halves of it. */
    static void set(World world, BlockPos pos, int age, boolean tub) {
        BlockState low = NightGuards.MOONFLOWER.getDefaultState().with(AGE, age).with(TUB, tub);
        world.setBlockState(pos, low, Block.NOTIFY_ALL);
        if (age >= 2) {
            world.setBlockState(pos.up(), low.with(HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_ALL);
        }
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (state.get(AGE) >= 2) {
            world.setBlockState(pos.up(), state.with(HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_ALL);
        }
        if (placer instanceof PlayerEntity p && world.getBlockEntity(pos) instanceof MoonflowerEntity e) {
            e.rooted(p);
        }
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
        if (state.get(HALF) == DoubleBlockHalf.UPPER) {
            return direction == Direction.DOWN && !(neighbour.isOf(this) && neighbour.get(HALF) == DoubleBlockHalf.LOWER) ? Blocks.AIR.getDefaultState() : state;
        }
        if (direction == Direction.DOWN && !state.canPlaceAt(world, pos)) {
            return Blocks.AIR.getDefaultState();
        }
        if (direction == Direction.UP && state.get(AGE) >= 2 && !(neighbour.isOf(this) && neighbour.get(HALF) == DoubleBlockHalf.UPPER)) {
            if (!state.get(TUB)) {
                return Blocks.AIR.getDefaultState();
            }
            // it has been pulled out of its tub: the tub stays where it is
            if (world instanceof ServerWorld w && w.getBlockEntity(pos) instanceof MoonflowerEntity e && !e.dreamt()) {
                e.dug(List.of(whole(state))).forEach(s -> dropStack(w, pos.up(), s));
            }
            return NightGuards.MOON_TUB.getDefaultState();
        }
        return state;
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
        if (!now.isOf(this) && state.get(HALF) == DoubleBlockHalf.LOWER && world instanceof ServerWorld w) {
            Muster.leave(w, pos);
        }
        super.onStateReplaced(state, world, pos, now, moved);
    }

    /** What one has of it when it is dug up: the whole flower, or, while it has not flowered, its bulb. */
    static ItemStack whole(BlockState state) {
        return new ItemStack(state.get(AGE) == GROWN ? NightGuards.MOONFLOWER_ITEM : NightGuards.BULB);
    }

    /** One that is only dreamt of leaves nothing. */
    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        return !(builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof MoonflowerEntity e) ? super.getDroppedStacks(state, builder) : e.dreamt() ? List.of() : e.dug(super.getDroppedStacks(state, builder));
    }

    @Override
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
        return whole(state);
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (!world.isClient() && player.isCreative() && state.get(HALF) == DoubleBlockHalf.UPPER) {
            // (as it is with every tall plant: nothing falls from it for one who has everything)
            BlockPos low = pos.down();
            BlockState under = world.getBlockState(low);
            if (under.isOf(this) && under.get(HALF) == DoubleBlockHalf.LOWER) {
                world.setBlockState(low, under.get(TUB) ? NightGuards.MOON_TUB.getDefaultState() : Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
                world.syncWorldEvent(player, WorldEvents.BLOCK_BROKEN, low, Block.getRawIdFromState(under));
            }
        }
        super.onBreak(world, pos, state, player);
    }

    // ---- how it grows
    @Override
    public boolean hasRandomTicks(BlockState state) {
        return state.get(HALF) == DoubleBlockHalf.LOWER && state.get(AGE) < GROWN;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (NightSky.night(world, 0.0F) && world.isSkyVisible(pos.up()) && random.nextInt(Math.max(1, GROWS_ONE_IN)) == 0) {
            this.grow(world, pos, state);
        }
    }

    /** One stage more, if there is room for it. */
    boolean grow(ServerWorld world, BlockPos pos, BlockState state) {
        int age = state.get(AGE) + 1;
        if (age > GROWN || age == 2 && !room(world, pos, 2)) {
            return false;
        }
        // (nobody builds here: it grows, and does so on an island as well, while nothing can be set there by hand)
        Firm.own(() -> {
            world.setBlockState(pos, state.with(AGE, age), Block.NOTIFY_ALL);
            if (age >= 2) {
                world.setBlockState(pos.up(), state.with(AGE, age).with(HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_ALL);
            }
        });
        world.playSound(null, pos, NightGuards.FLOWER_GROWS, SoundCategory.BLOCKS, 0.7F, 0.9F + 0.08F * age + world.random.nextFloat() * 0.05F);
        world.spawnParticles(NightGuards.MOTE, pos.getX() + 0.5, pos.getY() + 0.4 + 0.25 * age, pos.getZ() + 0.5, 10, 0.22, 0.25, 0.22, 0.01);
        return true;
    }

    // ---- what one can do with it
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        BlockPos low = state.get(HALF) == DoubleBlockHalf.UPPER ? pos.down() : pos;
        BlockState under = world.getBlockState(low);
        ItemStack held = player.getStackInHand(hand);
        if (!under.isOf(this) || !(world.getBlockEntity(low) instanceof MoonflowerEntity e)) {
            return ActionResult.PASS;
        }
        if (held.isOf(ModItems.MOON_WATER)) {
            if (world.isClient()) {
                return ActionResult.CONSUME;
            }
            boolean drinks = under.get(AGE) < GROWN ? this.grow((ServerWorld)world, low, under) : e.water();
            if (!drinks) {
                return ActionResult.PASS;
            }
            player.incrementStat(Stats.USED.getOrCreateStat(held.getItem()));
            player.setStackInHand(hand, NightItems.emptied(held, player));
            world.playSound(null, low, NightGuards.FLOWER_DRINKS, SoundCategory.BLOCKS, 0.9F, 0.95F + world.random.nextFloat() * 0.1F);
            ((ServerWorld)world).spawnParticles(NightGuards.DROP, low.getX() + 0.5, low.getY() + 0.5 + 0.35 * under.get(AGE), low.getZ() + 0.5, 14, 0.25, 0.12, 0.25, 0.02);
            return ActionResult.SUCCESS;
        }
        if (held.isOf(Items.SHEARS)) {
            if (world.isClient()) {
                return ActionResult.CONSUME;
            }
            if (!e.cut((ServerWorld)world)) {
                return ActionResult.PASS;
            }
            held.damage(1, player, p -> p.sendToolBreakStatus(hand));
            player.incrementStat(Stats.USED.getOrCreateStat(Items.SHEARS));
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (!blooms(state)) {
            return;
        }
        // light comes off it in grains; and one that has been watered drips
        if (random.nextInt(4) == 0) {
            world.addParticle(NightGuards.MOTE, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.1, pos.getY() + 0.5 + random.nextDouble() * 0.5, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.1,
                (random.nextDouble() - 0.5) * 0.01, 0.006 + random.nextDouble() * 0.008, (random.nextDouble() - 0.5) * 0.01);
        }
        if (state.get(OPEN) > WIDE && random.nextInt(2) == 0) {
            double a = random.nextDouble() * Math.PI * 2.0, r = 0.30 + random.nextDouble() * 0.28;
            world.addParticle(NightGuards.DROP, pos.getX() + 0.5 + Math.cos(a) * r, pos.getY() + 0.42 + random.nextDouble() * 0.2, pos.getZ() + 0.5 + Math.sin(a) * r, 0.0, 0.0, 0.0);
        }
    }
}
