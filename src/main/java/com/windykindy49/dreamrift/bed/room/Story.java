package com.windykindy49.dreamrift.bed.room;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What one finds in the three books: a world of paper. The first is folded, and what is in it stands up as one comes to a page; the second is the front of a house with a flap for every window; the
 * third has only been drawn, and somebody has yet to colour it in. All of them run from the west, where one comes in, to the east.
 */
public final class Story extends Brush {
    /** The middle of the way, from north to south, and how far a book goes. */
    public static final int MID = 186, LONG = 160;
    /** A page of the first book is so long, and so wide. */
    public static final int LEAF = 32, Z0 = 164, Z1 = 208;

    /** A picture that stands up out of a slot in the page: where, and what of it is printed on which spot (from north to south, and up). */
    public static final class Layer {
        public final int x, leaf;
        public final Mural picture;

        Layer(int x, int leaf, Mural picture) {
            this.x = x;
            this.leaf = leaf;
            this.picture = picture;
        }

        public int high() {
            return this.picture.high;
        }

        public int wide() {
            return this.picture.wide;
        }

        /** The ink on a spot, or null where there is a hole in the paper. */
        public String ink(int z, int y) {
            return this.picture.at(z - Z0, y);
        }
    }

    /** A thing in the colouring book: the spots it is of, and the ink each has once it has been coloured. */
    public static final class Thing {
        public final String name;
        public final List<int[]> spots = new ArrayList<>();
        public final List<String> inks = new ArrayList<>();
        /** Where one has to be, or to look, to colour it: its middle. */
        public double x, y, z;

        Thing(String name) {
            this.name = name;
        }

        void add(int x, int y, int z, String ink) {
            this.spots.add(new int[]{x, y, z});
            this.inks.add(ink);
        }

        private java.util.Set<Long> all;

        private boolean has(int x, int y, int z) {
            if (this.all == null) {
                this.all = new java.util.HashSet<>();
                for (int[] s : this.spots) {
                    this.all.add((long)s[0] << 40 | (long)(s[1] + 64) << 20 | s[2]);
                }
            }
            return this.all.contains((long)x << 40 | (long)(y + 64) << 20 | z);
        }

        /** The one of its spots as it is while it is only drawn: a line runs where two of its open sides meet. */
        public String line(int i) {
            int[] s = this.spots.get(i);
            return "bed_outline[down=" + this.has(s[0], s[1] - 1, s[2]) + ",east=" + this.has(s[0] + 1, s[1], s[2]) + ",north=" + this.has(s[0], s[1], s[2] - 1) + ",south=" + this.has(s[0], s[1], s[2] + 1) + ",up=" + this.has(s[0], s[1] + 1, s[2]) + ",west="
                + this.has(s[0] - 1, s[1], s[2]) + "]";
        }

        void done() {
            for (int[] s : this.spots) {
                this.x += s[0] + 0.5;
                this.y += s[1] + 0.5;
                this.z += s[2] + 0.5;
            }
            this.x /= this.spots.size();
            this.y /= this.spots.size();
            this.z /= this.spots.size();
        }
    }

    public final int which;
    public final List<Layer> layers = new ArrayList<>();
    public final Map<String, Thing> things = new LinkedHashMap<>();

    private Story(int which) {
        super(new Sheet(-3, -1, 130, LONG + 6, 78, 242));
        this.which = which;
    }

    public static Story of(int which) {
        Story s = new Story(which);
        switch (which) {
            case 1 -> s.folded();
            case 2 -> s.flaps();
            default -> s.outlines();
        }
        return s;
    }

    public Sheet sheet() {
        return this.s;
    }

    /** Where one comes in. */
    public static double[] entry(int which) {
        return which == 2 ? new double[]{22.5, 0.0, 186.5, -90.0} : new double[]{3.5, 0.0, 186.5, -90.0};
    }

    private int print(String ink) {
        return this.m("bed_print[ink=" + ink + "]");
    }

    /** The page underfoot, with its edges a little brown, and the way printed on it. */
    private void page(int x0, int z0, int x1, int z1, String ground) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean rim = x == x0 || z == z0 || x == x1 || z == z1;
                this.s.set(x, -1, z, this.print(rim ? "cream" : ground));
            }
        }
    }

    // ------------------------------------------------------------------ the folded book
    /** Where in the first book the paper is not: the gap a tab puts a bridge over. */
    public static final int GAP0 = 74, GAP1 = 86, BRIDGE0 = 182, BRIDGE1 = 190;
    /** Where the tabs are: that of the bridge, and the last. */
    public static final int[] TAB = {71, 176}, LAST = {147, 186};
    /** The slots things ride in: x from, x to, z, and what: 0 a hare, 1 a wolf. */
    public static final int[][] SLOTS = {{5, 29, 186, 0}, {34, 62, 185, 1}, {65, 95, 186, 1}, {130, 157, 180, 1}, {130, 157, 192, 1}};
    /** The waves: where each stands. */
    public static final int[] WAVES = {101, 106, 111, 116, 121};

    private void folded() {
        String[] ground = {"grass", "leaf", "grass", "sea", "cream"};
        for (int k = 0; k < 5; k++) {
            this.page(k * LEAF, Z0, k * LEAF + LEAF - 1, Z1, ground[k]);
            for (int x = k * LEAF + 1; x < k * LEAF + LEAF - 1; x++) {
                for (int z = Z0 + 1; z < Z1; z++) {
                    double way = MID + Math.sin(x * 0.11) * 4.0;
                    if (k == 3) {
                        // the sea is lines, as in every book
                        if (Math.floorMod(x * 2 + (int)Math.round(Math.sin(z * 0.5) * 2.0), 9) == 0) {
                            this.s.set(x, -1, z, this.print("sky"));
                        }
                    } else if (Math.abs(z - way) < 3.6) {
                        this.s.set(x, -1, z, this.print(k == 4 ? "gold" : "cream"));
                    } else if (chance(x, z, 0, 501) > 0.95) {
                        this.s.set(x, -1, z, this.print(k == 0 ? chance(x, z, 1, 501) > 0.5 ? "red" : "gold" : k == 1 ? "grass" : k == 4 ? "rose" : "leaf"));
                    }
                }
            }
        }
        this.s.box(GAP0, -1, Z0, GAP1, -1, Z1, 0);
        // the slots
        for (int[] r : SLOTS) {
            for (int x = r[0]; x <= r[1]; x++) {
                if (x < GAP0 || x > GAP1) {
                    this.s.set(x, -1, r[2], this.print("night"));
                }
            }
        }
        // ---- the meadow
        Mural m = new Mural(45, 12);
        for (int k = 0; k < 9; k++) {
            int a = 3 + k * 5, h = 5 + k * 7 % 4;
            if (a < 15 || a > 29) {
                String c = new String[]{"red", "gold", "violet", "white"}[k % 4];
                m.line(a, 0, a, h, 1.0, "leaf").disc(a + 0.5, h + 1.0, 2.2, 2.0, c).disc(a + 0.5, h + 1.0, 0.9, 0.9, "gold").disc(a - 1.0, 1.4, 1.6, 0.9, "leaf");
            }
        }
        this.layers.add(new Layer(12, 0, m));
        m = new Mural(45, 30);
        m.box(6, 0, 24, 13, "cream").box(6, 0, 24, 0, "bark").poly("red", 3, 14, 27, 14, 15, 25).box(19, 18, 21, 27, "bark").box(8, 5, 11, 9, "sky").box(9, 5, 9, 9, "white");
        m.disc(38, 15, 6, 9, "leaf").disc(34, 11, 4, 5, "grass").box(37, 0, 38, 8, "bark");
        clear(m, 12, 0, 18, 9);
        this.layers.add(new Layer(20, 0, m));
        m = new Mural(45, 34);
        m.disc(33, 26, 7, 7, "gold").disc(10, 2, 14, 13, "grass").disc(34, 0, 16, 11, "leaf").disc(22, 0, 12, 7, "grass");
        clear(m, 24, 0, 31, 9);
        this.layers.add(new Layer(27, 0, m));
        // ---- the wood
        int[] at = {178, 193, 184, 196, 181};
        for (int i = 0; i < 5; i++) {
            m = new Mural(45, 40);
            for (int k = 0; k < 6; k++) {
                int a = 2 + k * 8 + (i * 3) % 5, h = 24 + (k * 5 + i * 7) % 12;
                boolean fir = (k + i) % 2 == 0;
                m.box(a, 0, a + 2, h - 6, "bark");
                if (fir) {
                    for (int q = 0; q < 4; q++) {
                        m.poly(q % 2 == 0 ? "leaf" : "grass", a - 5 + q, 5 + q * 6, a + 8 - q, 5 + q * 6, a + 1.5, 13 + q * 6);
                    }
                } else {
                    m.disc(a + 1.5, h, 6.5, 7.0, "leaf").disc(a - 1, h - 3, 4.0, 4.0, "grass");
                }
            }
            for (int a = 0; a < 45; a++) {
                int h = 2 + (int)(chance(a / 2, i, 0, 502) * 4.0);
                m.box(a, 0, a, h, chance(a, i, 1, 502) > 0.8 ? "violet" : "leaf");
            }
            clear(m, at[i] - Z0 - 3, 0, at[i] - Z0 + 3, 10);
            // (the slot goes through them all)
            clear(m, 185 - Z0, 0, 185 - Z0, 9);
            this.layers.add(new Layer(37 + i * 5, 1, m));
        }
        // ---- the gap: rocks on this side, a mill on that
        m = new Mural(45, 26);
        m.poly("gray", -2, 0, 0, 14, 6, 19, 12, 9, 14, 0).poly("gray", 30, 0, 33, 11, 38, 20, 44, 16, 47, 0).poly("cream", 3, 12, 6, 19, 9, 13).poly("cream", 36, 13, 38, 20, 42, 15);
        this.layers.add(new Layer(68, 2, m));
        m = new Mural(45, 38);
        m.poly("cream", 4, 0, 16, 0, 14, 20, 6, 20).poly("red", 5, 20, 15, 20, 10, 27).box(8, 0, 11, 6, "bark").line(10, 21, 1, 31, 1.6, "bark").line(10, 21, 20, 30, 1.6, "bark").line(10, 21, 19, 11, 1.6, "bark").line(10, 21, 0, 12, 1.6, "bark").disc(35, 1, 13, 9, "grass").disc(31, 11, 4, 5, "leaf").box(30, 6, 31, 9, "bark");
        clear(m, 18, 0, 26, 12);
        this.layers.add(new Layer(91, 2, m));
        // ---- the sea has a ship behind it, and a fish in it
        m = new Mural(45, 36);
        m.poly("bark", 6, 6, 9, 2, 24, 2, 28, 7).line(16, 6, 16, 30, 1.0, "bark").poly("white", 17, 9, 27, 9, 17, 28).poly("cream", 15, 9, 8, 9, 15, 24).poly("red", 16, 30, 22, 32, 16, 34);
        clear(m, 18, 0, 26, 9);
        this.layers.add(new Layer(126, 3, m));
        // ---- the castle
        m = new Mural(45, 34);
        m.box(0, 0, 44, 18, "rose");
        for (int a = 0; a < 45; a++) {
            if (a % 6 < 3) {
                m.box(a, 19, a, 21, "rose");
            }
        }
        m.box(2, 0, 10, 27, "cream").poly("violet", 0, 28, 13, 28, 6.5, 34).box(34, 0, 42, 27, "cream").poly("violet", 32, 28, 45, 28, 38.5, 34).box(5, 18, 7, 22, "sky").box(37, 18, 39, 22, "sky");
        bricks(m, "rose", "red");
        clear(m, 18, 0, 26, 11);
        clear(m, 180 - Z0, 0, 180 - Z0, 9);
        clear(m, 192 - Z0, 0, 192 - Z0, 9);
        this.layers.add(new Layer(135, 4, m));
        m = new Mural(45, 30);
        m.box(4, 0, 40, 14, "cream");
        for (int a = 6; a < 40; a += 7) {
            m.box(a, 6, a + 2, 11, "sky").box(a, 11, a + 2, 11, "gold");
        }
        m.poly("leaf", 0, 0, 0, 10, 8, 16, 12, 4, 12, 0).poly("leaf", 44, 0, 44, 10, 36, 16, 32, 4, 32, 0);
        clear(m, 26, 0, 31, 9);
        clear(m, 13, 0, 18, 9);
        this.layers.add(new Layer(141, 4, m));
        m = new Mural(45, 56);
        m.box(12, 0, 32, 34, "rose").box(10, 35, 34, 37, "cream").box(16, 38, 28, 46, "rose").poly("violet", 13, 47, 32, 47, 22.5, 56).box(4, 0, 11, 25, "cream").poly("violet", 2, 26, 14, 26, 8, 34).box(33, 0, 40, 25, "cream").poly("violet", 31, 26, 43, 26, 37, 34);
        for (int k = 0; k < 3; k++) {
            m.box(15 + k * 6, 22, 17 + k * 6, 29, "sky").box(15 + k * 6, 29, 17 + k * 6, 29, "gold");
        }
        m.disc(22.5, 41.5, 3.4, 3.4, "gold").disc(22.5, 41.5, 2.4, 2.4, "white").line(22.5, 41.5, 22.5, 43.5, 1.0, "night").line(22.5, 41.5, 24, 41.5, 1.0, "night");
        bricks(m, "rose", "red");
        this.layers.add(new Layer(153, 4, m));
        // the last page has a stand for its tab
        this.s.box(LAST[0] - 1, 0, LAST[1] - 2, LAST[0] + 1, 0, LAST[1] + 2, this.print("gold"));
    }

    private static void clear(Mural m, int a0, int y0, int a1, int y1) {
        m.clear(a0, y0, a1, y1);
    }

    private static void bricks(Mural m, String on, String line) {
        m.box(0, 0, m.wide - 1, m.high - 1, (a, y) -> on.equals(m.at(a, y)) && (y % 4 == 3 && chance(a / 3, y, 0, 503) > 0.45 || chance(a, y, 1, 503) > 0.985) ? line : null);
    }

    // ------------------------------------------------------------------ the house with flaps
    /** The front of the house: how far to the east; its floors: the height one stands at on each; and the middles of the flaps from north to south. */
    public static final int FRONT = 60, HOUSE0 = 140, HOUSE1 = 232;
    public static final int[] FLOORS = {0, 13, 26, 39, 52}, FLAPS = {156, 171, 186, 201, 216};
    /** Where the ladders go up, by turns. */
    public static final int[] LADDERS = {145, 227, 145, 227};

    private void flaps() {
        // the page before the house: a garden
        for (int x = 0; x <= FRONT + 6; x++) {
            for (int z = 134; z <= 238; z++) {
                boolean rim = x == 0 || z == 134 || z == 238;
                boolean way = Math.abs(z - MID) < 4 && x > 12 || Math.hypot(x - 22, z - MID) < 7.0;
                this.s.set(x, -1, z, this.print(rim ? "cream" : way ? "gold" : chance(x, z, 0, 511) > 0.965 ? chance(x, z, 1, 511) > 0.5 ? "red" : "white" : Math.floorMod(x + z, 14) == 0 ? "leaf" : "grass"));
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            // a hedge cut out of green paper, and two trees like lollipops
            for (int x = 20; x < 52; x++) {
                this.s.box(x, 0, MID + side * 44, x, 3 + (x % 6 < 3 ? 1 : 0), MID + side * 44, this.print("leaf"));
            }
            this.s.box(40, 0, MID + side * 34, 40, 12, MID + side * 34, this.print("bark"));
            this.s.ball(40.5, 17.0, MID + side * 34 + 0.5, 1.0, 7.0, 7.0, this.print("leaf"));
            this.s.ball(40.5, 18.0, MID + side * 34 - 1.5, 1.2, 3.0, 3.0, this.print("grass"));
        }
        // the front: paper with roses, a cornice under each floor, a roof of red tiles
        Mural m = new Mural(HOUSE1 - HOUSE0 + 1, 76);
        m.box(0, 0, m.wide - 1, 63, (a, y) -> {
            int row = Math.floorMod(y, 13);
            return row == 12 ? "cream" : row == 11 ? "gold" : Math.floorMod(a, 9) == 0 ? "cream" : Math.floorMod(a - 4, 9) < 1 && Math.floorMod(y, 5) == 2 ? "red" : "rose";
        });
        m.poly("red", -1, 64, m.wide, 64, m.wide - 14, 76, 14, 76);
        m.box(0, 64, m.wide - 1, 75, (a, y) -> "red".equals(m.at(a, y)) && (Math.floorMod(y, 3) == 0 || Math.floorMod(a + y / 3 * 2, 5) == 0) ? "bark" : null);
        m.box(70, 66, 76, 75, "bark");
        for (int a = 0; a < m.wide; a++) {
            for (int y = 0; y < m.high; y++) {
                String ink = m.at(a, y);
                if (ink != null) {
                    this.s.set(FRONT, y, HOUSE0 + a, this.print(ink));
                }
            }
        }
        // the walks before the upper floors, their railings, and the ladders from one to the next
        for (int f = 1; f < FLOORS.length; f++) {
            int y = FLOORS[f] - 1, hole = LADDERS[f - 1];
            for (int z = HOUSE0; z <= HOUSE1; z++) {
                for (int x = FRONT - 6; x < FRONT; x++) {
                    // (no wider than the ladder: from its top one steps on to the walk on either side)
                    if (x >= FRONT - 2 && z == hole) {
                        continue;
                    }
                    this.s.set(x, y, z, this.print(x == FRONT - 6 ? "gold" : "cream"));
                }
                if (z % 3 != 0) {
                    this.s.set(FRONT - 6, y + 1, z, this.m("bed_doll_rail[facing=west]"));
                }
            }
        }
        for (int k = 0; k < LADDERS.length; k++) {
            for (int y = FLOORS[k]; y <= FLOORS[k + 1]; y++) {
                this.s.set(FRONT - 1, y, LADDERS[k], this.m("bed_doll_ladder[facing=west]"));
            }
        }
        // the frames of the flaps: a hollow behind each, papered dark
        for (int f = 0; f < FLOORS.length; f++) {
            for (int z : FLAPS) {
                boolean door = f == 0 && z == MID;
                int half = door ? 6 : 4, y0 = FLOORS[f] + (door ? 0 : 1), y1 = FLOORS[f] + (door ? 11 : 9);
                this.s.box(FRONT, y0, z - half - 1, FRONT, y1 + 1, z + half + 1, this.print("cream"));
                this.s.box(FRONT, y0, z - half, FRONT, y1, z + half, 0);
                this.s.box(FRONT + 1, y0 - 1, z - half - 1, FRONT + 5, y1 + 1, z + half + 1, this.print("night"));
                this.s.box(FRONT + 1, y0, z - half, FRONT + 4, y1, z + half, 0);
                this.s.box(FRONT + 5, y0, z - half, FRONT + 5, y1, z + half, this.print(door ? "gold" : "violet"));
            }
        }
    }

    // ------------------------------------------------------------------ the colouring book
    /** Where in the third book the page is missing; where the cliff is and how high; where the ink has been spilt; and where the sun hangs. */
    public static final int HOLE0 = 24, HOLE1 = 38, CLIFF = 56, UP = 11, INK0 = 72, INK1 = 100;
    public static final int[] SUN = {148, 49, 186};
    /** The clouds: the middle of each. */
    public static final int[][] CLOUDS = {{118, UP, 183}, {126, UP + 5, 190}, {133, UP + 11, 182}, {140, UP + 16, 190}, {145, UP + 22, 181}, {149, UP + 28, 190}};
    /** An ink that begins so is cotton wool. */
    public static final String PUFF = "puff_";

    private Thing thing(String name) {
        Thing t = new Thing(name);
        this.things.put(name, t);
        return t;
    }

    private void outlines() {
        // white paper: a grey line here and there, where somebody has pressed too hard
        for (int x = 0; x <= LONG; x++) {
            for (int z = 170; z <= 202; z++) {
                int y = x >= CLIFF ? UP - 1 : -1;
                if (x > HOLE0 && x < HOLE1) {
                    continue;
                }
                boolean rim = x == 0 || z == 170 || z == 202 || x == LONG;
                boolean spilt = x >= INK0 && x <= INK1;
                String ink = rim ? "cream" : spilt ? "night" : Math.abs(z - (MID + Math.sin(x * 0.09) * 5.0)) < 0.6 || Math.abs(z - (MID + 7 + Math.sin(x * 0.09) * 5.0)) < 0.6 ? "gray" : "white";
                this.s.set(x, y, z, this.print(ink));
                if (x >= CLIFF && x < CLIFF + 2) {
                    for (int k = -1; k < UP - 1; k++) {
                        this.s.set(x, k, z, this.print(Math.floorMod(z * 3 + k * 5, 17) == 0 ? "gray" : "white"));
                    }
                }
            }
        }
        // where the ink was spilt it is dark: a lid of paper over it, and walls; and in the floor there are holes one would like to see
        this.s.box(INK0, UP + 13, 170, INK1, UP + 13, 202, this.print("night"));
        this.s.box(INK0, UP - 1, 170, INK1, UP + 13, 170, this.print("night"));
        this.s.box(INK0, UP - 1, 202, INK1, UP + 13, 202, this.print("night"));
        for (int z = 171; z < 202; z++) {
            for (int y = UP; y < UP + 13; y++) {
                boolean way = Math.hypot(z - MID, Math.max(0, y - UP - 4)) < 4.6;
                if (!way) {
                    this.s.set(INK0, y, z, this.print("night"));
                    this.s.set(INK1, y, z, this.print("night"));
                }
            }
        }
        for (int[] h : new int[][]{{78, 180, 7}, {80, 194, 6}, {87, 187, 6}, {93, 179, 6}, {94, 195, 6}}) {
            for (int x = h[0] - h[2]; x <= h[0] + h[2]; x++) {
                for (int z = Math.max(171, h[1] - h[2]); z <= Math.min(201, h[1] + h[2]); z++) {
                    if (x > INK0 && x < INK1 && Math.hypot(x - h[0], z - h[1]) < h[2] - 1.2) {
                        this.s.set(x, UP - 1, z, 0);
                    }
                }
            }
        }
        // ---- the bridge
        Thing t = this.thing("bridge");
        for (int x = HOLE0 + 1; x < HOLE1; x++) {
            int rise = (int)Math.round(2.4 * Math.sin((x - HOLE0) / (double)(HOLE1 - HOLE0) * Math.PI));
            for (int z = 183; z <= 189; z++) {
                t.add(x, rise - 1, z, (x + z) % 5 == 0 ? "bark" : "orange");
                if (rise > 0) {
                    t.add(x, rise - 2, z, "bark");
                }
            }
            for (int z : new int[]{182, 190}) {
                t.add(x, rise, z, x % 3 == 0 ? "bark" : "red");
                if (x % 3 == 0) {
                    t.add(x, rise + 1, z, "bark");
                }
            }
        }
        t.done();
        // ---- a stair up the cliff
        t = this.thing("stairs");
        for (int k = 0; k < UP; k++) {
            for (int z = 183; z <= 189; z++) {
                t.add(CLIFF - UP + k, k, z, z == 183 || z == 189 ? "bark" : k % 2 == 0 ? "sky" : "sea");
            }
        }
        t.done();
        // ---- three lamps in the ink
        for (int i = 0; i < 3; i++) {
            int[] l = {INK0 + 4 + i * 10, i % 2 == 0 ? 191 : 181};
            t = this.thing("lamp" + i);
            for (int y = 0; y < 5; y++) {
                t.add(l[0], UP + y, l[1], "bark");
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    t.add(l[0] + dx, UP + 5, l[1] + dz, "lamp");
                    t.add(l[0] + dx, UP + 6, l[1] + dz, "red");
                }
            }
            t.done();
        }
        // ---- he who is best left as he is
        t = this.thing("wolf");
        String[] wolf = {"......kk..........", ".....kkkk.........", "...kkkwkkk........", ".rkkkkkkkk........", "..kkkkkkkkkkkkkkk.", "....kkkkkkkkkkkkkk", "....kkkkkkkkkkkk.k", "....kk.kk..kk.kk..", "....kk.kk..kk.kk..", "....k..k...k..k..."};
        for (int r = 0; r < wolf.length; r++) {
            for (int c = 0; c < wolf[r].length(); c++) {
                char k = wolf[r].charAt(c);
                if (k != '.') {
                    t.add(108, UP + wolf.length - 1 - r, 177 + c, k == 'k' ? "gray" : k == 'w' ? "gold" : "red");
                }
            }
        }
        t.done();
        // ---- clouds one can go up by, once they are something: the first lies on the page like a cushion, and each throws one up to the next
        for (int i = 0; i < CLOUDS.length; i++) {
            int[][] cl = CLOUDS;
            t = this.thing("cloud" + i);
            for (int x = -4; x <= 4; x++) {
                for (int z = -4; z <= 4; z++) {
                    double q = Math.hypot(x, z * 0.9);
                    if (q < 4.2) {
                        t.add(cl[i][0] + x, cl[i][1], cl[i][2] + z, PUFF + (q > 3.2 ? "rim" : "mid"));
                    }
                }
            }
            t.done();
        }
        // ---- and the sun
        t = this.thing("sun");
        for (int y = -11; y <= 11; y++) {
            for (int z = -11; z <= 11; z++) {
                double q = Math.hypot(y, z), turn = Math.abs(Math.IEEEremainder(Math.atan2(y, z), Math.PI / 6.0)) * q;
                if (q < 7.4 || q > 8.4 && q < 11.4 && turn < 1.0) {
                    t.add(SUN[0] + 6, SUN[1] + y, SUN[2] + z, q < 7.4 ? q > 5.6 ? "orange" : "sun" : "orange");
                }
            }
        }
        t.done();
        for (Thing one : this.things.values()) {
            for (int i = 0; i < one.spots.size(); i++) {
                int[] s = one.spots.get(i);
                this.s.set(s[0], s[1], s[2], this.m(one.line(i)));
            }
        }
        // the wax one takes along lies at the beginning, in its box
        this.s.box(8, 0, 193, 15, 0, 199, this.print("red"));
        this.s.box(9, 0, 194, 14, 0, 198, 0);
    }
}
