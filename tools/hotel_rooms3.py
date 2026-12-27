# The rooms of the floors 61 to 100, read by hotel_rooms.py in its names: the floor after lights out, the left luggage, the floor of yesterday, the floor that is made of the guest, and the ballroom.
F7, F8, F9, F10 = (61, 70), (71, 80), (81, 90), (91, 99)

def solid(r, x0=1, z0=1, x1=None, z1=None, y1=None):
    """Fills the inside of a room with wall, to be dug out."""
    x1, z1, y1 = r.sx - 2 if x1 is None else x1, r.sz - 2 if z1 is None else z1, r.sy - 2 if y1 is None else y1
    r.fill(x0, 1, z0, x1, y1, z1, PAPER); r.fill(x0, 1, z0, x1, 1, z1, PANEL)
    return r

def dig(r, *boxes, y1=None):
    for x0, z0, x1, z1 in boxes:
        r.fill(x0, 1, z0, x1, r.sy - 2 if y1 is None else y1, z1, None)
    return r

def grid(xs, zs):
    return [(x, z) for z in zs for x in xs]

def lamps(r, *at):
    for x, z in at:
        r.chandelier(x, z)
    return r

def hung_low(r, x, z, y):
    """A chandelier on a chain that comes down from the ceiling to this height."""
    r.put(x, y, z, h('chandelier', lit='true'))
    r.fill(x, y + 1, z, x, r.sy - 2, z, 'minecraft:chain[axis=y]') if y + 1 <= r.sy - 2 else None
    return r

def upturned(r, x, z, front='south'):
    """A table with a chair put up on it, for the floor to be swept."""
    r.table(x, z); r.put(x, 2, z, h('turned_armchair', facing=front, color='{cloth}', plaid='false'))
    return r

def words(r, x, z, n, front='north', y=2):
    """A card from the Porter."""
    r.put(x, y, z, h('note', facing=front, words=n))
    return r

def case_heap(r, x, z, *sizes, front='south', y=1):
    for i, k in enumerate(sizes):
        r.case(x, z, k, front if i % 2 == 0 else RIGHT[front], y + i)
    return r

# ================================================================================================ 61 to 70: the lamps burn only where one has been
def late(src, name, chairs=(), **kw):
    """A room of the floors below after lights out: its curtains are drawn, its chairs stand on the tables, and none of its lamps burns before somebody comes to it."""
    r = again(src, name, F7, lamps='trail', air=kw.pop('air', 'night'), sky=kw.pop('sky', 'moon'), **kw)
    for q, v in list(r.g.items()):
        if 'hotel_curtain' in v:
            r.g[q] = v.replace('open=true', 'open=false')
    for x, z, f in chairs:
        for y in (1, 2):
            r.put(x, y, z, None)
        upturned(r, x, z, f)
    return r

r = R('late_corridor', 13, 6, 31, part='plain', numbers=F7, behind='hotel.behind.steps', weight=13, staff=['cart', 'cart', 'bellhop'], air='night', lamps='trail', sky='moon')
r.shell(); solid(r); r.way_in(3); r.way_out(3)
dig(r, (2, 1, 4, 11), (2, 9, 10, 11), (8, 9, 10, 20), (2, 18, 10, 20), (2, 18, 4, 29))
dig(r, (5, 4, 5, 5), (7, 14, 7, 15), (5, 24, 5, 25), (11, 12, 11, 13), (1, 14, 5, 15))
r.chair(5, 4, 'west'); r.sconce(5, 5, 'west'); r.plant(7, 14); r.sconce(7, 15, 'east'); r.sconce(5, 24, 'west'); r.put(5, 1, 25, h('umbrella_stand', facing='west')); r.wardrobe(11, 12, 'west'); r.sconce(11, 13, 'west')
r.fill(1, 1, 14, 5, 4, 15, PAPER); r.fill(1, 1, 14, 5, 1, 15, PANEL)
r.runner(cells((3, 1, 3, 10), (3, 10, 9, 10), (9, 10, 9, 19), (3, 19, 9, 19), (3, 19, 3, 29)))
lamps(r, (3, 2), (3, 7), (6, 10), (9, 14), (6, 19), (3, 22), (3, 27))
r.shut(1, 3, 'west', '='); r.shut(1, 8, 'west'); r.shut(11, 17, 'east'); r.shut(1, 26, 'west', '='); r.shut(5, 2, 'east') if r.free(5, 1, 2) else None
r.picture(4, 8, 'west', 2) if r.free(4, 3, 8) else None
r.trims(); r.go((3, 1), (3, 10), (9, 10), (9, 19), (3, 19), (3, 29))

r = near('late_dormitory', 19, 6, 22, 9, 9, part='plain,key', numbers=F7, behind='hotel.behind.snore', weight=13, staff=['matron', 'matron', 'matron+neighbour', 'bellhop'], air='night', lamps='trail', sky='moon')
r.runner(cells((9, 1, 9, 20)))
for i, z in enumerate((3, 8, 13, 18)):                                           # eight places, each with walls of cloth about it
    r.bed(3, z, 'west'); r.nightstand(1, z - 1, 'east', lamp=i % 2 == 0); r.bed(15, z, 'east'); r.nightstand(17, z - 1, 'west', lamp=i % 2 == 1)
    r.chair(6, z, 'west', plaid=i % 2 == 1) if i % 2 == 0 else r.dresser(6, z + 1, 'west'); r.chair(12, z, 'east', plaid=i % 2 == 0) if i % 2 else r.dresser(12, z + 1, 'east')
    if i < 3:
        hang(r, z + 2, 1, 6); hang(r, z + 2, 12, 17)
r.wardrobe(1, 20, 'east'); r.wardrobe(17, 20, 'west'); r.linen(1, 1, 1, 'east', own=True); r.linen(17, 1, 1, 'west'); r.picture(1, 8, 'east', 4); r.picture(17, 13, 'west', 8)
lamps(r, (9, 3), (9, 10), (9, 17), (4, 5), (14, 5), (4, 15), (14, 15)); r.sconce(6, 1, 'south'); r.sconce(12, 20, 'north'); r.window(3, 21, 5, 21, front='north', open=False); r.window(13, 21, 15, 21, front='north', open=False); r.trims()

r = near('late_lounge', 21, 7, 17, 5, 15, part='plain,key', numbers=F7, behind='hotel.behind.clock', weight=13, staff=['neighbour', 'bellhop', 'paperer'], air='night', lamps='trail', sky='moon')
r.rug(3, 4, 8, 9); r.rug(12, 7, 17, 12)                                            # the lounge after closing time: the chairs are up on the tables
for x, z, f in ((4, 5, 'south'), (7, 5, 'west'), (4, 8, 'east'), (7, 8, 'north'), (13, 8, 'south'), (16, 8, 'west'), (13, 11, 'east')):
    upturned(r, x, z, f)
r.table(16, 11, h('table_lamp', facing='west', color='{shade}', lit='true')); r.chair(17, 11, 'west', plaid=True); r.spot('tea', 15, 2, 11); r.table(15, 11, h('tea_set', facing='south', full='false'))
r.wide('piano', 19, 4, 'west'); r.bench(1, 11, 1, 14, 'east'); r.table(2, 12, h('table_lamp', facing='east', color='{shade}', lit='true')); r.put(10, 1, 4, h('counter_{wood}', facing='west')); r.put(10, 1, 5, h('counter_{wood}', facing='west')); r.put(10, 1, 6, h('counter_{wood}', facing='west'))
r.put(10, 2, 5, h('table_lamp', facing='west', color='{shade}', lit='true')); r.dresser(12, 4, 'west'); r.dresser(12, 5, 'west', 'minecraft:cake'); r.tall('grand_clock', 10, 15, 'north'); r.plant(1, 1); r.plant(19, 15); r.plant(1, 15); r.wardrobe(19, 8, 'west'); r.nightstand(19, 10, 'west')
r.window(6, 16, 8, 16, y1=4, front='north', open=False); r.window(20, 12, 20, 14, y1=4, front='west', open=False); lamps(r, (6, 7), (14, 10), (10, 13), (15, 3)); r.sconce(3, 1, 'south', y=4); r.sconce(9, 1, 'south', y=4); r.sconce(1, 6, 'east', y=4); r.sconce(17, 15, 'north', y=4); r.picture(1, 4, 'east', 10); r.picture(14, 1, 'south', 7)
r.trims()

r = near('late_library', 17, 9, 23, 4, 12, part='plain,key', numbers=F7, behind='hotel.behind.clock', weight=12, staff=['bellhop', 'neighbour'], air='night', lamps='trail', sky='moon')
for z, x0, x1 in ((4, 1, 6), (4, 10, 13), (9, 4, 9), (9, 13, 15), (14, 1, 5), (14, 9, 12), (18, 6, 14)):   # rows of shelves; one goes round them
    r.fill(x0, 1, z, x1, 5, z, 'minecraft:bookshelf'); r.put(x0, 1, z, h('panel_{wood}')); r.put(x1, 1, z, h('panel_{wood}'))
    for x in range(x0, x1 + 1):
        r.put(x, 6, z, h('panel_{wood}'))
for x, y, z in ((3, 2, 4), (12, 3, 4), (6, 2, 9), (2, 2, 14), (10, 3, 14), (8, 2, 18)):
    r.put(x, y, z, 'minecraft:chiseled_bookshelf[facing=north,slot_0_occupied=true,slot_1_occupied=false,slot_2_occupied=true,slot_3_occupied=true,slot_4_occupied=false,slot_5_occupied=true]')
for x, y, z in ((5, 1, 5), (5, 2, 5), (5, 3, 5), (5, 4, 5), (11, 1, 15), (11, 2, 15), (11, 3, 15), (11, 4, 15)):
    r.put(x, y, z, 'minecraft:ladder[facing=south]')
r.table(12, 7, h('table_lamp', facing='north', color='{shade}', lit='true')); r.chair(11, 7, 'east'); r.table(2, 11, h('table_lamp', facing='east', color='{shade}', lit='true')); r.chair(3, 11, 'west', plaid=True); r.put(14, 1, 12, 'minecraft:lectern[facing=west]'); r.dresser(1, 7, 'east'); r.dresser(15, 16, 'west', h('table_lamp', facing='west', color='{shade}', lit='true'))
r.nightstand(1, 20, 'east'); r.wardrobe(15, 20, 'west'); r.tall('grand_clock', 8, 21, 'north'); r.runner(cells((3, 1, 4, 2), (8, 5, 9, 7), (10, 10, 11, 12), (7, 14, 8, 16)))
lamps(r, (4, 2), (8, 6), (13, 6), (2, 9), (11, 11), (5, 12), (14, 15), (3, 17), (12, 20), (5, 20)); r.sconce(1, 2, 'east'); r.sconce(15, 11, 'west', y=4); r.sconce(1, 13, 'east', y=4); r.window(16, 6, 16, 7, y0=3, y1=6, front='west', open=False); r.window(0, 16, 0, 18, y0=3, y1=6, front='east', open=False); r.trims()

# ---- the way through is where it is dark
def maze(cols, rows, start, end, seed):
    """A maze of cells: a set of openings between neighbours, one way from any cell to any other."""
    todo, seen, open_ = [start], {start}, set()
    k = 0
    while todo:
        c = todo[-1]
        near_ = [(c[0] + dx, c[1] + dz) for dx, dz in ((0, 1), (1, 0), (-1, 0), (0, -1)) if 0 <= c[0] + dx < cols and 0 <= c[1] + dz < rows and (c[0] + dx, c[1] + dz) not in seen]
        if not near_ or c == end and len(todo) > 1:
            todo.pop(); continue
        k += 1
        n = near_[int(_h(c[0], k, c[1], seed) * len(near_)) % len(near_)]
        open_.add((min(c, n), max(c, n))); seen.add(n); todo.append(n)
    return open_

r = R('lamp_maze', 25, 6, 29, mood='uneasy', part='odd', numbers=F7, behind='hotel.behind.steps', weight=12, air='night', lamps='trail')
r.shell(); solid(r)
_open = maze(6, 7, (1, 0), (4, 6), 6101)
_ways = {}
for cx in range(6):
    for cz in range(7):
        dig(r, (1 + cx * 4, 1 + cz * 4, 3 + cx * 4, 3 + cz * 4))
for a, b in _open:
    x0, z0 = 1 + a[0] * 4, 1 + a[1] * 4
    dig(r, (x0, z0, x0 + 2 + (4 if b[0] > a[0] else 0), z0 + 2 + (4 if b[1] > a[1] else 0)))
    _ways.setdefault(a, []).append(b); _ways.setdefault(b, []).append(a)
r.way_in(6); r.way_out(18)
_n = 0
for (cx, cz), to in sorted(_ways.items()):
    x, z = 2 + cx * 4, 2 + cz * 4
    r.chandelier(x, z)
    r.runner([(x + (nx - cx) * k, z + (nz_ - cz) * k) for nx, nz_ in to for k in range(0, 3)])
    if len(to) == 1 and (cx, cz) not in ((1, 0), (4, 6)):                         # a dead end is furnished, so that one has not come for nothing
        dx, dz = cx - to[0][0], cz - to[0][1]
        f = {(0, 1): 'north', (0, -1): 'south', (1, 0): 'west', (-1, 0): 'east'}[dx, dz]
        x2, z2 = x + dx, z + dz
        k = _n % 6; _n += 1
        if k in (0, 3):
            r.dresser(x2, z2, f); r.picture(x2, z2, f, (_n * 5) % 12)
        elif k == 1:
            r.wardrobe(x2, z2, f)
        elif k == 2:
            r.chair(x2, z2, f); r.picture(x2, z2, f, (_n * 7) % 12)
        elif k == 4:
            r.nightstand(x2, z2, f, lamp=False); r.put(x2, 3, z2, h('mirror', facing=f))
        else:
            r.plant(x2, z2)
        for s in (1, -1):
            r.put(x2 + dz * s, 1, z2 + dx * s, h('umbrella_stand', facing=f)) if _n % 3 == 0 and s == 1 else None
r.runner(cells((6, 1, 6, 2), (18, 26, 18, 27))); r.trims(skirt=False)

# ---- there is one light for all the lamps of this hall, and a floor only where there is light
r = R('one_lamp', 17, 20, 36, kind='one_lamp', mood='uneasy', part='odd', numbers=F7, behind='hotel.behind.wind', weight=13, decor='', air='void', span=[1, 4, 15, 31], level=9)
r.fill(0, 0, 0, 16, 0, 35, 'minecraft:black_concrete'); r.fill(0, 19, 0, 16, 19, 35, CEIL)
for x0, z0, x1, z1 in ((0, 0, 16, 0), (0, 35, 16, 35), (0, 0, 0, 35), (16, 0, 16, 35)):
    r.fill(x0, 1, z0, x1, 18, z1, PAPER)
    for y in (1, 4, 10, 16):
        r.fill(x0, y, z0, x1, y, z1, PANEL)
r.fill(1, 9, 1, 15, 9, 34, FLOOR); r.way_in(8, 10); r.way_out(8, 10)
for (x, z) in ((8, 4), (12, 10), (7, 15), (3, 20), (9, 24), (12, 30), (3, 9), (13, 18)):
    r.spot('lamp', x, 12, z); hung_low(r, x, z, 12)
r.fill(14, 1, 20, 15, 9, 22, PANEL); r.put(15, 10, 21, h('dresser', facing='west')); r.put(15, 11, 21, h('mirror', facing='west')); r.put(15, 10, 20, h('suitcase_large', facing='west')); r.put(15, 10, 22, h('suitcase_medium', facing='west'))
r.fill(1, 1, 10, 1, 9, 12, PANEL); r.put(1, 10, 11, h('wardrobe', facing='east', half='lower')); r.put(1, 11, 11, h('wardrobe', facing='east', half='upper')); r.put(1, 10, 10, h('armchair', facing='east', color='{cloth}', plaid='true'))
r.runner([(8, 1), (8, 2), (8, 3), (8, 32), (8, 33), (8, 34)], y=10); r.put(6, 10, 1, h('plant', facing='south', half='lower')); r.put(6, 11, 1, h('plant', facing='south', half='upper')); r.put(11, 10, 34, h('umbrella_stand', facing='north')); r.put(5, 10, 34, h('nightstand', facing='north'))
for x, y, z, f, n in ((0, 6, 8, 'west', '6'), (0, 2, 18, 'west', '61'), (0, 13, 25, 'west', '16'), (16, 6, 13, 'east', '60'), (16, 13, 6, 'east', '1961'), (16, 2, 27, 'east', '9'), (4, 5, 35, 'south', '66'), (12, 13, 35, 'south', '106')):
    r.shut(x, z, f, n, y)
r.trims(y0=10, top=18, corn=True)

# ---- a dormitory in the dark, with somebody on watch in it
r = near('lights_out', 17, 6, 31, 5, 12, kind='lights_out', mood='scary', part='dread', numbers=F7, behind='hotel.behind.linen', weight=12, air='dread', lamps='trail', sky='moon')
for i, z in enumerate((4, 8, 12, 16, 20, 24)):
    r.bed(2, z, 'west'); r.bed(14, z, 'east'); r.bed(7, z, 'east') if i % 2 == 0 else r.bed(9, z, 'west')
    r.nightstand(1, z + 1, 'east', lamp=i % 2 == 0); r.nightstand(15, z + 1, 'west', lamp=i % 2 == 1); r.nightstand(8, z + 1, 'north', lamp=i % 3 == 1)
    if i < 5:
        hang(r, z + 2, 7, 9)
    r.sconce(1, z + 2, 'east') if i % 2 else r.sconce(15, z + 2, 'west')
r.spot('beat', 5, 1, 4, 'south'); r.spot('beat', 5, 1, 27, 'south'); r.spot('beat', 11, 1, 27, 'north'); r.spot('beat', 11, 1, 3, 'north')
lamps(r, (5, 3), (5, 10), (5, 18), (5, 26), (11, 6), (11, 14), (11, 22), (12, 28)); r.wardrobe(1, 28, 'east'); r.wardrobe(15, 1, 'west'); r.linen(1, 1, 1, 'east', own=True); r.linen(1, 2, 1, 'east'); r.linen(8, 1, 28, 'north'); r.linen(8, 2, 28, 'north', own=True); r.dresser(8, 1, 'south')
r.window(1, 30, 3, 30, front='north', open=False); r.runner(cells((5, 1, 5, 28), (11, 3, 12, 3), (12, 27, 12, 29))); r.trims()

# ---- and between them a room for which somebody has made the bed
r = near('night_bed', 13, 6, 12, 5, 9, kind='cozy', mood='cozy', part='cozy', numbers=(61, 99), behind='hotel.behind.fire', weight=9, sky='moon')
r.rug(3, 3, 8, 7); r.bed(10, 6, 'east', colour='{cloth}'); r.nightstand(11, 5, 'west'); r.nightstand(11, 7, 'west', lamp=False); words(r, 11, 7, 0, 'west'); r.spot('cat', 10, 1, 6, 'west', '0.5625')
r.fill(1, 1, 4, 1, 4, 4, 'minecraft:bricks'); r.fill(1, 1, 6, 1, 4, 6, 'minecraft:bricks'); r.fill(1, 2, 5, 1, 4, 5, 'minecraft:bricks'); r.put(1, 1, 5, h('hearth', facing='east', lit='true')); r.put(0, 1, 5, 'minecraft:bricks')
for z in (4, 5, 6):
    r.put(2, 3, z, h('mantel', facing='east'))
r.put(2, 4, 4, h('clock', facing='east')) if False else r.put(2, 4, 4, 'minecraft:candle[candles=3,lit=true]'); r.put(2, 4, 6, 'minecraft:potted_allium'); r.chair(4, 4, 'west', plaid=True); r.chair(4, 6, 'west', plaid=True); r.table(5, 5, h('tea_set', facing='west', full='true')); r.spot('tea', 5, 2, 5)
r.wardrobe(1, 9, 'east'); r.dresser(1, 2, 'east', h('radio', facing='east')); r.put(8, 1, 6, h('case') if False else h('suitcase_small', facing='west')); r.window(3, 11, 5, 11, front='north'); r.put(4, 1, 10, h('radiator', facing='north')); r.window(12, 5, 12, 7, y0=3, y1=4, front='west') if False else None
r.picture(11, 6, 'west', 1); r.picture(1, 8, 'east', 5); r.linen(11, 1, 9, 'west', own=True); r.linen(11, 1, 10, 'west'); r.linen(11, 2, 10, 'west', own=True); r.plant(11, 1); r.chandelier(6, 5); r.sconce(8, 1, 'south'); r.sconce(7, 10, 'north'); r.trims()

r = near('night_kitchen', 14, 6, 13, 4, 10, kind='cozy', mood='cozy', part='cozy', numbers=(61, 99), behind='hotel.behind.water', weight=8, sky='moon', air='cosy')
r.shell(paper=PAPER2, panel='{tile}', floor='{tile}'); r.way_in(4); r.fill(0, 2, 1, 0, 2, 11, '{tile}'); r.fill(13, 2, 1, 13, 2, 11, '{tile}')     # the kitchen, when the cooks have gone
r.fill(12, 1, 4, 12, 4, 4, 'minecraft:bricks'); r.fill(12, 1, 8, 12, 4, 8, 'minecraft:bricks'); r.fill(12, 3, 5, 12, 4, 7, 'minecraft:bricks'); r.put(12, 1, 6, h('hearth', facing='west', lit='true')); r.put(12, 1, 5, 'minecraft:smoker[facing=west,lit=true]'); r.put(12, 1, 7, 'minecraft:blast_furnace[facing=west,lit=false]'); r.put(12, 2, 5, 'minecraft:bricks'); r.put(12, 2, 7, 'minecraft:bricks'); r.put(12, 2, 6, 'minecraft:bricks'); r.put(13, 1, 6, 'minecraft:bricks')
for z in (5, 6, 7):
    r.put(11, 3, z, h('mantel', facing='west'))
r.put(11, 4, 5, 'minecraft:candle[candles=2,lit=true]'); r.put(11, 4, 7, 'minecraft:potted_red_mushroom')
for x in range(5, 9):                                                            # the long table in the middle, and what is left on it for whoever cannot sleep
    r.put(x, 1, 6, h('counter_{wood}', facing='north'))
r.put(5, 2, 6, 'minecraft:cake'); r.put(6, 2, 6, h('tea_set', facing='north', full='true')); r.spot('tea', 6, 2, 6); words(r, 7, 6, 3); r.put(8, 2, 6, h('table_lamp', facing='north', color='{shade}', lit='true')); r.chair(6, 4, 'south', plaid=True); r.chair(7, 8, 'north', plaid=True)
for z in (3, 4, 5, 6, 7, 8):
    r.put(1, 1, z, h('counter_{wood}', facing='east')); r.put(1, 3, z, h('shelf', facing='east'))
r.put(1, 2, 3, 'minecraft:composter[level=0]') if False else r.put(1, 2, 3, 'minecraft:potted_fern'); r.put(1, 2, 5, h('bell')); r.put(1, 2, 7, 'minecraft:cauldron'); r.put(1, 4, 4, 'minecraft:candle[candles=1,lit=true]'); r.put(1, 4, 6, 'minecraft:decorated_pot'); r.put(1, 4, 7, 'minecraft:flower_pot')
r.put(1, 1, 10, 'minecraft:barrel[facing=up]'); r.put(2, 1, 11, 'minecraft:barrel[facing=up]'); r.put(1, 1, 11, 'minecraft:barrel[facing=up]'); r.put(1, 2, 11, h('linen', facing='north', color='white')); r.put(4, 1, 11, h('basin', facing='north')); r.put(4, 3, 11, h('mirror', facing='north')); r.put(6, 1, 11, h('radiator', facing='north')); r.dresser(12, 10, 'west', h('radio', facing='west')); r.dresser(12, 2, 'west', 'minecraft:potted_azalea_bush')
r.window(6, 12, 8, 12, y0=3, y1=4, front=None); r.chandelier(5, 6); r.chandelier(8, 6); r.sconce(7, 1, 'south'); r.sconce(3, 11, 'north') if False else None; r.spot('cat', 10, 1, 6, 'east', '0.0'); r.trims(skirt=False)

late('bedroom_small', 'late_bedroom', staff=['matron', 'matron', 'neighbour'], weight=8)
late('bedroom_twin', 'late_twin', staff=['matron', 'matron+neighbour'], weight=8)
late('sitting_room', 'late_sitting', staff=['neighbour', 'bellhop'], weight=8)
late('gallery', 'late_gallery', staff=['paperer', 'paperer', 'cart'], weight=8)
late('breakfast_room', 'late_breakfast', ((3, 9, 'south'), (11, 4, 'west')), staff=['bellhop', 'neighbour'], weight=8)
late('corridor_bend', 'late_bend', staff=['cart', 'cart', 'bellhop'], weight=9)
late('rain_corridor', 'late_rain', staff=['cart', 'cart', 'neighbour'], weight=9)
late('wardrobe_corridor', 'late_wardrobes', staff=['cart', 'bellhop'], weight=8)
late('linen_ward', 'late_ward', staff=['matron', 'matron+neighbour'], weight=9)
late('stairs_up', 'late_stairs', staff=['bellhop', 'neighbour'], weight=8)
late('many_doors', 'late_doors', staff=['bellhop'], weight=8)
late('long_corridor', 'late_long', weight=9)                                     # (whoever goes round in a circle here comes to lamps that burn already)

# ================================================================================================ 71 to 80: in a suitcase there is room for a room
LEATHERS = ('tan', 'oxblood', 'green', 'navy', 'black')
LIN = H + 'lining'
def hide(c):
    return H + 'leather_' + c

def trunk(r, x0, y0, z0, x1, y1, z1, c, front=None, label=None, latches=True):
    """A suitcase as large as that: leather all through, with two locks and a grip on the side it shows, and a label where one is asked for (the text of its spot)."""
    r.fill(x0, y0, z0, x1, y1, z1, hide(c))
    if not front:
        return r
    dx, dz = STEP[front]
    wide = (x0, x1) if dz else (z0, z1)
    at = lambda k, y: (k, y, (z0 if dz < 0 else z1) + dz) if dz else ((x0 if dx < 0 else x1) + dx, y, k)
    if latches and wide[1] - wide[0] >= 2:
        y = y0 + max(1, round((y1 - y0) * 0.66))
        for k in (wide[0] + (1 if wide[1] - wide[0] > 3 else 0), wide[1] - (1 if wide[1] - wide[0] > 3 else 0)):
            if r.free(*at(k, y)):
                r.put(*at(k, y), h('latch', facing=front))
    if label is not None:
        k = (wide[0] + wide[1]) // 2
        r.put(*at(k, y0 + 1), h('plate', facing=front)); r.spot('label', *at(k, y0 + 1), front, label)
    return r

def rack(r, x0, z, x1, front, seed, high=2, y0=1):
    """Shelves along a wall that stands behind them, and on each of them suitcases, not two alike side by side."""
    step = 1 if x1 >= x0 else -1
    for i, x in enumerate(range(x0, x1 + step, step)):
        for lv in range(high + 1):
            y = y0 + lv * 2
            if lv:
                r.put(x, y - 1, z, h('shelf', facing=front))
            k = _h(x, y, z, seed)
            if k > 0.16 and y <= r.sy - 2:
                size = 'large' if k > 0.62 else 'medium' if k > 0.34 else 'small'
                r.case(x, z, size, front if _h(x, y, z, seed + 1) > 0.2 else RIGHT[front], y)
    return r

def packed(src, name, seed, n=9, **kw):
    """A room of the floors below with somebody's luggage in it, a good deal of it, always along the walls and never in the way."""
    r = again(src, name, F8, behind=kw.pop('behind', 'hotel.behind.steps'), air=kw.pop('air', 'luggage'), **kw)
    busy = {(q[1], q[3]) for q in r.spots}
    around = lambda x, z: any(r.wall(x + dx, 1, z + dz) for dx, dz in STEP.values())
    cells_ = [(x, z) for x in range(1, r.sx - 1) for z in range(1, r.sz - 1) if (r.free(x, 1, z) or any(k in r.g[x, 1, z] for k in ('skirting',))) and around(x, z) and r.wall(x, 0, z) and r.free(x, 2, z)
              and all(abs(x - bx) + abs(z - bz) > 1 for bx, bz in busy) and not (r.track and any(abs(x - t[0]) < 2 and abs(z - t[2]) < 2 for t in r.track))]
    cells_.sort(key=lambda c: _h(c[0], 5, c[1], seed))
    put_ = 0
    for x, z in cells_:
        if put_ >= n:
            break
        f = next((d for d in ('south', 'north', 'east', 'west') if r.wall(x + STEP[OPP[d]][0], 1, z + STEP[OPP[d]][1])), 'south')
        keep = {y: r.g.get((x, y, z)) for y in (1, 2, 3)}
        sizes = ('large', 'medium', 'small')[: 1 + int(_h(x, 6, z, seed) * 3)] if _h(x, 7, z, seed) > 0.35 else ('medium', 'small')
        case_heap(r, x, z, *sizes, front=f)
        if not r.walk()[0]:
            for y, v in keep.items():
                r.put(x, y, z, v)
            continue
        put_ += 1
    return r

r = near('left_luggage', 19, 8, 25, 4, 14, part='plain,key,key', numbers=F8, behind='hotel.behind.steps', weight=14, staff=['bellhop', 'bellhop', 'neighbour'], air='luggage')
r.shell(paper=PAPER2); r.way_in(4)
for z, x0, x1 in ((7, 1, 13), (12, 5, 17), (17, 1, 13)):                          # three walls of boards with racks on both sides; one goes to and fro between them
    r.fill(x0, 1, z, x1, 6, z, h('panel_{wood}'))
    rack(r, x0 + (0 if x0 == 1 else 1), z - 1, x1 - (0 if x1 == 17 else 1), 'north', 7100 + z, 2); rack(r, x0 + (0 if x0 == 1 else 1), z + 1, x1 - (0 if x1 == 17 else 1), 'south', 7200 + z, 2)
rack(r, 7, 1, 17, 'south', 7300, 2); rack(r, 1, 23, 12, 'north', 7301, 1)
for x in range(8, 12):
    r.put(x, 1, 3, None)
r.put(17, 1, 4, h('counter_{wood}', facing='west')); r.put(17, 1, 5, h('counter_{wood}', facing='west')); r.put(17, 2, 4, h('bell')); r.put(17, 2, 5, h('table_lamp', facing='west', color='{shade}', lit='true')); r.dresser(17, 8, 'west'); r.nightstand(1, 14, 'east'); r.wardrobe(17, 19, 'west'); r.nightstand(17, 21, 'west')
r.runner(cells((4, 1, 4, 4), (4, 4, 15, 4), (15, 4, 15, 9), (3, 9, 15, 9), (3, 9, 3, 14), (3, 14, 15, 14), (15, 14, 15, 20), (14, 20, 15, 20), (14, 20, 14, 23))); lamps(r, (4, 3), (12, 4), (15, 8), (8, 9), (3, 12), (9, 14), (15, 17), (8, 20)); r.sconce(1, 3, 'east'); r.sconce(17, 23, 'north') if r.free(17, 3, 23) else None
r.trims(skirt=False)

# a street of suitcases: somebody seems to live in each of them
def lived_in(r, x, y, z, front):
    """A window in the leather with a light behind it."""
    r.put(x, y, z, h('rain_pane', night='true'))
    dx, dz = STEP[front]
    r.put(x - dx, y, z - dz, 'minecraft:ochre_froglight[axis=y]') if False else None
    return r
r = near('luggage_street', 15, 11, 35, 7, 7, part='plain', numbers=F8, behind='hotel.behind.steps', weight=13, staff=['cart', 'cart', 'bellhop'], air='luggage')
r.shell(paper=PAPER2); r.way_in(7)
for i, (z0, z1, w, hh, c) in enumerate(((2, 6, 4, 6, 'tan'), (8, 10, 3, 8, 'navy'), (12, 17, 4, 5, 'oxblood'), (19, 22, 3, 7, 'green'), (24, 28, 4, 6, 'black'), (30, 33, 3, 8, 'tan'))):
    trunk(r, 1, 1, z0, w, hh, z1, c, 'east')
for i, (z0, z1, w, hh, c) in enumerate(((1, 4, 3, 7, 'green'), (6, 10, 4, 5, 'oxblood'), (12, 14, 3, 8, 'black'), (16, 21, 4, 6, 'tan'), (23, 25, 3, 5, 'navy'), (27, 32, 4, 8, 'oxblood'))):
    trunk(r, 14 - w, 1, z0, 13, hh, z1, c, 'west')
for x, y, z, f, b in ((5, 1, 4, 'east', True), (5, 1, 14, 'east', False), (4, 1, 21, 'east', True), (9, 1, 8, 'west', False), (9, 1, 19, 'west', True), (9, 1, 30, 'west', False), (5, 1, 27, 'east', False)):
    r.put(x, y, z, h('small_door', facing=f, half_size=str(b).lower()))
for x, y, z, f in ((5, 3, 3, 'east'), (4, 5, 9, 'east'), (5, 3, 16, 'east'), (4, 4, 20, 'east'), (5, 4, 26, 'east'), (4, 5, 32, 'east'), (10, 4, 3, 'west'), (9, 3, 7, 'west'), (10, 5, 13, 'west'), (9, 3, 17, 'west'), (10, 3, 24, 'west'), (9, 5, 28, 'west'), (9, 3, 31, 'west')):
    if r.free(x, y, z):
        r.sconce(x, z, f, y=y)
for x, y, z, k, f in ((2, 7, 4, 'large', 'east'), (2, 8, 4, 'medium', 'south'), (11, 6, 8, 'large', 'west'), (3, 6, 14, 'medium', 'east'), (12, 7, 18, 'small', 'west'), (2, 7, 26, 'large', 'east'), (11, 6, 24, 'medium', 'west'), (10, 7, 20, 'large', 'south')):
    if r.free(x, y, z) and not r.free(x, y - 1, z):
        r.put(x, y, z, h('suitcase_' + k, facing=f))
for z in (7, 23, 29, 18):                                                         # in the gaps between them one can step aside
    r.plant(2, z) if z in (7, 29) else r.chair(2, z, 'east') if r.free(2, 1, z) else None
r.put(12, 1, 5, h('umbrella_stand', facing='west')); r.chair(12, 15, 'west'); r.dresser(12, 22, 'west', h('table_lamp', facing='west', color='{shade}', lit='true')); r.nightstand(12, 26, 'west'); r.nightstand(2, 11, 'east')
r.runner(cells((6, 1, 8, 33)))
for z in (3, 9, 15, 21, 27, 32):
    r.put(7, 9, z, 'minecraft:chain[axis=y]'); r.put(7, 8, z, 'minecraft:chain[axis=y]'); r.put(7, 7, z, h('chandelier', lit='true'))
r.trims(skirt=False); r.go((7, 1), (7, 33))

r = near('customs', 19, 7, 17, 5, 13, part='plain,key', numbers=F8, behind='hotel.behind.clock', weight=13, staff=['bellhop', 'paperer', 'bellhop'], air='luggage')
for z in (6, 11):                                                                # everything is opened here and looked through
    x0, x1 = (1, 13) if z == 6 else (5, 17)
    for x in range(x0, x1 + 1):
        r.put(x, 1, z, h('counter_{wood}', facing='north'))
    for i, x in enumerate(range(x0 + 1, x1, 2)):
        k = ('large', 'medium', 'small')[(i + z) % 3]
        r.put(x, 2, z, h('suitcase_' + k, facing='north', open='true')) if i % 4 != 3 else r.put(x, 2, z, h('table_lamp', facing='north', color='{shade}', lit='true'))
r.put(1, 2, 6, h('bell')); r.put(17, 2, 11, h('booklets', facing='north')); r.linen(6, 2, 11, 'north', own=True); r.linen(13, 1, 7, 'south', own=True); r.linen(12, 1, 7, 'south'); r.linen(12, 2, 7, 'south', own=True)
for x, z in ((3, 8), (9, 8), (8, 13), (15, 13)):
    r.chair(x, z, 'north')
trunk(r, 14, 1, 1, 17, 4, 2, 'green', 'south'); trunk(r, 1, 1, 14, 3, 3, 15, 'oxblood', 'north'); case_heap(r, 11, 1, 'large', 'medium', 'small'); case_heap(r, 12, 1, 'large', 'large'); case_heap(r, 17, 8, 'large', 'medium', front='west'); case_heap(r, 1, 3, 'large', 'small', front='east')
r.dresser(17, 5, 'west'); r.nightstand(1, 9, 'east'); r.tall('grand_clock', 9, 15, 'north'); r.put(17, 3, 14, h('mirror', facing='west')); r.tall('coat_rack', 17, 15, 'west'); r.put(6, 1, 15, h('radiator', facing='north'))
r.runner(cells((5, 1, 5, 3), (5, 3, 15, 3), (15, 3, 15, 8), (3, 8, 15, 8) if False else (15, 8, 15, 8))); lamps(r, (5, 3), (12, 4), (4, 9), (12, 9), (5, 13), (13, 13)); r.sconce(1, 5, 'east', y=4); r.sconce(8, 1, 'south', y=4); r.sconce(17, 9, 'west', y=4); r.sconce(4, 15, 'north', y=4); r.picture(1, 11, 'east', 9); r.trims()

# ---- inside of a suitcase: shirts as high as stairs, a pair of shoes one could sleep in, and overhead the lid
r = R('in_a_case', 19, 12, 24, part='plain,key', numbers=F8, behind='hotel.behind.linen', weight=13, staff=['bellhop'], air='luggage')
r.shell(paper=LIN, panel=LIN, floor=LIN, ceil=LIN); r.way_in(4); r.way_out(13)
for x0, z0, x1, z1 in ((0, 0, 18, 0), (0, 23, 18, 23), (0, 0, 0, 23), (18, 0, 18, 23)):
    r.fill(x0, 7, z0, x1, 7, z1, hide('tan')); r.fill(x0, 1, z0, x1, 1, z1, hide('tan'))
for y in (1, 2):
    r.put(4, y, 0, None)
def shirts(r, x0, z0, x1, z1, n, c):
    """A pile of folded shirts."""
    for y in range(1, n + 1):
        r.fill(x0, y, z0, x1, y, z1, f'minecraft:{c}_wool' if y % 2 == 0 else 'minecraft:white_wool')
    return r
shirts(r, 1, 5, 6, 8, 2, 'light_blue'); shirts(r, 1, 9, 5, 13, 3, 'light_blue'); r.fill(7, 1, 5, 7, 1, 8, 'minecraft:light_blue_carpet') if False else None
for y, x in ((1, 7),):
    r.fill(x, y, 6, x, y, 7, 'minecraft:light_blue_wool')
r.fill(2, 3, 6, 4, 3, 6, 'minecraft:white_wool'); r.fill(1, 4, 11, 5, 4, 11, 'minecraft:red_wool')                                                     # (a tie lies over them)
r.fill(3, 3, 8, 3, 3, 8, 'minecraft:red_wool')
# each shirt has its collar and its buttons
for x, y in ((2, 3), (4, 3)):
    r.put(x + (1 if x == 2 else -1), y, 5, f'minecraft:quartz_stairs[facing={"west" if x == 2 else "east"},half=bottom]') if r.free(x + (1 if x == 2 else -1), y, 5) else None
for x, y, z in ((5, 3, 7), (5, 3, 8), (2, 4, 10), (4, 4, 10)):
    if r.free(x, y, z) and not r.free(x, y - 1, z):
        r.put(x, y, z, 'minecraft:birch_pressure_plate')
# a pair of shoes
for x in (9, 13):
    r.fill(x, 1, 4, x + 2, 1, 10, hide('black')); r.fill(x, 2, 7, x + 2, 3, 10, hide('black')); r.fill(x, 2, 5, x + 2, 2, 6, hide('black')); r.put(x + 1, 3, 8, None); r.put(x + 1, 3, 9, None); r.put(x + 1, 2, 9, 'minecraft:red_wool'); r.put(x + 1, 2, 8, 'minecraft:red_wool')
    for z in (5, 6):
        r.put(x + 1, 3 if z == 6 else 2, z, 'minecraft:white_wool') if z == 6 else None
# a comb, a hand mirror, a bottle, a coin that has slipped down there
r.fill(10, 1, 14, 17, 1, 14, 'minecraft:orange_terracotta')
for x in range(10, 18, 2):
    r.fill(x, 1, 15, x, 1, 17, 'minecraft:orange_terracotta')
r.fill(2, 1, 17, 4, 1, 19, h('brass', axis='y')); r.put(3, 1, 18, H + 'gilt'); r.fill(2, 1, 21, 2, 4, 22, 'minecraft:light_blue_stained_glass'); r.fill(3, 1, 21, 3, 4, 22, 'minecraft:light_blue_stained_glass'); r.fill(2, 5, 21, 3, 5, 22, h('brass', axis='y'))
r.fill(7, 1, 19, 9, 1, 21, H + 'gilt'); r.put(8, 1, 20, 'minecraft:light_blue_concrete')
# straps across, and what somebody has set up here to live by
r.fill(1, 9, 8, 17, 9, 8, hide('oxblood')); r.fill(1, 9, 17, 17, 9, 17, hide('oxblood')); r.put(9, 8, 8, h('chandelier', lit='true')); r.put(5, 8, 17, h('chandelier', lit='true')); r.put(13, 8, 17, h('chandelier', lit='true')); r.put(13, 8, 8, h('chandelier', lit='true')); r.put(4, 8, 8, h('chandelier', lit='true'))
r.put(4, 5, 13, None); r.put(1, 4, 12, h('dresser', facing='east')); r.put(1, 5, 12, h('table_lamp', facing='east', color='{shade}', lit='true')); r.put(4, 4, 13, h('armchair', facing='north', color='{cloth}', plaid='true')); r.wardrobe(17, 12, 'west'); r.nightstand(17, 20, 'west'); r.dresser(17, 3, 'west', h('table_lamp', facing='west', color='{shade}', lit='true')); r.dresser(6, 22, 'north')
r.fill(8, 3, 22, 10, 3, 22, 'minecraft:red_wool') if False else None
r.runner(cells((4, 1, 4, 4), (12, 11, 12, 13), (13, 18, 13, 22)))
r.fill(6, 2, 9, 6, 2, 12, None)
for x, z, f in ((1, 3, 'east'), (17, 17, 'west'), (1, 15, 'east'), (10, 22, 'north')):
    r.sconce(x, z, f, y=3)

# ================================================================================================ in at a suitcase, and out in somebody's room
r = R('cases', 27, 8, 33, kind='cases', mood='uneasy', part='odd', numbers=F8, behind='hotel.behind.steps', weight=14, air='luggage')
r.shell(); solid(r); dig(r, (1, 1, 25, 13)); r.way_in(5)
_C = ((4, 'oxblood', 'x'), (10, 'tan', 'x'), (17, 'green', '='), (23, 'navy', 'x'))
for i, (cx, c, lab) in enumerate(_C):
    x0, x1 = cx - 2, cx + 2
    r.fill(x0, 1, 10, x1, 6, 12, hide(c)); r.fill(cx - 1, 1, 11, cx + 1, 3, 11, LIN); r.fill(cx, 1, 10, cx, 2, 10, None); r.fill(cx, 1, 12, cx, 2, 12, LIN)
    r.put(cx, 1, 11, h('coats', facing='north', half='lower')); r.put(cx, 2, 11, h('coats', facing='north', half='upper')); r.spot('case', cx, 1, 11, 'north', str(i))
    r.put(cx + 1, 2, 9, h('plate', facing='north')); r.spot('label', cx + 1, 2, 9, 'north', lab)
    for x in (x0, x1):
        r.put(x, 4, 9, h('latch', facing='north'))
    r.put(cx, 5, 9, h('sconce', facing='north', lit='true')); r.runner([(cx, z) for z in range(6, 11)])
# the four rooms: each begins with the same coats
def behind_coats(r, i, cx, x0, x1, z1, cz=17):
    dig(r, (x0, cz + 1, x1, z1), y1=4); r.fill(x0, 5, cz + 1, x1, 6, z1, CEIL)
    r.fill(cx - 1, 1, cz, cx + 1, 3, cz, LIN); r.fill(cx, 1, cz - 1, cx, 2, cz - 1, LIN)
    r.put(cx, 1, cz, h('coats', facing='north', half='lower')); r.put(cx, 2, cz, h('coats', facing='north', half='upper')); r.spot('inside', cx, 1, cz, 'north', str(i))
behind_coats(r, 0, 4, 2, 6, 24); behind_coats(r, 1, 10, 8, 13, 25); behind_coats(r, 2, 17, 15, 19, 31); behind_coats(r, 3, 23, 21, 25, 24)
r.bed(3, 22, 'west'); r.nightstand(2, 23, 'east'); r.dresser(6, 22, 'west'); r.put(4, 4, 21, h('chandelier', lit='true')); r.picture(2, 20, 'east', 7); r.chair(6, 19, 'west', plaid=True); r.runner(cells((4, 18, 4, 23)))
r.wide('bath', 13, 22, 'west'); r.put(8, 1, 21, h('basin', facing='east')); r.put(8, 3, 21, h('mirror', facing='east')); r.nightstand(8, 24, 'east', lamp=False); r.put(10, 4, 22, h('chandelier', lit='true')); r.rug(10, 20, 11, 22); r.linen(12, 1, 25, 'north', own=True); r.linen(11, 1, 25, 'north')
r.runner(cells((17, 18, 17, 31))); r.wardrobe(15, 20, 'east'); r.bench(19, 22, 19, 24, 'west'); r.picture(19, 23, 'west', 3); r.dresser(15, 25, 'east', h('table_lamp', facing='east', color='{shade}', lit='true')); r.plant(19, 29); r.put(17, 4, 21, h('chandelier', lit='true')); r.put(17, 4, 27, h('chandelier', lit='true')); r.put(15, 3, 29, h('clock', facing='east')); r.sconce(15, 28, 'east'); r.sconce(19, 27, 'west'); r.way_out(17)
r.table(23, 21, h('tea_set', facing='north', full='false')); r.chair(22, 21, 'east'); r.chair(24, 21, 'west'); r.wardrobe(25, 23, 'west'); r.dresser(21, 23, 'east'); r.put(23, 4, 21, h('chandelier', lit='true')); r.picture(21, 20, 'east', 11); r.rug(22, 20, 24, 22)
# the hall they stand in
r.rug(5, 3, 7, 5) if False else None
r.runner(cells((5, 1, 5, 5), (4, 5, 23, 5))); lamps(r, (4, 4), (10, 4), (17, 4), (23, 4)); r.bench(9, 1, 13, 1, 'south'); r.put(19, 1, 1, h('counter_{wood}', facing='south')); r.put(20, 1, 1, h('counter_{wood}', facing='south')); r.put(21, 1, 1, h('counter_{wood}', facing='south')); r.put(20, 2, 1, h('bell')); r.put(21, 2, 1, h('table_lamp', facing='south', color='{shade}', lit='true'))
case_heap(r, 7, 12, 'large', 'medium', 'small', front='north'); case_heap(r, 13, 11, 'large', 'large', front='north'); case_heap(r, 14, 12, 'medium', 'small', front='north'); case_heap(r, 20, 12, 'large', 'medium', front='north'); case_heap(r, 1, 3, 'large', 'medium', front='east'); case_heap(r, 25, 7, 'large', 'large', 'small', front='west'); r.plant(1, 1); r.plant(25, 1); r.dresser(25, 3, 'west')
r.sconce(7, 1, 'south', y=4); r.sconce(16, 1, 'south', y=4); r.sconce(1, 6, 'east', y=4); r.sconce(25, 5, 'west', y=4); r.picture(11, 1, 'south', 8, y=4); r.trims(skirt=False)

# ---- the way on is a door for a mouse. In the suitcase there is the same room twice as large, and in the suitcase of that one the same again
r = R('nested', 30, 18, 57, kind='nested', mood='uneasy', part='odd', numbers=F8, behind='hotel.behind.clock', weight=13, decor='nested', mirror=False, air='luggage')
WOODS_K = 'minecraft:mangrove_planks'
SOFT_, WHITE_, BRASS_ = h('quilted', facing='north', color='{cloth}'), h('quilted', facing='north', color='white'), h('brass', axis='y')
def cell_room(r, k, X, Z, first=False):
    """The room at k times its size: walls, a bed, a table by it with a lamp, a carpet, a picture, a chair, and a suitcase that stands open. X, Z: the corner of its floor."""
    n, hh = 7 * k, 4 * k
    r.shell(x0=X - 1, z0=Z - 1, x1=X + n, z1=Z + n, y0=0, y1=hh + 1)
    if k > 1:
        for y in range(1, hh + 1):                                                # its wainscot, its stripes and its mouldings have grown with it
            for i in range(-1, n + 1):
                for x, z in ((X + i, Z - 1), (X + i, Z + n), (X - 1, Z + i), (X + n, Z + i)):
                    r.put(x, y, z, PANEL if y <= k else PAPER if (i // (k // 2)) % 2 == 0 else PAPER2)
        for i in range(-1, n + 1):
            for x, z in ((X + i, Z - 1), (X + i, Z + n), (X - 1, Z + i), (X + n, Z + i)):
                r.put(x, hh, z, h('gilt', axis='x' if z in (Z - 1, Z + n) else 'z'))
    return n, hh
n, hh = cell_room(r, 1, 2, 1); r.way_in(4)
r.bed(7, 5, 'east'); r.nightstand(8, 4, 'west'); r.rug(4, 3, 6, 6); r.chair(2, 3, 'east'); r.picture(8, 6, 'west', 9); r.table(2, 6, h('tea_set', facing='east', full='false')); r.chandelier(5, 4); r.sconce(2, 1, 'south')
r.put(5, 1, 5, h('suitcase_large', facing='north', open='true')); r.spot('open_case', 5, 1, 5, 'north', '0,5,1,5'); r.put(4, 1, 7, h('small_door', facing='north', half_size='false')); r.spot('small_door', 4, 1, 7, 'north')
r.put(7, 1, 7, h('radiator', facing='north')); r.trims(x0=2, x1=8, z0=1, z1=7, top=4)

def big_case(r, x0, z0, w, d, k, c='green'):
    """An open suitcase: a rim one steps over, linen in it, its lid standing up behind."""
    r.fill(x0, 1, z0, x0 + w - 1, k // 2, z0 + d - 1, hide(c)); r.fill(x0 + 1, 1, z0 + 1, x0 + w - 2, k // 2, z0 + d - 2, None); r.fill(x0 + 1, 0, z0 + 1, x0 + w - 2, 0, z0 + d - 2, LIN)
    r.fill(x0, 1, z0 + d, x0 + w - 1, k, z0 + d, hide(c)); r.fill(x0 + 1, 1, z0 + d - 1, x0 + w - 2, k - 1, z0 + d - 1, LIN)
    return r
def big_bed(r, x0, z0, k):
    """Foot to the west, pillow to the east."""
    w, l = k, 2 * k
    b = max(1, k // 4)
    r.fill(x0, 1, z0, x0 + l - 1, k // 4 if k > 2 else 1, z0 + w - 1, WOODS_K)
    top = (k // 4 if k > 2 else 0) + 1
    r.fill(x0 + (1 if k > 2 else 0), top, z0, x0 + l - 1, top + b - 1, z0 + w - 1, SOFT_); r.fill(x0 + l - k + b, top, z0, x0 + l - 1, top + b - 1, z0 + w - 1, 'minecraft:white_wool')
    r.fill(x0 + l - 1 - b, top + b, z0 + (1 if k > 2 else 0), x0 + l - 2 if k > 2 else x0 + l - 1, top + b, z0 + w - 1 - (1 if k > 2 else 0), WHITE_)
    if k > 2:
        r.fill(x0 + l, 1, z0, x0 + l, k, z0 + w - 1, WOODS_K) if x0 + l < r.sx - 1 else None
        r.fill(x0, 1, z0, x0, top + 1, z0 + w - 1, WOODS_K)
        for z in (z0, z0 + w - 1):
            r.put(x0, top + 2, z, BRASS_)
    return r
def big_stand(r, x0, z0, k):
    """A bedside table and the lamp on it."""
    r.fill(x0, 1, z0, x0 + k - 1, k - 1, z0 + k - 1, WOODS_K); r.fill(x0, k, z0, x0 + k - 1, k, z0 + k - 1, 'minecraft:stripped_mangrove_wood')
    c = k // 2
    r.put(x0 - 1, max(1, k // 2), z0 + c, BRASS_) if k > 2 and r.free(x0 - 1, max(1, k // 2), z0 + c) else None
    if k > 2:
        r.fill(x0 + 1, k + 1, z0 + 1, x0 + 2, k + 2, z0 + 2, BRASS_); r.fill(x0, k + 3, z0, x0 + 3, k + 4, z0 + 3, 'minecraft:ochre_froglight[axis=y]')
    else:
        r.put(x0, k + 1, z0, BRASS_); r.put(x0, k + 2, z0, 'minecraft:ochre_froglight[axis=y]')
    return r
# twice as large
X2, Z2 = 2, 10
n, hh = cell_room(r, 2, X2, Z2)
big_bed(r, X2 + 10, Z2 + 8, 2); big_stand(r, X2 + 12, Z2 + 5, 2); r.rug(X2 + 4, Z2 + 4, X2 + 9, Z2 + 11)
r.fill(X2, 1, Z2 + 4, X2 + 1, 1, Z2 + 5, SOFT_); r.fill(X2, 2, Z2 + 4, X2, 2, Z2 + 5, SOFT_); r.put(X2 + 1, 2, Z2 + 6, SOFT_) if False else None; r.fill(X2, 1, Z2 + 3, X2 + 1, 2, Z2 + 3, SOFT_); r.fill(X2, 1, Z2 + 6, X2 + 1, 2, Z2 + 6, SOFT_); r.put(X2, 3, Z2 + 4, SOFT_); r.put(X2, 3, Z2 + 5, SOFT_)
r.fill(X2, 2, Z2 + 10, X2 + 1, 2, Z2 + 11, 'minecraft:mangrove_slab[type=top]'); r.put(X2, 1, Z2 + 10, 'minecraft:mangrove_fence'); r.put(X2 + 1, 1, Z2 + 11, 'minecraft:mangrove_fence'); r.put(X2, 1, Z2 + 11, 'minecraft:mangrove_fence'); r.put(X2 + 1, 1, Z2 + 10, 'minecraft:mangrove_fence'); r.put(X2, 3, Z2 + 10, 'minecraft:quartz_block'); r.put(X2 + 1, 3, Z2 + 11, 'minecraft:quartz_slab[type=bottom]')
big_case(r, X2 + 5, Z2 + 7, 4, 3, 2); r.spot('open_case', X2 + 5, 1, Z2 + 7, 'north', f'1,{X2 + 8},2,{Z2 + 10}')
r.put(X2 + 4, 1, Z2 + 13, h('small_door', facing='north', half_size='true')); r.spot('small_door', X2 + 4, 1, Z2 + 13, 'north'); r.spot('into', X2 + 4, 1, Z2 + 1, 'south', '0')
hung_low_ = lambda x, y, z, top: (r.fill(x, y + 1, z, x, top, z, 'minecraft:chain[axis=y]'), r.put(x, y, z, h('chandelier', lit='true')))
for dx, dz in ((0, 0), (1, 0), (0, 1), (1, 1)):
    r.put(X2 + 6 + dx, 6, Z2 + 6 + dz, BRASS_ if False else 'minecraft:ochre_froglight[axis=y]')
r.fill(X2 + 6, 7, Z2 + 6, X2 + 7, 7, Z2 + 7, H + 'gilt')
r.dresser(X2 + 13, Z2 + 1, 'west'); r.nightstand(X2, Z2 + 1, 'east')
# four times as large: here the door is as high as a door
X3, Z3 = 1, 28
n, hh = cell_room(r, 4, X3, Z3)
big_bed(r, X3 + 19, Z3 + 16, 4); big_stand(r, X3 + 24, Z3 + 10, 4); r.rug(X3 + 8, Z3 + 8, X3 + 18, Z3 + 23)
r.fill(X3, 1, Z3 + 8, X3 + 4, 2, Z3 + 12, SOFT_); r.fill(X3, 3, Z3 + 8, X3, 6, Z3 + 12, SOFT_); r.fill(X3, 3, Z3 + 7, X3 + 4, 4, Z3 + 7, SOFT_); r.fill(X3, 1, Z3 + 7, X3 + 4, 2, Z3 + 7, SOFT_); r.fill(X3, 1, Z3 + 13, X3 + 4, 4, Z3 + 13, SOFT_)
for x, z in ((X3, Z3 + 20), (X3 + 4, Z3 + 20), (X3, Z3 + 24), (X3 + 4, Z3 + 24)):                               # the table, and on it a cup
    r.fill(x, 1, z, x, 4, z, 'minecraft:stripped_mangrove_log[axis=y]')
r.fill(X3, 5, Z3 + 20, X3 + 4, 5, Z3 + 24, WOODS_K); r.fill(X3 + 1, 6, Z3 + 21, X3 + 3, 7, Z3 + 23, 'minecraft:quartz_block'); r.put(X3 + 2, 7, Z3 + 22, 'minecraft:brown_terracotta'); r.put(X3 + 4, 7, Z3 + 22, 'minecraft:quartz_stairs[facing=west]')
big_case(r, X3 + 11, Z3 + 14, 7, 5, 4)
r.fill(X3 + 12, 1, Z3 + 15, X3 + 16, 1, Z3 + 17, 'minecraft:white_wool'); r.fill(X3 + 12, 1, Z3 + 16, X3 + 16, 1, Z3 + 16, SOFT_)
r.spot('into', X3 + 8, 1, Z3 + 2, 'south', '1'); r.way_out(X3 + 8)
for dx in range(4):                                                              # the lamp under the ceiling
    for dz in range(4):
        r.put(X3 + 12 + dx, 11, Z3 + 12 + dz, 'minecraft:ochre_froglight[axis=y]'); r.put(X3 + 12 + dx, 12, Z3 + 12 + dz, H + 'gilt') if dx in (1, 2) and dz in (1, 2) else None
r.fill(X3 + 13, 13, Z3 + 13, X3 + 14, 16, Z3 + 14, H + 'gilt')
for x in range(7):                                                               # a picture of a corridor, in a frame of gold
    for y in range(6):
        r.put(X3 + 27, 7 + y, Z3 + 1 + x, h('gilt', axis='y' if x in (0, 6) else 'z')) if x in (0, 6) or y in (0, 5) else r.put(X3 + 27, 7 + y, Z3 + 1 + x, 'minecraft:' + ('yellow' if (x + y) % 3 == 0 else 'orange' if y < 3 else 'light_blue') + '_terracotta')
r.fill(X3 + 20, 1, Z3 + 4, X3 + 22, 1, Z3 + 5, 'minecraft:red_wool'); r.fill(X3 + 20, 1, Z3 + 6, X3 + 20, 1, Z3 + 8, 'minecraft:red_wool'); r.put(X3 + 20, 2, Z3 + 8, 'minecraft:white_wool')              # a sock
r.fill(X3 + 2, 1, Z3 + 2, X3 + 4, 1, Z3 + 2, BRASS_); r.put(X3 + 2, 1, Z3 + 3, BRASS_); r.put(X3 + 4, 1, Z3 + 3, BRASS_); r.fill(X3 + 2, 1, Z3 + 4, X3 + 4, 1, Z3 + 4, BRASS_); r.fill(X3 + 5, 1, Z3 + 3, X3 + 10, 1, Z3 + 3, BRASS_) if False else None
r.nightstand(X3 + 27, Z3 + 26, 'west', lamp=False); r.dresser(X3, Z3 + 27, 'north', h('table_lamp', facing='north', color='{shade}', lit='true')); r.runner([(X3 + 8, Z3 + z) for z in range(24, 28)])
r.sconce(X3 + 7, Z3 + 27, 'north', y=3); r.sconce(X3 + 9, Z3 + 27, 'north', y=3)

# ---- luggage that has eyes
r = near('watchers', 19, 7, 28, 9, 9, kind='watchers', mood='scary', part='dread', numbers=F8, behind='hotel.behind.steps', weight=13, air='dread')
r.runner(cells((9, 1, 9, 26)))
for i, (x, z, f) in enumerate(((3, 5, 'east'), (15, 7, 'west'), (5, 11, 'east'), (14, 13, 'west'), (3, 17, 'east'), (15, 20, 'west'), (6, 22, 'east'))):
    r.spot('lurk', x, 1, z, f)
for x, z, f, s in ((2, 3, 'east', ('large', 'medium', 'small')), (6, 6, 'east', ('large', 'medium', 'small')), (1, 8, 'east', ('large', 'large', 'medium')), (3, 9, 'south', ('large', 'medium', 'small')), (16, 4, 'west', ('large', 'medium', 'small')), (13, 5, 'west', ('large', 'medium', 'small')),
                   (17, 10, 'west', ('large', 'large', 'medium')), (12, 10, 'west', ('large', 'medium', 'small')), (2, 13, 'east', ('large', 'medium', 'small')), (6, 14, 'east', ('large', 'medium', 'small')), (16, 16, 'west', ('large', 'medium', 'small')), (13, 17, 'west', ('large', 'medium', 'small')),
                   (1, 20, 'east', ('large', 'large', 'small')), (5, 19, 'east', ('large', 'medium', 'small')), (17, 23, 'west', ('large', 'medium', 'small')), (13, 23, 'west', ('large', 'medium', 'small')), (3, 24, 'east', ('large', 'medium', 'small'))):
    case_heap(r, x, z, *s, front=f)
trunk(r, 15, 1, 25, 17, 4, 26, 'black', 'west'); trunk(r, 1, 1, 25, 1, 5, 26, 'oxblood', 'east'); r.wardrobe(17, 1, 'west'); r.dresser(1, 1, 'east'); r.nightstand(17, 13, 'west', lamp=False)
lamps(r, (9, 4), (9, 14), (9, 23)); r.sconce(1, 6, 'east', y=4); r.sconce(17, 8, 'west', y=4); r.sconce(1, 15, 'east', y=4, lit=False); r.sconce(17, 19, 'west', y=4); r.sconce(6, 26, 'north', y=4, lit=False); r.sconce(12, 1, 'south', y=4, lit=False); r.trims(skirt=False)

# ---- somebody has made themselves at home in a suitcase, and has gone out for a moment
r = near('case_home', 14, 7, 14, 6, 9, kind='cozy', mood='cozy', part='cozy', numbers=(71, 99), behind='hotel.behind.fire', weight=10)
r.shell(paper=LIN, panel=hide('tan'), floor='{floor}', ceil=LIN); r.way_in(6)
for x, z in ((1, 1), (12, 1), (1, 12), (12, 12)):
    r.fill(x, 1, z, x, 5, z, hide('tan'))
r.fill(1, 1, 4, 1, 5, 4, 'minecraft:bricks'); r.fill(1, 1, 8, 1, 5, 8, 'minecraft:bricks'); r.fill(1, 3, 5, 1, 5, 7, 'minecraft:bricks'); r.put(1, 1, 5, 'minecraft:bricks'); r.put(1, 2, 5, 'minecraft:bricks'); r.put(1, 1, 7, 'minecraft:bricks'); r.put(1, 2, 7, 'minecraft:bricks'); r.put(1, 2, 6, 'minecraft:bricks'); r.put(1, 1, 6, h('hearth', facing='east', lit='true')); r.put(0, 1, 6, 'minecraft:bricks')
for z in (5, 6, 7):
    r.put(2, 3, z, h('mantel', facing='east'))
r.put(2, 4, 5, 'minecraft:candle[candles=3,lit=true]'); r.put(2, 4, 7, h('suitcase_small', facing='east')); r.rug(4, 4, 8, 8); r.chair(4, 5, 'west', plaid=True); r.chair(4, 7, 'west', plaid=True); r.table(5, 6, h('tea_set', facing='west', full='true')); r.spot('tea', 5, 2, 6)
r.fill(10, 1, 4, 12, 1, 6, hide('oxblood')); r.put(11, 2, 5, h('bed', facing='east', part='foot', color='{cloth}')); r.put(12, 2, 5, h('bed', facing='east', part='head', color='{cloth}')); r.put(12, 2, 4, h('table_lamp', facing='west', color='{shade}', lit='true')); r.put(12, 2, 6, h('linen', facing='west', color='{linen}')); r.put(9, 1, 5, h('suitcase_medium', facing='west'))
words(r, 8, 3, 6, 'south'); r.put(8, 1, 3, h('nightstand', facing='south')); r.dresser(12, 9, 'west', h('radio', facing='west')); r.dresser(12, 10, 'west', 'minecraft:cake'); r.tall('coats', 3, 12, 'north'); r.tall('coats', 4, 12, 'north'); r.put(6, 1, 12, h('radiator', facing='north'))
r.put(1, 1, 10, h('nightstand', facing='east')); r.put(1, 2, 10, h('table_lamp', facing='east', color='{shade}', lit='true')); r.plant(2, 1) if False else None; r.chandelier(7, 6); r.sconce(3, 1, 'south', y=4); r.sconce(9, 1, 'south', y=4); r.sconce(6, 12, 'north', y=4); r.picture(12, 7, 'west', 3, y=4); r.picture(5, 12, 'north', 6, y=4) if False else None
r.spot('cat', 11, 1, 5, 'west', '1.5625'); r.trims(corn=False)

packed('bedroom_small', 'packed_bedroom', 7401, 6, staff=['bellhop', 'bellhop'], weight=9)
packed('bedroom_twin', 'packed_twin', 7402, 8, staff=['bellhop', 'matron'], weight=9)
packed('sitting_room', 'packed_sitting', 7403, 9, staff=['bellhop', 'neighbour'], weight=9)
packed('reading_room', 'packed_reading', 7404, 7, staff=['bellhop'], weight=8)
packed('piano_room', 'packed_piano', 7405, 10, staff=['bellhop', 'paperer'], weight=8)
packed('breakfast_room', 'packed_breakfast', 7406, 9, staff=['bellhop', 'bellhop'], weight=8)
packed('corridor_bend', 'packed_bend', 7407, 12, staff=['cart', 'bellhop'], weight=9)
packed('rain_corridor', 'packed_rain', 7408, 7, staff=['cart', 'bellhop'], weight=8)
packed('gallery', 'packed_gallery', 7409, 8, staff=['bellhop', 'paperer'], weight=8)
packed('stairs_up', 'packed_stairs', 7410, 6, staff=['bellhop'], weight=8)
packed('behind_you', 'packed_behind', 7411, 6, weight=8)

# ================================================================================================ 81 to 90: yesterday. Half of its numbers are rooms of the last night; these are its own
r = near('lesson_echo', 15, 6, 25, 3, 11, kind='lesson_echo', part='lesson_echo', behind='hotel.behind.steps', numbers=(1, 100), air='yesterday')
for z, x0, x1 in ((6, 1, 10), (12, 4, 13), (18, 1, 10)):                          # one goes to and fro between low walls, and sees all the while where one has been
    for x in range(x0, x1 + 1):
        r.put(x, 1, z, h('counter_{wood}', facing='north')); r.put(x, 1, z + 1, h('banquette', facing='south', color='{cloth}'))
r.runner(cells((3, 1, 3, 3), (3, 3, 12, 3), (12, 3, 12, 9), (2, 9, 12, 9), (2, 9, 2, 15), (2, 15, 12, 15), (12, 15, 12, 21), (11, 21, 12, 21), (11, 21, 11, 23)))
for x, z in ((4, 6), (8, 6), (6, 12), (10, 12), (4, 18), (8, 18)):
    r.put(x, 2, z, h('table_lamp', facing='north', color='{shade}', lit='true') if (x + z) % 4 else h('plant', facing='south', half='lower')) if (x + z) % 4 else r.put(x, 2, z, h('table_lamp', facing='north', color='{shade}', lit='true'))
lamps(r, (7, 4), (7, 9), (7, 15), (7, 21)); r.tall('grand_clock', 1, 22, 'east'); r.put(13, 3, 6, h('clock', facing='west')); r.picture(1, 11, 'east', 7); r.picture(13, 14, 'west', 7); r.picture(1, 4, 'east', 3); r.sconce(6, 1, 'south'); r.sconce(6, 23, 'north'); r.dresser(1, 20, 'east'); r.nightstand(13, 1, 'west'); r.trims(corn=True)

# there and back again: the key lies at the end of one of three arms, and one's own steps are already in it
r = R('echo_alley', 21, 6, 25, part='key,plain', numbers=(81, 99), behind='hotel.behind.steps', weight=13, staff=['echo', 'echo', 'echo+cart'], air='yesterday')
r.shell(); solid(r); r.way_in(10); r.way_out(10)
dig(r, (9, 1, 11, 23), (1, 4, 19, 6), (1, 11, 19, 13), (1, 18, 19, 20))
for z in (5, 12, 19):                                                            # places to step aside into
    dig(r, (5, z - 2, 6, z - 2), (14, z + 2, 15, z + 2))
    r.chair(5, z - 2, 'south'); r.sconce(6, z - 2, 'south'); r.chair(15, z + 2, 'north'); r.sconce(14, z + 2, 'north')
    r.runner(cells((1, z, 19, z))); r.chandelier(3, z); r.chandelier(17, z); r.chandelier(10, z)
r.runner(cells((10, 1, 10, 23)))
r.dresser(1, 4, 'east', h('table_lamp', facing='east', color='{shade}', lit='true')); r.wardrobe(1, 6, 'east'); r.dresser(19, 6, 'west', h('table_lamp', facing='west', color='{shade}', lit='true')); r.nightstand(19, 4, 'west', lamp=False); r.nightstand(1, 13, 'east'); r.case(1, 11, 'large', 'east'); r.wardrobe(19, 11, 'west'); r.nightstand(19, 13, 'west', lamp=False)
r.dresser(1, 18, 'east'); r.put(1, 3, 18, h('mirror', facing='east')); r.plant(1, 20); r.case(19, 18, 'medium', 'west'); r.dresser(19, 20, 'west'); r.picture(1, 5, 'east', 7); r.picture(19, 5, 'west', 8); r.picture(1, 12, 'east', 9); r.picture(19, 12, 'west', 0); r.put(19, 3, 19, h('clock', facing='west')); r.picture(1, 19, 'east', 5); r.sconce(9, 2, 'east'); r.sconce(11, 22, 'west')
r.trims(); r.go((10, 1), (10, 23))

r = near('clock_gallery', 13, 8, 27, 4, 8, part='plain', numbers=(81, 99), behind='hotel.behind.clock', weight=13, staff=['echo', 'echo', 'paperer', 'bellhop'], air='yesterday')
for i, z in enumerate((3, 6, 9, 12, 15, 18, 21, 24)):                             # clocks on both sides, and none of them agrees with another
    r.tall('grand_clock', 1, z, 'east'); r.tall('grand_clock', 11, z, 'west')
    if i % 2:
        r.put(1, 4, z - 1, h('clock', facing='east')); r.put(11, 4, z - 2, h('clock', facing='west'))
for z in (7, 13, 19):                                                            # an island in the middle: one goes round it
    r.fill(5, 1, z, 7, 1, z + 1, h('banquette', facing='north', color='{cloth}')); r.fill(5, 1, z + 1, 7, 1, z + 1, h('banquette', facing='south', color='{cloth}')); r.put(6, 1, z, h('panel_{wood}')); r.put(6, 1, z + 1, h('panel_{wood}')); r.put(6, 2, z, h('plant', facing='south', half='lower')); r.put(6, 3, z, h('plant', facing='south', half='upper')); r.put(6, 2, z + 1, h('table_lamp', facing='south', color='{shade}', lit='true'))
r.runner(cells((4, 1, 4, 3), (3, 3, 9, 3), (3, 4, 3, 23), (9, 4, 9, 23), (3, 23, 9, 23), (8, 24, 8, 25))); lamps(r, (6, 4), (6, 11), (6, 17), (6, 23)); r.dresser(1, 1, 'east'); r.nightstand(11, 1, 'west', lamp=False); r.sconce(6, 1, 'south', y=4); r.sconce(4, 25, 'north', y=4); r.trims()

r = near('echo_ring', 19, 7, 19, 9, 9, part='plain,key', numbers=(81, 99), behind='hotel.behind.steps', weight=12, staff=['echo', 'echo', 'neighbour'], air='yesterday')
r.fill(6, 1, 6, 12, 5, 12, PAPER); r.fill(6, 1, 6, 12, 1, 12, PANEL); r.fill(8, 1, 6, 10, 3, 6, None); r.fill(8, 1, 12, 10, 3, 12, None); r.fill(7, 1, 7, 11, 5, 11, None)      # a room within the room, open before and behind; round it goes a corridor
r.put(7, 1, 9, 'minecraft:bookshelf'); r.fill(7, 1, 8, 7, 4, 10, 'minecraft:bookshelf'); r.fill(11, 1, 8, 11, 4, 10, 'minecraft:bookshelf'); r.table(9, 9, h('table_lamp', facing='south', color='{shade}', lit='true')); r.chair(8, 8, 'east'); r.chair(10, 10, 'west', plaid=True); r.chandelier(9, 8)
for x, z, f in ((6, 4, 'south'), (12, 4, 'south'), (6, 14, 'north'), (12, 14, 'north')):
    pass
r.runner(cells((9, 1, 9, 3), (3, 3, 15, 3), (3, 3, 3, 15), (15, 3, 15, 15), (3, 15, 15, 15), (9, 15, 9, 17)))
for x, z, f in ((5, 8, 'west'), (5, 10, 'west'), (13, 8, 'east'), (13, 10, 'east')):
    r.sconce(x, z, f, y=3)
for x, z in ((3, 4), (15, 4), (3, 14), (15, 14)):
    r.chandelier(x, z)
r.dresser(1, 8, 'east'); r.put(1, 3, 8, h('mirror', facing='east')); r.wardrobe(17, 6, 'west'); r.dresser(17, 11, 'west', h('table_lamp', facing='west', color='{shade}', lit='true')); r.nightstand(1, 12, 'east'); r.tall('grand_clock', 5, 17, 'north'); r.bench(12, 17, 14, 17, 'north'); r.window(0, 4, 0, 5, y1=4, front='east'); r.window(18, 13, 18, 14, y1=4, front='west'); r.picture(9, 5, 'north', 7, y=4) if r.free(9, 4, 5) and False else None; r.plant(1, 1); r.plant(17, 17); r.trims()

# ---- the same hall of an evening before and of today. What bars the way in one is not there in the other; the clocks on the wall can be set
r = R('two_times', 23, 7, 31, kind='two_times', mood='uneasy', part='odd', numbers=(81, 99), behind='hotel.behind.clock', weight=14, mirror=False, shift=12, air='yesterday')
r.shell(x0=0, x1=10); r.shell(x0=12, x1=22); r.way_in(5); r.way_out(5)
old_ = PAPER + '[torn=true]'
def wall_across(z, X, gap=True):
    r.fill(X + 1, 1, z, X + 9, 5, z, PAPER); r.fill(X + 1, 1, z, X + 9, 1, z, PANEL)
    if gap:
        r.fill(X + 4, 1, z, X + 6, 3, z, None)
for X in (0, 12):
    for z in (8, 15, 23):
        wall_across(z, X)
    for z in (4, 11, 19, 26):
        r.put(X + 1, 2, z, h('clock', facing='east')); r.put(X + 1, 3, z, h('sconce', facing='east', lit='true' if X else 'false'))
def furnish(X, new):
    """The furniture of the hall. new: as it was; otherwise as it is by now."""
    f = '{shade}'
    r.runner([(X + x, z) for z in range(1, 30) for x in (4, 5, 6) if z not in (8, 15, 23) or True], colour='{runner}') if new else r.runner([(X + x, z) for z in range(1, 30) for x in (4, 5, 6) if _h(x, 3, z, 811) > 0.3], colour='{runner}')
    r.bench(X + 9, 2, X + 9, 4, 'west'); r.dresser(X + 9, 6, 'west', h('table_lamp', facing='west', color=f, lit=str(new).lower())) if new else r.dresser(X + 9, 6, 'west')
    r.plant(X + 1, 6) if new else r.put(X + 1, 1, 6, 'minecraft:potted_dead_bush')
    r.table(X + 9, 12, h('tea_set', facing='west', full='true')) if new else r.table(X + 9, 12, h('tea_set', facing='west', full='false')); r.chair(X + 9, 11, 'south'); r.chair(X + 9, 13, 'north', plaid=new)
    r.wardrobe(X + 1, 13, 'east'); r.nightstand(X + 9, 18, 'west', lamp=new); r.wide('piano', X + 1, 21, 'east') if new else None; r.bench(X + 9, 25, X + 9, 27, 'west'); r.dresser(X + 1, 28, 'east', h('table_lamp', facing='east', color=f, lit='true')) if new else r.dresser(X + 1, 28, 'east')
    r.picture(X + 9, 3, 'west', 6); r.picture(X + 9, 20, 'west', 9) if new else None
    for z in (4, 12, 19, 27):
        r.put(X + 5, 5, z, h('chandelier', lit=str(new or z == 27).lower()))
furnish(0, False); furnish(12, True)
# today: boards before the first way, the second wall has come down, the ceiling lies before the third
for x in (4, 5, 6):
    r.put(x, 1, 8, h('boards', facing='north', half='lower')); r.put(x, 2, 8, h('boards', facing='north', half='upper')); r.put(x, 3, 8, h('boards', facing='north', half='lower')) if False else r.put(x, 3, 8, PAPER)
r.fill(4, 1, 15, 7, 4, 15, None); r.put(7, 1, 15, h('rubble', facing='north')); r.put(4, 1, 16, h('rubble', facing='east')); r.put(7, 1, 14, h('rubble', facing='south')); r.put(6, 1, 17, h('rubble', facing='west')); r.put(3, 1, 14, 'minecraft:cobweb') if False else None
for x, y, z in ((3, 1, 22), (4, 1, 22), (5, 1, 22), (6, 1, 22), (7, 1, 22), (4, 2, 22), (5, 2, 22), (6, 2, 22), (5, 1, 21), (6, 1, 21), (4, 1, 23), (5, 1, 23), (6, 1, 23), (4, 2, 23), (5, 2, 23), (6, 2, 23), (4, 3, 23), (5, 3, 23), (6, 3, 23)):
    r.put(x, y, z, h('rubble', facing=('north', 'east', 'south', 'west')[int(_h(x, y, z, 821) * 3.99)], heap='true'))
for x, y, z, f in ((5, 3, 22, 'west'), (6, 2, 21, 'south'), (3, 2, 22, 'east')):
    r.put(x, y, z, h('rubble', facing=f))
for x, z, f in ((3, 21, 'north'), (7, 21, 'west'), (4, 20, 'east'), (6, 20, 'south'), (8, 22, 'north'), (2, 22, 'south'), (4, 21, 'west')):
    r.put(x, 1, z, h('rubble', facing=f))
r.put(4, 6, 21, 'minecraft:black_concrete'); r.put(5, 6, 21, 'minecraft:black_concrete'); r.put(5, 6, 22, 'minecraft:black_concrete'); r.put(6, 6, 22, 'minecraft:black_concrete'); r.put(5, 5, 19, None)
for x, y, z, f in ((2, 5, 2, 0), (8, 5, 9, 0), (2, 5, 17, 0), (8, 5, 28, 0), (3, 5, 24, 0)):
    r.put(x, y, z, 'minecraft:cobweb') if r.free(x, y, z) else None
for q, v in list(r.g.items()):                                                   # its paper hangs in strips
    if q[0] <= 10 and v == PAPER and _h(q[0], q[1], q[2], 827) > 0.62 and q[1] in (2, 3, 4):
        r.g[q] = old_
# yesterday: a wardrobe before the second way, for the hall was just being furnished; the first and the third stand open; and where the way on is today there was a picture
for x in (16, 17, 18):
    r.put(x, 1, 15, h('wardrobe', facing='north', half='lower')); r.put(x, 2, 15, h('wardrobe', facing='north', half='upper')); r.put(x, 3, 15, PAPER)
case_heap(r, 15, 14, 'large', 'medium', 'small', front='north'); case_heap(r, 19, 14, 'large', 'medium', front='north'); case_heap(r, 15, 16, 'large', 'large', front='south'); r.picture(17, 29, 'north', 10); r.table(17, 28, h('plant', facing='south', half='lower') if False else h('table_lamp', facing='north', color='{shade}', lit='true'))
r.fill(4, 1, 9, 6, 1, 9, None); r.runner([(x, 9) for x in (4, 5, 6)]); r.trims(x1=9, corn=True); r.trims(x0=13, x1=21, corn=True)

_CLOCKWISE = {'north': ('east', (1, 0)), 'east': ('south', (0, 1)), 'south': ('west', (-1, 0)), 'west': ('north', (0, -1))}
def wires(r, cells_, cords=(), lamps_=()):
    """Bell wire along the walls, joined as Late.Wire joins it: cells_ of (x, y, z, the side its front looks to), what cords hang on it and what lamps."""
    at = {(x, y, z): f for x, y, z, f in cells_}
    back_ = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}
    for (x, y, z), f in at.items():
        def side(to, dx, dz):
            if at.get((x + dx, y, z + dz)) in (f, back_[to]):
                return 'edge'
            fx, fz = _CLOCKWISE[{'north': 'west', 'west': 'south', 'south': 'east', 'east': 'north'}[f]][1]
            return 'further' if at.get((x + fx, y, z + fz)) == back_[to] else 'none'
        to, (dx, dz) = _CLOCKWISE[f]
        r.put(x, y, z, h('wire', facing=f, up=str(at.get((x, y + 1, z)) == f).lower(), left=side(to, dx, dz), right=side(back_[to], -dx, -dz),
                         down='edge' if at.get((x, y - 1, z)) == f or (x, y - 1, z) in cords else 'further' if (x, y - 1, z) in lamps_ else 'none'))
# ---- a door with two bells, and a cord for each at either end of the hall: they have to be pulled at once
r = near('cords', 25, 7, 15, 12, 12, kind='cords', mood='uneasy', part='odd', numbers=(81, 99), behind='hotel.behind.lift', weight=14, air='yesterday')
for x, f, hx in ((1, 'east', 10), (23, 'west', 14)):
    r.put(x, 2, 7, h('cord', facing=f)); r.spot('cord', x, 2, 7, f); r.put(hx, 3, 13, h('door_lamp', facing='north', lit='false')); r.spot('bell', hx, 3, 13, 'north')
    # a wire goes from each of them to its bell, under the ceiling
    wires(r, [(x, y, 7, f) for y in (3, 4)] + [(x, 5, z, f) for z in range(7, 14)] + [(k, 5, 13, 'north') for k in range(min(x + 1, hx), max(x - 1, hx) + 1)] + [(hx, 4, 13, 'north')], [(x, 2, 7)], [(hx, 3, 13)])
r.runner(cells((12, 1, 12, 13), (2, 7, 22, 7))); r.rug(3, 6, 5, 8); r.rug(19, 6, 21, 8)
r.chair(1, 5, 'east'); r.chair(23, 9, 'west'); r.dresser(1, 10, 'east'); r.nightstand(23, 4, 'west'); r.bench(6, 1, 9, 1, 'south'); r.bench(15, 1, 18, 1, 'south'); r.tall('grand_clock', 7, 13, 'north'); r.wardrobe(17, 13, 'north'); r.plant(1, 1); r.plant(23, 1); r.plant(20, 13); r.plant(4, 13)
lamps(r, (5, 4), (12, 4), (19, 4), (5, 10), (19, 10), (12, 10)); r.sconce(4, 1, 'south', y=4); r.sconce(20, 1, 'south', y=4); r.picture(8, 1, 'south', 8, y=4); r.picture(16, 1, 'south', 2, y=4); r.picture(1, 9, 'east', 4); r.picture(23, 6, 'west', 11); r.trims(corn=False)

# ---- a hall one goes to and fro in, five times over
r = near('echo_hall', 25, 8, 29, 12, 12, kind='echo_hall', mood='scary', part='dread', numbers=(81, 99), behind='hotel.behind.steps', weight=14, air='dread',
         walks=[[[4, 5], [20, 5], [20, 9], [4, 9]], [[20, 12], [4, 12], [4, 16], [20, 16]], [[8, 7], [8, 21], [16, 21], [16, 7]], [[4, 19], [20, 19], [20, 24], [4, 24]]])
r.runner(cells((12, 1, 12, 27)))
for x in (2, 6, 10, 14, 18, 22):
    for z in (3, 14, 26):
        if x in (2, 22) or z != 14:
            r.fill(x, 1, z, x, 6, z, h('column', axis='y'))
for z in (7, 20):
    r.window(0, z, 0, z + 2, y0=2, y1=5, front='east'); r.window(24, z, 24, z + 2, y0=2, y1=5, front='west')
for x, z in ((6, 7), (18, 7), (12, 10), (6, 14), (18, 14), (12, 18), (6, 22), (18, 22)):
    r.chandelier(x, z)
r.bench(1, 11, 1, 13, 'east'); r.bench(23, 15, 23, 17, 'west'); r.plant(1, 1); r.plant(23, 1); r.plant(1, 27); r.plant(23, 27); r.dresser(1, 17, 'east'); r.nightstand(23, 11, 'west', lamp=False); r.put(23, 3, 12, h('mirror', facing='west')); r.put(1, 3, 16, h('mirror', facing='east')); r.sconce(8, 1, 'south', y=4); r.sconce(16, 1, 'south', y=4); r.sconce(8, 27, 'north', y=4); r.sconce(16, 27, 'north', y=4); r.trims()

# ---- a table for two. One of the cups is half empty
r = near('second_cup', 13, 6, 13, 3, 9, kind='cozy', mood='cozy', part='cozy', numbers=(81, 99), behind='hotel.behind.fire', weight=11)
r.rug(4, 4, 8, 8); r.table(6, 6, h('tea_set', facing='south', full='true')); r.spot('tea', 6, 2, 6); r.chair(5, 6, 'east', plaid=True); r.chair(7, 6, 'west', plaid=False); r.table(6, 5, h('tea_set', facing='north', full='false')); words(r, 6, 7, 9, 'north') if False else None
r.fill(5, 1, 11, 5, 4, 11, 'minecraft:bricks'); r.fill(7, 1, 11, 7, 4, 11, 'minecraft:bricks'); r.fill(6, 2, 11, 6, 4, 11, 'minecraft:bricks'); r.put(6, 1, 11, h('hearth', facing='north', lit='true')); r.put(6, 1, 12, 'minecraft:bricks')
for x in (5, 6, 7):
    r.put(x, 3, 10, h('mantel', facing='north'))
r.put(5, 4, 10, 'minecraft:candle[candles=3,lit=true]'); r.put(7, 4, 10, 'minecraft:potted_blue_orchid'); r.put(6, 4, 10, h('clock', facing='north')) if False else None
r.tall('grand_clock', 1, 9, 'east'); r.dresser(1, 5, 'east', h('radio', facing='east')); r.dresser(1, 6, 'east', 'minecraft:cake'); r.nightstand(8, 7, 'west', lamp=False) if False else None; r.bench(11, 4, 11, 6, 'west'); r.table(10, 5, h('table_lamp', facing='west', color='{shade}', lit='true')); r.nightstand(11, 8, 'west'); words(r, 11, 8, 9, 'west') if False else r.put(10, 1, 7, h('nightstand', facing='west')); words(r, 10, 7, 9, 'west')
r.window(12, 9, 12, 10, front='west'); r.wardrobe(1, 2, 'east'); r.picture(1, 7, 'east', 5); r.picture(11, 5, 'west', 0); r.sconce(6, 1, 'south'); r.sconce(11, 2, 'west'); r.sconce(3, 11, 'north'); r.chandelier(6, 4); r.plant(11, 1); r.spot('cat', 6, 1, 9, 'south', '0.0625'); r.trims()

# ================================================================================================ 91 to 99: one's own
def places_odd(r, seed, n=7):
    """Places for a thing nobody would have put there: let into a wall, up on a wardrobe, on a table in place of its lamp, under the ceiling."""
    out = []
    doors = {(q[1], q[3]) for q in r.spots if q[0] in ('in', 'out', 'shut', 'exit_door')}
    ok, seen = r.walk()
    near_ = lambda x, y, z: any(abs(x - a) + abs(z - c) <= 3 and -1 <= y - b <= 3 for a, b, c in seen)
    for (x, y, z), v in sorted(r.g.items()):
        if any(abs(x - a) + abs(z - c) < 2 for a, c in doors) or not near_(x, y, z):
            continue
        if v in (PAPER, PAPER2) and y in (2, 3):                                  # in a wall, with nothing hung before it
            for d, (dx, dz) in STEP.items():
                q = (x + dx, y, z + dz)
                if 0 < q[0] < r.sx - 1 and 0 < q[2] < r.sz - 1 and r.free(*q) and r.free(q[0], y - 1, q[2]):
                    out.append((_h(x, y, z, seed) + 0.25, x, y, z, d)); break
        elif 'wardrobe' in v and 'half=upper' in v and r.free(x, y + 1, z) and y + 1 < r.sy - 1:
            out.append((_h(x, y, z, seed) * 0.5, x, y + 1, z, v.split('facing=')[1].split(',')[0].rstrip(']')))
        elif any(k in v for k in ('hotel_table[', 'hotel_dresser[')) or v == H + 'table':
            if r.free(x, y + 1, z) or 'table_lamp' in r.g[x, y + 1, z]:
                out.append((_h(x, y, z, seed) * 0.7, x, y + 1, z, 'south' if 'facing=' not in v else v.split('facing=')[1].split(',')[0].rstrip(']')))
        elif v == CEIL and y <= 6 and r.free(x, y - 1, z) and y > 4:
            out.append((_h(x, y, z, seed) + 0.75, x, y, z, 'south'))
    out.sort()
    took = []
    for k, x, y, z, f in out:
        if len(took) < n and all(abs(x - a) + abs(z - c) > 2 for a, b, c in took):
            took.append((x, y, z)); r.spot('odd', x, y, z, f)
    return r

def yours(src, name, seed, **kw):
    """A room of the floors below whose walls are becoming those of one's home; and one thing from there has got into it."""
    r = again(src, name, F10, misplaced=True, air=kw.pop('air', 'home'), behind=kw.pop('behind', 'hotel.behind.clock'), **kw)
    return places_odd(r, seed)
for _n, (_s, _k) in enumerate((('bedroom_small', dict(staff=['echo', 'matron'], weight=10)), ('bedroom_twin', dict(staff=['echo', 'matron'], weight=10)), ('sitting_room', dict(staff=['echo', 'neighbour'], weight=10)), ('reading_room', dict(staff=['echo', 'bellhop'], weight=10)),
        ('breakfast_room', dict(staff=['echo', 'bellhop'], weight=9)), ('gallery', dict(staff=['echo'], weight=9)), ('corridor_bend', dict(staff=['echo'], weight=9)), ('rain_corridor', dict(staff=['echo'], weight=9)), ('wardrobe_corridor', dict(staff=['echo', 'neighbour'], weight=9)),
        ('stairs_up', dict(staff=['echo'], weight=8)), ('late_library', dict(staff=['echo', 'neighbour'], weight=9, lamps=None)), ('echo_ring', dict(staff=['echo'], weight=9)), ('garden_hall', dict(staff=[], weight=7, air='garden')))):
    yours(_s, 'own_' + {'garden_hall': 'garden', 'late_library': 'library', 'echo_ring': 'ring', 'reading_room': 'reading', 'sitting_room': 'sitting', 'breakfast_room': 'breakfast', 'bedroom_small': 'room', 'bedroom_twin': 'twin', 'gallery': 'gallery', 'corridor_bend': 'bend', 'rain_corridor': 'rain', 'wardrobe_corridor': 'wardrobes', 'stairs_up': 'stairs'}[_s], 9100 + _n, **_k)

# a place the dream remembers, set up like scenery between curtains
def stage(name, side, down, up, numbers, weight, **kw):
    w = side * 2 + 1
    r = R(name, w + 2, down + up + 3, w + 8, kind='own', mood='uneasy', numbers=numbers, part=kw.pop('part', 'odd'), behind='hotel.behind.clock', weight=weight, mirror=False, sky='stars', air='still', side=side, down=down, up=up, **kw)
    c = side + 1
    y0 = down
    r.fill(0, 0, 0, w + 1, down + up + 2, w + 7, h('velvet')); r.fill(c - 1, 1, 1, c + 1, 3, 3, None); r.fill(c - 1, 1, w + 4, c + 1, 3, w + 6, None); r.fill(c - 1, 0, 0, c + 1, 0, 3, FLOOR); r.fill(c - 1, 0, w + 4, c + 1, 0, w + 7, FLOOR); r.way_in(c); r.way_out(c)
    r.fill(1, 1, 4, w, down + up + 1, w + 3, None); r.fill(1, 0, 4, w, 0, w + 3, FLOOR); r.curtain(c, 3); r.curtain(c, w + 4); r.runner([(c, 1), (c, 2), (c, w + 5), (c, w + 6)], colour='red')
    r.sconce(c - 1, 2, 'east'); r.sconce(c + 1, 2, 'west'); r.sconce(c - 1, w + 5, 'east'); r.sconce(c + 1, w + 5, 'west'); r.spot('home', 1, 1 + down, 4); r.spot('home_to', w, down + up, w + 3)
    return r
stage('own_place', 7, 4, 8, F10, 14, of='place'); stage('own_place_two', 7, 4, 8, F10, 10, of='place'); stage('own_place_last', 9, 1, 8, (99, 99), 10, part='last')

# ---- one comes in and is there already
r = near('selves', 15, 6, 15, 7, 7, kind='selves', mood='scary', part='odd,dread', numbers=F10, behind='hotel.behind.breath', weight=14, air='still')
r.rug(4, 5, 10, 10); r.table(7, 7, h('table_lamp', facing='north', color='{shade}', lit='true')); r.chair(5, 7, 'east', plaid=True); r.spot('self', 5, 1, 7, 'east', 'sit:0.3'); r.chair(9, 7, 'west'); r.chair(7, 9, 'north'); r.spot('self', 9, 1, 7, 'west', 'sit:0.3')
for x in (2, 3, 4):
    r.fill(x, 1, 13, x, 3, 13, 'minecraft:bookshelf')
r.spot('self', 3, 1, 12, 'south', 'stand'); r.window(14, 9, 14, 11, front='west'); r.spot('self', 12, 1, 10, 'east', 'stand'); r.bed(2, 3, 'west'); r.nightstand(1, 2, 'east'); r.spot('self', 1, 1, 3, 'east', 'lie:0.56') ; r.dresser(13, 4, 'west'); r.put(13, 3, 4, h('mirror', facing='west')); r.spot('self', 11, 1, 4, 'east', 'stand')
r.wardrobe(1, 7, 'east'); r.tall('grand_clock', 10, 13, 'north'); r.plant(13, 13); r.plant(13, 1); r.picture(1, 9, 'east', 7); r.picture(5, 1, 'south', 9); r.chandelier(7, 4); r.chandelier(7, 11); r.sconce(9, 1, 'south'); r.sconce(1, 11, 'east'); r.sconce(13, 7, 'west'); r.runner(cells((7, 1, 7, 4), (7, 11, 7, 13))); r.trims()

r = near('own_corridor', 11, 6, 31, 5, 5, part='plain', numbers=F10, behind='hotel.behind.steps', weight=12, staff=['echo', 'echo', 'neighbour'], air='home', misplaced=True)
solid(r); dig(r, (3, 1, 7, 29)); r.runner(cells((4, 1, 6, 29)))
for i, z in enumerate((4, 9, 14, 19, 24)):                                       # rooms open to the corridor on both sides, each with a corner of somebody's life
    x0, x1 = (1, 2) if i % 2 == 0 else (8, 9)
    dig(r, (x0, z, x1, z + 2)); f, bx = ('east', 1) if i % 2 == 0 else ('west', 9)
    (r.chair(bx, z, f, plaid=True), r.table(bx, z + 1, h('table_lamp', facing=f, color='{shade}', lit='true')), r.plant(bx, z + 2)) if i % 3 == 0 else (r.dresser(bx, z, f), r.put(bx, 3, z + 1, h('mirror', facing=f)), r.nightstand(bx, z + 2, f)) if i % 3 == 1 else (r.wardrobe(bx, z, f), r.case(bx, z + 2, 'large', f), r.sconce(bx, z + 1, f))
for z in (2, 8, 14, 20, 27):
    r.chandelier(5, z)
for z, x, f, n in ((6, 8, 'west', '='), (12, 2, 'east', '='), (17, 8, 'west', '='), (22, 2, 'east', '=')):
    r.shut(x, z, OPP[f], n)
r.picture(7, 13, 'west', 8); r.picture(3, 18, 'east', 1); r.trims(); places_odd(r, 9201)

r = near('home_hearth', 13, 6, 13, 9, 3, kind='cozy', mood='cozy', part='cozy', numbers=F10, behind='hotel.behind.fire', weight=12)
r.rug(4, 4, 8, 8); r.fill(1, 1, 5, 1, 4, 5, 'minecraft:bricks'); r.fill(1, 1, 7, 1, 4, 7, 'minecraft:bricks'); r.fill(1, 2, 6, 1, 4, 6, 'minecraft:bricks'); r.put(1, 1, 6, h('hearth', facing='east', lit='true')); r.put(0, 1, 6, 'minecraft:bricks')
for z in (5, 6, 7):
    r.put(2, 3, z, h('mantel', facing='east'))
r.put(2, 4, 5, 'minecraft:potted_poppy'); r.put(2, 4, 7, 'minecraft:candle[candles=4,lit=true]'); r.chair(4, 5, 'west', plaid=True); r.chair(4, 7, 'west', plaid=True); r.table(5, 6, h('tea_set', facing='west', full='true')); r.spot('tea', 5, 2, 6); r.spot('cat', 3, 1, 6, 'west', '0.0625')
r.put(11, 1, 3, 'minecraft:crafting_table'); r.put(11, 1, 4, 'minecraft:furnace[facing=west,lit=true]'); r.put(11, 1, 5, 'minecraft:chest[facing=west]'); r.put(11, 1, 6, 'minecraft:chest[facing=west]') if False else r.put(11, 1, 6, 'minecraft:barrel[facing=west]'); r.put(11, 3, 3, h('shelf', facing='west')); r.put(11, 3, 4, h('shelf', facing='west')); r.put(11, 4, 3, 'minecraft:potted_oak_sapling'); r.put(11, 4, 4, 'minecraft:lantern[hanging=false]')
r.bed(9, 10, 'east'); r.nightstand(10, 11, 'north'); r.put(10, 1, 9, h('nightstand', facing='north')) if False else None; r.dresser(1, 10, 'east', h('radio', facing='east')); r.dresser(1, 2, 'east', 'minecraft:cake'); r.nightstand(6, 11, 'north', lamp=False); words(r, 6, 11, 11, 'north'); r.window(7, 12, 9, 12, front='north'); r.window(5, 0, 6, 0, front='south'); r.picture(1, 8, 'east', 2) if r.free(1, 3, 8) else None; r.chandelier(6, 6); r.sconce(3, 1, 'south'); r.sconce(11, 8, 'west'); r.trims()

# ================================================================================================ landings
r = landing('landing_70', decor='landing_70', air='lobby', sky='moon')
r.bed(3, 6, 'west'); r.nightstand(1, 7, 'east'); r.bed(3, 8, 'west'); hang(r, 9, 1, 4); r.tall('vending', 1, 17, 'east', lit='true'); r.bench(1, 19, 3, 19, 'north'); r.table(4, 19, h('table_lamp', facing='north', color='{shade}', lit='true')); r.spot('cat', 2, 1, 8, 'west', '0.5625')
r.window(16, 6, 16, 8, front='west'); r.window(16, 17, 16, 19, front='west'); r.window(1, 21, 4, 21, front='north'); r.chair(14, 6, 'south', plaid=True); r.chair(14, 8, 'north', plaid=True); r.table(14, 7, h('tea_set', facing='west', full='true')); r.spot('tea', 14, 2, 7); r.rug(12, 6, 13, 8, colour='{runner}'); r.plant(15, 5); r.plant(15, 20)
r.table(12, 19, 'dreamrift:music_box'); r.spot('music', 12, 2, 19); r.linen(1, 1, 5, 'east', own=True); r.linen(1, 2, 5, 'east'); words(r, 1, 7, 1, 'east') if False else None; r.put(12, 1, 5, h('umbrella_stand', facing='south')); lights(r)

r = landing('landing_80', decor='landing_80', air='lobby')
rack(r, 1, 5, 5, 'south', 8001, 1); rack(r, 1, 20, 5, 'north', 8002, 1); trunk(r, 1, 1, 7, 2, 4, 9, 'oxblood', 'east'); r.tall('vending', 1, 17, 'east', lit='true'); case_heap(r, 4, 8, 'large', 'medium', 'small', front='east'); case_heap(r, 1, 18, 'large', 'medium', front='east')
r.window(16, 6, 16, 8, front='west'); r.chair(14, 6, 'south', plaid=True); r.chair(14, 8, 'north', plaid=True); r.table(14, 7, h('tea_set', facing='west', full='true')); r.spot('tea', 14, 2, 7); r.rug(12, 6, 13, 8, colour='{runner}'); r.plant(15, 5); trunk(r, 14, 1, 17, 15, 3, 19, 'green', 'west'); r.spot('cat', 14, 4, 18, 'west', '0.0'); r.table(12, 20, 'dreamrift:music_box'); r.spot('music', 12, 2, 20); lights(r)

r = landing('landing_90', decor='landing_90', air='lobby')
for z in (6, 7, 8):
    r.tall('grand_clock', 1, z, 'east')
r.tall('grand_clock', 15, 17, 'west'); r.tall('grand_clock', 15, 19, 'west'); r.put(15, 2, 18, h('clock', facing='west')); r.tall('vending', 1, 17, 'east', lit='true'); r.bench(1, 19, 3, 19, 'north'); r.table(4, 19, h('table_lamp', facing='north', color='{shade}', lit='true')); r.spot('cat', 2, 1, 19, 'north', '0.44')
r.window(16, 6, 16, 8, front='west'); r.window(1, 21, 4, 21, front='north'); r.chair(14, 6, 'south', plaid=True); r.chair(14, 8, 'north', plaid=True); r.table(14, 7, h('tea_set', facing='west', full='true')); r.spot('tea', 14, 2, 7); r.rug(12, 6, 13, 8, colour='{runner}'); r.plant(15, 5); r.table(12, 19, 'dreamrift:music_box'); r.spot('music', 12, 2, 19); r.put(3, 1, 5, h('umbrella_stand', facing='south')); lights(r)

# ================================================================================================ 100: the hall that is a clock
FA, HI, CX, CZ = 32, 21, 23, 51                                                   # the level of its floor, how high it is, its middle
ROOF = FA + 1 + HI
_polar = lambda x, z: (math.hypot(x - CX, z - CZ), math.atan2(x - CX, -(z - CZ)) / (2 * math.pi) * 13 + 0.5)
_round = lambda k, r: (CX + round(math.sin(k * 2 * math.pi / 13) * r), CZ - round(math.cos(k * 2 * math.pi / 13) * r))
_run = lambda x, z: 'x' if abs(z - CZ) > abs(x - CX) else 'z'                     # along which axis its wall goes here
_look = lambda x, z: ('south' if z < CZ else 'north') if abs(z - CZ) > abs(x - CX) else ('east' if x < CX else 'west')         # which way something on the wall looks: into the hall
MARBLE_, NIGHT_ = H + 'marble', H + 'marble_dark'
gilt = lambda axis='y': h('gilt', axis=axis)

def hall():
    """The upper hall by itself, as a map of its blocks. Everything in it is reckoned round its middle: thirteen sectors, one for each hour, the first about the way in."""
    g = {}
    for x in range(47):
        for z in range(CZ - 23, CZ + 24):
            r, a = _polar(x, z)
            if r > 23.3:
                continue
            k, t = int(a // 1) % 13, a % 1.0                                      # the hour, and how far one is through it: a half is its middle
            rim = min(t, 1 - t) * r * 2 * math.pi / 13                            # blocks to the next column line
            mid = abs(t - 0.5) * r * 2 * math.pi / 13                             # blocks to the middle of the hour
            wall_ = r >= 21.6
            ax = _run(x, z)
            # ---- the floor
            if r < 1.6:
                f = gilt()
            elif r < 2.6:
                f = NIGHT_
            elif r < 3.7:
                f = MARBLE_
            elif r < 4.75:
                f = gilt()
            elif r < 13.5:
                f = h('hour', hour=13 if k == 0 else k, lit='true') if (x + z) % 2 == 0 else (NIGHT_ if k % 2 else H + 'parquet_dark')
                if rim < 0.62:
                    f = gilt()                                                   # between two hours a line of brass
            elif r < 14.5:
                f = gilt()
            elif r < 16.6:
                f = NIGHT_
            elif r < 17.6:
                f = gilt()
            else:
                f = MARBLE_ if (x + z) % 2 else NIGHT_
            g[x, FA, z] = f
            # ---- the ceiling: a night with ribs of gold
            c = NIGHT_
            if 6.4 <= r < 7.4 or 13.7 <= r < 14.6 or r >= 6.4 and rim < 0.6 and r < 21.6:
                c = gilt()
            elif r < 6.4:
                c = NIGHT_
            g[x, ROOF, z] = c
            if wall_:
                pil = rim < 0.95
                for y in range(FA + 1, ROOF):
                    u = y - FA
                    if u == 1:
                        v = NIGHT_
                    elif u in (7, 18):
                        v = gilt(ax)
                    elif u in (8, 19, 20):
                        v = MARBLE_
                    elif pil:
                        v = H + 'marble_column[axis=y]'
                    elif u < 7:
                        frame = abs(mid - 3.4) < 0.5 or u == 2 and mid < 3.4 or u == 6 and mid < 3.4
                        v = gilt('y' if abs(mid - 3.4) < 0.5 else ax) if frame else PAPER
                    elif u == 9:
                        v = NIGHT_
                    else:
                        win = mid < 1.6 and 10 <= u <= 17
                        frame = (mid < 2.6 and 10 <= u <= 17) and not win
                        v = h('rain_pane') if win and r < 22.7 else gilt() if frame else PAPER2
                    g[x, y, z] = v
                continue
            # ---- the gallery all round, and the beam under it
            if r >= 17.4:
                g[x, FA + 8, z] = MARBLE_
            if 16.6 <= r < 17.6:
                g[x, FA + 8, z] = gilt(ax); g[x, FA + 7, z] = gilt(ax)
                g[x, FA + 9, z] = h('balustrade')
            # ---- a hollow moulding between wall and ceiling
            if r >= 20.6:
                g[x, ROOF - 1, z] = MARBLE_; g[x, ROOF - 2, z] = MARBLE_ if r >= 21.2 else g.get((x, ROOF - 2, z))
            elif r >= 19.4:
                g[x, ROOF - 1, z] = MARBLE_
    g = {p: v for p, v in g.items() if v}
    inside_ = {(x, z) for x in range(47) for z in range(CZ - 23, CZ + 24) if _polar(x, z)[0] < 21.6}
    edge_ = {(x, z) for x, z in inside_ if (lambda f: (x + STEP[OPP[f]][0], z + STEP[OPP[f]][1]) not in inside_)(_look(x, z))}             # where something hangs on the wall
    # ---- thirteen columns, each on the line between two hours
    for k in range(13):
        x, z = _round(k + 0.5, 17.6)
        for y in range(FA + 1, ROOF):
            u = y - FA
            g[x, y, z] = MARBLE_ if u in (1, 9) else gilt() if u in (7, 8, 18, 19) else H + 'marble_column[axis=y]'
        f = _look(x, z)
        dx, dz = STEP[f]
        if (x + dx, FA + 5, z + dz) not in g:
            g[x + dx, FA + 5, z + dz] = h('sconce', facing=f, lit='true')
    # ---- in the middle of every hour a garland of glass from the ceiling, and a lamp under the gallery
    for k in range(13):
        x, z = _round(k, 14.6)
        g[x, ROOF - 1, z] = 'minecraft:chain[axis=y]'; g[x, ROOF - 2, z] = gilt(); g[x, ROOF - 3, z] = h('chandelier', lit='true'); g[x, ROOF - 4, z] = h('crystal')
        for dx, dz in STEP.values():
            g[x + dx, ROOF - 2, z + dz] = gilt(); g[x + dx, ROOF - 3, z + dz] = h('crystal'); g[x + dx, ROOF - 4, z + dz] = h('crystal')
        for dx, dz in ((1, 1), (1, -1), (-1, 1), (-1, -1)):
            g[x + dx, ROOF - 2, z + dz] = h('crystal')
        x, z = _round(k, 19.7)
        g[x, FA + 7, z] = h('chandelier', lit='true')
    # ---- heavy red curtains on both sides of the windows over the gallery
    for k in range(13):
        for s in (1, -1):
            for w in (2.0, 2.9):
                q = None
                for x in range(47):
                    for z in range(CZ - 23, CZ + 24):
                        if (x, z) in edge_:
                            r, a = _polar(x, z)
                            d = (((a - k - 0.5 + 6.5) % 13) - 6.5) * r * 2 * math.pi / 13
                            if abs(d - s * w) < 0.5 and (q is None or abs(d - s * w) < q[0]):
                                q = (abs(d - s * w), x, z)
                if q:
                    x, z = q[1], q[2]
                    for y in range(FA + 10, FA + 18):
                        g.setdefault((x, y, z), h('curtain', facing=_look(x, z), color='{drape}', open='true'))
    # ---- what stands along the wall
    def by_wall(k, off=0.0, r=20.9):
        x, z = _round(k + off, r)
        f = _look(x, z)
        dx, dz = STEP[OPP[f]]
        while _polar(x + dx, z + dz)[0] < 21.6:
            x, z = x + dx, z + dz
        return x, z, f
    def bed_(k):
        x, z, f = by_wall(k)
        b = OPP[f]
        dx, dz = STEP[f]
        g[x, FA + 1, z] = h('bed', facing=b, part='head', color='{cloth}'); g[x + dx, FA + 1, z + dz] = h('bed', facing=b, part='foot', color='{cloth}')
        for s in (1, -1):                                                         # with a curtain on either side
            sx, sz = (s, 0) if dx == 0 else (0, s)
            q = (x + 2 * sx, FA + 1, z + 2 * sz)
            if _polar(q[0], q[2])[0] < 21.6 and q not in g:
                g[q] = h('nightstand', facing=f)
                g[q[0], FA + 2, q[2]] = h('table_lamp', facing=f, color='{shade}', lit='true') if s > 0 else h('nightstand', facing=f)
                if s < 0:
                    del g[q[0], FA + 2, q[2]]
    for k in (2, 4, 9, 11):
        bed_(k)
    for k in (3, 10):                                                            # a table with what there is at a ball
        for i, off in enumerate((-0.18, -0.09, 0.0, 0.09, 0.18)):
            x, z, f = by_wall(k, off, 20.4)
            if (x, FA + 1, z) in g:
                continue
            g[x, FA + 1, z] = h('counter_{wood}', facing=f)
            g[x, FA + 2, z] = ('minecraft:cake', h('tea_set', facing=f, full='true'), h('table_lamp', facing=f, color='{shade}', lit='true'), h('tea_set', facing=f, full='true'), 'minecraft:cake')[i]
    for k in (5, 8, 1, 12):
        for off in (-0.12, 0.0, 0.12):
            x, z, f = by_wall(k, off, 20.8)
            if (x, FA + 1, z) not in g:
                g[x, FA + 1, z] = h('banquette', facing=f, color='{cloth}')
        x, z, f = by_wall(k)
        g[x, FA + 4, z] = h('picture', facing=f, picture={5: 6, 8: 10, 1: 0, 12: 3}[k])
    for k in (0.36, -0.36, 5.65, 6.4, 7.0):
        x, z, f = by_wall(k)
        if (x, FA + 1, z) not in g:
            g[x, FA + 1, z] = h('plant', facing='south', half='lower'); g[x, FA + 2, z] = h('plant', facing='south', half='upper')
    return g

r = R('landing_100', 47, ROOF + 1, 78, kind='ballroom', numbers=None, decor='ballroom', below=FA, sky='stars')
_A = hall()
# the hall under it: the same, half a turn about the way in
for _p, (_n, _st) in joints(_A).items():
    x, y, z = _p
    if _n.startswith(H + 'balustrade'):
        _n, _st = _n, {'over': 'true'}
    elif _n.startswith(H + 'crystal'):
        _st = {'over': 'true'}
    elif _n.startswith(H + 'hour'):
        _st = {**_st, 'lit': 'false'}                                             # (up there nobody reads them)
    elif _n.startswith(H + 'gilt') or _n.startswith(H + 'marble_column'):
        pass
    else:
        _n, _st = head_down(_n, _st)
    if _n:
        r.put(46 - x, ROOF - y, z, whole(_n, _st))
for _p, _v in _A.items():
    r.put(*_p, _v)
# between the two of them the works of the clock: whoever looks down where an hour has gone sees them
r.fill(CX - 19, FA - 9, CZ - 19, CX + 19, FA - 9, CZ + 19, 'minecraft:black_concrete')
for x in range(CX - 20, CX + 21):
    for z in range(CZ - 20, CZ + 21):
        d = math.hypot(x - CX, z - CZ)
        if 18.2 <= d < 19.6:
            r.fill(x, FA - 9, z, x, FA - 1, z, 'minecraft:black_concrete')
        elif d >= 19.6 and not r.free(x, FA - 9, z) and r.g[x, FA - 9, z] == 'minecraft:black_concrete':
            r.put(x, FA - 9, z, None)
def wheel(r, cx, cz, y, rad, teeth, body, rimb, phase=0.0, spokes=4):
    """A wheel lying flat: a rim, spokes, a hub, and teeth."""
    for x in range(int(cx - rad - 2), int(cx + rad + 3)):
        for z in range(int(cz - rad - 2), int(cz + rad + 3)):
            d, a = math.hypot(x - cx, z - cz), math.atan2(z - cz, x - cx) + phase
            if math.hypot(x - CX, z - CZ) >= 18.2:
                continue
            tooth = (a / (2 * math.pi) * teeth) % 1.0 < 0.5
            sp = min(abs(math.sin(a * spokes / 2.0)) * d, 9) < 0.9
            if rad - 1.6 <= d < rad or d < 2.3 or rad <= d < rad + 1.3 and tooth:
                r.put(x, y, z, rimb)
            elif d < rad and sp:
                r.put(x, y, z, body)
wheel(r, CX, CZ, FA - 8, 11.5, 26, 'minecraft:waxed_cut_copper', gilt())
wheel(r, CX + 10, CZ - 9, FA - 6, 5.5, 13, 'minecraft:waxed_exposed_cut_copper', 'minecraft:waxed_exposed_copper', 0.2)
wheel(r, CX - 11, CZ + 7, FA - 6, 6.5, 15, 'minecraft:waxed_exposed_cut_copper', 'minecraft:waxed_exposed_copper', 0.1)
wheel(r, CX - 8, CZ - 11, FA - 7, 4.5, 11, 'minecraft:waxed_cut_copper', gilt(), 0.3)
wheel(r, CX + 8, CZ + 12, FA - 7, 4.8, 12, 'minecraft:waxed_cut_copper', gilt(), 0.0)
for x, z, y0 in ((CX + 10, CZ - 9, -8), (CX - 11, CZ + 7, -8), (CX - 8, CZ - 11, -8), (CX + 8, CZ + 12, -8)):
    r.fill(x, FA + y0, z, x, FA - 5, z, H + 'marble_column[axis=y]')
for x in range(CX - 2, CX + 3):                                                  # its axle, which carries the middle of the floor
    for z in range(CZ - 2, CZ + 3):
        if abs(x - CX) + abs(z - CZ) < 4:
            r.fill(x, FA - 8, z, x, FA - 1, z, gilt() if abs(x - CX) + abs(z - CZ) < 2 else 'minecraft:waxed_cut_copper')
for k in range(13):
    x, z = _round(k, 13.0)
    r.put(x, FA - 5, z, 'minecraft:light[level=11]') if r.free(x, FA - 5, z) else None
# the hour on the ceiling, and the same one on the floor below
r.put(CX, ROOF - 1, CZ, h('great_clock', over='false')); r.put(CX, 1, CZ, h('great_clock', over='true'))
r.spot('hall', CX, FA + 1, CZ, 'south', f'17,{HI}'); r.spot('dome', CX, 1, CZ, 'south')
# ---- before it, a cloakroom like the landings below
c = landing('_cloakroom'); del ROOMS['_cloakroom']
c.tall('vending', 1, 6, 'east', lit='true'); c.bench(1, 17, 1, 19, 'east'); c.table(2, 18, h('table_lamp', facing='east', color='{shade}', lit='true')); c.spot('cat', 1, 1, 18, 'east', '0.44'); c.plant(1, 20); c.plant(15, 5); c.plant(1, 8)
c.window(16, 6, 16, 8, front='west'); c.chair(14, 6, 'south', plaid=True); c.chair(14, 8, 'north', plaid=True); c.table(14, 7, h('tea_set', facing='west', full='true')); c.spot('tea', 14, 2, 7); c.rug(12, 6, 13, 8, colour='{runner}')
for z in (17, 18, 19):
    c.tall('coats', 15, z, 'west')
c.case(13, 20, 'large', 'north'); c.case(13, 20, 'medium', 'north', 2); c.table(12, 17, 'dreamrift:music_box'); c.spot('music', 12, 2, 17); c.nightstand(15, 20, 'west', lamp=False); c.put(4, 1, 20, h('umbrella_stand', facing='north')); lights(c)
_cut = settled(c.laid())
for (x, y, z), v in _cut.items():
    if z <= 21:
        r.put(x + 15, y + FA, z, v)
for q in c.spots:
    if q[0] not in ('exit_door', 'curtain_out', 'out'):
        r.spots.append([q[0], q[1] + 15, q[2] + FA, q[3]] + q[4:])
# the way from the one into the other: coats on both sides, and velvet that is let down when he does not wish to be disturbed
r.fill(19, FA, 21, 27, FA, 28, FLOOR); r.fill(20, FA + 1, 22, 26, FA + 6, 27, PAPER); r.fill(20, FA + 1, 22, 26, FA + 1, 27, PANEL); r.fill(20, FA + 7, 22, 26, FA + 7, 27, CEIL)
r.fill(21, FA + 1, 22, 25, FA + 6, 27, None); r.fill(22, FA + 1, 21, 24, FA + 3, 21, None)
for x in range(20, 27):
    for y in range(FA + 5, FA + 8):
        if r.free(x, y, 21) or y > FA + 5:
            r.put(x, y, 21, PAPER)
for x in range(21, 26):
    for z in range(28, 31):
        for y in range(FA + 1, FA + 7):
            if _polar(x, z)[0] >= 21.6:
                r.put(x, y, z, None)
for z in (23, 24, 25):
    r.put(21, FA + 1, z, h('coats', facing='east', half='lower')); r.put(21, FA + 2, z, h('coats', facing='east', half='upper')); r.put(25, FA + 1, z, h('coats', facing='west', half='lower')); r.put(25, FA + 2, z, h('coats', facing='west', half='upper'))
r.sconce(21, 24, 'east', y=FA + 4); r.sconce(25, 24, 'west', y=FA + 4); r.put(23, FA + 6, 24, h('chandelier', lit='true'))
for x in (21, 25):
    r.fill(x, FA + 1, 28, x, FA + 5, 28, H + 'marble_column[axis=y]'); r.put(x, FA + 6, 28, gilt())
for x in (22, 23, 24):
    r.put(x, FA + 6, 28, gilt('x'))
r.runner([(x, z) for x in (22, 23, 24) for z in range(20, 28)], y=FA + 1, colour='red')
r.spot('gate', 21, FA + 1, 27, 'south'); r.spot('gate_to', 25, FA + 6, 27, 'south')
# in the turned hall both ways are closed with velvet
for x in range(21, 26):
    for z in range(28, 31):
        for y in range(FA + 1, FA + 7):
            if _polar(x, z)[0] >= 21.6:
                r.put(46 - x, ROOF - y, z, h('velvet'))
# a bell on a little table, and canes that somebody has left
r.put(26, FA + 1, 32, h('table')); r.put(26, FA + 2, 32, h('bell')); r.put(20, FA + 1, 32, h('umbrella_stand', facing='south'))
# the way on, at six
r.fill(25, FA, 74, 31, FA + 6, 77, h('velvet')); r.fill(26, FA, 73, 30, FA + 5, 73, h('velvet')) if False else None
r.fill(28, FA + 1, 73, 28, FA + 2, 73, None); velvet(r, 28, 74, FA + 1); r.spot('exit_door', 28, FA + 1, 73); r.spot('curtain_out', 28, FA + 1, 75); r.fill(28, FA + 1, 77, 28, FA + 2, 77, None); r.spot('out', 28, FA + 1, 77); r.runner([(28, 77)], y=FA + 1, colour='red')
# (the wall of a round hall goes in steps: the door stands in a portal of its own, a step out from the wall and as wide on either side)
r.fill(27, FA + 1, 73, 27, FA + 3, 73, PAPER); r.fill(29, FA + 1, 73, 29, FA + 3, 73, PAPER); r.fill(28, FA + 3, 73, 28, FA + 4, 73, PAPER)
r.fill(26, FA + 1, 72, 30, FA + 6, 72, PAPER); r.fill(26, FA + 1, 72, 30, FA + 1, 72, h('marble_dark')); r.fill(28, FA + 1, 72, 28, FA + 2, 72, None); r.put(28, FA + 3, 72, gilt('x'))
for x in (26, 30):
    r.fill(x, FA + 1, 71, x, FA + 4, 71, H + 'marble_column[axis=y]'); r.put(x, FA + 5, 71, gilt())
r.fill(27, FA + 5, 71, 29, FA + 5, 71, gilt('x')); r.fill(26, FA + 6, 71, 30, FA + 6, 71, gilt('x'))
r.put(27, FA + 3, 71, h('sconce', facing='north', lit='true')); r.put(29, FA + 3, 71, h('sconce', facing='north', lit='true')); r.put(28, FA + 4, 71, h('clock', facing='north'))
r.runner([(28, z) for z in (70, 71, 72)], y=FA + 1, colour='red')
# whoever has ever overslept here is dancing: thirteen couples in two rings, one against the other; and when he is called they look on from the gallery
r.spot('dance', CX, FA + 1, CZ, 'south', '7.6,7.6,5'); r.spot('dance', CX, FA + 1, CZ, 'south', '12.6,12.6,8'); r.spot('gallery', CX, FA + 9, CZ, 'south', '19.9')

# ================================================================================================ thirteen doors: where somebody is put for whom a key has been turned
r = R('strange_corridor', 9, 7, 27, kind='passage', numbers=None, decor='strange')
r.shell(); r.spot('in', 4, 1, 2, 'south'); r.runner(cells((3, 1, 5, 25)))
for i, z in enumerate((3, 7, 11, 15, 19, 23)):
    r.spot('door', 0, 1, z, 'west'); r.spot('door', 8, 1, z, 'east')
    if i < 5:
        r.sconce(1, z + 2, 'east'); r.sconce(7, z + 2, 'west'); r.chandelier(4, z + 2) if i % 2 == 0 else None
r.spot('door', 4, 1, 26, 'south'); r.put(4, 4, 25, h('clock', facing='north')); r.picture(2, 1, 'south', 7); r.picture(6, 1, 'south', 11); r.put(4, 3, 1, h('mirror', facing='south')); r.plant(1, 1); r.plant(7, 1)
r.keep |= {(x, 1, z + d) for x in (1, 7) for z in (3, 7, 11, 15, 19, 23) for d in (-1, 0, 1)}
r.trims(corn=True)

# ================================================================================================ a cart that somebody has left standing
def left_cart(r, seed):
    """Where a cart may stand which nobody needs any more: by a wall, away from the doors and out of everybody's way. One place to a room; whether it stands there is another matter."""
    ok, seen = r.walk()
    doors = [(q[1], q[3]) for q in r.spots if q[0] in ('in', 'out', 'shut', 'exit_door')]
    way = {(x, z) for x, y, z in seen if y == 1}
    out = []
    for x, z in sorted(way):
        if any(abs(x - a) + abs(z - c) < 4 for a, c in doors) or not all(r.free(x + i, y, z + j) for i in (-1, 0, 1) for j in (-1, 0, 1) for y in (1, 2) if (i, j) in ((0, 0), (0, 1), (0, -1))):
            continue
        for d, (dx, dz) in (('west', (-1, 0)), ('east', (1, 0))):
            if not r.free(x + dx, 1, z) and all(r.free(x - dx * k, 1, z) for k in (1, 2)):
                out.append((_h(x, 1, z, seed), x, z))
    if out:
        k, x, z = min(out)
        r.spot('trolley', x, 1, z, 'south' if k * 97 % 1 < 0.5 else 'north')
    return bool(out)
for _n, _r in enumerate([_r for _r in ROOMS.values() if _r.meta['kind'] == 'plain' and tuple(_r.meta.get('numbers', ())) in (F7, F8)]):
    left_cart(_r, 9300 + _n)

# ================================================================================================ what they are dressed in, and what is given on which number
DECORS.update({
    'moonless': _d('moth_black', 'stripe_gray', 'navy', 'navy', 'parquet_dark', 'purple', 'purple', 'black', shade='yellow', numbers=F7),
    'vigil': _d('damask_blue', 'lozenge_blue', 'mahogany', 'mahogany', 'parquet_dark', 'blue', 'red', 'blue', shade='yellow', numbers=F7),
    'taper': _d('stripe_purple', 'damask_purple', 'walnut', 'walnut', 'parquet_dark', 'purple', 'purple', 'purple', shade='orange', numbers=F7),
    'owl': _d('fan_brown', 'lozenge_brown', 'walnut', 'mahogany', 'parquet_dark', 'brown', 'brown', 'green', shade='yellow', numbers=F7),
    'lullaby': _d('fan_blue', 'moth_blue', 'navy', 'navy', 'parquet_dark', 'blue', 'light_blue', 'gray', shade='white', numbers=F7, sheet='light_blue'),
    'valise': _d('stripe_brown', 'damask_brown', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'brown', 'red', numbers=F8),
    'satchel': _d('lozenge_orange', 'stripe_yellow', 'walnut', 'walnut', 'parquet_dark', 'green', 'green', 'green', numbers=F8),
    'porter': _d('damask_green', 'stripe_green', 'walnut', 'mahogany', 'parquet_dark', 'red', 'red', 'green', numbers=F8, tile=H + 'tiles_green'),
    'steamer': _d('stripe_blue', 'fan_light_blue', 'navy', 'navy', 'parquet_light', 'blue', 'blue', 'light_blue', numbers=F8),
    'carpetbag': _d('damask_magenta', 'moth_magenta', 'mahogany', 'mahogany', 'parquet_dark', 'purple', 'purple', 'magenta', numbers=F8),
    'heliotrope': _d('moth_purple', 'fan_purple', 'navy', 'navy', 'parquet_dark', 'purple', 'magenta', 'purple', numbers=F9),
    'faded': _d('damask_light_gray', 'sprig_white', 'cream', 'cream', 'parquet_light', 'light_gray', 'gray', 'white', numbers=F9),
    'sepia': _d('sprig_yellow', 'stripe_brown', 'walnut', 'walnut', 'parquet_dark', 'brown', 'brown', 'brown', shade='yellow', numbers=F9),
    'refrain': _d('lozenge_purple', 'lozenge_magenta', 'mahogany', 'navy', 'parquet_dark', 'magenta', 'purple', 'purple', numbers=F9),
    'mine_indigo': _d('damask_purple', 'stripe_purple', 'navy', 'navy', 'parquet_dark', 'purple', 'purple', 'purple', numbers=F10),
    'mine_lilac': _d('sprig_purple', 'stripe_magenta', 'cream', 'cream', 'parquet_light', 'purple', 'purple', 'magenta', numbers=F10),
    'mine_blue': _d('moth_blue', 'sprig_blue', 'navy', 'navy', 'parquet_dark', 'blue', 'blue', 'purple', numbers=F10),
    'nested': _d('stripe_red', 'damask_red', 'mahogany', 'mahogany', 'parquet_dark', 'blue', 'blue', 'blue', shade='yellow'),
    'landing_70': _d('stripe_blue', 'moth_blue', 'navy', 'navy', 'parquet_dark', 'blue', 'blue', 'blue', shade='yellow', ceiling=H + 'ceiling'),
    'landing_80': _d('damask_brown', 'stripe_brown', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'brown', 'red', ceiling=H + 'ceiling'),
    'landing_90': _d('fan_purple', 'lozenge_purple', 'navy', 'navy', 'parquet_dark', 'purple', 'magenta', 'purple', ceiling=H + 'ceiling'),
    'ballroom': _d('damask_purple', 'moth_purple', 'navy', 'navy', 'parquet_star', 'red', 'red', 'red', ceiling=H + 'ceiling', ballroom=H + 'marble'),
    'strange': _d('moth_purple', 'stripe_purple', 'mahogany', 'mahogany', 'parquet_dark', 'purple', 'purple', 'purple', ceiling=H + 'plaster'),
})
FLOORS.update({
    'floor_07': {'numbers': [61, 70], 'staff': 70, 'fears': 22, 'who': ['matron', 'cart', 'bellhop', 'neighbour', 'paperer'],
                 'places': [['plain'], ['plain'], ['odd'], ['key'], ['cozy'], ['odd'], ['plain'], ['dread'], ['odd'], ['plain']], 'shuffle': [[3, 4], [6, 7, 8], [9, 10]]},
    'floor_08': {'numbers': [71, 80], 'staff': 70, 'fears': 26, 'who': ['bellhop', 'cart', 'matron', 'neighbour', 'paperer'],
                 'places': [['plain'], ['=cases'], ['key'], ['plain'], ['cozy'], ['plain'], ['odd'], ['dread'], ['key', 'plain'], ['odd', 'plain']], 'shuffle': [[2, 3], [4, 6], [7, 8, 9]]},
    'floor_09': {'numbers': [81, 90], 'staff': 74, 'fears': 26, 'who': ['echo', 'cart', 'bellhop', 'matron', 'neighbour', 'paperer'],
                 'places': [['yesterday'], ['lesson_echo|plain'], ['yesterday'], ['odd'], ['yesterday'], ['cozy'], ['odd'], ['yesterday'], ['dread'], ['yesterday']], 'shuffle': [[3, 4], [7, 8], [9, 10]]},
    'floor_10': {'numbers': [91, 99], 'staff': 40, 'fears': 45, 'who': ['echo', 'matron', 'neighbour', 'bellhop'],
                 'places': [['plain'], ['odd'], ['plain'], ['key'], ['cozy'], ['odd'], ['plain'], ['dread'], ['last', 'odd']], 'shuffle': [[2, 3], [6, 7, 8]]},
})
