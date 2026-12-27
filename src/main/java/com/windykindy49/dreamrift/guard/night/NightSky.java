package com.windykindy49.dreamrift.guard.night;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The hours by the sky, as a flower knows them: from how the sun and the moon stand, and not by any clock; so that where the night never ends it is always open. */
final class NightSky {
    /** The sky has turned by so much when it opens, and by so much when it shuts: a little after the sun is down, a little before it is up. */
    private static final float DUSK = 0.2418F, DAWN = 0.7582F;

    private NightSky() {
    }

    /** Whether it is night under this sky. {@code late} is by how much of a day this one is later than the rest. */
    static boolean night(World world, float late) {
        if (!world.getDimension().hasSkyLight()) {
            return false;
        }
        float a = world.getSkyAngle(1.0F) - late;
        return a >= DUSK && a <= DAWN;
    }

    /** How much of the night has gone, from 0 to 1. */
    static float ofNight(World world) {
        return MathHelper.clamp((world.getSkyAngle(1.0F) - DUSK) / (DAWN - DUSK), 0.0F, 1.0F);
    }

    /** How much of the day has gone, from 0 to 1. */
    static float ofDay(World world) {
        float a = world.getSkyAngle(1.0F);
        return MathHelper.clamp((a >= DAWN ? a - DAWN : a + 1.0F - DAWN) / (1.0F - DAWN + DUSK), 0.0F, 1.0F);
    }

    /** Which way the moon is: up in the east at dusk, over one's head at midnight, down in the west at dawn. */
    static Vec3d moon(World world) {
        float turn = world.getSkyAngle(1.0F) * MathHelper.TAU;
        return new Vec3d(MathHelper.sin(turn), -MathHelper.cos(turn), 0.0);
    }

    /** Ticks until it is morning, as the hours usually go; 0 by day. */
    static int untilDawn(World world) {
        long now = world.getTimeOfDay() % 24000L;
        return night(world, 0.0F) ? (int)Math.max(20L, (now < 23400L ? 23400L : 47400L) - now) : 0;
    }
}
