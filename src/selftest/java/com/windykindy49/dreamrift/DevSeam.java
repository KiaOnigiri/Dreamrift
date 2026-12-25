package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.client.seam.Seam;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** Falling asleep, waking, falling out of a dream and going through a rift, frame after frame, as the one who plays sees it (-Ddreamrift.seam.shots=1). Never shipped. */
final class DevSeam {
    /** What is done, for how many ticks it is looked at, whether pictures are taken, and what has to have come about before the ticks are counted. */
    private record Scene(String name, int lasts, boolean shot, Consumer<ServerPlayerEntity> act, java.util.function.Predicate<ServerPlayerEntity> when) {
        Scene(String name, int lasts, boolean shot, Consumer<ServerPlayerEntity> act) {
            this(name, lasts, shot, act, v -> true);
        }
    }

    private static final BlockPos HOME = new BlockPos(200, 120, 200);
    private static final List<Scene> SCENES = new ArrayList<>();
    private static int inWorld, at = -1, ticks, frames, shotAt = -1, number, late;
    private static boolean over;
    private static volatile boolean done;

    private DevSeam() {
    }

    static void add(String name, int lasts, boolean shot, Consumer<ServerPlayerEntity> act) {
        SCENES.add(new Scene(name, lasts, shot, act));
    }

    static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(DevSeam::tick);
        WorldRenderEvents.END.register(c -> frames++);
        if (Boolean.getBoolean("dreamrift.seam.frames")) {
            WorldRenderEvents.START.register(c -> frame(c.tickDelta()));
        }
        if (System.getProperty("dreamrift.seam.bed") != null) {
            DevBedSeam.scenes();
            film();
            return;
        }
        SCENES.add(new Scene("0_home", 60, false, DevSeam::home));
        SCENES.add(new Scene("1_sleep", 230, true, DevSeam::sleep));
        SCENES.add(new Scene("1_wait", 40, false, v -> { }));
        SCENES.add(new Scene("2_wake", 150, true, SleepManager::tryWake));
        SCENES.add(new Scene("3_sleep", 230, false, DevSeam::sleep));
        SCENES.add(new Scene("4_fall", 130, true, v -> {
            BlockPos o = DreamWorld.origin(DreamerState.of(v).plot);
            v.teleport(v.getServerWorld(), o.getX() + 13.5, 76.0, o.getZ() + 11.5, -35.0F, 24.0F);
        }));
        SCENES.add(new Scene("5_sleep", 230, false, DevSeam::sleep));
        SCENES.add(new Scene("6_rift", 160, true, v -> com.windykindy49.dreamrift.plane.Plane.enter(v, DreamerState.of(v))));
        SCENES.add(new Scene("7_struck", 80, true, v -> SleepManager.wake(v, SleepManager.Wake.DAMAGE, 1.0F, v.getDamageSources().generic())));
        // somebody else's body in the bed, and three more beside it on the floor: their eyes are closed, whatever skin they wear
        SCENES.add(new Scene("8_body", 40, true, v -> body(v, true, 0)));
        SCENES.add(new Scene("8_more", 40, true, v -> {
            for (int k = 1; k <= 3; k++) {
                body(v, false, k);
            }
            v.teleport(v.getServerWorld(), HOME.getX() - 1.5, HOME.getY(), HOME.getZ() + 0.9, 0.0F, 62.0F);
        }));
        film();
        // rain about the one who sleeps, with every pitch in it, to hear by what is left of it how far the hearing has sunk: -Ddreamrift.seam.hear=true
        if (Boolean.getBoolean("dreamrift.seam.hear")) {
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                if (client.player != null && client.world != null && ++drops % 20 == 0) {
                    client.world.playSound(client.player.getX(), client.player.getY() + 1.0, client.player.getZ() + 1.0, com.windykindy49.dreamrift.hotel.HotelSounds.RAIN, net.minecraft.sound.SoundCategory.WEATHER, 0.25F, 1.0F, false);
                }
            });
        }
        // (only some of them: the beginnings of their names, with commas between; the hotel's, which begin with an h, are shown when they are asked for)
        com.windykindy49.dreamrift.hotel.HotelSeams.scenes((name, lasts, shot, act, when) -> SCENES.add(new Scene(name, lasts, shot, act, when)), HOME, DevSeam::sleep);
        String only = System.getProperty("dreamrift.seam.only", "");
        SCENES.removeIf(s -> only.isEmpty() ? s.name.startsWith("h") : java.util.Arrays.stream(only.split(",")).noneMatch(s.name::startsWith));
        // (some may be gone through without a picture)
        String quiet = System.getProperty("dreamrift.seam.quiet", "-");
        SCENES.replaceAll(s -> java.util.Arrays.stream(quiet.split(",")).anyMatch(s.name::startsWith) ? new Scene(s.name, s.lasts, false, s.act) : s);
    }

    private static void body(ServerPlayerEntity v, boolean inBed, int k) {
        ServerWorld w = v.getServerWorld();
        // (nobody owns it, and it would be gone in a tick: here it stays)
        com.windykindy49.dreamrift.entity.SleepingBodyEntity body = new com.windykindy49.dreamrift.entity.SleepingBodyEntity(com.windykindy49.dreamrift.registry.ModEntities.SLEEPING_BODY, w) {
            @Override
            public void tick() {
            }
        };
        body.setOwner(new java.util.UUID(5L, 71L * k + 3L), "Sleeper" + k);
        body.setInBed(inBed);
        body.refreshPositionAndAngles(inBed ? HOME.getX() + 0.5 : HOME.getX() - 2.4 + k * 0.9, HOME.getY() + (inBed ? 0.5625 : 0.0), inBed ? HOME.getZ() + 0.5 : HOME.getZ() + 2.4, 180.0F, 0.0F);
        w.spawnEntity(body);
        v.changeGameMode(GameMode.CREATIVE);
        v.teleport(w, HOME.getX() + 1.35, HOME.getY() + 0.1, HOME.getZ() + 0.75, 105.0F, 52.0F);
    }

    private static int drops;
    /** The name of the picture that is being drawn, if it is wanted. */
    private static String drawn;

    /** Every picture that is drawn of what is looked at, with the moment it is of in its name, in thousandths of a tick: -Ddreamrift.seam.frames=true. */
    private static void frame(float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (drawn != null) {
            // (what stands there now is the picture before this one, whole, with all that lies over the world)
            number++;
            ScreenshotRecorder.saveScreenshot(client.runDirectory, drawn + ".png", client.getFramebuffer(), text -> { });
        }
        drawn = at >= 0 && at < SCENES.size() && SCENES.get(at).shot && done ? String.format(java.util.Locale.ROOT, "f_%s_%07d", SCENES.get(at).name, Math.round((ticks + delta) * 1000.0F)) : null;
    }

    /** Slowly, a picture for every tick, so that they can be put together into a film: -Ddreamrift.seam.film=<ms for a tick>, and the same for the pace of the server. What is not looked at goes by as fast as ever. */
    private static void film() {
        int film = Integer.getInteger("dreamrift.seam.film", 0);
        if (film > 0) {
            ClientTickEvents.START_CLIENT_TICK.register(client -> slow(client, at >= 0 && at < SCENES.size() && SCENES.get(at).shot ? film : 50));
        }
    }

    private static int slowed;

    private static void slow(MinecraftClient client, int ms) {
        if (slowed == ms) {
            return;
        }
        slowed = ms;
        System.setProperty("dreamrift.selftest.pace", String.valueOf(ms));
        try {
            for (java.lang.reflect.Field f : MinecraftClient.class.getDeclaredFields()) {
                if (f.getType() == net.minecraft.client.render.RenderTickCounter.class) {
                    f.setAccessible(true);
                    Object counter = f.get(client);
                    for (java.lang.reflect.Field g : counter.getClass().getDeclaredFields()) {
                        if (g.getType() == float.class && java.lang.reflect.Modifier.isFinal(g.getModifiers())) {
                            g.setAccessible(true);
                            g.setFloat(counter, ms);
                            Dreamrift.LOG.info("SEAM a tick lasts " + g.getFloat(counter) + " ms");
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException e) {
            Dreamrift.LOG.error("SEAM the clock cannot be slowed", e);
        }
    }

    static void home(ServerPlayerEntity v) {
        ServerWorld over = v.getServer().getOverworld();
        over.setTimeOfDay(14500L);
        over.getGameRules().get(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE).set(false, v.getServer());
        over.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_SPAWNING).set(false, v.getServer());
        DevWonders.home(over, HOME);
        furnish(over, HOME);
        v.changeGameMode(GameMode.SURVIVAL);
        v.teleport(over, HOME.getX() + 1.5, HOME.getY(), HOME.getZ() + 0.5, 0.0F, 0.0F);
        Dreamer d = DreamerState.of(v);
        d.awakened = true;
        Visits.Place place = new Visits.Place();
        place.x = HOME.getX();
        place.y = HOME.getY();
        place.z = HOME.getZ() + 12;
        place.count = 50.0F;
        place.snapshot = Snapshot.capture(over, HOME.south(12), Visits.RADIUS, 4, 8);
        d.places.put(place.key(), place);
    }

    private static void set(ServerWorld w, BlockPos o, int x, int y, int z, net.minecraft.block.BlockState s) {
        w.setBlockState(o.add(x, y, z), s, net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
    }

    /** A bedroom one would like to fall asleep in, with a garden behind its window. */
    private static void furnish(ServerWorld w, BlockPos o) {
        net.minecraft.block.BlockState plank = Blocks.SPRUCE_PLANKS.getDefaultState(), wall = Blocks.STRIPPED_OAK_LOG.getDefaultState().with(net.minecraft.state.property.Properties.AXIS, Direction.Axis.X), post = Blocks.OAK_LOG.getDefaultState();
        for (int x = -4; x <= 4; x++) {
            for (int z = -3; z <= 4; z++) {
                boolean side = Math.abs(x) == 4 || z == -3 || z == 4, corner = Math.abs(x) == 4 && (z == -3 || z == 4);
                set(w, o, x, -1, z, plank);
                for (int y = 0; y < 4; y++) {
                    set(w, o, x, y, z, corner ? post : side ? (y == 0 || y == 3 ? plank : wall) : Blocks.AIR.getDefaultState());
                }
                set(w, o, x, 4, z, side ? Blocks.DARK_OAK_PLANKS.getDefaultState() : Blocks.SPRUCE_SLAB.getDefaultState().with(net.minecraft.state.property.Properties.SLAB_TYPE, net.minecraft.block.enums.SlabType.BOTTOM));
            }
        }
        // the window the bed looks at, with a sill, and one on each side
        for (int x = -2; x <= 2; x++) {
            for (int y = 1; y <= 2; y++) {
                set(w, o, x, y, 4, Blocks.GLASS_PANE.getDefaultState().with(net.minecraft.state.property.Properties.EAST, true).with(net.minecraft.state.property.Properties.WEST, true));
            }
            set(w, o, x, 0, 3, Blocks.SPRUCE_TRAPDOOR.getDefaultState().with(net.minecraft.state.property.Properties.BLOCK_HALF, net.minecraft.block.enums.BlockHalf.TOP));
        }
        set(w, o, -2, 1, 3, Blocks.POTTED_ALLIUM.getDefaultState());
        set(w, o, 2, 1, 3, Blocks.POTTED_AZURE_BLUET.getDefaultState());
        set(w, o, 1, 1, 3, Blocks.CANDLE.getDefaultState().with(net.minecraft.state.property.Properties.CANDLES, 2).with(net.minecraft.state.property.Properties.LIT, true));
        for (int y = 1; y <= 2; y++) {
            for (int z = 0; z <= 1; z++) {
                set(w, o, 4, y, z, Blocks.GLASS_PANE.getDefaultState().with(net.minecraft.state.property.Properties.NORTH, true).with(net.minecraft.state.property.Properties.SOUTH, true));
            }
        }
        set(w, o, -4, 0, 2, Blocks.SPRUCE_DOOR.getDefaultState().with(net.minecraft.block.DoorBlock.FACING, Direction.EAST));
        set(w, o, -4, 1, 2, Blocks.SPRUCE_DOOR.getDefaultState().with(net.minecraft.block.DoorBlock.FACING, Direction.EAST).with(net.minecraft.block.DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));
        // the bed, the headboard, and what stands about them
        set(w, o, 0, 0, 0, Blocks.LIGHT_BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, Direction.NORTH).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD));
        set(w, o, 0, 0, 1, Blocks.LIGHT_BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, Direction.NORTH).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT));
        set(w, o, 0, 0, -1, ModBlocks.DREAMER_HEADBOARD.getDefaultState().with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, Direction.SOUTH));
        set(w, o, 2, 0, -1, Blocks.BARREL.getDefaultState().with(net.minecraft.state.property.Properties.FACING, Direction.UP));
        set(w, o, 2, 1, -1, Blocks.LANTERN.getDefaultState());
        for (int y = 0; y <= 2; y++) {
            set(w, o, 3, y, 2, Blocks.BOOKSHELF.getDefaultState());
            set(w, o, 3, y, 3, Blocks.BOOKSHELF.getDefaultState());
        }
        set(w, o, -3, 0, 3, Blocks.CHEST.getDefaultState().with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, Direction.EAST));
        set(w, o, -3, 0, -2, Blocks.CRAFTING_TABLE.getDefaultState());
        set(w, o, -1, 3, 2, Blocks.LANTERN.getDefaultState().with(net.minecraft.state.property.Properties.HANGING, true));
        for (int x = -2; x <= 1; x++) {
            for (int z = 1; z <= 2; z++) {
                if (x != 0 || z != 1) {
                    set(w, o, x, 0, z, (x + z & 1) == 0 ? Blocks.WHITE_CARPET.getDefaultState() : Blocks.LIGHT_BLUE_CARPET.getDefaultState());
                }
            }
        }
        // the garden: a tree with a lantern in it, a path, flowers, a fence at the end
        BlockPos t = o.add(-2, 0, 12);
        for (int y = 0; y < 5; y++) {
            set(w, t, 0, y, 0, Blocks.OAK_LOG.getDefaultState());
        }
        for (BlockPos q : BlockPos.iterate(-3, 3, -3, 3, 7, 3)) {
            double far = Math.hypot(Math.hypot(q.getX(), q.getZ()), (q.getY() - 4.6) * 1.35);
            if (far < 3.3 && w.getBlockState(t.add(q)).isAir()) {
                set(w, t, q.getX(), q.getY(), q.getZ(), Blocks.OAK_LEAVES.getDefaultState().with(net.minecraft.state.property.Properties.PERSISTENT, true));
            }
        }
        set(w, t, 1, 2, -2, Blocks.LANTERN.getDefaultState().with(net.minecraft.state.property.Properties.HANGING, true));
        set(w, t, 1, 3, -2, Blocks.CHAIN.getDefaultState());
        for (int z = 5; z < 18; z++) {
            set(w, o, 1 + (z > 10 ? 1 : 0), -1, z, Blocks.DIRT_PATH.getDefaultState());
        }
        java.util.Random r = new java.util.Random(4L);
        for (int k = 0; k < 46; k++) {
            int x = r.nextInt(17) - 8, z = 6 + r.nextInt(11);
            if (w.getBlockState(o.add(x, 0, z)).isAir() && w.getBlockState(o.add(x, -1, z)).isOf(Blocks.GRASS_BLOCK)) {
                set(w, o, x, 0, z, (k % 5 == 0 ? Blocks.POPPY : k % 5 == 1 ? Blocks.OXEYE_DAISY : k % 5 == 2 ? Blocks.CORNFLOWER : Blocks.GRASS).getDefaultState());
            }
        }
        for (int x = -9; x <= 9; x++) {
            if (x != 2) {
                set(w, o, x, 0, 18, Blocks.OAK_FENCE.getDefaultState().with(net.minecraft.state.property.Properties.EAST, x != 1 && x != 9).with(net.minecraft.state.property.Properties.WEST, x != 3 && x != -9));
            }
        }
        set(w, o, 3, 1, 18, Blocks.LANTERN.getDefaultState());
    }

    static void sleep(ServerPlayerEntity v) {
        v.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        v.setHealth(20.0F);
        v.trySleep(HOME).ifLeft(why -> Dreamrift.LOG.info("SEAM does not lie down: " + why));
    }

    private static void tick(MinecraftClient client) {
        if (over) {
            return;
        }
        if (client.world == null || client.player == null) {
            if (client.currentScreen instanceof net.minecraft.client.gui.screen.BackupPromptScreen ask) {
                for (net.minecraft.client.gui.Element e : ask.children()) {
                    if (e instanceof net.minecraft.client.gui.widget.ButtonWidget button && button.getMessage().getContent() instanceof net.minecraft.text.TranslatableTextContent words && words.getKey().equals("selectWorld.backupJoinSkipButton")) {
                        button.onPress();
                        break;
                    }
                }
            }
            return;
        }
        if (at < 0 && ++inWorld < 40) {
            return;
        }
        if (at < 0 || ticks >= SCENES.get(at).lasts) {
            at++;
            ticks = 0;
            late = 0;
            shotAt = -1;
            if (at >= SCENES.size()) {
                over = true;
                Dreamrift.LOG.info("SEAM GALLERY DONE, " + number + " pictures");
                client.scheduleStop();
                return;
            }
            Scene s = SCENES.get(at);
            Dreamrift.LOG.info("SEAM GALLERY view " + s.name);
            MinecraftServer server = client.getServer();
            done = false;
            server.execute(() -> {
                try {
                    s.act.accept(server.getPlayerManager().getPlayerList().get(0));
                } catch (RuntimeException e) {
                    Dreamrift.LOG.error("SEAM " + s.name + " threw", e);
                }
                done = true;
            });
            return;
        }
        Scene s = SCENES.get(at);
        if (!done || ticks == 0 && ++late < 1200 && !s.when.test(client.getServer().getPlayerManager().getPlayerList().get(0))) {
            return;
        }
        ticks++;
        if (s.shot) {
            Vec3d eye = client.gameRenderer.getCamera().getPos();
            String name = String.format(java.util.Locale.ROOT, "s_%s_%03d", s.name, ticks);
            Dreamrift.LOG.info(String.format(java.util.Locale.ROOT, "SEAM %s: %s screen %s eye %.2f %.2f %.2f frame %d %s", name, Seam.state() + (com.windykindy49.dreamrift.bed.client.Crawl.hides() ? " under the edge" : "") + " in " + client.world.getRegistryKey().getValue().getPath(),
                client.currentScreen == null ? "-" : client.currentScreen.getClass().getSimpleName(), eye.x, eye.y, eye.z, frames, client.getSoundManager().getDebugString()));
            if (!Boolean.getBoolean("dreamrift.seam.frames") && ticks - shotAt >= Integer.getInteger("dreamrift.seam.each", 4)) {
                shotAt = ticks;
                number++;
                ScreenshotRecorder.saveScreenshot(client.runDirectory, name + ".png", client.getFramebuffer(), text -> { });
            }
        }
    }
}
