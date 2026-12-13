package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.block.BedsideBlocks;
import com.windykindy49.dreamrift.entity.MemoryShardEntity;
import com.windykindy49.dreamrift.entity.RagGuardianEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.item.DreamItems;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.Vec3d;

/**
 * The dreams of players, as far as they concern other players. A dream holds shards of its owner's memory: where the bed is, where
 * they died last, what lies in one of their chests, whom they have killed. A guest may come in, from the waking world with the spindle
 * by the body or through the rift on the plane, and may take a shard, tie a thread, leave a seed. To every such thing the host has an
 * answer, and how far any of it is allowed is for the server to say (see {@link Rules}).
 */
public final class PlayerDreams {
    public static final String BED = "bed", DEATH = "death", CHEST = "chest", KILLS = "kills";
    /** A thread tied in someone's dream holds for three days of the waking world. */
    public static long THREAD_HOLDS = 72000L;
    /** A dream whose host has woken stands for this long yet, while its rift flickers; then whoever is in it is thrown out. */
    public static int LINGER = 100;

    private record Fading(int plot, int[] built, int until) {
    }

    private static final Map<UUID, Fading> FADING = new HashMap<>();

    private PlayerDreams() {
    }

    public static void init() {
        // the chest one opened last is remembered, with what lay in it
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient() && player instanceof ServerPlayerEntity sp && hand == Hand.MAIN_HAND && !SleepManager.isAsleep(sp) && !sp.isSpectator()) {
                BlockEntity be = world.getBlockEntity(hit.getBlockPos());
                if (be instanceof Inventory inv && inv.size() >= 9) {
                    Dreamer d = DreamerState.peek(sp.getServer(), sp.getUuid());
                    if (d != null && d.awakened) {
                        rememberChest(d, (ServerWorld)world, hit.getBlockPos(), inv);
                    }
                }
            }
            return ActionResult.PASS;
        });
        // and whom one has killed
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, by, killed) -> {
            if (by instanceof ServerPlayerEntity sp && !SleepManager.isAsleep(sp)) {
                Dreamer d = DreamerState.peek(sp.getServer(), sp.getUuid());
                if (d != null && d.awakened) {
                    NbtList kills = d.memory.getList("kills", NbtElement.STRING_TYPE);
                    String who = killed instanceof ServerPlayerEntity victim ? "@" + victim.getGameProfile().getName() : Registries.ENTITY_TYPE.getId(killed.getType()).toString();
                    kills.add(0, NbtString.of(who));
                    while (kills.size() > 8) {
                        kills.remove(kills.size() - 1);
                    }
                    d.memory.put("kills", kills);
                }
            }
        });
        // into the dream of a sleeping player from the waking world: the spindle on the body
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() || hand != Hand.MAIN_HAND || !(entity instanceof SleepingBodyEntity body) || !player.getMainHandStack().isOf(ModItems.DREAM_SPINDLE)
                || !(player instanceof ServerPlayerEntity guest)) {
                return ActionResult.PASS;
            }
            ServerPlayerEntity host = body.getOwner() == null ? null : guest.getServer().getPlayerManager().getPlayer(body.getOwner());
            String refuse = host == null || host == guest ? "no_dream" : !SleepManager.isAwakened(guest) ? "no_headboard" : guest.hasStatusEffect(ModEffects.WEARINESS) ? "weary"
                : DreamerState.of(guest).rank < Dreamer.RANK_LUCID && !friend(guest, host) ? "not_lucid" : cannotEnter(guest, host, false);
            if (refuse != null) {
                guest.sendMessage(Text.translatable("message.dreamrift.enter." + refuse).formatted(Formatting.GRAY), true);
                return ActionResult.FAIL;
            }
            player.getMainHandStack().damage(1, player, p -> p.sendToolBreakStatus(hand));
            SleepManager.fallAsleepBeside(guest, host);
            return ActionResult.SUCCESS;
        });
        ServerTickEvents.END_SERVER_TICK.register(PlayerDreams::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> FADING.clear());
    }

    // ------------------------------------------------------------------------------------------------ what is remembered

    private static void rememberChest(Dreamer d, ServerWorld world, BlockPos pos, Inventory inv) {
        NbtCompound chest = new NbtCompound();
        chest.putString("world", world.getRegistryKey().getValue().toString());
        chest.putLong("pos", pos.asLong());
        chest.put("items", contents(inv));
        d.memory.put("chest", chest);
    }

    /** The six things there are most of in a chest, as "count id". */
    private static NbtList contents(Inventory inv) {
        Map<String, Integer> counts = new HashMap<>();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty()) {
                counts.merge(Registries.ITEM.getId(stack.getItem()).toString(), stack.getCount(), Integer::sum);
            }
        }
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(counts.entrySet());
        sorted.sort((a, b) -> b.getValue() != a.getValue().intValue() ? b.getValue() - a.getValue() : a.getKey().compareTo(b.getKey()));
        NbtList list = new NbtList();
        for (int i = 0; i < Math.min(6, sorted.size()); i++) {
            list.add(NbtString.of(sorted.get(i).getValue() + " " + sorted.get(i).getKey()));
        }
        return list;
    }

    /** What a shard of this kind would say of this dreamer now; null if there is nothing of the kind to remember. */
    public static NbtCompound remembered(ServerPlayerEntity player, Dreamer d, String kind) {
        NbtCompound data = new NbtCompound();
        data.putString("Kind", kind);
        data.putString("Owner", player.getGameProfile().getName());
        data.putUuid("OwnerId", player.getUuid());
        switch (kind) {
            case BED -> {
                BlockPos bed = player.getSpawnPointPosition();
                String world = player.getSpawnPointDimension().getValue().toString();
                if (bed == null) {
                    if (!d.viaBed) {
                        return null;
                    }
                    bed = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
                    world = d.bodyWorld;
                }
                data.putLong("Pos", bed.asLong());
                data.putString("World", world);
            }
            case DEATH -> {
                GlobalPos death = player.getLastDeathPos().orElse(null);
                if (death == null) {
                    return null;
                }
                data.putLong("Pos", death.getPos().asLong());
                data.putString("World", death.getDimension().getValue().toString());
            }
            case CHEST -> {
                if (!d.memory.contains("chest")) {
                    return null;
                }
                NbtCompound chest = d.memory.getCompound("chest");
                // if the chest can be looked into now, it is; otherwise it is remembered as it was when last opened
                ServerWorld world = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(chest.getString("world"))));
                BlockPos pos = BlockPos.fromLong(chest.getLong("pos"));
                if (world != null && world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) {
                    if (world.getBlockEntity(pos) instanceof Inventory inv) {
                        chest.put("items", contents(inv));
                    } else {
                        d.memory.remove("chest");
                        return null;
                    }
                }
                data.putLong("Pos", chest.getLong("pos"));
                data.putString("World", chest.getString("world"));
                data.put("Items", chest.getList("items", NbtElement.STRING_TYPE).copy());
            }
            case KILLS -> {
                NbtList kills = d.memory.getList("kills", NbtElement.STRING_TYPE);
                if (kills.isEmpty()) {
                    return null;
                }
                data.put("Kills", kills.copy());
            }
            default -> {
                return null;
            }
        }
        return data;
    }

    /** Whether a shard of this kind gives away nothing that can be used against its owner. */
    public static boolean harmless(String kind) {
        return kind.equals(KILLS) || kind.equals(DEATH);
    }

    /** The shards of the dreamer's memory are laid in their dream: the bed's in the room, the others out on the islands. */
    static void furnish(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, List<BlockPos> centre, List<BlockPos> islandOrigins) {
        String[] kinds = {BED, CHEST, DEATH, KILLS};
        // a memory is never laid where its owner could not walk to it: behind a wall, on a roof, across a gap
        java.util.Set<BlockPos> walked = reach(plan.world, centre, DreamWorld.origin(d.plot));
        for (int i = 0; i < kinds.length; i++) {
            // a memory the Uninvited has carried off is not here: it lies in his dream till it is taken back
            NbtCompound data = Uninvited.holds(d, kinds[i]) ? null : remembered(player, d, kinds[i]);
            if (data == null) {
                continue;
            }
            List<BlockPos> where = centre;
            if (i > 0 && !islandOrigins.isEmpty()) {
                BlockPos island = islandOrigins.get((i - 1) % islandOrigins.size());
                where = new ArrayList<>();
                for (BlockPos s : plan.spots) {
                    if (s.getSquaredDistance(island) <= 64.0) {
                        where.add(s);
                    }
                }
                if (where.isEmpty()) {
                    where = centre;
                }
            }
            // a spot that is free to stand on as the dream is now, and not the bed itself
            BlockPos at = null;
            for (int tries = 0; tries < 30 && at == null; tries++) {
                BlockPos s = where.get(plan.random.nextInt(where.size()));
                if (free(plan, s) && walked.contains(s) && (tries >= 20 || s.getSquaredDistance(DreamWorld.origin(d.plot)) > 4.0)) {
                    at = s;
                }
            }
            if (at == null) {
                // nowhere on that island: then in the room with the bed, wherever one can stand
                for (BlockPos s : centre) {
                    at = at == null && free(plan, s) && walked.contains(s) ? s : at;
                }
            }
            if (at == null) {
                continue;
            }
            MemoryShardEntity shard = ModEntities.MEMORY_SHARD.create(plan.world);
            shard.setup(data);
            shard.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 0.9, at.getZ() + 0.5, plan.random.nextFloat() * 360.0F, 0.0F);
            plan.world.spawnEntity(shard);
        }
        // those the dreamer remembers stand in the room with the bed
        List<BlockPos> room = new ArrayList<>();
        for (BlockPos s : centre) {
            if (free(plan, s) && walked.contains(s) && s.getSquaredDistance(DreamWorld.origin(d.plot)) > 8.0) {
                room.add(s);
            }
        }
        if (room.size() < Figures.MOST) {
            // one who sleeps under the open sky has no room in the dream, only the ground about the bed: then they stand there
            for (BlockPos s : walked) {
                double far = s.getSquaredDistance(DreamWorld.origin(d.plot));
                if (far >= 5.0 && far <= 64.0 && free(plan, s) && !room.contains(s)) {
                    room.add(s);
                }
            }
            room.sort(java.util.Comparator.comparingLong(BlockPos::asLong));
        }
        Figures.furnishOwn(plan.world, player, d, room, DreamWorld.origin(d.plot), plan.random);
        // the letters that have come
        NbtList letters = d.memory.getList("letters", NbtElement.COMPOUND_TYPE);
        for (NbtElement e : letters) {
            ItemStack letter = ItemStack.fromNbt((NbtCompound)e);
            if (!letter.isEmpty() && !player.getInventory().insertStack(letter)) {
                player.dropItem(letter, false);
            }
        }
        if (!letters.isEmpty()) {
            d.memory.remove("letters");
            player.sendMessage(Text.translatable("message.dreamrift.mail.came", letters.size()).formatted(Formatting.LIGHT_PURPLE), false);
            Sonnik.learn(player, "mail");
        }
        // the rag guardian by the bed walks in the dream
        ServerWorld bodyWorld = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        if (bodyWorld != null && BedsideBlocks.near(bodyWorld, BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ), BedsideBlocks.RagGuardian.class)) {
            BlockPos at = centre.get(plan.random.nextInt(centre.size()));
            RagGuardianEntity doll = ModEntities.RAG_GUARDIAN.create(plan.world);
            doll.setOwner(player.getUuid());
            doll.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, plan.random.nextFloat() * 360.0F, 0.0F);
            plan.world.spawnEntity(doll);
        }
    }

    private static boolean open(ServerWorld w, BlockPos pos) {
        return w.getBlockState(pos).getCollisionShape(w, pos).isEmpty();
    }

    private static boolean stand(ServerWorld w, BlockPos pos) {
        return open(w, pos) && open(w, pos.up()) && !open(w, pos.down());
    }

    /** Every spot of a dream that can be walked to from the room with the bed: steps of one block up, drops of up to three, never through anything. */
    public static java.util.Set<BlockPos> reach(ServerWorld w, List<BlockPos> centre, BlockPos o) {
        java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>();
        for (BlockPos c : centre) {
            if (stand(w, c) && seen.add(c)) {
                queue.add(c);
            }
        }
        double far = (DreamWorld.EDGE + 2.0) * (DreamWorld.EDGE + 2.0);
        while (!queue.isEmpty() && seen.size() < 60000) {
            BlockPos at = queue.poll();
            for (net.minecraft.util.math.Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                BlockPos side = at.offset(dir);
                double dx = side.getX() - o.getX(), dz = side.getZ() - o.getZ();
                if (dx * dx + dz * dz > far) {
                    continue;
                }
                for (int dy = 1; dy >= -3; dy--) {
                    BlockPos next = side.up(dy);
                    if (!stand(w, next)) {
                        continue;
                    }
                    if (dy == 1 && !open(w, at.up(2)) || dy < 0 && !(open(w, side) && open(w, side.up()))) {
                        continue;
                    }
                    if (seen.add(next)) {
                        queue.add(next);
                    }
                    break;
                }
            }
        }
        return seen;
    }

    private static boolean free(DreamWorld.Plan plan, BlockPos s) {
        return plan.world.getBlockState(s).getCollisionShape(plan.world, s).isEmpty() && plan.world.getBlockState(s.up()).getCollisionShape(plan.world, s.up()).isEmpty()
            && !plan.world.getBlockState(s.down()).getCollisionShape(plan.world, s.down()).isEmpty();
    }

    // ------------------------------------------------------------------------------------------------ who may come in

    /** Whether this one carries the key to that player's dream. */
    public static boolean hasKey(ServerPlayerEntity guest, UUID host) {
        for (int i = 0; i < guest.getInventory().size(); i++) {
            ItemStack stack = guest.getInventory().getStack(i);
            if (stack.isOf(ModItems.DREAM_KEY) && host.equals(DreamItems.Key.owner(stack))) {
                return true;
            }
        }
        return false;
    }

    /** A friend of the host: one they have agreed to share a dream with, or to whom they have given their key. */
    public static boolean friend(ServerPlayerEntity guest, ServerPlayerEntity host) {
        return SleepManager.agreed(guest, host) || hasKey(guest, host.getUuid());
    }

    /** Whether the rift of this sleeper is sealed: a dream catcher hangs by where they lie. */
    public static boolean sealed(MinecraftServer server, Dreamer host) {
        ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(host.bodyWorld)));
        return world != null && BedsideBlocks.near(world, BlockPos.ofFloored(host.bodyX, host.bodyY, host.bodyZ), BedsideBlocks.DreamCatcher.class);
    }

    /** Why this one cannot go into that player's dream, or null if they can. From the plane a sealed rift stops whoever has no key. */
    public static String cannotEnter(ServerPlayerEntity guest, ServerPlayerEntity host, boolean fromPlane) {
        Dreamer hd = DreamerState.peek(host.getServer(), host.getUuid());
        if (hd == null || host == guest || !hd.asleep || !hd.awakened || hd.plot < 0 || FADING.containsKey(host.getUuid())) {
            return "no_dream";
        }
        // the dream has to be their own: one who went to sleep straight into another's dream has none standing
        if (!hd.away && (!hd.hostType.isEmpty() || hd.guestOf != null || hd.terror != null)) {
            return "no_dream";
        }
        if (friend(guest, host)) {
            return null;
        }
        if (Rules.is(Rules.Row.ENTER, "key")) {
            return "key";
        }
        return fromPlane && sealed(host.getServer(), hd) ? "sealed" : null;
    }

    /** Where one who comes into this host's dream stands first: beside the host if they are there, or in the room with the bed. */
    public static BlockPos doorstep(MinecraftServer server, ServerPlayerEntity host, Dreamer hd) {
        ServerWorld dreams = DreamWorld.world(server);
        boolean home = DreamWorld.isDreamWorld(host.getWorld()) && !hd.away && !hd.onPlane;
        return DreamWorld.standNear(dreams, home ? host.getBlockPos() : DreamWorld.origin(hd.home()).add(2, 0, 2));
    }

    /**
     * A dreamer who is asleep already, on the plane, goes into the dream of a sleeping player: the dream is there, one steps into it.
     * Returns the spot arrived at, or null if it could not be done.
     */
    public static BlockPos visit(ServerPlayerEntity guest, Dreamer gd, ServerPlayerEntity host) {
        MinecraftServer server = guest.getServer();
        Dreamer hd = DreamerState.of(host);
        if (cannotEnter(guest, host, true) != null) {
            return null;
        }
        gd.guestOf = host.getUuid();
        gd.guestPlot = hd.home();
        gd.hostType = "minecraft:player";
        gd.hostUuid = null;
        gd.intruder = !friend(guest, host);
        gd.arrivedAt = server.getOverworld().getTime();
        BlockPos at = doorstep(server, host, hd);
        DreamWorld.holdAway(server, guest.getUuid(), gd.guestPlot);
        SleepManager.move(guest, DreamWorld.world(server), at.getX() + 0.5, at.getY(), at.getZ() + 0.5, guest.getYaw(), 0.0F);
        gd.cameIn = Vec3d.ofBottomCenter(at);
        com.windykindy49.dreamrift.net.Net.storm(guest, hd.stormy);
        arrived(guest, gd, host);
        return at;
    }

    /** A guest has come into a dream, by whichever way. */
    public static void arrived(ServerPlayerEntity guest, Dreamer gd, ServerPlayerEntity host) {
        if (gd.intruder) {
            host.sendMessage(Text.translatable("message.dreamrift.enter.stranger").formatted(Formatting.RED), true);
            host.getWorld().playSound(null, host.getBlockPos(), ModSounds.STRANGER_NEAR, SoundCategory.PLAYERS, 0.8F, 1.0F);
            Dreamer hd = DreamerState.of(host);
            if (Rules.is(Rules.Row.NOTICE, "guest")) {
                note(hd, "guest");
            }
        } else {
            host.sendMessage(Text.translatable("message.dreamrift.together.joined", guest.getDisplayName()).formatted(Formatting.LIGHT_PURPLE), false);
            // those who share a dream remember one another by it
            Figures.remember(DreamerState.of(host), guest, Figures.SHARED);
            Figures.remember(gd, host, Figures.SHARED);
        }
        Sonnik.learn(guest, "player_dreams");
        Sonnik.learn(guest, "modes");
        Sonnik.learn(host, "guests");
    }

    /** A guest who came by the plane leaves a dream that goes on: back to where they stepped off the plane. */
    public static void leave(ServerPlayerEntity guest, Dreamer gd) {
        gd.guestOf = null;
        gd.guestPlot = -1;
        gd.hostType = "";
        gd.intruder = false;
        DreamWorld.releaseAway(guest.getServer(), guest.getUuid());
        com.windykindy49.dreamrift.plane.Plane.land(guest, gd);
    }

    /** A guest is put out of a dream that has ended: whoever came by the plane goes back to the plane, whoever came from the waking world wakes in their own body. */
    public static void expel(ServerPlayerEntity guest) {
        Dreamer gd = DreamerState.of(guest);
        if (gd.viaPlane && com.windykindy49.dreamrift.plane.Plane.world(guest.getServer()) != null) {
            guest.sendMessage(Text.translatable("message.dreamrift.rift.thrown").formatted(Formatting.GRAY), true);
            leave(guest, gd);
        } else {
            SleepManager.wake(guest, SleepManager.Wake.ENDED, 0.0F, null);
        }
    }

    // ------------------------------------------------------------------------------------------------ the host wakes

    /** Whether the dream of this player, who has woken, still stands for its last few seconds. */
    public static boolean fading(UUID host) {
        return host != null && FADING.containsKey(host);
    }

    /** The host has woken with guests in the dream: it stands for five seconds more. */
    static void linger(MinecraftServer server, UUID host, int plot, int[] built, List<ServerPlayerEntity> guests) {
        FADING.put(host, new Fading(plot, built, server.getTicks() + LINGER));
        for (ServerPlayerEntity guest : guests) {
            guest.sendMessage(Text.translatable("message.dreamrift.dream_fading").formatted(Formatting.GRAY), true);
        }
    }

    /** The last seconds of this player's dream are over, or are cut short: whoever is in it is put out and it is taken down. */
    public static void endLinger(MinecraftServer server, UUID host) {
        Fading f = FADING.remove(host);
        if (f == null) {
            return;
        }
        for (ServerPlayerEntity guest : new ArrayList<>(server.getPlayerManager().getPlayerList())) {
            if (host.equals(DreamerState.of(guest).guestOf) && SleepManager.isAsleep(guest)) {
                expel(guest);
            }
        }
        ServerWorld dreams = DreamWorld.world(server);
        if (dreams != null) {
            Dreamer gone = new Dreamer();
            gone.built = f.built;
            DreamWorld.clear(dreams, gone, DreamWorld.origin(f.plot));
        }
        ServerPlayerEntity owner = server.getPlayerManager().getPlayer(host);
        if (owner == null || !SleepManager.isAsleep(owner)) {
            DreamWorld.release(server, host);
        }
    }

    private static void tick(MinecraftServer server) {
        for (Iterator<Map.Entry<UUID, Fading>> it = FADING.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Fading> e = it.next();
            if (server.getTicks() >= e.getValue().until) {
                UUID host = e.getKey();
                // endLinger takes it out of the map itself
                Slumber.later(() -> endLinger(server, host));
            }
        }
        if (server.getTicks() % 20 != 3) {
            return;
        }
        // in their own dream the host is stronger than whoever came unasked
        for (ServerPlayerEntity guest : server.getPlayerManager().getPlayerList()) {
            Dreamer gd = DreamerState.peek(server, guest.getUuid());
            if (gd == null || !gd.asleep || !gd.intruder || gd.guestOf == null) {
                continue;
            }
            ServerPlayerEntity host = server.getPlayerManager().getPlayer(gd.guestOf);
            if (host != null && SleepManager.isDreaming(host) && DreamWorld.isDreamWorld(host.getWorld()) && !DreamerState.of(host).away && host.squaredDistanceTo(guest) < 160.0 * 160.0) {
                host.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 60, 0, true, false, false));
                host.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 0, true, false, false));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ taking, leaving, tying

    private static String nightKey(MinecraftServer server, String what, UUID other) {
        return what + "." + other + "." + (server.getOverworld().getTimeOfDay() / 24000L);
    }

    /** Something to tell the host in the morning. */
    static void note(Dreamer host, String what) {
        NbtList notes = host.memory.getList("notes", NbtElement.STRING_TYPE);
        for (NbtElement e : notes) {
            if (e.asString().equals(what)) {
                return;
            }
        }
        notes.add(NbtString.of(what));
        host.memory.put("notes", notes);
    }

    /** The host wakes: what happened in the night is told, as far as the server lets it be known. */
    static void morning(ServerPlayerEntity host, Dreamer hd) {
        NbtList notes = hd.memory.getList("notes", NbtElement.STRING_TYPE);
        List<String> all = new ArrayList<>();
        for (NbtElement e : notes) {
            all.add(e.asString());
        }
        if (!Rules.is(Rules.Row.GUESTS, "off")) {
            Uninvited.morning(host, hd, all);
        }
        if (notes.isEmpty()) {
            return;
        }
        hd.memory.remove("notes");
        String rule = Rules.get(Rules.Row.NOTICE);
        if (rule.equals("nothing")) {
            return;
        }
        boolean guest = false;
        List<String> taken = new ArrayList<>();
        for (NbtElement e : notes) {
            String s = e.asString();
            if (s.equals("guest")) {
                guest = true;
            } else if (s.startsWith("taken.")) {
                taken.add(s.substring(6));
            } else if (s.equals("seed")) {
                host.sendMessage(Text.translatable("message.dreamrift.morning.seed").formatted(Formatting.DARK_RED), false);
            }
        }
        if (rule.equals("guest")) {
            if (guest) {
                host.sendMessage(Text.translatable("message.dreamrift.morning.guest").formatted(Formatting.RED), false);
            }
            for (String kind : taken) {
                host.sendMessage(Text.translatable("message.dreamrift.morning.taken_what", Text.translatable("item.dreamrift.memory_shard." + kind)).formatted(Formatting.RED), false);
            }
        } else if (!taken.isEmpty()) {
            host.sendMessage(Text.translatable("message.dreamrift.morning.taken").formatted(Formatting.RED), false);
        }
    }

    /** Someone reaches for a shard of memory lying in a dream. */
    public static void touch(ServerPlayerEntity player, MemoryShardEntity shard) {
        NbtCompound data = shard.getData();
        UUID owner = data.containsUuid("OwnerId") ? data.getUuid("OwnerId") : null;
        String kind = data.getString("Kind");
        if (Uninvited.touch(player, shard)) {
            return;
        }
        if (player.getUuid().equals(owner)) {
            // one's own memory: it is only looked at
            for (Text line : DreamItems.Shard.read(data)) {
                player.sendMessage(line, false);
            }
            Sonnik.learn(player, "shards");
            return;
        }
        if (data.getBoolean("Ruin")) {
            // the one shard of a ruin of a forgotten dream: it is harmless, and whoever finds it may have it
            ItemStack found = DreamItems.Shard.of(data);
            if (!player.getInventory().insertStack(found)) {
                ItemEntity drop = player.dropItem(found, false);
                if (drop != null) {
                    drop.setPickupDelay(0);
                }
            }
            ((ServerWorld)shard.getWorld()).spawnParticles(ModParticles.DREAM_DUST, shard.getX(), shard.getY() + 0.3, shard.getZ(), 16, 0.2, 0.3, 0.2, 0.02);
            shard.getWorld().playSound(null, shard.getBlockPos(), ModSounds.SHARD_TAKE, SoundCategory.PLAYERS, 1.0F, 1.0F);
            shard.discard();
            Sonnik.learn(player, "shards");
            DreamerState.of(player).bump("shards_taken", 1);
            return;
        }
        MinecraftServer server = player.getServer();
        ServerPlayerEntity host = owner == null ? null : server.getPlayerManager().getPlayer(owner);
        Dreamer hd = owner == null ? null : DreamerState.peek(server, owner);
        Dreamer gd = DreamerState.of(player);
        String rule = Rules.get(Rules.Row.SHARDS);
        String refuse = hd == null ? "gone" : rule.equals("none") || rule.equals("harmless") && !harmless(kind) ? "rule" : gd.count(nightKey(server, "took", owner)) > 0 ? "one" : null;
        if (refuse == null && CHEST.equals(kind) && Rules.claimsHideChests && data.contains("World")) {
            // a chest that stands on land guarded from this guest is not theirs to learn of
            ServerWorld land = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(data.getString("World"))));
            if (land != null && Compat.guarded(land, BlockPos.fromLong(data.getLong("Pos")), player)) {
                refuse = "guarded";
            }
        }
        if (refuse != null) {
            player.sendMessage(Text.translatable("message.dreamrift.shard." + refuse).formatted(Formatting.GRAY), true);
            return;
        }
        gd.bump(nightKey(server, "took", owner), 1);
        gd.counters.keySet().removeIf(k -> k.startsWith("took.") && !k.endsWith("." + server.getOverworld().getTimeOfDay() / 24000L));
        ItemStack item = DreamItems.Shard.of(data);
        if (!player.getInventory().insertStack(item)) {
            ItemEntity drop = player.dropItem(item, false);
            if (drop != null) {
                drop.setPickupDelay(0);
            }
        }
        note(hd, "taken." + kind);
        ((ServerWorld)shard.getWorld()).spawnParticles(ModParticles.DREAM_DUST, shard.getX(), shard.getY() + 0.3, shard.getZ(), 16, 0.2, 0.3, 0.2, 0.02);
        shard.getWorld().playSound(null, shard.getBlockPos(), ModSounds.SHARD_TAKE, SoundCategory.PLAYERS, 1.0F, 1.0F);
        shard.discard();
        player.sendMessage(Text.translatable("message.dreamrift.shard.taken", data.getString("Owner")).formatted(Formatting.LIGHT_PURPLE), true);
        Sonnik.learn(player, "shards");
        gd.bump("shards_taken", 1);
        if (host != null && SleepManager.isDreaming(host) && DreamWorld.isDreamWorld(host.getWorld()) && !hd.away) {
            host.sendMessage(Text.translatable("message.dreamrift.shard.missing").formatted(Formatting.RED), true);
        }
    }

    /** A seed of nightmare is left in the dream one is a guest in: the host's next dream will be a nightmare. */
    public static boolean plant(ServerPlayerEntity guest, Dreamer gd) {
        return plant(guest, gd, Fear.values()[guest.getRandom().nextInt(Fear.values().length)].id);
    }

    /** The same, by a rule that is given. */
    public static boolean plant(ServerPlayerEntity guest, Dreamer gd, String rule) {
        MinecraftServer server = guest.getServer();
        Dreamer hd = gd.guestOf == null ? null : DreamerState.peek(server, gd.guestOf);
        if (hd == null) {
            return false;
        }
        String refuse = !Rules.yes(Rules.Row.SEED) ? "rule" : hd.badDream ? "their_already" : null;
        ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(hd.bodyWorld)));
        if (refuse == null && world != null && com.windykindy49.dreamrift.block.SleepBlocks.NightLight.near(world, BlockPos.ofFloored(hd.bodyX, hd.bodyY, hd.bodyZ))) {
            refuse = "their_light";
        }
        if (refuse != null) {
            guest.sendMessage(Text.translatable("message.dreamrift.seed." + refuse).formatted(Formatting.GRAY), true);
            return false;
        }
        hd.badDream = true;
        hd.badRule = rule;
        note(hd, "seed");
        guest.sendMessage(Text.translatable("message.dreamrift.seed.left").formatted(Formatting.DARK_RED), true);
        gd.bump("seeds_left", 1);
        Sonnik.learn(guest, "seed");
        return true;
    }

    /** A thread of sleep is tied to the host of the dream one is in. It holds three days; through it one can look out of their eyes. */
    public static boolean tie(ServerPlayerEntity guest, Dreamer gd) {
        MinecraftServer server = guest.getServer();
        ServerPlayerEntity host = gd.guestOf == null ? null : server.getPlayerManager().getPlayer(gd.guestOf);
        if (host == null) {
            guest.sendMessage(Text.translatable("message.dreamrift.thread.nowhere").formatted(Formatting.GRAY), true);
            return false;
        }
        NbtCompound threads = gd.memory.getCompound("threads");
        NbtCompound t = new NbtCompound();
        t.putString("name", host.getGameProfile().getName());
        t.putLong("until", server.getOverworld().getTimeOfDay() + THREAD_HOLDS);
        t.putLong("tied", server.getOverworld().getTime());
        threads.put(host.getUuid().toString(), t);
        gd.memory.put("threads", threads);
        guest.sendMessage(Text.translatable("message.dreamrift.thread.tied", host.getGameProfile().getName()).formatted(Formatting.LIGHT_PURPLE), true);
        guest.getWorld().playSound(null, guest.getBlockPos(), ModSounds.THREAD_TIE, SoundCategory.PLAYERS, 1.0F, 1.0F);
        Sonnik.learn(guest, "sleep_thread");
        return true;
    }

    /** The player this dreamer's newest unbroken thread is tied to, if that player is here; threads that have worn through are dropped. */
    public static ServerPlayerEntity tiedTo(ServerPlayerEntity player, Dreamer d) {
        MinecraftServer server = player.getServer();
        NbtCompound threads = d.memory.getCompound("threads");
        long now = server.getOverworld().getTimeOfDay();
        ServerPlayerEntity best = null;
        long newest = Long.MIN_VALUE;
        for (String key : new ArrayList<>(threads.getKeys())) {
            NbtCompound t = threads.getCompound(key);
            if (t.getLong("until") <= now) {
                threads.remove(key);
                continue;
            }
            ServerPlayerEntity other = server.getPlayerManager().getPlayer(UUID.fromString(key));
            if (other != null && t.getLong("tied") > newest) {
                newest = t.getLong("tied");
                best = other;
            }
        }
        d.memory.put("threads", threads);
        return best;
    }

    /** Whether a thread of sleep can be tied to this creature: a villager, or a creature that has an owner. */
    public static boolean ties(net.minecraft.entity.Entity e) {
        return e instanceof net.minecraft.entity.passive.VillagerEntity || e instanceof net.minecraft.entity.passive.TameableEntity t && t.isTamed()
            || e instanceof net.minecraft.entity.passive.AbstractHorseEntity h && h.isTame();
    }

    /**
     * A thread of sleep is tied to the creature whose dream one is in, a villager or a pet. It holds three days, as one tied to a
     * player does; through it one looks out of the creature's eyes when it is awake. Where it was is kept, to find it again.
     */
    public static boolean tieCreature(ServerPlayerEntity guest, Dreamer gd) {
        MinecraftServer server = guest.getServer();
        net.minecraft.entity.LivingEntity host = gd.hostUuid == null ? null : com.windykindy49.dreamrift.plane.Plane.sleeper(server, gd.hostUuid);
        if (host == null || !ties(host)) {
            guest.sendMessage(Text.translatable(host == null ? "message.dreamrift.thread.nowhere" : "message.dreamrift.thread.wild").formatted(Formatting.GRAY), true);
            return false;
        }
        NbtCompound threads = gd.memory.getCompound("threads");
        NbtCompound t = new NbtCompound();
        t.putString("name", host.getName().getString());
        t.putLong("until", server.getOverworld().getTimeOfDay() + THREAD_HOLDS);
        t.putLong("tied", server.getOverworld().getTime());
        t.putBoolean("creature", true);
        t.putString("world", host.getWorld().getRegistryKey().getValue().toString());
        t.putLong("at", host.getBlockPos().asLong());
        threads.put(host.getUuid().toString(), t);
        gd.memory.put("threads", threads);
        guest.sendMessage(Text.translatable("message.dreamrift.thread.tied", host.getName()).formatted(Formatting.LIGHT_PURPLE), true);
        guest.getWorld().playSound(null, guest.getBlockPos(), ModSounds.THREAD_TIE, SoundCategory.PLAYERS, 1.0F, 1.0F);
        Sonnik.learn(guest, "sleep_thread");
        return true;
    }

    /** What became of asking for the one a thread is tied to: the one (a player or a creature), or why there is none to look through just now. */
    public record Tied(net.minecraft.entity.LivingEntity who, String why) {
    }

    /**
     * The one this dreamer's newest unbroken thread is tied to, a player or a creature. A creature that is not in the world just now
     * (the place where it was lies unloaded) is called for: the place is held for a few seconds, and the next asking finds it.
     */
    public static Tied tiedAny(ServerPlayerEntity player, Dreamer d) {
        MinecraftServer server = player.getServer();
        NbtCompound threads = d.memory.getCompound("threads");
        long now = server.getOverworld().getTimeOfDay();
        String newestKey = null;
        long newest = Long.MIN_VALUE;
        for (String key : new ArrayList<>(threads.getKeys())) {
            NbtCompound t = threads.getCompound(key);
            if (t.getLong("until") <= now) {
                threads.remove(key);
                continue;
            }
            boolean here = t.getBoolean("creature") || server.getPlayerManager().getPlayer(UUID.fromString(key)) != null;
            if (here && t.getLong("tied") > newest) {
                newest = t.getLong("tied");
                newestKey = key;
            }
        }
        d.memory.put("threads", threads);
        if (newestKey == null) {
            return new Tied(null, "no_thread");
        }
        NbtCompound t = threads.getCompound(newestKey);
        UUID id = UUID.fromString(newestKey);
        if (!t.getBoolean("creature")) {
            return new Tied(server.getPlayerManager().getPlayer(id), null);
        }
        for (net.minecraft.server.world.ServerWorld world : server.getWorlds()) {
            if (world.getEntity(id) instanceof net.minecraft.entity.LivingEntity living) {
                if (!living.isAlive()) {
                    break;
                }
                t.putString("world", world.getRegistryKey().getValue().toString());
                t.putLong("at", living.getBlockPos().asLong());
                return new Tied(living, null);
            }
        }
        net.minecraft.server.world.ServerWorld where = server.getWorld(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD, new net.minecraft.util.Identifier(t.getString("world"))));
        if (where == null) {
            return new Tied(null, "no_thread");
        }
        net.minecraft.util.math.BlockPos at = net.minecraft.util.math.BlockPos.fromLong(t.getLong("at"));
        where.getChunkManager().addTicket(net.minecraft.server.world.ChunkTicketType.POST_TELEPORT, new net.minecraft.util.math.ChunkPos(at), 1, player.getId());
        return new Tied(null, "taut");
    }

    /** A letter dropped into the post for this player: they find it in their next dream of their own. */
    public static boolean post(MinecraftServer server, UUID to, ItemStack letter) {
        Dreamer d = DreamerState.peek(server, to);
        if (d == null || !d.awakened) {
            return false;
        }
        NbtList letters = d.memory.getList("letters", NbtElement.COMPOUND_TYPE);
        if (letters.size() >= 9) {
            return false;
        }
        letters.add(letter.writeNbt(new NbtCompound()));
        d.memory.put("letters", letters);
        return true;
    }

    /** Where a spot of the waking world is, for the one who gazes at it. */
    public static Vec3d centre(BlockPos pos) {
        return Vec3d.ofBottomCenter(pos);
    }
}
