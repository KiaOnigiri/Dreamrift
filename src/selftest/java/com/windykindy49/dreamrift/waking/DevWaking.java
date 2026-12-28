package com.windykindy49.dreamrift.waking;

import static com.windykindy49.dreamrift.DevWakingDoor.after;
import static com.windykindy49.dreamrift.DevWakingDoor.check;
import static com.windykindy49.dreamrift.DevWakingDoor.night;
import static com.windykindy49.dreamrift.DevWakingDoor.note;

import com.windykindy49.dreamrift.DevWakingDoor;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.village.VillagerProfession;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The checks of the chapter of false awakenings. w1: the coin, the way in and out, and that nothing real is ever touched. */
public final class DevWaking {
    static ServerPlayerEntity p;
    static ServerWorld ow;
    static DevHome home;
    static java.util.Map<BlockPos, String> print;
    static String pockets, ender;
    static int level, broken;

    private DevWaking() {
    }

    /** A sitting that has been gone through says so: whoever reads the count of checks sees that it was among them. */
    private static void done(String which) {
        after(1, () -> note("gone through " + which));
    }

    public static void script(MinecraftServer server, Set<String> skip) {
        if (Boolean.getBoolean("dreamrift.waking.fish")) {
            DevLate.fish(server);
            return;
        }
        if (Boolean.getBoolean("dreamrift.waking.balance")) {
            DevBalance.run(server);
            return;
        }
        if (!skip.contains("w1")) {
            first(server);
            done("w1");
        }
        if (!skip.contains("w2")) {
            oddities(server);
            done("w2");
        }
        if (!skip.contains("w3")) {
            DevScenes.yesterday(server);
            done("w3");
        }
        if (!skip.contains("w4")) {
            DevScenes.dayOff(server);
            done("w4");
        }
        if (!skip.contains("w5")) {
            DevScenes.insideOut(server);
            done("w5");
        }
        if (!skip.contains("w6")) {
            DevScenes.twice(server);
            done("w6");
        }
        if (!skip.contains("w7")) {
            DevHindrance.tenth(server);
            done("w7");
        }
        if (!skip.contains("w8")) {
            DevHindrance.eater(server);
            done("w8");
        }
        if (!skip.contains("w9")) {
            DevHindrance.mask(server);
            done("w9");
        }
        if (!skip.contains("w10")) {
            DevHindrance.switched(server);
            done("w10");
        }
        if (!skip.contains("w11")) {
            DevScenes.written(server);
            done("w11");
        }
        if (!skip.contains("w12")) {
            DevApart.nights(server);
            done("w12");
        }
        if (!skip.contains("w13")) {
            DevLate.nobody(server);
            done("w13");
        }
        if (!skip.contains("w14")) {
            DevLate.eyes(server);
            done("w14");
        }
        if (!skip.contains("w15")) {
            DevLate.table(server);
            done("w15");
        }
        if (!skip.contains("w16")) {
            DevGuard.guard(server);
            done("w16");
        }
        if (!skip.contains("w17")) {
            DevGuard.errands(server);
            done("w17");
        }
        if (!skip.contains("w18")) {
            DevGuest.together(server);
            done("w18");
        }
    }

    static Dreamer d() {
        return DreamerState.of(p);
    }

    private static NbtList before;

    /** Gives the player of the script back what the other sittings count on. */
    static void end() {
        long mean = Morning.spent / Math.max(1L, Morning.counted);
        note("the chapter took " + mean + " millionths of a second of a tick on the average and " + Morning.longest + " at the most (" + Morning.longestAt + "), over " + Morning.counted + " ticks; to come to a morning " + Morning.came + ", to go out of one " + Morning.left);
        if (Morning.slow != null && !Morning.slow.isEmpty()) {
            note("the ticks of more than four thousandths: " + Morning.slow);
        }
        AWAKE.forEach((world, all) -> all.forEach(c -> world.setChunkForced(c.x, c.z, false)));
        AWAKE.clear();
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        p.getInventory().clear();
        p.getInventory().readNbt(before);
        before = null;
        Morning.SECOND_ONE_IN = second;
        p.setExperienceLevel(0);
        p.clearStatusEffects();
        ow.getGameRules().get(net.minecraft.world.GameRules.RANDOM_TICK_SPEED).set(3, p.getServer());
        ow.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_GRIEFING).set(true, p.getServer());
    }

    private static int second = 2;
    private static final java.util.UUID[] extra = new java.util.UUID[2];

    static final boolean LIVE = Boolean.getBoolean("dreamrift.waking.live");

    static void begin() {
        p = DevWakingDoor.player();
        ow = DevWakingDoor.overworld();
        // nothing grows and nothing spreads while the house is watched for changes
        ow.getGameRules().get(net.minecraft.world.GameRules.RANDOM_TICK_SPEED).set(0, p.getServer());
        ow.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_GRIEFING).set(false, p.getServer());
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        // (a sitting may begin more than once: what was there before the first time is what is to be there after it)
        boolean first = before == null;
        if (first) {
            before = p.getInventory().writeNbt(new NbtList());
        }
        // a morning is settled aside from the game's thread; here the game waits for it, so that it is always there at the same step
        // (with -Ddreamrift.waking.live=true it does not, and what a tick costs here is what it costs in the game)
        Morning.waits = !LIVE;
        Morning.spent = Morning.longest = Morning.counted = Morning.left = 0L;
        Morning.slow = LIVE ? new java.util.ArrayList<>() : null;
        java.lang.management.ThreadMXBean threads = java.lang.management.ManagementFactory.getThreadMXBean();
        if (threads.isCurrentThreadCpuTimeSupported()) {
            Morning.clock = threads::getCurrentThreadCpuTime;
        }
        // whether a second morning follows is left to chance in the game, and to nobody here
        second = first ? Morning.SECOND_ONE_IN : second;
        Morning.SECOND_ONE_IN = 0;
        p.clearStatusEffects();
        p.setHealth(20.0F);
        if (home == null) {
            // (a field on all sides of the house, where the world is not flat; the yard of the first sittings beside it is let be)
            for (int[] f : new int[][]{{-48, -48, 39}, {20, -37, 28}, {-37, 20, 28}}) {
                com.windykindy49.dreamrift.guard.watch.WatchTest1.level(ow, new BlockPos(f[0], DevWakingDoor.ground(), f[1]), f[2]);
            }
            home = DevHome.build(ow, new BlockPos(-32, DevWakingDoor.ground(), -34));
        }
    }

    private static final java.util.Map<ServerWorld, java.util.Set<net.minecraft.util.math.ChunkPos>> AWAKE = new java.util.HashMap<>();

    /** Keeps this piece of a world awake till the sitting is over, and waits for it: a server that is hurried on makes its ticks faster than its land. */
    static void awake(ServerWorld world, BlockPos from, BlockPos to) {
        int x0 = Math.min(from.getX(), to.getX()) >> 4, x1 = Math.max(from.getX(), to.getX()) >> 4, z0 = Math.min(from.getZ(), to.getZ()) >> 4, z1 = Math.max(from.getZ(), to.getZ()) >> 4;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                if (world.setChunkForced(x, z, true)) {
                    AWAKE.computeIfAbsent(world, w -> new java.util.HashSet<>()).add(new net.minecraft.util.math.ChunkPos(x, z));
                }
            }
        }
        for (int x = x0 - 2; x <= x1 + 2; x++) {
            for (int z = z0 - 2; z <= z1 + 2; z++) {
                world.getChunk(x, z);
            }
        }
    }

    /** Night first, and only then to bed: the game lets nobody sleep in the moment the sun is put out. */
    static void sleep() {
        after(3, DevWakingDoor::night);
        after(3, DevWaking::lieDown);
    }

    /**
     * So many ticks after one has lain down, and not before the morning that is being made ready is ready. A server that has stood still for a while makes the ticks it owes one after another, and the
     * land of the dream is not laid out any faster for that: here it is waited for by the clock. In the game nobody waits, and one wakes in earnest.
     */
    static void laidOut(int ticks, Runnable run) {
        after(ticks, () -> {
            MinecraftServer server = ow.getServer();
            long till = System.nanoTime() + 30_000_000_000L;
            for (Morning m = Morning.of(p.getUuid()); m != null && (m.state == Morning.LOOKING || m.state == Morning.SETTLING) && System.nanoTime() < till; m = Morning.of(p.getUuid())) {
                for (ServerWorld w : server.getWorlds()) {
                    for (int i = 0; i < 64 && w.getChunkManager().executeQueuedTasks(); i++) {
                    }
                }
                Morning.tick(server);
                java.util.concurrent.locks.LockSupport.parkNanos(1_000_000L);
            }
            run.run();
        });
    }

    static void lieDown() {
        p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        p.teleport(ow, home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 0.5, 90.0F, 0.0F);
        p.trySleep(home.head);
    }

    static ActionResult use(net.minecraft.world.World world, BlockPos at) {
        return UseBlockCallback.EVENT.invoker().interact(p, world, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(at), Direction.UP, at, false));
    }

    /** Whether the home in the waking world is to the last block and the last thing in a chest what it was. */
    static boolean untouched() {
        String changed = home.changed(print);
        if (!changed.isEmpty()) {
            note("changed in the waking world: " + changed);
        }
        return changed.isEmpty();
    }

    static String pockets() {
        return p.getInventory().writeNbt(new NbtList()).toString();
    }

    static void hand(ItemStack stack) {
        p.getInventory().selectedSlot = 8;
        p.getInventory().setStack(8, stack);
    }

    private static int stone() {
        return p.getStatHandler().getStat(Stats.MINED.getOrCreateStat(Blocks.OAK_PLANKS));
    }

    private static void first(MinecraftServer server) {
        after(5, () -> {
            begin();
            d().bump(MidnightItems.WINS, 1);
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(Items.DIAMOND, 7));
            p.getInventory().insertStack(new ItemStack(ModItems.SONNIK));
            ItemStack vial = new ItemStack(ModItems.DREAM_VIAL);
            com.windykindy49.dreamrift.item.DreamVialItem.setDreams(vial, 20);
            p.getInventory().insertStack(vial);
            p.getEnderChestInventory().clear();
            p.getEnderChestInventory().setStack(3, new ItemStack(Items.NETHERITE_INGOT, 2));
            p.setExperienceLevel(11);
            check("the world of false mornings is there and empty", () -> WakingWorld.world(server) != null && WakingWorld.world(server).getPlayers().isEmpty() && Waking.open(d()) && WakingData.coin(d()) == WakingData.NONE);
        });
        sleep();
        laidOut(125, () -> {
            check("asleep by the headboard", () -> SleepManager.isDreaming(p));
            check("with no coin nothing is made ready", () -> Morning.of(p.getUuid()) == null);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            check("the first waking after the Terror is a true one", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow);
            check("and a coin stands on the pillow", () -> WakingData.coin(d()) == WakingData.ON_PILLOW && home.head.equals(WakingData.coinBed(d())) && !ow.getEntitiesByType(WakingThings.COIN_ENTITY, e -> e.pose() == WakingCoinEntity.PILLOW).isEmpty());
        });
        sleep();
        laidOut(125, () -> {
            check("while it stands there and is not touched every waking is a true one", () -> SleepManager.isDreaming(p) && Morning.of(p.getUuid()) == null);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            check("the second too", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow);
            p.getInventory().selectedSlot = 8;
            WakingCoinEntity coin = ow.getEntitiesByType(WakingThings.COIN_ENTITY, e -> true).get(0);
            coin.interact(p, Hand.MAIN_HAND);
            check("one takes it", () -> p.getMainHandStack().isOf(WakingThings.COIN) && WakingData.coin(d()) == WakingData.TAKEN && coin.isRemoved());
            p.teleport(ow, home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 0.5, 90.0F, 0.0F);
            check("and lays it under the pillow", () -> use(ow, home.foot) == ActionResult.SUCCESS && WakingData.coin(d()) == WakingData.UNDER && home.head.equals(WakingData.coinBed(d())) && p.getMainHandStack().isEmpty());
            p.setSneaking(true);
            check("with an empty hand, crouching, one takes it out again", () -> use(ow, home.head) == ActionResult.SUCCESS && p.getMainHandStack().isOf(WakingThings.COIN) && WakingData.coin(d()) == WakingData.TAKEN);
            p.getInventory().setStack(8, ItemStack.EMPTY);
            int serial = WakingData.serial(d());
            check("one that is lost is found under one's pillow again, and the lost one is a coin no longer", () -> use(ow, home.head) == ActionResult.SUCCESS && p.getMainHandStack().isOf(WakingThings.COIN) && WakingData.serial(d()) == serial + 1);
            p.setSneaking(false);
            use(ow, home.head);
            check("it lies under the pillow", () -> WakingData.coin(d()) == WakingData.UNDER);
        });
        after(5, () -> print = home.print());
        sleep();
        laidOut(125, () -> {
            Morning m = Morning.of(p.getUuid());
            check("with the coin under the pillow the home is looked over while one dreams", () -> m != null && m.state == Morning.READY && m.home.housed() && m.home.doors.size() == 2 && m.home.windows.size() >= 6);
            if (m != null && m.home != null) {
                java.util.Map<Integer, Integer> byY = new java.util.TreeMap<>();
                m.home.rooms.forEach(q -> byY.merge(q.getY() - home.o.getY(), 1, Integer::sum));
                note("home: from " + m.home.low.subtract(home.o) + " to " + m.home.high.subtract(home.o) + " by height " + byY);
                note("home: rooms " + m.home.rooms.size() + " floor " + m.home.floor.size() + " walls " + m.home.walls.size() + " doors " + m.home.doors + " windows " + m.home.windows.size() + " furniture " + m.home.furniture.size()
                    + " fences " + m.home.fences.size() + " gates " + m.home.gates.size() + " crops " + m.home.crops.size() + " trunks " + m.home.trunks.size() + " water " + m.home.water.size() + " signs " + m.home.signs.size() + " folk " + m.home.folk.size() + " odd " + m.odd.stream().map(o -> o.what.id).toList());
            }
            pockets = new net.minecraft.nbt.NbtList().toString();
        });
        after(60, () -> {
            pockets = d().realInventory.toString();
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            Morning m = Morning.of(p.getUuid());
            check("the next waking is a false one: in the world of false mornings, by the bed, and still asleep", () -> WakingWorld.is(p.getWorld()) && SleepManager.isAsleep(p) && m.state == Morning.RISEN && p.getPos().distanceTo(Vec3d.ofCenter(home.head)) < 3.0);
            // two more neighbours come in the same way as the rest: one has a trade and has not yet dealt with anybody in it; the other has none, and by the bed stands a barrel, which would make a fisherman of him
            for (int i = 0; i < 2; i++) {
                VillagerEntity one = EntityType.VILLAGER.create(ow);
                one.refreshPositionAndAngles(home.o.getX() + 3.5 + i, home.o.getY(), home.o.getZ() + 4.5, 0.0F, 0.0F);
                one.setVillagerData(one.getVillagerData().withProfession(i == 0 ? VillagerProfession.LIBRARIAN : VillagerProfession.NONE));
                NbtCompound n = new NbtCompound();
                one.saveSelfNbt(n);
                java.util.UUID id = java.util.UUID.randomUUID();
                m.come(WakingWorld.world(server), id, n);
                extra[i] = m.folk.remove(id);
            }
            check("the body sleeps on in the waking world", () -> SleepManager.body(p.getUuid()) != null && SleepManager.body(p.getUuid()).getWorld() == ow);
            check("in one's pockets is what was there, and the vial with its dreams", () -> p.getInventory().count(Items.DIAMOND) == 7 && p.getInventory().count(ModItems.DREAM_VIAL) == 1);
        });
        after(50, () -> {
            ServerWorld ww = WakingWorld.world(server);
            Morning m = Morning.of(p.getUuid());
            int same = 0, other = 0, wrong = 0;
            for (BlockPos q : BlockPos.iterate(home.o.add(-12, -3, -12), home.o.add(26, 12, 22))) {
                BlockState a = ow.getBlockState(q), b = ww.getBlockState(q.add(m.shot.shift, 0, 0));
                if (a == b) {
                    same++;
                } else if (m.shot.altered(q)) {
                    other++;
                } else {
                    wrong++;
                    if (wrong < 6) {
                        note("differs at " + q.subtract(home.o) + ": " + a + " / " + b);
                    }
                }
            }
            int w = wrong, s = same, o = other;
            note("copy: same " + s + ", changed by the dream " + o + ", otherwise different " + w);
            check("the house is one's own to the last block, but for what the dream has changed", () -> s > 20000 && w <= 12);
            check("those who live there are there", () -> m.folk.size() == 12 && m.folk.values().stream().allMatch(id -> ww.getEntity(id) != null));
            VillagerEntity trader = ww.getEntity(extra[0]) instanceof VillagerEntity v ? v : null, idle = ww.getEntity(extra[1]) instanceof VillagerEntity v ? v : null;
            note("neighbours: " + (trader == null ? null : trader.getVillagerData().getProfession()) + ", " + (idle == null ? null : idle.getVillagerData().getProfession() + " looks for work " + idle.getBrain().hasMemoryModule(MemoryModuleType.POTENTIAL_JOB_SITE)));
            check("the neighbours go about in what they wear at home: one keeps his trade, the other looks for none", () -> trader != null && trader.getVillagerData().getProfession() == VillagerProfession.LIBRARIAN
                && idle != null && idle.getVillagerData().getProfession() == VillagerProfession.NONE && !idle.getBrain().hasMemoryModule(MemoryModuleType.POTENTIAL_JOB_SITE) && !idle.getBrain().hasMemoryModule(MemoryModuleType.JOB_SITE));
            if (trader != null && idle != null) {
                trader.discard();
                idle.discard();
            }
            check("it is morning there, though it is night", () -> ww.getTimeOfDay() % 24000L < 400L && ow.getTimeOfDay() % 24000L > 12000L);
            check("what lies in one's own chest is there", () -> ww.getBlockEntity(home.chest.add(m.shot.shift, 0, 0)) instanceof ChestBlockEntity c && c.count(Items.BREAD) == 12);
            // one lays about oneself in the dream
            level = p.experienceLevel;
            broken = stone();
            for (BlockPos q : BlockPos.iterate(home.o.add(0, 1, 1), home.o.add(0, 2, 4))) {
                p.interactionManager.tryBreakBlock(q.add(m.shot.shift, 0, 0).toImmutable());
            }
            if (ww.getBlockEntity(home.chest.add(m.shot.shift, 0, 0)) instanceof ChestBlockEntity c) {
                p.getInventory().insertStack(c.removeStack(26));
            }
            p.getEnderChestInventory().setStack(3, ItemStack.EMPTY);
            p.getInventory().removeStack(0);
            p.addExperienceLevels(9);
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 6000, 3));
            p.getHungerManager().setFoodLevel(3);
            check("nothing done there is counted", () -> stone() == broken && ww.getBlockState(home.o.add(m.shot.shift, 1, 2)).isAir());
            use(ww, home.head.add(m.shot.shift, 0, 0));
            check("to lie down again is to wake for true", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && Morning.of(p.getUuid()) == null);
            check("with everything that was there and nothing from the dream", () -> p.getInventory().count(Items.DIAMOND) == 7 && p.getInventory().count(Items.EMERALD) == 0 && p.getInventory().count(ModItems.DREAM_VIAL) == 1);
            check("and in the chest of the End, and in experience, and in the blood", () -> p.getEnderChestInventory().count(Items.NETHERITE_INGOT) == 2 && p.experienceLevel == level && !p.hasStatusEffect(StatusEffects.RESISTANCE) && p.getHungerManager().getFoodLevel() > 10);
            check("the house in the waking world is as it was", DevWaking::untouched);
            check("nothing seen through is nothing gained", () -> WakingData.stage(d()) == 0 && WakingData.coin(d()) == WakingData.UNDER);
        });
        // ---- each way a sleep can end in earnest while one is in a false morning
        for (String way : new String[]{"struck", "died", "woken", "left", "broken off"}) {
            sleep();
            laidOut(125, () -> {
                level = p.experienceLevel;
                SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
                check(way + ": in a false morning again", () -> WakingWorld.is(p.getWorld()) && Morning.of(p.getUuid()).state == Morning.RISEN);
                p.getInventory().clear();
                p.getInventory().insertStack(new ItemStack(Items.NETHER_STAR, 3));
                p.getEnderChestInventory().setStack(5, new ItemStack(Items.NETHER_STAR));
                p.setExperienceLevel(40);
            });
            after(15, () -> {
                switch (way) {
                    case "struck" -> SleepManager.onBodyHit(SleepManager.body(p.getUuid()), ow.getDamageSources().generic(), 2.0F);
                    case "died" -> p.damage(p.getWorld().getDamageSources().outOfWorld(), 1000.0F);
                    case "woken" -> SleepManager.rouse(SleepManager.body(p.getUuid()));
                    case "left" -> SleepManager.wake(p, SleepManager.Wake.LEFT, 0.0F, null);
                    default -> {
                        // the server goes down in the middle of it: what the game keeps in its head is gone, what is written stays
                        Morning.drop(server, p.getUuid());
                        check("what is really one's own is written down while it lasts", () -> WakingData.peek(d()).contains("stash"));
                        SleepManager.wake(p, SleepManager.Wake.LEFT, 0.0F, null);
                    }
                }
                check(way + ": awake at once, by one's bed, with all that is one's own and nothing else", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && p.isAlive() && p.getInventory().count(Items.DIAMOND) == 7
                    && p.getInventory().count(ModItems.DREAM_VIAL) == 1 && p.getInventory().count(Items.NETHER_STAR) == 0 && p.getEnderChestInventory().count(Items.NETHER_STAR) == 0
                    && p.getEnderChestInventory().count(Items.NETHERITE_INGOT) == 2 && p.experienceLevel == level && !WakingData.peek(d()).contains("stash"));
                check(way + ": and the house untouched", DevWaking::untouched);
                p.setHealth(20.0F);
                p.clearStatusEffects();
            });
        }
        after(60, () -> check("when it is over nothing is left of it in the world of false mornings", () -> {
            int folk = 0;
            for (net.minecraft.entity.Entity e : WakingWorld.world(server).iterateEntities()) {
                folk++;
            }
            note("left there: " + folk + " creatures, " + WakingWorld.world(server).getChunkManager().getLoadedChunkCount() + " chunks");
            return folk == 0;
        }));
        after(300, () -> check("and not one chunk of it is kept or written", () -> {
            java.nio.file.Path at = net.minecraft.world.dimension.DimensionType.getSaveDirectory(WakingWorld.WORLD, server.getSavePath(net.minecraft.util.WorldSavePath.ROOT));
            long written = 0;
            for (String kind : new String[]{"region", "entities"}) {
                try (java.util.stream.Stream<java.nio.file.Path> files = java.nio.file.Files.exists(at.resolve(kind)) ? java.nio.file.Files.list(at.resolve(kind)) : java.util.stream.Stream.empty()) {
                    written += files.mapToLong(f -> f.toFile().length()).filter(n -> n > 8192).count();
                } catch (java.io.IOException e) {
                    return false;
                }
            }
            note("chunks there " + WakingWorld.world(server).getChunkManager().getLoadedChunkCount() + ", files with something in them " + written);
            return written == 0 && WakingWorld.world(server).getChunkManager().getLoadedChunkCount() == 0;
        }));
        after(5, DevWaking::end);
    }

    /** w2: every oddity can be done to a home that has everything, does something there, and is noticed by standing and looking. */
    private static void oddities(MinecraftServer server) {
        after(5, () -> {
            begin();
            HomeShot shot = shot(server);
            Home h = Home.read(shot);
            note("home of the oddities: rooms " + h.rooms.size() + " floor " + h.floor.size() + " doors " + h.doors.size() + " folk " + h.folk.size());
            check("there are more than sixty ways for a morning to be wrong", () -> Oddities.ALL.size() > 60);
            int fit = 0;
            for (Oddity o : Oddities.ALL.values()) {
                Odd made = null;
                HomeShot own = null;
                Morning m = null;
                for (int seed = 1; seed <= 6 && made == null; seed++) {
                    own = shot.again(0);
                    m = Morning.probe(p, own, seed);
                    made = o.make(m, m.home, m.random);
                }
                Odd odd = made;
                HomeShot s = own;
                boolean changed = false;
                if (odd != null) {
                    for (net.minecraft.util.math.Box b : odd.where) {
                        for (BlockPos q : BlockPos.iterate(BlockPos.ofFloored(b.minX, b.minY, b.minZ), BlockPos.ofFloored(b.maxX - 0.01, b.maxY - 0.01, b.maxZ - 0.01))) {
                            changed |= s.altered(q) && s.getBlockState(q) != s.was(q);
                        }
                    }
                }
                boolean does = changed || odd != null && (!odd.home.isEmpty() || !odd.told.isEmpty() || o.how != Oddity.How.LOOK);
                fit += odd != null ? 1 : 0;
                check("oddity " + o.id + (odd == null ? " does not fit a home that has everything" : ""), () -> odd != null && does);
            }
            int n = fit;
            check("all of them fit it", () -> n == Oddities.ALL.size());
            // three of them, a different three each time
            java.util.Set<String> chosen = new java.util.HashSet<>();
            boolean three = true;
            for (int seed = 10; seed < 40; seed++) {
                Morning m = Morning.probe(p, shot.again(0), seed);
                java.util.List<Odd> odd = Oddities.choose(m, m.home, java.util.List.copyOf(chosen), 1, 3);
                three &= odd.size() == 3 && odd.stream().map(o -> o.what.id).distinct().count() == 3;
                odd.forEach(o -> chosen.add(o.what.id));
            }
            boolean t = three;
            note("chosen in thirty mornings: " + chosen.size() + " of " + Oddities.ALL.size());
            check("each morning has three, and what was seen comes again only after what was not", () -> t && chosen.size() >= Oddities.ALL.size() - 2);
            check("a home with nothing in it can still be wrong", () -> {
                Morning m = Morning.probe(p, new HomeShot(p.getUuid(), ow, WakingWorld.world(server), new BlockPos(20, 0, 20), 1, 0, q -> true), 5);
                return Oddities.choose(m, m.home, java.util.List.of(), 1, 3).size() == 3;
            });
        });
        // the same house with a rug from wall to wall, with a little snow in it, and with a floor of slabs or of hatches
        after(5, () -> laid("on a rug from wall to wall", server, Blocks.WHITE_CARPET.getDefaultState(), null, Set.of("bed_second", "carpet_shift", "grass_indoors", "tree_indoors", "cake_bitten")));
        after(5, () -> laid("on two layers of snow", server, Blocks.SNOW.getDefaultState().with(net.minecraft.block.SnowBlock.LAYERS, 2), null, Set.of("bed_second", "carpet_shift", "grass_indoors", "tree_indoors", "cake_bitten")));
        after(5, () -> laid("on lower slabs", server, Blocks.AIR.getDefaultState(), Blocks.SPRUCE_SLAB.getDefaultState(), Set.of("carpet_shift", "grass_indoors", "tree_indoors", "cake_bitten")));
        after(5, () -> laid("on hatches", server, Blocks.AIR.getDefaultState(), Blocks.SPRUCE_TRAPDOOR.getDefaultState().with(net.minecraft.block.TrapdoorBlock.HALF, net.minecraft.block.enums.BlockHalf.TOP), Set.of("carpet_shift", "grass_indoors", "tree_indoors", "cake_bitten")));
        after(5, () -> cellar(server));
        after(5, DevWaking::end);
    }

    /** Whoever sleeps in a hole in the rock, three blocks by two, with no door: every one of the mornings has something to show there, and none comes again for ever. */
    private static void cellar(MinecraftServer server) {
        HomeShot shot = shot(server);
        for (int kind = 1; kind <= Waking.MORNINGS; kind++) {
            HomeShot s = shot.again(0);
            for (BlockPos q : BlockPos.iterate(home.head.add(-14, -3, -14), home.head.add(14, 6, 14))) {
                BlockPos in = q.subtract(home.head);
                boolean free = in.getX() >= 0 && in.getX() <= 2 && in.getZ() >= 0 && in.getZ() <= 1 && in.getY() >= 0 && in.getY() <= 1;
                if (!q.equals(home.head) && !q.equals(home.foot)) {
                    s.put(q, (free ? Blocks.AIR : Blocks.STONE).getDefaultState());
                }
            }
            Morning m = Morning.laid(p, s, kind, 40L + kind);
            note("in a hole in the rock the morning of kind " + kind + " is " + m.scene.getClass().getSimpleName());
            if (kind == 2) {
                // (a hole of three by two may be enough for a neighbour to go round in; where it is not, the morning is a plain one)
                check("where hardly anybody could go his rounds the second morning has something to show all the same, and counts as the second", () -> m.kind == 2 && m.scene.shows() && (!(m.scene instanceof PlainMorning) || m.odd.size() == 3));
            } else if (kind == 3) {
                check("where there is no door yesterday goes out through the wall by the bed", () -> m.scene instanceof Yesterday y && y.track() != null && y.door() != null);
            } else {
                check("the morning of kind " + kind + " has something to show there", () -> m.scene.shows());
            }
        }
    }

    /** Looks the home over with this on its floor, or with another floor. It is laid in the shot of it: the house itself stays as it is. */
    private static void laid(String how, MinecraftServer server, BlockState on, BlockState floor, Set<String> bare) {
        HomeShot shot = shot(server);
        Home was = Home.read(shot);
        java.util.function.LongFunction<Morning> morning = seed -> {
            HomeShot s = shot.again(0);
            for (BlockPos q : BlockPos.iterate(home.o.add(1, 0, 1), home.o.add(11, 0, 8))) {
                if ((shot.was(q).isAir() || shot.was(q).getBlock() instanceof net.minecraft.block.CarpetBlock) && !shot.was(q.down()).isAir()) {
                    s.put(q, on);
                    if (floor != null) {
                        s.put(q.down(), floor);
                    }
                }
            }
            return Morning.probe(p, s, seed);
        };
        Home h = morning.apply(1L).home;
        check(how + " the home is as large as it is, and has its doors", () -> h.rooms.size() >= was.rooms.size() && Set.copyOf(h.doors).equals(Set.copyOf(was.doors)) && h.floor.size() == was.floor.size());
        BlockPos by = Way.bedside(h, 3);
        check(how + " one stands by the bed on the floor, and not on the headboard", () -> by != null && by.getY() == home.head.getY() && by.getManhattanDistance(home.head) <= 2);
        check(how + " the way out is the door there is", () -> {
            Passage out = Passage.find(h, by, new java.util.Random(3L));
            return out != null && out.at().equals(home.door);
        });
        java.util.Set<String> less = new java.util.TreeSet<>();
        for (Oddity o : Oddities.ALL.values()) {
            boolean fits = false;
            for (long seed = 1; seed <= 6 && !fits; seed++) {
                Morning m = morning.apply(seed);
                fits = o.make(m, m.home, m.random) != null;
            }
            if (!fits) {
                less.add(o.id);
            }
        }
        note(how + " " + (Oddities.ALL.size() - less.size()) + " of " + Oddities.ALL.size() + " fit, and not " + less);
        check(how + " all is wrong that can be, but for what needs a bare floor", () -> bare.containsAll(less));
        boolean stands = true, rises = true, kept = true;
        for (long seed = 1; seed <= 6; seed++) {
            Morning m = morning.apply(seed);
            Table t = new Table();
            t.bake(m);
            for (BlockPos q : new BlockPos[]{t.table(), t.own(), t.his()}) {
                stands &= m.home.room(q) && q.getY() == home.head.getY() && m.shot.getBlockState(q.down()).isSideSolidFullSquare(m.shot, q.down(), Direction.UP);
                kept &= !t.rugs().containsKey(q) == on.isAir();
            }
            BlockPos up = Way.near(m.home, Vec3d.ofCenter(t.own()), 2);
            rises &= up != null && up.getY() == t.own().getY();
        }
        boolean a = stands, b = rises, c = kept;
        check(how + " the table stands in the house, on its floor", () -> a);
        check(how + " whoever gets up from it stands beside the chair", () -> b);
        check(how + " what lay there lies there under it", () -> c);
    }

    /** The home looked over at once, as it stands. */
    static HomeShot shot(MinecraftServer server) {
        HomeShot shot = new HomeShot(p.getUuid(), ow, WakingWorld.world(server), home.head, 6, 0, q -> true);
        for (int z = -6; z <= 6; z++) {
            for (int x = -6; x <= 6; x++) {
                ow.getChunk((home.head.getX() >> 4) + x, (home.head.getZ() >> 4) + z);
            }
        }
        for (int i = 0; i < 3 && !shot.look(ow, 500, 0L); i++) {
            note("a chunk of the home is not there yet");
        }
        return shot;
    }
}
