package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.other.DevOtherTour;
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
import com.windykindy49.dreamrift.guard.night.DevNightTour;
import com.windykindy49.dreamrift.guard.watch.DevWatchTour;
import com.windykindy49.dreamrift.hotel.DevHotelTour;
import com.windykindy49.dreamrift.hotel.own.OwnTour;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.NestRun;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.quiet.DevQuietTour;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.waking.DevCoinDoor;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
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
 * All the chapters, one after another, on a server of its own with two real games joined to it (-Ddreamrift.afar.tour=hotel,bed,other,waking,deep,nest,night,quiet or all): what goes over the wire here is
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
            // (something one knows and something one is under: whether the game still knows of them on the other side)
            p.setExperienceLevel(12);
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.LUCK, 200000, 0, true, false, true));
        }, null);
        if (all || what.contains("hotel")) {
            hotel();
        }
        if (all || what.contains("bed")) {
            bed();
        }
        if (all || what.contains("other")) {
            others();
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
        if (all || what.contains("night")) {
            night();
        }
        if (all || what.contains("quiet")) {
            quiet();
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

    /** What there is beside the rooms (own: a number of one's own; desk: how one comes by it; things: what comes home from the wing; odd: what is untrue in its rooms; river: the door on the plane): named among the rooms, or else with the first of them. */
    private static boolean asked(String what) {
        String only = System.getProperty("dreamrift.afar.rooms", "");
        return only.isEmpty() ? mine(0, 1) : List.of(only.split(",")).contains(what);
    }

    /** Through a door of the waking world into a number of one's own, and back: the game turns the key and walks, as a player would. */
    private static void own() {
        BiFunction<ServerPlayerEntity, ServerPlayerEntity, ServerPlayerEntity> first = (one, two) -> one, guest = (one, two) -> two;
        add("own_doors", 1200, (one, two) -> OwnTour.doors(one, DevHome.HOME), (one, two) -> OwnTour.fitted(false));
        // (own1, own2, own3: only that door, own4: only the visit, own5: only the ways of the staff; for machines on which a run may not be long)
        for (int k = 0; k < OwnTour.DOORS; k++) {
            if (asked("own") || asked("own" + (k + 1))) {
                inwards("one", k + 1, first, k);
                outwards("one", k + 1, first, k);
            }
        }
        if (asked("own") || asked("own5")) {
            // whoever may use the ways of the staff comes in by the first door and goes out by the second
            add("own_staff", 10, (one, two) -> OwnTour.staff(one), null);
            inwards("one", 6, first, 0);
            add("own_one_faces6", 40, (one, two) -> OwnTour.face(one, 0), null);
            add("own_one_ways6", 300, (one, two) -> { }, (one, two) -> !OwnTour.in(one));
            add("own_one_after6", 60, (one, two) -> OwnTour.told(one, 1), null);
        }
        if (!asked("own") && !asked("own4")) {
            return;
        }
        // Two comes to see One, who is at home; if there is no Two, One goes to see somebody else
        String who = SOLO ? "one" : "two";
        int door = SOLO ? OwnTour.DOORS : 0;
        add("own_host", 1200, (one, two) -> OwnTour.host(one, SOLO ? null : two), (one, two) -> OwnTour.fitted(SOLO));
        inwards(who, 4, guest, door);
        outwards(who, 4, guest, door);
        inwards(who, 5, guest, door);
        // (whoever has strolled out meanwhile is let in once more: the morning is to find them there)
        add("own_" + who + "_stays", 60, (one, two) -> OwnTour.face(guest.apply(one, two), door), null);
        reload("own");
        add("own_dawn", 200, (one, two) -> OwnTour.dawn(one), (one, two) -> !OwnTour.in(one) && !OwnTour.in(two));
        add("own_morning", 60, (one, two) -> { }, null);
        add("own_over", 20, (one, two) -> OwnTour.over(one), null);
    }

    private static void inwards(String who, int n, BiFunction<ServerPlayerEntity, ServerPlayerEntity, ServerPlayerEntity> p, int door) {
        add("own_" + who + "_stands" + n, 40, (one, two) -> OwnTour.before(p.apply(one, two), door), null);
        add("own_" + who + "_turns" + n, 260, (one, two) -> { }, (one, two) -> OwnTour.open(door));
        add("own_" + who + "_in" + n, 160, (one, two) -> { }, (one, two) -> OwnTour.in(p.apply(one, two)));
        add("own_" + who + "_there" + n, 160, (one, two) -> { }, null);
    }

    private static void outwards(String who, int n, BiFunction<ServerPlayerEntity, ServerPlayerEntity, ServerPlayerEntity> p, int door) {
        add("own_" + who + "_faces" + n, 40, (one, two) -> OwnTour.face(p.apply(one, two), door), null);
        add("own_" + who + "_out" + n, 260, (one, two) -> { }, (one, two) -> !OwnTour.in(p.apply(one, two)));
        add("own_" + who + "_after" + n, 60, (one, two) -> { }, null);
    }

    /** The door that turns on a river of the plane takes in whoever pushes it. */
    private static void river() {
        add("wing_sleep", 400, (one, two) -> sleep(one), (one, two) -> SleepManager.isDreaming(one));
        add("wing_plane", 400, (one, two) -> {
            DevHotelTour.known(one);
            Plane.enter(one, DreamerState.of(one));
        }, (one, two) -> Plane.is(one.getWorld()));
        add("wing_river", 200, (one, two) -> DevHotelTour.river(one), null);
        add("wing_rises", 900, (one, two) -> { }, (one, two) -> DevHotelTour.risen(one));
        add("wing_pushes", 300, (one, two) -> DevHotelTour.beside(one), (one, two) -> DevHotelTour.in(one));
        add("wing_lobby", 100, (one, two) -> one.changeGameMode(GameMode.SURVIVAL), null);
        each("wing_out", 200, DevAfarTour::wake, p -> !SleepManager.isAsleep(p));
    }

    private static void hotel() {
        if (asked("own") || asked("own1") || asked("own2") || asked("own3") || asked("own4") || asked("own5")) {
            own();
        }
        if (asked("things")) {
            add("wing_things", 260, (one, two) -> OwnTour.things(one, DevHome.HOME), null);
            add("wing_things_gone", 20, (one, two) -> OwnTour.cleared(), null);
        }
        if (asked("river")) {
            river();
        }
        add("hotel_card", 700, (one, two) -> {
            Dreamrift.LOG.info("AFAR TOUR cards under the pillows: " + DevHotelTour.card(one, bed(one)) + " " + (SOLO || DevHotelTour.card(two, bed(two))));
            sleep(one);
        }, (one, two) -> DevHotelTour.in(one));
        if (!SOLO) {
            add("hotel_second", 700, (one, two) -> sleep(two), (one, two) -> DevHotelTour.in(two));
        }
        add("hotel_lobby", 100, (one, two) -> Dreamrift.LOG.info("AFAR TOUR they are guests of one house: " + DevHotelTour.together(one, two)), null);
        if (asked("desk")) {
            // the Porter asks for a number, and the game types it in; then plate, second key and a larger room are ordered at the sheet
            add("hotel_ask", 600, (one, two) -> DevHotelTour.speak(one), (one, two) -> OwnTour.named(one));
            add("hotel_sheet", 160, (one, two) -> OwnTour.sheet(one), null);
            add("hotel_ordered", 20, (one, two) -> OwnTour.ordered(one), null);
            add("hotel_book", 80, (one, two) -> DevHotelTour.book(one), null);
        }
        if (asked("odd")) {
            for (String odd : DevHotelTour.oddities()) {
                add("hotel_odd_" + odd, 160, (one, two) -> DevHotelTour.odd(one, two, odd), null);
            }
        }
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

    /** Through the back of the wardrobe into the rooms of other children, one of each kind, through their dark and their morning; and into the three open books. */
    private static void others() {
        for (int n = 0; n < 5; n++) {
            int which = n;
            if (!mine(n, 5)) {
                continue;
            }
            String k = "other" + (n + 1) + "_";
            each(k + "sleep", 400, p -> {
                DevOtherTour.knows(p);
                sleep(p);
            }, SleepManager::isDreaming);
            each(k + "before", 300, DevBedSeam::before, null);
            each(k + "in", 300, DevBedSeam::crawl, p -> Rooms.run(p) != null);
            each(k + "goes", 900, p -> DevOtherTour.visits(p, which), DevOtherTour::there);
            each(k + "there", 200, p -> { }, null);
            each(k + "dark", 360, p -> DevOtherTour.stands(p, NightRun.Phase.DARK, 0, 40.0F), null);
            each(k + "dawn", 300, p -> DevOtherTour.stands(p, NightRun.Phase.DAWN, 200, 0.0F), p -> !DevOtherTour.there(p));
            if (n < 3) {
                each(k + "book", 900, p -> DevOtherTour.reads(p, which + 1), DevOtherTour::there);
                each(k + "page", 300, p -> { }, null);
            }
            reload("other" + (n + 1));
            each(k + "out", 100, DevAfarTour::wake, p -> !SleepManager.isAsleep(p));
        }
    }

    private static BlockPos yard = BlockPos.ORIGIN;

    /** A night awake on the bare ground, with one of each of the guards and a nail that holds the moon: One has set them out, and both see them at it. */
    private static void night() {
        add("night_ahead", 1200, (one, two) -> { }, (one, two) -> com.windykindy49.dreamrift.core.Ground.comes(one.getServer().getOverworld(), new BlockPos(296, 64, 200), 2));
        add("night_yard", 160, (one, two) -> {
            ServerWorld w = one.getServer().getOverworld();
            w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 15000L);
            w.getGameRules().get(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE).set(true, one.getServer());
            yard = w.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, new BlockPos(296, 0, 200));
            for (ServerPlayerEntity p : two == null || two == one ? List.of(one) : List.of(one, two)) {
                p.teleport(w, yard.getX() + (p == one ? 3.5 : -2.5), yard.getY(), yard.getZ() + 0.5, p == one ? 90.0F : -90.0F, 0.0F);
                p.setInvulnerable(true);
                DreamerState.of(p).bump("wins.deep_insomnia", 1);
            }
        }, null);
        add("night_guards", 200, (one, two) -> {
            DevWatchTour.owl(one, yard.add(0, 0, 4));
            DevNightTour.set(one, yard.add(5, 0, 5), yard.add(-5, 0, 5));
            DevWatchTour.hollow(one, yard.getX() + 0.5, yard.getY(), yard.getZ() - 2.5, net.minecraft.item.Items.IRON_SWORD);
            DevWatchTour.hollow(one, yard.getX() + 4.5, yard.getY(), yard.getZ() - 2.5, net.minecraft.item.Items.BOW);
        }, null);
        add("night_foes", 400, (one, two) -> {
            ServerWorld w = one.getServerWorld();
            for (int i = 0; i < 6; i++) {
                net.minecraft.entity.mob.MobEntity m = (i % 3 == 2 ? net.minecraft.entity.EntityType.SKELETON : net.minecraft.entity.EntityType.ZOMBIE).create(w);
                m.refreshPositionAndAngles(yard.getX() + 15.5 * Math.cos(i), yard.getY(), yard.getZ() + 15.5 * Math.sin(i), 0.0F, 0.0F);
                m.setPersistent();
                w.spawnEntity(m);
            }
        }, null);
        for (int i = 0; i < 3; i++) {
            int n = i;
            add("night_nail" + (i + 1), 30, (one, two) -> {
                ServerWorld w = one.getServerWorld();
                if (n == 0) {
                    w.setBlockState(yard, ModBlocks.EATER_NAIL.getDefaultState());
                }
                com.windykindy49.dreamrift.core.BorrowedNight.strike(w, yard, w.getBlockState(yard), one);
            }, null);
        }
        add("night_held", 1200, (one, two) -> Dreamrift.LOG.info("AFAR TOUR the moon is held: " + com.windykindy49.dreamrift.core.BorrowedNight.nailed(one.getServer())), null);
        reload("night");
        // (whoever has not set it may draw it as well)
        add("night_drawn", 60, (one, two) -> {
            BlockPos at = yard;
            (two == null ? one : two).interactionManager.tryBreakBlock(at);
            Dreamrift.LOG.info("AFAR TOUR and is let go: " + !com.windykindy49.dreamrift.core.BorrowedNight.nailed(one.getServer()));
        }, null);
        add("night_morning", 300, (one, two) -> { }, null);
    }

    /** The quiet hour, in twelve parts: a child, and a smith, the one through the first half of a night and the other through the second, and both wake; the First Cockerel, and the man with the cart in the morning; an egg; a bed of plants. And for old hands: somebody of iron, who has five minutes more twice; he who sleeps below, and wakes; a forge, a sack, a cocoon; oneself, and a friend; what all of it has brought. */
    private static void quiet() {
        for (int part = 0; part < 12; part++) {
            if (!mine(part, 12)) {
                continue;
            }
            int kind = part;
            String k = "quiet" + (part + 1) + "_";
            BlockPos at = new BlockPos(296 + part * 70, 150, 330);
            add(k + "ahead", 1200, (one, two) -> { }, (one, two) -> com.windykindy49.dreamrift.core.Ground.comes(one.getServer().getOverworld(), at, 3));
            add(k + "lays", 60, (one, two) -> DevQuietTour.lays(one, kind, at), null);
            each(k + "goes", 100, DevQuietTour::goes, null);
            if (kind == DevQuietTour.THINGS) {
                add(k + "stands", 160, (one, two) -> DevQuietTour.things(one), null);
                each(k + "carried", 200, DevQuietTour::carried, null);
                each(k + "reads", 120, DevQuietTour::reads, null);
                each(k + "flies", 260, DevQuietTour::flies, null);
                each(k + "lands", 60, DevQuietTour::lands, null);
                continue;
            }
            each(k + "sits", 700, DevQuietTour::sits, DevQuietTour::there);
            each(k + "there", 200, p -> { }, null);
            if (part < 2) {
                add(k + "guards", 100, (one, two) -> DevQuietTour.guards(one), null);
                for (int h = part * 4; h < part * 4 + 4; h++) {
                    int hour = h;
                    each(k + "hour" + (h + 1), 200, p -> DevQuietTour.late(p, hour * 60 + 6), null);
                }
            } else if (part > 2) {
                each(k + "late", 60, p -> DevQuietTour.late(p, 95), null);
                add(k + "comes", 400, (one, two) -> DevQuietTour.comes(one, kind == DevQuietTour.GARDEN), null);
            }
            reload("quiet" + (part + 1));
            if (kind == DevQuietTour.COCK) {
                each(k + "late", 40, p -> DevQuietTour.late(p, 470), null);
                add(k + "cock", 520, (one, two) -> DevQuietTour.cock(one), null);
                add(k + "beats", 700, (one, two) -> DevQuietTour.beats(one), (one, two) -> !DevQuietTour.there(one) && !DevQuietTour.there(two));
            } else {
                if (kind == DevQuietTour.BELOW) {
                    add(k + "roused", 500, (one, two) -> DevQuietTour.roused(one), null);
                } else if (kind == DevQuietTour.GOLEM || kind == DevQuietTour.SELF) {
                    add(k + "asks", 60, (one, two) -> DevQuietTour.asks(one), null);
                    if (kind == DevQuietTour.GOLEM) {
                        add(k + "yes", 300, (one, two) -> DevQuietTour.yes(one), null);
                    }
                    each(k + "more", 300, DevQuietTour::more, null);
                }
                add(k + "ends", 700, (one, two) -> {
                    if (kind < DevQuietTour.COCK) {
                        DevQuietTour.wakes(one);
                    } else {
                        DevQuietTour.ends(one);
                    }
                }, (one, two) -> !DevQuietTour.there(one) && !DevQuietTour.there(two));
            }
            each(k + "back", 200, p -> { }, null);
            if (kind == DevQuietTour.COCK) {
                add(k + "man", 200, (one, two) -> DevQuietTour.morning(one), null);
            }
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
                each(k + "halt_ahead", 1200, p -> { }, DevDeepAfar::haltLies);
                each(k + "halt", 300, DevDeepAfar::halt, DevDeepAfar::wait);
                each(k + "halt_there", 160, p -> { }, null);
                each(k + "letters", 700, DevDeepAfar::letters, DevDeepAfar::gone);
            }
            if (part >= 2) {
                each(k + "face_ahead", 1200, p -> { }, DevDeepAfar::faceLies);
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
        DevQuietTour.tick(one);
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
        return String.format(Locale.ROOT, "%s %s in %s at %.1f %.1f %.1f, level %d, under %s", p.getEntityName(), SleepManager.isAsleep(p) ? SleepManager.isDreaming(p) ? "dreams" : "asleep" : "awake",
            p.getWorld().getRegistryKey().getValue().getPath(), p.getX(), p.getY(), p.getZ(), p.experienceLevel, p.getStatusEffects().stream().map(e -> e.getEffectType().getTranslationKey().replaceAll(".*\\.", "")).toList());
    }
}
