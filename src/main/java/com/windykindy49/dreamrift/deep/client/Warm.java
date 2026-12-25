package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

/**
 * The warm wind that goes through the waking world once, when he who sleeps under it has sighed. It comes from one side and goes to the other; there is a little gold in it, for as long as it blows the light is
 * that of a late afternoon, whatever the hour is, and nobody says what it was.
 */
public final class Warm {
    private static int left, all;
    private static double way;

    private Warm() {
    }

    static void blows(int ticks) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return;
        }
        left = all = Math.max(1, ticks);
        way = client.world.random.nextDouble() * Math.PI * 2.0;
        client.getSoundManager().play(PositionedSoundInstance.ambient(DeepSounds.WARM_WIND, 1.0F, 0.9F));
    }

    /** How strong it is now: 0 not at all, 1 at its height. */
    public static float strong(float delta) {
        if (left <= 0) {
            return 0.0F;
        }
        float t = 1.0F - (left - delta) / all;
        return MathHelper.clamp(Math.min(t / 0.18F, (1.0F - t) / 0.34F), 0.0F, 1.0F);
    }

    static void tick(MinecraftClient client) {
        if (left <= 0) {
            return;
        }
        left--;
        ClientWorld world = client.world;
        if (world == null || client.options.getParticles().getValue() == ParticlesMode.MINIMAL) {
            return;
        }
        float hard = strong(0.0F);
        Random r = world.random;
        Vec3d eye = client.gameRenderer.getCamera().getPos();
        double dx = Math.cos(way), dz = Math.sin(way);
        int many = Math.round(hard * (client.options.getParticles().getValue() == ParticlesMode.DECREASED ? 3.0F : 8.0F));
        for (int i = 0; i < many; i++) {
            // they come in from the side it blows from, at every height one sees
            double back = -14.0 + r.nextDouble() * 22.0, side = (r.nextDouble() - 0.5) * 40.0, y = eye.y - 4.0 + r.nextDouble() * 13.0;
            world.addParticle(DeepThings.WARM, eye.x + dx * back - dz * side, y, eye.z + dz * back + dx * side, dx * (0.26 + 0.14 * r.nextDouble()), 0.012 * Math.sin(left * 0.05 + i), dz * (0.26 + 0.14 * r.nextDouble()));
        }
    }

    /** What it makes of the light: the colours of the sky and of everything lean to gold by so much. */
    public static float gilds() {
        return left <= 0 ? 0.0F : strong(MinecraftClient.getInstance().getTickDelta()) * 0.42F;
    }

    /** A colour of the light (red is the lowest of its bytes) as it is in that wind: no darker, and warmer. */
    public static int gilded(int c, float gold) {
        int r = c & 255, g = c >> 8 & 255, b = c >> 16 & 255, most = Math.max(r, Math.max(g, b));
        r = (int)MathHelper.lerp(gold, r, Math.min(255.0F, most * 1.06F + 8.0F));
        g = (int)MathHelper.lerp(gold, g, most * 0.86F + 5.0F);
        b = (int)MathHelper.lerp(gold, b, most * 0.50F);
        return 0xFF000000 | b << 16 | g << 8 | r;
    }
}
