package com.windykindy49.dreamrift.quiet;

import java.util.List;

/** What each hour of the night brings: who comes, how soon after the clock has struck, how often, and how many at a time. */
final class Hours {
    /** Those who may come. */
    enum Who {
        SLEEPLESS, MOSQUITO, DROP
    }

    /** So many of them together, the first so many ticks after the hour, then again every so many ticks, so many times in all; by one and the same gate, or each time by another. */
    record Band(Who who, int first, int every, int times, int group, boolean scattered) {
    }

    /** How often the clock strikes for each of the hours from ten in the evening on, and for the morning. */
    static final int[] STROKES = {10, 11, 12, 1, 2, 3, 4, 5, 6};

    private static final List<List<Band>> NIGHT = List.of(
        // the house grows quiet
        List.of(new Band(Who.SLEEPLESS, 0, 260, 3, 2, false), new Band(Who.SLEEPLESS, 820, 0, 1, 1, false)),
        // something rings by one's ear
        List.of(new Band(Who.MOSQUITO, 0, 150, 6, 1, true), new Band(Who.SLEEPLESS, 300, 420, 2, 2, false)),
        // a tap is not shut
        List.of(new Band(Who.DROP, 0, 180, 5, 2, false), new Band(Who.SLEEPLESS, 420, 0, 1, 2, false)),
        List.of(new Band(Who.SLEEPLESS, 0, 200, 4, 2, true), new Band(Who.MOSQUITO, 240, 220, 4, 1, true)),
        List.of(new Band(Who.DROP, 0, 160, 5, 2, true), new Band(Who.MOSQUITO, 200, 170, 5, 1, true)),
        List.of(new Band(Who.SLEEPLESS, 0, 220, 4, 3, false), new Band(Who.DROP, 160, 200, 4, 2, true)),
        List.of(new Band(Who.MOSQUITO, 0, 120, 8, 1, true), new Band(Who.SLEEPLESS, 200, 260, 3, 3, true)),
        List.of(new Band(Who.SLEEPLESS, 0, 180, 5, 3, true), new Band(Who.DROP, 90, 180, 5, 2, true), new Band(Who.MOSQUITO, 60, 160, 6, 1, true)));

    /** By a cradle the night is short, from ten till three, and whoever comes comes alone or by twos: one who has nothing but a pillow can see to them all. */
    private static final List<List<Band>> CRADLE = List.of(
        List.of(new Band(Who.SLEEPLESS, 0, 380, 3, 1, false)),
        List.of(new Band(Who.MOSQUITO, 0, 260, 3, 1, true), new Band(Who.SLEEPLESS, 420, 0, 1, 1, false)),
        List.of(new Band(Who.DROP, 0, 300, 3, 1, false), new Band(Who.SLEEPLESS, 640, 0, 1, 1, false)),
        List.of(new Band(Who.SLEEPLESS, 0, 340, 3, 1, true), new Band(Who.MOSQUITO, 200, 360, 2, 1, true)),
        List.of(new Band(Who.SLEEPLESS, 0, 420, 2, 2, false), new Band(Who.DROP, 220, 340, 2, 1, true), new Band(Who.MOSQUITO, 520, 0, 1, 1, true)));

    private Hours() {
    }

    /** How many hours there are in a short night, and in a whole one. */
    static int count(boolean cradle) {
        return (cradle ? CRADLE : NIGHT).size();
    }

    static List<Band> of(boolean cradle, int hour) {
        return (cradle ? CRADLE : NIGHT).get(hour);
    }

    /** By how many gates they come at that hour. */
    static int gates(boolean cradle, int hour, int watchers) {
        return Math.min(6, 1 + hour / (cradle ? 4 : 3) + Math.max(0, watchers - 1));
    }
}
