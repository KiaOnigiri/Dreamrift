package com.windykindy49.dreamrift.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Pair;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.item.DreamItems;
import com.windykindy49.dreamrift.registry.ModItems;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.Structure;

/**
 * What creatures remember. Some kinds of creature keep the memory of a place: a cartographer of a temple or a village, an enderman
 * of a stronghold, a drowned of a shipwreck, a pillager of an outpost. In the dream of such a creature lies a shard of that memory,
 * one a creature a day; it goes out into the waking world as every shard does. One shard says what the creature remembers. Three
 * of one kind, laid on the interpreter's table, fold into a map to the place.
 *
 * <p>Which creatures remember what is described by data, a file in {@code data/<namespace>/dreamrift_memories} each: the creatures
 * (and, for villagers, the profession), the structures or tags of structures in the order they are looked for, and the name of the
 * place in the language files. A creature of another mod gets a memory by adding such a file.
 */
public final class Remembered {
    /** The kind a shard of a creature's memory is of, beside those of players' shards. */
    public static final String PLACE = "place";
    /** How many shards of one kind fold into a map. */
    public static final int FOLD = 3;
    /** A place nearer than this to where the creature slept is where it lives, not what it remembers: the next is looked for. */
    private static final int AT_HOME = 96;

    /** One memory: whose it is, what it is of. */
    public record Memory(Identifier id, List<Identifier> creatures, String profession, List<String> remembers, String place) {
    }

    private static volatile List<Memory> MEMORIES = List.of();

    private Remembered() {
    }

    public static void init() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Dreamrift.id("memories");
            }

            @Override
            public void reload(ResourceManager manager) {
                List<Memory> read = new ArrayList<>();
                for (Map.Entry<Identifier, Resource> e : manager.findResources("dreamrift_memories", p -> p.getPath().endsWith(".json")).entrySet()) {
                    try (Reader reader = e.getValue().getReader()) {
                        read.add(read(e.getKey(), JsonParser.parseReader(reader).getAsJsonObject()));
                    } catch (Exception ex) {
                        Dreamrift.LOG.error("Dreamrift: the memory {} is described badly: {}", e.getKey(), ex.getMessage());
                    }
                }
                // (one that names a profession is asked before one that is of every creature of the kind)
                read.sort(java.util.Comparator.comparing((Memory m) -> m.profession().isEmpty()).thenComparing(m -> m.id().toString()));
                MEMORIES = List.copyOf(read);
                Dreamrift.LOG.info("Dreamrift: {} memories of creatures described", read.size());
            }
        });
    }

    /** Reads one description; says what is wrong with a bad one. */
    public static Memory read(Identifier file, JsonObject json) {
        String path = file.getPath();
        path = path.substring(path.indexOf('/') + 1).replace(".json", "");
        List<Identifier> creatures = new ArrayList<>();
        for (JsonElement c : JsonHelper.getArray(json, "creatures")) {
            Identifier id = new Identifier(c.getAsString());
            if (!Registries.ENTITY_TYPE.containsId(id)) {
                throw new IllegalArgumentException("there is no creature " + id);
            }
            creatures.add(id);
        }
        if (creatures.isEmpty()) {
            throw new IllegalArgumentException("\"creatures\" names no one");
        }
        List<String> remembers = new ArrayList<>();
        for (JsonElement r : JsonHelper.getArray(json, "remembers")) {
            String what = r.getAsString();
            new Identifier(what.startsWith("#") ? what.substring(1) : what);
            remembers.add(what);
        }
        if (remembers.isEmpty()) {
            throw new IllegalArgumentException("\"remembers\" names no place");
        }
        return new Memory(new Identifier(file.getNamespace(), path), creatures, JsonHelper.getString(json, "profession", ""), remembers, JsonHelper.getString(json, "place", path));
    }

    public static List<Memory> all() {
        return MEMORIES;
    }

    public static Memory byId(String id) {
        for (Memory m : MEMORIES) {
            if (m.id().toString().equals(id)) {
                return m;
            }
        }
        return null;
    }

    /** What this creature remembers, or null. */
    public static Memory of(LivingEntity creature) {
        Identifier type = Registries.ENTITY_TYPE.getId(creature.getType());
        for (Memory m : MEMORIES) {
            if (!m.creatures().contains(type)) {
                continue;
            }
            if (m.profession().isEmpty() || creature instanceof VillagerEntity v && Registries.VILLAGER_PROFESSION.getId(v.getVillagerData().getProfession()).toString().equals(m.profession())) {
                return m;
            }
        }
        return null;
    }

    /** The shard of this memory, as it lies in the creature's dream. */
    public static ItemStack shard(Memory memory, LivingEntity creature) {
        NbtCompound data = new NbtCompound();
        data.putString("Kind", PLACE);
        data.putString("Owner", creature.getName().getString());
        data.putString("Of", memory.id().toString());
        data.putString("Place", memory.place());
        data.putLong("Pos", creature.getBlockPos().asLong());
        data.putString("World", creature.getWorld().getRegistryKey().getValue().toString());
        return DreamItems.Shard.of(data);
    }

    /** In the dream of a creature that remembers a place its shard lies, if this dreamer has not had one of this very creature today. */
    static void furnish(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos far) {
        LivingEntity host = d.hostUuid == null ? null : com.windykindy49.dreamrift.plane.Plane.sleeper(player.getServer(), d.hostUuid);
        Memory memory = host == null ? null : of(host);
        if (memory == null) {
            return;
        }
        long day = player.getServer().getOverworld().getTimeOfDay() / 24000L;
        NbtCompound taken = d.memory.getCompound("memories_laid");
        taken.getKeys().removeIf(k -> taken.getLong(k) < day);
        if (taken.contains(host.getUuid().toString())) {
            d.memory.put("memories_laid", taken);
            return;
        }
        taken.putLong(host.getUuid().toString(), day);
        d.memory.put("memories_laid", taken);
        // not where the scrap of the dream lies: at another spot of the islet, if there is one
        BlockPos at = far;
        for (int tries = 0; tries < 12 && !plan.spots.isEmpty(); tries++) {
            BlockPos spot = plan.spots.get(plan.random.nextInt(plan.spots.size()));
            if (spot.getSquaredDistance(far) >= 9.0) {
                at = spot;
                break;
            }
        }
        ItemEntity lying = new ItemEntity(plan.world, at.getX() + 0.5, at.getY() + 0.4, at.getZ() + 0.5, shard(memory, host), 0.0, 0.0, 0.0);
        lying.setNeverDespawn();
        lying.setPickupDelay(10);
        lying.setGlowing(true);
        plan.world.spawnEntity(lying);
        player.sendMessage(Text.translatable("message.dreamrift.memory.lies", host.getName()).formatted(Formatting.LIGHT_PURPLE, Formatting.ITALIC), false);
        Sonnik.learn(player, "shards");
    }

    /** Whether this is a shard of a creature's memory of a place. */
    public static boolean is(ItemStack stack) {
        return stack.isOf(ModItems.MEMORY_SHARD) && PLACE.equals(DreamItems.Shard.data(stack).getString("Kind"));
    }

    /** How many shards of the same memory as this one the player carries. */
    public static int carried(ServerPlayerEntity player, ItemStack shard) {
        String of = DreamItems.Shard.data(shard).getString("Of");
        int n = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack s = player.getInventory().getStack(i);
            n += is(s) && DreamItems.Shard.data(s).getString("Of").equals(of) ? 1 : 0;
        }
        return n;
    }

    /** Every structure this memory is of. */
    private static RegistryEntryList<Structure> structures(ServerWorld world, Memory memory) {
        Registry<Structure> registry = world.getRegistryManager().get(RegistryKeys.STRUCTURE);
        List<RegistryEntry<Structure>> all = new ArrayList<>();
        for (String what : memory.remembers()) {
            if (what.startsWith("#")) {
                registry.getEntryList(TagKey.of(RegistryKeys.STRUCTURE, new Identifier(what.substring(1)))).ifPresent(list -> list.forEach(all::add));
            } else {
                registry.getEntry(RegistryKey.of(RegistryKeys.STRUCTURE, new Identifier(what))).ifPresent(all::add);
            }
        }
        return RegistryEntryList.of(all);
    }

    /**
     * The place this memory is of: the nearest to where the creature slept that is not where it lives; null if there is none within
     * reach. Each asking passes over what an earlier map was drawn to, so a second map of the same memory leads somewhere new.
     */
    public static BlockPos place(ServerWorld world, Memory memory, BlockPos from) {
        RegistryEntryList<Structure> list = structures(world, memory);
        if (list.size() == 0) {
            return null;
        }
        for (int tries = 0; tries < 4; tries++) {
            Pair<BlockPos, RegistryEntry<Structure>> found = world.getChunkManager().getChunkGenerator().locateStructure(world, list, from, 100, true);
            if (found == null) {
                return null;
            }
            BlockPos at = found.getFirst();
            long dx = at.getX() - from.getX(), dz = at.getZ() - from.getZ();
            if (dx * dx + dz * dz >= (long)AT_HOME * AT_HOME) {
                return at;
            }
        }
        return null;
    }

    /**
     * Three shards of one memory fold into a map to the place: the three are taken out of the player's hands and pockets. Returns
     * the map, or null with a word to the player if they have too few or the place is not to be found.
     */
    public static ItemStack fold(ServerPlayerEntity player, ItemStack held) {
        NbtCompound data = DreamItems.Shard.data(held);
        Memory memory = byId(data.getString("Of"));
        if (carried(player, held) < FOLD) {
            player.sendMessage(Text.translatable("message.dreamrift.memory.need", FOLD).formatted(Formatting.GRAY), true);
            return null;
        }
        ServerWorld where = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(data.getString("World"))));
        BlockPos place = memory == null || where == null ? null : place(where, memory, BlockPos.fromLong(data.getLong("Pos")));
        if (place == null) {
            player.sendMessage(Text.translatable("message.dreamrift.memory.faint").formatted(Formatting.GRAY), true);
            return null;
        }
        String of = data.getString("Of");
        int left = FOLD;
        for (int i = 0; i < player.getInventory().size() && left > 0; i++) {
            ItemStack s = player.getInventory().getStack(i);
            if (is(s) && DreamItems.Shard.data(s).getString("Of").equals(of)) {
                player.getInventory().setStack(i, ItemStack.EMPTY);
                left--;
            }
        }
        ItemStack map = FilledMapItem.createMap(where, place.getX(), place.getZ(), (byte)2, true, true);
        FilledMapItem.fillExplorationMap(where, map);
        MapState.addDecorationsNbt(map, place, "+", MapIcon.Type.RED_X);
        map.setCustomName(Text.translatable("item.dreamrift.memory_map", Text.translatable("memory.dreamrift.place." + data.getString("Place"))).formatted(Formatting.LIGHT_PURPLE));
        DreamerState.of(player).bump("memory_maps", 1);
        Sonnik.learn(player, "shards");
        return map;
    }
}
