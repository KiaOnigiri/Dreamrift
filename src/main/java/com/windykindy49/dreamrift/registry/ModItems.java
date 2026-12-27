package com.windykindy49.dreamrift.registry;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.item.SimpleItems;
import com.windykindy49.dreamrift.item.SleepItems;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

public final class ModItems {
    private static final List<Item> ALL = new ArrayList<>();

    public static final Item DREAM = add("dream", new Item(new FabricItemSettings()));
    public static final Item DREAM_POLLEN = add("dream_pollen", new Item(new FabricItemSettings()));
    public static final Item SLEEP_CORE = add("sleep_core", new Item(new FabricItemSettings().rarity(Rarity.UNCOMMON)));
    public static final Item TANGLED_THREAD = add("tangled_thread", new Item(new FabricItemSettings()));
    public static final Item SLEEPY_SAND = add("sleepy_sand", new SimpleItems.SleepySand(new FabricItemSettings().maxCount(16)));
    public static final Item DREAM_VIAL = add("dream_vial", new DreamVialItem(new FabricItemSettings().maxCount(1)));
    public static final Item TRAVEL_PILLOW = add("travel_pillow", new SimpleItems.TravelPillow(new FabricItemSettings().maxDamage(32)));
    public static final Item SONNIK = add("sonnik", new SimpleItems.SonnikBook(new FabricItemSettings().maxCount(1)));
    public static final Item SONNIK_PAGE = add("sonnik_page", new SimpleItems.SonnikPage(new FabricItemSettings()));
    public static final Item MOTH_NET = add("moth_net", new SimpleItems.MothNet(new FabricItemSettings().maxDamage(32)));
    public static final Item CAUGHT_MOTH = add("caught_moth", new SimpleItems.CaughtMoth(new FabricItemSettings().maxCount(16)));
    public static final Item HAND_BELL = add("hand_bell", new SimpleItems.HandBell(new FabricItemSettings().maxCount(1)));
    public static final Item INVIGORATING_BREW = add("invigorating_brew", new SimpleItems.Brew(new FabricItemSettings().maxCount(16)));

    public static final Item DREAM_SPINDLE = add("dream_spindle", new SimpleItems.Spindle(new FabricItemSettings().maxDamage(64)));
    public static final Item DREAM_FRAGMENT = add("dream_fragment", new com.windykindy49.dreamrift.item.DreamFragmentItem(new FabricItemSettings().maxCount(16)));
    public static final Item VILLAGER_TOKEN = add("villager_token", new SimpleItems.VillagerToken(new FabricItemSettings().maxCount(16)));

    public static final Item DREAM_THREAD = add("dream_thread", new Item(new FabricItemSettings()));
    public static final Item MOON_WATER = add("moon_water", new SleepItems.MoonWater(new FabricItemSettings().maxCount(16)));
    public static final Item DREAM_ESSENCE = add("dream_essence", new DreamEssenceItem(new FabricItemSettings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item NIGHTMARE_SCRAP = add("nightmare_scrap", new Item(new FabricItemSettings().maxCount(16)));
    public static final Item NIGHTMARE_SEED = add("nightmare_seed", new SleepItems.NightmareSeed(new FabricItemSettings().maxCount(16)));
    public static final Item POTION_PAGE = add("potion_page", new SleepItems.PotionPage(new FabricItemSettings()));
    public static final Item LULLABY_FLUTE = add("lullaby_flute", new SleepItems.LullabyFlute(new FabricItemSettings().maxDamage(64)));
    public static final Item SLEEPY_TEA = add("sleepy_tea", new SleepItems.SleepyTea(new FabricItemSettings().maxCount(16)));
    public static final Item SLEEPY_DART = add("sleepy_dart", new SleepItems.SleepyDart(new FabricItemSettings()));

    /** The blade a nightmare puts into the dreamer's hand. It exists only while that nightmare lasts. */
    public static final Item NIGHTMARE_BLADE = add("nightmare_blade", new net.minecraft.item.SwordItem(net.minecraft.item.ToolMaterials.IRON, 3, -2.4F, new FabricItemSettings().maxCount(1)));

    public static final Item DREAMER_HEADBOARD = block("dreamer_headboard", ModBlocks.DREAMER_HEADBOARD);
    public static final Item MOTH_LANTERN = block("moth_lantern", ModBlocks.MOTH_LANTERN);
    public static final Item SLEEP_HOURGLASS = block("sleep_hourglass", ModBlocks.SLEEP_HOURGLASS);
    public static final Item ALARM_CLOCK = block("alarm_clock", ModBlocks.ALARM_CLOCK);
    public static final Item STONE_BED = block("stone_bed", ModBlocks.STONE_BED);
    public static final Item DREAMSTONE = block("dreamstone", ModBlocks.DREAMSTONE);
    public static final Item CLOUD_WOOL = block("cloud_wool", ModBlocks.CLOUD_WOOL);
    public static final Item DREAM_GLAZE = block("dream_glaze", ModBlocks.DREAM_GLAZE);
    public static final Item DREAM_LODE = block("dream_lode", ModBlocks.DREAM_LODE);

    public static final Item SPINNING_WHEEL = block("spinning_wheel", ModBlocks.SPINNING_WHEEL);
    public static final Item MOON_BASIN = block("moon_basin", ModBlocks.MOON_BASIN);
    public static final Item INTERPRETER_TABLE = block("interpreter_table", ModBlocks.INTERPRETER_TABLE);
    public static final Item DREAM_STILL = block("dream_still", ModBlocks.DREAM_STILL);
    public static final Item DREAM_MOBILE = block("dream_mobile", ModBlocks.DREAM_MOBILE);
    public static final Item SLEEP_INCENSE = block("sleep_incense", ModBlocks.SLEEP_INCENSE);
    public static final Item SLEEP_TRAP = block("sleep_trap", ModBlocks.SLEEP_TRAP);
    public static final Item MUSIC_BOX = block("music_box", ModBlocks.MUSIC_BOX);
    public static final Item NIGHT_LIGHT = block("night_light", ModBlocks.NIGHT_LIGHT);
    public static final Item WIND_CHIMES = block("wind_chimes", ModBlocks.WIND_CHIMES);
    public static final Item BED_LEASH = block("bed_leash", ModBlocks.BED_LEASH);
    public static final Item SLEEP_GRASS = block("sleep_grass", ModBlocks.SLEEP_GRASS);

    public static final Item STORY_PAGE = add("story_page", new com.windykindy49.dreamrift.item.StoryPageItem(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item VILLAGER_KEEPSAKE = add("villager_keepsake", new Item(new FabricItemSettings().maxCount(1)));
    public static final Item NIGHT_CANDLE = block("night_candle", ModBlocks.NIGHT_CANDLE);

    public static final Item DREAM_MOTH_SPAWN_EGG = add("dream_moth_spawn_egg", new SpawnEggItem(ModEntities.DREAM_MOTH, 0xE9D8A6, 0x8C6BD1, new FabricItemSettings()));
    public static final Item DROWSER_SPAWN_EGG = add("drowser_spawn_egg", new SpawnEggItem(ModEntities.DROWSER, 0xD9CFA8, 0x6E63A8, new FabricItemSettings()));
    public static final Item SLEEPLESS_SPAWN_EGG = add("sleepless_spawn_egg", new SpawnEggItem(ModEntities.SLEEPLESS, 0x1B1A2B, 0xF2C94C, new FabricItemSettings()));

    public static final Item SLEEPWALKER_SPAWN_EGG = add("sleepwalker_spawn_egg", new SpawnEggItem(ModEntities.SLEEPWALKER, 0x4A3F5E, 0xC9B98A, new FabricItemSettings()));

    public static final Item NIGHTMARE_STING = add("nightmare_sting", new Item(new FabricItemSettings().rarity(net.minecraft.util.Rarity.RARE)));
    public static final Item NIGHTMARE_TROPHY = add("nightmare_trophy", new Item(new FabricItemSettings().rarity(net.minecraft.util.Rarity.UNCOMMON)));
    public static final Item CRYPT_KEY = add("crypt_key", new Item(new FabricItemSettings().maxCount(1)));
    public static final Item MIDNIGHT_CLOAK = add("midnight_cloak", new com.windykindy49.dreamrift.item.MidnightItems.Cloak(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC)));
    public static final Item VIGIL_LANTERN = add("vigil_lantern", new com.windykindy49.dreamrift.item.MidnightItems.Lantern(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC)));
    public static final Item NIGHTMARE_DAGGER = add("nightmare_dagger", new com.windykindy49.dreamrift.item.MidnightItems.Dagger(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC)));
    public static final Item GNAWED_DREAMSTONE = block("gnawed_dreamstone", ModBlocks.GNAWED_DREAMSTONE);
    public static final Item NEST_WATTLE = block("nest_wattle", ModBlocks.NEST_WATTLE);
    public static final Item NEST_TWIGS = block("nest_twigs", ModBlocks.NEST_TWIGS);
    public static final Item MATTED_DREAM = block("matted_dream", ModBlocks.MATTED_DREAM);
    public static final Item NEST_FANG = block("nest_fang", ModBlocks.NEST_FANG);
    public static final Item OFFERING_BOWL = block("offering_bowl", ModBlocks.OFFERING_BOWL);
    public static final Item EATER_HEART = add("eater_heart", new com.windykindy49.dreamrift.item.EaterItems.Heart(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC)));
    public static final Item SLEEPWALKER_MASK = add("sleepwalker_mask", new com.windykindy49.dreamrift.item.EaterItems.Mask(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC)));
    public static final Item WEAVER_MANTLE = add("weaver_mantle", new com.windykindy49.dreamrift.item.EaterItems.Mantle(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC)));
    public static final Item EATER_FANG = add("eater_fang", new com.windykindy49.dreamrift.item.EaterItems.Fang(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC)));
    public static final Item EATER_TROPHY = add("eater_trophy", new com.windykindy49.dreamrift.item.MidnightItems.Trophy(ModBlocks.EATER_TROPHY, new FabricItemSettings().rarity(net.minecraft.util.Rarity.RARE), "dreamrift:dream_eater"));
    public static final Item TERROR_TROPHY = add("terror_trophy", new com.windykindy49.dreamrift.item.MidnightItems.Trophy(ModBlocks.TERROR_TROPHY, new FabricItemSettings().rarity(net.minecraft.util.Rarity.RARE)));
    public static final Item MANAGER_TROPHY = add("manager_trophy", new com.windykindy49.dreamrift.item.MidnightItems.Trophy(ModBlocks.MANAGER_TROPHY, new FabricItemSettings().rarity(net.minecraft.util.Rarity.RARE), "dreamrift:hotel_manager"));
    public static final Item BOGEY_TROPHY = add("bogey_trophy", new com.windykindy49.dreamrift.item.MidnightItems.Trophy(ModBlocks.BOGEY_TROPHY, new FabricItemSettings().rarity(net.minecraft.util.Rarity.RARE), "dreamrift:bed_bogey"));
    public static final Item DOUBLE_TROPHY = add("double_trophy", new com.windykindy49.dreamrift.item.MidnightItems.Trophy(ModBlocks.DOUBLE_TROPHY, new FabricItemSettings().rarity(net.minecraft.util.Rarity.RARE), "dreamrift:waking_double"));
    public static final Item CRYPT_SEAL = block("crypt_seal", ModBlocks.CRYPT_SEAL);
    public static final Item VIGIL_BRAZIER = block("vigil_brazier", ModBlocks.VIGIL_BRAZIER);
    public static final Item BLACK_ALTAR = block("black_altar", ModBlocks.BLACK_ALTAR);
    public static final Item SANDMAN_SPAWN_EGG = add("sandman_spawn_egg", new SpawnEggItem(ModEntities.SANDMAN, 0x3B3566, 0xE8D49A, new FabricItemSettings()));
    public static final Item CRYPT_GUARD_SPAWN_EGG = add("crypt_guard_spawn_egg", new SpawnEggItem(ModEntities.CRYPT_GUARD, 0x1C1C24, 0x7E7A92, new FabricItemSettings()));
    public static final Item NIGHT_TERROR_SPAWN_EGG = add("night_terror_spawn_egg", new SpawnEggItem(ModEntities.NIGHT_TERROR, 0x0B0812, 0xB3122A, new FabricItemSettings()));

    public static final Item SLEEP_LOG = block("sleep_log", ModBlocks.SLEEP_LOG);
    public static final Item SLEEP_PLANKS = block("sleep_planks", ModBlocks.SLEEP_PLANKS);
    public static final Item DREAM_CATCHER = add("dream_catcher", new BlockItem(ModBlocks.DREAM_CATCHER, new FabricItemSettings()));
    public static final Item RAG_GUARDIAN = add("rag_guardian", new BlockItem(ModBlocks.RAG_GUARDIAN, new FabricItemSettings()));
    public static final Item WATCH_MIRROR = add("watch_mirror", new BlockItem(ModBlocks.WATCH_MIRROR, new FabricItemSettings()));
    public static final Item DREAM_MAIL = add("dream_mail", new BlockItem(ModBlocks.DREAM_MAIL, new FabricItemSettings()));
    public static final Item DREAM_KEY = add("dream_key", new com.windykindy49.dreamrift.item.DreamItems.Key(new FabricItemSettings().maxCount(16)));
    public static final Item DREAMER_AMULET = add("dreamer_amulet", new Item(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.UNCOMMON)));
    public static final Item SLEEP_THREAD = add("sleep_thread", new com.windykindy49.dreamrift.item.DreamItems.SleepThread(new FabricItemSettings().maxCount(16)));
    public static final Item VIEWING_MIRROR = add("viewing_mirror", new com.windykindy49.dreamrift.item.DreamItems.ViewingMirror(new FabricItemSettings().maxCount(1)));
    public static final Item MOON_COMPASS = add("moon_compass", new com.windykindy49.dreamrift.item.DreamItems.MoonCompass(new FabricItemSettings().maxCount(1)));
    public static final Item MEMORY_SHARD = add("memory_shard", new com.windykindy49.dreamrift.item.DreamItems.Shard(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.UNCOMMON)));
    public static final Item ORDER_BOARD = block("order_board", ModBlocks.ORDER_BOARD);
    public static final Item DREAM_FIREFLY_SPAWN_EGG = add("dream_firefly_spawn_egg", new SpawnEggItem(ModEntities.DREAM_FIREFLY, 0x3C2F92, 0xFFE08A, new FabricItemSettings()));
    public static final Item PASSERBY_SPAWN_EGG = add("passerby_spawn_egg", new SpawnEggItem(ModEntities.PASSERBY, 0x5A6FB0, 0xC9B8F4, new FabricItemSettings()));
    public static final Item WANDERING_NIGHTMARE_SPAWN_EGG = add("wandering_nightmare_spawn_egg", new SpawnEggItem(ModEntities.WANDERING_NIGHTMARE, 0x120A1C, 0xD6453F, new FabricItemSettings()));
    public static final Item SLEEP_BED = add("sleep_bed", new net.minecraft.item.BedItem(ModBlocks.SLEEP_BED, new FabricItemSettings().maxCount(1)));
    public static final Item SLEEP_LEAVES = block("sleep_leaves", ModBlocks.SLEEP_LEAVES);
    public static final Item SLEEP_SAPLING = block("sleep_sapling", ModBlocks.SLEEP_SAPLING);
    public static final Item MOON_GLASS = block("moon_glass", ModBlocks.MOON_GLASS);
    public static final Item SHIFTING_BRICK = block("shifting_brick", ModBlocks.SHIFTING_BRICK);
    public static final Item ONIRITE_ORE = block("onirite_ore", ModBlocks.ONIRITE_ORE);
    public static final Item RAIN_WELL = block("rain_well", ModBlocks.RAIN_WELL);
    public static final Item RAW_ONIRITE = add("raw_onirite", new Item(new FabricItemSettings()));
    public static final Item MATURE_ONIRITE = add("mature_onirite", new Item(new FabricItemSettings().rarity(net.minecraft.util.Rarity.UNCOMMON)));
    public static final Item REINFORCED_ONIRITE = add("reinforced_onirite", new Item(new FabricItemSettings().rarity(net.minecraft.util.Rarity.RARE)));
    public static final Item NIGHT_VIAL = add("night_vial", new com.windykindy49.dreamrift.item.NightVialItem(new FabricItemSettings().maxCount(16).rarity(net.minecraft.util.Rarity.UNCOMMON)));
    public static final Item BAD_NAIL = add("bad_nail", new BlockItem(ModBlocks.BAD_NAIL, new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.UNCOMMON)));
    public static final Item MIDNIGHT_NAIL = add("midnight_nail", new BlockItem(ModBlocks.MIDNIGHT_NAIL, new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.RARE)));
    public static final Item EATER_NAIL = add("eater_nail", new BlockItem(ModBlocks.EATER_NAIL, new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.RARE)));
    public static final Item SLEEPLESS_NAIL = add("sleepless_nail", new BlockItem(ModBlocks.SLEEPLESS_NAIL, new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC)));
    public static final Item PIN_NAIL = add("pin_nail", new BlockItem(ModBlocks.PIN_NAIL, new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.RARE)));
    public static final Item DOUBLE_NAIL = add("double_nail", new BlockItem(ModBlocks.DOUBLE_NAIL, new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.RARE)));
    public static final Item THIRTEENTH_NAIL = add("thirteenth_nail", new BlockItem(ModBlocks.THIRTEENTH_NAIL, new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.RARE)));
    public static final Item COCKEREL_NAIL = add("cockerel_nail", new BlockItem(ModBlocks.COCKEREL_NAIL, new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.RARE)));
    public static final Item UNFINISHED_NEEDLE = add("unfinished_needle", new com.windykindy49.dreamrift.item.NeedleItems.Unfinished(new FabricItemSettings().maxCount(1)));
    public static final Item DREAMER_NEEDLE = add("dreamer_needle", new com.windykindy49.dreamrift.item.NeedleItems.Needle(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.RARE)));

    // ---- made on the dreamer's workbench, for the plane
    public static final Item DREAMER_WORKBENCH = add("dreamer_workbench", new BlockItem(ModBlocks.DREAMER_WORKBENCH, new FabricItemSettings()));
    public static final Item DREAMSTONE_PICKAXE = add("dreamstone_pickaxe", new com.windykindy49.dreamrift.item.PlaneTools.Pickaxe(new FabricItemSettings()));
    public static final Item DREAMER_CHALK = add("dreamer_chalk", new com.windykindy49.dreamrift.item.PlaneTools.Chalk(new FabricItemSettings().maxDamage(32)));
    public static final Item INTERPRETER_MONOCLE = add("interpreter_monocle", new com.windykindy49.dreamrift.item.PlaneTools.Monocle(new FabricItemSettings().maxCount(1)));
    public static final Item MOON_LANTERN = add("moon_lantern", new com.windykindy49.dreamrift.item.PlaneTools.MoonLantern(new FabricItemSettings().maxCount(1)));
    public static final Item MOON_SPOOL = add("moon_spool", new com.windykindy49.dreamrift.item.PlaneTools.Spool(new FabricItemSettings().maxDamage(8)));
    public static final Item CLOUD_BOOTS = add("cloud_boots", new com.windykindy49.dreamrift.item.PlaneTools.CloudBoots(new FabricItemSettings()));
    public static final Item GARDEN_BED = add("garden_bed", new BlockItem(ModBlocks.GARDEN_BED, new FabricItemSettings()));
    public static final Item FIRST_DREAM = add("first_dream", new BlockItem(ModBlocks.FIRST_DREAM, new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.EPIC)));
    public static final Item COMPANION_COLLAR = add("companion_collar", new Item(new FabricItemSettings().maxCount(1).rarity(net.minecraft.util.Rarity.UNCOMMON)));
    public static final Item LIGHTHOUSE_FIRE = add("lighthouse_fire", new com.windykindy49.dreamrift.item.PlaneTools.Fire(new FabricItemSettings().maxCount(1)));
    public static final Item WAYPOST = add("waypost", new com.windykindy49.dreamrift.item.PlaneTools.WaypostItem(ModBlocks.WAYPOST, new FabricItemSettings().maxCount(16)));
    public static final Item DREAM_ANCHOR = add("dream_anchor", new com.windykindy49.dreamrift.item.PlaneTools.AnchorItem(ModBlocks.DREAM_ANCHOR, new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item DREAM_LOOM = add("dream_loom", new com.windykindy49.dreamrift.item.LoomItems.Woven(ModBlocks.DREAM_LOOM, new FabricItemSettings().maxCount(1).rarity(Rarity.RARE), true));
    public static final Item WOVEN_ISLAND = add("woven_island", new com.windykindy49.dreamrift.item.LoomItems.Island(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item DREAM_SNARE = add("dream_snare", new com.windykindy49.dreamrift.item.LoomItems.Woven(ModBlocks.DREAM_SNARE, new FabricItemSettings(), false));
    public static final Item FALSE_FLOOR = add("false_floor", new com.windykindy49.dreamrift.item.LoomItems.Woven(ModBlocks.FALSE_FLOOR, new FabricItemSettings(), false));
    public static final Item DREAM_LOOP = add("dream_loop", new com.windykindy49.dreamrift.item.LoomItems.Woven(ModBlocks.DREAM_LOOP, new FabricItemSettings(), false));
    public static final Item GUARDIAN_POST = add("guardian_post", new com.windykindy49.dreamrift.item.LoomItems.Woven(ModBlocks.GUARDIAN_POST, new FabricItemSettings().maxCount(16), false));
    public static final Item TRIAL_CHEST = add("trial_chest", new com.windykindy49.dreamrift.item.LoomItems.TrialChest(ModBlocks.TRIAL_CHEST, new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item TRIAL_BOARD = add("trial_board", new BlockItem(ModBlocks.TRIAL_BOARD, new FabricItemSettings()));
    public static final Item DREAM_FLASK = add("dream_flask", new com.windykindy49.dreamrift.item.DreamFlaskItem(new FabricItemSettings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item LETTER_BOTTLE = add("letter_bottle", new com.windykindy49.dreamrift.item.LetterBottleItem(new FabricItemSettings().maxCount(16)));
    public static final Item RAFT = add("raft", new com.windykindy49.dreamrift.item.PlaneTools.Raft(new FabricItemSettings().maxCount(1)));
    public static final Item DREAMER_ROD = add("dreamer_rod", new com.windykindy49.dreamrift.item.PlaneTools.Rod(new FabricItemSettings().maxDamage(64)));
    public static final Item SLEEP_FISH = add("sleep_fish", new com.windykindy49.dreamrift.item.PlaneTools.SleepFish(new FabricItemSettings()
        .food(new net.minecraft.item.FoodComponent.Builder().hunger(3).saturationModifier(0.4F).build())));

    // ---- of ripe onirite
    public static final Item TWIN_CHEST = add("twin_chest", new com.windykindy49.dreamrift.item.OniriteItems.TwinChest(ModBlocks.TWIN_CHEST, new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item MEMORY_FASTENER = add("memory_fastener", new com.windykindy49.dreamrift.item.OniriteItems.Fastener(new FabricItemSettings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item DREAM_GLOBE = add("dream_globe", new com.windykindy49.dreamrift.item.OniriteItems.Globe(ModBlocks.DREAM_GLOBE, new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));

    // ---- the oniric forge
    public static final Item ONIRIC_FORGE = add("oniric_forge", new BlockItem(ModBlocks.ONIRIC_FORGE, new FabricItemSettings().rarity(Rarity.UNCOMMON)));
    public static final Item SMALL_NOTCH = add("small_notch", new Item(new FabricItemSettings().maxCount(16)));
    public static final Item MOON_NOTCH = add("moon_notch", new Item(new FabricItemSettings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item WEAVER_NOTCH = add("weaver_notch", new Item(new FabricItemSettings().maxCount(16).rarity(Rarity.RARE)));

    /** The tabs stand in the order of their names: the mod itself, then its side chapters as they stand in the book (part_1_hotel, part_2_waking, part_3_deep, part_4_bed). */
    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, Dreamrift.id("main"), FabricItemGroup.builder()
        .displayName(Text.translatable("itemGroup.dreamrift.main")).icon(() -> new ItemStack(DREAMER_HEADBOARD))
        .entries((context, entries) -> ALL.forEach(entries::add)).build());

    private ModItems() {
    }

    private static Item add(String name, Item item) {
        ALL.add(item);
        return Registry.register(Registries.ITEM, Dreamrift.id(name), item);
    }

    private static Item block(String name, Block block) {
        return add(name, new BlockItem(block, new FabricItemSettings()));
    }

    public static void init() {
    }
}
