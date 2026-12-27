package com.windykindy49.dreamrift.guard.watch.client;

import com.windykindy49.dreamrift.Dreamrift;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * What a candle does to the helmet it burns in. The skin of the helmet is looked over once, whatever pack or mod it is from: where there is metal its inner side is lit, the more the nearer it is to the flame,
 * and along the edges of the openings the light comes round to the outside.
 */
final class HelmetLight {
    /** The four sheets of a helmet: its inner side and its edges by a warm flame, and the same by a cold one. They are laid out as the helmet's own skin is, but hold nothing besides the helmet. */
    record Sheets(Identifier within, Identifier edges, Identifier coldWithin, Identifier coldEdges) {
    }

    private static final Map<Identifier, Sheets> MADE = new HashMap<>();
    private static final int[][] WARM = {{255, 226, 146}, {248, 180, 86}, {212, 122, 50}, {146, 74, 38}, {84, 40, 34}, {42, 22, 30}}, COLD = {{226, 242, 255}, {160, 204, 252}, {98, 144, 232}, {58, 86, 176}, {34, 46, 108}, {20, 24, 56}};
    /** From where on it is one tone darker, by the way from the flame. */
    private static final double[] FALLS = {4.45, 5.0, 5.6, 6.25, 6.95};

    private HelmetLight() {
    }

    /** The sheets for the helmet with this skin, or null if there is no such skin or it is laid out in some other way. */
    static Sheets of(Identifier skin) {
        if (!MADE.containsKey(skin)) {
            Sheets made = null;
            try {
                made = make(skin);
            } catch (Exception e) {
                Dreamrift.LOG.debug("No light could be laid on the helmet {}", skin, e);
            }
            MADE.put(skin, made);
        }
        return MADE.get(skin);
    }

    static void clear() {
        for (Sheets s : MADE.values()) {
            if (s != null) {
                for (Identifier id : new Identifier[]{s.within, s.edges, s.coldWithin, s.coldEdges}) {
                    MinecraftClient.getInstance().getTextureManager().destroyTexture(id);
                }
            }
        }
        MADE.clear();
    }

    private static Sheets make(Identifier skin) throws Exception {
        Resource r = MinecraftClient.getInstance().getResourceManager().getResource(skin).orElse(null);
        if (r == null) {
            return null;
        }
        try (InputStream in = r.getInputStream(); NativeImage from = NativeImage.read(in)) {
            int k = from.getWidth() / 64;
            if (k < 1 || from.getWidth() != k * 64 || from.getHeight() < k * 16) {
                return null;
            }
            boolean[][] metal = new boolean[32 * k][16 * k];
            for (int x = 0; x < 32 * k; x++) {
                for (int y = 0; y < 16 * k; y++) {
                    metal[x][y] = (from.getColor(x, y) >>> 24) > 25;
                }
            }
            return new Sheets(lay(within(metal, k, WARM), "within"), lay(edges(metal, k, WARM), "edges"), lay(within(metal, k, COLD), "cold_within"), lay(edges(metal, k, COLD), "cold_edges"));
        }
    }

    private static Identifier lay(NativeImage image, String name) {
        return MinecraftClient.getInstance().getTextureManager().registerDynamicTexture("dreamrift_helmet_" + name, new NativeImageBackedTexture(image));
    }

    /** Whether a spot of the sheet belongs to the box of the head at all, and to which side of it: 0 top, 1 bottom, 2 right, 3 front, 4 left, 5 back. */
    private static int side(int x, int y, int k) {
        if (y < 8 * k) {
            return x < 8 * k || x >= 24 * k ? -1 : x < 16 * k ? 0 : 1;
        }
        return 2 + x / (8 * k);
    }

    private static NativeImage within(boolean[][] metal, int k, int[][] tones) {
        NativeImage out = new NativeImage(64 * k, 32 * k, true);
        for (int x = 0; x < 32 * k; x++) {
            for (int y = 0; y < 16 * k; y++) {
                int s = side(x, y, k);
                if (s < 0 || !metal[x][y]) {
                    continue;
                }
                // where this spot is about the flame, which stands in the middle, a little lower than the eyes: a pool of light round it, and the dark over that
                double a = (x % (8 * k) + 0.5) / k - 4.0, b = (y % (8 * k) + 0.5) / k, d = s < 2 ? Math.sqrt(a * a + (b - 4.0) * (b - 4.0) + 26.0) : Math.sqrt(a * a + (b - 5.5) * (b - 5.5) * 0.8 + 16.0);
                int tone = 0;
                while (tone < FALLS.length && d >= FALLS[tone]) {
                    tone++;
                }
                put(out, x, y, tones[tone], 250);
            }
        }
        return out;
    }

    private static NativeImage edges(boolean[][] metal, int k, int[][] tones) {
        NativeImage out = new NativeImage(64 * k, 32 * k, true);
        for (int x = 0; x < 32 * k; x++) {
            for (int y = 8 * k; y < 16 * k; y++) {
                if (!metal[x][y]) {
                    continue;
                }
                // (round the back of the head no light comes)
                float turned = (x + 0.5F) / k;
                float fades = turned < 8.0F ? (turned - 2.0F) / 6.0F : turned < 16.0F ? 1.0F : (22.0F - turned) / 6.0F;
                int near = 0;
                for (int d = 1; d <= 2 * k && near == 0; d++) {
                    if (open(metal, x, y + d, k) || open(metal, x - d, y, k) || open(metal, x + d, y, k)) {
                        near = d;
                    }
                }
                if (near == 0 || fades <= 0.0F) {
                    continue;
                }
                boolean first = near <= k;
                // the lower and the nearer to the middle, the more of it
                float down = MathHelper.clamp(((y - 8 * k + 0.5F) / k - 1.0F) / 3.0F, 0.35F, 1.0F);
                // (what is so thin that there is air on both sides of it stands before the flame, and is dark against it)
                boolean thin = false;
                for (int d = 1; d <= 2 * k && !thin; d++) {
                    for (int e = 1; e <= 2 * k; e++) {
                        thin |= d + e <= 3 * k && open(metal, x - d, y, k) && open(metal, x + e, y, k);
                    }
                }
                put(out, x, y, tones[first ? 1 : 2], (int)((first ? 178 : 46) * Math.min(1.0F, fades) * down * (thin ? 0.30F : 1.0F)));
            }
        }
        return out;
    }

    /** Whether there is a hole here. What is under the lower edge of the box is one too. */
    private static boolean open(boolean[][] metal, int x, int y, int k) {
        return y >= 16 * k || !metal[Math.floorMod(x, 32 * k)][y];
    }

    private static void put(NativeImage out, int x, int y, int[] c, int alpha) {
        out.setColor(x, y, alpha << 24 | c[2] << 16 | c[1] << 8 | c[0]);
    }
}
