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
final class WakingEffects extends DimensionEffects.Overworld {
    private static final Vec3d DUSK = new Vec3d(0.155, 0.098, 0.050);
    private static float warm;

    static void tick(MinecraftClient client) {
        boolean halls = WakingClient.scene.getBoolean("glow") && client.gameRenderer.getCamera().isReady()
            && client.world.getLightLevel(LightType.SKY, BlockPos.ofFloored(client.gameRenderer.getCamera().getPos())) < 9;
        warm = MathHelper.clamp(warm + (halls ? 0.05F : -0.05F), 0.0F, 1.0F);
    }

    @Override
    public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
        Vec3d as = super.adjustFogColor(color, sunHeight);
        return warm <= 0.0F ? as : as.lerp(DUSK, warm);
    }

    @Override
    public float[] getFogColorOverride(float skyAngle, float tickDelta) {
        return warm > 0.5F ? null : super.getFogColorOverride(skyAngle, tickDelta);
    }
}
