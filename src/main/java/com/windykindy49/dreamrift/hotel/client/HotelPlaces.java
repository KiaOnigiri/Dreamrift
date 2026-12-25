package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.client.sound.Place;
import com.windykindy49.dreamrift.client.sound.Place.Echo;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;

/**
 * What the rooms of the hotel sound of. A plan says it with one word (RoomPlan.air), the server passes the word on when one comes in, and the mod's own
 * {@link com.windykindy49.dreamrift.client.sound.DreamAir} does the rest. Corridors and plain rooms share their music, so that it goes on from door to door; in the
 * lobby and at the dancing a box plays that stands there, and where one has to listen there is no music at all.
 */
public final class HotelPlaces {
    private static final SoundEvent[] WALK = {HotelSounds.MUSIC_RUNNER, HotelSounds.MUSIC_THIRTEEN, HotelSounds.MUSIC_WALL}, REST = {HotelSounds.MUSIC_TEA, HotelSounds.MUSIC_CAT};
    private static final Echo HALL = new Echo(2.0F, 0.42F, 0.24F, 0.30F, 0.85F, 0.028F, 0.92F, 0.0F), CARPET = new Echo(1.2F, 0.28F, 0.22F, 0.45F, 0.70F, 0.010F, 0.82F, 0.0F), CHAMBER = new Echo(0.5F, 0.35F, 0.18F, 0.50F, 0.50F, 0.007F, 0.88F, 0.0F);

    static final Place LOBBY = new Place("hotel_lobby").air(HotelSounds.AIR_LOBBY, 0.75F).quiet().echo(HALL),
        LANDING = new Place("hotel_landing").air(HotelSounds.AIR_LOBBY, 0.60F).far(HotelSounds.FAR, 900, 2400).farAway(16.0, 28.0, false).music(700, 2200, REST).echo(new Echo(1.4F, 0.38F, 0.22F, 0.35F, 0.75F, 0.016F, 0.90F, 0.0F)),
        CORRIDOR = new Place("hotel_corridor").air(HotelSounds.AIR_CORRIDOR, 0.80F).far(HotelSounds.FAR, 420, 1300).farAway(14.0, 26.0, false).music(700, 2000, WALK).echo(CARPET),
        ROOM = new Place("hotel_room").air(HotelSounds.AIR_ROOM, 0.80F).far(HotelSounds.FAR, 600, 1700).farAway(14.0, 24.0, false).music(700, 2000, WALK).echo(CHAMBER),
        TILES = new Place("hotel_tiles").air(HotelSounds.AIR_TILES, 0.80F).far(HotelSounds.FAR, 700, 1900).farAway(14.0, 24.0, false).music(700, 2000, WALK).echo(new Echo(1.4F, 0.80F, 0.32F, 0.60F, 0.90F, 0.008F, 1.0F, 0.0F)),
        STAIRS = new Place("hotel_stairs").air(HotelSounds.AIR_CORRIDOR, 0.75F).far(HotelSounds.FAR, 500, 1500).farAway(14.0, 26.0, false).music(700, 2000, WALK).echo(new Echo(2.3F, 0.45F, 0.32F, 0.40F, 1.0F, 0.016F, 0.92F, 0.0F)),
        DREAD = new Place("hotel_dread").air(HotelSounds.AIR_DREAD, 0.85F).far(HotelSounds.FAR_DREAD, 340, 900).farAway(8.0, 15.0, true).quiet().echo(new Echo(2.6F, 0.25F, 0.32F, 0.35F, 0.95F, 0.018F, 0.62F, 0.25F)),
        COSY = new Place("hotel_cosy").air(HotelSounds.AIR_COSY, 0.80F).music(200, 900, REST).echo(new Echo(0.4F, 0.35F, 0.14F, 0.40F, 0.40F, 0.005F, 0.92F, 0.0F)),
        VOID = new Place("hotel_void").air(HotelSounds.AIR_VOID, 0.85F).quiet().echo(new Echo(4.0F, 0.40F, 0.30F, 0.05F, 0.90F, 0.09F, 0.55F, 0.4F)),
        PARTY = new Place("hotel_party").air(HotelSounds.AIR_ROOM, 0.45F).quiet().echo(new Echo(1.8F, 0.40F, 0.28F, 0.30F, 0.90F, 0.020F, 0.92F, 0.0F)),
        /** Behind the washing everything is near, and nothing is loud. */
        LINEN = new Place("hotel_linen").air(HotelSounds.AIR_LINEN, 0.80F).far(HotelSounds.FAR, 700, 1900).farAway(12.0, 22.0, false).music(700, 2000, WALK).echo(new Echo(0.35F, 0.20F, 0.12F, 0.55F, 0.40F, 0.004F, 0.70F, 0.0F)),
        FLOOD = new Place("hotel_flood").air(HotelSounds.AIR_FLOOD, 0.85F).far(HotelSounds.FAR, 700, 1900).farAway(14.0, 26.0, false).music(800, 2200, WALK).echo(new Echo(2.6F, 0.70F, 0.36F, 0.55F, 1.0F, 0.016F, 0.96F, 0.15F)),
        UPSIDE = new Place("hotel_upside").air(HotelSounds.AIR_UPSIDE, 0.80F).far(HotelSounds.FAR, 600, 1700).farAway(12.0, 24.0, false).music(800, 2200, WALK).echo(new Echo(1.5F, 0.30F, 0.26F, 0.40F, 0.80F, 0.022F, 0.80F, 0.3F)),
        GARDEN = new Place("hotel_garden").air(HotelSounds.AIR_GARDEN, 0.80F).far(HotelSounds.FAR, 900, 2400).farAway(16.0, 28.0, false).music(600, 1800, REST).echo(new Echo(1.8F, 0.75F, 0.22F, 0.25F, 0.80F, 0.020F, 1.0F, 0.0F)),
        /** Where something has to be heard: only the air of a closed room, and hardly that. */
        STILL = new Place("hotel_still").air(HotelSounds.AIR_ROOM, 0.55F).quiet().echo(CHAMBER);
    private static final Map<String, Place> NAMES = Map.ofEntries(Map.entry("lobby", LOBBY), Map.entry("landing", LANDING), Map.entry("corridor", CORRIDOR), Map.entry("room", ROOM), Map.entry("tiles", TILES), Map.entry("stairs", STAIRS),
        Map.entry("dread", DREAD), Map.entry("cosy", COSY), Map.entry("void", VOID), Map.entry("party", PARTY), Map.entry("still", STILL), Map.entry("linen", LINEN),
        Map.entry("flood", FLOOD), Map.entry("upside", UPSIDE), Map.entry("garden", GARDEN));

    private static Place now = LOBBY;

    private HotelPlaces() {
    }

    /** The word of the server; one that is not known here (a datapack may say what it likes) is a plain room. */
    static void tell(String name) {
        now = NAMES.getOrDefault(name, ROOM);
    }

    /** Where the listener is, or null if not in the hotel. */
    static Place here(MinecraftClient client) {
        if (client.world == null || !Hotel.is(client.world) && !com.windykindy49.dreamrift.hotel.own.Own.is(client.world)) {
            now = LOBBY;
            return null;
        }
        return now;
    }
}
