package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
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

    private static final RegistryKey<ItemGroup> TAB = RegistryKey.of(RegistryKeys.ITEM_GROUP, Dreamrift.id("main"));

    private Strange() {
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    public static void init() {
        Sway.init();
        ItemGroupEvents.modifyEntriesEvent(TAB).register(entries -> entries.add(NOWHERE_DOOR_ITEM));
    }
}
