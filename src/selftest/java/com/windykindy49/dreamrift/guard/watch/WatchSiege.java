package com.windykindy49.dreamrift.guard.watch;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.BorrowedNight;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Not a check but a measure (-Ddreamrift.nail.siege=true, or the numbers of those wanted: =16): how long a nail holds the moon when suits of iron with swords watch by it, with an owl over them and without. */
final class WatchSiege {
    private static final BlockPos AT = new BlockPos(-200, Y, 200);
    /** How many guards; whether there is an owl; whether their master sleeps by the nail; whether it is the sleepless nail or the Eater's; whether they have shields. */
    private static final int[][] HOW = {{0, 0, 1, 0, 0}, {2, 0, 1, 0, 0}, {2, 1, 1, 0, 0}, {2, 1, 0, 0, 0}, {2, 1, 0, 0, 1}, {4, 1, 0, 0, 0}, {2, 1, 1, 1, 0}, {4, 1, 0, 1, 1}};
    private static ServerPlayerEntity p;
    private static int beaten, before, ticks;

    private WatchSiege() {
    }

    private static long tod() {
        return ow.getTimeOfDay() % 24000L;
    }

    private static void hour(long h) {
        ow.setTimeOfDay(ow.getTimeOfDay() - tod() + 24000L + h);
        ow.calculateAmbientDarkness();
    }

    private static void strike() {
        BorrowedNight.strike(ow, AT, ow.getBlockState(AT), p);
    }

    private static int up() {
        return ow.getEntitiesByClass(HollowGuardEntity.class, new Box(AT).expand(60.0), e -> !e.isRemoved()).size();
    }

    /** Five seconds of it: how the nail is, who is about (how far from it, what their hands do, how much life they have, and ! if they are after somebody), and what the guards are at. */
    private static void look(MinecraftServer server) {
        BorrowedNight b = BorrowedNight.of(server);
        Vec3d at = AT.toCenterPos();
        String who = ow.getEntitiesByClass(SleeplessEntity.class, new Box(AT).expand(60.0), Entity::isAlive).stream()
            .map(e -> (int)Math.sqrt(e.squaredDistanceTo(at)) + (e.hands() == 2 ? "N" : e.hands() == 1 ? "t" : "") + "/" + (int)e.getHealth() + (e.getTarget() != null ? "!" : "") + (e.pulls() ? "" : "?")).toList().toString();
        String guards = ow.getEntitiesByClass(HollowGuardEntity.class, new Box(AT).expand(60.0), e -> !e.isRemoved()).stream()
            .map(g -> (int)Math.sqrt(g.squaredDistanceTo(at)) + "/" + (int)g.getHealth() + (g.getTarget() == null ? "" : "->" + (int)g.distanceTo(g.getTarget()))).toList().toString();
        Dreamrift.LOG.info("SELFTEST note: siege: " + b.held() / 20 + " s, wave " + b.waves() + ", in by " + b.notches() + ", on the moon " + b.beyond() + ", about " + who + ", guards " + guards);
    }

    static void script(MinecraftServer server) {
        after(2, () -> {
            WatchTest1.ground(AT, 48);
            WatchTest1.anna = p = DevSelfTest.fakePlayer(server, "Annushka");
            // (whoever has such a nail has beaten somebody for it, and has places for as many)
            DreamerState.of(p).bump("wins.deep_insomnia", 1);
        });
        String which = System.getProperty("dreamrift.nail.siege", "");
        for (int k = 0; k < HOW.length; k++) {
            if (!which.equals("true") && !which.contains(String.valueOf(k))) {
                continue;
            }
            int[] how = HOW[k];
            until("the debt before a siege is paid", 24000, () -> {
                if (tod() > 21000L || tod() < 13000L) {
                    hour(14000L);
                }
                return BorrowedNight.owed(server) == 0;
            });
            after(2, () -> {
                hour(16000L);
                ow.getEntitiesByClass(Entity.class, new Box(AT).expand(90.0), e -> e instanceof SleeplessEntity || e instanceof HollowGuardEntity).forEach(Entity::discard);
                ow.getEntitiesByClass(ArmorStandEntity.class, new Box(AT).expand(90.0), e -> true).forEach(Entity::discard);
                p.teleport(ow, AT.getX() + 3.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
                p.setHealth(20.0F);
                p.removeStatusEffect(ModEffects.WEARINESS);
                for (BlockPos q : BlockPos.iterate(AT.add(-6, -1, -6), AT.add(6, 6, 6))) {
                    ow.setBlockState(q, q.getY() < Y ? Blocks.GRASS_BLOCK.getDefaultState() : Blocks.AIR.getDefaultState(), 2);
                }
                Block nail = how[3] == 1 ? ModBlocks.SLEEPLESS_NAIL : ModBlocks.EATER_NAIL;
                ow.setBlockState(AT, nail.getDefaultState());
                if (how[1] == 1) {
                    ow.setBlockState(AT.add(0, 0, 3), Watch.STONE_OWL.getDefaultState());
                    WatchTest1.owl(ow, AT.add(0, 0, 3)).setOwner(p.getUuid());
                }
                for (int i = 0; i < how[0]; i++) {
                    double a = i * Math.PI * 2.0 / how[0];
                    WatchTest2.raise(AT.getX() + 0.5 + Math.cos(a) * 2.5, AT.getZ() + 0.5 + Math.sin(a) * 2.5, Items.IRON_SWORD, how[4] == 1 ? Items.SHIELD : Items.AIR);
                }
                beaten = 0;
                before = up();
                strike();
            });
            after(10, WatchSiege::strike);
            after(10, () -> {
                strike();
                if (how[2] == 1) {
                    SleepManager.fallAsleep(p, false);
                }
            });
            until("a siege is over", 20000, () -> {
                if (++ticks % 100 == 0) {
                    look(server);
                }
                int n = up();
                if (n < before) {
                    beaten += before - n;
                    before = n;
                    Dreamrift.LOG.info("SELFTEST note: siege: a guard is beaten in wave " + BorrowedNight.of(server).waves() + ", after " + BorrowedNight.of(server).held() / 20 + " s");
                }
                if (how[2] == 0) {
                    p.setHealth(20.0F);
                }
                return !BorrowedNight.nailed(server);
            });
            after(1, () -> {
                Dreamrift.LOG.info("SELFTEST note: siege: " + (how[3] == 1 ? "a sleepless nail" : "an Eater's nail") + ", guards " + how[0] + (how[4] == 1 ? " with shields" : "") + (how[1] == 1 ? " and an owl" : "") + ", the master "
                    + (how[2] == 1 ? "asleep" : "awake") + ": it stood " + BorrowedNight.owed(server) / 20 + " s, waves " + BorrowedNight.of(server).waves() + ", guards beaten " + beaten + ", the sleeper " + (SleepManager.isAsleep(p) ? "sleeps" : "is awake"));
                if (SleepManager.isAsleep(p)) {
                    SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
                }
            });
        }
        after(5, () -> {
            ow.getEntitiesByClass(Entity.class, new Box(AT).expand(90.0), e -> e instanceof SleeplessEntity || e instanceof HollowGuardEntity).forEach(Entity::discard);
            server.getPlayerManager().remove(p);
            WatchTest1.unground(AT, 48);
        });
    }
}
