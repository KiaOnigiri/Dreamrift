package com.windykindy49.dreamrift.deep.client;

/** How an Angler writes: by ear, and once wrong in every name. It is always the same mistake in the same light, so that one can look twice. */
public final class Misspelling {
    /** Which letters it takes for which: they sound alike to one who has only ever heard them through water. */
    private static final String[] ALIKE = {"ао", "оа", "еи", "ие", "яе", "ыи", "уо", "юу", "эе", "ёо", "ae", "ea", "iy", "yi", "ou", "uo"}, HARD = {"бп", "пб", "вф", "фв", "гк", "кг", "дт", "тд", "жш", "шж", "зс", "сз", "щш", "чщ", "цс", "bp", "pb", "dt", "td",
        "gk", "kg", "ck", "sz", "zs", "vf", "fv"};

    private Misspelling() {
    }

    private static char like(String[] pairs, char c) {
        char low = Character.toLowerCase(c);
        for (String p : pairs) {
            if (p.charAt(0) == low) {
                return Character.isUpperCase(c) ? Character.toUpperCase(p.charAt(1)) : p.charAt(1);
            }
        }
        return c;
    }

    /** The same name with one mistake in it. */
    public static String of(String name, int seed) {
        int n = name.length();
        for (int pass = 0; pass < 2; pass++) {
            String[] pairs = pass == 0 ? ALIKE : HARD;
            for (int k = 0; k < n; k++) {
                // not the first letter if it can be helped: one would see that from afar
                int i = 1 + Math.floorMod(seed * 7 + k, Math.max(1, n - 1));
                if (i < n && like(pairs, name.charAt(i)) != name.charAt(i)) {
                    return name.substring(0, i) + like(pairs, name.charAt(i)) + name.substring(i + 1);
                }
            }
        }
        return n > 1 ? name + name.charAt(n - 1) : name + "?";
    }
}
