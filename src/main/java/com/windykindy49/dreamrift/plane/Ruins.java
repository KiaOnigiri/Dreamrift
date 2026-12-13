package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.entity.ChalkMarkEntity;
import com.windykindy49.dreamrift.entity.MemoryShardEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

/**
 * The ruins of forgotten dreams. The dream of a player who has not come for thirty days tears loose of its rift and comes to rest on an
 * island of the plane: their places stand there as their dream had them, gone to ruin. Where no one has left, a ruin is put together
 * out of the walker's own forgotten places, those that faded out of their dream because they stopped going there; and where there are
 * none of those either, the island keeps the ruin the plane made for it.
 *
 * <p>A ruin gives away nothing that could be used: it shows no coordinates, the chests in it are empty shapes, and nothing of it but
 * dreams, the blocks of the plane and one harmless shard comes out into the waking world. A guest may leave a note in chalk. When the
 * owner comes back, the ruin goes back into their dream, with the notes and the names of those who walked in it.
 */
public final class Ruins {
    public static final long DAY_MS = 86_400_000L;
    /** How long a player is away before their dream goes to ruin. A check sets it short. */
    public static long afterMs = 30L * DAY_MS;
    /** While set, no ruin is raised or haunted: for checks of other things, which a ruin rising beside them would stir. */
    public static boolean paused;
    public static final int HALF = Visits.RADIUS, UP = 8, NOTE_LENGTH = 48, NOTES_MOST = 12, FORGOTTEN_MOST = 6;
    public static final String DEPARTED = "departed", FORGOTTEN = "forgotten", WEAK = "dreamrift.ruin_nightmare", FROZEN = "dreamrift.frozen";
    /** Islands looked at since the server started and left as the plane made them; looked at again when there is something new to raise. */
    private static final Set<String> PLAIN = new HashSet<>();
    /** The night each ruin's weak nightmares last came on. */
    private static final Map<String, Long> HAUNTED = new HashMap<>();

    private Ruins() {
    }

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            PLAIN.clear();
            HAUNTED.clear();
        });
        ServerTickEvents.END_SERVER_TICK.register(Ruins::tick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            seen(handler.player);
            recall(server, handler.player.getUuid());
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> seen(handler.player));
        // each decides for themselves whether their dream may go to ruin on the plane while they are away
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(CommandManager.literal("dreamruin")
            .then(CommandManager.literal("off").executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                DreamerState.of(player).memory.putBoolean("ruins_off", true);
                recall(player.getServer(), player.getUuid());
                player.sendMessage(Text.translatable("message.dreamrift.ruin.off").formatted(Formatting.GRAY), false);
                return 1;
            }))
            .then(CommandManager.literal("on").executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                DreamerState.of(player).memory.remove("ruins_off");
                player.sendMessage(Text.translatable("message.dreamrift.ruin.on").formatted(Formatting.GRAY), false);
                return 1;
            }))));
    }

    /** The player is here now: that is written down, with the name they go by. */
    public static void seen(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        d.memory.putLong("last_seen", System.currentTimeMillis());
        d.memory.putString("name", player.getGameProfile().getName());
    }

    public static boolean departed(MinecraftServer server, UUID uuid, Dreamer d) {
        long seen = d.memory.getLong("last_seen");
        return seen > 0L && System.currentTimeMillis() - seen >= afterMs && server.getPlayerManager().getPlayer(uuid) == null && !d.memory.getBoolean("ruins_off");
    }

    // ------------------------------------------------------------------------------------------------ the record

    public static String key(PlaneField.Island island) {
        return island.x() + "_" + island.z();
    }

    private static NbtCompound all(MinecraftServer server) {
        DreamerState state = DreamerState.of(server);
        state.markDirty();
        return state.ruins;
    }

    /** What is written of the ruin on this island, or null if it bears none out of a dream. */
    public static NbtCompound record(MinecraftServer server, PlaneField.Island island) {
        NbtCompound all = all(server);
        return all.contains(key(island)) ? all.getCompound(key(island)) : null;
    }

    /** The island of a ruin out of a dream that this spot lies on, or null. */
    public static PlaneField.Island at(ServerWorld plane, BlockPos pos) {
        if (!Plane.is(plane)) {
            return null;
        }
        for (PlaneField.Island island : PlaneField.islands(pos.getX() - 1, pos.getZ() - 1, pos.getX() + 1, pos.getZ() + 1)) {
            if (island.kind() == PlaneField.RUIN && Math.abs(pos.getX() - island.x()) <= HALF + 1 && Math.abs(pos.getZ() - island.z()) <= HALF + 1
                && record(plane.getServer(), island) != null) {
                return island;
            }
        }
        return null;
    }

    /** The name that stands on a ruin: where the server is peaceful, ruins are nameless. */
    public static String nameOn(NbtCompound record) {
        return Rules.mode() == Rules.Mode.PEACEFUL ? "" : record.getString("Name");
    }

    // ------------------------------------------------------------------------------------------------ forgetting

    /** A place has faded out of the dreamer's own dream: it is kept as a forgotten one, to stand as a ruin on the plane some night. */
    public static void forget(Dreamer d, long placeKey, NbtCompound snapshot) {
        if (snapshot == null) {
            return;
        }
        NbtList list = d.memory.getList("forgotten", NbtElement.COMPOUND_TYPE);
        for (NbtElement e : list) {
            if (((NbtCompound)e).getLong("key") == placeKey) {
                return;
            }
        }
        NbtCompound f = new NbtCompound();
        f.putLong("key", placeKey);
        f.put("snapshot", snapshot.copy());
        list.add(f);
        while (list.size() > FORGOTTEN_MOST) {
            list.remove(0);
        }
        d.memory.put("forgotten", list);
        lookAgain();
    }

    /**
     * Called as a dream is built, with the places it shows: any that the last dream showed and this one does not has faded. A place
     * held by a fastener never fades, and so is never among them.
     */
    public static void faded(Dreamer d, Set<Long> shownNow) {
        long[] before = d.memory.getLongArray("shown_places");
        for (long key : before) {
            Visits.Place place = d.places.get(key);
            if (!shownNow.contains(key) && place != null && place.snapshot != null && !place.pinned) {
                forget(d, key, place.snapshot);
            }
        }
        // a place lived in again is not forgotten any more
        NbtList list = d.memory.getList("forgotten", NbtElement.COMPOUND_TYPE);
        list.removeIf(e -> shownNow.contains(((NbtCompound)e).getLong("key")));
        d.memory.put("forgotten", list);
        d.memory.putLongArray("shown_places", shownNow.stream().mapToLong(Long::longValue).toArray());
    }

    // ------------------------------------------------------------------------------------------------ raising

    private static void tick(MinecraftServer server) {
        ServerWorld plane = Plane.world(server);
        if (plane == null || server.getTicks() % 40 != 23) {
            return;
        }
        for (ServerPlayerEntity player : new ArrayList<>(plane.getPlayers())) {
            if (SleepManager.isAsleep(player) && !player.isSpectator() && !paused) {
                around(plane, player);
            }
        }
        if (server.getTicks() % 6000 == 23) {
            server.getPlayerManager().getPlayerList().forEach(Ruins::seen);
            // someone may have been gone long enough by now
            lookAgain();
        }
    }

    private static void around(ServerWorld plane, ServerPlayerEntity player) {
        MinecraftServer server = plane.getServer();
        int x = player.getBlockX(), z = player.getBlockZ();
        for (PlaneField.Island island : PlaneField.islands(x - 64, z - 64, x + 64, z + 64)) {
            if (island.kind() != PlaneField.RUIN || !loaded(plane, island)) {
                continue;
            }
            NbtCompound record = record(server, island);
            // a ruin is never raised about someone who stands where it will stand: it waits till they have gone
            if (record == null && !PLAIN.contains(key(island)) && plane.getClosestPlayer(island.x() + 0.5, PlaneField.level(island) + 1.0, island.z() + 0.5, HALF + 4.0, false) == null) {
                record = choose(server, player, island);
                if (record == null) {
                    PLAIN.add(key(island));
                    continue;
                }
                all(server).put(key(island), record);
                raise(plane, island, record);
            }
            if (record == null) {
                continue;
            }
            if (record.getBoolean("Returning")) {
                lower(plane, island, record);
                continue;
            }
            double far = player.squaredDistanceTo(island.x() + 0.5, player.getY(), island.z() + 0.5);
            if (far <= 28.0 * 28.0) {
                haunt(plane, island);
            }
            if (far <= (HALF + 2.0) * (HALF + 2.0)) {
                visit(player, island, record);
            }
        }
    }

    private static boolean loaded(ServerWorld plane, PlaneField.Island island) {
        int reach = HALF + 2;
        return plane.isChunkLoaded(island.x() - reach >> 4, island.z() - reach >> 4) && plane.isChunkLoaded(island.x() + reach >> 4, island.z() - reach >> 4)
            && plane.isChunkLoaded(island.x() - reach >> 4, island.z() + reach >> 4) && plane.isChunkLoaded(island.x() + reach >> 4, island.z() + reach >> 4);
    }

    /** Whether the island has room for a ruin: whole ground about its middle. */
    public static boolean roomy(PlaneField.Island island) {
        return island.kind() == PlaneField.RUIN && PlanePlaces.stands(island) && PlaneField.alone(island, 1);
    }

    /** What is to stand on this island: a place out of the dream of someone gone, or a forgotten place of the walker's own, or nothing. */
    public static NbtCompound choose(MinecraftServer server, ServerPlayerEntity walker, PlaneField.Island island) {
        if (!roomy(island)) {
            return null;
        }
        NbtCompound all = all(server);
        Set<String> standing = new HashSet<>();
        for (String k : all.getKeys()) {
            standing.add(all.getCompound(k).getString("Source"));
        }
        for (Map.Entry<UUID, Dreamer> e : DreamerState.of(server).all().entrySet()) {
            if (!departed(server, e.getKey(), e.getValue())) {
                continue;
            }
            for (Visits.Place place : Visits.top(e.getValue(), Visits.ISLANDS)) {
                String source = e.getKey() + ":" + place.key();
                if (place.snapshot != null && !standing.contains(source)) {
                    return make(DEPARTED, e.getKey(), e.getValue().memory.getString("name"), source, place.key(), place.snapshot);
                }
            }
        }
        Dreamer d = DreamerState.of(walker);
        NbtList forgotten = d.memory.getList("forgotten", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < forgotten.size() && !d.memory.getBoolean("ruins_off"); i++) {
            NbtCompound f = forgotten.getCompound(i);
            String source = walker.getUuid() + ":" + f.getLong("key");
            if (!standing.contains(source)) {
                NbtCompound record = make(FORGOTTEN, walker.getUuid(), walker.getGameProfile().getName(), source, f.getLong("key"), f.getCompound("snapshot"));
                forgotten.remove(i);
                d.memory.put("forgotten", forgotten);
                return record;
            }
        }
        return null;
    }

    private static NbtCompound make(String kind, UUID owner, String name, String source, long placeKey, NbtCompound snapshot) {
        NbtCompound r = new NbtCompound();
        r.putString("Kind", kind);
        r.putUuid("Owner", owner);
        r.putString("Name", name);
        r.putString("Source", source);
        r.putLong("Place", placeKey);
        r.put("Snapshot", snapshot.copy());
        r.put("Guests", new NbtList());
        return r;
    }

    /** Something new may be raised: a player has gone long enough, or a place has been forgotten. The islands left plain are looked at again. */
    public static void lookAgain() {
        PLAIN.clear();
    }

    private static BlockState worn(BlockState state, long roll) {
        Block b = state.getBlock();
        if (b == Blocks.STONE_BRICKS && roll % 3 == 0) {
            return (roll & 8) == 0 ? Blocks.CRACKED_STONE_BRICKS.getDefaultState() : Blocks.MOSSY_STONE_BRICKS.getDefaultState();
        }
        if (b == Blocks.COBBLESTONE && roll % 3 == 0) {
            return Blocks.MOSSY_COBBLESTONE.getDefaultState();
        }
        if (b == Blocks.DEEPSLATE_BRICKS && roll % 3 == 0) {
            return Blocks.CRACKED_DEEPSLATE_BRICKS.getDefaultState();
        }
        return state;
    }

    /**
     * Builds the ruin on its island: what the plane had made there is taken down, and the place is set up as the dream had it, from the
     * level of its floor upward and only over the island's own ground, gone to ruin: a part of it is missing. Then a way in is seen
     * to: if the middle of the place cannot be walked to from the stream, a passage is opened to it.
     */
    public static void raise(ServerWorld plane, PlaneField.Island island, NbtCompound record) {
        int top = PlaneField.level(island) + 1;
        long seed = island.seed();
        // what the plane made of its own ruin is taken down: its walls, their pale course, the windows and the leaves on them, and nothing else that may stand near, the stones of a rapid or a post
        for (BlockPos pos : BlockPos.iterate(island.x() - HALF - 1, top, island.z() - HALF - 1, island.x() + HALF + 1, top + UP, island.z() + HALF + 1)) {
            BlockState there = plane.getBlockState(pos);
            // (a wall or a leaf of it may hang out over a stream that laps onto the island: that comes down too, or it would be left hanging on nothing;
            // the glass and the pale stone that stand in a stream are not the ruin's, and stay)
            boolean overStream = PlaneField.stream(pos.getX(), pos.getZ());
            if ((there.isOf(ModBlocks.SHIFTING_BRICK) || there.isOf(ModBlocks.SLEEP_LEAVES) || !overStream && (there.isOf(ModBlocks.MOON_GLASS) || there.isOf(Blocks.CALCITE))) && island.covers(pos.getX(), pos.getZ())) {
                plane.setBlockState(pos, Blocks.AIR.getDefaultState(), 2 | 16);
            }
        }
        // every block of the dream that is set down is written into the record, so that exactly those are taken up when it goes back
        List<Long> placed = new ArrayList<>();
        Snapshot.each(record.getCompound("Snapshot"), (dx, dy, dz, state) -> {
            int x = island.x() + dx, z = island.z() + dz;
            if (dy < 0 || dy > UP || !island.covers(x, z) || PlaneField.stream(x, z) || !Snapshot.dreamable(state) || !state.getFluidState().isEmpty()
                || state.isOf(ModBlocks.TWIN_CHEST) || state.getBlock() instanceof net.minecraft.block.FallingBlock) {
                return;
            }
            long roll = PlaneField.hash(seed + 97 + dy, x, z) >>> 8;
            // the higher, the more of it is gone
            if (dy >= 1 && roll % 100 < 14 + dy * 4) {
                return;
            }
            BlockPos at = new BlockPos(x, top + dy, z);
            if (plane.getBlockState(at).isAir()) {
                plane.setBlockState(at, worn(state, roll), 2 | 16);
                placed.add(at.asLong());
            }
        });
        // the way in
        BlockPos bank = PlaneField.nearestStream(island.x(), island.z(), 60);
        Set<BlockPos> walked = bank == null ? new HashSet<>() : walk(plane, island, bank.up());
        BlockPos middle = new BlockPos(island.x(), top, island.z());
        for (BlockPos open : new BlockPos[]{middle, middle.up()}) {
            if (placed.remove((Long)open.asLong())) {
                plane.setBlockState(open, Blocks.AIR.getDefaultState(), 2 | 16);
            }
        }
        if (bank != null && !walked.contains(middle)) {
            BlockPos from = null;
            for (BlockPos w : walked) {
                if (from == null || w.getSquaredDistance(middle) < from.getSquaredDistance(middle)) {
                    from = w;
                }
            }
            if (from != null) {
                int x = from.getX(), z = from.getZ();
                while (x != middle.getX() || z != middle.getZ()) {
                    if (Math.abs(middle.getX() - x) >= Math.abs(middle.getZ() - z)) {
                        x += Integer.signum(middle.getX() - x);
                    } else {
                        z += Integer.signum(middle.getZ() - z);
                    }
                    BlockPos step = new BlockPos(x, top, z);
                    for (BlockPos open : new BlockPos[]{step, step.up()}) {
                        if (placed.remove((Long)open.asLong())) {
                            plane.setBlockState(open, Blocks.AIR.getDefaultState(), 2 | 16);
                        }
                    }
                    if (plane.getBlockState(step.down()).getCollisionShape(plane, step.down()).isEmpty()) {
                        plane.setBlockState(step.down(), ModBlocks.DREAMSTONE.getDefaultState(), 2 | 16);
                    }
                }
                walked = walk(plane, island, bank.up());
            }
        }
        // what there is to find: two lodes in the floor, and one harmless shard of what its owner remembers
        Random random = Random.create(seed + 5);
        List<BlockPos> floor = new ArrayList<>();
        for (BlockPos w : walked) {
            if (Math.abs(w.getX() - island.x()) <= HALF && Math.abs(w.getZ() - island.z()) <= HALF && island.covers(w.getX(), w.getZ()) && !PlaneField.stream(w.getX(), w.getZ())) {
                floor.add(w);
            }
        }
        floor.sort(java.util.Comparator.comparingLong(BlockPos::asLong));
        for (int n = 0; n < 2 && !floor.isEmpty(); n++) {
            BlockPos lode = floor.get(random.nextInt(floor.size())).down();
            if (plane.getBlockState(lode).isOf(ModBlocks.DREAMSTONE) || plane.getBlockState(lode).isOf(ModBlocks.SHIFTING_BRICK)) {
                plane.setBlockState(lode, ModBlocks.DREAM_LODE.getDefaultState(), 2 | 16);
            }
        }
        MinecraftServer server = plane.getServer();
        UUID owner = record.getUuid("Owner");
        Dreamer od = DreamerState.peek(server, owner);
        if (od != null && od.memory.contains("kills")) {
            NbtCompound memory = new NbtCompound();
            memory.putString("Kind", PlayerDreams.KILLS);
            memory.putString("Owner", record.getString("Name"));
            memory.putUuid("OwnerId", owner);
            memory.put("Kills", od.memory.getList("kills", NbtElement.STRING_TYPE).copy());
            memory.putBoolean("Ruin", true);
            MemoryShardEntity shard = ModEntities.MEMORY_SHARD.create(plane);
            shard.setup(memory);
            shard.refreshPositionAndAngles(middle.getX() + 0.5, middle.getY() + 0.9, middle.getZ() + 0.5, 0.0F, 0.0F);
            plane.spawnEntity(shard);
        }
        // whose it was stands written at the way in, where the server lets names be known
        String name = nameOn(record);
        BlockPos sign = null;
        if (bank != null) {
            // at the rim of the place, on the side of the stream; and the rim of a small island is nearer its middle than the rim of a house
            double edge = Math.min(HALF, island.radius()) - 1.5;
            for (int pass = 0; pass < 2 && sign == null; pass++) {
                for (BlockPos w : floor) {
                    double dx = w.getX() - island.x(), dz = w.getZ() - island.z(), far = Math.sqrt(dx * dx + dz * dz);
                    // if the rim itself cannot be stood on anywhere, then as near the stream as the floor comes, but not in the middle of the room
                    boolean rim = pass == 0 ? far >= edge : far >= 2.0;
                    if (rim && !w.equals(middle) && (sign == null || w.getSquaredDistance(bank) < sign.getSquaredDistance(bank))) {
                        sign = w;
                    }
                }
            }
        }
        if (sign != null && !name.isEmpty()) {
            float yaw = (float)(MathHelper.atan2(bank.getZ() - sign.getZ(), bank.getX() - sign.getX()) * 180.0 / Math.PI) - 90.0F;
            placed.add(sign.asLong());
            plane.setBlockState(sign, Blocks.CHERRY_SIGN.getDefaultState().with(net.minecraft.block.SignBlock.ROTATION, net.minecraft.util.math.RotationPropertyHelper.fromYaw(yaw + 180.0F)), 2 | 16);
            if (plane.getBlockEntity(sign) instanceof SignBlockEntity board) {
                SignText text = new SignText().withMessage(1, Text.translatable("sign.dreamrift.ruin")).withMessage(2, Text.literal(name)).withGlowing(true);
                board.setText(text, true);
                board.setText(text, false);
                board.setWaxed(true);
                board.markDirty();
            }
        }
        // for one who has gone, the last day stands frozen: the shadows are where they were left
        if (record.getString("Kind").equals(DEPARTED) && od != null) {
            List<EntityType<?>> shapes = new ArrayList<>();
            for (NbtCompound entry : od.diary) {
                Identifier id = Identifier.tryParse(entry.getString("data"));
                if (id != null && Registries.ENTITY_TYPE.containsId(id)) {
                    shapes.add(Registries.ENTITY_TYPE.get(id));
                }
            }
            for (NbtElement kill : od.memory.getList("kills", NbtElement.STRING_TYPE)) {
                // a creature by its kind; a player by "@name", and of a player no shadow is made
                Identifier id = kill.asString().startsWith("@") ? null : Identifier.tryParse(kill.asString());
                if (shapes.size() < 2 && id != null && Registries.ENTITY_TYPE.containsId(id)) {
                    shapes.add(Registries.ENTITY_TYPE.get(id));
                }
            }
            for (int n = 0; n < Math.min(3, shapes.size()) && floor.size() > 3; n++) {
                BlockPos at = floor.get(random.nextInt(floor.size()));
                if (at.getSquaredDistance(middle) < 4.0) {
                    continue;
                }
                ShadeEntity shade = ModEntities.SHADE.create(plane);
                shade.setSource(shapes.get(n));
                shade.setFromDiary(true);
                shade.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
                shade.setAiDisabled(true);
                shade.setInvulnerable(true);
                shade.setSilent(true);
                shade.setPersistent();
                shade.addCommandTag(FROZEN);
                plane.spawnEntity(shade);
            }
        }
        record.putLongArray("Blocks", placed.stream().mapToLong(Long::longValue).toArray());
        record.putBoolean("Built", true);
        plane.spawnParticles(ModParticles.DREAM_DUST, island.x() + 0.5, top + 3.0, island.z() + 0.5, 80, HALF * 0.6, 2.0, HALF * 0.6, 0.02);
    }

    /** Where one can walk on and about the island from a spot by it, on the flat. */
    public static Set<BlockPos> walk(ServerWorld plane, PlaneField.Island island, BlockPos from) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(from);
        seen.add(from);
        int reach = island.radius() + 3;
        while (!queue.isEmpty()) {
            BlockPos at = queue.poll();
            for (net.minecraft.util.math.Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                BlockPos next = at.offset(dir);
                boolean near = Math.abs(next.getX() - island.x()) <= reach && Math.abs(next.getZ() - island.z()) <= reach
                    || PlaneField.stream(next.getX(), next.getZ()) && next.getSquaredDistance(from) < 70.0 * 70.0;
                if (near && !seen.contains(next) && passable(plane, next) && passable(plane, next.up()) && !plane.getBlockState(next.down()).getCollisionShape(plane, next.down()).isEmpty()) {
                    seen.add(next);
                    queue.add(next);
                }
            }
        }
        return seen;
    }

    private static boolean passable(ServerWorld plane, BlockPos pos) {
        BlockState state = plane.getBlockState(pos);
        return state.getCollisionShape(plane, pos).isEmpty() || state.getBlock() instanceof net.minecraft.block.DoorBlock;
    }

    // ------------------------------------------------------------------------------------------------ in the ruin

    /** Weak nightmares nest in a ruin: one to three of them, once a night. */
    private static void haunt(ServerWorld plane, PlaneField.Island island) {
        long night = Nights.night(plane.getServer());
        Long last = HAUNTED.get(key(island));
        if (last != null && last == night) {
            return;
        }
        HAUNTED.put(key(island), night);
        BlockPos middle = new BlockPos(island.x(), PlaneField.level(island) + 1, island.z());
        if (!plane.getEntitiesByClass(WanderingNightmareEntity.class, new Box(middle).expand(HALF + 4.0), WanderingNightmareEntity::isWeak).isEmpty()) {
            return;
        }
        BlockPos bank = PlaneField.nearestStream(island.x(), island.z(), 60);
        List<BlockPos> floor = new ArrayList<>();
        for (BlockPos w : bank == null ? Set.<BlockPos>of() : walk(plane, island, bank.up())) {
            if (Math.abs(w.getX() - island.x()) <= HALF && Math.abs(w.getZ() - island.z()) <= HALF && !PlaneField.stream(w.getX(), w.getZ())) {
                floor.add(w);
            }
        }
        int pack = 1 + plane.random.nextInt(3);
        for (int n = 0; n < pack && !floor.isEmpty(); n++) {
            BlockPos at = floor.get(plane.random.nextInt(floor.size()));
            WanderingNightmareEntity weak = ModEntities.WANDERING_NIGHTMARE.create(plane);
            weak.weaken(middle);
            weak.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, plane.random.nextFloat() * 360.0F, 0.0F);
            plane.spawnEntity(weak);
        }
    }

    /** A walker has come into the ruin: they are told whose it was, and their name is kept for the owner. */
    private static void visit(ServerPlayerEntity player, PlaneField.Island island, NbtCompound record) {
        Dreamer d = DreamerState.of(player);
        String told = "ruin_told." + key(island);
        long night = Nights.night(player.getServer());
        if (d.memory.getLong(told) != night + 1) {
            d.memory.putLong(told, night + 1);
            d.memory.getKeys().removeIf(k -> k.startsWith("ruin_told.") && d.memory.getLong(k) != night + 1);
            String name = nameOn(record);
            boolean own = record.getUuid("Owner").equals(player.getUuid());
            player.sendMessage((own ? Text.translatable("message.dreamrift.ruin.own") : name.isEmpty() ? Text.translatable("message.dreamrift.ruin.nameless")
                : Text.translatable("message.dreamrift.ruin.of", name)).formatted(Formatting.LIGHT_PURPLE), true);
            player.playSound(ModSounds.RUIN_ENTER, SoundCategory.AMBIENT, 0.9F, 1.0F);
            Sonnik.learn(player, "forgotten_dreams");
            if (d.known.add("ruin." + key(island))) {
                d.bump("ruins_found", 1);
            }
        }
        if (!record.getUuid("Owner").equals(player.getUuid())) {
            NbtList guests = record.getList("Guests", NbtElement.STRING_TYPE);
            String name = player.getGameProfile().getName();
            if (guests.stream().noneMatch(g -> g.asString().equals(name)) && guests.size() < 16) {
                guests.add(NbtString.of(name));
                record.put("Guests", guests);
                DreamerState.of(player.getServer()).markDirty();
            }
        }
    }

    /**
     * A note is written in chalk in a ruin. Anyone can read it by looking at it; it does not fade; when the owner comes back it
     * goes into their dream with the ruin. Returns whether it was written.
     */
    public static boolean note(ServerPlayerEntity player, BlockPos on, String text) {
        ServerWorld plane = player.getServerWorld();
        PlaneField.Island island = at(plane, on);
        String clean = text.replaceAll("[\\p{Cntrl}§]", "").strip();
        if (island == null || clean.isEmpty() || player.squaredDistanceTo(on.getX() + 0.5, on.getY() + 0.5, on.getZ() + 0.5) > 8.0 * 8.0) {
            return false;
        }
        clean = clean.length() > NOTE_LENGTH ? clean.substring(0, NOTE_LENGTH) : clean;
        Box box = new Box(new BlockPos(island.x(), PlaneField.level(island) + 1, island.z())).expand(HALF + 2.0, UP + 2.0, HALF + 2.0);
        List<ChalkMarkEntity> notes = plane.getEntitiesByClass(ChalkMarkEntity.class, box, ChalkMarkEntity::isNote);
        if (notes.size() >= NOTES_MOST) {
            player.sendMessage(Text.translatable("message.dreamrift.ruin.notes_full").formatted(Formatting.GRAY), true);
            return false;
        }
        ChalkMarkEntity mark = new ChalkMarkEntity(ModEntities.CHALK_MARK, plane);
        mark.setOwner(player.getUuid());
        mark.setNote(player.getGameProfile().getName(), clean);
        mark.refreshPositionAndAngles(on.getX() + 0.5, on.getY() + 1.02, on.getZ() + 0.5, player.getYaw(), 0.0F);
        plane.spawnEntity(mark);
        plane.playSound(null, on, ModSounds.CHALK_DRAW, SoundCategory.PLAYERS, 0.8F, 0.8F);
        DreamerState.of(player).bump("notes_left", 1);
        Sonnik.learn(player, "forgotten_dreams");
        return true;
    }

    // ------------------------------------------------------------------------------------------------ going back

    /** The owner has come back, or will not have their dream lie in ruin: every ruin of theirs out of a departed dream is to go back to them. */
    public static void recall(MinecraftServer server, UUID owner) {
        NbtCompound all = all(server);
        ServerWorld plane = Plane.world(server);
        boolean any = false;
        for (String k : new ArrayList<>(all.getKeys())) {
            NbtCompound record = all.getCompound(k);
            if (!record.getString("Kind").equals(DEPARTED) || !record.getUuid("Owner").equals(owner) || record.getBoolean("Returning")) {
                continue;
            }
            record.putBoolean("Returning", true);
            any = true;
            String[] at = k.split("_");
            int x = Integer.parseInt(at[0]), z = Integer.parseInt(at[1]);
            if (plane != null) {
                for (PlaneField.Island island : PlaneField.islands(x - 1, z - 1, x + 1, z + 1)) {
                    if (island.x() == x && island.z() == z) {
                        // the island is fetched for this, wherever it lies: its owner must not find the ruin still standing
                        plane.getChunk(x - HALF - 2 >> 4, z - HALF - 2 >> 4);
                        plane.getChunk(x + HALF + 2 >> 4, z - HALF - 2 >> 4);
                        plane.getChunk(x - HALF - 2 >> 4, z + HALF + 2 >> 4);
                        plane.getChunk(x + HALF + 2 >> 4, z + HALF + 2 >> 4);
                        lower(plane, island, record);
                    }
                }
            }
        }
        if (any) {
            lookAgain();
        }
    }

    /** Takes a ruin off its island and carries what guests left in it to its owner. */
    public static void lower(ServerWorld plane, PlaneField.Island island, NbtCompound record) {
        MinecraftServer server = plane.getServer();
        int top = PlaneField.level(island) + 1;
        Box box = new Box(new BlockPos(island.x(), top, island.z())).expand(HALF + 2.0, UP + 2.0, HALF + 2.0);
        NbtList notes = new NbtList();
        for (ChalkMarkEntity mark : plane.getEntitiesByClass(ChalkMarkEntity.class, box, ChalkMarkEntity::isNote)) {
            NbtCompound n = new NbtCompound();
            n.putString("by", mark.getAuthor());
            n.putString("text", mark.getNote());
            n.putInt("dx", mark.getBlockX() - island.x());
            n.putInt("dz", mark.getBlockZ() - island.z());
            notes.add(n);
            mark.discard();
        }
        for (Entity e : plane.getOtherEntities(null, box, e -> e instanceof MemoryShardEntity s && s.getData().getBoolean("Ruin") || e.getCommandTags().contains(FROZEN)
            || e instanceof WanderingNightmareEntity w && w.isWeak())) {
            e.discard();
        }
        for (long at : record.getLongArray("Blocks")) {
            BlockPos pos = BlockPos.fromLong(at);
            if (!plane.getBlockState(pos).isAir()) {
                plane.setBlockState(pos, Blocks.AIR.getDefaultState(), 2 | 16);
            }
        }
        plane.spawnParticles(ModParticles.DREAM_DUST, island.x() + 0.5, top + 2.0, island.z() + 0.5, 120, HALF * 0.6, 2.0, HALF * 0.6, 0.05);
        Dreamer od = DreamerState.peek(server, record.getUuid("Owner"));
        if (od != null) {
            NbtCompound back = od.memory.getCompound("ruin_back");
            NbtList guests = back.getList("guests", NbtElement.STRING_TYPE);
            for (NbtElement g : record.getList("Guests", NbtElement.STRING_TYPE)) {
                if (guests.stream().noneMatch(h -> h.asString().equals(g.asString()))) {
                    guests.add(g.copy());
                }
            }
            back.put("guests", guests);
            back.putBoolean("fresh", true);
            od.memory.put("ruin_back", back);
            // the notes stay with the place they were written in, for as long as its owner dreams of it
            NbtCompound kept = od.memory.getCompound("ruin_notes");
            NbtList there = kept.getList(Long.toString(record.getLong("Place")), NbtElement.COMPOUND_TYPE);
            there.addAll(notes);
            while (there.size() > NOTES_MOST) {
                there.remove(0);
            }
            kept.put(Long.toString(record.getLong("Place")), there);
            od.memory.put("ruin_notes", kept);
        }
        all(server).remove(key(island));
        HAUNTED.remove(key(island));
        PLAIN.add(key(island));
    }

    /**
     * The owner's dream is built again after their ruin has come back: they are told who walked in it, and the notes guests left
     * are set down on the island of the place they were written in.
     */
    public static void furnish(ServerWorld dream, ServerPlayerEntity player, Dreamer d) {
        NbtCompound back = d.memory.getCompound("ruin_back");
        NbtCompound kept = d.memory.getCompound("ruin_notes");
        int notes = 0;
        for (long[] isle : d.isles) {
            NbtList there = kept.getList(Long.toString(isle[3]), NbtElement.COMPOUND_TYPE);
            for (NbtElement e : there) {
                NbtCompound n = (NbtCompound)e;
                BlockPos column = new BlockPos((int)isle[0] + n.getInt("dx"), (int)isle[1], (int)isle[2] + n.getInt("dz"));
                // on the ground of the island, wherever that lies now
                BlockPos on = null;
                for (int dy = 6; dy >= -5 && on == null; dy--) {
                    BlockPos p = column.up(dy);
                    if (dream.getBlockState(p).isAir() && !dream.getBlockState(p.down()).getCollisionShape(dream, p.down()).isEmpty()) {
                        on = p;
                    }
                }
                if (on == null) {
                    continue;
                }
                ChalkMarkEntity mark = new ChalkMarkEntity(ModEntities.CHALK_MARK, dream);
                mark.setNote(n.getString("by"), n.getString("text"));
                mark.refreshPositionAndAngles(on.getX() + 0.5, on.getY() + 0.02, on.getZ() + 0.5, 0.0F, 0.0F);
                dream.spawnEntity(mark);
                notes++;
            }
        }
        if (back.getBoolean("fresh")) {
            back.putBoolean("fresh", false);
            d.memory.put("ruin_back", back);
            NbtList guests = back.getList("guests", NbtElement.STRING_TYPE);
            player.sendMessage(Text.translatable("message.dreamrift.ruin.back").formatted(Formatting.LIGHT_PURPLE), false);
            if (!guests.isEmpty()) {
                StringBuilder names = new StringBuilder();
                for (NbtElement g : guests) {
                    names.append(names.length() > 0 ? ", " : "").append(Rules.mode() == Rules.Mode.PEACEFUL ? "?" : g.asString());
                }
                player.sendMessage(Text.translatable("message.dreamrift.ruin.back.guests", Rules.mode() == Rules.Mode.PEACEFUL ? Integer.toString(guests.size()) : names.toString())
                    .formatted(Formatting.GRAY), false);
            }
            if (notes > 0) {
                player.sendMessage(Text.translatable("message.dreamrift.ruin.back.notes", notes).formatted(Formatting.GRAY), false);
            }
            Sonnik.learn(player, "forgotten_dreams");
        }
    }
}
