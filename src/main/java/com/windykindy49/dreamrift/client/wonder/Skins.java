package com.windykindy49.dreamrift.client.wonder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

/** A face with the eyes closed. A skin has none of that, so it is made of the skin that is worn: the eyes are found by what is not the colour of the face, and lids are laid over them. */
public final class Skins {
    private static final Map<Identifier, Identifier> ASLEEP = new HashMap<>();
    /** Skins that could not be read yet, and when to try again. */
    private static final Map<Identifier, Long> LATER = new HashMap<>();

    private Skins() {
    }

    static Identifier asleep(AbstractClientPlayerEntity player) {
        return asleep(player.getSkinTexture());
    }

    /** This skin with its eyes closed; the skin itself while it has not come yet, or if it is of a kind of its own. */
    public static Identifier asleep(Identifier skin) {
        Identifier made = ASLEEP.get(skin);
        if (made != null) {
            return made;
        }
        long now = net.minecraft.util.Util.getMeasuringTimeMs();
        if (LATER.getOrDefault(skin, 0L) > now) {
            return skin;
        }
        made = make(skin);
        if (made == null) {
            LATER.put(skin, now + 1500L);
            return skin;
        }
        ASLEEP.put(skin, made);
        return made;
    }

    private static Identifier make(Identifier skin) {
        try {
            AbstractTexture texture = MinecraftClient.getInstance().getTextureManager().getTexture(skin);
            RenderSystem.bindTexture(texture.getGlId());
            int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH), h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
            if (w < 64 || h != w && h * 2 != w) {
                return null;
            }
            NativeImage image = new NativeImage(w, h, false);
            image.loadFromTextureImage(0, false);
            close(image, w / 64);
            Identifier id = Dreamrift.id("asleep/" + Integer.toHexString(skin.hashCode()));
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(image));
            return id;
        } catch (RuntimeException e) {
            Dreamrift.LOG.warn("the skin {} could not be read, so its eyes stay open", skin, e);
            return skin;
        }
    }

    private static int red(int c) {
        return c & 255;
    }

    private static int green(int c) {
        return c >> 8 & 255;
    }

    private static int blue(int c) {
        return c >> 16 & 255;
    }

    private static int shade(int c, float by) {
        return 0xFF000000 | Math.min(255, (int)(blue(c) * by)) << 16 | Math.min(255, (int)(green(c) * by)) << 8 | Math.min(255, (int)(red(c) * by));
    }

    private static int far(int a, int b) {
        return Math.abs(red(a) - red(b)) + Math.abs(green(a) - green(b)) + Math.abs(blue(a) - blue(b));
    }

    /** {@code k} is how many points of the picture one point of an ordinary skin has. */
    static void close(NativeImage image, int k) {
        // the colour of the face: the middling one of its cheeks and the bridge of its nose
        int[] some = {image.getColor(8 * k, 13 * k), image.getColor(15 * k, 13 * k), image.getColor(11 * k, 12 * k), image.getColor(12 * k, 12 * k), image.getColor(9 * k, 13 * k), image.getColor(14 * k, 13 * k),
            image.getColor(11 * k, 13 * k), image.getColor(12 * k, 13 * k), image.getColor(10 * k, 13 * k)};
        Integer[] order = new Integer[some.length];
        for (int i = 0; i < some.length; i++) {
            order[i] = some[i];
        }
        Arrays.sort(order, java.util.Comparator.comparingInt(c -> red(c) * 3 + green(c) * 6 + blue(c)));
        int face = order[order.length / 2];
        // where the eyes are: of the three rows eyes are drawn in, those with something at both sides that is not that colour, and at the same time not hair, which has its like above it
        int low = -1, high = 99;
        for (int row = 11; row <= 13; row++) {
            int sides = 0;
            for (int[] eye : new int[][]{{9, 10}, {13, 14}}) {
                boolean other = false;
                for (int x : eye) {
                    int c = image.getColor(x * k, row * k);
                    other |= far(c, face) > 70 && far(c, image.getColor(x * k, (row - 1) * k)) > 36;
                }
                sides += other ? 1 : 0;
            }
            if (sides == 2) {
                low = Math.max(low, row);
                high = Math.min(high, row);
            }
        }
        if (low < 0) {
            low = high = 12;
        }
        low = Math.min(low, high + 1);
        for (int eye = 0; eye < 2; eye++) {
            for (int x = eye == 0 ? 9 : 13; x <= (eye == 0 ? 10 : 14); x++) {
                for (int row = high; row <= low; row++) {
                    int lid = row == low ? shade(face, 0.52F) : shade(face, 0.9F);
                    image.fillRect(x * k, row * k, k, k, lid);
                }
            }
        }
    }
}
