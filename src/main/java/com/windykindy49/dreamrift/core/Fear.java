package com.windykindy49.dreamrift.core;

import java.util.ArrayList;
import java.util.List;

/** The rules a nightmare can live by. Each can be driven off by force, and each can be beaten for good only by doing what its rule asks. */
public enum Fear {
    /** The shade follows and quickens when you run. Stop and face it: while it is looked at, it stands. */
    CHASE("chase"),
    /** Every flame you turn away from goes out. Bring the last flame to the heart of the nightmare without taking your eyes off it. */
    DARKNESS("darkness"),
    /** Every door leads to the room you left. Go back through the door by which you came into the dream. */
    DOORS("doors"),
    /** The floor crumbles underfoot and there is nothing to hold on to. Stop holding on: the bottom is the way out. */
    FALLING("falling"),
    /** Any sound calls the nightmare to you. Creep to the bell and strike it: noise made on purpose drives it away. */
    SILENCE("silence"),
    /** The clock strikes and the goal draws away the faster, the faster you go. Stand still till the last stroke. */
    LATENESS("lateness"),
    /** The shade repeats every blow of yours, and it lands on you. Put the weapon away: the shade lowers its own. */
    DOUBLE("double"),
    /** The harder you pull, the slower you move. Be still: the dream lets go of one who does not pull. */
    MIRE("mire"),
    /** The nightmare looks like your pet or a villager you know. Find the one with no shadow. */
    FAMILIAR("familiar");

    public final String id;

    Fear(String id) {
        this.id = id;
    }

    public static Fear byId(String id) {
        for (Fear f : values()) {
            if (f.id.equals(id)) {
                return f;
            }
        }
        return null;
    }

    public static List<Fear> parse(String joined) {
        List<Fear> out = new ArrayList<>();
        for (String part : joined.split("\\+")) {
            Fear f = byId(part);
            if (f != null) {
                out.add(f);
            }
        }
        return out;
    }

    public static boolean solved(Dreamer d, Fear fear) {
        return d.known.contains("fear." + fear.id);
    }

    public static int solvedCount(Dreamer d) {
        int n = 0;
        for (Fear f : values()) {
            if (solved(d, f)) {
                n++;
            }
        }
        return n;
    }
}
