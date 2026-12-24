import com.windykindy49.dreamrift.bed.room.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

/**
 * The bare room, a dot for a block: its four walls, its floor and its ceiling, each as one sees it from within. The game draws them behind everything,
 * so that where the blocks of the room are too far off to be drawn, or are not laid out yet, there is still a wall. To be run anew when the room is
 * drawn otherwise: tools/cam/shell.sh. java Shell <resources dir> <vanilla assets dir> <out dir>
 */
public final class Shell {
    /** down up north south west east: which side of a block one sees when one looks that way at it from within the room. */
    static final String[] NAME = {"ceiling", "floor", "south", "north", "east", "west"};
    static final Map<Integer, Integer> SEEN = new HashMap<>();
    static Sheet sheet;

    /** What colour a side of this block is, all in all; 0 where one can see through it. */
    static int colour(int what, int side) throws IOException {
        Integer c = SEEN.get(what * 6 + side);
        if (c == null) {
            Cam.Kind k = Cam.kind(sheet.names().get(what));
            double r = 0, g = 0, b = 0, full = 0, all = 0;
            if (!k.air) {
                for (Cam.Part p : k.parts) {
                    Cam.Tex t = p.tex[side];
                    double[] uv = p.uv[side];
                    if (t == null) {
                        continue;
                    }
                    int u0 = (int)Math.floor(Math.min(uv[0], uv[2]) * t.w), u1 = Math.max(u0 + 1, (int)Math.ceil(Math.max(uv[0], uv[2]) * t.w));
                    int v0 = (int)Math.floor(Math.min(uv[1], uv[3]) * t.h), v1 = Math.max(v0 + 1, (int)Math.ceil(Math.max(uv[1], uv[3]) * t.h));
                    for (int v = v0; v < v1; v++) {
                        for (int u = u0; u < u1; u++) {
                            int x = t.px[Math.floorMod(v, t.h) * t.w + Math.floorMod(u, t.w)];
                            all++;
                            if (x >>> 24 > 128) {
                                full++;
                                r += Math.pow(x >> 16 & 255, 2.2);
                                g += Math.pow(x >> 8 & 255, 2.2);
                                b += Math.pow(x & 255, 2.2);
                            }
                        }
                    }
                }
            }
            c = full < all * 0.35 || full == 0 ? 0 : 0xFF000000 | (int)Math.pow(r / full, 1 / 2.2) << 16 | (int)Math.pow(g / full, 1 / 2.2) << 8 | (int)Math.pow(b / full, 1 / 2.2);
            SEEN.put(what * 6 + side, c);
        }
        return c;
    }

    public static void main(String[] a) throws Exception {
        Cam.res = new File(a[0]);
        Cam.vanilla = new File(a[1]);
        sheet = Room.sheet();
        int[] step = {0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 1, 0, 0, -1, 0, 0};
        for (int side = 0; side < 6; side++) {
            boolean flat = side < 2, ns = side == 2 || side == 3;
            int w = flat || ns ? Room.W : Room.L, h = flat ? Room.L : Room.H, holes = 0;
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            for (int j = 0; j < h; j++) {
                for (int i = 0; i < w; i++) {
                    // from a little within the room outwards, to the first thing that stops the eye
                    int c = 0;
                    for (int from : new int[]{0, 56}) {
                        int x = flat || ns ? i : side == 4 ? Room.W - 2 - from : 1 + from, y = side == 0 ? Room.H - 5 : side == 1 ? 4 + from : Room.H - 1 - j, z = flat ? j : ns ? (side == 2 ? Room.L - 2 - from : 1 + from) : i;
                        c = 0;
                        for (int n = 0; n < 9 + from && c == 0; n++) {
                            int what = sheet.get(x, y, z);
                            c = what == 0 ? 0 : colour(what, side);
                            x += step[side * 3];
                            y += step[side * 3 + 1];
                            z += step[side * 3 + 2];
                        }
                        // (within a wardrobe or a chest it is black: there one sees them from before)
                        if (c == 0 || side == 0 || (c >> 16 & 255) + (c >> 8 & 255) + (c & 255) > 72) {
                            break;
                        }
                    }
                    holes += c == 0 ? 1 : 0;
                    out.setRGB(i, j, c);
                }
            }
            ImageIO.write(out, "png", new File(a[2], "bed_shell_" + NAME[side] + ".png"));
            System.out.println(NAME[side] + " " + w + "x" + h + ", open " + holes);
        }
    }
}
