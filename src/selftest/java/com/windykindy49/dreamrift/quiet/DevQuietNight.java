package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;
import static com.windykindy49.dreamrift.quiet.DevQuiet.pockets;
import static com.windykindy49.dreamrift.quiet.DevQuiet.sit;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.event.GameEvent;

/** q3: a whole night by a grown man, with two who watch; another watch at the same time by a cat; and every way one can break off. Nothing is ever lost, and nothing is left hanging. */
final class DevQuietNight {
    static BlockPos a, b, chairA, chairA2, chairB;
    static ServerPlayerEntity one, two, three;
    static String[] had = new String[3];
    static VillagerEntity man;
    static CatEntity cat;
    static Duty first, second;
    static int hour, lull, dusk, strokes, most, lowest;
    static final TreeMap<Integer, TreeMap<String, Integer>> CAME = new TreeMap<>();
    static final java.util.Set<java.util.UUID> SEEN = new java.util.HashSet<>();

    private DevQuietNight() {
    }

    private static void chair(BlockPos at, Direction looks, ServerPlayerEntity owner) {
        ow.setBlockState(at, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, looks));
        ((ChairBlock.Kept)ow.getBlockEntity(at)).owner = owner.getUuid();
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            hour = Duty.HOUR;
            lull = Duty.LULL;
            dusk = Duty.EVENING;
            Duty.HOUR = 260;
            Duty.LULL = 320;
            Duty.EVENING = 100;
            Duty.spent = Duty.longest = Duty.counted = 0L;
            Duty.STEPS.clear();
            DevSelfTest.night();
            a = new BlockPos(2300, 150, 600);
            b = new BlockPos(2300, 150, 760);
            for (BlockPos at : new BlockPos[]{a, b}) {
                DevHouses.hold(ow, at, true);
                DevHouses.land(ow, at, 33);
                DevHouses.room(ow, at, true);
            }
            chairA = DevHouses.bed(ow, a.add(-1, 0, -2));
            chairA2 = a.add(-3, 0, -2);
            one = DevQuiet.guest(server, "One", a);
            two = DevQuiet.guest(server, "Two", a.add(1, 0, 1));
            three = DevQuiet.guest(server, "Three", b);
            chair(chairA, Direction.WEST, one);
            chair(chairA2, Direction.EAST, two);
            chairB = b.add(1, 0, 0);
            chair(chairB, Direction.WEST, three);
            // the first of them has sat by a cradle once, and so has the third; the second never has
            Quiet.data(DreamerState.of(one)).putInt(Quiet.CRADLES, 1);
            Quiet.data(DreamerState.of(three)).putInt(Quiet.CRADLES, 1);
            man = DevHouses.sleeper(ow, a.add(-1, 0, -2), false, VillagerProfession.TOOLSMITH);
            cat = DevHouses.cat(ow, b.add(-1, 0, 0));
            for (ServerPlayerEntity p : new ServerPlayerEntity[]{one, two, three}) {
                p.getInventory().setStack(2, new ItemStack(Items.DIAMOND, 3));
                p.getInventory().setStack(11, new ItemStack(Items.BREAD, 7));
            }
            two.getInventory().armor.set(3, new ItemStack(Items.IRON_HELMET));
            had = new String[]{pockets(one), pockets(two), pockets(three)};
        });
        after(3, () -> {
            sit(two, chairA2);
        });
        after(Duty.NODS + 30, () -> {
            check("by a chair of one's own one does not nod off beside a grown man before one has watched over a child", !in(two) && Duty.all().isEmpty());
            two.stopRiding();
            sit(one, chairA);
            sit(three, chairB);
        });
        after(20, () -> sit(two, chairA2));
        until("all three nod off", 3000, () -> in(one) && in(two) && in(three));
        after(2, () -> {
            first = Duty.of(one.getUuid());
            second = Duty.of(three.getUuid());
            check("beside one who may, one may as well: two chairs, one watch", Duty.of(two.getUuid()) == first && first.inside().size() == 2);
            check("a chair on which somebody has nodded off is taken, and the one right beside it is not", !com.windykindy49.dreamrift.quiet.entity.SeatEntity.free(ow, chairA) && com.windykindy49.dreamrift.quiet.entity.SeatEntity.free(ow, chairA.south()) && com.windykindy49.dreamrift.quiet.entity.SeatEntity.free(ow, chairA.east()));
            check("another sleeper is another watch, at another place", second != first && second.island.place != first.island.place && Duty.all().size() == 2);
            check("the one is a smith, the other a cat", first.ward.shown.kind() == WardEntity.SMITH && second.ward.shown.kind() == WardEntity.CAT && second.ward.shown.colour() == -1);
            check("a whole night has eight hours", first.hours == 8 && second.hours == 8);
            float was = second.ward.left(), mine = first.ward.left();
            ((Sleeper)first.ward).hears(3.0F, first.head());
            check("what is heard by the one is not heard by the other", second.ward.left() >= was && first.ward.left() < mine);
            BlockPos wall = first.island.dreamt(a.add(4, 0, 1)), other = second.island.dreamt(b.add(4, 0, 1));
            first.world.setBlockState(wall, Blocks.AIR.getDefaultState());
            check("nor is what is built by the one built by the other", second.world.getBlockState(other).isOf(Blocks.OAK_PLANKS));
        });
        // ---- the third has bad luck: somebody strikes their body
        after(20, () -> SleepManager.body(three.getUuid()).damage(ow.getDamageSources().generic(), 3.0F));
        after(3, () -> {
            check("whoever is struck where they sit wakes at once, and has all that is theirs", !SleepManager.isAsleep(three) && three.getWorld() == ow && pockets(three).equals(had[2]) && three.getHealth() < three.getMaxHealth());
            check("the cat sleeps on for a while", Duty.all().contains(second) && second.phase == Duty.RUNS);
            check("and is not gone, though it is nobody's, as long as somebody watches over it", cat.cannotDespawn() && !cat.isTamed());
        });
        until("and then wakes, since nobody is there", 400, () -> !Duty.all().contains(second));
        after(1, () -> check("nothing hangs about the cat", !cat.hasStatusEffect(ModEffects.SLEEP) && !cat.isInSleepingPose() && second.phase == Duty.OVER && !cat.cannotDespawn()));
        // ---- and the night goes on
        after(1, () -> {
            lowest = 100;
            check("the watch of the other two goes on", first.phase == Duty.RUNS && first.inside().size() == 2);
        });
        until("the night goes by to its fifth hour", 6000, () -> night(4));
        after(1, () -> {
            two.networkHandler.onDisconnected(Text.literal("left"));
            // (and with what they have earned by then)
            int hours = two.getInventory().count(QuietGear.HOUR);
            two.getInventory().remove(s -> s.isOf(QuietGear.HOUR), 99, two.playerScreenHandler.getCraftingInput());
            check("whoever leaves the game leaves with all that is theirs, and is paid till then: " + hours, !SleepManager.isAsleep(two) && pockets(two).equals(had[1]) && !in(two) && hours == 4);
        });
        after(3, () -> check("and the watch goes on with whoever is left", first.phase == Duty.RUNS && first.inside().size() == 1 && first.watcher(two.getUuid()) == null));
        until("and on to six in the morning, and he comes who ends the night", 7000, () -> {
            night(99);
            return first.cock != null;
        });
        after(1, () -> check("on the highest there is", first.cock.isAlive() && Daybreak.perch(first).y > first.island.here.getY() + 3.5));
        until("he crows, and comes down, and can be got the better of", 1500, () -> {
            first.ward.beset(-2.0F);
            if (first.cock.open()) {
                first.cock.damage(one.getDamageSources().playerAttack(one), 1000.0F);
            }
            return first.phase != Duty.RUNS;
        });
        after(1, () -> {
            note("who came by the hour: " + CAME + "; at the most " + most + " at a time");
            // (of the first hour only the end is counted here: those who come before the cat has woken are not)
            check("at every hour somebody came", CAME.size() == 8 && CAME.entrySet().stream().allMatch(m -> m.getValue().values().stream().mapToInt(Integer::intValue).sum() >= (m.getKey() == 0 ? 1 : 4)));
            check("all nine kinds of them", CAME.values().stream().flatMap(m -> m.keySet().stream()).distinct().count() == 9);
            check("it is won", first.well && first.phase == Duty.ENDS);
            check("whoever was still about is gone", first.foes.isEmpty());
        });
        until("one wakes on one's chair", 400, () -> !in(one));
        after(3, () -> {
            int hours = one.getInventory().count(QuietGear.HOUR);
            note("paid for it: " + hours + " hours; a trophy " + one.getInventory().count(QuietThings.TROPHY) + ", felt " + one.getInventory().count(QuietGear.FELT) + "; " + DreamerState.of(one).count(Quiet.WATCHES) + " watches, "
                + DreamerState.of(one).count(Quiet.COCKERELS) + " cockerels");
            check("every hour is paid for", hours == 8 || hours == 16);
            check("he leaves something to remember him by, and the smith the felt off his boots", one.getInventory().count(QuietThings.TROPHY) == 1 && one.getInventory().count(QuietGear.FELT) == 1);
            check("it is remembered of them", DreamerState.of(one).count(Quiet.WATCHES) == 1 && DreamerState.of(one).count(Quiet.COCKERELS) == 1);
            check("the smith is rested", Restless.well(man) && !Restless.badly(man));
            check("and the Night Watchman is there", !ow.getEntitiesByClass(com.windykindy49.dreamrift.quiet.entity.WatchmanEntity.class, new net.minecraft.util.math.Box(a).expand(40.0), e -> true).isEmpty());
            for (int i = 0; i < one.getInventory().size(); i++) {
                ItemStack s = one.getInventory().getStack(i);
                if (s.isOf(QuietGear.HOUR) || s.isOf(QuietThings.TROPHY) || s.isOf(QuietGear.FELT) || s.isOf(QuietThings.EGG_ITEM)) {
                    one.getInventory().setStack(i, ItemStack.EMPTY);
                }
            }
            check("in the morning, with all that is theirs", pockets(one).equals(had[0]) && one.getVehicle() instanceof com.windykindy49.dreamrift.quiet.entity.SeatEntity && Duty.all().isEmpty());
            check("the smith sleeps on", man.isSleeping() && !man.hasStatusEffect(ModEffects.SLEEP));
            note("a tick of it: " + Duty.spent / Math.max(1, Duty.counted) + " us on the whole, " + Duty.longest + " at the most, over " + Duty.counted + " ticks");
            note("the longest of each kind of step: " + Duty.STEPS);
            check("it asks little of the server", Duty.spent / Math.max(1, Duty.counted) < 1500);
        });
        after(150, () -> {
            check("and one does not nod off again by oneself", !SleepManager.isAsleep(one));
            one.stopRiding();
        });
        // ---- lost: the sleeper wakes
        after(2, () -> sit(one, chairA));
        until("one more night", 1500, () -> in(one));
        after(5, () -> {
            first = Duty.of(one.getUuid());
            first.ward.beset(1000.0F);
        });
        after(2, () -> check("when nothing is left of their sleep they wake", first.phase == Duty.ENDS && !first.well && first.ward.shown.mood() == WardEntity.WAKES));
        until("and so does whoever watched", 200, () -> !in(one));
        after(3, () -> {
            check("with nothing lost", pockets(one).equals(had[0]) && Duty.all().isEmpty());
            check("the smith is awake", !man.isSleeping());
            one.stopRiding();
            man.sleep(a.add(-1, 0, -2));
        });
        // ---- the server goes down in the middle of it
        after(2, () -> sit(one, chairA));
        until("and another", 1500, () -> in(one));
        after(5, () -> {
            first = Duty.of(one.getUuid());
            Duty.stop();
            check("when the server is stopped everybody is awake, with all that is theirs", !SleepManager.isAsleep(one) && !in(one) && pockets(one).equals(had[0]) && Duty.all().isEmpty());
        });
        after(3, () -> {
            one.stopRiding();
            man.sleep(a.add(-1, 0, -2));
        });
        // ---- or breaks down: nobody had time to say anything
        after(2, () -> sit(one, chairA));
        until("and one that nobody ends", 1500, () -> in(one));
        after(5, () -> {
            first = Duty.of(one.getUuid());
            // (what is in the file then: they sleep, their things are put by, and of the watch nothing is known any more)
            net.minecraft.nbt.NbtCompound written = DreamerState.of(one).write();
            first.watchers.clear();
            check("what is put by is written down", written.getCompound("memory").getCompound("quiet").contains("stash") && written.getBoolean("asleep"));
            SleepManager.wake(one, SleepManager.Wake.LEFT, 0.0F, null);
            check("after a crash one wakes with all that is one's own as well", !in(one) && pockets(one).equals(had[0]));
        });
        until("and the watch is put away", 400, () -> Duty.all().isEmpty());
        // ---- the sleeper is woken here, by day
        after(2, () -> {
            one.stopRiding();
            man.sleep(a.add(-1, 0, -2));
            sit(one, chairA);
        });
        until("the last one", 1500, () -> in(one));
        after(5, () -> man.damage(ow.getDamageSources().generic(), 1.0F));
        until("whoever wakes the sleeper here ends the watch there", 200, () -> !in(one));
        after(3, () -> {
            check("and nobody has lost anything by it", pockets(one).equals(had[0]) && Duty.all().isEmpty());
            one.stopRiding();
        });
        // ---- somebody else's land
        after(1, () -> {
            Island cut = new Island(ow, a, QuietWorld.place(), p -> p.getX() > a.getX() + 9, p -> false);
            for (int i = 0; i < 100 && !cut.look(ow); i++) {
            }
            cut.cut();
            check("where others have said that one has no business the island ends", cut.state(cut.dreamt(a.add(7, -1, 0))).isOf(Blocks.GRASS_BLOCK) && cut.state(cut.dreamt(a.add(14, -1, 0))).isAir() && cut.state(cut.dreamt(a.add(-14, -1, 0))).isOf(Blocks.GRASS_BLOCK));
        });
        after(1, () -> {
            Duty.HOUR = hour;
            Duty.LULL = lull;
            Duty.EVENING = dusk;
            man.discard();
            cat.discard();
            DevHouses.hold(ow, a, false);
            DevHouses.hold(ow, b, false);
        });
    }

    /** One tick of the night: who has come is noted, whoever comes near is driven off, and the sleeper is given back what they lose. */
    private static boolean night(int till) {
        int hour = first.hour();
        most = Math.max(most, first.foes.size());
        List<MobEntity> all = new ArrayList<>(first.foes.values());
        for (MobEntity e : all) {
            if (SEEN.add(e.getUuid())) {
                CAME.computeIfAbsent(hour, h -> new TreeMap<>()).merge(e.getType().getUntranslatedName(), 1, Integer::sum);
            }
            if (e instanceof NightComer c && c.there() && !e.damage(first.world.getDamageSources().genericKill(), 1000.0F)) {
                // (a shadow, or whatever else is not harmed by a blow)
                first.gone(e);
                e.discard();
            }
        }
        if (first.phase == Duty.RUNS) {
            first.ward.beset(-3.0F);
        }
        return hour >= till;
    }
}
