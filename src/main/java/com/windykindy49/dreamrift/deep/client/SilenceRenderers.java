package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.client.model.AnglerModel;
import com.windykindy49.dreamrift.deep.client.model.GoldfishModel;
import com.windykindy49.dreamrift.deep.client.model.PassingModel;
import com.windykindy49.dreamrift.deep.entity.AnglerEntity;
import com.windykindy49.dreamrift.deep.entity.GoldfishEntity;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
import com.windykindy49.dreamrift.deep.entity.SparkEntity;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector4f;

/** Those who live in the Silence, as far as there is light to see them by. */
final class SilenceRenderers {
    private SilenceRenderers() {
    }

    private static Identifier skin(String name) {
        return DeepClient.picture("entity/deep/" + name);
    }

    // ---- the Angler
    static final class Angler extends MobEntityRenderer<AnglerEntity, AnglerModel> {
        private static final Identifier SKIN = skin("angler");

        Angler(EntityRendererFactory.Context context) {
            super(context, new AnglerModel(context.getPart(AnglerModel.LAYER)), 0.0F);
        }

        @Override
        public Identifier getTexture(AnglerEntity one) {
            return SKIN;
        }

        @Override
        protected void scale(AnglerEntity one, MatrixStack matrices, float delta) {
            matrices.scale(2.0F, 2.0F, 2.0F);
        }

        @Override
        protected float getLyingAngle(AnglerEntity one) {
            return 0.0F;                                                     // it sinks where it lies
        }

        @Override
        protected boolean hasLabel(AnglerEntity one) {
            return false;                                                    // it is not going to say who it is
        }
    }

    // ---- the one who goes by
    static final class Passing extends EntityRenderer<PassingEntity> {
        private static final Identifier SKIN = skin("passing"), EYE = skin("passing_eye");
        private static final float SIZE = 4.0F;
        /** The lights along its side, a row of them on each link of its back: where the first of them is, and how far from one to the next, in texels. */
        private static final float FIRST = 6.0F, NEXT = 10.0F;
        private static final float[] HALF = {12.6F, 11.6F, 9.1F, 6.1F, 3.1F}, LONG = {32.0F, 30.0F, 28.0F, 24.0F, 12.0F}, HIGH = {-2.0F, -1.6F, -1.4F, -1.0F, -0.4F};
        private final PassingModel model;

        Passing(EntityRendererFactory.Context context) {
            super(context);
            this.model = new PassingModel(context.getPart(PassingModel.LAYER));
        }

        @Override
        public Identifier getTexture(PassingEntity one) {
            return SKIN;
        }

        @Override
        public boolean shouldRender(PassingEntity one, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
            return one.shouldRender(one.squaredDistanceTo(x, y, z));
        }

        @Override
        public void render(PassingEntity one, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            float age = one.age + delta;
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - one.getYaw()));
            matrices.scale(-SIZE, -SIZE, SIZE);
            matrices.translate(0.0F, -1.501F, 0.0F);
            this.model.setAngles(one, 0.0F, 0.0F, age, 0.0F, 0.0F);
            this.model.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            this.eyes(one, matrices, delta, age);
            this.lights(matrices, age);
            matrices.pop();
        }

        /** An eye as large as a man on each side of its head. It looks ahead; if it has noticed somebody it turns to them, and widens, and there they are in it, quite small. */
        private void eyes(PassingEntity one, MatrixStack matrices, float delta, float age) {
            float heeds = MathHelper.lerp(delta, one.prevHeeds, one.heeds);
            matrices.push();
            this.model.head().rotate(matrices);
            for (int side = 0; side < 2; side++) {
                float s = side == 0 ? 1.0F : -1.0F;
                matrices.push();
                matrices.translate(s * (PassingModel.EYE_X + 0.15F) / 16.0F, PassingModel.EYE_Y / 16.0F, PassingModel.EYE_Z / 16.0F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * 90.0F));
                // whither it looks, laid flat upon the side of its head
                float lx = -0.18F * s, ly = 0.02F * MathHelper.sin(age * 0.05F);
                Entity whom = one.looks() < 0 ? null : one.getWorld().getEntityById(one.looks());
                if (whom != null) {
                    Vec3d ahead = Vec3d.fromPolar(0.0F, one.getYaw()), eye = one.getLerpedPos(delta).subtract(ahead.multiply(PassingModel.EYE_Z / 4.0)).add(0.0, 1.9, 0.0);
                    Vec3d way = whom.getLerpedPos(delta).add(0.0, whom.getStandingEyeHeight(), 0.0).subtract(eye);
                    double far = Math.max(0.1, way.length());
                    lx = MathHelper.lerp(heeds, lx, MathHelper.clamp((float)(-way.dotProduct(ahead) / far) * 0.75F * s, -0.55F, 0.55F));
                    ly = MathHelper.lerp(heeds, ly, MathHelper.clamp((float)(-way.y / far) * 0.75F, -0.45F, 0.45F));
                }
                float blink = MathHelper.clamp(MathHelper.abs(MathHelper.sin(age * 0.013F)) * 26.0F, 0.06F, 1.0F);
                Sparks.lay(matrices, EYE, 0.0F, 0.0F, 0.0F, 0.245F, 0.245F * blink, 0.0F, 0.0F, 0.5F, 1.0F, 14.0F);
                float wide = 0.105F + 0.045F * heeds;
                Sparks.lay(matrices, EYE, lx * 0.16F, ly * 0.16F * blink, -0.004F, wide, wide * blink, 0.5F, 0.0F, 0.75F, 0.5F, 14.0F);
                if (heeds > 0.05F) {
                    Sparks.lay(matrices, EYE, lx * 0.16F, ly * 0.16F * blink, -0.008F, wide * 0.62F, wide * 0.62F * blink, 0.75F, 0.0F, 1.0F, 0.5F, 14.0F / Math.max(0.05F, heeds) * heeds);
                }
                matrices.pop();
            }
            matrices.pop();
        }

        /** Along its side runs a row of small lights, as of windows in which people are still up. From far off that is all there is of it. */
        private void lights(MatrixStack matrices, float age) {
            matrices.push();
            ModelPart[] back = this.model.back();
            int n = 0;
            for (int i = 0; i < back.length; i++) {
                back[i].rotate(matrices);
                for (float z = FIRST; z < LONG[i]; z += NEXT) {
                    n++;
                    float dim = 0.55F + 0.25F * MathHelper.sin(age * 0.04F - n * 0.5F);
                    for (int side = -1; side <= 1; side += 2) {
                        Vector4f p = matrices.peek().getPositionMatrix().transform(new Vector4f(side * (HALF[i] + 0.25F) / 16.0F, HIGH[i] / 16.0F, z / 16.0F, 1.0F));
                        // (those on the far side are behind its body, and the body hides them)
                        Sparks.light(p.x, p.y, p.z, 0.115F, 0xFFD9A0, dim, 110.0F, false);
                    }
                }
            }
            matrices.pop();
        }
    }

    // ---- a spark, and what it is from near by
    static final class Spark extends EntityRenderer<SparkEntity> {
        Spark(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(SparkEntity spark) {
            return net.minecraft.client.texture.SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
        }

        @Override
        public boolean shouldRender(SparkEntity spark, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
            return spark.shouldRender(spark.squaredDistanceTo(x, y, z));
        }

        @Override
        public void render(SparkEntity spark, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            MinecraftClient client = MinecraftClient.getInstance();
            float far = (float)Math.sqrt(this.dispatcher.getSquaredDistanceToCamera(spark)), age = spark.age + delta;
            Vector4f p = matrices.peek().getPositionMatrix().transform(new Vector4f(0.0F, spark.getHeight() / 2.0F, 0.0F, 1.0F));
            if (spark.waits()) {
                Sparks.own(p.x, p.y, p.z, age * 0.09F);
            } else {
                Sparks.far(p.x, p.y, p.z, spark.getId() * 0.7F + age * 0.11F, 1.0F);
            }
            float there = MathHelper.clamp((Sparks.TURNS + 1.5F - far) / 3.0F, 0.0F, 1.0F);
            if (there <= 0.0F || spark.what().isEmpty()) {
                return;
            }
            // near by there is a thing in the light, and it turns a little, as things do that hang in water
            matrices.push();
            matrices.translate(0.0F, spark.getHeight() / 2.0F + 0.04F * MathHelper.sin(age * 0.06F), 0.0F);
            matrices.scale(there, there, there);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 1.1F));
            matrices.scale(1.1F, 1.1F, 1.1F);
            client.getItemRenderer().renderItem(spark.what(), ModelTransformationMode.GROUND, 0xF000D0, OverlayTexture.DEFAULT_UV, matrices, to, spark.getWorld(), spark.getId());
            matrices.pop();
            matrices.pop();
            Vec3d way = spark.middle().subtract(client.gameRenderer.getCamera().getPos());
            if (far < Sparks.TURNS && client.player != null && client.player.getRotationVec(delta).dotProduct(way.normalize()) > 1.0 - 0.02 - 0.12 / Math.max(1.0F, far)) {
                this.label(spark, matrices, to);
            }
        }

        /** What it says it is called. */
        private void label(SparkEntity spark, MatrixStack matrices, VertexConsumerProvider to) {
            Text name = spark.what().getName();
            if (spark.bait()) {
                name = Text.literal(Misspelling.of(name.getString(), spark.getId()));
            }
            float gone = DeepClient.gone(Memory.NAMES);
            OrderedText line = Forgetting.blur(name, gone, DeepClient.gone(Memory.NUMBERS), spark.getId()).asOrderedText();
            TextRenderer font = this.getTextRenderer();
            matrices.push();
            matrices.translate(0.0F, spark.getHeight() + 0.42F, 0.0F);
            matrices.multiply(this.dispatcher.getRotation());
            matrices.scale(-0.018F, -0.018F, 0.018F);
            font.draw(line, -font.getWidth(line) / 2.0F, 0.0F, 0xFFFFFFFF, false, matrices.peek().getPositionMatrix(), to, TextRenderer.TextLayerType.NORMAL, 0x50081018, 0xF000F0);
            matrices.pop();
        }
    }

    // ---- the goldfish
    static final class Goldfish extends EntityRenderer<GoldfishEntity> {
        private static final Identifier SKIN = skin("goldfish");
        private static final int WIDE = 150;
        private final GoldfishModel model;

        Goldfish(EntityRendererFactory.Context context) {
            super(context);
            this.model = new GoldfishModel(context.getPart(GoldfishModel.LAYER));
        }

        @Override
        public Identifier getTexture(GoldfishEntity fish) {
            return SKIN;
        }

        @Override
        public void render(GoldfishEntity fish, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            float age = fish.age + delta;
            boolean speaks = !fish.line().isEmpty();
            float turned = MathHelper.clamp((age - fish.since) / 9.0F, 0.0F, 1.0F);
            turned = speaks ? turned : 1.0F - turned;
            turned = turned * turned * (3.0F - 2.0F * turned);
            Vec3d way = this.dispatcher.camera.getPos().subtract(fish.getLerpedPos(delta));
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - fish.getYaw()));
            matrices.scale(-1.0F, -1.0F, 1.0F);
            matrices.translate(0.0F, -1.501F, 0.0F);
            // where the one who looks is, told from the bowl as it stands
            float towards = (float)MathHelper.atan2(way.x, -way.z) - (180.0F - fish.getYaw()) * -0.017453292F;
            this.model.pose(age, turned, MathHelper.wrapDegrees(towards * 57.29578F) * 0.017453292F, speaks);
            RenderLayer solid = RenderLayer.getEntityCutoutNoCull(SKIN), clear = RenderLayer.getEntityTranslucent(SKIN);
            int own = Math.max(light & 0xFFFF, 0xA0) | light & 0xFFFF0000;
            this.model.stool.render(matrices, to.getBuffer(solid), Math.max(light & 0xFFFF, 0x50) | light & 0xFFFF0000, OverlayTexture.DEFAULT_UV);
            this.model.bed.render(matrices, to.getBuffer(solid), own, OverlayTexture.DEFAULT_UV);
            this.model.fish.render(matrices, to.getBuffer(solid), 0xF000F0, OverlayTexture.DEFAULT_UV);
            this.model.water.render(matrices, to.getBuffer(clear), own, OverlayTexture.DEFAULT_UV);
            this.model.bowl.render(matrices, to.getBuffer(clear), own, OverlayTexture.DEFAULT_UV);
            matrices.pop();
            if (DeepClient.here()) {
                Vector4f p = matrices.peek().getPositionMatrix().transform(new Vector4f(0.0F, 1.1F, 0.0F, 1.0F));
                Sparks.far(p.x, p.y, p.z, age * 0.11F, 1.0F);
            }
            if (speaks && this.dispatcher.getSquaredDistanceToCamera(fish) < 100.0) {
                this.say(fish, age, matrices, to);
            }
        }

        private void say(GoldfishEntity fish, float age, MatrixStack matrices, VertexConsumerProvider to) {
            TextRenderer font = this.getTextRenderer();
            String all = GoldfishEntity.words(fish.line()).getString();
            int left = MathHelper.clamp((int)((age - fish.since) * 2.4F), 0, all.length());
            List<OrderedText> lines = font.wrapLines(Text.literal(all), WIDE);
            matrices.push();
            float far = (float)Math.sqrt(this.dispatcher.getSquaredDistanceToCamera(fish));
            matrices.translate(0.0F, fish.getHeight() + 0.30F, 0.0F);
            matrices.multiply(this.dispatcher.getRotation());
            float size = 0.018F * MathHelper.clamp(far / 3.5F, 0.45F, 1.2F);
            matrices.scale(-size, -size, size);
            int y = -lines.size() * 10;
            for (OrderedText line : lines) {
                int[] n = {left}, count = {0};
                OrderedText shown = v -> line.accept((i, style, c) -> n[0]-- <= 0 || v.accept(i, style, c));
                line.accept((i, style, c) -> {
                    count[0]++;
                    return true;
                });
                if (left > 0) {
                    font.draw(shown, -font.getWidth(line) / 2.0F, y, 0xFFFFFFFF, false, matrices.peek().getPositionMatrix(), to, TextRenderer.TextLayerType.NORMAL, 0x70081018, 0xF000F0);
                }
                left -= count[0] + 1;
                y += 10;
            }
            matrices.pop();
        }
    }
}
