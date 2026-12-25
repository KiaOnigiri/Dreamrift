package com.windykindy49.dreamrift.bed.room;

/**
 * The doll's house in the corner by the window. From across the room it is a toy that comes up to the sill; whoever walks up to it finds that its
 * door is of their own height, and the stairs behind it, and the chairs: in the whole great room this one house is not too large. For the first
 * nights it is shut. From the fourth on its front stands open, swung to both sides on its hinges as the fronts of such houses are.
 */
public final class House extends Brush {
    public static final int X0 = 158, X1 = 191, Z0 = 3, Z1 = 21;
    /** The height one stands at on each floor, the attic last. Between a floor and the slab over it there are seven blocks. */
    public static final int[] FLOOR = {2, 10, 18, 26};
    /** The three rooms side by side: where each begins and ends; and the two rows, that at the back and that at the front. */
    static final int[][] SIDE = {{159, 168}, {171, 178}, {181, 190}}, ROW = {{4, 8}, {11, 20}};
    /** Where the front parts when it is opened: what lies west of it swings to the west. */
    private static final int PARTS = 21, WIDE = X1 - X0 + 1;

    /** The chair by the fire that the mistress of the house sits in; the table she sews at, and the chair before it; where the front door is. */
    public static final double[] ARMCHAIR = {187.5, 2.0, 14.62}, SEWING = {163.5, 10.0, 13.56}, DOOR = {175.0, 2.0, 22.5};

    /** Where in it something may lie that can be taken: x, y, z, and what (0 a cup, 1 a needle, 2 a scrap of cloth, 3 buttons, 4 thread or beads). */
    public static final int[][] FINDS = {{162, 3, 15, 0}, {163, 3, 15, 0}, {165, 3, 15, 0}, {161, 3, 16, 0}, {164, 3, 16, 0}, {162, 3, 4, 0}, {164, 3, 4, 0}, {167, 3, 7, 0}, {188, 3, 7, 4}, {189, 3, 7, 3}, {164, 11, 17, 1}, {164, 11, 18, 2}, {165, 11, 18, 1}, {166, 11, 17, 2},
        {162, 10, 6, 2}, {165, 10, 7, 2}, {167, 10, 6, 4}, {186, 10, 19, 4}, {184, 10, 6, 3}, {163, 18, 19, 4}, {166, 18, 12, 3}, {185, 19, 15, 1}, {183, 18, 19, 3}, {188, 18, 14, 3}, {164, 18, 6, 2}, {186, 18, 7, 2}, {188, 18, 6, 2}, {165, 26, 8, 3}, {176, 26, 8, 4}, {181, 26, 15, 2},
        {169, 26, 17, 1}, {186, 26, 12, 3}};

    House(Sheet s) {
        super(s);
    }

    // ------------------------------------------------------------------ as it is for the first nights
    void shut() {
        this.ground();
        int inside = this.m("bed_dark");
        this.s.box(X0, 2, Z0, X1, 25, Z1, this.paint("pink"));
        this.s.box(X0 + 1, 2, Z0 + 1, X1 - 1, 24, Z1 - 1, inside);
        this.belts();
        this.sides(false);
        for (int u = 0; u < WIDE; u++) {
            for (int y = 2; y <= 25; y++) {
                for (int d = 0; d <= 2; d++) {
                    int w = this.front(u, y, d, false, 's');
                    if (w >= 0) {
                        this.s.set(X0 + u, y, Z1 + d, w);
                    }
                }
            }
        }
        this.roof(false);
    }

    // ------------------------------------------------------------------ and from the fourth on
    void open() {
        // (whatever of the shut house, or of the one that stood here before, is in the way)
        this.s.box(X0 - 3, 1, Z0 - 2, X1 + 3, 47, Z1 + 5, 0);
        this.ground();
        this.s.box(X0, 2, Z0, X1, 25, Z1, this.paint("pink"));
        this.s.box(X0 + 1, 2, Z0 + 1, X1 - 1, 24, Z1, 0);
        this.belts();
        for (int u = 0; u < WIDE; u++) {
            for (int y = 2; y <= 25; y++) {
                boolean west = u < PARTS;
                int z = Z1 + 1 + (west ? u : WIDE - 1 - u);
                for (int d = -1; d <= 2; d++) {
                    int w = d < 0 ? this.back(u, y, west) : this.front(u, y, d, true, west ? 'w' : 'e');
                    if (w >= 0) {
                        this.s.set(west ? X0 - 2 - d : X1 + 2 + d, y, z, w);
                    }
                }
            }
        }
        this.within();
        this.sides(true);
        this.roof(true);
        this.attic();
    }

    /** The board it stands on, a lawn before it, a path, a step. */
    private void ground() {
        this.s.box(X0 - 1, 0, Z0, X1 + 1, 1, Z1 + 5, this.wood("pine", 'x'));
        for (int x = X0 - 1; x <= X1 + 1; x++) {
            for (int z = Z1 + 1; z <= Z1 + 5; z++) {
                boolean path = x > 172 && x < 177, bed = (z == Z1 + 1 || z == Z1 + 5) && !path;
                this.s.set(x, 1, z, path ? this.paint("light_gray") : this.plush(bed ? "green" : "lime"));
            }
        }
        this.s.box(173, 0, Z1 + 6, 176, 0, Z1 + 6, this.paint("light_gray"));
    }

    private void belts() {
        int trim = this.paint("white");
        for (int y : new int[]{9, 17, 25}) {
            this.s.box(X0, y, Z0, X0, y, Z1, trim);
            this.s.box(X1, y, Z0, X1, y, Z1, trim);
        }
        this.s.box(X0 - 1, 25, Z0 - 1, X0 - 1, 25, Z1, trim);
        this.s.box(X1 + 1, 25, Z0 - 1, X1 + 1, 25, Z1, trim);
        for (int[] c : new int[][]{{X0, Z0}, {X1, Z0}, {X0, Z1}, {X1, Z1}}) {
            this.s.box(c[0], 2, c[1], c[0], 24, c[1], trim);
        }
    }

    /** The windows in the two walls at its sides. */
    private void sides(boolean open) {
        int trim = this.paint("white"), pane = open ? this.m("bed_pane") : this.glow("window");
        for (int x : new int[]{X0, X1}) {
            for (int f = 0; f < 3; f++) {
                for (int z : new int[]{5, 13, 17}) {
                    if (x == X1 && z != 5 && f != 1) {
                        continue;                                            // (there the chimney goes up, and there her collection hangs)
                    }
                    int y = FLOOR[f] + 1;
                    this.s.box(x, y - 1, z - 1, x, y + 4, z + 2, trim);
                    this.s.box(x, y, z, x, y + 3, z + 1, pane);
                    this.s.box(x, y + 2, z, x, y + 2, z + 1, open ? pane : trim);
                    int out = x == X0 ? x - 1 : x + 1;
                    this.s.box(out, y - 1, z - 1, out, y - 1, z + 2, trim);
                }
            }
        }
    }

    /** The front, seen as a drawing: {@code u} blocks from its west edge, {@code d} blocks before the wall. -1 where there is nothing. {@code to}: which way it looks, for what is turned. */
    private int front(int u, int y, int d, boolean open, char to) {
        int trim = this.paint("white"), pane = open ? this.m("bed_pane") : this.glow("window");
        String face = to == 's' ? "south" : to == 'w' ? "west" : "east";
        boolean edge = u == 0 || u == WIDE - 1 || open && (u == PARTS || u == PARTS - 1);
        for (int f = 0; f < 3; f++) {
            int v = y - FLOOR[f];
            for (int w : new int[]{2, 7, 24, 29}) {
                int a = u - w;
                if (a < -1 || a > 3 || v < -1 || v > 5) {
                    continue;
                }
                if (d == 0) {
                    if (a >= 0 && a <= 2 && v >= 1 && v <= 4) {
                        return a == 1 || v == 3 ? trim : pane;
                    }
                    if (v >= 0) {
                        return trim;
                    }
                } else if (d == 1) {
                    if ((a == -1 || a == 3) && v >= 1 && v <= 4) {
                        return this.groove("green");
                    }
                    if (v == 0 && a >= -1 && a <= 3) {
                        return a >= 0 && a <= 2 ? this.m("bed_doll_flowers[facing=" + face + ",kind=" + Math.floorMod(w + a + f, 3) + "]") : -1;
                    }
                }
            }
        }
        // the door, of one's own height, with a light over it, and a little roof
        if (y <= 8 && u >= 14 && u <= 19) {
            if (d == 0) {
                if (u == 14 || u == 19) {
                    return y < 8 ? trim : this.paint("pink");
                }
                if (u >= 15 && u <= 18 && y <= 7) {
                    return u == 15 || u == 18 || y == 7 ? trim : y == 6 ? pane : this.groove("cyan");
                }
            }
            if (d >= 1 && y == 8) {
                return d == 2 && (u == 14 || u == 19) ? -1 : this.paint("purple");
            }
            if (d == 1 && (u == 14 || u == 19) && y < 8) {
                return trim;
            }
            if (d == 1 && u == 17 && y == 4) {
                return this.m("bed_doll_knob[facing=" + face + "]");
            }
        }
        // over it a window one could step out of, and a balcony no wider than a foot; and over that one more window
        if (u >= 14 && u <= 19 && y >= 10 && y <= 15) {
            if (d == 0) {
                return u == 14 || u == 19 || y == 15 || u == 16 && false ? trim : y == 13 ? trim : pane;
            }
            if (d == 1 && y == 10) {
                return this.m("bed_doll_rail[facing=" + face + "]");
            }
        }
        if (d == 1 && y == 9 && u >= 14 && u <= 19) {
            return trim;
        }
        if (u >= 14 && u <= 19 && y >= 18 && y <= 23) {
            if (d == 0) {
                return u == 14 || u == 19 || y == 23 || y == 18 || y == 21 ? trim : pane;
            }
            if (d == 1 && y == 18 && u > 14 && u < 19) {
                return this.m("bed_doll_flowers[facing=" + face + ",kind=" + u % 3 + "]");
            }
        }
        if (d == 0) {
            return edge || y == 9 || y == 17 || y == 25 ? trim : this.paint("pink");
        }
        return d == 1 && y == 25 ? trim : -1;
    }

    /** What is on the other side of the front: the paper of the rooms it shuts in. */
    private int back(int u, int y, boolean west) {
        int f = y < 9 ? 0 : y < 17 ? 1 : 2, v = y - FLOOR[f], x = X0 + u, trim = this.paint("white");
        int through = this.front(u, y, 0, true, west ? 'w' : 'e');
        if (y == 9 || y == 17 || y == 25 || u == 0 || u == WIDE - 1 || u == PARTS || u == PARTS - 1) {
            return trim;
        }
        if (through == this.m("bed_pane") || through == this.groove("cyan")) {
            return through;
        }
        if (through == trim) {
            return trim;
        }
        int side = x <= 169 ? 0 : x <= 179 ? 1 : 2;
        return this.paper(PRINT[f][1][side], v, west ? "east" : "west", false);
    }

    /** The papers of the rooms: by floor, by row, from west to east. */
    private static final String[][][] PRINT = {{{"tiles", "stripes", "lattice"}, {"damask", "stripes", "roses"}}, {{"lattice", "stripes", "tiles"}, {"sprigs", "stripes", "roses"}}, {{"sprigs", "stripes", "lattice"}, {"stars", "stripes", "damask"}}};
    private static final String[][][] UNDERFOOT = {{{"tiles", "parquet", "parquet"}, {"parquet", "tiles", "parquet"}}, {{"boards", "parquet", "tiles"}, {"boards", "parquet", "parquet"}}, {{"boards", "boards", "boards"}, {"boards", "boards", "parquet"}}};

    private int paper(String print, int up, String facing, boolean shell) {
        return this.m("bed_doll_paper[facing=" + facing + ",part=" + (up <= 0 ? "low" : up >= 6 ? "top" : "mid") + ",print=" + print + ",shell=" + shell + "]");
    }

    private int f(String name, String facing) {
        return this.m("bed_doll_" + name + "[facing=" + facing + "]");
    }

    /** The same for what burns: in the evening all of it does. */
    private int lit(String name, String facing) {
        return this.m("bed_doll_" + name + "[facing=" + facing + ",lit=true]");
    }

    // ------------------------------------------------------------------ its rooms
    private void within() {
        int trim = this.paint("white");
        for (int f = 0; f < 3; f++) {
            int y = FLOOR[f];
            // the slab under one's feet, whose other side is the ceiling of those below
            this.s.box(X0 + 1, y - 1, Z0 + 1, X1 - 1, y - 1, Z1, trim);
            // the walls between the rooms are two thick, and each side has its own paper
            this.s.box(169, y, Z0 + 1, 170, y + 6, Z1, trim);
            this.s.box(179, y, Z0 + 1, 180, y + 6, Z1, trim);
            this.s.box(X0 + 1, y, 9, X1 - 1, y + 6, 10, trim);
            for (int row = 0; row < 2; row++) {
                for (int side = 0; side < 3; side++) {
                    int x0 = SIDE[side][0], x1 = SIDE[side][1], z0 = ROW[row][0], z1 = ROW[row][1];
                    String print = PRINT[f][row][side];
                    this.s.box(x0, y - 1, z0, x1, y - 1, z1, this.m("bed_doll_floor[print=" + UNDERFOOT[f][row][side] + "]"));
                    for (int v = 0; v < 7; v++) {
                        this.s.box(x0 - 1, y + v, z0, x0 - 1, y + v, z1, this.paper(print, v, "east", side == 0));
                        this.s.box(x1 + 1, y + v, z0, x1 + 1, y + v, z1, this.paper(print, v, "west", side == 2));
                        this.s.box(x0, y + v, z0 - 1, x1, y + v, z0 - 1, this.paper(print, v, "south", row == 0));
                        if (row == 0) {
                            this.s.box(x0, y + v, z1 + 1, x1, y + v, z1 + 1, this.paper(print, v, "north", false));
                        }
                    }
                }
            }
            // ways through: from each front room into the hall and into the room behind it, and from those to the stairs
            this.way(169, y, 15, 170, 16, true);
            this.way(179, y, 15, 180, 16, true);
            this.way(169, y, 6, 170, 7, true);
            this.way(179, y, 6, 180, 7, true);
            this.way(163, y, 9, 164, 10, false);
            this.way(185, y, 9, 186, 10, false);
            this.s.box(172, y, 9, 177, y + 4, 10, this.groove("white"));
            this.s.box(172, y + 5, 9, 177, y + 5, 10, trim);
            this.s.box(173, y, 9, 176, y + 4, 10, 0);
        }
        this.s.box(X0 + 1, 25, Z0 + 1, X1 - 1, 25, Z1, trim);
        this.s.box(X0 + 1, 25, Z0 + 1, X1 - 1, 25, Z1 - 1, this.m("bed_doll_floor[print=boards]"));
        this.stairs();
        this.dining();
        this.kitchen();
        this.hall();
        this.parlour();
        this.library();
        this.sewing();
        this.store();
        this.landing();
        this.bedroom();
        this.bath();
        this.nursery();
        this.buttons();
        this.closets();
        this.lamps();
    }

    /** A doorway two wide and four high in a wall two thick, with a white frame. {@code along}: it is gone through from west to east. */
    private void way(int x0, int y, int z0, int x1, int z1, boolean along) {
        this.s.box(along ? x0 : x0 - 1, y, along ? z0 - 1 : z0, along ? x1 : x1 + 1, y + 3, along ? z1 + 1 : z1, this.groove("white"));
        this.s.box(along ? x0 : x0 - 1, y + 4, along ? z0 - 1 : z0, along ? x1 : x1 + 1, y + 4, along ? z1 + 1 : z1, this.paint("white"));
        this.s.box(x0, y, z0, x1, y + 3, z1, 0);
    }

    private void stairs() {
        for (int f = 0; f < 2; f++) {
            int y = FLOOR[f];
            this.s.box(174, y + 7, 4, 178, y + 7, 5, 0);
            for (int k = 0; k < 8; k++) {
                this.s.box(171 + k, y + k, 4, 171 + k, y + k, 5, this.f("step", "east"));
                if (f == 0 && k > 0) {
                    this.s.box(171 + k, y, 4, 171 + k, y + k - 1, 5, this.paint("white"));
                }
                if (k > 0 && k < 7 && f == 0) {
                    // the panelling under them
                    for (int v = 0; v < k; v++) {
                        this.s.set(171 + k, y + v, 5, this.groove(v == 0 ? "white" : "pink"));
                    }
                }
            }
            // a rail where one could fall down the well of them
            this.s.box(173, y + 8, 6, 176, y + 8, 6, this.f("rail", "north"));
        }
        // and a ladder to the attic
        this.s.box(171, FLOOR[2], 8, 171, 25, 8, this.f("ladder", "east"));
    }

    /** A carpet: nine pieces, of which the middle ones go on for as long as one likes. It is painted on the floor, so that a chair can stand on it. */
    private void rug(int x0, int y, int z0, int x1, int z1, String color) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                int a = x == x0 ? 0 : x == x1 ? 2 : 1, b = z == z0 ? 0 : z == z1 ? 2 : 1;
                this.s.set(x, y - 1, z, this.m("bed_doll_floor[print=" + color + "_" + (b * 3 + a) + "]"));
            }
        }
    }

    /** A table of as many pieces as it takes: it has a leg where it has a corner. */
    private void table(int x0, int y, int z0, int x1, int z1, boolean cloth) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                this.s.set(x, y, z, this.m("bed_doll_table[cloth=" + cloth + ",east=" + (x < x1) + ",north=" + (z > z0) + ",south=" + (z < z1) + ",west=" + (x > x0) + "]"));
            }
        }
    }

    private void two(int x, int y, int z, String name, String facing) {
        this.s.set(x, y, z, this.m("bed_doll_" + name + "[facing=" + facing + ",half=lower]"));
        this.s.set(x, y + 1, z, this.m("bed_doll_" + name + "[facing=" + facing + ",half=upper]"));
    }

    private void dining() {
        int y = 2;
        this.rug(160, y, 13, 167, 18, "green");
        this.table(161, y, 15, 166, 16, true);
        for (int x : new int[]{161, 163, 164, 166}) {
            this.s.set(x, y, 14, this.f("chair", "south"));
            this.s.set(x, y, 17, this.f("chair", "north"));
        }
        this.s.set(160, y, 15, this.f("chair", "east"));
        this.s.set(167, y, 16, this.f("chair", "west"));
        this.s.set(161, y + 1, 15, this.f("plates", "south"));
        this.s.set(163, y + 1, 16, this.f("plates", "north"));
        this.s.set(166, y + 1, 15, this.f("plates", "west"));
        this.s.set(164, y + 1, 15, this.f("roast", "south"));
        this.s.set(162, y + 1, 16, this.f("cake", "south"));
        this.s.set(165, y + 1, 16, this.f("teaset", "north"));
        this.two(166, y, 11, "dresser", "south");
        this.two(167, y, 11, "dresser", "south");
        this.s.set(160, y, 11, this.f("counter", "south"));
        this.s.set(161, y, 11, this.f("counter", "south"));
        this.s.set(160, y + 1, 11, this.f("plant", "south"));
        this.s.set(159, y + 2, 20, this.m("bed_doll_picture[facing=east,kind=1]"));
        this.s.set(168, y + 2, 13, this.m("bed_doll_picture[facing=west,kind=2]"));
        this.s.set(163, y + 5, 11, this.m("bed_doll_picture[facing=south,kind=3]"));
    }

    private void kitchen() {
        int y = 2;
        this.s.set(159, y, 4, this.f("counter", "south"));
        this.s.set(160, y, 4, this.f("counter", "south"));
        this.s.set(161, y, 4, this.lit("stove", "south"));
        this.s.set(162, y, 4, this.f("counter", "south"));
        this.s.set(163, y, 4, this.f("sink", "south"));
        this.s.set(164, y, 4, this.f("counter", "south"));
        this.s.set(165, y, 4, this.f("counter", "south"));
        this.s.set(160, y + 1, 4, this.f("teaset", "south"));
        this.s.set(165, y + 1, 4, this.f("plates", "south"));
        this.s.set(159, y + 2, 4, this.m("bed_doll_shelf[facing=south,kind=jars]"));
        this.s.set(160, y + 2, 4, this.m("bed_doll_shelf[facing=south,kind=plates]"));
        this.s.set(162, y + 2, 4, this.m("bed_doll_shelf[facing=south,kind=jars]"));
        this.s.set(164, y + 2, 4, this.m("bed_doll_shelf[facing=south,kind=plates]"));
        this.s.set(165, y + 2, 4, this.m("bed_doll_shelf[facing=south,kind=jars]"));
        this.two(167, y, 4, "dresser", "south");
        this.table(166, y, 7, 167, 7, false);
        this.s.set(166, y + 1, 7, this.f("cake", "west"));
        this.s.set(165, y, 7, this.f("chair", "east"));
    }

    private void hall() {
        int y = 2;
        this.rug(174, y, 11, 175, 20, "red");
        this.two(171, y, 12, "clock", "east");
        this.two(178, y, 12, "rack", "west");
        this.s.set(178, y, 19, this.f("counter", "west"));
        this.s.set(178, y + 1, 19, this.f("plant", "west"));
        this.s.set(171, y, 19, this.f("chair", "east"));
        this.s.set(171, y + 2, 13, this.m("bed_doll_picture[facing=east,kind=0]"));
        this.s.set(178, y + 2, 18, this.m("bed_doll_picture[facing=west,kind=2]"));
    }

    private void parlour() {
        int y = 2, trim = this.paint("white");
        this.rug(183, y, 13, 188, 18, "red");
        // the fire is of paper, as fires in such houses are; it is a little warm all the same
        this.s.box(190, y, 15, 190, y + 1, 18, trim);
        this.s.box(190, y, 16, 190, y, 17, this.lit("hearth", "west"));
        this.s.box(190, y + 1, 16, 190, y + 1, 17, this.groove("white"));
        this.s.set(190, y + 2, 15, this.lit("candles", "west"));
        this.s.set(190, y + 2, 18, this.f("plant", "west"));
        this.s.set(190, y + 3, 16, this.m("bed_doll_picture[facing=west,kind=0]"));
        this.s.set(187, y, 14, this.f("armchair", "south"));
        this.s.set(188, y, 14, this.f("stand", "south"));
        this.s.set(188, y + 1, 14, this.f("teaset", "south"));
        this.s.set(181, y, 13, this.m("bed_doll_sofa[facing=east,side=right]"));
        this.s.set(181, y, 14, this.m("bed_doll_sofa[facing=east,side=left]"));
        this.s.set(182, y, 11, this.m("bed_doll_piano[facing=south,side=right]"));
        this.s.set(183, y, 11, this.m("bed_doll_piano[facing=south,side=left]"));
        this.s.set(182, y + 1, 11, this.lit("candles", "south"));
        this.s.set(188, y, 11, this.f("bookcase", "south"));
        this.s.set(189, y, 11, this.f("bookcase", "south"));
        this.s.set(188, y + 1, 11, this.f("bookcase", "south"));
        this.s.set(189, y + 1, 11, this.f("bookcase", "south"));
        this.s.set(188, y + 2, 11, this.f("plant", "south"));
        this.s.set(181, y, 19, this.f("stand", "east"));
        this.s.set(181, y + 1, 19, this.f("plant", "east"));
        this.s.set(181, y + 2, 13, this.m("bed_doll_picture[facing=east,kind=1]"));
    }

    private void library() {
        int y = 2;
        for (int x = 181; x <= 190; x++) {
            for (int v = 0; v < 3; v++) {
                if (x != 184 && x != 187) {
                    this.s.set(x, y + v, 4, this.f("bookcase", "south"));
                }
            }
        }
        this.s.set(184, y, 4, this.f("counter", "south"));
        this.s.set(184, y + 1, 4, this.f("plant", "south"));
        this.s.set(184, y + 2, 4, this.m("bed_doll_picture[facing=south,kind=3]"));
        this.s.set(187, y, 4, this.f("counter", "south"));
        this.s.set(187, y + 1, 4, this.lit("candles", "south"));
        this.s.set(187, y + 2, 4, this.m("bed_doll_picture[facing=south,kind=2]"));
        this.table(188, y, 7, 189, 7, false);
        this.s.set(190, y, 7, this.f("chair", "west"));
        this.s.set(182, y, 8, this.f("armchair", "north"));
    }

    private void sewing() {
        int y = 10;
        this.rug(161, y, 12, 166, 18, "blue");
        this.s.set(163, y, 14, this.f("sewing", "north"));
        this.s.set(163, y, 13, this.f("chair", "south"));
        this.table(164, y, 17, 166, 18, false);
        this.s.set(165, y + 1, 17, this.f("cutting", "south"));
        this.s.set(166, y + 1, 18, this.f("pins", "south"));
        this.two(167, y, 12, "form", "south");
        this.two(160, y, 19, "form", "east");
        this.two(160, y, 11, "mirror", "south");
        this.s.set(159, y, 13, this.f("rolls", "east"));
        this.s.set(159, y, 14, this.f("rolls", "east"));
        this.s.set(159, y + 1, 13, this.f("rolls", "east"));
        this.s.set(159, y + 1, 14, this.f("rolls", "east"));
        this.s.set(166, y, 11, this.f("rolls", "south"));
        this.s.set(166, y + 1, 11, this.f("rolls", "south"));
        this.s.set(168, y + 2, 18, this.m("bed_doll_shelf[facing=west,kind=spools]"));
        this.s.set(168, y + 2, 19, this.m("bed_doll_shelf[facing=west,kind=spools]"));
        this.s.set(161, y + 2, 11, this.m("bed_doll_shelf[facing=south,kind=spools]"));
    }

    private void store() {
        int y = 10;
        for (int x = 159; x <= 166; x++) {
            this.s.set(x, y, 4, this.f("rolls", "south"));
            this.s.set(x, y + 1, 4, this.f("rolls", "south"));
            if (x % 3 != 0) {
                this.s.set(x, y + 2, 4, this.f("hatbox", "south"));
            }
        }
        this.s.set(168, y, 4, this.f("trunk", "south"));
        this.s.set(159, y, 8, this.f("trunk", "east"));
        this.s.set(160, y, 8, this.f("hatbox", "north"));
    }

    private void landing() {
        for (int f = 1; f < 3; f++) {
            int y = FLOOR[f];
            this.s.box(171, y, 20, 178, y, 20, this.f("rail", "south"));
            this.rug(173, y, 12, 176, 18, f == 1 ? "red" : "blue");
            this.s.set(171, y, 12, this.f("counter", "east"));
            this.s.set(171, y + 1, 12, f == 1 ? this.f("plant", "east") : this.lit("candles", "east"));
            this.s.set(178, y, 19, this.f("chair", "west"));
            this.s.set(178, y + 2, 12, this.m("bed_doll_picture[facing=west,kind=" + (f == 1 ? 0 : 3) + "]"));
            this.s.set(171, y + 2, 18, this.m("bed_doll_picture[facing=east,kind=" + (f == 1 ? 3 : 1) + "]"));
        }
    }

    private void bedroom() {
        int y = 10;
        this.rug(183, y, 13, 187, 18, "blue");
        // a bed with a roof over it, its head to the east
        for (int z = 14; z <= 15; z++) {
            String side = z == 14 ? "left" : "right";
            for (int k = 0; k < 3; k++) {
                this.s.set(190 - k, y, z, this.m("bed_doll_bed[facing=west,part=" + (k == 0 ? "head" : k == 1 ? "mid" : "foot") + ",side=" + side + "]"));
            }
        }
        for (int[] p : new int[][]{{190, 13}, {190, 16}, {188, 13}, {188, 16}}) {
            this.s.box(p[0], y, p[1], p[0], y + 2, p[1], this.m("bed_doll_post"));
        }
        this.s.box(188, y + 3, 13, 190, y + 3, 16, this.cloth("pink"));
        this.s.set(190, y, 18, this.f("stand", "west"));
        this.s.set(190, y + 1, 18, this.lit("candles", "west"));
        this.two(182, y, 11, "vanity", "south");
        this.s.set(182, y, 12, this.f("stool", "north"));
        this.two(188, y, 11, "press", "south");
        this.two(189, y, 11, "press", "south");
        this.s.set(181, y, 18, this.f("armchair", "east"));
        this.s.set(181, y, 19, this.f("trunk", "east"));
        this.s.set(181, y + 2, 13, this.m("bed_doll_picture[facing=east,kind=3]"));
    }

    private void bath() {
        int y = 10;
        this.s.set(189, y, 4, this.m("bed_doll_tub[facing=west,part=foot]"));
        this.s.set(190, y, 4, this.m("bed_doll_tub[facing=west,part=head]"));
        this.s.set(182, y, 4, this.f("sink", "south"));
        this.two(184, y, 4, "vanity", "south");
        this.s.set(186, y, 4, this.f("counter", "south"));
        this.s.set(186, y + 1, 4, this.f("plant", "south"));
        this.rug(187, y, 6, 189, 8, "blue");
        this.s.set(182, y + 2, 4, this.m("bed_doll_shelf[facing=south,kind=jars]"));
    }

    private void nursery() {
        int y = 18;
        this.rug(161, y, 13, 166, 18, "blue");
        this.s.set(164, y, 14, this.f("cradle", "south"));
        this.s.set(167, y, 11, this.f("counter", "south"));
        // in the doll's house there is a doll's house
        this.s.set(167, y + 1, 11, this.lit("tiny", "south"));
        this.s.set(160, y, 11, this.f("trunk", "south"));
        this.s.set(161, y, 11, this.f("bookcase", "south"));
        this.s.set(161, y + 1, 11, this.f("hatbox", "south"));
        this.s.set(159, y, 17, this.f("chair", "east"));
        this.s.set(162, y, 17, this.f("blocks", "south"));
        this.s.set(165, y, 18, this.f("blocks", "west"));
        this.s.set(159, y + 2, 14, this.m("bed_doll_picture[facing=east,kind=1]"));
        this.s.set(168, y + 2, 19, this.m("bed_doll_picture[facing=west,kind=3]"));
    }

    /** Here she keeps whatever is round and has holes in it, and has tried every one before the glass. None of it is black. */
    private void buttons() {
        int y = 18;
        this.rug(183, y, 13, 188, 18, "green");
        for (int z = 13; z <= 19; z++) {
            for (int v = 1; v <= 4; v++) {
                if ((z + v) % 5 != 0) {
                    this.s.set(190, y + v, z, this.f("buttons", "west"));
                }
            }
        }
        for (int x = 181; x <= 190; x++) {
            for (int v = 1; v <= 4; v++) {
                if ((x < 184 || x > 187) && (x * 3 + v) % 7 != 0) {
                    this.s.set(x, y + v, 11, this.f("buttons", "south"));
                }
            }
        }
        this.table(185, y, 15, 187, 15, false);
        this.s.set(186, y + 1, 15, this.f("glass", "north"));
        this.s.set(187, y + 1, 15, this.f("pins", "north"));
        this.s.set(186, y, 14, this.f("chair", "south"));
        this.two(182, y, 13, "mirror", "east");
        this.s.set(181, y + 2, 17, this.m("bed_doll_picture[facing=east,kind=0]"));
        this.s.set(181, y, 19, this.f("trunk", "east"));
    }

    private void closets() {
        int y = 18;
        for (int x = 159; x <= 168; x += 2) {
            this.s.set(x, y, 4, this.f("trunk", "south"));
            this.s.set(x + 1, y, 4, this.f("hatbox", "south"));
        }
        this.s.set(160, y + 1, 4, this.f("hatbox", "south"));
        this.two(159, y, 7, "form", "east");
        for (int x = 182; x <= 190; x++) {
            this.s.set(x, y, 4, this.f("rolls", "south"));
            this.s.set(x, y + 1, 4, this.f("rolls", "south"));
        }
        this.two(190, y, 8, "form", "north");
    }

    /** What gives light in the house: a lamp that hangs in each front room, candles in the rooms behind. They go out with the light of the door. */
    private void lamps() {
        for (int f = 0; f < 3; f++) {
            int y = FLOOR[f] + 6;
            for (int[] p : new int[][]{{163, 15}, {174, 15}, {186, 16}}) {
                this.s.set(p[0], y, p[1], this.m("bed_doll_lamp[lit=true]"));
            }
            for (int[] p : new int[][]{{166, 4}, {185, 4}, {171, 7}}) {
                if (p[0] != 171 || f < 2) {
                    this.s.set(p[0], FLOOR[f] + 3, p[1], this.m("bed_doll_sconce[facing=" + (p[0] == 171 ? "east" : "south") + ",lit=true]"));
                }
            }
            // and two by the way into the next room, of each room in front
            for (int x : new int[]{161, 167, 183, 188}) {
                if (this.s.get(x, FLOOR[f] + 3, 11) == 0) {
                    this.s.set(x, FLOOR[f] + 3, 11, this.m("bed_doll_sconce[facing=south,lit=true]"));
                }
            }
        }
    }

    private void attic() {
        int y = 26;
        for (int[] t : new int[][]{{162, 6, 0}, {163, 6, 1}, {166, 5, 0}, {183, 5, 0}, {185, 5, 1}, {187, 7, 0}, {165, 16, 1}, {184, 17, 0}}) {
            this.s.set(t[0], y, t[1], this.f(t[2] == 0 ? "trunk" : "hatbox", "south"));
        }
        this.s.set(162, y + 1, 6, this.f("hatbox", "south"));
        this.two(168, y, 7, "form", "south");
        this.two(180, y, 6, "mirror", "south");
        this.two(182, y, 12, "form", "west");
        this.s.set(178, y, 14, this.f("chair", "north"));
        this.s.set(171, y, 13, this.f("cradle", "south"));
        this.s.set(171, y, 8, this.f("ladder", "east"));
        this.s.set(171, 25, 8, this.f("ladder", "east"));
        this.s.box(172, y, 7, 172, y, 9, this.f("rail", "west"));
        this.s.set(175, y, 18, this.m("bed_doll_tiny[facing=south,lit=false]"));
    }

    private void roof(boolean open) {
        int wall = this.paint("pink"), trim = this.paint("white"), roof = this.paint("purple"), inside = open ? 0 : this.m("bed_dark"), lit = open ? this.m("bed_pane") : this.glow("window");
        for (int k = 0; k <= 11; k++) {
            int y = 26 + k;
            this.s.box(X0 - 2 + k, y, Z0 - 1, X1 + 2 - k, y, Z1 + 1, k == 11 ? trim : wall);
            this.s.box(X0 - 2 + k, y, Z0 - 2, X0 - 1 + k, y, Z1 + 2, roof);
            this.s.box(X1 + 1 - k, y, Z0 - 2, X1 + 2 - k, y, Z1 + 2, roof);
            if (k < 10) {
                this.s.box(X0 + k, y, Z0, X1 - k, y, Z1, inside);
            }
            this.s.box(X0 - 2 + k, y, Z1 + 2, X0 - 1 + k, y, Z1 + 2, trim);
            this.s.box(X1 + 1 - k, y, Z1 + 2, X1 + 2 - k, y, Z1 + 2, trim);
        }
        this.s.box(X0 + 9, 37, Z0 - 2, X1 - 9, 37, Z1 + 2, roof);
        this.s.form(170, 27, Z1 + 1, 179, 34, Z1 + 1, (x, y, z) -> {
            double a = x - 174.5, b = y - 30.5, q = a * a + b * b;
            return q < 6.4 ? Math.abs(a) < 0.6 && open ? lit : lit : q < 13.0 ? trim : -1;
        });
        this.s.box(X1 - 8, 29, Z0 + 5, X1 - 5, 42, Z0 + 8, this.paint("red"));
        this.s.box(X1 - 9, 43, Z0 + 4, X1 - 4, 43, Z0 + 9, trim);
    }
}
