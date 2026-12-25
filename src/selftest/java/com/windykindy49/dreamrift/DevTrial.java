package com.windykindy49.dreamrift;

import java.util.Map;
import java.util.TreeMap;

/** Only in the self-test: what throws while everything of the mod is tried everywhere ({@link DevSelfTest5x}) is written down, and the server goes on, so that one run finds all of it. */
public final class DevTrial {
    /** What threw, by what it was and where in our code: how often. */
    static final Map<String, Integer> CAUGHT = new TreeMap<>();
    static boolean on;
    /** Whose turn it is, for what is thrown somewhere below. */
    static String now = "";

    private DevTrial() {
    }

    /** Whether it is taken care of here; if not, it goes on up, as it does in the game. */
    public static boolean caught(String what, Throwable e) {
        if (!on) {
            return false;
        }
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        StringBuilder at = new StringBuilder();
        int shown = 0;
        for (StackTraceElement s : root.getStackTrace()) {
            if (s.getClassName().contains("windykindy49") && !s.getClassName().contains("DevSelfTest5x") && shown++ < 4) {
                at.append(" < ").append(s.getClassName().replace("com.windykindy49.dreamrift.", "")).append('.').append(s.getMethodName()).append(':').append(s.getLineNumber());
            }
        }
        String key = what + ": " + root + (shown == 0 ? " (not in our code: " + (root.getStackTrace().length > 0 ? root.getStackTrace()[0] : "?") + ")" : at);
        if (CAUGHT.merge(key, 1, Integer::sum) == 1) {
            Dreamrift.LOG.warn("SELFTEST trial " + now + " " + key, CAUGHT.size() < 40 ? root : null);
        }
        return true;
    }
}
