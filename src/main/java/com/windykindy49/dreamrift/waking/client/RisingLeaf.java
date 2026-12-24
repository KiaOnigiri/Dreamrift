package com.windykindy49.dreamrift.waking.client;

import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

/** A leaf that falls, only the other way: off the grass, rocking and turning, slowly up into the crown it fell from. */
public final class RisingLeaf extends SpriteBillboardParticle {
    private final float swing, turn, to;

    private RisingLeaf(ClientWorld world, double x, double y, double z, double up, SpriteProvider sprites) {
        super(world, x, y, z);
        this.setSprite(sprites.getSprite(world.random));
        this.scale = 0.075F + this.random.nextFloat() * 0.05F;
        this.to = (float)up;
        this.maxAge = 400;
        this.collidesWithWorld = false;
        this.swing = this.random.nextFloat() * 6.28F;
        this.turn = (this.random.nextBoolean() ? 1.0F : -1.0F) * (0.02F + this.random.nextFloat() * 0.03F);
        this.angle = this.prevAngle = this.random.nextFloat() * 6.28F;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        int c = BiomeColors.getFoliageColor(world, BlockPos.ofFloored(x, y, z));
        float shade = 0.8F + this.random.nextFloat() * 0.25F;
        this.setColor((c >> 16 & 255) / 255.0F * shade, (c >> 8 & 255) / 255.0F * shade, (c & 255) / 255.0F * shade);
        this.alpha = 0.0F;
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;
        this.prevAngle = this.angle;
        if (this.age++ >= this.maxAge || this.y > this.to) {
            this.markDead();
            return;
        }
        // lies for a moment, and then goes
        float t = this.age;
        double lift = 0.036 * MathHelper.clamp((t - 12.0F) / 20.0F, 0.0F, 1.0F);
        double sway = Math.sin(t * 0.11 + this.swing);
        this.x += sway * 0.018 * Math.min(1.0F, t / 30.0F);
        this.z += Math.cos(t * 0.083 + this.swing) * 0.014 * Math.min(1.0F, t / 30.0F);
        this.y += lift * (1.0 - 0.35 * sway * sway);
        this.angle += this.turn * (1.0F + (float)sway);
        this.alpha = MathHelper.clamp(t / 8.0F, 0.0F, 1.0F) * (float)MathHelper.clamp((this.to - this.y) / 0.6, 0.0, 1.0);
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    record Factory(SpriteProvider sprites) implements ParticleFactory<DefaultParticleType> {
        @Override
        public Particle createParticle(DefaultParticleType type, ClientWorld world, double x, double y, double z, double vx, double vy, double vz) {
            return new RisingLeaf(world, x, y, z, vy, this.sprites);
        }
    }
}
