package com.windykindy49.dreamrift.hotel;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The hotel shown to real players on a server of its own, room by room (see DevAfarTour). Never shipped. */
public final class DevHotelTour {
    private DevHotelTour() {
    }

    /** Every room there is, but for the passages. */
    public static List<String> rooms() {
        List<String> ids = new ArrayList<>();
        for (RoomPlan p : RoomPlans.all()) {
            // (a passage leads from a landing and to one, and has no number of its own)
            if (!p.kind.equals("passage")) {
                ids.add(p.id.getPath());
            }
        }
        java.util.Collections.sort(ids);
        return ids;
    }

    /** Lays the card under a pillow. */
    public static boolean card(ServerPlayerEntity p, BlockPos head) {
        HotelTests.server = p.getServer();
        p.getInventory().clear();
        p.getInventory().insertStack(HotelTests.vial(20));
        return Hotel.underPillow(p, head, new ItemStack(HotelItems.CARD));
    }

    public static boolean in(ServerPlayerEntity p) {
        Lodger l = Stay.lodger(p);
        return Hotel.is(p.getWorld()) && l != null && l.room != null && l.crossing == null;
    }

    public static boolean together(ServerPlayerEntity one, ServerPlayerEntity two) {
        return Stay.lodger(one) != null && Stay.lodger(two) != null && Stay.lodger(one).stay == Stay.lodger(two).stay;
    }

    /** Puts up a room, and both of them into it. */
    public static void room(ServerPlayerEntity one, ServerPlayerEntity two, String plan) {
        HotelTests.server = one.getServer();
        for (ServerPlayerEntity p : List.of(one, two)) {
            Lodger l = Stay.lodger(p);
            if (l != null) {
                l.heldBy = null;
            }
            p.stopRiding();
            p.setHealth(p.getMaxHealth());
        }
        int from = HotelTests.floor(plan);
        Room r = HotelTests.put(HotelBot.of(one), plan, from, c -> {
        });
        if (one != two && together(one, two)) {
            Lodger l = Stay.lodger(two);
            l.room = null;
            l.crossing = null;
            l.number = from;
            l.tremble = 0.0F;
            l.put = 0;
            Folds.to(two, Vec3d.ofBottomCenter(r.entrance()), 0.0F);
        }
    }
}
