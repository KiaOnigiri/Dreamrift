package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.DreamFireflyEntity;
import com.windykindy49.dreamrift.entity.LostDreamEntity;
import com.windykindy49.dreamrift.entity.PasserbyEntity;
import com.windykindy49.dreamrift.entity.SandmanEntity;
import com.windykindy49.dreamrift.entity.SkyWhaleEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

/**
 * Who lives on the common plane, and where they come from. Nothing here is kept in the world between visits: wherever a walker is, the
 * plane around them is peopled anew. Fireflies gather where there are rifts; passers-by walk the streams; where the streams are
 * far from the sleepers, nightmares wander; whales ply the gaps between streams; lost dreams stray near the rifts they belong to; and
 * the Sandman stands at each of his stalls.
 */
public final class PlaneLife {
    /** How many of each there may be around one walker. */
    public static final int FIREFLIES = 6, PASSERS = 3;
    /** A whale's way across the void is no shorter and no longer than this. */
    public static final int GAP_MIN = 30, GAP_MAX = 150;
    private static final int REGION = 192;
    private static final Map<Long, Optional<BlockPos[]>> ROUTES = new HashMap<>();
    private static long routesFor;
    private static final Map<Long, SkyWhaleEntity> WHALES = new HashMap<>();
    /** The ways whales take only in a migration, through the parts of the plane that have no whale of their own. */
    private static final Map<Long, Optional<BlockPos[]>> MIGRANT_ROUTES = new HashMap<>();
    /** Sleepers whose dream has already had its chance to stray this sleep of theirs. */
    private static final Set<UUID> STRAYED = new HashSet<>();

    private PlaneLife() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(PlaneLife::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            ROUTES.clear();
            MIGRANT_ROUTES.clear();
            WHALES.clear();
            STRAYED.clear();
        });
    }

    private static void tick(MinecraftServer server) {
        ServerWorld plane = Plane.world(server);
        if (plane != null && server.getTicks() % 20 == 3 && !plane.getPlayers().isEmpty()) {
            PlanePlaces.sweep(plane);
        }
        if (plane == null || server.getTicks() % 40 != 7) {
            return;
        }
        STRAYED.removeIf(u -> !Plane.has(u));
        WHALES.values().removeIf(Entity::isRemoved);
        if (!Nights.is(server, Nights.MIGRATION)) {
            // the migration is over: the gardens are gone, and so are the whales that came only with it. One goes when it next lies at a bank
            // with no one on it or near it: never from under anyone, and never in the middle of its way
            for (java.util.Iterator<SkyWhaleEntity> it = WHALES.values().iterator(); it.hasNext();) {
                SkyWhaleEntity whale = it.next();
                if (whale.garden() > 0) {
                    whale.setGarden(0);
                }
                if (whale.migrant && whale.getPassengerList().isEmpty() && whale.docked(plane.getTime())
                    && plane.getClosestPlayer(whale.getX(), whale.deck(), whale.getZ(), 14.0, false) == null) {
                    whale.discard();
                    it.remove();
                }
            }
        }
        for (ServerPlayerEntity player : plane.getPlayers()) {
            if (SleepManager.isAsleep(player) && !player.isSpectator()) {
                around(plane, player);
            }
        }
    }

    private static <T extends Entity> int count(ServerWorld plane, Class<T> type, ServerPlayerEntity player, double reach, java.util.function.Predicate<T> which) {
        return plane.getEntitiesByClass(type, new Box(player.getBlockPos()).expand(reach, 48.0, reach), which).size();
    }

    /** A spot on a stream at about this distance from the walker, that is loaded and can be stood on. */
    public static BlockPos onStream(ServerWorld plane, double x, double z, double near, double far, Random random) {
        for (int n = 0; n < 8; n++) {
            double a = random.nextDouble() * Math.PI * 2.0, d = near + random.nextDouble() * (far - near);
            BlockPos on = PlaneField.nearestStream((int)Math.floor(x + Math.cos(a) * d), (int)Math.floor(z + Math.sin(a) * d), 10);
            if (on == null || !plane.isChunkLoaded(on.getX() >> 4, on.getZ() >> 4)) {
                continue;
            }
            double dx = on.getX() + 0.5 - x, dz = on.getZ() + 0.5 - z;
            if (dx * dx + dz * dz < near * near * 0.6) {
                continue;
            }
            BlockPos feet = on.up();
            if (!plane.getBlockState(on).isAir() && plane.getBlockState(feet).getCollisionShape(plane, feet).isEmpty() && plane.getBlockState(feet.up()).getCollisionShape(plane, feet.up()).isEmpty()) {
                return feet;
            }
        }
        return null;
    }

    private static void around(ServerWorld plane, ServerPlayerEntity player) {
        Random random = player.getRandom();
        double x = player.getX(), z = player.getZ();
        int zone = PlaneField.zone(x, z);
        // one who stands on an island for the first time has met the islands
        for (PlaneField.Island island : PlaneField.islands((int)x - 24, (int)z - 24, (int)x + 24, (int)z + 24)) {
            double ix = island.x() + 0.5 - x, iz = island.z() + 0.5 - z;
            if (ix * ix + iz * iz <= (double)island.radius() * island.radius()) {
                com.windykindy49.dreamrift.core.Sonnik.learn(player, "islands");
            }
        }
        // fireflies: only where there is a rift to show the way to
        BlockPos rift = Plane.nearestRift(x, z, 128.0);
        if (rift != null && count(plane, DreamFireflyEntity.class, player, 64.0, f -> !f.isDark()) < FIREFLIES) {
            BlockPos at = random.nextInt(3) == 0 && rift.isWithinDistance(player.getPos(), 64.0) ? rift : onStream(plane, x, z, 6.0, 22.0, random);
            if (at != null && plane.isChunkLoaded(at.getX() >> 4, at.getZ() >> 4)) {
                DreamFireflyEntity fly = ModEntities.DREAM_FIREFLY.create(plane);
                fly.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 1.0 + random.nextDouble(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
                plane.spawnEntity(fly);
            }
        }
        if (!plane.getEntitiesByClass(DreamFireflyEntity.class, player.getBoundingBox().expand(8.0), f -> true).isEmpty()) {
            com.windykindy49.dreamrift.core.Sonnik.learn(player, "fireflies");
        }
        // a letter in a bottle, once in a long while, from up the stream
        Bottles.around(plane, player, random);
        // passers-by, now and then, some way off
        if (random.nextInt(4) == 0 && count(plane, PasserbyEntity.class, player, 64.0, p -> true) < PASSERS) {
            BlockPos at = onStream(plane, x, z, 22.0, 40.0, random);
            if (at != null) {
                PasserbyEntity walker = ModEntities.PASSERBY.create(plane);
                walker.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
                plane.spawnEntity(walker);
            }
        }
        // wandering nightmares: next to none in the lower reaches, one at a time in the middle, packs further up; more of them under a new moon
        boolean dark = WanderingNightmareEntity.newMoon(plane);
        int have = count(plane, WanderingNightmareEntity.class, player, 80.0, n -> true);
        // in the Source there are more of them the deeper one is, they come oftener, and deep in it a pack has one more
        int deep = Source.level(x, z);
        int most = zone == 0 ? (dark ? 1 : 0) : zone == 1 ? (dark ? 2 : 1) : (dark ? 4 : 3) + Source.more(deep);
        int odds = zone == 0 ? 150 : zone == 1 ? 40 : Math.max(8, 18 - deep);
        if (have < most && random.nextInt(odds) == 0) {
            int pack = zone >= 2 ? 2 + random.nextInt(2) + (deep >= 4 ? 1 : 0) : 1;
            BlockPos at = onStream(plane, x, z, 30.0, 48.0, random);
            // never by a quiet backwater: they do not come there
            if (at != null && PlaneField.backwaterNear(at.getX() + 0.5, at.getZ() + 0.5, 10.0) != null) {
                at = null;
            }
            for (int n = 0; n < pack && at != null && have + n < most; n++) {
                wanderer(plane, at, dark);
            }
        }
        // a lost dream: the dream of a sleeper near by may have strayed from its rift
        for (Map.Entry<UUID, BlockPos> e : Plane.sleepers().entrySet()) {
            BlockPos home = e.getValue();
            if (!home.isWithinDistance(player.getPos(), 96.0) || !STRAYED.add(e.getKey()) || random.nextInt(5) != 0) {
                continue;
            }
            LivingEntity sleeper = Plane.sleeper(plane.getServer(), e.getKey());
            BlockPos at = onStream(plane, home.getX(), home.getZ(), 24.0, 44.0, random);
            if (sleeper != null && at != null) {
                stray(plane, at, sleeper);
            }
        }
        // the whale of this part of the plane, if a way for one lies near. In a migration they come through every part, with gardens on their backs
        boolean migration = Nights.is(plane.getServer(), Nights.MIGRATION);
        long night = Nights.night(plane.getServer());
        // a way may have its berth just over the border in the next part of the plane: the whale that comes is the one whose berth lies nearest, of this part and those about it
        long key = region(x, z);
        BlockPos[] route = null;
        boolean migrant = false;
        double nearest = Double.MAX_VALUE;
        for (int rz = -1; rz <= 1; rz++) {
            for (int rx = -1; rx <= 1; rx++) {
                long k = region(x + rx * REGION, z + rz * REGION);
                BlockPos[] way = route(k);
                boolean guest = false;
                if (way == null && migration) {
                    way = migrantRoute(k);
                    guest = true;
                }
                if (way != null) {
                    double far = Math.min(way[0].getSquaredDistance(player.getPos()), way[1].getSquaredDistance(player.getPos()));
                    if (far < nearest) {
                        nearest = far;
                        key = k;
                        route = way;
                        migrant = guest;
                    }
                }
            }
        }
        SkyWhaleEntity here = WHALES.get(key);
        if (route != null && here == null && Math.min(route[0].getSquaredDistance(player.getPos()), route[1].getSquaredDistance(player.getPos())) < 180.0 * 180.0) {
            SkyWhaleEntity whale = ModEntities.SKY_WHALE.create(plane);
            whale.setRoute(route[0], route[1], 0L);
            whale.migrant = migrant;
            if (plane.isChunkLoaded(whale.getBlockX() >> 4, whale.getBlockZ() >> 4) && plane.spawnEntity(whale)) {
                WHALES.put(key, whale);
                here = whale;
            }
        }
        if (here != null && migration && here.sown != night) {
            here.sown = night;
            here.setGarden(SkyWhaleEntity.GARDEN_FULL);
        }
        // the Sandman at his stalls
        for (PlaneField.Island island : PlaneField.islands((int)x - 72, (int)z - 72, (int)x + 72, (int)z + 72)) {
            if (island.kind() != PlaneField.SHOP || !plane.isChunkLoaded(island.x() >> 4, island.z() >> 4)) {
                continue;
            }
            BlockPos stall = new BlockPos(island.x(), PlaneField.level(island) + 1, island.z());
            if (plane.getEntitiesByClass(SandmanEntity.class, new Box(stall).expand(16.0), s -> s.keepsStall()).isEmpty()) {
                SandmanEntity sandman = ModEntities.SANDMAN.create(plane);
                sandman.refreshPositionAndAngles(stall.getX() + 0.5, stall.getY(), stall.getZ() + 0.5, 180.0F, 0.0F);
                sandman.keepStall(stall);
                plane.spawnEntity(sandman);
            }
        }
        // on the shoals of the lost: the one who trades in what fell into the void, and the dreams that have washed up
        for (PlaneField.Island island : PlaneField.islands((int)x - 72, (int)z - 72, (int)x + 72, (int)z + 72)) {
            if (island.kind() != PlaneField.SHOAL || !plane.isChunkLoaded(island.x() >> 4, island.z() >> 4) || !PlanePlaces.stands(island)) {
                continue;
            }
            BlockPos stall = new BlockPos(island.x(), PlaneField.level(island) + 1, island.z());
            if (plane.getEntitiesByClass(SandmanEntity.class, new Box(stall).expand(16.0), SandmanEntity::tradesLost).isEmpty()) {
                SandmanEntity trader = ModEntities.SANDMAN.create(plane);
                trader.refreshPositionAndAngles(stall.getX() + 0.5, stall.getY(), stall.getZ() + 0.5, 180.0F, 0.0F);
                trader.keepStall(stall);
                trader.tradeLost();
                plane.spawnEntity(trader);
            }
            if (random.nextInt(3) == 0) {
                PlanePlaces.strew(plane, island);
            }
        }
        // the quiet backwaters: on some nights the Sandman comes to one and stands on the still water
        for (PlaneField.Backwater pool : PlaneField.backwaters((int)x - 72, (int)z - 72, (int)x + 72, (int)z + 72)) {
            BlockPos stall = new BlockPos(pool.x() + 2, PlaneField.level(pool) + 1, pool.z());
            if (!plane.isChunkLoaded(stall.getX() >> 4, stall.getZ() >> 4) || stall.getSquaredDistance(player.getPos()) > 80.0 * 80.0) {
                continue;
            }
            boolean comes = sandmanComes(pool, night);
            List<SandmanEntity> there = plane.getEntitiesByClass(SandmanEntity.class, new Box(stall).expand(pool.radius() + 4.0), s -> s.getCommandTags().contains(AT_BACKWATER));
            if (comes && there.isEmpty() && !plane.getBlockState(stall.down()).isAir()) {
                SandmanEntity sandman = ModEntities.SANDMAN.create(plane);
                sandman.refreshPositionAndAngles(stall.getX() + 0.5, stall.getY(), stall.getZ() + 0.5, 180.0F, 0.0F);
                sandman.keepStall(stall);
                sandman.addCommandTag(AT_BACKWATER);
                plane.spawnEntity(sandman);
            } else if (!comes) {
                for (SandmanEntity sandman : there) {
                    if (!sandman.hasCustomer()) {
                        sandman.discard();
                    }
                }
            }
            if (pool.covers(x, z)) {
                com.windykindy49.dreamrift.core.Sonnik.learn(player, "backwater");
            }
        }
    }

    public static final String AT_BACKWATER = "dreamrift.backwater";

    /** Whether the Sandman comes to this backwater on this night: to each on one night in two. */
    public static boolean sandmanComes(PlaneField.Backwater pool, long night) {
        return Math.floorMod(PlaneField.hash(PlaneField.salt + 331 + night, pool.x(), pool.z()) >> 12, 2L) == 0L;
    }

    /** Puts a wandering nightmare here. Under a new moon it is stronger. */
    public static WanderingNightmareEntity wanderer(ServerWorld plane, BlockPos at, boolean strong) {
        WanderingNightmareEntity beast = ModEntities.WANDERING_NIGHTMARE.create(plane);
        beast.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, plane.random.nextFloat() * 360.0F, 0.0F);
        if (strong) {
            beast.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(60.0);
            beast.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(8.0);
            beast.setHealth(60.0F);
        }
        Source.harden(beast);
        plane.spawnEntity(beast);
        return beast;
    }

    /** Puts the strayed dream of this sleeper here. */
    public static LostDreamEntity stray(ServerWorld plane, BlockPos at, LivingEntity sleeper) {
        LostDreamEntity lost = ModEntities.LOST_DREAM.create(plane);
        lost.setup(sleeper.getType(), sleeper.getUuid());
        lost.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, plane.random.nextFloat() * 360.0F, 0.0F);
        plane.spawnEntity(lost);
        return lost;
    }

    // ------------------------------------------------------------------------------------------------ the ways of the whales

    public static long region(double x, double z) {
        return ((long)Math.floorDiv((int)Math.floor(x), REGION) << 32) ^ (Math.floorDiv((int)Math.floor(z), REGION) & 0xFFFFFFFFL);
    }

    private static boolean land(List<PlaneField.Island> islands, int x, int z) {
        for (PlaneField.Island i : islands) {
            if (i.covers(x, z)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The way of the whale of this part of the plane: the two spots where its middle lies when it is at one bank and at the other,
     * or null if no gap here is worth a whale. It runs straight along a line of the compass, across empty air only, from the edge of
     * one stream to the edge of another.
     */
    public static BlockPos[] route(long key) {
        if (routesFor != PlaneField.salt) {
            ROUTES.clear();
            MIGRANT_ROUTES.clear();
            WHALES.clear();
            routesFor = PlaneField.salt;
        }
        return ROUTES.computeIfAbsent(key, k -> Optional.ofNullable(think((int)(k >> 32), (int)(long)k, false))).orElse(null);
    }

    /** The way a whale takes through a part of the plane that has none of its own, when they migrate. */
    public static BlockPos[] migrantRoute(long key) {
        if (route(key) != null) {
            return null;
        }
        return MIGRANT_ROUTES.computeIfAbsent(key, k -> Optional.ofNullable(think((int)(k >> 32), (int)(long)k, true))).orElse(null);
    }

    public static BlockPos[] routeAt(double x, double z) {
        return route(region(x, z));
    }

    private static BlockPos[] think(int rx, int rz, boolean migrating) {
        long h = PlaneField.hash(PlaneField.salt + 707, rx, rz);
        // whales are few: one part of the plane in three has one. Only in a migration do they come through the others
        if (Math.floorMod(h >> 20, 3L) != 0L != migrating) {
            return null;
        }
        Random random = Random.create(h);
        int half = (int)Math.ceil(SkyWhaleEntity.WIDTH / 2.0);
        for (int n = 0; n < 40; n++) {
            int px = rx * REGION + random.nextInt(REGION), pz = rz * REGION + random.nextInt(REGION);
            BlockPos s = PlaneField.nearestStream(px, pz, 48);
            if (s == null) {
                continue;
            }
            for (Direction dir : Direction.Type.HORIZONTAL) {
                BlockPos[] way = across(s, dir, GAP_MIN);
                if (way != null) {
                    return way;
                }
            }
        }
        return null;
    }

    /**
     * The way of a whale from the bank of the stream at {@code s} straight across the void in a direction to the bank of the next
     * stream: {its berth at this bank, its berth at that one}. Null if the gap is too narrow or too wide, or if anything lies in it.
     */
    public static BlockPos[] across(BlockPos s, Direction dir, int least) {
        int half = (int)Math.ceil(SkyWhaleEntity.WIDTH / 2.0);
        List<PlaneField.Island> islands = PlaneField.islands(s.getX() - GAP_MAX - 40, s.getZ() - GAP_MAX - 40, s.getX() + GAP_MAX + 40, s.getZ() + GAP_MAX + 40);
        int dx = dir.getOffsetX(), dz = dir.getOffsetZ();
        // off the stream: the first empty spot beyond its edge
        int ax = s.getX(), az = s.getZ(), guard = 0;
        while (PlaneField.stream(ax, az) && guard++ < 12) {
            ax += dx;
            az += dz;
        }
        if (PlaneField.stream(ax, az) || land(islands, ax, az)) {
            return null;
        }
        // across: empty air along the line, till the next stream
        int gap = 0;
        while (gap <= GAP_MAX && !PlaneField.stream(ax + dx * gap, az + dz * gap) && !land(islands, ax + dx * gap, az + dz * gap)) {
            gap++;
        }
        if (gap < least || gap > GAP_MAX || !PlaneField.stream(ax + dx * gap, az + dz * gap)) {
            return null;
        }
        // and room for its body on both sides of the line: no island anywhere beside it, and no stream but near the two banks
        boolean clear = true;
        int banks = Math.min(12, gap / 2);
        for (int g = 0; g < gap && clear; g++) {
            for (int side = -half - 1; side <= half + 1 && clear; side++) {
                int qx = ax + dx * g + dz * side, qz = az + dz * g + dx * side;
                clear = !land(islands, qx, qz) && (g < banks || g >= gap - banks || !PlaneField.stream(qx, qz));
            }
        }
        int bx = ax + dx * (gap - 1), bz = az + dz * (gap - 1);
        // nor through the first dream, far up, nor past the last pier
        if (!clear || FirstDream.crosses(ax, az, bx, bz, half + 8.0)) {
            return null;
        }
        return new BlockPos[]{new BlockPos(ax + dx * (half - 1), PlaneField.level(ax + dx * (half - 1), az + dz * (half - 1)), az + dz * (half - 1)), new BlockPos(bx - dx * (half - 1), PlaneField.level(bx - dx * (half - 1), bz - dz * (half - 1)), bz - dz * (half - 1))};
    }

    /** The narrowest gap a called whale will carry one over. */
    public static final int FERRY_MIN = 12;

    /**
     * A whale is called to carry one over the void the way one faces: it lies at this bank a little while, crosses, waits at the far
     * bank and is gone. Returns it, or null if there is no bank over there for it to swim to.
     */
    public static SkyWhaleEntity ferry(ServerWorld plane, ServerPlayerEntity player, Direction dir) {
        BlockPos s = PlaneField.nearestStream(player.getBlockX(), player.getBlockZ(), 6);
        BlockPos[] way = s == null ? null : across(s, dir, FERRY_MIN);
        if (way == null) {
            return null;
        }
        SkyWhaleEntity whale = ModEntities.SKY_WHALE.create(plane);
        // it has just come in: five seconds at this bank, then over
        whale.setRoute(way[0], way[1], plane.getTime() - (SkyWhaleEntity.DOCK - 100));
        whale.ferry = true;
        if (!plane.spawnEntity(whale)) {
            return null;
        }
        plane.playSound(null, whale.getX(), whale.deck(), whale.getZ(), ModSounds.WHALE_SONG, SoundCategory.NEUTRAL, 3.0F, 1.15F);
        return whale;
    }

    /** One who has the last star of the Wanderer calls a whale, once a sleep: crouching, an empty hand laid on the stream. Returns whether one came. */
    public static boolean call(ServerPlayerEntity player) {
        if (!(player.getWorld() instanceof ServerWorld plane) || !Plane.is(plane) || !SleepManager.isDreaming(player)) {
            return false;
        }
        Dreamer d = DreamerState.of(player);
        if (!com.windykindy49.dreamrift.core.Stars.has(d, "wanderer", 5)) {
            return false;
        }
        if (d.memory.getLong("whale_called") == d.sleepStart + 1) {
            player.sendMessage(Text.translatable("message.dreamrift.whale.called_already").formatted(Formatting.GRAY), true);
            return false;
        }
        SkyWhaleEntity whale = ferry(plane, player, player.getHorizontalFacing());
        if (whale == null) {
            player.sendMessage(Text.translatable("message.dreamrift.whale.nowhere").formatted(Formatting.GRAY), true);
            return false;
        }
        d.memory.putLong("whale_called", d.sleepStart + 1);
        d.bump("whales_called", 1);
        player.sendMessage(Text.translatable("message.dreamrift.whale.called").formatted(Formatting.AQUA), true);
        return true;
    }
}
