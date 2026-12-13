package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.NightTerrorEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

/**
 * The Night Terror, and its shadow, which has the same shape: a crowned skull over broad shoulders and a cage of ribs, no legs but the
 * torn tails of a shroud, two long arms with claws and two small ones folded under them. It does not stand on anything.
 */
public class TerrorModel<T extends MobEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("night_terror"), "main");
    private final ModelPart head, jaw, body, rightArm, leftArm, rightFore, leftFore, rightSmall, leftSmall;
    private final ModelPart[] tails = new ModelPart[6];
    private final ModelPart[] spikes = new ModelPart[5];
    /** How solid it is drawn: the veiled Terror and the shadow are half there. */
    public float fade = 1.0F;

    public TerrorModel(ModelPart root) {
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.body = root.getChild("body");
        for (int i = 0; i < 5; i++) {
            this.spikes[i] = this.head.getChild("spike" + i);
        }
        for (int i = 0; i < 6; i++) {
            this.tails[i] = this.body.getChild("tail" + i);
        }
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightFore = this.rightArm.getChild("fore");
        this.leftFore = this.leftArm.getChild("fore");
        this.rightSmall = root.getChild("right_small");
        this.leftSmall = root.getChild("left_small");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), ModelTransform.pivot(0.0F, -18.0F, 0.0F));
        head.addChild("jaw", ModelPartBuilder.create().uv(32, 0).cuboid(-3.0F, 0.0F, -6.5F, 6.0F, 2.0F, 7.0F), ModelTransform.pivot(0.0F, -1.5F, 2.5F));
        for (int i = 0; i < 5; i++) {
            float a = (i - 2) * 0.62F;
            head.addChild("spike" + i, ModelPartBuilder.create().uv(64, 0).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                ModelTransform.of(MathHelper.sin(a) * 3.4F, -9.5F, 1.0F - MathHelper.cos(a) * 2.6F, -0.28F * MathHelper.cos(a), 0.0F, a * 0.55F));
        }
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 18).cuboid(-8.0F, 0.0F, -3.0F, 16.0F, 5.0F, 6.0F).uv(0, 29).cuboid(-5.0F, 5.0F, -2.5F, 10.0F, 9.0F, 5.0F)
            .uv(30, 29).cuboid(-1.5F, 14.0F, -1.5F, 3.0F, 8.0F, 3.0F), ModelTransform.pivot(0.0F, -17.0F, 0.0F));
        float[] tx = {-6.0F, -2.0F, 2.0F, 6.0F, -3.5F, 3.5F};
        for (int i = 0; i < 6; i++) {
            boolean back = i < 4;
            body.addChild("tail" + i, ModelPartBuilder.create().uv(back ? 44 : 54, 18).cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 16.0F, 1.0F),
                ModelTransform.of(tx[i], back ? 4.0F : 13.0F, back ? 3.2F : -2.6F, back ? 0.1F : -0.06F, 0.0F, 0.0F));
        }
        ModelPartBuilder upper = ModelPartBuilder.create().uv(0, 43).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F);
        ModelPartBuilder fore = ModelPartBuilder.create().uv(12, 43).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F).uv(20, 43).cuboid(-1.5F, 13.0F, -1.5F, 1.0F, 4.0F, 1.0F)
            .uv(20, 43).cuboid(0.5F, 13.0F, -1.5F, 1.0F, 4.0F, 1.0F).uv(20, 43).cuboid(-0.5F, 13.0F, 0.5F, 1.0F, 4.0F, 1.0F);
        root.addChild("right_arm", upper, ModelTransform.pivot(-9.5F, -15.0F, 0.0F)).addChild("fore", fore, ModelTransform.pivot(0.0F, 14.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(0, 43).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), ModelTransform.pivot(9.5F, -15.0F, 0.0F))
            .addChild("fore", fore, ModelTransform.pivot(0.0F, 14.0F, 0.0F));
        root.addChild("right_small", ModelPartBuilder.create().uv(28, 43).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F), ModelTransform.pivot(-5.5F, -9.0F, -2.0F));
        root.addChild("left_small", ModelPartBuilder.create().uv(28, 43).mirrored().cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F), ModelTransform.pivot(5.5F, -9.0F, -2.0F));
        return TexturedModelData.of(data, 128, 64);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        int state = entity instanceof NightTerrorEntity terror ? terror.getState() : NightTerrorEntity.CHASE;
        float breath = MathHelper.sin(t * 0.07F);
        this.head.yaw = headYaw * 0.017453292F;
        this.head.pitch = headPitch * 0.017453292F + 0.1F;
        this.head.roll = MathHelper.sin(t * 0.04F) * 0.12F;
        this.jaw.pitch = 0.1F + Math.max(0.0F, MathHelper.sin(t * 0.09F)) * 0.3F;
        this.body.pitch = 0.12F + breath * 0.02F;
        for (int i = 0; i < 5; i++) {
            // the crown lies back a little when it is still, and stands up when it is not
            float a = (i - 2) * 0.62F;
            float up = state == NightTerrorEntity.STUNNED ? -0.35F : state == NightTerrorEntity.CHASE ? Math.min(1.0F, limbDistance * 2.0F) * 0.12F : 0.2F;
            this.spikes[i].pitch = -0.28F * MathHelper.cos(a) + up * 0.6F + MathHelper.sin(t * 0.07F + i) * 0.02F;
        }
        for (int i = 0; i < 6; i++) {
            float lean = i < 4 ? 0.1F : -0.06F;
            this.tails[i].pitch = lean + MathHelper.sin(t * 0.09F + i * 1.3F) * 0.14F + (i < 4 ? 1.0F : -0.4F) * Math.min(1.0F, limbDistance * 2.0F) * 0.5F;
            this.tails[i].roll = MathHelper.sin(t * 0.06F + i * 2.1F) * 0.07F;
        }
        float rp, lp, rr, lr, ry = 0.0F, ly = 0.0F, rf, lf;
        switch (state) {
            case NightTerrorEntity.DIM -> {
                // both arms thrown up and out: the light is being called to it
                rp = -0.3F;
                lp = -0.3F;
                rr = 2.3F + breath * 0.1F;
                lr = -2.3F - breath * 0.1F;
                rf = -0.2F;
                lf = -0.2F;
                this.head.pitch = -0.6F;
                this.jaw.pitch = 0.7F;
            }
            case NightTerrorEntity.LULL -> {
                // one long arm held out at whoever is to sleep, the other across its face
                rp = -1.5F + breath * 0.03F;
                lp = -1.9F;
                rr = 0.0F;
                lr = 0.0F;
                ly = 0.7F;
                rf = -0.05F;
                lf = -1.4F;
                this.head.roll = 0.3F;
            }
            case NightTerrorEntity.STUNNED -> {
                rp = 0.25F;
                lp = 0.25F;
                rr = 0.08F;
                lr = -0.08F;
                rf = -0.1F;
                lf = -0.1F;
                this.head.pitch = 0.95F;
                this.head.yaw = 0.0F;
                this.body.pitch = 0.55F;
                this.jaw.pitch = 0.9F;
            }
            case NightTerrorEntity.FEED -> {
                rp = 0.4F;
                lp = 0.4F;
                rr = 0.9F + breath * 0.08F;
                lr = -0.9F - breath * 0.08F;
                rf = -0.5F;
                lf = -0.5F;
                this.head.pitch = 0.7F;
            }
            case NightTerrorEntity.RISE -> {
                rp = -1.0F;
                lp = -1.0F;
                rr = 0.0F;
                lr = 0.0F;
                ry = -0.9F;
                ly = 0.9F;
                rf = -1.2F;
                lf = -1.2F;
                this.head.pitch = 0.6F;
            }
            default -> {
                float reach = Math.min(1.0F, limbDistance * 2.5F);
                rp = -0.35F - reach * 0.7F + breath * 0.06F;
                lp = -0.35F - reach * 0.7F - breath * 0.06F;
                rr = 0.18F;
                lr = -0.18F;
                rf = -0.5F;
                lf = -0.5F;
            }
        }
        float strike = this.handSwingProgress;
        if (strike > 0.0F) {
            float s = MathHelper.sin(strike * (float)Math.PI);
            rp -= s * 1.6F;
            lp -= s * 1.1F;
            rf = -0.2F;
        }
        this.rightArm.pitch = rp;
        this.leftArm.pitch = lp;
        this.rightArm.roll = rr;
        this.leftArm.roll = lr;
        this.rightArm.yaw = ry;
        this.leftArm.yaw = ly;
        this.rightFore.pitch = rf;
        this.leftFore.pitch = lf;
        // the long arms are never quite still: they drift, and the forearms work slowly as if feeling for something
        this.rightArm.pitch += MathHelper.sin(t * 0.05F) * 0.04F;
        this.leftArm.pitch += MathHelper.sin(t * 0.05F + 2.0F) * 0.04F;
        this.rightFore.pitch += MathHelper.sin(t * 0.083F) * 0.08F;
        this.leftFore.pitch += MathHelper.sin(t * 0.083F + 1.1F) * 0.08F;
        this.rightFore.roll = MathHelper.sin(t * 0.06F) * 0.06F;
        this.leftFore.roll = -MathHelper.sin(t * 0.06F + 0.7F) * 0.06F;
        // the small arms under them are folded on its breast, and the fingers of them drum
        float drum = Math.max(0.0F, MathHelper.sin(t * 0.021F)) * MathHelper.sin(t * 0.9F) * 0.07F;
        if (state == NightTerrorEntity.STUNNED) {
            this.rightSmall.pitch = 0.2F;
            this.leftSmall.pitch = 0.2F;
            this.rightSmall.yaw = 0.0F;
            this.leftSmall.yaw = 0.0F;
        } else if (state == NightTerrorEntity.FEED || state == NightTerrorEntity.DIM) {
            // feeding, or calling the light to it, they open and reach too
            this.rightSmall.pitch = -1.5F + breath * 0.1F;
            this.leftSmall.pitch = -1.5F - breath * 0.1F;
            this.rightSmall.yaw = 0.25F;
            this.leftSmall.yaw = -0.25F;
        } else {
            this.rightSmall.pitch = -0.9F + breath * 0.05F + drum;
            this.leftSmall.pitch = -0.9F - breath * 0.05F - drum;
            this.rightSmall.yaw = -0.5F;
            this.leftSmall.yaw = 0.5F;
        }
        // it hangs in the air and turns a little on itself, like a thing on a thread
        this.body.roll = MathHelper.sin(t * 0.037F) * 0.035F;
        this.body.yaw = MathHelper.sin(t * 0.029F) * 0.06F;
        this.head.roll += this.body.roll;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        float a = alpha * this.fade;
        this.head.render(matrices, vertices, light, overlay, red, green, blue, a);
        this.body.render(matrices, vertices, light, overlay, red, green, blue, a);
        this.rightArm.render(matrices, vertices, light, overlay, red, green, blue, a);
        this.leftArm.render(matrices, vertices, light, overlay, red, green, blue, a);
        this.rightSmall.render(matrices, vertices, light, overlay, red, green, blue, a);
        this.leftSmall.render(matrices, vertices, light, overlay, red, green, blue, a);
    }
}
