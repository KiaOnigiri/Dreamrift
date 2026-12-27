package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/** The voices of the deep. */
public final class DeepSounds {
    public static final SoundEvent RISE = add("deep.rise");
    public static final SoundEvent GIFT = add("deep.gift");
    public static final SoundEvent PICK = add("deep.pick");
    public static final SoundEvent GRASS = add("deep.grass");
    public static final SoundEvent CLAM_OPEN = add("deep.clam_open");
    public static final SoundEvent CLAM_SHUT = add("deep.clam_shut");
    public static final SoundEvent PEARL = add("deep.pearl");
    public static final SoundEvent FILM = add("deep.film");
    public static final SoundEvent BUOY = add("deep.buoy");
    public static final SoundEvent TRAY = add("deep.tray");
    public static final SoundEvent DEVELOP = add("deep.develop");
    public static final SoundEvent SHUTTER = add("deep.shutter");
    public static final SoundEvent SHELL = add("deep.shell");
    public static final SoundEvent UMBRELLA = add("deep.umbrella");
    public static final SoundEvent TOY = add("deep.toy");
    public static final SoundEvent DOME_UP = add("deep.dome_up");
    public static final SoundEvent DOME_DOWN = add("deep.dome_down");
    public static final SoundEvent PASSAGE = add("deep.passage");
    public static final SoundEvent BELL_CLANG = add("entity.deep_bell.clang");
    public static final SoundEvent BELL_CREAK = add("entity.deep_bell.creak");
    public static final SoundEvent BELL_MOVE = add("entity.deep_bell.move");
    public static final SoundEvent BELL_LEVER = add("entity.deep_bell.lever");
    public static final SoundEvent BELL_LAMP = add("entity.deep_bell.lamp");
    public static final SoundEvent BELL_ARM = add("entity.deep_bell.arm");
    public static final SoundEvent CHAIN_RUN = add("deep.chain_run");
    public static final SoundEvent CHAIN_FAR = add("deep.chain_far");
    public static final SoundEvent FERRY_HUM = add("entity.deep_ferrywoman.hum");
    public static final SoundEvent FERRY_TALK = add("entity.deep_ferrywoman.talk");
    public static final SoundEvent FERRY_CROSS = add("entity.deep_ferrywoman.cross");
    public static final SoundEvent FERRY_WORK = add("entity.deep_ferrywoman.work");
    public static final SoundEvent NEEDLES = add("deep.needles");
    public static final SoundEvent JELLY_AMBIENT = add("entity.deep_lamp_jelly.ambient");
    public static final SoundEvent JELLY_STING = add("entity.deep_lamp_jelly.sting");
    public static final SoundEvent LETTERS_RUSTLE = add("entity.deep_letters.rustle");
    public static final SoundEvent LETTERS_BITE = add("entity.deep_letters.bite");
    public static final SoundEvent LETTERS_WORD = add("entity.deep_letters.word");
    public static final SoundEvent LETTERS_CAUGHT = add("entity.deep_letters.caught");
    public static final SoundEvent DIVER_BREATH = add("entity.deep_diver.breath");
    public static final SoundEvent DIVER_STEP = add("entity.deep_diver.step");
    public static final SoundEvent DIVER_NAMED = add("entity.deep_diver.named");
    public static final SoundEvent DIVER_HURT = add("entity.deep_diver.hurt");
    public static final SoundEvent TAILOR_SNIP = add("entity.deep_tailor_fish.snip");
    public static final SoundEvent TAILOR_SWIM = add("entity.deep_tailor_fish.swim");
    public static final SoundEvent TAILOR_HURT = add("entity.deep_tailor_fish.hurt");
    public static final SoundEvent WHALE_SIGH = add("entity.deep_whale.sigh");
    public static final SoundEvent WHALE_SONG = add("entity.deep_whale.song");
    public static final SoundEvent WHALE_PLANT = add("entity.deep_whale.plant");
    public static final SoundEvent MEMORY_FADE = add("deep.memory_fade");
    public static final SoundEvent MEMORY_BACK = add("deep.memory_back");
    public static final SoundEvent MEMORY_GONE = add("deep.memory_gone");
    public static final SoundEvent STREAM_FALL = add("deep.stream_fall");
    public static final SoundEvent WAY = add("deep.way");
    public static final SoundEvent HULL_GROAN = add("deep.hull_groan");
    public static final SoundEvent BREATH = add("deep.breath");
    public static final SoundEvent VEIL = add("deep.veil");
    public static final SoundEvent FLAPS = add("deep.flaps");
    public static final SoundEvent BUNDLE = add("deep.bundle");
    public static final SoundEvent TICK = add("deep.tick");
    public static final SoundEvent NET_SWING = add("deep.net_swing");
    public static final SoundEvent NET_CATCH = add("deep.net_catch");

    public static final SoundEvent FIND_BELL = add("block.deep_ship_bell.ring");
    public static final SoundEvent FIND_CLOCK = add("block.deep_tall_clock.chime");
    public static final SoundEvent FIND_WHEEL = add("block.deep_ship_wheel.turn");
    public static final SoundEvent PIANO = add("block.deep_piano.note"), PIANO_STRINGS = add("block.deep_piano.strings");

    // ---- hands
    public static final SoundEvent STROKE = add("deep.stroke");
    public static final SoundEvent UNDER = add("deep.under"), OUT = add("deep.out");
    public static final SoundEvent SCRATCH = add("deep.scratch");
    public static final SoundEvent LETTER = add("deep.letter");
    public static final SoundEvent RAP = add("deep.rap");
    public static final SoundEvent CUPS = add("deep.cups");
    public static final SoundEvent SUIT = add("item.deep_suit.on");
    public static final SoundEvent HATCH_OPEN = add("block.deep_hatch.open"), HATCH_SHUT = add("block.deep_hatch.shut");

    // ---- the ends of those who live there
    public static final SoundEvent JELLY_HURT = add("entity.deep_lamp_jelly.hurt"), JELLY_DEATH = add("entity.deep_lamp_jelly.death");
    public static final SoundEvent LETTERS_HURT = add("entity.deep_letters.hurt");
    public static final SoundEvent DIVER_DEATH = add("entity.deep_diver.death");
    public static final SoundEvent TAILOR_DEATH = add("entity.deep_tailor_fish.death");

    // ---- the places: their air, what is heard far off in them, their music
    public static final SoundEvent AIR_PIER = add("ambient.deep.pier"), AIR_TWILIGHT = add("ambient.deep.twilight"), AIR_STREET = add("ambient.deep.street"), AIR_GRAVES = add("ambient.deep.graves");
    public static final SoundEvent AIR_BELL = add("ambient.deep.bell"), AIR_ROOM = add("ambient.deep.room");
    public static final SoundEvent FAR_PIER = add("ambient.deep.pier.far"), FAR_TWILIGHT = add("ambient.deep.twilight.far"), FAR_STREET = add("ambient.deep.street.far"), FAR_GRAVES = add("ambient.deep.graves.far");
    public static final SoundEvent MUSIC_PIER = add("music.deep.pier"), MUSIC_TWILIGHT = add("music.deep.twilight"), MUSIC_STREET = add("music.deep.street"), MUSIC_GRAVES = add("music.deep.graves");

    // ---- the Forest of Anchors
    public static final SoundEvent AIR_ANCHORS = add("ambient.deep.anchors"), FAR_ANCHORS = add("ambient.deep.anchors.far"), MUSIC_ANCHORS = add("music.deep.anchors");
    /** What one hears in a dream one touches, in the order of their kinds; the last is the ferrywoman's. */
    public static final SoundEvent[] DREAMS = {add("block.deep_dream.house"), add("block.deep_dream.tree"), add("block.deep_dream.boat"), add("block.deep_dream.bed"), add("block.deep_dream.lighthouse"), add("block.deep_dream.cat"),
        add("block.deep_dream.train"), add("block.deep_dream.mountain"), add("block.deep_dream.hers")};
    public static final SoundEvent LEDGER = add("block.deep_ledger.open");
    public static final SoundEvent TETHER_TAKE = add("deep.tether"), TETHER_TIE = add("deep.tether_tie");
    public static final SoundEvent ANCHORMAN_AMBIENT = add("entity.deep_anchorman.ambient"), ANCHORMAN_STEP = add("entity.deep_anchorman.step"), ANCHORMAN_AIM = add("entity.deep_anchorman.aim"), ANCHORMAN_PINCH = add("entity.deep_anchorman.pinch"),
        ANCHORMAN_HEAVE = add("entity.deep_anchorman.heave"), ANCHORMAN_SHELL = add("entity.deep_anchorman.shell"), ANCHORMAN_HURT = add("entity.deep_anchorman.hurt"), ANCHORMAN_DEATH = add("entity.deep_anchorman.death"),
        ANCHOR_FALL = add("entity.deep_anchorman.anchor");
    public static final SoundEvent HOOK_THROW = add("entity.deep_hook.throw"), HOOK_CATCH = add("entity.deep_hook.catch"), HOOK_CLANG = add("entity.deep_hook.clang"), HOOK_WIND = add("entity.deep_hook.wind"),
        HARPOON_SHOT = add("entity.deep_harpoon.shot"), HARPOON_THROW = add("entity.deep_harpoon.throw"), HARPOON_HIT = add("entity.deep_harpoon.hit"), HARPOON_WALL = add("entity.deep_harpoon.wall"), HARPOON_BACK = add("entity.deep_harpoon.back"),
        BELL_SONAR = add("entity.deep_bell.sonar"), LINK_HIT = add("entity.deep_hook.link"), LINK_SNAP = add("entity.deep_hook.snap");
    public static final SoundEvent FERRY_DOZE = add("entity.deep_ferrywoman.doze");
    // ---- the Silence: the telephone and one's own heart are all there is to hear in it; what else sounds, sounds for whoever is in the dry or has taken it home
    public static final SoundEvent HEART = add("deep.heart"), SILENCE_FILL = add("item.deep_silence_bottle.fill"), SILENCE_BREAK = add("item.deep_silence_bottle.break"), SOUNDER = add("item.deep_sounder.call");
    public static final SoundEvent GOLDFISH = add("entity.deep_goldfish.talk"), BOWL_PUT = add("entity.deep_goldfish.put"), BOWL_TAKE = add("entity.deep_goldfish.take");
    public static final SoundEvent ANGLER_SNAP = add("entity.deep_angler.snap"), ANGLER_HURT = add("entity.deep_angler.hurt"), ANGLER_DEATH = add("entity.deep_angler.death");
    public static final SoundEvent PHONE_VOICE = add("block.deep_phone.voice"), PHONE_DOWN = add("block.deep_phone.down");

    // ---- the sea under the sea
    public static final SoundEvent AIR_WHITE = add("ambient.deep.white"), FAR_WHITE = add("ambient.deep.white.far"), MUSIC_WHITE = add("music.deep.white");
    public static final SoundEvent MAILBOX = add("block.deep_mailbox.open"), STATUE_STEP = add("entity.deep_statue.step"), STATUE_NO = add("entity.deep_statue.no"), STATUE_TAKES = add("entity.deep_statue.takes"), STATUE_WAKES = add("entity.deep_statue.wakes");
    public static final SoundEvent TRAIN_BREATH = add("entity.deep_train.breath"), TRAIN_DOOR = add("entity.deep_train.door"), TRAIN_GOES = add("entity.deep_train.goes");
    // ---- the one who sleeps, and the one who does not
    public static final SoundEvent AIR_BED = add("ambient.deep.bed"), FAR_BED = add("ambient.deep.bed.far"), MUSIC_BED = add("music.deep.bed");
    public static final SoundEvent SLEEPER_IN = add("entity.deep_sleeper.in"), SLEEPER_OUT = add("entity.deep_sleeper.out"), SLEEPER_SIGH = add("entity.deep_sleeper.sigh"), SLEEPER_TURNS = add("entity.deep_sleeper.turns"),
        SLEEPER_MUTTER = add("entity.deep_sleeper.mutter");
    public static final SoundEvent LID_LIFT = add("entity.deep_lid.lift"), LID_OPEN = add("entity.deep_lid.open"), TEAR = add("entity.deep_tear.drink");
    public static final SoundEvent INSOMNIA_AMBIENT = add("entity.deep_insomnia.ambient"), INSOMNIA_WING = add("entity.deep_insomnia.wing"), INSOMNIA_HURT = add("entity.deep_insomnia.hurt"), INSOMNIA_SHUT = add("entity.deep_insomnia.shut"),
        INSOMNIA_STARTLED = add("entity.deep_insomnia.startled"), INSOMNIA_GUST = add("entity.deep_insomnia.gust"), INSOMNIA_DUST = add("entity.deep_insomnia.dust"), INSOMNIA_GAZE = add("entity.deep_insomnia.gaze"),
        INSOMNIA_FLASH = add("entity.deep_insomnia.flash"), INSOMNIA_SLEEPS = add("entity.deep_insomnia.sleeps"), INSOMNIA_FOLDS = add("entity.deep_insomnia.folds"), THOUGHT = add("entity.deep_thought.mutter");
    public static final SoundEvent LULLABY_BELL = add("block.deep_lullaby_bell.ring"), LULLABY_RIGHT = add("block.deep_lullaby_bell.right"), LULLABY_WRONG = add("block.deep_lullaby_bell.wrong"), LULLABY_WHOLE = add("block.deep_lullaby_bell.whole");
    public static final SoundEvent FIGHT_LID = add("music.deep.insomnia.lid"), FIGHT_LASHES = add("music.deep.insomnia.lashes"), FIGHT_WITHIN = add("music.deep.insomnia.within");
    public static final SoundEvent WARM_WIND = add("deep.warm_wind"), TIN_SPEAK = add("item.deep_tin.speak"), TIN_ANSWER = add("item.deep_tin.answer"), THING_NAMED = add("deep.thing_named");
    /** What a thing with a name does is heard: a bolt that holds, a shield that gives back, a breastplate that does not let one go, a leap in the air. */
    public static final SoundEvent NAMED_HOLDS = add("deep.named_holds"), NAMED_SHOVES = add("deep.named_shoves"), NAMED_SAVES = add("deep.named_saves"), NAMED_LEAPS = add("deep.named_leaps");

    // ---- what things say that remember
    public static final SoundEvent THING_WAKES = add("deep.thing_wakes"), THING_REMEMBERS = add("deep.thing_remembers"), THING_SLEEPS = add("deep.thing_sleeps"), THING_READY = add("deep.thing_ready"), THING_LOST = add("deep.thing_lost"), THING_WASHED = add("deep.thing_washed"), WHISPER = add("deep.whisper"), ARROW_BACK = add("deep.arrow_back"),
        WINGBEAT = add("deep.wingbeat");

    // ---- what the ground and the things down there sound of
    public static final BlockSoundGroup SILT = group("silt"), SOD = group("sod"), SHELLS = group("shell"), LINKS = group("links"), CHINA = group("china"), PAPER = group("paper"), VELVET = group("velvet");
    /** The skin of the water. */
    public static final BlockSoundGroup SKIN = new BlockSoundGroup(0.7F, 1.0F, FILM, FILM, FILM, FILM, FILM);

    private DeepSounds() {
    }

    private static BlockSoundGroup group(String matter) {
        String at = "block.deep_" + matter + ".";
        return new BlockSoundGroup(1.0F, 1.0F, add(at + "break"), add(at + "step"), add(at + "place"), add(at + "hit"), add(at + "fall"));
    }

    private static SoundEvent add(String name) {
        Identifier id = Dreamrift.id(name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    static void init() {
    }
}
