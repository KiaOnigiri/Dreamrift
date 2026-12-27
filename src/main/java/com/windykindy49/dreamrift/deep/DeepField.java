package com.windykindy49.dreamrift.deep;

import net.minecraft.util.math.MathHelper;

/**
 * The lie of the ground in an ocean: five wide shelves one under another, each with a hole in its middle through which the chain goes down, and in the
 * first layer small islands hanging over the meadows. Nothing but reckoning: a chunk, a map and a creature that looks for the floor all ask here.
 * Places are told from the chain: dx and dz.
 */
public final class DeepField {
    /** The stair of light that comes down to the pier: its top, and how far from the chain that is. */
    public static final int STAIR_TOP = 506, STAIR_FAR = 60;
    public static final int[] GROUND = {350, 196, 44, -104, -256};
    public static final double[] SHAFT = {15.0, 11.0, 17.0, 14.0, 12.0};
    /** How wide each shelf is, give or take. */
    public static final double[] WIDE = {150.0, 158.0, 172.0, 178.0, 186.0};
    public static final int REACH = 230;

    private DeepField() {
    }

    public static long hash(long seed, int x, int z) {
        long h = seed ^ x * 0x9E3779B97F4A7C15L ^ z * 0xC2B2AE3D27D4EB4FL;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return h ^ h >>> 31;
    }

    /** 0 to 1, by chance and always the same for the same spot. */
    public static double chance(long seed, int x, int z) {
        return (hash(seed, x, z) >>> 11) * 0x1.0p-53;
    }

    /** Smooth unevenness, 0 to 1; a hill is about one unit wide. */
    public static double noise(long seed, double x, double z) {
        int x0 = MathHelper.floor(x), z0 = MathHelper.floor(z);
        double tx = x - x0, tz = z - z0;
        tx = tx * tx * (3 - 2 * tx);
        tz = tz * tz * (3 - 2 * tz);
        return (chance(seed, x0, z0) * (1 - tx) + chance(seed, x0 + 1, z0) * tx) * (1 - tz) + (chance(seed, x0, z0 + 1) * (1 - tx) + chance(seed, x0 + 1, z0 + 1) * tx) * tz;
    }

    /** The hanging islands of the first layer: dx, dz, height, radius. */
    public static double[][] islets(long seed) {
        double[][] all = new double[10][];
        for (int i = 0; i < all.length; i++) {
            double a = (i + chance(seed + 71, i, 1) * 0.7) / all.length * Math.PI * 2.0, far = 34.0 + chance(seed + 71, i, 2) * 78.0;
            all[i] = new double[]{Math.cos(a) * far, Math.sin(a) * far, 384.0 + chance(seed + 71, i, 3) * 62.0, 5.0 + chance(seed + 71, i, 4) * 4.5};
        }
        return all;
    }

    /** The clearings in the Forest of Anchors, told from the chain, and half of how wide the level ground in them is. */
    public static final int[][] GLADES = {{34, -14}, {-32, -28}, {-18, 44}};
    public static final double GLADE = 8.5;

    /** How far off the middle of the nearest clearing is. */
    static double glade(int dx, int dz) {
        double near = Double.MAX_VALUE;
        for (int[] g : GLADES) {
            near = Math.min(near, Math.hypot(dx - g[0], dz - g[1]));
        }
        return near;
    }

    /** The ground of a layer on this column: {top, underside}, the top being the highest block; null where there is none. */
    public static int[] ground(long seed, int layer, int dx, int dz) {
        double r = Math.sqrt((double)dx * dx + (double)dz * dz);
        if (r > REACH) {
            return null;
        }
        long s = seed + 1009L * (layer + 1);
        double edge = SHAFT[layer] + (noise(s + 3, dx / 5.0, dz / 5.0) - 0.5) * 5.0;
        double wide = WIDE[layer] + (noise(s + 5, dx / 46.0, dz / 46.0) - 0.5) * 74.0 + (noise(s + 6, dx / 13.0, dz / 13.0) - 0.5) * 16.0;
        if (r < edge || r > wide) {
            return null;
        }
        double out = MathHelper.clamp((wide - r) / 30.0, 0.0, 1.0), in = MathHelper.clamp((r - edge) / 12.0, 0.0, 1.0);
        double hills = (noise(s + 7, dx / 27.0, dz / 27.0) - 0.5) * 2.0 + (noise(s + 8, dx / 9.0, dz / 9.0) - 0.5) * 0.6;
        double top = GROUND[layer];
        if (layer == 0) {
            top += hills * 9.0 * in - (1.0 - out) * (1.0 - out) * 16.0 - (1.0 - in) * 4.0;
        } else if (layer == 1) {
            // the Street lies level; it is only beyond the backs of the houses that the ground rises and falls
            double off = Math.abs(dz - street(dx)), flat = r < 26.0 || Math.abs(dx) < 134.0 && off < 22.0 ? 0.0 : MathHelper.clamp(Math.min(Math.abs(dx) < 134.0 ? off - 22.0 : 99.0, r - 26.0) / 14.0, 0.0, 1.0);
            top += (hills * 6.0 - (1.0 - out) * (1.0 - out) * 10.0) * flat;
        } else if (layer == 2) {
            top += hills * 5.5 * in - (1.0 - out) * (1.0 - out) * 14.0 - (1.0 - in) * 5.0 + Math.max(0.0, Math.sin(dx * 0.16 + hills * 2.0)) * 1.2;
        } else if (layer == 3) {
            // low swells, as sand lies where many anchors have been dragged over it
            top += hills * 4.0 * in - (1.0 - out) * (1.0 - out) * 12.0 - (1.0 - in) * 3.0 + (noise(s + 11, (dx + dz * 0.4) / 4.5, dz / 21.0) - 0.5) * 1.8;
            // here and there lies a clearing, where nobody has made anything fast yet
            top = MathHelper.lerp(MathHelper.clamp((glade(dx, dz) - GLADE) / 6.0, 0.0, 1.0), (double)GROUND[layer], top);
        } else {
            // the floor of the Silence has no hills and no hollows; it is as level as a floor
            return new int[]{GROUND[layer], GROUND[layer] - 2 - (int)Math.round(3.0 * out)};
        }
        double thick = 4.0 + 13.0 * out * (0.35 + 0.65 * in) + (noise(s + 9, dx / 7.0, dz / 7.0) - 0.4) * 9.0 * out;
        int t = (int)Math.round(top);
        return new int[]{t, t - Math.max(2, (int)Math.round(thick))};
    }

    /** The middle of the Street as it goes from west to east. */
    public static int street(int dx) {
        return (int)Math.round(9.0 * Math.sin(dx / 25.0) * Math.min(1.0, Math.abs(dx) / 30.0));
    }

    /** The floor under a height, whatever layer it is of: the top of the ground there, or the least number there is if it goes down into the dark. */
    public static int floorUnder(long seed, int dx, double y, int dz) {
        for (int layer = 0; layer < GROUND.length; layer++) {
            int[] g = ground(seed, layer, dx, dz);
            if (g != null && g[0] <= y) {
                return g[0];
            }
        }
        int[] sheet = White.sheet(seed, dx, dz);
        if (sheet != null && sheet[0] <= y) {
            return sheet[0];
        }
        Sleeper.Column bed = Sleeper.at(dx - Sleeper.X, dz - Sleeper.Z, 0.0);
        return bed.none() ? Integer.MIN_VALUE : Sleeper.BED + (int)Math.round(bed.high());
    }

    /** The top of what one stands on in a layer, whichever it is; null where there is nothing. */
    public static int[] stands(long seed, int layer, int dx, int dz) {
        if (layer < GROUND.length) {
            return ground(seed, layer, dx, dz);
        }
        if (layer == White.LAYER) {
            int[] s = White.sheet(seed, dx, dz);
            return s == null || s[3] == 1 ? null : new int[]{s[0], s[1]};
        }
        Sleeper.Column c = Sleeper.at(dx - Sleeper.X, dz - Sleeper.Z, 0.0);
        int top = Sleeper.BED + (int)Math.round(c.high());
        return c.none() ? null : new int[]{top, top - 5};
    }

    /** The nearest column with ground in a layer to this one: {dx, dz, top}. */
    public static int[] nearGround(long seed, int layer, int dx, int dz) {
        for (int r = 0; r < 240; r += 2) {
            for (int k = 0; k < Math.max(1, r); k++) {
                double a = k * Math.PI * 2.0 / Math.max(1, r);
                int x = dx + (int)Math.round(Math.cos(a) * r), z = dz + (int)Math.round(Math.sin(a) * r);
                int[] g = stands(seed, layer, x, z);
                if (g != null) {
                    return new int[]{x, z, g[0]};
                }
            }
        }
        return new int[]{30, 0, layer < GROUND.length ? GROUND[layer] : layer == White.LAYER ? White.TOP : Sleeper.BED};
    }
}
