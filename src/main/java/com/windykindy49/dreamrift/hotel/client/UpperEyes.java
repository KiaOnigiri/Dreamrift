package com.windykindy49.dreamrift.hotel.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

/** Going up a wall and on over the ceiling: the house has put the guest into the turned half of the room already, and their eyes come after them, round the edge of the wall. */
public final class UpperEyes {
    /** For how long the room turns, in milliseconds. */
    private static final long TURNS = 620L;
    private static long since = Long.MIN_VALUE;
    private static boolean east;
    private static float rise;
    /** Whether the next tilt asked for is that of the world, and not that of the hands. */
    private static boolean world;

    private UpperEyes() {
    }

    static void turn(boolean toEast, float higher) {
        // (whoever has asked the game for no distortion is simply there)
        if (MinecraftClient.getInstance().options.getDistortionEffectScale().getValue() > 0.05) {
            since = Util.getMeasuringTimeMs();
            east = toEast;
            rise = higher;
        }
    }

    static void forget() {
        since = Long.MIN_VALUE;
    }

    /** How far the turn still has to go, from 1 to 0. */
    public static float left() {
        if (since == Long.MIN_VALUE) {
            return 0.0F;
        }
        float t = (Util.getMeasuringTimeMs() - since) / (float)TURNS;
        if (t >= 1.0F) {
            since = Long.MIN_VALUE;
            return 0.0F;
        }
        t = MathHelper.clamp(t, 0.0F, 1.0F);
        return 1.0F - t * t * (3.0F - 2.0F * t);
    }

    public static void begins() {
        world = true;
    }

    /** What stands between the lens and the look: null most of the time. {@code first}: only the first time in a frame, which is the world's. */
    public static Matrix4f tilt(float delta, boolean first) {
        if (first) {
            if (!world) {
                return null;
            }
            world = false;
        }
        float left = left();
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity p = client.player;
        if (left <= 0.0F || p == null || !client.options.getPerspective().isFirstPerson()) {
            return null;
        }
        Matrix4f look = new Matrix4f().rotateX(p.getPitch(delta) * 0.017453292F).rotateY((p.getYaw(delta) + 180.0F) * 0.017453292F);
        float a = (east ? -1.0F : 1.0F) * 3.1415927F * left;
        return new Matrix4f(look).rotateZ(-a).translate(0.0F, -rise * left, 0.0F).mul(new Matrix4f(look).invert());
    }
}
