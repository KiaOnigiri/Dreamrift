package com.windykindy49.dreamrift.bed.room;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What the child's room is drawn on: one number for each spot of it, and beside it the list of what the numbers stand for, written as the
 * game writes a block with its properties. It knows nothing of the game, so that the room can be drawn and looked at without it.
 */
public final class Sheet {
    /** How far the sheet goes beyond the room itself on each side: the thickness of its walls, and a little air. */
    public static final int PAD = 4, X = Room.W + PAD * 2, Z = Room.L + PAD * 2, Y = 140, BELOW = 4;
    private final short[] at = new short[X * Z * Y];
    private final List<String> names = new ArrayList<>();
    private final Map<String, Integer> index = new HashMap<>();

    public Sheet() {
        this.of("minecraft:air");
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

    public static boolean inside(int x, int y, int z) {
        return x >= -PAD && x < X - PAD && z >= -PAD && z < Z - PAD && y >= -BELOW && y < Y - BELOW;
    }

    private static int spot(int x, int y, int z) {
        return ((y + BELOW) * Z + z + PAD) * X + x + PAD;
    }

    public int get(int x, int y, int z) {
        return inside(x, y, z) ? this.at[spot(x, y, z)] & 0xFFFF : 0;
    }

    public void set(int x, int y, int z, int what) {
        if (inside(x, y, z)) {
            this.at[spot(x, y, z)] = (short)what;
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
