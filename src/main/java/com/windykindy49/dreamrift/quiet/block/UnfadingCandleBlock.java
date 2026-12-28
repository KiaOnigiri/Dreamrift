package com.windykindy49.dreamrift.quiet.block;

import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/**
 * A candle that has burnt through a whole night by which somebody has sat. Its flame stands still, and neither wind nor water puts it out. Nightmares do not come near its light: they stop at the rim of it, and turn
 * back; and one that was in the room when it was set down and does not find the way out is gone in a while, as they all are in the morning. When a boss is about, and to those who have come for a nail that holds the night, it does
 * no more than give light, like any other candle.
 */
public class UnfadingCandleBlock extends BlockWithEntity implements Waterloggable {
    /** How far its light keeps them off, and a little more for each candle that stands there besides the first. */
    public static double KEEPS = 9.0, MORE = 1.5;
    /** For how many looks, two in a second, one of the Sleepless that cannot get out of it stands its light. */
    private static final int STAYS = 16;
    /** Which of them it keeps off. */
    public static final TagKey<EntityType<?>> SHUNS = TagKey.of(RegistryKeys.ENTITY_TYPE, com.windykindy49.dreamrift.Dreamrift.id("quiet_shuns_light"));
    public static final IntProperty CANDLES = Properties.CANDLES;
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    /** Of what colour its wax is: 0 as it comes from the hive, and from 1 on as dyes are numbered. */
    public static final IntProperty WAX = IntProperty.of("wax", 0, 16);
    /** Where the flames of one, two, three and four of them are. */
    private static final Vec3d[][] FLAMES = {{new Vec3d(0.5, 0.5, 0.5)}, {new Vec3d(0.375, 0.44, 0.5), new Vec3d(0.625, 0.5, 0.44)}, {new Vec3d(0.5, 0.313, 0.625), new Vec3d(0.375, 0.44, 0.5), new Vec3d(0.56, 0.5, 0.44)},
        {new Vec3d(0.44, 0.313, 0.56), new Vec3d(0.625, 0.44, 0.56), new Vec3d(0.375, 0.44, 0.375), new Vec3d(0.56, 0.5, 0.375)}};

    public UnfadingCandleBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(CANDLES, 1).with(WAX, 0).with(WATERLOGGED, false));
    }

    public static int light(BlockState s) {
        return Math.min(15, 9 + 2 * s.get(CANDLES));
    }

    /** What becomes of this one, by its colour and by how many of them stand there. */
    public static BlockState of(BlockState candle) {
        String name = Registries.BLOCK.getId(candle.getBlock()).getPath();
        int wax = 0;
        for (net.minecraft.util.DyeColor c : net.minecraft.util.DyeColor.values()) {
            if (name.equals(c.getName() + "_candle")) {
                wax = c.getId() + 1;
            }
        }
        return QuietThings.UNFADING.getDefaultState().with(CANDLES, candle.get(CandleBlock.CANDLES)).with(WAX, wax);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(CANDLES, WAX, WATERLOGGED);
    }

    public static ItemStack stack(int wax, int count) {
        ItemStack s = new ItemStack(QuietThings.UNFADING_ITEM, count);
        if (wax > 0) {
            NbtCompound state = new NbtCompound();
            state.putString("wax", String.valueOf(wax));
            s.setSubNbt("BlockStateTag", state);
        }
        return s;
    }

    public static int wax(ItemStack s) {
        NbtCompound n = s.getSubNbt("BlockStateTag");
        try {
            return n == null ? 0 : Math.max(0, Math.min(16, Integer.parseInt(n.getString("wax"))));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
        return stack(state.get(WAX), 1);
    }

    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        return List.of(stack(state.get(WAX), state.get(CANDLES)));
    }

    // ------------------------------------------------------------------------------------------------ set down like any candle

    @Override
    public boolean canReplace(BlockState state, ItemPlacementContext context) {
        return !context.shouldCancelInteraction() && context.getStack().isOf(this.asItem()) && wax(context.getStack()) == state.get(WAX) && state.get(CANDLES) < 4 || super.canReplace(state, context);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        BlockState s = context.getWorld().getBlockState(context.getBlockPos());
        if (s.isOf(this)) {
            return s.with(CANDLES, Math.min(4, s.get(CANDLES) + 1));
        }
        return this.getDefaultState().with(WATERLOGGED, context.getWorld().getFluidState(context.getBlockPos()).getFluid() == Fluids.WATER);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState other, WorldAccess world, BlockPos pos, BlockPos at) {
        if (state.get(WATERLOGGED)) {
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, other, world, pos, at);
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return Blocks.CANDLE.getDefaultState().with(CandleBlock.CANDLES, state.get(CANDLES)).getOutlineShape(world, pos, context);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    /** The flame stands still: one after another, always at the same spot. */
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        for (Vec3d f : FLAMES[state.get(CANDLES) - 1]) {
            if (random.nextInt(3) == 0) {
                world.addParticle(QuietThings.MOON, pos.getX() + f.x, pos.getY() + f.y + 0.05, pos.getZ() + f.z, 0.0, 0.012, 0.0);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ and nightmares do not come near

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Burns(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient() ? null : checkType(type, QuietThings.UNFADING_IS, (w, p, s, b) -> b.tick((ServerWorld)w, p, s));
    }

    public static final class Burns extends BlockEntity {
        /** Who has stood in its light, and for how many looks at them. */
        private java.util.Map<MobEntity, Integer> within = new java.util.HashMap<>();

        public Burns(BlockPos pos, BlockState state) {
            super(QuietThings.UNFADING_IS, pos, state);
        }

        void tick(ServerWorld world, BlockPos pos, BlockState state) {
            // (on an island it only cannot be blown out: what one watches over there one has to watch over oneself)
            if ((world.getTime() + pos.asLong()) % 10L != 0L || QuietWorld.is(world)) {
                return;
            }
            Vec3d at = Vec3d.ofCenter(pos);
            double far = KEEPS + MORE * (state.get(CANDLES) - 1);
            List<MobEntity> all = world.getEntitiesByClass(MobEntity.class, new Box(pos).expand(far + 1.0), e -> e.isAlive() && e.getType().isIn(SHUNS) && !e.isPersistent() && !e.hasCustomName()
                && !(e instanceof SleeplessEntity s && s.pulls()) && e.squaredDistanceTo(at) < (far + 1.0) * (far + 1.0));
            java.util.Map<MobEntity, Integer> now = new java.util.HashMap<>();
            if (all.isEmpty() || Foes.hushed(world, at)) {
                this.within = now;
                return;
            }
            for (MobEntity e : all) {
                double near = Math.sqrt(e.squaredDistanceTo(at));
                Mind.of(e).turn(at, 30);
                if (e.getTarget() instanceof PlayerEntity p && p.squaredDistanceTo(at) < far * far) {
                    e.setTarget(null);
                }
                if (near < far - 1.5) {
                    // (one that was in it already is shown the door)
                    Vec3d out = e.getPos().subtract(at);
                    Vec3d flat = new Vec3d(out.x, 0.0, out.z);
                    flat = flat.lengthSquared() < 1.0E-3 ? new Vec3d(1.0, 0.0, 0.0) : flat.normalize();
                    e.addVelocity(flat.x * 0.22, 0.04, flat.z * 0.22);
                    e.velocityModified = true;
                    int looks = this.within.getOrDefault(e, 0) + 1;
                    now.put(e, looks);
                    if (looks > STAYS && e instanceof SleeplessEntity) {
                        // (there is no door as high as they are)
                        world.spawnParticles(net.minecraft.particle.ParticleTypes.LARGE_SMOKE, e.getX(), e.getBodyY(0.5), e.getZ(), 20, 0.3, 0.6, 0.3, 0.01);
                        e.discard();
                    }
                }
            }
            this.within = now;
        }
    }
}
