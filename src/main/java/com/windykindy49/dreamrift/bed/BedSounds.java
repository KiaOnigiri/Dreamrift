package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

/** The sounds of the chapter; they are made in tools/bed_sounds.py. */
public final class BedSounds {
    // coming and going
    public static final SoundEvent CRAWL = add("crawl"), STIR = add("stir"), DAWN = add("dawn"), LAMP_ON = add("lamp_on"), CHILD_CRIES = add("child_cries");
    // the room
    public static final SoundEvent DOOR_OPENS = add("door_opens"), DOOR_CREAKS = add("door_creaks"), DOOR_SHUTS = add("door_shuts"), BREATH_IN = add("breath_in"), BREATH_OUT = add("breath_out"), SIGH = add("sigh"),
        FLOORBOARD = add("floorboard"), CAR = add("car"), CLOCK = add("clock"), AIR_EVENING = add("air_evening"), AIR_NIGHT = add("air_night"), LULLABY = add("lullaby"), LULLABY_SOUR = add("lullaby_sour"), WIND_UP = add("wind_up");
    // what one finds and does
    public static final SoundEvent PICK = add("pick"), PUT = add("put"), MEND = add("mend"), MENDED = add("mended"), BRICK_ON = add("brick_on"), BRICK_OFF = add("brick_off"), DOMINO = add("domino"), PAPER = add("paper"),
        CLOTH = add("cloth"), BUNDLE = add("bundle"), GIFT = add("gift"), BADGE = add("badge");
    // toys
    public static final SoundEvent TORCH_ON = add("torch_on"), TORCH_OFF = add("torch_off"), TORCH_DYING = add("torch_dying"), YOYO = add("yoyo"), SLING_PULL = add("sling_pull"), SLING_SHOT = add("sling_shot"),
        MARBLE = add("marble"), SQUIRT = add("squirt"), SPLASH = add("splash"), TOP_SPIN = add("top_spin"), TOP_FALL = add("top_fall"), PLANE = add("plane"), CAR_WIND = add("car_wind"), CAR_GO = add("car_go"), BEAR = add("bear"), BEAR_HURT = add("bear_hurt"), BEAR_GONE = add("bear_gone"),
        SOLDIER_STEP = add("soldier_step"), SOLDIER_SHOT = add("soldier_shot"), SOLDIER_HURT = add("soldier_hurt"), SOLDIER_DOWN = add("soldier_down"), CAPTAIN = add("captain"), TRAIN_GO = add("train_go"), TRAIN_WHISTLE = add("train_whistle");
    // crayons
    public static final SoundEvent CRAYON = add("crayon"), RUB = add("rub"), GIGGLE = add("giggle"), HOLE_OPENS = add("hole_opens"), HOLE_SHUTS = add("hole_shuts"), FRIEND_RISES = add("friend_rises"), FRIEND_WET = add("friend_wet"),
        FRIEND_HURT = add("friend_hurt"), FRIEND_GONE = add("friend_gone");
    // what gets up in the dark
    public static final SoundEvent DUST_HOP = add("dust_hop"), DUST_HURT = add("dust_hurt"), DUST_GONE = add("dust_gone"), DUST_MERGE = add("dust_merge"), SOCK_SLIDE = add("sock_slide"), SOCK_BITE = add("sock_bite"), SOCK_SLEEP = add("sock_sleep"),
        SOCK_NO = add("sock_no"), SOCK_HURT = add("sock_hurt"), SOCK_GONE = add("sock_gone"), BROKEN_STEP = add("broken_step"), BROKEN_STAB = add("broken_stab"), BROKEN_HURT = add("broken_hurt"), BROKEN_FALLS = add("broken_falls"), BRANCH_SCRATCH = add("branch_scratch"), BRANCH_GRAB = add("branch_grab"),
        BRANCH_BURNS = add("branch_burns");

    private BedSounds() {
    }

    private static SoundEvent add(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id("bed." + name), SoundEvent.of(Dreamrift.id("bed." + name)));
    }

    static void init() {
    }
}
