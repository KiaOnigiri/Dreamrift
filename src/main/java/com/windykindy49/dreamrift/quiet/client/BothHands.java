package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** One's own two hands on the edge of the bed: they draw up the quilt, or rock whoever lies there. */
public final class BothHands {
    private static float out, before;
    private static int how, pulls;
    private static WardEntity at;
    /** For whoever stages pictures. */
    public static int staged;

    private BothHands() {
    }

    static void tick(MinecraftClient client) {
        before = out;
        WardEntity w = null;
        if (staged != 0) {
            w = QuietClient.ward();
        } else if (client.options.useKey.isPressed() && client.currentScreen == null) {
            WardEntity there = QuietClient.ward();
            if (client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof WardEntity e) {
                w = e;
            } else if (there != null && there.kind() == WardEntity.GARDEN && client.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult hit && client.world != null
                && client.world.getBlockState(hit.getBlockPos()).getBlock() instanceof net.minecraft.block.PlantBlock) {
                w = there;
            }
        }
        boolean now = w != null && (w.tend() != 0 || staged != 0);
        if (now) {
            at = w;
            int is = staged != 0 ? staged : switch (w.kind()) {
                case WardEntity.CANDLE -> w.tend() == 1 ? 4 : 3;
                case WardEntity.EGG -> 3;
                case WardEntity.GARDEN, WardEntity.SACK -> 5;
                case WardEntity.FORGE -> 6;
                case WardEntity.COCOON -> 7;
                case WardEntity.WARDEN -> 8;
                case WardEntity.GOLEM -> w.tend() == 1 ? 8 : 2;
                default -> w.tend();
            };
            pulls = is == how ? pulls + 1 : 0;
            how = is;
        }
        out = MathHelper.stepTowards(out, now ? 1.0F : 0.0F, now ? 0.16F : 0.12F);
    }

    /** How far they are held out. */
    public static float shown(float delta) {
        float f = MathHelper.lerp(delta, before, out);
        return f * f * (3.0F - 2.0F * f);
    }

    public static void draw(MatrixStack matrices, VertexConsumerProvider consumers, ClientPlayerEntity player, int light, float delta) {
        if (player.isInvisible() || at == null || !(MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerEntityRenderer renderer)) {
            return;
        }
        float shown = shown(delta), t = at.age + delta, side = 0.0F, far = 0.0F, high = 0.0F, apart = 0.13F, turned = 0.0F;
        if (how == 3) {
            // about a flame, or on a shell: palms inward, and quite still
            apart = at.kind() == WardEntity.EGG ? 0.20F : 0.15F;
            far = 0.05F;
            high = 0.02F + MathHelper.sin(t * 0.13F) * 0.006F;
            turned = 26.0F;
        } else if (how == 4) {
            // the wick is taken between two fingers, a little turn, and off
            float u = Math.min(1.0F, (pulls + delta) / 24.0F);
            apart = 0.10F - 0.03F * u;
            far = 0.04F;
            high = 0.03F + (u > 0.75F ? (u - 0.75F) * 0.30F : 0.0F);
            side = MathHelper.sin(u * 14.0F) * 0.012F;
        } else if (how == 5) {
            // low down among the leaves, now one hand and now the other
            apart = 0.17F;
            high = -0.10F;
            far = 0.06F;
        } else if (how == 6) {
            // both on the bellows: down with them, and up again
            apart = 0.16F;
            high = -0.05F + 0.09F * MathHelper.sin(t * MathHelper.TAU / 26.0F);
            far = 0.04F;
        } else if (how == 7) {
            // one hand about the other, as one winds wool
            apart = 0.13F;
            far = 0.05F;
        } else if (how == 8) {
            // short and quick, as one scratches a dog, or rubs at a spot
            side = MathHelper.sin(t * 0.9F) * 0.035F;
            high = -0.02F + MathHelper.sin(t * 1.8F) * 0.012F;
            far = 0.06F;
        } else if (how == 2) {
            // in time with the bed
            side = MathHelper.sin(t * 0.185F) * 0.11F;
            high = -MathHelper.abs(MathHelper.cos(t * 0.185F)) * 0.025F;
        } else {
            // it is taken hold of low down, and drawn up
            float u = Math.min(1.0F, (pulls + delta) / 24.0F);
            far = MathHelper.lerp(u * u * (3.0F - 2.0F * u), -0.02F, 0.16F);
            high = MathHelper.lerp(u, -0.10F, 0.05F);
        }
        for (int s = -1; s <= 1; s += 2) {
            matrices.push();
            float phase = t * 0.36F + (s > 0 ? 0.0F : MathHelper.PI), own = how == 5 || how == 7 ? MathHelper.sin(phase) * 0.05F : 0.0F;
            matrices.translate(s * apart + side, -0.06F - (1.0F - shown) * 1.0F + high + own, -0.78F + far + (how == 7 ? MathHelper.cos(phase) * 0.06F : own * 0.6F));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * turned));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-24.0F + side * 20.0F));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
            // (from here on as the game holds a map)
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(92.0F));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45.0F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(s * -41.0F));
            matrices.translate(s * 0.3F, -1.1F, 0.45F);
            if (s > 0) {
                renderer.renderRightArm(matrices, consumers, light, player);
            } else {
                renderer.renderLeftArm(matrices, consumers, light, player);
            }
            matrices.pop();
        }
    }
}
