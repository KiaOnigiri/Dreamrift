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
 * How far it is from every spot of an island to the one who sleeps, for somebody who comes on foot, and which way to turn at each. An open door is better than a shut one, and a shut
 * one better than a wall; but a wall stops nobody: the dark seeps through it, slowly, and somewhat faster where it is thick, because there it is at home. Whoever has nothing to climb by
 * rises in the shadow under the floor. So there is always a way, and those who build only choose which.
 *
 * It is reckoned outwards from the bed, on a helper's time, and anew whenever something has been built or broken; till the new one is ready everybody goes by the old.
 */
final class Field {
    /** One can be there; one can stand on top of it; it opens to a hand; it is wet; one can climb in it; it bears whoever is in it; and no step is heard on it. */
    static final byte PASS = 1, TOP = 2, DOOR = 4, WET = 8, CLIMB = 16, SELF = 32, SOFT = 64;

    /** What it costs to go one block on, in ticks of an ordinary walk; to open a door; to climb a wall, a ladder, the shadow; to seep into a wall, and on within it; to swim; to stoop. */
    static final int STEP = 8, ASLANT = 11, UP = 13, FALL = 3, OPEN = 18, WALL = 26, LADDER = 18, SHADOW = 44, SEEP = 34, DEEP = 12, SWIM = 15, STOOP = 14;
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

    boolean solid(int index) {
        return (this.ground(index) & (PASS | DOOR)) == 0;
    }

    /** Whether whoever is there stands on something soft. */
    boolean soft(int index) {
        return (this.ground(index) & SOFT) != 0 || (this.ground(index) & SELF) == 0 && (this.ground(index - LAYER) & SOFT) != 0;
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
        // where something solid is over one not too far up, or beside one: only there does anybody go who has no floor
        byte[] by = new byte[CELLS];
        for (int col = 0; col < LAYER; col++) {
            int since = 1000;
            for (int at = col + (Island.HIGH - 1) * LAYER; at >= 0; at -= LAYER) {
                since = (g[at] & (PASS | DOOR)) == 0 ? 0 : since + 1;
                if (since > 0 && since <= 24) {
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
            // ---- what it costs to be there at all
            int enter;
            if (open) {
                enter = (g[to] & WET) != 0 ? SWIM : STEP;
                enter += pass ? 0 : this.gait == Gait.AIR ? 400 : OPEN;
                enter += pass && j + 1 < Island.HIGH && (g[to + LAYER] & (PASS | DOOR)) == 0 ? STOOP : 0;
                if (this.gait == Gait.BOARDS && ((g[to] & SOFT) != 0 || (g[to] & SELF) == 0 && j > 0 && (g[to - LAYER] & SOFT) != 0)) {
                    enter += 240;
                }
            } else {
                boolean thick = i > 0 && k > 0 && j > 0 && i < N - 1 && k < N - 1 && j < Island.HIGH - 1
                    && ((g[to - 1] | g[to + 1] | g[to - N] | g[to + N] | g[to - LAYER] | g[to + LAYER]) & (PASS | DOOR)) == 0;
                enter = this.gait == Gait.AIR ? 600 : thick ? DEEP : SEEP;
            }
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
                    full = relax(pail, full, c, w, from, q, d + enter);
                }
                // up a step
                if (pass && floor && j > 0 && (g[to - LAYER] & TOP) != 0) {
                    int low = from - LAYER;
                    if ((g[low] & PASS) != 0 && (g[from] & PASS) != 0 && this.standing(g, low)) {
                        full = relax(pail, full, c, w, low, 8 + q, d + enter + UP - STEP);
                    }
                }
            }
            // ---- from across a corner
            if (pass && floor) {
                for (int q = 4; q < 8; q++) {
                    int a = i - DI[q], e = k - DK[q];
                    if (a < 0 || e < 0 || a >= N || e >= N) {
                        continue;
                    }
                    int from = to - DI[q] - DK[q] * N;
                    if ((g[from] & PASS) != 0 && this.standing(g, from) && (g[to - DI[q]] & g[to - DK[q] * N] & PASS) != 0) {
                        full = relax(pail, full, c, w, from, q, d + enter + ASLANT - STEP);
                    }
                }
            }
            // ---- from over it, down
            if (j + 1 < Island.HIGH) {
                int from = to + LAYER;
                boolean in = (g[from] & (PASS | DOOR)) == 0;
                if (in || by[from] != 0 || this.standing(g, from)) {
                    // (a trapdoor that is shut is a floor)
                    full = relax(pail, full, c, w, from, SINK, d + (open ? (g[to] & WET) != 0 ? 8 : FALL : enter) + ((g[from] & (SELF | CLIMB)) == SELF ? SEEP : 0));
                }
            }
            // ---- from under it, up
            if (j > 0) {
                int from = to - LAYER;
                boolean in = (g[from] & (PASS | DOOR)) == 0;
                int up = !open || in ? enter + 6 : ((g[to] | g[from]) & CLIMB) != 0 ? LADDER : (g[from] & WET) != 0 ? SWIM - 2 : ((by[from] | by[to]) & 2) != 0 ? WALL : (by[from] & 1) != 0 ? SHADOW : -1;
                if (up > 0) {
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
    private volatile int[][] rims;
    private volatile int last = -1;

    /** Where somebody can come up so far out, or farther: with a way from there to the bed that is neither short nor endless, something to stand on, and room for their head. */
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
        int[][] all = new int[OUT.length][];
        int[] many = new int[OUT.length];
        int best = -1;
        for (int col = 0; col < LAYER; col++) {
            int i = col % N - Island.WIDE, k = col / N - Island.WIDE;
            double far = Math.sqrt(i * i + k * k) / reach;
            for (int at = col + (Island.HIGH - 2) * LAYER; at >= LAYER; at -= LAYER) {
                int d = c[at];
                if (d == NO || d >= 900) {
                    continue;
                }
                if ((g[at] & (PASS | DOOR)) != 0 && (best < 0 || d > c[best])) {
                    best = at;
                }
                if (d < 90 || (g[at] & PASS) == 0 || (g[at + LAYER] & PASS) == 0 || !this.standing(g, at)) {
                    continue;
                }
                for (int r = 0; r < OUT.length; r++) {
                    if (far >= OUT[r]) {
                        all[r] = all[r] == null ? new int[256] : many[r] == all[r].length ? Arrays.copyOf(all[r], many[r] * 2) : all[r];
                        all[r][many[r]++] = at;
                    }
                }
            }
        }
        for (int r = 0; r < OUT.length; r++) {
            all[r] = all[r] == null ? new int[0] : Arrays.copyOf(all[r], many[r]);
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
