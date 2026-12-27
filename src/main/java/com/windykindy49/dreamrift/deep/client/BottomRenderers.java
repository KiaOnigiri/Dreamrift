package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Post;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import com.windykindy49.dreamrift.deep.client.model.SmallModels;
import com.windykindy49.dreamrift.deep.client.model.StatueModels;
import com.windykindy49.dreamrift.deep.client.model.TrainModel;
import com.windykindy49.dreamrift.deep.entity.StatueEntity;
import com.windykindy49.dreamrift.deep.entity.TearEntity;
import com.windykindy49.dreamrift.deep.entity.ThoughtEntity;
import com.windykindy49.dreamrift.deep.entity.TrainEntity;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** How those of the last two layers are drawn who are neither the moth nor the lid: the ones who wait, their train, a thought, a tear, the bells. */
final class BottomRenderers {
    /** The seven bells, each a model of its own; they swing, so they are no part of the ground. */
    static final Identifier[] RUNGS = new Identifier[7];

    static {
        for (int i = 0; i < RUNGS.length; i++) {
            RUNGS[i] = Dreamrift.id("block/deep_lullaby_" + i);
        }
    }

    private BottomRenderers() {
    }

    private static Identifier skin(String name) {
        return DeepClient.picture("entity/deep/" + name);
    }

    // ---- those who wait
    static final class Statue extends EntityRenderer<StatueEntity> {
        private static final String[] WHO = {"girl", "fisher", "woman", "lamplighter", "postman"};
        private final ModelPart[] parts = new ModelPart[5], heads = new ModelPart[5];
        private final ModelPart kite;
        private final PlayerEntityModel<AbstractClientPlayerEntity> wide, slim;

        Statue(EntityRendererFactory.Context context) {
            super(context);
            net.minecraft.client.render.entity.model.EntityModelLayer[] layers = {StatueModels.GIRL, StatueModels.FISHER, StatueModels.WOMAN, StatueModels.LAMPLIGHTER, StatueModels.POSTMAN};
            for (int i = 0; i < 5; i++) {
                this.parts[i] = context.getPart(layers[i]);
                this.heads[i] = this.parts[i].getChild(i == 2 ? "coat" : "body").getChild("head");
            }
            this.kite = context.getPart(StatueModels.KITE);
            this.wide = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false);
            this.slim = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER_SLIM), true);
            this.shadowRadius = 0.4F;
        }

        @Override
        public Identifier getTexture(StatueEntity one) {
            return skin("statue_" + WHO[MathHelper.clamp(one.who(), 0, 4)] + "_white");
        }

        @Override
        public void render(StatueEntity one, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            float woken = one.woken(delta), t = one.age + delta, no = one.noes <= 0 ? 0.0F : MathHelper.sin((26.0F - one.noes + delta) * 0.55F) * Math.min(1.0F, one.noes / 8.0F);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - one.getYaw()));
            // whoever comes to themselves gives a start, and then a sigh
            float stir = woken > 0.0F ? 0.02F * MathHelper.sin(t * 1.4F) * Math.max(0.0F, 1.0F - woken * 2.0F) : 0.0F;
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(stir));
            matrices.scale(-1.0F, -1.0F, 1.0F);
            matrices.translate(0.0F, -1.501F, 0.0F);
            if (one.who() == Post.SELF || one.face() >= 0) {
                this.self(one, matrices, to, light, woken, no);
            } else {
                this.other(one, matrices, to, light, woken, no, t);
            }
            matrices.pop();
            super.render(one, yaw, delta, matrices, to, light);
        }

        /** White as one finds them; and as they remember who they are the colours come through the white, from the feet up to the eyes. */
        private void other(StatueEntity one, MatrixStack matrices, VertexConsumerProvider to, int light, float woken, float no, float t) {
            int who = MathHelper.clamp(one.who(), 0, 4);
            ModelPart part = this.parts[who], head = this.heads[who];
            head.resetTransform();
            head.yaw += 0.34F * no;
            head.pitch += woken > 0.0F ? 0.10F * MathHelper.sin(Math.min(1.0F, woken * 1.6F) * 3.1416F) : 0.0F;
            Identifier white = skin("statue_" + WHO[who] + "_white"), own = skin("statue_" + WHO[who]);
            float in = MathHelper.clamp(woken * 1.5F, 0.0F, 1.0F), out = 1.0F - MathHelper.clamp((woken - 0.72F) / 0.28F, 0.0F, 1.0F);
            if (in < 1.0F) {
                part.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(white)), light, SNOW);
            }
            if (in > 0.0F) {
                part.render(matrices, to.getBuffer(RenderLayer.getEntityTranslucent(own)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, in * out);
            }
            if (who == Post.GIRL) {
                // the kite stands over her as if there were a wind; there is none, and it does not stir until she remembers one
                matrices.push();
                matrices.translate(-7.5F / 16.0F, -1.4F / 16.0F, -3.4F / 16.0F);
                float sway = woken * 0.22F;
                matrices.multiply(RotationAxis.POSITIVE_X.rotation(-0.42F + sway * MathHelper.sin(t * 0.21F)));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotation(-0.10F + sway * MathHelper.sin(t * 0.16F + 1.0F)));
                ModelPart tail = this.kite.getChild("tail");
                tail.resetTransform();
                tail.roll = 0.16F + sway * 2.0F * MathHelper.sin(t * 0.3F);
                this.kite.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(in > 0.5F ? skin("statue_kite") : skin("statue_kite_white"))), light, in > 0.5F ? OverlayTexture.DEFAULT_UV : SNOW);
                matrices.pop();
            }
        }

        /** The overlay that turns things white before they burst does for snow as well: whichever side of them one sees, they are the lightest there is on the plain. */
        private static final int SNOW = OverlayTexture.getUv(0.42F, false);

        /** Oneself, or whoever let one of them stand behind them: the same face, with nothing in it but snow. */
        private void self(StatueEntity one, MatrixStack matrices, VertexConsumerProvider to, int light, float woken, float no) {
            MinecraftClient client = MinecraftClient.getInstance();
            Entity whose = one.who() == Post.SELF ? client.player : one.getWorld().getEntityById(one.face());
            if (!(whose instanceof AbstractClientPlayerEntity p)) {
                this.other(one, matrices, to, light, woken, no, one.age);
                return;
            }
            PlayerEntityModel<AbstractClientPlayerEntity> model = p.getModel().equals("slim") ? this.slim : this.wide;
            matrices.scale(0.9375F, 0.9375F, 0.9375F);
            matrices.translate(0.0F, 0.10F, 0.0F);
            model.setVisible(true);
            model.child = false;
            model.sneaking = false;
            model.riding = false;
            model.handSwingProgress = 0.0F;
            for (ModelPart part : new ModelPart[]{model.head, model.hat, model.body, model.jacket, model.rightArm, model.rightSleeve, model.leftArm, model.leftSleeve, model.rightLeg, model.rightPants, model.leftLeg, model.leftPants}) {
                part.resetTransform();
            }
            model.head.yaw = model.hat.yaw = 0.34F * no;
            model.rightArm.roll = model.rightSleeve.roll = 0.06F;
            model.leftArm.roll = model.leftSleeve.roll = -0.06F;
            float out = 1.0F - MathHelper.clamp((woken - 0.72F) / 0.28F, 0.0F, 1.0F);
            Identifier skin = woken > 0.35F ? p.getSkinTexture() : com.windykindy49.dreamrift.client.wonder.Skins.asleep(p.getSkinTexture());
            VertexConsumer b = to.getBuffer(out < 1.0F ? RenderLayer.getEntityTranslucent(skin) : RenderLayer.getEntityCutoutNoCull(skin));
            // (the overlay that turns things white before they burst does for snow as well)
            model.render(matrices, b, light, OverlayTexture.getUv(1.0F - MathHelper.clamp(woken * 1.5F, 0.0F, 1.0F), false), 1.0F, 1.0F, 1.0F, out);
        }

        @Override
        protected boolean hasLabel(StatueEntity one) {
            return false;
        }
    }

    // ---- the train
    static final class Train extends EntityRenderer<TrainEntity> {
        private static final Identifier SKIN = skin("train"), GLOW = skin("train_glow"), WHO = skin("train_who");
        /** Behind which window each of them sits. */
        private static final int[] SEAT = {5, 3, 1, 6, 2, 4};
        private final TrainModel model;

        Train(EntityRendererFactory.Context context) {
            super(context);
            this.model = new TrainModel(context.getPart(TrainModel.LAYER));
        }

        @Override
        public Identifier getTexture(TrainEntity train) {
            return SKIN;
        }

        @Override
        public boolean shouldRender(TrainEntity train, Frustum frustum, double x, double y, double z) {
            return train.shouldRender(train.squaredDistanceTo(x, y, z));
        }

        @Override
        public void render(TrainEntity train, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            float run = (float)MathHelper.lerp(delta, train.prevRun, train.run), t = train.age + delta, goes = train.goes() > 0 ? 1.0F : 0.0F;
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - train.getYaw()));
            matrices.scale(-1.0F, -1.0F, 1.0F);
            matrices.translate(0.0F, -1.501F, 0.0F);
            this.model.pose(run);
            this.model.root().render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV);
            float lamp = 0.90F + 0.06F * MathHelper.sin(t * 0.13F) + 0.04F * MathHelper.sin(t * 0.61F);
            this.model.root().render(matrices, to.getBuffer(RenderLayer.getEyes(GLOW)), 0xF000F0, OverlayTexture.DEFAULT_UV, lamp * 0.75F, lamp * 0.72F, lamp * 0.62F, 1.0F);
            // whoever has got in sits behind the glass, on whichever side of it one stands
            VertexConsumer b = to.getBuffer(RenderLayer.getEntityTranslucent(WHO));
            Matrix4f m = matrices.peek().getPositionMatrix();
            Matrix3f n = matrices.peek().getNormalMatrix();
            for (int who = 0; who < SEAT.length; who++) {
                float a = Math.min(1.0F, train.since[who] / 30.0F);
                if (a <= 0.0F) {
                    continue;
                }
                float nod = 0.25F * MathHelper.sin(t * 0.05F + who * 2.0F) + goes * 0.3F * MathHelper.sin(t * 0.7F + who), z = TrainModel.FIRST + SEAT[who] * TrainModel.NEXT, u0 = who * 13.0F / 78.0F, u1 = (who + 1) * 13.0F / 78.0F;
                for (int side = 0; side < 2; side++) {
                    float x = (side == 0 ? 1.0F : -1.0F) * (TrainModel.SIDE + 0.06F) / 16.0F, z0 = (z - 6.5F) / 16.0F, z1 = (z + 6.5F) / 16.0F, y0 = (TrainModel.WINDOW_Y - 6.5F + Math.max(0.0F, nod)) / 16.0F, y1 = (TrainModel.WINDOW_Y + 6.5F) / 16.0F, k = side == 0 ? 1.0F : -1.0F;
                    b.vertex(m, x, y1, z0).color(1.0F, 1.0F, 1.0F, a).texture(u0, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, k, 0.0F, 0.0F).next();
                    b.vertex(m, x, y1, z1).color(1.0F, 1.0F, 1.0F, a).texture(u1, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, k, 0.0F, 0.0F).next();
                    b.vertex(m, x, y0, z1).color(1.0F, 1.0F, 1.0F, a).texture(u1, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, k, 0.0F, 0.0F).next();
                    b.vertex(m, x, y0, z0).color(1.0F, 1.0F, 1.0F, a).texture(u0, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, k, 0.0F, 0.0F).next();
                }
            }
            matrices.pop();
            this.steams(train, goes);
            super.render(train, yaw, delta, matrices, to, light);
        }

        private int last;

        /** What comes out of its chimney, a puff with each breath; when it goes, one with every stroke. */
        private void steams(TrainEntity train, float goes) {
            if (train.age == this.last || MinecraftClient.getInstance().isPaused()) {
                return;
            }
            this.last = train.age;
            Vec3d ahead = Vec3d.fromPolar(0.0F, train.getYaw()), at = train.getPos().add(ahead.multiply(14.4)).add(0.0, 4.4, 0.0);
            boolean puff = goes > 0.0F ? train.age % 7 < 3 : train.age % 90 < 14;
            for (int i = 0; puff && i < 2; i++) {
                train.getWorld().addParticle(net.minecraft.particle.ParticleTypes.CLOUD, true, at.x + (train.getWorld().random.nextDouble() - 0.5) * 0.4, at.y, at.z + (train.getWorld().random.nextDouble() - 0.5) * 0.4, 0.0, goes > 0.0F ? 0.16 : 0.07, 0.0);
            }
        }

        @Override
        protected boolean hasLabel(TrainEntity train) {
            return false;
        }
    }

    // ---- a thought
    static final class Thought extends EntityRenderer<ThoughtEntity> {
        private static final Identifier SKIN = skin("thought");
        private static final String[] SIDES = {"_left", "_right"};
        private final ModelPart root, body, iris, lid;

        Thought(EntityRendererFactory.Context context) {
            super(context);
            this.root = context.getPart(SmallModels.THOUGHT);
            this.body = this.root.getChild("body");
            this.iris = this.body.getChild("iris");
            this.lid = this.body.getChild("lid");
        }

        @Override
        public Identifier getTexture(ThoughtEntity one) {
            return SKIN;
        }

        @Override
        public void render(ThoughtEntity one, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            float t = one.age + delta + one.getId() * 3.1F, d = MathHelper.lerp(delta, one.prevDrowsy, one.drowsy);
            this.root.traverse().forEach(ModelPart::resetTransform);
            float beat = MathHelper.sin(t * (1.15F - 0.9F * d)) * (0.75F - 0.45F * d);
            for (int s = 0; s < 2; s++) {
                float sg = s == 0 ? 1.0F : -1.0F;
                ModelPart wing = this.body.getChild("wing" + SIDES[s]);
                wing.roll = sg * (-0.15F - beat + 0.5F * d);
                wing.getChild("tip" + SIDES[s]).roll = sg * (0.30F * MathHelper.sin(t * 1.15F - 0.9F) * (1.0F - d) + 0.25F * d);
                this.body.getChild("hind" + SIDES[s]).roll = sg * (0.05F - beat * 0.7F + 0.4F * d);
                this.body.getChild("feeler" + SIDES[s]).pitch += 0.10F * MathHelper.sin(t * 0.3F + s);
            }
            this.body.pivotY += beat * 1.3F;
            this.iris.pivotX += 0.7F * MathHelper.sin(t * 0.13F);
            float blink = one.age % 61 < 4 ? 0.8F : 0.0F;
            this.lid.yScale = Math.max(0.15F, Math.max(blink, d));
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - MathHelper.lerpAngleDegrees(delta, one.prevYaw, one.getYaw())));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-MathHelper.lerp(delta, one.prevPitch, one.getPitch()) * 0.6F));
            matrices.scale(-1.0F, -1.0F, 1.0F);
            matrices.translate(0.0F, -1.501F, 0.0F);
            this.root.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.getUv(0.0F, one.hurtTime > 0 || one.deathTime > 0));
            matrices.pop();
            if (d < 0.5F && this.dispatcher.getSquaredDistanceToCamera(one) < 144.0) {
                this.says(one, matrices, to);
            }
            super.render(one, yaw, delta, matrices, to, light);
        }

        /** What it says over and over, small and grey, over its head. */
        private void says(ThoughtEntity one, MatrixStack matrices, VertexConsumerProvider to) {
            TextRenderer font = this.getTextRenderer();
            List<OrderedText> lines = font.wrapLines(Text.translatable("thought.dreamrift.deep." + one.line()), 110);
            matrices.push();
            matrices.translate(0.0F, one.getHeight() + 0.42F, 0.0F);
            matrices.multiply(this.dispatcher.getRotation());
            float size = 0.0145F;
            matrices.scale(-size, -size, size);
            int y = -lines.size() * 10;
            for (OrderedText line : lines) {
                font.draw(line, -font.getWidth(line) / 2.0F, y, 0xE8D8D2E0, false, matrices.peek().getPositionMatrix(), to, TextRenderer.TextLayerType.NORMAL, 0x40100C18, 0xF000F0);
                y += 10;
            }
            matrices.pop();
        }

        @Override
        protected boolean hasLabel(ThoughtEntity one) {
            return false;
        }
    }

    // ---- a tear
    static final class Tear extends EntityRenderer<TearEntity> {
        private static final Identifier SKIN = skin("tear");
        private final ModelPart root;

        Tear(EntityRendererFactory.Context context) {
            super(context);
            this.root = context.getPart(SmallModels.TEAR);
        }

        @Override
        public Identifier getTexture(TearEntity tear) {
            return SKIN;
        }

        @Override
        public void render(TearEntity tear, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            float t = tear.age + delta, s = 0.30F + 0.70F * tear.full(), wobble = 0.045F * MathHelper.sin(t * 0.16F);
            matrices.push();
            matrices.translate(0.0F, tear.getHeight() / 2.0F, 0.0F);
            // in it there is somebody's dream, quite small, as in a drop everything is that is about it
            matrices.push();
            float in = 0.95F * s;
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 0.7F));
            matrices.scale(in, in, in);
            matrices.translate(-0.5F, -0.5F, -0.5F);
            BlockState dream = DeepThings.DREAM.getDefaultState().with(AnchorBlocks.Dream.KIND, Math.floorMod(tear.getId(), 8));
            MinecraftClient.getInstance().getBlockRenderManager().getModelRenderer().render(matrices.peek(), to.getBuffer(RenderLayers.getEntityBlockLayer(dream, false)), dream, MinecraftClient.getInstance().getBlockRenderManager().getModel(dream), 1.0F,
                1.0F, 1.0F, 0xF000F0, OverlayTexture.DEFAULT_UV);
            matrices.pop();
            matrices.scale(-s * (1.0F + wobble), -s * (1.0F - wobble), s * (1.0F + wobble));
            this.root.render(matrices, to.getBuffer(RenderLayer.getEntityTranslucent(SKIN)), Math.max(light & 0xFFFF, 0xC0) | light & 0xFFFF0000, OverlayTexture.DEFAULT_UV);
            matrices.pop();
            super.render(tear, yaw, delta, matrices, to, light);
        }
    }

    // ---- the bells of the lullaby
    static final class Rung implements BlockEntityRenderer<BottomBlocks.Rung> {
        Rung(BlockEntityRendererFactory.Context context) {
        }

        @Override
        public void render(BottomBlocks.Rung bell, float delta, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay) {
            BlockState state = bell.getCachedState();
            if (!(state.getBlock() instanceof BottomBlocks.LullabyBell)) {
                return;
            }
            BakedModel model = MinecraftClient.getInstance().getBakedModelManager().getModel(RUNGS[state.get(BottomBlocks.LullabyBell.SIGN)]);
            if (model == null) {
                return;
            }
            float a = (bell.age + delta) * 0.62F, swing = bell.swing * 0.42F * MathHelper.sin(a);
            matrices.push();
            // it hangs by its ring, and swings about that
            matrices.translate(0.5F, 1.0F, 0.5F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(swing));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(swing * 0.35F));
            matrices.translate(-0.5F, -1.0F, -0.5F);
            MinecraftClient.getInstance().getBlockRenderManager().getModelRenderer().render(matrices.peek(), to.getBuffer(TexturedRenderLayers.getEntityCutout()), state, model, 1.0F, 1.0F, 1.0F, light, overlay);
            matrices.pop();
        }
    }
}
