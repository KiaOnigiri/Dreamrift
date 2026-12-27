package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** The sittings of the hotel, and what they have in common. */
public final class HotelTests {
    static MinecraftServer server;
    private static final Map<HotelBot, BlockPos> BEDS = new HashMap<>();
    private static int beds;
    /** The dearest tick of the hotel since it was asked last, and all of them together, in milliseconds. */
    static double dearest, all;
    static int ticks;
    private static boolean ears;

    private HotelTests() {
    }

    public static void script(MinecraftServer server) {
        HotelTests.server = server;
        Set<String> skip = Set.of(System.getProperty("dreamrift.selftest.skip", "").split(","));
        if (!ears) {
            ears = true;
            ServerTickEvents.END_SERVER_TICK.register(s -> {
                double c = Hotel.cost(s);
                if (Boolean.getBoolean("dreamrift.hotel.profile")) {
                    profile(s, c);
                    for (Stay stay : Stay.all()) {
                        for (Room r : stay.standing()) {
                            int since = AWAITED.computeIfAbsent(r, k -> s.getTicks());
                            if (r.ready() && since >= 0) {
                                AWAITED.put(r, -1);
                                Dreamrift.LOG.info("SELFTEST note: put up in " + (s.getTicks() - since) + " ticks: " + r.plan.id.getPath());
                            }
                        }
                    }
                }
                if (!Stay.all().isEmpty()) {
                    all += c;
                    ticks++;
                    dearest = Math.max(dearest, c);
                }
                HotelBot.tickAll();
            });
        }
        run(skip, "h1", HotelTest1::script);
        run(skip, "h2", HotelTest2::script);
        run(skip, "h3", HotelTest3::script);
        run(skip, "h4", HotelTest4::script);
        run(skip, "h5", HotelTest5::script);
        run(skip, "h6", HotelTest6::script);
        run(skip, "h7", HotelTest7::script);
        run(skip, "h8", HotelTest8::script);
        run(skip, "h9", HotelTest9::script);
        run(skip, "h10", HotelTest10::script);
        run(skip, "h11", HotelTest11::script);
        run(skip, "h12", HotelTest12::script);
        run(skip, "h13", HotelTest13::script);
        run(skip, "h14", HotelTest14::script);
        run(skip, "h15", HotelTest15::script);
        run(skip, "h16", HotelTest16::script);
        String walk = System.getProperty("dreamrift.hotel.walk", "");
        if (!walk.isEmpty()) {
            run(skip, "hx", () -> HotelTest15.walk(walk));
        }
        run(skip, "h17", com.windykindy49.dreamrift.hotel.own.OwnTest1::script);
        run(skip, "h18", com.windykindy49.dreamrift.hotel.own.OwnTest2::script);
        run(skip, "h19", com.windykindy49.dreamrift.hotel.wing.WingTest1::script);
        run(skip, "h20", com.windykindy49.dreamrift.hotel.wing.WingTest2::script);
        run(skip, "h21", HotelTest21::script);
    }

    private static final java.util.concurrent.ConcurrentLinkedQueue<String> SEEN = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static Thread looker;
    private static final Map<Room, Integer> AWAITED = new java.util.WeakHashMap<>();

    /** With -Ddreamrift.hotel.profile=true: what a dear tick of the hotel was spent on, by looking at the server every few milliseconds. */
    private static void profile(MinecraftServer server, double c) {
        if (looker == null) {
            looker = new Thread(() -> {
                while (true) {
                    StackTraceElement[] at = server.getThread().getStackTrace();
                    StringBuilder b = new StringBuilder();
                    boolean in = false;
                    int own = 0;
                    for (int i = 0; i < at.length && !in; i++) {
                        in = at[i].getClassName().endsWith(".hotel.Hotel") && at[i].getMethodName().equals("tick");
                        boolean ours = at[i].getClassName().contains("windykindy49");
                        if (i < 3 || ours && own++ < 7) {
                            b.append(at[i].getClassName().substring(at[i].getClassName().lastIndexOf('.') + 1)).append('.').append(at[i].getMethodName()).append(':').append(at[i].getLineNumber()).append(" < ");
                        }
                    }
                    if (in) {
                        SEEN.add(b.toString());
                    }
                    try {
                        Thread.sleep(3L);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }, "hotel profile");
            looker.setDaemon(true);
            looker.start();
        }
        if (c > 25.0) {
            Map<String, Integer> n = new HashMap<>();
            for (String at : SEEN) {
                n.merge(at, 1, Integer::sum);
            }
            Dreamrift.LOG.info("SELFTEST note: a dear tick of the hotel: " + Math.round(c) + " ms");
            n.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(6).forEach(e -> Dreamrift.LOG.info("SELFTEST note:    " + e.getValue() + " x " + e.getKey()));
        }
        SEEN.clear();
    }

    private static void run(Set<String> skip, String name, Runnable script) {
        if (!skip.contains(name)) {
            after(1, () -> {
                Dreamrift.LOG.info("SELFTEST note: ---- the hotel, sitting " + name);
                all = dearest = 0.0;
                ticks = 0;
            });
            script.run();
            after(1, () -> {
                cost("sitting " + name);
                plain(name);
            });
        }
    }

    /** What the game says itself it says over the hotbar, white and upright. In the chat stands what somebody has said, and nothing else. */
    private static void plain(String name) {
        java.util.TreeMap<String, Integer> said = new java.util.TreeMap<>(), written = new java.util.TreeMap<>();
        java.util.Set<String> loud = new java.util.TreeSet<>();
        for (net.minecraft.network.packet.s2c.play.GameMessageS2CPacket m : HotelBot.TOLD) {
            String key = HotelBot.key(m.content());
            boolean voice = key.equals("chat.type.text") || key.equals("message.dreamrift.hotel.phone_line");
            if (!m.overlay()) {
                written.merge(key, 1, Integer::sum);
            }
            if (!key.startsWith("message.dreamrift.hotel.") && !voice) {
                continue;
            }
            said.merge(key.replace("message.dreamrift.hotel.", ""), 1, Integer::sum);
            if (m.content().getStyle().isItalic() || m.content().getStyle().getColor() != null || voice == m.overlay()) {
                loud.add(key);
            }
        }
        HotelBot.TOLD.clear();
        Dreamrift.LOG.info("SELFTEST note: said in the sitting " + name + ": " + said + "; in the chat: " + written);
        check("the hotel says little, plainly, and in the chat nothing but what somebody says (" + name + ")" + (loud.isEmpty() ? "" : ", but for " + loud), loud.isEmpty());
    }

    /** Says what the hotel has cost since it was asked last, and that it is little. The dearest tick is left out of the mean: a machine that hiccups once is no fault of the hotel's. */
    static void cost(String when) {
        double mean = (all - dearest) / Math.max(1, ticks - 1);
        Dreamrift.LOG.info("SELFTEST note: " + when + ": the hotel took " + String.format(java.util.Locale.ROOT, "%.3f ms a tick, %.1f in the dearest of %d", mean, dearest, ticks));
        if (ticks > 400) {
            check("a hotel with guests in it takes less than three milliseconds of a tick (" + when + ")", mean < 3.0);
        }
    }

    /** What stands in a room and does not join with its neighbours as it should: a fence without its rails, a stair without its corner. */
    static java.util.List<String> apart(Room r) {
        java.util.List<String> bad = new java.util.ArrayList<>();
        for (BlockPos p : BlockPos.iterate(r.at, r.at.add(r.plan.sx - 1, r.plan.sy - 1, r.plan.sz - 1))) {
            net.minecraft.block.BlockState st = r.world().getBlockState(p), to = Room.joined(r.world(), p);
            for (Direction d : Direction.Type.HORIZONTAL) {
                // (what is put up behind a window later is no business of its panes)
                net.minecraft.state.property.BooleanProperty side = net.minecraft.block.ConnectingBlock.FACING_PROPERTIES.get(d);
                if (st.contains(side) && !BlockBox.create(r.at, r.at.add(r.plan.sx - 1, r.plan.sy - 1, r.plan.sz - 1)).contains(p.offset(d))) {
                    to = to.with(side, st.get(side));
                }
            }
            if (st.getBlock() instanceof com.windykindy49.dreamrift.hotel.block.Fittings.Laid && r.world().isAir(p.up())) {
                bad.add("the floor that carries a carpet on under furniture has none on it at " + p.subtract(r.at).toShortString());
            }
            if (Room.joins(st) && to != st) {
                bad.add(st.getBlock().getTranslationKey() + " does not join with what stands beside it at " + p.subtract(r.at).toShortString());
            }
        }
        return bad;
    }

    // ------------------------------------------------------------------------------------------------ beds and pockets

    /** A guest with a bed of their own in the waking world, by a headboard if it is asked for. */
    static HotelBot guest(String name, boolean headboard) {
        HotelBot b = HotelBot.join(server, name);
        bed(b, headboard, new BlockPos(-30 + 7 * (beds % 11), Y, 30 + 7 * (beds / 11 % 2)));
        beds++;
        return b;
    }

    static void bed(HotelBot b, boolean headboard, BlockPos foot) {
        ow.setBlockState(foot.down(), Blocks.STONE.getDefaultState());
        ow.setBlockState(foot.north().down(), Blocks.STONE.getDefaultState());
        for (BlockPos q : BlockPos.iterate(foot.add(-2, 0, -3), foot.add(2, 2, 2))) {
            ow.setBlockState(q, Blocks.AIR.getDefaultState());
        }
        ow.setBlockState(foot, Blocks.RED_BED.getDefaultState().with(BedBlock.PART, BedPart.FOOT).with(BedBlock.FACING, Direction.NORTH), 2);
        ow.setBlockState(foot.north(), Blocks.RED_BED.getDefaultState().with(BedBlock.PART, BedPart.HEAD).with(BedBlock.FACING, Direction.NORTH), 2);
        if (headboard) {
            headboard(foot);
        }
        BEDS.put(b, foot.toImmutable());
        home(b);
    }

    static void headboard(BlockPos foot) {
        ow.setBlockState(foot.north(2), ModBlocks.DREAMER_HEADBOARD.getDefaultState());
    }

    static BlockPos foot(HotelBot b) {
        return BEDS.get(b);
    }

    static BlockPos head(HotelBot b) {
        return BEDS.get(b).north();
    }

    /** Stands by the bed. */
    static void home(HotelBot b) {
        BlockPos f = BEDS.get(b);
        b.p.teleport(ow, f.getX() + 0.5, f.getY(), f.getZ() + 1.5, 180.0F, 0.0F);
        b.p.setHealth(b.p.getMaxHealth());
        b.p.getHungerManager().setFoodLevel(20);
        b.p.clearStatusEffects();
    }

    static ItemStack vial(int dreams) {
        ItemStack v = new ItemStack(ModItems.DREAM_VIAL);
        DreamVialItem.setDreams(v, dreams);
        return v;
    }

    /** Puts a thing into the hand; what was there goes into another pocket. */
    static void hold(HotelBot b, ItemStack s) {
        ServerPlayerEntity p = b.p;
        ItemStack was = p.getInventory().getStack(8);
        p.getInventory().setStack(8, ItemStack.EMPTY);
        for (int i = 9; i < 36 && !was.isEmpty(); i++) {
            if (p.getInventory().getStack(i).isEmpty()) {
                p.getInventory().setStack(i, was);
                was = ItemStack.EMPTY;
            }
        }
        p.getInventory().selectedSlot = 8;
        p.getInventory().setStack(8, s);
    }

    /** Takes the first stack of a thing out of the pockets and into the hand. */
    static ItemStack take(HotelBot b, Item item) {
        for (int i = 0; i < b.p.getInventory().size(); i++) {
            ItemStack s = b.p.getInventory().getStack(i);
            if (s.isOf(item)) {
                b.p.getInventory().setStack(i, ItemStack.EMPTY);
                hold(b, s);
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    static HotelGuest record(HotelBot b) {
        return HotelGuest.of(d(b));
    }

    static Dreamer d(HotelBot b) {
        return DreamerState.of(b.p);
    }

    static ServerWorld hotel() {
        return Hotel.world(server);
    }

    // ------------------------------------------------------------------------------------------------ steps that come again and again

    /** Pays the deposit, puts the card under the pillow, lies down at night, and waits till the lobby is round them. */
    static void checkIn(Supplier<HotelBot> who, String name) {
        after(2, () -> {
            HotelBot b = who.get();
            DevSelfTest.night();
            home(b);
            if (take(b, HotelItems.CARD).isEmpty()) {
                hold(b, new ItemStack(HotelItems.CARD));
            }
            if (Hotel.inVials(b.p.getInventory()) < Hotel.DEPOSIT) {
                b.p.getInventory().insertStack(vial(20));
            }
            b.use(head(b));
        });
        after(2, () -> {
            HotelBot b = who.get();
            b.p.trySleep(head(b));
        });
        until(name + " falls asleep on the card", 200, () -> SleepManager.isDreaming(who.get().p) && Hotel.is(who.get().p.getWorld()));
        // (at the pace of the tests the people of a lobby that was only just put up are there some ticks after its walls)
        until(name + " is in the lobby", 200, () -> who.get().room() != null
            && !hotel().getEntitiesByClass(com.windykindy49.dreamrift.hotel.entity.PorterEntity.class, who.get().room().space(), e -> true).isEmpty());
    }

    static void checkOut(Supplier<HotelBot> who) {
        after(1, () -> {
            if (Stay.lodger(who.get().p) != null) {
                Hotel.checkOut(who.get().p);
            }
        });
        after(2, () -> {
            check(who.get().p.getGameProfile().getName() + " has woken", !SleepManager.isAsleep(who.get().p));
            who.get().p.removeStatusEffect(ModEffects.WEARINESS);
        });
    }

    /** Waits till the bot has done all it was told, and says what troubled it. */
    static void done(Supplier<HotelBot> who, String what, int most) {
        int[] left = {most};
        until(what, most, () -> {
            if (--left[0] == 2) {
                who.get().tell();
            }
            return who.get().idle();
        });
        after(1, () -> {
            HotelBot b = who.get();
            for (String t : b.trouble) {
                Dreamrift.LOG.error("SELFTEST note: trouble in '" + what + "': " + t);
            }
            check(what, b.trouble.isEmpty());
            b.trouble.clear();
            b.stop();
        });
    }

    /** Lets a stay begin in the lobby with a chain in which this plan stands behind the second number, and puts the guest before it. */
    static Room put(HotelBot b, String plan) {
        return put(b, plan, "");
    }

    static Room put(HotelBot b, String plan, String visitor) {
        return put(b, plan, 1, c -> c.visitor = visitor);
    }

    /** The number after which a plan is at home: a room of the upper floors is what it is only there. */
    static int floor(String plan) {
        RoomPlan p = RoomPlans.plan(plan);
        return p != null && p.from > 20 ? FloorPlan.first(p.from) : 1;
    }

    /** The same on another floor: the plan stands behind the number after this one. */
    static Room put(HotelBot b, String plan, int from, java.util.function.Consumer<FloorPlan.Choice> how) {
        Lodger l = b.lodger();
        Lane lane = l.stay.lane(from, true);
        int number = FloorPlan.after(from);
        FloorPlan.Choice c = new FloorPlan.Choice(number, RoomPlans.plan(plan));
        if (c.plan == null) {
            throw new IllegalStateException("no plan " + plan);
        }
        java.util.Random random = new java.util.Random(plan.hashCode());
        c.decor = c.plan.decor.isEmpty() ? RoomPlans.decorFor(number, random, null) : RoomPlans.decor(c.plan.decor);
        c.seed = random.nextLong();
        how.accept(c);
        lane.floor.choices.put(number, c);
        Room first = lane.room(1);
        first.build(true);
        Room r = lane.after(first);
        r.build(true);
        lane.next(r);
        l.room = null;
        l.crossing = null;
        l.number = from;
        l.tremble = 0.0F;
        b.stop();
        DevHotelShots.strangers(r);
        l.put = 0;
        Folds.to(b.p, net.minecraft.util.math.Vec3d.ofBottomCenter(r.entrance()), 0.0F);
        return r;
    }
}
