package com.windykindy49.dreamrift.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.Dreamrift;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

/**
 * What creatures dream of. Every dream of a creature is described by data, not by code: a file in {@code data/<namespace>/dreamrift_dreams}
 * names the creatures it is for and says what their dream is made of. A creature from another mod gets a dream by adding such a file;
 * one that has none dreams the dream of its kind.
 */
public final class MobDreams {
    public record Scatter(BlockState block, float chance) {
    }

    public record Template(Identifier id, List<Identifier> entities, String group, int radius, BlockState ground, BlockState soil, List<Scatter> scatter,
                           BlockState log, BlockState leaves, int trees, BlockState pillar, int pillars, int pillarHeight, BlockState pool,
                           int motes, int shades, Identifier shade, boolean dark, boolean stall) {
    }

    private static final List<Template> TEMPLATES = new ArrayList<>();

    private MobDreams() {
    }

    public static void init() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Dreamrift.id("mob_dreams");
            }

            @Override
            public void reload(ResourceManager manager) {
                TEMPLATES.clear();
                for (Map.Entry<Identifier, Resource> e : manager.findResources("dreamrift_dreams", p -> p.getPath().endsWith(".json")).entrySet()) {
                    try (Reader reader = e.getValue().getReader()) {
                        TEMPLATES.add(parse(e.getKey(), JsonParser.parseReader(reader).getAsJsonObject()));
                    } catch (Exception ex) {
                        Dreamrift.LOG.error("Bad dream description {}: {}", e.getKey(), ex.toString());
                    }
                }
                Dreamrift.LOG.info("Dreamrift: {} dreams of creatures described", TEMPLATES.size());
            }
        });
    }

    private static BlockState block(JsonObject json, String key, Block fallback) {
        if (!json.has(key)) {
            return fallback == null ? null : fallback.getDefaultState();
        }
        Identifier id = new Identifier(JsonHelper.getString(json, key));
        return Registries.BLOCK.containsId(id) ? Registries.BLOCK.get(id).getDefaultState() : fallback == null ? null : fallback.getDefaultState();
    }

    private static Template parse(Identifier id, JsonObject json) {
        List<Identifier> entities = new ArrayList<>();
        for (JsonElement e : JsonHelper.getArray(json, "entities", new JsonArray())) {
            entities.add(new Identifier(e.getAsString()));
        }
        List<Scatter> scatter = new ArrayList<>();
        for (JsonElement e : JsonHelper.getArray(json, "scatter", new JsonArray())) {
            JsonObject o = e.getAsJsonObject();
            BlockState st = block(o, "block", null);
            if (st != null) {
                scatter.add(new Scatter(st, JsonHelper.getFloat(o, "chance", 0.05F)));
            }
        }
        return new Template(id, entities, JsonHelper.getString(json, "group", ""), Math.max(5, Math.min(14, JsonHelper.getInt(json, "radius", 9))),
            block(json, "ground", Blocks.GRASS_BLOCK), block(json, "soil", Blocks.DIRT), scatter,
            block(json, "log", null), block(json, "leaves", null), JsonHelper.getInt(json, "trees", 0),
            block(json, "pillar", null), JsonHelper.getInt(json, "pillars", 0), JsonHelper.getInt(json, "pillar_height", 3), block(json, "pool", null),
            JsonHelper.getInt(json, "motes", 6), JsonHelper.getInt(json, "shades", 0), new Identifier(JsonHelper.getString(json, "shade", "minecraft:zombie")),
            JsonHelper.getBoolean(json, "dark", false), JsonHelper.getBoolean(json, "stall", false));
    }

    public static String groupOf(EntityType<?> type) {
        if (type == EntityType.VILLAGER || type == EntityType.WANDERING_TRADER) {
            return "villager";
        }
        SpawnGroup g = type.getSpawnGroup();
        if (g == SpawnGroup.MONSTER) {
            return "monster";
        }
        if (g == SpawnGroup.WATER_CREATURE || g == SpawnGroup.WATER_AMBIENT || g == SpawnGroup.UNDERGROUND_WATER_CREATURE || g == SpawnGroup.AXOLOTLS) {
            return "water";
        }
        return g == SpawnGroup.AMBIENT ? "ambient" : "creature";
    }

    /** The dream of this kind of creature: one written for it by name, else the dream of its group, else a plain meadow. */
    /** A dream described under this name, whoever it is for; null if there is none. */
    public static Template byName(String path) {
        for (Template t : TEMPLATES) {
            String p = t.id.getPath();
            if (p.equals(path) || p.endsWith("/" + path + ".json") || p.endsWith("/" + path)) {
                return t;
            }
        }
        return null;
    }

    /** The dream of some creature or other: any of those described. */
    public static Template any(java.util.Random random) {
        return TEMPLATES.isEmpty() ? of(EntityType.SHEEP) : TEMPLATES.get(random.nextInt(TEMPLATES.size()));
    }

    public static Template of(EntityType<?> type) {
        Identifier id = Registries.ENTITY_TYPE.getId(type);
        String group = groupOf(type);
        Template byGroup = null;
        for (Template t : TEMPLATES) {
            if (t.entities.contains(id)) {
                return t;
            }
            if (byGroup == null && t.entities.isEmpty() && t.group.equals(group)) {
                byGroup = t;
            }
        }
        if (byGroup != null) {
            return byGroup;
        }
        return new Template(Dreamrift.id("fallback"), List.of(), group, 8, Blocks.GRASS_BLOCK.getDefaultState(), Blocks.DIRT.getDefaultState(), List.of(),
            null, null, 0, null, 0, 0, null, 6, group.equals("monster") ? 2 : 0, id, group.equals("monster"), false);
    }

    public static int count() {
        return TEMPLATES.size();
    }
}
