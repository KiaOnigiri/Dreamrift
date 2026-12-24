package com.windykindy49.dreamrift.waking.client;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;

/** The paintings of the halls without the game: java … DevCanvas <what was told of a scene, compressed nbt> <picture>. */
public final class DevCanvas {
    private DevCanvas() {
    }

    public static void main(String[] a) throws Exception {
        NbtCompound told = NbtIo.readCompressed(new File(a[0]));
        int k = 8, w = 52, h = 36;
        BufferedImage all = new BufferedImage((w * k + 10) * 4, (h * k + 10) * 2, BufferedImage.TYPE_INT_RGB);
        for (int far = 0; far < 8; far++) {
            int[][] px = Canvases.pixels(told, far);
            for (int y = 0; y < h * k; y++) {
                for (int x = 0; x < w * k; x++) {
                    all.setRGB(far % 4 * (w * k + 10) + x, far / 4 * (h * k + 10) + y, px[y / k][x / k]);
                }
            }
        }
        ImageIO.write(all, "png", new File(a[1]));
    }
}
