package com.windykindy49.dreamrift.bed.room;

/**
 * How a blanket lies that has been thrown over posts. Between them it sags, beyond the outermost it falls to the floor, and on the side
 * one comes in by it is left up. Reckoned alike by those who draw it and by those who walk into it.
 */
public final class Tent {
    /** How high the posts are. */
    public static final double POST = 3.0;
    private final double[][] posts, hull;
    private final double doorX, doorZ;
    private final double post;

    /** {@code posts}: where they stand, x and z. {@code doorX}, {@code doorZ}: the way out, as a step of length one. */
    public Tent(double[][] posts, double doorX, double doorZ, double high) {
        this.posts = posts;
        this.doorX = doorX;
        this.doorZ = doorZ;
        this.post = high;
        this.hull = hull(posts);
    }

    // the posts that stand outermost, in order round
    private static double[][] hull(double[][] p) {
        if (p.length < 3) {
            return p;
        }
        int start = 0;
        for (int i = 1; i < p.length; i++) {
            if (p[i][0] < p[start][0] || p[i][0] == p[start][0] && p[i][1] < p[start][1]) {
                start = i;
            }
        }
        java.util.List<double[]> out = new java.util.ArrayList<>();
        int at = start;
        do {
            out.add(p[at]);
            int next = (at + 1) % p.length;
            for (int i = 0; i < p.length; i++) {
                double c = (p[next][0] - p[at][0]) * (p[i][1] - p[at][1]) - (p[next][1] - p[at][1]) * (p[i][0] - p[at][0]);
                if (c < 0.0 || c == 0.0 && dist(p[at], p[i]) > dist(p[at], p[next])) {
                    next = i;
                }
            }
            at = next;
        } while (at != start && out.size() <= p.length);
        return out.toArray(new double[0][]);
    }

    private static double dist(double[] a, double[] b) {
        return Math.hypot(a[0] - b[0], a[1] - b[1]);
    }

    private boolean inside(double x, double z) {
        if (this.hull.length < 3) {
            return false;
        }
        boolean pos = false, neg = false;
        for (int i = 0; i < this.hull.length; i++) {
            double[] a = this.hull[i], b = this.hull[(i + 1) % this.hull.length];
            double c = (b[0] - a[0]) * (z - a[1]) - (b[1] - a[1]) * (x - a[0]);
            pos |= c > 1.0E-9;
            neg |= c < -1.0E-9;
        }
        return !(pos && neg);
    }

    /** The point under the taut part of the blanket that is nearest: x, z and how far it is. */
    private double[] near(double x, double z) {
        if (this.inside(x, z)) {
            return new double[]{x, z, 0.0};
        }
        double best = Double.MAX_VALUE, bx = this.hull[0][0], bz = this.hull[0][1];
        for (int i = 0; i < this.hull.length; i++) {
            double[] a = this.hull[i], b = this.hull[(i + 1) % this.hull.length];
            double dx = b[0] - a[0], dz = b[1] - a[1], len = dx * dx + dz * dz;
            double t = len == 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, ((x - a[0]) * dx + (z - a[1]) * dz) / len));
            double px = a[0] + dx * t, pz = a[1] + dz * t, d = Math.hypot(x - px, z - pz);
            if (d < best) {
                best = d;
                bx = px;
                bz = pz;
            }
        }
        return new double[]{bx, bz, best};
    }

    private double taut(double x, double z) {
        double m = Double.MAX_VALUE;
        for (double[] p : this.posts) {
            m = Math.min(m, Math.hypot(x - p[0], z - p[1]));
        }
        // a curve that is steep by a post and flat between two
        return this.post - 1.05 * (1.0 - Math.exp(-m * 0.55));
    }

    /** Whether this point lies before the way in, where the blanket does not come down to the floor. */
    public boolean before(double x, double z) {
        double[] n = this.near(x, z);
        return n[2] > 0.0 && ((x - n[0]) * this.doorX + (z - n[1]) * this.doorZ) / n[2] > 0.12;
    }

    /** How high the blanket hangs over this point; less than nothing where there is none. */
    public double high(double x, double z) {
        double[] n = this.near(x, z);
        double h = this.taut(n[0], n[1]);
        if (n[2] <= 0.0) {
            return h;
        }
        double ox = (x - n[0]) / n[2], oz = (z - n[1]) / n[2];
        double out = ox * this.doorX + oz * this.doorZ, fall = h - 0.12 - 1.38 * Math.pow(n[2], 1.12);
        if (out > 0.12) {
            // over the way in there is only a flap; by the posts it goes over, little by little, into what falls to the floor beside them
            return n[2] < 0.55 ? fall + (h - n[2] * 0.35 - fall) * Math.min(1.0, (out - 0.12) / 0.6) : -1.0;
        }
        return fall > 0.02 ? fall : -1.0;
    }

    /** Where the blanket comes down to the floor on the way out through this point: x and z. */
    public double[] foot(double x, double z) {
        double[] n = this.near(x, z);
        if (n[2] <= 0.0) {
            return new double[]{x, z};
        }
        double far = Math.pow(Math.max(0.0, this.taut(n[0], n[1]) - 0.12) / 1.38, 1.0 / 1.12) / n[2];
        return new double[]{n[0] + (x - n[0]) * far, n[1] + (z - n[1]) * far};
    }

    /** Which spot of the blanket is here, {@code y} high, as if it lay spread out flat: x and z. Down its sides that is as far from the edge as the cloth is long. */
    public double[] spot(double x, double z, double y) {
        double[] n = this.near(x, z);
        if (n[2] <= 0.0) {
            return new double[]{x, z};
        }
        double far = Math.hypot(n[2], this.taut(n[0], n[1]) - y) / n[2];
        return new double[]{n[0] + (x - n[0]) * far, n[1] + (z - n[1]) * far};
    }

    /** Whether one who stands here is under it. */
    public boolean covers(double x, double z) {
        return this.near(x, z)[2] < 1.15 && this.high(x, z) > 0.8;
    }

    /** How far from the middle anything of it reaches: x from, z from, x to, z to. */
    public double[] reach() {
        double[] r = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (double[] p : this.posts) {
            r[0] = Math.min(r[0], p[0] - 2.5);
            r[1] = Math.min(r[1], p[1] - 2.5);
            r[2] = Math.max(r[2], p[0] + 2.5);
            r[3] = Math.max(r[3], p[1] + 2.5);
        }
        return r;
    }
}
