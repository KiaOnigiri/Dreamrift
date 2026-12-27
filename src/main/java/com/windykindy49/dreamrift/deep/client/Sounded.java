package com.windykindy49.dreamrift.deep.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepBuild;
import com.windykindy49.dreamrift.deep.Sounding;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** What the sounder of the bell draws upon its glass besides the living, whom the server tells of: the things on the ground that are too big for one's hands. */
final class Sounded {
    private Sounded() {
    }

    static void render(WorldRenderContext context) {
        BellEntity bell = DeepClient.bell();
        if (bell == null || !bell.listens() || !Deep.is(context.world())) {
            return;
        }
        Vec3d cam = context.camera().getPos(), mid = bell.getPos();
        float beat = (DeepClient.age + context.tickDelta()) % BellEntity.CALLS / BellEntity.CALLS;
        BufferBuilder buf = null;
        for (int layer = 0; layer < DeepBuild.FIND_LAYERS; layer++) {
            for (int i = 0; i < DeepBuild.FINDS; i++) {
                int[] f = DeepBuild.find(DeepClient.seed, layer, i);
                BlockPos p = new BlockPos(DeepClient.oceanX + f[0], f[2] + 1, 8 + f[1]);
                double far = Math.sqrt(p.getSquaredDistance(mid));
                if (far > BellEntity.HEARS || !(context.world().getBlockState(p).getBlock() instanceof DeepBlocks.Find)) {
                    continue;
                }
                // it lights up as the call gets there, and dies down till the next
                float t = beat - (float)(far / BellEntity.HEARS) * 0.25F, a = t < 0.0F ? 0.0F : MathHelper.clamp(1.0F - t * 1.25F, 0.0F, 1.0F);
                if (a < 0.02F) {
                    continue;
                }
                if (buf == null) {
                    RenderSystem.disableDepthTest();
                    RenderSystem.depthMask(false);
                    RenderSystem.disableCull();
                    RenderSystem.enableBlend();
                    RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
                    RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                    RenderSystem.lineWidth(3.0F);
                    buf = Tessellator.getInstance().getBuffer();
                    buf.begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
                }
                int c = Sounding.THING;
                Box box = context.world().getBlockState(p).getOutlineShape(context.world(), p).isEmpty() ? new Box(BlockPos.ORIGIN) : context.world().getBlockState(p).getOutlineShape(context.world(), p).getBoundingBox();
                WorldRenderer.drawBox(context.matrixStack(), buf, box.offset(p).offset(-cam.x, -cam.y, -cam.z), (c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F, a);
            }
        }
        if (buf != null) {
            // (what lies behind the haze is not to be lost in it: that is what one has a sounder for)
            float start = RenderSystem.getShaderFogStart();
            RenderSystem.setShaderFogStart(Float.MAX_VALUE);
            BufferRenderer.drawWithGlobalProgram(buf.end());
            RenderSystem.setShaderFogStart(start);
            RenderSystem.lineWidth(1.0F);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }
}
