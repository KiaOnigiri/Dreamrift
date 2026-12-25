package com.windykindy49.dreamrift.bed.room;

/** What is painted on the walls of other children's rooms. Some mother or father did it one summer, and took pains. */
final class Walls {
    private static final String PLANK = "@bed_wood[tone=walnut,axis=y]", PLANK2 = "@bed_wood[tone=cherry,axis=y]", RAIL = "@bed_wood[tone=honey,axis=*]", PINE = "@bed_wood[tone=pine,axis=y]", HONEY = "@bed_wood[tone=honey,axis=y]",
        STEEL = "@bed_metal[kind=steel]", BRASS = "@bed_metal[kind=brass]", ROPE = "@bed_knit[color=yellow]", TIN = "@bed_tin[color=light_gray]";

    private Walls() {
    }

    private static double noise(double a, double b, int seed) {
        int i = (int)Math.floor(a), j = (int)Math.floor(b);
        double u = a - i, v = b - j;
        u = u * u * (3.0 - 2.0 * u);
        v = v * v * (3.0 - 2.0 * v);
        double p = Sheet.chance(i, j, 0, seed) * (1.0 - u) + Sheet.chance(i + 1, j, 0, seed) * u, q = Sheet.chance(i, j + 1, 0, seed) * (1.0 - u) + Sheet.chance(i + 1, j + 1, 0, seed) * u;
        return p * (1.0 - v) + q * v;
    }

    /** {@code side}: 0 the west wall (over the bed), 1 the east, 2 the north (with the window), 3 the south. West and east are counted from the north, north and south from the west. */
    static void paint(Theme t, Mural m, int side, int seed) {
        switch (t) {
            case PIRATES -> pirates(m, side, seed);
            case SPACE -> space(m, side, seed);
            case CASTLE -> castle(m, side, seed);
            case DINOS -> dinos(m, side, seed);
            case DACHA -> dacha(m, side, seed);
        }
    }

    private static void cloud(Mural m, double a, double y, double k, String ink) {
        m.disc(a, y, 5.0 * k, 2.4 * k, ink).disc(a - 4.0 * k, y - 0.6 * k, 3.6 * k, 1.8 * k, ink).disc(a + 4.6 * k, y - 0.4 * k, 4.0 * k, 1.9 * k, ink).disc(a + 1.4 * k, y + 1.8 * k, 3.2 * k, 2.2 * k, ink);
    }

    // ------------------------------------------------------------------ the sea
    private static void pirates(Mural m, int side, int seed) {
        m.fill((a, y) -> y > 62 + noise(a * 0.08, 3, seed + 1) * 6 ? "blue" : y > 48 + noise(a * 0.06, 1, seed + 2) * 6 ? "light_blue" : "cyan");
        for (int k = 0; k < 4; k++) {
            cloud(m, 12 + k * 32 + side * 9, 56 + (k * 7 + side * 5) % 11, 1.0 + k % 2 * 0.4, "white");
        }
        // gulls
        for (int k = 0; k < 5; k++) {
            int a = 9 + (k * 41 + side * 17) % (m.wide - 18), y = 48 + (k * 13 + side * 7) % 14;
            m.line(a - 3, y + 1.6, a, y, 1.0, "white").line(a, y, a + 3, y + 1.6, 1.0, "white");
        }
        double far = 37.0;
        if (side == 0) {
            // the sun goes into the sea over the bed; a ship before it
            m.disc(66, 42, 12, 12, "orange").disc(66, 42, 9, 9, "yellow");
            ship(m, 92, 36);
        } else if (side == 1) {
            island(m, 62, 36, 22);
            island(m, 112, 36, 10);
        } else if (side == 2) {
            // a lighthouse by the window
            m.box(107, 36, 113, 60, "white").box(107, 42, 113, 46, "red").box(107, 52, 113, 56, "red").box(105, 61, 115, 62, "gray").box(107, 63, 113, 67, "yellow").poly("red", 105, 68, 116, 68, 110.5, 73).disc(110, 35, 9, 4, "gray");
        } else {
            island(m, 28, 36, 14);
            // a whale that has come up to look
            m.disc(84, 36, 13, 7, "blue").disc(92, 37, 5, 5, "blue").poly("blue", 70, 38, 62, 45, 66, 38, 60, 34).line(90, 43, 90, 50, 1.4, "white").line(90, 50, 86, 53, 1.4, "white").line(90, 50, 94, 53, 1.4, "white").dot(91, 38, "white").box(82, 30, 95, 32, "white");
        }
        m.box(0, 24, m.wide - 1, 42, (a, y) -> {
            double back = far + Math.sin(a * 0.21 + side) * 1.1, front = 31.0 + Math.sin(a * 0.15 + side * 2.0) * 1.7;
            return y < front ? y > front - 1.2 && Math.sin(a * 0.15 + side * 2.0) > 0.1 ? "white" : "blue" : y < back ? y > back - 1.0 && Math.sin(a * 0.21 + side) > 0.3 ? "white" : "cyan" : null;
        });
        // the ship's side: planks, a rope along the top, and iron rings
        m.box(0, 0, m.wide - 1, 21, (a, y) -> Math.floorMod(a, 7) == 0 ? "brown" : Math.floorMod(Math.floorDiv(a, 7) * 5 + side, 3) == 0 ? PLANK2 : PLANK);
        m.box(0, 20, m.wide - 1, 21, (a, y) -> RAIL);
        m.box(0, 22, m.wide - 1, 23, (a, y) -> Math.floorMod(a + y, 3) == 0 ? "@bed_knit[color=white]" : ROPE);
        for (int a = 10; a < m.wide; a += 28) {
            m.disc(a + 0.5, 15.5, 2.6, 2.6, STEEL).disc(a + 0.5, 15.5, 1.4, 1.4, PLANK);
        }
    }

    private static void ship(Mural m, int a, int y) {
        m.poly("brown", a - 13, y + 7, a - 9, y - 2, a + 10, y - 2, a + 15, y + 8, a + 10, y + 5, a - 8, y + 5).line(a - 12, y + 2, a + 12, y + 2, 1.0, "yellow");
        for (int k = 0; k < 4; k++) {
            m.dot(a - 7 + k * 5, y, "black");
        }
        m.line(a - 6, y + 5, a - 6, y + 24, 1.0, "brown").line(a + 4, y + 5, a + 4, y + 28, 1.0, "brown");
        m.poly("white", a - 12, y + 8, a - 1, y + 8, a - 3, y + 21, a - 10, y + 21).poly("white", a - 1, y + 9, a + 12, y + 9, a + 9, y + 25, a + 1, y + 25);
        m.box(a + 1, y + 14, a + 8, y + 19, "black").box(a + 2, y + 16, a + 3, y + 17, "white").box(a + 6, y + 16, a + 7, y + 17, "white");
        m.poly("red", a + 4, y + 28, a + 11, y + 30, a + 4, y + 32);
    }

    private static void island(Mural m, int a, int y, int wide) {
        m.disc(a, y, wide, 5, "yellow").disc(a + 1, y + 1, wide * 0.7, 6, "lime");
        for (int k = -1; k <= (wide > 12 ? 1 : 0); k++) {
            double x = a + k * wide * 0.4, top = y + 17 + k * 3;
            m.line(x, y + 2, x + 2, top, 1.5, "brown");
            for (int i = 0; i < 5; i++) {
                double turn = 0.35 + i * 0.6;
                m.line(x + 2, top, x + 2 + Math.cos(turn) * 7, top + Math.sin(turn) * 3.4 - 1.0, 1.5, "green").line(x + 2 + Math.cos(turn) * 7, top + Math.sin(turn) * 3.4 - 1.0, x + 2 + Math.cos(turn) * 9, top + Math.sin(turn) * 1.4 - 3.4, 1.2, "green");
            }
        }
    }

    // ------------------------------------------------------------------ among the stars
    private static void space(Mural m, int side, int seed) {
        m.fill((a, y) -> {
            double q = noise(a * 0.05 + side * 9, y * 0.05, seed + 3) + noise(a * 0.15 + side * 5, y * 0.15, seed + 4) * 0.4;
            return q > 0.98 ? "purple" : q < 0.46 ? "black" : "blue";
        });
        for (int k = 0; k < 90; k++) {
            int a = (int)(Sheet.chance(k, side, 0, 401) * m.wide), y = 20 + (int)(Sheet.chance(k, side, 1, 401) * 56);
            double big = Sheet.chance(k, side, 2, 401);
            m.dot(a, y, big > 0.5 ? "white" : "yellow");
            if (big > 0.90) {
                m.dot(a - 1, y, "yellow");
                m.dot(a + 1, y, "yellow");
                m.dot(a, y - 1, "yellow");
                m.dot(a, y + 1, "yellow");
            }
        }
        if (side == 0) {
            // one with a ring, over the bed
            m.box(48, 34, 92, 66, (a, y) -> {
                double p = a + 0.5 - 70, q = y + 0.5 - 50, u = p * 0.94 + q * 0.34, v = -p * 0.34 + q * 0.94, r = Math.hypot(p, q), ring = Math.hypot(u / 20.0, v / 5.2);
                boolean before = v < 0;
                return ring < 1.0 && ring > 0.72 && (before || r > 11.4) ? ring > 0.92 ? "yellow" : "orange" : r < 11.4 ? Math.floorMod((int)Math.floor(v + 40), 6) < 2 ? "orange" : "yellow" : null;
            });
        } else if (side == 1) {
            m.disc(52, 54, 9, 9, "light_blue").disc(49, 56, 4, 3, "lime").disc(55, 51, 3.4, 4, "lime").disc(50, 48, 2.4, 1.6, "white").disc(70, 60, 3.4, 3.4, "light_gray").dot(69, 61, "gray");
            // a comet
            for (int k = 0; k < 24; k++) {
                m.disc(98 + k * 0.9, 44 + k * 0.7, Math.max(0.6, 3.4 - k * 0.13), Math.max(0.6, 3.0 - k * 0.12), k < 4 ? "white" : k < 12 ? "light_blue" : "cyan");
            }
        } else if (side == 2) {
            m.disc(108, 56, 7, 7, "red").disc(106, 58, 2, 1.6, "orange").disc(111, 53, 2.4, 1.4, "orange").disc(24, 60, 5, 5, "light_gray").disc(22, 61, 1.4, 1.4, "gray").disc(26, 58, 1.8, 1.8, "gray");
        } else {
            // the sun, only the edge of it; and a rocket on its way home
            m.disc(0, 76, 26, 26, "orange").disc(0, 76, 22, 22, "yellow");
            m.poly("white", 78, 44, 92, 58, 98, 60, 96, 54, 82, 40).poly("red", 92, 58, 98, 60, 96, 54).poly("red", 78, 44, 74, 47, 82, 48).poly("red", 82, 40, 85, 36, 86, 44).disc(88, 50.5, 2, 2, "light_blue").poly("orange", 78, 44, 82, 40, 72, 34).poly("yellow", 78, 43, 81, 40, 75, 37);
        }
        // plates of the hull below, a rivet at each corner, and a red line round the ship
        m.box(0, 0, m.wide - 1, 17, (a, y) -> {
            int u = Math.floorMod(a, 16), v = Math.floorMod(y, 9);
            return u == 0 || v == 8 ? "gray" : (u == 2 || u == 14) && (v == 1 || v == 6) ? STEEL : TIN;
        });
        m.box(0, 18, m.wide - 1, 19, (a, y) -> y == 18 ? "red" : "white");
    }

    // ------------------------------------------------------------------ once upon a time
    private static void castle(Mural m, int side, int seed) {
        m.fill((a, y) -> y > 64 + noise(a * 0.05, 1, seed + 5) * 6 ? "light_blue" : y > 52 + noise(a * 0.05, 2, seed + 6) * 6 ? "pink" : "white");
        for (int k = 0; k < 4; k++) {
            cloud(m, 16 + k * 33 + side * 7, 58 + (k * 5 + side * 3) % 10, 1.1, k % 2 == 0 ? "white" : "light_gray");
        }
        m.box(0, 28, m.wide - 1, 52, (a, y) -> y < 41 + Math.sin(a * 0.07 + side * 1.7) * 4 + Math.sin(a * 0.19 + side) * 1.2 ? "cyan" : null);
        if (side == 0) {
            // a moon with a face, over the bed
            m.disc(64, 58, 9, 9, "yellow").disc(68.5, 60, 7.4, 7.4, "pink");
        } else if (side == 3) {
            towers(m, 34, 40, "white", "blue");
            towers(m, 96, 38, "light_gray", "purple");
        } else if (side == 1) {
            towers(m, 100, 38, "white", "red");
            // and he who lives by them flies past
            m.poly("green", 34, 50, 44, 56, 56, 55, 64, 58, 70, 56, 66, 53, 58, 50, 46, 49).poly("green", 34, 50, 26, 46, 18, 50, 26, 51).disc(71, 58.5, 4, 2.8, "green").poly("lime", 46, 55, 40, 68, 48, 65, 52, 70, 56, 62, 60, 64, 57, 54).line(74, 58, 82, 56, 1.6, "orange").line(76, 58, 84, 60, 1.6, "yellow").dot(71, 59, "yellow");
        } else {
            towers(m, 108, 40, "white", "red");
        }
        m.box(0, 28, m.wide - 1, 44, (a, y) -> y < 35 + Math.sin(a * 0.09 + side * 2.3) * 3.4 ? Math.floorMod(a * 7 + y * 13, 47) == 0 ? "yellow" : Math.floorMod(a * 5 + y * 11, 43) == 0 ? "red" : "lime" : null);
        // the wall of the castle one is in: stones, and over them its teeth
        m.box(0, 0, m.wide - 1, 29, (a, y) -> {
            if (y > 25) {
                return Math.floorMod(a, 10) < 6 ? y == 29 ? "white" : "light_gray" : null;
            }
            int j = Math.floorDiv(y, 5), u = Math.floorMod(a + Math.floorMod(j, 2) * 5, 10), i = Math.floorDiv(a + Math.floorMod(j, 2) * 5, 10);
            double c = Sheet.chance(i, j, side, 402);
            return y == 25 ? "white" : u == 0 || Math.floorMod(y, 5) == 0 ? "gray" : c < 0.10 ? "pink" : c < 0.3 ? "white" : "light_gray";
        });
        // shields on it
        for (int k = 0; k * 40 + 20 < m.wide; k++) {
            int a = k * 40 + 20;
            String[] c = {"red", "blue", "green", "purple"};
            String on = c[(k + side) % 4];
            m.box(a - 4, 13, a + 4, 20, on).poly(on, a - 4, 13, a + 5, 13, a + 0.5, 6).box(a - 4, 20, a + 4, 20, "yellow").box(a, 8, a, 19, "yellow").box(a - 4, 16, a + 4, 16, "yellow");
        }
    }

    private static void towers(Mural m, int a, int y, String stone, String roof) {
        int[][] t = {{-9, 5, 14}, {0, 7, 20}, {10, 5, 12}, {-4, 4, 24}, {5, 4, 27}};
        for (int[] k : t) {
            m.box(a + k[0] - k[1] / 2, y - 8, a + k[0] + k[1] / 2, y + k[2] - 7, stone).poly(roof, a + k[0] - k[1] / 2 - 1.5, y + k[2] - 6, a + k[0] + k[1] / 2 + 2.5, y + k[2] - 6, a + k[0] + 0.5, y + k[2] + 3).dot(a + k[0], y + k[2] - 10, "blue").dot(a + k[0], y + k[2] - 11, "blue");
        }
        m.box(a - 2, y - 8, a + 2, y - 1, "brown");
    }

    // ------------------------------------------------------------------ long before all of us
    private static void dinos(Mural m, int side, int seed) {
        m.fill((a, y) -> y > 60 + noise(a * 0.05, 1, seed + 7) * 6 ? "light_blue" : y > 50 + noise(a * 0.06, 2, seed + 8) * 5 ? "yellow" : "orange");
        if (side == 3 || side == 1) {
            // the mountain, and what comes out of it
            int a = side == 3 ? 86 : 34;
            m.poly("brown", a - 26, 30, a - 6, 58, a + 6, 58, a + 26, 30).poly("gray", a - 26, 30, a - 6, 58, a - 1, 58, a - 12, 30).box(a - 6, 57, a + 6, 58, "red").line(a - 2, 57, a - 8, 42, 1.8, "red").line(a + 3, 57, a + 10, 40, 2.0, "red").line(a + 3, 56, a + 9, 42, 0.9, "yellow");
            cloud(m, a + 2, 65, 1.5, "gray");
            cloud(m, a + 10, 71, 1.7, "light_gray");
        } else if (side == 0) {
            m.disc(100, 56, 8, 8, "red").disc(100, 56, 6, 6, "orange");
        }
        m.box(0, 20, m.wide - 1, 52, (a, y) -> y < 40 + Math.sin(a * 0.08 + side) * 4 + noise(a * 0.3, 3, seed) * 2 ? "cyan" : null);
        // those who go by behind the trees
        if (side == 0 || side == 2) {
            int a = side == 0 ? 54 : 24;
            m.disc(a, 42, 13, 7, "purple").line(a + 9, 44, a + 20, 62, 4.0, "purple").disc(a + 23, 63, 4.4, 2.4, "purple").line(a - 10, 42, a - 24, 36, 2.6, "purple").box(a - 9, 30, a - 6, 38, "purple").box(a + 5, 30, a + 8, 38, "purple").dot(a + 24, 64, "yellow");
        }
        if (side == 1) {
            m.disc(98, 41, 11, 6, "magenta").disc(110, 41, 4.6, 3.4, "magenta").line(88, 40, 78, 36, 2.4, "magenta");
            for (int k = 0; k < 6; k++) {
                m.poly("yellow", 89 + k * 3, 45 + Math.min(k, 5 - k) * 0.8, 92.6 + k * 3, 45 + Math.min(k, 5 - k) * 0.8, 91 + k * 3, 51 + Math.min(k, 5 - k) * 1.4);
            }
            m.dot(111, 42, "white");
        }
        for (int k = 0; k < 3; k++) {
            // those that fly
            int a = 14 + (k * 47 + side * 23) % (m.wide - 28), y = 62 + (k * 5 + side * 3) % 8;
            m.poly("brown", a - 7, y + 2, a, y, a + 7, y + 3, a + 2, y - 2, a - 1, y - 2).line(a, y, a + 1, y - 4, 1.0, "brown");
        }
        m.box(0, 10, m.wide - 1, 44, (a, y) -> y < 31 + Math.sin(a * 0.11 + side * 2.1) * 3 + noise(a * 0.5, 5, seed) * 2.4 ? "lime" : null);
        for (int k = 0; k * 26 + 8 < m.wide; k++) {
            palm(m, k * 26 + 8 + (k * 7 + side * 5) % 9, 24, 14 + (k * 5 + side * 3) % 9);
        }
        m.box(0, 0, m.wide - 1, 30, (a, y) -> {
            double top = 17 + Math.abs(Math.sin(a * 0.31 + side)) * 6 + noise(a * 0.8, 7, seed) * 2;
            return y < top ? y > top - 1.6 ? "lime" : Math.floorMod(a * 3 + y * 7, 23) == 0 ? "lime" : "green" : null;
        });
        // and here and there, two eyes
        for (int k = 0; k < 3; k++) {
            int a = 18 + k * 41 + side * 6;
            m.dot(a, 12 + k * 2, "yellow");
            m.dot(a + 3, 12 + k * 2, "yellow");
        }
    }

    private static void palm(Mural m, double a, double y, double high) {
        m.line(a, y, a + 2, y + high, 2.0, "brown");
        for (int i = 0; i < 6; i++) {
            double turn = 0.1 + i * 0.6, x1 = a + 2 + Math.cos(turn) * 6, y1 = y + high + Math.sin(turn) * 4;
            m.line(a + 2, y + high, x1, y1, 1.8, "green").line(x1, y1, x1 + Math.cos(turn) * 3.4, y1 - 3.0, 1.4, "green");
        }
    }

    // ------------------------------------------------------------------ at grandmother's
    private static void dacha(Mural m, int side, int seed) {
        // paper with roses, bought when it could be got
        m.fill((a, y) -> {
            int u = Math.floorMod(a, 12), v = Math.floorMod(y + Math.floorMod(Math.floorDiv(a, 12), 2) * 8, 16);
            int p = u - 6, q = v - 8;
            return u == 0 ? "@bed_wallpaper[ink=stripe]" : Math.abs(p) + Math.abs(q) < 2 ? "@bed_wallpaper[ink=rose]" : p == 0 && q < -1 && q > -5 || p == 1 && q == -3 || p == -1 && q == -4 ? "lime" : "@bed_wallpaper[ink=plain]";
        });
        m.box(0, 0, m.wide - 1, 19, (a, y) -> y == 19 ? "@bed_wood[tone=honey,axis=*]" : Math.floorMod(a, 6) == 0 ? HONEY : PINE);
        if (side == 0) {
            carpet(m, 30, 34, 100, 72);
        } else if (side == 1) {
            // portraits: somebody with a moustache, two who have just been married, and a cat that was good
            frame(m, 60, 46, 10, 13, "gray", 0);
            frame(m, 76, 50, 13, 10, "light_gray", 1);
            frame(m, 95, 47, 9, 11, "light_blue", 2);
        } else if (side == 3) {
            frame(m, 20, 48, 16, 12, "cyan", 3);
            // plates, each from another town
            for (int k = 0; k < 3; k++) {
                m.disc(70 + k * 13, 56 + k % 2 * 5, 5, 5, "white").disc(70 + k * 13, 56 + k % 2 * 5, 3.4, 3.4, k == 0 ? "red" : k == 1 ? "blue" : "green").disc(70 + k * 13, 56 + k % 2 * 5, 1.6, 1.6, "yellow");
            }
        } else {
            // a calendar from which one leaf a day was torn, until
            m.box(108, 48, 116, 62, "white").box(108, 58, 116, 62, "red").box(111, 51, 113, 56, "black").dot(112, 53, "white");
        }
    }

    private static void frame(Mural m, int a, int y, int w, int h, String ground, int who) {
        m.box(a, y, a + w + 1, y + h + 1, "@bed_wood[tone=walnut,axis=*]").box(a + 1, y + 1, a + w, y + h, ground);
        if (who == 0) {
            m.disc(a + 6, y + 8, 2.6, 3, "pink").box(a + 3, y + 1, a + 8, y + 4, "black").box(a + 4, y + 10, a + 7, y + 11, "black").box(a + 4, y + 6, a + 7, y + 6, "black");
        } else if (who == 1) {
            m.disc(a + 4.6, y + 7, 1.9, 2.2, "pink").disc(a + 10, y + 6, 1.9, 2.2, "pink").box(a + 3, y + 1, a + 6, y + 4, "black").box(a + 8, y + 1, a + 12, y + 3, "white").box(a + 8, y + 8, a + 12, y + 8, "white").box(a + 3, y + 9, a + 6, y + 9, "black");
        } else if (who == 2) {
            m.disc(a + 5.4, y + 5, 3, 3, "orange").box(a + 3, y + 7, a + 3, y + 9, "orange").box(a + 7, y + 7, a + 7, y + 9, "orange").dot(a + 4, y + 6, "black");
            m.dot(a + 6, y + 6, "black");
        } else {
            m.box(a + 1, y + 1, a + w, y + 4, "lime").poly("brown", a + 5, y + 4, a + 12, y + 4, a + 12, y + 7, a + 5, y + 7).poly("red", a + 4, y + 7, a + 13.5, y + 7, a + 8.7, y + 11).disc(a + 3, y + 7, 1.8, 2.4, "green").disc(a + 14.6, y + 10.6, 1.6, 1.6, "yellow");
        }
    }

    /** A carpet that hangs over a bed: everybody who has lain by one knows each corner of it. */
    private static void carpet(Mural m, int a0, int y0, int a1, int y1) {
        double ca = (a0 + a1 + 1) * 0.5, cy = (y0 + y1 + 1) * 0.5;
        m.box(a0, y0, a1, y1, (a, y) -> {
            int e = Math.min(Math.min(a - a0, a1 - a), Math.min(y - y0, y1 - y));
            String c;
            if (e < 1) {
                c = "gold";
            } else if (e < 2) {
                c = "navy";
            } else if (e < 7) {
                int along = Math.min(y - y0, y1 - y) == e ? a - a0 : y - y0, u = Math.floorMod(along, 8) - 4, v = e - 4;
                c = Math.abs(u) + Math.abs(v) < 2 ? "gold" : Math.abs(u) + Math.abs(v) < 4 ? "cream" : "navy";
            } else if (e < 8) {
                c = "gold";
            } else {
                double p = Math.abs(a + 0.5 - ca), q = Math.abs(y + 0.5 - cy), d = p / 24.0 + q / 10.5;
                c = d < 0.24 ? "cream" : d < 0.36 ? "navy" : d < 0.44 ? "gold" : d < 0.80 ? Math.floorMod((int)(p + q), 5) == 0 ? "gold" : "teal" : d < 0.88 ? "cream" : Math.floorMod(a * 5 + y * 3, 19) == 0 ? "gold" : "burgundy";
            }
            return "@bed_carpet[color=" + c + ",lit=false]";
        });
        // its fringe, below
        m.box(a0, y0 - 2, a1, y0 - 1, (a, y) -> Math.floorMod(a, 2) == 0 ? "@bed_carpet[color=cream,lit=false]" : null);
        // and the two nails it is held by
        m.dot(a0 + 2, y1, "black");
        m.dot(a1 - 2, y1, "black");
    }
}
