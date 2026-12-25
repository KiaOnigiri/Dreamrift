"""«Under the bed»: the doll's house from within. Papers, floors, carpets, and furniture as such houses have it: white wood with a gold line and a rose
painted on it, a little velvet, books of which there are only the backs. One texel is one unit of the models in bed_data4.py.
    python3 tools/bed_doll.py [part of a name ...]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from tone import tones, blend
from skin import _hash
from stuff import CLEAR, nz
from bed_tex import DYES, WOODS, METALS, field, lay, ramp

MADE = {}


def pic(*names):
    def deco(f):
        for n in names or (f.__name__,):
            MADE['bed_doll_' + n] = (f, names or (f.__name__,))
        return f
    return deco


def many(pattern, keys):
    def deco(f):
        for k in keys:
            n = pattern.replace('*', str(k))
            MADE['bed_doll_' + n] = ((lambda k=k: f(k)), (n,))
        return f
    return deco


def art(rows, base=None, **pal):
    """A picture by its rows; a dot leaves what is beneath."""
    w, h = max(len(r) for r in rows), len(rows)
    img = base.copy() if base else Image.new('RGBA', (w, h), CLEAR)
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c in pal and x < img.width and y < img.height:
                q = pal[c]
                img.putpixel((x, y), q if isinstance(q, tuple) else rgb(q))
    return img


def put(img, pts, c):
    for x, y in pts:
        if 0 <= x < img.width and 0 <= y < img.height:
            img.putpixel((x, y), c if isinstance(c, tuple) else rgb(c))
    return img


def darker(c, k):
    return blend(c, rgb('1c1226'), k)


def lighter(c, k):
    return blend(c, rgb('fffaf0'), k)


IVORY = ('a8957c', 'cbbaa0', 'e6dac4', 'f4ecdb', 'fdf8ee')
GOLD = ('8a5a1c', 'b98230', 'dcaa4c', 'f2cf7c')
ROSE = ('8e2c3c', 'b8485a', 'd87280', 'f0a6ac', 'f8d0d0')
LEAF = ('2f5a3c', '4a7c50', '74a068')
LINES = ('7a6a54', '9c8a70')


def wood_white(seed=300, shade=0.0):
    r = ramp(IVORY, 11)
    return lay(field(lambda x, y: 0.70 - shade + (nz(x, y, seed, 2, 14) - 0.5) * 0.16 + (nz(x, y, seed + 3, 5, 6) - 0.5) * 0.12), r)


def rose(img, x, y, size=2):
    """A rose as such furniture has it: a blot, a lighter one in it, a dark comma, two leaves."""
    if size >= 3:
        put(img, [(x - 2, y + 1), (x + 3, y), (x - 2, y), (x + 3, y + 1)], LEAF[1])
        put(img, [(x - 3, y + 1), (x + 4, y)], LEAF[2])
        put(img, [(a, b) for a in range(x - 1, x + 3) for b in range(y - 1, y + 3) if (a, b) not in ((x - 1, y - 1), (x + 2, y - 1), (x - 1, y + 2), (x + 2, y + 2))], ROSE[2])
        put(img, [(x, y - 1), (x + 1, y), (x - 1, y)], ROSE[3])
        put(img, [(x, y), (x + 1, y + 1), (x + 1, y + 2)], ROSE[1])
        put(img, [(x + 1, y - 1)], ROSE[4])
    else:
        put(img, [(x - 1, y + 1), (x + 2, y)], LEAF[1])
        put(img, [(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1)], ROSE[2])
        put(img, [(x, y)], ROSE[3])
        put(img, [(x + 1, y + 1)], ROSE[1])
    return img


# ------------------------------------------------------------------ papers
def stripes(x, y):
    r = ramp(('b9c7c0', 'cbd6ca', 'dde4d6', 'ecefe2', 'f6f6ec'), 11)
    u = x % 8
    v = 0.30 if u in (0, 3) else 0.42 if u in (1, 2) else 0.82
    return r[int(round((v + (nz(x, y, 311, 3, 8) - 0.5) * 0.10) * 10))]


def delft(x, y):
    w, b = ramp(('c2c8ce', 'd8dde0', 'eaedec', 'f6f7f3', 'fdfdfa'), 9), ramp(('3a5a8c', '5a7cac', '88a4c8', 'b6c8dc'), 7)
    u, v, i = x % 8, y % 8, (x // 8 + y // 8) % 2
    if u == 7 or v == 7:
        return w[1]
    if u == 0 or v == 0:
        return w[8]
    if i:
        if (u, v) in ((3, 2), (3, 4), (2, 3), (4, 3)):
            return b[2]
        if (u, v) in ((3, 3),):
            return b[5]
        if (u, v) in ((2, 5), (4, 5), (3, 5)):
            return b[4]
    elif (u, v) in ((1, 1), (5, 1), (1, 5), (5, 5)):
        return b[4]
    return w[6 + (1 if nz(x, y, 313, 4, 4) > 0.5 else 0)]


def lattice(x, y):
    r = ramp(('6f9478', '8bab8c', 'a9c2a2', 'c6d6ba', 'dde6d0'), 11)
    a, b = (x + y) % 8, (x - y) % 8
    if a == 0 and b == 0:
        return rgb('f0d894')
    v = 0.40 if a == 0 or b == 0 else 0.74 if a == 1 or b == 7 else 0.64
    return r[int(round((v + (nz(x, y, 317, 5, 5) - 0.5) * 0.08) * 10))]


DAMASK = ('................', '.......##.......', '......####......', '.....##..##.....', '..#..#.##.#..#..', '.##...####...##.', '.###.##..##.###.', '..####.##.####..', '...##.####.##...', '......####......', '.....##..##.....',
          '......#..#......', '.......##.......', '......#..#......', '................', '.......##.......')


def damask(x, y):
    r = ramp(('163c42', '1f5054', '2c6666', '3f7f7a', '5a9a90'), 11)
    on = DAMASK[y % 16][x % 16] == '#'
    return r[int(round(((0.72 if on else 0.40) + (nz(x, y, 319, 3, 6) - 0.5) * 0.10) * 10))]


def _over(ground, blots):
    img = lay(field(ground), blots)
    return img


_ROSES = _over(lambda x, y: 0.6 + (nz(x, y, 323, 5, 5) - 0.5) * 0.3, ramp(('e4cfc0', 'eedccc', 'f6e8da', 'fbf2e6'), 7))
rose(_ROSES, 3, 3, 3)
rose(_ROSES, 11, 11, 3)
put(_ROSES, [(12, 3), (4, 11)], ROSE[3]); put(_ROSES, [(13, 4), (5, 12), (11, 4), (3, 12)], LEAF[2])
_SPRIGS = _over(lambda x, y: 0.6 + (nz(x, y, 327, 5, 5) - 0.5) * 0.3, ramp(('ead39a', 'f0ddac', 'f6e8c2', 'fbf2d8'), 7))
for _a, _b in ((3, 3), (11, 11)):
    put(_SPRIGS, [(_a, _b), (_a, _b + 1), (_a, _b + 2)], '6f8f5c'); put(_SPRIGS, [(_a - 1, _b + 1), (_a + 1, _b + 2)], '93ae78')
    put(_SPRIGS, [(_a, _b - 1), (_a - 1, _b - 1), (_a + 1, _b), (_a - 1, _b)], '5f7fb0'); put(_SPRIGS, [(_a, _b - 2), (_a + 1, _b - 1)], '9ab4d8')
_STARS = _over(lambda x, y: 0.5 + (nz(x, y, 331, 6, 6) - 0.5) * 0.5, ramp(('2c3a68', '36477a', '42568c', '51679c'), 7))
for _a, _b, _c in ((3, 4, 1), (11, 12, 1), (12, 3, 0), (5, 11, 0), (9, 7, 0), (15, 9, 0), (1, 14, 0)):
    put(_STARS, [(_a, _b)], 'fbe7a6')
    if _c:
        put(_STARS, [(_a - 1, _b), (_a + 1, _b), (_a, _b - 1), (_a, _b + 1)], 'dcb75c')
PAPERS = {'stripes': stripes, 'tiles': delft, 'lattice': lattice, 'damask': damask, 'roses': lambda x, y: _ROSES.getpixel((x % 16, y % 16)), 'sprigs': lambda x, y: _SPRIGS.getpixel((x % 16, y % 16)),
          'stars': lambda x, y: _STARS.getpixel((x % 16, y % 16))}


def paper(k, part):
    f = PAPERS[k]
    img = Image.new('RGBA', (16, 16))
    white = wood_white(303)
    r = ramp(IVORY, 11)
    for y in range(16):
        for x in range(16):
            c = f(x, y)
            if part == 'low':
                # a panelled dado: a rail, a sunk panel, the skirting board
                if y < 4:
                    c = darker(c, 0.10) if y == 3 else c
                else:
                    c = white.getpixel((x, y))
                    if y == 4:
                        c = r[10]
                    elif y == 5:
                        c = r[7]
                    elif y == 6:
                        c = r[3]
                    elif 8 <= y <= 12:
                        e = x % 8
                        if e in (0,):
                            c = r[7]
                        elif y == 8 or e == 1:
                            c = r[4]
                        elif y == 12 or e == 7:
                            c = r[10]
                        else:
                            c = r[7]
                    elif y == 13:
                        c = r[9]
                    elif y == 15:
                        c = r[4]
            elif part == 'top':
                if y == 0:
                    c = r[8]
                elif y == 1:
                    c = r[10]
                elif y == 2:
                    c = r[6] if x % 4 < 2 else r[9]
                elif y == 3:
                    c = r[4]
                elif y == 4:
                    c = darker(c, 0.22)
                elif y == 5:
                    c = darker(c, 0.10)
            img.putpixel((x, y), c)
    return img


for _k in PAPERS:
    for _p in ('low', 'mid', 'top'):
        MADE[f'bed_doll_paper_{_k}_{_p}'] = ((lambda k=_k, p=_p: paper(k, p)), (f'paper_{_k}_{_p}',))


# ------------------------------------------------------------------ floors
@pic('floor_parquet')
def parquet():
    a, b = ramp(WOODS['honey'], 11), ramp(('94602c', 'ac7438', 'c08a4a', 'd2a062', 'e0b67e'), 11)
    def f(x, y):
        i = (x // 8 + y // 8) % 2
        u, v = (x % 8, y % 8) if i else (y % 8, x % 8)                       # u runs across the strips
        n = u // 2 + 4 * (x // 8) + 8 * (y // 8)
        t = 0.52 + (_hash(n, 3, 341) - 0.5) * 0.34 + (nz(x, y, 343, 6 if not i else 2, 2 if not i else 6) - 0.5) * 0.14
        if u % 2 == 1:
            t -= 0.10
        if v == 7:
            t -= 0.16
        return (b if n % 3 == 0 else a)[max(0, min(10, int(round(t * 10))))]
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), f(x, y))
    return img


@pic('floor_tiles')
def checks():
    w, b = ramp(('b8b0a6', 'd0c9be', 'e4ded3', 'f1ece3', 'faf7f0'), 11), ramp(('2a2830', '3a3842', '4c4a56', '60606c', '777784'), 11)
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            i = (x // 8 + y // 8) % 2
            v = 0.52 + (nz(x + y, y - x, 347, 3, 7) - 0.5) * 0.30
            if x % 8 == 0 or y % 8 == 0:
                v += 0.16
            if x % 8 == 7 or y % 8 == 7:
                v -= 0.20
            img.putpixel((x, y), (w if i else b)[max(0, min(10, int(round(v * 10))))])
    return img


@pic('floor_boards')
def narrow_boards():
    r = ramp(WOODS['pine'], 11)
    ends = (3, 11, 7, 14)
    def f(x, y):
        k = x // 4
        v = 0.56 + (_hash(k, 1 if y > ends[k] else 0, 349) - 0.5) * 0.30 + (nz(x, y, 351, 1.4, 9) - 0.5) * 0.22
        return v - 0.34 if x % 4 == 3 else v - 0.30 if y == ends[k] else v + 0.06 if x % 4 == 0 else v
    return lay(field(f), r)


@pic('ceiling')
def ceiling():
    r = ramp(('cfc4b2', 'ded5c5', 'ebe4d6', 'f5f0e5', 'fbf8f0'), 11)
    return lay(field(lambda x, y: 0.62 + (nz(x, y, 353, 5, 5) - 0.5) * 0.24), r)


# ------------------------------------------------------------------ carpets, in nine pieces
def carpet(k):
    g, f, e = {'red': (('5c1622', '7a2430', '983640'), ('caa050', 'e6c67c'), ('1f2c50', '33426c')), 'blue': (('22365e', '32497a', '466194'), ('d9cba6', 'f0e6c8'), ('7a2c38', '9c4450')),
               'green': (('1e4436', '2c5a46', '3e735a'), ('d8b264', 'f0d694'), ('6a2430', '8c3a44'))}[k]
    ground, line, band = ramp(g, 7), ramp(f, 5), ramp(e, 5)
    img = Image.new('RGBA', (48, 48))
    for y in range(48):
        for x in range(48):
            d = min(x, y, 47 - x, 47 - y)
            n = 1 if (x + y) % 2 else 0
            along = x if min(y, 47 - y) < min(x, 47 - x) else y
            if d == 0:
                c = line[1 + n]
            elif d <= 2:
                c = band[1 + n]
            elif d == 3:
                c = line[3]
            elif d <= 9:
                q = abs((along + 4) % 8 - 4) + abs(d - 6)
                c = line[2 + n] if q == 2 or q == 0 else band[3] if q < 2 else ground[1 + n]
            elif d == 10:
                c = line[3]
            else:
                u, v = x % 16, y % 16
                a, b = abs(u - 7.5), abs(v - 7.5)
                q = a + b
                c = line[2 + n] if 4.5 < q < 6 else band[2 + n] if q < 2 else line[1] if q < 3 else ground[3 + n] if (u + v) % 16 not in (0, 15) and (u - v) % 16 not in (0,) else ground[5]
            img.putpixel((x, y), c)
    # fringe at the two ends
    return [img.crop((i % 3 * 16, i // 3 * 16, i % 3 * 16 + 16, i // 3 * 16 + 16)) for i in range(9)]


for _k in ('red', 'blue', 'green'):
    _names = tuple(f'rug_{_k}_{i}' for i in range(9))
    for _n in _names:
        MADE['bed_doll_' + _n] = ((lambda k=_k: carpet(k)), _names)


# ------------------------------------------------------------------ what the furniture is made of
@pic('ivory')
def ivory():
    return wood_white()


@pic('ivory_dark')
def ivory_dark():
    return wood_white(307, 0.18)


def gilt(img, x0, y0, x1, y1):
    """A gold line round a panel, lit from above."""
    for x in range(x0, x1 + 1):
        put(img, [(x, y0)], GOLD[2]); put(img, [(x, y1)], GOLD[1])
    for y in range(y0, y1 + 1):
        put(img, [(x0, y)], GOLD[2]); put(img, [(x1, y)], GOLD[1])
    put(img, [(x0, y0), (x1, y0)], GOLD[3])
    return img


@pic('door')
def cupboard_door():
    # two little doors, each with a line and a rose; the knobs are gold
    img = wood_white(361)
    r = ramp(IVORY, 11)
    for x0 in (1, 9):
        gilt(img, x0, 2, x0 + 5, 11)
        rose(img, x0 + 2, 6)
    put(img, [(8, y) for y in range(1, 13)], r[4]); put(img, [(7, y) for y in range(1, 13)], r[9])
    put(img, [(6, 7), (9, 7)], GOLD[0]); put(img, [(6, 6), (9, 6)], GOLD[3])
    put(img, [(x, 13) for x in range(16)], r[4]); put(img, [(x, 0) for x in range(16)], r[3])
    return img


@pic('drawers')
def drawers():
    img = wood_white(363)
    r = ramp(IVORY, 11)
    for y0 in (1, 6, 11):
        gilt(img, 1, y0, 14, y0 + 3)
        put(img, [(7, y0 + 1), (8, y0 + 1)], GOLD[3]); put(img, [(7, y0 + 2), (8, y0 + 2)], GOLD[0])
        rose(img, 3, y0 + 1); rose(img, 11, y0 + 1)
        put(img, [(x, y0 + 4) for x in range(16)], r[4])
    return img


@pic('garland')
def garland():
    # a rail or a top board: a line of small flowers between two gold lines
    img = wood_white(365)
    for y in (0, 8):
        put(img, [(x, y) for x in range(16)], GOLD[2]); put(img, [(x, y + 7) for x in range(16)], GOLD[1])
        for x in (2, 10):
            rose(img, x, y + 3)
        put(img, [(5, y + 3), (6, y + 4), (7, y + 4), (8, y + 3), (13, y + 3), (14, y + 4), (15, y + 4), (0, y + 3)], LEAF[1])
        put(img, [(6, y + 3), (14, y + 3)], '8fa8cc')
    return img


def velvet(c, seed):
    r = ramp(c, 11)
    return lay(field(lambda x, y: 0.46 + (nz(x, y, seed, 4, 5) - 0.5) * 0.44 + (0.03 if (x + y) % 2 else 0.0)), r)


@pic('velvet')
def velvet_red():
    return velvet(('5a1222', '7a1e30', '9a3042', 'b84a58', 'd4707a'), 371)


@pic('velvet_tufts')
def velvet_tufts():
    img = velvet(('5a1222', '7a1e30', '9a3042', 'b84a58', 'd4707a'), 373)
    r = ramp(('5a1222', '7a1e30', '9a3042', 'b84a58', 'd4707a'), 11)
    for x, y in ((4, 3), (12, 3), (0, 7), (8, 7), (4, 11), (12, 11), (0, 15), (8, 15)):
        put(img, [(x, y)], r[0]); put(img, [((x + 1) % 16, y), (x, (y - 1) % 16)], r[2]); put(img, [((x - 1) % 16, (y + 1) % 16), ((x + 1) % 16, (y + 1) % 16)], r[9])
    return img


@pic('lace')
def lace():
    # a cloth that hangs over a table's edge: whole above, open work below
    w = ramp(('c9c4c0', 'dedad4', 'eeebe4', 'f8f6f0', 'ffffff'), 9)
    img = lay(field(lambda x, y: 0.66 + (nz(x, y, 377, 3, 3) - 0.5) * 0.26 + (0.04 if (x + y) % 2 else 0)), w)
    for y in range(4, 7):
        for x in range(16):
            u = x % 4
            hole = y == 4 and u in (1, 2) or y == 5 and u in (0, 3) and False or y == 6 and u in (0,)
            if hole:
                img.putpixel((x, y), CLEAR)
    for y in range(7, 16):
        for x in range(16):
            if y >= 8:
                img.putpixel((x, y), CLEAR)
            elif x % 4 == 0:
                img.putpixel((x, y), CLEAR)
    return img


@pic('linen')
def linen():
    w = ramp(('c9c4c0', 'dedad4', 'eeebe4', 'f8f6f0', 'ffffff'), 9)
    return lay(field(lambda x, y: 0.62 + (nz(x, y, 379, 4, 4) - 0.5) * 0.30 + (0.05 if (x + y) % 2 else 0)), w)


@pic('marble')
def marble():
    r = ramp(('b4aeb0', 'cbc6c6', 'dfdbd8', 'eeebe6', 'faf8f4'), 11)
    def f(x, y):
        v = 0.70 + (nz(x, y, 383, 6, 6) - 0.5) * 0.16
        q = abs((x + y * 0.6 + 3 * math.sin(y * 0.5)) % 16 - 7)
        return v - (0.30 if q < 0.7 else 0.14 if q < 1.5 else 0.0)
    return lay(field(f), r)


@pic('china')
def china():
    # white ware with a blue edge: plates, cups, a jug
    w = ramp(('b4bcc8', 'ccd3da', 'e4e8ea', 'f4f6f4', 'ffffff'), 11)
    img = lay(field(lambda x, y: 0.80 - 0.02 * (y % 8) + (nz(x, y, 387, 5, 5) - 0.5) * 0.10), w)
    put(img, [(x, 0) for x in range(16)] + [(x, 8) for x in range(16)], '5a7cac')
    put(img, [(x, y) for x in (2, 7, 11, 14) for y in (3, 11)], '88a4c8'); put(img, [(x, y) for x in (3, 8, 12) for y in (3, 11)], '5a7cac')
    return img


@pic('plate')
def plate():
    # a plate seen from above, 10 across, and beside it a smaller one of 6
    img = Image.new('RGBA', (16, 16), CLEAR)
    w = ramp(('b4bcc8', 'ccd3da', 'e4e8ea', 'f4f6f4', 'ffffff'), 11)
    for cx, cy, r in ((4.5, 4.5, 5.0), (12.5, 2.5, 3.0), (4.5, 12.5, 3.0)):
        for y in range(16):
            for x in range(16):
                q = math.hypot(x - cx, y - cy)
                if q <= r + 0.1:
                    c = rgb('5a7cac') if q > r - 0.9 else w[6] if q > r - 1.9 else w[9] if x + y < cx + cy else w[8]
                    img.putpixel((x, y), c)
    return img


@pic('tin_black')
def enamel():
    r = ramp(('17161d', '24232c', '32313c', '43434f', '5b5c69'), 11)
    return lay(field(lambda x, y: 0.46 + (nz(x, y, 389, 5, 7) - 0.5) * 0.24 + (0.12 if y == 0 else 0.0)), r)


def stove_front(lit):
    img = enamel()
    k = ramp(('17161d', '24232c', '32313c', '43434f', '5b5c69'), 11)
    gilt(img, 2, 5, 13, 11)
    for x in range(3, 13):
        for y in range(6, 11):
            put(img, [(x, y)], k[4])
    # the door has a small window of mica; there is a fire of paper behind it
    f = ('ffe9a0', 'ffc254', 'f28a2c', 'c44e1c') if lit else ('2c2a34', '26242e', '201e28', '1a1822')
    for y in range(7, 10):
        for x in range(5, 11):
            q = (abs(x - 7.5) * 0.7 + (9 - y)) * 0.75
            put(img, [(x, y)], f[min(3, int(q))])
    put(img, [(7, y) for y in range(7, 10)], k[1])
    put(img, [(12, 8)], GOLD[3])
    put(img, [(3, 2), (6, 2), (9, 2), (12, 2)], GOLD[2]); put(img, [(3, 3), (6, 3), (9, 3), (12, 3)], GOLD[0])
    put(img, [(x, 13) for x in range(2, 14)], k[2])
    return img


@pic('stove', 'stove_lit')
def stoves():
    return [stove_front(False), stove_front(True)]


@pic('stove_top')
def stove_top():
    img = enamel()
    k = ramp(('17161d', '24232c', '32313c', '43434f', '5b5c69'), 11)
    for cx, cy, r in ((4.5, 5.0, 3.0), (11.5, 5.0, 3.0), (8.0, 11.5, 2.4)):
        for y in range(16):
            for x in range(16):
                q = math.hypot(x - cx, y - cy)
                if q <= r:
                    put(img, [(x, y)], k[8] if q > r - 1 else k[3] if q > r - 2 else k[6])
    return img


@pic('basin')
def basin():
    # a sink seen from above: an enamelled bowl let into the board
    img = marble()
    w = ramp(('9fb0b8', 'bccad0', 'd8e2e4', 'eef4f4', 'ffffff'), 11)
    for y in range(3, 12):
        for x in range(2, 14):
            e = min(x - 2, 13 - x, y - 3, 11 - y)
            put(img, [(x, y)], w[9] if e == 0 else w[2 + min(3, e)] if y < 8 else w[5])
    put(img, [(7, 7), (8, 7)], '6b7a84'); put(img, [(7, 8), (8, 8)], '50606a')
    return img


def framed(inner):
    """A picture 14 by 14 in a gilt frame of one; around it nothing is painted."""
    img = Image.new('RGBA', (16, 16), rgb(GOLD[0]))
    for y in range(14):
        for x in range(14):
            img.putpixel((x + 1, y + 1), inner(x, y))
    for i in range(1, 15):
        put(img, [(i, 1), (1, i)], GOLD[3]); put(img, [(i, 14), (14, i)], GOLD[1])
    put(img, [(1, 1), (14, 14), (1, 14), (14, 1)], GOLD[2])
    return img


@pic('picture_0')
def portrait():
    bg, hair, skin, dress = ramp(('2a2030', '3c2c3e', '50394a'), 5), ramp(('5a2c1c', '7a4028', '9a5a38'), 5), ramp(('d8b09c', 'eccab6', 'f8e0d0', 'fff2e8'), 7), ramp(('8e2c3c', 'b8485a', 'd87280'), 5)
    rows = ('..............', '..............', '.....HHHH.....', '....HhhhhH....', '...HhssssHh...', '...hssssssh...', '...hs*ss*sh...', '...hssssssh...', '...hcsrrsch...', '....hssssh....', '.....qssq.....', '...ddwwwwdd...', '..ddddwwdddd..', '.ddddddddddd..')
    def f(x, y):
        c = rows[y][x]
        if c == 'H': return hair[3]
        if c == 'h': return hair[2] if x < 7 else hair[1]
        if c == 's': return skin[5] if x < 7 else skin[4]
        if c == 'q': return skin[2]
        if c == '*': return rgb('141018')
        if c == 'c': return rgb('f0a8a0')
        if c == 'r': return rgb('b83c48')
        if c == 'w': return rgb('f6f0e4')
        if c == 'd': return dress[3] if x < 7 else dress[2]
        return bg[min(4, int(1 + (13 - y) / 5 + (1 if 3 < x < 10 else 0)))]
    img = framed(f)
    put(img, [(6, 6), (9, 6)], 'fdf6ee')
    return img


@pic('picture_1')
def view():
    sky, hill, wood = ramp(('7fa6c0', 'a8c6d2', 'd4e2dc', 'f2ecd4'), 9), ramp(('5a7c4c', '7a9a5c', 'a0b878'), 5), ramp(('24442e', '35603c', '4c7a4c'), 5)
    def f(x, y):
        h = 7 + math.sin(x * 0.6) * 1.2
        if y > h + 2: return hill[3 - (x + y) % 2]
        if y > h - (2 if x in (2, 3, 4, 11, 12) else 0): return wood[1 + (x + y) % 3]
        return sky[min(8, y)]
    img = framed(f)
    put(img, [(8, 9), (9, 9), (8, 10), (9, 10)], 'f0e6d0'); put(img, [(7, 8), (8, 7), (9, 7), (10, 8), (8, 8), (9, 8)], 'b8485a'); put(img, [(9, 10)], '5a3424'); put(img, [(12, 3), (13, 3), (12, 4), (13, 4)], 'fbf2c8')
    return img


@pic('picture_2')
def ship():
    sky, sea = ramp(('4a5a86', '7a86a8', 'b8b4bc', 'e8d4b8'), 9), ramp(('1c3a54', '2c5470', '43708a', '6c98a8'), 7)
    img = framed(lambda x, y: sky[min(8, y)] if y < 9 else sea[2 + ((x + y * 2) % 5 == 0) * 3 + (y == 9)])
    put(img, [(8, y) for y in range(3, 10)], '3c2418'); put(img, [(x, 10) for x in range(5, 12)] + [(x, 11) for x in range(6, 11)], '5a3420')
    put(img, [(9, 4), (9, 5), (10, 5), (9, 6), (10, 6), (11, 6), (9, 7), (10, 7), (11, 7), (7, 5), (7, 6), (6, 6), (7, 7), (6, 7), (5, 7), (7, 8), (6, 8), (9, 8), (10, 8)], 'f6eedc')
    return img


@pic('picture_3')
def vase():
    bg = ramp(('3c3228', '54463a', '6c5a4a'), 5)
    img = framed(lambda x, y: bg[3 if y > 10 else 1 + (x + y > 13)])
    put(img, [(7, 11), (8, 11), (7, 12), (8, 12), (9, 11), (9, 12), (6, 11), (6, 12), (7, 10), (8, 10)], '88a4c8'); put(img, [(6, 11), (7, 11)], 'd4e0ec')
    for x, y, c in ((5, 5, ROSE[2]), (8, 3, 'f0cf5e'), (10, 5, ROSE[3]), (7, 7, 'f6eedc'), (9, 8, ROSE[1]), (4, 8, 'f0cf5e'), (11, 8, 'f6eedc')):
        put(img, [(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1)], c); put(img, [(x, y)], lighter(rgb(c) if isinstance(c, str) else c, 0.4))
    put(img, [(6, 6), (7, 5), (9, 6), (8, 6), (6, 9), (10, 7), (8, 9), (5, 7), (11, 7)], LEAF[1])
    return img


@pic('books')
def books():
    # painted backs, five to a shelf and not one of them a book
    img = Image.new('RGBA', (16, 16), rgb('2c1a10'))
    cs = ['red', 'green', 'blue', 'brown', 'purple', 'cyan', 'orange']
    for shelf, y0 in ((0, 1), (1, 9)):
        x, k = 1, shelf * 3
        while x < 15:
            w = (2, 3, 2, 2, 3)[k % 5]
            w = min(w, 15 - x)
            h = (6, 5, 6, 5, 6)[(k + shelf) % 5]
            r = ramp(DYES[cs[k % 7]], 7)
            for i in range(w):
                for y in range(y0 + 6 - h, y0 + 6):
                    put(img, [(x + i, y)], r[4 if i == 0 else 3 if i == 1 else 1])
            put(img, [(x + i, y0 + 7 - h) for i in range(w)], GOLD[2]); put(img, [(x + i, y0 + 4) for i in range(w)], GOLD[1])
            x += w; k += 1
        put(img, [(i, y0 + 6) for i in range(16)], WOODS['cherry'][3]); put(img, [(i, y0 + 7) for i in range(16)], WOODS['cherry'][1])
    put(img, [(0, y) for y in range(16)], WOODS['cherry'][3]); put(img, [(15, y) for y in range(16)], WOODS['cherry'][1]); put(img, [(i, 0) for i in range(16)], WOODS['cherry'][3])
    return img


@pic('keys')
def keys():
    # the front of a piano: a board with a gold line, the keys below
    img = Image.new('RGBA', (16, 16))
    r, w = ramp(WOODS['cherry'], 11), ramp(('c8bca8', 'e0d6c4', 'f4ecdc', 'fffaf0'), 7)
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), r[max(0, min(10, int(5 + (nz(x, y, 397, 7, 2) - 0.5) * 4)))])
    put(img, [(x, 1) for x in range(16)], GOLD[2]); put(img, [(x, 7) for x in range(16)], GOLD[1])
    for y in range(9, 13):
        for x in range(16):
            put(img, [(x, y)], w[5] if x % 2 == 0 else w[3])
    put(img, [(x, y) for x in (1, 3, 7, 9, 11, 15) for y in (9, 10)], '1c1a22')
    return img


@pic('dial')
def dial():
    # the face of the clock: its hands are painted, and it is always ten past ten, as it is in shop windows
    r = ramp(WOODS['cherry'], 11)
    img = lay(field(lambda x, y: 0.5 + (nz(x, y, 401, 2, 9) - 0.5) * 0.3), r)
    for y in range(16):
        for x in range(16):
            q = math.hypot(x - 7.5, y - 7.5)
            if q <= 4.6:
                put(img, [(x, y)], GOLD[2] if q > 3.8 else 'f8f2e2')
    put(img, [(7, 4), (8, 11), (4, 8), (11, 7)], '8a7a60')
    put(img, [(7, 7), (7, 8), (8, 7), (8, 8)], '2a2230'); put(img, [(6, 6), (5, 5), (9, 6), (10, 5), (9, 7)], '2a2230')
    return img


@pic('pendulum')
def pendulum():
    r = ramp(WOODS['cherry'], 11)
    img = lay(field(lambda x, y: 0.5 + (nz(x, y, 403, 2, 9) - 0.5) * 0.3), r)
    for y in range(1, 13):
        for x in range(5, 11):
            put(img, [(x, y)], '241420' if y < 12 else '1a0e16')
    put(img, [(7, y) for y in range(1, 8)], GOLD[1])
    put(img, [(6, 8), (7, 8), (8, 8), (6, 9), (7, 9), (8, 9), (7, 10)], GOLD[2]); put(img, [(6, 8)], GOLD[3])
    for y in range(1, 13):
        put(img, [(4, y)], GOLD[2]); put(img, [(11, y)], GOLD[1])
    return img


@pic('rolls')
def rolls():
    # bolts of cloth, end on: three rows, each its colour and its spiral
    img = Image.new('RGBA', (16, 16), rgb('33221c'))
    cs = ['pink', 'light_blue', 'yellow', 'lime', 'red', 'purple', 'cyan', 'white', 'orange']
    for j in range(3):
        for i in range(3):
            c = ramp(DYES[cs[(i * 2 + j * 4) % 9]], 7)
            cx, cy = 2.5 + i * 5 + (1 if j == 1 else 0), 2.5 + j * 5
            for y in range(16):
                for x in range(16):
                    dx = (x - cx + 8) % 16 - 8
                    q = math.hypot(dx, y - cy)
                    if q <= 2.75:
                        put(img, [(x, y)], c[5] if q > 2 and dx + y - cy < 0 else c[3] if q > 1.2 else c[1] if q > 0.6 else '4a3426')
    return img


@pic('hatbox')
def hatbox():
    a, b = ramp(DYES['pink'], 9), ramp(DYES['white'], 9)
    img = lay(field(lambda x, y: 0.6), a)
    for y in range(16):
        for x in range(16):
            c = (a if x % 4 < 2 else b)[6 if x % 4 in (0, 2) else 5]
            if y < 4: c = b[7 if y == 0 else 6 if y < 3 else 2]
            put(img, [(x, y)], c)
    put(img, [(x, 2) for x in range(16)], ROSE[1])
    return img


@pic('trunk')
def trunk():
    r = ramp(('4a2c1a', '6a4226', '8a5c36', 'a87848', 'c09460'), 11)
    img = lay(field(lambda x, y: 0.48 + (nz(x, y, 409, 6, 2) - 0.5) * 0.26 - (0.28 if y in (5, 10) else 0.0)), r)
    for x in (2, 3, 12, 13):
        put(img, [(x, y) for y in range(16)], 'b88a48' if x in (2, 12) else '8a6030')
    put(img, [(7, 4), (8, 4), (7, 5), (8, 5), (7, 6), (8, 6)], GOLD[2]); put(img, [(7, 6), (8, 6)], GOLD[0]); put(img, [(8, 5)], '2a1c10')
    put(img, [(x, 0) for x in range(16)], r[8])
    return img


@pic('mirror')
def mirror():
    r = ramp(('6f8a9c', '8fa8b6', 'b0c6ce', 'd2e2e4', 'f2faf8'), 11)
    def f(x, y):
        q = (x + y) % 22
        return 0.40 + 0.02 * (15 - y) + (0.34 if q in (8, 9, 10) else 0.18 if q == 12 else 0.0)
    return lay(field(f), r)


@pic('tub')
def tub():
    w = ramp(('a9b4bc', 'c6d0d4', 'e0e7e8', 'f2f6f4', 'ffffff'), 11)
    return lay(field(lambda x, y: 0.82 - 0.022 * y + (nz(x, y, 411, 6, 6) - 0.5) * 0.10), w)


@pic('quilt')
def quilt():
    a, b = ramp(('c47e8a', 'e0a0a6', 'eebcbe', 'f8d8d6'), 9), ramp(('cbbfac', 'e8decd', 'f7f0e2', 'fffaf0'), 9)
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            i = (x // 4 + y // 4) % 2
            u, v = x % 4, y % 4
            c = (a if i else b)[6 if u == 0 or v == 0 else 3 if u == 3 or v == 3 else 5]
            put(img, [(x, y)], c)
    return img


@pic('tiny', 'tiny_lit')
def tiny():
    # the front of a doll's house that stands in a doll's house
    out = []
    for lit in (False, True):
        img = lay(field(lambda x, y: 0.6 + (nz(x, y, 419, 4, 4) - 0.5) * 0.2), ramp(DYES['pink'], 9))
        g = 'ffe9a0' if lit else '4a4258'
        for y in (3, 8):
            for x in (2, 11):
                put(img, [(x + a, y + b) for a in range(3) for b in range(3)], 'f7f0e2'); put(img, [(x, y), (x + 2, y), (x, y + 2), (x + 2, y + 2), (x + 1, y), (x + 1, y + 2)], g); put(img, [(x + 1, y + 1)], 'f7f0e2')
        put(img, [(x, y) for x in (6, 7, 8, 9) for y in range(9, 14)], '408e90'); put(img, [(x, 8) for x in range(6, 10)], 'f7f0e2'); put(img, [(5, y) for y in range(8, 14)] + [(10, y) for y in range(8, 14)], 'f7f0e2')
        put(img, [(9, 11)], GOLD[3]); put(img, [(7, 4), (8, 4), (7, 5), (8, 5)], g)
        put(img, [(x, 0) for x in range(16)] + [(x, 7) for x in range(16)], 'f7f0e2'); put(img, [(x, 14) for x in range(16)] + [(x, 15) for x in range(16)], '8cbc58')
        out.append(img)
    return out


@pic('buttons')
def button_card():
    # a card with buttons sewn on it, three rows, all colours but one
    img = lay(field(lambda x, y: 0.6 + (nz(x, y, 421, 5, 5) - 0.5) * 0.3), ramp(('c8b48c', 'dcca a4'.replace(' ', ''), 'ece0c0', 'f6eed8'), 9))
    cs = ['red', 'light_blue', 'yellow', 'green', 'white', 'purple', 'orange', 'pink', 'blue']
    for i in range(9):
        c = ramp(DYES[cs[i]], 7)
        x, y = 2 + i % 3 * 5, 2 + i // 3 * 5
        put(img, [(x, y), (x + 1, y - 1 + 1), (x + 1, y), (x, y + 1), (x + 1, y + 1), (x + 2, y), (x + 2, y + 1), (x, y - 1), (x + 1, y - 1), (x - 1 + 0, y), (x - 1, y + 1), (x, y + 2), (x + 1, y + 2)], c[4])
        put(img, [(x, y - 1), (x - 1, y)], c[6]); put(img, [(x + 2, y + 1), (x + 1, y + 2)], c[1]); put(img, [(x, y), (x + 1, y + 1)], '2c2430')
    return img


@pic('rail')
def rail():
    # white spindles under a hand rail
    img = Image.new('RGBA', (16, 16), CLEAR)
    r = ramp(IVORY, 11)
    for x in range(16):
        put(img, [(x, 1)], r[9]); put(img, [(x, 2)], r[6]); put(img, [(x, 14)], r[8]); put(img, [(x, 15)], r[4])
    for x in (1, 5, 9, 13):
        for y in range(3, 14):
            fat = y in (6, 7, 8, 11)
            put(img, [(x, y)], r[8]); put(img, [(x + 1, y)], r[5])
            if fat:
                put(img, [(x - 1, y)], r[9])
    return img


@pic('ladder')
def ladder():
    img = Image.new('RGBA', (16, 16), CLEAR)
    r = ramp(WOODS['pine'], 11)
    for y in range(16):
        for x, t in ((2, 8), (3, 5), (12, 8), (13, 5)):
            put(img, [(x, y)], r[t])
    for y in (1, 5, 9, 13):
        put(img, [(x, y) for x in range(2, 14)], r[7]); put(img, [(x, y + 1) for x in range(2, 14)], r[3])
    return img


def bloom(cols, seed):
    """What grows out of a window box or a pot: leaves below, a head or two of flowers above."""
    img = Image.new('RGBA', (16, 16), CLEAR)
    g = ramp(('2f5a3c', '4a7c50', '74a068', 'a0c088'), 7)
    for k in range(7):
        x = 1 + k * 2 + int(_hash(k, 1, seed) * 2)
        top = 4 + int(_hash(k, 2, seed) * 5)
        for y in range(top, 16):
            put(img, [(x + (1 if (y + k) % 7 == 0 else 0), y)], g[2 + (y + k) % 3])
        for y in range(top + 2, 15, 3):
            put(img, [(x - 1, y), (x + 1, y - 1)], g[4 if (k + y) % 2 else 3])
    for k in range(5):
        x, y = 1 + k * 3, 2 + int(_hash(k, 5, seed) * 5)
        c = ramp(DYES[cols[k % len(cols)]], 7)
        put(img, [(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1), (x + 2, y + 1), (x + 1, y + 2)], c[4]); put(img, [(x, y)], c[6]); put(img, [(x + 1, y + 2)], c[1]); put(img, [(x + 1, y + 1)], 'f0cf5e')
    return img


@pic('flowers_0', 'flowers_1', 'flowers_2', 'plant')
def flowers():
    return [bloom(('red', 'white'), 431), bloom(('yellow', 'orange'), 433), bloom(('pink', 'light_blue'), 437), bloom(('white', 'pink', 'light_blue'), 439)]


@pic('glass_shade', 'glass_shade_lit')
def glass_shade():
    out = []
    for lit in (False, True):
        r = ramp(('c98a3c', 'eeb860', 'ffdc94', 'fff2c8', 'fffdf0') if lit else ('a07a86', 'c49ca2', 'ddbcbc', 'eed8d4', 'f8ecea'), 11)
        img = lay(field(lambda x, y: 0.56 + (0.16 if x % 4 == 1 else -0.12 if x % 4 == 3 else 0.0) + (0.10 if lit and y > 6 else 0.0)), r)
        put(img, [(x, 0) for x in range(16)], GOLD[2])
        out.append(img)
    return out


@pic('candle', 'candle_lit')
def candle():
    # wax, and in the upper corner a flame of two by four
    out = []
    for lit in (False, True):
        img = lay(field(lambda x, y: 0.7 - 0.03 * (x % 4)), ramp(('d8ccae', 'ece2c8', 'f8f2e0', 'fffdf4'), 7))
        for x in range(8, 16):
            for y in range(8):
                img.putpixel((x, y), CLEAR)
        if lit:
            put(img, [(8, 3), (9, 3), (8, 4), (9, 4)], 'ffd25c'); put(img, [(8, 2), (9, 2)], 'ffe9a0'); put(img, [(8, 1), (9, 0)], 'fff6d8'); put(img, [(8, 5), (9, 5)], 'f28a2c')
        else:
            put(img, [(8, 4), (8, 5)], '2a2430')
        out.append(img)
    return out


@pic('hearth', 'hearth_lit')
def hearth():
    # logs and a fire cut out of paper, behind a brass bar
    out = []
    for lit in (False, True):
        img = lay(field(lambda x, y: 0.4 + (nz(x, y, 443, 5, 5) - 0.5) * 0.5), ramp(('140e12', '221820', '34262c'), 5))
        for k, (x, h, c) in enumerate(((2, 6, 2), (5, 9, 1), (8, 7, 2), (10, 10, 1), (13, 6, 2), (4, 5, 0), (7, 5, 0), (11, 5, 0))):
            col = ('ffe49a', 'fbae3e', 'e4641e')[c] if lit else ('6a5a54', '5a4a48', '4a3c40')[c]
            for i in range(h):
                w = 1 if i > h * 0.6 else 2
                put(img, [(x + j, 13 - i) for j in range(-w + 1, w)], col)
        put(img, [(x, 13) for x in range(1, 15)] + [(x, 14) for x in range(2, 14)], '5a3420'); put(img, [(x, 12) for x in range(3, 8)], '7a4a2c')
        put(img, [(x, 10) for x in range(16)], GOLD[2]); put(img, [(x, 11) for x in range(16)], GOLD[0])
        out.append(img)
    return out


@pic('toy_blocks')
def toy_blocks():
    # the sides of building blocks: four of eight by eight, a letter on each
    img = Image.new('RGBA', (16, 16))
    for i, (c, rows) in enumerate((('red', ('.##.', '#..#', '####', '#..#')), ('blue', ('###.', '#.#.', '#..#', '###.')), ('green', ('.##.', '#...', '#..#', '.##.')), ('yellow', ('#..#', '.##.', '.##.', '#..#')))):
        r = ramp(DYES[c], 7)
        x0, y0 = i % 2 * 8, i // 2 * 8
        for y in range(8):
            for x in range(8):
                e = min(x, y, 7 - x, 7 - y)
                put(img, [(x0 + x, y0 + y)], r[4 if x == 0 or y == 0 else 1] if e == 0 else 'f4ecdc')
        for y, row in enumerate(rows):
            for x, q in enumerate(row):
                if q == '#':
                    put(img, [(x0 + 2 + x, y0 + 2 + y)], r[2])
    return img


@pic('cake')
def cake():
    # icing above, sponge and jam at the side
    img = Image.new('RGBA', (16, 16), rgb('fbf0ea'))
    for y in range(8, 16):
        for x in range(16):
            put(img, [(x, y)], ('f8e4dc', 'f0a6ac', 'e6c48a', 'd8b070', 'c44858', 'e6c48a', 'd8b070', 'b88a4c')[y - 8])
    put(img, [(x, 9) for x in range(1, 16, 4)] + [(x, 10) for x in range(1, 16, 4)], 'f8e4dc')
    for x, y in ((2, 2), (6, 1), (5, 5), (1, 6)):
        put(img, [(x, y)], 'c43c48'); put(img, [(x, y + 1)], '9c2c38')
    return img


@pic('roast')
def roast():
    r = ramp(('6a3416', '8e4c20', 'b26a30', 'd08c48', 'e8b070'), 11)
    return lay(field(lambda x, y: 0.62 - 0.03 * y + (nz(x, y, 449, 4, 4) - 0.5) * 0.36), r)


@pic('step')
def step():
    # the tread: white wood, a red runner down its middle with a gold edge
    img = wood_white(451)
    for y in range(16):
        for x in range(3, 13):
            c = GOLD[2] if x in (3, 12) else ('983640', '7a2430')[(x + y) % 2]
            put(img, [(x, y)], c)
    return img


@pic('sew')
def machine():
    # black japan with gold scrolls
    img = enamel()
    put(img, [(2, 3), (3, 2), (4, 3), (5, 4), (6, 3), (7, 2), (8, 3), (9, 4), (10, 3), (11, 2), (12, 3), (3, 4), (11, 4), (7, 4)], GOLD[2])
    put(img, [(2, 11), (3, 10), (4, 11), (5, 12), (6, 11), (7, 10), (8, 11)], GOLD[1])
    return img


@pic('spools')
def spools():
    # thread on reels, side on: four colours, each four wide
    img = Image.new('RGBA', (16, 16), rgb('c49a64'))
    for i, c in enumerate(('red', 'light_blue', 'yellow', 'green')):
        r = ramp(DYES[c], 9)
        for y in range(1, 5):
            for x in range(4):
                put(img, [(i * 4 + x, y)], r[(6, 5, 4, 2)[x] - (y % 2)])
                put(img, [(i * 4 + x, y + 8)], ramp(DYES[('pink', 'purple', 'white', 'orange')[i]], 9)[(6, 5, 4, 2)[x] - (y % 2)])
    return img


@pic('jars')
def jars():
    img = Image.new('RGBA', (16, 16))
    for i, c in enumerate((('b8485a', 'd87280'), ('dcaa4c', 'f2cf7c'), ('4a7c50', '74a068'), ('7660a2', 'b8a4d4'))):
        for y in range(16):
            for x in range(4):
                put(img, [(i * 4 + x, y)], 'e8decd' if y < 2 else 'cbbfac' if y == 2 else c[1] if x == 0 else c[0])
        put(img, [(i * 4 + 1, 4), (i * 4 + 2, 4), (i * 4 + 1, 5), (i * 4 + 2, 5)], 'f7f0e2')
    return img


@pic('form')
def form():
    # the dummy a dress is fitted on: linen, with seams
    r = ramp(('a8906c', 'c4ac86', 'dcc8a2', 'ecdcbe', 'f8eed8'), 11)
    img = lay(field(lambda x, y: 0.62 - 0.02 * y + (nz(x, y, 457, 4, 5) - 0.5) * 0.2), r)
    for x in (2, 7, 12):
        put(img, [(x, y) for y in range(16)], r[3])
    return img


@pic('umbrella')
def umbrella():
    r = ramp(DYES['green'], 9)
    return lay(field(lambda x, y: 0.5 + (0.2 if x % 3 == 0 else -0.16 if x % 3 == 2 else 0.0)), r)


def main(argv):
    done, n = set(), 0
    for name in MADE:
        if argv and not any(a in name for a in argv):
            continue
        f, group = MADE[name]
        if group in done:
            continue
        done.add(group)
        r = f()
        for k, img in zip(group, r if isinstance(r, list) else [r]):
            save(img, 'block/bed_doll_' + k + '.png')
            n += 1
    print(n, 'pictures of the doll\'s house')


if __name__ == '__main__':
    main(sys.argv[1:])
