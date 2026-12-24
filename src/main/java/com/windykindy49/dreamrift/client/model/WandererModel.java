package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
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
import net.minecraft.util.math.MathHelper;

/**
 * A wandering nightmare: a lean low beast on six jointed legs, its shoulders higher than its haunches, a long snout full of teeth, and in the cage
 * of its ribs a fire that never quite goes out. The great one of an invasion is the same beast grown old: it wears horns and two more rows of plates.
 */
public class WandererModel extends EntityModel<WanderingNightmareEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("wandering_nightmare"), "main");
    /** How each pair of legs stands: the thigh, and the shin against it. */
    private static final float[] THIGH = {0.45F, 0.35F, -0.50F}, SHIN = {-0.75F, -0.60F, 1.00F}, WIDE = {0.08F, 0.25F, 0.06F};
    private static final float[] PLATE = {-0.45F, -0.55F, -0.65F, -0.65F, -0.70F};
    private final ModelPart root, body, neck, head, jaw, rightEar, leftEar, loin, haunch, tail, tailMid, tailTip;
    /** What only the great one has. */
    private final ModelPart horns, mane, rearMane;
    private final ModelPart[] legs = new ModelPart[6], shins = new ModelPart[6], paws = new ModelPart[6], plates = new ModelPart[5];

    public WandererModel(ModelPart part) {
        this.root = part.getChild("root");
        this.body = this.root.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.rightEar = this.head.getChild("right_ear");
        this.leftEar = this.head.getChild("left_ear");
        this.loin = this.body.getChild("loin");
        this.haunch = this.loin.getChild("haunch");
        this.tail = this.haunch.getChild("tail");
        this.tailMid = this.tail.getChild("tail_mid");
        this.tailTip = this.tailMid.getChild("tail_tip");
        this.horns = this.head.getChild("horns");
        this.mane = this.body.getChild("mane");
        this.rearMane = this.haunch.getChild("rear_mane");
        for (int i = 0; i < 6; i++) {
            this.legs[i] = this.root.getChild("leg" + i);
            this.shins[i] = this.legs[i].getChild("shin");
            this.paws[i] = this.shins[i].getChild("paw");
        }
        this.plates[0] = this.neck.getChild("plate0");
        this.plates[1] = this.body.getChild("plate1");
        this.plates[2] = this.body.getChild("plate2");
        this.plates[3] = this.loin.getChild("plate3");
        this.plates[4] = this.haunch.getChild("plate4");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData top = data.getRoot();
        ModelPartData root = top.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        // the chest is an open cage of ribs, and the fire in it a box of its own; over it the hump of the shoulders
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 12.0F)
            .uv(44, 0).cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 10.0F).uv(65, 21).cuboid(-3.0F, -7.0F, -4.0F, 6.0F, 3.0F, 7.0F), ModelTransform.pivot(0.0F, -14.0F, -3.0F));
        body.addChild("plate1", ModelPartBuilder.create().uv(76, 31).cuboid(-0.5F, -5.0F, -1.5F, 1.0F, 6.0F, 3.0F), ModelTransform.of(0.0F, -6.2F, -2.5F, -0.55F, 0.0F, 0.0F));
        body.addChild("plate2", ModelPartBuilder.create().uv(70, 0).cuboid(-0.5F, -6.0F, -1.5F, 1.0F, 7.0F, 3.0F), ModelTransform.of(0.0F, -6.0F, 1.2F, -0.65F, 0.0F, 0.0F));
        // a long neck carried low, and on it a wedge of a head
        ModelPartData neck = body.addChild("neck", ModelPartBuilder.create().uv(88, 14).cuboid(-2.5F, -3.0F, -6.0F, 5.0F, 6.0F, 8.0F),
            ModelTransform.of(0.0F, -2.0F, -4.0F, 0.25F, 0.0F, 0.0F));
        neck.addChild("plate0", ModelPartBuilder.create().uv(106, 14).cuboid(-0.5F, -4.0F, -1.5F, 1.0F, 5.0F, 3.0F), ModelTransform.of(0.0F, -2.6F, -2.5F, -0.45F, 0.0F, 0.0F));
        ModelPartData head = neck.addChild("head", ModelPartBuilder.create().uv(0, 22).cuboid(-3.5F, -3.0F, -5.0F, 7.0F, 6.0F, 6.0F)
            .uv(38, 31).cuboid(-2.0F, -0.5F, -10.0F, 4.0F, 3.0F, 6.0F).uv(32, 0).cuboid(-2.25F, 1.5F, -9.5F, 1.0F, 3.0F, 1.0F)
            .uv(32, 0).mirrored().cuboid(1.25F, 1.5F, -9.5F, 1.0F, 3.0F, 1.0F).uv(96, 37).mirrored(false).cuboid(-2.0F, 2.5F, -8.0F, 4.0F, 1.0F, 3.0F),
            ModelTransform.pivot(0.0F, -0.5F, -5.0F));
        head.addChild("jaw", ModelPartBuilder.create().uv(99, 28).cuboid(-1.5F, 0.0F, -6.0F, 3.0F, 2.0F, 7.0F).uv(46, 0).cuboid(-1.5F, -2.0F, -6.0F, 1.0F, 2.0F, 1.0F)
            .uv(46, 0).mirrored().cuboid(0.5F, -2.0F, -6.0F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, 2.5F, -3.5F, 0.3F, 0.0F, 0.0F));
        head.addChild("right_ear", ModelPartBuilder.create().uv(58, 18).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F), ModelTransform.of(-2.6F, -2.2F, -0.5F, 0.55F, -0.3F, 0.0F));
        head.addChild("left_ear", ModelPartBuilder.create().uv(58, 18).mirrored().cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F), ModelTransform.of(2.6F, -2.2F, -0.5F, 0.55F, 0.3F, 0.0F));
        // what the great one alone has: horns, and two more rows of plates
        ModelPartData horns = head.addChild("horns", ModelPartBuilder.create(), ModelTransform.NONE);
        ModelPartData rightHorn = horns.addChild("right_horn", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, -6.0F, -1.5F, 3.0F, 7.0F, 3.0F),
            ModelTransform.of(-2.6F, -1.8F, -2.5F, -0.15F, 0.0F, -0.95F));
        rightHorn.addChild("right_tip", ModelPartBuilder.create().uv(119, 28).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, -5.4F, 0.0F, 0.25F, 0.0F, 0.85F));
        ModelPartData leftHorn = horns.addChild("left_horn", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-1.5F, -6.0F, -1.5F, 3.0F, 7.0F, 3.0F),
            ModelTransform.of(2.6F, -1.8F, -2.5F, -0.15F, 0.0F, 0.95F));
        leftHorn.addChild("left_tip", ModelPartBuilder.create().uv(119, 28).mirrored().cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F),
            ModelTransform.of(0.0F, -5.4F, 0.0F, 0.25F, 0.0F, -0.85F));
        ModelPartData mane = body.addChild("mane", ModelPartBuilder.create(), ModelTransform.NONE);
        mane.addChild("mane0", ModelPartBuilder.create().uv(76, 31).cuboid(-0.5F, -5.0F, -1.5F, 1.0F, 6.0F, 3.0F), ModelTransform.of(-4.0F, -4.6F, -3.0F, -0.5F, 0.0F, -0.55F));
        mane.addChild("mane2", ModelPartBuilder.create().uv(76, 31).cuboid(-0.5F, -5.0F, -1.5F, 1.0F, 6.0F, 3.0F), ModelTransform.of(-4.0F, -4.6F, 1.2F, -0.6F, 0.0F, -0.6F));
        mane.addChild("mane4", ModelPartBuilder.create().uv(106, 14).cuboid(-0.5F, -4.0F, -1.5F, 1.0F, 5.0F, 3.0F), ModelTransform.of(-3.8F, -4.4F, 5.0F, -0.7F, 0.0F, -0.55F));
        mane.addChild("mane1", ModelPartBuilder.create().uv(76, 31).cuboid(-0.5F, -5.0F, -1.5F, 1.0F, 6.0F, 3.0F), ModelTransform.of(4.0F, -4.6F, -3.0F, -0.5F, 0.0F, 0.55F));
        mane.addChild("mane3", ModelPartBuilder.create().uv(76, 31).cuboid(-0.5F, -5.0F, -1.5F, 1.0F, 6.0F, 3.0F), ModelTransform.of(4.0F, -4.6F, 1.2F, -0.6F, 0.0F, 0.6F));
        mane.addChild("mane5", ModelPartBuilder.create().uv(106, 14).cuboid(-0.5F, -4.0F, -1.5F, 1.0F, 5.0F, 3.0F), ModelTransform.of(3.8F, -4.4F, 5.0F, -0.7F, 0.0F, 0.55F));
        // a slim loin, haunches lower than the shoulders, a tail of three links
        ModelPartData loin = body.addChild("loin", ModelPartBuilder.create().uv(37, 18).cuboid(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 7.0F), ModelTransform.pivot(0.0F, -0.5F, 6.0F));
        loin.addChild("plate3", ModelPartBuilder.create().uv(106, 14).cuboid(-0.5F, -4.0F, -1.5F, 1.0F, 5.0F, 3.0F), ModelTransform.of(0.0F, -2.4F, 3.0F, -0.65F, 0.0F, 0.0F));
        ModelPartData haunch = loin.addChild("haunch", ModelPartBuilder.create().uv(96, 0).cuboid(-4.0F, -3.5F, 0.0F, 8.0F, 8.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, 6.0F));
        haunch.addChild("plate4", ModelPartBuilder.create().uv(84, 15).cuboid(-0.5F, -3.0F, -1.5F, 1.0F, 4.0F, 3.0F), ModelTransform.of(0.0F, -2.8F, 2.4F, -0.7F, 0.0F, 0.0F));
        ModelPartData rearMane = haunch.addChild("rear_mane", ModelPartBuilder.create(), ModelTransform.NONE);
        rearMane.addChild("rear0", ModelPartBuilder.create().uv(106, 14).cuboid(-0.5F, -4.0F, -1.5F, 1.0F, 5.0F, 3.0F), ModelTransform.of(-3.0F, -3.0F, 2.4F, -0.7F, 0.0F, -0.55F));
        rearMane.addChild("rear1", ModelPartBuilder.create().uv(106, 14).cuboid(-0.5F, -4.0F, -1.5F, 1.0F, 5.0F, 3.0F), ModelTransform.of(3.0F, -3.0F, 2.4F, -0.7F, 0.0F, 0.55F));
        ModelPartData tail = haunch.addChild("tail", ModelPartBuilder.create().uv(32, 0).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 6.0F),
            ModelTransform.of(0.0F, -1.5F, 5.0F, -0.25F, 0.0F, 0.0F));
        ModelPartData tailMid = tail.addChild("tail_mid", ModelPartBuilder.create().uv(58, 31).cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 6.0F),
            ModelTransform.of(0.0F, 0.0F, 5.5F, -0.1F, 0.0F, 0.0F));
        tailMid.addChild("tail_tip", ModelPartBuilder.create().uv(0, 34).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, 5.5F));
        // three pairs of legs, each a thigh, a shin and a paw
        ModelPartData leg0 = root.addChild("leg0", ModelPartBuilder.create().uv(114, 14).cuboid(-1.5F, -3.0F, -2.0F, 3.0F, 10.0F, 4.0F),
            ModelTransform.of(-4.4F, -14.0F, -6.2F, 0.45F, 0.0F, 0.08F));
        ModelPartData shin = leg0.addChild("shin", ModelPartBuilder.create().uv(91, 28).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F),
            ModelTransform.of(0.0F, 6.5F, 0.0F, -0.75F, 0.0F, 0.0F));
        shin.addChild("paw", ModelPartBuilder.create().uv(20, 22).cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 3.0F).uv(75, 0).cuboid(-1.5F, 1.0F, -4.0F, 3.0F, 1.0F, 2.0F),
            ModelTransform.of(0.0F, 6.5F, 0.0F, 0.3F, 0.0F, 0.0F));
        ModelPartData leg1 = root.addChild("leg1", ModelPartBuilder.create().uv(114, 14).mirrored().cuboid(-1.5F, -3.0F, -2.0F, 3.0F, 10.0F, 4.0F),
            ModelTransform.of(4.4F, -14.0F, -6.2F, 0.45F, 0.0F, -0.08F));
        ModelPartData leg1Shin = leg1.addChild("shin", ModelPartBuilder.create().uv(91, 28).mirrored().cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F),
            ModelTransform.of(0.0F, 6.5F, 0.0F, -0.75F, 0.0F, 0.0F));
        leg1Shin.addChild("paw", ModelPartBuilder.create().uv(20, 22).mirrored().cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 3.0F)
            .uv(75, 0).cuboid(-1.5F, 1.0F, -4.0F, 3.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, 6.5F, 0.0F, 0.3F, 0.0F, 0.0F));
        ModelPartData leg2 = root.addChild("leg2", ModelPartBuilder.create().uv(26, 28).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 7.0F, 3.0F),
            ModelTransform.of(-4.0F, -11.0F, 2.4F, 0.35F, 0.0F, 0.25F));
        ModelPartData leg2Shin = leg2.addChild("shin", ModelPartBuilder.create().uv(16, 34).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F),
            ModelTransform.of(0.0F, 4.8F, 0.0F, -0.6F, 0.0F, 0.0F));
        leg2Shin.addChild("paw", ModelPartBuilder.create().uv(20, 22).cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 3.0F).uv(75, 0).cuboid(-1.5F, 1.0F, -4.0F, 3.0F, 1.0F, 2.0F),
            ModelTransform.of(0.0F, 5.0F, 0.0F, 0.25F, 0.0F, 0.0F));
        ModelPartData leg3 = root.addChild("leg3", ModelPartBuilder.create().uv(26, 28).mirrored().cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 7.0F, 3.0F),
            ModelTransform.of(4.0F, -11.0F, 2.4F, 0.35F, 0.0F, -0.25F));
        ModelPartData leg3Shin = leg3.addChild("shin", ModelPartBuilder.create().uv(16, 34).mirrored().cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F),
            ModelTransform.of(0.0F, 4.8F, 0.0F, -0.6F, 0.0F, 0.0F));
        leg3Shin.addChild("paw", ModelPartBuilder.create().uv(20, 22).mirrored().cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 3.0F)
            .uv(75, 0).cuboid(-1.5F, 1.0F, -4.0F, 3.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, 5.0F, 0.0F, 0.25F, 0.0F, 0.0F));
        ModelPartData leg4 = root.addChild("leg4", ModelPartBuilder.create().uv(80, 0).cuboid(-1.5F, -3.0F, -2.5F, 3.0F, 10.0F, 5.0F),
            ModelTransform.of(-3.8F, -13.4F, 12.0F, -0.5F, 0.0F, 0.06F));
        ModelPartData leg4Shin = leg4.addChild("shin", ModelPartBuilder.create().uv(91, 28).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F),
            ModelTransform.of(0.0F, 6.0F, 0.0F, 1.0F, 0.0F, 0.0F));
        leg4Shin.addChild("paw", ModelPartBuilder.create().uv(20, 22).cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 3.0F).uv(75, 0).cuboid(-1.5F, 1.0F, -4.0F, 3.0F, 1.0F, 2.0F),
            ModelTransform.of(0.0F, 7.0F, 0.0F, -0.5F, 0.0F, 0.0F));
        ModelPartData leg5 = root.addChild("leg5", ModelPartBuilder.create().uv(80, 0).mirrored().cuboid(-1.5F, -3.0F, -2.5F, 3.0F, 10.0F, 5.0F),
            ModelTransform.of(3.8F, -13.4F, 12.0F, -0.5F, 0.0F, -0.06F));
        ModelPartData leg5Shin = leg5.addChild("shin", ModelPartBuilder.create().uv(91, 28).mirrored().cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F),
            ModelTransform.of(0.0F, 6.0F, 0.0F, 1.0F, 0.0F, 0.0F));
        leg5Shin.addChild("paw", ModelPartBuilder.create().uv(20, 22).mirrored().cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 3.0F)
            .uv(75, 0).cuboid(-1.5F, 1.0F, -4.0F, 3.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, 7.0F, 0.0F, -0.5F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 64);
    }

    @Override
    public void setAngles(WanderingNightmareEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        boolean weak = entity.isWeak();
        float going = Math.min(1.0F, limbDistance * 2.0F);
        float bite = MathHelper.sin(this.handSwingProgress * (float)Math.PI);
        this.horns.visible = entity.isGreat();
        this.mane.visible = entity.isGreat();
        this.rearMane.visible = entity.isGreat();
        // the body rides over the legs: it rises and falls, and rolls from side to side as the wave of them passes
        float sink = weak ? 1.6F : 0.0F;
        float ride = MathHelper.sin(t * 0.11F) * 0.4F + MathHelper.sin(limbAngle * 1.8F) * 0.5F * limbDistance + sink;
        for (int i = 0; i < 6; i++) {
            // the legs of one side follow one another like a wave; the two sides are out of step
            int pair = i / 2;
            float phase = limbAngle * 0.9F + pair * 1.6F + (i % 2) * (float)Math.PI;
            float swing = MathHelper.cos(phase) * 0.85F * limbDistance;
            // on its way forward a leg is drawn up at the knee, on its way back it bears weight
            float lift = Math.max(0.0F, MathHelper.sin(phase)) * limbDistance;
            float side = i % 2 == 0 ? 1.0F : -1.0F;
            float fold = ride * 0.05F;
            float knee = pair == 2 ? 1.0F : -1.0F;
            this.legs[i].pitch = THIGH[pair] + swing - knee * fold - lift * 0.25F;
            this.shins[i].pitch = SHIN[pair] + knee * (lift * 0.9F + fold * 2.0F);
            this.paws[i].pitch = -(THIGH[pair] + SHIN[pair]) - swing * 0.8F + lift * 0.5F;
            this.legs[i].roll = side * (WIDE[pair] + (weak ? 0.2F : 0.0F) - lift * 0.08F);
            this.paws[i].roll = -this.legs[i].roll;
        }
        this.body.pivotY = -14.0F + ride;
        this.root.pivotY = 24.0F + 0.5F * going;
        this.body.roll = MathHelper.sin(limbAngle * 0.9F) * 0.05F * going + (weak ? MathHelper.sin(t * 1.9F) * 0.015F : 0.0F);
        this.body.yaw = MathHelper.sin(limbAngle * 0.9F + 0.8F) * 0.05F * going;
        this.body.pitch = -bite * 0.10F;
        // the slim loin bends as it runs, the haunches a beat behind the shoulders
        this.loin.yaw = -MathHelper.sin(limbAngle * 0.9F + 0.2F) * 0.08F * going;
        this.loin.pitch = MathHelper.sin(limbAngle * 1.8F + 0.6F) * 0.05F * going + bite * 0.08F;
        this.haunch.yaw = -MathHelper.sin(limbAngle * 0.9F - 0.4F) * 0.06F * going;
        this.haunch.pitch = -this.loin.pitch * 0.6F;
        // standing, it casts about with its head low, as a thing that hunts by smell; going, it carries it out straight
        float cast = (1.0F - going) * MathHelper.sin(t * 0.045F) * 0.3F;
        float yaw = headYaw * 0.017453292F, pitch = headPitch * 0.017453292F;
        float low = (1.0F - going) * (0.22F + MathHelper.sin(t * 0.09F) * 0.06F) + (weak ? 0.25F : 0.0F);
        this.neck.yaw = yaw * 0.35F + cast * 0.6F;
        this.neck.pitch = 0.22F + pitch * 0.25F + low - bite * 0.25F;
        this.head.yaw = yaw * 0.4F + cast * 0.5F;
        this.head.pitch = pitch * 0.4F - low * 0.45F - bite * 0.35F;
        this.head.roll = cast * 0.3F;
        this.jaw.pitch = 0.26F + MathHelper.sin(t * 0.07F) * 0.07F + bite * 0.85F + going * 0.12F;
        // the ears lie flat when it goes for someone, and twitch when it listens
        float twitch = Math.max(0.0F, MathHelper.sin(t * 0.053F) - 0.9F) * 10.0F * MathHelper.sin(t * 1.3F) * 0.2F;
        this.rightEar.pitch = 0.55F - going * 0.25F - bite * 0.3F + twitch;
        this.leftEar.pitch = 0.55F - going * 0.25F - bite * 0.3F - twitch * 0.5F;
        // the tail lashes when it goes and when it bites, and hangs when it is beaten
        float lash = (0.35F + going * 0.25F + bite * 0.4F) * (weak ? 0.3F : 1.0F);
        float wave = t * 0.09F + limbAngle * 0.3F;
        this.tail.yaw = MathHelper.sin(wave) * lash;
        this.tail.pitch = weak ? -0.75F : -0.28F + MathHelper.cos(t * 0.06F) * 0.10F + bite * 0.25F;
        this.tailMid.yaw = MathHelper.sin(wave - 0.7F) * lash * 1.1F;
        this.tailMid.pitch = weak ? -0.2F : 0.05F + MathHelper.cos(t * 0.06F - 0.8F) * 0.12F + bite * 0.2F;
        this.tailTip.yaw = MathHelper.sin(wave - 1.4F) * lash * 1.3F;
        this.tailTip.pitch = weak ? 0.1F : 0.22F + MathHelper.cos(t * 0.06F - 1.6F) * 0.14F + bite * 0.2F;
        for (int i = 0; i < 5; i++) {
            // the plates along its back lie down as it runs, and lift like hackles when it strikes
            this.plates[i].pitch = PLATE[i] + bite * 0.35F - going * 0.15F - (weak ? 0.35F : 0.0F) + MathHelper.sin(t * 0.13F + i * 1.3F) * 0.03F;
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
