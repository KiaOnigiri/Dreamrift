"""The door to nowhere, the hungry rug and the scarecrow: which of their numbers a server may set for itself. Executed by gen_numbers.py, which has TABLE, OWN and BOUNDS."""
_S = 'guard/strange/'
TABLE += [('guard', _S + 'NowhereDoorEntity.java', 'REACH LOCKED')]
OWN.update({
    'NowhereDoorEntity.REACH': ('guard.door_reach', 'How far a door to nowhere notices an enemy, in blocks.'),
    'NowhereDoorEntity.LOCKED': ('guard.door_locked', 'How long both doors of a pair are locked after a guest, in ticks.'),
})
BOUNDS.update({'NowhereDoorEntity.REACH': (0, 48), 'NowhereDoorEntity.LOCKED': (0, 24000)})
