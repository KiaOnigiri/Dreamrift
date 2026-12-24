package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.item.DreamFlaskItem;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.PersistentState;

/**
 * Dreams to go. A Weaver makes of their own dream a dream for others to run: the islands that came off their loom, with whatever
 * stands on them, the traps and the guardians, and one or two rules of nightmare out of their own Book of fears. A chest of the trial
 * stands on one of the islands: that is the end of it, and what lies in the chest is what the author put there, out of their own.
 *
 * <p>The dream is bottled in a flask. The first flask filled of a dream, and the first after anything of it was changed, is a proof
 * draught that only the author can drink: until they have run their own dream to its chest, no one else is given it, so there is no
 * dream that cannot be run. After that every flask is one run for whoever drinks it: their next sleep leads into the trial instead
 * of their own dream. Opening the chest is the end of the run and its time is written down; waking any other way is a run lost, and
 * costs nothing but the flask.
 *
 * <p>The game adds nothing to a trial: a nightmare solved in one leaves no dreams, hardens no onirite and teaches no rule. The one
 * exception is the Sandman, who is the author of the dreams he sells from his own sack and pays for a run of one from his own purse.
 */
public final class Trials {
    /** Whose dream a trial is while it is run: no one's. Traps take whoever runs it, and its guardians answer to this name. */
    public static final UUID HOST = new UUID(0x747269616C000000L, 0x00000000686F7374L);
    public static final String PREFIX = "trial:", PENDING = "trial_pending";
    /** Slots of the chest; rules a trial can carry; times that are kept; dreams the Sandman has in his sack; what he pays for a run. */
    public static int POOL = 9, RULES = 2, MARKS = 10, SANDMAN_SET = 12, SANDMAN_DREAMS = 24;
    /**
     * The islands of a trial stand in an arc about where one comes to, inside the edge of the dream: the first due east, each next one
     * a step further round to the south. How far out the arc lies, and the step round it (so that two islands lie some seventeen blocks apart).
     */
    public static final int ARC = 27;
    public static final double ROUND = 0.64;

    /** Where the middle of an island of a trial lies, by its place in the row; {@code o} is where one comes to. */
    public static BlockPos isleAt(BlockPos o, int k) {
        return o.add((int)Math.round(Math.cos(k * ROUND) * ARC), 0, (int)Math.round(Math.sin(k * ROUND) * ARC));
    }

    /** A run that reached the chest: who, and in how many ticks from falling asleep. */
    public record Mark(UUID who, String name, int ticks) {
    }

    public static final class Trial {
        public final UUID id;
        public UUID author;
        public String name = "";
        /** The dream as it was bottled: its islands and its rules. */
        public NbtList isles = new NbtList();
        public final List<String> rules = new ArrayList<>();
        /** The rules the author has laid on the chest since: they go into the dream with the next flask filled. */
        public final List<String> chosen = new ArrayList<>();
        public boolean sealed, proven, game;
        public final SimpleInventory pool = new SimpleInventory(POOL);
        public final List<Mark> marks = new ArrayList<>();
        public int runs;

        Trial(UUID id) {
            this.id = id;
        }

        public Mark best() {
            return this.marks.isEmpty() ? null : this.marks.get(0);
        }
    }

    /** A run under way. */
    private static final class Run {
        final UUID trial;
        boolean passed;
        final SimpleInventory purse = new SimpleInventory(POOL);

        Run(UUID trial) {
            this.trial = trial;
        }
    }

    private static final class State extends PersistentState {
        final Map<UUID, Trial> trials = new LinkedHashMap<>();

        static State read(NbtCompound nbt) {
            State s = new State();
            for (NbtElement e : nbt.getList("trials", NbtElement.COMPOUND_TYPE)) {
                NbtCompound n = (NbtCompound)e;
                Trial t = new Trial(n.getUuid("id"));
                t.author = n.containsUuid("author") ? n.getUuid("author") : null;
                t.name = n.getString("name");
                t.isles = n.getList("isles", NbtElement.COMPOUND_TYPE);
                n.getList("rules", NbtElement.STRING_TYPE).forEach(r -> t.rules.add(r.asString()));
                n.getList("chosen", NbtElement.STRING_TYPE).forEach(r -> t.chosen.add(r.asString()));
                t.sealed = n.getBoolean("sealed");
                t.proven = n.getBoolean("proven");
                t.game = n.getBoolean("game");
                t.runs = n.getInt("runs");
                NbtList pool = n.getList("pool", NbtElement.COMPOUND_TYPE);
                for (int i = 0; i < pool.size(); i++) {
                    NbtCompound slot = pool.getCompound(i);
                    int at = slot.getByte("Slot") & 255;
                    if (at < POOL) {
                        t.pool.setStack(at, ItemStack.fromNbt(slot));
                    }
                }
                for (NbtElement m : n.getList("marks", NbtElement.COMPOUND_TYPE)) {
                    NbtCompound mark = (NbtCompound)m;
                    t.marks.add(new Mark(mark.getUuid("who"), mark.getString("name"), mark.getInt("ticks")));
                }
                t.pool.addListener(inv -> s.markDirty());
                s.trials.put(t.id, t);
            }
            return s;
        }

        @Override
        public NbtCompound writeNbt(NbtCompound nbt) {
            NbtList list = new NbtList();
            for (Trial t : this.trials.values()) {
                NbtCompound n = new NbtCompound();
                n.putUuid("id", t.id);
                if (t.author != null) {
                    n.putUuid("author", t.author);
                }
                n.putString("name", t.name);
                n.put("isles", t.isles);
                NbtList rules = new NbtList(), chosen = new NbtList();
                t.rules.forEach(r -> rules.add(NbtString.of(r)));
                t.chosen.forEach(r -> chosen.add(NbtString.of(r)));
                n.put("rules", rules);
                n.put("chosen", chosen);
                n.putBoolean("sealed", t.sealed);
                n.putBoolean("proven", t.proven);
                n.putBoolean("game", t.game);
                n.putInt("runs", t.runs);
                NbtList pool = new NbtList();
                for (int i = 0; i < POOL; i++) {
                    if (!t.pool.getStack(i).isEmpty()) {
                        NbtCompound slot = new NbtCompound();
                        slot.putByte("Slot", (byte)i);
                        t.pool.getStack(i).writeNbt(slot);
                        pool.add(slot);
                    }
                }
                n.put("pool", pool);
                NbtList marks = new NbtList();
                for (Mark m : t.marks) {
                    NbtCompound mark = new NbtCompound();
                    mark.putUuid("who", m.who());
                    mark.putString("name", m.name());
                    mark.putInt("ticks", m.ticks());
                    marks.add(mark);
                }
                n.put("marks", marks);
                list.add(n);
            }
            nbt.put("trials", list);
            return nbt;
        }
    }

    private static final Map<UUID, Run> RUNS = new HashMap<>();

    private Trials() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Trials::tick);
    }

    private static State state(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(State::read, State::new, "dreamrift_trials");
    }

    public static Trial byId(MinecraftServer server, UUID id) {
        return id == null ? null : state(server).trials.get(id);
    }

    /** The trial this dreamer is the author of, or null if they have laid none yet. */
    public static Trial ofAuthor(MinecraftServer server, UUID author) {
        for (Trial t : state(server).trials.values()) {
            if (!t.game && author.equals(t.author)) {
                return t;
            }
        }
        return null;
    }

    private static Trial make(MinecraftServer server, ServerPlayerEntity author) {
        State s = state(server);
        Trial t = new Trial(UUID.randomUUID());
        t.author = author.getUuid();
        t.name = author.getGameProfile().getName();
        t.pool.addListener(inv -> s.markDirty());
        s.trials.put(t.id, t);
        s.markDirty();
        return t;
    }

    /** Every trial that has been run to its chest by its author, the newest last. */
    public static List<Trial> proven(MinecraftServer server) {
        List<Trial> out = new ArrayList<>();
        for (Trial t : state(server).trials.values()) {
            if (!t.game && t.sealed && t.proven) {
                out.add(t);
            }
        }
        return out;
    }

    /** Whether this dreamer is in a trial just now. */
    public static boolean running(Dreamer d) {
        return d.asleep && d.hostType.startsWith(PREFIX);
    }

    /** The trial this dreamer is in, or null. */
    public static Trial of(MinecraftServer server, Dreamer d) {
        if (!d.hostType.startsWith(PREFIX)) {
            return null;
        }
        try {
            return byId(server, UUID.fromString(d.hostType.substring(PREFIX.length())));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static void tell(ServerPlayerEntity player, String key, Formatting colour, Object... args) {
        player.sendMessage(Text.translatable("message.dreamrift.trial." + key, args).formatted(colour), true);
    }

    private static Text names(List<String> rules) {
        if (rules.isEmpty()) {
            return Text.translatable("message.dreamrift.trial.no_rules");
        }
        Text out = null;
        for (String r : rules) {
            Text name = Text.translatable("fear.dreamrift." + r);
            out = out == null ? name : Text.translatable("message.dreamrift.and", out, name);
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------ the chest

    /** Why the chest of a trial cannot be set down here by this player, as the end of a message key; null if it can. */
    public static String cannotSet(ServerPlayerEntity player, BlockPos pos) {
        if (!Loom.inOwnDream(player)) {
            return "own_dream";
        }
        Dreamer d = DreamerState.of(player);
        if (!Weaver.is(d)) {
            return "weaver";
        }
        if (!Loom.onIsle(d, pos)) {
            return "on_isle";
        }
        return chestOf(player.getServerWorld(), d) != null ? "one" : null;
    }

    /** Where the chest of this dreamer's trial stands on their woven islands tonight, or null. */
    public static BlockPos chestOf(ServerWorld world, Dreamer d) {
        for (BlockPos at : d.wovenAt) {
            for (BlockPos p : BlockPos.iterate(at.add(-Loom.R, -Loom.DOWN, -Loom.R), at.add(Loom.R, Loom.UP, Loom.R))) {
                if (world.getBlockState(p).isOf(ModBlocks.TRIAL_CHEST)) {
                    return p.toImmutable();
                }
            }
        }
        return null;
    }

    /** The chest of a trial is used: by one who runs the trial, or by its author in their own dream. */
    public static ActionResult use(ServerPlayerEntity player, BlockPos pos, Hand hand) {
        MinecraftServer server = player.getServer();
        Dreamer d = DreamerState.of(player);
        ItemStack held = player.getStackInHand(hand);
        if (running(d)) {
            Trial t = of(server, d);
            Run run = RUNS.get(player.getUuid());
            if (t == null || run == null) {
                tell(player, "gone", Formatting.GRAY);
                return ActionResult.SUCCESS;
            }
            Nightmares.Session s = Nightmares.of(player.getUuid());
            if (!run.passed && s != null && !s.solved) {
                // the nightmare of the dream holds the lid down until its rule is answered
                tell(player, "locked", Formatting.DARK_RED);
                player.getServerWorld().playSound(null, pos, SoundEvents.BLOCK_CHEST_LOCKED, SoundCategory.BLOCKS, 1.0F, 0.7F);
                return ActionResult.SUCCESS;
            }
            if (!run.passed) {
                passed(player, d, t, run, pos);
            }
            open(player, t.game ? run.purse : t.pool);
            return ActionResult.SUCCESS;
        }
        if (!Loom.inOwnDream(player) || !Loom.onIsle(d, pos)) {
            tell(player, "not_yours", Formatting.GRAY);
            return ActionResult.SUCCESS;
        }
        Trial t = ofAuthor(server, player.getUuid());
        if (t == null) {
            t = make(server, player);
        }
        if (Weaver.seed(held)) {
            Fear f = Weaver.ruleOf(held);
            if (f == null) {
                tell(player, "seed_blank", Formatting.GRAY);
            } else if (!Fear.solved(d, f)) {
                tell(player, "rule_unsolved", Formatting.GRAY);
            } else if (t.chosen.contains(f.id)) {
                tell(player, "rule_twice", Formatting.GRAY);
            } else if (t.chosen.size() >= RULES) {
                tell(player, "rules_full", Formatting.GRAY, RULES);
            } else {
                t.chosen.add(f.id);
                if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                }
                state(server).markDirty();
                tell(player, "rule_laid", Formatting.DARK_RED, names(t.chosen));
                player.getServerWorld().playSound(null, pos, ModSounds.SEED_RULE, SoundCategory.BLOCKS, 1.0F, 0.8F);
                Sonnik.learn(player, "trials");
            }
            return ActionResult.SUCCESS;
        }
        if (held.isOf(ModItems.DREAM_FLASK)) {
            if (DreamFlaskItem.trial(held) != null) {
                tell(player, "flask_full", Formatting.GRAY);
            } else {
                fill(player, d, t, held, hand, pos);
            }
            return ActionResult.SUCCESS;
        }
        if (player.isSneaking() && held.isEmpty()) {
            if (t.chosen.isEmpty()) {
                tell(player, "rules_none", Formatting.GRAY);
            } else {
                t.chosen.clear();
                state(server).markDirty();
                tell(player, "rules_cleared", Formatting.GRAY);
            }
            return ActionResult.SUCCESS;
        }
        open(player, t.pool);
        tell(player, !t.sealed ? "state_open" : t.proven && same(player.getServerWorld(), d, t) ? "state_proven" : "state_unproven", Formatting.LIGHT_PURPLE, names(t.chosen));
        Sonnik.learn(player, "trials");
        return ActionResult.SUCCESS;
    }

    private static void open(ServerPlayerEntity player, Inventory inventory) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory((syncId, inv, p) -> new Generic3x3ContainerScreenHandler(syncId, inv, inventory),
            Text.translatable("block.dreamrift.trial_chest")));
    }

    private static NbtList standing(ServerWorld world, Dreamer d) {
        NbtList isles = new NbtList();
        for (NbtCompound snap : Loom.standing(world, d)) {
            NbtCompound isle = new NbtCompound();
            isle.put("snap", snap);
            isles.add(isle);
        }
        return isles;
    }

    /** Whether the dream as it was bottled is the dream as it stands: the same islands, the same rules. */
    private static boolean same(ServerWorld world, Dreamer d, Trial t) {
        return t.sealed && t.rules.equals(t.chosen) && t.isles.equals(standing(world, d));
    }

    /** What of the dream as it stands is not as it was bottled, told block by block, the first few: for whoever wants to know why a dream wants proving again. */
    public static List<String> changed(ServerWorld world, Dreamer d, Trial t) {
        List<String> out = new ArrayList<>();
        NbtList now = standing(world, d);
        if (!t.rules.equals(t.chosen)) {
            out.add("rules " + t.rules + " -> " + t.chosen);
        }
        if (now.size() != t.isles.size()) {
            out.add("islands " + t.isles.size() + " -> " + now.size());
        }
        for (int k = 0; k < now.size() && k < t.isles.size(); k++) {
            Map<BlockPos, BlockState> was = new HashMap<>(), is = new HashMap<>();
            Snapshot.each(t.isles.getCompound(k).getCompound("snap"), (dx, dy, dz, state) -> was.put(new BlockPos(dx, dy, dz), state));
            Snapshot.each(now.getCompound(k).getCompound("snap"), (dx, dy, dz, state) -> is.put(new BlockPos(dx, dy, dz), state));
            java.util.Set<BlockPos> all = new java.util.TreeSet<>(was.keySet());
            all.addAll(is.keySet());
            for (BlockPos p : all) {
                if (!java.util.Objects.equals(was.get(p), is.get(p)) && out.size() < 12) {
                    out.add("island " + k + " at " + p.toShortString() + ": " + was.get(p) + " -> " + is.get(p));
                }
            }
        }
        return out;
    }

    /** An empty flask is held to the chest: the dream is bottled as it stands. */
    private static void fill(ServerPlayerEntity player, Dreamer d, Trial t, ItemStack held, Hand hand, BlockPos chest) {
        ServerWorld world = player.getServerWorld();
        NbtList isles = standing(world, d);
        if (!(t.sealed && t.rules.equals(t.chosen) && t.isles.equals(isles))) {
            // it is another dream than the one that was bottled before: that one is gone, and this one has yet to be run by its author
            t.isles = isles;
            t.rules.clear();
            t.rules.addAll(t.chosen);
            t.sealed = true;
            t.proven = false;
            t.marks.clear();
        }
        t.name = player.getGameProfile().getName();
        state(player.getServer()).markDirty();
        ItemStack flask = held.getCount() > 1 ? held.split(1) : held;
        DreamFlaskItem.fill(flask, t.id, t.name, !t.proven, false);
        if (flask != held && !player.getInventory().insertStack(flask)) {
            player.dropItem(flask, false);
        }
        world.playSound(null, chest, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1.0F, 0.7F);
        world.spawnParticles(ModParticles.DREAM_DUST, chest.getX() + 0.5, chest.getY() + 1.1, chest.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.02);
        player.sendMessage(Text.translatable(t.proven ? "message.dreamrift.trial.filled" : "message.dreamrift.trial.proof", names(t.rules)).formatted(Formatting.LIGHT_PURPLE), false);
        d.bump("flasks_filled", 1);
        Sonnik.learn(player, "trials");
    }

    // ------------------------------------------------------------------------------------------------ the flask and the run

    /** A flask is drunk: the next sleep of the one who drank it leads into the dream that is in it. Returns whether the flask is spent. */
    public static boolean drink(ServerPlayerEntity player, ItemStack flask) {
        UUID id = DreamFlaskItem.trial(flask);
        if (id == null) {
            tell(player, "flask_empty", Formatting.GRAY);
            return false;
        }
        Trial t = byId(player.getServer(), id);
        if (t == null || !t.sealed || t.isles.isEmpty()) {
            tell(player, "gone", Formatting.GRAY);
            return false;
        }
        if (!t.proven && !player.getUuid().equals(t.author)) {
            tell(player, "unproven", Formatting.GRAY);
            return false;
        }
        Dreamer d = DreamerState.of(player);
        if (d.asleep) {
            tell(player, "awake_only", Formatting.GRAY);
            return false;
        }
        if (d.memory.contains(PENDING)) {
            tell(player, "already", Formatting.GRAY);
            return false;
        }
        d.memory.putString(PENDING, id.toString());
        player.getWorld().playSound(null, player.getBlockPos(), com.windykindy49.dreamrift.registry.ModSounds.VIAL_DRINK, SoundCategory.PLAYERS, 0.9F, 0.95F);
        player.sendMessage(Text.translatable("message.dreamrift.trial.drunk").formatted(Formatting.LIGHT_PURPLE), false);
        Sonnik.learn(player, "trials");
        return true;
    }

    /** The trial that waits for this dreamer's next sleep: taken, so it waits no longer. Null if none does, or if it is gone. */
    public static Trial take(MinecraftServer server, Dreamer d) {
        if (!d.memory.contains(PENDING)) {
            return null;
        }
        String id = d.memory.getString(PENDING);
        d.memory.remove(PENDING);
        try {
            Trial t = byId(server, UUID.fromString(id));
            return t != null && t.sealed && !t.isles.isEmpty() ? t : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Whether a trial waits for this dreamer's next sleep. */
    public static boolean waits(Dreamer d) {
        return d.memory.contains(PENDING);
    }

    /** The dreamer stands in the trial. */
    public static void begun(ServerPlayerEntity player, Dreamer d, Trial t, net.minecraft.util.math.Vec3d at) {
        RUNS.put(player.getUuid(), new Run(t.id));
        d.cameIn = at;
        t.runs++;
        state(player.getServer()).markDirty();
        player.sendMessage(Text.translatable(t.game ? "message.dreamrift.trial.begun_sandman" : "message.dreamrift.trial.begun", t.name, names(t.rules)).formatted(Formatting.LIGHT_PURPLE), false);
        d.bump("trials_begun", 1);
    }

    private static void passed(ServerPlayerEntity player, Dreamer d, Trial t, Run run, BlockPos chest) {
        MinecraftServer server = player.getServer();
        ServerWorld world = player.getServerWorld();
        run.passed = true;
        int ticks = (int)Math.max(1L, server.getOverworld().getTime() - d.sleepStart);
        boolean author = player.getUuid().equals(t.author);
        String clock = com.windykindy49.dreamrift.plane.Rapids.clock(ticks);
        if (author && !t.game) {
            if (!t.proven) {
                t.proven = true;
                player.sendMessage(Text.translatable("message.dreamrift.trial.proven", clock).formatted(Formatting.GOLD), false);
            } else {
                player.sendMessage(Text.translatable("message.dreamrift.trial.passed", clock).formatted(Formatting.GOLD), false);
            }
        } else {
            // the best run of each runner is kept, the quickest first
            Mark before = null;
            for (Mark m : t.marks) {
                if (m.who().equals(player.getUuid())) {
                    before = m;
                }
            }
            if (before == null || ticks < before.ticks()) {
                t.marks.remove(before);
                t.marks.add(new Mark(player.getUuid(), player.getGameProfile().getName(), ticks));
                t.marks.sort(java.util.Comparator.comparingInt(Mark::ticks));
                while (t.marks.size() > MARKS) {
                    t.marks.remove(t.marks.size() - 1);
                }
            }
            player.sendMessage(Text.translatable("message.dreamrift.trial.passed", clock).formatted(Formatting.GOLD), false);
            ServerPlayerEntity writer = t.author == null ? null : server.getPlayerManager().getPlayer(t.author);
            if (writer != null) {
                writer.sendMessage(Text.translatable("message.dreamrift.trial.passed_by", player.getGameProfile().getName(), clock).formatted(Formatting.GOLD), false);
                Sonnik.learn(writer, "trials");
            }
            d.bump("trials_passed", 1);
            if (d.count("trial_best") == 0 || ticks < d.count("trial_best")) {
                d.bump("trial_best", ticks - d.count("trial_best"));
            }
        }
        if (t.game) {
            // the Sandman pays for a run of a dream of his own, out of his own purse
            run.purse.setStack(4, new ItemStack(ModItems.DREAM, SANDMAN_DREAMS));
            run.purse.setStack(5, new ItemStack(ModItems.NIGHTMARE_SCRAP));
        }
        state(server).markDirty();
        world.playSound(null, chest, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.6F, 1.3F);
        world.spawnParticles(ModParticles.DREAM_DUST, chest.getX() + 0.5, chest.getY() + 1.2, chest.getZ() + 0.5, 60, 0.6, 0.8, 0.6, 0.04);
        Sonnik.learn(player, "trials");
    }

    /** Whether the run this dreamer is on has reached its chest. */
    public static boolean reached(UUID runner) {
        Run run = RUNS.get(runner);
        return run != null && run.passed;
    }

    /** The dreamer wakes out of a trial. What the Sandman paid and was left in the chest goes back into his purse; a run lost is said so. */
    public static void onWake(ServerPlayerEntity player, Dreamer d) {
        Run run = RUNS.remove(player.getUuid());
        if (run != null && !run.passed) {
            player.sendMessage(Text.translatable("message.dreamrift.trial.lost").formatted(Formatting.GRAY), false);
        }
    }

    // ------------------------------------------------------------------------------------------------ the Sandman's own

    private static BlockState[] voxels(int side, int tall) {
        BlockState[] v = new BlockState[side * tall * side];
        java.util.Arrays.fill(v, Blocks.AIR.getDefaultState());
        return v;
    }

    private static NbtCompound snap(BlockState[] v, int side, int tall) {
        List<BlockState> palette = new ArrayList<>();
        Map<BlockState, Integer> index = new HashMap<>();
        int[] data = new int[v.length];
        for (int i = 0; i < v.length; i++) {
            Integer k = index.get(v[i]);
            if (k == null) {
                k = palette.size();
                palette.add(v[i]);
                index.put(v[i], k);
            }
            data[i] = k;
        }
        NbtCompound n = new NbtCompound();
        n.putInt("sx", side);
        n.putInt("sy", tall);
        n.putInt("sz", side);
        n.putInt("down", Loom.DOWN);
        NbtList pal = new NbtList();
        palette.forEach(st -> pal.add(NbtHelper.fromBlockState(st)));
        n.put("palette", pal);
        n.putIntArray("data", data);
        return n;
    }

    /**
     * One island of a dream the Sandman sells, as a loom would give it and someone would build on it. It is thought out as if one came
     * onto it from the west and left it to the east, and then turned by quarter turns to the way one does come to it in the arc. Its
     * kind decides what is in the way: 0 a wall with one gap and snares, 1 loops along the straight way, 2 a floor that is false in
     * the middle, 3 a guardian among low stones.
     */
    private static NbtCompound isle(int kind, java.util.Random random, boolean last, int turns) {
        int r = Loom.R, side = r * 2 + 1, tall = Loom.DOWN + Loom.UP + 1;
        BlockState[] v = voxels(side, tall);
        BlockState stone = ModBlocks.DREAMSTONE.getDefaultState(), wool = ModBlocks.CLOUD_WOOL.getDefaultState();
        java.util.function.IntBinaryOperator far2 = (x, z) -> x * x + z * z;
        // (dy 0 is where one walks: the ground is the layer under it)
        java.util.function.Function<int[], Integer> at = p -> {
            int x = p[0], z = p[2];
            for (int n = 0; n < turns; n++) {
                int was = x;
                x = -z;
                z = was;
            }
            return (p[1] + Loom.DOWN) * side * side + (z + r) * side + x + r;
        };
        for (int z = -r; z <= r; z++) {
            for (int x = -r; x <= r; x++) {
                double far = Math.sqrt(far2.applyAsInt(x, z));
                if (far <= r - 0.7) {
                    v[at.apply(new int[]{x, -1, z})] = far > r - 2.1 ? wool : stone;
                }
            }
        }
        switch (kind) {
            case 0 -> {
                int gap = random.nextInt(7) - 3;
                for (int z = -4; z <= 4; z++) {
                    if (z != gap) {
                        v[at.apply(new int[]{0, 0, z})] = ModBlocks.SHIFTING_BRICK.getDefaultState();
                        v[at.apply(new int[]{0, 1, z})] = z % 2 == 0 ? ModBlocks.MOON_GLASS.getDefaultState() : ModBlocks.SHIFTING_BRICK.getDefaultState();
                    }
                }
                v[at.apply(new int[]{1, 0, gap})] = ModBlocks.DREAM_SNARE.getDefaultState();
                for (int n = 0; n < 4; n++) {
                    int x = random.nextInt(3) + (n < 2 ? -3 : 2), z = random.nextInt(7) - 3;
                    v[at.apply(new int[]{x, 0, z})] = ModBlocks.DREAM_SNARE.getDefaultState();
                }
            }
            case 1 -> {
                for (int x = -2; x <= 2; x += 2) {
                    v[at.apply(new int[]{x, 0, 0})] = ModBlocks.DREAM_LOOP.getDefaultState();
                    v[at.apply(new int[]{x, 0, x == 0 ? 1 : -1})] = ModBlocks.DREAM_LOOP.getDefaultState();
                }
                for (int[] c : new int[][]{{-3, -3}, {3, 3}}) {
                    v[at.apply(new int[]{c[0], 0, c[1]})] = ModBlocks.DREAMSTONE.getDefaultState();
                    v[at.apply(new int[]{c[0], 1, c[1]})] = ModBlocks.MOON_GLASS.getDefaultState();
                }
            }
            case 2 -> {
                for (int z = -1; z <= 1; z++) {
                    for (int x = -1; x <= 1; x++) {
                        v[at.apply(new int[]{x, -1, z})] = ModBlocks.FALSE_FLOOR.getDefaultState();
                    }
                }
                int sx = random.nextBoolean() ? 2 : -3, sz = random.nextBoolean() ? 2 : -3;
                for (int z = sz; z <= sz + 1; z++) {
                    for (int x = sx; x <= sx + 1; x++) {
                        v[at.apply(new int[]{x, -1, z})] = ModBlocks.FALSE_FLOOR.getDefaultState();
                    }
                }
            }
            default -> {
                v[at.apply(new int[]{0, 0, random.nextBoolean() ? 3 : -3})] = ModBlocks.GUARDIAN_POST.getDefaultState();
                for (int n = 0; n < 6; n++) {
                    int x = random.nextInt(7) - 3, z = random.nextInt(7) - 3;
                    if (x != 0 && Math.abs(z) != 3 && !(last && x >= 2 && z == 0)) {
                        v[at.apply(new int[]{x, 0, z})] = n % 3 == 0 ? Blocks.CALCITE.getDefaultState() : stone;
                    }
                }
            }
        }
        // and what makes it a place: a lamp on a stub of pale stone at the rim, a tuft or two of sleep grass, on some a young sleep tree
        java.util.function.BiPredicate<Integer, Integer> free = (x, z) -> Math.sqrt(far2.applyAsInt(x, z)) <= r - 2.2 && v[at.apply(new int[]{x, 0, z})].isAir()
            && !v[at.apply(new int[]{x, -1, z})].isOf(ModBlocks.FALSE_FLOOR) && !(z == 0 && Math.abs(x) <= 4);
        int lampZ = random.nextBoolean() ? 3 : -3, lampX = random.nextInt(3) - 3;
        if (free.test(lampX, lampZ)) {
            v[at.apply(new int[]{lampX, 0, lampZ})] = Blocks.CALCITE.getDefaultState();
            v[at.apply(new int[]{lampX, 1, lampZ})] = Blocks.LANTERN.getDefaultState();
        }
        for (int n = 0, set = 0; n < 12 && set < 3; n++) {
            int x = random.nextInt(9) - 4, z = random.nextInt(9) - 4;
            if (free.test(x, z) && v[at.apply(new int[]{x, -1, z})].isOf(ModBlocks.DREAMSTONE)) {
                v[at.apply(new int[]{x, 0, z})] = ModBlocks.SLEEP_GRASS.getDefaultState();
                set++;
            }
        }
        if (kind == 1 || kind == 2) {
            int tx = kind == 1 ? -2 : 3, tz = lampZ > 0 ? -3 : 3;
            if (free.test(tx, tz)) {
                BlockState leaves = ModBlocks.SLEEP_LEAVES.getDefaultState().with(net.minecraft.block.LeavesBlock.PERSISTENT, true);
                for (int y = 0; y <= 3; y++) {
                    v[at.apply(new int[]{tx, y, tz})] = ModBlocks.SLEEP_LOG.getDefaultState();
                }
                for (int y = 3; y <= 5; y++) {
                    int wide = y == 5 ? 0 : 1;
                    for (int dz = -wide; dz <= wide; dz++) {
                        for (int dx = -wide; dx <= wide; dx++) {
                            if ((dx != 0 || dz != 0 || y > 3) && !(y == 3 && Math.abs(dx) + Math.abs(dz) == 2 && random.nextBoolean())
                                && Math.abs(tx + dx) <= r && Math.abs(tz + dz) <= r) {
                                v[at.apply(new int[]{tx + dx, y, tz + dz})] = leaves;
                            }
                        }
                    }
                }
            }
        }
        if (kind == 1) {
            // over the straight way, where the loops lie, a gate: two posts and a beam of moon glass with a lantern under it
            for (int z = -2; z <= 2; z += 4) {
                for (int y = 0; y <= 2; y++) {
                    v[at.apply(new int[]{-1, y, z})] = ModBlocks.SHIFTING_BRICK.getDefaultState();
                }
            }
            for (int z = -2; z <= 2; z++) {
                v[at.apply(new int[]{-1, 3, z})] = ModBlocks.MOON_GLASS.getDefaultState();
            }
            v[at.apply(new int[]{-1, 2, 0})] = Blocks.LANTERN.getDefaultState().with(net.minecraft.block.LanternBlock.HANGING, true);
        }
        if (kind == 2) {
            // about the floor that is false, four candles: whoever looks sees that the middle is marked
            for (int[] c : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
                if (v[at.apply(new int[]{c[0], 0, c[1]})].isAir() && v[at.apply(new int[]{c[0], -1, c[1]})].isOf(ModBlocks.DREAMSTONE)) {
                    v[at.apply(new int[]{c[0], 0, c[1]})] = Blocks.WHITE_CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.LIT, true).with(net.minecraft.block.CandleBlock.CANDLES, 2);
                }
            }
        }
        if (last) {
            Direction faces = Direction.WEST;
            for (int n = 0; n < turns; n++) {
                faces = faces.rotateYClockwise();
            }
            v[at.apply(new int[]{3, 0, 0})] = ModBlocks.TRIAL_CHEST.getDefaultState().with(net.minecraft.block.HorizontalFacingBlock.FACING, faces);
            v[at.apply(new int[]{3, -1, 0})] = stone;
            v[at.apply(new int[]{4, 0, 0})] = Blocks.AIR.getDefaultState();
        }
        return snap(v, side, tall);
    }

    /** One of the dreams the Sandman has in his sack: put together by the game out of the same parts a Weaver has. The same number is the same dream. */
    public static Trial sandman(MinecraftServer server, int number) {
        int index = Math.floorMod(number, SANDMAN_SET);
        UUID id = UUID.nameUUIDFromBytes(("dreamrift:sandman_trial_" + index).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        State s = state(server);
        Trial t = s.trials.get(id);
        if (t != null) {
            return t;
        }
        t = new Trial(id);
        t.game = true;
        t.sealed = true;
        t.proven = true;
        t.name = "";
        java.util.Random random = new java.util.Random(0x53414E44L * (index + 1));
        int count = 2 + index % 2;
        for (int k = 0; k < count; k++) {
            NbtCompound isle = new NbtCompound();
            isle.put("snap", isle((index + k * 3) % 4, random, k == count - 1, k));
            t.isles.add(isle);
        }
        Fear[] all = Fear.values();
        if (index % 3 != 0) {
            t.rules.add(all[Math.floorMod(index * 5 + 2, all.length)].id);
            if (index % 6 == 5) {
                Fear second = all[Math.floorMod(index * 7 + 4, all.length)];
                if (!t.rules.contains(second.id)) {
                    t.rules.add(second.id);
                }
            }
        }
        t.chosen.addAll(t.rules);
        t.pool.addListener(inv -> s.markDirty());
        s.trials.put(id, t);
        s.markDirty();
        return t;
    }

    /**
     * The flask the Sandman has for this dreamer tonight: on even nights the dream of another Weaver of this world, if there is one
     * that its author has run; otherwise one of his own.
     */
    public static ItemStack forSale(ServerPlayerEntity player, int night) {
        MinecraftServer server = player.getServer();
        List<Trial> others = new ArrayList<>();
        for (Trial t : proven(server)) {
            if (!player.getUuid().equals(t.author)) {
                others.add(t);
            }
        }
        Trial t = !others.isEmpty() && Math.floorMod(night, 2) == 0 ? others.get(Math.floorMod(night / 2, others.size())) : sandman(server, night);
        ItemStack flask = new ItemStack(ModItems.DREAM_FLASK);
        DreamFlaskItem.fill(flask, t.id, t.name, false, t.game);
        return flask;
    }

    // ------------------------------------------------------------------------------------------------ the board in the quiet backwater

    /** The board of a quiet backwater is read: the dreams that go about in flasks, and who ran each quickest. */
    public static void board(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        Dreamer d = DreamerState.of(player);
        player.sendMessage(Text.translatable("message.dreamrift.trial.board.title").formatted(Formatting.GOLD), false);
        List<Trial> all = proven(server);
        int shown = 0;
        for (int i = all.size() - 1; i >= 0 && shown < 8; i--) {
            Trial t = all.get(i);
            shown++;
            MutableText line = Text.translatable("message.dreamrift.trial.board.dream", t.name, names(t.rules)).formatted(Formatting.LIGHT_PURPLE);
            player.sendMessage(line, false);
            if (t.marks.isEmpty()) {
                player.sendMessage(Text.translatable("message.dreamrift.trial.board.unrun").formatted(Formatting.GRAY), false);
            }
            for (int k = 0; k < t.marks.size() && k < 3; k++) {
                Mark m = t.marks.get(k);
                player.sendMessage(Text.translatable("message.dreamrift.trial.board.mark", k + 1, m.name(), com.windykindy49.dreamrift.plane.Rapids.clock(m.ticks())).formatted(Formatting.GRAY), false);
            }
        }
        if (shown == 0) {
            player.sendMessage(Text.translatable("message.dreamrift.trial.board.none").formatted(Formatting.GRAY), false);
        }
        // of the Sandman's own dreams the board keeps the quickest run of each
        Mark best = null;
        int run = 0;
        for (Trial t : state(server).trials.values()) {
            if (t.game && !t.marks.isEmpty()) {
                run++;
                if (best == null || t.best().ticks() < best.ticks()) {
                    best = t.best();
                }
            }
        }
        if (best != null) {
            player.sendMessage(Text.translatable("message.dreamrift.trial.board.sandman", run, SANDMAN_SET, best.name(), com.windykindy49.dreamrift.plane.Rapids.clock(best.ticks())).formatted(Formatting.GRAY), false);
        }
        if (d.count("trials_passed") > 0) {
            player.sendMessage(Text.translatable("message.dreamrift.trial.board.yours", d.count("trials_passed"), com.windykindy49.dreamrift.plane.Rapids.clock(d.count("trial_best"))).formatted(Formatting.GRAY), false);
        }
        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.8F, 1.0F);
        Sonnik.learn(player, "trials");
    }

    /** Where the board of a backwater stands: in its middle, on the still water. */
    public static BlockPos boardOf(PlaneField.Backwater pool) {
        return new BlockPos(pool.x(), PlaneField.level(pool) + 1, pool.z());
    }

    /** A backwater that was laid before there were boards has none: one is set up in its middle when someone comes there, if the place is free. */
    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 40 != 0) {
            return;
        }
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        if (plane == null) {
            return;
        }
        for (ServerPlayerEntity player : plane.getPlayers()) {
            PlaneField.Backwater pool = PlaneField.backwaterNear(player.getX(), player.getZ(), 24.0);
            if (pool == null) {
                continue;
            }
            BlockPos at = boardOf(pool);
            if (plane.isChunkLoaded(at.getX() >> 4, at.getZ() >> 4) && plane.getBlockState(at).isAir() && plane.getBlockState(at.down()).isOf(ModBlocks.DREAM_GLAZE)) {
                plane.setBlockState(at, ModBlocks.TRIAL_BOARD.getDefaultState());
            }
        }
    }

    /** What the book says to its reader of their own trial: whether it stands bottled, and who ran it quickest. */
    public static Text note(MinecraftServer server, Dreamer d, UUID reader) {
        Trial t = ofAuthor(server, reader);
        if (t == null || !t.sealed) {
            return Text.translatable("sonnik.dreamrift.trials.note_none", d.count("trials_passed"));
        }
        StringBuilder marks = new StringBuilder();
        for (int k = 0; k < t.marks.size() && k < 5; k++) {
            if (marks.length() > 0) {
                marks.append(", ");
            }
            marks.append(t.marks.get(k).name()).append(' ').append(com.windykindy49.dreamrift.plane.Rapids.clock(t.marks.get(k).ticks()));
        }
        return Text.translatable(t.proven ? "sonnik.dreamrift.trials.note" : "sonnik.dreamrift.trials.note_unproven", t.runs, marks.length() == 0 ? "-" : marks.toString(), d.count("trials_passed"));
    }

    /** For the tests: nothing of any run is remembered. */
    public static void reset() {
        RUNS.clear();
    }
}
