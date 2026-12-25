package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SandmanEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;

/**
 * The gathering. When many sleep at once, an island of a fair rises in the lower reaches of the plane: a floor of sleep wood about a
 * stream, lanterns, and the Sandman's stalls, more of them the more there are asleep. Alone, it rises when the whole village near one's
 * body sleeps. It sinks again when the sleepers wake.
 */
public final class Fair {
    /** How many sleepers it takes, and how long after there are too few it stays. */
    public static int NEEDS = 3, LINGERS = 6;
    /** A fair is held near this spot of the plane, on either axis, and never farther off than so many blocks. */
    private static final int PLACE = 72, WITHIN = 160;
    private static boolean up;
    private static BlockPos centre;
    private static int size, idle;
    private static boolean checked;
    /** For checks: so many sleepers are reckoned, whoever sleeps; -1 to count them. */
    public static int forced = -1;

    private Fair() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Fair::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> forget());
    }

    /** The server has stopped, whatever stood at that moment: what of it is written into the world is seen to when that is opened again. */
    public static void forget() {
        up = false;
        centre = null;
        checked = false;
        forced = -1;
        TOLD.clear();
    }

    public static boolean up() {
        return up;
    }

    public static BlockPos centre() {
        return centre;
    }

    public static int radius() {
        return 5 + Math.min(size, 7);
    }

    /** Whether this one stands at the fair: there the Sandman's goods are richer. */
    public static boolean at(ServerPlayerEntity player) {
        return up && centre != null && Plane.is(player.getWorld()) && player.getBlockPos().getSquaredDistance(centre) <= (radius() + 5.0) * (radius() + 5.0);
    }

    /** How many are reckoned asleep for the gathering: every sleeping player, and three more for one whose village sleeps around their body. */
    public static int sleepers(MinecraftServer server) {
        if (forced >= 0) {
            return forced;
        }
        int n = 0;
        boolean village = false;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!SleepManager.isAsleep(player)) {
                continue;
            }
            n++;
            Dreamer d = DreamerState.of(player);
            ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
            if (world != null && !village) {
                List<VillagerEntity> near = world.getEntitiesByClass(VillagerEntity.class, new Box(BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ)).expand(48.0, 16.0, 48.0), v -> v.isAlive() && !v.isBaby());
                long asleep = near.stream().filter(v -> v.isSleeping() || com.windykindy49.dreamrift.core.Slumber.sleeps(v)).count();
                village = asleep >= 3 && near.size() - asleep <= 1;
            }
        }
        return n + (village ? 3 : 0);
    }

    /** What each of those on the plane has been told of the fair: 0 that there is none, or where it is. */
    private static final java.util.Map<java.util.UUID, Long> TOLD = new java.util.HashMap<>();

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 == 7) {
            long now = up && centre != null ? centre.asLong() : 0L;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (!Plane.is(player.getWorld())) {
                    TOLD.remove(player.getUuid());
                } else {
                    Long told = TOLD.put(player.getUuid(), now);
                    if (told == null || told != now) {
                        com.windykindy49.dreamrift.net.Net.fair(player, now == 0L ? null : centre, radius());
                    }
                }
            }
        }
        if (server.getTicks() % 100 != 13) {
            return;
        }
        ServerWorld plane = Plane.world(server);
        if (plane == null) {
            return;
        }
        if (!checked) {
            // a fair left standing when the server last stopped is taken down
            checked = true;
            DreamerState state = DreamerState.of(server);
            if (state.fair.length > 0 && !up) {
                clear(plane, state);
            }
            if (!up) {
                letGo(plane);
            }
        }
        int n = sleepers(server);
        if (!up && n >= NEEDS) {
            open(plane, n);
        } else if (up && n < NEEDS) {
            if (++idle >= LINGERS) {
                close(plane);
            }
        } else {
            idle = 0;
        }
    }

    /**
     * The ground of a fair is kept awake while it stands, and the game keeps that promise when it is opened again: of one that was cut short the chunks would be up, with ten rows of others about them,
     * in every game to come. Nothing else of the mod keeps chunks of the plane, and there is but one place for a fair; so all that is still held there is let go of.
     */
    private static void letGo(ServerWorld plane) {
        for (long at : plane.getForcedChunks().toLongArray()) {
            int x = ChunkPos.getPackedX(at), z = ChunkPos.getPackedZ(at);
            if (Math.abs((x << 4) + 8 - PLACE) < WITHIN && Math.abs((z << 4) + 8 - PLACE) < WITHIN) {
                plane.setChunkForced(x, z, false);
            }
        }
    }

    private static void set(ServerWorld plane, List<BlockPos> laid, BlockPos pos, BlockState state) {
        if (plane.getBlockState(pos).isAir()) {
            plane.setBlockState(pos, state, 3);
            laid.add(pos.toImmutable());
        }
    }

    /** Where it is held: on a stream of the plane itself (a fair that no one could walk to would be no fair), and near there on a reach that is level. */
    private static BlockPos site() {
        BlockPos on = PlaneField.nearestWay(PLACE, PLACE, 90);
        if (on == null) {
            on = PlaneField.nearestWay(0, 0, 24);
        }
        if (on == null) {
            return null;
        }
        BlockPos best = on;
        int least = uneven(on);
        for (int far = 6; far <= 42 && least > 0; far += 6) {
            for (int k = 0; k < 8 && least > 0; k++) {
                BlockPos other = PlaneField.nearestWay(on.getX() + (int)Math.round(Math.cos(k * Math.PI / 4.0) * far), on.getZ() + (int)Math.round(Math.sin(k * Math.PI / 4.0) * far), 6);
                int drop = other == null ? least : uneven(other);
                if (drop < least) {
                    least = drop;
                    best = other;
                }
            }
        }
        return best;
    }

    /** In how many places the stream lies higher or lower, within the bounds of a fair held here. */
    private static int uneven(BlockPos on) {
        int r = radius() + 2, n = 0;
        for (int dz = -r; dz <= r; dz += 2) {
            for (int dx = -r; dx <= r; dx += 2) {
                if (dx * dx + dz * dz <= r * r && PlaneField.channel(on.getX() + dx, on.getZ() + dz, 0.0) && PlaneField.level(on.getX() + dx, on.getZ() + dz) != on.getY()) {
                    n++;
                }
            }
        }
        return n;
    }

    /** The fair rises. Returns whether it did. */
    public static boolean open(ServerWorld plane, int sleepers) {
        if (up) {
            return false;
        }
        int was = size;
        size = Math.max(NEEDS, sleepers);
        BlockPos on = site();
        if (on == null) {
            size = was;
            return false;
        }
        centre = on.up();
        idle = 0;
        int r = radius(), level = centre.getY() - 1;
        for (int cz = (centre.getZ() - r - 2) >> 4; cz <= (centre.getZ() + r + 2) >> 4; cz++) {
            for (int cx = (centre.getX() - r - 2) >> 4; cx <= (centre.getX() + r + 2) >> 4; cx++) {
                plane.setChunkForced(cx, cz, true);
                plane.getChunk(cx, cz);
            }
        }
        List<BlockPos> laid = new ArrayList<>();
        // the floor: sleep wood wherever there was nothing, so that the stream runs through the middle of the fair
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                BlockPos floor = new BlockPos(centre.getX() + dx, level, centre.getZ() + dz);
                // (where the stream goes down within the fair it is left open: one comes up it onto the boards)
                if (dx * dx + dz * dz <= r * r + 2 && !(PlaneField.channel(floor.getX(), floor.getZ(), 1.0) && PlaneField.level(floor.getX(), floor.getZ()) < level)) {
                    set(plane, laid, floor, ModBlocks.SLEEP_PLANKS.getDefaultState());
                }
            }
        }
        // lanterns round the rim
        for (int k = 0; k < 8; k++) {
            double a = Math.PI * 2.0 * k / 8.0;
            BlockPos at = BlockPos.ofFloored(centre.getX() + 0.5 + Math.cos(a) * (r - 1), level + 1, centre.getZ() + 0.5 + Math.sin(a) * (r - 1));
            if (plane.getBlockState(at.down()).isOf(ModBlocks.SLEEP_PLANKS)) {
                set(plane, laid, at, ModBlocks.SLEEP_LOG.getDefaultState());
                set(plane, laid, at.up(), ModBlocks.MOTH_LANTERN.getDefaultState());
            }
        }
        // the stalls: the more sleepers, the more of them
        int stalls = Math.min(3, 1 + size / 3);
        for (int k = 0; k < stalls; k++) {
            double a = Math.PI * 2.0 * k / stalls + 0.6;
            // a stall stands on the boards beside the stream, with all of itself on them; only where there are none wide enough, on the stream itself
            BlockPos stall = null;
            for (int pass = 0; pass < 2 && stall == null; pass++) {
                for (double far = r * 0.75; far >= 2.0 && stall == null; far -= 1.0) {
                    BlockPos at = BlockPos.ofFloored(centre.getX() + 0.5 + Math.cos(a) * far, level + 1, centre.getZ() + 0.5 + Math.sin(a) * far);
                    boolean boards = true, room = true;
                    for (int dz = -1; dz <= 1; dz++) {
                        for (int dx = -1; dx <= 1; dx++) {
                            boards &= plane.getBlockState(at.add(dx, -1, dz)).isOf(ModBlocks.SLEEP_PLANKS);
                            room &= !plane.getBlockState(at.add(dx, -1, dz)).isAir() && plane.getBlockState(at.add(dx, 0, dz)).isAir();
                        }
                    }
                    if (room && (boards || pass == 1)) {
                        stall = at;
                    }
                }
            }
            if (stall == null) {
                continue;
            }
            for (int side = -1; side <= 1; side += 2) {
                for (int y = 0; y < 3; y++) {
                    set(plane, laid, stall.add(side, y, -1), ModBlocks.SLEEP_LOG.getDefaultState());
                }
            }
            for (int dz = -2; dz <= 0; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    set(plane, laid, stall.add(dx, 3, dz), (dx + dz & 1) == 0 ? Blocks.PURPLE_WOOL.getDefaultState() : ModBlocks.CLOUD_WOOL.getDefaultState());
                }
            }
            if (k == 0) {
                set(plane, laid, stall.add(2, 0, -1), ModBlocks.ORDER_BOARD.getDefaultState().with(net.minecraft.block.HorizontalFacingBlock.FACING, net.minecraft.util.math.Direction.SOUTH));
            }
            SandmanEntity sandman = ModEntities.SANDMAN.create(plane);
            sandman.refreshPositionAndAngles(stall.getX() + 0.5, stall.getY(), stall.getZ() + 0.5, 0.0F, 0.0F);
            sandman.keepStall(stall);
            sandman.addCommandTag("dreamrift.fair");
            plane.spawnEntity(sandman);
        }
        plane.spawnParticles(ModParticles.DREAM_DUST, centre.getX() + 0.5, level + 2.0, centre.getZ() + 0.5, 120, r * 0.6, 1.5, r * 0.6, 0.05);
        plane.playSound(null, centre, com.windykindy49.dreamrift.registry.ModSounds.FAIR_RISE, net.minecraft.sound.SoundCategory.AMBIENT, 4.0F, 1.0F);
        DreamerState state = DreamerState.of(plane.getServer());
        state.fair = laid.stream().mapToLong(BlockPos::asLong).toArray();
        state.markDirty();
        up = true;
        return true;
    }

    private static void clear(ServerWorld plane, DreamerState state) {
        for (long packed : state.fair) {
            BlockPos pos = BlockPos.fromLong(packed);
            plane.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
            BlockState there = plane.getBlockState(pos);
            if (there.isOf(ModBlocks.SLEEP_PLANKS) || there.isOf(ModBlocks.SLEEP_LOG) || there.isOf(ModBlocks.MOTH_LANTERN) || there.isOf(Blocks.PURPLE_WOOL) || there.isOf(ModBlocks.CLOUD_WOOL)
                || there.isOf(ModBlocks.ORDER_BOARD)) {
                plane.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
            }
        }
        state.fair = new long[0];
        state.markDirty();
    }

    /** The fair sinks: everything that was laid for it is taken up, and the Sandmen who kept its stalls go. */
    public static void close(ServerWorld plane) {
        if (!up) {
            return;
        }
        int r = radius();
        // whoever stands on its boards is set down on the stream in its middle before they go from under them
        for (ServerPlayerEntity walker : plane.getPlayers()) {
            if (walker.getBlockPos().getSquaredDistance(centre) <= (r + 3.0) * (r + 3.0) && !PlaneField.stream(walker.getBlockX(), walker.getBlockZ())) {
                walker.teleport(plane, centre.getX() + 0.5, centre.getY(), centre.getZ() + 0.5, walker.getYaw(), walker.getPitch());
            }
        }
        clear(plane, DreamerState.of(plane.getServer()));
        for (SandmanEntity sandman : plane.getEntitiesByClass(SandmanEntity.class, new Box(centre).expand(r + 8.0), s -> s.getCommandTags().contains("dreamrift.fair"))) {
            sandman.discard();
        }
        for (int cz = (centre.getZ() - r - 2) >> 4; cz <= (centre.getZ() + r + 2) >> 4; cz++) {
            for (int cx = (centre.getX() - r - 2) >> 4; cx <= (centre.getX() + r + 2) >> 4; cx++) {
                plane.setChunkForced(cx, cz, false);
            }
        }
        up = false;
        centre = null;
    }
}
