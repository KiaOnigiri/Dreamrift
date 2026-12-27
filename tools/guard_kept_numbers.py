"""The numbers of the fallen star and of the flower of one night that a server may set for itself. Executed by gen_numbers.py, which has TABLE, OWN and BOUNDS."""
_N = 'guard/kept/'
TABLE += [('guard', _N + 'FallenStar.java', 'EVERY PIECES NEAR FAR FIRST THEN MOST WATCH DWINDLES STILL'), ('guard', _N + 'OneNightFlowerEntity.java', 'GROWS DROPS BOTTLE FIRST THEN MOST WATCH DWINDLES STILL APART'), ('guard', _N + 'FlowerItems.java', 'SEED_ONE_IN QUIET')]
OWN.update({
    'FallenStar.EVERY': ('guard.star_falls_one_night_in', 'On one clear night of so many a star comes down near somebody; 0 and none ever does.'),
    'FallenStar.PIECES': ('guard.star_pieces', 'Of how many pieces it is when it has fallen.'),
    'FallenStar.NEAR': ('guard.star_falls_no_nearer', 'It comes down no nearer to them than this, in blocks.'),
    'FallenStar.FAR': ('guard.star_falls_no_farther', 'And no farther from them than this, in blocks.'),
    'FallenStar.FIRST': ('guard.star_first_come', 'The first come for it so many ticks after it has fallen.'),
    'FallenStar.THEN': ('guard.star_come_every', 'And more of them every so many ticks.'),
    'FallenStar.MOST': ('guard.star_come_at_once', 'How many of them there may be at once.'),
    'FallenStar.WATCH': ('guard.star_watched_from', 'While somebody is as near to it as this, in blocks, those who come for it do so in person.'),
    'FallenStar.DWINDLES': ('guard.star_dwindles', 'While nobody is, a piece of it is gone in so many ticks.'),
    'FallenStar.STILL': ('guard.star_still', 'While it is hot nothing can be broken or set as near to it as this, in blocks; 0 and everything can.'),
    'OneNightFlowerEntity.GROWS': ('guard.flower_grows', 'How many nights a flower of one night takes to have a bud.'),
    'OneNightFlowerEntity.DROPS': ('guard.flower_drops', 'How many drops of nectar there are in it when it opens.'),
    'OneNightFlowerEntity.BOTTLE': ('guard.flower_drops_a_bottle', 'And how many of them fill a bottle.'),
    'OneNightFlowerEntity.FIRST': ('guard.flower_first_come', 'The first come for it so many ticks after it has opened.'),
    'OneNightFlowerEntity.THEN': ('guard.flower_come_every', 'And more of them every so many ticks.'),
    'OneNightFlowerEntity.MOST': ('guard.flower_come_at_once', 'How many of them there may be at once.'),
    'OneNightFlowerEntity.WATCH': ('guard.flower_watched_from', 'It opens only while somebody is as near to it as this, in blocks, and while they are, those who come for it do so in person.'),
    'OneNightFlowerEntity.DWINDLES': ('guard.flower_dwindles', 'While nobody is, a drop of it is gone in so many ticks.'),
    'OneNightFlowerEntity.STILL': ('guard.flower_still', 'While it is open nothing can be broken or set as near to it as this, in blocks; 0 and everything can.'),
    'OneNightFlowerEntity.APART': ('guard.flowers_apart', 'How far from each other they have to be planted, in blocks.'),
    'FlowerItems.SEED_ONE_IN': ('guard.flower_seed_one_in', 'Under a full moon there is a seed in one tuft of grass out of so many; 0 and there never is.'),
    'FlowerItems.QUIET': ('guard.nectar_quiets', 'For how many sleeps a bottle of nectar keeps nightmares away.'),
})
BOUNDS.update({'FallenStar.EVERY': (0, 1000), 'FallenStar.PIECES': (1, 200), 'FallenStar.NEAR': (12, 96), 'FallenStar.FAR': (16, 120), 'FallenStar.FIRST': (0, 12000), 'FallenStar.THEN': (40, 12000), 'FallenStar.MOST': (0, 60), 'FallenStar.WATCH': (8, 96),
               'FallenStar.DWINDLES': (20, 24000), 'FallenStar.STILL': (0, 48), 'OneNightFlowerEntity.GROWS': (1, 64), 'OneNightFlowerEntity.DROPS': (1, 200), 'OneNightFlowerEntity.BOTTLE': (1, 200), 'OneNightFlowerEntity.FIRST': (0, 12000),
               'OneNightFlowerEntity.THEN': (40, 12000), 'OneNightFlowerEntity.MOST': (0, 60), 'OneNightFlowerEntity.WATCH': (8, 96), 'OneNightFlowerEntity.DWINDLES': (20, 24000), 'OneNightFlowerEntity.STILL': (0, 48), 'OneNightFlowerEntity.APART': (0, 96),
               'FlowerItems.SEED_ONE_IN': (0, 100000), 'FlowerItems.QUIET': (1, 100)})
