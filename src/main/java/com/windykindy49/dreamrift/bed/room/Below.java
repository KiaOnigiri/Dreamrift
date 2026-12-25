package com.windykindy49.dreamrift.bed.room;

/**
 * What stands open last: the chair, bare, since what lay on it gets up from it in the sixth night; and in the seventh all that is under the great bed. It is
 * dark there, and low, and it is where everything went that was ever lost: a comb with teeth like a fence, a spring that has unwound itself into a tunnel, coins, bricks,
 * and in the farthest corner, of socks and scarves, somebody's bed.
 */
public final class Below extends Brush {
    /** The bed of whoever lives there, in the farthest corner; and the places where he hides when he is no larger than anybody else: x, z. */
    public static final int[] LAIR = {14, 232};
    public static final int[][] HIDES = {{14, 232}, {40, 176}, {25, 204}, {9, 176}, {38, 226}, {8, 206}};
    /** Where something that somebody has lost lies on a night, one after another: x, z. */
    public static final int[][] LOST = {{21, 226}, {33, 216}, {12, 214}, {42, 206}, {18, 186}, {33, 160}, {8, 240}};
    /** Stars that shone in the dark once, on the ceiling, and have come unstuck: they show the way in. */
    private static final int[][] STARS = {{45, 160}, {39, 166}, {34, 180}, {31, 192}, {30, 206}, {26, 216}, {20, 224}, {44, 200}, {12, 200}};

    Below(Sheet s) {
        super(s);
    }

    // ------------------------------------------------------------------ the chair
    void chair() {
        // what hung on it is gone from it
        for (int y = 9; y <= 50; y++) {
            for (int z = 33; z <= 59; z++) {
                for (int x = 95; x <= 125; x++) {
                    String n = this.s.name(x, y, z);
                    if (n.contains("bed_knit") || n.contains("bed_cloth") || n.contains("bed_metal")) {
                        this.s.set(x, y, z, 0);
                    }
                }
            }
        }
        // the braces hang down over the edge of the seat to the floor: by them one gets up
        for (int y = 1; y <= 22; y++) {
            this.s.box(113, y, 35, 114, y, 35, this.m("bed_ribbon[facing=north]"));
        }
        this.s.box(112, 0, 33, 115, 0, 35, this.metal("steel"));
        this.s.box(113, 0, 34, 114, 0, 34, 0);
    }

    // ------------------------------------------------------------------ under the bed
    void open() {
        // dust as it lies where nobody has swept since the house was built: in drifts
        for (double[] d : new double[][]{{6, 160, 5.0, 3.2}, {20, 166, 4.0, 2.2}, {44, 190, 3.6, 2.0}, {5, 188, 4.4, 3.0}, {36, 238, 5.5, 3.0}, {24, 243, 4.6, 2.6}, {46, 236, 3.2, 2.0}, {5, 218, 4.2, 3.4}, {30, 172, 2.6, 1.4}}) {
            this.drift(d[0], d[1], d[2], d[3]);
        }
        this.comb();
        this.unwound();
        this.brick(36, 210, 8, 4, "yellow", 'z');
        this.brick(38, 210, 4, 4, "blue", 'x', 5);
        this.brick(24, 150, 8, 4, "red", 'x');
        this.coin(18.5, 178.5, 4.4, true);
        this.coin(9.5, 226.0, 3.4, true);
        this.standing(28.0, 221.0, 4.0);
        this.s.ball(23.0, 2.4, 208.0, 2.6, 2.6, 2.6, this.rubber("green"));
        this.s.ball(44.0, 2.0, 216.0, 2.2, 2.2, 2.2, this.rubber("light_blue"));
        this.s.ball(11.0, 1.6, 170.0, 1.8, 1.8, 1.8, this.rubber("orange"));
        this.s.ball(34.0, 2.6, 200.0, 3.0, 2.6, 2.8, this.m("bed_crumple"));
        this.s.ball(16.0, 2.0, 208.0, 2.4, 2.1, 2.2, this.m("bed_crumple"));
        this.piece(41, 170, "purple", true);
        this.piece(29, 184, "cyan", false);
        this.piece(18, 200, "orange", true);
        this.piece(40, 230, "lime", false);
        this.sock(44, 152, 30, 156, "purple", "yellow");
        this.sock(6, 232, 8, 210, "green", "white");
        // a pencil nobody has found since; and half a biscuit
        for (int i = 0; i < 16; i++) {
            String part = i == 0 ? "end" : i == 15 ? "tip" : i == 14 ? "cone" : "body";
            if (this.s.get(24 + i, 0, 194) == 0) {
                this.s.set(24 + i, 0, 194, this.m("bed_pencil[axis=x,color=green,part=" + part + "]"));
            }
        }
        this.s.form(38, 0, 194, 48, 1, 204, (x, y, z) -> {
            double q = Math.hypot(x + 0.5 - 43.0, z + 0.5 - 199.0);
            return q < 4.6 && x + z > 239 ? (x * 3 + z * 5) % 7 == 0 ? this.wood("walnut", 'x') : this.wood("pine", 'x') : -1;
        });
        this.lair();
        for (int[] p : STARS) {
            if (this.s.get(p[0], 0, p[1]) == 0 || this.s.name(p[0], 0, p[1]).contains("bed_dust")) {
                this.s.set(p[0], 0, p[1], this.m("bed_plaster[star=true]"));
            }
        }
    }

    private void drift(double cx, double cz, double r, double h) {
        int grey = this.plush("gray"), pale = this.plush("light_gray");
        this.s.form((int)Math.floor(cx - r), 0, (int)Math.floor(cz - r), (int)Math.ceil(cx + r), (int)Math.ceil(h), (int)Math.ceil(cz + r), (x, y, z) -> {
            double q = Math.hypot(x + 0.5 - cx, z + 0.5 - cz) / r + (chance(x / 2, y, z / 2, 211) - 0.5) * 0.35;
            return x < 1 || x > 48 || z > 246 || q >= 1.0 || y + 0.5 > h * Math.cos(q * 1.5) ? -1 : chance(x, y, z, 213) > 0.72 ? pale : grey;
        });
    }

    /** A comb on its edge: whoever wants to pass goes through where two of its teeth are broken out. */
    private void comb() {
        int horn = this.rubber("cyan");
        this.s.box(14, 9, 173, 47, 11, 174, horn);
        for (int k = 0; k < 12; k++) {
            int x = 14 + k * 3;
            if (k == 5 || k == 6 || k == 10) {
                this.s.box(x, 8, 173, x, 8, 173, horn);
                continue;
            }
            this.s.box(x, k % 4 == 1 ? 2 : 0, 173, x, 8, 173, horn);
        }
        this.s.box(47, 0, 173, 48, 11, 174, horn);
        this.s.box(13, 0, 173, 13, 11, 174, horn);
    }

    /** A spring that walked down the stairs once by itself. It has come apart, and one can go through it as through a tunnel. */
    private void unwound() {
        String[] of = {"red", "orange", "yellow", "lime", "cyan", "blue", "purple"};
        for (int k = 0; k < 13; k++) {
            double z = 182.0 + k * 2.6, cx = 34.0 - Math.sin(k * 0.32) * 7.0, r = 5.0;
            int tin = this.tin(of[k % of.length]);
            for (int a = 0; a < 48; a++) {
                double t = a / 48.0 * Math.PI * 2.0;
                int x = (int)Math.floor(cx + Math.cos(t) * r), y = (int)Math.floor(4.6 + Math.sin(t) * r), at = (int)Math.floor(z + a / 48.0 * 1.4);
                if (y >= 0 && y < 12) {
                    this.s.set(x, y, at, tin);
                }
            }
        }
    }

    private void brick(int x, int z, int long_, int wide, String color, char along) {
        this.brick(x, z, long_, wide, color, along, 0);
    }

    private void brick(int x, int z, int long_, int wide, String color, char along, int y) {
        int w = along == 'x' ? long_ : wide, d = along == 'x' ? wide : long_, tin = this.rubber(color);
        this.s.box(x, y, z, x + w - 1, y + 3, z + d - 1, tin);
        for (int a = 1; a < w; a += 3) {
            for (int b = 1; b < d; b += 3) {
                this.s.box(x + a, y + 4, z + b, x + a, y + 4, z + b, tin);
            }
        }
    }

    private void coin(double cx, double cz, double r, boolean brass) {
        int rim = this.metal(brass ? "brass" : "steel"), in = this.metal(brass ? "copper" : "steel");
        this.s.form((int)Math.floor(cx - r), 0, (int)Math.floor(cz - r), (int)Math.ceil(cx + r), 0, (int)Math.ceil(cz + r), (x, y, z) -> {
            double q = Math.hypot(x + 0.5 - cx, z + 0.5 - cz);
            return q > r ? -1 : q > r - 1.1 ? rim : in;
        });
    }

    /** One that stands on its edge against something. */
    private void standing(double cx, double cz, double r) {
        int rim = this.metal("brass"), in = this.metal("copper");
        this.s.form((int)Math.floor(cx - r), 0, (int)Math.floor(cz), (int)Math.ceil(cx + r), (int)Math.ceil(r * 2), (int)Math.floor(cz), (x, y, z) -> {
            double q = Math.hypot(x + 0.5 - cx, y + 0.5 - r);
            return q > r ? -1 : q > r - 1.1 ? rim : in;
        });
    }

    /** One piece of a picture that has been a thousand pieces but one ever since. */
    private void piece(int x, int z, String color, boolean turned) {
        int face = this.paint(color), knob = this.paint(color);
        this.s.box(x, 0, z, x + 5, 0, z + 5, face);
        if (turned) {
            this.s.box(x + 2, 0, z - 2, x + 3, 0, z - 1, knob);
            this.s.box(x + 6, 0, z + 2, x + 7, 0, z + 3, knob);
            this.s.box(x + 2, 0, z + 5, x + 3, 0, z + 5, 0);
        } else {
            this.s.box(x - 2, 0, z + 2, x - 1, 0, z + 3, knob);
            this.s.box(x + 2, 0, z + 6, x + 3, 0, z + 7, knob);
            this.s.box(x + 5, 0, z + 2, x + 5, 0, z + 3, 0);
        }
    }

    private void sock(int x0, int z0, int x1, int z1, String color, String stripe) {
        double long_ = Math.hypot(x1 - x0, z1 - z0);
        for (int k = 0; k <= long_ * 2; k++) {
            double t = k / (long_ * 2), x = x0 + (x1 - x0) * t + Math.sin(t * 6.0) * 1.6, z = z0 + (z1 - z0) * t;
            this.s.ball(x, 1.2, z, 1.9, 1.5, 1.9, this.knit((int)(t * long_ / 2.0) % 2 == 0 ? color : stripe));
        }
    }

    /** Somebody has made themselves comfortable here, out of all the socks that ever were one too few. */
    private void lair() {
        String[] of = {"red", "blue", "yellow", "purple", "green", "white", "orange", "light_blue"};
        double cx = LAIR[0] + 0.5, cz = LAIR[1] + 0.5;
        this.s.form(LAIR[0] - 9, 0, LAIR[1] - 9, LAIR[0] + 9, 4, LAIR[1] + 9, (x, y, z) -> {
            double q = Math.hypot(x + 0.5 - cx, z + 0.5 - cz), a = Math.atan2(z + 0.5 - cz, x + 0.5 - cx);
            if (x < 1 || z > 246) {
                return -1;
            }
            // (it is open towards the light)
            if (a > -1.05 && a < -0.35 && q > 4.0) {
                return y == 0 && q < 8.0 ? this.knit("white") : q < 8.6 && y > 0 ? 0 : -1;
            }
            double high = 3.6 - Math.abs(q - 6.4) * 1.5 + Math.sin(a * 5.0) * 0.5;
            if (q < 4.8) {
                return y == 0 ? chance(x / 2, 0, z / 2, 221) > 0.5 ? this.plush("brown") : this.plush("gray") : 0;
            }
            return y < high && q < 8.6 ? this.knit(of[Math.floorMod((int)Math.floor((a + 3.2) * 5.0) + y * 3, of.length)]) : -1;
        });
        // what he likes best stands about it: a button like a shield, a key, a spoon in which one can see oneself upside down
        this.standing(22.0, 241.0, 3.0);
        this.s.rod(4, 0.5, 224, 4, 9, 222, 0.7, this.metal("brass"));
        this.s.rod(24, 1, 236, 30, 1, 240, 0.8, this.metal("steel"));
        this.s.ball(31.5, 1.2, 241.0, 2.2, 1.2, 1.8, this.metal("steel"));
    }
}
