package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.block.DreamtEggBlock;
import com.windykindy49.dreamrift.quiet.block.GiantCropBlock;
import com.windykindy49.dreamrift.quiet.block.NightLightBlock;
import com.windykindy49.dreamrift.quiet.block.RockingBedBlock;
import com.windykindy49.dreamrift.quiet.block.SpentLightBlock;
import com.windykindy49.dreamrift.quiet.block.UnfadingCandleBlock;
import com.windykindy49.dreamrift.quiet.block.VaneBlock;
import com.windykindy49.dreamrift.quiet.block.VigilBlock;
import com.windykindy49.dreamrift.quiet.entity.AlarmEntity;
import com.windykindy49.dreamrift.quiet.entity.ChillEntity;
import com.windykindy49.dreamrift.quiet.entity.DawnChickEntity;
import com.windykindy49.dreamrift.quiet.entity.MothEntity;
import com.windykindy49.dreamrift.quiet.entity.SnailEntity;
import com.windykindy49.dreamrift.quiet.entity.CockerelEntity;
import com.windykindy49.dreamrift.quiet.entity.CreakEntity;
import com.windykindy49.dreamrift.quiet.entity.DraughtEntity;
import com.windykindy49.dreamrift.quiet.entity.RushCatEntity;
import com.windykindy49.dreamrift.quiet.entity.ShadowEntity;
import com.windykindy49.dreamrift.quiet.entity.ThoughtEntity;
import com.windykindy49.dreamrift.quiet.entity.DropEntity;
import com.windykindy49.dreamrift.quiet.entity.LightEntity;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
import com.windykindy49.dreamrift.quiet.entity.PillowShotEntity;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.quiet.entity.WatcherEntity;
import com.windykindy49.dreamrift.quiet.entity.WatchmanEntity;
import com.windykindy49.dreamrift.quiet.guards.PlushEntity;
import com.windykindy49.dreamrift.quiet.guards.PlushItem;
import com.windykindy49.dreamrift.quiet.guards.CatPostBlock;
import com.windykindy49.dreamrift.quiet.guards.SingerBlock;
import com.windykindy49.dreamrift.quiet.guards.ThrowerBlock;
import com.windykindy49.dreamrift.quiet.guards.WatchCatEntity;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

/** The things, the creatures and the sounds of the quiet hour. */
public final class QuietThings {
    private static final List<Item> ALL = new ArrayList<>();

    /** What stands guard, in one's hand and on its feet; what else of the mod comes along to the island; and which of its blocks work there. */
    public static final TagKey<Item> GUARDS = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("guards")), BRINGS = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("quiet_brings"));
    /** What strikes with nothing but light. */
    public static final TagKey<net.minecraft.entity.damage.DamageType> OF_LIGHT = TagKey.of(RegistryKeys.DAMAGE_TYPE, Dreamrift.id("of_light"));
    public static final TagKey<EntityType<?>> GUARD_FOLK = TagKey.of(RegistryKeys.ENTITY_TYPE, Dreamrift.id("guards"));
    /** What burns with a flame that can be blown out; and whatever flies and stirs the air so that a draught is scattered by it. */
    public static final TagKey<Block> FLAMES = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("quiet_flames"));
    public static final TagKey<EntityType<?>> STIRS_AIR = TagKey.of(RegistryKeys.ENTITY_TYPE, Dreamrift.id("quiet_stirs_air"));
    public static final TagKey<Block> WORKS = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("quiet_works"));

    public static final Block CHAIR = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_chair"),
        new ChairBlock(FabricBlockSettings.create().mapColor(MapColor.OAK_TAN).strength(1.2F).sounds(BlockSoundGroup.WOOD).nonOpaque().burnable().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block BED = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_bed"),
        new RockingBedBlock(FabricBlockSettings.create().strength(-1.0F, 3600000.0F).sounds(BlockSoundGroup.WOOD).nonOpaque().dropsNothing().pistonBehavior(PistonBehavior.BLOCK)));
    /** A light that has been blown out: it is only of the island. */
    public static final Block SPENT = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_spent_light"),
        new SpentLightBlock(FabricBlockSettings.create().strength(0.1F).sounds(BlockSoundGroup.WOOD).nonOpaque().noCollision().dynamicBounds().dropsNothing().pistonBehavior(PistonBehavior.DESTROY)));
    public static final BlockEntityType<SpentLightBlock.Was> SPENT_WAS = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("quiet_spent_light"), FabricBlockEntityTypeBuilder.create(SpentLightBlock.Was::new, SPENT).build());
    public static final BlockEntityType<ChairBlock.Kept> CHAIR_KEPT = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("quiet_chair"), FabricBlockEntityTypeBuilder.create(ChairBlock.Kept::new, CHAIR).build());

    /** The guards of this chapter: one that throws pillows, one that sings, and the cushion of a cat that is on duty. */
    public static final Block THROWER = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_pillow_thrower"),
        new ThrowerBlock(FabricBlockSettings.create().mapColor(MapColor.OAK_TAN).strength(1.5F).sounds(BlockSoundGroup.WOOD).nonOpaque().pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block SINGER = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_lullaby_box"),
        new SingerBlock(FabricBlockSettings.create().mapColor(MapColor.BLUE).strength(1.2F).sounds(BlockSoundGroup.WOOD).nonOpaque().pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block CAT_POST = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_cat_cushion"),
        new CatPostBlock(FabricBlockSettings.create().mapColor(MapColor.RED).strength(0.6F).sounds(BlockSoundGroup.WOOL).nonOpaque().pistonBehavior(PistonBehavior.BLOCK)));
    public static final BlockEntityType<ThrowerBlock.Thrower> THROWER_IS = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("quiet_pillow_thrower"), FabricBlockEntityTypeBuilder.create(ThrowerBlock.Thrower::new, THROWER).build());
    public static final BlockEntityType<SingerBlock.Singer> SINGER_IS = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("quiet_lullaby_box"), FabricBlockEntityTypeBuilder.create(SingerBlock.Singer::new, SINGER).build());
    public static final BlockEntityType<CatPostBlock.Cushion> CAT_POST_IS = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("quiet_cat_cushion"), FabricBlockEntityTypeBuilder.create(CatPostBlock.Cushion::new, CAT_POST).build());

    /** What is kept of the First Cockerel: a weathervane. */
    public static final Block VANE = Registry.register(Registries.BLOCK, Dreamrift.id("cockerel_trophy"),
        new VaneBlock(FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(1.2F).sounds(BlockSoundGroup.METAL).nonOpaque().pistonBehavior(PistonBehavior.DESTROY)));
    public static final BlockEntityType<VaneBlock.Turns> VANE_TURNS = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("cockerel_trophy"), FabricBlockEntityTypeBuilder.create(VaneBlock.Turns::new, VANE).build());

    /** A small lamp for the night: there is no flame in it, and it throws stars on the walls. */
    public static final Block NIGHT_LIGHT = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_night_light"),
        new NightLightBlock(FabricBlockSettings.create().mapColor(MapColor.PALE_YELLOW).strength(0.3F).sounds(BlockSoundGroup.LANTERN).nonOpaque().luminance(s -> 9).pistonBehavior(PistonBehavior.DESTROY)));

    /** Where a thing stands on the island that somebody sits by; and what becomes of such things in the morning. */
    public static final Block VIGIL = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_vigil"),
        new VigilBlock(FabricBlockSettings.create().strength(-1.0F, 3600000.0F).sounds(BlockSoundGroup.CANDLE).nonOpaque().dropsNothing().luminance(VigilBlock::light).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block EGG = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_egg"),
        new DreamtEggBlock(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(0.8F).sounds(BlockSoundGroup.STONE).nonOpaque().luminance(s -> 3).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block UNFADING = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_unfading_candle"),
        new UnfadingCandleBlock(FabricBlockSettings.create().mapColor(MapColor.PALE_YELLOW).strength(0.1F).sounds(BlockSoundGroup.CANDLE).nonOpaque().luminance(UnfadingCandleBlock::light).pistonBehavior(PistonBehavior.DESTROY)));
    public static final BlockEntityType<UnfadingCandleBlock.Burns> UNFADING_IS = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("quiet_unfading_candle"), FabricBlockEntityTypeBuilder.create(UnfadingCandleBlock.Burns::new, UNFADING).build());
    public static final Block GIANT = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_giant_crop"),
        new GiantCropBlock(FabricBlockSettings.create().mapColor(MapColor.DARK_GREEN).breakInstantly().sounds(BlockSoundGroup.CROP).nonOpaque().noCollision().pistonBehavior(PistonBehavior.DESTROY)));
    public static final BlockEntityType<GiantCropBlock.Was> GIANT_WAS = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("quiet_giant_crop"), FabricBlockEntityTypeBuilder.create(GiantCropBlock.Was::new, GIANT).build());

    public static final Item CHAIR_ITEM = item("quiet_chair", new BlockItem(CHAIR, new FabricItemSettings()));
    public static final Item THROWER_ITEM = item("quiet_pillow_thrower", new BlockItem(THROWER, new FabricItemSettings())), SINGER_ITEM = item("quiet_lullaby_box", new BlockItem(SINGER, new FabricItemSettings())),
        CAT_POST_ITEM = item("quiet_cat_cushion", new BlockItem(CAT_POST, new FabricItemSettings()));
    public static final Item NIGHT_LIGHT_ITEM = item("quiet_night_light", new BlockItem(NIGHT_LIGHT, new FabricItemSettings()));
    /** The chair of an old hand. */
    public static final Item FOLDING = item("quiet_folding_chair", new FoldingChairItem(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item EGG_ITEM = item("quiet_egg", new BlockItem(EGG, new FabricItemSettings().maxCount(1).rarity(Rarity.RARE))), UNFADING_ITEM = item("quiet_unfading_candle", new BlockItem(UNFADING, new FabricItemSettings().rarity(Rarity.UNCOMMON)));
    public static final Item TROPHY = item("cockerel_trophy", new com.windykindy49.dreamrift.item.MidnightItems.Trophy(VANE, new FabricItemSettings().rarity(Rarity.RARE), "dreamrift:first_cockerel"));
    /** The pillow off the chair, and what the moon leaves of those who are driven off: they are only of the island, and nobody ever has them elsewhere. */
    public static final Item PILLOW = Registry.register(Registries.ITEM, Dreamrift.id("quiet_pillow"), new PillowItem(new FabricItemSettings().maxCount(1)));
    public static final Item MOONLIGHT = Registry.register(Registries.ITEM, Dreamrift.id("quiet_moonlight"), new Item(new FabricItemSettings().rarity(Rarity.UNCOMMON)));

    public static final EntityType<SeatEntity> SEAT = entity("quiet_seat",
        FabricEntityTypeBuilder.<SeatEntity>create(SpawnGroup.MISC, SeatEntity::new).dimensions(EntityDimensions.fixed(0.1F, 0.1F)).trackRangeBlocks(64).disableSaving().disableSummon());
    /** The plush giant: who he is, and how he is carried under one's arm. */
    public static final EntityType<PlushEntity> PLUSH = entity("quiet_plush_giant",
        FabricEntityTypeBuilder.<PlushEntity>create(SpawnGroup.MISC, PlushEntity::new).dimensions(EntityDimensions.changing(1.45F, 2.3F)).trackRangeBlocks(80));
    public static final Item PLUSH_ITEM = item("quiet_plush_giant", new PlushItem(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    /** Whoever sleeps on the island. */
    public static final EntityType<WardEntity> WARD = entity("quiet_ward",
        FabricEntityTypeBuilder.<WardEntity>create(SpawnGroup.MISC, WardEntity::new).dimensions(EntityDimensions.changing(1.3F, 0.75F)).trackRangeBlocks(96).trackedUpdateRate(2).disableSaving().disableSummon());
    public static final EntityType<LightEntity> LIGHT = entity("quiet_light",
        FabricEntityTypeBuilder.<LightEntity>create(SpawnGroup.MISC, LightEntity::new).dimensions(EntityDimensions.fixed(0.3F, 0.3F)).trackRangeBlocks(48).trackedUpdateRate(4).disableSaving().disableSummon());

    /** Those who come. */
    public static final EntityType<WatcherEntity> SLEEPLESS = entity("quiet_sleepless",
        FabricEntityTypeBuilder.<WatcherEntity>create(SpawnGroup.MONSTER, WatcherEntity::new).dimensions(EntityDimensions.changing(0.6F, 1.95F)).trackRangeBlocks(80).trackedUpdateRate(2).disableSaving().fireImmune());
    public static final EntityType<MosquitoEntity> MOSQUITO = entity("quiet_mosquito",
        FabricEntityTypeBuilder.<MosquitoEntity>create(SpawnGroup.MONSTER, MosquitoEntity::new).dimensions(EntityDimensions.changing(0.75F, 0.75F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving().fireImmune());
    public static final EntityType<DropEntity> DROP = entity("quiet_drop",
        FabricEntityTypeBuilder.<DropEntity>create(SpawnGroup.MONSTER, DropEntity::new).dimensions(EntityDimensions.changing(0.7F, 0.8F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving().fireImmune());

    public static final EntityType<CreakEntity> CREAK = entity("quiet_creak",
        FabricEntityTypeBuilder.<CreakEntity>create(SpawnGroup.MONSTER, CreakEntity::new).dimensions(EntityDimensions.changing(0.6F, 1.9F)).trackRangeBlocks(80).trackedUpdateRate(2).disableSaving().fireImmune());
    public static final EntityType<DraughtEntity> DRAUGHT = entity("quiet_draught",
        FabricEntityTypeBuilder.<DraughtEntity>create(SpawnGroup.MONSTER, DraughtEntity::new).dimensions(EntityDimensions.changing(0.6F, 0.9F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving().fireImmune());
    public static final EntityType<ShadowEntity> SHADOW = entity("quiet_shadow",
        FabricEntityTypeBuilder.<ShadowEntity>create(SpawnGroup.MONSTER, ShadowEntity::new).dimensions(EntityDimensions.changing(0.9F, 0.5F)).trackRangeBlocks(80).trackedUpdateRate(2).disableSaving().fireImmune());
    public static final EntityType<ThoughtEntity> THOUGHT = entity("quiet_thought",
        FabricEntityTypeBuilder.<ThoughtEntity>create(SpawnGroup.MONSTER, ThoughtEntity::new).dimensions(EntityDimensions.changing(0.5F, 0.5F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving().fireImmune());
    public static final EntityType<AlarmEntity> ALARM = entity("quiet_alarm",
        FabricEntityTypeBuilder.<AlarmEntity>create(SpawnGroup.MONSTER, AlarmEntity::new).dimensions(EntityDimensions.changing(0.6F, 0.85F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving().fireImmune());
    /** Those who come for things: one who is cold himself, and two who are hungry. */
    public static final EntityType<ChillEntity> CHILL = entity("quiet_chill",
        FabricEntityTypeBuilder.<ChillEntity>create(SpawnGroup.MONSTER, ChillEntity::new).dimensions(EntityDimensions.changing(0.65F, 1.95F)).trackRangeBlocks(80).trackedUpdateRate(2).disableSaving().fireImmune());
    public static final EntityType<MothEntity> MOTH = entity("quiet_moth",
        FabricEntityTypeBuilder.<MothEntity>create(SpawnGroup.MONSTER, MothEntity::new).dimensions(EntityDimensions.changing(0.6F, 0.6F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving().fireImmune());
    public static final EntityType<SnailEntity> SNAIL = entity("quiet_snail",
        FabricEntityTypeBuilder.<SnailEntity>create(SpawnGroup.MONSTER, SnailEntity::new).dimensions(EntityDimensions.changing(0.95F, 1.05F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving().fireImmune());
    /** And who comes out of an egg out of a dream. */
    public static final EntityType<DawnChickEntity> CHICK = entity("quiet_dawn_chick",
        FabricEntityTypeBuilder.<DawnChickEntity>create(SpawnGroup.CREATURE, DawnChickEntity::new).dimensions(EntityDimensions.changing(0.4F, 0.72F)).trackRangeBlocks(64).trackedUpdateRate(2));
    /** He who ends the night. */
    public static final EntityType<CockerelEntity> COCKEREL = entity("quiet_cockerel",
        FabricEntityTypeBuilder.<CockerelEntity>create(SpawnGroup.MONSTER, CockerelEntity::new).dimensions(EntityDimensions.changing(2.0F, 4.3F)).trackRangeBlocks(128).trackedUpdateRate(1).disableSaving().fireImmune());
    public static final EntityType<WatchCatEntity> WATCH_CAT = entity("quiet_watch_cat",
        FabricEntityTypeBuilder.<WatchCatEntity>create(SpawnGroup.CREATURE, WatchCatEntity::new).dimensions(EntityDimensions.changing(0.6F, 0.7F)).trackRangeBlocks(64).trackedUpdateRate(2));
    public static final EntityType<WatchmanEntity> WATCHMAN = entity("quiet_watchman",
        FabricEntityTypeBuilder.<WatchmanEntity>create(SpawnGroup.CREATURE, WatchmanEntity::new).dimensions(EntityDimensions.changing(0.7F, 2.0F)).trackRangeBlocks(64).trackedUpdateRate(2));
    /** A pillow in the air. */
    public static final EntityType<PillowShotEntity> SHOT = entity("quiet_pillow_shot",
        FabricEntityTypeBuilder.<PillowShotEntity>create(SpawnGroup.MISC, PillowShotEntity::new).dimensions(EntityDimensions.fixed(0.55F, 0.4F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving().disableSummon());
    /** And one who comes for nobody, but at four in the morning. */
    public static final EntityType<RushCatEntity> CAT = entity("quiet_cat",
        FabricEntityTypeBuilder.<RushCatEntity>create(SpawnGroup.CREATURE, RushCatEntity::new).dimensions(EntityDimensions.changing(0.6F, 0.7F)).trackRangeBlocks(80).trackedUpdateRate(2).disableSaving());

    /** The letters over a sleeper; the dark that comes up where they come from, and the stain where one of them goes into a wall; moonlight; a feather. */
    public static final DefaultParticleType LETTER = particle("quiet_letter"), MIST = particle("quiet_mist"), MOON = particle("quiet_moon"), FEATHER = particle("quiet_feather"), WET = particle("quiet_wet"),
        STREAK = particle("quiet_streak"), FLUFF = particle("quiet_fluff"), SCRAP = particle("quiet_scrap"), PLUME = particle("quiet_plume"), SPOT = particle("quiet_spot"), RIPPLE = particle("quiet_ripple");

    public static final SoundEvent NODS_OFF = sound("quiet.nods_off"), STROKE = sound("quiet.stroke"), TICKS_BACK = sound("quiet.ticks_back"), IRON_NODS = sound("quiet.golem.nod"), IRON_GROANS = sound("quiet.golem.groan"), IRON_TURNS = sound("quiet.golem.turn"), RUSTS = sound("quiet.golem.rust"),
        POLISHES = sound("quiet.golem.polish"), PLUSH_SIGHS = sound("entity.quiet_plush_giant.sigh"), PLUSH_SEAMS = sound("entity.quiet_plush_giant.seam"), PLUSH_HUGS = sound("entity.quiet_plush_giant.hug"), PLUSH_STEPS = sound("entity.quiet_plush_giant.step"), GATE = sound("quiet.gate"), STIRS = sound("quiet.stirs"), MUMBLES = sound("quiet.mumbles"), TUCK = sound("quiet.tuck"),
        ROCK = sound("quiet.rock"), WHIMPER = sound("quiet.whimper"), WAKES = sound("quiet.wakes"), MORNING = sound("quiet.morning"), BREATH = sound("quiet.breath"), BREATH_OUT = sound("quiet.breath_out"), SNORE = sound("quiet.snore"), WHISTLE = sound("quiet.whistle"), MELT = sound("quiet.melt"),
        SEEP = sound("quiet.seep"), LIT = sound("quiet.lit"), DIM = sound("quiet.dim"), LIGHT_TAKEN = sound("quiet.light"), PUFF = sound("item.quiet_pillow.puff"), SITS = sound("block.quiet_chair.sit");
    public static final SoundEvent WHISPER = sound("entity.quiet_sleepless.whisper"), WHINE = sound("entity.quiet_mosquito.whine"), BITE = sound("entity.quiet_mosquito.bite"), SQUASHED = sound("entity.quiet_mosquito.death"),
        PLIP = sound("entity.quiet_drop.plip"), BURST = sound("entity.quiet_drop.death"),
        CREAKS = sound("entity.quiet_creak.step"), CRACKS = sound("entity.quiet_creak.hurt"), SOUGHS = sound("entity.quiet_draught.sough"), WHISTLES = sound("entity.quiet_draught.whistle"),
        BLOWS_OUT = sound("entity.quiet_draught.blow"), SLAMS = sound("entity.quiet_draught.slam"), RATTLES = sound("entity.quiet_draught.rattle"), WEIGHS_DOWN = sound("entity.quiet_shadow.sit"),
        BREATHES_HEAVILY = sound("entity.quiet_shadow.breath"), SHRINKS = sound("entity.quiet_shadow.shrink"), THROUGH = sound("entity.quiet_shadow.through"), THINKS = sound("entity.quiet_thought.mutter"),
        UNRAVELS = sound("entity.quiet_thought.unravel"), UNDONE = sound("entity.quiet_thought.undone"), BREAKS_UP = sound("entity.quiet_thought.break"), TICK = sound("entity.quiet_alarm.tick"),
        TOCK = sound("entity.quiet_alarm.tock"), RINGS = sound("entity.quiet_alarm.ring"), SPRING = sound("entity.quiet_alarm.spring"), CLATTER = sound("entity.quiet_alarm.clatter"),
        SMOTHERED = sound("entity.quiet_alarm.smother"), GALLOPS = sound("entity.quiet_cat.gallop");
    public static final SoundEvent BURSTS = sound("entity.quiet_pillow_shot.burst"), RATTLING = sound("item.quiet_rattle.shake"), TWANGS = sound("block.quiet_pillow_thrower.shoot"), SINGER_WINDS = sound("block.quiet_lullaby_box.wind"), SINGER_FULL = sound("block.quiet_lullaby_box.full"),
        SINGER_SINGS = sound("block.quiet_lullaby_box.sing"), SINGER_ENDS = sound("block.quiet_lullaby_box.end"), CLAPPER = sound("entity.quiet_watchman.clapper"), CART = sound("entity.quiet_watchman.cart"),
        MAN_YES = sound("entity.quiet_watchman.yes"), MAN_NO = sound("entity.quiet_watchman.no"), MAN_SAYS = sound("entity.quiet_watchman.ambient"), COINS = sound("item.quiet_silver_hour.clink"), FIRM = sound("quiet.firm"), THROWN = sound("entity.quiet_pillow_shot.throw"), CATCHES = sound("entity.quiet_pillow_shot.catch"),
        COCK_WINGS = sound("entity.quiet_cockerel.wings"), COCK_BREATH = sound("entity.quiet_cockerel.breath"), COCK_CROWS = sound("entity.quiet_cockerel.crow"), COCK_LANDS = sound("entity.quiet_cockerel.land"),
        COCK_FALLS = sound("entity.quiet_cockerel.fall"), COCK_CLUCK = sound("entity.quiet_cockerel.ambient"), COCK_STEP = sound("entity.quiet_cockerel.step"), COCK_AIMS = sound("entity.quiet_cockerel.aim"),
        COCK_PECKS = sound("entity.quiet_cockerel.peck"), COCK_CHOKES = sound("entity.quiet_cockerel.choke"), COCK_DROWSES = sound("entity.quiet_cockerel.drowse"), COCK_SPITS = sound("entity.quiet_cockerel.spit"),
        COCK_NOOSE = sound("entity.quiet_cockerel.noose"), COCK_RUFFLES = sound("entity.quiet_cockerel.ruffle"), COCK_HURT = sound("entity.quiet_cockerel.hurt"), COCK_BEATEN = sound("entity.quiet_cockerel.death"),
        COCK_SUN = sound("entity.quiet_cockerel.sun"), COCK_OWN = sound("entity.quiet_cockerel.own"), VANE_CROWS = sound("block.cockerel_trophy.crow"), VANE_TURN = sound("block.cockerel_trophy.turn");
    public static final SoundEvent TEETH = sound("entity.quiet_chill.teeth"), SHIVERS = sound("entity.quiet_chill.ambient"), ICY_STEP = sound("entity.quiet_chill.step"), CHILL_HURT = sound("entity.quiet_chill.hurt"),
        SHATTERS = sound("entity.quiet_chill.death"), SIGHS = sound("entity.quiet_chill.sigh"), THAWS = sound("entity.quiet_chill.thaw"),
        FLUTTERS = sound("entity.quiet_moth.flutter"), MUNCHES = sound("entity.quiet_moth.eat"), MOTH_HURT = sound("entity.quiet_moth.hurt"), MOTH_DUST = sound("entity.quiet_moth.death"),
        SNAIL_SLIDES = sound("entity.quiet_snail.slide"), SNAIL_HIDES = sound("entity.quiet_snail.hide"), SNAIL_KNOCK = sound("entity.quiet_snail.knock"), SNAIL_PLOP = sound("entity.quiet_snail.pick_up"),
        SNAIL_HURT = sound("entity.quiet_snail.hurt"), SNAIL_FALLS_IN = sound("entity.quiet_snail.death"),
        CHICK_PEEPS = sound("entity.quiet_dawn_chick.ambient"), CHICK_HAPPY = sound("entity.quiet_dawn_chick.happy"), CHICK_WARNS = sound("entity.quiet_dawn_chick.warn"), CHICK_CROWS = sound("entity.quiet_dawn_chick.crow"),
        CHICK_HURT = sound("entity.quiet_dawn_chick.hurt"), HATCHES = sound("block.quiet_egg.hatch"), EGG_PEEPS = sound("block.quiet_egg.peep"), EGG_TAPS = sound("block.quiet_egg.tap"), EGG_CRACKS = sound("block.quiet_egg.crack"),
        EGG_BEATS = sound("block.quiet_egg.beat"), SPUTTERS = sound("quiet.candle.sputter"), HISSES = sound("quiet.candle.hiss"), TRIMS = sound("quiet.candle.trim"), STEADIES = sound("block.quiet_unfading_candle.steady"), GROWS = sound("block.quiet_giant_crop.grow");
    /** The lullaby: all of it is played at once, each by somebody else, and who is heard says how deep the sleep is. The last but one is only the clock, and the last a drum, for when somebody comes at the end of the night. */
    public static final SoundEvent[] LULLABY = {sound("quiet.lullaby.box"), sound("quiet.lullaby.harp"), sound("quiet.lullaby.bow"), sound("quiet.lullaby.hum"), sound("quiet.lullaby.bells"), sound("quiet.lullaby.clock"), sound("quiet.lullaby.drum")};
    public static final SoundEvent AIR = sound("quiet.air");

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, Dreamrift.id("part_3_quiet"), FabricItemGroup.builder()
        .displayName(Text.translatable("itemGroup.dreamrift.quiet")).icon(() -> new ItemStack(CHAIR_ITEM)).entries((context, entries) -> ALL.forEach(entries::add)).build());

    private QuietThings() {
    }

    static Item item(String name, Item item) {
        ALL.add(item);
        return Registry.register(Registries.ITEM, Dreamrift.id(name), item);
    }

    private static <T extends Entity> EntityType<T> entity(String name, FabricEntityTypeBuilder<T> type) {
        return Registry.register(Registries.ENTITY_TYPE, Dreamrift.id(name), type.build());
    }

    private static DefaultParticleType particle(String name) {
        return Registry.register(Registries.PARTICLE_TYPE, Dreamrift.id(name), FabricParticleTypes.simple());
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    static void init() {
        FabricDefaultAttributeRegistry.register(SLEEPLESS, WatcherEntity.attributes());
        FabricDefaultAttributeRegistry.register(MOSQUITO, MosquitoEntity.attributes());
        FabricDefaultAttributeRegistry.register(PLUSH, PlushEntity.attributes());
        FabricDefaultAttributeRegistry.register(DROP, DropEntity.attributes());
        FabricDefaultAttributeRegistry.register(CREAK, CreakEntity.attributes());
        FabricDefaultAttributeRegistry.register(DRAUGHT, DraughtEntity.attributes());
        FabricDefaultAttributeRegistry.register(SHADOW, ShadowEntity.attributes());
        FabricDefaultAttributeRegistry.register(THOUGHT, ThoughtEntity.attributes());
        FabricDefaultAttributeRegistry.register(ALARM, AlarmEntity.attributes());
        FabricDefaultAttributeRegistry.register(CAT, RushCatEntity.attributes());
        FabricDefaultAttributeRegistry.register(COCKEREL, CockerelEntity.attributes());
        FabricDefaultAttributeRegistry.register(CHILL, ChillEntity.attributes());
        FabricDefaultAttributeRegistry.register(MOTH, MothEntity.attributes());
        FabricDefaultAttributeRegistry.register(SNAIL, SnailEntity.attributes());
        FabricDefaultAttributeRegistry.register(CHICK, DawnChickEntity.attributes());
        FabricDefaultAttributeRegistry.register(WATCHMAN, WatchmanEntity.attributes());
        FabricDefaultAttributeRegistry.register(WATCH_CAT, WatchCatEntity.attributes());
        QuietGear.init();
        QuietMore.init();
    }

    /** A draught is gone: a few streaks of it, and what it carried comes down. */
    public static void wisps(ServerWorld world, Entity e) {
        world.spawnParticles(FLUFF, e.getX(), e.getBodyY(0.5), e.getZ(), 10, 0.4, 0.3, 0.4, 0.05);
        world.spawnParticles(SCRAP, e.getX(), e.getBodyY(0.5), e.getZ(), 6, 0.4, 0.3, 0.4, 0.05);
    }

    /** One of them is no more: what was dark goes up like mist. */
    static void melt(ServerWorld world, Entity e) {
        world.spawnParticles(MIST, e.getX(), e.getBodyY(0.5), e.getZ(), 14, e.getWidth() * 0.4, e.getHeight() * 0.3, e.getWidth() * 0.4, 0.02);
        world.playSound(null, e.getX(), e.getY(), e.getZ(), MELT, SoundCategory.HOSTILE, 0.7F, 0.9F + world.random.nextFloat() * 0.2F);
    }
}
