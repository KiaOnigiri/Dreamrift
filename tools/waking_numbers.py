"""«A false awakening»: which of its numbers a server may set for itself. Executed by gen_numbers.py, which has TABLE, OWN and BOUNDS."""
_W = 'waking/'
TABLE += [
    ('waking', _W + 'Morning.java', 'RADIUS LASTS PER_NIGHT SECOND_ONE_IN'),
    ('waking', _W + 'PlainMorning.java', 'THREE'),
    ('waking', _W + 'Yesterday.java', 'SIGHT SEEN OPEN'),
    ('waking', _W + 'Coin.java', 'LUCK'),
    ('waking', _W + 'Lucid.java', 'LASTS REACH'),
    ('waking', _W + 'Hindrance.java', 'TITHE FIGHT_MOST STEPS_OUT BEHIND LOST SHY'),
    ('waking', _W + 'DoubleFighter.java', 'LIFE SHARE'),
    ('waking', _W + 'SecondFace.java', 'LASTS REST REACH'),
]
OWN.update({
    'Morning.RADIUS': ('waking.laid_out', 'Radius around the bed that is copied for a false morning, in chunks. Not more than the view distance of the server.'),
    'Morning.LASTS': ('waking.morning_lasts', 'How long a false morning lasts if the player does not see through it, in ticks.'),
    'Morning.PER_NIGHT': ('waking.mornings_a_night', 'The most false mornings in one night.'),
    'Morning.SECOND_ONE_IN': ('waking.second_one_in', 'A second false morning follows the first one time in so many. 0: never.'),
    'PlainMorning.THREE': ('waking.wrong_things', 'How many oddities there are in a plain false morning.'),
    'Yesterday.SIGHT': ('waking.yesterday_sees', 'How far the Double sees in the third false morning, in blocks.'),
    'Yesterday.SEEN': ('waking.yesterday_notices', 'How long the player has to be in his sight before he notices, in ticks. Measured up close and in the open.'),
    'Yesterday.OPEN': ('waking.yesterday_door', 'How long the door stays open after he has gone out, in ticks.'),
    'Coin.LUCK': ('waking.coin_luck', 'How long the Luck or Bad Luck of a coin tossed while awake lasts, in ticks.'),
    'Lucid.LASTS': ('waking.lucid_lasts', 'How long a lucid moment lasts, in ticks.'),
    'Lucid.REACH': ('waking.lucid_reach', 'How far around the player a lucid moment stops everything, in blocks.'),
    'Hindrance.TITHE': ('waking.tithe', 'How many percent of the dreams gathered on the plane are missing in the morning until the chapter is completed.'),
    'Hindrance.FIGHT_MOST': ('waking.doubles_in_a_fight', 'The most Doubles in one fight with the Eater of Dreams.'),
    'Hindrance.STEPS_OUT': ('waking.steps_out_at', 'Part of its health the Eater of Dreams has left when the Doubles appear, 0 to 1.'),
    'Hindrance.BEHIND': ('waking.behind', 'How far behind the player the Double follows in the upper reaches of the plane, in ticks.'),
    'Hindrance.LOST': ('waking.lost_after', 'How long a dropped item has to lie there before the Double picks it up, in ticks.'),
    'Hindrance.SHY': ('waking.shy', 'How long the Double stays away after the player has looked at him closely or come near him, in ticks.'),
    'DoubleFighter.LIFE': ('waking.double_life', 'Health of the Double in the fight with the Eater of Dreams.'),
    'DoubleFighter.SHARE': ('waking.double_blow', "Part of the player's own damage the Double deals in that fight."),
    'SecondFace.LASTS': ('waking.face_lasts', 'How long the copy left by the Second Face stands, in ticks.'),
    'SecondFace.REST': ('waking.face_rests', 'Cooldown of the Second Face, in ticks.'),
    'SecondFace.REACH': ('waking.face_reach', 'How far around the copy mobs that hunt the player attack it instead, in blocks.'),
})
BOUNDS.update({
    'Morning.RADIUS': (3, 16), 'Morning.LASTS': (1200, 72000), 'Morning.PER_NIGHT': (1, 4), 'Morning.SECOND_ONE_IN': (0, 100), 'PlainMorning.THREE': (1, 6),
    'Hindrance.TITHE': (0, 100), 'Hindrance.FIGHT_MOST': (0, 8), 'Hindrance.STEPS_OUT': (0.0, 1.0),
})
