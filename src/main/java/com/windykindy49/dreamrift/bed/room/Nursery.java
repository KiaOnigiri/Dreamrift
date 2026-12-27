package com.windykindy49.dreamrift.bed.room;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The room of another child. It is less than the dreamer's own, and the bed stands in it at the same place, for all beds stand so in a dream; everything else is
 * the other child's. One is put together anew for every night: which of the furniture there is and by which wall, what lies about, what is drawn on the paper by
 * the window. It is told in the measure of one's own room.
 */
public final class Nursery extends Brush {
    /** The inside of it: from the first block to the last, and how high. */
    public static final int X1 = 119, Z0 = 122, Z1 = 249, H = 76;
    /** Where one comes out of its wardrobe, and which way one looks then. */
    public static final double[] ENTRY = {98.5, 0.0, 136.5, 108.0};
    /** Where whoever lives here waits. */
    public static final double HOST_X = 91.0, HOST_Z = 141.0;
    /** The dark in its wardrobe, by which one goes back: two corners. */
    public static final int[] BACK = {109, 1, 132, 109, 34, 141};
    /** The window: its sides, its sill and its lintel. */
    public static final int WX0 = 60, WX1 = 95, WY0 = 31, WY1 = 64;
    /** How wide a piece of furniture may be, how deep and how high. */
    static final int PW = 28, PD = 16, PH = 62;
    /** Where on the floor something may stand on its own: x and z of its middle. */
    private static final int[][] SPOTS = {{64, 146}, {82, 146}, {64, 164}, {82, 164}, {98, 164}, {62, 184}, {80, 184}, {97, 184}, {64, 204}, {82, 204}, {98, 204}, {64, 222}, {82, 222}, {97, 222}};

    public final Theme theme;
    public final Dread dread;
    public final long seed;
    private final Random dice;
    /** Free places of the floor for whatever the night brings, in no order, the better ones first: x, z. */
    public final List<int[]> spots = new ArrayList<>();
    /** Where on the furniture something may lie: x, y, z. One gets to each of them on foot, by whatever hangs down there. The last of them is the best to look for something on. */
    public final List<int[]> ledges = new ArrayList<>();
    /** By each of those, where on the floor the way up to it begins: x, z. */
    public final List<int[]> feet = new ArrayList<>();
    /** Which pieces stand here, for whoever wants to know. */
    public final List<String> pieces = new ArrayList<>();

    private Nursery(Theme theme, Dread dread, long seed) {
        super(new Sheet(-2, -1, Z0 - 2, X1 + 2, H + 1, Z1 + 2));
        this.theme = theme;
        this.dread = dread;
        this.seed = seed;
        this.dice = new Random(seed * 0x9E3779B97F4A7C15L ^ 0x5DEECE66DL);
    }

    public Sheet sheet() {
        return this.s;
    }

    public static Nursery of(Theme theme, Dread dread, long seed) {
        Nursery n = new Nursery(theme, dread, seed);
        n.all();
        return n;
    }

    /** Where the light by the bed burns. */
    public static double[] lamp(Theme theme) {
        return switch (theme) {
            case PIRATES -> new double[]{60.5, 34.0, 240.5};
            case SPACE -> new double[]{60.5, 32.0, 240.5};
            case CASTLE -> new double[]{60.5, 35.0, 240.5};
            case DINOS -> new double[]{60.5, 36.0, 240.5};
            case DACHA -> new double[]{60.5, 47.0, 240.5};
        };
    }

    private void all() {
        this.shell();
        this.window();
        this.bed();
        this.quilt();
        this.bedside();
        this.wardrobe();
        this.furniture();
        this.drawings();
        this.toys();
        this.climbs();
    }

    // ------------------------------------------------------------------ the shell
    private static double smooth(double a, double b, int seed) {
        int i = (int)Math.floor(a), j = (int)Math.floor(b);
        double u = a - i, v = b - j;
        u = u * u * (3.0 - 2.0 * u);
        v = v * v * (3.0 - 2.0 * v);
        double p = chance(i, j, 0, seed) * (1.0 - u) + chance(i + 1, j, 0, seed) * u, q = chance(i, j + 1, 0, seed) * (1.0 - u) + chance(i + 1, j + 1, 0, seed) * u;
        return p * (1.0 - v) + q * v;
    }

    private int ink(String ink, boolean northSouth) {
        // (what is written with an @ is a block with its properties; * stands for the axis that goes along the wall)
        return ink.charAt(0) == '@' ? this.m(ink.substring(1).replace('*', northSouth ? 'x' : 'z')) : this.paint(ink);
    }

    private void shell() {
        // sides: 0 the west wall, 1 the east, 2 the north, 3 the south
        for (int side = 0; side < 4; side++) {
            boolean ns = side >= 2;
            Mural m = new Mural(ns ? X1 + 1 : Z1 - Z0 + 1, H);
            Walls.paint(this.theme, m, side, (int)(this.seed & 1023));
            for (int a = -1; a <= m.wide; a++) {
                for (int y = -1; y <= H; y++) {
                    int x = side == 0 ? -1 : side == 1 ? X1 + 1 : a, z = side == 2 ? Z0 - 1 : side == 3 ? Z1 + 1 : Z0 + a;
                    String ink = m.at(a, y);
                    this.s.set(x, y, z, ink == null ? this.paint("white") : this.ink(ink, ns));
                }
            }
        }
        for (int x = 0; x <= X1; x++) {
            for (int z = Z0; z <= Z1; z++) {
                this.s.set(x, -1, z, this.floor(x, z));
                this.s.set(x, H, z, this.ceiling(x, z));
            }
        }
        // the skirting board and the moulding under the ceiling
        int[] trim = switch (this.theme) {
            case PIRATES -> new int[]{this.wood("walnut", 'x'), this.wood("walnut", 'z')};
            case SPACE -> new int[]{this.metal("steel"), this.metal("steel")};
            case CASTLE -> new int[]{this.paint("light_gray"), this.paint("light_gray")};
            case DINOS -> new int[]{this.wood("honey", 'x'), this.wood("honey", 'z')};
            case DACHA -> new int[]{this.paint("brown"), this.paint("brown")};
        };
        for (int y : new int[]{0, 1, 2, H - 1}) {
            this.s.box(0, y, Z0, X1, y, Z0, trim[0]);
            this.s.box(0, y, Z1, X1, y, Z1, trim[0]);
            this.s.box(0, y, Z0, 0, y, Z1, trim[1]);
            this.s.box(X1, y, Z0, X1, y, Z1, trim[1]);
        }
        this.rug();
        // what hangs under the ceiling: from two cords, turned to whoever lies in bed
        Pieces.hangs(this.theme, this.s, 78, H - 1, 190);
    }

    private int floor(int x, int z) {
        switch (this.theme) {
            case PIRATES -> {
                // the planks of a deck, tarred between
                int board = Math.floorDiv(x, 6), in = Math.floorMod(x, 6), shift = (int)(chance(board, 0, 0, 211) * 40.0), end = Math.floorMod(z + shift, 40);
                return in == 0 || end == 0 ? this.wood("walnut", 'z') : chance(board, Math.floorDiv(z + shift, 40), 1, 211) < 0.5 ? this.wood("honey", 'z') : this.wood("cherry", 'z');
            }
            case SPACE -> {
                // rubber tiles, every other with a star let into it
                int i = Math.floorDiv(x, 10), j = Math.floorDiv(z, 10), u = Math.floorMod(x, 10), v = Math.floorMod(z, 10);
                boolean odd = Math.floorMod(i + j, 2) == 0;
                return odd && Math.abs(u - 5) + Math.abs(v - 5) < 2 ? this.rubber("yellow") : u == 0 || v == 0 ? this.rubber("gray") : this.rubber(odd ? "blue" : "purple");
            }
            case CASTLE -> {
                // flags of stone, each its own
                int j = Math.floorDiv(z, 9), i = Math.floorDiv(x + Math.floorMod(j, 2) * 6, 12), u = Math.floorMod(x + Math.floorMod(j, 2) * 6, 12), v = Math.floorMod(z, 9);
                double c = chance(i, j, 2, 212);
                return u == 0 || v == 0 ? this.paint("light_gray") : c < 0.12 ? this.paint("pink") : c < 0.24 ? this.cloth("light_gray") : this.paint("white");
            }
            case DINOS -> {
                double q = smooth(x * 0.12, z * 0.12, 213) + smooth(x * 0.31, z * 0.31, 214) * 0.35;
                return q > 0.98 ? this.plush("yellow") : q < 0.42 ? this.plush("green") : this.plush("lime");
            }
            default -> {
                int board = Math.floorDiv(x, 8), in = Math.floorMod(x, 8);
                return in == 0 ? this.paint("black") : chance(board, z / 61, 3, 215) < 0.5 ? this.paint("brown") : this.rubber("brown");
            }
        }
    }

    private int ceiling(int x, int z) {
        int u = x, v = z - Z0;
        double c = chance(u / 3, v / 3, 5, 221);
        switch (this.theme) {
            case SPACE -> {
                double q = smooth(u * 0.05, v * 0.05, 222);
                return c > 0.965 ? this.m("bed_plaster[star=true]") : this.m("bed_ceiling[color=" + (q > 0.62 ? "purple" : q < 0.30 ? "black" : "blue") + "]");
            }
            case PIRATES -> {
                // a sail is stretched there, seam by seam
                return this.m("bed_ceiling[color=" + (Math.floorMod(u, 15) == 0 ? "light_gray" : "white") + "]");
            }
            case CASTLE -> {
                double q = smooth(u * 0.07, v * 0.07, 223) + smooth(u * 0.19, v * 0.19, 224) * 0.4;
                return c > 0.975 ? this.m("bed_plaster[star=true]") : this.m("bed_ceiling[color=" + (q > 0.86 ? "white" : "light_blue") + "]");
            }
            case DINOS -> {
                double q = smooth(u * 0.06, v * 0.09, 225);
                return this.m("bed_ceiling[color=" + (q > 0.66 ? "white" : q > 0.60 ? "yellow" : "light_blue") + "]");
            }
            default -> {
                return Math.floorMod(v, 12) == 0 ? this.m("bed_ceiling[color=light_gray]") : this.m("bed_plaster[star=false]");
            }
        }
    }

    private void rug() {
        int cx = 80, cz = 184;
        for (int x = cx - 24; x <= cx + 24; x++) {
            for (int z = cz - 30; z <= cz + 30; z++) {
                double a = x + 0.5 - cx, b = z + 0.5 - cz, r = Math.hypot(a, b);
                String on = null;
                switch (this.theme) {
                    case PIRATES -> {
                        double e = Math.hypot(a, b * 0.82) + Math.sin(Math.atan2(b, a) * 3.0 + 1.0) * 1.6;
                        on = e < 6.0 ? "lime" : e < 14.0 ? "yellow" : e < 16.5 ? "light_blue" : e < 22.0 ? "blue" : e < 23.0 ? "white" : null;
                        if (on != null && Math.abs(a - 3) + Math.abs(b + 9) < 14 && (Math.abs(a - 3 - (b + 9)) < 1.1 || Math.abs(a - 3 + b + 9) < 1.1) && Math.max(Math.abs(a - 3), Math.abs(b + 9)) < 3.6) {
                            on = "red";
                        }
                    }
                    case SPACE -> {
                        on = r < 23.0 ? "light_gray" : r < 24.0 ? "white" : null;
                        for (double[] c : new double[][]{{-8, -7, 6}, {9, 6, 5}, {4, -14, 3}, {-12, 9, 4}, {1, 16, 3}, {14, -8, 3}}) {
                            double q = Math.hypot(a - c[0], b - c[1]);
                            on = on == null ? null : q < c[2] - 1.2 ? "gray" : q < c[2] ? "white" : on;
                        }
                    }
                    case CASTLE -> {
                        double e = Math.abs(a);
                        on = Math.abs(b) > 29.0 ? null : e < 12.0 ? Math.floorMod((int)Math.floor(a + b), 10) == 0 && Math.floorMod((int)Math.floor(a - b), 10) < 1 ? "yellow" : "red" : e < 14.0 ? "yellow" : e < 15.0 ? "magenta" : null;
                    }
                    case DINOS -> {
                        // the print of a foot: three toes and a heel
                        boolean toe = Math.hypot(a, (b - 4) * 0.8) < 9.0;
                        for (double w : new double[]{-0.55, 0.0, 0.55}) {
                            double u = a * Math.cos(w) - (b - 2) * Math.sin(w) * -1.0, v = -(b - 2) * Math.cos(w) + a * Math.sin(w) * -1.0;
                            toe |= Math.abs(a - Math.sin(w) * (-(b - 2))) < 3.6 - Math.max(0.0, -b - 14) * 0.5 && b < 0 && b > -22 + Math.abs(w) * 8;
                        }
                        on = toe ? "brown" : null;
                    }
                    default -> {
                        // plaited out of old stockings, round and round
                        on = r < 24.0 ? new String[]{"red", "white", "blue", "yellow", "green", "white", "brown", "orange"}[(int)(r / 3.0) % 8] : null;
                    }
                }
                if (on != null) {
                    this.s.set(x, -1, z, this.theme == Theme.DACHA ? this.knit(on) : this.theme == Theme.SPACE ? this.plush(on) : this.cloth(on));
                }
            }
        }
    }

    // ------------------------------------------------------------------ the window
    private void window() {
        int frame = this.theme == Theme.SPACE ? this.metal("steel") : this.theme == Theme.PIRATES ? this.wood("cherry", 'x') : this.theme == Theme.DINOS ? this.wood("honey", 'x') : this.paint("white");
        double cx = (WX0 + WX1 + 1) * 0.5, cy = (WY0 + WY1 + 1) * 0.5;
        for (int x = WX0 - 4; x <= WX1 + 4; x++) {
            for (int y = WY0 - 4; y <= WY1 + 4; y++) {
                double a = x + 0.5 - cx, b = y + 0.5 - cy;
                // those of a ship are round, those of a castle pointed
                double in = switch (this.theme) {
                    case PIRATES, SPACE -> 17.5 - Math.hypot(a, b);
                    case CASTLE -> b < 4.0 ? Math.min(14.0 - Math.abs(a), b + 17.0) : 20.0 - Math.hypot(Math.abs(a) + 6.0, b - 4.0);
                    default -> Math.min(18.0 - Math.abs(a), 17.0 - Math.abs(b));
                };
                if (in > -3.0) {
                    this.s.set(x, y, Z0 - 1, frame);
                    this.s.set(x, y, Z0, in > 0.0 ? 0 : frame);
                }
                if (in > 0.0) {
                    boolean bar = this.theme == Theme.SPACE ? false : Math.abs(a) < 1.0 || Math.abs(b) < 1.0 || this.theme == Theme.CASTLE && Math.abs(Math.floorMod((int)Math.floor(a + b), 7)) == 0;
                    this.s.set(x, y, Z0 - 1, bar ? this.theme == Theme.CASTLE ? this.metal("steel") : frame : this.m("bed_pane"));
                    this.s.set(x, y, Z0 - 2, 0);
                }
            }
        }
        if (this.theme == Theme.DACHA) {
            // short curtains with a frill, and geraniums on the sill
            this.s.box(WX0 - 5, WY0 - 5, Z0, WX1 + 5, WY0 - 4, Z0 + 5, frame);
            this.s.box(WX0 - 8, WY1 + 4, Z0 + 1, WX1 + 8, WY1 + 4, Z0 + 1, this.wood("walnut", 'x'));
            for (int x = WX0 - 7; x <= WX1 + 7; x++) {
                double mid = Math.abs(x + 0.5 - cx);
                int low = mid > 13 ? WY0 - 2 : WY1 - 6;
                for (int y = low; y <= WY1 + 3; y++) {
                    int z = Z0 + 1 + (int)Math.round(0.8 + 0.8 * Math.sin(x * 1.3));
                    this.s.set(x, y, z, y == low || y == WY1 - 6 ? this.cloth("red") : Math.floorMod(x * 3 + y * 5, 17) == 0 ? this.cloth("red") : this.cloth("white"));
                }
            }
            for (int x : new int[]{WX0 + 3, WX0 + 16, WX1 - 4}) {
                this.s.drum(x + 0.5, WY0 - 3, Z0 + 3.0, WY0, 1.8, 2.4, this.paint("orange"));
                this.s.ball(x + 0.5, WY0 + 4.0, Z0 + 3.0, 3.4, 3.0, 2.4, this.plush("green"));
                for (int k = 0; k < 5; k++) {
                    this.s.set(x - 2 + k, WY0 + 5 + (k * 3) % 4, Z0 + 3 + k % 2, this.plush(k % 2 == 0 ? "red" : "pink"));
                }
            }
        } else {
            this.s.box(WX0 - 3, WY0 - 5, Z0, WX1 + 3, WY0 - 4, Z0 + 3, frame);
        }
    }

    // ------------------------------------------------------------------ the bed
    /** What a spot of its quilt is made of: blocks of cloth in these colours. The part that is turned back is white. */
    public static String patch(Theme theme, int x, int z) {
        int u = Math.floorMod(x, 12) - 6, v = Math.floorMod(z, 12) - 6;
        return switch (theme) {
            // stripes of a sailor, and here and there an anchor
            case PIRATES -> Math.floorMod(z, 8) < 4 ? "white" : "blue";
            case SPACE -> Math.abs(u) + Math.abs(v) < 2 ? "yellow" : chance(x, z, 0, 231) > 0.95 ? "white" : Math.floorMod(Math.floorDiv(x, 12) + Math.floorDiv(z, 12), 2) == 0 ? "blue" : "purple";
            case CASTLE -> Math.abs(Math.abs(u) + Math.abs(v) - 6) < 1 ? "yellow" : Math.abs(u) + Math.abs(v) < 6 ? "magenta" : "pink";
            case DINOS -> Math.hypot(u + 1, v) < 3.4 ? "green" : Math.hypot(u - 4, v - 4) < 1.6 ? "orange" : "lime";
            // a white cover with a window in it, and through the window the red of the eiderdown
            case DACHA -> Math.abs(x - 26) * 1.6 + Math.abs(z - 184) < 26.0 ? Math.abs(x - 26) * 1.6 + Math.abs(z - 184) < 24.0 ? "red" : "light_blue" : Math.floorMod(x + z, 9) == 0 && Math.floorMod(x - z, 9) < 1 ? "light_blue" : "white";
        };
    }

    private int quilt(int x, int z) {
        return this.cloth(patch(this.theme, x, z));
    }

    private void quilt() {
        int x1 = Room.BED_X1, top = Room.BED_TOP;
        for (int z = 152; z <= 218; z++) {
            for (int x = Room.BED_X0 + 2; x <= x1 + 2; x++) {
                double high = Room.quilt(x + 0.5, z + 0.5) + (z > 214 ? 1.0 : 0.0);
                if (x > x1 - 2) {
                    high = Math.min(high, 2.0);
                }
                for (int y = top; y <= top + (int)Math.floor(high) - 1; y++) {
                    this.s.set(x, y, z, z > 214 ? this.cloth("white") : this.quilt(x, z));
                }
            }
            double wave = Math.sin(z * 0.5) * 0.8 + Math.sin(z * 0.23 + 1.0) * 0.9;
            int hem = 13 + (int)Math.round(Math.sin(z * 0.19) * 1.6), out = x1 + 1 + (wave > 0.4 ? 1 : 0);
            for (int y = hem; y <= top; y++) {
                this.s.set(out, y, z, y == hem ? this.cloth("white") : this.quilt(x1 + (top - y), z));
                if (out > x1 + 1) {
                    this.s.set(x1 + 1, y, z, this.quilt(x1 + (top - y), z));
                }
            }
        }
        // at the foot a corner has slipped off and trails on the floor: there one climbs up, as at home
        for (int z = 150; z <= 163; z++) {
            double t = (z - 150) / 13.0;
            for (int y = 0; y <= top + 1; y++) {
                int x = (int)Math.round(x1 + 2 + Math.pow((top + 1 - y) / (double)(top + 1), 2.2) * (9.0 - t * 5.0) + Math.sin(z * 0.9) * 0.5);
                if (y < 9 * t * t) {
                    continue;
                }
                for (int k = Math.max(x1 + 1, x - 1); k <= x; k++) {
                    this.s.set(k, y, z, this.quilt(x1 + (top - y) + k - x, z));
                }
                if (z >= 153 && z <= 160) {
                    this.s.set(x + 1, y, z, this.m("bed_loops[facing=east]"));
                }
            }
        }
        this.s.box(x1 + 1, top + 1, 152, x1 + 4, top + 1, 161, 0);
    }

    private void bed() {
        int x0 = Room.BED_X0, x1 = Room.BED_X1, z0 = Room.BED_Z0, z1 = Room.BED_Z1, under = Room.BED_UNDER, top = Room.BED_TOP;
        String slip = switch (this.theme) {
            case PIRATES -> "white";
            case SPACE -> "light_gray";
            case CASTLE -> "pink";
            case DINOS -> "yellow";
            case DACHA -> "white";
        };
        this.s.box(x0 + 1, 14, z0 + 3, x1 - 1, top - 1, z1 - 3, this.cloth(slip));
        this.s.form(6, top, 214, 44, top + 7, 243, (x, y, z) -> {
            double a = Math.pow(Math.abs((x + 0.5 - 25.0) / 19.0), 3.6) + Math.pow(Math.abs((z + 0.5 - 229.0) / 14.5), 3.6);
            double hx = (x + 0.5 - Room.HEAD[0]) / 8.0, hz = (z + 0.5 - Room.HEAD[2]) / 8.0;
            return a < 1.0 && y - top < 1.0 + 6.4 * Math.pow(1.0 - a, 0.45) - 2.4 * Math.exp(-(hx * hx + hz * hz)) ? this.cloth(this.theme == Theme.DACHA && Math.floorMod(x, 6) == 0 ? "light_blue" : "white") : -1;
        });
        switch (this.theme) {
            case PIRATES -> {
                int plank = this.wood("cherry", 'z'), dark = this.wood("walnut", 'z'), gilt = this.metal("brass"), across = this.wood("cherry", 'x');
                // a ship: her side bellies out a little, her bow is where the feet lie, and over the head stands the stern
                for (int y = 2; y <= 15; y++) {
                    double belly = Math.sin((y - 2) / 13.0 * Math.PI) * 1.6;
                    int out = x1 + (int)Math.round(belly);
                    this.s.box(out, y, z0 + 4, out, y, z1 - 1, y % 4 == 1 ? dark : plank);
                    for (int z = z0 - 9; z < z0 + 4; z++) {
                        double t = (z0 + 4 - z) / 13.0, half = (25.0 + belly) * Math.sqrt(Math.max(0.0, 1.0 - t * t));
                        if (y > 3 + t * 5.0) {
                            int e = (int)Math.round(25 + half);
                            this.s.box(Math.max(0, (int)Math.round(25 - half)), y, z, Math.max(0, (int)Math.round(25 - half)) + 1, y, z, y % 4 == 1 ? this.wood("walnut", 'x') : across);
                            this.s.box(e - 1, y, z, e, y, z, y % 4 == 1 ? this.wood("walnut", 'x') : across);
                        }
                    }
                }
                this.s.box(x0, 16, z0 + 4, x0, 17, z1 - 1, dark);
                this.s.box(x1, 16, z0 + 4, x1, 17, z0 + 5, dark);
                this.s.box(x0, 16, z0 + 2, x1, 18, z0 + 3, this.wood("walnut", 'x'));
                this.s.rod(25, 14, z0 - 8, 25, 24, z0 - 21, 1.2, this.wood("honey", 'z'));
                this.s.ball(25.5, 14.0, z0 - 10.0, 2.6, 3.0, 2.6, gilt);
                // the mast, a yard, a sail with a skull that smiles, and the flag
                this.s.box(24, 14, z0 + 1, 26, 72, z0 + 3, this.wood("honey", 'y'));
                this.s.rod(8, 64, z0 + 2, 43, 64, z0 + 2, 1.1, this.wood("honey", 'x'));
                this.s.rod(10, 36, z0 + 2, 41, 36, z0 + 2, 0.8, this.wood("honey", 'x'));
                String[] skull = {"..kkkkkkk..", ".kkkkkkkkk.", "kkkkkkkkkkk", "kk..kkk..kk", "kk..kkk..kk", "kkkkk.kkkkk", ".kkkkkkkkk.", "..k.k.k.k..", "..kkkkkkk.."};
                for (int y = 37; y <= 63; y++) {
                    double full = Math.sin((y - 36) / 27.0 * Math.PI), half = 15.0 - full * 1.5;
                    for (int x = (int)(25.5 - half); x <= 25.5 + half; x++) {
                        int row = 54 - y + 1, col = x - 20;
                        boolean black = row >= 0 && row < 9 && col >= 0 && col < 11 && skull[row].charAt(col) == 'k';
                        this.s.set(x, y, z0 - (int)Math.round(full * 3.0), this.cloth(black ? "black" : Math.floorMod(x, 10) == 5 ? "light_gray" : "white"));
                    }
                }
                this.s.box(27, 68, z0 + 2, 36, 72, z0 + 2, this.cloth("red"));
                this.s.set(36, 70, z0 + 2, 0);
                // the stern, carved, with two windows
                this.s.box(x0, 4, z1 - 1, x1, 40, z1, across);
                this.s.form(x0, 41, z1 - 1, x1, 50, z1, (x, y, z) -> y - 41 < 9.0 - Math.pow((x - 25) / 24.0, 2.0) * 9.0 ? across : -1);
                for (int cx : new int[]{13, 37}) {
                    this.s.ball(cx + 0.5, 34.0, z1 - 1.0, 4.6, 4.6, 1.0, gilt);
                    this.s.ball(cx + 0.5, 34.0, z1 - 1.0, 3.2, 3.2, 1.6, this.paint("light_blue"));
                }
                this.s.box(x0, 41, z1 - 2, x1, 41, z1 - 2, gilt);
            }
            case SPACE -> {
                int hull = this.tin("white"), red = this.tin("red"), steel = this.metal("steel");
                // a rocket that lies on its side: the feet are in her nose
                this.s.box(x1, 4, z0 + 4, x1, 17, z1 - 2, hull);
                this.s.box(x1, 9, z0 + 4, x1, 10, z1 - 2, red);
                for (int z = z0 + 30; z < z1 - 8; z += 20) {
                    this.s.ball(x1 + 0.5, 13.5, z + 0.5, 1.0, 3.4, 3.4, steel);
                    this.s.ball(x1 + 1.0, 13.5, z + 0.5, 1.0, 2.2, 2.2, this.paint("light_blue"));
                }
                this.s.form(0, 0, z0 - 13, 51, 30, z0 + 3, (x, y, z) -> {
                    double t = (z0 + 4 - z) / 17.0, r = 1.0 - t * t, a = (x + 0.5 - 25.0) / 25.0, b = (y + 0.5 - 12.0) / 14.0, q = a * a + b * b;
                    return r > 0.0 && q <= r && q > r - 0.22 ? t > 0.55 ? red : hull : -1;
                });
                this.s.box(x0, 4, z0 + 3, x1, 26, z0 + 4, hull);
                this.s.box(x0 + 1, 18, z0 + 5, x1 - 3, 25, z0 + 5, 0);
                // fins, and the ring of the engine at the head
                this.s.box(x0, 2, z1 - 1, x1, 34, z1, hull);
                this.s.form(x0, 35, z1 - 1, x1, 46, z1, (x, y, z) -> Math.hypot((x - 25) / 25.0, (y - 30) / 17.0) < 1.0 ? hull : -1);
                this.s.form(6, 20, z1 - 2, 44, 46, z1 - 2, (x, y, z) -> {
                    double q = Math.hypot((x + 0.5 - 25.0) / 17.0, (y + 0.5 - 31.0) / 12.0);
                    return q < 1.0 ? q > 0.86 ? red : q > 0.72 ? steel : this.paint(Math.floorMod(x * 7 + y * 3, 11) == 0 ? "yellow" : "blue") : -1;
                });
                for (int k = 0; k < 18; k++) {
                    this.s.box(x1 + 1, 2 + k, z1 - 22 + k, x1 + 2, 2 + k, z1 - 2, red);
                }
                for (int[] p : new int[][]{{x0 + 2, z0 + 5}, {x1 - 4, z0 + 5}, {x0 + 2, z1 - 5}, {x1 - 4, z1 - 5}}) {
                    this.s.box(p[0], 0, p[1], p[0] + 1, 13, p[1] + 1, steel);
                }
            }
            case CASTLE -> {
                int stone = this.paint("white"), rim = this.paint("light_gray"), roof = this.paint("purple"), gold = this.metal("brass"), veil = this.cloth("pink");
                for (int[] p : new int[][]{{x0 + 2, z0 + 2}, {x1 - 2, z0 + 2}, {x0 + 2, z1 - 3}, {x1 - 2, z1 - 3}}) {
                    // a tower for each post
                    this.s.drum(p[0] + 0.5, 0, p[1] + 0.5, 54, 2.7, 2.7, stone);
                    for (int y = 4; y < 54; y += 6) {
                        this.s.set(p[0] + (y / 6 % 2 == 0 ? 2 : -2), y, p[1] + 1, rim);
                        this.s.set(p[0] + 1, y + 2, p[1] + (p[1] < 200 ? -2 : 2), rim);
                    }
                    this.s.drum(p[0] + 0.5, 55, p[1] + 0.5, 57, 3.6, 3.6, rim);
                    this.s.drum(p[0] + 0.5, 58, p[1] + 0.5, 70, 3.8, 0.6, roof);
                    this.s.box(p[0], 71, p[1], p[0], 73, p[1], gold);
                }
                // the canopy, its frill, and the veils tied back at the posts
                this.s.box(x0 + 4, 54, z0 + 4, x1 - 4, 54, z1 - 5, this.m("bed_awning[color=magenta]"));
                for (int x = x0 + 5; x <= x1 - 5; x++) {
                    this.s.box(x, 50 + (int)(Math.abs(Math.sin(x * 0.45)) * 2.4), z0 + 2, x, 54, z0 + 2, x % 7 == 0 ? this.cloth("yellow") : veil);
                }
                for (int z = z0 + 5; z <= z1 - 6; z++) {
                    this.s.box(x1 - 2, 50 + (int)(Math.abs(Math.sin(z * 0.45)) * 2.4), z, x1 - 2, 54, z, z % 7 == 0 ? this.cloth("yellow") : veil);
                }
                for (int y = 20; y <= 52; y++) {
                    double pull = Math.exp(-Math.pow((y - 32) / 9.0, 2.0));
                    int w = 9 - (int)Math.round(pull * 6.0);
                    this.s.box(x1 - 2, y, z1 - 6 - w, x1 - 2, y, z1 - 6, y == 32 ? this.cloth("yellow") : veil);
                    this.s.box(x1 - 2, y, z0 + 5, x1 - 2, y, z0 + 5 + Math.max(0, w - 5), y == 32 ? this.cloth("yellow") : veil);
                }
                // walls with battlements at the head and the foot
                this.s.box(x0 + 5, 12, z0 + 2, x1 - 5, 30, z0 + 3, stone);
                this.s.box(x0 + 5, 12, z1 - 3, x1 - 5, 42, z1 - 2, stone);
                for (int x = x0 + 5; x <= x1 - 5; x++) {
                    if (Math.floorMod(x, 6) < 3) {
                        this.s.box(x, 31, z0 + 2, x, 33, z0 + 3, stone);
                        this.s.box(x, 43, z1 - 3, x, 45, z1 - 2, stone);
                    }
                    for (int y = 14; y < 42; y += 4) {
                        if (Math.floorMod(x + y, 9) == 0) {
                            this.s.box(x, y, z1 - 3, x + 1, y, z1 - 3, rim);
                            if (y < 30) {
                                this.s.box(x, y, z0 + 2, x + 1, y, z0 + 2, rim);
                            }
                        }
                    }
                }
                this.s.box(x1 - 1, under, z0 + 5, x1, 16, z1 - 6, stone);
                this.s.box(x0, under, z0 + 5, x0, 16, z1 - 6, stone);
                this.s.ball(25.0, 38.0, z1 - 3.5, 4.0, 4.0, 1.0, gold);
            }
            case DINOS -> {
                int trunk = this.wood("walnut", 'y'), limb = this.wood("walnut", 'x'), leaf = this.plush("green"), light = this.plush("lime");
                // a hut of poles tied together, thatched over the head with leaves as large as the bed is wide
                for (int z : new int[]{z0 + 4, z1 - 34, z1 - 4}) {
                    this.s.rod(x0, 0, z, 27, 66, z, 1.5, trunk);
                    this.s.rod(x1 + 1, 0, z, 23, 66, z, 1.5, trunk);
                    this.s.ball(25.0, 62.0, z + 0.5, 2.4, 1.6, 2.4, this.knit("yellow"));
                }
                this.s.rod(25, 62, z0 - 1, 25, 62, z1 - 1, 1.4, this.wood("walnut", 'z'));
                for (int side = -1; side <= 1; side += 2) {
                    for (int row = 0; row < 5; row++) {
                        for (int z = z1 - 40 + row % 2 * 4; z < z1; z += 8) {
                            double y = 64 - row * 7.5, x = 25 + side * (2 + row * 3.4);
                            int k = (int)(chance(row, z, side + 1, 241) * 2.0);
                            for (int i = 0; i <= 11; i++) {
                                double w = 4.4 * Math.sin(Math.min(1.0, (i + 1) / 9.0) * Math.PI * 0.85);
                                this.s.box((int)Math.round(x + side * i * 0.45), (int)Math.round(y - i), (int)Math.round(z - w), (int)Math.round(x + side * i * 0.45), (int)Math.round(y - i), (int)Math.round(z + w), i == 0 ? limb : k == 0 ? leaf : light);
                            }
                        }
                    }
                }
                // rounded stones at the head, a log along the side, claws for feet
                for (int k = 0; k < 7; k++) {
                    this.s.ball(5.0 + k * 6.6, 28.0 + (k % 2) * 3.0, z1 - 1.5, 4.6, 9.0 + k % 3, 2.2, this.paint(k % 2 == 0 ? "light_gray" : "gray"));
                }
                this.s.box(x0, under, z0 + 2, x0 + 1, 16, z1 - 2, this.wood("walnut", 'z'));
                this.s.rod(x1, 14, z0 + 2, x1, 14, z1 - 3, 2.2, this.wood("walnut", 'z'));
                this.s.rod(x0 + 1, 18, z0 + 2, x1, 18, z0 + 2, 2.2, limb);
                for (int[] p : new int[][]{{x0 + 3, z0 + 5}, {x1 - 5, z0 + 5}, {x0 + 3, z1 - 6}, {x1 - 5, z1 - 6}}) {
                    this.s.drum(p[0] + 0.5, 0, p[1] + 0.5, 13, 3.4, 2.6, this.plush("green"));
                    for (int k = -1; k <= 1; k++) {
                        this.s.box(p[0] + k * 2, 0, p[1] - 4, p[0] + k * 2, 1, p[1] - 3, this.paint("white"));
                    }
                }
            }
            case DACHA -> {
                int iron = this.metal("steel"), ball = this.metal("brass"), pale = this.paint("light_blue");
                for (int[] p : new int[][]{{x0 + 1, z0 + 2}, {x1 - 1, z0 + 2}, {x0 + 1, z1 - 2}, {x1 - 1, z1 - 2}}) {
                    int h = p[1] < 200 ? 36 : 50;
                    this.s.box(p[0] - 1, 0, p[1] - 1, p[0], h, p[1], pale);
                    this.s.ball(p[0], h + 2.8, p[1], 2.4, 2.4, 2.4, ball);
                    this.s.box(p[0] - 1, h - 12, p[1] - 1, p[0], h - 11, p[1], ball);
                }
                for (int end = 0; end < 2; end++) {
                    int z = end == 0 ? z0 + 1 : z1 - 3, h = end == 0 ? 34 : 48;
                    this.s.box(x0 + 1, h - 1, z, x1 - 2, h, z, pale);
                    this.s.box(x0 + 1, 17, z, x1 - 2, 18, z, pale);
                    for (int x = x0 + 6; x < x1 - 4; x += 6) {
                        this.s.box(x, 19, z, x, h - 2, z, iron);
                        if ((x - x0) / 6 % 2 == 1) {
                            this.s.ball(x + 0.5, (17 + h) * 0.5, z + 0.5, 1.6, 1.6, 1.0, ball);
                        }
                    }
                }
                this.s.box(x0, 12, z0 + 2, x0, 13, z1 - 2, iron);
                this.s.box(x1, 12, z0 + 2, x1, 13, z1 - 2, iron);
                // a valance crocheted by somebody who had time
                for (int z = z0 + 3; z <= z1 - 3; z++) {
                    int low = 4 + (int)(Math.abs(Math.sin(z * 0.35)) * 2.6);
                    for (int y = low; y <= 13; y++) {
                        if (y == low || y > 11 || Math.floorMod(z + y, 4) != 0 && Math.floorMod(z - y, 4) != 0) {
                            this.s.set(x1, y, z, this.cloth("white"));
                        }
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ the light by the bed
    private void bedside() {
        int x0 = 54, x1 = 67, z0 = 234, z1 = 247;
        switch (this.theme) {
            case PIRATES -> {
                // a cask, and on it the lantern of the ship
                this.cask(60.5, 0, 240.5, 21, 6.4);
                int brass = this.metal("brass");
                this.s.drum(60.5, 22, 240.5, 23, 4.0, 4.0, brass);
                this.s.drum(60.5, 24, 240.5, 40, 3.2, 3.2, this.m("bed_pane"));
                this.s.drum(60.5, 24, 240.5, 40, 2.2, 2.2, this.glow("ember"));
                for (int[] p : new int[][]{{57, 237}, {63, 237}, {57, 243}, {63, 243}}) {
                    this.s.box(p[0], 24, p[1], p[0], 40, p[1], brass);
                }
                this.s.drum(60.5, 41, 240.5, 45, 4.2, 1.4, brass);
                this.s.drum(60.5, 46, 240.5, 47, 0.8, 0.8, brass);
            }
            case SPACE -> {
                int tin = this.tin("light_gray");
                this.s.box(x0, 0, z0, x1, 17, z1, tin);
                this.s.box(x0 + 2, 3, z0, x1 - 2, 14, z0, this.tin("blue"));
                this.s.box(x0 + 3, 12, z0 - 1, x0 + 5, 12, z0 - 1, this.paint("red"));
                this.s.box(x0 + 8, 12, z0 - 1, x0 + 9, 12, z0 - 1, this.paint("lime"));
                // a lamp in which something warm rises and falls and cannot make up its mind
                this.s.drum(60.5, 18, 240.5, 23, 4.0, 2.4, this.metal("steel"));
                this.s.form(55, 24, 235, 66, 44, 246, (x, y, z) -> {
                    double r = 2.4 + Math.sin((y - 24) / 20.0 * Math.PI) * 1.7, q = Math.hypot(x + 0.5 - 60.5, z + 0.5 - 240.5);
                    return q <= r ? Math.sin(y * 0.7 + x) + Math.sin(z * 0.9 + y * 0.4) > 0.5 ? this.glow("ember") : this.glow("lava") : -1;
                });
                this.s.drum(60.5, 45, 240.5, 47, 2.4, 1.2, this.metal("steel"));
            }
            case CASTLE -> {
                int white = this.paint("white"), gold = this.metal("brass");
                this.s.drum(60.5, 0, 240.5, 1, 5.0, 4.2, white);
                this.s.drum(60.5, 2, 240.5, 18, 1.8, 1.8, white);
                this.s.drum(60.5, 19, 240.5, 21, 6.6, 6.8, white);
                this.s.drum(60.5, 21, 240.5, 21, 6.0, 6.0, this.cloth("pink"));
                // three candles in a branch of glass
                this.s.drum(60.5, 22, 240.5, 23, 2.8, 2.0, gold);
                this.s.box(60, 24, 240, 60, 33, 240, gold);
                this.s.rod(60, 27, 240, 56, 30, 240, 0.6, gold);
                this.s.rod(60, 27, 240, 64, 30, 240, 0.6, gold);
                for (int[] c : new int[][]{{56, 31}, {60, 34}, {64, 31}}) {
                    this.s.box(c[0], c[1], 240, c[0], c[1] + 4, 240, this.paint("white"));
                    this.s.ball(c[0] + 0.5, c[1] + 6.5, 240.5, 1.3, 1.9, 1.3, this.glow("flame"));
                }
                for (int[] c : new int[][]{{55, 28}, {65, 28}, {58, 30}, {62, 30}}) {
                    this.s.box(c[0], c[1] - 2, 241, c[0], c[1] - 1, 241, this.m("bed_pane"));
                }
            }
            case DINOS -> {
                // a stump, and on it a mountain that smokes
                this.s.drum(60.5, 0, 240.5, 15, 7.0, 5.8, this.wood("walnut", 'y'));
                this.s.drum(60.5, 16, 240.5, 16, 5.6, 5.6, this.wood("pine", 'y'));
                this.s.form(52, 17, 232, 69, 33, 249, (x, y, z) -> {
                    double r = 7.6 - (y - 17) * 0.36 + Math.sin(Math.atan2(z - 240, x - 60) * 5.0) * 0.5, q = Math.hypot(x + 0.5 - 60.5, z + 0.5 - 240.5);
                    double run = Math.abs(Math.sin(Math.atan2(z - 240, x - 60) * 2.5 + y * 0.15));
                    return q > r ? -1 : y > 30 && q < r - 1.0 || run < 0.22 && q > r - 1.2 && y > 20 ? this.glow("ember") : this.paint(chance(x, y, z, 251) < 0.3 ? "gray" : "brown");
                });
                this.s.ball(61.5, 37.0, 240.5, 1.8, 1.4, 1.8, this.plush("light_gray"));
                this.s.ball(59.5, 41.0, 239.5, 2.6, 1.8, 2.4, this.plush("white"));
            }
            case DACHA -> {
                // a standard lamp with a shade like a skirt, fringed
                this.s.drum(60.5, 0, 240.5, 1, 5.4, 4.6, this.wood("walnut", 'y'));
                this.s.box(60, 2, 240, 60, 52, 240, this.wood("walnut", 'y'));
                this.s.ball(60.5, 20.0, 240.5, 1.8, 2.4, 1.8, this.wood("walnut", 'y'));
                this.s.ball(60.5, 46.5, 240.5, 1.6, 2.2, 1.6, this.glow("bulb"));
                this.s.form(49, 41, 230, 72, 55, 249, (x, y, z) -> {
                    double r = 9.4 - Math.max(0, y - 43) * 0.42, q = Math.hypot(x + 0.5 - 60.5, z + 0.5 - 240.5);
                    boolean hem = y <= 42;
                    return q > r || q < r - 1.3 ? -1 : hem ? Math.floorMod(x + z, 2) == 0 ? this.cloth("yellow") : -1 : y == 43 || y == 55 ? this.cloth("red") : this.glow("amber");
                });
            }
        }
    }

    /** A cask: staves, bellied, with three hoops. */
    private void cask(double cx, int y0, double cz, int high, double r) {
        this.s.form((int)(cx - r - 2), y0, (int)(cz - r - 2), (int)(cx + r + 2), y0 + high, (int)(cz + r + 2), (x, y, z) -> {
            double t = (y - y0) / (double)high, w = r * (0.84 + 0.20 * Math.sin(t * Math.PI)), q = Math.hypot(x + 0.5 - cx, z + 0.5 - cz);
            boolean hoop = Math.abs(t - 0.12) < 0.05 || Math.abs(t - 0.5) < 0.04 || Math.abs(t - 0.88) < 0.05;
            return q > w ? -1 : hoop ? this.metal("steel") : y == y0 + high ? this.wood("honey", 'x') : this.wood("walnut", 'y');
        });
    }

    // ------------------------------------------------------------------ the wardrobe one comes out of
    private void wardrobe() {
        int side = switch (this.theme) {
            case PIRATES -> this.wood("cherry", 'y');
            case SPACE -> this.tin("white");
            case CASTLE -> this.paint("white");
            case DINOS -> this.wood("honey", 'y');
            case DACHA -> this.wood("walnut", 'y');
        }, trim = switch (this.theme) {
            case PIRATES -> this.metal("brass");
            case SPACE -> this.tin("blue");
            case CASTLE -> this.paint("pink");
            case DINOS -> this.wood("walnut", 'y');
            case DACHA -> this.wood("honey", 'y');
        }, dark = this.m("bed_dark");
        int x0 = 104, z0 = 124, z1 = 149, high = 58;
        this.s.box(x0, 0, z0, X1, high, z1, side);
        this.s.box(x0 - 1, high + 1, z0 - 1, X1, high + 2, z1 + 1, trim);
        this.s.box(x0 - 1, 0, z0 - 1, X1, 0, z1 + 1, trim);
        this.s.box(x0, 1, z0 + 2, X1, high - 2, z1 - 2, dark);
        // it is open: one leaf stands out into the room, the other is shut
        this.s.box(x0, 1, z0 + 6, x0 + 4, 40, z1 - 7, 0);
        this.s.box(x0 + 5, 1, z0 + 8, x0 + 5, 34, z1 - 8, this.m("bed_back"));
        for (int z = z0 + 3; z < z1 - 3; z += 4) {
            // coats of somebody of the same size, only not one's own
            String[] c = {"red", "yellow", "cyan", "purple", "green", "orange"};
            this.s.box(x0 + 2, 18 + z % 5, z, x0 + 4, 40, z + 2, z > z0 + 7 && z < z1 - 9 ? 0 : this.cloth(c[Math.floorMod(z / 4 + (int)this.seed, 6)]));
        }
        this.s.box(x0 + 1, 41, z0 + 2, x0 + 4, high - 3, z1 - 2, dark);
        this.s.box(x0 - 1, 2, z1 - 6, x0 - 1, high - 2, z1 - 1, side);
        this.s.box(x0 - 1, 2, z0 + 1, x0 - 1, high - 2, z0 + 5, side);
        this.s.box(x0 - 13, 2, z1 - 5, x0 - 2, high - 2, z1 - 5, side);
        this.s.box(x0 - 13, 2, z1 - 5, x0 - 13, high - 2, z1 - 5, trim);
        this.s.ball(x0 - 11.0, 28.0, z1 - 6.0, 1.2, 1.2, 1.2, this.metal("brass"));
        for (int y = 6; y < high - 8; y += 14) {
            this.s.box(x0 - 11, y, z1 - 6, x0 - 4, y, z1 - 6, trim);
        }
        // the sill one steps down from
        this.s.box(x0 - 3, 0, z0 + 7, x0 - 1, 0, z1 - 8, trim);
    }

    // ------------------------------------------------------------------ furniture
    private void furniture() {
        // places by the walls: how it is turned, where the corner of the piece that is drawn at nought lies, and how high it may be: under the window and under what is drawn it has to be low
        int[][] places = {{0, 64, Z0, WY0 - 6}, {0, 1, Z0, 32}, {1, X1, 154, 99}, {1, X1, 186, 99}, {1, X1, 218, 99}, {2, 100, Z1, 99}};
        List<String> all = new ArrayList<>(Pieces.names(this.theme));
        Collections.shuffle(all, this.dice);
        for (int i = 0; i < places.length; i++) {
            int[] p = places[i];
            String n = null;
            for (String one : all) {
                if (n == null && Pieces.high(one) < p[3]) {
                    n = one;
                }
            }
            if (n == null || i > 1 && i == 2 + (int)Math.floorMod(this.seed, 9)) {
                // (one of the places may be empty: there is room to run)
                continue;
            }
            all.remove(n);
            Pieces piece = Pieces.of(n);
            this.s.stamp(piece.s, p[0], p[1], 0, p[2]);
            this.pieces.add(n);
            for (int[] l : piece.ledges) {
                this.ledges.add(new int[]{p[0] == 1 ? p[1] - l[2] : p[0] == 2 ? p[1] - l[0] : p[1] + l[0], l[1], p[0] == 1 ? p[2] + l[0] : p[0] == 2 ? p[2] - l[2] : p[2] + l[2], p[0]});
            }
        }
        Collections.shuffle(this.ledges, this.dice);
    }

    // ------------------------------------------------------------------ what it has drawn
    private void drawings() {
        // two leaves of paper by the window, one beside the other: what it is afraid of, and what helps
        for (int k = 0; k < 2; k++) {
            String[] pic = Drawings.of(this.dread, k);
            int wide = pic[0].length() + 2, high = pic.length + 2, x0 = 3 + k * 26, y0 = 35 + k * 2;
            for (int r = 0; r < high; r++) {
                for (int c = 0; c < wide; c++) {
                    boolean rim = r == 0 || c == 0 || r == high - 1 || c == wide - 1;
                    // (strips of tape hold them at the upper corners)
                    this.s.set(x0 + c, y0 + high - 1 - r, Z0 - 1, this.cloth(r == 0 && (c == 0 || c == wide - 1) ? "yellow" : Drawings.ink(rim ? '.' : pic[r - 1].charAt(c - 1))));
                }
            }
        }
    }

    // ------------------------------------------------------------------ what lies about
    private void toys() {
        List<int[]> free = new ArrayList<>(List.of(SPOTS));
        Collections.shuffle(free, this.dice);
        List<String> toys = new ArrayList<>(Pieces.toys(this.theme));
        Collections.shuffle(toys, this.dice);
        int n = 3 + (int)Math.floorMod(this.seed >> 3, 2);
        for (int i = 0; i < n; i++) {
            int[] at = free.remove(free.size() - 1);
            Sheet t = Pieces.toy(toys.get(i % toys.size()));
            int turn = this.dice.nextInt(4), half = 6;
            this.s.stamp(t, turn, at[0] + (turn == 0 || turn == 3 ? -half : half), 0, at[1] + (turn < 2 ? -half : half));
        }
        this.spots.addAll(free);
    }

    // ------------------------------------------------------------------ how one gets up there
    /** How high something may lie that one is to look for. */
    private static final int LOW = 4, HIGH = 26;
    private static final int W = X1 + 1, L = Z1 - Z0 + 1;

    /** What there is to climb by here: a mark of silk, or a tape measure. */
    private int hangs(int turn) {
        String way = turn == 0 ? "south" : turn == 1 ? "west" : "north";
        return switch (this.theme) {
            case PIRATES, CASTLE -> this.m("bed_bookmark[facing=" + way + ",which=1]");
            case SPACE -> this.m("bed_bookmark[facing=" + way + ",which=2]");
            case DINOS -> this.m("bed_bookmark[facing=" + way + ",which=3]");
            case DACHA -> this.m("bed_tape[facing=" + way + "]");
        };
    }

    /** From the furniture something hangs down to climb by, wherever one could not get up otherwise; what nobody gets to all the same is no place for anything. */
    private void climbs() {
        int[] back = this.walk();
        for (int[] l : this.ledges) {
            if (l[1] <= HIGH && this.nearest(back, l) < 0) {
                this.hang(l);
            }
        }
        back = this.walk();
        List<int[]> good = new ArrayList<>(), rest = new ArrayList<>();
        for (int[] l : this.ledges) {
            if (this.nearest(back, l) >= 0) {
                (l[1] >= LOW && l[1] <= HIGH ? good : rest).add(l);
            }
        }
        this.ledges.clear();
        this.ledges.addAll(rest);
        this.ledges.addAll(good);
        for (int[] l : this.ledges) {
            int at = this.nearest(back, l);
            while (at / (W * L) > 0 && back[at] >= 0) {
                at = back[at];
            }
            this.feet.add(new int[]{at % W, Z0 + at / W % L});
        }
        this.between(back);
    }

    /** More places of the floor, between the others, for a night that brings much: after those, for they are not so good. One gets to each of them. */
    private void between(int[] back) {
        List<int[]> all = new ArrayList<>();
        for (int z = 142; z <= 238; z += 3) {
            for (int x = 58; x <= 108; x += 3) {
                boolean bare = Math.hypot(x - ENTRY[0], z - ENTRY[2]) > 11.0 && Math.hypot(x - HOST_X, z - HOST_Z) > 8.0;
                for (int k = 0; k < 25 && bare; k++) {
                    bare = this.bare(x + k % 5 - 2, z + k / 5 - 2);
                }
                for (int[] s : SPOTS) {
                    bare &= Math.hypot(x - s[0], z - s[1]) > 7.0;
                }
                if (bare && back[(z - Z0) * W + x] != -2) {
                    all.add(new int[]{x, z});
                }
            }
        }
        Collections.shuffle(all, this.dice);
        List<int[]> more = new ArrayList<>();
        for (int[] one : all) {
            if (more.stream().allMatch(o -> Math.hypot(o[0] - one[0], o[1] - one[1]) > 9.0)) {
                more.add(one);
            }
        }
        this.spots.addAll(more);
    }

    /** Out from there to the edge, and from the edge down to the floor. */
    private void hang(int[] l) {
        int dx = l[3] == 1 ? -1 : 0, dz = l[3] == 0 ? 1 : l[3] == 2 ? -1 : 0, y = l[1];
        for (int side = 0; side < 5; side++) {
            // (if there is something in the way, a step or two aside)
            int off = side == 0 ? 0 : (side + 1) / 2 * (side % 2 == 0 ? 1 : -1), x = l[0] + (dz != 0 ? off : 0), z = l[2] + (dx != 0 ? off : 0);
            for (int k = 0; k < 26 && this.open(x, y, z) && this.open(x, y + 1, z); k++, x += dx, z += dz) {
                if (!this.open(x, y - 1, z)) {
                    continue;
                }
                boolean down = k > 0 && x > 0 && x < X1 && z > Z0 && z < Z1;
                for (int q = 0; q < y && down; q++) {
                    down = this.s.get(x, q, z) == 0;
                }
                if (down) {
                    int rope = this.hangs(l[3]);
                    this.s.box(x, 0, z, x, y - 1, z, rope);
                    return;
                }
                break;
            }
        }
    }

    private static boolean passes(String n) {
        return n.equals("minecraft:air") || n.startsWith("dreamrift:bed_back") || climb(n);
    }

    private static boolean climb(String n) {
        return n.startsWith("dreamrift:bed_bookmark") || n.startsWith("dreamrift:bed_tape[") || n.startsWith("dreamrift:bed_loops") || n.startsWith("dreamrift:bed_ribbon");
    }

    private boolean open(int x, int y, int z) {
        return this.s.inside(x, y, z) && passes(this.s.names().get(this.s.get(x, y, z)));
    }

    /** Every place one gets to on one's own feet from the wardrobe, and from where one gets there (-1 where it begins, -2 where nobody gets). */
    private int[] walk() {
        List<String> names = this.s.names();
        boolean[] free = new boolean[names.size()], rope = new boolean[names.size()];
        for (int i = 0; i < free.length; i++) {
            free[i] = passes(names.get(i));
            rope[i] = climb(names.get(i));
        }
        int[] back = new int[W * L * (H + 1)];
        java.util.Arrays.fill(back, -2);
        java.util.ArrayDeque<Integer> todo = new java.util.ArrayDeque<>();
        int from = ((int)ENTRY[2] - Z0) * W + (int)ENTRY[0];
        back[from] = -1;
        todo.add(from);
        int[] wx = {1, -1, 0, 0}, wz = {0, 0, 1, -1};
        while (!todo.isEmpty()) {
            int at = todo.poll(), x = at % W, z = Z0 + at / W % L, y = at / (W * L);
            boolean climbs = rope[this.s.get(x, y, z)], above = y + 2 < H && free[this.s.get(x, y + 2, z)];
            if (climbs && above && rope[this.s.get(x, y + 1, z)]) {
                this.step(back, todo, at, x, y + 1, z);
            }
            for (int k = 0; k < 4; k++) {
                int nx = x + wx[k], nz = z + wz[k];
                if (nx < 0 || nx > X1 || nz < Z0 || nz > Z1) {
                    continue;
                }
                if (above && y + 2 < H && !free[this.s.get(nx, y, nz)] && free[this.s.get(nx, y + 1, nz)] && free[this.s.get(nx, y + 2, nz)]) {
                    this.step(back, todo, at, nx, y + 1, nz);
                }
                if (free[this.s.get(nx, y, nz)] && free[this.s.get(nx, y + 1, nz)]) {
                    int d = y;
                    while (d > 0 && free[this.s.get(nx, d - 1, nz)] && !rope[this.s.get(nx, d, nz)]) {
                        d--;
                    }
                    this.step(back, todo, at, nx, d, nz);
                }
            }
        }
        return back;
    }

    private void step(int[] back, java.util.ArrayDeque<Integer> todo, int from, int x, int y, int z) {
        int to = (y * L + z - Z0) * W + x;
        if (back[to] == -2) {
            back[to] = from;
            todo.add(to);
        }
    }

    /** The place from which a hand gets to it, or -1. */
    private int nearest(int[] back, int[] l) {
        int best = -1;
        double least = 2.7;
        for (int y = Math.max(0, l[1] - 3); y <= Math.min(H - 1, l[1] + 2); y++) {
            for (int z = Math.max(Z0, l[2] - 3); z <= Math.min(Z1, l[2] + 3); z++) {
                for (int x = Math.max(0, l[0] - 3); x <= Math.min(X1, l[0] + 3); x++) {
                    double up = y + 1.62 - l[1] - 0.4, far = Math.sqrt((x - l[0]) * (x - l[0]) + (z - l[2]) * (z - l[2]) + up * up);
                    if (far < least && back[(y * L + z - Z0) * W + x] != -2) {
                        least = far;
                        best = (y * L + z - Z0) * W + x;
                    }
                }
            }
        }
        return best;
    }

    /** Whether nothing stands on this spot of the floor. */
    public boolean bare(int x, int z) {
        return x > 0 && x < X1 && z > Z0 && z < Z1 && this.s.get(x, 0, z) == 0 && this.s.get(x, 1, z) == 0;
    }
}
