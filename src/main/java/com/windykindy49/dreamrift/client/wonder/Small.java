package com.windykindy49.dreamrift.client.wonder;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Wonders.Active;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Those of the small wonders that the server has built something for: what of them is not blocks. */
final class Small {
    private Small() {
    }

    static View make(Active a) {
        return switch (a.wonder) {
            case SMALL_HOUSE -> new Table(a);
            case GREAT_TABLE -> new Steam(a);
            case AIR_WALK -> new Way(a);
            case LIGHT_COLUMN -> new Column(a);
            case BED_FIELD -> new Beds(a);
            case PARLOUR -> new Parlour(a);
            case MUSIC_FAR -> new Music(a);
            case RED_THREAD -> new Thread(a);
            case BACK_TURNED -> new Sitter(a);
            case CROWD -> new Crowd(a);
            case STAR_FELL -> new Star(a);
            case SNOW_TREE -> new Snow(a);
            case WATER_BALL -> new Ball(a);
            case FISH_AIR -> new Airs.Fish(a);
            case RAIN_UP -> new Airs.RainUp(a);
            case WORDS -> new Airs.Swarm(a, false);
            case MOTH_SHAPE -> new Airs.Swarm(a, true);
            case PETALS -> new Airs.Petals(a);
            case RIPPLE -> new Airs.Ripple(a);
            case FEATHERS -> new Airs.Feathers(a);
            case LANTERNS -> new Airs.Lanterns(a);
            case PAPER_BIRDS -> new Airs.Birds(a);
            case WAVE_SELF -> new Airs.Shore(a);
            case LATE_SHADOW -> new Airs.Shadow(a);
            case DAWN_TWICE -> new Airs.Dawn(a);
            case BREATH -> new Airs.Breath(a);
            default -> null;
        };
    }

    static int about(ClientWorld world, Vec3d at) {
        return WorldRenderer.getLightmapCoordinates(world, BlockPos.ofFloored(at));
    }

    /** At least so much light, of fifteen, as lets a thing be made out in the dark of a dream. */
    static int lit(int light, int least) {
        return LightmapTextureManager.pack(Math.max(LightmapTextureManager.getBlockLightCoordinates(light), least), LightmapTextureManager.getSkyLightCoordinates(light));
    }

    // ------------------------------------------------------------------------------------------------ this very dream, on a table; and it is on somebody's table itself

    static final class Table extends View {
        /** The small one is so many times smaller. */
        private static final float K = 18.0F;
        private Miniature now, next;
        private float in, before;

        Table(Active a) {
            super(a);
        }

        /** Where on the table the middle of the dream is. */
        private Vec3d at() {
            return middle(this.a.at).add(0.0, 1.08, 0.0);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            if (this.next == null && this.age > 10 && (this.now == null || this.age % 600 == 0)) {
                this.next = Miniature.of(world, BlockPos.ofFloored(this.heart()), 27, 9, 13);
            }
            if (this.next != null) {
                this.next.more();
                if (this.next.ready()) {
                    if (this.now != null) {
                        this.now.close();
                    }
                    this.now = this.next;
                    this.next = null;
                }
            }
            this.before = this.in;
            boolean near = player.squaredDistanceTo(this.at()) < 3.4 * 3.4;
            this.in = MathHelper.clamp(this.in + (near ? 0.03F : -0.05F), 0.0F, 1.0F);
        }

        @Override
        void world(Pen pen) {
            ClientPlayerEntity player = CLIENT.player;
            if (this.now == null || player == null) {
                return;
            }
            MatrixStack m = pen.matrices();
            Vec3d at = this.at(), h = this.heart(), p = player.getLerpedPos(pen.delta());
            float bob = MathHelper.sin((this.time() + pen.delta()) * 0.03F) * 0.012F;
            pen.to(at.add(0.0, bob, 0.0));
            // in the small one there is a table, and on it a smaller one
            for (int deep = 0; deep < 2; deep++) {
                m.scale(1.0F / K, 1.0F / K, 1.0F / K);
                m.push();
                m.translate(-0.5F, 0.0F, -0.5F);
                this.now.draw(m, pen.projection());
                m.pop();
                if (p.subtract(h).horizontalLengthSquared() < 30.0 * 30.0) {
                    WonderClient.show(player, p.x - h.x, p.y - h.y, p.z - h.z, pen, 1.0F);
                }
                m.translate(at.x - h.x, at.y - h.y, at.z - h.z);
            }
            m.pop();
            // and whoever bends over it is bent over by themselves
            float in = smooth(MathHelper.lerp(pen.delta(), this.before, this.in));
            if (in > 0.01F) {
                // where one stands by the table, there the great one stands by the dream; but never so near that one is within them
                double gx = h.x + (p.x - at.x) * K, gz = h.z + (p.z - at.z) * K, dx = gx - p.x, dz = gz - p.z, far = Math.hypot(dx, dz);
                if (far < 34.0) {
                    double hx = h.x - p.x, hz = h.z - p.z, l = Math.max(0.01, Math.hypot(hx, hz)), k = smooth((float)((far - 10.0) / 24.0));
                    dx = MathHelper.lerp(k, hx / l, dx / Math.max(0.01, far));
                    dz = MathHelper.lerp(k, hz / l, dz / Math.max(0.01, far));
                    l = Math.max(0.01, Math.hypot(dx, dz));
                    gx = p.x + dx / l * 34.0;
                    gz = p.z + dz / l * 34.0;
                }
                pen.to(gx, h.y + (p.y - at.y) * K - (1.0F - in) * 46.0F, gz);
                m.scale(K, K, K);
                WonderClient.show(player, 0.0, 0.0, 0.0, pen, 1.0F);
                m.pop();
            }
        }

        @Override
        Vec3d where(float delta) {
            return this.at();
        }

        @Override
        double reach() {
            return 4.0;
        }

        @Override
        void close() {
            if (this.now != null) {
                this.now.close();
            }
            if (this.next != null) {
                this.next.close();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ steam over the cup of somebody very large

    static final class Steam extends View {
        Steam(Active a) {
            super(a);
        }

        @Override
        void light(Pen pen) {
            Vec3d cup = middle(this.a.at).add(-3.0, 1.0, -1.0).subtract(pen.eye());
            float t = this.time() + pen.delta();
            Light.cover(Light.HALO, b -> {
                for (int k = 0; k < 11; k++) {
                    float s = (t * 0.0045F + k / 11.0F) % 1.0F;
                    double turn = t * 0.012 + k * 2.4;
                    Light.facing(b, pen.matrices().peek().getPositionMatrix(), cup.add(Math.cos(turn) * (0.4 + s * 1.2), s * 7.5, Math.sin(turn) * (0.4 + s * 1.2)), 0.7 + s * 1.8, 0.95F, 0.94F, 1.0F,
                        0.34F * MathHelper.sin(s * 3.1416F));
                }
            });
        }

        @Override
        Vec3d where(float delta) {
            return middle(this.a.at);
        }

        @Override
        double reach() {
            return 26.0;
        }
    }

    // ------------------------------------------------------------------------------------------------ the way through the air: just so much of it can be seen as to make one try

    static final class Way extends View {
        Way(Active a) {
            super(a);
        }

        @Override
        void light(Pen pen) {
            Vec3d from = middle(this.a.at), to = middle(BlockPos.fromLong(this.a.data.getLong("b"))), e = pen.eye();
            double len = to.subtract(from).horizontalLength();
            float t = this.time() + pen.delta();
            ClientPlayerEntity p = CLIENT.player;
            Vec3d feet = p == null ? e : p.getLerpedPos(pen.delta());
            Light.glow(Light.GLINT, b -> {
                for (double d = 1.4; d < len - 1.0; d += 0.62) {
                    int k = (int)Math.round(d / 0.62);
                    Vec3d at = from.lerp(to, d / len).add(Math.sin(k * 2.7) * 0.7, 0.02 + Math.sin(t * 0.04 + k) * 0.05, Math.cos(k * 1.9) * 0.7);
                    double near = at.distanceTo(feet);
                    float runs = 0.5F + 0.5F * MathHelper.sin(t * 0.07F - (float)d * 0.7F), a = 0.10F + 0.16F * runs * runs + 0.75F * (float)Math.exp(-near * near * 0.5);
                    Light.facing(b, pen.matrices().peek().getPositionMatrix(), at.subtract(e), 0.10 + a * 0.16, 1.0F, 0.86F, 0.55F, Math.min(1.0F, a));
                }
            });
        }

        @Override
        Vec3d where(float delta) {
            return null;
        }
    }

    // ------------------------------------------------------------------------------------------------ a column of light one can go up in

    static final class Column extends View {
        private Hum hum;

        Column(Active a) {
            super(a);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            Vec3d at = middle(this.a.at);
            double y = MathHelper.clamp(player.getY(), at.y, at.y + this.a.data.getInt("up"));
            this.hum = Hum.keep(this.hum, ModSounds.WONDER_COLUMN, new Vec3d(at.x, y, at.z), 0.8F);
            if (this.age % 2 == 0) {
                double t = world.random.nextDouble() * 6.28, r = 0.3 + world.random.nextDouble() * 1.1;
                world.addParticle(ModParticles.DREAM_DUST, at.x + Math.cos(t) * r, at.y + world.random.nextDouble() * 12.0, at.z + Math.sin(t) * r, 0.0, 0.10, 0.0);
            }
        }

        @Override
        void light(Pen pen) {
            Vec3d at = middle(this.a.at).subtract(pen.eye());
            int up = this.a.data.getInt("up");
            float t = this.time() + pen.delta();
            Matrix4f f = pen.matrices().peek().getPositionMatrix();
            Light.plain(true, b -> {
                for (int shell = 0; shell < 4; shell++) {
                    double r = 1.55 - shell * 0.36;
                    int seg = 28;
                    for (int s = 0; s < seg; s++) {
                        double t0 = Math.PI * 2.0 * s / seg + shell * 0.4, t1 = Math.PI * 2.0 * (s + 1) / seg + shell * 0.4;
                        double away = Math.max(0.3, Math.hypot(at.x, at.z));
                        float face0 = (float)Math.pow(Math.abs(Math.cos(t0) * at.x + Math.sin(t0) * at.z) / away, 1.6), face1 = (float)Math.pow(Math.abs(Math.cos(t1) * at.x + Math.sin(t1) * at.z) / away, 1.6);
                        float g0 = (0.050F + 0.022F * MathHelper.sin((float)t0 * 3.0F + t * 0.03F * (shell % 2 == 0 ? 1 : -1))) * face0, g1 = (0.050F + 0.022F * MathHelper.sin((float)t1 * 3.0F + t * 0.03F * (shell % 2 == 0 ? 1 : -1))) * face1;
                        double[] ys = {0.02, 1.5, up - 2.0, up + 5.0};
                        float[] as = {1.5F, 1.0F, 0.8F, 0.0F};
                        for (int k = 0; k < 3; k++) {
                            Light.corner(b, f, at.x + Math.cos(t0) * r, at.y + ys[k], at.z + Math.sin(t0) * r, 1.0F, 0.88F, 0.62F, g0 * as[k]);
                            Light.corner(b, f, at.x + Math.cos(t1) * r, at.y + ys[k], at.z + Math.sin(t1) * r, 1.0F, 0.88F, 0.62F, g1 * as[k]);
                            Light.corner(b, f, at.x + Math.cos(t1) * r, at.y + ys[k + 1], at.z + Math.sin(t1) * r, 1.0F, 0.88F, 0.62F, g1 * as[k + 1]);
                            Light.corner(b, f, at.x + Math.cos(t0) * r, at.y + ys[k + 1], at.z + Math.sin(t0) * r, 1.0F, 0.88F, 0.62F, g0 * as[k + 1]);
                        }
                    }
                }
                Light.ring(b, f, at.x, at.y + 0.03, at.z, 1.0, 0.0, 0.7, 0.7, 0.9, 1.0F, 0.86F, 0.58F, 0.22F);
            });
        }

        @Override
        Vec3d where(float delta) {
            return null;
        }

        @Override
        void close() {
            if (this.hum != null) {
                this.hum.end();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ a field of beds; one of them is not empty

    static final class Beds extends View {
        private PlayerEntityModel<AbstractClientPlayerEntity> model;

        Beds(Active a) {
            super(a);
        }

        private Vec3d head() {
            return middle(BlockPos.fromLong(this.a.data.getLong("asleep")));
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            // out of the empty ones comes breathing as well
            if (this.age % 34 == 0) {
                List<BlockPos> beds = new ArrayList<>();
                for (BlockPos p : BlockPos.iterate(this.a.at.add(-8, -1, -8), this.a.at.add(8, 1, 8))) {
                    BlockState s = world.getBlockState(p);
                    if (s.getBlock() instanceof BedBlock && s.get(BedBlock.PART) == BedPart.HEAD) {
                        beds.add(p.toImmutable());
                    }
                }
                if (!beds.isEmpty()) {
                    BlockPos p = beds.get(world.random.nextInt(beds.size()));
                    world.addParticle(ModParticles.ZZZ, p.getX() + 0.5, p.getY() + 0.8, p.getZ() + 0.5, 0.01, 0.03, 0.0);
                    if (player.squaredDistanceTo(Vec3d.ofCenter(p)) < 14.0 * 14.0) {
                        world.playSound(p.getX() + 0.5, p.getY() + 0.7, p.getZ() + 0.5, ModSounds.WONDER_BREATH, net.minecraft.sound.SoundCategory.AMBIENT, 0.6F, 0.7F + world.random.nextFloat() * 0.2F, false);
                    }
                }
            }
        }

        @Override
        void world(Pen pen) {
            ClientPlayerEntity player = CLIENT.player;
            if (player == null) {
                return;
            }
            if (this.model == null) {
                this.model = Giants.figure(player);
            }
            Vec3d at = this.head();
            PlayerEntityModel<AbstractClientPlayerEntity> p = this.model;
            Giants.straight(p);
            // it turns its face to whoever comes near, without waking
            Vec3d to = player.getLerpedPos(pen.delta()).subtract(at);
            float near = smooth((float)((5.0 - to.length()) / 2.5)), breath = MathHelper.sin((this.time() + pen.delta()) * 0.06F);
            p.head.setAngles(0.16F, (to.x > 0.0 ? 1.0F : -1.0F) * near * 0.9F, 0.0F);
            p.rightArm.setAngles(-0.06F - breath * 0.02F, 0.0F, 0.08F);
            p.leftArm.setAngles(-0.06F - breath * 0.02F, 0.0F, -0.08F);
            Giants.dress(p);
            // the beds stand with their heads to the north
            lie(pen, at.add(0.0, 0.5625 + 0.125 + breath * 0.006, 1.42), 180.0F, p, Skins.asleep(player), lit(about(CLIENT.world, at), 4));
        }

        @Override
        Vec3d where(float delta) {
            return this.head().add(0.0, 0.8, 0.0);
        }

        @Override
        double reach() {
            return 5.0;
        }

        @Override
        float width() {
            return 16.0F;
        }
    }

    /** Lays a figure on its back with its feet at this place and its head the way of this angle (as a player looks). */
    static void lie(View.Pen pen, Vec3d feet, float yaw, PlayerEntityModel<AbstractClientPlayerEntity> p, Identifier skin, int light) {
        MatrixStack m = pen.matrices();
        pen.to(feet);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
        m.scale(-0.9375F, -0.9375F, 0.9375F);
        m.translate(0.0F, -1.501F, 0.0F);
        p.render(m, pen.buffers().getBuffer(RenderLayer.getEntityTranslucent(skin)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        m.pop();
    }

    /** Puts a figure on its feet at this place, looking the way of this angle. */
    static void stand(View.Pen pen, Vec3d feet, float yaw, PlayerEntityModel<AbstractClientPlayerEntity> p, Identifier skin, int light, float r, float g, float b, float a) {
        MatrixStack m = pen.matrices();
        pen.to(feet);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        m.scale(-0.9375F, -0.9375F, 0.9375F);
        m.translate(0.0F, -1.501F, 0.0F);
        p.render(m, pen.buffers().getBuffer(RenderLayer.getEntityTranslucentCull(skin)), light, OverlayTexture.DEFAULT_UV, r, g, b, a);
        m.pop();
    }

    // ------------------------------------------------------------------------------------------------ a room without walls; it rains outside of it

    static final class Parlour extends View {
        private static final int MANY = 420;
        private Hum hum;

        Parlour(Active a) {
            super(a);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            Vec3d at = middle(this.a.at);
            double far = Math.sqrt(player.squaredDistanceTo(at));
            this.hum = Hum.keep(this.hum, ModSounds.WONDER_RAIN_ABOUT, at.add(0.0, 3.0, 0.0), far > 34.0 ? 0.0F : far < 7.0 ? 0.55F : 0.8F);
        }

        @Override
        void light(Pen pen) {
            Vec3d at = middle(this.a.at).subtract(pen.eye());
            if (at.lengthSquared() > 90.0 * 90.0) {
                return;
            }
            float t = this.time() + pen.delta();
            Matrix4f f = pen.matrices().peek().getPositionMatrix();
            Random r = new Random(this.a.seed);
            Light.plain(false, b -> {
                for (int k = 0; k < MANY; k++) {
                    double turn = r.nextDouble() * Math.PI * 2.0, q = r.nextDouble(), out = 7.1 + q * q * 5.0, fall = 0.62 + r.nextDouble() * 0.22, high = 11.0, low = -13.0, len = 0.7 + r.nextDouble() * 0.5;
                    double y = high - (t * fall + r.nextDouble() * 200.0) % (high - low), x = Math.cos(turn) * out, z = Math.sin(turn) * out;
                    float a = 0.42F * (float)Math.min(1.0, Math.min((high - y) / 3.0, (y - low) / 5.0));
                    // each streak turned to the eye
                    double ex = at.x + x, ez = at.z + z, l = Math.max(0.01, Math.hypot(ex, ez)), wx = -ez / l * 0.014, wz = ex / l * 0.014;
                    Light.corner(b, f, ex - wx, at.y + y + len, ez - wz, 0.66F, 0.74F, 0.95F, 0.0F);
                    Light.corner(b, f, ex + wx, at.y + y + len, ez + wz, 0.66F, 0.74F, 0.95F, 0.0F);
                    Light.corner(b, f, ex + wx, at.y + y, ez + wz, 0.72F, 0.80F, 1.0F, a);
                    Light.corner(b, f, ex - wx, at.y + y, ez - wz, 0.72F, 0.80F, 1.0F, a);
                }
            });
            // the light of the fire lies on the floor and stops where the wall would be
            float flicker = 0.85F + 0.15F * MathHelper.sin(t * 0.37F) * MathHelper.sin(t * 0.23F + 1.0F);
            Light.glow(Light.HALO, b -> Light.facing(b, f, at.add(0.0, 0.9, -3.6), 4.2, 1.0F, 0.56F, 0.24F, 0.20F * flicker));
        }

        @Override
        Vec3d where(float delta) {
            return middle(this.a.at).add(0.0, 1.0, 0.0);
        }

        @Override
        float width() {
            return 20.0F;
        }

        @Override
        double reach() {
            return 24.0;
        }

        @Override
        void close() {
            if (this.hum != null) {
                this.hum.end();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ music that will not be looked for

    static final class Music extends View {
        private Hum hum;

        Music(Active a) {
            super(a);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            Vec3d at = Vec3d.ofCenter(this.a.at), to = at.subtract(player.getEyePos());
            double far = to.length(), facing = far < 0.1 ? -1.0 : player.getRotationVec(1.0F).dotProduct(to) / far;
            // with one's back to it, it plays; the more one turns to it, the less there is of it
            float away = smooth(0.35, -0.45, facing), loud = away * (far < 6.0 ? 0.9F : 0.62F);
            this.hum = Hum.keep(this.hum, ModSounds.WONDER_MUSIC, Hum.towards(player.getEyePos(), at), loud);
        }

        @Override
        Vec3d where(float delta) {
            return null;
        }

        @Override
        void close() {
            if (this.hum != null) {
                this.hum.end();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ a red thread from the bed to something

    static final class Thread extends View {
        private final List<Vec3d> line = new ArrayList<>();

        Thread(Active a) {
            super(a);
            long[] way = a.data.getLongArray("way");
            Random r = new Random(a.seed);
            List<Vec3d> points = new ArrayList<>();
            for (int i = 0; i < way.length; i++) {
                double loose = i == 0 || i == way.length - 1 ? 0.0 : 0.26;
                points.add(middle(BlockPos.fromLong(way[i])).add((r.nextDouble() - 0.5) * 2.0 * loose, 0.02, (r.nextDouble() - 0.5) * 2.0 * loose));
            }
            // drawn smooth: a thread has no corners
            for (int i = 0; i + 1 < points.size(); i++) {
                Vec3d p0 = points.get(Math.max(0, i - 1)), p1 = points.get(i), p2 = points.get(i + 1), p3 = points.get(Math.min(points.size() - 1, i + 2));
                for (int k = 0; k < 4; k++) {
                    double t = k / 4.0, t2 = t * t, t3 = t2 * t;
                    double x = 0.5 * (2 * p1.x + (p2.x - p0.x) * t + (2 * p0.x - 5 * p1.x + 4 * p2.x - p3.x) * t2 + (3 * p1.x - p0.x - 3 * p2.x + p3.x) * t3);
                    double z = 0.5 * (2 * p1.z + (p2.z - p0.z) * t + (2 * p0.z - 5 * p1.z + 4 * p2.z - p3.z) * t2 + (3 * p1.z - p0.z - 3 * p2.z + p3.z) * t3);
                    // over a step it hangs from the edge of it: along the upper ground up to the edge, and only then down
                    double y = p1.y == p2.y ? p1.y : p1.y > p2.y ? (t < 0.5 ? p1.y : p2.y + (p1.y - p2.y) * (0.75 - t) / 0.25 * (t < 0.75 ? 1.0 : 0.0)) : (t < 0.5 ? p1.y : p2.y);
                    this.line.add(new Vec3d(x, y, z));
                }
            }
            if (!points.isEmpty()) {
                this.line.add(points.get(points.size() - 1));
            }
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            if (!this.a.data.getBoolean("gone") && this.age % 6 == 0) {
                Vec3d end = middle(this.a.at);
                world.addParticle(ModParticles.DREAM_DUST, end.x + (world.random.nextDouble() - 0.5) * 0.5, end.y + 0.3 + world.random.nextDouble() * 0.5, end.z + (world.random.nextDouble() - 0.5) * 0.5, 0.0, 0.01, 0.0);
            }
        }

        @Override
        void world(Pen pen) {
            if (this.line.size() < 2 || CLIENT.world == null) {
                return;
            }
            MatrixStack m = pen.matrices();
            Vec3d e = pen.eye();
            VertexConsumer buf = pen.buffers().getBuffer(RenderLayer.getEntityCutoutNoCull(new Identifier("textures/block/red_wool.png")));
            Matrix4f f = m.peek().getPositionMatrix();
            Matrix3f n = m.peek().getNormalMatrix();
            float w = 0.028F;
            for (int i = 0; i + 1 < this.line.size(); i++) {
                Vec3d a = this.line.get(i), b = this.line.get(i + 1);
                if (a.squaredDistanceTo(e) > 48.0 * 48.0) {
                    continue;
                }
                Vec3d along = b.subtract(a);
                double l = Math.max(0.001, along.horizontalLength());
                float sx = (float)(-along.z / l * w), sz = (float)(along.x / l * w);
                int light = lit(about(CLIENT.world, a.add(0.0, 0.2, 0.0)), 8);
                float ax = (float)(a.x - e.x), ay = (float)(a.y - e.y), az = (float)(a.z - e.z), bx = (float)(b.x - e.x), by = (float)(b.y - e.y), bz = (float)(b.z - e.z), u = (i % 4) * 0.25F;
                // a thread with some body to it: its top and its two sides
                strip(buf, f, n, ax - sx, ay, az - sz, bx - sx, by, bz - sz, bx, by + w * 1.5F, bz, ax, ay + w * 1.5F, az, u, light, 0.80F);
                strip(buf, f, n, ax, ay + w * 1.5F, az, bx, by + w * 1.5F, bz, bx + sx, by, bz + sz, ax + sx, ay, az + sz, u, light, 1.0F);
            }
        }

        private static void strip(VertexConsumer buf, Matrix4f f, Matrix3f n, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float u, int light, float shade) {
            float[][] p = {{ax, ay, az, u, 0.4F}, {bx, by, bz, u + 0.25F, 0.4F}, {cx, cy, cz, u + 0.25F, 0.46F}, {dx, dy, dz, u, 0.46F}};
            for (float[] q : p) {
                buf.vertex(f, q[0], q[1], q[2]).color(shade, shade * 0.86F, shade * 0.86F, 1.0F).texture(q[3], q[4]).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
            }
        }

        @Override
        void light(Pen pen) {
            if (this.a.data.getBoolean("gone")) {
                return;
            }
            float t = this.time() + pen.delta();
            Vec3d end = middle(this.a.at).add(0.0, 0.55 + MathHelper.sin(t * 0.06F) * 0.06, 0.0).subtract(pen.eye());
            Light.glow(Light.GLINT, b -> Light.facing(b, pen.matrices().peek().getPositionMatrix(), end, 0.55 + 0.08 * MathHelper.sin(t * 0.13F), 1.0F, 0.62F, 0.46F, 0.95F));
        }
    }

    // ------------------------------------------------------------------------------------------------ somebody one used to know, sitting at the edge

    static final class Sitter extends View {
        private PlayerEntityModel<AbstractClientPlayerEntity> model;
        private final Identifier skin;
        private final boolean slim;
        private float there = 1.0F;

        Sitter(Active a) {
            super(a);
            java.util.UUID who = new java.util.UUID(a.seed, a.seed * 31L + 7L);
            this.skin = DefaultSkinHelper.getTexture(who);
            this.slim = DefaultSkinHelper.getModel(who).equals("slim");
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            if (this.a.data.getBoolean("gone")) {
                this.there = Math.max(0.0F, this.there - 0.05F);
            }
        }

        @Override
        void world(Pen pen) {
            if (this.there <= 0.01F || CLIENT.world == null) {
                return;
            }
            if (this.model == null) {
                this.model = new PlayerEntityModel<>(CLIENT.getEntityModelLoader().getModelPart(this.slim ? net.minecraft.client.render.entity.model.EntityModelLayers.PLAYER_SLIM
                    : net.minecraft.client.render.entity.model.EntityModelLayers.PLAYER), this.slim);
                this.model.setVisible(true);
                this.model.child = false;
            }
            float yaw = this.a.data.getFloat("yaw"), t = this.time() + pen.delta(), swing = MathHelper.sin(t * 0.05F);
            Vec3d at = middle(this.a.at);
            PlayerEntityModel<AbstractClientPlayerEntity> p = this.model;
            Giants.straight(p);
            // sitting on the very edge, the legs over it, leaning back on the hands and looking out
            p.rightLeg.setAngles(-1.35F + swing * 0.10F, 0.10F, 0.05F);
            p.leftLeg.setAngles(-1.35F - swing * 0.10F, -0.10F, -0.05F);
            p.rightArm.setAngles(0.42F, 0.0F, 0.20F);
            p.leftArm.setAngles(0.42F, 0.0F, -0.20F);
            p.head.setAngles(-0.12F + 0.04F * MathHelper.sin(t * 0.021F), 0.12F * MathHelper.sin(t * 0.013F), 0.0F);
            Giants.dress(p);
            float r = yaw * 0.017453292F;
            Vec3d edge = at.add(-MathHelper.sin(r) * 0.34, -0.62, MathHelper.cos(r) * 0.34);
            stand(pen, edge, yaw, p, this.skin, lit(about(CLIENT.world, at), 4), 0.92F, 0.90F, 1.0F, this.there);
        }
    }

    // ------------------------------------------------------------------------------------------------ people who all look at the same spot

    static final class Crowd extends View {
        private static final Identifier SKIN = Dreamrift.id("textures/entity/passerby.png");
        private final long[] who;
        private final float[] there;
        private PlayerEntityModel<AbstractClientPlayerEntity> model;
        private Hum hum;
        /** Now and then all of them turn their heads at once to the one who watches. */
        private int turns = 260;
        private float turned, before;

        Crowd(Active a) {
            super(a);
            this.who = a.data.getLongArray("who");
            this.there = new float[this.who.length];
            java.util.Arrays.fill(this.there, 1.0F);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            float all = 0.0F;
            for (int i = 0; i < this.who.length; i++) {
                double q = player.squaredDistanceTo(middle(BlockPos.fromLong(this.who[i])));
                // they make room: whoever is come too near to is not there
                this.there[i] = MathHelper.clamp(this.there[i] + (q < 2.6 * 2.6 ? -0.10F : 0.03F), 0.0F, 1.0F);
                all += this.there[i];
            }
            double far = Math.sqrt(player.squaredDistanceTo(middle(this.a.at)));
            this.hum = Hum.keep(this.hum, ModSounds.WONDER_CROWD, middle(this.a.at).add(0.0, 1.5, 0.0), far > 26.0 || this.turns < 0 ? 0.0F : 0.6F * all / Math.max(1, this.who.length));
            this.before = this.turned;
            if (--this.turns < -70) {
                this.turns = 420 + this.chance.nextInt(500);
            }
            boolean look = this.turns < 0 && far < 16.0;
            this.turned = MathHelper.clamp(this.turned + (look ? 0.14F : -0.05F), 0.0F, 1.0F);
        }

        @Override
        void world(Pen pen) {
            if (CLIENT.world == null || CLIENT.player == null) {
                return;
            }
            if (this.model == null) {
                this.model = Giants.figure(null);
            }
            Vec3d eye = CLIENT.player.getLerpedPos(pen.delta()), mid = middle(this.a.at);
            float t = this.time() + pen.delta(), turn = smooth(MathHelper.lerp(pen.delta(), this.before, this.turned));
            for (int i = 0; i < this.who.length; i++) {
                if (this.there[i] < 0.02F) {
                    continue;
                }
                Vec3d at = middle(BlockPos.fromLong(this.who[i])), to = mid.subtract(at), us = eye.subtract(at);
                float yaw = (float)Math.toDegrees(Math.atan2(-to.x, to.z)), other = (float)Math.toDegrees(Math.atan2(-us.x, us.z));
                float side = MathHelper.clamp(MathHelper.wrapDegrees(other - yaw), -84.0F, 84.0F) * turn;
                PlayerEntityModel<AbstractClientPlayerEntity> p = this.model;
                Giants.straight(p);
                p.head.setAngles((0.42F + 0.04F * MathHelper.sin(t * 0.03F + i)) * (1.0F - turn), side * 0.017453292F, 0.0F);
                p.rightArm.setAngles(0.0F, 0.0F, 0.06F + 0.02F * MathHelper.sin(t * 0.04F + i * 2));
                Giants.dress(p);
                stand(pen, at.add(0.0, -0.02 + 0.015 * MathHelper.sin(t * 0.05F + i * 1.7F), 0.0), yaw, p, SKIN, lit(about(CLIENT.world, at), 6), 0.86F, 0.82F, 1.0F, 0.82F * this.there[i]);
            }
        }

        @Override
        Vec3d where(float delta) {
            return middle(this.a.at).add(0.0, 1.2, 0.0);
        }

        @Override
        float width() {
            return 24.0F;
        }

        @Override
        double reach() {
            return 26.0;
        }

        @Override
        void close() {
            if (this.hum != null) {
                this.hum.end();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ a star that comes down

    static final class Star extends View {
        private int falls = -1;

        Star(Active a) {
            super(a);
            // (whoever comes later finds it lying)
            if (a.data.getInt("falls") <= 0) {
                this.falls = 60;
            }
        }

        @Override
        void told(Active now) {
            super.told(now);
            if (now.data.getBoolean("now") && this.falls < 0) {
                this.falls = 0;
            }
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            if (this.falls >= 0) {
                this.falls++;
            }
        }

        private Vec3d path(float t) {
            float back = 1.0F - Math.min(1.0F, t / 60.0F);
            Random r = new Random(this.a.seed);
            double turn = r.nextDouble() * 6.28;
            return middle(this.a.at).add(Math.cos(turn) * back * 90.0, 0.3 + back * 110.0, Math.sin(turn) * back * 90.0);
        }

        @Override
        void light(Pen pen) {
            if (this.falls < 0) {
                return;
            }
            float t = this.falls + pen.delta(), now = this.time() + pen.delta();
            Matrix4f f = pen.matrices().peek().getPositionMatrix();
            Light.glow(Light.GLINT, b -> {
                if (t < 60.0F) {
                    for (int k = 0; k < 26; k++) {
                        float q = t - k * 0.55F;
                        if (q >= 0.0F) {
                            Light.facing(b, f, this.path(q).subtract(pen.eye()), (3.4 - k * 0.12) * (0.5 + t / 90.0), 1.0F, 0.90F, 0.66F, 0.9F * (1.0F - k / 26.0F));
                        }
                    }
                } else {
                    // where it lies there is light, less with time but never none
                    float left = 0.35F + 0.65F * (float)Math.exp(-(t - 60.0F) / 160.0F);
                    Vec3d at = middle(this.a.at).add(0.0, 0.35, 0.0).subtract(pen.eye());
                    Light.facing(b, f, at, 1.1 + 0.6 * left + 0.1 * MathHelper.sin(now * 0.09F), 1.0F, 0.86F, 0.56F, left);
                }
            });
            if (t >= 60.0F) {
                // and it lies in a pool of its own light
                float left = 0.35F + 0.65F * (float)Math.exp(-(t - 60.0F) / 160.0F);
                Vec3d at = middle(this.a.at).add(0.0, 0.04, 0.0).subtract(pen.eye());
                Light.plain(true, b -> Light.ring(b, f, at.x, at.y, at.z, 1.0, 0.0, 0.0, 0.0, 1.7 * left, 1.0F, 0.78F, 0.46F, 0.62F * left));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ it snows under one tree

    static final class Snow extends View {
        private static final Identifier FLAKE = new Identifier("textures/block/snow.png");
        private Hum hum;

        Snow(Active a) {
            super(a);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            double far = Math.sqrt(player.squaredDistanceTo(middle(this.a.at)));
            this.hum = Hum.keep(this.hum, ModSounds.WONDER_SNOW, middle(this.a.at).add(0.0, 2.5, 0.0), far > 24.0 ? 0.0F : 0.9F);
            if (far < 5.0 && this.age % 12 == 0) {
                // one's breath can be seen there
                Vec3d look = player.getRotationVec(1.0F);
                world.addParticle(ParticleTypes.CLOUD, player.getX() + look.x * 0.4, player.getEyeY() - 0.12, player.getZ() + look.z * 0.4, look.x * 0.02, 0.008, look.z * 0.02);
            }
        }

        @Override
        void light(Pen pen) {
            Vec3d at = middle(this.a.at).subtract(pen.eye());
            if (at.lengthSquared() > 70.0 * 70.0) {
                return;
            }
            float t = this.time() + pen.delta();
            Random r = new Random(this.a.seed);
            Light.cover(FLAKE, b -> {
                for (int k = 0; k < 230; k++) {
                    double turn = r.nextDouble() * 6.28, out = Math.sqrt(r.nextDouble()) * 4.7, fall = 0.022 + r.nextDouble() * 0.022, high = 7.0, s = r.nextDouble() * 6.28, sway = 0.18 + r.nextDouble() * 0.2;
                    double y = high - (t * fall + r.nextDouble() * 60.0) % high;
                    double x = Math.cos(turn) * out + Math.sin(t * 0.03 + s) * sway, z = Math.sin(turn) * out + Math.cos(t * 0.026 + s) * sway;
                    float a = (float)Math.min(1.0, Math.min((high - y) * 1.2, y * 3.0));
                    Light.facing(b, pen.matrices().peek().getPositionMatrix(), at.add(x, y, z), 0.028 + 0.022 * ((k * 7) % 5) / 5.0, 0.96F, 0.97F, 1.0F, 0.95F * a);
                }
            });
        }

        @Override
        Vec3d where(float delta) {
            return middle(this.a.at).add(0.0, 3.0, 0.0);
        }

        @Override
        double reach() {
            return 16.0;
        }

        @Override
        float width() {
            return 16.0F;
        }

        @Override
        void close() {
            if (this.hum != null) {
                this.hum.end();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the ball of water: light plays about it

    static final class Ball extends View {
        /** Faces of water across one side of the cube the ball is blown up from; and how far it is from the middle to the skin. */
        private static final int N = 7;
        private static final double R = 3.74;
        private static final Identifier WATER = new Identifier("block/water_still");
        private final Vec3d mid;
        /** It quivers after somebody has gone through its skin. */
        private float quiver;
        private boolean within;

        Ball(Active a) {
            super(a);
            this.mid = Vec3d.ofCenter(a.at);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            boolean in = player.getEyePos().squaredDistanceTo(this.mid) < R * R;
            if (in != this.within) {
                this.within = in;
                this.quiver = 1.0F;
            }
            this.quiver *= 0.965F;
            if (this.age % 9 == 0) {
                double u = world.random.nextDouble() * 6.28, v = Math.acos(world.random.nextDouble() * 2.0 - 1.0), r = R + 0.25;
                world.addParticle(world.random.nextInt(3) == 0 ? ModParticles.DREAM_DUST : ParticleTypes.FALLING_WATER, this.mid.x + Math.sin(v) * Math.cos(u) * r, this.mid.y + Math.cos(v) * r, this.mid.z + Math.sin(v) * Math.sin(u) * r, 0.0, 0.0, 0.0);
            }
            BlockPos at = BlockPos.ofFloored(this.mid.add(world.random.nextDouble() * 4.0 - 2.0, world.random.nextDouble() * 3.0 - 2.0, world.random.nextDouble() * 4.0 - 2.0));
            if (this.age % 3 == 0 && !world.getFluidState(at).isEmpty()) {
                world.addParticle(ParticleTypes.BUBBLE, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 0.0, 0.05, 0.0);
            }
        }

        /** Which way from the middle a point of one of the six sides lies; the sides are bent so that the faces on them are all about as large. */
        private static double[] way(int side, double u, double v) {
            double a = Math.tan((u * 2.0 - 1.0) * Math.PI / 4.0), b = Math.tan((v * 2.0 - 1.0) * Math.PI / 4.0), l = Math.sqrt(1.0 + a * a + b * b);
            double[] p = switch (side) {
                case 0 -> new double[]{1.0, -b, -a};
                case 1 -> new double[]{-1.0, -b, a};
                case 2 -> new double[]{a, 1.0, b};
                case 3 -> new double[]{a, -1.0, -b};
                case 4 -> new double[]{a, -b, 1.0};
                default -> new double[]{-a, -b, -1.0};
            };
            return new double[]{p[0] / l, p[1] / l, p[2] / l};
        }

        /** How far out the skin is that way: water that hangs is never quite round. */
        private double far(double[] w, double t) {
            return R + 0.11 * Math.sin(w[0] * 2.3 + w[1] * 1.1 + t * 0.060) + 0.09 * Math.sin(w[1] * 3.1 - t * 0.047 + 1.3) + 0.08 * Math.sin(w[2] * 2.7 - w[0] * 0.9 + t * 0.053 + 2.6)
                + this.quiver * 0.24 * Math.sin(w[1] * 5.0 - t * 0.55) * Math.cos(w[0] * 3.0 + t * 0.21);
        }

        @Override
        void light(Pen pen) {
            Vec3d eye = pen.eye();
            if (this.mid.squaredDistanceTo(eye) > 120.0 * 120.0) {
                return;
            }
            double t = this.time() + pen.delta(), cx = this.mid.x - eye.x, cy = this.mid.y - eye.y, cz = this.mid.z - eye.z;
            net.minecraft.client.texture.Sprite water = CLIENT.getBakedModelManager().getAtlas(net.minecraft.screen.PlayerScreenHandler.BLOCK_ATLAS_TEXTURE).getSprite(WATER);
            Vec3d moon = com.windykindy49.dreamrift.client.DreamSky.moonAt();
            Matrix4f f = pen.matrices().peek().getPositionMatrix();
            double[][][][] at = new double[6][N + 1][N + 1][];
            for (int s = 0; s < 6; s++) {
                for (int i = 0; i <= N; i++) {
                    for (int j = 0; j <= N; j++) {
                        double[] w = way(s, i / (double)N, j / (double)N);
                        double r = this.far(w, t), x = cx + w[0] * r, y = cy + w[1] * r, z = cz + w[2] * r, l = Math.sqrt(x * x + y * y + z * z);
                        // how much of it is turned to the eye: along its rim one looks through more of it
                        double to = -(x * w[0] + y * w[1] + z * w[2]) / Math.max(l, 0.01), rim = 1.0 - Math.abs(to), lit = Math.max(0.0, w[0] * moon.x + w[1] * moon.y + w[2] * moon.z);
                        at[s][i][j] = new double[]{x, y, z, to, 0.26 + 0.56 * rim * rim, 0.62 + 0.20 * w[1] + 0.16 * lit + 0.42 * rim * rim * rim};
                    }
                }
            }
            for (int pass = 0; pass < 2; pass++) {
                boolean front = pass == 1;
                Light.cover(net.minecraft.screen.PlayerScreenHandler.BLOCK_ATLAS_TEXTURE, b -> {
                    for (int s = 0; s < 6; s++) {
                        for (int i = 0; i < N; i++) {
                            for (int j = 0; j < N; j++) {
                                double[][] q = {at[s][i][j], at[s][i][j + 1], at[s][i + 1][j + 1], at[s][i + 1][j]};
                                if (q[0][3] + q[1][3] + q[2][3] + q[3][3] > 0.0 != front) {
                                    continue;
                                }
                                float[] u = {water.getMinU(), water.getMinU(), water.getMaxU(), water.getMaxU()}, v = {water.getMinV(), water.getMaxV(), water.getMaxV(), water.getMinV()};
                                for (int k = 0; k < 4; k++) {
                                    float g = (float)q[k][5] * (front ? 1.0F : 0.78F), a = (float)Math.min(1.0, q[k][4] * (front ? 1.25 : 0.9));
                                    b.vertex(f, (float)q[k][0], (float)q[k][1], (float)q[k][2]).texture(u[k], v[k]).color(Math.min(1.0F, 0.42F * g + 0.10F), Math.min(1.0F, 0.66F * g + 0.10F), Math.min(1.0F, 1.18F * g), a).next();
                                }
                            }
                        }
                    }
                });
            }
            if (!this.within) {
                // the moon on its skin
                double l = Math.sqrt(cx * cx + cy * cy + cz * cz), hx = moon.x - cx / l, hy = moon.y - cy / l, hz = moon.z - cz / l, h = Math.max(0.05, Math.sqrt(hx * hx + hy * hy + hz * hz));
                double[] w = {hx / h, hy / h, hz / h};
                double r = this.far(w, t) + 0.05;
                Vec3d glint = new Vec3d(cx + w[0] * r, cy + w[1] * r, cz + w[2] * r);
                Light.glow(Light.HALO, b -> {
                    Light.facing(b, f, glint, 1.25, 0.95F, 0.93F, 1.0F, 0.34F);
                    Light.facing(b, f, glint, 0.42, 1.0F, 1.0F, 1.0F, 0.55F);
                });
            }
        }

        @Override
        Vec3d where(float delta) {
            return this.mid;
        }

        @Override
        double reach() {
            return 14.0;
        }

        @Override
        float width() {
            return 14.0F;
        }
    }
}
