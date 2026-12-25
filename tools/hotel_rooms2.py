# The rooms of the floors 21 to 60, read by hotel_rooms.py in its names: the linen floor, the flooded one, the one that is upside down, the winter garden. Many of them are rooms of the
# floors below, as they are when sheets have been hung in them, when the water stands under their ceiling, when they have been turned over, when they have been let grow.
import copy, math, re
F3, F4, F5, F6 = (21, 30), (31, 40), (41, 50), (51, 60)
WET = H + 'high_water'

def again(src, name, numbers, weight=None, drop=(), **kw):
    """The same room under another name. drop: spots it does without; kw: what else its plan says, None takes away."""
    a = ROOMS[src]
    r = R(name, a.sx, a.sy, a.sz)
    r.meta = dict(a.meta); r.meta['numbers'] = list(numbers)
    if weight:
        r.meta['weight'] = weight
    for k in ('behind', 'mood', 'kind'):
        if k in kw:
            r.meta[k] = kw.pop(k)
    r.args = copy.deepcopy(a.args); r.args.update(kw); r.args = {k: v for k, v in r.args.items() if v is not None}
    r.g, r.keep, r.carpets, r.track = dict(a.g), set(a.keep), dict(a.carpets), copy.deepcopy(a.track)
    r.spots = [list(q) for q in a.spots if q[0] not in drop]
    return r

def parts(spec):
    """Name and states of a block as it is written in a plan."""
    m = re.match(r'([^\[]+)(?:\[(.*)\])?$', spec)
    return m.group(1), dict(kv.split('=') for kv in m.group(2).split(',')) if m.group(2) else {}
def whole(name, st):
    return name + ('[' + ','.join(f'{k}={v}' for k, v in st.items()) + ']' if st else '')
def _h(x, y, z, s=0):
    """A number from 0 to 1 that belongs to a place."""
    n = (x * 374761393 + y * 668265263 + z * 2147483647 + s * 1274126177) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65536.0
def _field(x, z, s, step=3.0):
    """The same, but growing slowly from place to place."""
    a, b = x / step, z / step
    i, j = math.floor(a), math.floor(b)
    u, v = a - i, b - j
    u, v = u * u * (3 - 2 * u), v * v * (3 - 2 * v)
    q = lambda k, l: _h(i + k, 0, j + l, s)
    return (q(0, 0) * (1 - u) + q(1, 0) * u) * (1 - v) + (q(0, 1) * (1 - u) + q(1, 1) * u) * v

# ================================================================================================ sheets
def hang(r, z, x0, x1, y1=3, colour='{sheet}'):
    """A line from left to right and the sheets on it, down to the floor or to what stands under them."""
    for x in range(min(x0, x1), max(x0, x1) + 1):
        for y in range(y1, 0, -1):
            if not r.free(x, y, z) and not any(k in r.g[x, y, z] for k in ('skirting', 'cornice', 'runner_')):
                break
            r.put(x, y, z, h('sheet', facing='north', color=colour))
    return r

def hang_along(r, x, z0, z1, y1=3, colour='{sheet}'):
    """A line that runs away from one who comes in."""
    for z in range(min(z0, z1), max(z0, z1) + 1):
        for y in range(y1, 0, -1):
            if not r.free(x, y, z) and not any(k in r.g[x, y, z] for k in ('skirting', 'cornice', 'runner_')):
                break
            r.put(x, y, z, h('sheet', facing='east', color=colour))
    return r

def basket(r, x, z, y=1):
    """Folded linen, as much as two arms can carry."""
    return r.put(x, y, z, 'minecraft:barrel[facing=up]').put(x, y + 1, z, H + 'suitcase_small[facing=south]') if False else r.put(x, y, z, '{linen}')

r = near('linen_hall', 17, 6, 21, 3, 13, numbers=F3, part='plain', behind='hotel.behind.linen', weight=14, staff=['bellhop', 'matron'], air='linen')
r.shell(paper=PAPER2); r.way_in(3)
for z, x0, x1 in ((4, 1, 11), (8, 5, 15), (12, 1, 11), (16, 5, 15)):
    hang(r, z, x0, x1)
hang_along(r, 8, 5, 7); hang_along(r, 11, 9, 11); hang_along(r, 5, 13, 15); hang_along(r, 9, 17, 19)
r.bed(14, 5, 'east'); r.nightstand(15, 4, 'west'); r.bed(2, 10, 'west'); r.nightstand(1, 9, 'east')
for x, z, y in ((1, 5, 1), (2, 5, 1), (1, 5, 2), (15, 13, 1), (15, 14, 1), (15, 13, 2), (1, 17, 1), (1, 18, 1), (2, 18, 1)):
    r.put(x, y, z, '{linen}' if (x + z) % 2 else 'minecraft:white_wool')
r.put(15, 1, 11, h('radiator', facing='west')); r.put(1, 1, 13, h('radiator', facing='east')); r.put(1, 1, 14, h('radiator', facing='east')); r.dresser(15, 18, 'west'); r.wardrobe(1, 19, 'east'); r.put(12, 1, 1, h('basin', facing='south'))
for x, z in ((4, 2), (12, 2), (4, 6), (12, 6), (4, 10), (13, 10), (4, 14), (12, 14), (4, 18), (12, 18)):
    r.chandelier(x, z)
r.spot('shade', 2, 1, 9, 'south', '10,1,9'); r.spot('shade', 13, 1, 13, 'south', '6,1,13'); r.spot('shade', 6, 1, 17, 'south', '12,1,17')
r.trims(skirt=False)

r = near('linen_wash', 14, 6, 15, 4, 10, numbers=F3, part='plain,key', behind='hotel.behind.water', weight=11, staff=['bellhop', 'matron'], air='tiles')
r.shell(paper=PAPER2, panel='{tile}', floor='{tile}'); r.way_in(4)
for z in (3, 5, 7):
    r.put(1, 1, z, h('basin', facing='east')); r.put(1, 3, z, h('mirror', facing='east'))
r.wide('bath', 12, 3, 'west'); r.wide('bath', 12, 7, 'west')
hang(r, 5, 9, 12); hang(r, 9, 2, 9); hang(r, 11, 5, 12)
for x, z, y in ((1, 10, 1), (1, 11, 1), (2, 11, 1), (1, 11, 2), (12, 12, 1), (12, 13, 1), (11, 13, 1)):
    r.put(x, y, z, 'minecraft:white_wool' if (x + z + y) % 2 else '{linen}')
r.dresser(1, 13, 'east', h('table_lamp', facing='east', color='{shade}', lit='true')); r.nightstand(4, 13, 'north', lamp=False); r.put(6, 1, 13, h('radiator', facing='north')); r.put(7, 1, 13, h('radiator', facing='north')); r.put(8, 1, 1, 'minecraft:barrel[facing=up]'); r.put(9, 1, 1, 'minecraft:barrel[facing=up]'); r.put(8, 2, 1, '{linen}')
r.chandelier(5, 4); r.chandelier(9, 4); r.chandelier(5, 11); r.chandelier(10, 9); r.sconce(6, 1, 'south'); r.sconce(4, 13, 'north'); r.window(0, 9, 0, 10, front='east', drape=False)
r.spot('shade', 3, 1, 10, 'south', '8,1,10'); r.trims(skirt=False)

r = near('linen_ward', 13, 6, 21, 6, 6, numbers=F3, part='plain,key', behind='hotel.behind.linen', weight=12, staff=['matron', 'matron', 'bellhop'], air='linen')
r.runner(cells((6, 1, 6, 19)))
for i, z in enumerate((3, 7, 11, 15)):                                           # a ward: four beds a side, sheets between them
    r.bed(2, z, 'west'); r.nightstand(1, z + 1, 'east', lamp=i % 2 == 0); r.bed(10, z, 'east'); r.nightstand(11, z + 1, 'west', lamp=i % 2 == 1)
    if i < 3:
        hang(r, z + 2, 1, 4); hang(r, z + 2, 8, 11)
hang_along(r, 4, 6, 8); hang_along(r, 8, 10, 12)
r.wardrobe(1, 18, 'east'); r.dresser(11, 18, 'west'); r.put(11, 1, 19, '{linen}'); r.put(11, 2, 19, 'minecraft:white_wool'); r.put(1, 1, 1, '{linen}'); r.picture(1, 3, 'east', 4); r.picture(11, 11, 'west', 9)
for z in (3, 9, 15):
    r.chandelier(6, z)
r.sconce(4, 1, 'south'); r.sconce(8, 19, 'north'); r.window(9, 20, 10, 20, front='north', drape=False); r.spot('shade', 3, 1, 8, 'east', '3,1,6'); r.trims()

r = near('linen_drying', 11, 7, 20, 5, 5, numbers=F3, part='plain', behind='hotel.behind.linen', weight=12, staff=['bellhop', 'cart', 'matron'], air='linen')
r.shell(paper=PAPER2); r.way_in(5); r.runner(cells((5, 1, 5, 18)))
hang_along(r, 3, 2, 17, y1=4); hang_along(r, 7, 2, 17, y1=4)
for z in (4, 9, 14):
    r.chandelier(5, z); r.sconce(1, z, 'east', y=4); r.sconce(9, z + 1, 'west', y=4)
r.bed(2, 12, 'south'); r.put(1, 1, 5, '{linen}'); r.put(1, 1, 6, 'minecraft:white_wool'); r.put(1, 2, 6, '{linen}'); r.dresser(1, 17, 'east'); r.nightstand(9, 3, 'west', lamp=False); r.put(9, 1, 11, h('radiator', facing='west')); r.put(9, 1, 12, h('radiator', facing='west')); r.wardrobe(9, 17, 'west'); r.put(9, 1, 7, '{linen}')
r.spot('shade', 2, 1, 3, 'south', '2,1,11'); r.spot('shade', 8, 1, 16, 'north', '8,1,5'); r.trims(skirt=False); r.go((5, 1), (5, 18))

def linen(src, name, lines, along=(), **kw):
    r = again(src, name, F3, behind='hotel.behind.linen', air='linen', **kw)
    for z, x0, x1 in lines:
        hang(r, z, x0, x1)
    for x, z0, z1 in along:
        hang_along(r, x, z0, z1)
    return r
r = linen('bedroom_small', 'linen_bedroom', ((2, 1, 7), (6, 3, 7)), staff=['matron', 'bellhop'], weight=9); r.spot('shade', 6, 1, 7, 'north', '3,1,7')
r = linen('bedroom_twin', 'linen_twin', ((4, 5, 9), (6, 1, 5), (8, 3, 9)), staff=['matron', 'matron', 'bellhop'], weight=9); r.spot('shade', 8, 1, 5, 'north', '6,1,5')
r = linen('sitting_room', 'linen_sitting', ((3, 2, 11), (8, 1, 8)), staff=['bellhop'], weight=8); r.spot('shade', 2, 1, 9, 'north', '7,1,9')
r = linen('corridor_bend', 'linen_bend', ((3, 2, 4), (6, 2, 4), (10, 12, 14), (13, 12, 14)), ((8, 7, 9), (11, 7, 9)), staff=['cart', 'bellhop'], weight=9)
r = linen('luggage_room', 'linen_luggage', ((5, 1, 9), (9, 3, 8)), staff=['bellhop'], weight=8); r.spot('shade', 3, 1, 6, 'north', '8,1,6')
r = again('linen_passage', 'linen_press', F3, behind='hotel.behind.linen', air='linen', staff=['bellhop', 'matron'], weight=9)
for q, v in list(r.g.items()):
    if 'hotel_curtain' in v:
        r.put(*q, h('sheet', facing='north', color='{sheet}'))
for x in (3, 4):                                                                 # an ironing table, and a cot for whoever irons
    r.put(x, 1, 12, None) if False else None
r.bed(5, 13, 'east')

r = near('lesson_matron', 12, 6, 13, 3, 8, kind='lesson_matron', part='lesson_matron', behind='hotel.behind.linen', numbers=(1, 100), air='linen')
r.runner(cells((3, 1, 3, 11)))
for z in (3, 6, 9):
    r.bed(8, z, 'east') if z < 9 else r.bed(5, z + 1, 'east'); 
r.nightstand(10, 4, 'west'); r.nightstand(10, 7, 'west'); r.nightstand(7, 10, 'west'); r.wardrobe(1, 6, 'east'); r.dresser(1, 8, 'east', h('table_lamp', facing='east', color='{shade}', lit='true')); r.put(1, 1, 3, '{linen}'); r.put(1, 2, 3, 'minecraft:white_wool'); r.put(1, 1, 4, 'minecraft:white_wool')
hang(r, 8, 5, 10); r.picture(10, 3, 'west', 4); r.picture(1, 5, 'east', 7); r.put(6, 3, 1, h('clock', facing='south')); r.chandelier(5, 5); r.sconce(4, 1, 'south'); r.sconce(10, 11, 'north'); r.window(3, 12, 4, 12, front='north'); r.plant(1, 11); r.trims()

r = near('linen_night', 15, 6, 23, 7, 7, kind='ward', mood='scary', numbers=F3, part='dread', behind='hotel.behind.snore', weight=10, sky='moon', air='dread')
r.runner(cells((7, 1, 7, 21)))                                                    # the ward again, by night: somebody lies in every bed but one
for i, z in enumerate((3, 7, 11, 15, 19)):
    r.bed(3, z, 'west'); r.bed(11, z, 'east'); r.spot('bed', 2, 1, z, 'west'); r.spot('bed', 12, 1, z, 'east')
    r.nightstand(1, z + 1, 'east', lamp=False); r.nightstand(13, z + 1, 'west', lamp=False)
    if i < 4:
        hang(r, z + 2, 1, 5); hang(r, z + 2, 9, 13)
r.put(1, 2, 12, h('table_lamp', facing='east', color='{shade}', lit='true')); r.put(13, 2, 4, h('table_lamp', facing='west', color='{shade}', lit='true')); r.put(13, 2, 20, h('table_lamp', facing='west', color='{shade}', lit='true'))
r.sconce(5, 1, 'south', lit=False); r.sconce(9, 1, 'south', lit=False); r.sconce(5, 21, 'north', lit=False); r.sconce(9, 21, 'north', lit=False); r.window(11, 22, 12, 22, front='north', drape=False); r.window(2, 22, 3, 22, front='north', drape=False)
r.put(1, 1, 1, '{linen}'); r.put(13, 1, 1, '{linen}'); r.put(13, 2, 1, 'minecraft:white_wool'); r.trims()

r = near('linen_cosy', 12, 6, 13, 4, 8, kind='cozy', mood='cozy', numbers=F3, part='cozy', behind='hotel.behind.fire', weight=10)
r.rug(3, 4, 7, 8); r.fill(10, 1, 4, 10, 4, 4, 'minecraft:bricks'); r.fill(10, 1, 6, 10, 4, 6, 'minecraft:bricks'); r.fill(10, 2, 5, 10, 4, 5, 'minecraft:bricks'); r.put(10, 1, 5, h('hearth', facing='west', lit='true')); r.put(11, 1, 5, 'minecraft:bricks')
for z in (4, 5, 6):
    r.put(9, 3, z, h('mantel', facing='west'))
r.put(9, 4, 4, 'minecraft:candle[candles=3,lit=true]'); r.put(9, 4, 6, 'minecraft:potted_allium')
for z in (2, 3, 8, 9, 10):                                                       # shelves of warm linen up to the ceiling
    for y in (1, 2, 3):
        r.put(1, y, z, ('minecraft:white_wool', '{linen}', 'minecraft:light_gray_wool')[(y + z) % 3])
r.chair(6, 4, 'south', plaid=True); r.chair(6, 7, 'north', plaid=True); r.table(5, 6, h('tea_set', facing='south', full='true')); r.spot('tea', 5, 2, 6); r.bed(4, 10, 'east'); r.nightstand(5, 11, 'north'); r.dresser(1, 5, 'east', h('radio', facing='east')); r.dresser(1, 6, 'east', 'minecraft:cake')
hang(r, 11, 1, 3); r.window(2, 12, 3, 12, front='north', drape=False) if False else None; r.chandelier(5, 6); r.sconce(7, 1, 'south'); r.sconce(10, 9, 'west'); r.picture(6, 1, 'south', 8) if False else r.picture(10, 8, 'west', 8); r.plant(10, 1); r.plant(10, 11)
r.spot('cat', 7, 1, 6, 'east', '0.0625'); r.trims(skirt=False)

# ---- the walls of this one breathe. It is as wide as nine; the wallpaper that comes and goes stands in the two columns on either side (client: Papers)
r = R('breathing', 9, 6, 30, kind='breathing', mood='uneasy', numbers=F3, part='odd', behind='hotel.behind.breath', weight=12, air='dread')
r.shell(); r.way_in(4); r.way_out(4); r.runner(cells((3, 1, 5, 28)))
for z, side in ((5, 0), (10, 1), (15, 0), (20, 1), (25, 0)):                      # niches in the walls: they are deaf to it
    x = 0 if side == 0 else 8
    r.spot('niche', 1 if side == 0 else 7, 1, z, 'east' if side == 0 else 'west')
    r.sconce(1 if side == 0 else 7, z + 1, 'east' if side == 0 else 'west'); r.chair(1 if side == 0 else 7, z, 'east' if side == 0 else 'west')
for z in (2, 8, 13, 18, 23, 28):
    r.chandelier(4, z)
r.trims(skirt=False, corn=False)

# ---- the mirror: what is behind the glass is the same room the other way round, and whoever stands there is not quite you
r = R('mirror', 19, 6, 14, kind='mirror', mood='uneasy', numbers=F3, part='odd', behind='hotel.behind.clock', weight=12, mirror=False, air='still')
r.shell(x0=0, x1=8); r.shell(x0=10, x1=18)
for z in range(0, 14):                                                           # the glass, in a gilded frame
    r.put(9, 0, z, FLOOR); r.put(9, 5, z, CEIL)
    for y in range(1, 5):
        edge = z in (0, 13)
        r.put(9, y, z, PAPER if edge else 'minecraft:glass'); r.put(8, y, z, (PANEL if y == 1 else PAPER) if edge else None); r.put(10, y, z, (PANEL if y == 1 else PAPER) if edge else None)
for z in range(1, 13):
    r.put(9, 1, z, h('gilt', axis='z')); r.put(9, 4, z, h('gilt', axis='z'))
for y in (2, 3):
    r.put(9, y, 1, h('gilt', axis='y')); r.put(9, y, 12, h('gilt', axis='y'))
r.way_in(4); r.way_out(4)
def both(f):
    """Lays the same on both sides of the glass, the other way round on the far one."""
    f(lambda x: x, lambda d: d); f(lambda x: 18 - x, lambda d: {'east': 'west', 'west': 'east'}.get(d, d))
def half(X, D):
    r.runner([(X(4), z) for z in range(1, 13)]); r.dresser(X(1), 3, D('east'), h('table_lamp', facing=D('east'), color='{shade}', lit='true')); r.wardrobe(X(1), 6, D('east')); r.chair(X(1), 9, D('east'))
    r.sconce(X(2), 1, 'south'); r.sconce(X(6), 12, 'north'); r.put(X(4), 4, 6, h('chandelier', lit='true')); r.plant(X(1), 12); r.picture(X(1), 4, D('east'), 9) if X(1) == 1 else r.picture(X(1), 4, D('east'), 5)
both(half)
r.table(6, 8); r.chair(3, 10, 'north')                                            # what stands on this side only, and on the other only: one steers by them
r.table(13, 10); r.spot('key', 13, 2, 10); r.nightstand(16, 9, 'west', lamp=False) if False else None; r.chair(12, 5, 'south'); r.table(15, 7)
r.spot('other', 14, 1, 2, 'south'); r.spot('other_door', 14, 1, 13, 'south'); r.spot('glass', 9, 1, 6, 'west'); r.trims(x1=7); r.trims(x0=11, x1=17)

# ================================================================================================ water that stands under the ceiling
def flood(src, name, rise=3, at=4, floats=(), deep=(), **kw):
    """The same room as high again by so many blocks, and all of it from the fourth on full of water. floats: (thing, x, z, facing) hang head down out of it; deep: the same on its bottom, which is
    the ceiling. What was fixed up there is drowned: the lamps hang lower now, where the water ends."""
    a = ROOMS[src]
    r = again(src, name, F4, behind=kw.pop('behind', 'hotel.behind.drips'), air=kw.pop('air', 'flood'), **kw)
    r.sy = a.sy + rise
    r.g, r.keep = {}, set()
    gone = ('cornice', 'chandelier', 'curtain', 'sconce', 'picture', 'candle', 'chain')
    for (x, y, z), v in a.g.items():
        solid = a.wall(x, y, z) or 'stairs' in v
        if y < at:
            if 'chandelier' not in v and not (y == at - 1 and 'curtain' in v and False):
                r.put(x, y, z, v)
        elif solid:
            r.put(x, y + rise, z, v)
    for (x, y, z), v in a.g.items():                                              # the walls between
        if y == at and a.wall(x, y, z):
            for k in range(rise):
                r.put(x, at + k, z, v)
        if 'chandelier' in v and r.free(x, at - 1, z):
            r.put(x, at - 1, z, v)
    r.carpets = {(x, y, z): c for (x, y, z), c in a.carpets.items() if y < at}
    water(r, at, r.sy - 2)
    for q in floats:
        drown(r, *q, at)
    for q in deep:
        drown(r, *q, r.sy - 2, True)
    return r

def water(r, y0, y1, x0=1, z0=1, x1=None, z1=None):
    """Fills whatever is free from here to there."""
    for x in range(x0, (r.sx - 2 if x1 is None else x1) + 1):
        for z in range(z0, (r.sz - 2 if z1 is None else z1) + 1):
            for y in range(y0, y1 + 1):
                if r.free(x, y, z):
                    r.put(x, y, z, WET)
    return r

def drown(r, thing, x, z, front, y, deep=False, colour='{cloth}'):
    """A piece of furniture in the water, head down."""
    d = str(deep).lower()
    if thing == 'bed':                                                           # (front: which way its pillow lies)
        dx, dz = STEP[front]
        r.put(x, y, z, h('float_bed', facing=front, part='foot', color=colour, deep=d)); r.put(x + dx, y, z + dz, h('float_bed', facing=front, part='head', color=colour, deep=d))
        r.spot('floating', x + dx, y, z + dz, front, 'deep' if deep else '')
    elif thing == 'armchair':
        r.put(x, y, z, h('float_armchair', facing=front, color=colour, plaid='false', deep=d))
    elif thing == 'table':
        r.put(x, y, z, h('float_table', facing=front, deep=d))
    else:
        r.put(x, y, z, h('float_' + thing, facing=front, open='false', deep=d))
    return r

flood('bedroom_small', 'flood_bedroom', floats=(('nightstand', 3, 6, 'north'), ('suitcase_medium', 6, 7, 'west'), ('bed', 2, 3, 'south')), deep=(('suitcase_large', 5, 2, 'east'),), staff=['oversleeper', 'bellhop'], weight=9)
flood('bedroom_twin', 'flood_twin', floats=(('bed', 6, 5, 'north'), ('bed', 2, 8, 'east'), ('suitcase_small', 7, 8, 'south')), deep=(('suitcase_medium', 4, 3, 'west'),), staff=['oversleeper'], weight=9)
flood('sitting_room', 'flood_sitting', floats=(('armchair', 5, 5, 'south'), ('armchair', 8, 6, 'west'), ('table', 6, 6, 'south'), ('suitcase_small', 3, 2, 'east')), deep=(('nightstand', 10, 9, 'west'),), staff=['oversleeper', 'bellhop'], weight=9)
flood('bathroom', 'flood_bathroom', floats=(('suitcase_small', 4, 3, 'south'), ('nightstand', 6, 6, 'west')), deep=(('suitcase_medium', 2, 7, 'east'),), staff=['bellhop'], weight=9)
flood('breakfast_room', 'flood_breakfast', floats=(('table', 4, 6, 'south'), ('armchair', 5, 6, 'west'), ('table', 9, 5, 'south'), ('armchair', 9, 3, 'south'), ('suitcase_small', 6, 10, 'north')), staff=['oversleeper', 'bellhop'], weight=8)
flood('luggage_room', 'flood_luggage', floats=(('suitcase_large', 4, 4, 'east'), ('suitcase_medium', 6, 6, 'south'), ('suitcase_small', 3, 8, 'west'), ('suitcase_large', 7, 9, 'north')), deep=(('suitcase_large', 5, 7, 'west'), ('suitcase_medium', 3, 3, 'south')), staff=['bellhop'], weight=9)
flood('corridor', 'flood_corridor', floats=(('suitcase_medium', 4, 6, 'east'), ('bed', 4, 11, 'south'), ('suitcase_small', 3, 17, 'north')), staff=['cart', 'oversleeper'], weight=9)
flood('gallery', 'flood_gallery', rise=2, floats=(('armchair', 4, 6, 'south'), ('table', 3, 9, 'south'), ('bed', 5, 12, 'south')), staff=['oversleeper', 'cart'], weight=9)

r = near('flood_wall', 9, 9, 19, 4, 4, numbers=F4, part='plain', behind='hotel.behind.drips', weight=13, air='flood')
r.runner(cells((4, 1, 4, 5), (4, 7, 4, 11), (4, 13, 4, 17)))                      # two walls that end in the water: one goes over them, swimming
r.fill(1, 1, 6, 7, 4, 6, PAPER); r.fill(1, 1, 6, 7, 1, 6, PANEL); r.fill(1, 5, 6, 7, 5, 6, h('panel_{wood}')); r.fill(1, 1, 12, 7, 5, 12, PAPER); r.fill(1, 1, 12, 7, 1, 12, PANEL); r.fill(4, 6, 12, 7, 7, 12, PAPER)
r.put(2, 1, 5, h('dresser', facing='north')); r.put(6, 1, 5, h('nightstand', facing='north')); r.table(2, 8); r.chair(6, 11, 'north'); r.put(2, 1, 11, h('dresser', facing='north')); r.wardrobe(1, 14, 'east'); r.plant(7, 17); r.nightstand(7, 14, 'west')
for z in (3, 9, 15):
    r.put(4, 3, z, h('chandelier', lit='true'))
r.sconce(1, 2, 'east', y=2); r.sconce(7, 10, 'west', y=2); r.sconce(1, 17, 'east', y=2); r.picture(7, 3, 'west', 0); r.picture(1, 9, 'east', 9)
drown(r, 'suitcase_medium', 2, 3, 'south', 4); drown(r, 'bed', 6, 9, 'south', 4); drown(r, 'suitcase_small', 3, 15, 'east', 4); drown(r, 'nightstand', 2, 9, 'east', 7, True); water(r, 4, 7); r.trims(corn=False)

r = near('flood_shelves', 13, 9, 15, 3, 9, numbers=F4, part='plain,key', behind='hotel.behind.drips', weight=11, staff=['oversleeper'], air='flood')
for x in range(1, 12):                                                           # a wall of books across the room, and a way over its top
    r.fill(x, 1, 7, x, 5, 7, 'minecraft:bookshelf')
r.put(6, 1, 7, h('panel_{wood}')); r.rug(2, 3, 5, 5); r.table(3, 4, h('table_lamp', facing='south', color='{shade}', lit='true')); r.chair(5, 4, 'west'); r.dresser(8, 6, 'north'); r.dresser(9, 6, 'north'); r.nightstand(11, 2, 'west'); r.wardrobe(11, 4, 'west')
r.rug(7, 9, 10, 12); r.chair(4, 11, 'east', plaid=True); r.nightstand(1, 10, 'east'); r.dresser(1, 12, 'east'); r.put(11, 1, 12, 'minecraft:lectern[facing=west]'); r.dresser(6, 8, 'south'); r.plant(1, 13); r.sconce(6, 1, 'south'); r.sconce(11, 9, 'west'); r.sconce(4, 13, 'north'); r.sconce(1, 5, 'east')
drown(r, 'armchair', 6, 4, 'south', 4); drown(r, 'suitcase_large', 9, 3, 'west', 4); drown(r, 'suitcase_medium', 3, 10, 'north', 4); drown(r, 'suitcase_large', 8, 11, 'east', 7, True); drown(r, 'nightstand', 4, 5, 'east', 7, True); water(r, 4, 7); r.trims(corn=False)

r = near('flood_pool', 17, 11, 22, 8, 8, numbers=F4, part='plain,key', behind='hotel.behind.water', weight=12, staff=['bellhop', 'oversleeper'], air='tiles')
r.shell(paper='{tile}', panel='{tile}', floor='{tile}', ceil='{tile}'); r.way_in(8)
r.fill(1, 6, 1, 15, 9, 20, '{tile}'); r.fill(4, 6, 5, 12, 9, 16, None); r.fill(5, 9, 6, 11, 9, 15, None)      # the pool is where it always is, only that one looks into it from below
for z in (7, 10, 13):
    r.put(4, 8, z, h('sconce', facing='east', lit='true')); r.put(12, 8, z, h('sconce', facing='west', lit='true'))
for x, z in ((4, 5), (12, 16)):
    r.put(x, 5, z, 'minecraft:chain[axis=y]')
# the board one jumps from: up
r.fill(8, 1, 4, 8, 2, 4, PANEL); r.put(8, 1, 3, '{stairs}[facing=south]'); r.put(8, 2, 4, '{stairs}[facing=south]'); r.fill(8, 3, 5, 8, 3, 7, h('panel_{wood}')); r.fill(8, 1, 5, 8, 2, 5, h('column', axis='y'))
for z in (3, 6, 9, 12, 15):
    r.put(1, 1, z, h('banquette', facing='east', color='{cloth}')); r.put(1, 1, z + 1, h('banquette', facing='east', color='{cloth}'))
r.nightstand(15, 4, 'west', lamp=False); r.dresser(15, 8, 'west'); r.nightstand(15, 12, 'west', lamp=False); r.wardrobe(15, 16, 'west'); r.put(15, 1, 18, '{linen}'); r.put(15, 2, 18, 'minecraft:white_wool'); r.put(15, 1, 19, '{linen}'); r.plant(1, 20); r.plant(15, 1); r.put(1, 1, 1, h('basin', facing='east')); r.put(1, 3, 1, h('mirror', facing='east'))
for x, z in ((3, 4), (13, 4), (3, 10), (13, 10), (3, 17), (13, 17), (8, 18), (8, 2)):
    r.put(x, 5, z, h('chandelier', lit='true'))
drown(r, 'suitcase_large', 6, 9, 'south', 9, True); drown(r, 'suitcase_medium', 10, 13, 'west', 9, True); drown(r, 'bed', 7, 12, 'east', 6); drown(r, 'armchair', 10, 8, 'south', 6); water(r, 6, 9, 4, 5, 12, 16)

r = near('flood_stair', 11, 12, 17, 3, 7, numbers=F4, part='plain', behind='hotel.behind.drips', weight=10, air='flood')
for i in range(5):                                                               # a stair that goes up into the water, a gallery in it, and a stair down again
    for x in (1, 2, 3, 4):
        r.fill(x, 1, 4 + i, x, i, 4 + i, PANEL) if i else None
        r.put(x, i + 1, 4 + i, '{stairs}[facing=south]')
r.fill(1, 1, 9, 9, 5, 9, PANEL); r.fill(1, 6, 9, 9, 6, 9, PAPER) if False else None; r.fill(5, 1, 1, 5, 4, 8, PAPER); r.fill(5, 1, 1, 5, 1, 8, PANEL); r.fill(5, 5, 4, 5, 5, 8, '{fence}') if False else None
for i in range(4):
    for x in (6, 7, 8, 9):
        r.fill(x, 1, 10 + i, x, 4 - i, 10 + i, PANEL) if i < 4 else None
        r.put(x, 5 - i, 10 + i, '{stairs}[facing=north]')
r.fill(1, 1, 10, 5, 5, 10, PAPER); r.fill(1, 1, 10, 5, 1, 10, PANEL); r.fill(5, 1, 11, 5, 4, 13, PAPER); r.fill(5, 1, 11, 5, 1, 13, PANEL)
r.fill(6, 1, 1, 9, 4, 8, PAPER); r.fill(6, 1, 1, 9, 1, 8, PANEL); r.fill(6, 5, 1, 9, 5, 8, PANEL); r.runner(cells((3, 1, 3, 3)))
r.put(3, 3, 2, h('chandelier', lit='true')) if False else None; r.sconce(1, 2, 'east'); r.sconce(4, 3, 'west') if False else None; r.sconce(9, 15, 'west'); r.plant(1, 1); r.wardrobe(2, 14, 'south') if False else r.wardrobe(1, 13, 'east'); r.nightstand(1, 15, 'east'); r.dresser(1, 12, 'east'); r.picture(4, 2, 'west', 9) if r.wall(5, 3, 2) else None; r.sconce(3, 15, 'north')
drown(r, 'bed', 3, 3, 'south', 6) if False else None; drown(r, 'suitcase_large', 8, 5, 'west', 10, True); drown(r, 'suitcase_medium', 3, 12, 'east', 10, True); drown(r, 'nightstand', 8, 3, 'south', 6) if False else None; water(r, 6, 10); r.trims(corn=False)

r = near('lesson_oversleeper', 12, 6, 14, 3, 8, kind='lesson_oversleeper', part='lesson_oversleeper', behind='hotel.behind.snore', numbers=(1, 100), air='room')
r.runner(cells((3, 1, 3, 8), (3, 8, 8, 8), (8, 9, 8, 12)))
r.chair(8, 4, 'south'); r.spot('oversleeper', 8, 1, 4, 'south'); r.table(9, 4, h('table_lamp', facing='south', color='{shade}', lit='false')); r.rug(7, 5, 9, 6); r.put(10, 1, 6, h('radio', facing='west')) if False else r.dresser(10, 6, 'west', h('table_lamp', facing='west', color='{shade}', lit='false'))
r.wardrobe(1, 4, 'east'); r.bed(1, 11, 'south') if False else r.bench(1, 10, 1, 12, 'east'); r.nightstand(10, 11, 'west', lamp=False); r.plant(10, 1); r.sconce(1, 7, 'east'); r.sconce(3, 1, 'south') if r.free(3, 3, 1) else None; r.sconce(6, 12, 'north'); r.picture(8, 1, 'south', 3); r.picture(10, 9, 'west', 1); r.window(11, 3, 11, 4, front='west'); r.trims()

r = near('flood_sleepers', 15, 9, 23, 7, 7, kind='sleepers', mood='scary', numbers=F4, part='dread', behind='hotel.behind.snore', weight=10, air='dread')
r.runner(cells((7, 1, 7, 21)))                                                   # a sitting room where nobody has got up for years; some of them are asleep in the water
for x, z, f in ((3, 4, 'east'), (3, 9, 'east'), (11, 6, 'west'), (11, 12, 'west'), (4, 15, 'south'), (10, 18, 'north')):
    r.chair(x, z, f); r.spot('oversleeper', x, 1, z, f)
for x, z in ((2, 6), (12, 9), (2, 12), (12, 15), (3, 18)):
    r.table(x, z, h('table_lamp', facing='south', color='{shade}', lit='false'))
r.dresser(1, 2, 'east'); r.wardrobe(13, 3, 'west'); r.dresser(13, 20, 'west'); r.nightstand(1, 20, 'east', lamp=False); r.plant(13, 1); r.plant(1, 16); r.put(7, 3, 11, h('chandelier', lit='false')); r.sconce(5, 1, 'south', y=2); r.sconce(9, 21, 'north', y=2); r.sconce(1, 10, 'east', lit=False); r.sconce(13, 14, 'west', lit=False)
drown(r, 'bed', 5, 6, 'south', 4); drown(r, 'bed', 9, 9, 'south', 4); drown(r, 'bed', 5, 13, 'east', 4); drown(r, 'suitcase_large', 9, 3, 'east', 4); drown(r, 'armchair', 3, 13, 'south', 4); water(r, 4, 7); r.trims(corn=False)

r = near('flood_cosy', 14, 7, 14, 4, 9, kind='cozy', mood='cozy', numbers=F4, part='cozy', behind='hotel.behind.fire', weight=10, sky='none')
r.fill(1, 1, 1, 3, 5, 12, None)                                                  # dry, and all round it behind the glass there is the water, with a light in it
for z in range(3, 12):
    for y in (2, 3, 4):
        r.put(0, y, z, 'minecraft:glass')
for x in range(1, 4):
    for y in (2, 3, 4):
        r.put(x, y, 13, 'minecraft:glass') if False else None
r.rug(4, 4, 9, 9); r.chair(3, 5, 'west', plaid=True); r.chair(3, 8, 'west', plaid=True); r.table(3, 7, h('tea_set', facing='west', full='true')); r.spot('tea', 3, 2, 7); r.fill(12, 1, 5, 12, 5, 5, 'minecraft:bricks'); r.fill(12, 1, 7, 12, 5, 7, 'minecraft:bricks'); r.fill(12, 2, 6, 12, 5, 6, 'minecraft:bricks'); r.put(12, 1, 6, h('hearth', facing='west', lit='true')); r.put(13, 1, 6, 'minecraft:bricks')
for z in (5, 6, 7):
    r.put(11, 3, z, h('mantel', facing='west'))
r.put(11, 4, 5, 'minecraft:candle[candles=2,lit=true]'); r.put(11, 4, 7, h('clock', facing='west')); r.chair(9, 5, 'east', plaid=True); r.chair(9, 8, 'east'); r.table(9, 7, h('table_lamp', facing='west', color='{shade}', lit='true')); r.bench(5, 12, 7, 12, 'north'); r.dresser(12, 10, 'west', h('radio', facing='west')); r.dresser(12, 11, 'west', 'minecraft:cake'); r.dresser(12, 2, 'west'); r.plant(1, 1); r.plant(12, 1); r.plant(1, 12)
r.chandelier(6, 6); r.sconce(6, 1, 'south', y=4); r.sconce(3, 12, 'north', y=4); r.picture(12, 3, 'west', 7, y=3); r.spot('cat', 8, 1, 6, 'west', '0.0625'); r.trims()

# ---- a yard under a roof where it was raining when the clock stopped. Two orders of drops: by the first one comes to the clock, by the second to the way out
r = R('downpour', 21, 16, 24, kind='downpour', mood='uneasy', numbers=F4, part='odd', behind='hotel.behind.drips', weight=12, sky='none', air='still')
r.shell(); r.way_in(4, 6); r.way_out(16, 8)
r.fill(1, 5, 1, 7, 5, 3, FLOOR); r.fill(1, 1, 1, 7, 4, 3, PANEL); r.fill(13, 7, 20, 19, 7, 22, FLOOR); r.fill(13, 1, 20, 19, 6, 22, PANEL); r.fill(1, 9, 14, 3, 9, 18, FLOOR); r.fill(1, 1, 14, 3, 8, 18, PAPER)
r.fill(1, 1, 4, 19, 2, 22, None)
for x in range(1, 20):                                                           # the ground of the yard lies under water
    for z in range(4, 23):
        if r.free(x, 1, z):
            r.put(x, 1, z, 'minecraft:water'); r.put(x, 2, z, 'minecraft:water')
r.fill(1, 0, 4, 19, 0, 22, '{tile}')
for x in range(2, 8):
    r.put(x, 6, 3, '{fence}') if x not in (4, 5) else None
r.put(1, 6, 3, '{fence}')
r.put(2, 10, 14, '{fence}') if False else None
r.spot('clock', 1, 11, 16, 'east'); r.put(1, 11, 16, h('clock', facing='east')); r.sconce(1, 14, 'east', y=11); r.sconce(1, 18, 'east', y=11); r.sconce(2, 1, 'south', y=8); r.sconce(6, 1, 'south', y=8); r.sconce(14, 22, 'north', y=10); r.sconce(18, 22, 'north', y=10)
r.runner([(4, 1), (4, 2)], y=6); r.runner([(16, 21), (16, 22)], y=8); r.runner([(2, z) for z in range(15, 18)], y=10); r.put(1, 6, 1, h('umbrella_stand', facing='south')); r.put(6, 6, 1, h('nightstand', facing='south')); r.put(19, 8, 22, h('dresser', facing='west')); r.put(13, 8, 22, h('plant', facing='south', half='lower')); r.put(13, 9, 22, h('plant', facing='south', half='upper'))
for x in (8, 12, 16):                                                            # high windows, and over it all a roof of glass
    r.window(x, 0, x + 1, 0, y0=8, y1=12, drape=False)
r.window(20, 8, 20, 9, y0=6, y1=11, drape=False); r.window(20, 14, 20, 15, y0=6, y1=11, drape=False); r.fill(4, 15, 4, 16, 15, 19, H + 'garden_glass')
# where the drops hang: first order (to the clock), second order (to the way out)
A_ = [(5, 5, 5), (6, 6, 7), (5, 7, 9), (6, 7, 11), (5, 8, 13), (4, 8, 15)]
B_ = [(4, 9, 12), (6, 8, 13), (8, 7, 14), (10, 7, 15), (12, 7, 17), (14, 7, 18)]
for x, y, z in A_:
    r.spot('drop_a', x, y, z)
for x, y, z in B_:
    r.spot('drop_b', x, y, z)
r.trims(y0=1, top=14, skirt=False)

# ================================================================================================ everything on its head
JOINED = ('skirting', 'cornice', 'counter', 'mantel')
CWISE = {'north': 'east', 'east': 'south', 'south': 'west', 'west': 'north'}; CCWISE = {v: k for k, v in CWISE.items()}
def joints(g):
    """What the blocks along a wall would make of one another (Furniture.Trim, Counter, Banquette, Curtain): a thing that is turned over cannot ask any more."""
    out = {}
    q = {p: parts(v) for p, v in g.items()}
    name = lambda p: q.get(p, ('', {}))[0].replace(H, '')
    at = lambda p, d: (p[0] + STEP[d][0], p[1], p[2] + STEP[d][1])
    for p, (n, st) in q.items():
        n = n.replace(H, '')
        fam = n.split('_')[0]
        if fam in JOINED:
            f = st['facing']; back = OPP[f]; kin = lambda c: name(c).split('_')[0] == fam; ax = lambda d: d in ('north', 'south')
            turns = lambda d: not kin(at(p, d)) or q[at(p, d)][1]['facing'] != f
            sh, b, fr = 'straight', at(p, back), at(p, f)
            if kin(b) and ax(q[b][1]['facing']) != ax(f) and turns(q[b][1]['facing']):
                sh = 'outer_left' if OPP[q[b][1]['facing']] == CCWISE[back] else 'outer_right'
            elif kin(fr) and ax(q[fr][1]['facing']) != ax(f) and turns(OPP[q[fr][1]['facing']]):
                sh = 'inner_left' if OPP[q[fr][1]['facing']] == CCWISE[back] else 'inner_right'
            st = {**st, 'shape': sh}
        elif n in ('banquette', 'curtain'):
            f = st['facing']; L = CWISE[f]; j = lambda c: name(c) == n and q[c][1].get('facing') == f
            l, r_ = j(at(p, L)), j(at(p, OPP[L]))
            st = {**st, 'part': 'middle' if l and r_ else 'right' if l else 'left' if r_ else 'single'}
            if n == 'curtain':
                u, d = j((p[0], p[1] + 1, p[2])), j((p[0], p[1] - 1, p[2])); st['height'] = 'middle' if u and d else 'bottom' if u else 'top' if d else 'single'
        out[p] = (q[p][0], st)
    return out
TURNS = ('armchair', 'banquette', 'bed', 'nightstand', 'dresser', 'wardrobe', 'table_lamp', 'table', 'tea_set', 'suitcase_small', 'suitcase_medium', 'suitcase_large', 'radiator', 'mirror', 'picture', 'plant', 'coat_rack', 'umbrella_stand',
         'basin', 'bath', 'piano', 'sconce', 'chandelier', 'radio', 'hearth', 'mantel', 'curtain', 'portiere', 'phone', 'vending', 'skirting', 'cornice', 'counter', 'door')
SWAP = {'inner_left': 'inner_right', 'inner_right': 'inner_left', 'outer_left': 'outer_right', 'outer_right': 'outer_left'}
def head_down(n, st):
    """A block of a plan as it is on the ceiling: the same thing, half a turn about the way in. None for what would fall."""
    b = n.replace(H, '')
    fl = {'east': 'west', 'west': 'east'}
    if n.startswith(H):
        if b.startswith('runner_'):
            return H + 'turned_' + b, {}
        k = next((t for t in TURNS if b == t or b.startswith(t + '_{') ), None)
        if k:
            st = dict(st)
            if 'facing' in st:
                st['facing'] = fl.get(st['facing'], st['facing'])
            if k in ('skirting', 'cornice', 'counter', 'mantel'):
                st['shape'] = SWAP.get(st.get('shape', 'straight'), st.get('shape', 'straight'))
            return H + 'turned_' + b, st
        return n, st                                                             # walls, panes, columns: as they are
    if 'stairs' in n:
        return n, {**st, 'facing': fl.get(st.get('facing'), st.get('facing')), 'half': 'bottom' if st.get('half') == 'top' else 'top'}
    if any(k in n for k in ('candle', 'flower_pot', 'potted', 'cake', 'lectern', 'barrel', 'carpet')):
        return None, st
    return n, {**st, **({'facing': fl.get(st['facing'], st['facing'])} if 'facing' in st else {})}

def upside(src, name, clear=(), extra=None, **kw):
    """The same room turned over: one walks on its ceiling, between lamps that stand on their stems, and over one's head are the carpet, the beds, and the doors one would have come by.
    clear: chandeliers that would be in the way, by their places in the first room."""
    a = ROOMS[src]
    r = again(src, name, F5, behind=kw.pop('behind', 'hotel.behind.steps'), air=kw.pop('air', 'upside'), sky='rising', drop=('shut', 'phone', 'piano', 'tea', 'cat', 'music'), **kw)
    W, H_ = a.sx, a.sy
    to = lambda x, y, z: (W - 1 - x, H_ - 1 - y, z)
    r.g, r.keep, r.track, r.carpets = {}, set(), [], {}
    g = dict(a.g)
    for (x, y, z), c in a.carpets.items():                                        # what stands on a carpet stands on it up there as well
        if not a.free(x, y, z) and 'runner_' not in a.g[x, y, z] and not a.wall(x, y, z) and a.wall(x, y - 1, z):
            g[x, y - 1, z] = H + f'laid_{c}'
    for p, (n, st) in joints(g).items():
        if p in clear:
            continue
        if n.startswith(H + 'laid_'):
            r.put(*to(*p), H + 'turned_' + n.replace(H, '')); continue
        n, st = head_down(n, st)
        if n:
            r.put(*to(*p), whole(n, st))
    fl = {'east': 'west', 'west': 'east'}
    for q in a.spots:                                                            # doors nobody can get to: those that are shut, and the two one would have used
        if q[0] in ('shut', 'in', 'out'):
            f = fl.get(q[4], q[4])
            for k, half in ((0, 'lower'), (1, 'upper')):
                r.put(*to(q[1], q[2] + k, q[3]), H + 'turned_door_{door}' + f'[facing={f},half={half},hinge=left,open=false,powered=false]')
    i, o = next(q for q in a.spots if q[0] == 'in'), next(q for q in a.spots if q[0] == 'out')
    r.spots = [q for q in r.spots if q[0] not in ('in', 'out')]
    r.way_in(W - 1 - i[1]); r.way_out(W - 1 - o[1])
    for x, z in ((W - 1 - i[1], 1), (W - 1 - o[1], r.sz - 2)):                    # the moulding does not run on across a doorway
        for y in (1, 2):
            if not r.free(x, y, z) and 'turned_' in r.g[x, y, z]:
                r.put(x, y, z, None)
    if extra:
        extra(r)
    return r

upside('bedroom_small', 'up_bedroom', staff=['neighbour', 'bellhop'], weight=9)
upside('bedroom_twin', 'up_twin', staff=['neighbour'], weight=9)
upside('sitting_room', 'up_sitting', staff=['neighbour', 'bellhop'], weight=9)
upside('bathroom', 'up_bathroom', staff=['neighbour', 'bellhop'], weight=9, air='tiles')
upside('breakfast_room', 'up_breakfast', staff=['neighbour', 'bellhop'], weight=9)
upside('reading_room', 'up_reading', staff=['neighbour'], weight=9)
upside('luggage_room', 'up_luggage', staff=['bellhop', 'neighbour'], weight=8)
upside('corridor', 'up_corridor', staff=['neighbour'], weight=10)
upside('gallery', 'up_gallery', staff=['neighbour', 'paperer'], weight=10)
upside('piano_room', 'up_piano', kind='plain', staff=['neighbour'], weight=8)
upside('wardrobe_corridor', 'up_wardrobes', staff=['neighbour', 'bellhop'], weight=8)

r = near('lesson_neighbour', 11, 6, 13, 3, 7, kind='lesson_neighbour', part='lesson_neighbour', behind='hotel.behind.steps', numbers=(1, 100))
r.runner(cells((3, 1, 3, 11), (4, 11, 7, 11))); r.rug(5, 4, 8, 7); r.chair(5, 5, 'east', plaid=True); r.dresser(1, 4, 'east', h('table_lamp', facing='east', color='{shade}', lit='true')); r.wardrobe(1, 7, 'east'); r.nightstand(1, 9, 'east', lamp=False); r.plant(9, 11); r.plant(9, 1)
r.spot('neighbour', 10, 1, 5, 'west'); r.sconce(9, 3, 'west'); r.sconce(9, 8, 'west'); r.chandelier(4, 6); r.picture(1, 5, 'east', 3); r.sconce(5, 1, 'south'); r.window(1, 12, 1, 12, front='north') if False else None; r.trims(skirt=True)

r = near('knocking', 13, 6, 14, 3, 9, kind='knocking', mood='scary', numbers=F5, part='dread', behind='hotel.behind.steps', weight=10, air='dread', sky='rising')
r.runner(cells((3, 1, 3, 6), (3, 6, 6, 6))); r.rug(4, 5, 8, 9); r.chair(6, 7, 'north'); r.table(8, 7, h('table_lamp', facing='west', color='{shade}', lit='true')); r.wardrobe(1, 11, 'east'); r.dresser(11, 2, 'west'); r.nightstand(1, 3, 'east', lamp=False)
r.spot('neighbour', 0, 1, 7, 'east'); r.spot('neighbour', 12, 1, 7, 'west'); r.spot('neighbour', 6, 1, 13, 'north'); r.sconce(1, 5, 'east'); r.sconce(11, 5, 'west'); r.sconce(1, 9, 'east'); r.sconce(11, 10, 'west'); r.chandelier(6, 4); r.trims()

r = near('up_cosy', 13, 7, 13, 4, 8, kind='cozy', mood='cozy', numbers=F5, part='cozy', behind='hotel.behind.fire', weight=10, sky='rising')
r.rug(3, 4, 8, 8); r.chair(4, 6, 'east', plaid=True); r.chair(8, 5, 'west', plaid=True); r.chair(6, 8, 'north', plaid=True); r.table(6, 6, h('tea_set', facing='south', full='true')); r.spot('tea', 6, 2, 6)
r.fill(11, 1, 5, 11, 5, 5, 'minecraft:bricks'); r.fill(11, 1, 7, 11, 5, 7, 'minecraft:bricks'); r.fill(11, 2, 6, 11, 5, 6, 'minecraft:bricks'); r.put(11, 1, 6, h('hearth', facing='west', lit='true')); r.put(12, 1, 6, 'minecraft:bricks')
for z in (5, 6, 7):
    r.put(10, 3, z, h('mantel', facing='west'))
r.put(10, 4, 5, 'minecraft:candle[candles=3,lit=true]'); r.put(10, 4, 7, 'minecraft:potted_fern'); r.dresser(1, 4, 'east', h('radio', facing='east')); r.dresser(1, 5, 'east', 'minecraft:cake'); r.wardrobe(1, 8, 'east'); r.bench(3, 11, 6, 11, 'north'); r.plant(11, 11); r.plant(1, 1); r.window(12, 9, 12, 10, front='west')
# and over it another such company, that has its tea up there
r.put(6, 5, 6, h('turned_table', facing='south')); r.put(6, 4, 6, h('turned_tea_set', facing='south', full='true')); r.put(4, 5, 6, h('turned_armchair', facing='east', color='{cloth}', plaid='true')); r.put(8, 5, 6, h('turned_armchair', facing='west', color='{cloth}', plaid='true'))
for x, z in ((3, 4), (3, 5), (3, 6), (3, 7), (3, 8), (4, 4), (4, 5), (4, 7), (4, 8), (5, 4), (5, 5), (5, 6), (5, 7), (5, 8), (6, 4), (6, 5), (6, 7), (6, 8), (7, 4), (7, 5), (7, 6), (7, 7), (7, 8), (8, 4), (8, 5), (8, 7), (8, 8), (9, 4), (9, 5), (9, 6), (9, 7), (9, 8)):
    r.put(x, 5, z, H + 'turned_runner_{runner}')
for x, z in ((4, 6), (6, 6), (8, 6)):
    r.put(x, 6, z, H + 'turned_laid_{runner}')
r.sconce(6, 1, 'south', y=3); r.sconce(1, 10, 'east'); r.sconce(9, 11, 'north'); r.put(3, 1, 1, h('turned_chandelier', lit='true')) if False else None; r.picture(1, 7, 'east', 2) if r.free(1, 3, 7) else None; r.spot('cat', 8, 1, 7, 'west', '0.0625'); r.trims()

# ---- the carpet goes up the wall, over the ceiling, and down again: two rooms one over the other, the upper one the lower one turned over (FlipRoom)
def flip(name, W, L, x_in, x_out, dress, **kw):
    """W wide, L long; the lower box stands on y = 0, the upper one, the same turned over, on y = 7. One comes in below and goes out above, by a door that hangs in the ceiling of the first."""
    r = R(name, W, 14, L, kind='flip', mood='uneasy', numbers=F5, part='odd', behind='hotel.behind.steps', weight=12, mirror=False, sky='rising', air='upside', **kw)
    H1 = 7                                                                       # rows 0..6 below, 7..13 above
    r.shell(y0=0, y1=6); r.way_in(x_in)
    r.sy = 7                                                                     # (trims and lamps reckon with the height of the lower box alone)
    dress(r)
    r.sy = 14
    a, spots = dict(r.g), [list(q) for q in r.spots]
    g = dict(a)
    for (x, y, z), c in r.carpets.items():
        if not r.free(x, y, z) and 'runner_' not in a[x, y, z] and not r.wall(x, y, z) and r.wall(x, y - 1, z):
            g[x, y - 1, z] = H + f'laid_{c}'
    r.carpets = {}
    r.g = {}
    j = joints(g)
    for p, (n, st) in j.items():
        r.put(*p, whole(n, st) if not n.startswith(H + 'laid_') and any(n.startswith(H + k) for k in JOINED) else g[p])
    for (x, y, z), (n, st) in j.items():
        if y > 6:
            continue
        q = (W - 1 - x, 13 - y, z)
        if n.startswith(H + 'laid_'):
            r.put(*q, H + 'turned_' + n.replace(H, '')); continue
        if 'climb_' in n:
            st = {**st, 'facing': {'east': 'west', 'west': 'east'}[st['facing']], 'bend': {'foot': 'head', 'head': 'foot'}.get(st['bend'], st['bend'])}
            r.put(*q, whole(n, st)); continue
        if 'turned_runner_' in n:
            r.put(*q, H + n.replace(H + 'turned_', '')); continue
        n, st = head_down(n, st)
        if n:
            r.put(*q, whole(n, st))
    r.spots = [q for q in spots]
    for q in spots:                                                              # the way in as it is seen from above, and shut doors
        if q[0] in ('in', 'shut'):
            f = {'east': 'west', 'west': 'east'}.get(q[4], q[4])
            for k, half in ((0, 'lower'), (1, 'upper')):
                r.put(W - 1 - q[1], 13 - q[2] - k, q[3], H + 'turned_door_{door}' + f'[facing={f},half={half},hinge=left,open=false,powered=false]')
    # the way out: it hangs head down from the ceiling below, and stands on the floor above
    r.way_out(x_out, 8)
    for k, half in ((0, 'lower'), (1, 'upper')):
        r.put(W - 1 - x_out, 5 - k, L - 1, H + 'turned_door_{door}' + f'[facing=south,half={half},hinge=left,open=false,powered=false]')
    for y in (8, 9):
        if not r.free(x_out, y, L - 2) and 'turned_' in r.g[x_out, y, L - 2]:
            r.put(x_out, y, L - 2, None)
    r.args['above'] = H1
    return r

def climb(r, x, z0, z1, facing, y1=5, colour='{runner}'):
    """The carpet from the floor to the ceiling along a wall. facing: where the wall is."""
    lo, hi = min(z0, z1), max(z0, z1)
    for z in range(lo, hi + 1):
        # left and right of one who looks at the wall
        a, b = (z > lo, z < hi) if facing == 'east' else (z < hi, z > lo)
        for y in range(1, y1 + 1):
            r.put(x, y, z, H + f'climb_{colour}[facing={facing},left={str(a).lower()},right={str(b).lower()},bend={"foot" if y == 1 else "head" if y == y1 else "none"}]')
        r.keep.add((x, 1, z)); r.keep.add((x, y1, z))
    return r

def _hall(r):
    r.runner(cells((3, 1, 5, 7), (3, 7, 10, 9))); climb(r, 11, 7, 9, 'east')
    for x in range(1, 11):                                                       # over the ceiling it goes back
        for z in (7, 8, 9):
            r.put(x, 5, z, H + 'turned_runner_{runner}')
    climb(r, 0, 7, 9, 'west') if False else None
    r.chair(1, 3, 'east'); r.dresser(1, 11, 'east', h('table_lamp', facing='east', color='{shade}', lit='true')); r.wardrobe(10, 13, 'north') if False else r.wardrobe(1, 13, 'east'); r.bench(6, 14, 9, 14, 'north'); r.plant(11, 1); r.plant(11, 14); r.nightstand(11, 4, 'west'); r.picture(1, 5, 'east', 9); r.picture(11, 5, 'west', 6); r.picture(5, 14, 'north', 0)
    r.sconce(6, 1, 'south'); r.sconce(1, 7, 'east') if False else None; r.sconce(11, 12, 'west'); r.sconce(3, 14, 'north'); r.chandelier(4, 4); r.chandelier(7, 12); r.shut(0, 5, 'west', '7') if False else None; r.trims()
flip('flip_hall', 13, 16, 4, 4, _hall)

def _bed(r):
    r.runner(cells((5, 1, 5, 5), (1, 5, 5, 7))); climb(r, 1, 5, 7, 'west')
    for x in range(2, 11):
        for z in (5, 6, 7):
            r.put(x, 5, z, H + 'turned_runner_{runner}')
    r.bed(8, 3, 'east'); r.nightstand(9, 2, 'west'); r.nightstand(9, 4, 'west', lamp=False); r.wardrobe(9, 6, 'west'); r.dresser(9, 9, 'west', h('table_lamp', facing='west', color='{shade}', lit='true')); r.put(9, 3, 9, h('mirror', facing='west')) if False else None; r.chair(2, 10, 'north', plaid=True); r.table(3, 11, None); r.case(1, 2, 'large', 'east'); r.case(1, 3, 'medium', 'east')
    r.window(4, 12, 6, 12, front='north'); r.put(5, 1, 11, h('radiator', facing='north')); r.picture(9, 3, 'west', 2); r.picture(3, 1, 'south', 7); r.sconce(7, 1, 'south'); r.sconce(1, 9, 'east'); r.sconce(9, 11, 'west'); r.chandelier(6, 9); r.trims()
flip('flip_bedroom', 11, 13, 5, 7, _bed)

# ---- the picture at the end of the corridor, and what it is like in it: everything is flat, and has not dried
r = R('painting', 9, 7, 45, kind='painting', mood='uneasy', numbers=F5, part='odd', behind='hotel.behind.steps', weight=12, mirror=False, air='still')
r.shell(z1=17); r.way_in(4); r.runner(cells((3, 1, 5, 14)))
r.fill(1, 1, 16, 7, 5, 16, PAPER); r.fill(1, 1, 16, 7, 1, 16, PANEL)
for x in range(5):
    for y in range(4):
        r.put(2 + x, 1 + y, 16, H + f'canvas[at={x + 5 * y}]')
r.fill(1, 1, 16, 1, 5, 16, h('gilt', axis='y')); r.fill(7, 1, 16, 7, 5, 16, h('gilt', axis='y')); r.fill(1, 5, 16, 7, 5, 16, h('gilt', axis='x'))
r.spot('canvas', 4, 1, 16); r.spot('inside', 4, 1, 21); r.spot('back', 4, 1, 19)
for z, side in ((4, 0), (9, 1), (13, 0)):
    r.shut(0 if side == 0 else 8, z, 'west' if side == 0 else 'east', str(40 + z)); r.sconce(1 if side == 0 else 7, z + 2, 'east' if side == 0 else 'west')
r.picture(1, 7, 'east', 6); r.picture(7, 6, 'west', 6); r.plant(1, 1); r.bench(7, 11, 7, 12, 'west'); r.chandelier(4, 4); r.chandelier(4, 10); r.trims(z1=14)
# inside
r.fill(0, 0, 18, 8, 6, 44, H + 'paint_wall'); r.fill(1, 1, 19, 7, 5, 43, None); r.fill(1, 0, 19, 7, 0, 43, H + 'paint_floor'); r.fill(3, 0, 19, 5, 0, 43, H + 'paint_carpet'); r.fill(0, 6, 18, 8, 6, 44, H + 'paint_ceiling')
for z in range(18, 45):
    r.put(0, 1, z, H + 'paint_panel'); r.put(8, 1, z, H + 'paint_panel')
r.fill(1, 1, 18, 7, 1, 18, H + 'paint_panel'); r.fill(1, 1, 44, 7, 1, 44, H + 'paint_panel')
for x in range(5):                                                               # looking back one sees the picture from behind: the corridor one has come from, just as flat
    for y in range(4):
        r.put(2 + x, 1 + y, 18, H + f'canvas[at={x + 5 * y}]')
for z, x, what, f in ((22, 1, 1, 'south'), (22, 7, 2, 'south'), (24, 2, 0, 'east'), (26, 7, 3, 'south'), (28, 1, 4, 'south'), (30, 6, 0, 'west'), (32, 1, 2, 'south'), (32, 7, 1, 'south'), (35, 2, 3, 'east'), (37, 7, 4, 'west'), (39, 1, 1, 'south'), (41, 7, 2, 'south')):
    r.put(x, 1, z, h('flat', what=what, facing=f))
for z in (25, 33, 40):
    r.put(0, 1, z, H + 'paint_panel'); r.put(1, 1, z, h('flat', what=5, facing='east')) if r.free(1, 1, z) else None; r.put(7, 1, z + 1, h('flat', what=5, facing='west')) if r.free(7, 1, z + 1) else None
for z in (21, 27, 34, 41):
    r.put(4, 5, z, 'minecraft:light[level=13]')
r.way_out(4)

# ================================================================================================ the winter garden
GREEN = ('minecraft:fern', 'minecraft:grass', 'minecraft:azure_bluet', 'minecraft:lily_of_the_valley', 'minecraft:allium', 'minecraft:oxeye_daisy', 'minecraft:azalea', 'minecraft:flowering_azalea', 'minecraft:fern', 'minecraft:grass')
LEAVES = ('minecraft:azalea_leaves[persistent=true]', 'minecraft:flowering_azalea_leaves[persistent=true]')
def grown(r, seed, much=0.5, roof=True, y1=None):
    """Lets a room grow: ivy up its walls, moss over its floor, what flowers in the moss, berries that shine under a roof of glass. The way through is left as it is."""
    top = (r.sy - 2) if y1 is None else y1
    way = {(q[1], q[3]) for q in r.spots if q[0] in ('in', 'out', 'shut', 'exit_door')}
    near_ = {(x + dx, z + dz) for x, z in way for dx, dz in list(STEP.values()) + [(0, 0)]}
    for (x, y, z), v in list(r.g.items()):
        if roof and v == CEIL and 1 < x < r.sx - 2 and 1 < z < r.sz - 2:
            r.put(x, y, z, H + 'garden_glass')
        elif v == FLOOR and 0 < x < r.sx - 1 and 0 < z < r.sz - 1 and _field(x, z, seed) > 1.0 - much * 0.95 and (x, y + 1, z) not in r.carpets:
            r.put(x, y, z, 'minecraft:moss_block')
    for x in range(1, r.sx - 1):
        for z in range(1, r.sz - 1):
            for y in range(1, top + 1):
                if (x, z) in near_ and y < 4:
                    continue
                here = r.g.get((x, y, z), '')
                if here and not any(k in here for k in ('skirting', 'cornice')):
                    continue
                f = next((d for d in ('south', 'north', 'east', 'west') if r.wall(x + STEP[OPP[d]][0], y, z + STEP[OPP[d]][1])), None)
                if f and _field(x * 1.0 + z, y * 1.3 + (0 if f in ('south', 'north') else 40), seed + 3, 2.6) + (y - 2) * 0.05 > 1.02 - much * 0.72:
                    r.put(x, y, z, h('ivy', facing=f, bloom=str(_h(x, y, z, seed) > 0.72).lower()))
            if (x, z) in near_ or not r.free(x, 1, z) or (x, 1, z) in r.carpets:
                continue
            if r.g.get((x, 0, z)) == 'minecraft:moss_block':
                k = _h(x, 1, z, seed + 5)
                if k < 0.42:
                    r.put(x, 1, z, GREEN[int(_h(x, 2, z, seed + 7) * len(GREEN))])
                elif k < 0.62:
                    r.put(x, 1, z, 'minecraft:moss_carpet')
    for x in range(2, r.sx - 2):
        for z in range(2, r.sz - 2):
            if r.free(x, top, z) and _h(x, 9, z, seed + 9) > 0.90 and all(r.free(x, y, z) for y in range(3, top + 1)):
                ln = 1 + int(_h(x, 8, z, seed) * (top - 3))
                for k in range(ln):
                    if top - k >= 3:
                        r.put(x, top - k, z, 'minecraft:cave_vines_plant[berries=' + str(_h(x, top - k, z, seed + 11) > 0.35).lower() + ']')
    return r

def tree(r, x, z, hgt=4, y=1, log='minecraft:cherry_log[axis=y]', leaves=LEAVES, wide=2):
    r.put(x, y - 1, z, 'minecraft:rooted_dirt') if y - 1 >= 0 else None
    for k in range(hgt):
        r.put(x, y + k, z, log)
    for dx in range(-wide, wide + 1):
        for dz in range(-wide, wide + 1):
            for dy in range(-1, 2):
                q = (x + dx, y + hgt - 1 + dy, z + dz)
                if abs(dx) + abs(dz) + abs(dy) * 1.2 > wide + 0.9 or not (0 < q[0] < r.sx - 1 and 0 < q[2] < r.sz - 1 and q[1] < r.sy - 1) or not r.free(*q):
                    continue
                r.put(*q, leaves[1] if _h(*q, 77) > 0.6 else leaves[0])
    return r

def garden(src, name, seed, much=0.55, **kw):
    r = again(src, name, F6, behind=kw.pop('behind', 'hotel.behind.garden'), air=kw.pop('air', 'garden'), sky='stars', **kw)
    return grown(r, seed, much)
garden('bedroom_small', 'garden_bedroom', 501, staff=['oversleeper', 'matron'], weight=9)
garden('bedroom_twin', 'garden_twin', 502, staff=['matron', 'oversleeper'], weight=9)
garden('sitting_room', 'garden_sitting', 503, staff=['oversleeper', 'bellhop'], weight=9)
garden('breakfast_room', 'garden_breakfast', 504, staff=['oversleeper', 'neighbour'], weight=9)
garden('gallery', 'garden_gallery', 505, staff=['paperer', 'neighbour'], weight=9)
garden('reading_room', 'garden_reading', 506, staff=['neighbour', 'oversleeper'], weight=9)
garden('bathroom', 'garden_bathroom', 507, staff=['bellhop', 'neighbour'], weight=8)
garden('corridor_bend', 'garden_bend', 508, staff=['cart', 'neighbour'], weight=9)
garden('rain_corridor', 'garden_corridor', 509, staff=['cart', 'oversleeper'], weight=9)

r = near('garden_hall', 19, 11, 24, 5, 13, numbers=F6, part='plain', behind='hotel.behind.garden', weight=13, staff=['oversleeper'], sky='stars', air='garden')
r.shell(paper=H + 'garden_glass', panel=H + 'panel_{wood}', ceil=H + 'garden_glass', floor='{tile}')
for x, z in ((0, 0), (18, 0), (0, 23), (18, 23), (0, 8), (18, 8), (0, 16), (18, 16), (9, 0), (9, 23)):
    r.fill(x, 1, z, x, 9, z, h('column', axis='y'))
r.fill(3, 1, 0, 7, 4, 0, PAPER); r.fill(3, 1, 0, 7, 1, 0, PANEL); r.fill(11, 1, 23, 15, 4, 23, PAPER); r.fill(11, 1, 23, 15, 1, 23, PANEL); r.way_in(5)
for x0, z0, x1, z1 in ((1, 4, 3, 14), (8, 2, 12, 8), (7, 13, 11, 19), (15, 5, 17, 18), (1, 18, 4, 22)):   # beds of earth between the paths
    r.fill(x0, 0, z0, x1, 0, z1, 'minecraft:moss_block')
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            k = _h(x, 1, z, 601)
            if k < 0.55:
                r.put(x, 1, z, GREEN[int(_h(x, 2, z, 603) * len(GREEN))])
tree(r, 10, 5, 6, wide=3); tree(r, 2, 10, 5); tree(r, 9, 16, 6, wide=3); tree(r, 16, 12, 5); tree(r, 2, 20, 4)
r.bench(13, 3, 13, 5, 'east') if False else None; r.put(13, 1, 10, h('banquette', facing='west', color='{cloth}')); r.put(13, 1, 11, h('banquette', facing='west', color='{cloth}')); r.table(6, 9, h('table_lamp', facing='south', color='{shade}', lit='true')); r.chair(5, 9, 'east', plaid=True) if False else r.chair(6, 11, 'north', plaid=True); r.put(14, 1, 20, h('nightstand', facing='north')) if False else None
for x, z in ((6, 4), (13, 7), (5, 16), (13, 20)):
    r.put(x, 9, z, 'minecraft:chain[axis=y]'); r.put(x, 8, z, 'minecraft:chain[axis=y]'); r.put(x, 7, z, h('chandelier', lit='true'))
r.sconce(3, 1, 'south'); r.sconce(7, 1, 'south'); r.sconce(11, 22, 'north'); r.sconce(15, 22, 'north')
for x, z, n in ((4, 6, 4), (14, 9, 5), (6, 19, 3), (12, 12, 4), (17, 2, 5)):
    for k in range(n):
        r.put(x, 9 - k, z, 'minecraft:cave_vines_plant[berries=' + ('true' if (k + x) % 2 else 'false') + ']') if r.free(x, 9 - k, z) else None

r = near('garden_pond', 17, 9, 20, 3, 13, numbers=F6, part='plain,key', behind='hotel.behind.water', weight=11, staff=['oversleeper'], sky='stars', air='garden')
r.fill(4, 0, 6, 12, 0, 14, 'minecraft:water') if False else None
for x in range(3, 14):                                                           # a pond with a bridge over it; what flowers on it is as large as a plate
    for z in range(6, 15):
        if ((x - 8) / 5.4) ** 2 + ((z - 10) / 4.6) ** 2 < 1.0:
            r.put(x, 0, z, 'minecraft:water')
            if _h(x, 0, z, 611) > 0.74 and x not in (7, 8, 9):
                r.put(x, 1, z, 'minecraft:lily_pad')
for z in range(6, 15):
    r.put(8, 1, z, '{stairs}[facing=south]' if z == 6 else '{stairs}[facing=north]' if z == 14 else h('panel_{wood}'))
    if 6 < z < 14:
        r.put(7, 1, z, '{fence}') if False else None
r.runner(cells((3, 1, 3, 4), (3, 4, 8, 4), (8, 4, 8, 5), (8, 15, 8, 16), (8, 16, 13, 16), (13, 16, 13, 18)))
r.dresser(1, 5, 'east'); r.nightstand(1, 8, 'east'); r.wardrobe(15, 4, 'west'); r.bench(15, 8, 15, 10, 'west'); r.dresser(15, 13, 'west', h('table_lamp', facing='west', color='{shade}', lit='true')); r.case(2, 16, 'large', 'east'); r.case(1, 13, 'medium', 'east'); r.sconce(6, 1, 'south', y=4); r.sconce(1, 11, 'east', y=4); r.sconce(15, 12, 'west', y=4); r.sconce(10, 18, 'north', y=4)
tree(r, 12, 3, 5); tree(r, 3, 17, 5); grown(r, 613, 0.6)

r = near('garden_alley', 13, 9, 25, 6, 6, numbers=F6, part='plain', behind='hotel.behind.garden', weight=11, staff=['cart', 'oversleeper'], sky='stars', air='garden')
r.runner(cells((5, 1, 7, 23)))                                                   # two rows of trees, and small doors on them that are not ripe
for i, z in enumerate((3, 8, 13, 18)):
    for x in (2, 10):
        tree(r, x, z + (1 if x == 10 else 0), 5)
for x, z, s, y in ((3, 4, 0, 3), (9, 6, 1, 3), (1, 9, 1, 3), (9, 10, 0, 3), (3, 13, 2, 2) if False else (3, 13, 1, 3), (11, 14, 0, 3), (3, 19, 0, 3), (9, 19, 1, 3)):
    if r.free(x, y, z):
        r.put(x, y, z, h('bud', size=s, facing='south'))
r.bench(1, 6, 1, 6, 'east'); r.bench(11, 11, 11, 12, 'west'); r.dresser(1, 16, 'east'); r.nightstand(11, 21, 'west', lamp=False); r.wardrobe(1, 21, 'east')
for z in (3, 9, 15, 21):
    r.put(6, 7, z, 'minecraft:chain[axis=y]'); r.put(6, 6, z, 'minecraft:chain[axis=y]'); r.put(6, 5, z, h('chandelier', lit='true'))
grown(r, 617, 0.62); r.go((6, 1), (6, 23))

r = near('garden_cosy', 13, 8, 14, 4, 8, kind='cozy', mood='cozy', numbers=F6, part='cozy', behind='hotel.behind.fire', weight=10, sky='stars')
r.rug(4, 5, 8, 9); r.chair(4, 7, 'east', plaid=True); r.chair(8, 6, 'west', plaid=True); r.chair(6, 9, 'north', plaid=True); r.table(6, 7, h('tea_set', facing='south', full='true')); r.spot('tea', 6, 2, 7); r.table(8, 8, h('table_lamp', facing='west', color='{shade}', lit='true'))
r.fill(11, 1, 6, 11, 4, 6, 'minecraft:bricks'); r.fill(11, 1, 8, 11, 4, 8, 'minecraft:bricks'); r.fill(11, 2, 7, 11, 4, 7, 'minecraft:bricks'); r.put(11, 1, 7, h('hearth', facing='west', lit='true')); r.put(12, 1, 7, 'minecraft:bricks')
for z in (6, 7, 8):
    r.put(10, 3, z, h('mantel', facing='west'))
r.put(10, 4, 6, 'minecraft:candle[candles=3,lit=true]'); r.put(10, 4, 8, 'minecraft:potted_azalea_bush'); r.dresser(1, 5, 'east', h('radio', facing='east')); r.dresser(1, 6, 'east', 'minecraft:cake'); r.bench(1, 10, 1, 12, 'east'); r.table(2, 11, h('tea_set', facing='east', full='true')); r.spot('tea', 2, 2, 11)
tree(r, 10, 11, 5); tree(r, 2, 2, 5); r.sconce(6, 1, 'south', y=4); r.sconce(1, 8, 'east', y=4); r.put(6, 6, 6, 'minecraft:chain[axis=y]'); r.put(6, 5, 6, h('chandelier', lit='true')); r.spot('cat', 7, 1, 8, 'north', '0.0625'); r.trims(corn=False); grown(r, 619, 0.5)

r = near('garden_sleepers', 17, 8, 24, 4, 12, kind='sleepers', mood='scary', numbers=F6, part='dread', behind='hotel.behind.snore', weight=10, sky='stars', air='dread')
r.runner(cells((4, 1, 4, 10), (4, 10, 12, 10), (12, 11, 12, 22)))                 # they have slept here for so long that it has grown over them
for x, z, f in ((7, 4, 'west'), (2, 7, 'east'), (8, 8, 'south'), (6, 13, 'north'), (10, 14, 'east'), (14, 16, 'west'), (10, 20, 'east')):
    r.chair(x, z, f); r.spot('oversleeper', x, 1, z, f)
tree(r, 13, 5, 5); tree(r, 3, 16, 5); tree(r, 8, 18, 5); r.dresser(1, 12, 'east'); r.wardrobe(15, 9, 'west'); r.nightstand(15, 20, 'west', lamp=False); r.dresser(1, 21, 'east'); r.table(9, 4, h('table_lamp', facing='south', color='{shade}', lit='false')); r.table(5, 15, h('table_lamp', facing='south', color='{shade}', lit='false')); r.table(14, 13, h('table_lamp', facing='south', color='{shade}', lit='false'))
r.sconce(2, 1, 'south', y=4); r.sconce(14, 22, 'north', y=4); r.sconce(1, 10, 'east', lit=False); r.sconce(15, 12, 'west', lit=False); r.trims(corn=False); grown(r, 621, 0.8)
for q, v in list(r.g.items()):                                                   # and nothing shines in it
    if 'cave_vines_plant' in v:
        r.put(*q, 'minecraft:cave_vines_plant[berries=false]')

# ---- doors grow on this tree. A door is ripe when its number is the right one
r = near('door_tree', 19, 12, 20, 4, 4, kind='door_tree', mood='uneasy', numbers=F6, part='odd', behind='hotel.behind.garden', weight=12, sky='stars', air='garden')
r.args['walled'] = True                                                          # (there is no way out in the wall: it hangs on a bough)
for x in range(6, 14):
    for z in range(6, 14):
        r.put(x, 0, z, 'minecraft:moss_block')
for k in range(7):
    for dx, dz in ((0, 0), (1, 0), (0, 1), (1, 1)):
        r.put(9 + dx, 1 + k, 9 + dz, 'minecraft:cherry_wood')
for x0, z0, x1, z1 in ((3, 10, 8, 10), (11, 9, 16, 9), (10, 4, 10, 8), (9, 11, 9, 16)):                       # four boughs
    ax = 'x' if z0 == z1 else 'z'
    r.fill(x0, 7, z0, x1, 7, z1, f'minecraft:cherry_log[axis={ax}]')
for x in range(2, 18):
    for z in range(2, 18):
        d = min(abs(x - 9.5) + abs(z - 9.5) * 0.45, abs(z - 9.5) + abs(x - 9.5) * 0.45)
        for y in (7, 8, 9, 10):
            if r.free(x, y, z) and d < (6.6, 7.4, 5.8, 3.6)[y - 7] - _h(x, y, z, 631) * 2.0 and not (y == 7 and d < 2.4):
                r.put(x, y, z, LEAVES[1] if _h(x, y, z, 633) > 0.55 else LEAVES[0])
for i, (x, z, f) in enumerate(((4, 10, 'south'), (15, 9, 'south'), (10, 5, 'west'), (9, 15, 'east'))):        # and on each of them a door
    r.put(x, 6, z, None); r.spot('bud', x, 6, z, f)
    for y in (4, 5):
        r.put(x, y, z, None)
for x in range(14, 18):                                                          # water to give them
    for z in range(14, 18):
        if (x - 15.5) ** 2 + (z - 15.5) ** 2 < 4.4:
            r.put(x, 0, z, 'minecraft:water')
r.spot('can', 13, 1, 15, 'west'); r.runner(cells((4, 1, 4, 5))); r.bench(1, 6, 1, 8, 'east'); r.dresser(17, 3, 'west', h('table_lamp', facing='west', color='{shade}', lit='true')); r.wardrobe(1, 13, 'east'); r.sconce(7, 1, 'south', y=4); r.sconce(1, 10, 'east', y=4); r.sconce(17, 8, 'west', y=4); r.sconce(8, 18, 'north', y=4)
for x, z in ((6, 6), (13, 13), (13, 5), (5, 14)):
    r.put(x, 6, z, 'minecraft:cave_vines_plant[berries=true]'); r.put(x, 5, z, 'minecraft:cave_vines_plant[berries=true]') if r.free(x, 5, z) else None
grown(r, 637, 0.5)
for i, (x, z) in enumerate(((4, 10), (15, 9), (10, 5), (9, 15))):                 # (nothing grows where a door is to hang or to stand)
    for y in range(1, 7):
        r.put(x, y, z, None)
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            for y in (1, 2, 3):
                if not r.free(x + dx, y, z + dz) and not r.wall(x + dx, y, z + dz) and 'log' not in r.g[x + dx, y, z + dz]:
                    r.put(x + dx, y, z + dz, None)

# ---- a bed as high as a house. Somebody lies in it
r = R('giant', 33, 26, 40, kind='giant', mood='uneasy', numbers=F6, part='odd', behind='hotel.behind.giant', weight=12, sky='moon', air='dread')
r.shell(); r.way_in(16); r.way_out(16)
BX0, BX1, BZ0, BZ1 = 7, 25, 9, 33                                                # the bed: its legs, its frame, the boards under the mattress
for x in (BX0, BX1 - 2):
    for z in (BZ0, BZ1 - 2):
        r.fill(x, 1, z, x + 2, 8, z + 2, h('panel_{wood}'))
r.fill(BX0, 8, BZ0, BX1, 9, BZ1, h('panel_{wood}')); r.fill(BX0 + 1, 8, BZ0 + 1, BX1 - 1, 8, BZ1 - 1, h('parquet_dark'))
r.fill(BX0, 10, BZ1 - 1, BX1, 18, BZ1, h('panel_{wood}')); r.fill(BX0, 10, BZ0, BX1, 12, BZ0 + 1, h('panel_{wood}')); r.fill(BX0, 18, BZ1 - 1, BX1, 18, BZ1, h('gilt', axis='x'))
r.fill(BX0 + 1, 10, BZ0 + 2, BX1 - 1, 12, BZ1 - 2, 'minecraft:white_wool'); r.fill(BX0 + 3, 13, BZ1 - 8, BX1 - 3, 14, BZ1 - 2, 'minecraft:white_wool'); r.fill(BX0 + 4, 15, BZ1 - 7, BX1 - 4, 15, BZ1 - 3, 'minecraft:snow_block')
for x in range(BX0 + 1, BX1):                                                    # the blanket, over a hill that is somebody
    for z in range(BZ0 + 2, BZ1 - 9):
        u, v = (x - 16) / 8.0, (z - 21) / 11.0
        top = 13 + int(round(max(0.0, 1 - u * u) ** 0.5 * (3.2 if v < 0.55 else 4.0) * (1 - max(0.0, -v - 0.4) * 0.8)))
        for y in range(13, min(top, 18) + 1):
            r.put(x, y, z, 'minecraft:blue_wool' if (x // 3 + z // 3) % 2 else 'minecraft:light_blue_wool')
for z in range(BZ0 + 2, BZ1 - 9):                                                # it hangs over the edges
    for x in (BX0, BX1):
        for y in range(10, 14):
            r.put(x, y, z, 'minecraft:blue_wool' if (x // 3 + z // 3) % 2 else 'minecraft:light_blue_wool')
r.spot('giant', 16, 16, 27, 'south'); r.spot('hand', 5, 9, 24, 'west'); r.spot('head', 16, 16, 29, 'south')
# slippers as large as boats, a nightstand like a tower, a lamp on it like a lighthouse
for x0 in (4, 10):
    r.fill(x0, 1, 4, x0 + 3, 1, 9, 'minecraft:brown_wool'); r.fill(x0, 2, 4, x0 + 3, 2, 6, 'minecraft:brown_wool'); r.fill(x0 + 1, 2, 6, x0 + 2, 2, 6, 'minecraft:red_wool'); r.put(x0 + 1, 3, 5, 'minecraft:white_wool'); r.put(x0 + 2, 3, 5, 'minecraft:white_wool')
r.fill(27, 1, 27, 31, 10, 32, h('panel_{wood}')); r.fill(27, 11, 26, 31, 11, 33, h('parquet_dark')); r.fill(27, 3, 27, 27, 5, 32, h('panel_{wood}')); r.fill(26, 6, 29, 26, 7, 30, h('gilt', axis='y'))
r.fill(28, 12, 29, 30, 12, 31, h('gilt', axis='y')); r.fill(29, 13, 30, 29, 15, 30, h('gilt', axis='y')); r.fill(27, 16, 28, 31, 18, 32, 'minecraft:white_wool'); r.fill(28, 15, 29, 30, 15, 31, None); r.fill(28, 16, 29, 30, 17, 31, 'minecraft:shroomlight'); r.put(29, 14, 30, h('gilt', axis='y'))
r.fill(1, 0, 1, 31, 0, 38, h('parquet_dark'))
for z in range(3, 38):                                                           # a bedside rug, and boards that creak
    for x in range(12, 21):
        if z < 38:
            r.runner([(x, z)], colour='{runner}') if 5 < z < 36 else None
for x, z in ((14, 8), (15, 8), (17, 13), (18, 13), (19, 13), (13, 18), (14, 18), (15, 18), (16, 23), (17, 23), (18, 23), (13, 28), (14, 28), (18, 30), (17, 30), (16, 34), (15, 34)):
    r.spot('creaks', x, 0, z)
for x, z in ((3, 14), (29, 6), (3, 30), (28, 18)):
    r.put(x, 1, z, h('table')); r.put(x, 2, z, h('table_lamp', facing='south', color='{shade}', lit='true'))
r.dresser(1, 20, 'east'); r.wardrobe(31, 12, 'west'); r.nightstand(1, 34, 'east'); r.sconce(14, 1, 'south'); r.sconce(18, 1, 'south'); r.sconce(14, 38, 'north'); r.sconce(18, 38, 'north')
for z in (12, 20, 28):
    r.window(0, z, 0, z + 3, y0=8, y1=18, drape=False)
r.fill(0, 7, 0, 32, 7, 0, PANEL); r.trims(top=24)

# ---- the room where one's body lies. The house copies it (OwnRoom); here is only the box it is put into
r = R('own_bedroom', 21, 12, 27, kind='own', mood='uneasy', numbers=F6, part='odd', behind='hotel.behind.clock', weight=12, mirror=False, sky='stars', air='still')
r.fill(0, 0, 0, 20, 11, 26, h('velvet')); r.fill(9, 1, 1, 11, 3, 3, None); r.fill(9, 1, 23, 11, 3, 25, None); r.fill(9, 0, 0, 11, 0, 3, FLOOR); r.fill(9, 0, 23, 11, 0, 26, FLOOR); r.way_in(10); r.way_out(10)
r.fill(1, 1, 4, 19, 10, 22, None); r.fill(1, 0, 4, 19, 0, 22, FLOOR); r.curtain(10, 3); r.curtain(10, 23); r.runner([(10, 1), (10, 2), (10, 24), (10, 25)], colour='red'); r.put(9, 1, 1, h('sconce', facing='east', lit='true')) if False else None
r.sconce(9, 2, 'east'); r.sconce(11, 2, 'west'); r.sconce(9, 24, 'east'); r.sconce(11, 24, 'west'); r.spot('home', 1, 1, 4); r.spot('home_to', 19, 10, 22)

# ================================================================================================ landings
r = landing('landing_30', decor='landing_30')
r.tall('vending', 1, 17, 'east', lit='true'); r.bench(1, 19, 3, 19, 'north'); r.window(1, 21, 4, 21, front='north'); r.table(4, 19, h('table_lamp', facing='north', color='{shade}', lit='true')); r.spot('cat', 2, 1, 19, 'north', '0.44')
for z in (5, 6, 7):
    for y in (1, 2, 3):
        r.put(1, y, z, ('minecraft:white_wool', '{linen}', 'minecraft:light_gray_wool')[(y + z) % 3]) if y < 4 - (z == 7) else None
hang(r, 9, 1, 4); r.window(16, 6, 16, 8, front='west'); r.chair(14, 6, 'south', plaid=True); r.chair(14, 8, 'north', plaid=True); r.table(14, 7, h('tea_set', facing='west', full='true')); r.spot('tea', 14, 2, 7); r.rug(12, 6, 13, 8, colour='{runner}'); r.plant(15, 5); r.plant(15, 20); r.nightstand(15, 17, 'west'); r.table(12, 19, 'dreamrift:music_box'); r.spot('music', 12, 2, 19); r.picture(15, 18, 'west', 4)
def lights(r):
    for z in (7, 13, 18):
        r.chandelier(8, z)
    r.sconce(6, 5, 'south'); r.sconce(10, 5, 'south'); r.sconce(6, 20, 'north'); r.sconce(10, 20, 'north'); r.trims(z0=5, z1=20)
lights(r)

r = landing('landing_40', decor='landing_40')
for z in (6, 7, 8, 9):                                                           # portholes: behind them is the water, and it is quite dry in here
    for y in (2, 3):
        r.put(0, y, z, 'minecraft:glass')
r.bench(1, 5, 1, 9, 'east'); r.tall('vending', 1, 17, 'east', lit='true'); r.wide('bath', 1, 19, 'east') if False else r.bench(2, 20, 4, 20, 'north'); r.table(1, 20, h('table_lamp', facing='north', color='{shade}', lit='true')); r.spot('cat', 3, 1, 20, 'north', '0.44')
for z in (17, 18, 19):
    for y in (2, 3):
        r.put(16, y, z, 'minecraft:glass')
r.chair(14, 6, 'south', plaid=True); r.chair(14, 8, 'north', plaid=True); r.table(14, 7, h('tea_set', facing='west', full='true')); r.spot('tea', 14, 2, 7); r.rug(12, 6, 13, 8, colour='{runner}'); r.put(12, 1, 5, h('umbrella_stand', facing='south')); r.plant(15, 5); r.table(12, 19, 'dreamrift:music_box'); r.spot('music', 12, 2, 19); r.nightstand(15, 20, 'north'); lights(r)

r = landing('landing_50', decor='landing_50')
r.tall('vending', 1, 17, 'east', lit='true'); r.bench(1, 19, 3, 19, 'north'); r.table(4, 19, h('table_lamp', facing='north', color='{shade}', lit='true')); r.spot('cat', 2, 1, 19, 'north', '0.44'); r.window(16, 6, 16, 8, front='west'); r.chair(14, 6, 'south', plaid=True); r.chair(14, 8, 'north', plaid=True); r.table(14, 7, h('tea_set', facing='west', full='true')); r.spot('tea', 14, 2, 7); r.rug(12, 6, 13, 8, colour='{runner}')
# (half of its furniture has come down again; the other half is still up there)
r.put(2, 4, 6, h('turned_armchair', facing='east', color='{cloth}', plaid='false')); r.put(4, 4, 6, h('turned_armchair', facing='west', color='{cloth}', plaid='false')); r.put(3, 4, 6, h('turned_table', facing='south')); r.put(3, 3, 6, h('turned_table_lamp', facing='south', color='{shade}', lit='true')); r.put(1, 4, 8, h('turned_dresser', facing='east', open='false')); r.wardrobe(1, 7, 'east'); r.plant(1, 5)
r.plant(15, 5); r.plant(15, 20); r.table(12, 19, 'dreamrift:music_box'); r.spot('music', 12, 2, 19); r.nightstand(15, 17, 'west'); r.picture(15, 18, 'west', 7); lights(r)

r = landing('landing_60', decor='landing_60')
r.fill(2, 5, 6, 14, 5, 9, H + 'garden_glass'); r.fill(6, 5, 16, 14, 5, 19, H + 'garden_glass'); r.tall('vending', 1, 17, 'east', lit='true'); r.bench(1, 19, 3, 19, 'north'); r.table(4, 19, h('table_lamp', facing='north', color='{shade}', lit='true')); r.spot('cat', 2, 1, 19, 'north', '0.44'); r.window(16, 6, 16, 8, front='west', drape=False); r.chair(14, 6, 'south', plaid=True); r.chair(14, 8, 'north', plaid=True); r.table(14, 7, h('tea_set', facing='west', full='true')); r.spot('tea', 14, 2, 7); r.rug(12, 6, 13, 8, colour='{runner}')
r.table(12, 19, 'dreamrift:music_box'); r.spot('music', 12, 2, 19); r.nightstand(15, 17, 'west'); r.plant(1, 5); r.plant(1, 7); r.plant(15, 5); r.plant(15, 20); lights(r); r.args['sky'] = 'stars'
for q in list(r.g):
    pass
grown(r, 641, 0.42, roof=False)

# ================================================================================================ what they are dressed in: the higher, the more of the violet and the indigo of the plane
def _d(*a, sheet='white', **kw):
    d = decor(*a, **kw)
    d['values']['sheet'] = sheet
    return d
for _v in DECORS.values():
    _v['values'].setdefault('sheet', 'white')
DECORS.update({
    'starch': _d('stripe_white', 'sprig_light_blue', 'cream', 'cream', 'parquet_light', 'light_blue', 'light_blue', 'white', numbers=F3),
    'lavender': _d('sprig_purple', 'stripe_light_gray', 'cream', 'cream', 'parquet_light', 'purple', 'purple', 'white', numbers=F3),
    'blueing': _d('lozenge_light_blue', 'stripe_white', 'cream', 'navy', 'parquet_light', 'blue', 'blue', 'light_blue', numbers=F3, sheet='light_blue'),
    'tea_rose': _d('sprig_pink', 'stripe_white', 'cream', 'cream', 'parquet_light', 'pink', 'pink', 'white', numbers=F3, sheet='white'),
    'pewter': _d('stripe_light_gray', 'lozenge_gray', 'navy', 'navy', 'parquet_dark', 'gray', 'light_gray', 'white', numbers=F3),
    'tide': _d('fan_cyan', 'stripe_cyan', 'walnut', 'walnut', 'parquet_dark', 'cyan', 'cyan', 'blue', numbers=F4, tile=H + 'tiles_green'),
    'deep': _d('moth_blue', 'lozenge_blue', 'navy', 'navy', 'parquet_dark', 'blue', 'blue', 'cyan', numbers=F4),
    'lagoon': _d('fan_light_blue', 'stripe_white', 'cream', 'cream', 'parquet_light', 'cyan', 'light_blue', 'white', numbers=F4),
    'wreck': _d('damask_green', 'stripe_green', 'walnut', 'mahogany', 'parquet_dark', 'green', 'brown', 'green', numbers=F4, tile=H + 'tiles_green'),
    'nacre': _d('fan_purple', 'moth_light_blue', 'navy', 'navy', 'parquet_dark', 'purple', 'purple', 'blue', numbers=F4),
    'dizzy': _d('lozenge_orange', 'stripe_yellow', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'orange', 'orange', numbers=F5),
    'topsy': _d('fan_magenta', 'stripe_purple', 'walnut', 'mahogany', 'parquet_dark', 'purple', 'purple', 'magenta', numbers=F5),
    'heads': _d('stripe_red', 'lozenge_red', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'red', 'red', numbers=F5),
    'tails': _d('stripe_blue', 'lozenge_blue', 'navy', 'navy', 'parquet_light', 'blue', 'blue', 'blue', numbers=F5),
    'acrobat': _d('lozenge_magenta', 'stripe_pink', 'cream', 'cream', 'parquet_light', 'magenta', 'magenta', 'pink', numbers=F5),
    'orangery': _d('sprig_lime', 'stripe_green', 'cream', 'cream', 'tiles_green', 'green', 'green', 'white', numbers=F6, tile=H + 'tiles_green'),
    'fernery': _d('damask_green', 'sprig_green', 'walnut', 'walnut', 'parquet_dark', 'green', 'green', 'green', numbers=F6, tile=H + 'tiles_green'),
    'nightgarden': _d('moth_purple', 'sprig_purple', 'navy', 'navy', 'parquet_dark', 'purple', 'purple', 'blue', numbers=F6),
    'glasshouse': _d('stripe_white', 'sprig_green', 'cream', 'cream', 'parquet_light', 'green', 'green', 'white', numbers=F6, tile=H + 'tiles_green'),
    'moonflower': _d('moth_blue', 'fan_blue', 'navy', 'walnut', 'parquet_dark', 'blue', 'light_blue', 'purple', numbers=F6),
    'landing_30': _d('sprig_purple', 'stripe_white', 'cream', 'cream', 'parquet_light', 'purple', 'purple', 'white', ceiling=H + 'ceiling'),
    'landing_40': _d('fan_light_blue', 'lozenge_blue', 'navy', 'navy', 'parquet_dark', 'blue', 'blue', 'light_blue', ceiling=H + 'ceiling'),
    'landing_50': _d('fan_magenta', 'stripe_purple', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'magenta', 'purple', ceiling=H + 'ceiling'),
    'landing_60': _d('moth_purple', 'sprig_green', 'walnut', 'walnut', 'parquet_dark', 'green', 'green', 'purple', ceiling=H + 'ceiling', tile=H + 'tiles_green'),
})

FLOORS.update({
    'floor_03': {'numbers': [21, 30], 'staff': 62, 'who': ['matron', 'bellhop', 'cart', 'paperer'],
                 'places': [['plain'], ['lesson_matron|key'], ['odd'], ['plain'], ['cozy'], ['key'], ['odd'], ['dread'], ['plain'], ['plain', 'key']], 'shuffle': [[4, 6], [7, 8, 9]]},
    'floor_04': {'numbers': [31, 40], 'staff': 60, 'who': ['oversleeper', 'bellhop', 'cart'],
                 'places': [['plain'], ['lesson_oversleeper|plain'], ['key'], ['odd'], ['plain'], ['cozy'], ['plain'], ['dread'], ['key'], ['plain']], 'shuffle': [[3, 4], [7, 8, 9]]},
    'floor_05': {'numbers': [41, 50], 'staff': 64, 'who': ['neighbour', 'bellhop', 'paperer'],
                 'places': [['plain'], ['lesson_neighbour|plain'], ['odd'], ['key'], ['plain'], ['cozy'], ['odd'], ['dread'], ['plain'], ['odd', 'key']], 'shuffle': [[3, 4], [7, 8], [9, 10]]},
    'floor_06': {'numbers': [51, 60], 'staff': 66, 'who': ['oversleeper', 'matron', 'neighbour', 'bellhop', 'cart', 'paperer'],
                 'places': [['plain'], ['odd'], ['plain'], ['key'], ['odd'], ['cozy'], ['plain'], ['dread'], ['odd'], ['key', 'plain']], 'shuffle': [[2, 3], [7, 8], [9, 10]]},
})
