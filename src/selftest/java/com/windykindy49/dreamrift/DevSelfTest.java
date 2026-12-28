package com.windykindy49.dreamrift;

import com.mojang.authlib.GameProfile;
import com.windykindy49.dreamrift.block.AlarmClockBlock;
import com.windykindy49.dreamrift.block.MothLanternBlock;
import com.windykindy49.dreamrift.block.SleepHourglassBlock;
import com.windykindy49.dreamrift.core.DayDiary;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.NightSpawns;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.TimeRules;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.DrowserEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.entity.SleepySandEntity;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.world.SleepShrine;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;

/** The development self-test. Never shipped: it lives in its own source folder and is only compiled into the test jar. */
public final class DevSelfTest {
    private static final List<Step> STEPS = new ArrayList<>();
    private static int cursor = 40;
    private static int pass, fail;
    private static boolean done;
    static ServerPlayerEntity p;
    private static java.util.List<BlockPos> drift = new java.util.ArrayList<>();

    /**
     * The block of stream nearest to a spot that lies level with all eight of its neighbours, each of them stream too: a place where
     * something that wants flat stream round it (a raft set down, a float cast) can be tried on a plane that rises and falls. Null if
     * there is none within reach.
     */
    static BlockPos levelStream(int x, int z, int reach) {
        return levelStream(x, z, reach, x, z, 0.0);
    }

    /** The same, but no nearer than {@code keep} blocks to a spot that is to be kept clear: where someone stands, say, whom a raft set down would touch. */
    static BlockPos levelStream(int x, int z, int reach, int clearX, int clearZ, double keep) {
        BlockPos best = null;
        for (int dz = -reach; dz <= reach; dz++) {
            for (int dx = -reach; dx <= reach; dx++) {
                int cx = x + dx, cz = z + dz;
                if (!com.windykindy49.dreamrift.plane.PlaneField.stream(cx, cz)) {
                    continue;
                }
                int level = com.windykindy49.dreamrift.plane.PlaneField.level(cx, cz);
                boolean flat = true;
                for (int nz = -1; nz <= 1 && flat; nz++) {
                    for (int nx = -1; nx <= 1 && flat; nx++) {
                        flat = com.windykindy49.dreamrift.plane.PlaneField.stream(cx + nx, cz + nz) && com.windykindy49.dreamrift.plane.PlaneField.level(cx + nx, cz + nz) == level;
                    }
                }
                if (flat && (cx - clearX) * (cx - clearX) + (cz - clearZ) * (cz - clearZ) >= keep * keep
                    && (best == null || dx * dx + dz * dz < (best.getX() - x) * (best.getX() - x) + (best.getZ() - z) * (best.getZ() - z))) {
                    best = new BlockPos(cx, level, cz);
                }
            }
        }
        return best;
    }
    public static ServerWorld ow;
    static BlockPos bedHead, bedFoot, home;
    public static int Y;
    private static float healthBefore;
    private static int vialBefore;
    private static int lastDiamonds;
    private static boolean guard;
    private static float guardHealth = -1.0F;
    private static final List<net.minecraft.entity.passive.CowEntity> cows = new ArrayList<>();
    private static net.minecraft.entity.passive.CowEntity host;
    private static net.minecraft.entity.passive.VillagerEntity villager;
    private static ZombieEntity undead;

    private record Step(int at, Runnable run) {
    }

    /**
     * The cell of a stream from which one steps onto an island: the nearest to the island's middle of those that have ground of the
     * island beside them. (Not simply the nearest stream to its middle: now and then that is a stream the island's rim stops short of,
     * while the island lies against another.) If none is found so, the nearest stream after all.
     */
    static BlockPos bankOf(com.windykindy49.dreamrift.plane.PlaneField.Island i) {
        BlockPos best = null;
        double bestFar = Double.MAX_VALUE;
        int reach = i.radius() + 3;
        for (int dz = -reach; dz <= reach; dz++) {
            for (int dx = -reach; dx <= reach; dx++) {
                int x = i.x() + dx, z = i.z() + dz;
                if (!com.windykindy49.dreamrift.plane.PlaneField.stream(x, z) || dx * dx + dz * dz >= bestFar) {
                    continue;
                }
                for (net.minecraft.util.math.Direction side : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                    int sx = x + side.getOffsetX(), sz = z + side.getOffsetZ();
                    if (i.covers(sx, sz) && !com.windykindy49.dreamrift.plane.PlaneField.stream(sx, sz)) {
                        best = new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z), z);
                        bestFar = dx * dx + dz * dz;
                        break;
                    }
                }
            }
        }
        return best != null ? best : com.windykindy49.dreamrift.plane.PlaneField.nearestStream(i.x(), i.z(), 60);
    }

    /** The clock of the script stands still until this is so; a step that waits longer than it may has failed, if it has a name. */
    static BooleanSupplier hold;
    private static String holdWhat;
    private static int holdLeft, lag;

    /** Lets the script wait for something that takes its own time, but no longer than so many ticks. */
    public static void until(String what, int most, BooleanSupplier ready) {
        after(1, () -> {
            hold = ready;
            holdWhat = what;
            holdLeft = most;
        });
    }

    /** Stands the script still from the step that asks for it till something has come about, however long this machine takes for it: a minute at the most, and nothing has failed if it has not. */
    static void still(BooleanSupplier till) {
        hold = till;
        holdWhat = null;
        holdLeft = 1200;
    }

    public static void after(int ticks, Runnable run) {
        cursor += ticks;
        STEPS.add(new Step(cursor, run));
    }

    static void finish() {
        done = true;
    }

    private static final java.util.Map<Boolean, java.util.TreeMap<String, Integer>> SAID = java.util.Map.of(false, new java.util.TreeMap<>(), true, new java.util.TreeMap<>());

    /** What was said to a player, by its key. */
    public static void said(net.minecraft.text.Text message, boolean overlay) {
        String key = message.getContent() instanceof net.minecraft.text.TranslatableTextContent words ? words.getKey().replace("message.dreamrift.", "") : message.getString();
        SAID.get(overlay).merge(key, 1, Integer::sum);
    }

    public static void check(String name, boolean ok) {
        if (p != null && !SleepManager.isAsleep(p) && p.getInventory().count(Items.DIAMOND) != lastDiamonds) {
            lastDiamonds = p.getInventory().count(Items.DIAMOND);
            Dreamrift.LOG.info("SELFTEST note: diamonds now " + lastDiamonds + " before '" + name + "' alive=" + p.isAlive() + " hp=" + p.getHealth());
        }
        if (ok) {
            pass++;
            Dreamrift.LOG.info("SELFTEST ok   " + name);
        } else {
            fail++;
            Dreamrift.LOG.error("SELFTEST FAIL " + name);
        }
    }

    public static void check(String name, BooleanSupplier ok) {
        boolean r;
        try {
            r = ok.getAsBoolean();
        } catch (Throwable e) {
            Dreamrift.LOG.error("SELFTEST threw in " + name, e);
            r = false;
        }
        check(name, r);
    }

    static Dreamer d() {
        return DreamerState.of(p);
    }

    static int countItem(net.minecraft.item.Item item) {
        return p.getInventory().count(item);
    }

    /** Takes every one of a thing out of the player's pockets; says how many there were. */
    static int clear(net.minecraft.item.Item item) {
        int n = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (p.getInventory().getStack(i).isOf(item)) {
                n += p.getInventory().getStack(i).getCount();
                p.getInventory().setStack(i, ItemStack.EMPTY);
            }
        }
        return n;
    }

    static ItemStack vial() {
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (p.getInventory().getStack(i).isOf(ModItems.DREAM_VIAL)) {
                return p.getInventory().getStack(i);
            }
        }
        return ItemStack.EMPTY;
    }

    /** Puts a stack into the hand without overwriting anything: the ninth slot is kept free for this. */
    static void hold(ItemStack stack) {
        net.minecraft.entity.player.PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            if (inv.getStack(i) == stack) {
                inv.setStack(i, ItemStack.EMPTY);
            }
        }
        ItemStack was = inv.getStack(8);
        inv.setStack(8, ItemStack.EMPTY);
        if (!was.isEmpty()) {
            // into any other pocket: left to itself it would go straight back into the hand, and be written over
            for (int i = 9; i < 36 + 9; i++) {
                int slot = i % 36;
                if (slot != 8 && inv.getStack(slot).isEmpty()) {
                    inv.setStack(slot, was);
                    was = ItemStack.EMPTY;
                    break;
                }
            }
            if (!was.isEmpty()) {
                p.dropItem(was, false);
            }
        }
        inv.selectedSlot = 8;
        inv.setStack(8, stack);
    }

    static <T extends Entity> List<T> inPlot(Class<T> type) {
        BlockPos o = DreamWorld.origin(d().plot);
        return DreamWorld.world(p.getServer()).getEntitiesByClass(type, new Box(o).expand(90.0, 120.0, 90.0), e -> !e.isRemoved());
    }

    static int blocksInPlot(net.minecraft.block.Block block) {
        ServerWorld dw = DreamWorld.world(p.getServer());
        BlockPos o = DreamWorld.origin(d().plot);
        int n = 0;
        for (BlockPos q : BlockPos.iterate(o.add(-45, -20, -45), o.add(45, 16, 45))) {
            if (dw.getBlockState(q).isOf(block)) {
                n++;
            }
        }
        return n;
    }

    public static void night() {
        ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + 24000L + 13000L);
    }

    public static void day() {
        ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + 24000L + 1000L);
    }

    static void bedSleep() {
        p.teleport(ow, bedFoot.getX() + 0.5, Y, bedFoot.getZ() + 1.5, 180.0F, 0.0F);
        p.trySleep(bedHead).ifLeft(why -> Dreamrift.LOG.info("SELFTEST note: does not lie down: " + why + ", weary " + p.hasStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS) + ", there " + ow.getBlockState(bedHead)));
    }

    public static ServerPlayerEntity fakePlayer(MinecraftServer server, String name) {
        return fake(server, name);
    }

    public static void init() {
        DevSlow.init();
        if (System.getProperty("dreamrift.waking.shots") != null || System.getProperty("dreamrift.seam.shots") != null || "stage".equals(System.getProperty("dreamrift.selftest"))) {
            // pictures of false awakenings, and of falling asleep and waking, are staged by their own script (waking/DevWakingShots)
            return;
        }
        if ("afar".equals(System.getProperty("dreamrift.selftest"))) {
            DevAfar.init();
            return;
        }
        if ("planemap".equals(System.getProperty("dreamrift.selftest"))) {
            net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(DevPlaneMap::run);
            return;
        }
        if ("worldgen".equals(System.getProperty("dreamrift.selftest"))) {
            net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(DevWorldgen::run);
            return;
        }
        if ("gallery".equals(System.getProperty("dreamrift.selftest"))) {
            DevGallery.init();
            return;
        }
        if (java.util.Set.of("creatures", "blocks", "screens", "wonders", "greats", "nail").contains(System.getProperty("dreamrift.selftest", ""))) {
            DevCreatures.init(System.getProperty("dreamrift.selftest"));
            return;
        }
        if ("hotel".equals(System.getProperty("dreamrift.selftest"))) {
            com.windykindy49.dreamrift.hotel.DevHotelShots.init();
            return;
        }
        if ("textures".equals(System.getProperty("dreamrift.selftest"))) {
            DevTextures.init();
            return;
        }
        if ("bed".equals(System.getProperty("dreamrift.selftest"))) {
            DevBedShots.init();
            return;
        }
        if ("viewers".equals(System.getProperty("dreamrift.selftest"))) {
            // (the mods that show recipes are looked at on the client: DevViewers)
            return;
        }
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            try {
                tick(server);
            } catch (Throwable e) {
                Dreamrift.LOG.error("SELFTEST FAIL threw", e);
                fail++;
            }
        });
    }

    static ServerPlayerEntity fake(MinecraftServer server, String name) {
        ServerPlayerEntity player = new ServerPlayerEntity(server, server.getOverworld(), new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
        ClientConnection wire = new ClientConnection(NetworkSide.SERVERBOUND);
        io.netty.channel.embedded.EmbeddedChannel pipe = new io.netty.channel.embedded.EmbeddedChannel();
        pipe.pipeline().addLast("packet_handler", wire);
        pipe.pipeline().fireChannelActive();
        server.getPlayerManager().onPlayerConnect(wire, player);
        player.changeGameMode(GameMode.SURVIVAL);
        PIPES.put(player.getUuid(), pipe);
        return player;
    }

    private static final java.util.Map<UUID, io.netty.channel.embedded.EmbeddedChannel> PIPES = new java.util.HashMap<>();
    private static ServerPlayerEntity looker;

    /** Makes a step the way the game of somebody who plays tells the server of one: it answers first for wherever it has been put. */
    static void stride(ServerPlayerEntity who, double x, double y, double z) {
        int put = -1;
        for (Object sent : PIPES.get(who.getUuid()).outboundMessages()) {
            put = sent instanceof net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket look ? look.getTeleportId() : put;
        }
        if (put >= 0) {
            who.networkHandler.onTeleportConfirm(new net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket(put));
        }
        who.networkHandler.onPlayerMove(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, true));
    }

    /** Stands them beside a thing that lies on the ground and has them step onto it. Returns whether there was a side to come from. */
    static boolean stepOnto(ServerPlayerEntity who, ServerWorld world, BlockPos thing) {
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            BlockPos by = thing.offset(d);
            if (world.getBlockState(by).getCollisionShape(world, by).isEmpty() && world.getBlockState(by.up()).getCollisionShape(world, by.up()).isEmpty() && !world.getBlockState(by.down()).getCollisionShape(world, by.down()).isEmpty()) {
                double x = thing.getX() + 0.5, z = thing.getZ() + 0.5;
                who.teleport(world, x + d.getOffsetX() * 0.85, thing.getY(), z + d.getOffsetZ() * 0.85, 0.0F, 0.0F);
                stride(who, x + d.getOffsetX() * 0.62, thing.getY(), z + d.getOffsetZ() * 0.62);
                return true;
            }
        }
        return false;
    }

    /** What belongs to the chapters beside the way: each counts its own. */
    static final String APART = "(hotel|waking|deep|own|wing|quiet)_.*|bed_(?!leash).*|cockerel_trophy";

    /** Whether a thing, a creature or a deed of this name is of a chapter apart. */
    static boolean chapter(String path) {
        return path.matches(APART) || path.matches("(hotel|waking|deep|bed|quiet)/.*");
    }

    /** Only the sittings of a large chapter, without those of the mod itself: a player, a piece of ground kept awake, and to work. */
    private static void quick(MinecraftServer server) {
        ow = server.getOverworld();
        ow.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
        ow.getGameRules().get(GameRules.DO_WEATHER_CYCLE).set(false, server);
        com.windykindy49.dreamrift.plane.Nights.forced = 0;
        com.windykindy49.dreamrift.plane.Fair.forced = 0;
        com.windykindy49.dreamrift.plane.Ruins.paused = true;
        com.windykindy49.dreamrift.core.Invasion.paused = true;
        com.windykindy49.dreamrift.plane.Bottles.quiet = true;
        com.windykindy49.dreamrift.core.Inner.forced = 0;
        for (int cz = -4; cz <= 3; cz++) {
            for (int cx = -4; cx <= 3; cx++) {
                ow.setChunkForced(cx, cz, true);
                com.windykindy49.dreamrift.plane.Plane.world(server).setChunkForced(cx, cz, true);
            }
        }
        for (int cz = -1; cz <= 1; cz++) {
            for (int cx = -1; cx <= 1; cx++) {
                ow.getChunk(cx, cz);
            }
        }
        Y = ow.getTopY(Heightmap.Type.WORLD_SURFACE, 0, 0);
        home = new BlockPos(0, Y, 0);
        Dreamrift.LOG.info("SELFTEST note: the seed of this world is " + ow.getSeed());
        after(1, () -> {
            try {
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
                check("mixin audit", true);
            } catch (Throwable e) {
                Dreamrift.LOG.error("audit", e);
                check("mixin audit", false);
            }
            p = fake(server, "Dreamer");
            p.teleport(ow, 0.5, Y, 0.5, 0.0F, 0.0F);
        });
        DevWakingDoor.script(server, java.util.Set.of(System.getProperty("dreamrift.selftest.skip", "").split(",")));
        com.windykindy49.dreamrift.quiet.DevQuiet.script(server, java.util.Set.of(System.getProperty("dreamrift.selftest.skip", "").split(",")));
        com.windykindy49.dreamrift.quiet.DevQuietGuards.script(server, java.util.Set.of(System.getProperty("dreamrift.selftest.skip", "").split(",")));
        after(5, () -> done = true);
    }

    /** The run is over once this tick is. */
    static void enough() {
        done = true;
    }

    private static void script(MinecraftServer server) {
        // the number of the world, so that a run that went wrong can be laid again: SEED=<number> test.sh
        Dreamrift.LOG.info("SELFTEST note: world seed " + server.getOverworld().getSeed());
        ow = server.getOverworld();
        ow.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
        // the nights of the plane are plain ones unless a check asks for another: a starfall or a migration that the calendar happened to bring would stir what other checks count on
        com.windykindy49.dreamrift.plane.Nights.forced = 0;
        com.windykindy49.dreamrift.plane.Fair.forced = 0;
        com.windykindy49.dreamrift.plane.Ruins.paused = true;
        // nor is anything counted towards an invasion, nor does a bottle come drifting, unless a check asks for it
        com.windykindy49.dreamrift.core.Invasion.paused = true;
        com.windykindy49.dreamrift.plane.Bottles.quiet = true;
        // nor has any creature's dream a second rift
        com.windykindy49.dreamrift.core.Inner.forced = 0;
        // nor is a night a nightmare by chance: one in sixteen is, once a dreamer has slept their fill twice, and whatever was to be done in that dream could not be
        com.windykindy49.dreamrift.core.Nightmares.quiet = true;
        // the script's player sends no steps, so the world does not wake around it when it is moved: the places it will work in are kept awake
        // (the first of them is about its bed, at the middle of the world: the world's own spawn, which would keep that awake, lies now and then too far off)
        for (int[] r : new int[][]{{-3, -3, 3, 3}, {11, 11, 26, 22}, {67, 67, 70, 70}, {74, 74, 80, 80}}) {
            for (int cz = r[1]; cz <= r[3]; cz++) {
                for (int cx = r[0]; cx <= r[2]; cx++) {
                    ow.setChunkForced(cx, cz, true);
                }
            }
        }
        for (int cz = -4; cz <= 4; cz++) {
            for (int cx = -4; cx <= 4; cx++) {
                com.windykindy49.dreamrift.plane.Plane.world(server).setChunkForced(cx, cz, true);
            }
        }
        // what lives in a dream is seen only where the world is awake; a real dreamer has a moment before it looks around, the script does not,
        // so the two plots it dreams on are kept awake from the start
        for (int plot = 0; plot < 2; plot++) {
            net.minecraft.util.math.ChunkPos c = new net.minecraft.util.math.ChunkPos(DreamWorld.origin(plot));
            for (int dz = -7; dz <= 7; dz++) {
                for (int dx = -7; dx <= 7; dx++) {
                    DreamWorld.world(server).setChunkForced(c.x + dx, c.z + dz, true);
                }
            }
        }
        ow.getGameRules().get(GameRules.DO_WEATHER_CYCLE).set(false, server);
        // (the height of a column that is not loaded is read as the bottom of the world: the middle of the world is loaded first)
        for (int cz = -1; cz <= 1; cz++) {
            for (int cx = -1; cx <= 1; cx++) {
                ow.getChunk(cx, cz);
            }
        }
        Y = ow.getTopY(Heightmap.Type.WORLD_SURFACE, 0, 0);
        // where the middle of the world is under water a body would lie down on the bottom, a long way under where the script reckons the ground:
        // there the script lays itself a floor of stone on the water about its bed, and works on that
        boolean wet = false;
        for (int z = -8; z <= 48 && !wet; z += 2) {
            for (int x = -8; x <= 48 && !wet; x += 2) {
                wet = !ow.getFluidState(new BlockPos(x, Y - 1, z)).isEmpty();
            }
        }
        if (wet) {
            for (int cz = -1; cz <= 3; cz++) {
                for (int cx = -1; cx <= 3; cx++) {
                    ow.getChunk(cx, cz);
                }
            }
            for (BlockPos q : BlockPos.iterate(-8, Y - 1, -8, 48, Y - 1, 48)) {
                ow.setBlockState(q, Blocks.STONE.getDefaultState(), 2);
            }
            for (BlockPos q : BlockPos.iterate(-8, Y, -8, 48, Y + 6, 48)) {
                if (!ow.getBlockState(q).isAir()) {
                    ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
                }
            }
            Dreamrift.LOG.info("SELFTEST note: the middle of this world is under water: a floor of stone is laid on it at " + (Y - 1));
        } else {
            // (and on a slope one would slide away from one's bed)
            com.windykindy49.dreamrift.guard.watch.WatchTest1.level(ow, new BlockPos(20, Y, 20), 28);
        }
        home = new BlockPos(0, Y, 0);
        bedFoot = new BlockPos(2, Y, 0);
        bedHead = bedFoot.north();

        Dreamrift.LOG.info("SELFTEST note: world seed " + ow.getSeed());
        // -Ddreamrift.selftest.only=h : the sittings of the hotel and nothing before them
        if ("h".equals(System.getProperty("dreamrift.selftest.only"))) {
            com.windykindy49.dreamrift.hotel.HotelTests.script(server);
            after(10, () -> done = true);
            return;
        }
        after(1, () -> {
            try {
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
                check("mixin audit", true);
            } catch (Throwable e) {
                Dreamrift.LOG.error("audit", e);
                check("mixin audit", false);
            }
            check("dream dimension exists", DreamWorld.world(server) != null);
            check("items registered", Registries.ITEM.getIds().stream().filter(i -> i.getNamespace().equals("dreamrift") && !i.getPath().matches(APART)).count() == 170);
            check("blocks registered", Registries.BLOCK.getIds().stream().filter(i -> i.getNamespace().equals("dreamrift") && !i.getPath().matches(APART)).count() == 105);
            check("entities registered", Registries.ENTITY_TYPE.getIds().stream().filter(i -> i.getNamespace().equals("dreamrift") && !i.getPath().matches(APART)).count() == 45);
            // ---- the deeds: the tab of advancements, filled from what a dreamer knows and is
            {
                net.minecraft.server.ServerAdvancementLoader deeds = server.getAdvancementLoader();
                long count = deeds.getAdvancements().stream().filter(a -> a.getId().getNamespace().equals("dreamrift") && a.getId().getPath().startsWith("deeds/") && !chapter(a.getId().getPath().substring(6))).count();
                boolean shown = deeds.getAdvancements().stream().filter(a -> a.getId().getNamespace().equals("dreamrift")).allMatch(a -> a.getDisplay() != null
                    && (a.getParent() != null || a.getId().getPath().endsWith("/root")));
                check("the deeds are a tab of their own: a root and fifty-six deeds under it, each with a face", count == 57 && shown);
                ServerPlayerEntity doer = fake(server, "Doer");
                java.util.function.Predicate<String> done = id -> doer.getAdvancementTracker().getProgress(deeds.get(Dreamrift.id("deeds/" + id))).isDone();
                boolean none = !done.test("lighthouse") && !done.test("rank_1") && !done.test("all_fears") && !done.test("whole_book");
                com.windykindy49.dreamrift.core.Sonnik.learn(doer, "lighthouse");
                boolean one = done.test("lighthouse") && !done.test("shop");
                DreamerState.of(doer).rank = com.windykindy49.dreamrift.core.Dreamer.RANK_LUCID;
                com.windykindy49.dreamrift.core.Deeds.level(doer);
                boolean ranks = done.test("rank_1") && done.test("rank_2") && !done.test("rank_3");
                check("a chapter that opens is a deed done, and a rank held is one too, with those below it", none && one && ranks);
                for (String e : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                    if (e.startsWith("fear_")) {
                        com.windykindy49.dreamrift.core.Sonnik.learn(doer, e);
                    }
                }
                boolean fears = done.test("all_fears") && !done.test("whole_book");
                for (String e : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                    DreamerState.of(doer).known.add(e.startsWith("page_") ? "story." + e.substring(5) : "entry." + e);
                }
                boolean late = !done.test("eater");
                com.windykindy49.dreamrift.core.Deeds.level(doer);
                Dreamrift.LOG.info("SELFTEST note: deeds fears " + fears + " late " + late + " eater " + done.test("eater") + " book " + done.test("whole_book") + " first " + done.test("first_island")
                    + " all_fears " + done.test("all_fears"));
                check("nine fears known are a deed, the whole book is another, and one who knew it all before is given what they had earned", fears && late && done.test("eater") && done.test("whole_book")
                    && done.test("first_island"));
                server.getPlayerManager().remove(doer);
                // what Origins writes of a player is read without Origins: the origin of each layer
                net.minecraft.nbt.NbtCompound saved = new net.minecraft.nbt.NbtCompound(), parts = new net.minecraft.nbt.NbtCompound(), part = new net.minecraft.nbt.NbtCompound(),
                    layer = new net.minecraft.nbt.NbtCompound();
                net.minecraft.nbt.NbtList layers = new net.minecraft.nbt.NbtList();
                layer.putString("Layer", "origins:origin");
                layer.putString("Origin", com.windykindy49.dreamrift.core.Compat.DREAMWALKER);
                layers.add(layer);
                part.put("OriginLayers", layers);
                parts.put("origins:origin", part);
                saved.put("cardinal_components", parts);
                check("the origin of a player is read out of what Origins saves of them; with no Origins there, no one has an origin and nothing is worn in a slot",
                    com.windykindy49.dreamrift.core.Compat.originsIn(saved).equals(java.util.Set.of(com.windykindy49.dreamrift.core.Compat.DREAMWALKER))
                    && com.windykindy49.dreamrift.core.Compat.originsIn(new net.minecraft.nbt.NbtCompound()).isEmpty() && !com.windykindy49.dreamrift.core.Compat.origin(p, com.windykindy49.dreamrift.core.Compat.SANGUINE)
                    && !com.windykindy49.dreamrift.core.Compat.wears(p, ModItems.DREAMER_AMULET));
            }
            for (String t : new String[]{"entities/dream_moth", "entities/drowser", "entities/sleepless", "entities/shade", "blocks/dream_lode", "chests/sleep_shrine", "inject/old_chest"}) {
                check("loot table " + t, server.getLootManager().getLootTable(Dreamrift.id(t)) != LootTable.EMPTY);
            }
            for (String r : new String[]{"dreamer_headboard", "travel_pillow", "dream_vial", "sleepy_sand", "invigorating_brew", "alarm_clock", "hand_bell", "moth_net", "moth_lantern", "sleep_hourglass", "sonnik", "stone_bed"}) {
                check("recipe " + r, server.getRecipeManager().get(Dreamrift.id(r)).isPresent());
            }
            p = fake(server, "Dreamer");
            p.teleport(ow, 0.5, Y, 0.5, 0.0F, 0.0F);
            ow.setBlockState(bedFoot, Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH).with(BedBlock.PART, BedPart.FOOT));
            ow.setBlockState(bedHead, Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH).with(BedBlock.PART, BedPart.HEAD));
            ow.setBlockState(bedHead.north(), ModBlocks.DREAMER_HEADBOARD.getDefaultState());
            ow.setBlockState(bedHead.east(), Blocks.GOLD_BLOCK.getDefaultState());
            p.getInventory().insertStack(new ItemStack(Items.DIAMOND, 3));
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM_VIAL));
            p.setHealth(15.0F);
            night();
        });
        // ---- a player without devices: nothing is recorded as awakened, nothing changes
        after(5, () -> {
            check("not awakened before first sleep", !SleepManager.isAwakened(p));
            DayDiary.note(p, DayDiary.FALL, "", 60);
            check("diary ignores one who does not dream", DreamerState.of(p).diary.isEmpty());
            looker = fake(server, "Looker");
            looker.teleport(ow, bedFoot.getX() + 3.5, bedFoot.getY(), bedFoot.getZ() + 0.5, 90.0F, 20.0F);
            bedSleep();
            check("lies down in bed", p.isSleeping());
        });
        after(30, () -> check("still only lying at 30 ticks", p.isSleeping() && !SleepManager.isDreaming(p)));
        after(1, () -> PIPES.get(looker.getUuid()).outboundMessages().clear());
        after(39, () -> {
            // what one who stands by the bed is told of all this
            boolean rose = false, gone = false, body0 = false;
            for (Object o : PIPES.get(looker.getUuid()).outboundMessages()) {
                rose |= o instanceof net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket a && a.getAnimationId() == net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket.WAKE_UP;
                gone |= o instanceof net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
                body0 |= o instanceof net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket e && e.getEntityType() == ModEntities.SLEEPING_BODY;
                if (o instanceof net.minecraft.network.packet.s2c.play.BundleS2CPacket all) {
                    for (Object in : all.getPackets()) {
                        body0 |= in instanceof net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket e && e.getEntityType() == ModEntities.SLEEPING_BODY;
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: the onlooker: " + PIPES.get(looker.getUuid()).outboundMessages().size() + " messages, rose " + rose + ", gone " + gone + ", body " + body0);
            check("those about a sleeper see them go from their bed into the dream without getting up first, and their body lies there", !rose && gone && body0);
            server.getPlayerManager().remove(looker);
            PIPES.remove(looker.getUuid());
            looker = null;
            check("in the dream after falling asleep", SleepManager.isDreaming(p));
            check("awakened now", SleepManager.isAwakened(p) && d().rank == Dreamer.RANK_SLEEPER);
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            check("body lies in the bed", body != null && body.getBlockPos().equals(bedHead) && body.isInBed());
            check("waking things stay on the body", countItem(Items.DIAMOND) == 0);
            check("vial comes along", !vial().isEmpty());
            check("dream self is whole", p.getHealth() == p.getMaxHealth());
            ServerWorld dw = DreamWorld.world(server);
            BlockPos o = DreamWorld.origin(d().plot);
            check("bed stands in the middle of the dream", dw.getBlockState(o).getBlock() instanceof BedBlock);
            check("the room came along (gold block)", dw.getBlockState(o.east()).isOf(Blocks.GOLD_BLOCK));
            check("headboard came along", dw.getBlockState(o.north()).isOf(ModBlocks.DREAMER_HEADBOARD));
            check("dreams hang in the air", inPlot(DreamMoteEntity.class).size() >= 6);
            // the drift of the dream: small things in the air about it, none at the height one walks at
            drift = new java.util.ArrayList<>(com.windykindy49.dreamrift.core.Drifts.LAST);
            Dreamrift.LOG.info("SELFTEST note: the drift of the first dream: " + com.windykindy49.dreamrift.core.Drifts.lastHung + " things, " + drift.size() + " blocks");
            check("small things hang in the air about the dream, well over where one walks or well under it, and each is there",
                com.windykindy49.dreamrift.core.Drifts.lastHung >= 5 && drift.size() >= 10 && drift.stream().allMatch(q -> !dw.getBlockState(q).isAir() && Math.abs(q.getY() - o.getY()) >= 5
                    && Math.abs(q.getX() - o.getX()) <= DreamWorld.EDGE && Math.abs(q.getZ() - o.getZ()) <= DreamWorld.EDGE));
            check("entry first_dream learnt", Sonnik.knows(d(), "first_dream"));
            SleepManager.tryWake(p);
            check("cannot wake in the first five seconds", SleepManager.isDreaming(p));
            DreamMoteEntity mote = inPlot(DreamMoteEntity.class).get(0);
            p.teleport(dw, mote.getX(), mote.getY(), mote.getZ(), 0.0F, 0.0F);
            mote.onPlayerCollision(p);
            check("mote gives a dream", countItem(ModItems.DREAM) == 1 && d().dreamsThisSleep == 1 && mote.isRemoved());
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, 5));
            vialBefore = DreamVialItem.dreams(vial());
            ItemStack v = vial();
            hold(v);
            v.getItem().use(dw, p, Hand.MAIN_HAND);
            check("vial draws dreams in", DreamVialItem.dreams(p.getMainHandStack()) == 6 && countItem(ModItems.DREAM) == 0);
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, 4));
            p.getInventory().insertStack(new ItemStack(ModItems.DREAMSTONE, 2));
            p.teleport(dw, o.getX() + 0.5 + DreamWorld.EDGE + 6, o.getY() + 3, o.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(3, () -> {
            BlockPos o = DreamWorld.origin(d().plot);
            double dx = p.getX() - (o.getX() + 0.5);
            check("edge throws back", Math.abs(dx) <= DreamWorld.EDGE && SleepManager.isDreaming(p));
            check("entry edge learnt", Sonnik.knows(d(), "edge"));
            p.teleport(DreamWorld.world(server), o.getX() + 1.5, o.getY() + 1.0, o.getZ() + 1.5, 0.0F, 0.0F);
            p.setVelocity(0, 0, 0);
            ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + 22490L);
        });
        after(40, () -> {
            check("dawn is held while everyone dreams", TimeRules.holding() && ow.getTimeOfDay() % 24000L == TimeRules.PREDAWN);
            check("entry long_night learnt", Sonnik.knows(d(), "long_night"));
            SleeplessEntity s = TimeRules.summon(SleepManager.body(p.getUuid()));
            check("the held night sends one of the Sleepless", s != null && s.isAlive());
            if (s != null) {
                s.discard();
            }
        });
        after(70, () -> {
            healthBefore = 15.0F;
            SleepManager.tryWake(p);
            check("woke by own will", !SleepManager.isAsleep(p) && p.getWorld() == ow);
            check("waker brings the morning", ow.getTimeOfDay() % 24000L < 200L);
            check("back by the bed", p.getBlockPos().isWithinDistance(bedHead, 3.5));
            check("waking things are back", countItem(Items.DIAMOND) == 3);
            check("loose dreams melted", countItem(ModItems.DREAM) == 0);
            check("vial kept its dreams", DreamVialItem.dreams(vial()) == 6);
            check("dream blocks wait in the dream inventory", countItem(ModItems.DREAMSTONE) == 0 && !d().dreamInventory.isEmpty());
            check("health as it was on the body", Math.abs(p.getHealth() - healthBefore) < 0.01F);
            check("body gone", SleepManager.body(p.getUuid()) == null && ow.getEntitiesByClass(SleepingBodyEntity.class, new Box(bedHead).expand(8), e -> true).isEmpty());
            BlockPos o = DreamWorld.origin(d().plot);
            check("dream cleared", DreamWorld.world(server).getBlockState(o).isAir() && inPlot(DreamMoteEntity.class).isEmpty());
            check("and its drift is gone with it", !drift.isEmpty() && drift.stream().allMatch(q -> DreamWorld.world(server).getBlockState(q).isAir()));
            ItemStack v = vial();
            hold(v);
            v.getItem().use(ow, p, Hand.MAIN_HAND);
            check("awake the vial pours dreams that last", countItem(ModItems.DREAM) == 6 && DreamVialItem.dreams(p.getMainHandStack()) == 0);
        });
        // ---- on the ground, by day; the body is struck
        after(10, () -> {
            day();
            p.teleport(ow, 6.5, Y, 6.5, 0.0F, 0.0F);
            p.setHealth(18.0F);
        });
        after(5, () -> {
            check("falls asleep on the ground by day", SleepManager.fallAsleep(p, false) && SleepManager.isDreaming(p));
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            check("body lies on the ground", body != null && !body.isInBed());
            check("dream inventory came back", countItem(ModItems.DREAMSTONE) == 2);
        });
        after(20, () -> {
            long before = ow.getTimeOfDay();
            SleepManager.body(p.getUuid()).damage(ow.getDamageSources().generic(), 3.0F);
            check("a blow to the body wakes", !SleepManager.isAsleep(p) && p.getWorld() == ow);
            check("the blow reaches the sleeper", p.getHealth() < 18.0F && p.getHealth() >= 14.9F);
            check("woken, one brings no morning", Math.abs(ow.getTimeOfDay() - before) < 5L);
            check("entry body learnt", Sonnik.knows(d(), "body"));
        });
        // ---- dying in a dream
        after(10, () -> {
            p.setHealth(20.0F);
            SleepManager.fallAsleep(p, false);
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, 3));
            ItemStack v = vial();
            if (!v.isEmpty()) {
                DreamVialItem.fill(v, 3);
            }
        });
        after(10, () -> {
            p.damage(p.getDamageSources().generic(), 1000.0F);
            check("death in a dream only wakes", p.isAlive() && !SleepManager.isAsleep(p) && p.getWorld() == ow);
            check("weary after dying in a dream", p.hasStatusEffect(ModEffects.WEARINESS));
            check("dreams gathered that sleep are lost with the vial's", DreamVialItem.dreams(vial()) == 0);
            check("the weary cannot sleep", !SleepManager.fallAsleep(p, false));
            p.removeStatusEffect(ModEffects.WEARINESS);
        });
        // ---- falling out
        after(5, () -> SleepManager.fallAsleep(p, false));
        after(5, () -> p.teleport(DreamWorld.world(server), p.getX(), DreamWorld.FALL_BELOW - 5, p.getZ(), 0.0F, 0.0F));
        after(4, () -> {
            check("falling out of the dream wakes", !SleepManager.isAsleep(p) && p.getWorld() == ow && p.hasStatusEffect(ModEffects.WEARINESS));
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.setHealth(20.0F);
        });
        // ---- the places one lives in, and the diary of the day
        after(5, () -> {
            BlockPos lived = new BlockPos(40, Y, 40);
            for (BlockPos q : BlockPos.iterate(lived.add(-2, -1, -2), lived.add(2, -1, 2))) {
                ow.setBlockState(q, Blocks.EMERALD_BLOCK.getDefaultState());
            }
            p.teleport(ow, 40.5, Y, 40.5, 0.0F, 0.0F);
        });
        after(5, () -> {
            p.setOnGround(true);
            for (int i = 0; i < 30; i++) {
                Visits.mark(p, d(), ow.getTimeOfDay() / 24000L);
            }
            check("a lived-in place is remembered", Visits.top(d(), 1).get(0).snapshot != null);
            DayDiary.note(p, DayDiary.KILLED_BY, "minecraft:creeper", 100);
            DayDiary.note(p, DayDiary.FALL, "", 60);
            DayDiary.note(p, DayDiary.ORE, "minecraft:diamond_ore", 50);
            DayDiary.note(p, DayDiary.STORM, "", 20);
            check("diary keeps the day", d().diary.size() == 4);
            p.teleport(ow, 6.5, Y, 6.5, 0.0F, 0.0F);
        });
        after(5, () -> {
            SleepManager.fallAsleep(p, false);
            check("the lived-in place is an island", blocksInPlot(Blocks.EMERALD_BLOCK) >= 20);
            check("a path of light leads to it", blocksInPlot(ModBlocks.DREAM_GLAZE) >= 10);
            List<ShadeEntity> shades = inPlot(ShadeEntity.class);
            check("what killed by day walks the dream", shades.size() == 1 && shades.get(0).getSource() == EntityType.CREEPER && shades.get(0).isFromDiary());
            check("the fall left a pit", blocksInPlot(ModBlocks.CLOUD_WOOL) >= 9);
            check("ore glitters in the ground", blocksInPlot(ModBlocks.DREAM_LODE) >= 1);
            check("only the three brightest come", d().diary.isEmpty());
            check("entry diary learnt", Sonnik.knows(d(), "diary"));
            ShadeEntity shade = shades.isEmpty() ? null : shades.get(0);
            if (shade != null) {
                shade.damage(p.getDamageSources().playerAttack(p), 100.0F);
            }
        });
        after(30, () -> {
            check("entry shade learnt", Sonnik.knows(d(), "shade"));
            ServerWorld dw = DreamWorld.world(server);
            BlockPos o = DreamWorld.origin(d().plot);
            check("a Sleeper cannot break the dream", !p.interactionManager.tryBreakBlock(o.down()) || dw.getBlockState(o.down()).isAir());
        });
        // ---- alarm clock and bell
        after(5, () -> {
            BlockPos clock = new BlockPos(8, Y, 8);
            ow.setBlockState(clock, ModBlocks.ALARM_CLOCK.getDefaultState());
            int woke = AlarmClockBlock.ring(ow, clock);
            check("alarm clock wakes the sleeper", woke >= 1 && !SleepManager.isAsleep(p));
            ow.setBlockState(clock, Blocks.AIR.getDefaultState());
        });
        after(5, () -> SleepManager.fallAsleep(p, false));
        after(10, () -> {
            ServerPlayerEntity ringer = fake(server, "Ringer");
            ringer.teleport(ow, 7.5, Y, 7.5, 0.0F, 0.0F);
            ItemStack bell = new ItemStack(ModItems.HAND_BELL);
            ringer.setStackInHand(Hand.MAIN_HAND, bell);
            bell.getItem().use(ow, ringer, Hand.MAIN_HAND);
            check("hand bell wakes the sleeper", !SleepManager.isAsleep(p));
            ringer.networkHandler.onDisconnected(Text.literal("done"));
        });
        // ---- sleepy sand, vigour, sleeping creatures
        after(5, () -> {
            ZombieEntity z = EntityType.ZOMBIE.create(ow);
            z.refreshPositionAndAngles(12.5, Y, 12.5, 0.0F, 0.0F);
            z.setPersistent();
            // under a roof: the sun would set it alight, and nothing sleeps through that
            ow.setBlockState(new BlockPos(12, Y + 3, 12), Blocks.STONE.getDefaultState());
            ow.spawnEntity(z);
            z.setTarget(p);
            Slumber.sand(z);
            check("sand puts a creature to sleep", z.hasStatusEffect(ModEffects.SLEEP));
            ow.getServer().getCommandManager();
            STEPS.add(new Step(ow.getServer().getTicks() - lag + 20, () -> {
                check("a sleeping creature does not hunt", z.getTarget() == null && z.getVelocity().horizontalLengthSquared() < 0.0001);
                z.damage(ow.getDamageSources().generic(), 1.0F);
                check("hurt wakes it", !z.hasStatusEffect(ModEffects.SLEEP));
                z.discard();
            }));
            p.addStatusEffect(new StatusEffectInstance(ModEffects.VIGOR, 200, 0));
            Slumber.sand(p);
            check("vigour keeps sand off", !p.hasStatusEffect(ModEffects.DROWSINESS));
            p.removeStatusEffect(ModEffects.VIGOR);
            check("when vigour ends drowsiness comes", p.hasStatusEffect(ModEffects.DROWSINESS));
            p.removeStatusEffect(ModEffects.DROWSINESS);
            // milk, a totem and the command take all effects off in one walk over them: what comes after vigour must not get in its way
            p.addStatusEffect(new StatusEffectInstance(ModEffects.VIGOR, 200, 0));
            p.addStatusEffect(new StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.SPEED, 200, 0));
            boolean whole = true;
            try {
                p.clearStatusEffects();
            } catch (java.util.ConcurrentModificationException e) {
                whole = false;
            }
            check("milk drunk over vigour does not stop the server", whole && !p.hasStatusEffect(ModEffects.VIGOR) && !p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SPEED));
            check("and drowsiness comes after it all the same", p.hasStatusEffect(ModEffects.DROWSINESS));
            p.clearStatusEffects();
            Slumber.sand(p);
            check("sand makes a player drowsy", p.hasStatusEffect(ModEffects.DROWSINESS) && !SleepManager.isAsleep(p));
            Slumber.sand(p);
            check("a second handful puts a dreamer to sleep where they stand", SleepManager.isDreaming(p));
        });
        after(25, () -> {
            // one of the Sleepless comes for the body
            night();
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            SleeplessEntity s = ModEntities.SLEEPLESS.create(ow);
            s.refreshPositionAndAngles(body.getX() + 5.0, Y, body.getZ(), 0.0F, 0.0F);
            ow.spawnEntity(s);
            guard = true;
        });
        after(160, () -> {
            check("the Sleepless walks to the body and wakes it with a blow", !SleepManager.isAsleep(p) && guardHealth > 0.0F && guardHealth < 20.0F);
            ow.getEntitiesByClass(SleeplessEntity.class, new Box(home).expand(64), e -> true).forEach(Entity::discard);
            p.setHealth(20.0F);
        });
        // ---- moths, net, lantern, Drowser
        after(5, () -> {
            BlockPos flower = new BlockPos(-10, Y, -10);
            ow.setBlockState(flower.down(), Blocks.GRASS_BLOCK.getDefaultState());
            ow.setBlockState(flower, Blocks.POPPY.getDefaultState());
            int made = 0;
            for (int i = 0; i < 300 && made == 0; i++) {
                made = NightSpawns.moths(ow, flower);
            }
            List<DreamMothEntity> moths = ow.getEntitiesByClass(DreamMothEntity.class, new Box(flower).expand(30), e -> true);
            check("moths come to flowers at night", made >= 1 && !moths.isEmpty());
            if (!moths.isEmpty()) {
                ItemStack net = new ItemStack(ModItems.MOTH_NET);
                hold(net);
                net.getItem().useOnEntity(net, p, moths.get(0), Hand.MAIN_HAND);
                check("net takes a moth alive", countItem(ModItems.CAUGHT_MOTH) == 1 && moths.get(0).isRemoved());
            }
            BlockPos lantern = flower.add(2, 0, 0);
            ow.setBlockState(lantern, ModBlocks.MOTH_LANTERN.getDefaultState().with(MothLanternBlock.POLLEN, 2));
            check("lantern sees flowers", MothLanternBlock.flowersNear(ow, lantern));
            ow.getBlockState(lantern).onUse(ow, p, Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(lantern.toCenterPos(), Direction.UP, lantern, false));
            check("lantern gives its pollen", countItem(ModItems.DREAM_POLLEN) == 2 && ow.getBlockState(lantern).get(MothLanternBlock.POLLEN) == 0);
            // (on a flat world a village may lie here: its hedge between the two of them hides the one from the other, and it throws at whom it sees)
            for (BlockPos q : BlockPos.iterate(-13, Y, -7, -6, Y + 5, 2)) {
                if (!ow.getBlockState(q).isAir()) {
                    ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
                }
            }
            DrowserEntity dr = ModEntities.DROWSER.create(ow);
            dr.setAnchor(new BlockPos(-10, Y, -4));
            dr.refreshPositionAndAngles(-9.5, Y + 2.6, -3.5, 0.0F, 0.0F);
            ow.spawnEntity(dr);
            p.teleport(ow, -9.5, Y, 0.5, 180.0F, 0.0F);
            dr.damage(p.getDamageSources().playerAttack(p), 1.0F);
            check("a struck Drowser is roused", dr.isAngry());
        });
        after(100, () -> {
            check("a roused Drowser showers the striker with sand", p.hasStatusEffect(ModEffects.DROWSINESS) || SleepManager.isAsleep(p)
                || !ow.getEntitiesByClass(SleepySandEntity.class, new Box(home).expand(64), e -> true).isEmpty());
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.removeStatusEffect(ModEffects.DROWSINESS);
            day();
        });
        after(120, () -> {
            check("moths are gone by day", ow.getEntitiesByClass(DreamMothEntity.class, new Box(home).expand(64), e -> true).isEmpty());
            check("Drowsers are gone by day", ow.getEntitiesByClass(DrowserEntity.class, new Box(home).expand(64), e -> true).isEmpty());
        });
        // ---- stage three: the dreams of creatures
        after(5, () -> {
            check("dream templates are loaded", com.windykindy49.dreamrift.core.MobDreams.count() >= 16);
            check("a cow dreams of the farm, a zombie darkly", com.windykindy49.dreamrift.core.MobDreams.of(EntityType.COW).trees() == 1
                && com.windykindy49.dreamrift.core.MobDreams.of(EntityType.ZOMBIE).dark() && com.windykindy49.dreamrift.core.MobDreams.of(EntityType.SALMON).pool() != null);
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            for (int i = 0; i < 14; i++) {
                net.minecraft.entity.passive.CowEntity cow = EntityType.COW.create(ow);
                cow.refreshPositionAndAngles(home.getX() + 6.5 + i % 7, Y, home.getZ() + 6.5 + i / 7 * 2, 0.0F, 0.0F);
                cow.setPersistent();
                ow.spawnEntity(cow);
                cows.add(cow);
            }
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, cows.get(0), Hand.MAIN_HAND);
            check("the spindle does nothing to one who is awake", !SleepManager.isAsleep(p));
        });
        after(2, () -> {
            night();
            // (the night is waited out among whatever walks in it: a zombie of the village has killed the dreamer here before, and everything after it fell with them)
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, 640, 4, false, false, false));
        });
        // (three looks round, one every ten seconds: at one the cows nod off, a quarter of them at a time, and at the next the dreamer notices
        // that they sleep. Two looks were not always enough for one of the nearer cows to be asleep in time)
        after(620, () -> {
            p.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.RESISTANCE);
            p.setHealth(p.getMaxHealth());
            for (net.minecraft.entity.passive.CowEntity cow : cows) {
                if (Slumber.sleeps(cow) && cow.getCommandTags().contains(Slumber.NATURAL)) {
                    host = cow;
                }
            }
            check("animals fall asleep by themselves at night", host != null);
            if (host == null) {
                host = cows.get(0);
                Slumber.sleep(host, 4000);
            }
            p.teleport(ow, host.getX() + 1.5, Y, host.getZ(), 0.0F, 0.0F);
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, host, Hand.MAIN_HAND);
        });
        after(5, () -> {
            check("the spindle leads into the dream of a sleeping creature", SleepManager.isDreaming(p) && d().hostType.equals("minecraft:cow"));
            check("the body lies beside the creature", SleepManager.body(p.getUuid()) != null && SleepManager.body(p.getUuid()).squaredDistanceTo(host) < 16.0);
            check("a cow dreams of a meadow", blocksInPlot(Blocks.GRASS_BLOCK) > 100 && blocksInPlot(ModBlocks.DREAM_GLAZE) == 0);
            check("there are dreams to gather in it", inPlot(DreamMoteEntity.class).size() >= 4);
            List<net.minecraft.entity.ItemEntity> lying = inPlot(net.minecraft.entity.ItemEntity.class);
            check("the first dream of a kind holds its scrap", lying.size() == 1 && lying.get(0).getStack().isOf(ModItems.DREAM_FRAGMENT)
                && "minecraft:cow".equals(String.valueOf(com.windykindy49.dreamrift.item.DreamFragmentItem.mob(lying.get(0).getStack()))));
            if (!lying.isEmpty()) {
                p.getInventory().insertStack(lying.get(0).getStack().copy());
                lying.get(0).discard();
            }
            host.removeStatusEffect(ModEffects.SLEEP);
        });
        after(60, () -> check("the dream holds a little after the creature wakes", SleepManager.isDreaming(p)));
        after(80, () -> {
            check("then it goes out", !SleepManager.isAsleep(p) && p.getWorld() == ow);
            check("the scrap comes through into the waking world", countItem(ModItems.DREAM_FRAGMENT) == 1);
            check("and the kind is remembered", d().known.contains("fragment.minecraft:cow") && Sonnik.knows(d(), "fragments") && Sonnik.knows(d(), "spindle"));
            check("sleeping creatures are noticed in the book", Sonnik.knows(d(), "creature_sleep"));
            for (net.minecraft.entity.passive.CowEntity cow : cows) {
                cow.discard();
            }
            p.removeStatusEffect(ModEffects.WEARINESS);
            villager = EntityType.VILLAGER.create(ow);
            villager.refreshPositionAndAngles(home.getX() + 4.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            villager.setPersistent();
            ow.spawnEntity(villager);
            Slumber.sleep(villager, 6000);
            p.teleport(ow, home.getX() + 2.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(5, () -> {
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, villager, Hand.MAIN_HAND);
        });
        after(5, () -> {
            check("a villager dreams of the market", SleepManager.isDreaming(p) && blocksInPlot(Blocks.COBBLESTONE) > 100 && blocksInPlot(Blocks.RED_WOOL) >= 3);
            List<net.minecraft.entity.passive.VillagerEntity> keepers = inPlot(net.minecraft.entity.passive.VillagerEntity.class);
            check("and stands in it behind the stall", keepers.size() == 1 && keepers.get(0).getCommandTags().contains(DreamWorld.DREAM_KEEPER));
            if (!keepers.isEmpty()) {
                net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, keepers.get(0), null);
                net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, keepers.get(0), null);
            }
            check("spoken to, it gives one token", countItem(ModItems.VILLAGER_TOKEN) == 1);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(5, () -> {
            Dreamrift.LOG.info("SELFTEST note: after the market asleep=" + SleepManager.isAsleep(p) + " tokens=" + countItem(ModItems.VILLAGER_TOKEN) + " fragments=" + countItem(ModItems.DREAM_FRAGMENT));
            check("the token comes out of the dream", !SleepManager.isAsleep(p) && countItem(ModItems.VILLAGER_TOKEN) == 1 && countItem(ModItems.DREAM_FRAGMENT) == 1);
            check("the dream is cleared with its dreamer", inPlot(net.minecraft.entity.passive.VillagerEntity.class).isEmpty() && blocksInPlot(Blocks.COBBLESTONE) == 0);
            ItemStack token = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                if (p.getInventory().getStack(i).isOf(ModItems.VILLAGER_TOKEN)) {
                    token = p.getInventory().getStack(i);
                }
            }
            hold(token);
            ModItems.VILLAGER_TOKEN.useOnEntity(p.getMainHandStack(), p, villager, Hand.MAIN_HAND);
            check("shown the token, the villager thinks well of you", villager.getGossip().getReputationFor(p.getUuid(), t -> true) > 0 && countItem(ModItems.VILLAGER_TOKEN) == 0);
            villager.discard();
            p.removeStatusEffect(ModEffects.WEARINESS);
            undead = EntityType.ZOMBIE.create(ow);
            undead.refreshPositionAndAngles(home.getX() + 4.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            undead.setPersistent();
            // under a roof: by day the sun would set it alight, and nothing sleeps through that. (It goes dark under a new roof only once the server has a moment to spare: on one that is
            // behind it is as light there as before for a tick or two, and in each of them one zombie in twenty-five catches fire. So fire does nothing to this one)
            undead.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.FIRE_RESISTANCE, 6000, 0, false, false));
            ow.setBlockState(BlockPos.ofFloored(home.getX() + 4.5, Y + 3, home.getZ() + 0.5), Blocks.STONE.getDefaultState());
            ow.spawnEntity(undead);
            Slumber.sleep(undead, 6000);
        });
        after(5, () -> {
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, undead, Hand.MAIN_HAND);
        });
        after(5, () -> {
            Dreamrift.LOG.info("SELFTEST note: hunted dream shades=" + inPlot(ShadeEntity.class).size() + " motes=" + inPlot(DreamMoteEntity.class).size() + " dreaming=" + SleepManager.isDreaming(p));
            check("the hunted dream of the hunter: shades walk there", SleepManager.isDreaming(p) && !inPlot(ShadeEntity.class).isEmpty() && inPlot(DreamMoteEntity.class).size() >= 8);
            undead.kill();
        });
        after(130, () -> {
            check("the dream ends with the death of its dreamer", !SleepManager.isAsleep(p));
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.setHealth(p.getMaxHealth());
        });
        // the whole run has grown long: -Ddreamrift.selftest.skip=3,3b,4 leaves parts of it out, so that it can be gone through in two sittings
        // (the world is laid anew for every sitting, by chance unless a seed is given: with this line a sitting that failed can be laid again)
        Dreamrift.LOG.info("SELFTEST note: the seed of this world is " + server.getOverworld().getSeed());
        // (and out of which jar all this comes: with two of them in the folder of mods it is anybody's guess)
        Dreamrift.LOG.info("SELFTEST note: the mod is " + net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(Dreamrift.ID).map(m -> m.getOrigin().getPaths().toString()).orElse("?"));
        java.util.Set<String> skip = java.util.Set.of(System.getProperty("dreamrift.selftest.skip", "").split(","));
        if (!skip.contains("3")) {
            DevSelfTest3.script(server);
        }
        if (!skip.contains("3b")) {
            DevSelfTest3b.script(server);
        }
        if (!skip.contains("4")) {
            DevSelfTest4.script(server);
        }
        if (!skip.contains("5")) {
            DevSelfTest5.script(server);
        }
        if (!skip.contains("5b")) {
            DevSelfTest5b.script(server);
        }
        if (!skip.contains("5c")) {
            DevSelfTest5c.script(server);
        }
        if (!skip.contains("5d")) {
            DevSelfTest5d.script(server);
        }
        if (!skip.contains("5e")) {
            DevSelfTest5e.script(server);
        }
        if (!skip.contains("5f")) {
            DevSelfTest5f.script(server);
        }
        if (!skip.contains("5g")) {
            DevSelfTest5g.script(server);
        }
        if (!skip.contains("5h")) {
            DevSelfTest5h.script(server);
        }
        if (!skip.contains("5i")) {
            DevSelfTest5i.script(server);
        }
        if (!skip.contains("5j")) {
            DevSelfTest5j.script(server);
        }
        if (!skip.contains("5k")) {
            DevSelfTest5k.script(server);
            DevSelfTestBook.script(server);
        }
        if (!skip.contains("5l")) {
            DevSelfTest5l.script(server);
        }
        if (!skip.contains("5m")) {
            DevSelfTest5m.script(server);
        }
        if (!skip.contains("5r")) {
            DevSelfTest5r.script(server);
        }
        if (!skip.contains("5t")) {
            DevSelfTest5t.script(server);
        }
        if (!skip.contains("5u")) {
            DevSelfTest5u.script(server);
        }
        if (!skip.contains("5v")) {
            DevSelfTest5v.script(server);
        }
        if (!skip.contains("5w")) {
            DevSelfTest5w.script(server);
        }
        if (!skip.contains("5y")) {
            DevSelfTest5y.script(server);
        }
        if (!skip.contains("5z")) {
            DevSelfTest5z.script(server);
        }
        if (!skip.contains("g1")) {
            com.windykindy49.dreamrift.guard.watch.WatchTest1.script(server);
        }
        if (!skip.contains("g2")) {
            com.windykindy49.dreamrift.guard.watch.WatchTest2.script(server);
        }
        if (!skip.contains("x1")) {
            DevBreaks.script(server);
        }
        if (!skip.contains("g5")) {
            com.windykindy49.dreamrift.guard.strange.StrangeTest1.script(server);
        }
        if (!skip.contains("g6")) {
            com.windykindy49.dreamrift.guard.strange.StrangeTest2.script(server);
        }
        if (!skip.contains("g7")) {
            com.windykindy49.dreamrift.guard.strange.StrangeTest3.script(server);
        }
        // (a long one, and by itself: only where it is asked for by name)
        if (System.getProperty("dreamrift.trial") != null) {
            DevSelfTest5x.script(server);
        }
        DevWakingDoor.script(server, skip);
        DevDeepDoor.script(server, skip);
        com.windykindy49.dreamrift.quiet.DevQuiet.script(server, skip);
        com.windykindy49.dreamrift.guard.night.DevNightGuards.script(server, skip);
        com.windykindy49.dreamrift.guard.shade.DevShadeGuards.script(server, skip);
        com.windykindy49.dreamrift.guard.kept.DevKeptThings.script(server, skip);
        com.windykindy49.dreamrift.quiet.DevQuietGuards.script(server, skip);
        if (!skip.contains("6")) {
            DevSelfTest6.script(server);
        }
        if (!skip.contains("7")) {
            DevSelfTest7.script(server);
        }
        if (!skip.contains("7b")) {
            DevSelfTest7b.script(server);
        }
        if (!skip.contains("7c")) {
            DevSelfTest7c.script(server);
        }
        if (!skip.contains("8")) {
            DevSelfTest8.script(server);
        }
        DevBedDoor.script(server, skip);
        com.windykindy49.dreamrift.hotel.HotelTests.script(server);
        // ---- hourglass, shrine, book, leaving while asleep
        after(5, () -> {
            night();
            ow.setBlockState(bedHead.west(), ModBlocks.SLEEP_HOURGLASS.getDefaultState().with(SleepHourglassBlock.SETTING, 1));
            p.removeStatusEffect(ModEffects.WEARINESS);
        });
        after(5, () -> {
            bedSleep();
            check("lies down again", p.isSleeping());
        });
        after(70, () -> {
            check("hourglass sets the length of the sleep", SleepManager.isDreaming(p) && d().wakeAfter > 1000 && d().wakeAfter < 4000);
            d().wakeAfter = 60;
        });
        after(100, () -> {
            check("when the sand is out one wakes by oneself", !SleepManager.isAsleep(p));
            Dreamrift.LOG.info("SELFTEST note: woken by the hourglass at the hour " + ow.getTimeOfDay() % 24000L + ", players " + server.getPlayerManager().getPlayerList().stream().map(q -> q.getEntityName() + (SleepManager.isAsleep(q) ? " asleep" : " awake")).toList()
                + ", nailed " + com.windykindy49.dreamrift.core.BorrowedNight.nailed(server) + ", owed " + com.windykindy49.dreamrift.core.BorrowedNight.owed(server));
            check("and that brings the morning", ow.getTimeOfDay() % 24000L < 400L);
            SleepShrine.Piece piece = new SleepShrine.Piece(ow.random, 64, 64);
            BlockBox box = new BlockBox(48, ow.getBottomY(), 48, 96, ow.getTopY(), 96);
            piece.generate(ow, ow.getStructureAccessor(), ow.getChunkManager().getChunkGenerator(), ow.random, box, new ChunkPos(4, 4), new BlockPos(64, Y, 64));
            int beds = 0, chests = 0;
            StringBuilder where = new StringBuilder();
            // (it lies as deep as the ground does there, and on a slope that is not where the yard is)
            for (BlockPos q : BlockPos.iterate(60, Math.min(Y - 6, piece.getBoundingBox().getMinY()), 60, 78, Math.max(Y + 8, piece.getBoundingBox().getMaxY()), 78)) {
                if (ow.getBlockState(q).isOf(ModBlocks.STONE_BED)) {
                    beds++;
                }
                // only what the shrine itself holds: on a flat world a village may lie under the very spot, with a chest of its own
                if (ow.getBlockState(q).isOf(Blocks.CHEST) && piece.getBoundingBox().contains(q)) {
                    chests++;
                    where.append(' ').append(q.toShortString()).append(" on ").append(ow.getBlockState(q.down()).getBlock()).append(';');
                }
            }
            Dreamrift.LOG.info("SELFTEST note: shrine beds " + beds + " chests " + chests + " box " + piece.getBoundingBox() + " chests at" + where);
            check("shrine has its couch and chest", beds == 2 && chests == 1);
            check("book knows what was met", Sonnik.knows(d(), "moth") || Sonnik.knows(d(), "vial"));
            String learnt = Sonnik.learnRandom(p);
            check("a page teaches one new thing", learnt != null && Sonnik.knows(d(), learnt));
            day();
            boolean slept = SleepManager.fallAsleep(p, false);
            if (!slept) {
                Dreamrift.LOG.error("SELFTEST note: could not sleep; alive=" + p.isAlive() + " asleep=" + SleepManager.isAsleep(p) + " world=" + p.getWorld().getRegistryKey().getValue()
                    + " effects=" + p.getStatusEffects());
            }
        });
        after(10, () -> {
            check("asleep before leaving", SleepManager.isDreaming(p));
            p.networkHandler.onDisconnected(Text.literal("left"));
            Dreamer d = DreamerState.peek(server, p.getUuid());
            Dreamrift.LOG.info("SELFTEST note: after leaving asleep=" + d.asleep + " diamonds=" + p.getInventory().count(Items.DIAMOND) + " world=" + p.getWorld().getRegistryKey().getValue());
            check("leaving the game wakes: nothing is left in the dream", !d.asleep && p.getInventory().count(Items.DIAMOND) == 3);
        });
        after(10, () -> {
            // what was kept awake for the sittings is let go of: a world that is opened again fetches all of that in one tick, and a thousand chunks at once are more than the memory of a small server holds
            for (ServerWorld world : server.getWorlds()) {
                for (long at : world.getForcedChunks().toLongArray()) {
                    world.setChunkForced(net.minecraft.util.math.ChunkPos.getPackedX(at), net.minecraft.util.math.ChunkPos.getPackedZ(at), false);
                }
            }
            done = true;
        });
    }

    private static void tick(MinecraftServer server) {
        if (done) {
            return;
        }
        if (hold != null) {
            boolean ready;
            try {
                ready = hold.getAsBoolean();
            } catch (Throwable e) {
                Dreamrift.LOG.error("SELFTEST threw while waiting: " + holdWhat, e);
                fail++;
                ready = true;
            }
            if (!ready && --holdLeft > 0) {
                lag++;
                return;
            }
            if (!ready && holdWhat != null) {
                check("it does not take for ever: " + holdWhat, false);
            }
            hold = null;
        }
        int t = server.getTicks() - lag;
        if (guard && p != null && !SleepManager.isAsleep(p)) {
            // the blow has landed: the test player must outlive the lesson
            guard = false;
            guardHealth = p.getHealth();
            ow.getEntitiesByClass(SleeplessEntity.class, new Box(home).expand(64), e -> true).forEach(Entity::discard);
        }
        if (t == 30 && System.getProperty("dreamrift.held") != null) {
            DevHeld.script(server);
        } else if (t == 30) {
            String only = System.getProperty("dreamrift.selftest", "");
            if (DevDeepDoor.only()) {
                DevDeepDoor.quick(server);
            } else if (only.equals("waking")) {
                quick(server);
            } else if (only.equals("bedtest")) {
                DevBedDoor.quick(server);
            } else {
                script(server);
            }
        }
        for (int i = 0; i < STEPS.size(); i++) {
            Step s = STEPS.get(i);
            if (s.at == t) {
                try {
                    s.run.run();
                } catch (Throwable e) {
                    Dreamrift.LOG.error("SELFTEST FAIL step at " + s.at + " threw", e);
                    fail++;
                }
            }
        }
        if (done) {
            // (nothing of the mod's goes to the chat but what somebody has said, what is asked before a loss, and what a command answers)
            Dreamrift.LOG.info("SELFTEST said in the chat: " + SAID.get(false) + "; over the hotbar: " + SAID.get(true));
            Dreamrift.LOG.info("SELFTEST DONE pass=" + pass + " fail=" + fail);
            server.stop(false);
        }
    }
}
