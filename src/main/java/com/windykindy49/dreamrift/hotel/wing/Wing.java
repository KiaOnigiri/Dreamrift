package com.windykindy49.dreamrift.hotel.wing;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.hotel.Further;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Master;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomKinds;
import com.windykindy49.dreamrift.hotel.Stay;

/** The wing without end: whatever lies behind the hundredth number, and what one brings home from there. The hotel calls it where the two meet. */
public final class Wing {
    /** The numbers of the wing that are deeds in themselves. */
    private static final int[] MARKS = {101, 200, 300, 500, 1000};

    private Wing() {
    }

    public static void init() {
        WingThings.init();
        WingNet.init();
        GuestBook.init();
        RoomKinds.add("twelve_last", LastRoom::new);
        // whoever stops the master of the house with others is told by the door itself that the corridor goes on
        Master.EVENT.register((guest, times) -> Further.opened(Stay.of(guest.getUuid())));
        UseBlockCallback.EVENT.register(ChainEntity::use);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 40 == 11) {
                ThirteenCat.home(server);
                RevolvingDoor.watch(server);
            }
        });
    }

    // ------------------------------------------------------------------------------------------------ whom it knows

    /** Whether the doors of the staff are open to this guest, who has been past the thousandth number. */
    public static boolean staff(PlayerEntity p) {
        return HotelGuest.of(p).raw().getBoolean("wingStaff");
    }

    /** Whether this guest has been in the number that is not there, and may live in it. */
    public static boolean livesInThirteen(PlayerEntity p) {
        return HotelGuest.of(p).raw().getBoolean("wingThirteen");
    }

    // ------------------------------------------------------------------------------------------------ what the hotel tells it

    /** A room of a chain has been laid, and everything in it is in its place. */
    public static void built(Room r) {
        Postcards.hide(r);
        r.twists.forEach(Twist::built);
    }

    /** Somebody has come farther tonight than they were. */
    public static void reached(ServerPlayerEntity p, int number) {
        if (!Further.beyond(number)) {
            return;
        }
        HotelGuest g = HotelGuest.of(p);
        if (g.raw().getInt("wing") < number) {
            g.raw().putInt("wing", number);
            DreamerState.of(p.getServer()).markDirty();
        }
        Hotel.learn(p, "wing_beyond");
        if (number > 200) {
            Hotel.learn(p, "wing_two");
        }
        for (int m : MARKS) {
            if (number >= m) {
                Hotel.grant(p, "wing_" + m);
            }
        }
    }

    /** Somebody has come to a landing. */
    public static void landed(Lodger l, Room landing) {
        GuestBook.landed(l.player(), l.guest(), landing.number);
        reached(l.player(), landing.number);
        Gifts.landed(l, landing);
    }

    /** Something in a room is touched. Returns whether that was all there was to it. */
    public static boolean used(Lodger l, Room r, BlockPos pos, BlockState st) {
        return Gifts.used(l, r, pos, st);
    }
}
