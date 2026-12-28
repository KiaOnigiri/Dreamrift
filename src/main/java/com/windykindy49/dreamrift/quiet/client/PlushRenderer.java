package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.guards.PlushEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** The plush giant: he waddles, sits down with his legs stretched out before him, and lays both arms about whoever comes too near. */
final class PlushRenderer extends MobEntityRenderer<PlushEntity, PlushRenderer.Model> {
    private static final Identifier SKIN = QuietRenderers.skin("plush");

    PlushRenderer(EntityRendererFactory.Context context) {
        super(context, new Model(context.getPart(QuietRenderers.PLUSH)), 0.75F);
    }

    @Override
    public Identifier getTexture(PlushEntity e) {
        return SKIN;
    }

    static final class Model extends EntityModel<PlushEntity> {
        private final ModelPart root, hips, body, head;
        private final ModelPart[] arm = new ModelPart[2], leg = new ModelPart[2];
        private float delta;

        Model(ModelPart root) {
            this.root = root;
            this.hips = root.getChild("hips");
            this.body = this.hips.getChild("body");
            this.head = this.body.getChild("head");
            for (int k = 0; k < 2; k++) {
                this.arm[k] = this.body.getChild(k == 0 ? "arm_l" : "arm_r");
                this.leg[k] = this.hips.getChild(k == 0 ? "leg_l" : "leg_r");
            }
        }

        @Override
        public void animateModel(PlushEntity e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        @Override
        public void setAngles(PlushEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            float sits = MathHelper.lerp(this.delta, e.sitsBefore, e.sits), hugs = MathHelper.lerp(this.delta, e.armsBefore, e.arms), walks = Math.min(1.0F, limbDistance * 1.6F) * (1.0F - sits), step = limbAngle * 0.62F, breath = MathHelper.sin(t * 0.055F);
            sits = sits * sits * (3.0F - 2.0F * sits);
            hugs = hugs * hugs * (3.0F - 2.0F * hugs);
            boolean carries = e.state() == PlushEntity.CARRIES;
            // (he goes from one foot onto the other, and all of him with it)
            this.hips.pivotY += sits * 8.0F - Math.abs(MathHelper.sin(step)) * walks * 1.2F;
            this.hips.roll = MathHelper.sin(step) * 0.11F * walks;
            this.body.pitch = hugs * 0.10F + sits * 0.02F;
            this.body.yScale = 1.0F + breath * 0.010F;
            this.body.xScale = 1.0F - breath * 0.006F;
            this.head.yaw = MathHelper.clamp(headYaw, -40.0F, 40.0F) * 0.0174533F * (1.0F - sits * 0.6F);
            this.head.pitch = headPitch * 0.0174533F * 0.5F + sits * (0.22F + breath * 0.03F) + hugs * 0.24F;
            this.head.roll = MathHelper.sin(t * 0.021F) * 0.03F + hugs * 0.10F;
            for (int k = 0; k < 2; k++) {
                float side = k == 0 ? 1.0F : -1.0F, swing = MathHelper.sin(step + (k == 0 ? 0.0F : MathHelper.PI));
                this.leg[k].pitch = MathHelper.lerp(sits, swing * 0.62F * walks, -1.45F);
                this.leg[k].yaw = -0.14F * side * sits;
                float hangs = -swing * 0.30F * walks, rests = -0.49F;
                this.arm[k].pitch = MathHelper.lerp(hugs, carries ? -2.35F : MathHelper.lerp(sits, hangs, rests), -1.43F + MathHelper.sin(t * 0.4F) * 0.03F);
                this.arm[k].yaw = side * hugs * -0.46F;
                this.arm[k].roll = MathHelper.lerp(hugs, carries ? side * 0.10F : -side * (0.05F + sits * 0.09F + breath * 0.012F), 0.0F);
            }
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
            this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        }
    }
}
