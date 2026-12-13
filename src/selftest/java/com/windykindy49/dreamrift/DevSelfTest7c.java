package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.block.LoomBlocks;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Fear;
import com.windykindy49.dreamrift.core.Loom;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.Seepage;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Trials;
import com.windykindy49.dreamrift.core.Uninvited;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.entity.WovenGuardianEntity;
import com.windykindy49.dreamrift.item.DreamFlaskItem;
import com.windykindy49.dreamrift.item.DreamItems;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.station.StationRecipe;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * The checks of the dreams that are bottled to be run: the chest of a trial, where it may stand and how many; the rules laid on it;
 * the flask, what it takes and who may drink it; that the author runs the dream first; that a run is the islands in a row with
 * their traps and guardians and the nightmare's hand on the lid; that reaching the chest is written down and waking any other way
 * costs nothing but the flask; that a changed dream wants proving again; the dreams the Sandman sells, that every one of them can
 * be walked to its chest; the board. And with them what the same version set right: what the Uninvited drops when he is caught, and
 * the switch for seepage.
 */
final class DevSelfTest7c {
    private static ServerPlayerEntity p, q;
    private static ServerWorld ow, dreams;
    private static int Y;
    private static BlockPos home, o, isle0, isle1, chestAt, snareAt, postAt;
    private static boolean ok;
    private static NbtCompound memoryBefore;
    private static int rankBefore;
    private static Trials.Trial trial;
    private static Set<String> knownBefore;

    private DevSelfTest7c() {
    }

    private static Dreamer dq() {
        return DreamerState.of(q);
    }

    private static void sleep(ServerPlayerEntity who, double dx) {
        who.teleport(ow, home.getX() + 0.5 + dx, Y, home.getZ() + 0.5, 0.0F, 0.0F);
        who.removeStatusEffect(ModEffects.WEARINESS);
        SleepManager.fallAsleep(who, false);
    }

    private static void wake(ServerPlayerEntity who) {
        if (who != null && SleepManager.isAsleep(who)) {
            SleepManager.wake(who, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        if (who != null) {
            who.removeStatusEffect(ModEffects.WEARINESS);
        }
    }

    private static boolean place(Item item, BlockPos at) {
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(item));
        p.interactionManager.interactBlock(p, dreams, p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(at.down()).add(0.0, 0.5, 0.0), Direction.UP, at.down(), false));
        return !dreams.getBlockState(at).isAir();
    }

    private static ItemStack seed(Fear rule) {
        ItemStack seed = new ItemStack(ModItems.NIGHTMARE_SEED);
        if (rule != null) {
            seed.getOrCreateNbt().putString("Rule", rule.id);
        }
        return seed;
    }

    /** The chest is used with this in the hand; returns whether a screen came up, and shuts it. */
    private static boolean use(ServerPlayerEntity who, BlockPos chest, ItemStack held, boolean sneaking) {
        who.setStackInHand(Hand.MAIN_HAND, held);
        who.setSneaking(sneaking);
        Trials.use(who, chest, Hand.MAIN_HAND);
        who.setSneaking(false);
        boolean screen = who.currentScreenHandler instanceof Generic3x3ContainerScreenHandler;
        if (screen) {
            who.closeHandledScreen();
        }
        return screen;
    }

    private static ItemStack flaskOf(ServerPlayerEntity who, boolean full) {
        for (int i = 0; i < who.getInventory().size(); i++) {
            ItemStack stack = who.getInventory().getStack(i);
            if (stack.isOf(ModItems.DREAM_FLASK) && (DreamFlaskItem.trial(stack) != null) == full) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean drink(ServerPlayerEntity who, ItemStack flask) {
        who.setStackInHand(Hand.MAIN_HAND, flask);
        ItemStack left = ModItems.DREAM_FLASK.use(who.getWorld(), who, Hand.MAIN_HAND).getValue();
        who.setStackInHand(Hand.MAIN_HAND, left);
        return left.isOf(ModItems.DREAM_VIAL);
    }

    /** Whether one can walk from where one comes to in a trial to a spot beside its chest. */
    private static boolean walks(BlockPos origin, BlockPos chest) {
        Set<BlockPos> reach = PlayerDreams.reach(dreams, List.of(origin), origin);
        for (Direction side : Direction.Type.HORIZONTAL) {
            if (reach.contains(chest.offset(side))) {
                return true;
            }
        }
        return false;
    }

    private static BlockPos chestIn(BlockPos origin, int isles) {
        for (int k = 0; k < isles; k++) {
            BlockPos at = Trials.isleAt(origin, k);
            for (BlockPos c : BlockPos.iterate(at.add(-Loom.R, -Loom.DOWN, -Loom.R), at.add(Loom.R, Loom.UP, Loom.R))) {
                if (dreams.getBlockState(c).isOf(ModBlocks.TRIAL_CHEST)) {
                    return c.toImmutable();
                }
            }
        }
        return null;
    }

    private static void answer(ServerPlayerEntity who, Fear rule) {
        try {
            java.lang.reflect.Method solve = Nightmares.class.getDeclaredMethod("solve", ServerPlayerEntity.class, Nightmares.Session.class, Fear.class);
            solve.setAccessible(true);
            solve.invoke(null, who, Nightmares.of(who.getUuid()), rule);
        } catch (ReflectiveOperationException e) {
            Dreamrift.LOG.info("SELFTEST note: the rule could not be answered for the test: " + e);
        }
    }

    private static int items(BlockPos about, Item item) {
        int n = 0;
        for (ItemEntity e : dreams.getEntitiesByClass(ItemEntity.class, new Box(about).expand(6.0), e -> e.getStack().isOf(item))) {
            n += e.getStack().getCount();
        }
        return n;
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            home = DevSelfTest.home;
            dreams = DreamWorld.world(server);
            wake(p);
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            Nightmares.quiet = true;
            Uninvited.forced = 0;
            Trials.reset();
            Dreamer d = d();
            rankBefore = d.rank;
            memoryBefore = d.memory.copy();
            knownBefore = new java.util.HashSet<>(d.known);
            d.rank = Dreamer.RANK_WEAVER;
            d.badDream = false;
            d.nightmare = "";
            d.memory = new NbtCompound();
            d.known.removeIf(k -> k.startsWith("fear.") || k.equals("entry.trials"));
            for (String c : new String[]{"trials_passed", "trials_begun", "trial_best", "flasks_filled"}) {
                d.counters.remove(c);
            }
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();
            ok = true;

            // ---- what is written down, and what is made
            boolean woven = false;
            for (StationRecipe r : server.getRecipeManager().listAllOfType(StationRecipe.TYPE)) {
                woven |= r.station.equals("loom") && r.getOutput(server.getRegistryManager()).isOf(ModItems.TRIAL_CHEST);
            }
            check("the book has a chapter for the dreams that are bottled; the flask has its recipe, and the chest of the trial comes off the loom",
                Sonnik.ENTRIES.contains("trials") && server.getRecipeManager().get(Dreamrift.id("dream_flask")).isPresent() && woven);
            check("the flask goes between the layers of itself; the chest stays in dreams", new ItemStack(ModItems.DREAM_FLASK).isIn(com.windykindy49.dreamrift.registry.ModTags.CROSSES_LAYERS)
                && !new ItemStack(ModItems.TRIAL_CHEST).isIn(com.windykindy49.dreamrift.registry.ModTags.CROSSES_LAYERS));
            boolean empty = !drink(p, new ItemStack(ModItems.DREAM_FLASK)) && !Trials.waits(d);
            check("awake, the chest of a trial is set down nowhere, and an empty flask is not drunk", "own_dream".equals(Trials.cannotSet(p, home.up())) && empty);
            p.getInventory().clear();
            // two islands off the loom, as if woven a night ago
            NbtList isles = new NbtList();
            for (int n = 0; n < 2; n++) {
                NbtCompound isle = new NbtCompound();
                isle.put("snap", Loom.fresh());
                isles.add(isle);
            }
            d.memory.put(Loom.ISLES_KEY, isles);
            sleep(p, 0.0);
        });
        after(30, () -> {
            Dreamer d = d();
            ok = Loom.inOwnDream(p) && d.wovenAt.size() == 2;
            check("the dreamer is in a dream of their own, and both woven islands stand in it", ok);
            if (!ok) {
                return;
            }
            o = DreamWorld.origin(d.home());
            isle0 = d.wovenAt.get(0);
            isle1 = d.wovenAt.get(1);
            chestAt = isle1.add(2, 0, 0);
            snareAt = isle0;
            postAt = isle1.add(-2, 0, 2);
            // ---- where the chest may stand
            d.rank = Dreamer.RANK_WALKER;
            boolean weaver = "weaver".equals(Trials.cannotSet(p, chestAt));
            d.rank = Dreamer.RANK_WEAVER;
            boolean where = "on_isle".equals(Trials.cannotSet(p, o.add(2, 0, 2))) && Trials.cannotSet(p, chestAt) == null;
            boolean set = place(ModItems.TRIAL_CHEST, chestAt) && dreams.getBlockState(chestAt).isOf(ModBlocks.TRIAL_CHEST);
            boolean one = "one".equals(Trials.cannotSet(p, isle0.add(1, 0, 1))) && chestAt.equals(Trials.chestOf(dreams, d));
            check("only a Weaver sets the chest of a trial, on a woven island of their own dream, and a dream has one", weaver && where && set && one);
            ok = set;
            if (!ok) {
                return;
            }
            place(ModItems.DREAM_SNARE, snareAt);
            place(ModItems.GUARDIAN_POST, postAt);
            ok = dreams.getBlockState(snareAt).isOf(ModBlocks.DREAM_SNARE) && dreams.getBlockState(postAt).isOf(ModBlocks.GUARDIAN_POST);
            check("a snare and a post stand on the islands", ok);

            // ---- the rules
            d.known.add("fear." + Fear.SILENCE.id);
            d.known.add("fear." + Fear.MIRE.id);
            d.known.add("fear." + Fear.CHASE.id);
            use(p, chestAt, seed(null), false);
            trial = Trials.ofAuthor(server, p.getUuid());
            boolean blank = trial != null && trial.chosen.isEmpty();
            ItemStack unsolved = seed(Fear.DOORS);
            use(p, chestAt, unsolved, false);
            boolean notOwn = trial != null && trial.chosen.isEmpty() && unsolved.getCount() == 1;
            ItemStack first = seed(Fear.SILENCE);
            use(p, chestAt, first, false);
            boolean laid = trial != null && trial.chosen.equals(List.of(Fear.SILENCE.id)) && first.isEmpty();
            ItemStack again = seed(Fear.SILENCE);
            use(p, chestAt, again, false);
            boolean twice = trial != null && trial.chosen.size() == 1 && again.getCount() == 1;
            use(p, chestAt, seed(Fear.MIRE), false);
            ItemStack third = seed(Fear.CHASE);
            use(p, chestAt, third, false);
            boolean full = trial != null && trial.chosen.equals(List.of(Fear.SILENCE.id, Fear.MIRE.id)) && third.getCount() == 1;
            check("a rule is laid on the trial with a seed that carries it, and the seed is spent: not a seed with no rule, not a rule its author has not answered, no rule twice, no more than two",
                blank && notOwn && laid && twice && full);
            use(p, chestAt, ItemStack.EMPTY, true);
            boolean cleared = trial != null && trial.chosen.isEmpty();
            use(p, chestAt, seed(Fear.SILENCE), false);
            check("crouching and using the chest with an empty hand takes the rules off it; one is laid again", cleared && trial != null && trial.chosen.equals(List.of(Fear.SILENCE.id)));
            ok = trial != null;
            if (!ok) {
                return;
            }
            // ---- what lies in it
            boolean screen = use(p, chestAt, ItemStack.EMPTY, false);
            trial.pool.setStack(0, new ItemStack(ModItems.DREAMSTONE, 5));
            check("used with an empty hand the chest opens: nine slots, kept with the trial", screen && trial.pool.size() == Trials.POOL && Sonnik.knows(d, "trials"));

            // ---- the flask
            p.getInventory().clear();
            ItemStack flasks = new ItemStack(ModItems.DREAM_FLASK, 2);
            use(p, chestAt, flasks, false);
            // (the one that is left goes from the hand to the pockets, so the hand is free for what follows)
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.getInventory().insertStack(flasks);
            ItemStack proof = flaskOf(p, true);
            boolean filled = trial.sealed && !trial.proven && trial.isles.size() == 2 && trial.rules.equals(List.of(Fear.SILENCE.id)) && trial.id.equals(DreamFlaskItem.trial(proof))
                && DreamFlaskItem.proof(proof) && flaskOf(p, false).getCount() == 1;
            int[] kept = new int[2];
            Snapshot.each(trial.isles.getCompound(1).getCompound("snap"), (dx, dy, dz, state) -> kept[0] += state.isOf(ModBlocks.TRIAL_CHEST) ? 1 : 0);
            Snapshot.each(trial.isles.getCompound(0).getCompound("snap"), (dx, dy, dz, state) -> kept[1] += state.isOf(ModBlocks.DREAM_SNARE) || state.isOf(ModBlocks.DREAM_GLAZE) ? state.isOf(ModBlocks.DREAM_GLAZE) ? 100 : 1 : 0);
            Dreamrift.LOG.info("SELFTEST note: the flask: sealed " + trial.sealed + ", proven " + trial.proven + ", islands " + trial.isles.size() + ", rules " + trial.rules + ", a proof " + DreamFlaskItem.proof(proof)
                + ", empty ones left " + flaskOf(p, false).getCount() + "; chests kept " + kept[0] + ", snares kept (a path is a hundred) " + kept[1]);
            check("an empty flask held to the chest takes the dream as it stands: one flask of the two, the islands with the chest and the snare on them and none of tonight's paths, the rule; and it is a proof draught",
                filled && kept[0] == 1 && kept[1] == 1);
            ItemStack fullOne = proof.copy();
            use(p, chestAt, fullOne, false);
            boolean notTwice = trial.id.equals(DreamFlaskItem.trial(fullOne));
            boolean asleep = !drink(p, proof.copy()) && !Trials.waits(d);
            q = DevSelfTest.fake(server, "Runner");
            dq().awakened = true;
            q.teleport(ow, home.getX() + 2.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            boolean others = !drink(q, proof.copy()) && !Trials.waits(dq());
            q.getInventory().clear();
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            check("a full flask takes no second dream; a flask is not drunk asleep; and a proof draught is not for anyone but the author", notTwice && asleep && others);

            // ---- what the Uninvited drops when he is caught
            Uninvited.dropsShard = true;
            UninvitedEntity guest = ModEntities.UNINVITED.create(dreams);
            guest.setMode(UninvitedEntity.WALKER);
            guest.setHost(p.getUuid());
            guest.refreshPositionAndAngles(o.getX() + 3.5, o.getY(), o.getZ() + 3.5, 0.0F, 0.0F);
            guest.paused = true;
            dreams.spawnEntity(guest);
            Uninvited.caught(guest, p);
            int dropped = items(guest.getBlockPos(), ModItems.DREAM);
            String kind = "";
            for (ItemEntity e : dreams.getEntitiesByClass(ItemEntity.class, new Box(guest.getBlockPos()).expand(6.0), e -> e.getStack().isOf(ModItems.MEMORY_SHARD))) {
                kind = DreamItems.Shard.data(e.getStack()).getString("Kind");
                e.discard();
            }
            dreams.getEntitiesByClass(ItemEntity.class, new Box(guest.getBlockPos()).expand(6.0), e -> e.getStack().isOf(ModItems.DREAM)).forEach(ItemEntity::discard);
            Uninvited.dropsShard = false;
            Uninvited.caught(guest, p);
            int again2 = items(guest.getBlockPos(), ModItems.DREAM), shards = items(guest.getBlockPos(), ModItems.MEMORY_SHARD);
            dreams.getEntitiesByClass(ItemEntity.class, new Box(guest.getBlockPos()).expand(6.0), e -> true).forEach(ItemEntity::discard);
            guest.discard();
            Uninvited.dropsShard = null;
            Dreamrift.LOG.info("SELFTEST note: the Uninvited dropped " + dropped + " and " + again2 + " dreams, a shard of the kind '" + kind + "', then " + shards + " shards");
            check("the Uninvited, caught, lets fall five to ten dreams; and when he lets fall a shard of his own memory, it is of his camp", dropped >= 5 && dropped <= 10 && again2 >= 5 && again2 <= 10
                && Uninvited.CAMP.equals(kind) && shards == 0);
            wake(p);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            // ---- the author runs it first
            ItemStack proof = flaskOf(p, true);
            boolean crossed = !proof.isEmpty() && !flaskOf(p, false).isEmpty();
            boolean drunk = drink(p, proof) && Trials.waits(d());
            Dreamrift.LOG.info("SELFTEST note: awake again the Weaver has a full flask " + !proof.isEmpty() + ", an empty one " + !flaskOf(p, false).isEmpty() + "; drunk " + drunk + ", waits " + Trials.waits(d()));
            check("the flasks came out of the dream with their Weaver; the proof draught is drunk awake, the vial is left, and the dream waits for the next sleep", crossed && drunk);
            sleep(p, 0.0);
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            o = DreamWorld.origin(d.home());
            BlockPos chest = chestIn(o, 2), snare = Trials.isleAt(o, 0);
            boolean in = Trials.running(d) && !Loom.inOwnDream(p) && !Trials.waits(d) && Trials.of(server, d) == trial;
            boolean stands = chest != null && chest.equals(Trials.isleAt(o, 1).add(2, 0, 0)) && dreams.getBlockState(snare).isOf(ModBlocks.DREAM_SNARE)
                && dreams.getBlockState(o.down()).isOf(ModBlocks.DREAMSTONE) && Trials.isleAt(o, 0).equals(o.add(Trials.ARC, 0, 0)) && Trials.isleAt(o, 1).getZ() > o.getZ()
                && Math.sqrt(Trials.isleAt(o, 2).getSquaredDistance(o)) + Loom.R + 2 < DreamWorld.EDGE;
            List<WovenGuardianEntity> guards = dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(o).expand(80.0), g -> true);
            check("the next sleep leads into the trial, not into one's own dream: the islands stand in an arc inside the edge of the dream, the first due east and the next further round to the south, the chest and the snare where they were set, a guardian at the post",
                in && stands && guards.size() == 1 && Trials.HOST.equals(guards.get(0).getOwner()));
            ok = in && chest != null;
            if (!ok) {
                return;
            }
            check("one can walk from where one comes to, over the paths, to the chest", walks(o, chest));
            Nightmares.Session s = Nightmares.of(p.getUuid());
            boolean screen = use(p, chest, ItemStack.EMPTY, false);
            check("the trial carries its rule, and while the rule is not answered the lid of the chest is held down", s != null && s.rules.equals(List.of(Fear.SILENCE)) && !screen && !Trials.reached(p.getUuid()));
            // the author is a stranger in their own trial
            Loom.snare(dreams, snare, dreams.getBlockState(snare), p);
            boolean snared = dreams.getBlockState(snare).get(LoomBlocks.Snare.SPRUNG) && Trials.HOST.equals(Loom.unasked(p));
            p.clearStatusEffects();
            check("in a trial its traps take whoever runs it, the author as much as anyone", snared);
            // the rule is answered
            int motes = dreams.getEntitiesByClass(DreamMoteEntity.class, new Box(o).expand(90.0), m -> true).size();
            boolean hadRule = d.known.contains("fear." + Fear.SILENCE.id);
            d.known.remove("fear." + Fear.SILENCE.id);
            int solvedBefore = d.count("nightmares_solved");
            p.getInventory().insertStack(new ItemStack(ModItems.MATURE_ONIRITE));
            answer(p, Fear.SILENCE);
            boolean nothing = s != null && s.solved && dreams.getEntitiesByClass(DreamMoteEntity.class, new Box(o).expand(90.0), m -> true).size() == motes && motes == 0
                && items(p.getBlockPos(), ModItems.NIGHTMARE_SCRAP) == 0 && !d.known.contains("fear." + Fear.SILENCE.id) && d.count("nightmares_solved") == solvedBefore
                && DevSelfTest.countItem(ModItems.MATURE_ONIRITE) == 1 && DevSelfTest.countItem(ModItems.REINFORCED_ONIRITE) == 0;
            if (hadRule) {
                d.known.add("fear." + Fear.SILENCE.id);
            }
            p.getInventory().clear();
            check("no dreams hang in a trial, and a rule answered in one leaves nothing: no dreams, no scrap, no hardened onirite, no line in the book of fears", nothing);
            screen = use(p, chest, ItemStack.EMPTY, false);
            check("with the rule answered the chest opens: the run is done, the dream is proven, and the author's own time is not written down",
                screen && Trials.reached(p.getUuid()) && trial.proven && trial.marks.isEmpty());
            wake(p);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            check("waking out of a trial one has run leaves one fit to sleep", !p.hasStatusEffect(ModEffects.WEARINESS) && !Trials.running(d()));
            sleep(p, 0.0);
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            o = DreamWorld.origin(d.home());
            // (the ring of a dream is turned anew every sleep: the islands are the same, where they stand is not)
            boolean own = Loom.inOwnDream(p) && d.wovenAt.size() == 2;
            if (own) {
                isle0 = d.wovenAt.get(0);
                isle1 = d.wovenAt.get(1);
                chestAt = isle1.add(2, 0, 0);
                snareAt = isle0;
            }
            own = own && chestAt.equals(Trials.chestOf(dreams, d)) && dreams.getBlockState(snareAt).isOf(ModBlocks.DREAM_SNARE);
            check("the next sleep is one's own again, with the islands, the chest and the snare as they were", own);
            ok = own;
            if (!ok) {
                Dreamrift.LOG.info("SELFTEST note: own dream " + Loom.inOwnDream(p) + ", islands " + d.wovenAt + ", chest " + Trials.chestOf(dreams, d) + " wanted " + chestAt);
                return;
            }
            p.getInventory().clear();
            Dreamrift.LOG.info("SELFTEST note: of the dream as it stands, changed since it was bottled: " + Trials.changed(dreams, d, trial));
            ItemStack flask = new ItemStack(ModItems.DREAM_FLASK);
            use(p, chestAt, flask, false);
            check("a flask filled of a dream its author has run is for anyone: the dream is the same dream, and stays proven", trial.proven && trial.id.equals(DreamFlaskItem.trial(flask)) && !DreamFlaskItem.proof(flask));
            // ---- another runs it, and loses
            q.getInventory().clear();
            boolean drunk = drink(q, flask) && Trials.waits(dq());
            check("another drinks it", drunk);
            sleep(q, 2.0);
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            boolean in = Trials.running(dq()) && Trials.of(server, dq()) == trial;
            check("and comes into the same trial with their next sleep", in);
            SleepManager.wake(q, SleepManager.Wake.DEATH, 0.0F, null);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            check("a run lost costs the flask and nothing else: no time is written down, and the one who lost it is fit to sleep at once",
                !SleepManager.isAsleep(q) && !q.hasStatusEffect(ModEffects.WEARINESS) && trial.marks.isEmpty() && !Trials.waits(dq()));
            // ---- and runs it again, to the chest
            ItemStack flask = new ItemStack(ModItems.DREAM_FLASK);
            DreamFlaskItem.fill(flask, trial.id, trial.name, false, false);
            drink(q, flask);
            sleep(q, 2.0);
        });
        after(40, () -> {
            if (!ok) {
                return;
            }
            Dreamer gd = dq();
            BlockPos oq = DreamWorld.origin(gd.home());
            BlockPos chest = chestIn(oq, 2);
            ok = Trials.running(gd) && chest != null;
            check("the runner is in the trial again", ok);
            if (!ok) {
                return;
            }
            answer(q, Fear.SILENCE);
            q.teleport(dreams, chest.getX() - 0.5, chest.getY(), chest.getZ() + 0.5, 0.0F, 0.0F);
            boolean screen = use(q, chest, ItemStack.EMPTY, false);
            Trials.Mark mark = trial.best();
            boolean marked = mark != null && mark.who().equals(q.getUuid()) && mark.ticks() >= 30 && mark.ticks() < 400 && trial.marks.size() == 1 && gd.count("trials_passed") == 1
                && gd.count("trial_best") == mark.ticks();
            check("reaching the chest is the end of the run: it opens, and who ran it and in how long is written down", screen && Trials.reached(q.getUuid()) && marked);
            // what the author laid in it is there for the one who reached it
            ItemStack found = trial.pool.removeStack(0);
            q.getInventory().insertStack(found.copy());
            // (a server has no words of its own for the lines of the book: what is told is looked for in what the line is given to say)
            StringBuilder told = new StringBuilder();
            if (Trials.note(server, d(), p.getUuid()).getContent() instanceof net.minecraft.text.TranslatableTextContent line) {
                told.append(line.getKey());
                for (Object arg : line.getArgs()) {
                    told.append(' ').append(arg);
                }
            }
            Trials.board(q);
            Dreamrift.LOG.info("SELFTEST note: in the chest lay " + found + "; the author's book says: " + told);
            check("in the chest lies what its author laid there; the author's book tells who ran the dream, and the board is read", found.isOf(ModItems.DREAMSTONE) && found.getCount() == 5
                && told.toString().contains("Runner") && told.toString().startsWith("sonnik.dreamrift.trials.note ") && Sonnik.knows(gd, "trials"));
            // ---- the Sandman's flask
            ItemStack even = Trials.forSale(q, 4), odd = Trials.forSale(q, 3), own = Trials.forSale(p, 4);
            Trials.Trial sack = Trials.byId(server, DreamFlaskItem.trial(odd));
            check("on even nights the Sandman has the dream of another Weaver, if its author has run it; on the others, and for that Weaver, one out of his own sack",
                trial.id.equals(DreamFlaskItem.trial(even)) && sack != null && sack.game && !DreamFlaskItem.proof(odd) && Trials.byId(server, DreamFlaskItem.trial(own)).game);
            boolean early = false, sells = false;
            for (net.minecraft.village.TradeOffer offer : com.windykindy49.dreamrift.plane.SandmanShop.offers(q)) {
                early |= offer.getSellItem().isOf(ModItems.DREAM_FLASK);
            }
            gd.bump("sandman_orders", com.windykindy49.dreamrift.plane.SandmanShop.STEPS[1]);
            for (net.minecraft.village.TradeOffer offer : com.windykindy49.dreamrift.plane.SandmanShop.offers(q)) {
                sells |= offer.getSellItem().isOf(ModItems.DREAM_FLASK) && DreamFlaskItem.trial(offer.getSellItem()) != null && offer.getMaxUses() == 1
                    && offer.getOriginalFirstBuyItem().isOf(ModItems.DREAM) && offer.getOriginalFirstBuyItem().getCount() == 16;
            }
            gd.counters.remove("sandman_orders");
            check("the Sandman has a flask for one who stands at his second step: one a night, for sixteen dreams; and none for one who does not", !early && sells);
            wake(q);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            NbtList kept = dq().dreamInventory;
            check("what was taken out of the chest stays in the inventory of one's dreams", kept.toString().contains("dreamrift:dreamstone"));
            // ---- every dream out of the Sandman's sack can be walked to its chest
            Dreamer gd = dq();
            BlockPos oq = DreamWorld.origin(gd.home());
            int walked = 0, ruled = 0, two = 0, isles = 0;
            StringBuilder amiss = new StringBuilder();
            for (int n = 0; n < Trials.SANDMAN_SET; n++) {
                Trials.Trial t = Trials.sandman(server, n);
                gd.nightmare = "";
                DreamWorld.buildTrial(server, gd, 7000L + n, t, q);
                BlockPos chest = chestIn(oq, t.isles.size());
                boolean can = chest != null && walks(oq, chest);
                walked += can ? 1 : 0;
                ruled += t.rules.isEmpty() ? 0 : 1;
                two += t.rules.size() == 2 ? 1 : 0;
                isles += t.isles.size();
                if (!can) {
                    amiss.append(' ').append(n).append(chest == null ? " (no chest)" : " (no way)");
                }
                dreams.getEntitiesByClass(WovenGuardianEntity.class, new Box(oq).expand(90.0), g -> true).forEach(WovenGuardianEntity::discard);
            }
            DreamWorld.clear(dreams, gd, oq);
            Dreamrift.LOG.info("SELFTEST note: of the Sandman's " + Trials.SANDMAN_SET + " dreams " + walked + " can be walked to their chests," + (amiss.length() == 0 ? " none amiss" : " amiss:" + amiss)
                + "; " + ruled + " carry a rule, " + two + " two; " + isles + " islands in all");
            check("the Sandman has twelve dreams of his own, of two or three islands, a third of them without a rule; and every one can be walked from where one comes to, to its chest",
                walked == Trials.SANDMAN_SET && ruled == 8 && two >= 1 && isles == 30);
            // ---- a run of one of his
            ItemStack flask = Trials.forSale(q, 3);
            drink(q, flask);
            sleep(q, 2.0);
        });
        after(40, () -> {
            if (!ok) {
                return;
            }
            Dreamer gd = dq();
            BlockPos oq = DreamWorld.origin(gd.home());
            Trials.Trial sack = Trials.of(server, gd);
            BlockPos chest = sack == null ? null : chestIn(oq, sack.isles.size());
            boolean in = Trials.running(gd) && sack != null && sack.game && chest != null && Nightmares.of(q.getUuid()) == null;
            q.getInventory().clear();
            int[] paid = new int[4];
            for (int turn = 0; turn < 2 && in; turn++) {
                q.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                Trials.use(q, chest, Hand.MAIN_HAND);
                if (q.currentScreenHandler instanceof Generic3x3ContainerScreenHandler screen) {
                    for (int i = 0; i < Trials.POOL; i++) {
                        ItemStack lies = screen.getSlot(i).getStack();
                        paid[turn * 2] += lies.isOf(ModItems.DREAM) ? lies.getCount() : 0;
                        paid[turn * 2 + 1] += lies.isOf(ModItems.NIGHTMARE_SCRAP) ? lies.getCount() : 0;
                    }
                    q.closeHandledScreen();
                }
            }
            Dreamrift.LOG.info("SELFTEST note: in the chest of the Sandman's dream lay " + paid[0] + " dreams and " + paid[1] + " scraps, and at the second look " + paid[2] + " and " + paid[3]);
            check("a dream of the Sandman's own is run like any other; he pays for it out of his own purse, twenty-four dreams and a scrap, once",
                in && Trials.reached(q.getUuid()) && sack.marks.size() == 1 && paid[0] == Trials.SANDMAN_DREAMS && paid[1] == 1 && paid[2] == Trials.SANDMAN_DREAMS && paid[3] == 1);
            wake(q);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            // ---- a changed dream wants proving again
            sleep(p, 0.0);
        });
        after(30, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            boolean own = Loom.inOwnDream(p) && d.wovenAt.size() == 2;
            if (own) {
                dreams.setBlockState(d.wovenAt.get(0).add(1, 0, 1), ModBlocks.DREAMSTONE.getDefaultState());
                ItemStack flask = new ItemStack(ModItems.DREAM_FLASK);
                use(p, Trials.chestOf(dreams, d), flask, false);
                check("a block more on an island, and the next flask bottles another dream: a proof draught again, the old times wiped; and the flasks filled before are not for others until it is run",
                    !trial.proven && DreamFlaskItem.proof(flask) && trial.marks.isEmpty() && trial.id.equals(DreamFlaskItem.trial(flask)));
            } else {
                check("the Weaver is in their own dream once more", false);
            }
            wake(p);
        });
        after(10, () -> {
            // ---- the switch for seepage
            BlockPos spot = home.add(40, 0, 40);
            Seepage.at(ow, spot, true).dreams = 4;
            boolean on = Seepage.dreams(ow, spot) == 4;
            Seepage.enabled = false;
            boolean off = Seepage.dreams(ow, spot) == 0 && Seepage.stains(ow, spot) == 0;
            Seepage.enabled = true;
            boolean back = Seepage.dreams(ow, spot) == 4;
            Seepage.forget(ow, spot);
            check("seepage can be turned off for the whole server: nothing is counted while it is off, and what was counted before is there when it is on again", on && off && back);

            // tidying up
            wake(p);
            if (q != null) {
                wake(q);
                q.networkHandler.onDisconnected(Text.literal("done"));
                q = null;
            }
            Dreamer d = d();
            d.rank = rankBefore;
            if (memoryBefore != null) {
                d.memory = memoryBefore;
            }
            if (knownBefore != null) {
                d.known.clear();
                d.known.addAll(knownBefore);
            }
            for (String c : new String[]{"trials_passed", "trials_begun", "trial_best", "flasks_filled", "uninvited_caught"}) {
                d.counters.remove(c);
            }
            Uninvited.dropsShard = null;
            Trials.reset();
            Loom.reset();
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
