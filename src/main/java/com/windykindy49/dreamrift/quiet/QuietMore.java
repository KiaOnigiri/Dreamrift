package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.quiet.block.CocoonBlock;
import com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock;
import com.windykindy49.dreamrift.quiet.entity.MagpieEntity;
import com.windykindy49.dreamrift.quiet.entity.MoonMothEntity;
import com.windykindy49.dreamrift.quiet.entity.ThiefEntity;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Rarity;

/** The things and the sounds of the second part of the quiet hour. */
public final class QuietMore {
    /** What a guard does that is no fighter, when it goes about it grimly. */
    public static final RegistryKey<DamageType> GRIM = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Dreamrift.id("quiet_grim"));
    /** What the Warden leaves whoever has watched over him: about it nothing is to be heard. */
    public static final Block HEART = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_sleeping_heart"),
        new SleepingHeartBlock(FabricBlockSettings.create().mapColor(MapColor.BLACK).strength(1.5F).sounds(BlockSoundGroup.SCULK_CATALYST).nonOpaque().luminance(s -> s.get(SleepingHeartBlock.AWAKE) ? 0 : 3).pistonBehavior(PistonBehavior.BLOCK)));
    public static final BlockEntityType<SleepingHeartBlock.Beats> HEART_IS = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("quiet_sleeping_heart"), FabricBlockEntityTypeBuilder.create(SleepingHeartBlock.Beats::new, HEART).build());
    public static final Item HEART_ITEM = QuietThings.item("quiet_sleeping_heart", new BlockItem(HEART, new FabricItemSettings().maxCount(16).rarity(Rarity.RARE)));

    /** A cocoon, from which nothing comes by itself. */
    public static final Block COCOON = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_cocoon"),
        new CocoonBlock(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(0.4F).sounds(BlockSoundGroup.WOOL).nonOpaque().burnable().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Item COCOON_ITEM = QuietThings.item("quiet_cocoon", new BlockItem(COCOON, new FabricItemSettings().maxCount(16).rarity(Rarity.UNCOMMON)));
    /** With what thieves come, and with what they go; and what falls at one's feet when one of them has been caught. They are only of the island. */
    public static final Item TONGS = dreamt("quiet_tongs", 1), TONGS_FULL = dreamt("quiet_tongs_full", 1), SPOON = dreamt("quiet_spoon", 1), SPOON_FULL = dreamt("quiet_spoon_full", 1), EMBER = dreamt("quiet_ember", 64), SPOONFUL = dreamt("quiet_spoonful", 64);

    public static final EntityType<ThiefEntity> THIEF = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("quiet_thief"),
        FabricEntityTypeBuilder.<ThiefEntity>create(SpawnGroup.MONSTER, ThiefEntity::new).dimensions(EntityDimensions.changing(0.55F, 1.15F)).trackRangeBlocks(80).trackedUpdateRate(2).disableSaving().fireImmune().build());
    public static final EntityType<MagpieEntity> MAGPIE = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("quiet_magpie"),
        FabricEntityTypeBuilder.<MagpieEntity>create(SpawnGroup.MONSTER, MagpieEntity::new).dimensions(EntityDimensions.changing(0.6F, 0.55F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving().fireImmune().build());
    /** And who comes out of a cocoon by which somebody has sat. */
    public static final EntityType<MoonMothEntity> MOON_MOTH = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("quiet_moon_moth"),
        FabricEntityTypeBuilder.<MoonMothEntity>create(SpawnGroup.CREATURE, MoonMothEntity::new).dimensions(EntityDimensions.changing(1.3F, 0.9F)).trackRangeBlocks(96).trackedUpdateRate(2).build());

    public static final SoundEvent WARDEN_BREATH = sound("quiet.warden.breath"), WARDEN_TURNS = sound("quiet.warden.turn"), WARDEN_PURRS = sound("quiet.warden.purr"), WARDEN_SINKS = sound("quiet.warden.sink"),
        HEART_BEATS = sound("block.quiet_sleeping_heart.beat"), HEART_SLEEPS = sound("block.quiet_sleeping_heart.sleep"), HEART_WAKES = sound("block.quiet_sleeping_heart.wake");
    public static final SoundEvent STRIPE = sound("quiet.stripe");
    public static final SoundEvent THIEF_STEPS = sound("entity.quiet_thief.step"), THIEF_LAUGHS = sound("entity.quiet_thief.laugh"), THIEF_SQUEAKS = sound("entity.quiet_thief.hurt"), THIEF_GONE = sound("entity.quiet_thief.death"),
        EMBER_TAKEN = sound("quiet.forge.taken"), EMBER_BACK = sound("quiet.forge.back"), BELLOWS = sound("quiet.forge.bellows"), FORGE_FLARES = sound("quiet.forge.flare"), SAND_SCOOPED = sound("quiet.sack.scoop"), SAND_BACK = sound("quiet.sack.pour");
    public static final SoundEvent MAGPIE_CHATTERS = sound("entity.quiet_magpie.ambient"), MAGPIE_PECKS = sound("entity.quiet_magpie.peck"), MAGPIE_HURT = sound("entity.quiet_magpie.hurt"),
        COCOON_STIRS = sound("block.quiet_cocoon.stir"), COCOON_TEARS = sound("block.quiet_cocoon.tear"), COCOON_SPUN = sound("block.quiet_cocoon.spin"), COCOON_OPENS = sound("block.quiet_cocoon.open"),
        MOON_MOTH_WINGS = sound("entity.quiet_moon_moth.wings"), MOON_MOTH_RUSTLES = sound("entity.quiet_moon_moth.ambient"), MOON_MOTH_HURT = sound("entity.quiet_moon_moth.hurt"), MOON_MOTH_SIPS = sound("entity.quiet_moon_moth.sip"),
        MOON_MOTH_TIRES = sound("entity.quiet_moon_moth.tire");

    private QuietMore() {
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    /** Something one only has on an island. */
    private static Item dreamt(String name, int most) {
        return Registry.register(Registries.ITEM, Dreamrift.id(name), new Item(new FabricItemSettings().maxCount(most)));
    }

    static void init() {
        FabricDefaultAttributeRegistry.register(THIEF, ThiefEntity.attributes());
        FabricDefaultAttributeRegistry.register(MAGPIE, MagpieEntity.attributes());
        FabricDefaultAttributeRegistry.register(MOON_MOTH, MoonMothEntity.attributes());
    }
}
