package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.Memory;
import java.util.Optional;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.math.MathHelper;

/**
 * How words and numbers go. A letter turns into another one of its own alphabet, then into a third; the more has been forgotten, the fewer of them hold still. It
 * is only done to what is about to be drawn: the things themselves keep their names and their numbers.
 */
public final class Forgetting {
    private static final String[] KINDS = {"абвгдежзийклмнопрстуфхцчшщъыьэюяё", "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯЁ", "abcdefghijklmnopqrstuvwxyz", "ABCDEFGHIJKLMNOPQRSTUVWXYZ"};
    private static final int GREY = 0x6E828E;

    private Forgetting() {
    }

    static void init() {
        ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            if (!DeepClient.here()) {
                return;
            }
            float names = names(stack), numbers = DeepClient.gone(Memory.NUMBERS);
            if (names > 0.0F || numbers > 0.0F) {
                for (int i = 0; i < lines.size(); i++) {
                    lines.set(i, blur(lines.get(i), i == 0 ? names : names * 0.8F, numbers, i));
                }
            }
        });
    }

    /** How far the name of this thing has gone: as far as names have, and altogether if letters have eaten it. */
    public static float names(ItemStack stack) {
        return DeepClient.stolen(stack) ? 1.0F : DeepClient.gone(Memory.NAMES);
    }

    private static int hash(int a, int b, int c) {
        int h = a * 0x9E3779B1 ^ b * 0x85EBCA77 ^ c * 0xC2B2AE3D;
        h = (h ^ h >>> 15) * 0x2C1B3C6D;
        h = (h ^ h >>> 12) * 0x297A2D39;
        return h ^ h >>> 15;
    }

    private static int letter(int c, int at, int seed, float names, float numbers) {
        boolean digit = c >= '0' && c <= '9';
        float gone = digit ? numbers : names;
        if (gone <= 0.0F || Character.isWhitespace(c)) {
            return c;
        }
        // each letter goes in a time of its own
        int pace = 46 + (hash(at, seed, 1) & 31), turn = (DeepClient.age + (hash(at, seed, 2) & 63)) / pace;
        int h = hash(at, seed, turn * 31 + 7);
        if ((h & 1023) / 1023.0F > gone * 0.86F) {
            return c;
        }
        if (digit) {
            return (h >> 11 & 3) == 0 ? '·' : '0' + (h >> 13 & 0xFFFF) % 10;
        }
        for (String k : KINDS) {
            if (k.indexOf(c) >= 0) {
                return (h >> 11 & 15) == 0 ? '·' : k.charAt((h >> 15 & 0xFFFF) % k.length());
            }
        }
        return c;
    }

    private static Style pale(Style style, float gone) {
        int was = style.getColor() == null ? 0xFFFFFF : style.getColor().getRgb();
        float t = gone * 0.55F;
        int r = (int)MathHelper.lerp(t, was >> 16 & 255, GREY >> 16 & 255), g = (int)MathHelper.lerp(t, was >> 8 & 255, GREY >> 8 & 255), b = (int)MathHelper.lerp(t, was & 255, GREY & 255);
        return style.withColor(TextColor.fromRgb(r << 16 | g << 8 | b));
    }

    /** A text as it looks when so much of names, and so much of numbers, is gone. */
    public static Text blur(Text text, float names, float numbers, int seed) {
        if (names <= 0.0F && numbers <= 0.0F) {
            return text;
        }
        MutableText out = Text.empty();
        int[] at = {0};
        text.visit((style, part) -> {
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < part.length(); i++) {
                b.append((char)letter(part.charAt(i), at[0]++, seed, names, numbers));
            }
            out.append(Text.literal(b.toString()).setStyle(names > 0.0F ? pale(style, names) : style));
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }

    /** The same for a line already laid out: what is written on a sign. Its colour is left to it. */
    public static OrderedText blur(OrderedText line, float names, float numbers, int seed) {
        return names <= 0.0F && numbers <= 0.0F ? line : to -> line.accept((i, style, c) -> to.accept(i, style, letter(c, i, seed, names, numbers)));
    }

    public static String blur(String s, float names, float numbers, int seed) {
        if (names <= 0.0F && numbers <= 0.0F) {
            return s;
        }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            b.append((char)letter(s.charAt(i), i, seed, names, numbers));
        }
        return b.toString();
    }

    /** Signs: how much of what stands on them has gone. */
    public static float signs() {
        return DeepClient.here() ? DeepClient.gone(Memory.NAMES) : 0.0F;
    }

    public static float numbers() {
        return DeepClient.here() ? DeepClient.gone(Memory.NUMBERS) : 0.0F;
    }

    public static float self() {
        return DeepClient.here() ? DeepClient.gone(Memory.SELF) : 0.0F;
    }

    public static float faces() {
        return DeepClient.here() ? DeepClient.gone(Memory.FACES) : 0.0F;
    }
}
