package com.windykindy49.dreamrift.waking.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DimensionEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;

/**
 * How far one sees in a false morning, and into what. Its air is that of the upper world; only where out of doors is indoors the distance is not blue:
 * one hall after another goes off into a warm dusk, and where they end is not to be seen.
 */
public final class WakingEffects extends DimensionEffects.Overworld {
    public static final Vec3d DUSK = new Vec3d(0.155, 0.098, 0.050);
    /** Where nobody is: the colour of bare canvas, the same as that of the blocks it is made of (tools/waking_tex.py, CANVAS), so that no edge of it is to be seen. */
    public static final Vec3d WHITE = new Vec3d(244 / 255.0, 240 / 255.0, 232 / 255.0);
    private static float warm;

    static void tick(MinecraftClient client) {
        boolean halls = WakingClient.scene.getBoolean("glow") && client.gameRenderer.getCamera().isReady()
            && client.world.getLightLevel(LightType.SKY, BlockPos.ofFloored(client.gameRenderer.getCamera().getPos())) < 9;
        warm = MathHelper.clamp(warm + (halls ? 0.05F : -0.05F), 0.0F, 1.0F);
    }

    /** How far one is in the halls: 0 out of doors, 1 deep in them. The air itself is coloured in {@link com.windykindy49.dreamrift.mixin.waking.client.DuskMixin}. */
    public static float warm() {
        return WakingClient.kind == 0 ? 0.0F : warm;
    }

    /** Whether there is nothing to see but what one looks at. */
    public static boolean white() {
        return WakingClient.kind != 0 && WakingClient.scene.getBoolean("white");
    }

    @Override
    public float[] getFogColorOverride(float skyAngle, float tickDelta) {
        return warm > 0.5F || white() ? null : super.getFogColorOverride(skyAngle, tickDelta);
    }
}
