package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.deep.wakeful.Wake.Kind;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.IntSupplier;
import net.minecraft.text.Text;

/**
 * All that a thing can remember. Each comes of something that is counted, and can only be chosen by a thing that has lived through enough of it; how much it does is one of the numbers of the chapter. None
 * of them does what a property of the dream forge does.
 */
public enum Memories {
    // ---- in one's hand, against somebody
    UNDEAD("undead", 30, () -> Numbers.UNDEAD, Kind.SWORD, Kind.AXE, Kind.TRIDENT, Kind.BOW, Kind.CROSSBOW),
    CRAWLERS("crawlers", 25, () -> Numbers.CRAWLERS, Kind.SWORD, Kind.AXE, Kind.TRIDENT, Kind.BOW, Kind.CROSSBOW),
    RAIDERS("raiders", 15, () -> Numbers.RAIDERS, Kind.SWORD, Kind.AXE, Kind.TRIDENT, Kind.BOW, Kind.CROSSBOW),
    FUSE("creepers", 10, () -> 0, Kind.SWORD, Kind.AXE, Kind.TRIDENT),
    BRINK("brink", 5, () -> Numbers.BRINK, Kind.SWORD, Kind.AXE, Kind.TRIDENT),
    FIRST("first", 80, () -> Numbers.FIRST, Kind.SWORD, Kind.AXE, Kind.TRIDENT),
    CROWD("crowd", 20, () -> Numbers.CROWD, Kind.SWORD, Kind.AXE, Kind.TRIDENT),
    NIGHT("night", 50, () -> Numbers.NIGHT, Kind.SWORD, Kind.AXE, Kind.TRIDENT, Kind.BOW, Kind.CROSSBOW),
    NIGHTMARES("nightmares", 12, () -> Numbers.NIGHTMARES, Kind.SWORD, Kind.AXE, Kind.TRIDENT, Kind.BOW, Kind.CROSSBOW),
    HERD("herd", 40, () -> 1, Kind.SWORD, Kind.AXE, Kind.BOW, Kind.CROSSBOW),
    // ---- at work
    GROVE("logs", 250, () -> Numbers.GROVE, Kind.AXE),
    STUMP("stumps", 25, () -> 0, Kind.AXE),
    DEPTH("depth", 400, () -> Numbers.DEPTH, Kind.PICKAXE),
    VEIN("ores", 80, () -> Numbers.VEIN, Kind.PICKAXE),
    OBSIDIAN("obsidian", 20, () -> Numbers.OBSIDIAN, Kind.PICKAXE),
    DARK("dark", 300, () -> Numbers.DARK, Kind.PICKAXE, Kind.SHOVEL),
    LAVA("lava", 40, () -> Numbers.LAVA, Kind.PICKAXE),
    SHORE("shore", 300, () -> Numbers.SHORE, Kind.SHOVEL),
    PATH("paths", 40, () -> Numbers.PATH, Kind.SHOVEL),
    HOARD("dug", 800, () -> Numbers.HOARD, Kind.SHOVEL),
    HARVEST("harvest", 150, () -> 0, Kind.HOE),
    FIELD("tilled", 60, () -> 0, Kind.HOE),
    // ---- from afar
    MISSES("misses", 40, () -> 0, Kind.BOW, Kind.CROSSBOW),
    FAR("far", 15, () -> Numbers.FAR, Kind.BOW, Kind.CROSSBOW),
    WINGS("wings", 12, () -> Numbers.WINGS, Kind.BOW, Kind.CROSSBOW),
    HASTE("haste", 40, () -> Numbers.HASTE, Kind.BOW, Kind.CROSSBOW),
    STORM("storm", 15, () -> Numbers.STORM, Kind.TRIDENT),
    TIDE("tide", 15, () -> Numbers.TIDE, Kind.TRIDENT),
    // ---- before one
    BLAST("blasts", 5, () -> 0, Kind.SHIELD),
    RICOCHET("arrows", 40, () -> Numbers.RICOCHET, Kind.SHIELD),
    ANSWER("blows", 60, () -> Numbers.ANSWER, Kind.SHIELD),
    HOLD("knocked", 4, () -> Numbers.HOLD, Kind.SHIELD),
    // ---- on one
    GRUDGE("hurt", 80, () -> Numbers.GRUDGE, Kind.HELMET, Kind.CHEST, Kind.LEGS, Kind.BOOTS),
    GAZE("gazes", 10, () -> 0, Kind.HELMET),
    WHISTLE("shot", 25, () -> Numbers.WHISTLE, Kind.HELMET),
    BREATH("under", 600, () -> Numbers.BREATH, Kind.HELMET),
    FEAR("saved", 4, () -> Numbers.FEAR, Kind.CHEST),
    FIRE("burnt", 40, () -> 2, Kind.CHEST),
    POISON("poisoned", 40, () -> 2, Kind.CHEST),
    ROAD("walked", 8000, () -> Numbers.ROAD, Kind.LEGS),
    LADDER("climbed", 300, () -> Numbers.LADDER, Kind.LEGS),
    SADDLE("ridden", 4000, () -> Numbers.SADDLE, Kind.LEGS),
    CURRENT("swum", 800, () -> Numbers.CURRENT, Kind.LEGS),
    FALLS("fallen", 150, () -> Numbers.FALLS, Kind.BOOTS),
    SANDS("sands", 1500, () -> Numbers.SANDS, Kind.BOOTS),
    ICE("ice", 800, () -> 0, Kind.BOOTS),
    EMBERS("embers", 15, () -> 0, Kind.BOOTS),
    WIND("flown", 10000, () -> 2, Kind.ELYTRA),
    WALL("crashes", 5, () -> Numbers.WALL, Kind.ELYTRA),
    WINGBEAT("rockets", 30, () -> Numbers.WINGBEAT, Kind.ELYTRA),
    // ---- for what the mod has
    MOON("moonlit", 25, () -> 2, Kind.ROD),
    RAIN("rained", 15, () -> Numbers.RAIN, Kind.ROD),
    JUNK("junk", 8, () -> 0, Kind.ROD),
    HAND("used", 40, () -> 2, Kind.DEVICE),
    REST("used", 30, () -> Numbers.REST, Kind.DEVICE),
    // ---- for any
    HOME("home", 8, () -> Numbers.HOME, Kind.values()),
    ANVIL("anvil", 2, () -> 2, Kind.values());

    /** What is counted for it, and how much of that it takes. */
    public final String counts;
    public final int least;
    private final IntSupplier number;
    private final Set<Kind> kinds;

    Memories(String counts, int least, IntSupplier number, Kind... kinds) {
        this.counts = counts;
        this.least = least;
        this.number = number;
        this.kinds = EnumSet.copyOf(java.util.Arrays.asList(kinds));
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public boolean suits(Kind kind) {
        return kind != null && this.kinds.contains(kind);
    }

    public Set<Kind> kinds() {
        return this.kinds;
    }

    public static Memories of(String id) {
        for (Memories m : values()) {
            if (m.id().equals(id)) {
                return m;
            }
        }
        return null;
    }

    public Text title() {
        return Text.translatable("memory.dreamrift.deep." + this.id());
    }

    /** What it does, with its number. */
    public Text tells() {
        return Text.translatable("memory.dreamrift.deep." + this.id() + ".tip", this.number.getAsInt());
    }

    /** What of its life it comes of, and how much there is of that. */
    public Text comes(int count) {
        return Text.translatable("memory.dreamrift.deep.count." + this.counts, count);
    }

    /** How much each of them does: shares in hundredths unless it says otherwise. */
    public static final class Numbers {
        public static int UNDEAD = 15, CRAWLERS = 20, RAIDERS = 15, BRINK = 25, FIRST = 25, CROWD = 5, NIGHT = 10, NIGHTMARES = 15;
        public static int GROVE = 20, DEPTH = 20, VEIN = 50, OBSIDIAN = 40, DARK = 15, LAVA = 25, SHORE = 25, PATH = 15;
        /** One dig in so many turns something up. */
        public static int HOARD = 120;
        public static int FAR = 20, WINGS = 20, HASTE = 15, STORM = 15, TIDE = 15;
        /** Every arrow of so many goes back; how long a shield knocked aside is out of the way, in seconds; how long the answer to a blow holds, in ticks. */
        public static int RICOCHET = 4, ANSWER = 25, HOLD = 2, ANSWERS_FOR = 40;
        public static int GRUDGE = 12, WHISTLE = 15, BREATH = 50, FEAR = 25, ROAD = 25, LADDER = 30, SADDLE = 15, CURRENT = 15;
        /** From how many blocks more than anybody one falls without harm. */
        public static int FALLS = 7;
        /** After how many seconds one can beat one's wings again. */
        public static int SANDS = 15, WALL = 50, WINGBEAT = 20, RAIN = 1, REST = 25;
        /** Every so many seconds a point of what is worn off comes back, near one's own bed. */
        public static int HOME = 15;

        private Numbers() {
        }
    }
}
