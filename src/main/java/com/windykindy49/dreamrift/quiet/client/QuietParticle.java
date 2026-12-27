package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.QuietThings;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.MathHelper;

/** What hangs in the air of such a night: the letters over a sleeper, the dark that stands up from the ground, moonlight, feathers, drops. */
abstract class QuietParticle extends SpriteBillboardParticle {
    protected float before, after;

    private QuietParticle(ClientWorld world, double x, double y, double z) {
        super(world, x, y, z);
        this.collidesWithWorld = false;
    }

    static void init() {
        register(QuietThings.LETTER, Letter::new);
        register(QuietThings.MIST, Mist::new);
        register(QuietThings.MOON, Moon::new);
        register(QuietThings.FEATHER, Feather::new);
        register(QuietThings.WET, Wet::new);
    }

    private interface Maker {
        QuietParticle make(ClientWorld world, double x, double y, double z, double a, double b, double c, FabricSpriteProvider sprites);
    }

    private static void register(DefaultParticleType type, Maker maker) {
        ParticleFactoryRegistry.getInstance().register(type, sprites -> (t, world, x, y, z, a, b, c) -> maker.make(world, x, y, z, a, b, c, sprites));
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    /** It shows itself, stays, and is gone: how far in, and for how long it goes. */
    protected float shown(float in, float out) {
        float f = (float)this.age / this.maxAge;
        return MathHelper.clamp(Math.min(f / in, (1.0F - f) / out), 0.0F, 1.0F);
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
        this.goes();
        this.move(this.velocityX, this.velocityY, this.velocityZ);
    }

    abstract void goes();

    /** A letter that goes up over a sleeper: the deeper the sleep the larger, the slower and the warmer. Of a snorer they come in jerks. */
    static final class Letter extends QuietParticle {
        private final float deep, sway, side, size, jerk;

        Letter(ClientWorld world, double x, double y, double z, double deep, double jerk, double none, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.deep = MathHelper.clamp((float)deep, 0.0F, 1.0F);
            this.jerk = (float)jerk;
            this.sway = this.random.nextFloat() * 6.28F;
            this.side = this.random.nextBoolean() ? 1.0F : -1.0F;
            this.size = MathHelper.lerp(this.deep, 0.075F, 0.215F) * (0.9F + this.random.nextFloat() * 0.2F);
            this.maxAge = (int)MathHelper.lerp(this.deep, 34.0F, 78.0F);
            this.velocityY = MathHelper.lerp(this.deep, 0.030F, 0.019F);
            // (cold and pale over a light sleep, like lamplight over a deep one)
            this.setColor(MathHelper.lerp(this.deep, 0.66F, 1.0F), MathHelper.lerp(this.deep, 0.74F, 0.90F), MathHelper.lerp(this.deep, 0.98F, 0.62F));
            this.setSprite(sprites.getSprites().get(this.deep > 0.55F ? this.random.nextInt(2) : 2 + this.random.nextInt(2)));
            this.scale = 0.02F;
            this.alpha = 0.0F;
        }

        @Override
        void goes() {
            float t = this.age * 0.075F + this.sway;
            this.velocityX = MathHelper.sin(t) * 0.0075 + this.side * 0.0035;
            this.velocityZ = MathHelper.cos(t * 0.8F) * 0.005;
            this.velocityY *= 0.995;
            this.angle = MathHelper.sin(t * 0.9F) * 0.22F * this.side + (this.jerk > 0.0F ? MathHelper.sin(this.age * 0.9F) * 0.06F : 0.0F);
            float f = (float)this.age / this.maxAge;
            this.scale = this.size * (0.35F + 0.65F * MathHelper.sin(Math.min(1.0F, f * 1.5F) * MathHelper.HALF_PI));
            this.alpha = this.shown(0.14F, 0.42F) * MathHelper.lerp(this.deep, 0.62F, 0.96F);
        }

        @Override
        protected int getBrightness(float tint) {
            return 0xF000F0;
        }
    }

    /** The dark: it stands up from the ground, turns, and is gone. What light there is does not fall on it. */
    static final class Mist extends QuietParticle {
        private final float size, spin, thick;

        Mist(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.velocityX = vx;
            this.velocityY = vy;
            this.velocityZ = vz;
            this.maxAge = 34 + this.random.nextInt(26);
            this.size = 0.34F + this.random.nextFloat() * 0.42F;
            this.spin = (this.random.nextFloat() - 0.5F) * 0.05F;
            this.angle = this.prevAngle = this.random.nextInt(4) * MathHelper.HALF_PI;
            this.thick = 0.70F + this.random.nextFloat() * 0.3F;
            this.setSprite(sprites);
            float c = 0.8F + this.random.nextFloat() * 0.4F;
            this.setColor(0.070F * c, 0.052F * c, 0.125F * c);
            this.alpha = 0.0F;
            this.scale = this.size * 0.4F;
        }

        @Override
        void goes() {
            this.velocityX *= 0.97;
            this.velocityZ *= 0.97;
            this.velocityY *= 0.985;
            this.angle += this.spin;
            float f = (float)this.age / this.maxAge;
            this.scale = this.size * (0.4F + 0.9F * MathHelper.sin(f * MathHelper.HALF_PI));
            this.alpha = this.shown(0.22F, 0.6F) * this.thick;
        }

        @Override
        protected int getBrightness(float tint) {
            return 0xF000F0;
        }
    }

    /** A crumb of moonlight. */
    static final class Moon extends QuietParticle {
        private final float twinkle, size;

        Moon(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.velocityX = vx + (this.random.nextDouble() - 0.5) * 0.02;
            this.velocityY = vy + 0.012;
            this.velocityZ = vz + (this.random.nextDouble() - 0.5) * 0.02;
            this.maxAge = 22 + this.random.nextInt(22);
            this.size = 0.055F + this.random.nextFloat() * 0.06F;
            this.twinkle = this.random.nextFloat() * 6.28F;
            this.setSprite(sprites);
            this.setColor(0.86F, 0.92F, 1.0F);
            this.scale = this.size;
        }

        @Override
        void goes() {
            this.velocityX *= 0.95;
            this.velocityY = this.velocityY * 0.95 - 0.0008;
            this.velocityZ *= 0.95;
            this.alpha = this.shown(0.1F, 0.5F) * (0.72F + 0.28F * MathHelper.sin(this.age * 0.7F + this.twinkle));
        }

        @Override
        protected int getBrightness(float tint) {
            return 0xF000F0;
        }
    }

    /** A feather out of a pillow: it is flung, and then comes down rocking, and lies there a while. */
    static final class Feather extends QuietParticle {
        private final float way, wide;
        private int lies;

        Feather(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.velocityX = vx * 1.6 + (this.random.nextDouble() - 0.5) * 0.12;
            this.velocityY = Math.abs(vy) + 0.05 + this.random.nextDouble() * 0.09;
            this.velocityZ = vz * 1.6 + (this.random.nextDouble() - 0.5) * 0.12;
            this.collidesWithWorld = true;
            this.maxAge = 110 + this.random.nextInt(60);
            this.scale = 0.085F + this.random.nextFloat() * 0.045F;
            this.way = this.random.nextFloat() * 6.28F;
            this.wide = 0.018F + this.random.nextFloat() * 0.014F;
            this.setBoundingBoxSpacing(0.06F, 0.06F);
            this.setSprite(sprites);
            this.angle = this.prevAngle = this.random.nextFloat() * 6.28F;
        }

        @Override
        void goes() {
            float t = this.age * 0.13F + this.way;
            if (this.onGround) {
                this.velocityX = this.velocityZ = 0.0;
                this.velocityY = -0.01;
                if (++this.lies > 34) {
                    this.age = Math.max(this.age, this.maxAge - 14);
                }
            } else {
                boolean flung = this.age < 9;
                this.velocityX = this.velocityX * 0.86 + (flung ? 0.0 : MathHelper.cos(t) * this.wide * 0.35);
                this.velocityZ = this.velocityZ * 0.86 + (flung ? 0.0 : MathHelper.sin(t * 0.7F) * this.wide * 0.35);
                this.velocityY = flung ? this.velocityY * 0.84 - 0.006 : -0.022 - 0.012 * Math.abs(MathHelper.sin(t));
                this.angle += flung ? 0.16F : MathHelper.cos(t) * 0.075F;
            }
            this.alpha = this.shown(0.01F, 0.12F);
        }
    }

    /** A drop that has been splashed about. */
    static final class Wet extends QuietParticle {
        Wet(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.velocityX = vx * 0.9 + (this.random.nextDouble() - 0.5) * 0.05;
            this.velocityY = Math.abs(vy) * 0.8 + 0.06 + this.random.nextDouble() * 0.08;
            this.velocityZ = vz * 0.9 + (this.random.nextDouble() - 0.5) * 0.05;
            this.collidesWithWorld = true;
            this.maxAge = 16 + this.random.nextInt(16);
            this.scale = 0.045F + this.random.nextFloat() * 0.05F;
            this.setBoundingBoxSpacing(0.04F, 0.04F);
            this.setSprite(sprites);
            this.alpha = 0.85F;
        }

        @Override
        void goes() {
            this.velocityY -= 0.034;
            this.velocityX *= 0.97;
            this.velocityZ *= 0.97;
            if (this.onGround) {
                this.markDead();
            }
            this.alpha = this.shown(0.01F, 0.3F) * 0.85F;
        }
    }
}
