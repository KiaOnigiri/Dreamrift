package com.windykindy49.dreamrift.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.registry.ModBlocks;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.advancement.Advancement;
import net.minecraft.block.BlockState;
import net.minecraft.command.argument.BlockArgumentParser;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Events of the day that are described by data, so that a data pack or another mod adds its own without touching code. An event is a
 * condition and what is put into the dream: {@code data/<namespace>/dreamrift_diary/<name>.json}.
 *
 * <pre>
 * {
 *   "when": { "killed": "minecraft:witch" },        one of: "killed" (a creature, or #a tag of creatures) — the player killed it;
 *                                                   "broke" (a block, or #a tag of blocks) — the player broke it;
 *                                                   "entered" (a dimension) — the player came into it;
 *                                                   "advancement" (an advancement) — the player earned it, since they last slept
 *   "weight": 45,                                   how bright: the three brightest events of a day come into the dream (1 to 100; 50 if left out)
 *   "once": false,                                  true: it comes to a player once and never again (an advancement always does)
 *   "puts": {                                       an islet at the rim of the dream, a path to it, and on it:
 *     "floor": "minecraft:mud",                     what its top is made of (dreamstone if left out)
 *     "radius": 4,                                  3 to 6
 *     "build": { "key": {"#": "minecraft:iron_bars"}, "layers": [["###", "# #", "###"]] },
 *                                                   layers from the floor up, each a picture seen from above, rows north to south, a space is nothing
 *     "blocks": [ {"at": [0, 0, 0], "block": "minecraft:lantern"} ],     or block by block: east, up, south of the middle of the floor
 *     "mob": { "type": "minecraft:witch", "count": 1 },                  shades in that shape, 1 to 4
 *     "dreams": 3                                   dreams lying there, 0 to 12
 *   },
 *   "line": "diary.mymod.witch"                     what the dreamer is told as the dream opens: a key of a language file, or the words themselves
 * }
 * </pre>
 */
public final class DiaryEvents {
    /** The kind such an event is written into the diary under; its subject is the name of the event. */
    public static final String TYPE = "told";
    public static final String KILLED = "killed", BROKE = "broke", ENTERED = "entered", ADVANCEMENT = "advancement";
    /** How far from the middle of the dream the islet of such an event lies. */
    public static final int OUT = 23;

    public record Put(BlockPos at, BlockState state) {
    }

    public record Event(Identifier id, String when, String what, int weight, boolean once, BlockState floor, int radius, List<Put> blocks, EntityType<?> mob, int mobs,
                        int dreams, String line) {
        boolean matches(Identifier thing, java.util.function.Predicate<Identifier> inTag) {
            return this.what.startsWith("#") ? inTag.test(new Identifier(this.what.substring(1))) : thing.toString().equals(this.what);
        }
    }

    private static final Map<Identifier, Event> EVENTS = new LinkedHashMap<>();

    private DiaryEvents() {
    }

    public static Collection<Event> all() {
        return EVENTS.values();
    }

    public static Event get(String id) {
        Identifier key = Identifier.tryParse(id);
        return key == null ? null : EVENTS.get(key);
    }

    private static BlockState state(String text) throws Exception {
        return BlockArgumentParser.block(Registries.BLOCK.getReadOnlyWrapper(), text, false).blockState();
    }

    /** Reads one event; throws with words that say what is wrong with it. */
    public static Event read(Identifier id, JsonObject json) throws Exception {
        JsonObject when = JsonHelper.getObject(json, "when");
        String kind = null, what = null;
        for (String k : new String[]{KILLED, BROKE, ENTERED, ADVANCEMENT}) {
            if (when.has(k)) {
                if (kind != null) {
                    throw new IllegalArgumentException("\"when\" names two conditions; an event has one");
                }
                kind = k;
                what = JsonHelper.getString(when, k);
            }
        }
        if (kind == null) {
            throw new IllegalArgumentException("\"when\" names none of killed, broke, entered, advancement");
        }
        if (Identifier.tryParse(what.startsWith("#") ? what.substring(1) : what) == null || what.startsWith("#") && !(kind.equals(KILLED) || kind.equals(BROKE))) {
            throw new IllegalArgumentException("\"" + what + "\" is not a name the condition \"" + kind + "\" can take");
        }
        JsonObject puts = JsonHelper.getObject(json, "puts");
        BlockState floor = puts.has("floor") ? state(JsonHelper.getString(puts, "floor")) : ModBlocks.DREAMSTONE.getDefaultState();
        int radius = Math.max(3, Math.min(6, JsonHelper.getInt(puts, "radius", 4)));
        List<Put> blocks = new ArrayList<>();
        if (puts.has("build")) {
            JsonObject build = JsonHelper.getObject(puts, "build");
            Map<Character, BlockState> key = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> e : JsonHelper.getObject(build, "key").entrySet()) {
                if (e.getKey().length() != 1 || e.getKey().equals(" ")) {
                    throw new IllegalArgumentException("a key of \"build\" is one character, and not a space: \"" + e.getKey() + "\"");
                }
                key.put(e.getKey().charAt(0), state(e.getValue().getAsString()));
            }
            JsonArray layers = JsonHelper.getArray(build, "layers");
            for (int y = 0; y < layers.size(); y++) {
                JsonArray rows = layers.get(y).getAsJsonArray();
                for (int z = 0; z < rows.size(); z++) {
                    String row = rows.get(z).getAsString();
                    for (int x = 0; x < row.length(); x++) {
                        char c = row.charAt(x);
                        if (c == ' ') {
                            continue;
                        }
                        if (!key.containsKey(c)) {
                            throw new IllegalArgumentException("\"build\" draws with '" + c + "', which its key does not name");
                        }
                        blocks.add(new Put(new BlockPos(x - row.length() / 2, y, z - rows.size() / 2), key.get(c)));
                    }
                }
            }
        }
        if (puts.has("blocks")) {
            for (JsonElement e : JsonHelper.getArray(puts, "blocks")) {
                JsonObject b = e.getAsJsonObject();
                JsonArray at = JsonHelper.getArray(b, "at");
                blocks.add(new Put(new BlockPos(at.get(0).getAsInt(), at.get(1).getAsInt(), at.get(2).getAsInt()), state(JsonHelper.getString(b, "block"))));
            }
        }
        for (Put p : blocks) {
            if (Math.abs(p.at().getX()) > radius || Math.abs(p.at().getZ()) > radius || p.at().getY() < 0 || p.at().getY() > 12) {
                throw new IllegalArgumentException("a block at " + p.at().toShortString() + " lies off the islet: it reaches " + radius + " blocks from its middle and 12 up");
            }
        }
        EntityType<?> mob = null;
        int mobs = 0;
        if (puts.has("mob")) {
            JsonObject m = JsonHelper.getObject(puts, "mob");
            String type = JsonHelper.getString(m, "type");
            mob = EntityType.get(type).orElseThrow(() -> new IllegalArgumentException("no creature is called \"" + type + "\""));
            mobs = Math.max(1, Math.min(4, JsonHelper.getInt(m, "count", 1)));
        }
        return new Event(id, kind, what, Math.max(1, Math.min(100, JsonHelper.getInt(json, "weight", 50))), JsonHelper.getBoolean(json, "once", false) || kind.equals(ADVANCEMENT),
            floor, radius, List.copyOf(blocks), mob, mobs, Math.max(0, Math.min(12, JsonHelper.getInt(puts, "dreams", 0))), JsonHelper.getString(json, "line", ""));
    }

    public static void init() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Dreamrift.id("diary");
            }

            @Override
            public void reload(ResourceManager manager) {
                EVENTS.clear();
                for (Map.Entry<Identifier, Resource> e : manager.findResources("dreamrift_diary", id -> id.getPath().endsWith(".json")).entrySet()) {
                    String path = e.getKey().getPath();
                    Identifier id = new Identifier(e.getKey().getNamespace(), path.substring("dreamrift_diary/".length(), path.length() - 5));
                    try (BufferedReader reader = e.getValue().getReader()) {
                        EVENTS.put(id, read(id, JsonParser.parseReader(reader).getAsJsonObject()));
                    } catch (Exception ex) {
                        Dreamrift.LOG.error("Dreamrift: the event of the day {} is described badly: {}", id, ex.getMessage());
                    }
                }
                Dreamrift.LOG.info("Dreamrift: {} events of the day described by data", EVENTS.size());
            }
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (source.getAttacker() instanceof ServerPlayerEntity player && !DreamWorld.isDreamWorld(player.getWorld())) {
                Identifier type = Registries.ENTITY_TYPE.getId(entity.getType());
                happened(player, KILLED, type, tag -> entity.getType().isIn(TagKey.of(RegistryKeys.ENTITY_TYPE, tag)));
            }
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (player instanceof ServerPlayerEntity sp && !DreamWorld.isDreamWorld(world)) {
                happened(sp, BROKE, Registries.BLOCK.getId(state.getBlock()), tag -> state.isIn(TagKey.of(RegistryKeys.BLOCK, tag)));
            }
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, from, to) -> {
            if (!DreamWorld.isDreamWorld(to)) {
                happened(player, ENTERED, to.getRegistryKey().getValue(), tag -> false);
            }
        });
    }

    private static void happened(ServerPlayerEntity player, String kind, Identifier thing, java.util.function.Predicate<Identifier> inTag) {
        for (Event e : EVENTS.values()) {
            if (e.when().equals(kind) && e.matches(thing, inTag)) {
                note(player, e);
            }
        }
    }

    /** Writes the event into the diary of one who keeps one. One that comes once comes once. */
    public static boolean note(ServerPlayerEntity player, Event e) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        if (d == null || !d.awakened) {
            return false;
        }
        if (e.once()) {
            if (d.known.contains("diary." + e.id())) {
                return false;
            }
            d.known.add("diary." + e.id());
        }
        DayDiary.note(player, TYPE, e.id().toString(), e.weight());
        return true;
    }

    /**
     * Looks, as a dreamer falls asleep, at which advancements they have earned since they last slept. The first time it looks at a
     * player, what they had earned before is only taken note of: it happened on some other day.
     */
    public static void poll(ServerPlayerEntity player, Dreamer d) {
        boolean first = d.known.add("diary.looked");
        for (Event e : EVENTS.values()) {
            if (!e.when().equals(ADVANCEMENT) || d.known.contains("diary." + e.id())) {
                continue;
            }
            Advancement a = player.getServer().getAdvancementLoader().get(new Identifier(e.what()));
            if (a != null && player.getAdvancementTracker().getProgress(a).isDone()) {
                if (first) {
                    d.known.add("diary." + e.id());
                } else {
                    note(player, e);
                }
            }
        }
    }

    /** Lays what the event puts into the dream. Returns how much of the way round the middle it used up; nothing, if the event is no longer described. */
    static double lay(DreamWorld.Plan plan, ServerPlayerEntity player, BlockPos o, NbtCompound event, double free, List<BlockPos> centre) {
        Event e = get(event.getString("data"));
        if (e == null) {
            return 0.0;
        }
        int r = e.radius();
        BlockPos at = o.add((int)Math.round(Math.cos(free) * OUT), 0, (int)Math.round(Math.sin(free) * OUT));
        // an islet: its top of the stuff the event names, rounded off under with dreamstone and hung with cloud wool
        DreamWorld.pad(plan, at.down(), r, e.floor());
        DreamWorld.pad(plan, at.down(2), r - 1, ModBlocks.DREAMSTONE.getDefaultState());
        DreamWorld.pad(plan, at.down(3), Math.max(1, r - 3), ModBlocks.DREAMSTONE.getDefaultState());
        for (int k = 0; k < r * 2; k++) {
            double a = plan.random.nextDouble() * Math.PI * 2.0, far = r - 1.5 + plan.random.nextDouble() * 1.5;
            BlockPos hang = at.add((int)Math.round(Math.cos(a) * far), -3, (int)Math.round(Math.sin(a) * far));
            if (plan.world.getBlockState(hang).isAir() && !plan.world.getBlockState(hang.up()).isAir()) {
                plan.set(hang, ModBlocks.CLOUD_WOOL.getDefaultState());
            }
        }
        int top = 2;
        for (Put p : e.blocks()) {
            plan.set(at.add(p.at()), p.state());
            top = Math.max(top, p.at().getY() + 1);
        }
        plan.box(at.add(-r, -3, -r), at.add(r, top + 1, r));
        // where one can stand on it: on its floor, with nothing of the build there or overhead
        List<BlockPos> spots = new ArrayList<>();
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                BlockPos s = at.add(dx, 0, dz);
                if (dx * dx + dz * dz <= (r - 1) * (r - 1) && plan.world.getBlockState(s).getCollisionShape(plan.world, s).isEmpty()
                    && plan.world.getBlockState(s.up()).getCollisionShape(plan.world, s.up()).isEmpty() && !plan.world.getBlockState(s.down()).getCollisionShape(plan.world, s.down()).isEmpty()) {
                    spots.add(s);
                }
            }
        }
        if (spots.isEmpty()) {
            // (the build fills the islet: the path comes to its rim)
            DreamWorld.bridgeTo(plan, centre, o, at, r);
        } else {
            DreamWorld.bridgeTo(plan, centre, spots);
            plan.spots.addAll(spots);
        }
        for (int k = 0; k < e.mobs() && !spots.isEmpty(); k++) {
            DreamWorld.shade(plan, spots.get(plan.random.nextInt(spots.size())), e.mob(), false);
        }
        for (int k = 0; k < e.dreams(); k++) {
            BlockPos s = spots.isEmpty() ? at.up(top) : spots.get(plan.random.nextInt(spots.size()));
            DreamWorld.mote(plan, Vec3d.ofBottomCenter(s).add(0.0, 0.9 + plan.random.nextDouble() * 0.8, 0.0));
        }
        if (player != null && !e.line().isEmpty()) {
            player.sendMessage(Text.translatable(e.line()).formatted(Formatting.GRAY, Formatting.ITALIC), false);
        }
        return 0.9;
    }
}
