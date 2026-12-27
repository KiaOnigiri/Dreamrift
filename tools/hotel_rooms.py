# The rooms of the hotel "The Thirteenth Hour", drawn as code and written as data (data/dreamrift/dreamrift_hotel_rooms). x goes to the right of one who
# comes in, z away from them, y up; the way in is in the near wall (z = 0), the way out in the far one. Walls, floor and ceiling belong to the room.
# What is in braces is put in by the decor of the night. Run from hotel_data.py; `python3 hotel_rooms.py` alone checks the plans and prints their list.
import json, os
H = 'dreamrift:hotel_'
PAPER, PAPER2, PANEL, FLOOR, CEIL = H + 'wallpaper_{paper}', H + 'wallpaper_{paper2}', H + 'panel_{wood}', '{floor}', '{ceiling}'
RUN = H + 'runner_{runner}'
OPP = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}
STEP = {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}
RIGHT = {'north': 'east', 'east': 'south', 'south': 'west', 'west': 'north'}      # turned clockwise
ROOMS = {}
WALLS = ('wallpaper', 'panel_', 'velvet', 'plaster', 'column', 'parquet', 'tiles', 'bookshelf', 'planks', '{floor}', '{ceiling}', '{tile}', 'bricks', 'rain_pane', 'garden_glass', 'gilt', 'moss_block', 'paint_', 'canvas', 'minecraft:glass', 'hotel_lining', 'hotel_leather', 'hotel_marble', 'hotel_hour')
SOFT = ('runner', 'skirting', 'cornice', 'portiere', 'curtain', 'picture', 'sconce', 'plate', 'door_lamp', 'lift_door', 'torch', 'carpet', 'sheet', 'high_water', 'climb_', 'ivy', 'cave_vines', 'fern', 'grass', 'bluet', 'lily', 'allium',
        'daisy', 'light[', 'drizzle', 'hotel_coats', 'hotel_note', 'hotel_cord', 'hotel_latch', 'hotel_small_door', 'hotel_crystal')                                            # what one walks through

def h(name, **props):
    return H + name + ('[' + ','.join(f'{k}={v}' for k, v in props.items()) + ']' if props else '')

def settled(g):
    """The same blocks without the skirting and the cornice that would run on straight with no wall behind them: a corner piece whose fellow has given way to a chest of drawers, to ivy or to a lamp
    sticks out into the room (Furniture.Trim makes a corner only of two). And without vines that hang from nothing."""
    g = dict(g)
    wet = H + 'high_water'
    for (x, y, z), v in list(g.items()):                                          # a chandelier under high water hangs from the ceiling all the same: its rod goes up through the water
        while v.startswith(H + 'chandelier') and g.get((x, y + 1, z)) == wet:
            y += 1
            g[x, y, z] = wet + ('[rod=1]' if g.get((x, y + 1, z)) == wet else '[rod=2]')
    size = lambda p: next((k for k in ('large', 'medium', 'small') if (g.get(p) or '').startswith(H + 'suitcase_' + k)), None)
    for x, y, z in sorted(g, key=lambda p: p[1]):                                 # suitcases put one upon another are a thing of their own: no lid is as high as a block, and what stood on it would hang in the air
        if size((x, y, z)) and not size((x, y - 1, z)):
            all_ = [size((x, y, z))]
            while size((x, y + len(all_), z)):
                all_.append(size((x, y + len(all_), z)))
            if len(all_) > 1:
                look = {('large', 'medium', 'small'): 0, ('large', 'medium'): 1, ('medium', 'small'): 2, ('large', 'large', 'medium'): 3, ('large', 'large', 'small'): 3, ('large', 'small'): 4, ('large', 'large'): 5}[tuple(all_)]
                f = g[x, y, z].split('facing=')[1].split(',')[0].rstrip(']')
                for k in range(1, len(all_)):
                    g[x, y + k, z] = None
                g[x, y, z] = h('luggage', facing=f, look=look, open='false')
    g = {p: v for p, v in g.items() if v is not None}
    kind = lambda p: next((k for k in ('skirting', 'cornice') if g.get(p, '').startswith(H + k + '_')), None)
    front = lambda p: g[p].split('facing=')[1].split(',')[0].rstrip(']')
    at = lambda p, d: (p[0] + STEP[d][0], p[1], p[2] + STEP[d][1])
    along = lambda d: d in ('north', 'south')
    while True:
        loose = []
        for p in g:
            k = kind(p)
            if 'cave_vines' in g[p] and not any(w in g.get((p[0], p[1] + 1, p[2]), '') for w in WALLS + ('cave_vines', 'leaves', '_log')):
                loose.append(p)
            if not k:
                continue
            f = front(p); b = at(p, OPP[f])
            if any(w in g.get(b, '') for w in WALLS):
                continue
            side = at(p, front(b)) if kind(b) == k and along(front(b)) != along(f) else None
            if not side or kind(side) == k and front(side) == f:
                loose.append(p)
        if not loose:
            return g
        for p in loose:
            del g[p]

class R:
    def __init__(s, name, sx, sy, sz, kind='plain', mood='uneasy', numbers=(1, 20), weight=10, part='plain', behind='', decor='', mirror=True, **args):
        s.name, s.sx, s.sy, s.sz = name, sx, sy, sz
        s.meta = {'kind': kind, 'mood': mood, 'weight': weight, 'mirror': mirror}
        if numbers:
            s.meta['numbers'] = list(numbers)
        if behind:
            s.meta['behind'] = behind
        if decor:
            s.meta['decor'] = decor
        s.args = {'part': part, **args} if numbers else dict(args)
        s.g, s.spots, s.track, s.keep, s.carpets = {}, [], [], set(), {}
        ROOMS[name] = s

    # ---- blocks
    def put(s, x, y, z, spec):
        assert 0 <= x < s.sx and 0 <= y < s.sy and 0 <= z < s.sz, (s.name, x, y, z, spec)
        if spec is None:
            s.g.pop((x, y, z), None)
        else:
            s.g[x, y, z] = spec
        return s

    def fill(s, x0, y0, z0, x1, y1, z1, spec):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    s.put(x, y, z, spec)
        return s

    def free(s, x, y, z):
        return (x, y, z) not in s.g

    def wall(s, x, y, z):
        """Whether something that fills its block stands there: a wall, not a piece of furniture."""
        v = s.g.get((x, y, z), '')
        return any(k in v for k in WALLS) and 'turned_' not in v

    def shell(s, paper=PAPER, panel=PANEL, floor=FLOOR, ceil=CEIL, x0=0, z0=0, x1=None, z1=None, y0=0, y1=None):
        """A box: floor, ceiling, walls papered over a panel."""
        x1, z1, y1 = s.sx - 1 if x1 is None else x1, s.sz - 1 if z1 is None else z1, s.sy - 1 if y1 is None else y1
        s.fill(x0, y0, z0, x1, y0, z1, floor)
        s.fill(x0, y1, z0, x1, y1, z1, ceil)
        for y in range(y0 + 1, y1):
            b = panel if y == y0 + 1 else paper
            s.fill(x0, y, z0, x1, y, z0, b); s.fill(x0, y, z1, x1, y, z1, b)
            s.fill(x0, y, z0, x0, y, z1, b); s.fill(x1, y, z0, x1, y, z1, b)
        return s

    def way_in(s, x, y=1):
        s.put(x, y, 0, None); s.put(x, y + 1, 0, None)
        s.spot('in', x, y, 0, 'south')
        return s

    def way_out(s, x, y=1):
        s.spot('out', x, y, s.sz - 1, 'south')
        return s

    def spot(s, name, x, y, z, facing='south', arg=''):
        s.spots.append([name, x, y, z, facing] + ([arg] if arg != '' else []))
        return s

    def shut(s, x, z, facing, number='', y=1):
        """A door that does not open, in a wall; one looks that way when one looks at it. number: what its plate says, "=" the number of the room itself."""
        return s.spot('shut', x, y, z, facing, number)

    # ---- what runs along the walls
    def trims(s, y0=1, top=None, skirt=True, corn=True, x0=1, z0=1, x1=None, z1=None):
        """Skirting along the floor and a cornice under the ceiling, wherever there is a wall beside and nothing in the way."""
        x1, z1, top = s.sx - 2 if x1 is None else x1, s.sz - 2 if z1 is None else z1, s.sy - 2 if top is None else top
        doors = {(a[1], a[3]) for a in s.spots if a[0] in ('in', 'out', 'shut', 'door2', 'wall', 'front', 'thirteen', 'exit_door')}
        before = {(x + dx, z + dz) for x, z in doors for dx, dz in STEP.values()}
        for y, name, on in ((y0, 'skirting', skirt), (top, 'cornice', corn)):
            if not on:
                continue
            for x in range(x0, x1 + 1):
                for z in range(z0, z1 + 1):
                    if not s.free(x, y, z) or (x, y, z) in s.keep or name == 'skirting' and (x, z) in before:
                        continue
                    f = None
                    for d in ('south', 'north', 'east', 'west'):          # corners look along z, and turn by themselves
                        dx, dz = STEP[OPP[d]]
                        if s.wall(x + dx, y, z + dz):
                            f = d
                            break
                    if f is None:
                        for dx, dz in ((-1, -1), (1, -1), (-1, 1), (1, 1)):   # round a corner that stands out into the room
                            if s.wall(x + dx, y, z + dz) and not s.wall(x, y, z + dz) and not s.wall(x + dx, y, z):
                                f = 'south' if dz < 0 else 'north'
                                break
                    if f:
                        s.put(x, y, z, h(f'{name}_{{wood}}', facing=f))
        return s

    def runner(s, cells, y=1, colour='{runner}'):
        for x, z in cells:
            s.carpets[x, y, z] = colour
            if s.free(x, y, z) or 'skirting' in s.g[x, y, z]:
                s.put(x, y, z, H + f'runner_{colour}')
        return s

    def laid(s):
        """All blocks, with the floor changed under what stands on a carpet: it carries the carpet on through the cell of the thing."""
        g = dict(s.g)
        for (x, y, z), colour in s.carpets.items():
            if not s.free(x, y, z) and 'runner_' not in s.g[x, y, z] and not s.wall(x, y, z) and s.wall(x, y - 1, z):
                g[x, y - 1, z] = H + f'laid_{colour}'
        return g

    def rug(s, x0, z0, x1, z1, y=1, colour='{runner}'):
        return s.runner([(x, z) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1)], y, colour)

    # ---- furniture: `front` is the way it looks
    def bed(s, x, z, to, colour='{cloth}'):
        """The foot stands here, the pillow lies that way."""
        dx, dz = STEP[to]
        s.put(x, 1, z, h('bed', facing=to, part='foot', color=colour)); s.put(x + dx, 1, z + dz, h('bed', facing=to, part='head', color=colour))
        return s

    def linen(s, x, y, z, front, own=False):
        """A block of folded linen; own: with sheets in the colour of the house among the white ones."""
        return s.put(x, y, z, h('linen', facing=front, color='{linen}' if own else 'white'))

    def nightstand(s, x, z, front, lamp=True, y=1):
        s.put(x, y, z, h('nightstand', facing=front))
        if lamp:
            s.put(x, y + 1, z, h('table_lamp', facing=front, color='{shade}', lit='true'))
        return s

    def dresser(s, x, z, front, top=None):
        s.put(x, 1, z, h('dresser', facing=front))
        if top:
            s.put(x, 2, z, top)
        return s

    def tall(s, name, x, z, front, y=1, **props):
        s.put(x, y, z, h(name, facing=front, half='lower', **props)); s.put(x, y + 1, z, h(name, facing=front, half='upper', **props))
        return s

    def wardrobe(s, x, z, front):
        return s.tall('wardrobe', x, z, front)

    def plant(s, x, z):
        return s.tall('plant', x, z, 'south')

    def chair(s, x, z, front, plaid=False, colour='{cloth}', y=1):
        return s.put(x, y, z, h('armchair', facing=front, color=colour, plaid=str(plaid).lower()))

    def bench(s, x0, z0, x1, z1, front, colour='{cloth}'):
        return s.fill(x0, 1, z0, x1, 1, z1, h('banquette', facing=front, color=colour))

    def table(s, x, z, top=None):
        s.put(x, 1, z, h('table'))
        if top:
            s.put(x, 2, z, top)
        return s

    def lamp(s, x, y, z, front='south', lit=True):
        return s.put(x, y, z, h('table_lamp', facing=front, color='{shade}', lit=str(lit).lower()))

    def sconce(s, x, z, front, y=3, lit=True):
        return s.put(x, y, z, h('sconce', facing=front, lit=str(lit).lower()))

    def chandelier(s, x, z, y=None):
        return s.put(x, s.sy - 2 if y is None else y, z, h('chandelier', lit='true'))

    def picture(s, x, z, front, n, y=3):
        return s.put(x, y, z, h('picture', facing=front, picture=n))

    def wide(s, name, x, z, front):
        """Two blocks wide; the left piece, seen from the front, stands here."""
        dx, dz = STEP[RIGHT[RIGHT[RIGHT[front]]]]
        s.put(x, 1, z, h(name, facing=front, part='left')); s.put(x + dx, 1, z + dz, h(name, facing=front, part='right'))
        return s

    def window(s, x0, z0, x1, z1, y0=2, y1=4, front=None, drape=True, open=True):
        """Panes in a wall with the night behind them, and curtains on the side of the room."""
        # (in a chain of rooms the next one stands right behind the far wall, and the last behind the near one: there the glass is dark)
        between = 'numbers' in s.meta and z0 == z1 and z0 in (0, s.sz - 1)
        s.fill(x0, y0, z0, x1, y1, z1, h('rain_pane', night='true') if between else h('rain_pane'))
        if front and drape:
            dx, dz = STEP[front]
            for x in range(min(x0, x1), max(x0, x1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    for y in range(y0, y1 + 1):
                        if s.free(x + dx, y, z + dz):
                            s.put(x + dx, y, z + dz, h('curtain', facing=front, color='{drape}', open=str(open).lower()))
        return s

    def curtain(s, x, z, y=1):
        """The heavy curtain of a passage, across the way along z."""
        s.put(x, y, z, h('portiere', facing='north', half='lower', color='red')); s.put(x, y + 1, z, h('portiere', facing='north', half='upper', color='red'))
        return s

    def case(s, x, z, size, front, y=1):
        return s.put(x, y, z, h('suitcase_' + size, facing=front))

    def go(s, *cells):
        """The way of the luggage cart."""
        s.track = [[x, 1, z] for x, z in cells]
        return s

    # ---- out
    def data(s):
        keys, pal, g = {}, {}, settled(s.laid())
        chars = '#.oxabcdefghijklmnpqrstuvwyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!$%&*+-=/|~^<>?:;,@_'
        chars += ''.join(chr(c) for c in range(0xC0, 0x17F) if chr(c).isalpha())
        layers = []
        for y in range(s.sy):
            rows = []
            for z in range(s.sz):
                row = ''
                for x in range(s.sx):
                    v = g.get((x, y, z))
                    if v is None:
                        row += ' '
                        continue
                    if v not in keys:
                        keys[v] = chars[len(keys)]
                        pal[keys[v]] = v
                    row += keys[v]
                rows.append(row)
            layers.append(rows)
        o = dict(s.meta)
        o['size'] = [s.sx, s.sy, s.sz]
        o['args'] = s.args
        o['spots'] = s.spots
        if s.track:
            o['track'] = s.track
        o['palette'] = pal
        o['layers'] = layers
        return o

    def walk(s):
        """Every cell one can walk to from the way in, by steps of at most one block up or down; for checking that the way out is among them."""
        def solid(x, y, z):
            v = s.g.get((x, y, z), '')
            return v != '' and not any(k in v for k in SOFT)
        i = next(a for a in s.spots if a[0] == 'in')
        o = next(a for a in s.spots if a[0] == 'out')
        start, goal = (i[1], i[2], i[3]), (o[1], o[2], o[3] - 1)
        seen, todo = {start}, [start]
        while todo:
            x, y, z = todo.pop()
            for dx, dz in STEP.values():
                for dy in (0, 1, -1, -2, -3):
                    n = (x + dx, y + dy, z + dz)
                    if not (0 <= n[0] < s.sx and 0 <= n[2] < s.sz and 0 < n[1] < s.sy) or n in seen or solid(*n) or solid(n[0], n[1] + 1, n[2]) or not solid(n[0], n[1] - 1, n[2]):
                        continue
                    if dy == 1 and solid(x, y + 2, z) or dy < 0 and any(solid(n[0], k, n[2]) for k in range(n[1], y + 2)):
                        continue
                    seen.add(n); todo.append(n)
        return goal in seen, seen

def near(name, sx, sy, sz, x_in, x_out, **kw):
    """The usual beginning: a papered box with a way in and a way out."""
    r = R(name, sx, sy, sz, **kw)
    r.shell()
    r.way_in(x_in); r.way_out(x_out)
    return r

def cells(*boxes):
    return [(x, z) for x0, z0, x1, z1 in boxes for x in range(x0, x1 + 1) for z in range(z0, z1 + 1)]

# ================================================================================================ rooms where nothing is untrue
r = near('bedroom_small', 9, 6, 10, 4, 4, part='plain,key', behind='hotel.behind.snore', weight=12, staff=['bellhop', 'paperer'])
r.runner(cells((4, 1, 4, 8)))
r.bed(6, 4, 'east'); r.nightstand(7, 3, 'west'); r.nightstand(7, 5, 'west', lamp=False)
r.wardrobe(1, 3, 'east'); r.dresser(1, 5, 'east', h('table_lamp', facing='east', color='{shade}', lit='true'))
r.window(2, 9, 2, 9, front='north'); r.put(2, 1, 8, h('radiator', facing='north'))
r.chair(1, 7, 'east'); r.case(7, 7, 'medium', 'west'); r.picture(7, 4, 'west', 1); r.picture(1, 7, 'east', 4)
r.sconce(1, 1, 'south'); r.sconce(7, 8, 'north')
r.trims()

r = near('bedroom_twin', 11, 6, 11, 5, 3, part='plain,key', behind='hotel.behind.steps', weight=12, staff=['bellhop', 'paperer'])
r.runner(cells((5, 1, 5, 5), (3, 5, 5, 5), (3, 5, 3, 9)))
r.bed(8, 3, 'east'); r.bed(8, 7, 'east'); r.nightstand(9, 5, 'west')
r.dresser(1, 4, 'east', h('table_lamp', facing='east', color='{shade}', lit='true')); r.put(1, 3, 4, h('mirror', facing='east'))
r.wardrobe(1, 6, 'east'); r.chair(1, 2, 'east', plaid=True); r.table(2, 1)
r.window(7, 10, 8, 10, front='north'); r.put(7, 1, 9, h('radiator', facing='north'))
r.picture(9, 3, 'west', 2); r.picture(9, 7, 'west', 7); r.case(6, 9, 'small', 'north'); r.case(9, 1, 'large', 'south')
r.sconce(3, 1, 'south'); r.sconce(1, 8, 'east'); r.sconce(9, 9, 'west')
r.trims()

r = near('corridor', 9, 6, 21, 4, 4, part='plain', behind='hotel.behind.steps', weight=14, staff=['cart', 'cart', 'paperer', 'bellhop'], air='corridor')
r.fill(1, 1, 1, 2, 4, 19, PAPER); r.fill(6, 1, 1, 7, 4, 19, PAPER); r.fill(1, 1, 1, 2, 1, 19, PANEL); r.fill(6, 1, 1, 7, 1, 19, PANEL)
for z, side in ((4, 0), (9, 1), (15, 0)):                                # niches to step into
    x0, x1 = (1, 2) if side == 0 else (6, 7)
    r.fill(x0, 1, z, x1, 4, z + 1, None)
    back, f = (1, 'east') if side == 0 else (7, 'west')
    if z == 9:
        r.wardrobe(back, z, f); r.plant(back, z + 1)
    else:
        r.chair(back, z, f); r.sconce(back, z + 1, f)
r.runner(cells((4, 1, 4, 19), (3, 1, 3, 19), (5, 1, 5, 19)))
for z in (2, 7, 12, 18):
    r.chandelier(4, z)
r.shut(5 + 1, 5, 'east', '5'); r.shut(5 + 1, 14, 'east', '7'); r.shut(2, 11, 'west', '6'); r.shut(2, 18, 'west', '8')
r.picture(3, 7, 'east', 0); r.picture(5, 17, 'west', 5)
r.trims(skirt=False); r.go((4, 1), (4, 19))

r = near('corridor_bend', 17, 6, 17, 3, 13, part='plain', behind='hotel.behind.steps', weight=12, staff=['cart', 'cart', 'paperer', 'bellhop'], air='corridor')
r.fill(1, 1, 1, 15, 4, 15, PAPER); r.fill(1, 1, 1, 15, 1, 15, PANEL)
r.fill(2, 1, 1, 4, 4, 9, None); r.fill(2, 1, 7, 14, 4, 9, None); r.fill(12, 1, 7, 14, 4, 15, None)
r.fill(7, 1, 5, 9, 4, 6, None); r.bench(7, 5, 9, 5, 'south'); r.picture(8, 5, 'south', 8)
r.fill(5, 1, 3, 5, 4, 4, None); r.wardrobe(5, 3, 'west'); r.plant(5, 4)
r.fill(11, 1, 12, 11, 4, 13, None); r.chair(11, 12, 'east'); r.put(11, 1, 13, h('umbrella_stand', facing='east'))
r.runner(cells((3, 1, 3, 8), (3, 8, 13, 8), (13, 8, 13, 15)))
r.chandelier(3, 3); r.chandelier(3, 8); r.chandelier(8, 8); r.chandelier(13, 8); r.chandelier(13, 13)
r.sconce(7, 6, 'south') if r.free(7, 3, 6) and False else None
r.shut(1, 5, 'west', '3'); r.shut(6, 10, 'south', '4'); r.shut(15, 11, 'east', '9'); r.picture(10, 7, 'south', 3); r.picture(2, 7, 'east', 9)
r.trims(); r.go((3, 1), (3, 8), (13, 8), (13, 15))

r = near('many_doors', 9, 6, 24, 4, 4, kind='many_doors', part='plain', behind='hotel.behind.steps', weight=10, staff=['bellhop'], air='corridor')
r.runner(cells((3, 1, 5, 22)))
for z in (3, 7, 11, 15, 19):
    r.shut(0, z, 'west'); r.shut(8, z, 'east')
for z in (5, 13, 21):
    r.sconce(1, z, 'east'); r.sconce(7, z, 'west')
for z in (9, 17):
    r.chandelier(4, z); r.plant(1, z); r.put(7, 1, z, h('umbrella_stand', facing='west'))
r.shut(1, 23, 'south'); r.shut(7, 23, 'south'); r.picture(1, 1, 'south', 10); r.picture(7, 1, 'south', 6)
r.trims(); r.go((4, 1), (4, 22))

r = near('bathroom', 10, 6, 10, 3, 6, part='plain,key', behind='hotel.behind.water', weight=11, staff=['bellhop'], air='tiles')
r.shell(paper=PAPER2, panel='{tile}', floor='{tile}'); r.way_in(3); r.fill(0, 2, 1, 0, 2, 8, '{tile}'); r.fill(9, 2, 1, 9, 2, 8, '{tile}')
r.wide('bath', 8, 4, 'west'); r.put(8, 1, 2, h('basin', facing='west')); r.put(8, 3, 2, h('mirror', facing='west'))
r.window(9, 6, 9, 7, front='west'); r.put(8, 1, 7, h('radiator', facing='west')) if r.free(8, 1, 7) else None
r.nightstand(1, 5, 'east', lamp=True); r.dresser(1, 7, 'east'); r.put(1, 2, 7, 'minecraft:flower_pot') ; r.tall('coat_rack', 1, 2, 'east')
r.rug(3, 4, 5, 6, colour='{runner}'); r.bench(1, 8, 2, 8, 'north'); r.case(4, 8, 'small', 'north')
r.chandelier(4, 5); r.sconce(7, 1, 'south'); r.sconce(3, 8, 'north')
r.trims(skirt=False)

r = near('sitting_room', 13, 6, 12, 6, 9, part='plain,key', behind='hotel.behind.clock', weight=11, staff=['bellhop', 'paperer'])
r.rug(4, 4, 8, 7); r.table(6, 5, h('tea_set', facing='south', full='true')); r.chair(4, 5, 'east'); r.chair(8, 5, 'west'); r.chair(6, 7, 'north', plaid=True)
r.bench(3, 10, 6, 10, 'north'); r.window(3, 11, 6, 11, front='north')
for z in (3, 4, 5):
    r.fill(1, 1, z, 1, 3, z, 'minecraft:bookshelf')
r.put(1, 2, 4, 'minecraft:chiseled_bookshelf[facing=east,slot_0_occupied=true,slot_1_occupied=false,slot_2_occupied=true,slot_3_occupied=true,slot_4_occupied=true,slot_5_occupied=false]')
r.dresser(11, 4, 'west', h('radio', facing='west')); r.nightstand(11, 6, 'west'); r.put(11, 3, 5, h('clock', facing='west')); r.plant(1, 1); r.plant(11, 10)
r.wardrobe(1, 8, 'east'); r.picture(11, 8, 'west', 3); r.picture(1, 6, 'east', 5); r.chandelier(6, 5); r.sconce(3, 1, 'south'); r.sconce(9, 1, 'south'); r.sconce(8, 10, 'north')
r.trims()

r = near('luggage_room', 11, 6, 12, 5, 5, part='plain,key,key', behind='hotel.behind.steps', weight=11, staff=['bellhop', 'bellhop'])
r.shell(paper=PAPER2)
r.way_in(5)
def heap(x, z, front, *sizes):
    for i, k in enumerate(sizes):
        r.case(x, z, k, front, 1 + i)
for a in ((1, 2, 'east', 'large'), (1, 3, 'east', 'medium'), (2, 2, 'east', 'small'), (1, 6, 'east', 'large'), (1, 7, 'south', 'large'), (2, 7, 'north', 'medium'), (9, 3, 'west', 'large'),
          (9, 4, 'west', 'medium'), (8, 4, 'south', 'small'), (9, 7, 'west', 'large'), (9, 8, 'north', 'medium'), (3, 10, 'north', 'large'), (8, 10, 'north', 'small')):
    r.case(a[0], a[1], a[3], a[2])
for x, z, c in ((1, 9, 'x'), (2, 9, 'z'), (9, 1, 'x'), (9, 10, 'z')):
    r.put(x, 1, z, 'minecraft:barrel[facing=up]')
r.put(1, 2, 9, h('suitcase_small', facing='east')); r.tall('coat_rack', 1, 10, 'east'); r.put(9, 2, 1, h('table_lamp', facing='south', color='{shade}', lit='true'))
r.runner(cells((5, 1, 5, 10))); r.chandelier(5, 5); r.sconce(3, 1, 'south'); r.sconce(8, 10, 'north'); r.sconce(1, 5, 'east'); r.shut(10, 6, 'east'); r.picture(9, 9, 'west', 11)
r.trims()

r = near('gallery', 9, 7, 19, 4, 4, part='plain', behind='hotel.behind.clock', weight=10, staff=['paperer', 'paperer', 'cart'], air='corridor')
r.runner(cells((3, 1, 5, 17)))
for i, z in enumerate((2, 4, 7, 9, 12, 14, 16)):
    r.picture(1, z, 'east', (i * 5) % 12); r.picture(7, z + (1 if i % 2 else 0), 'west', (i * 7 + 3) % 12)
for z in (3, 8, 13):
    r.sconce(1, z, 'east', y=4); r.sconce(7, z, 'west', y=4)
r.bench(1, 5, 1, 6, 'east'); r.bench(7, 10, 7, 12, 'west'); r.put(1, 1, 10, h('table')); r.put(1, 2, 10, h('table_lamp', facing='east', color='{shade}', lit='true')); r.plant(7, 6); r.plant(1, 15)
r.chandelier(4, 5); r.chandelier(4, 13)
r.trims(); r.go((4, 1), (4, 17))

r = near('linen_passage', 9, 6, 16, 2, 6, part='plain,key', behind='hotel.behind.steps', weight=9, staff=['bellhop', 'paperer'], air='corridor')
r.shell(paper=PAPER2); r.way_in(2)
for z, x0, x1 in ((3, 1, 4), (6, 4, 7), (9, 1, 5), (12, 3, 7)):                  # sheets hung across
    for x in range(x0, x1 + 1):
        for y in (2, 3, 4):
            r.put(x, y, z, h('curtain', facing='north', color='white', open='false'))
for z in (1, 2, 4):
    r.put(7, 1, z, 'minecraft:barrel[facing=west]'); r.linen(7, 2, z, 'west'); r.linen(7, 3, z, 'west', own=True)
r.dresser(1, 7, 'east'); r.dresser(1, 8, 'east', h('table_lamp', facing='east', color='{shade}', lit='true')); r.nightstand(7, 10, 'west'); r.wardrobe(1, 13, 'east'); r.put(3, 1, 14, h('basin', facing='north'))
r.put(7, 1, 7, h('radiator', facing='west')); r.put(7, 1, 8, h('radiator', facing='west')); r.linen(1, 1, 11, 'east'); r.linen(1, 1, 10, 'east', own=True); r.linen(1, 2, 10, 'east')
r.sconce(4, 1, 'south'); r.sconce(1, 5, 'east'); r.sconce(7, 11, 'west'); r.chandelier(4, 7); r.sconce(4, 14, 'north')
r.trims(skirt=False)

r = near('breakfast_room', 15, 6, 14, 7, 11, part='plain,key', behind='hotel.behind.clock', weight=10, staff=['bellhop', 'paperer'])
for x, z in ((3, 4), (11, 4), (3, 9), (10, 8)):
    r.table(x, z, h('tea_set', facing='south', full='true') if (x + z) % 2 else h('table_lamp', facing='south', color='{shade}', lit='true')); r.chair(x - 1, z, 'east'); r.chair(x + 1, z, 'west')
r.bench(1, 12, 5, 12, 'north'); r.window(2, 13, 5, 13, front='north'); r.runner(cells((7, 1, 7, 11), (7, 11, 11, 11), (11, 11, 11, 12)))
r.put(13, 1, 6, h('counter_{wood}', facing='west')); r.put(13, 1, 7, h('counter_{wood}', facing='west')); r.put(13, 1, 8, h('counter_{wood}', facing='west')); r.put(13, 2, 7, h('tea_set', facing='west', full='true')); r.put(13, 2, 6, h('bell'))
r.dresser(1, 6, 'east'); r.dresser(1, 7, 'east', 'minecraft:cake'); r.plant(13, 2); r.plant(1, 1); r.nightstand(13, 10, 'west', lamp=False); r.picture(1, 4, 'east', 6); r.picture(13, 4, 'west', 9)
r.chandelier(4, 6); r.chandelier(10, 6); r.sconce(4, 1, 'south'); r.sconce(10, 1, 'south'); r.sconce(8, 12, 'north'); r.sconce(1, 10, 'east')
r.trims()

r = near('reading_room', 12, 7, 12, 3, 8, part='plain,key', behind='hotel.behind.fire', weight=10, staff=['paperer', 'bellhop'])
for z in range(2, 10):
    if z not in (5, 6):
        r.fill(1, 1, z, 1, 4, z, 'minecraft:bookshelf')
for x in range(5, 11):
    r.fill(x, 1, 1, x, 3, 1, 'minecraft:bookshelf')
r.put(7, 2, 1, 'minecraft:chiseled_bookshelf[facing=south,slot_0_occupied=true,slot_1_occupied=true,slot_2_occupied=false,slot_3_occupied=true,slot_4_occupied=false,slot_5_occupied=true]')
r.put(1, 1, 5, h('dresser', facing='east')); r.put(1, 2, 5, h('table_lamp', facing='east', color='{shade}', lit='true')); r.chair(1, 6, 'east')
r.rug(4, 4, 8, 8); r.table(6, 6, h('table_lamp', facing='south', color='{shade}', lit='true')); r.chair(4, 6, 'east', plaid=True); r.chair(8, 6, 'west'); r.chair(6, 4, 'south')
r.put(10, 1, 4, 'minecraft:lectern[facing=west]'); r.window(11, 6, 11, 8, y1=4, front='west'); r.nightstand(10, 9, 'west', lamp=False); r.plant(10, 10); r.put(4, 1, 10, h('hearth', facing='north', lit='true'))
r.fill(3, 1, 10, 3, 3, 10, 'minecraft:bricks'); r.fill(5, 1, 10, 5, 3, 10, 'minecraft:bricks'); r.fill(4, 2, 10, 4, 3, 10, 'minecraft:bricks'); r.fill(3, 4, 10, 5, 4, 10, h('panel_{wood}'))
r.put(4, 1, 11, 'minecraft:bricks'); r.sconce(3, 1, 'south'); r.chandelier(6, 6); r.sconce(10, 3, 'west', y=4)
r.trims()

r = near('rain_corridor', 8, 6, 20, 5, 3, part='plain', behind='hotel.behind.wind', weight=11, staff=['cart', 'cart', 'bellhop'], air='corridor')
r.runner(cells((3, 1, 5, 18)))
for z in (2, 6, 10, 14):
    r.window(7, z, 7, z + 2, y0=1, y1=4, drape=False); r.put(6, 4, z, h('curtain', facing='west', color='{drape}', open='true')); r.put(6, 3, z, h('curtain', facing='west', color='{drape}', open='true'))
for z in (4, 12):
    r.bench(1, z, 1, z + 2, 'east'); r.picture(1, z + 1, 'east', z % 12)
r.table(1, 8, h('table_lamp', facing='east', color='{shade}', lit='true')); r.plant(1, 16); r.wardrobe(1, 2, 'east')
r.sconce(1, 7, 'east'); r.sconce(1, 11, 'east'); r.chandelier(4, 5); r.chandelier(4, 14); r.sconce(6, 18, 'west')
r.trims(); r.go((5, 1), (4, 4), (4, 16), (3, 18))

r = near('phone_room', 10, 6, 10, 5, 4, kind='phone', part='plain', behind='hotel.behind.phone', weight=9)
r.rug(3, 3, 6, 6); r.table(4, 4, h('phone', facing='south')); r.spot('phone', 4, 2, 4); r.chair(6, 4, 'west')
r.nightstand(1, 3, 'east'); r.dresser(1, 5, 'east'); r.dresser(8, 3, 'west', h('table_lamp', facing='west', color='{shade}', lit='true')); r.wardrobe(8, 6, 'west'); r.nightstand(1, 7, 'east', lamp=False)
r.case(8, 8, 'medium', 'north'); r.window(1, 9, 2, 9, front='north'); r.picture(1, 5, 'east', 2); r.picture(8, 4, 'west', 8); r.chandelier(5, 5); r.sconce(3, 1, 'south'); r.sconce(6, 8, 'north')
r.trims()

r = near('piano_room', 14, 7, 13, 4, 10, kind='piano', part='plain,key', behind='hotel.behind.music', weight=9, staff=['paperer'])
r.wide('piano', 7, 11, 'north'); r.spot('piano', 6, 1, 11); r.put(6, 1, 9, h('banquette', facing='north', color='{cloth}'))
r.rug(4, 4, 8, 8); r.chair(3, 4, 'south'); r.chair(9, 4, 'south'); r.bench(1, 5, 1, 8, 'east'); r.window(13, 3, 13, 5, front='west'); r.window(13, 8, 13, 10, front='west')
r.plant(1, 11); r.dresser(12, 6, 'west'); r.dresser(12, 7, 'west', h('table_lamp', facing='west', color='{shade}', lit='true')); r.nightstand(1, 2, 'east')
r.put(5, 3, 11, h('clock', facing='north')); r.picture(1, 6, 'east', 10); r.picture(3, 11, 'north', 4); r.chandelier(6, 6); r.sconce(8, 1, 'south', y=4); r.sconce(1, 9, 'east', y=4); r.sconce(8, 11, 'north', y=4)
r.trims()

r = near('wardrobe_corridor', 7, 6, 19, 3, 3, part='plain,key', behind='hotel.behind.steps', weight=10, staff=['cart', 'cart', 'bellhop'], air='corridor')
r.runner(cells((2, 1, 4, 17)))
for z in (2, 3, 7, 8, 12, 13):
    r.wardrobe(1, z, 'east')
for z in (4, 5, 10, 11, 15, 16):
    r.wardrobe(5, z, 'west')
for z in (5, 10, 15):
    r.sconce(1, z, 'east')
for z in (2, 7, 13):
    r.sconce(5, z, 'west')
r.put(1, 1, 5, h('umbrella_stand', facing='east')); r.tall('coat_rack', 5, 8, 'west'); r.chandelier(3, 9)
r.trims(); r.go((3, 1), (3, 17))

# stairs up: to a gallery and on
r = R('stairs_up', 11, 12, 14, part='plain', behind='hotel.behind.clock', weight=9, staff=['bellhop'], air='stairs')
r.shell(); r.way_in(3); r.way_out(7, 7)
r.fill(1, 1, 1, 9, 10, 1, None)
for i in range(6):                                                               # up along the right wall
    for x in (6, 7, 8, 9):
        r.fill(x, 1, 3 + i, x, i, 3 + i, PANEL) if i else None
        r.put(x, i + 1, 3 + i, '{stairs}[facing=south]')
r.fill(1, 6, 9, 9, 6, 12, FLOOR); r.fill(1, 1, 9, 9, 5, 9, PANEL)
r.fill(1, 1, 10, 9, 5, 12, None); r.fill(1, 1, 10, 9, 5, 12, PANEL)
for x in range(1, 6):
    r.put(x, 7, 9, '{fence}')
r.rug(6, 9, 8, 12, y=7); r.chair(2, 11, 'east', y=7); r.put(1, 7, 12, h('table')); r.put(1, 8, 12, h('table_lamp', facing='north', color='{shade}', lit='true'))
r.runner(cells((3, 1, 3, 2), (3, 2, 7, 2))); r.dresser(1, 6, 'east'); r.put(1, 2, 6, h('table_lamp', facing='east', color='{shade}', lit='true')); r.chair(2, 7, 'north'); r.wardrobe(4, 8, 'north'); r.plant(1, 8)
r.window(0, 4, 0, 6, y0=3, y1=6, front='east', drape=False); r.put(5, 10, 6, h('chandelier', lit='true')); r.sconce(9, 1, 'south', y=4); r.sconce(9, 8, 'west', y=9); r.sconce(1, 11, 'east', y=9); r.sconce(1, 2, 'east', y=3)
r.picture(3, 12, 'north', 7, y=9); r.picture(4, 12, 'north', 1, y=9); r.picture(9, 5, 'west', 11, y=6)
r.trims(top=10, skirt=False)

# ================================================================================================ warm rooms
r = near('tea_room', 12, 6, 12, 5, 6, kind='cozy', mood='cozy', part='cozy', behind='hotel.behind.fire', weight=10)
r.rug(3, 3, 8, 8); r.table(5, 5, h('tea_set', facing='south', full='true')); r.spot('tea', 5, 2, 5); r.chair(4, 5, 'east', plaid=True); r.chair(7, 5, 'west', plaid=True); r.table(6, 5, h('table_lamp', facing='south', color='{shade}', lit='true'))
r.bench(1, 8, 1, 10, 'east'); r.table(2, 9, h('tea_set', facing='east', full='true')); r.spot('tea', 2, 2, 9)
r.fill(9, 1, 4, 10, 4, 4, 'minecraft:bricks'); r.fill(9, 1, 6, 10, 4, 6, 'minecraft:bricks'); r.fill(9, 2, 5, 10, 4, 5, 'minecraft:bricks'); r.put(10, 1, 5, 'minecraft:bricks'); r.put(9, 1, 5, h('hearth', facing='west', lit='true'))
r.put(8, 3, 4, h('mantel', facing='west')); r.put(8, 3, 5, h('mantel', facing='west')); r.put(8, 3, 6, h('mantel', facing='west')); r.put(8, 4, 4, 'minecraft:candle[candles=3,lit=true]'); r.put(8, 4, 6, 'minecraft:potted_fern')
r.dresser(10, 8, 'west', h('radio', facing='west')); r.dresser(1, 3, 'east', 'minecraft:cake'); r.dresser(1, 4, 'east', h('table_lamp', facing='east', color='{shade}', lit='true')); r.window(3, 11, 4, 11, front='north'); r.window(8, 11, 9, 11, front='north')
r.plant(10, 10); r.plant(1, 1); r.tall('coat_rack', 9, 1, 'south'); r.picture(1, 6, 'east', 6); r.picture(1, 9, 'east', 2); r.sconce(3, 1, 'south'); r.sconce(8, 1, 'south'); r.chandelier(6, 8)
r.spot('cat', 7, 1, 7, 'north', '0.0625'); r.trims()

r = near('fireside', 15, 7, 13, 4, 11, kind='cozy', mood='cozy', part='cozy', behind='hotel.behind.fire', weight=10)
r.fill(6, 1, 11, 6, 5, 11, 'minecraft:bricks'); r.fill(8, 1, 11, 8, 5, 11, 'minecraft:bricks'); r.fill(7, 2, 11, 7, 5, 11, 'minecraft:bricks'); r.put(7, 1, 11, h('hearth', facing='north', lit='true')); r.put(7, 1, 12, 'minecraft:bricks')
for x in (6, 7, 8):
    r.put(x, 3, 10, h('mantel', facing='north'))
r.put(7, 4, 10, h('clock', facing='north')); r.put(6, 4, 10, 'minecraft:candle[candles=2,lit=true]'); r.put(8, 4, 10, 'minecraft:candle[candles=3,lit=true]')
r.rug(4, 5, 10, 9); r.chair(5, 8, 'south', plaid=True); r.chair(9, 8, 'south', plaid=True); r.table(7, 7, h('tea_set', facing='south', full='true')); r.spot('tea', 7, 2, 7); r.bench(6, 5, 8, 5, 'south')
for z in (3, 4, 5, 6):
    r.fill(1, 1, z, 1, 4, z, 'minecraft:bookshelf')
r.nightstand(1, 8, 'east'); r.wardrobe(1, 10, 'east'); r.dresser(13, 4, 'west', h('table_lamp', facing='west', color='{shade}', lit='true')); r.dresser(13, 5, 'west', 'minecraft:cake'); r.window(14, 7, 14, 9, front='west'); r.put(13, 1, 8, h('radiator', facing='west')) if r.free(13, 1, 8) else None
r.plant(1, 1); r.picture(13, 3, 'west', 0); r.picture(4, 11, 'north', 5); r.picture(10, 11, 'north', 9); r.chandelier(7, 3); r.sconce(8, 1, 'south', y=4); r.sconce(12, 1, 'south', y=4); r.sconce(3, 11, 'north', y=4)
r.spot('cat', 7, 1, 9, 'south', '0.0625'); r.trims()

r = near('nook', 10, 6, 11, 2, 6, kind='cozy', mood='cozy', part='cozy', behind='hotel.behind.clock', weight=8, sky='moon')
r.fill(8, 1, 3, 8, 4, 3, 'minecraft:bookshelf'); r.fill(8, 1, 7, 8, 4, 7, 'minecraft:bookshelf'); r.bench(8, 4, 8, 6, 'west', colour='{cloth}'); r.window(9, 4, 9, 6, y0=2, y1=4, front='west')
for z in (4, 5, 6):
    pass
r.fill(8, 1, 1, 8, 4, 2, 'minecraft:bookshelf'); r.rug(3, 3, 6, 7); r.chair(4, 5, 'east', plaid=True); r.table(5, 3, h('tea_set', facing='south', full='true')); r.spot('tea', 5, 2, 3); r.chair(4, 3, 'east', plaid=True)
r.nightstand(1, 5, 'east'); r.dresser(1, 7, 'east', h('radio', facing='east')); r.fill(1, 1, 8, 1, 4, 9, 'minecraft:bookshelf'); r.fill(2, 1, 9, 3, 4, 9, 'minecraft:bookshelf'); r.plant(8, 9)
r.put(6, 3, 1, h('clock', facing='south')); r.picture(1, 6, 'east', 3); r.sconce(4, 1, 'south'); r.sconce(1, 3, 'east'); r.sconce(5, 9, 'north'); r.chandelier(5, 6); r.spot('cat', 8, 1, 5, 'west', '0.44'); r.trims()

# ================================================================================================ first meetings
r = near('lesson_bellhop', 12, 6, 13, 6, 6, kind='lesson_bellhop', part='lesson_bellhop', behind='hotel.behind.steps', numbers=(1, 100), staff=None)
r.args.pop('staff'); r.runner(cells((6, 1, 6, 11), (5, 1, 5, 11))); r.put(1, 1, 4, h('counter_{wood}', facing='east')); r.put(1, 1, 5, h('counter_{wood}', facing='east')); r.put(1, 1, 6, h('counter_{wood}', facing='east')); r.put(1, 2, 5, h('bell'))
r.put(1, 2, 4, h('table_lamp', facing='east', color='{shade}', lit='true')); r.case(10, 3, 'large', 'west'); r.case(10, 4, 'medium', 'west'); r.case(9, 3, 'small', 'south'); r.case(10, 8, 'large', 'north'); r.case(10, 9, 'medium', 'west'); r.dresser(1, 8, 'east'); r.nightstand(1, 9, 'east')
r.wardrobe(10, 6, 'west'); r.bench(2, 11, 4, 11, 'north'); r.window(2, 12, 4, 12, front='north'); r.tall('coat_rack', 1, 2, 'east'); r.plant(10, 11); r.put(10, 1, 1, h('umbrella_stand', facing='west')); r.chandelier(6, 4); r.chandelier(6, 9); r.sconce(3, 1, 'south'); r.sconce(9, 1, 'south'); r.sconce(8, 11, 'north')
r.picture(1, 9, 'east', 7); r.picture(10, 3, 'west', 0); r.trims()

r = near('lesson_cart', 9, 6, 23, 4, 4, kind='lesson_cart', part='lesson_cart', behind='hotel.behind.steps', numbers=(1, 100), air='corridor')
r.fill(1, 1, 1, 2, 4, 21, PAPER); r.fill(6, 1, 1, 7, 4, 21, PAPER); r.fill(1, 1, 1, 2, 1, 21, PANEL); r.fill(6, 1, 1, 7, 1, 21, PANEL)
for z, side in ((5, 0), (8, 1), (11, 0), (14, 1), (17, 0)):
    x0, x1 = (1, 2) if side == 0 else (6, 7)
    r.fill(x0, 1, z, x1, 4, z + 1, None)
    r.sconce(1 if side == 0 else 7, z, 'east' if side == 0 else 'west')
r.runner(cells((3, 1, 5, 21)))
for z in (2, 7, 12, 17):
    r.chandelier(4, z)
r.picture(3, 3, 'east', 4); r.picture(5, 11, 'west', 9); r.trims(skirt=False); r.go((4, 1), (4, 21))

r = near('lesson_paperer', 13, 6, 15, 6, 6, kind='lesson_paperer', part='lesson_paperer', behind='hotel.behind.steps', numbers=(1, 100))
r.runner(cells((5, 1, 7, 13)))
r.bench(3, 6, 3, 8, 'west'); r.bench(9, 6, 9, 8, 'east'); r.chandelier(6, 3); r.chandelier(6, 7); r.chandelier(6, 11)
r.trims()

# ================================================================================================ rooms with one untruth
r = R('long_corridor', 7, 6, 46, kind='long', mood='uneasy', part='odd', behind='hotel.behind.wind', weight=10, period=4, air='corridor')
r.shell(); r.way_in(3); r.way_out(3); r.runner(cells((2, 1, 4, 44)))
for z in range(3, 45, 4):                                                        # every four steps the same
    r.chandelier(3, z); r.sconce(1, z + 1, 'east') if z < 44 else None; r.sconce(5, z + 1, 'west') if z < 44 else None
    if z + 2 < 44:
        r.shut(0, z, 'west', '='); r.shut(6, z, 'east', '=')
r.spot('gate', 3, 1, 14); r.spot('gate_end', 3, 1, 38); r.trims()

r = R('stairs_down', 9, 27, 10, kind='stairs', mood='uneasy', part='odd', behind='hotel.behind.clock', weight=10, rise=8, air='stairs')
r.shell(); r.fill(1, 1, 1, 7, 25, 8, None)
TOP = 13                                                                         # the floor of the landing one comes in by
def step(x, y, z, spec):
    if 0 < y < 26:
        r.put(x, y, z, spec)
for y in (TOP + 16, TOP + 8, TOP, TOP - 8):                                      # two flights to a turn, eight steps down; the same turn over and over
    for x in range(1, 8):
        for z in (1, 2):                                                         # the landing by the near wall
            step(x, y, z, FLOOR)
        for z in (7, 8):                                                         # the landing by the far wall
            step(x, y - 4, z, FLOOR)
    for i in range(4):
        for x in (1, 2, 3):                                                      # down along the left wall, away from the near one
            step(x, y - i, 3 + i, '{stairs}[facing=north]'); step(x, y - i - 1, 3 + i, PANEL)
        for x in (5, 6, 7):                                                      # and back along the right one
            step(x, y - 4 - i, 6 - i, '{stairs}[facing=south]'); step(x, y - 5 - i, 6 - i, PANEL)
for y in range(1, 26):                                                           # the wall between the flights
    for z in range(3, 7):
        r.put(4, y, z, PANEL if y % 4 == 1 else PAPER)
r.way_in(4, TOP + 1); r.way_out(4, TOP - 11); r.spot('turn', 4, TOP - 3, 7)
for y in (TOP + 8, TOP, TOP - 8):
    if y > 0:
        r.sconce(2, 1, 'south', y=y + 3); r.sconce(6, 1, 'south', y=y + 3)
    if y - 4 > 0 and y - 1 < 26:
        r.sconce(2, 8, 'north', y=y - 1); r.sconce(6, 8, 'north', y=y - 1)
        r.picture(4, 8, 'north', 7, y=y - 1)                                     # a man on a stair, with his back to where he goes
        r.put(1, y - 3, 8, h('umbrella_stand', facing='north'))
r.put(1, TOP + 1, 1, h('plant', facing='south', half='lower')); r.put(1, TOP + 2, 1, h('plant', facing='south', half='upper'))

r = R('falling', 13, 28, 14, kind='falling', mood='uneasy', part='odd', behind='hotel.behind.wind', weight=10, period=9, air='stairs')
for k in range(3):                                                               # the same room three times over
    y = k * 9
    r.shell(y0=y, y1=y + 9 if k < 2 else 27)
    r.fill(5, y, 5, 7, y, 7, None)
r.fill(5, 27, 5, 7, 27, 7, CEIL); r.fill(5, 0, 5, 7, 0, 7, None)
for k in range(3):
    y = k * 9
    r.put(6, y + 5, 8, h('chandelier', lit='true')); r.fill(6, y + 6, 8, 6, y + 8, 8, 'minecraft:chain[axis=y]')
    r.fill(4, y + 4, 10, 8, y + 4, 12, FLOOR)
    for x in (4, 8):
        r.fill(x, y + 1, 10, x, y + 3, 10, h('column', axis='y'))
    r.put(4, y + 5, 10, '{fence}'); r.put(8, y + 5, 10, '{fence}'); r.sconce(4, 12, 'north', y=y + 7); r.sconce(8, 12, 'north', y=y + 7)
    r.put(1, y + 1, 3, h('nightstand', facing='east')); r.put(1, y + 2, 3, h('table_lamp', facing='east', color='{shade}', lit='true')); r.put(1, y + 1, 5, h('armchair', facing='east', color='{cloth}', plaid='false'))
    r.tall('wardrobe', 11, 4, 'west', y + 1); r.put(11, y + 1, 7, h('dresser', facing='west')); r.put(11, y + 2, 7, h('table_lamp', facing='west', color='{shade}', lit='true')); r.sconce(1, 8, 'east', y=y + 3); r.sconce(11, 9, 'west', y=y + 3)
    r.sconce(4, 1, 'south', y=y + 3); r.sconce(8, 1, 'south', y=y + 3); r.picture(1, 5, 'east', 5, y=y + 3); r.picture(11, 7, 'west', 1, y=y + 4)
    for x in range(5, 8):
        for z in (4, 8):
            r.runner([(x, z)], y=y + 1)
    for z in range(4, 9):
        r.runner([(4, z), (8, z)], y=y + 1)
r.way_in(6, 10); r.way_out(6, 14); r.spot('pit', 6, 9, 6); r.spot('chandelier', 6, 14, 8)
r.runner([(6, 1), (6, 2), (6, 3)], y=10)


r = near('two_doors', 13, 6, 15, 6, 4, kind='two_doors', mood='uneasy', part='odd', behind='hotel.behind.music', weight=10, flip='random')
r.fill(1, 1, 10, 11, 4, 13, PAPER); r.fill(1, 1, 10, 11, 1, 13, PANEL)
for x in (4, 8):                                                                 # two passages just alike behind two doors just alike
    r.fill(x, 1, 10, x, 2, 13, None); r.fill(x - 1, 1, 11, x - 1, 3, 13, h('velvet')); r.fill(x + 1, 1, 11, x + 1, 3, 13, h('velvet')); r.fill(x, 3, 11, x, 3, 13, h('velvet'))
r.spot('exit_door', 4, 1, 10); r.spot('door2', 8, 1, 10); r.spot('curtain_back', 8, 1, 13); r.curtain(8, 13)
r.put(4, 1, 14, h('portiere', facing='north', half='lower', color='red')); r.put(4, 2, 14, h('portiere', facing='north', half='upper', color='red'))
r.runner(cells((6, 1, 6, 6), (4, 6, 8, 6), (4, 7, 4, 9), (8, 7, 8, 9))); r.put(6, 1, 9, h('table')); r.put(6, 2, 9, h('table_lamp', facing='north', color='{shade}', lit='true')); r.put(6, 4, 9, h('clock', facing='north'))
r.sconce(2, 9, 'north'); r.sconce(10, 9, 'north'); r.chandelier(6, 4); r.bench(1, 3, 1, 5, 'east'); r.bench(11, 3, 11, 5, 'west'); r.plant(1, 9); r.plant(11, 9); r.picture(1, 4, 'east', 8); r.picture(11, 4, 'west', 8); r.sconce(3, 1, 'south'); r.sconce(9, 1, 'south')
r.spot('cat', 6, 1, 7, 'north'); r.trims()

r = R('behind_you', 15, 6, 13, kind='behind', mood='uneasy', part='odd', behind='', weight=10, air='still')
r.shell(x0=1, x1=13); r.way_in(4); r.way_out(7)
r.spot('wall', 1, 1, 6, 'west'); r.spot('wall', 13, 1, 6, 'east')
for x, f in ((0, 'east'), (14, 'west')):
    r.put(x, 1, 6, h('portiere', facing=f, half='lower', color='red')); r.put(x, 2, 6, h('portiere', facing=f, half='upper', color='red'))
r.rug(5, 4, 9, 8); r.table(7, 6, h('table_lamp', facing='south', color='{shade}', lit='true'))
for x, z, f in ((5, 6, 'east'), (9, 6, 'west'), (7, 4, 'south'), (7, 8, 'north')):
    r.chair(x, z, f); r.spot('chair', x, 1, z, f)
r.dresser(12, 2, 'west'); r.wardrobe(2, 10, 'east'); r.plant(12, 11); r.nightstand(2, 2, 'east'); r.picture(10, 11, 'north', 5); r.picture(4, 11, 'north', 1); r.picture(2, 8, 'east', 9); r.picture(12, 8, 'west', 2)
r.sconce(9, 1, 'south'); r.sconce(2, 4, 'east'); r.sconce(12, 4, 'west'); r.sconce(11, 11, 'north'); r.chandelier(7, 6); r.trims()

r = near('dollhouse', 13, 7, 13, 3, 9, kind='dollhouse', mood='uneasy', part='odd', behind='hotel.behind.clock', weight=10, mirror=True)
r.fill(3, 6, 3, 9, 6, 9, 'minecraft:glass'); r.fill(6, 6, 3, 6, 6, 9, '{ceiling}'); r.fill(3, 6, 6, 9, 6, 6, '{ceiling}')
r.rug(4, 4, 8, 8); r.table(6, 6, h('dollhouse', facing='north')); r.spot('model', 6, 2, 6)
r.bed(10, 3, 'east'); r.nightstand(11, 4, 'west'); r.wardrobe(1, 6, 'east'); r.dresser(1, 8, 'east', h('table_lamp', facing='east', color='{shade}', lit='true')); r.chair(2, 10, 'north'); r.plant(1, 11); r.window(12, 7, 12, 8, front='west'); r.nightstand(11, 10, 'west')
r.picture(1, 4, 'east', 0); r.picture(6, 11, 'north', 7); r.sconce(6, 1, 'south', y=4); r.sconce(1, 3, 'east', y=4); r.sconce(3, 11, 'north', y=4); r.sconce(11, 5, 'west', y=4); r.trims(corn=False)

r = near('asleep', 12, 6, 15, 3, 9, kind='asleep', mood='scary', part='dread', behind='hotel.behind.snore', weight=10, sky='rising', air='still')
r.bed(5, 8, 'west'); r.spot('sleeper', 4, 1, 8, 'west'); r.nightstand(4, 7, 'east'); r.nightstand(4, 9, 'east', lamp=False)
r.fill(1, 1, 7, 3, 4, 9, PAPER); r.fill(1, 1, 7, 3, 1, 9, PANEL)
r.rug(6, 6, 8, 10); r.runner(cells((3, 1, 3, 3), (3, 3, 9, 3), (9, 3, 9, 5), (9, 11, 9, 13)))
r.wardrobe(10, 6, 'west'); r.dresser(10, 9, 'west'); r.put(10, 2, 9, h('table_lamp', facing='west', color='{shade}', lit='false')); r.put(10, 3, 8, h('mirror', facing='west')); r.chair(1, 5, 'east', plaid=True)
r.window(4, 14, 6, 14, front='north'); r.put(5, 1, 13, h('radiator', facing='north')); r.case(2, 12, 'large', 'east'); r.case(1, 11, 'medium', 'east'); r.plant(1, 13); r.put(6, 3, 1, h('clock', facing='south'))
r.sconce(10, 3, 'west'); r.sconce(1, 3, 'east'); r.picture(10, 11, 'west', 11); r.trims()

r = near('party', 19, 9, 28, 9, 9, kind='party', mood='scary', part='dread', behind='hotel.behind.music', weight=10, air='party')
r.fill(1, 0, 6, 17, 0, 21, '{ballroom}'); r.spot('floor_from', 9, 1, 6); r.spot('floor_to', 9, 1, 21)
r.spot('dance', 9, 1, 10, 'south', '6.0,3.0,3'); r.spot('dance', 9, 1, 17, 'south', '6.0,3.0,3'); r.spot('dance', 9, 1, 13, 'south', '2.6,1.6,1')
for z in (4, 10, 16, 22):
    for x in (2, 16):
        r.fill(x, 1, z, x, 7, z, h('column', axis='y'))
for z in (7, 13, 19):
    r.window(18, z, 18, z + 1, y0=2, y1=6, front='west')
r.runner(cells((8, 1, 10, 5), (8, 22, 10, 26))); r.table(5, 25, 'dreamrift:music_box'); r.spot('music', 5, 2, 25); r.table(6, 25, h('table_lamp', facing='north', color='{shade}', lit='true')); r.table(12, 25, h('tea_set', facing='north', full='true')); r.table(13, 25, 'minecraft:cake')
r.bench(1, 6, 1, 9, 'east'); r.bench(1, 11, 1, 15, 'east'); r.bench(1, 17, 1, 20, 'east'); r.bench(4, 1, 6, 1, 'south'); r.bench(12, 1, 14, 1, 'south'); r.plant(1, 1); r.plant(17, 1); r.plant(1, 26); r.plant(17, 26)
for z in (7, 13, 19):
    r.sconce(1, z, 'east', y=4)
for x, z in ((5, 9), (13, 9), (5, 18), (13, 18), (9, 13)):
    r.chandelier(x, z)
r.sconce(6, 26, 'north', y=4); r.sconce(12, 26, 'north', y=4); r.sconce(5, 1, 'south', y=4); r.sconce(13, 1, 'south', y=4); r.trims()

r = near('wrong_lift', 10, 6, 15, 3, 4, kind='wrong_lift', mood='uneasy', part='odd', behind='hotel.behind.lift', weight=10)
r.fill(1, 1, 8, 8, 4, 13, PANEL)
r.fill(3, 1, 9, 6, 4, 11, None); r.fill(4, 1, 8, 5, 3, 8, None); r.fill(4, 1, 12, 5, 3, 13, None); r.fill(3, 0, 9, 6, 0, 11, '{liftfloor}'); r.fill(4, 3, 8, 5, 3, 8, PANEL); r.fill(4, 3, 12, 5, 3, 13, PANEL); r.put(5, 1, 13, PANEL); r.put(5, 2, 13, PANEL)
for z, spot in ((8, 'lift_front'), (12, 'lift_back')):
    for x, p in ((5, 'left'), (4, 'right')):
        for y, half in ((1, 'lower'), (2, 'upper')):
            r.put(x, y, z, h('lift_door', facing='north', half=half, part=p, open=str(spot == 'lift_front').lower())); r.spot(spot, x, y, z)
r.put(6, 2, 10, h('lift_panel', facing='west')); r.put(4, 4, 10, h('chandelier', lit='true')); r.put(3, 2, 10, h('mirror', facing='east'))
r.runner(cells((3, 1, 5, 7))); r.put(4, 4, 7, h('lift_dial', facing='north')); r.plant(1, 6); r.bench(8, 2, 8, 4, 'west'); r.case(7, 6, 'large', 'west'); r.case(8, 7, 'medium', 'north'); r.put(1, 1, 3, h('umbrella_stand', facing='east')); r.picture(8, 3, 'west', 4); r.picture(1, 4, 'east', 6)
r.sconce(2, 7, 'north'); r.sconce(7, 7, 'north'); r.chandelier(4, 3); r.sconce(6, 1, 'south'); r.trims(z1=7)

r = R('void_corridor', 31, 42, 26, kind='void', mood='uneasy', part='odd', behind='hotel.behind.wind', weight=10, decor='void', air='void')
# at either end the outside of the house goes up and down and to both sides farther than one sees: storeys of paper, and doors in it at heights where nobody can stand
for wz, near_, look, hung in ((0, 1, 'north', ((7, 5, '404'), (22, 10, '31'), (4, 21, '52'), (24, 23, '1001'), (10, 28, '88'), (19, 34, '7'))),
                              (25, 24, 'south', ((9, 9, '99'), (25, 4, '205'), (6, 23, '1313'), (22, 21, '66'), (11, 33, '3'), (26, 29, '118')))):
    r.fill(0, 0, wz, 30, 41, wz, PAPER)
    for y in range(4, 41, 6):
        r.fill(0, y - 1, wz, 30, y - 1, wz, PANEL)
        r.fill(0, y - 2, near_, 30, y - 2, near_, h('cornice_{wood}', facing=OPP[look]))
    for x, y, n in hung:
        r.spot('shut', x, y, wz, look, n); r.sconce(x + (1 if x < 15 else -1), near_, OPP[look], y=y + 1)
for z0, z1, wz in ((0, 3, 0), (22, 25, 25)):
    r.fill(13, 15, z0, 17, 15, z1, FLOOR); r.fill(14, 14, z0 + (1 if z0 == 0 else 0), 16, 14, z1 - (0 if z0 == 0 else 1), PANEL)
    r.fill(13, 16, wz, 17, 16, wz, PANEL); r.fill(13, 17, wz, 17, 19, wz, PAPER)
r.way_in(15, 16); r.way_out(15, 16); r.spot('void_from', 15, 15, 4); r.spot('void_to', 15, 15, 21)
r.runner([(15, 1), (15, 2), (15, 3), (15, 22), (15, 23), (15, 24)], y=16); r.sconce(14, 1, 'south', y=18); r.sconce(16, 1, 'south', y=18); r.sconce(14, 24, 'north', y=18); r.sconce(16, 24, 'north', y=18)
r.put(13, 16, 3, h('plant', facing='south', half='lower')); r.put(13, 17, 3, h('plant', facing='south', half='upper')); r.put(17, 16, 22, h('umbrella_stand', facing='north'))
for x, y, z, f, n in ((11, 18, 6, 'south', '88'), (19, 12, 8, 'south', '17'), (12, 11, 12, 'south', '41'), (19, 19, 13, 'south', '200'), (11, 15, 16, 'south', '7'), (18, 21, 18, 'south', '1313'), (19, 16, 19, 'south', '66'), (13, 20, 21, 'south', '9'), (13, 9, 5, 'south', '3')):
    r.spot('shut', x, y, z, f, n)

r = near('twelve', 15, 6, 21, 3, 3, kind='twelve', part='twelve', behind='hotel.behind.clock', numbers=(12, 12), weight=10, sky='stars', air='still')
r.fill(6, 1, 1, 13, 4, 19, PAPER); r.fill(6, 1, 1, 13, 1, 19, PANEL); r.runner(cells((2, 1, 4, 19)))
r.fill(7, 1, 6, 12, 4, 13, None); r.spot('thirteen', 6, 1, 10, 'east')              # a room that is not there, beside the corridor
for x, z in ((12, 7), (12, 10), (12, 12)):
    r.put(x, 1, z, h('table')); r.spot('curio', x, 2, z, 'west')
r.rug(8, 8, 10, 11, colour='purple'); r.put(9, 4, 9, h('chandelier', lit='true')); r.put(9, 3, 13, h('clock', facing='north')); r.chair(7, 7, 'south', colour='purple'); r.wardrobe(7, 12, 'east'); r.sconce(8, 6, 'south'); r.sconce(11, 13, 'north'); r.picture(12, 9, 'west', 11)
r.picture(10, 6, 'south', 10); r.put(12, 1, 8, h('nightstand', facing='west')); r.put(12, 2, 8, h('table_lamp', facing='west', color='purple', lit='true'))
for z in (3, 8, 13, 18):
    r.chandelier(3, z)
for z in (5, 15):
    r.sconce(1, z, 'east'); r.sconce(5, z, 'west')
r.shut(0, 8, 'west', '11'); r.shut(0, 13, 'west', '12'); r.shut(6, 3, 'east', '10'); r.bench(1, 10, 1, 11, 'east'); r.put(5, 1, 17, h('umbrella_stand', facing='west')); r.plant(1, 17); r.picture(1, 3, 'east', 2)
r.trims(x1=5); r.trims(x0=7, x1=12, z0=6, z1=13)

# ================================================================================================ the places apart
def velvet(r, x, z0, y=1):
    """Three steps between two walls of velvet, with a curtain in the middle: the way between one place and another."""
    r.fill(x - 1, y, z0, x + 1, y + 3, z0 + 2, h('velvet')); r.fill(x, y, z0, x, y + 2, z0 + 2, None); r.fill(x - 1, y - 1, z0, x + 1, y - 1, z0 + 2, '{floor}')
    r.curtain(x, z0 + 1, y)
    r.runner([(x, z0), (x, z0 + 2)], y=y, colour='red')

r = R('passage_in', 5, 6, 5, kind='passage', numbers=None)
r.fill(0, 0, 0, 4, 5, 4, h('velvet')); velvet(r, 2, 1); r.fill(2, 1, 4, 2, 2, 4, None); r.put(2, 4, 3, h('velvet')); r.spot('in', 2, 1, 0); r.spot('out', 2, 1, 4); r.spot('curtain_in', 2, 1, 2)
r = R('passage_out', 5, 6, 5, kind='passage', numbers=None)
r.fill(0, 0, 0, 4, 5, 4, h('velvet')); velvet(r, 2, 1); r.fill(2, 1, 0, 2, 2, 0, None); r.spot('in', 2, 1, 0); r.spot('out', 2, 1, 4); r.spot('curtain_out', 2, 1, 2)

# the little place behind a door one has come by, for as long as somebody stands there with a supper: the door hangs where a next step along z would be, in the middle
r = R('service', 5, 5, 4, kind='passage', numbers=None)
r.fill(0, 0, 0, 4, 0, 3, '{floor}'); r.fill(0, 1, 0, 4, 3, 3, PAPER); r.fill(0, 1, 0, 4, 1, 3, PANEL); r.fill(0, 4, 0, 4, 4, 3, '{ceiling}'); r.fill(1, 1, 1, 3, 3, 3, None)
r.fill(2, 1, 0, 2, 2, 0, None); r.curtain(2, 0); r.sconce(1, 1, 'east', y=2); r.sconce(3, 1, 'west', y=2); r.runner([(2, z) for z in range(4)], colour='red'); r.spot('in', 2, 1, 0)

r = R('lobby', 27, 11, 38, kind='lobby', numbers=None, decor='lobby')
r.shell(); r.fill(1, 1, 33, 25, 9, 36, None); r.fill(1, 1, 32, 25, 9, 36, PAPER); r.fill(1, 1, 32, 25, 1, 36, PANEL); r.fill(1, 1, 24, 9, 9, 31, PAPER); r.fill(1, 1, 24, 9, 1, 31, PANEL); r.fill(17, 1, 24, 25, 9, 31, PAPER); r.fill(17, 1, 24, 25, 1, 31, PANEL)
r.fill(10, 1, 24, 16, 5, 31, None); r.fill(10, 6, 24, 16, 9, 31, PAPER); r.fill(10, 6, 24, 16, 6, 31, '{ceiling}')          # the passage to the first door
# the first door, and the curtain behind it
r.spot('exit_door', 13, 1, 32); r.fill(13, 1, 32, 13, 2, 32, None); velvet(r, 13, 33); r.spot('curtain_out', 13, 1, 34); r.spot('out', 13, 1, 37); r.spot('in', 13, 1, 0)
r.spot('front', 13, 1, 0, 'north'); r.spot('arrive', 13, 1, 5, 'south')
# a gallery round three sides, with doors one does not get to
r.fill(1, 5, 1, 3, 5, 23, '{floor}'); r.fill(23, 5, 1, 25, 5, 23, '{floor}'); r.fill(1, 5, 1, 25, 5, 3, '{floor}')
for z in range(3, 24):
    r.put(3, 6, z, '{fence}'); r.put(23, 6, z, '{fence}')
for x in range(4, 23):
    r.put(x, 6, 3, '{fence}')
for z in (6, 11, 16, 21):
    r.shut(0, z, 'west', str(200 + z), y=6); r.shut(26, z, 'east', str(300 + z), y=6)
for z in (4, 9, 14, 19):
    r.sconce(1, z, 'east', y=8); r.sconce(25, z, 'west', y=8)
for z in (7, 15, 23):                                                            # pillars that carry it
    for x in (4, 22):
        r.fill(x, 1, z, x, 4, z, h('column', axis='y')); r.put(x, 5, z, '{floor}')
r.fill(4, 5, 7, 4, 5, 7, '{floor}')
# red carpet from the front door to the first number
r.runner(cells((12, 1, 14, 31)), colour='red')
# to the left: the fire and what stands round it
r.fill(1, 1, 9, 1, 4, 13, 'minecraft:bricks'); r.put(1, 1, 11, h('hearth', facing='east', lit='true')); r.put(0, 1, 11, 'minecraft:bricks'); r.put(1, 1, 10, 'minecraft:bricks')
for z in (10, 11, 12):
    r.put(2, 3, z, h('mantel', facing='east'))
r.put(2, 4, 10, h('table_lamp', facing='east', color='{shade}', lit='true')); r.put(2, 4, 12, 'minecraft:candle[candles=3,lit=true]')
r.rug(4, 9, 8, 13, colour='{runner}'); r.chair(6, 9, 'south', plaid=True); r.chair(6, 13, 'north', plaid=True); r.chair(8, 10, 'west'); r.chair(8, 12, 'west', plaid=True); r.table(6, 11, h('tea_set', facing='west', full='true')); r.spot('tea', 6, 2, 11)
for z in (4, 5, 17, 18):
    r.fill(1, 1, z, 1, 4, z, 'minecraft:bookshelf')
r.dresser(1, 6, 'east', h('radio', facing='east')); r.plant(1, 8); r.plant(1, 15); r.picture(1, 7, 'east', 0)
r.nightstand(1, 20, 'east'); r.put(1, 3, 20, h('mirror', facing='east')); r.wardrobe(1, 22, 'east')
# to the right: tall windows, the piano, and the box that plays
for z in (5, 9, 13, 17):
    r.window(26, z, 26, z + 1, y0=1, y1=4, front='west')
r.wide('piano', 25, 15, 'west'); r.put(23, 1, 15, h('banquette', facing='west', color='{cloth}')); r.spot('piano', 25, 1, 15); r.table(24, 12, 'dreamrift:music_box'); r.spot('music', 24, 2, 12)
r.rug(18, 6, 21, 10, colour='{runner}'); r.bench(18, 5, 21, 5, 'south'); r.bench(18, 11, 21, 11, 'north'); r.table(19, 8, h('table_lamp', facing='south', color='{shade}', lit='true')); r.table(20, 8, h('tea_set', facing='south', full='true')); r.spot('tea', 20, 2, 8)
r.plant(25, 3); r.plant(25, 7); r.plant(25, 21) ; r.put(25, 1, 19, h('radiator', facing='west')); r.chair(24, 21, 'north')
# the desk
for x in range(18, 24):
    r.put(x, 1, 19, h('counter_{wood}', facing='north'))
r.put(17, 1, 19, h('counter_{wood}', facing='north')); r.put(17, 1, 20, h('counter_{wood}', facing='west')); r.put(17, 1, 21, h('counter_{wood}', facing='west'))
r.spot('porter', 20, 1, 21, 'north'); r.put(20, 2, 19, h('bell')); r.put(18, 2, 19, h('table_lamp', facing='north', color='{shade}', lit='true')); r.put(22, 2, 19, h('guest_book', facing='north')); r.put(21, 2, 19, h('booklets', facing='north')); r.spot('cat', 23, 1, 19, 'north', '1.0')
for x in (19, 20, 21):
    r.put(x, 2, 23, h('key_rack', facing='north')); r.put(x, 3, 23, h('key_rack', facing='north'))
r.put(23, 1, 23, h('dresser', facing='north')); r.put(18, 1, 23, h('dresser', facing='north')); r.put(18, 2, 23, h('table_lamp', facing='north', color='{shade}', lit='true')); r.put(20, 4, 23, h('clock', facing='north'))
# the lift
r.fill(4, 1, 25, 7, 4, 27, None); r.fill(5, 1, 24, 6, 2, 24, None); r.fill(4, 0, 25, 7, 0, 27, '{liftfloor}')
for x, p in ((6, 'left'), (5, 'right')):
    for y, half in ((1, 'lower'), (2, 'upper')):
        r.put(x, y, 24, h('lift_door', facing='north', half=half, part=p, open='true'))
r.spot('liftman', 6, 1, 27, 'north'); r.spot('lift_out', 5, 1, 21, 'north'); r.put(7, 2, 26, h('lift_panel', facing='west')); r.put(5, 4, 26, h('chandelier', lit='true')); r.put(5, 4, 23, h('lift_dial', facing='north')); r.put(4, 2, 26, h('mirror', facing='east'))
r.sconce(8, 23, 'north'); r.case(8, 22, 'large', 'north'); r.case(8, 21, 'medium', 'west'); r.case(9, 22, 'small', 'north'); r.put(8, 2, 22, h('suitcase_small', facing='north'))
# by the front door
r.tall('coat_rack', 10, 1, 'south'); r.put(16, 1, 1, h('umbrella_stand', facing='south')); r.plant(9, 1); r.plant(17, 1); r.sconce(11, 1, 'south'); r.sconce(15, 1, 'south')
for x in (5, 7, 19, 21):
    r.window(x, 0, x, 0, y0=2, y1=4, front='south')
# light, and the passage
for x, z in ((13, 6), (13, 13), (13, 20), (9, 16), (18, 13)):
    r.put(x, 9, z, 'minecraft:chain[axis=y]'); r.put(x, 8, z, 'minecraft:chain[axis=y]'); r.put(x, 7, z, h('chandelier', lit='true'))
for x, z in ((2, 7), (2, 17), (24, 9), (24, 17)):
    r.put(x, 4, z, h('chandelier', lit='true'))
r.sconce(10, 26, 'east'); r.sconce(16, 26, 'west'); r.sconce(10, 30, 'east'); r.sconce(16, 30, 'west'); r.shut(9, 28, 'west', '101'); r.shut(17, 28, 'east', '102'); r.picture(11, 31, 'north', 5); r.picture(15, 31, 'north', 9); r.plant(10, 31); r.plant(16, 31); r.put(13, 5, 28, h('chandelier', lit='true'))
r.trims(top=9, z1=23, corn=True); r.trims(top=5, x0=10, x1=16, z0=24, z1=31); r.trims(top=4, skirt=False, x1=3, z0=1, z1=23); r.trims(top=4, skirt=False, x0=23, z1=23)

def landing(name, **kw):
    r = R(name, 17, 6, 26, kind='landing', numbers=None, **kw)
    r.shell(z0=4, z1=21); r.fill(6, 0, 0, 10, 5, 3, h('velvet')); velvet(r, 8, 1); r.fill(8, 1, 4, 8, 2, 4, None); r.spot('curtain_in', 8, 1, 2); r.spot('in', 8, 1, 4)
    r.fill(6, 0, 22, 10, 5, 25, h('velvet')); velvet(r, 8, 22); r.spot('exit_door', 8, 1, 21); r.fill(8, 1, 21, 8, 2, 21, None); r.spot('curtain_out', 8, 1, 23); r.spot('out', 8, 1, 25); r.spot('arrive', 8, 1, 7, 'south')
    r.runner(cells((7, 5, 9, 20)), colour='red')
    # the lift, to the left
    r.fill(1, 1, 10, 4, 4, 15, PANEL); r.fill(1, 1, 11, 3, 4, 14, None); r.fill(4, 1, 12, 4, 2, 13, None); r.fill(1, 0, 11, 3, 0, 14, '{liftfloor}')
    for z, p in ((12, 'left'), (13, 'right')):
        for y, half in ((1, 'lower'), (2, 'upper')):
            r.put(4, y, z, h('lift_door', facing='east', half=half, part=p, open='true'))
    r.spot('liftman', 1, 1, 12, 'east'); r.spot('lift_out', 6, 1, 12, 'east'); r.put(2, 2, 11, h('lift_panel', facing='south')); r.put(2, 4, 13, h('chandelier', lit='true')); r.put(5, 4, 12, h('lift_dial', facing='east')); r.put(1, 2, 13, h('mirror', facing='east'))
    # the desk, to the right
    for z in (11, 12, 13, 14):
        r.put(12, 1, z, h('counter_{wood}', facing='west'))
    r.put(12, 1, 15, h('counter_{wood}', facing='west')); r.put(13, 1, 15, h('counter_{wood}', facing='south'))
    r.spot('porter', 14, 1, 13, 'west'); r.put(12, 2, 13, h('bell')); r.put(12, 2, 11, h('table_lamp', facing='west', color='{shade}', lit='true')); r.put(12, 2, 14, h('booklets', facing='west')); r.put(15, 2, 12, h('key_rack', facing='west')); r.put(15, 2, 13, h('key_rack', facing='west')); r.put(15, 2, 14, h('key_rack', facing='west')); r.put(15, 4, 13, h('clock', facing='west')); r.put(15, 1, 11, h('dresser', facing='west'))
    return r

r = landing('landing_10', decor='landing')
r.tall('vending', 1, 17, 'east', lit='true'); r.bench(1, 19, 3, 19, 'north'); r.window(1, 21, 4, 21, front='north'); r.table(4, 19, h('table_lamp', facing='north', color='{shade}', lit='true')); r.spot('cat', 2, 1, 19, 'north', '0.44')
r.window(16, 6, 16, 8, front='west'); r.chair(14, 6, 'south', plaid=True); r.chair(14, 8, 'north', plaid=True); r.table(14, 7, h('tea_set', facing='west', full='true')); r.spot('tea', 14, 2, 7); r.rug(12, 6, 13, 8, colour='{runner}'); r.plant(15, 5); r.plant(1, 5); r.wardrobe(1, 7, 'east'); r.case(3, 8, 'large', 'south'); r.case(4, 8, 'small', 'south')
r.plant(15, 20); r.nightstand(15, 17, 'west'); r.bench(12, 20, 13, 20, 'north'); r.picture(15, 18, 'west', 3); r.picture(1, 9, 'east', 6); r.picture(12, 20, 'north', 0, y=3) if r.free(12, 3, 20) else None
for z in (7, 13, 18):
    r.chandelier(8, z)
r.sconce(6, 5, 'south'); r.sconce(10, 5, 'south'); r.sconce(6, 20, 'north'); r.sconce(10, 20, 'north'); r.trims(z0=5, z1=20)

r = landing('landing_20', decor='landing_20')
r.tall('vending', 1, 6, 'east', lit='true'); r.fill(1, 1, 17, 1, 4, 17, 'minecraft:bricks'); r.fill(1, 1, 19, 1, 4, 19, 'minecraft:bricks'); r.fill(1, 2, 18, 1, 4, 18, 'minecraft:bricks'); r.put(1, 1, 18, h('hearth', facing='east', lit='true')); r.put(0, 1, 18, 'minecraft:bricks')
for z in (17, 18, 19):
    r.put(2, 3, z, h('mantel', facing='east'))
r.put(2, 4, 17, 'minecraft:candle[candles=3,lit=true]'); r.put(2, 4, 19, h('table_lamp', facing='east', color='{shade}', lit='true'))
r.rug(3, 17, 5, 19, colour='{runner}'); r.chair(5, 17, 'west', plaid=True); r.chair(5, 19, 'west', plaid=True); r.table(5, 18, h('tea_set', facing='west', full='true')); r.spot('tea', 5, 2, 18); r.spot('cat', 3, 1, 18, 'west', '0.0625')
r.window(16, 6, 16, 8, front='west'); r.bench(15, 6, 15, 8, 'west'); r.table(13, 7, h('table_lamp', facing='west', color='{shade}', lit='true')); r.plant(15, 5); r.plant(1, 9); r.case(1, 8, 'medium', 'east'); r.put(1, 1, 5, h('umbrella_stand', facing='east')); r.window(12, 21, 14, 21, front='north'); r.nightstand(15, 18, 'west'); r.wardrobe(15, 16, 'west'); r.plant(15, 20)
r.picture(4, 5, 'south', 7); r.picture(12, 5, 'south', 10)
for z in (7, 13, 18):
    r.chandelier(8, z)
r.sconce(6, 5, 'south'); r.sconce(10, 5, 'south'); r.sconce(6, 20, 'north'); r.sconce(10, 20, 'north'); r.trims(z0=5, z1=20)

# ================================================================================================ decors: what a room is dressed in
STAIRS = {'mahogany': 'minecraft:mangrove_stairs', 'walnut': 'minecraft:spruce_stairs', 'cream': 'minecraft:birch_stairs', 'navy': 'minecraft:dark_oak_stairs'}
FENCE = {'mahogany': 'minecraft:mangrove_fence', 'walnut': 'minecraft:spruce_fence', 'cream': 'minecraft:birch_fence', 'navy': 'minecraft:dark_oak_fence'}
def decor(paper, paper2, wood, door, floor, runner, cloth, drape, shade='white', ceiling=H + 'plaster', tile=H + 'tiles', numbers=None, linen=None, ballroom=H + 'parquet_star'):
    d = {'values': {'paper': paper, 'paper2': paper2, 'wood': wood, 'door': door, 'floor': H + floor, 'runner': runner, 'cloth': cloth, 'drape': drape, 'shade': shade, 'ceiling': ceiling, 'tile': tile, 'linen': linen or cloth,
                    'stairs': STAIRS[wood], 'fence': FENCE[wood], 'ballroom': ballroom, 'liftfloor': H + 'parquet_star'}}
    if numbers:
        d['numbers'] = list(numbers)
    return d
F1, F2 = (1, 10), (11, 20)
DECORS = {
    # the front floor: wine, midnight blue, cream, brass
    'claret': decor('damask_red', 'stripe_red', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'red', 'red', numbers=F1),
    'midnight': decor('damask_blue', 'stripe_blue', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'blue', 'blue', numbers=F1),
    'cream': decor('sprig_yellow', 'stripe_white', 'cream', 'cream', 'parquet_light', 'red', 'red', 'yellow', numbers=F1),
    'forest': decor('lozenge_green', 'stripe_green', 'walnut', 'walnut', 'parquet_dark', 'green', 'green', 'green', numbers=F1, tile=H + 'tiles_green'),
    'navy': decor('stripe_blue', 'lozenge_light_blue', 'navy', 'navy', 'parquet_light', 'blue', 'light_blue', 'blue', numbers=F1),
    'rose': decor('sprig_pink', 'stripe_pink', 'cream', 'mahogany', 'parquet_light', 'red', 'pink', 'red', numbers=F1),
    'amber': decor('fan_orange', 'stripe_yellow', 'walnut', 'mahogany', 'parquet_dark', 'red', 'orange', 'orange', numbers=F1),
    # the unlucky floor: the pattern is livelier than it should be
    'teal': decor('fan_cyan', 'lozenge_cyan', 'walnut', 'walnut', 'parquet_dark', 'cyan', 'cyan', 'cyan', numbers=F2, tile=H + 'tiles_green'),
    'plum': decor('damask_purple', 'moth_purple', 'mahogany', 'mahogany', 'parquet_dark', 'purple', 'purple', 'purple', numbers=F2),
    'moss': decor('moth_green', 'damask_green', 'walnut', 'walnut', 'parquet_dark', 'green', 'brown', 'green', numbers=F2, tile=H + 'tiles_green'),
    'ink': decor('moth_blue', 'fan_blue', 'navy', 'navy', 'parquet_dark', 'blue', 'blue', 'gray', numbers=F2),
    'rust': decor('damask_orange', 'lozenge_orange', 'mahogany', 'walnut', 'parquet_dark', 'red', 'red', 'orange', numbers=F2),
    'lilac': decor('moth_magenta', 'sprig_magenta', 'cream', 'cream', 'parquet_light', 'purple', 'magenta', 'purple', numbers=F2),
    'soot': decor('lozenge_gray', 'stripe_gray', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'red', 'black', numbers=F2),
    # places that are always dressed the same
    'lobby': decor('damask_red', 'stripe_red', 'mahogany', 'mahogany', 'parquet_star', 'blue', 'red', 'red', ceiling=H + 'ceiling'),
    'landing': decor('damask_blue', 'stripe_blue', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'red', 'red', ceiling=H + 'ceiling'),
    'landing_20': decor('fan_cyan', 'stripe_cyan', 'walnut', 'mahogany', 'parquet_dark', 'red', 'red', 'cyan', ceiling=H + 'ceiling'),
    'passage': decor('damask_red', 'stripe_red', 'mahogany', 'mahogany', 'parquet_dark', 'red', 'red', 'red'),
    'void': decor('moth_blue', 'stripe_blue', 'navy', 'navy', 'parquet_star', 'blue', 'blue', 'blue'),
}
# what may be given on each of the ten places of a floor; places in one list of `shuffle` change with one another
FLOORS = {
    'floor_01': {'numbers': [1, 10], 'staff': 45, 'who': ['bellhop', 'cart'],
                 'places': [['plain'], ['key'], ['lesson_bellhop|plain'], ['odd'], ['plain'], ['cozy'], ['lesson_cart|key'], ['odd'], ['dread'], ['odd']], 'shuffle': [[2, 5], [8, 9, 10]]},
    'floor_02': {'numbers': [11, 20], 'staff': 60, 'who': ['bellhop', 'cart', 'paperer'],
                 'places': [['lesson_paperer|plain'], ['=twelve'], ['plain'], ['odd'], ['key'], ['dread'], ['plain'], ['cozy'], ['odd'], ['odd']], 'shuffle': [[4, 5, 6], [7, 8], [9, 10]]},
}

with open(os.path.join(os.path.dirname(os.path.abspath(__file__)) if '__file__' in globals() else os.path.join(os.getcwd(), 'tools') if os.path.isdir('tools') else os.getcwd(), 'hotel_rooms2.py'), encoding='utf-8') as _f:
    exec(compile(_f.read(), 'hotel_rooms2.py', 'exec'))                          # the floors from the twenty-first number on
with open(os.path.join(os.path.dirname(os.path.abspath(__file__)) if '__file__' in globals() else os.path.join(os.getcwd(), 'tools') if os.path.isdir('tools') else os.getcwd(), 'hotel_rooms3.py'), encoding='utf-8') as _f:
    exec(compile(_f.read(), 'hotel_rooms3.py', 'exec'))                          # and those from the sixty-first

AIRS = ('lobby', 'landing', 'corridor', 'room', 'tiles', 'stairs', 'dread', 'cosy', 'void', 'party', 'still', 'linen', 'flood', 'upside', 'garden', 'night', 'luggage', 'yesterday', 'home', 'hall')                    # what a room may sound of: hotel/client/HotelPlaces.java

def problems():
    out = [f'{name}: nobody knows what "{r.args["air"]}" sounds of' for name, r in ROOMS.items() if r.args.get('air', 'room') not in AIRS]
    for name, r in ROOMS.items():
        r.data()
        ids = [a[0] for a in r.spots]
        if r.meta.get('numbers') and r.meta['kind'] not in ('falling', 'void', 'wrong_lift', 'two_doors', 'behind', 'party', 'flip', 'downpour', 'painting', 'door_tree', 'one_lamp', 'cases', 'nested', 'two_times', 'own', 'ballroom') and 'flood' not in name:
            ok, seen = r.walk()
            if not ok:
                out.append(f'{name}: the way out cannot be walked to ({len(seen)} cells can)')
        if r.args.get('part') is None and r.meta.get('numbers'):
            out.append(name + ': no part')
        for a in r.spots:
            if a[0] in ('in',) and not r.free(a[1], a[2], a[3]) and r.meta['kind'] not in ('lobby', 'landing', 'passage'):
                out.append(f'{name}: the way in is walled up')
    return out

def write(w, d):
    """Writes every file; `w(path, object)` puts one down, `d` is the data folder of the mod."""
    for name, r in ROOMS.items():
        w(f'{d}/dreamrift_hotel_rooms/{name}.json', r.data())
    for name, v in DECORS.items():
        w(f'{d}/dreamrift_hotel_decor/{name}.json', v)
    for name, v in FLOORS.items():
        w(f'{d}/dreamrift_hotel_floors/{name}.json', v)

if __name__ == '__main__':
    for p in problems():
        print('PROBLEM', p)
    parts = {}
    for n, r in ROOMS.items():
        parts.setdefault(r.args.get('part', '-') if r.meta.get('numbers') else '-', []).append(n)
        print(f'{n:18} {r.sx:3}x{r.sy:2}x{r.sz:2} {len(r.g):6} blocks  {r.meta["kind"]}')
    print(len(ROOMS), 'plans;', {k: len(v) for k, v in parts.items()})
