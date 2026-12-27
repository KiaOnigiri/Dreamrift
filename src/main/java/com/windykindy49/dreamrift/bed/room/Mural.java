package com.windykindy49.dreamrift.bed.room;

/** A wall of somebody else's nursery, painted block by block like a picture: along the wall from left to right as it is counted in the room, and up from the floor. */
public final class Mural {
    interface Ink {
        String at(int a, int y);
    }

    final int wide, high;
    private final String[] on;

    Mural(int wide, int high) {
        this.wide = wide;
        this.high = high;
        this.on = new String[wide * high];
    }

    String at(int a, int y) {
        return a < 0 || y < 0 || a >= this.wide || y >= this.high ? null : this.on[y * this.wide + a];
    }

    Mural dot(int a, int y, String ink) {
        if (a >= 0 && y >= 0 && a < this.wide && y < this.high && ink != null) {
            this.on[y * this.wide + a] = ink;
        }
        return this;
    }

    /** Cuts a hole. */
    Mural clear(int a0, int y0, int a1, int y1) {
        for (int y = Math.max(0, y0); y <= Math.min(this.high - 1, y1); y++) {
            for (int a = Math.max(0, a0); a <= Math.min(this.wide - 1, a1); a++) {
                this.on[y * this.wide + a] = null;
            }
        }
        return this;
    }

    Mural fill(Ink ink) {
        return this.box(0, 0, this.wide - 1, this.high - 1, ink);
    }

    Mural box(int a0, int y0, int a1, int y1, Ink ink) {
        for (int y = Math.max(0, y0); y <= Math.min(this.high - 1, y1); y++) {
            for (int a = Math.max(0, a0); a <= Math.min(this.wide - 1, a1); a++) {
                this.dot(a, y, ink.at(a, y));
            }
        }
        return this;
    }

    Mural box(int a0, int y0, int a1, int y1, String ink) {
        return this.box(a0, y0, a1, y1, (a, y) -> ink);
    }

    Mural disc(double ca, double cy, double ra, double ry, String ink) {
        return this.box((int)Math.floor(ca - ra), (int)Math.floor(cy - ry), (int)Math.ceil(ca + ra), (int)Math.ceil(cy + ry), (a, y) -> {
            double p = (a + 0.5 - ca) / ra, q = (y + 0.5 - cy) / ry;
            return p * p + q * q <= 1.0 ? ink : null;
        });
    }

    /** A line as thick as told. */
    Mural line(double a0, double y0, double a1, double y1, double thick, String ink) {
        double da = a1 - a0, dy = y1 - y0, l = da * da + dy * dy;
        return this.box((int)Math.floor(Math.min(a0, a1) - thick), (int)Math.floor(Math.min(y0, y1) - thick), (int)Math.ceil(Math.max(a0, a1) + thick), (int)Math.ceil(Math.max(y0, y1) + thick), (a, y) -> {
            double pa = a + 0.5 - a0, py = y + 0.5 - y0, t = l == 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, (pa * da + py * dy) / l));
            return Math.hypot(pa - da * t, py - dy * t) <= thick * 0.5 ? ink : null;
        });
    }

    /** A flat shape between its corners: a, y, a, y, ... */
    Mural poly(String ink, double... at) {
        double a0 = 1.0E9, a1 = -1.0E9, y0 = 1.0E9, y1 = -1.0E9;
        int n = at.length / 2;
        for (int i = 0; i < n; i++) {
            a0 = Math.min(a0, at[i * 2]);
            a1 = Math.max(a1, at[i * 2]);
            y0 = Math.min(y0, at[i * 2 + 1]);
            y1 = Math.max(y1, at[i * 2 + 1]);
        }
        return this.box((int)Math.floor(a0), (int)Math.floor(y0), (int)Math.ceil(a1), (int)Math.ceil(y1), (a, y) -> {
            boolean in = false;
            double pa = a + 0.5, py = y + 0.5;
            for (int i = 0, j = n - 1; i < n; j = i++) {
                double ia = at[i * 2], iy = at[i * 2 + 1], ja = at[j * 2], jy = at[j * 2 + 1];
                if (iy > py != jy > py && pa < (ja - ia) * (py - iy) / (jy - iy) + ia) {
                    in = !in;
                }
            }
            return in ? ink : null;
        });
    }

    /** A picture written down in letters, its first row the highest: a letter is an ink, a dot leaves what is there. */
    Mural art(int a0, int y0, String[] rows, String... inks) {
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length(); c++) {
                char k = rows[r].charAt(c);
                for (String ink : inks) {
                    if (ink.charAt(0) == k) {
                        this.dot(a0 + c, y0 + rows.length - 1 - r, ink.substring(2));
                    }
                }
            }
        }
        return this;
    }
}
