package com.windykindy49.dreamrift.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

/** Everything the mod remembers about one player. A player who never slept by a headboard has {@link #awakened} false and nothing else is ever done to them. */
public final class Dreamer {
    public static final int RANK_NONE = 0, RANK_SLEEPER = 1, RANK_LUCID = 2, RANK_WALKER = 3, RANK_WEAVER = 4;

    public boolean awakened;
    public int rank;
    /** Index of this player's plot in the dream dimension, -1 until the first dream. */
    public int plot = -1;

    // ---- the sleep in progress
    public boolean asleep;
    public String bodyWorld = "minecraft:overworld";
    public double bodyX, bodyY, bodyZ;
    public float bodyYaw;
    public boolean viaBed;
    public long sleepStart;
    /** Before 1.3.1 one could be left awake in a dream; whoever was written down by that is looked at once, when they come in again, and never after. */
    public boolean whole = true;
    /** Ticks this sleep may last before the hourglass wakes the sleeper; 0 = no hourglass. */
    public int wakeAfter;
    public NbtList realInventory = new NbtList();
    public float realHealth = 20.0F;
    public int realFood = 20;
    public float realSaturation = 5.0F;
    public int dreamsThisSleep;
    /** Whose dream this sleep is spent in: "" for one's own, else the id of the kind of creature. */
    public String hostType = "";
    public java.util.UUID hostUuid;
    /** The player whose dream this sleep is spent in as an invited guest, or null. */
    public java.util.UUID guestOf;
    /** The plot of that player's dream; -1 when the dream is one's own or a creature's. */
    public transient int guestPlot = -1;
    /** The dreamer has left their dream for the common plane; and, back in their own dream, whether they came into it from the plane. */
    public transient boolean onPlane, viaPlane;
    /** In the dream of another player without being asked: no ally of the host, seen by the host through walls. */
    public transient boolean intruder;
    /** When this one came into the dream they are a stranger in, by the time of the waking world. */
    public transient long arrivedAt;
    /** Put to sleep by another, on a server where sleepers are shielded: till this time of the world the body cannot be hurt. */
    public transient long shieldUntil;
    /**
     * What the dreams of players are made of besides places, and what passes between players through dreams: the chest last opened and
     * what was in it, whom one has killed, the mirrors one has hung, the threads one has tied, what was taken in the night, letters on
     * their way. Kept with the world.
     */
    public NbtCompound memory = new NbtCompound();
    /** Gone from the plane into the dream of a sleeper: that dream is laid on a plot of its own, so that one's own dream stays as it was left. */
    public transient boolean away;
    public transient int homePlot = -1;
    public transient int[] homeBuilt = new int[0];
    /** What one's own dream was, kept while one is in another: its room, its place and how far that has got, its great dream, its weather. */
    private transient Object[] homeDream;

    public void keepHome() {
        this.homeDream = new Object[]{this.bedroom, this.place, this.placeKey, this.placeReady, this.placeDone, this.template, this.great, this.story, this.freeFlight, this.stormy};
    }

    /** Puts back what was kept. With placeOnly, only how far the dream of a place had got: for one who wakes while still away. */
    public void restoreHome(boolean placeOnly) {
        Object[] h = this.homeDream;
        this.homeDream = null;
        if (h == null) {
            return;
        }
        this.place = (String)h[1];
        this.placeKey = (String)h[2];
        this.placeReady = (Boolean)h[3];
        this.placeDone = (Boolean)h[4];
        if (!placeOnly) {
            this.bedroom = (net.minecraft.nbt.NbtCompound)h[0];
            this.template = (String)h[5];
            this.great = (String)h[6];
            this.story = (Integer)h[7];
            this.freeFlight = (Boolean)h[8];
            this.stormy = (Boolean)h[9];
        }
    }
    /** The plot of one's own dream, wherever one is now. */
    public int home() {
        return this.away ? this.homePlot : this.plot;
    }

    /** Where on the plane one stepped into a rift, to be put back there. */
    /** The islands of the dream as it stands now that are places the dreamer lives in: {x, y, z, the key of the place}. */
    public transient java.util.List<long[]> isles = new java.util.ArrayList<>();
    public transient net.minecraft.util.math.BlockPos planeAt;
    /** How many raw crystals of onirite the dreamer lay down with. */
    public transient int rawOnirite;
    /** Where in their own dream they broke out of it, to come back to. */
    public transient net.minecraft.util.math.Vec3d dreamAt;
    /** The Night Terror whose shared nightmare this sleep is spent in, or null; then {@link #guestPlot} is the plot of that nightmare. */
    public transient java.util.UUID terror;
    /** The night candle that lies in the villager's dream this sleep is spent in, or null. */
    public transient java.util.UUID candle;
    /** The place whose dream this sleep is spent in ("" = none), the key that marks it as gone through, and how far its memory has got. */
    public String place = "";
    public String placeKey = "";
    public boolean placeReady, placeDone;
    /** The dream template to build this sleep's dream by instead of the one that goes with the host; null for the usual. */
    public transient String template;
    /** Which dream of a villager's story this is (1 to 3), 0 for none. */
    public transient int story;
    /** Which of the great dreams this is, "" for none. */
    public String great = "";
    /** Flight has no end in this dream. */
    public transient boolean freeFlight;
    /** A dream within this dream: where its ground hangs, where one comes back out of it, and whether one is in it now. */
    public transient net.minecraft.util.math.BlockPos inner;
    public transient net.minecraft.util.math.Vec3d innerBack;
    public transient boolean within;
    /** The island of their own dream they stood on last, which is the one the bowl of a nest would ask for; 0 if none. */
    public transient long lastIsle;
    /** What they had on when they lay down: the mask of the sleepwalker, and how many catches the mantle of the weaver has left this sleep. */
    public transient boolean masked;
    public transient int mantled;
    /** They came onto the plane by their anchor this sleep, or went home through it: the way out of their dream leads to the anchor. */
    public transient boolean viaAnchor;
    /** Where the woven islands of this night's dream stand, in the order the weave has them; whether this night's dream has the weave in it at all. */
    public transient java.util.List<net.minecraft.util.math.BlockPos> wovenAt = new java.util.ArrayList<>();
    public transient boolean wove;
    /** The blocks of this night's paths that lie within what is kept of a woven island: they are of the night, not of the island. */
    public transient java.util.List<net.minecraft.util.math.BlockPos> wovenPath = new java.util.ArrayList<>();
    /** What stood where tonight's paths came ashore on the woven islands, before the paths were laid over it. */
    public transient java.util.Map<net.minecraft.util.math.BlockPos, net.minecraft.block.BlockState> wovenUnder = new java.util.HashMap<>();
    /** Where the loom stands in this night's dream; null if it has none. */
    public transient net.minecraft.util.math.BlockPos loomAt;
    /** Where they came into the dream of another player this sleep; null if they did not. */
    public transient net.minecraft.util.math.Vec3d cameIn;
    /** The block of a stream they stood on last, on the plane. */
    public transient net.minecraft.util.math.BlockPos lastStream;
    /** Things earned in a dream that are handed over on waking. */
    public NbtList pending = new NbtList();
    /** Rain falls upwards in the dream this sleep is spent in. */
    public transient boolean stormy;
    /** Ticks since the host of the dream was found awake; the dream goes out a few seconds after. */
    public int hostGone;

    /** This sleep is a deep one: noise does not break it, and more dreams are gathered. */
    public boolean deep;
    /** The rules of the nightmare this sleep is, joined with '+', or "" for a calm dream. */
    public String nightmare = "";
    /** Morning gifts earned in this sleep. */
    public final Set<String> earned = new HashSet<>();

    /** The kind of creature whose essence hangs over the bed in the mobile, for the dream being built; null for none. */
    public transient String essence;
    /** How far dreams have seeped out by the headboard this sleep is slept at. */
    public transient int seeped;

    // ---- kept between sleeps
    /** The next dream will be a nightmare, by this rule ("" = whichever comes). */
    public boolean badDream;
    public String badRule = "";
    /** Gifts earned by the last sleep and not yet taken: the dreamer picks one of them. */
    public final List<String> gifts = new ArrayList<>();
    public NbtList dreamInventory = new NbtList();
    public long lastFullSleepDay = -1L;
    public int fullSleeps;
    public final Map<Long, Visits.Place> places = new HashMap<>();
    public NbtCompound bedroom;
    public final List<NbtCompound> diary = new ArrayList<>();
    /** Free-form knowledge: pages read, dreams seen, things done once. */
    public final Set<String> known = new HashSet<>();
    public final Map<String, Integer> counters = new HashMap<>();
    /** Boxes built in the plot by the last dream, six ints each, so the next dream can clear them. */
    public int[] built = new int[0];

    public int count(String key) {
        return this.counters.getOrDefault(key, 0);
    }

    public int bump(String key, int by) {
        int v = this.count(key) + by;
        this.counters.put(key, v);
        return v;
    }

    public NbtCompound write() {
        NbtCompound n = new NbtCompound();
        n.putBoolean("awakened", this.awakened);
        n.putInt("rank", this.rank);
        n.putInt("plot", this.plot);
        n.putBoolean("asleep", this.asleep);
        n.putString("bodyWorld", this.bodyWorld);
        n.putDouble("bodyX", this.bodyX);
        n.putDouble("bodyY", this.bodyY);
        n.putDouble("bodyZ", this.bodyZ);
        n.putFloat("bodyYaw", this.bodyYaw);
        n.putBoolean("viaBed", this.viaBed);
        n.putLong("sleepStart", this.sleepStart);
        n.putBoolean("whole", this.whole);
        n.putInt("wakeAfter", this.wakeAfter);
        n.put("realInventory", this.realInventory);
        n.putFloat("realHealth", this.realHealth);
        n.putInt("realFood", this.realFood);
        n.putFloat("realSaturation", this.realSaturation);
        n.putInt("dreamsThisSleep", this.dreamsThisSleep);
        n.putString("hostType", this.hostType);
        if (this.hostUuid != null) {
            n.putUuid("hostUuid", this.hostUuid);
        }
        if (this.guestOf != null) {
            n.putUuid("guestOf", this.guestOf);
        }
        n.putString("place", this.place);
        n.putString("placeKey", this.placeKey);
        n.putBoolean("placeReady", this.placeReady);
        n.putBoolean("placeDone", this.placeDone);
        n.putString("great", this.great);
        n.put("pending", this.pending);
        n.putBoolean("deep", this.deep);
        n.putString("nightmare", this.nightmare);
        n.putString("earned", String.join(",", this.earned));
        n.putBoolean("badDream", this.badDream);
        n.putString("badRule", this.badRule);
        n.putString("gifts", String.join(",", this.gifts));
        n.put("dreamInventory", this.dreamInventory);
        n.putLong("lastFullSleepDay", this.lastFullSleepDay);
        n.putInt("fullSleeps", this.fullSleeps);
        NbtList pl = new NbtList();
        for (Visits.Place p : this.places.values()) {
            pl.add(p.write());
        }
        n.put("places", pl);
        if (this.bedroom != null) {
            n.put("bedroom", this.bedroom);
        }
        NbtList di = new NbtList();
        di.addAll(this.diary);
        n.put("diary", di);
        NbtList kn = new NbtList();
        for (String k : this.known) {
            kn.add(NbtString.of(k));
        }
        n.put("known", kn);
        NbtCompound co = new NbtCompound();
        this.counters.forEach(co::putInt);
        n.put("counters", co);
        n.putIntArray("built", this.built);
        n.put("memory", this.memory);
        return n;
    }

    public static Dreamer read(NbtCompound n) {
        Dreamer d = new Dreamer();
        d.awakened = n.getBoolean("awakened");
        d.rank = n.getInt("rank");
        d.plot = n.contains("plot") ? n.getInt("plot") : -1;
        d.asleep = n.getBoolean("asleep");
        d.bodyWorld = n.getString("bodyWorld");
        d.bodyX = n.getDouble("bodyX");
        d.bodyY = n.getDouble("bodyY");
        d.bodyZ = n.getDouble("bodyZ");
        d.bodyYaw = n.getFloat("bodyYaw");
        d.viaBed = n.getBoolean("viaBed");
        d.sleepStart = n.getLong("sleepStart");
        d.whole = n.getBoolean("whole");
        d.wakeAfter = n.getInt("wakeAfter");
        d.realInventory = n.getList("realInventory", NbtElement.COMPOUND_TYPE);
        d.realHealth = n.getFloat("realHealth");
        d.realFood = n.getInt("realFood");
        d.realSaturation = n.getFloat("realSaturation");
        d.dreamsThisSleep = n.getInt("dreamsThisSleep");
        d.hostType = n.getString("hostType");
        d.hostUuid = n.containsUuid("hostUuid") ? n.getUuid("hostUuid") : null;
        d.guestOf = n.containsUuid("guestOf") ? n.getUuid("guestOf") : null;
        d.place = n.getString("place");
        d.placeKey = n.getString("placeKey");
        d.placeReady = n.getBoolean("placeReady");
        d.placeDone = n.getBoolean("placeDone");
        d.great = n.getString("great");
        d.pending = n.getList("pending", NbtElement.COMPOUND_TYPE);
        d.deep = n.getBoolean("deep");
        d.nightmare = n.getString("nightmare");
        for (String e : n.getString("earned").split(",")) {
            if (!e.isEmpty()) {
                d.earned.add(e);
            }
        }
        d.badDream = n.getBoolean("badDream");
        d.badRule = n.getString("badRule");
        for (String e : n.getString("gifts").split(",")) {
            if (!e.isEmpty()) {
                d.gifts.add(e);
            }
        }
        d.dreamInventory = n.getList("dreamInventory", NbtElement.COMPOUND_TYPE);
        d.lastFullSleepDay = n.getLong("lastFullSleepDay");
        d.fullSleeps = n.getInt("fullSleeps");
        for (NbtElement e : n.getList("places", NbtElement.COMPOUND_TYPE)) {
            Visits.Place p = Visits.Place.read((NbtCompound)e);
            d.places.put(p.key(), p);
        }
        if (n.contains("bedroom")) {
            d.bedroom = n.getCompound("bedroom");
        }
        for (NbtElement e : n.getList("diary", NbtElement.COMPOUND_TYPE)) {
            d.diary.add((NbtCompound)e);
        }
        for (NbtElement e : n.getList("known", NbtElement.STRING_TYPE)) {
            d.known.add(e.asString());
        }
        NbtCompound co = n.getCompound("counters");
        for (String k : co.getKeys()) {
            d.counters.put(k, co.getInt(k));
        }
        d.built = n.getIntArray("built");
        d.memory = n.getCompound("memory");
        return d;
    }
}
