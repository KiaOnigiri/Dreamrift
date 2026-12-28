package com.windykindy49.dreamrift.registry;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.AlarmClockBlock;
import com.windykindy49.dreamrift.block.CloudWoolBlock;
import com.windykindy49.dreamrift.block.DreamerHeadboardBlock;
import com.windykindy49.dreamrift.block.MothLanternBlock;
import com.windykindy49.dreamrift.block.SleepHourglassBlock;
import com.windykindy49.dreamrift.block.StoneBedBlock;
import com.windykindy49.dreamrift.block.DreamMobileBlock;
import com.windykindy49.dreamrift.block.InterpreterTableBlock;
import com.windykindy49.dreamrift.block.MoonBasinBlock;
import com.windykindy49.dreamrift.block.SleepBlocks;
import com.windykindy49.dreamrift.station.StationBlock;
import com.windykindy49.dreamrift.station.StationKind;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

public final class ModBlocks {
    public static final Block DREAMER_HEADBOARD = add("dreamer_headboard", new DreamerHeadboardBlock(FabricBlockSettings.create().mapColor(MapColor.PURPLE)
        .strength(2.0F).sounds(ModSoundGroups.DREAMWOOD).nonOpaque().luminance(s -> s.get(DreamerHeadboardBlock.LIT) ? 7 : 0)));
    public static final Block MOTH_LANTERN = add("moth_lantern", new MothLanternBlock(FabricBlockSettings.create().mapColor(MapColor.GOLD)
        .strength(1.5F).sounds(ModSoundGroups.BRASS).nonOpaque().luminance(s -> 12).pistonBehavior(PistonBehavior.DESTROY)));
    /** The nails the moon can hang from, by what each is made after. */
    public static final Block BAD_NAIL = nail("bad_nail", com.windykindy49.dreamrift.block.MoonNailBlock.Grade.BAD, MapColor.TERRACOTTA_PURPLE);
    public static final Block MIDNIGHT_NAIL = nail("midnight_nail", com.windykindy49.dreamrift.block.MoonNailBlock.Grade.MIDNIGHT, MapColor.BLACK);
    public static final Block EATER_NAIL = nail("eater_nail", com.windykindy49.dreamrift.block.MoonNailBlock.Grade.EATER, MapColor.OFF_WHITE);
    public static final Block SLEEPLESS_NAIL = nail("sleepless_nail", com.windykindy49.dreamrift.block.MoonNailBlock.Grade.SLEEPLESS, MapColor.LIGHT_BLUE_GRAY);
    public static final Block PIN_NAIL = nail("pin_nail", com.windykindy49.dreamrift.block.MoonNailBlock.Grade.PIN, MapColor.RED);
    public static final Block DOUBLE_NAIL = nail("double_nail", com.windykindy49.dreamrift.block.MoonNailBlock.Grade.DOUBLE, MapColor.IRON_GRAY);
    public static final Block THIRTEENTH_NAIL = nail("thirteenth_nail", com.windykindy49.dreamrift.block.MoonNailBlock.Grade.THIRTEENTH, MapColor.GOLD);
    public static final Block COCKEREL_NAIL = nail("cockerel_nail", com.windykindy49.dreamrift.block.MoonNailBlock.Grade.COCKEREL, MapColor.ORANGE);
    /** What is kept of the last ones of the chapters beside the way. */
    public static final Block MANAGER_TROPHY = add("manager_trophy", new com.windykindy49.dreamrift.block.Keepsakes.Pendulum(FabricBlockSettings.create().mapColor(MapColor.DARK_RED).strength(1.5F).sounds(BlockSoundGroup.WOOD).nonOpaque()
        .pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block BOGEY_TROPHY = add("bogey_trophy", new com.windykindy49.dreamrift.block.Keepsakes.Horns(FabricBlockSettings.create().mapColor(MapColor.OAK_TAN).strength(0.6F).sounds(BlockSoundGroup.WOOD).nonOpaque()
        .pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block DOUBLE_TROPHY = add("double_trophy", new com.windykindy49.dreamrift.block.Keepsakes.Tea(FabricBlockSettings.create().mapColor(MapColor.WHITE).strength(0.4F).sounds(BlockSoundGroup.GLASS).nonOpaque()
        .pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block SLEEP_HOURGLASS = add("sleep_hourglass", new SleepHourglassBlock(FabricBlockSettings.create().mapColor(MapColor.PALE_YELLOW)
        .strength(0.8F).sounds(BlockSoundGroup.GLASS).nonOpaque().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block ALARM_CLOCK = add("alarm_clock", new AlarmClockBlock(FabricBlockSettings.create().mapColor(MapColor.ORANGE)
        .strength(1.0F).sounds(ModSoundGroups.BRASS).nonOpaque().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block STONE_BED = add("stone_bed", new StoneBedBlock(FabricBlockSettings.create().mapColor(MapColor.STONE_GRAY)
        .strength(2.0F, 6.0F).requiresTool().sounds(BlockSoundGroup.STONE).nonOpaque()));
    /** The body of the islands of dreams. It deadens steps and sounds like wool. */
    public static final Block DREAMSTONE = add("dreamstone", new Block(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE)
        .strength(1.5F, 6.0F).sounds(ModSoundGroups.DREAMSTONE)));
    public static final Block CLOUD_WOOL = add("cloud_wool", new CloudWoolBlock(FabricBlockSettings.create().mapColor(MapColor.WHITE)
        .strength(0.3F).sounds(ModSoundGroups.CLOUD).noCollision().nonOpaque().dynamicBounds().burnable()));
    /** Dense light one can walk on: the paths between the islands of a dream. */
    public static final Block DREAM_GLAZE = add("dream_glaze", new com.windykindy49.dreamrift.block.PlaneBlocks.Glaze(FabricBlockSettings.create().mapColor(MapColor.GOLD)
        .strength(0.5F).sounds(ModSoundGroups.CRYSTAL).nonOpaque().luminance(s -> 9).allowsSpawning((s, w, p, t) -> false)
        .solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false)));
    /** A lode of dreams set in the ground of a dream. Breaking it lets the dreams out. */
    public static final Block DREAM_LODE = add("dream_lode", new Block(FabricBlockSettings.create().mapColor(MapColor.GOLD)
        .strength(0.8F).sounds(ModSoundGroups.CRYSTAL).luminance(s -> 6)));

    // ---- the third stage: stations and the small things that are set down
    public static final Block SPINNING_WHEEL = add("spinning_wheel", new StationBlock(FabricBlockSettings.create().mapColor(MapColor.OAK_TAN).strength(2.0F).sounds(BlockSoundGroup.WOOD).nonOpaque(),
        StationKind.SPINNING_WHEEL, Block.createCuboidShape(1.0, 0.0, 2.0, 15.0, 15.0, 14.0)));
    public static final Block DREAM_STILL = add("dream_still", new StationBlock(FabricBlockSettings.create().mapColor(MapColor.ORANGE).strength(2.0F).requiresTool().sounds(ModSoundGroups.BRASS).nonOpaque()
        .luminance(s -> s.get(StationBlock.WORKING) ? 8 : 0), StationKind.DREAM_STILL, Block.createCuboidShape(1.0, 0.0, 2.0, 15.0, 16.0, 14.0)));
    public static final Block MOON_BASIN = add("moon_basin", new MoonBasinBlock(FabricBlockSettings.create().mapColor(MapColor.STONE_GRAY).strength(2.0F).requiresTool().sounds(BlockSoundGroup.STONE).nonOpaque()
        .luminance(s -> s.get(MoonBasinBlock.WATER) > 0 ? 5 + s.get(MoonBasinBlock.WATER) : 0)));
    public static final Block INTERPRETER_TABLE = add("interpreter_table", new InterpreterTableBlock(FabricBlockSettings.create().mapColor(MapColor.SPRUCE_BROWN).strength(2.5F).sounds(BlockSoundGroup.WOOD).nonOpaque()));
    public static final Block DREAM_MOBILE = add("dream_mobile", new DreamMobileBlock(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(0.4F).sounds(ModSoundGroups.CLOUD).nonOpaque()
        .luminance(s -> s.get(DreamMobileBlock.FILLED) ? 6 : 0).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block SLEEP_INCENSE = add("sleep_incense", new SleepBlocks.Incense(FabricBlockSettings.create().mapColor(MapColor.PALE_GREEN).strength(0.2F).sounds(BlockSoundGroup.CANDLE).nonOpaque()
        .luminance(s -> s.get(SleepBlocks.Incense.LIT) ? 4 : 0).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block SLEEP_TRAP = add("sleep_trap", new SleepBlocks.Trap(FabricBlockSettings.create().mapColor(MapColor.PALE_YELLOW).strength(0.5F).sounds(BlockSoundGroup.SAND).nonOpaque().noCollision()
        .pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block MUSIC_BOX = add("music_box", new SleepBlocks.MusicBox(FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(1.0F).sounds(BlockSoundGroup.WOOD).nonOpaque()));
    public static final Block NIGHT_LIGHT = add("night_light", new SleepBlocks.NightLight(FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(1.0F).sounds(ModSoundGroups.BRASS).nonOpaque()
        .luminance(s -> 10).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block WIND_CHIMES = add("wind_chimes", new SleepBlocks.WindChimes(FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(0.4F).sounds(ModSoundGroups.BRASS).nonOpaque().noCollision()
        .pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block BED_LEASH = add("bed_leash", new SleepBlocks.BedLeash(FabricBlockSettings.create().mapColor(MapColor.IRON_GRAY).strength(1.5F).sounds(BlockSoundGroup.METAL).nonOpaque().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block SLEEP_GRASS = add("sleep_grass", new SleepBlocks.SleepGrass(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).noCollision().breakInstantly().sounds(ModSoundGroups.FOLIAGE)
        .offset(net.minecraft.block.AbstractBlock.OffsetType.XZ).luminance(s -> 3).burnable().pistonBehavior(PistonBehavior.DESTROY)));

    // ---- what a nightmare leaves in a dream
    public static final Block NIGHTMARE_TRACE = add("nightmare_trace", new com.windykindy49.dreamrift.block.NightmareBlocks.Trace(FabricBlockSettings.create().mapColor(MapColor.BLACK).strength(0.1F)
        .sounds(ModSoundGroups.ASH).nonOpaque().noCollision().dropsNothing().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block DREAM_FLAME = add("dream_flame", new com.windykindy49.dreamrift.block.NightmareBlocks.Flame(FabricBlockSettings.create().mapColor(MapColor.ORANGE).strength(0.1F)
        .sounds(BlockSoundGroup.CANDLE).nonOpaque().noCollision().luminance(s -> s.get(com.windykindy49.dreamrift.block.NightmareBlocks.Flame.LIT) ? 13 : 0).dropsNothing().pistonBehavior(PistonBehavior.DESTROY)));

    /** A gap in the dreamed copy of something one was building: touched, it fills in. */
    public static final Block DREAM_GAP = add("dream_gap", new TransparentBlock(FabricBlockSettings.create().mapColor(MapColor.PALE_YELLOW).strength(-1.0F, 3600000.0F).sounds(ModSoundGroups.LIGHT)
        .nonOpaque().noCollision().dropsNothing().luminance(s -> 8).allowsSpawning((s, w, p, t) -> false).solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false)));
    public static final Block NIGHT_CANDLE = add("night_candle", new com.windykindy49.dreamrift.block.NightCandleBlock(FabricBlockSettings.create().mapColor(MapColor.DARK_AQUA).strength(0.2F)
        .sounds(BlockSoundGroup.CANDLE).nonOpaque().noCollision().luminance(s -> s.get(com.windykindy49.dreamrift.block.NightCandleBlock.LIT) ? 7 : 0).pistonBehavior(PistonBehavior.DESTROY)));

    public static final Block SLEEP_LOG = add("sleep_log", new net.minecraft.block.PillarBlock(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(2.0F).sounds(ModSoundGroups.DREAMWOOD).burnable()));
    public static final Block SLEEP_PLANKS = add("sleep_planks", new Block(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(2.0F, 3.0F).sounds(ModSoundGroups.DREAMWOOD).burnable()));
    public static final Block DREAM_CATCHER = add("dream_catcher", new com.windykindy49.dreamrift.block.BedsideBlocks.DreamCatcher(FabricBlockSettings.create().mapColor(MapColor.PALE_YELLOW).strength(0.3F)
        .sounds(ModSoundGroups.WEAVE).nonOpaque().noCollision().luminance(s -> s.get(com.windykindy49.dreamrift.block.BedsideBlocks.DreamCatcher.DISTURBED) ? 0 : 5).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block RAG_GUARDIAN = add("rag_guardian", new com.windykindy49.dreamrift.block.BedsideBlocks.RagGuardian(FabricBlockSettings.create().mapColor(MapColor.TERRACOTTA_WHITE).strength(0.4F)
        .sounds(ModSoundGroups.WEAVE).nonOpaque().burnable().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block WATCH_MIRROR = add("watch_mirror", new com.windykindy49.dreamrift.block.BedsideBlocks.WatchMirror(FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(0.5F)
        .sounds(BlockSoundGroup.GLASS).nonOpaque().luminance(s -> s.get(com.windykindy49.dreamrift.block.BedsideBlocks.WatchMirror.REFLECTS) > 0 ? 8 : 0).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block DREAM_MAIL = add("dream_mail", new com.windykindy49.dreamrift.block.BedsideBlocks.DreamMail(FabricBlockSettings.create().mapColor(MapColor.OAK_TAN).strength(2.0F)
        .sounds(ModSoundGroups.DREAMWOOD).nonOpaque().burnable()));
    public static final Block ORDER_BOARD = add("order_board", new com.windykindy49.dreamrift.block.OrderBoardBlock(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(2.0F)
        .sounds(ModSoundGroups.DREAMWOOD).nonOpaque().burnable()));
    public static final Block SLEEP_BED = add("sleep_bed", new com.windykindy49.dreamrift.block.SleepBedBlock(FabricBlockSettings.create().mapColor(s -> s.get(net.minecraft.block.BedBlock.PART)
        == net.minecraft.block.enums.BedPart.FOOT ? MapColor.PURPLE : MapColor.PALE_PURPLE).sounds(ModSoundGroups.DREAMWOOD).strength(0.2F).nonOpaque().burnable().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block SLEEP_LEAVES = add("sleep_leaves", new net.minecraft.block.LeavesBlock(FabricBlockSettings.create().mapColor(MapColor.PURPLE).strength(0.2F).ticksRandomly()
        .sounds(ModSoundGroups.FOLIAGE).nonOpaque().allowsSpawning((s, w, p, t) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false).burnable()
        .pistonBehavior(PistonBehavior.DESTROY).solidBlock((s, w, p) -> false).luminance(s -> 3)));
    public static final Block SLEEP_SAPLING = add("sleep_sapling", new com.windykindy49.dreamrift.block.PlaneBlocks.Sapling(FabricBlockSettings.create().mapColor(MapColor.PURPLE).noCollision().ticksRandomly()
        .breakInstantly().sounds(ModSoundGroups.FOLIAGE).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block MOON_GLASS = add("moon_glass", new com.windykindy49.dreamrift.block.PlaneBlocks.MoonGlass(FabricBlockSettings.create().mapColor(MapColor.LIGHT_BLUE).strength(0.4F)
        .sounds(BlockSoundGroup.GLASS).nonOpaque().luminance(s -> s.get(com.windykindy49.dreamrift.block.PlaneBlocks.MoonGlass.LIT) ? 11 : 0).allowsSpawning((s, w, p, t) -> false)
        .solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false)));
    public static final Block SHIFTING_BRICK = add("shifting_brick", new com.windykindy49.dreamrift.block.PlaneBlocks.ShiftingBrick(FabricBlockSettings.create().mapColor(MapColor.GRAY).strength(1.8F, 6.0F)
        .sounds(BlockSoundGroup.DEEPSLATE_BRICKS).nonOpaque().suffocates((s, w, p) -> s.get(com.windykindy49.dreamrift.block.PlaneBlocks.ShiftingBrick.SOLID))
        .blockVision((s, w, p) -> s.get(com.windykindy49.dreamrift.block.PlaneBlocks.ShiftingBrick.SOLID)).solidBlock((s, w, p) -> s.get(com.windykindy49.dreamrift.block.PlaneBlocks.ShiftingBrick.SOLID))));
    public static final Block ONIRITE_ORE = add("onirite_ore", new Block(FabricBlockSettings.create().mapColor(MapColor.CYAN).strength(3.0F, 6.0F).sounds(ModSoundGroups.CRYSTAL).luminance(s -> 5)));
    public static final Block RAIN_WELL = add("rain_well", new com.windykindy49.dreamrift.block.PlaneBlocks.RainWell(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(1.5F).sounds(BlockSoundGroup.STONE)
        .nonOpaque()));
    public static final Block CRYPT_SEAL = add("crypt_seal", new com.windykindy49.dreamrift.block.CryptBlocks.Seal(FabricBlockSettings.create().mapColor(MapColor.BLACK).strength(-1.0F, 3600000.0F)
        .sounds(BlockSoundGroup.DEEPSLATE_BRICKS).dropsNothing().allowsSpawning((s, w, p, t) -> false).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block VIGIL_BRAZIER = add("vigil_brazier", new com.windykindy49.dreamrift.block.CryptBlocks.Brazier(FabricBlockSettings.create().mapColor(MapColor.BLACK).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.BRASS).nonOpaque().dropsNothing().luminance(s -> s.get(com.windykindy49.dreamrift.block.CryptBlocks.Brazier.LIT) ? 15 : 2).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block BLACK_ALTAR = add("black_altar", new com.windykindy49.dreamrift.block.CryptBlocks.Altar(FabricBlockSettings.create().mapColor(MapColor.BLACK).strength(-1.0F, 3600000.0F)
        .sounds(BlockSoundGroup.DEEPSLATE_TILES).nonOpaque().dropsNothing().luminance(s -> s.get(com.windykindy49.dreamrift.block.CryptBlocks.Altar.LIT) ? 3 : 0).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block TERROR_TROPHY = add("terror_trophy", new com.windykindy49.dreamrift.block.CryptBlocks.Trophy(FabricBlockSettings.create().mapColor(MapColor.BLACK).strength(1.5F)
        .sounds(ModSoundGroups.BONE).nonOpaque().luminance(s -> 9), Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 15.0, 13.0),
        new float[][]{{0.394F, 0.999F, 0.660F}, {0.303F, 0.965F, 0.456F}, {0.500F, 1.043F, 0.321F}, {0.703F, 0.996F, 0.456F}, {0.606F, 0.930F, 0.653F}}));

    // ---- the nest of the Eater
    public static final Block DREAM_LOOM = add("dream_loom", new com.windykindy49.dreamrift.block.LoomBlocks.DreamLoom(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(2.0F, 1200.0F)
        .sounds(ModSoundGroups.DREAMWOOD).nonOpaque().luminance(s -> s.get(StationBlock.WORKING) ? 9 : 4)));
    public static final Block DREAM_SNARE = add("dream_snare", new com.windykindy49.dreamrift.block.LoomBlocks.Snare(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(0.2F).sounds(ModSoundGroups.WEAVE)
        .noCollision().nonOpaque().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block DREAM_LOOP = add("dream_loop", new com.windykindy49.dreamrift.block.LoomBlocks.LoopPlate(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(0.2F).sounds(ModSoundGroups.WEAVE)
        .noCollision().nonOpaque().luminance(s -> 3).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block FALSE_FLOOR = add("false_floor", new com.windykindy49.dreamrift.block.LoomBlocks.FalseFloor(FabricBlockSettings.create().mapColor(MapColor.PURPLE).strength(1.2F, 6.0F).sounds(BlockSoundGroup.STONE)
        .dynamicBounds().nonOpaque().pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block GUARDIAN_POST = add("guardian_post", new com.windykindy49.dreamrift.block.LoomBlocks.GuardianPost(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(1.0F).sounds(ModSoundGroups.DREAMWOOD)
        .nonOpaque().luminance(s -> 6).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block TRIAL_CHEST = add("trial_chest", new com.windykindy49.dreamrift.block.TrialBlocks.Chest(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(2.0F, 1200.0F)
        .sounds(ModSoundGroups.DREAMWOOD).nonOpaque().luminance(s -> 7).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block TRIAL_BOARD = add("trial_board", new com.windykindy49.dreamrift.block.TrialBlocks.Board(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.DREAMWOOD).nonOpaque().luminance(s -> 5).pistonBehavior(PistonBehavior.BLOCK).dropsNothing()));
    public static final Block DREAM_ANCHOR = add("dream_anchor", new com.windykindy49.dreamrift.block.PlaneThings.DreamAnchor(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(2.0F, 1200.0F)
        .sounds(ModSoundGroups.CRYSTAL).nonOpaque().luminance(s -> 11).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block GNAWED_DREAMSTONE = add("gnawed_dreamstone", new Block(FabricBlockSettings.create().mapColor(MapColor.TERRACOTTA_PURPLE).strength(1.5F, 6.0F).sounds(ModSoundGroups.DREAMSTONE)));
    /** What the Eater's nest is woven of, lined with and armed with. */
    public static final Block NEST_WATTLE = add("nest_wattle", new Block(FabricBlockSettings.create().mapColor(MapColor.TERRACOTTA_PURPLE).strength(1.2F, 3.0F).sounds(ModSoundGroups.DREAMWOOD).burnable()));
    public static final Block NEST_TWIGS = add("nest_twigs", new com.windykindy49.dreamrift.block.NestBlocks.Twigs(FabricBlockSettings.create().mapColor(MapColor.TERRACOTTA_PURPLE).strength(0.2F).sounds(ModSoundGroups.DREAMWOOD)
        .noCollision().nonOpaque().burnable().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block MATTED_DREAM = add("matted_dream", new com.windykindy49.dreamrift.block.NestBlocks.Matted(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(0.6F).sounds(ModSoundGroups.CLOUD).burnable()));
    public static final Block NEST_FANG = add("nest_fang", new com.windykindy49.dreamrift.block.NestBlocks.Fang(FabricBlockSettings.create().mapColor(MapColor.PALE_YELLOW).strength(1.5F, 4.0F).sounds(ModSoundGroups.BONE).nonOpaque()));
    public static final Block OFFERING_BOWL = add("offering_bowl", new com.windykindy49.dreamrift.block.NestBlocks.Bowl(FabricBlockSettings.create().mapColor(MapColor.BLACK).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.BONE).nonOpaque().dropsNothing().luminance(s -> 7).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block BELLY_WALL = add("belly_wall", new Block(FabricBlockSettings.create().mapColor(MapColor.DARK_CRIMSON).strength(-1.0F, 3600000.0F).sounds(ModSoundGroups.BELLY).dropsNothing()
        .luminance(s -> 4).allowsSpawning((s, w, p, t) -> false).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block BELLY_SEAM = add("belly_seam", new Block(FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(1.2F, 1.0F).sounds(ModSoundGroups.WEAVE).dropsNothing().luminance(s -> 11)
        .allowsSpawning((s, w, p, t) -> false).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block EATER_TROPHY = add("eater_trophy", new com.windykindy49.dreamrift.block.CryptBlocks.Trophy(FabricBlockSettings.create().mapColor(MapColor.TERRACOTTA_PURPLE).strength(1.5F)
        .sounds(ModSoundGroups.BONE).nonOpaque().luminance(s -> 5), Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 14.0, 14.0), new float[0][]));

    // ---- the things made for the plane, and what the plane hides
    public static final Block DREAMER_WORKBENCH = add("dreamer_workbench", new StationBlock(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(2.0F).sounds(ModSoundGroups.DREAMWOOD).nonOpaque()
        .luminance(s -> s.get(StationBlock.WORKING) ? 6 : 0), StationKind.WORKBENCH, Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 14.0, 16.0)));
    public static final Block HIDDEN_GLAZE = add("hidden_glaze", new com.windykindy49.dreamrift.block.PlaneThings.HiddenGlaze(FabricBlockSettings.create().mapColor(MapColor.LIGHT_BLUE).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.CRYSTAL).nonOpaque().dropsNothing().luminance(s -> s.get(com.windykindy49.dreamrift.block.PlaneThings.REVEALED) ? 10 : 0).allowsSpawning((s, w, p, t) -> false)
        .solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block PLANE_CACHE = add("plane_cache", new com.windykindy49.dreamrift.block.PlaneThings.Cache(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(1.5F, 6.0F)
        .sounds(ModSoundGroups.WEAVE).dropsNothing().luminance(s -> s.get(com.windykindy49.dreamrift.block.PlaneThings.REVEALED) ? 8 : 0)));
    public static final Block MOON_BRIDGE = add("moon_bridge", new com.windykindy49.dreamrift.block.PlaneThings.MoonBridge(FabricBlockSettings.create().mapColor(MapColor.LIGHT_BLUE).strength(0.3F)
        .sounds(ModSoundGroups.LIGHT).nonOpaque().dropsNothing().luminance(s -> 7).allowsSpawning((s, w, p, t) -> false).solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false)
        .blockVision((s, w, p) -> false)));
    public static final Block WAYPOST = add("waypost", new com.windykindy49.dreamrift.block.PlaneThings.Waypost(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(1.0F)
        .sounds(ModSoundGroups.DREAMWOOD).nonOpaque().luminance(s -> 9).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block RAPIDS_GATE = add("rapids_gate", new com.windykindy49.dreamrift.block.PlaneThings.RapidsGate(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.DREAMWOOD).nonOpaque().dropsNothing().luminance(s -> 11).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block RAPIDS_CHEST = add("rapids_chest", new com.windykindy49.dreamrift.block.PlaneThings.RapidsChest(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.DREAMWOOD).nonOpaque().dropsNothing().luminance(s -> 6).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block MEMORY_PIN = add("memory_pin", new com.windykindy49.dreamrift.block.PlaneThings.MemoryPin(FabricBlockSettings.create().mapColor(MapColor.CYAN).breakInstantly().noCollision()
        .sounds(ModSoundGroups.CRYSTAL).nonOpaque().dropsNothing().luminance(s -> 8).pistonBehavior(PistonBehavior.DESTROY)));

    // ---- what ripe onirite is made into
    public static final Block TWIN_CHEST = add("twin_chest", new com.windykindy49.dreamrift.block.OniriteBlocks.TwinChest(FabricBlockSettings.create().mapColor(MapColor.CYAN).strength(2.5F)
        .sounds(ModSoundGroups.DREAMWOOD).nonOpaque().luminance(s -> 4)));
    public static final Block DREAM_GLOBE = add("dream_globe", new com.windykindy49.dreamrift.block.OniriteBlocks.DreamGlobe(FabricBlockSettings.create().mapColor(MapColor.LIGHT_BLUE).strength(0.6F)
        .sounds(BlockSoundGroup.GLASS).nonOpaque().luminance(s -> 7).pistonBehavior(PistonBehavior.DESTROY)));

    public static final Block ONIRIC_FORGE = add("oniric_forge", new com.windykindy49.dreamrift.forge.ForgeBlock(FabricBlockSettings.create().mapColor(MapColor.CYAN).strength(3.0F, 6.0F).requiresTool()
        .sounds(BlockSoundGroup.NETHERITE).luminance(s -> s.get(com.windykindy49.dreamrift.forge.ForgeBlock.PRIMED) ? 9 : 3)));

    // ---- what stands at the places of the plane
    public static final Block LIGHTHOUSE_HEARTH = add("lighthouse_hearth", new com.windykindy49.dreamrift.block.PlaceBlocks.Hearth(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(-1.0F, 3600000.0F)
        .sounds(BlockSoundGroup.STONE).dropsNothing().luminance(s -> s.get(com.windykindy49.dreamrift.block.PlaceBlocks.LIT) ? 12 : 0).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block LIGHTHOUSE_LAMP = add("lighthouse_lamp", new com.windykindy49.dreamrift.block.PlaceBlocks.Lamp(FabricBlockSettings.create().mapColor(MapColor.LIGHT_BLUE).strength(-1.0F, 3600000.0F)
        .sounds(BlockSoundGroup.GLASS).nonOpaque().dropsNothing().luminance(s -> s.get(com.windykindy49.dreamrift.block.PlaceBlocks.LIT) ? 15 : 0).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block WHISPERING_SHELF = add("whispering_shelf", new com.windykindy49.dreamrift.block.PlaceBlocks.Shelf(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.DREAMWOOD).dropsNothing().luminance(s -> 5).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block MIRROR_WATER = add("mirror_water", new com.windykindy49.dreamrift.block.PlaceBlocks.MirrorWater(FabricBlockSettings.create().mapColor(MapColor.LIGHT_BLUE).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.LIGHT).nonOpaque().dropsNothing().luminance(s -> 6).slipperiness(0.9F).allowsSpawning((s, w, p, t) -> false).solidBlock((s, w, p) -> false)
        .suffocates((s, w, p) -> false).blockVision((s, w, p) -> false).pistonBehavior(PistonBehavior.BLOCK)));
    /** Water that hangs where it is put, of the wonders of a dream. */
    public static final net.minecraft.fluid.Fluid WONDER_FLUID = net.minecraft.registry.Registry.register(net.minecraft.registry.Registries.FLUID, Dreamrift.id("wonder_water"), com.windykindy49.dreamrift.block.WonderFluid.WATER);
    public static final Block WONDER_WATER = add("wonder_water", new com.windykindy49.dreamrift.block.WonderWater(FabricBlockSettings.create().mapColor(MapColor.WATER_BLUE).strength(-1.0F, 3600000.0F)
        .noCollision().dropsNothing().luminance(s -> 5).allowsSpawning((s, w, p, t) -> false).solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false)
        .pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block LOST_HEAP = add("lost_heap", new com.windykindy49.dreamrift.block.PlaceBlocks.LostHeap(FabricBlockSettings.create().mapColor(MapColor.BROWN).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.WEAVE).nonOpaque().dropsNothing().pistonBehavior(PistonBehavior.BLOCK)));

    // ---- the riddles of the oddities
    public static final Block RIDDLE_DOOR = add("riddle_door", new com.windykindy49.dreamrift.block.RiddleBlocks.Door(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(-1.0F, 3600000.0F)
        .sounds(BlockSoundGroup.STONE).nonOpaque().dropsNothing().luminance(s -> 7).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block MOON_DIAL = add("moon_dial", new com.windykindy49.dreamrift.block.RiddleBlocks.Dial(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(-1.0F, 3600000.0F)
        .sounds(BlockSoundGroup.STONE).nonOpaque().dropsNothing().luminance(s -> 9).pistonBehavior(PistonBehavior.BLOCK)));
    // ---- the garden of one's own dream
    public static final Block GARDEN_BED = add("garden_bed", new com.windykindy49.dreamrift.block.GardenBed(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(0.8F)
        .sounds(BlockSoundGroup.ROOTED_DIRT)));

    // ---- another's memory, and the end of the story of the First Dreamer
    public static final Block MEMORY_SEAM = add("memory_seam", new com.windykindy49.dreamrift.block.MazeBlocks.Seam(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.WEAVE).nonOpaque().dropsNothing().luminance(s -> s.get(com.windykindy49.dreamrift.block.MazeBlocks.OPEN) ? 3 : 6).allowsSpawning((s, w, p, t) -> false)
        .solidBlock((s, w, p) -> !s.get(com.windykindy49.dreamrift.block.MazeBlocks.OPEN)).suffocates((s, w, p) -> false)
        .blockVision((s, w, p) -> !s.get(com.windykindy49.dreamrift.block.MazeBlocks.OPEN)).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block MEMORY_HEART = add("memory_heart", new com.windykindy49.dreamrift.block.MazeBlocks.Heart(FabricBlockSettings.create().mapColor(MapColor.MAGENTA).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.WEAVE).nonOpaque().dropsNothing().luminance(s -> 13).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block FIRST_LECTERN = add("first_lectern", new com.windykindy49.dreamrift.block.FirstBlocks.Lectern(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(-1.0F, 3600000.0F)
        .sounds(ModSoundGroups.DREAMWOOD).nonOpaque().dropsNothing().luminance(s -> 8).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block FIRST_DREAM = add("first_dream", new com.windykindy49.dreamrift.block.FirstBlocks.Keep(FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(0.6F, 3600000.0F)
        .sounds(ModSoundGroups.CRYSTAL).nonOpaque().luminance(s -> 13).pistonBehavior(PistonBehavior.DESTROY)));

    public static final net.minecraft.registry.RegistryKey<net.minecraft.world.poi.PointOfInterestType> CHIMES_POI =
        net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.POINT_OF_INTEREST_TYPE, Dreamrift.id("wind_chimes"));

    private ModBlocks() {
    }

    private static Block nail(String name, com.windykindy49.dreamrift.block.MoonNailBlock.Grade grade, MapColor color) {
        return add(name, new com.windykindy49.dreamrift.block.MoonNailBlock(grade, FabricBlockSettings.create().mapColor(color).strength(5.0F, 1200.0F).sounds(BlockSoundGroup.METAL).nonOpaque()
            .pistonBehavior(net.minecraft.block.piston.PistonBehavior.BLOCK).luminance(state -> state.get(com.windykindy49.dreamrift.block.MoonNailBlock.HOLDS) ? 7 : 0)));
    }

    private static Block add(String name, Block block) {
        return Registry.register(Registries.BLOCK, Dreamrift.id(name), block);
    }

    public static void init() {
        net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper.register(Dreamrift.id("wind_chimes"), 0, 1, WIND_CHIMES);
    }
}
