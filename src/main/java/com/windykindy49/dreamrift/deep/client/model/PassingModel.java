package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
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
 * The one who goes by, drawn at four times this size. Nobody is meant to see it whole: it is made to be passed by, at arm's length, in the dark. First the blunt head with the long line of a mouth
 * that is shut; an eye; then the side, for a very long time; a fin that comes over one like a roof; and a tail that takes its leave.
 */
public class PassingModel extends SinglePartEntityModel<PassingEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_passing"), "main");
    /** Where the eye is on the head, told from the nose: how far to the side, how high from the middle and how far back, in texels. */
    public static final float EYE_X = 11.0F, EYE_Y = 3.4F, EYE_Z = 21.0F;
    /** The links of its long back, one after another, and how long each is. */
    public static final String[] BACK = {"trunk", "waist", "loin", "stem", "stalk"};
    private final ModelPart root, head;
    private final ModelPart[] back = new ModelPart[BACK.length], fins = new ModelPart[2], small = new ModelPart[2];

    public PassingModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part;
        this.head = part.getChild("head");
        ModelPart on = part;
        for (int i = 0; i < BACK.length; i++) {
            on = this.back[i] = on.getChild(BACK[i]);
        }
        for (int i = 0; i < 2; i++) {
            this.fins[i] = this.back[0].getChild("fin_" + (i == 0 ? "left" : "right"));
            this.small[i] = this.back[2].getChild("vane_" + (i == 0 ? "left" : "right"));
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(114, 0).cuboid(-11.0F, -9.5F, 2.0F, 22.0F, 17.0F, 34.0F).uv(156, 171).cuboid(-8.5F, -7.0F, -3.0F, 17.0F, 13.0F, 6.0F).uv(0, 100).cuboid(-9.5F, 5.5F, 1.0F, 19.0F, 6.0F, 33.0F), ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        head.addChild("lip", ModelPartBuilder.create().uv(142, 138).cuboid(-12.0F, 4.4F, -1.5F, 24.0F, 2.0F, 31.0F), ModelTransform.NONE);
        head.addChild("brow", ModelPartBuilder.create().uv(156, 190).cuboid(-12.0F, -1.2F, 13.0F, 24.0F, 2.0F, 15.0F), ModelTransform.NONE);
        ModelPartData trunk = root.addChild("trunk", ModelPartBuilder.create().uv(0, 0).cuboid(-12.5F, -11.0F, 0.0F, 25.0F, 23.0F, 32.0F), ModelTransform.pivot(0.0F, 11.0F, 35.0F));
        trunk.addChild("ridge0", ModelPartBuilder.create().uv(0, 170).cuboid(-1.5F, -13.5F, 3.0F, 3.0F, 4.0F, 26.0F), ModelTransform.NONE);
        trunk.addChild("throat", ModelPartBuilder.create().uv(0, 139).cuboid(-9.0F, 11.0F, -2.0F, 18.0F, 3.0F, 28.0F), ModelTransform.NONE);
        trunk.addChild("fin_left", ModelPartBuilder.create().uv(58, 199).cuboid(0.0F, -1.0F, -7.0F, 30.0F, 2.0F, 13.0F), ModelTransform.of(11.5F, 6.0F, 10.0F, 0.0F, -0.62F, 0.34F));
        trunk.addChild("fin_right", ModelPartBuilder.create().uv(58, 199).mirrored().cuboid(-30.0F, -1.0F, -7.0F, 30.0F, 2.0F, 13.0F), ModelTransform.of(-11.5F, 6.0F, 10.0F, 0.0F, 0.62F, -0.34F));
        ModelPartData waist = trunk.addChild("waist", ModelPartBuilder.create().uv(114, 51).cuboid(-11.5F, -10.0F, 0.0F, 23.0F, 21.0F, 30.0F), ModelTransform.pivot(0.0F, 0.4F, 31.0F));
        waist.addChild("ridge1", ModelPartBuilder.create().uv(58, 170).cuboid(-1.0F, -12.6F, 2.0F, 2.0F, 4.0F, 25.0F), ModelTransform.NONE);
        ModelPartData loin = waist.addChild("loin", ModelPartBuilder.create().uv(0, 55).cuboid(-9.0F, -8.5F, 0.0F, 18.0F, 17.0F, 28.0F), ModelTransform.pivot(0.0F, 0.0F, 29.0F));
        loin.addChild("ridge2", ModelPartBuilder.create().uv(92, 140).cuboid(-1.0F, -11.5F, 3.0F, 2.0F, 4.0F, 20.0F), ModelTransform.NONE);
        loin.addChild("vane_left", ModelPartBuilder.create().uv(214, 102).cuboid(0.0F, -0.5F, -3.0F, 12.0F, 1.0F, 8.0F), ModelTransform.of(8.0F, 5.0F, 12.0F, 0.0F, -0.7F, 0.4F));
        loin.addChild("vane_right", ModelPartBuilder.create().uv(214, 102).mirrored().cuboid(-12.0F, -0.5F, -3.0F, 12.0F, 1.0F, 8.0F), ModelTransform.of(-8.0F, 5.0F, 12.0F, 0.0F, 0.7F, -0.4F));
        ModelPartData stem = loin.addChild("stem", ModelPartBuilder.create().uv(142, 102).cuboid(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 24.0F), ModelTransform.pivot(0.0F, 0.4F, 27.0F));
        ModelPartData stalk = stem.addChild("stalk", ModelPartBuilder.create().uv(112, 171).cuboid(-3.0F, -3.5F, 0.0F, 6.0F, 7.0F, 16.0F), ModelTransform.pivot(0.0F, 0.0F, 23.0F));
        stalk.addChild("flag", ModelPartBuilder.create().uv(104, 102).cuboid(-0.5F, -17.0F, 0.0F, 1.0F, 20.0F, 18.0F).uv(226, 0).cuboid(-0.5F, 3.0F, 1.0F, 1.0F, 12.0F, 13.0F), ModelTransform.pivot(0.0F, 0.0F, 14.0F));
        return TexturedModelData.of(data, 256, 256);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    public ModelPart head() {
        return this.head;
    }

    /** The links of the back from the head on. */
    public ModelPart[] back() {
        return this.back;
    }

    @Override
    public void setAngles(PassingEntity one, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        this.pose(age, MathHelper.lerp(age - one.age, one.prevHeeds, one.heeds));
    }

    /** It hardly stirs: one long wave goes through it from the head to the tail, and the great fins rise and sink. */
    public void pose(float age, float heeds) {
        this.getPart().traverse().forEach(ModelPart::resetTransform);
        float t = age * 0.045F;
        this.head.yaw = 0.030F * MathHelper.sin(t);
        for (int i = 0; i < this.back.length; i++) {
            this.back[i].yaw = (0.020F + i * 0.026F) * MathHelper.sin(t - 0.7F * (i + 1));
            this.back[i].pitch = 0.012F * MathHelper.sin(t * 0.6F - i);
        }
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1.0F : -1.0F;
            this.fins[i].roll += s * (0.16F * MathHelper.sin(t * 0.8F) - 0.06F);
            this.fins[i].pitch += 0.08F * MathHelper.cos(t * 0.8F);
            this.small[i].roll += s * 0.14F * MathHelper.sin(t * 0.8F - 1.4F);
        }
    }
}
