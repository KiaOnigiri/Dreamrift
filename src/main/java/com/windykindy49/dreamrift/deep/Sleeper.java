package com.windykindy49.dreamrift.deep;

import net.minecraft.util.math.MathHelper;

/**
 * The one who sleeps at the bottom: a face as large as a town, on a pillow, with hair that runs over it like rivers, and two hands. Nothing but reckoning, as {@link DeepField} is: how high each column
 * is, what it is made of and how light it is. The face is told from its own middle: u to the side, v from the crown (less than nothing) to the chin.
 */
public final class Sleeper {
    public static final int LAYER = 6;
    /** Where the middle of the face is, told from the chain; and the height of the pillow it lies on. */
    public static final int X = 86, Z = -6, BED = -470;
    /** The eyes, told from the middle of the face: how far to either side, how far up; how long and how wide a lid is, half of it. */
    public static final double EYE_U = 25.0, EYE_V = -13.0, LID_U = 19.0, LID_V = 11.0;
    /** What a column is made of. */
    public static final int NOTHING = 0, SKIN = 1, LID = 2, LINEN = 3, HAIR = 4, QUILT = 5, SEAM = 6, BROW = 7, LIPS = 8, NOSTRIL = 9;

    private Sleeper() {
    }

    // ---- shapes
    private static double cap(double u, double v, double cu, double cv, double ch, double ru, double rv, double rh) {
        double a = (u - cu) / ru, b = (v - cv) / rv, q = 1.0 - a * a - b * b;
        return q <= 0.0 ? -99.0 : ch + rh * Math.sqrt(q);
    }

    /** A rounded bar from one point to another, thicker or thinner towards its end. */
    private static double bar(double u, double v, double u0, double v0, double h0, double r0, double u1, double v1, double h1, double r1) {
        double du = u1 - u0, dv = v1 - v0, t = MathHelper.clamp(((u - u0) * du + (v - v0) * dv) / (du * du + dv * dv), 0.0, 1.0);
        double r = MathHelper.lerp(t, r0, r1), eu = u - u0 - du * t, ev = v - v0 - dv * t, q = r * r - eu * eu - ev * ev;
        return q <= 0.0 ? -99.0 : MathHelper.lerp(t, h0, h1) + Math.sqrt(q);
    }

    /** The higher of two, with a soft valley between them that is about k wide. */
    private static double join(double a, double b, double k) {
        double h = Math.max(k - Math.abs(a - b), 0.0) / k;
        return Math.max(a, b) + h * h * h * k / 6.0;
    }

    private static double dent(double u, double v, double cu, double cv, double su, double sv) {
        double a = (u - cu) / su, b = (v - cv) / sv;
        return Math.exp(-(a * a + b * b));
    }

    /** How far off a point is from a bent line. */
    private static double off(double u, double v, double[] line) {
        double best = 1.0E9;
        for (int i = 0; i + 3 < line.length; i += 2) {
            double du = line[i + 2] - line[i], dv = line[i + 3] - line[i + 1], t = MathHelper.clamp(((u - line[i]) * du + (v - line[i + 1]) * dv) / (du * du + dv * dv), 0.0, 1.0);
            best = Math.min(best, Math.hypot(u - line[i] - du * t, v - line[i + 1] - dv * t));
        }
        return best;
    }

    // ---- the face
    /** Where the lips meet: a line that bends up at its ends, the more so the better it sleeps. */
    public static double mouth(double u, double smile) {
        double a = Math.abs(u) / 19.0;
        return 43.0 + 1.1 * Math.cos(Math.min(1.0, a * 2.2) * Math.PI) * -0.5 - (0.8 + 2.6 * smile) * a * a;
    }

    private static final double[] BROW_LINE = {9.0, -30.0, 16.0, -34.0, 26.0, -37.0, 36.0, -35.0, 45.0, -28.5};

    /** How high the skin of the face is over the pillow; less than nothing where there is no face. */
    public static double face(double u, double v, double smile) {
        double a = Math.abs(u);
        double h = cap(u, v, 0.0, -6.0, -8.0, 61.0, 90.0, 31.0);
        h = join(h, cap(u, v, 0.0, -46.0, -4.0, 50.0, 38.0, 29.0), 14.0);
        h = join(h, cap(a, v, 28.0, 20.0, -1.0, 27.0, 34.0, 26.5), 17.0);
        h = join(h, cap(u, v, 0.0, 46.0, -7.0, 46.0, 40.0, 31.0), 17.0);
        h = join(h, cap(u, v, 0.0, 69.0, 4.0, 18.0, 14.0, 22.0), 13.0);
        if (h < -8.0) {
            return -99.0;
        }
        // the brow, a soft bone over each eye
        h = join(h, bar(a, v, 11.0, -29.0, 16.0, 7.0, 27.0, -34.0, 17.0, 8.0), 11.0);
        h = join(h, bar(a, v, 27.0, -34.0, 17.0, 8.0, 47.0, -24.0, 2.0, 6.0), 11.0);
        // the hollows of the eyes, and what is round in them
        h -= 8.5 * dent(a, v, 23.0, -14.0, 19.0, 11.0) + 3.5 * dent(a, v, 9.5, -14.0, 6.0, 9.0);
        h = join(h, cap(a, v, EYE_U, EYE_V, 5.0, LID_U + 1.0, LID_V + 1.0, 17.5), 3.0);
        // the fold over the lid, and the shadow under the eye of somebody who has been kept awake
        h -= 1.6 * Math.exp(-Math.pow(Math.hypot((a - EYE_U) / (LID_U + 2.5), (v - EYE_V - 1.0) / (LID_V + 2.0)) - 1.0, 2.0) * 130.0) * (v < EYE_V ? 1.0 : 0.35);
        h -= 1.5 * dent(a, v, 23.0, 4.5, 13.0, 3.6);
        // the nose
        double nose = join(bar(u, v, 0.0, -25.0, 9.5, 8.5, 0.0, 2.0, 16.0, 7.0), bar(u, v, 0.0, 2.0, 16.0, 7.0, 0.0, 18.5, 25.5, 9.0), 5.0);
        nose = join(nose, cap(a, v, 9.0, 21.0, 18.0, 7.0, 7.5, 9.0), 4.0);
        h = join(h, nose, 10.0);
        // from the nose to the corners of the mouth, and the little gutter over the lip
        h -= 1.5 * Math.exp(-Math.pow(off(a, v, new double[]{14.5, 21.0, 20.5, 30.0, 23.5, 40.0}) / 2.6, 2.0));
        h -= 1.6 * Math.exp(-Math.pow(u / 2.4, 2.0)) * MathHelper.clamp(Math.min(v - 27.0, 37.5 - v) / 3.0, 0.0, 1.0);
        // the lips
        double line = mouth(u, smile), wide = 19.0;
        if (a < wide + 5.0) {
            double end = MathHelper.clamp((wide - a) / 7.0, 0.0, 1.0), full = Math.sqrt(end);
            h = join(h, cap(u, v, 0.0, 43.0, 6.0, 25.0, 16.0, 21.0), 8.0);
            double top = h + 3.1 * full * Math.exp(-Math.pow((v - line + 3.2 + (a < 6.0 ? 0.9 * (1.0 - a / 6.0) : 0.0)) / 2.7, 2.0)), low = h + 4.0 * full * Math.exp(-Math.pow((v - line - 3.6) / 3.3, 2.0)) * (1.0 - 0.35 * (a / wide) * (a / wide));
            h = v < line ? top : low;
            h -= 3.4 * Math.exp(-Math.pow((v - line) / 0.95, 2.0)) * Math.min(1.0, end * 2.4 + 0.25);
            h -= 1.7 * dent(a, v, 20.5, line, 3.0, 3.0);
        }
        h -= 3.0 * dent(u, v, 0.0, 54.5, 13.0, 3.6);
        return h;
    }

    /** Whether a nostril opens here. */
    public static boolean nostril(double u, double v) {
        double a = (Math.abs(u) - 5.6) / 3.1, b = (v - 27.2 + (Math.abs(u) - 5.6) * 0.25) / 1.9;
        return a * a + b * b < 1.0;
    }

    /** Whether this is skin that belongs to the lid of an eye: which can be lifted. */
    public static boolean lid(double u, double v) {
        double a = (Math.abs(u) - EYE_U) / LID_U, b = (v - EYE_V) / LID_V;
        return a * a + b * b < 1.0;
    }

    /** How light the skin is, 0 to 7, as if the light came from over the brow, a little from the side; and what is painted on it by blood and sleeplessness. */
    public static double light(double u, double v, double smile) {
        double e = 1.2, hu = (face(u + e, v, smile) - face(u - e, v, smile)) / (2.0 * e), hv = (face(u, v + e, smile) - face(u, v - e, smile)) / (2.0 * e);
        hu = MathHelper.clamp(hu, -3.0, 3.0);
        hv = MathHelper.clamp(hv, -3.0, 3.0);
        double n = 1.0 / Math.sqrt(1.0 + hu * hu + hv * hv), lit = (0.80 + 0.34 * hu + 0.50 * hv) * n;
        // what lies deeper than what is about it is darker
        double about = 0.0;
        for (int i = 0; i < 8; i++) {
            about += Math.max(-20.0, face(u + Math.cos(i * Math.PI / 4.0) * 7.0, v + Math.sin(i * Math.PI / 4.0) * 7.0, smile));
        }
        double deep = MathHelper.clamp(about / 8.0 - face(u, v, smile), -4.0, 6.0);
        return 0.4 + lit * 6.0 - deep * 0.42;
    }

    /** What colours it: 0 as it is, 1 rosy, 2 dusky. By shares, so that one goes over into the other. */
    public static double rosy(double u, double v, double smile) {
        double a = Math.abs(u), line = mouth(u, smile);
        double lips = a < 19.5 && v > line - 6.6 + a * a * 0.012 && v < line + 7.4 - a * a * 0.016 ? 1.0 : 0.0;
        return Math.max(lips, 0.85 * dent(a, v, 34.0, 17.0, 15.0, 11.0) + 0.5 * dent(u, v, 0.0, 19.0, 7.0, 6.0) + 0.35 * dent(u, v, 0.0, 70.0, 12.0, 8.0));
    }

    public static double dusky(double u, double v) {
        double a = Math.abs(u);
        return 0.95 * dent(a, v, 23.0, 4.0, 16.0, 5.0) + (lid(u, v) ? 0.55 : 0.0) + 0.4 * dent(a, v, 10.0, -13.0, 5.0, 7.0);
    }

    /** How near to the hair of a brow this is, 1 in the middle of it. */
    public static double brow(double u, double v) {
        double a = Math.abs(u), d = off(a, v, BROW_LINE), wide = 3.1 - Math.max(0.0, a - 24.0) * 0.075;
        return a < 8.0 ? 0.0 : MathHelper.clamp(1.0 - d / Math.max(0.6, wide), 0.0, 1.0);
    }

    // ---- what is about it
    /** The ears: a rim, and a hollow in it. */
    private static double ear(double u, double v) {
        double a = Math.abs(u) - 60.0, b = v + 4.0, r = Math.hypot(a / 7.5, b / 16.0);
        if (r > 1.25 || a < -5.0) {
            return -99.0;
        }
        double rim = 9.0 * Math.exp(-Math.pow((r - 0.86) / 0.22, 2.0)), fold = 5.0 * Math.exp(-Math.pow((Math.hypot((a + 1.0) / 4.0, (b + 1.0) / 9.5) - 0.9) / 0.24, 2.0));
        return 3.0 + Math.max(rim, fold) + 3.0 * dent(a, b, 0.0, 13.0, 4.0, 4.0) - 2.0 * dent(a, b, -1.5, 2.0, 3.0, 5.0);
    }

    /** Which way the hair runs here, as an angle, how far along a lock this is and which lock it is: out from the crown, down past the ears and on over the pillow in long waves. {across, along, how far from the head} */
    static double[] flow(double u, double v) {
        double a = Math.atan2(u, -(v + 14.0)), r = Math.hypot(u / 0.74, v + 14.0) - 72.0;
        double bend = 0.115 * Math.sin(r * 0.082 + 1.4 * Math.sin(a * 2.0)) + 0.030 * Math.sin(r * 0.17 + a * 5.0);
        return new double[]{(a + bend * MathHelper.clamp(r / 34.0, 0.0, 1.0)) * 30.0, r, a};
    }

    /** Where the hair begins on the forehead. */
    private static boolean hairline(double u, double v) {
        double a = Math.abs(u);
        return v < -66.0 + a * a * 0.0125 + 2.4 * Math.sin(a * 0.38) + 1.2 * Math.sin(a * 0.93) || a > 53.0 && v < 14.0 - (a - 53.0) * 0.4 && face(u, v, 0.0) < 12.0;
    }

    /** How high the pillow is: it is full at the middle and drawn in at the seam, and the head lies in a hollow of it from which the folds run out. */
    private static double pillow(double u, double v) {
        double a = u / 112.0, b = (v + 26.0) / 84.0, a4 = a * a * a * a, b4 = b * b * b * b, q = 1.0 - a4 - b4;
        if (q <= 0.0) {
            return -99.0;
        }
        double head = Math.hypot(u / 66.0, (v + 6.0) / 92.0), full = 13.0 * Math.pow(q, 0.42);
        double angle = Math.atan2(v + 6.0, u), fold = 1.7 * Math.sin(angle * 23.0 + 2.0 * Math.sin(angle * 5.0)) * Math.exp(-Math.pow((head - 1.16) / 0.26, 2.0)) + 1.0 * Math.sin(u * 0.16 + v * 0.07) * Math.sin(v * 0.12 - u * 0.03);
        return full - 9.0 * Math.exp(-Math.pow(head / 1.05, 6.0)) + fold - 6.0;
    }

    /** Where the quilt begins: drawn up to the chin, and slipped down a little on one side. */
    private static double edge(double u) {
        return 77.0 + 4.0 * Math.sin(u * 0.05 + 0.6) + 0.0021 * u * u;
    }

    /** How high the quilt lies: over a chest that is turned a little to one side, an arm, and folds that run across. */
    private static double quilt(double u, double v) {
        double from = edge(u);
        if (v < from) {
            return -99.0;
        }
        double in = v - from, chest = 33.0 * Math.exp(-Math.pow((u - 6.0) / 62.0, 2.0)) * MathHelper.clamp((in + 9.0) / 36.0, 0.0, 1.0) * (1.0 - 0.0012 * in), arm = Math.max(24.0 * Math.exp(-Math.pow((u + X - 4.0) / 17.0, 4.0)), 24.0 * Math.exp(-Math.pow((u - PALM_U - 1.0) / 17.0, 4.0))) * MathHelper.clamp((in + 7.0) / 7.0, 0.0, 1.0) * MathHelper.clamp(1.25 - in / 90.0, 0.0, 1.0);
        double folds = 1.6 * Math.sin(u * 0.11 + 1.7 * Math.sin(v * 0.035)) + 1.3 * Math.sin(v * 0.10 + u * 0.02);
        return -1.0 + Math.max(chest, arm) + 0.35 * Math.min(chest, arm) + folds * MathHelper.clamp(in / 12.0, 0.2, 1.0) + 2.6 * Math.exp(-Math.pow((in - 5.0) / 4.5, 2.0));
    }

    /** One column of the bed: what it is made of, how high it stands over the bed (in blocks), and how light it is, 0 to 7; with what kind of it that is. */
    public record Column(int kind, double high, double light, double rosy, double dusky) {
        public boolean none() {
            return this.kind == NOTHING;
        }
    }

    private static final Column NONE = new Column(NOTHING, -99.0, 0.0, 0.0, 0.0);

    private interface Lie {
        double at(double u, double v);
    }

    private static double shade(Lie lie, double u, double v) {
        double hu = MathHelper.clamp((lie.at(u + 1.0, v) - lie.at(u - 1.0, v)) / 2.0, -2.5, 2.5), hv = MathHelper.clamp((lie.at(u, v + 1.0) - lie.at(u, v - 1.0)) / 2.0, -2.5, 2.5);
        return 0.6 + (0.80 + 0.34 * hu + 0.50 * hv) / Math.sqrt(1.0 + hu * hu + hv * hv) * 6.0;
    }

    /** What lies here, told from the middle of the face. */
    public static Column at(double u, double v, double smile) {
        double head = face(u, v, smile), ear = ear(u, v), cushion = pillow(u, v), cover = quilt(u, v);
        double skin = Math.max(head, ear);
        if (skin > -8.0 && skin > cushion - 3.0 && !(head > -8.0 && ear < 0.0 && hairline(u, v)) && cover < skin) {
            if (ear > head) {
                double lit = shade(Sleeper::ear, u, v) - 0.5;
                return new Column(SKIN, ear, lit, ear > 9.0 ? 0.75 : 0.35, ear < 5.0 ? 0.8 : 0.0);
            }
            double lit = light(u, v, smile);
            int kind = nostril(u, v) ? NOSTRIL : lid(u, v) ? LID : brow(u, v) > 0.12 ? BROW : SKIN;
            return new Column(kind, head + (kind == BROW ? 1.0 : 0.0), lit, rosy(u, v, smile), dusky(u, v));
        }
        double[] f = flow(u, v);
        double lies = Math.max(head > -8.0 ? head : -99.0, cushion), reach = 47.0 + 11.0 * Math.sin(f[2] * 5.0) + 6.0 * Math.sin(f[2] * 11.0 + 1.0), angle = Math.abs(f[2]);
        boolean hair = f[1] < (reach + 7.0) * (angle > 2.15 ? 0.0 : 1.0) && (head > -8.0 || f[1] > -30.0) && cover < lies && lies > -20.0;
        if (hair) {
            double lock = f[0] / 2.6, across = lock - Math.floor(lock), end = Math.sqrt(MathHelper.clamp((reach + 7.0 * Math.sin(Math.floor(lock) * 2.4) - f[1]) / 24.0, 0.0, 1.0)), big = 0.5 + 0.5 * Math.sin(f[0] * 0.29 + 1.3);
            // the locks thin out towards their ends, and between them one sees the pillow
            if (end > 0.86 || end > 0.0 && Math.abs(across - 0.5) < 0.5 * end) {
                double round = Math.sin(MathHelper.clamp(0.5 + (across - 0.5) / Math.max(0.3, end), 0.0, 1.0) * Math.PI), high = (1.2 + 2.6 * round * (0.4 + 0.6 * big)) * (0.35 + 0.65 * end);
                return new Column(HAIR, lies + high, 1.1 + 3.6 * round * (0.55 + 0.45 * big) + 1.0 * Math.sin(f[1] * 0.11 + Math.floor(lock) * 1.7), Math.toDegrees(Math.atan2(hair(u + 1.0, v)[1] - f[1], f[1] - hair(u, v - 1.0)[1])), 0.0);
            }
        }
        if (cover > -90.0 && cover > cushion) {
            double from = edge(u), in = v - from;
            double lit = shade(Sleeper::quilt, u, v);
            return in < 11.0 ? new Column(LINEN, cover, lit, 0.0, 0.0) : new Column(Math.abs(in - 11.0) < 1.0 ? SEAM : QUILT, cover, lit, 0.0, 0.0);
        }
        if (cushion > -90.0) {
            double a = u / 112.0, b = (v + 26.0) / 84.0, q = 1.0 - a * a * a * a - b * b * b * b;
            // the shadow of the head, and of the hair at its edge
            double by = MathHelper.clamp(1.0 - (Math.hypot(u / 66.0, (v + 6.0) / 92.0) - 1.0) * 5.0, 0.0, 1.0);
            return new Column(q < 0.10 ? SEAM : LINEN, cushion, shade(Sleeper::pillow, u, v) - 1.8 * by, 0.0, 0.0);
        }
        // the sheet, in the shadow of all that lies on it
        double low = -13.0 + 0.9 * Math.sin(u * 0.09 + v * 0.05) + 0.8 * Math.sin(v * 0.13 - u * 0.04), far = Math.hypot((u + X) / 1.0, v + Z);
        return far > 226.0 ? NONE : new Column(LINEN, low, 2.6 + 0.8 * Math.sin(u * 0.09 + v * 0.05 + 1.0) - 1.5 * Math.exp(-Math.pow((v - 66.0) / 24.0, 2.0)) * MathHelper.clamp(1.6 - Math.abs(u) / 90.0, 0.0, 1.0) - MathHelper.clamp((far - 150.0) / 38.0, 0.0, 2.0), 0.0, 0.0);
    }

    private static double[] hair(double u, double v) {
        return flow(u, v);
    }

    // ---- the hands
    /** The fist by the ear, with the chain in it; it stands upright, and the fingers lie one over another round the chain. Bars: from, thickness, to, thickness; told from the chain (u, v) and from the bed. */
    private static final double[][] FIST = {
        {-13, 6, 37, 6.6, -9, -13, 37.5, 6.2}, {-9, -13, 37.5, 6.2, 8, -14, 36.5, 5.8}, {8, -14, 36.5, 5.8, 13, 0, 34, 5.2},
        {-14, 6, 26.5, 6.8, -10, -14, 26.5, 6.4}, {-10, -14, 26.5, 6.4, 9, -16, 26, 6.0}, {9, -16, 26, 6.0, 14, -1, 24.5, 5.4},
        {-14, 6, 16, 6.6, -10, -13, 16, 6.2}, {-10, -13, 16, 6.2, 8, -14, 15.5, 5.8}, {8, -14, 15.5, 5.8, 13, 0, 14.5, 5.2},
        {-12, 6, 6.5, 5.8, -8, -11, 6.5, 5.4}, {-8, -11, 6.5, 5.4, 6, -12, 6, 5.0}, {6, -12, 6, 5.0, 10, 0, 5.5, 4.6},
        {-9, 14, 31, 9.5, -7, 34, 24, 10.5}, {-9, 14, 14, 9.5, -6, 34, 17, 10.5}, {5, 16, 24, 9.0, 1, 34, 21, 10.5},
        {8, 26, 32, 7.0, 15, 11, 38, 6.6}, {15, 11, 38, 6.6, 9, -7, 43.5, 5.6},
        {-1, -2, 8, 9.5, -1, -1, 33, 9.5},
        {-3, 34, 20, 13.5, 2, 62, 14, 15.0}, {2, 62, 14, 15.0, 6, 104, 10, 18.0}};
    /** The other hand, open, with its hollow upwards. */
    private static final double[][] PALM = {
        {-16, 34, 6, 9.5, -14, 14, 7, 8.0}, {-5, 36, 5, 10.0, -5, 12, 6, 8.4}, {6, 36, 5, 10.0, 5, 13, 6, 8.4}, {15, 34, 6, 9.5, 14, 17, 7, 7.6}, {-14, 40, 9, 9.0, 14, 40, 9, 9.0},
        {-16, 12, 9, 6.0, -20, -8, 14, 5.6}, {-20, -8, 14, 5.6, -20, -20, 22, 5.0}, {-20, -20, 22, 5.0, -18, -25, 31, 4.4},
        {-5, 10, 8, 6.2, -7, -13, 13, 5.8}, {-7, -13, 13, 5.8, -7, -26, 21, 5.2}, {-7, -26, 21, 5.2, -5, -31, 31, 4.6},
        {6, 11, 8, 6.0, 7, -11, 12, 5.6}, {7, -11, 12, 5.6, 8, -23, 20, 5.0}, {8, -23, 20, 5.0, 7, -28, 29, 4.4},
        {15, 15, 8, 5.2, 19, -3, 11, 4.8}, {19, -3, 11, 4.8, 21, -13, 17, 4.3}, {21, -13, 17, 4.3, 20, -18, 24, 3.9},
        {-20, 38, 9, 8.0, -31, 25, 14, 6.6}, {-31, 25, 14, 6.6, -34, 12, 22, 5.6},
        {0, 44, 7, 13.0, 2, 70, 7, 15.0}, {2, 70, 7, 15.0, 0, 100, 6, 18.0}};
    /** Where the open hand is, told from the middle of the face; the fist is at the chain. */
    public static final int PALM_U = 92, PALM_V = 18;
    public static final int FIST_U = -X, FIST_V = -Z;

    /** How far outside of a hand a point is, less than nothing inside it. */
    private static double hand(double[][] bars, double x, double z, double y) {
        double d = 99.0;
        for (double[] b : bars) {
            double dx = b[4] - b[0], dz = b[5] - b[1], dy = b[6] - b[2], t = MathHelper.clamp(((x - b[0]) * dx + (z - b[1]) * dz + (y - b[2]) * dy) / (dx * dx + dz * dz + dy * dy), 0.0, 1.0);
            double ex = x - b[0] - dx * t, ez = z - b[1] - dz * t, ey = y - b[2] - dy * t, q = Math.sqrt(ex * ex + ez * ez + ey * ey) - MathHelper.lerp(t, b[3], b[7]), k = 1.6, h = Math.max(k - Math.abs(d - q), 0.0) / k;
            d = Math.min(d, q) - h * h * h * k / 6.0;
        }
        return d;
    }

    /** Whether a hand could be over this column at all. */
    static boolean handsNear(double u, double v) {
        for (int i = 0; i < 2; i++) {
            double x = u - (i == 0 ? FIST_U : PALM_U), z = v - (i == 0 ? FIST_V : PALM_V);
            if (Math.abs(x) <= 52.0 && z >= -40.0 && z <= 122.0 && v <= edge(u) + 3.0) {
                return true;
            }
        }
        return false;
    }

    /** The hands at this point, told from the middle of the face and from the bed: {how far outside, how light the skin is there, whether it is the sleeve}. Null if neither hand is near. */
    public static double[] hands(double u, double v, double y) {
        if (v > edge(u) + 3.0) {
            return null;                                                     // (from there on they are under the quilt)
        }
        for (int i = 0; i < 2; i++) {
            double x = u - (i == 0 ? FIST_U : PALM_U), z = v - (i == 0 ? FIST_V : PALM_V), up = y - (i == 0 ? -4.0 : 1.0);
            if (Math.abs(x) > 52.0 || z < -40.0 || z > 122.0 || up < -16.0 || up > 52.0) {
                continue;
            }
            double[][] bars = i == 0 ? FIST : PALM;
            double d = hand(bars, x, z, up);
            if (d > 1.6) {
                continue;
            }
            double gx = hand(bars, x + 0.8, z, up) - hand(bars, x - 0.8, z, up), gz = hand(bars, x, z + 0.8, up) - hand(bars, x, z - 0.8, up), gy = hand(bars, x, z, up + 0.8) - hand(bars, x, z, up - 0.8);
            double l = Math.max(0.2, Math.sqrt(gx * gx + gz * gz + gy * gy));
            return new double[]{d, 2.9 + 3.4 * (0.80 * gy - 0.34 * gx - 0.50 * gz) / l, z > 56.0 + (i == 0 ? 0.0 : 6.0) ? 1.0 : 0.0};
        }
        return null;
    }
}
