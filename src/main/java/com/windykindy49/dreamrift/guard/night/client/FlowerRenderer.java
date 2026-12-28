package com.windykindy49.dreamrift.guard.night.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.night.FlowerMotion;
import com.windykindy49.dreamrift.guard.night.Moonflower;
import com.windykindy49.dreamrift.guard.night.MoonflowerEntity;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * What is on the stalk of a moonflower that flowers. By day it is a bud that hangs, or what is left of one, on two planes that cross like the stalk itself; at night it is one flat flower, as a sunflower has it,
 * that turns after the moon and after whoever it aims at. The heart of it shines, and when it has gathered light the tips of its petals do.
 */
final class FlowerRenderer implements BlockEntityRenderer<MoonflowerEntity> {
    private static final SpriteIdentifier BUD = picture("bud"), WILTED = picture("wilted"), HALF_FRONT = picture("half_front"), HALF_BACK = picture("half_back"), FRONT = picture("front"), BACK = picture("back"),
        CUT_FRONT = picture("front_cut"), CUT_BACK = picture("back_cut"), HEART = picture("heart"), TIPS = picture("tips");
    /** So many of its petals are gone when something has gone off beside it; and light that is one's own. */
    private static final int BARE = 6, SHINES = 0xF000F0;

    FlowerRenderer(BlockEntityRendererFactory.Context context) {
    }

    @SuppressWarnings("deprecation")
    private static SpriteIdentifier picture(String name) {
        return new SpriteIdentifier(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE, Dreamrift.id("block/moonflower_" + name));
    }

    @Override
    public boolean rendersOutsideBoundingBox(MoonflowerEntity e) {
        return true;
    }

    @Override
    public int getRenderDistance() {
        return 128;
    }

    @Override
    public void render(MoonflowerEntity e, float delta, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay) {
        World world = e.getWorld();
        FlowerMotion f = e.motion;
        BlockState up = world == null ? null : world.getBlockState(e.getPos().up());
        if (f == null || up == null || !(up.getBlock() instanceof Moonflower) || up.get(Moonflower.AGE) < Moonflower.GROWN) {
            return;
        }
        int open = up.get(Moonflower.OPEN), here = WorldRenderer.getLightmapCoordinates(world, e.getPos().up());
        matrices.push();
        if (open == 0) {
            matrices.translate(0.0F, 1.0F, 0.0F);
            cross(matrices, sprite(to, e.bare() >= BARE ? WILTED : BUD), here);
        } else {
            matrices.translate(0.5F, 0.0F, 0.5F);
            float yaw = MathHelper.lerpAngleDegrees(delta, f.wasYaw, f.yaw), pitch = MathHelper.lerp(delta, f.wasPitch, f.pitch), drawn = MathHelper.lerp(delta, f.wasDrawn, f.drawn);
            boolean wide = open >= Moonflower.WIDE, cut = e.bare() > 0;
            Vec3d look = FlowerMotion.look(yaw, pitch), up2 = FlowerMotion.look(yaw, pitch - 90.0F), right = up2.crossProduct(look), mid = new Vec3d(0.0, FlowerMotion.STALK, 0.0).add(look.multiply(FlowerMotion.BEFORE - drawn)).multiply(1.0 / 16.0);
            leaf(matrices, sprite(to, !wide ? HALF_FRONT : cut ? CUT_FRONT : FRONT), mid, right, up2, here);
            leaf(matrices, sprite(to, !wide ? HALF_BACK : cut ? CUT_BACK : BACK), mid, right.negate(), up2, here);
            if (wide) {
                leaf(matrices, sprite(to, HEART), mid, right, up2, SHINES);
                if (f.gathers || e.watered()) {
                    leaf(matrices, sprite(to, TIPS), mid, right, up2, SHINES);
                }
            }
        }
        matrices.pop();
    }

    /** So much of the way from the light of the place to one's own. */
    static int shining(int light, float own) {
        int block = light & 0xFFFF, sky = light >> 16 & 0xFFFF;
        return (int)MathHelper.lerp(own, block, 240.0F) | (int)MathHelper.lerp(own, sky, 240.0F) << 16;
    }

    private static VertexConsumer sprite(VertexConsumerProvider to, SpriteIdentifier picture) {
        return picture.getVertexConsumer(to, RenderLayer::getEntityCutout);
    }

    /** Two planes that cross, a picture on each side of either: as every plant of the game is made. */
    private static void cross(MatrixStack matrices, VertexConsumer buf, int light) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix();
        float a = 0.05F, b = 0.95F;
        plane(buf, m, k, a, a, b, b, light);
        plane(buf, m, k, b, b, a, a, light);
        plane(buf, m, k, a, b, b, a, light);
        plane(buf, m, k, b, a, a, b, light);
    }

    /** An upright picture a block high, from its left end to its right one as one sees it. */
    private static void plane(VertexConsumer buf, Matrix4f m, Matrix3f k, float x0, float z0, float x1, float z1, int light) {
        corner(buf, m, k, x0, 1.0F, z0, 0.0F, 0.0F, light);
        corner(buf, m, k, x0, 0.0F, z0, 0.0F, 1.0F, light);
        corner(buf, m, k, x1, 0.0F, z1, 1.0F, 1.0F, light);
        corner(buf, m, k, x1, 1.0F, z1, 1.0F, 0.0F, light);
    }

    /** One flat picture a block wide and a block high about this spot, seen from the side from which this is its right. */
    private static void leaf(MatrixStack matrices, VertexConsumer buf, Vec3d mid, Vec3d right, Vec3d up, int light) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix();
        for (int i = 0; i < 4; i++) {
            float u = i < 2 ? 0.0F : 1.0F, v = i == 0 || i == 3 ? 0.0F : 1.0F;
            Vec3d p = mid.add(right.multiply(u - 0.5)).add(up.multiply(0.5 - v));
            corner(buf, m, k, (float)p.x, (float)p.y, (float)p.z, u, v, light);
        }
    }

    /** (every side of a plant is as light as any other: so the game has it) */
    private static void corner(VertexConsumer buf, Matrix4f m, Matrix3f k, float x, float y, float z, float u, float v, int light) {
        Vector3f p = m.transformPosition(x, y, z, new Vector3f()), n = k.transform(0.0F, 1.0F, 0.0F, new Vector3f());
        // (all of it at once: only so is a place on the picture found on the sheet that all the blocks share)
        buf.vertex(p.x, p.y, p.z, 1.0F, 1.0F, 1.0F, 1.0F, u, v, OverlayTexture.DEFAULT_UV, light, n.x, n.y, n.z);
    }
}
