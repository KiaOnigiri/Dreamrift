"""The door to nowhere, the hungry rug and the scarecrow: which of their numbers a server may set for itself. Executed by gen_numbers.py, which has TABLE, OWN and BOUNDS."""
_S = 'guard/strange/'
TABLE += [('guard', _S + 'NowhereDoorEntity.java', 'REACH LOCKED'), ('guard', _S + 'DoorDesk.java', 'NIGHT PRICE'),
          ('guard', _S + 'HungryRugEntity.java', 'HOLDS LETS FULL SQUEEZE'), ('guard', _S + 'RugFind.java', 'NIGHT AGAIN')]
OWN.update({
    'NowhereDoorEntity.REACH': ('guard.door_reach', 'How far a door to nowhere notices an enemy, in blocks.'),
    'NowhereDoorEntity.LOCKED': ('guard.door_locked', 'How long both doors of a pair are locked after a guest, in ticks.'),
    'DoorDesk.NIGHT': ('guard.door_night', 'On which night at the desk of the hotel, after the one on which a guest has been given a number of their own, the Porter gives them two doors to nowhere.'),
    'DoorDesk.PRICE': ('guard.door_tips', 'What the Porter takes for two more of them after that, in tips.'),
    'HungryRugEntity.HOLDS': ('guard.rug_holds', 'How long a hungry rug holds a monster it has rolled up, in ticks.'),
    'HungryRugEntity.LETS': ('guard.rug_lets', 'How long it holds anybody else, in ticks.'),
    'HungryRugEntity.FULL': ('guard.rug_full', 'For how long it has had enough after that and takes nobody, in ticks.'),
    'HungryRugEntity.SQUEEZE': ('guard.rug_squeeze', 'What each squeeze costs a monster in it, in halves of a heart. There is one a second, and none of them kills.'),
    'RugFind.NIGHT': ('guard.rug_night', 'From which night under the bed on a hungry rug lies beyond the far fringe of the carpet.'),
    'RugFind.AGAIN': ('guard.rug_again', 'How many nights in the room after one has been taken away there is another.'),
})
BOUNDS.update({'NowhereDoorEntity.REACH': (0, 48), 'NowhereDoorEntity.LOCKED': (0, 24000), 'DoorDesk.NIGHT': (1, 100), 'DoorDesk.PRICE': (0, 640),
               'HungryRugEntity.HOLDS': (20, 1200), 'HungryRugEntity.LETS': (0, 1200), 'HungryRugEntity.FULL': (0, 24000), 'HungryRugEntity.SQUEEZE': (0, 20), 'RugFind.NIGHT': (1, 100), 'RugFind.AGAIN': (1, 1000)})
