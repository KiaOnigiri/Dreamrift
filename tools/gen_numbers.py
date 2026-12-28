"""The numbers of the mod that a server may set for itself (config/dreamrift-numbers.json): this lists which constants of the sources those are,
takes `final` off their declarations (so that the code reads them where it used to have them compiled in), and writes core/NumbersTable.java,
which hands each to core/Numbers with the words the source says about it. Run it again after adding a line here.
    python3 tools/gen_numbers.py"""
import os, re, sys
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift')
# group, file (under the mod's package), the constants
TABLE = [
    ('sleep', 'core/SleepManager.java', 'FALLING_ASLEEP LOCK FULL_SLEEP MAX_SLEEP AGREEMENT FLIGHT_TICKS'),
    ('sleep', 'core/Slumber.java', 'MOB_SLEEP'),
    ('sleep', 'core/Gifts.java', 'RESTED_DREAMS'),
    ('sleep', 'core/SleepWalk.java', 'BODY_SPEED MOB_SPEED'),
    ('sleep', 'core/DayDiary.java', 'PER_DREAM'),
    ('sleep', 'core/Inner.java', 'ONE_IN'),
    ('wonders', 'core/Wonders.java', 'SMALL_MOST GREAT_CHANCE FIRST_GIFT'),
    ('night', 'core/TimeRules.java', 'SLEEPLESS_EVERY SLEEPLESS_MOST'),
    ('night', 'core/NightSpawns.java', 'EVERY MOTHS_NEAR DROWSERS_NEAR'),
    ('nail', 'core/BorrowedNight.java', 'SCOOP SCOOPS_A_NIGHT BAD_HOLDS MIDNIGHT_HOLDS PIN_HOLDS EATER_HOLDS DOUBLE_HOLDS THIRTEENTH_HOLDS SLEEPLESS_HOLDS BAD_NOTCH MIDNIGHT_NOTCH PIN_NOTCH EATER_NOTCH DOUBLE_NOTCH THIRTEENTH_NOTCH SLEEPLESS_NOTCH PIN_REACH PIN_WEAK DECOY_AGAIN FROM_AFAR FROM_THE_MOON FIRST_COME COME_EVERY COME_MOST WATCH WRIST OWED STILL'),
    ('guard', 'guard/Muster.java', 'MOST_HERE AT_FIRST FOR_EACH MOST_OF_ONE HERE NEAR'),
    ('night', 'entity/SleeplessEntity.java', 'WAKE_RADIUS'),
    ('seepage', 'core/Seepage.java', 'LIGHT MARKED STRONG MAX_STAINS REACH'),
    ('garden', 'core/Garden.java', 'TUFTS'),
    ('companions', 'core/Companions.java', 'FEEDS FERRY_REST MOB_FEAR'),
    ('invasion', 'core/Invasion.java', 'AT OWN RESPITE HEALTH DREAMS TROPHIES ESSENCE_ONE_IN CALLS_EVERY PACK FADES_AFTER'),
    ('terror', 'core/TerrorFight.java', 'WOUND STUN'),
    ('loom', 'core/Loom.java', 'SNARE_HOLDS LOOP_WAITS'),
    ('loom', 'block/LoomBlocks.java', 'GIVES_AFTER SHUTS_AFTER'),
    ('loom', 'entity/WovenGuardianEntity.java', 'REACH STRIKES_AT STRIKES_EVERY BLOW'),
    ('trials', 'core/Trials.java', 'SANDMAN_SET SANDMAN_DREAMS'),
    ('guests', 'core/PlayerDreams.java', 'THREAD_HOLDS LINGER'),
    ('guests', 'core/Gaze.java', 'LOOK REST REST_MIRROR'),
    ('guests', 'core/Visits.java', 'REFRESH_DAYS'),
    ('guests', 'core/Figures.java', 'PLAYER_REMEMBERS MOB_REMEMBERS REWARD'),
    ('guests', 'core/Outlines.java', 'SEEN_AFTER SIGHT'),
    ('uninvited', 'core/Uninvited.java', 'FIRST_AFTER EVERY_MIN EVERY_SPAN COMES_AFTER COMES_SPAN CAMP_MIN CAMP_MAX CAUGHT_AWAY WOKEN_AWAY SEED_AWAY BUNDLE_DREAMS CAUGHT_DREAMS CAUGHT_SPAN SHARD_ONE_IN'),
    ('uninvited', 'entity/UninvitedEntity.java', 'REACH_TICKS LINGER_TICKS FLEE_TICKS NERVE WALK RUN'),
    ('stars', 'core/Stars.java', 'ORE_REACH'),
    ('first_dreamer', 'core/FirstDreamer.java', 'EVERY_RUIN SCRAP_IN_TEN'),
    ('first_dreamer', 'block/FirstBlocks.java', 'DREAMS'),
    ('vial', 'item/DreamVialItem.java', 'CAPACITY DEEP POUR'),
    ('tools', 'item/PlaneTools.java', 'LONGEST REACH'),
    ('tools', 'item/SimpleItems.java', 'LIE_DOWN REACH LASTS'),
    ('tools', 'item/SleepItems.java', 'PLAY RANGE'),
    ('tools', 'item/LetterBottleItem.java', 'REACH'),
    ('tools', 'block/AlarmClockBlock.java', 'RANGE STRANGER'),
    ('tools', 'block/MoonBasinBlock.java', 'PERIOD'),
    ('tools', 'block/PlaneThings.java', 'LASTS'),
    ('tools', 'entity/DreamBobberEntity.java', 'BITE'),
    ('tools', 'entity/ChalkMarkEntity.java', 'LASTS'),
    ('tools', 'entity/SleepySandEntity.java', 'RADIUS'),
    ('tools', 'entity/RaftEntity.java', 'CARRIED'),
    ('forge', 'forge/Forge.java', 'MOST SLEEPS KILLS MINED BLOCKED CAUGHT'),
    ('forge', 'forge/ForgeEffects.java', 'DASH AIR_STEP_REST FEAR_REST FEAR_LASTS LULL_REST SAND_REST'),
    ('forge', 'forge/MoonNotchRecipe.java', 'DREAMS'),
    ('forge', 'station/StationBlockEntity.java', 'ESSENCE_DREAMS'),
    ('plane', 'plane/Plane.java', 'BREACH_DREAMS BREACH_TICKS BREACH_REACH RIFT_REACH RIFTS_NEAR'),
    ('plane', 'plane/PlaneLife.java', 'FIREFLIES PASSERS FERRY_MIN'),
    ('plane', 'plane/PlanePlaces.java', 'LIGHT_COST BURNS CHARTS POOL_MOST LOST_MOST KEEP_NEAR KEEP_REACH'),
    ('plane', 'plane/Fair.java', 'NEEDS LINGERS'),
    ('plane', 'plane/Echoes.java', 'PLAYERS CREATURES MOST'),
    ('plane', 'plane/Hidden.java', 'REACH SHOWN'),
    ('plane', 'plane/Ruins.java', 'NOTES_MOST'),
    ('plane', 'plane/Source.java', 'STARS VEIL_SEEN'),
    ('plane', 'entity/DreamFireflyEntity.java', 'TRAIL_LASTS'),
    ('plane', 'entity/PasserbyEntity.java', 'MELTS_IN OVER_A_TEAR'),
    ('plane', 'entity/SkyWhaleEntity.java', 'SPEED DOCK GARDEN_FULL'),
    ('wanderers', 'entity/WanderingNightmareEntity.java', 'TRAIL_STEP LEAP_PACE LEAP_ARC'),
    ('bottles', 'plane/Bottles.java', 'KEPT READERS PER_SLEEP ODDS DREAMS_MIN DREAMS_SPAN'),
    ('bottles', 'entity/BottleEntity.java', 'PACE LIVES'),
    ('maze', 'plane/Maze.java', 'PERIOD WARN'),
    ('rapids', 'plane/Rapids.java', 'SILVER_PACE GOLD_PACE'),
    ('doubles', 'plane/Doubles.java', 'PACE SHOWS REACHED DREAMS_MIN DREAMS_MAX LINGERS'),
    ('raid', 'core/WeakRaid.java', 'LESS DAZED'),
    ('eater', 'plane/Nest.java', 'DREAMS ASK'),
    ('eater', 'plane/NestRun.java', 'LIFE LIFE_MORE HIDE BITE_WARNS BITE_R SIPS_EVERY SIP SIP_HEALS SEAMS DIGESTS_AFTER STUN_BURST STUN_SEED SEED_AGAIN BURST_HURTS SHUTS_AFTER LAMP_HURTS LAMP_STUNS MOBILE_STUNS'),
]

# for some: the key by its own name, and what it is, where the source says it of several at once or not at all. 'Class.FIELD': (key or None, words or None)
OWN = {
    'SleepManager.FALLING_ASLEEP': (None, 'How long one lies before one is asleep, in ticks.'),
    'SleepManager.LOCK': (None, 'For so long after falling asleep one cannot wake by will, in ticks.'),
    'SleepManager.FULL_SLEEP': (None, 'A sleep this long, in ticks, is a full sleep: once a day it rests one fully.'),
    'SleepManager.MAX_SLEEP': (None, 'The longest sleep, in ticks: after it one wakes of oneself. In the hotel one sleeps till its own dawn.'),
    'SleepManager.AGREEMENT': (None, 'For how long an asking and an agreement between two players hold, in ticks.'),
    'Slumber.MOB_SLEEP': (None, 'For how long a creature put to sleep from outside sleeps, in ticks.'),
    'SleepWalk.BODY_SPEED': ('sleep.sleepwalk_body_speed', 'How fast a sleepwalking body walks, in blocks a tick.'),
    'SleepWalk.MOB_SPEED': ('sleep.sleepwalk_mob_speed', 'How fast a sleepwalking creature walks, in blocks a tick.'),
    'DayDiary.PER_DREAM': ('sleep.diary_events_per_dream', 'How many events of the day come into one dream, the brightest first.'),
    'Inner.ONE_IN': ('sleep.deeper_rift_one_in', "One creature's dream in so many has a second rift, into a dream within the dream."),
    'Gifts.RESTED_DREAMS': (None, 'Dreams to gather in one sleep to wake rested.'),
    'Wonders.SMALL_MOST': (None, 'How many small wonders one dream has at the most.'),
    'Wonders.GREAT_CHANCE': (None, 'In how many dreams of a hundred something great is to be seen far off.'),
    'Wonders.FIRST_GIFT': (None, 'Dreams one has of a wonder met for the first time.'),
    'TimeRules.SLEEPLESS_EVERY': (None, 'While the dawn is held back a Sleepless comes every so many ticks.'),
    'TimeRules.SLEEPLESS_MOST': (None, 'And no more than so many of them in one held night.'),
    'NightSpawns.EVERY': ('night.looks_every', 'Every so many ticks the night looks whether moths and Drowsers should come.'),
    'NightSpawns.MOTHS_NEAR': (None, 'How many dream moths there may be about one player.'),
    'NightSpawns.DROWSERS_NEAR': (None, 'How many Drowsers there may be about one sleeper.'),
    'BorrowedNight.SCOOP': ('nail.vial_holds', 'How much night a bottle takes off the sky and gives back in the hotel, in ticks.'),
    'BorrowedNight.SCOOPS_A_NIGHT': ('nail.vials_a_night', 'How many bottles can be filled from one night.'),
    'BorrowedNight.BAD_HOLDS': (None, "The longest a bad dream's nail holds the moon, in ticks; 0 and it never does."),
    'BorrowedNight.MIDNIGHT_HOLDS': (None, 'The longest a midnight nail holds the moon, in ticks; 0 and it never does.'),
    'BorrowedNight.EATER_HOLDS': (None, "The longest an Eater's nail holds the moon, in ticks; 0 and it never does."),
    'BorrowedNight.SLEEPLESS_HOLDS': (None, 'The longest a sleepless nail holds the moon, in ticks; 0 and it never does.'),
    'BorrowedNight.BAD_NOTCH': (None, "One pair of hands draws a bad dream's nail out by a notch, of three, in so many ticks."),
    'BorrowedNight.MIDNIGHT_NOTCH': (None, 'One pair of hands draws a midnight nail out by a notch in so many ticks.'),
    'BorrowedNight.EATER_NOTCH': (None, "One pair of hands draws an Eater's nail out by a notch in so many ticks."),
    'BorrowedNight.SLEEPLESS_NOTCH': (None, 'One pair of hands draws a sleepless nail out by a notch in so many ticks.'),
    'BorrowedNight.PIN_HOLDS': (None, 'The longest a giant drawing pin holds the moon, in ticks; 0 and it never does.'),
    'BorrowedNight.DOUBLE_HOLDS': (None, 'The longest a nail with two heads holds it.'),
    'BorrowedNight.THIRTEENTH_HOLDS': (None, 'The longest the thirteenth nail holds it.'),
    'BorrowedNight.COCKEREL_HOLDS': (None, 'The longest the nail of the third cocks holds it.'),
    'BorrowedNight.PIN_NOTCH': (None, 'One pair of hands draws a giant drawing pin out by a notch in so many ticks.'),
    'BorrowedNight.DOUBLE_NOTCH': (None, 'One pair of hands draws a nail with two heads out by a notch in so many ticks.'),
    'BorrowedNight.THIRTEENTH_NOTCH': (None, 'One pair of hands draws the thirteenth nail out by a notch in so many ticks.'),
    'BorrowedNight.COCKEREL_NOTCH': (None, 'One pair of hands draws the nail of the third cocks out by a notch in so many ticks.'),
    'BorrowedNight.CROWS': ('nail.crows', 'How often in a night the nail of the third cocks crows when it is nearly drawn, and frightens off whoever has come for it; with the last of them it is morning.'),
    'BorrowedNight.PIN_REACH': (None, 'As near as this to a giant drawing pin the Sleepless are no larger than toys, in blocks.'),
    'BorrowedNight.PIN_WEAK': (None, 'And pull so many times as long.'),
    'BorrowedNight.DECOY_AGAIN': (None, 'So long, in ticks, till there is a false one again, once the false one of a nail with two heads has come out.'),
    'BorrowedNight.FROM_AFAR': (None, 'Pulling at the thread from afar takes so many times as long, and so does the nail to work itself loose when nobody watches by it.'),
    'BorrowedNight.STILL': ('nail.still', 'As far as this round a nail that holds the moon nothing can be broken or set by anybody, in blocks; 0 and everything can.'),
    'Muster.MOST_HERE': (None, 'So many guards may stand in one place, whoever has set them.'),
    'Muster.AT_FIRST': (None, 'So many guards a player may have in all to begin with.'),
    'Muster.FOR_EACH': (None, 'And so many more for each of the last ones of the story and of the chapters beside the way that player has got the better of, and for ten, thirty and a hundred watches.'),
    'Muster.MOST_OF_ONE': (None, 'But never more than so many.'),
    'Muster.HERE': (None, 'How wide a place is, when the guards of one place are counted, in blocks each way.'),
    'Muster.NEAR': (None, 'A guard dozes unless its owner or a friend of theirs is as near as this, awake or asleep, in blocks.'),
    'BorrowedNight.FROM_THE_MOON': (None, 'And one who found nowhere to stand down here, and pulls at the other end of the thread, so many times as long.'),
    'BorrowedNight.FIRST_COME': (None, 'The first of the Sleepless come for a nail so many ticks after the last blow.'),
    'BorrowedNight.COME_EVERY': (None, 'And more of them every so many ticks.'),
    'BorrowedNight.COME_MOST': (None, 'And never more than so many at a time.'),
    'BorrowedNight.WATCH': (None, 'Somebody who is awake has to be this near a nail, in blocks.'),
    'BorrowedNight.WRIST': (None, 'Or somebody asleep as near as this.'),
    'BorrowedNight.OWED': (None, 'How much of the night that has been held is owed: 1 for all of it, 0 for none.'),
    'SleeplessEntity.WAKE_RADIUS': ('night.sleepless_wake_radius', 'How far about itself a Sleepless wakes sleepers, in blocks.'),
    'Seepage.LIGHT': ('seepage.sleeps_light', 'Sleeps by one headboard before the place about it begins to change.'),
    'Seepage.MARKED': ('seepage.sleeps_marked', 'Sleeps before it is marked by dreams.'),
    'Seepage.STRONG': ('seepage.sleeps_strong', 'Sleeps before the seepage is at its strongest.'),
    'Seepage.MAX_STAINS': (None, 'How many dark stains a headboard can carry.'),
    'Seepage.REACH': (None, 'How far about the headboard the place changes, in blocks.'),
    'Companions.FEEDS': (None, 'How many sleeps running a creature of dreams is fed before it binds itself.'),
    'Companions.FERRY_REST': (None, 'How long a whale calf rests after carrying its owner over, in ticks.'),
    'Companions.MOB_FEAR': (None, 'How near a nightmareling keeps weak foes off, in blocks.'),
    'Invasion.AT': ('invasion.count_at', 'What the count of bad dreams has to come to for a Great Nightmare to be abroad.'),
    'Invasion.OWN': ('invasion.own_weighs', "A dreamer's own nightmare left unsolved weighs as much as so many bad dreams of villagers and pets."),
    'Invasion.HEALTH': (None, 'The life of the Great Nightmare.'),
    'Invasion.DREAMS': (None, 'Dreams every fighter has of a fallen Great Nightmare.'),
    'Invasion.TROPHIES': (None, 'Trophies every fighter has of it.'),
    'Invasion.ESSENCE_ONE_IN': (None, 'One time in so many a fighter has an essence of a rare dream of it.'),
    'Invasion.CALLS_EVERY': (None, 'How often another nightmare comes out of its shadow while it hunts, in ticks.'),
    'Invasion.PACK': (None, 'And how many of them at most.'),
    'TerrorFight.WOUND': (None, "How long a wound of the Night Terror's shadow keeps its body open, in ticks."),
    'TerrorFight.STUN': (None, 'How long its body lies struck down when the shadow falls, in ticks.'),
    'Loom.SNARE_HOLDS': (None, 'For how long a woven snare holds, in ticks.'),
    'Loom.LOOP_WAITS': (None, 'How long a woven loop leaves one be after it has turned them back, in ticks.'),
    'LoomBlocks.GIVES_AFTER': ('loom.false_floor_gives_after', 'A false floor is not there so many ticks after it is stepped on.'),
    'LoomBlocks.SHUTS_AFTER': ('loom.false_floor_shuts_after', 'And is back so many ticks later.'),
    'WovenGuardianEntity.REACH': ('loom.guardian_reach', 'How far from its post a woven guardian goes for someone, in blocks.'),
    'WovenGuardianEntity.STRIKES_AT': ('loom.guardian_strikes_at', 'How near it has to be to strike, in blocks.'),
    'WovenGuardianEntity.STRIKES_EVERY': ('loom.guardian_strikes_every', 'Ticks between its blows.'),
    'WovenGuardianEntity.BLOW': ('loom.guardian_blow', 'How hard it strikes.'),
    'Trials.SANDMAN_SET': (None, 'How many dreams the Sandman asks for a flask of a trial of his.'),
    'Trials.SANDMAN_DREAMS': (None, 'How many dreams lie in the chest at the end of a trial of his.'),
    'PlayerDreams.LINGER': ('guests.dream_lingers', 'A dream whose host has woken stands for so many ticks yet; then whoever is in it is put out.'),
    'Gaze.LOOK': ('guests.gaze_lasts', "How long one look through another's eyes lasts, in ticks."),
    'Gaze.REST': ('guests.gaze_rest', 'How long the eyes must rest after it, in ticks.'),
    'Gaze.REST_MIRROR': ('guests.gaze_rest_mirror', 'And after a look through a watch mirror, in ticks.'),
    'Visits.REFRESH_DAYS': ('guests.places_refresh_days', 'A lived-in place is looked at anew for the dream after so many days.'),
    'Figures.PLAYER_REMEMBERS': ('guests.figure_of_player_days_ticks', 'How long a dreamer keeps the memory of a player they met, in ticks of the world.'),
    'Figures.MOB_REMEMBERS': ('guests.figure_of_creature_ticks', 'How long a creature keeps the memory of one who dealt with it, in ticks of the world.'),
    'Figures.REWARD': ('guests.figure_reward', "Dreams one has of meeting one's own figure in another's dream, the first time."),
    'Outlines.SEEN_AFTER': ('guests.stranger_seen_after', 'How long a stranger is in a dream before its dreamer sees them through walls, in ticks.'),
    'Outlines.SIGHT': ('guests.stranger_seen_within', 'And from how far, in blocks.'),
    'UninvitedEntity.REACH_TICKS': ('uninvited.reaches_for', 'How long the Uninvited reaches for a thing before he has it, in ticks.'),
    'UninvitedEntity.LINGER_TICKS': ('uninvited.lingers_for', 'How long he stands over it after, in ticks.'),
    'UninvitedEntity.FLEE_TICKS': ('uninvited.flees_in', 'How long his going takes when he flees, in ticks.'),
    'UninvitedEntity.NERVE': (None, 'How long he keeps his nerve with the dreamer looking at him, in ticks.'),
    'UninvitedEntity.WALK': ('uninvited.walk_speed', 'How fast he walks.'),
    'UninvitedEntity.RUN': ('uninvited.run_speed', 'How fast he runs.'),
    'Stars.ORE_REACH': ('stars.onirite_shows_within', 'How near onirite shows through stone to one who has the last star of the Interpreter, in blocks.'),
    'FirstDream.SAYS': None,
    'DreamVialItem.CAPACITY': (None, 'How many dreams a vial holds.'),
    'DreamVialItem.DEEP': (None, 'How many a deep vial holds.'),
    'DreamVialItem.POUR': (None, 'How many are poured out at once, awake.'),
    'PlaneTools.LONGEST': ('tools.spool_bridge_longest', 'The longest bridge a spool of moon thread weaves, in blocks.'),
    'PlaneTools.REACH': ('tools.monocle_reach', "How far the interpreter's monocle tells of a rift, in blocks."),
    'SimpleItems.LIE_DOWN': ('tools.travel_pillow_lie_down', 'How long one lies on a travel pillow before one is asleep, in ticks.'),
    'SimpleItems.REACH': ('tools.little_bell_reach', 'How far a little bell wakes one sleeper, in blocks.'),
    'SimpleItems.LASTS': ('tools.invigorating_brew_lasts', 'How long the invigorating brew keeps sleep off, in ticks.'),
    'SleepItems.PLAY': ('tools.lullaby_flute_play', 'How long the lullaby flute is played, in ticks.'),
    'SleepItems.RANGE': ('tools.lullaby_flute_range', 'How far about the player it makes creatures drowsy, in blocks.'),
    'LetterBottleItem.REACH': ('tools.letter_bottle_reach', 'How far off a stream may be for a bottle to be thrown onto it, in blocks.'),
    'AlarmClockBlock.RANGE': ('tools.alarm_clock_range', 'How far about itself an alarm clock wakes sleepers, in blocks.'),
    'AlarmClockBlock.STRANGER': ('tools.alarm_clock_stranger', 'How near a stranger must come to a sleeping body for the clock to ring, in blocks.'),
    'MoonBasinBlock.PERIOD': ('tools.moon_basin_period', 'How often a moon basin gathers a little moonlight, in ticks.'),
    'PlaneThings.LASTS': ('tools.spool_bridge_lasts', 'How long a bridge of moon thread lasts before it melts, in ticks.'),
    'DreamBobberEntity.BITE': ('tools.dream_rod_bite', 'How long a bite lasts on the dream rod: the moment in which reeling in lands the catch, in ticks.'),
    'ChalkMarkEntity.LASTS': ('tools.chalk_mark_lasts', 'How long a chalk mark lasts, in ticks.'),
    'SleepySandEntity.RADIUS': ('tools.sleepy_sand_radius', 'How wide the cloud of a thrown handful of sleepy sand is, in blocks.'),
    'RaftEntity.CARRIED': ('tools.raft_carried', "How much of a stream's push a raft takes."),
    'Forge.MOST': ('forge.sockets_most', 'No thing has more sockets than this.'),
    'Forge.SLEEPS': ('forge.socket_by_sleeps', 'Sleeps with a thing by the bed that open a socket in it.'),
    'Forge.KILLS': ('forge.socket_by_kills', 'Kills with a weapon that open a socket in it.'),
    'Forge.MINED': ('forge.socket_by_mined', 'Blocks mined with a tool that open a socket in it.'),
    'Forge.BLOCKED': ('forge.socket_by_blocked', 'Blows taken on armour or a shield that open a socket in it.'),
    'Forge.CAUGHT': ('forge.socket_by_caught', 'Catches with a rod that open a socket in it.'),
    'ForgeEffects.DASH': (None, 'How long between two dashes of the forge, in ticks.'),
    'ForgeEffects.AIR_STEP_REST': (None, 'How long between two steps on air, in ticks.'),
    'ForgeEffects.FEAR_REST': (None, 'How long between two frights, in ticks.'),
    'ForgeEffects.FEAR_LASTS': (None, 'How long a fright lasts, in ticks.'),
    'ForgeEffects.LULL_REST': (None, 'How long between two lulls, in ticks.'),
    'ForgeEffects.SAND_REST': (None, 'How long between two throws of sand, in ticks.'),
    'MoonNotchRecipe.DREAMS': ('forge.moon_notch_dreams', 'Dreams a moon notch takes out of a vial.'),
    'StationBlockEntity.ESSENCE_DREAMS': (None, 'Dreams one essence takes out of the vial.'),
    'Plane.BREACH_DREAMS': (None, 'Dreams that breaking the edge of a dream costs.'),
    'Plane.BREACH_TICKS': (None, 'How long it takes with the needle, in ticks.'),
    'Plane.BREACH_REACH': (None, 'How near the edge of the dream one has to stand to work on it, in blocks.'),
    'Plane.RIFT_REACH': (None, 'How far around a walker the rifts of sleeping creatures are opened, in blocks.'),
    'Plane.RIFTS_NEAR': (None, 'And how many at most.'),
    'PlaneLife.FIREFLIES': (None, 'How many fireflies there may be about one walker.'),
    'PlaneLife.PASSERS': (None, 'How many passers-by there may be about one walker.'),
    'PlaneLife.FERRY_MIN': ('plane.whale_ferry_min', 'The narrowest gap a called whale will carry one over, in blocks.'),
    'PlanePlaces.LIGHT_COST': ('plane.lighthouse_cost', 'Dreams a lighthouse takes to be lit.'),
    'PlanePlaces.BURNS': ('plane.lighthouse_burns', 'How long it burns, in ticks.'),
    'PlanePlaces.CHARTS': ('plane.lighthouse_charts', 'How far around itself it charts, in blocks.'),
    'PlanePlaces.POOL_MOST': ('plane.washed_up_most', 'How many dreams can lie washed up on the shoal of the lost.'),
    'PlanePlaces.LOST_MOST': ('plane.lost_things_most', 'How many things one dreamer can have with the trader of the lost.'),
    'PlanePlaces.KEEP_NEAR': ('plane.lighthouse_fire_near', 'How near the keeper must stand to a lighthouse to take fire from it, in blocks.'),
    'PlanePlaces.KEEP_REACH': ('plane.lighthouse_fire_reach', 'And how near they must stay while it is carried, in blocks.'),
    'Fair.NEEDS': ('plane.fair_needs', 'How many sleepers it takes for the fair to stand.'),
    'Fair.LINGERS': ('plane.fair_lingers', 'How many looks after there are too few it stays.'),
    'Echoes.PLAYERS': ('plane.echoes_of_players_within', 'From how far the echoes of players in the waking world are shown, in blocks.'),
    'Echoes.CREATURES': ('plane.echoes_of_creatures_within', 'And of creatures, in blocks.'),
    'Echoes.MOST': ('plane.echoes_most', 'How many echoes of creatures at the most.'),
    'Hidden.REACH': ('plane.moon_lantern_reach', 'How far the light of a moon lantern shows hidden paths, in blocks.'),
    'Hidden.SHOWN': ('plane.hidden_path_shown', 'They stay shown so long after the lantern has gone, in ticks.'),
    'Ruins.NOTES_MOST': ('plane.ruin_notes_most', 'How many notes can lie in one ruin.'),
    'Source.STARS': ('plane.source_stars_for_reaches', 'For how many reaches of the Source a star is given.'),
    'Source.VEIL_SEEN': ('plane.source_veil_seen', 'How far from the veil one it will not let through is told what it is, in blocks.'),
    'DreamFireflyEntity.TRAIL_LASTS': ('plane.dark_firefly_lasts', "How long a dark firefly of a nightmare's trail lies, in ticks."),
    'PasserbyEntity.MELTS_IN': ('plane.passerby_melts_in', 'How long a passer-by takes to melt when a dreamer comes up to it, in ticks.'),
    'PasserbyEntity.OVER_A_TEAR': ('plane.passerby_over_a_tear', 'How fast it walks over a tear, in blocks a tick.'),
    'SkyWhaleEntity.SPEED': ('plane.whale_speed', 'How fast a sky whale swims, in blocks a tick.'),
    'SkyWhaleEntity.DOCK': ('plane.whale_docks_for', 'How long it waits at a bank, in ticks.'),
    'SkyWhaleEntity.GARDEN_FULL': ('plane.whale_garden_pickings', 'How many pickings the garden on the back of a migrating whale has.'),
    'WanderingNightmareEntity.TRAIL_STEP': (None, 'A dark firefly is left every so many blocks of its way.'),
    'WanderingNightmareEntity.LEAP_PACE': (None, 'How fast it goes over a tear it leaps, in blocks a tick.'),
    'WanderingNightmareEntity.LEAP_ARC': (None, 'And how high the leap takes it, in blocks.'),
    'Bottles.KEPT': (None, 'How many letters the plane keeps at once.'),
    'Bottles.READERS': (None, 'How many others may read each.'),
    'Bottles.PER_SLEEP': (None, 'A walker is sent no more than so many bottles in one sleep.'),
    'Bottles.ODDS': (None, 'The odds of one, in a hundred, each time the plane looks about them.'),
    'Bottles.DREAMS_MIN': (None, 'Dreams a letter read for the first time gives at the least.'),
    'Bottles.DREAMS_SPAN': (None, 'And up to so many more.'),
    'BottleEntity.PACE': ('bottles.pace', 'How many times the pace of the stream a bottle drifts at.'),
    'BottleEntity.LIVES': ('bottles.drifts_for', 'How long it drifts at the most, in ticks.'),
    'Maze.PERIOD': ('maze.turn_lasts', 'How long each turn of the maze lasts, in ticks.'),
    'Maze.WARN': ('maze.seams_stir_before', 'For how long before the next turn the seams stir, in ticks.'),
    'Rapids.SILVER_PACE': (None, 'Blocks a tick, on average, that earn silver on the rapids.'),
    'Rapids.GOLD_PACE': (None, 'And gold.'),
    'Doubles.PACE': (None, 'How fast the double runs, in blocks a tick.'),
    'Doubles.SHOWS': (None, 'It shows itself when the dreamer is this near the beginning of the way, in blocks.'),
    'Doubles.REACHED': (None, 'The end is reached this near its last spot, in blocks.'),
    'Doubles.DREAMS_MIN': (None, 'What it carries is no fewer than so many dreams.'),
    'Doubles.DREAMS_MAX': (None, 'And no more than so many.'),
    'Doubles.LINGERS': (None, 'Having come to the end first, it stands there so long before it goes, in ticks.'),
    'WeakRaid.LESS': ('raid.weak_less', 'What part of its life a raider comes without, in a raid weakened by a seed in its captain\'s dream.'),
    'WeakRaid.DAZED': ('raid.weak_dazed', 'For how long a raider of such a raid comes weak and slow, in ticks.'),
    'Nest.DREAMS': ('eater.bowl_dreams', "How many dreams the bowl at a nest's threshold takes out of a vial."),
    'Nest.ASK': ('eater.island_ask', 'How long one has to say yes to giving the Eater an island, in ticks.'),
    'NestRun.LIFE': (None, 'The life of the Dream Eater.'),
    'NestRun.LIFE_MORE': (None, 'How much more for each fighter beyond the first.'),
    'NestRun.HIDE': (None, 'What part of a blow gets through its hide.'),
    'NestRun.BITE_WARNS': (None, 'With how much warning it bites the floor, in ticks.'),
    'NestRun.BITE_R': ('eater.bite_radius', 'How wide a piece it bites, in blocks.'),
    'NestRun.LAMP_HURTS': (None, 'How much a lamp shot down onto it hurts it.'),
    'NestRun.LAMP_STUNS': (None, 'And how long that stuns it, in ticks.'),
    'NestRun.MOBILE_STUNS': (None, 'How long it listens to a mobile that is shot down, in ticks.'),
    'NestRun.SIPS_EVERY': (None, 'It sips the dreams of a fighter every so many ticks.'),
    'NestRun.SIP': (None, 'So many at once.'),
    'NestRun.SIP_HEALS': (None, 'And each dream sipped heals it this much.'),
    'NestRun.SEAMS': (None, 'How many seams the small dream inside it has.'),
    'NestRun.DIGESTS_AFTER': (None, 'How long one swallowed has before being digested, in ticks.'),
    'NestRun.STUN_BURST': (None, 'How long it is stunned when one bursts out of it, in ticks.'),
    'NestRun.STUN_SEED': (None, 'How long a seed of nightmare stuns it, in ticks.'),
    'NestRun.SEED_AGAIN': (None, 'How long before a seed takes on it again, in ticks.'),
    'NestRun.BURST_HURTS': (None, 'How much bursting out of it hurts it.'),
    'NestRun.SHUTS_AFTER': (None, 'The way back out of the fight is gone so many ticks after it begins.'),
    'FirstBlocks.DREAMS': ('first_dreamer.first_dream_gives', 'How many dreams the first dream dreams for its keeper, once a sleep.'),
    'Garden.TUFTS': (None, 'How many tufts a bed of sleep grass sheds in one sleep.'),
    'PlayerDreams.THREAD_HOLDS': (None, "For how long a thread tied in someone's dream holds, in ticks of the world."),
}

# the bounds of some, where a hundredth and a hundred times (ten times, for what is not a time) would not do: 'Class.FIELD': (least, most)
BOUNDS = {
    # what is handed over as one stack
    'Invasion.DREAMS': (1, 64), 'Invasion.TROPHIES': (1, 64), 'Trials.SANDMAN_DREAMS': (1, 64), 'Figures.REWARD': (1, 64),
    'Uninvited.BUNDLE_DREAMS': (1, 64), 'Uninvited.CAUGHT_DREAMS': (1, 32), 'Uninvited.CAUGHT_SPAN': (1, 32), 'FirstBlocks.DREAMS': (1, 64),
    'Bottles.DREAMS_MIN': (1, 32), 'Bottles.DREAMS_SPAN': (1, 32), 'Doubles.DREAMS_MIN': (1, 64), 'Doubles.DREAMS_MAX': (1, 64),
    'DreamVialItem.POUR': (1, 64), 'Garden.TUFTS': (1, 16), 'NestRun.SIP': (1, 64), 'NestRun.LAMP_HURTS': (0, 1024),
    # what is looked through block by block, or creature by creature
    'Seepage.REACH': (1, 12), 'Hidden.REACH': (2, 24), 'Stars.ORE_REACH': (2, 20), 'PlanePlaces.CHARTS': (64, 1500), 'Plane.RIFT_REACH': (16, 256),
    'PlaneTools.LONGEST': (2, 64), 'PlaneLife.FERRY_MIN': (6, 64), 'Echoes.PLAYERS': (8, 256), 'Echoes.CREATURES': (4, 96), 'Echoes.MOST': (1, 96),
    'SleeplessEntity.WAKE_RADIUS': (1, 64), 'Companions.MOB_FEAR': (1, 32), 'WovenGuardianEntity.REACH': (4, 64), 'WovenGuardianEntity.STRIKES_AT': (1, 8),
    'Outlines.SIGHT': (4, 96), 'PlaneTools.REACH': (16, 2000), 'SimpleItems.REACH': (1, 32), 'SleepItems.RANGE': (1, 48), 'LetterBottleItem.REACH': (2, 32),
    'AlarmClockBlock.RANGE': (2, 64), 'AlarmClockBlock.STRANGER': (1, 32), 'SleepySandEntity.RADIUS': (1, 16), 'Plane.BREACH_REACH': (3, 16),
    'PlanePlaces.KEEP_NEAR': (2, 32), 'PlanePlaces.KEEP_REACH': (4, 64), 'Doubles.SHOWS': (8, 128), 'Doubles.REACHED': (1, 16), 'NestRun.BITE_R': (1, 6),
    'WanderingNightmareEntity.TRAIL_STEP': (2, 64), 'Uninvited.CAMP_MIN': (24, 120), 'Uninvited.CAMP_MAX': (48, 200), 'Source.VEIL_SEEN': (8, 200),
    # how many there may be at once
    'NightSpawns.MOTHS_NEAR': (1, 40), 'NightSpawns.DROWSERS_NEAR': (1, 20), 'PlaneLife.FIREFLIES': (1, 60), 'PlaneLife.PASSERS': (1, 30),
    'Plane.RIFTS_NEAR': (1, 100), 'Invasion.PACK': (1, 12), 'TimeRules.SLEEPLESS_MOST': (1, 32), 'Fair.NEEDS': (1, 20), 'Seepage.MAX_STAINS': (1, 12),
    'BorrowedNight.SCOOPS_A_NIGHT': (0, 8), 'BorrowedNight.COME_MOST': (1, 24), 'BorrowedNight.SCOOP': (20, 6000), 'BorrowedNight.WATCH': (4, 128), 'BorrowedNight.WRIST': (1, 32), 'BorrowedNight.OWED': (0, 4),
    'BorrowedNight.STILL': (0, 64), 'BorrowedNight.BAD_HOLDS': (0, 240000), 'BorrowedNight.MIDNIGHT_HOLDS': (0, 240000), 'BorrowedNight.EATER_HOLDS': (0, 240000), 'BorrowedNight.SLEEPLESS_HOLDS': (0, 240000), 'BorrowedNight.FROM_AFAR': (1, 40), 'BorrowedNight.FROM_THE_MOON': (1, 40), 'BorrowedNight.PIN_HOLDS': (0, 240000), 'BorrowedNight.DOUBLE_HOLDS': (0, 240000), 'BorrowedNight.THIRTEENTH_HOLDS': (0, 240000), 'BorrowedNight.PIN_REACH': (0, 32), 'BorrowedNight.PIN_WEAK': (1, 40), 'BorrowedNight.DECOY_AGAIN': (20, 24000), 'Muster.MOST_HERE': (0, 200), 'Muster.MOST_OF_ONE': (0, 400), 'Muster.AT_FIRST': (0, 400), 'Muster.FOR_EACH': (0, 100), 'Muster.HERE': (8, 256), 'Muster.NEAR': (8, 100000),
    'Wonders.SMALL_MOST': (1, 12), 'Wonders.GREAT_CHANCE': (0, 100), 'Wonders.FIRST_GIFT': (0, 64),
    'Forge.MOST': (1, 3), 'NestRun.SEAMS': (1, 8), 'DayDiary.PER_DREAM': (1, 6), 'SkyWhaleEntity.GARDEN_FULL': (1, 64), 'PlanePlaces.LOST_MOST': (1, 54),
    'Ruins.NOTES_MOST': (1, 64), 'FirstDreamer.SCRAP_IN_TEN': (1, 10),
    # how fast
    'SleepWalk.BODY_SPEED': (0.01, 0.5), 'SleepWalk.MOB_SPEED': (0.01, 0.5), 'UninvitedEntity.WALK': (0.2, 3), 'UninvitedEntity.RUN': (0.4, 4),
    'PasserbyEntity.OVER_A_TEAR': (0.02, 0.5), 'SkyWhaleEntity.SPEED': (0.02, 1), 'WanderingNightmareEntity.LEAP_PACE': (0.05, 1),
    'WanderingNightmareEntity.LEAP_ARC': (0, 4), 'Doubles.PACE': (0.05, 1), 'Rapids.SILVER_PACE': (0.05, 2), 'Rapids.GOLD_PACE': (0.05, 2),
    'BottleEntity.PACE': (0.5, 8), 'RaftEntity.CARRIED': (0, 1),
    # how strong: a creature's life cannot be more than 1024 in this game
    'Invasion.HEALTH': (20, 1024), 'NestRun.LIFE': (40, 1024), 'NestRun.LIFE_MORE': (0, 500), 'NestRun.HIDE': (0.02, 1), 'NestRun.BURST_HURTS': (1, 1024),
    'NestRun.SIP_HEALS': (0, 100), 'WovenGuardianEntity.BLOW': (0, 100), 'WeakRaid.LESS': (0, 0.9),
    # times that the rest hangs upon
    'SleepManager.LOCK': (0, 10000), 'SleepManager.MAX_SLEEP': (1200, 2400000), 'SleepManager.FULL_SLEEP': (200, 600000), 'SkyWhaleEntity.DOCK': (100, 6000),
    'Maze.PERIOD': (200, 90000), 'Maze.WARN': (0, 200), 'MoonBasinBlock.PERIOD': (20, 60000), 'NestRun.BITE_WARNS': (5, 400), 'NestRun.SIPS_EVERY': (20, 10000),
    'Invasion.CALLS_EVERY': (20, 30000), 'WovenGuardianEntity.STRIKES_EVERY': (5, 400), 'DreamBobberEntity.BITE': (5, 400), 'NightSpawns.EVERY': (20, 20000),
    'TimeRules.SLEEPLESS_EVERY': (100, 240000),
}

exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_numbers.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'own_numbers.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'waking_numbers.py'), encoding='utf-8').read())      # the numbers of false awakenings
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep_numbers.py'), encoding='utf-8').read())      # the numbers of deep sleep
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bed_numbers.py'), encoding='utf-8').read())      # the numbers of the room under the bed
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_watch_numbers.py'), encoding='utf-8').read())      # the numbers of the owl and of the hollow guard
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_night_numbers.py'), encoding='utf-8').read())      # the numbers of the moonflower and the spindle
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_strange_numbers.py'), encoding='utf-8').read())    # and those of the guards that are found
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_shade_numbers.py'), encoding='utf-8').read())      # of one's own shadow and of the storyteller
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_kept_numbers.py'), encoding='utf-8').read())      # and of what has to be kept for one night
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'quiet_numbers.py'), encoding='utf-8').read())      # the numbers of the quiet hour

def clean(comment):
    text = re.sub(r'^\s*/\*\*?', '', comment.strip())
    text = re.sub(r'\*/\s*$', '', text)
    text = ' '.join(line.strip().lstrip('*').strip() for line in text.split('\n'))
    return re.sub(r'\s+', ' ', text).strip()

out = []
problems = []
for group, path, names in TABLE:
    full = os.path.join(ROOT, path)
    src = open(full, encoding='utf-8').read()
    cls = os.path.basename(path)[:-5]
    pkg = os.path.dirname(path).replace('/', '.')
    for name in names.split():
        # the declaration that has this constant: `... static [final] <type> ... NAME = ...;` (one statement may declare several)
        found = None
        for m in re.finditer(r'^([ \t]*)((?:public |private |protected )?static (?:final )?(?:int|long|float|double) [^;]*?\b' + name + r' = [^;]*;)', src, re.M):
            found = m if found is None else 'twice'
        if found is None or found == 'twice':
            problems.append(f'{path}: {name} ' + ('is declared more than once' if found else 'is not found'))
            continue
        decl = found.group(2)
        if ' final ' in decl:
            src = src[:found.start(2)] + decl.replace(' final ', ' ', 1) + src[found.end(2):]
        # the comment over it
        before = src[:found.start()].rstrip()
        about = ''
        if before.endswith('*/'):
            about = clean(before[before.rindex('/**'):]) if '/**' in before[-1200:] else ''
        own = OWN.get(cls + '.' + name, (None, None))
        if own is None:
            own = (None, None)
        out.append((group, pkg, cls, name, own[1] or about, own[0], BOUNDS.pop(cls + '.' + name, None)))
    open(full, 'w', encoding='utf-8').write(src)
problems += ['bounds are given for ' + k + ', which is not in the table' for k in BOUNDS]
if problems:
    print('\n'.join(problems)); sys.exit(1)
keys = {}
lines = []
for group, pkg, cls, name, about, own, bounds in out:
    key = own or f'{group}.{name.lower()}'
    if key in keys:
        print('the key', key, 'is taken twice'); sys.exit(1)
    if not about:
        print('nothing is said of', key, '(' + cls + '.' + name + ')'); sys.exit(1)
    keys[key] = 1
    esc = about.replace('\\', '\\\\').replace('"', '\\"')
    held = '' if bounds is None else f', {float(bounds[0])}, {float(bounds[1])}'
    lines.append(f'        Numbers.expose("{key}", com.windykindy49.dreamrift.{pkg}.{cls}.class, "{name}", "{esc}"{held});')
java = '''package com.windykindy49.dreamrift.core;

/** Written by tools/gen_numbers.py: the constants of the mod that a server may set for itself, each with what the source says of it. Not to be edited by hand. */
final class NumbersTable {
    private NumbersTable() {
    }

    static void fill() {
''' + '\n'.join(lines) + '''
    }
}
'''
open(os.path.join(ROOT, 'core', 'NumbersTable.java'), 'w', encoding='utf-8').write(java)
print(len(lines), 'numbers')
