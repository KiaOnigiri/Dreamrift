package com.windykindy49.dreamrift.bed.room;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The furniture of other children's rooms, and their toys. Each piece is drawn on a little sheet of its own, its back to the wall at z 0 and its face to the
 * reader; the {@link Nursery} turns it and sets it where there is room for it.
 */
final class Pieces extends Brush {
    private record Kind(Theme theme, int high, boolean toy, Consumer<Pieces> draw) {
    }

    private static final Map<String, Kind> ALL = new LinkedHashMap<>();
    /** Where something may lie on it. */
    final List<int[]> ledges = new ArrayList<>();
    private static final int W = Nursery.PW, D = Nursery.PD;

    private Pieces(Sheet s) {
        super(s);
    }

    static Pieces of(String name) {
        Pieces p = new Pieces(new Sheet(0, 0, 0, W - 1, Nursery.PH, D + 3));
        ALL.get(name).draw.accept(p);
        return p;
    }

    static int high(String name) {
        return ALL.get(name).high;
    }

    static List<String> names(Theme t) {
        return ALL.entrySet().stream().filter(e -> e.getValue().theme == t && !e.getValue().toy).map(Map.Entry::getKey).toList();
    }

    static List<String> toys(Theme t) {
        return ALL.entrySet().stream().filter(e -> e.getValue().theme == t && e.getValue().toy).map(Map.Entry::getKey).toList();
    }

    static Sheet toy(String name) {
        Pieces p = new Pieces(new Sheet(0, 0, 0, 11, 24, 11));
        ALL.get(name).draw.accept(p);
        return p.s;
    }

    private void ledge(int x, int y, int z) {
        this.ledges.add(new int[]{x, y, z});
    }

    private static void piece(Theme t, String name, int high, Consumer<Pieces> draw) {
        ALL.put(name, new Kind(t, high, false, draw));
    }

    private static void toy(Theme t, String name, Consumer<Pieces> draw) {
        ALL.put(name, new Kind(t, 24, true, draw));
    }

    private void legs(int x0, int z0, int x1, int z1, int high, int thick, int what) {
        for (int[] p : new int[][]{{x0, z0}, {x1 - thick + 1, z0}, {x0, z1 - thick + 1}, {x1 - thick + 1, z1 - thick + 1}}) {
            this.s.box(p[0], 0, p[1], p[0] + thick - 1, high, p[1] + thick - 1, what);
        }
    }

    /** Books on a board, from one place to another, some of them leaning on nothing. */
    private void books(int x0, int x1, int y, int z, int deep, int room, int seed) {
        String[] c = {"red", "blue", "green", "brown", "purple", "orange", "cyan", "yellow", "white", "gray"};
        for (int x = x0, n = 0; x <= x1; n++) {
            int thick = 2 + (int)(chance(n, y, 0, seed) * 2.0), high = Math.min(room, 7 + (int)(chance(n, y, 1, seed) * 5.0));
            if (x + thick - 1 > x1) {
                break;
            }
            if (chance(n, y, 2, seed) > 0.14) {
                String k = c[(int)(chance(n, y, 3, seed) * c.length)];
                this.s.box(x, y, z, x + thick - 1, y + high - 1, z + deep - 1, this.m("bed_cover[color=" + k + ",gilt=false]"));
                this.s.box(x, y + high - 3, z + deep - 1, x + thick - 1, y + high - 3, z + deep - 1, this.m("bed_cover[color=" + k + ",gilt=true]"));
            }
            x += thick;
        }
    }

    // ------------------------------------------------------------------ pirates
    static {
        piece(Theme.PIRATES, "chest", 22, p -> {
            int plank = p.wood("cherry", 'x'), band = p.metal("brass"), gold = p.metal("brass");
            p.s.box(3, 0, 3, 24, 9, 14, plank);
            p.s.box(4, 8, 4, 23, 9, 13, 0);
            for (int x : new int[]{3, 8, 19, 24}) {
                p.s.box(x, 0, 14, x, 9, 14, band);
                p.s.box(x, 0, 3, x, 9, 3, band);
            }
            p.s.box(3, 9, 3, 24, 9, 3, band);
            p.s.box(3, 9, 14, 24, 9, 14, band);
            // what is in it is heaped up, and has run over
            p.s.form(4, 8, 4, 23, 14, 13, (x, y, z) -> {
                double a = (x - 13.5) / 10.0, b = (z - 8.5) / 5.4, h = 7.6 + 5.0 * Math.max(0.0, 1.0 - a * a - b * b * 0.7) + chance(x, 0, z, 301) * 1.2;
                return y <= h ? chance(x, y, z, 302) < 0.06 ? p.paint("red") : chance(x, y, z, 302) < 0.10 ? p.paint("cyan") : chance(x, y, z, 302) < 0.13 ? p.paint("white") : gold : -1;
            });
            for (int[] c : new int[][]{{6, 16}, {7, 16}, {9, 17}, {20, 16}, {21, 17}, {22, 16}}) {
                p.s.set(c[0], 0, c[1], gold);
            }
            // the lid stands open against the wall, a round one
            p.s.form(3, 9, 0, 24, 22, 4, (x, y, z) -> {
                double q = Math.hypot(y - 15.5, (z - 3.5) * 1.6);
                return q < 6.8 && z <= 3 && (q > 4.8 || x == 3 || x == 24) ? x == 3 || x == 8 || x == 19 || x == 24 ? band : plank : -1;
            });
            p.s.box(12, 5, 15, 15, 9, 15, band);
            p.s.box(13, 6, 15, 14, 7, 15, p.paint("black"));
            p.ledge(13, 14, 9);
        });
        piece(Theme.PIRATES, "chart", 24, p -> {
            // two casks and a hatch laid over them; the chart on it is held down with what there was
            for (int cx : new int[]{6, 21}) {
                p.s.form(0, 0, 1, 27, 14, 15, (x, y, z) -> {
                    double t = y / 14.0, r = 5.4 * (0.84 + 0.20 * Math.sin(t * Math.PI));
                    return Math.hypot(x + 0.5 - cx - 0.5, z + 0.5 - 8.0) > r ? -1 : y == 2 || y == 7 || y == 12 ? p.metal("steel") : p.wood("walnut", 'y');
                });
            }
            p.s.box(0, 15, 1, 27, 16, 15, p.wood("honey", 'x'));
            for (int x = 0; x <= 27; x += 7) {
                p.s.box(x, 16, 1, x, 16, 15, p.wood("walnut", 'z'));
            }
            Mural m = new Mural(22, 12);
            m.fill((a, y) -> a == 0 || y == 0 || a == 21 || y == 11 ? "yellow" : "white").disc(7, 6, 4.2, 3.2, "lime").disc(15, 5, 3.0, 2.6, "lime").line(6, 6, 9, 4, 1.0, "red").line(11, 5, 13, 6, 1.0, "red").line(14, 4, 16, 6, 1.0, "red").line(16, 4, 14, 6, 1.0, "red").dot(18, 9, "blue");
            for (int x = 0; x < 22; x++) {
                for (int z = 0; z < 12; z++) {
                    p.s.set(3 + x, 17, 14 - z, p.cloth(m.at(x, z)));
                }
            }
            p.s.drum(5.5, 18, 5.5, 19, 2.2, 2.2, p.metal("brass"));
            p.s.set(5, 20, 5, p.paint("red"));
            p.s.box(22, 18, 4, 23, 23, 5, p.paint("white"));
            p.s.set(22, 24, 4, p.glow("window"));
            p.s.rod(11, 18, 4, 18, 18, 7, 0.8, p.metal("brass"));
            p.ledge(14, 18, 11);
        });
        piece(Theme.PIRATES, "wheel", 54, p -> {
            int rim = p.wood("cherry", 'y'), gold = p.metal("brass");
            p.s.box(9, 0, 3, 18, 2, 12, p.wood("walnut", 'x'));
            p.s.box(12, 3, 5, 15, 28, 8, p.wood("honey", 'y'));
            p.s.form(0, 10, 9, 27, 50, 10, (x, y, z) -> {
                double a = x + 0.5 - 14.0, b = y + 0.5 - 30.0, q = Math.hypot(a, b), turn = Math.atan2(b, a), sp = Math.abs(Math.IEEEremainder(turn, Math.PI / 4.0)) * q;
                return q < 2.6 ? gold : q > 9.6 && q < 12.2 ? rim : q <= 9.6 && sp < 0.8 ? p.wood("honey", 'y') : q >= 12.2 && q < 13.9 && sp < 1.0 ? rim : -1;
            });
            p.s.ball(14.0, 30.0, 11.0, 1.6, 1.6, 1.2, gold);
            // a coil of rope beside it
            p.s.form(18, 0, 6, 27, 6, 15, (x, y, z) -> {
                double q = Math.hypot(x + 0.5 - 22.5, z + 0.5 - 10.5);
                return q < 4.6 && q > 1.8 ? p.knit(Math.floorMod(x + z + y, 3) == 0 ? "white" : "yellow") : -1;
            });
            // (on the coil, and not in the hollow of it)
            p.ledge(25, 7, 10);
        });
        piece(Theme.PIRATES, "palm", 60, p -> {
            p.s.drum(13.5, 0, 8.0, 8, 5.0, 6.6, p.paint("orange"));
            p.s.drum(13.5, 8, 8.0, 8, 5.6, 5.6, p.plush("brown"));
            for (int y = 9; y <= 46; y++) {
                double lean = Math.pow((y - 9) / 37.0, 2.0) * 4.0;
                p.s.drum(13.5 + lean, y, 8.0, y, 2.4 - (y - 9) * 0.02, 2.4 - (y - 9) * 0.02, y % 4 == 0 ? p.wood("walnut", 'y') : p.wood("honey", 'y'));
            }
            for (int k = 0; k < 9; k++) {
                double turn = k * Math.PI * 2.0 / 9.0 + 0.2, dx = Math.cos(turn), dz = Math.sin(turn) * 0.62;
                for (int i = 0; i <= 14; i++) {
                    double x = 17.5 + dx * i, z = 8.0 + dz * i, y = 48.0 + 4.0 * Math.sin(i / 14.0 * 2.6) - i * i * 0.05;
                    int w = i < 3 ? 0 : i < 11 ? 1 : 0;
                    p.s.box((int)Math.round(x - w * Math.abs(dz) * 1.6), (int)Math.round(y), (int)Math.round(z - w * Math.abs(dx)), (int)Math.round(x + w * Math.abs(dz) * 1.6), (int)Math.round(y), (int)Math.round(z + w * Math.abs(dx)), p.plush(k % 2 == 0 ? "green" : "lime"));
                }
            }
            for (int[] c : new int[][]{{15, 45, 10}, {19, 45, 10}, {18, 44, 6}}) {
                p.s.ball(c[0], c[1], c[2], 2.0, 2.0, 2.0, p.plush("brown"));
            }
        });
        piece(Theme.PIRATES, "cannon", 20, p -> {
            int iron = p.paint("black"), wood = p.wood("cherry", 'z');
            p.s.box(8, 3, 1, 9, 9, 12, wood);
            p.s.box(17, 3, 1, 18, 9, 12, wood);
            p.s.box(8, 3, 2, 18, 4, 3, p.wood("cherry", 'x'));
            p.s.box(8, 3, 9, 18, 4, 10, p.wood("cherry", 'x'));
            for (int z : new int[]{2, 10}) {
                for (int x : new int[]{6, 19}) {
                    p.s.form(x, 0, z - 2, x + 1, 6, z + 4, (px, y, pz) -> Math.hypot(y - 2.6, pz - z - 0.5) < 3.0 ? p.wood("walnut", 'x') : -1);
                }
            }
            p.s.rod(13, 11, 1, 13, 14, 17, 3.2, iron);
            p.s.rod(13, 14, 16, 13, 14, 18, 3.9, iron);
            p.s.box(13, 14, 17, 14, 15, 18, 0);
            p.s.ball(13.5, 11.0, 1.0, 2.0, 2.0, 1.4, p.metal("brass"));
            for (int[] b : new int[][]{{23, 2, 4}, {23, 2, 9}, {23, 6, 7}, {3, 2, 6}}) {
                p.s.ball(b[0] + 0.5, b[1] + 0.5, b[2] + 0.5, 2.6, 2.6, 2.6, iron);
            }
            p.ledge(3, 5, 6);
        });
        piece(Theme.PIRATES, "boat", 60, p -> {
            // half a boat stood on its end, with boards put in it
            int plank = p.wood("honey", 'y'), rim = p.wood("cherry", 'y');
            p.s.form(1, 0, 0, 26, 58, 12, (x, y, z) -> {
                double t = Math.max(0.0, (y - 22) / 37.0), half = 12.4 * Math.sqrt(Math.max(0.0, 1.0 - t * t)), a = Math.abs(x + 0.5 - 14.0);
                return a > half ? -1 : a > half - 1.6 || y == 0 || z == 0 ? z >= 11 ? rim : plank : -1;
            });
            for (int y : new int[]{12, 25, 37}) {
                p.s.form(1, y, 1, 26, y, 11, (x, yy, z) -> {
                    double t = Math.max(0.0, (y - 22) / 37.0), half = 12.4 * Math.sqrt(Math.max(0.0, 1.0 - t * t));
                    return Math.abs(x + 0.5 - 14.0) < half - 1.4 ? p.wood("walnut", 'x') : -1;
                });
            }
            p.books(4, 15, 1, 2, 8, 10, 311);
            p.books(4, 18, 13, 2, 7, 10, 312);
            p.s.drum(20.5, 1, 6.5, 7, 2.6, 2.2, p.paint("green"));
            p.s.drum(20.5, 8, 6.5, 10, 0.9, 0.9, p.paint("green"));
            p.s.drum(22.0, 13, 6.5, 17, 1.8, 1.8, p.m("bed_pane"));
            p.s.ball(9.5, 29.0, 6.5, 3.0, 3.0, 3.0, p.paint("light_blue"));
            p.s.ball(9.5, 30.0, 8.5, 2.0, 1.4, 1.4, p.paint("lime"));
            p.books(14, 21, 26, 2, 7, 9, 313);
            p.s.box(11, 38, 4, 15, 42, 8, p.m("bed_card"));
            p.ledge(20, 26, 8);
            p.ledge(10, 38, 9);
        });
        toy(Theme.PIRATES, "hat", p -> {
            p.s.form(0, 0, 0, 11, 7, 11, (x, y, z) -> {
                double a = (x - 5.5) / 5.6, b = (z - 5.5) / 4.0, q = a * a + b * b;
                return y == 0 && q < 1.0 ? p.plush("black") : y > 0 && y < 5 && q < 0.42 ? p.plush("black") : q >= 0.55 && q < 1.05 && y > 0 && y < 2 + Math.abs(a) * 4.5 ? y >= 1 + Math.abs(a) * 4.5 ? p.metal("brass") : p.plush("black") : -1;
            });
            p.s.box(5, 2, 8, 6, 3, 9, p.paint("white"));
        });
        toy(Theme.PIRATES, "spyglass", p -> {
            p.s.rod(0, 2, 5, 5, 2, 5, 2.2, p.metal("brass"));
            p.s.rod(5, 2, 5, 9, 2, 5, 1.6, p.wood("cherry", 'x'));
            p.s.rod(9, 2, 5, 11, 2, 5, 1.1, p.metal("brass"));
        });
        toy(Theme.PIRATES, "raft", p -> {
            for (int z = 1; z < 11; z += 3) {
                p.s.box(0, 0, z, 11, 1, z + 1, p.wood("honey", 'x'));
            }
            p.s.box(1, 2, 1, 1, 2, 10, p.wood("walnut", 'z'));
            p.s.box(10, 2, 1, 10, 2, 10, p.wood("walnut", 'z'));
            p.s.box(5, 2, 5, 5, 13, 5, p.wood("walnut", 'y'));
            p.s.box(6, 6, 5, 10, 12, 5, p.cloth("white"));
            p.s.box(6, 8, 5, 10, 9, 5, p.cloth("red"));
        });
        toy(Theme.PIRATES, "coins", p -> {
            for (int[] c : new int[][]{{3, 3, 4}, {8, 4, 2}, {5, 8, 3}, {9, 9, 1}}) {
                p.s.drum(c[0] + 0.5, 0, c[1] + 0.5, c[2] - 1, 2.0, 2.0, p.metal("brass"));
            }
        });
        toy(Theme.PIRATES, "octopus", p -> {
            p.s.ball(6.0, 7.0, 6.0, 4.0, 4.6, 4.0, p.plush("purple"));
            for (int k = 0; k < 8; k++) {
                double t = k * Math.PI / 4.0 + 0.3;
                p.s.rod(6 + Math.cos(t) * 2.4, 3, 6 + Math.sin(t) * 2.4, 6 + Math.cos(t) * 5.0, 0.6, 6 + Math.sin(t) * 5.0, 0.9, p.plush(k % 2 == 0 ? "purple" : "magenta"));
            }
            p.s.box(4, 7, 9, 4, 8, 9, p.paint("black"));
            p.s.box(7, 7, 9, 7, 8, 9, p.paint("black"));
        });

        // -------------------------------------------------------------- space
        piece(Theme.SPACE, "console", 25, p -> {
            int tin = p.tin("white"), dark = p.tin("blue");
            p.s.box(1, 0, 2, 26, 12, 12, tin);
            p.s.box(3, 0, 12, 24, 9, 12, 0);
            for (int z = 2; z <= 13; z++) {
                int y = 13 + Math.max(0, 9 - z) / 2;
                p.s.box(1, y, z, 26, y, z, dark);
                p.s.box(1, 12, z, 26, y - 1, z, tin);
            }
            String[] lamps = {"red", "yellow", "lime", "cyan", "white", "orange"};
            for (int x = 3; x <= 24; x += 3) {
                for (int z = 10; z <= 12; z += 2) {
                    p.s.set(x, 14, z, p.paint(lamps[Math.floorMod(x + z * 2, 6)]));
                }
            }
            p.s.box(3, 14, 6, 24, 22, 6, tin);
            p.s.box(4, 15, 7, 23, 21, 7, p.paint("black"));
            for (int x = 5; x <= 22; x++) {
                p.s.set(x, 18 + (int)Math.round(Math.sin(x * 0.8) * 2.0 * Math.exp(-Math.pow((x - 13.0) / 5.0, 2.0))), 7, p.paint("lime"));
            }
            p.s.box(13, 14, 9, 13, 16, 9, p.metal("steel"));
            p.s.ball(13.5, 17.5, 9.5, 1.3, 1.3, 1.3, p.rubber("red"));
            p.ledge(20, 15, 10);
        });
        piece(Theme.SPACE, "telescope", 50, p -> {
            for (int[] l : new int[][]{{4, 14}, {23, 14}, {13, 1}}) {
                p.s.rod(13.5, 24, 7, l[0], 0, l[1], 0.9, p.wood("honey", 'y'));
            }
            p.s.ball(13.5, 25.5, 7.5, 2.4, 2.4, 2.4, p.metal("brass"));
            p.s.rod(5, 19, 12, 17, 36, 5, 2.4, p.tin("white"));
            p.s.rod(17, 36, 5, 23, 45, 2, 3.2, p.tin("blue"));
            p.s.rod(22, 44, 2, 24, 47, 1, 3.8, p.metal("brass"));
            p.s.rod(3, 16, 13, 5, 19, 12, 1.4, p.metal("brass"));
            p.s.rod(9, 29, 10, 13, 35, 8, 0.9, p.metal("steel"));
        });
        piece(Theme.SPACE, "planets", 58, p -> {
            int side = p.tin("light_gray"), board = p.tin("white");
            p.s.box(1, 0, 0, 2, 56, 11, side);
            p.s.box(25, 0, 0, 26, 56, 11, side);
            p.s.box(1, 0, 0, 26, 56, 0, p.paint("blue"));
            for (int y : new int[]{0, 14, 28, 42, 56}) {
                p.s.box(1, y, 0, 26, y, 11, board);
            }
            p.s.ball(8.0, 6.5, 6.0, 5.0, 5.0, 5.0, p.paint("orange"));
            p.s.form(3, 5, 1, 13, 7, 11, (x, y, z) -> p.s.get(x, y, z) != 0 && y == 6 ? p.paint("red") : -1);
            p.s.ball(19.5, 5.0, 6.0, 3.6, 3.6, 3.6, p.paint("red"));
            p.books(4, 15, 15, 1, 8, 11, 321);
            p.s.ball(20.5, 20.0, 6.0, 4.4, 4.4, 4.4, p.paint("yellow"));
            p.s.form(13, 19, 0, 26, 20, 12, (x, y, z) -> {
                double q = Math.hypot(x + 0.5 - 20.5, z + 0.5 - 6.0);
                return y == 20 && q > 5.2 && q < 6.8 && x > 14 && x < 25 ? p.paint("light_gray") : -1;
            });
            p.s.ball(8.0, 34.0, 6.0, 4.6, 4.6, 4.6, p.paint("light_blue"));
            p.s.form(3, 29, 1, 13, 39, 11, (x, y, z) -> p.s.get(x, y, z) == p.paint("light_blue") && chance(x / 3, y / 3, z / 3, 322) > 0.55 ? p.paint("lime") : -1);
            p.books(15, 23, 29, 1, 8, 11, 323);
            p.s.drum(7.5, 43, 6.0, 50, 2.2, 2.0, p.tin("white"));
            p.s.drum(7.5, 51, 6.0, 54, 2.0, 0.4, p.tin("red"));
            p.s.box(4, 43, 6, 10, 45, 6, p.tin("red"));
            p.s.ball(19.5, 46.0, 6.0, 3.2, 3.2, 3.2, p.paint("light_gray"));
            p.ledge(22, 1, 9);
            p.ledge(13, 43, 9);
            p.ledge(13, 57, 6);
        });
        piece(Theme.SPACE, "suit", 52, p -> {
            int white = p.plush("white"), steel = p.metal("steel"), red = p.rubber("red");
            p.s.drum(13.5, 0, 7.5, 1, 7.0, 7.0, steel);
            for (int side = -1; side <= 1; side += 2) {
                p.s.rod(13.5 + side * 3.2, 5, 7.5, 13.5 + side * 2.8, 18, 7.5, 2.9, white);
                p.s.box(13 + side * 3 - 2, 2, 5, 13 + side * 3 + 2, 5, 12, p.rubber("gray"));
                p.s.rod(13.5 + side * 6, 31, 7.5, 13.5 + side * 8.6, 18, 8.5, 2.4, white);
                p.s.ball(13.5 + side * 8.8, 16.5, 9.0, 2.6, 2.4, 2.6, p.rubber("gray"));
                p.s.rod(13.5 + side * 7.2, 27, 7.5, 13.5 + side * 7.6, 25, 7.7, 2.7, red);
            }
            p.s.form(5, 17, 2, 22, 34, 13, (x, y, z) -> Math.pow(Math.abs((x + 0.5 - 13.5) / 7.0), 3.0) + Math.pow(Math.abs((z + 0.5 - 7.5) / 4.6), 3.0) < 1.0 ? white : -1);
            p.s.box(9, 22, 12, 18, 29, 12, p.tin("light_gray"));
            p.s.box(10, 27, 13, 11, 28, 13, red);
            p.s.box(13, 27, 13, 14, 28, 13, p.paint("yellow"));
            p.s.box(16, 27, 13, 17, 28, 13, p.paint("lime"));
            p.s.box(10, 23, 13, 17, 25, 13, p.paint("black"));
            p.s.drum(13.5, 34, 7.5, 35, 5.0, 5.0, steel);
            p.s.ball(13.5, 42.0, 7.5, 7.2, 7.4, 7.0, p.tin("white"));
            p.s.ball(13.5, 42.0, 10.5, 5.6, 5.0, 5.0, p.paint("light_blue"));
            p.s.ball(13.5, 42.0, 9.6, 5.0, 4.6, 5.0, p.paint("blue"));
            p.s.box(10, 44, 14, 11, 45, 15, p.paint("white"));
        });
        piece(Theme.SPACE, "dish", 48, p -> {
            // a locker with a dish on it that turns to whoever may be calling
            p.s.box(3, 0, 1, 24, 22, 12, p.tin("light_gray"));
            for (int k = 0; k < 2; k++) {
                p.s.box(4 + k * 10, 2, 12, 13 + k * 10 - 1, 20, 12, p.tin(k == 0 ? "cyan" : "white"));
                p.s.box(6 + k * 10, 15, 13, 10 + k * 10, 15, 13, p.metal("steel"));
                p.s.box(6 + k * 10, 13, 13, 10 + k * 10, 13, 13, p.metal("steel"));
            }
            p.s.box(13, 23, 6, 14, 30, 7, p.metal("steel"));
            p.s.form(3, 26, 4, 25, 46, 16, (x, y, z) -> {
                double a = x + 0.5 - 14.0, b = y + 0.5 - 36.0, q = Math.hypot(a, b), d = 6.0 + q * q * 0.055;
                return q < 9.6 && Math.abs(z + 0.5 - d) < 0.8 ? q > 8.4 ? p.tin("red") : p.tin("white") : -1;
            });
            p.s.rod(14, 36, 7, 14, 36, 14, 0.7, p.metal("steel"));
            p.s.ball(14.0, 36.0, 15.0, 1.3, 1.3, 1.3, p.rubber("red"));
            p.ledge(6, 23, 9);
        });
        piece(Theme.SPACE, "launch", 61, p -> {
            int white = p.tin("white"), red = p.tin("red"), steel = p.metal("steel");
            p.s.box(2, 0, 0, 25, 2, 15, p.tin("gray"));
            p.s.box(3, 3, 1, 5, 52, 2, steel);
            p.s.box(3, 3, 5, 5, 52, 6, steel);
            for (int y = 6; y < 52; y += 6) {
                p.s.box(3, y, 1, 5, y, 6, p.tin("orange"));
                p.s.box(6, y, 3, 9, y, 4, p.tin("orange"));
            }
            p.s.drum(16.5, 7, 7.5, 40, 5.4, 5.0, white);
            p.s.drum(16.5, 41, 7.5, 57, 5.0, 0.5, red);
            p.s.drum(16.5, 3, 7.5, 6, 3.4, 4.6, p.tin("gray"));
            p.s.form(6, 3, 0, 27, 18, 15, (x, y, z) -> {
                double a = x + 0.5 - 16.5, b = z + 0.5 - 7.5, q = Math.hypot(a, b), far = Math.max(Math.abs(a), Math.abs(b)), near = Math.min(Math.abs(a), Math.abs(b));
                return near < 1.0 && q > 4.6 && far < 5.0 + (18 - y) * 0.34 ? red : -1;
            });
            for (int y : new int[]{20, 32}) {
                p.s.ball(16.5, y, 12.6, 2.8, 2.8, 1.2, steel);
                p.s.ball(16.5, y, 13.0, 1.9, 1.9, 1.2, p.paint("light_blue"));
            }
            p.s.form(10, 25, 1, 22, 27, 13, (x, y, z) -> p.s.get(x, y, z) == white ? p.tin("blue") : -1);
            p.ledge(23, 3, 12);
        });
        toy(Theme.SPACE, "saucer", p -> {
            p.s.form(0, 2, 0, 11, 6, 11, (x, y, z) -> {
                double q = Math.hypot(x - 5.5, z - 5.5);
                return q < 6.0 - Math.abs(y - 4) * 2.0 ? y == 4 && Math.floorMod(x * 3 + z * 5, 7) < 2 ? p.paint("yellow") : p.tin("light_gray") : -1;
            });
            p.s.ball(6.0, 7.0, 6.0, 2.8, 2.8, 2.8, p.paint("lime"));
            for (int[] l : new int[][]{{3, 3}, {8, 3}, {5, 9}}) {
                p.s.box(l[0], 0, l[1], l[0], 2, l[1], p.metal("steel"));
            }
        });
        toy(Theme.SPACE, "rover", p -> {
            p.s.box(1, 3, 3, 10, 5, 8, p.tin("white"));
            for (int x : new int[]{1, 5, 9}) {
                for (int z : new int[]{2, 9}) {
                    p.s.box(x, 0, z, x + 1, 2, z, p.rubber("black"));
                }
            }
            p.s.box(3, 6, 5, 3, 10, 5, p.metal("steel"));
            p.s.box(2, 10, 4, 4, 12, 6, p.tin("orange"));
            p.s.box(6, 6, 3, 10, 6, 8, p.paint("blue"));
        });
        toy(Theme.SPACE, "meteor", p -> {
            p.s.form(1, 0, 1, 11, 9, 11, (x, y, z) -> Math.hypot(Math.hypot(x - 6, y - 4), z - 6) < 4.6 + (chance(x / 2, y / 2, z / 2, 331) - 0.5) * 2.0 ? chance(x / 2, y / 2, z / 2, 332) > 0.8 ? p.paint("orange") : p.paint("gray") : -1);
        });
        toy(Theme.SPACE, "alien", p -> {
            p.s.ball(6.0, 4.0, 6.0, 3.4, 4.4, 3.0, p.plush("lime"));
            p.s.ball(6.0, 10.0, 6.0, 4.2, 3.4, 3.4, p.plush("lime"));
            p.s.ball(6.0, 10.0, 8.8, 2.0, 2.0, 1.4, p.paint("white"));
            p.s.box(5, 9, 10, 6, 10, 10, p.paint("black"));
            for (int x : new int[]{3, 8}) {
                p.s.box(x, 13, 6, x, 15, 6, p.plush("green"));
                p.s.set(x, 16, 6, p.paint("yellow"));
            }
        });
        toy(Theme.SPACE, "bricks", p -> {
            int[][] b = {{1, 0, 2}, {6, 0, 5}, {3, 0, 8}, {4, 3, 3}, {7, 3, 6}};
            String[] c = {"red", "blue", "yellow", "white", "cyan"};
            for (int i = 0; i < b.length; i++) {
                p.s.box(b[i][0], b[i][1], b[i][2], b[i][0] + 3, b[i][1] + 2, b[i][2] + 2, p.tin(c[i]));
            }
        });

        // -------------------------------------------------------------- the castle
        piece(Theme.CASTLE, "fortress", 58, p -> {
            // of boxes from the shop, with a felt pen
            int card = p.card(), line = p.paint("brown"), roof = p.paint("blue");
            p.s.box(4, 0, 2, 23, 28, 12, card);
            for (int[] t : new int[][]{{4, 12, 40}, {23, 12, 40}, {13, 5, 46}}) {
                p.s.drum(t[0] + 0.5, 0, t[1] + 0.5, t[2], 4.0, 4.0, card);
                p.s.drum(t[0] + 0.5, t[2] + 1, t[1] + 0.5, t[2] + 12, 4.8, 0.4, roof);
            }
            for (int x = 8; x <= 19; x++) {
                if (x % 4 < 2) {
                    p.s.box(x, 29, 12, x, 31, 12, card);
                }
            }
            p.s.form(9, 0, 11, 18, 16, 13, (x, y, z) -> y < 11 || Math.hypot(x - 13.5, y - 11) < 4.6 ? z == 12 || z == 13 ? y % 4 == 3 || (x - 9) % 3 == 0 ? line : p.paint("black") : -1 : -1);
            p.s.form(8, 0, 13, 19, 18, 13, (x, y, z) -> (y < 11 ? Math.abs(x - 13.5) > 4.6 : Math.hypot(x - 13.5, y - 11) > 4.6 && Math.hypot(x - 13.5, y - 11) < 6.2) ? line : -1);
            for (int[] w : new int[][]{{4, 16, 15}, {23, 16, 15}, {4, 28, 15}, {23, 28, 15}, {13, 24, 13}}) {
                p.s.box(w[0], w[1], w[2] + 1, w[0] + 1, w[1] + 4, w[2] + 1, line);
                p.s.box(w[0], w[1], w[2], w[0] + 1, w[1] + 4, w[2], line);
            }
            for (int y = 3; y < 28; y += 5) {
                for (int x = 6 + y % 2 * 2; x < 22; x += 5) {
                    if (p.s.get(x, y, 13) == 0 && p.s.get(x, y, 12) == card) {
                        p.s.box(x, y, 12, x + 2, y, 12, line);
                    }
                }
            }
            p.s.box(13, 58, 5, 17, 60, 5, p.cloth("red"));
        });
        piece(Theme.CASTLE, "mirror", 50, p -> {
            int white = p.paint("white"), gold = p.metal("brass");
            p.legs(3, 2, 24, 11, 14, 2, white);
            p.s.box(2, 15, 1, 25, 20, 12, white);
            p.s.box(4, 16, 12, 12, 19, 12, p.paint("pink"));
            p.s.box(15, 16, 12, 23, 19, 12, p.paint("pink"));
            p.s.box(8, 17, 13, 8, 17, 13, gold);
            p.s.box(19, 17, 13, 19, 17, 13, gold);
            p.s.box(1, 21, 0, 26, 21, 13, p.paint("light_gray"));
            p.s.form(3, 22, 1, 24, 50, 2, (x, y, z) -> {
                double q = Math.hypot((x + 0.5 - 14.0) / 9.0, (y + 0.5 - 36.0) / 13.0);
                return q > 1.0 ? -1 : q > 0.84 ? gold : z == 2 ? p.m("bed_looking_glass[glint=" + (Math.floorMod(x - y, 17) < 2) + "]") : gold;
            });
            // a crown on a cushion, scent, a comb
            p.s.box(4, 22, 6, 11, 22, 11, p.cloth("magenta"));
            p.s.form(4, 23, 5, 11, 27, 12, (x, y, z) -> {
                double q = Math.hypot(x + 0.5 - 8.0, z + 0.5 - 9.0);
                return q < 3.4 && q > 2.3 && (y < 25 || Math.floorMod(x + z, 3) == 0) ? y == 24 && Math.floorMod(x, 3) == 0 ? p.paint("red") : gold : -1;
            });
            p.s.ball(18.5, 23.6, 8.0, 1.8, 1.8, 1.8, p.paint("light_blue"));
            p.s.box(18, 25, 8, 18, 26, 8, gold);
            p.s.box(20, 22, 10, 24, 22, 11, p.paint("brown"));
            p.ledge(22, 22, 6);
        });
        piece(Theme.CASTLE, "throne", 48, p -> {
            int gold = p.metal("brass"), red = p.cloth("red"), wood = p.wood("cherry", 'y');
            p.s.box(3, 0, 1, 24, 2, 15, p.paint("light_gray"));
            p.legs(6, 3, 21, 13, 11, 2, wood);
            p.s.box(6, 12, 2, 21, 13, 14, wood);
            p.s.box(8, 14, 4, 19, 15, 14, red);
            p.s.box(6, 14, 2, 21, 42, 3, wood);
            p.s.form(8, 17, 4, 19, 40, 4, (x, y, z) -> Math.floorMod(x + y, 6) == 0 && Math.floorMod(x - y, 6) == 0 ? gold : red);
            for (int x : new int[]{6, 20}) {
                p.s.box(x, 14, 4, x + 1, 22, 5, wood);
                p.s.box(x, 14, 12, x + 1, 22, 13, wood);
                p.s.box(x, 22, 4, x + 1, 23, 14, gold);
                p.s.ball(x + 1.0, 44.0, 3.0, 1.8, 2.2, 1.8, gold);
            }
            p.s.form(8, 43, 2, 19, 48, 3, (x, y, z) -> y - 43 < 5.0 - Math.abs(x - 13.5) * 0.9 ? gold : -1);
            p.s.ball(14.0, 45.0, 4.0, 1.4, 1.4, 1.0, p.paint("red"));
            p.ledge(13, 16, 9);
        });
        piece(Theme.CASTLE, "dragon", 21, p -> {
            // asleep, on what it has gathered
            int hide = p.plush("green"), belly = p.plush("lime"), horn = p.plush("yellow");
            p.s.form(1, 0, 1, 26, 3, 15, (x, y, z) -> {
                double a = (x - 13.5) / 13.0, b = (z - 8.0) / 7.4;
                return y < 3.4 * (1.0 - a * a - b * b) + chance(x, 0, z, 341) ? p.metal("brass") : -1;
            });
            p.s.ball(12.0, 8.0, 7.0, 8.6, 6.6, 5.4, hide);
            p.s.rod(5, 6, 6, 3, 5, 12, 2.6, hide);
            p.s.rod(3, 5, 12, 11, 4, 14, 1.9, hide);
            p.s.rod(11, 4, 14, 15, 4, 15, 1.2, belly);
            p.s.rod(19, 8, 7, 23, 9, 10, 3.0, hide);
            p.s.ball(22.0, 9.0, 12.0, 4.0, 3.4, 3.8, hide);
            p.s.ball(21.0, 7.6, 14.6, 2.6, 2.2, 2.6, hide);
            p.s.box(23, 12, 10, 23, 15, 10, horn);
            p.s.box(20, 12, 10, 20, 15, 10, horn);
            p.s.box(19, 10, 15, 20, 10, 15, p.paint("black"));
            p.s.box(23, 10, 15, 24, 10, 15, p.paint("black"));
            for (int k = 0; k < 8; k++) {
                p.s.box(5 + k * 2, 13 + (int)(Math.sin((k + 0.5) / 8.0 * Math.PI) * 2.0), 7, 5 + k * 2, 15 + (int)(Math.sin((k + 0.5) / 8.0 * Math.PI) * 2.0), 7, horn);
            }
            p.s.form(8, 10, 1, 20, 20, 3, (x, y, z) -> y - 10 < 10.0 - Math.abs(x - 11) * 1.0 && Math.floorMod(x, 4) != 3 ? belly : -1);
            p.ledge(12, 15, 9);
        });
        piece(Theme.CASTLE, "harp", 52, p -> {
            int gold = p.metal("brass"), pale = p.paint("yellow");
            p.s.box(6, 0, 3, 22, 3, 12, gold);
            p.s.rod(20, 4, 7, 21, 46, 7, 1.4, gold);
            p.s.rod(8, 4, 7, 7, 34, 7, 2.0, pale);
            for (int k = 0; k <= 20; k++) {
                double t = k / 20.0, x = 7 + t * 14, y = 34 + t * 12 - Math.sin(t * Math.PI) * 5.0;
                p.s.ball(x + 0.5, y, 7.5, 1.7, 1.7, 1.7, gold);
            }
            p.s.ball(21.5, 48.0, 7.5, 2.6, 2.6, 2.2, gold);
            for (int x = 9; x < 20; x += 2) {
                p.s.box(x, 4 + (20 - x) / 3, 7, x, 32 + (x - 8), 7, p.m("bed_yarn_up[color=" + (x % 4 == 1 ? "red" : "white") + "]"));
                double t = (x - 7) / 14.0;
                int high = (int)(33 + t * 12 - Math.sin(t * Math.PI) * 5.0);
                p.s.box(x, high, 7, x, 60, 7, 0);
                p.s.ball(x + 0.5, high + 0.5, 7.5, 1.7, 1.5, 1.7, gold);
            }
            // a stool before it
            p.s.drum(3.5, 0, 12.5, 7, 1.2, 1.2, gold);
            p.s.drum(3.5, 8, 12.5, 9, 3.4, 3.4, p.cloth("magenta"));
            p.ledge(3, 10, 12);
        });
        piece(Theme.CASTLE, "tales", 56, p -> {
            int white = p.paint("white"), gray = p.paint("light_gray");
            p.s.form(1, 0, 0, 26, 56, 11, (x, y, z) -> {
                double a = Math.abs(x + 0.5 - 14.0), up = y - 36;
                boolean in = up <= 0 ? a < 13.0 : Math.hypot(a + 7.0, up) < 20.0;
                boolean hollow = up <= 0 ? a < 11.0 : Math.hypot(a + 7.0, up) < 18.0;
                return !in ? -1 : hollow && z > 0 && y > 0 ? -1 : z == 0 ? p.paint("pink") : (x + y) % 11 == 0 ? gray : white;
            });
            for (int y : new int[]{12, 25, 37}) {
                p.s.box(3, y, 1, 24, y, 11, white);
            }
            p.books(4, 23, 1, 2, 8, 10, 342);
            p.books(4, 15, 13, 2, 8, 10, 343);
            p.books(11, 23, 26, 2, 8, 10, 344);
            p.s.ball(20.0, 17.0, 6.0, 3.0, 3.0, 3.0, p.m("bed_pane"));
            p.s.drum(20.0, 13, 6.0, 14, 2.4, 1.8, p.metal("brass"));
            p.s.ball(20.0, 17.0, 6.0, 1.4, 1.4, 1.4, p.paint("magenta"));
            p.s.drum(6.5, 26, 6.0, 33, 2.6, 0.3, p.paint("purple"));
            p.s.drum(6.5, 26, 6.0, 26, 3.6, 3.6, p.paint("purple"));
            p.s.ball(13.5, 41.0, 6.0, 3.0, 3.0, 2.6, p.plush("white"));
            p.s.box(12, 44, 6, 12, 47, 6, p.plush("white"));
            p.s.box(15, 44, 6, 15, 47, 6, p.plush("white"));
            p.ledge(17, 13, 9);
            p.ledge(19, 38, 7);
        });
        toy(Theme.CASTLE, "blocks", p -> {
            String[] c = {"red", "yellow", "blue", "lime", "orange", "pink"};
            int[][] b = {{0, 0, 3}, {4, 0, 3}, {8, 0, 3}, {2, 4, 3}, {6, 4, 3}, {4, 8, 3}};
            for (int i = 0; i < b.length; i++) {
                p.s.box(b[i][0], b[i][1], b[i][2], b[i][0] + 3, b[i][1] + 3, b[i][2] + 3, p.paint(c[i]));
            }
            p.s.drum(6.0, 12, 5.0, 16, 2.4, 0.3, p.paint("red"));
        });
        toy(Theme.CASTLE, "crown", p -> p.s.form(0, 0, 0, 11, 6, 11, (x, y, z) -> {
            double q = Math.hypot(x - 5.5, z - 5.5);
            return q < 5.4 && q > 4.0 && (y < 3 || Math.abs(Math.IEEEremainder(Math.atan2(z - 5.5, x - 5.5), Math.PI / 3.0)) * q < 4.4 - y * 0.6) ? y == 1 && Math.floorMod(x + z, 4) == 0 ? p.paint("red") : p.metal("brass") : -1;
        }));
        toy(Theme.CASTLE, "steed", p -> {
            // a horse's head on a stick, lying where one got off it
            p.s.rod(4, 1, 6, 11, 1, 10, 0.8, p.wood("honey", 'x'));
            p.s.rod(4, 2, 6, 2, 3, 2, 2.2, p.plush("white"));
            p.s.ball(3.0, 2.6, 1.6, 1.8, 1.8, 1.8, p.plush("pink"));
            p.s.box(3, 5, 5, 6, 6, 6, p.plush("yellow"));
            p.s.set(1, 4, 3, p.paint("black"));
        });
        toy(Theme.CASTLE, "tea", p -> {
            p.s.drum(4.5, 0, 5.5, 5, 3.0, 2.2, p.paint("pink"));
            p.s.box(4, 6, 5, 4, 6, 5, p.metal("brass"));
            p.s.rod(7, 2, 5, 9, 5, 5, 0.7, p.paint("pink"));
            p.s.drum(9.5, 0, 9.5, 1, 1.8, 1.8, p.paint("white"));
            p.s.drum(9.5, 0, 2.0, 1, 1.8, 1.8, p.paint("white"));
        });
        toy(Theme.CASTLE, "bunny", p -> {
            p.s.ball(6.0, 4.0, 6.0, 3.6, 4.2, 3.2, p.plush("white"));
            p.s.ball(6.0, 9.6, 6.0, 3.0, 2.8, 2.8, p.plush("white"));
            p.s.box(4, 12, 6, 4, 16, 6, p.plush("white"));
            p.s.box(7, 12, 6, 7, 16, 6, p.plush("pink"));
            p.s.set(4, 10, 8, p.paint("black"));
            p.s.set(7, 10, 8, p.paint("black"));
            p.s.box(4, 6, 8, 7, 7, 8, p.cloth("light_blue"));
        });

        // -------------------------------------------------------------- dinosaurs
        piece(Theme.DINOS, "bones", 52, p -> {
            int bone = p.paint("white"), base = p.wood("walnut", 'x');
            p.s.box(1, 0, 4, 26, 1, 13, base);
            p.s.box(6, 2, 8, 6, 20, 8, p.metal("steel"));
            p.s.box(19, 2, 8, 19, 22, 8, p.metal("steel"));
            // the back, from the tail over the hips to the neck
            double[][] line = {{0, 12}, {5, 18}, {10, 22}, {15, 26}, {18, 33}, {20, 40}};
            for (int i = 0; i + 1 < line.length; i++) {
                for (int k = 0; k <= 5; k += 2) {
                    double t = k / 6.0;
                    p.s.ball(line[i][0] + (line[i + 1][0] - line[i][0]) * t + 1, line[i][1] + (line[i + 1][1] - line[i][1]) * t, 8.5, 1.5, 1.5, 1.6, bone);
                }
            }
            for (int k = 0; k < 4; k++) {
                int x = 11 + k * 2, y = 21 + k * 2;
                for (int side = -1; side <= 1; side += 2) {
                    p.s.rod(x, y, 8.5, x + 1, y - 4, 8.5 + side * 4.0, 0.7, bone);
                    p.s.rod(x + 1, y - 4, 8.5 + side * 4.0, x + 2, y - 8, 8.5 + side * 2.0, 0.7, bone);
                }
            }
            for (int side = -1; side <= 1; side += 2) {
                p.s.rod(10, 21, 8.5 + side * 2.4, 13, 12, 8.5 + side * 3.0, 1.0, bone);
                p.s.rod(13, 12, 8.5 + side * 3.0, 9, 3, 8.5 + side * 3.0, 0.9, bone);
                p.s.box(8, 2, (int)(8 + side * 3), 13, 2, (int)(8 + side * 3), bone);
                p.s.rod(18, 28, 8.5 + side * 2.4, 21, 24, 8.5 + side * 2.6, 0.7, bone);
            }
            // the skull, with every tooth
            p.s.form(17, 39, 5, 27, 48, 12, (x, y, z) -> {
                double b = Math.abs(z + 0.5 - 8.5);
                return y >= 43 && x <= 27 && b < 3.2 - Math.max(0, x - 22) * 0.25 && y < 48 - Math.max(0, x - 20) * 0.4 ? bone : y <= 40 && b < 2.4 && x > 18 && y >= 39 ? bone : y > 40 && y < 43 && x < 19 && b < 2.4 ? bone : -1;
            });
            for (int x = 20; x <= 26; x += 2) {
                p.s.box(x, 42, 6, x, 42, 6, bone);
                p.s.box(x, 42, 10, x, 42, 10, bone);
                p.s.box(x, 41, 7, x, 41, 7, bone);
                p.s.box(x, 41, 9, x, 41, 9, bone);
            }
            p.s.box(21, 45, 5, 22, 46, 5, p.paint("black"));
            p.s.box(21, 45, 11, 22, 46, 11, p.paint("black"));
            p.ledge(23, 2, 11);
        });
        piece(Theme.DINOS, "dig", 14, p -> {
            int side = p.wood("honey", 'x');
            p.s.box(0, 0, 0, 27, 5, 15, side);
            p.s.form(1, 1, 1, 26, 7, 14, (x, y, z) -> y < 3.6 + Math.sin(x * 0.5) + Math.cos(z * 0.6 + x * 0.2) ? p.plush("yellow") : 0);
            // what has been dug out so far
            p.s.rod(5, 5, 5, 13, 6, 9, 0.9, p.paint("white"));
            p.s.ball(5.0, 5.4, 4.6, 1.5, 1.2, 1.5, p.paint("white"));
            p.s.ball(13.6, 6.4, 9.6, 1.6, 1.2, 1.6, p.paint("white"));
            for (int k = 0; k < 5; k++) {
                p.s.box(17 + k, 4, 5 + k % 2, 17 + k, 7 - Math.abs(k - 2), 5 + k % 2, p.paint("white"));
            }
            p.s.drum(22.5, 5, 11.5, 10, 2.0, 2.8, p.rubber("red"));
            p.s.drum(22.5, 10, 11.5, 10, 2.0, 2.0, p.plush("yellow"));
            p.s.rod(8, 6, 12, 10, 13, 13, 0.7, p.wood("cherry", 'y'));
            p.s.box(7, 4, 11, 9, 6, 11, p.tin("blue"));
            p.ledge(15, 7, 12);
        });
        piece(Theme.DINOS, "nest", 18, p -> {
            p.s.form(2, 0, 1, 25, 9, 15, (x, y, z) -> {
                double a = (x + 0.5 - 14.0) / 11.4, b = (z + 0.5 - 8.0) / 7.2, q = Math.sqrt(a * a + b * b);
                return q < 0.86 + y * 0.02 && (q > 0.64 + y * 0.02 || y < 2) ? chance(x, y, z, 351) > 0.8 ? p.plush("lime") : p.m("bed_wicker") : -1;
            });
            String[] c = {"white", "light_blue", "yellow"};
            int[][] e = {{9, 6}, {15, 10}, {19, 6}};
            for (int i = 0; i < 3; i++) {
                String k = c[i];
                int ex = e[i][0], ez = e[i][1];
                p.s.form(ex - 4, 2, ez - 4, ex + 4, 13, ez + 4, (x, y, z) -> {
                    double t = (y - 2) / 10.0, r = 3.5 * Math.sin(Math.pow(Math.max(0.0, Math.min(1.0, 1.0 - t)), 0.72) * Math.PI), q = Math.hypot(x + 0.5 - ex, z + 0.5 - ez);
                    return q < Math.max(r, y == 2 ? 1.5 : 0.0) ? chance(x / 2, y / 2, z / 2, 352) > 0.8 ? p.paint("green") : p.paint(k) : -1;
                });
            }
            // from one of them somebody looks out
            p.s.box(8, 10, 5, 11, 14, 8, 0);
            p.s.ball(9.5, 12.0, 6.5, 2.4, 2.4, 2.2, p.plush("green"));
            p.s.set(8, 13, 8, p.paint("black"));
            p.s.set(11, 13, 8, p.paint("black"));
            p.s.box(7, 9, 9, 12, 9, 9, p.paint("white"));
            p.ledge(22, 10, 11);
        });
        piece(Theme.DINOS, "longneck", 60, p -> {
            int hide = p.plush("cyan"), belly = p.plush("light_blue"), spot = p.plush("blue");
            p.s.ball(12.0, 13.0, 8.0, 10.0, 8.0, 6.6, hide);
            p.s.ball(12.0, 11.0, 9.0, 9.0, 6.6, 6.4, belly);
            for (int[] l : new int[][]{{5, 4}, {18, 4}, {6, 12}, {17, 12}}) {
                p.s.drum(l[0] + 0.5, 0, l[1] + 0.5, 9, 2.8, 2.6, hide);
                p.s.box(l[0] - 1, 0, l[1] + 3, l[0] + 2, 0, l[1] + 3, p.paint("white"));
            }
            p.s.rod(3, 12, 7, 0, 5, 11, 2.0, hide);
            for (int k = 0; k <= 34; k++) {
                double t = k / 34.0;
                p.s.ball(19 + Math.sin(t * 2.4) * 4.0, 17 + t * 36, 8.0, 3.4 - t * 1.4, 1.8, 3.4 - t * 1.4, hide);
            }
            p.s.ball(22.5, 54.0, 9.5, 3.2, 2.8, 4.4, hide);
            p.s.ball(22.5, 52.8, 13.0, 2.2, 1.6, 2.0, belly);
            p.s.box(20, 55, 12, 20, 56, 12, p.paint("black"));
            p.s.box(24, 55, 12, 24, 56, 12, p.paint("black"));
            p.s.form(1, 14, 1, 26, 50, 15, (x, y, z) -> p.s.get(x, y, z) == hide && chance(x / 3, y / 3, z / 3, 353) > 0.86 ? spot : -1);
            p.ledge(10, 21, 8);
        });
        piece(Theme.DINOS, "rocks", 44, p -> {
            // boulders with boards between them, and in the cracks what glitters
            for (double[] b : new double[][]{{5, 5, 6, 6.0, 6.0, 5.6}, {21, 6, 6, 6.6, 7.0, 5.8}, {5, 20, 5, 5.0, 5.0, 4.8}, {22, 21, 5, 5.2, 5.6, 4.8}, {13, 34, 5, 4.6, 4.2, 4.4}}) {
                int c = p.paint(b[0] > 12 ? "gray" : "light_gray");
                p.s.form((int)(b[0] - b[3] - 1), (int)Math.max(0, b[1] - b[4] - 1), (int)Math.max(0, b[2] - b[5] - 1), (int)(b[0] + b[3] + 1), (int)(b[1] + b[4] + 1), (int)(b[2] + b[5] + 1), (x, y, z) -> {
                    double q = Math.pow(Math.abs((x + 0.5 - b[0]) / b[3]), 2.6) + Math.pow(Math.abs((y + 0.5 - b[1]) / b[4]), 2.6) + Math.pow(Math.abs((z + 0.5 - b[2]) / b[5]), 2.6);
                    return q < 1.0 + (chance(x / 2, y / 2, z / 2, 354) - 0.5) * 0.3 ? c : -1;
                });
            }
            for (int y : new int[]{13, 27}) {
                p.s.box(1, y, 1, 26, y + 1, 11, p.wood("honey", 'x'));
            }
            p.books(9, 18, 15, 1, 8, 10, 355);
            p.s.ball(13.0, 3.0, 7.0, 2.6, 3.0, 2.6, p.wood("cherry", 'y'));
            for (int[] g : new int[][]{{8, 29, 7}, {10, 29, 8}, {19, 29, 7}, {17, 29, 8}}) {
                p.s.box(g[0], g[1], g[2], g[0], g[1] + 2 + g[0] % 3, g[2], p.glow("crystal"));
            }
            p.ledge(14, 29, 9);
            p.ledge(12, 15, 10);
        });
        piece(Theme.DINOS, "ferns", 46, p -> {
            for (int[] f : new int[][]{{6, 8, 26}, {20, 7, 40}, {13, 11, 16}}) {
                p.s.drum(f[0] + 0.5, 0, f[1] + 0.5, 6, 3.2, 4.0, p.paint("orange"));
                for (int k = 0; k < 11; k++) {
                    double turn = k * 2.4, dx = Math.cos(turn), dz = Math.sin(turn) * 0.7;
                    for (int i = 0; i <= 16; i++) {
                        double t = i / 16.0, out = t * 7.6, up = 7 + (f[2] - 7) * (1.0 - Math.pow(1.0 - t, 2.0)) - t * t * f[2] * 0.42;
                        int x = (int)Math.round(f[0] + dx * out), z = (int)Math.round(f[1] + dz * out), y = (int)Math.round(up);
                        p.s.set(x, y, z, p.plush(k % 3 == 0 ? "lime" : "green"));
                        if (i > 4 && i % 2 == 0) {
                            p.s.set(x + (int)Math.signum(dz * 3), y, z - (int)Math.signum(dx * 3), p.plush(k % 3 == 0 ? "lime" : "green"));
                            p.s.set(x - (int)Math.signum(dz * 3), y, z + (int)Math.signum(dx * 3), p.plush(k % 3 == 0 ? "lime" : "green"));
                        }
                    }
                }
            }
        });
        toy(Theme.DINOS, "egg", p -> p.s.form(1, 0, 1, 11, 11, 11, (x, y, z) -> {
            double t = y / 11.0, r = 4.4 * Math.sin(Math.pow(Math.max(0.02, 1.0 - t), 0.72) * Math.PI), q = Math.hypot(x - 5.5, z - 5.5);
            return q < Math.max(r, y == 0 ? 2.0 : 0.0) ? chance(x / 2, y / 2, z / 2, 361) > 0.78 ? p.paint("orange") : p.paint("white") : -1;
        }));
        toy(Theme.DINOS, "plates", p -> {
            // one with plates along its back
            int hide = p.rubber("orange"), plate = p.rubber("red");
            p.s.ball(6.0, 4.4, 6.0, 5.0, 3.0, 2.6, hide);
            for (int[] l : new int[][]{{3, 4}, {8, 4}, {3, 7}, {8, 7}}) {
                p.s.box(l[0], 0, l[1], l[0] + 1, 2, l[1], hide);
            }
            p.s.box(0, 3, 5, 1, 4, 6, hide);
            p.s.box(10, 3, 5, 11, 5, 6, hide);
            for (int k = 0; k < 4; k++) {
                p.s.box(2 + k * 2, 7, 5 + k % 2, 3 + k * 2, 8 + (k == 1 || k == 2 ? 1 : 0), 5 + k % 2, plate);
            }
            p.s.set(11, 5, 7, p.paint("black"));
        });
        toy(Theme.DINOS, "rex", p -> {
            int hide = p.rubber("green");
            for (int z : new int[]{4, 8}) {
                p.s.rod(5, 6, z, 6, 1, z, 1.0, hide);
                p.s.box(5, 0, z, 8, 0, z, hide);
            }
            p.s.rod(1, 5, 6, 5, 7, 6, 1.4, hide);
            p.s.rod(5, 7, 6, 8, 12, 6, 2.2, hide);
            p.s.box(6, 13, 4, 11, 16, 8, hide);
            p.s.box(8, 13, 4, 11, 13, 8, p.paint("white"));
            p.s.box(8, 12, 5, 11, 12, 7, hide);
            p.s.set(8, 15, 3, p.paint("yellow"));
            p.s.set(8, 15, 9, p.paint("yellow"));
            p.s.box(9, 9, 5, 10, 9, 5, hide);
            p.s.box(9, 9, 7, 10, 9, 7, hide);
        });
        toy(Theme.DINOS, "bone", p -> {
            p.s.rod(3, 1.5, 3, 9, 1.5, 9, 1.2, p.paint("white"));
            for (double[] b : new double[][]{{1.8, 3.4}, {3.4, 1.8}, {8.8, 10.4}, {10.4, 8.8}}) {
                p.s.ball(b[0], 1.8, b[1], 1.7, 1.7, 1.7, p.paint("white"));
            }
        });
        toy(Theme.DINOS, "stump", p -> {
            p.s.drum(6.0, 0, 6.0, 6, 5.0, 4.2, p.wood("walnut", 'y'));
            p.s.drum(6.0, 7, 6.0, 7, 4.0, 4.0, p.wood("pine", 'y'));
            p.s.drum(3.0, 0, 11.0, 2, 0.8, 0.8, p.paint("white"));
            p.s.drum(3.0, 3, 11.0, 3, 1.6, 1.6, p.paint("red"));
        });

        // -------------------------------------------------------------- the country house
        piece(Theme.DACHA, "stove", 60, p -> {
            // whitewashed every spring; the cat's place is on top of it
            int white = p.paint("white"), tile = p.paint("light_blue");
            p.s.box(1, 0, 0, 26, 38, 13, white);
            p.s.box(0, 38, 0, 27, 39, 14, white);
            p.s.box(6, 40, 0, 21, 60, 8, white);
            p.s.box(5, 52, 0, 22, 53, 9, tile);
            for (int x = 1; x <= 26; x++) {
                for (int y = 26; y <= 35; y++) {
                    if (Math.floorMod(x, 5) == 1 || Math.floorMod(y - 26, 5) == 0) {
                        p.s.set(x, y, 13, tile);
                    } else if (Math.floorMod(x, 5) == 3 && Math.floorMod(y - 26, 5) > 1 && Math.floorMod(y - 26, 5) < 4) {
                        p.s.set(x, y, 13, p.paint("blue"));
                    }
                }
            }
            // the mouth of it, and the fire that has been left to burn low
            p.s.form(8, 7, 5, 19, 20, 14, (x, y, z) -> y < 14 || Math.hypot(x - 13.5, y - 14) < 6.0 ? z == 5 ? p.paint("black") : 0 : -1);
            p.s.form(7, 6, 13, 20, 21, 13, (x, y, z) -> (y < 14 ? Math.abs(x - 13.5) > 6.0 : Math.hypot(x - 13.5, y - 14) > 6.0) && (y < 14 || Math.hypot(x - 13.5, y - 14) < 7.4) ? p.paint("red") : -1);
            p.s.box(9, 7, 7, 18, 7, 11, p.paint("black"));
            for (int x = 9; x <= 18; x++) {
                p.s.box(x, 8, 8 + x % 3, x, 8 + (int)(chance(x, 0, 0, 371) * 2.6), 8 + x % 3, p.glow("ember"));
            }
            p.s.box(4, 0, 14, 23, 4, 16, p.metal("steel"));
            p.s.drum(4.5, 40, 9.5, 45, 2.6, 2.0, p.metal("copper"));
            p.s.rod(7, 42, 9, 9, 45, 9, 0.6, p.metal("copper"));
            p.ledge(24, 40, 10);
        });
        piece(Theme.DACHA, "dresser", 58, p -> {
            int wood = p.wood("honey", 'y'), dark = p.wood("walnut", 'x');
            p.s.box(1, 2, 0, 26, 22, 12, wood);
            p.legs(1, 0, 26, 12, 2, 2, dark);
            for (int k = 0; k < 2; k++) {
                p.s.box(2 + k * 12, 4, 12, 13 + k * 12, 15, 12, p.wood("pine", 'y'));
                p.s.box(2 + k * 12, 17, 12, 13 + k * 12, 20, 12, p.wood("pine", 'x'));
                p.s.set(7 + k * 12, 18, 13, p.metal("brass"));
                p.s.set(11 + k * 6, 10, 13, p.metal("brass"));
            }
            p.s.box(0, 23, 0, 27, 24, 14, dark);
            p.s.box(2, 25, 0, 25, 54, 8, wood);
            p.s.box(4, 27, 1, 23, 52, 8, 0);
            p.s.box(1, 55, 0, 26, 56, 9, dark);
            p.s.box(4, 39, 1, 23, 39, 7, p.wood("pine", 'x'));
            // what stands behind its glass: the good cups, and jam
            String[] jam = {"red", "purple", "orange", "magenta"};
            for (int k = 0; k < 4; k++) {
                p.s.drum(6.5 + k * 5, 27, 4.5, 31, 1.9, 1.9, p.paint(jam[k]));
                p.s.drum(6.5 + k * 5, 32, 4.5, 32, 2.1, 2.1, p.cloth("white"));
                p.s.drum(6.5 + k * 5, 40, 4.5, 42, 1.4, 2.0, p.paint(k % 2 == 0 ? "white" : "light_blue"));
            }
            for (int k = 0; k < 3; k++) {
                double mid = 6.5 + k * 7;
                p.s.form(4 + k * 7, 44, 1, 9 + k * 7, 50, 1, (x, y, z) -> Math.hypot(x - mid, y - 47) < 2.9 ? Math.hypot(x - mid, y - 47) > 1.8 ? p.paint("blue") : p.paint("white") : -1);
            }
            p.s.box(4, 27, 8, 23, 52, 8, p.m("bed_pane"));
            p.s.box(13, 27, 8, 14, 52, 8, wood);
            // a samovar on the board before it
            p.s.drum(7.0, 25, 11.0, 25, 2.2, 2.2, p.metal("brass"));
            p.s.ball(7.0, 28.6, 11.0, 2.8, 3.0, 2.6, p.metal("brass"));
            p.s.drum(7.0, 32, 11.0, 33, 1.4, 1.2, p.metal("brass"));
            p.ledge(19, 25, 11);
            p.ledge(13, 57, 5);
        });
        piece(Theme.DACHA, "trunk", 21, p -> {
            int wood = p.wood("walnut", 'x'), iron = p.metal("steel");
            p.s.box(2, 0, 1, 25, 11, 13, wood);
            for (int x : new int[]{2, 9, 18, 25}) {
                p.s.box(x, 0, 13, x, 11, 13, iron);
            }
            p.s.box(1, 12, 0, 26, 13, 14, wood);
            p.s.box(12, 9, 14, 15, 13, 14, p.metal("brass"));
            // a runner over it, and three pillows, each less than the one under it, and lace over all
            for (int z = 0; z <= 14; z++) {
                p.s.box(4, 14, z, 14, 14, z, p.knit(new String[]{"red", "yellow", "green", "blue", "white"}[z / 2 % 5]));
            }
            for (int k = 0; k < 3; k++) {
                double r = 5.0 - k * 1.1, y = 15.5 + k * 2.2;
                p.s.form(14, 14, 1, 26, 22, 13, (x, yy, z) -> Math.pow(Math.abs((x + 0.5 - 20.0) / r), 3.0) + Math.pow(Math.abs((z + 0.5 - 7.0) / r), 3.0) + Math.pow(Math.abs((yy + 0.5 - y) / 1.5), 2.0) < 1.0 ? p.cloth("white") : -1);
            }
            p.ledge(8, 15, 8);
        });
        piece(Theme.DACHA, "sewing", 30, p -> {
            int iron = p.paint("black"), gold = p.metal("brass"), top = p.wood("cherry", 'x');
            p.s.box(1, 17, 1, 26, 18, 13, top);
            for (int x : new int[]{3, 24}) {
                p.s.rod(x, 0, 2, x, 16, 11, 0.7, iron);
                p.s.rod(x, 0, 11, x, 16, 2, 0.7, iron);
                p.s.box(x, 0, 1, x, 0, 12, iron);
            }
            p.s.box(8, 2, 4, 19, 2, 9, iron);
            p.s.form(20, 3, 6, 21, 13, 14, (x, y, z) -> {
                double q = Math.hypot(y - 8, z - 9);
                return q < 4.8 && q > 3.6 || q < 1.0 || Math.abs(y - 8) < 0.6 && q < 4 ? iron : -1;
            });
            // the machine: a black back like a cat's, and letters of gold
            p.s.box(6, 19, 5, 21, 19, 9, iron);
            p.s.box(18, 20, 6, 21, 27, 8, iron);
            p.s.box(6, 25, 6, 21, 28, 8, iron);
            p.s.box(6, 20, 6, 8, 25, 8, iron);
            p.s.box(7, 20, 7, 7, 20, 7, p.metal("steel"));
            p.s.box(10, 26, 9, 16, 27, 9, gold);
            p.s.form(22, 21, 4, 23, 28, 10, (x, y, z) -> Math.hypot(y - 24.5, z - 7) < 3.2 ? p.metal("steel") : -1);
            p.s.drum(12.5, 29, 7.5, 30, 1.0, 1.0, p.knit("red"));
            for (int k = 0; k < 9; k++) {
                p.s.box(2 + k / 3, 19 - Math.max(0, k - 5) * 3, 9 + k / 2, 9, 19 - Math.max(0, k - 5) * 3, 9 + k / 2, p.cloth(k % 2 == 0 ? "pink" : "white"));
            }
            p.ledge(3, 19, 4);
        });
        piece(Theme.DACHA, "telly", 46, p -> {
            int wood = p.wood("honey", 'x');
            for (int[] l : new int[][]{{4, 3}, {23, 3}, {4, 12}, {23, 12}}) {
                p.s.rod(l[0], 0, l[1], l[0] + (l[0] < 13 ? 1.5 : -1.5), 13, l[1], 0.9, p.wood("walnut", 'y'));
            }
            p.s.box(2, 14, 1, 25, 33, 13, wood);
            p.s.box(4, 16, 13, 18, 31, 13, p.paint("white"));
            p.s.box(5, 17, 13, 17, 30, 13, p.paint("gray"));
            for (int k = 0; k < 5; k++) {
                p.s.box(7 + k, 27 - k / 2, 13, 8 + k, 27 - k / 2, 13, p.paint("light_gray"));
            }
            p.s.box(21, 27, 14, 23, 29, 14, p.metal("brass"));
            p.s.box(21, 22, 14, 23, 24, 14, p.metal("brass"));
            for (int y = 16; y < 21; y += 2) {
                p.s.box(20, y, 13, 24, y, 13, p.wood("walnut", 'x'));
            }
            // a doily, and an elephant with his six brothers left out; two feelers for the picture
            p.s.box(6, 34, 2, 21, 34, 12, p.cloth("white"));
            p.s.ball(11.5, 37.0, 8.0, 2.8, 2.2, 2.0, p.paint("light_gray"));
            p.s.ball(14.6, 37.6, 8.0, 1.6, 1.6, 1.6, p.paint("light_gray"));
            p.s.box(16, 35, 8, 16, 37, 8, p.paint("light_gray"));
            p.s.box(9, 34, 7, 13, 35, 9, p.paint("light_gray"));
            p.s.rod(17, 34, 4, 10, 46, 2, 0.5, p.metal("steel"));
            p.s.rod(17, 34, 4, 25, 45, 2, 0.5, p.metal("steel"));
            p.ledge(20, 35, 9);
        });
        piece(Theme.DACHA, "table", 28, p -> {
            p.legs(3, 2, 24, 13, 15, 2, p.wood("walnut", 'y'));
            // the oilcloth, checked, hanging a little over
            for (int x = 1; x <= 26; x++) {
                for (int z = 0; z <= 15; z++) {
                    int c = p.rubber((x / 3 + z / 3) % 2 == 0 ? "white" : "red");
                    p.s.set(x, 16, z, c);
                    if (z == 15 || x == 1 || x == 26) {
                        p.s.box(x, 12, z, x, 15, z, p.rubber((x / 3 + z / 3) % 2 == 0 ? "red" : "white"));
                    }
                }
            }
            p.s.drum(8.0, 17, 6.0, 17, 4.4, 4.4, p.paint("white"));
            for (int[] b : new int[][]{{7, 5}, {9, 7}, {7, 8}, {10, 4}}) {
                p.s.form(b[0] - 2, 18, b[1] - 2, b[0] + 2, 19, b[1] + 2, (x, y, z) -> {
                    double q = Math.hypot(x - b[0], z - b[1]);
                    return q < 2.2 && q > 0.8 && y == 18 + (b[0] + b[1]) % 2 ? p.wood("honey", 'y') : -1;
                });
            }
            p.s.drum(18.5, 17, 5.5, 21, 2.4, 2.4, p.paint("red"));
            p.s.drum(18.5, 22, 5.5, 22, 2.6, 2.6, p.cloth("white"));
            p.s.drum(22.0, 17, 10.0, 19, 1.4, 2.0, p.paint("light_blue"));
            p.s.drum(13.5, 17, 11.0, 23, 1.6, 1.2, p.paint("light_blue"));
            for (int k = 0; k < 6; k++) {
                p.s.rod(13.5, 23, 11, 13.5 + Math.cos(k) * 3.0, 27, 11 + Math.sin(k) * 2.6, 0.5, p.plush("green"));
                p.s.ball(13.5 + Math.cos(k) * 3.0, 27.6, 11 + Math.sin(k) * 2.6, 1.2, 1.0, 1.2, p.plush(k % 2 == 0 ? "white" : "yellow"));
            }
            p.ledge(5, 17, 12);
        });
        toy(Theme.DACHA, "dolls", p -> {
            // one in another, all of them out
            int[][] d = {{3, 4, 9}, {8, 3, 7}, {9, 8, 5}, {5, 9, 4}};
            for (int i = 0; i < d.length; i++) {
                int h = d[i][2];
                double r = h * 0.30;
                int cx = d[i][0], cz = d[i][1];
                p.s.form(0, 0, 0, 11, h, 11, (x, y, z) -> {
                    double t = y / (double)h, w = t < 0.6 ? r * (0.8 + 0.3 * Math.sin(t / 0.6 * Math.PI)) : r * 0.86 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((t - 0.72) / 0.3, 2.0)));
                    return Math.hypot(x - cx, z - cz) <= w ? t > 0.62 ? z > cz && t < 0.88 ? p.paint("pink") : p.paint("red") : z > cz && Math.floorMod(x + y, 3) == 0 ? p.paint("yellow") : p.paint("red") : -1;
                });
            }
        });
        toy(Theme.DACHA, "ball", p -> p.s.form(0, 0, 0, 11, 11, 11, (x, y, z) -> Math.hypot(Math.hypot(x - 5.5, y - 5.0), z - 5.5) < 5.4 ? y == 5 ? p.rubber("white") : y > 5 ? p.rubber("red") : p.rubber("blue") : -1));
        toy(Theme.DACHA, "truck", p -> {
            p.s.box(1, 2, 3, 10, 3, 8, p.wood("honey", 'x'));
            p.s.box(8, 4, 3, 10, 7, 8, p.paint("lime"));
            p.s.box(1, 4, 3, 6, 6, 3, p.paint("yellow"));
            p.s.box(1, 4, 8, 6, 6, 8, p.paint("yellow"));
            p.s.box(1, 4, 3, 1, 6, 8, p.paint("yellow"));
            for (int x : new int[]{2, 8}) {
                for (int z : new int[]{2, 9}) {
                    p.s.form(x - 1, 0, z, x + 2, 3, z, (px, y, pz) -> Math.hypot(px - x - 0.5, y - 1.5) < 1.9 ? p.wood("cherry", 'z') : -1);
                }
            }
        });
        toy(Theme.DACHA, "duck", p -> {
            p.s.ball(5.0, 4.0, 6.0, 4.4, 3.4, 3.0, p.paint("yellow"));
            p.s.ball(9.0, 8.4, 6.0, 2.4, 2.4, 2.2, p.paint("yellow"));
            p.s.box(11, 7, 5, 11, 8, 6, p.paint("orange"));
            p.s.set(9, 9, 8, p.paint("black"));
            p.s.set(9, 9, 3, p.paint("black"));
            for (int x : new int[]{3, 7}) {
                p.s.box(x, 0, 3, x + 1, 1, 3, p.paint("red"));
                p.s.box(x, 0, 8, x + 1, 1, 8, p.paint("red"));
            }
        });
        toy(Theme.DACHA, "basket", p -> {
            p.s.form(0, 0, 1, 11, 7, 11, (x, y, z) -> {
                double a = (x - 5.5) / 5.4, b = (z - 6.0) / 4.4, q = Math.sqrt(a * a + b * b);
                return q < 0.9 + y * 0.02 && (q > 0.68 || y == 0) ? p.m("bed_wicker") : q < 0.7 && y < 6 ? p.paint(chance(x / 2, y, z / 2, 381) > 0.5 ? "red" : "lime") : -1;
            });
            p.s.form(0, 7, 5, 11, 13, 6, (x, y, z) -> Math.abs(Math.hypot(x - 5.5, y - 7) - 5.0) < 0.7 ? p.m("bed_wicker") : -1);
        });
    }

    // ------------------------------------------------------------------ what hangs under the ceiling
    static void hangs(Theme t, Sheet to, int cx, int top, int cz) {
        Pieces p = new Pieces(to);
        int cord = p.m("bed_yarn_up[color=white]");
        switch (t) {
            case PIRATES -> {
                // a net with a star of the sea in it, and glass floats
                for (int x = cx - 16; x <= cx + 16; x++) {
                    for (int z = cz - 14; z <= cz + 14; z++) {
                        int sag = (int)(8.0 * (1.0 - Math.pow((x - cx) / 16.0, 2.0)) * (1.0 - Math.pow((z - cz) / 14.0, 2.0)));
                        if (Math.floorMod(x + z, 5) == 0 || Math.floorMod(x - z, 5) == 0) {
                            to.set(x, top - sag, z, p.knit("yellow"));
                        }
                    }
                }
                for (int[] f : new int[][]{{-7, -4}, {6, 5}, {2, -8}}) {
                    to.ball(cx + f[0] + 0.5, top - 5.0, cz + f[1] + 0.5, 2.6, 2.6, 2.6, p.paint(f[0] < 0 ? "cyan" : f[0] > 3 ? "lime" : "red"));
                }
            }
            case SPACE -> {
                // the sun and those that go round her, each on its thread
                to.box(cx, top - 10, cz, cx, top, cz, cord);
                to.ball(cx + 0.5, top - 15.0, cz + 0.5, 5.4, 5.4, 5.4, p.glow("bulb_off"));
                Object[][] all = {{12, 2.2, "orange", 6, 0.6}, {17, 2.8, "light_blue", 9, 2.4}, {22, 2.0, "red", 5, 4.2}, {27, 3.8, "yellow", 11, 5.5}, {15, 1.6, "white", 13, 3.6}};
                for (Object[] a : all) {
                    double r = (Integer)a[0], turn = (Double)a[4];
                    int x = (int)Math.round(cx + Math.cos(turn) * r), z = (int)Math.round(cz + Math.sin(turn) * r), low = (Integer)a[3];
                    to.box(x, top - low, z, x, top, z, cord);
                    to.ball(x + 0.5, top - low - (Double)a[1], z + 0.5, (Double)a[1], (Double)a[1], (Double)a[1], p.paint((String)a[2]));
                }
            }
            case CASTLE -> {
                // flags on strings from one wall to the other
                String[] c = {"red", "yellow", "light_blue", "lime", "magenta"};
                for (int row = -1; row <= 1; row++) {
                    int z = cz + row * 18;
                    for (int x = 52; x <= Nursery.X1 - 1; x++) {
                        int y = top - 2 - (int)(5.0 * Math.sin((x - 52) / (double)(Nursery.X1 - 53) * Math.PI));
                        to.set(x, y, z, p.m("bed_yarn[color=white]"));
                        int k = Math.floorMod(x, 9);
                        if (k > 0 && k < 8) {
                            to.box(x, y - 1 - (k < 4 ? k : 8 - k), z, x, y - 1, z, p.cloth(c[Math.floorMod(x / 9 + row, 5)]));
                        }
                    }
                }
            }
            case DINOS -> {
                // one that flies, with its wings out
                for (int side = -1; side <= 1; side += 2) {
                    for (int i = 0; i <= 20; i++) {
                        int wide = (int)(9 - i * 0.4 + (i % 6 == 0 ? 1 : 0));
                        to.box(cx + side * i, top - 14 + (int)(Math.sin(i * 0.16) * 3.0), cz - wide / 2, cx + side * i, top - 14 + (int)(Math.sin(i * 0.16) * 3.0), cz + wide - 3, p.plush(i > 17 ? "yellow" : "orange"));
                    }
                }
                to.ball(cx + 0.5, top - 14.0, cz + 0.5, 3.0, 2.6, 7.0, p.plush("brown"));
                to.rod(cx, top - 13, cz + 6, cx, top - 12, cz + 13, 1.4, p.plush("brown"));
                to.rod(cx, top - 12, cz + 13, cx, top - 13, cz + 20, 0.9, p.paint("yellow"));
                to.rod(cx, top - 11, cz + 13, cx, top - 8, cz + 8, 0.8, p.plush("red"));
                to.box(cx - 6, top - 12, cz, cx - 6, top, cz, cord);
                to.box(cx + 6, top - 12, cz, cx + 6, top, cz, cord);
            }
            case DACHA -> {
                // a lampshade, dark now, and flypaper; and a string of what was gathered in the wood
                to.box(cx, top - 14, cz, cx, top, cz, p.cloth("brown"));
                to.form(cx - 11, top - 24, cz - 11, cx + 11, top - 13, cz + 11, (x, y, z) -> {
                    double r = 10.0 - (y - top + 24) * 0.62, q = Math.hypot(x - cx, z - cz);
                    return q > r || q < r - 1.3 ? -1 : y == top - 24 ? Math.floorMod(x + z, 2) == 0 ? p.cloth("yellow") : -1 : p.cloth("orange");
                });
                for (int x = 100; x <= 116; x++) {
                    int y = top - 8 - (int)(4.0 * Math.sin((x - 100) / 16.0 * Math.PI));
                    to.set(x, y, cz + 40, p.m("bed_yarn[color=white]"));
                    if (x % 2 == 0) {
                        to.box(x, y - 1, cz + 40, x, y - 1, cz + 40, p.plush("brown"));
                    }
                }
            }
        }
    }
}
