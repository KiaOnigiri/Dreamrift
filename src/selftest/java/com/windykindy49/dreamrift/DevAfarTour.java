package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepCommands;
import com.windykindy49.dreamrift.deep.DevDeepAfar;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import com.windykindy49.dreamrift.deep.vigil.Rig;
import com.windykindy49.dreamrift.deep.vigil.Vigil;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.hotel.DevHotelTour;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.NestRun;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.waking.DevCoinDoor;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/**
 * All the chapters, one after another, on a server of its own with two real games joined to it (-Ddreamrift.afar.tour=hotel,bed,waking,deep,nest or all): what goes over the wire here is
 * written out and read in again, and whoever the server thinks to be flying is put out, neither of which happens to the players of a sitting. The two games walk about, turn, jump and
 * click ({@link DevAfarClient}). What matters is in the logs afterwards: nobody has left, nothing threw. With -Ddreamrift.afar.solo=1 there is only One, and with
 * -Ddreamrift.afar.part=2/4 only the second quarter of the rooms, nights and mornings, for machines on which a run may not be long. Never shipped.
 */
final class DevAfarTour {
    /** What is done, how long it may take, and when it is through before that (null: when the time is up). */
    private record Step(String name, int most, BiConsumer<ServerPlayerEntity, ServerPlayerEntity> act, BiPredicate<ServerPlayerEntity, ServerPlayerEntity> till) {
    }

    private static final boolean SOLO = Boolean.getBoolean("dreamrift.afar.solo") || "1".equals(System.getProperty("dreamrift.afar.solo"));
    private static final BlockPos SECOND = DevHome.HOME.add(-2, 0, 0);
    private static final List<Step> STEPS = new ArrayList<>();
    private static int at = -1, ticks, waited, late;

    private DevAfarTour() {
    }

    private static void add(String name, int most, BiConsumer<ServerPlayerEntity, ServerPlayerEntity> act, BiPredicate<ServerPlayerEntity, ServerPlayerEntity> till) {
        STEPS.add(new Step("t_" + name, most, act, till));
    }

    private static void each(String name, int most, Consumer<ServerPlayerEntity> act, Predicate<ServerPlayerEntity> till) {
        add(name, most, (one, two) -> {
            act.accept(one);
            if (two != one) {
                act.accept(two);
            }
        }, till == null ? null : (one, two) -> till.test(one) && till.test(two));
    }

    private static BlockPos bed(ServerPlayerEntity p) {
        return p.getEntityName().equals("One") ? DevHome.HOME : SECOND;
    }

    private static void sleep(ServerPlayerEntity p) {
        p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        p.setHealth(p.getMaxHealth());
        p.setInvulnerable(true);
        ServerWorld over = p.getServer().getOverworld();
        over.setTimeOfDay(over.getTimeOfDay() / 24000L * 24000L + 14500L);
        BlockPos b = bed(p);
        p.teleport(over, b.getX() + (b.equals(SECOND) ? -0.6 : 1.5), b.getY(), b.getZ() + 0.5, 0.0F, 0.0F);
        p.trySleep(b).ifLeft(why -> Dreamrift.LOG.info("AFAR TOUR " + p.getEntityName() + " does not lie down: " + why));
    }

    private static void wake(ServerPlayerEntity p) {
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
    }

    private static void lay(MinecraftServer server) {
        String what = System.getProperty("dreamrift.afar.tour");
        boolean all = what.equals("all");
        each("home", 300, p -> {
            if (p.getEntityName().equals("One")) {
                DevHome.home(p);
                ServerWorld w = server.getOverworld();
                w.setBlockState(SECOND, Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH).with(BedBlock.PART, BedPart.HEAD), 18);
                w.setBlockState(SECOND.south(), Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH).with(BedBlock.PART, BedPart.FOOT), 18);
                w.setBlockState(SECOND.north(), ModBlocks.DREAMER_HEADBOARD.getDefaultState().with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, Direction.SOUTH), 18);
            } else {
                p.changeGameMode(GameMode.SURVIVAL);
                p.teleport(server.getOverworld(), DevHome.HOME.getX() + 1.5, DevHome.HOME.getY(), DevHome.HOME.getZ() + 1.5, 0.0F, 0.0F);
            }
            Dreamer d = DreamerState.of(p);
            d.awakened = true;
            d.rank = Dreamer.RANK_WALKER;
        }, null);
        if (all || what.contains("hotel")) {
            hotel();
        }
        if (all || what.contains("bed")) {
            bed();
        }
        if (all || what.contains("waking")) {
            waking();
        }
        if (all || what.contains("deep")) {
            deep();
        }
        if (all || what.contains("nest")) {
            nest();
        }
        Dreamrift.LOG.info("AFAR TOUR " + STEPS.size() + " steps");
    }

    /** Whether the k-th of n things belongs to the part that is asked for. */
    private static boolean mine(int k, int n) {
        String[] part = System.getProperty("dreamrift.afar.part", "1/1").split("/");
        int i = Integer.parseInt(part[0]) - 1, of = Integer.parseInt(part[1]);
        return k * of / n == i;
    }

    /** An operator says /reload while somebody is there (-Ddreamrift.afar.reload=1): all that the mod reads from data is read anew under their feet. */
    private static void reload(String where) {
        if (System.getProperty("dreamrift.afar.reload") != null) {
            add(where + "_reload", 160, (one, two) -> one.getServer().getCommandManager().executeWithPrefix(one.getServer().getCommandSource(), "reload"), null);
        }
    }

    private static void hotel() {
        add("hotel_card", 700, (one, two) -> {
            Dreamrift.LOG.info("AFAR TOUR cards under the pillows: " + DevHotelTour.card(one, bed(one)) + " " + (SOLO || DevHotelTour.card(two, bed(two))));
            sleep(one);
        }, (one, two) -> DevHotelTour.in(one));
        if (!SOLO) {
            add("hotel_second", 700, (one, two) -> sleep(two), (one, two) -> DevHotelTour.in(two));
        }
        add("hotel_lobby", 100, (one, two) -> Dreamrift.LOG.info("AFAR TOUR they are guests of one house: " + DevHotelTour.together(one, two)), null);
        String only = System.getProperty("dreamrift.afar.rooms", "");
        List<String> rooms = DevHotelTour.rooms();
        for (String room : rooms) {
            if (only.isEmpty() ? mine(rooms.indexOf(room), rooms.size()) : List.of(only.split(",")).contains(room)) {
                add("hotel_" + room, Integer.getInteger("dreamrift.afar.each", 60), (one, two) -> DevHotelTour.room(one, two, room), null);
            }
        }
        reload("hotel");
        each("hotel_out", 200, DevAfarTour::wake, p -> !SleepManager.isAsleep(p));
    }

    private static void bed() {
        for (int n = 0; n < 7; n++) {
            int night = n;
            if (!mine(n, 7)) {
                continue;
            }
            each("bed" + (n + 1) + "_sleep", 400, p -> {
                DreamerState.of(p).counters.put("bed_nights", night);
                sleep(p);
            }, SleepManager::isDreaming);
            each("bed" + (n + 1) + "_before", 300, DevBedSeam::before, null);
            each("bed" + (n + 1) + "_in", 300, DevBedSeam::crawl, p -> Rooms.run(p) != null);
            each("bed" + (n + 1) + "_evening", 160, p -> { }, null);
            reload("bed" + (n + 1));
            each("bed" + (n + 1) + "_dark", 300, p -> phase(p, NightRun.Phase.DARK, 0, 50.0F), null);
            each("bed" + (n + 1) + "_dawn", 300, p -> phase(p, NightRun.Phase.DAWN, NightRun.DAWN - 8, 0.0F), p -> !SleepManager.isAsleep(p));
            each("bed" + (n + 1) + "_out", 100, DevAfarTour::wake, p -> !SleepManager.isAsleep(p));
        }
    }

    private static void phase(ServerPlayerEntity p, NightRun.Phase phase, int ticks, float fear) {
        NightRun run = Rooms.run(p);
        if (run == null) {
            Dreamrift.LOG.info("AFAR TOUR " + p.getEntityName() + " is not in the room");
            return;
        }
        run.set(phase, ticks, fear);
    }

    private static void waking() {
        for (int n = 0; n < 7; n++) {
            int stage = n;
            if (!mine(n, 7)) {
                continue;
            }
            each("waking" + (n + 1) + "_sleep", 400, p -> {
                p.setInvulnerable(true);
                DevCoinDoor.lay(p, bed(p));
                DevCoinDoor.stage(p, stage);
                sleep(p);
            }, SleepManager::isDreaming);
            each("waking" + (n + 1) + "_ready", 900, p -> { }, DevCoinDoor::ready);
            each("waking" + (n + 1) + "_wakes", 400, p -> {
                // (the first half minute of a sleep is too deep to wake from)
                DreamerState.of(p).sleepStart = 0L;
                SleepManager.tryWake(p);
            }, DevCoinDoor::in);
            each("waking" + (n + 1) + "_there", 300, p -> { }, null);
            reload("waking" + (n + 1));
            each("waking" + (n + 1) + "_out", 300, p -> {
                if (DevCoinDoor.in(p)) {
                    DevCoinDoor.leave(p);
                }
            }, p -> !DevCoinDoor.in(p));
            each("waking" + (n + 1) + "_awake", 100, DevAfarTour::wake, p -> !SleepManager.isAsleep(p));
        }
    }

    /** In four parts, each as long as a game may run where time is short: down to the Forest; the rest of the way, and the plain; she on his lid; and she wherever she goes after that. */
    private static void deep() {
        for (int part = 0; part < 4; part++) {
            if (!mine(part, 4)) {
                continue;
            }
            String k = "deep" + (part + 1) + "_";
            each(k + "sleep", 400, DevAfarTour::sleep, SleepManager::isDreaming);
            if (part == 0) {
                each(k + "pier", 200, p -> DeepCommands.set(p, -1), null);
            }
            for (int n = part == 0 ? 0 : 4; part < 2 && n < (part == 0 ? 4 : Deep.LAYERS); n++) {
                int layer = n;
                each(k + "layer" + (n + 1), 250, p -> DeepCommands.set(p, layer), null);
            }
            if (part == 1) {
                each(k + "halt", 300, DevDeepAfar::halt, DevDeepAfar::wait);
                each(k + "halt_there", 160, p -> { }, null);
                each(k + "letters", 700, DevDeepAfar::letters, DevDeepAfar::gone);
            }
            if (part >= 2) {
                each(k + "face", 300, DevDeepAfar::face, DevDeepAfar::there);
                each(k + "she_begins", part == 2 ? 100 : 40, DevDeepAfar::begins, null);
            }
            // (all that is read from data may be read anew here too: among the animals, by the letters, and in the middle of her)
            reload("deep" + (part + 1));
            if (part == 2) {
                for (int state : new int[]{Rig.GUST, Rig.DUST, Rig.GAZE, Rig.THINKS}) {
                    each(k + "she_" + state, 120, p -> DevDeepAfar.attack(p, state), null);
                }
            }
            if (part >= 2) {
                each(k + "wall", 700, p -> { }, p -> DevDeepAfar.goes(p, Vigil.TURNS_AT, Frame.WALL));
            }
            if (part == 2) {
                each(k + "wall_dust", 160, p -> DevDeepAfar.attack(p, Rig.DUST), null);
            }
            if (part == 3) {
                each(k + "within", 700, p -> { }, p -> DevDeepAfar.goes(p, Vigil.ENTERS_AT, Frame.WITHIN));
                each(k + "within_gaze", 160, p -> DevDeepAfar.attack(p, Rig.GAZE), null);
                each(k + "she_folds", 700, p -> DevDeepAfar.does(p, Rig.FOLDS), DevDeepAfar::calm);
                each(k + "words", 160, DevDeepAfar::words, null);
            }
            each(k + "out", 200, DevAfarTour::wake, p -> !SleepManager.isAsleep(p));
        }
    }

    private static void nest() {
        each("plane_sleep", 400, DevAfarTour::sleep, SleepManager::isDreaming);
        each("plane", 300, p -> Plane.enter(p, DreamerState.of(p)), null);
        reload("plane");
        each("nest_gate", 400, p -> {
            Dreamer d = DreamerState.of(p);
            NbtCompound n = d.memory.getCompound(Nest.KEY);
            n.putBoolean("open", true);
            d.memory.put(Nest.KEY, n);
            Vec3d back = Nest.spot(0).back();
            p.teleport(Plane.world(p.getServer()), back.x, back.y, back.z, 0.0F, 0.0F);
        }, null);
        add("nest_in", 200, (one, two) -> {
            RiftEntity maw = one.getServerWorld().getEntitiesByClass(RiftEntity.class, one.getBoundingBox().expand(30.0), r -> r.getKind() == RiftEntity.MAW).stream().findFirst().orElse(null);
            Dreamrift.LOG.info("AFAR TOUR the maw: " + maw);
            if (maw != null) {
                Nest.step(one, maw);
                if (!SOLO) {
                    Nest.step(two, maw);
                }
            }
        }, null);
        for (int k = 0; k < 4; k++) {
            int mid = NestRun.FIRST_ROOM + k * NestRun.ROOM_STEP;
            each("nest_room" + (k + 1), 120, p -> to(p, mid), null);
        }
        each("nest_hall", 120, p -> to(p, NestRun.HALL), null);
        each("nest_floor", 900, p -> to(p, NestRun.FLOOR - 6), null);
        each("nest_out", 200, DevAfarTour::wake, p -> !SleepManager.isAsleep(p));
    }

    private static void to(ServerPlayerEntity p, int along) {
        NestRun run = NestRun.of(p.getUuid());
        if (run == null) {
            Dreamrift.LOG.info("AFAR TOUR " + p.getEntityName() + " is not in the nest");
            return;
        }
        Vec3d v = run.spotAt(along, 0, 1);
        p.networkHandler.requestTeleport(v.x, v.y, v.z, p.getYaw(), 0.0F);
    }

    static void tick(MinecraftServer server) {
        ServerPlayerEntity one = server.getPlayerManager().getPlayer("One"), two = SOLO ? one : server.getPlayerManager().getPlayer("Two");
        if (at < 0 && (one == null || two == null || ++waited < 60) || at == Integer.MAX_VALUE) {
            return;
        }
        if (STEPS.isEmpty()) {
            lay(server);
        }
        if (one == null || two == null) {
            Dreamrift.LOG.info("AFAR somebody has left: " + (one == null ? "One" : "Two") + " in " + STEPS.get(at).name + " after " + ticks + " ticks");
            at = Integer.MAX_VALUE;
            server.stop(false);
            return;
        }
        boolean through = false;
        if (at >= 0) {
            Step s = STEPS.get(at);
            ticks++;
            through = s.till != null && ticks > 5 && s.till.test(one, two);
            if (!through && ticks >= s.most && s.till != null) {
                late++;
                Dreamrift.LOG.info("AFAR TOUR " + s.name + " LATE: " + where(one) + "; " + where(two));
            }
            through |= ticks >= s.most;
            if (ticks % 100 == 0) {
                Dreamrift.LOG.info("AFAR TOUR " + s.name + " " + ticks + ": " + where(one) + "; " + where(two));
            }
        }
        if (at < 0 || through) {
            at++;
            ticks = 0;
            boolean end = at >= STEPS.size();
            Dreamrift.LOG.info("AFAR " + (end ? "DONE, " + STEPS.size() + " steps, late " + late : "view " + STEPS.get(at).name));
            for (ServerPlayerEntity p : SOLO ? List.of(one) : List.of(one, two)) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeString(end ? "" : STEPS.get(at).name);
                ServerPlayNetworking.send(p, DevAfar.SCENE, buf);
            }
            if (end) {
                at = Integer.MAX_VALUE;
                return;
            }
            try {
                STEPS.get(at).act.accept(one, two);
            } catch (RuntimeException e) {
                Dreamrift.LOG.error("AFAR TOUR " + STEPS.get(at).name + " threw", e);
            }
        }
    }

    private static String where(ServerPlayerEntity p) {
        return String.format(Locale.ROOT, "%s %s in %s at %.1f %.1f %.1f", p.getEntityName(), SleepManager.isAsleep(p) ? SleepManager.isDreaming(p) ? "dreams" : "asleep" : "awake",
            p.getWorld().getRegistryKey().getValue().getPath(), p.getX(), p.getY(), p.getZ());
    }
}
