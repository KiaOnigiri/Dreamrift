package com.windykindy49.dreamrift.registry;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

public final class ModSounds {
    public static final SoundEvent MOTH_FLUTTER = add("entity.dream_moth.flutter");
    public static final SoundEvent MOTH_HURT = add("entity.dream_moth.hurt");
    public static final SoundEvent DROWSER_AMBIENT = add("entity.drowser.ambient");
    public static final SoundEvent DROWSER_HURT = add("entity.drowser.hurt");
    public static final SoundEvent DROWSER_SAND = add("entity.drowser.sand");
    public static final SoundEvent SLEEPLESS_AMBIENT = add("entity.sleepless.ambient");
    public static final SoundEvent SLEEPLESS_HURT = add("entity.sleepless.hurt");
    public static final SoundEvent SLEEPLESS_DEATH = add("entity.sleepless.death");
    public static final SoundEvent SLEEPLESS_WAKE = add("entity.sleepless.wake");
    public static final SoundEvent FALL_ASLEEP = add("dream.fall_asleep");
    public static final SoundEvent WAKE_UP = add("dream.wake_up");
    public static final SoundEvent WAKE_SHOCK = add("dream.wake_shock");
    public static final SoundEvent DREAM_COLLECT = add("dream.collect");
    public static final SoundEvent VIAL_FILL = add("item.dream_vial.fill");
    public static final SoundEvent VIAL_POUR = add("item.dream_vial.pour");
    public static final SoundEvent SAND_THROW = add("item.sleepy_sand.throw");
    public static final SoundEvent SAND_BURST = add("item.sleepy_sand.burst");
    public static final SoundEvent BELL_RING = add("item.hand_bell.ring");
    public static final SoundEvent NET_SWING = add("item.moth_net.swing");
    public static final SoundEvent NET_CATCH = add("item.moth_net.catch");
    public static final SoundEvent PAGE_TURN = add("item.sonnik.page");
    public static final SoundEvent HEADBOARD_HUM = add("block.headboard.hum");
    public static final SoundEvent ALARM_RING = add("block.alarm_clock.ring");
    public static final SoundEvent HOURGLASS_TURN = add("block.sleep_hourglass.turn");
    public static final SoundEvent LULLABY = add("music.lullaby");
    public static final SoundEvent LULLABY_BROKEN = add("music.lullaby_broken");
    public static final SoundEvent DREAM_AMBIENT = add("ambient.dream");
    public static final SoundEvent EDGE_HUM = add("ambient.edge");
    public static final SoundEvent WHEEL_SPIN = add("block.spinning_wheel.spin");
    public static final SoundEvent STILL_BUBBLE = add("block.dream_still.bubble");
    public static final SoundEvent STATION_DONE = add("block.station.done");
    public static final SoundEvent BASIN_FILL = add("block.moon_basin.fill");
    public static final SoundEvent MUSIC_BOX = add("block.music_box.play");
    public static final SoundEvent WIND_CHIMES = add("block.wind_chimes.ring");
    public static final SoundEvent FLUTE = add("item.lullaby_flute.play");
    public static final SoundEvent SEED_PLANT = add("item.nightmare_seed.plant");
    public static final SoundEvent NIGHTMARE_AMBIENT = add("entity.nightmare.ambient");
    public static final SoundEvent NIGHTMARE_HURT = add("entity.nightmare.hurt");
    public static final SoundEvent NIGHTMARE_DEATH = add("entity.nightmare.death");
    public static final SoundEvent NIGHTMARE_STRIKE = add("entity.nightmare.strike");
    public static final SoundEvent NIGHTMARE_LUNGE = add("entity.nightmare.lunge");
    public static final SoundEvent NIGHTMARE_FADE = add("entity.nightmare.fade");
    public static final SoundEvent NIGHTMARE_SOLVED = add("dream.nightmare_solved");
    public static final SoundEvent CLOCK_STRIKE = add("dream.clock_strike");
    public static final SoundEvent NIGHTMARE_LOOP = add("ambient.nightmare");
    public static final SoundEvent SHADE_AMBIENT = add("entity.shade.ambient");
    public static final SoundEvent SHADE_HURT = add("entity.shade.hurt");
    public static final SoundEvent SHADE_DEATH = add("entity.shade.death");

    public static final SoundEvent SEAL_OPEN = add("block.crypt_seal.open");
    public static final SoundEvent LIGHT_DIES = add("block.light.dies");
    public static final SoundEvent TERROR_SUMMON = add("entity.night_terror.summon");
    public static final SoundEvent TERROR_AMBIENT = add("entity.night_terror.ambient");
    public static final SoundEvent TERROR_HURT = add("entity.night_terror.hurt");
    public static final SoundEvent TERROR_DEATH = add("entity.night_terror.death");
    public static final SoundEvent TERROR_LULL = add("entity.night_terror.lull");
    public static final SoundEvent TERROR_VEIL = add("entity.night_terror.veil");
    public static final SoundEvent GUARD_ALERT = add("entity.crypt_guard.alert");
    public static final SoundEvent SANDMAN_AMBIENT = add("entity.sandman.ambient");
    public static final SoundEvent SANDMAN_LEAVE = add("entity.sandman.leave");

    public static final SoundEvent EDGE_TEAR = add("dream.edge_tear");
    public static final SoundEvent RIFT_PASS = add("dream.rift_pass");
    public static final SoundEvent RIFT_HUM = add("ambient.rift");
    public static final SoundEvent RIFT_RAGGED = add("ambient.rift_ragged");
    public static final SoundEvent FIREFLY_CHIME = add("entity.dream_firefly.ambient");
    public static final SoundEvent PASSERBY_MELT = add("entity.passerby.melt");
    public static final SoundEvent WANDERER_AMBIENT = add("entity.wandering_nightmare.ambient");
    public static final SoundEvent WANDERER_HURT = add("entity.wandering_nightmare.hurt");
    public static final SoundEvent WANDERER_DEATH = add("entity.wandering_nightmare.death");
    public static final SoundEvent WANDERER_BITE = add("entity.wandering_nightmare.bite");
    public static final SoundEvent WHALE_SONG = add("entity.sky_whale.song");
    public static final SoundEvent LOST_DREAM_AMBIENT = add("entity.lost_dream.ambient");
    public static final SoundEvent LOST_DREAM_FOLLOW = add("entity.lost_dream.follow");
    public static final SoundEvent LOST_DREAM_HOME = add("entity.lost_dream.home");
    public static final SoundEvent ORDER_DONE = add("dream.order_done");
    public static final SoundEvent STRANGER_NEAR = add("dream.stranger");
    public static final SoundEvent SHARD_RING = add("ambient.memory_shard");
    public static final SoundEvent SHARD_TAKE = add("dream.shard_take");
    public static final SoundEvent THREAD_TIE = add("dream.thread_tie");
    public static final SoundEvent WATCHED = add("dream.watched");
    public static final SoundEvent CATCHER_TREMBLE = add("block.dream_catcher.tremble");
    public static final SoundEvent RAG_JINGLE = add("entity.rag_guardian.jingle");
    public static final SoundEvent MAIL_DROP = add("block.dream_mail.drop");
    public static final SoundEvent PLANE_AMBIENT = add("ambient.plane");
    public static final SoundEvent PLANE_BELLS = add("music.plane_bells");

    public static final SoundEvent WORKBENCH_TAP = add("block.dreamer_workbench.work");
    public static final SoundEvent CHALK_DRAW = add("item.dreamer_chalk.draw");
    public static final SoundEvent MONOCLE_LOOK = add("item.interpreter_monocle.look");
    public static final SoundEvent LANTERN_REVEAL = add("item.moon_lantern.reveal");
    public static final SoundEvent SPOOL_WEAVE = add("item.moon_spool.weave");
    public static final SoundEvent ROD_CAST = add("item.dreamer_rod.cast");
    public static final SoundEvent ROD_BITE = add("item.dreamer_rod.bite");
    public static final SoundEvent ROD_CATCH = add("item.dreamer_rod.catch");
    public static final SoundEvent CACHE_OPEN = add("block.plane_cache.open");
    public static final SoundEvent WAYPOST_SET = add("block.waypost.set");
    public static final SoundEvent RAPIDS_START = add("dream.rapids_start");
    public static final SoundEvent RAPIDS_FINISH = add("dream.rapids_finish");
    public static final SoundEvent TWIN_OPEN = add("block.twin_chest.open");
    public static final SoundEvent FASTENER_SET = add("item.memory_fastener.set");
    public static final SoundEvent GLOBE_CAPTURE = add("item.dream_globe.capture");

    public static final SoundEvent FORGE_NOTCH = add("block.oniric_forge.notch");
    public static final SoundEvent FORGE_DONE = add("block.oniric_forge.done");
    public static final SoundEvent FORGE_REMOVE = add("block.oniric_forge.remove");
    public static final SoundEvent FORGE_FEAR = add("forge.fear");
    public static final SoundEvent FORGE_LODE = add("forge.moon_lode");
    public static final SoundEvent FORGE_SAVED = add("forge.sleep_not_death");
    public static final SoundEvent FORGE_DASH = add("forge.waking_dash");
    public static final SoundEvent FORGE_AIR_STEP = add("forge.air_step");

    public static final SoundEvent LIGHTHOUSE_LIGHT = add("block.lighthouse.light");
    public static final SoundEvent SHELF_WHISPER = add("block.whispering_shelf.whisper");
    public static final SoundEvent HEAP_RUMMAGE = add("block.lost_heap.rummage");
    public static final SoundEvent MIRROR_LOOK = add("block.mirror_water.look");
    public static final SoundEvent STAR_FALL = add("plane.star_fall");
    public static final SoundEvent FAIR_RISE = add("plane.fair_rise");
    public static final SoundEvent GARDEN_PICK = add("entity.sky_whale.garden");
    public static final SoundEvent NIGHT_TURN = add("plane.night_turn");

    public static final SoundEvent RUIN_ENTER = add("plane.ruin_enter");
    public static final SoundEvent RIDDLE_STEP = add("plane.riddle_step");
    public static final SoundEvent RIDDLE_WRONG = add("plane.riddle_wrong");
    public static final SoundEvent RIDDLE_SOLVED = add("plane.riddle_solved");
    public static final SoundEvent GARDEN_GROW = add("dream.garden_grow");

    public static final SoundEvent MAZE_ENTER = add("plane.maze_enter");
    public static final SoundEvent MAZE_WHISPER = add("plane.maze_whisper");
    public static final SoundEvent MAZE_STIR = add("plane.maze_stir");
    public static final SoundEvent MAZE_SHIFT = add("plane.maze_shift");
    public static final SoundEvent MAZE_HEART = add("plane.maze_heart");
    public static final SoundEvent PAGE_FOUND = add("dream.page_found");
    public static final SoundEvent STORY_WHOLE = add("dream.story_whole");
    public static final SoundEvent VEIL_TURN = add("plane.veil_turn");
    public static final SoundEvent FIRST_BRIDGE = add("plane.first_bridge");
    public static final SoundEvent DREAMER_SPEAK = add("entity.first_dreamer.speak");
    public static final SoundEvent FIRST_GIFT = add("entity.first_dreamer.gift");

    public static final SoundEvent STAR_EARNED = add("dream.star_earned");
    public static final SoundEvent STAR_LIT = add("dream.star_lit");

    public static final SoundEvent UNINVITED_REACH = add("entity.uninvited.reach");
    public static final SoundEvent UNINVITED_FLEE = add("entity.uninvited.flee");
    public static final SoundEvent UNINVITED_SPEAK = add("entity.uninvited.speak");
    public static final SoundEvent FIGURE_TOUCH = add("entity.figure.touch");
    public static final SoundEvent BOTTLE_WRITE = add("item.letter_bottle.write");
    public static final SoundEvent BOTTLE_CAST = add("item.letter_bottle.cast");
    public static final SoundEvent BOTTLE_OPEN = add("item.letter_bottle.open");
    public static final SoundEvent INNER_ENTER = add("dream.inner_enter");
    public static final SoundEvent INNER_LEAVE = add("dream.inner_leave");
    public static final SoundEvent DOUBLE_RUNS = add("entity.double.runs");
    public static final SoundEvent DOUBLE_WON = add("entity.double.won");
    public static final SoundEvent DOUBLE_LOST = add("entity.double.lost");
    public static final SoundEvent OFFERING_TAKEN = add("block.offering_bowl.taken");
    public static final SoundEvent LOOM_WORK = add("block.dream_loom.work");
    public static final SoundEvent LOOM_SET = add("block.dream_loom.set");
    public static final SoundEvent ISLE_WOVEN = add("item.woven_island.woven");
    public static final SoundEvent SNARE_SNAPS = add("block.dream_snare.snaps");
    public static final SoundEvent LOOP_TURNS = add("block.dream_loop.turns");
    public static final SoundEvent FLOOR_GIVES = add("block.false_floor.gives");
    public static final SoundEvent GUARDIAN_WAKES = add("entity.woven_guardian.wakes");
    public static final SoundEvent GUARDIAN_STRIKES = add("entity.woven_guardian.strikes");
    public static final SoundEvent GUARDIAN_HURT = add("entity.woven_guardian.hurt");
    public static final SoundEvent GUARDIAN_FALLS = add("entity.woven_guardian.falls");
    public static final SoundEvent ANCHOR_SET = add("block.dream_anchor.set");
    public static final SoundEvent ANCHOR_PULL = add("block.dream_anchor.pull");
    public static final SoundEvent WEAVER = add("dream.weaver");
    public static final SoundEvent SOURCE_VEIL = add("dream.source.veil");
    public static final SoundEvent SOURCE_DEEPER = add("dream.source.deeper");
    public static final SoundEvent SEED_RULE = add("item.nightmare_seed.rule");
    public static final SoundEvent MAW_OPENS = add("block.offering_bowl.maw_opens");
    public static final SoundEvent NEST_CRUMBLES = add("block.nest.crumbles");
    public static final SoundEvent SEAM_TEARS = add("block.belly_seam.tears");
    public static final SoundEvent EATER_SLEEPS = add("entity.dream_eater.sleeps");
    public static final SoundEvent EATER_AMBIENT = add("entity.dream_eater.ambient");
    public static final SoundEvent EATER_ROARS = add("entity.dream_eater.roars");
    public static final SoundEvent EATER_BITES = add("entity.dream_eater.bites");
    public static final SoundEvent EATER_SIPS = add("entity.dream_eater.sips");
    public static final SoundEvent EATER_INHALES = add("entity.dream_eater.inhales");
    public static final SoundEvent EATER_SWALLOWS = add("entity.dream_eater.swallows");
    public static final SoundEvent EATER_BURSTS = add("entity.dream_eater.bursts");
    public static final SoundEvent EATER_STUNNED = add("entity.dream_eater.stunned");
    public static final SoundEvent EATER_HURT = add("entity.dream_eater.hurt");
    public static final SoundEvent EATER_DIES = add("entity.dream_eater.dies");
    public static final SoundEvent MANTLE_CATCHES = add("item.weaver_mantle.catches");
    public static final SoundEvent GREAT_ROAR = add("entity.great_nightmare.roar");
    public static final SoundEvent INVASION_BEGINS = add("plane.invasion_begins");
    public static final SoundEvent INVASION_ENDS = add("plane.invasion_ends");
    public static final SoundEvent COMPANION_FED = add("entity.companion.fed");
    public static final SoundEvent COMPANION_BOUND = add("entity.companion.bound");
    public static final SoundEvent COMPANION_SCATTER = add("entity.companion.scatter");
    public static final SoundEvent COLLAR_ON = add("entity.companion.collar");
    public static final SoundEvent NIGHTMARELING_CHITTER = add("entity.companion.nightmareling");
    public static final SoundEvent CALF_CATCH = add("entity.companion.calf_catch");

    private ModSounds() {
    }

    private static SoundEvent add(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    public static void init() {
    }
}
