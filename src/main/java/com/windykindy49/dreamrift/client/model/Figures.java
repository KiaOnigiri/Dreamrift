package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.CryptGuardEntity;
import com.windykindy49.dreamrift.entity.PasserbyEntity;
import com.windykindy49.dreamrift.entity.SleepwalkerEntity;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.entity.WovenGuardianEntity;
import com.windykindy49.dreamrift.registry.ModEffects;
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
import net.minecraft.util.math.MathHelper;

/**
 * Those of the mod who go on two legs. Each is built on the frame of a person (so that what a person can hold, they can hold) with what
 * makes them themselves hung on it: a hood that droops, the skirt of a robe, a cape, plates on the shoulders, a beard, a needle through a
 * head of thread. The skin of the frame lies in the left half of a 128x64 sheet where a player's skin would; the rest is in the right half.
 */
public final class Figures {
    private Figures() {
    }

    private static final float RAD = 0.017453292F;

    private static ModelData person() {
        return PlayerEntityModel.getTexturedModelData(Dilation.NONE, false);
    }

    private static void layers(PlayerEntityModel<?> m) {
        m.hat.copyTransform(m.head);
        m.jacket.copyTransform(m.body);
        m.rightSleeve.copyTransform(m.rightArm);
        m.leftSleeve.copyTransform(m.leftArm);
        m.rightPants.copyTransform(m.rightLeg);
        m.leftPants.copyTransform(m.leftLeg);
    }

    // ------------------------------------------------------------------------------------------------ the sleepwalker

    /** A keeper of the abode: a hooded figure in a long robe. Asleep, it shuffles with its head down and its arms held out before it. */
    public static class Sleepwalker extends PlayerEntityModel<SleepwalkerEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sleepwalker"), "main");
        private final ModelPart hoodTip, robe, cordA, cordB;

        public Sleepwalker(ModelPart root) {
            super(root, false);
            this.hoodTip = this.head.getChild("hood_tip");
            this.robe = this.body.getChild("robe");
            this.cordA = this.body.getChild("cord_a");
            this.cordB = this.body.getChild("cord_b");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = person();
            ModelPartData root = data.getRoot();
            root.getChild("head").addChild("hood_tip", ModelPartBuilder.create().uv(64, 0).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 5.0F), ModelTransform.of(0.0F, -6.0F, 3.6F, -0.6F, 0.0F, 0.0F));
            ModelPartData body = root.getChild("body");
            body.addChild("robe", ModelPartBuilder.create().uv(64, 16).cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 11.0F, 4.0F, new Dilation(0.55F)), ModelTransform.pivot(0.0F, 11.6F, 0.0F));
            body.addChild("cord_a", ModelPartBuilder.create().uv(108, 16).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.pivot(2.0F, 10.0F, -2.7F));
            body.addChild("cord_b", ModelPartBuilder.create().uv(108, 16).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.pivot(0.8F, 10.0F, -2.7F));
            root.getChild("right_arm").addChild("cuff", ModelPartBuilder.create().uv(90, 16).cuboid(-3.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F, new Dilation(0.6F)), ModelTransform.NONE);
            root.getChild("left_arm").addChild("cuff", ModelPartBuilder.create().uv(90, 16).mirrored().cuboid(-1.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F, new Dilation(0.6F)), ModelTransform.NONE);
            return TexturedModelData.of(data, 128, 64);
        }

        @Override
        public void setAngles(SleepwalkerEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
            super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
            float t = animationProgress;
            float stride = MathHelper.cos(limbAngle * 0.6662F) * limbDistance;
            float breath = MathHelper.sin(t * 0.06F);
            if (!entity.isAwake()) {
                // asleep: the head hangs and lolls, the arms float out in front and never quite keep level, the feet drag
                float sway = MathHelper.sin(t * 0.07F);
                this.head.pitch = 0.55F + breath * 0.04F;
                this.head.yaw = sway * 0.10F;
                this.head.roll = MathHelper.sin(t * 0.043F) * 0.16F;
                this.rightArm.pitch = -1.45F + sway * 0.06F + stride * 0.08F;
                this.leftArm.pitch = -1.38F - sway * 0.06F - stride * 0.08F + MathHelper.sin(t * 0.11F) * 0.05F;
                this.rightArm.yaw = -0.08F;
                this.leftArm.yaw = 0.08F;
                this.rightArm.roll = MathHelper.sin(t * 0.09F + 1.0F) * 0.04F;
                this.leftArm.roll = MathHelper.sin(t * 0.09F) * 0.04F;
                this.rightLeg.pitch *= 0.55F;
                this.leftLeg.pitch *= 0.55F;
                // each step tips the whole body over the foot that takes it
                this.body.roll = sway * 0.03F + MathHelper.sin(limbAngle * 0.6662F) * 0.07F * Math.min(1.0F, limbDistance * 2.0F);
                this.body.pitch = 0.08F + breath * 0.01F;
            } else {
                this.body.roll = 0.0F;
                this.head.roll = 0.0F;
            }
            // the skirt of the robe swings a little behind the stride; the tip of the hood and the ends of the cord swing after it
            this.robe.pitch = -this.body.pitch + Math.abs(stride) * 0.06F;
            this.robe.pivotZ = -11.6F * (float)Math.tan(this.body.pitch);              // it hangs plumb over the feet however the back is bent
            this.robe.roll = -this.body.roll * 0.6F + stride * 0.05F;
            this.hoodTip.pitch = -0.6F - this.head.pitch * 0.5F + Math.abs(stride) * 0.15F + breath * 0.03F;
            this.hoodTip.roll = -this.head.roll * 0.8F;
            this.cordA.pitch = -this.body.pitch + stride * 0.3F;
            this.cordB.pitch = -this.body.pitch - stride * 0.25F;
            this.cordA.roll = MathHelper.sin(t * 0.08F) * 0.06F - this.body.roll;
            this.cordB.roll = MathHelper.sin(t * 0.08F + 0.9F) * 0.06F - this.body.roll;
            layers(this);
        }
    }

    // ------------------------------------------------------------------------------------------------ the guard of the crypt

    /** The guard: a tall figure in black plate, crested, caped. Beaten down, it kneels on one knee with its head bowed. */
    public static class Guard extends PlayerEntityModel<CryptGuardEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("crypt_guard"), "main");
        private final ModelPart cape, fauld;

        public Guard(ModelPart root) {
            super(root, false);
            this.cape = this.body.getChild("cape");
            this.fauld = this.body.getChild("fauld");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = person();
            ModelPartData root = data.getRoot();
            root.getChild("head").addChild("crest", ModelPartBuilder.create().uv(64, 0).cuboid(-0.5F, -12.0F, -4.5F, 1.0F, 4.0F, 9.0F), ModelTransform.NONE);
            root.getChild("right_arm").addChild("pauldron", ModelPartBuilder.create().uv(86, 0).cuboid(-4.0F, -3.5F, -3.0F, 5.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.12F));
            root.getChild("left_arm").addChild("pauldron", ModelPartBuilder.create().uv(86, 0).mirrored().cuboid(-1.0F, -3.5F, -3.0F, 5.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.12F));
            ModelPartData body = root.getChild("body");
            body.addChild("fauld", ModelPartBuilder.create().uv(64, 16).cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 4.0F, 4.0F, new Dilation(0.55F)), ModelTransform.pivot(0.0F, 9.6F, 0.0F));
            body.addChild("cape", ModelPartBuilder.create().uv(64, 26).cuboid(-5.0F, 0.0F, 0.0F, 10.0F, 18.0F, 1.0F), ModelTransform.of(0.0F, 0.5F, 2.3F, 0.08F, 0.0F, 0.0F));
            return TexturedModelData.of(data, 128, 64);
        }

        @Override
        public void setAngles(CryptGuardEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
            super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
            float t = animationProgress;
            float breath = MathHelper.sin(t * 0.05F);
            boolean asleep = entity.hasStatusEffect(ModEffects.SLEEP);
            float capeOut = limbDistance * 0.55F;
            this.body.roll = 0.0F;
            if (entity.isKneeling()) {
                this.head.pitch = 0.7F + breath * 0.03F;
                this.head.yaw = 0.0F;
                this.body.pitch = 0.35F + breath * 0.015F;
                this.rightLeg.pitch = -1.45F;
                this.rightLeg.pivotZ = 2.0F;
                this.leftLeg.pitch = 0.5F;
                this.leftLeg.pivotZ = 4.0F;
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
            this.cape.pitch = 0.08F + capeOut + breath * 0.025F - this.body.pitch * 0.5F;
            this.cape.roll = MathHelper.sin(t * 0.07F) * 0.03F * (1.0F + limbDistance * 2.0F);
            layers(this);
        }
    }

    // ------------------------------------------------------------------------------------------------ the Uninvited

    /** The Uninvited in his three places: stealing through a dream bent low, asleep on the ground at his camp, sitting by his light in his own dream. */
    public static class Intruder extends PlayerEntityModel<UninvitedEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("uninvited"), "main");
        private final ModelPart hoodTip, ties, satchel;

        public Intruder(ModelPart root) {
            super(root, false);
            this.hoodTip = this.head.getChild("hood_tip");
            this.ties = this.head.getChild("ties");
            this.satchel = this.body.getChild("satchel");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = person();
            ModelPartData root = data.getRoot();
            ModelPartData head = root.getChild("head");
            head.addChild("hood_tip", ModelPartBuilder.create().uv(64, 0).cuboid(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 4.0F), ModelTransform.of(0.0F, -7.0F, 3.6F, -0.45F, 0.0F, 0.0F));
            head.addChild("ties", ModelPartBuilder.create().uv(84, 0).cuboid(-1.6F, 0.0F, 0.0F, 1.0F, 6.0F, 1.0F).uv(84, 0).cuboid(0.6F, 0.0F, 0.0F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0.0F, -4.0F, 4.3F, 0.25F, 0.0F, 0.0F));
            root.getChild("body").addChild("satchel", ModelPartBuilder.create().uv(64, 10).cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 6.0F, 3.0F), ModelTransform.pivot(0.0F, 5.0F, 2.0F));
            return TexturedModelData.of(data, 128, 64);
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
            this.head.roll = 0.0F;
            if (mode == UninvitedEntity.BODY) {
                // on his side, an arm under his head
                this.head.yaw = 0.5F;
                this.head.pitch = 0.15F;
                this.rightArm.pitch = -2.6F;
                this.rightArm.yaw = -0.3F;
                this.leftArm.pitch = -0.35F + breath * 0.02F;
                this.leftArm.roll = -0.12F;
                this.rightLeg.pitch = -0.3F;
                this.leftLeg.pitch = 0.12F;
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
            } else {
                if (!entity.getMainHandStack().isEmpty()) {
                    // what he carries he holds to his chest
                    this.rightArm.pitch = -0.95F;
                    this.rightArm.yaw = -0.45F;
                }
                if (stealing) {
                    // a thief's walk: the knees come up high, the feet go down slowly, the head turns to listen
                    float lift = Math.min(1.0F, limbDistance * 3.0F);
                    this.rightLeg.pitch = this.rightLeg.pitch * 1.25F - Math.max(0.0F, stride) * 0.35F * lift;
                    this.leftLeg.pitch = this.leftLeg.pitch * 1.25F - Math.max(0.0F, -stride) * 0.35F * lift;
                    this.head.yaw += MathHelper.sin(t * 0.06F) * 0.35F;
                    this.leftArm.roll -= 0.18F;
                    this.leftArm.pitch = this.leftArm.pitch * 0.4F - 0.3F;
                }
            }
            this.hoodTip.pitch = -0.45F - this.head.pitch * 0.4F + Math.abs(stride) * 0.2F + (state == UninvitedEntity.FLEEING ? 0.6F : 0.0F);
            this.ties.pitch = 0.25F - this.head.pitch * 0.6F + limbDistance * 0.9F + breath * 0.05F;
            this.ties.roll = MathHelper.sin(t * 0.1F) * 0.08F + stride * 0.15F;
            this.satchel.pitch = -this.body.pitch * 0.7F + Math.abs(stride) * 0.12F;
            this.satchel.roll = stride * 0.08F;
            layers(this);
        }
    }

    // ------------------------------------------------------------------------------------------------ the First Dreamer

    /** The frame of the First Dreamer; its renderer seats him. He has the longest beard there is. */
    public static class Elder extends PlayerEntityModel<LivingEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("first_dreamer"), "main");
        public final ModelPart beard;

        public Elder(ModelPart root) {
            super(root, false);
            this.beard = this.head.getChild("beard");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = person();
            data.getRoot().getChild("head").addChild("beard", ModelPartBuilder.create().uv(64, 0).cuboid(-3.0F, 0.0F, -0.6F, 6.0F, 7.0F, 1.0F), ModelTransform.pivot(0.0F, -0.6F, -4.0F));
            return TexturedModelData.of(data, 128, 64);
        }

        public void layers() {
            Figures.layers(this);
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
     * A woven guardian: a tall thin doll of thread with a ball of it for a head and the needle that made it still through that. It moves
     * as a thing on strings moves: in starts, with stops between. At its post it stands with its hands folded; roused, its arms come up.
     */
    public static class Woven extends BipedEntityModel<WovenGuardianEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("woven_guardian"), "main");
        private final ModelPart needle, spool, strandRight, strandLeft;

        public Woven(ModelPart root) {
            super(root, RenderLayer::getEntityCutoutNoCull);
            this.needle = this.head.getChild("needle");
            this.spool = this.body.getChild("spool");
            this.strandRight = this.rightArm.getChild("strand");
            this.strandLeft = this.leftArm.getChild("strand");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F), ModelTransform.NONE);
            root.addChild("hat", ModelPartBuilder.create().uv(28, 0).cuboid(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F, new Dilation(0.6F)), ModelTransform.NONE);
            head.addChild("needle", ModelPartBuilder.create().uv(0, 30).cuboid(-0.5F, -0.5F, -8.0F, 1.0F, 1.0F, 16.0F), ModelTransform.of(0.0F, -3.5F, 0.0F, 0.5F, 0.7F, 0.0F));
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 14).cuboid(-3.0F, 0.0F, -1.5F, 6.0F, 12.0F, 3.0F), ModelTransform.NONE);
            body.addChild("spool", ModelPartBuilder.create().uv(18, 14).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 6.0F, 3.0F), ModelTransform.pivot(0.0F, 2.0F, 1.5F));
            ModelPartData right = root.addChild("right_arm", ModelPartBuilder.create().uv(32, 14).cuboid(0.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
            right.addChild("fingers", ModelPartBuilder.create().uv(56, 0).cuboid(0.0F, 12.0F, -1.0F, 1.0F, 3.0F, 1.0F).uv(56, 0).cuboid(1.0F, 12.0F, 0.0F, 1.0F, 3.0F, 1.0F), ModelTransform.NONE);
            right.addChild("strand", ModelPartBuilder.create().uv(48, 14).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 9.0F, 0.0F), ModelTransform.pivot(1.0F, 9.0F, 1.1F));
            ModelPartData left = root.addChild("left_arm", ModelPartBuilder.create().uv(32, 14).mirrored().cuboid(-2.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
            left.addChild("fingers", ModelPartBuilder.create().uv(56, 0).mirrored().cuboid(-1.0F, 12.0F, -1.0F, 1.0F, 3.0F, 1.0F).uv(56, 0).mirrored().cuboid(-2.0F, 12.0F, 0.0F, 1.0F, 3.0F, 1.0F), ModelTransform.NONE);
            left.addChild("strand", ModelPartBuilder.create().uv(48, 14).mirrored().cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 9.0F, 0.0F), ModelTransform.pivot(-1.0F, 9.0F, 1.1F));
            root.addChild("right_leg", ModelPartBuilder.create().uv(40, 14).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
            root.addChild("left_leg", ModelPartBuilder.create().uv(40, 14).mirrored().cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
            return TexturedModelData.of(data, 64, 64);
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
            float breath = MathHelper.sin(t * 0.05F);
            float stride = MathHelper.cos(limbAngle * 0.6662F) * limbDistance;
            // stiff legs, lifted from the hip as a puppet's are
            this.rightLeg.pitch *= 0.8F;
            this.leftLeg.pitch *= 0.8F;
            this.rightLeg.roll = 0.03F;
            this.leftLeg.roll = -0.03F;
            this.body.roll = MathHelper.sin(limbAngle * 0.6662F) * 0.06F * Math.min(1.0F, limbDistance * 2.0F);
            if (entity.isRoused()) {
                float reach = jerk(t, 0.16F) * 0.14F;
                this.rightArm.pitch = -1.55F + reach;
                this.leftArm.pitch = -1.55F - reach;
                this.rightArm.yaw = -0.12F;
                this.leftArm.yaw = 0.12F;
                this.rightArm.roll = 0.0F;
                this.leftArm.roll = 0.0F;
                this.head.roll = jerk(t + 3.0F, 0.11F) * 0.22F;                    // the head tips from side to side, in starts
                float strike = this.handSwingProgress;
                if (strike > 0.0F) {
                    // both arms go up and come down together
                    float s = MathHelper.sin(MathHelper.sqrt(strike) * (float)Math.PI);
                    float down = MathHelper.sin(strike * (float)Math.PI);
                    this.rightArm.pitch = -1.55F - s * 1.2F + down * 1.5F;
                    this.leftArm.pitch = -1.55F - s * 1.2F + down * 1.5F;
                    this.body.pitch = down * 0.25F;
                }
            } else {
                // at its post it stands with its hands folded and its head a little bowed, and now and then looks up
                this.rightArm.pitch = -0.55F;
                this.leftArm.pitch = -0.55F;
                this.rightArm.yaw = -0.5F;
                this.leftArm.yaw = 0.5F;
                this.head.pitch += 0.22F - Math.max(0.0F, jerk(t, 0.02F) - 0.6F) * 0.5F;
                this.head.roll = jerk(t + 7.0F, 0.03F) * 0.06F;
            }
            this.hat.copyTransform(this.head);
            this.needle.roll = breath * 0.02F;
            this.spool.yaw = limbDistance > 0.05F ? limbAngle * 0.5F : 0.0F;           // walking, it pays out thread: the spool on its back turns
            // the loose ends hang straight down whatever the arms do, and swing
            this.strandRight.pitch = -this.rightArm.pitch + MathHelper.sin(t * 0.09F) * 0.12F + stride * 0.3F;
            this.strandLeft.pitch = -this.leftArm.pitch + MathHelper.sin(t * 0.09F + 1.3F) * 0.12F - stride * 0.3F;
            this.strandRight.roll = -this.rightArm.roll + MathHelper.sin(t * 0.07F) * 0.08F;
            this.strandLeft.roll = -this.leftArm.roll - MathHelper.sin(t * 0.07F) * 0.08F;
        }
    }
}
