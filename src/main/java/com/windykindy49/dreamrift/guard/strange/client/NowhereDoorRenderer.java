package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.strange.NowhereDoorBlock;
import com.windykindy49.dreamrift.guard.strange.NowhereDoorEntity;
import com.windykindy49.dreamrift.guard.watch.client.Alight;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import org.joml.Vector3f;

/** The door in its frame, the light that comes from under it, and, when it stands open, what is behind it: another door frame, and another behind that. */
public class NowhereDoorRenderer implements BlockEntityRenderer<NowhereDoorEntity> {
    private static final Identifier SKIN = Dreamrift.id("textures/entity/nowhere_door.png");
    private static final float P = 1.0F / 16.0F;
    /** A corner of the sheet that is plain white. */
    private static final float WHITE = 62.0F / 64.0F;
    /** The slit under the leaf: towards its ends, in its middle, and where somebody stands before it. */
    private static final int GLOW = 0xFFD98A, BRIGHT = 0xFFF3C4, FEET = 0x5A3A2C;
    private final NowhereDoorModel model;

    public NowhereDoorRenderer(BlockEntityRendererFactory.Context c) {
        this.model = new NowhereDoorModel(c.getLayerModelPart(NowhereDoorModel.LAYER));
    }

    @Override
    public boolean rendersOutsideBoundingBox(NowhereDoorEntity door) {
        return true;
    }

    @Override
    public int getRenderDistance() {
        return 96;
    }

    @Override
    public void render(NowhereDoorEntity door, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
        Direction f = door.getCachedState().get(NowhereDoorBlock.FACING);
        float open = door.open(delta), shines = door.light(delta);
        m.push();
        m.translate(0.5F, 0.0F, 0.5F);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-f.asRotation()));
        // (from here on z runs away from its front, and x from left to right for whoever stands before it)
        Vector3f up = m.peek().getNormalMatrix().transform(new Vector3f(0.0F, 1.0F, 0.0F));
        Flat plain = new Flat(new Alight(to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), up.x, up.y, up.z), m.peek());
        if (open > 0.002F) {
            Vec3d eye = MinecraftClient.getInstance().gameRenderer.getCamera().getPos().subtract(door.getPos().getX() + 0.5, door.getPos().getY(), door.getPos().getZ() + 0.5).rotateY(f.asRotation() * MathHelper.RADIANS_PER_DEGREE);
            new Behind(plain, eye).draw();
        } else if (shines > 0.02F) {
            slit(plain, shines, door.stands(delta));
        }
        m.push();
        m.translate(0.0F, 1.5F, 0.0F);
        m.scale(-1.0F, -1.0F, 1.0F);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        this.model.pose(open, door.towards(), door.shakes(delta));
        this.model.render(m, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV);
        m.pop();
        if (shines > 0.02F) {
            Flat shine = new Flat(to.getBuffer(RenderLayer.getEyes(SKIN)), m.peek());
            for (int side : new int[]{1, -1}) {
                if (floor(door, side > 0 ? f : f.getOpposite())) {
                    falls(shine, side, shines * (1.0F - 0.7F * day(door, delta)), open > 0.3F, door.stands(delta));
                }
            }
        }
        m.pop();
    }

    /** Where the leaf ends, and the two feet of whoever seems to stand behind it. */
    private static final int[] CUTS = {-7, -4, -1, 1, 4, 7};

    /** A line of light under the leaf, one texel high. */
    private static void slit(Flat f, float l, float stands) {
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 5; i++) {
                f.upright(CUTS[i], 0, CUTS[i + 1], 1, side, i % 2 == 1 && stands > 0.5F ? FEET : i == 0 || i == 4 ? GLOW : BRIGHT, l);
            }
        }
    }

    private static boolean floor(NowhereDoorEntity door, Direction out) {
        BlockPos before = door.getPos().offset(out);
        return door.getWorld() != null && door.getWorld().getBlockState(before.down()).isSideSolidFullSquare(door.getWorld(), before.down(), Direction.UP)
            && door.getWorld().getBlockState(before).getCollisionShape(door.getWorld(), before).isEmpty();
    }

    /** How light it is about it without its doing, 0 to 1: by day there is not much to be seen of what comes from under a door. */
    private static float day(NowhereDoorEntity door, float delta) {
        return door.getWorld() instanceof ClientWorld w ? MathHelper.clamp((w.getSkyBrightness(delta) - 0.2F) / 0.8F, 0.0F, 1.0F) * w.getLightLevel(LightType.SKY, door.getPos()) / 15.0F : 0.0F;
    }

    /** What it throws on the floor before the door: two steps of light, and one more while the door is open. */
    private static void falls(Flat f, int side, float l, boolean open, float stands) {
        for (int i = 0; i < 5; i++) {
            if (open || i % 2 == 0 || stands <= 0.5F) {
                f.level(CUTS[i], open ? 0 : 1, CUTS[i + 1], 4, side, 0x6B4A20, l);
            }
        }
        f.level(-8, 4, 8, 8, side, open ? 0x4A3216 : 0x2C1D0C, l);
        if (open) {
            f.level(-10, 8, 10, 14, side, 0x24180B, l);
        }
    }

    /** Pieces of one plain colour, in whole texels. */
    private record Flat(VertexConsumer buf, MatrixStack.Entry p) {
        /** One that stands so many texels before the middle of the door: from left to right, and from below. */
        void upright(int x0, int y0, int x1, int y1, int z, int colour, float l) {
            if (x1 > x0 && y1 > y0) {
                this.at(x0 * P, y0 * P, z * P, colour, l);
                this.at(x1 * P, y0 * P, z * P, colour, l);
                this.at(x1 * P, y1 * P, z * P, colour, l);
                this.at(x0 * P, y1 * P, z * P, colour, l);
            }
        }

        /** One that lies on the floor on such a side of it, so many texels away. */
        void level(int x0, int from, int x1, int till, int side, int colour, float l) {
            // (a hair above the ground, and nobody sees it from below)
            float a = (side > 0 ? from : till) * side * P, b = (side > 0 ? till : from) * side * P;
            this.at(x0 * P, 0.01F, b, colour, l);
            this.at(x1 * P, 0.01F, b, colour, l);
            this.at(x1 * P, 0.01F, a, colour, l);
            this.at(x0 * P, 0.01F, a, colour, l);
        }

        private void at(float x, float y, float z, int colour, float l) {
            float k = l / 255.0F;
            this.buf.vertex(this.p.getPositionMatrix(), x, y, z).color((colour >> 16 & 255) * k, (colour >> 8 & 255) * k, (colour & 255) * k, 1.0F).texture(WHITE, WHITE).overlay(OverlayTexture.DEFAULT_UV)
                .light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(this.p.getNormalMatrix(), 0.0F, 1.0F, 0.0F).next();
        }
    }

    /**
     * What is behind it. There is no such place: all of it is drawn flat in the opening of the door, each thing where the look of whoever stands before it meets the opening on its way there. So it can be looked
     * into from the side, and nothing of it is to be seen past the frame. All of it is in whole texels: it does not glide past, it moves up by one, like a picture that is painted anew at every step.
     */
    private static final class Behind {
        /** How far it is from one frame to the next, in blocks; and how much of a step to the side the picture takes part in. */
        private static final float STEP = 1.5F, ASIDE = 0.55F;
        /** From near to far, and the farther, the lighter: there is somebody in, at the other end. */
        private static final int[] WALLS = {0x0C0816, 0x150E25, 0x20153A, 0x2D1E4C}, FRAMES = {0x3A2210, 0x55341A, 0x7A5029, 0xA36F3A}, FLOORS = {0x1A0F1C, 0x281728, 0x3C2236, 0x57324A};
        private static final int LEAF = 0x58408A;
        private final Flat to;
        private final float ex, ey, away;

        private Behind(Flat to, Vec3d eye) {
            this.to = to;
            this.ex = (float)eye.x * ASIDE * 16.0F;
            this.ey = (float)eye.y * 16.0F;
            this.away = Math.max(0.3F, (float)Math.abs(eye.z));
        }

        /** Where in the opening one sees what is so far to the side, or so high, and so many blocks behind the door. */
        private int seen(int v, float eye, float deep, int lo, int hi) {
            return MathHelper.clamp(Math.round(eye + (v - eye) * this.away / (this.away + deep)), lo, hi);
        }

        private void draw() {
            int x0 = -NowhereDoorModel.HALF, x1 = NowhereDoorModel.HALF, y0 = 0, y1 = NowhereDoorModel.HIGH;
            for (int k = 0; k < FRAMES.length; k++) {
                float d = (k + 1) * STEP;
                int left = this.seen(-NowhereDoorModel.HALF - 1, this.ex, d, x0, x1), right = this.seen(NowhereDoorModel.HALF + 1, this.ex, d, x0, x1);
                int low = this.seen(0, this.ey, d, y0, y1), high = this.seen(NowhereDoorModel.HIGH + 1, this.ey, d, low, y1);
                // the floor, the walls and the ceiling as far as the next frame
                this.to.upright(x0, y0, x1, low, 0, FLOORS[k], 1.0F);
                this.to.upright(x0, low, left, y1, 0, WALLS[k], 1.0F);
                this.to.upright(right, low, x1, y1, 0, WALLS[k], 1.0F);
                this.to.upright(left, high, right, y1, 0, WALLS[k], 1.0F);
                // the frame, one texel wide however far it is
                int in = Math.min(left + 1, right), out = Math.max(right - 1, in), top = Math.max(high - 1, low);
                this.to.upright(left, low, in, high, 0, FRAMES[k], 1.0F);
                this.to.upright(out, low, right, high, 0, FRAMES[k], 1.0F);
                this.to.upright(in, top, out, high, 0, FRAMES[k], 1.0F);
                x0 = in;
                x1 = out;
                y0 = low;
                y1 = top;
            }
            // and the last of them is shut, and there is light under it
            this.to.upright(x0, y0, x1, Math.min(y0 + 1, y1), 0, BRIGHT, 1.0F);
            this.to.upright(x0, y0 + 1, x1, y1, 0, LEAF, 1.0F);
        }
    }
}
