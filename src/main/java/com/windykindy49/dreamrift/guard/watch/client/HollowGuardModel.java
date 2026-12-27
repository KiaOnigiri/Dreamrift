package com.windykindy49.dreamrift.guard.watch.client;

import com.windykindy49.dreamrift.guard.watch.HollowGuardEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.EulerAngle;
import net.minecraft.util.math.MathHelper;

/**
 * How the hollow guard holds itself. There is nothing of its own to be drawn: only what it wears and what it has in its hands take their places from here. Since nothing holds the pieces together they are never
 * quite where they would be on somebody: they hang a little apart, the helmet comes after the rest, and a blow sends them all ways for a moment. At its post it stands as the stand did, to a hair.
 */
public class HollowGuardModel extends BipedEntityModel<HollowGuardEntity> {
    private static final float RAD = MathHelper.RADIANS_PER_DEGREE;
    private float delta;

    public HollowGuardModel(ModelPart root) {
        super(root);
    }

    @Override
    public void animateModel(HollowGuardEntity g, float limb, float far, float delta) {
        this.delta = delta;
        super.animateModel(g, limb, far, delta);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        // nobody
    }

    static float smooth(float t) {
        t = MathHelper.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** From nothing up to one and back to nothing, between two times. */
    static float hump(float t, float from, float to) {
        return t <= from || t >= to ? 0.0F : MathHelper.sin((t - from) / (to - from) * MathHelper.PI);
    }

    @Override
    public void setAngles(HollowGuardEntity g, float limb, float far, float age, float yaw, float pitch) {
        super.setAngles(g, limb, far, age, yaw, pitch);
        for (ModelPart p : new ModelPart[]{this.head, this.body, this.rightLeg, this.leftLeg}) {
            p.pivotX = p == this.rightLeg ? -1.9F : p == this.leftLeg ? 1.9F : 0.0F;
            p.pivotZ = 0.0F;
        }
        this.head.roll = this.body.roll = 0.0F;
        int s = g.state();
        float t = g.shown(this.delta), rest = smooth(g.rest(this.delta));
        // how far it has come to itself: at first, and at the last, the pieces lie where the wood holds them
        float up = s == HollowGuardEntity.RISES ? smooth((t - 9.0F) / 12.0F) : s == HollowGuardEntity.SINKS ? 1.0F - smooth(t / 15.0F) : 1.0F;
        float worn = MathHelper.clamp(1.0F - g.getHealth() / g.getMaxHealth(), 0.0F, 1.0F);
        this.stand(g, rest, yaw, pitch);

        float w = age * 0.09F + g.getId() * 1.7F, loose = up * (0.45F + 0.85F * worn);
        float step = Math.abs(MathHelper.cos(limb * 0.6662F)) * far, late = Math.abs(MathHelper.cos(limb * 0.6662F - 0.7F)) * far;
        this.head.pivotY += -up * (0.42F + 0.22F * MathHelper.sin(w)) - late * 0.9F;
        this.head.pivotX += loose * 0.22F * MathHelper.sin(w * 0.63F + 1.0F);
        this.head.roll += loose * 0.05F * MathHelper.sin(w * 0.71F) + up * worn * worn * 0.16F;
        this.body.pivotY -= up * 0.12F * MathHelper.sin(w - 0.9F) + step * 0.55F;
        this.rightArm.pivotX -= up * 0.18F + loose * 0.22F * (1.0F + MathHelper.sin(w * 0.83F + 2.0F));
        this.leftArm.pivotX += up * 0.18F + loose * 0.22F * (1.0F + MathHelper.sin(w * 0.77F + 4.0F));
        this.rightArm.pivotY -= loose * 0.24F * MathHelper.sin(w * 0.9F + 0.6F) + step * 0.7F;
        this.leftArm.pivotY -= loose * 0.24F * MathHelper.sin(w * 0.9F + 3.4F) + step * 0.7F;
        this.rightLeg.pivotX -= up * 0.08F;
        this.leftLeg.pivotX += up * 0.08F;

        if (s == HollowGuardEntity.RISES) {
            this.rattle(age, 0.42F * hump(t, 6.0F, 24.0F));
            // it stretches, as whoever has stood long would, and looks to one side and to the other
            float b = hump(t, 18.0F, 40.0F), look = hump(t, 30.0F, 45.0F);
            this.head.pitch -= 0.42F * b;
            this.head.yaw += 0.55F * MathHelper.sin((t - 30.0F) / 7.0F * MathHelper.PI) * look;
            this.head.pivotY -= 1.1F * b;
            this.body.pivotY -= 0.7F * b;
            this.body.pitch -= 0.05F * b;
            this.rightArm.pivotY -= 0.9F * b;
            this.leftArm.pivotY -= 0.9F * b;
            this.rightArm.roll += 0.62F * b;
            this.leftArm.roll -= 0.62F * b;
            this.rightArm.pitch += 0.25F * b;
            this.leftArm.pitch += 0.25F * b;
        } else if (s == HollowGuardEntity.SINKS) {
            // and it comes down on its wood with all its weight
            float d = hump(t, 7.0F, 17.0F);
            this.head.pivotY -= 1.0F * d;
            this.body.pivotY -= 0.7F * d;
            this.rightArm.pivotY -= 0.8F * d;
            this.leftArm.pivotY -= 0.8F * d;
            this.head.pitch += 0.28F * hump(t, 2.0F, 16.0F);
            this.rattle(age, 0.36F * hump(t, 15.0F, 24.0F));
        }
        float hurt = MathHelper.clamp((g.hurtTime - this.delta) / 10.0F, 0.0F, 1.0F);
        if (hurt > 0.0F) {
            float e = hurt > 0.78F ? (1.0F - hurt) / 0.22F : hurt / 0.78F, side = (g.age - g.hurtTime & 1) == 0 ? 1.0F : -1.0F;
            e *= e * (3.0F - 2.0F * e);
            this.head.pivotY -= 2.3F * e;
            this.head.roll += 0.34F * e * side;
            this.head.pitch -= 0.20F * e;
            this.body.pivotZ += 0.9F * e;
            this.rightArm.pivotX -= 1.7F * e;
            this.leftArm.pivotX += 1.7F * e;
            this.rightArm.pivotY -= 0.6F * e;
            this.leftArm.pivotY -= 0.6F * e;
            this.rightArm.roll += 0.30F * e;
            this.leftArm.roll -= 0.30F * e;
            this.rightLeg.pivotX -= 0.6F * e;
            this.leftLeg.pivotX += 0.6F * e;
        }
        this.hat.copyTransform(this.head);
    }

    /** Between how it goes about and how the stand stood. */
    private void stand(HollowGuardEntity g, float rest, float yaw, float pitch) {
        if (rest <= 0.0F) {
            return;
        }
        ModelPart[] parts = {this.head, this.body, this.leftArm, this.rightArm, this.leftLeg, this.rightLeg};
        for (int i = 0; i < parts.length; i++) {
            EulerAngle a = g.pose(i);
            ModelPart p = parts[i];
            float x = MathHelper.wrapDegrees(a.getPitch()) * RAD, y = MathHelper.wrapDegrees(a.getYaw()) * RAD, z = MathHelper.wrapDegrees(a.getRoll()) * RAD;
            if (i == 0) {
                x += pitch * RAD;
                y += yaw * RAD;
            }
            p.pitch = MathHelper.lerp(rest, p.pitch, x);
            p.yaw = MathHelper.lerp(rest, p.yaw, y);
            p.roll = MathHelper.lerp(rest, p.roll, z);
        }
        this.head.pivotY = MathHelper.lerp(rest, this.head.pivotY, 1.0F);
        this.leftLeg.pivotY = MathHelper.lerp(rest, this.leftLeg.pivotY, 11.0F);
        this.rightLeg.pivotY = MathHelper.lerp(rest, this.rightLeg.pivotY, 11.0F);
    }

    /** Every piece by itself, out of time with the rest. */
    private void rattle(float age, float by) {
        if (by <= 0.0F) {
            return;
        }
        int i = 0;
        for (ModelPart p : new ModelPart[]{this.head, this.body, this.leftArm, this.rightArm, this.leftLeg, this.rightLeg}) {
            float k = age * (2.3F + 0.31F * i) + i * 2.1F;
            p.pivotX += by * MathHelper.sin(k);
            p.pivotY -= by * Math.abs(MathHelper.sin(k * 0.83F + 1.0F));
            p.roll += by * 0.10F * MathHelper.sin(k * 1.17F + 2.0F);
            i++;
        }
    }
}
