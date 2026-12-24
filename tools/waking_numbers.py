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
    'Morning.RADIUS': ('waking.laid_out', 'How far about the bed a home is laid out anew for a false morning, in chunks, if the server shows as far.'),
    'Morning.LASTS': ('waking.morning_lasts', 'How long a false morning lasts if nobody sees through it, in ticks.'),
    'Morning.PER_NIGHT': ('waking.mornings_a_night', 'How many false mornings one night can have.'),
    'Morning.SECOND_ONE_IN': ('waking.second_one_in', 'One time in so many a second false morning follows straight on the first; 0 for never.'),
    'PlainMorning.THREE': ('waking.wrong_things', 'How many small things are wrong with a plain false morning.'),
    'Yesterday.SIGHT': ('waking.yesterday_sees', 'How far he sees who does over what one did yesterday, in blocks.'),
    'Yesterday.SEEN': ('waking.yesterday_notices', 'For how long one must be before his eyes until he has seen one, at arm\'s length in plain sight, in ticks.'),
    'Yesterday.OPEN': ('waking.yesterday_door', 'How long the door stands open after him, in ticks.'),
    'Coin.LUCK': ('waking.coin_luck', 'For how long a coin tossed awake gives luck, or takes it, in ticks.'),
    'Lucid.LASTS': ('waking.lucid_lasts', 'How long a lucid moment lasts, in ticks.'),
    'Lucid.REACH': ('waking.lucid_reach', 'How far about the dreamer everything stands still in it, in blocks.'),
    'Hindrance.TITHE': ('waking.tithe', 'How many of a hundred dreams gathered on the plane are not there in the morning.'),
    'Hindrance.FIGHT_MOST': ('waking.doubles_in_a_fight', 'How many doubles step out in one fight with the Dream Eater, at the most.'),
    'Hindrance.STEPS_OUT': ('waking.steps_out_at', 'What part of its life the Eater has left when they do.'),
    'Hindrance.BEHIND': ('waking.behind', 'So long after one he goes where one went, in the upper reaches, in ticks.'),
    'Hindrance.LOST': ('waking.lost_after', 'How long a thing one has let fall there must have lain before he takes it, in ticks.'),
    'Hindrance.SHY': ('waking.shy', 'How long he is not to be seen after one has looked at him closely, in ticks.'),
    'DoubleFighter.LIFE': ('waking.double_life', "His life on the Eater's floor."),
    'DoubleFighter.SHARE': ('waking.double_blow', 'How hard he strikes, of what one strikes oneself.'),
    'SecondFace.LASTS': ('waking.face_lasts', 'How long the second face stands where it was thrown, in ticks.'),
    'SecondFace.REST': ('waking.face_rests', 'How long it rests after a throw, in ticks.'),
    'SecondFace.REACH': ('waking.face_reach', 'How far about it those who hunt one hunt it instead, in blocks.'),
})
BOUNDS.update({
    'Morning.RADIUS': (3, 16), 'Morning.LASTS': (1200, 72000), 'Morning.PER_NIGHT': (1, 4), 'Morning.SECOND_ONE_IN': (0, 100), 'PlainMorning.THREE': (1, 6),
    'Hindrance.TITHE': (0, 100), 'Hindrance.FIGHT_MOST': (0, 8), 'Hindrance.STEPS_OUT': (0.0, 1.0),
})
