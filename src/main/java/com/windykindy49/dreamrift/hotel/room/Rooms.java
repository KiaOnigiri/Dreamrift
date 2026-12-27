package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.RoomKinds;

/** The rooms that are not simply rooms. */
public final class Rooms {
    private Rooms() {
    }

    public static void init() {
        RoomKinds.add("lobby", Anchors.Lobby::new);
        RoomKinds.add("landing", Anchors.Landing::new);
        RoomKinds.add("cozy", Quiet.Cozy::new);
        RoomKinds.add("phone", Quiet.Phone::new);
        RoomKinds.add("piano", Quiet.Player::new);
        RoomKinds.add("many_doors", Quiet.ManyDoors::new);
        RoomKinds.add("lesson_bellhop", () -> new Staff.Lesson("bellhop"));
        RoomKinds.add("lesson_cart", () -> new Staff.Lesson("cart"));
        RoomKinds.add("lesson_paperer", () -> new Staff.Lesson("paperer"));
        RoomKinds.add("long", Untrue.Long::new);
        RoomKinds.add("stairs", Untrue.Stairs::new);
        RoomKinds.add("falling", Untrue.Falling::new);
        RoomKinds.add("two_doors", Untrue.TwoDoors::new);
        RoomKinds.add("behind", BehindRoom::new);
        RoomKinds.add("dollhouse", DollhouseRoom::new);
        RoomKinds.add("asleep", AsleepRoom::new);
        RoomKinds.add("party", PartyRoom::new);
        RoomKinds.add("wrong_lift", Untrue.WrongLift::new);
        RoomKinds.add("void", VoidRoom::new);
        RoomKinds.add("twelve", TwelveRoom::new);
        // the floors above the twentieth number
        for (String who : new String[]{"matron", "neighbour", "oversleeper"}) {
            RoomKinds.add("lesson_" + who, () -> new Staff.Lesson(who));
        }
        RoomKinds.add("breathing", Linen.Breathing::new);
        RoomKinds.add("mirror", Linen.Mirror::new);
        RoomKinds.add("ward", Linen.Ward::new);
        RoomKinds.add("downpour", Flooded.Downpour::new);
        RoomKinds.add("sleepers", Flooded.Sleepers::new);
        RoomKinds.add("flip", Upside.Flip::new);
        RoomKinds.add("painting", Upside.Painting::new);
        RoomKinds.add("knocking", Upside.Knocking::new);
        RoomKinds.add("door_tree", Garden.DoorTree::new);
        RoomKinds.add("giant", Garden.Giant::new);
        RoomKinds.add("own", OwnRoom::new);
        // and above the sixtieth
        RoomKinds.add("lesson_echo", () -> new Staff.Lesson("echo"));
        RoomKinds.add("one_lamp", Night.OneLamp::new);
        RoomKinds.add("lights_out", Night.LightsOut::new);
        RoomKinds.add("cases", Luggage.Cases::new);
        RoomKinds.add("nested", Luggage.Nested::new);
        RoomKinds.add("watchers", Luggage.Watchers::new);
        RoomKinds.add("two_times", Yesterday.TwoTimes::new);
        RoomKinds.add("cords", Yesterday.Cords::new);
        RoomKinds.add("echo_hall", Yesterday.EchoHall::new);
        RoomKinds.add("selves", Yours.Selves::new);
        RoomKinds.add("ballroom", Ballroom::new);
    }
}
