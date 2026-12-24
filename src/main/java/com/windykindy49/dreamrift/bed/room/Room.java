package com.windykindy49.dreamrift.bed.room;

import java.lang.ref.SoftReference;

/**
 * The child's room, and everything that stands in it: four metres by five and two and a half high, seen by someone as tall as a thumb.
 * One block is two centimetres. The room is the same for everybody and is reckoned once; what is each dreamer's own is put into it
 * afterwards. North is the window, east the door, west the bed.
 *
 * <p>Everything is told in the room's own measure: x from the west wall, z from the north wall, y from the floor one stands on.
 */
public final class Room {
    public static final int W = 200, L = 250, H = 130;
    /** Raised when the room is changed, so that rooms laid before may be mended. */
    public static final int VERSION = 1;

    // where things are; the rest of the chapter asks here
    public static final int CRACK_Z = 134, CRACK_WIDE = 3, CRACK_HIGH = 3;
    /** The middle of the shoe box, the music box, the pincushion, the night light, the drawing that tells of the night. */
    public static final int[] SHOEBOX = {8, 1, 116}, MUSIC_BOX = {20, 0, 126}, PINCUSHION = {13, 0, 129}, NIGHT_LIGHT = {0, 13, 128}, HINT = {0, 5, 124};
    /** The middle of the saucer of water. */
    public static final int[] SAUCER = {25, 0, 116};
    /** The bed: its frame, the top of its mattress, the space beneath, and where the sleeper's head lies. */
    public static final int BED_X0 = 1, BED_X1 = 49, BED_Z0 = 146, BED_Z1 = 247, BED_TOP = 24, BED_UNDER = 12;
    public static final double[] HEAD = {24.0, 33.0, 229.0};
    /** Where one comes out from under the bed. */
    public static final double[] ENTRY = {43.5, 0.0, 148.5};
    public static final int DESK_X0 = 84, DESK_X1 = 143, DESK_Z0 = 2, DESK_Z1 = 31, DESK_TOP = 37;
    /** The glade in the middle of the carpet, where the model of the dreamer's house stands. */
    public static final int GLADE_X = 106, GLADE_Z = 97, GLADE_R = 11;
    public static final int CARPET_X0 = 56, CARPET_X1 = 155, CARPET_Z0 = 58, CARPET_Z1 = 137, PILE = 4;
    public static final int TOWN_X0 = 74, TOWN_X1 = 153, TOWN_Z0 = 173, TOWN_Z1 = 216;
    public static final int[] CLOCK = {112, 8, 204}, CAMP = {118, 0, 157}, BUCKET = {146, 0, 164}, ALBUM = {100, 37, 18}, TAPE = {92, 0, 32};
    /** The shelf where the likenesses of the dreamer's pets stand: a place for each. */
    public static final int[][] PETS = {{6, 22, 18}, {6, 22, 24}, {6, 22, 30}, {6, 22, 36}, {6, 22, 42}};

    private static SoftReference<Sheet> made = new SoftReference<>(null);

    private Room() {
    }

    /** The room, drawn. It is kept for as long as there is memory to spare: a room is laid seldom, and all at once. */
    public static synchronized Sheet sheet() {
        Sheet s = made.get();
        if (s == null) {
            s = new Sheet();
            new Painter(s).all();
            made = new SoftReference<>(s);
        }
        return s;
    }

    /** Where, on the carpet, the pile stands: the drawing of the carpet itself. -1 outside, else the colour of the pattern there. */
    public static final String[] YARN = {"burgundy", "cream", "navy", "gold", "teal"};

    public static int yarn(int x, int z) {
        if (x < CARPET_X0 || x > CARPET_X1 || z < CARPET_Z0 || z > CARPET_Z1) {
            return -1;
        }
        int ex = Math.min(x - CARPET_X0, CARPET_X1 - x), ez = Math.min(z - CARPET_Z0, CARPET_Z1 - z), edge = Math.min(ex, ez);
        if (edge < 3) {
            return 2;
        }
        if (edge < 4) {
            return 3;
        }
        if (edge < 11) {
            // a border of diamonds
            int along = ex < ez ? z - CARPET_Z0 : x - CARPET_X0, a = Math.floorMod(along - 4, 12) - 6, b = edge - 7;
            int q = Math.abs(a) + Math.abs(b) * 3 / 2;
            return q <= 1 ? 3 : q <= 4 ? 1 : 0;
        }
        if (edge < 12) {
            return 3;
        }
        double dx = x + 0.5 - GLADE_X, dz = z + 0.5 - GLADE_Z, r = Math.sqrt(dx * dx + dz * dz);
        // in the middle a moon with a face to the west, stars about it, rays from it
        if (r < 27.0) {
            double mx = dx - 8.0, mr = Math.sqrt(mx * mx + dz * dz);
            if (r > 24.5) {
                return 3;
            }
            if (r < 21.0 && mr > 15.5) {
                return 1;
            }
            return 2;
        }
        double turn = Math.atan2(dz, dx);
        if (r < 34.0) {
            double ray = Math.abs(Math.IEEEremainder(turn, Math.PI / 8.0)) * r;
            return ray < (34.0 - r) * 0.55 ? 3 : 0;
        }
        for (int[] star : STARS) {
            double sx = x - star[0], sz = z - star[1], sr = Math.sqrt(sx * sx + sz * sz);
            double at = Math.abs(Math.IEEEremainder(Math.atan2(sz, sx) + Math.PI / 2.0, Math.PI * 2.0 / 5.0));
            if (sr < star[2] * (1.0 - at * 0.98)) {
                return 1;
            }
        }
        // the ground: burgundy, with teal waves
        double wave = Math.sin((x + z * 0.35) * 0.21) * 3.0 + Math.sin(z * 0.17) * 2.0;
        return Math.abs(Math.IEEEremainder(z + wave, 13.0)) < 1.2 ? 4 : 0;
    }

    private static final int[][] STARS = {{73, 74, 7}, {73, 121, 7}, {139, 74, 7}, {139, 121, 7}, {71, 97, 5}, {141, 97, 5}, {90, 68, 4}, {122, 68, 4}, {90, 126, 4}, {122, 126, 4}};

    /** The trodden ways through the pile, and the glades. */
    public static boolean path(int x, int z) {
        double dx = x + 0.5 - GLADE_X, dz = z + 0.5 - GLADE_Z, r = Math.sqrt(dx * dx + dz * dz);
        if (r < GLADE_R + 0.5) {
            return true;
        }
        // four ways wander from the middle to the four sides
        double w1 = Math.sin(x * 0.11) * 6.0 + Math.sin(x * 0.047 + 1.0) * 5.0, w2 = Math.sin(z * 0.13 + 2.0) * 6.0 + Math.sin(z * 0.05) * 4.0;
        if (Math.abs(dz - w1) < 1.6 || Math.abs(dx - w2) < 1.6) {
            return true;
        }
        // and one goes round
        double ring = 30.0 + Math.sin(Math.atan2(dz, dx) * 5.0) * 3.0;
        if (Math.abs(r - ring) < 1.4) {
            return true;
        }
        for (int[] g : GLADES) {
            double gx = x - g[0], gz = z - g[1];
            if (gx * gx + gz * gz < g[2] * g[2]) {
                return true;
            }
        }
        return false;
    }

    /** The lesser glades: x, z, how wide. Things are found in them. */
    public static final int[][] GLADES = {{68, 70, 5}, {144, 72, 6}, {66, 124, 6}, {143, 125, 5}, {80, 98, 5}, {132, 92, 4}, {104, 66, 4}, {110, 128, 5}};

    /** Whether the light of the evening is drawn on this material: the floor and the carpet have a lit face, nothing else. */
    public static boolean takesLight(String state) {
        return state.contains("lit=");
    }

    /** How high the quilt lies over the mattress here, and what the patch is made of: for the one who draws it rising and falling with the breath. */
    public static double quilt(double x, double z) {
        return Painter.quiltAt(x, z);
    }

    public static String patch(int x, int z) {
        String p = Painter.patch(x, z);
        return p.equals("cream") ? "white" : p;
    }

    /** Draws the room, piece by piece, from the walls inward. */
    private static final class Painter {
        private final Sheet s;

        Painter(Sheet s) {
            this.s = s;
        }

        private int m(String state) {
            return this.s.of(state);
        }

        private int wood(String tone, char axis) {
            return this.m("bed_wood[tone=" + tone + ",axis=" + axis + "]");
        }

        private int paint(String color) {
            return this.m("bed_paint[color=" + color + ",cut=false]");
        }

        private int groove(String color) {
            return this.m("bed_paint[color=" + color + ",cut=true]");
        }

        private int cloth(String color) {
            return this.m("bed_cloth[color=" + color + "]");
        }

        private int knit(String color) {
            return this.m("bed_knit[color=" + color + "]");
        }

        private int plush(String color) {
            return this.m("bed_plush[color=" + color + "]");
        }

        private int tin(String color) {
            return this.m("bed_tin[color=" + color + "]");
        }

        private int rubber(String color) {
            return this.m("bed_rubber[color=" + color + "]");
        }

        private int glow(String kind) {
            return this.m("bed_glow[kind=" + kind + "]");
        }

        private int metal(String kind) {
            return this.m("bed_metal[kind=" + kind + "]");
        }

        private int card() {
            return this.m("bed_card");
        }

        private int pages(char axis) {
            return this.m("bed_pages[axis=" + axis + "]");
        }

        private static double chance(int a, int b, int c, int seed) {
            return Sheet.chance(a, b, c, seed);
        }

        void all() {
            this.floor();
            this.walls();
            this.ceiling();
            this.window();
            this.door();
            this.carpet();
            this.bed();
            this.under();
            this.bedside();
            this.base();
            this.shelf();
            this.basket();
            this.desk();
            this.chair();
            this.house();
            this.horse();
            this.wardrobe();
            this.eastWall();
            this.chest();
            this.southShelf();
            this.mat();
            this.town();
            this.camp();
            this.scattered();
            this.pictures();
        }

        // ------------------------------------------------------------------ the shell
        private void floor() {
            // boards five wide that run north to south, each of its own tone, their ends not in line
            int solid = this.m("bed_dark");
            this.s.box(-4, -4, -4, W + 3, -2, L + 3, solid);
            for (int x = -1; x <= W; x++) {
                int board = Math.floorDiv(x, 5), in = Math.floorMod(x, 5);
                int shift = (int)(chance(board, 0, 0, 11) * 46.0);
                for (int z = -1; z <= L; z++) {
                    int piece = Math.floorDiv(z + shift, 46), end = Math.floorMod(z + shift, 46);
                    int tone = (int)(chance(board, piece, 1, 12) * 3.0);
                    String seam = in == 0 && end == 0 ? "both" : in == 0 ? "side" : end == 0 ? "end" : "none";
                    this.s.set(x, -1, z, this.m("bed_boards[lit=false,seam=" + seam + ",tone=" + tone + "]"));
                }
            }
        }

        private void walls() {
            int solid = this.m("bed_dark"), white = this.paint("white"), cut = this.groove("white");
            for (int side = 0; side < 4; side++) {
                int along = side < 2 ? L : W;
                for (int a = -4; a < along + 4; a++) {
                    for (int y = -1; y < H + 4; y++) {
                        for (int d = 1; d <= 4; d++) {
                            int x = side == 0 ? -d : side == 1 ? W - 1 + d : a, z = side == 2 ? -d : side == 3 ? L - 1 + d : a;
                            int what = solid;
                            if (d == 1) {
                                what = y < 44 ? Math.floorMod(a, 4) == 0 ? cut : white : this.m("bed_wallpaper[ink=" + ink(a + side * 37, y) + "]");
                            }
                            if (y >= 0 || d > 1) {
                                this.s.set(x, y, z, what);
                            }
                        }
                    }
                    if (a < 0 || a >= along) {
                        continue;
                    }
                    int x = side == 0 ? 0 : side == 1 ? W - 1 : a, z = side == 2 ? 0 : side == 3 ? L - 1 : a;
                    // the skirting board, the rail over the boards, the band under the ceiling
                    for (int y = 0; y < 5; y++) {
                        this.s.set(x, y, z, white);
                    }
                    this.s.set(x, 44, z, white);
                    this.s.set(x, 45, z, white);
                    for (int k = 0; k < 4; k++) {
                        int px = side == 0 ? k : side == 1 ? W - 1 - k : a, pz = side == 2 ? k : side == 3 ? L - 1 - k : a;
                        this.s.box(px, H - 5 + k, pz, px, H - 1, pz, this.m("bed_plaster[star=false]"));
                    }
                }
            }
        }

        // the paper of the walls: broad pale stripes, and on them by turns a star, a moon and a little boat, each a few blocks across
        private static final String[] STAR = {"...g...", "...g...", "ggggggg", ".ggggg.", "..ggg..", ".gg.gg.", ".g...g."},
            MOON = {"..www..", ".ww....", "ww.....", "ww.....", "ww.....", ".ww....", "..www.."}, BOAT = {"...r...", "...rr..", "...rrr.", "...rrrr", "...b...", "bbbbbbb", ".bbbbb."};

        private static String ink(int a, int y) {
            if (y >= 116 && y < 125) {
                // the border under the ceiling: hills, and stars over them
                int v = y - 116;
                double hill = 2.5 + Math.sin(a * 0.22) * 1.8 + Math.sin(a * 0.09 + 1.0) * 1.2;
                return v == 0 ? "gold" : v < hill ? "blue" : v == 8 ? "gold" : Math.floorMod(a * 7 + v * 13, 41) == 0 ? "gold" : "stripe";
            }
            int stripe = Math.floorDiv(a, 14), in = Math.floorMod(a, 14);
            boolean pale = Math.floorMod(stripe, 2) == 0;
            int row = Math.floorDiv(y - 46 + (pale ? 0 : 11), 22), v = Math.floorMod(y - 46 + (pale ? 0 : 11), 22);
            int u = in - 3;
            if (u >= 0 && u < 7 && v >= 5 && v < 12) {
                String[] pic = switch (Math.floorMod(stripe * 2 + row, 3)) {
                    case 0 -> STAR;
                    case 1 -> MOON;
                    default -> BOAT;
                };
                char c = pic[11 - v].charAt(u);
                if (c != '.') {
                    return c == 'g' ? "gold" : c == 'w' ? pale ? "blue" : "white" : c == 'r' ? "rose" : "blue";
                }
            }
            return pale ? "plain" : "stripe";
        }

        private void ceiling() {
            int plain = this.m("bed_plaster[star=false]"), star = this.m("bed_plaster[star=true]");
            this.s.box(-4, H, -4, W + 3, H + 1, L + 3, plain);
            // stars stuck to it by hand, thickest over the bed; they give back at night the light they took in by day
            for (int i = 0; i < 46; i++) {
                double bx = i < 26 ? chance(i, 0, 0, 31) * 90.0 : chance(i, 0, 0, 31) * W, bz = i < 26 ? 130.0 + chance(i, 0, 1, 31) * 110.0 : chance(i, 0, 1, 31) * L;
                int x = 6 + (int)Math.min(bx, W - 14), z = 6 + (int)Math.min(bz, L - 14), size = 1 + (int)(chance(i, 0, 2, 31) * 2.4);
                for (int k = -size; k <= size; k++) {
                    this.s.set(x + k, H, z, star);
                    this.s.set(x, H, z + k, star);
                    if (Math.abs(k) == 1 && size > 2) {
                        this.s.set(x + k, H, z + k, star);
                        this.s.set(x + k, H, z - k, star);
                    }
                }
            }
            // the lamp: a paper moon on a cord
            this.s.drum(100, H - 3, 118, H - 1, 4.0, 3.0, this.paint("white"));
            this.s.box(100, 114, 118, 100, H - 4, 118, this.cloth("gray"));
            int shade = this.m("bed_shade[lit=false]");
            this.s.form(86, 91, 104, 114, 118, 132, (x, y, z) -> {
                double a = x - 100, b = (y - 104) * 1.08, c = z - 118, r = Math.sqrt(a * a + b * b + c * c);
                return r <= 13.5 && r > 12.0 && y > 92 ? shade : -1;
            });
            this.s.drum(100.5, 113, 118.5, 114, 1.5, 1.5, this.metal("brass"));
        }

        private void window() {
            int white = this.paint("white"), glass = this.m("bed_pane"), air = 0;
            int x0 = 88, x1 = 139, y0 = 43, y1 = 107;
            this.s.box(x0 - 4, y0 - 4, -1, x1 + 4, y1 + 4, -1, white);
            this.s.box(x0 - 4, y0 - 4, 0, x1 + 4, y1 + 4, 0, white);
            this.s.box(x0 - 2, y0 - 2, 1, x1 + 2, y1 + 2, 1, white);
            this.s.box(x0, y0, -4, x1, y1, 1, air);
            this.s.box(x0, y0, -2, x1, y1, -2, glass);
            // the cross of the frame
            int mx = (x0 + x1) / 2;
            this.s.box(mx, y0, -2, mx + 1, y1, -1, white);
            this.s.box(x0, 78, -2, x1, 79, -1, white);
            for (int y : new int[]{61, 94}) {
                this.s.box(x0, y, -2, x1, y, -2, white);
            }
            // outside the wall is cut wider, so that one looks out and not along the wall
            this.s.box(x0 - 1, y0 - 1, -4, x1 + 1, y1 + 1, -3, air);
            // the sill
            this.s.box(x0 - 6, 40, 0, x1 + 6, 41, 8, white);
            this.s.box(x0 - 5, 39, 0, x1 + 5, 39, 7, white);
            this.s.box(x0, 42, 0, x1, 42, 1, air);
            // the rod and the curtains, drawn aside; their hems hang behind the desk
            int rod = this.wood("walnut", 'x');
            this.s.box(68, 114, 5, 159, 115, 6, rod);
            this.s.ball(67.0, 115.0, 6.0, 2.2, 2.2, 2.2, this.metal("brass"));
            this.s.ball(161.0, 115.0, 6.0, 2.2, 2.2, 2.2, this.metal("brass"));
            for (int side = 0; side < 2; side++) {
                int from = side == 0 ? 70 : 141, to = side == 0 ? 87 : 158;
                for (int x = from; x <= to; x++) {
                    for (int y = 40; y <= 113; y++) {
                        // gathered by a band at two thirds of its height
                        double pull = Math.exp(-Math.pow((y - 62) / 13.0, 2.0)) * 0.42 + 0.0;
                        double t = side == 0 ? (x - from) / 17.0 : (to - x) / 17.0;
                        if (t > 1.0 - pull) {
                            continue;
                        }
                        int z = 3 + (int)Math.round(1.6 + 1.6 * Math.sin(x * 1.15 + (y > 62 ? 0.0 : 0.6)));
                        boolean band = y >= 61 && y <= 63;
                        boolean dot = !band && Math.floorMod(x * 5 + y * 3, 37) == 0;
                        this.s.box(x, y, 2, x, y, z, band ? this.cloth("yellow") : dot ? this.cloth("yellow") : this.cloth("blue"));
                    }
                }
            }
            // on the sill: a cactus in a pot, a jar of water with brushes
            this.s.drum(150, 42, 5, 42, 0.0, 0.0, 0);
            this.s.drum(133.5, 42, 5.0, 46, 2.4, 3.0, this.m("minecraft:terracotta"));
            this.s.ball(133.5, 50.0, 5.0, 2.4, 4.2, 2.4, this.plush("green"));
            this.s.ball(136.6, 50.0, 5.0, 1.2, 1.6, 1.2, this.plush("green"));
            this.s.set(133, 54, 4, this.plush("pink"));
            this.s.drum(95.5, 42, 4.5, 48, 2.6, 2.6, this.m("bed_pane"));
            this.s.drum(95.5, 43, 4.5, 45, 1.5, 1.5, this.m("minecraft:water[level=0]"));
            this.s.drum(95.5, 46, 4.5, 48, 1.5, 1.5, 0);
            this.brush(95, 43, 4, 60, 3, -1, "red", "blue");
            this.brush(95, 43, 5, 57, -3, 1, "yellow", "red");
        }

        /** A paint brush in a jar, leaning on its rim, hair up: the handle goes from (x, y0, z) by {@code dx} and {@code dz} on its way to {@code y1}; then the tin, and the hair with what is left of the last colour. */
        private void brush(int x, int y0, int z, int y1, int dx, int dz, String handle, String hair) {
            int wood = this.paint(handle), fur = this.cloth("brown"), wet = this.cloth(hair), px = x, pz = z;
            for (int y = y0; y <= y1; y++) {
                double t = (y - y0) / (double)(y1 - y0);
                int nx = x + (int)Math.round(dx * t), nz = z + (int)Math.round(dz * t), left = y1 - y;
                int what = left > 4 ? wood : left == 4 ? this.metal("steel") : left > 1 ? fur : wet;
                // where it steps aside it stays in one piece
                this.s.box(Math.min(px, nx), y, Math.min(pz, nz), Math.max(px, nx), y, Math.max(pz, nz), what);
                if (left > 0 && left < 4) {
                    this.s.box(nx - 1, y, nz, nx + 1, y, nz, what);
                    this.s.box(nx, y, nz - 1, nx, y, nz + 1, what);
                }
                px = nx;
                pz = nz;
            }
        }

        private void door() {
            int white = this.paint("white"), warm = this.glow("corridor");
            int z0 = 176, z1 = 215, y1 = 99;
            this.s.box(W, 0, z0 - 5, W, y1 + 5, z1 + 5, white);
            this.s.box(W - 1, 0, z0 - 5, W - 1, y1 + 5, z0 - 1, white);
            this.s.box(W - 1, 0, z1 + 1, W - 1, y1 + 5, z1 + 5, white);
            this.s.box(W - 1, y1 + 1, z0 - 5, W - 1, y1 + 5, z1 + 5, white);
            this.s.box(W - 1, 0, z0, W + 1, y1, z1, 0);
            this.s.box(W + 1, 0, z0, W + 1, y1, z1, this.m("minecraft:barrier"));
            // the passage behind it: light, and nothing one could make out
            this.s.box(W + 2, 0, z0 - 1, W + 2, y1 + 1, z1 + 1, warm);
            this.s.box(W, -1, z0, W + 2, -1, z1, this.wood("honey", 'z'));
        }

        // ------------------------------------------------------------------ the carpet
        private void carpet() {
            for (int x = CARPET_X0 - 3; x <= CARPET_X1 + 3; x++) {
                for (int z = CARPET_Z0; z <= CARPET_Z1; z++) {
                    int c = yarn(x, z);
                    if (c < 0) {
                        // the fringe at both ends: tassels with gaps between them
                        if (Math.floorMod(z, 3) != 2) {
                            this.s.set(x, 0, z, this.m("bed_fringe[flip=" + (x < CARPET_X0) + "]"));
                        }
                        continue;
                    }
                    this.s.set(x, -1, z, this.m("bed_carpet[color=" + YARN[c] + ",lit=false]"));
                    if (path(x, z)) {
                        continue;
                    }
                    // the pile stands close, a little uneven, lower towards a path and at the rim
                    int edge = Math.min(Math.min(x - CARPET_X0, CARPET_X1 - x), Math.min(z - CARPET_Z0, CARPET_Z1 - z));
                    boolean near = path(x + 1, z) || path(x - 1, z) || path(x, z + 1) || path(x, z - 1);
                    int high = edge < 1 ? 2 : near ? 2 + (int)(chance(x, z, 0, 41) * 2.2) : 3 + (int)(chance(x, z, 0, 41) * 1.6);
                    if (chance(x, z, 1, 41) < 0.10) {
                        continue;
                    }
                    for (int k = 0; k < high; k++) {
                        this.s.set(x, k, z, this.m("bed_pile[color=" + YARN[c] + ",lit=false,part=" + (k == high - 1 ? "top" : k == 0 ? "low" : "mid") + "]"));
                    }
                }
            }
        }

        // ------------------------------------------------------------------ the bed
        private void bed() {
            int frame = this.wood("honey", 'z'), across = this.wood("honey", 'x'), post = this.wood("honey", 'y'), sheet = this.cloth("white");
            int x0 = BED_X0, x1 = BED_X1, z0 = BED_Z0, z1 = BED_Z1;
            // the posts, with a ball on each
            for (int[] p : new int[][]{{x0, z0}, {x1 - 3, z0}, {x0, z1 - 3}, {x1 - 3, z1 - 3}}) {
                int top = p[1] == z0 ? 33 : 50;
                this.s.box(p[0], 0, p[1], p[0] + 3, top, p[1] + 3, post);
                this.s.box(p[0], 0, p[1], p[0] + 3, 1, p[1] + 3, this.wood("walnut", 'y'));
                this.s.ball(p[0] + 2.0, top + 3.0, p[1] + 2.0, 2.6, 2.6, 2.6, this.wood("walnut", 'y'));
            }
            // the boards at the head and the foot: slats, a rail above; in the one at the head a moon is cut
            this.s.box(x0 + 4, 14, z0 + 1, x1 - 4, 16, z0 + 2, across);
            this.s.box(x0 + 4, 29, z0 + 1, x1 - 4, 32, z0 + 2, across);
            for (int x = x0 + 5; x <= x1 - 5; x += 4) {
                this.s.box(x, 17, z0 + 1, x + 1, 28, z0 + 1, post);
            }
            this.s.box(x0 + 4, 14, z1 - 2, x1 - 4, 49, z1 - 1, across);
            this.s.form(x0 + 4, 50, z1 - 2, x1 - 4, 56, z1 - 1, (x, y, z) -> y - 50 < 6.5 - Math.pow((x - 25) / 22.0, 2.0) * 6.5 ? across : -1);
            this.s.form(18, 38, z1 - 2, 32, 50, z1 - 2, (x, y, z) -> {
                double a = x - 25, b = y - 44, c = x - 28.5;
                return a * a + b * b < 30.0 && c * c + b * b > 22.0 ? this.wood("walnut", 'x') : -1;
            });
            // the frame and what lies on it
            this.s.box(x0, BED_UNDER, z0 + 2, x0 + 1, 16, z1 - 2, frame);
            this.s.box(x1 - 1, BED_UNDER, z0 + 2, x1, 16, z1 - 2, frame);
            for (int z = z0 + 6; z < z1 - 4; z += 6) {
                this.s.box(x0 + 2, BED_UNDER + 1, z, x1 - 2, BED_UNDER + 1, z + 3, this.wood("pine", 'x'));
            }
            int ticking = this.cloth("light_blue");
            this.s.box(x0 + 1, 14, z0 + 3, x1 - 1, BED_TOP - 1, z1 - 3, sheet);
            for (int z = z0 + 3; z <= z1 - 3; z++) {
                if (Math.floorMod(z, 6) < 2) {
                    this.s.box(x1 - 1, 17, z, x1 - 1, BED_TOP - 2, z, ticking);
                }
            }
            this.pillow();
            this.quilt();
        }

        private void pillow() {
            int white = this.cloth("white"), blue = this.cloth("light_blue");
            this.s.form(6, BED_TOP, 214, 44, BED_TOP + 7, 243, (x, y, z) -> {
                double a = Math.pow(Math.abs((x + 0.5 - 25.0) / 19.0), 3.6) + Math.pow(Math.abs((z + 0.5 - 229.0) / 14.5), 3.6);
                if (a >= 1.0) {
                    return -1;
                }
                double high = 1.0 + 6.4 * Math.pow(1.0 - a, 0.45);
                // the head has pressed a hollow in it
                double hx = (x + 0.5 - HEAD[0]) / 8.0, hz = (z + 0.5 - HEAD[2]) / 8.0;
                high -= 2.4 * Math.exp(-(hx * hx + hz * hz));
                return y - BED_TOP < high ? Math.floorMod(x, 8) < 2 ? blue : white : -1;
            });
        }

        /** How high the blanket lies over the mattress: the sleeper lies on their side under it, knees drawn up a little. */
        static double quiltAt(double x, double z) {
            double body = 0.0;
            if (z > 158.0 && z < 217.0) {
                double t = (217.0 - z) / 59.0;
                double mid = 24.0 + Math.sin(t * Math.PI) * 5.0 * (t > 0.45 ? 1.0 : 0.5), wide = 10.5 - t * 3.5 + Math.exp(-Math.pow((t - 0.5) / 0.12, 2.0)) * 3.0;
                double high = 10.0 - t * 4.0 + Math.exp(-Math.pow((t - 0.16) / 0.12, 2.0)) * 1.5;
                double a = (x - mid) / wide;
                body = high * Math.exp(-a * a * 1.3) * Math.min(1.0, (z - 158.0) / 8.0);
            }
            return 2.0 + body + Math.sin(x * 0.42 + z * 0.13) * 0.45 + Math.sin(z * 0.31 - x * 0.1) * 0.4;
        }

        /** What a patch of the quilt is made of. */
        static String patch(int x, int z) {
            int i = Math.floorDiv(x, 8), j = Math.floorDiv(z, 8);
            if (Math.floorMod(x, 8) == 0 || Math.floorMod(z, 8) == 0) {
                return "cream";
            }
            String[] all = {"light_blue", "yellow", "pink", "lime", "orange", "cyan", "red", "purple"};
            return all[(int)(chance(i, j, 0, 51) * all.length)];
        }

        private int quilt(int x, int z) {
            String p = patch(x, z);
            return p.equals("cream") ? this.cloth("white") : this.cloth(p);
        }

        private void quilt() {
            for (int z = 152; z <= 218; z++) {
                for (int x = BED_X0 + 2; x <= BED_X1 + 2; x++) {
                    double high = quiltAt(x + 0.5, z + 0.5);
                    if (z > 214) {
                        // turned back at the breast: the sheet shows
                        high += 1.0;
                    }
                    if (x > BED_X1 - 2) {
                        high = Math.min(high, 2.0);
                    }
                    int top = BED_TOP + (int)Math.floor(high) - 1;
                    for (int y = BED_TOP; y <= top; y++) {
                        this.s.set(x, y, z, z > 214 ? this.cloth("white") : this.quilt(x, z));
                    }
                }
                // it hangs down over the side, in folds, to where one could just reach the hem
                double wave = Math.sin(z * 0.5) * 0.8 + Math.sin(z * 0.23 + 1.0) * 0.9;
                int hem = 9 + (int)Math.round(Math.sin(z * 0.19) * 1.6), out = BED_X1 + 1 + (wave > 0.4 ? 1 : 0);
                for (int y = hem; y <= BED_TOP; y++) {
                    this.s.set(out, y, z, y == hem ? this.cloth("white") : this.quilt(BED_X1 + (BED_TOP - y), z));
                    if (out > BED_X1 + 1) {
                        this.s.set(BED_X1 + 1, y, z, this.quilt(BED_X1 + (BED_TOP - y), z));
                    }
                }
            }
            // at the foot a corner of it has slipped off and trails on the floor: there one climbs up
            for (int z = 150; z <= 163; z++) {
                double t = (z - 150) / 13.0;
                for (int y = 0; y <= BED_TOP + 1; y++) {
                    double run = BED_X1 + 2 + Math.pow((BED_TOP + 1 - y) / (double)(BED_TOP + 1), 2.2) * (9.0 - t * 5.0) + Math.sin(z * 0.9) * 0.5;
                    int x = (int)Math.round(run);
                    if (y < 9 * t * t) {
                        continue;
                    }
                    for (int k = BED_X1 + 1; k <= x; k++) {
                        if (k >= x - 1) {
                            this.s.set(k, y, z, this.quilt(BED_X1 + (BED_TOP - y) + k - x, z));
                        }
                    }
                    if (z >= 153 && z <= 160) {
                        this.s.set(x + 1, y, z, this.m("bed_loops[facing=east]"));
                    }
                }
            }
            this.s.box(BED_X1 + 1, BED_TOP + 1, 152, BED_X1 + 4, BED_TOP + 1, 161, 0);
        }

        // ------------------------------------------------------------------ what lies under it
        private void under() {
            int thin = this.m("bed_dust[deep=1]"), more = this.m("bed_dust[deep=2]"), most = this.m("bed_dust[deep=3]");
            for (int z = BED_Z0; z < L - 1; z++) {
                for (int x = 1; x < BED_X1 + 1; x++) {
                    double in = Math.min(BED_X1 - x, z - BED_Z0);
                    double v = chance(x / 3, z / 3, 0, 61) * 0.6 + chance(x, z, 1, 61) * 0.4 + in * 0.012;
                    if (in > 4 && v > 0.62 && this.s.get(x, 0, z) == 0) {
                        this.s.set(x, 0, z, v > 0.92 ? most : v > 0.78 ? more : thin);
                    }
                }
            }
            // things that rolled here and were looked for, and given up: a slipper, a ball, a wooden block
            this.shoe(26, 172, "purple", true);
            this.s.ball(14.0, 4.2, 196.0, 4.4, 4.4, 4.4, this.rubber("red"));
            this.s.form(9, 0, 191, 19, 8, 201, (x, y, z) -> this.s.get(x, y, z) == this.rubber("red") && Math.abs(x + z - 210) < 2 ? this.rubber("white") : -1);
            this.cube(36, 0, 186, 3);
            this.s.box(6, 0, 214, 7, 0, 226, this.wood("walnut", 'z'));
        }

        private void shoe(int x, int z, String color, boolean slipper) {
            int out = this.rubber(color), sole = this.rubber("brown"), in = this.plush("white");
            // a shoe for the right foot, its toe to the south
            this.s.form(x, 0, z, x + 8, 9, z + 19, (px, y, pz) -> {
                double t = (pz - z) / 19.0, mid = x + 4.2 + Math.sin(t * 2.6) * 0.7, half = 2.8 + Math.sin(Math.min(1.0, t * 1.25) * Math.PI * 0.62) * 1.4 - (t > 0.86 ? (t - 0.86) * 13.0 : 0.0);
                double off = Math.abs(px + 0.5 - mid);
                if (off > half) {
                    return -1;
                }
                double top = slipper ? t < 0.42 ? 1.0 : 5.0 - (t - 0.42) * 3.5 : t < 0.45 ? 9.0 : 9.0 - (t - 0.45) * 9.5;
                if (y == 0) {
                    return sole;
                }
                if (y > top) {
                    return -1;
                }
                return off < half - 1.0 && t > 0.06 && t < 0.5 ? y == 1 ? in : 0 : out;
            });
        }

        private void bedside() {
            int body = this.wood("honey", 'y'), front = this.wood("honey", 'x');
            int x0 = 53, x1 = 72, z0 = 230, z1 = 247;
            for (int[] p : new int[][]{{x0, z0}, {x1 - 1, z0}, {x0, z1 - 1}, {x1 - 1, z1 - 1}}) {
                this.s.box(p[0], 0, p[1], p[0] + 1, 7, p[1] + 1, body);
            }
            this.s.box(x0, 8, z0, x1, 24, z1, body);
            this.s.box(x0 + 1, 10, z0 - 1, x1 - 1, 22, z0 - 1, front);
            this.s.box(x0 + 2, 16, z0 - 1, x1 - 2, 16, z0 - 1, this.wood("walnut", 'x'));
            this.s.ball(x0 + 10.0, 19.5, z0 - 1.5, 1.2, 1.2, 1.2, this.metal("brass"));
            this.s.ball(x0 + 10.0, 13.0, z0 - 1.5, 1.2, 1.2, 1.2, this.metal("brass"));
            this.s.box(x0 - 1, 25, z0 - 2, x1 + 1, 26, z1, this.wood("honey", 'x'));
            // a lamp with a cloth shade, dark now; a glass of water; the book that was read last
            this.s.drum(60.5, 27, 241.5, 28, 3.4, 3.4, this.metal("brass"));
            this.s.drum(60.5, 29, 241.5, 38, 1.1, 1.1, this.metal("brass"));
            int shade = this.m("bed_shade[lit=false]");
            this.s.form(52, 37, 233, 69, 48, 250, (x, y, z) -> {
                double r = 7.6 - (y - 37) * 0.3, a = x + 0.5 - 60.5, b = z + 0.5 - 241.5, q = Math.sqrt(a * a + b * b);
                return q <= r && q > r - 1.2 ? shade : -1;
            });
            this.s.drum(69.5, 27, 235.5, 32, 2.4, 2.6, this.m("bed_pane"));
            this.s.drum(69.5, 28, 235.5, 30, 1.5, 1.5, this.m("minecraft:water[level=0]"));
            this.s.drum(69.5, 31, 235.5, 32, 1.5, 1.5, 0);
            this.book(56, 27, 230, 7, 2, 9, "green", 'y');
        }

        // ------------------------------------------------------------------ where one lives
        private void base() {
            // the crack in the skirting board
            this.s.box(-4, 0, CRACK_Z, 0, CRACK_HIGH - 1, CRACK_Z + CRACK_WIDE - 1, 0);
            this.s.set(0, CRACK_HIGH, CRACK_Z + 1, 0);
            this.s.box(-4, 0, CRACK_Z, -4, CRACK_HIGH, CRACK_Z + CRACK_WIDE - 1, this.m("bed_dark"));
            this.s.box(-3, 0, CRACK_Z, -3, CRACK_HIGH - 1, CRACK_Z + CRACK_WIDE - 1, this.m("bed_crack"));
            this.s.box(-3, -1, CRACK_Z, 0, -1, CRACK_Z + CRACK_WIDE - 1, this.wood("walnut", 'x'));
            // the shoe box: one end of it is torn down, so one walks in; its lid leans on the wall beside it
            int card = this.card(), lid = this.paint("light_blue");
            int x0 = 3, x1 = 13, z0 = 107, z1 = 124;
            this.s.box(x0, 0, z0, x1, 0, z1, card);
            this.s.box(x0, 1, z0, x0, 7, z1, card);
            this.s.box(x1, 1, z0, x1, 7, z1, card);
            this.s.box(x0, 1, z0, x1, 7, z0, card);
            this.s.box(x0, 1, z1, x1, 7, z1, card);
            this.s.box(x0 + 3, 1, z1, x1 - 3, 7, z1, 0);
            this.s.box(x0 + 3, 7, z1, x1 - 3, 7, z1, 0);
            for (int k = 0; k < 5; k++) {
                this.s.set(x0 + 3 + k, 0, z1 + 1 + (k == 2 ? 1 : 0), card);
            }
            this.s.box(x1, 3, z0 + 4, x1, 5, z0 + 11, this.paint("white"));
            this.s.box(x1, 4, z0 + 5, x1, 4, z0 + 9, this.paint("red"));
            // tissue paper in the corners of it
            int tissue = this.cloth("white");
            this.s.box(x0 + 1, 1, z0 + 1, x1 - 1, 1, z0 + 2, tissue);
            this.s.set(x0 + 1, 2, z0 + 1, tissue);
            this.s.set(x1 - 1, 2, z0 + 1, tissue);
            this.s.set(x1 - 1, 1, z0 + 3, tissue);
            for (int x = -3; x <= 3; x += 3) {
                this.s.set(SHOEBOX[0] + x, 1, SHOEBOX[2], this.m("bed_shoebox"));
            }
            for (int k = 0; k < 12; k++) {
                // the lid
                this.s.box(1 + k * 5 / 12, k, 90, 1 + k * 5 / 12, k, 106, lid);
            }
            // the night light in its socket: a moon of milk glass
            int plate = this.paint("white");
            this.s.box(0, 10, 125, 0, 16, 131, plate);
            int moon = this.glow("moon");
            this.s.form(1, 9, 123, 2, 17, 132, (x, y, z) -> {
                double a = y - 13, b = z - 128, c = z - 130.6;
                return a * a + b * b < 17.0 && a * a + c * c > (x == 1 ? 8.0 : 10.0) ? moon : -1;
            });
            // a saucer of water for a cat there is not: a rim with a blue line on it, and water that one can reach
            int dish = this.tin("white"), line = this.tin("light_blue");
            this.s.form(SAUCER[0] - 5, 0, SAUCER[2] - 5, SAUCER[0] + 5, 0, SAUCER[2] + 5, (x, y, z) -> {
                double r = Math.hypot(x - SAUCER[0], z - SAUCER[2]);
                return r < 3.3 ? this.m("minecraft:water[level=0]") : r < 4.5 ? (x + z) % 3 == 0 ? line : dish : -1;
            });
            this.s.set(MUSIC_BOX[0], 0, MUSIC_BOX[2], this.m("bed_music_box[facing=north]"));
            this.s.set(PINCUSHION[0], 0, PINCUSHION[2], this.m("bed_pincushion"));
        }

        // ------------------------------------------------------------------ the shelf of books
        /** A book that stands or lies: its cover, its pages, a band of gold on the back. {@code flat} is the way its pages are stacked. */
        private void book(int x, int y, int z, int w, int h, int d, String color, char flat) {
            int cover = this.m("bed_cover[color=" + color + ",gilt=false]"), gilt = this.m("bed_cover[color=" + color + ",gilt=true]");
            this.s.box(x, y, z, x + w - 1, y + h - 1, z + d - 1, this.pages(flat));
            if (flat == 'y') {
                this.s.box(x, y, z, x + w - 1, y, z + d - 1, cover);
                this.s.box(x, y + h - 1, z, x + w - 1, y + h - 1, z + d - 1, cover);
                this.s.box(x, y, z, x, y + h - 1, z + d - 1, gilt);
            } else if (flat == 'z') {
                this.s.box(x, y, z, x + w - 1, y + h - 1, z, cover);
                this.s.box(x, y, z + d - 1, x + w - 1, y + h - 1, z + d - 1, cover);
                this.s.box(x + w - 1, y, z, x + w - 1, y + h - 1, z + d - 1, cover);
                this.s.box(x + w - 1, y + h - 3, z, x + w - 1, y + h - 3, z + d - 1, gilt);
                this.s.box(x + w - 1, y + 1, z, x + w - 1, y + 1, z + d - 1, gilt);
            }
        }

        private static final String[] COVERS = {"red", "blue", "green", "brown", "purple", "orange", "cyan", "black", "yellow", "light_blue", "gray", "pink"};

        private void shelf() {
            int side = this.wood("walnut", 'y'), board = this.wood("walnut", 'z');
            int z0 = 12, z1 = 53, deep = 13;
            this.s.box(0, 0, z0, deep, 92, z0 + 1, side);
            this.s.box(0, 0, z1 - 1, deep, 92, z1, side);
            this.s.box(0, 0, z0, 0, 92, z1, side);
            int[] at = {0, 20, 39, 57, 75, 91};
            for (int y : at) {
                this.s.box(0, y, z0, deep, y + 1, z1, board);
            }
            this.s.box(0, 93, z0 - 1, deep + 1, 94, z1 + 1, board);
            int n = 0;
            for (int row = 0; row + 1 < at.length; row++) {
                int y = at[row] + 2, room = at[row + 1] - y;
                int z = z0 + 2;
                while (z < z1 - 2) {
                    n++;
                    // on the second shelf stand the likenesses of the pets, on the third a ship: there the books make room
                    if (row == 1 && z >= 16 && z <= 44) {
                        z = 45;
                        continue;
                    }
                    if (row == 3 && z >= 30 && z <= 46) {
                        z = 47;
                        continue;
                    }
                    int thick = 1 + (int)(chance(n, row, 0, 71) * 3.4), high = Math.min(room - 1, 11 + (int)(chance(n, row, 1, 71) * 6.0)), wide = 8 + (int)(chance(n, row, 2, 71) * 3.0);
                    thick = Math.max(thick, 2);
                    if (z + thick > z1 - 1) {
                        break;
                    }
                    if (chance(n, row, 3, 71) < 0.07) {
                        z += 2;
                        continue;
                    }
                    this.book(1, y, z, wide, high, thick, COVERS[(int)(chance(n, row, 4, 71) * COVERS.length)], 'z');
                    z += thick;
                }
            }
            // the ship in full sail
            int hull = this.wood("cherry", 'z'), sail = this.cloth("white");
            this.s.form(3, 59, 31, 10, 62, 45, (x, y, z) -> Math.abs(x + 0.5 - 7.0) < 0.6 + (y - 58) * 0.7 && Math.abs(z - 38) < 4.5 + (y - 59) * 0.9 ? hull : -1);
            this.s.box(6, 63, 38, 6, 73, 38, this.wood("pine", 'y'));
            this.s.form(6, 64, 32, 7, 72, 44, (x, y, z) -> Math.abs(z - 38) < 6.2 - (y - 64) * 0.42 && (x == 7) == (Math.abs(z - 38) < 3) ? sail : -1);
            // a ribbon hangs out of a book, down to the floor: one could climb it
            for (int y = 0; y <= 21; y++) {
                this.s.set(deep + 1, y, 30, this.m("bed_ribbon[facing=east]"));
            }
            this.s.box(3, 22, 30, deep, 22, 30, this.m("bed_sheet[print=red]"));
            // on top: rolled maps, a globe, a box
            this.s.rod(6, 97, 16, 6, 97, 34, 2.0, this.m("bed_card"));
            this.s.rod(9, 97, 18, 9, 97, 32, 1.6, this.paint("white"));
            this.globe(7, 95, 44);
        }

        private void globe(int x, int y, int z) {
            this.s.drum(x + 0.5, y, z + 0.5, y + 1, 4.0, 3.4, this.wood("walnut", 'y'));
            this.s.box(x, y + 2, z, x, y + 3, z, this.metal("brass"));
            int sea = this.paint("light_blue"), land = this.paint("lime"), ice = this.paint("white");
            double cy = y + 9.5;
            this.s.form(x - 7, y + 3, z - 7, x + 7, y + 16, z + 7, (px, py, pz) -> {
                double a = px - x, b = py + 0.5 - cy, c = pz - z;
                if (a * a + b * b + c * c > 38.0) {
                    return -1;
                }
                double turn = Math.atan2(c, a), up = b / 6.2;
                double v = Math.sin(turn * 2.0 + up * 2.0) + Math.sin(turn * 3.0 - up * 4.0 + 1.0) * 0.7 + Math.sin(up * 5.0) * 0.4;
                return Math.abs(up) > 0.86 ? ice : v > 0.55 ? land : sea;
            });
        }

        private void basket() {
            // grandmother's knitting: a wicker basket, balls of wool, two needles, and a sock begun
            int wicker = this.m("bed_wicker");
            double cx = 12.5, cz = 74.5;
            this.s.form(1, 0, 63, 24, 11, 86, (x, y, z) -> {
                double r = 9.0 + y * 0.18, a = x + 0.5 - cx, b = z + 0.5 - cz, q = Math.sqrt(a * a + b * b);
                return q <= r && (q > r - 1.3 || y == 0) ? wicker : -1;
            });
            this.s.form(1, 12, 63, 24, 12, 86, (x, y, z) -> {
                double a = x + 0.5 - cx, b = z + 0.5 - cz, q = Math.sqrt(a * a + b * b);
                return q <= 11.6 && q > 9.8 ? wicker : -1;
            });
            String[] wool = {"red", "white", "cyan", "orange", "purple"};
            double[][] balls = {{9, 9, 71, 4.4}, {17, 8, 74, 4.0}, {11, 9, 80, 4.2}, {14, 14, 76, 3.6}, {8, 14, 75, 3.2}};
            for (int i = 0; i < balls.length; i++) {
                this.s.ball(balls[i][0], balls[i][1], balls[i][2], balls[i][3], balls[i][3], balls[i][3], this.knit(wool[i]));
            }
            this.s.rod(12, 10, 72, 5, 27, 66, 0.72, this.metal("steel"));
            this.s.rod(13, 10, 78, 20, 28, 84, 0.72, this.metal("steel"));
            this.s.ball(5.5, 28.0, 66.5, 1.2, 1.2, 1.2, this.rubber("red"));
            this.s.ball(20.5, 29.0, 84.5, 1.2, 1.2, 1.2, this.rubber("red"));
            // one ball has rolled away and left its thread behind it
            this.s.ball(27.0, 3.4, 92.0, 3.5, 3.5, 3.5, this.knit("yellow"));
            for (int k = 0; k < 14; k++) {
                this.s.set(15 + k * 12 / 14, 0, 87 + k / 3 + (k % 5 == 0 ? 1 : 0), this.m("bed_yarn[color=yellow]"));
            }
        }

        // ------------------------------------------------------------------ the desk
        private void desk() {
            int x0 = DESK_X0, x1 = DESK_X1, z0 = DESK_Z0, z1 = DESK_Z1, top = DESK_TOP;
            int plank = this.wood("honey", 'x'), leg = this.wood("honey", 'y'), dark = this.wood("walnut", 'x');
            this.s.box(x0, top - 3, z0, x1, top - 1, z1, plank);
            this.s.box(x0, top - 3, z1, x1, top - 3, z1, dark);
            for (int z : new int[]{z0 + 2, z1 - 4}) {
                this.s.box(x0 + 2, 0, z, x0 + 4, top - 4, z + 2, leg);
            }
            this.s.box(x0 + 2, top - 9, z0 + 5, x0 + 4, top - 4, z1 - 5, plank);
            this.s.box(x0 + 5, top - 9, z0 + 1, x1 - 26, top - 4, z0 + 1, plank);
            // the drawers
            int bx = x1 - 25;
            this.s.box(bx, 2, z0 + 2, x1 - 1, top - 4, z1 - 3, leg);
            this.s.box(bx + 1, 0, z0 + 3, x1 - 2, 1, z1 - 5, dark);
            for (int k = 0; k < 3; k++) {
                int y = 3 + k * 10;
                this.s.box(bx + 1, y, z1 - 2, x1 - 2, y + 8, z1 - 2, plank);
                this.s.box(bx + 2, y + 1, z1 - 2, x1 - 3, y + 7, z1 - 2, this.wood("pine", 'x'));
                this.s.box(bx + 10, y + 4, z1 - 1, bx + 14, y + 5, z1 - 1, this.metal("brass"));
            }
            this.lamp();
            // the sketchbook, open: what has been drawn in it is a house and a sun
            this.s.box(88, top, 9, 112, top, 26, this.m("bed_sheet[print=white]"));
            this.s.box(100, top, 9, 100, top, 26, this.m("bed_sheet[print=fold]"));
            for (int[] d : new int[][]{{104, 14, 0}, {105, 14, 1}, {106, 14, 2}, {104, 15, 3}, {105, 15, 4}, {106, 15, 5}, {104, 16, 6}, {105, 16, 7}, {106, 16, 8}}) {
                this.s.set(d[0], top, d[1], this.m("bed_sheet[print=house" + d[2] + "]"));
            }
            // school books in a pile, and a pen case; a cup of pencils; what is left of a rubber
            this.book(118, top, 5, 9, 2, 12, "blue", 'y');
            this.book(118, top + 2, 6, 8, 2, 11, "red", 'y');
            this.book(119, top + 4, 5, 8, 1, 11, "green", 'y');
            int cup = this.tin("light_blue");
            this.s.form(86, top, 3, 92, top + 6, 9, (x, y, z) -> {
                double a = x - 89, b = z - 6, q = Math.sqrt(a * a + b * b);
                return q < 3.3 && (q > 2.2 || y == top) ? cup : -1;
            });
            this.pencil(88, top + 1, 5, 11, 'y', "red");
            this.pencil(90, top + 1, 5, 10, 'y', "green");
            this.pencil(89, top + 1, 7, 12, 'y', "yellow");
            this.pencil(91, top + 1, 7, 9, 'y', "blue");
            this.pencil(104, top, 28, 10, 'x', "orange");
            this.pencil(116, top, 22, 9, 'x', "purple");
            this.pencil(115, top, 24, 9, 'z' == 'x' ? 'z' : 'x', "cyan");
            this.s.box(128, top, 25, 130, top, 26, this.rubber("pink"));
            this.s.box(131, top, 25, 131, top, 26, this.rubber("blue"));
            // wax crayons in their open box, a few of them out
            String[] wax = {"yellow", "brown", "blue", "green", "red", "black", "pink", "white"};
            this.s.box(133, top, 14, 142, top, 21, this.card());
            this.s.box(133, top + 1, 14, 133, top + 1, 21, this.card());
            for (int i = 0; i < 8; i++) {
                this.wax(135, top + 1, 14 + i, 5, 'x', wax[i]);
                this.s.set(134, top + 1, 14 + i, this.card());
            }
            this.wax(110, top + 0, 6, 5, 'x', "red");
            this.wax(113, top, 29, 5, 'x', "green");
            // the tailor's tape, rolled up; on the night of the desk it hangs down to the floor
            this.s.drum(TAPE[0] + 0.5, top, 28.5, top, 1.9, 1.9, this.m("bed_tape_roll"));
            // under it: a basket for paper, a crumpled sheet that missed it
            this.s.form(92, 0, 8, 106, 13, 22, (x, y, z) -> {
                double r = 5.2 + y * 0.12, a = x + 0.5 - 99, b = z + 0.5 - 15, q = Math.sqrt(a * a + b * b);
                return q <= r && (q > r - 1.1 || y == 0) ? this.m("bed_wicker") : -1;
            });
            this.s.ball(99, 11, 15, 3.4, 2.8, 3.2, this.m("bed_crumple"));
            this.s.ball(96, 13, 13, 2.2, 2.0, 2.2, this.m("bed_crumple"));
            this.s.ball(110, 2.4, 24, 2.8, 2.5, 2.6, this.m("bed_crumple"));
        }

        /** The lamp of the desk: a foot, two arms, a shade like a bell. */
        private void lamp() {
            int tin = this.tin("green"), brass = this.metal("brass"), top = DESK_TOP;
            this.s.drum(134.5, top, 8.5, top + 1, 4.4, 4.0, tin);
            this.s.rod(134, top + 2, 8, 138, 58, 6, 0.9, brass);
            this.s.ball(138.5, 58.5, 6.5, 1.6, 1.6, 1.6, tin);
            this.s.rod(138, 59, 6, 124, 69, 12, 0.9, brass);
            this.s.ball(124.0, 69.0, 12.5, 1.9, 1.9, 1.9, tin);
            this.s.form(114, 56, 3, 134, 69, 23, (x, y, z) -> {
                double t = (68 - y) / 11.0, cx = 123.5 - t * 1.4, cz = 12.5 + t * 1.0, r = 2.0 + Math.pow(Math.max(0.0, t), 0.75) * 6.2;
                double a = x + 0.5 - cx, b = z + 0.5 - cz, q = Math.sqrt(a * a + b * b);
                return y <= 68 && y >= 57 && q <= r && q > r - 1.25 ? tin : -1;
            });
            this.s.ball(122.8, 60.5, 13.4, 2.4, 2.8, 2.4, this.glow("bulb"));
        }

        private void pencil(int x, int y, int z, int len, char axis, String color) {
            for (int i = 0; i < len; i++) {
                String part = i == 0 ? "end" : i == len - 1 ? "tip" : i == len - 2 ? "cone" : "body";
                this.s.set(x + (axis == 'x' ? i : 0), y + (axis == 'y' ? i : 0), z + (axis == 'z' ? i : 0), this.m("bed_pencil[axis=" + axis + ",color=" + color + ",part=" + part + "]"));
            }
        }

        private void wax(int x, int y, int z, int len, char axis, String color) {
            for (int i = 0; i < len; i++) {
                String part = i == len - 1 ? "tip" : i == 0 ? "end" : "body";
                this.s.set(x + (axis == 'x' ? i : 0), y + (axis == 'y' ? i : 0), z + (axis == 'z' ? i : 0), this.m("bed_wax[axis=" + axis + ",color=" + color + ",part=" + part + "]"));
            }
        }

        // ------------------------------------------------------------------ the chair, with what was worn today
        private void chair() {
            int leg = this.wood("cherry", 'y'), seat = this.wood("cherry", 'x');
            int x0 = 99, x1 = 120, z0 = 36, z1 = 55;
            for (int[] p : new int[][]{{x0, z0}, {x1 - 1, z0}, {x0, z1 - 1}, {x1 - 1, z1 - 1}}) {
                this.s.box(p[0], 0, p[1], p[0] + 1, p[1] == z0 ? 20 : 46, p[1] + 1, leg);
            }
            this.s.box(x0, 21, z0, x1, 22, z1, seat);
            this.s.box(x0 + 2, 10, z0, x1 - 2, 11, z0, seat);
            this.s.box(x0, 10, z0 + 2, x0, 11, z1 - 2, this.wood("cherry", 'z'));
            this.s.box(x1, 10, z0 + 2, x1, 11, z1 - 2, this.wood("cherry", 'z'));
            for (int y : new int[]{29, 36, 43}) {
                this.s.box(x0 + 2, y, z1, x1 - 2, y + 3, z1, seat);
            }
            // the jumper over its back: stripes, and two sleeves that hang nearly to the floor
            for (int x = x0 + 2; x <= x1 - 2; x++) {
                int drop = 26 + (int)Math.round(Math.sin(x * 0.7) * 1.2);
                for (int y = drop; y <= 48; y++) {
                    int wool = this.knit(Math.floorMod(y, 8) < 3 ? "white" : "red");
                    this.s.set(x, y, z1 + 1, wool);
                    if (y > 34) {
                        this.s.set(x, y, z1 - 1, wool);
                    }
                    if (y >= 47) {
                        this.s.box(x, y, z1 - 1, x, y, z1 + 1, wool);
                    }
                }
            }
            for (int side = 0; side < 2; side++) {
                double sx = side == 0 ? x0 + 0.5 : x1 + 0.5;
                for (int y = 9; y <= 46; y++) {
                    double sway = Math.sin(y * 0.16 + side) * 1.2 + (side == 0 ? -1.0 : 1.0) * Math.min(3.0, (46 - y) * 0.25);
                    int wool = y < 13 ? this.knit("white") : this.knit(Math.floorMod(y, 8) < 3 ? "white" : "red");
                    this.s.form((int)Math.floor(sx + sway - 2), y, z1 - 1, (int)Math.ceil(sx + sway + 2), y, z1 + 2, (x, yy, z) -> {
                        double a = x + 0.5 - sx - sway, b = z + 0.5 - (z1 + 1.0);
                        return a * a + b * b < 4.4 ? wool : -1;
                    });
                }
            }
            // trousers across the seat, one leg over its edge
            int jean = this.cloth("blue");
            this.s.box(x0 + 3, 23, z0 + 2, x0 + 9, 24, z1 - 3, jean);
            this.s.box(x0 + 11, 23, z0, x0 + 16, 24, z1 - 4, jean);
            for (int y = 11; y <= 24; y++) {
                this.s.box(x0 + 11, y, z0 - 1, x0 + 16, y, z0 - 1, y < 13 ? this.cloth("light_blue") : jean);
            }
            this.s.box(x0 + 3, 23, z1 - 6, x0 + 16, 25, z1 - 3, jean);
            this.s.box(x0 + 8, 25, z1 - 3, x0 + 11, 25, z1 - 3, this.metal("brass"));
        }

        // ------------------------------------------------------------------ the doll's house, shut for now
        private void house() {
            int wall = this.paint("pink"), trim = this.paint("white"), roof = this.paint("purple"), lit = this.glow("window"), inside = this.m("bed_dark");
            int x0 = 158, x1 = 191, z0 = 3, z1 = 21, mid = 174;
            this.s.box(x0 - 1, 0, z0, x1 + 1, 1, z1 + 5, this.wood("pine", 'x'));
            for (int x = x0 - 1; x <= x1 + 1; x++) {
                for (int z = z1 + 1; z <= z1 + 5; z++) {
                    this.s.set(x, 1, z, x > mid - 3 && x < mid + 4 ? this.paint("light_gray") : this.plush("lime"));
                }
            }
            this.s.box(x0, 2, z0, x1, 26, z1, wall);
            this.s.box(x0 + 1, 2, z0 + 1, x1 - 1, 25, z1 - 1, inside);
            for (int[] c : new int[][]{{x0, z1}, {x1, z1}, {x0, z0}, {x1, z0}}) {
                this.s.box(c[0], 2, c[1], c[0], 26, c[1], trim);
            }
            for (int y : new int[]{13, 26}) {
                this.s.box(x0 - 1, y, z0 - 1, x1 + 1, y, z1 + 1, trim);
            }
            // windows with crosses, a light behind each; the shutters are green
            for (int floor = 0; floor < 2; floor++) {
                for (int[] w : new int[][]{{x0 + 4, x0 + 9}, {x1 - 9, x1 - 4}}) {
                    int y = 4 + floor * 12;
                    this.s.box(w[0] - 1, y - 1, z1, w[1] + 1, y + 7, z1, trim);
                    this.s.box(w[0], y, z1, w[1], y + 6, z1, lit);
                    this.s.box(w[0], y + 3, z1, w[1], y + 3, z1, trim);
                    this.s.box(w[0] - 3, y - 1, z1 + 1, w[0] - 2, y + 7, z1 + 1, this.paint("green"));
                    this.s.box(w[1] + 2, y - 1, z1 + 1, w[1] + 3, y + 7, z1 + 1, this.paint("green"));
                    this.s.box(w[0] - 1, y - 2, z1 + 1, w[1] + 1, y - 2, z1 + 2, trim);
                    for (int x = w[0] - 1; x <= w[1] + 1; x++) {
                        this.s.set(x, y - 1, z1 + 2, this.plush(x % 3 == 0 ? "red" : x % 3 == 1 ? "lime" : "yellow"));
                    }
                }
            }
            // the door, a step before it, and over it a balcony
            this.s.box(mid - 3, 2, z1, mid + 3, 11, z1, trim);
            this.s.box(mid - 2, 2, z1, mid + 2, 10, z1, this.paint("cyan"));
            this.s.box(mid - 1, 7, z1, mid + 1, 9, z1, lit);
            this.s.set(mid + 1, 5, z1 + 1, this.metal("brass"));
            this.s.box(mid - 3, 2, z1 + 1, mid + 3, 2, z1 + 2, trim);
            this.s.box(mid - 5, 13, z1 + 1, mid + 5, 13, z1 + 4, trim);
            for (int x = mid - 5; x <= mid + 5; x += 2) {
                this.s.box(x, 14, z1 + 4, x, 16, z1 + 4, trim);
            }
            this.s.box(mid - 5, 17, z1 + 4, mid + 5, 17, z1 + 4, trim);
            this.s.box(mid - 5, 2, z1 + 4, mid - 5, 12, z1 + 4, trim);
            this.s.box(mid + 5, 2, z1 + 4, mid + 5, 12, z1 + 4, trim);
            this.s.box(mid - 2, 15, z1, mid + 2, 23, z1, lit);
            this.s.box(mid, 15, z1, mid, 23, z1, trim);
            // the roof, with a round window in its gable
            for (int k = 0; k <= 11; k++) {
                this.s.box(x0 - 2 + k, 27 + k, z0 - 1, x1 + 2 - k, 27 + k, z1 + 1, k == 11 ? trim : wall);
                this.s.box(x0 - 2 + k, 27 + k, z0 - 2, x0 - 1 + k, 27 + k, z1 + 2, roof);
                this.s.box(x1 + 1 - k, 27 + k, z0 - 2, x1 + 2 - k, 27 + k, z1 + 2, roof);
                if (k < 10) {
                    this.s.box(x0 + k, 27 + k, z0, x1 - k, 27 + k, z1, k < 10 ? inside : wall);
                }
                this.s.box(x0 - 2 + k, 27 + k, z1 + 1, x1 + 2 - k, 27 + k, z1 + 1, wall);
                this.s.box(x0 - 2 + k, 27 + k, z1 + 2, x0 - 1 + k, 27 + k, z1 + 2, trim);
                this.s.box(x1 + 1 - k, 27 + k, z1 + 2, x1 + 2 - k, 27 + k, z1 + 2, trim);
            }
            this.s.box(x0 + 9, 38, z0 - 2, x1 - 9, 38, z1 + 2, roof);
            this.s.form(mid - 3, 29, z1 + 1, mid + 4, 35, z1 + 1, (x, y, z) -> {
                double a = x - mid - 0.5, b = y - 32, q = a * a + b * b;
                return q < 5.0 ? lit : q < 12.0 ? trim : -1;
            });
            this.s.box(x1 - 8, 30, z0 + 5, x1 - 5, 43, z0 + 8, this.paint("red"));
            this.s.box(x1 - 9, 44, z0 + 4, x1 - 4, 44, z0 + 9, trim);
        }

        private void horse() {
            // a rocking horse with its head to the north-west; it stands still
            int body = this.paint("white"), spot = this.paint("light_gray"), saddle = this.cloth("red"), mane = this.plush("yellow"), rail = this.wood("cherry", 'z'), hoof = this.paint("brown");
            double cx = 184.0;
            this.s.form(174, 0, 26, 193, 4, 60, (x, y, z) -> {
                double t = (z - 43.0) / 17.0, base = t * t * 3.6;
                return (Math.abs(x + 0.5 - (cx - 5.0)) < 1.1 || Math.abs(x + 0.5 - (cx + 5.0)) < 1.1) && y >= base - 0.6 && y < base + 1.4 ? rail : -1;
            });
            this.s.box(179, 1, 37, 188, 1, 38, this.wood("cherry", 'x'));
            this.s.box(179, 1, 48, 188, 1, 49, this.wood("cherry", 'x'));
            for (int[] l : new int[][]{{179, 36, -2}, {188, 36, -2}, {179, 50, 2}, {188, 50, 2}}) {
                this.s.rod(l[0], 2, l[1] + l[2], l[0] + (l[0] < cx ? 1.6 : -1.6), 15, l[1] - l[2] * 0.6, 1.5, body);
                this.s.box(l[0] - 1, 2, l[1] + l[2] - 1, l[0] + 1, 3, l[1] + l[2] + 1, hoof);
            }
            this.s.form(178, 13, 32, 190, 24, 55, (x, y, z) -> {
                double a = (x + 0.5 - cx) / 4.8, b = (y + 0.5 - 18.5) / (4.6 + (z < 38 ? 0.6 : 0.0)), c = (z + 0.5 - 43.5) / 11.5;
                return a * a + b * b + c * c * c * c <= 1.0 ? chance(x / 3, y / 3, z / 3, 81) > 0.86 ? spot : body : -1;
            });
            this.s.rod(184, 20, 34, 184, 31, 28, 3.2, body);
            this.s.rod(184, 32, 28, 184, 28, 21, 2.5, body);
            this.s.ball(184.0, 28.0, 20.5, 2.2, 2.2, 1.8, spot);
            this.s.box(182, 35, 28, 182, 37, 29, body);
            this.s.box(185, 35, 28, 185, 37, 29, body);
            for (int k = 0; k < 14; k++) {
                this.s.box(183, 21 + k, 37 - k / 2, 184, 23 + k, 38 - k / 2, mane);
            }
            this.s.box(181, 32, 24, 181, 32, 25, this.paint("black"));
            this.s.box(186, 32, 24, 186, 32, 25, this.paint("black"));
            this.s.box(181, 29, 22, 186, 29, 23, saddle);
            this.s.rod(184, 21, 54, 184, 10, 59, 1.7, mane);
            this.s.form(178, 15, 40, 189, 25, 48, (x, y, z) -> this.s.get(x, y, z) != 0 || this.s.get(x, y - 1, z) == 0 && y < 23 ? -1 : y >= 22 && y <= 23 ? saddle : -1);
            this.s.box(180, 23, 40, 187, 23, 47, saddle);
            this.s.box(181, 24, 47, 186, 25, 48, saddle);
            this.s.box(178, 14, 42, 178, 22, 44, saddle);
            this.s.box(189, 14, 42, 189, 22, 44, saddle);
        }

        private void wardrobe() {
            int side = this.paint("light_blue"), trim = this.paint("white"), dark = this.m("bed_dark");
            int x0 = 171, x1 = 199, z0 = 62, z1 = 111;
            for (int[] p : new int[][]{{x0 + 1, z0 + 1}, {x0 + 1, z1 - 4}, {x1 - 4, z0 + 1}, {x1 - 4, z1 - 4}}) {
                this.s.box(p[0], 0, p[1], p[0] + 3, 3, p[1] + 3, this.wood("walnut", 'y'));
            }
            this.s.box(x0, 4, z0, x1, 100, z1, side);
            this.s.box(x0 + 3, 7, z0 + 2, x1, 96, z1 - 2, dark);
            this.s.box(x0 - 1, 4, z0 - 1, x1, 6, z1 + 1, trim);
            this.s.box(x0 - 1, 98, z0 - 1, x1, 99, z1 + 1, trim);
            this.s.box(x0 - 2, 100, z0 - 2, x1, 102, z1 + 2, trim);
            // two doors with sunk panels; between them a crack, and it is dark in there
            int mid = 86;
            for (int door = 0; door < 2; door++) {
                int a = door == 0 ? z0 + 2 : mid + 2, b = door == 0 ? mid - 1 : z1 - 2;
                this.s.box(x0 - 1, 8, a, x0 - 1, 96, b, side);
                for (int[] y : new int[][]{{12, 44}, {50, 92}}) {
                    this.s.box(x0 - 1, y[0], a + 3, x0 - 1, y[1], b - 3, trim);
                    this.s.box(x0 - 1, y[0] + 1, a + 4, x0 - 1, y[1] - 1, b - 4, 0);
                    this.s.box(x0, y[0] + 1, a + 4, x0, y[1] - 1, b - 4, this.groove("light_blue"));
                }
                // a painted flower on each upper panel
                int my = 71, mz = (a + b) / 2;
                for (int[] f : new int[][]{{0, 0, 0}, {1, 0, 1}, {-1, 0, 1}, {0, 1, 1}, {0, -1, 1}, {2, 0, 1}, {-2, 0, 1}, {0, 2, 1}, {0, -2, 1}, {-3, -1, 2}, {-4, 0, 2}, {-5, 0, 2}, {-6, 0, 2}, {-5, 1, 2}, {-5, 2, 2}, {-7, -1, 2}}) {
                    this.s.set(x0, my + f[0], mz + f[1], this.paint(f[2] == 0 ? "yellow" : f[2] == 1 ? "pink" : "lime"));
                }
                this.s.ball(x0 - 1.5, 48.0, (door == 0 ? b - 1 : a + 1) + 0.5, 1.4, 1.4, 1.4, this.metal("brass"));
            }
            this.s.box(x0 - 1, 8, mid, x0 + 3, 96, mid + 1, 0);
            // the sleeve of a coat was caught as it was shut
            this.s.box(x0 - 2, 16, mid, x0 - 1, 22, mid + 1, this.cloth("brown"));
            // on top of it a suitcase and a hat box
            this.s.box(x0 + 3, 103, 66, x1 - 6, 114, 88, this.m("bed_rubber[color=brown]"));
            this.s.box(x0 + 3, 103, 70, x0 + 3, 114, 71, this.metal("brass"));
            this.s.box(x0 + 3, 103, 83, x0 + 3, 114, 84, this.metal("brass"));
            this.s.box(x0 + 2, 109, 75, x0 + 2, 110, 79, this.wood("walnut", 'z'));
            this.s.drum(184.5, 103, 101.5, 111, 7.6, 7.6, this.paint("pink"));
            this.s.drum(184.5, 112, 101.5, 114, 8.2, 8.2, this.paint("white"));
        }

        private void eastWall() {
            // a giraffe to measure oneself by: its neck goes up the wall, and beside it are the marks of the years
            int hide = this.paint("yellow"), spot = this.paint("brown"), leaf = this.paint("lime"), white = this.paint("white");
            int x = W - 1;
            this.s.form(x, 5, 118, x, 78, 138, (px, y, z) -> {
                boolean leg = y < 26 && (z >= 121 && z <= 123 || z >= 132 && z <= 134), body = y >= 24 && y < 38 && z >= 120 && z <= 135 && !(y > 34 && z > 132), neck = y >= 36 && y < 68 && z >= 121 && z <= 124,
                    head = y >= 66 && y < 73 && z >= 118 && z <= 125 - (y - 66) / 3, ear = y >= 73 && y < 76 && z == 123, tail = y >= 22 && y < 34 && z == 137 - (y - 22) / 9;
                if (!(leg || body || neck || head || ear || tail)) {
                    return -1;
                }
                if (y == 5 || y == 6 || tail && y < 24) {
                    return spot;
                }
                if (head && y == 70 && z == 121) {
                    return this.paint("black");
                }
                return chance(y / 3, z / 2, 0, 91) > 0.62 && !head ? spot : hide;
            });
            this.s.box(x, 6, 140, x, 80, 145, white);
            for (int y = 10; y <= 78; y += 2) {
                this.s.box(x, y, 145 - (y % 10 == 0 ? 3 : 1), x, y, 145, this.paint(y % 10 == 0 ? "red" : "gray"));
            }
            for (int[] mark : new int[][]{{43, 0}, {47, 1}, {51, 2}, {56, 3}}) {
                // how tall one was, each birthday
                this.s.box(x, mark[0], 140, x, mark[0], 143, this.paint(new String[]{"blue", "green", "purple", "orange"}[mark[1]]));
            }
            for (int k = 0; k < 7; k++) {
                this.s.set(x, 7 + k % 3, 116 + k * 4, leaf);
            }
            // a ball, and boots by the door
            this.s.form(180, 0, 122, 195, 14, 137, (px, y, z) -> {
                double a = px + 0.5 - 187.5, b = y + 0.5 - 7.0, c = z + 0.5 - 129.5;
                if (a * a + b * b + c * c > 50.0) {
                    return -1;
                }
                int slice = Math.floorMod((int)Math.floor(Math.atan2(c, a) / (Math.PI / 3.0)), 6);
                return this.rubber(Math.abs(b) > 6.0 ? "white" : new String[]{"red", "white", "blue", "white", "yellow", "white"}[slice]);
            });
            this.boot(182, 152);
            this.boot(190, 154);
        }

        private void boot(int x, int z) {
            int red = this.rubber("red"), sole = this.rubber("black"), in = this.plush("white");
            this.s.box(x, 0, z, x + 5, 0, z + 12, sole);
            this.s.form(x, 1, z, x + 5, 15, z + 12, (px, y, pz) -> {
                boolean shaft = pz - z > 5 && pz - z <= 12, foot = y <= 5 - (z + 5 - pz) / 3 && !(y == 5 && (px == x || px == x + 5));
                if (!shaft && !foot) {
                    return -1;
                }
                if (shaft && y > 6 && px > x && px < x + 5 && pz > z + 6 && pz < z + 12) {
                    return y == 7 ? in : 0;
                }
                return y == 15 || y == 14 ? this.rubber("white") : red;
            });
        }

        private void chest() {
            // the chest of toys: its lid is up, and it is too full to shut
            int side = this.wood("pine", 'x'), end = this.wood("pine", 'z'), band = this.metal("steel");
            int x0 = 169, x1 = 197, z0 = 224, z1 = 245, y1 = 19;
            this.s.box(x0, 0, z0, x1, y1, z0 + 1, side);
            this.s.box(x0, 0, z1 - 1, x1, y1, z1, side);
            this.s.box(x0, 0, z0, x0 + 1, y1, z1, end);
            this.s.box(x1 - 1, 0, z0, x1, y1, z1, end);
            this.s.box(x0 + 2, 0, z0 + 2, x1 - 2, 9, z1 - 2, this.m("bed_dark"));
            for (int x : new int[]{x0 + 5, x1 - 5}) {
                this.s.box(x, 0, z0 - 1, x, y1, z0 - 1, band);
            }
            this.s.box(x0, y1 + 1, z1, x1, y1 + 20, z1 + 1, side);
            // the letters somebody painted on its front
            for (int k = 0; k < 4; k++) {
                int px = x0 + 8 + k * 4;
                this.s.box(px, 6, z0 - 1, px + 2, 11, z0 - 1, this.paint(new String[]{"red", "yellow", "blue", "green"}[k]));
                this.s.set(px + 1, 8 + k % 2 * 2, z0 - 1, side);
            }
            // a bear looks out, and a rabbit's ears; a drum, a kite's tail, blocks
            this.bear(177.5, 21.0, 235.0, "brown", 1.0);
            this.s.drum(190.5, 14, 233.5, 22, 5.4, 5.4, this.tin("red"));
            this.s.drum(190.5, 23, 233.5, 23, 5.4, 5.4, this.paint("white"));
            this.s.drum(190.5, 22, 233.5, 22, 5.9, 5.9, this.paint("yellow"));
            this.s.rod(184, 14, 241, 183, 33, 241, 1.4, this.plush("light_gray"));
            this.s.rod(187, 14, 241, 189, 32, 241, 1.4, this.plush("light_gray"));
            this.s.box(171, 10, 226, 183, 14, 231, this.plush("cyan"));
            this.cube(172, 15, 227, 1);
            this.cube(179, 15, 226, 5);
        }

        /** The head and breast of a plush bear, looking north. */
        private void bear(double x, double y, double z, String color, double k) {
            int fur = this.plush(color), pale = this.plush("white"), black = this.paint("black");
            this.s.ball(x, y - 6 * k, z, 6.4 * k, 6.0 * k, 5.6 * k, fur);
            this.s.ball(x, y + 2 * k, z - 0.5, 5.2 * k, 4.8 * k, 4.8 * k, fur);
            this.s.ball(x - 4.2 * k, y + 6.2 * k, z, 2.0 * k, 2.0 * k, 1.3 * k, fur);
            this.s.ball(x + 4.2 * k, y + 6.2 * k, z, 2.0 * k, 2.0 * k, 1.3 * k, fur);
            this.s.ball(x, y + 0.6 * k, z - 4.6 * k, 2.4 * k, 1.9 * k, 1.8 * k, pale);
            int fz = (int)Math.floor(z - 6.4 * k);
            this.s.box((int)Math.floor(x - 0.5), (int)Math.floor(y + 1.2 * k), fz, (int)Math.floor(x + 0.4), (int)Math.floor(y + 1.2 * k), fz, black);
            int ez = (int)Math.floor(z - 5.0 * k);
            this.s.set((int)Math.floor(x - 2.4 * k), (int)Math.floor(y + 3.2 * k), ez, black);
            this.s.set((int)Math.floor(x + 2.2 * k), (int)Math.floor(y + 3.2 * k), ez, black);
        }

        private void southShelf() {
            // a low shelf along the south wall, where the soft animals sit in a row and look at the room
            int side = this.wood("pine", 'y'), board = this.wood("pine", 'x');
            int x0 = 88, x1 = 158, z0 = 235;
            for (int x : new int[]{x0, 111, 134, x1 - 1}) {
                this.s.box(x, 0, z0, x + 1, 25, L - 2, side);
            }
            this.s.box(x0, 0, L - 2, x1, 25, L - 1, board);
            for (int y : new int[]{0, 12, 24}) {
                this.s.box(x0, y, z0, x1, y + 1, L - 2, board);
            }
            this.s.box(x0 - 1, 26, z0 - 1, x1 + 1, 26, L - 1, board);
            // below: boxes of tin, a stack of plates of music, a puzzle, more books
            this.s.box(91, 2, 237, 101, 8, 246, this.tin("yellow"));
            this.s.box(91, 9, 237, 101, 9, 246, this.tin("red"));
            this.s.box(104, 2, 237, 109, 10, 246, this.card());
            for (int k = 0; k < 6; k++) {
                this.book(113 + k * 3, 2, 237, 3, 9 - k % 3, 9, COVERS[k * 5 % 12], 'x');
            }
            this.s.box(137, 2, 238, 154, 4, 246, this.paint("cyan"));
            this.s.box(138, 5, 238, 153, 6, 246, this.paint("orange"));
            for (int k = 0; k < 5; k++) {
                this.cube(91 + k * 4, 14, 238 + k % 2, k);
            }
            this.s.drum(121.5, 14, 241.5, 15, 5.0, 5.0, this.paint("red"));
            this.s.drum(121.5, 16, 241.5, 17, 4.2, 4.2, this.paint("yellow"));
            this.s.drum(121.5, 18, 241.5, 19, 3.4, 3.4, this.paint("green"));
            this.s.drum(121.5, 20, 241.5, 21, 2.6, 2.6, this.paint("blue"));
            this.s.box(137, 14, 237, 150, 21, 245, this.wood("cherry", 'x'));
            this.s.box(139, 16, 236, 148, 19, 236, this.cloth("brown"));
            // the soft ones: an elephant, a hare, a bear, a penguin
            int grey = this.plush("light_blue"), rose = this.plush("pink");
            this.s.ball(98.0, 34.0, 242.0, 7.6, 7.4, 6.2, grey);
            this.s.ball(98.0, 43.0, 239.5, 6.0, 5.6, 5.2, grey);
            this.s.ball(90.5, 43.5, 241.0, 3.6, 5.0, 1.2, grey);
            this.s.ball(105.5, 43.5, 241.0, 3.6, 5.0, 1.2, grey);
            this.s.ball(90.5, 43.3, 240.2, 2.2, 3.4, 1.0, rose);
            this.s.ball(105.5, 43.3, 240.2, 2.2, 3.4, 1.0, rose);
            this.s.rod(98, 42, 234, 98, 34, 232, 1.5, grey);
            this.s.rod(98, 34, 232, 100, 31, 231, 1.2, grey);
            this.s.ball(93.5, 28.5, 236.5, 2.6, 2.4, 3.2, grey);
            this.s.ball(102.5, 28.5, 236.5, 2.6, 2.4, 3.2, grey);
            this.s.set(95, 45, 234, this.paint("black"));
            this.s.set(100, 45, 234, this.paint("black"));
            int hare = this.plush("white");
            this.s.ball(120.0, 32.0, 242.0, 5.0, 5.8, 4.4, hare);
            this.s.ball(120.0, 40.0, 241.0, 4.2, 4.0, 3.8, hare);
            this.s.rod(118, 43, 242, 116, 54, 243, 1.3, hare);
            this.s.rod(121, 43, 242, 124, 50, 243, 1.3, hare);
            this.s.rod(124, 50, 243, 128, 48, 241, 1.2, hare);
            this.s.ball(116.5, 28.4, 238.5, 1.9, 1.7, 3.0, hare);
            this.s.ball(123.5, 28.4, 238.5, 1.9, 1.7, 3.0, hare);
            this.s.set(118, 41, 237, this.paint("black"));
            this.s.set(121, 41, 237, this.paint("black"));
            this.s.box(119, 39, 236, 120, 39, 236, rose);
            this.bear(136.0, 38.0, 242.0, "orange", 0.95);
            int black = this.plush("black");
            this.s.ball(151.0, 33.0, 242.0, 4.6, 7.0, 4.2, black);
            this.s.ball(151.0, 32.0, 239.8, 3.4, 5.6, 2.8, hare);
            this.s.ball(151.0, 41.5, 241.5, 3.6, 3.4, 3.4, black);
            this.s.box(150, 40, 237, 151, 41, 237, this.paint("orange"));
            this.s.box(147, 27, 237, 149, 27, 240, this.paint("orange"));
            this.s.box(152, 27, 237, 154, 27, 240, this.paint("orange"));
            this.s.set(149, 42, 237, hare);
            this.s.set(152, 42, 237, hare);
        }

        // ------------------------------------------------------------------ the town
        private void mat() {
            // the town stands on a mat with streets printed on it
            int grass = this.cloth("lime"), road = this.cloth("light_gray"), line = this.cloth("white"), rim = this.cloth("green"), water = this.cloth("light_blue");
            for (int x = TOWN_X0; x <= TOWN_X1; x++) {
                for (int z = TOWN_Z0; z <= TOWN_Z1; z++) {
                    int what = grass;
                    if (x == TOWN_X0 || x == TOWN_X1 || z == TOWN_Z0 || z == TOWN_Z1) {
                        what = rim;
                    }
                    double px = (x - 88) / 7.0, pz = (z - 206) / 4.6;
                    if (px * px + pz * pz < 1.0) {
                        what = water;
                    }
                    boolean street = z >= 190 && z <= 194 || x >= 98 && x <= 102 && z > 174 || x >= 128 && x <= 132 && z > 174;
                    if (street && x > TOWN_X0 && x < TOWN_X1 && z > TOWN_Z0 && z < TOWN_Z1) {
                        what = road;
                        boolean dash = z == 192 && Math.floorMod(x, 6) < 3 && !(x >= 97 && x <= 103) && !(x >= 127 && x <= 133) || (x == 100 || x == 130) && Math.floorMod(z, 6) < 3 && !(z >= 189 && z <= 195);
                        boolean stripe = (z == 188 || z == 196) && false;
                        if (dash || stripe) {
                            what = line;
                        }
                    }
                    double sx = x - 112.5, sz = z - 205.5;
                    if (Math.abs(sx) < 9.0 && Math.abs(sz) < 8.0) {
                        what = this.cloth("yellow");
                    }
                    this.s.set(x, -1, z, what);
                }
            }
        }

        /** A wooden toy block two high and two wide, with a picture on its faces. */
        private void cube(int x, int y, int z, int pic) {
            for (int k = 0; k < 8; k++) {
                int a = k & 1, b = k >> 1 & 1, c = k >> 2 & 1;
                this.s.set(x + a, y + b, z + c, this.m("bed_cube[cx=" + a + ",cy=" + b + ",cz=" + c + ",pic=" + Math.floorMod(pic, 8) + "]"));
            }
        }

        /** A house of the town: walls of painted wood, a lit window or two, a roof that comes to a ridge. */
        private void home(int x, int z, int w, int d, int high, String wall, String roof, boolean along) {
            int body = this.paint(wall), trim = this.paint("white"), top = this.paint(roof), lit = this.glow("window"), pane = this.m("bed_pane");
            this.s.box(x, 0, z, x + w - 1, high - 1, z + d - 1, body);
            this.s.box(x + 1, 0, z + 1, x + w - 2, high - 2, z + d - 2, 0);
            // a door in the side that looks to the street, windows in the others
            int street = z + d - 1 < 190 ? z + d - 1 : z;
            int mid = x + w / 2;
            this.s.box(mid, 0, street, mid, 1, street, 0);
            this.s.box(mid - 1, 0, street, mid - 1, 2, street, trim);
            this.s.box(mid + 1, 0, street, mid + 1, 2, street, trim);
            this.s.set(mid, 2, street, trim);
            for (int wx = x + 1; wx <= x + w - 2; wx += 3) {
                if (Math.abs(wx - mid) > 1) {
                    this.s.set(wx, 1, street, lit);
                }
                if (high > 6) {
                    this.s.set(wx, 5, street, lit);
                }
                this.s.set(wx, 1, street == z ? z + d - 1 : z, pane);
            }
            for (int wz = z + 2; wz <= z + d - 3; wz += 3) {
                this.s.set(x, 1, wz, pane);
                this.s.set(x + w - 1, 1, wz, pane);
            }
            int half = (along ? d : w) / 2 + 1;
            for (int k = 0; k <= half; k++) {
                int y = high + k;
                if (along) {
                    if (z - 1 + k > z + d - k) {
                        break;
                    }
                    this.s.box(x, y, z - 1 + k, x + w - 1, y, z + d - k, body);
                    this.s.box(x + 1, y, z + k, x + w - 2, y, z + d - 1 - k, 0);
                    this.s.box(x - 1, y, z - 1 + k, x + w, y, z - 1 + k, top);
                    this.s.box(x - 1, y, z + d - k, x + w, y, z + d - k, top);
                } else {
                    if (x - 1 + k > x + w - k) {
                        break;
                    }
                    this.s.box(x - 1 + k, y, z, x + w - k, y, z + d - 1, body);
                    this.s.box(x + k, y, z + 1, x + w - 1 - k, y, z + d - 2, 0);
                    this.s.box(x - 1 + k, y, z - 1, x - 1 + k, y, z + d, top);
                    this.s.box(x + w - k, y, z - 1, x + w - k, y, z + d, top);
                }
            }
        }

        private void tree(int x, int z, int high, String green) {
            this.s.box(x, 0, z, x, 1, z, this.wood("walnut", 'y'));
            int leaf = this.paint(green);
            for (int k = 0; k < high; k++) {
                double r = (high - k) * 0.42 + (k % 3 == 0 ? 0.7 : 0.0);
                this.s.drum(x + 0.5, 2 + k, z + 0.5, 2 + k, r, r, leaf);
            }
        }

        private void town() {
            this.home(76, 176, 9, 8, 5, "red", "blue", true);
            this.home(88, 177, 7, 9, 7, "yellow", "red", false);
            this.home(105, 177, 9, 8, 5, "light_blue", "orange", true);
            this.home(117, 176, 8, 10, 8, "white", "green", false);
            this.home(135, 177, 8, 8, 5, "pink", "purple", true);
            this.home(145, 176, 7, 9, 6, "lime", "red", false);
            this.home(76, 198, 8, 7, 4, "orange", "green", true);
            this.home(134, 199, 9, 8, 6, "cyan", "yellow", false);
            this.home(145, 198, 7, 9, 5, "white", "blue", false);
            // the tower of toy blocks, with a spire
            for (int k = 0; k < 5; k++) {
                this.cube(122, k * 2, 199, k * 3 + 1);
                this.cube(124, k * 2, 199, k * 3 + 2);
                this.cube(122, k * 2, 201, k * 3 + 3);
                this.cube(124, k * 2, 201, k * 3 + 4);
            }
            for (int k = 0; k < 7; k++) {
                this.s.drum(124.0, 10 + k, 201.0, 10 + k, 3.4 - k * 0.46, 3.4 - k * 0.46, this.paint("red"));
            }
            this.s.box(123, 17, 200, 123, 19, 200, this.metal("brass"));
            this.s.box(124, 18, 200, 125, 19, 200, this.cloth("yellow"));
            // trees, a pond with a boat of paper
            for (int[] t : new int[][]{{86, 187, 5}, {97, 186, 6}, {115, 187, 5}, {127, 187, 7}, {144, 187, 5}, {80, 209, 6}, {96, 212, 5}, {104, 213, 4}, {126, 211, 6}, {142, 211, 5}, {97, 199, 5}, {151, 211, 4}}) {
                this.tree(t[0], t[1], t[2], (t[0] + t[1]) % 2 == 0 ? "green" : "lime");
            }
            this.s.box(86, 0, 205, 89, 0, 206, this.m("bed_crumple"));
            this.s.set(87, 1, 205, this.m("bed_crumple"));
            this.s.set(88, 1, 206, this.m("bed_crumple"));
            // lamps along the street
            for (int x = 82; x <= 148; x += 11) {
                for (int z : new int[]{189, 195}) {
                    if (x >= 97 && x <= 103 || x >= 127 && x <= 133 || this.s.get(x, 0, z) != 0) {
                        continue;
                    }
                    this.s.box(x, 0, z, x, 3, z, this.m("bed_pin"));
                    this.s.set(x, 4, z, this.m("bed_street_lamp"));
                }
            }
            this.clock();
            // the halt by the railway: a platform, a roof on two posts
            this.s.box(104, 0, 218, 121, 0, 219, this.paint("light_gray"));
            this.s.box(106, 1, 218, 106, 4, 218, this.paint("green"));
            this.s.box(119, 1, 218, 119, 4, 218, this.paint("green"));
            this.s.box(104, 5, 217, 121, 5, 219, this.paint("red"));
            this.s.box(105, 6, 218, 120, 6, 218, this.paint("red"));
        }

        /** The alarm clock that stands in the square: the town goes by it. Its hands are drawn by the game; they tell how much of the night is left. */
        private void clock() {
            int body = this.tin("cyan"), face = this.paint("white"), brass = this.metal("brass"), cx = CLOCK[0], cy = CLOCK[1], z0 = CLOCK[2];
            this.s.form(cx - 7, cy - 7, z0, cx + 7, cy + 7, z0 + 5, (x, y, z) -> {
                double a = x - cx, b = y - cy, q = Math.sqrt(a * a + b * b);
                if (q > 6.6 - (z == z0 + 5 ? 1.2 : 0.0)) {
                    return -1;
                }
                return z == z0 ? q > 5.4 ? body : -1 : z == z0 + 1 && q <= 5.4 ? face : body;
            });
            this.s.set(cx, cy, z0, this.m("bed_clock[facing=north]"));
            this.s.box(cx - 5, 0, z0 + 1, cx - 4, 1, z0 + 2, brass);
            this.s.box(cx + 4, 0, z0 + 1, cx + 5, 1, z0 + 2, brass);
            this.s.ball(cx - 3.6, cy + 8.0, z0 + 3.0, 2.8, 2.2, 2.4, brass);
            this.s.ball(cx + 4.6, cy + 8.0, z0 + 3.0, 2.8, 2.2, 2.4, brass);
            this.s.box(cx, cy + 7, z0 + 2, cx, cy + 10, z0 + 2, this.metal("steel"));
            this.s.box(cx - 1, cy + 10, z0 + 2, cx + 1, cy + 10, z0 + 3, this.metal("steel"));
        }

        private void camp() {
            // the camp of the tin soldiers lies in the light: a tent of a handkerchief, a drum for a table, their box
            int hank = this.cloth("white"), edge = this.cloth("red");
            for (int k = 0; k < 6; k++) {
                for (int z = 150; z <= 158; z++) {
                    boolean rim = z == 150 || z == 158 || k == 0;
                    this.s.set(121 + k, k, z, rim ? edge : hank);
                    this.s.set(132 - k, k, z, rim ? edge : hank);
                }
            }
            this.s.box(126, 6, 150, 127, 6, 158, edge);
            this.s.box(126, 0, 150, 126, 5, 150, this.wood("pine", 'y'));
            this.s.box(126, 0, 158, 126, 5, 158, this.wood("pine", 'y'));
            this.s.drum(115.5, 0, 157.5, 1, 2.2, 2.2, this.tin("blue"));
            this.s.drum(115.5, 2, 157.5, 2, 2.3, 2.3, this.paint("white"));
            int box = this.tin("green"), lid = this.tin("yellow");
            this.s.box(136, 0, 148, 146, 0, 153, box);
            this.s.box(136, 1, 148, 146, 3, 148, box);
            this.s.box(136, 1, 153, 146, 3, 153, box);
            this.s.box(136, 1, 148, 136, 3, 153, box);
            this.s.box(146, 1, 148, 146, 3, 153, box);
            this.s.box(136, 4, 148, 146, 4, 153, lid);
            // the flag
            this.s.box(134, 0, 156, 134, 9, 156, this.wood("pine", 'y'));
            this.s.box(135, 7, 156, 138, 9, 156, this.cloth("blue"));
            this.s.set(136, 8, 156, this.cloth("yellow"));
            // and the bucket somebody has turned over: bricks of all colours
            this.s.set(BUCKET[0], BUCKET[1], BUCKET[2], this.m("bed_bucket"));
        }

        private void scattered() {
            // books left on the floor: a pile, and one laid face down like a tent
            this.book(168, 0, 70 - 14, 1, 1, 1, "red", 'y');
            this.s.set(168, 0, 56, 0);
            this.book(38, 0, 60, 12, 2, 9, "red", 'y');
            this.book(39, 2, 61, 10, 3, 8, "cyan", 'y');
            this.book(38, 5, 61, 11, 2, 8, "yellow", 'y');
            int cover = this.m("bed_cover[color=blue,gilt=false]"), leafs = this.pages('x');
            for (int k = 0; k < 8; k++) {
                this.s.box(164 + k, k, 146, 164 + k, k, 157, cover);
                this.s.box(179 - k, k, 146, 179 - k, k, 157, cover);
                if (k > 0) {
                    this.s.box(165 + k - 1, k - 1, 147, 165 + k - 1, k - 1, 156, leafs);
                    this.s.box(178 - k + 1, k - 1, 147, 178 - k + 1, k - 1, 156, leafs);
                }
            }
            this.s.box(171, 8, 146, 172, 8, 157, this.m("bed_cover[color=blue,gilt=true]"));
            // toy blocks by the carpet, and a row of dominoes that somebody set up and did not push
            this.cube(48, 0, 88, 2);
            this.cube(51, 0, 90, 5);
            this.cube(49, 2, 88, 7);
            this.cube(46, 0, 112, 0);
            this.cube(166, 0, 120, 4);
            this.cube(168, 0, 117, 6);
            for (int k = 0; k < 16; k++) {
                double a = k / 15.0 * Math.PI * 0.9;
                this.s.set(78 + (int)Math.round(Math.sin(a) * 9.0), 0, 144 + (int)Math.round(k * 1.4), this.m("bed_domino[facing=" + (k < 4 || k > 12 ? "north" : "north") + ",pips=" + k % 7 + "]"));
            }
            // pencils and wax on the floor
            this.pencil(60, 0, 148, 10, 'x', "blue");
            this.wax(150, 0, 143, 5, 'x', "yellow");
            // slippers by the bed
            this.shoe(56, 176, "light_blue", true);
            this.shoe(57, 198, "light_blue", true);
            // a rug by the bed for bare feet
        }

        private void frame(int side, int a, int y, int w, int h, String rim) {
            int wood = rim.isEmpty() ? -1 : this.wood(rim, 'y');
            for (int k = 0; k < w; k++) {
                for (int v = 0; v < h; v++) {
                    boolean edge = k == 0 || v == 0 || k == w - 1 || v == h - 1;
                    int x = side == 0 ? 0 : side == 1 ? W - 1 : a + k, z = side == 2 ? 0 : side == 3 ? L - 1 : a + k;
                    this.s.set(x, y + v, z, edge && wood >= 0 ? wood : this.paint("white"));
                }
            }
        }

        private void pictures() {
            // over the south shelf hangs a chart of the moon: how it grows and how it goes
            this.frame(3, 96, 62, 56, 26, "walnut");
            int night = this.paint("blue"), moon = this.paint("yellow"), pale = this.paint("light_blue");
            this.s.box(97, 63, L - 1, 150, 86, L - 1, night);
            for (int k = 0; k < 5; k++) {
                int cx = 103 + k * 10, phase = k;
                double shift = (k - 2) * 2.6;
                this.s.form(cx - 4, 70, L - 1, cx + 4, 80, L - 1, (x, y, z) -> {
                    double a = x - cx, b = y - 75, c = a - shift * 1.5;
                    boolean disc = a * a + b * b < 17.0;
                    return !disc ? -1 : phase == 2 || c * c + b * b > 17.0 ? moon : pale;
                });
            }
            for (int k = 0; k < 20; k++) {
                this.s.set(98 + (int)(chance(k, 0, 0, 95) * 52), 64 + (int)(chance(k, 1, 0, 95) * 22), L - 1, k % 3 == 0 ? this.paint("white") : pale);
            }
            // over the basket: drawings held with tape
            String[][] sketch = {
                {"bbbbbbbbbbbb", "b....y.....b", "b...yyy....b", "b....y.....b", "b..........b", "b...rrr....b", "b..rrrrr...b", "b..wbwbw...b", "b..wwbww...b", "bgggggggggb.", "bbbbbbbbbbbb"},
                {"bbbbbbbbbbbb", "b..........b", "b.o......o.b", "b.oo....oo.b", "b.oooooooo.b", "b.okooookoob", "b.oooppooo.b", "b..oooooo..b", "b..........b", "b..........b", "bbbbbbbbbbbb"},
            };
            for (int i = 0; i < sketch.length; i++) {
                for (int v = 0; v < sketch[i].length; v++) {
                    for (int u = 0; u < 12; u++) {
                        char c = sketch[i][v].charAt(u);
                        String color = switch (c) {
                            case 'y' -> "yellow";
                            case 'r' -> "red";
                            case 'g' -> "lime";
                            case 'o' -> "orange";
                            case 'k' -> "black";
                            case 'p' -> "pink";
                            default -> "white";
                        };
                        boolean ink = c == 'b' && i == 0 && v > 6 && v < 9;
                        this.s.set(0, 72 - v + i * 5, 66 + i * 17 + (11 - u), this.paint(ink ? "brown" : color));
                    }
                }
                this.s.box(0, 73 + i * 5, 71 + i * 17, 0, 73 + i * 5, 72 + i * 17, this.paint("light_gray"));
            }
            // over the bed: a shelf no wider than a hand, and on it a night of paper stars on threads
            for (int k = 0; k < 7; k++) {
                int z = 160 + k * 9, y = 92 + (int)(chance(k, 0, 0, 97) * 14);
                this.s.box(6, y + 3, z, 6, H - 1, z, this.m("bed_yarn_up[color=white]"));
                int star = this.paint(k % 2 == 0 ? "yellow" : "white");
                for (int[] d : new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {0, 2}, {2, 0}, {-2, 0}, {0, -2}, {1, 1}, {-1, 1}}) {
                    this.s.set(6, y + d[1], z + d[0], star);
                }
            }
        }
    }
}
