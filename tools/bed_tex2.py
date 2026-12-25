"""«Under the bed»: the pictures of what does something there — the bricks, the pincushion, what is drawn in wax — and of all that can be held.
    python3 tools/bed_tex2.py [part of a name ...]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from tone import tones, blend, at, draw, Part as P, rod, ball, sheet, puff, level, fade, facets, both, grain, glow, M
from skin import _hash, _smooth
from stuff import N, CLEAR, nz, even, ranked, tidy
from bed_tex import DYES, WOODS, METALS, field, lay, ramp, cloth as cloth_pic
from bed_mobs import SOCKS

BLOCK, ITEM = {}, {}


def block(*names):
    def deco(f):
        for n in names or (f.__name__,):
            BLOCK['bed_' + n] = (f, names or (f.__name__,))
        return f
    return deco


def item(*names):
    def deco(f):
        for n in names or (f.__name__,):
            ITEM['bed_' + n] = (f, names or (f.__name__,))
        return f
    return deco


def T(name, n=9):
    """The nine tones of a dye, a wood or a metal, wide enough to light a thing with."""
    c = DYES.get(name) or WOODS.get(name) or METALS.get(name)
    lo = blend(rgb(c[0]), rgb('0e0a1c'), 0.50)
    hi = blend(rgb(c[-1]), rgb('fffdf4'), 0.45)
    return tones(lo, *c, hi, n=n)


def dots(img, pts, ramp_):
    for x, y, t in pts:
        if 0 <= x < img.width and 0 <= y < img.height:
            c = ramp_[t] if isinstance(t, int) else rgb(t)
            img.putpixel((x, y), c)
    return img


# ================================================================== blocks
@block('nest')
def nest():
    # tissue, pressed down in the middle by what has lain there
    r = tones('b9a9a0', 'd8c8bc', 'eee2d6', 'fbf3e8', 'fffdf8', n=9)
    def f(x, y):
        d = math.hypot(x - 7.5, y - 7.5) / 8
        a = math.atan2(y - 7.5, x - 7.5)
        return 0.40 + 0.34 * d + 0.12 * math.sin(a * 7 + d * 3) * d + (nz(x, y, 211, 3, 3) - 0.5) * 0.18
    return lay(field(f), r)


@block('pincushion')
def pincushion():
    r = ramp(DYES['red'], 11)
    def f(x, y):
        # quarters of the pumpkin: each swells, a cord between them
        u = (x + 4) % 8
        v = 0.62 - abs(u - 3.5) * 0.055 - (y / 15.0) * 0.18 + (0.05 if (x + y) % 2 else 0.0)
        return 0.16 if u == 7 else v
    return lay(field(f), r)


@block('pincushion_top')
def pincushion_top():
    r = ramp(DYES['red'], 11)
    def f(x, y):
        a, b = x - 7.5, y - 7.5
        q = math.hypot(a, b)
        seam = min(abs(a), abs(b), abs(a - b) * 0.7, abs(a + b) * 0.7)
        return (0.22 if seam < 0.6 and q > 1.5 else 0.72 - q * 0.030 + min(0.12, seam * 0.03)) + (0.03 if (x + y) % 2 else 0.0)
    return lay(field(f), r)


@block('garland')
def garland():
    img = Image.new('RGBA', (N, N), CLEAR)
    g = ramp(DYES['green'], 7)
    for x in range(16):
        y = 1 + round(3.6 * math.sin((x + 0.5) / 16 * math.pi))
        for d in range(2):
            if (x + d) % 3 or d == 0:
                img.putpixel((x, min(7, y + d)), g[4 - d * 2 + (x % 2)])
    return img


BULBS = {'red': ('e8503c', 'ff8a64', 'ffc8a0', 'fff0dc'), 'yellow': ('f0a828', 'ffd05a', 'ffeaa0', 'fffbe4'), 'green': ('58b048', '8ede70', 'c8f6a8', 'f4ffe4'), 'blue': ('4a80e0', '7cb0ff', 'b8d8ff', 'eef8ff'), 'pink': ('e060a0', 'ff94c8', 'ffc8e4', 'fff0f8')}


def _bulb(k):
    r = tones(*BULBS[k], n=9)
    return lay(field(lambda x, y: 0.9 - math.hypot((x % 8) - 3.5, (y % 8) - 3.5) * 0.14), r)


for _k in BULBS:
    BLOCK[f'bed_bulb_{_k}'] = ((lambda k=_k: _bulb(k)), (f'bulb_{_k}',))


@block('spool_thread')
def spool_thread():
    r = ramp(DYES['red'], 11)
    return lay(field(lambda x, y: (0.66, 0.46, 0.58, 0.38)[(y + (x // 5) % 2) % 4] - abs(x - 7.5) * 0.028 + (nz(x, y, 215, 6, 1) - 0.5) * 0.16), r)


@block('matchbox')
def matchbox():
    # the side of the drawer: blue card with a strip one strikes a match on
    b, s = ramp(DYES['blue'], 11), ramp(DYES['brown'], 9)
    img = lay(field(lambda x, y: 0.55 + (nz(x, y, 217, 5, 3) - 0.5) * 0.2), b)
    for x in range(16):
        for y in (2, 3, 4):
            img.putpixel((x, y), s[2 + (_hash(x, y, 218) > 0.5) + (y == 2)])
    return img


@block('cotton')
def cotton():
    r = tones('b4aca8', 'd4ccc6', 'ece6de', 'faf6ee', 'fffefa', n=9)
    v = field(lambda x, y: nz(x, y, 221, 4, 4) * 0.6 + nz(x, y, 222, 2, 2) * 0.4)
    t = tidy(ranked(even(v, 3, 3), (5, 13, 30, 32, 20)), 0.3, 4)
    return lay([[0.36 + c * 0.15 for c in row] for row in t], r)


@block('quilt')
def quilt():
    """The blanket of the fort: patches of eight, each of its own stuff, sewn together with big stitches."""
    img = Image.new('RGBA', (N, N), CLEAR)
    kinds = [('light_blue', 'dots', 'white'), ('red', 'plain', None), ('yellow', 'check', 'orange'), ('blue', 'stars', 'yellow')]
    for q, (c, how, d) in enumerate(kinds):
        ox, oy = (q % 2) * 8, (q // 2) * 8
        r, s = ramp(DYES[c], 11), ramp(DYES[d], 11) if d else None
        for y in range(8):
            for x in range(8):
                v = 0.58 + (0.05 if (x + y) % 2 else -0.02) - (0.16 if x == 7 or y == 7 else 0.0) + (0.10 if x == 0 or y == 0 else 0.0) + 0.10 * (1 - math.hypot(x - 3.5, y - 3.5) / 5)
                on = how == 'dots' and (x, y) in ((2, 2), (5, 5), (5, 1), (1, 5)) or how == 'check' and (x // 2 + y // 2) % 2 or how == 'stars' and (x, y) in ((2, 2), (3, 2), (1, 2), (2, 1), (2, 3), (5, 5), (6, 5), (4, 5), (5, 4), (5, 6))
                img.putpixel((ox + x, oy + y), at(s if on else r, v))
    st = ramp(DYES['white'], 9)
    for i in range(16):
        if i % 4 in (1, 2):
            img.putpixel((i, 7), st[6]); img.putpixel((7, i), st[6])
            img.putpixel((i, 15), st[5]); img.putpixel((15, i), st[5])
    return img


@block('quilt_under')
def quilt_under():
    """Its lining, seen from within: soft flannel, and the patches of the other side show through it, pale, as they do when one looks at a lamp through a blanket."""
    img = Image.new('RGBA', (N, N), CLEAR)
    for q, c in enumerate(('light_blue', 'red', 'yellow', 'blue')):
        ox, oy = (q % 2) * 8, (q // 2) * 8
        own = at(ramp(DYES[c], 11), 0.62)
        for y in range(8):
            for x in range(8):
                thin = 0.24                                                     # how much of the patch shows
                v = (0.89 if x == 7 or y == 7 else 0.96 if x == 0 or y == 0 else 1.0) + (nz(ox + x, oy + y, 224, 5, 5) - 0.5) * 0.07
                base = (236, 224, 200)
                img.putpixel((ox + x, oy + y), tuple(min(255, int((base[i] * (1 - thin) + own[i] * thin) * v)) for i in range(3)) + (255,))
    return img


@block('pencil_case')
def pencil_case():
    r = ramp(DYES['light_blue'], 11)
    w = ramp(DYES['white'], 9)
    img = lay(field(lambda x, y: 0.56 + (nz(x, y, 225, 8, 3) - 0.5) * 0.12 + (0.14 if y == 7 else -0.20 if y == 15 else 0.0)), r)
    for x in range(0, 16, 4):
        img.putpixel((x + 1, 13), w[6]); img.putpixel((x + 2, 13), w[6]); img.putpixel((x + 1, 14), w[4])
    return img


@block('pencil_case_top')
def pencil_case_top():
    # a rocket among stars, as such lids have
    r = ramp(DYES['light_blue'], 11)
    img = lay(field(lambda x, y: 0.58 + (nz(x, y, 226, 8, 3) - 0.5) * 0.12 + (0.14 if y == 3 or x == 0 else -0.14 if y == 12 or x == 15 else 0.0)), r)
    w, rd, y_ = ramp(DYES['white'], 9), ramp(DYES['red'], 9), ramp(DYES['yellow'], 9)
    for x in range(4, 11):
        for y in (7, 8):
            img.putpixel((x, y), w[7 - (y == 8) * 2])
    dots(img, [(11, 7, 5), (11, 8, 4), (12, 7, 6), (4, 6, 5), (3, 5, 4), (4, 9, 4), (3, 10, 3), (8, 7, 3)], rd)
    dots(img, [(3, 7, 7), (2, 7, 6), (2, 8, 5), (3, 8, 6), (6, 4, 8), (13, 5, 8), (9, 11, 8), (13, 10, 7), (7, 11, 6)], y_)
    return img


@block('peg')
def peg():
    r = ramp(WOODS['pine'], 11)
    return lay(field(lambda x, y: 0.58 + (nz(x, y, 227, 1.4, 9) - 0.5) * 0.34 - (0.16 if x in (5, 10) else 0.0) + (0.10 if x in (6, 1) else 0.0)), r)


# ------------------------------------------------------------------ the bricks: smooth stuff, a light edge above and to the left, a dark one below
def brick(c):
    r = ramp(DYES[c], 13)
    def f(x, y):
        # light that slides off a smooth side: a little more of it above than below
        v = 0.585 - (y - 7.5) * 0.007 + (nz(x, y, 231, 4, 3) - 0.5) * 0.07
        if y == 0:
            v += 0.20
        elif y == 15:
            v -= 0.22
        elif x == 0:
            v += 0.12
        elif x == 15:
            v -= 0.14
        elif y == 1 and 1 < x < 6 or x == 1 and y == 2:
            v += 0.12
        elif y == 2 and x == 2:
            v += 0.05
        return v
    return lay(field(f), r)


def brick_top(c):
    r = ramp(DYES[c], 13)
    return lay(field(lambda x, y: 0.625 - (x + y - 15) * 0.0035 + (nz(x, y, 232, 4, 4) - 0.5) * 0.07 + (0.14 if y == 0 or x == 0 else -0.16 if y == 15 or x == 15 else 0.0)), r)


def brick_clear(c):
    r = ramp(DYES[c], 13)
    img = Image.new('RGBA', (N, N), CLEAR)
    for y in range(N):
        for x in range(N):
            e = min(x, y, 15 - x, 15 - y)
            v = 0.62 + (0.24 if y == 0 or x == 0 else -0.14 if y == 15 or x == 15 else 0.0)
            a = 225 if e == 0 else 118 if e == 1 else 92
            if e > 1 and (x + y) in (9, 10, 13) and x < 10:
                v, a = 0.98, 150
            q = at(r, v)
            img.putpixel((x, y), (q[0], q[1], q[2], a))
    return img


def brick_cut(c):
    """The side of a slope: what lies under a line from its lower left corner to its upper right."""
    img = brick(c)
    r = ramp(DYES[c], 13)
    for y in range(N):
        for x in range(N):
            if x < 15 - y:
                img.putpixel((x, y), CLEAR)
            elif x == 15 - y:
                img.putpixel((x, y), at(r, 0.78))
    return img


for _c in DYES:
    BLOCK[f'bed_brick_{_c}'] = ((lambda c=_c: brick(c)), (f'brick_{_c}',))
    BLOCK[f'bed_brick_{_c}_top'] = ((lambda c=_c: brick_top(c)), (f'brick_{_c}_top',))
    BLOCK[f'bed_brick_{_c}_clear'] = ((lambda c=_c: brick_clear(c)), (f'brick_{_c}_clear',))
    BLOCK[f'bed_brick_{_c}_cut'] = ((lambda c=_c: brick_cut(c)), (f'brick_{_c}_cut',))


# ------------------------------------------------------------------ what is drawn in wax: strokes with the grain of the paper in them
WAXES = {'yellow': ('d89a20', 'f2bc38', 'fcd860', 'fff0a0'), 'blue': ('2c50a8', '4470cc', '6c98e8', 'a4c8fa'), 'green': ('2c7030', '46963e', '70ba56', 'a4dc80'), 'red': ('981c28', 'c2303a', 'e2524c', 'f68a74'),
         'pink': ('c05080', 'e0749c', 'f4a0bc', 'fcccd8'), 'brown': ('5a3418', '7c4a26', '9c6638', 'be8a58'), 'black': ('0c0a12', '18141f', '27212f', '3c3446'), 'white': ('c8c0b4', 'e2dccf', 'f4f0e6', 'fffef8')}


class Wax:
    def __init__(self, c, w=16, h=16):
        self.r = tones(*WAXES[c], n=7)
        self.img = Image.new('RGBA', (w, h), CLEAR)
        self.w, self.h = w, h

    def spot(self, x, y, wide, seed, press=1.0):
        for j in range(-int(wide) - 1, int(wide) + 2):
            for i in range(-int(wide) - 1, int(wide) + 2):
                px, py = int(round(x)) + i, int(round(y)) + j
                if 0 <= px < self.w and 0 <= py < self.h and math.hypot(px - x, py - y) <= wide * 0.5 + 0.35:
                    # the paper shows through where it is low
                    q = _hash(px, py, 251)
                    if q > 0.10 / press:
                        t = 3 + int(_hash(px, py, seed) * 2.6) - (1 if q < 0.3 else 0)
                        self.img.putpixel((px, py), self.r[max(0, min(6, t))])

    def line(self, *pts, wide=1.6, seed=1, press=1.0, shaky=0.35):
        for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
            n = max(2, int(math.hypot(x1 - x0, y1 - y0) * 2))
            for k in range(n + 1):
                t = k / n
                wob = (_smooth(int(k), seed * 7, seed, 5) - 0.5) * 2 * shaky
                self.spot(x0 + (x1 - x0) * t + wob, y0 + (y1 - y0) * t - wob, wide, seed + 3, press)
        return self

    def ring(self, cx, cy, r, wide=1.4, a0=0.0, a1=360.0, seed=1, squash=1.0):
        pts = [(cx + math.cos(math.radians(a0 + (a1 - a0) * k / 28)) * r, cy + math.sin(math.radians(a0 + (a1 - a0) * k / 28)) * r * squash) for k in range(29)]
        return self.line(*pts, wide=wide, seed=seed, shaky=0.25)


@block('scribble_yellow_0', 'scribble_yellow_1')
def scribble_yellow():
    a = Wax('yellow')
    a.ring(7.5, 7.5, 2.4, 2.2)
    for k in range(8):
        q = math.radians(k * 45 + 8)
        a.line((7.5 + math.cos(q) * 4.6, 7.5 + math.sin(q) * 4.6), (7.5 + math.cos(q) * 7.2, 7.5 + math.sin(q) * 7.2), wide=1.3, seed=k)
    b = Wax('yellow')
    for k in range(6):
        b.line((1.5 + k * 2.2, 13.5 - k * 0.4), (4.0 + k * 2.2, 2.0 + k * 0.3), wide=1.7, seed=k + 20)
        if k < 5:
            b.line((4.0 + k * 2.2, 2.0 + k * 0.3), (3.7 + k * 2.2, 13.3 - k * 0.4), wide=1.4, seed=k + 40)
    return [a.img, b.img]


@block('scribble_blue_0', 'scribble_blue_1')
def scribble_blue():
    out = []
    for v in range(2):
        a = Wax('blue')
        for k in range(8):
            y = 0.8 + k * 2.05
            a.line((-1, y + (k % 2)), (5 + v * 2, y + 0.4), (11, y - 0.3 + (v and k % 2)), (17, y + 0.5), wide=1.9, seed=k + v * 9)
        r = tones('a4c8fa', 'e8f4ff', 'ffffff', n=3)
        for (x, y) in ((3, 4), (4, 3), (5, 2), (10, 11), (11, 10), (12, 9), (12, 4), (4, 12)) if v == 0 else ((8, 3), (9, 2), (3, 9), (4, 8), (5, 7), (12, 13), (13, 12)):
            a.img.putpixel((x, y), r[1 + (x % 2)])
        out.append(a.img)
    return out


@block('scribble_green_0', 'scribble_green_1')
def scribble_green():
    a = Wax('green')
    # a spring, seen from above: a coil that goes outward
    pts = [(7.5 + math.cos(k * 0.5) * (0.6 + k * 0.17), 7.5 + math.sin(k * 0.5) * (0.6 + k * 0.17)) for k in range(41)]
    a.line(*pts, wide=1.5, seed=3, shaky=0.2)
    b = Wax('green')
    for k in range(9):
        x = 1 + k * 1.7
        b.line((x, 14.5), (x + (0.8 if k % 2 else -0.6), 9 - (k * 3) % 4), wide=1.2, seed=k)
        b.line((x + 0.8, 7.5), (x + (1.4 if k % 2 else -0.2), 2 + (k * 2) % 3), wide=1.2, seed=k + 9)
    return [a.img, b.img]


@block('scribble_red_0', 'scribble_red_1')
def scribble_red():
    out = []
    for v in range(2):
        a = Wax('red')
        a.line((-1, 7 + v), (4, 8.4 - v), (9, 7.0 + v * 0.6), (17, 7.6), wide=3.0, seed=5 + v)
        a.line((-1, 8.6), (6, 7.2 + v), (12, 8.6), (17, 8.2), wide=2.2, seed=9 + v)
        for k in range(4):
            x = 1.5 + k * 4.2
            a.line((x, 3.6 + (k + v) % 2), (x + 1.8, 6.0), wide=1.0, seed=20 + k); a.line((x + 1.8, 10.0), (x + 0.4, 12.6 - (k + v) % 2), wide=1.0, seed=30 + k)
        out.append(a.img)
    return out


@block('scribble_pink_0', 'scribble_pink_1')
def scribble_pink():
    out = []
    for v in range(2):
        a = Wax('pink')
        for k in range(5):
            a.line((3.0, 4.0 + k * 2.0), (12.4, 3.4 + k * 2.1), wide=1.5, seed=60 + k)
        a.r = tones('b03c74', 'd05c90', 'ec84ac', n=7)
        a.ring(7.5, 7.5, 6.6, 1.5, seed=3 + v)
        # eyes and a mouth, pressed hard
        a.r = tones('70183c', '94285a', 'b43c74', n=7)
        for x in (5, 10):
            for y in (4, 5, 6) if v == 0 else (5, 6):
                a.img.putpixel((x, y), a.r[2]); a.img.putpixel((x - 1 if x == 5 else x + 1, y), a.r[4] if y != 4 else CLEAR if False else a.r[5])
        mouth = [(3, 8), (4, 9), (5, 10), (6, 11), (7, 11), (8, 11), (9, 11), (10, 10), (11, 9), (12, 8)] if v == 0 else [(4, 8), (5, 9), (6, 9), (7, 9), (8, 9), (9, 9), (10, 9), (11, 8), (5, 10), (6, 11), (7, 12), (8, 12), (9, 11), (10, 10)]
        for i, (x, y) in enumerate(mouth):
            a.img.putpixel((x, y), a.r[1 + i % 3])
        if v:
            for (x, y) in ((6, 10), (7, 10), (8, 10), (9, 10), (7, 11), (8, 11)):
                a.img.putpixel((x, y), rgb('e8485c') if y == 11 else rgb('5a1430'))
        out.append(a.img)
    return out


@block('drawn_board', 'drawn_board_edge')
def drawn_board():
    a = Wax('brown')
    for y in range(16):
        a.line((-1, y + 0.3), (17, y + 0.2 + (y % 3) * 0.2), wide=1.3, seed=40 + y, press=2.2, shaky=0.5)
    d = Wax('brown')
    d.r = tones('3c2010', '4c2a14', '5c341a', n=7)
    d.img = a.img
    d.line((-1, 0.5), (17, 0.4), wide=1.2, seed=2); d.line((-1, 15.2), (17, 15.3), wide=1.2, seed=3); d.line((-1, 7.6), (6, 7.9), (17, 7.5), wide=1.0, seed=4)
    d.line((11.5, 1), (11.3, 7), wide=1.0, seed=6); d.line((4.2, 8.6), (4.4, 15), wide=1.0, seed=7)
    e = Wax('brown')
    for y in (0, 1, 2):
        e.line((-1, y), (17, y), wide=1.3, seed=60 + y, press=3.0)
    return [a.img, e.img]


@block('drawn_rung')
def drawn_rung():
    a = Wax('brown')
    a.line((3.2, -1), (2.8, 8), (3.4, 17), wide=2.0, seed=71); a.line((12.6, -1), (13.0, 7), (12.4, 17), wide=2.0, seed=72)
    for k, y in enumerate((3.0, 8.2, 13.2)):
        a.line((3, y + 0.5 * (k % 2)), (13, y), wide=1.9, seed=73 + k)
    return a.img


@block('hole')
def hole():
    a = Wax('black')
    a.r = tones('050308', '0c0912', '16121e', '241e2e', n=7)
    for (p, q, s) in (((-1, 0.6), (17, 0.9), 81), ((0.7, -1), (0.4, 17), 82), ((15.0, -1), (15.3, 17), 83), ((-1, 15.2), (17, 14.9), 84)):
        a.line(p, q, wide=2.1, seed=s)
    for k in range(5):
        a.line((1 + k * 3.3, 1), (0.4 + k * 3.4, 2.6 + (k * 5) % 3), wide=1.0, seed=86 + k); a.line((2 + k * 3.1, 14.6), (2.4 + k * 3.1, 13 - (k * 7) % 3), wide=1.0, seed=92 + k)
    return a.img


@block('drawn_door_low', 'drawn_door_high')
def drawn_door():
    """A door as a child draws it, two blocks high: a crooked frame scrawled in black, night and stars behind it, a round handle."""
    big = Image.new('RGBA', (16, 32), CLEAR)
    dark = tones('06040c', '0c0916', '151026', '201a3a', n=7)
    for y in range(3, 32):
        for x in range(2, 14):
            if y > 5 or 4 + (5 - y) <= x <= 11 - (5 - y) or y > 4 and 3 <= x <= 12:
                big.putpixel((x, y), dark[1 + int(nz(x, y, 261, 5, 5, 16, 32) * 4)])
    for (x, y) in ((5, 9), (9, 7), (11, 13), (4, 16), (8, 19), (6, 25), (11, 23), (9, 28), (7, 12)):
        big.putpixel((x, y), rgb('fff4c8') if (x + y) % 2 else rgb('c8d4ff'))
    a = Wax('black', 16, 32)
    a.img = big
    a.line((1.6, 32), (1.9, 14), (1.5, 6), (3.6, 2.6), (7.8, 1.2), (12.0, 2.4), (14.4, 6.2), (14.0, 18), (14.5, 32), wide=2.0, seed=101)
    a.line((2.6, 32), (2.4, 20), (2.7, 9), wide=1.2, seed=103); a.line((13.3, 31), (13.5, 10), wide=1.2, seed=104)
    a.line((0.6, 30.8), (8, 31.2), (15.6, 30.7), wide=1.8, seed=105)
    y_ = Wax('yellow', 16, 32)
    y_.img = big
    y_.ring(11.2, 18.4, 0.9, 1.5, seed=7)
    return [big.crop((0, 16, 16, 32)), big.crop((0, 0, 16, 16))]


# ================================================================== what is held
def thing(parts, rows, touch=None, pal=None):
    return draw(parts, rows, touch, pal)


@item('button')
def button():
    c = T('blue')
    img = thing({'b': P(c, ball(), lo=3, hi=7), 'c': P(c, ball(bounce=0.0), lo=2, hi=5)}, '''
................
................
.....######.....
...##bbbbbb##...
...#bbbbbbbb#...
..#bbbccccbbb#..
..#bbccccccbb#..
..#bbccccccbb#..
..#bbccccccbb#..
..#bbccccccbb#..
..#bbbccccbbb#..
...#bbbbbbbb#...
...##bbbbbb##...
.....######.....
................
................
''')
    for x, y in ((6, 6), (9, 6), (6, 9), (9, 9)):
        img.putpixel((x, y), c[0])
        img.putpixel((x, y + 1), c[6])
    return dots(img, [(7, 7, 6), (8, 8, 6), (8, 7, 7), (7, 8, 5)], T('white'))


@item('thread')
def thread():
    # a little hank, tied round its middle, one end hanging
    c = T('red')
    img = thing({'t': P(c, rod(35, twist=0.16), lo=2, hi=7), 'k': P(T('white'), ball(), lo=3, hi=7)}, '''
................
................
..........###...
........##ttt#..
.......#tttttt#.
......#ttt##tt#.
.....#ttt#.#tt#.
....##tk##.#tt#.
...#tt#kkk#ttt#.
...#t#.#kkttt#..
...#t#..#ttt#...
...#tt##ttt#....
...#tttttt#.....
....#ttt##......
.....###........
................
''')
    return dots(img, [(9, 12, 4), (10, 13, 5), (11, 13, 4), (12, 12, 3), (13, 12, 4)], c)


@item('spring')
def spring():
    c = T('steel')
    img = Image.new('RGBA', (16, 16), CLEAR)
    # five turns of wire along the diagonal: a near half that shines, a far half that does not
    for k in range(5):
        cx, cy = 3.6 + k * 2.2, 12.2 - k * 2.2
        for a in range(0, 360, 12):
            q = math.radians(a)
            u, v = math.cos(q) * 1.1, math.sin(q) * 3.6
            x, y = cx + u * 0.7 + v * 0.7, cy - u * 0.7 + v * 0.7
            far = math.cos(q) < -0.1
            i, j = int(round(x)), int(round(y))
            if 0 <= i < 16 and 0 <= j < 16 and (not far or img.getpixel((i, j))[3] == 0):
                img.putpixel((i, j), c[2 if far else 7 - int(2.5 * (1 + math.sin(q)))])
    return img


@item('cog')
def cog():
    c = T('brass')
    img = thing({'g': P(c, puff(2.5), lo=3, hi=7)}, '''
................
......####......
......#gg#......
..###.#gg#.###..
..#gg#gggg#gg#..
..#gggggggggg#..
...#gggggggg#...
.###ggg##ggg###.
.#ggg##..##ggg#.
.###ggg##ggg###.
...#gggggggg#...
..#gggggggggg#..
..#gg#gggg#gg#..
..###.#gg#.###..
......#gg#......
......####......
''')
    return dots(img, [(6, 5, 8), (7, 5, 8), (5, 6, 8)], c)


@item('rubber_band')
def rubber_band():
    c = T('orange')
    return thing({'r': P(c, puff(1.6), lo=3, hi=7)}, '''
................
................
....#####.......
..##rrrrr##.....
.#rr#####rr##...
.#r#.....##rr##.
.#r#.......##rr#
.#rr#........#r#
..#rr###.....#r#
...##rrr##..#rr#
.....###rr##rr#.
........#rrrr#..
.........####...
................
................
................
''')


@item('cotton')
def cotton_item():
    c = tones('8c8494', 'b0a8b0', 'd0c8cc', 'e8e2e0', 'f8f4ee', 'fffefa', n=9)
    return thing({'c': P(c, grain(puff(3.2), 0.06, 5, 2), lo=3, hi=8, line=(1, 2, 3))}, '''
................
................
......###.......
....##ccc###....
...#cccccccc#...
..#ccccccccc##..
..#cccccccccccc#
.#ccccccccccccc#
.#cccccccccccc#.
.#cccccccccccc#.
..#ccccccccccc#.
..#cccccccccc#..
...##ccc##cc#...
.....###..##....
................
................
''')


@item('bead')
def bead():
    c = tones('083a40', '0e5a60', '1a8084', '30a6a2', '62ccc0', 'a8ecdc', 'f0fff8', n=9)
    img = thing({'b': P(c, ball(), lo=3, hi=8), 'h': P(c, level(0.0), lo=0, hi=1)}, '''
................
................
................
.....#####......
....#bbbbb#.....
...#bbbbbbb#....
..#bbbhhhbbb#...
..#bbh###hbb#...
..#bbh###hbb#...
..#bbbhhhbbb#...
...#bbbbbbb#....
....#bbbbb#.....
.....#####......
................
................
................
''')
    return dots(img, [(5, 5, 8), (4, 6, 8)], c)


@item('marble')
def marble():
    g = tones('28406a', '4a6c98', '7c9cc0', 'aac6dc', 'd2e6f0', 'f4fcff', n=9)
    img = thing({'g': P(g, ball(bounce=0.3), lo=2, hi=7, line=(1, 2, 3))}, '''
................
................
.....######.....
...##gggggg##...
...#gggggggg#...
..#gggggggggg#..
..#gggggggggg#..
..#gggggggggg#..
..#gggggggggg#..
..#gggggggggg#..
..#gggggggggg#..
...#gggggggg#...
...##gggggg##...
.....######.....
................
................
''')
    r, y = T('red'), T('yellow')
    for (x, yy, t) in ((10, 4, 5), (9, 5, 6), (8, 5, 6), (7, 6, 6), (7, 7, 5), (7, 8, 5), (6, 9, 5), (6, 10, 4), (5, 11, 4)):
        img.putpixel((x, yy), r[t]); img.putpixel((x + 1, yy), y[t])
    return dots(img, [(5, 5, 8), (4, 6, 8), (5, 6, 8), (6, 4, 8)], g)


@item('coin')
def coin():
    c = T('copper')
    img = thing({'c': P(c, both(ball(), sheet(0.3)), lo=4, hi=8), 'r': P(c, ball(), lo=2, hi=6)}, '''
................
................
.....######.....
...##cccccc##...
...#cccrrccc#...
..#cccrrrrccc#..
..#ccrrccccccc#.
..#ccrrcccccc#..
..#ccrrcccccc#..
..#ccrrccccccc#.
..#cccrrrrccc#..
...#cccrrccc#...
...##cccccc##...
.....######.....
................
................
''')
    for x, y in ((14, 6), (14, 9)):
        img.putpixel((x, y), CLEAR)
    # a moon struck on it: its edge catches the light on one side, and is dark on the other
    for (x, y) in ((7, 4), (8, 4), (6, 5), (5, 6), (5, 7), (5, 8), (5, 9), (6, 10), (7, 11), (8, 11)):
        img.putpixel((x, y), c[3])
    for (x, y) in ((9, 5), (8, 6), (7, 7), (7, 8), (8, 9), (9, 10)):
        img.putpixel((x, y), c[8])
    for (x, y) in ((7, 5), (8, 5), (6, 6), (7, 6), (6, 7), (6, 8), (6, 9), (7, 9), (7, 10), (8, 10)):
        img.putpixel((x, y), c[6])
    return img


@item('clip')
def clip():
    # one wire, bent three times: down on the right, round, up on the left, over the top, down inside, and up again half the way
    c = T('steel')
    img = Image.new('RGBA', (16, 16), CLEAR)
    way = [(12, y) for y in range(4, 12)] + [(11, 12), (10, 13), (9, 14), (8, 14), (7, 14), (6, 13), (5, 12)] + [(4, y) for y in range(11, 3, -1)] + [(5, 3), (6, 2), (7, 2), (8, 2), (9, 3)] \
        + [(10, y) for y in range(4, 10)] + [(9, 10), (8, 11), (7, 10)] + [(6, y) for y in range(9, 5, -1)]
    on = set(way)
    for x, y in way:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = (x + dx, y + dy)
            if q not in on:
                img.putpixel(q, c[1] if dx + dy > 0 else c[2])
    for k, (x, y) in enumerate(way):
        right, low = (x + 1, y) in on or (x - 1, y) in on, y > 9
        img.putpixel((x, y), c[7 if x < 7 and not low else 6 if y < 4 else 5 if x in (10, 4, 6) else 4])
    for q in ((4, 5), (4, 6), (10, 5), (6, 7), (12, 5)):
        img.putpixel(q, c[8])
    return img


@item('paper')
def paper():
    c = tones('8c8070', 'b8ac98', 'dcd2be', 'f2eadc', 'fdf9f0', n=9)
    img = thing({'p': P(c, sheet(0.18), lo=5, hi=8, line=(1, 2, 3)), 'f': P(c, sheet(0.1), lo=3, hi=5)}, '''
................
...########.....
...#pppppp##....
...#pppppp#f#...
...#pppppp#ff#..
...#pppppp####..
...#ppppppppp#..
...#ppppppppp#..
...#ppppppppp#..
...#ppppppppp#..
...#ppppppppp#..
...#ppppppppp#..
...#ppppppppp#..
...#ppppppppp#..
...###########..
................
''')
    b = T('light_blue')
    for y in (4, 6, 8, 10, 12):
        for x in range(4, 13 if y > 5 else 10):
            img.putpixel((x, y), b[6])
    for y in range(2, 14):
        img.putpixel((5, y), T('red')[6])
    return img


@item('matchbox')
def matchbox_item():
    b, w, s = T('blue'), T('yellow'), T('brown')
    img = thing({'t': P(b, sheet(0.2), lo=4, hi=6), 'l': P(w, sheet(0.2), lo=4, hi=7), 's': P(s, grain(level(0.4), 0.25, 3), lo=2, hi=5), 'c': P(T('pine'), level(0.6), lo=4, hi=6)}, '''
................
................
................
......#########.
....##tttttttt#.
...#tttlllltt##.
..#ttllllltt#s#.
.#tttllltttt#s#.
#tttttttttt#ss#.
##########tsss#.
#ccccccc#ssss#..
#c######ssss#...
#ssssssssss#....
###########.....
................
................
''')
    # a small sun on the label
    return dots(img, [(7, 6, 3), (8, 6, 3), (6, 7, 4)], T('red'))


@item('spool')
def spool():
    w, r = T('pine'), T('red')
    img = thing({'t': P(w, ball(cy=3, ry=3), lo=5, hi=8), 'w': P(w, rod(90), lo=3, hi=7), 'r': P(r, rod(90), lo=2, hi=7), 'h': P(w, level(0), lo=1, hi=1)}, '''
................
....########....
..##tttttttt##..
..#ttthhhhttt#..
..##tttttttt##..
..#w########w#..
...##rrrrrr##...
....#rrrrrr#....
....#rrrrrr#....
....#rrrrrr#....
....#rrrrrr#....
...##rrrrrr##...
..#wwwwwwwwww#..
..#wwwwwwwwww#..
...##########...
................
''')
    for y in (7, 9, 11):
        for x in range(5, 11):
            p = img.getpixel((x, y))
            img.putpixel((x, y), blend(p, r[1], 0.30))
    return dots(img, [(11, 11, 5), (12, 10, 4), (13, 11, 5), (13, 12, 4)], r)


@item('key')
def key():
    c = T('brass')
    img = thing({'k': P(c, puff(2.0), lo=3, hi=7), 's': P(c, rod(-45), lo=3, hi=7)}, '''
...####...####..
..#kkkk#.#kkkk#.
.#kk##kk#kk##kk#
.#k#..#kkk#..#k#
.#kk##kkkkk##kk#
..#kkkkkkkkkkk#.
...###kkkkk###..
.....##sss##....
......#sss#.....
......#sss#.....
......#sss#.....
......#sss#.....
.....##sss##....
.....#sssss#....
.....#######....
................
''')
    return dots(img, [(3, 1, 8), (10, 1, 8), (7, 5, 8)], c)


SOCK_ROWS = '''
................
.....########...
.....#cccccc#...
.....#cccccc#...
.....########...
.....#mmmmmm#...
.....#mmmmmm#...
.....#mmmmmm#...
.....#mmmmmm#...
....#hmmmmmm#...
...##hhmmmmm#...
.##tmmhhmmmm#...
#tttmmmmmmm#....
#ttttmmmmm#.....
.#########......
................
'''


@item(*[f'sock_{i}' for i in range(6)])
def sock():
    out = []
    for v, (a, b) in enumerate(SOCKS):
        m, o = T(a), T(b)
        rows = SOCK_ROWS
        img = thing({'c': P(o, rod(90, twist=0.10), lo=4, hi=7), 'm': P(m, puff(4.0), lo=3, hi=6), 't': P(o, puff(3.0), lo=4, hi=7), 'h': P(o, level(0.45), lo=4, hi=6)}, rows)
        lines = [r for r in rows.strip('\n').split('\n')]
        for y, row in enumerate(lines):
            for x, ch in enumerate(row):
                if ch != 'm':
                    continue
                hit = (y % 3 == 2) if v == 0 else ((x + (y // 2) % 2 * 2) % 4 == 1 and y % 2 == 0) if v == 1 else ((x, y) in ((8, 6), (7, 7), (8, 7), (9, 7), (8, 8), (10, 10), (5, 12), (6, 12), (7, 12), (6, 13), (6, 11), (11, 5))) if v == 2 else \
                    ((x // 2 + y // 2) % 2 == 0) if v == 3 else ((y + (0, 1, 1, 0)[x % 4]) % 3 == 0) if v == 4 else ((x, y) in ((7, 6), (9, 6), (7, 7), (8, 7), (9, 7), (8, 8), (9, 11), (7, 12), (8, 12), (9, 12), (10, 11), (8, 13)))
                if hit:
                    img.putpixel((x, y), o[6 if x < 10 else 5])
        out.append(img)
    return out


# ------------------------------------------------------------------ toys
FLASH = '''
..####..........
.#llhh##........
#llllhhh#.......
#lllhhhhh#......
#hhhhhhhh#......
#hhhhhhhbb#.....
.#hhhhhbbbb#....
..#hhhbbybbb#...
...##bbbbbbbb#..
.....#bbbbbbbb#.
......#bbbbbbbb#
.......#bbbbbbg#
........#bbbbgg#
.........#bbggg#
..........#ggg#.
...........###..
'''


@item('flashlight', 'flashlight_on')
def flashlight():
    out = []
    for on in (False, True):
        lens = tones('b88a30', 'f0c860', 'ffe898', 'fffad8', 'fffff4', n=9) if on else tones('3c4456', '5c687c', '8c9aae', 'b8c6d4', 'e2ecf2', n=9)
        img = thing({'l': P(lens, ball(), lo=4 if on else 3, hi=8 if on else 6), 'h': P(T('steel'), rod(45), lo=3, hi=7), 'b': P(T('red'), rod(45), lo=2, hi=7), 'g': P(T('steel'), rod(45), lo=2, hi=6), 'y': P(T('yellow'), level(1.0), lo=5, hi=6)}, FLASH)
        out.append(img)
    return out


@item('yoyo', 'yoyo_out')
def yoyo():
    r, w = T('red'), T('white')
    a = thing({'r': P(r, ball(), lo=3, hi=7), 'w': P(w, ball(), lo=4, hi=7), 'g': P(T('brass'), ball(), lo=4, hi=8)}, '''
............##..
...........#..#.
...........#..#.
....#####...##..
..##rrrrr##.#...
.#rrrwwwrrr#....
.#rrwwwwwrr#....
#rrwwrrrwwrr#...
#rrwwrggrwwr#...
#rrwwrggrwwr#...
#rrwwrrrwwrr#...
.#rrwwwwwrr#....
.#rrrwwwrrr#....
..##rrrrr##.....
....#####.......
................
''')
    s = [(12, 0, 6), (13, 0, 7), (11, 1, 6), (14, 1, 5), (11, 2, 5), (14, 2, 4), (12, 3, 5), (13, 3, 4), (12, 4, 5)]
    dots(a, s, w)
    b = Image.new('RGBA', (16, 16), CLEAR)
    dots(b, [(6, 2, 7), (7, 1, 8), (8, 1, 7), (9, 2, 6), (10, 3, 6), (10, 4, 5), (9, 5, 5), (8, 6, 5), (7, 6, 6), (6, 5, 6), (5, 4, 7), (5, 3, 7), (8, 7, 6), (8, 8, 5), (7, 9, 6), (7, 10, 5), (7, 11, 6), (8, 12, 5), (8, 13, 4), (8, 14, 5)], w)
    return [a, b]


def _sling(pull):
    """Seen by the one who aims it: a fork of cherry wood, the rubber going from its two ends to the leather in one's fingers."""
    w, r, l = T('cherry'), T('orange'), T('brown')
    img = thing({'w': P(w, puff(1.8), lo=2, hi=7)}, '''
................
.##..........##.
#ww#........#ww#
#ww#........#ww#
#ww#........#ww#
#www#......#www#
.#www##..##www#.
.#wwwww##wwwww#.
..#wwwwwwwwww#..
...##wwwwww##...
.....#wwww#.....
......#www#.....
......#www#.....
......#www#.....
......#www#.....
.......###......
''')
    for y in range(2, 5):
        for x in (1, 2, 13, 14):
            img.putpixel((x, y), r[6 if y == 3 else 4])
    if pull is None:
        for (x, y, t) in ((3, 3, 5), (4, 4, 5), (5, 5, 4), (6, 5, 4), (9, 5, 4), (10, 5, 4), (11, 4, 5), (12, 3, 5)):
            img.putpixel((x, y), r[t])
        dots(img, [(7, 5, 5), (8, 5, 4), (7, 6, 3), (8, 6, 3)], l)
        return img
    depth = (7, 9, 12)[pull]
    for side in (-1, 1):
        x0, x1 = (3, 6.4) if side < 0 else (12, 8.6)
        for k in range(25):
            t = k / 24
            x, y = x0 + (x1 - x0) * t, 3 + (depth - 3) * t
            img.putpixel((int(round(x)), int(round(y))), r[6 if t > 0.5 else 5])
            if pull and t > 0.55:
                img.putpixel((int(round(x)) - side, int(round(y))), r[3])
    size = 1 + pull * 0.6
    for y in range(16):
        for x in range(16):
            q = math.hypot(x - 7.5, y - depth)
            if q < size + 0.9:
                img.putpixel((x, y), l[5 if (x - 7.5) + (y - depth) < 0 else 3])
            if q < size - 0.1:
                img.putpixel((x, y), T('light_blue')[7 if (x - 7.5) + (y - depth) < 0 else 5])
    return img


@item('slingshot', 'slingshot_0', 'slingshot_1', 'slingshot_2')
def slingshot():
    return [_sling(None), _sling(0), _sling(1), _sling(2)]


@item('water_pistol', 'water_pistol_1', 'water_pistol_2', 'water_pistol_3')
def water_pistol():
    out = []
    for lvl in range(4):
        t_, o, w = T('lime'), T('orange'), T('blue')
        glass = tones('5c8a7a', '84b09c', 'aed0bc', 'd2eada', 'f2fff4', n=9)
        img = thing({'b': P(t_, puff(2.6), lo=3, hi=7), 'n': P(o, rod(0), lo=3, hi=7), 'k': P(o, puff(1.5), lo=3, hi=7), 't': P(glass, sheet(0.3), lo=4, hi=7, alpha=230)}, '''
................
................
......######....
.....#tttttt##..
.....#ttttttkk#.
##...#ttttttkk#.
#n#############.
#nnbbbbbbbbbbb#.
#nnbbbbbbbbbbbb#
#n##bbbbbbbbbbb#
##..####k#bbbb#.
........#k#bbbb#
.........##bbbb#
...........#bbb#
...........####.
................
''')
        for y in range(3, 6):
            if y >= 6 - lvl:
                for x in range(6, 12):
                    img.putpixel((x, y), w[(6 if y == 6 - lvl else 4) + (x == 7)])
        dots(img, [(5, 8, 7), (6, 8, 7), (7, 8, 6)], T('yellow'))
        out.append(img)
    return out


@item('top')
def top():
    r, y, b, w = T('red'), T('yellow'), T('blue'), T('pine')
    return thing({'r': P(r, ball(), lo=3, hi=7), 'y': P(y, rod(90), lo=3, hi=7), 'b': P(b, rod(90), lo=3, hi=7), 'w': P(w, rod(90), lo=3, hi=7), 's': P(T('steel'), level(0.7), lo=3, hi=7)}, '''
.......##.......
......#ww#......
......#ww#......
......#ww#......
....##rwwr##....
..##rrrrrrrr##..
.#yyrrrrrrrryy#.
#yyyyyyyyyyyyyy#
#bbyybbyybbyybb#
#yyyyyyyyyyyyyy#
.#rrrrrrrrrrrr#.
..##rrrrrrrr##..
....#bbbbbb#....
.....##bb##.....
.......ss.......
.......##.......
''')


@item('paper_plane')
def paper_plane():
    c = tones('8a8496', 'b4aeb8', 'd6d0d2', 'efeae4', 'fdfaf4', 'ffffff', n=9)
    img = thing({'a': P(c, sheet(0.2), lo=6, hi=8, line=(2, 3, 4)), 'b': P(c, sheet(0.2), lo=3, hi=5, line=(1, 2, 3)), 'c': P(c, sheet(0.2), lo=5, hi=7, line=(2, 3, 4))}, '''
................
..............##
...........###a#
........###aac#.
.....###aaaacb#.
..###aaaaaacb#..
##aaaaaaaacbb#..
.##aaaaaacbb#...
...##aaacbbb#...
.....##cbbb#....
......#cbbb#....
......#c##b#....
......##..##....
......#.........
................
................
''')
    return dots(img, [(5, 6, 5), (6, 6, 5), (8, 5, 5), (9, 4, 5)], T('light_blue'))


@item('car')
def car():
    r, w, k, s = T('red'), T('white'), T('black'), T('steel')
    img = thing({'r': P(r, puff(2.6), lo=3, hi=7), 'k': P(k, ball(), lo=2, hi=5, apart=True), 'g': P(T('light_blue'), sheet(0.3), lo=5, hi=8), 's': P(s, ball(), lo=5, hi=8, apart=True), 'b': P(T('brown'), sheet(), lo=3, hi=6), 'y': P(T('brass'), puff(1.2), lo=3, hi=7)}, '''
................
................
.....##.........
....#gg#....##..
....#g##...#yy#.
...#gg#b####yy#.
.###gg#bb#r###..
#rrrrrrrrrrrrr#.
#yrrrrrrrrrrrrr#
#rrrrrrrrrrrrrr#
#rr####rrr####r#
.##kkkk###kkkk#.
..#kssk#.#kssk#.
..#kssk#.#kssk#.
..#kkkk#.#kkkk#.
...####...####..
''')
    return dots(img, [(7, 7, 7), (8, 7, 7), (9, 7, 7), (7, 8, 6), (8, 8, 7), (9, 8, 6), (8, 9, 6)], w)


@item('bear')
def bear():
    f, p, b = T('brown'), tones('8a6844', 'b08c62', 'ceae84', 'e6caa2', 'f8ead0', n=9), T('blue')
    f = tones('4a2c18', '7a4a2a', '9c683e', 'bc8a56', 'd8ae7c', 'f0d4ac', n=9)
    img = thing({'f': P(f, puff(3.4), lo=3, hi=7), 'p': P(p, puff(2.0), lo=4, hi=8), 'b': P(b, puff(1.4), lo=3, hi=7), 'k': P(T('black'), level(0.3), lo=1, hi=2)}, '''
..###......###..
.#fff######fff#.
.#fpffffffffpf#.
.#fffffffffffff#
..#fkfffffkfff#.
..#ffffppffff#..
..#fffpkkpfff#..
...#ffppppff#...
...##bbbbbb##...
..#ffbbbbbbff#..
.#ff#fppppf#ff#.
.#ff#fppppf#ff#.
..##ffppppff##..
.#fffffppfffff#.
.#ppff####ffpp#.
..####....####..
''')
    img.putpixel((15, 3), CLEAR)
    return img


@item('soldier')
def soldier():
    c, r, w, k, g, s = T('blue'), T('red'), T('white'), T('black'), T('brass'), tones('7a4c3a', 'a8765a', 'd0a080', 'eec8a8', 'fae4d0', n=9)
    img = thing({'c': P(c, rod(90), lo=3, hi=7), 'r': P(r, level(0.7), lo=3, hi=6), 'w': P(w, rod(90), lo=4, hi=7), 'k': P(k, rod(90), lo=2, hi=5), 'g': P(g, level(0.7), lo=4, hi=7), 's': P(s, sheet(), lo=5, hi=7), 'm': P(T('steel'), rod(90), lo=4, hi=7)}, '''
......##........
......#r#....##.
.....#kkk#...#m#
.....#kkk#...#m#
.....#ggg#...#m#
....#kkkkk#..#m#
.....#sss#...#m#
.....#sss#...#m#
...##gcccg##.#m#
...#ccwcwcc##mm#
...#ccgwgcccsm#.
...#sccwccc#mm#.
....#cwcwc##.#..
....#rrrrr#.....
....#ww#ww#.....
....#kk#kk#.....
''')
    img.putpixel((6, 6), rgb('1e1a28')); img.putpixel((8, 6), rgb('1e1a28')); img.putpixel((7, 7), rgb('b06a50'))
    return img


# ------------------------------------------------------------------ the same, as they are found: something gone from each, and grey with dust
def aged(img, seed, much=0.32):
    out = img.copy()
    for y in range(16):
        for x in range(16):
            p = out.getpixel((x, y))
            if p[3]:
                q = blend(p, rgb('8e8890'), much)
                if y and out.getpixel((x, y - 1))[3] == 0 and _hash(x, y, seed) > 0.35 and y > 1:
                    q = blend(q, rgb('c8c3c4'), 0.55)
                out.putpixel((x, y), (q[0], q[1], q[2], p[3]))
    return out


def cut(img, pts):
    for x, y in pts:
        img.putpixel((x, y), CLEAR)
    return img


@item('broken_yoyo')
def broken_yoyo():
    img = yoyo()[0]
    # no thread, and a half of it stands off
    cut(img, [(x, y) for x in range(10, 16) for y in range(0, 5)])
    img = aged(img, 3)
    d = rgb('2a2028')
    for (x, y) in ((6, 4), (6, 5), (7, 6), (6, 7), (7, 8), (7, 9), (6, 10), (7, 11), (7, 12), (6, 13)):
        img.putpixel((x, y), d)
    return img


@item('broken_slingshot')
def broken_slingshot():
    img = _sling(None)
    cut(img, [(4, 4), (5, 5), (6, 5), (7, 5), (8, 5), (9, 5), (10, 5), (11, 4), (3, 3), (12, 3)])
    img = aged(img, 5)
    o = T('orange')
    dots(img, [(3, 5, 4), (4, 6, 4), (4, 7, 3), (12, 5, 4), (11, 6, 3)], o)
    return img


@item('broken_water_pistol')
def broken_water_pistol():
    img = water_pistol()[0]
    # its cap is off, its nozzle gone, a crack in the tank
    cut(img, [(x, y) for x in range(12, 15) for y in range(3, 6)] + [(0, y) for y in range(5, 11)] + [(1, y) for y in range(5, 11)])
    img = aged(img, 7)
    for (x, y) in ((8, 2), (8, 3), (9, 4), (8, 5), (9, 6)):
        img.putpixel((x, y), rgb('242030'))
    return img


@item('broken_top')
def broken_top():
    img = aged(top(), 9)
    cut(img, [(6, 1), (7, 1), (8, 1), (9, 1), (7, 0), (8, 0), (6, 2), (7, 2), (8, 2), (9, 2), (14, 7), (15, 7), (15, 8), (14, 8), (15, 9), (13, 7)])
    for (x, y) in ((6, 3), (9, 3), (7, 3), (8, 3), (12, 7), (13, 8), (14, 9)):
        img.putpixel((x, y), rgb('4a3a30'))
    return img


@item('broken_car')
def broken_car():
    img = car()
    # a wheel gone, no key, the glass out of its frame
    cut(img, [(x, y) for x in range(10, 16) for y in range(3, 7)] + [(x, y) for x in range(8, 16) for y in range(11, 16)] + [(5, 3), (6, 3), (5, 4), (5, 2), (6, 2)])
    img = aged(img, 11)
    dots(img, [(10, 10, '1c1822'), (11, 10, '2a2430'), (12, 10, '1c1822'), (13, 10, '2a2430'), (11, 9, '3a3444'), (12, 9, '3a3444'), (9, 6, '4a4048'), (8, 6, '4a4048')], None)
    return img


@item('broken_bear')
def broken_bear():
    img = bear()
    # one arm off, cotton where it was, and an eye gone
    cut(img, [(x, y) for x in range(12, 16) for y in range(9, 13)] + [(12, 9), (13, 9)])
    img = aged(img, 13, 0.26)
    w = tones('b4aca8', 'ece6de', 'fffefa', n=5)
    dots(img, [(11, 9, 3), (12, 10, 4), (11, 10, 4), (12, 11, 3), (11, 11, 2), (13, 10, 2)], w)
    f = rgb('9c7a5a')
    img.putpixel((10, 4), f); img.putpixel((9, 4), rgb('4a3020')); img.putpixel((11, 4), rgb('4a3020'))
    return img


@item('broken_soldier')
def broken_soldier():
    img = soldier()
    cut(img, [(x, y) for x in range(12, 16) for y in range(0, 14)] + [(8, 14), (9, 14), (10, 14), (8, 15), (9, 15), (10, 15), (7, 14), (7, 15)])
    img = aged(img, 15, 0.42)
    s = T('steel')
    dots(img, [(8, 14, 5), (9, 14, 7), (8, 15, 3), (10, 15, 6)], s)
    return img


# ------------------------------------------------------------------ building
@item('peg')
def peg_item():
    w, s = T('pine'), T('steel')
    return thing({'w': P(w, rod(-45), lo=3, hi=7, apart=True), 's': P(s, puff(1.4), lo=3, hi=7)}, '''
...........##...
..........#ww#..
.........#ww##..
........#ww##w#.
.......#ww##ww#.
......#ww##ww#..
.....#ssssww#...
....#sswwss#....
...#wwsswws#....
..#ww##wsss.....
.#ww##ww##......
#ww##ww#........
#w##ww#.........
.#.#w#..........
...##...........
................
''')


@item('blanket')
def blanket():
    b, r, y, w = T('light_blue'), T('red'), T('yellow'), T('white')
    img = thing({'b': P(b, puff(3.0), lo=3, hi=7), 'r': P(r, puff(3.0), lo=3, hi=7), 'y': P(y, puff(3.0), lo=3, hi=7), 'e': P(w, rod(0), lo=4, hi=7)}, '''
................
................
..############..
.#bbbbrrrryyyy#.
#bbbbbrrrryyyyy#
#bbbbbrrrryyyyy#
#eeeeeeeeeeeeee#
.##############.
#yyyyybbbbrrrrr#
#yyyyybbbbrrrrr#
#yyyyybbbbrrrrr#
#eeeeeeeeeeeeee#
.##############.
................
................
................
''')
    for x in range(2, 14, 3):
        for y in (4, 9):
            img.putpixel((x, y), w[7])
    return img


@item('travel_fort')
def travel_fort():
    b, r, y, k = T('light_blue'), T('red'), T('yellow'), tones('2a1810', '4a2c1a', '6a4226', n=9)
    img = thing({'b': P(b, fade(1, 1, 1.0, 0.1), lo=3, hi=7), 'r': P(r, fade(1, 1, 1.0, 0.1), lo=3, hi=7), 'y': P(y, fade(1, 1, 1.0, 0.1), lo=3, hi=7), 'i': P(k, level(0.3), lo=0, hi=3), 'l': P('ember', glow(7.5, 11, 3), lo=5, hi=8), 'w': P(T('pine'), rod(90), lo=4, hi=7)}, '''
................
.......##.......
......#ww#......
.....#bbrr#.....
.....#bbrr#.....
....#bbbrrr#....
....#bbbrrr#....
...#yyyiibbb#...
...#yyiiiibb#...
..#yyyiiiibbb#..
..#yyiilliibb#..
.#rrriilliiyyy#.
.#rrriilliiyyy#.
#rrrriiiiiiyyyy#
################
................
''')
    return img


@item('garland')
def garland_item():
    img = Image.new('RGBA', (16, 16), CLEAR)
    g = T('green')
    pts = []
    for k in range(60):
        t = k / 59
        x, y = 0.8 + t * 14.2, 3.0 + math.sin(t * math.pi) * 5.0 - t * 1.2
        pts.append((int(round(x)), int(round(y))))
    for i, (x, y) in enumerate(dict.fromkeys(pts)):
        img.putpixel((x, y), g[4 + i % 2])
        if 0 <= y + 1 < 16 and i % 3 == 0:
            img.putpixel((x, y + 1), g[2])
    for (x, y, c) in ((2, 6, 'red'), (5, 9, 'yellow'), (8, 10, 'green'), (11, 9, 'blue'), (13, 5, 'pink')):
        r = tones(*BULBS[c], n=5)
        o = blend(r[0], rgb('201020'), 0.5)
        for (i, j) in ((-1, 0), (2, 0), (-1, 1), (2, 1), (0, 3), (1, 3), (-1, 2), (2, 2)):
            if 0 <= x + i < 16 and 0 <= y + j < 16:
                img.putpixel((x + i, y + j), o)
        for i in range(2):
            for j in range(3):
                if 0 <= x + i < 16:
                    img.putpixel((x + i, y + j), r[4 if (i, j) == (0, 0) else 3 if j < 2 else 2])
        img.putpixel((x, y - 1), g[3]); img.putpixel((min(15, x + 1), y - 1), g[2])
    return img


@item('caltrops')
def caltrops_item():
    parts = {'r': P(T('red'), puff(1.6), lo=3, hi=7), 'y': P(T('yellow'), puff(1.6), lo=3, hi=7), 'b': P(T('blue'), puff(1.6), lo=3, hi=7), 'g': P(T('lime'), puff(1.6), lo=3, hi=7), 'w': P(T('white'), puff(1.6), lo=4, hi=8)}
    return thing(parts, '''
................
...#.#..........
..#r#r##........
..#rrrr#..#.#...
..#rrrr#.#y#y#..
...####..#yyyy#.
.....#.#.#yyyy#.
.#..#w#w#.####..
#g#.#wwww#......
#gg##wwww#.#.#..
#ggg#####.#b#b#.
#gg#..#.#.#bbbb#
.##..#r#r##bbbb#
.....#rrrr#####.
.....#rrrr#.....
......####......
''')


# ------------------------------------------------------------------ wax, the album, a leaf out of it
@item(*['crayon_' + c for c in ('yellow', 'brown', 'blue', 'green', 'red', 'black', 'pink', 'white')])
def crayon():
    out = []
    for c in ('yellow', 'brown', 'blue', 'green', 'red', 'black', 'pink', 'white'):
        w = WAXES[c]
        r = tones(blend(rgb(w[0]), rgb('0e0a1c'), 0.45), *w, blend(rgb(w[-1]), rgb('fffdf4'), 0.5), n=9)
        lab_ = tones(blend(rgb(w[0]), rgb('0e0a1c'), 0.6), w[0], w[1], w[2], n=9) if c != 'white' else tones('5a5464', '8c8694', 'b4aeb8', 'd4d0d4', n=9)
        img = thing({'c': P(r, rod(-45), lo=3, hi=8), 'p': P(lab_, rod(-45), lo=3, hi=8), 'l': P(T('white'), rod(-45), lo=4, hi=7)}, '''
..............#.
............##c#
...........#ccc#
..........#pccc#
.........#pppc#.
........#plppp#.
.......#plllp#..
......#pllllp#..
.....#pplllp#...
....#pppplp#....
...#pppppp#.....
..#cccppp#......
..#ccccp#.......
.#cccc##........
.####...........
................
''')
        out.append(img)
    return out


@item('album')
def album():
    c, p, y = T('blue'), T('white'), T('yellow')
    img = thing({'c': P(c, sheet(0.22), lo=3, hi=6), 'p': P(p, level(0.6), lo=4, hi=7), 's': P(T('steel'), level(0.7), lo=4, hi=7)}, '''
................
.s.s.s.s.s.s....
.#############..
.#ccccccccccc##.
.#ccccccccccc#p#
.#ccccccccccc#p#
.#ccccccccccc#p#
.#ccccccccccc#p#
.#ccccccccccc#p#
.#ccccccccccc#p#
.#ccccccccccc#p#
.#ccccccccccc#p#
.#ccccccccccc#p#
.##############.
................
................
''')
    # on the cover a white field, and somebody drawn on it with a head too large
    for yy in range(5, 12):
        for x in range(4, 11):
            img.putpixel((x, yy), p[7 if x < 10 and yy < 11 else 5])
    dots(img, [(7, 6, 5), (8, 6, 4), (7, 7, 4), (8, 7, 5), (7, 8, 3), (7, 9, 3), (6, 9, 4), (9, 8, 4), (8, 9, 4), (6, 10, 3), (8, 10, 3)], T('red'))
    dots(img, [(5, 5, 6), (4, 5, 5), (5, 6, 5), (4, 6, 6)], y)
    return img


@item('drawing')
def drawing():
    c = tones('8c8070', 'b8ac98', 'dcd2be', 'f2eadc', 'fdf9f0', n=9)
    img = thing({'p': P(c, sheet(0.12), lo=6, hi=8, line=(1, 2, 3))}, '''
................
..#############.
..#ppppppppppp#.
..#ppppppppppp#.
..#ppppppppppp#.
..#ppppppppppp#.
..#ppppppppppp#.
..#ppppppppppp#.
..#ppppppppppp#.
..#ppppppppppp#.
..#ppppppppppp#.
..#ppppppppppp#.
..#ppppppppppp#.
..#ppppppppppp#.
..#############.
................
''')
    dots(img, [(3, 12, 5), (4, 12, 4), (5, 12, 5), (6, 12, 4), (7, 12, 5), (8, 12, 4), (9, 12, 5), (10, 12, 4), (11, 12, 5), (12, 12, 4), (13, 12, 5), (4, 13, 4), (7, 13, 4), (10, 13, 4)], T('lime'))
    dots(img, [(11, 3, 6), (12, 3, 5), (11, 4, 5), (12, 4, 6), (13, 5, 5), (10, 5, 5)], T('yellow'))
    dots(img, [(6, 5, 4), (7, 5, 4), (6, 6, 5), (7, 6, 4), (6, 8, 4), (5, 8, 4), (8, 7, 4), (7, 8, 4), (7, 9, 4), (6, 9, 4), (5, 11, 3), (8, 11, 3), (5, 10, 4), (8, 10, 4)], T('purple'))
    return img


@item('door_wax')
def door_wax():
    r = tones('04030a', '0c0914', '1a1524', '2c2438', '443a52', '64587a', n=9)
    img = thing({'c': P(r, rod(-45), lo=3, hi=8), 'p': P(tones('1c1428', '32264a', '4c3c70', '7a68a4', n=9), rod(-45), lo=2, hi=7)}, '''
................
................
................
..........###...
.........#ccc#..
........#cccc#..
.......#pccc#...
......#ppppc#...
.....#ppppp#....
....#ppppp#.....
....#pppp#......
.....###........
................
................
................
................
''')
    return dots(img, [(3, 4, 'fff4c8'), (12, 11, 'fff4c8'), (5, 2, 'c8d4ff'), (13, 8, 'c8d4ff'), (8, 13, 'ffe08a'), (2, 9, 'c8d4ff')], None)


# ------------------------------------------------------------------ the badges: enamel on brass, a pin behind
def badge(field_c, mark):
    g = T('brass')
    f = T(field_c)
    img = thing({'g': P(g, ball(), lo=4, hi=8), 'f': P(f, ball(), lo=3, hi=6)}, '''
................
.....######.....
...##gggggg##...
..#gggffffggg#..
..#ggffffffgg#..
.#ggffffffffgg#.
.#gffffffffffg#.
.#gffffffffffg#.
.#gffffffffffg#.
.#gffffffffffg#.
.#ggffffffffgg#.
..#ggffffffgg#..
..#gggffffggg#..
...##gggggg##...
.....######.....
................
''')
    return mark(img)


@item('badge_1', 'badge_2', 'badge_3')
def badges():
    w, y, r, k = T('white'), T('yellow'), T('red'), T('black')
    # a lit lamp under a blanket's edge; a tin soldier's hat; a door in black wax
    a = badge('blue', lambda i: dots(dots(i, [(7, 4, 8), (8, 4, 8), (6, 5, 7), (7, 5, 8), (8, 5, 8), (9, 5, 7), (6, 6, 7), (7, 6, 8), (8, 6, 8), (9, 6, 6), (7, 7, 7), (8, 7, 6)], y),
                                    [(3, 8, 6), (4, 9, 6), (5, 9, 6), (6, 8, 7), (7, 9, 6), (8, 9, 6), (9, 8, 6), (10, 9, 5), (11, 9, 5), (12, 8, 5), (4, 10, 4), (5, 10, 5), (6, 10, 5), (7, 10, 5), (8, 10, 4), (9, 10, 5), (10, 10, 4), (11, 10, 4), (6, 9, 5), (9, 9, 5)], w))
    b = badge('red', lambda i: dots(dots(dots(i, [(x, yy, 3 if x < 9 else 2) for x in range(6, 10) for yy in range(5, 9)] + [(x, 9, 2) for x in range(5, 11)], k), [(6, 8, 6), (7, 8, 7), (8, 8, 6), (9, 8, 5), (7, 6, 7), (8, 6, 6)], T('brass')), [(8, 4, 8), (8, 3, 7), (9, 4, 6)], w))
    c = badge('green', lambda i: dots(dots(i, [(6, 5, 2), (7, 4, 2), (8, 4, 2), (9, 5, 2), (5, 6, 2), (10, 6, 2)] + [(5, yy, 2) for yy in range(7, 12)] + [(10, yy, 2) for yy in range(7, 12)] + [(x, yy, 0) for x in range(6, 10) for yy in range(6, 12)] + [(7, 5, 0), (8, 5, 0)], k), [(9, 8, 8), (7, 7, 6), (8, 10, 5)], y))
    return [a, b, c]


def main(argv):
    done, n = set(), 0
    for table, folder in ((BLOCK, 'block'), (ITEM, 'item')):
        for name in table:
            if argv and not any(a in name for a in argv):
                continue
            f, group = table[name]
            if (folder, group) in done:
                continue
            done.add((folder, group))
            r = f()
            for k, img in zip(group, r if isinstance(r, list) else [r]):
                save(img, f'{folder}/bed_{k}.png')
                n += 1
    print(n, 'pictures of what is used and held')


if __name__ == '__main__':
    main(sys.argv[1:])
