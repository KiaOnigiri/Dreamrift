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
    UNDEAD("undead", 30, () -> Worth.UNDEAD, Kind.SWORD, Kind.AXE, Kind.TRIDENT, Kind.BOW, Kind.CROSSBOW),
    CRAWLERS("crawlers", 25, () -> Worth.CRAWLERS, Kind.SWORD, Kind.AXE, Kind.TRIDENT, Kind.BOW, Kind.CROSSBOW),
    RAIDERS("raiders", 15, () -> Worth.RAIDERS, Kind.SWORD, Kind.AXE, Kind.TRIDENT, Kind.BOW, Kind.CROSSBOW),
    FUSE("creepers", 10, () -> 0, Kind.SWORD, Kind.AXE, Kind.TRIDENT),
    BRINK("brink", 5, () -> Worth.BRINK, Kind.SWORD, Kind.AXE, Kind.TRIDENT),
    FIRST("first", 80, () -> Worth.FIRST, Kind.SWORD, Kind.AXE, Kind.TRIDENT),
    CROWD("crowd", 20, () -> Worth.CROWD, Kind.SWORD, Kind.AXE, Kind.TRIDENT),
    NIGHT("night", 50, () -> Worth.NIGHT, Kind.SWORD, Kind.AXE, Kind.TRIDENT, Kind.BOW, Kind.CROSSBOW),
    NIGHTMARES("nightmares", 12, () -> Worth.NIGHTMARES, Kind.SWORD, Kind.AXE, Kind.TRIDENT, Kind.BOW, Kind.CROSSBOW),
    HERD("herd", 40, () -> 1, Kind.SWORD, Kind.AXE, Kind.BOW, Kind.CROSSBOW),
    // ---- at work
    GROVE("logs", 250, () -> Worth.GROVE, Kind.AXE),
    STUMP("stumps", 25, () -> 0, Kind.AXE),
    DEPTH("depth", 400, () -> Worth.DEPTH, Kind.PICKAXE),
    VEIN("ores", 80, () -> Worth.VEIN, Kind.PICKAXE),
    OBSIDIAN("obsidian", 20, () -> Worth.OBSIDIAN, Kind.PICKAXE),
    DARK("dark", 300, () -> Worth.DARK, Kind.PICKAXE, Kind.SHOVEL),
    LAVA("lava", 40, () -> Worth.LAVA, Kind.PICKAXE),
    SHORE("shore", 300, () -> Worth.SHORE, Kind.SHOVEL),
    PATH("paths", 40, () -> Worth.PATH, Kind.SHOVEL),
    HOARD("dug", 800, () -> Worth.HOARD, Kind.SHOVEL),
    HARVEST("harvest", 150, () -> 0, Kind.HOE),
    FIELD("tilled", 60, () -> 0, Kind.HOE),
    DOWNPOUR("soaked", 12, () -> 0, Kind.HOE),
    // ---- from afar
    MISSES("misses", 40, () -> 0, Kind.BOW, Kind.CROSSBOW),
    FAR("far", 15, () -> Worth.FAR, Kind.BOW, Kind.CROSSBOW),
    WINGS("wings", 12, () -> Worth.WINGS, Kind.BOW, Kind.CROSSBOW),
    HASTE("haste", 40, () -> Worth.HASTE, Kind.BOW, Kind.CROSSBOW),
    STORM("storm", 15, () -> Worth.STORM, Kind.TRIDENT),
    TIDE("tide", 15, () -> Worth.TIDE, Kind.TRIDENT),
    // ---- before one
    BLAST("blasts", 5, () -> 0, Kind.SHIELD),
    RICOCHET("arrows", 40, () -> Worth.RICOCHET, Kind.SHIELD),
    ANSWER("blows", 60, () -> Worth.ANSWER, Kind.SHIELD),
    HOLD("knocked", 4, () -> Worth.HOLD, Kind.SHIELD),
    // ---- on one
    GRUDGE("hurt", 80, () -> Worth.GRUDGE, Kind.HELMET, Kind.CHEST, Kind.LEGS, Kind.BOOTS),
    GAZE("gazes", 10, () -> 0, Kind.HELMET),
    WHISTLE("shot", 25, () -> Worth.WHISTLE, Kind.HELMET),
    BREATH("under", 600, () -> Worth.BREATH, Kind.HELMET),
    FEAR("saved", 4, () -> Worth.FEAR, Kind.CHEST),
    FIRE("burnt", 40, () -> 2, Kind.CHEST),
    POISON("poisoned", 40, () -> 2, Kind.CHEST),
    ROAD("walked", 8000, () -> Worth.ROAD, Kind.LEGS),
    LADDER("climbed", 300, () -> Worth.LADDER, Kind.LEGS),
    SADDLE("ridden", 4000, () -> Worth.SADDLE, Kind.LEGS),
    CURRENT("swum", 800, () -> Worth.CURRENT, Kind.LEGS),
    FALLS("fallen", 150, () -> Worth.FALLS + 3, Kind.BOOTS),
    SANDS("sands", 1500, () -> Worth.SANDS, Kind.BOOTS),
    ICE("ice", 800, () -> 0, Kind.BOOTS),
    EMBERS("embers", 15, () -> 0, Kind.BOOTS),
    WIND("flown", 10000, () -> 2, Kind.ELYTRA),
    WALL("crashes", 5, () -> Worth.WALL, Kind.ELYTRA),
    WINGBEAT("rockets", 30, () -> Worth.WINGBEAT, Kind.ELYTRA),
    // ---- for what the mod has
    MOON("moonlit", 25, () -> 2, Kind.ROD),
    RAIN("rained", 15, () -> Worth.RAIN, Kind.ROD),
    JUNK("junk", 8, () -> 0, Kind.ROD),
    HAND("used", 40, () -> 2, Kind.DEVICE),
    REST("used", 30, () -> Worth.REST, Kind.DEVICE),
    // ---- for any
    HOME("home", 8, () -> Worth.HOME, Kind.values()),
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

    /** The name a thing has that has lived through this most. */
    public Text named() {
        return Text.translatable("name.dreamrift.deep." + this.id());
    }

    /** What it does, with its number. */
    public Text tells() {
        return Text.translatable("memory.dreamrift.deep." + this.id() + ".tip", this.number.getAsInt());
    }

    /** What of its life it comes of, and how much there is of that. */
    public Text comes(int count) {
        return Text.translatable("memory.dreamrift.deep.count." + this.counts, count);
    }
}
