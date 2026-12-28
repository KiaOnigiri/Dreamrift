package com.windykindy49.dreamrift.guard.watch;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.Fitted;
import com.windykindy49.dreamrift.quiet.QuietGear;
import com.windykindy49.dreamrift.registry.ModSoundGroups;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;

/**
 * Two who stand watch while one sleeps. A stone owl that turns its head after whoever comes, and says how many there are; and a suit of armour with nobody in it, which gets up from its stand when a candle
 * is lit in its helmet and keeps the place it stood in till the candle has burnt down.
 */
public final class Watch {
    // ---- what is heard
    public static final SoundEvent OWL_HOOTS = sound("block.stone_owl.hoot");
    /** The same from the waking world, as it is heard through a sleep. */
    public static final SoundEvent OWL_HOOTS_IN_DREAM = sound("block.stone_owl.hoot_dream");
    public static final SoundEvent OWL_TURNS = sound("block.stone_owl.turn");
    public static final SoundEvent OWL_RUFFLES = sound("block.stone_owl.ruffle");
    public static final SoundEvent GUARD_RISES = sound("entity.hollow_guard.rise");
    public static final SoundEvent GUARD_SINKS = sound("entity.hollow_guard.sink");
    public static final SoundEvent GUARD_STEPS = sound("entity.hollow_guard.step");
    public static final SoundEvent GUARD_STIRS = sound("entity.hollow_guard.stir");
    public static final SoundEvent GUARD_HURT = sound("entity.hollow_guard.hurt");
    public static final SoundEvent GUARD_FALLS = sound("entity.hollow_guard.fall");
    public static final SoundEvent GUARD_PUSHES = sound("entity.hollow_guard.push");
    /** Iron on something, a long way off and through a sleep. */
    public static final SoundEvent GUARD_FIGHTS_IN_DREAM = sound("entity.hollow_guard.far");
    public static final SoundEvent CANDLE_LIT = sound("item.watch_candle.light");
    public static final SoundEvent CANDLE_OUT = sound("item.watch_candle.snuff");

    // ---- the owl
    public static final StoneOwlBlock STONE_OWL = Registry.register(Registries.BLOCK, Dreamrift.id("stone_owl"), new StoneOwlBlock(FabricBlockSettings.create().mapColor(MapColor.PALE_PURPLE)
        .strength(2.0F, 9.0F).requiresTool().sounds(ModSoundGroups.DREAMSTONE).nonOpaque().dynamicBounds().pistonBehavior(PistonBehavior.BLOCK)));
    public static final Item STONE_OWL_ITEM = Registry.register(Registries.ITEM, Dreamrift.id("stone_owl"), new BlockItem(STONE_OWL, new FabricItemSettings()));
    public static final BlockEntityType<StoneOwlBlockEntity> STONE_OWL_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("stone_owl"),
        FabricBlockEntityTypeBuilder.create(StoneOwlBlockEntity::new, STONE_OWL).build());

    // ---- the armour, and the candle that raises it
    public static final Item WATCH_CANDLE = Registry.register(Registries.ITEM, Dreamrift.id("watch_candle"), new WatchCandleItem(new FabricItemSettings().maxCount(16)));
    public static final EntityType<HollowGuardEntity> HOLLOW_GUARD = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("hollow_guard"),
        FabricEntityTypeBuilder.<HollowGuardEntity>create(SpawnGroup.MISC, HollowGuardEntity::new).dimensions(EntityDimensions.changing(0.6F, 1.975F)).trackRangeBlocks(80).build());
    public static final EntityType<GuardArrow> GUARD_ARROW = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("guard_arrow"),
        FabricEntityTypeBuilder.<GuardArrow>create(SpawnGroup.MISC, GuardArrow::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F)).trackRangeBlocks(64).trackedUpdateRate(20).disableSaving().disableSummon().build());

    private static final RegistryKey<ItemGroup> TAB = RegistryKey.of(RegistryKeys.ITEM_GROUP, Dreamrift.id("main"));

    private Watch() {
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 == 13) {
                LaidDown.of(server).morning(server);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> HollowGuardEntity.forget());
        FabricDefaultAttributeRegistry.register(HOLLOW_GUARD, HollowGuardEntity.attributes());
        Fitted.knows(QuietGear.LENS);
        ItemGroupEvents.modifyEntriesEvent(TAB).register(entries -> {
            entries.add(STONE_OWL_ITEM);
            entries.add(WATCH_CANDLE);
        });
        // a candle is held to an armour stand: before the stand itself can take it for something to be put on
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            ItemStack held = player.getStackInHand(hand);
            if (!held.isOf(WATCH_CANDLE) || !(entity instanceof ArmorStandEntity stand) || player.isSpectator()) {
                return ActionResult.PASS;
            }
            if (!(player instanceof ServerPlayerEntity p)) {
                return ActionResult.SUCCESS;
            }
            return HollowGuardEntity.raise(p, stand, held) ? ActionResult.SUCCESS : ActionResult.FAIL;
        });
    }
}
