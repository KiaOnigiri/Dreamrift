package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.block.BedsideBlocks;
import com.windykindy49.dreamrift.core.DreamLife;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Figures;
import com.windykindy49.dreamrift.core.Gifts;
import com.windykindy49.dreamrift.core.MobDreams;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Uninvited;
import com.windykindy49.dreamrift.entity.FigureEntity;
import com.windykindy49.dreamrift.entity.MemoryShardEntity;
import com.windykindy49.dreamrift.entity.RagGuardianEntity;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/**
 * The checks of the night guests and of the figures out of memory: when the Uninvited comes and when he does not, the way he walks,
 * what he takes and what it costs, every answer the host has, his camp, his rift and his own dream; and who remembers whom.
 */
final class DevSelfTest5k {
    private static ServerPlayerEntity p, q;
    private static ServerWorld ow, dreams, plane;
    private static int Y;
    private static BlockPos home;
    private static UninvitedEntity walker, body;
    private static RiftEntity rift;
    private static VillagerEntity villager;
    private static CowEntity cow;
    private static int gifts, sleeps, fullBefore;
    private static boolean ok;

    private DevSelfTest5k() {
    }

    private static void lie() {
        p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
        SleepManager.fallAsleep(p, false);
    }

    private static void rise() {
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        p.clearStatusEffects();
    }

    private static List<MemoryShardEntity> shards(String kind) {
        return DevSelfTest.inPlot(MemoryShardEntity.class).stream().filter(s -> s.getKind().equals(kind)).toList();
    }

    private static boolean noted(String what) {
        for (NbtElement e : d().memory.getList("notes", NbtElement.STRING_TYPE)) {
            if (e.asString().equals(what)) {
                return true;
            }
        }
        return false;
    }

    private static void clearNotes() {
        d().memory.remove("notes");
    }

    private static void bedside(Block block) {
        ow.setBlockState(home.add(-2, 0, 2), block == null ? Blocks.AIR.getDefaultState() : block.getDefaultState());
    }

    private static boolean open(BlockPos pos) {
        return dreams.getBlockState(pos).getCollisionShape(dreams, pos).isEmpty();
    }

    /** Whether a way is one that can be walked: every step to the next spot beside it, one block up or down at most, with room to stand at each. */
    private static boolean walkable(List<BlockPos> path) {
        for (int i = 0; i < path.size(); i++) {
            BlockPos at = path.get(i);
            if (!open(at) || !open(at.up()) || open(at.down())) {
                return false;
            }
            if (i > 0) {
                BlockPos from = path.get(i - 1);
                if (Math.abs(at.getX() - from.getX()) + Math.abs(at.getZ() - from.getZ()) != 1 || Math.abs(at.getY() - from.getY()) > 1) {
                    return false;
                }
            }
        }
        return !path.isEmpty();
    }

    /** He is where he is going next, at once: the tests do not wait for him to walk. */
    private static void hurry() {
        if (walker != null && !walker.isRemoved()) {
            walker.hurry();
        }
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            home = DevSelfTest.home;
            dreams = DreamWorld.world(server);
            plane = Plane.world(server);
            rise();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            Nightmares.quiet = true;
            Uninvited.reset();
            Dreamer d = d();
            d.badDream = false;
            d.nightmare = "";
            d.memory = new NbtCompound();
            d.diary.clear();
            d.counters.keySet().removeIf(k -> k.startsWith("uninvited_") || k.equals("figures_met"));
            d.known.remove("entry.uninvited");
            d.known.remove("entry.dream_of_you");
            DreamerState.of(server).meetings = new NbtCompound();
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();
            for (BlockPos b : BlockPos.iterate(home.add(-6, -2, -6), home.add(6, 4, 6))) {
                Block block = ow.getBlockState(b).getBlock();
                if (block == ModBlocks.DREAM_CATCHER || block == ModBlocks.NIGHT_LIGHT || block == ModBlocks.RAG_GUARDIAN) {
                    ow.setBlockState(b, Blocks.AIR.getDefaultState());
                }
            }
            // what there is to remember: where the bed is, and whom one has killed
            p.setSpawnPoint(ow.getRegistryKey(), home, 0.0F, true, false);
            NbtList kills = new NbtList();
            kills.add(NbtString.of("minecraft:zombie"));
            d.memory.put("kills", kills);
            ok = true;

            check("the Uninvited and the figure out of memory are creatures of the mod, with a dream written for him and pages in the book",
                Registries.ENTITY_TYPE.getId(ModEntities.UNINVITED).getPath().equals("uninvited") && Uninvited.TYPE.equals(Registries.ENTITY_TYPE.getId(ModEntities.UNINVITED).toString())
                    && MobDreams.of(ModEntities.UNINVITED).id().getPath().contains("uninvited") && Sonnik.ENTRIES.contains("uninvited") && Sonnik.ENTRIES.contains("dream_of_you"));
            Rules.set(Rules.Mode.PEACEFUL);
            boolean off = Rules.is(Rules.Row.GUESTS, "off");
            Rules.set(Rules.Mode.NEIGHBOURLY);
            boolean harmless = Rules.is(Rules.Row.GUESTS, "harmless");
            Rules.set(Rules.Mode.WAR);
            check("the server says how far the night guests go: not at all, only for what gives nothing away, or for everything", off && harmless && Rules.is(Rules.Row.GUESTS, "all"));
            check("the bed has nothing by it to begin with", !PlayerDreams.sealed(server, d) || !SleepManager.isAsleep(p));
            // ---- he does not come to a peaceful server
            fullBefore = d.fullSleeps;
            d.fullSleeps = 6;
            Rules.set(Rules.Mode.PEACEFUL);
            Uninvited.forced = 20;
            lie();
        });
        after(45, () -> {
            check("on a peaceful server no one comes", SleepManager.isDreaming(p) && Uninvited.walker(p.getUuid()) == null && Uninvited.body(p.getUuid()) == null && d().count("uninvited_visits") == 0);
            rise();
            Rules.set(Rules.Mode.WAR);
            // ---- nor to one who has barely begun to dream
            d().fullSleeps = 1;
            Uninvited.forced = null;
            lie();
        });
        after(30, () -> {
            check("he does not come to one who has slept less than three full sleeps, and settles nothing about them", Uninvited.next(d()) == 0 && Uninvited.body(p.getUuid()) == null);
            rise();
            d().fullSleeps = 6;
            lie();
        });
        after(30, () -> {
            Dreamer d = d();
            int ahead = Uninvited.next(d) - d.count("sleeps_begun");
            check("then the night of his first coming is settled: one to three sleeps on, and not this one", ahead >= 1 && ahead <= 3 && Uninvited.walker(p.getUuid()) == null
                && Uninvited.body(p.getUuid()) == null);
            rise();
            // ---- the night he comes
            Uninvited.forced = 30;
            Uninvited.forcedSeed = false;
            lie();
        });
        after(22, () -> check("the shards of the host's memory lie in the dream", shards(PlayerDreams.BED).size() == 1 && shards(PlayerDreams.KILLS).size() == 1));
        after(30, () -> {
            walker = Uninvited.walker(p.getUuid());
            ok = walker != null;
            check("at his hour he is in the dream, and the host is told as of any stranger", ok && walker.getMode() == UninvitedEntity.WALKER && walker.getState() == UninvitedEntity.COMING
                && walker.getWorld() == dreams && d().count("uninvited_visits") == 1 && Sonnik.knows(d(), "uninvited") && Sonnik.knows(d(), "guests") && Uninvited.inDreamOf(p.getUuid()));
            body = Uninvited.body(p.getUuid());
            BlockPos camp = Uninvited.campOf(d());
            double far = camp == null ? 0.0 : Math.sqrt(camp.getSquaredDistance(home.getX(), camp.getY(), home.getZ()));
            Dreamrift.LOG.info("SELFTEST note: the camp of the Uninvited is at " + camp + ", " + far + " from the bed; body " + body);
            check("while he is in the dream his body lies asleep at his camp: within sight of the bed's rift, in a spot that is free",
                body != null && body.getMode() == UninvitedEntity.BODY && Slumber.sleeps(body) && body.getWorld() == ow && far >= Uninvited.CAMP_MIN && far <= Uninvited.CAMP_MAX && far < Plane.RIFT_REACH
                    && camp != null && ow.getBlockState(camp).getCollisionShape(ow, camp).isEmpty() && body.getBlockPos().getSquaredDistance(camp) <= 2.0);
            if (!ok) {
                return;
            }
            List<BlockPos> path = walker.path();
            BlockPos goal = path.get(path.size() - 1);
            MemoryShardEntity near = null;
            for (MemoryShardEntity s : DevSelfTest.inPlot(MemoryShardEntity.class)) {
                if (s.getKind().equals(walker.quarryKind())) {
                    near = s;
                }
            }
            double reach = near == null ? 99.0 : Math.sqrt(Math.pow(near.getX() - goal.getX() - 0.5, 2.0) + Math.pow(near.getZ() - goal.getZ() - 0.5, 2.0));
            Dreamrift.LOG.info("SELFTEST note: the Uninvited walks " + path.size() + " steps to the shard '" + walker.quarryKind() + "', and stops " + reach + " from it");
            check("the way he takes is one that can be walked, step by step, from where he came in to beside the shard he is after",
                walkable(path) && path.size() >= 10 && reach >= 0.9 && reach <= 3.0 && walker.getBlockPos().getSquaredDistance(path.get(walker.stepIndex())) <= 4.0 && !walker.wantsSeed());
            check("under the rules of war any memory is fair game to him", walker.quarryKind().equals(PlayerDreams.BED) || walker.quarryKind().equals(PlayerDreams.KILLS));
            hurry();
        });
        after(6, () -> {
            if (!ok) {
                return;
            }
            check("beside the shard he stops and puts out his hand", walker.getState() == UninvitedEntity.REACHING && !walker.isCarrying());
            hurry();
        });
        after(4, () -> {
            if (!ok) {
                return;
            }
            String kind = walker.quarryKind();
            check("then it is in his hand and gone from where it lay, and he turns back the way he came", walker.isCarrying() && walker.getState() == UninvitedEntity.LEAVING
                && walker.getMainHandStack().isOf(ModItems.MEMORY_SHARD) && shards(kind).isEmpty() && !Uninvited.robbed(d()));
            hurry();
        });
        after(UninvitedEntity.LINGER_TICKS + 8, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            String kind = Uninvited.stolen(d).isEmpty() ? "" : Uninvited.stolen(d).getCompound(0).getString("Kind");
            int ahead = Uninvited.next(d) - d.count("sleeps_begun");
            check("he gets away with it: the memory is his now, and the host will hear of it in the morning", walker.isRemoved() && Uninvited.robbed(d) && Uninvited.holds(d, kind)
                && noted("taken." + kind) && d.count("uninvited_took") == 1 && Uninvited.walker(p.getUuid()) == null);
            check("and he will be back, three to five sleeps on", ahead >= Uninvited.EVERY_MIN && ahead < Uninvited.EVERY_MIN + Uninvited.EVERY_SPAN);
            // the morning of one who has been robbed
            gifts = d.count("gifts");
            d.earned.clear();
            Gifts.onWake(p, d, true, true, true, false);
            check("there is no calm in the morning for one whose memory is in another's hands", d.count("gifts") == gifts && d.gifts.isEmpty());
            rise();
            clearNotes();
            Uninvited.forced = null;
            sleeps = d.count("sleeps_begun");
            Uninvited.putOff(d, 50);
            lie();
        });
        after(30, () -> {
            Dreamer d = d();
            String kind = Uninvited.stolen(d).getCompound(0).getString("Kind");
            body = Uninvited.body(p.getUuid());
            check("the next night the memory he took is not in the dream, and he sleeps at his camp again though he does not come", shards(kind).isEmpty() && body != null && Slumber.sleeps(body)
                && Uninvited.walker(p.getUuid()) == null && shards(kind.equals(PlayerDreams.BED) ? PlayerDreams.KILLS : PlayerDreams.BED).size() == 1);
            // ---- out onto the plane, where his rift hangs
            Plane.enter(p, d);
        });
        after(70, () -> {
            if (body == null) {
                ok = false;
                return;
            }
            rift = Plane.riftOf(plane, body.getUuid(), RiftEntity.TO_DREAM);
            ok = rift != null;
            Dreamrift.LOG.info("SELFTEST note: his body at " + body.getBlockPos() + " in " + body.getWorld().getRegistryKey().getValue() + ", his rift " + (rift == null ? null : rift.getBlockPos()) + ", walker at " + p.getBlockPos() + " island near " + com.windykindy49.dreamrift.plane.PlaneField.islands(body.getBlockX() - 20, body.getBlockZ() - 20, body.getBlockX() + 20, body.getBlockZ() + 20));
            check("over his sleeping body a rift hangs on the plane, like over any sleeper, and it bears his name", ok && Math.abs(rift.getX() - body.getX()) < 1.5 && Math.abs(rift.getZ() - body.getZ()) < 1.5
                && Plane.nameOf(server, body.getUuid()).getString().equals(body.getType().getName().getString()));
            if (!ok) {
                return;
            }
            p.teleport(plane, rift.getX() + 1.5, rift.getY(), rift.getZ(), 0.0F, 0.0F);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.DREAM_SPINDLE));
            Plane.step(p, rift);
        });
        after(12, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            List<UninvitedEntity> keepers = DevSelfTest.inPlot(UninvitedEntity.class);
            List<MemoryShardEntity> lying = DevSelfTest.inPlot(MemoryShardEntity.class);
            MemoryShardEntity mine = null, bundle = null;
            for (MemoryShardEntity s : lying) {
                if (s.getData().getBoolean("Stolen")) {
                    mine = s;
                } else if (s.getData().getBoolean("Bundle")) {
                    bundle = s;
                }
            }
            check("with a spindle one steps through it into his dream: he sits there, and by him lie the memory he took and his bundle", Uninvited.inHis(d) && DreamWorld.isDreamWorld(p.getWorld())
                && keepers.size() == 1 && keepers.get(0).getMode() == UninvitedEntity.KEEPER && mine != null && bundle != null && p.getUuid().equals(mine.getData().getUuid("OwnerId")));
            if (mine == null || bundle == null) {
                ok = false;
                return;
            }
            String kind = mine.getKind();
            p.getInventory().clear();
            PlayerDreams.touch(p, mine);
            check("one's own memory is taken back with a touch, and is one's own again", mine.isRemoved() && !Uninvited.robbed(d) && !Uninvited.holds(d, kind) && d.count("uninvited_recovered") == 1
                && countItem(ModItems.MEMORY_SHARD) == 0);
            PlayerDreams.touch(p, bundle);
            boolean scrap = false;
            for (int i = 0; i < p.getInventory().size(); i++) {
                scrap |= p.getInventory().getStack(i).isOf(ModItems.DREAM_FRAGMENT) && DreamFragmentItem.mob(p.getInventory().getStack(i)) != null;
            }
            check("his bundle is what he has had of others: dreams, and a scrap of someone's dream; and it is there once", bundle.isRemoved() && countItem(ModItems.DREAM) == Uninvited.BUNDLE_DREAMS
                && scrap && d.count("uninvited_bundles") == 1);
            // answered in kind
            int before = Uninvited.next(d);
            Uninvited.putOff(d, 0);
            d.memory.getCompound("uninvited").putInt("next", d.count("sleeps_begun") + 1);
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.NIGHTMARE_SEED, 2));
            ModItems.NIGHTMARE_SEED.use(dreams, p, Hand.MAIN_HAND);
            int ahead = Uninvited.next(d) - d.count("sleeps_begun");
            boolean first = p.getMainHandStack().getCount() == 1 && ahead >= Uninvited.SEED_AWAY;
            ModItems.NIGHTMARE_SEED.use(dreams, p, Hand.MAIN_HAND);
            check("a seed of nightmare left in his dream keeps him away for eight sleeps and more; a second one has nowhere to go", first && p.getMainHandStack().getCount() == 1
                && d.count("uninvited_seeded") == 1 && before > 0);
            p.getInventory().clear();
            // with nothing of the host's in his hands, the morning is calm again
            rise();
            gifts = d.count("gifts");
            d.earned.clear();
            Gifts.onWake(p, d, true, true, true, false);
            check("with the memory back the morning is calm", d.count("gifts") == gifts + 1);
            clearNotes();
        });
        after(30, () -> {
            check("with nothing of the host's in his hands and no visit due he does not lie at his camp", Uninvited.body(p.getUuid()) == null);
            // ---- caught in the act
            Uninvited.forced = 20;
            Uninvited.forcedSeed = false;
            lie();
        });
        after(40, () -> {
            walker = Uninvited.walker(p.getUuid());
            ok = walker != null;
            check("he comes again", ok);
            hurry();
        });
        after(6, () -> hurry());
        after(4, () -> {
            if (!ok) {
                return;
            }
            String kind = walker.quarryKind();
            boolean had = walker.isCarrying() && shards(kind).isEmpty();
            p.getInventory().clear();
            Uninvited.dropsShard = false;
            walker.damage(p.getDamageSources().playerAttack(p), 1.0F);
            Uninvited.dropsShard = null;
            List<ItemEntity> dropped = dreams.getEntitiesByClass(ItemEntity.class, new Box(walker.getBlockPos()).expand(3.0), i -> i.getStack().isOf(ModItems.DREAM));
            int n = dropped.stream().mapToInt(i -> i.getStack().getCount()).sum();
            check("one blow from the host, and he drops the memory where it lay and dreams with it, and runs", had && walker.getState() == UninvitedEntity.FLEEING && !walker.isCarrying()
                && shards(kind).size() == 1 && n >= Uninvited.CAUGHT_DREAMS && n <= Uninvited.CAUGHT_DREAMS + Uninvited.CAUGHT_SPAN - 1 && d().count("uninvited_caught") == 1 && walker.getHealth() == walker.getMaxHealth());
            dropped.forEach(ItemEntity::discard);
        });
        after(UninvitedEntity.FLEE_TICKS + 6, () -> {
            if (!ok) {
                return;
            }
            check("he is gone with nothing, and the morning has nothing to tell of a theft", walker.isRemoved() && !Uninvited.robbed(d()) && !noted("taken.bed") && !noted("taken.kills"));
            rise();
            clearNotes();
            // ---- he comes with a seed
            Uninvited.forced = 20;
            Uninvited.forcedSeed = true;
            lie();
        });
        after(40, () -> {
            walker = Uninvited.walker(p.getUuid());
            ok = walker != null;
            BlockPos o = DreamWorld.origin(d().plot);
            BlockPos goal = ok ? walker.path().get(walker.path().size() - 1) : o;
            double far = Math.sqrt(goal.getSquaredDistance(o.getX(), goal.getY(), o.getZ()));
            check("coming with a seed he makes for the bed, by a way that can be walked", ok && walker.wantsSeed() && walkable(walker.path()) && far <= 3.5 && far >= 1.0);
            hurry();
        });
        after(6, () -> hurry());
        after(4, () -> {
            if (ok) {
                check("he leaves it by the bed", walker.hasPlanted() && walker.getState() == UninvitedEntity.LEAVING && !d().badDream);
            }
            hurry();
        });
        after(UninvitedEntity.LINGER_TICKS + 8, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("and when he has got away the seed has taken: the host's next dream is a nightmare, and the morning says so", walker.isRemoved() && d.badDream && !d.badRule.isEmpty()
                && noted("seed") && d.count("uninvited_seeds") == 1 && !Uninvited.robbed(d));
            d.badDream = false;
            d.badRule = "";
            rise();
            clearNotes();
            // the same, with a night light by the bed
            bedside(ModBlocks.NIGHT_LIGHT);
            lie();
        });
        after(40, () -> {
            walker = Uninvited.walker(p.getUuid());
            ok = walker != null;
            hurry();
        });
        after(6, () -> hurry());
        after(4, () -> hurry());
        after(UninvitedEntity.LINGER_TICKS + 8, () -> {
            Dreamer d = d();
            check("a night light by the bed keeps his seed from taking", ok && walker.isRemoved() && !d.badDream && noted("uninvited_seed_failed") && !noted("seed") && d.count("uninvited_seeds") == 1);
            rise();
            clearNotes();
            bedside(null);
            // ---- the dream catcher
            bedside(ModBlocks.DREAM_CATCHER);
            Uninvited.forcedSeed = false;
            lie();
        });
        after(45, () -> {
            Dreamer d = d();
            int ahead = Uninvited.next(d) - d.count("sleeps_begun");
            check("a dream catcher by the bed turns him back at the rift: he is not in the dream, and the morning tells of it", PlayerDreams.sealed(server, d) && Uninvited.walker(p.getUuid()) == null
                && noted("uninvited_turned") && d.count("uninvited_turned") == 1 && ahead >= Uninvited.EVERY_MIN && shards(PlayerDreams.BED).size() == 1 && shards(PlayerDreams.KILLS).size() == 1);
            rise();
            clearNotes();
            bedside(null);
            // ---- the rag guardian
            bedside(ModBlocks.RAG_GUARDIAN);
            lie();
        });
        after(40, () -> {
            walker = Uninvited.walker(p.getUuid());
            ok = walker != null && !DevSelfTest.inPlot(RagGuardianEntity.class).isEmpty();
            check("with a rag guardian by the bed the doll walks in the dream, and he comes all the same", ok && BedsideBlocks.near(ow, home, BedsideBlocks.RagGuardian.class));
        });
        after(250, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            List<RagGuardianEntity> dolls = DevSelfTest.inPlot(RagGuardianEntity.class);
            Dreamrift.LOG.info("SELFTEST note: the doll rang his nerve to " + walker.nerveLost() + " of " + UninvitedEntity.NERVE + "; he is " + (walker.isRemoved() ? "gone" : "state " + walker.getState()));
            check("the doll comes to his heels and rings till his nerve goes: he runs with nothing, and the morning tells of it", walker.isRemoved() && !Uninvited.robbed(d) && noted("uninvited_rung")
                && d.count("uninvited_rung") == 1 && shards(PlayerDreams.BED).size() == 1 && shards(PlayerDreams.KILLS).size() == 1 && !dolls.isEmpty());
            rise();
            clearNotes();
            bedside(null);
            // ---- neighbourly rules
            Rules.set(Rules.Mode.NEIGHBOURLY);
            Uninvited.forcedSeed = null;
            lie();
        });
        after(40, () -> {
            if (Uninvited.walker(p.getUuid()) == null) {
                // (what he may come for tonight lies where he cannot get to it: then he does not come, and that is as it should be. Another night)
                Dreamrift.LOG.info("SELFTEST note: he has not come: " + Uninvited.kept);
                rise();
                lie();
                DevSelfTest.still(() -> Uninvited.walker(p.getUuid()) != null);
            }
        });
        after(1, () -> {
            walker = Uninvited.walker(p.getUuid());
            ok = walker != null;
            check("under neighbourly rules he comes only for a memory that gives nothing away, and brings no seed", ok && walker.quarryKind().equals(PlayerDreams.KILLS) && !walker.wantsSeed());
            // the host wakes with him in the dream
            hurry();
        });
        after(6, () -> hurry());
        after(4, () -> {
            boolean carrying = ok && walker.isCarrying();
            rise();
            check("the host wakes while he has the shard in his hand: he is out of the dream, and has nothing", carrying && walker.isRemoved() && !Uninvited.robbed(d()) && !noted("taken.kills"));
            clearNotes();
            Rules.set(Rules.Mode.WAR);
            // ---- his body is roused in the waking world
            NbtCompound stolen = new NbtCompound();
            stolen.putString("Kind", PlayerDreams.KILLS);
            stolen.putString("Owner", "Dreamer");
            stolen.putUuid("OwnerId", p.getUuid());
            NbtList list = new NbtList();
            list.add(stolen);
            d().memory.getCompound("uninvited").put("stolen", list);
            Uninvited.forced = null;
            Uninvited.putOff(d(), 50);
            lie();
        });
        after(30, () -> {
            body = Uninvited.body(p.getUuid());
            ok = body != null;
            check("robbed, the host sleeps, and he lies at his camp", ok && Uninvited.robbed(d()) && shards(PlayerDreams.KILLS).isEmpty());
            if (ok) {
                Slumber.rouse(body);
            }
        });
        after(4, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            List<ItemEntity> dropped = ow.getEntitiesByClass(ItemEntity.class, new Box(body.getBlockPos()).expand(3.0), i -> i.getStack().isOf(ModItems.DREAM));
            check("roused in the waking world he is gone, and all he carried off is its owner's again", body.isRemoved() && !Uninvited.robbed(d) && d.count("uninvited_woken") == 1
                && Uninvited.body(p.getUuid()) == null && !dropped.isEmpty());
            int ahead = Uninvited.next(d) - d.count("sleeps_begun");
            check("after that he is in no hurry to come back", ahead >= Uninvited.EVERY_MIN + Uninvited.WOKEN_AWAY);
            dropped.forEach(ItemEntity::discard);
            rise();
            clearNotes();

            // ---------------------------------------------------------------- a dream about you
            p.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
            sword.setCustomName(net.minecraft.text.Text.literal("Secret"));
            p.setStackInHand(Hand.MAIN_HAND, sword);
            villager = EntityType.VILLAGER.create(ow);
            villager.refreshPositionAndAngles(home.getX() + 4.5, Y, home.getZ() + 3.5, 0.0F, 0.0F);
            villager.setAiDisabled(true);
            ow.spawnEntity(villager);
            cow = EntityType.COW.create(ow);
            cow.refreshPositionAndAngles(home.getX() + 5.5, Y, home.getZ() - 3.5, 0.0F, 0.0F);
            cow.setAiDisabled(true);
            ow.spawnEntity(cow);
            DreamLife.onTraded(p, villager);
            cow.damage(p.getDamageSources().playerAttack(p), 1.0F);
            List<NbtCompound> v = Figures.rememberedBy(server, villager.getUuid()), c = Figures.rememberedBy(server, cow.getUuid());
            ItemStack held = v.isEmpty() ? ItemStack.EMPTY : ItemStack.fromNbt(v.get(0).getList("gear", NbtElement.COMPOUND_TYPE).getCompound(4));
            check("a villager remembers whom it traded with, a beast who struck it: as they were, in what they wore and with what they held, but not what was written on it",
                v.size() == 1 && v.get(0).getString("how").equals(Figures.TRADED) && v.get(0).getUuid("id").equals(p.getUuid()) && held.isOf(Items.DIAMOND_SWORD) && !held.hasCustomName()
                    && c.size() == 1 && c.get(0).getString("how").equals(Figures.FOUGHT));
            cow.kill();
        });
        after(25, () -> {
            check("a creature that has died remembers no one", Figures.rememberedBy(server, cow.getUuid()).isEmpty() && !DreamerState.of(server).meetings.contains(cow.getUuid().toString()));
            // the world keeps such memories for so many creatures and no more
            NbtCompound all = DreamerState.of(server).meetings;
            for (int i = 0; i < Figures.MOBS + 10; i++) {
                CowEntity one = EntityType.COW.create(ow);
                Figures.rememberMob(one, p, Figures.FOUGHT);
            }
            check("the world keeps the memories of a hundred creatures or so, and lets the oldest go", all.getSize() == Figures.MOBS);
            CowEntity newest = EntityType.COW.create(ow);
            Figures.rememberMob(newest, p, Figures.TRADED);
            check("and the newest is never the one let go", all.getSize() == Figures.MOBS && all.contains(newest.getUuid().toString()));
            DreamerState.of(server).meetings = new NbtCompound();
            Figures.rememberMob(villager, p, Figures.TRADED);
            // into the villager's dream
            Slumber.sleep(villager, 6000);
            p.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
            p.getInventory().clear();
            p.teleport(ow, villager.getX() + 1.0, Y, villager.getZ(), 0.0F, 0.0F);
            SleepManager.fallAsleep(p, false, villager);
        });
        after(12, () -> {
            Dreamer d = d();
            List<FigureEntity> figures = DevSelfTest.inPlot(FigureEntity.class);
            ok = figures.size() == 1;
            FigureEntity f = ok ? figures.get(0) : null;
            check("in the dream of the villager one traded with stands one's own figure, as the villager remembers one: helmet on, sword in hand", ok && p.getUuid().equals(f.getWho())
                && f.getHow().equals(Figures.TRADED) && f.getEquippedStack(EquipmentSlot.HEAD).isOf(Items.IRON_HELMET) && f.getMainHandStack().isOf(Items.DIAMOND_SWORD) && f.hasCustomName()
                && SleepManager.isDreaming(p) && !d.hostType.isEmpty());
            if (!ok) {
                return;
            }
            BlockPos at = f.getBlockPos();
            check("it stands where one can stand", open(at) && open(at.up()) && !open(at.down()));
            f.interact(p, Hand.MAIN_HAND);
            int first = countItem(ModItems.DREAM);
            f.interact(p, Hand.MAIN_HAND);
            check("touched, it gives a little of oneself back: four dreams, once for each one who remembers", first == Figures.REWARD && countItem(ModItems.DREAM) == Figures.REWARD
                && d.count("figures_met") == 1 && Sonnik.knows(d, "dream_of_you"));
            p.getInventory().clear();
            rise();
            villager.discard();
            // ---- between players
            q = DevSelfTest.fake(server, "Rememberer");
            DreamerState.of(q).awakened = true;
            q.teleport(ow, home.getX() + 3.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            q.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE));
            p.clearStatusEffects();
            // (a player made for the tests cannot be struck: what a blow between players does is done here by hand; the blow itself is tried on the cow above)
            Figures.remember(DreamerState.of(q), p, Figures.FOUGHT);
            Figures.remember(d, q, Figures.FOUGHT);
            Figures.remember(d, q, Figures.FOUGHT);
            List<NbtCompound> mine = Figures.remembered(server, d), theirs = Figures.remembered(server, DreamerState.of(q));
            check("two players who have fought remember one another, once however many blows there were", mine.size() == 1 && mine.get(0).getUuid("id").equals(q.getUuid()) && mine.get(0).getString("how").equals(Figures.FOUGHT)
                && theirs.size() == 1 && theirs.get(0).getUuid("id").equals(p.getUuid()));
            q.networkHandler.onDisconnected(net.minecraft.text.Text.literal("done"));
            lie();
        });
        after(20, () -> {
            Dreamer d = d();
            List<FigureEntity> figures = DevSelfTest.inPlot(FigureEntity.class);
            ok = figures.size() == 1;
            FigureEntity f = ok ? figures.get(0) : null;
            check("in one's own dream stands the one remembered, in what they wore, on a spot of the room one can walk to", ok && f.getHow().equals(Figures.FOUGHT)
                && f.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.GOLDEN_CHESTPLATE) && f.getWhoName().equals("Rememberer") && open(f.getBlockPos()) && !open(f.getBlockPos().down()));
            if (ok) {
                p.getInventory().clear();
                f.interact(p, Hand.MAIN_HAND);
                check("the one who remembers gets nothing out of their own memory", countItem(ModItems.DREAM) == 0 && d.count("figures_met") == 1);
            }
            rise();
            // a memory fades
            NbtList met = d.memory.getList("met", NbtElement.COMPOUND_TYPE);
            met.getCompound(0).putLong("t", server.getOverworld().getTime() - Figures.PLAYER_REMEMBERS - 10L);
            check("a player keeps such a memory for a week and no longer", Figures.remembered(server, d).isEmpty());
            lie();
        });
        after(20, () -> {
            check("and then no one stands in the dream", DevSelfTest.inPlot(FigureEntity.class).isEmpty());
            // ---- the morning after a night with a stranger in it: nothing is said, the book has it
            NbtList notes = new NbtList();
            for (String what : new String[]{"guest", "taken.visit", "seed", "uninvited_rung", "guest"}) {
                notes.add(net.minecraft.nbt.NbtString.of(what));
            }
            d().memory.put("notes", notes);
            d().known.add("read.guests");
            rise();
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(ModItems.SONNIK));
            check("what went on in the night is written in the dream book, each thing once", com.windykindy49.dreamrift.core.PlayerDreams.lastNight(d()) != null
                && d().memory.getList("last_night", NbtElement.STRING_TYPE).size() == (com.windykindy49.dreamrift.core.Rules.get(com.windykindy49.dreamrift.core.Rules.Row.NOTICE).equals("guest") ? 4 : 3)
                && !d().memory.contains("notes"));
            check("and its chapter is as new to its reader as it was at first", !d().known.contains("read.guests") && Sonnik.knows(d(), "guests"));
        });
        after(45, () -> {
            check("a ribbon hangs out of the book in the pocket", p.getInventory().containsAny(s -> s.isOf(ModItems.SONNIK) && s.hasNbt() && s.getNbt().getBoolean(Sonnik.RIBBON)));
            Sonnik.open(p);
            check("and is gone once the book is opened", p.getInventory().containsAny(s -> s.isOf(ModItems.SONNIK) && !s.hasNbt()));
            // ---- put back
            Uninvited.reset();
            Dreamer d = d();
            d.memory = new NbtCompound();
            d.fullSleeps = fullBefore;
            DreamerState.of(server).meetings = new NbtCompound();
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
        });
    }
}
