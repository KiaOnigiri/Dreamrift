package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.client.model.SleeplessModel;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.quiet.entity.AlarmEntity;
import com.windykindy49.dreamrift.quiet.entity.CreakEntity;
import com.windykindy49.dreamrift.quiet.entity.DraughtEntity;
import com.windykindy49.dreamrift.quiet.entity.DropEntity;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
import com.windykindy49.dreamrift.quiet.entity.ShadowEntity;
import com.windykindy49.dreamrift.quiet.entity.WatcherEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** How those move who come by night. Their forms are in {@link QuietForms}. */
final class QuietModels {
    private static final float DEG = 0.017453292F;

    private QuietModels() {
    }

    // ------------------------------------------------------------------------------------------------ the mosquito

    static final class Mosquito extends EntityModel<MosquitoEntity> {
        private final ModelPart body, head, sting, wingL, wingR;
        private final ModelPart[] belly = new ModelPart[3], feelers = new ModelPart[2], thigh = new ModelPart[6], shin = new ModelPart[6], foot = new ModelPart[6];
        /** How its legs are held in the air, and how it stands on them: which way, how far down the thigh, how far the shin. The same as in tools/quiet_mobs.py. */
        private static final float[][] AIR = {{38, 34, 58}, {-8, 62, 24}, {-46, 30, 40}}, SITS = {{40, -30, 96}, {-4, -34, 98}, {-48, -26, 86}};
        private float delta, blur, beat;
        float full;

        Mosquito(ModelPart root) {
            super(RenderLayer::getEntityTranslucent);
            this.body = root.getChild("body");
            this.head = this.body.getChild("head");
            this.sting = this.head.getChild("sting");
            this.feelers[0] = this.head.getChild("feeler_l");
            this.feelers[1] = this.head.getChild("feeler_r");
            this.belly[0] = this.body.getChild("belly_a");
            this.belly[1] = this.belly[0].getChild("belly_b");
            this.belly[2] = this.belly[1].getChild("belly_c");
            this.wingL = this.body.getChild("wing_l");
            this.wingR = this.body.getChild("wing_r");
            for (int i = 0; i < 6; i++) {
                String side = i % 2 == 0 ? "_l" : "_r";
                this.thigh[i] = this.body.getChild("leg" + i / 2 + side);
                this.shin[i] = this.thigh[i].getChild("shin" + i / 2 + side);
                this.foot[i] = this.shin[i].getChild("foot" + i / 2 + side);
            }
        }

        @Override
        public void animateModel(MosquitoEntity e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        @Override
        public void setAngles(MosquitoEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            float sits = MathHelper.lerp(this.delta, e.legsBefore, e.legs), roll = MathHelper.lerp(this.delta, e.rollBefore, e.roll);
            boolean asleep = com.windykindy49.dreamrift.core.Slumber.sleeps(e), dead = e.deathTime > 0;
            this.full = MathHelper.lerp(this.delta, e.fullBefore, e.full);
            double dx = e.getX() - e.prevX, dz = e.getZ() - e.prevZ;
            float pace = (float)Math.min(1.0, Math.sqrt(dx * dx + dz * dz) * 6.0), up = (float)MathHelper.clamp((e.getY() - e.prevY) * 4.0, -0.6, 0.6);
            // it flies with its head down and its legs hanging, and never quite the same way twice
            this.body.pitch = MathHelper.lerp(sits, 0.10F + pace * 0.30F - up * 0.4F, 0.34F) + MathHelper.sin(t * 0.9F) * 0.02F * (1.0F - sits);
            this.body.roll = roll * DEG * (1.0F - sits) + MathHelper.sin(t * 0.23F) * 0.05F * (1.0F - sits);
            this.body.pivotY = 13.0F + MathHelper.sin(t * 0.31F) * 0.5F * (1.0F - sits);
            this.head.pitch = MathHelper.lerp(sits, 0.35F, 0.42F) + MathHelper.sin(t * 0.17F) * 0.05F;
            this.head.yaw = MathHelper.sin(t * 0.11F) * 0.12F * (1.0F - sits);
            // drinking, it pumps
            this.sting.pitch = 30.0F * DEG + sits * (0.25F + MathHelper.sin(t * 0.55F) * 0.05F);
            this.feelers[0].pitch = this.feelers[1].pitch = -30.0F * DEG + MathHelper.sin(t * 0.7F) * 0.10F;
            this.feelers[0].yaw = -26.0F * DEG - MathHelper.sin(t * 0.5F + 1.0F) * 0.08F;
            this.feelers[1].yaw = 26.0F * DEG + MathHelper.sin(t * 0.5F) * 0.08F;
            float fat = 1.0F + this.full * 0.95F, swell = sits * MathHelper.sin(t * 0.55F) * 0.05F * (0.4F + this.full);
            for (int i = 0; i < 3; i++) {
                float k = i == 0 ? 0.45F : 1.0F;
                this.belly[i].xScale = this.belly[i].yScale = i == 0 ? 1.0F + (fat - 1.0F) * k + swell : 1.0F;
                this.belly[i].pitch = (i == 0 ? MathHelper.lerp(sits, -30.0F, 16.0F) - this.full * 14.0F * (1.0F - sits) : MathHelper.lerp(sits, -9.0F, -4.0F)) * DEG + MathHelper.sin(t * 0.2F + i) * 0.03F;
            }
            for (int i = 0; i < 6; i++) {
                int k = i / 2;
                float s = i % 2 == 0 ? 1.0F : -1.0F, sway = (MathHelper.sin(t * 0.19F + i * 1.3F) * 5.0F + pace * (k == 0 ? -6.0F : 14.0F)) * (1.0F - sits);
                float curl = dead ? 1.0F : asleep ? 0.75F : 0.0F;
                float yaw = MathHelper.lerp(sits, AIR[k][0], SITS[k][0]), a = MathHelper.lerp(sits, AIR[k][1], SITS[k][1]) + sway * 0.4F, b = MathHelper.lerp(sits, AIR[k][2], SITS[k][2]) + sway;
                this.thigh[i].yaw = yaw * s * DEG;
                this.thigh[i].roll = MathHelper.lerp(curl, a, 48.0F) * s * DEG;
                this.shin[i].roll = MathHelper.lerp(curl, b, 128.0F) * s * DEG;
                this.foot[i].roll = MathHelper.lerp(curl, 14.0F + 16.0F * sits, 60.0F) * s * DEG;
            }
            this.blur = dead || asleep ? 0.0F : 1.0F - sits;
            this.beat = t;
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
            this.wingL.visible = this.wingR.visible = false;
            this.body.render(matrices, vertices, light, overlay, r, g, b, a);
            this.wingL.visible = this.wingR.visible = true;
            matrices.push();
            this.body.rotate(matrices);
            if (this.blur < 0.5F) {
                // laid together over its back
                this.wings(matrices, vertices, light, overlay, 62.0F, 5.0F, r, g, b, a * 0.95F);
            } else {
                // nobody has ever seen them stand still: they are everywhere between up and down at once
                for (int i = 0; i < 4; i++) {
                    float at = MathHelper.sin(this.beat * 2.7F + i * 1.9F) * 7.0F;
                    this.wings(matrices, vertices, light, overlay, 8.0F + i * 3.0F, new float[]{-34.0F, -8.0F, 18.0F, 42.0F}[i] + at, r, g, b, a * new float[]{0.62F, 0.34F, 0.30F, 0.55F}[i]);
                }
            }
            matrices.pop();
        }

        private void wings(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float back, float up, float r, float g, float b, float a) {
            this.wingL.yaw = -back * DEG;
            this.wingR.yaw = back * DEG;
            this.wingL.roll = -up * DEG;
            this.wingR.roll = up * DEG;
            this.wingL.render(matrices, vertices, light, overlay, r, g, b, a);
            this.wingR.render(matrices, vertices, light, overlay, r, g, b, a);
        }

        /** Only the belly, for the light that shines through it. */
        void belly(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float shine) {
            matrices.push();
            this.body.rotate(matrices);
            this.belly[0].render(matrices, vertices, light, overlay, shine, shine, shine, 1.0F);
            matrices.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ the drop

    static final class Drop extends EntityModel<DropEntity> {
        private final ModelPart body, neck, throat, tip, room, eyeL, eyeR;
        private float delta;

        Drop(ModelPart root) {
            super(RenderLayer::getEntityTranslucent);
            this.body = root.getChild("body");
            this.neck = this.body.getChild("neck");
            this.throat = this.neck.getChild("throat");
            this.tip = this.throat.getChild("tip");
            this.room = this.body.getChild("room");
            this.eyeL = this.body.getChild("eye_l");
            this.eyeR = this.body.getChild("eye_r");
        }

        @Override
        public void animateModel(DropEntity e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        @Override
        public void setAngles(DropEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            float drawn = MathHelper.lerp(this.delta, e.drawnBefore, e.drawn), sunk = MathHelper.lerp(this.delta, e.sunkBefore, e.sunk), up = (float)(e.getY() - e.prevY);
            boolean asleep = com.windykindy49.dreamrift.core.Slumber.sleeps(e);
            // it trembles all over, and most of all just before it leaps
            float shiver = MathHelper.sin(t * 1.9F) * 0.018F + MathHelper.sin(t * 0.7F + e.getId()) * 0.02F, tall = Math.max(0.42F, 1.0F + drawn * 0.52F + shiver), wide = 1.0F / MathHelper.sqrt(tall);
            this.body.yScale = tall * (1.0F - sunk * 0.25F);
            this.body.xScale = wide * (1.0F - sunk * 0.1F);
            this.body.zScale = wide * (1.0F + MathHelper.sin(t * 1.9F + 1.6F) * 0.018F);
            float thin = MathHelper.clamp(drawn, 0.0F, 1.0F);
            this.neck.xScale = this.neck.zScale = 1.0F - thin * 0.12F;
            this.neck.yScale = 1.0F + thin * 0.35F;
            this.throat.xScale = this.throat.zScale = 1.0F - thin * 0.14F;
            this.throat.yScale = 1.0F + thin * 0.5F + Math.min(0.0F, drawn) * 0.4F;
            // the tip comes after: up it hangs back, down it stands on end
            this.tip.yScale = 1.0F + thin * 0.4F;
            this.tip.pitch = MathHelper.clamp(up * 1.4F, -0.5F, 0.5F) + MathHelper.sin(t * 0.21F) * 0.09F;
            this.tip.roll = 0.12F + MathHelper.sin(t * 0.17F + 2.0F) * 0.12F;
            // the room in it hangs straight, whatever it does
            this.room.yaw = MathHelper.sin(t * 0.05F + e.getId()) * 0.35F;
            this.room.yScale = 1.0F / MathHelper.lerp(0.6F, 1.0F, tall);
            float phase = (t * 0.021F + e.getId() * 0.31F) % 1.0F, open = asleep ? 0.12F : phase > 0.95F ? 0.15F : 1.0F;
            this.eyeL.yScale = this.eyeR.yScale = open * (1.0F + thin * 0.2F);
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
            this.body.render(matrices, vertices, light, overlay, r, g, b, a);
        }
    }

    // ------------------------------------------------------------------------------------------------ the Sleepless

    /** As everywhere, but that by a bed it bends down, puts a hand to its mouth, and whispers. */
    static final class Watcher extends SleeplessModel {
        private final ModelPart body, skirt, head, rightArm, leftArm, rightFore, leftFore, rightHand, leftHand, rightStrands, leftStrands, rightLeg, leftLeg;
        private float delta, shade = 1.0F;

        Watcher(ModelPart root) {
            super(root);
            this.body = root.getChild("body");
            this.skirt = this.body.getChild("skirt");
            this.head = this.body.getChild("head");
            this.rightArm = this.body.getChild("right_arm");
            this.leftArm = this.body.getChild("left_arm");
            this.rightFore = this.rightArm.getChild("fore");
            this.leftFore = this.leftArm.getChild("fore");
            this.rightHand = this.rightFore.getChild("hand");
            this.leftHand = this.leftFore.getChild("hand");
            this.rightStrands = this.rightArm.getChild("strands");
            this.leftStrands = this.leftArm.getChild("strands");
            this.rightLeg = root.getChild("right_leg");
            this.leftLeg = root.getChild("left_leg");
        }

        @Override
        public void animateModel(SleeplessEntity e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        private static void to(ModelPart p, float by, float pitch, float yaw, float roll) {
            p.pitch = MathHelper.lerp(by, p.pitch, pitch);
            p.yaw = MathHelper.lerp(by, p.yaw, yaw);
            p.roll = MathHelper.lerp(by, p.roll, roll);
        }

        @Override
        public void setAngles(SleeplessEntity entity, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            super.setAngles(entity, limbAngle, limbDistance, t, headYaw, headPitch);
            if (!(entity instanceof WatcherEntity e)) {
                return;
            }
            float bent = MathHelper.lerp(this.delta, e.bentBefore, e.bent), sunk = MathHelper.lerp(this.delta, e.sunkBefore, e.sunk);
            this.shade = 1.0F - sunk * 0.72F;
            if (bent > 0.001F) {
                // word after word: the head nods to them, and now and then it draws breath
                float word = MathHelper.sin(t * 0.52F) * 0.6F + MathHelper.sin(t * 1.13F + 0.7F) * 0.4F, air = Math.max(0.0F, MathHelper.sin(t * 0.108F));
                float lean = 0.96F + word * 0.035F - air * 0.10F;
                to(this.body, bent, lean, 0.0F, MathHelper.sin(t * 0.06F) * 0.04F);
                to(this.head, bent, -lean + 0.46F + word * 0.05F, 0.10F, 0.24F + MathHelper.sin(t * 0.07F) * 0.05F);
                to(this.skirt, bent, -lean + 0.04F, 0.0F, 0.0F);
                // one hand at its mouth, the other on the edge of the bed
                to(this.rightArm, bent, -1.55F - lean * 0.35F, -0.62F, 0.10F);
                to(this.rightFore, bent, -1.42F + word * 0.05F, 0.0F, 0.0F);
                to(this.rightHand, bent, 0.35F, 0.0F, -0.2F);
                to(this.leftArm, bent, -1.05F - lean * 0.2F, 0.18F, -0.16F);
                to(this.leftFore, bent, -0.28F, 0.0F, 0.0F);
                to(this.leftHand, bent, 0.55F, 0.0F, 0.0F);
                to(this.rightLeg, bent, 0.10F, 0.0F, 0.04F);
                to(this.leftLeg, bent, -0.16F, 0.0F, -0.04F);
                this.rightStrands.pitch = -this.rightArm.pitch - this.body.pitch + 0.10F + word * 0.05F;
                this.leftStrands.pitch = -this.leftArm.pitch - this.body.pitch + 0.10F;
            }
            if (sunk > 0.001F) {
                // hands first, and its face turned aside
                this.rightArm.pitch = MathHelper.lerp(sunk, this.rightArm.pitch, -1.62F);
                this.leftArm.pitch = MathHelper.lerp(sunk, this.leftArm.pitch, -1.48F);
                this.rightFore.pitch = this.leftFore.pitch = MathHelper.lerp(sunk, this.leftFore.pitch, -0.10F);
                this.head.yaw = MathHelper.lerp(sunk, this.head.yaw, 0.9F);
            }
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
            super.render(matrices, vertices, light, overlay, r * this.shade, g * this.shade, b * this.shade, a);
        }
    }

    // ------------------------------------------------------------------------------------------------ the creak

    private static void rest(ModelPart root) {
        root.traverse().forEach(ModelPart::resetTransform);
    }

    /** Somebody made of floorboards. As it shows itself the boards come together to a man, and as it goes they are boards again. */
    static final class Creak extends EntityModel<CreakEntity> {
        private final ModelPart root, hips, body, head;
        private final ModelPart[] boards = new ModelPart[3], arm = new ModelPart[2], fore = new ModelPart[2], leg = new ModelPart[2], shin = new ModelPart[2], foot = new ModelPart[2];
        private float delta;
        float seen;

        Creak(ModelPart root) {
            super(RenderLayer::getEntityTranslucent);
            this.root = root;
            this.hips = root.getChild("hips");
            this.body = this.hips.getChild("body");
            this.head = this.body.getChild("head");
            for (int k = 0; k < 3; k++) {
                this.boards[k] = this.body.getChild("board" + k);
            }
            for (int k = 0; k < 2; k++) {
                String side = k == 0 ? "_l" : "_r";
                this.arm[k] = this.body.getChild("arm" + side);
                this.fore[k] = this.arm[k].getChild("fore" + side);
                this.leg[k] = this.hips.getChild("leg" + side);
                this.shin[k] = this.leg[k].getChild("shin" + side);
                this.foot[k] = this.shin[k].getChild("foot" + side);
            }
        }

        @Override
        public void animateModel(CreakEntity e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        @Override
        public void setAngles(CreakEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            rest(this.root);
            this.seen = MathHelper.clamp(MathHelper.lerp(this.delta, e.shownBefore, e.shown), 0.0F, 1.0F);
            float fall = MathHelper.clamp((e.deathTime + (e.deathTime > 0 ? this.delta : 0.0F)) / 11.0F, 0.0F, 1.0F), apart = (1.0F - this.seen) * (1.0F - this.seen), a = limbAngle * 0.78F, w = Math.min(1.0F, limbDistance * 1.6F);
            // it walks as a ladder would: from one stiff leg to the other, and all of it goes along
            float step = MathHelper.sin(a), rattle = e.hurtTime > 0 ? MathHelper.sin(t * 2.6F) * 0.09F * e.hurtTime / 10.0F : 0.0F;
            this.hips.roll = step * 0.09F * w + MathHelper.sin(t * 0.07F) * 0.025F;
            this.hips.pivotY += Math.abs(step) * -0.7F * w + apart * 9.0F;
            this.body.pitch += 0.05F + rattle;
            this.body.roll = -this.hips.roll * 1.5F;
            this.head.yaw = headYaw * DEG * 0.6F + MathHelper.sin(t * 0.09F) * 0.10F;
            this.head.pitch += headPitch * DEG * 0.6F + rattle;
            this.head.roll += MathHelper.sin(a + 0.6F) * 0.08F * w;
            for (int k = 0; k < 2; k++) {
                float s = k == 0 ? 1.0F : -1.0F, swing = MathHelper.sin(a + (k == 0 ? 0.0F : MathHelper.PI));
                this.leg[k].pitch += swing * 0.62F * w;
                this.shin[k].pitch += Math.max(0.0F, -swing) * 0.45F * w;
                this.foot[k].pitch += Math.max(0.0F, swing) * -0.35F * w;
                this.arm[k].pitch += -swing * 0.42F * w + rattle * 2.0F * s;
                this.arm[k].roll += -s * (0.03F + MathHelper.sin(t * 0.08F + k) * 0.03F);
                this.fore[k].pitch += -Math.max(0.0F, -swing) * 0.3F * w;
            }
            for (int k = 0; k < 3; k++) {
                this.boards[k].pivotY += MathHelper.sin(a * 2.0F + k * 2.1F) * 0.25F * w;
                this.boards[k].roll += (k - 1) * rattle + MathHelper.sin(a + k) * 0.02F * w;
            }
            float loose = Math.max(apart, fall);
            if (loose > 0.002F) {
                float down = fall * fall;
                this.hips.pivotY += down * 11.0F;
                this.body.pitch += down * 1.35F;
                this.head.pitch += down * 0.5F;
                this.head.pivotZ -= loose * 3.0F;
                this.head.roll += loose * 0.9F;
                for (int k = 0; k < 3; k++) {
                    this.boards[k].pivotX += (k - 1) * loose * 5.0F;
                    this.boards[k].roll += (k - 1) * loose * 0.55F;
                    this.boards[k].pivotZ += (k == 1 ? 1.6F : -1.2F) * loose;
                }
                for (int k = 0; k < 2; k++) {
                    float s = k == 0 ? 1.0F : -1.0F;
                    this.arm[k].roll -= s * loose * 1.1F;
                    this.fore[k].roll -= s * loose * 0.4F;
                    this.leg[k].roll -= s * down * 1.25F;
                    this.shin[k].roll -= s * down * 0.2F;
                }
            }
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
            this.root.render(matrices, vertices, light, overlay, r, g, b, a * this.seen);
        }
    }

    // ------------------------------------------------------------------------------------------------ the alarm clock

    static final class Alarm extends EntityModel<AlarmEntity> {
        private final ModelPart root, body, hour, minute, hammer, key;
        private final ModelPart[] bell = new ModelPart[2], leg = new ModelPart[2];
        private float delta;

        Alarm(ModelPart root) {
            super(RenderLayer::getEntityCutoutNoCull);
            this.root = root;
            this.body = root.getChild("body");
            this.hour = this.body.getChild("hour");
            this.minute = this.body.getChild("minute");
            this.hammer = this.body.getChild("hammer");
            this.key = this.body.getChild("key");
            this.bell[0] = this.body.getChild("bell_l");
            this.bell[1] = this.body.getChild("bell_r");
            this.leg[0] = root.getChild("leg_l");
            this.leg[1] = root.getChild("leg_r");
        }

        @Override
        public void animateModel(AlarmEntity e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        @Override
        public void setAngles(AlarmEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            rest(this.root);
            float over = MathHelper.lerp(this.delta, e.overBefore, e.over), rings = MathHelper.lerp(this.delta, e.ringsBefore, e.rings), w = Math.min(1.0F, limbDistance * 1.3F) * (1.0F - over) * (1.0F - rings);
            float a = limbAngle * 1.35F, kick = over * (1.0F - rings);
            // it runs with its whole body, and wags from side to side as it runs
            this.body.roll = MathHelper.sin(a) * 0.20F * w + rings * MathHelper.sin(t * 5.3F) * 0.16F + kick * MathHelper.sin(t * 0.8F) * 0.07F;
            this.body.pitch = 0.20F * w;
            this.body.pivotY += -Math.abs(MathHelper.cos(a)) * 1.3F * w + rings * MathHelper.sin(t * 4.1F) * 0.4F;
            this.body.pivotX += rings * MathHelper.sin(t * 6.7F) * 0.35F;
            for (int k = 0; k < 2; k++) {
                float s = k == 0 ? 1.0F : -1.0F, swing = MathHelper.sin(a + (k == 0 ? 0.0F : MathHelper.PI));
                this.leg[k].pitch = swing * 1.15F * w + kick * MathHelper.sin(t * 0.95F + k * MathHelper.PI) * 0.95F;
                this.leg[k].pivotY += -Math.max(0.0F, MathHelper.cos(a + (k == 0 ? 0.0F : MathHelper.PI))) * 1.2F * w;
                this.leg[k].roll = rings * s * -0.28F;
                this.bell[k].roll += rings * MathHelper.sin(t * 5.9F + k * 2.0F) * 0.16F + w * swing * 0.05F;
                this.bell[k].pivotY += rings * MathHelper.sin(t * 4.7F + k) * 0.35F;
            }
            this.hammer.roll = rings * (MathHelper.sin(t * 3.9F) > 0.0F ? 0.62F : -0.62F) + w * MathHelper.sin(a * 2.0F) * 0.08F;
            // it is five, or a hair before; and while it rings its hands run away with it
            this.hour.roll = 150.0F * DEG + rings * t * 0.05F;
            this.minute.roll = (356.0F + MathHelper.clamp(e.age * 0.02F, 0.0F, 3.0F)) * DEG + rings * t * 0.9F;
            this.key.roll = -(rings > 0.02F ? t * 0.85F : t * 0.045F);
            if (over > 0.001F) {
                this.root.pitch = -over * 1.5708F;
                this.root.pivotY = over * 21.0F;
                this.root.pivotZ = over * 17.0F;
                this.root.roll = kick * MathHelper.sin(t * 0.8F + 1.0F) * 0.05F;
            }
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
            this.root.render(matrices, vertices, light, overlay, r, g, b, a);
        }
    }

    // ------------------------------------------------------------------------------------------------ the shadow, sitting

    /** On somebody's chest it is a weight, and has a shape: it squats there with its knees drawn up, bent over whoever lies under it. */
    static final class Shadow extends EntityModel<ShadowEntity> {
        private final ModelPart root, body, back, head;
        private final ModelPart[] arm = new ModelPart[2], hand = new ModelPart[2], knee = new ModelPart[2];
        private float delta, thick;

        Shadow(ModelPart root) {
            super(RenderLayer::getEntityTranslucent);
            this.root = root;
            this.body = root.getChild("body");
            this.back = this.body.getChild("back");
            this.head = this.back.getChild("head");
            for (int k = 0; k < 2; k++) {
                String side = k == 0 ? "_l" : "_r";
                this.arm[k] = this.back.getChild("arm" + side);
                this.hand[k] = this.arm[k].getChild("hand" + side);
                this.knee[k] = this.body.getChild("knee" + side);
            }
        }

        @Override
        public void animateModel(ShadowEntity e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        @Override
        public void setAngles(ShadowEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            rest(this.root);
            float sits = MathHelper.lerp(this.delta, e.sitsBefore, e.sits), lit = MathHelper.lerp(this.delta, e.litBefore, e.lit), air = MathHelper.sin(t * 0.101F);
            this.thick = Math.min(1.0F, sits * 1.3F) * (1.0F - lit * 0.45F);
            // it grows up out of the blanket, and is the heavier the longer it sits there
            this.body.yScale = Math.max(0.03F, sits) * (1.0F + air * 0.03F) * (1.0F - lit * 0.25F);
            this.body.xScale = this.body.zScale = 1.0F + (1.0F - sits) * 0.35F - lit * 0.18F;
            this.back.pitch += air * 0.05F + lit * 0.35F;
            this.head.pitch += air * -0.07F + lit * 0.5F;
            this.head.yaw = MathHelper.sin(t * 0.043F) * 0.34F;
            this.head.roll = MathHelper.sin(t * 0.031F + 1.0F) * 0.22F;
            for (int k = 0; k < 2; k++) {
                float s = k == 0 ? 1.0F : -1.0F;
                this.arm[k].pitch += air * -0.05F - lit * 1.1F;
                this.arm[k].roll += s * lit * 0.35F;
                this.hand[k].pitch += MathHelper.sin(t * 0.17F + k * 1.7F) * 0.10F;
                this.knee[k].yaw += s * air * -0.03F;
            }
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
            this.root.render(matrices, vertices, light, overlay, r, g, b, a * this.thick);
        }
    }

    // ------------------------------------------------------------------------------------------------ the draught

    /** The wind as it is drawn in the corners of old charts. */
    static final class Draught extends EntityModel<DraughtEntity> {
        private final ModelPart root, head, brow, lips, crest;
        private final ModelPart[] cheek = new ModelPart[2], lock = new ModelPart[2], tail = new ModelPart[3];
        private float delta, thin = 1.0F;

        Draught(ModelPart root) {
            super(RenderLayer::getEntityTranslucent);
            this.root = root;
            this.head = root.getChild("head");
            this.brow = this.head.getChild("brow");
            this.lips = this.head.getChild("lips");
            this.crest = this.head.getChild("crest");
            for (int k = 0; k < 3; k++) {
                this.tail[k] = this.head.getChild("tail" + k);
            }
            for (int k = 0; k < 2; k++) {
                this.cheek[k] = this.head.getChild(k == 0 ? "cheek_l" : "cheek_r");
                this.lock[k] = this.head.getChild(k == 0 ? "lock_l" : "lock_r");
            }
        }

        @Override
        public void animateModel(DraughtEntity e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        @Override
        public void setAngles(DraughtEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            rest(this.root);
            float blows = MathHelper.lerp(this.delta, e.cheeksBefore, e.cheeks), turns = MathHelper.lerp(this.delta, e.turnsBefore, e.turns), gone = e.deathTime > 0 ? MathHelper.clamp((e.deathTime + this.delta) / 6.0F, 0.0F, 1.0F) : 0.0F;
            double dx = e.getX() - e.prevX, dz = e.getZ() - e.prevZ;
            float pace = (float)Math.min(1.0, Math.sqrt(dx * dx + dz * dz) * 5.0);
            this.thin = (0.80F + MathHelper.sin(t * 0.13F) * 0.10F) * (1.0F - gone);
            this.head.pivotY += MathHelper.sin(turns * 0.8F) * 0.8F;
            this.head.pitch = 0.10F + pace * 0.18F - blows * 0.12F;
            this.head.roll = MathHelper.sin(turns * 0.55F) * 0.12F;
            // between two puffs it only fills its cheeks a little; when it blows they are round as apples, and its mouth is a small hole
            float air = 0.10F + 0.08F * MathHelper.sin(t * 0.16F), full = MathHelper.lerp(blows, air, 0.62F + MathHelper.sin(t * 2.2F) * 0.05F);
            for (ModelPart c : this.cheek) {
                c.xScale = c.yScale = c.zScale = 1.0F + full;
            }
            this.lips.zScale = 1.0F + blows * 0.9F;
            this.lips.xScale = this.lips.yScale = 1.0F - blows * 0.22F + (1.0F - blows) * MathHelper.sin(t * 0.11F) * 0.10F;
            this.brow.pivotY += blows * 0.7F;
            this.brow.pitch = blows * 0.14F;
            for (int k = 0; k < 2; k++) {
                float s = k == 0 ? 1.0F : -1.0F;
                this.lock[k].yaw += -s * (0.35F * pace + 0.25F * blows) + s * MathHelper.sin(t * 0.33F + k) * 0.14F;
                this.lock[k].roll = MathHelper.sin(t * 0.27F + k * 2.0F) * 0.10F;
            }
            this.crest.pitch += -0.45F * pace - 0.3F * blows + MathHelper.sin(t * 0.41F) * 0.09F;
            for (int k = 0; k < 3; k++) {
                this.tail[k].yaw += MathHelper.sin(t * 0.29F + k * 2.1F) * 0.22F;
                this.tail[k].pitch += MathHelper.sin(t * 0.23F + k * 1.3F) * 0.12F;
                this.tail[k].zScale = 0.55F + 0.55F * pace + 0.10F * MathHelper.sin(t * 0.37F + k);
            }
            if (gone > 0.0F) {
                this.head.xScale = this.head.yScale = 1.0F + gone * 0.8F;
                this.head.zScale = 1.0F - gone * 0.7F;
            }
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
            this.root.render(matrices, vertices, light, overlay, r, g, b, a * this.thin);
        }
    }

    // ------------------------------------------------------------------------------------------------ the thought

    /** A tangle: it is drawn anew eight times a second, and never twice alike. */
    static final class Thought {
        private final ModelPart root, heart, cage;
        private final ModelPart[] loop = new ModelPart[3];

        Thought(ModelPart root) {
            this.root = root;
            this.heart = root.getChild("heart");
            this.cage = root.getChild("cage");
            for (int k = 0; k < 3; k++) {
                this.loop[k] = root.getChild("loop" + k);
            }
        }

        private static float odd(int a, int b) {
            int h = a * 374761393 + b * 668265263;
            h = (h ^ h >>> 13) * 1274126177;
            return ((h ^ h >>> 16) & 1023) / 511.5F - 1.0F;
        }

        void render(MatrixStack matrices, VertexConsumer vertices, int light, float t, int id, float swell) {
            rest(this.root);
            int now = (int)(t / 2.6F) + id * 31;
            this.heart.pitch += odd(now, 1) * 0.12F;
            this.heart.yaw += odd(now, 2) * 0.12F;
            this.cage.pitch += odd(now, 3) * 0.24F;
            this.cage.roll += odd(now, 4) * 0.24F;
            for (int k = 0; k < 3; k++) {
                this.loop[k].pitch += odd(now, 5 + k) * 0.30F;
                this.loop[k].yaw += odd(now, 8 + k) * 0.30F;
                this.loop[k].roll += odd(now, 11 + k) * 0.30F + k * 0.6F;
                this.loop[k].xScale = this.loop[k].yScale = 1.0F + odd(now, 14 + k) * 0.05F + swell * 0.10F;
            }
            this.root.render(matrices, vertices, light, net.minecraft.client.render.OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
