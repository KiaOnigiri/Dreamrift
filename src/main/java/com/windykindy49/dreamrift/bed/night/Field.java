package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.math.Vec3d;

/**
 * The ways to the bed. For every spot of the floor it knows how far it is from there to the bed, so that whoever goes there has only to step
 * to the neighbour that is nearer. What stands in the room from the start is known from its drawing; what somebody has built across a way
 * is found out by walking into it: whoever does feels about for as far as it reaches, and all of them know it from then on. Then the way
 * round is taken, if there is one that is not much longer; where there is none, what has been built is taken apart, a piece at a time.
 */
public final class Field {
    private static final Map<Integer, byte[]> GROUND = new java.util.concurrent.ConcurrentHashMap<>();
    private final NightRun run;
    private int[] far;
    /** What has been found out: 0 nothing, 1 somebody has built there, 2 one got no further there, and nobody knows why. */
    private final byte[] shut = new byte[Room.W * Room.L];
    /** Of each that is on its way: how near it has come; for how long no nearer; how many times it has come to where it knew there was no way, and how near that was; by which reckoning. */
    private final Map<Integer, double[]> stuck = new HashMap<>();
    private int again, anew, reckoned;
    /** How far about one feels that has walked into something, in blocks. */
    private static final int FEELS = 5;
    /** How much longer a way round may be before one rather pushes through, in blocks. */
    private static final int ROUND = 34;
    /** How many times one has to find no way on, two seconds and a little each time, before one takes a piece off what stands there. */
    public static int PATIENCE = 3;

    Field(NightRun run) {
        this.run = run;
    }

    /** Has the ground of such a room reckoned before it is asked for. */
    public static void known(int opened) {
        ground(opened);
    }

    /** What one walks on in a room where these places stand open: 0 nothing in the way, 1 a step up, 2 no way. */
    private static byte[] ground(int opened) {
        byte[] had = GROUND.get(opened);
        return had != null ? had : GROUND.computeIfAbsent(opened, o -> {
            Map<String, Boolean> open = new HashMap<>();
            byte[] g = new byte[Room.W * Room.L];
            for (int z = 0; z < Room.L; z++) {
                for (int x = 0; x < Room.W; x++) {
                    boolean a = open.computeIfAbsent(Opened.at(o, x, 0, z), Field::open), b = open.computeIfAbsent(Opened.at(o, x, 1, z), Field::open), c = open.computeIfAbsent(Opened.at(o, x, 2, z), Field::open);
                    g[z * Room.W + x] = (byte)(a && b ? 0 : b && c ? 1 : 2);
                }
            }
            return g;
        });
    }

    private byte[] ground() {
        return ground(this.run.opened() & Opened.WAYS);
    }

    /** Whether one can walk through this material of the room. */
    public static boolean open(String state) {
        for (String s : new String[]{"minecraft:air", "bed_pile", "bed_dust", "bed_fringe", "bed_sheet", "bed_yarn", "bed_loops", "bed_ribbon", "minecraft:light"}) {
            if (state.contains(s)) {
                return true;
            }
        }
        return false;
    }

    /** Whether something could be laid on this spot of the floor, and be come to. */
    public static boolean free(int opened, int x, int z) {
        return x > 0 && z > 0 && x < Room.W - 1 && z < Room.L - 1 && ground(opened)[z * Room.W + x] == 0;
    }

    private static boolean goal(int x, int z) {
        return x >= Room.BED_X1 + 2 && x <= Room.BED_X1 + 4 && z >= Room.BED_Z0 + 4 && z <= 226 || z >= Room.BED_Z0 - 4 && z <= Room.BED_Z0 - 2 && x >= 4 && x <= Room.BED_X1;
    }

    void tick() {
        if (this.again > 0) {
            this.again--;
        }
        if (this.far == null || this.anew > 0 && this.again == 0) {
            // (what was found built somewhere and is there no longer is a way again)
            for (int i = 0; i < this.shut.length; i++) {
                if (this.shut[i] == 1 && !this.built(i % Room.W, i / Room.W) || this.shut[i] == 2 && this.reckoned % 16 == 0) {
                    this.shut[i] = 0;
                }
            }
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
        byte[] g = this.ground();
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
        this.reckoned++;
    }

    /** Whether something that is not of the room stands on this spot of the floor, so that there is no going over it. */
    private boolean built(int x, int z) {
        return this.ground()[z * Room.W + x] < 2 && !(this.passes(x, 0, z) && this.passes(x, 1, z) || this.passes(x, 1, z) && this.passes(x, 2, z));
    }

    private boolean passes(int x, int y, int z) {
        net.minecraft.util.math.BlockPos p = Rooms.pos(this.run.plot, x, y, z);
        return this.run.world().getBlockState(p).getCollisionShape(this.run.world(), p).isEmpty();
    }

    /** Feels about from a spot: what is built there is known from now on. True if there is anything. */
    private boolean feel(int x, int z) {
        boolean any = false;
        for (int b = Math.max(0, z - FEELS); b <= Math.min(Room.L - 1, z + FEELS); b++) {
            for (int a = Math.max(0, x - FEELS); a <= Math.min(Room.W - 1, x + FEELS); a++) {
                boolean is = this.built(a, b);
                if (is || this.shut[b * Room.W + a] == 1) {
                    this.shut[b * Room.W + a] = (byte)(is ? 1 : 0);
                }
                any |= is;
            }
        }
        return any;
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
        // whoever comes no nearer finds that something stands there
        double[] was = this.stuck.computeIfAbsent(who.getId(), k -> new double[]{here, 0.0, 0.0, here, this.reckoned});
        if (was[4] != this.reckoned) {
            was[4] = this.reckoned;
            was[0] = was[3] = here;
        } else if (here < was[0]) {
            was[0] = here;
            was[1] = 0.0;
            if (here < was[3] - 5.0) {
                was[2] = 0.0;
            }
        }
        if (++was[1] > 45.0 && here > 2) {
            was[1] = 0.0;
            Vec3d on = this.towards(x, z, here);
            if (on != null) {
                // where it knew of it, and has come all the same, there is no way round: in the end it takes a piece off
                if (this.through(x, z, here)) {
                    was[3] = here;
                    if (++was[2] >= PATIENCE && who.pull(Rooms.at(this.run.plot, on.x, p.y, on.z))) {
                        was[2] = 0.0;
                    }
                }
                if (!this.feel(x, z)) {
                    int bx = (int)Math.floor(on.x), bz = (int)Math.floor(on.z);
                    for (int k = 0; k < 5; k++) {
                        int a = bx + (k == 1 ? 1 : k == 2 ? -1 : 0), b = bz + (k == 3 ? 1 : k == 4 ? -1 : 0);
                        if (a >= 0 && b >= 0 && a < Room.W && b < Room.L) {
                            this.shut[b * Room.W + a] = 2;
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

    /** Whether the way from here leads, in the next few steps, through what is known to be shut. */
    private boolean through(int x, int z, int here) {
        int cx = x, cz = z;
        for (int step = 0; step < 4 && here < Integer.MAX_VALUE; step++) {
            int best = this.far[cz * Room.W + cx], bx = cx, bz = cz;
            for (int k = 0; k < 4; k++) {
                int nx = cx + (k == 0 ? 1 : k == 1 ? -1 : 0), nz = cz + (k == 2 ? 1 : k == 3 ? -1 : 0);
                if (nx >= 0 && nz >= 0 && nx < Room.W && nz < Room.L && this.far[nz * Room.W + nx] < best) {
                    best = this.far[nz * Room.W + nx];
                    bx = nx;
                    bz = nz;
                }
            }
            if (bx == cx && bz == cz) {
                return false;
            }
            cx = bx;
            cz = bz;
            if (this.shut[cz * Room.W + cx] > 0) {
                return true;
            }
        }
        // (nor is there any way at all where it has got to)
        return here == Integer.MAX_VALUE;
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
