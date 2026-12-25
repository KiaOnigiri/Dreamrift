package com.windykindy49.dreamrift.bed.draw;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

/** A leaf of the album: thirty-two dots by thirty-two, each blank or of one of the eight waxes. */
public final class Leaf {
    public static final int SIDE = 32, DOTS = SIDE * SIDE;
    /** What each wax looks like on paper, as red, green and blue; the first is a dot nothing was drawn on. */
    public static final int[] INK = {0xF6EFDF, 0xF2C53C, 0x8A5A34, 0x4A78C4, 0x5C9E4C, 0xCC4438, 0x2B2833, 0xE88FA4, 0xFFFFFF};

    private Leaf() {
    }

    public static byte[] blank() {
        return new byte[DOTS];
    }

    /** A leaf as it came from somebody else's game: of the right size, and with no dot of a colour there is not. */
    public static byte[] clean(byte[] in) {
        byte[] out = new byte[DOTS];
        for (int i = 0; i < Math.min(DOTS, in.length); i++) {
            out[i] = in[i] > 0 && in[i] < INK.length ? in[i] : 0;
        }
        return out;
    }

    public static boolean empty(byte[] leaf) {
        for (byte b : leaf) {
            if (b != 0) {
                return false;
            }
        }
        return true;
    }

    public static byte[] of(ItemStack stack) {
        NbtCompound n = stack.getNbt();
        byte[] b = n == null ? new byte[0] : n.getByteArray("leaf");
        return b.length == DOTS ? b : blank();
    }

    /** The colour of a dot as wax leaves it: not everywhere alike, and thinner where the hand was light. */
    public static int colour(byte[] leaf, int x, int y) {
        int k = leaf[y * SIDE + x], c = INK[Math.floorMod(k, INK.length)];
        int h = (x * 73856093 ^ y * 19349663 ^ k * 83492791) * 1274126177;
        int n = (h >>> 24 & 15) - 7;
        double by = k == 0 ? 1.0 + n * 0.0035 : 1.0 + n * 0.018;
        int r = clamp((c >> 16 & 255) * by), g = clamp((c >> 8 & 255) * by), b = clamp((c & 255) * by);
        return r << 16 | g << 8 | b;
    }

    private static int clamp(double v) {
        return (int)Math.max(0.0, Math.min(255.0, v));
    }

    /**
     * What of the leaf stays when it is cut out along the drawing: all that is drawn, and the blank paper that is shut in by it. So a figure
     * drawn in outline is a whole figure, and has white paper for a skin.
     */
    public static boolean[] cut(byte[] leaf) {
        boolean[] out = new boolean[DOTS];
        int[] todo = new int[DOTS];
        int n = 0;
        for (int i = 0; i < DOTS; i++) {
            int x = i % SIDE, y = i / SIDE;
            if ((x == 0 || y == 0 || x == SIDE - 1 || y == SIDE - 1) && leaf[i] == 0) {
                out[i] = true;
                todo[n++] = i;
            }
        }
        while (n > 0) {
            int i = todo[--n], x = i % SIDE, y = i / SIDE;
            for (int k = 0; k < 4; k++) {
                int nx = x + (k == 0 ? 1 : k == 1 ? -1 : 0), ny = y + (k == 2 ? 1 : k == 3 ? -1 : 0);
                if (nx >= 0 && ny >= 0 && nx < SIDE && ny < SIDE && !out[ny * SIDE + nx] && leaf[ny * SIDE + nx] == 0) {
                    out[ny * SIDE + nx] = true;
                    todo[n++] = ny * SIDE + nx;
                }
            }
        }
        for (int i = 0; i < DOTS; i++) {
            out[i] = !out[i];
        }
        return out;
    }

    /** Which wax there is most of: 1 to 8, or 0 for a blank leaf. White and the brown of outlines count for less than the rest. */
    public static int most(byte[] leaf) {
        int[] n = new int[INK.length];
        for (byte b : leaf) {
            n[b]++;
        }
        n[0] = 0;
        n[6] /= 2;
        n[8] /= 3;
        int best = 0;
        for (int i = 1; i < n.length; i++) {
            if (n[i] > n[best]) {
                best = i;
            }
        }
        return best;
    }
}
