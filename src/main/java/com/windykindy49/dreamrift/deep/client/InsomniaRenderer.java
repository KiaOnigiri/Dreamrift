package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.client.model.InsomniaModel;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import com.windykindy49.dreamrift.deep.vigil.Rig;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Insomnia as one sees her: the moth with her eyes, each of which looks at the one who looks; the lamp of her belly; and when a wing gazes, the thin lines that go out from them and meet in one spot. */
final class InsomniaRenderer extends EntityRenderer<InsomniaEntity> {
    private static final Identifier SKIN = DeepClient.picture("entity/deep/insomnia"), GLOW = DeepClient.picture("entity/deep/insomnia_glow");
    private final InsomniaModel model;
    private final InsomniaModel.Moment now = new InsomniaModel.Moment();

    InsomniaRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.model = new InsomniaModel(context.getPart(InsomniaModel.LAYER));
    }

    @Override
    public Identifier getTexture(InsomniaEntity she) {
        return SKIN;
    }

    @Override
    public boolean shouldRender(InsomniaEntity she, Frustum frustum, double x, double y, double z) {
        return she.shouldRender(she.squaredDistanceTo(x, y, z));
    }

    @Override
    protected boolean hasLabel(InsomniaEntity she) {
        return false;
    }

    @Override
    public void render(InsomniaEntity she, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
        InsomniaModel.Moment m = this.now;
        m.state = she.state();
        m.was = she.was();
        m.t = she.since() + delta;
        m.clock = (she.getWorld().getTime() & 0xFFFFFL) + delta;
        m.wing = she.wing();
        m.own = MathHelper.lerp(delta, she.prevOwn, she.own);
        m.stares = MathHelper.lerp(delta, she.prevStares, she.stares);
        m.flinches = MathHelper.lerp(delta, she.prevFlinches, she.flinches);
        for (int i = 0; i < Rig.EYES_ALL; i++) {
            m.shut[i] = MathHelper.lerp(delta, she.prevShut[i], she.shut[i]);
        }
        Quaternionf q = new Quaternionf(she.prevTurn).slerp(she.turn, delta);
        Vec3d middle = she.getLerpedPos(delta).add(0.0, InsomniaEntity.HALF, 0.0);
        Entity whom = she.looks();
        if (m.state == Rig.GAZE && m.t < Rig.STRIKES + 6) {
            m.at.set(Rig.model(q, she.mark().subtract(middle)));
        } else if (whom != null) {
            m.at.set(Rig.model(q, whom.getLerpedPos(delta).add(0.0, whom.getStandingEyeHeight(), 0.0).subtract(middle)));
        } else {
            m.at.set(0.0F, 30.0F, -160.0F);
        }
        matrices.push();
        matrices.translate(0.0, InsomniaEntity.HALF, 0.0);
        matrices.multiply(q);
        matrices.scale(-1.0F, -1.0F, 1.0F);
        // when she has folded her wings she grows small, as everything does one has slept over
        float small = m.state == Rig.FOLDS ? MathHelper.clamp((m.t - 84.0F) / 40.0F, 0.0F, 1.0F) : 0.0F;
        if (small > 0.0F) {
            float s = 1.0F - 0.86F * small * small * (3.0F - 2.0F * small);
            matrices.scale(s, s, s);
        }
        this.model.pose(m);
        matrices.push();
        matrices.scale(InsomniaModel.LARGE, InsomniaModel.LARGE, InsomniaModel.LARGE);
        // her lamp lights her own fur a little, wherever she is
        int l = Math.max(light & 0xFFFF, 0x90) | light & 0xFFFF0000;
        this.model.root().render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), l, OverlayTexture.getUv(0.0F, she.hurtTime > 0), 1.0F, 1.0F, 1.0F, 1.0F);
        float lamp = (0.86F + 0.07F * MathHelper.sin(m.clock * 0.11F) + 0.07F * MathHelper.sin(m.clock * 0.37F)) * (1.0F - 0.8F * MathHelper.clamp(m.state == Rig.LAST ? she.calms() : m.state == Rig.FOLDS ? 1.0F : m.state == Rig.DREAMS ? 0.6F : 0.0F, 0.0F, 1.0F));
        this.model.root().render(matrices, to.getBuffer(RenderLayer.getEyes(GLOW)), 0xF000F0, OverlayTexture.DEFAULT_UV, lamp, lamp, lamp, 1.0F);
        matrices.pop();
        matrices.pop();
        if (m.state == Rig.GAZE) {
            this.gazes(she, q, middle, delta, matrices, to.getBuffer(RenderLayer.getLightning()));
        }
        super.render(she, yaw, delta, matrices, to, light);
    }

    /** From every open eye of the wing that gazes there goes a line to the spot where it will be hot. They come one by one; and then for a moment they are one beam. */
    private void gazes(InsomniaEntity she, Quaternionf q, Vec3d middle, float delta, MatrixStack matrices, VertexConsumer b) {
        InsomniaModel.Moment m = this.now;
        float t = m.t, flash = t < Rig.STRIKES ? 0.0F : MathHelper.clamp(1.0F - (t - Rig.STRIKES) / 9.0F, 0.0F, 1.0F);
        if (t < 8.0F || t > Rig.STRIKES + 9.0F) {
            return;
        }
        Vector3f[] eyes = Rig.eyes(Rig.pose(m.state, m.t, m.was, m.clock, m.wing));
        Matrix4f at = matrices.peek().getPositionMatrix();
        Vec3d here = she.getLerpedPos(delta), spot = she.mark().subtract(she.getPos()).add(here).subtract(here), camera = this.dispatcher.camera.getPos().subtract(here);
        for (int i = 0; i < eyes.length; i += Rig.EACH) {
            float awake = 0.0F;
            for (int k = 0; k < Rig.EACH; k++) {
                awake += (1.0F - m.shut[i + k]) / Rig.EACH;
            }
            if (Rig.side(i) != m.wing || awake < 0.1F) {
                continue;
            }
            float come = MathHelper.clamp((t - 8.0F - i % Rig.SIDE * 0.42F) / 6.0F, 0.0F, 1.0F);
            if (come <= 0.0F) {
                continue;
            }
            Vec3d from = middle.add(Rig.world(q, eyes[i])).subtract(here), way = spot.subtract(from), end = from.add(way.multiply(come));
            Vec3d side = way.crossProduct(camera.subtract(from.add(end).multiply(0.5))).normalize();
            float wide = (0.05F + 0.16F * flash) * (0.4F + 0.6F * awake), a = 0.16F + 0.20F * MathHelper.clamp((t - 24.0F) / 14.0F, 0.0F, 1.0F) + 0.5F * flash;
            line(b, at, from, end, side, wide, a * 0.5F, a);
        }
        // and where they meet, a ring that draws together
        float near = MathHelper.clamp((t - 10.0F) / (Rig.STRIKES - 10.0F), 0.0F, 1.0F), r = 2.7F * (flash > 0.0F ? 1.0F + 0.4F * (1.0F - flash) : 1.6F - 0.6F * near), a = 0.10F + 0.40F * near;
        ring(b, at, spot, camera, r, 0.10F + 0.5F * flash, flash > 0.0F ? flash : a);
        ring(b, at, spot, camera, 2.7F * near, 0.05F, a * 0.7F);
    }

    private static void line(VertexConsumer b, Matrix4f m, Vec3d p, Vec3d q, Vec3d side, float wide, float a0, float a1) {
        for (int k = 0; k < 2; k++) {
            float s = k == 0 ? wide : -wide;
            b.vertex(m, (float)(p.x - side.x * s), (float)(p.y - side.y * s), (float)(p.z - side.z * s)).color(0.72F, 0.97F, 1.0F, a0).next();
            b.vertex(m, (float)(p.x + side.x * s), (float)(p.y + side.y * s), (float)(p.z + side.z * s)).color(0.72F, 0.97F, 1.0F, a0).next();
            b.vertex(m, (float)(q.x + side.x * s), (float)(q.y + side.y * s), (float)(q.z + side.z * s)).color(0.86F, 1.0F, 1.0F, a1).next();
            b.vertex(m, (float)(q.x - side.x * s), (float)(q.y - side.y * s), (float)(q.z - side.z * s)).color(0.86F, 1.0F, 1.0F, a1).next();
        }
    }

    private static void ring(VertexConsumer b, Matrix4f m, Vec3d at, Vec3d camera, float r, float wide, float a) {
        Vec3d f = camera.subtract(at).normalize(), x = f.crossProduct(new Vec3d(0.0, 1.0, 0.0));
        x = x.lengthSquared() < 1.0E-4 ? new Vec3d(1.0, 0.0, 0.0) : x.normalize();
        Vec3d y = x.crossProduct(f);
        int n = 28;
        for (int i = 0; i < n; i++) {
            double p = i * Math.PI * 2.0 / n, q = (i + 1) * Math.PI * 2.0 / n;
            Vec3d u = x.multiply(Math.cos(p)).add(y.multiply(Math.sin(p))), v = x.multiply(Math.cos(q)).add(y.multiply(Math.sin(q)));
            Vec3d a0 = at.add(u.multiply(r)), a1 = at.add(u.multiply(r + wide)), b1 = at.add(v.multiply(r + wide)), b0 = at.add(v.multiply(r));
            for (Vec3d[] o : new Vec3d[][]{{a0, a1, b1, b0}, {b0, b1, a1, a0}}) {
                for (Vec3d c : o) {
                    b.vertex(m, (float)c.x, (float)c.y, (float)c.z).color(0.78F, 0.98F, 1.0F, a).next();
                }
            }
        }
    }
}
