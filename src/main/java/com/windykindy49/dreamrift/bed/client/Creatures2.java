package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.entity.DollEntity;
import com.windykindy49.dreamrift.bed.entity.SeamstressEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** How those of the later nights are drawn. */
final class Creatures2 {
    private Creatures2() {
    }

    private static float rad(float degrees) {
        return degrees * 0.017453292F;
    }

    // ------------------------------------------------------------------ the mistress of the doll's house
    /** She sits: her lap goes out before her, and the hem of her skirt hangs down from it. */
    private static void seated(Look.Form f, float sits) {
        f.part("body").pivotY += 10.0F * sits;
        f.part("lap").pivotY += 10.0F * sits;
        f.part("lap").pitch -= 1.44F * sits;
        f.part("lap/hem").pitch += 1.42F * sits;
        f.part("lap/hem").pivotZ -= 0.6F * sits;
    }

    /** Her feet go under her skirt, and it sways over them; her head stays where it is, as that of one who carries a jug on it. */
    private static void glides(Look.Form f, LivingEntity e, float delta) {
        float pos = e.limbAnimator.getPos(delta) * 0.8F, speed = Math.min(1.0F, e.limbAnimator.getSpeed(delta) * 1.6F), step = MathHelper.sin(pos) * speed;
        f.part("lap/hem/foot_l").pivotZ -= step * 3.0F;
        f.part("lap/hem/foot_r").pivotZ += step * 3.0F;
        f.part("lap/hem/foot_l").pivotY -= Math.max(0.0F, MathHelper.cos(pos)) * speed * 1.2F;
        f.part("lap/hem/foot_r").pivotY -= Math.max(0.0F, -MathHelper.cos(pos)) * speed * 1.2F;
        f.part("lap").yaw = step * 0.06F;
        f.part("lap/hem").yaw = step * 0.10F;
        f.part("lap/hem").pitch += 0.05F * speed;
        f.part("body").roll = MathHelper.cos(pos) * speed * 0.03F;
    }

    static final class Doll extends Creatures.Body<DollEntity> {
        private static final Identifier SKIN = Look.skin("doll_0"), GLOW = Look.skin("doll_glow");

        Doll(EntityRendererFactory.Context ctx) {
            super(ctx, "doll", 0.5F);
        }

        @Override
        void draw(DollEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float up = Look.ease(MathHelper.lerp(delta, e.upWas, e.up)), age = e.age + delta, s = e.size();
            float feels = Look.ease(MathHelper.lerp(delta, e.feelsWas, e.feels));
            m.scale(s, s, s);
            Look.stand(m);
            Look.Form f = this.form.rest();
            float sits = e.sits() ? 1.0F - up : 0.0F;
            seated(f, sits);
            glides(f, e, delta);
            ModelPart neck = f.part("body/neck"), head = f.part("body/neck/head"), l = f.part("body/arm_l"), r = f.part("body/arm_r"), fl = f.part("body/arm_l/fore_l"), fr = f.part("body/arm_r/fore_r"), hl = f.part("body/arm_l/fore_l/hand_l"), hr = f.part("body/arm_r/fore_r/hand_r");
            // at rest her arms lie in her lap, or hang as they were hung
            l.pitch = MathHelper.lerp(sits, 0.10F, -0.45F);
            r.pitch = MathHelper.lerp(sits, 0.10F, -0.45F);
            l.roll = -0.12F;
            r.roll = 0.12F;
            fl.pitch = MathHelper.lerp(sits, -0.18F, -0.85F);
            fr.pitch = MathHelper.lerp(sits, -0.18F, -0.85F);
            fl.yaw = 0.5F * sits;
            fr.yaw = -0.5F * sits;
            // up, she holds them out before her, now the one further and now the other, and her fingers go over whatever is there
            float reach = MathHelper.sin(age * 0.11F), high = MathHelper.sin(age * 0.07F + 1.0F);
            boolean has = e.held() != 0;
            float close = has ? 1.0F : 0.0F;
            l.pitch = MathHelper.lerp(feels, l.pitch, -1.35F + 0.28F * reach + 0.10F * high - 0.12F * close);
            r.pitch = MathHelper.lerp(feels, r.pitch, -1.35F - 0.28F * reach + 0.10F * high - 0.12F * close);
            l.yaw = feels * MathHelper.lerp(close, 0.02F + 0.30F * high, 0.20F);
            r.yaw = feels * MathHelper.lerp(close, -0.02F + 0.30F * high, -0.20F);
            l.roll *= 1.0F - feels;
            r.roll *= 1.0F - feels;
            fl.pitch = MathHelper.lerp(feels, fl.pitch, -0.25F + 0.2F * reach);
            fr.pitch = MathHelper.lerp(feels, fr.pitch, -0.25F - 0.2F * reach);
            fl.yaw *= 1.0F - feels;
            fr.yaw *= 1.0F - feels;
            // (she is strung on a cord, and reaches further than she is long: then it is seen in her elbows, and her neck comes out of her collar)
            fl.pivotY += feels * (1.6F + 0.9F * Math.max(0.0F, reach)) + close;
            fr.pivotY += feels * (1.6F + 0.9F * Math.max(0.0F, -reach)) + close;
            neck.pivotY -= feels * 1.3F;
            neck.pitch = 0.22F * feels;
            for (int i = 0; i < 3; i++) {
                float bends = feels * (0.25F + 0.30F * MathHelper.sin(age * (has ? 0.8F : 0.27F) + i * 1.3F));
                f.part("body/arm_l/fore_l/hand_l/finger" + i + "_l").pitch = bends;
                f.part("body/arm_r/fore_r/hand_r/finger" + i + "_r").pitch = bends;
            }
            // what hangs on her swings a little later than she does
            float sway = 0.06F * MathHelper.sin(age * 0.09F) * (0.3F + up);
            for (int i = 0; i < 3; i++) {
                f.part("body/neck/head/curl" + i + "_l").roll += sway;
                f.part("body/neck/head/curl" + i + "_r").roll += sway;
            }
            hl.pitch = feels * (-0.45F + 0.35F * MathHelper.sin(age * (has ? 0.9F : 0.33F)));
            hr.pitch = feels * (-0.45F + 0.35F * MathHelper.sin(age * (has ? 0.9F : 0.33F) + 2.1F));
            // her head lies on one side: she listens. By jerks, as if somebody turned it who is not very good at it
            float jerk = MathHelper.sin(MathHelper.floor(age / 14.0F) * 7.13F);
            head.yaw = rad(Creatures.Body.head(e, delta)) * 0.5F * up + jerk * 0.22F * up;
            head.roll = up * (0.24F * MathHelper.sin(MathHelper.floor(age / 31.0F) * 3.7F)) + (e.funny() ? 0.5F * MathHelper.sin(age * 0.3F) : 0.0F);
            head.pitch = MathHelper.lerp(sits, 0.06F * up + 0.16F * close, 0.12F);
            f.part("body").pitch = 0.10F * feels + 0.10F * close;
            f.draw(m, to, SKIN, light, overlay);
            if (up > 0.5F && !e.funny()) {
                f.draw(m, to.getBuffer(RenderLayer.getEyes(GLOW)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, up, up, up, 1.0F);
            }
        }

        @Override
        public Identifier getTexture(DollEntity e) {
            return SKIN;
        }
    }

    static final class Seamstress extends Creatures.Body<SeamstressEntity> {
        private static final Identifier SKIN = Look.skin("doll_1");

        Seamstress(EntityRendererFactory.Context ctx) {
            super(ctx, "doll", 0.5F);
        }

        @Override
        void draw(SeamstressEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float age = e.age + delta, sits = e.sits() ? 1.0F : 0.0F;
            Look.stand(m);
            Look.Form f = this.form.rest();
            seated(f, sits);
            glides(f, e, delta);
            ModelPart head = f.part("body/neck/head"), l = f.part("body/arm_l"), r = f.part("body/arm_r"), fl = f.part("body/arm_l/fore_l"), fr = f.part("body/arm_r/fore_r");
            float look = rad(Creatures.Body.head(e, delta));
            boolean looks = Math.abs(look) > 0.05F;
            // her left hand leads the cloth under the needle, her right one turns the wheel; when somebody has come both rest
            float works = sits * (looks ? 0.15F : 1.0F), turn = age * 0.42F;
            l.pitch = MathHelper.lerp(sits, 0.08F, -0.80F) + works * 0.10F * MathHelper.sin(age * 0.09F);
            l.yaw = 0.30F * sits;
            fl.pitch = MathHelper.lerp(sits, -0.15F, -0.55F);
            r.pitch = MathHelper.lerp(sits, 0.08F, -0.85F) + works * 0.16F * MathHelper.sin(turn);
            r.yaw = -0.10F * sits + works * 0.12F * MathHelper.cos(turn);
            fr.pitch = MathHelper.lerp(sits, -0.15F, -0.50F) + works * 0.22F * MathHelper.cos(turn);
            l.roll = -0.10F;
            r.roll = 0.10F;
            head.yaw = look;
            head.pitch = looks ? 0.0F : 0.32F * sits;
            head.roll = looks ? 0.05F * MathHelper.sin(age * 0.05F) : 0.0F;
            f.draw(m, to, SKIN, light, overlay);
        }

        @Override
        protected boolean hasLabel(SeamstressEntity e) {
            return e.hasCustomName() && super.hasLabel(e);
        }

        @Override
        public Identifier getTexture(SeamstressEntity e) {
            return SKIN;
        }
    }
}
