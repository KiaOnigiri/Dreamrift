package com.windykindy49.dreamrift.bed.other;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;
import static com.windykindy49.dreamrift.bed.other.DevOther.*;

import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Theme;
import net.minecraft.util.math.Vec3d;

/** b19: what all of it costs. A tick of the server in the dark of each of the seven nights, in each kind of fear, and in each of the books. */
public final class DevBed19 {
    /** More than this a tick is not to take, on whatever machine: a server has fifty. */
    private static final double MOST = 12.0;

    private DevBed19() {
    }

    private static void asks(String what) {
        after(1, () -> good("a tick " + what + " takes the server less than " + (int)MOST + " ms", cost() < MOST));
    }

    /** What comes of it when nobody does anything: how long the child holds out in each of the nights, without a light by the bed and with one; and in each kind of fear. (-Ddreamrift.bed.balance=0-17: of fourteen
     * nights, each without a light and with one, and four fears, those from the one number to the other; it is no test.) */
    private static void balance(int first, int to) {
        for (int k = first; k < NightRun.TOLD * 2 && k <= to; k++) {
            int night = k / 2 + 1;
            boolean lamp = k % 2 == 1;
            into(night);
            after(5, () -> {
                p.setInvulnerable(true);
                for (int z = Room.BED_Z0 + 2; z < Room.BED_Z1; z += 9) {
                    rooms().setBlockState(at((int)Room.BED_X1 + 3, 0, z), (lamp ? net.minecraft.block.Blocks.TORCH : net.minecraft.block.Blocks.AIR).getDefaultState());
                }
                put(p, 150.0, 0.0, 60.0, 90.0F, 10.0F);
                run().set(NightRun.Phase.DARK, 0, 0.0F);
            });
            waits("night " + night + (lamp ? " with a light by the bed" : " without a light"), () -> run() == null ? null : run().phase(), () -> run() == null ? 0 : run().ticks(), () -> run() == null ? 0.0F : run().fear());
            after(1, () -> p.setInvulnerable(false));
        }
        for (Dread d : Dread.values()) {
            if (NightRun.TOLD * 2 + d.ordinal() < first || NightRun.TOLD * 2 + d.ordinal() > to) {
                continue;
            }
            visiting(Theme.of(d.ordinal()), d, 13L);
            after(5, () -> {
                p.setInvulnerable(true);
                visit().stand(NightRun.Phase.DARK, 0, 0.0F);
                Vec3d at = visit().at(98.5, 40.0, 126.5);
                stand(p, rooms(), at.x, at.y, at.z, 0.0F, 0.0F);
                p.setNoGravity(true);
            });
            waits("where " + d + " is feared", () -> visit() == null ? null : visit().phase(), () -> visit() == null ? 0 : visit().ticks(), () -> visit() == null ? 0.0F : visit().fear());
            after(1, () -> {
                p.setNoGravity(false);
                p.setInvulnerable(false);
            });
        }
    }

    private static float most;
    private static int last;

    private static void waits(String what, java.util.function.Supplier<NightRun.Phase> phase, java.util.function.IntSupplier ticks, java.util.function.Supplier<Float> fear) {
        after(1, () -> {
            most = 0.0F;
            last = 0;
        });
        // (the script waits a minute at a time)
        for (int i = 0; i < 9; i++) {
            after(1, () -> com.windykindy49.dreamrift.DevBedDoor.hold(() -> {
                if (phase.get() == NightRun.Phase.DARK) {
                    most = Math.max(most, fear.get());
                    last = ticks.getAsInt();
                }
                return phase.get() != NightRun.Phase.DARK;
            }));
        }
        after(1, () -> note("BALANCE " + what + ": " + (phase.get() == NightRun.Phase.CRY ? "the child has cried after " : "till " + phase.get() + " after ") + last / 20 + " s, its fear at the most " + String.format(java.util.Locale.ROOT, "%.0f", most)));
    }

    public static void script() {
        String[] some = System.getProperty("dreamrift.bed.balance", "").split("-");
        if (some.length == 2) {
            balance(Integer.parseInt(some[0]), Integer.parseInt(some[1]));
            return;
        }
        for (int n = 1; n <= NightRun.TOLD; n++) {
            int night = n;
            into(night);
            after(5, () -> {
                if (!inRoom(p)) {
                    good("one is in the room in night " + night, false);
                    return;
                }
                p.setInvulnerable(true);
                run().set(NightRun.Phase.DARK, 1500, 30.0F);
                put(p, 110.0, 0.0, 90.0, 90.0F, 10.0F);
            });
            after(200, () -> note("night " + night + ": " + (run() == null ? "nobody" : run().foes.up().size() + " up")));
            costs("in the dark of night " + night, 200);
            asks("in the dark of night " + night);
            after(1, () -> p.setInvulnerable(false));
        }
        for (Dread d : Dread.values()) {
            visiting(Theme.of(d.ordinal()), d, 13L);
            after(5, () -> {
                Visit v = visit();
                if (v == null) {
                    good("one is where " + d + " is feared", false);
                    return;
                }
                v.stand(NightRun.Phase.DARK, 0, 5.0F);
                p.setInvulnerable(true);
                Vec3d at = v.at(80.5, 1.0, 184.5);
                stand(p, rooms(), at.x, at.y, at.z, 0.0F, 0.0F);
            });
            after(d == Dread.WATER ? 380 : 60, () -> {
            });
            costs("where " + d + " is feared, in the dark", 200);
            asks("where " + d + " is feared, in the dark");
            after(1, () -> p.setInvulnerable(false));
        }
        into(8);
        for (int which = 1; which <= 3; which++) {
            int n = which;
            after(5, () -> {
                quiet();
                put(p, 14.0, 60.0, 34.0, 90.0F, 0.0F);
                if (!Elsewhere.reads(p, n)) {
                    note("the book does not open");
                }
            });
            comes();
            after(5, () -> {
                if (tale() instanceof Outlines o) {
                    for (String s : o.story.things.keySet()) {
                        int[] c = o.story.things.get(s).spots.get(0);
                        if (!s.equals("sun")) {
                            o.colours(o.pos(c[0], c[1], c[2]), p);
                        }
                    }
                }
                there(60.0, n == 3 ? 12.0 : 0.0, 186.5, -90.0F, 0.0F);
            });
            costs("in book " + n, 150);
            asks("in book " + n);
            after(1, () -> {
                if (Elsewhere.at(p) != null) {
                    Elsewhere.home(p);
                }
            });
            after(20, () -> {
            });
        }
    }
}
