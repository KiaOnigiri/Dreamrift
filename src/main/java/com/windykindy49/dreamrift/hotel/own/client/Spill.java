package com.windykindy49.dreamrift.hotel.own.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.joml.Matrix4f;

/**
 * What the lamps of a room throw out of its open door: on the frame, on the leaf, on the path before it. No lamp stands there, so the world itself knows nothing of it; the
 * blocks are drawn once more over themselves, as bright as they would be, and so one sees grass and stones in the light and not a veil over them.
 */
final class Spill {
    /** How far it reaches from the threshold, out of an open door and from under a shut one; and into how many pieces the side of a block is cut, so that it fades and does not break off. */
    private static final double FAR = 4.8, UNDER = 1.9;
    private static final int CUT = 4;
    private static final Random RANDOM = Random.create();

    private final World world;
    private final Matrix4f p;
    private final BufferBuilder buf = Tessellator.getInstance().getBuffer();
    private final Vec3d eye, from;
    private final Direction out, aside;
    private final float strong;
    private final double far;
    /** Whether the door is shut, and what there is comes from under it. */
    private final boolean slit;

    private Spill(WorldRenderContext ctx, Vec3d from, Direction out, float strong, boolean slit) {
        this.world = ctx.world();
        this.p = ctx.matrixStack().peek().getPositionMatrix();
        this.eye = ctx.camera().getPos();
        this.out = out;
        this.aside = out.rotateYClockwise();
        this.from = from;
        this.strong = strong;
        this.slit = slit;
        this.far = slit ? UNDER : FAR;
    }

    /** Out of an open door. {@code door}: the lower half of it; {@code out}: which way the light falls. */
    static void draw(WorldRenderContext ctx, BlockPos door, Direction out, float strong) {
        draw(ctx, door, new Spill(ctx, Vec3d.ofBottomCenter(door).add(-out.getOffsetX() * 0.49, 0.0, -out.getOffsetZ() * 0.49), out, strong, false));
    }

    /** From under a shut one: {@code in} is how far behind the edge of the block the leaf stands on this side. */
    static void slit(WorldRenderContext ctx, BlockPos door, Direction out, double in, float strong) {
        draw(ctx, door, new Spill(ctx, Vec3d.ofBottomCenter(door).add(out.getOffsetX() * (0.5 - in), 0.0, out.getOffsetZ() * (0.5 - in)), out, strong, true));
    }

    private static void draw(WorldRenderContext ctx, BlockPos door, Spill s) {
        if (s.strong <= 0.0F) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-1.0F, -10.0F);
        RenderSystem.setShader(GameRenderer::getPositionColorTexProgram);
        RenderSystem.setShaderTexture(0, SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        s.buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR_TEXTURE);
        if (s.slit) {
            s.face(door.down(), Direction.UP);
        } else {
            s.frame(door);
        }
        s.ground(door);
        BufferRenderer.drawWithGlobalProgram(s.buf.end());
        RenderSystem.polygonOffset(0.0F, 0.0F);
        RenderSystem.disablePolygonOffset();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    /** The sides of the doorway, what is over it and under it, and the leaf that stands in it. */
    private void frame(BlockPos door) {
        for (BlockPos half : new BlockPos[]{door, door.up()}) {
            for (Direction d : new Direction[]{this.aside, this.aside.getOpposite()}) {
                this.face(half.offset(d), d.getOpposite());
            }
            BlockState leaf = this.world.getBlockState(half);
            if (leaf.getBlock() instanceof DoorBlock) {
                for (Direction d : new Direction[]{this.aside, this.aside.getOpposite()}) {
                    this.quads(leaf, half, d, true);
                }
            }
        }
        this.face(door.up(2), Direction.DOWN);
        this.face(door.down(), Direction.UP);
    }

    /** What lies before the door as far as the light goes: the ground, a step up or down, and whatever stands in its way. */
    private void ground(BlockPos door) {
        for (int z = 1; z <= (int)Math.ceil(this.far); z++) {
            for (int x = -2; x <= 2; x++) {
                BlockPos at = door.offset(this.out, z).offset(this.aside, x);
                if (Math.abs(x) - 0.5 > this.wide(z + 0.5)) {
                    continue;
                }
                for (int y = 1; y >= -3; y--) {
                    BlockPos here = at.up(y);
                    BlockState st = this.world.getBlockState(here);
                    if (st.isAir()) {
                        continue;
                    }
                    boolean whole = st.isOpaqueFullCube(this.world, here);
                    if (y == 1 && whole) {
                        // a wall: it is lit where it looks at the door
                        this.face(here, this.out.getOpposite());
                        continue;
                    }
                    if (y >= 0 && !whole) {
                        // grass, a flower, a fence: all of it stands in the light
                        this.quads(st, here, null, false);
                        for (Direction d : Direction.values()) {
                            this.quads(st, here, d, false);
                        }
                        if (st.getCollisionShape(this.world, here).isEmpty()) {
                            continue;
                        }
                        break;
                    }
                    if (y >= 0) {
                        this.face(here, this.out.getOpposite());
                    }
                    this.quads(st, here, Direction.UP, false);
                    this.quads(st, here, null, false);
                    break;
                }
            }
        }
    }

    private double wide(double z) {
        return this.slit ? 0.5 + z * 0.5 : 0.5 + Math.max(0.0, z - 1.0) * 0.46;
    }

    /** One side of a block, if there is anything before it but the block itself. */
    private void face(BlockPos at, Direction side) {
        BlockState st = this.world.getBlockState(at);
        if (st.getRenderType() == BlockRenderType.MODEL && !this.world.getBlockState(at.offset(side)).isOpaqueFullCube(this.world, at.offset(side))) {
            this.quads(st, at, side, false);
        }
    }

    /** The pictures a block has on this side of it ({@code null}: those that lie within it); with {@code all}, also those within it that look this way. */
    private void quads(BlockState st, BlockPos at, Direction side, boolean all) {
        if (st.getRenderType() != BlockRenderType.MODEL) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        BakedModel model = client.getBlockRenderManager().getModel(st);
        Vec3d off = st.getModelOffset(this.world, at);
        RANDOM.setSeed(st.getRenderingSeed(at));
        for (BakedQuad q : model.getQuads(st, side, RANDOM)) {
            this.quad(client, st, at, off, q);
        }
        if (all) {
            RANDOM.setSeed(st.getRenderingSeed(at));
            for (BakedQuad q : model.getQuads(st, null, RANDOM)) {
                if (q.getFace() == side) {
                    this.quad(client, st, at, off, q);
                }
            }
        }
    }

    private void quad(MinecraftClient client, BlockState st, BlockPos at, Vec3d off, BakedQuad q) {
        int tint = q.hasColor() ? client.getBlockColors().getColor(st, this.world, at, q.getColorIndex()) : -1;
        float r = (tint >> 16 & 255) / 255.0F, g = (tint >> 8 & 255) / 255.0F, b = (tint & 255) / 255.0F;
        int[] data = q.getVertexData();
        int size = data.length / 4;
        double[][] v = new double[4][5];
        for (int i = 0; i < 4; i++) {
            v[i][0] = at.getX() + off.x + Float.intBitsToFloat(data[i * size]);
            v[i][1] = at.getY() + off.y + Float.intBitsToFloat(data[i * size + 1]);
            v[i][2] = at.getZ() + off.z + Float.intBitsToFloat(data[i * size + 2]);
            v[i][3] = Float.intBitsToFloat(data[i * size + 4]);
            v[i][4] = Float.intBitsToFloat(data[i * size + 5]);
        }
        boolean beside = q.getFace().getAxis() == this.aside.getAxis(), upright = q.getFace().getAxis() != Direction.Axis.Y;
        if (upright && !st.getCollisionShape(this.world, at).isEmpty()) {
            // what looks away from the light has none of it: the back of the leaf, the far side of a fence
            double cx = (v[0][0] + v[2][0]) / 2.0 - this.from.x, cz = (v[0][2] + v[2][2]) / 2.0 - this.from.z;
            if (cx * q.getFace().getOffsetX() + cz * q.getFace().getOffsetZ() > -0.02) {
                return;
            }
        }
        for (int i = 0; i < CUT; i++) {
            for (int j = 0; j < CUT; j++) {
                double s0 = i / (double)CUT, s1 = (i + 1) / (double)CUT, t0 = j / (double)CUT, t1 = (j + 1) / (double)CUT;
                this.vertex(v, s0, t0, r, g, b, beside, upright);
                this.vertex(v, s1, t0, r, g, b, beside, upright);
                this.vertex(v, s1, t1, r, g, b, beside, upright);
                this.vertex(v, s0, t1, r, g, b, beside, upright);
            }
        }
    }

    private void vertex(double[][] v, double s, double t, float r, float g, float b, boolean beside, boolean upright) {
        double[] a = new double[5];
        for (int k = 0; k < 5; k++) {
            a[k] = MathHelper.lerp(t, MathHelper.lerp(s, v[0][k], v[1][k]), MathHelper.lerp(s, v[3][k], v[2][k]));
        }
        float l = this.light(a[0], a[1], a[2], beside) * (upright ? 0.86F : 1.0F);
        this.buf.vertex(this.p, (float)(a[0] - this.eye.x), (float)(a[1] - this.eye.y), (float)(a[2] - this.eye.z)).color(MathHelper.clamp(l * r, 0.0F, 1.0F), MathHelper.clamp(l * 0.80F * g, 0.0F, 1.0F), MathHelper.clamp(l * 0.50F * b, 0.0F, 1.0F), 1.0F).texture((float)a[3], (float)a[4]).next();
    }

    /** How much of it falls on this point: {@code beside} for what stands along the way it takes, as the frame does. */
    private float light(double x, double y, double z, boolean beside) {
        double dx = x - this.from.x, dz = z - this.from.z, way = dx * this.out.getOffsetX() + dz * this.out.getOffsetZ(), off = dx * this.aside.getOffsetX() + dz * this.aside.getOffsetZ();
        if (way < -0.02 || way >= this.far) {
            return 0.0F;
        }
        double k = Math.pow(1.0 - Math.max(0.0, way) / this.far, this.slit ? 3.0 : 1.7), u = Math.abs(off) / this.wide(way);
        if (this.slit || !beside || way > 1.05) {
            k *= u >= 1.0 ? 0.0 : 1.0 - Math.pow(u, 3.0);
        }
        double low = this.from.y - y, high = y - this.from.y - 2.0;
        if (this.slit && y > this.from.y + 0.15) {
            // (nothing of it rises)
            k *= Math.max(0.0, 1.0 - (y - this.from.y) * 2.2);
        } else if (low > 0.1) {
            k /= 1.0 + low * 0.7;
        } else if (high > 0.05 + Math.max(0.0, way - 1.0) * 0.4) {
            k = 0.0;
        }
        return (float)k * this.strong;
    }
}
