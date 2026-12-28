package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * The dream book that fills itself in. Each entry is learnt by meeting the thing it is about: holding it, doing it, or reading a loose page.
 * A player learns silently; the book only speaks up when they carry it.
 */
public final class Sonnik {
    /** Every entry in the order the book shows them. */
    public static final List<String> ENTRIES = List.of("sonnik", "moth", "lantern", "drowser", "sand", "core", "headboard", "first_dream", "dreams", "vial",
        "body", "time", "long_night", "night_vial", "moon_nail", "keepsakes", "guard_muster", "guard_owl", "guard_hollow", "sleepless", "edge", "diary", "shade", "pillow", "hourglass", "alarm", "bell", "brew", "shrine",
        "wonders", "creature_sleep", "spindle", "mob_dreams", "fragments", "token",
        "guard_moonflower", "guard_spindle", "guard_door", "guard_rug", "guard_scarecrow", "guard_shadow", "guard_storyteller", "guard_star", "guard_flower",
        "thread", "moon_water", "interpreter", "essence", "mobile", "potions", "lulling", "nightmare", "seed", "fears", "fear_chase", "fear_darkness", "fear_doors", "fear_falling",
        "fear_silence", "fear_lateness", "fear_double", "fear_mire", "fear_familiar", "lucid", "gifts", "seepage", "stains", "healing", "bedside",
        "places", "omen", "window", "pets", "together", "diary_more", "villagers", "place_dreams", "great", "abode", "story",
        "sandman", "candles", "crypt_omen", "crypt", "altar", "terror", "midnight",
        "needle", "plane", "walker", "streams", "islands", "rifts", "onirite",
        "fireflies", "passersby", "whale", "wanderers", "hunt", "guide", "shop", "orders",
        "player_dreams", "guests", "shards", "catcher", "key", "sleep_thread", "gaze", "watched", "echoes", "compass", "watch_mirror", "guardian", "mail", "modes",
        "workbench", "building", "chalk", "monocle", "moon_lantern", "spool", "boots", "waypost", "raft", "rapids", "fishing", "twin_chest", "setting", "fastener", "globe",
        "forge", "sockets", "small_properties", "essence_properties", "big_properties",
        "backwater", "lighthouse", "shoal", "lost_trader", "reading_room", "mirror_lake",
        "starfall", "full_moon", "new_moon", "migration", "dream_storm", "gathering",
        "forgotten_dreams", "riddles", "garden", "pair_orders",
        "constellations", "companions", "uninvited", "dream_of_you", "invasion", "bottles", "double", "inner_dream", "eater_trail", "offerings", "nest", "eater", "eater_things", "weaver", "anchor", "source", "loom", "woven_island", "traps", "guardians", "trials", "alien_memory", "page_1", "page_2", "page_3", "page_4", "page_5", "page_6", "page_7", "page_8", "page_9", "page_10", "page_11", "page_12",
        "last_pier", "first_island",
        "hotel_door", "hotel_card", "hotel_lobby", "hotel_numbers", "hotel_landing", "hotel_out", "hotel_cloakroom", "hotel_guest_card", "hotel_tips", "hotel_tremble", "hotel_cozy",
        "hotel_bellhop", "hotel_cart", "hotel_paperer", "hotel_liftman", "hotel_cat",
        "hotel_room_long", "hotel_room_stairs", "hotel_room_two_doors", "hotel_room_behind", "hotel_room_dollhouse", "hotel_room_falling", "hotel_room_asleep", "hotel_room_party",
        "hotel_room_wrong_lift", "hotel_room_void", "hotel_room_thirteen", "hotel_curios",
        "hotel_bell", "hotel_sign", "hotel_robe", "hotel_plan_doors", "hotel_plan_walls", "hotel_plan_lights", "hotel_plan_furniture", "hotel_plan_service",
        "hotel_linen", "hotel_flood", "hotel_upside", "hotel_garden", "hotel_matron", "hotel_oversleeper", "hotel_neighbour", "hotel_room_breathing", "hotel_room_mirror", "hotel_room_downpour",
        "hotel_room_flip", "hotel_room_painting", "hotel_room_door_tree", "hotel_room_giant", "hotel_room_own", "hotel_through_door", "hotel_livery", "hotel_watering_can", "hotel_phone", "hotel_plan_lift",
        "hotel_night", "hotel_fears", "hotel_luggage", "hotel_yesterday", "hotel_yours", "hotel_hall", "hotel_echo", "hotel_manager", "hotel_room_one_lamp", "hotel_room_lights_out", "hotel_room_cases",
        "hotel_room_nested", "hotel_room_watchers", "hotel_room_two_times", "hotel_room_cords", "hotel_room_echo_hall", "hotel_room_misplaced", "hotel_room_selves", "hotel_luggage_cart", "hotel_strange_key",
        "hotel_watch",
        "own_key", "own_door", "own_room", "own_second", "wing_postcards", "wing_door", "wing_beyond", "wing_two", "wing_waltz", "wing_steps", "wing_clock", "wing_dark", "wing_feather", "wing_liar",
        "wing_gifts", "wing_staff", "wing_thirteen", "wing_tag", "wing_cat",
        "waking_coin", "waking_mornings", "waking_plain", "waking_day_off", "waking_yesterday", "waking_inside_out", "waking_nobody", "waking_eyes", "waking_table",
        "waking_oddities", "waking_checks", "waking_lucid", "waking_double", "waking_guard", "waking_errands", "waking_together", "waking_face",
        "deep_stream", "deep_ferry", "deep_bell", "deep_memory", "deep_photos", "deep_gifts", "deep_twilight", "deep_street", "deep_whales", "deep_anchors", "deep_silence", "deep_white", "deep_sleeper", "deep_insomnia", "deep_things", "deep_memories", "deep_names", "deep_dome", "deep_blocks",
        "bed_light", "bed_room", "bed_night", "bed_child", "bed_shoebox", "bed_badges", "bed_carpet", "bed_town", "bed_desk", "bed_finds", "bed_mending", "bed_flashlight", "bed_yoyo", "bed_slingshot",
        "bed_water_pistol", "bed_top", "bed_paper_plane", "bed_car", "bed_bear", "bed_squad", "bed_captain", "bed_fort", "bed_bricks", "bed_defence", "bed_crayons", "bed_album", "bed_friend",
        "bed_dust", "bed_sock_snake", "bed_broken", "bed_branch", "bed_travel_fort", "bed_door", "bed_doll_house", "bed_doll", "bed_seamstress", "bed_rapier", "bed_wardrobe", "bed_moth", "bed_hamster",
        "bed_grapple", "bed_sitter", "bed_hand", "bed_vial", "bed_below", "bed_bogey", "bed_bogey_after", "bed_star_lamp",
        "bed_others", "bed_others_pirates", "bed_others_space", "bed_others_castle", "bed_others_dinos", "bed_others_dacha", "bed_dread_height", "bed_dread_water", "bed_dread_storm", "bed_dread_silence",
        "bed_gift_pirates", "bed_gift_space", "bed_gift_castle", "bed_gift_dinos", "bed_gift_dacha", "bed_books", "bed_book_1", "bed_book_2", "bed_book_3", "bed_pages", "bed_stickers",
        "quiet_restless", "quiet_chair", "quiet_island", "quiet_sleep", "quiet_noise", "quiet_hands", "quiet_pillow", "quiet_light", "quiet_clock", "quiet_sleepless", "quiet_mosquito", "quiet_drop",
        "quiet_creak", "quiet_draught", "quiet_shadow", "quiet_thought", "quiet_alarm", "quiet_cat", "quiet_cockerel", "quiet_sleepers", "quiet_things", "quiet_candle", "quiet_egg", "quiet_garden",
        "quiet_chill", "quiet_moth", "quiet_snail", "quiet_pay", "quiet_watchman", "quiet_gear", "quiet_service", "quiet_thrower", "quiet_box", "quiet_watch_cat", "quiet_five", "quiet_logbook", "quiet_friend", "quiet_self", "quiet_golem", "quiet_plush", "quiet_warden", "quiet_heart", "quiet_forge", "quiet_sack", "quiet_thief", "quiet_cocoon", "quiet_magpie", "quiet_moon_moth", "quiet_stripes");
    /** The entries of the story of the First Dreamer: these are found where they lie and nowhere else, and a loose page never holds one. */
    public static final java.util.Set<String> STORY = java.util.Set.of("page_1", "page_2", "page_3", "page_4", "page_5", "page_6", "page_7", "page_8", "page_9",
        "page_10", "page_11", "page_12", "last_pier", "first_island");
    /** The entries of chapters apart, which are no part of the whole book, and which no loose page tells of before their own door has been found. */
    public static final java.util.function.Predicate<String> APART = e -> e.startsWith("hotel_") || e.startsWith("own_") || e.startsWith("wing_") || e.startsWith("waking_") || e.startsWith("deep_") || e.startsWith("bed_") || e.startsWith("quiet_");
    /** That the First Cockerel has been beaten: his chapter is open to whoever has only seen him. */
    private static final String COCKEREL_BEATEN = "quiet_cockerel_beaten";
    /** What is no chapter, though some words of one wait for it: the book tells of a parcel once it has been opened, and not of the one farther on; and of what is left of the Cockerel once he is beaten. */
    public static final List<String> PARTS = List.of("wing_gift_200", "wing_gift_300", "wing_gift_500", "wing_gift_1000", "quiet_cockerel_beaten");
    private static final Map<Item, String> BY_ITEM = new LinkedHashMap<>();

    private Sonnik() {
    }

    /** Whoever has this in their pockets has the chapter: for things that are made after this list is. */
    public static void tells(Item thing, String entry) {
        BY_ITEM.put(thing, entry);
    }

    public static void init() {
        BY_ITEM.put(ModItems.DREAM_POLLEN, "moth");
        BY_ITEM.put(ModItems.NIGHT_VIAL, "night_vial");
        for (Item flower : List.of(com.windykindy49.dreamrift.guard.night.NightGuards.BULB, com.windykindy49.dreamrift.guard.night.NightGuards.MOONFLOWER_ITEM)) {
            BY_ITEM.put(flower, "guard_moonflower");
        }
        BY_ITEM.put(com.windykindy49.dreamrift.guard.night.NightGuards.SPINDLE_ITEM, "guard_spindle");
        BY_ITEM.put(com.windykindy49.dreamrift.guard.shade.ShadeGuards.SHADOW_PIN, "guard_shadow");
        BY_ITEM.put(com.windykindy49.dreamrift.guard.shade.ShadeGuards.STORYTELLER_ITEM, "guard_storyteller");
        BY_ITEM.put(com.windykindy49.dreamrift.guard.kept.KeptThings.STAR, "guard_star");
        BY_ITEM.put(com.windykindy49.dreamrift.guard.kept.KeptThings.SPLINTER_ITEM, "guard_star");
        BY_ITEM.put(com.windykindy49.dreamrift.guard.kept.KeptThings.SEED, "guard_flower");
        BY_ITEM.put(com.windykindy49.dreamrift.guard.kept.KeptThings.NECTAR, "guard_flower");
        for (Item nail : List.of(ModItems.BAD_NAIL, ModItems.MIDNIGHT_NAIL, ModItems.EATER_NAIL, ModItems.SLEEPLESS_NAIL, ModItems.PIN_NAIL, ModItems.DOUBLE_NAIL, ModItems.THIRTEENTH_NAIL, ModItems.COCKEREL_NAIL)) {
            BY_ITEM.put(nail, "moon_nail");
        }
        BY_ITEM.put(com.windykindy49.dreamrift.guard.watch.Watch.STONE_OWL_ITEM, "guard_owl");
        BY_ITEM.put(com.windykindy49.dreamrift.guard.watch.Watch.WATCH_CANDLE, "guard_hollow");
        BY_ITEM.put(com.windykindy49.dreamrift.guard.strange.Strange.NOWHERE_DOOR_ITEM, "guard_door");
        BY_ITEM.put(com.windykindy49.dreamrift.guard.strange.Strange.HUNGRY_RUG_ITEM, "guard_rug");
        BY_ITEM.put(com.windykindy49.dreamrift.guard.strange.Strange.SCARECROW_ITEM, "guard_scarecrow");
        for (Item trophy : List.of(ModItems.TERROR_TROPHY, ModItems.EATER_TROPHY, ModItems.MANAGER_TROPHY, ModItems.BOGEY_TROPHY, ModItems.DOUBLE_TROPHY)) {
            BY_ITEM.put(trophy, "keepsakes");
        }
        BY_ITEM.put(ModItems.LETTER_BOTTLE, "bottles");
        BY_ITEM.put(ModItems.EATER_HEART, "eater_things");
        BY_ITEM.put(ModItems.DREAM_ANCHOR, "anchor");
        BY_ITEM.put(ModItems.DREAM_LOOM, "loom");
        BY_ITEM.put(ModItems.WOVEN_ISLAND, "woven_island");
        BY_ITEM.put(ModItems.DREAM_SNARE, "traps");
        BY_ITEM.put(ModItems.FALSE_FLOOR, "traps");
        BY_ITEM.put(ModItems.DREAM_LOOP, "traps");
        BY_ITEM.put(ModItems.GUARDIAN_POST, "guardians");
        BY_ITEM.put(ModItems.TRIAL_CHEST, "trials");
        BY_ITEM.put(ModItems.DREAM_FLASK, "trials");
        BY_ITEM.put(ModItems.SLEEPWALKER_MASK, "eater_things");
        BY_ITEM.put(ModItems.WEAVER_MANTLE, "eater_things");
        BY_ITEM.put(ModItems.EATER_FANG, "eater_things");
        BY_ITEM.put(ModItems.CAUGHT_MOTH, "moth");
        BY_ITEM.put(ModItems.MOTH_LANTERN, "lantern");
        BY_ITEM.put(ModItems.SLEEPY_SAND, "sand");
        BY_ITEM.put(ModItems.SLEEP_CORE, "core");
        BY_ITEM.put(ModItems.DREAMER_HEADBOARD, "headboard");
        BY_ITEM.put(ModItems.DREAM_VIAL, "vial");
        BY_ITEM.put(ModItems.TANGLED_THREAD, "sleepless");
        BY_ITEM.put(ModItems.TRAVEL_PILLOW, "pillow");
        BY_ITEM.put(ModItems.SLEEP_HOURGLASS, "hourglass");
        BY_ITEM.put(ModItems.ALARM_CLOCK, "alarm");
        BY_ITEM.put(ModItems.HAND_BELL, "bell");
        BY_ITEM.put(ModItems.INVIGORATING_BREW, "brew");
        BY_ITEM.put(ModItems.DREAM, "dreams");
        BY_ITEM.put(ModItems.STONE_BED, "shrine");
        BY_ITEM.put(ModItems.DREAM_SPINDLE, "spindle");
        BY_ITEM.put(ModItems.DREAM_FRAGMENT, "fragments");
        BY_ITEM.put(ModItems.VILLAGER_TOKEN, "token");
        BY_ITEM.put(ModItems.DREAM_THREAD, "thread");
        BY_ITEM.put(ModItems.SPINNING_WHEEL, "thread");
        BY_ITEM.put(ModItems.MOON_BASIN, "moon_water");
        BY_ITEM.put(ModItems.MOON_WATER, "moon_water");
        BY_ITEM.put(ModItems.INTERPRETER_TABLE, "interpreter");
        BY_ITEM.put(ModItems.DREAM_STILL, "essence");
        BY_ITEM.put(ModItems.DREAM_ESSENCE, "essence");
        BY_ITEM.put(ModItems.DREAM_MOBILE, "mobile");
        BY_ITEM.put(ModItems.POTION_PAGE, "potions");
        BY_ITEM.put(ModItems.LULLABY_FLUTE, "lulling");
        BY_ITEM.put(ModItems.SLEEPY_TEA, "lulling");
        BY_ITEM.put(ModItems.SLEEPY_DART, "lulling");
        BY_ITEM.put(ModItems.MUSIC_BOX, "lulling");
        BY_ITEM.put(ModItems.SLEEP_INCENSE, "lulling");
        BY_ITEM.put(ModItems.SLEEP_TRAP, "lulling");
        BY_ITEM.put(ModItems.NIGHTMARE_SEED, "seed");
        BY_ITEM.put(ModItems.NIGHT_LIGHT, "bedside");
        BY_ITEM.put(ModItems.NIGHT_CANDLE, "abode");
        BY_ITEM.put(ModItems.VILLAGER_KEEPSAKE, "villagers");
        BY_ITEM.put(ModItems.WIND_CHIMES, "bedside");
        BY_ITEM.put(ModItems.BED_LEASH, "bedside");
        BY_ITEM.put(ModItems.NIGHTMARE_SCRAP, "nightmare");
        BY_ITEM.put(ModItems.DREAMER_WORKBENCH, "workbench");
        BY_ITEM.put(ModItems.DREAMSTONE_PICKAXE, "workbench");
        BY_ITEM.put(ModItems.DREAMER_CHALK, "chalk");
        BY_ITEM.put(ModItems.INTERPRETER_MONOCLE, "monocle");
        BY_ITEM.put(ModItems.MOON_LANTERN, "moon_lantern");
        BY_ITEM.put(ModItems.MOON_SPOOL, "spool");
        BY_ITEM.put(ModItems.CLOUD_BOOTS, "boots");
        BY_ITEM.put(ModItems.WAYPOST, "waypost");
        BY_ITEM.put(ModItems.RAFT, "raft");
        BY_ITEM.put(ModItems.DREAMER_ROD, "fishing");
        BY_ITEM.put(ModItems.SLEEP_FISH, "fishing");
        BY_ITEM.put(ModItems.TWIN_CHEST, "twin_chest");
        BY_ITEM.put(ModItems.MEMORY_FASTENER, "fastener");
        BY_ITEM.put(ModItems.DREAM_GLOBE, "globe");
        BY_ITEM.put(ModItems.ONIRIC_FORGE, "forge");
        BY_ITEM.put(ModItems.SMALL_NOTCH, "sockets");
        BY_ITEM.put(ModItems.MOON_NOTCH, "sockets");
        BY_ITEM.put(ModItems.WEAVER_NOTCH, "sockets");
        BY_ITEM.put(ModItems.COMPANION_COLLAR, "companions");
        BY_ITEM.put(ModItems.UNFINISHED_NEEDLE, "needle");
        BY_ITEM.put(ModItems.RAW_ONIRITE, "onirite");
        BY_ITEM.put(ModItems.MATURE_ONIRITE, "onirite");
        BY_ITEM.put(ModItems.REINFORCED_ONIRITE, "onirite");
        BY_ITEM.put(ModItems.DREAMER_NEEDLE, "needle");
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof com.windykindy49.dreamrift.entity.ShadeEntity && source.getAttacker() instanceof ServerPlayerEntity killer) {
                learn(killer, "shade");
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 40 != 0) {
                return;
            }
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (player.getWorld().getBlockState(player.getBlockPos().down()).isOf(com.windykindy49.dreamrift.registry.ModBlocks.STONE_BED)
                    || player.getWorld().getBlockState(player.getBlockPos()).isOf(com.windykindy49.dreamrift.registry.ModBlocks.STONE_BED)) {
                    learn(player, "shrine");
                }
                if (!player.getWorld().getEntitiesByClass(com.windykindy49.dreamrift.entity.DrowserEntity.class, player.getBoundingBox().expand(8.0), e -> e.isAlive()).isEmpty()) {
                    learn(player, "drowser");
                }
                for (int i = 0; i < player.getInventory().size(); i++) {
                    ItemStack stack = player.getInventory().getStack(i);
                    String entry = stack.isEmpty() ? null : BY_ITEM.get(stack.getItem());
                    if (entry != null) {
                        learn(player, entry);
                    }
                }
                Dreamer d = DreamerState.peek(server, player.getUuid());
                if (d != null) {
                    ribbons(player, d.memory.getBoolean(CALLS));
                }
            }
        });
    }

    public static boolean knows(Dreamer d, String entry) {
        // a page of the story of the First Dreamer is in the book once it has been read
        if (entry.startsWith("page_")) {
            return d.known.contains("story." + entry.substring(5));
        }
        return d.known.contains("entry." + entry);
    }

    public static boolean learn(ServerPlayerEntity player, String entry) {
        Dreamer peek = DreamerState.peek(player.getServer(), player.getUuid());
        if (peek != null && knows(peek, entry)) {
            return false;
        }
        Dreamer d = DreamerState.of(player);
        d.known.add("entry." + entry);
        Deeds.learned(player, entry);
        com.windykindy49.dreamrift.bed.night.BedLearn.grant(player, entry);
        rustle(player);
        return true;
    }

    /** Something has been written under a chapter that was there already: it is as new to its reader as it was at first. */
    public static void call(ServerPlayerEntity player, String entry) {
        DreamerState.of(player).known.remove("read." + entry);
        rustle(player);
    }

    /** The book in the pocket has written something down by itself. Nothing is said of it: its pages rustle, and a ribbon hangs out of it until it is opened. */
    private static void rustle(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        d.memory.putBoolean(CALLS, true);
        long now = player.getServer().getTicks();
        if (carries(player) && Math.abs(now - RUSTLED.getOrDefault(player.getUuid(), -100L)) >= 40L) {
            RUSTLED.put(player.getUuid(), now);
            player.playSound(com.windykindy49.dreamrift.registry.ModSounds.PAGE_TURN, net.minecraft.sound.SoundCategory.PLAYERS, 0.45F, 1.25F);
        }
    }

    /** Learns one entry not yet known, as a loose page does; null when the book is already full. */
    public static String learnRandom(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        List<String> unknown = new ArrayList<>();
        for (String e : ENTRIES) {
            if (!knows(d, e) && !STORY.contains(e) && !APART.test(e)) {
                unknown.add(e);
            }
        }
        if (unknown.isEmpty()) {
            return null;
        }
        String entry = unknown.get(player.getRandom().nextInt(unknown.size()));
        d.known.add("entry." + entry);
        d.memory.putBoolean(CALLS, true);
        return entry;
    }

    /** How many chapters a reader may keep a ribbon in. */
    public static final int MARKS = 8;

    /** A chapter has been opened: it is new no longer. So is what has been added to it since another was opened: chapter+other. */
    public static void read(ServerPlayerEntity player, String chapter) {
        Dreamer d = DreamerState.of(player);
        if (chapter.matches("[a-z0-9_]{1,48}(\\+[a-z0-9_]{1,48})?") && d.known.size() < 9999) {
            d.known.add("read." + chapter);
        }
    }

    /** Something the book tells of is to be done: "guard/..." calls one of the reader's guards home. */
    public static void ask(ServerPlayerEntity player, String what) {
        if (what.startsWith("guard/")) {
            com.windykindy49.dreamrift.guard.Muster.ask(player, what.substring(6));
        }
    }

    /** A ribbon is laid in a chapter, or taken out of it. */
    public static void mark(ServerPlayerEntity player, String chapter) {
        if (!chapter.matches("[a-z0-9_]{1,48}")) {
            return;
        }
        Dreamer d = DreamerState.of(player);
        net.minecraft.nbt.NbtList marks = d.memory.getList("bookmarks", net.minecraft.nbt.NbtElement.STRING_TYPE);
        for (int i = 0; i < marks.size(); i++) {
            if (marks.getString(i).equals(chapter)) {
                marks.remove(i);
                d.memory.put("bookmarks", marks);
                return;
            }
        }
        if (marks.size() < MARKS) {
            marks.add(net.minecraft.nbt.NbtString.of(chapter));
            d.memory.put("bookmarks", marks);
        }
    }

    /** Whether a ribbon hangs out of a book: written on the book itself, so that its picture shows it. */
    public static final String RIBBON = "Ribbon";
    private static final String CALLS = "book_calls";
    private static final java.util.Map<java.util.UUID, Long> RUSTLED = new java.util.HashMap<>();

    private static void ribbons(ServerPlayerEntity player, boolean out) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(ModItems.SONNIK) && (stack.hasNbt() && stack.getNbt().getBoolean(RIBBON)) != out) {
                if (out) {
                    stack.getOrCreateNbt().putBoolean(RIBBON, true);
                } else {
                    stack.removeSubNbt(RIBBON);
                }
            }
        }
    }

    private static boolean carries(ServerPlayerEntity player) {
        return player.getInventory().containsAny(s -> s.isOf(ModItems.SONNIK));
    }

    public static void open(ServerPlayerEntity player) {
        open(player, "");
    }

    /** The book opens at this chapter, if its reader has it; at its first page, if no chapter is named. */
    public static void open(ServerPlayerEntity player, String at) {
        Dreamer d = DreamerState.of(player);
        d.memory.remove(CALLS);
        ribbons(player, false);
        Stars.sync(player);
        List<String> known = new ArrayList<>();
        for (String e : ENTRIES) {
            if (knows(d, e)) {
                known.add(e);
            }
        }
        for (String e : PARTS) {
            if (e.equals(COCKEREL_BEATEN) ? com.windykindy49.dreamrift.guard.Muster.Won.COCKEREL.by(d) : com.windykindy49.dreamrift.hotel.wing.Gifts.opened(d, e)) {
                known.add(e);
            }
        }
        java.util.Map<String, Text> notes = new java.util.HashMap<>();
        if (Wonders.count(d) > 0) {
            notes.put("wonders", Wonders.note(d));
        }
        if (d.count("rapids_best") > 0) {
            notes.put("rapids", Text.translatable("sonnik.dreamrift.rapids.note", com.windykindy49.dreamrift.plane.Rapids.clock(d.count("rapids_best")), d.count("rapids_runs")));
        }
        if (d.count("fish_caught") > 0) {
            notes.put("fishing", Text.translatable("sonnik.dreamrift.fishing.note", d.count("fish_caught")));
        }
        if (d.count("lighthouses_lit") > 0) {
            notes.put("lighthouse", Text.translatable("sonnik.dreamrift.lighthouse.note", d.count("lighthouses_lit")));
        }
        if (d.count("rooms_read") > 0) {
            notes.put("reading_room", Text.translatable("sonnik.dreamrift.reading_room.note", d.count("rooms_read")));
        }
        int lostThings = com.windykindy49.dreamrift.plane.PlanePlaces.lostOf(d).size();
        if (lostThings > 0) {
            notes.put("lost_trader", Text.translatable("sonnik.dreamrift.lost_trader.note", lostThings));
        }
        if (d.count("ruins_found") > 0) {
            notes.put("forgotten_dreams", Text.translatable("sonnik.dreamrift.forgotten_dreams.note", d.count("ruins_found")));
        }
        if (d.count("riddles_solved") > 0) {
            notes.put("riddles", Text.translatable("sonnik.dreamrift.riddles.note", d.count("riddles_solved")));
        }
        if (d.count("gardens_picked") > 0) {
            notes.put("migration", Text.translatable("sonnik.dreamrift.migration.note", d.count("gardens_picked")));
        }
        if (d.count("stars_earned") > 0) {
            notes.put("constellations", Text.translatable("sonnik.dreamrift.constellations.note", d.count("stars_earned"), Integer.bitCount(Stars.mask(d))));
        }
        Text night = PlayerDreams.lastNight(d);
        if (night != null) {
            notes.put("guests", night);
        }
        if (Companions.kind(d) >= 0) {
            notes.put("companions", Text.translatable("sonnik.dreamrift.companions.note", Companions.name(Companions.kind(d))));
        }
        if (d.count("uninvited_visits") > 0) {
            notes.put("uninvited", Text.translatable("sonnik.dreamrift.uninvited.note", d.count("uninvited_visits"),
                d.count("uninvited_caught") + d.count("uninvited_rung") + d.count("uninvited_woken"), Uninvited.stolen(d).size()));
        }
        if (knows(d, "invasion")) {
            notes.put("invasion", Text.translatable(Invasion.abroad(player.getServer()) ? "sonnik.dreamrift.invasion.note_abroad" : "sonnik.dreamrift.invasion.note",
                d.count("great_nightmares"), Invasion.unsolved(player.getServer()), Invasion.AT));
        }
        if (d.count("bottles_read") + d.count("bottles_sent") > 0) {
            notes.put("bottles", Text.translatable("sonnik.dreamrift.bottles.note", d.count("bottles_sent"), d.count("bottles_read"), d.count("letters_read")));
        }
        if (d.count(com.windykindy49.dreamrift.plane.Nest.WINS) > 0) {
            notes.put("eater", Text.translatable("sonnik.dreamrift.eater.note", d.count(com.windykindy49.dreamrift.plane.Nest.WINS)));
        }
        if (knows(d, "source")) {
            notes.put("source", com.windykindy49.dreamrift.plane.Source.note(player.getServer(), d));
        }
        if (com.windykindy49.dreamrift.plane.Anchor.at(d) != null) {
            net.minecraft.util.math.BlockPos anchor = com.windykindy49.dreamrift.plane.Anchor.at(d);
            notes.put("anchor", Text.translatable("sonnik.dreamrift.anchor.note", anchor.getX(), anchor.getZ(), d.count("anchor_sleeps")));
        }
        if (knows(d, "loom") || knows(d, "woven_island")) {
            notes.put("loom", Text.translatable("sonnik.dreamrift.loom.note", Loom.isles(d).size(), Loom.ISLES));
        }
        if (d.count("snares_sprung") + d.count("loops_turned") + d.count("floors_given") > 0) {
            notes.put("traps", Text.translatable("sonnik.dreamrift.traps.note", d.count("snares_sprung"), d.count("loops_turned"), d.count("floors_given")));
        }
        if (d.count("uninvited_seized") + d.count("guardian_blows") > 0) {
            notes.put("guardians", Text.translatable("sonnik.dreamrift.guardians.note", d.count("uninvited_seized"), d.count("guardian_blows")));
        }
        if (knows(d, "trials")) {
            notes.put("trials", Trials.note(player.getServer(), d, player.getUuid()));
        }
        if (knows(d, "offerings")) {
            java.util.List<String> owed = com.windykindy49.dreamrift.plane.Nest.owed(d);
            notes.put("offerings", com.windykindy49.dreamrift.plane.Nest.open(d) ? Text.translatable("sonnik.dreamrift.offerings.note_open")
                : Text.translatable("sonnik.dreamrift.offerings.note", 3 - owed.size()));
        }
        if (d.count("doubles_beaten") > 0) {
            notes.put("double", Text.translatable("sonnik.dreamrift.double.note", d.count("doubles_beaten")));
        }
        if (d.count("inner_dreams") > 0) {
            notes.put("inner_dream", Text.translatable("sonnik.dreamrift.inner_dream.note", d.count("inner_dreams")));
        }
        if (d.count("figures_met") > 0) {
            notes.put("dream_of_you", Text.translatable("sonnik.dreamrift.dream_of_you.note", d.count("figures_met")));
        }
        if (d.count("mazes_solved") > 0) {
            notes.put("alien_memory", Text.translatable("sonnik.dreamrift.alien_memory.note", d.count("mazes_solved")));
        }
        if (com.windykindy49.dreamrift.item.StoryPageItem.read(d) > 0) {
            notes.put("story", Text.translatable("sonnik.dreamrift.story.note", com.windykindy49.dreamrift.item.StoryPageItem.read(d), FirstDreamer.PAGES));
        }
        if (d.count("first_visits") > 0) {
            notes.put("first_island", Text.translatable("sonnik.dreamrift.first_island.note", d.count("first_visits")));
        }
        com.windykindy49.dreamrift.waking.WakingBook.notes(d, notes);
        com.windykindy49.dreamrift.hotel.Hotel.notes(d, notes);
        com.windykindy49.dreamrift.deep.Lost.notes(d, notes);
        if (knows(d, "guard_muster")) {
            notes.put("guard_muster", com.windykindy49.dreamrift.guard.Muster.roll(player));
        }
        List<String> read = new ArrayList<>();
        for (String k : d.known) {
            if (k.startsWith("read.")) {
                read.add(k.substring(5));
            }
        }
        List<String> marks = new ArrayList<>();
        for (net.minecraft.nbt.NbtElement e : d.memory.getList("bookmarks", net.minecraft.nbt.NbtElement.STRING_TYPE)) {
            marks.add(e.asString());
        }
        Net.sonnik(player, d.rank, d.fullSleeps, d.count("dreams_gathered"), known, notes, read, marks, at);
    }
}
