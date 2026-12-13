package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.block.BedsideBlocks;
import com.windykindy49.dreamrift.block.SleepBlocks;
import com.windykindy49.dreamrift.entity.MemoryShardEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.item.DreamItems;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/**
 * The night guests the game leads. The Uninvited is a dreamer from somewhere else. Once in a few sleeps he comes into the dream of one
 * who sleeps under a headboard and tries to carry off a shard of their memory, or to leave a seed of nightmare by the bed. Everything
 * a host has against a player who comes unasked works against him: the dream catcher turns him back at the rift, the rag guardian
 * rings him out, the night light keeps his seed from taking, the host can see him through walls and one blow sends him running.
 *
 * And he can be answered in kind. While he is out his body lies asleep at a camp not far from the bed he has come to, so on the plane
 * his own rift hangs over that camp; behind it is his dream, with what he has carried off lying in it.
 *
 * How far he goes is for the server to say (see {@link Rules.Row#GUESTS}): not at all, only for memories that give nothing away, or
 * for anything, seeds and all.
 */
public final class Uninvited {
    /** He does not come to one who has barely begun to dream. */
    public static int FIRST_AFTER = 3;
    /** Between his visits: this many sleeps, and up to so many more. */
    public static int EVERY_MIN = 3, EVERY_SPAN = 3;
    /** How far into a sleep he comes, in ticks: no sooner than the first, no later than the first and the second together. */
    public static int COMES_AFTER = 900, COMES_SPAN = 600;
    /** How far from the bed his camp is: near enough for his rift to be seen from one's own when one steps out onto the plane. */
    public static int CAMP_MIN = 56, CAMP_MAX = 88;
    /** How many sleeps more he stays away when he has been caught, woken, or given a nightmare of his own. */
    public static int CAUGHT_AWAY = 1, WOKEN_AWAY = 4, SEED_AWAY = 8;
    /** What he drops when he is caught: so many dreams and up to so many more; and one time in so many, a shard of his own memory. */
    public static int BUNDLE_DREAMS = 8, CAUGHT_DREAMS = 5, CAUGHT_SPAN = 6, SHARD_ONE_IN = 2;
    public static final String CAMP = "camp";
    /** For the tests: whether he drops a shard of his memory when he is caught, if not as chance has it. */
    public static Boolean dropsShard;
    public static final String TYPE = "dreamrift:uninvited", KIND = "uninvited";
    /** For the tests: how far into a sleep he comes, if not as usual. */
    public static Integer forced;
    /** For the tests: whether he comes with a seed (true) or for a shard (false), if not as he pleases. */
    public static Boolean forcedSeed;

    private static final class Visit {
        final int due;
        UninvitedEntity walker;
        boolean come;

        Visit(int due) {
            this.due = due;
        }
    }

    private static final Map<UUID, Visit> VISITS = new HashMap<>();
    private static final Map<UUID, UninvitedEntity> BODIES = new HashMap<>();

    private Uninvited() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Uninvited::tick);
        // the fire he sits by in his dream gives no warmth, and does not burn either
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player && (source.isOf(net.minecraft.entity.damage.DamageTypes.IN_FIRE) || source.isOf(net.minecraft.entity.damage.DamageTypes.ON_FIRE))
                && DreamWorld.isDreamWorld(player.getWorld())) {
                Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
                if (d != null && inHis(d)) {
                    player.extinguish();
                    return false;
                }
            }
            return true;
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            VISITS.clear();
            BODIES.clear();
        });
    }

    // ------------------------------------------------------------------------------------------------ what is kept

    private static NbtCompound of(Dreamer d) {
        if (!d.memory.contains("uninvited", NbtElement.COMPOUND_TYPE)) {
            d.memory.put("uninvited", new NbtCompound());
        }
        return d.memory.getCompound("uninvited");
    }

    /** The shards he holds of this dreamer's memory. */
    public static NbtList stolen(Dreamer d) {
        return d.memory.getCompound("uninvited").getList("stolen", NbtElement.COMPOUND_TYPE);
    }

    /** Whether he holds a memory of this kind of this dreamer's. */
    public static boolean holds(Dreamer d, String kind) {
        for (NbtElement e : stolen(d)) {
            if (((NbtCompound)e).getString("Kind").equals(kind)) {
                return true;
            }
        }
        return false;
    }

    /** Whether he holds anything of this dreamer's. There is no calm for one who has been robbed. */
    public static boolean robbed(Dreamer d) {
        return !stolen(d).isEmpty();
    }

    /** The sleep, by the dreamer's own count of them, in which he comes next; 0 if that has not been settled yet. */
    public static int next(Dreamer d) {
        return d.memory.getCompound("uninvited").getInt("next");
    }

    /** He will not come before this many more sleeps have begun. */
    public static void putOff(Dreamer d, int sleeps) {
        NbtCompound u = of(d);
        u.putInt("next", Math.max(u.getInt("next"), d.count("sleeps_begun") + sleeps));
    }

    private static void settleNext(Dreamer d, java.util.Random random, int more) {
        of(d).putInt("next", d.count("sleeps_begun") + EVERY_MIN + random.nextInt(EVERY_SPAN) + more);
    }

    /** Where his camp is for this dreamer, or null if there is none yet. */
    public static BlockPos campOf(Dreamer d) {
        NbtCompound u = d.memory.getCompound("uninvited");
        return u.contains("camp") ? BlockPos.fromLong(u.getLong("camp")) : null;
    }

    public static UninvitedEntity body(UUID host) {
        UninvitedEntity body = BODIES.get(host);
        return body == null || body.isRemoved() ? null : body;
    }

    public static UninvitedEntity walker(UUID host) {
        Visit v = VISITS.get(host);
        return v == null || v.walker == null || v.walker.isRemoved() ? null : v.walker;
    }

    /** Whether he is, at this moment, in the dream of this sleeper. The things by the bed that feel a stranger feel him. */
    public static boolean inDreamOf(UUID host) {
        return walker(host) != null;
    }

    // ------------------------------------------------------------------------------------------------ the night begins

    /** A dreamer has lain down and their own dream stands. Whether this is a night he comes is settled here. */
    public static void onSleep(ServerPlayerEntity player, Dreamer d) {
        VISITS.remove(player.getUuid());
        if (Rules.is(Rules.Row.GUESTS, "off") || d.fullSleeps < FIRST_AFTER) {
            return;
        }
        NbtCompound u = of(d);
        if (!u.contains("next")) {
            // the first time he takes his time
            u.putInt("next", d.count("sleeps_begun") + 1 + player.getRandom().nextInt(3));
        }
        if (d.count("sleeps_begun") < u.getInt("next") && forced == null) {
            return;
        }
        if (camp(player.getServer(), d) == null) {
            // nowhere near for him to lie down: he tries another night
            putOff(d, 1);
            return;
        }
        int after = forced != null ? forced : COMES_AFTER + player.getRandom().nextInt(COMES_SPAN);
        VISITS.put(player.getUuid(), new Visit(player.getServer().getTicks() + after));
    }

    /** The host has woken. Whoever was in the dream is out of it, and has nothing: a theft is only done when he has got away with it. */
    public static void onWake(ServerPlayerEntity player, Dreamer d) {
        Visit v = VISITS.remove(player.getUuid());
        if (v != null && v.walker != null && !v.walker.isRemoved()) {
            v.walker.discard();
            settleNext(d, new java.util.Random(), 0);
        }
    }

    // ------------------------------------------------------------------------------------------------ his camp and his body

    private static boolean clear(ServerWorld w, BlockPos p) {
        BlockState s = w.getBlockState(p);
        return s.getCollisionShape(w, p).isEmpty() && s.getFluidState().isEmpty();
    }

    private static boolean ground(ServerWorld w, BlockPos p) {
        BlockState s = w.getBlockState(p);
        return s.isSideSolidFullSquare(w, p, Direction.UP) && !(s.getBlock() instanceof LeavesBlock);
    }

    private static BlockPos standAt(ServerWorld w, int x, int z, int from, int to) {
        BlockPos.Mutable m = new BlockPos.Mutable(x, from, z);
        for (int y = from; y >= to; y--) {
            m.setY(y);
            if (clear(w, m) && clear(w, m.up()) && ground(w, m.down())) {
                return m.toImmutable();
            }
        }
        return null;
    }

    /** The camp he sleeps at when he comes to this dreamer: a spot of ground a little way from where they lie. It is chosen once for a bed, and chosen anew when the bed has moved. */
    public static BlockPos camp(MinecraftServer server, Dreamer d) {
        ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        if (world == null) {
            return null;
        }
        NbtCompound u = of(d);
        BlockPos bed = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
        if (u.contains("camp") && u.getString("campWorld").equals(d.bodyWorld)) {
            BlockPos camp = BlockPos.fromLong(u.getLong("camp"));
            double far = Math.sqrt(camp.getSquaredDistance(bed.getX(), camp.getY(), bed.getZ()));
            if (far >= CAMP_MIN && far <= Math.max(CAMP_MAX, CAMP_MIN + 10)) {
                world.getChunk(camp.getX() >> 4, camp.getZ() >> 4);
                if (clear(world, camp) && clear(world, camp.up()) && (ground(world, camp.down()) || !world.getFluidState(camp.down()).isEmpty())) {
                    return camp;
                }
            }
        }
        long h = com.windykindy49.dreamrift.plane.PlaneField.hash(world.getSeed() ^ 0x5EEDL, bed.getX() >> 3, bed.getZ() >> 3);
        double turn = (h & 1023) / 1024.0 * Math.PI * 2.0;
        BlockPos found = null;
        // first on a level with the sleeper, so that one who sleeps in a cave has him in the cave; then on the ground above
        for (int pass = 0; pass < 3 && found == null; pass++) {
            for (int i = 0; i < 12 && found == null; i++) {
                double a = turn + i * (Math.PI * 2.0 / 12.0) * (i % 2 == 0 ? 1 : -1);
                // (the two are numbers a server may set: set the wrong way round, the camp is at the nearer of them)
                int far = CAMP_MIN + 10 + (int)((h >> (10 + i % 5 * 4) & 15) * Math.max(0, CAMP_MAX - CAMP_MIN - 20) / 15);
                int x = bed.getX() + (int)Math.round(Math.cos(a) * far), z = bed.getZ() + (int)Math.round(Math.sin(a) * far);
                world.getChunk(x >> 4, z >> 4);
                if (pass == 0) {
                    found = standAt(world, x, z, Math.min(world.getTopY() - 2, bed.getY() + 24), Math.max(world.getBottomY() + 1, bed.getY() - 16));
                } else if (world.getDimension().hasSkyLight()) {
                    int top = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                    found = standAt(world, x, z, top + 1, top - 2);
                    BlockPos over = new BlockPos(x, top, z);
                    if (found == null && pass == 2 && clear(world, over) && clear(world, over.up()) && !world.getFluidState(over.down()).isEmpty()) {
                        // nothing but water all round: a dreamer's body lies on water as on a bed, and does not sink
                        found = over;
                    }
                }
            }
        }
        if (found == null) {
            u.remove("camp");
            return null;
        }
        u.putLong("camp", found.asLong());
        u.putString("campWorld", d.bodyWorld);
        return found;
    }

    private static boolean night(ServerWorld world) {
        long tod = world.getTimeOfDay() % 24000L;
        return tod >= 12500L && tod < 23500L;
    }

    /**
     * His body lies at the camp while he is out: on a night he comes, and on every night while he holds something of this dreamer's.
     * It lies there as long as the dreamer sleeps, and till morning if they wake in the night, so that one who is woken by the alarm
     * can still run and find him.
     */
    private static void tendBody(MinecraftServer server, ServerPlayerEntity player, Dreamer d) {
        UUID id = player.getUuid();
        UninvitedEntity body = body(id);
        boolean out = VISITS.containsKey(id) || robbed(d);
        ServerWorld world = out ? server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(of(d).getString("campWorld")))) : null;
        BlockPos camp = out ? campOf(d) : null;
        boolean wanted = world != null && camp != null && (d.asleep || night(world) && player.getWorld() == world && player.squaredDistanceTo(Vec3d.ofCenter(camp)) < 192.0 * 192.0);
        if (!wanted) {
            if (body != null) {
                body.discard();
            }
            BODIES.remove(id);
            return;
        }
        SleepingBodyEntity.holdChunk(world, camp);
        if (body != null && body.getWorld() == world) {
            body.keepAsleep();
            trail(server, player, d, camp);
            return;
        }
        if (!world.isChunkLoaded(camp.getX() >> 4, camp.getZ() >> 4)) {
            return;
        }
        body = ModEntities.UNINVITED.create(world);
        body.setMode(UninvitedEntity.BODY);
        body.setHost(id);
        body.refreshPositionAndAngles(camp.getX() + 0.5, camp.getY(), camp.getZ() + 0.5, (camp.getX() * 31 + camp.getZ() * 17 & 3) * 90.0F, 0.0F);
        body.keepAsleep();
        world.spawnEntity(body);
        BODIES.put(id, body);
    }

    /** One who has been robbed and is out on the plane sees dark sparks drift from them towards where he lies. */
    private static void trail(MinecraftServer server, ServerPlayerEntity player, Dreamer d, BlockPos camp) {
        if (!d.onPlane || !com.windykindy49.dreamrift.plane.Plane.is(player.getWorld()) || !robbed(d)) {
            return;
        }
        double dx = camp.getX() + 0.5 - player.getX(), dz = camp.getZ() + 0.5 - player.getZ(), far = Math.sqrt(dx * dx + dz * dz);
        if (far < 6.0) {
            return;
        }
        for (int i = 2; i <= 7; i++) {
            player.getServerWorld().spawnParticles(player, ModParticles.NIGHTMARE_DUST, false, player.getX() + dx / far * i * 1.4, player.getY() + 1.0 + i * 0.06, player.getZ() + dz / far * i * 1.4,
                1, 0.08, 0.08, 0.08, 0.0);
        }
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 == 7) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                Dreamer d = DreamerState.peek(server, player.getUuid());
                if (d != null && d.awakened && (d.memory.contains("uninvited") || BODIES.containsKey(player.getUuid()))) {
                    tendBody(server, player, d);
                }
            }
            for (Iterator<Map.Entry<UUID, UninvitedEntity>> it = BODIES.entrySet().iterator(); it.hasNext();) {
                Map.Entry<UUID, UninvitedEntity> e = it.next();
                if (server.getPlayerManager().getPlayer(e.getKey()) == null) {
                    e.getValue().discard();
                    it.remove();
                }
            }
        }
        for (Iterator<Map.Entry<UUID, Visit>> it = VISITS.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Visit> e = it.next();
            Visit v = e.getValue();
            ServerPlayerEntity host = server.getPlayerManager().getPlayer(e.getKey());
            if (host == null || !SleepManager.isAsleep(host)) {
                if (v.walker != null && !v.walker.isRemoved()) {
                    v.walker.discard();
                }
                it.remove();
                continue;
            }
            if (!v.come && server.getTicks() >= v.due) {
                v.come = true;
                arrive(server, host, DreamerState.of(host), v);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ he comes

    private static boolean open(ServerWorld w, BlockPos pos) {
        return w.getBlockState(pos).getCollisionShape(w, pos).isEmpty();
    }

    private static boolean stand(ServerWorld w, BlockPos pos) {
        return open(w, pos) && open(w, pos.up()) && !open(w, pos.down()) && w.getFluidState(pos).isEmpty();
    }

    /**
     * Every spot of a dream that can be walked from this one and back again: a step of one block up or down, never through anything.
     * Each spot is given with the spot one comes to it from, so that the way to the start can be read back out of it.
     */
    static Map<BlockPos, BlockPos> ways(ServerWorld w, BlockPos from, BlockPos o) {
        Map<BlockPos, BlockPos> came = new HashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        came.put(from, from);
        queue.add(from);
        double far = (DreamWorld.EDGE - 3.0) * (DreamWorld.EDGE - 3.0);
        while (!queue.isEmpty() && came.size() < 40000) {
            BlockPos at = queue.poll();
            for (Direction dir : Direction.Type.HORIZONTAL) {
                BlockPos side = at.offset(dir);
                double dx = side.getX() - o.getX(), dz = side.getZ() - o.getZ();
                if (dx * dx + dz * dz > far) {
                    continue;
                }
                for (int dy = 1; dy >= -1; dy--) {
                    BlockPos next = side.up(dy);
                    if (!stand(w, next)) {
                        continue;
                    }
                    // up a step: room over one's head where one stands; down a step: room over the step one comes off
                    if (dy == 1 && !open(w, at.up(2)) || dy == -1 && !open(w, side.up())) {
                        continue;
                    }
                    if (!came.containsKey(next)) {
                        came.put(next, at);
                        queue.add(next);
                    }
                    break;
                }
            }
        }
        return came;
    }

    private static List<MemoryShardEntity> shards(ServerWorld dreams, BlockPos o, UUID host) {
        return dreams.getEntitiesByClass(MemoryShardEntity.class, new Box(o).expand(DreamWorld.EDGE + 12, 90.0, DreamWorld.EDGE + 12),
            s -> !s.isRemoved() && s.getData().containsUuid("OwnerId") && host.equals(s.getData().getUuid("OwnerId")) && !s.getData().getBoolean("Ruin"));
    }

    /** The hour has come. If the dream stands and its rift is open he walks in; a dream catcher by the bed turns him back at the rift. */
    private static void arrive(MinecraftServer server, ServerPlayerEntity host, Dreamer hd, Visit v) {
        ServerWorld dreams = DreamWorld.world(server);
        String rule = Rules.get(Rules.Row.GUESTS);
        boolean ownStands = hd.asleep && hd.home() >= 0 && !PlayerDreams.fading(host.getUuid()) && (hd.away || hd.hostType.isEmpty() && hd.guestOf == null && hd.terror == null)
            && Nightmares.of(host.getUuid()) == null && (hd.away || hd.nightmare.isEmpty());
        if (dreams == null || rule.equals("off") || !ownStands) {
            // there is no dream of theirs to come into tonight: another night, then
            return;
        }
        if (PlayerDreams.sealed(server, hd)) {
            PlayerDreams.note(hd, "uninvited_turned");
            hd.bump("uninvited_turned", 1);
            settleNext(hd, new java.util.Random(host.getRandom().nextLong()), 0);
            ServerWorld bodyWorld = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(hd.bodyWorld)));
            if (bodyWorld != null) {
                bodyWorld.playSound(null, BlockPos.ofFloored(hd.bodyX, hd.bodyY, hd.bodyZ), ModSounds.CATCHER_TREMBLE, SoundCategory.BLOCKS, 0.7F, 0.8F);
            }
            return;
        }
        BlockPos o = DreamWorld.origin(hd.home());
        List<MemoryShardEntity> quarry = new ArrayList<>();
        for (MemoryShardEntity s : shards(dreams, o, host.getUuid())) {
            if (rule.equals("all") || PlayerDreams.harmless(s.getKind())) {
                quarry.add(s);
            }
        }
        boolean seed = rule.equals("all") && !hd.badDream;
        java.util.Random random = new java.util.Random(host.getRandom().nextLong());
        if (quarry.isEmpty() && !seed) {
            putOff(hd, 1);
            return;
        }
        boolean steal = !quarry.isEmpty() && (!seed || (forcedSeed != null ? !forcedSeed : random.nextInt(100) < 65));
        // where he is going: beside the shard, or beside the bed
        BlockPos door = DreamWorld.standNear(dreams, o.add(2, 0, 2));
        Map<BlockPos, BlockPos> fromDoor = ways(dreams, door, o);
        MemoryShardEntity shard = null;
        BlockPos goal = null;
        if (steal) {
            java.util.Collections.shuffle(quarry, random);
            for (MemoryShardEntity s : quarry) {
                BlockPos beside = beside(fromDoor, s.getBlockPos(), 1.0, 2.6);
                if (beside != null) {
                    shard = s;
                    goal = beside;
                    break;
                }
            }
        }
        if (goal == null && seed) {
            goal = beside(fromDoor, o, 1.3, 3.2);
        }
        if (goal == null) {
            putOff(hd, 1);
            return;
        }
        // where he comes in: some way from his goal by foot, and as far from the host as may be
        Map<BlockPos, BlockPos> toGoal = ways(dreams, goal, o);
        Map<BlockPos, Integer> steps = new HashMap<>();
        BlockPos entry = null;
        double best = -1.0;
        boolean hostHome = DreamWorld.isDreamWorld(host.getWorld()) && !hd.away;
        for (BlockPos p : toGoal.keySet()) {
            int n = stepsTo(toGoal, steps, p);
            if (n < 14 || n > 60) {
                continue;
            }
            double away = hostHome ? Math.min(40.0, Math.sqrt(p.getSquaredDistance(host.getBlockPos()))) : 20.0;
            double score = away * 2.0 + Math.min(n, 40) + random.nextDouble() * 6.0;
            if (score > best) {
                best = score;
                entry = p;
            }
        }
        if (entry == null) {
            // a dream too small to come into from afar: then from as far as it goes
            for (BlockPos p : toGoal.keySet()) {
                int n = stepsTo(toGoal, steps, p);
                if (n > best) {
                    best = n;
                    entry = p;
                }
            }
        }
        if (entry == null) {
            putOff(hd, 1);
            return;
        }
        List<BlockPos> path = new ArrayList<>();
        for (BlockPos p = entry; ; p = toGoal.get(p)) {
            path.add(p);
            if (p.equals(goal)) {
                break;
            }
        }
        UninvitedEntity walker = ModEntities.UNINVITED.create(dreams);
        walker.setMode(UninvitedEntity.WALKER);
        walker.setHost(host.getUuid());
        BlockPos second = path.size() > 1 ? path.get(1) : entry;
        float yaw = (float)(Math.atan2(second.getZ() - entry.getZ(), second.getX() - entry.getX()) * 180.0 / Math.PI) - 90.0F;
        walker.refreshPositionAndAngles(entry.getX() + 0.5, entry.getY(), entry.getZ() + 0.5, yaw, 0.0F);
        walker.walk(path, shard);
        dreams.spawnEntity(walker);
        dreams.spawnParticles(net.minecraft.particle.ParticleTypes.LARGE_SMOKE, walker.getX(), walker.getBodyY(0.5), walker.getZ(), 10, 0.3, 0.5, 0.3, 0.01);
        v.walker = walker;
        hd.bump("uninvited_visits", 1);
        of(hd).remove("seeded");
        // the host is told, as of anyone who comes unasked
        host.sendMessage(Text.translatable("message.dreamrift.enter.stranger").formatted(Formatting.RED), true);
        host.getWorld().playSound(null, host.getBlockPos(), ModSounds.STRANGER_NEAR, SoundCategory.PLAYERS, 0.8F, 1.0F);
        if (Rules.is(Rules.Row.NOTICE, "guest")) {
            PlayerDreams.note(hd, "guest");
        }
        Sonnik.learn(host, "guests");
        Sonnik.learn(host, "uninvited");
    }

    private static int stepsTo(Map<BlockPos, BlockPos> came, Map<BlockPos, Integer> known, BlockPos p) {
        Integer n = known.get(p);
        if (n != null) {
            return n;
        }
        List<BlockPos> chain = new ArrayList<>();
        BlockPos at = p;
        int base = 0;
        while (true) {
            Integer k = known.get(at);
            if (k != null) {
                base = k;
                break;
            }
            BlockPos prev = came.get(at);
            if (prev == null || prev.equals(at)) {
                known.put(at, 0);
                break;
            }
            chain.add(at);
            at = prev;
        }
        for (int i = chain.size() - 1; i >= 0; i--) {
            known.put(chain.get(i), ++base);
        }
        return known.get(p);
    }

    /** A spot one can walk to that lies beside this one: no nearer than the first distance, no farther than the second, level with it or nearly. */
    private static BlockPos beside(Map<BlockPos, BlockPos> walkable, BlockPos at, double least, double most) {
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.iterate(at.add(-3, -2, -3), at.add(3, 1, 3))) {
            if (!walkable.containsKey(p)) {
                continue;
            }
            double dx = p.getX() - at.getX(), dz = p.getZ() - at.getZ(), d = Math.sqrt(dx * dx + dz * dz);
            if (d >= least && d <= most && d + Math.abs(p.getY() - at.getY()) * 0.5 < bestD) {
                bestD = d + Math.abs(p.getY() - at.getY()) * 0.5;
                best = p.toImmutable();
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------ what comes of it

    private static ServerPlayerEntity hostOf(UninvitedEntity u) {
        return u.getHost() == null || u.getServer() == null ? null : u.getServer().getPlayerManager().getPlayer(u.getHost());
    }

    /** He has a shard in his hand. The host, if they are in the dream, feels it go. */
    public static void took(UninvitedEntity walker) {
        ServerPlayerEntity host = hostOf(walker);
        if (host != null && SleepManager.isDreaming(host) && DreamWorld.isDreamWorld(host.getWorld()) && !DreamerState.of(host).away) {
            host.sendMessage(Text.translatable("message.dreamrift.shard.missing").formatted(Formatting.RED), true);
        }
    }

    /** The host has struck him in the dream. He drops what he had on him and makes off, and for a while he is in no hurry to come back. */
    public static void caught(UninvitedEntity walker, ServerPlayerEntity by) {
        ServerWorld world = (ServerWorld)walker.getWorld();
        ServerPlayerEntity host = hostOf(walker);
        ItemStack dreams = new ItemStack(ModItems.DREAM, CAUGHT_DREAMS + walker.getRandom().nextInt(CAUGHT_SPAN));
        drop(world, walker.getPos(), dreams);
        ownShard(world, walker, host);
        if (walker.wantsSeed() && !walker.hasPlanted()) {
            // the seed he was bringing
            drop(world, walker.getPos(), new ItemStack(ModItems.NIGHTMARE_SEED));
        }
        if (host != null) {
            Dreamer hd = DreamerState.of(host);
            hd.bump("uninvited_caught", 1);
            settleNext(hd, new java.util.Random(walker.getRandom().nextLong()), CAUGHT_AWAY);
        }
        by.sendMessage(Text.translatable(walker.isCarrying() ? "message.dreamrift.uninvited.caught_with" : "message.dreamrift.uninvited.caught").formatted(Formatting.LIGHT_PURPLE), true);
        Sonnik.learn(by, "uninvited");
    }

    /**
     * Caught in a dream, one time in two he lets fall a shard of his own memory: where he lies asleep while he walks in other people's
     * dreams. His rift hangs over that place on the plane, and his body lies there in the waking world.
     */
    private static void ownShard(ServerWorld world, UninvitedEntity walker, ServerPlayerEntity host) {
        if (host == null || (dropsShard != null ? !dropsShard : walker.getRandom().nextInt(SHARD_ONE_IN) != 0)) {
            return;
        }
        Dreamer hd = DreamerState.of(host);
        BlockPos camp = camp(world.getServer(), hd);
        if (camp == null) {
            return;
        }
        NbtCompound data = new NbtCompound();
        data.putString("Kind", CAMP);
        data.putString("Owner", "");
        data.putLong("Pos", camp.asLong());
        data.putString("World", hd.bodyWorld);
        drop(world, walker.getPos(), com.windykindy49.dreamrift.item.DreamItems.Shard.of(data));
    }

    /** A woven guardian has laid hold of him in the dream. He drops what he had on him, as when the host strikes him, and for a while he is in no hurry to come back. */
    public static void seized(UninvitedEntity walker) {
        ServerWorld world = (ServerWorld)walker.getWorld();
        ServerPlayerEntity host = hostOf(walker);
        drop(world, walker.getPos(), new ItemStack(ModItems.DREAM, CAUGHT_DREAMS + walker.getRandom().nextInt(CAUGHT_SPAN)));
        ownShard(world, walker, host);
        if (walker.wantsSeed() && !walker.hasPlanted()) {
            drop(world, walker.getPos(), new ItemStack(ModItems.NIGHTMARE_SEED));
        }
        if (host != null) {
            Dreamer hd = DreamerState.of(host);
            PlayerDreams.note(hd, "uninvited_seized");
            hd.bump("uninvited_seized", 1);
            settleNext(hd, new java.util.Random(walker.getRandom().nextLong()), CAUGHT_AWAY);
        }
    }

    /** The rag guardian has rung at his heels till his nerve went. */
    public static void rungOut(UninvitedEntity walker) {
        ServerPlayerEntity host = hostOf(walker);
        if (host != null) {
            Dreamer hd = DreamerState.of(host);
            PlayerDreams.note(hd, "uninvited_rung");
            hd.bump("uninvited_rung", 1);
            settleNext(hd, new java.util.Random(walker.getRandom().nextLong()), 0);
        }
    }

    private static void drop(ServerWorld world, Vec3d at, ItemStack stack) {
        ItemEntity item = new ItemEntity(world, at.x, at.y + 0.6, at.z, stack, world.random.nextGaussian() * 0.06, 0.25, world.random.nextGaussian() * 0.06);
        item.setPickupDelay(10);
        item.setNeverDespawn();
        world.spawnEntity(item);
    }

    /** He is out of the dream. If he got away, what he came to do is done; if he ran, nothing is. */
    public static void gone(UninvitedEntity walker, boolean away) {
        ServerPlayerEntity host = hostOf(walker);
        if (host == null) {
            return;
        }
        MinecraftServer server = host.getServer();
        Dreamer hd = DreamerState.of(host);
        Visit v = VISITS.get(host.getUuid());
        if (v != null && v.walker == walker) {
            v.walker = null;
        }
        if (!away) {
            return;
        }
        NbtCompound u = of(hd);
        if (walker.isCarrying()) {
            NbtList stolen = u.getList("stolen", NbtElement.COMPOUND_TYPE);
            stolen.add(walker.carried().copy());
            u.put("stolen", stolen);
            u.putBoolean("bundle", true);
            PlayerDreams.note(hd, "taken." + walker.carried().getString("Kind"));
            hd.bump("uninvited_took", 1);
        } else if (walker.hasPlanted() && walker.wantsSeed()) {
            ServerWorld bodyWorld = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(hd.bodyWorld)));
            boolean light = bodyWorld != null && SleepBlocks.NightLight.near(bodyWorld, BlockPos.ofFloored(hd.bodyX, hd.bodyY, hd.bodyZ));
            if (light || hd.badDream) {
                PlayerDreams.note(hd, "uninvited_seed_failed");
            } else {
                hd.badDream = true;
                hd.badRule = Fear.values()[walker.getRandom().nextInt(Fear.values().length)].id;
                u.putBoolean("bundle", true);
                PlayerDreams.note(hd, "seed");
                hd.bump("uninvited_seeds", 1);
            }
        }
        settleNext(hd, new java.util.Random(walker.getRandom().nextLong()), 0);
    }

    /** His body has been roused in the waking world, by a hand or a blow or a noise. Everything he holds goes back to whose it is. */
    public static void woken(UninvitedEntity body, ServerPlayerEntity by) {
        if (body.isRemoved()) {
            return;
        }
        ServerWorld world = (ServerWorld)body.getWorld();
        ServerPlayerEntity host = hostOf(body);
        world.spawnParticles(net.minecraft.particle.ParticleTypes.LARGE_SMOKE, body.getX(), body.getY() + 0.4, body.getZ(), 18, 0.5, 0.3, 0.5, 0.01);
        world.playSound(null, body.getBlockPos(), ModSounds.UNINVITED_FLEE, SoundCategory.HOSTILE, 1.0F, 0.8F);
        drop(world, body.getPos(), new ItemStack(ModItems.DREAM, CAUGHT_DREAMS + body.getRandom().nextInt(CAUGHT_SPAN)));
        body.discard();
        if (host != null) {
            BODIES.remove(host.getUuid());
            Dreamer hd = DreamerState.of(host);
            NbtCompound u = of(hd);
            int had = u.getList("stolen", NbtElement.COMPOUND_TYPE).size();
            u.remove("stolen");
            u.remove("bundle");
            Visit v = VISITS.remove(host.getUuid());
            if (v != null && v.walker != null && !v.walker.isRemoved()) {
                // he was in the dream at that very moment: he is out of it
                v.walker.flee();
            }
            hd.bump("uninvited_woken", 1);
            hd.bump("uninvited_recovered", had);
            settleNext(hd, new java.util.Random(world.random.nextLong()), WOKEN_AWAY);
            if (had > 0) {
                host.sendMessage(Text.translatable("message.dreamrift.uninvited.returned").formatted(Formatting.LIGHT_PURPLE), false);
            }
        }
        if (by != null) {
            by.sendMessage(Text.translatable("message.dreamrift.uninvited.woken").formatted(Formatting.LIGHT_PURPLE), true);
            Sonnik.learn(by, "uninvited");
        }
    }

    // ------------------------------------------------------------------------------------------------ his own dream

    /** Whether the dream this dreamer is in is his. */
    public static boolean inHis(Dreamer d) {
        return d.asleep && TYPE.equals(d.hostType);
    }

    /** Sets a thing of his camp down where one could have stood, and takes the spot from those left to stand on; false if the ground does not let it. */
    private static boolean camp(DreamWorld.Plan plan, BlockPos at, net.minecraft.block.BlockState state) {
        if (!plan.spots.remove(at)) {
            return false;
        }
        plan.set(at, state);
        return true;
    }

    /** His dream is laid out for one who has come into it: he sits by his fire, and what he has carried off from this visitor lies about him, with his own bundle. */
    static void furnish(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, BlockPos far) {
        if (!TYPE.equals(d.hostType)) {
            return;
        }
        ServerWorld world = plan.world;
        // his place: a fire that gives no warmth, and himself beside it
        BlockPos fire = o;
        plan.set(fire, net.minecraft.block.Blocks.SOUL_CAMPFIRE.getDefaultState());
        plan.spots.remove(fire);
        UninvitedEntity keeper = ModEntities.UNINVITED.create(world);
        keeper.setMode(UninvitedEntity.KEEPER);
        keeper.setHost(player.getUuid());
        keeper.refreshPositionAndAngles(o.getX() + 0.5, o.getY(), o.getZ() + 2.5, 180.0F, 0.0F);
        keeper.addCommandTag(DreamWorld.DREAM_KEEPER);
        world.spawnEntity(keeper);
        plan.spots.remove(o.add(0, 0, 2));
        // his camp about the fire: two logs to sit on, a lamp on a pole, and behind him a lean-to of dark cloth over his bedroll.
        // Each thing is set only where the ground of this dream lets it stand
        net.minecraft.block.BlockState seat = net.minecraft.block.Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState().with(net.minecraft.block.PillarBlock.AXIS, Direction.Axis.Z);
        camp(plan, o.add(-2, 0, 0), seat);
        camp(plan, o.add(2, 0, -1), seat);
        if (camp(plan, o.add(2, 0, 3), net.minecraft.block.Blocks.DARK_OAK_FENCE.getDefaultState())) {
            plan.set(o.add(2, 1, 3), net.minecraft.block.Blocks.DARK_OAK_FENCE.getDefaultState());
            plan.set(o.add(2, 2, 3), net.minecraft.block.Blocks.SOUL_LANTERN.getDefaultState());
        }
        boolean west = camp(plan, o.add(-1, 0, 4), net.minecraft.block.Blocks.DARK_OAK_FENCE.getDefaultState()), east = camp(plan, o.add(1, 0, 4), net.minecraft.block.Blocks.DARK_OAK_FENCE.getDefaultState());
        if (west && east) {
            plan.set(o.add(-1, 1, 4), net.minecraft.block.Blocks.DARK_OAK_FENCE.getDefaultState());
            plan.set(o.add(1, 1, 4), net.minecraft.block.Blocks.DARK_OAK_FENCE.getDefaultState());
            for (int dx = -1; dx <= 1; dx++) {
                plan.set(o.add(dx, 2, 4), (dx == 0 ? net.minecraft.block.Blocks.GRAY_WOOL : net.minecraft.block.Blocks.BLACK_WOOL).getDefaultState());
                if (world.getBlockState(o.add(dx, 1, 5)).isAir()) {
                    plan.set(o.add(dx, 1, 5), (dx == 0 ? net.minecraft.block.Blocks.GRAY_WOOL : net.minecraft.block.Blocks.BLACK_WOOL).getDefaultState());
                }
                if (plan.spots.remove(o.add(dx, 0, 6))) {
                    plan.set(o.add(dx, 0, 6), net.minecraft.block.Blocks.BLACK_WOOL.getDefaultState());
                }
            }
            if (plan.spots.remove(o.add(0, 0, 5))) {
                plan.set(o.add(0, 0, 5), net.minecraft.block.Blocks.BROWN_CARPET.getDefaultState());
            }
            plan.spots.remove(o.add(-1, 0, 5));
            plan.spots.remove(o.add(1, 0, 5));
        }
        List<BlockPos> ring = new ArrayList<>();
        for (BlockPos s : plan.spots) {
            double dist = Math.sqrt(s.getSquaredDistance(o));
            if (dist >= 3.0 && dist <= 5.5 && s.getY() == o.getY()) {
                ring.add(s);
            }
        }
        java.util.Collections.shuffle(ring, plan.random);
        int at = 0;
        for (NbtElement e : stolen(d)) {
            if (at >= ring.size()) {
                break;
            }
            NbtCompound data = ((NbtCompound)e).copy();
            data.putBoolean("Stolen", true);
            lay(world, ring.get(at++), data, plan.random.nextFloat() * 360.0F);
        }
        if (of(d).getBoolean("bundle") && at < ring.size()) {
            NbtCompound data = new NbtCompound();
            data.putString("Kind", KIND);
            data.putString("Owner", "");
            data.putBoolean("Bundle", true);
            lay(world, ring.get(at), data, plan.random.nextFloat() * 360.0F);
        }
        Sonnik.learn(player, "uninvited");
    }

    private static void lay(ServerWorld world, BlockPos at, NbtCompound data, float yaw) {
        MemoryShardEntity shard = ModEntities.MEMORY_SHARD.create(world);
        shard.setup(data);
        shard.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 0.9, at.getZ() + 0.5, yaw, 0.0F);
        world.spawnEntity(shard);
    }

    private static UninvitedEntity keeper(ServerPlayerEntity player) {
        List<UninvitedEntity> near = player.getServerWorld().getEntitiesByClass(UninvitedEntity.class, player.getBoundingBox().expand(40.0), k -> k.getMode() == UninvitedEntity.KEEPER);
        return near.isEmpty() ? null : near.get(0);
    }

    /** He says something. What he says is his own; he says it low. */
    public static void speak(ServerPlayerEntity to, UninvitedEntity keeper, String what) {
        int lines = switch (what) {
            case "idle" -> 4;
            default -> 1;
        };
        String key = "message.dreamrift.uninvited.says." + what + (lines > 1 ? "." + (1 + to.getRandom().nextInt(lines)) : "");
        to.sendMessage(Text.translatable(key).formatted(Formatting.GRAY, Formatting.ITALIC), false);
        if (keeper != null) {
            keeper.playSound(ModSounds.UNINVITED_SPEAK, 0.8F, 0.9F + keeper.getRandom().nextFloat() * 0.2F);
        }
    }

    /**
     * A shard that lies in his dream is touched. One's own, carried off, is taken back, and is one's own again. His bundle is what he
     * has had out of the dreams of others. Returns false if the shard is no business of his.
     */
    public static boolean touch(ServerPlayerEntity player, MemoryShardEntity shard) {
        NbtCompound data = shard.getData();
        if (!data.getBoolean("Stolen") && !data.getBoolean("Bundle")) {
            return false;
        }
        Dreamer d = DreamerState.of(player);
        ServerWorld world = (ServerWorld)shard.getWorld();
        NbtCompound u = of(d);
        if (data.getBoolean("Bundle")) {
            if (!u.getBoolean("bundle")) {
                shard.discard();
                return true;
            }
            u.remove("bundle");
            give(player, new ItemStack(ModItems.DREAM, BUNDLE_DREAMS));
            // and a scrap of someone's dream that he had on him
            EntityType<?>[] whose = {EntityType.VILLAGER, EntityType.SHEEP, EntityType.COW, EntityType.WOLF, EntityType.CAT, EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER,
                EntityType.CREEPER, EntityType.ENDERMAN, EntityType.PILLAGER, EntityType.DROWNED};
            give(player, DreamFragmentItem.of(whose[player.getRandom().nextInt(whose.length)]));
            d.bump("uninvited_bundles", 1);
            player.sendMessage(Text.translatable("message.dreamrift.uninvited.bundle").formatted(Formatting.LIGHT_PURPLE), true);
            speak(player, keeper(player), "bundle");
        } else {
            String kind = data.getString("Kind");
            NbtList stolen = u.getList("stolen", NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < stolen.size(); i++) {
                if (stolen.getCompound(i).getString("Kind").equals(kind)) {
                    stolen.remove(i);
                    break;
                }
            }
            u.put("stolen", stolen);
            d.bump("uninvited_recovered", 1);
            player.sendMessage(Text.translatable("message.dreamrift.uninvited.taken_back", Text.translatable("item.dreamrift.memory_shard." + kind)).formatted(Formatting.LIGHT_PURPLE), true);
            speak(player, keeper(player), "taken_back");
        }
        world.spawnParticles(ModParticles.DREAM_DUST, shard.getX(), shard.getY() + 0.3, shard.getZ(), 16, 0.2, 0.3, 0.2, 0.02);
        world.playSound(null, shard.getBlockPos(), ModSounds.SHARD_TAKE, SoundCategory.PLAYERS, 1.0F, 1.0F);
        shard.discard();
        Sonnik.learn(player, "uninvited");
        return true;
    }

    private static void give(ServerPlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) {
            ItemEntity dropped = player.dropItem(stack, false);
            if (dropped != null) {
                dropped.setPickupDelay(0);
            }
        }
    }

    /** A seed of nightmare is left in his dream: he is answered in kind, and has his own sleep to mind for a long while. */
    public static boolean seed(ServerPlayerEntity player, Dreamer d) {
        NbtCompound u = of(d);
        if (u.getBoolean("seeded")) {
            player.sendMessage(Text.translatable("message.dreamrift.uninvited.seeded_already").formatted(Formatting.GRAY), true);
            return false;
        }
        u.putBoolean("seeded", true);
        putOff(d, SEED_AWAY + player.getRandom().nextInt(3));
        d.bump("uninvited_seeded", 1);
        player.sendMessage(Text.translatable("message.dreamrift.uninvited.seeded").formatted(Formatting.DARK_RED), true);
        speak(player, keeper(player), "seeded");
        Sonnik.learn(player, "uninvited");
        return true;
    }

    /** What is said in the morning of what he did in the night, beyond what is said of any guest. */
    static void morning(ServerPlayerEntity host, Dreamer hd, List<String> notes) {
        for (String s : notes) {
            if (s.equals("uninvited_turned") || s.equals("uninvited_rung") || s.equals("uninvited_seized") || s.equals("uninvited_seed_failed")) {
                host.sendMessage(Text.translatable("message.dreamrift.morning." + s).formatted(Formatting.LIGHT_PURPLE), false);
            }
        }
        if (robbed(hd)) {
            host.sendMessage(Text.translatable("message.dreamrift.morning.robbed").formatted(Formatting.GRAY), false);
        }
    }

    public static void reset() {
        VISITS.clear();
        for (UninvitedEntity body : BODIES.values()) {
            body.discard();
        }
        BODIES.clear();
        forced = null;
        forcedSeed = null;
    }
}
