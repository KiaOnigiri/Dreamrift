package com.windykindy49.dreamrift.waking.client;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.MathHelper;

/** What rises from a cup that has just been filled: thin, winding, and gone a hand's breadth over it. */
final class Steam extends SpriteBillboardParticle {
    private final float winds;

    private Steam(ClientWorld world, double x, double y, double z, double up, SpriteProvider sprites) {
        super(world, x, y, z);
        this.setSprite(sprites.getSprite(world.random));
        this.scale = 0.05F + this.random.nextFloat() * 0.03F;
        this.maxAge = 34 + this.random.nextInt(18);
        this.collidesWithWorld = false;
        this.winds = this.random.nextFloat() * 6.28F;
        this.velocityX = this.velocityZ = 0.0;
        this.velocityY = up;
        this.alpha = 0.0F;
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
        float t = (float)this.age / this.maxAge;
        this.x += Math.sin(this.age * 0.17 + this.winds) * 0.0022;
        this.z += Math.cos(this.age * 0.13 + this.winds) * 0.0022;
        this.y += this.velocityY * (1.0 - 0.4 * t);
        this.scale += 0.0011F;
        this.alpha = 0.28F * MathHelper.sin(t * (float)Math.PI);
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    record Factory(SpriteProvider sprites) implements ParticleFactory<DefaultParticleType> {
        @Override
        public Particle createParticle(DefaultParticleType type, ClientWorld world, double x, double y, double z, double vx, double vy, double vz) {
            return new Steam(world, x, y, z, vy, this.sprites);
        }
    }
}
