package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.entity.BearEntity;
import com.windykindy49.dreamrift.bed.entity.BranchEntity;
import com.windykindy49.dreamrift.bed.entity.BrokenEntity;
import com.windykindy49.dreamrift.bed.entity.CaptainEntity;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.entity.SockEntity;
import com.windykindy49.dreamrift.bed.entity.SoldierEntity;
import com.windykindy49.dreamrift.bed.room.Room;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** How those who live in the room are drawn. What gets up in the dark has two looks, and passes from one to the other before one's eyes. */
final class Creatures {
    private Creatures() {
    }

    static float rad(float degrees) {
        return degrees * 0.017453292F;
    }

    /** What all of them have in common: they stand on their feet, are red where they were struck, and fall over when they die. */
    abstract static class Body<T extends LivingEntity> extends EntityRenderer<T> {
        final Look.Form form;
        private final float shadow;

        Body(EntityRendererFactory.Context ctx, String form, float shadow) {
            super(ctx);
            this.form = new Look.Form(ctx.getPart(Look.layer(form)));
            this.shadow = shadow;
        }

        /** How large it is just now, for the round shadow under it. */
        float large(T e) {
            return e instanceof Foe f ? f.size() : 1.0F;
        }

        /** Draws it, standing at nought and looking to where its body is turned. */
        abstract void draw(T e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay);

        @Override
        public void render(T e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - MathHelper.lerpAngleDegrees(delta, e.prevBodyYaw, e.bodyYaw)));
            if (e.deathTime > 0) {
                float f = MathHelper.sqrt(Math.min(1.0F, (e.deathTime + delta - 1.0F) / 20.0F * 1.6F));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f * 90.0F));
            }
            this.draw(e, delta, m, to, light, OverlayTexture.packUv(OverlayTexture.getU(0.0F), OverlayTexture.getV(e.hurtTime > 0 || e.deathTime > 0)));
            m.pop();
            this.shadowRadius = this.shadow * this.large(e);
            super.render(e, yaw, delta, m, to, light);
            if (e instanceof com.windykindy49.dreamrift.bed.entity.Speech.Speaks) {
                Bubble.draw(e, delta, m, to, this.dispatcher, this.getTextRenderer());
            }
        }

        /** How far its head is turned from its body, in degrees. */
        static float head(LivingEntity e, float delta) {
            return MathHelper.clamp(MathHelper.wrapDegrees(MathHelper.lerpAngleDegrees(delta, e.prevHeadYaw, e.headYaw) - MathHelper.lerpAngleDegrees(delta, e.prevBodyYaw, e.bodyYaw)), -75.0F, 75.0F);
        }
    }

    // ------------------------------------------------------------------ dust
    static final class Dust extends Body<DustEntity> {
        private static final Identifier SKIN = Look.skin("dust"), FACE = Look.skin("dust_face"), GLOW = Look.skin("dust_glow");

        Dust(EntityRendererFactory.Context ctx) {
            super(ctx, "dust", 0.35F);
        }

        @Override
        void draw(DustEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float up = MathHelper.lerp(delta, e.upWas, e.up), age = e.age + delta;
            float squash = MathHelper.lerp(delta, e.squashWas, e.squash);
            float s = e.size() * (0.86F + 0.14F * up);
            // it breathes, and is squashed flat where it lands
            float breath = 1.0F + 0.03F * up * MathHelper.sin(age * 0.17F);
            m.scale(s * (1.0F - squash * 0.4F) * breath, s * (1.0F + squash * 0.7F) / breath, s * (1.0F - squash * 0.4F) * breath);
            Look.stand(m);
            Look.Form f = this.form.rest();
            ModelPart l = f.part("body/ear_l"), r = f.part("body/ear_r"), body = f.part("body");
            l.visible = r.visible = up > 0.06F;
            float ear = up * (1.0F + 0.0F);
            l.yScale = r.yScale = Math.max(0.05F, ear);
            float twitch = MathHelper.sin(age * 0.31F + e.getId()) > 0.93F ? 0.5F : 0.0F;
            l.roll += (1.0F - up) * 0.9F + squash * 0.8F + (e.funny() ? 1.1F : 0.0F);
            r.roll -= (1.0F - up) * 0.9F + squash * 0.8F + twitch + (e.funny() ? 1.1F : 0.0F);
            body.yaw = (1.0F - up) * (e.getId() % 7);
            // the fluff before its face parts as it opens its eyes
            ModelPart veil = f.part("body/veil");
            veil.visible = up < 0.6F;
            veil.xScale = 1.0F + up * 0.5F;
            veil.zScale = 1.0F - up * 0.6F;
            f.draw(m, to, SKIN, light, overlay);
            // by day it has no face: that comes to it with the dark
            if (up > 0.02F) {
                f.draw(m, to.getBuffer(RenderLayer.getEntityTranslucent(FACE)), light, overlay, 1.0F, 1.0F, 1.0F, up);
            }
            boolean shuts = age % 90 < 3 || e.funny() && age % 14 < 7;
            if (up > 0.5F && !shuts) {
                f.draw(m, to.getBuffer(RenderLayer.getEyes(GLOW)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, up, up, up, 1.0F);
            }
        }

        @Override
        public Identifier getTexture(DustEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------ the snake of socks
    static final class Sock extends EntityRenderer<SockEntity> {
        private static final Identifier[] SKINS = new Identifier[6];
        private final Look.Form form;

        static {
            for (int i = 0; i < SKINS.length; i++) {
                SKINS[i] = Look.skin("sock_" + i);
            }
        }

        Sock(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.form = new Look.Form(ctx.getPart(Look.layer("sock")));
            this.shadowRadius = 0.5F;
        }

        private void only(String part) {
            this.form.rest();
            for (String p : new String[]{"head", "length", "tail", "pair"}) {
                this.form.part(p).visible = p.equals(part);
            }
        }

        @Override
        public boolean shouldRender(SockEntity e, Frustum frustum, double x, double y, double z) {
            return super.shouldRender(e, frustum, x, y, z) || e.trail[0] != null && e.trail[SockEntity.TRAIL - 1] != null && frustum.isVisible(e.getVisibilityBoundingBox());
        }

        /** Where its body is so far behind its head, seen from where it is drawn. */
        private static Vec3d along(SockEntity e, double back, Vec3d at) {
            double k = back / 0.15;
            int i = Math.min(SockEntity.TRAIL - 2, (int)k);
            if (e.trail[i] == null || e.trail[i + 1] == null) {
                return null;
            }
            return e.trail[i].lerp(e.trail[i + 1], Math.min(1.0, k - i)).subtract(at);
        }

        @Override
        public void render(SockEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            Identifier skin = SKINS[e.pattern()], mate = SKINS[(e.pattern() + 2) % 6], other = SKINS[(e.pattern() + 4) % 6];
            float up = Look.ease(MathHelper.lerp(delta, e.upWas, e.up)), age = e.age + delta, s = e.size();
            int overlay = OverlayTexture.packUv(OverlayTexture.getU(0.0F), OverlayTexture.getV(e.hurtTime > 0 || e.deathTime > 0));
            float face = MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw());
            if (up < 0.98F) {
                // a pair of socks rolled up in one another; as it wakes it comes undone
                m.push();
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - face));
                float k = s * (1.05F - 0.5F * up);
                m.scale(k, k * (e.paired() ? 1.0F + 0.03F * MathHelper.sin(age * 0.08F) : 1.0F), k);
                Look.stand(m);
                this.only("pair");
                this.form.draw(m, to, skin, light, overlay);
                m.pop();
            }
            if (up > 0.02F) {
                Vec3d at = e.getLerpedPos(delta);
                double long_ = 0.62 * s * up;
                int lengths = 8;
                Vec3d before = Vec3d.ZERO;
                for (int i = 0; i <= lengths; i++) {
                    Vec3d here = i == 0 ? Vec3d.ZERO : along(e, long_ * i, at), next = along(e, long_ * (i + 1), at);
                    if (here == null || next == null) {
                        break;
                    }
                    Vec3d way = before.equals(here) ? here.subtract(next) : before.subtract(next);
                    before = here;
                    float turn = i == 0 ? face : (float)(MathHelper.atan2(way.z, way.x) * 57.2957763671875) - 90.0F;
                    float rise = (float)(MathHelper.atan2(way.y, Math.max(0.05, Math.sqrt(way.x * way.x + way.z * way.z))) * 57.2957763671875);
                    m.push();
                    m.translate(here.x, here.y, here.z);
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - turn));
                    m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(i == 0 ? 0.0F : rise));
                    // it is thicker where a sock ends and the next is drawn over it, and a wave of effort runs down it
                    float wave = 1.0F + 0.05F * MathHelper.sin(age * 0.45F - i * 0.9F), thin = 1.0F - i * 0.045F;
                    m.scale(s * thin * wave * up, s * thin * wave * up, s * up);
                    m.translate(0.0F, 0.02F * (i % 2), 0.0F);
                    Look.stand(m);
                    this.only(i == 0 ? "head" : i == lengths ? "tail" : "length");
                    if (i == 0) {
                        ModelPart head = this.form.part("head"), jaw = this.form.part("head/jaw"), tongue = this.form.part("head/jaw/tongue");
                        boolean hunts = e.getTarget() != null || e.handSwinging;
                        jaw.pitch += e.funny() ? 0.9F + 0.15F * MathHelper.sin(age * 0.9F) : 0.10F + 0.16F * Math.max(0.0F, MathHelper.sin(age * 0.12F)) + (hunts ? 0.35F : 0.0F);
                        tongue.yaw = 0.35F * MathHelper.sin(age * 0.8F);
                        tongue.pitch = 0.2F * MathHelper.sin(age * 0.55F + 1.0F);
                        tongue.visible = age % 40 < 16;
                        head.pitch = -0.10F + 0.05F * MathHelper.sin(age * 0.2F);
                        float roll = 0.12F * MathHelper.sin(age * 0.09F);
                        this.form.part("head/eye_l").roll += roll;
                        this.form.part("head/eye_r").roll -= roll;
                    }
                    this.form.draw(m, to, i % 3 == 0 ? skin : i % 3 == 1 ? mate : other, light, overlay);
                    m.pop();
                }
            }
            super.render(e, yaw, delta, m, to, light);
        }

        @Override
        public Identifier getTexture(SockEntity e) {
            return SKINS[e.pattern()];
        }
    }

    // ------------------------------------------------------------------ men of tin
    /** How a man of tin walks: his knees do not bend, and he is a little late with every step, as works are. */
    private static void march(Look.Form f, LivingEntity e, float delta, boolean jerks) {
        float pos = e.limbAnimator.getPos(delta), speed = Math.min(1.0F, e.limbAnimator.getSpeed(delta) * 1.3F);
        float t = pos * 0.62F;
        if (jerks) {
            t = MathHelper.floor(t * 2.6F) / 2.6F;
        } else {
            t = MathHelper.floor(t * 5.0F) / 5.0F;
        }
        float swing = MathHelper.cos(t) * speed;
        f.part("leg_l").pitch = swing * 0.85F;
        f.part("leg_r").pitch = -swing * 0.85F;
        f.part("body").pivotY += Math.abs(swing) * -0.5F;
        f.part("body").yaw = swing * 0.08F;
    }

    static final class Tin extends Body<SoldierEntity> {
        private static final Identifier SKIN = Look.skin("tin_0"), TOY = Look.skin("tinling");
        /** As he is at home: a toy, told in pixels as large as anybody's. */
        private final Look.Form toy;

        Tin(EntityRendererFactory.Context ctx) {
            super(ctx, "tin", 0.4F);
            this.toy = new Look.Form(ctx.getPart(Look.layer("tinling")));
        }

        @Override
        float large(SoldierEntity e) {
            return e.small() ? 0.3F : 1.0F;
        }

        @Override
        void draw(SoldierEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float age = e.age + delta;
            Look.stand(m);
            Look.Form f = (e.small() ? this.toy : this.form).rest();
            march(f, e, delta, false);
            f.part("body/spring").visible = false;
            f.part("body/key").roll = age * (0.05F + 0.35F * Math.min(1.0F, e.limbAnimator.getSpeed(delta)));
            f.part("body/head").yaw = rad(head(e, delta));
            f.part("body/head").pitch = rad(e.getPitch(delta)) * 0.6F;
            float kick = MathHelper.lerp(delta, e.kickWas, e.kick), aim = Look.ease(Math.min(1.0F, kick * 4.0F));
            ModelPart r = f.part("body/arm_r"), l = f.part("body/arm_l"), rifle = f.part("body/arm_r/rifle");
            // the rifle on his shoulder as he walks; before his face as he fires
            float rest = e.holds() ? 1.0F : 0.0F;
            r.pitch = MathHelper.lerp(aim, MathHelper.lerp(rest, -0.75F, -0.35F), -1.45F) + kick * 0.25F;
            r.yaw = MathHelper.lerp(aim, -0.10F, -0.12F);
            l.pitch = MathHelper.lerp(aim, MathHelper.lerp(rest, -0.95F, -0.35F), -1.35F) + kick * 0.2F;
            l.yaw = MathHelper.lerp(aim, 0.55F, 0.5F);
            rifle.pitch = -r.pitch + MathHelper.lerp(aim, MathHelper.lerp(rest, -0.55F, -1.45F), 0.0F) - kick * 0.2F;
            f.draw(m, to, this.getTexture(e), light, overlay);
        }

        @Override
        protected boolean hasLabel(SoldierEntity e) {
            return e.hasCustomName() && super.hasLabel(e);
        }

        @Override
        public Identifier getTexture(SoldierEntity e) {
            return e.small() ? TOY : SKIN;
        }
    }

    static final class Broken extends Body<BrokenEntity> {
        private static final Identifier SKIN = Look.skin("tin_1"), GLOW = Look.skin("tin_glow");

        Broken(EntityRendererFactory.Context ctx) {
            super(ctx, "tin", 0.45F);
        }

        @Override
        void draw(BrokenEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float up = Look.ease(MathHelper.lerp(delta, e.upWas, e.up)), age = e.age + delta, s = e.size();
            m.scale(s, s, s);
            // by light he lies where he was dropped
            m.translate(0.0F, (1.0F - up) * 0.28F, (1.0F - up) * 1.1F);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees((1.0F - up) * -88.0F));
            Look.stand(m);
            Look.Form f = this.form.rest();
            march(f, e, delta, true);
            f.part("body/key").visible = false;
            ModelPart spring = f.part("body/spring"), head = f.part("body/head"), r = f.part("body/arm_r"), l = f.part("body/arm_l"), rifle = f.part("body/arm_r/rifle");
            // the works in him go by fits and starts: a twitch runs through all of him now and then
            float twitch = MathHelper.sin(MathHelper.floor(age * 0.9F) * 12.9898F) * (MathHelper.sin(age * 0.07F) > 0.55F ? 0.16F : 0.02F) * up;
            spring.zScale = 1.0F + 0.25F * MathHelper.sin(age * 0.55F) * up;
            spring.pitch += 0.1F * MathHelper.sin(age * 0.4F) * up;
            head.roll = 0.30F * up + twitch;
            head.yaw = rad(head(e, delta)) * 0.8F * up;
            float thrust = MathHelper.lerp(delta, e.thrustWas, e.thrust);
            r.pitch = MathHelper.lerp(thrust, -0.85F * up, -1.45F) + twitch;
            r.yaw = -0.15F;
            r.pivotZ -= thrust * 4.0F;
            l.pitch = MathHelper.lerp(thrust, -1.0F * up, -1.5F) - twitch;
            l.yaw = 0.55F * up;
            // (lying he has it at his shoulder, or its barrel would stand in the floor)
            rifle.pitch = MathHelper.lerp(up, -1.5F, -r.pitch + (1.0F - thrust) * 0.18F);
            f.part("body").pitch = 0.12F * up + thrust * 0.22F;
            if (e.funny()) {
                // he presents arms, and his hat has slipped over his eyes
                head.pitch = 0.45F;
                rifle.pitch = -r.pitch - 1.45F;
            }
            f.draw(m, to, SKIN, light, overlay);
            if (up > 0.6F && !e.funny()) {
                float glow = up * (0.75F + 0.25F * MathHelper.sin(age * 0.9F));
                f.draw(m, to.getBuffer(RenderLayer.getEyes(GLOW)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, glow, glow, glow, 1.0F);
            }
        }

        @Override
        public Identifier getTexture(BrokenEntity e) {
            return SKIN;
        }
    }

    static final class Captain extends Body<CaptainEntity> {
        private static final Identifier SKIN = Look.skin("captain");

        Captain(EntityRendererFactory.Context ctx) {
            super(ctx, "captain", 0.45F);
        }

        @Override
        void draw(CaptainEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float age = e.age + delta, salute = Look.ease(Math.min(1.0F, MathHelper.lerp(delta, e.saluteWas, e.salute) * 2.4F));
            m.scale(1.06F, 1.06F, 1.06F);
            Look.stand(m);
            Look.Form f = this.form.rest();
            ModelPart head = f.part("body/head"), r = f.part("body/arm_r"), l = f.part("body/arm_l");
            head.yaw = rad(head(e, delta));
            head.pitch = 0.03F * MathHelper.sin(age * 0.06F) - salute * 0.08F;
            f.part("body/head/plume").roll = 0.05F * MathHelper.sin(age * 0.09F);
            f.part("body").yScale = 1.0F + 0.006F * MathHelper.sin(age * 0.07F);
            // his hand goes to his hat, stops there, and falls
            r.pitch = -2.35F * salute;
            r.roll = 0.10F - 0.55F * salute;
            r.yaw = -0.5F * salute;
            l.roll = -0.12F;
            f.draw(m, to, SKIN, light, overlay);
        }

        @Override
        public Identifier getTexture(CaptainEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------ the bear
    static final class Bear extends Body<BearEntity> {
        private static final Identifier SKIN = Look.skin("bear");

        Bear(EntityRendererFactory.Context ctx) {
            super(ctx, "bear", 0.9F);
        }

        @Override
        void draw(BearEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float age = e.age + delta, swing = MathHelper.lerp(delta, e.swingWas, e.swing);
            m.scale(1.32F, 1.32F, 1.32F);
            Look.stand(m);
            Look.Form f = this.form.rest();
            ModelPart head = f.part("body/head"), r = f.part("body/arm_r"), l = f.part("body/arm_l");
            boolean left = (e.age / 12 + e.getId()) % 2 == 0;
            float s = Look.ease(swing);
            head.yaw = rad(head(e, delta)) * 0.7F;
            head.roll = 0.05F * MathHelper.sin(age * 0.03F) + (e.hurtTime > 0 ? 0.12F * MathHelper.sin(age * 1.6F) : 0.0F);
            ModelPart paw = left ? l : r;
            paw.pitch -= 1.3F * s;
            paw.yaw = (left ? 0.7F : -0.7F) * s;
            f.part("body").pitch = 0.12F * s;
            f.draw(m, to, SKIN, light, overlay);
        }

        @Override
        public Identifier getTexture(BearEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------ the shadow of the branches
    static final class Branch extends EntityRenderer<BranchEntity> {
        private static final Identifier SKIN = Look.skin("branch");
        private final Look.Form form;

        Branch(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.form = new Look.Form(ctx.getPart(Look.layer("branch")));
            this.shadowRadius = 0.0F;
        }

        @Override
        public boolean shouldRender(BranchEntity e, Frustum frustum, double x, double y, double z) {
            return true;
        }

        /** One arm of the tree upon the wall: from {@code (x, y)} in blocks, turned by {@code turn}, its fingers spread by {@code spread}. */
        private void arm(MatrixStack m, VertexConsumerProvider to, float x, float y, float turn, float size, float spread, float age, float alpha, int n) {
            m.push();
            m.translate(x, y, 0.004F * n);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(turn));
            m.scale(size, size, 1.0F);
            m.scale(-1.0F, -1.0F, 1.0F);
            Look.Form f = this.form.rest();
            for (int i = 0; i < 5; i++) {
                ModelPart a = f.part("arm/f" + i), b = f.part("arm/f" + i + "/g" + i);
                float side = i - 2.0F, late = MathHelper.sin(age * 0.05F + i * 1.7F + n);
                a.roll = a.roll * (0.72F + 0.5F * spread) + 0.05F * late;
                b.roll = b.roll * (1.6F - spread * 1.4F) + 0.10F * late + side * 0.05F;
            }
            f.draw(m, to.getBuffer(RenderLayer.getEntityTranslucent(SKIN)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, alpha);
            // the bough it grows from goes on up the wall, thinner and thinner, and is lost there
            for (int i = 0; i < 5; i++) {
                f.part("arm/f" + i).visible = false;
            }
            for (int k = 1; k <= 4; k++) {
                m.translate(0.0F, 3.3F, 0.001F);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((n % 2 == 0 ? 9.0F : -8.0F) * (k % 2 == 0 ? -0.6F : 1.0F) + MathHelper.sin(age * 0.023F + k * 1.3F + n) * 2.5F));
                m.scale(0.80F, 0.92F, 1.0F);
                f.draw(m, to.getBuffer(RenderLayer.getEntityTranslucent(SKIN)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, alpha * (1.0F - k * 0.21F));
            }
            m.pop();
        }

        @Override
        public void render(BranchEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            float up = Look.ease(MathHelper.lerp(delta, e.upWas, e.up)), age = e.age + delta, burnt = e.burnt();
            float alpha = (0.40F + 0.42F * up) * (1.0F - burnt) * (1.0F - Night.lamp(delta)) * Math.max(Night.dark(delta), 0.25F) * (1.0F - Night.dawn(delta));
            if (alpha > 0.02F) {
                Direction in = e.wall();
                m.push();
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-in.asRotation()));
                m.translate(0.0F, 0.0F, 0.05F);
                float sway = MathHelper.sin(age * 0.021F) * 4.0F + MathHelper.sin(age * 0.047F + 1.0F) * 2.0F, s = e.size();
                boolean holds = e.held() != 0;
                float shake = burnt > 0.0F && e.age % 4 < 2 ? 0.05F : 0.0F;
                // two arms come down the wall from one side, and reach; the bough they grow from is out of sight
                float reach = holds ? 1.0F : 0.35F + 0.35F * MathHelper.sin(age * 0.035F);
                if (up > 0.02F || true) {
                    this.arm(m, to, 0.7F + shake, 4.4F - up * 1.2F, 196.0F + sway * (0.4F + up), 1.15F * s, holds ? 0.0F : 0.75F * up + 0.2F * reach, age, alpha, 0);
                    this.arm(m, to, -3.0F, 5.6F - up * 1.0F + shake, 168.0F - sway, 0.95F * s, 0.6F + 0.3F * reach, age + 40.0F, alpha * 0.86F, 1);
                    this.arm(m, to, 4.2F, 6.2F, 214.0F + sway * 0.7F, 0.8F * s, 0.8F, age + 90.0F, alpha * 0.7F, 2);
                }
                m.pop();
            }
            super.render(e, yaw, delta, m, to, light);
        }

        @Override
        public Identifier getTexture(BranchEntity e) {
            return SKIN;
        }
    }

    /** Whether this one may be seen as something that is up: for sounds and for the light. */
    static boolean stirs(Foe foe) {
        return foe.up > 0.5F;
    }

    static double middle() {
        return Room.W * 0.5;
    }
}
