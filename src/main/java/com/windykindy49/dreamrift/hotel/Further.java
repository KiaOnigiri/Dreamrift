package com.windykindy49.dreamrift.hotel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.JsonHelper;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.wing.Twists;

/**
 * The numbers beyond the hundredth, as far as the hotel's own arithmetic goes: whose company may go there, which rooms stand there (those of every floor, one after
 * another as they come), what is untrue in them besides their own, and how much stricter the house is with those who have come so far.
 */
public final class Further {
    /** The last number of the house itself; and that behind which there is the last of the doors that are not there. */
    public static final int HOUSE = 100, LAST = 1312;
    /** Of a hundred plain rooms between the hundredth and the two hundredth number, how many have something untrue in them that is not their own. */
    public static int SINGLE = 45;
    /** By how much sooner than below the staff are at one's throat, and what it goes up to; and how many hundreds it takes for one more number back. */
    public static float BRISK = 1.2F, BRISKER = 0.1F, BRISKEST = 1.6F;
    public static int DEARER = 1, DEAREST = 3;

    private Further() {
    }

    // ------------------------------------------------------------------------------------------------ whose

    public static boolean beyond(int number) {
        return number > HOUSE;
    }

    /** Whether the door behind the hundredth number opens to this company: one of them has stopped the master of the house. */
    public static boolean open(Stay stay) {
        for (Lodger l : stay.lodgers.values()) {
            ServerPlayerEntity p = l.player();
            if (p != null && Master.beaten(com.windykindy49.dreamrift.core.DreamerState.of(p))) {
                return true;
            }
        }
        return false;
    }

    /** Whether there is a way on to this number for the company of a stay. */
    static boolean leads(Stay stay, int number) {
        return FloorPlan.exists(number) && (!beyond(number) || open(stay));
    }

    /** The master has been stopped while his guests were in the house: whatever had no number until then has one now. */
    public static void opened(Stay stay) {
        Room last = stay == null ? null : stay.anchors.get(HOUSE);
        if (last != null && last.exit != null && last.exit.number.isEmpty()) {
            last.exit.number = stay.says(last);
            last.exit.show();
        }
    }

    // ------------------------------------------------------------------------------------------------ how strict

    /** How many ticks of whatever announces the staff go by in one tick of this room: more of them the farther one has come. */
    public static int steps(Room r, int tick) {
        return steps(r.number, tick);
    }

    static int steps(int number, int tick) {
        float k = brisk(number);
        return (int)Math.floor((tick + 1) * k) - (int)Math.floor(tick * k);
    }

    static float brisk(int number) {
        return beyond(number) ? Math.min(BRISKEST, BRISK + BRISKER * ((number - 1) / 100 - 1)) : 1.0F;
    }

    /** So long somebody of the staff waits here who waits so long below. */
    public static int patience(int ticks, net.minecraft.entity.Entity who) {
        Room r = null;
        if (Hotel.is(who.getWorld())) {
            for (Stay s : Stay.all()) {
                r = r == null ? s.roomAt(who.getPos()) : r;
            }
        }
        return r == null ? ticks : Math.round(ticks / brisk(r.number));
    }

    /** By how many numbers somebody is taken back here who would be taken back by so many below. */
    static int dearer(int number, int by) {
        return beyond(number) ? by + Math.min(DEAREST, DEARER * ((number - 1) / 100)) : by;
    }

    // ------------------------------------------------------------------------------------------------ what stands there

    /** The floor that is written for this number itself; the numbers beyond the hundredth have floors of their own. */
    static FloorPlan.Floor floor(Collection<FloorPlan.Floor> all, int number) {
        for (FloorPlan.Floor f : all) {
            if (f.from > HOUSE && number >= f.from && number <= f.to) {
                return f;
            }
        }
        return null;
    }

    /** Whether a room of the house may stand here too: all may that have a number at all, but for those whose plan says otherwise. */
    static boolean suits(RoomPlan plan) {
        return plan.to > 0 && JsonHelper.getBoolean(plan.args, "beyond", true);
    }

    /** Whether something in it is not where it belongs, and has to be found before the door gives: that counts for one untruth. */
    public static boolean searched(RoomPlan plan) {
        return JsonHelper.getBoolean(plan.args, "misplaced", false);
    }

    /** What stands on a door nobody opens: numbers are drawn into the plans as they are below the hundredth, and beyond it they are those of their own hundred. */
    static String sign(int number, String said) {
        return beyond(number) && said.matches("\\d{1,2}") ? Integer.toString(Integer.parseInt(said) + hundred(number) * 100) : said;
    }

    /** What the wing asks for by itself, whatever its floors say. */
    static void asks(Map<Integer, Set<String>> all) {
        all.computeIfAbsent(LAST, k -> new HashSet<>()).add("=twelve_last");
    }

    /** The plan of a landing: where one has none of its own, and beyond the hundredth number none has, it is like all the others. */
    static RoomPlan landing(int number) {
        RoomPlan own = RoomPlans.plan("landing_" + number);
        if (own == null) {
            own = RoomPlans.plan("landing_beyond");
        }
        // (somebody's data pack may have taken even that away: the last one that there is stands there too)
        for (int n = number / 10 * 10; own == null && n > 0; n -= 10) {
            own = RoomPlans.plan("landing_" + n);
        }
        return own;
    }

    /** The decor a room is dressed in here: one of those it is dressed in where it comes from. */
    static Decor decor(RoomPlan plan, Random random, Decor before) {
        int from = Math.max(1, plan.from), to = Math.max(from, Math.min(plan.to, HOUSE));
        return RoomPlans.decorFor(from + random.nextInt(to - from + 1), random, before);
    }

    /** Draws the numbers from this one to the next landing, out of the rooms of all the floors. */
    static FloorPlan draw(int from, FloorPlan.Floor f, Set<String> met, Set<String> lately, long seed, FloorPlan.Past past) {
        FloorPlan out = new FloorPlan();
        Random random = new Random(seed);
        List<List<String>> places = new ArrayList<>(f.places);
        for (int[] s : f.shuffle) {
            for (int i = s.length - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                List<String> keep = places.get(s[i] - 1);
                places.set(s[i] - 1, places.get(s[j] - 1));
                places.set(s[j] - 1, keep);
            }
        }
        Set<RoomPlan> used = new HashSet<>();
        Decor before = null;
        int climb = 0;
        for (int number = FloorPlan.first(from); ; number = FloorPlan.after(number)) {
            RoomPlan plan = number == LAST ? RoomPlans.plan("twelve_last") : number % 100 == 12 ? RoomPlans.plan("twelve") : null;
            String part = "twelve";
            for (String p : plan != null ? List.<String>of() : places.get(Math.min(places.size() - 1, (number - 1) % 10))) {
                plan = p.startsWith("=") ? RoomPlans.plan(p.substring(1)) : pick(p, used, lately, climb, random);
                part = p;
                if (plan != null) {
                    break;
                }
            }
            if (plan == null) {
                plan = pick("plain", new HashSet<>(), Set.of(), climb, random);
                part = "plain";
            }
            if (plan == null) {
                Dreamrift.LOG.warn("Hotel: there is no room at all for number {}", number);
                break;
            }
            used.add(plan);
            climb += plan.climb();
            FloorPlan.Choice c = new FloorPlan.Choice(number, plan);
            c.decor = plan.decor.isEmpty() ? decor(plan, random, before) : RoomPlans.decorOf(plan);
            if (plan.decor.isEmpty()) {
                before = c.decor;
            }
            c.seed = random.nextLong();
            c.key = part.equals("key");
            JsonArray staff = JsonHelper.getArray(plan.args, "staff", null);
            if (staff != null && random.nextInt(100) < f.staff) {
                List<String> can = new ArrayList<>();
                for (JsonElement e : staff) {
                    // (two who come together are written "one+other", and both have to be known)
                    if (java.util.Arrays.stream(e.getAsString().split("\\+")).allMatch(w -> (f.who.isEmpty() || f.who.contains(w)) && met.contains(w))) {
                        can.add(e.getAsString());
                    }
                }
                if (!can.isEmpty()) {
                    c.visitor = can.get(random.nextInt(can.size()));
                }
            }
            boolean plain = (part.equals("plain") || part.equals("key")) && !searched(plan);
            if (c.visitor.isEmpty() && !past.fears.isEmpty() && (part.equals("plain") || c.key) && random.nextInt(100) < f.fears) {
                List<String> fit = new ArrayList<>(past.fears);
                fit.removeIf(w -> !com.windykindy49.dreamrift.hotel.room.Fears.fits(c.plan, w, c.key));
                if (!fit.isEmpty()) {
                    // (that is enough for one room)
                    c.fear = fit.get(random.nextInt(fit.size()));
                    out.choices.put(number, c);
                    if (number % 10 == 0) {
                        break;
                    }
                    continue;
                }
            }
            int many = f.twists > 0 ? f.twists - (plain ? 0 : 1) : plain && random.nextInt(100) < SINGLE ? 1 : 0;
            if (many > 0) {
                Twists.choose(plan, c.key, c.visitor, hides(c), many, random).forEach(c.twists::add);
                if (c.twists.remove("locked")) {
                    c.key = true;
                }
            }
            out.choices.put(number, c);
            if (number % 10 == 0) {
                break;
            }
        }
        return out;
    }

    /** Whether anything stands in this room, as it is dressed, that can be looked into. */
    static boolean hides(FloorPlan.Choice c) {
        return c.decor != null && hides(c.plan, c.decor);
    }

    static boolean hides(RoomPlan plan, Decor decor) {
        Set<Short> seen = new HashSet<>();
        for (short cell : plan.cells) {
            if (cell != 0 && seen.add(cell)) {
                BlockState st = decor.state(plan.palette[cell]);
                if (st != null && Stash.holds(st)) {
                    return true;
                }
            }
        }
        return plan.kept.values().stream().anyMatch(Stash::full);
    }

    /**
     * One of the rooms that can play this part, whichever floor it is from: first the floor is drawn, then the room, so that no floor crowds out another. A room that is
     * written for no number but those beyond the hundredth is drawn with those of any floor.
     */
    private static RoomPlan pick(String part, Set<RoomPlan> used, Set<String> lately, int climb, Random random) {
        for (int round = 0; round < 2; round++) {
            TreeMap<Integer, List<RoomPlan>> floors = new TreeMap<>();
            List<RoomPlan> only = new ArrayList<>();
            for (RoomPlan plan : RoomPlans.all()) {
                if (suits(plan) && FloorPlan.plays(plan, part) && !used.contains(plan) && Math.abs(climb + plan.climb()) <= 26 && (round == 1 || !lately.contains(plan.name()))) {
                    (beyond(plan.from) ? only : floors.computeIfAbsent((plan.from - 1) / 10, k -> new ArrayList<>())).add(plan);
                }
            }
            if (floors.isEmpty() && !only.isEmpty()) {
                floors.put(0, new ArrayList<>());
            }
            floors.values().forEach(f -> f.addAll(only));
            if (floors.isEmpty()) {
                continue;
            }
            List<List<RoomPlan>> all = new ArrayList<>(floors.values());
            List<RoomPlan> fit = all.get(random.nextInt(all.size()));
            int sum = fit.stream().mapToInt(p -> p.weight).sum(), at = random.nextInt(Math.max(1, sum));
            for (RoomPlan plan : fit) {
                at -= plan.weight;
                if (at < 0) {
                    return plan;
                }
            }
            return fit.get(fit.size() - 1);
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------ for whoever has to know

    /** The number of the hundred somebody is in: 0 up to the hundredth number, 1 up to the two hundredth. */
    public static int hundred(int number) {
        return (number - 1) / 100;
    }

    /** What is untrue in the rooms of this chain besides their own, by number. */
    public static java.util.Map<Integer, Set<String>> twists(Lane lane) {
        TreeMap<Integer, Set<String>> all = new TreeMap<>();
        lane.floor.choices.forEach((n, c) -> all.put(n, new LinkedHashSet<>(c.twists)));
        return all;
    }

    public static Hiding hiding(Lane lane) {
        return new Hiding(lane);
    }

    /** Behind which numbers of a chain there is anything one can look into. */
    public static final class Hiding {
        public final List<Integer> numbers = new ArrayList<>();

        Hiding(Lane lane) {
            lane.floor.choices.forEach((n, c) -> {
                if (hides(c)) {
                    this.numbers.add(n);
                }
            });
        }
    }
}
