package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/** What the sittings of the hotel have in common, for those of a number of one's own, which are of another package. */
public final class HotelOpen {
    /** What a game of a player listens to besides the hotel. */
    public static final List<Identifier> CHANNELS = java.util.stream.Stream.of("own_sight", "own_open", "own_shut", "own_cross", "own_sky", "own_doors", "own_ask", "own_answer", "own_sheet", "own_known", "wing_card", "wing_view").map(Dreamrift::id).toList();

    private HotelOpen() {
    }

    /** For pictures: there is no sitting that has told us of the server. */
    public static void serve(MinecraftServer server) {
        HotelTests.server = server;
        com.windykindy49.dreamrift.DevSelfTest.ow = server.getOverworld();
    }

    public static MinecraftServer server() {
        return HotelTests.server;
    }

    public static HotelBot guest(String name, boolean headboard) {
        return HotelTests.guest(name, headboard);
    }

    public static HotelBot of(net.minecraft.server.network.ServerPlayerEntity p) {
        return HotelBot.of(p);
    }

    public static void bed(HotelBot b, boolean headboard, BlockPos foot) {
        HotelTests.bed(b, headboard, foot);
    }

    public static BlockPos head(HotelBot b) {
        return HotelTests.head(b);
    }

    public static BlockPos foot(HotelBot b) {
        return HotelTests.foot(b);
    }

    public static void home(HotelBot b) {
        HotelTests.home(b);
    }

    public static ItemStack vial(int dreams) {
        return HotelTests.vial(dreams);
    }

    public static void hold(HotelBot b, ItemStack s) {
        HotelTests.hold(b, s);
    }

    public static ItemStack take(HotelBot b, Item item) {
        return HotelTests.take(b, item);
    }

    public static HotelGuest record(HotelBot b) {
        return HotelTests.record(b);
    }

    public static ServerWorld hotel() {
        return HotelTests.hotel();
    }

    public static void checkIn(Supplier<HotelBot> who, String name) {
        HotelTests.checkIn(who, name);
    }

    public static void checkOut(Supplier<HotelBot> who) {
        HotelTests.checkOut(who);
    }

    public static BlockPos find(Room r, net.minecraft.block.Block b) {
        return HotelTest1.find(r, b);
    }

    public static void wake(HotelBot b) {
        if (Stay.lodger(b.p) != null) {
            Hotel.checkOut(b.p);
        }
    }

    /** The key of a text, or the text itself. */
    public static String key(Object text) {
        return HotelBot.key(text);
    }

    public static com.windykindy49.dreamrift.core.Dreamer dreamer(HotelBot b) {
        return HotelTests.d(b);
    }

    public static PorterEntity porter(Room r) {
        return r.world().getEntitiesByClass(PorterEntity.class, r.space(), e -> true).stream().findFirst().orElse(null);
    }

    // ------------------------------------------------------------------------------------------------ beyond the hundredth number

    /** What was drawn for one number: which room, how it is dressed, what is untrue in it besides its own, whether it is locked, and who looks in. */
    public record Drawn(int number, RoomPlan plan, Decor decor, List<String> twists, boolean key, String visitor) {
    }

    /** The ten numbers after a landing as this seed draws them for somebody who has met everybody. */
    public static List<Drawn> draw(int from, long seed) {
        List<Drawn> out = new java.util.ArrayList<>();
        FloorPlan.draw(from, java.util.Set.of("bellhop", "cart", "paperer", "matron", "neighbour", "oversleeper"), java.util.Set.of(), seed).choices.values().forEach(c -> out.add(new Drawn(c.number, c.plan, c.decor, List.copyOf(c.twists), c.key, c.visitor)));
        return out;
    }

    public static java.util.Collection<RoomPlan> plans() {
        return RoomPlans.all();
    }

    /** Whoever was on the way somewhere with their eyes covered is not any more, and sees again. */
    static void uncrossed(Lodger l) {
        if (l.crossing != null) {
            l.crossing = null;
            HotelNet.wipe(l.player(), HotelNet.CURTAIN, false);
        }
    }

    /** Puts a guest into a room of that plan, behind the second number of a chain that begins with this one, with that untrue in it besides its own. */
    public static Room put(HotelBot b, String plan, int from, String... twists) {
        Lodger l = b.lodger();
        Lane lane = fresh(l, from);
        FloorPlan.Choice c = new FloorPlan.Choice(FloorPlan.after(from), RoomPlans.plan(plan));
        if (c.plan == null) {
            throw new IllegalStateException("no plan " + plan);
        }
        java.util.Random random = new java.util.Random(plan.hashCode() * 31L + List.of(twists).hashCode());
        c.decor = c.plan.decor.isEmpty() ? Further.decor(c.plan, random, null) : RoomPlans.decorOf(c.plan);
        c.seed = random.nextLong();
        c.twists.addAll(List.of(twists));
        c.key = c.twists.remove("locked");
        lane.floor.choices.put(c.number, c);
        Room first = lane.room(1);
        first.build(true);
        Room r = lane.after(first);
        r.build(true);
        lane.next(r);
        l.room = null;
        uncrossed(l);
        l.number = from;
        l.tremble = 0.0F;
        b.stop();
        DevHotelShots.strangers(r);
        l.put = 0;
        Folds.to(b.p, net.minecraft.util.math.Vec3d.ofBottomCenter(r.entrance()), 0.0F);
        return r;
    }

    /** A chain of its own for this guest. Whatever nobody else is in goes first: there is only so much room for them side by side, and a sitting asks for many in one tick. */
    private static Lane fresh(Lodger l, int from) {
        for (Lane old : new java.util.ArrayList<>(l.stay.lanes)) {
            if (l.stay.lodgers.values().stream().noneMatch(o -> o != l && o.room != null && o.room.lane == old)) {
                old.raze();
            }
        }
        return l.stay.lane(from, true);
    }

    /** How many ticks of what announces the staff go by behind this number in so many ticks. */
    public static int steps(int number, int ticks) {
        int n = 0;
        for (int t = 0; t < ticks; t++) {
            n += Further.steps(number, t);
        }
        return n;
    }

    public static boolean hides(RoomPlan plan) {
        Decor d = plan.decor.isEmpty() ? Further.decor(plan, new java.util.Random(3L), null) : RoomPlans.decorOf(plan);
        return Further.hides(plan, d);
    }

    /** Puts a guest behind this number of a chain that begins with that one, whatever stands there tonight. */
    public static Room behind(HotelBot b, int from, java.util.function.ToIntFunction<Lane> number) {
        Lodger l = b.lodger();
        Lane lane = fresh(l, from);
        int n = number.applyAsInt(lane);
        Room r = lane.next(lane.room(0));
        while (r != null && r.number != n) {
            r = lane.next(r);
        }
        if (r != null) {
            l.room = null;
            uncrossed(l);
            l.number = FloorPlan.before(n);
            b.stop();
            l.put = 0;
            Folds.to(b.p, net.minecraft.util.math.Vec3d.ofBottomCenter(r.entrance()), 0.0F);
        }
        return r;
    }

    /** Whether they are being taken somewhere behind a curtain just now. */
    public static boolean carried(HotelBot b) {
        return b.lodger() != null && b.lodger().crossing != null;
    }

    /** The night begins anew for the company of this guest. */
    public static void longer(HotelBot b) {
        com.windykindy49.dreamrift.DevSelfTest.night();
        b.lodger().stay.lose(-6000);
    }

    /** The lift is taken to this landing, and waited for. */
    public static void ride(Supplier<HotelBot> who, int landing) {
        com.windykindy49.dreamrift.DevSelfTest.after(3, () -> {
            HotelBot b = who.get();
            record(b).addTips(1);
            HotelScreens.openLift(b.p, b.room().number);
            HotelScreens.rideTo(b.p, landing);
        });
        com.windykindy49.dreamrift.DevSelfTest.until("the lift stands at the landing after number " + landing, 500, () -> who.get().room() != null && who.get().room().lane == null && who.get().room().number == landing && who.get().lodger().crossing == null && who.get().room().ready());
    }

    /** Has the bot do what it was told last to its end, and says what troubled it. */
    public static void done(Supplier<HotelBot> who, String what, int most) {
        HotelTests.done(who, what, most);
    }

    /** The next door leads into that room of a data pack; as the command has it. */
    public static boolean next(HotelBot b, String plan) {
        return RoomCommand.next(b.lodger(), RoomPlans.plan(plan), 5L);
    }

    /** What is wrong with the files of the hotel, as the log says it. */
    public static List<String> troubles() {
        return List.copyOf(RoomPlans.TROUBLES);
    }

    /** What would be said of a room with this file, and whether it would stand. */
    public static List<String> judged(String name, String file) {
        List<String> said = new java.util.ArrayList<>();
        Identifier id = new Identifier(name);
        try {
            RoomPlan plan = RoomPlan.parse(id, com.google.gson.JsonParser.parseString(file).getAsJsonObject(), server().getResourceManager());
            List<Decor> worn = plan.decor.isEmpty() ? new java.util.ArrayList<>(RoomPlans.decors().stream().filter(d -> d.to > 0 && d.from <= Math.max(plan.to, 1) && d.to >= Math.max(plan.from, 1)).toList()) : RoomPlans.decorOf(plan) == null ? List.of() : List.of(RoomPlans.decorOf(plan));
            if (!RoomCheck.stands(plan, worn, FloorPlan.asked(t -> { }), said::add)) {
                said.add("LEFT OUT");
            }
        } catch (RuntimeException e) {
            said.add(e.getMessage());
            said.add("LEFT OUT");
        }
        return said;
    }

    public static boolean clean() {
        return HotelState.of(server()).dirty.isEmpty();
    }

    public static void rest(HotelBot b) {
        b.p.getServerWorld().getChunkManager().updatePosition(b.p);
    }
}
