package com.windykindy49.dreamrift.client;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.MathHelper;

/** All the particles of the mod are one kind of thing with different habits: a small sprite that glows, drifts and fades. */
public class GlowParticle extends SpriteBillboardParticle {
    public enum Kind {
        /** Golden dust that rises slowly and twinkles. */
        DREAM(40, 0.09F, -0.004F, true, 0.0F),
        /** Dark red dust that sinks. */
        NIGHTMARE(34, 0.11F, 0.01F, false, 0.0F),
        /** Dust of the night itself: it hangs, and sinks slowly. */
        NIGHT(42, 0.11F, 0.006F, true, 0.0F),
        /** A pale puff that spreads as it thins. */
        SAND(36, 0.22F, 0.02F, false, 0.012F),
        /** A z over a sleeper: up, growing, gone. */
        ZZZ(44, 0.12F, -0.012F, true, 0.004F),
        /** Rain falling upwards. */
        RAIN(26, 0.1F, -0.5F, false, 0.0F),
        /** A sliver of the skin of the dream. */
        EDGE(30, 0.28F, 0.0F, true, -0.004F);

        final int life;
        final float size;
        final float gravity;
        final boolean bright;
        final float growth;

        Kind(int life, float size, float gravity, boolean bright, float growth) {
            this.life = life;
            this.size = size;
            this.gravity = gravity;
            this.bright = bright;
            this.growth = growth;
        }
    }

    private final Kind kind;
    private final SpriteProvider sprites;
    private final float twinkle;

    protected GlowParticle(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, Kind kind, SpriteProvider sprites) {
        super(world, x, y, z);
        this.kind = kind;
        this.sprites = sprites;
        this.velocityX = vx + (this.random.nextDouble() - 0.5) * 0.01;
        this.velocityY = vy;
        this.velocityZ = vz + (this.random.nextDouble() - 0.5) * 0.01;
        this.maxAge = kind.life + this.random.nextInt(kind.life / 3 + 1);
        this.scale = kind.size * (0.75F + this.random.nextFloat() * 0.5F);
        this.gravityStrength = 0.0F;
        this.collidesWithWorld = false;
        this.twinkle = this.random.nextFloat() * 6.28F;
        if (kind == Kind.RAIN) {
            this.velocityY = 0.55 + this.random.nextDouble() * 0.2;
            this.velocityX = 0.0;
            this.velocityZ = 0.0;
        }
        this.setSpriteForAge(sprites);
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;
        if (this.age++ >= this.maxAge) {
            this.markDead();
            return;
        }
        this.setSpriteForAge(this.sprites);
        if (this.kind != Kind.RAIN) {
            this.velocityY -= this.kind.gravity * 0.1;
            this.velocityX *= 0.96;
            this.velocityZ *= 0.96;
            this.velocityY *= 0.96;
        }
        this.scale = Math.max(0.01F, this.scale + this.kind.growth);
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        float f = (float)this.age / this.maxAge;
        float fade = f < 0.15F ? f / 0.15F : 1.0F - (f - 0.15F) / 0.85F;
        this.alpha = MathHelper.clamp(fade, 0.0F, 1.0F) * (this.kind == Kind.DREAM ? 0.75F + 0.25F * MathHelper.sin(this.age * 0.6F + this.twinkle) : this.kind == Kind.SAND ? 0.6F : 0.9F);
    }

    @Override
    protected int getBrightness(float tint) {
        return this.kind.bright ? 0xF000F0 : super.getBrightness(tint);
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static final class Factory implements ParticleFactory<DefaultParticleType> {
        private final SpriteProvider sprites;
        private final Kind kind;

        public Factory(SpriteProvider sprites, Kind kind) {
            this.sprites = sprites;
            this.kind = kind;
        }

        @Override
        public Particle createParticle(DefaultParticleType type, ClientWorld world, double x, double y, double z, double vx, double vy, double vz) {
            return new GlowParticle(world, x, y, z, vx, vy, vz, this.kind, this.sprites);
        }
    }
}
