package com.windykindy49.dreamrift.guard.night;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.Fitted;
import com.windykindy49.dreamrift.quiet.QuietGear;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModSoundGroups;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;

/**
 * Two that stand guard by night. A flower that opens when the moon is up, turns after it, and shoots seeds of light at whatever comes in the dark; and a spindle on three legs of brass that throws its
 * thread round somebody and does not let them come nearer. Each has other uses besides: the one gives light and petals, the other minds a herd.
 */
public final class NightGuards {
    // ---- what is heard
    public static final SoundEvent FLOWER_OPENS = sound("block.moonflower.open"), FLOWER_SHUTS = sound("block.moonflower.shut"), FLOWER_AIMS = sound("block.moonflower.aim"), FLOWER_SHOOTS = sound("block.moonflower.shoot"),
        FLOWER_CUT = sound("block.moonflower.cut"), FLOWER_DRINKS = sound("block.moonflower.drink"), FLOWER_GROWS = sound("block.moonflower.grow"), SEED_HITS = sound("entity.moon_seed.hit");
    public static final SoundEvent SPINDLE_WINDS = sound("block.sentinel_spindle.wind"), SPINDLE_THROWS = sound("block.sentinel_spindle.throw"), SPINDLE_CATCHES = sound("block.sentinel_spindle.catch"),
        SPINDLE_TAUT = sound("block.sentinel_spindle.taut"), SPINDLE_REELS = sound("block.sentinel_spindle.reel"), SPINDLE_LOADS = sound("block.sentinel_spindle.load"), SPINDLE_SETS = sound("block.sentinel_spindle.set");

    // ---- what is seen in the air
    /** A grain of the light of the flower, a drop of moon water that runs off it, a petal that falls. */
    public static final DefaultParticleType MOTE = particle("moon_mote"), DROP = particle("moon_drop"), PETAL_FALLS = particle("moon_petal");

    // ---- what is done to somebody
    /** Bound by the thread: half as fast, and no jumping (that is {@link com.windykindy49.dreamrift.mixin.night.TiedMixin}). */
    public static final StatusEffect TIED = effect("tied", new Plain(StatusEffectCategory.HARMFUL, 0xB28DEC)
        .addAttributeModifier(EntityAttributes.GENERIC_MOVEMENT_SPEED, "5b0f0a52-3c59-4c9c-9d57-0d2f0b6e8b01", -0.5, EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
    /** Sees by the light of the moon, wherever there is sky, until the morning. */
    public static final StatusEffect MOONSIGHT = effect("moonsight", new Moonsight());

    // ---- the flower
    /** What a bulb grows in, and what flowers of the day a bulb can be had from. */
    public static final TagKey<Block> SOIL = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("moonflower_soil"));
    public static final Moonflower MOONFLOWER = block("moonflower", new Moonflower(FabricBlockSettings.create().mapColor(MapColor.LIGHT_BLUE).strength(0.4F).sounds(ModSoundGroups.FOLIAGE).nonOpaque().ticksRandomly()
        .dynamicBounds().luminance(Moonflower::light).pistonBehavior(PistonBehavior.DESTROY)));
    public static final MoonTub MOON_TUB = block("moon_tub", new MoonTub(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE).strength(1.0F).sounds(ModSoundGroups.DREAMWOOD).nonOpaque().burnable().pistonBehavior(PistonBehavior.DESTROY)));
    public static final BlockEntityType<MoonflowerEntity> MOONFLOWER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("moonflower"), FabricBlockEntityTypeBuilder.create(MoonflowerEntity::new, MOONFLOWER).build());
    public static final EntityType<MoonSeedEntity> MOON_SEED = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("moon_seed"),
        FabricEntityTypeBuilder.<MoonSeedEntity>create(SpawnGroup.MISC, MoonSeedEntity::new).dimensions(EntityDimensions.fixed(0.25F, 0.25F)).trackRangeBlocks(80).trackedUpdateRate(4).forceTrackedVelocityUpdates(true).build());
    private static final RegistryKey<DamageType> BY_SEED = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Dreamrift.id("moon_seed"));

    // ---- the spindle
    public static final Spindle SPINDLE = block("sentinel_spindle", new Spindle(FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(1.5F, 6.0F).sounds(ModSoundGroups.BRASS).nonOpaque().pistonBehavior(PistonBehavior.BLOCK)));
    public static final BlockEntityType<SpindleEntity> SPINDLE_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("sentinel_spindle"), FabricBlockEntityTypeBuilder.create(SpindleEntity::new, SPINDLE).build());

    // ---- what one has of them
    public static final Item BULB = item("moon_bulb", new NightItems.Planted(0, new FabricItemSettings()));
    public static final Item MOONFLOWER_ITEM = item("moonflower", new NightItems.Planted(3, new FabricItemSettings().maxCount(16)));
    public static final Item PETAL = item("moon_petal", new Item(new FabricItemSettings()));
    public static final Item TEA = item("moon_tea", new NightItems.Tea(new FabricItemSettings().maxCount(16)));
    public static final Item TUB_ITEM = item("moon_tub", new NightItems.Standing(MOON_TUB, new FabricItemSettings()));
    public static final Item SPINDLE_ITEM = item("sentinel_spindle", new NightItems.Standing(SPINDLE, new FabricItemSettings().maxCount(16)));

    private static final RegistryKey<ItemGroup> TAB = RegistryKey.of(RegistryKeys.ITEM_GROUP, Dreamrift.id("main"));

    private NightGuards() {
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    private static DefaultParticleType particle(String name) {
        return Registry.register(Registries.PARTICLE_TYPE, Dreamrift.id(name), FabricParticleTypes.simple());
    }

    private static StatusEffect effect(String name, StatusEffect effect) {
        return Registry.register(Registries.STATUS_EFFECT, Dreamrift.id(name), effect);
    }

    private static <T extends Block> T block(String name, T block) {
        return Registry.register(Registries.BLOCK, Dreamrift.id(name), block);
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, Dreamrift.id(name), item);
    }

    public static void init() {
        Fitted.knows(QuietGear.FEED);
        CompostingChanceRegistry.INSTANCE.add(PETAL, 0.5F);
        CompostingChanceRegistry.INSTANCE.add(BULB, 0.65F);
        CompostingChanceRegistry.INSTANCE.add(MOONFLOWER_ITEM, 0.85F);
        ItemGroupEvents.modifyEntriesEvent(TAB).register(entries -> {
            for (Item i : new Item[]{BULB, MOONFLOWER_ITEM, TUB_ITEM, PETAL, TEA}) {
                entries.add(i);
            }
            entries.add(SPINDLE_ITEM);
            entries.add(Spindle.wound(SpindleEntity.DREAM));
            entries.add(Spindle.wound(SpindleEntity.MOON));
        });
    }

    /** What sets such a guard down: not where none may stand, and not one more than there may be. */
    public static Item standing(Block guard, Item.Settings settings) {
        return new NightItems.Standing(guard, settings);
    }

    /** The harm a seed of the flower does. Nobody stands behind it: whoever is hit has nobody to turn on. */
    static DamageSource bySeed(World world) {
        return new DamageSource(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(BY_SEED));
    }

    private static final class Plain extends StatusEffect {
        Plain(StatusEffectCategory category, int color) {
            super(category, color);
        }
    }
}
