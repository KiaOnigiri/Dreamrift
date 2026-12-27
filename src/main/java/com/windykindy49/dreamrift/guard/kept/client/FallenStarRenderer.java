package com.windykindy49.dreamrift.guard.kept.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.kept.FallenStar;
import com.windykindy49.dreamrift.guard.kept.FallenStarEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** A star that has fallen: first a light that comes down across the sky with lumps of light behind it, then what lies in the crater. */
final class FallenStarRenderer extends EntityRenderer<FallenStarEntity> {
    private static final Identifier HOT = Dreamrift.id("textures/entity/guard/fallen_star.png"), COLD = Dreamrift.id("textures/entity/guard/fallen_star_cold.png"), WHITE = Dreamrift.id("textures/entity/guard/star_trail.png");
    private static final int FULL = 0xF000F0;
    /** From how far away it comes, in blocks, how steeply, and how many lumps of light there are behind it. */
    private static final double FAR = 210.0, STEEP = Math.toRadians(41.0);
    private static final int TRAIL = 15;
    /** What they are dyed: white gold by the star, violet where they go out. */
    private static final int[] DYES = {0xFFF6CE, 0xFFE58C, 0xFFC44E, 0xF08C3C, 0xB85A78, 0x7A54B8};
    private final FallenStarModel star;
    private final ModelPart lump;

    FallenStarRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.star = new FallenStarModel(context.getPart(FallenStarModel.LAYER));
        this.lump = context.getPart(FallenStarModel.TRAIL).getChild("lump");
        this.shadowRadius = 0.0F;
    }

    @Override
    public Identifier getTexture(FallenStarEntity e) {
        return e.state() == FallenStarEntity.COLD ? COLD : HOT;
    }

    @Override
    public void render(FallenStarEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
        if (e.state() == FallenStarEntity.FALLING) {
            this.falls(e, delta, m, to);
            return;
        }
        boolean hot = e.state() == FallenStarEntity.HOT;
        float t = e.age + delta, blow = Math.max(0.0F, 1.0F - (e.struck + delta) / 7.0F);
        m.push();
        // (it lies as it fell, one arm in the ground; and it starts when something is broken off it)
        m.translate(MathHelper.sin(t * 2.9F) * 0.035F * blow, 0.52, MathHelper.cos(t * 2.3F) * 0.035F * blow);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-e.getYaw()));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(24.0F));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(17.0F));
        m.scale(1.0F, -1.0F, -1.0F);
        this.star.has(e.parts());
        // hot, it glows as embers do: now a little more, now a little less
        float glow = hot ? 0.93F + 0.07F * MathHelper.sin(t * 0.13F) : 1.0F;
        int own = hot ? FULL : Math.max(light & 0xFFFF, 0xB0) | light & 0xFF0000;
        this.star.core.render(m, to.getBuffer(RenderLayer.getEntityCutoutNoCull(hot ? HOT : COLD)), own, OverlayTexture.DEFAULT_UV, 1.0F, glow, glow * glow, 1.0F);
        m.pop();
        super.render(e, yaw, delta, m, to, light);
    }

    /** As it comes down. It is drawn as near as things are seen, and as much smaller, so that it can be seen from its beginning however little of the world is. */
    private void falls(FallenStarEntity e, float delta, MatrixStack m, VertexConsumerProvider to) {
        float t = MathHelper.clamp((e.age + delta) / FallenStar.FALLS_FOR, 0.0F, 1.0F);
        double a = Math.toRadians(e.getYaw());
        Vec3d off = new Vec3d(Math.cos(a) * Math.cos(STEEP), Math.sin(STEEP), Math.sin(a) * Math.cos(STEEP));
        Vec3d end = new Vec3d(MathHelper.lerp(delta, e.lastRenderX, e.getX()), MathHelper.lerp(delta, e.lastRenderY, e.getY()) + 0.6, MathHelper.lerp(delta, e.lastRenderZ, e.getZ()));
        Vec3d eye = this.dispatcher.camera.getPos(), here = end.subtract(0.0, 0.6, 0.0).subtract(eye);
        double gone = FAR * t, far = FAR - gone, seen = Math.max(24.0, MinecraftClient.getInstance().gameRenderer.getViewDistance() * 0.62);
        for (int i = TRAIL; i >= 0; i--) {
            // (farther apart the farther back they are)
            double back = i == 0 ? 0.0 : 1.6 + i * 1.9 + i * i * 0.16;
            if (back > gone) {
                continue;
            }
            Vec3d at = end.add(off.multiply(far + back)).subtract(eye);
            double d = at.length(), k = d > seen ? seen / d : 1.0;
            Vec3d drawn = at.multiply(k).subtract(here);
            m.push();
            m.translate(drawn.x, drawn.y, drawn.z);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(e.getYaw() * -1.0F));
            if (i == 0) {
                m.scale((float)k * 2.4F, (float)k * 2.4F, (float)k * 2.4F);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((e.age + delta) * 23.0F));
                this.star.has(12);
                this.star.core.render(m, to.getBuffer(RenderLayer.getEntityCutoutNoCull(HOT)), FULL, OverlayTexture.DEFAULT_UV);
            } else {
                float left = 1.0F - i / (TRAIL + 1.0F), size = (float)k * (0.7F + 3.0F * left);
                int dye = DYES[Math.min(DYES.length - 1, (int)((1.0F - left) * DYES.length))];
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * 31.0F));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(i * 47.0F));
                m.scale(size, size, size);
                this.lump.render(m, to.getBuffer(RenderLayer.getEntityTranslucentEmissive(WHITE)), FULL, OverlayTexture.DEFAULT_UV, (dye >> 16 & 255) / 255.0F, (dye >> 8 & 255) / 255.0F, (dye & 255) / 255.0F, 0.15F + 0.75F * left);
            }
            m.pop();
        }
    }
}
