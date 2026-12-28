package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.waking.WakingCoinEntity;
import java.io.InputStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** The coin as a thing in the world: round, with two faces and a rim, a dot of its picture thick. */
public final class CoinRenderer extends EntityRenderer<WakingCoinEntity> {
    private static final Identifier FACES = Dreamrift.id("textures/entity/waking_coin.png"), SHEET = Dreamrift.id("textures/entity/waking_note.png");
    /** Which dots of the picture are the coin: the same for both faces. Read off the picture once. */
    private static boolean[][] round;
    private static final int DOTS = 7;
    private static final float SIZE = DOTS / 16.0F;

    public CoinRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        round = null;
    }

    @Override
    public Identifier getTexture(WakingCoinEntity entity) {
        return FACES;
    }

    private static boolean[][] shape() {
        if (round == null) {
            round = new boolean[DOTS][DOTS];
            try (InputStream in = MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(FACES).getInputStream(); NativeImage image = NativeImage.read(in)) {
                for (int y = 0; y < DOTS; y++) {
                    for (int x = 0; x < DOTS; x++) {
                        round[y][x] = (image.getColor(x, y) >>> 24) > 127;
                    }
                }
            } catch (java.io.IOException e) {
                Dreamrift.LOG.warn("the coin has no picture", e);
            }
        }
        return round;
    }

    @Override
    public void render(WakingCoinEntity coin, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        if (coin.pose() == WakingCoinEntity.THING) {
            thing(coin, matrices, consumers, light);
            return;
        }
        if (coin.pose() == WakingCoinEntity.NOTE) {
            sheet(coin, matrices, consumers, light);
            return;
        }
        float turn = MathHelper.lerp(delta, coin.turnBefore, coin.turn), half = SIZE / 2.0F;
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-coin.getYaw()));
        switch (coin.pose()) {
            case WakingCoinEntity.PILLOW -> {
                // on its edge, and never quite at rest
                matrices.translate(0.0F, half, 0.0F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(turn * 0.05F) * 1.6F));
            }
            case WakingCoinEntity.UNDER -> {
                // a third of it out of the bedclothes, leaning
                matrices.translate(0.0F, half * 0.62F + 0.04F, 0.0F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(64.0F));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-17.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(24.0F));
            }
            case WakingCoinEntity.FLYING -> {
                matrices.translate(0.0F, half, 0.0F);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(turn));
            }
            case WakingCoinEntity.EDGE -> {
                matrices.translate(0.0F, half, 0.0F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn));
            }
            default -> {
                // flat on the ground, the one face up or the other
                matrices.translate(0.0F, 0.032F, 0.0F);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(coin.pose() == WakingCoinEntity.HEADS ? -90.0F : 90.0F));
            }
        }
        draw(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(FACES)), light);
        matrices.pop();
        super.render(coin, yaw, delta, matrices, consumers, light);
    }

    /** What somebody has laid under a pillow: the one half of it is under it, the other looks out. */
    private static void thing(WakingCoinEntity it, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        net.minecraft.item.ItemStack stack = it.shows();
        if (stack.isEmpty()) {
            return;
        }
        net.minecraft.client.render.item.ItemRenderer items = MinecraftClient.getInstance().getItemRenderer();
        net.minecraft.client.render.model.BakedModel model = items.getModel(stack, it.getWorld(), null, it.getId());
        boolean solid = model.hasDepth() || model.isBuiltin();
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-it.getYaw()));
        if (solid) {
            matrices.translate(0.0F, 0.06F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(24.0F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-14.0F));
            matrices.scale(0.72F, 0.72F, 0.72F);
        } else {
            matrices.translate(0.0F, 0.075F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(118.0F));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-71.0F));
            matrices.scale(0.86F, 0.86F, 0.86F);
        }
        items.renderItem(stack, net.minecraft.client.render.model.json.ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV, matrices, consumers, it.getWorld(), it.getId());
        matrices.pop();
    }

    /** A sheet of paper, lying flat, one corner of it a little up. */
    private static void sheet(WakingCoinEntity it, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-it.getYaw()));
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SHEET));
        float w = 3.5F / 16.0F, h = 4.5F / 16.0F, u1 = 7.0F / 16.0F, v1 = 9.0F / 16.0F;
        for (float[] c : new float[][]{{-w, -h, 0.0F, 0.0F, 0.0F}, {-w, h, 0.0F, v1, 0.0F}, {w, h, u1, v1, 0.028F}, {w, -h, u1, 0.0F, 0.0F}}) {
            v.vertex(m, c[0], c[4], c[1]).color(1.0F, 1.0F, 1.0F, 1.0F).texture(c[2], c[3]).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
        }
        matrices.pop();
    }

    /** The coin upright about its middle, heads to the south. */
    static void draw(MatrixStack matrices, VertexConsumer v, int light) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        float half = SIZE / 2.0F, dot = SIZE / DOTS, thick = dot * 0.5F;
        // the faces: heads in the first seven dots of the picture, tails in the next
        face(v, m, n, light, half, thick, 0.0F, 1.0F);
        face(v, m, n, light, half, -thick, DOTS, -1.0F);
        boolean[][] shape = shape();
        for (int y = 0; y < DOTS; y++) {
            for (int x = 0; x < DOTS; x++) {
                if (!shape[y][x]) {
                    continue;
                }
                float x0 = -half + x * dot, x1 = x0 + dot, y1 = half - y * dot, y0 = y1 - dot;
                // the rim: ribbed, light and dark by turns
                float u = (DOTS * 2 + ((x + y) & 1) + 0.5F) / 16.0F, w = (y + 0.5F) / 8.0F;
                if (y == 0 || !shape[y - 1][x]) {
                    rim(v, m, n, light, x0, y1, x1, y1, thick, u, w, 0.0F, 1.0F);
                }
                if (y == DOTS - 1 || !shape[y + 1][x]) {
                    rim(v, m, n, light, x1, y0, x0, y0, thick, u, w, 0.0F, -1.0F);
                }
                if (x == 0 || !shape[y][x - 1]) {
                    rim(v, m, n, light, x0, y0, x0, y1, thick, u, w, -1.0F, 0.0F);
                }
                if (x == DOTS - 1 || !shape[y][x + 1]) {
                    rim(v, m, n, light, x1, y1, x1, y0, thick, u, w, 1.0F, 0.0F);
                }
            }
        }
    }

    private static void face(VertexConsumer v, Matrix4f m, Matrix3f n, int light, float half, float z, float u, float out) {
        float u0 = (out > 0 ? u : u + DOTS) / 16.0F, u1 = (out > 0 ? u + DOTS : u) / 16.0F, w1 = DOTS / 8.0F;
        for (float[] c : new float[][]{{-half, half, u0, 0.0F}, {-half, -half, u0, w1}, {half, -half, u1, w1}, {half, half, u1, 0.0F}}) {
            v.vertex(m, c[0], c[1], z).color(1.0F, 1.0F, 1.0F, 1.0F).texture(c[2], c[3]).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 0.0F, out).next();
        }
    }

    private static void rim(VertexConsumer v, Matrix4f m, Matrix3f n, int light, float ax, float ay, float bx, float by, float thick, float u, float w, float nx, float ny) {
        for (float[] c : new float[][]{{ax, ay, thick}, {bx, by, thick}, {bx, by, -thick}, {ax, ay, -thick}}) {
            v.vertex(m, c[0], c[1], c[2]).color(1.0F, 1.0F, 1.0F, 1.0F).texture(u, w).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, 0.0F).next();
        }
    }
}
