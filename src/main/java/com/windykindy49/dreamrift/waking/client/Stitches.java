package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.waking.Noticing;
import com.windykindy49.dreamrift.waking.WakingNet;
import com.windykindy49.dreamrift.waking.WakingThings;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** All the answer a dream gives to being noticed: a few golden stitches show for a breath about the wrong thing, as if it were sewn on, and a thread sounds. */
public final class Stitches extends SpriteBillboardParticle {
    private final int wait;

    private Stitches(ClientWorld world, double x, double y, double z, double size, double wait, SpriteProvider sprites) {
        super(world, x, y, z);
        this.setSprite(sprites.getSprite(world.random));
        this.scale = (float)(size > 0.0 ? size : 0.07);
        this.wait = (int)wait;
        this.maxAge = 30 + this.wait;
        this.collidesWithWorld = false;
        this.gravityStrength = 0.0F;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        this.alpha = 0.0F;
        this.angle = this.prevAngle = (this.random.nextFloat() - 0.5F) * 0.5F;
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;
        this.prevAngle = this.angle;
        if (this.age++ >= this.maxAge) {
            this.markDead();
            return;
        }
        float t = this.age - this.wait;
        this.alpha = t <= 0.0F ? 0.0F : MathHelper.clamp(t / 3.0F, 0.0F, 1.0F) * MathHelper.clamp((30.0F - t) / 14.0F, 0.0F, 1.0F);
    }

    @Override
    protected int getBrightness(float tint) {
        return 0xF000F0;
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    record Factory(SpriteProvider sprites) implements ParticleFactory<DefaultParticleType> {
        @Override
        public Particle createParticle(DefaultParticleType type, ClientWorld world, double x, double y, double z, double vx, double vy, double vz) {
            return new Stitches(world, x, y, z, vx, vy, this.sprites);
        }
    }

    /** The nth wrong thing has been seen: here, or on these, or there in the sky. */
    static void show(MinecraftClient client, int n, List<Box> boxes, int[] ids, Vec3d sky) {
        if (client.world == null || client.player == null) {
            return;
        }
        // three notes of one chord, one for each; or eight steps up, where a whole house is looked through
        float[] notes = n > WakingNet.OF_EIGHT ? new float[]{0.7492F, 0.8909F, 1.0F, 1.1892F, 1.3348F, 1.4983F, 1.7818F, 2.0F} : new float[]{1.0F, 1.1892F, 1.4983F, 1.7818F};
        WakingClient.sound(WakingThings.STITCH, 0.8F, notes[Math.max(0, Math.min(notes.length - 1, (n > WakingNet.OF_EIGHT ? n - WakingNet.OF_EIGHT : n) - 1))]);
        for (Box b : boxes) {
            about(client.world, b.expand(0.02), client.player.getEyePos());
        }
        for (int id : ids) {
            Entity e = client.world.getEntityById(id);
            if (e != null) {
                Box size = Noticing.seen(WakingClient.isAbout("beast_big", e) ? "beast_big" : WakingClient.isAbout("beast_small", e) ? "beast_small" : "", e);
                about(client.world, size.expand(0.08), client.player.getEyePos());
            }
        }
        if (sky != null) {
            Vec3d at = client.player.getEyePos().add(sky.multiply(28.0)), side = sky.crossProduct(new Vec3d(0.0, 1.0, 0.0)).normalize(), up = side.crossProduct(sky);
            for (int k = 0; k < 26; k++) {
                double a = k / 26.0 * Math.PI * 2.0;
                Vec3d p = at.add(side.multiply(Math.cos(a) * 5.2)).add(up.multiply(Math.sin(a) * 5.2));
                client.world.addParticle(WakingThings.STITCH_PARTICLE, true, p.x, p.y, p.z, 0.42, k * 0.4, 0.0);
            }
        }
    }

    /** Along the edges of it, one after another, as if a needle went round; of a large thing only the part near the eyes. */
    private static void about(ClientWorld world, Box b, Vec3d eye) {
        double[][] c = {{b.minX, b.minY, b.minZ}, {b.maxX, b.minY, b.minZ}, {b.maxX, b.minY, b.maxZ}, {b.minX, b.minY, b.maxZ}, {b.minX, b.maxY, b.minZ}, {b.maxX, b.maxY, b.minZ}, {b.maxX, b.maxY, b.maxZ}, {b.minX, b.maxY, b.maxZ}};
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        double all = 4.0 * (b.getXLength() + b.getYLength() + b.getZLength()), step = Math.max(0.2, all / 90.0);
        double run = 0.0;
        for (int[] e : edges) {
            double[] p = c[e[0]], q = c[e[1]];
            double len = Math.abs(p[0] - q[0]) + Math.abs(p[1] - q[1]) + Math.abs(p[2] - q[2]);
            for (double at = step / 2.0; at < len; at += step) {
                double f = at / len;
                double x = MathHelper.lerp(f, p[0], q[0]), y = MathHelper.lerp(f, p[1], q[1]), z = MathHelper.lerp(f, p[2], q[2]);
                if (eye.squaredDistanceTo(x, y, z) < 60.0 * 60.0) {
                    world.addParticle(WakingThings.STITCH_PARTICLE, true, x, y, z, Math.min(0.3, 0.055 + all * 0.0012), (run + at) / all * 9.0, 0.0);
                }
            }
            run += len;
        }
    }
}
