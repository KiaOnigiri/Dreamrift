package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.QuietThings;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.Direction;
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
        register(QuietThings.STREAK, Streak::new);
        register(QuietThings.FLUFF, Fluff::new);
        register(QuietThings.SCRAP, Scrap::new);
        register(QuietThings.PLUME, Feather::large);
        register(QuietThings.SPOT, Spot::new);
        register(QuietThings.RIPPLE, Ring::new);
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

        /** One of his: they are longer than a pillow has. */
        static Feather large(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            Feather f = new Feather(world, x, y, z, vx, vy, vz, sprites);
            f.scale *= 1.9F;
            return f;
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

    /** A breath of wind that can be seen: a curl that shoots along, uncoils, and is gone. */
    static final class Streak extends QuietParticle {
        private final FabricSpriteProvider sprites;

        Streak(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.sprites = sprites;
            this.velocityX = vx;
            this.velocityY = vy;
            this.velocityZ = vz;
            this.maxAge = 12;
            this.scale = 0.30F;
            this.setColor(0.93F, 0.97F, 1.0F);
            this.setSprite(sprites.getSprites().get(0));
            // (it is laid along its way as whoever looks at it sees that way)
            net.minecraft.client.render.Camera c = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera();
            org.joml.Vector3f way = new org.joml.Vector3f((float)vx, (float)vy, (float)vz).rotate(new org.joml.Quaternionf(c.getRotation()).conjugate());
            this.angle = this.prevAngle = (float)MathHelper.atan2(way.y, way.x);
        }

        @Override
        void goes() {
            this.velocityX *= 0.86;
            this.velocityY *= 0.86;
            this.velocityZ *= 0.86;
            float f = (float)this.age / this.maxAge;
            this.setSprite(this.sprites.getSprites().get(Math.min(this.sprites.getSprites().size() - 1, (int)(f * this.sprites.getSprites().size()))));
            this.scale = 0.30F + 0.22F * f;
            this.alpha = this.shown(0.06F, 0.6F) * 0.85F;
        }
    }

    /** Dust from under the bed, in one piece. */
    static final class Fluff extends QuietParticle {
        private final float spin, sway;

        Fluff(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.velocityX = vx + (this.random.nextDouble() - 0.5) * 0.03;
            this.velocityY = vy + this.random.nextDouble() * 0.02;
            this.velocityZ = vz + (this.random.nextDouble() - 0.5) * 0.03;
            this.maxAge = 34 + this.random.nextInt(26);
            this.scale = 0.05F + this.random.nextFloat() * 0.045F;
            this.spin = (this.random.nextFloat() - 0.5F) * 0.16F;
            this.sway = this.random.nextFloat() * 6.28F;
            this.setSprite(sprites);
            this.angle = this.prevAngle = this.random.nextFloat() * 6.28F;
        }

        @Override
        void goes() {
            this.velocityX = this.velocityX * 0.93 + MathHelper.cos(this.age * 0.2F + this.sway) * 0.0016;
            this.velocityY = this.velocityY * 0.92 - 0.0014;
            this.velocityZ = this.velocityZ * 0.93 + MathHelper.sin(this.age * 0.17F + this.sway) * 0.0016;
            this.angle += this.spin;
            this.alpha = this.shown(0.08F, 0.4F) * 0.9F;
        }
    }

    /** A scrap of paper, or a leaf from last year: it shows now its face and now its edge. */
    static final class Scrap extends QuietParticle {
        private final FabricSpriteProvider sprites;
        private final int kind;
        private final float turns;

        Scrap(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.sprites = sprites;
            this.velocityX = vx * 1.2 + (this.random.nextDouble() - 0.5) * 0.04;
            this.velocityY = vy + 0.015 + this.random.nextDouble() * 0.03;
            this.velocityZ = vz * 1.2 + (this.random.nextDouble() - 0.5) * 0.04;
            this.collidesWithWorld = true;
            this.setBoundingBoxSpacing(0.05F, 0.05F);
            this.maxAge = 40 + this.random.nextInt(34);
            this.scale = 0.07F + this.random.nextFloat() * 0.035F;
            this.kind = this.random.nextInt(2);
            this.turns = 0.24F + this.random.nextFloat() * 0.3F;
            this.setSprite(sprites.getSprites().get(this.kind * 3));
            this.angle = this.prevAngle = this.random.nextFloat() * 6.28F;
        }

        @Override
        void goes() {
            this.velocityX *= 0.95;
            this.velocityZ *= 0.95;
            this.velocityY = this.velocityY * 0.93 - 0.0036;
            if (!this.onGround) {
                this.angle += 0.09F;
                int k = (int)(this.age * this.turns) % 4;
                this.setSprite(this.sprites.getSprites().get(this.kind * 3 + (k == 3 ? 1 : k)));
            } else {
                this.velocityX = this.velocityZ = 0.0;
            }
            this.alpha = this.shown(0.04F, 0.25F);
        }
    }

    /** What lies flat on a wall, on a floor, or on a ceiling. */
    private abstract static class Flat extends QuietParticle {
        protected final Direction on;

        Flat(ClientWorld world, double x, double y, double z, double side) {
            super(world, x, y, z);
            this.on = Direction.byId((int)side);
        }

        @Override
        protected int getBrightness(float tint) {
            return 0xF000F0;
        }

        @Override
        public void buildGeometry(net.minecraft.client.render.VertexConsumer v, net.minecraft.client.render.Camera camera, float delta) {
            net.minecraft.util.math.Vec3d eye = camera.getPos();
            float x = (float)(MathHelper.lerp(delta, this.prevPosX, this.x) - eye.x), y = (float)(MathHelper.lerp(delta, this.prevPosY, this.y) - eye.y), z = (float)(MathHelper.lerp(delta, this.prevPosZ, this.z) - eye.z);
            org.joml.Quaternionf q = this.on.getRotationQuaternion().rotateX(-MathHelper.HALF_PI).rotateZ(MathHelper.lerp(delta, this.prevAngle, this.angle));
            float s = this.getSize(delta);
            int light = this.getBrightness(delta);
            float[][] at = {{-1.0F, -1.0F, this.getMaxU(), this.getMaxV()}, {-1.0F, 1.0F, this.getMaxU(), this.getMinV()}, {1.0F, 1.0F, this.getMinU(), this.getMinV()}, {1.0F, -1.0F, this.getMinU(), this.getMaxV()}};
            for (int pass = 0; pass < 2; pass++) {
                for (int k = 0; k < 4; k++) {
                    float[] c = at[pass == 0 ? k : 3 - k];
                    org.joml.Vector3f p = new org.joml.Vector3f(c[0], c[1], 0.0F).rotate(q).mul(s).add(x, y, z);
                    v.vertex(p.x, p.y, p.z).texture(c[2], c[3]).color(this.red, this.green, this.blue, this.alpha).light(light).next();
                }
            }
        }
    }

    /** A spot of light on a wall: a star, a moon, or a fish. It lies flat on whatever it falls on, and wanders. */
    static final class Spot extends Flat {
        private final float pace;

        Spot(ClientWorld world, double x, double y, double z, double side, double shade, double none, FabricSpriteProvider sprites) {
            super(world, x, y, z, side);
            this.maxAge = 70 + this.random.nextInt(50);
            this.scale = 0.12F + this.random.nextFloat() * 0.06F;
            this.pace = (this.random.nextFloat() - 0.5F) * 0.012F;
            this.setSprite(sprites.getSprites().get(Math.floorMod((int)shade, sprites.getSprites().size())));
            this.setColor(1.0F, 0.90F, 0.62F);
            this.angle = this.prevAngle = (this.random.nextFloat() - 0.5F) * 0.7F;
        }

        @Override
        void goes() {
            Direction way = this.on.getAxis().isVertical() ? Direction.EAST : this.on.rotateYClockwise();
            this.velocityX = way.getOffsetX() * this.pace;
            this.velocityZ = way.getOffsetZ() * this.pace;
            this.velocityY = this.on.getAxis().isVertical() ? 0.0 : Math.abs(this.pace) * 0.2;
            this.angle += this.pace * 1.5F;
            this.alpha = this.shown(0.25F, 0.35F) * 0.55F;
        }
    }

    /** What is as firm as a dream does not break: where it is struck, or something goes through it, a ring runs out over it as on still water. Its pixels are those of the wall it is on. */
    static final class Ring extends Flat {
        private final FabricSpriteProvider sprites;
        private final float strong;

        Ring(ClientWorld world, double x, double y, double z, double side, double strong, double none, FabricSpriteProvider sprites) {
            super(world, x, y, z, side);
            this.sprites = sprites;
            this.strong = strong <= 0.0 ? 1.0F : (float)strong;
            this.maxAge = 13;
            this.scale = 0.5F;
            this.angle = this.prevAngle = 0.0F;
            this.setPos(snap(x, 0) + this.on.getOffsetX() * 0.006, snap(y, 1) + this.on.getOffsetY() * 0.006, snap(z, 2) + this.on.getOffsetZ() * 0.006);
            this.prevPosX = this.x;
            this.prevPosY = this.y;
            this.prevPosZ = this.z;
            this.setSprite(sprites.getSprites().get(0));
            this.setColor(0.80F, 0.84F, 1.0F);
            this.alpha = 0.75F * this.strong;
        }

        private double snap(double v, int axis) {
            return axis == this.on.getAxis().ordinal() ? v : Math.floor(v * 16.0 + 0.5) / 16.0;
        }

        @Override
        void goes() {
            float f = (float)this.age / this.maxAge;
            this.setSprite(this.sprites.getSprites().get(Math.min(this.sprites.getSprites().size() - 1, (int)(f * this.sprites.getSprites().size()))));
            this.alpha = (1.0F - f * f) * 0.75F * this.strong;
        }
    }
}
