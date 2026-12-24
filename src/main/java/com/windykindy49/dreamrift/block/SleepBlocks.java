package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.core.Lull;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** The small blocks that put to sleep, guard a sleeper or tell of one. */
public final class SleepBlocks {
    private SleepBlocks() {
    }

    private static boolean floor(WorldView world, BlockPos pos) {
        return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
    }

    /** Sleepy incense. Lit, it lays down everyone within five blocks in twenty seconds. The smoke is seen, and it can be put out. It burns two minutes. */
    public static class Incense extends Block {
        public static final BooleanProperty LIT = Properties.LIT;
        public static final IntProperty BURNT = IntProperty.of("burnt", 0, 3);
        private static final VoxelShape SHAPE = Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);
        public static final double RANGE = 5.0;

        public Incense(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(LIT, false).with(BURNT, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LIT, BURNT);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return floor(world, pos);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
            return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? net.minecraft.block.Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ItemStack held = player.getStackInHand(hand);
            if (!state.get(LIT) && (held.isOf(Items.FLINT_AND_STEEL) || held.isOf(Items.FIRE_CHARGE))) {
                if (!world.isClient()) {
                    world.setBlockState(pos, state.with(LIT, true), Block.NOTIFY_ALL);
                    world.scheduleBlockTick(pos, this, 20);
                    world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    if (held.isOf(Items.FLINT_AND_STEEL)) {
                        held.damage(1, player, p -> p.sendToolBreakStatus(hand));
                    } else if (!player.getAbilities().creativeMode) {
                        held.decrement(1);
                    }
                }
                return ActionResult.success(world.isClient());
            }
            if (state.get(LIT) && held.isEmpty()) {
                if (!world.isClient()) {
                    world.setBlockState(pos, state.with(LIT, false), Block.NOTIFY_ALL);
                    world.playSound(null, pos, ModSounds.CANDLE_SNUFF, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }
                return ActionResult.success(world.isClient());
            }
            return ActionResult.PASS;
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (!state.get(LIT)) {
                return;
            }
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(pos).expand(RANGE), LivingEntity::isAlive)) {
                Lull.expose(e, 20, 200);
            }
            world.spawnParticles(ModParticles.SAND_CLOUD, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 3, 1.8, 0.5, 1.8, 0.005);
            // two minutes of smoke in four quarters
            if (world.getTime() % 600L < 20L) {
                int burnt = state.get(BURNT);
                if (burnt >= 3) {
                    world.removeBlock(pos, false);
                    world.playSound(null, pos, ModSounds.CANDLE_SNUFF, SoundCategory.BLOCKS, 1.0F, 0.9F);
                    world.spawnParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, 12, 0.1, 0.2, 0.1, 0.01);
                    return;
                }
                world.setBlockState(pos, state.with(BURNT, burnt + 1), Block.NOTIFY_LISTENERS);
            }
            world.scheduleBlockTick(pos, this, 20);
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(LIT)) {
                world.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.1, pos.getY() + 0.4, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.1,
                    0.0, 0.03, 0.0);
                if (random.nextInt(3) == 0) {
                    world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.01, 0.0);
                }
            }
        }
    }

    /** A sleepy trap: a plate with sand under it. Whoever steps on it gets a cloud of sleepy sand. It works once. */
    public static class Trap extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 1.0, 15.0);

        public Trap(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return net.minecraft.util.shape.VoxelShapes.empty();
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return floor(world, pos);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
            return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? net.minecraft.block.Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (world instanceof ServerWorld sw && entity instanceof LivingEntity living && living.isAlive() && !living.isSpectator() && !living.bypassesSteppingEffects()) {
                sw.removeBlock(pos, false);
                sw.playSound(null, pos, ModSounds.SAND_BURST, SoundCategory.BLOCKS, 1.0F, 1.0F);
                sw.spawnParticles(ModParticles.SAND_CLOUD, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 30, 1.0, 0.6, 1.0, 0.02);
                for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, new Box(pos).expand(2.5, 2.0, 2.5), LivingEntity::isAlive)) {
                    Slumber.sand(e);
                }
            }
        }
    }

    /** A music box. While it plays, everyone within six blocks slowly falls asleep, the one who wound it too. */
    public static class MusicBox extends Block {
        public static final BooleanProperty PLAYING = BooleanProperty.of("playing");
        public static final BooleanProperty POWERED = Properties.POWERED;
        private static final VoxelShape SHAPE = Block.createCuboidShape(3.0, 0.0, 4.0, 13.0, 7.0, 12.0);
        public static final double RANGE = 6.0;
        /** Length of the tune in ticks: it is started again when it has run out. */
        public static final int TUNE = 440;
        /** When each box that plays was wound. It is not kept: a box that plays when the world is opened begins its tune anew. */
        private static final java.util.Map<net.minecraft.util.math.GlobalPos, Long> WOUND = new java.util.HashMap<>();

        public MusicBox(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(PLAYING, false).with(POWERED, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(PLAYING, POWERED);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        private void set(World world, BlockPos pos, BlockState state, boolean playing) {
            world.setBlockState(pos, state.with(PLAYING, playing), Block.NOTIFY_ALL);
            if (playing) {
                world.playSound(null, pos, ModSounds.MUSIC_BOX_WIND, SoundCategory.BLOCKS, 1.0F, 1.0F);
                WOUND.remove(net.minecraft.util.math.GlobalPos.create(world.getRegistryKey(), pos.toImmutable()));
                world.scheduleBlockTick(pos, this, 16);
            } else {
                world.playSound(null, pos, SoundEvents.BLOCK_WOODEN_TRAPDOOR_CLOSE, SoundCategory.BLOCKS, 0.6F, 1.4F);
                hush(world, pos);
            }
        }

        /** The lid is down, or the box is gone: the tune breaks off where it is. */
        private static void hush(World world, BlockPos pos) {
            WOUND.remove(net.minecraft.util.math.GlobalPos.create(world.getRegistryKey(), pos));
            if (world instanceof ServerWorld sw) {
                for (net.minecraft.server.network.ServerPlayerEntity player : sw.getPlayers(p -> p.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) < 48.0 * 48.0)) {
                    player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.StopSoundS2CPacket(ModSounds.MUSIC_BOX.getId(), SoundCategory.RECORDS));
                }
            }
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState next, boolean moved) {
            if (state.get(PLAYING) && !next.isOf(this)) {
                hush(world, pos);
            }
            super.onStateReplaced(state, world, pos, next, moved);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient()) {
                this.set(world, pos, state, !state.get(PLAYING));
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
            if (world.isClient()) {
                return;
            }
            boolean power = world.isReceivingRedstonePower(pos);
            if (power != state.get(POWERED)) {
                BlockState next = state.with(POWERED, power);
                world.setBlockState(pos, next, Block.NOTIFY_LISTENERS);
                if (power != next.get(PLAYING)) {
                    this.set(world, pos, next, power);
                }
            }
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (!state.get(PLAYING)) {
                return;
            }
            net.minecraft.util.math.GlobalPos here = net.minecraft.util.math.GlobalPos.create(world.getRegistryKey(), pos.toImmutable());
            long since = world.getTime() - WOUND.computeIfAbsent(here, k -> world.getTime());
            if (since < 0L || since % TUNE < 20L) {
                world.playSound(null, pos, ModSounds.MUSIC_BOX, SoundCategory.RECORDS, 1.2F, 1.0F);
            }
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(pos).expand(RANGE), LivingEntity::isAlive)) {
                Lull.expose(e, 20, 240);
            }
            world.spawnParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 0, random.nextInt(24) / 24.0, 0.0, 0.0, 1.0);
            world.scheduleBlockTick(pos, this, 20);
        }
    }

    /** A night light by the bed: in the owner's dream there are fewer nightmares, and a seed of nightmare does not take. */
    public static class NightLight extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 9.0, 11.0);

        public NightLight(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(4) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6, pos.getY() + 0.5 + random.nextDouble() * 0.5,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6, 0.0, 0.004, 0.0);
            }
        }

        /** Whether a night light stands within three blocks of the place someone sleeps at. */
        public static boolean near(World world, BlockPos bed) {
            for (BlockPos p : BlockPos.iterate(bed.add(-3, -1, -3), bed.add(3, 2, 3))) {
                if (world.getBlockState(p).getBlock() instanceof NightLight) {
                    return true;
                }
            }
            return false;
        }
    }

    /** A tether by the bed: a body tied with it does not get up and walk in its sleep. */
    public static class BedLeash extends Block {
        private static final VoxelShape SHAPE = net.minecraft.util.shape.VoxelShapes.union(Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 1.0, 11.0),
            Block.createCuboidShape(6.0, 1.0, 6.0, 10.0, 12.0, 10.0));

        public BedLeash(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return floor(world, pos);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
            return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? net.minecraft.block.Blocks.AIR.getDefaultState() : state;
        }

        public static boolean near(World world, BlockPos at) {
            for (BlockPos p : BlockPos.iterate(at.add(-2, -1, -2), at.add(2, 1, 2))) {
                if (world.getBlockState(p).getBlock() instanceof BedLeash) {
                    return true;
                }
            }
            return false;
        }
    }

    /** Sleep-grass: grows on the islands of the plane, and in the waking world only where dreams have seeped out by a headboard. */
    public static class SleepGrass extends net.minecraft.block.PlantBlock {
        private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

        public SleepGrass(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) {
            return super.canPlantOnTop(floor, world, pos) || floor.isOf(com.windykindy49.dreamrift.registry.ModBlocks.DREAMSTONE) || floor.isOf(net.minecraft.block.Blocks.MOSS_BLOCK)
                || floor.isOf(com.windykindy49.dreamrift.registry.ModBlocks.GARDEN_BED);
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(12) == 0 && !world.isDay()) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5, pos.getY() + 0.7, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5, 0.0, 0.01, 0.0);
            }
        }
    }

    /** Wind chimes under a ceiling: they ring when someone within sixteen blocks falls asleep or wakes, and give a redstone pulse. */
    public static class WindChimes extends Block {
        public static final BooleanProperty POWERED = Properties.POWERED;
        private static final VoxelShape SHAPE = Block.createCuboidShape(4.5, 1.0, 4.5, 11.5, 16.0, 11.5);
        public static final int RANGE = 16;

        public WindChimes(Settings settings) {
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
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return net.minecraft.util.shape.VoxelShapes.empty();
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return Block.sideCoversSmallSquare(world, pos.up(), Direction.DOWN);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
            return direction == Direction.UP && !state.canPlaceAt(world, pos) ? net.minecraft.block.Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public boolean emitsRedstonePower(BlockState state) {
            return true;
        }

        @Override
        public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
            return state.get(POWERED) ? 15 : 0;
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (state.get(POWERED)) {
                world.setBlockState(pos, state.with(POWERED, false), Block.NOTIFY_ALL);
            }
        }

        /** Someone fell asleep or woke at {@code at}: every set of chimes within reach rings. */
        public static void heard(ServerWorld world, BlockPos at) {
            world.getPointOfInterestStorage().getInSquare(type -> type.matchesKey(com.windykindy49.dreamrift.registry.ModBlocks.CHIMES_POI), at, RANGE,
                net.minecraft.world.poi.PointOfInterestStorage.OccupationStatus.ANY).forEach(poi -> {
                    BlockPos pos = poi.getPos();
                    BlockState state = world.getBlockState(pos);
                    if (state.getBlock() instanceof WindChimes chimes && Math.abs(pos.getY() - at.getY()) <= RANGE) {
                        world.playSound(null, pos, ModSounds.WIND_CHIMES, SoundCategory.BLOCKS, 1.4F, 0.9F + world.random.nextFloat() * 0.2F);
                        world.spawnParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 3, 0.2, 0.2, 0.2, 0.0);
                        if (!state.get(POWERED)) {
                            world.setBlockState(pos, state.with(POWERED, true), Block.NOTIFY_ALL);
                            world.scheduleBlockTick(pos, chimes, 20);
                        }
                    }
                });
        }
    }
}
