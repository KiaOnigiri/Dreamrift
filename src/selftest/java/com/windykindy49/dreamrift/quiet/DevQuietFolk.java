package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;
import static com.windykindy49.dreamrift.quiet.DevQuiet.sit;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.quiet.guards.PlushEntity;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** q11: the others one may sit by: somebody of iron, and what he leaves; oneself, without end; and a friend who is away in a dream of their own. */
final class DevQuietFolk {
    private static BlockPos b, chair, head;
    private static ServerPlayerEntity p, friend;
    private static Duty duty;
    private static IronGolemEntity golem;
    private static PlushEntity plush;
    private static ZombieEntity zombie;
    private static MobEntity comer;
    private static float was;
    private static int hour, lull, dusk, asks, quieter, seen;
    private static boolean thrown;

    private DevQuietFolk() {
    }

    private static BlockPos isl(int x, int y, int z) {
        return duty.island.dreamt(b.add(x, y, z));
    }

    private static boolean owed(ServerPlayerEntity who, net.minecraft.item.Item what) {
        for (NbtElement e : Quiet.data(DreamerState.of(who)).getList("owed", NbtElement.COMPOUND_TYPE)) {
            if (net.minecraft.item.ItemStack.fromNbt((NbtCompound)e).isOf(what)) {
                return true;
            }
        }
        return false;
    }

    private static void chair(BlockPos at, Direction looks) {
        ow.setBlockState(at, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, looks));
        ((ChairBlock.Kept)ow.getBlockEntity(at)).owner = p.getUuid();
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            hour = Duty.HOUR;
            lull = Duty.LULL;
            dusk = Duty.EVENING;
            asks = Duty.ASKS;
            quieter = Duty.QUIETER;
            DevSelfTest.night();
            b = new BlockPos(4300, 150, 600);
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            DevHouses.room(ow, b, true);
            golem = EntityType.IRON_GOLEM.create(ow);
            golem.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() - 1.5, 0.0F, 0.0F);
            ow.spawnEntity(golem);
            golem.setAiDisabled(true);
            golem.setOnGround(true);
            p = DevQuiet.guest(server, "Smithson", b.add(1, 0, 1));
            chair = b.add(2, 0, -2);
            chair(chair, Direction.WEST);
        });
        // ---- somebody of iron
        after(6, () -> {
            golem.setOnGround(true);
            Ward ward = Ward.by(ow, chair, p);
            check("somebody of iron who stands there can be sat by", ward instanceof Sleeper s && s.kind == Sleeper.Kind.GOLEM);
            BlockPos by = b.add(1, 0, -2);
            net.minecraft.block.BlockState had = ow.getBlockState(by);
            ow.setBlockState(by, Blocks.CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.LIT, true));
            check("but he does not come before a candle that burns between him and the chair", Ward.by(ow, chair, p) instanceof Flame);
            ow.setBlockState(by, had);
            check("but not by whoever has not beaten the Night Terror", !Quiet.open(server, p.getUuid(), ward.stage()));
            Quiet.data(DreamerState.of(p)).putInt(Quiet.CRADLES, 1);
            DreamerState.of(p).bump(MidnightItems.WINS, 1);
            check("and by whoever has", Quiet.open(server, p.getUuid(), ward.stage()));
            Duty.waits = Duty.probes = true;
            duty = Duty.probe(ow, ward);
            ward.begins(ow);
            check("his head sinks by itself", golem.hasStatusEffect(ModEffects.SLEEP));
        });
        until("the house is laid", 600, () -> duty.phase == Duty.READY);
        after(1, () -> {
            duty.phase = Duty.RUNS;
            duty.ticks = duty.ten + 10;
            Sleeper s = (Sleeper)duty.ward;
            was = s.depth;
            duty.heard(10.0F, Vec3d.ofCenter(isl(2, 0, 0)), null);
            check("he is all but deaf: " + (was - s.depth), was - s.depth > 1.0F && was - s.depth < 4.0F);
            Block owl = Registries.BLOCK.get(Dreamrift.id("stone_owl"));
            duty.world.setBlockState(isl(3, 0, 2), owl.getDefaultState());
            duty.world.setBlockState(isl(-3, 0, 2), Blocks.WHITE_WOOL.getDefaultState());
            duty.world.setBlockState(isl(-3, 1, 2), owl.getDefaultState());
            comer = duty.send(Hours.Who.SLEEPLESS, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(0, 0, 9))), 0);
            thrown = false;
            seen = 0;
        });
        until("he turns over", 420, () -> {
            ((Sleeper)duty.ward).depth = 90.0F;
            thrown |= comer.getVelocity().y > 0.3;
            return Foes.down(duty.world, isl(3, 0, 2));
        });
        after(1, () -> {
            check("whoever stands on the bare floor has fallen over, and whoever stands on wool has not", Foes.down(duty.world, isl(3, 0, 2)) && !Foes.down(duty.world, isl(-3, 1, 2)));
            thrown |= comer.getVelocity().y > 0.3;
            check("whoever was on their way to him has been thrown up", thrown);
            Sleeper s = (Sleeper)duty.ward;
            was = s.depth;
            check("a drop at his feet is the end of the drop", duty.splashed(s.shown.getPos().add(0.8, 0.0, 0.0)));
            check("and he rusts, and itches: " + (was - s.depth), s.depth < was - 5.0F);
        });
        after(3, () -> {
            check("one sees it on him", duty.ward.shown.cover() == 1);
            for (int n = 1; n <= Sleeper.TUCKS + 1; n++) {
                duty.ward.tended(p, n);
            }
        });
        after(3, () -> {
            check("a sleeve does him good", duty.ward.shown.cover() == 0);
            duty.ward.gives(p, DreamerState.of(p));
            check("he leaves somebody of plush", owed(p, QuietThings.PLUSH_ITEM));
            Quiet.data(DreamerState.of(p)).remove("owed");
            duty.well = duty.won = true;
            duty.over();
            Duty.waits = Duty.probes = false;
        });
        after(4, () -> check("he is awake again", !golem.hasStatusEffect(ModEffects.SLEEP) && golem.isAlive()));
        // ---- somebody of plush
        after(2, () -> {
            golem.discard();
            plush = QuietThings.PLUSH.create(ow);
            plush.sets(p, Vec3d.ofBottomCenter(b.add(0, 0, 3)), 0.0F);
            ow.spawnEntity(plush);
        });
        after(30, () -> {
            check("he sits", plush.state() == PlushEntity.SITS && plush.isAlive());
            zombie = EntityType.ZOMBIE.create(ow);
            zombie.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 7.5, 180.0F, 0.0F);
            zombie.setPersistent();
            ow.setBlockState(b.add(0, 0, 4), Blocks.AIR.getDefaultState());
            ow.setBlockState(b.add(0, 1, 4), Blocks.AIR.getDefaultState());
            ow.spawnEntity(zombie);
            was = zombie.getHealth();
        });
        until("he takes a zombie into his arms", 300, () -> plush.holds() == 1);
        after(50, () -> check("and holds it, and it does the zombie no good: " + zombie.getHealth(), plush.holds() == 1 && zombie.getHealth() < was && zombie.squaredDistanceTo(plush) < 6.0));
        until("by and by he lets go", PlushEntity.HOLDS + 60, () -> plush.holds() == 0);
        after(2, () -> {
            zombie.discard();
            DevSelfTest.day();
            p.setStackInHand(Hand.MAIN_HAND, net.minecraft.item.ItemStack.EMPTY);
            p.teleport(ow, plush.getX(), plush.getY(), plush.getZ() - 2.0, 0.0F, 0.0F);
        });
        after(3, () -> {
            plush.interact(p, Hand.MAIN_HAND);
            check("by day one sits on his shoulders", p.getVehicle() == plush);
        });
        after(3, () -> p.stopRiding());
        after(3, () -> {
            p.setSneaking(true);
            plush.interact(p, Hand.MAIN_HAND);
            p.setSneaking(false);
            check("and he goes under one's arm", plush.isRemoved() && p.getInventory().count(QuietThings.PLUSH_ITEM) == 1);
            p.getInventory().clear();
            // (in a world where beasts leave nothing)
            ow.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_LOOT).set(false, server);
            plush = QuietThings.PLUSH.create(ow);
            plush.sets(p, Vec3d.ofBottomCenter(b.add(0, 0, 3)), 0.0F);
            ow.spawnEntity(plush);
        });
        after(3, () -> plush.damage(ow.getDamageSources().genericKill(), 1000.0F));
        after(3, () -> {
            ow.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_LOOT).set(true, server);
            List<net.minecraft.entity.ItemEntity> left = ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new net.minecraft.util.math.Box(b).expand(8.0), e -> e.getStack().isOf(QuietThings.PLUSH_ITEM));
            check("torn, he is there to be sewn up again, whatever the rules of the world are: " + left.size(), left.size() == 1);
            left.forEach(net.minecraft.entity.Entity::discard);
            p.getInventory().clear();
            DevSelfTest.night();
        });
        // ---- oneself
        after(3, () -> {
            Duty.HOUR = 160;
            Duty.LULL = 60;
            Duty.EVENING = 80;
            Duty.QUIETER = 60;
            ow.setBlockState(chair, Blocks.AIR.getDefaultState());
            head = b.add(-1, 0, -2);
            chair = DevHouses.bed(ow, head);
            chair(chair, Direction.WEST);
            check("a bed that is nobody's is nothing to sit by", Ward.by(ow, chair, p) == null);
            p.setSpawnPoint(ow.getRegistryKey(), head, 0.0F, true, false);
            Ward ward = Ward.by(ow, chair, p);
            check("one's own bed is, and nobody has to lie in it", ward instanceof Sleeper s && s.kind == Sleeper.Kind.SELF && ward.endless());
            DreamerState.of(p).bump(Nest.WINS, 1);
            sit(p, chair);
        });
        until("one nods off by oneself", 3000, () -> in(p));
        after(2, () -> {
            duty = Duty.of(p.getUuid());
            check("and lies there", duty.ward.shown.kind() == WardEntity.SELF);
            p.stopRiding();
            duty.ticks = duty.start(duty.hours) - 30;
            duty.watchers.forEach(w -> w.stood = duty.ticks);
        });
        after(4, () -> duty.dawns());
        after(3, () -> check("at six it is not morning", duty.phase == Duty.RUNS && duty.won && duty.more == 1));
        until("somebody comes at seven too", 260, () -> {
            duty.ward.soothed(2.0F);
            return !duty.foes.isEmpty();
        });
        until("and then it is eight", 500, () -> {
            duty.ward.soothed(3.0F);
            return duty.more == 2;
        });
        after(1, () -> {
            check("every hour is paid as it goes", owed(p, QuietGear.HOUR));
            check("so many hours by now: " + duty.lasted(), duty.lasted() == duty.hours + 1);
            duty.ward.beset(1000.0F);
        });
        until("one wakes at last, and that is the end of it", 400, () -> !in(p));
        after(4, () -> {
            List<Logbook.Night> all = Logbook.of(server).nights();
            Logbook.Night last = all.get(all.size() - 1);
            check("it is written down under one's own name: " + last, last.kind() == WardEntity.SELF && last.hours() == 9 && last.who().contains("Smithson"));
            check("and what one was paid one has", p.getInventory().count(QuietGear.HOUR) >= 1);
            p.stopRiding();
            p.getInventory().clear();
        });
        // ---- a friend
        after(4, () -> {
            p.setSpawnPoint(null, null, 0.0F, false, false);
            friend = DevQuiet.guest(server, "Dreaming", b.add(0, 0, -1));
            friend.sleep(head);
            check("a friend falls asleep in the bed", SleepManager.fallAsleep(friend, true));
        });
        until("and is away", 400, () -> SleepManager.isDreaming(friend) && friend.getWorld() != ow);
        after(10, () -> {
            Ward ward = Ward.by(ow, chair, p);
            check("one can sit by their bed: " + ward, ward instanceof Sleeper s && s.kind == Sleeper.Kind.FRIEND && ward.id.equals(friend.getUuid()));
            check("nobody watches over them yet", !Quiet.watched(friend.getUuid()));
            sit(p, chair);
        });
        until("one nods off by them", 3000, () -> in(p));
        after(2, () -> {
            duty = Duty.of(p.getUuid());
            check("their dream is watched over: nobody comes into it", Quiet.watched(friend.getUuid()) && duty.ward.shown.kind() == WardEntity.FRIEND);
            duty.ticks = duty.start(Sleeper.FRIENDLY) + 5;
            duty.watchers.forEach(w -> w.stood = duty.ticks);
            p.stopRiding();
            friend.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(ModEffects.WEARINESS, 6000));
        });
        after(3, () -> SleepManager.wake(friend, SleepManager.Wake.RISEN, 0.0F, null));
        until("they get up after four hours and more: that is as good as a night", 60, () -> duty.phase == Duty.ENDS && duty.well);
        until("and so does one", 400, () -> !in(p));
        after(30, () -> {
            check("neither of them is weary", Quiet.fresh(p) && Quiet.fresh(friend) && !friend.hasStatusEffect(ModEffects.WEARINESS));
            List<Logbook.Night> all = Logbook.of(server).nights();
            Logbook.Night last = all.get(all.size() - 1);
            check("it is written down: " + last, last.kind() == WardEntity.FRIEND && last.won() && last.hours() == Sleeper.FRIENDLY);
            p.stopRiding();
            // ---- and one who gets up in the middle of the minutes they have asked for
            Duty.FIVE = 1;
            DevSelfTest.night();
            friend.sleep(head);
            check("a friend falls asleep once more", SleepManager.fallAsleep(friend, true));
        });
        until("and is away again", 400, () -> SleepManager.isDreaming(friend) && friend.getWorld() != ow);
        after(10, () -> sit(p, chair));
        until("one nods off by them again", 3000, () -> in(p));
        after(2, () -> {
            duty = Duty.of(p.getUuid());
            p.stopRiding();
            duty.ticks = duty.start(duty.hours) - 30;
            duty.watchers.forEach(w -> w.stood = duty.ticks);
        });
        after(4, () -> duty.dawns());
        after(4, () -> {
            com.windykindy49.dreamrift.quiet.entity.SeatEntity s = com.windykindy49.dreamrift.quiet.entity.SeatEntity.at(duty.world, duty.island.dreamt(chair), 0.0F);
            s.spent = true;
            p.startRiding(s, true);
        });
        until("they have five minutes more", 60, () -> duty.more == 1);
        until("and somebody comes", 200, () -> !duty.foes.isEmpty());
        after(1, () -> SleepManager.wake(friend, SleepManager.Wake.RISEN, 0.0F, null));
        until("they get up before the time is up", 60, () -> duty.phase == Duty.ENDS);
        after(1, () -> check("the night counts, and the minutes do not", duty.won && !duty.well));
        until("one is back on one's chair", 400, () -> !in(p));
        after(4, () -> {
            p.stopRiding();
            Duty.FIVE = 0;
            Duty.HOUR = hour;
            Duty.LULL = lull;
            Duty.EVENING = dusk;
            Duty.ASKS = asks;
            Duty.QUIETER = quieter;
        });
    }
}
