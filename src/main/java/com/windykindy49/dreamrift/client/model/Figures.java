package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.CryptGuardEntity;
import com.windykindy49.dreamrift.entity.PasserbyEntity;
import com.windykindy49.dreamrift.entity.SleepwalkerEntity;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.entity.WovenGuardianEntity;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.Set;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Those of the mod who go on two legs. Each moves on the joints of a person, so that what a person can hold, they can hold, and is given a
 * shape of its own: a habit and a nightcap, plate and a cape, a deep hood and a bundle, the longest beard there is, thread on a spool. The
 * pictures of their skins are painted by tools/tex8.py; the places of the boxes on them are named there as they are here.
 */
public final class Figures {
    /** The sides of a sheet, each told by itself. A sheet has no thickness, and two pictures in one place would fight for it: they lie a hair apart, and there is nothing at the edges. */
    static final Set<Direction> TOP = Set.of(Direction.DOWN), UNDER = Set.of(Direction.UP), FORE = Set.of(Direction.NORTH), HIND = Set.of(Direction.SOUTH), ONE = Set.of(Direction.WEST), OTHER = Set.of(Direction.EAST);
    private Figures() {
    }

    /** The outer layer of a person's skin goes with the inner. */
    private static void layers(PlayerEntityModel<?> m) {
        m.hat.copyTransform(m.head);
        m.jacket.copyTransform(m.body);
        m.rightSleeve.copyTransform(m.rightArm);
        m.leftSleeve.copyTransform(m.leftArm);
        m.rightPants.copyTransform(m.rightLeg);
        m.leftPants.copyTransform(m.leftLeg);
    }

    /** How far a knee is bent while its leg is carried forward; the left leg goes half a turn after the right. */
    private static float knee(float limbAngle, float limbDistance, boolean left) {
        return Math.max(0.0F, MathHelper.sin(limbAngle * 0.6662F) * (left ? -1.0F : 1.0F)) * Math.min(1.0F, limbDistance * 1.6F);
    }

    /** Turns a thing that is carried so that it stands at these angles to the whole figure, however the part that carries it is turned. */
    private static void hold(ModelPart thing, ModelPart carrier, float pitch, float yaw, float roll) {
        Quaternionf q = new Quaternionf().rotationZYX(carrier.roll, carrier.yaw, carrier.pitch).invert().mul(new Quaternionf().rotationZYX(roll, yaw, pitch));
        Vector3f a = q.getEulerAnglesZYX(new Vector3f());
        thing.setAngles(a.x, a.y, a.z);
    }

    // ------------------------------------------------------------------------------------------------ the habit of the abode

    /**
     * The habit of the abode: a cowl over the shoulders, sleeves that widen and hang, a skirt in two halves, one to each leg, with bare feet
     * under it. Its keepers wear it still; so does he who founded it.
     */
    private static void habit(ModelPartData root) {
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("body", ModelPartBuilder.create().uv(24, 0).cuboid(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F).uv(52, 16).cuboid(-5.0F, -0.6F, -3.5F, 10.0F, 4.0F, 7.0F), ModelTransform.NONE);
        root.addChild("right_arm", sleeve(false), ModelTransform.pivot(-5.0F, 2.0F, 0.0F))
            .addChild("hand", ModelPartBuilder.create().uv(106, 11).cuboid(-1.5F, -0.5F, -1.0F, 3.0F, 4.0F, 2.0F), ModelTransform.pivot(-1.0F, 9.0F, 0.0F));
        root.addChild("left_arm", sleeve(true), ModelTransform.pivot(5.0F, 2.0F, 0.0F))
            .addChild("hand", ModelPartBuilder.create().uv(106, 11).mirrored().cuboid(-1.5F, -0.5F, -1.0F, 3.0F, 4.0F, 2.0F), ModelTransform.pivot(1.0F, 9.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 0).cuboid(-3.1F, -1.5F, -3.5F, 5.0F, 12.0F, 7.0F).uv(86, 12).cuboid(-2.1F, 10.0F, -4.2F, 3.0F, 2.0F, 5.0F), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().mirrored().uv(0, 0).cuboid(-1.9F, -1.5F, -3.5F, 5.0F, 12.0F, 7.0F).uv(86, 12).cuboid(-0.9F, 10.0F, -4.2F, 3.0F, 2.0F, 5.0F), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
    }

    private static ModelPartBuilder sleeve(boolean left) {
        return ModelPartBuilder.create().mirrored(left).uv(106, 0).cuboid(left ? -1.0F : -3.0F, -2.0F, -2.0F, 4.0F, 7.0F, 4.0F).uv(84, 0).cuboid(left ? -1.5F : -3.5F, 3.5F, -2.3F, 5.0F, 6.0F, 6.0F);
    }

    // ------------------------------------------------------------------------------------------------ the sleepwalker

    /**
     * A keeper of the abode, in its habit and a long nightcap. Asleep, it shuffles with its head down and its arms held out before it, a
     * lit candle in one hand; the other hand hangs from the wrist. Woken, its candle is out.
     */
    public static class Sleepwalker extends BipedEntityModel<SleepwalkerEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sleepwalker"), "main");
        private final ModelPart capMid, capEnd, pompon, cord, rightHand, leftHand, candle, flame;

        public Sleepwalker(ModelPart root) {
            super(root);
            this.capMid = this.head.getChild("cap_mid");
            this.capEnd = this.capMid.getChild("cap_end");
            this.pompon = this.capEnd.getChild("pompon");
            this.cord = this.body.getChild("cord");
            this.rightHand = this.rightArm.getChild("hand");
            this.leftHand = this.leftArm.getChild("hand");
            this.candle = this.rightArm.getChild("candle");
            this.flame = this.candle.getChild("flame");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            habit(root);
            // the nightcap: a turned-up band, and a long crown that has fallen over to one side with a pompon at its end
            root.addChild("head", ModelPartBuilder.create().uv(52, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F).uv(122, 8).cuboid(-1.0F, -4.0F, -4.9F, 2.0F, 2.0F, 1.0F)
                    .uv(0, 19).cuboid(-4.5F, -9.0F, -4.5F, 9.0F, 3.0F, 9.0F).uv(86, 19).cuboid(-3.5F, -11.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.NONE)
                .addChild("cap_mid", ModelPartBuilder.create().uv(36, 27).cuboid(-2.5F, -3.5F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(0.2F, -11.0F, 0.0F, -0.15F, 0.0F, 0.8F))
                .addChild("cap_end", ModelPartBuilder.create().uv(116, 11).cuboid(-1.5F, -4.5F, -1.5F, 3.0F, 5.0F, 3.0F), ModelTransform.of(0.2F, -3.0F, 0.0F, 0.0F, 0.0F, 1.32F))
                .addChild("pompon", ModelPartBuilder.create().uv(36, 18).cuboid(-1.6F, -2.6F, -1.6F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0.0F, -4.4F, 0.0F, 0.0F, 0.0F, 0.6F));
            root.getChild("body").addChild("cord", ModelPartBuilder.create().uv(122, 0).cuboid(0.0F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F).uv(102, 12).cuboid(-1.4F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                ModelTransform.pivot(1.6F, 9.6F, -4.2F));
            // a candle in a dish, held by its edge
            root.getChild("right_arm").addChild("candle", ModelPartBuilder.create().uv(56, 27).cuboid(-2.0F, -0.8F, -3.4F, 4.0F, 1.0F, 4.0F).uv(114, 19).cuboid(-1.0F, -3.6F, -2.4F, 2.0F, 3.0F, 2.0F),
                    ModelTransform.pivot(-1.0F, 11.5F, -1.2F))
                .addChild("flame", ModelPartBuilder.create().uv(48, 18).cuboid(-0.5F, -5.4F, -1.9F, 1.0F, 2.0F, 1.0F), ModelTransform.NONE);
            return TexturedModelData.of(data, 128, 64);
        }

        @Override
        public void setAngles(SleepwalkerEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
            super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
            float t = animationProgress;
            float stride = MathHelper.cos(limbAngle * 0.6662F) * limbDistance;
            float breath = MathHelper.sin(t * 0.06F);
            float strike = MathHelper.sin(this.handSwingProgress * (float)Math.PI);
            boolean asleep = !entity.isAwake();
            this.flame.visible = asleep;
            if (asleep) {
                // asleep: the head hangs and lolls, the arms float out in front and never quite keep level, the feet drag
                float sway = MathHelper.sin(t * 0.07F);
                this.head.pitch = 0.32F + breath * 0.04F;
                this.head.yaw = sway * 0.10F;
                this.head.roll = MathHelper.sin(t * 0.043F) * 0.14F;
                this.rightArm.pitch = -1.36F + sway * 0.05F + stride * 0.06F;
                this.leftArm.pitch = -1.46F - sway * 0.06F - stride * 0.08F + MathHelper.sin(t * 0.11F) * 0.05F;
                this.rightArm.yaw = -0.06F;
                this.leftArm.yaw = 0.06F;
                this.rightArm.roll = 0.0F;
                this.leftArm.roll = MathHelper.sin(t * 0.09F) * 0.04F;
                this.rightHand.pitch = 0.1F;
                this.leftHand.pitch = 0.85F + MathHelper.sin(t * 0.11F + 0.6F) * 0.12F + Math.abs(stride) * 0.2F;
                this.rightLeg.pitch *= 0.55F;
                this.leftLeg.pitch *= 0.55F;
                // each step tips the whole body over the foot that takes it
                this.body.roll = sway * 0.02F + MathHelper.sin(limbAngle * 0.6662F) * 0.06F * Math.min(1.0F, limbDistance * 2.0F);
                this.body.pitch = 0.06F + breath * 0.01F;
            } else {
                this.body.roll = 0.0F;
                this.head.roll = 0.0F;
                this.rightLeg.pitch *= 0.8F;
                this.leftLeg.pitch *= 0.8F;
                // awake it comes with its hands up, and strikes with the candlestick
                this.rightArm.pitch = this.rightArm.pitch * 0.4F - 0.45F - strike * 0.6F;
                this.leftArm.pitch = this.leftArm.pitch * 0.4F - 0.6F;
                this.rightHand.pitch = -0.2F;
                this.leftHand.pitch = -0.25F;
            }
            hold(this.candle, this.rightArm, strike * 1.2F + (asleep ? breath * 0.03F : 0.0F), 0.0F, asleep ? 0.0F : 0.1F);
            // the nightcap swings after the head, each part of it later than the one before
            float lag = MathHelper.sin(t * 0.07F - 0.7F) * 0.05F, later = MathHelper.sin(t * 0.07F - 1.5F) * 0.10F;
            this.capMid.pitch = -0.15F - Math.abs(stride) * 0.12F;
            this.capMid.roll = 0.8F - this.head.roll * 0.5F + lag;
            this.capEnd.roll = 1.32F - this.head.roll * 0.5F + later;
            this.capEnd.pitch = stride * 0.25F;
            this.pompon.roll = 0.6F + later * 1.4F;
            this.cord.pitch = -this.body.pitch - Math.max(0.0F, -Math.min(this.leftLeg.pitch, this.rightLeg.pitch)) * 0.9F + breath * 0.02F;
            this.cord.roll = MathHelper.sin(t * 0.08F) * 0.05F - this.body.roll;
            this.hat.copyTransform(this.head);
        }
    }

    // ------------------------------------------------------------------------------------------------ the guard of the crypt

    /**
     * The guard: a tall figure in black plate, with a light behind the slit of its helm, a tail of dark hair from the ridge of it, and a cape.
     * Beaten down, it kneels on one knee with its head bowed.
     */
    public static class Guard extends BipedEntityModel<CryptGuardEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("crypt_guard"), "main");
        private final ModelPart plume, tail, cape, capeLow, fauld, rightShin, leftShin;

        public Guard(ModelPart root) {
            super(root);
            this.plume = this.head.getChild("plume");
            this.tail = this.plume.getChild("tail");
            this.cape = this.body.getChild("cape");
            this.capeLow = this.cape.getChild("cape_low");
            this.fauld = this.body.getChild("fauld");
            this.rightShin = this.rightLeg.getChild("shin");
            this.leftShin = this.leftLeg.getChild("shin");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
            // the helm: a brow and two cheek plates stand before the face and leave a slit between them; a ridge runs over the top
            root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F).uv(0, 27).cuboid(-4.5F, -7.5F, -4.9F, 9.0F, 2.0F, 1.0F)
                    .uv(110, 13).cuboid(-4.3F, -4.0F, -4.8F, 3.0F, 5.0F, 1.0F).uv(110, 13).mirrored().cuboid(1.3F, -4.0F, -4.8F, 3.0F, 5.0F, 1.0F).mirrored(false)
                    .uv(88, 13).cuboid(-1.0F, -9.2F, -4.7F, 2.0F, 2.0F, 9.0F), ModelTransform.NONE)
                .addChild("plume", ModelPartBuilder.create().uv(118, 11).cuboid(-1.0F, -2.8F, -1.5F, 2.0F, 3.0F, 3.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, -9.0F, 2.6F, -0.25F, 0.0F, 0.0F))
                .addChild("tail", ModelPartBuilder.create().uv(118, 0).cuboid(-1.0F, 0.0F, -0.4F, 2.0F, 9.0F, 2.0F, new Dilation(0.16F)), ModelTransform.of(0.0F, -2.6F, 1.2F, 0.35F, 0.0F, 0.0F));
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(32, 0).cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F).uv(88, 0).cuboid(-4.5F, -0.3F, -3.0F, 9.0F, 7.0F, 6.0F)
                .uv(110, 19).cuboid(-1.0F, 2.2F, -3.6F, 2.0F, 2.0F, 1.0F), ModelTransform.NONE);
            body.addChild("fauld", ModelPartBuilder.create().uv(44, 16).cuboid(-4.5F, 0.0F, -3.0F, 9.0F, 3.0F, 6.0F), ModelTransform.pivot(0.0F, 9.6F, 0.0F));
            body.addChild("cape", ModelPartBuilder.create().uv(0, 16).cuboid(-5.0F, 0.0F, -0.4F, 10.0F, 10.0F, 1.0F), ModelTransform.of(0.0F, 0.6F, 3.1F, 0.08F, 0.0F, 0.0F))
                .addChild("cape_low", ModelPartBuilder.create().uv(22, 16).cuboid(-5.0F, 0.0F, -0.4F, 10.0F, 9.0F, 1.0F, new Dilation(0.05F)), ModelTransform.pivot(0.0F, 9.8F, 0.0F));
            root.addChild("right_arm", arm(false), ModelTransform.pivot(-5.0F, 2.0F, 0.0F))
                .addChild("pauldron", pauldron(false), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.12F));
            root.addChild("left_arm", arm(true), ModelTransform.pivot(5.0F, 2.0F, 0.0F))
                .addChild("pauldron", pauldron(true), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.12F));
            root.addChild("right_leg", thigh(false), ModelTransform.pivot(-1.9F, 12.0F, 0.0F)).addChild("shin", shin(false), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
            root.addChild("left_leg", thigh(true), ModelTransform.pivot(1.9F, 12.0F, 0.0F)).addChild("shin", shin(true), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
            return TexturedModelData.of(data, 128, 64);
        }

        /** An arm with the flared cuff of a gauntlet. */
        private static ModelPartBuilder arm(boolean left) {
            return ModelPartBuilder.create().mirrored(left).uv(56, 0).cuboid(left ? -1.0F : -3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F).uv(98, 24).cuboid(left ? -1.5F : -3.5F, 5.4F, -2.5F, 5.0F, 3.0F, 5.0F);
        }

        /** Two plates for the shoulder, one under the other. */
        private static ModelPartBuilder pauldron(boolean left) {
            return ModelPartBuilder.create().mirrored(left).uv(74, 24).cuboid(left ? -1.4F : -4.6F, -3.6F, -3.0F, 6.0F, 3.0F, 6.0F, new Dilation(0.15F)).uv(22, 26).cuboid(left ? -1.1F : -3.9F, -1.0F, -2.5F, 5.0F, 2.0F, 5.0F);
        }

        /** A thigh in mail, with a plate that hangs over it. */
        private static ModelPartBuilder thigh(boolean left) {
            return ModelPartBuilder.create().mirrored(left).uv(72, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F).uv(74, 15).cuboid(left ? -1.7F : -2.3F, -0.4F, -3.1F, 4.0F, 5.0F, 1.0F);
        }

        /** A greave, the plate of the knee, and an iron shoe. */
        private static ModelPartBuilder shin(boolean left) {
            return ModelPartBuilder.create().mirrored(left).uv(18, 33).cuboid(-2.0F, -0.4F, -2.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.12F)).uv(118, 17).cuboid(-2.0F, -1.3F, -2.8F, 4.0F, 3.0F, 1.0F, new Dilation(0.2F))
                .uv(44, 25).cuboid(-2.0F, 3.9F, -3.6F, 4.0F, 2.0F, 6.0F, new Dilation(0.15F));
        }

        @Override
        public void setAngles(CryptGuardEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
            super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
            float t = animationProgress;
            float breath = MathHelper.sin(t * 0.05F);
            boolean asleep = entity.hasStatusEffect(ModEffects.SLEEP);
            float capeOut = limbDistance * 0.55F;
            this.body.roll = 0.0F;
            // the knee of the leg that is carried forward comes up, and its foot clears the ground
            this.rightShin.pitch = knee(limbAngle, limbDistance, false) * 0.75F;
            this.leftShin.pitch = knee(limbAngle, limbDistance, true) * 0.75F;
            this.rightLeg.pitch = this.rightLeg.pitch * 0.85F - this.rightShin.pitch * 0.6F;
            this.leftLeg.pitch = this.leftLeg.pitch * 0.85F - this.leftShin.pitch * 0.6F;
            if (entity.isKneeling()) {
                this.head.pitch = 0.7F + breath * 0.03F;
                this.head.yaw = 0.0F;
                this.body.pitch = 0.35F + breath * 0.015F;
                this.rightLeg.pitch = -1.1F;
                this.rightLeg.yaw = 0.12F;
                this.rightLeg.pivotZ = 3.0F;
                this.leftLeg.pitch = 0.4F;
                this.leftLeg.pivotZ = 4.0F;
                this.rightShin.pitch = 1.1F;
                this.leftShin.pitch = 1.47F;                                                 // the toes of this foot are on the ground, the heel is up
                this.rightArm.pitch = -0.7F;
                this.leftArm.pitch = 0.3F + breath * 0.03F;
                capeOut = -0.25F;
            } else if (asleep) {
                // asleep on its feet, leaning on the sword; now and then the head drops lower and comes up with a start
                float nod = Math.max(0.0F, MathHelper.sin(t * 0.045F));
                this.head.pitch = 0.5F + nod * nod * 0.25F;
                this.head.yaw = 0.0F;
                this.head.roll = MathHelper.sin(t * 0.03F) * 0.06F;
                this.rightArm.pitch = -0.5F;
                this.rightArm.yaw = -0.3F;
                this.leftArm.pitch = -0.5F;
                this.leftArm.yaw = 0.3F;
                this.body.pitch = 0.05F + breath * 0.015F;
            } else {
                // awake it walks heavily: the shoulders roll over each step and the arms hardly swing
                float step = MathHelper.sin(limbAngle * 0.6662F) * Math.min(1.0F, limbDistance * 2.0F);
                this.body.roll = step * 0.05F;
                this.body.yaw += step * 0.08F;
                this.head.roll = -step * 0.03F;
                this.leftArm.pitch *= 0.6F;
                if (this.handSwingProgress <= 0.0F) {
                    this.rightArm.pitch = this.rightArm.pitch * 0.4F - 0.25F + breath * 0.02F;      // the sword arm stays ready
                    this.rightArm.roll += 0.05F;
                }
            }
            this.fauld.pitch = -this.body.pitch * 0.6F;
            this.fauld.pivotZ = -9.6F * (float)Math.tan(this.body.pitch) * 0.6F;
            this.cape.pitch = 0.08F + capeOut + breath * 0.02F - this.body.pitch * 0.5F;
            this.cape.roll = MathHelper.sin(t * 0.07F) * 0.02F * (1.0F + limbDistance * 2.0F);
            // the lower half of it comes after the upper; kneeling, it lies along the ground
            this.capeLow.pitch = entity.isKneeling() ? 0.75F : capeOut * 0.45F + MathHelper.sin(t * 0.05F - 0.9F) * 0.03F;
            this.capeLow.roll = MathHelper.sin(t * 0.07F - 0.8F) * 0.03F * (1.0F + limbDistance * 2.0F);
            // the tail of the helm hangs straight down however the head is held, and swings after the step
            this.plume.pitch = -0.25F - limbDistance * 0.12F;
            this.tail.pitch = 0.35F - this.head.pitch + limbDistance * 0.35F + breath * 0.02F;
            this.tail.roll = -this.head.roll + MathHelper.sin(limbAngle * 0.6662F - 0.6F) * 0.12F * Math.min(1.0F, limbDistance * 2.0F) + MathHelper.sin(t * 0.04F) * 0.03F;
            this.hat.copyTransform(this.head);
        }
    }

    // ------------------------------------------------------------------------------------------------ the Uninvited

    /**
     * The Uninvited: a traveller in a deep hood and a cloak, with a blank mask for a face and what he has taken tied up in a cloth on his back.
     * He is seen in three places: stealing through a dream bent low, asleep on the ground at his camp, sitting by his light in his own dream.
     */
    public static class Intruder extends BipedEntityModel<UninvitedEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("uninvited"), "main");
        private final ModelPart hoodMid, hoodTip, cape, capeLow, bundle, rightShin, leftShin;

        public Intruder(ModelPart root) {
            super(root);
            this.hoodMid = this.head.getChild("hood_mid");
            this.hoodTip = this.hoodMid.getChild("hood_tip");
            this.cape = this.body.getChild("cape");
            this.capeLow = this.cape.getChild("cape_low");
            this.bundle = this.body.getChild("bundle");
            this.rightShin = this.rightLeg.getChild("shin");
            this.leftShin = this.leftLeg.getChild("shin");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
            // the mask stands before the face, and the hood reaches out past the mask
            root.addChild("head", ModelPartBuilder.create().uv(62, 0).cuboid(-4.0F, -8.0F, -3.8F, 8.0F, 8.0F, 8.0F).uv(0, 44).cuboid(-4.0F, -7.5F, -4.9F, 8.0F, 8.0F, 1.0F)
                    .uv(0, 0).cuboid(-4.5F, -8.7F, -4.2F, 9.0F, 9.0F, 9.0F).uv(0, 36).cuboid(-5.0F, -9.1F, -6.0F, 10.0F, 2.0F, 2.0F)
                    .uv(20, 27).cuboid(-4.95F, -7.4F, -5.6F, 1.0F, 7.0F, 2.0F).uv(20, 27).mirrored().cuboid(3.95F, -7.4F, -5.6F, 1.0F, 7.0F, 2.0F), ModelTransform.NONE)
                .addChild("hood_mid", ModelPartBuilder.create().uv(50, 29).cuboid(-3.0F, -2.0F, 0.0F, 6.0F, 5.0F, 3.0F), ModelTransform.of(0.0F, -6.2F, 4.2F, -0.32F, 0.0F, 0.0F))
                .addChild("hood_tip", ModelPartBuilder.create().uv(98, 29).cuboid(-2.0F, -1.4F, -0.4F, 4.0F, 4.0F, 3.0F), ModelTransform.of(0.0F, 0.6F, 2.6F, -0.6F, 0.0F, 0.0F));
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(36, 0).cuboid(-4.0F, 0.0F, -2.5F, 8.0F, 12.0F, 5.0F).uv(62, 16).cuboid(-5.0F, -0.6F, -3.5F, 10.0F, 6.0F, 7.0F), ModelTransform.NONE);
            body.addChild("cape", ModelPartBuilder.create().uv(36, 17).cuboid(-5.0F, 0.0F, -0.5F, 10.0F, 9.0F, 1.0F, new Dilation(0.06F)), ModelTransform.of(0.0F, 3.0F, 3.0F, 0.08F, 0.0F, 0.0F))
                .addChild("cape_low", ModelPartBuilder.create().uv(28, 27).cuboid(-5.0F, 0.0F, -0.5F, 10.0F, 7.0F, 1.0F, new Dilation(0.12F)), ModelTransform.pivot(0.0F, 8.8F, 0.0F));
            // a cloth tied across his chest, and the bundle in it
            body.addChild("bundle", ModelPartBuilder.create().uv(96, 16).cuboid(-4.0F, -1.0F, 0.0F, 8.0F, 7.0F, 6.0F).uv(112, 29).cuboid(-1.5F, 1.6F, -8.0F, 3.0F, 2.0F, 2.0F)
                .uv(124, 16).cuboid(-1.7F, 3.0F, -7.6F, 1.0F, 3.0F, 1.0F).uv(124, 16).cuboid(0.6F, 2.6F, -7.7F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, 1.0F, 3.3F));
            root.addChild("right_arm", arm(false), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
            root.addChild("left_arm", arm(true), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
            root.addChild("right_leg", ModelPartBuilder.create().uv(110, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F), ModelTransform.pivot(-1.9F, 12.0F, 0.0F)).addChild("shin", boot(false), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
            root.addChild("left_leg", ModelPartBuilder.create().uv(110, 0).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F), ModelTransform.pivot(1.9F, 12.0F, 0.0F)).addChild("shin", boot(true), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
            return TexturedModelData.of(data, 128, 64);
        }

        /** An arm in a dark sleeve, bound at the wrist; the cloak falls over the shoulder of it. */
        private static ModelPartBuilder arm(boolean left) {
            float x = left ? -1.0F : -3.0F;
            return ModelPartBuilder.create().mirrored(left).uv(94, 0).cuboid(x, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F).uv(0, 18).cuboid(left ? -0.9F : -4.1F, -2.7F, -2.5F, 5.0F, 5.0F, 5.0F)
                .uv(68, 29).cuboid(x, 4.6F, -2.0F, 4.0F, 4.0F, 4.0F, new Dilation(0.3F));
        }

        /** From the knee down: a soft boot. */
        private static ModelPartBuilder boot(boolean left) {
            return ModelPartBuilder.create().mirrored(left).uv(20, 18).cuboid(-2.0F, 0.2F, -2.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.3F)).uv(0, 28).cuboid(-2.0F, 3.9F, -3.7F, 4.0F, 2.0F, 6.0F, new Dilation(0.12F));
        }

        @Override
        public void setAngles(UninvitedEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
            int mode = entity.getMode(), state = entity.getState();
            boolean stealing = mode == UninvitedEntity.WALKER && state != UninvitedEntity.FLEEING;
            this.sneaking = stealing;
            this.riding = mode == UninvitedEntity.KEEPER;
            this.rightArmPose = BipedEntityModel.ArmPose.EMPTY;
            this.leftArmPose = BipedEntityModel.ArmPose.EMPTY;
            if (mode == UninvitedEntity.BODY) {
                limbDistance = 0.0F;
                headYaw = 0.0F;
                headPitch = 0.0F;
            }
            super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
            float t = animationProgress;
            float breath = MathHelper.sin(t * 0.08F);
            float stride = MathHelper.cos(limbAngle * 0.6662F) * limbDistance;
            float out = limbDistance * 0.45F, fold = 0.0F;                                 // how far the cloak flies behind him, and how it bends
            this.head.roll = 0.0F;
            this.rightShin.pitch = knee(limbAngle, limbDistance, false) * 0.9F;
            this.leftShin.pitch = knee(limbAngle, limbDistance, true) * 0.9F;
            this.rightLeg.pitch -= this.rightShin.pitch * 0.6F;
            this.leftLeg.pitch -= this.leftShin.pitch * 0.6F;
            this.bundle.visible = mode == UninvitedEntity.WALKER;                           // at his camp and in his own dream it is off his back
            if (mode == UninvitedEntity.BODY) {
                // on his side, an arm under his head
                this.head.yaw = 0.5F;
                this.head.pitch = 0.15F;
                this.rightArm.pitch = -2.6F;
                this.rightArm.yaw = -0.3F;
                this.leftArm.pitch = -0.35F + breath * 0.02F;
                this.leftArm.roll = -0.12F;
                this.rightLeg.pitch = -0.75F;                                               // the knees drawn up
                this.leftLeg.pitch = -0.45F;
                this.rightShin.pitch = 1.25F;
                this.leftShin.pitch = 1.0F;
                out = 0.1F;
                fold = -0.12F;
            } else if (mode == UninvitedEntity.KEEPER) {
                // hunched over his knees, hands hanging; he rocks a very little, and looks into his light
                this.body.pitch = 0.28F + breath * 0.012F;
                this.head.pivotY = 1.0F;
                this.head.pivotZ = -2.6F;
                this.head.roll = MathHelper.sin(t * 0.021F) * 0.05F;
                this.rightArm.pitch = -0.95F + breath * 0.03F;
                this.leftArm.pitch = -0.95F - breath * 0.03F;
                this.rightArm.pivotZ = -2.0F;
                this.leftArm.pivotZ = -2.0F;
                this.rightArm.pivotY = 3.0F;
                this.leftArm.pivotY = 3.0F;
                this.rightArm.roll = 0.1F;
                this.leftArm.roll = -0.1F;
                this.rightLeg.pitch = -2.36F;
                this.leftLeg.pitch = -2.35F;
                this.rightLeg.yaw = 0.16F;
                this.leftLeg.yaw = -0.16F;
                this.rightShin.pitch = 2.26F;
                this.leftShin.pitch = 2.2F;
                out = 0.24F;
                fold = 1.1F;                                                               // the cloak lies along the ground behind him
            } else if (state == UninvitedEntity.REACHING) {
                // the hand goes out to what he has come for, and the fingers work at it
                float reach = Math.min(1.0F, (t % 200.0F) / 12.0F);
                this.rightArm.pitch = -1.25F - 0.12F * MathHelper.sin(t * 0.3F);
                this.rightArm.yaw = -0.15F + 0.05F * MathHelper.sin(t * 0.47F);
                this.leftArm.pitch = 0.25F;
                this.head.pitch = 0.35F * reach;
                this.head.yaw += MathHelper.sin(t * 0.12F) * 0.25F * reach;                     // and he keeps looking over his shoulder
            } else if (state == UninvitedEntity.FLEEING) {
                this.rightArm.pitch = -2.2F + MathHelper.cos(limbAngle * 1.3F) * 0.6F;
                this.leftArm.pitch = -2.2F - MathHelper.cos(limbAngle * 1.3F) * 0.6F;
                this.rightArm.roll = 0.35F;
                this.leftArm.roll = -0.35F;
                this.body.pitch = 0.3F;
                this.head.pitch -= 0.2F;
                out = 0.35F + limbDistance * 0.65F;
                fold = 0.18F + MathHelper.sin(t * 0.6F) * 0.12F;
            } else {
                if (!entity.getMainHandStack().isEmpty()) {
                    // what he carries he holds to his chest
                    this.rightArm.pitch = -0.95F;
                    this.rightArm.yaw = -0.45F;
                }
                if (stealing) {
                    // a thief's walk, on his toes and with bent legs: the knees come up high, the feet go down slowly, the head turns to listen
                    float right = knee(limbAngle, limbDistance * 2.0F, false), left = knee(limbAngle, limbDistance * 2.0F, true);
                    this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662F) * 1.2F * limbDistance - 0.42F - right * 0.8F;
                    this.leftLeg.pitch = -MathHelper.cos(limbAngle * 0.6662F) * 1.2F * limbDistance - 0.42F - left * 0.8F;
                    this.rightShin.pitch = 0.62F + right * 0.95F;
                    this.leftShin.pitch = 0.62F + left * 0.95F;
                    this.head.yaw += MathHelper.sin(t * 0.06F) * 0.35F;
                    this.leftArm.roll -= 0.18F;
                    this.leftArm.pitch = this.leftArm.pitch * 0.4F - 0.3F;
                }
            }
            // the point of the hood hangs behind his head whatever way he looks, and swings after his steps
            this.hoodMid.pitch = -0.32F - this.head.pitch * 0.35F + Math.abs(stride) * 0.12F + (state == UninvitedEntity.FLEEING ? 0.5F : 0.0F);
            this.hoodTip.pitch = -0.6F - this.head.pitch * 0.3F + Math.abs(stride) * 0.2F + breath * 0.04F + (state == UninvitedEntity.FLEEING ? 0.4F : 0.0F);
            this.hoodTip.roll = MathHelper.sin(t * 0.07F) * 0.06F + stride * 0.12F;
            // the cloak hangs plumb from a back that is bent, and its lower half follows the upper
            this.cape.pitch = 0.08F + out - this.body.pitch * 0.85F + breath * 0.012F;
            this.capeLow.pitch = fold + limbDistance * 0.15F + breath * 0.03F;
            this.capeLow.roll = stride * 0.05F;
            this.bundle.pitch = Math.abs(stride) * 0.06F;
            this.bundle.roll = stride * 0.05F;
            this.hat.copyTransform(this.head);
        }
    }

    // ------------------------------------------------------------------------------------------------ the First Dreamer

    /** The First Dreamer: an old man in the habit he gave the abode, white now, with hair down his back and the longest beard there is. */
    public static class Elder extends BipedEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("first_dreamer"), "main");
        private final ModelPart hair, beard, beardMid, beardEnd, rightHand, leftHand;

        public Elder(ModelPart root) {
            super(root);
            this.hair = this.head.getChild("hair");
            this.beard = this.head.getChild("beard");
            this.beardMid = this.beard.getChild("beard_mid");
            this.beardEnd = this.beardMid.getChild("beard_end");
            this.rightHand = this.rightArm.getChild("hand");
            this.leftHand = this.leftArm.getChild("hand");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            habit(root);
            ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(52, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F).uv(116, 11).cuboid(-1.0F, -5.0F, -5.6F, 2.0F, 3.0F, 2.0F)
                .uv(38, 27).cuboid(-4.5F, -7.2F, -4.5F, 9.0F, 1.0F, 9.0F, new Dilation(0.1F)).uv(122, 0).cuboid(-1.0F, -7.8F, -5.0F, 2.0F, 2.0F, 1.0F), ModelTransform.NONE);
            head.addChild("hair", ModelPartBuilder.create().uv(102, 17).cuboid(-4.5F, 0.0F, -2.6F, 9.0F, 12.0F, 3.0F), ModelTransform.pivot(0.0F, -7.9F, 4.3F));
            head.addChild("beard", ModelPartBuilder.create().uv(74, 27).cuboid(-4.0F, 0.0F, -1.4F, 8.0F, 5.0F, 3.0F, new Dilation(0.08F)), ModelTransform.pivot(0.0F, -2.0F, -4.0F))
                .addChild("beard_mid", ModelPartBuilder.create().uv(86, 19).cuboid(-3.0F, 0.0F, -1.0F, 6.0F, 6.0F, 2.0F), ModelTransform.pivot(0.0F, 4.4F, 0.0F))
                .addChild("beard_end", ModelPartBuilder.create().uv(38, 18).cuboid(-2.0F, -0.4F, -0.6F, 4.0F, 7.0F, 1.0F), ModelTransform.pivot(0.0F, 5.5F, 0.0F));
            // where he sits, the robe lies about him on the ground
            root.getChild("body").addChild("pool", ModelPartBuilder.create().uv(0, 19).cuboid(-5.5F, 11.6F, -3.7F, 11.0F, 4.0F, 8.0F), ModelTransform.NONE);
            return TexturedModelData.of(data, 128, 64);
        }

        /** Sets him down on the ground: the legs out before him, a hand on each knee, the beard down his chest and along his lap. */
        public void sit(float age, float turn, float nod, boolean alone) {
            this.setVisible(true);
            this.child = false;
            this.sneaking = false;
            float breath = MathHelper.sin(age * 0.05F);
            // with no one by he dozes: the head sinks by little and little, and comes up again
            float doze = alone ? Math.max(0.0F, MathHelper.sin(age * 0.021F)) : 0.0F;
            this.head.setAngles(nod + doze * doze * 0.22F, turn, alone ? MathHelper.sin(age * 0.017F) * 0.05F : 0.0F);
            this.body.setAngles(0.0F, 0.0F, 0.0F);
            // the hands on the knees; a finger moves now and then, as if counting
            float count = Math.max(0.0F, MathHelper.sin(age * 0.09F) - 0.7F);
            this.rightArm.setAngles(-1.10F - breath * 0.02F, 0.10F, 0.0F);
            this.leftArm.setAngles(-1.10F - breath * 0.02F, -0.10F, 0.0F);
            this.rightHand.setAngles(-0.30F - count * 0.5F, 0.0F, 0.0F);
            this.leftHand.setAngles(-0.30F, 0.0F, 0.0F);
            this.rightLeg.setAngles(-1.69F, 0.14F, 0.0F);
            this.leftLeg.setAngles(-1.69F, -0.14F, 0.0F);
            // whatever way he looks, the beard hangs from his chin to his lap and lies down along it; the lower the chin, the sooner it bends
            float chin = 4.0F * MathHelper.sin(this.head.pitch) - 2.0F * MathHelper.cos(this.head.pitch);
            float room = (8.0F - chin - 4.4F) / 5.5F;
            float bend = (float)Math.acos(MathHelper.clamp(room, 0.0F, 1.0F));
            hold(this.beard, this.head, 0.03F + breath * 0.015F, turn * 0.45F, 0.0F);
            this.beardMid.setAngles(-bend, -turn * 0.35F, 0.0F);
            this.beardEnd.setAngles(bend - 1.52F + Math.max(0.0F, room - 1.0F) * 1.2F - breath * 0.02F, 0.0F, 0.0F);
            hold(this.hair, this.head, this.head.pitch > 0.0F ? this.head.pitch * 0.86F : this.head.pitch * 0.1F, turn * 0.6F, 0.0F);
            this.hat.copyTransform(this.head);
        }
    }

    // ------------------------------------------------------------------------------------------------ a passer-by

    /** A passer-by: the shape of a person with no face, pale and half there, its head bowed. It does not walk so much as drift. */
    public static class Passer extends PlayerEntityModel<PasserbyEntity> {
        public float there = 1.0F;

        public Passer(ModelPart root) {
            super(root, false);
        }

        @Override
        public void setAngles(PasserbyEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
            super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
            float t = animationProgress + entity.getId() * 7.0F;
            float sway = MathHelper.sin(t * 0.05F);
            this.head.pitch = 0.32F + MathHelper.sin(t * 0.031F) * 0.05F;
            this.head.yaw = sway * 0.06F;
            this.head.roll = MathHelper.sin(t * 0.027F) * 0.07F;
            // the arms hang and trail; the legs hardly part, as though the ground were not quite under them
            this.rightArm.pitch = this.rightArm.pitch * 0.25F + limbDistance * 0.25F;
            this.leftArm.pitch = this.leftArm.pitch * 0.25F + limbDistance * 0.25F;
            this.rightArm.roll = 0.06F + sway * 0.04F;
            this.leftArm.roll = -0.06F + sway * 0.04F;
            this.rightLeg.pitch = this.rightLeg.pitch * 0.3F + limbDistance * 0.12F;
            this.leftLeg.pitch = this.leftLeg.pitch * 0.3F + limbDistance * 0.2F;
            this.body.pitch = limbDistance * 0.12F;
            this.body.roll = sway * 0.025F;
            layers(this);
            this.there = 1.0F - entity.getMelt() / (float)PasserbyEntity.MELTS_IN;
        }
    }

    // ------------------------------------------------------------------------------------------------ the woven guardian

    /**
     * A woven guardian: thread wound upon a spindle, with a wooden bar for shoulders, a bobbin at the end of it for each, an embroidery hoop
     * for a face and a needle as long as itself for a spear. It moves as a thing on strings moves: in starts, with stops between. At its post
     * it stands with the needle upright beside it; roused, it levels the needle.
     */
    public static class Woven extends BipedEntityModel<WovenGuardianEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("woven_guardian"), "main");
        private final ModelPart needle, fringe;

        public Woven(ModelPart root) {
            super(root, RenderLayer::getEntityCutoutNoCull);
            this.needle = this.rightArm.getChild("needle");
            this.fringe = this.body.getChild("fringe");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            // the hoop with the cloth sunk in it, and behind it the ball the rest is wound from
            root.addChild("head", ModelPartBuilder.create().uv(4, 23).cuboid(-4.5F, -9.0F, -3.5F, 9.0F, 9.0F, 2.0F).uv(44, 0).cuboid(-3.5F, -8.0F, -2.4F, 7.0F, 7.0F, 1.0F)
                .uv(24, 12).cuboid(-3.5F, -7.5F, -1.5F, 7.0F, 6.0F, 5.0F, new Dilation(0.04F)).uv(54, 33).cuboid(-1.0F, -10.5F, -3.0F, 2.0F, 2.0F, 1.0F).uv(54, 28).cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.NONE);
            root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
            // a great spool for a body: the thread between two wheels of wood, and its loose ends under the lower one
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(26, 23).cuboid(-4.0F, 0.0F, -3.0F, 8.0F, 2.0F, 6.0F).uv(24, 0).cuboid(-3.0F, 2.0F, -2.0F, 6.0F, 8.0F, 4.0F)
                .uv(26, 31).cuboid(-4.0F, 10.0F, -3.0F, 8.0F, 2.0F, 6.0F), ModelTransform.NONE);
            body.addChild("fringe", ModelPartBuilder.create().uv(48, 8).cuboid(-4.0F, 0.0F, -2.81F, 8.0F, 8.0F, 0.0F, FORE).cuboid(-4.0F, 0.0F, -2.79F, 8.0F, 8.0F, 0.0F, HIND).uv(48, 8).cuboid(-4.0F, 0.0F, 2.79F, 8.0F, 8.0F, 0.0F, FORE).cuboid(-4.0F, 0.0F, 2.81F, 8.0F, 8.0F, 0.0F, HIND)
                .uv(4, 0).cuboid(-3.81F, 0.0F, -3.0F, 0.0F, 8.0F, 6.0F, ONE).cuboid(-3.79F, 0.0F, -3.0F, 0.0F, 8.0F, 6.0F, OTHER).uv(4, 0).cuboid(3.79F, 0.0F, -3.0F, 0.0F, 8.0F, 6.0F, ONE).cuboid(3.81F, 0.0F, -3.0F, 0.0F, 8.0F, 6.0F, OTHER), ModelTransform.pivot(0.0F, 11.9F, 0.0F));
            ModelPartData right = root.addChild("right_arm", arm(false), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
            right.addChild("needle", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5F, -22.0F, -0.5F, 1.0F, 29.0F, 1.0F).uv(56, 22).cuboid(-1.5F, 6.4F, -0.5F, 3.0F, 5.0F, 1.0F, new Dilation(0.1F)),
                ModelTransform.pivot(-1.0F, 11.5F, 0.0F));
            root.addChild("left_arm", arm(true), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
            root.addChild("right_leg", leg(false), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            root.addChild("left_leg", leg(true), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            return TexturedModelData.of(data, 64, 64);
        }

        /** A bobbin at the shoulder, a rod wound with thread, a bead for an elbow and a knob for a hand. */
        private static ModelPartBuilder arm(boolean left) {
            float x = left ? 0.0F : -2.0F;
            return ModelPartBuilder.create().mirrored(left).uv(4, 14).cuboid(x - 1.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(48, 16).cuboid(x, 1.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .uv(26, 39).cuboid(x - 0.5F, 5.0F, -1.5F, 3.0F, 2.0F, 3.0F).uv(56, 16).cuboid(x, 6.5F, -1.0F, 2.0F, 4.0F, 2.0F).uv(14, 34).cuboid(x - 0.5F, 10.0F, -1.5F, 3.0F, 3.0F, 3.0F);
        }

        private static ModelPartBuilder leg(boolean left) {
            return ModelPartBuilder.create().mirrored(left).uv(16, 0).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 12.0F, 2.0F).uv(0, 34).cuboid(-1.5F, 10.0F, -2.5F, 3.0F, 2.0F, 4.0F);
        }

        /** A motion pulled on strings: it goes most of the way at once, and then waits. */
        private static float jerk(float t, float rate) {
            float p = t * rate;
            float whole = MathHelper.floor(p);
            float part = p - whole;
            float eased = part < 0.35F ? part / 0.35F : 1.0F;
            eased = eased * eased * (3.0F - 2.0F * eased);
            return MathHelper.sin((whole + eased) * 1.7F);
        }

        @Override
        public void setAngles(WovenGuardianEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
            super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
            float t = animationProgress;
            float stride = MathHelper.cos(limbAngle * 0.6662F) * limbDistance;
            float strike = this.handSwingProgress;
            // stiff legs, lifted from the hip as a puppet's are
            this.rightLeg.pitch *= 0.8F;
            this.leftLeg.pitch *= 0.8F;
            this.rightLeg.roll = 0.03F;
            this.leftLeg.roll = -0.03F;
            this.body.roll = MathHelper.sin(limbAngle * 0.6662F) * 0.05F * Math.min(1.0F, limbDistance * 2.0F);
            if (entity.isRoused()) {
                // the needle goes level, one hand at its eye and the other before it; to strike, both are thrown forward
                float out = MathHelper.sin(MathHelper.sqrt(strike) * (float)Math.PI);
                float reach = jerk(t, 0.16F) * 0.05F;
                this.rightArm.pitch = -0.55F + reach - out * 0.85F;
                this.rightArm.yaw = -0.2F;
                this.rightArm.roll = 0.0F;
                this.leftArm.pitch = -0.98F + reach - out * 0.55F;
                this.leftArm.yaw = 0.62F;
                this.leftArm.roll = 0.0F;
                this.body.yaw = out * 0.2F;
                this.head.roll = jerk(t + 3.0F, 0.11F) * 0.2F;                     // the head tips from side to side, in starts
                hold(this.needle, this.rightArm, (float)Math.PI * 0.5F + 0.05F + reach, -0.06F, 0.0F);
            } else {
                // at its post it stands with the needle upright beside it and its head a little bowed, and now and then looks up
                this.rightArm.pitch = -0.34F + this.rightArm.pitch * 0.15F;
                this.rightArm.yaw = 0.0F;
                this.rightArm.roll = 0.1F;
                this.leftArm.pitch = this.leftArm.pitch * 0.6F + jerk(t + 5.0F, 0.025F) * 0.07F;
                this.leftArm.roll = -0.08F;
                this.head.pitch += 0.12F - Math.max(0.0F, jerk(t, 0.02F) - 0.6F) * 0.5F;
                this.head.roll = jerk(t + 7.0F, 0.03F) * 0.07F;
                hold(this.needle, this.rightArm, -Math.abs(stride) * 0.12F, 0.0F, 0.04F);
            }
            this.hat.copyTransform(this.head);
            // the loose ends under it hang straight down however it stands, and swing after its steps
            this.fringe.pitch = -this.body.pitch + stride * 0.22F + MathHelper.sin(t * 0.07F) * 0.03F;
            this.fringe.roll = -this.body.roll * 1.6F + MathHelper.sin(t * 0.05F) * 0.03F;
        }
    }
}
