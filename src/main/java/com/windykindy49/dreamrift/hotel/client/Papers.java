package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * The paper of a wall drawn once more where something presses from behind it: texel for texel the paper of the blocks there, and as much higher as it is pressed. Also the skins of whoever is
 * papered like the wall they come from.
 */
final class Papers {
    /** How far the paper stands off the wall at a point of the patch, in blocks: to the right of its middle, and up from its foot. */
    interface Height {
        float at(float x, float y);
    }

    /** The patch, in sixteenths of a block: so many to either side, so many up. */
    private final int wide, high;
    private final float[][] height;
    /** The light on the wall, in the middle of each of the blocks the patch lies on: of lamps, and of the sky. */
    private final float[][] lamps, sky;
    private final int across, up;
    private int column, row;

    Papers(int wide, int high) {
        this.wide = wide;
        this.high = high;
        this.height = new float[wide * 2 + 1][high + 1];
        this.across = MathHelper.ceil(wide / 8.0F) + 2;
        this.up = MathHelper.ceil(high / 16.0F) + 2;
        this.lamps = new float[this.across][this.up];
        this.sky = new float[this.across][this.up];
    }

    /** What a wall is papered with there, or null if it is not, or the paper is torn. */
    static Sprite paper(World world, BlockPos wall) {
        BlockState st = world.getBlockState(wall);
        return st.getBlock() instanceof Fittings.Wallpaper && !st.get(Fittings.Wallpaper.TORN) ? MinecraftClient.getInstance().getBlockRenderManager().getModels().getModelParticleSprite(st) : null;
    }

    /** Takes down the light of the air before the wall, block by block; where there is no air it is that of the nearest there is. */
    void light(World world, Direction face, double px, double py, double pz) {
        Direction right = face.rotateYCounterclockwise();
        double along = right.getOffsetX() * px + right.getOffsetZ() * pz;
        this.column = MathHelper.floor(along - this.wide / 16.0 - 0.5);
        this.row = MathHelper.floor(py - 0.5);
        BlockPos before = BlockPos.ofFloored(px + face.getOffsetX() * 0.5, py + 0.1, pz + face.getOffsetZ() * 0.5);
        boolean x = right.getAxis() == Direction.Axis.X;
        int sign = right.getDirection() == Direction.AxisDirection.POSITIVE ? 1 : -1;
        for (int i = 0; i < this.across; i++) {
            int a = MathHelper.floor(sign * (this.column + i + 0.5));
            for (int j = 0; j < this.up; j++) {
                BlockPos b = new BlockPos(x ? a : before.getX(), this.row + j, x ? before.getZ() : a);
                boolean shut = world.getBlockState(b).isOpaqueFullCube(world, b);
                int l = shut ? 0 : WorldRenderer.getLightmapCoordinates(world, b);
                this.lamps[i][j] = shut ? -1.0F : l & 0xFFFF;
                this.sky[i][j] = shut ? -1.0F : l >> 16 & 0xFFFF;
            }
        }
        for (int turn = 0; turn < 3; turn++) {
            for (int i = 0; i < this.across; i++) {
                for (int j = 0; j < this.up; j++) {
                    for (int k = 0; k < 4 && this.lamps[i][j] < 0.0F; k++) {
                        int u = i + (k == 0 ? -1 : k == 1 ? 1 : 0), v = j + (k == 2 ? 1 : k == 3 ? -1 : 0);
                        if (u >= 0 && u < this.across && v >= 0 && v < this.up && this.lamps[u][v] >= 0.0F) {
                            this.lamps[i][j] = this.lamps[u][v];
                            this.sky[i][j] = this.sky[u][v];
                        }
                    }
                }
            }
        }
    }

    /** The light at a point of the wall, run from the middle of one block to that of the next. */
    int lit(double along, double y) {
        float a = MathHelper.clamp((float)(along - this.column - 0.5), 0.0F, this.across - 1.001F), b = MathHelper.clamp((float)(y - this.row - 0.5), 0.0F, this.up - 1.001F);
        int i = (int)a, j = (int)b;
        return (int)Math.max(0.0F, run(this.lamps, i, j, a - i, b - j)) | (int)Math.max(0.0F, run(this.sky, i, j, a - i, b - j)) << 16;
    }

    private static float run(float[][] l, int i, int j, float a, float b) {
        return MathHelper.lerp(b, MathHelper.lerp(a, l[i][j], l[i + 1][j]), MathHelper.lerp(a, l[i][j + 1], l[i + 1][j + 1]));
    }

    /** Draws the patch; px, py, pz: its foot, in the plane of the wall, in the middle; the matrix stands there. {@link #light} is to be asked for first. */
    void draw(World world, Direction face, double px, double py, double pz, Height how, MatrixStack m, VertexConsumerProvider consumers) {
        Direction right = face.rotateYCounterclockwise();
        for (int i = 0; i <= this.wide * 2; i++) {
            for (int j = 0; j <= this.high; j++) {
                this.height[i][j] = how.at((i - this.wide) / 16.0F, j / 16.0F);
            }
        }
        double along = right.getOffsetX() * px + right.getOffsetZ() * pz;
        float shade = face.getAxis() == Direction.Axis.Z ? 0.8F : 0.6F;
        VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE));
        MatrixStack.Entry p = m.peek();
        Sprite here = null;
        long at = Long.MIN_VALUE;
        for (int i = 0; i < this.wide * 2; i++) {
            for (int j = 0; j < this.high; j++) {
                float h00 = this.height[i][j], h10 = this.height[i + 1][j], h01 = this.height[i][j + 1], h11 = this.height[i + 1][j + 1];
                if (Math.abs(h00) + Math.abs(h10) + Math.abs(h01) + Math.abs(h11) < 0.006F) {
                    continue;
                }
                float x0 = (i - this.wide) / 16.0F, y0 = j / 16.0F, cx = x0 + 0.03125F, cy = y0 + 0.03125F;
                double wx = px + right.getOffsetX() * cx - face.getOffsetX() * 0.5, wy = py + cy, wz = pz + right.getOffsetZ() * cx - face.getOffsetZ() * 0.5;
                long b = BlockPos.asLong(MathHelper.floor(wx), MathHelper.floor(wy), MathHelper.floor(wz));
                if (b != at) {
                    at = b;
                    here = paper(world, BlockPos.fromLong(b));
                }
                if (here == null) {
                    continue;
                }
                float gx = (h10 + h11 - h00 - h01) * 8.0F, gy = (h01 + h11 - h00 - h10) * 8.0F;
                // the pattern is drawn along with the paper
                int iu = Math.floorMod(MathHelper.floor((along + cx + gx * 0.045F) * 16.0), 16), iv = 15 - Math.floorMod(MathHelper.floor((py + cy + gy * 0.045F) * 16.0), 16);
                float s = MathHelper.clamp(1.0F + gx * 0.42F - gy * 0.52F, 0.30F, 1.42F);
                s = Math.round(s * 11.0F) / 11.0F * shade;
                float u0 = here.getFrameU(iu + 0.04), u1 = here.getFrameU(iu + 0.96), v0 = here.getFrameV(iv + 0.04), v1 = here.getFrameV(iv + 0.96), z = 0.004F;
                int near = this.lit(along + cx, py + cy);
                vertex(buf, p, face, right, x0, y0, h00 + z, u0, v1, s, near);
                vertex(buf, p, face, right, x0 + 0.0625F, y0, h10 + z, u1, v1, s, near);
                vertex(buf, p, face, right, x0 + 0.0625F, y0 + 0.0625F, h11 + z, u1, v0, s, near);
                vertex(buf, p, face, right, x0, y0 + 0.0625F, h01 + z, u0, v0, s, near);
            }
        }
    }

    static void vertex(VertexConsumer buf, MatrixStack.Entry p, Direction face, Direction right, float x, float y, float out, float u, float v, float s, int light) {
        // (lit from above whichever way it looks: the light on the wall has been reckoned already)
        s = Math.min(1.0F, s);
        buf.vertex(p.getPositionMatrix(), right.getOffsetX() * x + face.getOffsetX() * out, y, right.getOffsetZ() * x + face.getOffsetZ() * out).color(s, s, s, 1.0F).texture(u, v)
            .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0.0F, 1.0F, 0.0F).next();
    }

    // ------------------------------------------------------------------------------------------------ the forms that press

    /** How far a point is from a rounded stick between two others; less than nothing inside of it. */
    static float limb(float x, float y, float ax, float ay, float bx, float by, float r) {
        float dx = bx - ax, dy = by - ay, k = MathHelper.clamp(((x - ax) * dx + (y - ay) * dy) / Math.max(1.0E-5F, dx * dx + dy * dy), 0.0F, 1.0F);
        return MathHelper.sqrt(MathHelper.square(x - ax - dx * k) + MathHelper.square(y - ay - dy * k)) - r;
    }

    /** Runs two forms together as clay does. */
    static float join(float a, float b, float k) {
        float h = MathHelper.clamp(0.5F + 0.5F * (b - a) / k, 0.0F, 1.0F);
        return MathHelper.lerp(h, b, a) - k * h * (1.0F - h);
    }

    // ------------------------------------------------------------------------------------------------ papered like the wall

    private static final Map<Identifier, Identifier> SUITS = new HashMap<>();
    private static final Identifier SKIN = Dreamrift.id("textures/entity/hotel_paperer.png"), MAP = Dreamrift.id("textures/entity/hotel_paperer_map.png");
    private static ResourceManager from;

    /** The skin of the Paperer cut from this paper. It is made the first time somebody of that paper is seen: his own skin, and where the map says so the texel of the wallpaper. */
    static Identifier suit(Sprite paper) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (from != client.getResourceManager()) {
            from = client.getResourceManager();
            SUITS.clear();
        }
        return paper == null ? SKIN : SUITS.computeIfAbsent(paper.getContents().getId(), Papers::cut);
    }

    /** Everything is cut anew when the pictures have been read anew. */
    static void forget() {
        SUITS.clear();
    }

    private static NativeImage read(Identifier id) throws IOException {
        try (InputStream in = MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(id).getInputStream()) {
            return NativeImage.read(in);
        }
    }

    private static Identifier cut(Identifier paper) {
        try (NativeImage map = read(MAP); NativeImage wall = read(paper.withPath(p -> "textures/" + p + ".png"))) {
            NativeImage skin = read(SKIN);
            for (int x = 0; x < skin.getWidth(); x++) {
                for (int y = 0; y < skin.getHeight(); y++) {
                    int w = map.getColor(x, y);
                    if ((w >>> 24) == 0) {
                        continue;
                    }
                    int c = wall.getColor((w & 0xFF) % wall.getWidth(), (w >> 8 & 0xFF) % wall.getHeight());
                    float s = (w >> 16 & 0xFF) / 160.0F;
                    int r = Math.min(255, (int)((c & 0xFF) * s)), g = Math.min(255, (int)((c >> 8 & 0xFF) * s)), b = Math.min(255, (int)((c >> 16 & 0xFF) * s));
                    skin.setColor(x, y, 0xFF000000 | b << 16 | g << 8 | r);
                }
            }
            return MinecraftClient.getInstance().getTextureManager().registerDynamicTexture("dreamrift_paperer", new NativeImageBackedTexture(skin));
        } catch (IOException e) {
            Dreamrift.LOG.warn("No skin for the Paperer from {}", paper, e);
            return SKIN;
        }
    }
}
