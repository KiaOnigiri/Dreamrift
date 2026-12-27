package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * The master of the house, Mr Thirteen, as far as anybody besides himself has to know of him: whether a guest has stopped him, and how often. What there is beyond the
 * hundredth number, and the key without a number, ask here. It is kept in the guest's own record, so it lives as long as the guest does.
 */
public final class Master {
    private static final String BEATEN = "master";

    /** He has just been stopped by this guest. Whatever comes of it listens here, and he need not know of it. */
    @FunctionalInterface
    public interface Beaten {
        /** @param times how often this guest has stopped him by now, the last time among them: 1 for the first. */
        void beaten(ServerPlayerEntity guest, int times);
    }

    public static final Event<Beaten> EVENT = EventFactory.createArrayBacked(Beaten.class, all -> (guest, times) -> {
        for (Beaten one : all) {
            one.beaten(guest, times);
        }
    });

    private Master() {
    }

    /** Whether this dreamer has stopped him at least once. */
    public static boolean beaten(Dreamer d) {
        return times(d) > 0;
    }

    /** How often this dreamer has stopped him. */
    public static int times(Dreamer d) {
        // (to ask is not to begin a record: nobody is to have one who has never heard of the hotel)
        return HotelGuest.written(d) ? HotelGuest.of(d).raw().getInt(BEATEN) : 0;
    }

    /** The fight is over and he has stopped at thirteen. To be called once for each guest who was in it, at its very end, while they still stand in the hall. */
    public static void beat(ServerPlayerEntity guest) {
        HotelGuest g = HotelGuest.of(guest);
        int times = g.raw().getInt(BEATEN) + 1;
        g.raw().putInt(BEATEN, times);
        DreamerState.of(guest.getServer()).markDirty();
        EVENT.invoker().beaten(guest, times);
    }
}
