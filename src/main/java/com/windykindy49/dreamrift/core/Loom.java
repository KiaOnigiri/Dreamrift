package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.LoomBlocks;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.entity.WovenGuardianEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import com.windykindy49.dreamrift.station.StationBlock;
import com.windykindy49.dreamrift.station.StationBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The loom of dreams and what a Weaver does with it to their own dream.
 *
 * <p>A dream is laid out anew every sleep. The loom makes the parts of it that are not: <b>woven islands</b>, which rise in the ring of
 * the dream every night and keep, block for block, what their owner builds on them; and, on those islands and in the room with the bed,
 * the things set against those who come unasked: <b>snares</b>, <b>false floors</b>, <b>loops</b> and the <b>posts</b> of woven guardians. The
 * loom itself stands by the bed, in the dream, and is there every night with what was left on it.
 *
 * <p>Who has come unasked: a player who is in the dream as a stranger, not a friend; and the night guest the game leads.
 */
public final class Loom {
    /** How many woven islands a dream holds; how far each reaches, how far down and up it is kept; how far from the bed they rise. */
    public static final int ISLES = 3, R = 6, DOWN = 1, UP = 10, FAR = 27;
    /** How far about the bed the loom may stand and woven things are kept; how far down and up; how many of them; how many guardians wake. */
    public static final int HOME_R = 9, HOME_DOWN = 3, HOME_UP = 6, HOME_THINGS = 24, GUARDIANS = 2;
    /** For how long a snare holds, and how long a loop leaves one be after it has turned them back. */
    public static int SNARE_HOLDS = 160, LOOP_WAITS = 100;
    public static final String ISLES_KEY = "woven", HOME_KEY = "woven_home", LOOM_KEY = "loom", LOOM_ITEMS = "loom_items";
    public static final TagKey<Block> THINGS = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("woven_things"));
    private static final Map<UUID, Integer> LOOPED = new HashMap<>();

    private Loom() {
    }

    /** Whether this player is in their own dream just now: not a creature's, not another player's, not a nightmare that is fought together. */
    public static boolean inOwnDream(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        return DreamWorld.isDreamWorld(player.getWorld()) && SleepManager.isDreaming(player) && d.hostType.isEmpty() && d.guestOf == null && d.terror == null && !d.away && !d.onPlane;
    }

    public static NbtList isles(Dreamer d) {
        return d.memory.getList(ISLES_KEY, NbtElement.COMPOUND_TYPE);
    }

    // ------------------------------------------------------------------------------------------------ woven islands

    /** A new island as it comes off the loom: a round of dream stone eleven blocks across, with a rim of cloud wool, and nothing on it. */
    public static NbtCompound fresh() {
        int side = R * 2 + 1, tall = DOWN + UP + 1;
        int[] data = new int[side * tall * side];
        for (int z = 0; z < side; z++) {
            for (int x = 0; x < side; x++) {
                double far = Math.sqrt((x - R) * (x - R) + (z - R) * (z - R));
                // the lowest layer of what is kept is the ground
                data[z * side + x] = far > R - 0.7 ? 0 : far > R - 2.1 ? 2 : 1;
            }
        }
        NbtCompound n = new NbtCompound();
        n.putInt("sx", side);
        n.putInt("sy", tall);
        n.putInt("sz", side);
        n.putInt("down", DOWN);
        NbtList palette = new NbtList();
        palette.add(NbtHelper.fromBlockState(Blocks.AIR.getDefaultState()));
        palette.add(NbtHelper.fromBlockState(ModBlocks.DREAMSTONE.getDefaultState()));
        palette.add(NbtHelper.fromBlockState(ModBlocks.CLOUD_WOOL.getDefaultState()));
        n.put("palette", palette);
        n.putIntArray("data", data);
        return n;
    }

    /** A woven island is given to the dream: it is there from the next sleep on. Returns false if the dream holds no more, or this is not the place. */
    public static boolean weave(ServerPlayerEntity player) {
        if (!inOwnDream(player)) {
            player.sendMessage(Text.translatable("message.dreamrift.loom.own_dream"), true);
            return false;
        }
        Dreamer d = DreamerState.of(player);
        NbtList isles = isles(d);
        if (isles.size() >= ISLES) {
            player.sendMessage(Text.translatable("message.dreamrift.loom.isles_full", ISLES), true);
            return false;
        }
        NbtCompound isle = new NbtCompound();
        isle.put("snap", fresh());
        isles.add(isle);
        d.memory.put(ISLES_KEY, isles);
        d.bump("isles_woven", 1);
        player.getWorld().playSound(null, player.getBlockPos(), ModSounds.ISLE_WOVEN, SoundCategory.PLAYERS, 1.0F, 1.0F);
        ((ServerWorld)player.getWorld()).spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getY() + 1.2, player.getZ(), 30, 0.6, 0.6, 0.6, 0.03);
        player.sendMessage(Text.translatable("message.dreamrift.loom.isle_woven", isles.size(), ISLES), false);
        Sonnik.learn(player, "woven_island");
        return true;
    }

    /** Lays the woven islands of a dream that is being built: each in its own stretch of the ring, joined to the room with the bed by a path. */
    static void lay(DreamWorld.Plan plan, Dreamer d, BlockPos o, List<BlockPos> centre, double turn, int slots, int first) {
        d.wovenAt.clear();
        d.wovenPath.clear();
        d.wovenUnder.clear();
        d.wove = true;
        NbtList isles = isles(d);
        for (int k = 0; k < isles.size(); k++) {
            double a = turn + Math.PI * 2.0 * (first + k) / slots;
            BlockPos at = o.add((int)Math.round(Math.cos(a) * FAR), 0, (int)Math.round(Math.sin(a) * FAR));
            List<BlockPos> spots = new ArrayList<>();
            DreamWorld.island(plan, at, isles.getCompound(k).getCompound("snap"), R, spots);
            d.wovenAt.add(at);
            if (!spots.isEmpty()) {
                // where the path comes ashore it lays its own blocks inside what the island keeps: those are remembered, so as not to be kept
                // with it, and so is what they were laid over, so that the island is kept as it was under them and its rim is not worn away
                // night by night
                java.util.Map<BlockPos, BlockState> was = new java.util.HashMap<>();
                for (BlockPos p : BlockPos.iterate(at.add(-R, -DOWN, -R), at.add(R, UP, R))) {
                    was.put(p.toImmutable(), plan.world.getBlockState(p));
                }
                DreamWorld.bridgeTo(plan, centre, spots);
                for (BlockPos p : BlockPos.iterate(at.add(-R, -DOWN, -R), at.add(R, UP, R))) {
                    BlockState now = plan.world.getBlockState(p), before = was.get(p);
                    if (now.isOf(ModBlocks.DREAM_GLAZE) && !before.isOf(ModBlocks.DREAM_GLAZE)) {
                        d.wovenPath.add(p.toImmutable());
                        d.wovenUnder.put(p.toImmutable(), before);
                    } else if (now.isAir() && !before.isAir()) {
                        // (and what the path opened to let one through stays open only for tonight)
                        d.wovenUnder.put(p.toImmutable(), before);
                    }
                }
            }
        }
    }

    /** What a snapshot keeps of a woven island: nothing that holds things, and every trap as it was set, not as it was sprung. */
    private static NbtCompound kept(NbtCompound snap) {
        NbtList palette = snap.getList("palette", NbtElement.COMPOUND_TYPE), out = new NbtList();
        for (int k = 0; k < palette.size(); k++) {
            BlockState state = NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), palette.getCompound(k));
            out.add(NbtHelper.fromBlockState(keeps(state)));
        }
        snap.put("palette", out);
        return snap;
    }

    private static BlockState keeps(BlockState state) {
        if (state.hasBlockEntity() || state.getBlock() instanceof net.minecraft.block.BedBlock) {
            return Blocks.AIR.getDefaultState();
        }
        if (state.contains(LoomBlocks.Snare.SPRUNG)) {
            return state.with(LoomBlocks.Snare.SPRUNG, false);
        }
        if (state.contains(LoomBlocks.FalseFloor.OPEN)) {
            return state.with(LoomBlocks.FalseFloor.OPEN, false);
        }
        return state;
    }

    private static boolean empty(NbtCompound snap) {
        boolean[] any = new boolean[1];
        Snapshot.each(snap, (dx, dy, dz, state) -> any[0] = true);
        return !any[0];
    }

    // ------------------------------------------------------------------------------------------------ the room with the bed

    /** The loom, the woven things about the bed, and the guardians of every post, put into a dream that has just been laid. */
    static void furnish(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, List<BlockPos> centre) {
        ServerWorld world = plan.world;
        d.loomAt = null;
        if (d.memory.contains(LOOM_KEY)) {
            NbtCompound kept = d.memory.getCompound(LOOM_KEY);
            BlockPos at = o.add(kept.getInt("dx"), kept.getInt("dy"), kept.getInt("dz"));
            if (!free(world, at)) {
                BlockPos best = null;
                for (BlockPos c : centre) {
                    if (c.getSquaredDistance(o) >= 4.0 && free(world, c) && (best == null || c.getSquaredDistance(at) < best.getSquaredDistance(at))) {
                        best = c;
                    }
                }
                at = best;
            }
            if (at != null) {
                Direction facing = Direction.byName(kept.getString("facing"));
                plan.set(at, ModBlocks.DREAM_LOOM.getDefaultState().with(StationBlock.FACING, facing == null || facing.getAxis().isVertical() ? Direction.NORTH : facing));
                if (world.getBlockEntity(at) instanceof StationBlockEntity be) {
                    DefaultedList<ItemStack> items = DefaultedList.ofSize(be.size(), ItemStack.EMPTY);
                    Inventories.readNbt(d.memory.getCompound(LOOM_ITEMS), items);
                    for (int i = 0; i < items.size(); i++) {
                        be.setStack(i, items.get(i));
                    }
                }
                d.loomAt = at;
            }
        }
        List<BlockPos> posts = new ArrayList<>();
        for (NbtElement e : d.memory.getList(HOME_KEY, NbtElement.COMPOUND_TYPE)) {
            NbtCompound thing = (NbtCompound)e;
            BlockPos at = o.add(thing.getInt("dx"), thing.getInt("dy"), thing.getInt("dz"));
            BlockState state = NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), thing.getCompound("state"));
            if (!state.isIn(THINGS)) {
                continue;
            }
            boolean floor = state.isOf(ModBlocks.FALSE_FLOOR);
            // a false floor lies in the floor, in place of what was there; the rest stand on it, where there is room
            if (floor ? !(world.getBlockState(at).getBlock() instanceof net.minecraft.block.BedBlock) && !world.getBlockState(at).hasBlockEntity()
                : world.getBlockState(at).isAir() && state.canPlaceAt(world, at) && !world.getBlockState(at.down()).getCollisionShape(world, at.down()).isEmpty()) {
                plan.set(at, state);
                if (state.isOf(ModBlocks.GUARDIAN_POST)) {
                    posts.add(at);
                }
            }
        }
        for (BlockPos isle : d.wovenAt) {
            for (BlockPos p : BlockPos.iterate(isle.add(-R, -DOWN, -R), isle.add(R, UP, R))) {
                if (world.getBlockState(p).isOf(ModBlocks.GUARDIAN_POST)) {
                    posts.add(p.toImmutable());
                }
            }
        }
        for (int k = 0; k < posts.size() && k < GUARDIANS; k++) {
            guardian(world, player.getUuid(), posts.get(k));
        }
    }

    private static boolean free(ServerWorld world, BlockPos at) {
        return world.getBlockState(at).isAir() && world.getBlockState(at.up()).isAir() && world.getBlockState(at.down()).isSolidBlock(world, at.down());
    }

    /**
     * The woven islands of a dream as they stand this moment, each as the dream would keep it: without this night's paths, which are
     * taken out while the islands are looked at and put back for whoever is walking them.
     */
    static List<NbtCompound> standing(ServerWorld world, Dreamer d) {
        // (an island from which everything has been taken is not held together by what lay under tonight's path: it is bare, and comes undone)
        java.util.Set<BlockPos> bare = new java.util.HashSet<>();
        for (BlockPos at : d.wovenAt) {
            boolean any = false;
            for (BlockPos p : BlockPos.iterate(at.add(-R, -DOWN, -R), at.add(R, UP, R))) {
                if (!world.getBlockState(p).isAir() && !d.wovenPath.contains(p)) {
                    any = true;
                    break;
                }
            }
            if (!any) {
                bare.add(at);
            }
        }
        java.util.function.Predicate<BlockPos> onBare = p -> {
            for (BlockPos at : bare) {
                if (Math.abs(p.getX() - at.getX()) <= R && Math.abs(p.getZ() - at.getZ()) <= R) {
                    return true;
                }
            }
            return false;
        };
        List<BlockPos> paths = new ArrayList<>();
        for (BlockPos p : d.wovenPath) {
            if (world.getBlockState(p).isOf(ModBlocks.DREAM_GLAZE)) {
                paths.add(p);
                world.setBlockState(p, onBare.test(p) ? Blocks.AIR.getDefaultState() : d.wovenUnder.getOrDefault(p, Blocks.AIR.getDefaultState()), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
        // what the paths opened on their way in and nobody has built in since is as it was, too
        List<BlockPos> opened = new ArrayList<>();
        for (java.util.Map.Entry<BlockPos, BlockState> e : d.wovenUnder.entrySet()) {
            if (!d.wovenPath.contains(e.getKey()) && world.getBlockState(e.getKey()).isAir() && !onBare.test(e.getKey())) {
                opened.add(e.getKey());
                world.setBlockState(e.getKey(), e.getValue(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
        List<NbtCompound> snaps = new ArrayList<>();
        for (BlockPos at : d.wovenAt) {
            snaps.add(kept(Snapshot.capture(world, at, R, DOWN, UP)));
        }
        for (BlockPos p : paths) {
            world.setBlockState(p, com.windykindy49.dreamrift.block.PlaneBlocks.Glaze.still(p), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        for (BlockPos p : opened) {
            world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        return snaps;
    }

    /** Whether a spot lies within what one of the woven islands of this dream keeps, as they stand tonight. */
    public static boolean onIsle(Dreamer d, BlockPos pos) {
        for (BlockPos at : d.wovenAt) {
            if (Math.abs(pos.getX() - at.getX()) <= R && Math.abs(pos.getZ() - at.getZ()) <= R && pos.getY() - at.getY() >= -DOWN && pos.getY() - at.getY() <= UP
                && (pos.getX() - at.getX()) * (pos.getX() - at.getX()) + (pos.getZ() - at.getZ()) * (pos.getZ() - at.getZ()) <= R * R + R) {
                return true;
            }
        }
        return false;
    }

    /** The dreamer wakes: what the weave is to keep of this night is taken down before the dream is. */
    public static void onWake(ServerPlayerEntity player, Dreamer d) {
        if (!d.wove) {
            return;
        }
        d.wove = false;
        MinecraftServer server = player.getServer();
        ServerWorld world = DreamWorld.world(server);
        if (world == null) {
            return;
        }
        BlockPos o = DreamWorld.origin(d.home());
        // the islands, as they stand: without this night's paths, which are put back for whoever is still walking them
        NbtList isles = new NbtList();
        int unravelled = 0;
        List<NbtCompound> snaps = standing(world, d);
        d.wovenPath.clear();
        d.wovenUnder.clear();
        for (NbtCompound snap : snaps) {
            if (empty(snap)) {
                unravelled++;
                continue;
            }
            NbtCompound isle = new NbtCompound();
            isle.put("snap", snap);
            isles.add(isle);
        }
        // one woven this very night is not standing yet
        NbtList before = isles(d);
        for (int k = d.wovenAt.size(); k < before.size(); k++) {
            isles.add(before.get(k));
        }
        d.memory.put(ISLES_KEY, isles);
        d.wovenAt.clear();
        if (unravelled > 0) {
            player.sendMessage(Text.translatable("message.dreamrift.loom.unravelled", unravelled), false);
        }
        // the woven things about the bed
        NbtList home = new NbtList();
        for (BlockPos p : BlockPos.iterate(o.add(-HOME_R, -HOME_DOWN, -HOME_R), o.add(HOME_R, HOME_UP, HOME_R))) {
            BlockState state = world.getBlockState(p);
            if (state.isIn(THINGS) && home.size() < HOME_THINGS) {
                NbtCompound thing = new NbtCompound();
                thing.putInt("dx", p.getX() - o.getX());
                thing.putInt("dy", p.getY() - o.getY());
                thing.putInt("dz", p.getZ() - o.getZ());
                thing.put("state", NbtHelper.fromBlockState(keeps(state)));
                home.add(thing);
            }
        }
        d.memory.put(HOME_KEY, home);
        // and what was left on the loom
        if (d.loomAt != null && world.getBlockEntity(d.loomAt) instanceof StationBlockEntity be) {
            DefaultedList<ItemStack> items = DefaultedList.ofSize(be.size(), ItemStack.EMPTY);
            for (int i = 0; i < be.size(); i++) {
                items.set(i, be.getStack(i).copy());
                be.setStack(i, ItemStack.EMPTY);
            }
            d.memory.put(LOOM_ITEMS, Inventories.writeNbt(new NbtCompound(), items));
        }
        d.loomAt = null;
    }

    // ------------------------------------------------------------------------------------------------ the loom itself

    /** Why this thing of the loom cannot be set down here by this player, as the end of a message key; null if it can. */
    public static String cannotSet(ServerPlayerEntity player, BlockPos pos, boolean loom) {
        if (!inOwnDream(player)) {
            return "own_dream";
        }
        if (loom) {
            Dreamer d = DreamerState.of(player);
            BlockPos o = DreamWorld.origin(d.home());
            if (Math.abs(pos.getX() - o.getX()) > HOME_R || Math.abs(pos.getZ() - o.getZ()) > HOME_R || pos.getY() - o.getY() < -HOME_DOWN || pos.getY() - o.getY() > HOME_UP) {
                return "loom_far";
            }
            if (d.memory.contains(LOOM_KEY) && d.loomAt != null) {
                return "loom_one";
            }
        }
        return null;
    }

    public static void loomPlaced(ServerPlayerEntity player, BlockPos pos, BlockState state) {
        if (!inOwnDream(player)) {
            return;
        }
        Dreamer d = DreamerState.of(player);
        BlockPos o = DreamWorld.origin(d.home());
        NbtCompound kept = new NbtCompound();
        kept.putInt("dx", pos.getX() - o.getX());
        kept.putInt("dy", pos.getY() - o.getY());
        kept.putInt("dz", pos.getZ() - o.getZ());
        kept.putString("facing", state.get(StationBlock.FACING).getName());
        d.memory.put(LOOM_KEY, kept);
        d.loomAt = pos.toImmutable();
        d.wove = true;
        player.getWorld().playSound(null, pos, ModSounds.LOOM_SET, SoundCategory.BLOCKS, 1.0F, 1.0F);
        player.sendMessage(Text.translatable("message.dreamrift.loom.set"), false);
        Sonnik.learn(player, "loom");
    }

    /** A loom is gone from where it stood. If its Weaver took it up, the dream does not keep it any more; if the dream is only being taken down, nothing changes. */
    public static void loomGone(ServerWorld world, BlockPos pos) {
        for (ServerPlayerEntity player : world.getServer().getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.of(player);
            if (pos.equals(d.loomAt)) {
                d.loomAt = null;
                d.memory.remove(LOOM_KEY);
                d.memory.remove(LOOM_ITEMS);
                player.sendMessage(Text.translatable("message.dreamrift.loom.raised"), true);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ who has come unasked

    /** Whose dream this one has come into unasked; null if they are no stranger here (or no one at all). */
    public static UUID unasked(Entity entity) {
        if (entity instanceof ServerPlayerEntity p) {
            Dreamer gd = DreamerState.of(p);
            // in a dream that was bottled to be run, whoever runs it is the stranger, its author as much as anyone
            if (Trials.running(gd) && !p.isSpectator() && !p.isCreative()) {
                return Trials.HOST;
            }
            return gd.asleep && gd.intruder && gd.guestOf != null && !p.isSpectator() && !p.isCreative() ? gd.guestOf : null;
        }
        if (entity instanceof UninvitedEntity u && u.getMode() == UninvitedEntity.WALKER && u.getState() != UninvitedEntity.FLEEING) {
            return u.getHost();
        }
        return null;
    }

    private static ServerPlayerEntity host(ServerWorld world, UUID host) {
        ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(host);
        return player != null && SleepManager.isAsleep(player) ? player : null;
    }

    private static void tellHost(ServerWorld world, UUID host, String key, String counter) {
        Dreamer hd = DreamerState.peek(world.getServer(), host);
        if (hd != null) {
            hd.bump(counter, 1);
        }
        ServerPlayerEntity player = host(world, host);
        if (player != null) {
            player.sendMessage(Text.translatable(key), true);
            player.playSound(ModSounds.SNARE_SNAPS, SoundCategory.PLAYERS, 0.6F, 1.3F);
            Sonnik.learn(player, "traps");
        }
    }

    // ------------------------------------------------------------------------------------------------ the traps

    /** Someone treads in a snare. One who has come unasked is held fast and shown; the snare is spent for the night. */
    public static void snare(ServerWorld world, BlockPos pos, BlockState state, Entity entity) {
        UUID host = unasked(entity);
        if (host == null) {
            return;
        }
        world.setBlockState(pos, state.with(LoomBlocks.Snare.SPRUNG, true), Block.NOTIFY_LISTENERS);
        world.playSound(null, pos, ModSounds.SNARE_SNAPS, SoundCategory.BLOCKS, 1.0F, 1.0F);
        world.spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 16, 0.3, 0.3, 0.3, 0.02);
        if (entity instanceof ServerPlayerEntity p) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, SNARE_HOLDS, 6, false, false, true));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, SNARE_HOLDS, 128, false, false, false));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, SNARE_HOLDS, 0, false, false, false));
            p.setVelocity(Vec3d.ZERO);
            p.velocityModified = true;
            p.sendMessage(Text.translatable("message.dreamrift.loom.snared").formatted(Formatting.RED), true);
        } else if (entity instanceof UninvitedEntity u) {
            u.hold(SNARE_HOLDS);
            u.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, SNARE_HOLDS, 0, false, false, false));
        }
        tellHost(world, host, "message.dreamrift.loom.snare_has", "snares_sprung");
    }

    /** Someone steps into a loop. One who has come unasked stands where they came in again. */
    public static void loop(ServerWorld world, BlockPos pos, Entity entity) {
        UUID host = unasked(entity);
        if (host == null) {
            return;
        }
        int now = world.getServer().getTicks();
        Integer last = LOOPED.get(entity.getUuid());
        if (last != null && now - last < LOOP_WAITS) {
            return;
        }
        LOOPED.put(entity.getUuid(), now);
        world.spawnParticles(ModParticles.DREAM_DUST, entity.getX(), entity.getY() + 1.0, entity.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
        world.playSound(null, pos, ModSounds.LOOP_TURNS, SoundCategory.BLOCKS, 1.0F, 1.0F);
        if (entity instanceof ServerPlayerEntity p) {
            Dreamer gd = DreamerState.of(p);
            Vec3d to = gd.cameIn;
            if (to == null) {
                Dreamer hd = DreamerState.peek(world.getServer(), host);
                to = Vec3d.ofBottomCenter(DreamWorld.standNear(world, DreamWorld.origin(hd == null ? gd.guestPlot : hd.home()).add(2, 0, 2)));
            }
            // (when the tick is over: the server is in the middle of the step they are making, and whoever is elsewhere at its end is put back to where it began)
            Vec3d back = to;
            Slumber.later(() -> {
                if (p.getWorld() == world && !p.isRemoved() && p.isAlive()) {
                    p.teleport(world, back.x, back.y, back.z, p.getYaw(), p.getPitch());
                    p.fallDistance = 0.0F;
                    world.spawnParticles(ModParticles.DREAM_DUST, back.x, back.y + 1.0, back.z, 20, 0.3, 0.6, 0.3, 0.02);
                }
            });
            p.sendMessage(Text.translatable("message.dreamrift.loom.looped").formatted(Formatting.RED), true);
        } else if (entity instanceof UninvitedEntity u) {
            u.pose(0, 1);
            world.spawnParticles(ModParticles.DREAM_DUST, entity.getX(), entity.getY() + 1.0, entity.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
        }
        tellHost(world, host, "message.dreamrift.loom.loop_has", "loops_turned");
    }

    /** Someone stands on a false floor. Under one who has come unasked it gives way a moment later. */
    public static void falseFloor(ServerWorld world, BlockPos pos, BlockState state, Entity entity) {
        UUID host = unasked(entity);
        if (host == null || world.getBlockTickScheduler().isQueued(pos, state.getBlock())) {
            return;
        }
        world.scheduleBlockTick(pos, state.getBlock(), LoomBlocks.FalseFloor.GIVES_AFTER);
        if (entity instanceof UninvitedEntity u) {
            // he has no weight to fall with: he feels it go and makes off
            u.flee();
            Dreamer hd = DreamerState.peek(world.getServer(), host);
            if (hd != null) {
                hd.bump("uninvited_trapped", 1);
            }
        }
        tellHost(world, host, "message.dreamrift.loom.floor_has", "floors_given");
    }

    /** A false floor that was stepped on by a stranger opens, and some breaths later it is whole again. */
    public static void floorTick(ServerWorld world, BlockPos pos, BlockState state) {
        boolean open = state.get(LoomBlocks.FalseFloor.OPEN);
        world.setBlockState(pos, state.with(LoomBlocks.FalseFloor.OPEN, !open), Block.NOTIFY_ALL);
        if (!open) {
            world.playSound(null, pos, ModSounds.FLOOR_GIVES, SoundCategory.BLOCKS, 1.0F, 1.0F);
            world.spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.01);
            world.scheduleBlockTick(pos, state.getBlock(), LoomBlocks.FalseFloor.SHUTS_AFTER);
        }
    }

    // ------------------------------------------------------------------------------------------------ the guardians

    private static List<WovenGuardianEntity> guardians(ServerWorld world, UUID owner, BlockPos about) {
        return world.getEntitiesByClass(WovenGuardianEntity.class, new Box(about).expand(DreamWorld.EDGE * 2.0, 80.0, DreamWorld.EDGE * 2.0), g -> owner.equals(g.getOwner()) && g.isAlive());
    }

    static WovenGuardianEntity guardian(ServerWorld world, UUID owner, BlockPos post) {
        WovenGuardianEntity guard = ModEntities.WOVEN_GUARDIAN.create(world);
        guard.stand(owner, post);
        BlockPos at = DreamWorld.standNear(world, post);
        guard.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, world.random.nextFloat() * 360.0F, 0.0F);
        world.spawnEntity(guard);
        return guard;
    }

    /** A post is set up in a dream. Its guardian stands by it at once, if the dream has not as many awake as it can keep. */
    public static void postPlaced(ServerWorld world, ServerPlayerEntity player, BlockPos pos) {
        if (!inOwnDream(player)) {
            return;
        }
        DreamerState.of(player).wove = true;
        Sonnik.learn(player, "guardians");
        if (guardians(world, player.getUuid(), pos).size() >= GUARDIANS) {
            player.sendMessage(Text.translatable("message.dreamrift.loom.guardians_full", GUARDIANS), true);
            return;
        }
        guardian(world, player.getUuid(), pos);
        world.playSound(null, pos, ModSounds.GUARDIAN_WAKES, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    /** A post is gone: the guardian that stood by it comes apart. */
    public static void postGone(ServerWorld world, BlockPos pos) {
        for (WovenGuardianEntity guard : world.getEntitiesByClass(WovenGuardianEntity.class, new Box(pos).expand(64.0), g -> pos.equals(g.getPost()))) {
            world.spawnParticles(ModParticles.DREAM_DUST, guard.getX(), guard.getBodyY(0.5), guard.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
            guard.discard();
        }
    }

    /** A guardian has laid hold of the night guest: he drops what he had and makes off, as when the host strikes him. */
    public static void seize(WovenGuardianEntity guard, UninvitedEntity walker) {
        Uninvited.seized(walker);
        walker.flee();
        ServerWorld world = (ServerWorld)guard.getWorld();
        ServerPlayerEntity player = guard.getOwner() == null ? null : host(world, guard.getOwner());
        if (player != null) {
            player.sendMessage(Text.translatable("message.dreamrift.loom.guardian_seized"), true);
            Sonnik.learn(player, "guardians");
        }
    }

    /** A guardian has struck a stranger. */
    public static void struck(WovenGuardianEntity guard, ServerPlayerEntity stranger) {
        ServerWorld world = (ServerWorld)guard.getWorld();
        Dreamer hd = guard.getOwner() == null ? null : DreamerState.peek(world.getServer(), guard.getOwner());
        if (hd != null) {
            hd.bump("guardian_blows", 1);
        }
    }

    public static void reset() {
        LOOPED.clear();
    }
}
