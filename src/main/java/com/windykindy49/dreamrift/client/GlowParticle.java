package com.windykindy49.dreamrift.client;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.MathHelper;

/**
 * All the particles of the mod are one kind of thing with different habits: a small sprite that drifts and is gone. The three dusts go as the game's own specks do,
 * pixel by pixel and never half there; the rest thin out.
 */
public class GlowParticle extends SpriteBillboardParticle {
    public enum Kind {
        /** Golden dust that rises slowly and twinkles. */
        DREAM(40, 0.12F, -0.004F, true, 0.0F),
        /** Dark red dust that sinks. */
        NIGHTMARE(34, 0.12F, 0.01F, false, 0.0F),
        /** Dust of the night itself: it hangs, and sinks slowly. */
        NIGHT(42, 0.14F, 0.006F, true, 0.0F),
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

        boolean dust() {
            return this == DREAM || this == NIGHTMARE || this == NIGHT;
        }
    }

    private final Kind kind;
    private final SpriteProvider sprites;
    private final int twinkle;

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
        this.twinkle = this.random.nextInt(12);
        if (kind == Kind.RAIN) {
            this.velocityY = 0.55 + this.random.nextDouble() * 0.2;
            this.velocityX = 0.0;
            this.velocityZ = 0.0;
        }
        this.look();
    }

    /** The picture for its age. A speck of dust opens from a single pixel, and at the end goes back to it; the golden one winks between. */
    private void look() {
        if (!this.kind.dust()) {
            this.setSpriteForAge(this.sprites);
            return;
        }
        float f = (float)this.age / this.maxAge;
        int k = f < 0.12F ? 3 - (int)(f / 0.04F) : f > 0.64F ? Math.min(3, 1 + (int)((f - 0.64F) / 0.12F)) : this.kind == Kind.DREAM && (this.age + this.twinkle) / 6 % 2 == 0 ? 1 : 0;
        this.setSprite(this.sprites.getSprite(k, 3));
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
        this.look();
        if (this.kind != Kind.RAIN) {
            this.velocityY -= this.kind.gravity * 0.1;
            this.velocityX *= 0.96;
            this.velocityZ *= 0.96;
            this.velocityY *= 0.96;
        }
        this.scale = Math.max(0.01F, this.scale + this.kind.growth);
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        if (!this.kind.dust()) {
            float f = (float)this.age / this.maxAge;
            this.alpha = MathHelper.clamp(f < 0.15F ? f / 0.15F : 1.0F - (f - 0.15F) / 0.85F, 0.0F, 1.0F) * (this.kind == Kind.SAND ? 0.5F : 0.9F);
        }
    }

    @Override
    protected int getBrightness(float tint) {
        return this.kind.bright ? 0xF000F0 : super.getBrightness(tint);
    }

    @Override
    public ParticleTextureSheet getType() {
        return this.kind.dust() ? ParticleTextureSheet.PARTICLE_SHEET_OPAQUE : ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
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
