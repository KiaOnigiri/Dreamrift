package com.windykindy49.dreamrift.deep.vigil;

import com.windykindy49.dreamrift.deep.White;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** How he breathes: slowly, sixteen seconds from one breath to the next. What he breathes out goes up through the holes of the white plain, and takes along what is over them. The same reckoning in both games. */
public final class Breath {
    /** How long a breath is in all; till when it goes in; from when it goes out; all in ticks. */
    public static final int LONG = 320, IN = 140, OUT = 180;

    private Breath() {
    }

    /** Which way it goes, and how hard: up to 1 out, down to -1 in. */
    public static float flow(long time, float delta) {
        float t = Math.floorMod(time, (long)LONG) + delta;
        return t < IN ? -MathHelper.sin(t / IN * (float)Math.PI) : t < OUT ? 0.0F : MathHelper.sin((t - OUT) / (LONG - OUT) * (float)Math.PI);
    }

    public static float flow(World world) {
        return flow(world.getTime(), 0.0F);
    }

    /** How much of it one has under one's feet there, told from the chain: 0 beside the holes and over the haze, 1 in the middle of what rises. */
    public static double lifts(double dx, double y, double dz) {
        double up = y - White.WATER;
        if (up < -4.0 || y > White.SKIN + 1.0) {
            return 0.0;
        }
        double most = 0.0;
        for (double[] h : White.HOLES) {
            // it widens as it goes up
            double wide = h[2] + 0.8 + Math.max(0.0, up) * 0.03, off = Math.hypot(dx - h[0], dz - h[1]);
            most = Math.max(most, MathHelper.clamp((wide + 1.5 - off) / 2.5, 0.0, 1.0));
        }
        return most;
    }
}
