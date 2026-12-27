package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Rarity;

/** Three guards of a stranger kind, which are not made but found: a door that leads away, a rug that is hungry, and one who stands in the field for as long as somebody looks. */
public final class Strange {
    // ---- the door
    public static final SoundEvent DOOR_KNOCKS = sound("block.nowhere_door.knock");
    public static final SoundEvent DOOR_OPENS = sound("block.nowhere_door.open");
    public static final SoundEvent DOOR_SHUTS = sound("block.nowhere_door.shut");
    public static final SoundEvent DOOR_FAR = sound("block.nowhere_door.far");
    public static final SoundEvent DOOR_LOCKS = sound("block.nowhere_door.lock");
    public static final SoundEvent DOOR_UNLOCKS = sound("block.nowhere_door.unlock");
    public static final NowhereDoorBlock NOWHERE_DOOR = Registry.register(Registries.BLOCK, Dreamrift.id("nowhere_door"), new NowhereDoorBlock(FabricBlockSettings.create().mapColor(MapColor.PURPLE)
        .strength(3.0F, 6.0F).sounds(BlockSoundGroup.WOOD).nonOpaque().luminance(s -> s.get(NowhereDoorBlock.LIT) ? 5 : 0).pistonBehavior(PistonBehavior.BLOCK)));
    public static final Item NOWHERE_DOOR_ITEM = Registry.register(Registries.ITEM, Dreamrift.id("nowhere_door"), new BlockItem(NOWHERE_DOOR, new FabricItemSettings().maxCount(16).rarity(Rarity.RARE)));
    public static final BlockEntityType<NowhereDoorEntity> NOWHERE_DOOR_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("nowhere_door"),
        FabricBlockEntityTypeBuilder.create(NowhereDoorEntity::new, NOWHERE_DOOR).build());

    // ---- the rug
    public static final SoundEvent RUG_ROLLS = sound("block.hungry_rug.roll");
    public static final SoundEvent RUG_SMACKS = sound("block.hungry_rug.smack");
    public static final SoundEvent RUG_SQUEEZES = sound("block.hungry_rug.squeeze");
    public static final SoundEvent RUG_LETS = sound("block.hungry_rug.let_go");
    public static final SoundEvent RUG_SIGHS = sound("block.hungry_rug.sigh");
    public static final SoundEvent RUG_STIRS = sound("block.hungry_rug.stir");
    public static final RegistryKey<DamageType> SQUEEZED = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Dreamrift.id("hungry_rug"));
    public static final HungryRugBlock HUNGRY_RUG = Registry.register(Registries.BLOCK, Dreamrift.id("hungry_rug"), new HungryRugBlock(FabricBlockSettings.create().mapColor(MapColor.DARK_RED)
        .strength(0.1F).sounds(BlockSoundGroup.WOOL).nonOpaque().pistonBehavior(PistonBehavior.BLOCK)));
    public static final Item HUNGRY_RUG_ITEM = Registry.register(Registries.ITEM, Dreamrift.id("hungry_rug"), new BlockItem(HUNGRY_RUG, new FabricItemSettings().maxCount(16).rarity(Rarity.RARE)));
    public static final BlockEntityType<HungryRugEntity> HUNGRY_RUG_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("hungry_rug"),
        FabricBlockEntityTypeBuilder.create(HungryRugEntity::new, HUNGRY_RUG).build());

    // ---- the scarecrow
    public static final SoundEvent STRAW_RUSTLES = sound("block.scarecrow.rustle");
    public static final SoundEvent STRAW_CREAKS = sound("block.scarecrow.creak");
    public static final SoundEvent STRAW_TAKES = sound("block.scarecrow.take");
    public static final RegistryKey<DamageType> STRAWED = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Dreamrift.id("scarecrow"));
    public static final ScarecrowBlock SCARECROW = Registry.register(Registries.BLOCK, Dreamrift.id("scarecrow"), new ScarecrowBlock(FabricBlockSettings.create().mapColor(MapColor.SPRUCE_BROWN)
        .strength(1.5F, 3.0F).sounds(BlockSoundGroup.WOOD).nonOpaque().pistonBehavior(PistonBehavior.BLOCK)));
    public static final Item SCARECROW_ITEM = Registry.register(Registries.ITEM, Dreamrift.id("scarecrow"), new BlockItem(SCARECROW, new FabricItemSettings().maxCount(16).rarity(Rarity.RARE)));
    public static final BlockEntityType<ScarecrowEntity> SCARECROW_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("scarecrow"),
        FabricBlockEntityTypeBuilder.create(ScarecrowEntity::new, SCARECROW).build());

    private static final RegistryKey<ItemGroup> TAB = RegistryKey.of(RegistryKeys.ITEM_GROUP, Dreamrift.id("main"));

    private Strange() {
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    public static void init() {
        Sway.init();
        ItemGroupEvents.modifyEntriesEvent(TAB).register(entries -> {
            entries.add(NOWHERE_DOOR_ITEM);
            entries.add(HUNGRY_RUG_ITEM);
            entries.add(SCARECROW_ITEM);
        });
    }
}
