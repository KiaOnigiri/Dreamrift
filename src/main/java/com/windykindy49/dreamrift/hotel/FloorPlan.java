package com.windykindy49.dreamrift.hotel;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.windykindy49.dreamrift.Dreamrift;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

/**
 * What stands behind the numbers of one floor tonight. A floor is described by data as ten places, each with the parts of a play that may be given
 * there: a plain room, a locked one, an odd one, a dreadful one, a cosy one, the first meeting with one of the staff. Rooms are drawn for the parts.
 */
public final class FloorPlan {
    /** A floor as the data has it. */
    static final class Floor {
        final int from, to;
        final List<List<String>> places = new ArrayList<>();
        /** Places that may change with one another. */
        final List<int[]> shuffle = new ArrayList<>();
        /** How often one of the staff turns up in a room that is not about them, of a hundred. */
        final int staff;
        final List<String> who = new ArrayList<>();
        /** How many things are untrue in a room of this floor besides its own; only beyond the hundredth number. */
        final int twists;
        /** Behind how many of a hundred plain doors a rule out of the guests' own Book of fears holds. */
        final int fears;

        Floor(JsonObject o) {
            JsonArray numbers = JsonHelper.getArray(o, "numbers");
            this.from = numbers.get(0).getAsInt();
            this.to = numbers.get(1).getAsInt();
            for (JsonElement e : JsonHelper.getArray(o, "places")) {
                List<String> parts = new ArrayList<>();
                e.getAsJsonArray().forEach(p -> parts.add(p.getAsString()));
                this.places.add(parts);
            }
            for (JsonElement e : JsonHelper.getArray(o, "shuffle", new JsonArray())) {
                JsonArray a = e.getAsJsonArray();
                int[] s = new int[a.size()];
                for (int i = 0; i < s.length; i++) {
                    s[i] = a.get(i).getAsInt();
                }
                this.shuffle.add(s);
            }
            this.staff = JsonHelper.getInt(o, "staff", 30);
            JsonHelper.getArray(o, "who", new JsonArray()).forEach(p -> this.who.add(p.getAsString()));
            this.twists = JsonHelper.getInt(o, "twists", 0);
            this.fears = JsonHelper.getInt(o, "fears", 0);
        }
    }

    /** What a company brings along: the rooms of the last night of one of them, and the fears all of them have met. */
    static final class Past {
        final List<Trace.Visit> night = new ArrayList<>();
        final List<String> fears = new ArrayList<>();
        private int at;

        /** The next room of that night that can be gone through again, or null. */
        Trace.Visit next(Set<RoomPlan> used, int climb) {
            while (this.at < this.night.size()) {
                Trace.Visit v = this.night.get(this.at++);
                RoomPlan p = RoomPlans.plan(v.plan);
                if (p != null && RoomPlans.decor(v.decor) != null && Trace.AGAIN.contains(p.kind) && JsonHelper.getBoolean(p.args, "again", true) && !used.contains(p) && Math.abs(climb + p.climb()) <= 26) {
                    return v;
                }
            }
            return null;
        }
    }

    /** What has been drawn for one number. */
    static final class Choice {
        final int number;
        final RoomPlan plan;
        Decor decor;
        long seed;
        boolean key;
        String visitor = "", fear = "";
        /** What is untrue in it besides its own (wing/Twists). */
        final List<String> twists = new ArrayList<>();
        /** The night on which it was gone through before, if it is a room of yesterday. */
        Trace.Visit past;

        Choice(int number, RoomPlan plan) {
            this.number = number;
            this.plan = plan;
        }
    }

    private static final Map<Integer, Floor> FLOORS = new TreeMap<>();

    static void clear() {
        FLOORS.clear();
    }

    static void read(Identifier id, JsonObject o) {
        Floor f = new Floor(o);
        FLOORS.put(f.from, f);
    }

    /** What the floors ask for, by the numbers they ask for it behind: parts, and rooms by name ("=name"). A room that is asked for by name and is not there is told of. */
    static Map<Integer, Set<String>> asked(java.util.function.Consumer<String> tell) {
        Map<Integer, Set<String>> all = new TreeMap<>();
        for (Floor f : FLOORS.values()) {
            for (int i = 0; i < f.places.size(); i++) {
                Set<String> here = all.computeIfAbsent(f.from + i, k -> new HashSet<>());
                for (String p : f.places.get(i)) {
                    for (String one : p.split("\\|")) {
                        here.add(one);
                        if (one.startsWith("=") && RoomPlans.plan(one.substring(1)) == null) {
                            tell.accept("the floor from " + f.from + " to " + f.to + " asks for the room \"" + one.substring(1) + "\", and there is none of that name");
                        }
                    }
                }
            }
            // (places change with one another, so what is asked for behind one of these numbers may come behind any of them)
            Set<String> any = new HashSet<>();
            for (int i = 0; i < f.places.size(); i++) {
                any.addAll(all.get(f.from + i));
            }
            for (int i = 0; i < f.places.size(); i++) {
                all.get(f.from + i).addAll(any);
            }
        }
        Further.asks(all);
        return all;
    }

    static Floor floor(int number) {
        Floor own = Further.floor(FLOORS.values(), number);
        if (own != null) {
            return own;
        }
        int n = number > 100 ? (number - 1) % 100 + 1 : number;
        for (Floor f : FLOORS.values()) {
            if (n >= f.from && n <= f.to) {
                return f;
            }
        }
        return null;
    }

    /** Whether there is anything behind this number in the hotel as it is now. */
    public static boolean exists(int number) {
        return floor(number) != null;
    }

    /** The number that follows this one: there is no thirteenth, nor a hundred and thirteenth. */
    public static int after(int number) {
        int n = number + 1;
        return n % 100 == 13 ? n + 1 : n;
    }

    public static int before(int number) {
        int n = number - 1;
        return n % 100 == 13 ? n - 1 : n;
    }

    /** So many numbers back, but never past a landing: the first door after it is as far back as anybody is taken. */
    public static int back(int number, int by) {
        int first = first(number), n = number;
        for (int i = Further.dearer(number, by); i > 0 && n > first; i--) {
            n = before(n);
        }
        return n;
    }

    /** Whether a floor ends with this number: behind it is a landing. (The hundredth number is no room any more, but the hall itself.) */
    public static boolean last(int number) {
        return number % 10 == 0 || number == 99;
    }

    /** The landing that comes after this number. */
    public static int landingAfter(int number) {
        return (number + 9) / 10 * 10;
    }

    /** The landing one has to pass to come to this number, 0 for the lobby. */
    public static int landingBefore(int number) {
        return (number - 1) / 10 * 10;
    }

    /** The first number after the landing before this one. */
    public static int first(int number) {
        return after(landingBefore(number));
    }

    // ------------------------------------------------------------------------------------------------ drawing

    final Map<Integer, Choice> choices = new TreeMap<>();

    /**
     * Draws the numbers from this one to the next landing. {@code met} is what everybody of the company has met: what somebody has not is shown first
     * where a mistake costs nothing but a fright. {@code lately} is what they have been through on the nights before.
     */
    static FloorPlan draw(int from, Set<String> met, Set<String> lately, long seed) {
        return draw(from, met, lately, seed, new Past());
    }

    static FloorPlan draw(int from, Set<String> met, Set<String> lately, long seed, Past past) {
        FloorPlan out = new FloorPlan();
        Random random = new Random(seed);
        Floor f = floor(from);
        if (f == null) {
            return out;
        }
        if (Further.beyond(f.from)) {
            return Further.draw(from, f, met, lately, seed, past);
        }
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
        for (int number = first(from); ; number = after(number)) {
            List<String> parts = places.get(Math.min(places.size() - 1, (number - 1) % 10));
            RoomPlan plan = null;
            Trace.Visit visit = null;
            String part = "";
            for (String p : parts) {
                // "a|b" is a for whoever has not met it, and b for those who have
                String[] either = p.split("\\|");
                if (either.length == 2) {
                    p = met.contains(either[0]) ? either[1] : either[0];
                }
                if (p.equals("yesterday")) {
                    visit = past.next(used, climb);
                    plan = visit == null ? earlier(used, climb, random) : RoomPlans.plan(visit.plan);
                } else {
                    plan = pick(number, p, used, lately, climb, random);
                }
                part = p;
                if (plan != null) {
                    break;
                }
            }
            if (plan == null) {
                plan = pick(number, "plain", new HashSet<>(), Set.of(), climb, random);
                part = "plain";
            }
            if (plan == null) {
                Dreamrift.LOG.warn("Hotel: there is no room at all for number {}", number);
                break;
            }
            used.add(plan);
            climb += plan.climb();
            Choice c = new Choice(number, plan);
            boolean again = part.equals("yesterday");
            c.decor = visit != null ? RoomPlans.decor(visit.decor) : plan.decor.isEmpty() ? RoomPlans.decorFor(again ? Math.max(1, plan.from) : number, random, before) : RoomPlans.decorOf(plan);
            if (plan.decor.isEmpty()) {
                before = c.decor;
            }
            c.seed = visit != null ? visit.seed : random.nextLong();
            c.key = part.equals("key");
            if (again) {
                // (a night of which nothing is known any more has been a night all the same)
                c.past = visit != null ? visit : new Trace.Visit(plan.id.getPath(), c.decor.id, number, plan.mirror && (c.seed & 1L) == 0L, c.seed);
            }
            if (JsonHelper.getArray(plan.args, "staff", null) != null && random.nextInt(100) < f.staff) {
                List<String> can = new ArrayList<>();
                for (JsonElement e : plan.args.getAsJsonArray("staff")) {
                    // (two who come together are written "one+other", and both have to be known)
                    if (java.util.Arrays.stream(e.getAsString().split("\\+")).allMatch(w -> f.who.contains(w) && met.contains(w))) {
                        can.add(e.getAsString());
                    }
                }
                if (!can.isEmpty()) {
                    c.visitor = can.get(random.nextInt(can.size()));
                }
            }
            if (c.visitor.isEmpty() && !past.fears.isEmpty() && (part.equals("plain") || c.key) && random.nextInt(100) < f.fears) {
                List<String> fit = new ArrayList<>(past.fears);
                fit.removeIf(w -> !com.windykindy49.dreamrift.hotel.room.Fears.fits(c.plan, w, c.key));
                if (!fit.isEmpty()) {
                    c.fear = fit.get(random.nextInt(fit.size()));
                }
            }
            out.choices.put(number, c);
            if (last(number)) {
                break;
            }
        }
        return out;
    }

    /** The parts a plan can be given: written in its file as "part", one or several. */
    static boolean plays(RoomPlan plan, String part) {
        String p = JsonHelper.getString(plan.args, "part", "plain");
        for (String one : p.split(",")) {
            if (one.trim().equals(part)) {
                return true;
            }
        }
        return false;
    }

    /** Any quiet room of the floors below, for a night nobody remembers. */
    private static RoomPlan earlier(Set<RoomPlan> used, int climb, Random random) {
        List<RoomPlan> fit = new ArrayList<>();
        for (RoomPlan plan : RoomPlans.all()) {
            if (plan.to > 0 && plan.to <= 80 && Trace.AGAIN.contains(plan.kind) && JsonHelper.getBoolean(plan.args, "again", true) && !used.contains(plan) && Math.abs(climb + plan.climb()) <= 26) {
                fit.add(plan);
            }
        }
        return fit.isEmpty() ? null : fit.get(random.nextInt(fit.size()));
    }

    private static RoomPlan pick(int number, String part, Set<RoomPlan> used, Set<String> lately, int climb, Random random) {
        // "=name" asks for that very room
        if (part.startsWith("=")) {
            return RoomPlans.plan(part.substring(1));
        }
        List<RoomPlan> fit = new ArrayList<>();
        int all = 0;
        for (int round = 0; round < 2 && fit.isEmpty(); round++) {
            for (RoomPlan plan : RoomPlans.all()) {
                if (!plan.suits(number) || !plays(plan, part) || used.contains(plan) || Math.abs(climb + plan.climb()) > 26 || round == 0 && lately.contains(plan.name())) {
                    continue;
                }
                fit.add(plan);
                all += plan.weight;
            }
        }
        if (fit.isEmpty()) {
            return null;
        }
        int at = random.nextInt(Math.max(1, all));
        for (RoomPlan plan : fit) {
            at -= plan.weight;
            if (at < 0) {
                return plan;
            }
        }
        return fit.get(fit.size() - 1);
    }
}
