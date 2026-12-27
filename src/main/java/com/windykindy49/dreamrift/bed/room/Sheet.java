package com.windykindy49.dreamrift.bed.room;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What the child's room is drawn on: one number for each spot of it, and beside it the list of what the numbers stand for, written as the
 * game writes a block with its properties. It knows nothing of the game, so that the room can be drawn and looked at without it. A lesser
 * sheet holds one place of the room only, or a place beyond its walls; it is told where on the same measure it lies.
 */
public final class Sheet {
    /** How far the sheet goes beyond the room itself on each side: the thickness of its walls, and a little air. */
    public static final int PAD = 4, X = Room.W + PAD * 2, Z = Room.L + PAD * 2, Y = 140, BELOW = 4;
    /** The two corners of what this sheet holds, both counted in. */
    public final int x0, y0, z0, x1, y1, z1;
    private final int wide, deep;
    private final short[] at;
    private final List<String> names = new ArrayList<>();
    private final Map<String, Integer> index = new HashMap<>();

    /** The sheet of the whole room. */
    public Sheet() {
        this(-PAD, -BELOW, -PAD, X - PAD - 1, Y - BELOW - 1, Z - PAD - 1);
    }

    public Sheet(int x0, int y0, int z0, int x1, int y1, int z1) {
        this.x0 = x0;
        this.y0 = y0;
        this.z0 = z0;
        this.x1 = x1;
        this.y1 = y1;
        this.z1 = z1;
        this.wide = x1 - x0 + 1;
        this.deep = z1 - z0 + 1;
        this.at = new short[this.wide * this.deep * (y1 - y0 + 1)];
        this.of("minecraft:air");
    }

    /** Takes over what another sheet has where the two lie over each other. */
    public Sheet over(Sheet other) {
        int[] as = new int[other.names.size()];
        java.util.Arrays.fill(as, -1);
        for (int y = Math.max(this.y0, other.y0); y <= Math.min(this.y1, other.y1); y++) {
            for (int z = Math.max(this.z0, other.z0); z <= Math.min(this.z1, other.z1); z++) {
                for (int x = Math.max(this.x0, other.x0); x <= Math.min(this.x1, other.x1); x++) {
                    int n = other.get(x, y, z);
                    if (as[n] < 0) {
                        as[n] = this.of(other.names.get(n));
                    }
                    this.set(x, y, z, as[n]);
                }
            }
        }
        return this;
    }

    /** The number of a block written as {@code bed_wood[tone=honey,axis=x]}; without a namespace it is one of the mod's. */
    public int of(String state) {
        String full = state.indexOf(':') >= 0 ? state : "dreamrift:" + state;
        Integer i = this.index.get(full);
        if (i == null) {
            i = this.names.size();
            this.names.add(full);
            this.index.put(full, i);
        }
        return i;
    }

    public List<String> names() {
        return this.names;
    }

    public boolean inside(int x, int y, int z) {
        return x >= this.x0 && x <= this.x1 && z >= this.z0 && z <= this.z1 && y >= this.y0 && y <= this.y1;
    }

    private int spot(int x, int y, int z) {
        return ((y - this.y0) * this.deep + z - this.z0) * this.wide + x - this.x0;
    }

    /** What stands on a spot, as it is written. */
    public String name(int x, int y, int z) {
        return this.names.get(this.get(x, y, z));
    }

    public int get(int x, int y, int z) {
        return this.inside(x, y, z) ? this.at[this.spot(x, y, z)] & 0xFFFF : 0;
    }

    public void set(int x, int y, int z, int what) {
        if (this.inside(x, y, z)) {
            this.at[this.spot(x, y, z)] = (short)what;
        }
    }

    public void set(int x, int y, int z, String what) {
        this.set(x, y, z, this.of(what));
    }

    /** Fills a box, both corners counted in. */
    public void box(int x0, int y0, int z0, int x1, int y1, int z1, int what) {
        for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
                for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
                    this.set(x, y, z, what);
                }
            }
        }
    }

    public void box(int x0, int y0, int z0, int x1, int y1, int z1, String what) {
        this.box(x0, y0, z0, x1, y1, z1, this.of(what));
    }

    /** What one spot of a form is made of: a number, or -1 where the form does not reach. */
    public interface Form {
        int at(int x, int y, int z);
    }

    public void form(int x0, int y0, int z0, int x1, int y1, int z1, Form form) {
        for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    int w = form.at(x, y, z);
                    if (w >= 0) {
                        this.set(x, y, z, w);
                    }
                }
            }
        }
    }

    /** A ball, or an egg: the middle may lie between spots. */
    public void ball(double cx, double cy, double cz, double rx, double ry, double rz, int what) {
        this.form((int)Math.floor(cx - rx), (int)Math.floor(cy - ry), (int)Math.floor(cz - rz), (int)Math.ceil(cx + rx), (int)Math.ceil(cy + ry), (int)Math.ceil(cz + rz), (x, y, z) -> {
            double a = (x + 0.5 - cx) / rx, b = (y + 0.5 - cy) / ry, c = (z + 0.5 - cz) / rz;
            return a * a + b * b + c * c <= 1.0 ? what : -1;
        });
    }

    /** An upright round thing whose width may change from foot to top. */
    public void drum(double cx, int y0, double cz, int y1, double r0, double r1, int what) {
        double most = Math.max(r0, r1);
        this.form((int)Math.floor(cx - most), y0, (int)Math.floor(cz - most), (int)Math.ceil(cx + most), y1, (int)Math.ceil(cz + most), (x, y, z) -> {
            double t = y1 == y0 ? 0.0 : (y - y0) / (double)(y1 - y0), r = r0 + (r1 - r0) * t;
            double a = x + 0.5 - cx, c = z + 0.5 - cz;
            return a * a + c * c <= r * r ? what : -1;
        });
    }

    /** A rod from one point to another, as thick as told. */
    public void rod(double x0, double y0, double z0, double x1, double y1, double z1, double r, int what) {
        double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, len = dx * dx + dy * dy + dz * dz;
        this.form((int)Math.floor(Math.min(x0, x1) - r), (int)Math.floor(Math.min(y0, y1) - r), (int)Math.floor(Math.min(z0, z1) - r),
            (int)Math.ceil(Math.max(x0, x1) + r), (int)Math.ceil(Math.max(y0, y1) + r), (int)Math.ceil(Math.max(z0, z1) + r), (x, y, z) -> {
                double px = x + 0.5 - x0, py = y + 0.5 - y0, pz = z + 0.5 - z0;
                double t = len == 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, (px * dx + py * dy + pz * dz) / len));
                double a = px - dx * t, b = py - dy * t, c = pz - dz * t;
                return a * a + b * b + c * c <= r * r ? what : -1;
            });
    }

    /** Lays a lesser sheet on this one, turned: 0 as it is drawn (its back to the north), 1 with its back to the east, 2 to the south, 3 to the west. {@code x, y, z}: where the corner of it that is drawn at nought comes to lie. Air is left out. */
    public void stamp(Sheet p, int turn, int x, int y, int z) {
        int[] as = new int[p.names.size()];
        java.util.Arrays.fill(as, -1);
        for (int py = p.y0; py <= p.y1; py++) {
            for (int pz = p.z0; pz <= p.z1; pz++) {
                for (int px = p.x0; px <= p.x1; px++) {
                    int n = p.get(px, py, pz);
                    if (n == 0) {
                        continue;
                    }
                    if (as[n] < 0) {
                        as[n] = this.of(turned(p.names.get(n), turn));
                    }
                    int ax = turn == 0 ? px : turn == 1 ? -pz : turn == 2 ? -px : pz, az = turn == 0 ? pz : turn == 1 ? px : turn == 2 ? -pz : -px;
                    this.set(x + ax, y + py, z + az, as[n]);
                }
            }
        }
    }

    private static final String[] SIDES = {"south", "west", "north", "east"};

    /** The same block when what it is part of is turned by so many quarters. */
    static String turned(String state, int turn) {
        if (turn % 2 == 1) {
            state = state.contains("axis=x") ? state.replace("axis=x", "axis=z") : state.replace("axis=z", "axis=x");
        }
        int f = state.indexOf("facing=");
        if (f >= 0) {
            for (int i = 0; i < 4; i++) {
                if (state.startsWith(SIDES[i], f + 7)) {
                    return state.substring(0, f + 7) + SIDES[(i + turn) % 4] + state.substring(f + 7 + SIDES[i].length());
                }
            }
        }
        return state;
    }

    /** A number that is the same each time for the same spot, 0 to 1. */
    public static double chance(int a, int b, int c, int seed) {
        long h = a * 374761393L + b * 668265263L + c * 2147483647L + seed * 1274126177L;
        h = (h ^ h >>> 13) * 1274126177L;
        h ^= h >>> 16;
        h *= 0x9E3779B97F4A7C15L;
        h ^= h >>> 32;
        return (h & 0xFFFFFF) / (double)0x1000000;
    }
}
