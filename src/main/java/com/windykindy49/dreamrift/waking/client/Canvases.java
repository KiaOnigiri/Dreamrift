package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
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

    /** One picture: a hall that runs away from the eye, gap behind gap, and in it, so many halls off, the house. */
    static NativeImage paint(NbtCompound more, int far) {
        int floor = more.getInt("floor"), wall = more.getInt("wall"), low = more.getInt("low"), ceiling = more.getInt("ceiling"), carpet = more.getInt("carpet");
        int[] front = more.getIntArray("front");
        int fw = Math.max(1, more.getInt("frontWide")), fh = front.length / fw, door = more.getInt("door");
        int[][] px = new int[HIGH][WIDE];
        // the hall: its end is where the lines run together, a little above the middle
        float hx = WIDE / 2.0F, hy = HIGH * 0.52F;
        int air = mix(mix(wall, ceiling, 0.5F), 0xFFE9BE, 0.45F);
        for (int y = 0; y < HIGH; y++) {
            for (int x = 0; x < WIDE; x++) {
                float dx = (x + 0.5F - hx) / (WIDE * 0.5F), up = (hy - y - 0.5F) / (HIGH * 0.52F), down = (y + 0.5F - hy) / (HIGH * 0.48F);
                float side = Math.abs(dx), deep = Math.max(side, Math.max(up, down));
                int c;
                if (deep == side) {
                    c = down > side * 0.55F ? low : wall;
                    c = lit(c, 0.62F + 0.2F * (dx < 0 ? 0.6F : 1.0F));
                } else if (up > down) {
                    c = lit(ceiling, 0.55F);
                } else {
                    c = lit(floor, 0.92F);
                    // boards, narrower the farther off
                    float plank = (x + 0.5F - hx) / Math.max(0.6F, y + 0.5F - hy) * 3.1F;
                    if (plank - Math.floor(plank) < 0.16F) {
                        c = lit(c, 0.86F);
                    }
                    if (Math.abs(x + 0.5F - hx) < (y + 0.5F - hy) * 0.3F) {
                        c = lit(carpet, 0.86F);
                    }
                }
                // the farther, the more of the light between
                px[y][x] = mix(air, c, MathHelper.clamp((deep - 0.08F) * 1.25F, 0.0F, 1.0F));
            }
        }
        // the frames of the gaps one looks through
        for (float d : new float[]{0.22F, 0.4F, 0.68F}) {
            int x0 = Math.round(hx - d * WIDE * 0.5F), x1 = Math.round(hx + d * WIDE * 0.5F) - 1, y0 = Math.round(hy - d * HIGH * 0.52F), y1 = Math.round(hy + d * HIGH * 0.48F);
            int post = mix(air, lit(wall, 0.45F), 0.3F + d * 0.8F);
            for (int y = Math.max(0, y0); y <= Math.min(HIGH - 1, y1); y++) {
                px[y][Math.max(0, x0)] = post;
                px[y][Math.min(WIDE - 1, x1)] = post;
            }
            for (int x = Math.max(0, x0); x <= Math.min(WIDE - 1, x1); x++) {
                px[Math.max(0, y0)][x] = post;
            }
        }
        // the house, as big as it is near; at the last step one stands before its door
        float[] tall = {0.0F, 25.0F, 19.0F, 14.0F, 10.0F, 7.0F, 5.0F, 3.2F};
        float scale = far == 0 ? 3.4F : tall[far] / fh;
        if (far > 0) {
            scale = Math.min(scale, WIDE * (0.86F - far * 0.05F) / fw);
        }
        float ground = far == 0 ? HIGH - 1.0F : hy + 1.0F + (HIGH - 3.0F - hy) * MathHelper.clamp(tall[far] / 26.0F, 0.0F, 1.0F), left = far == 0 ? hx - (door + 0.5F) * scale : hx - fw * scale / 2.0F;
        for (int y = 0; y < HIGH; y++) {
            for (int x = 0; x < WIDE; x++) {
                float u = (x + 0.5F - left) / scale, v = fh - (ground - y - 0.5F) / scale;
                if (u < 0 || v < 0 || u >= fw || v >= fh) {
                    continue;
                }
                // of all the dots of the house that fall on this dot of the painting the mean, or it would crumble when it is small
                int n = 0, r = 0, g = 0, b = 0;
                float half = Math.max(0.0F, 0.5F / scale - 0.5F);
                for (int j = Math.max(0, (int)Math.floor(v - half)); j <= Math.min(fh - 1, (int)Math.floor(v + half)); j++) {
                    for (int i = Math.max(0, (int)Math.floor(u - half)); i <= Math.min(fw - 1, (int)Math.floor(u + half)); i++) {
                        int c = front[j * fw + i];
                        if (c != 0) {
                            n++;
                            r += c >> 16 & 255;
                            g += c >> 8 & 255;
                            b += c & 255;
                        }
                    }
                }
                int all = (Math.min(fh - 1, (int)Math.floor(v + half)) - Math.max(0, (int)Math.floor(v - half)) + 1) * (Math.min(fw - 1, (int)Math.floor(u + half)) - Math.max(0, (int)Math.floor(u - half)) + 1);
                if (n * 2 >= all && n > 0) {
                    int c = r / n << 16 | g / n << 8 | b / n;
                    px[y][x] = mix(c, air, far * 0.035F);
                }
            }
        }
        if (far > 0) {
            // it stands on its shadow
            int y = Math.min(HIGH - 1, Math.round(ground));
            for (int x = Math.max(0, Math.round(left) - 1); x <= Math.min(WIDE - 1, Math.round(left + fw * scale)); x++) {
                px[y][x] = lit(px[y][x], 0.68F);
            }
        }
        NativeImage image = new NativeImage(WIDE + FRAME * 2, HIGH + FRAME * 2, false);
        int[] frame = {0x3B2A1C, 0x7A5733, 0x5C4026, 0x99703F};
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int in = Math.min(Math.min(x, image.getWidth() - 1 - x), Math.min(y, image.getHeight() - 1 - y)), c;
                if (in < FRAME) {
                    boolean lightSide = y < FRAME || x < FRAME && y < image.getHeight() - FRAME;
                    c = in == 0 ? lightSide ? frame[1] : frame[0] : lightSide ? frame[3] : frame[2];
                } else {
                    int qx = x - FRAME, qy = y - FRAME;
                    c = px[qy][qx];
                    // laid on with a brush, dab by dab, in few tones
                    int dab = (qx * 7 + qy * 13 + (qx >> 1) * 5 + (qy >> 1) * 11) & 7;
                    c = lit(c, 0.955F + dab * 0.012F);
                    c = (c >> 16 & 255) / 9 * 9 + 4 << 16 | (c >> 8 & 255) / 9 * 9 + 4 << 8 | (c & 255) / 9 * 9 + 4;
                }
                image.setColor(x, y, 0xFF000000 | (c & 255) << 16 | c & 0xFF00 | c >> 16 & 255);
            }
        }
        return image;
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
            int light = WorldRenderer.getLightmapCoordinates(client.world, one.at);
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
