package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.DeepConfig;

/** The log of the deep in the dream book: a chapter written down by one who was forgetting already has holes in it, more of them the less was left. */
public final class DeepLog {
    private DeepLog() {
    }

    /** How much of a chapter is washed away, in tenths. */
    public static int holes(String chapter) {
        return DeepConfig.names ? DeepClient.HOLES.getOrDefault(chapter, 0) : 0;
    }

    /** The words with some of them gone: always the same ones, headings and ways to other chapters never. */
    public static String washed(String words, String key, int tenths) {
        if (tenths <= 0) {
            return words;
        }
        StringBuilder out = new StringBuilder();
        for (String line : words.split("\n", -1)) {
            if (out.length() > 0) {
                out.append('\n');
            }
            if (line.startsWith("## ")) {
                out.append(line);
                continue;
            }
            for (int i = 0; i < line.length();) {
                if (line.startsWith("[[", i) && line.indexOf("]]", i) > 0) {
                    int end = line.indexOf("]]", i) + 2;
                    out.append(line, i, end);
                    i = end;
                    continue;
                }
                int end = i;
                while (end < line.length() && Character.isLetterOrDigit(line.charAt(end))) {
                    end++;
                }
                if (end == i) {
                    out.append(line.charAt(i++));
                    continue;
                }
                // two words next to one another mostly go together: water does not pick them one by one
                int at = out.length(), roll = Math.floorMod((key.hashCode() * 31 + at / 9) * 0x9E3779B1 >>> 7, 10);
                if (roll < tenths) {
                    out.append("\u2026".repeat(Math.max(1, (end - i + 1) / 3)));
                } else {
                    out.append(line, i, end);
                }
                i = end;
            }
        }
        return out.toString();
    }
}
