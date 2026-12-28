package com.windykindy49.dreamrift.quiet;

import java.util.List;

/** What each hour of the night brings: who comes, how soon after the clock has struck, how often, and how many at a time. */
final class Hours {
    /** Those who may come. */
    enum Who {
        SLEEPLESS, MOSQUITO, DROP, CREAK, DRAUGHT, SHADOW, THOUGHT, ALARM, CAT, CHILL, MOTH, SNAIL
    }

    /** What kind of a night it is: by a cradle, by one who sleeps, and by each of the things that need a quiet one. */
    enum Night {
        CRADLE, SLEEPER, CANDLE, EGG, GARDEN
    }

    /** So many of them together, the first so many ticks after the hour, then again every so many ticks, so many times in all; by one and the same gate, or each time by another. */
    record Band(Who who, int first, int every, int times, int group, boolean scattered) {
    }

    /** How often the clock strikes for each of the hours from ten in the evening on, and for the morning. */
    static final int[] STROKES = {10, 11, 12, 1, 2, 3, 4, 5, 6};

    private static final List<List<Band>> NIGHT = List.of(
        // ten: the house grows quiet
        List.of(new Band(Who.SLEEPLESS, 0, 0, 1, 2, false), new Band(Who.SLEEPLESS, 420, 400, 2, 1, false)),
        // eleven: something rings by one's ear
        List.of(new Band(Who.MOSQUITO, 0, 150, 6, 1, true), new Band(Who.SLEEPLESS, 300, 420, 2, 1, false)),
        // twelve: a tap is not shut
        List.of(new Band(Who.DROP, 0, 230, 4, 2, false), new Band(Who.SLEEPLESS, 420, 0, 1, 2, false)),
        // one: somebody walks about the house
        List.of(new Band(Who.CREAK, 0, 260, 4, 1, true), new Band(Who.MOSQUITO, 200, 280, 3, 1, true)),
        // two: a draught puts out the lamps, and where it has grown dark something sits down on one's chest
        List.of(new Band(Who.DRAUGHT, 0, 270, 4, 1, true), new Band(Who.SHADOW, 160, 320, 3, 1, true), new Band(Who.SLEEPLESS, 520, 0, 1, 2, false)),
        // three: the hour of thoughts
        List.of(new Band(Who.THOUGHT, 0, 190, 5, 1, true), new Band(Who.SLEEPLESS, 280, 420, 2, 2, false)),
        // four: the cat
        List.of(new Band(Who.CAT, 0, 0, 1, 1, true), new Band(Who.MOSQUITO, 120, 150, 6, 1, true), new Band(Who.DROP, 260, 280, 3, 2, true), new Band(Who.SHADOW, 640, 0, 1, 1, true)),
        // five: in a moment it will ring
        List.of(new Band(Who.ALARM, 0, 100, 10, 1, true), new Band(Who.SLEEPLESS, 180, 300, 3, 2, false), new Band(Who.THOUGHT, 420, 360, 2, 1, true)));

    /** By a cradle the night is short, from ten till three, and whoever comes comes alone or by twos: one who has nothing but a pillow can see to them all. */
    private static final List<List<Band>> CRADLE = List.of(
        List.of(new Band(Who.SLEEPLESS, 0, 380, 3, 1, false)),
        List.of(new Band(Who.MOSQUITO, 0, 260, 3, 1, true), new Band(Who.SLEEPLESS, 420, 0, 1, 1, false)),
        List.of(new Band(Who.DROP, 0, 300, 3, 1, false), new Band(Who.SLEEPLESS, 640, 0, 1, 1, false)),
        List.of(new Band(Who.SLEEPLESS, 0, 340, 3, 1, true), new Band(Who.MOSQUITO, 200, 360, 2, 1, true)),
        List.of(new Band(Who.SLEEPLESS, 0, 420, 2, 2, false), new Band(Who.DROP, 220, 340, 2, 1, true), new Band(Who.MOSQUITO, 520, 0, 1, 1, true)));

    /** By a candle: whatever puts it out. Nobody there minds a noise. */
    private static final List<List<Band>> CANDLE = List.of(
        List.of(new Band(Who.DRAUGHT, 0, 330, 3, 1, true)),
        List.of(new Band(Who.SHADOW, 0, 300, 3, 1, true), new Band(Who.DRAUGHT, 200, 420, 2, 1, true)),
        // (each of them that falls into it hisses)
        List.of(new Band(Who.DROP, 0, 150, 6, 1, true), new Band(Who.DRAUGHT, 520, 0, 1, 1, true)),
        // the Sleepless pinch the wick between two fingers
        List.of(new Band(Who.SLEEPLESS, 0, 260, 4, 2, false), new Band(Who.SHADOW, 340, 380, 2, 1, true)),
        // two: that is the hour of the wind
        List.of(new Band(Who.DRAUGHT, 0, 130, 7, 1, true), new Band(Who.SHADOW, 260, 420, 2, 1, true)),
        List.of(new Band(Who.SHADOW, 0, 160, 6, 1, true), new Band(Who.SLEEPLESS, 300, 0, 1, 2, false)),
        List.of(new Band(Who.CAT, 0, 0, 1, 1, true), new Band(Who.DRAUGHT, 120, 280, 3, 1, true), new Band(Who.DROP, 240, 200, 4, 1, true)),
        List.of(new Band(Who.DRAUGHT, 0, 150, 6, 1, true), new Band(Who.SHADOW, 80, 260, 4, 1, true), new Band(Who.SLEEPLESS, 240, 420, 2, 2, false)));

    /** By an egg: those who are cold, and those who break it out of spite. */
    private static final List<List<Band>> EGG = List.of(
        List.of(new Band(Who.SLEEPLESS, 0, 0, 1, 2, false), new Band(Who.SLEEPLESS, 420, 400, 2, 1, false)),
        List.of(new Band(Who.CHILL, 0, 290, 4, 1, true)),
        List.of(new Band(Who.DROP, 0, 200, 4, 1, true), new Band(Who.SLEEPLESS, 300, 420, 2, 2, false)),
        List.of(new Band(Who.CHILL, 0, 340, 3, 1, true), new Band(Who.DRAUGHT, 160, 420, 2, 1, true)),
        List.of(new Band(Who.DRAUGHT, 0, 240, 4, 1, true), new Band(Who.CHILL, 200, 320, 3, 1, true)),
        List.of(new Band(Who.SLEEPLESS, 0, 280, 3, 2, false), new Band(Who.CHILL, 360, 340, 2, 1, true)),
        List.of(new Band(Who.CAT, 0, 0, 1, 1, true), new Band(Who.CHILL, 160, 300, 3, 1, true), new Band(Who.SLEEPLESS, 460, 0, 1, 2, false)),
        List.of(new Band(Who.CHILL, 0, 170, 6, 1, true), new Band(Who.SLEEPLESS, 220, 320, 3, 2, false)));

    /** By a bed of plants: those who are hungry. The drops at midnight are nobody's enemies there: what falls on a bed waters it. */
    private static final List<List<Band>> GARDEN = List.of(
        List.of(new Band(Who.SNAIL, 0, 330, 3, 1, true)),
        List.of(new Band(Who.MOTH, 0, 170, 6, 1, true)),
        List.of(new Band(Who.DROP, 0, 240, 4, 1, true), new Band(Who.SNAIL, 160, 330, 3, 1, true)),
        List.of(new Band(Who.MOTH, 0, 200, 5, 2, true), new Band(Who.SNAIL, 260, 420, 2, 1, true)),
        List.of(new Band(Who.DRAUGHT, 0, 330, 3, 1, true), new Band(Who.MOTH, 120, 180, 6, 2, true)),
        List.of(new Band(Who.SNAIL, 0, 170, 6, 2, true), new Band(Who.MOTH, 300, 220, 4, 2, true)),
        List.of(new Band(Who.CAT, 0, 0, 1, 1, true), new Band(Who.MOTH, 140, 150, 7, 2, true), new Band(Who.DROP, 320, 300, 2, 1, true)),
        List.of(new Band(Who.MOTH, 0, 90, 11, 2, true), new Band(Who.SNAIL, 100, 220, 5, 2, true)));

    private static final List<List<List<Band>>> ALL = List.of(CRADLE, NIGHT, CANDLE, EGG, GARDEN);

    private Hours() {
    }

    /** How many hours there are in a night of that kind. */
    static int count(Night night) {
        return ALL.get(night.ordinal()).size();
    }

    static List<Band> of(Night night, int hour) {
        return ALL.get(night.ordinal()).get(hour);
    }

    /** By how many gates they come at that hour. */
    static int gates(Night night, int hour, int watchers) {
        return Math.min(6, 1 + hour / (night == Night.CRADLE ? 4 : 3) + Math.max(0, watchers - 1));
    }
}
