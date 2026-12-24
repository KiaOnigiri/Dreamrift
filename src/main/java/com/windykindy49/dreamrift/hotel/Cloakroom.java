package com.windykindy49.dreamrift.hotel;

/** How much of a guest's own the hotel keeps: the cloakroom, which grows with the guest card, and the parcels sent to the bed. */
public final class Cloakroom {
    /** Places in the cloakroom without a card, and how many each step of the card adds. */
    public static int PLACES = 9, PLACES_PER_CARD = 9;
    /** The most there can ever be. */
    public static final int MOST = 54;
    /** From which landing on a second and a third parcel may be sent to the bed. */
    public static int SECOND_PARCEL = 20, THIRD_PARCEL = 50;

    private Cloakroom() {
    }

    public static int places(HotelGuest g) {
        return Math.min(MOST, Math.max(9, (PLACES + PLACES_PER_CARD * g.card()) / 9 * 9));
    }

    public static int parcels(HotelGuest g) {
        return g.landing() >= THIRD_PARCEL ? 3 : g.landing() >= SECOND_PARCEL ? 2 : 1;
    }
}
