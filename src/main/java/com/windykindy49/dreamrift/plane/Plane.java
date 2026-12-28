package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The common plane as a place one is in: how a dreamer breaks out of their own dream onto it, where they come out, the rift that leads
 * back, the thread of light from a rift to the nearest stream, and what the plane does to those who walk it.
 */
public final class Plane {
    public static final RegistryKey<World> WORLD = RegistryKey.of(RegistryKeys.WORLD, Dreamrift.id("plane"));
    /** What breaking the edge of a dream costs: so many dreams, and this long with the needle, in ticks. */
    public static int BREACH_DREAMS = 8, BREACH_TICKS = 600;
    /** How near the edge of the dream one has to stand to work on it. */
    public static double BREACH_REACH = 9.0;
    private static final Map<UUID, Integer> STEPPED = new HashMap<>();
    /** A dream one has gone into from the plane is laid this many plots away from one's own. */
    public static final int AWAY = 8192;
    /** How far around a walker the rifts of sleeping creatures are opened, and how many at most. */
    public static int RIFT_REACH = 96, RIFTS_NEAR = 10;
    /** Where the rift of each sleeping creature hangs. */
    private static final Map<UUID, BlockPos> SLEEPERS = new HashMap<>();
    /** Where each dreamer's own rift hangs on the plane, for as long as they sleep. */
    private static final Map<UUID, BlockPos> OWN = new HashMap<>();

    private Plane() {
    }

    public static boolean is(World world) {
        return world != null && world.getRegistryKey() == WORLD;
    }

    public static ServerWorld world(MinecraftServer server) {
        return server.getWorld(WORLD);
    }

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            PlaneField.salt = server.getSaveProperties().getGeneratorOptions().getSeed();
            PlaneField.relief = false;
            PlaneField.torn = false;
            STEPPED.clear();
            OWN.clear();
            SLEEPERS.clear();
            COMING.clear();
        });
        // whether the plane rises and falls is settled as the upper world opens, before the plane itself is: every chunk of it is then laid one way
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents.LOAD.register((server, world) -> {
            if (world.getRegistryKey() == World.OVERWORLD) {
                // -Ddreamrift.relief=0 or =1 on the server's command line overrides what the world remembers
                String forced = System.getProperty("dreamrift.relief");
                PlaneField.relief = forced != null ? forced.equals("1") || forced.equalsIgnoreCase("true")
                    : com.windykindy49.dreamrift.core.DreamerState.of(world).relief();
                // and so is whether its far streams are narrow and torn (-Ddreamrift.torn=0 or =1 overrides)
                String tornForced = System.getProperty("dreamrift.torn");
                PlaneField.torn = tornForced != null ? tornForced.equals("1") || tornForced.equalsIgnoreCase("true")
                    : com.windykindy49.dreamrift.core.DreamerState.of(world).torn();
                Dreamrift.LOG.info("The plane of dreams " + (PlaneField.relief ? "rises and falls" : "lies flat") + " in this world; its upper reaches are " + (PlaneField.torn ? "narrow and torn" : "whole"));
            }
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> Net.pairings(player));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            Net.planeSalt(handler.player, PlaneField.salt);
            Net.numbers(handler.player);
        });
        // (in a world begun before 1.1.0 the light of the streams stood still)
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            if (is(world)) {
                com.windykindy49.dreamrift.block.PlaneBlocks.Glaze.wake(chunk);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(Plane::tick);
        // the surface of a stream is not a thing one can take
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> !(is(world) && state.isOf(ModBlocks.DREAM_GLAZE) && !player.isCreative()));
    }

    private static void tick(MinecraftServer server) {
        ServerWorld plane = world(server);
        if (plane == null) {
            return;
        }
        for (java.util.Iterator<Coming> it = COMING.values().iterator(); it.hasNext();) {
            Coming c = it.next();
            if (server.getTicks() > c.until) {
                c.ground.letGo();
                it.remove();
            } else {
                c.ground.tick();
            }
        }
        if (server.getTicks() % 20 == 7 && DreamWorld.world(server) != null) {
            // whoever comes near the way out of their dream is on their way to the plane
            for (ServerPlayerEntity player : DreamWorld.world(server).getPlayers()) {
                if (!DreamWorld.world(server).getEntitiesByClass(RiftEntity.class, player.getBoundingBox().expand(28.0), r -> r.getKind() == RiftEntity.RETURN && !r.isFading() && player.getUuid().equals(r.getOwner())).isEmpty()) {
                    Dreamer d = DreamerState.of(player);
                    ahead(player, d, d.viaAnchor);
                }
            }
        }
        if (server.getTicks() % 40 == 0) {
            for (ServerPlayerEntity player : plane.getPlayers()) {
                // (land that was laid before the server was last started stands there, and nobody knows yet what the rapids about it are)
                thought(player.getBlockX(), player.getBlockZ());
                if (SleepManager.isAsleep(player)) {
                    // one is lighter here: a leap goes higher and a fall is slow
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 100, 0, true, false, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 100, com.windykindy49.dreamrift.core.Stars.has(player, "wanderer", 4) ? 2 : 1, true, false, false));
                }
            }
            // a rift whose sleeper is no longer asleep closes; one whose sleeper has a bad dream is ragged
            List<RiftEntity> rifts = new ArrayList<>();
            for (Entity e : plane.iterateEntities()) {
                // only the rifts of sleepers: the Eater's work on the plane has no sleeper behind it
                if (e instanceof RiftEntity rift && rift.getKind() <= RiftEntity.RETURN) {
                    rifts.add(rift);
                }
            }
            for (RiftEntity rift : rifts) {
                if (!rift.isFading()) {
                    int look = look(server, rift);
                    UUID owner = rift.getOwner();
                    boolean ofPlayer = owner != null && server.getPlayerManager().getPlayer(owner) != null;
                    if (look < 0) {
                        rift.fade();
                        SLEEPERS.remove(owner);
                    } else if (!ofPlayer && SLEEPERS.putIfAbsent(owner, rift.getBlockPos()) != null && !SLEEPERS.get(owner).equals(rift.getBlockPos())) {
                        // one sleeper, one rift: a second one left over from before is taken away
                        rift.discard();
                    } else {
                        rift.setLook(look);
                    }
                }
            }
            // over every creature asleep in the waking world near where a walker is, a rift opens
            for (ServerPlayerEntity player : plane.getPlayers()) {
                Dreamer d = DreamerState.of(player);
                ServerWorld where = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new net.minecraft.util.Identifier(d.bodyWorld)));
                // the plane lies over the worlds the server has named, and by default over the upper world only
                if (!SleepManager.isAsleep(player) || where == null || !com.windykindy49.dreamrift.core.Rules.mirrors(d.bodyWorld)) {
                    continue;
                }
                int near = 0;
                for (BlockPos at : SLEEPERS.values()) {
                    near += at.getSquaredDistance(player.getX(), at.getY(), player.getZ()) < RIFT_REACH * RIFT_REACH ? 1 : 0;
                }
                // other players asleep with a headboard have rifts like anyone: each hangs where that sleeper's body lies
                for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
                    Dreamer od = DreamerState.of(other);
                    if (other == player || !od.asleep || !od.awakened || OWN.containsKey(other.getUuid()) || !od.bodyWorld.equals(d.bodyWorld)) {
                        continue;
                    }
                    double ox = od.bodyX - player.getX(), oz = od.bodyZ - player.getZ();
                    if (ox * ox + oz * oz < RIFT_REACH * RIFT_REACH) {
                        RiftEntity rift = open(plane, other.getUuid(), other.getGameProfile().getName(), (int)Math.floor(od.bodyX), (int)Math.floor(od.bodyZ));
                        if (rift != null) {
                            OWN.put(other.getUuid(), rift.getBlockPos());
                            rift.setLook(Math.max(0, look(server, rift)));
                        }
                    }
                }
                Box box = new Box(player.getX() - RIFT_REACH, where.getBottomY(), player.getZ() - RIFT_REACH, player.getX() + RIFT_REACH, where.getTopY(), player.getZ() + RIFT_REACH);
                for (MobEntity mob : where.getEntitiesByClass(MobEntity.class, box, m -> m.isAlive() && com.windykindy49.dreamrift.core.Slumber.sleeps(m))) {
                    // no more than so many rifts hang near one walker; but the Uninvited, whom the walker may have come out here to find, is never the one left without
                    if (near >= RIFTS_NEAR && !(mob instanceof com.windykindy49.dreamrift.entity.UninvitedEntity)) {
                        continue;
                    }
                    if (!SLEEPERS.containsKey(mob.getUuid())) {
                        RiftEntity rift = open(plane, mob.getUuid(), mob.getDisplayName().getString(), mob.getBlockX(), mob.getBlockZ());
                        if (rift != null) {
                            SLEEPERS.put(mob.getUuid(), rift.getBlockPos());
                            near++;
                        }
                    }
                }
            }
        }
    }

    /** Where the nearest rift hangs, one's own or another's, within reach of this spot; null if none. */
    public static BlockPos nearestRift(double x, double z, double reach) {
        return nearestRiftBut(x, z, reach, null);
    }

    /** The nearest rift that is not the one named. */
    public static BlockPos nearestRiftBut(double x, double z, double reach, BlockPos not) {
        BlockPos best = null;
        double bestD = reach * reach;
        for (Map<UUID, BlockPos> map : List.of(SLEEPERS, OWN)) {
            for (BlockPos at : map.values()) {
                double dx = at.getX() + 0.5 - x, dz = at.getZ() + 0.5 - z, d = dx * dx + dz * dz;
                if (d < bestD && !at.equals(not)) {
                    bestD = d;
                    best = at;
                }
            }
        }
        return best;
    }

    /** Whether a rift is known over this sleeper. */
    public static boolean has(UUID sleeper) {
        return SLEEPERS.containsKey(sleeper) || OWN.containsKey(sleeper);
    }

    /** The sleeping creatures over whom rifts hang, and where. */
    public static Map<UUID, BlockPos> sleepers() {
        return SLEEPERS;
    }

    /** The sleeping creature a rift belongs to, wherever it lies; null if it is a player's rift, or the creature is gone or awake. */
    public static net.minecraft.entity.LivingEntity sleeper(MinecraftServer server, UUID owner) {
        for (ServerWorld world : server.getWorlds()) {
            Entity e = world.getEntity(owner);
            if (e instanceof net.minecraft.entity.LivingEntity living) {
                return living.isAlive() && com.windykindy49.dreamrift.core.Slumber.sleeps(living) && !(living instanceof ServerPlayerEntity) ? living : null;
            }
        }
        return null;
    }

    /** The rifts of the players who are out on the plane themselves, by whose they are. */
    public static Map<UUID, BlockPos> own() {
        return OWN;
    }

    /** Whose a rift is, as it is told: a player's name, or the kind of creature that sleeps behind it. */
    public static net.minecraft.text.Text nameOf(MinecraftServer server, UUID owner) {
        ServerPlayerEntity player = server.getPlayerManager().getPlayer(owner);
        if (player != null) {
            return player.getName();
        }
        net.minecraft.entity.LivingEntity mob = sleeper(server, owner);
        return mob == null ? net.minecraft.text.Text.literal("?") : mob.getType().getName();
    }

    /** What the rift should look like now; -1 if the one it belongs to is no longer asleep. */
    private static int look(MinecraftServer server, RiftEntity rift) {
        UUID owner = rift.getOwner();
        return owner == null ? -1 : lookOf(server, owner);
    }

    /** What the rift of this sleeper looks like now; -1 if they are no longer asleep. */
    public static int lookOf(MinecraftServer server, UUID owner) {
        ServerPlayerEntity player = server.getPlayerManager().getPlayer(owner);
        if (player != null) {
            // a dream catcher by the bed draws threads across the rift, whatever the dream behind it is like
            return !SleepManager.isAsleep(player) ? -1 : com.windykindy49.dreamrift.core.PlayerDreams.sealed(server, DreamerState.of(player)) ? RiftEntity.SEALED
                : Nightmares.of(owner) != null ? RiftEntity.RAGGED : RiftEntity.QUIET;
        }
        net.minecraft.entity.LivingEntity mob = sleeper(server, owner);
        return mob == null ? -1 : mob instanceof MobEntity m && com.windykindy49.dreamrift.core.Healing.troubled(m) ? RiftEntity.RAGGED : RiftEntity.QUIET;
    }

    // ------------------------------------------------------------------------------------------------ out of one's own dream

    /** Why the edge of the dream cannot be worked on right now, as the end of a message key; null if it can. */
    public static String cannotBreach(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        if (!DreamWorld.isDreamWorld(player.getWorld()) || !SleepManager.isAsleep(player) || !d.hostType.isEmpty() || d.guestOf != null || d.terror != null) {
            return "not_own";
        }
        if (Nightmares.of(player.getUuid()) != null) {
            return "nightmare";
        }
        BlockPos o = DreamWorld.origin(d.plot);
        double dx = player.getX() - (o.getX() + 0.5), dz = player.getZ() - (o.getZ() + 0.5);
        if (Math.sqrt(dx * dx + dz * dz) < DreamWorld.EDGE - BREACH_REACH) {
            return "not_edge";
        }
        if (player.getInventory().count(ModItems.DREAM) < BREACH_DREAMS && !player.isCreative()) {
            return "no_dreams";
        }
        return null;
    }

    /** The work on the edge is loud: everything that walks this dream turns towards it. */
    public static void noise(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        ServerWorld dreams = player.getServerWorld();
        BlockPos o = DreamWorld.origin(d.plot);
        for (MobEntity mob : dreams.getEntitiesByClass(MobEntity.class, new Box(o).expand(DreamWorld.EDGE + 8, 60.0, DreamWorld.EDGE + 8), m -> m instanceof net.minecraft.entity.mob.Monster)) {
            mob.setTarget(player);
        }
        dreams.playSound(null, player.getBlockPos(), ModSounds.EDGE_TEAR, SoundCategory.PLAYERS, 1.6F, 0.8F + dreams.random.nextFloat() * 0.3F);
        Vec3d out = new Vec3d(player.getX() - (o.getX() + 0.5), 0.0, player.getZ() - (o.getZ() + 0.5)).normalize();
        dreams.spawnParticles(ModParticles.EDGE_SHARD, player.getX() + out.x * 1.5, player.getY() + 1.2, player.getZ() + out.z * 1.5, 10, 0.5, 0.8, 0.5, 0.0);
    }

    /** The edge gives way: the price is paid and the dreamer stands on the plane. Returns false if in the meantime it has become impossible. */
    public static boolean breach(ServerPlayerEntity player) {
        if (cannotBreach(player) != null) {
            return false;
        }
        if (!player.isCreative()) {
            int left = BREACH_DREAMS;
            for (int i = 0; i < player.getInventory().size() && left > 0; i++) {
                ItemStack stack = player.getInventory().getStack(i);
                if (stack.isOf(ModItems.DREAM)) {
                    int take = Math.min(left, stack.getCount());
                    stack.decrement(take);
                    left -= take;
                }
            }
        }
        Dreamer d = DreamerState.of(player);
        d.dreamAt = player.getPos();
        // the edge torn by hand opens by one's own rift, wherever one's anchor may stand
        d.viaAnchor = false;
        return enter(player, d);
    }

    /** The rift of this sleeper on the plane, if it is there. */
    public static RiftEntity riftOf(ServerWorld world, UUID owner, int kind) {
        for (Entity e : world.iterateEntities()) {
            if (e instanceof RiftEntity rift && owner.equals(rift.getOwner()) && rift.getKind() == kind && !rift.isFading()) {
                return rift;
            }
        }
        return null;
    }

    /** The ground a dreamer will come out on, asked for before they do: where it was reckoned from, the place itself (null for a maze or an anchor), and until when it is held for them. */
    private static final class Coming {
        private final int fromX, fromZ;
        private final Place place;
        private final com.windykindy49.dreamrift.core.Ground ground;
        private int until;

        private Coming(int fromX, int fromZ, Place place, com.windykindy49.dreamrift.core.Ground ground) {
            this.fromX = fromX;
            this.fromZ = fromZ;
            this.place = place;
            this.ground = ground;
        }
    }

    private static final Map<UUID, Coming> COMING = new HashMap<>();
    private static final net.minecraft.server.world.ChunkTicketType<UUID> AHEAD = net.minecraft.server.world.ChunkTicketType.create("dreamrift_ahead", UUID::compareTo);
    /** (and this one lets go of itself: the ground under a thread) */
    private static final net.minecraft.server.world.ChunkTicketType<net.minecraft.util.math.ChunkPos> THREAD = net.minecraft.server.world.ChunkTicketType.create("dreamrift_thread",
        java.util.Comparator.comparingLong(net.minecraft.util.math.ChunkPos::toLong), 900);

    /**
     * Whoever is about to step onto the plane finds it there: the ground they will come out on is laid while they are still on their way, tearing the edge, walking up to their rift or lying down. Asked
     * for only as they step it is laid all at once, and meanwhile the whole server waits.
     */
    public static void ahead(ServerPlayerEntity player, Dreamer d, boolean byAnchor) {
        MinecraftServer server = player.getServer();
        ServerWorld plane = world(server);
        if (plane == null || d.onPlane) {
            return;
        }
        Coming known = COMING.get(player.getUuid());
        BlockPos at = d.away || d.guestOf != null ? d.planeAt : byAnchor && Anchor.at(d) != null ? Anchor.at(d) : OWN.get(player.getUuid());
        int bx = at != null ? at.getX() : (int)Math.floor(d.bodyX), bz = at != null ? at.getZ() : (int)Math.floor(d.bodyZ);
        if (known != null && known.fromX == bx && known.fromZ == bz) {
            known.until = server.getTicks() + 200;
            return;
        }
        // (whoever has an anchor over there, or a rift, comes out by it: nothing has to be thought out first, and they are asked about once)
        if (!thought(bx, bz) && at == null) {
            return;
        }
        if (known != null) {
            known.ground.letGo();
        }
        Place place = at != null || Maze.at(bx, bz) != null ? null : place(plane, bx, bz);
        net.minecraft.util.math.ChunkPos spot = place == null ? new net.minecraft.util.math.ChunkPos(bx >> 4, bz >> 4) : new net.minecraft.util.math.ChunkPos(place.x >> 4, place.z >> 4);
        Coming coming = new Coming(bx, bz, place, com.windykindy49.dreamrift.core.Ground.keep(plane, AHEAD, spot, spot, 3, player.getUuid()));
        coming.until = server.getTicks() + 200;
        COMING.put(player.getUuid(), coming);
        if (place != null) {
            net.minecraft.util.math.ChunkPos last = spot;
            for (BlockPos p : place.thread) {
                net.minecraft.util.math.ChunkPos c = new net.minecraft.util.math.ChunkPos(p);
                if (!c.equals(last)) {
                    plane.getChunkManager().addTicket(THREAD, c, 1, c);
                    last = c;
                }
            }
        }
    }

    /** Which parts of the plane have been thought out, or are being thought out just now. */
    private static final Map<Long, java.util.concurrent.CompletableFuture<Void>> THOUGHT = new HashMap<>();
    private static long thoughtFor;
    /** (Not one of those that lay the ground and spread the light: on a small server there is but one of them, and all of that would wait.) */
    private static final java.util.concurrent.Executor THINKS = new java.util.concurrent.ThreadPoolExecutor(0, 1, 20L, java.util.concurrent.TimeUnit.SECONDS, new java.util.concurrent.LinkedBlockingQueue<>(), run -> {
        Thread t = new Thread(run, "dreamrift-thinks");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY - 1);
        return t;
    });

    /**
     * Whether it is known already what stands about this spot of the plane. For some parts of it that has to be reckoned out once with all the rapids for five hundred blocks round, and that takes
     * a second or more: it is done beside the game, from when somebody lies down over there, and nobody stands still for it.
     */
    public static boolean thought(int x, int z) {
        if (thoughtFor != PlaneField.salt || THOUGHT.size() > 512) {
            THOUGHT.clear();
            thoughtFor = PlaneField.salt;
        }
        return THOUGHT.computeIfAbsent(net.minecraft.util.math.ChunkPos.toLong(x >> 6, z >> 6), k -> java.util.concurrent.CompletableFuture.runAsync(() -> Waysides.stands(x, z), THINKS)).isDone();
    }

    /** Whether the ground this dreamer will come out on has been asked for. (For checks.) */
    public static boolean awaits(ServerPlayerEntity player) {
        return COMING.containsKey(player.getUuid());
    }

    /** Whether the ground this dreamer will come out on is there already. (For checks.) */
    public static boolean awaited(ServerPlayerEntity player) {
        Coming c = COMING.get(player.getUuid());
        ServerWorld plane = world(player.getServer());
        return c != null && plane.getChunkManager().getWorldChunk((c.place == null ? c.fromX : c.place.x) >> 4, (c.place == null ? c.fromZ : c.place.z) >> 4) != null;
    }

    /** Puts the dreamer on the plane, by their own rift: it hangs where their body lies in the waking world. */
    public static boolean enter(ServerPlayerEntity player, Dreamer d) {
        MinecraftServer server = player.getServer();
        ServerWorld plane = world(server);
        if (plane == null) {
            return false;
        }
        int bx = (int)Math.floor(d.bodyX), bz = (int)Math.floor(d.bodyZ);
        BlockPos at = OWN.get(player.getUuid());
        if (at == null) {
            RiftEntity rift = open(plane, player.getUuid(), player.getGameProfile().getName(), bx, bz);
            if (rift == null) {
                return false;
            }
            at = rift.getBlockPos();
            OWN.put(player.getUuid(), at);
        }
        // one who came by their anchor, or went home through it, comes out beside it and not by their rift
        BlockPos anchor = d.viaAnchor ? Anchor.standing(server, d) : null;
        if (anchor != null) {
            at = anchor;
        } else {
            d.viaAnchor = false;
        }
        plane.getChunk(at);
        BlockPos stand = beside(plane, at);
        if (stand.equals(at) && anchor != null) {
            // nowhere to stand about it: on top of it, then
            stand = at.up();
        }
        boolean first = d.rank < Dreamer.RANK_WALKER;
        d.rank = Math.max(d.rank, Dreamer.RANK_WALKER);
        d.onPlane = true;
        d.viaPlane = false;
        for (Entity e : DreamWorld.world(server).getEntitiesByClass(RiftEntity.class, new Box(DreamWorld.origin(d.plot)).expand(120.0), r -> player.getUuid().equals(r.getOwner()))) {
            e.discard();
        }
        STEPPED.put(player.getUuid(), server.getTicks() + 60);
        Net.fold(player);
        net.minecraft.entity.passive.AbstractHorseEntity steed = com.windykindy49.dreamrift.core.DreamLife.steed(player);
        SleepManager.move(player, plane, stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, player.getYaw(), 0.0F);
        com.windykindy49.dreamrift.core.DreamLife.bring(player, steed);
        plane.playSound(null, stand, ModSounds.RIFT_PASS, SoundCategory.PLAYERS, 1.0F, 1.0F);
        Sonnik.learn(player, "plane");
        if (first) {
            Sonnik.learn(player, "walker");
            Sonnik.learn(player, "streams");
        }
        return true;
    }

    /** A spot to stand on right by a rift. */
    private static BlockPos beside(ServerWorld world, BlockPos rift) {
        // one is not set down within reach of a rift, one's own or another's: standing still there, one would be taken into it again
        List<RiftEntity> rifts = world.getEntitiesByClass(RiftEntity.class, new Box(rift).expand(5.0), r -> !r.isRemoved());
        BlockPos best = null, clear = null;
        for (BlockPos p : BlockPos.iterate(rift.add(-2, -1, -2), rift.add(2, 1, 2))) {
            if (p.getX() == rift.getX() && p.getZ() == rift.getZ()) {
                continue;
            }
            if (world.getBlockState(p).getCollisionShape(world, p).isEmpty() && world.getBlockState(p.up()).getCollisionShape(world, p.up()).isEmpty()
                && !world.getBlockState(p.down()).getCollisionShape(world, p.down()).isEmpty()) {
                if (best == null || p.getSquaredDistance(rift) < best.getSquaredDistance(rift)) {
                    best = p.toImmutable();
                }
                Box body = new Box(p.getX() + 0.2, p.getY(), p.getZ() + 0.2, p.getX() + 0.8, p.getY() + 1.8, p.getZ() + 0.8);
                boolean reached = false;
                for (RiftEntity r : rifts) {
                    reached |= r.getBoundingBox().intersects(body);
                }
                if (!reached && (clear == null || p.getSquaredDistance(rift) < clear.getSquaredDistance(rift))) {
                    clear = p.toImmutable();
                }
            }
        }
        return clear != null ? clear : best == null ? rift : best;
    }

    /**
     * Opens a rift on the plane over (x, z), and lays a thread of light from it to the nearest stream or island, so it can be walked to.
     * Where no stream is near enough to lay a thread to, the rift opens at the nearest stream instead.
     */
    public static RiftEntity open(ServerWorld plane, UUID owner, String name, int x, int z) {
        Coming coming = COMING.get(owner);
        Place place = coming != null && coming.place != null && coming.fromX == x && coming.fromZ == z ? coming.place : place(plane, x, z);
        if (place == null) {
            return null;
        }
        x = place.x;
        z = place.z;
        List<BlockPos> thread = place.thread;
        int base = PlaneField.level(x, z);
        BlockPos at = new BlockPos(x, base + 1, z);
        plane.getChunk(at);
        long[] laid = new long[thread.size()], all = new long[thread.size()];
        int n = 0;
        for (int i = 0; i < thread.size(); i++) {
            BlockPos p = thread.get(i);
            all[i] = p.asLong();
            if (plane.getBlockState(p).isAir()) {
                plane.setBlockState(p, com.windykindy49.dreamrift.block.PlaneBlocks.Glaze.still(p), 3);
                laid[n++] = p.asLong();
            }
        }
        // a rift needs air to hang in: over an island it rises above whatever stands there
        while (at.getY() < base + 12 && !(plane.getBlockState(at).getCollisionShape(plane, at).isEmpty() && plane.getBlockState(at.up()).getCollisionShape(plane, at.up()).isEmpty())) {
            at = at.up();
        }
        RiftEntity rift = ModEntities.RIFT.create(plane);
        rift.setup(owner, name, RiftEntity.TO_DREAM);
        rift.setThread(java.util.Arrays.copyOf(laid, n));
        rift.setPath(all);
        rift.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        plane.spawnEntity(rift);
        return rift;
    }

    /** Where a rift comes to hang, and the thread that leads from it to the plane itself. */
    private record Place(int x, int z, List<BlockPos> thread) {
    }

    /** Where a rift over (x, z) would hang: all of it is reckoned, and nothing of the plane has to be there for it but a maze. Null if there is nowhere. */
    private static Place place(ServerWorld plane, int x, int z) {
        // over a maze a rift hangs in the nearest passage, not on top of a wall
        BlockPos passage = Maze.passage(plane, x, z);
        if (passage != null) {
            x = passage.getX();
            z = passage.getZ();
        }
        // on a column where something stands by the wayside a rift does not open: it opens on the stream beside it
        if (Waysides.stands(x, z)) {
            BlockPos beside = PlaneField.nearestStream(x, z, 16);
            if (beside != null) {
                x = beside.getX();
                z = beside.getZ();
            }
        }
        // nor on a stream or an island that lies adrift, where nothing leads on: it opens on the nearest stream that is of the plane itself
        if (PlaneField.adrift(x, z)) {
            BlockPos way = PlaneField.nearestWay(x, z, 512);
            if (way != null) {
                x = way.getX();
                z = way.getZ();
            }
        }
        List<BlockPos> thread = thread(x, z);
        if (thread == null) {
            BlockPos near = PlaneField.nearestWay(x, z, 512);
            if (near == null) {
                return null;
            }
            x = near.getX();
            z = near.getZ();
            thread = List.of();
        }
        return new Place(x, z, thread);
    }

    private record Node(int x, int z, int cost, int score) {
    }

    /**
     * The way a thread of light takes from (x, z) to the nearest stream or island: through the void only, never through an island, one
     * block wide, with no step in it that cannot be walked. Empty if the spot already lies on a stream or an island; null if nothing is
     * within reach.
     */
    public static List<BlockPos> thread(int x, int z) {
        int reach = 160;
        List<PlaneField.Island> islands = PlaneField.islands(x - reach, z - reach, x + reach, z + reach);
        if (PlaneField.stream(x, z) || land(islands, x, z)) {
            return List.of();
        }
        // (to a stream of the plane itself: one that lies adrift is walked over like any other, but the thread does not end on it)
        BlockPos goal = PlaneField.nearestWay(x, z, reach);
        if (goal == null) {
            return null;
        }
        // a thread does not run straight like a ruled line: it wanders a little, the way water finds its way, and so two threads from
        // neighbours tend to run into one another like tributaries
        PriorityQueue<Node> open = new PriorityQueue<>((a, b) -> a.score != b.score ? Integer.compare(a.score, b.score) : Integer.compare(b.cost, a.cost));
        Map<Long, Long> from = new HashMap<>();
        Map<Long, Integer> best = new HashMap<>();
        java.util.Set<Long> done = new java.util.HashSet<>();
        long start = BlockPos.asLong(x, 0, z);
        from.put(start, start);
        best.put(start, 0);
        open.add(new Node(x, z, 0, 10 * (Math.abs(goal.getX() - x) + Math.abs(goal.getZ() - z))));
        int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!open.isEmpty() && done.size() < 60000) {
            Node at = open.poll();
            long here = BlockPos.asLong(at.x, 0, at.z);
            if (!done.add(here)) {
                continue;
            }
            boolean ashore = PlaneField.stream(at.x, at.z) || land(islands, at.x, at.z);
            if (ashore && !PlaneField.adrift(at.x, at.z)) {
                // there: the thread is everything walked through on the way, not the bank itself
                List<BlockPos> path = new ArrayList<>();
                long step = from.get(here);
                while (true) {
                    path.add(new BlockPos(BlockPos.unpackLongX(step), PlaneField.level(BlockPos.unpackLongX(step), BlockPos.unpackLongZ(step)), BlockPos.unpackLongZ(step)));
                    if (step == start) {
                        break;
                    }
                    step = from.get(step);
                }
                java.util.Collections.reverse(path);
                return path;
            }
            for (int[] s : sides) {
                int nx = at.x + s[0], nz = at.z + s[1];
                if (Math.abs(nx - x) > reach || Math.abs(nz - z) > reach) {
                    continue;
                }
                long key = BlockPos.asLong(nx, 0, nz);
                if (done.contains(key)) {
                    continue;
                }
                // round whatever stands by the wayside, never through it; and never over an island that lies adrift, where things may stand in the way
                if (Waysides.stands(nx, nz) || land(islands, nx, nz) && PlaneField.adrift(nx, nz)) {
                    continue;
                }
                int cost = at.cost + 10 + (int)(Math.abs(PlaneField.noise(PlaneField.salt ^ 0x7A11L, nx / 6.0, nz / 6.0)) * 26.0);
                Integer known = best.get(key);
                if (known == null || cost < known) {
                    best.put(key, cost);
                    from.put(key, here);
                    open.add(new Node(nx, nz, cost, cost + 10 * (Math.abs(goal.getX() - nx) + Math.abs(goal.getZ() - nz))));
                }
            }
        }
        return null;
    }

    private static boolean land(List<PlaneField.Island> islands, int x, int z) {
        for (PlaneField.Island i : islands) {
            if (i.covers(x, z)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------ rifts

    /** Someone has walked into a rift. */
    public static void step(ServerPlayerEntity player, RiftEntity rift) {
        MinecraftServer server = player.getServer();
        Integer until = STEPPED.get(player.getUuid());
        if (until != null && server.getTicks() < until || !SleepManager.isAsleep(player) || rift.isFading()) {
            return;
        }
        if (rift.getKind() == RiftEntity.DEEPER || rift.getKind() == RiftEntity.SHALLOWER) {
            com.windykindy49.dreamrift.core.Inner.step(player, rift);
            return;
        }
        if (rift.getKind() >= RiftEntity.REMAINS) {
            Integer wait = STEPPED.get(player.getUuid());
            if (rift.getKind() != RiftEntity.REMAINS && (wait == null || player.getServer().getTicks() >= wait)) {
                STEPPED.put(player.getUuid(), player.getServer().getTicks() + 60);
                if (rift.getKind() == RiftEntity.MAW) {
                    Nest.step(player, rift);
                } else {
                    NestRun.leave(player, rift);
                }
            }
            return;
        }
        Dreamer d = DreamerState.of(player);
        if (!player.getUuid().equals(rift.getOwner())) {
            if (rift.getKind() == RiftEntity.TO_DREAM && is(player.getWorld()) && d.onPlane) {
                ServerPlayerEntity host = server.getPlayerManager().getPlayer(rift.getOwner());
                if (host != null) {
                    enterPlayer(player, d, rift, host);
                } else {
                    enterOther(player, d, rift);
                }
            }
            return;
        }
        if (rift.getKind() == RiftEntity.RETURN && d.guestOf != null && d.viaPlane) {
            // out of the dream of another player, which goes on without one
            STEPPED.put(player.getUuid(), server.getTicks() + 60);
            com.windykindy49.dreamrift.core.PlayerDreams.leave(player, d);
            return;
        }
        if (rift.getKind() == RiftEntity.RETURN && d.away) {
            STEPPED.put(player.getUuid(), server.getTicks() + 60);
            back(player, d);
            return;
        }
        STEPPED.put(player.getUuid(), server.getTicks() + 60);
        if (rift.getKind() == RiftEntity.TO_DREAM && is(player.getWorld())) {
            // one's own rift: back into one's own dream, to where one left it
            d.viaAnchor = false;
            home(player, d);
        } else if (rift.getKind() == RiftEntity.RETURN && DreamWorld.isDreamWorld(player.getWorld())) {
            // the way one came in by leads back out, and asks nothing
            d.dreamAt = rift.getPos();
            enter(player, d);
        }
    }

    /** Off the plane into one's own dream, to where one left it; the way one came by stands there and leads back out. */
    public static void home(ServerPlayerEntity player, Dreamer d) {
        MinecraftServer server = player.getServer();
        ServerWorld dreams = DreamWorld.world(server);
        STEPPED.put(player.getUuid(), server.getTicks() + 60);
        BlockPos o = DreamWorld.origin(d.plot);
        Vec3d at = d.dreamAt != null ? d.dreamAt : Vec3d.ofBottomCenter(o);
        Vec3d in = new Vec3d(o.getX() + 0.5 - at.x, 0.0, o.getZ() + 0.5 - at.z);
        Vec3d stand = in.lengthSquared() < 4.0 ? at : at.add(in.normalize().multiply(3.0));
        BlockPos feet = DreamWorld.standNear(dreams, BlockPos.ofFloored(stand));
        RiftEntity there = riftOf(dreams, player.getUuid(), RiftEntity.RETURN);
        BlockPos back = there != null ? there.getBlockPos() : DreamWorld.standNear(dreams, BlockPos.ofFloored(at));
        if (feet.getSquaredDistance(back) < 4.0) {
            // one is not set down in the way out itself, or it would take one straight back: a few steps off it, towards the middle of the dream if that can be
            double towards = in.lengthSquared() < 0.01 ? 0.0 : Math.atan2(in.z, in.x);
            search:
            for (double far = 3.0; far <= 5.0; far += 1.0) {
                for (int turn = 0; turn < 8; turn++) {
                    double a = towards + (turn % 2 == 0 ? 1 : -1) * ((turn + 1) / 2) * Math.PI / 4.0;
                    BlockPos spot = DreamWorld.standNear(dreams, BlockPos.ofFloored(back.getX() + 0.5 + Math.cos(a) * far, back.getY(), back.getZ() + 0.5 + Math.sin(a) * far));
                    if (spot.getSquaredDistance(back) >= 4.0) {
                        feet = spot;
                        break search;
                    }
                }
            }
        }
        d.onPlane = false;
        d.viaPlane = true;
        Net.fold(player);
        Net.storm(player, d.stormy);
        net.minecraft.entity.passive.AbstractHorseEntity steed = com.windykindy49.dreamrift.core.DreamLife.steed(player);
        SleepManager.move(player, dreams, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, player.getYaw(), 0.0F);
        com.windykindy49.dreamrift.core.DreamLife.bring(player, steed);
        if (there == null) {
            RiftEntity way = ModEntities.RIFT.create(dreams);
            way.setup(player.getUuid(), player.getGameProfile().getName(), RiftEntity.RETURN);
            way.refreshPositionAndAngles(back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0.0F, 0.0F);
            dreams.spawnEntity(way);
        }
        dreams.playSound(null, feet, ModSounds.RIFT_PASS, SoundCategory.PLAYERS, 1.0F, 1.1F);
    }

    /** From the plane into the dream of a sleeping creature: with the spindle in hand, one steps into its rift. */
    private static void enterOther(ServerPlayerEntity player, Dreamer d, RiftEntity rift) {
        MinecraftServer server = player.getServer();
        STEPPED.put(player.getUuid(), server.getTicks() + 40);
        if (!player.getMainHandStack().isOf(ModItems.DREAM_SPINDLE) && !player.getOffHandStack().isOf(ModItems.DREAM_SPINDLE)) {
            player.sendMessage(Text.translatable("message.dreamrift.rift.spindle"), true);
            return;
        }
        net.minecraft.entity.LivingEntity host = sleeper(server, rift.getOwner());
        if (host == null) {
            rift.fade();
            return;
        }
        ServerWorld dreams = DreamWorld.world(server);
        // the dream is laid on a plot of its own: one's own dream stays as one left it
        d.planeAt = player.getBlockPos();
        d.keepHome();
        d.homePlot = d.plot;
        d.homeBuilt = d.built;
        d.plot = d.homePlot + AWAY;
        d.built = new int[0];
        d.away = true;
        d.onPlane = false;
        if (!SleepManager.visit(player, d, host)) {
            d.restoreHome(false);
            d.plot = d.homePlot;
            d.built = d.homeBuilt;
            d.away = false;
            d.onPlane = true;
            return;
        }
        d.viaPlane = true;
        Net.fold(player);
        STEPPED.put(player.getUuid(), server.getTicks() + 80);
        ItemStack spindle = player.getMainHandStack().isOf(ModItems.DREAM_SPINDLE) ? player.getMainHandStack() : player.getOffHandStack();
        spindle.damage(1, player, p -> { });
        BlockPos at = DreamWorld.standNear(dreams, player.getBlockPos().north(2));
        RiftEntity way = ModEntities.RIFT.create(dreams);
        way.setup(player.getUuid(), player.getGameProfile().getName(), RiftEntity.RETURN);
        way.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        dreams.spawnEntity(way);
        dreams.playSound(null, player.getBlockPos(), ModSounds.RIFT_PASS, SoundCategory.PLAYERS, 1.0F, 0.9F);
        Sonnik.learn(player, "rifts");
    }

    /** Out of a dream one went into from the plane, back to where one stepped off it. The dream is left behind and comes apart. */
    public static void back(ServerPlayerEntity player, Dreamer d) {
        MinecraftServer server = player.getServer();
        ServerWorld plane = world(server);
        if (!d.away || plane == null) {
            return;
        }
        Nightmares.end(player, d);
        DreamWorld.clear(DreamWorld.world(server), d, DreamWorld.origin(d.plot));
        d.plot = d.homePlot;
        d.built = d.homeBuilt;
        d.homeBuilt = new int[0];
        d.away = false;
        d.hostType = "";
        d.hostUuid = null;
        d.hostGone = 0;
        d.nightmare = "";
        d.restoreHome(false);
        d.viaPlane = false;
        d.onPlane = true;
        DreamWorld.releaseAway(server, player.getUuid());
        Net.nightmare(player, false);
        land(player, d);
    }

    /** Puts a dreamer who has left a dream back on the plane, at the spot where they stepped off it. */
    public static void land(ServerPlayerEntity player, Dreamer d) {
        MinecraftServer server = player.getServer();
        ServerWorld plane = world(server);
        ServerWorld dreams = DreamWorld.world(server);
        RiftEntity way = riftOf(dreams, player.getUuid(), RiftEntity.RETURN);
        if (way != null) {
            way.discard();
        }
        d.viaPlane = false;
        d.onPlane = true;
        BlockPos at = d.planeAt != null ? d.planeAt : OWN.getOrDefault(player.getUuid(), new BlockPos(0, PlaneField.level(0, 0) + 1, 0));
        plane.getChunk(at);
        BlockPos stand = beside(plane, at);
        STEPPED.put(player.getUuid(), server.getTicks() + 80);
        Net.fold(player);
        SleepManager.move(player, plane, stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, player.getYaw(), 0.0F);
        plane.playSound(null, stand, ModSounds.RIFT_PASS, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    /** Where this player's own rift hangs, if it is open. */
    public static BlockPos ownRift(UUID player) {
        return OWN.get(player);
    }

    /** From the plane into the dream of a sleeping player: with the spindle in hand, if the server and the sleeper let one in. */
    private static void enterPlayer(ServerPlayerEntity player, Dreamer d, RiftEntity rift, ServerPlayerEntity host) {
        MinecraftServer server = player.getServer();
        STEPPED.put(player.getUuid(), server.getTicks() + 40);
        if (!player.getMainHandStack().isOf(ModItems.DREAM_SPINDLE) && !player.getOffHandStack().isOf(ModItems.DREAM_SPINDLE)) {
            player.sendMessage(Text.translatable("message.dreamrift.rift.spindle"), true);
            return;
        }
        String refuse = com.windykindy49.dreamrift.core.PlayerDreams.cannotEnter(player, host, true);
        if (refuse != null) {
            player.sendMessage(Text.translatable("message.dreamrift.enter." + refuse), true);
            return;
        }
        d.planeAt = player.getBlockPos();
        d.onPlane = false;
        Net.fold(player);
        BlockPos at = com.windykindy49.dreamrift.core.PlayerDreams.visit(player, d, host);
        if (at == null) {
            d.onPlane = true;
            return;
        }
        d.viaPlane = true;
        STEPPED.put(player.getUuid(), server.getTicks() + 80);
        ItemStack spindle = player.getMainHandStack().isOf(ModItems.DREAM_SPINDLE) ? player.getMainHandStack() : player.getOffHandStack();
        spindle.damage(1, player, p -> { });
        ServerWorld dreams = DreamWorld.world(server);
        BlockPos door = DreamWorld.standNear(dreams, at.north(2));
        RiftEntity way = ModEntities.RIFT.create(dreams);
        way.setup(player.getUuid(), player.getGameProfile().getName(), RiftEntity.RETURN);
        way.refreshPositionAndAngles(door.getX() + 0.5, door.getY(), door.getZ() + 0.5, 0.0F, 0.0F);
        dreams.spawnEntity(way);
        dreams.playSound(null, player.getBlockPos(), ModSounds.RIFT_PASS, SoundCategory.PLAYERS, 1.0F, 0.9F);
        Sonnik.learn(player, "rifts");
    }

    /** The one whose dream it was has woken. Whoever came into it from the plane is put back on the plane; returns false for those who came another way. */
    public static boolean thrownOut(ServerPlayerEntity player, Dreamer d) {
        if (!d.away) {
            return false;
        }
        back(player, d);
        return true;
    }

    /** Someone looks into a rift without stepping in: whose dream it is stands over the hotbar. What kind it is, they see. */
    public static void peek(ServerPlayerEntity player, RiftEntity rift) {
        if (rift.getKind() == RiftEntity.DEEPER || rift.getKind() == RiftEntity.SHALLOWER) {
            com.windykindy49.dreamrift.core.Sonnik.learn(player, "inner_dream");
            return;
        }
        if (rift.getKind() == RiftEntity.TO_DREAM && !player.getUuid().equals(rift.getOwner())) {
            player.sendMessage(Text.translatable("message.dreamrift.rift.of", rift.getOwnerName()), true);
        }
        Sonnik.learn(player, "rifts");
    }

    /** The names of the dreamers who are now in the dream of this sleeper: the sleeper, if it is a player in their own dream, and everyone who has come in. */
    public static List<String> inside(MinecraftServer server, UUID sleeper) {
        List<String> names = new ArrayList<>();
        if (sleeper == null) {
            return names;
        }
        for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
            Dreamer od = DreamerState.of(other);
            if (!SleepManager.isDreaming(other) || od.onPlane) {
                continue;
            }
            boolean owner = other.getUuid().equals(sleeper) && !od.away && od.hostUuid == null && od.guestOf == null && od.terror == null;
            if (owner || sleeper.equals(od.hostUuid) || sleeper.equals(od.guestOf)) {
                names.add(other.getGameProfile().getName());
            }
        }
        return names;
    }

    /** A rift has flickered out. */
    public static void closed(ServerWorld world, RiftEntity rift) {
        world.spawnParticles(ModParticles.EDGE_SHARD, rift.getX(), rift.getY() + 1.2, rift.getZ(), 16, 0.3, 0.8, 0.3, 0.0);
    }

    /** The dreamer wakes: their rift on the plane starts to close, and the way back in their dream is gone with the dream. */
    public static void onWake(ServerPlayerEntity player, Dreamer d) {
        if (d.away) {
            // woken in a dream reached from the plane: that dream comes apart here, and one's own is taken down by the waking itself
            DreamWorld.clear(DreamWorld.world(player.getServer()), d, DreamWorld.origin(d.plot));
            d.plot = d.homePlot;
            d.built = d.homeBuilt;
            d.homeBuilt = new int[0];
            d.away = false;
            d.restoreHome(true);
        }
        d.planeAt = null;
        d.onPlane = false;
        d.viaPlane = false;
        d.dreamAt = null;
        STEPPED.remove(player.getUuid());
        OWN.remove(player.getUuid());
        ServerWorld plane = world(player.getServer());
        if (plane != null) {
            RiftEntity rift = riftOf(plane, player.getUuid(), RiftEntity.TO_DREAM);
            if (rift != null) {
                rift.fade();
            }
        }
        player.removeStatusEffect(StatusEffects.SLOW_FALLING);
        player.removeStatusEffect(StatusEffects.JUMP_BOOST);
    }
}
