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

    private HotelSounds() {
    }

    private static SoundEvent add(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    static void init() {
    }
}
