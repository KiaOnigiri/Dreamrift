package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Rarity;

/** The things and the sounds of the second part of the quiet hour. */
public final class QuietMore {
    /** What the Warden leaves whoever has watched over him: about it nothing is to be heard. */
    public static final Block HEART = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_sleeping_heart"),
        new SleepingHeartBlock(FabricBlockSettings.create().mapColor(MapColor.BLACK).strength(1.5F).sounds(BlockSoundGroup.SCULK_CATALYST).nonOpaque().luminance(s -> s.get(SleepingHeartBlock.AWAKE) ? 0 : 3).pistonBehavior(PistonBehavior.BLOCK)));
    public static final BlockEntityType<SleepingHeartBlock.Beats> HEART_IS = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("quiet_sleeping_heart"), FabricBlockEntityTypeBuilder.create(SleepingHeartBlock.Beats::new, HEART).build());
    public static final Item HEART_ITEM = QuietThings.item("quiet_sleeping_heart", new BlockItem(HEART, new FabricItemSettings().maxCount(16).rarity(Rarity.RARE)));

    public static final SoundEvent WARDEN_BREATH = sound("quiet.warden.breath"), WARDEN_TURNS = sound("quiet.warden.turn"), WARDEN_PURRS = sound("quiet.warden.purr"), WARDEN_SINKS = sound("quiet.warden.sink"),
        HEART_BEATS = sound("block.quiet_sleeping_heart.beat"), HEART_SLEEPS = sound("block.quiet_sleeping_heart.sleep"), HEART_WAKES = sound("block.quiet_sleeping_heart.wake");

    private QuietMore() {
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    static void init() {
    }
}
