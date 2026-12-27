package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The paintings with one's own house on them: it stands in a hall, on some a speck, on others so near that one sees the door. They are painted here, of
 * what the house looks like from outside and of the colours of its floor and its walls, one painting for each step of nearness.
 */
public final class Canvases {
    /** Three blocks by two, sixteen dots a block, and a frame of two dots about it. */
    private static final int WIDE = 48, HIGH = 32, FRAME = 2;
    private static final int STEPS = 8;
    private static final Identifier[] PAINTED = new Identifier[STEPS];

    private record Hung(BlockPos at, Direction out, int far) {
    }

    private static List<Hung> all = List.of();

    private Canvases() {
    }

    /** What is told of the scene has come: the paintings are painted, if there are any in it. */
    static void scene(NbtCompound more) {
        List<Hung> hung = new ArrayList<>();
        for (NbtElement e : more.getList("canvases", NbtElement.COMPOUND_TYPE)) {
            NbtCompound n = (NbtCompound)e;
            hung.add(new Hung(BlockPos.fromLong(n.getLong("at")), Direction.byId(n.getByte("out")), MathHelper.clamp(n.getByte("far"), 0, STEPS - 1)));
        }
        all = hung;
        if (hung.isEmpty()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        for (int far = 0; far < STEPS; far++) {
            NativeImage image = paint(more, far);
            Identifier id = Dreamrift.id("waking_canvas_" + far);
            client.getTextureManager().registerTexture(id, new NativeImageBackedTexture(image));
            PAINTED[far] = id;
        }
    }

    // ------------------------------------------------------------------------------------------------ painting

    private static int mix(int a, int b, float t) {
        int r = Math.round(MathHelper.lerp(t, a >> 16 & 255, b >> 16 & 255)), g = Math.round(MathHelper.lerp(t, a >> 8 & 255, b >> 8 & 255)), bl = Math.round(MathHelper.lerp(t, a & 255, b & 255));
        return r << 16 | g << 8 | bl;
    }

    private static int lit(int c, float by) {
        return MathHelper.clamp(Math.round((c >> 16 & 255) * by), 0, 255) << 16 | MathHelper.clamp(Math.round((c >> 8 & 255) * by), 0, 255) << 8 | MathHelper.clamp(Math.round((c & 255) * by), 0, 255);
    }

    static NativeImage paint(NbtCompound more, int far) {
        int[][] px = pixels(more, far);
        NativeImage image = new NativeImage(px[0].length, px.length, false);
        for (int y = 0; y < px.length; y++) {
            for (int x = 0; x < px[y].length; x++) {
                int c = px[y][x];
                image.setColor(x, y, 0xFF000000 | (c & 255) << 16 | c & 0xFF00 | c >> 16 & 255);
            }
        }
        return image;
    }

    /** How light a colour is, as one sees it: 0 to 255. */
    private static float light(int c) {
        return 0.3F * (c >> 16 & 255) + 0.59F * (c >> 8 & 255) + 0.11F * (c & 255);
    }

    /** The gaps one looks through, from the last to the nearest, and how much of its own colour what lies between them has: each hall is of flat tones. */
    private static final float[] GAPS = {0.2F, 0.36F, 0.62F}, OWN = {0.0F, 0.26F, 0.58F, 0.94F};

    /** One picture, frame and all: a hall that runs away from the eye, gap behind gap, full of light, and in it, so many halls off, the house. */
    public static int[][] pixels(NbtCompound more, int far) {
        int floor = more.getInt("floor"), wall = more.getInt("wall"), low = more.getInt("low"), ceiling = more.getInt("ceiling"), carpet = more.getInt("carpet");
        int[] front = more.getIntArray("front");
        int fw = Math.max(1, more.getInt("frontWide")), fh = Math.max(1, front.length / fw), door = more.getInt("door");
        int[][] px = new int[HIGH][WIDE];
        // the hall: its end is where the lines run together, a little above the middle; and there it is all light
        float hx = WIDE / 2.0F, hy = HIGH * 0.5F;
        int air = mix(mix(wall, 0xFFF1D0, 0.72F), 0xBFD2EE, 0.12F);
        for (int y = 0; y < HIGH; y++) {
            for (int x = 0; x < WIDE; x++) {
                float dx = (x + 0.5F - hx) / (WIDE * 0.5F), up = (hy - y - 0.5F) / (HIGH * 0.5F), down = (y + 0.5F - hy) / (HIGH * 0.5F);
                float side = Math.abs(dx), deep = Math.max(side, Math.max(up, down));
                int hall = 0;
                while (hall < GAPS.length && deep > GAPS[hall]) {
                    hall++;
                }
                int c;
                if (deep == side) {
                    c = down > side * 0.5F ? lit(low, 0.96F) : lit(wall, 1.0F);
                    c = lit(c, dx < 0 ? 0.8F : 0.94F);
                } else if (up > down) {
                    c = lit(ceiling, 0.62F);
                    float beam = (x + 0.5F - hx) / Math.max(0.6F, hy - y - 0.5F) * 1.6F;
                    if (hall > 1 && beam - Math.floor(beam) < 0.2F) {
                        c = lit(c, 0.8F);
                    }
                } else {
                    c = lit(floor, 1.12F);
                    // boards, narrower the farther off
                    float plank = (x + 0.5F - hx) / Math.max(0.6F, y + 0.5F - hy) * 2.6F;
                    if (hall > 1 && plank - Math.floor(plank) < 0.15F) {
                        c = lit(c, 0.84F);
                    }
                    if (Math.abs(x + 0.5F - hx) < (y + 0.5F - hy) * 0.28F) {
                        c = lit(carpet, 1.0F);
                    }
                }
                // the farther, the more of the light between
                px[y][x] = mix(air, c, OWN[hall]);
            }
        }
        // the frames of the gaps one looks through
        for (float d : GAPS) {
            int x0 = Math.round(hx - d * WIDE * 0.5F), x1 = Math.round(hx + d * WIDE * 0.5F) - 1, y0 = Math.round(hy - d * HIGH * 0.5F), y1 = Math.round(hy + d * HIGH * 0.5F);
            int post = mix(air, lit(wall, 0.52F), 0.12F + d * 0.95F);
            for (int y = Math.max(0, y0); y <= Math.min(HIGH - 1, y1); y++) {
                px[y][Math.max(0, x0)] = post;
                px[y][Math.min(WIDE - 1, x1)] = post;
            }
            for (int x = Math.max(0, x0); x <= Math.min(WIDE - 1, x1); x++) {
                px[Math.max(0, y0)][x] = post;
            }
        }
        // the house, as big as it is near; at the last step one stands before its door
        float[] tall = {0.0F, 27.0F, 20.0F, 15.0F, 11.0F, 8.0F, 6.0F, 4.0F};
        float scale = far == 0 ? 5.0F : tall[far] / fh;
        if (far > 0) {
            scale = Math.min(scale, WIDE * (0.88F - far * 0.05F) / fw);
        }
        float ground = far == 0 ? HIGH - 1.0F : hy + 1.0F + (HIGH - 2.5F - hy) * MathHelper.clamp(tall[far] / 27.0F, 0.0F, 1.0F), left = far == 0 ? hx - (door + 0.5F) * scale : hx - fw * scale / 2.0F;
        boolean[][] house = new boolean[HIGH][WIDE];
        for (int y = 0; y < HIGH; y++) {
            for (int x = 0; x < WIDE; x++) {
                float u = (x + 0.5F - left) / scale, v = fh - (ground - y - 0.5F) / scale;
                if (u < 0 || v < 0 || u >= fw || v >= fh) {
                    continue;
                }
                // of all the dots of the house that fall on this dot of the painting the mean, or it would crumble when it is small
                int n = 0, r = 0, g = 0, b = 0, all = 0, glow = 0;
                float half = Math.max(0.0F, 0.5F / scale - 0.5F);
                for (int j = Math.max(0, (int)Math.floor(v - half)); j <= Math.min(fh - 1, (int)Math.floor(v + half)); j++) {
                    for (int i = Math.max(0, (int)Math.floor(u - half)); i <= Math.min(fw - 1, (int)Math.floor(u + half)); i++) {
                        int c = front[j * fw + i];
                        all++;
                        if (c != 0) {
                            n++;
                            r += c >> 16 & 255;
                            g += c >> 8 & 255;
                            b += c & 255;
                            glow += (c & 0xFFFFFF) == 0xF2DC96 ? 1 : 0;
                        }
                    }
                }
                if (n > 0 && n * 2 >= all) {
                    int c = r / n << 16 | g / n << 8 | b / n;
                    // there is light in its windows, however far off it is; and the rest of it stands out against the light behind
                    c = glow * 2 >= n || glow > 0 && scale < 1.0F ? mix(c, 0xFFE58A, 0.8F) : lit(c, light(c) > 92.0F ? 0.94F : 1.22F);
                    px[y][x] = mix(c, air, far * 0.028F);
                    house[y][x] = true;
                }
            }
        }
        if (scale >= 2.0F) {
            // near enough for one to see the door: it is a leaf with an edge, two lights above and a handle
            int x0 = Math.round(left + door * scale), wide = Math.max(3, Math.round(scale)), tallDoor = Math.round(scale * 2.0F), y1 = Math.round(ground);
            int leaf = 0;
            for (int j = Math.max(0, fh - 2); j < fh; j++) {
                leaf = door >= 0 && door < fw && front[j * fw + door] != 0 ? front[j * fw + door] : leaf;
            }
            for (int j = 0; leaf != 0 && j < tallDoor; j++) {
                for (int i = 0; i < wide; i++) {
                    int x = x0 + i, y = y1 - 1 - j;
                    if (x >= 0 && x < WIDE && y >= 0 && y < HIGH) {
                        boolean edge = wide > 3 && (i == 0 || i == wide - 1) || j == tallDoor - 1;
                        px[y][x] = i == wide - (wide > 3 ? 2 : 1) && j == tallDoor / 2 - 1 ? 0xF0CC62 : lit(leaf, edge ? 0.55F : j == tallDoor - 2 || wide > 3 && j == tallDoor - 3 ? 1.6F : 0.95F);
                    }
                }
            }
        }
        if (far > 0) {
            // a dark line about it, and under it its shadow
            int[][] was = new int[HIGH][];
            for (int y = 0; y < HIGH; y++) {
                was[y] = px[y].clone();
            }
            for (int y = 0; y < HIGH; y++) {
                for (int x = 0; x < WIDE; x++) {
                    if (!house[y][x] && (y > 0 && house[y - 1][x] || y + 1 < HIGH && house[y + 1][x] || x > 0 && house[y][x - 1] || x + 1 < WIDE && house[y][x + 1])) {
                        boolean under = y > 0 && house[y - 1][x];
                        px[y][x] = mix(was[y][x], 0x24141A, (under ? 0.62F : 0.5F) - far * 0.035F);
                    }
                }
            }
        }
        int[][] out = new int[HIGH + FRAME * 2][WIDE + FRAME * 2];
        int[] frame = {0x4A331F, 0x8A6238, 0x6B4A2B, 0xB4864C};
        for (int y = 0; y < out.length; y++) {
            for (int x = 0; x < out[y].length; x++) {
                int in = Math.min(Math.min(x, out[y].length - 1 - x), Math.min(y, out.length - 1 - y)), c;
                if (in < FRAME) {
                    boolean lightSide = y < FRAME && x >= y && x < out[y].length - y || x < FRAME && y >= x && y < out.length - x;
                    c = in == 0 ? lightSide ? frame[1] : frame[0] : lightSide ? frame[3] : frame[2];
                } else {
                    c = px[y - FRAME][x - FRAME];
                    // in few tones, and flat
                    c = (c >> 16 & 255) / 8 * 8 + 4 << 16 | (c >> 8 & 255) / 8 * 8 + 4 << 8 | (c & 255) / 8 * 8 + 4;
                }
                out[y][x] = c;
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------ and hanging them

    static void draw(WorldRenderContext context, MatrixStack matrices, Vec3d cam) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (all.isEmpty() || client.world == null) {
            return;
        }
        float w = (WIDE + FRAME * 2) / 32.0F, h = (HIGH + FRAME * 2) / 32.0F, thick = 0.0625F;
        for (Hung one : all) {
            Vec3d mid = Vec3d.ofCenter(one.at).add(one.out.getOffsetX() * (-0.5 + thick), 0.0, one.out.getOffsetZ() * (-0.5 + thick));
            if (PAINTED[one.far] == null || mid.squaredDistanceTo(cam) > 72.0 * 72.0 || context.frustum() != null && !context.frustum().isVisible(Box.of(mid, 3.4, 2.4, 3.4))) {
                continue;
            }
            // a painting is seen, however little light there is on it: there is light enough in it
            int light = Math.max(WorldRenderer.getLightmapCoordinates(client.world, one.at), LightmapTextureManager.pack(13, 0));
            VertexConsumer v = context.consumers().getBuffer(RenderLayer.getEntitySolid(PAINTED[one.far]));
            Direction right = one.out.rotateYCounterclockwise();
            Matrix4f m = matrices.peek().getPositionMatrix();
            Matrix3f n = matrices.peek().getNormalMatrix();
            float rx = right.getOffsetX(), rz = right.getOffsetZ(), ox = one.out.getOffsetX(), oz = one.out.getOffsetZ();
            float x = (float)mid.x, y = (float)mid.y, z = (float)mid.z;
            quad(v, m, n, light, ox, 0.0F, oz, new float[][]{{x - rx * w, y + h, z - rz * w, 0, 0}, {x - rx * w, y - h, z - rz * w, 0, 1}, {x + rx * w, y - h, z + rz * w, 1, 1}, {x + rx * w, y + h, z + rz * w, 1, 0}});
            // its edges, a dot thick
            float bx = -ox * thick, bz = -oz * thick, e = 1.0F / (WIDE + FRAME * 2);
            quad(v, m, n, light, 0.0F, 1.0F, 0.0F, new float[][]{{x - rx * w + bx, y + h, z - rz * w + bz, 0, 0}, {x - rx * w, y + h, z - rz * w, 0, e}, {x + rx * w, y + h, z + rz * w, 1, e}, {x + rx * w + bx, y + h, z + rz * w + bz, 1, 0}});
            quad(v, m, n, light, 0.0F, -1.0F, 0.0F, new float[][]{{x - rx * w, y - h, z - rz * w, 0, 1}, {x - rx * w + bx, y - h, z - rz * w + bz, 0, 1 - e}, {x + rx * w + bx, y - h, z + rz * w + bz, 1, 1 - e}, {x + rx * w, y - h, z + rz * w, 1, 1}});
            quad(v, m, n, light, -rx, 0.0F, -rz, new float[][]{{x - rx * w + bx, y + h, z - rz * w + bz, 0, 0}, {x - rx * w + bx, y - h, z - rz * w + bz, 0, 1}, {x - rx * w, y - h, z - rz * w, e, 1}, {x - rx * w, y + h, z - rz * w, e, 0}});
            quad(v, m, n, light, rx, 0.0F, rz, new float[][]{{x + rx * w, y + h, z + rz * w, 1 - e, 0}, {x + rx * w, y - h, z + rz * w, 1 - e, 1}, {x + rx * w + bx, y - h, z + rz * w + bz, 1, 1}, {x + rx * w + bx, y + h, z + rz * w + bz, 1, 0}});
        }
    }

    private static void quad(VertexConsumer v, Matrix4f m, Matrix3f n, int light, float nx, float ny, float nz, float[][] c) {
        for (float[] p : c) {
            v.vertex(m, p[0], p[1], p[2]).color(255, 255, 255, 255).texture(p[3], p[4]).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, nz).next();
        }
    }
}
