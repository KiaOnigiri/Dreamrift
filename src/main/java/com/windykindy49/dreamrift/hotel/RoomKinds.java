package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Who runs which kind of room. */
public final class RoomKinds {
    private static final Map<String, Supplier<RoomKind>> ALL = new LinkedHashMap<>();

    private RoomKinds() {
    }

    /** A room with nothing untrue in it. */
    static final class Plain extends RoomKind {
        @Override
        protected boolean served() {
            return true;
        }
    }

    /** The passage behind a curtain. */
    static final class Passage extends RoomKind {
        @Override
        protected boolean visited() {
            return false;
        }
    }

    public static void add(String kind, Supplier<RoomKind> maker) {
        ALL.put(kind, maker);
    }

    static void init() {
        add("plain", Plain::new);
        add("passage", Passage::new);
        com.windykindy49.dreamrift.hotel.room.Rooms.init();
    }

    static java.util.Collection<String> names() {
        return ALL.keySet();
    }

    static boolean has(String kind) {
        return ALL.containsKey(kind);
    }

    static RoomKind create(String kind) {
        Supplier<RoomKind> s = ALL.get(kind);
        if (s == null) {
            Dreamrift.LOG.warn("Hotel: nobody runs a room of the kind '{}'", kind);
            return new Plain();
        }
        return s.get();
    }
}
