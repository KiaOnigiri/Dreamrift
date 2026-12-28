"""The stone owl and the hollow guard: which of their numbers a server may set for itself. Executed by gen_numbers.py, which has TABLE, OWN and BOUNDS."""
_W = 'guard/watch/'
TABLE += [('guard', _W + 'StoneOwlBlockEntity.java', 'SEES SEES_BY_DAY LENS HEARS MARKS HOOTS FORGETS PHANTOMS'), ('guard', _W + 'HollowGuardEntity.java', 'BURNS STAYS STAYS_MARKED SHOOTS ROUND MENDS WORN')]
OWN.update({
    'StoneOwlBlockEntity.SEES': ('guard.owl_sees', 'How far a stone owl notices an enemy at night, in blocks.'),
    'StoneOwlBlockEntity.SEES_BY_DAY': ('guard.owl_sees_by_day', 'And by day, when it is half asleep.'),
    'StoneOwlBlockEntity.LENS': ('guard.owl_lens', 'How much farther an owl sees with a lens before its eye: 1.5 for half as far again.'),
    'StoneOwlBlockEntity.HEARS': ('guard.owl_hears', 'How near an enemy has to be for an owl to notice it through a wall, in blocks.'),
    'StoneOwlBlockEntity.MARKS': ('guard.owl_marks', 'How long whoever an owl has noticed stays pointed out to the other guards, in ticks.'),
    'StoneOwlBlockEntity.HOOTS': ('guard.owl_hoots', 'How many times an owl hoots at the most, however many have come.'),
    'StoneOwlBlockEntity.FORGETS': ('guard.owl_forgets', 'An owl hoots again for somebody it has not seen for so many ticks.'),
    'StoneOwlBlockEntity.PHANTOMS': ('guard.owl_phantoms', 'How near phantoms come to an owl, in blocks.'),
    'HollowGuardEntity.BURNS': ('guard.candle_burns', "The least a watchman's candle burns, in ticks. A whole one never goes out before the morning."),
    'HollowGuardEntity.STAYS': ('guard.stays', 'How far from its post a hollow guard goes for an enemy, in blocks.'),
    'HollowGuardEntity.STAYS_MARKED': ('guard.stays_marked', 'And how far for one that an owl has pointed out.'),
    'HollowGuardEntity.SHOOTS': ('guard.shoots', 'How far a hollow guard shoots, in blocks.'),
    'HollowGuardEntity.ROUND': ('guard.round', 'How wide its round is when it has a light in its hand, in blocks from its post.'),
    'HollowGuardEntity.MENDS': ('guard.mends', 'While there is nobody to fight, a hollow guard gets one point of its health back every so many ticks.'),
    'HollowGuardEntity.WORN': ('guard.worn', 'How much of its durability a thing loses when the guard that wore it is beaten: 0.25 for a quarter, 0 for nothing.'),
})
BOUNDS.update({'StoneOwlBlockEntity.SEES': (4, 64), 'StoneOwlBlockEntity.SEES_BY_DAY': (0, 64), 'StoneOwlBlockEntity.LENS': (1, 4), 'StoneOwlBlockEntity.HEARS': (0, 32), 'StoneOwlBlockEntity.MARKS': (20, 1200), 'StoneOwlBlockEntity.HOOTS': (0, 12),
               'StoneOwlBlockEntity.PHANTOMS': (0, 96), 'HollowGuardEntity.BURNS': (200, 240000), 'HollowGuardEntity.STAYS': (2, 48), 'HollowGuardEntity.STAYS_MARKED': (2, 64), 'HollowGuardEntity.SHOOTS': (4, 48), 'HollowGuardEntity.ROUND': (2, 24),
               'HollowGuardEntity.WORN': (0, 1), 'HollowGuardEntity.MENDS': (1, 24000)})
