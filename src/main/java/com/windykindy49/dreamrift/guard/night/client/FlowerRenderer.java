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
 * What is on the stalk of a moonflower that flowers. By day the end of the stalk hangs over, and at it a bud, or what is left of one; at night it is a flat flower a block and a half wide, that turns
 * after the moon and after whoever it aims at: petals, a cup a pixel before them, and a pixel before that a small moon, as full as the one in the sky. The moon shines, and when the flower has gathered
 * light the ends of its petals do. Its pictures are drawn by tools/guard_night_flower.py.
 */
final class FlowerRenderer implements BlockEntityRenderer<MoonflowerEntity> {
    private static final SpriteIdentifier NECK = picture("neck"), BUD = picture("bud"), WILTED = picture("wilted"), HALF_FRONT = picture("half_front"), HALF_BACK = picture("half_back"), FRONT = picture("front"),
        BACK = picture("back"), CUT_FRONT = picture("front_cut"), CUT_BACK = picture("back_cut"), CUP = picture("cup"), TIPS = picture("tips"), CUT_TIPS = picture("tips_cut");
    private static final SpriteIdentifier[] MOONS = new SpriteIdentifier[8];
    /** So many of its petals are gone when something has gone off beside it; and light that is one's own. */
    private static final int BARE = 6, SHINES = 0xF000F0;
    /** How far from the middle of the block the end of the neck is, and how far the picture of the bud hangs below the block, in blocks; and half the width of a plant's planes along either axis. */
    private static final float HANGS = 0.31F, BELOW = 3.0F / 16.0F, PLANE = 0.45F;

    static {
        for (int i = 0; i < MOONS.length; i++) {
            MOONS[i] = picture("moon_" + i);
        }
    }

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
            // which way it hangs over: along one of the two planes of the stalk, and always the same way in one spot
            int way = (e.getPos().getX() * 7 + e.getPos().getZ() * 13) & 3;
            float x = way < 2 ? 1.0F : -1.0F, z = (way & 1) == 0 ? 1.0F : -1.0F;
            matrices.translate(0.5F, 1.0F, 0.5F);
            upright(matrices, sprite(to, NECK), 0.0F, 0.0F, 0.0F, x * PLANE, z * PLANE, here);
            VertexConsumer bud = sprite(to, e.bare() >= BARE ? WILTED : BUD);
            // (its planes stand askew to those of the plant: where two lie in one they flicker)
            upright(matrices, bud, x * HANGS, -BELOW, z * HANGS, 0.5F, 0.0F, here);
            upright(matrices, bud, x * HANGS, -BELOW, z * HANGS, 0.0F, 0.5F, here);
        } else {
            matrices.translate(0.5F, 0.0F, 0.5F);
            float yaw = MathHelper.lerpAngleDegrees(delta, f.wasYaw, f.yaw), pitch = MathHelper.lerp(delta, f.wasPitch, f.pitch), drawn = MathHelper.lerp(delta, f.wasDrawn, f.drawn);
            boolean wide = open >= Moonflower.WIDE, cut = e.bare() > 0;
            Vec3d look = FlowerMotion.look(yaw, pitch), up2 = FlowerMotion.look(yaw, pitch - 90.0F), right = up2.crossProduct(look), ahead = look.multiply(1.0 / 16.0);
            Vec3d mid = new Vec3d(0.0, FlowerMotion.STALK / 16.0, 0.0).add(ahead.multiply(FlowerMotion.BEFORE - drawn));
            leaf(matrices, sprite(to, !wide ? HALF_FRONT : cut ? CUT_FRONT : FRONT), mid, right, up2, 2.0F, here);
            leaf(matrices, sprite(to, !wide ? HALF_BACK : cut ? CUT_BACK : BACK), mid, right.negate(), up2, 2.0F, here);
            if (wide) {
                if (f.gathers || e.watered()) {
                    leaf(matrices, sprite(to, cut ? CUT_TIPS : TIPS), mid, right, up2, 2.0F, SHINES);
                }
                leaf(matrices, sprite(to, CUP), mid.add(ahead), right, up2, 2.0F, here);
                leaf(matrices, sprite(to, MOONS[world.getMoonPhase()]), mid.add(ahead.multiply(2.0)), right, up2, 1.0F, SHINES);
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

    /** An upright picture a block high with its foot in this spot, seen from both sides. {@code dx}, {@code dz}: from its middle to its right end. */
    private static void upright(MatrixStack matrices, VertexConsumer buf, float x, float y, float z, float dx, float dz, int light) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix();
        for (int i = 0; i < 8; i++) {
            int c = i < 4 ? i : 7 - i;
            float u = c < 2 ? 0.0F : 1.0F, v = c == 0 || c == 3 ? 0.0F : 1.0F;
            corner(buf, m, k, x + dx * (2.0F * u - 1.0F), y + 1.0F - v, z + dz * (2.0F * u - 1.0F), u, v, light);
        }
    }

    /** One flat picture so many blocks wide and high about this spot, seen from the side from which this is its right. */
    private static void leaf(MatrixStack matrices, VertexConsumer buf, Vec3d mid, Vec3d right, Vec3d up, float size, int light) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix();
        for (int i = 0; i < 4; i++) {
            float u = i < 2 ? 0.0F : 1.0F, v = i == 0 || i == 3 ? 0.0F : 1.0F;
            Vec3d p = mid.add(right.multiply((u - 0.5) * size)).add(up.multiply((0.5 - v) * size));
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
