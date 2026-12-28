package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import net.minecraft.client.model.Dilation;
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
 * The ferrywoman on her bench: bent a little over her knitting, a yellow raincoat with a cape, a fisherman's hat with its brim long behind, a grey plait over
 * one shoulder, rubber boots. Two needles, a ball of thread by her, and the net: over her knees, down to the boards and on along them.
 */
public class FerrywomanModel extends SinglePartEntityModel<FerrywomanEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_ferrywoman"), "main");
    private final ModelPart root, body, head, plait, plaitEnd, rightArm, leftArm, rightFore, leftFore, rightNeedle, leftNeedle, hammer, rightShin, leftShin, lap, fall, floor, ball;

    public FerrywomanModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part;
        this.body = part.getChild("body");
        this.head = this.body.getChild("head");
        this.plait = this.body.getChild("plait");
        this.plaitEnd = this.plait.getChild("plait_end");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightFore = this.rightArm.getChild("right_fore");
        this.leftFore = this.leftArm.getChild("left_fore");
        this.rightNeedle = this.rightFore.getChild("right_needle");
        this.leftNeedle = this.leftFore.getChild("left_needle");
        this.hammer = this.rightFore.getChild("hammer");
        this.rightShin = part.getChild("right_shin");
        this.leftShin = part.getChild("left_shin");
        this.lap = part.getChild("net_lap");
        this.fall = this.lap.getChild("net_fall");
        this.floor = part.getChild("net_floor");
        this.ball = part.getChild("ball");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, -12.0F, -3.0F, 10.0F, 12.0F, 6.0F), ModelTransform.of(0.0F, 24.0F, 1.0F, 0.16F, 0.0F, 0.0F));
        body.addChild("cape", ModelPartBuilder.create().uv(48, 28).cuboid(-6.0F, -12.6F, -4.0F, 12.0F, 5.0F, 8.0F), ModelTransform.NONE);
        body.addChild("neckerchief", ModelPartBuilder.create().uv(16, 51).cuboid(-3.0F, -13.6F, -3.4F, 6.0F, 2.0F, 6.0F), ModelTransform.NONE);
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(74, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 7.0F), ModelTransform.pivot(0.0F, -12.6F, -0.6F));
        head.addChild("nose", ModelPartBuilder.create().uv(116, 35).cuboid(-1.0F, -4.0F, -5.4F, 2.0F, 3.0F, 2.0F), ModelTransform.NONE);
        head.addChild("hair", ModelPartBuilder.create().uv(88, 28).cuboid(-4.5F, -7.0F, -1.5F, 9.0F, 7.0F, 5.0F, new Dilation(0.04F)), ModelTransform.NONE);
        head.addChild("hat", ModelPartBuilder.create().uv(94, 15).cuboid(-4.5F, -11.0F, -4.0F, 9.0F, 5.0F, 8.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 0.0F, -0.06F, 0.0F, 0.0F));
        head.addChild("brim", ModelPartBuilder.create().uv(0, 28).cuboid(-6.0F, -6.8F, -6.0F, 12.0F, 1.0F, 12.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, -0.06F, 0.0F, 0.0F));
        head.addChild("brim_back", ModelPartBuilder.create().uv(40, 58).cuboid(-5.0F, 0.0F, 0.0F, 10.0F, 1.0F, 5.0F), ModelTransform.of(0.0F, -6.5F, 5.4F, -0.62F, 0.0F, 0.0F));
        ModelPartData plait = body.addChild("plait", ModelPartBuilder.create().uv(24, 18).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new Dilation(0.04F)), ModelTransform.pivot(3.4F, -13.0F, -3.6F));
        plait.addChild("plait_end", ModelPartBuilder.create().uv(116, 28).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.pivot(0.0F, 4.6F, 0.0F));
        ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().uv(0, 41).cuboid(-3.0F, -1.0F, -2.0F, 4.0F, 7.0F, 4.0F), ModelTransform.of(-5.0F, -11.0F, 0.0F, -0.35F, 0.0F, 0.12F));
        ModelPartData rightFore = rightArm.addChild("right_fore", ModelPartBuilder.create().uv(104, 40).cuboid(-2.0F, -2.0F, -6.0F, 4.0F, 4.0F, 7.0F), ModelTransform.of(-1.0F, 5.4F, 0.0F, 0.30F, -0.55F, 0.0F));
        rightFore.addChild("right_hand", ModelPartBuilder.create().uv(0, 52).cuboid(-1.5F, -1.5F, -8.0F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
        rightFore.addChild("right_needle", ModelPartBuilder.create().uv(0, 18).cuboid(-0.5F, -0.5F, -8.0F, 1.0F, 1.0F, 9.0F), ModelTransform.of(0.0F, -1.2F, -6.5F, -0.15F, -0.70F, 0.0F));
        rightFore.addChild("hammer", ModelPartBuilder.create().uv(20, 18).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 9.0F, 1.0F).uv(104, 51).cuboid(-1.0F, -10.0F, -2.5F, 2.0F, 2.0F, 5.0F), ModelTransform.pivot(0.0F, 0.0F, -6.6F));
        ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(0, 41).mirrored().cuboid(-1.0F, -1.0F, -2.0F, 4.0F, 7.0F, 4.0F), ModelTransform.of(5.0F, -11.0F, 0.0F, -0.35F, 0.0F, -0.12F));
        ModelPartData leftFore = leftArm.addChild("left_fore", ModelPartBuilder.create().uv(104, 40).mirrored().cuboid(-2.0F, -2.0F, -6.0F, 4.0F, 4.0F, 7.0F), ModelTransform.of(1.0F, 5.4F, 0.0F, 0.30F, 0.55F, 0.0F));
        leftFore.addChild("left_hand", ModelPartBuilder.create().uv(0, 52).mirrored().cuboid(-1.5F, -1.5F, -8.0F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
        leftFore.addChild("left_needle", ModelPartBuilder.create().uv(0, 18).mirrored().cuboid(-0.5F, -0.5F, -8.0F, 1.0F, 1.0F, 9.0F), ModelTransform.of(0.0F, -1.2F, -6.5F, -0.15F, 0.70F, 0.0F));
        // the coat over her knees, and what is under them
        root.addChild("knees", ModelPartBuilder.create().uv(32, 0).cuboid(-5.5F, -5.0F, -10.0F, 11.0F, 5.0F, 10.0F), ModelTransform.pivot(0.0F, 24.4F, 0.0F));
        root.addChild("hem", ModelPartBuilder.create().uv(40, 51).cuboid(-5.5F, -1.0F, -10.6F, 11.0F, 4.0F, 3.0F, new Dilation(0.04F)), ModelTransform.pivot(0.0F, 24.4F, 0.0F));
        ModelPartData rightShin = root.addChild("right_shin", ModelPartBuilder.create().uv(88, 40).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F), ModelTransform.pivot(-2.8F, 24.0F, -7.6F));
        rightShin.addChild("right_toe", ModelPartBuilder.create().uv(68, 51).cuboid(-2.0F, 5.0F, -5.0F, 4.0F, 3.0F, 4.0F, new Dilation(0.04F)), ModelTransform.NONE);
        ModelPartData leftShin = root.addChild("left_shin", ModelPartBuilder.create().uv(88, 40).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F), ModelTransform.pivot(2.8F, 24.0F, -7.6F));
        leftShin.addChild("left_toe", ModelPartBuilder.create().uv(68, 51).mirrored().cuboid(-2.0F, 5.0F, -5.0F, 4.0F, 3.0F, 4.0F, new Dilation(0.04F)), ModelTransform.NONE);
        // the net she knits: from her hands to her lap, over the knees, and along the boards
        ModelPartData lap = root.addChild("net_lap", ModelPartBuilder.create().uv(16, 41).cuboid(-6.0F, 0.0F, -11.0F, 12.0F, 0.0F, 10.0F, Flat.Y), ModelTransform.pivot(0.0F, 19.1F, 0.0F));
        lap.addChild("net_fall", ModelPartBuilder.create().uv(104, 0).cuboid(-6.0F, 0.0F, 0.0F, 12.0F, 13.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 0.0F, -11.0F));
        root.addChild("net_floor", ModelPartBuilder.create().uv(32, 15).cuboid(-9.0F, 0.0F, -12.0F, 18.0F, 0.0F, 13.0F, Flat.Y), ModelTransform.pivot(-1.0F, 31.8F, -11.5F));
        root.addChild("ball", ModelPartBuilder.create().uv(60, 41).cuboid(-2.5F, -5.0F, -2.5F, 5.0F, 5.0F, 5.0F), ModelTransform.pivot(10.0F, 24.0F, -2.0F));
        return TexturedModelData.of(data, 128, 64);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(FerrywomanEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        this.knit(age, headYaw, headPitch, entity.speaking(), entity.topic().equals("cross"), entity.works());
        float nods = MathHelper.lerp(age - entity.age, entity.prevNods, entity.nods);
        if (nods > 0.01F) {
            this.nod(age, nods);
        }
    }

    /** For the pictures: a moment of her asleep. */
    public void asleep(float age) {
        this.knit(age, 0.0F, 24.0F, false, false, false);
        this.nod(age, 1.0F);
    }

    /** She has dropped off over her net: her chin is on her breast, the needles lie still, and it is only by her back that one sees her breathe. */
    public void nod(float age, float k) {
        k = k * k * (3.0F - 2.0F * k);
        float breath = MathHelper.sin(age * 0.045F);
        this.body.pitch = MathHelper.lerp(k, this.body.pitch, 0.25F + breath * 0.022F);
        this.head.pitch = MathHelper.lerp(k, this.head.pitch, 0.86F + breath * 0.035F);
        this.head.yaw = MathHelper.lerp(k, this.head.yaw, 0.14F);
        this.head.roll = MathHelper.lerp(k, this.head.roll, 0.15F);
        this.rightArm.pitch = MathHelper.lerp(k, this.rightArm.pitch, -0.45F - breath * 0.02F);
        this.leftArm.pitch = MathHelper.lerp(k, this.leftArm.pitch, -0.45F - breath * 0.02F);
        this.rightFore.pitch = MathHelper.lerp(k, this.rightFore.pitch, 0.31F);
        this.leftFore.pitch = MathHelper.lerp(k, this.leftFore.pitch, 0.31F);
        this.rightNeedle.yaw = MathHelper.lerp(k, this.rightNeedle.yaw, -0.86F);
        this.rightNeedle.pitch = MathHelper.lerp(k, this.rightNeedle.pitch, -0.12F);
        this.leftNeedle.yaw = MathHelper.lerp(k, this.leftNeedle.yaw, 0.80F);
        this.plait.pitch = MathHelper.lerp(k, this.plait.pitch, -this.body.pitch - 0.30F);
        this.leftShin.pitch *= 1.0F - k;
    }

    /** talks: she looks up and her needles slow; cross: she shakes her head over the thread she has lost; works: a hammer in her hand. */
    public void knit(float age, float headYaw, float headPitch, boolean talks, boolean cross, boolean works) {
        float breath = MathHelper.sin(age * 0.06F), stitch = age * (talks ? 0.22F : 0.42F);
        this.body.pitch = 0.16F + breath * 0.012F;
        this.head.yaw = headYaw * 0.017453292F + (cross ? MathHelper.sin(age * 0.55F) * 0.16F : 0.0F);
        this.head.pitch = headPitch * 0.017453292F - 0.10F + (talks ? MathHelper.sin(age * 0.31F) * MathHelper.sin(age * 0.07F) * 0.07F : 0.0F);
        this.head.roll = MathHelper.sin(age * 0.035F) * 0.03F;
        float a = MathHelper.sin(stitch), b = MathHelper.cos(stitch);
        this.rightArm.pitch = -0.35F + breath * 0.02F;
        this.leftArm.pitch = -0.35F + breath * 0.02F;
        this.rightFore.pitch = 0.30F + a * 0.06F;
        this.leftFore.pitch = 0.30F - a * 0.05F;
        this.rightFore.yaw = -0.55F + b * 0.07F;
        this.leftFore.yaw = 0.55F - b * 0.04F;
        this.rightNeedle.yaw = -0.70F + a * 0.24F;
        this.rightNeedle.pitch = -0.15F + b * 0.18F;
        this.leftNeedle.yaw = 0.70F + b * 0.08F;
        this.hammer.visible = works;
        this.rightNeedle.visible = !works;
        if (works) {
            float k = Math.abs(MathHelper.sin(age * 0.32F));
            this.rightArm.pitch = -0.7F - k * 0.9F;
            this.rightFore.pitch = -0.5F + k * 0.3F;
            this.rightFore.yaw = -0.2F;
            this.hammer.pitch = 0.9F - k * 0.8F;
        }
        this.plait.pitch = -this.body.pitch + 0.10F + breath * 0.02F;
        this.plaitEnd.pitch = 0.05F + MathHelper.sin(age * 0.06F - 0.8F) * 0.04F;
        // one foot keeps time
        this.leftShin.pitch = Math.max(0.0F, MathHelper.sin(age * 0.12F)) * -0.09F;
        this.rightShin.pitch = 0.04F;
        this.lap.pitch = a * 0.006F;
        this.fall.pitch = 0.03F + MathHelper.sin(age * 0.05F) * 0.035F;
        this.floor.yaw = 0.12F;
        // the ball gives thread and turns
        this.ball.pitch = MathHelper.sin(age * 0.013F) * 0.4F;
        this.ball.yaw = age * 0.012F % 6.2832F;
    }
}
