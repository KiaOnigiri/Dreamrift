# What stands beyond the hundredth number and nowhere below it: the landing all the floors there share, and the room behind the last of the doors that are not there. The other rooms are those of the
# whole house. Run from own_data.py, after own_rooms.py; `python3 tools/own_wing.py` alone checks the plans.
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hotel_rooms as H_
from hotel_rooms import R, h, cells, H, PAPER, PAPER2, PANEL, FLOOR, CEIL, STEP, OPP, decor, landing, near

WING = {}
def mine(r):
    """It is written with the rooms of the wing, not with those of the hotel."""
    del H_.ROOMS[r.name]
    WING[r.name] = r
    return r
GLASS, PANE = H + 'garden_glass', 'dreamrift:own_window'

# ================================================================================================ the landing: the house has no walls any more where it did not expect anybody, so there is glass, and the night of the plane behind it
r = mine(landing('landing_beyond', air='lobby', sky='stars'))
r.fill(2, 5, 6, 14, 5, 9, GLASS); r.fill(6, 5, 16, 14, 5, 19, GLASS)
r.fill(16, 1, 6, 16, 4, 9, GLASS); r.put(15, 1, 5, h('curtain', facing='west', color='{drape}', open='true'))
for y in range(1, 5):
    for z in (5, 10):
        r.put(15, y, z, h('curtain', facing='west', color='{drape}', open='true')) if r.free(15, y, z) or z == 5 else None
r.chair(14, 6, 'east', plaid=True); r.chair(14, 9, 'east', plaid=True); r.table(14, 7, h('tea_set', facing='west', full='true')); r.table(14, 8, h('table_lamp', facing='west', color='{shade}', lit='true')); r.spot('tea', 14, 2, 7); r.rug(12, 6, 13, 9, colour='{runner}')
# what those who have been here have left hanging
r.bench(1, 6, 1, 8, 'east')
for z, y, n in ((5, 3, 5), (6, 3, 11), (7, 3, 2), (8, 3, 8), (9, 3, 10), (7, 4, 6)):
    r.picture(1, z, 'east', n, y=y)
r.plant(1, 5); r.dresser(1, 9, 'east', h('radio', facing='east'))
# the luggage nobody has called for
r.case(1, 20, 'large', 'east'); r.put(1, 2, 20, h('suitcase_medium', facing='east')); r.put(1, 3, 20, h('suitcase_small', facing='north')); r.case(2, 20, 'medium', 'north'); r.case(1, 19, 'large', 'east'); r.put(1, 2, 19, h('suitcase_small', facing='east'))
r.tall('vending', 1, 17, 'east', lit='true'); r.bench(3, 20, 5, 20, 'north') if r.free(5, 1, 20) else r.bench(3, 20, 4, 20, 'north'); r.spot('cat', 3, 1, 20, 'north', '0.44')
# and where the management leaves a parcel, when there is reason to
r.put(13, 1, 18, h('gilt', axis='y')); r.spot('gift', 13, 2, 18, 'west'); r.rug(12, 17, 14, 19, colour='{runner}')
for x, z in ((12, 16), (14, 16), (12, 20), (14, 20)):
    r.put(x, 1, z, '{fence}'); r.put(x, 2, z, 'minecraft:candle[candles=3,lit=true]')
r.plant(15, 20); r.table(15, 17, 'dreamrift:music_box'); r.spot('music', 15, 2, 17); r.picture(15, 18, 'west', 9); r.nightstand(15, 19, 'west')
for z in (7, 13, 18):
    r.chandelier(8, z)
r.sconce(6, 5, 'south'); r.sconce(10, 5, 'south'); r.sconce(6, 20, 'north'); r.sconce(10, 20, 'north'); r.trims(z0=5, z1=20)

# ================================================================================================ the corridor after 1312, and beside it the number that is not there
r = mine(near('twelve_last', 21, 7, 23, 3, 3, kind='twelve_last', part='twelve_last', behind='hotel.behind.clock', numbers=(1312, 1312), decor='thirteen', sky='stars', air='still'))
r.fill(6, 1, 1, 19, 5, 21, PAPER); r.fill(6, 1, 1, 19, 1, 21, PANEL); r.runner(cells((2, 1, 4, 21)))
r.fill(7, 1, 6, 19, 5, 16, None); r.fill(7, 0, 6, 19, 0, 16, H + 'parquet_light')
for x in range(8, 20):                                                           # her own paper
    for z in (5, 17):
        r.fill(x, 1, z, x, 5, z, PAPER2); r.put(x, 1, z, h('panel_cream'))
for z in range(5, 18):
    for x in (6, 20):
        if x == 20:
            r.fill(x, 1, z, x, 5, z, PAPER2); r.put(x, 1, z, h('panel_cream'))
r.fill(7, 1, 5, 7, 5, 17, PAPER2); r.fill(7, 1, 5, 7, 1, 17, h('panel_cream')); r.fill(7, 1, 11, 7, 2, 11, None)     # (the wall is two bricks thick: what is on this side of it is hers)
r.spot('thirteen', 6, 1, 11, 'east')
r.rug(11, 9, 15, 13, colour='pink')
# her bed under the window, and somebody on it
r.fill(20, 2, 9, 20, 4, 13, PANE)
for y in (2, 3, 4):
    r.put(19, y, 8, h('curtain', facing='west', color='pink', open='true')); r.put(19, y, 14, h('curtain', facing='west', color='pink', open='true'))
r.put(17, 1, 11, h('bed', facing='east', part='foot', color='light_blue')); r.put(18, 1, 11, h('bed', facing='east', part='head', color='light_blue')); r.put(19, 1, 11, 'dreamrift:dreamer_headboard[facing=west,lit=false]')
r.spot('cat', 17, 1, 11, 'west', '0.5625')
r.nightstand(18, 10, 'west'); r.put(18, 2, 10, h('table_lamp', facing='west', color='pink', lit='true')) if r.free(18, 2, 10) else None
r.put(18, 1, 12, h('table')); r.spot('curio', 18, 2, 12, 'west')
# a tea party for two that has waited for a long time
r.table(13, 11, h('tea_set', facing='west', full='true')); r.chair(12, 11, 'east', colour='pink'); r.chair(14, 11, 'west', colour='light_blue')
# toys, books, and what she has drawn
r.fill(8, 1, 16, 12, 2, 16, 'minecraft:bookshelf'); r.put(9, 3, 16, 'dreamrift:music_box'); r.put(10, 3, 16, 'minecraft:candle[candles=2,lit=true]'); r.put(12, 3, 16, h('table_lamp', facing='north', color='yellow', lit='true'))
r.wardrobe(14, 16, 'north'); r.wardrobe(15, 16, 'north'); r.dresser(17, 16, 'north', 'minecraft:potted_oxeye_daisy'); r.put(17, 3, 16, h('mirror', facing='north'))
for x, y, n in ((8, 3, 5), (9, 4, 0), (11, 3, 7), (12, 4, 3), (14, 3, 11), (15, 4, 9), (17, 3, 1)):
    r.picture(x, 6, 'south', n, y=y)
r.put(9, 4, 16, h('picture', facing='north', picture=6)); r.put(11, 4, 16, h('picture', facing='north', picture=4))
r.put(8, 3, 13, h('clock', facing='east')); r.dresser(8, 14, 'east', h('suitcase_small', facing='east')); r.plant(19, 16); r.plant(19, 6); r.case(8, 7, 'small', 'east'); r.picture(8, 9, 'east', 10)
for x, z, c, k in ((10, 7, 'red', 'pillar'), (10, 8, 'yellow', 'plate'), (11, 7, 'blue', 'half'), (9, 8, 'green', 'half')):
    r.put(x, 1, z, f'dreamrift:bed_brick_{k}_{c}')
r.put(11, 5, 11, h('chandelier', lit='true')); r.put(16, 5, 11, h('chandelier', lit='true'))
# the corridor
for z in (3, 9, 15, 20):
    r.chandelier(3, z)
for z in (5, 17):
    r.sconce(1, z, 'east'); r.sconce(5, z, 'west')
r.shut(0, 8, 'west', '11'); r.shut(0, 14, 'west', '12'); r.shut(6, 3, 'east', '10'); r.bench(1, 10, 1, 12, 'east'); r.put(5, 1, 19, h('umbrella_stand', facing='west')); r.plant(1, 19); r.picture(1, 3, 'east', 2)
r.keep |= {(8, 1, 11)}
r.trims(x1=5); r.trims(x0=8, x1=19, z0=6, z1=16)

DECORS = {
    'thirteen': decor('moth_purple', 'sprig_light_blue', 'mahogany', 'mahogany', 'parquet_dark', 'purple', 'purple', 'purple', ceiling=H + 'ceiling'),
}
# ================================================================================================ the floors: what is given where. Beyond the two hundredth number there are two untrue things in every room
FLOORS = {
    'floor_beyond_1': {'numbers': [101, 200], 'staff': 70, 'fears': 16, 'who': [], 'shuffle': [[1, 2, 3], [4, 5, 6], [8, 9, 10]], 'places': [['plain'], ['key'], ['odd'], ['odd'], ['plain'], ['dread'], ['cozy'], ['key'], ['odd'], ['plain', 'key']]},
    'floor_beyond_2': {'numbers': [201, 1000000], 'staff': 40, 'fears': 12, 'who': [], 'twists': 2, 'shuffle': [[1, 2, 3], [4, 5, 6], [8, 9, 10]], 'places': [['plain'], ['odd'], ['odd'], ['key'], ['odd'], ['dread'], ['cozy'], ['odd'], ['plain'], ['odd', 'plain']]},
}

if __name__ == '__main__':
    for n, r in WING.items():
        d = r.data()
        print(n, d['size'], len(r.g), 'blocks', len(d['palette']), 'kinds')
