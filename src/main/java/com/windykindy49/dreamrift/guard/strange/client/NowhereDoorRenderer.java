package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.strange.NowhereDoorBlock;
import com.windykindy49.dreamrift.guard.strange.NowhereDoorEntity;
import com.windykindy49.dreamrift.guard.watch.client.Alight;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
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

/** The door in its frame, the light in its window and from under it, and, when it stands open, the corridor behind it. */
public class NowhereDoorRenderer implements BlockEntityRenderer<NowhereDoorEntity> {
    private static final Identifier SKIN = Dreamrift.id("textures/entity/nowhere_door.png");
    /** Its front looks north, and the hinges are at greater x; both are made half a block lower than they stand, for a model may not reach higher than two blocks. */
    static final Identifier FRAME = Dreamrift.id("block/nowhere_door_frame"), LEAF = Dreamrift.id("block/nowhere_door_leaf");
    private static final float P = 1.0F / 16.0F, LOW = 0.5F;
    /** A corner of the sheet that is plain white. */
    private static final float WHITE = 62.0F / 64.0F;
    /** Half the opening in the frame; and half how thick the leaf is, and by how many degrees it swings. */
    private static final int HALF = Hall.WIDE / 2;
    private static final float THICK = 1.0F, SWINGS = 84.0F;
    /** The slit under the leaf: towards its ends, in its middle, and where somebody stands before it. */
    private static final int GLOW = 0xFFD98A, BRIGHT = 0xFFF3C4, FEET = 0x5A3A2C;
    private final BlockRenderManager blocks;
    private final Hall hall = new Hall();

    public NowhereDoorRenderer(BlockEntityRendererFactory.Context c) {
        this.blocks = c.getRenderManager();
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
        if (open > 0.002F) {
            this.behind(door, f, m.peek(), to, up);
        } else if (shines > 0.02F) {
            slit(new Flat(new Alight(to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), up.x, up.y, up.z), m.peek()), shines, door.stands(delta));
        }
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        this.part(door, FRAME, m, to, light, overlay);
        // the leaf swings on the edge of it that is on the side it opens to
        int side = door.towards();
        m.translate(HALF * P, 0.0F, -side * THICK * P);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * open * SWINGS - door.shakes(delta)));
        m.translate(-HALF * P, 0.0F, side * THICK * P);
        this.part(door, LEAF, m, to, light, overlay);
        if (shines > 0.02F) {
            window(to.getBuffer(RenderLayer.getEyes(SKIN)), m.peek(), shines, door.stands(delta) > 0.5F && open < 0.05F);
        }
        m.pop();
        if (shines > 0.02F) {
            Flat shine = new Flat(to.getBuffer(RenderLayer.getEyes(SKIN)), m.peek());
            for (int s : new int[]{1, -1}) {
                if (floor(door, s > 0 ? f : f.getOpposite())) {
                    falls(shine, s, shines * (1.0F - 0.7F * day(door, delta)), open > 0.3F, door.stands(delta));
                }
            }
        }
        m.pop();
    }

    private void part(NowhereDoorEntity door, Identifier id, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
        BakedModel model = MinecraftClient.getInstance().getBakedModelManager().getModel(id);
        if (model != null) {
            m.push();
            m.translate(-0.5F, LOW, -0.5F);
            this.blocks.getModelRenderer().render(m.peek(), to.getBuffer(TexturedRenderLayers.getEntitySolid()), door.getCachedState(), model, 1.0F, 1.0F, 1.0F, light, overlay);
            m.pop();
        }
    }

    /** The panes and the keyhole on both sides of the leaf, a hair before it. Whoever stands behind the door is seen in them. */
    private static void window(VertexConsumer buf, MatrixStack.Entry p, float l, boolean stands) {
        float x0 = -HALF * P, x1 = HALF * P, y0 = P, y1 = Hall.HIGH * P, z = (THICK + 0.02F) * P, v = 30.0F / 64.0F;
        for (int back = 0; back < 2; back++) {
            float u0 = (back * 16 + (stands ? 32 : 0)) / 64.0F, u1 = u0 + 14.0F / 64.0F, at = back == 0 ? -z : z, left = back == 0 ? x1 : x0, right = back == 0 ? x0 : x1, n = back == 0 ? -1.0F : 1.0F;
            pane(buf, p, left, y0, at, u0, v, l, n);
            pane(buf, p, right, y0, at, u1, v, l, n);
            pane(buf, p, right, y1, at, u1, 0.0F, l, n);
            pane(buf, p, left, y1, at, u0, 0.0F, l, n);
        }
    }

    private static void pane(VertexConsumer buf, MatrixStack.Entry p, float x, float y, float z, float u, float v, float l, float n) {
        buf.vertex(p.getPositionMatrix(), x, y, z).color(l, l, l, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(p.getNormalMatrix(), 0.0F, 0.0F, n).next();
    }

    /** What there is behind it, for whoever looks on, from whichever side. */
    private void behind(NowhereDoorEntity door, Direction f, MatrixStack.Entry p, VertexConsumerProvider to, Vector3f up) {
        Vec3d eye = MinecraftClient.getInstance().gameRenderer.getCamera().getPos().subtract(door.getPos().getX() + 0.5, door.getPos().getY(), door.getPos().getZ() + 0.5)
            .rotateY(f.asRotation() * MathHelper.RADIANS_PER_DEGREE);
        // (from behind right is left)
        float s = eye.z < 0.0 ? -1.0F : 1.0F, x = HALF * P * s, y = Hall.HIGH * P;
        Identifier seen = this.hall.through(door.getPos(), eye.x * s, eye.y, Math.abs(eye.z));
        if (seen != null) {
            VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutoutNoCull(seen));
            float[][] at = {{-x, 0.0F, 0.0F, 1.0F}, {x, 0.0F, 1.0F, 1.0F}, {x, y, 1.0F, 0.0F}, {-x, y, 0.0F, 0.0F}};
            for (float[] c : at) {
                buf.vertex(p.getPositionMatrix(), c[0], c[1], 0.0F).color(1.0F, 1.0F, 1.0F, 1.0F).texture(c[2], c[3]).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
                    .normal(up.x, up.y, up.z).next();
            }
        }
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
}
