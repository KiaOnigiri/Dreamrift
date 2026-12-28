package com.windykindy49.dreamrift.guard.shade;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.night.NightGuards;
import com.windykindy49.dreamrift.registry.ModSoundGroups;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;

/** Two that stand guard and have hardly a body: one's own shadow, left at a post, and a book that tells itself to whoever comes. */
public final class ShadeGuards {
    // ---- what is heard
    public static final SoundEvent SHADOW_PINNED = sound("entity.pinned_shadow.pin"), SHADOW_STRIKES = sound("entity.pinned_shadow.strike"), SHADOW_SHOOTS = sound("entity.pinned_shadow.shoot"), SHADOW_PRESSES = sound("entity.pinned_shadow.press"),
        SHADOW_FADES = sound("entity.pinned_shadow.fade"), SHADOW_BACK = sound("entity.pinned_shadow.back");
    public static final SoundEvent STORY_PUT = sound("block.storyteller.put"), STORY_OPENS = sound("block.storyteller.open"), STORY_VOICE = sound("block.storyteller.voice"), STORY_PAGE = sound("block.storyteller.page"),
        STORY_SHUTS = sound("block.storyteller.shut"), STORY_BROKEN = sound("block.storyteller.broken"), STORY_SITS = sound("block.storyteller.sit"), STORY_GONE = sound("block.storyteller.gone");

    // ---- one's own shadow
    public static final EntityType<PinnedShadowEntity> PINNED_SHADOW = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("pinned_shadow"),
        FabricEntityTypeBuilder.<PinnedShadowEntity>create(SpawnGroup.MISC, PinnedShadowEntity::new).dimensions(EntityDimensions.fixed(0.6F, 0.35F)).trackRangeBlocks(80).trackedUpdateRate(2).fireImmune().build());
    public static final EntityType<ShadowShotEntity> SHADOW_SHOT = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("shadow_shot"),
        FabricEntityTypeBuilder.<ShadowShotEntity>create(SpawnGroup.MISC, ShadowShotEntity::new).dimensions(EntityDimensions.fixed(0.25F, 0.25F)).trackRangeBlocks(64).trackedUpdateRate(4).forceTrackedVelocityUpdates(true).build());
    public static final Item SHADOW_PIN = item("shadow_pin", new ShadowPinItem(new FabricItemSettings().maxCount(16)));
    /** What a shadow can press with its bare hand. */
    public static final TagKey<Block> PRESSES = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("shadow_presses"));
    private static final RegistryKey<DamageType> BY_SHADOW = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Dreamrift.id("pinned_shadow"));

    // ---- the teller of tales
    public static final Storyteller STORYTELLER = Registry.register(Registries.BLOCK, Dreamrift.id("storyteller"), new Storyteller(FabricBlockSettings.create().mapColor(MapColor.SPRUCE_BROWN).strength(1.5F).sounds(ModSoundGroups.DREAMWOOD).nonOpaque()
        .luminance(StorytellerEntity::light).pistonBehavior(PistonBehavior.BLOCK)));
    public static final BlockEntityType<StorytellerEntity> STORYTELLER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("storyteller"), FabricBlockEntityTypeBuilder.create(StorytellerEntity::new, STORYTELLER).build());
    public static final Item STORYTELLER_ITEM = item("storyteller", NightGuards.standing(STORYTELLER, new FabricItemSettings().maxCount(16)));

    private static final RegistryKey<ItemGroup> TAB = RegistryKey.of(RegistryKeys.ITEM_GROUP, Dreamrift.id("main"));

    private ShadeGuards() {
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, Dreamrift.id(name), item);
    }

    public static void init() {
        Shadows.init();
        Tales.init();
        ItemGroupEvents.modifyEntriesEvent(TAB).register(entries -> {
            entries.add(SHADOW_PIN);
            entries.add(STORYTELLER_ITEM);
        });
    }

    /** The harm a shadow does. Nobody stands behind it: whoever is hit has nobody to turn on. */
    static DamageSource byShadow(World world) {
        return new DamageSource(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(BY_SHADOW));
    }
}
