package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.block.PlaneBlocks.Glaze;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * The stream that runs down. Once the Eater has been beaten, an arm of a stream in the lower reaches of the plane turns off to the west and goes down by steps
 * into the mist under it; whoever has beaten the Eater and walks it to its end is on their own pier. After the first time an arm like it leaves the
 * stream nearest to one's own rift too, so that one need not go all the way to the middle of the plane.
 */
public final class Downflow {
    /** Level for so many steps, then down a step at each; how long it is in all. */
    private static final int LEVEL = 7, LONG = 44, DOWN = 34;
    private static final Map<Long, BlockPos> FOUND = new HashMap<>();
    private static final Map<UUID, BlockPos> CAME = new HashMap<>();
    private static long salt;

    private Downflow() {
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Downflow::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            FOUND.clear();
            CAME.clear();
        });
    }

    /** Where an arm leaves a stream near this spot: a place on a stream with nothing to the west of it for the whole of the arm's length. Null if there is none about. */
    public static BlockPos near(int x, int z, int reach) {
        if (salt != PlaneField.salt) {
            salt = PlaneField.salt;
            FOUND.clear();
        }
        long key = BlockPos.asLong(x, reach & 255, z);
        if (FOUND.containsKey(key)) {
            return FOUND.get(key);
        }
        BlockPos best = null;
        search:
        for (int r = 6; r <= reach; r += 5) {
            for (int k = 0; k < r; k++) {
                double a = k * Math.PI * 2.0 / r;
                int px = x + (int)Math.round(Math.cos(a) * r), pz = z + (int)Math.round(Math.sin(a) * r);
                if (PlaneField.stream(px, pz) && !PlaneField.stream(px - 1, pz) && !PlaneField.adrift(px, pz) && free(px, pz)) {
                    best = new BlockPos(px, PlaneField.level(px, pz), pz);
                    break search;
                }
            }
        }
        FOUND.put(key, best);
        return best;
    }

    private static boolean free(int x, int z) {
        for (int i = 4; i <= LONG + 4; i += 3) {
            for (int side = -4; side <= 4; side += 4) {
                if (PlaneField.stream(x - i, z + side)) {
                    return false;
                }
            }
        }
        for (PlaneField.Island island : PlaneField.islands(x - LONG - 24, z - 24, x + 4, z + 24)) {
            if (island.x() < x + 4 && Math.abs(island.z() - z) < island.radius() + 6) {
                return false;
            }
        }
        return true;
    }

    /** The arm in the lower reaches, the same for all. */
    public static BlockPos common() {
        return near(0, 0, 900);
    }

    private static int down(int i) {
        return i <= LEVEL ? 0 : Math.min(DOWN, i - LEVEL);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 5 != 0) {
            return;
        }
        ServerWorld plane = Plane.world(server);
        if (plane == null || plane.getPlayers().isEmpty()) {
            return;
        }
        for (ServerPlayerEntity player : new java.util.ArrayList<>(plane.getPlayers())) {
            if (!SleepManager.isAsleep(player) || !Deep.open(player)) {
                continue;
            }
            BlockPos all = common(), own = null;
            Diver diver = Diver.peek(player);
            BlockPos rift = diver != null && diver.nights > 0 ? Plane.ownRift(player.getUuid()) : null;
            if (rift != null) {
                own = near(rift.getX(), rift.getZ(), 150);
            }
            for (BlockPos at : new BlockPos[]{all, own}) {
                if (at == null) {
                    continue;
                }
                double dx = player.getX() - at.getX(), dz = player.getZ() - at.getZ();
                if (dx * dx + dz * dz > 110 * 110) {
                    continue;
                }
                if (server.getTicks() % 40 == 0) {
                    lay(plane, at);
                    Sonnik.learn(player, "deep_stream");
                }
                double along = at.getX() - player.getX();
                if (server.getTicks() % 40 == 20 && along > LEVEL && along < LONG + 3.0 && Math.abs(dz) < 3.0) {
                    // (whoever goes down it will be at its end in a moment: till then the pier is made ready)
                    Deep.ready(player);
                }
                if (server.getTicks() % 30 == 0) {
                    BlockPos end = at.add(-LONG + 6, -DOWN, 0);
                    plane.playSound(null, end, DeepSounds.STREAM_FALL, SoundCategory.AMBIENT, 1.4F, 1.0F);
                }
                if (along > LONG - 3.5 && along < LONG + 3.0 && Math.abs(dz) < 3.0 && player.getY() < at.getY() - DOWN + 4 && Deep.mayCross(player)) {
                    CAME.put(player.getUuid(), at);
                    Deep.behindVeil(player, () -> Deep.ready(player), () -> Deep.arrive(player));
                    break;
                }
            }
        }
    }

    /** Lays the arm if it is not there. */
    public static void lay(ServerWorld plane, BlockPos at) {
        BlockPos mark = at.add(-LEVEL, 0, 0);
        for (int x = at.getX() - LONG >> 4; x <= at.getX() >> 4; x++) {
            if (!Ground.lies(plane, x, at.getZ() - 1 >> 4) || !Ground.lies(plane, x, at.getZ() + 1 >> 4)) {
                return;
            }
        }
        if (plane.getBlockState(mark).isOf(ModBlocks.DREAM_GLAZE)) {
            return;
        }
        for (int i = 1; i <= LONG; i++) {
            int y = at.getY() - down(i), wide = i > LONG - 3 ? 0 : 1;
            for (int z = -wide; z <= wide; z++) {
                BlockPos p = new BlockPos(at.getX() - i, y, at.getZ() + z);
                if (plane.getBlockState(p).isAir()) {
                    plane.setBlockState(p, Glaze.towards(p.getX(), p.getZ(), -1.0, 0.0), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
                if (i > LEVEL && i < LONG - 3 && plane.getBlockState(p.down()).isAir()) {
                    plane.setBlockState(p.down(), Glaze.falling(p.getX(), p.getZ()), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
                for (int up = 1; up <= 3; up++) {
                    if (!plane.getBlockState(p.up(up)).isAir() && !plane.getBlockState(p.up(up)).isOf(ModBlocks.DREAM_GLAZE)) {
                        plane.setBlockState(p.up(up), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                    }
                }
            }
        }
    }

    private static BlockPos end(BlockPos at) {
        return at.add(-LONG + 7, -down(LONG - 7) + 1, 0);
    }

    /** Whether the arm one comes out on lies ready, from its end to the stream: for if nobody has laid it yet it is laid before one stands on it. It is made ready by being asked for. */
    static boolean readyBack(ServerPlayerEntity player) {
        ServerWorld plane = Plane.world(player.getServer());
        BlockPos at = CAME.getOrDefault(player.getUuid(), common());
        // (both are asked for, whether the first of them lies there or not)
        return plane == null || at == null || Ground.comes(plane, end(at), 1) & Ground.comes(plane, at.add(-LEVEL, 0, 0), 1);
    }

    /** Up the stair from the pier: back on the plane, at the end of the arm one came down by. */
    static void back(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        ServerWorld plane = Plane.world(server);
        BlockPos at = CAME.getOrDefault(player.getUuid(), common());
        if (plane == null || at == null) {
            return;
        }
        Diver.of(player).save();
        Memory.left(player);
        Dreamer d = DreamerState.of(player);
        d.onPlane = true;
        d.viaPlane = false;
        Deep.crossed(player);
        DeepNet.veil(player, true);
        BlockPos end = end(at);
        plane.getChunk(end);
        lay(plane, at);
        SleepManager.move(player, plane, end.getX() + 0.5, end.getY(), end.getZ() + 0.5, -90.0F, -10.0F);
        player.setVelocity(Vec3d.ZERO);
    }
}
