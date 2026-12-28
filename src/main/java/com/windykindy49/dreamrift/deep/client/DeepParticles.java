package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepThings;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

/** The small things that hang in the water: motes that sink for ever, steam from a kettle, rings of a song, the trail that shows the way out. */
final class DeepParticles {
    private DeepParticles() {
    }

    enum Habit {
        MOTE, STEAM, SONG, TRAIL, MOTH, SCRAP, WARM, DUST
    }

    static void init() {
        ParticleFactoryRegistry r = ParticleFactoryRegistry.getInstance();
        r.register(DeepThings.MOTE, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, Habit.MOTE, s));
        r.register(DeepThings.STEAM, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, Habit.STEAM, s));
        r.register(DeepThings.SONG, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, Habit.SONG, s));
        r.register(DeepThings.MOTH, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, Habit.MOTH, s));
        r.register(DeepThings.SCRAP_MOTE, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, Habit.SCRAP, s));
        r.register(DeepThings.WARM, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, Habit.WARM, s));
        r.register(DeepThings.DUST, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, Habit.DUST, s));
        r.register(DeepThings.TRAIL, s -> (type, world, x, y, z, vx, vy, vz) -> new Bit(world, x, y, z, vx, vy, vz, Habit.TRAIL, s));
    }

    /** What sinks through the water about the one who looks: it is by this that one sees that one moves. */
    static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null || DeepClient.depth < 0.5F || com.windykindy49.dreamrift.deep.White.airy(client.gameRenderer.getCamera().getPos().y) || client.options.getParticles().getValue() == ParticlesMode.MINIMAL) {
            return;
        }
        Vec3d eye = client.gameRenderer.getCamera().getPos();
        Random r = world.random;
        int n = client.options.getParticles().getValue() == ParticlesMode.DECREASED ? 1 : 3;
        for (int i = 0; i < n; i++) {
            double far = 3.0 + r.nextDouble() * 13.0, a = r.nextDouble() * Math.PI * 2.0;
            double x = eye.x + Math.cos(a) * far, y = eye.y + (r.nextDouble() - 0.45) * 14.0, z = eye.z + Math.sin(a) * far;
            if (y < Deep.SURFACE - 0.5 && world.getBlockState(BlockPos.ofFloored(x, y, z)).isOf(Blocks.AIR)) {
                world.addParticle(DeepThings.MOTE, x, y, z, (r.nextDouble() - 0.5) * 0.01, -0.008, (r.nextDouble() - 0.5) * 0.01);
            }
        }
    }

    static final class Bit extends SpriteBillboardParticle {
        private final Habit habit;
        private final float size, phase;
        /** For a moth: what it goes round, how far off, and which way round it is just now. */
        private double midX, midY, midZ, far, turn, turns;
        private final SpriteProvider sprites;

        Bit(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, Habit habit, SpriteProvider sprites) {
            super(world, x, y, z);
            this.habit = habit;
            this.sprites = sprites;
            this.phase = this.random.nextFloat() * 6.28F;
            this.velocityX = vx;
            this.velocityY = vy;
            this.velocityZ = vz;
            this.collidesWithWorld = false;
            this.gravityStrength = 0.0F;
            this.alpha = 0.0F;
            switch (habit) {
                case MOTE -> {
                    this.maxAge = 90 + this.random.nextInt(80);
                    this.size = 0.018F + this.random.nextFloat() * this.random.nextFloat() * 0.05F;
                    float v = 0.72F + this.random.nextFloat() * 0.28F;
                    this.setColor(v * 0.94F, v, v);
                }
                case STEAM -> {
                    this.maxAge = 26 + this.random.nextInt(14);
                    this.size = 0.09F + this.random.nextFloat() * 0.06F;
                }
                case SONG -> {
                    this.maxAge = 34;
                    this.size = 0.16F;
                }
                case MOTH -> {
                    // it is told where it is and how that lies from what it goes round
                    this.maxAge = 110 + this.random.nextInt(90);
                    this.size = 0.075F + this.random.nextFloat() * 0.03F;
                    boolean told = vx * vx + vz * vz > 0.04;
                    this.midX = told ? x - vx : x;
                    this.midY = told ? y - vy : y;
                    this.midZ = told ? z - vz : z;
                    this.far = told ? Math.sqrt(vx * vx + vz * vz) : 1.1 + this.random.nextFloat() * 0.6;
                    this.turn = told ? Math.atan2(vz, vx) : this.random.nextDouble() * Math.PI * 2.0;
                    this.turns = (this.random.nextBoolean() ? 1.0 : -1.0) * (0.045 + this.random.nextDouble() * 0.05);
                    this.velocityX = this.velocityY = this.velocityZ = 0.0;
                }
                case SCRAP -> {
                    this.maxAge = 110 + this.random.nextInt(70);
                    this.size = 0.045F + this.random.nextFloat() * 0.055F;
                    float v = 0.90F + this.random.nextFloat() * 0.10F;
                    this.setColor(v, v * 0.99F, v * 0.96F);
                }
                case WARM -> {
                    this.maxAge = 44 + this.random.nextInt(40);
                    this.size = 0.03F + this.random.nextFloat() * this.random.nextFloat() * 0.07F;
                    this.setColor(1.0F, 0.80F + this.random.nextFloat() * 0.14F, 0.46F + this.random.nextFloat() * 0.2F);
                }
                case DUST -> {
                    this.maxAge = 26 + this.random.nextInt(26);
                    this.size = 0.06F + this.random.nextFloat() * 0.07F;
                    float v = 0.80F + this.random.nextFloat() * 0.20F;
                    this.setColor(v, v * 0.90F, v * 0.98F);
                }
                default -> {
                    this.maxAge = 100 + this.random.nextInt(30);
                    this.size = 0.12F + this.random.nextFloat() * 0.05F;
                }
            }
            this.scale = this.size;
            this.setSprite(sprites);
            if (habit == Habit.SCRAP) {
                // each is a scrap of another shape, and lies in the air another way
                this.setSprite(sprites.getSprite(this.random.nextInt(4), 3));
                this.angle = this.prevAngle = this.phase;
            }
            if (habit == Habit.SONG || habit == Habit.STEAM) {
                this.setSpriteForAge(sprites);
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
            float t = (float)this.age / this.maxAge, in = MathHelper.clamp(this.age / 12.0F, 0.0F, 1.0F), out = MathHelper.clamp((1.0F - t) * 4.0F, 0.0F, 1.0F);
            switch (this.habit) {
                case MOTE -> {
                    this.alpha = in * out * 0.62F;
                    Vec3d w = Sparks.wind;
                    this.move(this.velocityX + w.x + MathHelper.sin(this.age * 0.04F + this.phase) * 0.004, this.velocityY + w.y, this.velocityZ + w.z + MathHelper.cos(this.age * 0.035F + this.phase) * 0.004);
                }
                case STEAM -> {
                    this.setSpriteForAge(this.sprites);
                    this.alpha = MathHelper.clamp(this.age / 5.0F, 0.0F, 1.0F) * out * 0.3F;
                    this.scale = this.size * (1.0F + t * 1.6F);
                    this.move(this.velocityX + MathHelper.sin(this.age * 0.2F + this.phase) * 0.004, this.velocityY + 0.018, this.velocityZ);
                }
                case SONG -> {
                    this.setSpriteForAge(this.sprites);
                    this.alpha = out * 0.8F;
                    this.scale = this.size * (1.0F + t * 3.0F);
                    this.velocityX *= 0.95;
                    this.velocityY *= 0.95;
                    this.velocityZ *= 0.95;
                    this.move(this.velocityX, this.velocityY, this.velocityZ);
                }
                case MOTH -> {
                    this.alpha = in * out * 0.9F;
                    this.setSprite(this.sprites.getSprite((this.age + (int)(this.phase * 3.0F)) / 2 % 2, 1));
                    this.turn += this.turns * (1.0 + 0.7 * MathHelper.sin(this.age * 0.11F + this.phase));
                    double r = this.far + 0.22 * MathHelper.sin(this.age * 0.17F + this.phase * 2.0F);
                    this.setPos(this.midX + Math.cos(this.turn) * r, this.midY + 0.34 * MathHelper.sin(this.age * 0.09F + this.phase) + 0.05 * MathHelper.sin(this.age * 0.8F), this.midZ + Math.sin(this.turn) * r);
                }
                case SCRAP -> {
                    this.alpha = in * out;
                    this.prevAngle = this.angle;
                    this.angle += 0.05F * MathHelper.sin(this.phase * 3.0F) + 0.03F * MathHelper.sin(this.age * 0.07F + this.phase);
                    if (this.world.getBlockState(BlockPos.ofFloored(this.x, this.y - 0.05, this.z)).isAir() || this.velocityY > 0.0) {
                        this.move(this.velocityX + MathHelper.sin(this.age * 0.05F + this.phase) * 0.016, this.velocityY + MathHelper.sin(this.age * 0.10F + this.phase) * 0.010, this.velocityZ + MathHelper.cos(this.age * 0.043F + this.phase) * 0.016);
                    } else {
                        this.age = Math.max(this.age, this.maxAge - 24);     // it has come down, and is one of the others now
                    }
                }
                case WARM -> {
                    this.alpha = in * out * (0.75F + 0.25F * MathHelper.sin(this.age * 0.22F + this.phase));
                    this.move(this.velocityX + MathHelper.sin(this.age * 0.06F + this.phase) * 0.012, this.velocityY + MathHelper.sin(this.age * 0.08F + this.phase * 2.0F) * 0.010, this.velocityZ + MathHelper.cos(this.age * 0.05F + this.phase) * 0.012);
                }
                case DUST -> {
                    this.setSprite(this.sprites.getSprite((this.age / 3 + (int)this.phase) % 3, 2));
                    this.alpha = in * out * 0.95F;
                    this.velocityX *= 0.90;
                    this.velocityY = this.velocityY * 0.90 - 0.003;
                    this.velocityZ *= 0.90;
                    this.move(this.velocityX + MathHelper.sin(this.age * 0.2F + this.phase) * 0.006, this.velocityY, this.velocityZ + MathHelper.cos(this.age * 0.17F + this.phase) * 0.006);
                }
                default -> {
                    this.alpha = in * out * (0.7F + 0.3F * MathHelper.sin(this.age * 0.3F + this.phase));
                    this.move(this.velocityX, this.velocityY + MathHelper.sin(this.age * 0.1F + this.phase) * 0.003, this.velocityZ);
                }
            }
        }

        /** Right before the eye the smallest of them would be a square as large as a hand: there they dwindle to nothing. */
        @Override
        public float getSize(float delta) {
            Vec3d eye = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
            float far = (float)Math.sqrt(eye.squaredDistanceTo(this.x, this.y, this.z));
            return this.scale * MathHelper.clamp((far - 0.35F) / 1.3F, 0.0F, 1.0F);
        }

        @Override
        protected int getBrightness(float tint) {
            // motes take what light there is and a little of their own; the rest give light
            if (this.habit == Habit.STEAM || this.habit == Habit.SCRAP) {
                return super.getBrightness(tint);
            }
            if (this.habit == Habit.MOTE) {
                int light = super.getBrightness(tint);
                return Math.max(light & 0xFFFF, 0x40) | light & 0xFFFF0000;
            }
            return 0xF000F0;
        }

        @Override
        public ParticleTextureSheet getType() {
            return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

}
