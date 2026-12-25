package com.windykindy49.dreamrift.deep.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.Anchorage;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.entity.LooseDreamEntity;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The light of the Forest of Anchors. There is none there but what the dreams give off, each a little of its own: a window, a lighthouse, snow. Near by it is no more than a shine about the glass; from
 * afar it is all one sees of them, and from the Graveyard, over the edge of the shaft, there are hundreds of lights in the dark below, at every height, as over a town at night.
 */
final class Glows {
    private static final Identifier SHINE = Dreamrift.id("textures/environment/deep_spark.png");
    /** How far off a dream is seen by its light, in blocks, and how many squares of the Forest are reckoned in a tick. */
    private static final float REACH = 122.0F;
    private static final int SQUARES = 60, ACROSS = 24;
    /** What each shines like: the house, the tree, the boat, the bed, the lighthouse, the cat, the train, the mountain, and hers. */
    private static final int[] COLOURS = {0xFFD49A, 0xC8E8D0, 0xBCD8F0, 0xE0D4F4, 0xFFF0C4, 0xFFC890, 0xFFDCA8, 0xE8F4FF, 0xFFDFA6};

    private record Glow(BlockPos at, int kind, float phase) {
    }

    private static final List<Glow> ALL = new ArrayList<>();
    private static final List<Glow> LIT = new ArrayList<>();
    private static long of = Long.MIN_VALUE;
    private static int next;

    private Glows() {
    }

    static void leave() {
        ALL.clear();
        LIT.clear();
        of = Long.MIN_VALUE;
        next = 0;
    }

    /** The Forest of this ocean is reckoned a few squares at a time; and now and then it is looked over which of its dreams still hang there. */
    static void tick(MinecraftClient client) {
        if (!DeepClient.here() || client.world == null) {
            return;
        }
        long now = DeepClient.seed ^ DeepClient.oceanX;
        if (now != of) {
            leave();
            of = now;
        }
        int wide = ACROSS * 2 + 1;
        for (int i = 0; i < SQUARES && next < wide * wide; i++, next++) {
            Anchorage.Chain c = Anchorage.chain(DeepClient.seed, next % wide - ACROSS, next / wide - ACROSS);
            if (c != null && c.kind() >= 0) {
                ALL.add(new Glow(new BlockPos(DeepClient.oceanX + c.dx(), Anchorage.top(DeepClient.seed, c.dx(), c.dz()) + 2 + c.tall(), 8 + c.dz()), c.kind(), (c.dx() * 31 + c.dz() * 17) % 628 * 0.01F));
            }
        }
        if (DeepClient.age % 20 == 0) {
            LIT.clear();
            Vec3d eye = client.gameRenderer.getCamera().getPos();
            for (Glow g : ALL) {
                if (g.at.isWithinDistance(eye, REACH + 24.0) && hangs(client.world, g.at)) {
                    LIT.add(g);
                }
            }
        }
    }

    /** A dream somebody has taken down does not shine there any more; one that is too far off to be known is taken to hang. */
    private static boolean hangs(ClientWorld world, BlockPos at) {
        return !world.isChunkLoaded(at.getX() >> 4, at.getZ() >> 4) || world.getBlockState(at).isOf(DeepThings.DREAM);
    }

    static void render(WorldRenderContext context) {
        if (!Deep.is(context.world()) || DeepClient.depth < 330.0F || DeepSky.hush() >= 1.0F) {
            return;
        }
        List<LooseDreamEntity> loose = context.world().getEntitiesByClass(LooseDreamEntity.class, MinecraftClient.getInstance().player.getBoundingBox().expand(REACH), e -> true);
        if (LIT.isEmpty() && loose.isEmpty()) {
            return;
        }
        Camera camera = context.camera();
        Vec3d eye = camera.getPos();
        Matrix4f m = context.matrixStack().peek().getPositionMatrix();
        Vector3f side = new Vector3f(1.0F, 0.0F, 0.0F).rotate(camera.getRotation()), up = new Vector3f(0.0F, 1.0F, 0.0F).rotate(camera.getRotation());
        float t = DeepClient.age + context.tickDelta(), strong = 1.0F - DeepSky.hush();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, SHINE);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (Glow g : LIT) {
            shine(buf, m, side, up, g.at.getX() + 0.5 - eye.x, g.at.getY() + 0.5 - eye.y, g.at.getZ() + 0.5 - eye.z, g.kind, g.phase, t, strong);
        }
        for (LooseDreamEntity e : loose) {
            Vec3d p = e.getLerpedPos(context.tickDelta());
            shine(buf, m, side, up, p.x - eye.x, p.y + 0.5 - eye.y, p.z - eye.z, COLOURS.length - 1, 0.0F, t, strong * 1.4F);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    private static void shine(BufferBuilder buf, Matrix4f m, Vector3f side, Vector3f up, double x, double y, double z, int kind, float phase, float t, float strong) {
        float far = (float)Math.sqrt(x * x + y * y + z * z), a = strong * 0.62F * MathHelper.clamp((REACH - far) / (REACH * 0.55F), 0.0F, 1.0F) * MathHelper.clamp((far - 1.0F) / 9.0F, 0.12F, 1.0F);
        // each breathes in its own time; the lighthouse turns, and the train goes by
        a *= kind == 4 ? 0.35F + 0.95F * (float)Math.pow(Math.max(0.0F, MathHelper.sin(t * 0.06F + phase)), 6.0) : kind == 6 ? 0.55F + 0.45F * Math.max(0.0F, MathHelper.sin(t * 0.021F + phase)) : 0.88F + 0.12F * MathHelper.sin(t * 0.045F + phase);
        if (a < 0.01F) {
            return;
        }
        float half = Math.max(1.15F, far * 0.021F), r = (COLOURS[kind] >> 16 & 255) / 255.0F, g = (COLOURS[kind] >> 8 & 255) / 255.0F, b = (COLOURS[kind] & 255) / 255.0F;
        // (a little nearer than the ball itself, or the glass would hide half of it)
        float near = far < 2.0F ? 0.0F : 0.75F / far, cx = (float)x * (1.0F - near), cy = (float)y * (1.0F - near), cz = (float)z * (1.0F - near);
        for (int i = 0; i < 4; i++) {
            float u = i == 0 || i == 1 ? -1.0F : 1.0F, v = i == 0 || i == 3 ? 1.0F : -1.0F;
            buf.vertex(m, cx + (side.x * u + up.x * v) * half, cy + (side.y * u + up.y * v) * half, cz + (side.z * u + up.z * v) * half).texture(u * 0.5F + 0.5F, 0.5F - v * 0.5F).color(r, g, b, Math.min(1.0F, a)).next();
        }
    }
}
