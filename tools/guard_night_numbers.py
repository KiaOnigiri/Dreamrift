"""The numbers of the moonflower and of the sentinel spindle that a server may set for itself. Executed by gen_numbers.py, which has TABLE, OWN and BOUNDS."""
_N = 'guard/night/'
TABLE += [
    ('guard', _N + 'MoonflowerEntity.java', 'REACH MARKED HURTS EVERY SHARE SHARE_NEAR GLOWS CUTS'), ('guard', _N + 'Moonflower.java', 'GROWS_ONE_IN'),
    ('guard', _N + 'SpindleEntity.java', 'REACH HOLDS MOON_HOLDS REELS CAPACITY PER_THREAD PER_NOTCH KEEPS_OFF LETS_BE TORN_IN FRAYS'),
]
OWN.update({
    'MoonflowerEntity.REACH': ('guard.moonflower_sees', 'How far a moonflower sees a monster, in blocks.'),
    'MoonflowerEntity.MARKED': ('guard.moonflower_sees_marked', 'And one that has been pointed out to it by another guard, in blocks.'),
    'MoonflowerEntity.HURTS': ('guard.moonflower_hurts', 'How hard its seed hits: 2 is a heart.'),
    'MoonflowerEntity.EVERY': ('guard.moonflower_shoots_every', 'It shoots every so many ticks; one that has been given moon water, twice as often.'),
    'MoonflowerEntity.SHARE': ('guard.moonflowers_at_full', 'So many moonflowers near each other shoot at their full pace; where there are n of them, each waits n / this times as long.'),
    'MoonflowerEntity.SHARE_NEAR': ('guard.moonflowers_near', 'How near to each other they have to be to count, in blocks.'),
    'MoonflowerEntity.GLOWS': ('guard.moonflower_glows', 'For how long whoever it has hit is seen through walls, in ticks.'),
    'MoonflowerEntity.CUTS': ('guard.moonflower_cuts', 'How many times in one night petals can be cut from one.'),
    'Moonflower.GROWS_ONE_IN': ('guard.moonflower_grows_one_in', 'A young one grows a stage once in so many looks of the night at it; one look comes about once a minute.'),
    'SpindleEntity.REACH': ('guard.spindle_reaches', 'How far a sentinel spindle throws, in blocks.'),
    'SpindleEntity.HOLDS': ('guard.spindle_holds', 'For how long it holds one by a dream thread, in ticks.'),
    'SpindleEntity.MOON_HOLDS': ('guard.spindle_holds_by_moon', 'And by a thread of the moon, in ticks.'),
    'SpindleEntity.REELS': ('guard.spindle_reels', 'For how long it winds the thread in after that, in ticks.'),
    'SpindleEntity.CAPACITY': ('guard.spindle_carries', 'Thread for how many throws can be wound on it.'),
    'SpindleEntity.PER_THREAD': ('guard.spindle_per_thread', 'How many throws come of one ball of dream thread.'),
    'SpindleEntity.PER_NOTCH': ('guard.spindle_per_notch', 'How many throws come of one notch of a spool of moon thread.'),
    'SpindleEntity.KEEPS_OFF': ('guard.spindle_keeps_off', 'Whoever is held is let no nearer to it than this, in blocks.'),
    'SpindleEntity.LETS_BE': ('guard.spindle_lets_be', 'Whoever has been let go is not caught again by any of them for so many ticks.'),
    'SpindleEntity.TORN_IN': ('guard.spindle_torn_in', 'The Uninvited tears its thread in so many ticks.'),
    'SpindleEntity.FRAYS': ('guard.spindle_frays', 'And so much of his nerve goes with it, of a hundred.'),
})
BOUNDS.update({
    'MoonflowerEntity.REACH': (2, 40), 'MoonflowerEntity.MARKED': (2, 48), 'MoonflowerEntity.HURTS': (0, 100), 'MoonflowerEntity.EVERY': (4, 1200), 'MoonflowerEntity.SHARE': (1, 1000), 'MoonflowerEntity.SHARE_NEAR': (1, 48),
    'MoonflowerEntity.GLOWS': (0, 1200), 'MoonflowerEntity.CUTS': (0, 16), 'Moonflower.GROWS_ONE_IN': (1, 1000), 'SpindleEntity.REACH': (3, 32), 'SpindleEntity.HOLDS': (5, 6000), 'SpindleEntity.MOON_HOLDS': (5, 6000),
    'SpindleEntity.REELS': (10, 6000), 'SpindleEntity.CAPACITY': (1, 1024), 'SpindleEntity.PER_THREAD': (1, 1024), 'SpindleEntity.PER_NOTCH': (1, 1024), 'SpindleEntity.KEEPS_OFF': (0, 12), 'SpindleEntity.LETS_BE': (0, 1200),
    'SpindleEntity.TORN_IN': (1, 1200), 'SpindleEntity.FRAYS': (0, 100),
})
