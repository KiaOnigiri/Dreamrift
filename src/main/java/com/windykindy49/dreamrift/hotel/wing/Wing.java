package com.windykindy49.dreamrift.hotel.wing;

import net.minecraft.entity.player.PlayerEntity;

import com.windykindy49.dreamrift.hotel.HotelGuest;

/** The wing without end: whatever lies behind the hundredth number. */
public final class Wing {
    private Wing() {
    }

    public static void init() {
    }

    /** Whether this guest has been as far as the number that is not there, and may live in it. */
    public static boolean livesInThirteen(PlayerEntity p) {
        return HotelGuest.of(p).raw().getInt("wing") >= 1313;
    }
}
