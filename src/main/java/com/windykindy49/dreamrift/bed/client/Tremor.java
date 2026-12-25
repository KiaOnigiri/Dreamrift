package com.windykindy49.dreamrift.bed.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** How the floor shakes under one when somebody large sets down a foot. As strong as the player lets a blow tilt the picture, and not at all if they do not. */
public final class Tremor {
    private static float now, was;

    private Tremor() {
    }

    static void hear(float hard) {
        now = Math.max(now, Math.min(1.2F, hard));
    }

    static void tick() {
        was = now;
        now = now < 0.012F ? 0.0F : now * 0.84F;
    }

    static void forget() {
        now = was = 0.0F;
    }

    public static void shake(MatrixStack m, float delta) {
        float p = MathHelper.lerp(delta, was, now);
        MinecraftClient c = MinecraftClient.getInstance();
        if (p <= 0.0F || c.player == null) {
            return;
        }
        p *= c.options.getDamageTiltStrength().getValue().floatValue();
        float t = c.player.age + delta;
        m.translate(0.0F, -0.10F * p * Math.abs(MathHelper.sin(t * 1.9F)), 0.0F);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(t * 2.3F) * p * 1.7F));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.cos(t * 2.9F) * p * 1.2F));
    }
}
