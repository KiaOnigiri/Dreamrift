package com.windykindy49.dreamrift.deep.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.client.model.BellModel;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Matrix4f;

/** The bell: its hull, then its panes; what stands on its shelf; its arm as far out as it reaches; and the beam of its lantern, which is laid over the water last of all. */
final class BellRenderer extends EntityRenderer<BellEntity> {
    private static final Identifier SKIN = DeepClient.picture("entity/deep/bell"), GLOW = DeepClient.picture("entity/deep/bell_glow");
    private static final int CELLS = 14;
    private static final double BAR = 14.0 / 16.0;
    /** The beams to be drawn in this frame: from where, which way, how long. */
    private static final List<double[]> BEAMS = new ArrayList<>();
    private final BellModel model;

    BellRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.model = new BellModel(context.getPart(BellModel.LAYER));
        this.shadowRadius = 0.0F;
    }

    @Override
    public Identifier getTexture(BellEntity entity) {
        return SKIN;
    }

    @Override
    public void render(BellEntity bell, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
        int parts = bell.parts();
        float turn = bell.getYaw(), sway = DeepSky.swaying() ? MathHelper.lerp(delta, bell.prevSway, bell.sway) : 0.0F, t = bell.age + delta;
        Vec3d beam = bell.beam(delta);
        float by = (float)Math.toDegrees(Math.atan2(-beam.x, beam.z)), bp = (float)-Math.toDegrees(Math.asin(MathHelper.clamp(beam.y, -1.0, 1.0)));
        this.model.parts(parts);
        this.model.pose(MathHelper.lerp(delta, bell.prevLever, bell.lever), MathHelper.lerp(delta, bell.prevScrew, bell.screw), MathHelper.lerp(delta, bell.prevRun, bell.run), MathHelper.wrapDegrees(by - turn) * 0.017453292F, bp * 0.017453292F);
        this.model.listens(bell.listens() ? t * 0.05F : 0.0F);
        light = Math.max(light & 0xFFFF, 0xB0) | light & 0xFFFF0000;
        matrices.push();
        // it hangs from the gland over its dome, and leans about it as it goes
        matrices.translate(0.0F, 4.7F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.sin(t * 0.045F) * sway * 0.9F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.cos(t * 0.038F) * sway * 0.9F));
        matrices.translate(0.0F, -4.7F, 0.0F);
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - turn));
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0F, -1.5F, 0.0F);
        this.model.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV, false, 1.0F, 1.0F, 1.0F, 1.0F);
        VertexConsumer glow = to.getBuffer(RenderLayer.getEyes(GLOW));
        boolean dark = bell.has(Diver.LANTERN) && !bell.lit();
        if (dark) {
            this.model.parts(parts & ~Diver.LANTERN);
        }
        this.model.render(matrices, glow, 0xF000F0, OverlayTexture.DEFAULT_UV, false, 1.0F, 1.0F, 1.0F, 1.0F);
        this.model.parts(parts);
        this.shelf(bell, matrices, to, light);
        matrices.pop();
        if (bell.has(Diver.ARM)) {
            this.arm(bell, delta, turn, matrices, to, light);
        }
        if (bell.has(Diver.HARPOON)) {
            this.gun(bell, delta, matrices, to, light);
        }
        Reflection.draw(bell, delta, matrices, to);
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - turn));
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0F, -1.5F, 0.0F);
        this.model.render(matrices, to.getBuffer(RenderLayer.getEntityTranslucentCull(SKIN)), light, OverlayTexture.DEFAULT_UV, true, 1.0F, 1.0F, 1.0F, 1.0F);
        matrices.pop();
        matrices.pop();
        if (bell.lit()) {
            double a = Math.toRadians(turn), x = MathHelper.lerp(delta, bell.prevX, bell.getX()) - Math.sin(a) * 2.06 + beam.x * 0.44, y = MathHelper.lerp(delta, bell.prevY, bell.getY()) + 4.06 + beam.y * 0.44,
                z = MathHelper.lerp(delta, bell.prevZ, bell.getZ()) + Math.cos(a) * 2.06 + beam.z * 0.44;
            Vec3d from = new Vec3d(x, y, z);
            HitResult hit = bell.getWorld().raycast(new RaycastContext(from, from.add(beam.multiply(BellEntity.LIGHTS)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, bell));
            // (in the Silence it gives out a few steps away, as all light does)
            double far = MathHelper.lerp(DeepSky.hush(), BellEntity.LIGHTS, DeepSky.DARK_AT - 1.0);
            BEAMS.add(new double[]{x, y, z, beam.x, beam.y, beam.z, hit.getType() == HitResult.Type.MISS ? far : Math.min(far, hit.getPos().distanceTo(from))});
        }
        super.render(bell, yaw, delta, matrices, to, light);
    }

    /** What stands on the shelf: two photographs on each of its three boards. */
    private void shelf(BellEntity bell, MatrixStack matrices, VertexConsumerProvider to, int light) {
        int[] photos = bell.photos(), faded = bell.faded();
        boolean boards = bell.has(Diver.SHELF);
        for (int i = 0; i < Math.min(photos.length, Diver.SLOTS); i++) {
            int side = 3 + (i < 2 ? 1 : i < 4 ? 0 : 2);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(side * (float)Math.PI / 4.0F));
            if (boards) {
                matrices.translate((i % 2 == 0 ? -4.4F : 4.4F) / 16.0F, (24.0F - 39.1F) / 16.0F, -22.4F / 16.0F);
            } else {
                // without boards for them they hang on the glass by a drop of wax
                matrices.translate((i % 2 == 0 ? -5.0F : 5.0F) / 16.0F, (24.0F - 38.0F) / 16.0F, -25.1F / 16.0F);
            }
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(boards ? 172.0F : 180.0F));
            PhotoLab.lay(matrices, to, photos[i], i < faded.length ? faded[i] / 100.0F : 0.0F, light, -4.0F / 16.0F, -3.0F / 16.0F, 4.0F / 16.0F, 3.0F / 16.0F, 0.0F);
            matrices.pop();
        }
    }

    /** The gun runs round the bell on its rail to the side one looks to; while the harpoon is out it stays turned to that. */
    private void gun(BellEntity bell, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
        Vec3d at = bell.getLerpedPos(delta), look = bell.aims(delta);
        com.windykindy49.dreamrift.deep.entity.HarpoonEntity out = bell.harpoon();
        Vec3d goal = out != null ? out.getLerpedPos(delta).add(0.0, out.getHeight() / 2.0, 0.0) : at.add(0.0, 3.3, 0.0).add(look.multiply(20.0)), from = bell.gun(goal, delta), way = goal.subtract(from).normalize();
        matrices.push();
        matrices.translate(from.x - at.x, from.y - at.y, from.z - at.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(-way.x, -way.z)));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation((float)Math.asin(MathHelper.clamp(way.y, -1.0, 1.0))));
        matrices.scale(1.0F, -1.0F, 1.0F);
        this.model.gun(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }

    private void arm(BellEntity bell, float delta, float turn, MatrixStack matrices, VertexConsumerProvider to, int light) {
        double a = Math.toRadians(turn), lx = Math.cos(a), lz = Math.sin(a);
        Vec3d at = new Vec3d(lx * 2.3, 0.75, lz * 2.3), tip = at.add(lx * 0.75, -0.12, lz * 0.75);
        float t = bell.arm() == 0 ? 0.0F : MathHelper.lerp(delta, bell.prevArming, bell.arming), open = 0.25F;
        if (t > 0.0F) {
            float k = MathHelper.sin(MathHelper.clamp(t / BellEntity.ARM_TAKES, 0.0F, 1.0F) * (float)Math.PI);
            BlockPos p = bell.armAt();
            Vec3d goal = new Vec3d(p.getX() + 0.5 - bell.getX(), p.getY() + 0.5 - bell.getY(), p.getZ() + 0.5 - bell.getZ());
            tip = tip.lerp(goal, k * k * (3.0F - 2.0F * k));
            open = t < BellEntity.ARM_TAKES / 2.0F ? 0.25F + 0.75F * k : 0.0F;
        }
        Vec3d d = tip.subtract(at);
        double far = d.length(), cell = far / CELLS;
        float spread = (float)Math.asin(MathHelper.clamp(cell / BAR, 0.04, 0.98));
        matrices.push();
        matrices.translate(at.x, at.y, at.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(d.x, d.z)));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation((float)-Math.asin(MathHelper.clamp(d.y / Math.max(1.0E-4, far), -1.0, 1.0))));
        VertexConsumer v = to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
        for (int i = 0; i < CELLS; i++) {
            matrices.push();
            matrices.translate(0.0, 0.0, cell * (i + 0.5));
            this.model.tongs(matrices, v, light, OverlayTexture.DEFAULT_UV, spread);
            matrices.pop();
        }
        matrices.translate(0.0, 0.0, far);
        this.model.claw(matrices, v, light, OverlayTexture.DEFAULT_UV, open);
        matrices.pop();
    }

    /** The light of the lanterns in the water. */
    static void beams(MatrixStack matrices, Vec3d cam) {
        if (BEAMS.isEmpty()) {
            return;
        }
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        Matrix4f m = matrices.peek().getPositionMatrix();
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (double[] b : BEAMS) {
            Vec3d way = new Vec3d(b[3], b[4], b[5]), side = way.crossProduct(Math.abs(way.y) > 0.98 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0)).normalize(), up = side.crossProduct(way);
            double x = b[0] - cam.x, y = b[1] - cam.y, z = b[2] - cam.z;
            // from within the beam one hardly sees it
            Vec3d eye = new Vec3d(-x, -y, -z);
            double along = MathHelper.clamp(eye.dotProduct(way), 0.0, b[6]), off = eye.subtract(way.multiply(along)).length();
            float strong = (float)MathHelper.clamp((off - 0.4) / 2.2, 0.25, 1.0);
            int n = 14, cuts = 6;
            for (int shell = 0; shell < 3; shell++) {
                double wide = (0.30 + 0.70 * shell / 2.0);
                float a0 = strong * (shell == 0 ? 0.13F : shell == 1 ? 0.075F : 0.045F);
                for (int c = 0; c < cuts; c++) {
                    double f0 = b[6] * c / cuts, f1 = b[6] * (c + 1) / cuts, r0 = (0.26 + f0 * 0.17) * wide, r1 = (0.26 + f1 * 0.17) * wide;
                    float g0 = a0 * (float)Math.pow(1.0 - f0 / (BellEntity.LIGHTS + 1.0), 1.5), g1 = a0 * (float)Math.pow(1.0 - f1 / (BellEntity.LIGHTS + 1.0), 1.5);
                    for (int i = 0; i < n; i++) {
                        double p0 = i * Math.PI * 2.0 / n, p1 = (i + 1) * Math.PI * 2.0 / n;
                        put(buf, m, x, y, z, way, side, up, f0, r0, p0, g0);
                        put(buf, m, x, y, z, way, side, up, f1, r1, p0, g1);
                        put(buf, m, x, y, z, way, side, up, f1, r1, p1, g1);
                        put(buf, m, x, y, z, way, side, up, f0, r0, p1, g0);
                    }
                }
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        BEAMS.clear();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    private static void put(BufferBuilder buf, Matrix4f m, double x, double y, double z, Vec3d way, Vec3d side, Vec3d up, double f, double r, double p, float a) {
        double c = Math.cos(p) * r, s = Math.sin(p) * r;
        buf.vertex(m, (float)(x + way.x * f + side.x * c + up.x * s), (float)(y + way.y * f + side.y * c + up.y * s), (float)(z + way.z * f + side.z * c + up.z * s)).color(1.0F, 0.90F, 0.62F, a).next();
    }
}
