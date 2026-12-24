package com.windykindy49.dreamrift.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.NightmarePropEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.structure.StructureStart;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.VillageGossipType;
import net.minecraft.world.gen.structure.Structure;

/**
 * Places dream too. One who falls asleep with a travel pillow inside a building comes not into their own dream but into the dream of the place,
 * and sees its history. The dream of each building is gone through once; it takes its time, and the body lies in the building all the while.
 * Which buildings dream what is described by data, so a building of another mod gets a dream with a datapack.
 */
public final class PlaceDreams {
    public record Place(Identifier id, String structures, String dimension, String template, String rule, String reward) {
    }

    private static final List<Place> PLACES = new ArrayList<>();
    private static final Map<UUID, int[]> WATCHING = new HashMap<>();
    /** Ticks between the scenes of a place's history; after the third the memory of the place can be taken. */
    public static int scene = 2000;
    public static final String FIGURE = "dreamrift.place_figure";

    private PlaceDreams() {
    }

    public static int count() {
        return PLACES.size();
    }

    public static Place byId(String id) {
        for (Place p : PLACES) {
            if (p.id.toString().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public static void init() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Dreamrift.id("places");
            }

            @Override
            public void reload(ResourceManager manager) {
                PLACES.clear();
                for (Map.Entry<Identifier, Resource> e : manager.findResources("dreamrift_places", id -> id.getPath().endsWith(".json")).entrySet()) {
                    try (BufferedReader reader = e.getValue().getReader()) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        String path = e.getKey().getPath();
                        Identifier id = new Identifier(e.getKey().getNamespace(), path.substring("dreamrift_places/".length(), path.length() - 5));
                        PLACES.add(new Place(id, JsonHelper.getString(json, "structures", ""), JsonHelper.getString(json, "dimension", ""), JsonHelper.getString(json, "template"),
                            JsonHelper.getString(json, "rule", ""), JsonHelper.getString(json, "reward", "dreams")));
                    } catch (Exception ex) {
                        Dreamrift.LOG.error("Dreamrift: the dream of the place {} is described badly", e.getKey(), ex);
                    }
                }
                // places bound to a building come before those that are a whole dimension
                PLACES.sort((a, b) -> Boolean.compare(a.structures.isEmpty(), b.structures.isEmpty()));
                Dreamrift.LOG.info("Dreamrift: {} dreams of places described", PLACES.size());
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(PlaceDreams::tick);
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() || !(entity instanceof NightmarePropEntity prop) || prop.getKind() != NightmarePropEntity.MEMORY || !(player instanceof ServerPlayerEntity sp)) {
                return ActionResult.PASS;
            }
            if (hand == Hand.MAIN_HAND) {
                claim(sp, prop);
            }
            return ActionResult.SUCCESS;
        });
    }

    private static String key(Place place, ServerWorld world, StructureStart start) {
        return "place." + place.id + "." + world.getRegistryKey().getValue() + "." + (start == null ? "all" : start.getPos().x + "." + start.getPos().z);
    }

    private static StructureStart startAt(ServerWorld world, BlockPos pos, Place place) {
        if (place.structures.isEmpty()) {
            return null;
        }
        Registry<Structure> registry = world.getRegistryManager().get(RegistryKeys.STRUCTURE);
        List<Structure> all = new ArrayList<>();
        if (place.structures.startsWith("#")) {
            registry.getEntryList(TagKey.of(RegistryKeys.STRUCTURE, new Identifier(place.structures.substring(1)))).ifPresent(list -> {
                for (RegistryEntry<Structure> e : list) {
                    all.add(e.value());
                }
            });
        } else {
            for (String s : place.structures.split(",")) {
                Structure st = registry.get(new Identifier(s.trim()));
                if (st != null) {
                    all.add(st);
                }
            }
        }
        for (Structure st : all) {
            StructureStart start = Places.startAt(world, pos, st);
            if (start != null) {
                return start;
            }
        }
        return null;
    }

    /**
     * The place whose dream someone lying down here with a pillow would see, or null: a building whose dream they have not gone through yet,
     * or a whole world that dreams heavily every time.
     */
    public static Place find(ServerPlayerEntity player, Dreamer d, ServerWorld world, BlockPos pos) {
        for (Place place : PLACES) {
            if (!place.dimension.isEmpty() && !place.dimension.equals(world.getRegistryKey().getValue().toString())) {
                continue;
            }
            if (place.structures.isEmpty()) {
                if (!place.dimension.isEmpty()) {
                    d.placeKey = "";
                    return place;
                }
                continue;
            }
            StructureStart start = startAt(world, pos, place);
            if (start != null) {
                String key = key(place, world, start);
                if (!d.known.contains(key)) {
                    d.placeKey = key;
                    return place;
                }
                return null;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------ the history of the place

    private static void figure(ServerWorld world, EntityType<?> type, BlockPos at, float yaw, boolean shade) {
        Entity e = shade ? new ShadeEntity(ModEntities.SHADE, world) : type.create(world);
        if (!(e instanceof MobEntity mob)) {
            return;
        }
        if (mob instanceof ShadeEntity s) {
            s.setSource(type);
        }
        mob.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0.0F);
        mob.headYaw = yaw;
        mob.bodyYaw = yaw;
        mob.setAiDisabled(true);
        mob.setInvulnerable(true);
        mob.setSilent(true);
        mob.setPersistent();
        mob.addCommandTag(FIGURE);
        world.spawnEntity(mob);
        world.spawnParticles(ModParticles.DREAM_DUST, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, 10, 0.3, 0.6, 0.3, 0.01);
    }

    private static void ring(ServerWorld world, BlockPos o, EntityType<?> type, int n, double r, double turn, boolean shade) {
        for (int i = 0; i < n; i++) {
            double a = turn + Math.PI * 2.0 * i / n;
            BlockPos at = DreamWorld.standNear(world, o.add((int)Math.round(Math.cos(a) * r), 0, (int)Math.round(Math.sin(a) * r)));
            figure(world, type, at, (float)(Math.atan2(o.getZ() - at.getZ(), o.getX() - at.getX()) * 180.0 / Math.PI) - 90.0F, shade);
        }
    }

    /** One scene of the history: who appears, and what is said of it. */
    private static void play(ServerPlayerEntity player, Dreamer d, Place place, int n) {
        ServerWorld world = player.getServerWorld();
        BlockPos o = DreamWorld.origin(d.plot);
        switch (place.reward) {
            case "village" -> ring(world, o, EntityType.VILLAGER, n == 1 ? 3 : n == 2 ? 4 : 5, 2.0 + n * 1.5, n * 0.7, false);
            case "mine" -> {
                ring(world, o, EntityType.VILLAGER, 2 + n, 3.0 + n, n * 0.9, true);
                if (n == 3) {
                    figure(world, EntityType.MINECART, o, 0.0F, false);
                }
            }
            case "ship" -> ring(world, o, n == 3 ? EntityType.DROWNED : EntityType.VILLAGER, 2 + n, 3.5, n * 0.5, n == 3);
            case "temple" -> ring(world, o, n == 3 ? EntityType.HUSK : EntityType.VILLAGER, 3, 2.5 + n, n * 1.1, n == 3);
            case "stronghold" -> {
                ring(world, o, EntityType.VILLAGER, 2 + n, 4.0, n * 0.6, false);
                if (n == 3) {
                    for (int i = 0; i < 12; i++) {
                        double a = Math.PI * 2.0 * i / 12.0;
                        BlockPos at = o.add((int)Math.round(Math.cos(a) * 2.0), 0, (int)Math.round(Math.sin(a) * 2.0));
                        if (world.getBlockState(at).isAir()) {
                            world.setBlockState(at, Blocks.END_PORTAL_FRAME.getDefaultState().with(net.minecraft.block.EndPortalFrameBlock.EYE, i % 3 != 0), 3);
                        }
                    }
                }
            }
            case "ancient_city" -> {
                if (n < 3) {
                    ring(world, o, EntityType.VILLAGER, 3 * n, 3.0 + n * 2.0, n * 0.4, true);
                    for (int i = 0; i < 6 * n; i++) {
                        BlockPos at = DreamWorld.standNear(world, o.add(world.random.nextInt(15) - 7, 0, world.random.nextInt(15) - 7));
                        if (world.getBlockState(at).isAir()) {
                            world.setBlockState(at, Blocks.SOUL_LANTERN.getDefaultState(), 3);
                        }
                    }
                } else {
                    // the moment when everything goes out
                    for (BlockPos p : BlockPos.iterate(o.add(-12, -2, -12), o.add(12, 6, 12))) {
                        if (world.getBlockState(p).isOf(Blocks.SOUL_LANTERN)) {
                            world.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
                            world.spawnParticles(net.minecraft.particle.ParticleTypes.SMOKE, p.getX() + 0.5, p.getY() + 0.4, p.getZ() + 0.5, 4, 0.1, 0.1, 0.1, 0.01);
                        }
                    }
                    for (Entity e : world.getOtherEntities(null, new net.minecraft.util.math.Box(o).expand(16.0), x -> x.getCommandTags().contains(FIGURE))) {
                        e.discard();
                    }
                    world.playSound(null, o, com.windykindy49.dreamrift.registry.ModSounds.HEART, SoundCategory.AMBIENT, 3.0F, 0.8F);
                }
            }
            case "end_city" -> ring(world, o, n == 3 ? EntityType.SHULKER : EntityType.ENDERMAN, 1 + n, 4.0 + n, n * 0.8, false);
            default -> {
            }
        }
        player.sendMessage(Text.translatable("place.dreamrift." + place.id.getPath() + ".scene" + n).formatted(Formatting.LIGHT_PURPLE, Formatting.ITALIC), false);
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 1.0F, 0.6F + n * 0.15F);
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.peek(server, player.getUuid());
            if (d == null || !d.asleep || d.place == null || d.place.isEmpty() || !SleepManager.isDreaming(player)) {
                WATCHING.remove(player.getUuid());
                continue;
            }
            Place place = byId(d.place);
            if (place == null) {
                continue;
            }
            int[] t = WATCHING.computeIfAbsent(player.getUuid(), k -> new int[]{0});
            t[0]++;
            // a heavy place is a nightmare: its history is its rule, and its memory is given by beating it
            boolean heavy = !place.rule.isEmpty();
            if (!heavy) {
                for (int n = 1; n <= 3; n++) {
                    if (t[0] == 20 + (n - 1) * scene) {
                        play(player, d, place, n);
                    }
                }
            } else if (t[0] == 20) {
                player.sendMessage(Text.translatable("place.dreamrift." + place.id.getPath() + ".scene1").formatted(Formatting.DARK_RED, Formatting.ITALIC), false);
            }
            Nightmares.Session s = Nightmares.of(player.getUuid());
            boolean ready = heavy ? s != null && s.solved : t[0] == 20 + 3 * scene;
            if (ready && !d.placeReady) {
                d.placeReady = true;
                BlockPos at = DreamWorld.standNear(player.getServerWorld(), heavy ? player.getBlockPos() : DreamWorld.origin(d.plot));
                NightmarePropEntity memory = new NightmarePropEntity(ModEntities.NIGHTMARE_PROP, player.getServerWorld());
                memory.setKind(NightmarePropEntity.MEMORY);
                memory.setPosition(at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5);
                player.getServerWorld().spawnEntity(memory);
                player.sendMessage(Text.translatable("message.dreamrift.place.memory").formatted(Formatting.GOLD), false);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ what the place gives

    private static void later(Dreamer d, ItemStack stack) {
        d.pending.add(stack.writeNbt(new NbtCompound()));
    }

    private static void claim(ServerPlayerEntity player, NightmarePropEntity prop) {
        Dreamer d = DreamerState.of(player);
        Place place = d.place == null ? null : byId(d.place);
        if (place == null || d.placeDone) {
            return;
        }
        d.placeDone = true;
        if (!d.placeKey.isEmpty()) {
            d.known.add(d.placeKey);
        }
        if (d.known.add("atlas." + place.id)) {
            int kinds = d.bump("atlas_kinds", 1);
            if (kinds % 5 == 0) {
                Stars.earn(player, "atlas");
            }
        }
        ServerWorld world = player.getServerWorld();
        switch (place.reward) {
            case "village" -> later(d, new ItemStack(ModItems.VILLAGER_TOKEN, 3));
            case "stronghold" -> later(d, new ItemStack(ModItems.SONNIK_PAGE));
            case "ancient_city" -> {
                later(d, DreamEssenceItem.of("dreamrift:ancient_city"));
                later(d, com.windykindy49.dreamrift.item.StoryPageItem.next(d));
            }
            case "end_city" -> later(d, DreamFragmentItem.of(EntityType.SHULKER));
            case "nether" -> later(d, new ItemStack(ModItems.NIGHTMARE_SCRAP, 2));
            default -> {
            }
        }
        for (int i = 0; i < 10; i++) {
            com.windykindy49.dreamrift.entity.DreamMoteEntity mote = new com.windykindy49.dreamrift.entity.DreamMoteEntity(ModEntities.DREAM_MOTE, world);
            mote.setPosition(prop.getX() + world.random.nextDouble() * 4.0 - 2.0, prop.getY() + world.random.nextDouble(), prop.getZ() + world.random.nextDouble() * 4.0 - 2.0);
            world.spawnEntity(mote);
        }
        world.spawnParticles(ModParticles.DREAM_DUST, prop.getX(), prop.getY() + 0.3, prop.getZ(), 50, 0.5, 0.6, 0.5, 0.05);
        world.playSound(null, prop.getBlockPos(), com.windykindy49.dreamrift.registry.ModSounds.NIGHTMARE_SOLVED, SoundCategory.PLAYERS, 0.9F, 1.1F);
        player.sendMessage(Text.translatable("place.dreamrift." + place.id.getPath() + ".reward").formatted(Formatting.GOLD), false);
        prop.discard();
        Sonnik.learn(player, "place_dreams");
    }

    /** Waking from the dream of a place: what the dream promised is done in the waking world. */
    public static void onWake(ServerPlayerEntity player, Dreamer d, ServerWorld world, BlockPos body) {
        Place place = d.place == null ? null : byId(d.place);
        boolean done = d.placeDone;
        d.place = "";
        d.placeDone = false;
        d.placeReady = false;
        d.template = null;
        d.freeFlight = false;
        WATCHING.remove(player.getUuid());
        if (place == null || !done || world == null) {
            return;
        }
        int tillNoon = Math.max(Gifts.tillNoon(player), 2400);
        switch (place.reward) {
            case "village" -> {
                for (VillagerEntity v : world.getEntitiesByClass(VillagerEntity.class, new net.minecraft.util.math.Box(body).expand(64.0), e -> true)) {
                    v.getGossip().startGossip(player.getUuid(), VillageGossipType.MINOR_POSITIVE, 20);
                }
            }
            case "mine" -> {
                // the vein the miners never dug out
                BlockPos best = null;
                for (BlockPos p : BlockPos.iterate(body.add(-24, -12, -24), body.add(24, 12, 24))) {
                    BlockState st = world.getBlockState(p);
                    if ((st.isIn(BlockTags.DIAMOND_ORES) || st.isIn(BlockTags.GOLD_ORES) || st.isIn(BlockTags.REDSTONE_ORES) || st.isIn(BlockTags.LAPIS_ORES) || st.isIn(BlockTags.IRON_ORES))
                        && (best == null || p.getSquaredDistance(body) < best.getSquaredDistance(body) || st.isIn(BlockTags.DIAMOND_ORES) && !world.getBlockState(best).isIn(BlockTags.DIAMOND_ORES))) {
                        best = p.toImmutable();
                    }
                }
                if (best != null) {
                    for (BlockPos p : BlockPos.iterate(best.add(-2, -2, -2), best.add(2, 2, 2))) {
                        if (world.getBlockState(p).isOf(world.getBlockState(best).getBlock())) {
                            Highlights.add(player, world, p, tillNoon, false);
                        }
                    }
                    player.sendMessage(Text.translatable("message.dreamrift.place.vein", world.getBlockState(best).getBlock().getName(), Places.whereabouts(body, best), best.getY()).formatted(Formatting.GOLD), false);
                }
            }
            case "ship" -> {
                BlockPos at = world.locateStructure(net.minecraft.registry.tag.StructureTags.ON_TREASURE_MAPS, body, 100, false);
                if (at != null) {
                    ItemStack map = FilledMapItem.createMap(world, at.getX(), at.getZ(), (byte)1, true, true);
                    FilledMapItem.fillExplorationMap(world, map);
                    MapState.addDecorationsNbt(map, at, "+", MapIcon.Type.RED_X);
                    map.setCustomName(Text.translatable("item.dreamrift.treasure_memory").formatted(Formatting.LIGHT_PURPLE));
                    if (!player.getInventory().insertStack(map)) {
                        player.dropItem(map, false);
                    }
                    player.sendMessage(Text.translatable("message.dreamrift.place.treasure", Places.whereabouts(body, at)).formatted(Formatting.GOLD), false);
                }
            }
            case "temple" -> {
                Place p = place;
                StructureStart start = startAt(world, body, p);
                BlockBox box = start == null ? new BlockBox(body).expand(16) : Places.boxOf(start).expand(2);
                // the cellar of a temple lies under what the temple calls itself
                for (BlockPos q : BlockPos.iterate(box.getMinX(), Math.max(world.getBottomY(), box.getMinY() - 16), box.getMinZ(), box.getMaxX(), box.getMaxY(), box.getMaxZ())) {
                    BlockState st = world.getBlockState(q);
                    boolean trap = st.isOf(Blocks.TNT) || st.isOf(Blocks.STONE_PRESSURE_PLATE) || st.isOf(Blocks.TRIPWIRE_HOOK) || st.isOf(Blocks.TRIPWIRE) || st.isOf(Blocks.DISPENSER)
                        || st.isOf(Blocks.STICKY_PISTON) || st.isOf(Blocks.LEVER);
                    if (trap || world.getBlockEntity(q) instanceof ChestBlockEntity) {
                        Highlights.add(player, world, q, tillNoon, trap);
                    }
                }
                player.sendMessage(Text.translatable("message.dreamrift.place.traps").formatted(Formatting.GOLD), false);
            }
            case "stronghold" -> {
                BlockPos frame = null;
                StructureStart start = startAt(world, body, place);
                if (start != null) {
                    for (net.minecraft.structure.StructurePiece piece : start.getChildren()) {
                        if (piece instanceof net.minecraft.structure.StrongholdGenerator.PortalRoom) {
                            frame = new BlockPos(piece.getBoundingBox().getCenter());
                        }
                    }
                }
                if (frame != null) {
                    Highlights.add(player, world, frame, tillNoon, false);
                    player.sendMessage(Text.translatable("message.dreamrift.place.portal", Places.whereabouts(body, frame), frame.getY()).formatted(Formatting.GOLD), false);
                }
            }
            default -> {
            }
        }
    }
}
