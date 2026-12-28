package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import com.windykindy49.dreamrift.deep.entity.AnchormanEntity;
import com.windykindy49.dreamrift.deep.entity.AnglerEntity;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.BundleEntity;
import com.windykindy49.dreamrift.deep.entity.DiverEntity;
import com.windykindy49.dreamrift.deep.entity.FallenWhaleEntity;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.deep.entity.GoldfishEntity;
import com.windykindy49.dreamrift.deep.entity.HarpoonEntity;
import com.windykindy49.dreamrift.deep.entity.HookEntity;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import com.windykindy49.dreamrift.deep.entity.LampJellyEntity;
import com.windykindy49.dreamrift.deep.entity.LettersEntity;
import com.windykindy49.dreamrift.deep.entity.LidEntity;
import com.windykindy49.dreamrift.deep.entity.LooseDreamEntity;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
import com.windykindy49.dreamrift.deep.entity.SilenceEntity;
import com.windykindy49.dreamrift.deep.entity.SparkEntity;
import com.windykindy49.dreamrift.deep.entity.StatueEntity;
import com.windykindy49.dreamrift.deep.entity.TailorFishEntity;
import com.windykindy49.dreamrift.deep.entity.TearEntity;
import com.windykindy49.dreamrift.deep.entity.ThoughtEntity;
import com.windykindy49.dreamrift.deep.entity.TrainEntity;
import com.windykindy49.dreamrift.deep.entity.WithinEntity;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import com.windykindy49.dreamrift.deep.item.DeepTools;
import com.windykindy49.dreamrift.registry.ModSoundGroups;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.GlassBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.TallBlockItem;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/** Every block, thing and creature of the chapter. Their names all begin with deep_. */
public final class DeepThings {
    /** What may be taken out in the open water, what may be set down there, and what the grass grows in. */
    public static final TagKey<Block> GATHER = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("deep_gather")), SETS = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("deep_sets")),
        GRASS_BED = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("deep_grass_bed")),
        /** The ground itself: whoever builds may dig it. */
        DIGS = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("deep_digs"));
    /** What was gathered: it stays on the bottom when one has forgotten the way. */
    public static final TagKey<Item> FOUND = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("deep_found"));
    private static final List<ItemStack> SHOWN = new ArrayList<>();
    private static final BlockSetType BRASS_SET = new BlockSetType("dreamrift_brass", true, ModSoundGroups.BRASS, DeepSounds.HATCH_SHUT, DeepSounds.HATCH_OPEN, DeepSounds.HATCH_SHUT, DeepSounds.HATCH_OPEN,
        DeepSounds.BELL_LEVER, DeepSounds.BELL_LEVER, DeepSounds.BELL_LEVER, DeepSounds.BELL_LEVER);

    private static FabricBlockSettings of(MapColor color, float strength, BlockSoundGroup sounds) {
        return FabricBlockSettings.create().mapColor(color).strength(strength).sounds(sounds);
    }

    private static FabricBlockSettings clear(FabricBlockSettings s) {
        return s.nonOpaque().allowsSpawning((a, b, c, d) -> false).solidBlock((a, b, c) -> false).suffocates((a, b, c) -> false).blockVision((a, b, c) -> false);
    }

    private static <T extends Block> T block(String name, T block) {
        return Registry.register(Registries.BLOCK, Dreamrift.id("deep_" + name), block);
    }

    // ---- the ground
    public static final Block SILT = block("silt", new Block(of(MapColor.LIGHT_BLUE_GRAY, 0.5F, DeepSounds.SILT)));
    public static final Block PALE_SILT = block("pale_silt", new Block(of(MapColor.OFF_WHITE, 0.5F, DeepSounds.SILT)));
    public static final Block SOD = block("sod", new Block(of(MapColor.DARK_AQUA, 0.6F, DeepSounds.SOD)));
    public static final Block SHELLSTONE = block("shellstone", new Block(of(MapColor.PALE_YELLOW, 1.2F, DeepSounds.SHELLS)));
    public static final Block GRASS = block("grass", new DeepBlocks.Grass(of(MapColor.CYAN, 0.0F, ModSoundGroups.FOLIAGE).noCollision().ticksRandomly().breakInstantly().offset(AbstractBlock.OffsetType.XZ)
        .luminance(s -> s.get(DeepBlocks.Grass.AGE) == 3 ? 7 : s.get(DeepBlocks.Grass.AGE) == 2 ? 3 : 0).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block RIBBON = block("ribbon", new DeepBlocks.Ribbon(of(MapColor.DARK_GREEN, 0.0F, ModSoundGroups.FOLIAGE).noCollision().breakInstantly().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block CLAM = block("clam", new DeepBlocks.Clam(of(MapColor.TERRACOTTA_WHITE, 1.5F, DeepSounds.SHELLS).nonOpaque().ticksRandomly().luminance(s -> s.get(DeepBlocks.Clam.OPEN) && s.get(DeepBlocks.Clam.PEARL) ? 6 : 0)));
    public static final Block LOST = block("lost", new DeepBlocks.Lost(of(MapColor.CLEAR, 0.1F, ModSoundGroups.WEAVE).nonOpaque().noCollision().luminance(s -> s.get(DeepBlocks.Lost.KIND) == DeepBlocks.Lost.HERS ? 9 : 2).pistonBehavior(PistonBehavior.DESTROY)));
    // ---- the water
    public static final Block SURFACE = block("surface", new DeepBlocks.Film(clear(of(MapColor.WATER_BLUE, -1.0F, DeepSounds.SKIN)).noCollision().dropsNothing().pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block FILM = block("film", new DeepBlocks.Film(clear(of(MapColor.WATER_BLUE, -1.0F, DeepSounds.SKIN)).noCollision().dropsNothing().luminance(s -> 3).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block GLOW = block("glow", new DeepBlocks.Glow(clear(of(MapColor.CLEAR, -1.0F, DeepSounds.SKIN)).noCollision().dropsNothing().replaceable().luminance(s -> s.get(DeepBlocks.Glow.LEVEL))));
    // ---- for those who build
    public static final Block SHELLSTONE_BRICKS = block("shellstone_bricks", new Block(of(MapColor.PALE_YELLOW, 1.8F, DeepSounds.SHELLS).requiresTool()));
    public static final Block SHELLSTONE_STAIRS = block("shellstone_brick_stairs", new StairsBlock(SHELLSTONE_BRICKS.getDefaultState(), of(MapColor.PALE_YELLOW, 1.8F, DeepSounds.SHELLS).requiresTool()));
    public static final Block SHELLSTONE_SLAB = block("shellstone_brick_slab", new SlabBlock(of(MapColor.PALE_YELLOW, 1.8F, DeepSounds.SHELLS).requiresTool()));
    public static final Block SHELLSTONE_WALL = block("shellstone_brick_wall", new WallBlock(of(MapColor.PALE_YELLOW, 1.8F, DeepSounds.SHELLS).requiresTool()));
    public static final Block PEARL_TILE = block("pearl_tile", new Block(of(MapColor.OFF_WHITE, 1.5F, DeepSounds.SHELLS).requiresTool()));
    public static final Block BRASS_PLATING = block("brass_plating", new Block(of(MapColor.GOLD, 2.5F, ModSoundGroups.BRASS).requiresTool()));
    public static final Block COPPER_PLATING = block("copper_plating", new Block(of(MapColor.ORANGE, 2.5F, ModSoundGroups.BRASS).requiresTool()));
    public static final Block PORTHOLE = block("porthole", new GlassBlock(clear(of(MapColor.GOLD, 1.5F, ModSoundGroups.BRASS))));
    public static final Block WINDOW = block("window", new DeepBlocks.Window(clear(of(MapColor.YELLOW, 0.8F, ModSoundGroups.CRYSTAL)).luminance(s -> 12)));
    public static final Block GLASS = block("glass", new GlassBlock(clear(of(MapColor.LIGHT_BLUE, 0.6F, ModSoundGroups.CRYSTAL))));
    public static final Block PIPE = block("pipe", new Rod(of(MapColor.GOLD, 2.0F, ModSoundGroups.BRASS).requiresTool().nonOpaque(), 4.0));
    public static final Block CHAIN = block("chain", new Rod(of(MapColor.IRON_GRAY, 4.0F, DeepSounds.LINKS).requiresTool().nonOpaque(), 4.0));
    public static final Block HATCH = block("hatch", new DoorBlock(clear(of(MapColor.GOLD, 3.0F, ModSoundGroups.BRASS)).requiresTool().pistonBehavior(PistonBehavior.DESTROY), BRASS_SET));
    public static final Block LAMP = block("lamp", new DeepBlocks.Lamp(clear(of(MapColor.YELLOW, 1.0F, ModSoundGroups.BRASS)).luminance(s -> 15)));
    public static final Block SETTING = block("table_setting", new DeepBlocks.Setting(clear(of(MapColor.WHITE, 0.1F, DeepSounds.CHINA)).luminance(s -> s.get(DeepBlocks.Setting.KIND) == 2 ? 6 : 0).pistonBehavior(PistonBehavior.DESTROY)));
    // ---- the diver's own
    public static final Block BUOY = block("buoy", new DeepBlocks.Buoy(clear(of(MapColor.RED, 0.8F, ModSoundGroups.BRASS)).luminance(s -> 14)));
    public static final Block DOME_HEART = block("dome_heart", new DeepBlocks.DomeHeart(clear(of(MapColor.GOLD, -1.0F, ModSoundGroups.BRASS)).dropsNothing().luminance(s -> 15).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block PHOTO_TABLE = block("photo_table", new DeepBlocks.PhotoTable(clear(of(MapColor.OAK_TAN, 1.5F, ModSoundGroups.DREAMWOOD)).luminance(s -> 5)));
    public static final Block FRAME = block("frame", new DeepBlocks.Frame(clear(of(MapColor.GOLD, 0.4F, ModSoundGroups.DREAMWOOD)).noCollision().pistonBehavior(PistonBehavior.DESTROY)));
    public static final BlockEntityType<DeepBlocks.Holder> HOLDER = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("deep_holder"), FabricBlockEntityTypeBuilder.create(DeepBlocks.Holder::new, PHOTO_TABLE, FRAME).build());

    // ---- what only the arm lifts
    private static Block find(String name, int kind, MapColor color, BlockSoundGroup sounds, VoxelShape shape) {
        return block(name, new DeepBlocks.Find(clear(of(color, 1.5F, sounds)).pistonBehavior(PistonBehavior.BLOCK), kind, shape));
    }

    public static final Block FIGUREHEAD = find("figurehead", DeepBlocks.Find.FIGURE, MapColor.OAK_TAN, ModSoundGroups.DREAMWOOD, Block.createCuboidShape(2.0, 0.0, 1.0, 14.0, 24.0, 15.0));
    public static final Block SHIP_BELL = find("ship_bell", DeepBlocks.Find.BELL, MapColor.GOLD, ModSoundGroups.BRASS, Block.createCuboidShape(1.0, 0.0, 4.0, 15.0, 16.0, 12.0));
    public static final Block TALL_CLOCK = find("tall_clock", DeepBlocks.Find.CLOCK, MapColor.SPRUCE_BROWN, ModSoundGroups.DREAMWOOD, Block.createCuboidShape(2.0, 0.0, 3.0, 14.0, 24.0, 13.0));
    public static final Block PIANO = block("piano", new DeepBlocks.Piano(clear(of(MapColor.BLACK, 1.5F, ModSoundGroups.DREAMWOOD)).pistonBehavior(PistonBehavior.BLOCK), DeepBlocks.Find.PIANO, net.minecraft.util.shape.VoxelShapes.union(
        Block.createCuboidShape(-5.0, 0.0, 0.0, 21.0, 14.5, 14.0), Block.createCuboidShape(-3.0, 8.0, 14.0, 21.0, 14.5, 20.0), Block.createCuboidShape(1.0, 8.0, 20.0, 21.0, 14.5, 25.0), Block.createCuboidShape(6.0, 0.0, 25.0, 21.0, 14.5, 31.0))));
    public static final Block SHIP_WHEEL = find("ship_wheel", DeepBlocks.Find.WHEEL, MapColor.OAK_TAN, ModSoundGroups.DREAMWOOD, Block.createCuboidShape(1.0, 0.0, 4.0, 15.0, 20.0, 12.0));

    // ---- the Forest of Anchors, and what stands alone in the Silence
    public static final Block SILVER_SILT = block("silver_silt", new Block(of(MapColor.LIGHT_GRAY, 0.5F, DeepSounds.SILT)));
    public static final Block BLACK_SILT = block("black_silt", new Block(of(MapColor.BLACK, 0.5F, DeepSounds.SILT)));
    public static final Block ANCHOR_IRON = block("anchor_iron", new Block(of(MapColor.IRON_GRAY, 4.0F, DeepSounds.LINKS).requiresTool()));
    public static final Block TETHER = block("tether", new AnchorBlocks.Tether(of(MapColor.IRON_GRAY, 1.5F, DeepSounds.LINKS).requiresTool().nonOpaque()));
    public static final Block DREAM = block("dream", new AnchorBlocks.Dream(clear(of(MapColor.LIGHT_BLUE_GRAY, 0.6F, ModSoundGroups.CRYSTAL)).luminance(s -> 10).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block ANCHOR = block("anchor", new AnchorBlocks.Anchor(of(MapColor.IRON_GRAY, 3.0F, DeepSounds.LINKS).requiresTool().nonOpaque().luminance(s -> s.get(AnchorBlocks.Anchor.FREE) ? 5 : 0)));
    public static final Block PEARL_TABLE = block("pearl_table", new com.windykindy49.dreamrift.deep.block.PearlTable(clear(of(MapColor.OFF_WHITE, 2.5F, DeepSounds.SHELLS)).luminance(s -> 6)));
    public static final BlockEntityType<com.windykindy49.dreamrift.deep.block.PearlTable.Shell> SHELL_ON_FOOT = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("deep_pearl_table"),
        FabricBlockEntityTypeBuilder.create(com.windykindy49.dreamrift.deep.block.PearlTable.Shell::new, PEARL_TABLE).build());
    public static final Block LEDGER = block("ledger", new AnchorBlocks.Ledger(clear(of(MapColor.SPRUCE_BROWN, 1.5F, ModSoundGroups.DREAMWOOD))));
    public static final Block PHONE = block("phone", new AnchorBlocks.Phone(clear(of(MapColor.BLACK, 1.5F, ModSoundGroups.DREAMWOOD)).pistonBehavior(PistonBehavior.BLOCK)));

    // ---- the sea under the sea: letters that nobody has read
    public static final Block DRIFT = block("drift", new Block(of(MapColor.OFF_WHITE, 0.4F, DeepSounds.PAPER).burnable()));
    public static final Block DRIFT_LAYER = block("drift_layer", new BottomBlocks.Layer(of(MapColor.OFF_WHITE, 0.1F, DeepSounds.PAPER).burnable().replaceable().notSolid().blockVision((s, w, p) -> s.get(net.minecraft.block.SnowBlock.LAYERS) >= 8).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block PAPER_ICE = block("paper_ice", new GlassBlock(clear(of(MapColor.PALE_YELLOW, 0.5F, ModSoundGroups.CRYSTAL)).luminance(s -> 4)));
    public static final Block PAPER_LEAVES = block("paper_leaves", new BottomBlocks.Leaves(clear(of(MapColor.OFF_WHITE, 0.2F, DeepSounds.PAPER).burnable()).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block ENVELOPE = block("envelope", new BottomBlocks.Envelope(clear(of(MapColor.OFF_WHITE, -1.0F, DeepSounds.PAPER)).noCollision().dropsNothing().luminance(s -> 7).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block MAILBOX = block("mailbox", new BottomBlocks.Mailbox(clear(of(MapColor.BLUE, 1.5F, ModSoundGroups.BRASS)).luminance(s -> s.get(BottomBlocks.Mailbox.FULL) ? 6 : 0)));
    // ---- the one who sleeps
    public static final Block SKIN = block("skin", new BottomBlocks.Skin(of(MapColor.TERRACOTTA_YELLOW, 0.8F, DeepSounds.VELVET)));
    public static final Block LINEN = block("linen", new BottomBlocks.Linen(of(MapColor.OFF_WHITE, 0.6F, DeepSounds.VELVET).burnable()));
    public static final Block FLANNEL = block("flannel", new BottomBlocks.Flannel(of(MapColor.BLUE, 0.6F, DeepSounds.VELVET).burnable()));
    public static final Block HAIR = block("hair", new BottomBlocks.Hair(of(MapColor.TERRACOTTA_BROWN, 0.6F, DeepSounds.VELVET).burnable()));
    public static final Block STITCH = block("stitch", new BottomBlocks.Stitch(of(MapColor.GREEN, 0.6F, DeepSounds.VELVET).burnable()));
    public static final Block PIPING = block("piping", new Block(of(MapColor.GOLD, 0.6F, DeepSounds.VELVET).burnable()));
    public static final Block BEARS = block("bears", new BottomBlocks.Bears(clear(of(MapColor.CLEAR, -1.0F, DeepSounds.VELVET)).dropsNothing().pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block LULLABY_BELL = block("lullaby_bell", new BottomBlocks.LullabyBell(clear(of(MapColor.GOLD, 2.0F, ModSoundGroups.BRASS)).luminance(s -> 5)));
    public static final Block FOLDED = block("folded", new BottomBlocks.Folded(clear(of(MapColor.PURPLE, 0.6F, DeepSounds.VELVET)).luminance(s -> 7).pistonBehavior(PistonBehavior.DESTROY)));
    public static final BlockEntityType<BottomBlocks.Rung> RUNG = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("deep_lullaby_bell"), FabricBlockEntityTypeBuilder.create(BottomBlocks.Rung::new, LULLABY_BELL).build());

    // ---- creatures and what floats
    private static <T extends Entity> EntityType<T> entity(String name, SpawnGroup group, EntityType.EntityFactory<T> how, float wide, float high, int far, int every) {
        return Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("deep_" + name), FabricEntityTypeBuilder.create(group, how).dimensions(EntityDimensions.fixed(wide, high)).trackRangeBlocks(far).trackedUpdateRate(every)
            .fireImmune().build());
    }

    public static final EntityType<BellEntity> BELL = entity("bell", SpawnGroup.MISC, BellEntity::new, 3.4F, 4.0F, 256, 2);
    public static final EntityType<BundleEntity> BUNDLE = entity("bundle", SpawnGroup.MISC, BundleEntity::new, 0.7F, 0.7F, 96, 20);
    public static final EntityType<FerrywomanEntity> FERRYWOMAN = entity("ferrywoman", SpawnGroup.MISC, FerrywomanEntity::new, 0.7F, 1.6F, 96, 3);
    public static final EntityType<LampJellyEntity> LAMP_JELLY = entity("lamp_jelly", SpawnGroup.MISC, LampJellyEntity::new, 0.9F, 1.5F, 96, 3);
    public static final EntityType<LettersEntity> LETTERS = entity("letters", SpawnGroup.MISC, LettersEntity::new, 3.0F, 1.6F, 96, 3);
    public static final EntityType<DiverEntity> DIVER = entity("diver", SpawnGroup.MISC, DiverEntity::new, 0.8F, 2.1F, 96, 3);
    public static final EntityType<TailorFishEntity> TAILOR_FISH = entity("tailor_fish", SpawnGroup.MISC, TailorFishEntity::new, 0.8F, 0.5F, 80, 2);
    public static final EntityType<FallenWhaleEntity> WHALE = entity("fallen_whale", SpawnGroup.MISC, FallenWhaleEntity::new, 12.0F, 6.0F, 256, 20);

    public static final EntityType<AnchormanEntity> ANCHORMAN = entity("anchorman", SpawnGroup.MISC, AnchormanEntity::new, 2.3F, 1.7F, 96, 2);
    public static final EntityType<HookEntity> HOOK = entity("hook", SpawnGroup.MISC, HookEntity::new, 0.7F, 0.7F, 96, 1);
    public static final EntityType<HarpoonEntity> HARPOON = entity("harpoon", SpawnGroup.MISC, HarpoonEntity::new, 0.5F, 0.5F, 96, 1);
    public static final EntityType<LooseDreamEntity> LOOSE_DREAM = entity("loose_dream", SpawnGroup.MISC, LooseDreamEntity::new, 1.7F, LooseDreamEntity.LINKS + 1.9F, 160, 2);

    public static final EntityType<AnglerEntity> ANGLER = entity("angler", SpawnGroup.MISC, AnglerEntity::new, 2.6F, 2.4F, 96, 2);
    public static final EntityType<PassingEntity> PASSING = entity("passing", SpawnGroup.MISC, PassingEntity::new, 6.0F, 5.0F, 192, 1);
    public static final EntityType<SparkEntity> SPARK = entity("spark", SpawnGroup.MISC, SparkEntity::new, 0.6F, 0.6F, 144, 2);
    public static final EntityType<GoldfishEntity> GOLDFISH = entity("goldfish", SpawnGroup.MISC, GoldfishEntity::new, 0.8F, 1.45F, 96, 20);
    public static final EntityType<SilenceEntity> SILENCE = entity("silence", SpawnGroup.MISC, SilenceEntity::new, 0.25F, 0.25F, 64, 10);

    public static final EntityType<StatueEntity> STATUE = entity("statue", SpawnGroup.MISC, StatueEntity::new, 0.7F, 1.95F, 128, 5);
    public static final EntityType<TrainEntity> TRAIN = entity("train", SpawnGroup.MISC, TrainEntity::new, 3.0F, 3.6F, 256, 2);
    public static final EntityType<InsomniaEntity> INSOMNIA = entity("insomnia", SpawnGroup.MONSTER, InsomniaEntity::new, 4.4F, 3.2F, 224, 1);
    public static final EntityType<LidEntity> LID = entity("lid", SpawnGroup.MISC, LidEntity::new, 2.0F, 1.0F, 256, 20);
    public static final EntityType<ThoughtEntity> THOUGHT = entity("thought", SpawnGroup.MONSTER, ThoughtEntity::new, 0.7F, 0.7F, 96, 2);
    public static final EntityType<TearEntity> TEAR = entity("tear", SpawnGroup.MISC, TearEntity::new, 2.6F, 2.6F, 160, 2);
    public static final EntityType<WithinEntity> WITHIN = entity("within", SpawnGroup.MISC, WithinEntity::new, 1.0F, 1.0F, 128, 20);

    // ---- things
    private static <T extends Item> T item(String name, T item) {
        Registry.register(Registries.ITEM, Dreamrift.id("deep_" + name), item);
        SHOWN.add(new ItemStack(item));
        return item;
    }

    private static Item of(String name, Block block) {
        return item(name, new BlockItem(block, new FabricItemSettings()));
    }

    private static FabricItemSettings one() {
        return new FabricItemSettings().maxCount(1);
    }

    public static final Item CAMERA = item("camera", new DeepItems.Camera(one().rarity(Rarity.UNCOMMON)));
    public static final Item PHOTO = item("photo", new DeepItems.Photo(new FabricItemSettings().maxCount(1)));
    public static final Item ALBUM = item("album", new DeepItems.Album(one()));
    public static final Item FRAME_ITEM = of("frame", FRAME);
    public static final Item PHOTO_TABLE_ITEM = of("photo_table", PHOTO_TABLE);
    public static final Item PEARL_TABLE_ITEM = of("pearl_table", PEARL_TABLE);
    public static final Item PEARL = item("pearl", new DeepItems.Pearl(new FabricItemSettings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item GRASS_ITEM = item("grass", new net.minecraft.item.AliasedBlockItem(GRASS, new FabricItemSettings()));
    public static final Item BUOY_ITEM = of("buoy", BUOY);
    public static final Item DOME = item("dome", new DeepItems.DomeItem(new FabricItemSettings().maxCount(3).rarity(Rarity.UNCOMMON)));
    public static final Item PASSAGE = item("passage", new DeepItems.PassageItem(new FabricItemSettings().maxCount(16)));
    public static final Item NET = item("net", new DeepItems.Net(one().maxDamage(48)));
    public static final Item TAG = item("tag", new DeepItems.Tag(new FabricItemSettings().maxCount(16)));
    public static final Item SUIT_HELMET = item("suit_helmet", new DeepItems.Suit(ArmorItem.Type.HELMET, one()));
    public static final Item SUIT_JACKET = item("suit_jacket", new DeepItems.Suit(ArmorItem.Type.CHESTPLATE, one()));
    public static final Item SUIT_TROUSERS = item("suit_trousers", new DeepItems.Suit(ArmorItem.Type.LEGGINGS, one()));
    public static final Item SUIT_BOOTS = item("suit_boots", new DeepItems.Suit(ArmorItem.Type.BOOTS, one()));
    public static final Item SHELL = item("whale_shell", new DeepItems.Shell(one().rarity(Rarity.RARE)));
    public static final Item UMBRELLA = item("umbrella", new DeepItems.Umbrella(one().maxDamage(240)));
    public static final Item HER_UMBRELLA = item("her_umbrella", new DeepItems.Umbrella(one().rarity(Rarity.UNCOMMON)));
    public static final Item LETTER = item("letter", new DeepItems.Letter(new FabricItemSettings().maxCount(16)));
    public static final Item TOY = item("toy", new DeepItems.Toy(new FabricItemSettings().maxCount(16)));
    public static final Item SCRAP = item("scrap", new Item(new FabricItemSettings()));
    public static final Item BRASS = item("brass", new Item(new FabricItemSettings()));
    public static final Item SILT_ITEM = of("silt", SILT), PALE_SILT_ITEM = of("pale_silt", PALE_SILT), SOD_ITEM = of("sod", SOD), RIBBON_ITEM = of("ribbon", RIBBON), SHELLSTONE_ITEM = of("shellstone", SHELLSTONE),
        SHELLSTONE_BRICKS_ITEM = of("shellstone_bricks", SHELLSTONE_BRICKS), SHELLSTONE_STAIRS_ITEM = of("shellstone_brick_stairs", SHELLSTONE_STAIRS), SHELLSTONE_SLAB_ITEM = of("shellstone_brick_slab", SHELLSTONE_SLAB),
        SHELLSTONE_WALL_ITEM = of("shellstone_brick_wall", SHELLSTONE_WALL), PEARL_TILE_ITEM = of("pearl_tile", PEARL_TILE), BRASS_PLATING_ITEM = of("brass_plating", BRASS_PLATING),
        COPPER_PLATING_ITEM = of("copper_plating", COPPER_PLATING), PORTHOLE_ITEM = of("porthole", PORTHOLE), WINDOW_ITEM = of("window", WINDOW), GLASS_ITEM = of("glass", GLASS), PIPE_ITEM = of("pipe", PIPE),
        CHAIN_ITEM = of("chain", CHAIN), LAMP_ITEM = of("lamp", LAMP), SETTING_ITEM = of("table_setting", SETTING), CLAM_ITEM = of("clam", CLAM), FIGUREHEAD_ITEM = of("figurehead", FIGUREHEAD), SHIP_BELL_ITEM = of("ship_bell", SHIP_BELL),
        TALL_CLOCK_ITEM = of("tall_clock", TALL_CLOCK), SHIP_WHEEL_ITEM = of("ship_wheel", SHIP_WHEEL), PIANO_ITEM = of("piano", PIANO);
    public static final Item HARPOON_ITEM = item("harpoon", new DeepTools.Harpoon(one().maxDamage(180).rarity(Rarity.UNCOMMON)));
    public static final Item SHACKLE = item("shackle", new Item(new FabricItemSettings().rarity(Rarity.UNCOMMON)));
    public static final Item LURE = item("lure", new Item(new FabricItemSettings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item SILENCE_BOTTLE = item("silence_bottle", new DeepTools.Silence(new FabricItemSettings().maxCount(16)));
    public static final Item SOUNDER = item("sounder", new DeepTools.Sounder(one().maxDamage(120).rarity(Rarity.UNCOMMON)));
    public static final Item BOWL = item("goldfish_bowl", new DeepTools.Bowl(one().rarity(Rarity.UNCOMMON)));
    public static final Item SILVER_SILT_ITEM = of("silver_silt", SILVER_SILT), BLACK_SILT_ITEM = of("black_silt", BLACK_SILT), ANCHOR_IRON_ITEM = of("anchor_iron", ANCHOR_IRON), TETHER_ITEM = of("tether", TETHER),
        ANCHOR_ITEM = of("anchor", ANCHOR), DREAM_ITEM = of("dream", DREAM), LEDGER_ITEM = of("ledger", LEDGER), PHONE_ITEM = of("phone", PHONE);
    public static final Item DRIFT_ITEM = of("drift", DRIFT), DRIFT_LAYER_ITEM = of("drift_layer", DRIFT_LAYER), PAPER_ICE_ITEM = of("paper_ice", PAPER_ICE), PAPER_LEAVES_ITEM = of("paper_leaves", PAPER_LEAVES), MAILBOX_ITEM = of("mailbox", MAILBOX),
        SKIN_ITEM = of("skin", SKIN), LINEN_ITEM = of("linen", LINEN), FLANNEL_ITEM = of("flannel", FLANNEL), HAIR_ITEM = of("hair", HAIR), STITCH_ITEM = of("stitch", STITCH), PIPING_ITEM = of("piping", PIPING),
        LULLABY_BELL_ITEM = of("lullaby_bell", LULLABY_BELL);
    public static final Item ADDRESSED = Registry.register(Registries.ITEM, Dreamrift.id("deep_addressed"), new DeepItems.Addressed(new FabricItemSettings().maxCount(1)));
    public static final Item FOLDED_ITEM = item("folded", new com.windykindy49.dreamrift.item.MidnightItems.Trophy(FOLDED, new FabricItemSettings().rarity(Rarity.RARE), "dreamrift:deep_insomnia"));
    public static final Item TIN = item("tin", new DeepTools.Tin(one().rarity(Rarity.RARE)));
    public static final Item HATCH_ITEM = item("hatch", new TallBlockItem(HATCH, new FabricItemSettings()));

    private static Item egg(String name, EntityType<? extends MobEntity> type, int a, int b) {
        return item(name + "_spawn_egg", new SpawnEggItem(type, a, b, new FabricItemSettings()));
    }

    public static final Item JELLY_EGG = egg("lamp_jelly", LAMP_JELLY, 0xE8A85C, 0x5A3A6E), LETTERS_EGG = egg("letters", LETTERS, 0x20304C, 0xE8E0C8), DIVER_EGG = egg("diver", DIVER, 0xB86A3C, 0x2C4A5A),
        TAILOR_EGG = egg("tailor_fish", TAILOR_FISH, 0x9AA6B4, 0x3A4454), ANCHORMAN_EGG = egg("anchorman", ANCHORMAN, 0x3E4A5C, 0x9C5434),
        ANGLER_EGG = egg("angler", ANGLER, 0x14161C, 0xF2E2B0);

    // ---- motes
    public static final DefaultParticleType MOTE = particle("mote"), STEAM = particle("steam"), SONG = particle("song"), TRAIL = particle("trail"), MOTH = particle("moth"), SCRAP_MOTE = particle("scrap_mote"), WARM = particle("warm"), DUST = particle("dust");

    private static DefaultParticleType particle(String name) {
        return Registry.register(Registries.PARTICLE_TYPE, Dreamrift.id("deep_" + name), FabricParticleTypes.simple());
    }

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, Dreamrift.id("part_3_deep"), FabricItemGroup.builder().icon(() -> new ItemStack(SUIT_HELMET)).displayName(Text.translatable("itemGroup.dreamrift.deep"))
        .entries((context, entries) -> SHOWN.forEach(entries::add)).build());

    private DeepThings() {
    }

    static void init() {
        FabricDefaultAttributeRegistry.register(FERRYWOMAN, FerrywomanEntity.attributes());
        FabricDefaultAttributeRegistry.register(LAMP_JELLY, LampJellyEntity.attributes());
        FabricDefaultAttributeRegistry.register(LETTERS, LettersEntity.attributes());
        FabricDefaultAttributeRegistry.register(DIVER, DiverEntity.attributes());
        FabricDefaultAttributeRegistry.register(TAILOR_FISH, TailorFishEntity.attributes());
        FabricDefaultAttributeRegistry.register(ANCHORMAN, AnchormanEntity.attributes());
        FabricDefaultAttributeRegistry.register(ANGLER, AnglerEntity.attributes());
        FabricDefaultAttributeRegistry.register(INSOMNIA, InsomniaEntity.attributes());
        FabricDefaultAttributeRegistry.register(THOUGHT, ThoughtEntity.attributes());
    }

    /** A pillar thinner than a block: a pipe, a chain. */
    public static class Rod extends PillarBlock {
        private final VoxelShape x, y, z;

        public Rod(Settings settings, double in) {
            super(settings);
            this.x = Block.createCuboidShape(0.0, in, in, 16.0, 16.0 - in, 16.0 - in);
            this.y = Block.createCuboidShape(in, 0.0, in, 16.0 - in, 16.0, 16.0 - in);
            this.z = Block.createCuboidShape(in, in, 0.0, 16.0 - in, 16.0 - in, 16.0);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(AXIS) == Direction.Axis.X ? this.x : state.get(AXIS) == Direction.Axis.Y ? this.y : this.z;
        }
    }
}
