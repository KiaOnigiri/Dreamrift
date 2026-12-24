package com.windykindy49.dreamrift.waking.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.entity.SignText;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

/**
 * Nothing written reads the same twice in a dream. A sign that one has read and looked away from says something else when one looks back: the same
 * letters, but in the words of a dream. So does a book opened again. Awake both are what they are.
 */
public final class Reading {
    /** For how long one looks at a sign to have read it, and for how long away, in ticks. */
    private static final int READ = 12, AWAY = 14;

    private static final class Seen {
        int looked, away, turn;
        boolean read;
    }

    private static final Map<BlockPos, Seen> SIGNS = new HashMap<>();
    private static final Map<String, Integer> BOOKS = new HashMap<>();
    private static String openBook;
    private static int bookFor;

    private Reading() {
    }

    static void forget() {
        SIGNS.clear();
        BOOKS.clear();
        openBook = null;
    }

    private static boolean strange(BlockPos sign) {
        if (WakingClient.dreamt()) {
            return true;
        }
        WakingClient.Shown s = WakingClient.odd("sign_shift");
        return s != null && s.at.contains(sign);
    }

    static void tick(MinecraftClient client) {
        BlockPos at = client.crosshairTarget instanceof BlockHitResult hit && client.world.getBlockState(hit.getBlockPos()).isIn(BlockTags.ALL_SIGNS) ? hit.getBlockPos() : far(client);
        if (at != null && strange(at)) {
            Seen s = SIGNS.computeIfAbsent(at.toImmutable(), k -> new Seen());
            if (s.read && s.away >= AWAY) {
                // while nobody looked, it has changed
                s.turn++;
                s.read = false;
                s.looked = 0;
            }
            s.away = 0;
            if (++s.looked >= READ && !s.read) {
                s.read = true;
                if (s.turn > 0) {
                    WakingClient.checked("read");
                    WakingClient.Shown odd = WakingClient.odd("sign_shift");
                    if (odd != null && odd.at.contains(at)) {
                        WakingClient.saw("sign_shift");
                    }
                }
            }
        }
        for (Map.Entry<BlockPos, Seen> e : SIGNS.entrySet()) {
            if (!e.getKey().equals(at)) {
                e.getValue().away++;
                if (!e.getValue().read) {
                    e.getValue().looked = 0;
                }
            }
        }
        if (openBook != null) {
            bookFor++;
            if (bookFor == 16 && BOOKS.getOrDefault(openBook, 0) > 1) {
                WakingClient.checked("read");
            }
            if (!(client.currentScreen instanceof net.minecraft.client.gui.screen.ingame.BookScreen)) {
                openBook = null;
            }
        }
    }

    /** The sign one looks at from further off than one's arm reaches. */
    private static BlockPos far(MinecraftClient client) {
        if (client.cameraEntity == null) {
            return null;
        }
        return client.cameraEntity.raycast(10.0, 1.0F, false) instanceof BlockHitResult hit && client.world.getBlockState(hit.getBlockPos()).isIn(BlockTags.ALL_SIGNS) ? hit.getBlockPos() : null;
    }

    /** What stands on this sign now. */
    public static SignText sign(BlockPos pos, SignText text, boolean front) {
        Seen s = SIGNS.get(pos);
        if (s == null || s.turn == 0) {
            return text;
        }
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            lines.add(text.getMessage(i, false).getString());
        }
        List<String> other = other(lines, pos.asLong() * 31L + s.turn * 7919L);
        SignText out = new SignText().withColor(text.getColor()).withGlowing(text.isGlowing());
        for (int i = 0; i < 4; i++) {
            out = out.withMessage(i, Text.literal(other.get(i)));
        }
        return out;
    }

    /** A book has been opened; what it is told by is what is in it. */
    public static void opened(String what) {
        if (WakingClient.dreamt()) {
            openBook = what;
            bookFor = 0;
            BOOKS.merge(what, 1, Integer::sum);
        }
    }

    /** What stands on this page now. */
    public static StringVisitable page(StringVisitable page, int number) {
        int times = openBook == null ? 0 : BOOKS.getOrDefault(openBook, 0);
        if (times < 2 || !WakingClient.dreamt()) {
            return page;
        }
        List<String> parts = List.of(page.getString().split("\n", -1));
        return StringVisitable.styled(String.join("\n", other(parts, openBook.hashCode() * 31L + number * 101L + times * 7919L)), Style.EMPTY);
    }

    /**
     * The same letters, otherwise. Words change places between the lines, and in the longer ones the letters within change theirs: the first and the
     * last stay, so that for a moment one thinks one is reading. Nothing is added and nothing lost.
     */
    public static List<String> other(List<String> lines, long seed) {
        Random r = new Random(seed);
        List<String> words = new ArrayList<>();
        for (String l : lines) {
            for (String w : l.split(" ")) {
                if (!w.isEmpty()) {
                    words.add(w);
                }
            }
        }
        List<String> was = new ArrayList<>(words);
        if (words.size() > 1) {
            java.util.Collections.shuffle(words, r);
        }
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).length() >= 4 && (r.nextInt(3) != 0 || words.size() < 3) || words.size() == 1) {
                words.set(i, turned(words.get(i), r));
            }
        }
        if (words.equals(was) && !words.isEmpty()) {
            int i = r.nextInt(words.size());
            words.set(i, new StringBuilder(words.get(i)).reverse().toString());
        }
        List<String> out = new ArrayList<>();
        int next = 0;
        for (String l : lines) {
            StringBuilder s = new StringBuilder();
            for (String w : l.split(" ")) {
                if (!w.isEmpty() && next < words.size()) {
                    s.append(s.isEmpty() ? "" : " ").append(words.get(next++));
                }
            }
            out.add(s.toString());
        }
        return out;
    }

    private static String turned(String w, Random r) {
        if (w.length() < 4) {
            return new StringBuilder(w).reverse().toString();
        }
        List<Character> in = new ArrayList<>();
        for (int i = 1; i < w.length() - 1; i++) {
            in.add(w.charAt(i));
        }
        String out = w;
        for (int tries = 0; tries < 6 && out.equals(w); tries++) {
            java.util.Collections.shuffle(in, r);
            StringBuilder s = new StringBuilder().append(w.charAt(0));
            in.forEach(s::append);
            out = s.append(w.charAt(w.length() - 1)).toString();
        }
        return out.equals(w) ? new StringBuilder(w).reverse().toString() : out;
    }
}
