# A number of one's own in the hotel, in its three sizes, drawn as code and written as data beside the rooms of the hotel (data/dreamrift/dreamrift_hotel_rooms/own_*.json). The door is in the
# middle of the near wall; the larger the number, the farther it goes back, to both sides and up from there. All of it can be taken down by whoever lives in it, so there is nothing in it that
# is not a thing one can hold. Run from own_data.py, after hotel_data.py; `python3 tools/own_rooms.py` alone checks the plans.
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hotel_rooms as H_
from hotel_rooms import R, h, cells, H, PAPER, PAPER2, PANEL, FLOOR, CEIL, STEP, OPP, decor

OWN = {}
GLASS, PANE = H + 'garden_glass', 'dreamrift:own_window'
HEAD = 'dreamrift:dreamer_headboard'

class Own(R):
    """A room that has somebody to live in it: no floor under its carpets that is not a floor."""
    def __init__(s, name, sx, sy, sz):
        super().__init__(name, sx, sy, sz, numbers=None, decor='own_navy', air='cosy')
        del H_.ROOMS[name]
        OWN[name] = s
        s.door = sx // 2

    def laid(s):
        return dict(s.g)

    def wall(s, x, y, z):
        return PANE in s.g.get((x, y, z), '') or super().wall(x, y, z)

    def enter(s):
        for y in (1, 2):
            s.put(s.door, y, 0, None)
        return s.spot('in', s.door, 1, 0, 'south')

    def fire(s, x, z, front, wide=1, top=None, mantel=True):
        """A fireplace whose middle stands here, with its chimney up to the ceiling; it looks to `front`."""
        dx, dz = STEP[front]; ax, az = (0, 1) if dx else (1, 0); top = s.sy - 2 if top is None else top
        for k in range(-wide, wide + 1):
            s.fill(x + ax * k, 1, z + az * k, x + ax * k, top, z + az * k, 'minecraft:bricks')
            if mantel:
                s.put(x + ax * k + dx, 3, z + az * k + dz, h('mantel', facing=front))
        s.put(x, 1, z, h('hearth', facing=front, lit='true'))
        b = (x - dx, z - dz)
        if 0 <= b[0] < s.sx and 0 <= b[1] < s.sz:
            s.put(b[0], 1, b[1], 'minecraft:bricks')
        return s

    def sleeps(s, x, z, to, colour='{cloth}', n=1):
        """A bed of so many side by side, its foot here, with the headboard of those who dream."""
        dx, dz = STEP[to]; ax, az = (0, 1) if dx else (1, 0)
        for k in range(n):
            a, b = x + ax * k, z + az * k
            s.put(a, 1, b, h('bed', facing=to, part='foot', color=colour)); s.put(a + dx, 1, b + dz, h('bed', facing=to, part='head', color=colour))
            s.put(a + dx * 2, 1, b + dz * 2, f'{HEAD}[facing={OPP[to]},lit=false]')
        return s

    def books(s, x0, z0, x1, z1, y0=1, y1=3):
        return s.fill(x0, y0, z0, x1, y1, z1, 'minecraft:bookshelf')

    def pane(s, x0, y0, z0, x1, y1, z1, front=None, drape=(), open=True):
        """A window of any size in a wall, with curtains at the columns named."""
        s.fill(x0, y0, z0, x1, y1, z1, PANE)
        if front:
            dx, dz = STEP[front]
            for a in drape:
                for y in range(y0, y1 + 1):
                    x, z = (x0 + dx, a) if dx else (a, z0 + dz)
                    if s.free(x, y, z):
                        s.put(x, y, z, h('curtain', facing=front, color='{drape}', open=str(open).lower()))
        return s

    def candles(s, x, y, z, n=3):
        return s.put(x, y, z, f'minecraft:candle[candles={n},lit=true]')

    def hung(s, x, z, y, drop):
        """A chandelier on a chain from the ceiling."""
        for k in range(drop):
            s.put(x, y - k, z, 'minecraft:chain[axis=y]')
        return s.put(x, y - drop, z, h('chandelier', lit='true'))

    def over(s, x0, z0, x1, z1, y, spec=FLOOR):
        return s.fill(x0, y, z0, x1, y, z1, spec)

    def rail(s, pts, y):
        for x, z in pts:
            s.put(x, y, z, '{fence}')
        return s

    def drape(s, x, z, front, y0, y1, open=True):
        return s.fill(x, y0, z, x, y1, z, h('curtain', facing=front, color='{drape}', open=str(open).lower()))

    def shelves(s, x0, z0, x1, z1, y0, y1):
        """Books with the wood of the room above and below them."""
        s.books(x0, z0, x1, z1, y0, y1)
        return s

FENCE_, STAIR = '{fence}', '{stairs}'

# ================================================================================================ the room: nine by nine by five
r = Own('number_room', 11, 7, 11)
r.shell(); r.enter()
r.rug(4, 1, 6, 7)
# straight on the window, as wide as the wall allows, with a seat under it; and behind it the thirteenth hour
r.pane(3, 2, 10, 7, 4, 10); r.drape(2, 9, 'north', 2, 4); r.drape(8, 9, 'north', 2, 4); r.bench(3, 9, 7, 9, 'north')
# on the one side the fire, and what stands round it
r.fire(1, 5, 'east'); r.candles(2, 4, 4); r.put(2, 4, 6, h('radio', facing='east')); r.put(2, 4, 5, h('clock', facing='east'))
r.chair(3, 3, 'south', plaid=True); r.chair(3, 7, 'north'); r.table(3, 5, h('tea_set', facing='east', full='true'))
r.books(1, 7, 1, 8, 1, 4); r.plant(1, 9); r.plant(1, 3)
# on the other the bed
r.sleeps(7, 4, 'east', n=2); r.nightstand(9, 3, 'west'); r.nightstand(9, 6, 'west'); r.picture(9, 4, 'west', 11, y=4); r.picture(9, 5, 'west', 5, y=4)
r.dresser(9, 7, 'west', h('suitcase_small', facing='west')); r.plant(9, 9); r.put(9, 1, 8, h('radiator', facing='west'))
# by the door
r.wardrobe(1, 1, 'south'); r.dresser(2, 1, 'south', 'minecraft:potted_fern'); r.tall('coat_rack', 3, 1, 'south'); r.put(7, 1, 1, h('umbrella_stand', facing='south')); r.dresser(8, 1, 'south', h('table_lamp', facing='south', color='{shade}', lit='true')); r.put(8, 3, 1, h('mirror', facing='south'))
r.case(9, 1, 'large', 'south'); r.put(9, 2, 1, h('suitcase_medium', facing='south')); r.put(2, 3, 1, h('picture', facing='south', picture=2))
r.sconce(4, 1, 'south'); r.sconce(6, 1, 'south'); r.chandelier(5, 5)
r.trims()

# ================================================================================================ the suite: seventeen by seventeen by seven
r = Own('number_suite', 19, 9, 19)
r.shell(); r.enter()
r.fill(1, 0, 1, 17, 0, 17, '{ballroom}'); r.fill(13, 0, 11, 17, 0, 17, FLOOR); r.fill(1, 0, 1, 6, 0, 9, FLOOR); r.fill(13, 0, 1, 17, 0, 9, FLOOR)
r.rug(8, 1, 10, 12)
# at the end of the carpet a window from the floor nearly to the ceiling, and two chairs before it
r.pane(6, 1, 18, 12, 6, 18); r.drape(6, 17, 'north', 1, 6); r.drape(12, 17, 'north', 1, 6)
r.chair(8, 16, 'south'); r.chair(10, 16, 'south', plaid=True); r.table(9, 16, h('table_lamp', facing='north', color='{shade}', lit='true'))
# the bath, behind a wall of its own
r.fill(1, 1, 11, 5, 7, 11, PAPER2); r.fill(1, 1, 11, 5, 1, 11, PANEL); r.fill(5, 1, 11, 5, 7, 17, PAPER2); r.fill(5, 1, 11, 5, 1, 17, PANEL); r.fill(1, 0, 12, 4, 0, 17, '{tile}'); r.fill(5, 0, 14, 5, 0, 14, '{tile}')
r.fill(0, 1, 12, 0, 2, 17, '{tile}'); r.fill(1, 1, 18, 4, 2, 18, '{tile}'); r.fill(5, 1, 14, 5, 2, 14, None)
r.put(5, 1, 14, h('portiere', facing='east', half='lower', color='{cloth}')); r.put(5, 2, 14, h('portiere', facing='east', half='upper', color='{cloth}'))
r.wide('bath', 1, 15, 'east'); r.put(1, 1, 13, h('basin', facing='east')); r.put(1, 3, 13, h('mirror', facing='east')); r.pane(1, 3, 18, 4, 5, 18); r.plant(1, 17); r.put(4, 1, 17, h('radiator', facing='north')); r.linen(1, 1, 12, 'south'); r.linen(1, 2, 12, 'south', own=True); r.linen(2, 1, 12, 'south')
r.sconce(1, 14, 'east', y=4); r.put(3, 6, 15, h('chandelier', lit='true')) ; r.put(3, 7, 15, 'minecraft:chain[axis=y]')
# where one sleeps: an alcove between two columns, with curtains to draw
for x, z in ((13, 11), (13, 17)):
    r.fill(x, 1, z, x, 7, z, h('column', axis='y'))
r.fill(13, 7, 12, 13, 7, 16, h('gilt', axis='z')); r.fill(13, 7, 11, 17, 7, 11, h('gilt', axis='x'))
for z in (12, 16):
    r.fill(13, 1, z, 13, 6, z, None); r.drape(13, z, 'west', 1, 6)
r.sleeps(15, 14, 'east', n=2); r.nightstand(17, 13, 'west'); r.nightstand(17, 16, 'west'); r.picture(17, 14, 'west', 11, y=4); r.picture(17, 15, 'west', 5, y=4)
r.rug(14, 13, 14, 16); r.wardrobe(15, 17, 'north'); r.wardrobe(16, 17, 'north'); r.dresser(17, 17, 'north', 'minecraft:potted_azalea_bush'); r.dresser(16, 12, 'south', h('table_lamp', facing='south', color='{shade}', lit='true')); r.put(16, 3, 12, h('mirror', facing='south')); r.fill(14, 1, 11, 17, 6, 11, PAPER2); r.fill(14, 1, 11, 17, 1, 11, PANEL)
r.put(15, 6, 15, h('chandelier', lit='true')); r.put(15, 7, 15, 'minecraft:chain[axis=y]')
# the fire with the books on either side of it, and a company of chairs
r.fire(17, 5, 'west'); r.candles(16, 4, 4); r.candles(16, 4, 6, 2); r.put(16, 4, 5, h('clock', facing='west'))
for z in (2, 3, 7, 8):
    r.books(17, z, 17, z, 1, 5)
r.rug(12, 3, 14, 7); r.bench(12, 2, 14, 2, 'south'); r.bench(12, 8, 14, 8, 'north'); r.chair(15, 3, 'south', plaid=True); r.chair(15, 7, 'north', plaid=True)
r.table(15, 5, h('tea_set', facing='west', full='true')); r.plant(17, 1); r.plant(17, 9); r.dresser(16, 10, 'north', h('radio', facing='north')); r.dresser(15, 10, 'north', 'minecraft:potted_fern'); r.picture(14, 10, 'north', 8, y=4)
# the table to dine at, under a light of its own, by a window
r.pane(0, 2, 3, 0, 5, 7); r.drape(1, 2, 'east', 2, 5); r.drape(1, 8, 'east', 2, 5)
for z in (4, 5, 6):
    r.table(4, z)
r.put(4, 2, 5, 'minecraft:candle[candles=4,lit=true]'); r.put(4, 2, 4, h('tea_set', facing='west', full='true'))
for z in (4, 6):
    r.chair(3, z, 'east'); r.chair(5, z, 'west')
r.chair(4, 3, 'south'); r.chair(4, 7, 'north'); r.hung(4, 5, 7, 2)
r.wide('piano', 3, 10, 'north'); r.put(3, 1, 9, h('banquette', facing='north', color='{cloth}')); r.picture(3, 10, 'north', 0, y=4); r.picture(2, 10, 'north', 9, y=4); r.plant(1, 10)
r.dresser(2, 1, 'south', h('table_lamp', facing='south', color='{shade}', lit='true')); r.dresser(3, 1, 'south', 'minecraft:potted_red_tulip'); r.dresser(4, 1, 'south', h('suitcase_small', facing='south')); r.put(3, 4, 1, h('mirror', facing='south')); r.plant(1, 1)
# by the door
r.wardrobe(12, 1, 'south'); r.wardrobe(13, 1, 'south'); r.tall('coat_rack', 11, 1, 'south'); r.put(7, 1, 1, h('umbrella_stand', facing='south')); r.case(6, 1, 'large', 'south'); r.put(6, 2, 1, h('suitcase_medium', facing='south')); r.case(14, 1, 'medium', 'south')
r.sconce(8, 1, 'south', y=4); r.sconce(10, 1, 'south', y=4)
r.hung(9, 5, 7, 2); r.hung(9, 11, 7, 2)
r.sconce(6, 13, 'east', y=4); r.sconce(6, 16, 'east', y=4)
r.trims()

# ================================================================================================ the penthouse: thirty-three by thirty-three by twelve
WATER = 'minecraft:water'
def cherry(r, x, z, y, tall, wide):
    """A cherry tree in flower."""
    for k in range(tall):
        r.put(x, y + k, z, 'minecraft:cherry_log[axis=y]')
    top = y + tall
    for dy, q in ((-2, wide), (-1, wide), (0, wide - 0.6), (1, wide - 1.6)):
        for a in range(-4, 5):
            for b in range(-4, 5):
                if a * a + b * b <= q * q + 0.4 and r.free(x + a, top + dy, z + b) and 0 < x + a < r.sx - 1 and 0 < z + b < r.sz - 1 and top + dy < r.sy - 1:
                    if a * a + b * b > (q - 0.7) ** 2 and (a * 7 + b * 13 + dy * 5) % 3 == 0:
                        continue
                    r.put(x + a, top + dy, z + b, 'minecraft:cherry_leaves[persistent=true]')

r = Own('number_penthouse', 35, 14, 35)
r.shell(); r.enter()
for y in range(6, 13):                                                           # above the panels and the first storey the paper changes
    for a in range(35):
        for x, z in ((a, 0), (a, 34), (0, a), (34, a)):
            r.put(x, y, z, PANEL if y == 7 else h('gilt', axis='x' if z in (0, 34) else 'z') if y == 6 else PAPER2)
r.fill(1, 0, 1, 33, 0, 33, '{ballroom}'); r.fill(25, 0, 8, 33, 0, 24, FLOOR); r.fill(1, 0, 11, 9, 0, 24, FLOOR); r.fill(1, 0, 1, 9, 0, 9, '{tile}'); r.fill(25, 0, 1, 33, 0, 7, FLOOR)
# ---- the second storey: a gallery round the hall on three sides, and the hall under glass
r.over(1, 1, 9, 24, 6); r.over(25, 1, 33, 24, 6); r.over(10, 1, 24, 7, 6)
r.fill(9, 6, 8, 9, 6, 24, h('gilt', axis='z')); r.fill(25, 6, 8, 25, 6, 24, h('gilt', axis='z')); r.fill(9, 6, 7, 25, 6, 7, h('gilt', axis='x')); r.fill(1, 6, 25, 9, 6, 25, h('gilt', axis='x')); r.fill(25, 6, 25, 33, 6, 25, h('gilt', axis='x'))
r.fill(10, 13, 8, 24, 13, 33, GLASS); r.fill(1, 13, 26, 33, 13, 33, GLASS)
for x in (10, 17, 24):
    r.fill(x, 13, 8, x, 13, 33, h('gilt', axis='z'))
for z in (8, 13, 19, 25):
    r.fill(10, 13, z, 24, 13, z, h('gilt', axis='x'))
r.fill(1, 13, 25, 33, 13, 25, h('gilt', axis='x'))
r.rail([(9, z) for z in range(8, 26)] + [(25, z) for z in range(8, 26)] + [(x, 7) for x in range(9, 26) if x not in (11, 12, 22, 23)] + [(x, 25) for x in range(1, 9)] + [(x, 25) for x in range(26, 34)], 7)
# two flights of stairs up to the gallery
for x in (11, 12, 22, 23):
    for k in range(6):
        r.put(x, 1 + k, 13 - k, f'{STAIR}[facing=north,half=bottom]')
        if k:
            r.fill(x, 1, 13 - k, x, k, 13 - k, PANEL)
for z in (13, 8):
    for x in (13, 21):
        r.put(x, 1, z, h('plant', facing='south', half='lower')); r.put(x, 2, z, h('plant', facing='south', half='upper'))
# pillars: between hall and wings, and tall ones towards the garden
for z in (8, 14, 20):
    for x in (9, 25):
        r.fill(x, 1, z, x, 5, z, h('column', axis='y'))
for x in (10, 14, 20, 24):
    r.fill(x, 1, 25, x, 12, 25, h('column', axis='y'))
for x in (9, 25):
    r.fill(x, 1, 25, x, 5, 25, h('column', axis='y')); r.fill(x, 8, 25, x, 12, 25, h('column', axis='y')); r.fill(x, 8, 8, x, 12, 8, h('column', axis='y')); r.fill(x, 8, 16, x, 12, 16, h('column', axis='y'))
# ---- the way in: carpet to the garden, and what one leaves by the door
r.rug(16, 1, 18, 24, colour='red')
r.tall('coat_rack', 14, 1, 'south'); r.tall('coat_rack', 20, 1, 'south'); r.put(15, 1, 1, h('umbrella_stand', facing='south')); r.dresser(12, 1, 'south', h('table_lamp', facing='south', color='{shade}', lit='true')); r.dresser(22, 1, 'south', h('table_lamp', facing='south', color='{shade}', lit='true'))
r.put(12, 3, 1, h('mirror', facing='south')); r.put(22, 3, 1, h('mirror', facing='south')); r.bench(10, 3, 10, 5, 'east'); r.bench(24, 3, 24, 5, 'west'); r.case(21, 1, 'large', 'south'); r.put(21, 2, 1, h('suitcase_medium', facing='south')); r.case(13, 1, 'medium', 'south')
r.sconce(16, 1, 'south', y=4); r.sconce(18, 1, 'south', y=4); r.put(17, 5, 4, h('chandelier', lit='true')); r.put(12, 5, 4, h('chandelier', lit='true')); r.put(22, 5, 4, h('chandelier', lit='true'))
# ---- the hall: light on long chains, and a ring of seats about a tree in a tub on either side of the carpet
for x, z, d in ((17, 13, 4), (17, 19, 4), (12, 16, 5), (22, 16, 5), (12, 22, 3), (22, 22, 3)):
    r.hung(x, z, 12, d)
for cx in (13, 21):
    r.put(cx, 1, 19, h('plant', facing='south', half='lower')); r.put(cx, 2, 19, h('plant', facing='south', half='upper'))
    r.bench(cx - 1, 18, cx + 1, 18, 'north'); r.bench(cx - 1, 20, cx + 1, 20, 'south'); r.put(cx - 1, 1, 19, h('banquette', facing='west', color='{cloth}')); r.put(cx + 1, 1, 19, h('banquette', facing='east', color='{cloth}'))
r.table(20, 23, 'dreamrift:music_box'); r.table(14, 23, h('tea_set', facing='north', full='true')); r.chair(13, 23, 'east'); r.chair(21, 23, 'west')
# ---- to the left: books from floor to ceiling, and a fire one can sit round with eight
r.fire(33, 16, 'west', wide=2, top=5)
for z in list(range(9, 14)) + list(range(19, 24)):
    r.books(33, z, 33, z, 1, 5)
r.candles(32, 4, 14); r.candles(32, 4, 18, 2); r.put(32, 4, 16, h('clock', facing='west')); r.put(32, 4, 15, h('radio', facing='west'))
r.rug(28, 14, 30, 18); r.chair(31, 13, 'south', plaid=True); r.chair(31, 19, 'north', plaid=True); r.bench(27, 14, 27, 18, 'east'); r.table(31, 16, h('tea_set', facing='west', full='true')); r.chair(28, 12, 'south'); r.chair(30, 12, 'south'); r.chair(28, 20, 'north'); r.chair(30, 20, 'north')
r.books(26, 8, 32, 8, 1, 4); r.plant(33, 8); r.plant(33, 24)
r.table(29, 23); r.table(30, 23, h('table_lamp', facing='north', color='{shade}', lit='true')); r.chair(29, 24, 'north'); r.put(29, 2, 23, 'minecraft:candle[candles=1,lit=true]'); r.put(26, 1, 23, 'minecraft:lectern[facing=west]')
r.wide('piano', 28, 9, 'south'); r.put(28, 1, 10, h('banquette', facing='south', color='{cloth}')); r.put(29, 5, 16, h('chandelier', lit='true')); r.put(29, 5, 11, h('chandelier', lit='true')); r.put(29, 5, 22, h('chandelier', lit='true'))
# a room to change in, by the door
r.fill(26, 1, 7, 33, 5, 7, PAPER); r.fill(26, 1, 7, 33, 1, 7, PANEL)
for z in (2, 3, 4, 5):
    r.wardrobe(33, z, 'west')
r.dresser(28, 6, 'north', h('table_lamp', facing='north', color='{shade}', lit='true')); r.put(28, 3, 6, h('mirror', facing='north')); r.dresser(29, 6, 'north', h('suitcase_small', facing='north')); r.dresser(30, 6, 'north'); r.linen(32, 1, 6, 'north'); r.linen(32, 2, 6, 'north', own=True); r.linen(31, 1, 6, 'north'); r.wardrobe(29, 1, 'south'); r.wardrobe(30, 1, 'south'); r.wardrobe(31, 1, 'south'); r.put(33, 1, 1, h('suitcase_large', facing='west')); r.put(29, 5, 4, h('chandelier', lit='true')); r.rug(28, 3, 31, 4)
# ---- to the right: a kitchen, a table for ten, and a room to keep things in
for z in range(2, 9):
    r.put(1, 1, z, h('counter_{wood}', facing='east'))
r.put(1, 1, 3, 'minecraft:smoker[facing=east]'); r.put(1, 1, 5, 'minecraft:furnace[facing=east]'); r.put(1, 1, 6, 'minecraft:furnace[facing=east]'); r.put(1, 1, 8, 'minecraft:crafting_table'); r.put(1, 1, 7, 'minecraft:water_cauldron[level=3]'); r.put(1, 2, 2, h('tea_set', facing='east', full='true')); r.put(1, 2, 4, 'minecraft:cake')
for x in (3, 4, 5):
    r.put(x, 1, 1, 'minecraft:barrel[facing=south]')
r.put(3, 2, 1, 'minecraft:barrel[facing=south]'); r.put(4, 2, 1, 'minecraft:potted_red_mushroom'); r.put(6, 1, 1, h('basin', facing='south')); r.put(7, 1, 1, h('counter_{wood}', facing='south')); r.put(7, 2, 1, 'minecraft:potted_dandelion'); r.fill(4, 1, 5, 6, 1, 5, h('counter_{wood}', facing='north')); r.put(5, 2, 5, h('table_lamp', facing='north', color='{shade}', lit='true'))
r.pane(0, 2, 3, 0, 5, 7); r.put(5, 5, 4, h('chandelier', lit='true'))
r.fill(1, 1, 10, 6, 5, 10, PAPER); r.fill(1, 1, 10, 6, 1, 10, PANEL)
for z in range(13, 19):
    r.table(4, z)
for z in (13, 15, 17):
    r.chair(3, z + (1 if z == 17 else 0), 'east'); r.chair(5, z + (1 if z == 17 else 0), 'west')
r.chair(4, 12, 'south'); r.chair(4, 19, 'north'); r.put(4, 2, 14, 'minecraft:candle[candles=4,lit=true]'); r.put(4, 2, 17, 'minecraft:candle[candles=4,lit=true]'); r.put(4, 2, 15, h('tea_set', facing='west', full='true')); r.put(4, 2, 16, 'minecraft:potted_pink_tulip')
r.pane(0, 2, 13, 0, 5, 18); r.drape(1, 12, 'east', 2, 5); r.drape(1, 19, 'east', 2, 5); r.dresser(2, 11, 'south', 'minecraft:potted_fern'); r.dresser(3, 11, 'south', h('table_lamp', facing='south', color='{shade}', lit='true')); r.dresser(4, 11, 'south', h('suitcase_small', facing='south')); r.put(3, 3, 11, h('picture', facing='south', picture=9)); r.put(4, 5, 14, h('chandelier', lit='true')); r.put(4, 5, 17, h('chandelier', lit='true')); r.plant(1, 11)
r.fill(1, 1, 21, 6, 5, 21, PAPER); r.fill(1, 1, 21, 6, 1, 21, PANEL)
for y in (1, 2):
    r.put(1, y, 22, 'minecraft:chest[facing=east,type=right]'); r.put(1, y, 23, 'minecraft:chest[facing=east,type=left]')
    r.put(3, y, 24, 'minecraft:barrel[facing=north]'); r.put(4, y, 24, 'minecraft:barrel[facing=north]'); r.put(5, y, 24, 'minecraft:barrel[facing=north]')
r.put(1, 1, 24, h('suitcase_large', facing='east')); r.sconce(3, 22, 'south'); r.sconce(5, 22, 'south')
# ---- upstairs to the left: where one sleeps
r.fill(26, 7, 9, 33, 12, 9, PAPER); r.fill(26, 7, 9, 33, 7, 9, PANEL); r.fill(29, 7, 9, 30, 8, 9, None); r.fill(26, 6, 1, 33, 6, 8, '{tile}')
r.pane(34, 8, 13, 34, 11, 21); r.drape(33, 12, 'west', 8, 11); r.drape(33, 22, 'west', 8, 11)
for z in (16, 17, 18):
    r.put(30, 7, z, h('bed', facing='east', part='foot', color='{cloth}')); r.put(31, 7, z, h('bed', facing='east', part='head', color='{cloth}')); r.put(32, 7, z, f'{HEAD}[facing=west,lit=false]')
for z in (15, 19):
    r.nightstand(31, z, 'west', y=7)
r.rug(27, 15, 28, 19, y=7); r.rug(29, 15, 29, 19, y=7)
r.tall('wardrobe', 33, 10, 'west', y=7); r.tall('wardrobe', 33, 11, 'west', y=7); r.put(33, 7, 23, h('dresser', facing='west')); r.put(33, 8, 23, 'minecraft:potted_azalea_bush'); r.put(33, 7, 24, h('dresser', facing='west')); r.put(33, 8, 24, h('table_lamp', facing='west', color='{shade}', lit='true')); r.chair(28, 23, 'south', y=7); r.chair(30, 23, 'south', y=7, plaid=True); r.put(29, 7, 23, h('table')); r.put(29, 8, 23, h('tea_set', facing='north', full='true'))
r.put(27, 7, 10, h('dresser', facing='south')); r.put(27, 8, 10, h('table_lamp', facing='south', color='{shade}', lit='true')); r.put(27, 9, 10, h('mirror', facing='south')); r.put(32, 7, 10, h('dresser', facing='south')); r.hung(29, 13, 12, 1); r.hung(29, 20, 12, 1)
r.picture(28, 10, 'south', 11, y=10); r.picture(31, 10, 'south', 5, y=10)
# and a bath with a view, over the way in
r.fill(33, 7, 1, 33, 8, 8, None); r.put(32, 7, 3, h('bath', facing='west', part='left')); r.put(32, 7, 4, h('bath', facing='west', part='right')) ; r.pane(34, 8, 2, 34, 11, 6); r.put(28, 7, 8, h('basin', facing='north')); r.put(27, 7, 8, h('basin', facing='north')); r.put(28, 9, 8, h('mirror', facing='north')); r.put(27, 9, 8, h('mirror', facing='north')); r.put(33, 7, 8, h('linen', facing='west', color='white')); r.put(33, 8, 8, h('linen', facing='west', color='{linen}')); r.put(32, 7, 8, h('linen', facing='north', color='white')); r.tall('plant', 33, 1, 'west', y=7); r.put(30, 7, 1, h('radiator', facing='south')); r.put(28, 7, 1, h('banquette', facing='south', color='white')); r.put(29, 7, 1, h('banquette', facing='south', color='white')); r.hung(30, 4, 12, 1)
r.fill(26, 7, 1, 26, 12, 8, PAPER); r.fill(26, 7, 1, 26, 7, 8, PANEL); r.fill(26, 7, 4, 26, 8, 5, None)
# ---- upstairs to the right: a study among books, and beds for those who stay the night
r.fill(1, 7, 10, 8, 12, 10, PAPER); r.fill(1, 7, 10, 8, 7, 10, PANEL); r.fill(4, 7, 10, 5, 8, 10, None)
for z in range(1, 10):
    r.books(1, z, 1, z, 7, 10)
for x in range(2, 9):
    r.books(x, 1, x, 1, 7, 10)
r.rug(3, 6, 7, 8, y=7); r.put(4, 7, 4, h('table')); r.put(5, 7, 4, h('table')); r.put(4, 8, 4, h('table_lamp', facing='south', color='{shade}', lit='true')); r.put(5, 8, 4, 'minecraft:candle[candles=2,lit=true]'); r.chair(4, 5, 'north', y=7); r.put(7, 7, 4, 'minecraft:lectern[facing=west]'); r.put(8, 7, 2, 'minecraft:cartography_table')
r.put(7, 9, 9, h('clock', facing='north')); r.hung(5, 5, 12, 1)
for z in (13, 17, 21):
    r.put(3, 7, z, h('bed', facing='west', part='foot', color='{cloth}')); r.put(2, 7, z, h('bed', facing='west', part='head', color='{cloth}')); r.put(1, 7, z, f'{HEAD}[facing=east,lit=false]'); r.nightstand(1, z + 1, 'east', y=7)
r.pane(0, 9, 12, 0, 11, 15); r.pane(0, 9, 19, 0, 11, 22); r.tall('wardrobe', 1, 11, 'east', y=7); r.tall('wardrobe', 1, 24, 'east', y=7); r.put(2, 7, 24, h('dresser', facing='north')); r.put(2, 8, 24, 'minecraft:potted_oxeye_daisy'); r.rug(5, 12, 7, 23, y=7); r.hung(6, 14, 12, 1); r.hung(6, 21, 12, 1); r.put(8, 7, 11, h('armchair', facing='south', color='{cloth}', plaid='true'))
# ---- over the way in: seats at the rail
r.put(15, 7, 5, h('armchair', facing='south', color='{cloth}', plaid='false')); r.put(19, 7, 5, h('armchair', facing='south', color='{cloth}', plaid='true')); r.put(17, 7, 5, h('table')); r.put(17, 8, 5, h('tea_set', facing='south', full='true')); r.fill(13, 7, 1, 21, 7, 1, h('banquette', facing='south', color='{cloth}'))
for x, n in ((12, 0), (15, 2), (19, 8), (22, 9)):
    r.picture(x, 1, 'south', n, y=10)
r.sconce(14, 1, 'south', y=10); r.sconce(17, 1, 'south', y=10); r.sconce(20, 1, 'south', y=10); r.tall('plant', 10, 1, 'south', y=7); r.tall('plant', 24, 1, 'south', y=7)
# ---- behind it all the garden, under glass on three sides
r.pane(1, 1, 34, 33, 12, 34); r.pane(0, 1, 27, 0, 12, 33); r.pane(34, 1, 27, 34, 12, 33)
for x in (6, 12, 22, 28):
    r.fill(x, 1, 34, x, 12, 34, h('column', axis='y'))
r.fill(1, 0, 26, 33, 0, 33, 'minecraft:grass_block[snowy=false]'); r.fill(16, 0, 25, 18, 0, 33, H + 'tiles'); r.fill(1, 0, 26, 33, 0, 26, H + 'tiles'); r.fill(12, 0, 32, 22, 0, 33, H + 'tiles')
cherry(r, 7, 30, 1, 7, 3.4); cherry(r, 27, 30, 1, 8, 3.6)
# water with lilies on either side of the path
for x0, x1 in ((11, 14), (20, 23)):
    r.fill(x0, 0, 28, x1, 0, 30, WATER); r.put(x0 + 1, 1, 29, 'minecraft:lily_pad'); r.put(x1, 1, 28, 'minecraft:lily_pad')
    r.put(x0 - 1, 1, 28, 'minecraft:fern'); r.put(x1 + 1, 1, 30, 'minecraft:fern')
# beds of earth to grow things in
for x0, crop in ((1, 'minecraft:wheat[age=7]'), (30, 'minecraft:carrots[age=5]')):
    r.fill(x0, 0, 27, x0 + 3, 0, 33, 'minecraft:farmland[moisture=7]'); r.fill(x0 + (3 if x0 == 1 else 0), 0, 27, x0 + (3 if x0 == 1 else 0), 0, 33, WATER)
    for x in range(x0, x0 + 4):
        for z in range(27, 34):
            if 'farmland' in r.g[x, 0, z]:
                r.put(x, 1, z, crop if (z < 30) == (x0 == 1) else 'minecraft:potatoes[age=7]' if x0 == 1 else 'minecraft:beetroots[age=3]')
r.fill(12, 0, 30, 14, 0, 30, WATER)
for x, z, f in ((9, 28, 'minecraft:pink_tulip'), (10, 31, 'minecraft:allium'), (6, 28, 'minecraft:azure_bluet'), (9, 32, 'minecraft:oxeye_daisy'), (25, 28, 'minecraft:lily_of_the_valley'), (24, 31, 'minecraft:cornflower'), (28, 28, 'minecraft:white_tulip'), (25, 32, 'minecraft:poppy'), (8, 33, 'minecraft:fern'),
                (26, 33, 'minecraft:fern'), (5, 33, 'minecraft:peony[half=lower]'), (29, 33, 'minecraft:lilac[half=lower]')):
    if r.free(x, 1, z):
        r.put(x, 1, z, f)
        if 'half=lower' in f:
            r.put(x, 2, z, f.replace('lower', 'upper'))
r.bench(16, 32, 18, 32, 'south'); r.chair(14, 32, 'south', plaid=True); r.chair(20, 32, 'south', plaid=True); r.table(15, 32, h('tea_set', facing='south', full='true')); r.table(19, 32, h('table_lamp', facing='south', color='{shade}', lit='true'))
for x in (10, 14, 20, 24):                                                       # ivy goes up the pillars, and lanterns stand by the path
    for y in range(1, 9 + x % 3):
        if r.free(x, y, 26):
            r.put(x, y, 26, h('ivy', facing='south'))
for x, z in ((15, 27), (19, 27), (15, 30), (19, 30)):
    r.put(x, 1, z, FENCE_); r.put(x, 2, z, 'minecraft:lantern[hanging=false]')
r.keep |= {(x, y, 24) for x in range(9, 26) for y in (5, 7)}                    # (the tall pillars have no seam half way up)
r.trims(top=5, z1=24); r.trims(y0=7, top=12, z1=24)

# ================================================================================================ decors
CEILING = H + 'ceiling'
DECORS = {
    'own_navy': decor('damask_blue', 'stripe_blue', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'red', 'blue', ceiling=CEILING, linen='blue'),
    'own_garnet': decor('damask_red', 'stripe_red', 'mahogany', 'mahogany', 'parquet_dark', 'blue', 'blue', 'red', ceiling=CEILING, linen='red'),
    'own_moss': decor('moth_green', 'stripe_green', 'walnut', 'walnut', 'parquet_light', 'green', 'orange', 'green', ceiling=CEILING, linen='green', tile=H + 'tiles_green'),
    'own_cream': decor('sprig_yellow', 'stripe_white', 'cream', 'mahogany', 'parquet_light', 'red', 'red', 'orange', ceiling=CEILING, linen='red'),
}

if __name__ == '__main__':
    for n, r in OWN.items():
        d = r.data()
        print(n, d['size'], len(r.g), 'blocks', len(d['palette']), 'kinds')
