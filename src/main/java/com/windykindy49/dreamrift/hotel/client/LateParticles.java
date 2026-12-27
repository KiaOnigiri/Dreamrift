package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.hotel.HotelParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** What flies, falls and shines above the sixtieth number: prints of feet that light up before they are trodden in, flakes of brass off the case of the master, those who go home at last. */
final class LateParticles {
    private LateParticles() {
    }

    static void register() {
        ParticleFactoryRegistry r = ParticleFactoryRegistry.getInstance();
        r.register(HotelParticles.STEP, s -> (type, world, x, y, z, vx, vy, vz) -> new Print(world, x, y, z, vx, vy, vz, false, s));
        r.register(HotelParticles.PAST_STEP, s -> (type, world, x, y, z, vx, vy, vz) -> new Print(world, x, y, z, vx, vy, vz, true, s));
        r.register(HotelParticles.BRASS, s -> (type, world, x, y, z, vx, vy, vz) -> new Flake(world, x, y, z, vx, vy, vz, s));
        r.register(HotelParticles.GUEST, s -> (type, world, x, y, z, vx, vy, vz) -> new Guest(world, x, y, z, vx, vy, vz, s));
    }

    /**
     * The print of a sole, flat on the floor. Its speed is no speed: along the floor it says which way the foot stood, and by its length which foot it was; upwards, in thousandths, for how many ticks it is to be seen.
     * That of the echo grows brighter up to the moment it is trodden in; that of last night is worn, and only fades.
     */
    private static final class Print extends SpriteBillboardParticle {
        private final double east, south;
        private final boolean left, past;

        Print(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, boolean past, SpriteProvider sprites) {
            super(world, x, y, z);
            double long_ = Math.max(1.0E-4, Math.hypot(vx, vz));
            this.east = vx / long_;
            this.south = vz / long_;
            this.left = long_ > 1.25;
            this.past = past;
            this.maxAge = MathHelper.clamp((int)Math.round(vy * 1000.0), 5, 600);
            this.velocityX = this.velocityY = this.velocityZ = 0.0;
            this.collidesWithWorld = false;
            this.gravityStrength = 0.0F;
            this.scale = 0.25F;
            this.alpha = 0.0F;
            // (one a hair above another, or two in one place would flicker)
            this.setPos(x, y + this.random.nextFloat() * 0.012F, z);
            this.prevPosY = this.y;
            this.setSprite(sprites);
            if (past) {
                this.setColor(1.0F, 0.83F, 0.60F);
            } else {
                this.setColor(0.80F, 0.66F, 1.0F);
            }
        }

        @Override
        public void tick() {
            if (this.age++ >= this.maxAge) {
                this.markDead();
                return;
            }
            float in = MathHelper.clamp(this.age / 5.0F, 0.0F, 1.0F), left = this.maxAge - this.age;
            if (this.past) {
                this.alpha = in * MathHelper.clamp(left / 40.0F, 0.0F, 1.0F) * 0.62F;
            } else {
                float near = 1.0F - MathHelper.clamp((left - 4.0F) / 70.0F, 0.0F, 1.0F);
                this.alpha = in * MathHelper.clamp(left / 4.0F, 0.0F, 1.0F) * (0.42F + 0.58F * near * near);
            }
        }

        @Override
        public void buildGeometry(VertexConsumer to, Camera camera, float delta) {
            Vec3d eye = camera.getPos();
            float x = (float)(this.x - eye.x), y = (float)(this.y - eye.y), z = (float)(this.z - eye.z), s = this.scale;
            // forwards is where the toes are; to the right of it lies the outer edge of the right foot
            float fx = (float)this.east * s, fz = (float)this.south * s, rx = -fz, rz = fx;
            float u0 = this.left ? this.getMaxU() : this.getMinU(), u1 = this.left ? this.getMinU() : this.getMaxU(), v0 = this.getMinV(), v1 = this.getMaxV();
            int light = 15728880;
            float up = eye.y >= this.y ? 1.0F : -1.0F;
            corner(to, x - rx * up - fx, y, z - rz * up - fz, up > 0.0F ? u0 : u1, v1, light);
            corner(to, x + rx * up - fx, y, z + rz * up - fz, up > 0.0F ? u1 : u0, v1, light);
            corner(to, x + rx * up + fx, y, z + rz * up + fz, up > 0.0F ? u1 : u0, v0, light);
            corner(to, x - rx * up + fx, y, z - rz * up + fz, up > 0.0F ? u0 : u1, v0, light);
        }

        private void corner(VertexConsumer to, float x, float y, float z, float u, float v, int light) {
            to.vertex(x, y, z).texture(u, v).color(this.red, this.green, this.blue, this.alpha).light(light).next();
        }

        @Override
        public ParticleTextureSheet getType() {
            return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /** A tooth, a screw, a flake: it is thrown off, turns over and over, falls, and lies there for a moment. */
    private static final class Flake extends SpriteBillboardParticle {
        private final float spin;

        Flake(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, SpriteProvider sprites) {
            super(world, x, y, z, vx, vy, vz);
            this.velocityX = vx * 1.6 + (this.random.nextDouble() - 0.5) * 0.10;
            this.velocityY = Math.abs(vy) * 1.6 + 0.05 + this.random.nextDouble() * 0.10;
            this.velocityZ = vz * 1.6 + (this.random.nextDouble() - 0.5) * 0.10;
            this.gravityStrength = 0.55F;
            this.velocityMultiplier = 0.96F;
            this.maxAge = 22 + this.random.nextInt(20);
            this.scale = 0.045F + this.random.nextFloat() * 0.05F;
            this.angle = this.prevAngle = this.random.nextFloat() * 6.28F;
            this.spin = (this.random.nextFloat() - 0.5F) * 0.9F;
            this.setSprite(sprites);
            float v = 0.82F + this.random.nextFloat() * 0.18F;
            this.setColor(v, v, v);
        }

        @Override
        public void tick() {
            super.tick();
            this.prevAngle = this.angle;
            this.angle += this.onGround ? 0.0F : this.spin;
            this.alpha = MathHelper.clamp((this.maxAge - this.age) / 6.0F, 0.0F, 1.0F);
        }

        @Override
        protected int getBrightness(float tint) {
            // brass takes what light there is, and glitters by itself while it turns over
            int light = super.getBrightness(tint);
            int own = this.onGround ? 80 : 120 + (int)(80.0F * MathHelper.abs(MathHelper.sin(this.angle * 2.0F)));
            return Math.max(light & 0xFFFF, own) | light & 0xFFFF0000;
        }

        @Override
        public ParticleTextureSheet getType() {
            return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /** A light that rises slowly from side to side, with others, and is gone somewhere above. */
    private static final class Guest extends SpriteBillboardParticle {
        private final float size, phase, sways;
        private final SpriteProvider sprites;

        Guest(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, SpriteProvider sprites) {
            super(world, x, y, z);
            this.sprites = sprites;
            this.velocityX = vx * 0.6;
            this.velocityY = 0.018 + this.random.nextDouble() * 0.030;
            this.velocityZ = vz * 0.6;
            this.collidesWithWorld = false;
            this.gravityStrength = 0.0F;
            this.maxAge = 90 + this.random.nextInt(110);
            this.size = 0.05F + this.random.nextFloat() * this.random.nextFloat() * 0.10F;
            this.scale = this.size;
            this.phase = this.random.nextFloat() * 6.28F;
            this.sways = 0.004F + this.random.nextFloat() * 0.008F;
            this.alpha = 0.0F;
            this.setSprite(sprites.getSprite(this.random));
            // most are of the gold of the lamps, some of the lilac of the house
            if (this.random.nextInt(4) == 0) {
                this.setColor(0.84F, 0.72F, 1.0F);
            } else {
                this.setColor(1.0F, 0.86F + this.random.nextFloat() * 0.10F, 0.60F + this.random.nextFloat() * 0.18F);
            }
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
            this.velocityX *= 0.95;
            this.velocityZ *= 0.95;
            this.move(this.velocityX + MathHelper.sin(this.age * 0.05F + this.phase) * this.sways, this.velocityY, this.velocityZ + MathHelper.cos(this.age * 0.043F + this.phase) * this.sways);
            this.alpha = MathHelper.clamp(this.age / 14.0F, 0.0F, 1.0F) * MathHelper.clamp((this.maxAge - this.age) / 40.0F, 0.0F, 1.0F) * (0.78F + 0.22F * MathHelper.sin(this.age * 0.23F + this.phase));
            this.scale = this.size * (0.9F + 0.1F * MathHelper.sin(this.age * 0.31F + this.phase * 2.0F));
        }

        @Override
        protected int getBrightness(float tint) {
            return 15728880;
        }

        @Override
        public ParticleTextureSheet getType() {
            return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
        }
    }
}
