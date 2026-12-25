package com.windykindy49.dreamrift.plane;

/**
 * What stands on the threshold of a nest: a brim woven about its far side with teeth in it, and over the maw a jaw, with two horns and a lamp that hangs before it for whoever comes to look, like
 * the Eater's own.
 *
 * <p>Told as {@link NestBowl} and {@link NestWay} are: along, across and up from the middle of the threshold, where the bowl stands at one; as if the way from the stream ran east.
 */
public final class NestGate {
    /** Where along the threshold the maw hangs. */
    public static final int MAW = 5;
    private static final String WATTLE = "dreamrift:nest_wattle", FLEECE = "dreamrift:matted_dream";

    private final long seed;
    private final int radius;
    private final NestBowl.Put out;
    private final java.util.Map<Long, String> laid = new java.util.HashMap<>();

    private NestGate(long seed, int radius, NestBowl.Put out) {
        this.seed = seed;
        this.radius = radius;
        this.out = out;
    }

    public static void build(long seed, int radius, NestBowl.Put out) {
        NestGate g = new NestGate(seed, radius, out);
        g.jaw();
        g.brim();
        g.laid.forEach((k, s) -> out.put(NestBowl.along(k), NestBowl.across(k), NestBowl.up(k), s));
    }

    private static long key(int a, int c, int u) {
        return ((long)(a + 64) << 40) | ((long)(c + 64) << 20) | (u + 64);
    }

    private boolean has(int a, int c, int u) {
        return this.laid.containsKey(key(a, c, u));
    }

    private void set(int a, int c, int u, String state) {
        this.laid.put(key(a, c, u), state);
    }

    private void add(int a, int c, int u, String state) {
        this.laid.putIfAbsent(key(a, c, u), state);
    }

    private double hash(int x, int y, int z) {
        long h = this.seed * 0x9E3779B97F4A7C15L ^ x * 0xC2B2AE3D27D4EB4FL ^ y * 0x165667B19E3779F9L ^ z * 0xD6E8FEB86659FD93L;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h >>> 11) * 0x1.0p-53;
    }

    private static String fang(String way, int left) {
        return "dreamrift:nest_fang[facing=" + way + ",thick=" + (left <= 0 ? "tip" : left == 1 ? "middle" : left == 2 ? "base" : "root") + "]";
    }

    private static String twigs(String way) {
        return "dreamrift:nest_twigs[facing=" + way + "]";
    }

    private void tooth(int a, int c, int u, int tall, boolean up) {
        for (int k = 0; k < tall; k++) {
            this.set(a, c, up ? u + k : u - k, fang(up ? "up" : "down", tall - 1 - k));
        }
    }

    // ------------------------------------------------------------------------------------------------ the jaw

    private void jaw() {
        int m = MAW + 1;
        // an arch of withies, thick at its feet and thinner over the head
        for (int a = m - 1; a <= m + 1; a++) {
            for (int c = -6; c <= 6; c++) {
                for (int u = 1; u <= 8; u++) {
                    double q = Math.hypot(c / 4.3, (u - 0.6) / 6.0), thick = 0.17 + 0.10 * Math.max(0.0, 1.0 - u / 5.0) - (a == m ? 0.0 : 0.05);
                    if (Math.abs(q - 1.0) < thick) {
                        this.set(a, c, u, a == m - 1 && q < 0.97 ? FLEECE : this.hash(a, u, c) > 0.88 ? "dreamrift:sleep_log[axis=" + (u > 5 ? "z" : "y") + "]" : WATTLE);
                    }
                }
            }
        }
        // and it is a head and not a door frame: behind the gullet it is closed, and rounds off like a cocoon
        double[] round = {1.05, 0.86, 0.52};
        for (int k = 0; k < round.length; k++) {
            int a = m + 2 + k;
            for (int c = -5; c <= 5; c++) {
                for (int u = k; u <= 8; u++) {
                    double q = Math.hypot(c / 4.3, (u - 0.6 - 0.5 * k) / 6.0);
                    if (q < round[k] && (u > 0 || Math.abs(c) < 4 - k)) {
                        double h = this.hash(a, u, c);
                        this.set(a, c, u, h > 0.93 ? "dreamrift:sleep_log[axis=" + (h > 0.965 ? "z" : "y") + "]" : h < 0.05 ? FLEECE : WATTLE);
                    }
                }
            }
        }
        // a crest down the nape of it, and what sticks out of the weave beside it
        for (int u = 8; u >= 2; u--) {
            for (int c = -3; c <= 3; c++) {
                int a = m + 5;
                while (a > m + 1 && !this.has(a - 1, c, u)) {
                    a--;
                }
                if (a <= m + 1) {
                    continue;
                }
                if (c == 0 && u % 2 == 0) {
                    int tall = u == 8 ? 2 : u == 6 ? 3 : u == 4 ? 3 : 2;
                    for (int k = 0; k < tall; k++) {
                        this.set(a + k, 0, u, fang("east", tall - 1 - k));
                    }
                } else if (Math.abs(c) >= 2 && this.hash(c, u, 77) < 0.30) {
                    this.add(a, c, u, twigs("east"));
                }
            }
        }
        // the teeth of it: long ones at the corners of the mouth, short ones between
        for (int c = -2; c <= 2; c++) {
            // (the arch is found from below: the first block of it over the head)
            int low = 3;
            while (low < 9 && !this.has(m - 1, c, low)) {
                low++;
            }
            if (low < 9) {
                this.tooth(m - 1, c, low - 1, Math.min(Math.abs(c) == 2 ? 3 : Math.abs(c) == 1 ? 1 : 2, low - 4 + (Math.abs(c) == 2 ? 1 : 0)), false);
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            this.tooth(m - 2, 3 * s, 1, 3, true);
            this.tooth(m - 3, 3 * s, 1, 2, true);
            this.tooth(m - 2, 4 * s, 1, 2, true);
            // one of its horns: a ring broken in two
            this.set(m, 4 * s, 7, fang("up", 9));
            this.set(m, 5 * s, 7, fang("up", 9));
            this.set(m, 5 * s, 8, fang("up", 9));
            this.set(m, 6 * s, 8, fang("up", 9));
            this.set(m, 6 * s, 9, fang("up", 3));
            this.set(m, 6 * s, 10, fang("up", 2));
            this.set(m, 5 * s, 10, fang(s < 0 ? "south" : "north", 1));
            this.set(m, 4 * s, 10, fang(s < 0 ? "south" : "north", 0));
        }
        // and what hangs before it
        int top = 8;
        while (top > 1 && !this.has(m, 0, top)) {
            top--;
        }
        for (int a = m; a >= m - 4; a--) {
            this.set(a, 0, top + 1 + (a >= m - 1 ? 0 : 1), "dreamrift:sleep_log[axis=x]");
        }
        this.set(m - 1, 0, top + 2, "dreamrift:sleep_log[axis=y]");
        for (int u = top + 1; u > 4; u--) {
            this.set(m - 4, 0, u, "minecraft:chain");
        }
        this.set(m - 4, 0, 4, "dreamrift:moth_lantern[hanging=true]");
        for (int c = -5; c <= 5; c++) {
            for (int u = 9; u > 3; u--) {
                if (this.has(m, c, u) && !this.has(m, c, u + 1) && this.laid.get(key(m, c, u)).equals(WATTLE)) {
                    if (this.hash(c, 31, u) < 0.7) {
                        this.add(m, c, u + 1, twigs("up"));
                    }
                    break;
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the brim

    /** About the far side of the threshold what the nest is woven of comes up out of the stone, with teeth in it. */
    private void brim() {
        for (int a = -this.radius; a <= this.radius; a++) {
            for (int c = -this.radius; c <= this.radius; c++) {
                double d = Math.hypot(a, c);
                // (nothing of it stands in the gullet)
                if (a < -2 && Math.abs(c) <= 4 || a >= MAW && Math.abs(c) <= 4 || d < this.radius - 2.0 || d > this.radius - 0.7) {
                    continue;
                }
                double h = this.hash(a, 3, c), ang = Math.atan2(c, a);
                int tall = a < -2 ? h < 0.35 ? 1 : 0 : 1 + (h > 0.62 ? 1 : 0) + (a > 5 && h > 0.8 ? 1 : 0);
                for (int u = 1; u <= tall; u++) {
                    this.add(a, c, u, h > 0.45 && h < 0.53 ? "dreamrift:sleep_log[axis=" + (Math.abs(Math.sin(ang)) > Math.abs(Math.cos(ang)) ? "x" : "z") + "]" : WATTLE);
                }
                if (tall > 0 && !this.has(a, c, tall + 1) && this.hash(a, 4, c) < 0.45) {
                    this.add(a, c, tall + 1, twigs("up"));
                }
            }
        }
        for (int n = 0; n < 15; n++) {
            double ang = n * Math.PI * 2.0 / 15.0 + 0.21, d = this.radius - 1.4;
            int a = (int)Math.round(Math.cos(ang) * d), c = (int)Math.round(Math.sin(ang) * d);
            if (a < -2 && Math.abs(c) <= 4 || a > MAW - 1 && Math.abs(c) < 6) {
                continue;
            }
            int u = 1;
            while (this.has(a, c, u) && this.laid.get(key(a, c, u)).startsWith("dreamrift:nest_wattle")) {
                u++;
            }
            this.tooth(a, c, u, 2 + (int)(this.hash(n, 5, 1) * 3.0), true);
        }
        // somebody's lamp, and somebody's chair with what they were reading
        int s = this.hash(1, 1, 1) < 0.5 ? 1 : -1;
        this.set(1, -6 * s, 1, "minecraft:dark_oak_stairs[facing=" + (s > 0 ? "north" : "south") + ",half=bottom]");
        this.set(0, -6 * s, 1, "minecraft:spruce_planks");
        this.set(0, -6 * s, 2, "dreamrift:night_candle[lit=true]");
        this.set(-1, -6 * s, 1, "minecraft:bookshelf");
        this.set(1, 6 * s, 1, "minecraft:polished_blackstone_wall");
        for (int u = 2; u <= 4; u++) {
            this.set(1, 6 * s, u, "minecraft:dark_oak_fence");
        }
        this.set(1, 6 * s, 5, "minecraft:dark_oak_fence[" + (s > 0 ? "north" : "south") + "=true]");
        this.set(1, 5 * s, 5, "minecraft:dark_oak_fence[" + (s > 0 ? "south" : "north") + "=true]");
        this.set(1, 5 * s, 4, "minecraft:lantern[hanging=true]");
    }
}
