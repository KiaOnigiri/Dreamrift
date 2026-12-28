package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.Dreamrift;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

/**
 * The corridor behind a door to nowhere. There is no such place: from wherever somebody looks into the opening of the door, a ray goes through each point of it into a corridor that is a good deal longer than the
 * door is thick, and what it meets there is painted on that point. So one can look into it from the side, and nothing of it is to be seen past the frame. Its walls, with the light of their lamps on them, are one
 * picture, textures/entity/nowhere_hall.png.
 */
final class Hall {
    /** The opening, in sixteenths of a block, and how many points there are to one of them. */
    static final int WIDE = 14, HIGH = 31;
    private static final int FINE = 4, W = WIDE * FINE, H = HIGH * FINE;
    /** The corridor: half its width, its height, its length. Whoever steps to the side sees it move a little less than it would. */
    private static final float HALF = 10.0F, TALL = 36.0F, LONG = 192.0F, ASIDE = 0.8F;
    /** Where on the picture its sides are: the right wall, the left one, the floor, the ceiling, the end; from left to right, from above, how long and how high. */
    private static final int[][] SIDES = {{0, 0, 192, 36}, {0, 36, 192, 36}, {0, 72, 192, 20}, {0, 92, 192, 20}, {192, 0, 20, 36}};
    /** The farther off, the coarser what is looked at: each side is there in as many sizes, each half of the one before. */
    private static final int SIZES = 4;
    /** So many doors can stand open at once before whoever looks on. */
    private static final View[] VIEWS = new View[4];

    private final int[][][] sides = new int[SIDES.length][SIZES][];

    /** What is seen through one door. */
    private static final class View {
        private final Identifier id;
        private final NativeImageBackedTexture picture = new NativeImageBackedTexture(W, H, false);
        private BlockPos door;
        private float x, y, away;
        private long seen;

        private View(int n) {
            this.id = Dreamrift.id("dynamic/nowhere_hall_" + n);
            MinecraftClient.getInstance().getTextureManager().registerTexture(this.id, this.picture);
        }
    }

    Hall() {
        try (InputStream in = MinecraftClient.getInstance().getResourceManager().open(Dreamrift.id("textures/entity/nowhere_hall.png")); NativeImage all = NativeImage.read(in)) {
            for (int s = 0; s < SIDES.length; s++) {
                int[] at = SIDES[s];
                int w = at[2], h = at[3];
                int[] of = new int[w * h];
                for (int i = 0; i < of.length; i++) {
                    of[i] = all.getColor((at[0] + i % w) * all.getWidth() / 256, (at[1] + i / w) * all.getHeight() / 128) | 0xFF000000;
                }
                this.sides[s][0] = of;
                for (int k = 1; k < SIZES; k++) {
                    this.sides[s][k] = of = half(of, w, w /= 2, h /= 2);
                }
            }
        } catch (IOException | RuntimeException e) {
            // (a pack of pictures that has spoilt it: then it is only dark in there)
            Dreamrift.LOG.warn("There is nothing behind the door to nowhere", e);
            this.sides[0][0] = null;
        }
    }

    /** The same at half the size: of four points their mean. */
    private static int[] half(int[] of, int was, int w, int h) {
        int[] out = new int[w * h];
        for (int i = 0; i < out.length; i++) {
            int a = i / w * 2 * was + i % w * 2, c = 0xFF000000;
            for (int shift = 0; shift < 24; shift += 8) {
                c |= ((of[a] >> shift & 255) + (of[a + 1] >> shift & 255) + (of[a + was] >> shift & 255) + (of[a + was + 1] >> shift & 255) + 2) / 4 << shift;
            }
            out[i] = c;
        }
        return out;
    }

    /** The picture of what is seen through this door by an eye that is so far to the right of its middle, so high above its foot and so far before it, in blocks; null if there is nothing to be seen. */
    Identifier through(BlockPos door, double x, double y, double away) {
        if (this.sides[0][0] == null) {
            return null;
        }
        long now = Util.getMeasuringTimeMs();
        View v = null;
        for (int i = 0; i < VIEWS.length; i++) {
            if (VIEWS[i] == null) {
                VIEWS[i] = new View(i);
            }
            if (door.equals(VIEWS[i].door)) {
                v = VIEWS[i];
                break;
            }
            v = v == null || VIEWS[i].seen < v.seen ? VIEWS[i] : v;
        }
        float ex = (float)x * 16.0F * ASIDE, ey = (float)y * 16.0F, far = Math.max(5.0F, (float)away * 16.0F);
        if (!door.equals(v.door) || v.x != ex || v.y != ey || v.away != far) {
            v.door = door.toImmutable();
            v.x = ex;
            v.y = ey;
            v.away = far;
            this.paint(v.picture.getImage(), ex, ey, far);
            v.picture.upload();
        }
        v.seen = now;
        return v.id;
    }

    private void paint(NativeImage to, float ex, float ey, float away) {
        for (int j = 0; j < H; j++) {
            float y = HIGH - (j + 0.5F) / FINE, dy = (y - ey) / away, up = dy > 0.0F ? (TALL - y) / dy : dy < 0.0F ? -y / dy : LONG;
            for (int i = 0; i < W; i++) {
                float x = (i + 0.5F) / FINE - WIDE / 2.0F, dx = (x - ex) / away, across = dx > 0.0F ? (HALF - x) / dx : dx < 0.0F ? (-HALF - x) / dx : LONG;
                float z = Math.min(LONG, Math.min(up, across)), foot = (z + away) / away / FINE;
                int k = foot < 1.42F ? 0 : foot < 2.83F ? 1 : foot < 5.66F ? 2 : 3;
                int side = z >= LONG ? 4 : across <= up ? dx > 0.0F ? 0 : 1 : dy < 0.0F ? 2 : 3;
                float a = side == 4 ? x + dx * z + HALF : z, b = side == 2 || side == 3 ? x + dx * z + HALF : TALL - y - dy * z;
                int w = SIDES[side][2] >> k, h = SIDES[side][3] >> k;
                to.setColor(i, j, this.sides[side][k][MathHelper.clamp((int)b >> k, 0, h - 1) * w + MathHelper.clamp((int)a >> k, 0, w - 1)]);
            }
        }
    }
}
