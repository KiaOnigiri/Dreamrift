package com.windykindy49.dreamrift.quiet;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.ScaffoldingBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Util;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.EmptyBlockView;

/**
 * How far it is from every spot of an island to the one who sleeps, for somebody who comes on foot, and which way to turn at each. Walls are nothing to them: the dark goes on in a wall as it does beside it, whatever the
 * wall is made of and however thick it is, and up along something as fast as over the ground. Only to go into a wall costs a little more than to go by it: so they walk round a table, and come in by a door that stands open,
 * if that is about as near. Nobody is the better for having built, and nobody the worse.
 *
 * It is reckoned outwards from the bed, on a helper's time, and anew whenever something has been built or broken; till the new one is ready everybody goes by the old.
 */
final class Field {
    /** One can be there; one can stand on top of it; it opens to a hand; it is wet; one can climb in it; it bears whoever is in it; and no step is heard on it. */
    static final byte PASS = 1, TOP = 2, DOOR = 4, WET = 8, CLIMB = 16, SELF = 32, SOFT = 64;
    /** Cloth hangs there, and over what is under it: anybody walks through it, and no air does. */
    static final byte HANGS = -128;
    /** What hangs so. (What can be drawn aside, only while it is drawn.) */
    static final net.minecraft.registry.tag.TagKey<net.minecraft.block.Block> DRAPES = net.minecraft.registry.tag.TagKey.of(net.minecraft.registry.RegistryKeys.BLOCK, com.windykindy49.dreamrift.Dreamrift.id("quiet_drapes"));

    /** What it costs to go one block on, in ticks of an ordinary walk: on the level, across a corner, up along something, down; and what more to open a door, to go into something solid, to go on within it, through water, stooping. */
    static final int STEP = 8, ASLANT = 11, UP = 6, FALL = 3, OPEN = 4, INTO = 7, WITHIN = 1, SWIM = 1, STOOP = 1;
    /** What it costs the air to get through a door that is shut, and through a wall; and whoever is heard on boards, to set a foot on something soft. */
    static final int DOOR_SHUT = 400, WALL_SHUT = 600, HUSHED = 240;
    static final short NO = Short.MAX_VALUE;

    /** Ways to turn: along the four sides, aslant, up a step, straight up, straight down. */
    static final int[] DI = {1, -1, 0, 0, 1, 1, -1, -1, 1, -1, 0, 0, 0, 0}, DJ = {0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, -1}, DK = {0, 0, 1, -1, 1, -1, 1, -1, 0, 0, 1, -1, 0, 0};
    static final int RISE = 12, SINK = 13;
    static final int N = Island.N, LAYER = N * N, CELLS = Island.CELLS;
    /** More than any one step costs. */
    private static final int RING = 1024;

    /** How somebody goes who is not like the others: what they cannot do costs them so much more. */
    enum Gait {
        /** On foot, by whatever way. */
        FOOT,
        /** Hears itself on boards, and cannot set a foot on what is soft. */
        BOARDS,
        /** Is only moving air: a wall is a wall to it, and so is a door that is shut. */
        AIR
    }

    private static final Map<BlockState, Byte> KNOWN = new ConcurrentHashMap<>();

    static byte of(BlockState s) {
        return s.isAir() ? PASS : KNOWN.computeIfAbsent(s, Field::reckoned);
    }

    private static byte reckoned(BlockState s) {
        if (s.isIn(DRAPES)) {
            return s.contains(net.minecraft.state.property.Properties.OPEN) && s.get(net.minecraft.state.property.Properties.OPEN) ? PASS : (byte)(PASS | HANGS);
        }
        boolean soft = s.isIn(BlockTags.DAMPENS_VIBRATIONS);
        if (s.getBlock() instanceof DoorBlock door) {
            return s.get(DoorBlock.OPEN) ? PASS : door.getBlockSetType().canOpenByHand() ? DOOR : 0;
        }
        if (s.getBlock() instanceof FenceGateBlock) {
            return s.get(FenceGateBlock.OPEN) ? PASS : DOOR;
        }
        if (s.getBlock() instanceof TrapdoorBlock) {
            return (byte)(s.get(TrapdoorBlock.OPEN) ? PASS : s.get(TrapdoorBlock.HALF) == BlockHalf.BOTTOM ? PASS | SELF : TOP);
        }
        if (s.getBlock() instanceof ScaffoldingBlock) {
            return PASS | CLIMB | SELF;
        }
        if (s.isIn(BlockTags.CLIMBABLE)) {
            return PASS | CLIMB;
        }
        VoxelShape shape;
        try {
            shape = s.getCollisionShape(EmptyBlockView.INSTANCE, net.minecraft.util.math.BlockPos.ORIGIN);
        } catch (RuntimeException e) {
            return TOP;                                                      // (a block that will not say how it is shaped by itself)
        }
        if (shape.isEmpty()) {
            return (byte)(PASS | (s.getFluidState().isEmpty() ? 0 : WET) | (soft ? SOFT : 0));
        }
        double top = shape.getMax(Direction.Axis.Y);
        if (top <= 0.26) {
            return (byte)(PASS | SELF | (soft || s.getBlock() instanceof CarpetBlock ? SOFT : 0));
        }
        return (byte)(top > 1.01 ? 0 : TOP | (soft ? SOFT : 0));
    }

    /** What every spot is, shared with the watch, which writes into it as things are built and broken. */
    private final byte[] ground;
    private volatile int[] goals;
    private final Gait gait;
    private volatile short[] cost;
    private volatile byte[] way;
    private short[] spareCost;
    private byte[] spareWay;
    private boolean stale = true;
    private CompletableFuture<Void> work;
    /** How often it has been reckoned, and how long the last time took, in millionths of a second. */
    int times;
    volatile long took;

    Field(byte[] ground, int[] goals, Gait gait) {
        this.ground = ground;
        this.goals = goals;
        this.gait = gait;
    }

    /** Something has been built or broken. */
    void stale() {
        this.stale = true;
    }

    /** It is somewhere else now that they want to get to. */
    void aims(int[] at) {
        this.goals = at;
        this.stale = true;
    }

    boolean ready() {
        return this.cost != null;
    }

    /** Whether what it says is what it would say now. */
    boolean fresh() {
        return !this.stale && (this.work == null || this.work.isDone());
    }

    /** Once a tick: begins to reckon anew if there is reason to. With {@code wait}, the game waits for it. */
    void tick(boolean wait) {
        if (this.work != null && (wait || this.work.isDone())) {
            this.work.join();
            this.work = null;
        }
        if (this.stale && this.work == null) {
            this.stale = false;
            this.times++;
            Runnable all = this::reckon;
            if (wait) {
                all.run();
            } else {
                this.work = CompletableFuture.runAsync(all, Util.getMainWorkerExecutor());
            }
        }
    }

    /** How far it is from here, in ticks of an ordinary walk; {@link #NO} if one cannot be there. */
    int far(int index) {
        short[] c = this.cost;
        return c == null || index < 0 ? NO : c[index];
    }

    /** Which way to turn here, or -1. */
    int way(int index) {
        short[] c = this.cost;
        byte[] w = this.way;
        return c == null || w == null || index < 0 || c[index] == NO || c[index] == 0 ? -1 : w[index];
    }

    static int go(int index, int way) {
        return index + DI[way] + DK[way] * N + DJ[way] * LAYER;
    }

    byte ground(int index) {
        return index < 0 || index >= CELLS ? 0 : this.ground[index];
    }

    /** Whether some cloth hangs there, so that no air comes through. */
    boolean draped(int index) {
        return draped(this.ground, index);
    }

    private static boolean draped(byte[] g, int at) {
        return at >= 0 && at < CELLS && ((g[at] & HANGS) != 0 || at + LAYER < CELLS && (g[at] & PASS) != 0 && (g[at + LAYER] & HANGS) != 0);
    }

    boolean solid(int index) {
        return (this.ground(index) & (PASS | DOOR)) == 0;
    }

    /** Whether whoever is there stands on something soft; or is in the floor under it, for one does not get by a carpet from below either. */
    boolean soft(int index) {
        return soft(this.ground, index);
    }

    /** So many blocks deep a carpet is felt in the floor. */
    private static final int UNDER = 4;

    private static boolean soft(byte[] g, int at) {
        if (at < 0 || at >= CELLS) {
            return false;
        }
        if ((g[at] & SOFT) != 0 || (g[at] & SELF) == 0 && at >= LAYER && (g[at - LAYER] & SOFT) != 0) {
            return true;
        }
        for (int n = 1, up = at + LAYER; (g[at] & (PASS | DOOR)) == 0 && n <= UNDER && up < CELLS; n++, up += LAYER) {
            if ((g[up] & (PASS | DOOR)) != 0) {
                return (g[up] & SOFT) != 0;
            }
        }
        return false;
    }

    /** Whether somebody who is there has something under their feet, or about them, that holds them. */
    boolean held(int index) {
        return (this.ground(index) & (SELF | WET | CLIMB)) != 0 || (this.ground(index - LAYER) & TOP) != 0;
    }

    // ------------------------------------------------------------------------------------------------ reckoning

    private void reckon() {
        long began = System.nanoTime();
        byte[] g = this.ground;
        short[] c = this.spareCost != null ? this.spareCost : new short[CELLS];
        byte[] w = this.spareWay != null ? this.spareWay : new byte[CELLS];
        Arrays.fill(c, NO);
        // where something solid is over one, or beside one: only there does anybody go who has no floor
        byte[] by = new byte[CELLS];
        for (int col = 0; col < LAYER; col++) {
            int since = 1000;
            for (int at = col + (Island.HIGH - 1) * LAYER; at >= 0; at -= LAYER) {
                since = (g[at] & (PASS | DOOR)) == 0 ? 0 : since + 1;
                if (since > 0 && since < 1000) {
                    by[at] = 1;
                }
            }
        }
        for (int at = LAYER; at < CELLS; at++) {
            int i = at % N, k = at / N % N;
            if (i > 0 && k > 0 && i < N - 1 && k < N - 1 && ((g[at - 1] | g[at + 1] | g[at - N] | g[at + N]) & TOP) != 0) {
                by[at] |= 2;
            }
        }
        int[][] pail = new int[RING][];
        int[] full = new int[RING];
        // (beside the bed, wherever something can be there; if it has been walled in, in the walls)
        boolean any = false;
        int[] goals = this.goals;
        for (int goal : goals) {
            any |= (g[goal] & PASS) != 0;
        }
        for (int goal : goals) {
            if (!any || (g[goal] & PASS) != 0) {
                c[goal] = 0;
                full[0] = push(pail, 0, full[0], goal);
            }
        }
        for (int d = 0, empty = 0; empty < RING && d < 32000; ) {
            int b = d & RING - 1;
            if (full[b] == 0) {
                d++;
                empty++;
                continue;
            }
            empty = 0;
            int to = pail[b][--full[b]];
            if (c[to] != d) {
                continue;
            }
            int i = to % N, k = to / N % N, j = to / LAYER;
            boolean open = (g[to] & (PASS | DOOR)) != 0, pass = (g[to] & PASS) != 0, floor = this.standing(g, to);
            // ---- what it costs to be there at all; and what more if one comes in from outside
            int enter, into = 0, bar = 0;
            if (open) {
                enter = STEP + ((g[to] & WET) != 0 ? SWIM : 0);
                bar = this.gait == Gait.AIR ? pass && !draped(g, to) ? 0 : DOOR_SHUT : pass ? 0 : OPEN;
                enter += bar;
                enter += pass && j + 1 < Island.HIGH && (g[to + LAYER] & (PASS | DOOR)) == 0 ? STOOP : 0;
            } else {
                enter = this.gait == Gait.AIR ? WALL_SHUT : STEP + WITHIN;
                into = INTO;
            }
            int hush = this.gait == Gait.BOARDS && soft(g, to) ? HUSHED : 0;
            enter += hush;
            // ---- from beside it
            for (int q = 0; q < 4; q++) {
                int a = i - DI[q], e = k - DK[q];
                if (a < 0 || e < 0 || a >= N || e >= N) {
                    continue;
                }
                int from = to - DI[q] - DK[q] * N;
                boolean in = (g[from] & (PASS | DOOR)) == 0;
                // (over an edge one only falls; but whoever has climbed up beside a floor gets onto it)
                if (in || this.standing(g, from) || floor && by[from] != 0) {
                    full = relax(pail, full, c, w, from, q, d + enter + (in ? 0 : into));
                }
                // up a step
                if (pass && floor && j > 0 && (g[to - LAYER] & TOP) != 0) {
                    int low = from - LAYER;
                    if ((g[low] & PASS) != 0 && (g[from] & PASS) != 0 && this.standing(g, low)) {
                        full = relax(pail, full, c, w, low, 8 + q, d + enter + 1);
                    }
                }
            }
            // ---- from across a corner; in a wall there are none
            if (pass && floor || !open && this.gait != Gait.AIR) {
                for (int q = 4; q < 8; q++) {
                    int a = i - DI[q], e = k - DK[q];
                    if (a < 0 || e < 0 || a >= N || e >= N) {
                        continue;
                    }
                    int from = to - DI[q] - DK[q] * N;
                    boolean in = (g[from] & (PASS | DOOR)) == 0;
                    if (open ? in && this.gait != Gait.AIR || (g[from] & PASS) != 0 && this.standing(g, from) && (g[to - DI[q]] & g[to - DK[q] * N] & PASS) != 0 : in || this.standing(g, from)) {
                        full = relax(pail, full, c, w, from, q, d + enter + ASLANT - STEP + (in ? 0 : into));
                    }
                }
            }
            // ---- from over it, down
            if (j + 1 < Island.HIGH) {
                int from = to + LAYER;
                boolean in = (g[from] & (PASS | DOOR)) == 0;
                if (in || by[from] != 0 || this.standing(g, from)) {
                    // (a trapdoor that is shut is a floor)
                    int down = open ? FALL + ((g[to] & WET) != 0 ? 2 : 0) + (pass ? hush + bar : enter - STEP) : this.gait == Gait.AIR ? enter : UP + hush + (in ? 0 : into);
                    full = relax(pail, full, c, w, from, SINK, d + down + ((g[from] & (SELF | CLIMB)) == SELF ? INTO : 0));
                }
            }
            // ---- from under it, up: along something, or in the shadow of whatever is overhead
            if (j > 0) {
                int from = to - LAYER;
                boolean in = (g[from] & (PASS | DOOR)) == 0;
                boolean along = !open || in || ((g[to] | g[from]) & CLIMB) != 0 || (g[from] & WET) != 0 || ((by[from] | by[to]) & 2) != 0;
                if (along || (by[from] & 1) != 0) {
                    int up = open || this.gait != Gait.AIR ? UP + (pass || !open ? hush + bar : enter - STEP) + (in ? 0 : into) + (along ? 0 : 1) : enter;
                    full = relax(pail, full, c, w, from, RISE, d + up);
                }
            }
        }
        if (this.gait == Gait.FOOT) {
            this.gates(c, g);
        }
        this.spareCost = this.cost;
        this.spareWay = this.way;
        this.way = w;
        this.cost = c;
        this.took = (System.nanoTime() - began) / 1000L;
    }

    /** How far out they come up, as a part of how far the land reaches; if there is not room enough for them there, farther in. */
    static final double[] OUT = {0.72, 0.58, 0.44, 0.30};
    /** How much longer the way from there may be than the straight one, and by so many ticks besides; and how many places have to be found out of doors before nobody has to come up out of the rock itself. */
    static final double ROUND = 1.34;
    static final int BESIDES = 24, ENOUGH = 40;
    private volatile int[][] rims;
    private volatile int last = -1;

    /** Where somebody can come up so far out, or farther: from where the way to the bed is hardly longer than the straight one, with something to stand on, and room for their head. Where there is no such place (deep in a hill, in a mine), in the rock. */
    int[] rim(int out) {
        int[][] r = this.rims;
        return r == null ? new int[0] : r[out];
    }

    /** Where one can stand nowhere: the spot from which it is farthest; -1 if there is none. */
    int last() {
        return this.last;
    }

    private void gates(short[] c, byte[] g) {
        double reach = Math.min(Island.REACH, Island.WIDE - 1);
        int[][] all = new int[OUT.length][256], rock = new int[OUT.length][256];
        int[] many = new int[OUT.length], deep = new int[OUT.length];
        int best = -1;
        for (int col = 0; col < LAYER; col++) {
            int i = col % N - Island.WIDE, k = col / N - Island.WIDE;
            double flat = Math.sqrt(i * i + k * k), far = flat / reach;
            for (int at = col + (Island.HIGH - 2) * LAYER; at >= LAYER; at -= LAYER) {
                int d = c[at], j = at / LAYER - Island.DOWN;
                if (d == NO || d >= 900) {
                    continue;
                }
                boolean open = (g[at] & (PASS | DOOR)) != 0;
                if (open && (best < 0 || d > c[best])) {
                    best = at;
                }
                if (d < 90 || d > Math.sqrt(flat * flat + j * j) * STEP * ROUND + BESIDES) {
                    continue;
                }
                boolean stands = (g[at] & PASS) != 0 && (g[at + LAYER] & PASS) != 0 && this.standing(g, at);
                if (!stands && (open || Math.abs(j) > 5 || (g[at + LAYER] & (PASS | DOOR)) != 0 || (g[at] & TOP) == 0)) {
                    continue;
                }
                for (int r = 0; r < OUT.length; r++) {
                    if (far >= OUT[r] && far <= 1.0) {
                        int[][] into = stands ? all : rock;
                        int[] n = stands ? many : deep;
                        if (n[r] == into[r].length) {
                            into[r] = Arrays.copyOf(into[r], n[r] * 2);
                        }
                        into[r][n[r]++] = at;
                    }
                }
            }
        }
        for (int r = 0; r < OUT.length; r++) {
            all[r] = many[r] < ENOUGH && deep[r] > many[r] ? Arrays.copyOf(rock[r], deep[r]) : Arrays.copyOf(all[r], many[r]);
        }
        this.last = best;
        this.rims = all;
    }

    private boolean standing(byte[] g, int at) {
        return (g[at] & (SELF | WET | CLIMB)) != 0 || at >= LAYER && (g[at - LAYER] & TOP) != 0;
    }

    private static int[] relax(int[][] pail, int[] full, short[] c, byte[] w, int from, int way, int far) {
        if (far < c[from]) {
            c[from] = (short)far;
            w[from] = (byte)way;
            int b = far & RING - 1;
            full[b] = push(pail, b, full[b], from);
        }
        return full;
    }

    private static int push(int[][] pail, int b, int n, int what) {
        if (pail[b] == null) {
            pail[b] = new int[64];
        } else if (n == pail[b].length) {
            pail[b] = Arrays.copyOf(pail[b], n * 2);
        }
        pail[b][n] = what;
        return n + 1;
    }
}
