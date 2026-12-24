package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.block.Words;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.plane.Plane;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * The third badge: once in a sleep one can draw a door and leave by it. Drawn in one's own dream it leads to one's bed in the waking world;
 * drawn anywhere farther out it leads home, to one's own dream. The stub of wax for it is in one's pocket each time one falls asleep, and
 * is gone when one wakes.
 */
public final class Doors {
    /** From how many nights watched through one has it. */
    public static final int NIGHTS = 3;
    /** How long a drawn door stands, in ticks. */
    public static int STANDS = 1200;
    private static final Words PART = Words.of("part", "low", "high");
    public static final Block DOOR = BedBlocks.mine("bed_drawn_door", new Drawn(FabricBlockSettings.create().mapColor(MapColor.BLACK).strength(-1.0F, 3600000.0F).sounds(BlockSoundGroup.WOOL).nonOpaque().noCollision().dropsNothing()
        .pistonBehavior(PistonBehavior.BLOCK).luminance(s -> 6)));
    /** Which sleep each was given their stub in. */
    private static final Map<UUID, Long> GIVEN = new HashMap<>();

    private Doors() {
    }

    static void init() {
        BedBlocks.CUTOUT.add(DOOR);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 9) {
                return;
            }
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                if (!SleepManager.isDreaming(p) || Rooms.is(p.getWorld())) {
                    continue;
                }
                Dreamer d = DreamerState.of(p);
                if (Bed.nights(d) >= NIGHTS && Bed.OPEN > 0 && GIVEN.getOrDefault(p.getUuid(), -1L) != d.sleepStart) {
                    GIVEN.put(p.getUuid(), d.sleepStart);
                    if (d.memory.getLong("bed_door_sleep") != d.sleepStart && !p.getInventory().containsAny(s -> s.isOf(BedItems.DOOR_WAX))) {
                        d.memory.putLong("bed_door_sleep", d.sleepStart);
                        ItemStack wax = new ItemStack(BedItems.DOOR_WAX);
                        if (!p.getInventory().insertStack(wax)) {
                            p.dropItem(wax, false);
                        }
                    }
                }
            }
        });
    }

    /** It is for one sleep: on waking it is not there. */
    static void forget(ServerPlayerEntity player) {
        player.getInventory().remove(s -> s.isOf(BedItems.DOOR_WAX), -1, player.playerScreenHandler.getCraftingInput());
        GIVEN.remove(player.getUuid());
    }

    public static boolean draw(ServerPlayerEntity player, BlockPos at, Direction side) {
        World world = player.getWorld();
        if (!SleepManager.isDreaming(player) || Rooms.is(world)) {
            return false;
        }
        // from the floor up, whichever of its two halves was pointed at
        BlockPos low = !world.getBlockState(at.down()).getCollisionShape(world, at.down()).isEmpty() ? at : at.down();
        for (int k = 0; k < 2; k++) {
            BlockPos p = low.up(k), wall = p.offset(side.getOpposite());
            if (!world.getBlockState(p).isReplaceable() || world.getBlockState(wall).getCollisionShape(world, wall).isEmpty()) {
                return false;
            }
        }
        for (int k = 0; k < 2; k++) {
            world.setBlockState(low.up(k), DOOR.getDefaultState().with(Mats.FACING, side).with(PART, k == 0 ? "low" : "high"), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        world.scheduleBlockTick(low, DOOR, STANDS);
        world.playSound(null, low, BedSounds.CRAYON, SoundCategory.PLAYERS, 1.0F, 0.8F);
        world.playSound(null, low, BedSounds.HOLE_OPENS, SoundCategory.PLAYERS, 0.8F, 1.2F);
        return true;
    }

    private static void through(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        com.windykindy49.dreamrift.bed.night.BedLearn.grant(player, "bed_went_out");
        if (Plane.is(player.getWorld())) {
            Plane.home(player, d);
            return;
        }
        if (!d.nightmare.isEmpty()) {
            // what one was running from stays on the other side of the door, and does not come along into the day
            Nightmares.shutOut(player, d);
        }
        SleepManager.wake(player, SleepManager.Wake.SELF, 0.0F, null);
    }

    static final class Drawn extends Block {
        private static final Map<Direction, VoxelShape> SHAPES = Map.of(Direction.NORTH, Block.createCuboidShape(0, 0, 14, 16, 16, 16), Direction.SOUTH, Block.createCuboidShape(0, 0, 0, 16, 16, 2), Direction.WEST, Block.createCuboidShape(14, 0, 0, 16, 16, 16),
            Direction.EAST, Block.createCuboidShape(0, 0, 0, 2, 16, 16));

        Drawn(Settings settings) {
            super(settings);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Mats.FACING, PART);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.getOrDefault(state.get(Mats.FACING), VoxelShapes.empty());
        }

        /** Whoever walks into it has gone through. */
        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (!(entity instanceof ServerPlayerEntity player) || !SleepManager.isDreaming(player)) {
                return;
            }
            Direction in = state.get(Mats.FACING).getOpposite();
            double to = (entity.getX() - pos.getX() - 0.5) * in.getOffsetX() + (entity.getZ() - pos.getZ() - 0.5) * in.getOffsetZ();
            if (to > 0.12) {
                Rooms.through(player, () -> {
                    if (SleepManager.isDreaming(player) && !Rooms.is(player.getWorld())) {
                        through(player);
                    }
                });
            }
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            for (int k = 0; k < 2; k++) {
                if (world.getBlockState(pos.up(k)).isOf(this)) {
                    world.setBlockState(pos.up(k), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
            }
        }
    }
}
