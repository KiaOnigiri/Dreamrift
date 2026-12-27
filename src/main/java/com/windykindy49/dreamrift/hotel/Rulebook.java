package com.windykindy49.dreamrift.hotel;

import java.util.ArrayList;
import java.util.List;

/** The booklet "House rules". A line stands in it from the moment its rule has been met; the words are in the language file. */
public final class Rulebook {
    /** Every line there is, in the order of the booklet and with its number there: what a guest has to have met for it, which is also the name of the line. There is no thirteenth, until there is. */
    public static final String[] LINES = {"lobby", "bell", "key", "landing", "tremble", "bellhop", "supper", "cart", "paperer", "liftman", "cat", "long", "thirteen", "behind", "dollhouse", "falling", "stairs",
        "two_doors", "asleep", "party", "wrong_lift", "void", "phone", "matron", "oversleeper", "neighbour", "breathing", "mirror", "downpour", "flip", "painting", "door_tree", "giant", "own",
        "one_lamp", "lights_out", "cases", "watchers", "nested", "echo", "two_times", "cords", "echo_hall", "misplaced", "selves", "manager",
        "wing_waltz", "wing_steps", "wing_clock", "wing_dark", "wing_feather", "wing_liar"};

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
