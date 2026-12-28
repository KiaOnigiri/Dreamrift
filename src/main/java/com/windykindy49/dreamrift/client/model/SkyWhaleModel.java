package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.SkyWhaleEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/**
 * A sky whale, drawn at half size and doubled by its renderer: a deep body that narrows to the flukes, a head with a great grooved jaw, two jointed
 * fins, and an island set into its back, held between folds of its hide. The top of the island is where one stands; it is the nought of the model's
 * height. Whatever of the whale lies outside the island is a block lower, so that at a bank its head and tail pass under the stream and not through it.
 */
public class SkyWhaleModel extends EntityModel<SkyWhaleEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sky_whale"), "main");
    private final ModelPart root, body, head, jaw, tail, tail2, tail3, flukes, flukeLeft, flukeRight, finLeft, finRight, finTipLeft, finTipRight, crown, bush;
    private final ModelPart[] island;

    public SkyWhaleModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.flukes = this.tail3.getChild("flukes");
        this.flukeLeft = this.flukes.getChild("fluke_left");
        this.flukeRight = this.flukes.getChild("fluke_right");
        this.finLeft = this.body.getChild("fin_left");
        this.finRight = this.body.getChild("fin_right");
        this.finTipLeft = this.finLeft.getChild("fin_tip_left");
        this.finTipRight = this.finRight.getChild("fin_tip_right");
        this.crown = this.root.getChild("crown");
        this.bush = this.root.getChild("bush");
        this.island = new ModelPart[]{this.root.getChild("island"), this.root.getChild("trunk"), this.crown, this.bush, this.root.getChild("boulder"),
            this.body.getChild("saddle"), this.body.getChild("rim_left"), this.body.getChild("rim_right"), this.body.getChild("rim_fore"), this.body.getChild("rim_aft")};
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.NONE);
        // the island: its corners cut, so that it is no board
        root.addChild("island", ModelPartBuilder.create().uv(104, 129).cuboid(-28.0F, 0.0F, -25.0F, 56.0F, 4.0F, 50.0F).uv(0, 235).cuboid(-24.0F, 0.0F, -28.0F, 48.0F, 4.0F, 3.0F).uv(0, 242).cuboid(-24.0F, 0.0F, 25.0F, 48.0F, 4.0F, 3.0F), ModelTransform.NONE);
        // the trunk of it: the wide fore part, the narrower hind part, the belly; and the hump and the folds of hide the island is set in
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(240, 0).cuboid(-32.0F, 8.0F, -42.0F, 64.0F, 19.0F, 50.0F).uv(316, 129).cuboid(-28.0F, 9.0F, 6.0F, 56.0F, 17.0F, 30.0F).uv(0, 0).cuboid(-25.0F, 25.0F, -44.0F, 50.0F, 8.0F, 70.0F), ModelTransform.NONE);
        body.addChild("saddle", ModelPartBuilder.create().uv(240, 69).cuboid(-26.0F, 4.0F, -27.0F, 52.0F, 6.0F, 54.0F), ModelTransform.NONE);
        body.addChild("rim_left", ModelPartBuilder.create().uv(0, 78).cuboid(27.0F, 2.0F, -24.0F, 4.0F, 8.0F, 48.0F), ModelTransform.NONE);
        body.addChild("rim_right", ModelPartBuilder.create().uv(0, 78).mirrored().cuboid(-31.0F, 2.0F, -24.0F, 4.0F, 8.0F, 48.0F), ModelTransform.NONE);
        body.addChild("rim_fore", ModelPartBuilder.create().uv(352, 233).cuboid(-23.0F, 6.0F, -31.0F, 46.0F, 4.0F, 5.0F), ModelTransform.NONE);
        body.addChild("rim_aft", ModelPartBuilder.create().uv(178, 234).cuboid(-23.0F, 6.0F, 26.0F, 46.0F, 4.0F, 5.0F), ModelTransform.NONE);
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(0, 183).cuboid(-27.0F, -7.0F, -19.0F, 54.0F, 14.0F, 22.0F).uv(246, 215).cuboid(-23.0F, -5.5F, -24.0F, 46.0F, 12.0F, 7.0F).uv(0, 165).cuboid(-17.0F, -4.0F, -28.0F, 34.0F, 10.0F, 6.0F).uv(66, 219).cuboid(-8.0F, -9.0F, -12.0F, 16.0F, 3.0F, 11.0F), ModelTransform.pivot(0.0F, 16.0F, -40.0F));
        head.addChild("eye_left", ModelPartBuilder.create().uv(484, 0).cuboid(26.4F, -1.6F, -10.0F, 2.0F, 7.0F, 9.0F), ModelTransform.NONE);
        head.addChild("eye_right", ModelPartBuilder.create().uv(484, 0).mirrored().cuboid(-28.4F, -1.6F, -10.0F, 2.0F, 7.0F, 9.0F), ModelTransform.NONE);
        head.addChild("jaw", ModelPartBuilder.create().uv(316, 176).cuboid(-29.0F, 1.0F, -25.0F, 58.0F, 13.0F, 26.0F).uv(352, 215).cuboid(-25.0F, 2.0F, -30.0F, 50.0F, 11.0F, 7.0F).uv(104, 114).cuboid(-19.0F, 2.6F, -34.0F, 38.0F, 8.0F, 6.0F), ModelTransform.pivot(0.0F, 5.0F, 4.0F));
        ModelPartData tail = body.addChild("tail", ModelPartBuilder.create().uv(104, 78).cuboid(-21.0F, -6.0F, -1.0F, 42.0F, 15.0F, 21.0F).uv(192, 114).cuboid(-1.5F, -8.0F, 3.0F, 3.0F, 3.0F, 10.0F).uv(488, 58).cuboid(-1.0F, -10.0F, 7.5F, 2.0F, 3.0F, 5.0F), ModelTransform.pivot(0.0F, 16.0F, 34.0F));
        ModelPartData tail2 = tail.addChild("tail2", ModelPartBuilder.create().uv(0, 134).cuboid(-14.0F, -4.0F, -1.0F, 28.0F, 12.0F, 19.0F), ModelTransform.pivot(0.0F, 0.0F, 19.0F));
        ModelPartData tail3 = tail2.addChild("tail3", ModelPartBuilder.create().uv(234, 183).cuboid(-8.0F, -3.0F, -1.0F, 16.0F, 8.0F, 16.0F), ModelTransform.pivot(0.0F, 1.0F, 17.0F));
        ModelPartData flukes = tail3.addChild("flukes", ModelPartBuilder.create().uv(0, 219).cuboid(-10.0F, -1.5F, -4.0F, 20.0F, 3.0F, 13.0F), ModelTransform.pivot(0.0F, 1.0F, 12.0F));
        flukes.addChild("fluke_left", ModelPartBuilder.create().uv(152, 211).cuboid(0.0F, -0.5F, -4.0F, 28.0F, 1.0F, 19.0F), ModelTransform.NONE);
        flukes.addChild("fluke_right", ModelPartBuilder.create().uv(152, 211).mirrored().cuboid(-28.0F, -0.5F, -4.0F, 28.0F, 1.0F, 19.0F), ModelTransform.NONE);
        ModelPartData finLeft = body.addChild("fin_left", ModelPartBuilder.create().uv(452, 106).cuboid(-3.0F, -1.5F, -7.0F, 15.0F, 3.0F, 14.0F), ModelTransform.pivot(31.0F, 24.0F, -24.0F));
        finLeft.addChild("fin_tip_left", ModelPartBuilder.create().uv(120, 231).cuboid(-1.0F, -0.5F, -6.0F, 17.0F, 1.0F, 12.0F), ModelTransform.pivot(11.0F, 0.0F, 0.0F));
        ModelPartData finRight = body.addChild("fin_right", ModelPartBuilder.create().uv(452, 106).mirrored().cuboid(-12.0F, -1.5F, -7.0F, 15.0F, 3.0F, 14.0F), ModelTransform.pivot(-31.0F, 24.0F, -24.0F));
        finRight.addChild("fin_tip_right", ModelPartBuilder.create().uv(120, 231).mirrored().cuboid(-16.0F, -0.5F, -6.0F, 17.0F, 1.0F, 12.0F), ModelTransform.pivot(-11.0F, 0.0F, 0.0F));
        // what grows on the island: a sleep tree with a layered crown, a bush, a stone
        root.addChild("trunk", ModelPartBuilder.create().uv(468, 0).cuboid(-2.0F, -23.0F, -2.0F, 4.0F, 24.0F, 4.0F), ModelTransform.pivot(9.0F, 0.0F, 7.0F));
        root.addChild("crown", ModelPartBuilder.create().uv(152, 183).cuboid(-11.0F, -8.0F, -10.0F, 21.0F, 8.0F, 20.0F).uv(452, 69).cuboid(-7.0F, -13.0F, -7.0F, 15.0F, 6.0F, 13.0F).uv(468, 28).cuboid(3.0F, -5.0F, -13.0F, 11.0F, 6.0F, 11.0F), ModelTransform.pivot(9.0F, -20.0F, 7.0F));
        root.addChild("bush", ModelPartBuilder.create().uv(452, 88).cuboid(-6.0F, -6.0F, -6.0F, 12.0F, 7.0F, 11.0F).uv(484, 16).cuboid(-3.0F, -9.0F, -4.0F, 7.0F, 4.0F, 7.0F), ModelTransform.pivot(-13.0F, 0.0F, -11.0F));
        root.addChild("boulder", ModelPartBuilder.create().uv(468, 45).cuboid(-5.0F, -4.0F, -4.0F, 9.0F, 5.0F, 8.0F).uv(468, 58).cuboid(-8.0F, -2.0F, 1.0F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(17.0F, 0.0F, -15.0F));
        return TexturedModelData.of(data, 512, 256);
    }

    @Override
    public void setAngles(SkyWhaleEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.swim(animationProgress * 0.045F + entity.getId(), limbDistance);
    }

    /** Whether the island on its back is drawn, with what grows there: a calf has none yet. */
    public void setIsland(boolean shown) {
        for (ModelPart part : this.island) {
            part.visible = shown;
        }
    }

    /** Poses it as swimming: at a moment of its own slow time, turning so hard (-1 to 1). */
    public void swim(float t, float limbDistance) {
        // limbDistance carries how hard it is turning: the tail leads the turn and the head looks into it. Its back stays level: one can stand there
        // (it hangs a little, so that at the top of the stroke it is still lower than a stream)
        this.tail.pitch = MathHelper.sin(t) * 0.09F - 0.10F;
        this.tail2.pitch = MathHelper.sin(t - 0.6F) * 0.14F - 0.06F;
        this.tail3.pitch = MathHelper.sin(t - 1.2F) * 0.19F;
        this.flukes.pitch = MathHelper.sin(t - 1.8F) * 0.30F;                    // the flukes finish the stroke the tail began
        this.flukeLeft.roll = MathHelper.sin(t - 2.4F) * 0.12F;                  // and their ends come last of all
        this.flukeRight.roll = -this.flukeLeft.roll;
        this.tail.yaw = limbDistance * 0.34F;
        this.tail2.yaw = limbDistance * 0.36F;
        this.tail3.yaw = limbDistance * 0.36F;
        this.flukes.roll = limbDistance * 0.2F;
        this.head.pitch = MathHelper.sin(t * 0.5F) * 0.02F - MathHelper.sin(t) * 0.015F;
        this.head.yaw = -limbDistance * 0.08F;
        this.jaw.pitch = 0.012F + Math.max(0.0F, MathHelper.sin(t * 0.31F)) * 0.035F;   // it breathes through a mouth never quite shut
        // the fins scull: down and a little back, up and a little forward, the two not quite together; the end of a fin follows its root
        float left = MathHelper.sin(t * 0.8F), right = MathHelper.sin(t * 0.8F + 0.35F);
        this.finLeft.roll = 0.28F + left * 0.20F + limbDistance * 0.15F;
        this.finRight.roll = -0.28F - right * 0.20F + limbDistance * 0.15F;
        this.finTipLeft.roll = 0.08F + MathHelper.sin(t * 0.8F - 0.8F) * 0.20F;
        this.finTipRight.roll = -0.08F - MathHelper.sin(t * 0.8F - 0.45F) * 0.20F;
        this.finLeft.yaw = -0.30F + MathHelper.cos(t * 0.8F) * 0.10F;
        this.finRight.yaw = 0.30F - MathHelper.cos(t * 0.8F + 0.35F) * 0.10F;
        this.finTipLeft.yaw = -0.16F;
        this.finTipRight.yaw = 0.16F;
        this.finLeft.pitch = left * 0.10F;
        this.finRight.pitch = right * 0.10F;
        this.body.pivotY = MathHelper.sin(t * 0.6F) * 0.5F;
        // what grows on its back leans with the going
        this.crown.roll = MathHelper.sin(t * 0.7F) * 0.03F + limbDistance * 0.05F;
        this.crown.pitch = MathHelper.sin(t * 0.9F + 1.0F) * 0.02F;
        this.bush.roll = MathHelper.sin(t * 0.8F + 2.0F) * 0.04F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }

    /** Puts the stack where its body stands: a calf, which is the same whale and a small one, may have a collar. */
    public void toNeck(MatrixStack matrices) {
        this.root.rotate(matrices);
        this.body.rotate(matrices);
    }
}
