package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.AnglerEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * The Angler, drawn at twice this size. Its lower jaw is sunk in the ground up to the gums, so that its teeth stand out of the silt like the stakes of an old fence, and whoever goes in between them to
 * its light is standing in the mouth. The rest of the head leans back over it, open.
 */
public class AnglerModel extends SinglePartEntityModel<AnglerEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_angler"), "main");
    /** How far the mouth stands open, in radians. */
    public static final float OPEN = 1.02F;
    private final ModelPart root, all, head, rod, reach, line, body, back, tail, finLeft, finRight;

    public AnglerModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part;
        this.all = part.getChild("all");
        this.head = this.all.getChild("head");
        this.rod = this.all.getChild("rod");
        this.reach = this.rod.getChild("reach");
        this.line = this.reach.getChild("line");
        this.body = this.all.getChild("body");
        this.back = this.body.getChild("back");
        this.tail = this.back.getChild("tail");
        this.finLeft = this.body.getChild("fin_left");
        this.finRight = this.body.getChild("fin_right");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData all = root.addChild("all", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        // the lower jaw: only its rim shows over the silt; the gullet behind it
        all.addChild("jaw", ModelPartBuilder.create().uv(80, 38).cuboid(-14.0F, 21.6F, -31.0F, 28.0F, 5.0F, 31.0F).uv(178, 82).cuboid(-11.0F, 20.6F, -5.0F, 22.0F, 3.0F, 7.0F), ModelTransform.NONE);
        all.addChild("gullet", ModelPartBuilder.create().uv(198, 30).cuboid(-11.0F, 7.0F, -1.0F, 22.0F, 16.0F, 7.0F), ModelTransform.NONE);
        // the lower teeth, a fence with a gap one goes in by
        all.addChild("stake0", ModelPartBuilder.create().uv(64, 39).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(-12.6F, 22.0F, -29.6F, 0.16F, 0.0F, -0.1F));
        all.addChild("stake1", ModelPartBuilder.create().uv(232, 0).cuboid(-1.0F, -11.0F, -1.0F, 2.0F, 13.0F, 2.0F), ModelTransform.of(-9.4F, 22.0F, -30.2F, 0.11F, 0.0F, -0.16F));
        all.addChild("stake2", ModelPartBuilder.create().uv(72, 63).cuboid(-1.0F, -6.5F, -1.0F, 2.0F, 8.5F, 2.0F), ModelTransform.of(-6.0F, 22.0F, -30.4F, 0.06F, 0.0F, -0.1F));
        all.addChild("stake3", ModelPartBuilder.create().uv(72, 39).cuboid(-1.0F, -7.5F, -1.0F, 2.0F, 9.5F, 2.0F), ModelTransform.of(5.0F, 22.0F, -30.4F, 0.16F, 0.0F, 0.16F));
        all.addChild("stake4", ModelPartBuilder.create().uv(240, 0).cuboid(-1.0F, -10.0F, -1.0F, 2.0F, 12.0F, 2.0F), ModelTransform.of(8.4F, 22.0F, -30.2F, 0.11F, 0.0F, 0.1F));
        all.addChild("stake5", ModelPartBuilder.create().uv(64, 51).cuboid(-1.0F, -8.5F, -1.0F, 2.0F, 10.5F, 2.0F), ModelTransform.of(11.4F, 22.0F, -29.4F, 0.06F, 0.0F, 0.16F));
        all.addChild("post0", ModelPartBuilder.create().uv(248, 14).cuboid(-1.0F, -9.0F, -1.0F, 2.0F, 11.0F, 2.0F), ModelTransform.of(-13.0F, 22.0F, -22.0F, 0.05F, 0.0F, -0.16F));
        all.addChild("post1", ModelPartBuilder.create().uv(244, 64).cuboid(-1.0F, -6.5F, -1.0F, 2.0F, 8.5F, 2.0F), ModelTransform.of(-13.2F, 22.0F, -14.0F, 0.05F, 0.0F, -0.16F));
        all.addChild("post2", ModelPartBuilder.create().uv(248, 0).cuboid(-1.0F, -9.5F, -1.0F, 2.0F, 11.5F, 2.0F), ModelTransform.of(-12.6F, 22.0F, -7.0F, 0.05F, 0.0F, -0.16F));
        all.addChild("post3", ModelPartBuilder.create().uv(72, 51).cuboid(-1.0F, -7.5F, -1.0F, 2.0F, 9.5F, 2.0F), ModelTransform.of(13.0F, 22.0F, -21.0F, 0.05F, 0.0F, 0.16F));
        all.addChild("post4", ModelPartBuilder.create().uv(240, 14).cuboid(-1.0F, -9.5F, -1.0F, 2.0F, 11.5F, 2.0F), ModelTransform.of(13.2F, 22.0F, -13.0F, 0.05F, 0.0F, 0.16F));
        all.addChild("post5", ModelPartBuilder.create().uv(244, 74).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(12.6F, 22.0F, -6.0F, 0.05F, 0.0F, 0.16F));
        // the head over it, hinged at the back of the mouth; its teeth hang from it
        ModelPartData head = all.addChild("head", ModelPartBuilder.create().uv(80, 0).cuboid(-14.0F, -9.0F, -27.0F, 28.0F, 9.0F, 29.0F).uv(94, 74).cuboid(-11.0F, -13.0F, -20.0F, 22.0F, 5.0F, 20.0F).uv(94, 99).cuboid(-15.0F, -6.0F, -14.0F, 30.0F, 7.0F, 14.0F), ModelTransform.pivot(0.0F, 17.0F, 2.0F));
        head.addChild("palate", ModelPartBuilder.create().uv(0, 74).cuboid(-11.5F, -1.2F, -25.0F, 23.0F, 3.0F, 24.0F), ModelTransform.NONE);
        head.addChild("fang0", ModelPartBuilder.create().uv(236, 82).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(-11.8F, 0.0F, -25.4F, -0.1F, 0.0F, 0.07F));
        head.addChild("fang1", ModelPartBuilder.create().uv(232, 15).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 11.0F, 2.0F), ModelTransform.of(-8.2F, 0.0F, -26.0F, -0.1F, 0.0F, 0.07F));
        head.addChild("fang2", ModelPartBuilder.create().uv(198, 92).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(-4.2F, 0.0F, -26.2F, -0.1F, 0.0F, 0.07F));
        head.addChild("fang3", ModelPartBuilder.create().uv(228, 53).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 9.5F, 2.0F), ModelTransform.of(0.0F, 0.0F, -26.2F, -0.1F, 0.0F, -0.07F));
        head.addChild("fang4", ModelPartBuilder.create().uv(244, 84).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(4.6F, 0.0F, -26.2F, -0.1F, 0.0F, -0.07F));
        head.addChild("fang5", ModelPartBuilder.create().uv(236, 53).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 10.5F, 2.0F), ModelTransform.of(8.6F, 0.0F, -26.0F, -0.1F, 0.0F, -0.07F));
        head.addChild("fang6", ModelPartBuilder.create().uv(182, 92).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(12.0F, 0.0F, -25.2F, -0.1F, 0.0F, -0.07F));
        head.addChild("tusk0", ModelPartBuilder.create().uv(244, 53).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 9.0F, 2.0F), ModelTransform.of(-12.4F, 0.0F, -17.0F, 0.0F, 0.0F, 0.12F));
        head.addChild("tusk1", ModelPartBuilder.create().uv(206, 92).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(-12.6F, 0.0F, -9.0F, 0.0F, 0.0F, 0.12F));
        head.addChild("tusk2", ModelPartBuilder.create().uv(190, 92).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(12.4F, 0.0F, -16.0F, 0.0F, 0.0F, -0.12F));
        head.addChild("tusk3", ModelPartBuilder.create().uv(64, 63).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 9.0F, 2.0F), ModelTransform.of(12.6F, 0.0F, -8.0F, 0.0F, 0.0F, -0.12F));
        head.addChild("eye_left", ModelPartBuilder.create().uv(228, 65).cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(11.2F, -10.2F, -17.0F));
        head.addChild("eye_right", ModelPartBuilder.create().uv(228, 65).mirrored().cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(-11.2F, -10.2F, -17.0F));
        head.addChild("wart_left", ModelPartBuilder.create().uv(178, 74).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.pivot(6.5F, -13.4F, -9.0F));
        head.addChild("wart_right", ModelPartBuilder.create().uv(178, 74).mirrored().cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.pivot(-6.5F, -13.4F, -9.0F));
        // the rod grows out of its brow, over the mouth, and lets the line down before the teeth
        ModelPartData rod = all.addChild("rod", ModelPartBuilder.create().uv(220, 0).cuboid(-0.75F, -20.0F, -0.75F, 1.5F, 20.0F, 1.5F), ModelTransform.of(0.0F, 2.0F, 3.0F, 0.62F, 0.0F, 0.0F));
        ModelPartData reach = rod.addChild("reach", ModelPartBuilder.create().uv(228, 0).cuboid(-0.5F, -19.0F, -0.5F, 1.0F, 19.0F, 1.0F), ModelTransform.of(0.0F, -19.4F, 0.0F, 0.86F, 0.0F, 0.0F));
        reach.addChild("line", ModelPartBuilder.create().uv(232, 0).cuboid(-0.25F, 0.0F, -0.25F, 0.5F, 20.0F, 0.5F), ModelTransform.of(0.0F, -18.6F, 0.0F, -1.48F, 0.0F, 0.0F));
        // what is behind it, going back into the dark
        ModelPartData body = all.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-12.0F, -13.0F, -3.0F, 24.0F, 23.0F, 16.0F), ModelTransform.of(0.0F, 15.0F, 8.0F, -0.1F, 0.0F, 0.0F));
        ModelPartData back = body.addChild("back", ModelPartBuilder.create().uv(0, 39).cuboid(-8.5F, -9.0F, 0.0F, 17.0F, 17.0F, 15.0F), ModelTransform.pivot(0.0F, -1.0F, 12.0F));
        ModelPartData tail = back.addChild("tail", ModelPartBuilder.create().uv(198, 53).cuboid(-3.5F, -5.0F, 0.0F, 7.0F, 10.0F, 8.0F).uv(194, 0).cuboid(-0.5F, -9.0F, 6.0F, 1.0F, 18.0F, 12.0F), ModelTransform.pivot(0.0F, -0.5F, 14.0F));
        body.addChild("spine0", ModelPartBuilder.create().uv(228, 20).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 9.0F, 1.0F), ModelTransform.of(0.0F, -13.0F, 1.0F, -0.45F, 0.0F, 0.0F));
        body.addChild("spine1", ModelPartBuilder.create().uv(220, 22).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, -13.0F, 6.0F, -0.45F, 0.0F, 0.0F));
        body.addChild("spine2", ModelPartBuilder.create().uv(224, 22).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F), ModelTransform.of(0.0F, -12.6F, 11.0F, -0.45F, 0.0F, 0.0F));
        body.addChild("fin_left", ModelPartBuilder.create().uv(198, 71).cuboid(0.0F, -0.5F, -5.0F, 13.0F, 1.0F, 10.0F), ModelTransform.of(11.0F, 6.0F, 4.0F, 0.0F, -0.35F, 0.28F));
        body.addChild("fin_right", ModelPartBuilder.create().uv(198, 71).mirrored().cuboid(-13.0F, -0.5F, -5.0F, 13.0F, 1.0F, 10.0F), ModelTransform.of(-11.0F, 6.0F, 4.0F, 0.0F, 0.35F, -0.28F));
        return TexturedModelData.of(data, 256, 128);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(AnglerEntity one, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        this.pose(age, one.mode(), one.modeAge + age - one.age, one.deathTime);
    }

    /** One moment of it: how old it is, what it does and for how long, and how long it has been dead. */
    public void pose(float age, int mode, float t, int dead) {
        this.getPart().traverse().forEach(ModelPart::resetTransform);
        float breath = MathHelper.sin(age * 0.05F), slow = MathHelper.sin(age * 0.023F);
        float open = OPEN + 0.035F * breath, down = 0.0F;
        if (mode == 1) {
            // it shuts in five ticks, faster towards the end, and what is between is between
            float k = MathHelper.clamp(t / 5.0F, 0.0F, 1.0F);
            open = MathHelper.lerp(k * k, OPEN, 0.06F);
            down = MathHelper.clamp((t - 18.0F) / 28.0F, 0.0F, 1.0F);
            open += 0.05F * MathHelper.sin(t * 0.9F) * MathHelper.clamp(1.0F - (t - 5.0F) / 9.0F, 0.0F, 1.0F) * k;
        } else if (mode == 2) {
            // found out, it shuts its mouth on nothing, slowly, and goes back into the ground
            float k = MathHelper.clamp(t / 16.0F, 0.0F, 1.0F);
            open = MathHelper.lerp(k * k * (3.0F - 2.0F * k), OPEN, 0.10F);
            down = MathHelper.clamp((t - 10.0F) / 34.0F, 0.0F, 1.0F);
        }
        if (dead > 0) {
            float k = MathHelper.clamp(dead / 18.0F, 0.0F, 1.0F);
            open = MathHelper.lerp(k, open, 0.35F);
            down = k * k * 0.8F;
        }
        down = down * down * (3.0F - 2.0F * down);
        this.all.pivotY += down * 27.0F;
        this.all.pivotZ += down * 5.0F;
        this.head.pitch = -open;
        this.rod.pitch += 0.03F * slow - (OPEN - open) * 0.12F;
        this.reach.pitch += 0.05F * breath;
        // the line hangs down whatever the rod does
        this.line.pitch = -this.rod.pitch - this.reach.pitch + 0.03F * slow;
        this.body.pitch += 0.02F * breath;
        this.back.yaw = 0.07F * slow;
        this.tail.yaw = 0.16F * MathHelper.sin(age * 0.03F + 0.8F);
        this.finLeft.roll += 0.10F * breath;
        this.finRight.roll -= 0.10F * breath;
    }
}
