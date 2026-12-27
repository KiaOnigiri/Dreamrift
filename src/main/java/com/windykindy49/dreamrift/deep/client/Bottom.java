package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Sleeper;
import com.windykindy49.dreamrift.deep.White;
import com.windykindy49.dreamrift.deep.vigil.Breath;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

/** The last two layers as one goes about in them: one falls there like a letter, it snows, and somebody breathes. */
final class Bottom {
    /** How fast one falls over the white plain at the most, in blocks a tick; and how fast his breath bears one up. */
    private static final double FALLS = 0.20, RISES = 0.36;
    private static boolean wasAiry;

    private Bottom() {
    }

    static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        ClientWorld world = client.world;
        Vec3d eye = client.gameRenderer.getCamera().getPos();
        boolean airy = White.airy(eye.y);
        if (airy != wasAiry) {
            wasAiry = airy;
            if (Math.abs(eye.y - White.SKIN) < 3.0 || Math.abs(eye.y - White.WATER - 1.0) < 3.0) {
                world.playSound(eye.x, eye.y, eye.z, airy ? DeepSounds.OUT : DeepSounds.UNDER, SoundCategory.PLAYERS, 0.8F, 0.95F, false);
            }
        }
        if (Deep.layer(eye.y) < White.LAYER) {
            return;
        }
        long time = world.getTime();
        float flow = Breath.flow(world);
        double dx = p.getX() - DeepClient.oceanX, dz = p.getZ() - 8;
        if (!p.hasVehicle() && !p.isSpectator() && !p.getAbilities().flying && !p.hasNoGravity()) {
            Vec3d v = p.getVelocity();
            double lifts = Math.max(0.0F, flow) * Breath.lifts(dx, p.getY(), dz), y = v.y;
            if (lifts > 0.02 && !p.isSneaking()) {
                y = Math.min(RISES, y + 0.13 * lifts);
            } else if (White.airy(p.getY()) && y < -FALLS) {
                y = -FALLS;
            }
            if (y != v.y) {
                p.setVelocity(v.x, y, v.z);
            }
        }
        if (client.options.getParticles().getValue() != ParticlesMode.MINIMAL) {
            boolean less = client.options.getParticles().getValue() == ParticlesMode.DECREASED;
            if (airy) {
                snows(world, eye, less ? 5 : 13, flow, time);
            } else if (White.golden(eye.y) && !DeepSky.within(eye)) {
                warms(world, eye, flow, less);
            }
        }
        breathes(world, eye, time);
    }

    /** It snows, though nothing up there could: scraps of paper that turn as they fall. When he breathes out they go up over the holes instead. */
    private static void snows(ClientWorld world, Vec3d eye, int many, float flow, long time) {
        Random r = world.random;
        for (int i = 0; i < many; i++) {
            double far = 1.5 + Math.sqrt(r.nextDouble()) * 24.0, a = r.nextDouble() * Math.PI * 2.0, x = eye.x + Math.cos(a) * far, z = eye.z + Math.sin(a) * far, y = eye.y - 7.0 + r.nextDouble() * 19.0;
            BlockPos at = BlockPos.ofFloored(x, y, z);
            if (White.airy(y) && world.getBlockState(at).isAir()) {
                double up = Math.max(0.0F, flow) * Breath.lifts(x - DeepClient.oceanX, y, z - 8);
                world.addParticle(DeepThings.SCRAP_MOTE, x, y, z, 0.012 + 0.008 * Math.sin(time * 0.01), up > 0.1 ? 0.10 + 0.16 * up : -0.045, 0.006 * Math.cos(time * 0.013));
            }
        }
    }

    /** In the second sea there are motes too, but they give light, and go with his breath: away from his face, and to it. */
    private static void warms(ClientWorld world, Vec3d eye, float flow, boolean less) {
        Random r = world.random;
        for (int i = 0; i < (less ? 1 : 2); i++) {
            double x = eye.x + (r.nextDouble() - 0.5) * 30.0, y = eye.y + (r.nextDouble() - 0.5) * 18.0, z = eye.z + (r.nextDouble() - 0.5) * 30.0;
            if (White.golden(y) && world.getBlockState(BlockPos.ofFloored(x, y, z)).isOf(Blocks.AIR)) {
                Vec3d off = new Vec3d(x, y, z).subtract(nose()), way = off.normalize().multiply(0.05 * flow * MathHelper.clamp(1.0 - off.length() / 90.0, 0.0, 1.0));
                world.addParticle(DeepThings.WARM, x, y, z, way.x, way.y + 0.004, way.z);
            }
        }
        // out of the nostrils it comes in a stream, and one sees it
        if (flow > 0.25F && eye.squaredDistanceTo(nose()) < 80.0 * 80.0) {
            for (int i = 0; i < 2; i++) {
                double side = r.nextBoolean() ? 1.0 : -1.0;
                Vec3d at = nose().add(side * 5.6 + (r.nextDouble() - 0.5) * 3.0, -2.0, (r.nextDouble() - 0.5) * 2.0);
                world.addParticle(DeepThings.WARM, true, at.x, at.y, at.z, side * 0.03 * flow, 0.10 * flow, 0.13 * flow);
            }
        }
    }

    /** Where his nose is, told in the world. */
    private static Vec3d nose() {
        return new Vec3d(DeepClient.oceanX + Sleeper.X + 0.5, Sleeper.BED + 24.0, 8 + Sleeper.Z + 28.0);
    }

    private static void breathes(ClientWorld world, Vec3d eye, long time) {
        long t = Math.floorMod(time, (long)Breath.LONG);
        if (t != 2 && t != Breath.OUT) {
            return;
        }
        // it is so large that one hears it everywhere there; over the plain it comes from under one's feet
        boolean aside = DeepSky.within(eye) || eye.x - DeepClient.oceanX > 500.0;
        Vec3d from = aside ? eye.add(0.0, -6.0, 0.0) : White.airy(eye.y) ? new Vec3d(eye.x, White.TOP, eye.z) : nose();
        double far = Math.min(14.0, from.distanceTo(eye));
        Vec3d at = far < 0.5 ? from : eye.add(from.subtract(eye).normalize().multiply(far));
        float loud = White.airy(eye.y) ? 0.55F : aside ? 0.8F : (float)MathHelper.clamp(1.5 - from.distanceTo(eye) / 110.0, 0.45, 1.4);
        world.playSound(at.x, at.y, at.z, t == 2 ? DeepSounds.SLEEPER_IN : DeepSounds.SLEEPER_OUT, SoundCategory.AMBIENT, loud, 1.0F, false);
    }
}
