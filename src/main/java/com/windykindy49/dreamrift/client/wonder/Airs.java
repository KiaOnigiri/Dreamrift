package com.windykindy49.dreamrift.client.wonder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.DreamSky;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Wonders.Active;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import com.windykindy49.dreamrift.world.Build;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.CodEntity;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.entity.passive.SalmonEntity;
import net.minecraft.entity.passive.TropicalFishEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Those of the small wonders that are only seen and heard. Each has one thing in it that is not so, and keeps to it. */
final class Airs {
    private Airs() {
    }

    // ------------------------------------------------------------------------------------------------ fish swim through the air

    static final class Fish extends View {
        private static final int MANY = 30;
        private final List<FishEntity> shoal = new ArrayList<>();
        private final double[][] off = new double[MANY][];
        private final Vec3d[] was = new Vec3d[MANY], is = new Vec3d[MANY];
        private final double[] shy = new double[MANY];

        Fish(Active a) {
            super(a);
            for (int i = 0; i < MANY; i++) {
                this.off[i] = new double[]{this.chance.nextGaussian() * 1.7, this.chance.nextGaussian() * 1.0, this.chance.nextDouble() * 4.6, this.chance.nextDouble() * 6.28};
            }
        }

        /** The way the first of them swims: about the islands and between them, over them and under. */
        private Vec3d way(double t) {
            Vec3d h = this.heart();
            double u = t * 0.0035 + (this.a.seed & 255L) * 0.02, r = 21.0 + 8.0 * Math.sin(u * 2.3) + 4.0 * Math.sin(u * 5.1);
            return new Vec3d(h.x + Math.cos(u) * r, h.y + 5.0 + 4.5 * Math.sin(u * 3.1) + 1.5 * Math.sin(u * 7.3), h.z + Math.sin(u) * r);
        }

        private Vec3d place(int i, double t) {
            double lag = this.off[i][2] * 9.0;
            Vec3d at = this.way(t - lag), on = this.way(t - lag + 4.0).subtract(at).normalize();
            Vec3d right = new Vec3d(-on.z, 0.0, on.x);
            double sway = Math.sin(t * 0.05 + this.off[i][3]) * 0.4;
            return at.add(right.multiply(this.off[i][0] + sway)).add(0.0, this.off[i][1] + Math.cos(t * 0.04 + this.off[i][3]) * 0.3, 0.0);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            if (this.shoal.isEmpty()) {
                int kind = this.chance.nextInt(3);
                for (int i = 0; i < MANY; i++) {
                    FishEntity fish;
                    if (kind == 0 || i % 6 == 0) {
                        TropicalFishEntity f = new TropicalFishEntity(EntityType.TROPICAL_FISH, world) {
                            @Override
                            public boolean isTouchingWater() {
                                return true;
                            }
                        };
                        NbtCompound nbt = new NbtCompound();
                        f.writeCustomDataToNbt(nbt);
                        nbt.putInt("Variant", kind == 0 ? new Random(this.a.seed + i % 3).nextInt(2) | new Random(this.a.seed + i % 3).nextInt(6) << 8 | (i % 3 == 0 ? 1 : i % 3 == 1 ? 3 : 9) << 16 | (i % 3 == 0 ? 0 : 4) << 24
                            : this.chance.nextInt(2) | this.chance.nextInt(6) << 8 | this.chance.nextInt(16) << 16 | this.chance.nextInt(16) << 24);
                        f.readCustomDataFromNbt(nbt);
                        fish = f;
                    } else if (kind == 1) {
                        fish = new CodEntity(EntityType.COD, world) {
                            @Override
                            public boolean isTouchingWater() {
                                return true;
                            }
                        };
                    } else {
                        fish = new SalmonEntity(EntityType.SALMON, world) {
                            @Override
                            public boolean isTouchingWater() {
                                return true;
                            }
                        };
                    }
                    this.shoal.add(fish);
                }
            }
            double t = this.time();
            for (int i = 0; i < MANY; i++) {
                Vec3d next = this.place(i, t);
                // whoever comes among them drives them apart, and behind them they close again
                double near = next.distanceTo(player.getEyePos());
                this.shy[i] += ((near < 4.5 ? 1.0 - near / 4.5 : 0.0) - this.shy[i]) * 0.2;
                if (this.shy[i] > 0.01) {
                    next = next.add(next.subtract(player.getEyePos()).normalize().multiply(this.shy[i] * 4.0));
                }
                this.was[i] = this.is[i] == null ? next : this.is[i];
                this.is[i] = next;
                FishEntity f = this.shoal.get(i);
                f.age++;
                Vec3d go = this.is[i].subtract(this.was[i]);
                float yaw = go.horizontalLengthSquared() < 1.0E-6 ? f.getYaw() : (float)Math.toDegrees(Math.atan2(-go.x, go.z));
                f.prevYaw = f.getYaw();
                f.setYaw(f.prevYaw + MathHelper.clamp(MathHelper.wrapDegrees(yaw - f.prevYaw), -14.0F, 14.0F));
                f.prevBodyYaw = f.bodyYaw = f.getYaw();
                f.prevHeadYaw = f.headYaw = f.getYaw();
                f.setPosition(next);
            }
        }

        @Override
        void world(Pen pen) {
            if (this.is[0] == null) {
                return;
            }
            MatrixStack m = pen.matrices();
            for (int i = 0; i < MANY; i++) {
                Vec3d at = this.was[i].lerp(this.is[i], pen.delta());
                if (at.squaredDistanceTo(pen.eye()) > 80.0 * 80.0) {
                    continue;
                }
                Vec3d go = this.is[i].subtract(this.was[i]);
                float up = (float)Math.toDegrees(Math.atan2(go.y, Math.max(0.001, go.horizontalLength())));
                FishEntity f = this.shoal.get(i);
                pen.to(at);
                float size = 1.15F + (i % 5) * 0.12F;
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-f.getYaw()));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-MathHelper.clamp(up, -40.0F, 40.0F)));
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f.getYaw()));
                m.scale(size, size, size);
                CLIENT.getEntityRenderDispatcher().setRenderShadows(false);
                CLIENT.getEntityRenderDispatcher().render(f, 0.0, 0.0, 0.0, f.getYaw(), pen.delta(), m, pen.buffers(), Small.lit(Small.about(CLIENT.world, at), 8));
                CLIENT.getEntityRenderDispatcher().setRenderShadows(true);
                m.pop();
            }
        }

        @Override
        Vec3d where(float delta) {
            return this.is[MANY / 2];
        }

        @Override
        double reach() {
            return 60.0;
        }
    }

    // ------------------------------------------------------------------------------------------------ rain that goes home

    static final class RainUp extends View {
        /** The game's own rain, and how far about the eye it is drawn. */
        private static final Identifier RAIN = new Identifier("textures/environment/rain.png");
        private static final int R = 10;
        private Hum hum;

        RainUp(Active a) {
            super(a);
        }

        /** It comes and goes, as rain does: how hard it falls now. */
        private float falls(float delta) {
            return smooth(MathHelper.sin((this.time() + delta) * 0.004F + (this.a.seed & 7L)) * 1.4F + 0.7F);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            float falls = this.falls(0.0F);
            this.hum = Hum.keep(this.hum, ModSounds.WONDER_RAIN_UP, player.getEyePos().add(0.0, -1.0, 0.0), falls * 0.7F);
            // drops that let go of the ground
            int many = (int)(falls * 16.0F);
            for (int k = 0; k < many; k++) {
                double x = player.getX() + (world.random.nextDouble() - 0.5) * 18.0, z = player.getZ() + (world.random.nextDouble() - 0.5) * 18.0;
                BlockPos.Mutable p = new BlockPos.Mutable(MathHelper.floor(x), MathHelper.floor(player.getY()) + 6, MathHelper.floor(z));
                for (int d = 0; d < 14; d++, p.move(0, -1, 0)) {
                    if (!world.getBlockState(p).getCollisionShape(world, p).isEmpty()) {
                        world.addParticle(ModParticles.RISING_RAIN, x, p.getY() + world.getBlockState(p).getCollisionShape(world, p).getMax(net.minecraft.util.math.Direction.Axis.Y) + 0.02, z, 0.0, 0.10 + world.random.nextDouble() * 0.14, 0.0);
                        break;
                    }
                }
            }
        }

        @Override
        void light(Pen pen) {
            float falls = this.falls(pen.delta());
            ClientWorld world = CLIENT.world;
            if (falls < 0.02F || world == null) {
                return;
            }
            Vec3d eye = pen.eye();
            Matrix4f f = pen.matrices().peek().getPositionMatrix();
            int cx = MathHelper.floor(eye.x), cy = MathHelper.floor(eye.y), cz = MathHelper.floor(eye.z);
            long t = this.time() & 131071L;
            Light.cover(RAIN, b -> {
                for (int z = cz - R; z <= cz + R; z++) {
                    for (int x = cx - R; x <= cx + R; x++) {
                        double dx = x + 0.5 - eye.x, dz = z + 0.5 - eye.z, far = Math.sqrt(dx * dx + dz * dz);
                        if (far > R || far < 0.05) {
                            continue;
                        }
                        // from the ground it leaves, or out of the mist where there is none, to where the sight ends
                        int from = Math.max(cy - R, world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z)), to = cy + R;
                        if (from >= to) {
                            continue;
                        }
                        int own = x * x * 3121 + x * 45238971 ^ z * z * 418711 + z * 13761;
                        float pace = 2.2F + (own >> 5 & 15) / 15.0F, up = ((t + (own & 31) + pen.delta()) / 32.0F * pace) % 32.0F, a = (float)((1.0 - far * far / (R * R)) * 0.55 + 0.35) * falls;
                        float wx = (float)(-dz / far * 0.5), wz = (float)(dx / far * 0.5), low = (float)(from - eye.y), high = (float)(to - eye.y);
                        // (it thins out upwards: the sight does not end in a line)
                        b.vertex(f, (float)dx - wx, high, (float)dz - wz).texture(0.0F, from * 0.25F + up).color(0.92F, 0.94F, 1.0F, 0.0F).next();
                        b.vertex(f, (float)dx + wx, high, (float)dz + wz).texture(1.0F, from * 0.25F + up).color(0.92F, 0.94F, 1.0F, 0.0F).next();
                        b.vertex(f, (float)dx + wx, low, (float)dz + wz).texture(1.0F, to * 0.25F + up).color(0.92F, 0.94F, 1.0F, a).next();
                        b.vertex(f, (float)dx - wx, low, (float)dz - wz).texture(0.0F, to * 0.25F + up).color(0.92F, 0.94F, 1.0F, a).next();
                    }
                }
            });
        }

        @Override
        Vec3d where(float delta) {
            ClientPlayerEntity p = CLIENT.player;
            return p == null || MathHelper.sin(this.time() * 0.004F + (this.a.seed & 7L)) < 0.0F ? null : p.getEyePos().add(p.getRotationVec(1.0F).multiply(6.0));
        }

        @Override
        int gaze() {
            return 100;
        }

        @Override
        void close() {
            if (this.hum != null) {
                this.hum.end();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ fireflies that form a word, moths that form a thing; looked at again, it is another

    static final class Swarm extends View {
        private static final Identifier MOTH = Dreamrift.id("textures/misc/wonder_moth.png");
        private static final int MOST = 260;
        private final boolean moths;
        private final double[][] at = new double[MOST][3], was = new double[MOST][3], v = new double[MOST][3];
        private List<float[]> shape = List.of();
        private int turn = -1, unseen = 100, seen;
        private float yaw, turned, size = 0.17F;
        private Vec3d mid;

        Swarm(Active a, boolean moths) {
            super(a);
            this.moths = moths;
            this.mid = middle(a.at).add(0.0, 4.6, 0.0);
            for (int i = 0; i < MOST; i++) {
                for (int k = 0; k < 3; k++) {
                    this.at[i][k] = this.was[i][k] = (k == 0 ? this.mid.x : k == 1 ? this.mid.y : this.mid.z) + this.chance.nextGaussian() * 4.0;
                }
            }
        }

        private void next(ClientPlayerEntity player) {
            this.turn++;
            this.held = 0;
            if (this.moths) {
                this.shape = Letters.shape(this.turn + (int)(this.a.seed & 15L));
                this.size = 0.36F;
            } else {
                int n = this.turn % 7;
                String word = n == 0 ? player.getGameProfile().getName() : Text.translatable("wonder.dreamrift.word." + (1 + (n - 1 + (int)(this.a.seed & 7L)) % 8)).getString();
                this.shape = Letters.word(word);
                this.size = Math.min(0.27F, 13.0F / Math.max(20, word.length() * 6));
            }
            Vec3d to = player.getEyePos().subtract(this.mid);
            this.yaw = (float)Math.atan2(to.x, to.z);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            Vec3d to = this.mid.subtract(player.getEyePos());
            double far = to.length(), facing = far < 0.1 ? 1.0 : player.getRotationVec(1.0F).dotProduct(to) / far;
            boolean looked = facing > 0.80 && far < 34.0;
            this.seen = looked ? this.seen + 1 : 0;
            this.unseen = looked ? 0 : this.unseen + 1;
            if (looked && (this.shape.isEmpty() || this.seen == 1 && this.unseenBefore > 45)) {
                this.next(player);
                world.playSound(this.mid.x, this.mid.y, this.mid.z, this.moths ? ModSounds.WONDER_WINGS : ModSounds.WONDER_LETTERS, SoundCategory.AMBIENT, 1.4F, 1.0F, false);
            }
            if (!looked) {
                this.unseenBefore = this.unseen;
            } else if (this.seen > 1) {
                this.unseenBefore = 0;
            }
            // while nobody looks, or for long, they are only a cloud of small things
            boolean hold = this.unseen < 30 && !this.shape.isEmpty();
            this.held = hold ? this.held + 1 : 0;
            this.turned = this.yaw;
            if (hold) {
                Vec3d me = player.getEyePos().subtract(this.mid);
                float want = (float)Math.atan2(me.x, me.z), by = MathHelper.wrapDegrees((want - this.yaw) * 57.29578F) / 57.29578F;
                this.yaw += MathHelper.clamp(by * 0.06F, -0.05F, 0.05F);
            }
            double c = Math.cos(this.yaw), s = Math.sin(this.yaw), t = this.time();
            for (int i = 0; i < MOST; i++) {
                double[] p = this.at[i], w = this.was[i], u = this.v[i];
                System.arraycopy(p, 0, w, 0, 3);
                double tx, ty, tz, pull;
                if (hold && i < this.shape.size()) {
                    float[] q = this.shape.get(i);
                    tx = this.mid.x + q[0] * this.size * c;
                    ty = this.mid.y + q[1] * this.size + Math.sin(t * 0.08 + i * 1.7) * 0.02;
                    tz = this.mid.z - q[0] * this.size * s;
                    // (loosely at first, then each keeps its place)
                    pull = 0.020 + 0.055 * smooth(this.held / 50.0F);
                } else {
                    double r = 2.4 + (i * 37 % 19) * 0.16, g = t * (0.012 + (i % 7) * 0.002) * (i % 2 == 0 ? 1 : -1) + i * 2.4;
                    tx = this.mid.x + Math.cos(g) * r;
                    ty = this.mid.y + Math.sin(g * 1.7 + i) * 1.5;
                    tz = this.mid.z + Math.sin(g) * r;
                    pull = 0.006;
                }
                double damp = hold && i < this.shape.size() ? 0.80 - 0.18 * smooth(this.held / 50.0F) : 0.90, stray = hold && i < this.shape.size() ? 0.012 - 0.008 * smooth(this.held / 50.0F) : 0.012;
                u[0] = u[0] * damp + (tx - p[0]) * pull + (this.chance.nextDouble() - 0.5) * stray;
                u[1] = u[1] * damp + (ty - p[1]) * pull + (this.chance.nextDouble() - 0.5) * stray;
                u[2] = u[2] * damp + (tz - p[2]) * pull + (this.chance.nextDouble() - 0.5) * stray;
                p[0] += u[0];
                p[1] += u[1];
                p[2] += u[2];
            }
        }

        private int unseenBefore = 100, held;

        private int many() {
            return this.moths ? Math.max(90, Math.min(MOST, this.shape.size() + 10)) : Math.max(70, Math.min(MOST, this.shape.size() + 16));
        }

        @Override
        void light(Pen pen) {
            Vec3d e = pen.eye();
            if (this.mid.squaredDistanceTo(e) > 70.0 * 70.0) {
                return;
            }
            Matrix4f f = pen.matrices().peek().getPositionMatrix();
            float t = this.time() + pen.delta();
            int many = this.many();
            if (!this.moths) {
                Light.glow(Light.GLINT, b -> {
                    for (int i = 0; i < many; i++) {
                        double x = MathHelper.lerp(pen.delta(), this.was[i][0], this.at[i][0]) - e.x, y = MathHelper.lerp(pen.delta(), this.was[i][1], this.at[i][1]) - e.y, z = MathHelper.lerp(pen.delta(), this.was[i][2], this.at[i][2]) - e.z;
                        float blink = 0.72F + 0.28F * MathHelper.sin(t * 0.17F + i * 2.3F);
                        Light.facing(b, f, new Vec3d(x, y, z), this.size * 1.05 * (0.8 + 0.2 * blink), 0.96F, 0.90F, 0.46F, blink);
                    }
                });
                return;
            }
            float near = smooth((this.held + (this.held > 0 ? pen.delta() : 0.0F) - 14.0F) / 40.0F), turn = MathHelper.lerp(pen.delta(), this.turned, this.yaw);
            Light.cover(MOTH, b -> {
                for (int i = 0; i < many; i++) {
                    double x = MathHelper.lerp(pen.delta(), this.was[i][0], this.at[i][0]) - e.x, y = MathHelper.lerp(pen.delta(), this.was[i][1], this.at[i][1]) - e.y, z = MathHelper.lerp(pen.delta(), this.was[i][2], this.at[i][2]) - e.z;
                    // two wings that beat, about a body that turns slowly
                    boolean of = i < this.shape.size();
                    float set = of ? near : 0.0F;
                    double g = i * 1.9 + Math.sin(t * 0.03 + i) * 0.7, beat = 0.25 + 0.85 * Math.abs(Math.sin(t * (0.55 - 0.30 * set) + i * 1.3)), w = 0.21 + 0.03 * set, h = 0.17 + 0.05 * set;
                    // those that are part of a shape sit in the air as on a wall, their backs to the eye; the others fly level, each its own way
                    double la = MathHelper.lerp(set, -Math.sin(g), 0.0), lb = set, lc = MathHelper.lerp(set, Math.cos(g), 0.0), ll = Math.sqrt(la * la + lb * lb + lc * lc);
                    la /= ll;
                    lb /= ll;
                    lc /= ll;
                    double c = MathHelper.lerp(set, Math.cos(g), Math.cos(turn)), s = MathHelper.lerp(set, Math.sin(g), -Math.sin(turn)), cl = Math.max(0.2, Math.hypot(c, s));
                    c /= cl;
                    s /= cl;
                    // (which way the wings lift: away from what they sit on)
                    double nx = set * Math.sin(turn), ny = 1.0 - set, nz = set * Math.cos(turn), lift = MathHelper.lerp(set, 1.0F, 0.55F);
                    for (int side = -1; side <= 1; side += 2) {
                        double out = side * w * Math.cos(beat * lift), high = w * Math.sin(beat * lift), ox = c * out + nx * high, oy = ny * high, oz = s * out + nz * high, lx = la * h, ly = lb * h, lz = lc * h;
                        corner(b, f, x + lx, y + ly, z + lz, 0.0F, 0.0F);
                        corner(b, f, x - lx, y - ly, z - lz, 0.0F, 1.0F);
                        corner(b, f, x + ox - lx, y + oy - ly, z + oz - lz, 1.0F, 1.0F);
                        corner(b, f, x + ox + lx, y + oy + ly, z + oz + lz, 1.0F, 0.0F);
                    }
                }
            });
        }

        private static void corner(BufferBuilder b, Matrix4f f, double x, double y, double z, float u, float v) {
            b.vertex(f, (float)x, (float)y, (float)z).texture(u, v).color(1.0F, 1.0F, 1.0F, 1.0F).next();
        }

        @Override
        Vec3d where(float delta) {
            return this.mid;
        }

        @Override
        double reach() {
            return 34.0;
        }

        @Override
        int gaze() {
            return 50;
        }

        @Override
        float width() {
            return 14.0F;
        }
    }

    // ------------------------------------------------------------------------------------------------ flowers come up where one has walked

    static final class Petals extends View {
        private static final Block[] FLOWERS = {Blocks.POPPY, Blocks.DANDELION, Blocks.BLUE_ORCHID, Blocks.ALLIUM, Blocks.AZURE_BLUET, Blocks.RED_TULIP, Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP, Blocks.PINK_TULIP, Blocks.OXEYE_DAISY,
            Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY};
        private static final int LIVES = 620;

        private record Flower(Vec3d at, BlockState state, float turn, float size, int born) {
        }

        private final Deque<Flower> flowers = new ArrayDeque<>();
        private Vec3d last;
        private int foot;

        Petals(Active a) {
            super(a);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            while (!this.flowers.isEmpty() && (this.age - this.flowers.peekFirst().born > LIVES || this.flowers.size() > 260)) {
                this.flowers.pollFirst();
            }
            Vec3d now = player.getPos();
            if (this.last == null) {
                this.last = now;
            }
            // they come up under one who walks; under one who runs there is no time for them
            if (player.isOnGround() && !player.isSprinting() && now.squaredDistanceTo(this.last) > 0.62) {
                float r = player.bodyYaw * 0.017453292F, side = (this.foot++ % 2 == 0 ? 1 : -1) * 0.17F;
                Vec3d at = this.last.add(MathHelper.cos(r) * side, 0.0, MathHelper.sin(r) * side);
                this.last = now;
                BlockPos under = BlockPos.ofFloored(at.x, at.y - 0.05, at.z);
                if (world.getBlockState(under).isSolidBlock(world, under)) {
                    this.flowers.addLast(new Flower(new Vec3d(at.x, Math.floor(at.y + 0.01), at.z), FLOWERS[this.chance.nextInt(FLOWERS.length)].getDefaultState(), this.chance.nextFloat() * 90.0F, 0.5F + this.chance.nextFloat() * 0.35F, this.age));
                    world.playSound(at.x, at.y, at.z, ModSounds.WONDER_BLOOM, SoundCategory.AMBIENT, 0.5F, 0.9F + this.chance.nextFloat() * 0.25F, false);
                }
            } else if (now.squaredDistanceTo(this.last) > 0.62) {
                this.last = now;
            }
        }

        @Override
        void world(Pen pen) {
            MatrixStack m = pen.matrices();
            for (Flower f : this.flowers) {
                float t = this.age - f.born + pen.delta(), up = Math.min(1.0F, t / 16.0F), size = f.size * (up < 1.0F ? 1.0F + 0.25F * MathHelper.sin(up * 3.1416F) : 1.0F) * smooth(up * 1.2F) * (1.0F - smooth((t - LIVES + 60.0F) / 60.0F));
                if (size < 0.02F || f.at.squaredDistanceTo(pen.eye()) > 40.0 * 40.0) {
                    continue;
                }
                pen.to(f.at);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f.turn));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin((this.time() + pen.delta()) * 0.06F + f.turn) * 3.0F));
                m.scale(size, size, size);
                m.translate(-0.5F, 0.0F, -0.5F);
                CLIENT.getBlockRenderManager().renderBlockAsEntity(f.state, m, pen.buffers(), Small.lit(Small.about(CLIENT.world, f.at.add(0.0, 0.3, 0.0)), 7), OverlayTexture.DEFAULT_UV);
                m.pop();
            }
        }

        @Override
        Vec3d where(float delta) {
            return this.flowers.size() < 4 ? null : this.flowers.stream().skip(this.flowers.size() / 2).findFirst().map(f -> f.at).orElse(null);
        }

        @Override
        float width() {
            return 24.0F;
        }

        @Override
        int gaze() {
            return 14;
        }

        @Override
        double reach() {
            return 14.0;
        }
    }

    // ------------------------------------------------------------------------------------------------ the ground runs in rings from where one treads, as water does

    static final class Ripple extends View {
        private static final float R = 8.5F;

        private record Wave(double x, double z, int born, float strong) {
        }

        private record Cell(BlockPos pos, BlockState state) {
        }

        private final Deque<Wave> waves = new ArrayDeque<>();
        private final List<Cell> cells = new ArrayList<>();
        private BlockPos about;
        private Vec3d last;
        private boolean grounded = true;
        private double fell;
        private int seen;

        Ripple(Active a) {
            super(a);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            while (!this.waves.isEmpty() && this.age - this.waves.peekFirst().born > 64) {
                this.waves.pollFirst();
            }
            Vec3d now = player.getPos();
            if (this.last == null) {
                this.last = now;
            }
            boolean ground = player.isOnGround();
            if (!ground) {
                this.fell = Math.max(this.fell, -player.getVelocity().y);
            }
            float strong = 0.0F;
            if (ground && !this.grounded) {
                strong = (float)MathHelper.clamp(0.20 + this.fell * 0.6, 0.24, 0.55);
                this.fell = 0.0;
            } else if (ground && now.squaredDistanceTo(this.last) > 2.4) {
                strong = 0.12F;
            }
            this.grounded = ground;
            if (strong > 0.0F) {
                this.last = now;
                this.waves.addLast(new Wave(now.x, now.z, this.age, strong));
                this.seen++;
                if (this.waves.size() > 9) {
                    this.waves.pollFirst();
                }
                world.playSound(now.x, now.y, now.z, ModSounds.WONDER_RIPPLE, SoundCategory.AMBIENT, strong > 0.1F ? 1.0F : 0.4F, 0.9F + this.chance.nextFloat() * 0.2F, false);
            }
            BlockPos at = player.getBlockPos();
            if (this.about == null || this.age % 10 == 0 || at.getSquaredDistance(this.about) > 2.0) {
                this.about = at;
                this.cells.clear();
                int r = 11;
                BlockPos.Mutable p = new BlockPos.Mutable();
                for (int dz = -r; dz <= r; dz++) {
                    for (int dx = -r; dx <= r; dx++) {
                        for (int dy = 2; dy >= -4; dy--) {
                            p.set(at.getX() + dx, at.getY() + dy, at.getZ() + dz);
                            BlockState s = world.getBlockState(p);
                            if (s.isOpaqueFullCube(world, p) && s.getRenderType() == BlockRenderType.MODEL) {
                                if (!world.getBlockState(p.up()).isOpaqueFullCube(world, p.up())) {
                                    this.cells.add(new Cell(p.toImmutable(), s));
                                }
                                break;
                            }
                        }
                    }
                }
            }
        }

        private float height(double x, double z, float delta) {
            float h = 0.0F;
            for (Wave w : this.waves) {
                float t = this.age - w.born + delta, far = (float)Math.hypot(x - w.x, z - w.z), front = t * 0.17F, d = far - front;
                if (d < 0.6F && far < R) {
                    h += w.strong * MathHelper.sin(d * 2.1F) * (float)Math.exp(d * 0.42F) * (1.0F - far / R) * (1.0F - t / 64.0F) * smooth(-(d - 0.6F));
                }
            }
            return h;
        }

        @Override
        void world(Pen pen) {
            if (this.waves.isEmpty() || CLIENT.world == null) {
                return;
            }
            MatrixStack m = pen.matrices();
            net.minecraft.util.math.random.Random random = net.minecraft.util.math.random.Random.create();
            for (Cell c : this.cells) {
                float h = this.height(c.pos.getX() + 0.5, c.pos.getZ() + 0.5, pen.delta());
                if (h < 0.012F) {
                    continue;
                }
                pen.to(c.pos.getX(), c.pos.getY() + Math.min(h, 0.6F), c.pos.getZ());
                CLIENT.getBlockRenderManager().getModelRenderer().render(CLIENT.world, CLIENT.getBlockRenderManager().getModel(c.state), c.state, c.pos.up(), m, pen.buffers().getBuffer(RenderLayers.getMovingBlockLayer(c.state)), false, random,
                    c.state.getRenderingSeed(c.pos), OverlayTexture.DEFAULT_UV);
                m.pop();
            }
        }

        @Override
        Vec3d where(float delta) {
            ClientPlayerEntity p = CLIENT.player;
            return p == null || this.waves.isEmpty() || this.seen < 3 ? null : p.getEyePos().add(p.getRotationVec(1.0F));
        }

        @Override
        int gaze() {
            return 25;
        }
    }

    // ------------------------------------------------------------------------------------------------ feathers fall; the one that is looked at stops

    static final class Feathers extends View {
        private static final Identifier FEATHER = Dreamrift.id("textures/misc/wonder_feather.png");
        private static final int MANY = 96;
        private final double[][] at = new double[MANY][], was = new double[MANY][];
        private final float[] stopped = new float[MANY];
        private int held;

        Feathers(Active a) {
            super(a);
        }

        private double[] fresh(ClientPlayerEntity p, boolean anywhere) {
            return new double[]{p.getX() + (this.chance.nextDouble() - 0.5) * 32.0, p.getY() + (anywhere ? this.chance.nextDouble() * 22.0 - 6.0 : 13.0 + this.chance.nextDouble() * 4.0), p.getZ() + (this.chance.nextDouble() - 0.5) * 32.0,
                this.chance.nextDouble() * 6.28};
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            Vec3d eye = player.getEyePos(), look = player.getRotationVec(1.0F);
            boolean any = false;
            for (int i = 0; i < MANY; i++) {
                if (this.at[i] == null) {
                    this.at[i] = this.fresh(player, true);
                    this.was[i] = this.at[i].clone();
                }
                double[] p = this.at[i];
                this.was[i] = p.clone();
                double dx = p[0] - eye.x, dy = p[1] - eye.y, dz = p[2] - eye.z, l = Math.sqrt(dx * dx + dy * dy + dz * dz);
                boolean seen = l < 16.0 && (dx * look.x + dy * look.y + dz * look.z) / Math.max(0.01, l) > 0.965;
                any |= seen;
                this.stopped[i] = MathHelper.clamp(this.stopped[i] + (seen ? 0.16F : -0.03F), 0.0F, 1.0F);
                double go = 1.0 - smooth(this.stopped[i]), t = this.time() * 0.055 + p[3];
                p[0] += Math.cos(t) * 0.045 * go;
                p[2] += Math.sin(t * 0.83) * 0.045 * go;
                p[1] -= (0.028 + 0.018 * Math.cos(t * 2.0)) * go;
                BlockPos in = BlockPos.ofFloored(p[0], p[1], p[2]);
                if (l > 26.0 || p[1] < player.getY() - 11.0 || world.getBlockState(in).isOpaqueFullCube(world, in)) {
                    this.at[i] = this.fresh(player, false);
                    this.was[i] = this.at[i].clone();
                    this.stopped[i] = 0.0F;
                }
            }
            this.held = any ? this.held + 1 : 0;
        }

        @Override
        void world(Pen pen) {
            Vec3d e = pen.eye();
            Matrix4f f = pen.matrices().peek().getPositionMatrix();
            Matrix3f n = pen.matrices().peek().getNormalMatrix();
            VertexConsumer buf = pen.buffers().getBuffer(RenderLayer.getEntityCutoutNoCull(FEATHER));
            for (int i = 0; i < MANY; i++) {
                if (this.at[i] == null) {
                    continue;
                }
                double x = MathHelper.lerp(pen.delta(), this.was[i][0], this.at[i][0]), y = MathHelper.lerp(pen.delta(), this.was[i][1], this.at[i][1]), z = MathHelper.lerp(pen.delta(), this.was[i][2], this.at[i][2]);
                double t = this.time() * 0.055 + this.at[i][3] + pen.delta() * 0.055, lean = Math.cos(t * 2.0) * 0.55 * (1.0 - this.stopped[i]) + 0.35, g = this.at[i][3] * 3.0 + t * 0.25 * (1.0 - this.stopped[i]);
                // its quill along one axis, its breadth along another; it lies on the air
                double ax = Math.cos(g) * Math.cos(lean), ay = Math.sin(lean), az = Math.sin(g) * Math.cos(lean), bx = -Math.sin(g), bz = Math.cos(g), s = 0.27;
                int light = Small.lit(Small.about(CLIENT.world, new Vec3d(x, y, z)), 8);
                double cx = x - e.x, cy = y - e.y, cz = z - e.z;
                put(buf, f, n, cx + (ax - bx) * s, cy + ay * s, cz + (az - bz) * s, 0.0F, 0.0F, light);
                put(buf, f, n, cx + (-ax - bx) * s, cy - ay * s, cz + (-az - bz) * s, 0.0F, 1.0F, light);
                put(buf, f, n, cx + (-ax + bx) * s, cy - ay * s, cz + (-az + bz) * s, 1.0F, 1.0F, light);
                put(buf, f, n, cx + (ax + bx) * s, cy + ay * s, cz + (az + bz) * s, 1.0F, 0.0F, light);
            }
        }

        @Override
        Vec3d where(float delta) {
            ClientPlayerEntity p = CLIENT.player;
            return p == null || this.held < 5 ? null : p.getEyePos().add(p.getRotationVec(1.0F));
        }

        @Override
        int gaze() {
            return 24;
        }
    }

    static void put(VertexConsumer buf, Matrix4f f, Matrix3f n, double x, double y, double z, float u, float v, int light) {
        buf.vertex(f, (float)x, (float)y, (float)z).color(1.0F, 1.0F, 1.0F, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
    }

    // ------------------------------------------------------------------------------------------------ lanterns of paper that rise for as long as one looks up

    static final class Lanterns extends View {
        private static final Identifier PAPER = Dreamrift.id("textures/misc/wonder_lantern.png");
        private static final int MANY = 96;
        private final double[][] at = new double[MANY][];
        private double up, was;
        private float lift, liftWas;

        Lanterns(Active a) {
            super(a);
            for (int i = 0; i < MANY; i++) {
                double t = this.chance.nextDouble() * 6.28, r = 11.0 + Math.sqrt(this.chance.nextDouble()) * 50.0;
                this.at[i] = new double[]{Math.cos(t) * r, this.chance.nextDouble() * 88.0, Math.sin(t) * r, this.chance.nextDouble() * 6.28, 0.95 + this.chance.nextDouble() * 0.85};
            }
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            this.was = this.up;
            this.liftWas = this.lift;
            boolean looks = player.getPitch() < -14.0F;
            float before = this.lift;
            this.lift = MathHelper.clamp(this.lift + (looks ? 0.03F : -0.05F), 0.0F, 1.0F);
            if (before < 0.3F && this.lift >= 0.3F) {
                Hum.once(ModSounds.WONDER_LANTERN, player.getEyePos(), player.getEyePos().add(0.0, 5.0, 0.0), 0.7F, 1.0F);
            }
            this.up += smooth(this.lift) * 0.085;
        }

        @Override
        void world(Pen pen) {
            Vec3d h = this.heart();
            double up = MathHelper.lerp(pen.delta(), this.was, this.up), t = this.time() + pen.delta();
            MatrixStack m = pen.matrices();
            List<Vec3d> lights = new ArrayList<>();
            for (double[] l : this.at) {
                double y = (l[1] + up) % 88.0;
                Vec3d p = new Vec3d(h.x + l[0] + Math.sin(t * 0.012 + l[3]) * 0.9, DreamWorld.FALL_BELOW + 8.0 + y, h.z + l[2] + Math.cos(t * 0.010 + l[3]) * 0.9);
                float fade = smooth((float)(y / 6.0)) * (1.0F - smooth((float)((y - 78.0) / 9.0))), size = (float)l[4] * fade;
                if (size < 0.02F) {
                    continue;
                }
                pen.to(p);
                m.multiply(RotationAxis.POSITIVE_Y.rotation((float)(l[3] + t * 0.004)));
                m.multiply(RotationAxis.POSITIVE_Z.rotation((float)Math.sin(t * 0.03 + l[3]) * 0.07F));
                m.scale(size, size, size);
                box(m, pen.buffers().getBuffer(RenderLayer.getEntityCutoutNoCull(PAPER)));
                m.pop();
                lights.add(p.subtract(pen.eye()).add(0.0, 0.05, 0.0));
            }
            pen.buffers().draw();
            Light.glow(Light.HALO, b -> {
                for (int i = 0; i < lights.size(); i++) {
                    float flicker = 0.85F + 0.15F * MathHelper.sin((float)t * 0.23F + i * 1.7F);
                    Light.facing(b, m.peek().getPositionMatrix(), lights.get(i), 1.5 * flicker, 1.0F, 0.58F, 0.24F, 0.42F);
                }
            });
        }

        /** Ten points wide and fourteen tall; a little narrower at its foot. */
        private static void box(MatrixStack m, VertexConsumer buf) {
            Matrix4f f = m.peek().getPositionMatrix();
            Matrix3f n = m.peek().getNormalMatrix();
            float a = 5.0F / 16.0F, c = 4.0F / 16.0F, h = 7.0F / 16.0F;
            float[][] side = {{-1, 1, 1, 1}, {1, 1, 1, -1}, {1, -1, -1, -1}, {-1, -1, -1, 1}};
            for (int s = 0; s < 4; s++) {
                float u0 = s * 10.0F / 48.0F, u1 = (s + 1) * 10.0F / 48.0F, v0 = 10.0F / 32.0F, v1 = 24.0F / 32.0F;
                float[] q = side[s];
                put(buf, f, n, q[0] * a, h, q[1] * a, u0, v0, Giants.FULL);
                put(buf, f, n, q[0] * c, -h, q[1] * c, u0, v1, Giants.FULL);
                put(buf, f, n, q[2] * c, -h, q[3] * c, u1, v1, Giants.FULL);
                put(buf, f, n, q[2] * a, h, q[3] * a, u1, v0, Giants.FULL);
            }
            for (int k = 0; k < 2; k++) {
                float y = k == 0 ? h : -h + 0.02F, w = k == 0 ? a : c, u0 = (10 + k * 10) / 48.0F, u1 = (20 + k * 10) / 48.0F, v1 = 10.0F / 32.0F;
                put(buf, f, n, -w, y, -w, u0, 0.0F, Giants.FULL);
                put(buf, f, n, -w, y, w, u0, v1, Giants.FULL);
                put(buf, f, n, w, y, w, u1, v1, Giants.FULL);
                put(buf, f, n, w, y, -w, u1, 0.0F, Giants.FULL);
            }
        }

        @Override
        Vec3d where(float delta) {
            ClientPlayerEntity p = CLIENT.player;
            return p == null || this.lift < 0.8F ? null : p.getEyePos().add(p.getRotationVec(1.0F));
        }

        @Override
        int gaze() {
            return 40;
        }
    }

    // ------------------------------------------------------------------------------------------------ birds folded out of the pages of a book

    static final class Birds extends View {
        private static final Identifier PAPER = Dreamrift.id("textures/misc/wonder_paper.png");
        private static final int MANY = 13;

        private static final class Bird {
            Vec3d at, was, go = Vec3d.ZERO, perch;
            float yaw, yawWas, sits, sitsWas, beat;
        }

        private final List<Bird> birds = new ArrayList<>();
        private Vec3d last;
        private int still;
        private boolean settled;

        Birds(Active a) {
            super(a);
        }

        private Vec3d perch(ClientWorld world, ClientPlayerEntity player) {
            for (int k = 0; k < 24; k++) {
                double t = this.chance.nextDouble() * 6.28, r = 1.7 + this.chance.nextDouble() * 3.4;
                BlockPos p = BlockPos.ofFloored(player.getX() + Math.cos(t) * r, player.getY() + 2.0, player.getZ() + Math.sin(t) * r);
                for (int d = 0; d < 6; d++, p = p.down()) {
                    double top = world.getBlockState(p).getCollisionShape(world, p).isEmpty() ? 0.0 : world.getBlockState(p).getCollisionShape(world, p).getMax(net.minecraft.util.math.Direction.Axis.Y);
                    if (top > 0.0) {
                        if (world.getBlockState(p.up()).getCollisionShape(world, p.up()).isEmpty()) {
                            return new Vec3d(player.getX() + Math.cos(t) * r, p.getY() + top, player.getZ() + Math.sin(t) * r);
                        }
                        break;
                    }
                }
            }
            return null;
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            Vec3d now = player.getPos(), h = this.heart();
            if (this.birds.isEmpty()) {
                for (int i = 0; i < MANY; i++) {
                    Bird b = new Bird();
                    b.at = b.was = now.add(this.chance.nextGaussian() * 9.0, 9.0 + this.chance.nextDouble() * 5.0, this.chance.nextGaussian() * 9.0);
                    b.beat = this.chance.nextFloat() * 6.28F;
                    this.birds.add(b);
                }
            }
            boolean moved = this.last != null && now.squaredDistanceTo(this.last) > 0.0009;
            this.last = now;
            this.still = moved ? 0 : this.still + 1;
            boolean settle = this.still > 60;
            if (moved && this.settled) {
                // all of them up at once
                world.playSound(now.x, now.y + 1.0, now.z, ModSounds.WONDER_WINGS, SoundCategory.AMBIENT, 1.0F, 1.0F, false);
            }
            this.settled = false;
            for (int i = 0; i < MANY; i++) {
                Bird b = this.birds.get(i);
                b.was = b.at;
                b.yawWas = b.yaw;
                b.sitsWas = b.sits;
                double t = this.time() * 0.021 + i * 0.483;
                Vec3d want;
                if (settle && this.still > 60 + i * 9) {
                    if (b.perch == null) {
                        b.perch = this.perch(world, player);
                    }
                    want = b.perch == null ? now.add(Math.cos(t) * 6.0, 4.0, Math.sin(t) * 6.0) : b.perch;
                } else {
                    b.perch = null;
                    // about whoever is here, not too near; and never far from the dream
                    want = now.lerp(h, 0.12).add(Math.cos(t) * (8.5 + i % 3 * 1.5), 5.0 + Math.sin(t * 1.7 + i) * 1.8 + i % 4 * 0.5, Math.sin(t) * (8.5 + i % 3 * 1.5));
                }
                Vec3d to = want.subtract(b.at);
                double far = to.length();
                boolean down = b.perch != null && far < 0.12;
                if (down) {
                    b.at = b.perch;
                    b.go = Vec3d.ZERO;
                    this.settled = true;
                } else {
                    Vec3d pull = to.multiply(Math.min(1.0, (b.perch != null ? 0.16 : 0.24) / Math.max(0.001, far)));
                    b.go = b.go.multiply(b.perch != null ? 0.72 : 0.86).add(pull.multiply(b.perch != null ? 0.28 : 0.14));
                    b.at = b.at.add(b.go);
                    if (b.go.horizontalLengthSquared() > 1.0E-4) {
                        float yaw = (float)Math.toDegrees(Math.atan2(-b.go.x, b.go.z));
                        b.yaw += MathHelper.clamp(MathHelper.wrapDegrees(yaw - b.yaw), -12.0F, 12.0F);
                    }
                }
                b.sits = MathHelper.clamp(b.sits + (down ? 0.15F : -0.25F), 0.0F, 1.0F);
                b.beat += b.go.y > -0.01 ? 0.62F : 0.22F;
            }
        }

        @Override
        void world(Pen pen) {
            MatrixStack m = pen.matrices();
            for (int i = 0; i < this.birds.size(); i++) {
                Bird b = this.birds.get(i);
                Vec3d at = b.was.lerp(b.at, pen.delta());
                float sits = MathHelper.lerp(pen.delta(), b.sitsWas, b.sits);
                pen.to(at.add(0.0, 0.02, 0.0));
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MathHelper.lerpAngleDegrees(pen.delta(), b.yawWas, b.yaw)));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees((1.0F - sits) * MathHelper.clamp((float)-b.go.y * 160.0F, -30.0F, 30.0F)));
                float size = 0.42F + i % 4 * 0.05F, wing = MathHelper.lerp(sits, MathHelper.sin(b.beat + pen.delta() * 0.5F) * 0.75F + 0.15F, 1.25F);
                m.scale(size, size, size);
                crane(m, pen.buffers().getBuffer(RenderLayer.getEntityCutoutNoCull(PAPER)), wing, Small.lit(Small.about(CLIENT.world, at), 9));
                m.pop();
            }
        }

        /** A crane: a folded body, two wings, a neck with a bent head, a tail. It looks along +z. */
        private static void crane(MatrixStack m, VertexConsumer buf, float wing, int light) {
            Matrix4f f = m.peek().getPositionMatrix();
            Matrix3f n = m.peek().getNormalMatrix();
            float s = MathHelper.sin(wing), c = MathHelper.cos(wing);
            for (int side = -1; side <= 1; side += 2) {
                float x = side;
                // the body, two slopes to a ridge
                three(buf, f, n, 0.0F, 0.34F, -0.30F, 0.0F, 0.34F, 0.30F, x * 0.20F, 0.06F, 0.0F, side * 0.7F, 0.7F, 0.0F, light, 0.94F);
                three(buf, f, n, 0.0F, 0.0F, -0.34F, 0.0F, 0.0F, 0.34F, x * 0.20F, 0.06F, 0.0F, side * 0.8F, -0.5F, 0.0F, light, 0.80F);
                // the wing: broad at its root, a point at its end, with the fold across it
                float w1 = 0.52F, w2 = 1.02F, y = 0.24F;
                four(buf, f, n, 0.0F, y, 0.27F, 0.0F, y, -0.27F, x * w1 * c, y + w1 * s, -0.22F, x * w1 * c, y + w1 * s, 0.20F, -side * s, c, light, 1.0F);
                three(buf, f, n, x * w1 * c, y + w1 * s, 0.20F, x * w1 * c, y + w1 * s, -0.22F, x * w2 * MathHelper.cos(wing * 0.55F), y + w1 * s + (w2 - w1) * MathHelper.sin(wing * 0.55F), -0.10F, -side * s, c, 0.0F, light, 0.92F);
                // the neck and the tail
                three(buf, f, n, 0.0F, 0.08F, 0.26F, x * 0.07F, 0.22F, 0.20F, 0.0F, 0.74F, 0.62F, side, 0.2F, 0.3F, light, 0.90F);
                three(buf, f, n, 0.0F, 0.08F, -0.26F, x * 0.07F, 0.22F, -0.20F, 0.0F, 0.66F, -0.72F, side, 0.2F, -0.3F, light, 0.86F);
                // the head, bent down
                three(buf, f, n, 0.0F, 0.74F, 0.62F, x * 0.05F, 0.66F, 0.58F, 0.0F, 0.58F, 0.84F, side, 0.4F, 0.4F, light, 1.0F);
            }
        }

        private static void three(VertexConsumer b, Matrix4f f, Matrix3f n, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float nx, float ny, float nz, int light, float shade) {
            one(b, f, n, ax, ay, az, 0.0F, 0.0F, nx, ny, nz, light, shade);
            one(b, f, n, bx, by, bz, 1.0F, 0.0F, nx, ny, nz, light, shade);
            one(b, f, n, cx, cy, cz, 0.5F, 1.0F, nx, ny, nz, light, shade);
            one(b, f, n, cx, cy, cz, 0.5F, 1.0F, nx, ny, nz, light, shade);
        }

        private static void four(VertexConsumer b, Matrix4f f, Matrix3f n, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float nx, float ny, int light, float shade) {
            one(b, f, n, ax, ay, az, 0.0F, 0.0F, nx, ny, 0.0F, light, shade);
            one(b, f, n, bx, by, bz, 1.0F, 0.0F, nx, ny, 0.0F, light, shade);
            one(b, f, n, cx, cy, cz, 1.0F, 1.0F, nx, ny, 0.0F, light, shade);
            one(b, f, n, dx, dy, dz, 0.0F, 1.0F, nx, ny, 0.0F, light, shade);
        }

        private static void one(VertexConsumer b, Matrix4f f, Matrix3f n, float x, float y, float z, float u, float v, float nx, float ny, float nz, int light, float shade) {
            b.vertex(f, x, y, z).color(shade, shade, shade, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, nz).next();
        }

        @Override
        Vec3d where(float delta) {
            return this.birds.isEmpty() ? null : this.birds.get(MANY / 2).at;
        }

        @Override
        double reach() {
            return 30.0;
        }

        @Override
        float width() {
            return 20.0F;
        }
    }

    // ------------------------------------------------------------------------------------------------ on another shore one stands and does what one does

    static final class Shore extends View {
        private final Miniature islet;
        private PlayerEntityModel<AbstractClientPlayerEntity> model;
        /** How far one has stepped aside from where one is met. */
        private Vec3d anchor;
        private int still, waves = -1;
        /** From where one has jumped, and how high over it one is. */
        private double ground, lift;

        Shore(Active a) {
            super(a);
            Build.Sketch s = new Build.Sketch();
            for (int z = -5; z <= 5; z++) {
                for (int x = -5; x <= 5; x++) {
                    double far = Math.sqrt(x * x + z * z);
                    if (far <= 4.7) {
                        int deep = 1 + (int)Math.round((4.7 - far) * 0.9);
                        for (int k = 1; k <= deep + 1; k++) {
                            s.set(x, -k, z, k == 1 ? Blocks.GRASS_BLOCK.getDefaultState() : k == deep + 1 && far > 3.0 ? ModBlocks.CLOUD_WOOL.getDefaultState() : ModBlocks.DREAMSTONE.getDefaultState());
                        }
                        if (far > 2.9 && this.chance.nextInt(4) == 0) {
                            s.set(x, 0, z, this.chance.nextInt(3) == 0 ? ModBlocks.SLEEP_GRASS : Blocks.GRASS);
                        }
                    }
                }
            }
            s.set(3, 0, -2, Blocks.OAK_FENCE).set(3, 1, -2, Blocks.LANTERN);
            this.islet = Miniature.of(s);
        }

        private Vec3d at() {
            return middle(this.a.at);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            Vec3d now = player.getPos();
            if (this.anchor == null) {
                this.anchor = now;
            }
            if (player.isOnGround()) {
                this.ground = now.y;
            }
            this.lift = MathHelper.clamp(now.y - this.ground, 0.0, 1.4);
            Vec3d off = now.subtract(this.anchor).multiply(1.0, 0.0, 1.0);
            if (off.length() > 2.6) {
                this.anchor = now.subtract(off.normalize().multiply(2.6));
            }
            Vec3d look = player.getRotationVec(1.0F), to = this.at().add(0.0, 1.4, 0.0).subtract(player.getEyePos()).normalize();
            boolean quiet = player.getVelocity().horizontalLengthSquared() < 1.0E-4 && !player.handSwinging && look.dotProduct(to) > 0.96;
            this.still = quiet ? this.still + 1 : 0;
            // it is always the first to wave
            if (this.still == 90) {
                this.waves = 0;
            }
            if (this.waves >= 0 && ++this.waves > 64) {
                this.waves = -1;
                this.still = -200;
            }
        }

        @Override
        void world(Pen pen) {
            ClientPlayerEntity player = CLIENT.player;
            if (player == null || this.anchor == null) {
                return;
            }
            MatrixStack m = pen.matrices();
            Vec3d at = this.at();
            pen.to(at);
            m.translate(-0.5F, 0.0F, -0.5F);
            this.islet.draw(m, pen.projection());
            m.pop();
            if (this.model == null) {
                this.model = Giants.figure(player);
            }
            float d = pen.delta();
            Vec3d off = player.getLerpedPos(d).subtract(this.anchor);
            float yaw = MathHelper.lerpAngleDegrees(d, player.prevBodyYaw, player.bodyYaw), head = MathHelper.lerpAngleDegrees(d, player.prevHeadYaw, player.headYaw);
            PlayerEntityModel<AbstractClientPlayerEntity> p = this.model;
            p.handSwingProgress = player.getHandSwingProgress(d);
            p.riding = player.hasVehicle();
            p.sneaking = player.isInSneakingPose();
            p.animateModel(player, player.limbAnimator.getPos(d), Math.min(1.0F, player.limbAnimator.getSpeed(d)), d);
            p.setAngles(player, player.limbAnimator.getPos(d), Math.min(1.0F, player.limbAnimator.getSpeed(d)), player.age + d, MathHelper.wrapDegrees(head - yaw), player.getPitch(d));
            if (this.waves >= 0) {
                float t = this.waves + d, up = smooth(t / 12.0F) * (1.0F - smooth((t - 52.0F) / 12.0F));
                p.rightArm.setAngles(MathHelper.lerp(up, p.rightArm.pitch, -2.85F), 0.0F, MathHelper.lerp(up, p.rightArm.roll, 0.25F + 0.35F * MathHelper.sin(t * 0.42F)));
                p.rightSleeve.copyTransform(p.rightArm);
            }
            // half a turn about: it stands over against whoever looks, and steps to the same side as in a mirror
            Vec3d to = at.subtract(player.getLerpedPos(d));
            double l = Math.max(0.01, to.horizontalLength()), ux = to.x / l, uz = to.z / l, along = off.x * ux + off.z * uz, side = -off.x * uz + off.z * ux;
            Vec3d feet = at.add(-ux * along - uz * side, p.sneaking ? -0.125 : this.lift, -uz * along + ux * side);
            float line = (float)Math.toDegrees(Math.atan2(-ux, uz)), turned = 2.0F * line + 180.0F - yaw;
            m.push();
            Small.stand(pen, feet, turned, p, player.getSkinTexture(), Small.lit(Small.about(CLIENT.world, at), 12), 1.0F, 1.0F, 1.0F, 1.0F);
            m.pop();
        }

        @Override
        void light(Pen pen) {
            Vec3d at = this.at().add(3.0, 1.4, -2.0).subtract(pen.eye());
            Light.glow(Light.GLINT, b -> Light.facing(b, pen.matrices().peek().getPositionMatrix(), at, 2.6, 1.0F, 0.70F, 0.36F, 0.7F));
        }

        @Override
        Vec3d where(float delta) {
            return this.at().add(0.0, 1.4, 0.0);
        }

        @Override
        float width() {
            return 7.0F;
        }

        @Override
        int gaze() {
            return 50;
        }

        @Override
        void close() {
            this.islet.close();
        }
    }

    // ------------------------------------------------------------------------------------------------ one's shadow is late

    static final class Shadow extends View {
        /** By how many ticks. */
        private static final int LATE = 26;

        private record Pose(Vec3d at, float yaw, float head, float pitch, float limb, float speed, float swing, boolean sneaking, double ground, int age) {
        }

        private final Deque<Pose> poses = new ArrayDeque<>();
        private PlayerEntityModel<AbstractClientPlayerEntity> model;

        Shadow(Active a) {
            super(a);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            BlockPos.Mutable p = new BlockPos.Mutable();
            double ground = Double.NaN;
            for (int d = 0; d < 7; d++) {
                p.set(player.getBlockX(), MathHelper.floor(player.getY() - 0.01) - d, player.getBlockZ());
                if (!world.getBlockState(p).getCollisionShape(world, p).isEmpty()) {
                    ground = p.getY() + world.getBlockState(p).getCollisionShape(world, p).getMax(net.minecraft.util.math.Direction.Axis.Y);
                    break;
                }
            }
            this.poses.addLast(new Pose(player.getPos(), player.bodyYaw, player.headYaw, player.getPitch(), player.limbAnimator.getPos(), Math.min(1.0F, player.limbAnimator.getSpeed()), player.handSwingProgress, player.isInSneakingPose(), ground, player.age));
            while (this.poses.size() > LATE + 1) {
                this.poses.pollFirst();
            }
        }

        @Override
        void light(Pen pen) {
            ClientPlayerEntity player = CLIENT.player;
            if (this.poses.size() < LATE + 1 || player == null) {
                return;
            }
            java.util.Iterator<Pose> it = this.poses.iterator();
            Pose a = it.next(), b = it.next();
            if (Double.isNaN(b.ground) || b.at.squaredDistanceTo(pen.eye()) > 40.0 * 40.0) {
                return;
            }
            if (this.model == null) {
                this.model = Giants.figure(player);
            }
            float d = pen.delta();
            PlayerEntityModel<AbstractClientPlayerEntity> p = this.model;
            Giants.straight(p);
            float yaw = MathHelper.lerpAngleDegrees(d, a.yaw, b.yaw), limb = MathHelper.lerp(d, a.limb, b.limb), speed = MathHelper.lerp(d, a.speed, b.speed);
            p.head.setAngles(b.pitch * 0.017453292F, MathHelper.wrapDegrees(b.head - b.yaw) * 0.017453292F, 0.0F);
            p.rightLeg.pitch = MathHelper.cos(limb * 0.6662F) * 1.4F * speed;
            p.leftLeg.pitch = MathHelper.cos(limb * 0.6662F + 3.1416F) * 1.4F * speed;
            p.rightArm.pitch = MathHelper.cos(limb * 0.6662F + 3.1416F) * speed - (b.swing > 0.0F ? MathHelper.sin(b.swing * 3.1416F) * 1.3F : 0.0F);
            p.leftArm.pitch = MathHelper.cos(limb * 0.6662F) * speed;
            p.body.pitch = b.sneaking ? 0.5F : 0.0F;
            Vec3d at = a.at.lerp(b.at, d), moon = DreamSky.moonAt();
            // it falls away from the moon; however low that hangs, no longer than so
            double ly = Math.max(0.42, moon.y), sx = -moon.x / ly, sz = -moon.z / ly;
            MatrixStack m = pen.matrices();
            pen.to(at.x, b.ground + 0.03, at.z);
            m.multiplyPositionMatrix(new Matrix4f(1.0F, 0.0F, 0.0F, 0.0F, (float)sx, 0.0F, (float)sz, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F));
            m.translate(0.0, at.y - b.ground, 0.0);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
            m.scale(-0.9375F, -0.9375F, 0.9375F);
            m.translate(0.0F, -1.501F, 0.0F);
            // each part a hair farther from the eye than the one before it, so that where two lie over one another it is no darker
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(513);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            ModelPart[] parts = {p.body, p.head, p.rightArm, p.leftArm, p.rightLeg, p.leftLeg};
            // (flat as they are, half of the sides of each look down: those that are left cover it once and no more)
            BufferBuilder buf = Tessellator.getInstance().getBuffer();
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            for (int i = 0; i < parts.length; i++) {
                parts[i].render(m, new Dark(buf, 1.0F + 0.0006F * i), Giants.FULL, OverlayTexture.DEFAULT_UV, 0.05F, 0.02F, 0.10F, 0.46F);
            }
            BufferBuilder.BuiltBuffer built = buf.endNullable();
            if (built != null) {
                BufferRenderer.drawWithGlobalProgram(built);
            }
            m.pop();
            RenderSystem.depthFunc(515);
            RenderSystem.disableBlend();
        }

        /** Takes the corners of a figure for a shadow: only where they are, a little drawn away from the eye, and all of one colour. */
        private static final class Dark implements VertexConsumer {
            private final BufferBuilder to;
            private final float away;

            Dark(BufferBuilder to, float away) {
                this.to = to;
                this.away = away;
            }

            @Override
            public void vertex(float x, float y, float z, float r, float g, float b, float a, float u, float v, int overlay, int light, float nx, float ny, float nz) {
                this.to.vertex(x * this.away, y * this.away, z * this.away).color(r, g, b, a).next();
            }

            @Override
            public VertexConsumer vertex(double x, double y, double z) {
                return this;
            }

            @Override
            public VertexConsumer color(int r, int g, int b, int a) {
                return this;
            }

            @Override
            public VertexConsumer texture(float u, float v) {
                return this;
            }

            @Override
            public VertexConsumer overlay(int u, int v) {
                return this;
            }

            @Override
            public VertexConsumer light(int u, int v) {
                return this;
            }

            @Override
            public VertexConsumer normal(float x, float y, float z) {
                return this;
            }

            @Override
            public void next() {
            }

            @Override
            public void fixedColor(int r, int g, int b, int a) {
            }

            @Override
            public void unfixColor() {
            }
        }

        @Override
        Vec3d where(float delta) {
            Pose p = this.poses.peekFirst();
            if (p == null || Double.isNaN(p.ground)) {
                return null;
            }
            Vec3d moon = DreamSky.moonAt();
            double ly = Math.max(0.42, moon.y);
            return new Vec3d(p.at.x - moon.x / ly, p.ground, p.at.z - moon.z / ly);
        }

        @Override
        float width() {
            return 22.0F;
        }

        @Override
        int gaze() {
            return 40;
        }
    }

    // ------------------------------------------------------------------------------------------------ the day dawns, and thinks better of it

    static final class Dawn extends View {
        private static final int ROUND = 5200, TAKES = 1050;

        Dawn(Active a) {
            super(a);
        }

        private float light(float delta) {
            float t = (float)Math.floorMod(this.time() - 700L, (long)ROUND) + delta;
            return t > TAKES ? 0.0F : smooth(t / 420.0F) * (1.0F - smooth((t - 700.0F) / 350.0F));
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            DreamSky.dawn(this.light(0.0F), this.light(1.0F));
            if (Math.floorMod(this.time() - 700L, (long)ROUND) == 210L) {
                Vec3d m = DreamSky.moonAt();
                Hum.once(ModSounds.WONDER_DAWN, player.getEyePos(), player.getEyePos().add(-m.x * 60.0, 6.0, 0.0), 1.0F, 1.0F);
            }
        }

        @Override
        Vec3d where(float delta) {
            ClientPlayerEntity p = CLIENT.player;
            return p == null || this.light(delta) < 0.5F ? null : p.getEyePos().add(p.getRotationVec(1.0F));
        }

        @Override
        int gaze() {
            return 60;
        }

        @Override
        void close() {
            DreamSky.dawn(0.0F, 0.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ one's breath can be seen, and for a moment it is something

    static final class Breath extends View {
        private static final Identifier PICTURE = Dreamrift.id("textures/misc/wonder_breath.png");
        private static final int LIVES = 100;

        private record Puff(Vec3d from, Vec3d go, int born, int what) {
        }

        private final Deque<Puff> puffs = new ArrayDeque<>();
        private int next = 40;

        Breath(Active a) {
            super(a);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            while (!this.puffs.isEmpty() && this.age - this.puffs.peekFirst().born > LIVES) {
                this.puffs.pollFirst();
            }
            if (--this.next <= 0) {
                this.next = 84 + this.chance.nextInt(30);
                Vec3d look = player.getRotationVec(1.0F);
                this.puffs.addLast(new Puff(player.getEyePos().add(look.multiply(0.55)).add(0.0, -0.18, 0.0), look.multiply(0.034).add(0.0, 0.006, 0.0), this.age, 1 + this.chance.nextInt(5)));
                player.playSound(ModSounds.WONDER_BREATH, SoundCategory.AMBIENT, 0.6F, 0.95F + this.chance.nextFloat() * 0.1F);
            }
        }

        @Override
        void light(Pen pen) {
            Matrix4f f = pen.matrices().peek().getPositionMatrix();
            Light.cover(PICTURE, b -> {
                for (Puff p : this.puffs) {
                    float t = this.age - p.born + pen.delta(), u = t / LIVES, slow = (float)(1.0 - Math.exp(-t * 0.035)) / 0.035F;
                    Vec3d at = p.from.add(p.go.multiply(slow)).subtract(pen.eye());
                    float what = smooth((t - 22.0F) / 14.0F) * (1.0F - smooth((t - 66.0F) / 16.0F)), cloud = smooth(t / 8.0F) * (1.0F - what) * (1.0F - smooth((t - 74.0F) / 24.0F));
                    double half = 0.10 + 0.34 * (1.0 - Math.exp(-t * 0.05));
                    draw(b, f, at, half, 0, cloud * 0.75F);
                    draw(b, f, at, half, p.what, what * 0.9F);
                }
            });
        }

        private static void draw(BufferBuilder b, Matrix4f f, Vec3d at, double half, int n, float a) {
            if (a < 0.01F) {
                return;
            }
            double l = Math.max(0.01, Math.hypot(at.x, at.z)), rx = -at.z / l * half, rz = at.x / l * half;
            float u0 = n / 6.0F, u1 = (n + 1) / 6.0F;
            b.vertex(f, (float)(at.x - rx), (float)(at.y + half), (float)(at.z - rz)).texture(u0, 0.0F).color(1.0F, 1.0F, 1.0F, a).next();
            b.vertex(f, (float)(at.x - rx), (float)(at.y - half), (float)(at.z - rz)).texture(u0, 1.0F).color(1.0F, 1.0F, 1.0F, a).next();
            b.vertex(f, (float)(at.x + rx), (float)(at.y - half), (float)(at.z + rz)).texture(u1, 1.0F).color(1.0F, 1.0F, 1.0F, a).next();
            b.vertex(f, (float)(at.x + rx), (float)(at.y + half), (float)(at.z + rz)).texture(u1, 0.0F).color(1.0F, 1.0F, 1.0F, a).next();
        }

        @Override
        Vec3d where(float delta) {
            for (Puff p : this.puffs) {
                float t = this.age - p.born;
                if (t > 34 && t < 70) {
                    return p.from.add(p.go.multiply(20.0));
                }
            }
            return null;
        }

        @Override
        float width() {
            return 18.0F;
        }

        @Override
        int gaze() {
            return 24;
        }
    }
}
