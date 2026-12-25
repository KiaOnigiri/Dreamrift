package com.windykindy49.dreamrift.plane;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * What the Eater of Dreams lies in. It is a nest, and woven as a bird would weave one, if it carried off what people dream of instead of twigs: a round floor of fleece that has been lain
 * flat, a basket of wattle under it, a brim with other people's doors, beds, lamps and windows caught in it, and long teeth that bend over all of it like a mouth about to close.
 *
 * <p>All of it is told in the nest's own measures: along the way through it, across it, up from the floor, with its middle at nought. States are written as commands write them, and as if the
 * way ran east. Nothing here knows of the game, so that it can be drawn without it (tools/preview/nest.sh).
 */
public final class NestBowl {
    /** Takes a block of it. */
    public interface Put {
        void put(int along, int across, int up, String state);
    }

    /** How far the floor reaches from its middle, how far everything does, and how deep the basket hangs. */
    public static final int FLOOR_R = 14, REACH = FLOOR_R + 7, DEEP = 12, HIGH = 19;
    private static final double TAU = Math.PI * 2.0;
    /** Half as wide as the gap by which one comes in, as an angle about the middle. */
    private static final double GAP = 0.23;
    private static final int GREAT = 9;
    private static final String WATTLE = "dreamrift:nest_wattle", FLEECE = "dreamrift:matted_dream", STONE = "dreamrift:dreamstone", GNAWED = "dreamrift:gnawed_dreamstone";

    private final long seed;
    private final Put out;
    private final Random random;
    private final Map<Long, String> laid = new HashMap<>();
    private final java.util.Set<Long> kept = new java.util.HashSet<>();
    private final Map<Long, Integer> hung = new java.util.LinkedHashMap<>();

    private NestBowl(long seed, Put out) {
        this.seed = seed;
        this.out = out;
        this.random = new Random(seed * 31L + 7L);
    }

    /** What is known of a nest that has been laid: the keys of what no bite takes, the long teeth and what hangs from them; and of what hangs there, how many links of chain are over each. */
    public record Laid(java.util.Set<Long> kept, Map<Long, Integer> hung) {
    }

    /** Lays it. */
    public static Laid build(long seed, Put out) {
        NestBowl all = new NestBowl(seed, out);
        all.all();
        return new Laid(all.kept, all.hung);
    }

    /** Where a key is: along, across, up. */
    public static int along(long key) {
        return (int)(key >> 40) - 64;
    }

    public static int across(long key) {
        return (int)(key >> 20 & 0xFFFFF) - 64;
    }

    public static int up(long key) {
        return (int)(key & 0xFFFFF) - 64;
    }

    // ------------------------------------------------------------------------------------------------ numbers

    private static double hash(long seed, int x, int y, int z) {
        long h = seed * 0x9E3779B97F4A7C15L ^ x * 0xC2B2AE3D27D4EB4FL ^ y * 0x165667B19E3779F9L ^ z * 0xD6E8FEB86659FD93L;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h >>> 11) * 0x1.0p-53;
    }

    private static double wrap(double v, double by) {
        double r = v % by;
        return r < 0.0 ? r + by : r;
    }

    /** How far one angle is from another. */
    private static double apart(double a, double b) {
        double d = wrap(a - b, TAU);
        return Math.min(d, TAU - d);
    }

    /** A slow swell round the nest: between 0 and 1. */
    private double swell(double ang, int waves, int salt) {
        double p = wrap(ang, TAU) / TAU * waves;
        int i = (int)Math.floor(p);
        double f = p - i;
        f = f * f * (3.0 - 2.0 * f);
        return hash(this.seed, i % waves, salt, 0) * (1.0 - f) + hash(this.seed, (i + 1) % waves, salt, 0) * f;
    }

    /** A slow noise in space: between 0 and 1, in lumps about three blocks wide. */
    private double lumps(int a, int c, int u, int salt) {
        double x = a / 3.3 + 40.0, y = u / 2.4 + 40.0, z = c / 3.3 + 40.0;
        int i = (int)x, j = (int)y, k = (int)z;
        double fx = x - i, fy = y - j, fz = z - k, sum = 0.0;
        for (int n = 0; n < 8; n++) {
            sum += hash(this.seed + salt, i + (n & 1), j + (n >> 1 & 1), k + (n >> 2)) * ((n & 1) == 0 ? 1.0 - fx : fx) * ((n >> 1 & 1) == 0 ? 1.0 - fy : fy) * ((n >> 2) == 0 ? 1.0 - fz : fz);
        }
        return sum;
    }

    /** How far an angle is from the way in. */
    private static double fromEntry(double ang) {
        return apart(ang, Math.PI);
    }

    // ------------------------------------------------------------------------------------------------ the floor

    /** What a spot of the floor is laid with: fleece in the middle, and three arms of it that wind outwards over the stone, thinner and thinner. */
    public static String floor(long seed, int along, int across) {
        double d = Math.hypot(along, across), ang = Math.atan2(across, along);
        double grit = hash(seed, along, 5, across);
        if (d < 4.4 + grit * 0.9) {
            return FLEECE;
        }
        double s = wrap(ang / TAU * 3.0 + d / 12.5 + (grit - 0.5) * 0.05, 1.0), arm = 0.66 - (d - 4.4) * 0.036;
        if (d < 13.4 && s < arm) {
            return FLEECE;
        }
        return d < 12.6 && (s < arm + 0.13 || s > 0.90) ? STONE : GNAWED;
    }

    // ------------------------------------------------------------------------------------------------ setting down

    private static long key(int a, int c, int u) {
        return ((long)(a + 64) << 40) | ((long)(c + 64) << 20) | (u + 64);
    }

    private String has(int a, int c, int u) {
        return this.laid.get(key(a, c, u));
    }

    private void set(int a, int c, int u, String state) {
        this.laid.put(key(a, c, u), state);
        this.out.put(a, c, u, state);
    }

    /** Only where nothing is yet. */
    private void add(int a, int c, int u, String state) {
        if (this.has(a, c, u) == null) {
            this.set(a, c, u, state);
        }
    }

    private static String twigs(Object way) {
        return "dreamrift:nest_twigs[facing=" + way + "]";
    }

    /** A length of a tooth, with so many before it to the tip. */
    private static String fang(String way, int left) {
        return "dreamrift:nest_fang[facing=" + way + ",thick=" + (left <= 0 ? "tip" : left == 1 ? "middle" : left == 2 ? "base" : "root") + "]";
    }

    /** The four winds, with the sun: the way through the nest runs to the first of them, and what lies across it to the second. */
    private enum Wind {
        EAST(1, 0), SOUTH(0, 1), WEST(-1, 0), NORTH(0, -1);

        final int x, z;

        Wind(int x, int z) {
            this.x = x;
            this.z = z;
        }

        Wind on(int turns) {
            return values()[Math.floorMod(this.ordinal() + turns, 4)];
        }

        String axis() {
            return this.x != 0 ? "x" : "z";
        }

        @Override
        public String toString() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** The nearest of the four winds to an angle. */
    private static Wind wind(double ang) {
        return Wind.EAST.on((int)Math.round(ang / (Math.PI / 2.0)));
    }

    // ------------------------------------------------------------------------------------------------ the whole of it

    private void all() {
        for (int a = -FLOOR_R; a <= FLOOR_R; a++) {
            for (int c = -FLOOR_R; c <= FLOOR_R; c++) {
                if (a * a + c * c <= FLOOR_R * FLOOR_R + 3) {
                    this.set(a, c, 0, floor(this.seed, a, c));
                    this.set(a, c, -1, WATTLE);
                }
            }
        }
        this.basket();
        this.brim();
        this.teeth();
        this.finds();
        this.under();
        this.ends();
    }

    /** How far the basket reaches from the middle at a height below the floor. */
    private static double side(int u) {
        double t = -u / (DEEP - 0.6);
        return t >= 1.0 ? 0.0 : (FLOOR_R + 1.6) * Math.sqrt(1.0 - t * t);
    }

    private void basket() {
        for (int u = -1; u > -DEEP; u--) {
            double from = side(u), next = side(u - 1);
            for (int a = -REACH; a <= REACH; a++) {
                for (int c = -REACH; c <= REACH; c++) {
                    double d = Math.hypot(a, c);
                    // as thick as it takes for no light to come through between one course and the next
                    if (d > from || d < Math.min(from - 1.3, next - 0.4)) {
                        continue;
                    }
                    double h = hash(this.seed, a, u, c);
                    if (u < -3 && h < 0.05) {
                        continue;
                    }
                    this.add(a, c, u, this.lumps(a, c, u, 11) > 0.71 ? FLEECE : h > 0.90 ? log(Math.atan2(c, a)) : WATTLE);
                }
            }
        }
    }

    /** A stem of dream wood laid along the rim. */
    private static String log(double ang) {
        return "dreamrift:sleep_log[axis=" + (Math.abs(Math.sin(ang)) > Math.abs(Math.cos(ang)) ? "x" : "z") + "]";
    }

    /** How high the brim stands at an angle: lowest where one comes in, highest behind the one who sleeps here. */
    private double height(double ang) {
        double e = fromEntry(ang);
        return e < GAP ? -1.0 : 1.2 + 1.9 * (0.5 - 0.5 * Math.cos(Math.min(Math.PI, e))) + 1.9 * this.swell(ang, 13, 3) - (e < 0.5 ? 1.2 : 0.0);
    }

    private void brim() {
        for (int a = -REACH; a <= REACH; a++) {
            for (int c = -REACH; c <= REACH; c++) {
                double d = Math.hypot(a, c), ang = Math.atan2(c, a), high = this.height(ang);
                boolean in = fromEntry(ang) < GAP;
                for (int u = 0; u <= 6; u++) {
                    double inner = FLOOR_R + 0.55 + 0.42 * u, outer = inner + 2.0 - 0.28 * u + 0.5 * this.swell(ang, 29, 5);
                    if (d < inner || d > outer || u > high && u > 0 || in && u >= 0 && Math.abs(c) <= 3 && a < 0) {
                        continue;
                    }
                    // lined with fleece on the side where it lies
                    this.add(a, c, u, d < inner + 0.9 && u < 0.4 + 2.4 * this.swell(ang, 11, 6) ? FLEECE : hash(this.seed, a, u + 40, c) > 0.86 ? log(ang) : WATTLE);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ teeth

    private double greatAt(int n) {
        double from = Math.PI + 0.36, span = TAU - 0.72;
        return from + span * n / (GREAT - 1.0) + (n == 0 || n == GREAT - 1 ? 0.0 : (hash(this.seed, n, 1, 9) - 0.5) * 0.16);
    }

    private void teeth() {
        for (int n = 0; n < GREAT; n++) {
            double ang = this.greatAt(n), ca = Math.cos(ang), sa = Math.sin(ang), back = Math.sin(Math.PI * n / (GREAT - 1.0));
            // it leans outwards at its foot, and bends over the floor towards its end
            double d = FLOOR_R + 1.9, up = -3.0, turn = -0.30, whole = 17.5 + 3.5 * back + (hash(this.seed, n, 2, 9) - 0.5) * 2.4, bend = 1.36 + (hash(this.seed, n, 3, 9) - 0.5) * 0.24;
            Wind in = wind(ang + Math.PI);
            int la = 0, lc = 0, lu = 0;
            for (double s = 0.0; s < 1.0; s += 0.2 / whole) {
                double q = turn + (bend - turn) * Math.pow(s, 1.7);
                d -= Math.sin(q) * 0.2;
                up += Math.cos(q) * 0.2;
                double wide = 1.62 * Math.pow(1.0 - s, 0.8) + 0.30, x = ca * d, z = sa * d;
                la = (int)Math.round(x);
                lc = (int)Math.round(z);
                lu = (int)Math.floor(up);
                int k = (int)Math.ceil(wide);
                for (int i = -k; i <= k; i++) {
                    for (int j = -k; j <= k; j++) {
                        for (int h = -1; h <= 1; h++) {
                            double da = la + i - x, dc = lc + j - z, du = (lu + h + 0.5 - up) * 0.9;
                            if (da * da + dc * dc + du * du <= wide * wide || i == 0 && j == 0 && h == 0) {
                                this.set(la + i, lc + j, lu + h, fang("up", 9));
                                this.kept.add(key(la + i, lc + j, lu + h));
                            }
                        }
                    }
                }
            }
            // its point
            for (int k = 1; k <= 3; k++) {
                this.set(la + in.x * k, lc + in.z * k, lu, fang(in.toString(), 3 - k));
                this.kept.add(key(la + in.x * k, lc + in.z * k, lu));
            }
            this.hang(la, lc, lu, n);
        }
        // and small ones between them, along the brim
        for (int n = 0; n < 60; n++) {
            double ang = TAU * n / 60.0 + (hash(this.seed, n, 4, 9) - 0.5) * 0.05, d = FLOOR_R + 1.3 + hash(this.seed, n, 5, 9) * 0.6;
            if (fromEntry(ang) < GAP + 0.10 || this.near(ang) < 0.15 || this.near(ang) > 0.24 || hash(this.seed, n, 6, 9) < 0.20) {
                continue;
            }
            int a = (int)Math.round(Math.cos(ang) * d), c = (int)Math.round(Math.sin(ang) * d), u = 0;
            while (this.has(a, c, u) != null && u < 7) {
                u++;
            }
            this.tooth(a, c, u, 2 + (int)(hash(this.seed, n, 7, 9) * 2.6));
        }
    }

    /** How far an angle is from the nearest of the great teeth. */
    private double near(double ang) {
        double best = 9.0;
        for (int n = 0; n < GREAT; n++) {
            best = Math.min(best, apart(ang, this.greatAt(n)));
        }
        return best;
    }

    private void tooth(int a, int c, int u, int tall) {
        for (int k = 0; k < tall; k++) {
            int left = tall - 1 - k;
            this.set(a, c, u + k, fang("up", left));
        }
    }

    /** Something hangs from the end of a great tooth on a chain. */
    private void hang(int a, int c, int u, int n) {
        int under = u - 1;
        while (under > 5 && this.has(a, c, under) != null) {
            under--;
        }
        int links = 2 + (int)(hash(this.seed, n, 8, 9) * 4.0);
        for (int k = 0; k <= links; k++) {
            this.kept.add(key(a, c, under - k));
            if (k < links) {
                this.add(a, c, under - k, "minecraft:chain");
            }
        }
        this.hung.put(key(a, c, under - links), links);
        this.add(a, c, under - links, n % 3 == 1 ? "dreamrift:dream_mobile" : n % 3 == 2 ? "minecraft:lantern[hanging=true]"
            : "dreamrift:moth_lantern[hanging=true]");
    }

    // ------------------------------------------------------------------------------------------------ what it has carried off

    /** Sets a piece down on the brim, seen from the middle of the floor: x to the right, y up, z away from the middle. */
    private final class Find {
        private final int a, c, u;
        private final Wind away, right;

        Find(double ang, double far) {
            this.away = wind(ang);
            this.right = this.away.on(1);
            this.a = (int)Math.round(Math.cos(ang) * far);
            this.c = (int)Math.round(Math.sin(ang) * far);
            int top = 6;
            while (top > 0 && NestBowl.this.has(this.a, this.c, top) == null) {
                top--;
            }
            this.u = top + 1;
        }

        Wind in() {
            return this.away.on(2);
        }

        void set(int x, int y, int z, String state) {
            NestBowl.this.set(this.a + this.right.x * x + this.away.x * z, this.c + this.right.z * x + this.away.z * z, this.u + y, state);
        }

        /** Whatever it stands on reaches down to the brim. */
        void ground(int x0, int x1, int z0, int z1) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    for (int y = -1; y > -5; y--) {
                        int ga = this.a + this.right.x * x + this.away.x * z, gc = this.c + this.right.z * x + this.away.z * z;
                        if (NestBowl.this.has(ga, gc, this.u + y) != null || Math.hypot(ga, gc) < FLOOR_R + 0.4) {
                            break;
                        }
                        NestBowl.this.set(ga, gc, this.u + y, y == -1 && NestBowl.this.random.nextInt(3) == 0 ? FLEECE : WATTLE);
                    }
                }
            }
        }
    }

    private static String stairs(String block, Wind up, boolean upside) {
        return "minecraft:" + block + "[facing=" + up + ",half=" + (upside ? "top" : "bottom") + "]";
    }

    /** A pane, or a piece of a fence, that joins what is to the right of it and to the left. */
    private static String pane(String block, Wind right) {
        return "minecraft:" + block + "[" + right + "=true," + right.on(2) + "=true]";
    }

    private void finds() {
        int kinds = 8;
        for (int n = 0; n + 1 < GREAT; n++) {
            double ang = (this.greatAt(n) + this.greatAt(n + 1)) / 2.0;
            Find f = new Find(ang, FLOOR_R + 2.4);
            switch (n % kinds) {
                case 0 -> this.lamp(f);
                case 1 -> this.door(f);
                case 2 -> this.bed(f);
                case 3 -> this.house(f);
                case 4 -> this.tree(f);
                case 5 -> this.window(f);
                case 6 -> this.shelves(f);
                default -> this.table(f);
            }
        }
    }

    /** A street lamp, still lit. */
    private void lamp(Find f) {
        f.ground(0, 0, 0, 0);
        f.set(0, 0, 0, "minecraft:polished_blackstone_wall");
        for (int y = 1; y <= 3; y++) {
            f.set(0, y, 0, "minecraft:dark_oak_fence");
        }
        f.set(0, 4, 0, "minecraft:dark_oak_fence[" + f.in() + "=true]");
        f.set(0, 4, -1, "minecraft:dark_oak_fence[" + f.away + "=true]");
        f.set(0, 3, -1, "minecraft:lantern[hanging=true]");
    }

    /** Somebody's front door, ajar, with the light of the hall behind it, and no house. */
    private void door(Find f) {
        f.ground(-1, 1, -1, 1);
        String post = "minecraft:stripped_spruce_log";
        for (int s : new int[]{-1, 1}) {
            for (int y = 0; y <= 2; y++) {
                f.set(s, y, 0, post);
            }
        }
        f.set(0, 2, 0, "minecraft:stripped_spruce_log[axis=" + f.right.axis() + "]");
        f.set(-1, 3, 0, stairs("dark_oak_stairs", f.right, false));
        f.set(0, 3, 0, "minecraft:dark_oak_planks");
        f.set(1, 3, 0, stairs("dark_oak_stairs", f.right.on(2), false));
        for (int y = 0; y <= 1; y++) {
            f.set(0, y, 0, "minecraft:spruce_door[facing=" + f.away + ",half=" + (y == 0 ? "lower" : "upper") + ",hinge=left,open=false]");
        }
        f.set(0, 0, -1, stairs("stone_brick_stairs", f.away, false));
        f.set(1, 2, -1, "minecraft:lantern[hanging=true]");
        f.set(1, 3, -1, stairs("dark_oak_stairs", f.away, true));
        f.set(-1, 0, -1, "minecraft:potted_blue_orchid");
    }

    /** A bed with its night table: the one who slept in it does not dream any more. */
    private void bed(Find f) {
        f.ground(-1, 1, -1, 1);
        f.set(0, 0, 0, "minecraft:purple_bed[facing=" + f.right + ",part=foot]");
        f.set(1, 0, 0, "minecraft:purple_bed[facing=" + f.right + ",part=head]");
        f.set(1, 0, 1, "minecraft:barrel[facing=up]");
        f.set(1, 1, 1, "dreamrift:night_candle[lit=true]");
        f.set(0, 0, 1, "minecraft:light_blue_carpet");
        f.set(-1, 0, 1, "minecraft:light_blue_carpet");
        f.set(-1, 0, 0, stairs("spruce_stairs", f.right.on(2), false));
    }

    /** The corner of a house, with its roof on and a light in the window. */
    private void house(Find f) {
        f.ground(-2, 2, 0, 2);
        for (int x = -2; x <= 2; x++) {
            for (int z = 0; z <= 2; z++) {
                boolean corner = Math.abs(x) == 2 && z != 1;
                for (int y = 0; y <= 2; y++) {
                    if (Math.abs(x) == 2 || z != 1) {
                        f.set(x, y, z, corner ? "minecraft:dark_oak_log" : y == 0 ? "minecraft:mossy_stone_bricks" : "minecraft:white_terracotta");
                    }
                }
            }
        }
        f.set(0, 1, 0, pane("yellow_stained_glass_pane", f.right));
        f.set(0, 1, 1, "minecraft:shroomlight");
        f.set(-1, 1, -1, "minecraft:spruce_trapdoor[facing=" + f.in() + ",half=bottom,open=true]");
        f.set(1, 1, -1, "minecraft:spruce_trapdoor[facing=" + f.in() + ",half=bottom,open=true]");
        // the roof: its ridge runs away from the middle, and one end of it has been bitten off
        for (int z = -1; z <= 3; z++) {
            for (int k = 0; k < 3; k++) {
                if (z == 3 && k == 0 || z == 3 && k == 1 && this.random.nextBoolean()) {
                    continue;
                }
                f.set(-3 + k, 2 + k, z, stairs("deepslate_tile_stairs", f.right, false));
                f.set(3 - k, 2 + k, z, stairs("deepslate_tile_stairs", f.right.on(2), false));
                if (k > 0 && z >= 0 && z <= 2) {
                    f.set(-3 + k, 1 + k, z, "minecraft:dark_oak_planks");
                    f.set(3 - k, 1 + k, z, "minecraft:dark_oak_planks");
                }
            }
            f.set(0, 4, z, "minecraft:deepslate_tiles");
            if (z == 0 || z == 2) {
                f.set(0, 3, z, z == 0 ? "minecraft:spruce_planks" : "minecraft:dark_oak_planks");
            }
        }
        f.set(1, 4, 2, "minecraft:bricks");
        f.set(1, 5, 2, "minecraft:brick_wall");
    }

    /** A tree out of a garden, with a swing. */
    private void tree(Find f) {
        f.ground(-1, 1, 0, 1);
        for (int y = 0; y <= 3; y++) {
            f.set(0, y, 1, "dreamrift:sleep_log");
        }
        String leaves = "dreamrift:sleep_leaves[persistent=true]";
        for (int x = -3; x <= 3; x++) {
            for (int y = 3; y <= 6; y++) {
                for (int z = -2; z <= 4; z++) {
                    double q = x * x / 8.4 + (y - 4.4) * (y - 4.4) / 3.0 + (z - 1) * (z - 1) / 8.4;
                    // bitten on one side
                    double b = (x - 3.2) * (x - 3.2) + (y - 5.4) * (y - 5.4) + (z + 1.0) * (z + 1.0);
                    if (q + (this.random.nextDouble() - 0.5) * 0.35 < 1.0 && b > 4.4 && !(x == 0 && z == 1 && y < 5)) {
                        f.set(x, y, z, leaves);
                    }
                }
            }
        }
        f.set(-2, 2, 0, "minecraft:chain");
        f.set(-2, 1, 0, "minecraft:chain");
        f.set(-2, 0, 0, "minecraft:spruce_slab");
    }

    /** A window with the evening still behind it. */
    private void window(Find f) {
        f.ground(-2, 2, 0, 1);
        for (int x = -2; x <= 2; x++) {
            for (int y = 0; y <= 3; y++) {
                boolean edge = Math.abs(x) == 2 || y == 0 || y == 3;
                if (edge) {
                    f.set(x, y, 0, Math.abs(x) == 2 ? "minecraft:stripped_birch_log" : "minecraft:birch_planks");
                } else {
                    f.set(x, y, 0, x == 0 ? "minecraft:birch_fence" : pane(y == 1 ? "orange_stained_glass_pane" : "pink_stained_glass_pane", f.right));
                    f.set(x, y, 1, x == 0 ? "minecraft:shroomlight" : "dreamrift:cloud_wool");
                }
            }
        }
        f.set(-1, 0, -1, "minecraft:spruce_trapdoor[facing=" + f.in() + ",half=top,open=false]");
        f.set(1, 0, -1, "minecraft:spruce_trapdoor[facing=" + f.in() + ",half=top,open=false]");
        f.set(-1, 1, -1, "minecraft:potted_azure_bluet");
        for (int y = 1; y <= 2; y++) {
            f.set(-2, y, -1, "minecraft:dark_oak_trapdoor[facing=" + f.in() + ",half=bottom,open=true]");
            f.set(2, y, -1, "minecraft:dark_oak_trapdoor[facing=" + f.in() + ",half=bottom,open=true]");
        }
    }

    /** Shelves of books nobody has finished, and a chair. */
    private void shelves(Find f) {
        f.ground(-2, 2, -1, 1);
        for (int x = -1; x <= 2; x++) {
            for (int y = 0; y <= 3 - (x == 2 ? 2 : x == 1 ? 1 : 0); y++) {
                f.set(x, y, 1, "minecraft:bookshelf");
            }
        }
        f.set(2, 2, 1, "minecraft:candle[candles=2,lit=true]");
        f.set(-2, 0, 1, "minecraft:spruce_planks");
        f.set(-2, 1, 1, "dreamrift:music_box");
        f.set(0, 0, 0, stairs("dark_oak_stairs", f.away, false));
        f.set(1, 0, 0, "minecraft:purple_carpet");
        f.set(-1, 0, 0, "minecraft:purple_carpet");
    }

    /** A table laid for somebody, with a cake. */
    private void table(Find f) {
        f.ground(-2, 2, -1, 1);
        for (int x = -1; x <= 1; x++) {
            f.set(x, 0, 0, x == 0 ? "minecraft:spruce_planks" : stairs("spruce_stairs", x < 0 ? f.right.on(2) : f.right, true));
        }
        f.set(-1, 1, 0, "minecraft:white_carpet");
        f.set(0, 1, 0, "minecraft:candle_cake[lit=true]");
        f.set(1, 1, 0, "minecraft:white_carpet");
        f.set(-2, 0, 0, stairs("dark_oak_stairs", f.right.on(2), false));
        f.set(2, 0, 0, stairs("dark_oak_stairs", f.right, false));
        f.set(0, 0, 1, "dreamrift:alarm_clock");
    }

    // ------------------------------------------------------------------------------------------------ below, and what sticks out

    /** What hangs from the basket: teeth, ladders that led somewhere, a lamp or two. */
    private void under() {
        for (int a = -REACH; a <= REACH; a++) {
            for (int c = -REACH; c <= REACH; c++) {
                int low = -DEEP - 1;
                while (low < -1 && this.has(a, c, low) == null) {
                    low++;
                }
                if (low >= -1 || Math.hypot(a, c) > FLOOR_R - 1) {
                    continue;
                }
                double h = hash(this.seed, a, 77, c), d = Math.hypot(a, c);
                if (h < 0.075) {
                    int tall = 1 + (int)(h / 0.075 * 2.0) + (int)Math.round((1.0 - d / FLOOR_R) * 3.0);
                    for (int k = 0; k < tall; k++) {
                        int left = tall - 1 - k;
                        this.add(a, c, low - 1 - k, fang("down", left));
                    }
                } else if (h > 0.978) {
                    int links = 2 + (int)((h - 0.978) / 0.022 * 4.0);
                    for (int k = 0; k < links; k++) {
                        this.add(a, c, low - 1 - k, "minecraft:chain");
                    }
                    this.add(a, c, low - 1 - links, "minecraft:lantern[hanging=true]");
                }
            }
        }
        // two ladders over the side
        for (int n = 0; n < 2; n++) {
            double ang = (this.greatAt(2 + n * 4) + this.greatAt(3 + n * 4)) / 2.0 + 0.12;
            Wind away = wind(ang);
            int a = (int)Math.round(Math.cos(ang) * FLOOR_R), c = (int)Math.round(Math.sin(ang) * FLOOR_R), u = -2;
            while (this.has(a, c, u) != null && Math.hypot(a, c) < REACH + 1) {
                a += away.x;
                c += away.z;
            }
            for (int k = 0; k < 7; k++) {
                if (this.has(a - away.x, c - away.z, u - k) != null || k > 0) {
                    this.add(a, c, u - k, "minecraft:ladder[facing=" + away + "]");
                }
            }
        }
    }

    /** The ends of the withies, all about the outside and along the top. */
    private void ends() {
        for (Map.Entry<Long, String> e : new ArrayList<>(this.laid.entrySet())) {
            long k = e.getKey();
            int a = along(k), c = across(k), u = up(k);
            if (!e.getValue().equals(WATTLE) && !e.getValue().startsWith("dreamrift:sleep_log") || Math.hypot(a, c) < FLOOR_R + 0.5 && u > -2) {
                continue;
            }
            double h = hash(this.seed, a, u + 90, c);
            Wind away = wind(Math.atan2(c, a));
            if (h < 0.26) {
                this.add(a + away.x, c + away.z, u, twigs(away));
            }
            if (u >= 0 && h > 0.40) {
                this.add(a, c, u + 1, twigs("up"));
            }
        }
    }
}
