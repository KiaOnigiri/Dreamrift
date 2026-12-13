package com.windykindy49.dreamrift.world;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.world.gen.structure.StructureType;

/** Structures of the mod. Each is built by code, block by block, so it can vary from one find to the next. */
public final class ModWorldgen {
    public static final StructurePieceType SLEEP_SHRINE_PIECE = Registry.register(Registries.STRUCTURE_PIECE, Dreamrift.id("sleep_shrine"),
        (StructurePieceType.Simple)SleepShrine.Piece::new);
    public static final StructureType<SleepShrine> SLEEP_SHRINE = Registry.register(Registries.STRUCTURE_TYPE, Dreamrift.id("sleep_shrine"), () -> SleepShrine.CODEC);

    public static final StructurePieceType BUILT_PIECE = Registry.register(Registries.STRUCTURE_PIECE, Dreamrift.id("built"), (StructurePieceType.Simple)BuiltStructure.Piece::new);
    public static final StructurePieceType AROUND_PIECE = Registry.register(Registries.STRUCTURE_PIECE, Dreamrift.id("around"), (StructurePieceType.Simple)BuiltStructure.Around::new);
    public static final StructureType<BuiltStructure> BUILT = Registry.register(Registries.STRUCTURE_TYPE, Dreamrift.id("built"), () -> BuiltStructure.CODEC);

    private ModWorldgen() {
    }

    private static final java.util.Set<net.minecraft.util.Identifier> OLD_CHESTS = java.util.Set.of(net.minecraft.loot.LootTables.ANCIENT_CITY_CHEST,
        net.minecraft.loot.LootTables.WOODLAND_MANSION_CHEST, net.minecraft.loot.LootTables.SIMPLE_DUNGEON_CHEST, net.minecraft.loot.LootTables.ABANDONED_MINESHAFT_CHEST,
        net.minecraft.loot.LootTables.STRONGHOLD_LIBRARY_CHEST);

    public static void init() {
        // the chests of old buildings sometimes hold a page of the dream book or a vial
        net.fabricmc.fabric.api.loot.v2.LootTableEvents.MODIFY.register((resources, loot, id, builder, source) -> {
            if (source.isBuiltin() && OLD_CHESTS.contains(id)) {
                builder.pool(net.minecraft.loot.LootPool.builder().with(net.minecraft.loot.entry.LootTableEntry.builder(Dreamrift.id("inject/old_chest"))));
            }
        });
    }
}
