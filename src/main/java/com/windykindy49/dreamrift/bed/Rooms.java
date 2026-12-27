package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.UnderlightEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The rooms: which of them somebody is in, how one gets in and out, and what of the world they lie in is awake. Each dreamer has one room,
 * on the plot their dreams are built on, and those who share the dream share the room.
 */
public final class Rooms {
    /** Rooms lie so far apart; and where, from the corner of its plot, the floor of a room begins. */
    public static final int PLOT = 1024, X0 = 16, Y0 = 16, Z0 = 16;
    /** How far to the south of one's own room the next place lies that one gets to out of it: first the room of another child, then the book one has gone into. All of them are told in the same measure. */
    public static final int STRIP = 1024;
    /** How many may be in one room at a time. */
    public static int MOST = 4;
    public static final RegistryKey<World> WORLD = RegistryKey.of(RegistryKeys.WORLD, Dreamrift.id("bed_room"));
    /** How long the edge of the bed takes to pass over one's sight before one is on the other side. */
    static final int CRAWL = 12;

    private static final ChunkTicketType<Integer> HELD = ChunkTicketType.create("dreamrift_bed", Integer::compareTo);
    private static final int RADIUS = 11;
    private static final Map<Integer, NightRun> RUNS = new HashMap<>();
    /** Rooms whose ground is kept ready, and how long yet. */
    private static final Map<Integer, Integer> KEPT = new HashMap<>();
    private static final Map<Integer, Ground> GROUND = new HashMap<>();
    /** What is being laid open in which room. */
    private static final Map<Integer, Openings> OPENING = new HashMap<>();
    private static final Map<UUID, int[]> CRAWLING = new HashMap<>();
    private static final Map<Integer, UUID> LIGHTS = new HashMap<>();

    private Rooms() {
    }

    public static boolean is(World world) {
        return world.getRegistryKey() == WORLD;
    }

    public static ServerWorld world(MinecraftServer server) {
        return server.getWorld(WORLD);
    }

    public static int plotAt(double x) {
        return Math.floorDiv((int)Math.floor(x), PLOT);
    }

    /** Which of the places of a plot lies there: 0 the dreamer's own room, 1 the room of another child, 2 a book. */
    public static int strip(double z) {
        return Math.max(0, Math.floorDiv((int)Math.floor(z), STRIP));
    }

    /** Whether somebody, or something, is in a room of a dreamer's own, and not in one of the other places that lie by it. */
    public static boolean own(net.minecraft.entity.Entity who) {
        return is(who.getWorld()) && strip(who.getZ()) == 0;
    }

    public static BlockPos pos(int plot, int strip, int x, int y, int z) {
        return new BlockPos(plot * PLOT + X0 + x, Y0 + y, strip * STRIP + Z0 + z);
    }

    public static Vec3d at(int plot, int strip, double x, double y, double z) {
        return new Vec3d(plot * PLOT + X0 + x, Y0 + y, strip * STRIP + Z0 + z);
    }

    public static BlockPos pos(int plot, int x, int y, int z) {
        return new BlockPos(plot * PLOT + X0 + x, Y0 + y, Z0 + z);
    }

    public static Vec3d at(int plot, double x, double y, double z) {
        return new Vec3d(plot * PLOT + X0 + x, Y0 + y, Z0 + z);
    }

    /** A place of the world in the measure of the room it lies in. */
    public static Vec3d local(Vec3d p) {
        return new Vec3d(p.x - plotAt(p.x) * PLOT - X0, p.y - Y0, p.z - strip(p.z) * STRIP - Z0);
    }

    public static BlockPos local(BlockPos p) {
        return new BlockPos(p.getX() - plotAt(p.getX()) * PLOT - X0, p.getY() - Y0, p.getZ() - strip(p.getZ()) * STRIP - Z0);
    }

    public static Box box(int plot) {
        return new Box(plot * PLOT + X0 - 4, Y0 - 4, Z0 - 4, plot * PLOT + X0 + com.windykindy49.dreamrift.bed.room.Wardrobe.X1 + 5, Y0 + Room.H + 4, Z0 + Room.L + 4);
    }

    /** The night that goes on in the room this one is in, or null. */
    public static NightRun run(net.minecraft.entity.Entity who) {
        return own(who) ? RUNS.get(plotAt(who.getX())) : null;
    }

    /** The night that goes on in the room this spot lies in, or null. */
    public static NightRun run(World world, BlockPos at) {
        return is(world) && strip(at.getZ()) == 0 ? RUNS.get(plotAt(at.getX())) : null;
    }

    public static NightRun run(int plot) {
        return RUNS.get(plot);
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Rooms::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> stop());
        // the room is somebody's: nothing of it is broken. What is one's own there is told by its own blocks
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> !is(world) || player.isCreative() || state.getHardness(world, pos) >= 0.0F);
        LittleHouse.init();
    }

    /** The server goes down. Whoever is in a room is about to be woken, and what they laid in the shoe box goes with them as it would on any other morning. */
    static void stop() {
        for (NightRun run : RUNS.values()) {
            for (ServerPlayerEntity p : run.players()) {
                run.part(p);
            }
            run.close();
        }
        RUNS.clear();
        KEPT.clear();
        OPENING.clear();
        GROUND.clear();
        CRAWLING.clear();
        com.windykindy49.dreamrift.bed.other.Elsewhere.stop();
        LIGHTS.clear();
        THROUGH.clear();
    }

    /** The one whose room lies on this plot, or null when nobody has slept there. */
    public static Map.Entry<UUID, Dreamer> owner(MinecraftServer server, int plot) {
        for (Map.Entry<UUID, Dreamer> e : DreamerState.of(server).all().entrySet()) {
            if (e.getValue().plot == plot || e.getValue().home() == plot) {
                return e;
            }
        }
        return null;
    }

    private static void tick(MinecraftServer server) {
        ServerWorld rooms = world(server);
        if (rooms == null) {
            return;
        }
        if (!THROUGH.isEmpty()) {
            List<Runnable> all = new ArrayList<>(THROUGH.values());
            THROUGH.clear();
            all.forEach(Runnable::run);
        }
        for (Iterator<Map.Entry<UUID, int[]>> it = CRAWLING.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, int[]> e = it.next();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(e.getKey());
            if (player == null || !SleepManager.isDreaming(player)) {
                it.remove();
                if (player != null) {
                    BedNet.out(player);
                }
            } else if (--e.getValue()[1] <= 0 && (ready(rooms, e.getValue()[0]) || e.getValue()[1] < -200 && now() - e.getValue()[2] > 240)) {
                // (a machine that lags behind goes through its ticks in no time: so it is the clock that says how long they have waited)
                it.remove();
                enter(player, e.getValue()[0]);
            }
        }
        com.windykindy49.dreamrift.bed.other.Elsewhere.tick(server);
        if (server.getTicks() % 20 == 0) {
            lights(server);
        }
        GROUND.values().forEach(Ground::tick);
        OPENING.values().removeIf(Openings::tick);
        for (Iterator<Map.Entry<Integer, Integer>> it = KEPT.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Integer, Integer> e = it.next();
            if (RUNS.containsKey(e.getKey())) {
                e.setValue(60);
            } else if (e.setValue(e.getValue() - 1) <= 0) {
                it.remove();
                OPENING.remove(e.getKey());
                GROUND.remove(e.getKey()).letGo();
            }
        }
        for (NightRun run : new ArrayList<>(RUNS.values())) {
            run.tick();
            if (run.empty()) {
                run.close();
                RUNS.remove(run.plot);
            }
        }
    }

    private static ChunkPos middle(int plot) {
        return new ChunkPos(pos(plot, Room.W / 2, 0, Room.L / 2));
    }

    /** By the foot of the bed, where one is set down. */
    private static ChunkPos entry(int plot) {
        return new ChunkPos(pos(plot, (int)Room.ENTRY[0], 0, (int)Room.ENTRY[2]));
    }

    /** Has the ground of a room made ready, and keeps it so for a while. It is made off the main thread; nobody waits for it. What has come open since the last night in it is laid open meanwhile. */
    public static void keep(MinecraftServer server, int plot, int ticks) {
        KEPT.merge(plot, ticks, Math::max);
        GROUND.computeIfAbsent(plot, p -> Ground.keep(world(server), HELD, entry(p), middle(p), RADIUS, p));
        NightRun run = RUNS.get(plot);
        if ((run == null || run.players().isEmpty() && run.old()) && !OPENING.containsKey(plot)) {
            Openings o = Openings.of(server, plot);
            if (o != null) {
                OPENING.put(plot, o);
            }
        }
    }

    /** Another place of a plot by a number that no room has. */
    private static int ground(int plot, int strip) {
        return plot + strip * 100000000;
    }

    private static final int[] OTHER_SPOT = {90, 146}, OTHER_MIDDLE = {60, 186};

    /** Keeps the ground of one of the other places of a plot for a while: it is less than a room. */
    public static void holds(MinecraftServer server, int plot, int strip, int ticks) {
        int id = ground(plot, strip);
        KEPT.merge(id, ticks, Math::max);
        GROUND.computeIfAbsent(id, p -> Ground.keep(world(server), HELD, new ChunkPos(pos(plot, strip, OTHER_SPOT[0], 0, OTHER_SPOT[1])), new ChunkPos(pos(plot, strip, OTHER_MIDDLE[0], 0, OTHER_MIDDLE[1])), 7, p));
    }

    /** Whether one can be set down there. */
    public static boolean there(MinecraftServer server, int plot, int strip) {
        ChunkPos c = new ChunkPos(pos(plot, strip, OTHER_SPOT[0], 0, OTHER_SPOT[1]));
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (world(server).getChunkManager().getWorldChunk(c.x + x, c.z + z) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Whether one can be set down in the room: the ground by the foot of the bed is there, and what this night has open is open. */
    public static boolean ready(ServerWorld rooms, int plot) {
        keep(rooms.getServer(), plot, 100);
        if (OPENING.containsKey(plot) || !Openings.known(rooms.getServer(), plot)) {
            return false;
        }
        ChunkPos c = entry(plot);
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (rooms.getChunkManager().getWorldChunk(c.x + x, c.z + z) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ the light under the bed of the dream
    /** Sees to it that under the bed of every dream whose dreamer has it there is light, and under no other. */
    private static void lights(MinecraftServer server) {
        ServerWorld dreams = DreamWorld.world(server);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!DreamWorld.isDreamWorld(player.getWorld()) || !SleepManager.isDreaming(player)) {
                continue;
            }
            Dreamer d = DreamerState.of(player);
            int plot = SleepManager.plotOf(d);
            if (lit(server, d, plot) == null) {
                continue;
            }
            UUID id = LIGHTS.get(plot);
            net.minecraft.entity.Entity has = id == null ? null : dreams.getEntity(id);
            if (has == null || has.isRemoved()) {
                BlockPos o = DreamWorld.origin(plot);
                BlockState bed = dreams.getBlockState(o);
                if (!(bed.getBlock() instanceof BedBlock)) {
                    continue;
                }
                UnderlightEntity light = new UnderlightEntity(BedEntities.UNDERLIGHT, dreams);
                net.minecraft.util.math.Direction foot = bed.get(BedBlock.FACING).getOpposite();
                light.refreshPositionAndAngles(o.getX() + 0.5 + foot.getOffsetX() * 0.5, o.getY(), o.getZ() + 0.5 + foot.getOffsetZ() * 0.5, foot.asRotation(), 0.0F);
                light.plot = plot;
                dreams.spawnEntity(light);
                LIGHTS.put(plot, light.getUuid());
                has = light;
            }
            if (player.squaredDistanceTo(has) < 100.0) {
                keep(server, plot, 200);
            }
        }
    }

    /** The dreamer under whose bed there is light in this dream, or null: it is a dream of one's own or a friend's, no nightmare holds it, and tonight's watch is not over. */
    public static Dreamer lit(MinecraftServer server, Dreamer d, int plot) {
        Dreamer host = d;
        if (d.guestOf != null) {
            host = d.intruder ? null : DreamerState.peek(server, d.guestOf);
        } else if (!d.hostType.isEmpty()) {
            return null;
        }
        if (host == null || !Bed.open(host) || !host.nightmare.isEmpty() || host.within || host.home() != plot) {
            return null;
        }
        NbtCompound room = BedState.of(server).has(plot) ? BedState.of(server).room(plot) : null;
        return room != null && room.getBoolean("over") && room.getLong("sleep") == host.sleepStart ? null : host;
    }

    static boolean stillLit(MinecraftServer server, UnderlightEntity light) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (SleepManager.isDreaming(player) && SleepManager.plotOf(DreamerState.of(player)) == light.plot && lit(server, DreamerState.of(player), light.plot) != null) {
                return light.getWorld().getBlockState(DreamWorld.origin(light.plot)).getBlock() instanceof BedBlock;
            }
        }
        return false;
    }

    public static boolean lightHolds(UnderlightEntity light) {
        return stillLit(light.getServer(), light);
    }

    // ------------------------------------------------------------------ in and out
    /** The player has crept under the bed: its edge passes over their sight, and then they are on the other side. False when they cannot go. */
    public static boolean crawl(ServerPlayerEntity player, int plot) {
        MinecraftServer server = player.getServer();
        Dreamer d = DreamerState.of(player);
        if (CRAWLING.containsKey(player.getUuid()) || lit(server, d, plot) == null) {
            return false;
        }
        NightRun run = RUNS.get(plot);
        if (run != null && run.players().size() >= MOST) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.bed.full"), true);
            return false;
        }
        CRAWLING.put(player.getUuid(), new int[]{plot, CRAWL, now()});
        BedNet.crawl(player, BedNet.IN);
        player.getServerWorld().playSound(null, player.getBlockPos(), BedSounds.CRAWL, SoundCategory.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    /** Whether somebody is under the edge already, and the room is not quite there. */
    static boolean waited() {
        return CRAWLING.values().stream().anyMatch(c -> c[1] <= 0);
    }

    /** The clock on the wall, in twentieths of a second. */
    private static int now() {
        return (int)(net.minecraft.util.Util.getMeasuringTimeMs() / 50L);
    }

    static void enter(ServerPlayerEntity player, int plot) {
        Dreamer d = DreamerState.of(player);
        NbtCompound back = new NbtCompound();
        back.putDouble("x", player.getX());
        back.putDouble("y", player.getY());
        back.putDouble("z", player.getZ());
        back.putFloat("yaw", player.getYaw());
        d.memory.put("bed_back", back);
        double[] mark = com.windykindy49.dreamrift.bed.block.Marks.of(player, plot);
        if (mark != null) {
            settle(player, plot, mark[0], mark[1], mark[2], (float)mark[3], 0.0F);
        } else {
            settle(player, plot, Room.ENTRY[0], Room.ENTRY[1], Room.ENTRY[2], -146.0F, -6.0F);
        }
        BedNet.crawl(player, BedNet.THERE);
    }

    /** Sets one down in a room, wherever they come from; its night begins with them, or goes on. */
    public static void settle(ServerPlayerEntity player, int plot, double x, double y, double z, float yaw, float pitch) {
        MinecraftServer server = player.getServer();
        player.stopRiding();
        Pockets.in(player, DreamerState.of(player));
        // what one has drunk or been struck by stays with the one who sleeps, not with the one who is as small as a thumb
        NightRun run = RUNS.get(plot);
        if (run != null && run.players().isEmpty() && run.old()) {
            run.close();
            run = null;
        }
        if (run == null) {
            // (what this night has open is open by now, unless the machine has had too much else to do: then it is done at once)
            OPENING.remove(plot);
            Openings.finish(server, plot);
            run = NightRun.begin(server, plot);
            RUNS.put(plot, run);
        }
        keep(server, plot, 100);
        Vec3d to = at(plot, x, y, z);
        SleepManager.move(player, world(server), to.x, to.y, to.z, yaw, pitch);
        player.setVelocity(Vec3d.ZERO);
        player.fallDistance = 0.0F;
        run.join(player);
    }

    /** Where one has just gone through something that leads elsewhere: it is done when the tick is over, since the world is still moving them. */
    private static final Map<UUID, Runnable> THROUGH = new HashMap<>();

    public static void through(ServerPlayerEntity player, Runnable what) {
        THROUGH.putIfAbsent(player.getUuid(), what);
    }

    /** One has gone into the crack in the skirting board. */
    public static void leaves(ServerPlayerEntity player) {
        through(player, () -> {
            if (is(player.getWorld()) && player.isAlive() && SleepManager.isDreaming(player)) {
                leave(player);
            }
        });
    }

    /** Out by the crack in the skirting board, back to the bed of the dream. */
    public static void leave(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        NightRun run = run(player);
        if (run != null) {
            run.part(player);
        }
        com.windykindy49.dreamrift.bed.other.Elsewhere.parts(player);
        NbtCompound back = d.memory.getCompound("bed_back");
        Pockets.out(player, d);
        BedNet.out(player);
        // (it is dark in the crack; and then the edge of one's own blanket goes up before one's eyes)
        BedNet.crawl(player, BedNet.BACK);
        SleepManager.move(player, DreamWorld.world(player.getServer()), back.getDouble("x"), back.getDouble("y"), back.getDouble("z"), back.getFloat("yaw") + 180.0F, 0.0F);
        player.setVelocity(Vec3d.ZERO);
        player.fallDistance = 0.0F;
        player.setHealth(player.getMaxHealth());
    }

    /**
     * Before anyone wakes, however they wake: whoever is in a room is taken out of it, their pockets are changed back, and what they laid in
     * the shoe box is set aside for the morning. When the one whose dream it is wakes, those who are in the room with them are first put
     * back into the dream, which then goes out as dreams do.
     */
    public static void beforeWake(ServerPlayerEntity player, Dreamer d, SleepManager.Wake reason) {
        if (CRAWLING.remove(player.getUuid()) != null) {
            // (woken half under the bed: the edge is over their eyes already, and nobody would lift it)
            BedNet.out(player);
        }
        if (!Pockets.aside(d)) {
            Doors.forget(player);
            return;
        }
        com.windykindy49.dreamrift.bed.other.Elsewhere.beforeWake(player, d);
        NightRun run = run(player);
        if (run != null) {
            if (reason == SleepManager.Wake.DEATH) {
                run.fell(player, d);
            }
            run.part(player);
            if (d.guestOf == null && run.plot == d.home()) {
                for (ServerPlayerEntity guest : new ArrayList<>(run.players())) {
                    if (guest != player) {
                        leave(guest);
                    }
                }
            }
        }
        Pockets.out(player, d);
        Doors.forget(player);
        BedNet.out(player);
        for (StatusEffect e : List.of(StatusEffects.SLOWNESS, StatusEffects.SPEED, StatusEffects.JUMP_BOOST, StatusEffects.SLOW_FALLING)) {
            player.removeStatusEffect(e);
        }
    }

    /** After one has woken: what lay in the shoe box, and the gift for a night watched through, are under the bed. */
    public static void afterWake(ServerPlayerEntity player, Dreamer d) {
        Gifts.deliver(player, d);
    }

    public static List<NightRun> runs() {
        return new ArrayList<>(RUNS.values());
    }
}
