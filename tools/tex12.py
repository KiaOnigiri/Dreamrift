"""The third pass over the blocks: every block of the mod laid again of stuff.py's stone, boards, bark, cloth and metal — more tones, closer together,
in clean patches, lit from above and to the left. What is worked by hand on them is drawn over with tone.py. Run after the older tex*.py:
python3 tools/tex12.py [names]"""
import sys, os, math, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from tone import (M, Part as P, draw, blend, at, step, tones, lab, ball, rod, sheet, level, facets, fade, glow, both, puff)
from skin import _hash
from stuff import (B, N, CLEAR, nz, even, ranked, tidy, paint, ramp_of, stone_tones, stone, lumps_tones, bricks_tones, planks_tones, bark_tones,
                   leaves_tones, wool_tones, slab, beam, shadow, rivet, stamp)

MADE = {}
TEX = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures')


def block(*names):
    """A painter of one block picture or several: it returns a picture, or as many as it has names."""
    def deco(f):
        for n in names or (f.__name__,):
            MADE[n] = (f, names or (f.__name__,))
        return f
    return deco


def picture(name):
    f, names = MADE[name]
    r = f()
    return r[names.index(name)] if len(names) > 1 else r


def blank(w=N, h=N):
    return Image.new('RGBA', (w, h), CLEAR)


def over(base, top, x=0, y=0):
    out = base.copy()
    out.alpha_composite(top, (x, y))
    return out


def put(img, stuff, pts):
    r = ramp_of(stuff)
    for x, y, t in pts:
        img.putpixel((x, y), r[t])
    return img


def digits(ramps, rows, alpha=255):
    """Tones by hand: a digit is a tone of the ramp under which the row stands; ramps: one ramp, or letter -> (ramp, tone) for the letters."""
    base, pal = ramps if isinstance(ramps, tuple) else (ramps, {})
    r = ramp_of(base)
    rows = rows.strip('\n').split('\n')
    img = blank(len(rows[0]), len(rows))
    for y, row in enumerate(rows):
        if len(row) != len(rows[0]):
            raise SystemExit('row %d: %r' % (y, row))
        for x, ch in enumerate(row):
            if ch.isdigit():
                c = r[min(len(r) - 1, int(ch))]
                img.putpixel((x, y), (c[0], c[1], c[2], alpha))
            elif ch != '.':
                c = pal[ch]
                img.putpixel((x, y), c if len(c) == 4 else ramp_of(c[0])[c[1]])
    return img


# ------------------------------------------------------------------ the ground of a dream
DREAM_SEEDS = (11, 37, 52)


def dreamstone_(k=0, ramp='dreamstone'):
    return stone(ramp, DREAM_SEEDS[k], shares=(4, 13, 30, 32, 16, 5), chips=5)


@block('dreamstone', 'false_floor')
def dreamstone():
    # a false floor is not to be told from the stone
    return dreamstone_(0), dreamstone_(0)


@block()
def dreamstone_1():
    return dreamstone_(1)


@block()
def dreamstone_2():
    return dreamstone_(2)


@block()
def gnawed_dreamstone():
    # the same stone gone dull, with bites out of it: deep under the upper lip, light on the lower one
    img = dreamstone_(0, 'dreamstone_dark')
    hole = tones('1c1434', '261c42', '342956', '463a6e', n=5)
    dark = B['dreamstone_dark']
    for bx, by, rx, ry in ((3.5, 2.0, 2.9, 2.2), (11.0, 7.5, 3.4, 2.6), (15.6, 13.6, 2.2, 1.8), (5.0, 12.4, 2.5, 1.9)):
        for y in range(N):
            for x in range(N):
                dx, dy = (x - bx + 8) % N - 8, (y - by + 8) % N - 8
                d = math.hypot(dx / rx, dy / ry)
                if d < 1.0:
                    v = 0.10 + (dy / ry + 1) / 2 * 0.62 + (dx / rx) * 0.12
                    img.putpixel((x, y), step(hole, v))
                elif d < 1.45 and dy > 0.4:
                    img.putpixel((x, y), dark[6 if dx < 0.5 else 5])
                elif d < 1.35 and dy < -0.4:
                    img.putpixel((x, y), dark[2])
    return img


def ore(base, ramp, shapes):
    """As ores lie: pieces set in the stone, lit on the upper left, a dark line of the stone below and to the right, a light one above."""
    img = base
    d = B['dreamstone']
    r = ramp_of(ramp)
    cells = {}
    for (cx, cy, shape) in shapes:
        for j, row in enumerate(shape):
            for i, ch in enumerate(row):
                if ch != '.':
                    cells[(cx + i) % N, (cy + j) % N] = int(ch)
    for (x, y) in cells:
        for dx, dy, t in ((1, 0, 1), (0, 1, 0), (1, 1, 1), (-1, 0, 4), (0, -1, 5)):
            q = ((x + dx) % N, (y + dy) % N)
            if q not in cells and (t < 2 or _hash(q[0], q[1], 9) < 0.55):
                if t >= 2 and any(((q[0] - ax) % N, (q[1] - ay) % N) in cells for ax, ay in ((1, 0), (0, 1), (1, 1))):
                    continue
                img.putpixel(q, d[t])
    for p, t in cells.items():
        img.putpixel(p, r[t])
    return img


@block()
def dream_lode():
    return ore(dreamstone_(0), 'gold', [(1, 1, ['.65.', '7653', '.432']), (9, 2, ['75', '53']), (12, 6, ['.76', '6542', '431.']), (4, 7, ['.76.', '7654', '5432', '.32.']),
                                        (0, 11, ['64', '42']), (9, 11, ['.75', '7643', '432.']), (13, 13, ['64', '32'])])


@block()
def onirite_ore():
    return ore(dreamstone_(1), 'teal', [(2, 1, ['.7', '75', '64', '53', '42']), (6, 3, ['7', '5', '3']), (11, 0, ['7.', '65', '54', '.3']), (13, 7, ['.7', '75', '64', '53']),
                                        (8, 8, ['.7.', '765', '654', '543', '.32']), (3, 10, ['7.', '65', '53', '4.']), (0, 8, ['6', '4'])])


@block()
def cloud_wool():
    return paint(wool_tones(5), B['wool'])


@block()
def cloud_wool_1():
    return paint(wool_tones(17), B['wool'])


# ------------------------------------------------------------------ sleep wood
def planks_(ramp='planks', seed=7, **kw):
    return paint(planks_tones(seed, **kw), ramp_of(ramp))


@block()
def sleep_planks():
    return planks_()


@block()
def sleep_log():
    img = paint(bark_tones(31), B['bark'])
    # beads of resin that ran down a little
    for x, y in ((5, 3), (12, 10)):
        put(img, 'gold', [(x, y, 5), (x, y + 1, 6), (x, y + 2, 4), (x + 1, y + 1, 3), (x + 1, y + 2, 2)])
        put(img, 'bark', [(x, y + 3, 1), (x - 1, y + 1, 0)])
    return img


@block()
def sleep_log_top():
    # the rings, squared by the block as the game draws them, but none quite whole
    bark, ring = B['bark'], B['heart']
    img = blank()
    for y in range(N):
        for x in range(N):
            e = min(x, y, 15 - x, 15 - y)
            if e == 0:
                img.putpixel((x, y), bark[3 + (1 if _hash(x + y, 1, 3) > 0.6 else 0) - (2 if _hash(x, y, 4) < 0.3 else 0)])
                continue
            dx, dy = abs(x - 7.5), abs(y - 7.5)
            r = max(dx, dy) * 0.72 + math.hypot(dx, dy) * 0.28
            k = int(r + 0.25)
            v = (1.0, 1.4, 3.4, 2.0, 4.0, 2.4, 4.4, 1.6, 0.6)[min(8, k)]
            v += (0.4 if x + y < 15 else -0.3) + (_hash((x + y) // 3, (x - y) // 3, 12) - 0.5) * 1.0
            img.putpixel((x, y), ring[max(0, min(5, int(v + 0.5)))])
    put(img, 'gold', [(7, 7, 5), (8, 7, 4), (7, 8, 4), (8, 8, 2)])
    return img


@block()
def sleep_leaves():
    img = paint(leaves_tones(71, holes=0.13), B['leaf'])
    for x, y in ((3, 5), (12, 11)):
        put(img, 'gold', [(x, y, 6), (x + 1, y, 4), (x, y + 1, 3)])
    return img


@block()
def sleep_sapling():
    pal = {'a': ('bark', 1), 'b': ('bark', 3), 'c': ('bark', 5), 'g': ('gold', 6), 'h': ('gold', 4)}
    return digits(('leaf', pal), '''
................
......124.......
.....24653......
....2465531.....
....3564421.....
....24g432......
.....23h1..12...
.22...bc..2453..
2464..bc.246431.
356431bcb135421.
.24421bcba.221..
..12.abca.......
......bca.......
......bc........
......bca.......
.....abcba......
''')


@block()
def sleep_grass():
    blade = tones('242a74', '33449c', '4a64c0', '6a8cdc', '92b6f0', 'c0dcfa', 'eaf8fe', n=8)
    img = blank()
    # single blades of different heights, dark at the root, light at the tip, some leaning; the ones behind are drawn first and darker
    back = [(2, 8, 0), (8, 6, 0), (11, 8, -1), (15, 10, 0)]
    front = [(1, 9, -1), (3, 5, 0), (4, 11, 1), (6, 3, 0), (9, 11, 0), (10, 4, 1), (13, 2, 0), (14, 11, 1)]
    for stems, dim in ((back, 2), (front, 0)):
        for x0, top_, lean in stems:
            n = 16 - top_
            for i in range(n):
                y = 15 - i
                x = x0 + (lean if i > n * 0.62 else 0)
                t = 0.4 + i / max(1, n - 1) * 6.4 - dim
                img.putpixel((max(0, min(15, x)), y), blade[max(0, min(7, int(t + 0.5)))])
    # a bell of light on two of them
    put(img, 'gold', [(13, 1, 6), (13, 2, 5), (12, 2, 3), (6, 2, 6), (6, 3, 4), (7, 3, 3)])
    return img


# ------------------------------------------------------------------ glass, glaze and water
def pane(frame, fill, sheen, moon, moon2):
    img = blank()
    for y in range(N):
        for x in range(N):
            if x in (0, 15) or y in (0, 15):
                v = 5.4 - (x + y) / 30 * 4.6
                if (x == 0 and y == 15) or (x == 15 and y == 0):
                    v = 3
                img.putpixel((x, y), frame[max(0, min(5, int(v + 0.5)))])
            else:
                img.putpixel((x, y), fill)
    for (x, y) in ((2, 5), (3, 4), (4, 3), (5, 2)):
        img.putpixel((x, y), sheen[0])
    for (x, y) in ((3, 6), (4, 5), (2, 7)):
        img.putpixel((x, y), sheen[1])
    # the sickle of the moon in one corner is its own
    for (x, y) in ((11, 9), (12, 10), (12, 11)):
        img.putpixel((x, y), moon)
    for (x, y) in ((11, 12), (10, 12)):
        img.putpixel((x, y), moon2)
    return img


@block()
def moon_glass():
    return pane(tones('8a9cd6', 'a6b8e6', 'c4d2f2', 'e0e8fa', 'ffffff', n=6), rgb('c8d8fa', 46), (rgb('ffffff', 215), rgb('eef4ff', 170)), rgb('fff6c8', 240), rgb('f0d890', 225))


@block()
def moon_glass_dark():
    return pane(tones('161c34', '1e2744', '2a3556', '3a486c', '4e5e88', n=6), rgb('1c2644', 218), (rgb('5a6c98', 235), rgb('42527c', 230)), rgb('97a2c6', 240), rgb('6f7ba4', 235))


def glaze(ramp, alpha, seed):
    """What the paths of a dream are laid of: slow bands of light on the slant, broken at the edges, that run on from block to block."""
    v = [[0.0] * N for _ in range(N)]
    for y in range(N):
        for x in range(N):
            u, w = (x + y) % 16, (x - y) % 16
            v[y][x] = 0.60 * (0.5 + 0.5 * math.sin(u * math.pi / 8 + 0.6)) + 0.42 * nz(u, w, seed, 2.7, 8) + 0.10 * nz(x, y, seed + 3, 2, 2)
    t = tidy(ranked(v, (7, 18, 28, 26, 15, 6)), 0.0, seed)
    img = paint(t, ramp, alpha)
    return img


@block()
def dream_glaze():
    img = glaze(tones('dc9a34', 'eab044', 'f4c457', 'fbd76e', 'fee58c', 'fff2b4', n=6), 205, 61)
    for x, y in ((4, 11), (12, 4)):
        img.putpixel((x, y), (255, 255, 255, 255))
        img.putpixel((x + 1, y), rgb('fff6c8', 230))
    return img


@block()
def hidden_glaze():
    img = glaze(tones('93a4d0', 'a4b5de', 'b6c6ea', 'c8d6f3', 'dae5fa', 'eef4ff', n=6), 175, 67)
    for x, y in ((9, 3), (3, 12)):
        img.putpixel((x, y), (255, 255, 255, 255))
        img.putpixel((x, y + 1), rgb('f2f6ff', 210))
    return img


@block()
def moon_bridge():
    # a plank of moonlight: silver at the edges, deepest along the middle of each half, with streaks that run the length of it
    band = tones('90a4de', 'a6b8ea', 'bdcdf4', 'd4e0fa', 'e8effe', 'ffffff', n=7)
    img = blank()
    row = (6, 4, 3, 2, 2, 3, 4, 5, 5, 4, 3, 2, 2, 3, 4, 6)
    for y in range(N):
        for x in range(N):
            off = int(_hash(y, 1, 5) * 16)
            g = _hash(((x + off) % 16) // 4, y, 9)
            t = row[y] + (0 if y in (0, 15) else -1 if g < 0.22 else 1 if g > 0.80 else 0)
            c = band[max(0, min(6, t))]
            a = 240 if y in (0, 15) else 150 + max(0, min(6, t)) * 13
            img.putpixel((x, y), (c[0], c[1], c[2], a))
    for x, y in ((3, 5), (11, 10), (13, 3)):
        img.putpixel((x, y), (255, 255, 255, 255))
    return img


def water(ramp, seed, stars, moon, shares):
    """Still water with the sky in it, eight frames: broad ripples drift across it; a light line rides the back of each; the stars in it wink."""
    F = 8
    img = Image.new('RGBA', (N, N * F), CLEAR)
    for f in range(F):
        v = [[nz(x + f * 2, y, seed, 5.4, 2.7) * 0.55 + nz(x + 16 - f * 2, y + 5, seed + 1, 4, 2) * 0.45 for x in range(N)] for y in range(N)]
        t = tidy(ranked(v, shares), 0.0, seed)
        for y in range(N):
            for x in range(N):
                img.putpixel((x, y + f * N), ramp[t[y][x]])
        if moon:
            for (x, y, c) in ((6, 3, 'fff6c8'), (7, 3, 'fffbe4'), (5, 4, 'fff6c8'), (5, 5, 'fdeeb0'), (6, 6, 'fbe69a'), (7, 6, 'f6da88')):
                xx = (x + (1 if (y + f) % 4 == 0 else 0)) % N                    # the moon in it, broken by the ripples
                img.putpixel((xx, y + f * N), rgb(c))
        for k in range(stars):
            x, y = int(_hash(k, 1, seed + 3) * N), int(_hash(k, 2, seed + 3) * N)
            on = (f + k * 3) % F
            if on < 4:
                img.putpixel((x, y + f * N), (255, 255, 255, 255) if on in (1, 2) else ramp[-1])
    return img


@block()
def moon_water():
    return water(tones('9bb0e4', 'a8bbea', 'b6c7f1', 'c4d4f7', 'd4e0fb', 'e8f0ff', n=6), 81, 2, True, (8, 20, 28, 24, 14, 6))


@block()
def mirror_water():
    return water(tones('131c4a', '172356', '1c2b64', '233572', '2c4080', '3c5592', n=6), 87, 5, False, (9, 22, 28, 23, 13, 5))


# ------------------------------------------------------------------ seams between dreams
@block()
def dream_gap():
    # where something is missing: hardly there, a hem of gold thread round it and one stitch drawn across
    img = blank()
    for y in range(N):
        for x in range(N):
            e = min(x, y, 15 - x, 15 - y)
            c = blend(rgb('c9b8f4'), rgb('f3e6b8'), min(1.0, (x + y) / 30))
            img.putpixel((x, y), (c[0], c[1], c[2], 30 + max(0, 5 - e) * 9))
    g = B['gold']
    for i in range(N):
        on = i % 4 < 2
        for (x, y, t) in ((i, 0, 6), (0, 15 - i, 6), (15 - i, 15, 4), (15, i, 4)):
            if on:
                c = g[t if i % 4 == 0 else t - 1]
                img.putpixel((x, y), (c[0], c[1], c[2], 235))
    for k in range(3, 13):
        if k % 3 != 2:
            c = g[5 if k % 3 == 0 else 4]
            img.putpixel((k, k), (c[0], c[1], c[2], 165))
    return img


CLOTH = {'v': tones('42317e', '513e94', '624ea8', '7561bb', '8a77cc', n=5), 'b': tones('35528c', '43659f', '5279b0', '658fc2', '7ca6d2', n=5),
         'r': tones('6e3a7c', '814a8e', '965ca2', 'aa70b4', 'bf88c6', n=5)}


def weave(x, y, ramp, slant=False):
    """Plain cloth: threads over and under, hardly to be seen."""
    over_ = ((x // 2) + y) % 2 == 0 if not slant else (x + y) % 3 != 0
    v = 2.4 if over_ else 1.5
    v += (_hash(x // 2, y, 21) - 0.5) * 1.6
    return ramp[max(0, min(4, int(v + 0.5)))]


@block()
def memory_seam():
    # three cloths sewn edge to edge with gold
    img = blank()
    for y in range(N):
        for x in range(N):
            k = 'v' if x < 6 else 'b' if y < 9 else 'r'
            img.putpixel((x, y), weave(x, y, CLOTH[k], k == 'v'))
    g = B['gold']
    for y in range(N):                                                      # the long seam: stitches across it, the cloth drawn down on both sides
        shadow(img, 4, y, 1, 1, 0.28); shadow(img, 7, y, 1, 1, 0.40)
        t = y % 4
        img.putpixel((5, y), g[(6, 4, 1, 1)[t]] if t < 2 else blend(CLOTH['v'][0], rgb('140c28'), 0.4))
        img.putpixel((6, y), g[(1, 1, 5, 3)[t]] if t >= 2 else blend(CLOTH['b'][0], rgb('140c28'), 0.4))
    for x in range(7, N):
        shadow(img, x, 8, 1, 1, 0.26); shadow(img, x, 11, 1, 1, 0.36)
        t = x % 4
        img.putpixel((x, 9), g[(6, 4)[t]] if t < 2 else blend(CLOTH['b'][0], rgb('140c28'), 0.4))
        img.putpixel((x, 10), g[(5, 3)[t - 2]] if t >= 2 else blend(CLOTH['r'][0], rgb('140c28'), 0.4))
    return img


@block()
def memory_thread():
    # loose threads seen from the side: each column is one, twisted
    old = Image.open(os.path.join(TEX, 'block', 'memory_thread.png')).convert('RGBA')
    vio, g = tones('4a3890', '6450ae', '806ac8', '9e88dc', 'bca8ec', 'dccdf8', n=6), B['gold']
    img = blank()
    for x in range(N):
        gold = x in (3, 7, 11, 15) or x % 4 == 3
        for y in range(N):
            k = (y + x * 3) % 5
            t = (5, 4, 3, 1, 2)[k]
            c = g[t + 1] if gold else vio[t]
            a = old.getpixel((x, y))[3]
            img.putpixel((x, y), (c[0], c[1], c[2], a))
    return img


# ------------------------------------------------------------------ inside the Eater
FLESH = tones('24081c', '3a0c26', '521230', '6c1a36', '882840', 'a63c4c', 'c45a5e', n=7)


def belly(seam):
    """The wall of the small dream inside the Eater: folds of dark flesh with slow veins, four frames of a beat. The seam: a line of light sewn shut."""
    # (the lumps evened out: one lighter than the rest would be seen again and again along a wall)
    lumps = lumps_tones(311, count=9, squash=1.35, top=6)
    base = ranked(even([[lumps[y][x] + _hash(x, y, 313) * 0.3 for x in range(N)] for y in range(N)], 2, 2), (9, 17, 28, 26, 14, 6))
    img = Image.new('RGBA', (N, N * 4), CLEAR)
    vein = [[abs(nz(x, y, 517, 5.4, 5.4) * 0.7 + nz(x, y, 519, 2.7, 2.7) * 0.3 - 0.5) for x in range(N)] for y in range(N)]
    for f in range(4):
        beat = 0.5 + 0.5 * math.sin(f * math.pi / 2.0)
        for y in range(N):
            for x in range(N):
                t = base[y][x] * 0.82 + 0.3 + beat * 0.35
                c = FLESH[max(0, min(6, int(t + 0.5)))]
                if vein[y][x] < 0.022:
                    c = blend(c, rgb('e0584a'), 0.30 + 0.35 * beat)
                elif vein[y][x] < 0.045 and base[y][x] > 1:
                    c = blend(c, rgb('8a2436'), 0.35)
                if seam:
                    off = x - 7.5 - math.sin(y * math.pi / 8) * 1.4
                    a = abs(off)
                    if a < 1.0:
                        c = B['gold'][max(2, min(7, int((5.6 if off < 0 else 4.4) + beat * 1.6)))]
                    elif a < 2.0:
                        c = blend(FLESH[0], B['gold'][1], 0.25 + 0.25 * beat)       # the lips of the seam, lit from within
                    if y % 4 == 1 and 1.0 <= a < 4.0:
                        c = M['bone'][6 if off < 0 else 5] if a < 3.2 else M['bone'][3]     # the stitches that hold it
                    elif y % 4 == 2 and 2.0 <= a < 4.0:
                        c = blend(c, rgb('14040e'), 0.5)
                img.putpixel((x, f * N + y), c)
    return img


@block()
def belly_wall():
    return belly(False)


@block()
def belly_seam():
    return belly(True)


# ------------------------------------------------------------------ worked stone
def rim(img, x, y, w, h, ramp, hi=5, lo=1, only=None):
    """A raised border one pixel wide: light above and to the left, dark below and to the right."""
    r = ramp_of(ramp)
    top = len(r) - 1
    for i in range(w):
        a, b = hi - (1 if _hash(x + i, y, 7) < 0.3 else 0), lo + (1 if _hash(x + i, y + h, 8) < 0.3 else 0)
        img.putpixel((x + i, y), r[max(0, min(top, a - (1 if i == w - 1 else 0)))])
        img.putpixel((x + i, y + h - 1), r[max(0, min(top, b + (1 if i == 0 else 0)))])
    for j in range(1, h - 1):
        img.putpixel((x, y + j), r[max(0, min(top, hi - 1 - (1 if _hash(x, y + j, 9) < 0.3 else 0)))])
        img.putpixel((x + w - 1, y + j), r[max(0, min(top, lo + 1 - (1 if _hash(x + w, y + j, 9) < 0.3 else 0)))])
    return img


def sunk(img, x, y, w, h, deep=0.45, lip=None):
    """A place cut into a face: its upper and left sides in shadow; if lip is told, the edge below and to the right of it catches the light."""
    for i in range(w):
        shadow(img, x + i, y, 1, 1, deep)
        if h > 3:
            shadow(img, x + i, y + 1, 1, 1, deep * 0.45)
    for j in range(1, h):
        shadow(img, x, y + j, 1, 1, deep * 0.8)
    if lip:
        r = ramp_of(lip[0])
        for i in range(w + 1):
            if x + i < N and y + h < N:
                img.putpixel((x + i, y + h), r[lip[1]])
        for j in range(h):
            if x + w < N:
                img.putpixel((x + w, y + j), r[lip[1] - 1])
    return img


def fill(img, x, y, w, h, tile, dx=0, dy=0):
    for j in range(h):
        for i in range(w):
            img.putpixel((x + i, y + j), tile.getpixel(((x + i + dx) % tile.width, (y + j + dy) % tile.height)))
    return img


def gem(img, x, y, w, h, ramp, hi=6, lo=2):
    """A cut stone set in something."""
    r = ramp_of(ramp)
    for j in range(h):
        for i in range(w):
            v = hi - (hi - lo) * ((i + 0.5) / w * 0.45 + (j + 0.5) / h * 0.55)
            img.putpixel((x + i, y + j), r[max(0, min(len(r) - 1, int(v + 0.5)))])
    img.putpixel((x, y), r[min(len(r) - 1, hi + 1)])
    return img


def ring(img, cx, cy, r0, r1, ramp, hi=6, lo=2, every=None, other=None):
    """A hoop laid flat: lit where it faces the light, dark on the side away. every: beads of another stuff set in it."""
    r = ramp_of(ramp)
    pts = []
    for y in range(img.height):
        for x in range(img.width):
            d = math.hypot(x - cx, y - cy)
            if r0 <= d < r1:
                v = 0.5 - ((x - cx) * 0.62 + (y - cy) * 0.78) / max(d, 0.1) * 0.5
                img.putpixel((x, y), r[max(0, min(len(r) - 1, int(lo + v * (hi - lo) + 0.5)))])
                pts.append((math.atan2(y - cy, x - cx), x, y, v))
    if every:
        o = ramp_of(other)
        for k in range(every):
            a = -math.pi + (k + 0.5) * 2 * math.pi / every
            _, x, y, v = min(pts, key=lambda p: abs((p[0] - a + math.pi) % (2 * math.pi) - math.pi))
            img.putpixel((x, y), o[max(0, min(len(o) - 1, int(lo + 1 + v * (hi - lo) + 0.5)))])
    return img


@block()
def crypt_seal():
    img = stone('black', 3, chips=4)
    rim(img, 0, 0, 16, 16, 'black', 5, 0)
    ring(img, 7.5, 7.5, 5.55, 6.6, 'violet', 5, 1, every=8, other='gold')
    # a bed under a roof, cut in the slab: the sign of those who lie here
    v = M['violet']
    for x in range(4, 12):
        img.putpixel((x, 8), v[5 if x < 8 else 4])
        shadow(img, x, 9, 1, 1, 0.5)
    for x in (5, 10):
        for y in (9, 10):
            img.putpixel((x, y), v[4 - (y - 9)])
    for x, y, t in ((7, 5, 5), (8, 5, 4), (6, 6, 4), (9, 6, 3), (7, 6, 2), (8, 6, 2), (7, 9, 3), (8, 9, 2)):
        img.putpixel((x, y), v[t])
    return img


@block()
def shifting_brick():
    img = paint(bricks_tones(5, 8, 4, rough=0.22), B['dusk'])
    for x, y, t in ((2, 1, 4), (13, 5, 5), (6, 9, 4), (10, 13, 5), (1, 14, 3)):
        put(img, M['violet'], [(x, y, t)])
        shadow(img, x, y + 1, 1, 1, 0.35)
    return img


@block()
def shifting_brick_open():
    # the same bricks hardly there: the joints are left, the rest lets one see through
    t = bricks_tones(5, 8, 4, rough=0.22)
    r = tones('3c3850', '56526c', '726e88', '8f8ba6', 'aca8c0', n=7)
    img = blank()
    for y in range(N):
        for x in range(N):
            c = r[min(6, t[y][x] + 1)]
            a = 150 if t[y][x] == 0 else 74 if t[y][x] >= 4 else 48
            img.putpixel((x, y), (c[0], c[1], c[2], a))
    for x, y in ((2, 1), (13, 5), (6, 9), (10, 13)):
        img.putpixel((x, y), rgb('b38ef0', 150))
    return img


@block()
def sleep_trap():
    # flagstones with sand sifting out of the joints
    t = lumps_tones(47, count=9, top=6)
    img = paint(t, B['slate'])
    s = tones('9c8450', 'b89c64', 'd0b67e', 'e4cf9c', 'f4e6c0', n=5)
    for y in range(N):
        for x in range(N):
            d = math.hypot(x - 7.5, y - 7.5)
            if t[y][x] <= 1 and nz(x, y, 60, 4, 4) > 0.34 + d * 0.022:
                img.putpixel((x, y), s[1 + int(_hash(x, y, 61) * 2.4)])
            elif t[y][x] <= 2 and _hash(x, y, 62) > 0.55 + d * 0.03:
                img.putpixel((x, y), s[2 if _hash(x, y, 63) < 0.6 else 3])
    return put(img, 'gold', [(5, 6, 5), (9, 9, 5), (10, 4, 4), (6, 11, 4)])


@block()
def stone_bed_side():
    img = paint(lumps_tones(21, count=9, squash=1.25), B['slate'])
    for x in range(N):                                                       # the worn upper edge
        img.putpixel((x, 7), B['slate'][5 if _hash(x // 2, 7, 3) > 0.35 else 4])
        shadow(img, x, 15, 1, 1, 0.25)
    return img


@block()
def stone_bed_top():
    img = stone('slate', 33, shares=(3, 12, 30, 34, 16, 5), chips=4)
    rim(img, 0, 0, 16, 16, 'slate', 5, 1)
    # a stone for a pillow at the head, and the hollow that sleepers have worn
    for y in range(1, 5):
        for x in range(2, 14):
            img.putpixel((x, y), B['slate'][{1: 6, 2: 5, 3: 4, 4: 2}[y] - (1 if x > 10 else 0)])
    for y in range(6, 15):
        for x in range(3, 13):
            e = min(x - 3, 12 - x, y - 6, 14 - y)
            if e == 0:
                shadow(img, x, y, 1, 1, 0.22 if x + y < 17 else 0.06)
    return put(img, M['violet'], [(7, 2, 5), (8, 2, 5), (6, 3, 4), (7, 3, 2), (9, 2, 4)])


def clay_(seed, count=16):
    return paint(lumps_tones(seed, count=count, jitter=0.7), B['clay'])


@block()
def offering_bowl_side():
    img = stone('clay', 29, shares=(3, 12, 30, 34, 16, 5), chips=3)
    c = B['clay']
    level_ = {7: 6, 8: 4, 9: 3, 10: 2, 11: 5, 12: 1, 13: 3, 14: 2, 15: 1}
    for y, want in level_.items():
        for x in range(N):
            g = _hash(x // 2, y, 31)
            t = want - (1 if g < 0.25 else 0) + (1 if g > 0.88 else 0) - (1 if x > 12 else 0)
            img.putpixel((x, y), c[max(0, min(6, t))])
    for x in (2, 5, 8, 11, 14):                                              # teeth cut round the wall
        put(img, 'clay', [(x, 8, 1), (x, 9, 0), (x - 1, 9, 5)])
    return img


@block()
def offering_bowl_top():
    img = clay_(29)
    rim(img, 1, 1, 14, 14, 'clay', 6, 2)
    for i in range(2, 14):
        put(img, 'clay', [(i, 2, 3), (i, 13, 4), (2, i, 3), (13, i, 4)])
    return put(img, 'clay', [(2, 2, 4), (13, 13, 3)])


@block()
def offering_bowl_inside():
    # the hollow of the bowl, black with old smoke; what was given last still glows at the bottom
    img = stone('black', 71, chips=2)
    red = tones('1c060c', '3a0a12', '6a1418', 'a8281e', 'e0502c', 'fb8c4a', 'ffd08a', n=8)
    for y in range(N):
        for x in range(N):
            d = math.hypot((x - 7.5), (y - 7.5) * 1.05) + (_hash(x, y, 72) - 0.5) * 1.3
            if d < 5.6:
                t = 7 - int(d * 1.25)
                if d < 3.0 and _hash(x // 2, y, 73) < 0.25:
                    t -= 2
                img.putpixel((x, y), red[max(0, min(7, t))])
    rim(img, 0, 0, 16, 16, 'black', 3, 1)
    sunk(img, 1, 1, 14, 14, 0.4)
    return img


def marble_(seed=41):
    v = stone_tones(seed, cx=2.7, cy=5.3, shares=(4, 13, 28, 32, 17, 6), chips=2)
    return paint(v, B['marble'])


@block()
def riddle_frame():
    img = marble_()
    m = B['marble']
    for y in range(N):                                                       # the arris of each post
        g = 1 if _hash(y // 2, 1, 42) < 0.3 else 0
        for x, t in ((0, 6), (1, 3), (14, 5), (15, 1), (2, 2), (13, 4)):
            img.putpixel((x, y), m[max(0, t - g)])
    for x in range(2, 14):
        put(img, 'marble', [(x, 0, 6 if _hash(x // 2, 0, 43) > 0.3 else 5), (x, 6, 5), (x, 10, 1), (x, 11, 5)])
    return img


@block()
def riddle_post():
    """The depth of a post, and the end of the lintel with a small star cut in it."""
    img = marble_()
    m = B['marble']
    for y in range(N):
        g = 1 if _hash(y // 2, 3, 44) < 0.3 else 0
        for x, t in ((0, 6), (1, 4), (2, 4), (3, 2)):
            img.putpixel((x, y), m[max(0, min(6, t - g + (1 if _hash(x, y // 3, 45) > 0.8 else 0)))])
    stamp(img, 8, 0, """
6555
5143
5312
4321
""", {str(i): (m, i) for i in range(7)})
    return img


@block('riddle_moon_0', 'riddle_moon_1', 'riddle_moon_2', 'riddle_moon_3')
def riddle_moons():
    out = []
    light, dark = tones('c8a860', 'e4cc84', 'f6e6ae', 'fff6d2', 'fffdf0', n=6), tones('17122e', '221b42', '2f2656', '40346e', '564a8a', n=6)
    for k in range(4):
        img = marble_()
        m = B['marble']
        for y in range(6):
            for x in range(N):
                img.putpixel((x, y), CLEAR)
        for x in range(N):
            for y, t in ((6, 5), (7, 3), (8, 3), (9, 1), (10, 5), (15, 1)):
                img.putpixel((x, y), m[max(0, t - (1 if _hash(x // 2, y, 44) < 0.3 else 0))])
        shape = ('..XXXX..', '.XXXXXX.', 'XXXXXXXX', 'XXXXXXXX', '.XXXXXX.', '..XXXX..')
        for j, row in enumerate(shape):
            for i, ch in enumerate(row):
                if ch != 'X':
                    continue
                u, w = (i - 3.5) / 4.0, (j - 2.5) / 3.0
                lit = {0: False, 1: u > 0.45 - abs(w) * 0.12, 2: u > 0.0, 3: True}[k]
                v = 0.62 - u * 0.22 - w * 0.34 + (_hash(i, j, 45) - 0.5) * 0.12
                img.putpixel((4 + i, j), step(light if lit else dark, v if lit else v * 0.8))
        # the same moon in a small window of the lintel
        for x in range(6, 10):
            for y in (7, 8):
                lit = {0: False, 1: x == 9, 2: x >= 8, 3: True}[k]
                img.putpixel((x, y), (light if lit else dark)[(4 if y == 7 else 3) if lit else (1 if y == 7 else 2)])
        img.putpixel((5, 7), m[1]); img.putpixel((5, 8), m[1]); img.putpixel((10, 7), m[5]); img.putpixel((10, 8), m[5])
        out.append(img)
    return out


@block()
def moon_dial_top():
    img = stone('marble', 48, shares=(3, 12, 30, 34, 16, 5), chips=3)
    rim(img, 0, 0, 16, 16, 'marble', 6, 1)
    ring(img, 7.5, 7.5, 5.2, 6.3, tones('2a2348', '3d3462', '554a80', '6f649c', n=6), 1, 4)     # cut into the stone: dark where it turns to the light
    gold, dark = M['gold'], B['dusk']
    for (cx, cy, k) in ((7.5, 1.9, 0), (13.1, 7.5, 1), (7.5, 13.1, 2), (1.9, 7.5, 3)):          # the moon at its four quarters
        for y in range(N):
            for x in range(N):
                d = math.hypot(x - cx, y - cy)
                if d < 1.65:
                    lit = {0: False, 1: x > cx, 2: True, 3: x < cx}[k]
                    img.putpixel((x, y), gold[7 if x + y < cx + cy else 6] if lit else dark[1 if x + y < cx + cy else 2])
    for y in range(5, 11):
        for x in range(5, 11):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 2.4:
                img.putpixel((x, y), gold[max(3, min(8, int(6.2 - ((x - 7.5) + (y - 7.5)) * 0.55 + 0.5)))])
            elif d < 3.3:
                shadow(img, x, y, 1, 1, 0.30 if x + y > 15 else 0.10)
    return img


# ------------------------------------------------------------------ black stone and what is raised of it
@block()
def black_altar():
    img = stone('black', 9, chips=5)
    b = B['black']
    for x in range(N):
        g = 1 if _hash(x // 2, 4, 10) < 0.3 else 0
        for y, t in ((4, 6), (6, 2), (7, 0), (13, 5), (15, 1)):
            img.putpixel((x, y), b[max(0, t - g)])
    for x in (1, 5, 10, 14):
        rivet(img, x, 5, 'gold')
        put(img, 'gold', [(x, 5, 5)])
    v = M['violet']
    # three signs: a sickle, a drop under a line, a hook
    for x, y, t in ((5, 8, 5), (4, 9, 5), (4, 10, 4), (5, 11, 3), (7, 8, 5), (8, 8, 4), (7, 10, 4), (8, 10, 3), (7, 11, 3), (10, 8, 5), (11, 8, 4), (11, 9, 4), (10, 10, 4), (10, 11, 3), (11, 11, 2)):
        img.putpixel((x, y), v[t])
        if y + 1 < 13 and img.getpixel((x, y + 1)) in b:
            shadow(img, x, y + 1, 1, 1, 0.4)
    return img


@block()
def black_altar_top():
    img = stone('black', 14, chips=5)
    rim(img, 0, 0, 16, 16, 'black', 6, 0)
    ring(img, 7.5, 7.5, 5.6, 6.7, 'gold', 6, 1)
    v = M['violet']
    rows = """
abbbbc
b....c
b....d
b....d
c....d
cdddde
"""
    stamp(img, 5, 5, rows, {'a': (v, 6), 'b': (v, 5), 'c': (v, 4), 'd': (v, 3), 'e': (v, 2)})
    for y in range(6, 10):
        for x in range(6, 10):
            img.putpixel((x, y), B['black'][0 if x + y < 15 else 1])
    for x, y, t in ((7, 3, 3), (8, 3, 4), (3, 7, 4), (3, 8, 3), (12, 7, 3), (12, 8, 2), (7, 12, 3), (8, 12, 2)):
        img.putpixel((x, y), v[t])
    return img


@block()
def dream_anchor_side():
    img = stone('dusk', 19, chips=4)
    v, c = M['violet'], M['copper']
    for x in range(N):
        g = _hash(x // 2, 1, 20)
        for y, t in ((5, 5), (9, 2)):
            img.putpixel((x, y), c[t - (1 if g < 0.3 else 0)])
        for y, t in ((6, 3), (7, 5), (8, 4)):
            k = (x + (y - 6) * 2) % 5
            img.putpixel((x, y), v[t + (1 if k == 0 else -1 if k == 3 else 0)])
        shadow(img, x, 10, 1, 1, 0.35)
        img.putpixel((x, 4), B['dusk'][5 if g > 0.3 else 4])
    return img


@block()
def dream_anchor_base():
    img = stone('dusk', 23, chips=4)
    rim(img, 2, 2, 12, 11, 'dusk', 6, 1)
    for x in range(N):
        put(img, 'dusk', [(x, 13, 5 if _hash(x // 2, 13, 3) > 0.3 else 4), (x, 14, 3 if _hash(x // 2, 14, 3) > 0.4 else 2), (x, 15, 1)])
    for x, y in ((3, 3), (11, 3), (3, 10), (11, 10)):
        gem(img, x, y, 2, 2, M['violet'], 6, 3)
    return img


@block()
def dream_anchor_top():
    img = stone('dusk', 27, chips=4)
    rim(img, 4, 4, 8, 8, M['copper'], 6, 2)
    g = M['gold']
    for y in range(5, 11):
        for x in range(5, 11):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d > 2:
                img.putpixel((x, y), M['violet'][5 if x + y < 14 else 3 if x + y > 16 else 4])
            else:
                img.putpixel((x, y), g[max(4, min(8, int(7.6 - math.hypot(x - 7, y - 7) * 0.9 + 0.5)))])
    return img


@block()
def dream_anchor_spike():
    # the crystal in three lengths, a lit face and a dark one, light gathered at the tip; the collar of gold it stands in
    img = blank()
    v, g = M['violet'], M['gold']
    stamp(img, 0, 0, """
87
75
764
653
""", {str(i): (v, i) for i in range(9)})
    stamp(img, 8, 0, """
876
764
643
""", {str(i): (v, i) for i in range(9)})
    for x in range(5):
        img.putpixel((x, 8), g[(7, 6, 5, 4, 3)[x]])
        for y in range(10, 15):
            e = min(x, y - 10, 4 - x, 14 - y)
            img.putpixel((x, y), g[max(1, min(8, int((6.6 if e == 0 else 4.0) - (x + y - 10) * 0.45 + 0.5)))])
    return img


# ------------------------------------------------------------------ the forge
def forge_wall(seed):
    img = stone('dusk', seed, chips=4)
    d, t = B['dusk'], B['teal']
    for x in range(N):
        g = 1 if _hash(x // 2, 0, 50) < 0.3 else 0
        put(img, 'dusk', [(x, 0, 6 - g), (x, 1, 4 - g), (x, 2, 1), (x, 5, 0)])
        img.putpixel((x, 3), t[5 - g - (x > 11)])
        img.putpixel((x, 4), t[3 - g])
    for y in range(6, 15):                                                   # what is within, in shadow
        for x in range(3, 13):
            shadow(img, x, y, 1, 1, 0.48 if y < 8 else 0.36)
    for x in (1, 13):                                                         # posts of brass
        for y in range(5, 16):
            put(img, M['brass'], [(x, y, 6 if y % 5 else 7), (x + 1, y, 3 if y % 5 else 4)])
        put(img, M['brass'], [(x, 5, 3), (x + 1, 5, 2), (x, 15, 3), (x + 1, 15, 2)])
    for x in range(N):
        if x not in (1, 2, 13, 14):
            put(img, 'dusk', [(x, 15, 1)])
    return img


@block()
def oniric_forge_front():
    img = forge_wall(51)
    gem(img, 7, 2, 2, 3, 'teal', 7, 4)
    s, w = M['steel'], M['wood']
    # a hammer, and tongs beside it
    stamp(img, 4, 6, """
abbbc
bcccd
.wx..
.wx..
.wx..
.wx..
.wx..
.xy..
""", {'a': (s, 8), 'b': (s, 7), 'c': (s, 5), 'd': (s, 3), 'w': (w, 5), 'x': (w, 3), 'y': (w, 1)})
    stamp(img, 10, 6, """
a.b
ab.
.c.
.c.
.d.
b.d
b.e
c.e
""", {'a': (s, 7), 'b': (s, 6), 'c': (s, 5), 'd': (s, 4), 'e': (s, 3)})
    return img


@block()
def oniric_forge_side():
    img = forge_wall(57)
    gem(img, 6, 9, 4, 3, 'teal', 6, 2)
    t = B['teal']
    for x, y, k in ((7, 8, 5), (8, 8, 4), (5, 10, 4), (10, 10, 2), (7, 12, 2), (8, 12, 1)):
        img.putpixel((x, y), t[k])
    return img


def forge_top(primed):
    img = stone('dusk', 61, chips=4)
    rim(img, 0, 0, 16, 16, 'dusk', 6, 1)
    t = B['teal']
    rim(img, 4, 4, 8, 8, t, 6, 3)
    for y in range(5, 11):
        for x in range(5, 11):
            if primed:
                d = max(abs(x - 7.5), abs(y - 7.5))
                c = M['gold'][8 if x + y < 15 else 7] if d < 1 else t[7] if d < 2 else t[4 if x + y > 15 else 3]
            else:
                c = B['black'][0 if y == 5 or x == 5 else 1 if x + y < 16 else 2]
            img.putpixel((x, y), c)
    for x, y in ((7, 1), (7, 13), (1, 7), (13, 7)):
        up = y in (1, 13)
        for i in range(2):
            p = (x + i, y) if up else (x, y + i)
            q = (x + i, y + 1) if up else (x + 1, y + i)
            img.putpixel(p, t[6 - i + (1 if primed else 0)] if y != 13 else M['brass'][6 - i])
            img.putpixel(q, t[3 - i + (1 if primed else 0)] if y != 13 else M['brass'][3 - i])
    return img


@block()
def oniric_forge_top():
    return forge_top(False)


@block()
def oniric_forge_top_primed():
    return forge_top(True)


@block()
def oniric_forge_bottom():
    return paint(lumps_tones(143, count=9), B['dusk'])


# ------------------------------------------------------------------ the lighthouse
def hearth(lit):
    img = dreamstone_(0)
    d = B['dreamstone']
    arch = """
....oooooooo....
...oooooooooo...
..ooo######ooo..
..oo########oo..
..oo########oo..
..oo########oo..
..oo########oo..
..oo########oo..
..oo########oo..
..oo########oo..
..oo########oo..
..oooooooooooo..
"""
    rows = arch.strip('\n').split('\n')
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            x, y = i, j + 3
            if ch == 'o':                                                    # the stones of the arch, set round it
                k = (x * 3 + y * 5) % 4
                t = 5 - (1 if x > 8 else 0) - (1 if k == 0 else 0) + (1 if j == 0 or i == 2 else 0)
                if (x + y) % 4 == 0:
                    t = 1
                img.putpixel((x, y), d[max(0, min(6, t))])
            elif ch == '#':
                img.putpixel((x, y), B['black'][0 if j < 4 or i == 4 else 1 if j < 8 else 2])
    if lit:
        fire = """
...3....
..34..3.
3.45.343
44564454
45675565
56787676
57888875
5688g864
45ggg753
"""
        for j, row in enumerate(fire.strip('\n').split('\n')):
            for i, ch in enumerate(row):
                if ch == 'g':
                    img.putpixel((4 + i, 5 + j), M['gold'][7])
                elif ch != '.':
                    img.putpixel((4 + i, 5 + j), M['wax'][int(ch)])
        for x, y in ((3, 7), (3, 8), (12, 8), (12, 9), (3, 10), (12, 11), (5, 14), (6, 14), (9, 14), (10, 14)):      # its light on the stones
            c = img.getpixel((x, y))
            img.putpixel((x, y), blend(c, rgb('cfe4ff'), 0.45))
    else:
        for x in range(5, 11, 2):                                             # cold ash and a grate
            put(img, B['slate'], [(x, 13, 1), (x, 12, 0)])
        for x in range(4, 12):
            put(img, B['slate'], [(x, 13, 2 if x % 2 else 1)])
    return img


@block()
def lighthouse_hearth():
    return hearth(False)


@block()
def lighthouse_hearth_lit():
    return hearth(True)


def lamp(lit):
    """The lens of the lighthouse: ribs of ground glass one above another, a light behind them or none."""
    r = tones('6c96dc', '8fb4ec', 'b2d0f7', 'd3e6fd', 'eef7ff', 'ffffff', n=8) if lit else tones('26365e', '33476f', '435a82', '577097', '6f89ad', '8ea6c4', n=8)
    img = blank()
    for y in range(N):
        for x in range(N):
            u = abs(x - 7.5) / 7.5
            band = y % 3
            t = 5.9 - u * u * 4.4 + (0.9 if band == 0 else -0.9 if band == 2 else 0.0) - abs(y - 7.5) / 7.5 * 1.1
            t += (_hash(x // 2, y, 81) - 0.5) * 0.9
            c = r[max(0, min(7, int(t + 0.5)))]
            a = 255 if (lit and u < 0.35) else 242 if lit else 170 if band != 2 else 205
            img.putpixel((x, y), (c[0], c[1], c[2], a))
    if lit:
        for y in range(1, 15):                                                # the flame behind it, drawn out by the ribs
            for x in range(4, 12):
                k = (1 - abs(x - 7.5) / 4.2) * (1 - abs(y - 7.5) / 8.5)
                if k > 0:
                    c = img.getpixel((x, y))
                    d = blend(c, M['gold'][8 if k > 0.55 else 7], min(0.85, k * 1.15) * (1.0 if y % 3 != 2 else 0.6))
                    img.putpixel((x, y), (d[0], d[1], d[2], c[3]))
    else:
        for x, y in ((4, 3), (4, 4), (5, 3), (11, 10)):
            img.putpixel((x, y), rgb('b7cbe4', 220))
    return img


@block()
def lighthouse_lamp():
    return lamp(False)


@block()
def lighthouse_lamp_lit():
    return lamp(True)


# ------------------------------------------------------------------ water kept, things put away, a bed of earth
@block()
def rain_well():
    # from the side: a step of old stone, on it four courses of a low wall; higher up in the picture, the wet inner side of that wall
    img = stone('dreamstone', 91, shares=(4, 14, 32, 32, 14, 4), chips=3)
    d = B['dreamstone']
    for row, cuts in ((10, (5, 9)), (12, (3, 7, 12))):
        for y in (row, row + 1):
            for x in range(N):
                own = (_hash(sum(x >= c for c in cuts), row, 93) - 0.5) * 1.6
                t = (4.6 if y == row else 3.0) + own - (1.9 if x in cuts else 0) + (0.8 if x - 1 in cuts and y == row else 0)
                img.putpixel((x, y), d[max(0, min(6, int(t + 0.5)))])
    for x in range(N):
        g = _hash(x // 2, 14, 92)
        put(img, d, [(x, 10, 6 if g > 0.35 else 5), (x, 14, 6 if g > 0.25 else 5), (x, 15, 2 if g > 0.3 else 1)])
    k = B['dreamstone_dark']
    for y in range(4, 8):
        for x in range(N):
            t = 4.4 - (y - 4) * 1.0 + (nz(x, y, 96, 3, 1.5) - 0.5) * 1.8
            img.putpixel((x, y), k[max(0, min(6, int(t + 0.5)))])
    for x, y in ((5, 6), (9, 5), (9, 6), (11, 7)):                             # wet
        img.putpixel((x, y), M['wax'][5])
    return img


@block()
def rain_well_top():
    """From above: the rim, stone set by stone, and the water, in which a sky is seen that is not overhead."""
    img = blank()
    d, w = B['dreamstone'], M['wax']
    for y in range(2, 14):
        for x in range(2, 14):
            e = min(x - 2, y - 2, 13 - x, 13 - y)
            if e < 2:
                along = x if y in (2, 3, 12, 13) else y
                cut = along in (5, 9) if e == 0 else along in (5, 9)
                own = (_hash((along - 2) // 4, (y > 7) * 2 + (x > 7) + (4 if y in (2, 3, 12, 13) else 0), 97) - 0.5) * 1.4
                t = (4.9 if e == 0 else 3.6) + own - (1.8 if cut else 0) + (0.7 if (x + y) < 12 else -0.5 if x + y > 19 else 0)
                img.putpixel((x, y), d[max(0, min(6, int(t + 0.5)))])
            else:
                v = 3.3 + (nz(x, y, 95, 3, 2) - 0.5) * 2.2 - (1.0 if x == 4 or y == 4 else 0) + (0.5 if y > 9 else 0)
                img.putpixel((x, y), w[max(1, min(6, int(v + 0.5)))])
    for x, y, t in ((6, 6, 8), (9, 9, 7), (10, 6, 6), (7, 10, 6), (5, 8, 5), (6, 5, 5), (6, 7, 5), (5, 6, 5), (7, 6, 5)):
        img.putpixel((x, y), w[t])
    return img


@block()
def plane_cache_side():
    img = dreamstone_(0)
    d = B['dreamstone']
    for x in range(N):
        put(img, d, [(x, 3, 1 if _hash(x // 2, 3, 5) < 0.4 else 2), (x, 4, 0), (x, 5, 6 if _hash(x // 2, 5, 5) > 0.35 else 5)])
    rim(img, 7, 3, 2, 4, 'gold', 6, 2)
    put(img, 'gold', [(7, 3, 7), (8, 3, 5), (7, 4, 6), (8, 4, 4), (7, 5, 0), (8, 5, 4), (7, 6, 3), (8, 6, 1)])
    shadow(img, 7, 7, 2, 1, 0.35)
    return img


@block()
def plane_cache_top():
    img = dreamstone_(0)
    d = B['dreamstone']
    for i in range(3, 13):                                                   # the edge of the lid, cut into the stone
        put(img, 'dreamstone_dark', [(i, 3, 0), (3, i, 0), (i, 12, 1), (12, i, 1)])
        if i < 12:
            put(img, d, [(i, 4, 6 if i > 3 else 0), (4, i, 5 if i > 3 else 0)])
        put(img, d, [(i, 13, 5), (13, i, 5)])
    g = B['gold']
    for y in range(6, 10):
        for x in range(6, 10):
            if (x in (6, 9)) and (y in (6, 9)):
                shadow(img, x, y, 1, 1, 0.3)
                continue
            img.putpixel((x, y), g[max(1, min(7, int(6.0 - (x + y - 15) * 0.75 + 0.5)))])
    shadow(img, 7, 10, 3, 1, 0.35)
    return img


SOIL = tones('171228', '221b38', '2f2648', '3d3258', '4d4168', n=6)


@block()
def garden_bed_top():
    img = blank()
    for y in range(N):
        for x in range(N):
            row = (y - 2) % 4
            t = (3.6, 2.6, 1.0, 0.6)[row] + (nz(x, y, 97, 2, 2) - 0.5) * 2.2
            img.putpixel((x, y), SOIL[max(0, min(5, int(t + 0.5)))])
    d = B['dreamstone']
    st = dreamstone_(1)
    for y in range(N):
        for x in range(N):
            if min(x, y, 15 - x, 15 - y) < 2:
                img.putpixel((x, y), st.getpixel((x, y)))
    rim(img, 0, 0, 16, 16, d, 6, 1)
    sunk(img, 2, 2, 12, 12, 0.4)
    for x, y, r, t in ((5, 3, 'pale', 7), (10, 6, 'teal', 6), (4, 7, 'pale', 6), (8, 11, 'pale', 7), (11, 10, 'violet', 6), (6, 10, 'teal', 5), (12, 3, 'violet', 5)):
        img.putpixel((x, y), M[r][t])
        img.putpixel((x, y + 1), M[r][max(0, t - 3)])
    return img


@block()
def garden_bed_side():
    img = dreamstone_(0)
    d = B['dreamstone']
    low = (3, 3, 4, 3, 2, 3, 3, 4, 4, 3, 2, 2, 3, 4, 3, 3)
    for x in range(N):
        for y in range(low[x]):
            t = 3.4 - y * 0.8 + (nz(x, y, 98, 2, 1) - 0.5) * 2.4
            img.putpixel((x, y), SOIL[max(0, min(5, int(t + 0.5)))])
        shadow(img, x, low[x], 1, 1, 0.38)
    put(img, M['pale'], [(4, 0, 7), (11, 0, 6)])
    put(img, M['violet'], [(8, 0, 6)])
    # a course of worked stones under the earth
    for x in range(N):
        put(img, d, [(x, 6, 5 if _hash(x // 2, 6, 3) > 0.3 else 4), (x, 15, 1)])
    return img


@block()
def guardian_post():
    img = stone('dusk', 101, chips=3)
    g, v, k_ = B['gold'], M['violet'], B['bark']
    for y in range(10):                                                       # the pole, wound with thread
        for x in range(3):
            wind = (y + x) % 5
            if wind < 2:
                img.putpixel((x, y), v[(6, 5, 4)[x] - wind * 2 + (1 if y < 3 else 0)])
            else:
                img.putpixel((x, y), k_[max(0, 5 - x * 2 - (1 if wind == 2 else 0))])
    stamp(img, 4, 0, """
7654
4321
....
5676
6543
6432
4321
""", {str(i): (g, i) for i in range(8)})
    stamp(img, 9, 0, """
74
76
53
""", {str(i): (g, i) for i in range(8)})
    # the ribbon that hangs from the knot: a long end and a short one, each cut to a point
    for u, long_ in ((12, 7), (14, 6)):
        for y in range(8):
            for x in (0, 1):
                if y >= long_ or (y == long_ - 1 and x == (0 if u == 12 else 1)):
                    img.putpixel((u + x, y), CLEAR)
                else:
                    c = g[6 - x * 2] if y == long_ - 3 else v[max(1, 6 - x - y // 2 + (1 if y % 3 == 0 else 0))]
                    img.putpixel((u + x, y), c)
    for x in range(6):
        put(img, 'dusk', [(x, 14, 5 if _hash(x // 2, 13, 4) > 0.3 else 4), (x, 15, 2)])
    rim(img, 8, 8, 6, 6, 'dusk', 5, 1)
    return img



# ------------------------------------------------------------------ made of wood
def flip(t):
    """Tones laid the other way: what ran across runs up."""
    return [[t[x][y] for x in range(len(t))] for y in range(len(t[0]))]


def boards_up(ramp, seed, joints=None, **kw):
    return paint(flip(planks_tones(seed, joints=joints, **kw)), ramp_of(ramp))


def metal(img, x, y, w, h, ramp, hi=6, lo=2, under=True):
    """A strap of metal laid over something, with its shadow under it."""
    r = ramp_of(ramp)
    across = w >= h
    for j in range(h):
        for i in range(w):
            k = (j / max(1, h - 1)) if across else (i / max(1, w - 1))
            n = i if across else j
            v = hi - (hi - lo) * (k if (h if across else w) > 1 else 0.45) + (0.8 if _hash(n // 2, x + y, 17) > 0.8 else -0.5 if _hash(n // 2, x + y, 17) < 0.2 else 0)
            img.putpixel(((x + i) % N, (y + j) % N), r[max(0, min(len(r) - 1, int(v + 0.5)))])
    if under:
        if across and y + h < N:
            shadow(img, x, y + h, w, 1, 0.36)
        elif not across and x + w < N:
            shadow(img, x + w, y, 1, h, 0.36)
    return img


def like(img, name):
    """Leaves clear what was clear in the picture as it stood: the model is cut by it."""
    old = Image.open(os.path.join(TEX, 'block', name + '.png')).convert('RGBA')
    for y in range(img.height):
        for x in range(img.width):
            if old.getpixel((x, y))[3] == 0:
                img.putpixel((x, y), CLEAR)
    return img


def clock_atlas(ringing):
    img = blank()
    cu = tones('5a2412', '7e3a1c', 'a2542a', 'c4703c', 'de9256', 'f2b880', n=8)
    p = M['paper']
    face = """
cdeeeddb
e667447c
e67k777c
d47k774c
d77kkk7b
d677777b
c777448b
bccbbbba
"""
    pal = {c: (cu, i) for i, c in enumerate('abcdefgh')}
    pal.update({str(i): (p, i) for i in range(9)})
    pal['k'] = (M['red'], 4) if ringing else (M['dusk'], 1)
    pal['4'] = (p, 3)
    stamp(img, 0, 0, face, pal)
    back = slab(8, 8, cu, 2, 5, seed=3, rough=1.2)
    for x, y, t in ((3, 3, 1), (4, 3, 2), (3, 4, 2), (4, 4, 6), (1, 1, 1), (6, 1, 1), (1, 6, 0), (6, 6, 0), (3, 5, 0), (4, 5, 1)):
        back.putpixel((x, y), cu[t])
    img.alpha_composite(back, (8, 0))
    img.alpha_composite(slab(6, 8, cu, 1, 5, seed=5, rough=1.2), (0, 8))
    img.alpha_composite(slab(8, 6, cu, 3, 6, seed=7, rough=1.2), (6, 8))
    g = B['gold']
    up = 1 if ringing else 0
    for x, y, t in ((14, 8, 6), (15, 8, 5), (14, 9, 3), (15, 9, 2), (12, 14, 6), (13, 14, 5), (14, 14, 5), (15, 14, 4), (12, 15, 3), (13, 15, 3), (14, 15, 2), (15, 15, 1),
                    (6, 14, 7), (7, 14, 6), (8, 14, 5), (6, 15, 5), (7, 15, 4), (8, 15, 3)):
        img.putpixel((x, y), g[min(7, t + up)])
    for y, t in ((10, 7), (11, 5), (12, 3)):
        img.putpixel((14, y), M['steel'][t])
    return img


@block()
def alarm_clock_bell():
    """The bells on top: the end, the side, the top, and the button that holds each."""
    img = blank()
    g = B['gold']
    pal = {str(i): (g, i) for i in range(8)}
    stamp(img, 0, 0, """
675
431
""", pal)
    stamp(img, 4, 0, """
6765
4321
""", pal)
    stamp(img, 0, 4, """
676
754
643
532
""", pal)
    stamp(img, 8, 0, """
5.
..
53
..
6.
4.
""", pal)
    return img


@block()
def alarm_clock():
    return clock_atlas(False)


@block()
def alarm_clock_on():
    return clock_atlas(True)


def catcher(disturbed):
    img = blank()
    wood = M['dark_wood'] if disturbed else M['wood']
    ring(img, 7.5, 5.5, 4.65, 6.1, wood, 6, 1)
    t = tones('4a4458', '625c70', '7c768a', '9892a4', n=5) if disturbed else M['lilac'][4:9]
    broken = {(9, 3), (10, 4), (11, 4), (12, 5), (11, 6), (5, 8), (4, 9), (6, 8), (8, 9), (8, 10)}
    for y in range(12):                                                       # a hoop of thread, eight threads that hold it
        for x in range(N):
            dx, dy = x - 7.5, y - 5.5
            d = math.hypot(dx, dy)
            if d > 4.9 or img.getpixel((x, y))[3] or (disturbed and (x, y) in broken):
                continue
            hoop = 2.5 <= d < 3.4
            spoke = d >= 3.4 and (abs(abs(dx) - abs(dy)) < 0.1 or (x == 7 and dy < 0) or (x == 8 and dy > 0) or (y == 5 and dx < 0) or (y == 6 and dx > 0))
            if hoop or spoke:
                v = 2.6 - (dx * 0.62 + dy * 0.78) / max(d, 0.1) * 1.4 + (0.6 if hoop else -0.4)
                img.putpixel((x, y), t[max(0, min(4, int(v + 0.5)))])
    bead = M['red'] if disturbed else M['teal']
    for x, y, k in ((7, 5, 7), (8, 5, 5), (7, 6, 4), (8, 6, 3)):
        img.putpixel((x, y), bead[k])
    f = tones('28243a', '3a3650', '504a68', '6a6482', '868098', n=6) if disturbed else tones('8a78c0', 'a896d8', 'c6b8ea', 'e0d6f6', 'f6f2fe', n=6)
    for x0, y0, rows in ((3, 10, ('5.', '53', '42', '31')), (7, 12, ('54', '53', '31')), (11, 10, ('.5', '53', '42', '31'))):
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch != '.' and y0 + j < 15:
                    img.putpixel((x0 + i, y0 + j), f[int(ch)])
    g = M['gold'] if not disturbed else M['dark_wood']
    for x, y, k in ((3, 10, 6), (7, 11, 6), (8, 11, 4), (12, 10, 5)):
        img.putpixel((x, y), g[k])
    return img


@block()
def dream_catcher():
    return catcher(False)


@block()
def dream_catcher_disturbed():
    return catcher(True)


@block()
def dream_flame():
    return digits('gold', """
................
................
................
................
.......5........
.......65.......
......567.......
......677.......
.....56775......
.....67777......
....4577765.....
....4567754.....
.....34553......
......333.......
................
................
""")


@block()
def dream_flame_out():
    e = M['ember']
    img = blank()
    for x, y, t, a in ((8, 4, 5, 150), (7, 5, 4, 180), (7, 6, 5, 200), (8, 7, 4, 220), (8, 8, 3, 235), (7, 9, 4, 255), (7, 10, 2, 255)):
        c = M['steel'][t]
        img.putpixel((x, y), (c[0], c[1], c[2], 255))
    for x, y, r, t in ((6, 11, 'steel', 2), (7, 11, 'ember', 2), (8, 11, 'steel', 2), (5, 12, 'steel', 1), (6, 12, 'ember', 2), (7, 12, 'ember', 5), (8, 12, 'ember', 3), (9, 12, 'steel', 1),
                       (6, 13, 'steel', 1), (7, 13, 'ember', 1), (8, 13, 'steel', 0)):
        img.putpixel((x, y), M[r][t])
    return img


@block()
def dream_globe_base():
    img = planks_()
    metal(img, 0, 13, 16, 1, 'gold', 6, 6, under=False)
    metal(img, 0, 14, 16, 1, 'gold', 4, 4, under=False)
    metal(img, 0, 15, 16, 1, 'gold', 1, 1, under=False)
    rim(img, 3, 3, 10, 10, 'gold', 6, 2)
    rim(img, 4, 4, 8, 8, 'gold', 3, 5)
    n = M['night']
    for y in range(5, 11):
        for x in range(5, 11):
            img.putpixel((x, y), n[max(1, min(6, int(1.6 + (x + y - 10) * 0.32 + 0.5)))])
    return img


@block()
def dream_globe_glass():
    img = blank()
    f = tones('8ba4cc', 'abc2e0', 'cbddf0', 'e6f1fa', 'ffffff', n=6)
    for y in range(2, 14):
        for x in range(2, 14):
            if x in (2, 13) or y in (2, 13):
                v = 5 - (x + y - 4) / 22 * 4.6
                c = f[max(0, min(5, int(v + 0.5)))]
                img.putpixel((x, y), (c[0], c[1], c[2], 170 if x + y < 15 else 140))
            else:
                img.putpixel((x, y), (205, 222, 244, 26))
    for x, y, a in ((4, 6, 170), (4, 5, 170), (5, 4, 170), (6, 4, 150), (4, 7, 110), (5, 5, 90), (11, 10, 110), (10, 11, 110), (11, 11, 90)):
        img.putpixel((x, y), (255, 255, 255, a))
    return img


LOOM = tones('3a3064', '4c4078', '5f528c', '7466a0', '8a7cb6', 'a497cc', 'c4b8e2', n=8)      # the wood of the frame, old and dark
WARP = tones('8a76cc', 'a08ede', 'b7a7ec', 'cfc3f6', 'ece4fe', n=6)
NIGHTCLOTH = tones('1c1450', '281d68', '362a80', '473a98', '5b4db0', '7466c6', n=7)


def _lm(img, x, y, t):
    img.putpixel((x, y), LOOM[max(0, min(7, int(t + 0.5)))])


def loom_post(img, x0, x1, y0, y1, seed=3):
    """An upright: lit along its left edge, the grain running down it."""
    for y in range(y0, y1):
        for x in range(x0, x1):
            w = x1 - x0
            t = 5.2 - 2.4 * (x - x0) / max(1, w - 1) - (y - y0) * 0.09
            g = _hash(x, (y + x) // 3, seed)
            _lm(img, x, y, t + (0.8 if g > 0.8 else -0.8 if g < 0.22 else 0) + (1.0 if y == y0 else 0))
    return img


def loom_rail(img, x0, x1, y0, y1, seed=5):
    """A beam lying across: lit along its top, dark beneath."""
    for y in range(y0, y1):
        for x in range(x0, x1):
            h = y1 - y0
            t = 5.4 - 3.4 * (y - y0) / max(1, h - 1)
            g = _hash((x + y) // 3, y, seed)
            _lm(img, x, y, t + (0.8 if g > 0.8 else -0.8 if g < 0.22 else 0) - (x - x0) * 0.03)
    return img


def loom_base(img):
    loom_rail(img, 0, 16, 14, 16, 9)
    g = M['gold']
    for x in (0, 15):
        img.putpixel((x, 14), g[6 if x == 0 else 5]); img.putpixel((x, 15), g[3 if x == 0 else 2])
    return img


def cloth_at(img, x0, x1, y0, y1, shade, stars=()):
    """Finished cloth: the night, woven; shade(x, y) says how the light lies on it."""
    for y in range(y0, y1):
        for x in range(x0, x1):
            t = shade(x, y) + (0.22 if (x + y) % 2 else -0.22)
            img.putpixel((x, y), NIGHTCLOTH[max(0, min(6, int(t + 0.5)))])
    for x, y, k in stars:
        img.putpixel((x, y), {0: rgb('fff6c8'), 1: rgb('e8bc54'), 2: rgb('c9b8f4'), 3: rgb('9c8ada')}[k])
    return img


def woven(img, on):
    v = tones('3f3384', '52459c', '6759b2', '7e70c6', '978ad8', 'b3a8ea', n=6)
    g = tones('8e5a2a', 'b07c44', 'cc9c64', 'e4be8c', n=5)
    for y in range(2, 14):
        for x in range(2, 14):
            if y in (4, 8, 12):
                t = 3 if (x + y) % 2 == 0 else 1
                img.putpixel((x, y), g[t + (1 if on and x % 3 == 0 else 0)])
                continue
            # small lozenges in the weave, a shade apart
            k = (abs((x - 2) % 6 - 3) + abs((y - 2) % 4 - 2))
            t = (4.2, 3.2, 2.2, 1.6, 1.4)[min(4, k)] + (0.4 if (x + y) % 2 else -0.4) + (0.6 if on else 0) - (x + y - 15) * 0.05
            img.putpixel((x, y), v[max(0, min(5, int(t + 0.5)))])
    return img


@block()
def dream_loom_front():
    img = blank()
    loom_post(img, 0, 2, 0, 14, 3); loom_post(img, 14, 16, 0, 14, 4)
    for x in (0, 1, 14, 15):                                          # where the cheek stands before the upright, it throws a line of shade
        shadow(img, x, 5, 1, 1, 0.4)
    loom_rail(img, 2, 14, 1, 3, 6)
    loom_base(img)
    # the roll of finished cloth, and its end hanging down before the treadles
    cloth_at(img, 2, 14, 5, 8, lambda x, y: (5.4, 3.8, 1.6)[y - 5] - (x - 8) * 0.06, ((4, 6, 1), (8, 5, 2), (11, 6, 0), (6, 7, 3), (12, 7, 3)))
    cloth_at(img, 3, 13, 8, 12, lambda x, y: 3.0 - (y - 8) * 0.3 + (0.7 if x in (4, 5, 9, 10) else -0.8 if x in (3, 7, 12) else 0), ((4, 9, 2), (11, 8, 0), (11, 10, 3)))
    # the moon on it, and a fringe
    for x, y, k in ((7, 8, 1), (8, 8, 0), (8, 9, 0), (9, 9, 1), (7, 10, 1), (8, 10, 0)):
        img.putpixel((x, y), {0: rgb('fff0b4'), 1: rgb('ecc465')}[k])
    g = M['gold']
    for x in range(3, 13):
        img.putpixel((x, 11), g[6 if x % 2 else 4])
    return img


@block()
def dream_loom_back():
    img = blank()
    loom_post(img, 0, 2, 0, 14, 7); loom_post(img, 14, 16, 0, 14, 8)
    loom_rail(img, 2, 14, 1, 3, 11)
    loom_base(img)
    # the warp hangs from the beam in pairs of threads, each pair drawn tight by a weight of onirite
    v, g = M['violet'], M['gold']
    for x in range(2, 14):
        if (x - 2) % 3 == 2:
            continue
        left = (x - 2) % 3 == 0
        for y in range(3, 10):
            t = 4.6 - (y - 3) * 0.32 - (0 if left else 1.3)
            img.putpixel((x, y), WARP[max(0, min(5, int(t + 0.5)))])
        for y, t in ((10, 7 if left else 5), (11, 6 if left else 4), (12, 4 if left else 2)):
            img.putpixel((x, y), (g if y == 10 else v)[t])
    return img


@block()
def dream_loom_side():
    img = blank()
    loom_post(img, 11, 14, 0, 6, 13)
    img.putpixel((11, 0), M['gold'][7]); img.putpixel((12, 0), M['gold'][5]); img.putpixel((13, 0), M['gold'][3])
    # the cheek: a frame, the board let into it, a moon and stars laid in with gold
    for y in range(6, 14):
        for x in range(1, 15):
            if y in (6, 13) or x in (1, 14):
                t = 6 if y == 6 else 1.4 if y == 13 else 5 if x == 1 else 2
                g = _hash((x + y) // 3, y, 21)
                _lm(img, x, y, t + (0.7 if g > 0.8 else -0.7 if g < 0.2 else 0))
            else:
                t = 2.5 - (y - 9) * 0.22 - (x - 7) * 0.05 + (_hash(x // 3, y, 23) - 0.5) * 1.1
                if y == 7 or x == 2:
                    t -= 1.2
                _lm(img, x, y, t)
    g = M['gold']
    for x, y, t in ((8, 8, 7), (7, 8, 7), (6, 9, 7), (5, 9, 6), (6, 10, 6), (5, 10, 5), (6, 11, 5), (7, 12, 5), (8, 12, 4), (9, 12, 3), (6, 12, 4), (10, 9, 8), (12, 11, 6), (3, 11, 6), (9, 8, 5)):
        img.putpixel((x, y), g[t])
    loom_base(img)
    return img


def loom_top(on, step_=0):
    """From above: the cheeks, the roll, the cloth as far as it is woven, then the bare warp up to the beam."""
    img = blank()
    for y in range(1, 15):
        for x in (0, 1, 14, 15):
            t = (5.6 if x in (0, 14) else 3.6) + (0.8 if y == 1 else -0.9 if y == 14 else 0) + (0.7 if _hash(x, y // 3, 31) > 0.75 else -0.5 if _hash(x, y // 3, 31) < 0.2 else 0)
            _lm(img, x, y, t)
    cloth_at(img, 2, 14, 1, 4, lambda x, y: (3.2, 5.4, 3.0)[y - 1] - (x - 8) * 0.06, ((3, 2, 2), (7, 1, 1), (10, 2, 0), (12, 3, 3), (5, 3, 3)))
    stars = ((4, 5, 1), (11, 4, 2), (12, 6, 0), (3, 7, 3), (8, 6, 2))
    cloth_at(img, 2, 14, 4, 8, lambda x, y: 3.4 + (0.6 if on else 0) - (y - 4) * 0.1 - (x - 8) * 0.05 - (1.4 if y == 4 else 0), stars)
    # the edge just woven is still loose, and the bare warp runs on behind it
    for x in range(2, 14):
        img.putpixel((x, 8), WARP[4 if (x + step_) % 2 else 2])
        if x % 2 == 0:
            for y in range(9, 13):
                img.putpixel((x, y), WARP[max(0, min(5, int(4.6 - (y - 9) * 0.5 + (0.8 if on and (x // 2 + y + step_) % 4 == 0 else 0) + 0.5)))])
    loom_rail(img, 2, 14, 12, 14, 6)
    return img


@block()
def dream_loom_top():
    return loom_top(False)


@block()
def dream_loom_top_on():
    # while it works, light runs along the warp into the cloth
    out = Image.new('RGBA', (16, 64), CLEAR)
    for k in range(4):
        f = loom_top(True, k)
        for x, y in (((4, 9), (10, 11)), ((8, 10), (12, 9)), ((6, 11), (2, 9)), ((10, 9), (4, 12)))[k]:
            if y < 12:
                f.putpixel((x, y), rgb('ffffff'))
        out.paste(f, (0, 16 * k))
    return out


def loom_parts(on):
    img = blank()
    r, g, d = M['red'], M['gold'], M['dark_wood']
    # the heart of the Eater in its setting of gold: from before, from the side, from above
    heart = {0: """
67265
78654
66543
g543g
1g3g1
""", 5: """
5754
6643
5432
g43g
1gg1
""", 9: """
57475
68686
46543
35242
"""}
    for x0, rows in heart.items():
        for y, row in enumerate(rows.strip('\n').split('\n')):
            for x, ch in enumerate(row):
                img.putpixel((x0 + x, y), g[(7 if x < 2 else 5) - (y - 3)] if ch == 'g' else r[min(8, int(ch) + (1 if on else 0))])
    if on:
        for x, y in ((1, 1), (10, 1), (12, 1), (6, 0)):
            img.putpixel((x, y), rgb('fff2d0'))
    # the roll of cloth from behind and at its end
    cloth_at(img, 0, 12, 5, 8, lambda x, y: (4.4, 2.8, 1.2)[y - 5], ((2, 6, 3), (7, 5, 3), (10, 6, 2)))
    for y, row in enumerate(('354', '516', '342')):
        for x, ch in enumerate(row):
            img.putpixel((12 + x, 5 + y), NIGHTCLOTH[int(ch)])
    img.putpixel((13, 6), g[5])
    # the batten: a bar, and the teeth of the reed under it
    loom_rail(img, 0, 12, 8, 9, 25)
    for x in range(12):
        _lm(img, x, 8, 6.4 - x * 0.12 + (0.6 if _hash(x // 2, 1, 29) > 0.7 else 0))
        if x % 2 == 0:
            img.putpixel((x, 9), g[5 if x < 6 else 4])
    # the shuttle, wound with thread of gold
    for x, y, c in ((0, 10, d[6]), (1, 10, g[7]), (2, 10, g[6]), (3, 10, d[5]), (0, 11, d[4]), (1, 11, g[5]), (2, 11, g[4]), (3, 11, d[3]),
                    (0, 12, d[3]), (1, 12, g[3]), (2, 12, g[3]), (3, 12, d[2]), (4, 12, d[4]), (5, 12, d[2])):
        img.putpixel((x, y), c)
    # a treadle: a worn board
    for y in range(8, 15):
        for x in range(12, 15):
            _lm(img, x, y, 5.2 - (x - 12) * 1.1 - (y - 8) * 0.12 + (0.8 if y == 8 else 0) + (0.9 if (x, y) in ((13, 10), (13, 11)) else 0))
    loom_rail(img, 5, 12, 14, 15, 27)
    for x in range(5, 12):
        _lm(img, x, 14, 2.6 - (x - 5) * 0.1)
    return img


@block()
def dream_loom_parts():
    return loom_parts(False)


@block()
def dream_loom_parts_on():
    return loom_parts(True)


@block()
def dream_loop():
    # a noose of gold thread laid on the ground, a bit of dream in it for bait
    img = blank()
    g = M['gold']
    for y in range(N):
        for x in range(N):
            d = math.hypot(x - 7.5, y - 7.5)
            if 5.3 <= d < 6.6:
                a = math.atan2(y - 7.5, x - 7.5)
                v = 4.6 - ((x - 7.5) * 0.62 + (y - 7.5) * 0.78) / d * 1.8 + (0.9 if int((a + math.pi) * 4.4) % 2 else -0.7)
                img.putpixel((x, y), g[max(1, min(8, int(v + 0.5)))])
    v = M['violet']
    for x, y, r, t in ((7, 6, g, 8), (8, 6, g, 7), (7, 7, g, 7), (8, 7, g, 5), (5, 8, v, 6), (6, 9, v, 5), (7, 10, v, 5), (8, 10, v, 4), (9, 9, v, 5), (10, 8, v, 6), (6, 8, v, 4), (9, 8, v, 4),
                       (12, 12, g, 5), (13, 13, g, 6), (14, 13, g, 5), (14, 14, g, 3)):
        img.putpixel((x, y), r[t])
    return img


def mail_side():
    img = boards_up('oak', 5, joints=None)
    for y in (3, 9):
        metal(img, 0, y, 16, 1, 'silver', 5, 4)
        for x in (3, 7, 12):
            put(img, 'silver', [(x, y, 7)])
    for x in range(N):
        put(img, 'oak', [(x, 2, 6 if _hash(x // 2, 2, 6) > 0.4 else 5)])
    return img


@block('dream_mail_side')
def dream_mail_side():
    return mail_side()


@block()
def dream_mail_front():
    img = mail_side()
    b = M['brass']
    rim(img, 4, 4, 8, 4, b, 6, 2)
    for x in range(5, 11):
        put(img, 'black', [(x, 5, 0), (x, 6, 1)])
    for x in range(6, 10):
        img.putpixel((x, 6), M['cloud'][7 if x < 8 else 6])                 # a letter not quite pushed in
    img.putpixel((8, 6), M['red'][4])
    return img


@block()
def dream_mail_top():
    # a roof of blue cloth drawn tight, gold cord sewn across it on the slant
    img = blank()
    v, g = B['velvet'], B['gold']
    for y in range(N):
        for x in range(N):
            k = (x + y) % 8
            t = 3.4 + (nz(x, y, 105, 3, 2) - 0.5) * 2.0 + (0.9 if k in (1, 2) else -0.9 if k == 7 else 0) - (y - 7.5) * 0.05
            img.putpixel((x, y), v[max(0, min(6, int(t + 0.5)))])
            if k == 0:
                img.putpixel((x, y), g[5 if (x // 2) % 2 else 4])
    return img


@block()
def dream_snare():
    img = blank()
    t = tones('8476b4', '9c8ecb', 'b7abe0', 'd4caf2', 'f2edfd', n=6)
    for y in range(N):
        for x in range(N):
            up, across = x % 5 == 2, y % 5 == 2
            if up and across:
                img.putpixel((x, y), (*t[5][:3], 170))
            elif up or across:
                k = (y if up else x) % 5
                img.putpixel((x, y), (*t[3 if k in (1, 3) else 2][:3], 90 if k == 0 else 90))
    return img


@block()
def dream_snare_sprung():
    img = blank()
    t = tones('5a4a90', '7c6cb8', 'a090da', 'c6baf2', 'e8e0fd', 'ffffff', n=8)
    for x, y, k in ((4, 3, 4), (5, 4, 3), (11, 3, 4), (10, 4, 3), (4, 12, 3), (5, 11, 2), (11, 12, 3), (10, 11, 2)):
        img.putpixel((x, y), (*t[k][:3], 230))
    knot = """
344432
456643
467754
467654
345542
233221
"""
    for j, row in enumerate(knot.strip('\n').split('\n')):
        for i, ch in enumerate(row):
            img.putpixel((5 + i, 5 + j), t[int(ch)])
    return img


# ------------------------------------------------------------------ trophies
HIDE = tones('0b0720', '150e30', '221848', '322262', '473080', '64489e', n=9)


def hide_patch(img, x, y, w, h, lo=2, hi=6, seed=1, lip=True):
    """A piece of the Eater's hide: lit from above, a little paler along its upper edge, in big soft scales."""
    for j in range(h):
        for i in range(w):
            t = lo + (hi - lo) * (1 - (j + 0.35 * i) / max(1.0, h + 0.35 * w - 1.35)) + (nz(i + x, j + y, 287 + seed, 4, 2.5) - 0.5) * 1.8
            t += 1.0 if lip and j == 0 else -0.8 if j == h - 1 and h > 1 else 0
            img.putpixel((x + i, y + j), HIDE[max(0, min(8, int(t + 0.5)))])


@block()
def eater_trophy():
    """The foot, bound in copper; the brows with their eyes, the bump of the nose, a tusk, a crystal."""
    img = blank()
    hide_patch(img, 0, 0, 12, 11, 1, 3, 3, False)
    hide_patch(img, 0, 11, 12, 2, 2, 4, 5)
    c = M['copper']
    for x in (0, 11):
        put(img, c, [(x, 11, 6 if x == 0 else 4), (x, 12, 4 if x == 0 else 2)])
    for i in range(12):
        put(img, c, [(i, 0, 5 if i % 5 else 6), (i, 10, 3 if i % 5 else 4)])
    for j in range(11):
        put(img, c, [(0, j, 5 if j % 5 else 6), (11, j, 3 if j % 5 else 4)])
    hide_patch(img, 12, 0, 4, 2, 4, 6, 7)
    hide_patch(img, 12, 2, 4, 2, 3, 6, 9)
    hide_patch(img, 12, 4, 4, 4, 5, 7, 11)
    e = tones('7a2e80', 'c8568a', 'f79a62', 'ffd47c', 'fff6d4', n=8)
    for x, y, t in ((13, 0, 5), (14, 0, 7), (13, 1, 4), (14, 1, 6)):
        img.putpixel((x, y), e[t])
    hide_patch(img, 0, 13, 12, 3, 4, 7, 13)
    for x in (1, 4):
        img.putpixel((x, 14), rgb('0a0614'))
    b = M['bone']
    for y in range(5):
        put(img, b, [(12, 8 + y, (8, 7, 6, 5, 3)[y])])
    y_ = tones('8a4a1a', 'c8822a', 'f2b544', 'ffdc7a', 'fff5c4', n=8)
    for y in range(5):
        img.putpixel((13, 8 + y), y_[(7, 6, 5, 4, 2)[y]]); img.putpixel((14, 8 + y), y_[(6, 4, 4, 2, 1)[y]])
    for x, y, t in ((13, 13, 7), (14, 13, 6), (13, 14, 6), (14, 14, 5)):
        img.putpixel((x, y), y_[t])
    return img


@block()
def eater_trophy_head():
    img = blank()
    hide_patch(img, 0, 0, 9, 3, 3, 6, 15)
    hide_patch(img, 9, 0, 5, 3, 2, 5, 17)
    hide_patch(img, 0, 3, 9, 5, 4, 7, 19, False)
    hide_patch(img, 9, 3, 6, 5, 2, 5, 21)
    hide_patch(img, 0, 8, 10, 8, 4, 7, 23, False)
    r = M['red']
    for x in range(9):                                                                   # the lip is drawn back from the gum
        put(img, r, [(x, 2, 3 if x % 3 else 2)])
    for x in range(9, 14):
        put(img, r, [(x, 2, 2)])
    return img


@block()
def eater_trophy_maw():
    """The lower jaw from before and from the side, red over its edge; the dark of the mouth; teeth; what one sees looking in."""
    img = blank()
    hide_patch(img, 0, 0, 10, 2, 2, 4, 25)
    hide_patch(img, 0, 2, 10, 2, 1, 4, 27)
    r, b = M['red'], M['bone']
    for x in range(6):
        img.putpixel((10 + x, 0), rgb('1a040c')); img.putpixel((10 + x, 1), rgb('240810'))
    for x, n_ in enumerate((2, 1, 0, 2, 1, 0, 1, 2, 1)):
        for y in range(n_):
            put(img, b, [(x, 4 + y, 7 if y == 0 else 6)])
    for x, n_ in enumerate((2, 1, 0, 1, 2, 0)):
        for y in range(n_):
            put(img, b, [(x, 6 + y, 6 if y == 0 else 5)])
    for y in range(8, N):
        for x in range(10):
            t = 1.4 + (nz(x, y, 289, 3, 2) - 0.5) * 1.6 + (1.2 if x in (4, 5) else 0) + (0.8 if y == 8 else 0)
            put(img, r, [(x, y, max(0, min(5, int(t + 0.5))))])
    return img


SKULL = tones('362e3a', '5a505c', '857a80', 'aea49e', 'd0c7b8', 'e8e0d0', 'faf5e6', n=9)


@block()
def terror_trophy():
    """The skull: its face, its side (what is to the right is before), its back and its top; under them the jaw from before, from the side and from behind."""
    img = blank()
    from tex8 import TOOTH, TEETH
    pit = tones('020104', '0a0612', '1b1229', n=7)                                       # the sockets have no bottom: the deeper, the blacker
    pal = {**{str(i): (SKULL, i) for i in range(9)}, 'k': (pit, 3), 'a': (pit, 0), 'b': (pit, 1), 'c': (pit, 2), 'd': (pit, 4), 'e': (pit, 6)}
    stamp(img, 0, 0, """
7887665
7bc6cb5
kab6bak
ekd5dke
565k543
""", pal)
    for x in (0, 1, 3, 4):
        img.putpixel((x + 1, 4), TOOTH[TEETH[0][x]])
    stamp(img, 7, 0, """
4556777
4566778
345546k
334435k
2334456
""", pal)
    stamp(img, 0, 5, """
6665544
5665443
5554433
4543332
3332221
""", pal)
    for y in range(7):                                                                  # the crown of the head: a seam runs over it
        for x in range(7):
            t = 3.0 - (x + y) * 0.10 + (_hash(x // 2, y, 281) - 0.5) * 1.0 - (0.8 if x == 3 + (y % 3 == 1) else 0)       # in the shade of the crown
            img.putpixel((7 + x, 5 + y), SKULL[max(1, min(8, int(t + 0.5)))])
    # three teeth over three, lightest along the line of the mouth, as on the Terror itself
    for y, row in enumerate(TEETH[1:]):
        for x, v in enumerate(row):
            img.putpixel((x, 10 + y), TOOTH[v])
        for i in range(5):                                                              # the side: what is to the right is before
            img.putpixel((9 - i, 10 + y), TOOTH[max(2, row[(4, 3, 4, 3, 4)[i]] - (i + 1) // 2)])
    stamp(img, 0, 13, """
33322
22211
22111
""", pal)
    for y in range(2, 4):                                                               # the dark under the skull
        for x in (14, 15):
            img.putpixel((x, y), rgb('1c1420'))
    return img


@block()
def terror_trophy_base():
    """The plinth of black stone with a line of gold let into it, the cushion's side, a tassel."""
    img = blank()
    b, g, v = B['black'], B['gold'], B['velvet']
    img.alpha_composite(slab(10, 10, b, 2, 5, seed=11, rough=1.0), (0, 0))
    for i in range(10):
        n_ = _hash(i, 1, 283) < 0.3
        put(img, g, [(i, 0, 5 - n_), (0, i, 5 - n_), (i, 9, 2 + n_), (9, i, 2 + n_)])
        put(img, b, [(i, 10, 5 if i % 4 else 6)])
    for x in range(8):
        put(img, M['violet'], [(x, 12, (5, 6, 6, 5, 5, 5, 4, 4)[x]), (x, 13, (3, 3, 4, 3, 3, 2, 2, 1)[x])])
    for x in (0, 7):
        put(img, g, [(x, 12, 5 if x == 0 else 4)])
    put(img, g, [(10, 0, 6)])
    return img


@block()
def terror_trophy_crown():
    """The cushion from above; the circlet with its red stone; wax, a cup of gold, a wick and fire, as on the Terror itself."""
    from tex8 import OLD_WAX, GLARE, CROWN_GOLD
    from px import mix
    img = blank()
    v, r = M['violet'], M['red']; g = tones(*['%02x%02x%02x' % q[:3] for q in CROWN_GOLD], n=9)
    for y in range(8):
        for x in range(8):
            c = min(x, y, 7 - x, 7 - y)
            t = 5.4 - (x + y - 7) * 0.22 - (1.0 if c == 0 else 0.0) - (1.6 if 2 <= x <= 5 and 2 <= y <= 6 else 0) + (nz(x, y, 285, 3, 3) - 0.5) * 1.6
            img.putpixel((x, y), v[max(1, min(7, int(t + 0.5)))])
    stamp(img, 0, 8, """
67655433
32212211
""", {str(i): (g, i) for i in range(9)})
    put(img, r, [(3, 8, 7), (4, 8, 5), (3, 9, 4), (4, 9, 3)])
    for i in range(8):                                                                  # the ring from above, open in the middle
        put(img, g, [(8 + i, 8, 6 if i < 5 else 5), (8, 8 + i, 6 if i < 5 else 5), (8 + i, 15, 3 if i < 5 else 2), (15, 8 + i, 3 if i < 5 else 2)])
    wax = lambda t: mix(OLD_WAX[int(max(0, min(4.99, t * 5)))], OLD_WAX[int(max(0, min(4.99, t * 5))) + 1], max(0, min(4.99, t * 5)) % 1)
    for side in range(2):                                                               # wax from before and from the side: one run from light to dull
        for y in range(6): img.putpixel((8 + side, y), wax(0.86 - y * 0.15 - side * 0.12))
    img.putpixel((12, 0), wax(0.98))
    for (x, y), k in {(14, 0): 9, (15, 0): 8, (14, 1): 6, (15, 1): 5, (14, 2): 7, (15, 2): 7, (14, 3): 7, (15, 3): 6, (12, 2): 3, (12, 3): 6, (13, 2): 2}.items(): img.putpixel((x, y), GLARE[k])   # brightest over the wick, red at the tip
    put(img, g, [(8, 6, 4), (9, 6, 3), (12, 4, 5), (13, 4, 5), (12, 5, 5), (13, 5, 4)])
    return img


def brazier(lit):
    img = stone('black', 223, chips=4)
    b = B['black']
    for x in range(10):
        put(img, b, [(x, 0, 6), (x, 1, 4), (x, 4, 1)])
        img.putpixel((x, 5), b[2])
    for y in range(6):
        for x in range(10, N):
            img.putpixel((x, y), b[1 if (x in (10, 15) or y in (0, 5)) else 2])
    for x in (1, 4, 7):
        put(img, 'gold', [(x, 2, 5), (x + 1, 2, 3)])
        shadow(img, x, 3, 2, 1, 0.3)
    for y in range(10, 16):
        put(img, b, [(6, y, 5), (7, y, 2)])
    for x in range(6):
        put(img, b, [(x, 14, 5), (x, 15, 2)])
    if lit:
        for x in range(10):
            put(img, M['ember'], [(x, 0, 6 if x % 3 else 7), (x, 1, 2 if x % 2 else 3)])
    e = M['ember']
    for y in range(8, N):
        for x in range(8, N):
            v = nz(x, y, 227, 2.7, 2.7) * 0.7 + _hash(x, y, 229) * 0.3
            if lit:
                img.putpixel((x, y), e[max(1, min(8, int(1.4 + v * 7.4 + 0.5)))])
            else:
                img.putpixel((x, y), tones('14121a', '211e28', '322e3a', '48434f', '625c66', n=6)[max(0, min(5, int(v * 6.2 + 0.2)))])
    return img


def brazier_top(lit):
    img = blank()
    b, e = B['black'], M['ember']
    cold = tones('14121a', '211e28', '322e3a', '48434f', '625c66', n=6)
    for y in range(3, 13):
        for x in range(3, 13):
            if x in (3, 12) or y in (3, 12):
                img.putpixel((x, y), b[6 if x + y < 12 else 5 if x + y < 17 else 4])
                continue
            v = nz(x, y, 227, 2.7, 2.7) * 0.7 + _hash(x, y, 229) * 0.3
            c = math.hypot(x - 7.5, y - 7.5) / 5.2
            img.putpixel((x, y), e[max(1, min(8, int(2.0 + v * 7.2 - c * 1.6 + 0.5)))] if lit else cold[max(0, min(5, int(v * 6.2 + 0.2)))])
    for x in range(3, 13):                                                   # the inner side over the coals
        img.putpixel((x, 0), (e[3] if x % 3 else e[2]) if lit else b[2]); img.putpixel((x, 1), (e[5] if x % 4 else e[4]) if lit else b[1])
        img.putpixel((x, 2), b[1])
    return img


@block()
def vigil_brazier_top():
    return brazier_top(False)


@block()
def vigil_brazier_lit_top():
    return brazier_top(True)


@block()
def vigil_brazier():
    return brazier(False)


@block()
def vigil_brazier_lit():
    return brazier(True)


# ------------------------------------------------------------------ the First Dream
@block()
def first_dream_base():
    v = [[0.55 + 0.30 * math.sin(((x + y) % 16) * math.pi / 8 + 0.4) + 0.42 * nz((x + y) % 16, (x - y) % 16, 233, 2, 5.3) for x in range(N)] for y in range(N)]
    img = paint(tidy(ranked(v, (6, 14, 24, 26, 18, 8, 4)), 0.1, 3), tones('8a5210', 'a96c18', 'c88b22', 'e2ac34', 'f3ca54', 'fce48a', n=7))
    g = B['gold']
    for x in range(N):
        a = 1 if _hash(x // 2, 12, 5) < 0.3 else 0
        put(img, g, [(x, 12, 6 - a), (x, 13, 2 - a), (x, 14, 5 - a), (x, 15, 1)])
    return img


@block()
def first_dream_core():
    img = blank()
    r = tones('f2b84a', 'f8cd62', 'fcdf80', 'fdeba4', 'fef5ca', 'fffdf0', 'ffffff', n=8)
    stamp(img, 0, 0, """
4653
6774
5763
3432
""", {str(i): (r, i) for i in range(8)})
    return img


@block()
def first_dream_orb():
    img = blank()
    r = tones('8670c8', '9f8bda', 'b9a8ea', 'd4c8f6', 'efe6fc', 'fff8e0', n=8)
    for y in range(6):
        for x in range(6):
            corner = x in (0, 5) and y in (0, 5)
            e = min(x, y, 5 - x, 5 - y)
            t = 5.4 - (x + y - 5) * 0.42 + (0.8 if e == 0 else -0.6)
            c = r[max(0, min(7, int(t + 0.5)))]
            img.putpixel((x, y), (c[0], c[1], c[2], 60 if corner else 150 if e == 0 else 70))
    for x, y, a in ((1, 1, 240), (2, 1, 170), (1, 2, 190), (4, 4, 130)):
        img.putpixel((x, y), (255, 255, 255, a))
    return img


@block()
def first_lectern():
    img = planks_('heart', 71, top=5)
    h = B['heart']
    for x in range(N):
        put(img, h, [(x, 0, 5 if _hash(x // 2, 0, 5) > 0.3 else 4), (x, 1, 2), (x, 14, 4), (x, 15, 0)])
    return img


@block()
def first_lectern_book():
    """The open book as it lies on the board: twelve pixels by ten, with the edges of its pages under it."""
    img = blank()
    v, p, ink = M['violet'], M['paper'], M['dusk']
    for y in range(3, 13):
        for x in range(2, 14):
            if x in (2, 13) or y in (3, 12):
                img.putpixel((x, y), v[4 if x + y < 14 else 3 if x + y < 21 else 2])
                continue
            left = x < 8
            u = (7 - x) if left else (x - 8)                                   # how far from the fold
            t = 7.4 - (2.0 if u == 0 else 0.9 if u == 1 else 0) - (0.0 if left else 0.6) - (0.6 if y == 11 else 0) - (0.6 if u == 4 else 0)
            img.putpixel((x, y), p[max(2, min(8, int(t + 0.5)))])
    for y, a, b_ in ((5, 3, 7), (7, 3, 6), (9, 3, 7), (5, 9, 13), (7, 9, 12)):   # lines of writing
        for x in range(a, min(b_, 13)):
            if x != 8 and x != 7:
                img.putpixel((x, y), blend(ink[4], p[6], 0.30 if _hash(x, y, 251) > 0.4 else 0.55))
    for x, y, t in ((10, 9, 6), (11, 9, 5), (9, 10, 5), (10, 10, 7), (11, 10, 4)):   # a small picture in gold
        img.putpixel((x, y), M['gold'][t])
    for y in range(9, 13):
        img.putpixel((12, y), M['red'][(5, 5, 4, 3)[y - 9]])                     # the ribbon
    for x in range(N):
        img.putpixel((x, 13), p[5 if x % 3 else 4]); img.putpixel((x, 14), p[4 if x % 4 else 5])
    return img


# ------------------------------------------------------------------ the headboard, the hourglass, incense
def headboard(kind):
    img = paint(planks_tones(83, joints=(5, 12, 2, 9), bh=4), B['walnut'])
    o = B['walnut']
    if kind == 'side':
        for x in range(N):
            put(img, o, [(x, 0, 6 if _hash(x // 2, 0, 9) > 0.3 else 5), (x, 15, 0)])
        return img
    if kind == 'back':
        return img
    lit = kind == 'lit'
    rim(img, 0, 0, 16, 16, o, 6, 0)
    g = M['gold'] if lit else o
    ring(img, 7.5, 7.5, 3.0, 4.35, g, 7 if lit else 5, 3 if lit else 0)
    for y in range(5, 11):
        for x in range(5, 11):
            if math.hypot(x - 7.5, y - 7.5) < 3.0:
                if lit:
                    img.putpixel((x, y), blend(o[2], rgb('ffd966'), 0.10 + 0.10 * (3 - math.hypot(x - 7.5, y - 7.5))))
                else:
                    shadow(img, x, y, 1, 1, 0.30 if x + y < 15 else 0.14)
    if lit:
        for x, y, t in ((7, 7, 8), (8, 7, 8), (7, 8, 8), (8, 8, 7), (7, 6, 6), (9, 8, 5), (6, 7, 6), (8, 9, 5)):
            img.putpixel((x, y), M['gold'][t])
    v = M['violet']
    base = 5 if lit else 2
    for cx, cy, sx, sy in ((2, 2, 1, 1), (13, 2, -1, 1), (2, 13, 1, -1), (13, 13, -1, -1)):         # corners let in with violet
        for i, j, t in ((0, 0, 1), (1, 0, 0), (0, 1, 0), (2, 0, -1), (0, 2, -1)):
            img.putpixel((cx + i * sx, cy + j * sy), v[base + t - (1 if cy > 8 else 0)])
    return img


@block()
def headboard_front():
    return headboard('front')


@block()
def headboard_front_lit():
    return headboard('lit')


@block()
def headboard_back():
    return headboard('back')


@block()
def headboard_side():
    return headboard('side')


@block()
def hourglass_frame():
    img = blank()
    g = B['gold']
    for x in range(8):
        put(img, g, [(x, 0, 6 if x % 5 else 7), (x, 1, 3 - (x > 5))])
    for y in range(10):
        put(img, g, [(9, y, (6, 5, 5, 4, 6, 5, 3, 4, 3, 2)[y])])
    img.alpha_composite(slab(8, 8, g, 3, 6, seed=9, rough=1.4), (0, 8))
    for x, y in ((2, 11), (3, 10), (4, 9)):
        put(img, g, [(x, y, 7)])
    return img


@block()
def hourglass_glass():
    """A bulb, five by three; the narrower ring where it draws in, three by one, and its top. The edges of the glass and the light on it; the rest is clear."""
    img = blank()
    g = {str(i): (M['glass'], i) for i in range(9)}
    stamp(img, 0, 0, """
76665
8...4
75443
""", g)
    stamp(img, 0, 4, "764", g)
    stamp(img, 0, 6, """
765
6.4
543
""", g)
    return img


@block()
def hourglass_sand():
    """Sand: its side, its top, and the thread of it that falls."""
    img = blank()
    r = tones('a08848', 'bba262', 'd2bb7e', 'e6d29c', 'f5e8c2', n=6)
    stamp(img, 0, 0, """
55435544
44324543
43215433
4...4332
4
5
4
3
4
5
4
""", {str(i): (r, i) for i in range(6)})
    return img


GRASS = tones('1f3f1a', '30592a', '47743a', '66934c', '8db466', 'b8d48c', n=7)


def incense_(lit):
    """The cone: two sides of each step, one beside the other, the tops to the right. Pressed grass, darker toward the foot; lit, its tip glows and is grey under it."""
    img = blank()
    e = M['ember']
    for u, dark in ((0, 0), (4, 1.3)):                                        # the lit side and the one turned away
        for y, w_ in ((0, 1), (1, 2), (2, 2), (3, 3), (4, 3)):
            for x in range(w_):
                t = 5.2 - y * 0.35 - x * 0.8 - dark + (_hash(x + u, y, 253) - 0.5) * 1.2
                img.putpixel((u + x, y), GRASS[max(0, min(6, int(t + 0.5)))])
        if lit:
            put(img, e, [(u, 0, 7 - int(dark))])
            for x in range(2):
                img.putpixel((u + x, 1), blend(e[(4, 3)[x]], M['iron'][4], 0.25 if dark == 0 else 0.45))
    for u, w_ in ((8, 3), (12, 2), (14, 1)):                                  # from above: each step is a ring round the next
        for y in range(w_):
            for x in range(w_):
                img.putpixel((u + x, y), GRASS[max(1, min(6, int(5.6 - (x + y) * 0.7 + 0.5)))])
    if lit:
        img.putpixel((14, 0), e[8])
        for x, y, t in ((12, 0, 5), (13, 0, 4), (12, 1, 4), (13, 1, 3)):
            img.putpixel((x, y), blend(e[t], M['iron'][4], 0.3))
    return img


@block()
def incense_dish():
    """The dish of clay: its side in row 0, the rim outside, inside and from above in rows 1 to 4, ash in it, and its bottom."""
    img = blank()
    c = tones('5e2c1c', '7c3f28', '985238', 'b2684a', 'c98062', 'dd9c80', n=7)
    for x in range(6):
        for y, t in ((0, 1.6), (1, 4.4), (2, 1.2), (3, 5.6), (4, 4.6)):
            img.putpixel((x, y), c[max(0, min(6, int(t - (x > 3) * 0.7 + (_hash(x, y, 255) - 0.5) * 1.0 + 0.5)))])
    for y in range(4):
        img.putpixel((7, y), c[(5, 5, 6, 5)[y]]); img.putpixel((8, y), c[(4, 3, 4, 3)[y]])
    a = tones('6a645c', '857f76', 'a09a90', 'b9b4aa', 'd2cec6', n=6)
    for y in range(6):
        for x in range(6):
            t = 3.0 + (nz(x, y, 257, 2.7, 2) - 0.5) * 3.2 - (1.2 if x == 1 or y == 1 else 0)
            img.putpixel((x, 8 + y), a[max(0, min(5, int(t + 0.5)))])
            img.putpixel((8 + x, 8 + y), c[2 if min(x, y, 5 - x, 5 - y) else 1])
    for x, y in ((2, 9), (4, 11), (3, 12)):                                   # crumbs of the grass
        img.putpixel((x, y), GRASS[4])
    return img


@block()
def incense():
    return incense_(False)


@block()
def incense_lit():
    return incense_(True)


@block()
def interpreter_book():
    img = blank()
    v, p = M['violet'], M['paper']
    for y in range(4, 12):
        for x in range(2, 14):
            if y in (4, 11) or x in (2, 13):
                img.putpixel((x, y), v[3 if x + y < 14 else 1])
                continue
            u = (7 - x) if x < 8 else (x - 8)
            t = 7.4 - (1.8 if u == 0 else 0.7 if u == 1 else 0) - (0.5 if x > 7 else 0) - (0.8 if y == 10 else 0)
            img.putpixel((x, y), p[max(2, min(8, int(t + 0.5)))])
    for x, y in ((4, 6), (5, 6), (4, 8), (5, 8), (6, 8), (9, 6), (10, 6)):
        img.putpixel((x, y), M['wood'][3])
    return put(img, M['gold'], [(10, 8, 6), (11, 8, 5), (10, 9, 5), (11, 9, 4), (11, 6, 5)])


@block()
def interpreter_top():
    img = paint([[min(4, max(2, c)) if c > 1 else 2 for c in r] for r in planks_tones(89, joints=None, bh=4)], B['dark_oak'])
    rim(img, 0, 0, 16, 16, 'dark_oak', 6, 0)
    for y in range(3, 13):
        for x in range(3, 13):
            if math.hypot(x - 7.5, y - 7.5) < 5.2:
                shadow(img, x, y, 1, 1, 0.34 if x + y < 12 else 0.24)
    ring(img, 7.5, 7.5, 5.1, 6.2, 'gold', 6, 1, every=8, other=M['violet'])
    # stars let into the wood, joined by a thread of brass
    b = M['brass']
    for x, y, t in ((5, 6, 5), (6, 5, 4), (7, 5, 4), (8, 5, 5), (9, 6, 4), (9, 7, 3), (8, 8, 4), (7, 9, 4), (8, 10, 3), (9, 10, 4)):
        img.putpixel((x, y), b[t])
    return put(img, M['gold'], [(5, 6, 7), (8, 5, 8), (9, 7, 6), (7, 9, 7), (10, 10, 7)])



# ------------------------------------------------------------------ lost things
@block('lost_crate', 'lost_crate_empty')
def lost_crates():
    out = []
    for empty in (False, True):
        r = tones('2a2119', '3a2e24', '4c3d2f', '5f4d3a', '735f47', '887256', n=7) if not empty else tones('1b1518', '272024', '342b2e', '433839', '524646', '61544f', n=7)
        img = paint(planks_tones(111, joints=None), r)
        for y in range(N):                                                    # two braces across, one over the other
            for x in range(N):
                a, b_ = x - y, x + y - 15
                if abs(b_) <= 1 and 2 < x < 13:
                    img.putpixel((x, y), r[5 if b_ < 0 else 4 if b_ == 0 else 2])
                elif abs(a) <= 1 and 2 < x < 13:
                    img.putpixel((x, y), r[5 if a > 0 else 4 if a == 0 else 2])
        for (x, y, w, h) in ((0, 0, 16, 3), (0, 13, 16, 3), (0, 0, 3, 16), (13, 0, 3, 16)):
            beam(img, x, y, w, h, r, 1, 5, seed=113)
        for x, y in ((1, 1), (13, 1), (1, 13), (13, 13)):
            put(img, 'silver', [(x, y, 5), (x + 1, y + 1, 1)])
        for i in range(3, 13):
            shadow(img, i, 3, 1, 1, 0.35); shadow(img, 3, i, 1, 1, 0.3)
        if empty:                                                             # stove in
            hole = ['..XXX.XX', '.XXXXXXX', 'XXXXXXXX', 'XXXXXXX.', 'XXXXXXXX', '.XXXXXXX', 'XXXXXXX.', '.XX.XX..']
            for j, row in enumerate(hole):
                for i, ch in enumerate(row):
                    if ch == 'X':
                        put(img, 'black', [(4 + i, 4 + j, 0 if j < 3 or i < 2 else 1)])
                    elif 0 < i < 7:
                        img.putpixel((4 + i, 4 + j), r[5])
        out.append(img)
    return out


@block('lost_pots', 'lost_pots_empty')
def lost_potteries():
    out = []
    for empty in (False, True):
        c = tones('5c2c1e', '7a3d2a', '985139', 'b2664a', 'c97f60', 'dd9c7c', n=7) if not empty else tones('2a1a1c', '3a2526', '4b3131', '5d3e3c', '6e4c48', '805c56', n=7)
        g = tones('1e5a62', '2e7a80', '4a9ea0', '74c0ba', n=5) if not empty else tones('1a2a34', '26394a', '34495a', '455c6c', n=5)
        img = blank()
        for y in range(N):
            for x in range(N):
                k = (x - 2) % 7                                               # round sides, seven pixels a pot
                t = (3.6, 5.2, 5.6, 4.4, 3.2, 2.0, 1.0)[k] + (nz(x, y, 121, 8, 1) - 0.5) * 1.6 - (0.7 if y == 15 else 0)
                img.putpixel((x, y), c[max(0, min(6, int(t + 0.5)))])
        for y in (2, 8, 14):                                                   # bands of glaze
            for x in range(N):
                k = (x - 2) % 7
                img.putpixel((x, y), g[max(0, min(4, (3, 4, 4, 3, 2, 1, 0)[k]))])
                shadow(img, x, y + 1, 1, 1, 0.22)
        if empty:
            for x, y, w, h in ((3, 3, 3, 3), (12, 4, 3, 3), (7, 11, 3, 3)):
                for j in range(h):
                    for i in range(w):
                        if (i, j) not in ((0, 0), (w - 1, h - 1)):
                            put(img, 'black', [(x + i, y + j, 0 if j == 0 or i == 0 else 1)])
                img.putpixel((x, y), c[6]); img.putpixel((min(15, x + w - 1), min(15, y + h - 1)), c[5])
        out.append(img)
    return out


@block('lost_rags', 'lost_rags_empty')
def lost_cloths():
    out = []
    from tex8b import cells, nearest
    pts = cells(131, 9, jitter=0.9)
    dusk = tones('201e34', '2d2b46', '3c3a59', '4d4b6e', '605e84', '75739a', n=6)
    kept = {2: tones('164246', '1f5a5e', '2c767a', '3f9698', '5cb6b4', '86d2cc', n=6), 5: tones('4a1626', '671f34', '882c44', 'a83e56', 'c4586c', 'dc7c88', n=6),
            7: tones('5c4012', '7a581a', '9b7424', 'bb9232', 'd6b04a', 'ecce74', n=6)}
    for empty in (False, True):
        img = blank()
        for y in range(N):
            for x in range(N):
                a, b_ = nearest(x + 0.5, y + 0.5, pts)
                ramp = dusk if empty or a[1] not in kept else kept[a[1]]
                gap = b_[0] - a[0]
                # each rag lies over the next in soft folds that run aslant
                fold = math.sin((x * 0.5 + y * 0.9) + a[1] * 1.3) * 0.55
                t = 2.6 + fold + (a[2] * 0.30 + a[3] * 0.42)
                if gap < 0.8:
                    t = 0.2 if a[3] < 0.5 else 1.2
                elif gap < 1.7 and a[2] + a[3] > 0.8:
                    t += 0.9
                img.putpixel((x, y), ramp[max(0, min(5, int(t + 0.5)))])
        out.append(img)
    return out


@block('lost_trunk', 'lost_trunk_empty')
def lost_trunks():
    out = []
    for empty in (False, True):
        v = tones('2c1a42', '3c2558', '4e3270', '624288', '77549e', '8e6ab4', n=7) if not empty else tones('1a1228', '241a36', '302344', '3d2e54', '4a3a62', '584872', n=7)
        img = paint(stone_tones(127, cx=5, cy=2.6, shares=(5, 16, 30, 30, 14, 5), chips=2), v)
        g = 'gold' if not empty else tones('2c2016', '3a2c1e', '4a3a28', '5c4a34', n=8)
        metal(img, 0, 0, 16, 1, g, 5, 5); metal(img, 0, 15, 16, 1, g, 2, 2, under=False)
        for x in (3, 12):
            for y in range(1, 15):
                r = ramp_of(g)
                img.putpixel((x, y), r[5 if y % 4 else 6])
                shadow(img, x + 1, y, 1, 1, 0.34)
        for x in range(N):
            put(img, 'black', [(x, 7, 1)])
            if x not in (3, 12):
                img.putpixel((x, 8), v[5 if _hash(x // 2, 8, 3) > 0.3 else 4])
        rim(img, 7, 6, 2, 4, 'gold' if not empty else 'black', 6 if not empty else 2, 2 if not empty else 0)
        put(img, 'black', [(7, 8, 0)])
        out.append(img)
    return out


# ------------------------------------------------------------------ the heart of a memory, wound of thread
YARN = tones('4c3a92', '6250aa', '7a67c0', '9380d4', 'ad9be4', 'c9baf2', n=7)


def wound(x, y):
    """Thread laid over and under by twos, each strand round."""
    a = ((x // 2) + (y // 2)) % 2 == 0
    t = (4.6 if y % 2 == 0 else 3.0) if a else (3.2 if x % 2 == 0 else 1.6)
    end = (x % 2 == 0 and a) or (y % 2 == 0 and not a)
    return t + (0.4 if end else -0.3) + (_hash(x // 2, y // 2, 135) - 0.5) * 1.2


@block()
def memory_heart_knot():
    """A quarter of a ball of thread, from before, from above and from below: wound three ways, one winding over another, with a golden thread in the last."""
    import numpy as np
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    yarn = tones('1d1244', '37257c', '5a41b2', '8267d6', 'ac93f0', 'd8c8ff', n=12)
    gold = tones('6a3c12', 'a8691e', 'dd9f35', 'f8cd5e', 'fff1b6', n=9)
    axes = [np.array(v, float) / np.linalg.norm(v) for v in ((0.30, 1.0, 0.18), (0.80, 0.62, -0.20), (-0.55, 0.80, 0.10))]
    R = 11.0

    def way(n):
        """Which winding lies on top here, which of its threads, and where across the thread."""
        for k, low, high in ((2, -0.42, 0.14), (1, -0.20, 0.42), (0, -9.0, 9.0)):
            d = float(n @ axes[k])
            if low < d < high:
                t = (d - max(low, -1.0)) * R / 3.0
                return k, math.floor(t), t - math.floor(t), d - low < 0.07 or high - d < 0.07
        return 0, 0, 0.5, False

    def lay(u, v, n, dark=0.0):
        n = n / max(1e-6, np.linalg.norm(n))
        k, which, across, edge = way(n)
        t = 6.2 + n[1] * 3.2 + (-1.3 if across < 0.30 else 0.7 if across > 0.55 else 0.1) - (1.0 if edge and k else 0.0) - dark + (_hash(u // 2, v // 2, 139) - 0.5) * 0.5 - (0.8 if k == 0 else 0.0)
        if k == 2 and which == 1:
            img.putpixel((u, v), gold[max(1, min(8, int(t * 0.62 + 1.4)))])
        else:
            img.putpixel((u, v), yarn[max(0, min(11, int(t + 0.5)))])
    for y in range(32):
        for x in range(16):                                                             # from before
            X, Y = x + 0.5 - 16, y + 0.5 - 15
            q = R * R - X * X - Y * Y
            lay(x, 31 - y, np.array([X, Y, -math.sqrt(q) if q > 0 else -1.0]), 0.0 if q > 0 else 0.6)
    for z in range(16):
        for x in range(16):
            X, Z = x + 0.5 - 16, z + 0.5 - 16
            q = R * R - X * X - Z * Z
            lay(16 + x, z, np.array([X, math.sqrt(q) if q > 0 else 1.0, Z]), 0.4)         # from above
            lay(16 + x, 31 - z, np.array([X, -(math.sqrt(q) if q > 0 else 1.0), Z]), 1.0)  # from below
    return img


@block()
def memory_heart_base():
    img = stone('bark', 137, shares=(4, 13, 30, 32, 16, 5), chips=4)
    b = B['bark']
    for x in range(N):
        put(img, b, [(x, 12, 6 if _hash(x // 2, 12, 3) > 0.3 else 5), (x, 15, 0)])
        k = x % 4
        put(img, 'gold', [(x, 13, 6)] if k == 0 else [(x, 13, 4)] if k == 1 else [])
        if k > 1:
            put(img, b, [(x, 13, 1)])
        shadow(img, x, 14, 1, 1, 0.22)
    return img


@block()
def memory_pin():
    img = blank()
    t, g = M['teal'], B['gold']
    head = ('8765', '6543', '4321')
    for j, row in enumerate(head):
        for i, ch in enumerate(row):
            img.putpixel((i, j), t[int(ch)])
    for j, row in enumerate(('7876', '8765', '7654', '5432')):
        for i, ch in enumerate(row):
            img.putpixel((4 + i, j), t[int(ch)])
    for y in range(8, N):
        put(img, g, [(7, y, 7 - (y - 8) * 5 // 8), (8, y, max(1, 5 - (y - 8) * 4 // 8))])
    return img


# ------------------------------------------------------------------ things that hang
def mobile_(lit):
    """Sticks, hoop and thread, and the pieces of the four charms: a star, a moon, a cloud, a bell. Full, they are of gold and light."""
    img = blank()
    o, p = B['walnut'], M['pale']
    for x in range(11):
        g = 1 if _hash(x // 2, 1, 259) < 0.35 else 0
        put(img, o, [(x, 0, 6 - g), (x, 1, 3 - g)])
    put(img, o, [(11, 0, 5), (3, 0, 4), (8, 1, 1)])
    for x in range(4):
        put(img, M['lilac'], [(x, 2, (7, 6, 6, 5)[x]), (x, 3, (4, 4, 3, 3)[x])])
    for y in range(16):
        c = p[7 if y % 3 else 5]
        img.putpixel((14, y), c); img.putpixel((15, y), c)
    star, moon = (M['gold'], M['gold']) if lit else (M['violet'], M['wax'])
    k = 1 if lit else 0
    put(img, star, [(0, 5, 7 + k), (0, 6, 6 + k), (0, 7, 4 + k), (0, 9, 6 + k), (1, 9, 7 + k), (2, 9, 4 + k)])
    put(img, moon, [(5, 5, 6 + k), (5, 6, 7 + k), (5, 7, 6 + k), (5, 8, 4 + k), (6, 5, 6 + k), (6, 8, 4 + k)])
    cl = M['cloud']
    for x in range(4):
        put(img, cl, [(8 + x, 5, (8, 7, 8, 7)[x]), (8 + x, 6, (6, 5, 5, 4)[x]), (8 + x, 8, (8, 8, 7, 7)[x])])
    if lit:
        for x, y in ((8, 6), (10, 5), (11, 6), (9, 8)):
            img.putpixel((x, y), blend(img.getpixel((x, y)), M['gold'][7], 0.55))
        for x, y in ((0, 6), (1, 9), (5, 6)):
            img.putpixel((x, y), rgb('fffdf0'))
    b = M['gold'] if lit else M['brass']
    put(img, b, [(12, 5, 6 + k), (13, 5, 4 + k), (12, 6, 5 + k), (13, 6, 3 + k), (12, 8, 3 + k)])
    return img


@block()
def mobile():
    return mobile_(False)


@block()
def mobile_lit():
    return mobile_(True)


@block()
def wind_chimes():
    """The knob and the disc of wood, thread, the clapper; a tube with its top light and the hole of its lower end; the paper moon that takes the wind."""
    img = blank()
    o, d, g, p = B['walnut'], B['dark_oak'], M['brass'], M['pale']
    put(img, o, [(0, 0, 5), (1, 0, 4), (2, 0, 3)])
    img.alpha_composite(slab(3, 3, o, 3, 5, seed=5, rough=0.8), (0, 1))
    for x in range(7):
        put(img, o, [(4 + x, 0, 4 if x % 3 else 3)])
    img.alpha_composite(slab(7, 7, o, 2, 5, seed=9, rough=1.0), (4, 1))
    for x, y in ((5, 2), (9, 2), (5, 6), (9, 6)):                              # where the threads go through
        put(img, d, [(x, y, 0)])
    put(img, o, [(0, 5, 5), (1, 5, 3), (0, 6, 5), (1, 6, 4), (0, 7, 4), (1, 7, 2)])
    for y in range(8):                                                        # rows count from the lower end up
        put(img, g, [(12, y, max(2, 8 - y * 5 // 7 if y else 8)), (13, y, max(1, 6 - y * 5 // 7))])
    put(img, g, [(12, 3, 8)])
    for y in range(16):
        c = p[7 if y % 3 else 5]
        img.putpixel((14, y), c); img.putpixel((15, y), c)
    stamp(img, 0, 9, """
.76
75.
74.
.53
""", {str(i): (M['wax'], i) for i in range(9)})
    return img


@block()
def bed_leash():
    """The plate and its bolts, the stake, its head; three turns of leather, the loop and the knot."""
    img = blank()
    s = M['steel']
    l = tones('3c2012', '54301c', '6e4428', '8a5a38', 'a8744c', 'c69468', n=7)
    for x in range(6):
        put(img, s, [(x, 0, (5, 4, 4, 4, 3, 3)[x])])
    img.alpha_composite(slab(6, 6, s, 3, 6, seed=3, rough=1.0), (0, 1))
    for x, y in ((1, 2), (4, 2), (1, 5), (4, 5)):
        put(img, s, [(x, y, 8 if (x, y) == (1, 2) else 7)])
    for y in range(9):
        w_ = 1 if _hash(1, y, 261) < 0.3 else 0
        put(img, s, [(7, y, 6 - w_), (8, y, 4 - w_), (9, y, 4 - w_), (10, y, 2)])
    stamp(img, 12, 0, """
765
432
876
765
653
432
321
210
""", {str(i): (s, i) for i in range(9)})
    for y in range(3):                                                        # each turn is a round strap: light above, dark below, its strands aslant
        for x in range(8):
            t = (5.2, 4.0, 2.2)[(x + y * 0) % 3] - (0.0 if x < 4 else 1.0) - (y == 2) * 0.6 + (y == 0) * 0.5 + (0.6 if (x + 2 * y) % 3 == 0 else -0.4)
            img.putpixel((x, 8 + y), l[max(0, min(6, int(t + 0.5)))])
    for u in (0, 4):
        for y in range(4):
            for x in range(4):
                e = min(x, y, 3 - x, 3 - y)
                img.putpixel((u + x, 12 + y), l[max(0, min(6, int((5.0 if e == 0 else 2.4) - (x + y) * 0.35 - (1.6 if u else 0) + 0.5)))])
    for y in range(3):
        put(img, l, [(9, 10 + y, (5, 4, 3)[y]), (10, 10 + y, (4, 3, 2)[y])])
    for y in range(3):
        for x in range(2):
            put(img, l, [(12 + x, 10 + y, max(1, 6 - x * 2 - y))])
    return img


def lantern_atlas(metal_, inside, picture, pal, glow_):
    """A lantern laid out as the game lays its own: the body 6 by 7 at 0,2, its top at 0,9, the cap at 1,0, the chain at 11,1."""
    img = blank()
    r = metal_
    body = """
bcccba
cPPPPa
cPPPPa
cPPPPa
cPPPPa
cPPPPa
baaaaa
"""
    # the frame is lit on its left and upper bars
    t = {'a': 1, 'b': 3, 'c': 5}
    for j, row in enumerate(body.strip('\n').split('\n')):
        for i, ch in enumerate(row):
            if ch == 'P':
                d = math.hypot(i - 2.5, (j - 3) * 0.9)
                img.putpixel((i, 2 + j), inside[max(0, min(len(inside) - 1, int(glow_ - d * 1.35 + 0.5)))])
            else:
                img.putpixel((i, 2 + j), r[t[ch]])
    stamp(img, 1, 3, picture, pal)
    img.alpha_composite(slab(6, 6, r, 1, 5, seed=5, rough=0.8), (0, 9))
    for y in range(11, 13):
        for x in range(2, 4):
            img.putpixel((x, y), r[4 if x + y < 15 else 3])
    for x, a, b_ in ((1, 5, 4), (2, 5, 3), (3, 4, 2), (4, 2, 1)):
        img.putpixel((x, 0), r[a]); img.putpixel((x, 1), r[b_])
    # links of the chain: one seen flat, the next edge on
    for y in range(1, 12):
        k = (y - 1) % 4
        if k in (0, 2):
            img.putpixel((12, y), r[4 if k == 0 else 2])
        if k == 1:
            img.putpixel((11, y), r[5]); img.putpixel((13, y), r[3])
        if k == 2:
            img.putpixel((11, y), r[4]); img.putpixel((13, y), r[2])
        if k == 0 and y > 1:
            img.putpixel((12, y), r[3])
        if k == 3:
            img.putpixel((12, y), r[3])
    return img


@block()
def moth_lantern():
    return lantern_atlas(tones('23222e', '34333f', '474654', '5e5d6c', '787787', '9696a4', n=7), tones('c89a3c', 'e8c060', 'f8dc84', 'fdeeb0', 'fffbe0', n=6), """
.....
g..g
hvvh
.lk.
....
""".replace('.....\n', '....\n'), {'g': (M['gold'], 4), 'h': (M['gold'], 3), 'v': (M['violet'], 1), 'l': (M['violet'], 4), 'k': (M['violet'], 3)}, 5.0)


@block()
def night_light():
    return lantern_atlas(tones('6e3c0c', '94581a', 'b87a28', 'd89c3a', 'f0bf58', 'fcdf8c', n=7), tones('e08c1c', 'f6ae34', 'fdcf5c', 'fee994', 'fffbdc', n=6), """
....
.nn.
.n..
.nn.
....
""", {'n': (M['wood'], 1)}, 5.0)


@block('night_candle', 'night_candle_lit')
def night_candles():
    out = []
    w = tones('1b2656', '263878', '35509c', '4a6ebc', '6b92d8', '9abcee', 'd2e6fc', n=8)
    for lit in (False, True):
        img = blank()
        # four sides two pixels wide: north, south, east, west; wax has run down some of them further than others
        base = {0: 4.4, 1: 3.0, 2: 4.0, 3: 2.6, 4: 4.8, 5: 3.6, 6: 3.4, 7: 2.0}
        run = {0: 3, 1: 1, 2: 1, 3: 4, 4: 2, 5: 1, 6: 1, 7: 3}
        for x in range(8):
            for y in range(7):
                t = base[x] - y * 0.42 + (1.9 if y == 0 else 1.1 if y < run[x] else -0.7 if y == run[x] else 0.0) + (0.7 if lit and y < 2 else 0)
                img.putpixel((x, y), w[max(0, min(7, int(t + 0.5)))])
        for x, y, t in ((8, 0, 6), (9, 0, 5), (8, 1, 5), (9, 1, 4), (8, 2, 2), (9, 2, 1), (8, 3, 1), (9, 3, 0)):
            img.putpixel((x, y), w[min(7, t + (1 if lit and y < 2 else 0))])
        if lit:
            img.putpixel((10, 0), rgb('fff3c4')); img.putpixel((10, 1), rgb('ff8a5c'))
        else:
            img.putpixel((10, 0), M['dusk'][2]); img.putpixel((10, 1), M['dusk'][0])
        out.append(img)
    return out


# ------------------------------------------------------------------ the music box
@block()
def music_box_side():
    img = paint(planks_tones(141, joints=None), B['walnut'])
    o = B['walnut']
    # rows 11 to 15 are the side of the box, 9 and 10 the side of its lid, what is above them its bottom
    for x in range(N):
        g = 1 if _hash(x // 2, 1, 7) < 0.3 else 0
        put(img, o, [(x, 9, 5 - g), (x, 11, 5 - g), (x, 12, 4 - g), (x, 13, 4 - g), (x, 14, 3 - g)])
        put(img, 'gold', [(x, 10, 5 if x < 9 else 4), (x, 15, 2)])
    for x in (3, 12):
        put(img, 'gold', [(x, 11, 5 if x == 3 else 3), (x, 12, 4 if x == 3 else 3), (x, 13, 4 if x == 3 else 2), (x, 14, 3 if x == 3 else 1)])
    # a small sun let into the front, its rays reaching to both sides
    return put(img, 'gold', [(7, 12, 7), (8, 12, 6), (7, 13, 6), (8, 13, 4), (5, 13, 5), (10, 13, 4), (6, 12, 3), (9, 12, 2), (6, 14, 2), (9, 14, 2)])


@block()
def music_box_lid():
    img = paint(planks_tones(145, joints=None), B['walnut'])
    rim(img, 3, 4, 10, 8, 'gold', 6, 2)
    for y in range(5, 11):
        for x in range(4, 12):
            if y == 5 or x == 4:
                shadow(img, x, y, 1, 1, 0.34)
    return put(img, 'gold', [(8, 6, 7), (7, 6, 6), (6, 7, 6), (7, 7, 4), (6, 8, 5), (7, 8, 3), (7, 9, 4), (8, 9, 3), (9, 6, 4), (9, 9, 2), (10, 7, 6)])


@block()
def music_box_inside():
    # red velvet, the comb of the works and the pinned roller
    img = paint(tidy(ranked(even([[nz(x, y, 147, 3, 2) * 0.6 + _hash(x, y, 149) * 0.4 for x in range(N)] for y in range(N)]), (6, 18, 32, 28, 12, 4)), 0.1, 2),
                tones('3a0c18', '4e1222', '641a2c', '7c2438', '933246', 'aa4656', n=6))
    rim(img, 3, 4, 10, 8, 'walnut', 5, 1)
    sunk(img, 4, 5, 8, 6, 0.4)
    s, g = M['steel'], B['gold']
    for x in range(5, 11):
        img.putpixel((x, 9), s[7 if x % 2 else 5]); img.putpixel((x, 8), s[6 if x % 2 else 2])
        img.putpixel((x, 6), g[5 if x % 2 else 4]); img.putpixel((x, 7), g[2 if x % 3 else 6])
    return img


@block()
def music_box_parts():
    """The drum with its pins, the comb, the plate, and the dancer: her skirt, her body, her head, her arms."""
    img = blank()
    g, st, c, v = B['gold'], M['steel'], M['cloud'], M['lilac']
    for x in range(6):                                                        # the drum: its side, and from above
        put(img, g, [(x, 0, 6), (x, 1, 3), (x, 2, 5), (x, 3, 6)])
    for x, y, t in ((1, 0, 7), (4, 1, 6), (0, 2, 7), (3, 2, 7), (5, 3, 7), (2, 3, 7)):
        put(img, g, [(x, y, t)])
    for x, y in ((2, 0), (5, 1), (1, 2), (4, 2), (3, 3), (0, 3)):             # each pin throws a shadow beside it
        put(img, g, [(x, y, 2)])
    stamp(img, 7, 0, """
52
31
""", {str(i): (g, i) for i in range(8)})
    for x in range(6):
        put(img, st, [(x, 4, 7 if x % 2 == 0 else 3), (x, 5, 4 if x % 2 == 0 else 2)])
    put(img, g, [(10, 0, 6), (11, 0, 5), (12, 0, 4)])
    img.alpha_composite(slab(3, 3, g, 3, 6, seed=3), (10, 1))
    put(img, c, [(14, 0, 5), (14, 1, 4)])
    put(img, v, [(0, 7, 7), (1, 7, 5), (2, 7, 6)])                             # the skirt: folds, and lighter from above
    for y in range(3):
        for x in range(3):
            put(img, v, [(x, 8 + y, 8 if (x, y) == (1, 1) else 7 if x + y < 2 else 6 if x + y < 4 else 5), (4 + x, 8 + y, 3)])
    put(img, v, [(8, 7, 8), (8, 8, 6), (9, 7, 6), (9, 8, 5)])
    skin, hair = tones('a8785c', 'c89878', 'e4b898', 'f6d4b8', n=6), M['wood']
    img.putpixel((8, 9), skin[4])                                             # the head, one pixel to a side: a face before, hair on the other sides
    put(img, hair, [(9, 9, 4), (10, 9, 3)])
    img.putpixel((8, 11), skin[4])
    return img


# ------------------------------------------------------------------ boards that carry notes
def note(img, x, y, w, h, pin='gold', lines=(1,)):
    p = B['parchment']
    for j in range(h):
        for i in range(w):
            t = 5.6 - (i / w) * 1.2 - (j / h) * 1.5
            if (i, j) == (w - 1, h - 1):
                t = 2
            img.putpixel((x + i, y + j), p[max(1, min(6, int(t + 0.5)))])
        shadow(img, x + w, y + j + 1, 1, 1, 0.35)
    shadow(img, x + 1, y + h, w - 1, 1, 0.35)
    for j in lines:
        for i in range(1, w - 1):
            if _hash(x + i, y + j, 151) > 0.12:
                img.putpixel((x + i, y + j), M['wood'][3 if i < w - 2 else 4])
    put(img, pin, [(x + w // 2, y, 6)])
    return img


@block()
def order_board_back():
    return planks_(seed=7, joints=(9, 4, 12, 2))


@block()
def order_board_front():
    img = planks_(seed=7, joints=(9, 4, 12, 2))
    note(img, 2, 1, 5, 5, lines=(1, 3)); note(img, 9, 0, 5, 5, lines=(1, 3)); note(img, 6, 6, 6, 4, lines=(1,))
    return put(img, M['red'], [(10, 8, 5), (9, 8, 3)])


@block()
def trial_board_front():
    img = boards_up('dusk', 153, joints=None)
    d = B['dusk']
    for x in range(N):
        put(img, d, [(x, 0, 6 if _hash(x // 2, 0, 3) > 0.3 else 5), (x, 1, 4), (x, 9, 1)])
    for x, w, h in ((2, 3, 6), (6, 4, 7), (11, 3, 6)):
        note(img, x, 1, w, h, lines=(h - 2,))
    v = M['violet']
    for x, y, t in ((3, 2, 5), (2, 3, 4), (3, 3, 6), (3, 4, 3), (7, 2, 6), (8, 3, 5), (7, 4, 4), (8, 5, 3), (12, 2, 5), (12, 3, 6), (13, 3, 4), (12, 4, 3)):
        img.putpixel((x, y), v[t])
    for y in range(10, N):
        for x in range(N):
            if y >= 13:
                img.putpixel((x, y), CLEAR)
            else:
                put(img, d, [(x, y, 4 - (y - 10))])
    return like(img, 'trial_board_front')


# ------------------------------------------------------------------ chests: the lid above, the box below
def chest(wood, seed, strap, posts, lid, seam_, bands=()):
    """rows lid[0]..lid[1]-1 show on the lid's side, those from lid[1] on the box's."""
    img = paint(planks_tones(seed, joints=(4, 11, 8, 2)), ramp_of(wood))
    r = ramp_of(wood)
    top = len(r) - 1
    y0, y1 = lid
    for x in range(N):
        g = 1 if _hash(x // 2, y0, 3) < 0.3 else 0
        img.putpixel((x, y0), r[top - g]); img.putpixel((x, y1 - 1), r[1]); img.putpixel((x, y1), r[top - 1 - g]); img.putpixel((x, 15), r[0])
    for y in bands:
        metal(img, 0, y, 16, 1, strap, 5, 5)
    for x in posts:
        s = ramp_of(strap)
        for y in range(0, 16):
            t = 5 if x < 8 else 4
            img.putpixel((x, y), s[t + (1 if y in (y0, y1) else 0) - (2 if y in (15, y1 - 1) else 0)])
            if x + 1 < N:
                shadow(img, x + 1, y, 1, 1, 0.34)
    for x in range(N):
        if x not in posts:
            put(img, seam_, [(x, y1 - 1, 0)])
    return img


def lid_top(wood, seed, strap, posts, cross=()):
    img = paint(planks_tones(seed, joints=(5, 12, 9, 3)), ramp_of(wood))
    rim(img, 0, 0, 16, 16, strap, 6, 2)
    s = ramp_of(strap)
    for x in posts:
        for y in range(1, 15):
            img.putpixel((x, y), s[4 if y % 4 else 5])
            shadow(img, x + 1, y, 1, 1, 0.3)
    for y in cross:
        for x in range(1, 15):
            img.putpixel((x, y), s[5 if x % 4 else 6])
            shadow(img, x, y + 1, 1, 1, 0.3)
    return img


TWIN = tones('1a1534', '262046', '342c5a', '433a70', '544a86', '675d9c', n=7)


@block()
def twin_chest_side():
    img = chest(TWIN, 161, 'teal', (2, 13), (4, 7), 'black', bands=(9,))
    return img


@block()
def twin_chest_front():
    img = chest(TWIN, 161, 'teal', (2, 13), (4, 7), 'black')
    t = B['teal']
    # two sickles that look at one another: what is put in one chest is in the other
    for x, y, k in ((6, 10, 6), (5, 11, 6), (5, 12, 5), (6, 13, 4), (9, 10, 5), (10, 11, 5), (10, 12, 4), (9, 13, 3), (6, 11, 1), (6, 12, 1), (9, 11, 0), (9, 12, 0)):
        img.putpixel((x, y), t[k]) if k > 1 else shadow(img, x, y, 1, 1, 0.45)
    gem(img, 7, 0, 2, 4, t, 7, 3)
    for y in range(7, 9):
        for x in range(7, 9):
            img.putpixel((x, y), t[(6, 4)[x - 7] - (y - 7)])
    return img


@block()
def twin_chest_top():
    img = lid_top(TWIN, 163, 'teal', (), cross=(7,))
    t = B['teal']
    for x, y, k in ((5, 3, 6), (4, 4, 6), (5, 5, 4), (10, 10, 5), (11, 11, 5), (10, 12, 3)):
        img.putpixel((x, y), t[k])
    return img


@block()
def rapids_chest_side():
    return chest('planks', 7, 'gold', (1, 14), (3, 6), 'bark', bands=(11,))


@block()
def rapids_chest_front():
    img = chest('planks', 7, 'gold', (1, 14), (3, 6), 'bark', bands=(11,))
    gem(img, 7, 0, 2, 4, 'gold', 7, 3)
    rim(img, 6, 6, 4, 3, 'gold', 6, 2)
    put(img, 'black', [(7, 7, 0), (8, 7, 1)])
    return img


@block()
def rapids_chest_top():
    return lid_top('planks', 9, 'gold', (4, 11), cross=(7,))


TRIAL = tones('2a2348', '3a315c', '4c4272', '5f5487', '73689c', '897eb0', n=7)


def ribbon(img, y):
    """A band of violet cloth with gold beads, two pixels high."""
    v = M['violet']
    for x in range(N):
        put(img, v, [(x, y, 6 if x % 4 == 0 else 5), (x, y + 1, 3 if x % 4 else 4)])
        if x % 4 == 2:
            put(img, 'gold', [(x, y, 6), (x, y + 1, 3)])
    shadow(img, 0, y + 2, 16, 1, 0.34)
    return img


@block()
def trial_chest_side():
    img = chest(TRIAL, 171, M['copper'], (2, 13), (3, 6), 'black')
    return ribbon(img, 8)


@block()
def trial_chest_front():
    img = ribbon(chest(TRIAL, 171, M['copper'], (2, 13), (3, 6), 'black'), 8)
    r = M['red']
    gem(img, 7, 0, 2, 4, r, 6, 2)
    for x, y, t in ((7, 7, 6), (8, 7, 5), (6, 8, 6), (7, 8, 7), (8, 8, 5), (9, 8, 4), (6, 9, 5), (7, 9, 5), (8, 9, 4), (9, 9, 2), (7, 10, 3), (8, 10, 2)):
        img.putpixel((x, y), r[t])
    return img


@block()
def trial_chest_top():
    img = woven(paint(planks_tones(173, joints=None), TRIAL), False)
    rim(img, 0, 0, 16, 16, M['copper'], 6, 2)
    rim(img, 1, 1, 14, 14, M['copper'], 4, 3)
    return sunk(img, 2, 2, 12, 12, 0.34)


@block('rapids_flag_start', 'rapids_flag_finish')
def rapids_flags():
    out = []
    for ramp in (tones('4a64a8', '6684c4', '88a6de', 'acc6f0', 'd2e4fb', 'f4faff', n=7), B['gold']):
        img = blank()
        cut = (6, 6, 5, 4, 4, 5, 6, 6)
        for y in range(8):
            for x in range(cut[y]):
                wave = math.sin(x * 1.15 + y * 0.35) * 1.3
                t = 3.9 + wave - y * 0.12 + (0.9 if y == 1 else 0) - (0.9 if y == 7 else 0)
                r = ramp
                if len(out) == 1 and ((x // 2) + (y // 2)) % 2:               # the last gate has a chequered flag
                    r, t = B['parchment'], t + 0.6
                elif not out and y in (3, 4):                                  # the first a white band
                    t += 1.8
                img.putpixel((x, y), r[max(0, min(len(r) - 1, int(t + 0.5)))])
        out.append(like(img, 'rapids_flag_start'))
    return out


# ------------------------------------------------------------------ the bed
def quilt(x, y, seed=181):
    t = 3.0 + (nz(x, y, seed, 4, 2.7) - 0.5) * 2.6 + (0.5 if (x + y) % 8 == 0 else 0)
    return t


@block()
def sleep_bed_foot():
    img = blank()
    v, w = B['velvet'], B['wool']
    for y in range(N):
        for x in range(N):
            if y < 3:                                                          # the sheet turned down over the blanket
                img.putpixel((x, y), w[(4, 3, 1)[y] - (1 if _hash(x // 2, y, 183) < 0.3 else 0)])
            else:
                t = quilt(x, y) - (1.4 if y == 3 else 0) - (0.8 if y == 15 else 0) + (0.8 if x == 1 else -0.8 if x == 14 else 0)
                img.putpixel((x, y), v[max(0, min(6, int(t + 0.5)))])
    for x in range(1, N, 3):
        put(img, 'gold', [(x, 1, 5), ((x + 1) % N, 1, 3)])
    g = M['gold']
    moon = """
..467.
.476..
.77...
577...
577...
476..4
.4765.
..443.
"""
    for j, row in enumerate(moon.strip('\n').split('\n')):
        for i, ch in enumerate(row):
            if ch != '.':
                img.putpixel((4 + i, 5 + j), g[int(ch)])
    return put(img, g, [(11, 5, 7), (12, 6, 5), (11, 7, 5), (10, 6, 6), (11, 6, 8), (3, 13, 6), (13, 10, 6), (12, 13, 5), (3, 6, 5)])


@block()
def sleep_bed_side():
    img = blank()
    v, w = B['velvet'], B['wool']
    p = planks_()
    for y in range(N):
        for x in range(N):
            if y >= 10:
                img.putpixel((x, y), p.getpixel((x, y)))
                continue
            t = quilt(x, y) - (y - 6) * 0.3
            img.putpixel((x, y), v[max(0, min(6, int(t + 0.5)))])
    for x in range(N):
        put(img, w, [(x, 6, 4 if _hash(x // 2, 6, 3) > 0.3 else 3)])
        if x % 3 == 0:
            put(img, 'gold', [(x, 6, 5)])
        shadow(img, x, 7, 1, 1, 0.3)
        put(img, v, [(x, 9, 0 if x % 4 else 1)])
    return put(img, M['gold'], [(2, 8, 6), (8, 7, 5), (13, 8, 6)])


@block()
def sleep_bed_head():
    img = paint(wool_tones(187), B['wool'])
    w = B['wool']
    for y in range(1, 9):                                                    # the pillow, puffed, a crease across the middle
        for x in range(2, 14):
            u, z = (x - 7.5) / 6.0, (y - 4.5) / 4.0
            t = 4.4 - u * 1.1 - z * 1.5 - max(0, abs(u) - 0.72) * 5 - max(0, abs(z) - 0.7) * 4
            if y == 5 and 4 < x < 12:
                t -= 1.6
            if y == 6 and 4 < x < 12:
                t += 0.6
            img.putpixel((x, y), w[max(0, min(5, int(t + 0.5)))])
    for x in range(2, 14):
        shadow(img, x, 9, 1, 1, 0.20, tint=rgb('5a68a0'))
    for y in range(2, 9):
        shadow(img, 14, y, 1, 1, 0.16, tint=rgb('5a68a0'))
    for x in range(N):
        put(img, w, [(x, 15, 1), (x, 14, 2)])
    return img


@block()
def sleep_bed_end():
    img = planks_()
    p = B['planks']
    # a sickle carved in the board, two knobs of brass
    for x, y, t in ((7, 2, 1), (8, 2, 1), (6, 3, 0), (7, 3, 2), (6, 4, 0), (6, 5, 0), (6, 6, 1), (7, 7, 1), (8, 7, 1), (9, 2, 5), (7, 4, 6), (7, 5, 6), (7, 6, 5), (8, 6, 5), (9, 7, 5), (8, 3, 6)):
        put(img, p, [(x, y, t)])
    for x in (2, 13):
        put(img, 'gold', [(x, 4, 6), (x, 5, 2)])
    for x in range(N):
        put(img, p, [(x, 1, 6 if _hash(x // 2, 1, 3) > 0.3 else 5), (x, 9, 1)])
    return img


# ------------------------------------------------------------------ the spinning wheel and the still
STAVE = tones('4a2e16', '6b4522', '8c6032', 'aa7a44', 'c6985e', 'dfb880', n=7)


@block()
def spinning_wheel_parts():
    """Walnut, turned and rubbed: the bench, the posts, the legs, the treadle; the staves of the ring; the bobbin with its thread; the heart of the wheel."""
    img = blank()
    o, g, v = B['walnut'], B['gold'], M['violet']
    for x in range(14):
        j = _hash(x // 3, 1, 263) < 0.3
        put(img, o, [(x, 0, 5 - j), (x, 1, 2 - (1 if x > 10 else 0))])
    put(img, g, [(1, 0, 6), (12, 0, 5), (1, 1, 3), (12, 1, 2)])                 # gold nails at its ends
    t = planks_tones(265, joints=None, top=6, bh=3)
    for y in range(6):
        for x in range(14):
            e = 1 if y == 0 or x == 0 else -1 if y == 5 or x == 13 else 0
            img.putpixel((x, 2 + y), o[max(1, min(6, t[y][x] + e))])
    for y in range(6):                                                         # a slot worn under the wheel
        if y in (2, 3):
            for x in range(5, 13):
                img.putpixel((x, 2 + y), o[1 if y == 2 else 2])
    put(img, o, [(0, 8, 5), (1, 8, 4), (2, 8, 4), (3, 8, 3), (4, 8, 4), (5, 8, 3), (0, 9, 2), (1, 9, 2), (2, 9, 1), (3, 9, 2), (4, 9, 1), (5, 9, 0)])
    for y in range(7):                                                         # a post, turned on a lathe: a bead above, a waist, a bead below
        k = (1, 0, -1, 0, 0, -1, 1)[y]
        put(img, o, [(6, 8 + y, max(1, min(6, 5 + k))), (7, 8 + y, max(0, 3 + k)), (8, 8 + y, max(0, 3 + k))])
    put(img, o, [(6, 15, 6), (7, 15, 5)])
    for y in range(8):
        put(img, o, [(9, 8 + y, (5, 4, 3, 4, 5, 3, 4, 2)[y])])
    put(img, o, [(10, 8, 5), (11, 8, 3), (10, 9, 3), (11, 9, 1)])
    stamp(img, 12, 8, """
76
43
""", {str(i): (v, i) for i in range(9)})
    put(img, g, [(14, 8, 7), (14, 9, 3)])
    for x in range(4):                                                         # the thread on the bobbin, turn by turn
        put(img, v, [(10 + x, 10, 7 if x % 2 == 0 else 5), (10 + x, 11, 4 if x % 2 == 0 else 3)])
    for y in range(4):
        for x in range(5):
            put(img, o, [(10 + x, 12 + y, 5 if y == 0 or x == 0 else 2 if y == 3 or x == 4 else 4 - (_hash(x, y, 267) < 0.4))])
    for x in range(5):                                                         # the ring: its flat side, its outer and its inner one
        n_ = _hash(x, 1, 269) < 0.35
        img.putpixel((x, 10), STAVE[5 - n_])
        img.putpixel((x, 11), STAVE[4]); img.putpixel((x, 12), STAVE[3 - n_])
        img.putpixel((x, 13), STAVE[2]); img.putpixel((x, 14), STAVE[1])
    for y in range(6):                                                         # a spoke
        img.putpixel((5, 10 + y), STAVE[(4, 3, 3, 4, 3, 2)[y]])
    return img


@block()
def spinning_wheel_wool():
    """The tuft on the distaff: cloud, with a ribbon round it."""
    img = blank()
    c, v = M['cloud'], M['violet']
    stamp(img, 0, 0, """
876
654
543
""", {str(i): (c, i) for i in range(9)})
    put(img, v, [(0, 1, 6), (1, 1, 5), (2, 1, 4)])
    put(img, c, [(0, 4, 7), (1, 4, 5)])
    stamp(img, 4, 0, """
887
876
765
...
544
443
433
""", {str(i): (c, i) for i in range(9)})
    return img


COPPER = tones('5a2212', '7e3620', 'a44e30', 'c46a46', 'dc8a62', 'eeaa84', 'fbd0b0', n=8)


@block()
def still_copper():
    """The pot: its belly from before and from the side, the narrower rings above and below it, the neck, the cap, the pipe; seams with rivets, green in them."""
    img = blank()
    p = M['teal']
    for u, v, w_ in ((0, 0, 9), (0, 4, 10)):
        for y in range(4):
            for x in range(w_):
                c = (x + 0.5) / w_
                t = 5.6 - abs(c - 0.3) * 4.6 + (0.9, 0.3, -0.4, -1.5)[y] + (_hash(x, y + v, 271) - 0.5) * 0.7 - (0.9 if v else 0)
                img.putpixel((u + x, v + y), COPPER[max(1, min(7, int(t + 0.5)))])
        for x in range(1, w_, 2):                                              # a seam of rivets round the belly
            img.putpixel((u + x, v + 2), COPPER[6 if x < w_ * 0.6 else 4])
            img.putpixel((u + x, v + 3), COPPER[1])
        for x, y in ((w_ - 2, 3), (w_ - 1, 2)):
            img.putpixel((u + x, v + y), blend(p[4], COPPER[3], 0.35))
    for u, v, w_, dark in ((9, 0, 7, 0), (8, 8, 8, 1)):
        for x in range(w_):
            img.putpixel((u + x, v), COPPER[max(1, min(7, int(5.4 - abs((x + 0.5) / w_ - 0.3) * 5 - dark + 0.5)))])
    stamp(img, 10, 1, "642", {str(i): (COPPER, i) for i in range(8)})
    stamp(img, 13, 1, "753", {str(i): (COPPER, i) for i in range(8)})
    stamp(img, 13, 2, """
765
654
543
""", {str(i): (COPPER, i) for i in range(8)})
    put(img, B['gold'], [(10, 3, 6)])
    for x in range(6):                                                         # the pipe: lit from above, and down
        put(img, COPPER, [(x, 8, 6 if x != 3 else 7), (x, 9, 4 if x != 2 else 5), (x, 10, 2)])
    for y in range(7):
        put(img, COPPER, [(6, 8 + y, (6, 5, 5, 6, 5, 4, 4)[y]), (7, 8 + y, (3, 3, 2, 3, 2, 2, 1)[y])])
    return img


@block()
def still_copper_top():
    """The pot from above: the shoulder of the belly, and the ring round the neck, hammered."""
    img = blank()
    for u, w_, h_, lift in ((0, 9, 10, 0.0), (9, 7, 8, 0.7)):
        for y in range(h_):
            for x in range(w_):
                e = min(x, y, w_ - 1 - x, h_ - 1 - y)
                t = 4.4 + lift - ((x / w_) + (y / h_) - 1) * 2.2 + (1.0 if e == 0 else 0) + (nz(x + u, y, 273, 2.7, 2.7) - 0.5) * 1.6
                img.putpixel((u + x, y), COPPER[max(1, min(7, int(t + 0.5)))])
    for x, y in ((7, 8), (8, 8), (8, 9)):
        img.putpixel((x, y), blend(M['teal'][4], COPPER[3], 0.35))
    return img


def still_hearth_(lit, step_=0):
    """The hearth under the pot: its front with the mouth, its side, its top, its back; and beside them the foot of the flask."""
    img = blank()
    b, e = B['slate'], M['ember']
    t = bricks_tones(275, bw=5, bh=3, top=6, seam=0)
    for (u, v, w_, h_) in ((0, 0, 9, 3), (0, 3, 10, 3), (0, 13, 9, 3), (6, 6, 9, 10)):
        for y in range(h_):
            for x in range(w_):
                q = t[(y + v) % 16][(x + u) % 16] * 0.55 + (0.7 if y == 0 else -0.8 if y == h_ - 1 and h_ == 3 else 0) + 0.2
                img.putpixel((u + x, v + y), b[max(0, min(6, int(q + 0.5)))])
    for x in range(2, 7):                                                      # the mouth with its bars
        for y in (0, 1):
            if lit:
                k = 4.6 + (nz(x + step_ * 3, y + step_, 277, 2, 2) - 0.5) * 4 + (0.8 if y else 0)
                img.putpixel((x, y), e[max(2, min(8, int(k + 0.5)))])
            else:
                img.putpixel((x, y), B['black'][1 if y == 0 else 2])
    for x in (3, 5):
        put(img, B['black'], [(x, 0, 3), (x, 1, 4)])
    if lit:
        for x, y in ((1, 0), (7, 0), (1, 1), (7, 1), (3, 2), (5, 2), (4, 2)):
            img.putpixel((x, y), blend(img.getpixel((x, y)), e[4], 0.3))
    o = B['walnut']
    img.alpha_composite(slab(4, 3, o, 3, 5, seed=7, rough=0.8), (10, 0))
    for x in range(4):
        put(img, o, [(10 + x, 3, 3 - (x > 2))])
    return img


@block()
def still_hearth():
    return still_hearth_(False)


@block()
def still_hearth_on():
    out = Image.new('RGBA', (N, N * 4), CLEAR)
    for k in range(4):
        out.paste(still_hearth_(True, k), (0, N * k))
    return out


@block()
def still_glass():
    """The bulb, the flask and its neck: a thin film, thicker at the edges, with the light lying on it."""
    img = blank()
    g = M['glass']
    def pane(u, v, rows):
        for j, row in enumerate(rows.split()):
            for i, ch in enumerate(row):
                c = g[6] if ch == '.' else g[int(ch)]
                img.putpixel((u + i, v + j), (c[0], c[1], c[2], 58 if ch == '.' else 150 if ch in '345' else 205))
    pane(0, 0, '76655 8...4 7...4 65443')
    pane(0, 4, '76655 6...4 6...4 5...3 54433')
    pane(5, 0, '765 8.4 7.4 543')
    pane(5, 4, '765 6.4 543')
    pane(8, 0, '775')
    pane(9, 1, '76 54')
    return img


@block()
def still_brew():
    """What is in them: seen through the bulb and the flask, and its top; bubbles of gold rise in it."""
    out = Image.new('RGBA', (N, N * 4), CLEAR)
    v, g = M['violet'], M['gold']
    for k in range(4):
        img = blank()
        for x in range(4):
            put(img, v, [(x, 0, 6 if (x + k) % 3 else 7), (x, 1, 4 if (x + k) % 2 else 3)])
        for x in range(2):
            put(img, v, [(4 + x, 0, 7 - x), (4 + x, 1, 4 - x)])
        for y in range(4):
            for x in range(4):
                put(img, v, [(x, 4 + y, 7 if (x + y + k) % 4 == 0 else 6 if (x + y) % 2 else 5)])
        for y in range(2):
            for x in range(2):
                put(img, v, [(4 + x, 4 + y, 7 if x + y == k % 3 else 6)])
        for x, y in (((1, 1), (6, 6)), ((1, 0), (2, 5)), ((3, 1), (0, 6)), ((3, 0), (1, 7)))[k]:
            if x < 4:
                put(img, g, [(x, y, 7)])
        out.paste(img, (0, N * k))
    return out


# ------------------------------------------------------------------ what a nightmare leaves behind
@block()
def trace_footprints():
    old = Image.open(os.path.join(TEX, 'block', 'trace_footprints.png')).convert('RGBA')
    img = blank()
    for y in range(N):
        for x in range(N):
            a = old.getpixel((x, y))[3]
            if a:
                up = y == 0 or old.getpixel((x, y - 1))[3] == 0
                left = x == 0 or old.getpixel((x - 1, y))[3] == 0
                c = rgb('0a0612') if up or left else rgb('1c1230')
                img.putpixel((x, y), (c[0], c[1], c[2], min(190, a + (36 if up or left else 0))))
    return img


@block()
def trace_shadow():
    old = Image.open(os.path.join(TEX, 'block', 'trace_shadow.png')).convert('RGBA')
    img = blank()
    for y in range(N):
        for x in range(N):
            a = old.getpixel((x, y))[3]
            if a:
                q = int(round(a / 26.0)) * 26 + (13 if _hash(x // 2, y // 2, 199) > 0.6 else 0)       # in steps, ragged at the edge
                img.putpixel((x, y), (16, 9, 28, max(0, min(235, q))))
    return img


# ------------------------------------------------------------------ mirrors, waymarks, shelves, the bench
def mirror(ramp):
    img = blank()
    g = B['gold']
    for y in range(15):
        for x in range(2, 14):
            e = min(x - 2, 13 - x, y, 14 - y)
            if e == 0:
                t = 6 if (y == 0 or x == 2) else 2
                t += -1 if (x + y) % 3 == 0 else 0
                img.putpixel((x, y), g[t])
            elif e == 1:
                img.putpixel((x, y), g[3 if (y == 1 or x == 3) else 5])
            else:
                k = (x - 4) + (y - 2)
                t = 4.4 - k * 0.24
                s = (x + y) % 9
                t += 1.6 if s in (2, 3) else 0.6 if s == 4 else 0
                img.putpixel((x, y), ramp[max(0, min(len(ramp) - 1, int(t + 0.5)))])
    for x in range(4, 12):
        shadow(img, x, 2, 1, 1, 0.22)
    for y in range(3, 13):
        shadow(img, 4, y, 1, 1, 0.16)
    return img


@block()
def watch_mirror():
    return mirror(tones('3f62a8', '5479bc', '6c92ce', '88addf', 'aac8ee', 'd4e6fa', n=7))


@block()
def watch_mirror_dream():
    return mirror(tones('6a4eb0', '8064c4', '987cd6', 'b197e6', 'ccb6f2', 'ecdffc', n=7))


@block()
def waypost_board():
    img = planks_()
    p, d = B['planks'], B['bark']
    for x in range(3, 13):
        put(img, p, [(x, 5, 6 if _hash(x // 2, 5, 3) > 0.3 else 5), (x, 6, 5), (x, 7, 4), (x, 8, 4), (x, 9, 1)])
    # words burnt into the board, worn past reading
    for x, y, t in ((4, 7, 0), (5, 7, 1), (5, 8, 0), (7, 7, 0), (7, 8, 1), (8, 8, 0), (10, 7, 0), (10, 8, 0), (11, 7, 1)):
        put(img, d, [(x, y, t)])
        if y == 8:
            put(img, p, [(x, 8 + 1, 2)])
    return put(img, p, [(3, 7, 5), (12, 7, 2), (12, 8, 2)])


@block()
def waypost_lamp():
    img = blank()
    b = tones('3c62ae', '5480c8', '74a2e0', '9cc4f2', 'c8e2fc', 'f0faff', n=7)
    for y in range(N):
        for x in range(N):
            cx, cy = (7, 2) if y < 5 else (7, 7)
            d = max(abs(x - cx), abs(y - cy)) * 0.6 + math.hypot(x - cx, y - cy) * 0.4
            t = 6.2 - d * 1.5 + (0.5 if x + y < cx + cy else -0.3)
            img.putpixel((x, y), b[max(0, min(6, int(t + 0.5)))])
    g = M['gold']
    for x, y, t in ((7, 2, 8), (6, 2, 7), (8, 2, 7), (7, 1, 7), (7, 3, 6), (7, 7, 8), (6, 7, 7), (8, 7, 7), (7, 6, 7), (7, 8, 6)):
        img.putpixel((x, y), g[t])
    f = B['planks']
    for i in range(5, 10):                                                    # a thin frame of wood round each pane
        put(img, f, [(i, 0, 5), (i, 5, 5), (i, 4, 1), (i, 9, 1), (5, i, 4), (9, i, 2), (5, i - 5, 4), (9, i - 5, 2)])
    return img


@block()
def whispering_shelf():
    img = planks_()
    p = B['planks']
    books = {'a': tones('5c1c3a', '7c2a4e', '9c3e64', 'bc5a7e', n=4), 'b': tones('1c4a5e', '2a667c', '3e8498', '5ca4b2', n=4), 'c': tones('7a5410', '9c701c', 'c0902e', 'dfb44c', n=4),
             'd': tones('3a2a78', '513f98', '6c58b6', '8a76d0', n=4), 'e': tones('6a6480', '8a84a0', 'aaa4be', 'cac6da', n=4)}
    shelf = ('aabbe.ddcaabbd', 'dcc.eebbaaddcc')
    tall = ((5, 5, 5, 5, 4, 0, 5, 5, 4, 5, 5, 5, 5, 4), (5, 4, 4, 0, 5, 5, 5, 5, 4, 4, 5, 5, 5, 5))
    for k, y0 in enumerate((2, 10)):
        for i in range(14):
            x = 1 + i
            for j in range(5):
                put(img, 'black', [(x, y0 + j, 0 if j < 2 else 1)])
            c, h = shelf[k][i], tall[k][i]
            if c == '.':
                continue
            first = i == 0 or shelf[k][i - 1] != c
            for j in range(h):
                y = y0 + 4 - j
                t = (3 if first else 1) - (1 if j == 0 else 0) + (1 if j == h - 1 and first else 0)
                img.putpixel((x, y), books[c][max(0, min(3, t))])
            if h > 4 or first:
                img.putpixel((x, y0 + 2), B['gold'][5 if first else 3] if c in 'abd' else books[c][3 if first else 2])
        for x in range(1, 15):
            put(img, p, [(x, y0 + 5, 6 if _hash(x // 2, k, 3) > 0.3 else 5), (x, y0 - 1, 1)])
    for y in range(N):
        put(img, p, [(0, y, 5 if y % 5 else 4), (15, y, 2 if y % 5 else 1)])
    # one of the books is whispering
    return put(img, M['pale'], [(6, 3, 6), (4, 13, 7)])


def bench(on=False):
    img = planks_()
    p = B['planks']
    rim(img, 0, 0, 16, 16, 'bark', 5, 1)
    for i in range(1, 15):
        shadow(img, i, 1, 1, 1, 0.16); shadow(img, 1, i, 1, 1, 0.12)
    s, w = M['steel'], M['wood']
    if on:
        ring(img, 7.5, 7.5, 4.4, 5.7, 'gold', 7, 4)
        for y in range(4, 12):
            for x in range(4, 12):
                d = math.hypot(x - 7.5, y - 7.5)
                if d < 4.4:
                    img.putpixel((x, y), blend(img.getpixel((x, y)), rgb('fff0b8'), 0.34 - d * 0.05))
        put(img, M['gold'], [(7, 6, 8), (8, 6, 7), (6, 7, 8), (7, 7, 8), (8, 7, 8), (9, 7, 6), (7, 8, 7), (8, 8, 6), (8, 9, 5), (2, 7, 7), (13, 8, 5), (7, 1, 7), (8, 13, 5)])
    # a chisel and an awl left lying
    for x, y, r, t in ((12, 3, s, 8), (11, 4, s, 6), (10, 5, s, 5) if not on else (12, 4, s, 6), (3, 12, w, 5), (4, 11, w, 6), (5, 10, w, 4) if not on else (3, 13, w, 3), (6, 9, s, 7) if not on else (4, 12, w, 3)):
        img.putpixel((x, y), r[t])
    return img


@block()
def workbench_top():
    return bench(False)


@block()
def workbench_top_on():
    return bench(True)


@block()
def workbench_side():
    img = planks_()
    p = B['planks']
    for x in range(N):
        g = 1 if _hash(x // 2, 0, 5) < 0.3 else 0
        put(img, p, [(x, 0, 6), (x, 1, 5 - g), (x, 2, 4 - g), (x, 3, 1), (x, 12, 6 - g), (x, 13, 1)])
    for x in (2, 13):
        put(img, 'gold', [(x, 1, 6), (x, 2, 2)])
    return img



if __name__ == '__main__':
    done = set()
    for n in (sys.argv[1:] or list(MADE)):
        f, names = MADE[n]
        if f in done:
            continue
        done.add(f)
        r = f()
        for name, img in zip(names, r if len(names) > 1 else (r,)):
            save(img, 'block/%s.png' % name)
    print('blocks', len(MADE))
