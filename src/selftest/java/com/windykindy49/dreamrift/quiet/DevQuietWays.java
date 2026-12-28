package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;

import com.windykindy49.dreamrift.DevSelfTest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/** q2: from everywhere there is a way to the bed: into an open house, into one that is shut on every side, up into one on legs, through the rock, and along the bottom of the sea. */
final class DevQuietWays {
    static Duty duty;
    static VillagerEntity sleeper;
    static final Map<UUID, int[]> SET_OUT = new HashMap<>();
    static int began, cross;

    private DevQuietWays() {
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            Duty.waits = true;
            Duty.probes = true;
            DevSelfTest.night();
        });
        house("an open house", new BlockPos(900, 150, 600), true, b -> {
            DevHouses.land(ow, b, 33);
            DevHouses.room(ow, b, true);
        }, 0);
        house("a house shut on every side", new BlockPos(1100, 150, 600), false, b -> {
            DevHouses.land(ow, b, 33);
            DevHouses.room(ow, b, false);
        }, 0);
        house("a house on legs", new BlockPos(1300, 150, 600), false, b -> {
            DevHouses.land(ow, b.down(7), 33);
            DevHouses.room(ow, b, true);
            for (int[] leg : new int[][]{{-4, -4}, {4, -4}, {-4, 4}, {4, 4}}) {
                for (int y = -7; y < -1; y++) {
                    DevHouses.set(ow, b.add(leg[0], y, leg[1]), Blocks.OAK_LOG.getDefaultState());
                }
            }
        }, 0);
        house("a house that hangs over the land by nothing", new BlockPos(1500, 150, 600), false, b -> {
            DevHouses.land(ow, b.down(6), 33);
            DevHouses.room(ow, b, true);
        }, 0);
        house("a room in the rock", new BlockPos(1700, 10, 600), false, b -> {
            for (BlockPos q : BlockPos.iterate(b.add(-9, -5, -9), b.add(9, 9, 9))) {
                DevHouses.set(ow, q, Blocks.STONE.getDefaultState());
            }
            for (BlockPos q : BlockPos.iterate(b.add(-3, 0, -3), b.add(3, 3, 3))) {
                DevHouses.set(ow, q, Blocks.AIR.getDefaultState());
            }
        }, 1);
        house("a house at the bottom of the sea", new BlockPos(1900, 150, 600), false, b -> {
            DevHouses.land(ow, b, 34);
            for (BlockPos q : BlockPos.iterate(b.add(-34, 0, -34), b.add(34, 13, 34))) {
                int x = q.getX() - b.getX(), z = q.getZ() - b.getZ(), r = x * x + z * z;
                if (r <= 34 * 34) {
                    DevHouses.set(ow, q, (r > 32 * 32 ? Blocks.STONE : Blocks.WATER).getDefaultState());
                }
            }
            DevHouses.room(ow, b, false);
        }, 2);
        after(1, () -> {
            Duty.waits = false;
            Duty.probes = false;
        });
    }

    /** Of each place: how long they took on the whole, and for each block of the straight way. */
    static final java.util.Map<String, double[]> TOOK = new java.util.LinkedHashMap<>();

    static void house(String what, BlockPos at, boolean door, java.util.function.Consumer<BlockPos> build, int kind) {
        after(1, () -> {
            DevHouses.hold(ow, at, true);
            build.accept(at);
            DevHouses.bed(ow, at.add(-1, 0, -2));
            sleeper = DevHouses.sleeper(ow, at.add(-1, 0, -2), false, VillagerProfession.FARMER);
        });
        after(6, () -> {
            check(what + ": somebody sleeps in it", sleeper.isSleeping());
            Ward ward = Ward.by(ow, at.add(1, 0, -2), DevSelfTestPlayer.any(ow.getServer()));
            check(what + ": the chair finds them", ward != null);
            duty = Duty.probe(ow, ward);
        });
        until(what + ": the island is laid", 600, () -> duty.phase == Duty.READY);
        after(1, () -> {
            duty.phase = Duty.RUNS;
            duty.ticks = duty.ten + 10;
            Field f = duty.field(Field.Gait.FOOT);
            int[] tops = new int[2];
            int most = 0, all = 0, open = 0;
            for (int c = 0; c < Field.LAYER; c++) {
                for (int j = 1; j < Island.HIGH - 1; j++) {
                    int k = j * Field.LAYER + c;
                    if ((f.ground(k) & Field.PASS) != 0 && f.held(k)) {
                        all++;
                        if (f.far(k) != Field.NO) {
                            open++;
                            most = Math.max(most, f.far(k));
                        }
                    }
                }
            }
            note(what + ": spots where one can stand " + all + ", with a way to the bed " + open + ", the farthest " + most + " ticks; reckoned in " + f.took + " us; the blocks of it from " + duty.island.at(0).getY());
            check(what + ": from everywhere there is a way", all > (kind == 1 ? 200 : 500) && open > all * 0.985);
            if (kind == 1) {
                int over = 0;
                for (int y = duty.island.here.getY() + 4; y < duty.island.here.getY() + 60; y++) {
                    over += duty.world.getBlockState(new BlockPos(duty.island.here.getX(), y, duty.island.here.getZ())).isAir() ? 0 : 1;
                }
                note(what + ": rock over the bed " + over);
                check(what + ": over the room there is only a crust", over >= 3 && over <= 14);
            }
            if (kind == 2) {
                int water = 0, rim = 0;
                for (BlockPos q : BlockPos.iterate(duty.island.here.add(-32, 0, -32), duty.island.here.add(32, 14, 32))) {
                    if (duty.world.getBlockState(q).isOf(Blocks.WATER)) {
                        water++;
                    }
                }
                note(what + ": blocks of water " + water);
                check(what + ": the sea is there", water > 12000);
                // and it stays there, whatever is moved in it
                duty.world.setBlockState(duty.island.here.add(12, 3, 0), Blocks.STONE.getDefaultState());
                duty.world.setBlockState(duty.island.here.add(12, 3, 0), Blocks.AIR.getDefaultState());
                began = water;
            }
            // from three sides, and one from on top of everything
            SET_OUT.clear();
            duty.world.getServer();
            invoke(duty);
            List<Duty.Gate> gates = new ArrayList<>(duty.gates);
            check(what + ": there are gates", !gates.isEmpty());
            for (int n = 0; n < 6; n++) {
                Duty.Gate g = gates.get(n % gates.size());
                MobEntity e = duty.send(n % 3 == 2 ? Hours.Who.DROP : Hours.Who.SLEEPLESS, g, n);
                if (e != null) {
                    SET_OUT.put(e.getUuid(), new int[]{f.far(g.spot()), duty.ticks, -1, n % 3 == 2 ? 1 : 0, (int)Math.round(g.at().distanceTo(Vec3d.ofBottomCenter(duty.island.here)) * 10.0)});
                }
            }
            cross = 0;
            duty.beat = duty.ticks + 20;
            check(what + ": six set out", SET_OUT.size() == 6);
        });
        until(what + ": all of them get to the bed", 2600, () -> {
            boolean all = true;
            if (duty.beat <= duty.ticks) {
                duty.beatLast = duty.beat;
                duty.beat = duty.ticks + 20;
            }
            duty.ward.beset(-5.0F);
            for (MobEntity e : duty.foes.values()) {
                int[] s = SET_OUT.get(e.getUuid());
                if (s != null && s[2] < 0) {
                    if (((NightComer)e).there()) {
                        s[2] = duty.ticks - s[1];
                    } else {
                        all = false;
                    }
                }
            }
            return all;
        });
        after(1, () -> {
            StringBuilder b = new StringBuilder();
            boolean fine = true;
            for (int[] s : SET_OUT.values()) {
                b.append(s[3] == 1 ? " drop " : " ").append(s[0]).append("->").append(s[2]);
                // (they are a little slower than an ordinary walk, and go as fast in a wall as anywhere)
                fine &= s[2] > 0 && (s[3] == 1 ? s[2] < s[0] * 1.9 + 120 : s[2] < s[0] * 1.62 + 70);
            }
            note(what + ": reckoned and taken, in ticks:" + b);
            double mean = 0.0, far = 0.0;
            int on = 0;
            for (int[] s : SET_OUT.values()) {
                if (s[3] == 0) {
                    mean += s[2];
                    far += s[4] * 0.1;
                    on++;
                }
            }
            // (how many ticks one of the Sleepless has taken for each block that lies between the gate and the bed as a bird flies)
            TOOK.put(what, new double[]{mean / Math.max(1, on), mean / Math.max(1.0, far)});
            note(what + String.format(java.util.Locale.ROOT, ": %.0f ticks on the whole, %.1f for a block of the straight way", TOOK.get(what)[0], TOOK.get(what)[1]));
            for (MobEntity e : duty.foes.values()) {
                if (!((NightComer)e).there()) {
                    note(what + ": on the way still " + e.getType() + " at " + e.getPos().subtract(Vec3d.of(duty.island.here)) + ", how " + (((NightComer)e).stride() == null ? -1 : ((NightComer)e).stride().how()));
                }
            }
            check(what + ": none of them takes much longer than was reckoned", fine);
            if (kind == 2) {
                int water = 0, spilt = 0;
                for (BlockPos q : BlockPos.iterate(duty.island.here.add(-40, -50, -40), duty.island.here.add(40, 14, 40))) {
                    if (duty.world.getBlockState(q).isOf(Blocks.WATER)) {
                        if (duty.island.holds(q)) {
                            water++;
                        } else {
                            spilt++;
                        }
                    }
                }
                note(what + ": water there " + water + ", run off the rim " + spilt);
                check(what + ": the sea does not run off", spilt == 0 && water >= began - 40);
            }
            duty.over();
            sleeper.discard();
        });
        after(3, () -> {
            check(what + ": nothing is left of it", Duty.all().isEmpty());
            DevHouses.hold(ow, at, false);
        });
    }

    private static void invoke(Duty d) {
        try {
            java.lang.reflect.Method m = Duty.class.getDeclaredMethod("choose", int.class);
            m.setAccessible(true);
            m.invoke(d, 6);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Somebody to ask with. */
    static final class DevSelfTestPlayer {
        static net.minecraft.server.network.ServerPlayerEntity any(MinecraftServer server) {
            return server.getPlayerManager().getPlayerList().get(0);
        }
    }
}
