package com.windykindy49.dreamrift.client.wonder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.ClientDream;
import com.windykindy49.dreamrift.client.DreamSky;
import com.windykindy49.dreamrift.client.model.SkyWhaleModel;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.TimeRules;
import com.windykindy49.dreamrift.core.Wonders;
import com.windykindy49.dreamrift.core.Wonders.Active;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * What is far off and great: a dream has one of these at most. All of it is only seen. Each is where it is in the world, so that one sees round it a little as one walks, and sinks
 * into the colour of the sky with distance; each does the one thing it does, slowly, and takes no notice of anybody.
 */
final class Giants {
    static final double MIST = DreamWorld.FALL_BELOW + 6.0;
    static final int FULL = 0xF000F0;

    private Giants() {
    }

    /** The place this far from the middle of the dream at this angle, as high as the mist lies. */
    private static Vec3d out(Vec3d heart, double angle, double far) {
        return new Vec3d(heart.x + Math.cos(angle) * far, MIST, heart.z + Math.sin(angle) * far);
    }

    /** One's own figure as a model of a player, in the build one has. */
    static PlayerEntityModel<AbstractClientPlayerEntity> figure(AbstractClientPlayerEntity player) {
        boolean slim = player != null && player.getModel().equals("slim");
        PlayerEntityModel<AbstractClientPlayerEntity> m = new PlayerEntityModel<>(View.CLIENT.getEntityModelLoader().getModelPart(slim ? EntityModelLayers.PLAYER_SLIM : EntityModelLayers.PLAYER), slim);
        m.setVisible(true);
        m.child = false;
        m.sneaking = false;
        return m;
    }

    static void straight(PlayerEntityModel<?> m) {
        m.head.setAngles(0.0F, 0.0F, 0.0F);
        m.body.setAngles(0.0F, 0.0F, 0.0F);
        m.rightArm.setAngles(0.0F, 0.0F, 0.05F);
        m.leftArm.setAngles(0.0F, 0.0F, -0.05F);
        m.rightLeg.setAngles(0.0F, 0.0F, 0.02F);
        m.leftLeg.setAngles(0.0F, 0.0F, -0.02F);
    }

    static void dress(PlayerEntityModel<?> m) {
        m.hat.copyTransform(m.head);
        m.jacket.copyTransform(m.body);
        m.rightSleeve.copyTransform(m.rightArm);
        m.leftSleeve.copyTransform(m.leftArm);
        m.rightPants.copyTransform(m.rightLeg);
        m.leftPants.copyTransform(m.leftLeg);
    }

    // ------------------------------------------------------------------------------------------------ a whale as large as a hill goes by under the dream

    static final class Whale extends View {
        private static final Identifier SKIN = Dreamrift.id("textures/entity/sky_whale.png");
        /** How long from one passing to the next, how long a passing takes, how far it comes from, how large it is. */
        private static final int ROUND = 2600, TAKES = 1700;
        private static final double FROM = 330.0;
        private static final float SIZE = 12.0F;
        private final SkyWhaleModel model = new SkyWhaleModel(CLIENT.getEntityModelLoader().getModelPart(SkyWhaleModel.LAYER));
        private final double angle = this.chance.nextDouble() * Math.PI * 2.0, aside = (this.chance.nextBoolean() ? 1.0 : -1.0) * (14.0 + this.chance.nextDouble() * 22.0);
        private boolean sang;

        Whale(Active a) {
            super(a);
        }

        /** How far it has come on its way just now, from 0 to 1; outside of that it is not there. */
        private double way(float delta) {
            return ((this.time() + delta - 260.0) % ROUND) / TAKES;
        }

        private static double lift(double p) {
            // it rises out of the mist, goes a long way with its back above it, and sinks again
            return smooth(0.16, 0.38, p) * (1.0 - smooth(0.66, 0.9, p));
        }

        private Vec3d at(double p) {
            Vec3d h = this.heart();
            double along = -FROM + 2.0 * FROM * p, c = Math.cos(this.angle), s = Math.sin(this.angle);
            return new Vec3d(h.x + c * along - s * this.aside, MIST - 22.0 + 41.0 * lift(p) + Math.sin(p * 30.0) * 1.5, h.z + s * along + c * this.aside);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            double p = this.way(0.0F);
            if (p > 0.2 && p < 0.5 && !this.sang) {
                this.sang = true;
                Hum.once(ModSounds.WONDER_WHALE, player.getEyePos(), this.at(p), 1.0F, 1.0F);
            } else if (p > 0.6) {
                this.sang = false;
            }
        }

        @Override
        void sky(Pen pen) {
            double p = this.way(pen.delta());
            if (p < 0.0 || p > 1.0) {
                return;
            }
            Vec3d at = this.at(p), next = this.at(p + 0.004);
            float up = (float)Math.toDegrees(Math.atan2(next.y - at.y, next.subtract(at).horizontalLength()));
            MatrixStack m = pen.matrices();
            WonderClient.haze(110.0F, 430.0F);
            RenderSystem.setShaderColor(0.80F, 0.76F, 0.97F, 1.0F);
            pen.to(at);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)(90.0 - Math.toDegrees(this.angle))));
            // (its head points along +z here, and lifts as it rises)
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-up * 0.9F));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            m.scale(-SIZE, -SIZE, SIZE);
            this.model.setIsland(false);
            this.model.swim((float)((this.time() + pen.delta()) * 0.026), 0.0F);
            VertexConsumer buf = pen.buffers().getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
            this.model.render(m, buf, FULL, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            m.pop();
            pen.buffers().draw();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            // where its back breaks through, the mist runs aside in light
            float over = smooth(MIST + 1.0, MIST + 9.0, at.y - 6.0);
            if (over > 0.02F) {
                double c = Math.cos(this.angle), s = Math.sin(this.angle);
                float[] w = DreamSky.warm();
                Vec3d e = pen.eye();
                Light.plain(true, b -> {
                    Matrix4f f = m.peek().getPositionMatrix();
                    double breath = Math.sin((this.time() + pen.delta()) * 0.05);
                    Light.ring(b, f, at.x - e.x - c * 8.0, MIST + 0.4 - e.y, at.z - e.z - s * 8.0, c, s, 62.0, 26.0 + breath, 8.0, w[0], w[1], w[2], 0.26F * over);
                    Light.ring(b, f, at.x - e.x - c * 14.0, MIST + 0.3 - e.y, at.z - e.z - s * 14.0, c, s, 80.0, 40.0 + breath * 2.0, 15.0, w[0], w[1], w[2], 0.10F * over);
                });
            }
        }

        @Override
        Vec3d where(float delta) {
            double p = this.way(delta);
            return p > 0.24 && p < 0.84 ? this.at(p).subtract(0.0, 6.0, 0.0) : null;
        }

        @Override
        float width() {
            return 24.0F;
        }
    }

    // ------------------------------------------------------------------------------------------------ the moon comes nearer while nobody looks at it

    static final class Moon extends View {
        /** How much larger it can come to be, and how much it gains in a tick. */
        private static final float MOST = 4.3F, GAIN = 0.0036F;
        private float near = 1.0F, before = 1.0F;
        private boolean met;
        private Hum hum;

        Moon(Active a) {
            super(a);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            this.before = this.near;
            Vec3d to = DreamSky.moonAt();
            double angle = Math.toDegrees(Math.acos(MathHelper.clamp(player.getRotationVec(1.0F).dotProduct(to), -1.0, 1.0)));
            // it is caught as soon as any of it is in sight
            boolean seen = angle < 46.0 + 10.0 * this.near;
            if (!seen) {
                this.near += this.met && this.near > 3.0F ? -GAIN * 2.0F : GAIN * (0.6F + this.near * 0.25F);
                this.near = MathHelper.clamp(this.near, 1.0F, MOST);
            }
            DreamSky.near(this.before, this.near);
            float loud = smooth(1.8, 4.0, this.near) * 0.55F;
            this.hum = Hum.keep(this.hum, ModSounds.WONDER_MOON, player.getEyePos().add(to.multiply(6.0)), loud);
        }

        @Override
        void hurry(int ticks) {
            this.near = this.before = MathHelper.clamp(this.near + ticks * GAIN * 1.5F, 1.0F, MOST);
        }

        @Override
        Vec3d where(float delta) {
            return this.near > 2.7F && CLIENT.player != null ? CLIENT.player.getEyePos().add(DreamSky.moonAt().multiply(200.0)) : null;
        }

        @Override
        float width() {
            return 9.0F * this.near;
        }

        @Override
        void met() {
            this.met = true;
        }

        @Override
        void close() {
            DreamSky.near(1.0F, 1.0F);
            if (this.hum != null) {
                this.hum.end();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ oneself, asleep on the horizon

    static final class Sleeper extends View {
        /** One block of the bed is so many here. */
        private static final float K = 66.0F;
        private static final double FAR = 196.0;
        private static final int BREATH = 152;
        private final double angle = this.chance.nextDouble() * Math.PI * 2.0;
        private final boolean left = this.chance.nextBoolean();
        private PlayerEntityModel<AbstractClientPlayerEntity> model;

        Sleeper(Active a) {
            super(a);
        }

        private float breath(float delta) {
            float t = (float)Math.floorMod(this.time(), BREATH) + delta;
            // in slowly, out more slowly, and then for a moment nothing
            return t < 58.0F ? smooth(t / 58.0F) : t < 128.0F ? 1.0F - smooth((t - 58.0F) / 70.0F) : 0.0F;
        }

        private DyeColor colour(ClientWorld world) {
            BlockState bed = world.getBlockState(BlockPos.ofFloored(this.heart()));
            return bed.getBlock() instanceof BedBlock b ? b.getColor() : DyeColor.PURPLE;
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            if (Math.floorMod(this.time(), BREATH) == 0) {
                Hum.once(ModSounds.WONDER_SLEEPER, player.getEyePos(), this.face(), 0.8F, 1.0F);
            }
        }

        private Vec3d face() {
            Vec3d at = out(this.heart(), this.angle, FAR);
            double side = (this.left ? 1.0 : -1.0) * K * 0.62;
            return at.add(-Math.sin(this.angle) * side, 24.0, Math.cos(this.angle) * side);
        }

        @Override
        void sky(Pen pen) {
            ClientPlayerEntity player = CLIENT.player;
            if (player == null || CLIENT.world == null) {
                return;
            }
            if (this.model == null) {
                this.model = figure(player);
            }
            MatrixStack m = pen.matrices();
            WonderClient.haze(90.0F, 520.0F);
            RenderSystem.setShaderColor(0.90F, 0.84F, 0.96F, 1.0F);
            Vec3d at = out(this.heart(), this.angle, FAR);
            float breath = this.breath(pen.delta());
            // the bed lies across the way one looks: its head to one side, its foot to the other; the mattress a little over the mist
            pen.to(at.x, MIST + 7.0 - 0.5625 * K, at.z);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)(-Math.toDegrees(this.angle)) + (this.left ? 0.0F : 180.0F)));
            // (now +x points away from the dream, or towards it, and the head of the bed lies along +z)
            m.scale(K, K, K);
            m.push();
            m.translate(-0.5F, 0.0F, 0.0F);
            CLIENT.getBlockRenderManager().renderBlockAsEntity(bed(this.colour(CLIENT.world)), m, pen.buffers(), FULL, OverlayTexture.DEFAULT_UV);
            m.pop();
            quilt(m, pen.buffers().getBuffer(RenderLayer.getEntityCutoutNoCull(new Identifier("textures/block/" + this.colour(CLIENT.world).getName() + "_wool.png"))), breath);
            pen.buffers().draw();
            // (a face that is turned to the side has little light on it: it is given more)
            RenderSystem.setShaderColor(1.55F, 1.42F, 1.50F, 1.0F);
            // the figure on its back, its face turned to whoever looks
            PlayerEntityModel<AbstractClientPlayerEntity> p = this.model;
            straight(p);
            float turn = (this.left ? -1.0F : 1.0F) * 1.34F;
            p.head.setAngles(-0.05F - breath * 0.02F, turn, 0.0F);
            dress(p);
            // (all of it that is under the quilt is not there: whoever looks from the side would see it through the folds)
            p.setVisible(false);
            p.head.visible = p.hat.visible = true;
            m.push();
            m.translate(0.0F, 0.5625F + 0.13F, -0.93F);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            // (its feet at the foot of the bed, its back on the mattress, its face to the sky)
            m.scale(-0.9375F, -0.9375F, 0.9375F);
            m.translate(0.0F, -1.501F, 0.0F);
            p.render(m, pen.buffers().getBuffer(RenderLayer.getEntityTranslucent(Skins.asleep(player))), FULL, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            m.pop();
            m.pop();
            pen.buffers().draw();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }

        private static BlockState bed(DyeColor colour) {
            return net.minecraft.registry.Registries.BLOCK.get(new Identifier(colour.getName() + "_bed")).getDefaultState();
        }

        private static float quiltAt(float x, float z, float breath) {
            // across it: high over the body, down to the mattress at both sides; along it: the chest that lifts, the knees, the feet
            float u = Math.abs(x) / 0.47F, body = 1.0F - (float)Math.pow(Math.min(1.0F, u), 3.2);
            float along = 0.255F + 0.035F * (float)Math.exp(-Math.pow((z - 0.28) / 0.20, 2.0)) * (0.7F + breath) + 0.025F * (float)Math.exp(-Math.pow((z + 0.30) / 0.16, 2.0)) + 0.045F * (float)Math.exp(-Math.pow((z + 0.86) / 0.07, 2.0));
            float folds = 0.010F * MathHelper.sin(x * 23.0F + z * 9.0F) + 0.008F * MathHelper.sin(z * 31.0F - x * 7.0F);
            return 0.5625F + 0.004F + body * (along + folds);
        }

        /** The quilt over it, up to the shoulders, turned down along its upper edge. */
        private static void quilt(MatrixStack m, VertexConsumer buf, float breath) {
            Matrix4f f = m.peek().getPositionMatrix();
            Matrix3f n = m.peek().getNormalMatrix();
            int nx = 16, nz = 32;
            float x0 = -0.5F, x1 = 0.5F, z0 = -0.99F, z1 = 0.44F;
            for (int i = 0; i < nz; i++) {
                for (int j = 0; j < nx; j++) {
                    float[] xs = {x0 + (x1 - x0) * j / nx, x0 + (x1 - x0) * (j + 1) / nx}, zs = {z0 + (z1 - z0) * i / nz, z0 + (z1 - z0) * (i + 1) / nz};
                    for (int q = 0; q < 4; q++) {
                        float x = xs[q == 1 || q == 2 ? 1 : 0], z = zs[q >= 2 ? 1 : 0], y = quiltAt(x, z, breath);
                        float dx = (quiltAt(x + 0.01F, z, breath) - quiltAt(x - 0.01F, z, breath)) / 0.02F, dz = (quiltAt(x, z + 0.01F, breath) - quiltAt(x, z - 0.01F, breath)) / 0.02F;
                        float l = MathHelper.sqrt(dx * dx + dz * dz + 1.0F);
                        boolean fold = z > 0.32F;
                        float shade = fold ? 1.12F : 0.94F;
                        buf.vertex(f, x, y + (fold ? 0.016F : 0.0F), z).color(Math.min(1.0F, shade), Math.min(1.0F, shade), Math.min(1.0F, shade), 1.0F).texture(x + 0.5F, z).overlay(OverlayTexture.DEFAULT_UV)
                            .light(FULL).normal(n, -dx / l, 1.0F / l, -dz / l).next();
                    }
                }
            }
        }

        @Override
        Vec3d where(float delta) {
            return this.face();
        }

        @Override
        float width() {
            return 14.0F;
        }
    }

    // ------------------------------------------------------------------------------------------------ one's own hand sets a house on an islet far off

    static final class Hand extends View {
        private static final int ROUND = 1700;
        private static final double FAR = 112.0;
        private final double angle = this.chance.nextDouble() * Math.PI * 2.0, high = 88.0 + this.chance.nextDouble() * 6.0;
        private final Miniature islet = Miniature.of(Drawn.islet(this.chance));
        private final Miniature[] houses = {Miniature.of(Drawn.house(0)), Miniature.of(Drawn.house(1)), Miniature.of(Drawn.house(2))};
        private final int first = this.chance.nextInt(3);

        Hand(Active a) {
            super(a);
        }

        private Vec3d at() {
            Vec3d o = out(this.heart(), this.angle, FAR);
            return new Vec3d(o.x, this.high, o.z);
        }

        private float in(float delta) {
            return (float)Math.floorMod(this.time() - 200L, ROUND) + delta;
        }

        /** How far the hand is over the ground, as a share of all its way: 0 on the house, 1 out of sight. */
        private static float up(float t) {
            return t < 260.0F ? 1.0F - smooth(t / 260.0F) : t < 330.0F ? 0.0F : t < 600.0F ? smooth((t - 330.0F) / 270.0F) : t < 1230.0F ? 1.0F : t < 1450.0F ? 1.0F - smooth((t - 1230.0F) / 220.0F)
                : t < 1500.0F ? 0.0F : smooth((t - 1500.0F) / 200.0F);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            int t = (int)this.in(0.0F);
            if (t == 60 || t == 1270) {
                Hum.once(ModSounds.WONDER_HAND, player.getEyePos(), this.at().add(0.0, 40.0, 0.0), 0.8F, t == 60 ? 1.0F : 0.92F);
            } else if (t == 250 || t == 1448) {
                Hum.once(ModSounds.WONDER_HAND_SETS, player.getEyePos(), this.at(), 0.9F, t == 250 ? 1.0F : 0.85F);
            }
        }

        @Override
        void sky(Pen pen) {
            ClientPlayerEntity player = CLIENT.player;
            if (player == null) {
                return;
            }
            float t = this.in(pen.delta()), up = up(t);
            boolean carried = t < 255.0F || t > 1455.0F;
            MatrixStack m = pen.matrices();
            Vec3d at = this.at();
            WonderClient.haze(70.0F, 330.0F);
            RenderSystem.setShaderColor(0.95F, 0.90F, 1.0F, 1.0F);
            float turn = (float)(90.0 - Math.toDegrees(this.angle)) + 180.0F;
            pen.to(at);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn));
            m.scale(1.25F, 1.25F, 1.25F);
            m.push();
            m.translate(-0.5F, 0.0F, -0.5F);
            this.islet.draw(m, pen.projection());
            m.pop();
            float lift = up * 78.0F;
            m.push();
            m.translate(0.0F, carried ? lift : 0.0F, 0.0F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(carried ? up * 26.0F : 0.0F));
            m.translate(-0.5F, 0.0F, -0.5F);
            this.houses[Math.floorMod(this.first + (int)Math.floorDiv(this.time() - 200L, (long)ROUND), 3)].draw(m, pen.projection());
            m.pop();
            if (up < 0.999F) {
                m.push();
                m.translate(0.0F, lift + 9.2F, 0.0F);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(up * 26.0F));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-5.0F * up));
                arm(m, pen.buffers().getBuffer(RenderLayer.getEntityTranslucentCull(player.getSkinTexture())), player.getModel().equals("slim") ? 3 : 4, 2.0F);
                m.pop();
            }
            m.pop();
            pen.buffers().draw();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            // the windows of a house that has been set down are lit, and smoke goes up from it
            float lives = smooth((t - 330.0F) / 90.0F) * (1.0F - smooth((t - 1430.0F) / 30.0F));
            if (lives > 0.02F) {
                Vec3d e = pen.eye(), mid = at.subtract(e);
                Light.glow(Light.GLINT, b -> Light.facing(b, m.peek().getPositionMatrix(), mid.add(0.0, 3.6, 0.0), 13.0, 1.0F, 0.72F, 0.36F, 0.34F * lives));
                double r = Math.toRadians(turn), sx = 2.5 * 1.25, sz = -1.5 * 1.25;
                Vec3d chimney = mid.add(sx * Math.cos(r) + sz * Math.sin(r), 13.6, -sx * Math.sin(r) + sz * Math.cos(r));
                Light.cover(Light.HALO, b -> {
                    for (int k = 0; k < 7; k++) {
                        float s = ((this.time() + pen.delta()) * 0.006F + k / 7.0F) % 1.0F;
                        Light.facing(b, m.peek().getPositionMatrix(), chimney.add(Math.sin(s * 5.0 + k) * s * 2.6, s * 15.0, Math.cos(s * 4.0 + k) * s * 2.0), 1.2 + s * 3.4, 0.86F, 0.80F, 0.95F, 0.42F * lives * (1.0F - s));
                    }
                });
            }
        }

        /** An arm that hangs from the sky: its lower end as the skin has it, and above that its sleeve, going up out of sight. The nought is the end of the hand. */
        private static void arm(MatrixStack m, VertexConsumer buf, int wide, float px) {
            for (int layer = 0; layer < 2; layer++) {
                float puff = layer * 0.25F, u = 40.0F, v = layer == 0 ? 16.0F : 32.0F, w = wide * px * 0.5F + puff * px, d = 2.0F * px + puff * px, low = -puff * px, top = 12.0F * px, sky = top + 86.0F;
                // front, the two sides, the back; each from the hand to the shoulder, and on from there with the last row of points drawn out
                float[][] side = {{-w, d, w, d, u + 4 + wide + 4, u + 4 + wide + 4 + wide, 0.0F, 1.0F}, {w, d, w, -d, u + 4 + wide, u + 4 + wide + 4, 1.0F, 0.0F}, {w, -d, -w, -d, u + 4, u + 4 + wide, 0.0F, -1.0F}, {-w, -d, -w, d, u, u + 4, -1.0F, 0.0F}};
                Matrix4f f = m.peek().getPositionMatrix();
                Matrix3f n = m.peek().getNormalMatrix();
                for (float[] s : side) {
                    face(buf, f, n, s, low, top, v + 16.0F, v + 4.0F, 1.0F, 1.0F);
                    for (int k = 0; k < 6; k++) {
                        float y0 = top + 86.0F * k / 6.0F, y1 = top + 86.0F * (k + 1) / 6.0F;
                        face(buf, f, n, s, y0, y1, v + 4.9F, v + 4.1F, 1.0F - k / 6.0F, 1.0F - (k + 1) / 6.0F);
                    }
                }
                // the end of the hand
                float u0 = (u + 4 + wide) / 64.0F, u1 = (u + 4 + wide * 2) / 64.0F, v0 = v / 64.0F, v1 = (v + 4) / 64.0F;
                point(buf, f, n, -w, low, -d, u0, v0, 0, -1, 0, 1.0F);
                point(buf, f, n, w, low, -d, u1, v0, 0, -1, 0, 1.0F);
                point(buf, f, n, w, low, d, u1, v1, 0, -1, 0, 1.0F);
                point(buf, f, n, -w, low, d, u0, v1, 0, -1, 0, 1.0F);
            }
        }

        private static void face(VertexConsumer buf, Matrix4f f, Matrix3f n, float[] s, float y0, float y1, float v0, float v1, float a0, float a1) {
            point(buf, f, n, s[0], y0, s[1], s[4] / 64.0F, v0 / 64.0F, s[6], 0, s[7], a0);
            point(buf, f, n, s[2], y0, s[3], s[5] / 64.0F, v0 / 64.0F, s[6], 0, s[7], a0);
            point(buf, f, n, s[2], y1, s[3], s[5] / 64.0F, v1 / 64.0F, s[6], 0, s[7], a1);
            point(buf, f, n, s[0], y1, s[1], s[4] / 64.0F, v1 / 64.0F, s[6], 0, s[7], a1);
        }

        private static void point(VertexConsumer buf, Matrix4f f, Matrix3f n, float x, float y, float z, float u, float v, float nx, float ny, float nz, float a) {
            buf.vertex(f, x, y, z).color(1.0F, 1.0F, 1.0F, a).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(FULL).normal(n, nx, ny, nz).next();
        }

        @Override
        Vec3d where(float delta) {
            float t = this.in(delta), up = up(t);
            return up > 0.8F ? null : this.at().add(0.0, up * 50.0 + 10.0, 0.0);
        }

        @Override
        void close() {
            this.islet.close();
            for (Miniature h : this.houses) {
                h.close();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ a door on the horizon, that opens as the morning comes

    static final class Door extends View {
        private static final double FAR = 232.0;
        /** One block of the door is so many here. */
        private static final float K = 58.0F;
        private final double angle = this.chance.nextDouble() * Math.PI * 2.0;
        private final BlockState door = new BlockState[]{Blocks.OAK_DOOR.getDefaultState(), Blocks.SPRUCE_DOOR.getDefaultState(), Blocks.DARK_OAK_DOOR.getDefaultState(), Blocks.CHERRY_DOOR.getDefaultState()}[this.chance.nextInt(4)];
        private final Miniature frame = Miniature.of(Drawn.frame());
        private float open = 6.0F, before = 6.0F;
        private int creak = 200;

        Door(Active a) {
            super(a);
        }

        /** How much of the sleep is over, from 0 to 1. */
        static float morning() {
            int t = ClientDream.timeOfDay;
            float f = t >= TimeRules.NIGHTFALL ? (t - TimeRules.NIGHTFALL) / (float)(TimeRules.PREDAWN - TimeRules.NIGHTFALL) : t / (float)TimeRules.NIGHTFALL;
            return ClientDream.held ? 1.0F : MathHelper.clamp(f, 0.0F, 1.0F);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            this.before = this.open;
            float want = 7.0F + 104.0F * smooth(0.35, 1.0, morning());
            this.open += MathHelper.clamp(want - this.open, -0.12F, 0.12F);
            if (--this.creak <= 0) {
                this.creak = 700 + this.chance.nextInt(700);
                Hum.once(ModSounds.WONDER_GIANT_DOOR, player.getEyePos(), this.at().add(0.0, 40.0, 0.0), 0.8F, 0.95F + this.chance.nextFloat() * 0.1F);
            }
        }

        private Vec3d at() {
            Vec3d o = out(this.heart(), this.angle, FAR);
            return new Vec3d(o.x, MIST + 2.0, o.z);
        }

        @Override
        void sky(Pen pen) {
            MatrixStack m = pen.matrices();
            Vec3d at = this.at();
            float open = MathHelper.lerp(pen.delta(), this.before, this.open), gap = MathHelper.sin(Math.min(90.0F, open) * 0.017453292F);
            float[] w = DreamSky.warm();
            pen.to(at);
            // the door stands across the way to it: its left post at -x, what is behind it at -z
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)(-90.0 - Math.toDegrees(this.angle))));
            m.scale(K, K, K);
            m.translate(-0.5F, 0.0F, 0.0F);
            // the light that is behind it: first a wall of it, then what comes through and lies on the mist
            Light.plain(false, b -> {
                Matrix4f f = m.peek().getPositionMatrix();
                for (int k = 0; k < 8; k++) {
                    float y0 = k / 4.0F, y1 = (k + 1) / 4.0F, d0 = 1.0F - y0 * 0.17F, d1 = 1.0F - y1 * 0.17F;
                    Light.corner(b, f, 0.0, y0, -0.12, 1.0F, 0.93F * d0, 0.74F * d0, 1.0F);
                    Light.corner(b, f, 1.0, y0, -0.12, 1.0F, 0.93F * d0, 0.74F * d0, 1.0F);
                    Light.corner(b, f, 1.0, y1, -0.12, 1.0F, 0.93F * d1, 0.74F * d1, 1.0F);
                    Light.corner(b, f, 0.0, y1, -0.12, 1.0F, 0.93F * d1, 0.74F * d1, 1.0F);
                }
            });
            WonderClient.haze(110.0F, 620.0F);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.setShaderColor(0.86F, 0.78F, 0.92F, 1.0F);
            m.push();
            m.scale(0.25F, 0.25F, 0.25F);
            m.translate(0.0F, 0.0F, -0.5F);
            this.frame.draw(m, pen.projection());
            m.pop();
            m.push();
            // it turns about its left post, towards the one who looks
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-open));
            m.translate(0.0F, 0.0F, -0.8125F);
            BlockState leaf = this.door.with(DoorBlock.FACING, Direction.NORTH);
            CLIENT.getBlockRenderManager().renderBlockAsEntity(leaf.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), m, pen.buffers(), FULL, OverlayTexture.DEFAULT_UV);
            m.translate(0.0F, 1.0F, 0.0F);
            CLIENT.getBlockRenderManager().renderBlockAsEntity(leaf.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), m, pen.buffers(), FULL, OverlayTexture.DEFAULT_UV);
            m.pop();
            pen.buffers().draw();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            float light = 0.25F + 0.75F * gap;
            Light.plain(true, b -> {
                Matrix4f f = m.peek().getPositionMatrix();
                // it falls down the steps, and from their foot runs over the mist almost to the dream, wider and fainter
                double from = 1.0 - gap, mid0 = (from + 1.0) / 2.0, half = (1.0 - from) / 2.0;
                double[][] way = {{0.03, 0.006, 0.0, 1.0}, {0.25, -0.02, 0.02, 0.95}, {0.52, -0.245, 0.05, 0.85}, {0.78, -0.50, 0.08, 0.75}, {0.80, -0.036, 0.08, 0.72}, {1.3, -0.036, 0.20, 0.52}, {2.0, -0.036, 0.36, 0.30}, {2.8, -0.036, 0.54, 0.12},
                    {3.4, -0.036, 0.68, 0.0}};
                for (int k = 0; k + 1 < way.length; k++) {
                    if (k == 3) {
                        continue;
                    }
                    double[] p = way[k], q = way[k + 1];
                    float a0 = light * 0.55F * (float)p[3], a1 = light * 0.55F * (float)q[3];
                    // (evenly bright as wide as the gap, fading beyond it)
                    double[] xs = {-half - p[2] - 0.02, -half * 0.7, half * 0.7, half + p[2] + 0.02}, xt = {-half - q[2] - 0.02, -half * 0.7 - q[2] * 0.4, half * 0.7 + q[2] * 0.4, half + q[2] + 0.02};
                    xs[1] -= p[2] * 0.4;
                    xs[2] += p[2] * 0.4;
                    float[] thick = {0.0F, 1.0F, 1.0F, 0.0F};
                    for (int j = 0; j < 3; j++) {
                        Light.corner(b, f, mid0 + xs[j], p[1], p[0], 1.0F, 0.84F, 0.55F, a0 * thick[j]);
                        Light.corner(b, f, mid0 + xt[j], q[1], q[0], 1.0F, 0.84F, 0.55F, a1 * thick[j]);
                        Light.corner(b, f, mid0 + xt[j + 1], q[1], q[0], 1.0F, 0.84F, 0.55F, a1 * thick[j + 1]);
                        Light.corner(b, f, mid0 + xs[j + 1], p[1], p[0], 1.0F, 0.84F, 0.55F, a0 * thick[j + 1]);
                    }
                }
                // and a breath of it in the air before the gap
                for (int k = 0; k < 5; k++) {
                    double z = 0.02 + k * 0.05, spread = 0.02 + k * 0.045;
                    float a = light * 0.12F;
                    Light.corner(b, f, from - spread, 0.0, z, 1.0F, 0.86F, 0.6F, a);
                    Light.corner(b, f, 1.0 + spread * 0.4, 0.0, z, 1.0F, 0.86F, 0.6F, a);
                    Light.corner(b, f, 1.0 + spread * 0.4, 2.0, z, 1.0F, 0.86F, 0.6F, a * 0.2F);
                    Light.corner(b, f, from - spread, 2.0, z, 1.0F, 0.86F, 0.6F, a * 0.2F);
                }
            });
            m.pop();
            Vec3d mid = at.subtract(pen.eye()).add(0.0, K, 0.0);
            Light.glow(Light.HALO, b -> Light.facing(b, m.peek().getPositionMatrix(), mid, K * (1.5 + gap), 1.0F, 0.78F * (0.6F + 0.4F * w[1]), 0.45F, 0.16F + 0.30F * gap));
        }

        @Override
        Vec3d where(float delta) {
            return this.at().add(0.0, K, 0.0);
        }

        @Override
        float width() {
            return 14.0F;
        }

        @Override
        void close() {
            this.frame.close();
        }
    }

    // ------------------------------------------------------------------------------------------------ a line of people with lanterns goes along the edge of the sky

    static final class Walk extends View {
        private static final Identifier SKIN = Dreamrift.id("textures/entity/passerby.png");
        private static final double FAR = 108.0;
        private static final int MANY = 40;
        private static final float TALL = 4.3F;
        private final double angle = this.chance.nextDouble() * Math.PI * 2.0;
        private final int dir = this.chance.nextBoolean() ? 1 : -1;
        private PlayerEntityModel<AbstractClientPlayerEntity> model;
        /** When the last of them was waved to; the answer runs along the line from there. */
        private long waved = -10000L;
        private boolean swung;
        private Hum hum;

        Walk(Active a) {
            super(a);
        }

        private double place(int n, float delta) {
            // the line is longer than what is seen of it: it has no end
            double step = 3.1, go = (this.time() + delta) * 0.0135;
            return ((n * step - go) % (MANY * step) + MANY * step) % (MANY * step) - MANY * step / 2.0;
        }

        private Vec3d at(int n, float delta) {
            double t = this.angle + Math.toRadians(this.place(n, delta)) * this.dir;
            Vec3d o = out(this.heart(), t, FAR + Math.sin(n * 2.4) * 1.6);
            return new Vec3d(o.x, MIST - 0.6, o.z);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            this.hum = Hum.keep(this.hum, ModSounds.WONDER_WALK, Hum.towards(player.getEyePos(), out(this.heart(), this.angle, FAR)), 0.5F);
            boolean swings = player.handSwinging;
            if (swings && !this.swung && this.time() - this.waved > 260L) {
                Vec3d look = player.getRotationVec(1.0F), to = out(this.heart(), this.angle, FAR).subtract(player.getEyePos()).normalize();
                if (look.dotProduct(to) > 0.6) {
                    this.waved = this.time() + 14L;
                    Hum.once(ModSounds.WONDER_WALK_ANSWERS, player.getEyePos(), out(this.heart(), this.angle, FAR), 0.9F, 1.0F);
                    WonderClient.did(this);
                }
            }
            this.swung = swings;
        }

        /** How high the n-th holds its lantern: somebody has waved, and one after another they answer. */
        private float raised(int n, float delta) {
            float t = this.time() + delta - this.waved - (float)(this.place(n, delta) + 60.0) * 0.9F;
            return smooth(t / 12.0F) * (1.0F - smooth((t - 46.0F) / 18.0F));
        }

        @Override
        void sky(Pen pen) {
            if (this.model == null) {
                this.model = figure(null);
            }
            MatrixStack m = pen.matrices();
            WonderClient.haze(60.0F, 300.0F);
            RenderSystem.setShaderColor(0.40F, 0.34F, 0.52F, 1.0F);
            List<float[]> lights = new ArrayList<>();
            Vec3d e = pen.eye();
            for (int n = 0; n < MANY; n++) {
                Vec3d at = this.at(n, pen.delta());
                double deg = this.place(n, pen.delta()), edge = MANY * 3.1 / 2.0;
                float there = smooth((float)((edge - Math.abs(deg)) / 9.0));
                float stride = (this.time() + pen.delta()) * 0.105F + n * 1.9F, step = MathHelper.sin(stride), up = this.raised(n, pen.delta());
                float size = TALL * (n % 7 == 3 ? 0.62F : 0.92F + (n * 37 % 11) * 0.016F);
                double t = this.angle + Math.toRadians(deg) * this.dir;
                PlayerEntityModel<AbstractClientPlayerEntity> p = this.model;
                straight(p);
                p.head.setAngles(0.10F, up * 0.9F * this.dir, 0.0F);
                p.rightLeg.pitch = step * 0.55F;
                p.leftLeg.pitch = -step * 0.55F;
                p.leftArm.pitch = step * 0.35F;
                p.rightArm.setAngles(-1.0F - up * 1.75F + step * 0.05F, 0.0F, 0.06F + up * 0.1F);
                dress(p);
                pen.to(at.x, at.y - (1.0 - there) * 9.0, at.z);
                // they go along the ring, the way it is walked
                float yaw = (float)Math.toDegrees(-t) + (this.dir > 0 ? 180.0F : 0.0F);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
                m.translate(0.0F, Math.abs(MathHelper.cos(stride)) * 0.05F * size, 0.0F);
                m.scale(-0.9375F * size, -0.9375F * size, 0.9375F * size);
                m.translate(0.0F, -1.501F, 0.0F);
                p.render(m, pen.buffers().getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), FULL, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
                m.pop();
                // the lantern hangs from the hand: a little before them, higher when it is raised
                double lx = Math.cos(t), lz = Math.sin(t), fx = -lz * this.dir, fz = lx * this.dir;
                double fore = (0.75 - 0.45 * up) * size, high = (1.02 + up * 1.15) * size + Math.sin(stride) * 0.04;
                lights.add(new float[]{(float)(at.x + fx * fore - lx * 0.35 * size - e.x), (float)(at.y - (1.0 - there) * 9.0 + high - e.y), (float)(at.z + fz * fore - lz * 0.35 * size - e.z), there, size, up});
            }
            pen.buffers().draw();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            for (float[] l : lights) {
                m.push();
                m.translate(l[0], l[1], l[2]);
                float k = l[4] * 0.62F;
                m.scale(k, k, k);
                m.translate(-0.5F, -0.35F, -0.5F);
                CLIENT.getBlockRenderManager().renderBlockAsEntity(Blocks.LANTERN.getDefaultState(), m, pen.buffers(), FULL, OverlayTexture.DEFAULT_UV);
                m.pop();
            }
            pen.buffers().draw();
            Matrix4f f = m.peek().getPositionMatrix();
            Light.glow(Light.HALO, b -> {
                for (int n = 0; n < lights.size(); n++) {
                    float[] l = lights.get(n);
                    float flicker = 0.85F + 0.15F * MathHelper.sin((this.time() + pen.delta()) * 0.31F + n * 2.1F);
                    Light.facing(b, f, new Vec3d(l[0], l[1], l[2]), (2.3 + l[5] * 1.6) * flicker, 1.0F, 0.84F, 0.52F, l[3]);
                    Light.facing(b, f, new Vec3d(l[0], l[1], l[2]), (6.0 + l[5] * 4.0) * flicker, 1.0F, 0.56F, 0.22F, 0.55F * l[3]);
                }
            });
            Light.plain(true, b -> {
                // and each lies again on the mist beneath
                for (int n = 0; n < lights.size(); n++) {
                    float[] l = lights.get(n);
                    Light.ring(b, f, l[0], MIST + 0.15 - e.y, l[2], 1.0, 0.0, 0.0, 0.0, 5.0, 1.0F, 0.62F, 0.26F, 0.34F * l[3]);
                }
            });
        }

        @Override
        Vec3d where(float delta) {
            return out(this.heart(), this.angle, FAR).add(0.0, 5.0, 0.0);
        }

        @Override
        float width() {
            return 26.0F;
        }

        @Override
        int gaze() {
            return 50;
        }

        @Override
        void close() {
            if (this.hum != null) {
                this.hum.end();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ a ship sails by on the mist

    static final class Ship extends View {
        private static final int ROUND = 3000, TAKES = 2500;
        private static final double FROM = 330.0;
        private static final float SIZE = 1.75F;
        private final double angle = this.chance.nextDouble() * Math.PI * 2.0, aside = (this.chance.nextBoolean() ? 1.0 : -1.0) * (78.0 + this.chance.nextDouble() * 16.0);
        private final Miniature ship = Miniature.of(Drawn.ship(this.chance));

        Ship(Active a) {
            super(a);
        }

        private double way(float delta) {
            return ((this.time() + delta + 420.0) % ROUND) / TAKES;
        }

        private Vec3d at(double p, float delta) {
            Vec3d h = this.heart();
            double along = -FROM + 2.0 * FROM * p, c = Math.cos(this.angle), s = Math.sin(this.angle);
            // its way bends a little about the dream
            double off = this.aside * (1.0 + 0.5 * Math.pow(along / FROM, 2.0));
            return new Vec3d(h.x + c * along - s * off, MIST + 0.6 + Math.sin((this.time() + delta) * 0.031) * 0.7, h.z + s * along + c * off);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            double p = this.way(0.0F);
            int t = (int)Math.floorMod(this.time() + 420L, (long)ROUND);
            if (t == 700 || t == 1330 || t == 1900) {
                Hum.once(ModSounds.WONDER_SHIP, player.getEyePos(), this.at(p, 0.0F), 0.9F, 1.0F);
            }
        }

        @Override
        void sky(Pen pen) {
            double p = this.way(pen.delta());
            if (p > 1.0) {
                return;
            }
            Vec3d at = this.at(p, pen.delta()), next = this.at(p + 0.003, pen.delta());
            double heading = Math.atan2(next.z - at.z, next.x - at.x);
            float t = this.time() + pen.delta();
            MatrixStack m = pen.matrices();
            WonderClient.haze(80.0F, 400.0F);
            RenderSystem.setShaderColor(0.93F, 0.86F, 0.98F, 1.0F);
            pen.to(at);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)-Math.toDegrees(heading)));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(t * 0.031F + 0.9F) * 1.6F));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.sin(t * 0.023F) * 2.4F + 2.0F));
            m.scale(SIZE, SIZE, SIZE);
            m.translate(-0.5F, 0.0F, -0.5F);
            this.ship.draw(m, pen.projection());
            m.pop();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            Vec3d e = pen.eye(), o = at.subtract(e);
            double c = Math.cos(heading), s = Math.sin(heading);
            float[] w = DreamSky.warm();
            Matrix4f f = m.peek().getPositionMatrix();
            Light.plain(true, b -> {
                Light.ring(b, f, o.x, MIST + 0.4 - e.y, o.z, c, s, 31.0, 8.5, 5.0, w[0], w[1], w[2], 0.34F);
                // the wake
                for (int side = -1; side <= 1; side += 2) {
                    for (int k = 0; k < 8; k++) {
                        double l0 = 20.0 + k * 10.0, l1 = l0 + 10.0, w0 = 6.0 + k * 2.2, w1 = w0 + 2.2;
                        float q0 = 1.0F - k / 8.0F, q1 = 1.0F - (k + 1) / 8.0F, a0 = 0.17F * q0 * q0, a1 = 0.17F * q1 * q1;
                        double y = MIST + 0.35 - e.y;
                        // it fades to both sides
                        Light.corner(b, f, o.x - c * l0 - s * side * w0, y, o.z - s * l0 + c * side * w0, w[0], w[1], w[2], a0);
                        Light.corner(b, f, o.x - c * l1 - s * side * w1, y, o.z - s * l1 + c * side * w1, w[0], w[1], w[2], a1);
                        Light.corner(b, f, o.x - c * l1 - s * side * (w1 - 5.0), y, o.z - s * l1 + c * side * (w1 - 5.0), w[0], w[1], w[2], 0.0F);
                        Light.corner(b, f, o.x - c * l0 - s * side * (w0 - 5.0), y, o.z - s * l0 + c * side * (w0 - 5.0), w[0], w[1], w[2], 0.0F);
                        Light.corner(b, f, o.x - c * l0 - s * side * w0, y, o.z - s * l0 + c * side * w0, w[0], w[1], w[2], a0);
                        Light.corner(b, f, o.x - c * l1 - s * side * w1, y, o.z - s * l1 + c * side * w1, w[0], w[1], w[2], a1);
                        Light.corner(b, f, o.x - c * l1 - s * side * (w1 + 7.0), y, o.z - s * l1 + c * side * (w1 + 7.0), w[0], w[1], w[2], 0.0F);
                        Light.corner(b, f, o.x - c * l0 - s * side * (w0 + 7.0), y, o.z - s * l0 + c * side * (w0 + 7.0), w[0], w[1], w[2], 0.0F);
                    }
                }
            });
            Light.glow(Light.GLINT, b -> {
                Light.facing(b, f, o.add(-c * 28.5, 15.0, -s * 28.5), 9.0, 1.0F, 0.70F, 0.34F, 0.75F);
                Light.facing(b, f, o.add(-c * 22.0, 7.5, -s * 22.0), 12.0, 1.0F, 0.66F, 0.30F, 0.40F);
                Light.facing(b, f, o.add(c * 10.5, 54.0, s * 10.5), 6.0, 1.0F, 0.80F, 0.5F, 0.6F);
            });
        }

        @Override
        Vec3d where(float delta) {
            double p = this.way(delta);
            return p > 0.1 && p < 0.92 ? this.at(p, delta).add(0.0, 14.0, 0.0) : null;
        }

        @Override
        float width() {
            return 15.0F;
        }

        @Override
        void close() {
            this.ship.close();
        }
    }

    // ------------------------------------------------------------------------------------------------ a tree stars grow on

    static final class Tree extends View {
        private static final double FAR = 206.0;
        private static final float SIZE = 2.9F;
        /** How long a star takes to ripen. */
        private static final int RIPENS = 1500;
        private final double angle = this.chance.nextDouble() * Math.PI * 2.0;
        private final List<Vec3d> tips = new ArrayList<>();
        private final Miniature tree = Miniature.of(Drawn.tree(this.chance, this.tips));
        private final int[] offset;

        Tree(Active a) {
            super(a);
            Random r = new Random(a.seed + 5L);
            this.offset = new int[this.tips.size()];
            for (int i = 0; i < this.offset.length; i++) {
                this.offset[i] = r.nextInt(RIPENS);
            }
        }

        private Vec3d at() {
            Vec3d o = out(this.heart(), this.angle, FAR);
            return new Vec3d(o.x, MIST + 4.0, o.z);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            for (int i = 0; i < this.offset.length; i++) {
                if (Math.floorMod(this.time() + this.offset[i], (long)RIPENS) == RIPENS - 70 && i % 6 == 0) {
                    Hum.once(ModSounds.WONDER_TREE, player.getEyePos(), this.at().add(this.tips.get(i).multiply(SIZE)), 0.7F, 0.9F + this.chance.nextFloat() * 0.25F);
                }
            }
        }

        @Override
        void sky(Pen pen) {
            MatrixStack m = pen.matrices();
            Vec3d at = this.at();
            WonderClient.haze(90.0F, 420.0F);
            RenderSystem.setShaderColor(0.62F, 0.54F, 0.84F, 1.0F);
            pen.to(at);
            m.scale(SIZE, SIZE, SIZE);
            m.translate(-0.5F, 0.0F, -0.5F);
            this.tree.draw(m, pen.projection());
            m.pop();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            Matrix4f f = m.peek().getPositionMatrix();
            Vec3d o = at.subtract(pen.eye());
            float now = pen.delta();
            Light.glow(Light.GLINT, b -> {
                for (int i = 0; i < this.offset.length; i++) {
                    float t = Math.floorMod(this.time() + this.offset[i], (long)RIPENS) + now;
                    Vec3d p = o.add(this.tips.get(i).multiply(SIZE));
                    float ripe = Math.min(1.0F, t / (RIPENS - 70.0F)), size = 2.4F + 6.0F * ripe * ripe, twinkle = 0.75F + 0.25F * MathHelper.sin((this.time() + now) * 0.13F + i * 1.7F);
                    if (t > RIPENS - 70.0F) {
                        // ripe: it lets go and falls into the mist
                        float d = t - (RIPENS - 70.0F);
                        double drop = d * d * 0.045;
                        p = p.add(0.0, -drop, 0.0);
                        if (o.y + this.tips.get(i).y * SIZE - drop < MIST - pen.eye().y) {
                            continue;
                        }
                        for (int k = 1; k <= 5; k++) {
                            Light.facing(b, f, p.add(0.0, k * d * 0.09, 0.0), size * (1.0 - k * 0.15), 1.0F, 0.88F, 0.62F, 0.30F * (1.0F - k * 0.17F));
                        }
                    }
                    float warm = i % 3 / 3.0F;
                    Light.facing(b, f, p, size * twinkle, 1.0F, 0.86F + 0.1F * warm, 0.58F + 0.4F * warm, 0.35F + 0.65F * ripe);
                }
            });
        }

        @Override
        Vec3d where(float delta) {
            return this.at().add(0.0, 34.0 * SIZE, 0.0);
        }

        @Override
        float width() {
            return 22.0F;
        }

        @Override
        void close() {
            this.tree.close();
        }
    }

    // ------------------------------------------------------------------------------------------------ the same dream hangs overhead, the other way up, and in it one goes about

    static final class Over extends View {
        /** How high over the ground of the dream the ground of the other lies. */
        private static final double HIGH = 74.0;
        private Miniature now, next;

        Over(Active a) {
            super(a);
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            if (this.next == null && this.age > 20 && (this.now == null || this.age % 900 == 0)) {
                this.next = Miniature.of(world, BlockPos.ofFloored(this.heart()), DreamWorld.EDGE + 6, 20, 34);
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
        }

        @Override
        void sky(Pen pen) {
            ClientPlayerEntity player = CLIENT.player;
            if (this.now == null || player == null) {
                return;
            }
            MatrixStack m = pen.matrices();
            Vec3d h = this.heart();
            WonderClient.haze(70.0F, 300.0F);
            RenderSystem.setShaderColor(0.88F, 0.84F, 1.0F, 1.0F);
            float in = smooth((this.age - 30) / 80.0F);
            pen.to(h.x, DreamWorld.BASE_Y + HIGH + (1.0F - in) * 60.0F, h.z);
            // turned over about the line that runs along x
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
            m.push();
            m.translate(-0.5F, 0.0F, -0.5F);
            this.now.draw(m, pen.projection());
            m.pop();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            // and there one is, doing what one does
            Vec3d at = player.getLerpedPos(pen.delta());
            WonderClient.show(player, at.x - h.x, at.y - DreamWorld.BASE_Y, at.z - h.z, pen, 1.0F);
            m.pop();
            pen.buffers().draw();
        }

        @Override
        Vec3d where(float delta) {
            Vec3d eye = CLIENT.player == null ? null : CLIENT.player.getEyePos(), h = this.heart();
            if (this.now == null || eye == null) {
                return null;
            }
            return new Vec3d(eye.x + (h.x - eye.x) * 0.5, DreamWorld.BASE_Y + HIGH, eye.z + (h.z - eye.z) * 0.5);
        }

        @Override
        float width() {
            return 30.0F;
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

    // ------------------------------------------------------------------------------------------------ the mist has its tides

    static final class Tide extends View {
        private Hum hum;

        Tide(Active a) {
            super(a);
        }

        private double level(float delta) {
            long t = this.time();
            double a = Wonders.tide(t), b = Wonders.tide(t + 1L);
            return a + (b - a) * delta;
        }

        @Override
        void tick(ClientWorld world, ClientPlayerEntity player) {
            double level = this.level(0.0F);
            float loud = smooth(MIST + 6.0, DreamWorld.BASE_Y - 6.0, level) * 0.7F;
            this.hum = Hum.keep(this.hum, ModSounds.WONDER_TIDE, new Vec3d(player.getX(), Math.min(level, player.getY()), player.getZ()), loud);
        }

        @Override
        void light(Pen pen) {
            double level = this.level(pen.delta());
            float there = smooth(MIST + 0.5, MIST + 4.0, level);
            if (there < 0.01F) {
                return;
            }
            Vec3d e = pen.eye();
            float[][] c = DreamSky.mistColours();
            float t = CLIENT.world.getTime() % 100000L + pen.delta();
            Matrix4f f = pen.matrices().peek().getPositionMatrix();
            // several sheets, one under another: what lies deep in it is lost the more the deeper it lies
            double[] deep = {8.0, 5.4, 3.4, 1.9, 0.8, 0.0};
            boolean under = e.y < level;
            Light.cover(Light.MIST, b -> {
                for (int n = 0; n < deep.length; n++) {
                    int k = under ? deep.length - 1 - n : n;
                    float tile = 38.0F + k * 13.0F, thick = (k == deep.length - 1 ? 0.62F : 0.50F) * there;
                    double y = level - deep[k] - e.y;
                    sheet(b, f, e, y, tile, t * (k % 2 == 0 ? 0.0009F : -0.0007F), c[k % 2], thick, t, k);
                }
            });
        }

        private static void sheet(net.minecraft.client.render.BufferBuilder b, Matrix4f f, Vec3d e, double y, float tile, float drift, float[] c, float thick, float t, int k) {
            double[] radius = {0.0, 6.0, 13.0, 22.0, 34.0, 52.0, 80.0, 130.0, 210.0};
            int seg = 36;
            for (int r = 0; r + 1 < radius.length; r++) {
                float a0 = thick * (1.0F - smooth((float)((radius[r] - 60.0) / 150.0))), a1 = thick * (1.0F - smooth((float)((radius[r + 1] - 60.0) / 150.0)));
                for (int s = 0; s < seg; s++) {
                    double t0 = Math.PI * 2.0 * s / seg, t1 = Math.PI * 2.0 * (s + 1) / seg;
                    drop(b, f, e, Math.cos(t0) * radius[r], y, Math.sin(t0) * radius[r], tile, drift, c, a0, t, k);
                    drop(b, f, e, Math.cos(t0) * radius[r + 1], y, Math.sin(t0) * radius[r + 1], tile, drift, c, a1, t, k);
                    drop(b, f, e, Math.cos(t1) * radius[r + 1], y, Math.sin(t1) * radius[r + 1], tile, drift, c, a1, t, k);
                    drop(b, f, e, Math.cos(t1) * radius[r], y, Math.sin(t1) * radius[r], tile, drift, c, a0, t, k);
                }
            }
        }

        private static void drop(net.minecraft.client.render.BufferBuilder b, Matrix4f f, Vec3d e, double x, double y, double z, float tile, float drift, float[] c, float a, float t, int k) {
            double wx = x + e.x, wz = z + e.z, wave = Math.sin(wx * 0.11 + t * 0.045 + k) * 0.32 + Math.sin(wz * 0.17 - t * 0.037) * 0.24;
            float lit = 1.0F + (float)wave * 0.22F;
            b.vertex(f, (float)x, (float)(y + wave), (float)z).texture((float)(wx % (tile * 8.0F) / tile) + drift, (float)(wz % (tile * 8.0F) / tile) + drift * 0.7F)
                .color(Math.min(1.0F, c[0] * lit), Math.min(1.0F, c[1] * lit), Math.min(1.0F, c[2] * lit), a).next();
        }

        @Override
        Vec3d where(float delta) {
            ClientPlayerEntity p = CLIENT.player;
            double level = this.level(delta);
            if (p == null || level < DreamWorld.BASE_Y - 14) {
                return null;
            }
            Vec3d look = p.getRotationVec(1.0F);
            double l = Math.max(0.2, look.horizontalLength());
            return new Vec3d(p.getX() + look.x / l * 30.0, level, p.getZ() + look.z / l * 30.0);
        }

        @Override
        float width() {
            return 28.0F;
        }

        @Override
        void close() {
            if (this.hum != null) {
                this.hum.end();
            }
        }
    }
}
