"""The eleven postcards of the hotel: a picture of 96 by 60 for each, the card they are printed on, the back of it, and a little one of each for the pocket. Every picture is painted with light
first (what glows throws light on what is by it) and brought down to a few dozen colours after that, as a print of that time would be.
    python3 tools/own_cards.py [numbers]"""
import math, os, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hotel_kit import *
from hotel_kit import _hash as _hash3
from even import strokes
from px import save

W, H = 96, 60
def _hash(a, b, s=0):
    return _hash3(a, b, s)
def col(c):
    return np.array([int(c[i:i + 2], 16) for i in (0, 2, 4)], float)

class Card:
    def __init__(s):
        s.a = np.zeros((H, W, 3)); s.g = np.zeros((H, W, 3)); s.y, s.x = np.mgrid[0:H, 0:W].astype(float)

    # ---- ground
    def sky(s, *stops, y0=0, y1=H):
        ys = [y0 + (y1 - y0) * i / (len(stops) - 1) for i in range(len(stops))]
        for k in range(3):
            v = np.interp(np.arange(H), ys, [col(c)[k] for c in stops])
            s.a[y0:y1, :, k] = v[y0:y1, None]
        return s
    def mask(s, m, c, k=1.0):
        c = col(c) if isinstance(c, str) else np.asarray(c, float)
        s.a = np.where(m[..., None], s.a * (1 - k) + c * k, s.a)
        return s
    def rect(s, x0, y0, x1, y1, c, k=1.0):
        return s.mask((s.x >= x0) & (s.x <= x1) & (s.y >= y0) & (s.y <= y1), c, k)
    def ell(s, cx, cy, rx, ry, c, k=1.0):
        return s.mask(((s.x - cx) / rx) ** 2 + ((s.y - cy) / ry) ** 2 <= 1.0, c, k)
    def poly(s, pts, c, k=1.0):
        m = np.zeros((H, W), bool); n = len(pts)
        X, Y = s.x + 1e-6, s.y + 1e-6
        for i in range(n):
            (x0, y0), (x1, y1) = pts[i], pts[(i + 1) % n]
            if y0 == y1:
                continue
            hit = ((Y >= min(y0, y1)) & (Y < max(y0, y1))) & (X < x0 + (Y - y0) * (x1 - x0) / (y1 - y0))
            m ^= hit
        return s.mask(m, c, k)
    def line(s, x0, y0, x1, y1, c, k=1.0):
        n = int(max(abs(x1 - x0), abs(y1 - y0))) + 1
        for i in range(n + 1):
            x, y = round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n)
            if 0 <= x < W and 0 <= y < H:
                s.a[y, x] = s.a[y, x] * (1 - k) + (col(c) if isinstance(c, str) else c) * k
        return s
    def dot(s, c, *pts):
        for x, y in pts:
            if 0 <= x < W and 0 <= y < H:
                s.a[int(y), int(x)] = col(c)
        return s
    def art(s, x, y, rows_, pal):
        for j, row in enumerate(rows_.strip('\n').split('\n')):
            for i, ch in enumerate(row):
                if ch in pal and 0 <= x + i < W and 0 <= y + j < H:
                    s.a[y + j, x + i] = col(pal[ch])
        return s
    # ---- light
    def shade(s, m, k):
        s.a = np.where(m[..., None], s.a * k, s.a)
        return s
    def dark(s, k):
        s.a *= k
        return s
    def glow(s, cx, cy, r, c, k=0.6, ry=None, m=None):
        """Light: it brightens what it falls on by its own colour, and a little of it hangs in the air."""
        d = np.sqrt(((s.x - cx) / r) ** 2 + ((s.y - cy) / (ry or r)) ** 2)
        f = np.clip(1 - d, 0, 1) ** 1.6 * k
        if m is not None:
            f = f * m
        s.g += f[..., None] * col(c)
        return s
    def lit(s):
        """What has been lit so far is lit; what is painted after this stands before the light."""
        s.a = np.clip(s.a * (1 + s.g / 150.0) + s.g * 0.28, 0, 255); s.g[:] = 0
        return s
    def rain(s, n, seed, c='a8b8e0', k=0.35, slant=0.4, long=4):
        for i in range(n):
            x, y = _hash(i, seed) * (W + 20) - 10, _hash(i, seed, 3) * H
            for j in range(long):
                p, q = int(x - j * slant), int(y + j)
                if 0 <= p < W and 0 <= q < H:
                    s.a[q, p] = s.a[q, p] * (1 - k) + col(c) * k
        return s
    def stars(s, n, seed, y1=30, c='dfe6ff'):
        for i in range(n):
            x, y = int(_hash(i, seed) * W), int(_hash(i, seed, 7) * y1)
            s.a[y, x] = s.a[y, x] * 0.35 + col(c) * (0.35 + 0.5 * _hash(i, seed, 9))
        return s
    def out(s, colours=34):
        s.lit()
        # the edges of an old print are a little darker than its middle
        d = np.maximum(np.abs(s.x - W / 2 + 0.5) / (W / 2), np.abs(s.y - H / 2 + 0.5) / (H / 2))
        s.a *= (1 - 0.22 * np.clip(d - 0.55, 0, 1) ** 1.3)[..., None]
        s.a = s.a * 0.96 + np.array([10, 7, 4]) * 0.7
        im = Image.fromarray(np.clip(s.a, 0, 255).astype(np.uint8), 'RGB')
        return im.quantize(colours, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).convert('RGBA')

CARDS = {}
def card(n):
    def f(g):
        CARDS[n] = g
        return g
    return f

CATS = '''
.k...k..
.kkkkk..
.kakak..
.kkkkk..
..kgk...
.kkkkk..
.kkkkkk.
kkkkkkkk
kkkkkkkk
.kkkkkk.
'''
def cat(c, x, y, eyes=True):
    return c.art(x, y, CATS, {'k': '17131f', 'a': 'f6b43c' if eyes else '17131f', 'g': 'd9a63a'})

# ------------------------------------------------------------------------------------------------ 1: the house from the street
@card(1)
def front():
    c = Card().sky('0b0f2c', '1a1c4a', '33296a', '4a3a78', y1=46); c.stars(18, 4, 16)
    c.rect(0, 46, 95, 59, '1b1c30')                                                 # the street
    for x0, x1, y in ((0, 17, 26), (78, 95, 30), (88, 95, 22)):                      # what stands beside it, dark
        c.rect(x0, y, x1, 46, '15142c')
    c.rect(20, 14, 75, 46, '4a3548'); c.poly([(18, 15), (24, 5), (71, 5), (77, 15)], '2c2440'); c.rect(18, 14, 77, 14, '6a5060')
    for y in (22, 30, 38):
        c.rect(20, y, 75, y, '5e4658')
    for i in range(7):
        for j in range(3):
            x, y = 23 + i * 7 + (i > 3) * 1, 16 + j * 8
            c.rect(x, y, x + 3, y + 4, '171a3a'); c.rect(x, y, x + 3, y, '2a2c56')
    for x in (29, 45, 61):                                                          # windows in the roof
        c.rect(x, 8, x + 4, 12, '171a3a'); c.poly([(x - 1, 8), (x + 2, 5), (x + 6, 8)], '3a3050')
    c.rect(40, 40, 55, 46, '2a1a24'); c.rect(43, 41, 52, 46, 'e8a848'); c.rect(47, 41, 48, 46, '5a2c1c')     # the way in
    c.poly([(37, 40), (40, 36), (55, 36), (58, 40)], '8c2434'); c.rect(37, 40, 58, 40, 'c0485a')
    for x in range(39, 57, 4):
        c.line(x + 1, 37, x, 40, 'b03c4c')
    c.rect(33, 1, 62, 4, '241a30')                                                  # a sign on the roof whose lamps burn
    for i, ch in enumerate('#.#.###.###.###.#..'):
        for j in range(3):
            if ch == '#' and not (j == 1 and i in (5, 9)):
                c.dot('ffd98a', (35 + i + i // 3, 1 + j))
    c.rect(37, 24, 40, 28, 'ffd27a'); c.rect(38, 24, 38, 28, '8a5a2c')              # one window in all of it
    c.glow(39, 26, 11, 'ffb050', 0.9); c.glow(48, 44, 22, 'ffa040', 1.0, ry=14); c.glow(47, 3, 26, 'ff9a50', 0.55, ry=10)
    c.rect(11, 30, 11, 47, '2a2a40'); c.rect(9, 27, 13, 30, 'ffe2a0'); c.glow(11, 29, 15, 'ffc870', 0.8); c.lit()
    for j in range(46, 60):                                                         # the wet stones have it all once more
        k = (j - 46) / 14.0
        for x0, x1, h, s_ in ((41, 55, 'ffa040', 0.75), (8, 14, 'ffc870', 0.6), (36, 41, 'ffb050', 0.4)):
            for x in range(x0 + int(2 * math.sin(j * 1.7)), x1 + int(2 * math.sin(j * 1.7 + 1))):
                if (x + j * 3) % 5 != 0 and 0 <= x < W:
                    c.a[j, x] = c.a[j, x] * (1 - s_ * (1 - k)) + col(h) * s_ * (1 - k) * 0.9
    return c.rain(95, 11).out()

# ------------------------------------------------------------------------------------------------ 2: her door, and who sits before it
def corridor(c, wall, wall2, dado, floor, runner):
    c.rect(0, 0, 95, 59, wall)
    for x in range(-4, 100, 8):
        for y in range(-2, 40, 8):
            o = 4 if (y // 8) % 2 else 0
            c.art(x + o, y, '..o..\n.ooo.\no.o.o\n.ooo.\n..o..', {'o': wall2})
    c.rect(0, 36, 95, 47, dado); c.rect(0, 35, 95, 35, 'b88a3c'); c.rect(0, 46, 95, 47, '2a120e')
    for x in range(2, 96, 14):
        c.rect(x, 38, x + 10, 44, '5a2418'); c.rect(x, 38, x + 10, 38, '7c3a24'); c.rect(x, 38, x, 44, '7c3a24')
    c.rect(0, 48, 95, 59, floor); c.rect(0, 51, 95, 57, runner); c.rect(0, 51, 95, 51, 'c89a48'); c.rect(0, 57, 95, 57, 'a87a34')
    return c

@card(2)
def door():
    c = corridor(Card(), '2c3468', '3a4480', '46190f', '3a2014', '7c1c2a')
    c.rect(36, 6, 60, 47, '2a100c'); c.rect(38, 8, 58, 47, '7a3220')                 # the door
    for y0, y1 in ((11, 24), (29, 43)):
        for x0 in (41, 50):
            c.rect(x0, y0, x0 + 6, y1, '612414'); c.rect(x0, y0, x0 + 6, y0, '9a4a2e'); c.rect(x0, y0, x0, y1, '9a4a2e'); c.rect(x0, y1, x0 + 6, y1, '3e160c')
    c.rect(43, 25, 53, 28, 'd8a640'); c.rect(43, 25, 53, 25, 'fbe79c'); c.rect(43, 28, 53, 28, '8a5c18')      # the plate, with nothing on it yet
    c.rect(56, 27, 57, 29, 'f0c860'); c.rect(38, 47, 58, 47, 'ffcf7a')
    for x in (20, 76):                                                              # lamps on either hand
        c.rect(x, 17, x, 22, 'c8943c'); c.poly([(x - 4, 17), (x - 2, 11), (x + 3, 11), (x + 5, 17)], 'ffe6b0'); c.glow(x, 14, 24, 'ffb860', 0.75)
    c.glow(48, 48, 15, 'ffb050', 0.7, ry=7); c.lit()
    cat(c, 65, 43)
    c.ell(69, 53, 6, 1.2, '3a0c14', 0.6); cat(c, 65, 43)
    c.line(73, 51, 77, 48, '17131f'); c.line(77, 48, 77, 45, '17131f')
    return c.out()

# ------------------------------------------------------------------------------------------------ 3: the laundry
@card(3)
def laundry():
    c = Card().sky('5a6c9c', '8094bc', 'a8b6d4', '7886ac'); c.rect(0, 50, 95, 59, '56628c')
    for x in range(0, 96, 6):
        c.line(x, 50, x - 8, 59, '66749e', 0.6)
    c.rect(33, 4, 62, 30, '3c4a78'); c.rect(35, 6, 60, 28, 'e8f0ff'); c.rect(47, 6, 48, 28, '3c4a78'); c.rect(35, 16, 60, 17, '3c4a78'); c.glow(48, 16, 44, 'dce8ff', 0.5)
    c.lit()
    # she is behind them, taller than anybody ought to be, and has a pillow case where a face would be
    c.poly([(45, 54), (44, 26), (47, 20), (53, 20), (56, 26), (55, 54)], '8a90b0'); c.ell(50, 15, 4.4, 6, 'f0f0f4'); c.ell(49, 14, 2.6, 4, 'ffffff', 0.6); c.poly([(45, 9), (47, 5), (54, 5), (55, 9)], 'e4e6f0')
    c.line(45, 27, 41, 40, '7a80a2'); c.line(46, 27, 42, 40, '9aa0bc'); c.ell(41, 42, 2, 2, 'caa24a'); c.dot('f4d884', (40, 41), (41, 45), (42, 46), (40, 46), (39, 44)); c.dot('8a6420', (43, 44), (41, 47))
    for y, seed, dark in ((3, 2, 0.90), (7, 5, 1.0)):                                # the lines, and what hangs on them
        c.line(0, y + 1, 48, y + 3, '3a3440'); c.line(48, y + 3, 95, y, '3a3440')
    def sheet(x0, x1, y0, y1, base, hem=None):
        for x in range(x0, x1 + 1):
            f = 0.5 + 0.5 * math.sin((x - x0) * 0.75 + x0); b = y1 + int(1.4 * math.sin(x * 0.5 + x0))
            v = col(base) * (0.80 + 0.22 * f)
            for y in range(y0, min(H, b + 1)):
                c.a[y, x] = v * (1.0 - 0.10 * (y - y0) / 40.0)
            if hem:
                for y in range(b - 3, b - 1):
                    if 0 <= y < H:
                        c.a[y, x] = col(hem) * (0.85 + 0.2 * f)
        for x in (x0 + 1, x1 - 1):
            c.rect(x, y0 - 2, x, y0 + 1, 'b07a44')
    sheet(0, 20, 5, 46, 'f4f4fa'); sheet(23, 38, 9, 41, 'e8ecf8', '4a68b0'); sheet(63, 78, 9, 44, 'f0f0f8'); sheet(80, 95, 4, 49, 'fafafc')
    c.rect(6, 50, 20, 57, '9a7040'); c.rect(6, 50, 20, 50, 'c89a5c'); c.ell(13, 50, 6.5, 2.6, 'f6f6fb')      # a basket
    return c.out()

# ------------------------------------------------------------------------------------------------ 4: it has rained in
@card(4)
def flood():
    c = Card(); c.rect(0, 0, 95, 59, '3a5a62')
    for x in range(0, 96, 10):
        c.rect(x, 0, x + 4, 40, '33525a')
    c.rect(0, 0, 95, 1, '8a7448'); c.rect(56, 6, 78, 27, '6a4a2c'); c.rect(58, 8, 76, 25, '1a2444'); c.rect(66, 8, 67, 25, '6a4a2c'); c.rect(58, 16, 76, 16, '6a4a2c')
    c.rain(40, 5, 'a8c0f0', 0.0); [c.line(59 + (i * 5) % 17, 9 + (i * 7) % 15, 58 + (i * 5) % 17, 11 + (i * 7) % 15, '8aa4dc', 0.7) for i in range(16)]
    c.poly([(52, 4), (57, 4), (56, 24), (53, 30), (51, 29)], '7c2434'); c.poly([(77, 4), (82, 4), (83, 29), (81, 30), (78, 24)], '7c2434'); c.rect(50, 3, 84, 4, 'c89a48')
    c.rect(12, 8, 26, 19, 'b08a3c'); c.rect(14, 10, 24, 17, '2c4c6c'); c.ell(19, 15, 4, 1.6, 'd8dcc8'); c.line(19, 14, 19, 11, 'e8e8dc')
    wy = 34                                                                       # so high it stands
    c.rect(0, wy, 95, 59, '1e4450')
    for y in range(wy, 60):
        for x in range(96):
            v = math.sin(x * 0.35 + y * 1.3) + math.sin(x * 0.13 - y * 0.9)
            c.a[y, x] = c.a[y, x] * (1.12 if v > 0.9 else 0.92 if v < -0.9 else 1.0) * (1 - (y - wy) * 0.012)
    c.rect(0, wy, 95, wy, '86b4b4')
    # an armchair afloat, and one asleep in it who has noticed nothing
    c.poly([(24, 39), (22, 24), (26, 20), (44, 20), (48, 24), (46, 39)], '8c2a34'); c.poly([(26, 38), (26, 25), (29, 22), (42, 22), (44, 25), (44, 38)], '70202a'); c.rect(21, 30, 26, 39, '9c3440'); c.rect(44, 30, 49, 39, '9c3440'); c.rect(21, 30, 26, 30, 'c8606a'); c.rect(44, 30, 49, 30, 'c8606a')
    c.poly([(29, 38), (30, 29), (33, 27), (39, 27), (42, 29), (43, 38)], '2c3050'); c.ell(36, 25, 3.2, 3.4, 'e4b890'); c.poly([(31, 24), (33, 19), (39, 19), (41, 24)], '1c1a28'); c.rect(30, 24, 42, 24, '1c1a28'); c.line(33, 33, 40, 33, 'e4b890'); c.dot('f4f4f4', (36, 29), (36, 30))
    c.rect(62, 33, 74, 39, '9a6430'); c.rect(62, 33, 74, 33, 'c88a48'); c.rect(65, 33, 65, 39, '5a3418'); c.rect(71, 33, 71, 39, '5a3418'); c.rect(66, 31, 70, 31, '5a3418')                 # and his suitcase
    c.poly([(82, 34), (84, 27), (89, 27), (91, 34)], 'ffe4a4'); c.rect(86, 34, 87, 37, 'c8943c'); c.glow(86, 31, 20, 'ffc060', 0.8)
    c.ell(10, 37, 4, 1.4, 'f0e8d0'); c.ell(10, 36.4, 2, 0.9, 'c84838')
    c.lit(); c.rect(18, 40, 52, 59, '123840', 0.45)
    for x0, x1, y in ((16, 54, 40), (58, 78, 40), (80, 93, 38), (4, 16, 38)):
        for k in range(3):
            c.line(x0 + k * 2, y + k * 3, x1 - k * 2, y + k * 3, '8cc0c0', 0.55 - k * 0.14)
    c.glow(86, 45, 12, 'ffb050', 0.55, ry=12)
    return c.out()

# ------------------------------------------------------------------------------------------------ 5: there is more room on the ceiling
@card(5)
def upside():
    c = Card(); c.rect(0, 0, 95, 59, 'c8a45c')
    for x in range(0, 96, 6):
        c.rect(x, 12, x + 2, 50, 'b8924c')
    c.rect(0, 0, 95, 7, '5a3218'); [c.line(x, 0, x + 4, 7, '7a4826') for x in range(-4, 96, 8)]; c.rect(0, 8, 95, 11, '7c3a24'); c.rect(0, 11, 95, 11, 'c89a48')       # the floor is up there, with its skirting
    c.rect(0, 50, 95, 59, 'efe6cc'); [c.rect(x, 52, x + 9, 58, 'dccfae') for x in range(2, 96, 13)]; [c.rect(x, 52, x + 9, 52, 'c4b48c') for x in range(2, 96, 13)]; c.rect(0, 48, 95, 49, 'd8b468')
    c.rect(34, 8, 62, 10, '8c2434')                                                # a carpet, a table and two chairs keep to it
    c.rect(41, 21, 57, 22, '6a3018'); c.rect(48, 8, 50, 21, '6a3018'); c.poly([(44, 23), (46, 27), (52, 27), (54, 23)], 'f4f0e6'); c.rect(48, 27, 50, 28, 'd0c8b8')
    for x in (30, 63):
        c.poly([(x, 8), (x + 7, 8), (x + 7, 18), (x, 18)], '9c3440'); c.poly([(x + (0 if x < 40 else 5), 8), (x + (2 if x < 40 else 7), 8), (x + (2 if x < 40 else 7), 26), (x + (0 if x < 40 else 5), 26)], '84283a')
    c.rect(10, 24, 22, 38, '8a5c18'); c.rect(12, 26, 20, 36, '6aa0b8'); c.poly([(12, 26), (20, 26), (20, 30), (15, 33), (12, 29)], '4a7a4a'); c.ell(17, 34, 1.4, 1.4, 'fff0b0')     # a picture, the right way up for the room
    # the chandelier stands on the ceiling like a fountain, and somebody has come to sit by it
    c.rect(48, 38, 49, 50, 'c8943c'); c.ell(48.5, 50, 4, 1.4, '8a5c18')
    for dx in (-10, -5, 0, 5, 10):
        c.line(48.5, 42, 48.5 + dx, 38 - abs(dx) * 0.1, 'c8943c'); c.rect(48 + dx, 33, 49 + dx, 37, 'fff4d0'); c.dot('ffffff', (48 + dx, 32)); c.dot('ffca60', (49 + dx, 32))
    c.glow(48, 36, 30, 'ffc868', 0.34); c.lit()
    c.poly([(66, 49), (68, 39), (71, 37), (75, 37), (78, 39), (80, 49)], '5a78c0'); c.rect(68, 49, 72, 50, 'e8e4f0'); c.rect(74, 49, 78, 50, 'e8e4f0'); c.ell(73, 33, 3.4, 3.6, 'f0c8a0'); c.poly([(69, 33), (69, 28), (77, 28), (77, 33), (75, 30), (71, 30)], '5a3418')
    c.line(70, 31, 66, 25, '5a3418'); c.line(76, 31, 80, 25, '5a3418'); c.dot('c03848', (66, 25), (65, 24), (80, 25), (81, 24)); c.dot('3a2418', (72, 33), (74, 33)); c.dot('d07868', (73, 35)); c.rect(69, 42, 76, 45, 'f6ecd0'); c.rect(72, 42, 73, 45, 'b0a080')      # her plaits fall upwards
    return c.out()

# ------------------------------------------------------------------------------------------------ 6: a tree with doors on it
@card(6)
def garden():
    c = Card().sky('0c1238', '1c2660', '2e3a80', '35508a'); c.stars(46, 21, 34); c.ell(78, 10, 5, 5, 'f4f0d8'); c.ell(76, 9, 4.4, 4.6, '18225a', 0.55)
    for x in (0, 24, 48, 72, 95):                                                  # the ribs of the glass
        c.line(x, 0, 48 + (x - 48) * 0.9, 44, '5a7a94', 0.7)
    for y in (14, 29):
        c.line(0, y, 95, y, '5a7a94', 0.5)
    c.rect(0, 44, 95, 59, '1c3420')
    for i in range(70):
        x, y = int(_hash(i, 5) * W), 42 + int(_hash(i, 8) * 16); c.line(x, y + 3, x + int(_hash(i, 2) * 4 - 2), y, '3a6a38' if i % 3 else '5a9048')
    c.poly([(42, 50), (44, 30), (40, 20), (43, 19), (47, 27), (50, 16), (53, 17), (51, 30), (54, 50)], '4a2c18'); c.line(45, 47, 46, 30, '7a5030'); c.line(41, 21, 26, 14, '4a2c18'); c.line(51, 22, 68, 12, '4a2c18'); c.line(50, 18, 49, 6, '4a2c18'); c.line(45, 32, 28, 30, '4a2c18')
    for cx, cy, r in ((24, 12, 8), (38, 7, 9), (52, 5, 9), (67, 10, 8), (32, 22, 6), (60, 18, 7)):
        c.ell(cx, cy, r, r * 0.62, '24502c'); c.ell(cx - 1, cy - 1.5, r * 0.7, r * 0.36, '3c7a3e'); c.ell(cx - 2, cy - 2.4, r * 0.36, r * 0.2, '64a854')
    def hangs(x, y, w, h, wood, open_=False):
        c.line(x + w // 2, y - 3, x + w // 2, y, '6a4a28'); c.rect(x, y, x + w, y + h, '2a120c'); c.rect(x + (0 if w < 4 else 1), y + (0 if w < 4 else 1), x + w - (0 if w < 4 else 1), y + h, 'ffd888' if open_ else wood)
        if open_:
            c.poly([(x + w, y + 1), (x + w + 3, y + 3), (x + w + 3, y + h + 2), (x + w, y + h)], wood); c.glow(x + w / 2, y + h / 2, 17, 'ffb850', 1.0)
        elif w >= 4:
            c.dot('f0c860', (x + w - 2, y + h // 2 + 1)); c.rect(x + 1, y + 1, x + w - 1, y + 1, '9a5a34')
    hangs(23, 19, 6, 12, '7a3220'); hangs(66, 17, 7, 14, '2f4a80'); hangs(37, 14, 3, 6, '8a5a36'); hangs(56, 24, 5, 10, '7a3220'); hangs(16, 15, 2, 4, '5a7a4a'); hangs(30, 33, 8, 13, '6a2c1c', True)
    c.lit()
    # he has a ladder and a lantern, and looks behind every one
    c.line(17, 57, 25, 36, 'b08a50'); c.line(22, 57, 29, 37, 'b08a50'); [c.line(18 + k * 1.6, 54 - k * 4.4, 23 + k * 1.4, 54 - k * 4.4, 'b08a50') for k in range(5)]
    c.poly([(19, 49), (20, 40), (24, 38), (27, 40), (26, 49)], '3a3048'); c.ell(24.5, 35, 2.4, 2.6, 'e0b48c'); c.poly([(22, 35), (22, 32), (26, 32), (27, 34)], 'd8d8e0'); c.line(26, 41, 30, 40, '3a3048'); c.dot('e0b48c', (30, 40)); c.rect(20, 49, 21, 52, '241c30'); c.rect(24, 49, 25, 50, '241c30')
    return c.out()

# ------------------------------------------------------------------------------------------------ 7: the lamps, the old man, and whom he has made
@card(7)
def lamps():
    c = Card(); c.rect(0, 0, 95, 59, '241a34')
    vx, vy = 40.0, 27.0
    c.poly([(0, 0), (95, 0), (vx + 5, vy - 6), (vx - 5, vy - 6)], '3a3048'); c.poly([(0, 59), (95, 59), (vx + 5, vy + 9), (vx - 5, vy + 9)], '3c1c18'); c.poly([(28, 59), (62, 59), (vx + 2, vy + 9), (vx - 2, vy + 9)], '6c1c28')
    c.poly([(0, 0), (vx - 5, vy - 6), (vx - 5, vy + 9), (0, 59)], '3a2850'); c.poly([(95, 0), (vx + 5, vy - 6), (vx + 5, vy + 9), (95, 59)], '46305c'); c.rect(vx - 5, vy - 6, vx + 5, vy + 9, '120c1c')
    for k in (0.0, 0.28, 0.5, 0.68):                                                # doors on either side, smaller and smaller
        for s_ in (-1, 1):
            e = (0 if s_ < 0 else 95); a, b = e + (vx + 5 * s_ - e) * (k + 0.06), e + (vx + 5 * s_ - e) * (k + 0.18)
            y = lambda x, t: (0 if t < 0 else 59) + ((vy - 6 if t < 0 else vy + 9) - (0 if t < 0 else 59)) * abs(x - e) / abs(vx + 5 * s_ - e)
            top = lambda x: y(x, -1) + (y(x, 1) - y(x, -1)) * 0.30
            c.poly([(a, top(a)), (b, top(b)), (b, y(b, 1)), (a, y(a, 1))], '5c2a20'); c.poly([(a + s_, top(a) + 1), (b - s_ * 0.6, top(b) + 1), (b - s_ * 0.6, y(b, 1)), (a + s_, y(a, 1))], '482018')
    for x, y, r, on in ((14, 13, 3, 1), (82, 15, 3, 1), (27, 19, 2, 0), (62, 20, 2, 0), (33, 22, 1, 0), (52, 23, 1, 0)):       # those that burn yet, and those that do not
        c.poly([(x - r, y), (x - r * 0.5, y - r * 1.4), (x + r * 0.5, y - r * 1.4), (x + r, y)], 'ffe2a0' if on else '2a2234'); c.line(x, y, x, y + r, '8a6a34')
        if on:
            c.glow(x, y, 26, 'ffb050', 0.8)
    c.lit()
    # a clock in tails, taller than he is, learns to bow
    c.poly([(52, 57), (54, 30), (58, 26), (66, 28), (67, 57)], '4a2416'); c.poly([(55, 57), (56, 32), (64, 32), (65, 57)], '6e3820'); c.rect(58, 36, 62, 52, '1a0e10'); c.line(60, 36, 60, 46, 'd8a640'); c.ell(60, 48, 1.8, 1.8, 'f4cc60')
    c.ell(58, 22, 7, 7, '4a2416'); c.ell(58, 22, 5.6, 5.6, 'f4ecd4'); [c.dot('3a2a20', (round(58 + 4.6 * math.sin(k * 2 * math.pi / 13)), round(22 - 4.6 * math.cos(k * 2 * math.pi / 13)))) for k in range(13)]; c.line(58, 22, 58, 18, '241810'); c.line(58, 22, 61, 24, '241810')
    c.poly([(51, 57), (52, 40), (55, 36), (56, 57)], '17121f'); c.poly([(64, 57), (65, 36), (68, 40), (70, 57)], '17121f'); c.poly([(58, 31), (54, 29), (54, 33)], 'c03848'); c.poly([(59, 31), (63, 29), (63, 33)], 'c03848'); c.line(53, 40, 47, 46, '17121f'); c.line(54, 40, 48, 47, '17121f'); c.dot('f0f0f0', (46, 47), (47, 47))
    # and he himself, with a lantern
    c.poly([(74, 60), (75, 43), (79, 40), (84, 41), (87, 60)], '6c6690'); c.poly([(74, 60), (75, 43), (77, 42), (78, 60)], 'a89cc4'); c.ell(79, 36, 3, 3.4, 'e0b48c'); c.poly([(76, 35), (77, 31), (82, 32), (83, 38), (80, 34)], 'd8d8e4'); c.dot('d8d8e4', (77, 39), (78, 40), (77, 40)); c.line(76, 45, 71, 48, 'a89cc4'); c.rect(69, 48, 72, 52, 'ffd070'); c.rect(69, 47, 72, 47, '8a5c18'); c.dot('8a5c18', (70, 46), (71, 46)); c.glow(70, 50, 14, 'ffb040', 0.8)
    return c.out()

# ------------------------------------------------------------------------------------------------ 8: what people lose in their sleep
@card(8)
def cloakroom():
    c = Card(); c.rect(0, 0, 95, 59, '2a1a1c')
    for y in (17, 35, 53):
        c.rect(0, y, 95, y + 1, '8a5630'); c.rect(0, y + 2, 95, y + 2, '4a2a18'); c.rect(0, y + 3, 95, y + 4, '1c1014')
    for x in (0, 31, 63, 94):
        c.rect(x, 0, x + 1, 59, '6a3e22'); c.rect(x + 1, 0, x + 1, 59, '4a2a18')
    # above: hats, an alarm clock, a jar with teeth in it
    c.ell(9, 15, 7, 1.8, '3a3a52'); c.poly([(5, 15), (6, 8), (13, 8), (14, 15)], '4a4a68'); c.rect(5, 13, 14, 13, '8c2434'); c.ell(23, 12, 4.6, 4.8, 'b8842c'); c.ell(23, 12, 3.4, 3.6, 'f4ecd4'); c.line(23, 12, 23, 9, '2a1a1c'); c.line(23, 12, 25, 13, '2a1a1c'); c.dot('b8842c', (20, 7), (26, 7), (20, 17), (26, 17))
    c.rect(38, 6, 47, 16, 'a8c8d0'); c.rect(38, 5, 47, 6, 'b89058'); [c.rect(39 + (k * 3) % 8, 15 - k // 3 * 2, 40 + (k * 3) % 8, 15 - k // 3 * 2, 'fffaf0') for k in range(9)]; c.rect(39, 7, 39, 14, 'd8ecf0')
    c.poly([(51, 16), (52, 7), (55, 7), (56, 13), (61, 14), (61, 16)], '6a3c20'); c.rect(51, 16, 61, 16, '2a1408'); c.line(53, 8, 53, 12, 'e8d8b0')      # one boot
    c.rect(67, 9, 79, 16, 'c84848'); c.rect(67, 9, 79, 9, 'e87868'); c.rect(69, 11, 77, 11, 'f4e0c0'); c.rect(82, 6, 91, 16, '4a7a5a'); c.rect(84, 6, 84, 16, 'e8d8a0'); c.rect(82, 10, 91, 10, 'e8d8a0')
    # in the middle: an umbrella, spectacles, a violin without strings; and on shelf thirteen something that is still warm
    c.poly([(3, 33), (16, 22), (18, 24), (6, 34)], '2c3c6c'); c.line(17, 23, 22, 20, 'b08a50'); c.line(22, 20, 24, 22, 'b08a50'); c.line(4, 33, 16, 23, '4a5c94')
    c.ell(26, 32, 1.9, 1.9, 'c8a45c'); c.ell(26, 32, 1.0, 1.0, '2a1a1c'); c.dot('c8a45c', (28, 32))
    c.rect(33, 20, 62, 34, '3a2222'); c.rect(35, 24, 40, 26, 'e8c46a'); c.dot('3a2010', (36, 24), (36, 25), (36, 26), (38, 24), (39, 24), (39, 25), (38, 26), (39, 26))
    c.poly([(46, 34), (45, 28), (46, 25), (50, 24), (53, 26), (53, 34)], 'd03c48'); c.poly([(45, 31), (42, 29), (42, 27), (44, 27), (46, 29)], 'd03c48'); c.rect(46, 32, 53, 34, 'f4ecdc'); c.line(47, 32, 47, 34, 'd8c8b0'); c.line(50, 32, 50, 34, 'd8c8b0'); c.ell(49, 28, 1.2, 1.2, 'ffffff')
    c.glow(48, 29, 17, 'ff9a50', 1.0)
    c.ell(74, 29, 5, 4, 'a85c28'); c.ell(83, 29, 4, 3.4, 'a85c28'); c.rect(74, 27, 83, 31, 'a85c28'); c.ell(77, 29, 1.6, 1.6, '2a1408'); c.line(86, 29, 92, 24, '3a2010')
    # below: suitcases with labels, and somebody's bear
    c.rect(4, 43, 18, 52, '8a5a30'); c.rect(4, 43, 18, 43, 'b88048'); c.rect(8, 41, 13, 42, '5a3418'); c.rect(12, 46, 16, 49, 'f0e2c4'); c.rect(20, 46, 29, 52, '4a3a6a'); c.rect(20, 46, 29, 46, '6a5a90')
    c.ell(41, 47, 4, 4.6, 'b07a44'); c.ell(41, 41, 3.4, 3.2, 'b07a44'); c.dot('b07a44', (38, 38), (44, 38), (39, 37), (43, 37)); c.dot('1c1014', (40, 41), (42, 41)); c.dot('5a3418', (41, 42)); c.ell(41, 48, 2, 2.6, 'd8b080'); c.rect(51, 42, 60, 52, '7c2434'); c.rect(53, 44, 58, 50, '5c1824')
    c.poly([(66, 52), (68, 41), (73, 39), (80, 40), (83, 52)], '5a6a8a'); c.rect(70, 44, 79, 45, '8a9ab8'); c.rect(85, 44, 91, 52, 'caa24a'); c.rect(86, 45, 90, 51, '8a6420')
    c.glow(48, 2, 50, 'ffc070', 0.16)
    return c.out(40)

# ------------------------------------------------------------------------------------------------ 9: somebody has answered
@card(9)
def echo():
    c = Card().sky('0e1a34', '1a2c50', '28406c', y1=44)
    for x in range(0, 96, 12):
        c.rect(x, 0, x, 44, '16264a')
    c.rect(0, 44, 95, 59, '4a6a94')
    for x in range(-10, 110, 11):
        c.line(48 + (x - 48) * 0.7, 44, x, 59, '6a8ab4', 0.7)
    c.line(0, 49, 95, 49, '6a8ab4', 0.5); c.line(0, 54, 95, 54, '6a8ab4', 0.5)
    c.poly([(22, 47), (74, 47), (84, 57), (12, 57)], '7c2434'); c.line(22, 47, 74, 47, 'c89a48'); c.line(12, 57, 84, 57, 'c89a48')       # the carpet he has laid
    def man(x, face, coat, hair, chair, k):
        c.rect(x - 6, 26, x - 5, 53, chair, k); c.rect(x - 6, 40, x + 5, 42, chair, k); c.rect(x + 4, 42, x + 5, 53, chair, k)
        c.poly([(x - 4, 41), (x - 4, 28), (x, 25), (x + 4, 28), (x + 4, 41)], coat, k); c.rect(x, 38, x + 9, 41, coat, k); c.rect(x + 8, 41, x + 9, 52, coat, k); c.ell(x + 1, 21, 3.2, 3.8, face, k); c.poly([(x - 3, 21), (x - 2, 16), (x + 3, 16), (x + 4, 19), (x - 1, 19), (x - 1, 24)], hair, k); c.rect(x + 1, 24, x + 4, 26, hair, k); c.line(x + 2, 30, x + 8, 34, coat, k)
    c.rect(41, 10, 55, 43, '20345c'); c.rect(42, 11, 54, 43, '101c3a')                # a doorway between them, where nobody stands
    c.glow(48, 40, 13, '88b0f0', 0.5, ry=20); c.lit()
    man(24, 'e0b48c', '4a4058', 'd8d8e4', '6a3e22', 1.0)
    for x0, k in ((68, 0.40), (70, 0.35)):                                           # himself, five seconds late, and paler every time
        man(x0 + 4, 'a8d0f0', '6a94d0', 'd0e8ff', '5a7cb0', k)
    # but in the doorway somebody small has just been
    c.poly([(45, 43), (46, 33), (48, 31), (50, 33), (51, 43)], 'c8e0ff', 0.55); c.ell(48, 28, 2.4, 2.6, 'e8f4ff', 0.6); c.line(46, 28, 44, 33, 'c8e0ff', 0.6); c.line(50, 28, 52, 33, 'c8e0ff', 0.6); c.glow(48, 33, 12, 'a8d0ff', 0.7)
    for r in (7, 12, 17):
        for a in range(-50, 51, 7):
            x, y = 34 + r * math.cos(math.radians(a)), 22 + r * math.sin(math.radians(a))
            if x < 41 and 0 <= y < H:
                c.dot('c8dcf8', (int(x), int(y)))
    return c.out()

# ------------------------------------------------------------------------------------------------ 10: a bed that has been slept in
@card(10)
def empty():
    c = Card(); c.rect(0, 0, 95, 59, '4a5478')
    for x in range(0, 96, 7):
        for y in range(0, 44, 9):
            c.art(x + (3 if (y // 9) % 2 else 0), y, '.o.\nogo\n.o.', {'o': '5e6a90', 'g': '8a94b8'})
    c.rect(0, 44, 95, 59, '5a3a28'); [c.line(0, y, 95, y, '4a2e20') for y in (48, 53, 58)]
    c.rect(30, 3, 66, 37, 'd8d4cc'); c.rect(33, 5, 63, 35, '141c4c')                  # the window stands open
    for i in range(26):
        c.dot('e8f0ff', (33 + int(_hash(i, 3) * 31), 5 + int(_hash(i, 6) * 26)))
    c.ell(55, 12, 4.6, 4.6, 'fdf6d8'); c.glow(55, 12, 34, 'c8d4ff', 0.6)
    c.poly([(33, 5), (24, 7), (24, 40), (33, 35)], 'e6e2da'); c.poly([(31, 8), (26, 10), (26, 21), (31, 20)], '2c3a78'); c.poly([(31, 22), (26, 23), (26, 37), (31, 34)], '2c3a78')
    c.poly([(63, 5), (71, 6), (80, 14), (76, 24), (84, 33), (72, 36), (68, 24), (64, 16)], 'f0c8d0'); c.poly([(64, 8), (70, 10), (76, 16), (72, 24), (77, 32), (73, 33), (68, 22), (64, 14)], 'd8a0b0'); c.rect(28, 2, 70, 3, 'c89a48')      # the wind is in the curtain
    c.rect(30, 36, 66, 38, 'e8e4dc'); c.glow(48, 50, 34, '98a8e8', 0.45, ry=12); c.lit()
    cat(c, 42, 27); c.line(50, 36, 53, 39, '17131f'); c.line(53, 39, 53, 42, '17131f')
    # her bed: the blanket with the blue hem lies half on the floor
    c.rect(2, 34, 5, 54, '6a3a22'); c.rect(2, 33, 5, 34, '9a5c36'); c.rect(5, 44, 40, 50, 'e8e4ec'); c.rect(5, 50, 40, 53, '6a3a22'); c.rect(39, 42, 41, 55, '6a3a22'); c.ell(11, 43, 5, 2.6, 'fafafc'); c.ell(11, 43.6, 3, 1.4, 'd8d8e4')
    c.poly([(17, 44), (27, 41), (36, 44), (40, 47), (46, 58), (30, 58), (24, 50)], 'c4d0ec'); c.line(46, 57, 30, 57, '3c5cac'); c.line(45, 55, 29, 55, '3c5cac'); c.line(27, 42, 33, 54, 'a0b0d8'); c.line(34, 44, 41, 55, 'a0b0d8'); c.line(19, 45, 26, 51, 'dce4f6')
    c.rect(82, 14, 95, 55, '2a120e'); c.rect(84, 16, 95, 55, '6a2c1c'); c.rect(86, 19, 94, 30, '58221a'); c.rect(86, 34, 94, 50, '58221a'); c.rect(87, 31, 93, 32, '9a5a44'); c.dot('3a140c', (87, 31), (93, 31)); c.dot('d8a640', (85, 38), (85, 39))       # where the number was there are two holes in the door
    return c.out()

# ------------------------------------------------------------------------------------------------ 11: the view from the window
@card(11)
def dawn():
    c = Card().sky('4a5a9c', '8a7ab8', 'e09a98', 'f8c890', 'fce4b0', y1=40)
    c.ell(20, 38, 9, 9, 'fff4cc'); c.glow(20, 36, 52, 'ffd890', 0.7)
    for x0, x1, y, k in ((26, 58, 11, '6a5a94'), (60, 92, 7, '7a689c'), (2, 22, 17, 'a07aa0')):
        c.ell((x0 + x1) / 2, y, (x1 - x0) / 2, 2.0, k, 0.55); c.ell((x0 + x1) / 2 + 5, y + 2, (x1 - x0) / 3, 1.4, 'f4b8a8', 0.6)
    c.poly([(-1, 40), (12, 36), (30, 38), (50, 34), (70, 37), (97, 33), (97, 62), (-1, 62)], '5a6a68'); c.poly([(-1, 44), (30, 41), (60, 43), (97, 39), (97, 62), (-1, 62)], '46584e')
    c.lit()
    # the house, with a light in every window
    c.rect(60, 16, 92, 46, '7a5464'); c.poly([(58, 17), (63, 8), (89, 8), (94, 17)], '4a3a58'); c.rect(58, 16, 94, 16, 'a07a80')
    for i in range(5):
        for j in range(3):
            x, y = 63 + i * 6, 19 + j * 7; c.rect(x, y, x + 2, y + 3, 'ffe09a')
    c.rect(73, 40, 80, 46, 'ffe8b0'); c.poly([(70, 40), (72, 37), (81, 37), (83, 40)], '9c2c3c'); c.rect(70, 40, 83, 40, 'd05a64'); c.glow(76, 44, 16, 'ffc060', 0.7)
    c.poly([(72, 46), (81, 46), (60, 52), (44, 61), (2, 61), (30, 51)], 'c8b89c'); c.poly([(72, 46), (76, 46), (44, 53), (20, 61), (2, 61), (30, 51)], 'dccbac'); c.lit()
    # two of them under one umbrella, though it has stopped raining; they are in no hurry
    c.poly([(23, 34), (26, 28), (33, 25), (40, 28), (43, 34)], '8c2434'); c.poly([(23, 34), (26, 28), (31, 26), (30, 34)], 'b03c4c'); c.line(33, 24, 33, 46, '3a2418'); [c.dot('6a1a28', (x, 35)) for x in (23, 28, 33, 38, 43)]
    c.poly([(25, 54), (26, 41), (28, 39), (31, 40), (32, 54)], '4a4058'); c.ell(28.5, 37, 2.2, 2.4, 'e0b48c'); c.poly([(26, 37), (26, 34), (31, 34), (31, 36)], 'e4e4ee'); c.rect(26, 54, 27, 56, '241c30'); c.rect(30, 54, 31, 56, '241c30')
    c.poly([(33, 54), (34, 42), (36, 40), (39, 41), (42, 54)], '3c5cac'); c.ell(37, 38, 2.1, 2.3, 'f0c8a0'); c.poly([(35, 38), (35, 35), (39, 35), (40, 43), (38, 41), (38, 37)], '5a3418'); c.rect(35, 54, 36, 56, '3a2418'); c.rect(39, 54, 40, 56, '3a2418'); c.line(31, 45, 34, 45, 'e0b48c')
    c.line(20, 56, 44, 57, '8a7a68', 0.7)
    c.art(76, 41, 'k.k\nkkk\nkkk\nkkk', {'k': '17131f'}); c.dot('17131f', (79, 44), (80, 43))                      # and in the door somebody sees them off
    return c.out(40)

# ================================================================================================ the card itself
def stock():
    img = new(256, 384); bx = W * 2 + 16
    def leaf(y0, base):
        fibre = strokes(208, 146, 13 + y0, 0.003, (2, 5), 0.5)
        for j in range(146):
            for i in range(208):
                e = min(i, j, 207 - i, 145 - j); t = base + fibre[j, i] * 0.5
                if e == 0:
                    t -= 3.0 if (i == 207 or j == 145) else 1.4
                elif e < 3:
                    t -= 0.5
                corner = min(i, 207 - i) + min(j, 145 - j)
                if corner < 5:                                                     # rubbed corners
                    t -= (5 - corner) * 0.5
                if min(i, 207 - i) + min(j, 145 - j) < 2:
                    continue
                put(img, i, y0 + j, tone(PAPER, round(t * 2) / 2))
    leaf(0, 9.5); leaf(146, 9.0)
    for j in range(7, 129):                                                        # a line round the picture
        for i in (7, 200):
            put(img, i, j, tone(PAPER, 5))
    for i in range(7, 201):
        put(img, i, 7, tone(PAPER, 5)); put(img, i, 128, tone(PAPER, 5))
    for k in range(9):                                                             # rules to write on, hardly to be seen any more
        for i in range(12, 196):
            if (i * 7 + k * 5) % 9 and not (i > 150 and k < 3):
                put(img, i, 146 + 21 + k * 12, blend(img.getpixel((i, 146 + 21 + k * 12)), tone(DYE['blue'], 7), 0.16))
    # the stamp: the bell of the house on wine red, its edge cut in teeth, and a round mark across it whose hour is the thirteenth
    for j in range(30):
        for i in range(24):
            edge = i in (0, 23) or j in (0, 29)
            if edge and (i + j) % 2:
                continue
            e = min(i, j, 23 - i, 29 - j)
            put(img, 208 + 6 + i, 3 + j, tone(PAPER, 9.5) if e < 2 else tone(DYE['red'], 5.2 - (j - 15) * 0.05 + (0.8 if e == 2 else 0)))
    rows(img, 208 + 10, 10, '''
.......b........
......bBb.......
.....bbbbb......
...bbBBBBBbb....
..bBWWBBBBBBb...
..bBWBBBBBBBb...
.bBWBBBBBBBBBb..
.bBBBBBBBBBddb..
.bbbbbbbbbbbbb..
..kkkkkkkkkkk...
'''.replace('.......b........', '.......b........'), {'b': (BRASS, 2.5), 'B': (BRASS, 7), 'W': (BRASS, 10), 'd': (BRASS, 4.5), 'k': (IRON, 1.5)})
    for x in range(208 + 11, 208 + 25):
        if x % 3:
            put(img, x, 25, tone(PAPER, 8)); put(img, x, 27, tone(PAPER, 6))
    for a in range(0, 360, 4):
        for r in (11.5, 8.5):
            x, y = 208 + 9 + r * math.cos(math.radians(a)), 24 + r * math.sin(math.radians(a))
            if 208 <= x < 240 and y < 36 and _hash(a, int(r)) > 0.12:
                q = img.getpixel((int(x), int(y))); put(img, int(x), int(y), blend(q, (38, 34, 58, 255), 0.62) if q[3] else (70, 62, 84, 190))
    for k in range(13):
        x, y = 208 + 9 + 10 * math.cos(math.radians(k * 360 / 13 - 90)), 24 + 10 * math.sin(math.radians(k * 360 / 13 - 90))
        if x >= 208 and y < 36:
            q = img.getpixel((int(x), int(y))); put(img, int(x), int(y), blend(q, (38, 34, 58, 255), 0.7) if q[3] else (60, 54, 76, 210))
    return img

# The same cards in the pocket: fourteen pixels by eight are too few to bring a picture down to, so each is drawn anew from what one would remember of it.
MINI = {
1: ('''
nnnnnnnnnnnnnn
nnnnsyysyynnnn
nnnbbbbbbbbnnn
nnnbwblbwbbnnn
lnnbbbbbbbbnnn
pnnbwbwblbbnnn
pnnbbbDDbbbnnn
ggggdDDDDdgggg
''', dict(n='1e1c34', s='6e4a56', y='f0c46c', b='5c3c4c', w='2c2640', l='ffd27a', p='4a4058', D='ffb858', d='7c4a3c', g='2c2438')),
2: ('''
WWVWWVWWVWWVWW
WWlWWrrrrWWlWW
VWLWVrRRrVWLWV
WWWWWrRRrWWWWW
WWVWWrRorWVWWW
ddDddrRRrdDkdd
ddDddrRRrdkkkd
ffffyyyyyffkff
''', dict(W='3c3a68', V='4c4a80', l='ffe6a0', L='c89c50', r='4c1c14', R='9a3c22', o='f0c860', d='5a2618', D='783622', f='7a1c28', y='f0a860', k='141018')),
3: ('''
bbbbbbbbbbbbbb
swsLLLLLLLwsws
swsLLLffLLwsws
swsLLLffLLwsws
swsLLFFFLLwsws
sswLkFFFFLwssw
swwtLFFFFLtsws
ttttTFFFFTtttt
''', dict(b='4a4470', s='f2f4fc', w='c4cae4', L='a4b8f4', f='fafaff', F='8288b8', k='5a5c90', t='6c74a8', T='565c90')),
4: ('''
ggGggGggGggGgg
gpppggggcrbbrc
gpwpgkkggrbBrg
gpppRRRRgrBbrg
ggGRRkkRRggGgg
ggGRkvvkRccgyg
wWwwwwwwwwWyYy
uuUuuuuUuuuuUu
''', dict(g='2c5c5e', G='245054', p='8a5c30', w='c8ece4', c='a88a5c', r='9c2c3c', b='16203c', B='4c7088', k='141a24', R='b83444', v='e8e0d0', y='ffe8a8', Y='f8f0c8', W='8cc8c4', u='164450', U='2c6470')),
5: ('''
oOooOooOooOooO
yyrryyccyyrryy
yppryyccyyrhyh
ybpyyLccLyyhfh
yppyLwyywLyyfy
yyyLwwwwwwLuuu
yyyyLLLLLLyuwu
kkkkkKKKKkkkkk
''', dict(o='5e2c14', O='7a4020', y='d0982c', r='8c2434', c='6a3c18', p='7a4a1c', b='4c7090', h='3c2010', L='ffd868', w='fff6d0', f='f4d0a4', u='4878a4', k='d8c8a0', K='fff0c0')),
6: ('''
nnnGGGgGnnnmmn
nnGgGGGGGnsnmn
nGGGGgGGGGnnnn
nsnDnGtGnBnnsn
nnnDnntnnBnnnn
nnnnLLtnnnnnsn
GnkkLLtGnGnnGn
gGkkgGtgGggGgg
''', dict(n='202a5c', G='347034', g='1c4c28', m='f4ecb8', s='c8d4f8', D='a04a28', B='4060a0', t='5c3c1c', L='e8f0a8', k='28484c')),
7: ('''
vvvvvvvvvvvvvv
vlvvvvvwwwvvlv
vLvkkvwwkwwvLv
rrvkkvwwkkwvrr
rrrkkvvwwwvrrr
rrrRRRkbbbkrfr
rrRRRRkbybkyff
rRRRRRkkbkkkff
''', dict(v='3c2c44', l='ffe8b0', L='c0506c', k='120c14', w='f8f0d8', r='5c241c', R='8c2030', b='7c401c', y='ffc860', f='e4d0c0')),
8: ('''
bhhbwcwbrrbttb
hhhhbwbbrrbtTb
SSSSSSSSSSSSSS
bkbbbLLbbovvob
kbbbLwwLbbvvbb
SSSSSSSSSSSSSS
bmmbbyybRRbggb
bmcbyyyyRRbggb
''', dict(b='2c1810', h='54447c', w='f8f0dc', c='e07038', r='c85838', t='4c8078', T='e8e0c0', S='8c5028', k='6c7088', L='c86a30', o='7c3c1c', v='c07030', m='9c6428', y='f09850', R='7c1c2c', g='5c9088')),
9: ('''
nnNnnnnnnnNnnn
nngnnkkkknncnn
nnfnnkddknnCnn
nKaanndwknCCCn
nKaaandwkncCCC
nKKaannwnnCCCn
rKrrarrwrrCrCr
RRRRRRRRRRRRRR
''', dict(n='1c3058', N='284470', g='d8dce0', f='c8a888', k='101c3c', d='24406c', w='e4f0fc', K='7c2c24', a='4c4058', c='a8d0f8', C='5c94d4', r='7c2434', R='942c3c')),
10: ('''
vVvvvvvvvvvVvv
vvwwwwwwwwWvdd
VvwnnsnmmwWWdD
vvwsnnnmmwvWdD
vvwnkkksnwvvdD
vvwwkkwwwwVvdo
ppsSssSfffffdD
pppsSssFffffdD
''', dict(v='545888', V='7078ac', w='f4f0e4', W='e8d8ec', n='1c2458', s='c8d8f8', S='88a4d8', m='fffade', k='181018', d='4c1c14', D='6c2c1c', o='e8b860', p='f8f0f4', f='6c3c24', F='7c4a2c')),
11: ('''
vvvvvvvvvvvvvv
ppvpppPPpvqqqq
yppyyyyyppbbbb
yyyyrryyyybLbL
yyrrrrrryybbbb
gggggkggggbLbL
ggGkkuugaabbbb
gaakkuuaaaaWWb
''', dict(v='8878ac', p='f0a0b0', P='f8c8c0', y='fce8a0', q='4c3050', b='845468', L='ffe08c', r='b82838', k='44304c', u='3c5094', g='7c9068', G='5c7450', a='d8b898', W='fff0c8')),
}

def small(n):
    img = new(); art, pal = MINI[n]
    for j in range(12):
        for i in range(16):
            put(img, i, 2 + j, tone(PAPER, 10 if (i == 0 or j == 0) else 4.5 if (i == 15 or j == 11) else 9.2))
    for j, row in enumerate(art.strip('\n').split('\n')):
        for i, ch in enumerate(row):
            put(img, 1 + i, 3 + j, tuple(int(pal[ch][q:q + 2], 16) for q in (0, 2, 4)) + (255,))
    for i in range(3, 13):                                                        # what is written on the edge of it
        if i % 4 != 2:
            put(img, i, 12, tone(PAPER, 6.5))
    return img

if __name__ == '__main__':
    pick = [int(a) for a in sys.argv[1:] if a.isdigit()]
    sheet = new(384, 192, (0, 0, 0, 0))
    for n in sorted(CARDS):
        im = CARDS[n](); sheet.paste(im, ((n - 1) % 4 * W, (n - 1) // 4 * H)); save(small(n), f'item/wing_postcard_{n}.png')
    save(sheet, 'gui/wing_postcards.png'); save(stock(), 'gui/wing_postcard.png')
    print(len(CARDS), 'postcards')
