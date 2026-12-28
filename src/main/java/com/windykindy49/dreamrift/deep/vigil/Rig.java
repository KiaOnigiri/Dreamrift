package com.windykindy49.dreamrift.deep.vigil;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * How the sleepless one holds her wings, and where the hundred eyes on them are: the same reckoning on the server, which has to know what a light falls on, and on the screen. She is told from the
 * middle of her body, in sixteenths of a block, as her model is: her front looks to -z, her back to -y, her left wing goes out to +x.
 */
public final class Rig {
    /** What she does. */
    public static final int SITS = 0, HOLDS = 1, RISES = 2, FLIES = 3, GUST = 4, DUST = 5, GAZE = 6, THINKS = 7, LANDS = 8, DREAMS = 9, STARTLED = 10, LAST = 11, FOLDS = 12, COMES = 13;
    /** How many eyes she has, how many of them on one side, how many of those on the fore wing. */
    public static final int EYES_ALL = 100, SIDE = 50, FORE_HAS = 32;
    /** How often she beats her wings while she holds the lid, in ticks; when in that the wings go up, and when they come down. */
    public static final int BEAT = 40, UP = 25, DOWN = 34;
    /** When in a gust the blow comes, and when the gaze of a wing strikes; how long each of the two is in all. */
    public static final int BLOWS = 22, GUST_LASTS = 44, STRIKES = 42, GAZE_LASTS = 64, THINKS_AT = 24, THINKS_LASTS = 46;

    // ---- made by gen/insomnia.py
    private static final float[][] CUTS = {{0.0F, 40.0F, 80.0F, 118.0F, 154.0F, 188.0F}, {0.0F, 36.0F, 70.0F, 100.0F, 128.0F}};
    private static final float[][] ROOTS = {{14.0F, -10.0F, -7.0F}, {13.0F, -7.0F, 5.0F}};
    /** Of the eyes of one side: on which wing, on which strip of it, how far out on that and how far back, and half of how wide it is. */
    private static final float[][] EYES = {
        {0.0F, 2.0F, 19.0F, 8.0F, 13.0F}, {0.0F, 1.0F, 11.5F, 12.5F, 8.5F}, {0.0F, 3.0F, 24.5F, -0.5F, 8.5F}, {0.0F, 4.0F, 16.5F, -13.5F, 8.5F}, {0.0F, 1.0F, 30.5F, -10.5F, 8.5F},
        {0.0F, 1.0F, 28.5F, 34.5F, 8.5F}, {0.0F, 0.0F, 21.0F, 32.0F, 6.0F}, {0.0F, 3.0F, 8.0F, 33.0F, 6.0F}, {0.0F, 2.0F, 23.0F, 38.0F, 6.0F}, {0.0F, 4.0F, 9.0F, 16.0F, 6.0F},
        {0.0F, 1.0F, 8.0F, 50.0F, 6.0F}, {0.0F, 2.0F, 7.0F, 57.0F, 6.0F}, {0.0F, 0.0F, 25.0F, 8.0F, 6.0F}, {0.0F, 3.0F, 29.0F, 28.0F, 6.0F}, {0.0F, 2.0F, 27.0F, -21.0F, 6.0F},
        {0.0F, 2.0F, 27.0F, 60.0F, 6.0F}, {0.0F, 3.0F, 31.0F, -25.0F, 4.0F}, {0.0F, 1.0F, 6.0F, -11.0F, 4.0F}, {0.0F, 3.0F, 10.0F, -30.0F, 4.0F}, {0.0F, 2.0F, 6.0F, -27.0F, 4.0F},
        {0.0F, 1.0F, 26.0F, 62.0F, 4.0F}, {0.0F, 3.0F, 11.0F, 53.0F, 4.0F}, {0.0F, 3.0F, 7.0F, 13.0F, 4.0F}, {0.0F, 0.0F, 27.0F, -12.0F, 4.0F}, {0.0F, 3.0F, 5.0F, -9.0F, 4.0F},
        {0.0F, 1.0F, 33.0F, 13.0F, 4.0F}, {0.0F, 0.0F, 29.0F, 49.0F, 4.0F}, {0.0F, 1.0F, 5.0F, 32.0F, 4.0F}, {0.0F, 4.0F, 7.0F, -36.0F, 4.0F}, {0.0F, 2.0F, 7.0F, 29.0F, 4.0F},
        {0.0F, 1.0F, 16.0F, -24.0F, 4.0F}, {0.0F, 0.0F, 33.0F, 21.0F, 4.0F}, {1.0F, 1.0F, 17.0F, 62.0F, 13.0F}, {1.0F, 2.0F, 17.5F, 64.5F, 8.5F}, {1.0F, 3.0F, 16.5F, 71.5F, 8.5F},
        {1.0F, 0.0F, 23.5F, 44.5F, 8.5F}, {1.0F, 1.0F, 26.0F, 91.0F, 6.0F}, {1.0F, 0.0F, 23.0F, 72.0F, 6.0F}, {1.0F, 2.0F, 17.0F, 90.0F, 6.0F}, {1.0F, 1.0F, 8.0F, 105.0F, 6.0F},
        {1.0F, 1.0F, 7.0F, 86.0F, 6.0F}, {1.0F, 1.0F, 11.0F, 32.0F, 6.0F}, {1.0F, 2.0F, 5.0F, 41.0F, 4.0F}, {1.0F, 0.0F, 26.0F, 21.0F, 4.0F}, {1.0F, 3.0F, 6.0F, 48.0F, 4.0F},
        {1.0F, 2.0F, 7.0F, 109.0F, 4.0F}, {1.0F, 1.0F, 29.0F, 21.0F, 4.0F}, {1.0F, 2.0F, 21.0F, 32.0F, 4.0F}, {1.0F, 3.0F, 5.0F, 91.0F, 4.0F}, {1.0F, 1.0F, 26.0F, 110.0F, 4.0F}};
    // ---- end of what is made

    /** The angles of her wings at one moment. For each side: how far each wing is lifted, how far it is laid back, how far it is turned about its own length, and how much each strip is bent on from the last, upwards. */
    public static final class Pose {
        public final float[][] lift = new float[2][2], back = new float[2][2], turn = new float[2][2];
        public final float[][][] bend = {{new float[4], new float[3]}, {new float[4], new float[3]}};

        void mix(Pose o, float t) {
            for (int s = 0; s < 2; s++) {
                for (int w = 0; w < 2; w++) {
                    this.lift[s][w] = MathHelper.lerp(t, o.lift[s][w], this.lift[s][w]);
                    this.back[s][w] = MathHelper.lerp(t, o.back[s][w], this.back[s][w]);
                    this.turn[s][w] = MathHelper.lerp(t, o.turn[s][w], this.turn[s][w]);
                    for (int k = 0; k < this.bend[s][w].length; k++) {
                        this.bend[s][w][k] = MathHelper.lerp(t, o.bend[s][w][k], this.bend[s][w][k]);
                    }
                }
            }
        }
    }

    private Rig() {
    }

    /** Whether she is in the air. */
    public static boolean flies(int state) {
        return state == RISES || state == FLIES || state == COMES || state == LANDS || state == GUST || state == DUST || state == GAZE || state == THINKS || state == STARTLED;
    }

    private static float ease(float t) {
        t = MathHelper.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** A stroke that goes from one value to another between two moments. */
    private static float over(float t, float from, float to) {
        return ease((t - from) / (to - from));
    }

    /** How she holds them. state, for how long; what she did before that; the time of the world, by which all that never stops goes; and which wing gazes: 0 the left, 1 the right. */
    public static Pose pose(int state, float t, int was, float clock, int wing) {
        Pose p = one(state, t, clock, wing);
        if (t < 12.0F && was != state) {
            p.mix(one(was, 200.0F, clock, wing), ease(t / 12.0F));
        }
        return p;
    }

    private static void set(Pose p, int s, int w, float lift, float back, float turn, float bend) {
        p.lift[s][w] = lift;
        p.back[s][w] = back;
        p.turn[s][w] = turn;
        java.util.Arrays.fill(p.bend[s][w], bend);
    }

    private static Pose one(int state, float t, float clock, int wing) {
        Pose p = new Pose();
        float breath = MathHelper.sin(clock * 0.045F);
        for (int s = 0; s < 2; s++) {
            for (int w = 0; w < 2; w++) {
                float late = w * 0.55F;
                switch (state) {
                    case SITS -> {
                        // spread upon the lid, the tips hanging a little, as a moth sits on a wall; now and then one of them quivers
                        float quiver = MathHelper.sin(clock * 0.9F + s) * Math.max(0.0F, MathHelper.sin(clock * 0.021F + s * 2.1F) - 0.86F) * 0.35F;
                        set(p, s, w, 0.13F + 0.03F * breath + quiver, 0.10F + w * 0.06F, 0.0F, -0.075F);
                        wave(p, s, w, 0.018F, clock * 0.045F, 0.7F);
                    }
                    case HOLDS -> {
                        // she beats them all at once: up slowly, and down with all her might, and the lid comes with her
                        float q = Math.floorMod((int)Math.floor(t), BEAT) + t - (float)Math.floor(t), up = over(q, UP - 13, UP) - over(q, UP + 3, DOWN + 2);
                        float after = over(q, UP + 3, DOWN + 2) * (1.0F - over(q, DOWN + 2, BEAT));
                        if (t < 12.0F) {
                            up = after = 0.0F;
                        }
                        set(p, s, w, 0.10F + 1.00F * up - 0.42F * after, 0.12F - 0.16F * up + w * 0.05F, -0.14F * up, -0.06F - 0.13F * up + 0.15F * after);
                    }
                    case RISES, FLIES, COMES, LANDS -> fly(p, s, w, clock, state == LANDS ? 0.62F : 0.80F, late);
                    case GUST -> {
                        float up = over(t, 0.0F, BLOWS - 5) - over(t, BLOWS - 3, BLOWS + 4), after = over(t, BLOWS - 3, BLOWS + 4) * (1.0F - over(t, BLOWS + 6, GUST_LASTS));
                        set(p, s, w, 0.20F + 1.05F * up - 0.80F * after, 0.05F - 0.10F * up - 0.62F * after, 0.42F * after - 0.20F * up, 0.03F - 0.12F * up + 0.14F * after);
                    }
                    case DUST -> {
                        // they shiver, faster than one can see, and what lies on them comes off
                        fly(p, s, w, clock * 0.8F, 0.36F, late);
                        p.lift[s][w] += 0.12F * MathHelper.sin(clock * 2.6F + s + w);
                    }
                    case GAZE -> {
                        float up = over(t, 0.0F, 18.0F) * (1.0F - over(t, STRIKES + 8, GAZE_LASTS)), here = s == wing ? 1.0F : 0.0F;
                        fly(p, s, w, clock, 0.42F, late);
                        p.lift[s][w] = MathHelper.lerp(up, p.lift[s][w], here > 0.0F ? 1.18F + 0.02F * MathHelper.sin(clock * 1.7F) : 0.30F + 0.10F * MathHelper.sin(clock * 0.4F));
                        p.back[s][w] = MathHelper.lerp(up, p.back[s][w], here > 0.0F ? -0.10F + 0.34F * w : 0.20F);
                        p.turn[s][w] = MathHelper.lerp(up, p.turn[s][w], 0.0F);
                        for (int k = 0; k < p.bend[s][w].length; k++) {
                            p.bend[s][w][k] = MathHelper.lerp(up, p.bend[s][w][k], here > 0.0F ? 0.02F : -0.05F);
                        }
                    }
                    case THINKS -> {
                        float in = over(t, 0.0F, THINKS_AT - 4) - over(t, THINKS_AT - 2, THINKS_AT + 6);
                        fly(p, s, w, clock, 0.40F, late);
                        p.lift[s][w] += 0.35F * in;
                        p.back[s][w] -= 0.55F * in;
                        for (int k = 0; k < p.bend[s][w].length; k++) {
                            p.bend[s][w][k] += 0.17F * in;
                        }
                    }
                    case DREAMS -> {
                        // asleep: they have sunk down on either side of her
                        set(p, s, w, -0.10F + 0.035F * breath, 0.46F + w * 0.16F, 0.0F, -0.17F + 0.012F * breath);
                    }
                    case STARTLED -> {
                        set(p, s, w, 0.72F + 0.045F * MathHelper.sin(clock * 1.9F + s * 1.3F + w), -0.12F + w * 0.10F, -0.10F, 0.055F);
                    }
                    case LAST -> {
                        set(p, s, w, 0.02F + 0.05F * MathHelper.sin(clock * 0.30F + w), 0.30F + w * 0.12F, 0.0F, -0.10F + 0.012F * MathHelper.sin(clock * 0.8F + s));
                    }
                    default -> {
                        // she lays them about her like a blanket, one side over the other
                        float in = over(t, 0.0F, 70.0F);
                        set(p, s, w, MathHelper.lerp(in, 0.02F, -0.62F - 0.05F * s), MathHelper.lerp(in, 0.30F, 1.02F + 0.16F * w), 0.0F, MathHelper.lerp(in, -0.10F, -0.40F));
                        p.lift[s][w] += 0.02F * breath;
                    }
                }
            }
        }
        return p;
    }

    private static final float PACE = 0.36F;

    private static void fly(Pose p, int s, int w, float clock, float wide, float late) {
        float a = clock * PACE - late;
        set(p, s, w, 0.16F + wide * MathHelper.cos(a), 0.06F + 0.12F * MathHelper.sin(a), 0.22F * wide * MathHelper.sin(a), 0.0F);
        // the tip is always a little behind the root
        for (int k = 0; k < p.bend[s][w].length; k++) {
            p.bend[s][w][k] = 0.30F * wide * MathHelper.sin(a - 0.35F * k) * (0.7F + 0.2F * k);
        }
    }

    private static void wave(Pose p, int s, int w, float deep, float a, float lag) {
        for (int k = 0; k < p.bend[s][w].length; k++) {
            p.bend[s][w][k] += deep * MathHelper.sin(a - lag * k);
        }
    }

    // ---- where that puts the eyes
    /** How a strip stands, told from the middle of her body: laid upon m. Side 0 is the left; strip 0 the one at the shoulder. */
    public static Matrix4f strip(Pose p, int side, int wing, int strip, Matrix4f m) {
        float sg = side == 0 ? 1.0F : -1.0F;
        m.translate(sg * ROOTS[wing][0], ROOTS[wing][1], ROOTS[wing][2]);
        m.rotate(new Quaternionf().rotationZYX(-sg * p.lift[side][wing], -sg * p.back[side][wing], p.turn[side][wing]));
        for (int k = 1; k <= strip; k++) {
            m.translate(sg * (CUTS[wing][k] - CUTS[wing][k - 1]), 0.0F, 0.0F);
            m.rotate(new Quaternionf().rotationZ(-sg * p.bend[side][wing][k - 1]));
        }
        return m;
    }

    /** Which wing an eye is on, 0 the fore; and on which side, 0 the left. The left ones come first, on each side those of the fore wing. */
    public static int wing(int eye) {
        return (int)EYES[eye % SIDE][0];
    }

    public static int side(int eye) {
        return eye / SIDE;
    }

    /** The strip it is on, how far out on that, how far back; half of how wide it is; all in sixteenths of a block. */
    public static float[] eye(int eye) {
        return EYES[eye % SIDE];
    }

    /** Where all of them are, told from the middle of her body as the model is. */
    public static Vector3f[] eyes(Pose p) {
        Vector3f[] all = new Vector3f[EYES_ALL];
        Matrix4f[][][] m = new Matrix4f[2][2][5];
        for (int i = 0; i < EYES_ALL; i++) {
            float[] e = eye(i);
            int s = side(i), w = (int)e[0], k = (int)e[1];
            if (m[s][w][k] == null) {
                m[s][w][k] = strip(p, s, w, k, new Matrix4f());
            }
            all[i] = m[s][w][k].transformPosition(new Vector3f(s == 0 ? e[2] : -e[2], 0.0F, e[3]));
        }
        return all;
    }

    // ---- how she stands in the world
    /** The turn that brings her front this way and her back that way (both of length one, and square to each other). */
    public static Quaternionf turned(Vec3d front, Vec3d back) {
        Vec3d side = front.crossProduct(back);
        org.joml.Matrix3f m = new org.joml.Matrix3f((float)side.x, (float)side.y, (float)side.z, (float)back.x, (float)back.y, (float)back.z, (float)-front.x, (float)-front.y, (float)-front.z);
        return new Quaternionf().setFromNormalized(m);
    }

    /** A spot of her model as it is in the world, told from the middle of her. */
    public static Vec3d world(Quaternionf q, Vector3f of) {
        Vector3f v = new Vector3f(-of.x / 16.0F, -of.y / 16.0F, of.z / 16.0F).rotate(q);
        return new Vec3d(v.x, v.y, v.z);
    }

    /** And the other way about. */
    public static Vector3f model(Quaternionf q, Vec3d of) {
        Vector3f v = new Vector3f((float)of.x, (float)of.y, (float)of.z).rotate(new Quaternionf(q).conjugate());
        return new Vector3f(-v.x * 16.0F, -v.y * 16.0F, v.z * 16.0F);
    }
}
