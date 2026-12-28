package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.entity.CockerelEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** The First Cockerel, with the sun in his throat: it shines through him as he draws breath, it stands out of his beak in rays when he crows, and in the end it leaves him and goes up. */
final class CockerelRenderer extends MobEntityRenderer<CockerelEntity, CockModel> {
    private static final Identifier SKIN = QuietRenderers.skin("cockerel"), THREAD = QuietRenderers.skin("noose"), SUN = QuietRenderers.skin("sun");
    private static final RenderLayer GLOW = RenderLayer.getEyes(QuietRenderers.skin("cockerel_glow")), RAYS = RenderLayer.getEyes(QuietRenderers.skin("ray"));
    private final ItemRenderer items;

    CockerelRenderer(EntityRendererFactory.Context context) {
        super(context, new CockModel(context.getPart(QuietRenderers.COCKEREL)), 1.25F);
        this.items = context.getItemRenderer();
        this.addFeature(new FeatureRenderer<>(this) {
            @Override
            public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, CockerelEntity e, float limbAngle, float limbDistance, float delta, float t, float headYaw, float headPitch) {
                CockModel m = this.getContextModel();
                float[] how = new float[3];
                for (int k = 0; k < 3; k++) {
                    how[k] = MathHelper.lerp(delta, e.shinesBefore[k], e.shines[k]) * (0.92F + 0.08F * MathHelper.sin(t * 0.43F + k));
                }
                m.shines(matrices, consumers.getBuffer(GLOW), how);
                if (e.cloth() >= 0) {
                    m.cloth(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, DyeColor.byId(e.cloth()).getColorComponents());
                }
                if (e.stuffed()) {
                    // there it sticks, and his cheeks are full of it
                    m.inHead(matrices, () -> {
                        matrices.scale(1.0F / CockModel.SCALE, 1.0F / CockModel.SCALE, 1.0F / CockModel.SCALE);
                        matrices.translate(0.0F, -0.115F, -0.62F);
                        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(168.0F));
                        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(24.0F));
                        matrices.scale(1.15F, 1.15F, 1.15F);
                        CockerelRenderer.this.items.renderItem(QuietRenderers.SOFT, ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV, matrices, consumers, e.getWorld(), e.getId());
                    });
                }
                float crows = e.state() == CockerelEntity.CROWS ? MathHelper.clamp(Math.min((e.since + delta - 24.0F) / 10.0F, (CockerelEntity.CROW - e.since - delta) / 14.0F), 0.0F, 1.0F) : 0.0F;
                if (crows > 0.01F) {
                    // daylight, straight out of his throat
                    m.inHead(matrices, () -> rays(matrices, consumers.getBuffer(RAYS), t, crows));
                }
            }
        });
    }

    /** Beams, as square as the sun they come from: a quarter of a block wide from one end to the other, and each as long as it pleases, by whole steps. */
    private static void rays(MatrixStack matrices, VertexConsumer v, float t, float how) {
        matrices.scale(1.0F / CockModel.SCALE, 1.0F / CockModel.SCALE, 1.0F / CockModel.SCALE);
        matrices.translate(0.0F, -0.075F, -0.4F);
        for (int k = 0; k < 7; k++) {
            float far = Math.round((k == 0 ? 3.2F : 1.7F + 0.8F * MathHelper.sin(k * 1.9F) + 0.5F * MathHelper.sin(t * 0.35F + k * 2.0F)) * how * 4.0F) * 0.25F;
            if (far <= 0.0F) {
                continue;
            }
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(k * MathHelper.PI / 3.0F));
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(k == 0 ? 0.0F : 0.62F));
            for (int side = 0; side < 2; side++) {
                MatrixStack.Entry m = matrices.peek();
                QuietRenderers.corner(v, m, -0.125, 0.0, 0.0, 0.0F, 0.0F, 1.0F, 1.0F, 15728880);
                QuietRenderers.corner(v, m, 0.125, 0.0, 0.0, 1.0F, 0.0F, 1.0F, 1.0F, 15728880);
                QuietRenderers.corner(v, m, 0.125, 0.0, -far, 1.0F, 1.0F, 1.0F, 1.0F, 15728880);
                QuietRenderers.corner(v, m, -0.125, 0.0, -far, 0.0F, 1.0F, 1.0F, 1.0F, 15728880);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0F));
            }
            matrices.pop();
        }
    }

    @Override
    public Identifier getTexture(CockerelEntity e) {
        return SKIN;
    }

    @Override
    protected float getLyingAngle(CockerelEntity e) {
        return 0.0F;
    }

    @Override
    protected int getBlockLight(CockerelEntity e, BlockPos pos) {
        // (he brings his own)
        return Math.max(8, super.getBlockLight(e, pos));
    }

    @Override
    public boolean shouldRender(CockerelEntity e, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
        return e.state() == CockerelEntity.BEATEN || e.puller() != null || super.shouldRender(e, frustum, x, y, z);
    }

    @Override
    protected void scale(CockerelEntity e, MatrixStack matrices, float delta) {
        float k = e.size(delta);
        this.shadowRadius = 1.25F * k;
        k *= CockModel.SCALE;
        matrices.scale(k, k, k);
    }

    @Override
    public void render(CockerelEntity e, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        super.render(e, yaw, delta, matrices, consumers, light);
        Vec3d here = new Vec3d(MathHelper.lerp(delta, e.lastRenderX, e.getX()), MathHelper.lerp(delta, e.lastRenderY, e.getY()), MathHelper.lerp(delta, e.lastRenderZ, e.getZ()));
        Vec3d eye = this.dispatcher.camera.getPos().subtract(here);
        Entity by = e.puller();
        float t = e.age + delta;
        if (by != null) {
            // a thread from somebody's hand to his neck, and round it
            float turn = MathHelper.lerpAngleDegrees(delta, e.prevBodyYaw, e.bodyYaw) * 0.017453292F;
            Vec3d neck = new Vec3d(-MathHelper.sin(turn) * 0.85, 3.25, MathHelper.cos(turn) * 0.85), hand = QuietRenderers.hand(this.dispatcher, by, delta).subtract(here);
            Vec3d[] at = new Vec3d[19];
            for (int n = 0; n < at.length; n++) {
                double f = n / (double)(at.length - 1), hang = Math.sin(f * Math.PI);
                at[n] = neck.lerp(hand, f).add(Math.sin(t * 2.9 + f * 14.0) * 0.03 * hang, -0.05 * hang + Math.sin(t * 3.7 + f * 11.0) * 0.03 * hang, 0.0);
            }
            VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(THREAD));
            QuietRenderers.thread(v, matrices.peek(), eye, at, 0.035F, 0.025F, 1.0F, 1.0F, 15728880);
            for (int ring = 0; ring < 2; ring++) {
                Vec3d[] loop = new Vec3d[17];
                for (int n = 0; n < loop.length; n++) {
                    double a = n * Math.PI / 8.0;
                    loop[n] = neck.add(Math.cos(a) * 0.46, ring * 0.09 - 0.04 + Math.sin(a * 2.0) * 0.03, Math.sin(a) * 0.46);
                }
                QuietRenderers.thread(v, matrices.peek(), eye, loop, 0.035F, 0.035F, 1.0F, 1.0F, 15728880);
            }
        }
        float sun = e.sun(delta);
        if (sun > 0.0F && sun < 1.0F) {
            // it goes up, slowly at first, and to where the sun comes up
            float u = sun * sun, turn = e.bodyYaw * 0.017453292F;
            Vec3d at = new Vec3d(-MathHelper.sin(turn) * 1.3, 3.7, MathHelper.cos(turn) * 1.3).lerp(new Vec3d(34.0, 42.0, -6.0), u).add(0.0, Math.sin(sun * Math.PI) * 6.0, 0.0);
            float big = 0.55F + 2.4F * u, how = MathHelper.clamp(Math.min(sun / 0.06F, (1.0F - sun) / 0.22F), 0.0F, 1.0F);
            matrices.push();
            matrices.translate(at.x, at.y, at.z);
            matrices.multiply(this.dispatcher.getRotation());
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            sheet(matrices, consumers.getBuffer(RenderLayer.getEyes(SUN)), big * 2.2F, how);
            matrices.pop();
        }
    }

    private static void sheet(MatrixStack matrices, VertexConsumer v, float w, float c) {
        MatrixStack.Entry m = matrices.peek();
        QuietRenderers.corner(v, m, -w, -w, 0.0, 0.0F, 1.0F, c, 1.0F, 15728880);
        QuietRenderers.corner(v, m, w, -w, 0.0, 1.0F, 1.0F, c, 1.0F, 15728880);
        QuietRenderers.corner(v, m, w, w, 0.0, 1.0F, 0.0F, c, 1.0F, 15728880);
        QuietRenderers.corner(v, m, -w, w, 0.0, 0.0F, 0.0F, c, 1.0F, 15728880);
    }
}
