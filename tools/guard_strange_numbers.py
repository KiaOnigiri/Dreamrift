"""The door to nowhere, the hungry rug and the scarecrow: which of their numbers a server may set for itself. Executed by gen_numbers.py, which has TABLE, OWN and BOUNDS."""
_S = 'guard/strange/'
TABLE += [('guard', _S + 'NowhereDoorEntity.java', 'REACH LOCKED'), ('guard', _S + 'DoorDesk.java', 'NIGHT PRICE')]
OWN.update({
    'NowhereDoorEntity.REACH': ('guard.door_reach', 'How far a door to nowhere notices an enemy, in blocks.'),
    'NowhereDoorEntity.LOCKED': ('guard.door_locked', 'How long both doors of a pair are locked after a guest, in ticks.'),
    'DoorDesk.NIGHT': ('guard.door_night', 'On which night at the desk of the hotel, after the one on which a guest has been given a number of their own, the Porter gives them two doors to nowhere.'),
    'DoorDesk.PRICE': ('guard.door_tips', 'What the Porter takes for two more of them after that, in tips.'),
})
BOUNDS.update({'NowhereDoorEntity.REACH': (0, 48), 'NowhereDoorEntity.LOCKED': (0, 24000), 'DoorDesk.NIGHT': (1, 100), 'DoorDesk.PRICE': (0, 640)})
