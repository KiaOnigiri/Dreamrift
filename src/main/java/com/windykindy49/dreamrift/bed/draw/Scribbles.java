package com.windykindy49.dreamrift.bed.draw;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.block.Words;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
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
 * What has been drawn in wax on what stands about. A yellow scrawl shines; a blue one is ice to run on; green grass throws one up; over a
 * red line nothing goes that got up in the dark; a pink smile makes whatever sees it silly. Boards and rungs in brown hold one who climbs.
 * All of it is gone in the morning, or when water comes to it, or the white wax.
 */
public final class Scribbles {
    /** How long a red line holds in the room, and how long anything drawn stays in the waking world, in ticks. */
    public static int RED_HOLDS = 600, AWAKE = 3600, RED_AWAKE = 200;
    /** How far a smile is seen by what goes about in the dark, in blocks. */
    public static double SMILED = 6.0;
    static final DirectionProperty FACE = Properties.FACING;
    /** It is heard to be drawn and to be rubbed out; and one walks on it as on paper. */
    private static final BlockSoundGroup DRAWN = new BlockSoundGroup(1.0F, 1.0F, BedSounds.RUB, BedSounds.CARD.getStepSound(), BedSounds.CRAYON, BedSounds.CARD.getHitSound(), BedSounds.CARD.getFallSound());
    static final Words WAX = Words.of("wax", "yellow", "blue", "green", "red", "pink");

    public static final Block SCRIBBLE = register("bed_scribble", new Scribble(drawn(MapColor.CLEAR).noCollision().luminance(s -> s.get(WAX).equals("yellow") ? 15 : 0)));
    public static final Block BOARD = register("bed_drawn_board", new Board(drawn(MapColor.BROWN)));
    public static final Block RUNG = register("bed_drawn_rung", new Rung(drawn(MapColor.BROWN).noCollision()));
    public static final Block HOLE = register("bed_hole", new Holes.Hole(drawn(MapColor.BLACK).noCollision().strength(-1.0F, 3600000.0F)));
    /** Where the suns and the smiles are, by world: those are asked for often. */
    private static final Map<World, Set<BlockPos>> SUNS = new ConcurrentHashMap<>(), SMILING = new ConcurrentHashMap<>();

    private Scribbles() {
    }

    private static FabricBlockSettings drawn(MapColor color) {
        return FabricBlockSettings.create().mapColor(color).strength(0.0F).sounds(DRAWN).nonOpaque().dropsNothing().allowsSpawning((s, w, p, t) -> false).pistonBehavior(PistonBehavior.DESTROY)
            .solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false);
    }

    private static <T extends Block> T register(String name, T b) {
        return net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.BLOCK, com.windykindy49.dreamrift.Dreamrift.id(name), b);
    }

    public static void init() {
        BedBlocks.CUTOUT.addAll(java.util.List.of(SCRIBBLE, BOARD, RUNG, HOLE));
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents.UNLOAD.register((server, world) -> {
            SUNS.remove(world);
            SMILING.remove(world);
        });
    }

    public static boolean isDrawn(BlockState s) {
        return s.isOf(SCRIBBLE) || s.isOf(BOARD) || s.isOf(RUNG);
    }

    private static Set<BlockPos> of(Map<World, Set<BlockPos>> where, World world) {
        return where.computeIfAbsent(world, w -> ConcurrentHashMap.newKeySet());
    }

    // ---------------------------------------------------------------- drawing
    private static boolean may(ServerWorld world, PlayerEntity by, BlockPos p) {
        return Rooms.is(world) || world.canPlayerModifyAt(by, p) && by.canModifyBlocks() && !(by instanceof net.minecraft.server.network.ServerPlayerEntity sp && com.windykindy49.dreamrift.core.Compat.guarded(world, p, sp));
    }

    static boolean draw(ServerWorld world, PlayerEntity by, BlockHitResult hit, CrayonItem.Wax wax) {
        BlockPos on = hit.getBlockPos(), at = on.offset(hit.getSide());
        BlockState is = world.getBlockState(at);
        if (is.isOf(SCRIBBLE) && is.get(FACE) == hit.getSide() && is.get(WAX).equals(wax.id)) {
            return false;
        }
        if (!is.isAir() && !is.isOf(SCRIBBLE) || !Block.isFaceFullSquare(world.getBlockState(on).getOutlineShape(world, on), hit.getSide()) || !may(world, by, at)) {
            return false;
        }
        world.setBlockState(at, SCRIBBLE.getDefaultState().with(FACE, hit.getSide()).with(WAX, wax.id));
        remember(world, at, SCRIBBLE, wax == CrayonItem.Wax.RED);
        if (wax == CrayonItem.Wax.PINK) {
            world.playSound(null, at, BedSounds.GIGGLE, SoundCategory.PLAYERS, 0.8F, 1.0F);
        }
        return true;
    }

    static boolean board(ServerWorld world, PlayerEntity by, BlockPos at, Direction along) {
        if (!world.getBlockState(at).isReplaceable() && !world.getBlockState(at).isOf(SCRIBBLE) || !may(world, by, at)) {
            return false;
        }
        world.setBlockState(at, BOARD.getDefaultState().with(Mats.FACING, along));
        remember(world, at, BOARD, false);
        return true;
    }

    static boolean rung(ServerWorld world, PlayerEntity by, BlockHitResult hit) {
        BlockPos at = hit.getBlockPos().offset(hit.getSide());
        BlockState is = world.getBlockState(at);
        if (!is.isAir() && !is.isOf(SCRIBBLE) || !Block.isFaceFullSquare(world.getBlockState(hit.getBlockPos()).getOutlineShape(world, hit.getBlockPos()), hit.getSide()) || !may(world, by, at)) {
            return false;
        }
        world.setBlockState(at, RUNG.getDefaultState().with(Mats.FACING, hit.getSide()));
        remember(world, at, RUNG, false);
        return true;
    }

    /** White wax takes away what one looks at. */
    static boolean rub(ServerWorld world, PlayerEntity by) {
        Vec3d from = by.getEyePos();
        BlockHitResult hit = world.raycast(new net.minecraft.world.RaycastContext(from, from.add(by.getRotationVec(1.0F).multiply(CrayonItem.REACH)), net.minecraft.world.RaycastContext.ShapeType.OUTLINE,
            net.minecraft.world.RaycastContext.FluidHandling.NONE, by));
        BlockState s = world.getBlockState(hit.getBlockPos());
        if (isDrawn(s) && may(world, by, hit.getBlockPos())) {
            world.removeBlock(hit.getBlockPos(), false);
            return true;
        }
        return false;
    }

    /** Water has come to it. */
    public static boolean washes(ServerWorld world, BlockPos p, BlockState s) {
        if (isDrawn(s)) {
            world.removeBlock(p, false);
            return true;
        }
        return false;
    }

    private static void remember(ServerWorld world, BlockPos at, Block what, boolean red) {
        if (Rooms.is(world)) {
            NightRun run = Rooms.run(world, at);
            if (run != null) {
                NbtCompound r = run.record();
                long[] had = r.getLongArray("drawn"), now = java.util.Arrays.copyOf(had, had.length + 1);
                now[had.length] = at.asLong();
                r.putLongArray("drawn", now);
            }
            if (red) {
                world.scheduleBlockTick(at, what, RED_HOLDS);
            }
        } else {
            world.scheduleBlockTick(at, what, red ? RED_AWAKE : AWAKE);
        }
    }

    /** It is morning, or a new evening: nothing is left of what was drawn in this room. */
    public static void morning(NightRun run) {
        ServerWorld world = run.world();
        for (long l : run.record().getLongArray("drawn")) {
            BlockPos p = BlockPos.fromLong(l);
            if (isDrawn(world.getBlockState(p))) {
                world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
        run.record().remove("drawn");
    }

    /** The room is come back to in the same night: the suns drawn in it are known again (a server that went down has forgotten them). */
    public static void recall(NightRun run) {
        ServerWorld world = run.world();
        for (long l : run.record().getLongArray("drawn")) {
            BlockPos p = BlockPos.fromLong(l);
            BlockState s = world.getBlockState(p);
            if (s.isOf(SCRIBBLE) && s.get(WAX).equals("yellow")) {
                of(SUNS, world).add(p);
            }
        }
    }

    // ---------------------------------------------------------------- what is asked of them
    public static boolean sunNear(World world, Vec3d at, double far) {
        for (BlockPos p : of(SUNS, world)) {
            if (p.getSquaredDistance(at) < far * far) {
                return true;
            }
        }
        return false;
    }

    /** How many smiles the child could see. */
    public static int smiles(NightRun run) {
        int n = 0;
        for (BlockPos p : of(SMILING, run.world())) {
            if (Rooms.plotAt(p.getX()) == run.plot && Rooms.strip(p.getZ()) == 0) {
                Vec3d l = Rooms.local(Vec3d.ofCenter(p));
                if (com.windykindy49.dreamrift.bed.night.Child.fromBed(l) < 14.0 && l.y < Room.BED_TOP + 50) {
                    n++;
                }
            }
        }
        return n;
    }

    // ---------------------------------------------------------------- the drawings
    private static final Map<Direction, VoxelShape> THIN = Map.of(Direction.UP, Block.createCuboidShape(0, 0, 0, 16, 1, 16), Direction.DOWN, Block.createCuboidShape(0, 15, 0, 16, 16, 16), Direction.NORTH, Block.createCuboidShape(0, 0, 15, 16, 16, 16),
        Direction.SOUTH, Block.createCuboidShape(0, 0, 0, 16, 16, 1), Direction.WEST, Block.createCuboidShape(15, 0, 0, 16, 16, 16), Direction.EAST, Block.createCuboidShape(0, 0, 0, 1, 16, 16));

    static final class Scribble extends Block {
        Scribble(Settings settings) {
            super(settings);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACE, WAX);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return THIN.get(state.get(FACE));
        }

        /** A red line stands as high as a wall before what got up in the dark; to everybody else it is a line. */
        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(WAX).equals("red") && context instanceof EntityShapeContext c && (c.getEntity() instanceof Foe || c.getEntity() instanceof HostileEntity) ? VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, 1.5, 1.0) : VoxelShapes.empty();
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            BlockPos on = pos.offset(state.get(FACE).getOpposite());
            return Block.isFaceFullSquare(world.getBlockState(on).getOutlineShape(world, on), state.get(FACE));
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, WorldAccess world, BlockPos pos, BlockPos fromPos) {
            return direction == state.get(FACE).getOpposite() && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public boolean canReplace(BlockState state, net.minecraft.item.ItemPlacementContext context) {
            return !(context.getStack().getItem() instanceof CrayonItem);
        }

        @Override
        public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState old, boolean notify) {
            super.onBlockAdded(state, world, pos, old, notify);
            this.note(state, world, pos);
        }

        private void note(BlockState state, World world, BlockPos pos) {
            if (!world.isClient()) {
                String w = state.get(WAX);
                if (w.equals("yellow")) {
                    of(SUNS, world).add(pos.toImmutable());
                } else if (w.equals("pink")) {
                    of(SMILING, world).add(pos.toImmutable());
                    world.scheduleBlockTick(pos, this, 10);
                }
            }
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
            if (!world.isClient()) {
                of(SUNS, world).remove(pos);
                of(SMILING, world).remove(pos);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (state.get(WAX).equals("pink")) {
                if (!Rooms.is(world) && random.nextInt(Math.max(1, AWAKE / 10)) == 0) {
                    world.removeBlock(pos, false);
                    return;
                }
                of(SMILING, world).add(pos.toImmutable());
                for (Foe f : world.getEntitiesByClass(Foe.class, new Box(pos).expand(SMILED), LivingEntity::isAlive)) {
                    f.smiledAt();
                }
                world.scheduleBlockTick(pos, this, 10);
                return;
            }
            world.removeBlock(pos, false);
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (state.get(FACE) != Direction.UP || !(entity instanceof LivingEntity living)) {
                return;
            }
            String w = state.get(WAX);
            if (w.equals("blue") && !(entity instanceof Foe)) {
                if (!world.isClient()) {
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 12, 4, false, false, false));
                }
            } else if (w.equals("green") && !entity.isSneaking()) {
                if (entity.isOnGround() || entity.getVelocity().y < -0.05) {
                    Vec3d v = entity.getVelocity();
                    entity.setVelocity(v.x * 1.15, THROWS, v.z * 1.15);
                    entity.setOnGround(false);
                    entity.fallDistance = 0.0F;
                    world.playSound(entity instanceof PlayerEntity p ? p : null, pos, BedSounds.GIGGLE, SoundCategory.BLOCKS, 0.4F, 1.6F);
                }
                entity.fallDistance = 0.0F;
            } else if (w.equals("green")) {
                entity.fallDistance = 0.0F;
            }
        }

        @Override
        public void onLandedUpon(World world, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(WAX).equals("yellow") && random.nextInt(5) == 0) {
                Direction f = state.get(FACE);
                world.addParticle(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, pos.getX() + 0.5 - f.getOffsetX() * 0.4 + (random.nextDouble() - 0.5) * 0.7, pos.getY() + 0.5 - f.getOffsetY() * 0.4 + (random.nextDouble() - 0.5) * 0.7,
                    pos.getZ() + 0.5 - f.getOffsetZ() * 0.4 + (random.nextDouble() - 0.5) * 0.7, f.getOffsetX() * 0.01, f.getOffsetY() * 0.01, f.getOffsetZ() * 0.01);
            }
        }
    }

    /** With how much force green grass throws one: enough for eight blocks. */
    public static double THROWS = 1.24;

    static final class Board extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 13.0, 0.0, 16.0, 16.0, 16.0);

        Board(Settings settings) {
            super(settings);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Mats.FACING);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            world.removeBlock(pos, false);
        }
    }

    static final class Rung extends Block {
        private static final Map<Direction, VoxelShape> SHAPES = Map.of(Direction.NORTH, Block.createCuboidShape(0, 0, 13, 16, 16, 16), Direction.SOUTH, Block.createCuboidShape(0, 0, 0, 16, 16, 3), Direction.WEST, Block.createCuboidShape(13, 0, 0, 16, 16, 16),
            Direction.EAST, Block.createCuboidShape(0, 0, 0, 3, 16, 16));

        Rung(Settings settings) {
            super(settings);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Mats.FACING);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.get(state.get(Mats.FACING));
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            world.removeBlock(pos, false);
        }
    }
}
