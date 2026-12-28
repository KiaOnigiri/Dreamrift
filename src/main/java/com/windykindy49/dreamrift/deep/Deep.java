package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.plane.Nest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * Deep sleep: the ocean under the plane of dreams, into which everything forgotten runs down. It opens once the Eater of Dreams has been beaten, and
 * never by itself: one has to go down the stream that turned downward, and sit down in the ferrywoman's bell. This class holds what the place is: its
 * world, what is water in it and what is air, who may do what there, and how one comes and goes. What the water takes is in {@link Memory}.
 */
public final class Deep {
    public static final RegistryKey<World> WORLD = RegistryKey.of(RegistryKeys.WORLD, Dreamrift.id("deep"));
    /** The skin of the water lies here; a depth of one is a block under it. The ocean of each dreamer has a stretch of the world to itself. */
    public static final int SURFACE = 480, PLOT = 4096, LAYER = 150, LAYERS = 7;
    /** The lowest and the highest there is a block, and how many that makes. All seven layers find room in it, one under another: the last has no more than the thickness of a face. */
    public static final int LOW = -480, TOP = 511, HEIGHT = TOP - LOW + 1;
    /** Where the chain ends: in somebody's hand. */
    public static final int END = 900;
    /** Whose pier one comes out on: who followed whom down the stream within this many ticks goes with them; and how many go together. */
    public static int FOLLOWS = 200, TOGETHER = 4;
    private static final Map<UUID, Integer> CROSSED = new HashMap<>();
    private static UUID lastDown;
    private static int lastDownAt, lastDownOcean = -1;

    private Deep() {
    }

    // ---- what is where
    public static boolean is(World world) {
        return world != null && world.getRegistryKey() == WORLD;
    }

    public static ServerWorld world(MinecraftServer server) {
        return server.getWorld(WORLD);
    }

    public static int depth(double y) {
        return (int)Math.round(SURFACE - y);
    }

    /** 0 the Twilight, 1 the Street, 2 the Whales' Graveyard, 3 the Forest of Anchors, 4 the Silence, 5 the sea under the sea, 6 the one who sleeps; -1 above the water. */
    public static int layer(double y) {
        // (the second sea is his who lies in it, from its skin down)
        return y >= SURFACE ? -1 : White.golden(y) ? LAYERS - 1 : Math.min(LAYERS - 2, (int)((SURFACE - y) / LAYER));
    }

    /**
     * Whether a spot of the deep is under water. There are no blocks of water there: plain air under the surface is the water, and cave air, which domes,
     * houses and wrecks are filled with, is air. What stands in either and fills no whole block goes by what is about it.
     */
    public static boolean wet(BlockView world, BlockPos pos) {
        if (pos.getY() >= SURFACE || White.airy(pos.getY())) {
            return false;                                                    // (over the water, and under the whole of it: that air is not laid, it is known by its height)
        }
        BlockState state = world.getBlockState(pos);
        if (state.isOf(Blocks.AIR)) {
            return true;
        }
        if (state.isAir() || state.isOpaqueFullCube(world, pos)) {
            return false;
        }
        for (Direction d : new Direction[]{Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            BlockState by = world.getBlockState(pos.offset(d));
            if (by.isOf(Blocks.AIR)) {
                return true;
            }
            if (by.isOf(Blocks.CAVE_AIR)) {
                return false;
            }
        }
        return true;
    }

    /** What is left where a block has been: air where it stood in air, water where it stood in water. */
    public static BlockState left(BlockView world, BlockPos pos) {
        int dry = 0, wet = 0;
        for (Direction d : Direction.values()) {
            BlockState by = world.getBlockState(pos.offset(d));
            dry += by.isOf(Blocks.CAVE_AIR) ? 1 : 0;
            wet += by.isOf(Blocks.AIR) ? 1 : 0;
        }
        return (dry > wet || pos.getY() >= SURFACE || White.airy(pos.getY()) ? Blocks.CAVE_AIR : Blocks.AIR).getDefaultState();
    }

    /** One may be there: whether the chapter is open to a dreamer. It is once they have beaten the Eater, if the server has the chapter at all. */
    public static boolean open(ServerPlayerEntity player) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        return DeepConfig.chapter && d != null && d.count(Nest.WINS) > 0;
    }

    /** The one who keeps the server turns the chapter on or off; whoever is in the deep then wakes with all they have on them. */
    public static void turn(MinecraftServer server, boolean on) {
        DeepConfig.chapter = on;
        com.windykindy49.dreamrift.core.Rules.save();
        if (!on) {
            for (ServerPlayerEntity player : List.copyOf(server.getPlayerManager().getPlayerList())) {
                if (is(player.getWorld()) && SleepManager.isAsleep(player)) {
                    player.stopRiding();
                    SleepManager.wake(player, SleepManager.Wake.WOKEN, 0.0F, null);
                }
            }
        }
    }

    // ---- the start
    public static void init() {
        DeepSounds.init();
        DeepThings.init();
        com.windykindy49.dreamrift.core.Sonnik.tells(DeepThings.FOLDED_ITEM, "keepsakes");
        Registry.register(Registries.CHUNK_GENERATOR, Dreamrift.id("deep"), DeepChunkGenerator.CODEC);
        DeepNet.initServer();
        Ocean.init();
        Memory.init();
        Gifts.init();
        BellPanel.init();
        Downflow.init();
        Domes.init();
        Kept.init();
        DeepLife.init();
        Stillness.init();
        Quiet.init();
        Sounding.init();
        com.windykindy49.dreamrift.deep.wakeful.Wakeful.init();
        Photos.init();
        com.windykindy49.dreamrift.deep.vigil.Vigil.init();
        com.windykindy49.dreamrift.deep.vigil.Murmur.init();
        DeepCommands.init();
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            CROSSED.clear();
            BEHIND.clear();
            lastDown = null;
            Diver.forget();
        });
        // whoever leaves the game while the haze closes is not left hanging in it
        com.windykindy49.dreamrift.core.Leaving.tell((player, server) -> {
            if (BEHIND.remove(player.getUuid()) != null) {
                player.setNoGravity(false);
            }
        });
        com.windykindy49.dreamrift.core.Leaving.stopping(server -> {
            BEHIND.values().forEach(b -> b.player.setNoGravity(false));
            BEHIND.clear();
        });
        ServerTickEvents.END_SERVER_TICK.register(Deep::tick);
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> !is(world) || player.isCreative() || state.isIn(DeepThings.GATHER) || state.isIn(DeepThings.DIGS) || Domes.mine(player, pos));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!is(world) || !(player instanceof ServerPlayerEntity sp)) {
                return ActionResult.PASS;
            }
            BlockState at = world.getBlockState(hit.getBlockPos());
            if (at.getBlock() instanceof BedBlock) {
                // a bed under a dome, or in a house of the Street that still has air: lying down in it is coming up
                if (SleepManager.isAsleep(sp)) {
                    rise(sp);
                }
                return ActionResult.SUCCESS;
            }
            boolean sets = player.getStackInHand(hand).getItem() instanceof BlockItem b && !b.getBlock().getDefaultState().isIn(DeepThings.SETS);
            if (!player.isCreative() && sets && !player.isSneaking() && at.hasBlockEntity()) {
                return ActionResult.PASS;
            }
            return !player.isCreative() && sets && !Domes.mine(player, hit.getBlockPos().offset(hit.getSide())) ? ActionResult.FAIL : ActionResult.PASS;
        });
        // one does not fall in water, nor choke in it, nor burn; and dreamers do each other no harm there
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !is(entity.getWorld())
            || !(entity instanceof ServerPlayerEntity && source.getAttacker() instanceof ServerPlayerEntity && source.getAttacker() != entity) && !(source.isOf(DamageTypes.FALL) || source.isOf(DamageTypes.DROWN) || source.isOf(DamageTypes.IN_WALL) || source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FIRE)));
    }

    private static void tick(MinecraftServer server) {
        behind(server);
        ServerWorld deep = world(server);
        if (deep == null) {
            return;
        }
        for (ServerPlayerEntity player : new ArrayList<>(deep.getPlayers())) {
            if (!SleepManager.isAsleep(player)) {
                continue;
            }
            Ocean ocean = Ocean.at(player.getX());
            if (ocean == null) {
                continue;
            }
            // up the stair one came down by, back onto the plane
            if (player.getY() > DeepField.STAIR_TOP - 1.5 && player.getX() - ocean.x() > DeepField.STAIR_FAR + 1.0 && may(player, server)) {
                behindVeil(player, () -> Downflow.readyBack(player), () -> Downflow.back(player));
                continue;
            }
            // out over the edge of one's own ocean there is nothing at all: the water turns one round
            double far = player.getX() - ocean.x();
            if (Math.abs(far) > PLOT / 2 - 200) {
                player.addVelocity(-Math.signum(far) * 0.2, 0.0, 0.0);
                player.velocityModified = true;
            }
            // and one who sinks past the last of the light is borne up again
            if (player.getY() < LOW + 3) {
                player.setVelocity(player.getVelocity().multiply(0.6, 0.0, 0.6).add(0.0, 0.5, 0.0));
                player.velocityModified = true;
            }
            player.fallDistance = 0.0F;
            player.setAir(player.getMaxAir());
        }
    }

    private static boolean may(ServerPlayerEntity player, MinecraftServer server) {
        Integer until = CROSSED.get(player.getUuid());
        return until == null || server.getTicks() >= until;
    }

    // ---- coming and going
    /** Whose ocean it is that one comes down into: one's own, or that of whoever went down a moment before. */
    private static Ocean into(ServerPlayerEntity player, ServerWorld deep) {
        if (lastDown != null && !lastDown.equals(player.getUuid()) && player.getServer().getTicks() - lastDownAt < FOLLOWS) {
            Ocean theirs = Ocean.byIndex(lastDownOcean);
            if (theirs != null && company(deep, theirs).size() < TOGETHER) {
                return theirs;
            }
        }
        return Ocean.of(player);
    }

    private static Vec3d pier(Ocean ocean) {
        return new Vec3d(ocean.x() + DeepField.STAIR_FAR - 0.5, DeepField.STAIR_TOP - 1.0, ocean.z() + 0.5);
    }

    /** Whether the pier one would come out on lies ready. It is made ready by being asked for. */
    static boolean ready(ServerPlayerEntity player) {
        ServerWorld deep = world(player.getServer());
        return deep == null || com.windykindy49.dreamrift.core.Ground.comes(deep, BlockPos.ofFloored(pier(into(player, deep))), 1);
    }

    /** From the end of the stream that runs down, onto the pier: one's own, or that of whoever went down a moment before. */
    public static boolean arrive(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        ServerWorld deep = world(server);
        if (deep == null || !SleepManager.isAsleep(player) || !may(player, server)) {
            return false;
        }
        Ocean ocean = into(player, deep);
        lastDown = player.getUuid();
        lastDownAt = server.getTicks();
        lastDownOcean = ocean.index;
        settle(player, ocean, pier(ocean), 90.0F);
        Diver diver = Diver.of(player);
        diver.newNight(player);
        Sonnik.learn(player, "deep_stream");
        DeepDeeds.give(player, "root");
        return true;
    }

    /** Sets a sleeper down in the deep behind the veil. */
    public static void settle(ServerPlayerEntity player, Ocean ocean, Vec3d at, float yaw) {
        MinecraftServer server = player.getServer();
        ServerWorld deep = world(server);
        Dreamer d = DreamerState.of(player);
        d.onPlane = false;
        d.viaPlane = false;
        if (Nightmares.of(player.getUuid()) != null) {
            // no nightmare follows anybody under the water: it waits for another night
            Nightmares.end(player, d);
            Net.nightmare(player, false);
        }
        CROSSED.put(player.getUuid(), server.getTicks() + 60);
        DeepNet.veil(player, true);
        deep.getChunk(BlockPos.ofFloored(at));
        SleepManager.move(player, deep, at.x, at.y, at.z, yaw, 10.0F);
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;
        Memory.sync(player);
    }

    private record Behind(ServerPlayerEntity player, long at, World from, java.util.function.BooleanSupplier ready, Runnable then) {
    }

    /** For how long the haze stays closed at the most till the place behind it lies ready. */
    private static final int VEIL_WAITS = 240;

    /** How long the haze takes to close. */
    public static final int VEIL_CLOSES = 15;
    private static final Map<UUID, Behind> BEHIND = new java.util.LinkedHashMap<>();

    /** Does it once the haze has closed over them; what is asked while it is closing already is not done twice. */
    public static void behindVeil(ServerPlayerEntity player, Runnable then) {
        behindVeil(player, () -> true, then);
    }

    /** As above, but the haze stays closed till the place behind it is ready, which is asked again and again: the server does not wait for it meanwhile. */
    public static void behindVeil(ServerPlayerEntity player, java.util.function.BooleanSupplier ready, Runnable then) {
        if (!BEHIND.containsKey(player.getUuid())) {
            DeepNet.veil(player, true);
            ready.getAsBoolean();
            BEHIND.put(player.getUuid(), new Behind(player, player.getServer().getTicks() + VEIL_CLOSES, player.getWorld(), ready, then));
            if (!player.hasVehicle()) {
                // in the meantime one hangs where one is, and falls past nothing
                player.setNoGravity(true);
            }
        }
    }

    /** Whether the haze is closing over them just now. */
    public static boolean waits(ServerPlayerEntity player) {
        return BEHIND.containsKey(player.getUuid());
    }

    private static void behind(MinecraftServer server) {
        if (BEHIND.isEmpty()) {
            return;
        }
        long now = server.getTicks();
        for (Behind b : new ArrayList<>(BEHIND.values())) {
            boolean here = !b.player.isDisconnected() && b.player.isAlive() && b.player.getWorld() == b.from;
            if (b.at > now || here && now < b.at + VEIL_WAITS && !b.ready.getAsBoolean()) {
                if (b.at <= now && now % 8 == 0) {
                    DeepNet.veil(b.player, true);
                }
                if (!b.player.hasVehicle()) {
                    b.player.setVelocity(b.player.getVelocity().multiply(0.7, 0.3, 0.7));
                    b.player.velocityModified = true;
                }
            } else {
                BEHIND.remove(b.player.getUuid());
                b.player.setNoGravity(false);
                if (here) {
                    b.then.run();
                }
            }
        }
    }

    public static void crossed(ServerPlayerEntity player) {
        CROSSED.put(player.getUuid(), player.getServer().getTicks() + 60);
    }

    public static boolean mayCross(ServerPlayerEntity player) {
        return may(player, player.getServer());
    }

    /** Who is in this ocean now. */
    public static List<ServerPlayerEntity> company(ServerWorld deep, Ocean ocean) {
        List<ServerPlayerEntity> all = new ArrayList<>();
        for (ServerPlayerEntity p : deep.getPlayers()) {
            if (Ocean.at(p.getX()) == ocean) {
                all.add(p);
            }
        }
        return all;
    }

    /** Waking with all one has gathered: from the pier, from the bell, from a bed under a dome. */
    public static void rise(ServerPlayerEntity player) {
        SleepManager.tryWake(player);
    }

    /** One may wake by one's own will only where there is air: out in the water one does not remember how that is done. False: not here. */
    public static boolean mayWake(ServerPlayerEntity player) {
        if (!is(player.getWorld()) || Memory.sheltered(player)) {
            return true;
        }
        player.sendMessage(Text.translatable("message.dreamrift.deep.no_waking"), true);
        return false;
    }

    /** Called as a sleeper wakes, before the pockets of the dream are emptied. */
    public static void onWake(ServerPlayerEntity player, SleepManager.Wake reason) {
        Diver diver = Diver.peek(player);
        if (diver != null) {
            diver.wayUsed = false;
            diver.tuneEnded = false;
            diver.heard = 0;
        }
        boolean dies = reason == SleepManager.Wake.DEATH || reason == SleepManager.Wake.FALL;
        if (!is(player.getWorld())) {
            if (dies) {
                Kept.dies(player);
            }
            return;
        }
        player.stopRiding();
        if (dies) {
            Lost.tell(player, Lost.sink(player, true));
        }
        Memory.left(player);
        if (diver != null) {
            diver.save();
        }
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.RISE, SoundCategory.PLAYERS, 0.8F, 1.0F);
    }

    /** Whether something of the deep stands on ground here. */
    public static boolean firm(BlockView world, BlockPos pos) {
        BlockState below = world.getBlockState(pos.down());
        return below.isSideSolidFullSquare(world, pos.down(), Direction.UP) || below.isIn(BlockTags.LEAVES);
    }
}
