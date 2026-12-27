package com.windykindy49.dreamrift.bed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.bed.entity.DreadEntity;
import com.windykindy49.dreamrift.bed.room.Dread;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** What other children are afraid of, as one sees it: she who stands in the dark under the floor, he who swims, he who is there in the flash only, and she who is soft and says nothing. */
final class Dreads extends EntityRenderer<DreadEntity> {
    private static final Identifier HERON = Look.skin("heron"), HERON_GLOW = Look.skin("heron_glow"), PIKE = Look.skin("pike"), PIKE_GLOW = Look.skin("pike_glow"), LUG = Look.skin("lug"), HUSH = Look.skin("hush");
    private final Look.Form heron, pike, lug, hush;

    Dreads(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.heron = new Look.Form(ctx.getPart(Look.layer("heron")));
        this.pike = new Look.Form(ctx.getPart(Look.layer("pike")));
        this.lug = new Look.Form(ctx.getPart(Look.layer("lug")));
        this.hush = new Look.Form(ctx.getPart(Look.layer("hush")));
    }

    @Override
    public boolean shouldRender(DreadEntity e, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(DreadEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
        float age = e.age + delta, since = Math.max(0.0F, age - e.since), turned = MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw());
        m.push();
        switch (e.kind()) {
            case HEIGHT -> this.heron(m, to, light, e.state(), since, age, turned, e.headWas.lerp(e.head, delta), MathHelper.lerp(delta, e.goneWas, e.gone));
            case WATER -> {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-turned));
                this.pike(m, to, light, e.state(), since, age, MathHelper.lerp(delta, e.swingWas, e.swing));
            }
            case STORM -> {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-turned));
                // he is there for as long as the flash lasts, and a little longer before one's eyes
                float seen = e.state() == 0 || e.state() == 9 ? 0.0F : Abroad.flash(delta);
                if (seen > 0.02F) {
                    this.lug(m, to, seen, age, e.near(), Math.max(0.0F, 1.0F - (age - e.recoiled) / 30.0F));
                }
            }
            case SILENCE -> {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-turned));
                this.hush(m, to, light, e.state(), since, age, MathHelper.lerp(delta, e.swingWas, e.swing));
            }
        }
        m.pop();
        super.render(e, yaw, delta, m, to, light);
    }

    /** What is told in texels of a quarter of a block (or of half a one), looks to the north and counts downwards is set down here: looking to the south, and upwards. */
    private static void turned(MatrixStack m, float texel) {
        m.scale(texel, -texel, -texel);
    }

    // ------------------------------------------------------------------ she who stands under the floor
    /** Of how many pieces her neck is, and how long each of them is, in blocks, before it is drawn out. */
    private static final int NECK = 10;
    private static final float PIECE = 4.0F;

    private void heron(MatrixStack m, VertexConsumerProvider to, int light, int state, float since, float age, float yaw, Vec3d head, float gone) {
        Look.Form f = this.heron.rest();
        VertexConsumer skin = to.getBuffer(RenderLayer.getEntityCutout(HERON));
        double rad = Math.toRadians(-yaw), fx = Math.sin(rad), fz = Math.cos(rad);
        float bob = MathHelper.sin(age * 0.05F) * 0.3F, sit = state == 5 ? Math.min(1.0F, since / 40.0F) * 5.0F : 0.0F;
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        m.translate(0.0, bob - sit, 0.0);
        turned(m, 4.0F);
        for (int s = -1; s <= 1; s += 2) {
            ModelPart leg = f.part("body/leg_" + (s > 0 ? "l" : "r")), cane = f.part("cane");
            float step = MathHelper.sin(gone * 0.5F + (s > 0 ? 3.14F : 0.0F)) * 18.0F * (state == 0 ? 1.0F : 0.2F);
            leg.pitch = Creatures.rad(step);
            // legs that have no end: they go down till there is nothing to be seen of them
            m.push();
            leg.rotate(m);
            m.translate(0.0, 3.0, 0.0);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-step * 0.8F - 6.0F));
            for (int i = 0; i < 4; i++) {
                cane.render(m, skin, light, OverlayTexture.DEFAULT_UV);
                m.translate(0.0, 46.0 / 16.0, 0.0);
            }
            m.pop();
        }
        f.part("body").render(m, skin, light, OverlayTexture.DEFAULT_UV);
        m.pop();
        // the neck, from between her shoulders to wherever her head is: first back, then up and over
        Vec3d s0 = new Vec3d(fx * 2.6, 1.8 + bob - sit, fz * 2.6), h = head;
        double far = h.subtract(s0).length();
        Vec3d out = new Vec3d(h.x - s0.x, 0.0, h.z - s0.z);
        out = out.lengthSquared() < 0.01 ? new Vec3d(fx, 0.0, fz) : out.normalize();
        Vec3d c1 = s0.add(-out.x * 1.0, far * 0.55, -out.z * 1.0), c2 = h.add(-out.x * (state == 3 ? 5.0 : 4.0), state == 3 ? 7.0 : 1.6, -out.z * (state == 3 ? 5.0 : 4.0));
        float way = (float)Math.toDegrees(Math.atan2(out.x, out.z));
        Vec3d was = s0;
        for (int i = 0; i < NECK; i++) {
            double t = (i + 1) / (double)NECK, u = 1.0 - t;
            Vec3d p = s0.multiply(u * u * u).add(c1.multiply(3.0 * u * u * t)).add(c2.multiply(3.0 * u * t * t)).add(h.multiply(t * t * t)), d = p.subtract(was);
            double l = d.length();
            if (l > 1.0E-3) {
                // (all of it bends in one upright plane, so its throat is always on the side it bends over to)
                double along = d.x * out.x + d.z * out.z;
                m.push();
                m.translate(was.x, was.y, was.z);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(way));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float)-Math.toDegrees(Math.atan2(d.y, along))));
                m.scale(1.0F, 1.0F, (float)((l + 0.25) / PIECE));
                turned(m, 4.0F);
                f.part("neck" + i).render(m, skin, light, OverlayTexture.DEFAULT_UV);
                m.pop();
            }
            was = p;
        }
        // the head looks where it goes; when she takes something, straight down
        float nod = state == 3 ? 78.0F : state == 5 ? 60.0F : 14.0F + MathHelper.sin(age * 0.06F) * 8.0F, tip = state == 2 ? MathHelper.sin(age * 0.09F) * 34.0F : 0.0F;
        m.push();
        m.translate(h.x, h.y, h.z);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(way + tip));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(nod));
        if (state == 3 && since > 9.0F || state == 4 && since < 26.0F) {
            // what she has taken
            Kit k = new Kit(m, light);
            k.push().move(0.0, 0.0, 6.2).turn('z', 16.0F).box("wood_honey", -2.0, -0.4, -1.4, 2.0, 0.4, 2.4).pop();
            k.draw(to);
            skin = to.getBuffer(RenderLayer.getEntityCutout(HERON));
        }
        turned(m, 4.0F);
        float gape = state == 3 && since < 9.0F ? 14.0F : state == 2 ? 2.0F + 2.0F * Math.max(0.0F, MathHelper.sin(age * 0.21F)) : 0.0F;
        f.part("head/beak_u").pitch = Creatures.rad(-gape);
        f.part("head/beak_d").pitch = Creatures.rad(gape);
        boolean shut = state == 5 && since > 30.0F;
        f.part("head/lids").visible = shut;
        f.part("head").render(m, skin, light, OverlayTexture.DEFAULT_UV);
        if (!shut) {
            f.part("head").render(m, to.getBuffer(RenderLayer.getEyes(HERON_GLOW)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        }
        m.pop();
    }

    // ------------------------------------------------------------------ he who lives where water goes out
    private static final int SLICES = 22;
    private static final float LONG = 24.0F;

    /** How high and how wide he is at so much of his length, from the tip of the snout to the root of the tail. */
    private static float[] girth(float t) {
        float body = t < 0.26F ? (float)Math.pow(t / 0.26F, 0.62) : t < 0.60F ? 1.0F : 1.0F - 0.74F * (float)Math.pow((t - 0.60F) / 0.40F, 1.3);
        float flat = t < 0.24F ? 0.62F + 0.38F * t / 0.24F : 1.0F;
        return new float[]{(0.34F + 2.1F * body) * flat, 0.30F + 1.42F * body};
    }

    /** How far to the side he is just there, as he swims. */
    private static float bent(float t, float swing) {
        return MathHelper.sin(swing * 0.55F - t * 5.2F) * (0.1F + t * t * 1.9F);
    }

    /** Seen from above he is a shadow as long as the carpet: through the water one would hardly make him out, so it is laid on the water once that has been drawn. */
    static void shadow(WorldRenderContext ctx) {
        if (Abroad.dread() != Dread.WATER) {
            return;
        }
        Vec3d eye = ctx.camera().getPos();
        float delta = ctx.tickDelta();
        for (Entity of : ctx.world().getEntities()) {
            if (!(of instanceof DreadEntity e) || e.kind() != Dread.WATER) {
                continue;
            }
            float since = Math.max(0.0F, e.age + delta - e.since), there = e.state() == 4 ? MathHelper.clamp(1.0F - since / 60.0F, 0.0F, 1.0F) : 1.0F, dark = (e.state() == 1 ? 0.60F : 0.76F) * there;
            if (dark < 0.02F) {
                continue;
            }
            float yaw = MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw()) * 0.017453292F, sin = MathHelper.sin(yaw), cos = MathHelper.cos(yaw), swing = MathHelper.lerp(delta, e.swingWas, e.swing);
            Vec3d at = e.getLerpedPos(delta);
            BufferBuilder b = Tessellator.getInstance().getBuffer();
            Matrix4f p = ctx.matrixStack().peek().getPositionMatrix();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            float[] was = null;
            for (int i = 0; i <= SLICES + 2; i++) {
                // (the last two are his tail fin)
                float t = i / (float)SLICES, wide = i > SLICES ? 0.5F + (i - SLICES) * 0.3F : girth(t)[1] * 1.1F, z = LONG * 0.42F - t * LONG, x = bent(t, swing);
                double wx = at.x + x * cos - z * sin, wz = at.z + x * sin + z * cos;
                float y = surface(ctx.world(), wx, at.y, wz);
                float[] now = Float.isNaN(y) ? null : new float[]{(float)(wx - eye.x), (float)(y - eye.y) + 0.03F, (float)(wz - eye.z), wide, i == 0 || i == SLICES + 2 ? 0.0F : dark};
                if (now != null && was != null && now[1] < 0.0F) {
                    // three strips side by side: dark along the middle, and nothing at the edges
                    float[] across = {-1.7F, -0.62F, 0.62F, 1.7F};
                    for (int k = 0; k < 3; k++) {
                        float a0 = k == 0 ? 0.0F : 1.0F, a1 = k == 2 ? 0.0F : 1.0F, l = across[k], r = across[k + 1];
                        b.vertex(p, was[0] + l * was[3] * cos, was[1], was[2] + l * was[3] * sin).color(0.004F, 0.016F, 0.035F, was[4] * a0).next();
                        b.vertex(p, was[0] + r * was[3] * cos, was[1], was[2] + r * was[3] * sin).color(0.004F, 0.016F, 0.035F, was[4] * a1).next();
                        b.vertex(p, now[0] + r * now[3] * cos, now[1], now[2] + r * now[3] * sin).color(0.004F, 0.016F, 0.035F, now[4] * a1).next();
                        b.vertex(p, now[0] + l * now[3] * cos, now[1], now[2] + l * now[3] * sin).color(0.004F, 0.016F, 0.035F, now[4] * a0).next();
                    }
                }
                was = now;
            }
            Tessellator.getInstance().draw();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
        }
    }

    /** How high the water stands over a spot, or nothing where there is none. */
    private static float surface(ClientWorld world, double x, double y, double z) {
        BlockPos at = BlockPos.ofFloored(x, y + 0.5, z);
        float top = Float.NaN;
        for (int i = 0; i < 5; i++) {
            FluidState f = world.getFluidState(at);
            if (!f.isEmpty()) {
                top = at.getY() + f.getHeight(world, at);
            } else if (i > 0) {
                break;
            }
            at = at.up();
        }
        return top;
    }

    /** Where along him each length of him begins; his head is before the first of them, his tail behind the last. */
    private static final float[] JOINTS = {0.24F, 0.40F, 0.56F, 0.72F, 0.86F, 1.0F};

    /** One length of him from here to there, as he is bent just then. */
    private static void bends(ModelPart part, float at, float from, float to, float swing) {
        float x0 = bent(from, swing), x1 = bent(to, swing);
        part.pivotX = bent(at, swing) * 4.0F;
        part.pivotZ = (at - 0.42F) * LONG * 4.0F;
        part.yaw = (float)MathHelper.atan2(x1 - x0, (to - from) * LONG);
    }

    private void pike(MatrixStack m, VertexConsumerProvider to, int light, int state, float since, float age, float swing) {
        float gape = state == 3 && since < 16.0F ? MathHelper.sin(Math.min(1.0F, since / 8.0F) * 3.14F) : state == 2 ? 0.30F : 0.06F + 0.04F * MathHelper.sin(age * 0.1F), gone = state == 4 ? MathHelper.clamp(1.0F - since / 60.0F, 0.0F, 1.0F) : 1.0F;
        if (gone <= 0.01F) {
            return;
        }
        m.push();
        m.scale(gone, gone, gone);
        m.translate(0.0, 1.0, 0.0);
        turned(m, 4.0F);
        Look.Form f = this.pike.rest();
        bends(f.part("head"), JOINTS[0], 0.0F, JOINTS[0], swing);
        f.part("head/jaw").pitch = 0.62F * gape;
        for (int i = 0; i + 1 < JOINTS.length; i++) {
            bends(f.part("seg" + i), JOINTS[i], JOINTS[i], JOINTS[i + 1], swing);
        }
        bends(f.part("tail"), 1.0F, JOINTS[4], 1.0F, swing);
        f.part("tail").yaw += MathHelper.sin(swing * 0.55F - 6.3F) * 0.55F;
        float flap = MathHelper.sin(age * 0.18F) * 0.30F;
        f.part("seg0/fin_l").roll += flap;
        f.part("seg0/fin_r").roll -= flap;
        f.draw(m, to, PIKE, light, OverlayTexture.DEFAULT_UV);
        f.draw(m, to.getBuffer(RenderLayer.getEyes(PIKE_GLOW)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, 0.8F, 0.8F, 0.8F, 1.0F);
        m.pop();
    }

    // ------------------------------------------------------------------ he who comes with the thunder
    private void lug(MatrixStack m, VertexConsumerProvider to, float seen, float age, int near, float recoil) {
        float a = MathHelper.clamp(seen * 1.4F, 0.0F, 1.0F), lean = Math.min(1.0F, near / 8.0F) * 16.0F - recoil * 14.0F;
        m.push();
        turned(m, 8.0F);
        m.translate(0.0F, -1.5F, 0.0F);
        Look.Form f = this.lug.rest();
        // (his boots stand on the floor whatever the rest of him does: he leans from the floor up)
        ModelPart coat = f.part("coat"), hood = f.part("coat/hood");
        float by = Creatures.rad(lean * 0.4F);
        coat.pitch = by;
        coat.pivotY = 24.0F - 24.0F * MathHelper.cos(by);
        coat.pivotZ = -24.0F * MathHelper.sin(by);
        // the arms: too long, and what he does with them one does not see till the next flash
        for (int s = -1; s <= 1; s += 2) {
            ModelPart arm = f.part("coat/arm_" + (s > 0 ? "l" : "r"));
            arm.roll = Creatures.rad(-s * (9.0F + near * 0.6F));
            arm.pitch = Creatures.rad(-10.0F - near * 7.0F - (s > 0 ? 8.0F : 0.0F));
        }
        hood.pitch = Creatures.rad(12.0F + lean);
        hood.roll = Creatures.rad(MathHelper.sin(near * 2.3F) * 10.0F);
        f.draw(m, to.getBuffer(RenderLayer.getEntityTranslucent(LUG)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, a);
        m.pop();
    }

    // ------------------------------------------------------------------ she near whom nothing is to be heard
    private void hush(MatrixStack m, VertexConsumerProvider to, int light, int state, float since, float age, float swing) {
        if (state == 3 || state == 4) {
            return;
        }
        float gone = state == 5 ? MathHelper.clamp(1.0F - since / 50.0F, 0.0F, 1.0F) : 1.0F;
        if (gone <= 0.02F) {
            return;
        }
        boolean lies = state == 1 || state == 2;
        m.push();
        m.scale(gone, gone, gone);
        // flakes of cotton come off her, and fall as if there were no hurry
        float high = lies ? 3.4F : 7.6F;
        VertexConsumer c = to.getBuffer(RenderLayer.getEntityCutoutNoCull(HUSH));
        for (int i = 0; i < 9; i++) {
            float t = (age * 0.006F + i / 9.0F) % 1.0F, turn = i * 2.4F + age * 0.012F, r = 1.5F + i % 3 * 0.7F, h = 0.125F;
            m.push();
            m.translate(MathHelper.cos(turn) * r, high * (1.0F - t), MathHelper.sin(turn) * r);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn * 80.0F));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.sin(age * 0.05F + i * 1.7F) * 50.0F));
            MatrixStack.Entry e = m.peek();
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), -h, h, 0.0F, FLAKE, FLAKE, 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, 0.0F, 1.0F, 0.0F);
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), -h, -h, 0.0F, FLAKE, 1.0F, 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, 0.0F, 1.0F, 0.0F);
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), h, -h, 0.0F, 1.0F, 1.0F, 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, 0.0F, 1.0F, 0.0F);
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), h, h, 0.0F, 1.0F, FLAKE, 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, 0.0F, 1.0F, 0.0F);
            m.pop();
        }
        turned(m, 4.0F);
        m.translate(0.0F, -1.5F, 0.0F);
        Look.Form f = this.hush.rest();
        ModelPart up = f.part("stands"), down = f.part("lies"), head = f.part("head");
        up.visible = !lies;
        down.visible = lies;
        float breath = MathHelper.sin(age * 0.045F), drift = MathHelper.sin(swing * 0.5F) * 0.12F;
        if (lies) {
            // she lies on something, and has laid her cheek on it
            float laid = Math.min(1.0F, since / 14.0F), tall = 1.0F + (1.0F - laid) * 1.6F;
            down.pivotY = 24.0F * (1.0F - tall);
            down.yScale = tall + 0.02F * breath;
            head.pivotX = 2.2F * laid;
            head.pivotY = 24.0F - 7.5F * tall - 1.5F - 0.24F * breath;
            head.pivotZ = -4.0F;
            head.roll = Creatures.rad(66.0F * laid);
        } else {
            // she stands, or goes without a step to be seen: a long shirt of felt, a shawl of cotton wool over her head, and a finger where there might be a mouth
            m.translate(0.0F, -(0.5F + 0.2F * breath) / 16.0F, 0.0F);
            up.roll = head.roll = Creatures.rad(MathHelper.sin(age * 0.031F) * 1.8F);
            f.part("stands/arm_r").roll += Creatures.rad(breath * 1.2F);
            f.part("stands/arm_r").pitch = -drift * 0.5F;
            f.part("stands/robe").pitch = drift * 0.10F;
            head.pitch = Creatures.rad(5.0F + breath);
            head.roll += Creatures.rad(MathHelper.sin(age * 0.027F) * 5.0F);
        }
        f.draw(m, to, HUSH, light, OverlayTexture.DEFAULT_UV);
        m.pop();
    }

    /** Where in her picture the white spot begins that flakes are drawn with. */
    private static final float FLAKE = 126.0F / 128.0F;

    @Override
    public Identifier getTexture(DreadEntity e) {
        return PIKE;
    }
}
