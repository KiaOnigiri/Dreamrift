package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.client.model.SleeplessModel;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.quiet.entity.DropEntity;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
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
}
