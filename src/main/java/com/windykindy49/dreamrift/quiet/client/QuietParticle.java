package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.QuietThings;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * What hangs in the air of such a night: the letters over a sleeper, the dark that stands up from the ground, moonlight, feathers, drops. All of it is drawn as the game draws its own: a few whole pixels, and none of them half
 * there. What comes out of nothing opens from a pixel or two, and goes back to them before it is gone.
 */
abstract class QuietParticle extends SpriteBillboardParticle {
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
        return ParticleTextureSheet.PARTICLE_SHEET_OPAQUE;
    }

    /** How far it is through its life. */
    protected float far() {
        return (float)this.age / this.maxAge;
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

    /** A letter that goes up over a sleeper: large, slow and warm over a deep sleep, small and pale over a light one. Of a snorer they come in jerks. */
    static final class Letter extends QuietParticle {
        private final float sway, side, size, jerk;

        Letter(ClientWorld world, double x, double y, double z, double deep, double jerk, double none, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            float d = MathHelper.clamp((float)deep, 0.0F, 1.0F);
            boolean large = d > 0.55F;
            this.jerk = (float)jerk;
            this.sway = this.random.nextFloat() * 6.28F;
            this.side = this.random.nextBoolean() ? 1.0F : -1.0F;
            this.size = large ? 0.19F : 0.15F;
            this.maxAge = (int)MathHelper.lerp(d, 28.0F, 66.0F);
            this.velocityY = MathHelper.lerp(d, 0.030F, 0.019F);
            // (cold and pale over a light sleep, like lamplight over a deep one)
            this.setColor(MathHelper.lerp(d, 0.66F, 1.0F), MathHelper.lerp(d, 0.74F, 0.90F), MathHelper.lerp(d, 0.98F, 0.62F));
            this.setSprite(sprites.getSprites().get(large ? this.random.nextInt(2) : 2 + this.random.nextInt(2)));
            this.scale = this.size * 0.25F;
        }

        @Override
        void goes() {
            float t = this.age * 0.075F + this.sway;
            this.velocityX = MathHelper.sin(t) * 0.0075 + this.side * 0.0035 + (this.jerk > 0.0F ? MathHelper.sin(this.age * 0.9F) * 0.006 : 0.0);
            this.velocityZ = MathHelper.cos(t * 0.8F) * 0.005;
            this.velocityY *= 0.995;
            // (it is up at once, as a note is; and at the end it is small again)
            this.scale = this.size * MathHelper.clamp(Math.min(this.age / 4.0F, (this.maxAge - this.age) / 5.0F), 0.25F, 1.0F);
        }

        @Override
        protected int getBrightness(float tint) {
            return 0xF000F0;
        }
    }

    /** The dark: it stands up from the ground in clots, and comes apart. What light there is does not fall on it. */
    static final class Mist extends QuietParticle {
        private final FabricSpriteProvider sprites;
        private final int kind;

        Mist(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.sprites = sprites;
            this.velocityX = vx;
            this.velocityY = vy;
            this.velocityZ = vz;
            this.maxAge = 26 + this.random.nextInt(24);
            this.scale = 0.25F + this.random.nextInt(3) * 0.0625F;
            this.kind = this.random.nextInt(2);
            this.look();
        }

        private void look() {
            float f = this.far();
            this.setSprite(this.sprites.getSprites().get(f < 0.05F ? 4 : f < 0.12F ? 3 : f < 0.55F ? this.kind : f < 0.72F ? 2 : f < 0.88F ? 3 : 4));
        }

        @Override
        void goes() {
            this.velocityX *= 0.97;
            this.velocityZ *= 0.97;
            this.velocityY *= 0.985;
            this.look();
        }

        /** (Whoever stands in it has it about them, and not one clot of it over both eyes.) */
        @Override
        public void buildGeometry(VertexConsumer out, Camera camera, float delta) {
            double d = camera.getPos().distanceTo(new Vec3d(this.x, this.y, this.z));
            if (d > 0.8) {
                float whole = this.scale;
                this.scale = whole * (float)MathHelper.clamp((d - 0.4) / 1.8, 0.25, 1.0);
                super.buildGeometry(out, camera, delta);
                this.scale = whole;
            }
        }

        @Override
        protected int getBrightness(float tint) {
            return 0xF000F0;
        }
    }

    /** A crumb of moonlight: a spark that opens and winks, or a crescent. */
    static final class Moon extends QuietParticle {
        private final FabricSpriteProvider sprites;
        private final int twinkle;
        private final boolean crescent;

        Moon(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.sprites = sprites;
            this.velocityX = vx + (this.random.nextDouble() - 0.5) * 0.02;
            this.velocityY = vy + 0.012;
            this.velocityZ = vz + (this.random.nextDouble() - 0.5) * 0.02;
            this.maxAge = 22 + this.random.nextInt(22);
            this.scale = 0.11F + this.random.nextFloat() * 0.04F;
            this.twinkle = this.random.nextInt(12);
            this.crescent = this.random.nextInt(4) == 0;
            this.look();
        }

        private void look() {
            float f = this.far();
            int k = f < 0.12F ? 3 - (int)(f / 0.04F) : f > 0.64F ? Math.min(3, 1 + (int)((f - 0.64F) / 0.12F)) : !this.crescent && (this.age + this.twinkle) / 6 % 2 == 0 ? 1 : 0;
            this.setSprite(this.sprites.getSprites().get(this.crescent && k < 2 ? 4 + k : k));
        }

        @Override
        void goes() {
            this.velocityX *= 0.95;
            this.velocityY = this.velocityY * 0.95 - 0.0008;
            this.velocityZ *= 0.95;
            this.look();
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
            this.scale = 0.10F + this.random.nextFloat() * 0.04F;
            this.way = this.random.nextFloat() * 6.28F;
            this.wide = 0.018F + this.random.nextFloat() * 0.014F;
            this.setBoundingBoxSpacing(0.06F, 0.06F);
            this.setSprite(sprites);
            this.angle = this.prevAngle = this.random.nextFloat() * 6.28F;
        }

        /** One of his: they are longer than a pillow has. */
        static Feather large(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            Feather f = new Feather(world, x, y, z, vx, vy, vz, sprites);
            f.scale *= 1.8F;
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
            this.scale = 0.12F + this.random.nextFloat() * 0.04F;
            this.setBoundingBoxSpacing(0.04F, 0.04F);
            this.setSprite(sprites);
        }

        @Override
        void goes() {
            this.velocityY -= 0.034;
            this.velocityX *= 0.97;
            this.velocityZ *= 0.97;
            if (this.onGround) {
                this.markDead();
            }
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
            this.scale = 0.40F;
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
            this.setSprite(this.sprites.getSprites().get(Math.min(this.sprites.getSprites().size() - 1, (int)(this.far() * this.sprites.getSprites().size()))));
        }
    }

    /** Dust from under the bed, in one piece. */
    static final class Fluff extends QuietParticle {
        private final FabricSpriteProvider sprites;
        private final float sway;

        Fluff(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, FabricSpriteProvider sprites) {
            super(world, x, y, z);
            this.sprites = sprites;
            this.velocityX = vx + (this.random.nextDouble() - 0.5) * 0.03;
            this.velocityY = vy + this.random.nextDouble() * 0.02;
            this.velocityZ = vz + (this.random.nextDouble() - 0.5) * 0.03;
            this.maxAge = 30 + this.random.nextInt(24);
            this.scale = 0.11F + this.random.nextFloat() * 0.04F;
            this.sway = this.random.nextFloat() * 6.28F;
            this.setSprite(sprites.getSprites().get(this.random.nextInt(3)));
        }

        @Override
        void goes() {
            this.velocityX = this.velocityX * 0.93 + MathHelper.cos(this.age * 0.2F + this.sway) * 0.0016;
            this.velocityY = this.velocityY * 0.92 - 0.0014;
            this.velocityZ = this.velocityZ * 0.93 + MathHelper.sin(this.age * 0.17F + this.sway) * 0.0016;
            if (this.far() > 0.82F) {
                this.setSprite(this.sprites.getSprites().get(3));
            }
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
            this.scale = 0.11F + this.random.nextFloat() * 0.03F;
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
        }
    }

    /** What lies flat on a wall, on a floor, or on a ceiling. It is only light, or less than that: one sees through it, and its pixels are as large as those of the wall. */
    private abstract static class Flat extends QuietParticle {
        protected final Direction on;

        Flat(ClientWorld world, double x, double y, double z, double side) {
            super(world, x, y, z);
            this.on = Direction.byId((int)side);
        }

        @Override
        public ParticleTextureSheet getType() {
            return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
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
            this.scale = 0.25F;
            this.pace = (this.random.nextFloat() - 0.5F) * 0.012F;
            this.setSprite(sprites.getSprites().get(Math.floorMod((int)shade, sprites.getSprites().size())));
            this.setColor(1.0F, 0.90F, 0.62F);
            this.alpha = 0.18F;
        }

        @Override
        void goes() {
            Direction way = this.on.getAxis().isVertical() ? Direction.EAST : this.on.rotateYClockwise();
            this.velocityX = way.getOffsetX() * this.pace;
            this.velocityZ = way.getOffsetZ() * this.pace;
            this.velocityY = this.on.getAxis().isVertical() ? 0.0 : Math.abs(this.pace) * 0.2;
            // (dim, then as light as it gets, and dim again)
            this.alpha = this.age < 8 || this.age > this.maxAge - 8 ? 0.18F : 0.38F;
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
            this.alpha = 0.70F * this.strong;
        }

        private double snap(double v, int axis) {
            return axis == this.on.getAxis().ordinal() ? v : Math.floor(v * 16.0 + 0.5) / 16.0;
        }

        @Override
        void goes() {
            int n = this.sprites.getSprites().size(), k = Math.min(n - 1, (int)(this.far() * n));
            this.setSprite(this.sprites.getSprites().get(k));
            this.alpha = (k < 2 ? 0.70F : k < n - 1 ? 0.45F : 0.22F) * this.strong;
        }
    }
}
