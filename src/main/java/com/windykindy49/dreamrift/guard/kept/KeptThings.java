package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.block.AmethystClusterBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;

/** Two things of the waking world that have to be kept for one night: a star that has fallen, and a flower that opens once. Both of them somebody else wants as well. */
public final class KeptThings {
    // ---- what is heard
    public static final SoundEvent FALLS = sound("entity.fallen_star.falls"), LANDS = sound("entity.fallen_star.lands"), HUMS = sound("entity.fallen_star.hums"), PICKS = sound("entity.fallen_star.chips"), TAKEN = sound("entity.fallen_star.taken"),
        BACK = sound("entity.fallen_star.back"), COOLS = sound("entity.fallen_star.cools"), GONE = sound("entity.fallen_star.gone"), HOT = sound("entity.fallen_star.hot"), PICKED_UP = sound("entity.fallen_star.picked_up"),
        THEY_COME = sound("entity.fallen_star.they_come"), SIPS = sound("entity.fallen_star.sips"), GIVEN = sound("item.fallen_star.use");
    public static final SoundEvent THIEF_MUTTERS = sound("entity.sack_thief.ambient"), THIEF_HURT = sound("entity.sack_thief.hurt"), THIEF_DIES = sound("entity.sack_thief.death"), THIEF_STEPS = sound("entity.sack_thief.step");

    public static final SoundEvent FLOWER_GROWS = sound("block.one_night_flower.grow"), FLOWER_OPENS = sound("block.one_night_flower.open"), FLOWER_HUMS = sound("block.one_night_flower.hum"), FLOWER_SCENT = sound("block.one_night_flower.scent"),
        FLOWER_NIBBLED = sound("block.one_night_flower.nibble"), FLOWER_TAKEN = sound("block.one_night_flower.taken"), FLOWER_BACK = sound("block.one_night_flower.back"), FLOWER_SHUTS = sound("block.one_night_flower.shut"),
        FLOWER_PICKED = sound("block.one_night_flower.pick");
    public static final SoundEvent HARE_SNIFFS = sound("entity.dusk_hare.ambient"), HARE_GONE = sound("entity.dusk_hare.death"), HARE_HOPS = sound("entity.dusk_hare.step");

    /** A grain of a star; and one of the pollen of the flower, in which its scent is. */
    public static final DefaultParticleType SPARK = Registry.register(Registries.PARTICLE_TYPE, Dreamrift.id("star_spark"), FabricParticleTypes.simple()),
        POLLEN = Registry.register(Registries.PARTICLE_TYPE, Dreamrift.id("one_night_pollen"), FabricParticleTypes.simple());

    // ---- the star that has fallen
    public static final EntityType<FallenStarEntity> FALLEN_STAR = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("fallen_star"),
        FabricEntityTypeBuilder.<FallenStarEntity>create(SpawnGroup.MISC, FallenStarEntity::new).dimensions(EntityDimensions.fixed(1.4F, 1.3F)).trackRangeBlocks(176).trackedUpdateRate(3).fireImmune().disableSaving().disableSummon().build());
    public static final EntityType<SackThiefEntity> SACK_THIEF = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("sack_thief"),
        FabricEntityTypeBuilder.<SackThiefEntity>create(SpawnGroup.MONSTER, SackThiefEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.15F)).trackRangeBlocks(80).build());
    public static final Item STAR = item("fallen_star", new StarItem(new FabricItemSettings().maxCount(16).fireproof()));
    /** It shines wherever it is, under water as well. */
    public static final Block SPLINTER = Registry.register(Registries.BLOCK, Dreamrift.id("star_splinter"), new AmethystClusterBlock(9, 4, FabricBlockSettings.create().mapColor(MapColor.PALE_YELLOW).solid().nonOpaque().ticksRandomly()
        .sounds(BlockSoundGroup.AMETHYST_CLUSTER).strength(0.6F).luminance(s -> 14).pistonBehavior(PistonBehavior.DESTROY)));
    public static final Item SPLINTER_ITEM = item("star_splinter", new BlockItem(SPLINTER, new FabricItemSettings()));
    public static final Item THIEF_EGG = item("sack_thief_spawn_egg", new SpawnEggItem(SACK_THIEF, 0x4B4058, 0xB98F56, new FabricItemSettings()));

    /** Ground that nobody has made; and what tells that somebody has built something. */
    public static final TagKey<Block> GROUND = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("crater_ground")), BUILT = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("somebody_built"));

    // ---- the flower of one night
    public static final OneNightFlower FLOWER = Registry.register(Registries.BLOCK, Dreamrift.id("one_night_flower"), new OneNightFlower(FabricBlockSettings.create().mapColor(MapColor.PINK).noCollision().nonOpaque().breakInstantly()
        .sounds(BlockSoundGroup.AZALEA).luminance(OneNightFlower::light).pistonBehavior(PistonBehavior.DESTROY)));
    public static final BlockEntityType<OneNightFlowerEntity> FLOWER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("one_night_flower"), FabricBlockEntityTypeBuilder.create(OneNightFlowerEntity::new, FLOWER).build());
    public static final Item SEED = item("one_night_seed", new FlowerItems.Seed(new FabricItemSettings())), NECTAR = item("one_night_nectar", new FlowerItems.Nectar(new FabricItemSettings().maxCount(16)));
    public static final EntityType<DuskHareEntity> DUSK_HARE = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("dusk_hare"),
        FabricEntityTypeBuilder.<DuskHareEntity>create(SpawnGroup.MONSTER, DuskHareEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.65F)).trackRangeBlocks(80).build());
    public static final EntityType<HungryPhantomEntity> HUNGRY_PHANTOM = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("hungry_phantom"),
        FabricEntityTypeBuilder.<HungryPhantomEntity>create(SpawnGroup.MONSTER, HungryPhantomEntity::new).dimensions(EntityDimensions.changing(0.9F, 0.5F)).trackRangeBlocks(96).build());
    public static final Item HARE_EGG = item("dusk_hare_spawn_egg", new SpawnEggItem(DUSK_HARE, 0x4A4F78, 0xB9C2E6, new FabricItemSettings()));

    /** What it grows in, and in what grass its seed may lie. */
    public static final TagKey<Block> SOIL = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("one_night_soil")), HIDES_SEED = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("hides_one_night_seed"));

    private static final RegistryKey<ItemGroup> TAB = RegistryKey.of(RegistryKeys.ITEM_GROUP, Dreamrift.id("main"));

    private KeptThings() {
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, Dreamrift.id(name), item);
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(SACK_THIEF, SackThiefEntity.thief());
        FabricDefaultAttributeRegistry.register(DUSK_HARE, DuskHareEntity.hare());
        FabricDefaultAttributeRegistry.register(HUNGRY_PHANTOM, HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 14.0));
        FallenStar.init();
        OneNightFlowerEntity.init();
        FlowerItems.init();
        ItemGroupEvents.modifyEntriesEvent(TAB).register(entries -> {
            entries.add(STAR);
            entries.add(SPLINTER_ITEM);
            entries.add(SEED);
            entries.add(NECTAR);
            entries.add(THIEF_EGG);
            entries.add(HARE_EGG);
        });
    }
}
