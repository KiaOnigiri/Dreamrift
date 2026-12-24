package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Sheet;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.math.Vec3d;

/**
 * The ways to the bed. For every spot of the floor it knows how far it is from there to the bed, so that whoever goes there has only to step
 * to the neighbour that is nearer. What stands in the room from the start is known from its drawing; what somebody has built across a way
 * is found out by walking into it, and then the way round is taken, if there is one that is not much longer; where there is none, what has
 * been built is taken apart, a piece at a time.
 */
public final class Field {
    private static byte[] ground;
    private final NightRun run;
    private int[] far;
    private final byte[] shut = new byte[Room.W * Room.L];
    private final Map<Integer, double[]> stuck = new HashMap<>();
    private int again, anew;
    /** How much longer a way round may be before one rather pushes through, in blocks. */
    private static final int ROUND = 34;
    /** How many times one has to find no way on, two seconds and a little each time, before one takes a piece off what stands there. */
    public static int PATIENCE = 3;

    Field(NightRun run) {
        this.run = run;
    }

    /** What one walks on: 0 nothing in the way, 1 a step up, 2 no way. */
    private static synchronized byte[] ground() {
        if (ground == null) {
            Sheet s = Room.sheet();
            boolean[] open = new boolean[s.names().size()];
            for (int i = 0; i < open.length; i++) {
                open[i] = open(s.names().get(i));
            }
            byte[] g = new byte[Room.W * Room.L];
            for (int z = 0; z < Room.L; z++) {
                for (int x = 0; x < Room.W; x++) {
                    boolean a = open[s.get(x, 0, z)], b = open[s.get(x, 1, z)], c = open[s.get(x, 2, z)];
                    g[z * Room.W + x] = (byte)(a && b ? 0 : b && c ? 1 : 2);
                }
            }
            ground = g;
        }
        return ground;
    }

    /** Whether one can walk through this material of the room. */
    public static boolean open(String state) {
        for (String s : new String[]{"minecraft:air", "bed_pile", "bed_dust", "bed_fringe", "bed_sheet", "bed_yarn", "bed_loops", "bed_ribbon", "bed_tape[", "minecraft:light"}) {
            if (state.contains(s)) {
                return true;
            }
        }
        return false;
    }

    /** Whether something could be laid on this spot of the floor, and be come to. */
    public static boolean free(int x, int z) {
        return x > 0 && z > 0 && x < Room.W - 1 && z < Room.L - 1 && ground()[z * Room.W + x] == 0;
    }

    private static boolean goal(int x, int z) {
        return x >= Room.BED_X1 + 2 && x <= Room.BED_X1 + 4 && z >= Room.BED_Z0 + 4 && z <= 226 || z >= Room.BED_Z0 - 4 && z <= Room.BED_Z0 - 2 && x >= 4 && x <= Room.BED_X1;
    }

    void tick() {
        if (this.again > 0) {
            this.again--;
        }
        if (this.far == null || this.anew > 0 && this.again == 0) {
            this.reckon();
            this.anew = 0;
            this.again = 60;
        }
        if (this.run.ticks() % 20 == 0) {
            this.stuck.keySet().removeIf(id -> this.run.world().getEntityById(id) == null);
        }
    }

    // the usual way of flooding a floor from where one wants to get to, with steps that cost more kept back till their turn
    private void reckon() {
        byte[] g = ground();
        int n = Room.W * Room.L;
        int[] d = new int[n];
        Arrays.fill(d, Integer.MAX_VALUE);
        @SuppressWarnings("unchecked")
        ArrayDeque<Integer>[] rings = new ArrayDeque[64];
        for (int i = 0; i < rings.length; i++) {
            rings[i] = new ArrayDeque<>();
        }
        int waiting = 0;
        for (int z = 0; z < Room.L; z++) {
            for (int x = 0; x < Room.W; x++) {
                if (goal(x, z) && g[z * Room.W + x] < 2) {
                    d[z * Room.W + x] = 0;
                    rings[0].add(z * Room.W + x);
                    waiting++;
                }
            }
        }
        for (int at = 0; waiting > 0; at++) {
            ArrayDeque<Integer> ring = rings[at % rings.length];
            while (!ring.isEmpty()) {
                int i = ring.poll();
                waiting--;
                if (d[i] != at) {
                    continue;
                }
                int x = i % Room.W, z = i / Room.W;
                for (int k = 0; k < 4; k++) {
                    int nx = x + (k == 0 ? 1 : k == 1 ? -1 : 0), nz = z + (k == 2 ? 1 : k == 3 ? -1 : 0);
                    if (nx < 0 || nz < 0 || nx >= Room.W || nz >= Room.L) {
                        continue;
                    }
                    int j = nz * Room.W + nx;
                    if (g[j] == 2) {
                        continue;
                    }
                    int cost = 1 + (g[j] == 1 ? 3 : 0) + (this.shut[j] > 0 ? ROUND : 0);
                    if (at + cost < d[j]) {
                        d[j] = at + cost;
                        rings[(at + cost) % rings.length].add(j);
                        waiting++;
                    }
                }
            }
        }
        this.far = d;
    }

    /** How far a place of the room is from the bed, by foot; very far where there is no way. */
    public int far(Vec3d where) {
        Vec3d p = Rooms.local(where);
        int x = (int)Math.floor(p.x), z = (int)Math.floor(p.z);
        return this.far == null || x < 0 || z < 0 || x >= Room.W || z >= Room.L ? Integer.MAX_VALUE : this.far[z * Room.W + x];
    }

    /** Where to go next from where this one is; null when it has come. */
    public Vec3d next(Foe who) {
        if (this.far == null) {
            this.reckon();
        }
        Vec3d p = Rooms.local(who.getPos());
        int x = Math.max(0, Math.min(Room.W - 1, (int)Math.floor(p.x))), z = Math.max(0, Math.min(Room.L - 1, (int)Math.floor(p.z)));
        int here = this.far[z * Room.W + x];
        // whoever does not get on finds that something stands there
        double[] was = this.stuck.computeIfAbsent(who.getId(), k -> new double[]{p.x, p.z, 0.0, 0.0});
        if (Math.hypot(p.x - was[0], p.z - was[1]) > 1.2) {
            was[0] = p.x;
            was[1] = p.z;
            was[2] = 0.0;
            was[3] = 0.0;
        } else if (++was[2] > 45.0 && here > 2) {
            was[2] = 0.0;
            Vec3d on = this.towards(x, z, here);
            if (on != null) {
                int bx = (int)Math.floor(on.x), bz = (int)Math.floor(on.z);
                boolean gap = ++was[3] >= PATIENCE && who.pull(Rooms.at(this.run.plot, on.x, p.y, on.z));
                if (gap) {
                    was[3] = 0.0;
                }
                for (int a = -1; a <= 1; a++) {
                    for (int b = -1; b <= 1; b++) {
                        if (bx + a >= 0 && bz + b >= 0 && bx + a < Room.W && bz + b < Room.L && (a == 0 || b == 0)) {
                            this.shut[(bz + b) * Room.W + bx + a] = (byte)(gap ? 0 : 1);
                        }
                    }
                }
                this.anew++;
            }
        }
        if (here == 0) {
            // by the bed: it goes up and down before it
            double t = (who.age + who.getId() * 37) * 0.013;
            return Rooms.at(this.run.plot, Room.BED_X1 + 3.5, 0.0, 188.0 + Math.sin(t) * 30.0);
        }
        Vec3d on = this.towards(x, z, here);
        return on == null ? null : Rooms.at(this.run.plot, on.x, p.y, on.z);
    }

    /** A spot a few steps on. */
    private Vec3d towards(int x, int z, int here) {
        if (here == Integer.MAX_VALUE) {
            // no way from here: out into the open, wherever that is
            for (int r = 1; r < 12; r++) {
                for (int a = -r; a <= r; a++) {
                    for (int b = -r; b <= r; b++) {
                        int nx = x + a, nz = z + b;
                        if (nx >= 0 && nz >= 0 && nx < Room.W && nz < Room.L && this.far[nz * Room.W + nx] < Integer.MAX_VALUE) {
                            return new Vec3d(nx + 0.5, 0.0, nz + 0.5);
                        }
                    }
                }
            }
            return null;
        }
        int cx = x, cz = z;
        for (int step = 0; step < 3; step++) {
            int bx = cx, bz = cz, best = this.far[cz * Room.W + cx];
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    int nx = cx + a, nz = cz + b;
                    if ((a != 0 || b != 0) && nx >= 0 && nz >= 0 && nx < Room.W && nz < Room.L) {
                        int f = this.far[nz * Room.W + nx];
                        if (f < best && (a == 0 || b == 0 || this.far[cz * Room.W + nx] < Integer.MAX_VALUE && this.far[nz * Room.W + cx] < Integer.MAX_VALUE)) {
                            best = f;
                            bx = nx;
                            bz = nz;
                        }
                    }
                }
            }
            if (bx == cx && bz == cz) {
                break;
            }
            cx = bx;
            cz = bz;
        }
        return new Vec3d(cx + 0.5, 0.0, cz + 0.5);
    }
}
