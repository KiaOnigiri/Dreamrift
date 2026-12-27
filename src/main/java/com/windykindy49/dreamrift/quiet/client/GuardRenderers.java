package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.guards.GuardBlock;
import com.windykindy49.dreamrift.quiet.guards.SingerBlock;
import com.windykindy49.dreamrift.quiet.guards.ThrowerBlock;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** The two guards that are blocks and yet never quite still: how the one draws, lets go and lays in again, and how the other keeps time with its feet. */
final class GuardRenderers {
    private static final Identifier THROWER = QuietRenderers.skin("thrower"), SINGER = QuietRenderers.skin("lullabox"), BAND = QuietRenderers.skin("band");

    private GuardRenderers() {
    }

    /** In one's hand, and in a pocket, they are what they are. */
    static void items() {
        BuiltinItemRendererRegistry.INSTANCE.register(QuietThings.THROWER_ITEM, (stack, mode, matrices, consumers, light, overlay) -> held(matrices, () -> Thrower.draw(matrices, consumers, light, 0.0F, 0.0F, 100.0F, 0.0F, null)));
        BuiltinItemRendererRegistry.INSTANCE.register(QuietThings.SINGER_ITEM, (stack, mode, matrices, consumers, light, overlay) -> held(matrices, () -> Singer.draw(matrices, consumers, light, 0.35F, 0.8F, 0.0F, 0.0F, 0.0F)));
    }

    private static void held(MatrixStack matrices, Runnable what) {
        matrices.push();
        matrices.translate(0.5F, 1.5F, 0.5F);
        matrices.scale(1.0F, -1.0F, -1.0F);
        what.run();
        matrices.pop();
    }

    private static ModelPart part(EntityModelLayer layer) {
        return MinecraftClient.getInstance().getEntityModelLoader().getModelPart(layer);
    }

    static final class Thrower implements BlockEntityRenderer<ThrowerBlock.Thrower> {
        private static ModelPart model;

        Thrower(BlockEntityRendererFactory.Context context) {
            model = context.getLayerModelPart(QuietRenderers.THROWER);
        }

        @Override
        public void render(ThrowerBlock.Thrower e, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {
            matrices.push();
            matrices.translate(0.5F, 1.5F, 0.5F);
            matrices.scale(1.0F, -1.0F, -1.0F);
            float t = e.getWorld() == null ? 0.0F : e.getWorld().getTime() % 24000L + delta;
            draw(matrices, consumers, light, MathHelper.lerp(delta, e.yawBefore, e.yaw), MathHelper.lerp(delta, e.tiltBefore, e.tilt), e.since + delta, t, e);
            matrices.pop();
        }

        /** {@code since} ticks ago it let go. For a moment the spoon stands forward and shakes; then it is drawn back tooth by tooth, and when it is down there is a pillow in it. */
        static void draw(MatrixStack matrices, VertexConsumerProvider consumers, int light, float yaw, float tilt, float since, float t, ThrowerBlock.Thrower e) {
            ModelPart m = model == null ? model = part(QuietRenderers.THROWER) : model;
            m.traverse().forEach(ModelPart::resetTransform);
            ModelPart turns = m.getChild("turns"), yoke = turns.getChild("yoke"), spoon = yoke.getChild("spoon"), wheel = yoke.getChild("wheel");
            turns.yaw = (yaw + 180.0F) * 0.017453292F;
            float loads = ThrowerBlock.LOADS, drawn;
            if (since < 9.0F) {
                drawn = -0.30F * MathHelper.cos(since * 1.5F) * (float)Math.exp(-since * 0.28F) + 0.10F;
            } else {
                float u = MathHelper.clamp((since - 12.0F) / (loads - 26.0F), 0.0F, 1.0F);
                // tooth by tooth
                u = (MathHelper.floor(u * 9.0F) + MathHelper.clamp((u * 9.0F % 1.0F) * 3.0F, 0.0F, 1.0F)) / 9.0F;
                drawn = 0.10F + 1.05F * Math.min(1.0F, u);
                wheel.pitch = -u * 7.0F;
            }
            boolean laid = since > loads - 12.0F;
            yoke.pitch = -tilt * 0.017453292F * 0.6F + (since < 4.0F ? (4.0F - since) * 0.05F : 0.0F);
            spoon.pitch = -drawn;
            VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(THROWER));
            m.render(matrices, v, light, OverlayTexture.DEFAULT_UV);
            // the braces, from ball to spoon
            matrices.push();
            turns.rotate(matrices);
            yoke.rotate(matrices);
            Vec3d end = new Vec3d(0.0, -1.0 / 16.0 - Math.cos(drawn) * 8.0 / 16.0, 1.0 / 16.0 + Math.sin(drawn) * 8.0 / 16.0);
            VertexConsumer b = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(BAND));
            for (int s = -1; s <= 1; s += 2) {
                Vec3d from = new Vec3d(s * 6.0 / 16.0, -9.0 / 16.0, 0.0), to = end.add(s * 4.0 / 16.0, 0.0, 0.0);
                band(b, matrices.peek(), from, to, light);
            }
            if (laid) {
                spoon.rotate(matrices);
                matrices.translate(0.0F, -7.5F / 16.0F, -2.5F / 16.0F);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
                matrices.scale(0.62F, 0.52F, 0.62F);
                MinecraftClient.getInstance().getItemRenderer().renderItem(new ItemStack(QuietThings.PILLOW), ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV, matrices, consumers, null, 0);
            }
            matrices.pop();
        }

        private static void band(VertexConsumer v, MatrixStack.Entry m, Vec3d a, Vec3d b, int light) {
            double w = 0.0625;
            QuietRenderers.corner(v, m, a.x, a.y - w, a.z, 0.0F, 0.0F, 1.0F, 1.0F, light);
            QuietRenderers.corner(v, m, a.x, a.y + w, a.z, 0.0F, 1.0F, 1.0F, 1.0F, light);
            QuietRenderers.corner(v, m, b.x, b.y + w, b.z, 1.0F, 1.0F, 1.0F, 1.0F, light);
            QuietRenderers.corner(v, m, b.x, b.y - w, b.z, 1.0F, 0.0F, 1.0F, 1.0F, light);
        }
    }

    static final class Singer implements BlockEntityRenderer<SingerBlock.Singer> {
        private static ModelPart model;

        Singer(BlockEntityRendererFactory.Context context) {
            model = context.getLayerModelPart(QuietRenderers.SINGER);
        }

        @Override
        public void render(SingerBlock.Singer e, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {
            matrices.push();
            matrices.translate(0.5F, 1.5F, 0.5F);
            matrices.scale(1.0F, -1.0F, -1.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(e.getCachedState().get(GuardBlock.FACING).asRotation() + 180.0F));
            draw(matrices, consumers, light, MathHelper.lerp(delta, e.drumBefore, e.drum), MathHelper.lerp(delta, e.openBefore, e.open), MathHelper.lerp(delta, e.keyBefore, e.key), e.runs() ? 1.0F : 0.0F,
                e.getWorld() == null ? 0.0F : e.getWorld().getTime() % 24000L + delta);
            matrices.pop();
        }

        static void draw(MatrixStack matrices, VertexConsumerProvider consumers, int light, float drum, float open, float key, float runs, float t) {
            ModelPart m = model == null ? model = part(QuietRenderers.SINGER) : model;
            m.traverse().forEach(ModelPart::resetTransform);
            ModelPart legs = m.getChild("legs"), box = m.getChild("case");
            box.getChild("lid").pitch *= open;
            box.getChild("drum").pitch = drum * 2.4F;
            box.getChild("stage").getChild("moon").yaw = drum;
            box.getChild("stage").getChild("moon").visible = open > 0.3F;
            box.getChild("key").pitch = key;
            // it shifts from one foot to the other, on every beat a knee
            float beat = drum * 2.4F, dip = Math.abs(MathHelper.sin(beat * 0.5F)) * 0.9F * runs;
            box.pivotY += dip;
            box.roll = MathHelper.sin(beat * 0.5F) * 0.05F * runs;
            for (int k = 0; k < 2; k++) {
                String side = k == 0 ? "_l" : "_r";
                ModelPart thigh = legs.getChild("thigh" + side), shank = thigh.getChild("shank" + side), claw = shank.getChild("claw" + side);
                float up = Math.max(0.0F, MathHelper.sin(beat * 0.5F + k * MathHelper.PI)) * runs;
                thigh.pivotY += dip;
                thigh.pitch -= dip * 0.13F + up * 0.30F;
                shank.pitch += dip * 0.26F + up * 0.34F;
                claw.pitch -= dip * 0.13F - up * 0.35F;
            }
            m.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SINGER)), light, OverlayTexture.DEFAULT_UV);
        }
    }
}
