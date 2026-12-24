package com.windykindy49.dreamrift.bed.room;

/**
 * The toy railway: one closed line round the carpet, the town and under the chair, made of straight pieces and quarter turns. A place on it
 * is one number, how far along the line one has gone.
 */
public final class Track {
    /** The corners of the line, in the room's measure, and how wide each is turned. */
    private static final double[][] CORNERS = {{34.0, 46.0}, {162.0, 46.0}, {162.0, 222.0}, {64.0, 222.0}, {64.0, 142.0}, {34.0, 142.0}};
    public static final double TURN = 9.0;
    /** The middle of the rails above the floor, and half the space between them. */
    public static final double HIGH = 0.35, HALF = 0.85;
    private static final double[][] PIECES = pieces();
    public static final double LONG = PIECES[PIECES.length - 1][0] + PIECES[PIECES.length - 1][1];

    private Track() {
    }

    // a piece: where it begins along the line, how long it is, and then either a straight one (0, x, z, dx, dz) or a turn (1, middle x, middle z, from what angle, which way)
    private static double[][] pieces() {
        int n = CORNERS.length;
        double[][] out = new double[n * 2][];
        double at = 0.0;
        for (int i = 0; i < n; i++) {
            double[] a = CORNERS[i], b = CORNERS[(i + 1) % n], c = CORNERS[(i + 2) % n];
            double dx = Math.signum(b[0] - a[0]), dz = Math.signum(b[1] - a[1]), ex = Math.signum(c[0] - b[0]), ez = Math.signum(c[1] - b[1]);
            double len = Math.abs(b[0] - a[0]) + Math.abs(b[1] - a[1]) - TURN * 2.0;
            out[i * 2] = new double[]{at, len, 0.0, a[0] + dx * TURN, a[1] + dz * TURN, dx, dz};
            at += len;
            double mx = b[0] - dx * TURN + ex * TURN, mz = b[1] - dz * TURN + ez * TURN;
            double from = Math.atan2(b[1] - dz * TURN - mz, b[0] - dx * TURN - mx);
            double side = Math.signum(dx * ez - dz * ex);
            out[i * 2 + 1] = new double[]{at, TURN * Math.PI / 2.0, 1.0, mx, mz, from, side};
            at += TURN * Math.PI / 2.0;
        }
        return out;
    }

    /** Where the line is so far along it: x, z, and which way it goes there, as the two parts of a step of length one. */
    public static double[] at(double along) {
        double s = along % LONG;
        if (s < 0.0) {
            s += LONG;
        }
        for (double[] p : PIECES) {
            if (s <= p[0] + p[1] || p == PIECES[PIECES.length - 1]) {
                double t = Math.min(s - p[0], p[1]);
                if (p[2] == 0.0) {
                    return new double[]{p[3] + p[5] * t, p[4] + p[6] * t, p[5], p[6]};
                }
                double a = p[5] + p[6] * t / TURN;
                return new double[]{p[3] + Math.cos(a) * TURN, p[4] + Math.sin(a) * TURN, -Math.sin(a) * p[6], Math.cos(a) * p[6]};
            }
        }
        throw new IllegalStateException();
    }

    /** The spot of the line nearest to a point of the floor: how far along it is, and how far off. */
    public static double[] nearest(double x, double z) {
        double best = Double.MAX_VALUE, found = 0.0;
        for (double s = 0.0; s < LONG; s += 1.0) {
            double[] p = at(s);
            double q = (p[0] - x) * (p[0] - x) + (p[1] - z) * (p[1] - z);
            if (q < best) {
                best = q;
                found = s;
            }
        }
        return new double[]{found, Math.sqrt(best)};
    }

    /** The places the train stops at, along the line: by the bed, by the desk under the chair, by the shelf of books, at the town. */
    public static final double[] STOPS = {nearest(48.0, 142.0)[0], nearest(130.0, 46.0)[0], nearest(34.0, 80.0)[0], nearest(112.0, 222.0)[0]};
}
