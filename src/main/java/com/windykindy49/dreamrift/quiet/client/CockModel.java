package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.entity.CockerelEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** How the First Cockerel moves. He holds his head as all of his kind do: it stands still while the body goes on under it, and then it is somewhere else. */
final class CockModel extends EntityModel<CockerelEntity> {
    private static final float DEG = 0.017453292F;
    private final ModelPart root, hips, body, head, up, low, sun, comb, tail, cloth;
    private final ModelPart[] neck = new ModelPart[3], wing = new ModelPart[2], hand = new ModelPart[2], thigh = new ModelPart[2], shank = new ModelPart[2], foot = new ModelPart[2], wattle = new ModelPart[2], points = new ModelPart[6];
    private final ModelPart[][] sickles = new ModelPart[7][3], toes = new ModelPart[2][3];
    private float delta;

    CockModel(ModelPart root) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = root;
        this.hips = root.getChild("hips");
        this.body = this.hips.getChild("body");
        this.neck[0] = this.body.getChild("neck_a");
        this.neck[1] = this.neck[0].getChild("neck_b");
        this.neck[2] = this.neck[1].getChild("neck_c");
        this.head = this.neck[2].getChild("head");
        this.up = this.head.getChild("beak_up");
        this.low = this.head.getChild("beak_low");
        this.sun = this.head.getChild("sun");
        this.comb = this.head.getChild("comb");
        this.cloth = this.head.getChild("cloth");
        this.tail = this.body.getChild("tail");
        for (int k = 0; k < 6; k++) {
            this.points[k] = this.comb.getChild("point" + k);
        }
        for (int k = 0; k < 7; k++) {
            this.sickles[k][0] = this.tail.getChild("sickle" + k);
            this.sickles[k][1] = this.sickles[k][0].getChild("sickle" + k + "b");
            this.sickles[k][2] = this.sickles[k][1].getChild("sickle" + k + "c");
        }
        for (int k = 0; k < 2; k++) {
            String side = k == 0 ? "_l" : "_r";
            this.wing[k] = this.body.getChild("wing" + side);
            this.hand[k] = this.wing[k].getChild("hand" + side);
            this.thigh[k] = this.hips.getChild("thigh" + side);
            this.shank[k] = this.thigh[k].getChild("shank" + side);
            this.foot[k] = this.shank[k].getChild("foot" + side);
            this.wattle[k] = this.head.getChild("wattle" + side);
            for (int i = 0; i < 3; i++) {
                this.toes[k][i] = this.foot[k].getChild("toe" + i + side);
            }
        }
    }

    @Override
    public void animateModel(CockerelEntity e, float limbAngle, float limbDistance, float tickDelta) {
        this.delta = tickDelta;
    }

    private float is(CockerelEntity e, int what) {
        return MathHelper.lerp(this.delta, e.poseBefore[what], e.pose[what]);
    }

    @Override
    public void setAngles(CockerelEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
        this.root.traverse().forEach(ModelPart::resetTransform);
        float wings = this.is(e, CockerelEntity.WINGS), neck = this.is(e, CockerelEntity.NECK), beak = this.is(e, CockerelEntity.BEAK), crouch = this.is(e, CockerelEntity.CROUCH), lie = this.is(e, CockerelEntity.LIE),
            chest = this.is(e, CockerelEntity.CHEST), tuck = this.is(e, CockerelEntity.TUCK), beats = MathHelper.lerp(this.delta, e.beatsBefore, e.beats);
        byte state = e.state();
        float s = e.since + this.delta, w = state == CockerelEntity.STANDS ? Math.min(1.0F, limbDistance * 1.5F) : 0.0F, a = limbAngle * 0.42F;
        boolean crows = state == CockerelEntity.CROWS && s < CockerelEntity.CROW - 8;
        float shiver = crows ? MathHelper.sin(t * 5.1F) * 0.035F : state == CockerelEntity.CHOKES ? MathHelper.sin(t * 3.7F) * 0.09F : state == CockerelEntity.BREATHES ? MathHelper.sin(t * 3.3F) * 0.010F * chest : 0.0F;
        // ---- legs, and what they carry
        this.hips.pivotY += crouch * 8.0F - Math.abs(MathHelper.sin(a)) * 1.2F * w;
        this.hips.roll = MathHelper.sin(a) * 0.055F * w + shiver * 0.3F;
        for (int k = 0; k < 2; k++) {
            float side = k == 0 ? 1.0F : -1.0F, swing = MathHelper.sin(a + (k == 0 ? 0.0F : MathHelper.PI)), lift = Math.max(0.0F, MathHelper.cos(a + (k == 0 ? 0.0F : MathHelper.PI)));
            this.thigh[k].pitch += swing * 0.55F * w - crouch * 0.95F - lift * 0.45F * w + tuck * -0.75F;
            this.shank[k].pitch += crouch * 1.70F + lift * 0.95F * w + tuck * 1.55F;
            this.foot[k].pitch += -crouch * 0.75F - swing * 0.35F * w - lift * 0.35F * w + tuck * 0.7F;
            for (int i = 0; i < 3; i++) {
                this.toes[k][i].pitch = (lift * w + tuck) * 0.55F;
                this.toes[k][i].yaw *= 1.0F - 0.6F * Math.max(lift * w, tuck);
            }
            // on his back he runs, and gets nowhere
            if (lie > 0.02F) {
                float kick = MathHelper.sin(t * 0.55F + k * MathHelper.PI);
                this.thigh[k].pitch += lie * (-0.35F + kick * 0.40F);
                this.shank[k].pitch += lie * (0.65F - kick * 0.35F);
                this.thigh[k].roll = lie * side * -0.22F;
            }
        }
        this.body.pitch += -neck * 0.10F - (crows ? 0.24F : 0.0F) - chest * 0.10F + crouch * 0.18F + shiver;
        this.body.xScale = 1.0F + chest * 0.07F;
        // ---- the neck: each length takes its share
        float bob = MathHelper.sin(a * 2.0F) * 0.20F * w, back = Math.max(0.0F, -neck), out = Math.max(0.0F, neck - 1.0F);
        boolean pecks = state == CockerelEntity.PECKS && s > 12.0F && s < 24.0F;
        if (pecks) {
            // straight out and down, all of it
            this.neck[0].pitch = 0.75F + neck * 0.35F;
            this.neck[1].pitch = 0.10F;
            this.neck[2].pitch = 0.05F;
            this.head.pitch = 0.10F;
        } else {
            this.neck[0].pitch += bob - neck * 0.22F + back * -0.75F - (crows ? 0.05F : 0.0F);
            this.neck[1].pitch += -bob * 0.8F - neck * 0.06F + back * 0.55F + out * 0.2F;
            this.neck[2].pitch += -bob * 0.4F + neck * 0.10F + back * 0.65F;
            this.head.pitch += bob * -0.2F + neck * 0.08F - (crows ? 0.62F : 0.0F) - chest * 0.10F + shiver * 1.5F;
        }
        for (int k = 0; k < 3; k++) {
            this.neck[k].yScale = 1.0F + Math.max(0.0F, neck) * 0.07F;
        }
        if (state == CockerelEntity.STANDS || state == CockerelEntity.PERCHES || state == CockerelEntity.BEATEN && s > CockerelEntity.SMALL) {
            // he looks at one with one eye, and then with the other
            int look = (int)(t / 13.0F) * 7919 & 7;
            float to = look < 3 ? 0.75F : look < 6 ? -0.75F : 0.0F, into = Math.min(1.0F, t % 13.0F / 2.2F);
            this.head.yaw = to * into * (1.0F - w * 0.5F);
            this.neck[2].yaw = to * into * 0.25F;
        }
        // ---- his beak, his comb, and what hangs under it
        this.up.pitch = -beak * 0.26F;
        this.low.pitch = beak * 0.72F;
        this.sun.visible = beak > 0.4F && e.shines[5] > 0.25F && !e.stuffed();
        float flap = MathHelper.sin(t * 0.9F) * 0.10F * (w + 0.25F) + shiver * 3.0F;
        this.comb.roll = MathHelper.sin(t * 0.37F) * 0.03F + flap * 0.4F;
        for (int k = 0; k < 6; k++) {
            this.points[k].roll = flap * (0.3F + 0.12F * k) + MathHelper.sin(t * 0.21F + k) * 0.03F;
        }
        for (int k = 0; k < 2; k++) {
            this.wattle[k].pitch = -this.head.pitch - this.neck[2].pitch * 0.5F + flap + (crows ? 0.55F : 0.0F);
            this.wattle[k].roll += (k == 0 ? -1.0F : 1.0F) * Math.abs(flap) * 0.8F;
        }
        // ---- wings
        float beat = MathHelper.sin(beats), after = MathHelper.sin(beats - 0.85F);
        for (int k = 0; k < 2; k++) {
            float side = k == 0 ? 1.0F : -1.0F, open = MathHelper.clamp(wings, 0.0F, 1.0F), shut = 1.0F - open;
            // shut, the arm hangs down his side; open, it goes from high over him to under him
            this.wing[k].roll = side * (84.0F * DEG * shut + open * (lie > 0.4F ? 0.12F + beat * 0.12F : -0.18F - beat * 0.92F));
            this.wing[k].yaw = side * open * (-0.10F + beat * 0.16F);
            this.wing[k].pitch = open * (0.10F - beat * 0.22F);
            this.hand[k].yaw = side * (-97.0F * DEG * shut * shut + open * 0.02F);
            this.hand[k].roll = side * open * (lie > 0.4F ? 0.18F : 0.10F - after * 0.62F);
            this.hand[k].pivotX = side * (13.2F + 1.8F * shut);
        }
        // ---- the tail follows, a length at a time
        float wag = MathHelper.sin(t * 0.14F) * 0.05F, lag = beat * 0.10F * wings;
        this.tail.pitch += neck * 0.14F - crouch * 0.25F + wag + (crows ? 0.25F : 0.0F) - lie * 0.4F;
        this.tail.yaw = MathHelper.sin(a) * 0.14F * w + MathHelper.sin(t * 0.09F) * 0.05F;
        for (int k = 0; k < 7; k++) {
            float own = MathHelper.sin(t * 0.17F + k * 0.9F) * 0.05F + MathHelper.sin(a * 2.0F - 0.6F + k) * 0.05F * w;
            this.sickles[k][0].pitch += own * 0.5F + shiver * 1.4F;
            this.sickles[k][1].pitch += own + lag;
            this.sickles[k][2].pitch += own * 1.7F + lag * 1.5F - tuck * 0.35F;
        }
        // ---- on his back
        if (lie > 0.001F) {
            this.root.pitch = -lie * 1.45F;
            this.root.pivotY = lie * 15.5F;
            this.root.pivotZ = lie * 14.0F;
            this.root.roll = lie * (MathHelper.sin(t * 0.31F) * 0.05F + 0.10F);
            this.neck[0].pitch += lie * 0.55F;
            this.neck[1].yaw = lie * MathHelper.sin(t * 0.10F) * 0.18F;
            this.head.yaw = lie * MathHelper.sin(t * 0.13F + 1.0F) * 0.45F;
            this.tail.pitch += lie * 0.9F;
        }
        // ---- the cloth
        this.cloth.visible = e.cloth() >= 0;
        if (this.cloth.visible) {
            this.head.pitch += 0.35F;
            this.cloth.pitch = MathHelper.sin(t * 0.13F) * 0.02F;
        }
        if (state == CockerelEntity.FALLS) {
            float turn = MathHelper.lerp(this.delta, e.spinsBefore, e.spins);
            this.root.pitch -= turn * 6.2832F;
            this.root.pivotY += (1.0F - Math.abs(turn * 2.0F - 1.0F)) * -4.0F;
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        boolean cloth = this.cloth.visible;
        this.cloth.visible = false;
        this.root.render(matrices, vertices, light, overlay, r, g, b, a);
        this.cloth.visible = cloth;
    }

    /** Only the cloth, in its own colour. */
    void cloth(MatrixStack matrices, VertexConsumer vertices, int light, float[] c) {
        if (!this.cloth.visible) {
            return;
        }
        this.within(matrices, 5, () -> this.cloth.render(matrices, vertices, light, OverlayTexture.DEFAULT_UV, c[0], c[1], c[2], 1.0F));
    }

    /** As if one were in there: 0 the hips, 1 the body, 2 to 4 the neck, 5 the head. */
    void within(MatrixStack matrices, int how, Runnable what) {
        matrices.push();
        this.root.rotate(matrices);
        ModelPart[] way = {this.hips, this.body, this.neck[0], this.neck[1], this.neck[2], this.head};
        for (int k = 0; k <= how; k++) {
            way[k].rotate(matrices);
        }
        what.run();
        matrices.pop();
    }

    /** What shines through him, each length by itself: in the crop and the breast, up the neck, in the head, out of the beak. */
    void shines(MatrixStack matrices, VertexConsumer vertices, float[] how) {
        this.alone(matrices, vertices, 1, this.body, how[0]);
        for (int k = 0; k < 3; k++) {
            this.alone(matrices, vertices, 2 + k, this.neck[k], how[1 + k]);
        }
        if (how[4] > 0.02F) {
            this.alone(matrices, vertices, 5, this.head, how[4]);
        }
        if (how[5] > 0.02F) {
            float c = Math.min(1.0F, how[5]);
            this.within(matrices, 5, () -> {
                this.up.render(matrices, vertices, 15728880, OverlayTexture.DEFAULT_UV, c, c, c, 1.0F);
                this.low.render(matrices, vertices, 15728880, OverlayTexture.DEFAULT_UV, c, c, c, 1.0F);
                if (this.sun.visible) {
                    this.sun.render(matrices, vertices, 15728880, OverlayTexture.DEFAULT_UV, c, c, c, 1.0F);
                }
            });
        }
    }

    private void alone(MatrixStack matrices, VertexConsumer vertices, int how, ModelPart part, float c) {
        if (c <= 0.02F) {
            return;
        }
        float k = Math.min(1.0F, c);
        this.within(matrices, how, () -> part.forEachCuboid(matrices, (entry, path, index, cuboid) -> {
            if (path.isEmpty()) {
                cuboid.renderCuboid(entry, vertices, 15728880, OverlayTexture.DEFAULT_UV, k, k, k, 1.0F);
            }
        }));
    }
}
