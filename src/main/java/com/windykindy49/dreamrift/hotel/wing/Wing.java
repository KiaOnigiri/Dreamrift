package com.windykindy49.dreamrift.hotel.wing;

import net.minecraft.entity.player.PlayerEntity;

import com.windykindy49.dreamrift.hotel.Further;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.Master;
import com.windykindy49.dreamrift.hotel.Stay;

/** The wing without end: whatever lies behind the hundredth number. */
public final class Wing {
    private Wing() {
    }

    public static void init() {
        WingThings.init();
        // whoever stops the master of the house with others is told by the door itself that the corridor goes on
        Master.EVENT.register((guest, times) -> Further.opened(Stay.of(guest.getUuid())));
    }

    /** Whether the doors of the staff are open to this guest, who has been past the thousandth number. */
    public static boolean staff(PlayerEntity p) {
        return HotelGuest.of(p).raw().getBoolean("wingStaff");
    }

    /** Whether this guest has been as far as the number that is not there, and may live in it. */
    public static boolean livesInThirteen(PlayerEntity p) {
        return HotelGuest.of(p).raw().getInt("wing") >= 1313;
    }
}
