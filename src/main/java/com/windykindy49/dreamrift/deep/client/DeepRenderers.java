package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Ferry;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import com.windykindy49.dreamrift.deep.client.model.BundleModel;
import com.windykindy49.dreamrift.deep.client.model.DiverModel;
import com.windykindy49.dreamrift.deep.client.model.FallenWhaleModel;
import com.windykindy49.dreamrift.deep.client.model.FerrywomanModel;
import com.windykindy49.dreamrift.deep.client.model.LampJellyModel;
import com.windykindy49.dreamrift.deep.client.model.SuitModel;
import com.windykindy49.dreamrift.deep.client.model.TailorFishModel;
import com.windykindy49.dreamrift.deep.entity.BundleEntity;
import com.windykindy49.dreamrift.deep.entity.DiverEntity;
import com.windykindy49.dreamrift.deep.entity.FallenWhaleEntity;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.deep.entity.LampJellyEntity;
import com.windykindy49.dreamrift.deep.entity.TailorFishEntity;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Those who live in the deep, as they are seen. */
final class DeepRenderers {
    private DeepRenderers() {
    }

    private static Identifier skin(String name) {
        return DeepClient.picture("entity/deep/" + name);
    }

    // ---- the lamp-lighters
    static final class Jelly extends MobEntityRenderer<LampJellyEntity, LampJellyModel> {
        private static final Identifier[] SKINS = {skin("lamp_jelly_0"), skin("lamp_jelly_1"), skin("lamp_jelly_2")};
        private static final RenderLayer[] GLOWS = {RenderLayer.getEyes(skin("lamp_jelly_0_glow")), RenderLayer.getEyes(skin("lamp_jelly_1_glow")), RenderLayer.getEyes(skin("lamp_jelly_2_glow"))};

        Jelly(EntityRendererFactory.Context context) {
            super(context, new LampJellyModel(context.getPart(LampJellyModel.LAYER)), 0.0F);
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider to, int light, LampJellyEntity entity, float a, float b, float c, float d, float e, float f) {
                    this.getContextModel().render(matrices, to.getBuffer(GLOWS[entity.shade() % 3]), 0xF000F0, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
                }
            });
        }

        @Override
        public Identifier getTexture(LampJellyEntity entity) {
            return SKINS[entity.shade() % 3];
        }

        @Override
        protected int getBlockLight(LampJellyEntity entity, net.minecraft.util.math.BlockPos pos) {
            return 14;
        }
    }

    // ---- the scissor-fish
    static final class Tailor extends MobEntityRenderer<TailorFishEntity, TailorFishModel> {
        private static final Identifier SKIN = skin("tailor_fish");

        Tailor(EntityRendererFactory.Context context) {
            super(context, new TailorFishModel(context.getPart(TailorFishModel.LAYER)), 0.0F);
        }

        @Override
        public Identifier getTexture(TailorFishEntity entity) {
            return SKIN;
        }

        @Override
        protected int getBlockLight(TailorFishEntity entity, net.minecraft.util.math.BlockPos pos) {
            return Math.max(3, super.getBlockLight(entity, pos));
        }
    }

    // ---- the divers without a name
    static final class Diver extends MobEntityRenderer<DiverEntity, DiverModel> {
        private static final Identifier SKIN = skin("diver"), NAMED = skin("diver_named");
        private static final RenderLayer GLOW = RenderLayer.getEyes(skin("diver_glow")), NAMED_GLOW = RenderLayer.getEyes(skin("diver_named_glow"));

        Diver(EntityRendererFactory.Context context) {
            super(context, new DiverModel(context.getPart(DiverModel.LAYER)), 0.4F);
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider to, int light, DiverEntity entity, float a, float b, float c, float d, float e, float f) {
                    this.getContextModel().render(matrices, to.getBuffer(entity.named() ? NAMED_GLOW : GLOW), 0xF000F0, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
                }
            });
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider to, int light, DiverEntity entity, float a, float b, float c, float d, float e, float f) {
                    if (!entity.named()) {
                        return;
                    }
                    // it has its lamp again, and holds it up
                    matrices.push();
                    this.getContextModel().toHand(matrices);
                    matrices.scale(0.52F, -0.52F, -0.52F);
                    matrices.translate(-0.5F, -1.0F, -0.5F);
                    BlockState lamp = DeepThings.LAMP.getDefaultState().with(DeepBlocks.Lamp.SMALL, true);
                    MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(lamp, matrices, to, 0xF000F0, OverlayTexture.DEFAULT_UV);
                    matrices.pop();
                }
            });
        }

        @Override
        public Identifier getTexture(DiverEntity entity) {
            return entity.named() ? NAMED : SKIN;
        }
    }

    // ---- the ferrywoman
    static final class Ferrywoman extends MobEntityRenderer<FerrywomanEntity, FerrywomanModel> {
        private static final Identifier SKIN = skin("ferrywoman");
        private static final int WIDE = 168;

        Ferrywoman(EntityRendererFactory.Context context) {
            super(context, new FerrywomanModel(context.getPart(FerrywomanModel.LAYER)), 0.4F);
        }

        @Override
        public Identifier getTexture(FerrywomanEntity entity) {
            return SKIN;
        }

        @Override
        protected boolean hasLabel(FerrywomanEntity entity) {
            return false;
        }

        @Override
        public void render(FerrywomanEntity her, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            super.render(her, yaw, delta, matrices, to, light);
            if (!her.topic().isEmpty() && this.dispatcher.getSquaredDistanceToCamera(her) < 256.0) {
                this.say(her, delta, matrices, to);
            }
        }

        /** What she says hangs over her, letter after letter, as she says it. */
        private void say(FerrywomanEntity her, float delta, MatrixStack matrices, VertexConsumerProvider to) {
            TextRenderer font = this.getTextRenderer();
            String all = Ferry.line(her.topic(), her.line()).getString();
            // what she says to somebody stands out; what she mumbles over her net does not
            int ink = her.speaking() ? 0xFFFFFFFF : 0xB8C8C8C8, back = her.speaking() ? 0x70081018 : 0x38081018;
            int said = MathHelper.clamp((int)((her.age - her.since + delta) * 1.7F), 0, all.length());
            // laid out whole, so that words do not leap from line to line while they come
            List<OrderedText> lines = font.wrapLines(Text.literal(all), WIDE);
            matrices.push();
            // from near by it is written smaller and hangs lower, or it would not be within one's sight
            float far = (float)Math.sqrt(this.dispatcher.getSquaredDistanceToCamera(her));
            matrices.translate(0.0F, her.getHeight() + 0.16F + 0.40F * MathHelper.clamp((far - 2.0F) / 4.0F, 0.0F, 1.0F), 0.0F);
            matrices.multiply(this.dispatcher.getRotation());
            float size = 0.019F * MathHelper.clamp(far / 4.0F, 0.42F, 1.2F);
            matrices.scale(-size, -size, size);
            int left = said, y = -lines.size() * 10;
            for (OrderedText line : lines) {
                int[] n = {left};
                OrderedText shown = v -> line.accept((i, style, c) -> n[0]-- <= 0 || v.accept(i, style, c));
                int w = font.getWidth(line);
                int[] count = {0};
                line.accept((i, style, c) -> {
                    count[0]++;
                    return true;
                });
                if (left > 0) {
                    font.draw(shown, -w / 2.0F, y, ink, false, matrices.peek().getPositionMatrix(), to, TextRenderer.TextLayerType.NORMAL, back, 0xF000F0);
                }
                left -= count[0] + 1;
                y += 10;
            }
            matrices.pop();
        }
    }

    // ---- the fallen whale
    static final class Whale extends EntityRenderer<FallenWhaleEntity> {
        private static final Identifier SKIN = skin("fallen_whale"), GLOW = skin("fallen_whale_glow"), GARDEN = skin("fallen_whale_garden"), GARDEN_GLOW = skin("fallen_whale_garden_glow");
        private final FallenWhaleModel model;

        Whale(EntityRendererFactory.Context context) {
            super(context);
            this.model = new FallenWhaleModel(context.getPart(FallenWhaleModel.LAYER), context.getPart(FallenWhaleModel.GARDEN));
            this.shadowRadius = 0.0F;
        }

        @Override
        public Identifier getTexture(FallenWhaleEntity entity) {
            return SKIN;
        }

        @Override
        public void render(FallenWhaleEntity whale, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            float song = MathHelper.lerp(delta, whale.prevSong, whale.song);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - whale.getYaw()));
            matrices.scale(-1.0F, -1.0F, 1.0F);
            matrices.translate(0.0F, -3.002F, 0.0F);                                   // (its feet are at twenty-four of forty-eight)
            this.model.pose(whale.age + delta, whale.tufts(), song);
            int block = Math.max(light & 0xFFFF, 0x30 + (int)(song * 9.0F) * 0x10) | light & 0xFFFF0000;
            // its stars are dim while it is silent, and come out as it sings
            float lit = 0.34F + 0.10F * MathHelper.sin((whale.age + delta) * 0.03F) + song * 0.56F;
            this.model.garden.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(GARDEN)), block, OverlayTexture.DEFAULT_UV);
            this.model.garden.render(matrices, to.getBuffer(RenderLayer.getEyes(GARDEN_GLOW)), 0xF000F0, OverlayTexture.DEFAULT_UV, lit, lit, lit, 1.0F);
            matrices.scale(FallenWhaleModel.LARGE, FallenWhaleModel.LARGE, FallenWhaleModel.LARGE);
            this.model.root.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), block, OverlayTexture.DEFAULT_UV);
            this.model.root.render(matrices, to.getBuffer(RenderLayer.getEyes(GLOW)), 0xF000F0, OverlayTexture.DEFAULT_UV, lit, lit, lit, 1.0F);
            matrices.pop();
            super.render(whale, yaw, delta, matrices, to, light);
        }
    }

    // ---- what one let go of
    static final class Bundle extends EntityRenderer<BundleEntity> {
        private static final Identifier SKIN = skin("bundle");
        private final net.minecraft.client.model.ModelPart model;

        Bundle(EntityRendererFactory.Context context) {
            super(context);
            this.model = context.getPart(BundleModel.LAYER);
            this.shadowRadius = 0.3F;
        }

        @Override
        public Identifier getTexture(BundleEntity entity) {
            return SKIN;
        }

        @Override
        public void render(BundleEntity bundle, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - bundle.getYaw()));
            matrices.scale(-1.0F, -1.0F, 1.0F);
            matrices.translate(0.0F, -1.501F, 0.0F);
            this.model.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV);
            matrices.pop();
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null && DeepClient.here() && client.player.getGameProfile().getName().equals(bundle.whose())) {
                // whoever has left it sees it from as far off as anything that waits for them
                org.joml.Vector4f p = matrices.peek().getPositionMatrix().transform(new org.joml.Vector4f(0.0F, 0.9F, 0.0F, 1.0F));
                Sparks.own(p.x, p.y, p.z, (bundle.age + delta) * 0.09F);
            }
            super.render(bundle, yaw, delta, matrices, to, light);
        }

        @Override
        protected boolean hasLabel(BundleEntity bundle) {
            return !bundle.whose().isEmpty() && this.dispatcher.getSquaredDistanceToCamera(bundle) < 64.0;
        }

        @Override
        protected void renderLabelIfPresent(BundleEntity bundle, Text text, MatrixStack matrices, VertexConsumerProvider to, int light) {
            super.renderLabelIfPresent(bundle, bundle.getName(), matrices, to, light);
        }
    }

    // ---- the diving suit, on whoever wears it
    static void suit() {
        Identifier skin = DeepClient.picture("models/armor/deep_suit");
        SuitModel[] model = {null};
        ArmorRenderer.register((matrices, to, stack, who, slot, light, body) -> {
            if (model[0] == null) {
                model[0] = new SuitModel(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(SuitModel.LAYER));
            }
            body.copyBipedStateTo(model[0]);
            model[0].only(slot);
            ArmorRenderer.renderPart(matrices, to, light, stack, model[0], skin);
        }, DeepThings.SUIT_HELMET, DeepThings.SUIT_JACKET, DeepThings.SUIT_TROUSERS, DeepThings.SUIT_BOOTS);
    }
}
