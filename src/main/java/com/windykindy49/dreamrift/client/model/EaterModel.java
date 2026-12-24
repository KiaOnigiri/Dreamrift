package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.DreamEaterEntity;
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
 * The Eater of Dreams: a heavy beast that is mostly mouth and belly. In each flank of it the hide is worn so thin that what it has swallowed is seen
 * shining inside: a house under a moon, a bed under a star. Plates lie along its back, and between them the ends of dreams it has not finished have grown out as
 * crystals. Asleep it lies flat with its legs out; stunned, its head hangs and its jaw is slack.
 */
public class EaterModel extends EntityModel<DreamEaterEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("dream_eater"), "main");
    private final ModelPart root, body, head, lids, jaw, tongue, tail, tailMid, tailTip;
    private final ModelPart[] legs = new ModelPart[4], feet = new ModelPart[4], shards = new ModelPart[3], plates = new ModelPart[3], dreams = new ModelPart[4];
    /** How high in the belly each of the swallowed dreams drifts. */
    private static final float[] DRIFT = {-0.8F, -3.6F, 1.0F, -4.4F};
    private float tickDelta;

    public EaterModel(ModelPart part) {
        this.root = part.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.root.getChild("head");
        this.lids = this.head.getChild("lids");
        this.jaw = this.root.getChild("jaw");
        this.tongue = this.jaw.getChild("tongue");
        this.tail = this.root.getChild("tail");
        this.tailMid = this.tail.getChild("tail_mid");
        this.tailTip = this.tailMid.getChild("tail_tip");
        for (int i = 0; i < 4; i++) {
            this.legs[i] = this.root.getChild("leg" + i);
            this.feet[i] = this.legs[i].getChild("foot");
            this.dreams[i] = this.body.getChild("dream" + i);
        }
        for (int i = 0; i < 3; i++) {
            this.shards[i] = this.body.getChild("shard" + i);
            this.plates[i] = this.body.getChild("plate" + i);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData top = data.getRoot();
        ModelPartData root = top.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        // the belly, with a round window cut in either flank; the walls and the core inside are what is seen through it: only faces that look at one can shine
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-11.0F, -9.0F, -7.0F, 22.0F, 19.0F, 20.0F)
            .uv(84, 0).cuboid(-12.0F, -8.0F, -3.0F, 24.0F, 13.0F, 15.0F).uv(162, 0).cuboid(-4.0F, -7.0F, -1.5F, 8.0F, 11.0F, 12.0F)
            .uv(202, 0).cuboid(-10.5F, -8.5F, -3.4F, 21.0F, 18.0F, 1.0F).uv(202, 0).cuboid(-10.5F, -8.5F, 11.9F, 21.0F, 18.0F, 1.0F)
            .uv(24, 39).cuboid(-10.5F, -8.6F, -2.6F, 21.0F, 1.0F, 15.0F).uv(24, 39).cuboid(-10.5F, 8.7F, -2.6F, 21.0F, 1.0F, 15.0F), ModelTransform.pivot(0.0F, -14.0F, 0.0F));
        body.addChild("plate0", ModelPartBuilder.create().uv(61, 64).cuboid(-8.0F, -2.0F, -3.5F, 16.0F, 3.0F, 8.0F), ModelTransform.of(0.0F, -9.0F, -3.2F, 0.1F, 0.0F, 0.0F));
        body.addChild("plate1", ModelPartBuilder.create().uv(129, 62).cuboid(-9.5F, -2.0F, -3.5F, 19.0F, 3.0F, 8.0F), ModelTransform.of(0.0F, -9.2F, 3.2F, 0.1F, 0.0F, 0.0F));
        body.addChild("plate2", ModelPartBuilder.create().uv(61, 64).cuboid(-8.0F, -2.0F, -3.5F, 16.0F, 3.0F, 8.0F), ModelTransform.of(0.0F, -8.8F, 9.4F, 0.06F, 0.0F, 0.0F));
        ModelPartData shard0 = body.addChild("shard0", ModelPartBuilder.create().uv(147, 0).cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 9.0F, 3.0F)
            .uv(0, 0).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-5.4F, -10.4F, 0.4F, -0.25F, 0.4F, -0.35F));
        shard0.addChild("splinter", ModelPartBuilder.create().uv(190, 0).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(2.0F, 0.0F, 1.0F, 0.35F, 0.0F, 0.55F));
        ModelPartData shard1 = body.addChild("shard1", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, -9.0F, -2.0F, 4.0F, 11.0F, 4.0F)
            .uv(12, 0).cuboid(-1.0F, -11.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(4.6F, -10.4F, 6.8F, -0.35F, 0.9F, 0.3F));
        shard1.addChild("splinter", ModelPartBuilder.create().uv(190, 0).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(-2.4F, 0.0F, 1.0F, 0.25F, 0.0F, -0.6F));
        ModelPartData shard2 = body.addChild("shard2", ModelPartBuilder.create().uv(159, 0).cuboid(-1.5F, -5.0F, -1.5F, 3.0F, 7.0F, 3.0F)
            .uv(0, 0).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-2.6F, -9.8F, 12.0F, -0.6F, 0.2F, -0.12F));
        shard2.addChild("splinter", ModelPartBuilder.create().uv(246, 0).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(2.2F, 0.0F, 0.0F, 0.1F, 0.0F, 0.65F));
        // what it has swallowed. In the right flank a house with its gable to the window, and a moon over it; in the left one a bed, and a star
        body.addChild("dream0", ModelPartBuilder.create().uv(0, 80).cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 3.0F, 4.0F).uv(16, 80).cuboid(-2.0F, -1.0F, -3.0F, 4.0F, 1.0F, 6.0F)
            .uv(38, 80).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 1.0F, 4.0F).uv(56, 80).cuboid(-2.0F, -3.0F, -1.0F, 4.0F, 1.0F, 2.0F), ModelTransform.pivot(-8.4F, -0.8F, 5.3F));
        body.addChild("dream1", ModelPartBuilder.create().uv(118, 80).cuboid(-0.5F, -2.0F, -0.5F, 1.0F, 1.0F, 2.0F).uv(126, 80).cuboid(-0.5F, -1.0F, -1.5F, 1.0F, 2.0F, 1.0F)
            .uv(118, 80).cuboid(-0.5F, 1.0F, -0.5F, 1.0F, 1.0F, 2.0F), ModelTransform.pivot(-7.0F, -3.6F, 1.6F));
        body.addChild("dream2", ModelPartBuilder.create().uv(70, 80).cuboid(-1.5F, -1.0F, -2.5F, 3.0F, 2.0F, 5.0F).uv(98, 80).cuboid(-1.5F, -3.0F, 2.5F, 3.0F, 4.0F, 1.0F)
            .uv(108, 80).cuboid(-1.5F, -2.0F, -3.5F, 3.0F, 3.0F, 1.0F).uv(88, 80).cuboid(-1.0F, -2.0F, 0.4F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(8.4F, 1.0F, 4.6F));
        body.addChild("dream3", ModelPartBuilder.create().uv(132, 80).cuboid(-0.5F, -0.5F, -1.5F, 1.0F, 1.0F, 3.0F).uv(142, 80).cuboid(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F),
            ModelTransform.pivot(7.0F, -4.4F, 2.4F));
        // the upper jaw is most of the head: a heavy brow, a broad snout, teeth that hang outside the lower lip
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(84, 28).cuboid(-10.0F, -9.0F, -8.6F, 20.0F, 10.0F, 10.0F)
            .uv(15, 55).cuboid(-9.0F, -4.8F, -16.5F, 18.0F, 6.0F, 9.0F).uv(178, 68).cuboid(-6.0F, -7.0F, -17.0F, 12.0F, 3.0F, 5.0F)
            .uv(225, 60).cuboid(-10.6F, -11.0F, -10.4F, 6.0F, 4.0F, 8.0F).uv(225, 60).mirrored().cuboid(4.6F, -11.0F, -10.4F, 6.0F, 4.0F, 8.0F)
            .uv(60, 55).mirrored(false).cuboid(-8.5F, 1.0F, -16.2F, 17.0F, 4.0F, 1.0F).uv(83, 48).cuboid(-9.9F, 0.9F, -15.4F, 1.0F, 3.0F, 13.0F)
            .uv(83, 48).mirrored().cuboid(8.9F, 0.9F, -15.4F, 1.0F, 3.0F, 13.0F), ModelTransform.pivot(0.0F, -16.0F, -5.0F));
        // shut only while it sleeps
        head.addChild("lids", ModelPartBuilder.create().uv(190, 8).cuboid(-9.8F, -10.1F, -10.7F, 4.0F, 3.0F, 1.0F)
            .uv(190, 8).mirrored().cuboid(5.8F, -10.1F, -10.7F, 4.0F, 3.0F, 1.0F).uv(85, 0).mirrored(false).cuboid(-10.9F, -9.2F, -8.8F, 1.0F, 2.0F, 6.0F)
            .uv(85, 0).mirrored().cuboid(9.9F, -9.2F, -8.8F, 1.0F, 2.0F, 6.0F), ModelTransform.NONE);
        // the lower jaw is longer, and two tusks stand up from it before the snout
        ModelPartData jaw = root.addChild("jaw", ModelPartBuilder.create().uv(145, 23).cuboid(-9.5F, 0.0F, -17.6F, 19.0F, 5.0F, 17.0F)
            .uv(200, 19).cuboid(-7.5F, 4.0F, -13.0F, 15.0F, 5.0F, 13.0F).uv(64, 0).cuboid(-8.2F, -5.5F, -18.2F, 2.0F, 7.0F, 2.0F)
            .uv(64, 0).mirrored().cuboid(6.2F, -5.5F, -18.2F, 2.0F, 7.0F, 2.0F).uv(98, 48).mirrored(false).cuboid(-5.5F, -2.0F, -17.2F, 11.0F, 2.0F, 1.0F)
            .uv(111, 49).cuboid(-8.4F, -2.0F, -15.0F, 1.0F, 2.0F, 12.0F).uv(111, 49).mirrored().cuboid(7.4F, -2.0F, -15.0F, 1.0F, 2.0F, 12.0F), ModelTransform.pivot(0.0F, -14.6F, -5.0F));
        jaw.addChild("tongue", ModelPartBuilder.create().uv(130, 45).cuboid(-4.0F, -1.5F, -13.0F, 8.0F, 2.0F, 14.0F), ModelTransform.pivot(0.0F, 0.4F, -1.0F));
        ModelPartData tail = root.addChild("tail", ModelPartBuilder.create().uv(209, 37).cuboid(-6.0F, -5.4F, 1.4F, 12.0F, 10.0F, 8.0F),
            ModelTransform.of(0.0F, -14.0F, 12.0F, -0.12F, 0.0F, 0.0F));
        ModelPartData tailMid = tail.addChild("tail_mid", ModelPartBuilder.create().uv(174, 46).cuboid(-4.5F, -3.5F, 0.0F, 9.0F, 7.0F, 9.0F), ModelTransform.pivot(0.0F, 0.6F, 8.0F));
        tailMid.addChild("tail_tip", ModelPartBuilder.create().uv(64, 0).cuboid(-3.0F, -2.5F, 0.0F, 6.0F, 5.0F, 9.0F), ModelTransform.pivot(0.0F, 0.6F, 8.0F));
        ModelPartData leg0 = root.addChild("leg0", ModelPartBuilder.create().uv(0, 39).cuboid(-2.5F, -4.5F, -3.5F, 5.0F, 10.0F, 7.0F),
            ModelTransform.of(-11.0F, -9.4F, -3.6F, 0.0F, 0.0F, 0.08F));
        leg0.addChild("foot", ModelPartBuilder.create().uv(201, 55).cuboid(-2.7F, 0.0F, -5.0F, 7.0F, 4.0F, 9.0F).uv(0, 15).cuboid(-2.7F, 2.0F, -7.0F, 7.0F, 2.0F, 2.0F),
            ModelTransform.of(0.0F, 5.4F, 0.0F, 0.0F, 0.0F, -0.08F));
        ModelPartData leg1 = root.addChild("leg1", ModelPartBuilder.create().uv(0, 39).mirrored().cuboid(-2.5F, -4.5F, -3.5F, 5.0F, 10.0F, 7.0F),
            ModelTransform.of(11.0F, -9.4F, -3.6F, 0.0F, 0.0F, -0.08F));
        leg1.addChild("foot", ModelPartBuilder.create().uv(201, 55).mirrored().cuboid(-4.3F, 0.0F, -5.0F, 7.0F, 4.0F, 9.0F).uv(0, 15).cuboid(-4.3F, 2.0F, -7.0F, 7.0F, 2.0F, 2.0F),
            ModelTransform.of(0.0F, 5.4F, 0.0F, 0.0F, 0.0F, 0.08F));
        ModelPartData leg2 = root.addChild("leg2", ModelPartBuilder.create().uv(0, 39).cuboid(-2.5F, -4.5F, -3.5F, 5.0F, 10.0F, 7.0F),
            ModelTransform.of(-11.0F, -9.4F, 12.4F, 0.0F, 0.0F, 0.08F));
        leg2.addChild("foot", ModelPartBuilder.create().uv(201, 55).cuboid(-2.7F, 0.0F, -5.0F, 7.0F, 4.0F, 9.0F).uv(0, 15).cuboid(-2.7F, 2.0F, -7.0F, 7.0F, 2.0F, 2.0F),
            ModelTransform.of(0.0F, 5.4F, 0.0F, 0.0F, 0.0F, -0.08F));
        ModelPartData leg3 = root.addChild("leg3", ModelPartBuilder.create().uv(0, 39).mirrored().cuboid(-2.5F, -4.5F, -3.5F, 5.0F, 10.0F, 7.0F),
            ModelTransform.of(11.0F, -9.4F, 12.4F, 0.0F, 0.0F, -0.08F));
        leg3.addChild("foot", ModelPartBuilder.create().uv(201, 55).mirrored().cuboid(-4.3F, 0.0F, -5.0F, 7.0F, 4.0F, 9.0F).uv(0, 15).cuboid(-4.3F, 2.0F, -7.0F, 7.0F, 2.0F, 2.0F),
            ModelTransform.of(0.0F, 5.4F, 0.0F, 0.0F, 0.0F, 0.08F));
        return TexturedModelData.of(data, 256, 128);
    }

    @Override
    public void animateModel(DreamEaterEntity entity, float limbAngle, float limbDistance, float tickDelta) {
        this.tickDelta = tickDelta;
    }

    @Override
    public void setAngles(DreamEaterEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        float open = MathHelper.lerp(this.tickDelta, entity.jawBefore, entity.jawNow);
        boolean asleep = entity.asleep(), stunned = entity.stunned();
        float breath = MathHelper.sin(t * (asleep ? 0.045F : 0.09F));
        this.root.pivotY = asleep ? 28.0F : 24.0F;
        this.body.pivotY = -14.0F + breath * (asleep ? 0.5F : 0.3F);
        // the full belly of it swells as it breathes
        float swell = 1.0F + breath * (asleep ? 0.025F : 0.015F);
        this.body.xScale = swell;
        this.body.yScale = 1.0F + breath * 0.01F;
        this.body.roll = 0.0F;
        for (int i = 0; i < 4; i++) {
            float side = i % 2 == 0 ? 1.0F : -1.0F;
            if (asleep) {
                // lying on its belly, legs out to the sides
                this.legs[i].pitch = i < 2 ? -0.35F : 0.35F;
                this.legs[i].roll = side * 1.05F;
                this.legs[i].pivotY = -11.0F;
                this.feet[i].pitch = -this.legs[i].pitch;
                this.feet[i].roll = -side * 1.05F;
            } else {
                float phase = limbAngle * 0.7F + (i == 0 || i == 3 ? 0.0F : (float)Math.PI);
                float swing = MathHelper.cos(phase) * 0.7F * limbDistance, lift = Math.max(0.0F, MathHelper.sin(phase)) * limbDistance;
                this.legs[i].pitch = swing;
                this.legs[i].roll = side * 0.08F;
                this.legs[i].pivotY = -9.4F - lift * 2.0F;
                this.feet[i].pitch = -swing * 0.85F + lift * 0.35F;
                this.feet[i].roll = -side * 0.08F;
            }
        }
        this.head.pivotY = -16.0F + breath * 0.3F;
        this.jaw.pivotY = -14.6F + breath * 0.3F;
        this.head.yaw = 0.0F;
        this.head.roll = 0.0F;
        this.lids.visible = asleep;
        if (asleep) {
            this.head.pitch = 0.06F;
            this.jaw.pitch = 0.06F + breath * 0.03F;
        } else if (stunned) {
            this.head.pitch = 0.30F;
            this.head.roll = MathHelper.sin(t * 0.3F) * 0.1F;
            this.jaw.pitch = 0.62F + MathHelper.sin(t * 0.21F) * 0.05F;
            this.body.roll = MathHelper.sin(t * 0.3F) * 0.03F;
        } else {
            this.head.pitch = -open * 0.55F;
            this.jaw.pitch = open * 0.66F;
        }
        // the tongue lifts off the floor of the mouth as it opens, and lolls when it is stunned
        this.tongue.pitch = stunned ? 0.12F + MathHelper.sin(t * 0.21F) * 0.06F : -open * (0.16F + MathHelper.sin(t * 0.35F) * 0.08F);
        this.tongue.roll = stunned ? 0.12F : 0.0F;
        this.tail.yaw = asleep ? 0.7F : MathHelper.sin(t * 0.07F) * 0.25F;
        this.tail.pitch = asleep ? 0.0F : -0.14F;
        this.tailMid.yaw = asleep ? 0.75F : MathHelper.sin(t * 0.07F - 0.8F) * 0.35F;
        this.tailMid.pitch = asleep ? 0.0F : -0.06F;
        this.tailTip.yaw = asleep ? 0.8F : MathHelper.sin(t * 0.07F - 1.6F) * 0.45F;
        this.tailTip.pitch = asleep ? 0.0F : 0.10F;
        for (int i = 0; i < 3; i++) {
            // what it has not finished stirs in it, and the plates of its back rise and settle with its breath
            this.shards[i].pivotY = (i == 2 ? -9.8F : -10.4F) + MathHelper.sin(t * 0.06F + i * 2.1F) * 0.4F;
            this.plates[i].pitch = (i == 2 ? 0.06F : 0.10F) + MathHelper.sin(t * (asleep ? 0.045F : 0.09F) - i * 0.7F) * 0.025F + open * 0.05F;
        }
        for (int i = 0; i < 4; i++) {
            // and what it has swallowed rocks at its window like things in still water, never quite turning away
            this.dreams[i].yaw = MathHelper.sin(t * 0.021F + i * 1.7F) * 0.4F;
            this.dreams[i].pitch = MathHelper.sin(t * 0.033F + i * 2.3F) * 0.10F;
            this.dreams[i].pivotY = DRIFT[i] + MathHelper.sin(t * 0.045F + i * 2.6F) * 0.5F;
        }
        if (!asleep && !stunned) {
            // awake, the whole weight of it goes from foot to foot, and the head swings to whoever it has in its eye
            float going = Math.min(1.0F, limbDistance * 2.0F);
            float step = MathHelper.sin(limbAngle * 0.7F);
            this.body.roll = step * 0.045F * going;
            this.body.pivotY += Math.abs(MathHelper.cos(limbAngle * 0.7F)) * 0.9F * going;
            this.body.pitch = -open * 0.06F;
            float look = MathHelper.clamp(headYaw, -35.0F, 35.0F) * 0.017453292F * 0.5F;
            this.head.yaw = look;
            this.jaw.yaw = look;
            this.head.roll = step * 0.03F * going;
            this.jaw.roll = this.head.roll;
            // with its mouth shut it still works its jaw a little, as a thing does that is always hungry
            if (open < 0.05F) {
                float chew = Math.max(0.0F, MathHelper.sin(t * 0.05F)) * (0.5F + 0.5F * MathHelper.sin(t * 0.4F));
                this.jaw.pitch += chew * 0.07F;
            }
            this.tail.yaw += step * 0.22F * going;
            this.tailMid.yaw += MathHelper.sin(limbAngle * 0.7F - 0.7F) * 0.22F * going;
            this.tailTip.yaw += MathHelper.sin(limbAngle * 0.7F - 1.4F) * 0.28F * going;
            this.tailTip.pitch += MathHelper.sin(t * 0.05F) * 0.08F;
        } else {
            this.body.pitch = 0.0F;
            this.jaw.yaw = 0.0F;
            this.jaw.roll = 0.0F;
            if (asleep) {
                // asleep, the end of its tail twitches now and then: it dreams, of all things
                float twitch = Math.max(0.0F, MathHelper.sin(t * 0.03F) - 0.8F) * 5.0F;
                this.tailTip.yaw += MathHelper.sin(t * 0.8F) * 0.12F * twitch;
                this.legs[1].pitch += MathHelper.sin(t * 0.7F) * 0.06F * twitch;
            }
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
