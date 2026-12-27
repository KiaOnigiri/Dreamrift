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
            // (nor is what stands behind somebody's own door a room of the hotel)
            if (!p.kind.equals("passage") && !p.id.getPath().matches("number_(room|suite|penthouse)")) {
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
        eased(one, two);
        int from = HotelTests.floor(plan);
        both(one, two, HotelTests.put(HotelBot.of(one), plan, from, c -> {
        }), from);
    }

    private static void eased(ServerPlayerEntity one, ServerPlayerEntity two) {
        HotelTests.server = one.getServer();
        for (ServerPlayerEntity p : List.of(one, two)) {
            Lodger l = Stay.lodger(p);
            if (l != null) {
                l.heldBy = null;
            }
            p.stopRiding();
            p.setHealth(p.getMaxHealth());
        }
    }

    private static void both(ServerPlayerEntity one, ServerPlayerEntity two, Room r, int from) {
        if (one != two && together(one, two)) {
            Lodger l = Stay.lodger(two);
            l.room = null;
            HotelOpen.uncrossed(l);
            l.number = from;
            l.tremble = 0.0F;
            l.put = 0;
            Folds.to(two, Vec3d.ofBottomCenter(r.entrance()), 0.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ the wing

    public static List<String> oddities() {
        return new ArrayList<>(new java.util.TreeSet<>(com.windykindy49.dreamrift.hotel.wing.Twists.names()));
    }

    /** A plain room beyond No. 200 in which this is untrue. */
    public static void odd(ServerPlayerEntity one, ServerPlayerEntity two, String what) {
        eased(one, two);
        both(one, two, HotelOpen.put(HotelBot.of(one), "bedroom_twin", 205, what), 205);
    }

    /** One stands before the desk in the hall, has stopped the clock of the house, and speaks to the Porter. */
    public static void speak(ServerPlayerEntity p) {
        HotelTests.server = p.getServer();
        Master.beat(p);
        Room r = Stay.lodger(p).room;
        var porter = HotelOpen.porter(r);
        Room.Place f = r.spot("front");
        com.windykindy49.dreamrift.Dreamrift.LOG.info("AFAR TOUR the Porter: " + porter + ", before the desk " + (f == null ? null : f.pos()));
        if (porter != null) {
            Folds.to(p, f != null ? f.floor() : porter.getPos().add(0.0, 0.0, 2.5), 180.0F);
            p.interact(porter, net.minecraft.util.Hand.MAIN_HAND);
        }
    }

    /** The guest book, with a few who have been here. */
    public static void book(ServerPlayerEntity p) {
        HotelState s = HotelState.of(p.getServer());
        for (int i = 0; i < 12; i++) {
            HotelState.Line l = s.line(java.util.UUID.nameUUIDFromBytes(new byte[]{(byte)i}));
            l.name = "Guest_" + i;
            l.best = 1313 / (i + 1);
            l.night = 40 / (i + 1);
            l.words = i % 3 == 0 ? "" : "Чай хороший, соседи стучат. " + i;
            l.day = 40 + i;
        }
        HotelNet.openBook(p);
    }

    /** One has been in the hotel: only to such the door on the plane comes. */
    public static void known(ServerPlayerEntity p) {
        HotelTests.server = p.getServer();
        HotelGuest.of(p).setKnown();
    }

    public static void river(ServerPlayerEntity p) {
        door = null;
        p.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
        com.windykindy49.dreamrift.hotel.wing.WingOpen.toRiver(p);
    }

    private static com.windykindy49.dreamrift.hotel.wing.RevolvingDoor door;

    /** Down onto the river as soon as it is there; then the door is asked for, until it stands and turns. */
    public static boolean risen(ServerPlayerEntity p) {
        BlockPos top = p.getWorld().getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockPos());
        if (door == null) {
            if (top.getY() <= p.getWorld().getBottomY() + 1) {
                return false;
            }
            p.networkHandler.requestTeleport(p.getX(), top.getY() + 0.6, p.getZ(), 0.0F, 0.0F);
            door = com.windykindy49.dreamrift.hotel.wing.RevolvingDoor.rise(p);
        }
        return door != null && door.state() == com.windykindy49.dreamrift.hotel.wing.RevolvingDoor.TURNS;
    }

    /** Before the door, and looking at it. */
    public static void beside(ServerPlayerEntity p) {
        if (door != null) {
            p.networkHandler.requestTeleport(door.getX(), door.getY() + 0.2, door.getZ() + 2.4, 180.0F, 5.0F);
        }
    }
}
