package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

/** The voices of the hotel. Everything in it that is dangerous is heard before it is seen, and nothing else sounds like it. */
public final class HotelSounds {
    // ---- doors, furniture, service
    public static final SoundEvent DOOR_OPENS = add("block.hotel_door.open");
    public static final SoundEvent DOOR_CLOSES = add("block.hotel_door.close");
    public static final SoundEvent DOOR_LOCKED = add("block.hotel_door.locked");
    public static final SoundEvent KEY_TURNS = add("block.hotel_door.key");
    /** One rap, for whoever counts them; and somebody who asks to be let in. */
    public static final SoundEvent KNOCK = add("block.hotel_door.knock"), KNOCKS = add("block.hotel_door.knocks");
    public static final SoundEvent CURTAIN = add("block.hotel_curtain.rustle");
    public static final SoundEvent PAPER_TEARS = add("block.hotel_wallpaper.tear");
    public static final SoundEvent LAMP_CLICK = add("block.hotel_lamp.click");
    public static final SoundEvent LAMP_BLINKS = add("block.hotel_lamp.blink");
    public static final SoundEvent DRAWER_OPENS = add("block.hotel_drawer.open");
    public static final SoundEvent DRAWER_CLOSES = add("block.hotel_drawer.close");
    public static final SoundEvent SUITCASE_OPENS = add("block.hotel_suitcase.open");
    public static final SoundEvent SUITCASE_CLOSES = add("block.hotel_suitcase.close");
    public static final SoundEvent WARDROBE = add("block.hotel_wardrobe.creak");
    public static final SoundEvent RADIATOR = add("block.hotel_radiator.knock");
    public static final SoundEvent BELL = add("block.hotel_bell.ring");
    public static final SoundEvent PIANO = add("block.hotel_piano.note");
    public static final SoundEvent RADIO = add("block.hotel_radio.whisper");
    public static final SoundEvent PHONE_RINGS = add("block.hotel_phone.ring");
    public static final SoundEvent PHONE_VOICE = add("block.hotel_phone.voice");
    public static final SoundEvent VENDING = add("block.hotel_vending.serve");
    public static final SoundEvent KEYS = add("block.hotel_key_rack.jingle");
    public static final SoundEvent CLOCK_STRIKES = add("block.hotel_clock.strike");
    public static final SoundEvent CLOCK_TICKS = add("block.hotel_clock.tick");
    public static final SoundEvent LIFT_DING = add("block.hotel_lift.ding");
    public static final SoundEvent LIFT_MOVES = add("block.hotel_lift.move");
    public static final SoundEvent LIFT_DOORS = add("block.hotel_lift.doors");
    public static final SoundEvent TIPS = add("item.hotel_tip.clink");
    public static final SoundEvent FOUND = add("item.hotel_found");
    public static final SoundEvent SIGN = add("item.hotel_sign.hang");
    public static final SoundEvent LIGHTER = add("item.hotel_lighter.flick");
    public static final SoundEvent HAIRPIN = add("item.hotel_hairpin.pick");
    public static final SoundEvent UMBRELLA = add("item.hotel_umbrella.open");

    // ---- the place itself
    public static final SoundEvent LOBBY_MUSIC = add("music.hotel.lobby"), MUSIC_RUNNER = add("music.hotel.runner"), MUSIC_THIRTEEN = add("music.hotel.thirteen"), MUSIC_WALL = add("music.hotel.wall"),
        MUSIC_TEA = add("music.hotel.tea"), MUSIC_CAT = add("music.hotel.cat");
    public static final SoundEvent AIR_LOBBY = add("ambient.hotel.air.lobby"), AIR_CORRIDOR = add("ambient.hotel.air.corridor"), AIR_ROOM = add("ambient.hotel.air.room"), AIR_DREAD = add("ambient.hotel.air.dread"),
        AIR_COSY = add("ambient.hotel.air.cosy"), AIR_VOID = add("ambient.hotel.air.void"), AIR_TILES = add("ambient.hotel.air.tiles");
    /** What others do in a house so large, now and then; and what it does itself, behind one's back. */
    public static final SoundEvent FAR = add("ambient.hotel.far"), FAR_DREAD = add("ambient.hotel.far_dread");
    public static final SoundEvent RAIN = add("ambient.hotel.rain");
    public static final SoundEvent STEPS_ABOVE = add("ambient.hotel.steps_above");
    public static final SoundEvent WHISPER = add("ambient.hotel.whisper");
    public static final SoundEvent CREAK = add("ambient.hotel.creak");
    public static final SoundEvent SHIVER = add("ambient.hotel.shiver");
    public static final SoundEvent HEART = add("ambient.hotel.heart");
    public static final SoundEvent UNFOLDS = add("ambient.hotel.unfolds");
    public static final SoundEvent RIGHT = add("ambient.hotel.right");
    public static final SoundEvent WRONG = add("ambient.hotel.wrong");
    public static final SoundEvent WHALE = add("ambient.hotel.whale");
    public static final SoundEvent WALTZ_LONG = add("music.hotel.waltz_long");
    public static final SoundEvent WALTZ_SHORT = add("music.hotel.waltz_short");
    public static final SoundEvent WALTZ_FALSE = add("music.hotel.waltz_false");

    // ---- what is heard through a door before it is opened
    public static final SoundEvent BEHIND_WATER = add("hotel.behind.water");
    public static final SoundEvent BEHIND_SNORE = add("hotel.behind.snore");
    public static final SoundEvent BEHIND_MUSIC = add("hotel.behind.music");
    public static final SoundEvent BEHIND_FIRE = add("hotel.behind.fire");
    public static final SoundEvent BEHIND_WIND = add("hotel.behind.wind");
    public static final SoundEvent BEHIND_STEPS = add("hotel.behind.steps");
    public static final SoundEvent BEHIND_PHONE = add("hotel.behind.phone");
    public static final SoundEvent BEHIND_CLOCK = add("hotel.behind.clock");
    public static final SoundEvent BEHIND_LIFT = add("hotel.behind.lift");

    // ---- the staff
    public static final SoundEvent PORTER_SPEAKS = add("entity.hotel_porter.speak");
    public static final SoundEvent PORTER_ANGRY = add("entity.hotel_porter.angry");
    public static final SoundEvent PORTER_HURT = add("entity.hotel_porter.hurt");
    public static final SoundEvent BELLHOP_STEPS = add("entity.hotel_bellhop.step");
    public static final SoundEvent BELLHOP_LOCKS = add("entity.hotel_bellhop.locks");
    public static final SoundEvent BELLHOP_GRABS = add("entity.hotel_bellhop.grab");
    public static final SoundEvent BELLHOP_PLEASED = add("entity.hotel_bellhop.pleased");
    public static final SoundEvent BELLHOP_HURT = add("entity.hotel_bellhop.hurt");
    public static final SoundEvent CART_SQUEAKS = add("entity.hotel_cart.squeak");
    public static final SoundEvent CART_ROLLS = add("entity.hotel_cart.roll");
    public static final SoundEvent CART_TAKES = add("entity.hotel_cart.take");
    public static final SoundEvent PAPERER_RIPPLES = add("entity.hotel_paperer.ripple");
    public static final SoundEvent PAPERER_GRABS = add("entity.hotel_paperer.grab");
    public static final SoundEvent PAPERER_LETS_GO = add("entity.hotel_paperer.let_go");
    public static final SoundEvent LIFTMAN_SPEAKS = add("entity.hotel_liftman.speak");
    public static final SoundEvent CAT_PURRS = add("entity.hotel_cat.purr");
    public static final SoundEvent CAT_MEWS = add("entity.hotel_cat.mew");
    public static final SoundEvent CAT_HISSES = add("entity.hotel_cat.hiss");
    public static final SoundEvent DANCERS = add("entity.hotel_dancer.swish");
    public static final SoundEvent DANCERS_TURN = add("entity.hotel_dancer.turn");
    public static final SoundEvent SLEEPER_SNORES = add("entity.hotel_sleeper.snore");
    public static final SoundEvent SLEEPER_STIRS = add("entity.hotel_sleeper.stir");

    // ---- the floors above the twentieth number
    public static final SoundEvent SHEET = add("block.hotel_sheet.part");
    public static final SoundEvent PASSES = add("block.hotel_through_door.pass");
    public static final SoundEvent PHONE_PICKED = add("block.hotel_phone.pick"), PHONE_DIALS = add("block.hotel_phone.dial");
    /** What a handset says for itself: that it rings at the other end, that one is not to be spoken with, that there is no such number. */
    public static final SoundEvent PHONE_TONE = add("block.hotel_phone.tone"), PHONE_ENGAGED = add("block.hotel_phone.engaged"), PHONE_DEAD = add("block.hotel_phone.dead");
    public static final SoundEvent CLOCK_WOUND = add("block.hotel_clock.wind");
    public static final SoundEvent WATERS = add("item.hotel_watering_can.pour"), DOOR_GROWS = add("block.hotel_bud.grow"), DOOR_FALLS = add("block.hotel_bud.fall");
    /** Five seconds of a downpour, and how it stops in the air. */
    public static final SoundEvent RAIN_RUNS = add("ambient.hotel.rain_runs"), RAIN_STOPS = add("ambient.hotel.rain_stops");
    public static final SoundEvent PAINT = add("ambient.hotel.paint"), INTO_PICTURE = add("ambient.hotel.into_picture");
    public static final SoundEvent WALLS_IN = add("ambient.hotel.walls_in"), WALLS_OUT = add("ambient.hotel.walls_out");
    public static final SoundEvent TURNS_OVER = add("ambient.hotel.turns_over");
    public static final SoundEvent MIRROR = add("ambient.hotel.mirror");
    public static final SoundEvent GIANT_SNORES = add("ambient.hotel.giant.snore"), GIANT_STIRS = add("ambient.hotel.giant.stir"), GIANT_WAKES = add("ambient.hotel.giant.wake");
    public static final SoundEvent SITS_DOWN = add("ambient.hotel.sits_down"), BLINKS = add("ambient.hotel.blinks");
    public static final SoundEvent AIR_LINEN = add("ambient.hotel.air.linen"), AIR_FLOOD = add("ambient.hotel.air.flood"), AIR_UPSIDE = add("ambient.hotel.air.upside"), AIR_GARDEN = add("ambient.hotel.air.garden");
    public static final SoundEvent BEHIND_LINEN = add("hotel.behind.linen"), BEHIND_DRIPS = add("hotel.behind.drips"), BEHIND_BREATH = add("hotel.behind.breath"), BEHIND_GARDEN = add("hotel.behind.garden"),
        BEHIND_GIANT = add("hotel.behind.giant");
    public static final SoundEvent MATRON_KEYS_FAR = add("entity.hotel_matron.keys_far"), MATRON_KEYS = add("entity.hotel_matron.keys"), MATRON_STEPS = add("entity.hotel_matron.step"), MATRON_HUMS = add("entity.hotel_matron.hum"),
        MATRON_FINDS = add("entity.hotel_matron.find"), MATRON_TUCKS = add("entity.hotel_matron.tuck");
    public static final SoundEvent NEIGHBOUR_KNOCKS = add("entity.hotel_neighbour.knock"), NEIGHBOUR_PRESSES = add("entity.hotel_neighbour.press"), NEIGHBOUR_BREAKS = add("entity.hotel_neighbour.break"),
        NEIGHBOUR_REACHES = add("entity.hotel_neighbour.reach"), NEIGHBOUR_PLEASED = add("entity.hotel_neighbour.pleased");
    public static final SoundEvent OVERSLEEPER_SNORES = add("entity.hotel_oversleeper.snore"), OVERSLEEPER_WAKES = add("entity.hotel_oversleeper.wake"), OVERSLEEPER_STEPS = add("entity.hotel_oversleeper.step"),
        OVERSLEEPER_MUTTERS = add("entity.hotel_oversleeper.mutter"), OVERSLEEPER_TOUCHES = add("entity.hotel_oversleeper.touch"), OVERSLEEPER_YAWNS = add("entity.hotel_oversleeper.yawn"),
        OVERSLEEPER_HURT = add("entity.hotel_oversleeper.hurt"), OVERSLEEPER_DIES = add("entity.hotel_oversleeper.death");

    // ---- the floors above the sixtieth
    public static final SoundEvent ECHO_STEPS = add("entity.hotel_echo.step"), ECHO_COMES = add("entity.hotel_echo.come"), ECHO_RETURNS = add("entity.hotel_echo.return"), ECHO_STRIKES = add("entity.hotel_echo.strike");
    public static final SoundEvent COATS = add("block.hotel_coats.rustle"), CORD = add("block.hotel_cord.pull");

    // ---- the hundredth number
    public static final SoundEvent MANAGER_WAKES = add("entity.hotel_manager.wake"), MANAGER_STEPS = add("entity.hotel_manager.step"), MANAGER_SWEEPS = add("entity.hotel_manager.sweep"), MANAGER_RAISES = add("entity.hotel_manager.raise"),
        MANAGER_STAMPS = add("entity.hotel_manager.stamp"), MANAGER_RINGS = add("entity.hotel_manager.ring"), MANAGER_WINDS = add("entity.hotel_manager.wind"), MANAGER_TURNS_BACK = add("entity.hotel_manager.turn_back"),
        MANAGER_KNOCKED = add("entity.hotel_manager.knock"), MANAGER_OPENS = add("entity.hotel_manager.open"), MANAGER_SHUTS = add("entity.hotel_manager.shut"), MANAGER_HURT = add("entity.hotel_manager.hurt"),
        MANAGER_STRIKES = add("entity.hotel_manager.strike"), MANAGER_COUNTS = add("entity.hotel_manager.count"), MANAGER_STOPS = add("entity.hotel_manager.stop"), BILL_THROWN = add("entity.hotel_manager.bill"), BILL_CUTS = add("entity.hotel_manager.bill_cut");
    /** What is heard before the hall changes, and when it does: chandeliers on their chains, lamps, pipes, glass; and the floor going, one hour of it at a time. */
    public static final SoundEvent HALL_SWAYS = add("ambient.hotel.hall.sway"), HALL_TURNS = add("ambient.hotel.hall.turn"), HALL_FLICKERS = add("ambient.hotel.hall.flicker"), HALL_PIPES = add("ambient.hotel.hall.pipes"),
        HALL_FILLS = add("ambient.hotel.hall.fill"), HALL_GLASS = add("ambient.hotel.hall.glass"), HALL_CRACKS = add("ambient.hotel.hall.crack"), HALL_FALLS = add("ambient.hotel.hall.fall"), HALL_RETURNS = add("ambient.hotel.hall.return"),
        HALL_APPLAUSE = add("ambient.hotel.hall.applause"), AIR_HALL = add("ambient.hotel.air.hall");
    public static final SoundEvent MUSIC_RECEPTION = add("music.hotel.manager.reception"), MUSIC_RECKONING = add("music.hotel.manager.reckoning"), MUSIC_CHECKOUT = add("music.hotel.manager.checkout"), WALTZ_HALL = add("music.hotel.waltz_hall");
    /** The floors above the sixtieth: a house whose lamps are out, leather and dust, a night that has been already, a room that is almost one's own. */
    public static final SoundEvent AIR_NIGHT = add("ambient.hotel.air.night"), AIR_LUGGAGE = add("ambient.hotel.air.luggage"), AIR_YESTERDAY = add("ambient.hotel.air.yesterday"), AIR_HOME = add("ambient.hotel.air.home");
    /** Somebody, behind a door; only one hears them. */
    public static final SoundEvent CALLS = add("ambient.hotel.calls");
    public static final SoundEvent MUSIC_YESTERDAY = add("music.hotel.yesterday"), MUSIC_HOME = add("music.hotel.home");

    private HotelSounds() {
    }

    private static SoundEvent add(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    static void init() {
    }
}
