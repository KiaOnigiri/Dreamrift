package com.windykindy49.dreamrift.hotel;

import java.util.ArrayList;
import java.util.List;

/** The booklet "House rules". A line stands in it from the moment its rule has been met; the words are in the language file. */
public final class Rulebook {
    /** Every line there is, in the order of the booklet: what a guest has to have met for it, which is also the name of the line. */
    public static final String[] LINES = {"lobby", "bell", "key", "landing", "tremble", "bellhop", "supper", "cart", "paperer", "liftman", "cat", "long", "behind", "dollhouse", "falling", "stairs",
        "two_doors", "asleep", "party", "wrong_lift", "void", "phone", "thirteen"};

    private Rulebook() {
    }

    static List<String> lines(HotelGuest g) {
        List<String> out = new ArrayList<>();
        for (String l : LINES) {
            if (g.met(l)) {
                out.add(l);
            }
        }
        return out;
    }
}
