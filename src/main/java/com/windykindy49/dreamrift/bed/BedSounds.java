package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;

/** The sounds of the chapter; they are made in tools/sound/bed.py. */
public final class BedSounds {
    // coming and going
    public static final SoundEvent CRAWL = add("crawl"), STIR = add("stir"), DAWN = add("dawn"), LAMP_ON = add("lamp_on"), CHILD_CRIES = add("child_cries");
    // the room
    public static final SoundEvent DOOR_OPENS = add("door_opens"), DOOR_CREAKS = add("door_creaks"), DOOR_SHUTS = add("door_shuts"), BREATH_IN = add("breath_in"), BREATH_OUT = add("breath_out"), SIGH = add("sigh"),
        FLOORBOARD = add("floorboard"), CAR = add("car"), CLOCK = add("clock"), LULLABY = add("lullaby"), LULLABY_SOUR = add("lullaby_sour"), WIND_UP = add("wind_up");
    // the air of it, what is heard behind the wall, and what is played there
    public static final SoundEvent AIR_EVENING = add("air_evening"), AIR_NIGHT = add("air_night"), AIR_FEAR = add("air_fear"), AIR_BLANKET = add("air_blanket"), AIR_UNDER = add("air_under"), EVENING_FAR = add("evening_far"), NIGHT_FAR = add("night_far"),
        MUSIC_EVENING = add("music_evening"), MUSIC_DARK = add("music_dark");
    // what one finds and does
    public static final SoundEvent PICK = add("pick"), PUT = add("put"), MEND = add("mend"), MENDED = add("mended"), BRICK_ON = add("brick_on"), BRICK_OFF = add("brick_off"), DOMINO = add("domino"), PAPER = add("paper"),
        CLOTH = add("cloth"), BUNDLE = add("bundle"), GIFT = add("gift"), BADGE = add("badge");
    // toys
    public static final SoundEvent TORCH_ON = add("torch_on"), TORCH_OFF = add("torch_off"), TORCH_DYING = add("torch_dying"), YOYO = add("yoyo"), SLING_PULL = add("sling_pull"), SLING_SHOT = add("sling_shot"),
        MARBLE = add("marble"), SQUIRT = add("squirt"), SPLASH = add("splash"), TOP_SPIN = add("top_spin"), TOP_FALL = add("top_fall"), PLANE = add("plane"), CAR_WIND = add("car_wind"), CAR_GO = add("car_go"), BEAR = add("bear"), BEAR_HURT = add("bear_hurt"), BEAR_GONE = add("bear_gone"),
        SOLDIER_STEP = add("soldier_step"), SOLDIER_SHOT = add("soldier_shot"), SOLDIER_HURT = add("soldier_hurt"), SOLDIER_DOWN = add("soldier_down"), CAPTAIN = add("captain"), TRAIN_GO = add("train_go"), TRAIN_WHISTLE = add("train_whistle");
    // crayons
    public static final SoundEvent CRAYON = add("crayon"), RUB = add("rub"), GIGGLE = add("giggle"), HOLE_OPENS = add("hole_opens"), HOLE_SHUTS = add("hole_shuts"), FRIEND_RISES = add("friend_rises"), FRIEND_WET = add("friend_wet"),
        FRIEND_HURT = add("friend_hurt"), FRIEND_GONE = add("friend_gone"), FRIEND_STEP = add("friend_step");
    // what gets up in the dark
    public static final SoundEvent DUST_IDLE = add("dust_idle"), SOCK_IDLE = add("sock_idle"), BROKEN_IDLE = add("broken_idle");
    public static final SoundEvent DUST_HOP = add("dust_hop"), DUST_HURT = add("dust_hurt"), DUST_GONE = add("dust_gone"), DUST_MERGE = add("dust_merge"), SOCK_SLIDE = add("sock_slide"), SOCK_BITE = add("sock_bite"), SOCK_SLEEP = add("sock_sleep"),
        SOCK_NO = add("sock_no"), SOCK_HURT = add("sock_hurt"), SOCK_GONE = add("sock_gone"), BROKEN_STEP = add("broken_step"), BROKEN_STAB = add("broken_stab"), BROKEN_HURT = add("broken_hurt"), BROKEN_FALLS = add("broken_falls"), BRANCH_SCRATCH = add("branch_scratch"), BRANCH_GRAB = add("branch_grab"),
        BRANCH_BURNS = add("branch_burns");

    // the doll's house, and whoever is in it
    public static final SoundEvent DOLL_IDLE = add("doll_idle"), DOLL_STEP = add("doll_step"), DOLL_UP = add("doll_up"), DOLL_FEELS = add("doll_feels"), DOLL_GRAB = add("doll_grab"), DOLL_NO = add("doll_no"), DOLL_HURT = add("doll_hurt"), DOLL_FALLS = add("doll_falls"),
        SEAMSTRESS = add("seamstress"), SEWS = add("sews"), THREAD_SNAPS = add("thread_snaps"), POUR = add("pour"), TOY_PIANO = add("toy_piano"), KNOCK = add("knock"), RAPIER = add("rapier");

    // the wardrobe
    public static final SoundEvent MOTH_FLIES = add("moth_flies"), MOTH_EATS = add("moth_eats"), MOTH_HURT = add("moth_hurt"), MOTH_FALLS = add("moth_falls"), MOTH_BURNS = add("moth_burns"), SCRATCHES = add("scratches"), HAMSTER_SQUEAKS = add("hamster_squeaks"),
        HAMSTER_SNIFFS = add("hamster_sniffs"), HAMSTER_EATS = add("hamster_eats"), HAMSTER_STEP = add("hamster_step"), HAMSTER_CHEEKS = add("hamster_cheeks"), HOOK_FLIES = add("hook_flies"), HOOK_HOLDS = add("hook_holds"), REEL = add("reel"),
        AIR_WOOD = add("air_wood"), WOOD_FAR = add("wood_far"), MUSIC_WOOD = add("music_wood");

    // the chair, and what is under the edge of the bed
    public static final SoundEvent SITTER_IDLE = add("sitter_idle"), SITTER_UP = add("sitter_up"), SITTER_STEP = add("sitter_step"), SITTER_DRAGS = add("sitter_drags"), SITTER_GRABS = add("sitter_grabs"), SITTER_THROWS = add("sitter_throws"), SITTER_TORN = add("sitter_torn"),
        SITTER_HURT = add("sitter_hurt"), SITTER_FALLS = add("sitter_falls"), HAND_STEP = add("hand_step"), HAND_GRABS = add("hand_grabs"), HAND_SHRINKS = add("hand_shrinks"), SHRINKS = add("shrinks");

    // he who lives under the bed
    public static final SoundEvent BOGEY_COMES = add("bogey_comes"), BOGEY_BREATH = add("bogey_breath"), BOGEY_STEP = add("bogey_step"), BOGEY_GROWLS = add("bogey_growls"), BOGEY_IDLE = add("bogey_idle"), BOGEY_CLAPS = add("bogey_claps"), BOGEY_SHAKES = add("bogey_shakes"),
        BOGEY_LAUGHS = add("bogey_laughs"), BOGEY_GROWS = add("bogey_grows"), BOGEY_SHRINKS = add("bogey_shrinks"), BOGEY_SULKS = add("bogey_sulks"), BOGEY_SMALL = add("bogey_small"), MUSIC_BOGEY = add("music_bogey"), MUSIC_BOGEY_LARGE = add("music_bogey_large"),
        MUSIC_BOGEY_SMALL = add("music_bogey_small"), STAR_LAMP = add("star_lamp");

    // other children's rooms: the way there, what comes there in the dark, what helps against it, and who lives there
    public static final SoundEvent LITTLE_DOOR = add("little_door"), TILE_FALLS = add("tile_falls"), FALLING = add("falling"), HERON_RISES = add("heron_rises"), HERON_STEPS = add("heron_steps"), HERON_SNAPS = add("heron_snaps"),
        TAP_DRIPS = add("tap_drips"), TAP_RUNS = add("tap_runs"), PIKE_COMES = add("pike_comes"), PIKE_BITES = add("pike_bites"), PIKE_BUMPS = add("pike_bumps"), PLUG_TUG = add("plug_tug"), PLUG_OUT = add("plug_out"),
        THUNDER = add("thunder"), LUG_PUSHES = add("lug_pushes"), BOX_SINGS = add("box_sings"), BOX_SHUTS = add("box_shuts");
    public static final SoundEvent[] RINGS = each("rings_"), SINGS = each("sings_"), HOSTS = each("host_");
    public static final SoundEvent AIR_OTHER = add("air_other"), AIR_HEIGHT = add("air_height"), AIR_WATER = add("air_water"), AIR_RAIN = add("air_rain"), MUSIC_OTHER = add("music_other");
    // the books
    public static final SoundEvent PAGE_TURNS = add("page_turns"), POPS_UP = add("pops_up"), WOLF_RIDES = add("wolf_rides"), WOLF_SNAPS = add("wolf_snaps"), TAB_PULLED = add("tab_pulled"), FLAP = add("flap"), FLAP_SCRATCHES = add("flap_scratches"),
        FOUND_ONE = add("found_one"), PAW = add("paw"), TALE_ENDS = add("tale_ends"), MUSIC_BOOK = add("music_book");
    // what one brings home
    public static final SoundEvent STICKER_ON = add("sticker_on"), STICKER_OFF = add("sticker_off"), CORK = add("cork"), PLOUGH = add("plough"), READS = add("reads");

    // what the room is made of, when one walks on it, strikes it, takes it down and puts it up
    /** Boards of a floor on which one is as large as a thumb: broad, varnished, hollow underneath. */
    public static final BlockSoundGroup BOARD = group("board");
    /** A carpet as high as grass, a blanket, a bear. */
    public static final BlockSoundGroup WOOL = group("wool");
    /** Cardboard, the backs of books, the leaves in them. */
    public static final BlockSoundGroup CARD = group("card");
    public static final BlockSoundGroup PLASTIC = group("plastic");
    public static final BlockSoundGroup TIN = group("tin");
    /** Dust that has lain for so long that it bears one. */
    public static final BlockSoundGroup FLUFF = group("fluff");

    private BedSounds() {
    }

    private static BlockSoundGroup group(String matter) {
        return new BlockSoundGroup(1.0F, 1.0F, block(matter, "break"), block(matter, "step"), block(matter, "place"), block(matter, "hit"), block(matter, "fall"));
    }

    private static SoundEvent block(String matter, String what) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id("block.bed_" + matter + "." + what), SoundEvent.of(Dreamrift.id("block.bed_" + matter + "." + what)));
    }

    /** One for each of the five rooms. */
    private static SoundEvent[] each(String name) {
        com.windykindy49.dreamrift.bed.room.Theme[] all = com.windykindy49.dreamrift.bed.room.Theme.values();
        SoundEvent[] out = new SoundEvent[all.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = add(name + all[i].id);
        }
        return out;
    }

    private static SoundEvent add(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id("bed." + name), SoundEvent.of(Dreamrift.id("bed." + name)));
    }

    static void init() {
    }
}
