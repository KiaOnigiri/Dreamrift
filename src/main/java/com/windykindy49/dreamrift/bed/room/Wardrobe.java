package com.windykindy49.dreamrift.bed.room;

/**
 * The wardrobe, and the wood of coats there is in it. From the fifth night on its doors stand open. Behind the first coats there are others, and behind
 * those others again; and the wall of the room, by which the wardrobe stands, is nowhere to be come to: it is far larger within than it is without. On the
 * floor the camphor lies like snow. The wood ends in a wall of boards, and behind that somebody else's room begins.
 */
public final class Wardrobe extends Brush {
    /** Where the black button hangs once the doors stand open: x, y, z, and which way it looks (as the game counts the sides). */
    public static final int[] BUTTON = {174, 19, 76, 4};
    /** The wood: its two corners, and the height one stands at in it. */
    public static final int X0 = 200, X1 = 263, Z0 = 43, Z1 = 130, FLOOR = 7, TOP = 41;
    /** The glade with the street lamp; the nest of whoever scratches there, and the other places it hides in; and the hat shelf up in the branches. */
    public static final int[] LAMP = {226, 7, 88}, NEST = {253, 7, 116}, SHELF = {244, 32, 60};
    public static final int[][] HIDES = {{253, 8, 116}, {204, 7, 121}, {256, 7, 101}, {213, 7, 58}};
    /** Where something may lie in it: x, y, z, and what (0 fur, 1 silk, 2 a hook, 3 a seed, 4 lavender, 5 the stub of a candle). */
    public static final int[][] FINDS = {{193, 7, 71, 2}, {190, 7, 101, 0}, {186, 7, 86, 3}, {206, 7, 70, 0}, {212, 7, 95, 1}, {219, 7, 61, 2}, {224, 7, 84, 5}, {229, 7, 92, 3}, {233, 7, 74, 0}, {238, 7, 101, 1}, {221, 7, 112, 4}, {246, 7, 90, 2}, {231, 7, 56, 3},
        {258, 7, 72, 1}, {256, 7, 104, 0}, {209, 7, 108, 3}, {214, 7, 80, 4}, {245, 33, 60, 1}, {247, 33, 63, 2}, {243, 33, 64, 3}, {244, 7, 112, 3}, {234, 7, 122, 0}, {203, 7, 86, 5}, {260, 7, 87, 3}, {227, 7, 50, 1}};

    Wardrobe(Sheet s) {
        super(s);
    }

    // ------------------------------------------------------------------ the wardrobe as it stands in the room, its doors open
    void open() {
        int side = this.paint("light_blue"), trim = this.paint("white"), board = this.wood("walnut", 'z');
        int x0 = 171, z0 = 62, z1 = 111;
        this.s.box(x0 - 2, 7, z0 + 2, 199, 96, z1 - 2, 0);
        this.s.box(x0, 7, z0 + 1, 199, 96, z0 + 1, this.wood("walnut", 'x'));
        this.s.box(x0, 7, z1 - 1, 199, 96, z1 - 1, this.wood("walnut", 'x'));
        this.s.box(x0, 6, z0 + 1, 203, 6, z1 - 1, board);
        this.s.box(x0, 96, z0 + 1, 199, 96, z1 - 1, this.wood("walnut", 'x'));
        // its back is there above; below, where the coats hang down, it is not
        this.s.box(199, 42, z0 + 2, 199, 96, z1 - 2, board);
        this.s.box(199, 7, z0 + 2, 199, 41, z0 + 4, board);
        this.s.box(199, 7, z1 - 4, 199, 41, z1 - 2, board);
        this.s.box(200, 7, z0 + 5, 203, 41, z1 - 5, 0);
        // the two leaves of the door, swung out into the room
        for (int leaf = 0; leaf < 2; leaf++) {
            int in = leaf == 0 ? z0 + 1 : z1 - 1, out = leaf == 0 ? z0 : z1;
            this.s.box(148, 8, in, 169, 96, in, side);
            this.s.box(148, 8, out, 169, 96, out, trim);
            for (int[] y : new int[][]{{12, 44}, {50, 92}}) {
                this.s.box(151, y[0] + 1, out, 166, y[1] - 1, out, 0);
                this.s.box(151, y[0] + 1, in, 166, y[1] - 1, in, this.groove("light_blue"));
            }
            this.s.ball(150.5, 48.0, leaf == 0 ? out - 0.5 : out + 1.5, 1.4, 1.4, 1.4, this.metal("brass"));
        }
        // on the inside of the one a glass, of the other the belts and the ties
        this.s.box(152, 14, z0 + 2, 165, 60, z0 + 2, this.paint("white"));
        for (int x = 153; x <= 164; x++) {
            for (int y = 15; y <= 59; y++) {
                this.s.set(x, y, z0 + 2, this.m("bed_looking_glass[glint=" + (Math.floorMod(x - y, 23) < 2 || Math.floorMod(x - y, 23) == 4) + "]"));
            }
        }
        this.s.box(150, 70, z1 - 2, 167, 70, z1 - 2, this.metal("brass"));
        String[] ties = {"red", "blue", "green", "purple", "orange"};
        for (int k = 0; k < 5; k++) {
            int x = 151 + k * 3 + k / 2, low = 30 + k * 7 % 11;
            for (int y = low; y <= 70; y++) {
                boolean stripe = Math.floorMod(y + k, 6) < 2;
                this.s.box(x, y, z1 - 2, x + (y < low + 14 ? 2 : 1), y, z1 - 2, this.cloth(stripe ? "yellow" : ties[k]));
            }
        }
        // the rail with what is hung on it, from north to south
        this.s.rod(185, 88, z0 + 2, 185, 88, z1 - 2, 1.0, this.wood("honey", 'z'));
        this.coat(185, 70, true, 22, 85, 9.6, "brown", "brown", 1);
        this.coat(185, 79, true, 27, 85, 9.0, "blue", "blue", 2);
        this.gown(185, 88, true, 12, 85, "pink", "white", 3);
        this.coat(185, 97, true, 19, 85, 9.6, "red", "brown", 4);
        this.coat(185, 105, true, 25, 85, 9.0, "gray", "gray", 5);
        // the sleeve that was caught in the door hangs free now, and the button on it
        this.s.rod(175.5, 60, 75.5, 176.5, 16, 76.5, 1.7, this.cloth("brown"));
        this.s.box(175, 16, 75, 177, 18, 77, this.cloth("brown"));
        // a long scarf has slid out over the sill, down to the floor: by it one gets in
        for (int k = 0; k < 9; k++) {
            int x = 162 + k, y = k - 1;
            int wool = this.knit(k % 4 < 2 ? "yellow" : "purple");
            for (int z = 84; z <= 91; z++) {
                if (y >= 0) {
                    this.s.box(x, Math.max(0, y - 1), z, x, Math.min(6, y), z, wool);
                }
            }
        }
        for (int z = 84; z <= 91; z++) {
            this.s.set(161, 0, z, this.m("bed_fringe[flip=false]"));
            this.s.box(171, 7, z, 173 + z % 3, 7, z, 0);
        }
        this.shoe(178, 7, 66, "black");
        this.shoe(190, 7, 92, "brown");
        this.camphor(200, 7, 100, 2.4);
    }

    // ------------------------------------------------------------------ the wood
    void wood() {
        int dark = this.m("bed_dark"), board = this.wood("walnut", 'z');
        this.s.box(X0, 4, Z0 - 2, X1 + 3, TOP + 2, Z1 + 2, dark);
        this.s.box(X0, FLOOR, Z0, X1, TOP, Z1, 0);
        this.s.box(X0, FLOOR - 1, Z0, X1, FLOOR - 1, Z1, board);
        this.s.box(X0, FLOOR, Z0 - 1, X1, TOP, Z0 - 1, this.wood("walnut", 'x'));
        this.s.box(X0, FLOOR, Z1 + 1, X1, TOP, Z1 + 1, this.wood("walnut", 'x'));
        // the wall to the west is the back of the room's own wall; between the two stands the wardrobe
        this.s.box(X0, FLOOR, Z0, X0, TOP, 66, board);
        this.s.box(X0, FLOOR, 107, X0, TOP, Z1, board);
        this.snow();
        // what hangs there, on rails that cannot be seen from below. First the far rows, then those by the way
        String[] of = {"brown", "blue", "gray", "red", "green", "black", "purple", "cyan"}, fur = {"brown", "gray", "white", "black"};
        int k = 0;
        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 5; col++) {
                double cx = 208 + col * 12.5 + (chance(row, col, 0, 171) - 0.5) * 5.0 + (row % 2) * 5.0, cz = 49 + row * 12.6 + (chance(row, col, 1, 171) - 0.5) * 4.0;
                k++;
                if (Math.hypot(cx - LAMP[0], cz - LAMP[2]) < 13.0 || Math.hypot(cx - NEST[0], cz - NEST[2]) < 9.0 || Math.hypot(cx - SHELF[0], cz - SHELF[2]) < 10.0 || cx > X1 - 7 && cz > 76 && cz < 99 || cx < 210 && cz > 82 && cz < 93) {
                    continue;
                }
                boolean along = chance(row, col, 2, 171) > 0.5;
                int hem = 10 + (int)(chance(row, col, 3, 171) * 6.0), kind = (int)(chance(row, col, 4, 171) * 10.0);
                String c = of[(int)(chance(row, col, 5, 171) * of.length)];
                if (kind < 5) {
                    this.coat(cx, cz, along, hem, TOP, 7.6 + chance(row, col, 6, 171) * 1.6, c, chance(row, col, 7, 171) > 0.6 ? "white" : c, k);
                } else if (kind < 7) {
                    this.furred(cx, cz, along, hem - 1, TOP, 8.4, fur[(int)(chance(row, col, 7, 171) * fur.length)]);
                } else if (kind < 9) {
                    this.gown(cx, cz, along, 8, TOP, new String[]{"pink", "purple", "light_blue", "yellow"}[(int)(chance(row, col, 7, 171) * 4.0)], "white", k);
                } else {
                    this.umbrella(cx, cz, c);
                }
            }
        }
        // and the last wall, against which the coats of the last row lie: boards that run upward, with light in the cracks of them
        this.s.box(X1 + 1, FLOOR, Z0, X1 + 1, TOP, Z1, this.wood("walnut", 'y'));
        for (int y = FLOOR; y < FLOOR + 16; y++) {
            this.s.set(X1 + 1, y, 81, this.glow("corridor"));
            this.s.set(X1 + 1, y, 94, this.glow("corridor"));
        }
        this.s.box(X1 + 1, FLOOR + 16, 81, X1 + 1, FLOOR + 16, 94, this.glow("corridor"));
        this.s.box(X1 + 1, FLOOR, 82, X1 + 1, FLOOR + 15, 93, this.wood("cherry", 'y'));
        this.s.ball(X1 + 0.5, 14.5, 91.5, 1.3, 1.3, 1.3, this.metal("brass"));
        // the glade: a street lamp, of a town nobody remembers
        this.s.box(LAMP[0], FLOOR, LAMP[2], LAMP[0], FLOOR + 5, LAMP[2], this.m("bed_pin"));
        this.s.set(LAMP[0], FLOOR + 6, LAMP[2], this.m("bed_street_lamp"));
        this.s.box(LAMP[0] - 1, FLOOR - 1, LAMP[2] - 1, LAMP[0] + 1, FLOOR - 1, LAMP[2] + 1, this.metal("brass"));
        for (double[] b : new double[][]{{219, 80, 2.2}, {236, 95, 3.1}, {232, 79, 1.7}, {205, 62, 2.6}, {243, 108, 2.4}, {258, 62, 3.0}, {222, 121, 2.8}, {247, 73, 1.8}, {213, 101, 1.9}, {259, 101, 2.2}}) {
            this.camphor(b[0], FLOOR, b[1], b[2]);
        }
        this.shoe(206, FLOOR, 112, "red");
        this.shoe(226, FLOOR, 102, "black");
        this.nest();
        this.shelf();
    }

    /** Where the doors in the last wall are, by the middle of each from north to south: that behind which another child sleeps, three for friends, and one that leads whoever is a guest here home. */
    public static final double[] DOORS = {88.0, 73.0, 62.5, 52.0, 101.0};

    /** Once all seven nights are over: before the last wall what hung there has been pushed aside, and its door is no longer only boards. */
    void back() {
        for (int x = 252; x <= X1; x++) {
            for (int z = 46; z <= 106; z++) {
                for (int y = FLOOR; y <= 36; y++) {
                    if (x > 254 || y < 24) {
                        this.s.set(x, y, z, 0);
                    }
                }
                double lies = chance(x / 5, z / 5, 0, 182) * 0.5 + chance(x / 2, z / 2, 1, 182) * 0.3 + chance(x, z, 2, 182) * 0.2;
                boolean way = x > X1 - 9 && Math.abs(z - 80) < 32 || Math.abs(z - 88) < 3;
                if (!way || lies > 0.62) {
                    this.s.set(x, FLOOR, z, this.m("bed_camphor_snow[deep=" + (way ? 1 : lies > 0.6 ? 3 : lies > 0.35 ? 2 : 1) + "]"));
                }
            }
        }
        // the door itself is hung in its frame by whoever sees to such things; behind it is the dark of somebody else's coats
        this.s.box(X1 + 1, FLOOR, 82, X1 + 1, FLOOR + 15, 93, 0);
        this.s.box(X1 + 2, FLOOR, 81, X1 + 2, FLOOR + 16, 94, this.m("bed_dark"));
    }

    /** Camphor over the boards: little by the way in, and the farther from it the deeper. */
    private void snow() {
        int whole = this.m("bed_camphor");
        int[] thin = {this.m("bed_camphor_snow[deep=1]"), this.m("bed_camphor_snow[deep=2]"), this.m("bed_camphor_snow[deep=3]")};
        for (int x = X0 + 1; x <= X1; x++) {
            for (int z = Z0; z <= Z1; z++) {
                double lies = chance(x / 5, z / 5, 0, 181) * 0.45 + chance(x / 2, z / 2, 1, 181) * 0.25 + chance(x, z, 2, 181) * 0.12 + Math.min(1.0, (x - X0) / 30.0) * 0.62 - 0.52;
                double way = Math.abs(z - 87.5 - Math.sin(x * 0.14) * 4.0);
                if (way < 1.8) {
                    lies -= 0.25;
                }
                if (lies > 0.62) {
                    this.s.set(x, FLOOR - 1, z, whole);
                }
                if (lies > 0.0 && this.s.get(x, FLOOR, z) == 0) {
                    this.s.set(x, FLOOR, z, thin[lies > 0.55 ? 2 : lies > 0.25 ? 1 : 0]);
                }
            }
        }
    }

    /** A ball of camphor, as large as a boulder. It shines a very little by itself. */
    private void camphor(double x, int y, double z, double r) {
        this.s.ball(x + 0.5, y + r * 0.82, z + 0.5, r, r, r, this.m("bed_camphor"));
    }

    /** What a coat is like: hollow, so that whoever goes in under its hem stands in it as in a tent. {@code along}: its shoulders lie from west to east. */
    private void coat(double cx, double cz, boolean along, int hem, int top, double a, String color, String trim, int seed) {
        int cloth = this.cloth(color), edge = this.cloth(trim), gone = 0, line = this.m("bed_dark");
        String[] stud = {"brass", "steel", "copper"};
        int button = this.metal(stud[seed % 3]);
        double b = 3.1;
        this.hung(cx, cz, along, hem, top, a, b, 0.12, 0.45, seed, (u, v, y, t, front) -> front && Math.abs(u) < 0.6 ? line : y < hem + 2 ? edge : cloth);
        // its two halves meet in front, with a row of buttons beside the edge
        for (int y = hem + 5; y < top; y += 7) {
            this.spot(cx, cz, along, 2.0, this.front(b, y, hem, top) + 0.6, y, button);
        }
        for (int s = -1; s <= 1; s += 2) {
            this.sleeve(cx, cz, along, s * (a + 1.2), hem + 9 + Math.floorMod(seed * 5 + s, 6), top, cloth, edge, button);
        }
        if (seed % 3 == 0 && top - hem > 20) {
            // a belt, whose end hangs down
            int y = hem + 17;
            this.hung(cx, cz, along, y, y + 1, a + 0.7, b + 0.7, 0.10, 0.2, seed, (u, v, yy, t, front) -> this.cloth("black"));
            this.spot(cx, cz, along, 0.0, this.front(b, y, hem, top) + 1.0, y, this.metal("brass"));
        }
        if (gone != 0) {
            throw new IllegalStateException();
        }
    }

    private void furred(double cx, double cz, boolean along, int hem, int top, double a, String color) {
        int pelt = this.plush(color), dark = this.plush(color.equals("white") ? "light_gray" : color.equals("black") ? "gray" : "black");
        this.hung(cx, cz, along, hem, top, a, 3.9, 0.10, 0.35, 7, (u, v, y, t, front) -> chance((int)Math.floor(u / 3.0), y / 4, (int)Math.floor(v / 3.0), 191) > 0.82 ? dark : pelt);
        for (int s = -1; s <= 1; s += 2) {
            this.sleeve(cx, cz, along, s * (a + 1.6), hem + 10, top, pelt, dark, pelt);
        }
    }

    /** A gown, wide as a bell where it nearly comes to the floor. */
    private void gown(double cx, double cz, boolean along, int hem, int top, String color, String lace, int seed) {
        int silk = this.cloth(color), edge = this.cloth(lace);
        double waist = Math.min(top, hem + 34);
        this.s.form((int)Math.floor(cx - 11), hem, (int)Math.floor(cz - 11), (int)Math.ceil(cx + 11), top, (int)Math.ceil(cz + 11), (x, y, z) -> {
            double t = Math.max(0.0, Math.min(1.0, (y - hem) / (waist - hem))), dx = x + 0.5 - cx, dz = z + 0.5 - cz, u = along ? dx : dz, v = along ? dz : dx, turn = Math.atan2(v, u);
            double r = 8.2 - 5.4 * Math.pow(t, 0.75) + Math.sin(turn * 9.0 + seed) * 0.55 * (1.0 - t), q = Math.hypot(u, v * 1.35);
            return q > r || q < r - 1.3 ? -1 : y < hem + 2 || y == hem + 4 ? edge : silk;
        });
    }

    /** One that is shut, and hangs by its crook with its point down. */
    private void umbrella(double cx, double cz, String color) {
        int cloth = this.cloth(color.equals("brown") ? "black" : color), rib = this.metal("steel");
        this.s.form((int)Math.floor(cx - 4), 8, (int)Math.floor(cz - 4), (int)Math.ceil(cx + 4), TOP, (int)Math.ceil(cz + 4), (x, y, z) -> {
            double dx = x + 0.5 - cx, dz = z + 0.5 - cz, q = Math.hypot(dx, dz), t = (y - 8) / 30.0, r = 0.5 + 2.4 * Math.sin(Math.min(1.0, t) * Math.PI * 0.55), fold = Math.sin(Math.atan2(dz, dx) * 4.0 + y * 0.18);
            return y < 11 ? q < 0.75 ? rib : -1 : q < r + fold * 0.45 ? cloth : -1;
        });
    }

    private interface Weave {
        int at(double u, double v, int y, double t, boolean front);
    }

    private double front(double b, int y, int hem, int top) {
        double t = (y - hem) / Math.max(1.0, 60.0);
        return b * (1.0 + 0.45 * Math.max(0.0, 1.0 - t * 1.6));
    }

    /** A tube of cloth that hangs: round as an egg seen from above, wider at its hem, falling in folds; hollow, and open below. */
    private void hung(double cx, double cz, boolean along, int hem, int top, double a, double b, double flareA, double flareB, int seed, Weave weave) {
        double ra = a * 1.2 + 2, rb = b * 1.7 + 2;
        this.s.form((int)Math.floor(cx - (along ? ra : rb)), hem, (int)Math.floor(cz - (along ? rb : ra)), (int)Math.ceil(cx + (along ? ra : rb)), top, (int)Math.ceil(cz + (along ? rb : ra)), (x, y, z) -> {
            double dx = x + 0.5 - cx, dz = z + 0.5 - cz, u = along ? dx : dz, v = along ? dz : dx, t = (y - hem) / 60.0, w = Math.max(0.0, 1.0 - t * 1.6);
            double turn = Math.atan2(v / b, u / a), fold = 1.0 + 0.07 * Math.sin(turn * 7.0 + seed + y * 0.03) * w;
            double aa = a * (1.0 + flareA * w) * fold, bb = b * (1.0 + flareB * w) * fold;
            double q = u * u / (aa * aa) + v * v / (bb * bb), in = u * u / ((aa - 1.15) * (aa - 1.15)) + v * v / ((bb - 1.15) * (bb - 1.15));
            return q > 1.0 || in < 1.0 ? -1 : weave.at(u, v, y, t, v > 0.0);
        });
    }

    private void sleeve(double cx, double cz, boolean along, double u, int low, int top, int cloth, int cuff, int button) {
        double x = along ? cx + u : cx, z = along ? cz : cz + u, sway = Math.signum(u) * 0.8;
        double lx = along ? x + sway : x + 0.6, lz = along ? z + 0.6 : z + sway;
        this.s.rod(x, top, z, lx, low, lz, 1.75, cloth);
        this.s.form((int)Math.floor(lx - 3), low - 1, (int)Math.floor(lz - 3), (int)Math.ceil(lx + 3), low + 2, (int)Math.ceil(lz + 3), (px, y, pz) -> {
            double q = Math.hypot(px + 0.5 - lx, pz + 0.5 - lz);
            return q < 2.3 ? y == low - 1 && q < 1.2 ? 0 : cuff : -1;
        });
        this.s.set((int)Math.floor(lx), low + 1, (int)Math.floor(lz + 2.4), button);
    }

    private void spot(double cx, double cz, boolean along, double u, double v, int y, int what) {
        this.s.set((int)Math.floor(along ? cx + u : cx + v), y, (int)Math.floor(along ? cz + v : cz + u), what);
    }

    /** One of a pair, on its side or on its sole; as large as a boat. */
    private void shoe(int x, int y, int z, String color) {
        int out = this.rubber(color), sole = this.rubber("brown"), in = this.plush("white");
        this.s.form(x, y, z, x + 7, y + 7, z + 17, (px, py, pz) -> {
            double t = (pz - z) / 17.0, mid = x + 3.9 + Math.sin(t * 2.6) * 0.6, half = 2.5 + Math.sin(Math.min(1.0, t * 1.25) * Math.PI * 0.62) * 1.3 - (t > 0.86 ? (t - 0.86) * 12.0 : 0.0), off = Math.abs(px + 0.5 - mid), top = t < 0.45 ? 7.0 : 7.0 - (t - 0.45) * 7.0;
            int h = py - y;
            return off > half || h > top ? -1 : h == 0 ? sole : off < half - 1.0 && t > 0.07 && t < 0.5 ? h == 1 ? in : 0 : out;
        });
    }

    /** A fur hat that has fallen from its shelf, upside down: in it somebody has made themselves a nest of wadding and chewed paper. */
    private void nest() {
        int fur = this.plush("brown"), in = this.cloth("red"), wad = this.plush("white"), paper = this.m("bed_crumple");
        double cx = NEST[0] + 0.5, cz = NEST[2] + 0.5;
        this.s.form(NEST[0] - 8, FLOOR, NEST[2] - 8, NEST[0] + 8, FLOOR + 5, NEST[2] + 8, (x, y, z) -> {
            double q = Math.hypot(x + 0.5 - cx, z + 0.5 - cz), r = 5.4 + (y - FLOOR) * 0.35;
            if (q > r || x < cx - 3.0 && Math.abs(z + 0.5 - cz) < 1.6 && y < FLOOR + 3 && y > FLOOR) {
                return q > r ? -1 : 0;
            }
            return y == FLOOR ? q < r - 1.5 ? chance(x, z, 0, 197) > 0.55 ? paper : wad : fur : q > r - 1.6 ? fur : q > r - 2.4 && y < FLOOR + 4 ? in : 0;
        });
        this.s.box(NEST[0] - 7, FLOOR, NEST[2] - 1, NEST[0] - 5, FLOOR, NEST[2] + 1, wad);
    }

    /** The shelf for hats, high up among what hangs there; a scarf hangs down from it, by which one can get up. */
    private void shelf() {
        int x = SHELF[0], y = SHELF[1], z = SHELF[2];
        this.s.box(x - 5, y, z - 4, x + 7, y, z + 7, this.wood("honey", 'x'));
        for (int[] c : new int[][]{{x - 5, z - 4}, {x + 7, z - 4}, {x - 5, z + 7}, {x + 7, z + 7}}) {
            this.s.box(c[0], y, c[1], c[0], TOP, c[1], this.m("bed_pin"));
        }
        this.s.drum(x + 4.5, y + 1, z - 0.5, y + 5, 2.9, 2.9, this.paint("pink"));
        this.s.drum(x + 4.5, y + 6, z - 0.5, y + 6, 3.3, 3.3, this.paint("white"));
        for (int py = FLOOR + 1; py <= y + 1; py++) {
            int wool = this.knit(Math.floorMod(py, 6) < 3 ? "red" : "white");
            this.s.box(x - 7, py, z, x - 7, py, z + 3, wool);
            this.s.box(x - 6, py, z + 1, x - 6, py, z + 2, py <= y ? this.m("bed_loops[facing=east]") : 0);
        }
        this.s.box(x - 7, y + 1, z, x - 5, y + 1, z + 3, this.knit("red"));
        this.s.box(x - 6, y, z + 1, x - 6, y + 1, z + 2, this.m("bed_loops[facing=east]"));
        this.s.box(x - 5, y + 1, z + 1, x - 5, y + 1, z + 2, 0);
    }
}
