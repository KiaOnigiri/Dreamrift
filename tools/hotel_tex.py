"""The pictures of the hotel's blocks. `python3 tools/hotel_tex.py [part ...]` paints all of them or some of the parts."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hotel_kit import *
from hotel_kit import _hash, _few

# ================================================================================================ wallpaper
# Each pattern is a map of tones against the ground of the paper: two motifs to a tile, the second dropped by half, so that no rows show.
DAMASK = '''
...a...b
..aca...
.accca..
.ac.ca..
acc.cca.
ac.d.ca.
acc.cca.
.accca..
..aca...
...a...b
.a.c.a..
ac.c.ca.
.accca..
..aca...
b..a..b.
...a....
'''
def fine(f, *a):
    """What has five tones or so of its own keeps them as they are."""
    was, _few[0] = _few[0], 0
    img = f(*a)
    _few[0] = was
    return img

def half_drop(art):
    """Eight columns drawn once and once more, dropped by eight."""
    a = art.strip('\n').split('\n')
    return [a[y] + a[(y + 8) % 16] for y in range(16)]

def damask(r):
    m = half_drop(DAMASK)
    pal = {'.': 3.5, 'a': 4.5, 'b': 4.0, 'c': 5.5, 'd': 6.5}
    img = new()
    return field(img, 0, 0, 16, 16, r, lambda x, y: pal[m[y][x]] - (0.5 if m[y][x] == '.' and m[(y - 1) % 16][x] in 'ac' and m[y][(x - 1) % 16] in '.ac' else 0.0))

def stripe(r):
    cols = [3.0, 3.5, 4.0, 4.0, 4.0, 3.5, 3.0, 6.5, 5.0, 5.5, 6.0, 6.0, 6.0, 5.5, 5.0, 6.5]
    img = new()
    field(img, 0, 0, 16, 16, r, lambda x, y: cols[x])
    for y in range(16):                                              # a twist of ribbon down the light stripe
        k = y % 8
        x = (11, 12, 12, 11, 11, 10, 10, 11)[k]
        put(img, x, y, tone(r, 7.0 if k in (1, 2, 5, 6) else 4.5))
    return img

SPRIG = '''
...f....
..fgf...
..hfh...
...s....
.l.s....
..ls.l..
...sl...
...s....
........
......q.
........
........
........
........
.q......
........
'''
def sprig(name, r):
    ground = {'white': PAPER, 'yellow': PAPER}.get(name, None)
    img = new()
    m = half_drop(SPRIG)
    # a light paper; the flowers in the dye, the leaves in a quiet green
    base = ground or r
    paper = tone(PAPER, 8) if ground else blend(tone(r, 9.5), tone(PAPER, 9), 0.35)
    for y in range(16):
        for x in range(16):
            put(img, x, y, paper)
    flower = DYE['orange'] if name in ('white', 'yellow') else r
    pal = {'f': (flower, 7.0), 'h': (flower, 5.5), 'g': (BRASS, 8), 'l': (DYE['green'], 7.5), 's': (DYE['green'], 6.5), 'q': (base, 7.0 if ground else 8.0)}
    for y in range(16):
        for x in range(16):
            if m[y][x] != '.':
                put(img, x, y, tone(*pal[m[y][x]]))
    return img

def lozenge(r):
    """A net of thin lines, a stud where they cross, the light falling from above into every mesh."""
    img = new()
    for y in range(16):
        k = y // 2
        for x in range(16):
            i = x % 8
            line = i in (k, 7 - k)
            up = min(abs(i - k), abs(i - 7 + k)) if (k < i < 7 - k or 7 - k < i < k) else 0
            if line:
                put(img, x, y, tone(r, 6.0 if y % 2 == 0 else 5.5))
            else:
                # the mesh this pixel lies in, by the height of its middle: light at its top, shade at its foot
                inner = (k < i < 7 - k) or (7 - k < i < k)
                c = (0 if y < 8 else 16) if inner else 8
                put(img, x, y, tone(r, round((4.6 - (y - c + 8) * 0.13) * 2) / 2))
    for ox in (0, 8):
        for (x, y, t) in ((3, 7, 7), (4, 7, 6), (3, 8, 5.5), (4, 8, 5), (7, 0, 6), (0, 0, 7), (7, 15, 7), (0, 15, 6)):
            put_wrap(img, ox + x, y, tone(BRASS, t))
    return img

def fan(r):
    """Shells, each row lying over the one above it."""
    img = new()
    for y in range(16):
        for x in range(16):
            best = None
            for cy, off in ((24, 0), (16, 8), (8, 0), (0, 8), (-8, 0)):
                for cx in (off - 16, off, off + 16):
                    dx, dy = x + 0.5 - cx, y + 0.5 - cy
                    d = math.hypot(dx, dy)
                    if best is None and dy < 0.2 and d <= 8.3 or best is None and dy >= 0.2 and d <= 8.3 and cy <= 8:
                        best = (d, dx, dy)
            d, dx, dy = best or (8.3, 0, -8)
            if d > 7.3:
                c = tone(BRASS, 6.5 if dx < 0 else 5.0)
            elif d > 6.3:
                c = tone(r, 2.5)
            elif d > 5.2:
                c = tone(r, 5.5)
            elif d > 2.2:
                a = math.degrees(math.atan2(-dy, dx))
                c = tone(r, 4.5 if int((a + 180 + 11.25) / 22.5) % 2 else 3.5)
            else:
                c = tone(r, 5.5)
            put(img, x, y, c)
    return img

MOTH = '''
................
.aa.........aa..
abba...c...abba.
abcba..c..abcba.
.abbba.d.abbba..
..aabbadabbaa...
....abbdbba.....
...abb.d.bba....
...aba.d.aba....
....a.....a.....
'''
def moth(r):
    img = new()
    field(img, 0, 0, 16, 16, r, lambda x, y: 3.0)
    a = MOTH.strip('\n').split('\n')
    pal = {'a': 4.0, 'b': 5.0, 'c': 7.0, 'd': 6.0}
    small = '''
..a...a..
.aba.aba.
.abbcbba.
..abcba..
.aba.aba.
..a...a..
'''.strip('\n').split('\n')
    for oy, ox in ((1, 0), (9, 8)):
        for j, row in enumerate(small):
            for i, ch in enumerate(row):
                if ch != '.':
                    put_wrap(img, ox + i - 0, oy + j, tone(r, pal[ch]))
        put_wrap(img, ox + 2, oy + 2, tone(BRASS, 6)); put_wrap(img, ox + 6, oy + 2, tone(BRASS, 6))
        put_wrap(img, ox + 12, oy + 3, tone(r, 5.0)); put_wrap(img, ox + 4, oy + 8, tone(r, 4.0))
    return img

def put_wrap(img, x, y, c):
    img.putpixel((x % img.width, y % img.height), c)

def lifted(c):
    """The palest dyes make a paler paper: their ramp begins further up."""
    by = {'white': 3.5, 'light_gray': 2.0, 'yellow': 1.0, 'light_blue': 0.5}.get(c, 0.0)
    return [tone(DYE[c], i * (10.0 - by) / 10.0 + by) for i in range(11)] if by else DYE[c]

PATTERN = {'damask': lambda c: damask(lifted(c)), 'stripe': lambda c: stripe(lifted(c)), 'sprig': lambda c: sprig(c, DYE[c]), 'lozenge': lambda c: lozenge(lifted(c)), 'fan': lambda c: fan(lifted(c)), 'moth': lambda c: moth(lifted(c))}

# where the paper has come away: 1 plaster, 2 the torn rim, 3 the strip that hangs, 4 its shadow
TORN = '''
....2111111112..
....2111111112..
.....2111111112.
.....2111111112.
.....211111112..
......21111112..
......21111112..
......2111112...
.....22111112...
....3332111124..
....33333112.4..
....33333332.4..
.....33333334...
.....3333344....
......33344.....
.......44.......
'''
def torn(img):
    out = img.copy()
    t = TORN.strip('\n').split('\n')
    for y in range(16):
        for x in range(16):
            k = t[y][x]
            if k == '1':
                v = 4.5 + (nz(x, y, 5, 4, 3) - 0.5) * 3.0 - (1.5 if t[y][x - 1] == '2' else 0.0)
                put(out, x, y, tone(PLASTER, round(v)))
            elif k == '2':
                put(out, x, y, tone(PAPER, 9.0 if x < 8 else 7.5))
            elif k == '3':
                put(out, x, y, tone(PAPER, 7.5 - (y - 9) * 0.35 + (0.8 if t[y][x - 1] != '3' else 0.0)))
            elif k == '4':
                shade(out, x, y, 1, 1, 0.42)
    return out

def walls():
    for p, f in PATTERN.items():
        for c in DYES:
            img = fine(f, c)
            block(img, f'wallpaper_{p}_{c}')
            block(fine(torn, img), f'wallpaper_{p}_{c}_torn')

# ================================================================================================ wood
def recess(img, x, y, w, h, r, deep=2.0, light=7.0):
    """The edge of a sunk field: shadow along its top and left, light along its bottom and right."""
    for i in range(w):
        put(img, x + i, y, tone(r, deep)); put(img, x + i, y + h - 1, tone(r, light))
    for j in range(h):
        put(img, x, y + j, tone(r, deep if j < h - 1 else light)); put(img, x + w - 1, y + j, tone(r, light if j else deep))
    return img

def raised(img, x, y, w, h, r, base=5.0, along='y', seed=1, amount=0.6):
    """A field that stands up again in a sunk frame: a bevel round it, lit from the upper left."""
    wood_piece(img, x, y, w, h, r, base, along, seed, (2.4, 1.6, -1.8, -1.4), amount)
    put(img, x, y, tone(r, base + 3.0)); put(img, x + w - 1, y + h - 1, tone(r, base - 2.4))
    return img

def panel(r, seed=3):
    """Wainscot: a cap along its head, stiles that meet their neighbours, a raised field."""
    img = new()
    wood_piece(img, 0, 0, 16, 16, r, 5.0, 'y', seed, (0, 0, 0, 0))
    for x in range(16):
        g = grain_at(x, 1, seed, 'x', amount=0.5)
        put(img, x, 0, tone(r, 8.0 + g)); put(img, x, 1, tone(r, 6.0 + g)); put(img, x, 2, tone(r, 2.0))
    for y in (3, 4, 14, 15):
        for x in range(16):
            put(img, x, y, tone(r, 5.0 + grain_at(x, y, seed, 'x', amount=0.5) + (0.5 if y in (3, 14) else 0.0)))
    recess(img, 2, 5, 12, 9, r, 2.0, 7.0)
    raised(img, 3, 6, 10, 7, r, 5.5, 'y', seed + 4)
    for y in range(3, 16):                                              # the joint between two boards of the wall
        put(img, 0, y, tone(r, 6.0)); put(img, 15, y, tone(r, 3.5))
    return img

def plain_wood(r, seed=5):
    """Polished wood, for whatever is small: the grain runs across."""
    img = new()
    return field(img, 0, 0, 16, 16, r, lambda x, y: 5.0 + grain_at(x, y, seed, 'x', 4, 0.7) + (0.5 if _hash(y, 9, seed) > 0.7 else 0.0))

def trim_wood(r, seed=6):
    """The mouldings of skirting and cornice, one under another: rows 0-3 are the skirting, 11-15 its underside; the cornice is cut from the middle."""
    img = plain_wood(r, seed)
    for y, t in enumerate((8.0, 6.0, 5.0, 3.5)):
        for x in range(16):
            put(img, x, 12 + y, tone(r, t + grain_at(x, y, seed, 'x', amount=0.4)))
    for y, t in enumerate((7.5, 5.5, 3.0, 6.5, 4.0)):                   # the cornice, from the ceiling down
        for x in range(16):
            put(img, x, y, tone(r, t + grain_at(x, y + 5, seed, 'x', amount=0.4)))
    for x in range(16):                                                 # dentils under it
        if x % 4 in (0, 1):
            put(img, x, 2, tone(r, 5.5)); put(img, x, 3, tone(r, 4.0))
        else:
            put(img, x, 2, tone(r, 2.0)); put(img, x, 3, tone(r, 2.5))
    return img

def handle(img, x, y):
    """A brass plate with a lever, seen from the front: 3 by 7."""
    rows(img, x, y, """
..aa
..ab
hhhb
.kkb
..bc
..kc
..cc
""", {'a': (BRASS, 7.5), 'b': (BRASS, 6), 'c': (BRASS, 4), 'h': (BRASS, 9), 'k': (BRASS, 2)})
    return img

def door(r, seed, pale=False):
    top, low = new(), new()
    for img in (top, low):
        wood_piece(img, 0, 0, 16, 16, r, 5.0, 'y', seed, (0, 0.9, 0, -1.0))
    # the upper leaf: a rail at the head, one tall raised field to hang a number on
    for x in range(16):
        put(top, x, 0, tone(r, 6.8 - (1.8 if x == 15 else 0))); put(top, x, 1, tone(r, 5.0 + grain_at(x, 1, seed, 'x', amount=0.5)))
    recess(top, 3, 3, 10, 13, r, 2.0, 7.0)
    raised(top, 4, 4, 8, 12, r, 5.5, 'y', seed + 3)
    for x in range(4, 12):
        put(top, x, 15, tone(r, 3.6))
    for x in range(3, 13):
        put(top, x, 15, tone(r, 7.0 if x < 12 else 7.0))
    # the lower: the middle rail, a square field, a kicking plate of brass
    for y, t in enumerate((5.5, 5.0, 5.0, 4.5)):
        for x in range(1, 15):
            put(low, x, y, tone(r, t + grain_at(x, y + 7, seed, 'x', amount=0.5)))
    recess(low, 3, 4, 10, 8, r, 2.0, 7.0)
    raised(low, 4, 5, 8, 6, r, 5.5, 'y', seed + 5)
    for x in range(1, 15):
        k = 7.5 if x < 5 else 6.5 if x < 10 else 5.5
        put(low, x, 13, tone(BRASS, k + 1.0)); put(low, x, 14, tone(BRASS, k - 0.5)); put(low, x, 15, tone(BRASS, k - 2.0))
    put(low, 1, 13, tone(BRASS, 3)); put(low, 14, 13, tone(BRASS, 3))
    # the handle sits across the two halves
    handle(low, 11, 0)
    return top, low

def counter_front(r, seed=8):
    """The face of the reception desk under its top: two narrow fields between fluted posts, a brass rail for the feet."""
    img = new()
    wood_piece(img, 0, 0, 16, 16, r, 4.5, 'y', seed, (0, 0, 0, 0))
    for x in range(16):
        put(img, x, 2, tone(r, 1.5)); put(img, x, 3, tone(r, 5.5)); put(img, x, 12, tone(r, 5.0)); put(img, x, 15, tone(r, 2.0)); put(img, x, 14, tone(r, 3.0))
    for x0 in (1, 9):
        recess(img, x0, 4, 6, 8, r, 1.5, 6.5)
        raised(img, x0 + 1, 5, 4, 6, r, 5.0, 'y', seed + x0)
    for y in range(3, 14):
        for x, t in ((0, 6.5), (7, 3.0), (8, 6.5), (15, 3.0)):
            put(img, x, y, tone(r, t))
    for x in range(16):
        put(img, x, 13, tone(BRASS, 7.0 if x % 8 < 5 else 5.5))
        put(img, x, 14, tone(BRASS, 3.0) if x % 8 == 3 else img.getpixel((x, 14)))
    return img

def counter_top(r, seed=9):
    """Its top: polished, with a line of brass let in along the front."""
    img = new()
    field(img, 0, 0, 16, 16, r, lambda x, y: 6.0 + grain_at(x, y, seed, 'x', 5, 0.7) + (0.8 if (x + y * 2) % 32 in (6, 7, 8, 9) else 0.0))
    for x in range(16):
        put(img, x, 14, tone(BRASS, 6.5))
        put(img, x, 15, tone(r, 8.0)); put(img, x, 13, tone(r, 4.0))
    return img

# ---- floors
def parquet(r, seed, spread=1.0):
    """Herring-bone: blocks of eight by four laid at right angles, each its own shade, a dark joint round it."""
    img = new()
    for y in range(16):
        for x in range(16):
            # blocks 8 long, 4 wide, in steps of four along the diagonal
            u, v = x // 4, y // 4
            k = (u - v) % 4
            if k in (0, 1):                                              # lies across
                x0 = (u - k) * 4; y0 = v * 4; w, h, along = 8, 4, 'x'
            else:                                                        # stands upright
                k2 = (u - v) % 4 - 2
                x0 = u * 4; y0 = (v - (1 - k2)) * 4; w, h, along = 4, 8, 'y'
            i, j = (x - x0) % 16, (y - y0) % 16
            own = (_hash((x0 // 4) % 4, (y0 // 4) % 4, seed) - 0.5) * 1.8 * spread
            t = 5.0 + own + grain_at(i + x0 * 3, j + y0 * 5, seed + 2, along, 3, 0.6)
            if j == 0:
                t += 1.0
            elif i == 0:
                t += 0.6
            if j == h - 1 or i == w - 1:
                t = 2.4 + own * 0.4
            put(img, x, y, tone(r, round(t * 2) / 2))
    return img

def parquet_star(dark, light, seed=4):
    """The floor of the lobby and the ballroom: a star of light wood in a square of dark, the points shaded as if they stood up."""
    img = new()
    for y in range(16):
        for x in range(16):
            dx, dy = x + 0.5 - 8, y + 0.5 - 8
            ax, ay = abs(dx), abs(dy)
            r1, r2 = max(ax, ay), min(ax, ay)
            star = r2 * 2.4 + r1 < 7.6
            diag = abs(ax - ay) * 1.5 + max(ax, ay) < 6.2
            g = grain_at(x, y, seed, 'x' if ax > ay else 'y', 3, 0.5)
            if star:
                lit = (dx * dy > 0) == (ax > ay)
                t, r = (7.0 if lit else 5.0), light
            elif diag:
                lit = (dx * dy > 0) == (ax > ay)
                t, r = (7.5 if lit else 6.0), dark
            else:
                t, r = 3.5 + g, dark
            if x in (0, 15) or y in (0, 15):
                t, r = (2.5 if x == 15 or y == 15 else 6.0), dark
            put(img, x, y, tone(r, t))
    return img

def tiles(r, dark):
    """Bathroom tiles: four white ones to a block with a small dark one set in where they meet."""
    img = new()
    for y in range(16):
        for x in range(16):
            i, j = x % 8, y % 8
            own = (_hash(x // 8, y // 8, 3) - 0.5) * 0.8
            t = 7.5 + own + (0.8 if i + j < 5 else 0.0) - (0.5 if i + j > 10 else 0.0)
            if i == 0 or j == 0:
                t = 9.0
            if i == 7 or j == 7:
                t = 4.5
            c = tone(r, round(t * 2) / 2)
            if (min(x, 15 - x) + min(y, 15 - y)) < 2 or abs(x - 7.5) + abs(y - 7.5) < 2:
                near = abs(x - 7.5) + abs(y - 7.5) < 2
                c = tone(dark, (5.5 if (x < 8 and y < 8) else 3.5) if near else 4.0 if (x + y) % 15 < 2 else 3.5)
            put(img, x, y, c)
    return img

def ceiling():
    """Stucco: a coffer with a gilt line in it."""
    img = new()
    field(img, 0, 0, 16, 16, PLASTER, lambda x, y: 8.0)
    for k, (t, r) in enumerate(((6.5, PLASTER), (9.5, PLASTER), (6.0, BRASS), (5.5, PLASTER))):
        for i in range(k, 16 - k):
            for x, y, d in ((i, k, 0.0), (k, i, 0.0), (i, 15 - k, -1.0 if r is PLASTER else 1.5), (15 - k, i, -1.0 if r is PLASTER else 1.5)):
                put(img, x, y, tone(r, t + d))
    for y in range(4, 12):
        for x in range(4, 12):
            d = math.hypot(x - 7.5, y - 7.5)
            put(img, x, y, tone(PLASTER, 9.0 if d < 1.2 else 6.5 if d < 2.2 and x + y > 15 else 9.5 if d < 2.2 else 8.0))
    return img

def plaster():
    img = new()
    v = even([[nz(x, y, 11, 5, 4) + nz(x, y, 12, 3, 2) * 0.4 for x in range(16)] for y in range(16)])
    t = ranked(v, (8, 30, 40, 18))
    return paint(tidy(t, 0.0, 3), [tone(PLASTER, k) for k in (7.0, 7.5, 8.0, 8.5)])

def column_side():
    """A fluted shaft: round, light on its left."""
    img = new()
    for x in range(16):
        d = (x + 0.5 - 8) / 8
        t = 7.6 - d * 2.2 - (abs(d) ** 3) * 2.2
        groove = x % 4 == 3
        for y in range(16):
            put(img, x, y, tone(MARBLE, round((t - (2.2 if groove else 0.0) + (0.9 if x % 4 == 0 and x else 0.0)) * 2) / 2))
    return img

def column_end():
    img = new()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            put(img, x, y, tone(MARBLE, 8.5 if d > 7 and (x == 0 or y == 0) else 5.0 if d > 7 else 6.5 if d > 6 else 7.5 + (0.5 if x + y < 14 else 0.0)))
    return img

def velvet_wall(r=None):
    """Red velvet, buttoned: the lining of the lift."""
    r = r or DYE['red']
    img = new()
    for y in range(16):
        for x in range(16):
            # tufts between buttons on a net of eight by eight, set crosswise
            u, v = (x + y) % 16, (x - y) % 16
            a, b = u % 8, v % 8
            d = min(a, 8 - a) / 4.0, min(b, 8 - b) / 4.0
            lift = min(d)                                                # 0 in the folds, 1 on the swell
            t = 2.6 + lift * 2.6 + (0.9 if (a < 4) == (b >= 4) and lift > 0.4 else 0.0)
            if a == 0 or b == 0:
                t = 2.0
            put(img, x, y, tone(r, round(t * 2) / 2))
    for x, y in ((0, 0), (8, 8)):
        put(img, x, y, tone(BRASS, 7)); put(img, (x + 1) % 16, (y + 1) % 16, tone(r, 1.0))
    for x, y in ((8, 0), (0, 8)):
        put(img, x, y, tone(BRASS, 7)); put(img, (x + 1) % 16, (y + 1) % 16, tone(r, 1.0))
    return img

def woods():
    for n, r in WOOD.items():
        sd = {'mahogany': 3, 'walnut': 14, 'cream': 25, 'navy': 36}[n]
        block(panel(r, sd), 'panel_' + n); block(plain_wood(r, sd + 1), 'wood_' + n); block(trim_wood(r, sd + 2), 'trim_' + n)
        a, b = door(r, sd + 4)
        block(a, f'door_{n}_top'); block(b, f'door_{n}_bottom')
        block(counter_front(r, sd + 6), 'counter_' + n); block(counter_top(r, sd + 7), 'counter_top_' + n)
    block(parquet(tones('5a3a1c', '7a5228', '96693a', 'b2844e', 'ca9f68', 'e0ba86', n=11), 5), 'parquet_light')
    block(parquet(tones('1e0f08', '331a0e', '4a2816', '62381f', '7c4c2c', '966440', n=11), 9), 'parquet_dark')
    block(parquet_star(tones('26120a', '3c1e10', '55301a', '6e4226', '885636', 'a47050', n=11), tones('6a4622', '8a6032', 'a87c48', 'c49a62', 'dcb680', 'f0d2a4', n=11)), 'parquet_star')
    block(tiles(MARBLE, IRON), 'tiles'); block(tiles(MARBLE, DYE['green']), 'tiles_green')
    block(ceiling(), 'ceiling'); block(fine(plaster), 'plaster'); block(column_side(), 'column'); block(column_end(), 'column_end'); block(fine(velvet_wall), 'velvet')

# ================================================================================================ carpets, panes, the tile of night
RUN_FIELD = """
................
...a.......a....
..aba.....aba...
.abcba...abcba..
..aba.....aba...
...a.......a....
................
.......a........
......aba.......
.....abcba......
......aba.......
.......a........
................
................
................
................
"""
def runner_field(r):
    """The field of a runner: small flowers in two rows, a weave of quiet strokes."""
    img = new()
    def f(x, y):
        t = 5.0
        k = _hash((x + (y // 2) * 3) // 2 % 8, y, 21)
        t += -0.5 if k < 0.22 else 0.5 if k > 0.84 else 0.0
        for cx, cy in ((3, 3), (11, 3), (7, 11), (15, 11)):
            d = min(abs(x - cx), 16 - abs(x - cx)) + min(abs(y - cy), 16 - abs(y - cy))
            if d == 0:
                return 8.0
            if d == 1:
                return 6.5
            if d == 2:
                return 3.5
        return t
    return field(img, 0, 0, 16, 16, r, f)

def border(d, r, along):
    """What a pixel of the border is, by how far it lies from the edge."""
    if d == 0:
        return tone(r, 2.5)
    if d == 1:
        return tone(BRASS, 6.5 if along % 4 < 2 else 5.5)
    if d == 2:
        return tone(r, 2.8)
    return tone(r, 6.0)

def runner_edge(r):
    img = runner_field(r)
    for y in range(16):
        for x in range(16):
            d = min(x, y, 15 - x, 15 - y)
            if d < 4:
                put(img, x, y, border(d, r, x if min(y, 15 - y) <= min(x, 15 - x) else y))
    return img

def runner_in(r):
    """The four corners where a border turns inwards."""
    img = runner_field(r)
    for y in range(16):
        for x in range(16):
            i, j = min(x, 15 - x), min(y, 15 - y)
            if i < 4 and j < 4:
                put(img, x, y, border(max(i, j), r, x + y))
    return img

def rain_pane(frames=8):
    """Night glass with the rain running down it: eight frames, each a step of two pixels."""
    img = new(16, 16 * frames)
    drops = [(1, 0, 5, 1), (4, 9, 7, 2), (6, 3, 4, 1), (9, 12, 6, 2), (11, 5, 5, 1), (13, 14, 8, 2), (15, 7, 4, 1), (3, 6, 3, 1), (8, 1, 4, 1)]
    for k in range(frames):
        for y in range(16):
            for x in range(16):
                a = 56 + (10 if (x + y) % 13 < 2 else 0)
                if x in (0, 15) or y in (0, 15):
                    a += 26
                put(img, x, k * 16 + y, (112, 140, 186, a))
        for (x, y0, ln, sp) in drops:
            for i in range(ln):
                y = (y0 + k * 2 * sp - i) % 16
                head = i == 0
                c = (226, 238, 252, 214) if head else (176, 202, 236, 150 - i * 12)
                put(img, x, k * 16 + y, c)
                if head and (y0 + k) % 3 == 0:
                    put(img, (x + 1) % 16, k * 16 + y, (190, 212, 240, 96))
    return img

def rain_pane_night(seed, frames=8):
    """The same glass where there is nothing to be seen through it: from a lit room it is a dark mirror, and in it, out of focus, a window or two of the house across."""
    clear = rain_pane(frames)
    img = new(16, 16 * frames)
    lights = {0: [], 1: [(9.5, 6.0, 2.6, 0.62, 'fbd38a')], 2: [(3.6, 11.0, 2.0, 0.42, 'f2b46a'), (12.4, 3.2, 1.7, 0.30, '9db4e8')], 3: [(6.0, 4.4, 2.2, 0.34, 'e8a662')]}[seed]
    for y in range(16):
        for x in range(16):
            # the sheen of the room lies aslant on it, and goes on from pane to pane
            k = 0.36 + (nz(x + y * 0.5, y, 71, 6, 6) - 0.5) * 0.10 + (0.08 if (x + y) % 16 < 3 else 0.03 if (x + y) % 16 in (5, 6) else 0.0)
            c = lerp3(rgb3('0a0e22'), rgb3('2a3a6c'), max(0.0, min(1.0, k)))
            for lx, ly, r, how, col in lights:
                d = math.hypot(x - lx, (y - ly) * 0.85) / r
                if d < 1.0:
                    c = lerp3(c, rgb3(col), how * (1.0 - d * d) ** 0.7)
            for f in range(frames):
                w = clear.getpixel((x, f * 16 + y))
                a = (w[3] / 255.0) if w[3] > 90 else 0.0
                put(img, x, f * 16 + y, tuple(int(round(c[i] + (w[i] - c[i]) * a * 0.72)) for i in range(3)) + (255,))
    return img

def rgb3(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

def lerp3(a, b, t):
    return tuple(a[i] + (b[i] - a[i]) * t for i in range(3))

def pane_top():
    img = new()
    for y in range(16):
        for x in range(16):
            put(img, x, y, tone(BRASS, (6.25 if 3 <= x < 11 else 5.0) - (STEP if y % 5 == 4 else 0.0)))
    return img

def void_floor():
    img = new()
    n = DYE['blue']
    for y in range(16):
        for x in range(16):
            d = min(x, y, 15 - x, 15 - y)
            t = 1.25 if _hash((x + y // 2 % 2) // 3, y // 2, 61) < 0.14 else 2.5
            c = tone(n, t)
            put(img, x, y, (c[0], c[1], c[2], 176 if d else 220))
            if d == 0:
                e = tone(DYE['light_blue'], 7.0 if x < 15 and y < 15 else 5.0)
                put(img, x, y, (e[0], e[1], e[2], 120 if (x + y) % 3 else 190))
    for x, y, t in ((3, 4, 10), (11, 2, 8), (7, 9, 9), (13, 12, 10), (4, 13, 7), (9, 6, 6)):
        c = tone(PAPER, t)
        put(img, x, y, (c[0], c[1], c[2], 255))
    return img

def vein(x, y, seed):
    """Where the veins run through marble, aslant and on into the next block: 0 beside them, up to 1 in the middle of the thick one."""
    thick = (x + y) / 16 + (nz(x, y, seed, 4, 4) - 0.5) * 0.7
    thin = (2 * x - y) / 16 + (nz(x, y, seed + 1, 4, 4) - 0.5) * 0.9
    at = lambda t, wide: max(0.0, 1.0 - abs(t % 1.0 - 0.5) * 11.0 / wide)
    return max(at(thick, 1.3), 0.55 * at(thin, 1.0) * (nz(x, y, seed + 2, 5, 5) > 0.45))
def mantel():
    """Marble mouldings, two rows each, one under another: the edge of the shelf, a hollow in its shade, a row of teeth, a bead."""
    img = new()
    for y in range(16):
        for x in range(16):
            tooth = x % 4 in (1, 2)
            base = (9.6, 8.0, 5.0, 6.6, 8.4 if tooth else 4.6, 7.4 if tooth else 4.0, 7.8, 5.6)[y] if y < 8 else 7.6
            put(img, x, y, tone(MARBLE, base - 0.9 * vein(x, y, 93)))
    return img
def mantel_top():
    """The marble of the shelf, as one sees it from above and from below."""
    img = new()
    for y in range(16):
        for x in range(16):
            put(img, x, y, tone(MARBLE, 8.0 + (nz(x, y, 94, 4, 4) - 0.5) * 1.2 - 1.8 * vein(x, y, 95)))
    return img

def counter_corner(r, seed, outer):
    """The top of the desk where it turns."""
    img = counter_top(r, seed)
    for y in range(16):
        for x in range(16):
            t = 6.0 + grain_at(x, y, seed, 'x', 5, 0.7)
            put(img, x, y, tone(r, t))
    n = 16 if outer else 2
    for i in range(n):
        for x, y in ((i, 1), (1, i)):
            if (x >= 1 and y >= 1) or not outer:
                put(img, x, y, tone(BRASS, 6.5))
        if outer:
            put(img, i, 0, tone(r, 8.0)); put(img, 0, i, tone(r, 8.0))
            if i > 1:
                put(img, i, 2, tone(r, 4.0)); put(img, 2, i, tone(r, 4.0))
    return img

def carpets():
    for c in DYES:
        r = DYE[c]
        block(fine(runner_field, r), f'runner_{c}'); block(fine(runner_edge, r), f'runner_{c}_edge'); block(fine(runner_in, r), f'runner_{c}_in')
    block(rain_pane(), 'rain_pane'); [block(rain_pane_night(k), f'rain_pane_night_{k}') for k in range(4)]; block(pane_top(), 'rain_pane_top'); block(void_floor(), 'void_floor'); block(mantel(), 'mantel'); block(mantel_top(), 'mantel_top')
    for n, r in WOOD.items():
        sd = {'mahogany': 3, 'walnut': 14, 'cream': 25, 'navy': 36}[n]
        block(counter_corner(r, sd + 7, True), 'counter_top_outer_' + n); block(counter_corner(r, sd + 7, False), 'counter_top_inner_' + n)

def pieces():
    import hotel_pieces as HP
    for n, (f, kw, dyed) in HP.ALL.items():
        for d in (DYES if dyed else (None,)):
            block(HP.make(n, d).img, n + (f'_{d}' if d else ''))

PARTS = {'walls': walls, 'woods': woods, 'carpets': carpets, 'pieces': pieces}
with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_tex2.py'), encoding='utf-8') as _f:               # the floors from the twenty-first number on
    exec(compile(_f.read(), 'hotel_tex2.py', 'exec'))
with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_tex3.py'), encoding='utf-8') as _f:               # the floors from the sixty-first number on
    exec(compile(_f.read(), 'hotel_tex3.py', 'exec'))
if __name__ == '__main__':
    _few[0] = 1                                                      # in whole steps of light, but for what has only five tones of its own
    for k in sys.argv[1:] or PARTS:
        PARTS[k]()
