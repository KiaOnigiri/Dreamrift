package com.windykindy49.dreamrift;

import com.mojang.datafixers.util.Pair;
import com.windykindy49.dreamrift.core.Places;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.gen.structure.Structure;

/**
 * A look at the structures of the mod as a real world grows them, not as the script plants them on flat ground: each is found, the land
 * it stands on is generated, and what it is made of is counted. Run on a world of the usual kind with -Ddreamrift.selftest=worldgen.
 */
final class DevWorldgen {
    private DevWorldgen() {
    }

    static void run(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        Registry<Structure> structures = server.getRegistryManager().get(RegistryKeys.STRUCTURE);
        for (String name : new String[]{"sleep_shrine", "moon_glade", "sleepy_well", "dreamers_circle", "thin_place", "abode", "black_crypt"}) {
            Identifier id = Dreamrift.id(name);
            Structure structure = structures.get(id);
            RegistryEntry<Structure> entry = structures.getEntry(structures.getRawId(structure)).orElse(null);
            long t0 = System.currentTimeMillis();
            Pair<BlockPos, RegistryEntry<Structure>> found = entry == null ? null
                : world.getChunkManager().getChunkGenerator().locateStructure(world, RegistryEntryList.of(entry), BlockPos.ORIGIN, 100, false);
            if (found == null) {
                Dreamrift.LOG.error("WORLDGEN " + name + ": none within 100 chunks");
                continue;
            }
            BlockPos at = found.getFirst();
            StructureStart start = world.getChunk(at.getX() >> 4, at.getZ() >> 4).getStructureStart(structure);
            if (start == null || !start.hasChildren()) {
                Dreamrift.LOG.error("WORLDGEN " + name + ": found at " + at + " but nothing starts there");
                continue;
            }
            // the land under it, and a ring of land around, so everything it is made of is laid
            BlockBox rough = start.getBoundingBox();
            for (int cx = (rough.getMinX() >> 4) - 1; cx <= (rough.getMaxX() >> 4) + 1; cx++) {
                for (int cz = (rough.getMinZ() >> 4) - 1; cz <= (rough.getMaxZ() >> 4) + 1; cz++) {
                    world.getChunk(cx, cz);
                }
            }
            BlockBox box = Places.boxOf(start);
            Map<String, Integer> made = new HashMap<>();
            int ground = world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, box.getMinX() - 2, box.getMinZ() - 2);
            for (BlockPos p : BlockPos.iterate(box.getMinX(), box.getMinY() - 6, box.getMinZ(), box.getMaxX(), box.getMaxY(), box.getMaxZ())) {
                BlockState s = world.getBlockState(p);
                Identifier block = Registries.BLOCK.getId(s.getBlock());
                if (block.getNamespace().equals("dreamrift") || s.isOf(net.minecraft.block.Blocks.WATER) || s.isOf(net.minecraft.block.Blocks.CHEST)) {
                    made.merge(block.getPath(), 1, Integer::sum);
                }
            }
            Map<String, Integer> living = new HashMap<>();
            for (Entity e : world.getOtherEntities(null, Box.from(box).expand(3.0), e -> Registries.ENTITY_TYPE.getId(e.getType()).getNamespace().equals("dreamrift"))) {
                living.merge(Registries.ENTITY_TYPE.getId(e.getType()).getPath(), 1, Integer::sum);
            }
            Dreamrift.LOG.info("WORLDGEN " + name + ": at " + at + " in " + world.getBiome(at).getKey().map(k -> k.getValue().getPath()).orElse("?") + ", box " + box.getMinX() + ".." + box.getMaxX() + " "
                + box.getMinY() + ".." + box.getMaxY() + " " + box.getMinZ() + ".." + box.getMaxZ() + ", ground beside it at " + ground + "; made of " + made + "; living " + living + "; "
                + (System.currentTimeMillis() - t0) + " ms");
        }
        Dreamrift.LOG.info("WORLDGEN DONE");
        server.stop(false);
    }
}
