package com.windykindy49.dreamrift.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.windykindy49.dreamrift.Dreamrift;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;

/**
 * How open the dreams of players are to one another. One setting chooses among three ways for a server to live: peaceful, neighbourly
 * and war, and war is how it stands unless someone says otherwise, on a server and alone. Each line of the table can also be set by
 * itself for those who want a mixture. The dreams of creatures and villagers, the plane, the dungeons and the bosses are the same in
 * every way. A player who has never slept under a headboard is closed to everyone whatever is set here.
 *
 * It is kept in config/dreamrift.json and read when the server starts; an operator changes the way with /dreamrift mode.
 */
public final class Rules {
    public enum Mode {
        PEACEFUL, NEIGHBOURLY, WAR
    }

    /** The lines of the table. Each has a value for each of the three ways. */
    public enum Row {
        /** Into a player's dream: "key" only with their key, "open" freely unless the rift is sealed. */
        ENTER("key", "open", "open"),
        /** Looking into the waking world through a player's eyes: "key" or "open". */
        LOOK("key", "open", "open"),
        /** Which shards of memory a guest may take: "none", "harmless" (whom they killed, where they died), "all". */
        SHARDS("none", "harmless", "all"),
        /** Whether a seed of nightmare takes in a player's dream. */
        SEED("false", "true", "true"),
        /** Putting players to sleep: "no", "shielded" (the first five seconds the sleeper cannot be hurt), "yes". */
        SLEEP("no", "shielded", "yes"),
        /** Whether a guest can empty the twin of a chest in a dream. */
        CHEST("false", "false", "true"),
        /** How strong the properties of the forge are against players: a number from 0 to 1. */
        FORGE("0", "0.5", "1"),
        /** What the host learns in the morning: "nothing", "guest" (that there was a guest and what was taken), "taken" (only that something was taken). */
        NOTICE("nothing", "guest", "taken"),
        /** The night guests the game leads: "off", "harmless", "all". */
        GUESTS("off", "harmless", "all");

        private final String[] byMode;

        Row(String peaceful, String neighbourly, String war) {
            this.byMode = new String[]{peaceful, neighbourly, war};
        }
    }

    private static Mode mode = Mode.WAR;
    /** Whether the night may be slept through in beds while somebody is dreaming: as the game has it, or never. */
    public static boolean nightSkipWhileDreaming = true;
    /** The worlds whose sleepers have rifts on the plane. */
    public static final java.util.Set<String> MIRRORED = new java.util.LinkedHashSet<>(java.util.List.of("minecraft:overworld"));
    /** Where a mod that guards land is there: whether a memory of a chest on guarded land is kept from one who may not open it, and whether a look into the waking world is. */
    public static boolean claimsHideChests = true, claimsStopGaze = true;

    /**
     * Whether the game's own question "worlds using experimental settings are not supported" is passed over when a world is made or opened
     * alone. The game asks it of every world that has a dimension of a mod's, each time the world is opened; a world with this mod always has.
     */
    public static boolean hideWorldWarning = true;
    /** Whether the hotel "The Thirteenth Hour" stands in dreams at all, and whether it is asked to frighten its guests less: no voices, no more than half the fright. */
    public static boolean hotel = true, hotelGentle;
    /** Whether a guest of the hotel may have a number of their own, behind doors of the waking world. */
    public static boolean ownRooms = true;

    /** Whether the plane shows the sleepers of this world. */
    public static boolean mirrors(String world) {
        return MIRRORED.contains(world);
    }
    private static final Map<Row, String> OWN = new LinkedHashMap<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Rules() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("dreamrift.json");
    }

    public static void init() {
        load();
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> {
            var root = CommandManager.literal("dreamrift").requires(s -> s.hasPermissionLevel(2));
            var set = CommandManager.literal("mode").executes(c -> {
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.mode.is", Text.translatable("command.dreamrift.mode." + mode.name().toLowerCase(Locale.ROOT))), false);
                return 1;
            });
            for (Mode m : Mode.values()) {
                set.then(CommandManager.literal(m.name().toLowerCase(Locale.ROOT)).executes(c -> {
                    mode = m;
                    OWN.clear();
                    save();
                    c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.mode.set", Text.translatable("command.dreamrift.mode." + m.name().toLowerCase(Locale.ROOT))), true);
                    return 1;
                }));
            }
            var invasion = CommandManager.literal("invasion").executes(c -> {
                c.getSource().sendFeedback(() -> Text.translatable(Invasion.enabled ? "command.dreamrift.invasion.on" : "command.dreamrift.invasion.off"), false);
                return 1;
            }).then(CommandManager.literal("on").executes(c -> {
                Invasion.enabled = true;
                save();
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.invasion.on"), true);
                return 1;
            })).then(CommandManager.literal("off").executes(c -> {
                Invasion.enabled = false;
                Invasion.call_off(c.getSource().getServer());
                save();
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.invasion.off"), true);
                return 1;
            }));
            var seepage = CommandManager.literal("seepage").executes(c -> {
                c.getSource().sendFeedback(() -> Text.translatable(Seepage.enabled ? "command.dreamrift.seepage.on" : "command.dreamrift.seepage.off"), false);
                return 1;
            }).then(CommandManager.literal("on").executes(c -> {
                Seepage.enabled = true;
                save();
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.seepage.on"), true);
                return 1;
            })).then(CommandManager.literal("off").executes(c -> {
                Seepage.enabled = false;
                save();
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.seepage.off"), true);
                return 1;
            }));
            var numbers = CommandManager.literal("numbers").executes(c -> {
                java.util.Map<String, Double> changed = Numbers.changed();
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.numbers.count", Numbers.all().size(), changed.size()), false);
                changed.forEach((key, value) -> c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.numbers.line", key, trim(value), trim(Numbers.get(key).made)), false));
                return 1;
            }).then(CommandManager.literal("reload").executes(c -> {
                Numbers.load();
                Numbers.fitAll(c.getSource().getServer());
                for (net.minecraft.server.network.ServerPlayerEntity player : c.getSource().getServer().getPlayerManager().getPlayerList()) {
                    com.windykindy49.dreamrift.net.Net.numbers(player);
                }
                c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.numbers.reloaded", Numbers.all().size(), Numbers.changed().size()), true);
                return 1;
            }));
            var house = CommandManager.literal("hotel").executes(c -> {
                c.getSource().sendFeedback(() -> Text.translatable(!hotel ? "command.dreamrift.hotel.off" : hotelGentle ? "command.dreamrift.hotel.gentle" : "command.dreamrift.hotel.on"), false);
                c.getSource().sendFeedback(com.windykindy49.dreamrift.hotel.Hotel::report, false);
                return 1;
            });
            for (String how : new String[]{"on", "gentle", "off"}) {
                house.then(CommandManager.literal(how).executes(c -> {
                    hotel = !how.equals("off");
                    hotelGentle = how.equals("gentle");
                    save();
                    c.getSource().sendFeedback(() -> Text.translatable("command.dreamrift.hotel." + how), true);
                    return 1;
                }));
            }
            dispatcher.register(root.then(set).then(invasion).then(seepage).then(numbers).then(house));
        });
    }

    private static String trim(double v) {
        return v == Math.rint(v) ? Long.toString(Math.round(v)) : Double.toString(v);
    }

    public static Mode mode() {
        return mode;
    }

    /** For checks, and for /dreamrift mode: sets the way and forgets any lines set by themselves. */
    public static void set(Mode m) {
        mode = m;
        OWN.clear();
    }

    /** Sets one line by itself, whatever the way; null puts it back to what the way says. */
    public static void set(Row row, String value) {
        if (value == null) {
            OWN.remove(row);
        } else {
            OWN.put(row, value);
        }
    }

    public static String get(Row row) {
        String own = OWN.get(row);
        return own != null ? own : row.byMode[mode.ordinal()];
    }

    public static boolean is(Row row, String value) {
        return get(row).equals(value);
    }

    public static boolean yes(Row row) {
        return get(row).equals("true");
    }

    public static double number(Row row) {
        try {
            return Double.parseDouble(get(row));
        } catch (NumberFormatException e) {
            return 1.0;
        }
    }

    public static void load() {
        Path file = file();
        if (!Files.exists(file)) {
            save();
            return;
        }
        try (Reader in = Files.newBufferedReader(file)) {
            JsonObject json = GSON.fromJson(in, JsonObject.class);
            if (json != null && json.has("mode")) {
                mode = Mode.valueOf(json.get("mode").getAsString().toUpperCase(Locale.ROOT));
            }
            Invasion.enabled = json == null || !json.has("invasion") || json.get("invasion").getAsBoolean();
            Seepage.enabled = json == null || !json.has("seepage") || json.get("seepage").getAsBoolean();
            Wonders.on = json == null || !json.has("wonders") || json.get("wonders").getAsBoolean();
            boolean whole = json != null && json.has("night_skip") && json.has("mirrored_worlds") && json.has("claims_hide_chests") && json.has("claims_stop_gaze") && json.has("seepage") && json.has("wonders") && json.has("world_warning") && json.has("hotel") && json.has("own_rooms") && json.has("false_awakening") && json.has("deep_sleep") && json.has("under_the_bed") && json.has("quiet_hours");
            String house = json == null || !json.has("hotel") ? "on" : json.get("hotel").getAsString().toLowerCase(Locale.ROOT);
            hotel = !house.equals("off");
            hotelGentle = house.equals("gentle");
            ownRooms = json == null || !json.has("own_rooms") || json.get("own_rooms").getAsBoolean();
            nightSkipWhileDreaming = json == null || !json.has("night_skip") || !json.get("night_skip").getAsString().equalsIgnoreCase("never");
            if (json != null && json.has("mirrored_worlds") && json.get("mirrored_worlds").isJsonArray()) {
                MIRRORED.clear();
                json.getAsJsonArray("mirrored_worlds").forEach(e -> MIRRORED.add(e.getAsString()));
            }
            claimsHideChests = json == null || !json.has("claims_hide_chests") || json.get("claims_hide_chests").getAsBoolean();
            claimsStopGaze = json == null || !json.has("claims_stop_gaze") || json.get("claims_stop_gaze").getAsBoolean();
            com.windykindy49.dreamrift.waking.Waking.ON = json == null || !json.has("false_awakening") || json.get("false_awakening").getAsBoolean() ? 1 : 0;
            com.windykindy49.dreamrift.quiet.Quiet.ON = json == null || !json.has("quiet_hours") || json.get("quiet_hours").getAsBoolean() ? 1 : 0;
            com.windykindy49.dreamrift.deep.DeepConfig.chapter = json == null || !json.has("deep_sleep") || json.get("deep_sleep").getAsBoolean();
            com.windykindy49.dreamrift.bed.Bed.OPEN = json == null || !json.has("under_the_bed") || json.get("under_the_bed").getAsBoolean() ? 1 : 0;
            hideWorldWarning = json == null || !json.has("world_warning") || !json.get("world_warning").getAsString().equalsIgnoreCase("show");
            OWN.clear();
            if (json != null && json.has("rows")) {
                JsonObject rows = json.getAsJsonObject("rows");
                for (Row row : Row.values()) {
                    String key = row.name().toLowerCase(Locale.ROOT);
                    if (rows.has(key) && !rows.get(key).isJsonNull() && !rows.get(key).getAsString().isEmpty()) {
                        OWN.put(row, rows.get(key).getAsString());
                    }
                }
            }
            if (!whole) {
                // a file written before these lines were there is given them, with what they stand at
                save();
            }
        } catch (Exception e) {
            Dreamrift.LOG.warn("config/dreamrift.json could not be read; the way of the server stays war", e);
            mode = Mode.WAR;
            OWN.clear();
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("_about", "mode: peaceful, neighbourly or war. rows: any line of the table set by itself; leave a line empty to take it from the mode.");
        json.addProperty("mode", mode.name().toLowerCase(Locale.ROOT));
        json.addProperty("_about_invasion", "invasion: whether unsolved nightmares gather into a Great Nightmare that walks the plane.");
        json.addProperty("invasion", Invasion.enabled);
        json.addProperty("_about_seepage", "seepage: whether dreams leave a trace about the headboard they are slept by (moths, sleep grass, the window, the dark stains).");
        json.addProperty("seepage", Seepage.enabled);
        json.addProperty("_about_wonders", "wonders: whether a quiet dream has something in it that no waking place has (a giant far off, a door without a wall, rain that falls upwards).");
        json.addProperty("wonders", Wonders.on);
        json.addProperty("_about_hotel", "hotel: whether the hotel 'The Thirteenth Hour' stands in dreams: on, gentle (no voices, half the fright) or off.");
        json.addProperty("hotel", !hotel ? "off" : hotelGentle ? "gentle" : "on");
        json.addProperty("_about_own_rooms", "own_rooms: whether a guest who has reached the end of the hotel can have a number of their own behind the doors of their house. false: keys do not turn, and whoever is inside is put out; what stands in the rooms is kept.");
        json.addProperty("own_rooms", ownRooms);
        json.addProperty("_about_false_awakening", "false_awakening: whether the side chapter of false awakenings is enabled. false: no coin after the Night Terror, no Double on the plane or in the fight with the Eater of Dreams, no missing dreams, no rewards.");
        json.addProperty("false_awakening", com.windykindy49.dreamrift.waking.Waking.ON != 0);
        json.addProperty("_about_deep_sleep", "deep_sleep: whether the side chapter of deep sleep is enabled. false: no stream of the plane runs down to the pier.");
        json.addProperty("deep_sleep", com.windykindy49.dreamrift.deep.DeepConfig.chapter);
        json.addProperty("_about_under_the_bed", "under_the_bed: whether the side chapter under the bed is enabled. false: no light comes from under any bed.");
        json.addProperty("under_the_bed", com.windykindy49.dreamrift.bed.Bed.OPEN != 0);
        json.addProperty("_about_quiet_hours", "quiet_hours: whether the side chapter of the quiet hour is enabled. false: nobody nods off on a watchman's chair.");
        json.addProperty("quiet_hours", com.windykindy49.dreamrift.quiet.Quiet.ON != 0);
        JsonObject rows = new JsonObject();
        for (Row row : Row.values()) {
            rows.addProperty(row.name().toLowerCase(Locale.ROOT), OWN.getOrDefault(row, ""));
        }
        json.add("rows", rows);
        JsonObject values = new JsonObject();
        for (Row row : Row.values()) {
            values.addProperty(row.name().toLowerCase(Locale.ROOT), String.join(" | ", row.byMode));
        }
        json.add("_values_peaceful_neighbourly_war", values);
        json.addProperty("_about_night_skip", "night_skip: vanilla (those in beds sleep the night away as the game has it) or never (not while anybody is dreaming).");
        json.addProperty("night_skip", nightSkipWhileDreaming ? "vanilla" : "never");
        json.addProperty("_about_mirrored_worlds", "mirrored_worlds: the worlds whose sleepers have rifts on the plane.");
        com.google.gson.JsonArray worlds = new com.google.gson.JsonArray();
        MIRRORED.forEach(worlds::add);
        json.add("mirrored_worlds", worlds);
        json.addProperty("_about_claims", "with a mod that guards land (through the common protection API): a memory of a chest on guarded land is not given to one who may not open it; a look into the waking world does not pass onto such land.");
        json.addProperty("claims_hide_chests", claimsHideChests);
        json.addProperty("claims_stop_gaze", claimsStopGaze);
        json.addProperty("_about_world_warning", "world_warning: hide (a world is made and opened without the game's question about experimental settings, which it asks because of the mod's dimensions) or show (the game asks as it would). Read by the game one plays on, not by a server.");
        json.addProperty("world_warning", hideWorldWarning ? "hide" : "show");
        try {
            Files.createDirectories(file().getParent());
            try (Writer out = Files.newBufferedWriter(file())) {
                GSON.toJson(json, out);
            }
        } catch (Exception e) {
            Dreamrift.LOG.warn("config/dreamrift.json could not be written", e);
        }
    }
}
