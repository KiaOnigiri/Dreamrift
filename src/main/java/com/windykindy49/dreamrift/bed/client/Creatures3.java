package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.entity.HamsterEntity;
import com.windykindy49.dreamrift.bed.entity.HookEntity;
import com.windykindy49.dreamrift.bed.entity.MothEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys3;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** Whoever and whatever comes out of the wardrobe. */
final class Creatures3 {
    private Creatures3() {
    }

    // ------------------------------------------------------------------ the moth
    static final class Moth extends Creatures.Body<MothEntity> {
        private static final Identifier SKIN = Look.skin("moth"), GLOW = Look.skin("moth_glow");

        Moth(EntityRendererFactory.Context ctx) {
            super(ctx, "moth", 0.55F);
        }

        @Override
        void draw(MothEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float up = Look.ease(MathHelper.lerp(delta, e.upWas, e.up)), age = e.age + delta + e.getId() * 11, s = e.size() * 0.92F;
            float folds = Look.ease(MathHelper.lerp(delta, e.foldsWas, e.folds)), flies = 1.0F - folds;
            m.scale(s, s, s);
            // it hangs in the air by its wings, and goes up and down with each beat of them
            float beat = age * 0.95F, down = MathHelper.sin(beat);
            m.translate(0.0F, flies * (0.10F + 0.07F * MathHelper.sin(beat + 1.4F)), 0.0F);
            Look.stand(m);
            Look.Form f = this.form.rest();
            ModelPart body = f.part("body"), head = f.part("body/head"), tail = f.part("body/tail"), tail2 = f.part("body/tail/tail2"), tail3 = f.part("body/tail/tail2/tail3");
            Vec3d v = e.getVelocity();
            float pace = (float)Math.min(1.0, v.horizontalLength() * 3.2);
            body.pivotY += folds * 3.2F;
            body.pitch = flies * (0.10F + 0.34F * pace - 0.06F * down);
            body.roll = flies * 0.16F * MathHelper.sin(age * 0.13F);
            for (int k = -1; k <= 1; k += 2) {
                String q = k > 0 ? "_l" : "_r";
                ModelPart fore = f.part("body/wing" + q), hind = f.part("body/hind" + q);
                // at rest they lie over its back like the two halves of a roof; at work they beat, the hinder ones a little after the others
                fore.roll = k * (flies * (-0.12F - 0.92F * down) + folds * 0.42F);
                fore.yaw = k * (folds * 1.05F + flies * 0.12F * MathHelper.cos(beat));
                fore.pitch = folds * 0.10F + flies * 0.16F * MathHelper.cos(beat);
                hind.roll = k * (flies * (0.02F - 0.72F * MathHelper.sin(beat - 0.55F)) + folds * 0.34F);
                hind.yaw = k * folds * 0.62F;
                // its plumes feel the air
                ModelPart horn = f.part("body/head/horn" + q), plume = f.part("body/head/horn" + q + "/plume" + q);
                float feels = 0.10F * MathHelper.sin(age * 0.21F + k);
                horn.pitch += feels - 0.25F * pace * flies;
                horn.roll += k * 0.08F * MathHelper.sin(age * 0.17F);
                plume.pitch += feels * 1.4F;
                ModelPart jaw = f.part("body/head/jaw" + q);
                jaw.yaw = -k * up * (0.18F + 0.22F * Math.max(0.0F, MathHelper.sin(age * 0.8F)));
                for (int j = 0; j < 3; j++) {
                    ModelPart leg = f.part("body/leg" + j + q), shin = f.part("body/leg" + j + q + "/shin" + j + q);
                    leg.pitch += flies * (0.45F + 0.08F * MathHelper.sin(age * 0.4F + j));
                    leg.roll -= k * flies * -0.25F;
                    shin.roll += k * flies * 0.5F;
                }
            }
            float breath = 0.05F * MathHelper.sin(age * 0.23F);
            tail.pitch += breath - flies * 0.18F;
            tail2.pitch += breath - flies * 0.14F;
            tail3.pitch += breath;
            head.yaw = rad(head(e, delta)) * 0.5F * up;
            head.pitch = flies * -0.22F * pace + 0.05F * MathHelper.sin(age * 0.11F);
            f.part("body/head/tongue").pitch += up * 0.5F * MathHelper.sin(age * 0.19F);
            f.draw(m, to, SKIN, light, overlay);
            if (up > 0.4F && !e.funny()) {
                f.draw(m, to.getBuffer(RenderLayer.getEyes(GLOW)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, up, up, up, 1.0F);
            }
        }

        @Override
        public Identifier getTexture(MothEntity e) {
            return SKIN;
        }
    }

    private static float rad(float degrees) {
        return degrees * 0.017453292F;
    }

    // ------------------------------------------------------------------ the hamster
    static final class Hamster extends Creatures.Body<HamsterEntity> {
        private static final Identifier SKIN = Look.skin("hamster");

        Hamster(EntityRendererFactory.Context ctx) {
            super(ctx, "hamster", 0.75F);
        }

        @Override
        void draw(HamsterEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float age = e.age + delta, pos = e.limbAnimator.getPos(delta) * 1.05F, speed = Math.min(1.0F, e.limbAnimator.getSpeed(delta) * 1.3F);
            Look.stand(m);
            Look.Form f = this.form.rest();
            ModelPart body = f.part("body"), head = f.part("body/head"), al = f.part("body/arm_l"), ar = f.part("body/arm_r"), ll = f.part("body/leg_l"), lr = f.part("body/leg_r"), cl = f.part("body/head/cheek_l"), cr = f.part("body/head/cheek_r");
            // afraid of everything, it breathes fast; when one sits on it, it has other things to think of
            float breath = 1.0F + 0.014F * MathHelper.sin(age * (e.tame() ? 0.28F : 0.62F));
            body.xScale = body.zScale = breath;
            body.yScale = 2.0F - breath;
            boolean ears = MathHelper.sin(age * 0.071F + e.getId()) > 0.94F;
            f.part("body/head/ear_l").roll += ears ? 0.35F * MathHelper.sin(age * 1.6F) : 0.0F;
            f.part("body/head/ear_r").roll -= MathHelper.sin(age * 0.053F) > 0.95F ? 0.35F * MathHelper.sin(age * 1.5F) : 0.0F;
            float look = rad(head(e, delta)), tilt = rad(MathHelper.lerp(delta, e.prevPitch, e.getPitch()));
            head.yaw = look * 0.75F;
            head.pitch = tilt * 0.6F + 0.02F * MathHelper.sin(age * 0.9F);
            // it runs as they do: the two on one side after the two on the other, and its back goes up and down
            al.pitch = MathHelper.cos(pos) * 1.1F * speed;
            ar.pitch = MathHelper.cos(pos + 3.1415927F) * 1.1F * speed;
            ll.pitch = MathHelper.cos(pos + 3.1415927F + 0.5F) * 0.8F * speed;
            lr.pitch = MathHelper.cos(pos + 0.5F) * 0.8F * speed;
            body.pivotY -= Math.abs(MathHelper.sin(pos)) * speed * 1.2F;
            body.pitch += MathHelper.sin(pos * 2.0F) * speed * 0.035F;
            float full = MathHelper.lerp(delta, e.cheekWas, e.cheek), chews = e.eating > 0 ? 0.10F * (1.0F + MathHelper.sin(age * 1.5F)) : 0.0F;
            cl.xScale = cr.xScale = 1.0F + full * 0.75F + chews;
            cl.yScale = cr.yScale = 1.0F + full * 0.45F;
            cl.zScale = cr.zScale = 1.0F + full * 0.45F + chews * 0.5F;
            // up on its hind legs: to scratch at the wall, to eat out of its hands, to wash its face
            float sits = Look.ease(Math.min(1.0F, Math.max(end(e.scratching, 34, delta), Math.max(end(e.eating, 40, delta), end(e.washing, 50, delta)))));
            if (sits > 0.0F && speed < 0.3F) {
                body.pitch -= 0.62F * sits;
                body.pivotY -= 1.5F * sits;
                body.pivotZ += 3.0F * sits;
                ll.pitch += 0.62F * sits;
                lr.pitch += 0.62F * sits;
                head.pitch += 0.42F * sits;
                if (e.scratching > 0) {
                    al.pitch = MathHelper.lerp(sits, al.pitch, -1.15F + 0.55F * MathHelper.sin(age * 1.7F));
                    ar.pitch = MathHelper.lerp(sits, ar.pitch, -1.15F - 0.55F * MathHelper.sin(age * 1.7F));
                } else {
                    float rubs = e.washing > 0 ? 0.35F * MathHelper.sin(age * 0.8F) : 0.05F * MathHelper.sin(age * 1.5F);
                    al.pitch = MathHelper.lerp(sits, al.pitch, -1.55F + rubs);
                    ar.pitch = MathHelper.lerp(sits, ar.pitch, -1.55F + rubs);
                    al.yaw = 0.5F * sits;
                    ar.yaw = -0.5F * sits;
                    al.pivotZ -= 1.5F * sits;
                    ar.pivotZ -= 1.5F * sits;
                }
            }
            if (!e.tame() && e.scratching <= 0) {
                body.roll = 0.012F * MathHelper.sin(age * 2.7F);
            }
            f.draw(m, to, SKIN, light, overlay);
        }

        /** 1 for as long as it is at it, going up at the beginning and down at the end. */
        private static float end(int left, int of, float delta) {
            float t = left - delta;
            return left <= 0 ? 0.0F : MathHelper.clamp(Math.min(t, of - t) / 5.0F, 0.0F, 1.0F);
        }

        @Override
        public Identifier getTexture(HamsterEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------ the bent pin
    static final class Hook extends EntityRenderer<HookEntity> {
        private static final Identifier SKIN = Look.skin("pin");
        private final Look.Form form;

        Hook(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.form = new Look.Form(ctx.getPart(Look.layer("pin")));
        }

        @Override
        public void render(HookEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            LivingEntity owner = e.owner();
            Vec3d at = e.getLerpedPos(delta);
            m.push();
            Vec3d away = owner == null ? new Vec3d(0.0, 0.0, 1.0) : at.subtract(owner.getEyePos());
            m.multiply(RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(away.x, away.z)));
            m.multiply(RotationAxis.POSITIVE_X.rotation((float)-Math.atan2(away.y, away.horizontalLength())));
            if (!e.holds()) {
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((e.age + delta) * 40.0F));
            }
            m.scale(0.62F, -0.62F, -0.62F);
            m.translate(0.0F, 0.0F, 0.36F);
            this.form.rest().draw(m, to, SKIN, light, OverlayTexture.DEFAULT_UV);
            m.pop();
            if (owner != null) {
                Vec3d hand = Playthings.Yoyo.hand(owner, delta, this.dispatcher).subtract(at);
                float slack = e.holds() ? 0.06F : 0.5F;
                thread(m, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), hand, slack, light);
            }
            super.render(e, yaw, delta, m, to, light);
        }

        /** A blue thread, a little thicker than a line, from here to there. */
        private static void thread(MatrixStack m, VertexConsumer to, Vec3d end, float sag, int light) {
            MatrixStack.Entry p = m.peek();
            Vec3d side = new Vec3d(-end.z, 0.0, end.x), over = new Vec3d(0.0, 1.0, 0.0);
            side = side.lengthSquared() < 1.0E-6 ? new Vec3d(1.0, 0.0, 0.0) : side.normalize();
            float w = 0.022F;
            int n = 16;
            for (int turn = 0; turn < 2; turn++) {
                Vec3d wide = (turn == 0 ? side : over).multiply(w);
                for (int i = 0; i < n; i++) {
                    float a = i / (float)n, b = (i + 1) / (float)n;
                    Vec3d from = end.multiply(a).add(0.0, -sag * 4.0 * a * (1.0 - a), 0.0), till = end.multiply(b).add(0.0, -sag * 4.0 * b * (1.0 - b), 0.0);
                    int c = i % 2 == 0 ? 0xFF4C8AD0 : 0xFF3A70B4;
                    corner(to, p, from.add(wide), c, light);
                    corner(to, p, from.subtract(wide), c, light);
                    corner(to, p, till.subtract(wide), c, light);
                    corner(to, p, till.add(wide), c, light);
                }
            }
        }

        private static void corner(VertexConsumer to, MatrixStack.Entry p, Vec3d at, int argb, int light) {
            // (the lightest spot of the pin's own picture: so the thread has the colour it is given)
            Look.corner(to, p.getPositionMatrix(), p.getNormalMatrix(), (float)at.x, (float)at.y, (float)at.z, Look.PIN_U, Look.PIN_V, argb, light, OverlayTexture.DEFAULT_UV, 0.0F, 1.0F, 0.0F);
        }

        @Override
        public Identifier getTexture(HookEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------ on one's feet
    static final class Slippers implements ArmorRenderer {
        private static final Identifier SKIN = Look.skin("slipper");
        private Look.Form form;

        @Override
        public void render(MatrixStack m, VertexConsumerProvider to, ItemStack stack, LivingEntity who, EquipmentSlot slot, int light, BipedEntityModel<LivingEntity> body) {
            if (slot != EquipmentSlot.FEET) {
                return;
            }
            if (this.form == null) {
                this.form = new Look.Form(net.minecraft.client.MinecraftClient.getInstance().getEntityModelLoader().getModelPart(Look.layer("slipper")));
            }
            for (ModelPart leg : new ModelPart[]{body.leftLeg, body.rightLeg}) {
                m.push();
                leg.rotate(m);
                m.scale(1.06F, 1.0F, 1.06F);
                this.form.rest().draw(m, to, SKIN, light, OverlayTexture.DEFAULT_UV);
                m.pop();
            }
        }
    }

    // ------------------------------------------------------------------ over one's head
    static final class Parachute extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
        private static final Identifier SKIN = Look.skin("kerchief");
        private final Look.Form form;

        Parachute(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context, EntityRendererFactory.Context ctx) {
            super(context);
            this.form = new Look.Form(ctx.getPart(Look.layer("kerchief")));
        }

        @Override
        public void render(MatrixStack m, VertexConsumerProvider to, int light, AbstractClientPlayerEntity who, float limb, float speed, float delta, float progress, float headYaw, float headPitch) {
            if (!Toys3.Parachute.open(who)) {
                return;
            }
            float age = who.age + delta;
            boolean left = who.getMainHandStack().isOf(BedItems.PARACHUTE) == (who.getMainArm() == net.minecraft.util.Arm.LEFT);
            m.push();
            float sway = 0.05F * MathHelper.sin(age * 0.13F);
            m.translate(0.0F, -1.55F, 0.0F);
            m.multiply(RotationAxis.POSITIVE_X.rotation(0.08F + sway));
            m.multiply(RotationAxis.POSITIVE_Z.rotation(0.04F * MathHelper.cos(age * 0.11F)));
            m.push();
            m.scale(1.7F, 1.7F, 1.7F);
            Look.Form f = this.form.rest();
            // the air is in it: its sides move
            for (String n : new String[]{"n", "s", "w", "e"}) {
                f.part("top/side_" + n + "/flap_" + n).pitch += 0.07F * MathHelper.sin(age * 0.6F + n.charAt(0));
            }
            for (String n : new String[]{"nw", "ne", "sw", "se"}) {
                f.part("top/turn_" + n + "/corner_" + n).pitch += 0.09F * MathHelper.sin(age * 0.7F + n.charAt(0) * 3 + n.charAt(1));
            }
            f.draw(m, to, SKIN, light, OverlayTexture.DEFAULT_UV);
            m.pop();
            VertexConsumer line = to.getBuffer(RenderLayer.getLines());
            MatrixStack.Entry p = m.peek();
            float hx = left ? 0.38F : -0.38F, hy = 0.82F, hz = -0.12F;
            for (int i = 0; i < 4; i++) {
                float x = (i & 1) == 0 ? -1.34F : 1.34F, z = (i & 2) == 0 ? -1.34F : 1.34F, y = 1.08F;
                float dx = hx - x, dy = hy + 0.42F - y, dz = hz - z, far = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
                line.vertex(p.getPositionMatrix(), x, y, z).color(236, 228, 208, 255).normal(p.getNormalMatrix(), dx / far, dy / far, dz / far).next();
                line.vertex(p.getPositionMatrix(), hx, hy + 0.42F, hz).color(236, 228, 208, 255).normal(p.getNormalMatrix(), dx / far, dy / far, dz / far).next();
            }
            m.pop();
        }
    }
}
