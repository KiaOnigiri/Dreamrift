package com.windykindy49.dreamrift.bed.draw;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.BedState;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

/**
 * Black wax: a hole, drawn on a wall or a floor, and one goes through it. What stood there is written down before it is taken away, and is
 * put back when the time is up, whatever happens in between: a server that goes down with a hole open shuts it when it comes up. Nothing
 * that keeps something in it is ever taken away, nor anything on land that is somebody else's.
 */
public final class Holes {
    /** How deep a hole goes and how long it stays, in ticks: in the room, and in the waking world. */
    public static int DEEP = 5, LASTS = 400, DEEP_AWAKE = 3, LASTS_AWAKE = 200;
    private static final String OPEN = "holes";

    private Holes() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 5 == 0) {
                shut(server);
            }
        });
    }

    private static NbtList open(MinecraftServer server) {
        NbtCompound all = BedState.of(server).room(-1);
        if (!all.contains(OPEN)) {
            all.put(OPEN, new NbtList());
        }
        return (NbtList)all.get(OPEN);
    }

    private static boolean may(ServerWorld world, PlayerEntity by, BlockPos p, BlockState s) {
        if (s.getBlock() instanceof BlockEntityProvider || s.isOf(Scribbles.HOLE) || s.isOf(Fort.CLOTH) || !s.getFluidState().isEmpty() || world.isOutOfHeightLimit(p)) {
            return false;
        }
        if (Rooms.is(world)) {
            // through what stands in the room, not out of the room; and not in somebody else's
            if (Rooms.strip(p.getZ()) > 0) {
                return false;
            }
            BlockPos l = Rooms.local(p);
            return l.getX() >= 0 && l.getZ() >= 0 && l.getY() >= 0 && l.getX() < Room.W && l.getZ() < Room.L && l.getY() < Room.H - 6;
        }
        return s.getHardness(world, p) >= 0.0F && s.getHardness(world, p) <= 50.0F && world.canPlayerModifyAt(by, p) && by.canModifyBlocks() && !(by instanceof ServerPlayerEntity sp && com.windykindy49.dreamrift.core.Compat.guarded(world, p, sp));
    }

    static boolean open(ServerWorld world, PlayerEntity by, BlockHitResult hit) {
        boolean room = Rooms.is(world);
        Direction in = hit.getSide().getOpposite();
        int deep = room ? DEEP : DEEP_AWAKE;
        // through a wall it is as high as a person, through a floor as wide as one
        List<BlockPos> mouth = new ArrayList<>();
        BlockPos at = hit.getBlockPos();
        mouth.add(at);
        if (in.getAxis().isHorizontal()) {
            boolean below = by.getY() < at.getY() - 0.1 && !world.getBlockState(at.down()).getCollisionShape(world, at.down()).isEmpty();
            mouth.add(below ? at.down() : at.up());
        }
        List<BlockPos> take = new ArrayList<>();
        boolean through = false;
        for (int k = 0; k <= deep && !through; k++) {
            boolean free = true;
            for (BlockPos m : mouth) {
                BlockPos p = m.offset(in, k);
                BlockState s = world.getBlockState(p);
                if (s.getCollisionShape(world, p).isEmpty()) {
                    continue;
                }
                free = false;
                if (k == deep || !may(world, by, p, s)) {
                    world.playSound(null, at, BedSounds.CRAYON, SoundCategory.PLAYERS, 0.5F, 0.6F);
                    return false;
                }
                take.add(p);
            }
            through = free;
        }
        if (!through || take.isEmpty()) {
            return false;
        }
        NbtCompound h = new NbtCompound();
        h.putString("world", world.getRegistryKey().getValue().toString());
        h.putLong("until", world.getServer().getOverworld().getTime() + (room ? LASTS : LASTS_AWAKE));
        h.putInt("back", hit.getSide().getId());
        h.putLong("mouth", at.offset(hit.getSide()).asLong());
        NbtList what = new NbtList();
        for (BlockPos p : take) {
            NbtCompound w = NbtHelper.fromBlockState(world.getBlockState(p));
            w.putLong("at", p.asLong());
            what.add(w);
        }
        h.put("what", what);
        open(world.getServer()).add(h);
        BedState.of(world.getServer()).markDirty();
        for (BlockPos p : take) {
            world.setBlockState(p, Scribbles.HOLE.getDefaultState().with(Properties.AXIS, in.getAxis()), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        }
        world.playSound(null, at, BedSounds.HOLE_OPENS, SoundCategory.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    private static void shut(MinecraftServer server) {
        if (!BedState.of(server).has(-1)) {
            return;
        }
        NbtList all = open(server);
        long now = server.getOverworld().getTime();
        for (int i = all.size() - 1; i >= 0; i--) {
            NbtCompound h = all.getCompound(i);
            if (h.getLong("until") > now && h.getLong("until") - now <= Math.max(LASTS, LASTS_AWAKE)) {
                continue;
            }
            ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(h.getString("world"))));
            all.remove(i);
            BedState.of(server).markDirty();
            if (world != null) {
                fill(world, h);
            }
        }
    }

    private static void fill(ServerWorld world, NbtCompound h) {
        List<BlockPos> back = new ArrayList<>();
        for (NbtElement e : h.getList("what", NbtElement.COMPOUND_TYPE)) {
            NbtCompound w = (NbtCompound)e;
            BlockPos p = BlockPos.fromLong(w.getLong("at"));
            // (what somebody has set down in the hole meanwhile stays)
            if (world.getBlockState(p).isOf(Scribbles.HOLE) || world.getBlockState(p).isAir()) {
                world.setBlockState(p, NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), w), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                back.add(p);
            }
        }
        BlockPos mouth = BlockPos.fromLong(h.getLong("mouth"));
        for (BlockPos p : back) {
            for (Entity e : world.getOtherEntities(null, new Box(p), e -> !e.isSpectator() && !world.isSpaceEmpty(e, e.getBoundingBox().contract(0.05)))) {
                // nobody is walled in: whoever is still inside is put out where the hole began
                Vec3d out = Vec3d.ofBottomCenter(mouth);
                BlockPos under = mouth;
                while (world.getBlockState(under.down()).getCollisionShape(world, under.down()).isEmpty() && mouth.getY() - under.getY() < 3) {
                    under = under.down();
                }
                if (e instanceof ServerPlayerEntity player) {
                    player.requestTeleport(out.x, under.getY(), out.z);
                } else {
                    e.refreshPositionAfterTeleport(out.x, under.getY(), out.z);
                }
            }
        }
        world.playSound(null, mouth, BedSounds.HOLE_SHUTS, SoundCategory.PLAYERS, 0.8F, 1.0F);
    }

    /** For tests, and for whoever leaves: how many are open now. */
    public static int count(MinecraftServer server) {
        return open(server).size();
    }

    /** The room is left or a new night begins: its holes are shut at once. */
    public static void shutIn(NightRun run) {
        NbtList all = open(run.server);
        String name = Rooms.WORLD.getValue().toString();
        for (int i = all.size() - 1; i >= 0; i--) {
            NbtCompound h = all.getCompound(i);
            if (h.getString("world").equals(name) && Rooms.plotAt(BlockPos.fromLong(h.getLong("mouth")).getX()) == run.plot) {
                all.remove(i);
                fill(run.world(), h);
            }
        }
    }

    /** What one goes through: nothing, with black strokes about it. */
    static final class Hole extends Block {
        Hole(Settings settings) {
            super(settings);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Properties.AXIS);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public VoxelShape getRaycastShape(BlockState state, BlockView world, BlockPos pos) {
            return VoxelShapes.empty();
        }

        @Override
        public boolean isSideInvisible(BlockState state, BlockState from, Direction direction) {
            return from.isOf(this);
        }
    }
}
