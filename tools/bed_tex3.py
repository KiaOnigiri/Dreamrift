"""«Under the bed»: pictures that are neither blocks nor things — the album one draws in, the hem of the blanket that passes over one's sight, the
window as light comes through it, the street behind it, small glows.
    python3 tools/bed_tex3.py [part of a name ...]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageFilter
from px import rgb, save
from tone import tones, blend, at
from skin import _hash, _smooth
from stuff import CLEAR, nz
from bed_tex import DYES, WOODS, METALS, ramp
from bed_tex2 import T, WAXES, Wax

MADE = {}


def pic(path):
    def deco(f):
        MADE[path] = f
        return f
    return deco


def noise(x, y, seed, cell):
    return _smooth(x, y, seed, cell)


# ------------------------------------------------------------------ small lights
@pic('misc/bed_halo')
def halo():
    """The light about the moon in the window: of the sky, far behind everything, and so the one thing here that has no edge."""
    img = Image.new('RGBA', (32, 32), CLEAR)
    for y in range(32):
        for x in range(32):
            v = max(0.0, 1.0 - math.hypot(x - 15.5, y - 15.5) / 15.5)
            c = int(255 * v * v * (0.55 + 0.45 * v))
            img.putpixel((x, y), (c, c, c, c))
    return img


GLINTS = ("""
.m.
mhm
.m.
""", """
...m...
...h...
..mhm..
mhhhhhm
..mhm..
...h...
...m...
""", """
.....l.....
.....m.....
.....h.....
.....h.....
....hhh....
lmhhhhhhhml
....hhh....
.....h.....
.....h.....
.....m.....
.....l.....
""")


@pic('misc/bed_glint')
def glint():
    """The wink of a thing: it begins, it grows, it is all there. Three in a row, 16 by 16 each, a texel to a pixel of the world. What shines is added to what is behind it, so the darker is the thinner."""
    img = Image.new('RGBA', (48, 16), CLEAR)
    for k, art in enumerate(GLINTS):
        rows = art.strip('\n').split('\n')
        d = 7 - len(rows) // 2
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch != '.':
                    v = {'l': 90, 'm': 170, 'h': 255}[ch]
                    img.putpixel((k * 16 + d + x, d + y), (v, v, v, 255))
    return img


STEPS = ((0.52, 176), (0.29, 118), (0.13, 66), (0.045, 28))


@pic('misc/bed_underlight')
def underlight():
    """Light on the floor round a bed of one block by two, not two blocks out from it: warm by the frame, soon gone, in four steps with an edge of whole pixels to each, uneven as light is that comes past
    feet and slippers. A texel to a pixel of the world: five blocks by six; then to the right of it what leans out of the gap, along the bed and across it."""
    img = Image.new('RGBA', (128, 128), CLEAR)
    for y in range(96):
        for x in range(80):
            wx, wz = (x + 0.5) / 16 - 2.5, (y + 0.5) / 16 - 3.0
            dx, dz = max(0.0, abs(wx) - 0.5), max(0.0, abs(wz) - 1.0)
            d = math.hypot(dx, dz)
            a = math.atan2(wz, wx)
            v = math.exp(-d * 1.75) * (0.86 + 0.14 * math.sin(a * 9 + 1.0) * min(1.0, d * 1.5)) * max(0.0, 1.0 - d / 1.95)
            # four legs keep some of it in
            for lx in (-0.46, 0.46):
                for lz in (-0.95, 0.95):
                    ang = math.atan2(wz - lz * 0.4, wx - lx * 0.4) - math.atan2(lz * 0.6, lx * 0.6)
                    ang = (ang + math.pi) % (2 * math.pi) - math.pi
                    v *= 1.0 - 0.55 * math.exp(-(ang * 9.0) ** 2) * min(1.0, d * 6)
            c = next((c for least, c in STEPS if v > least), 0)
            if c:
                img.putpixel((x, y), (c, c, c, 255))
    for x0, y0, w in ((80, 0, 32), (80, 16, 16)):
        for x in range(w):
            # (sheaves of light three pixels wide or four, no two of them as long)
            k = x * 2 // 7
            long_ = 5 + int(_hash(k, w, 41) * 9)
            for y in range(14):
                up = 13 - y
                c = 0 if up > long_ or x in (0, w - 1) else 92 if up < 3 else 60 if up < long_ - 3 else 28
                if c and k % 2 == 0:
                    img.putpixel((x0 + x, y0 + y), (c, c, c, 255))
    return img


# ------------------------------------------------------------------ the window, as light sees it: red where it goes through, green where the branches are
def twigs(w, h, seed, n=5):
    """A tree before a window: boughs that come from one side, part and part again, thinner each time."""
    img = Image.new('L', (w * 2, h * 2), 0)
    px = img.load()

    def stroke(x, y, a, long_, thick, depth, k):
        steps = int(long_ * 2)
        for i in range(steps):
            t = i / max(1, steps)
            a += (_hash(k * 13 + i // 7, depth, seed) - 0.5) * 0.11
            x += math.cos(a) * 1.0
            y += math.sin(a) * 1.0
            r = thick * (1.0 - 0.55 * t)
            for j in range(-int(r) - 1, int(r) + 2):
                for q in range(-int(r) - 1, int(r) + 2):
                    if math.hypot(j, q) <= r + 0.3:
                        u, v = int(x + q), int(y + j)
                        if 0 <= u < w * 2 and 0 <= v < h * 2:
                            px[u, v] = 255
            if depth < 3 and i > 8 and i % max(9, int(22 - depth * 4)) == 0:
                side = 1 if (_hash(k + i, depth, seed + 3) > 0.5) else -1
                stroke(x, y, a + side * (0.45 + 0.4 * _hash(k * 7 + i, depth, seed + 5)), long_ * (0.55 - depth * 0.04) * (1.0 - t * 0.5), max(0.55, r * 0.62), depth + 1, k * 5 + i + side)
    stroke(w * 2.0, h * 0.7, math.pi + 0.10, w * 0.98, 5.6, 0, 1)
    stroke(w * 2.0, h * 1.35, math.pi + 0.45, w * 0.80, 4.2, 0, 2)
    stroke(w * 2.0, h * 0.25, math.pi - 0.28, w * 0.70, 3.4, 1, 3)
    return img


@pic('misc/bed_window')
def window():
    w, h = 104, 130                                                  # two dots a block: fifty-two blocks by sixty-five
    r = Image.new('L', (w, h), 255)
    px = r.load()
    bar = lambda x0, y0, x1, y1: [px.__setitem__((x, y), 0) for x in range(max(0, x0), min(w, x1)) for y in range(max(0, y0), min(h, y1))]
    bar(50, 0, 54, h)                                                # the upright of the frame
    top = lambda y: int((108 - y) * 2)                               # a height in the room, as a row of the picture
    bar(0, top(80), w, top(78))
    for y in (94, 61):
        bar(0, top(y + 1), w, top(y))
    bar(0, 0, w, 2); bar(0, h - 2, w, h); bar(0, 0, 2, h); bar(w - 2, 0, w, h)
    r = r.filter(ImageFilter.GaussianBlur(1.1))
    g = twigs(w, h, 7).filter(ImageFilter.GaussianBlur(1.6)).resize((w, h), Image.BILINEAR)
    out = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            edge = min(1.0, min(x, y, w - 1 - x, h - 1 - y) / 1.5)
            out.putpixel((x, y), (int(r.getpixel((x, y)) * edge), g.getpixel((x, y)), 0, 255))
    return out


@pic('environment/bed_tree')
def tree():
    """The same tree, as one sees it standing before the window."""
    m = twigs(104, 130, 7).resize((208, 260), Image.NEAREST).resize((104, 130), Image.BILINEAR)
    out = Image.new('RGBA', (104, 130), CLEAR)
    for y in range(130):
        for x in range(104):
            v = m.getpixel((x, y))
            if v > 90:
                out.putpixel((x, y), (16 + (x * 7 + y * 3) % 5, 14 + (x + y) % 4, 26, 255))
    return out


@pic('environment/bed_street')
def street():
    """The other side of the street, against the sky: roofs and chimneys, a few windows where somebody is still up."""
    w, h = 256, 96
    img = Image.new('RGBA', (w, h), CLEAR)
    x = -8
    k = 0
    while x < w:
        wide = 30 + int(_hash(k, 1, 31) * 26)
        tall = 34 + int(_hash(k, 2, 31) * 26)
        kind = int(_hash(k, 3, 31) * 3)
        shade = 0.82 + 0.3 * _hash(k, 4, 31)
        for i in range(wide):
            u = abs(i - wide / 2) / (wide / 2)
            roof = int((1.0 - u) * wide * 0.42) if kind == 0 else (6 if 0.12 < u < 0.95 else 0) if kind == 1 else int(max(0.0, 1.0 - u ** 4) * 9)
            for y in range(h - tall - roof, h):
                if 0 <= x + i < w and 0 <= y < h:
                    c = (int(20 * shade), int(20 * shade), int(38 * shade), 255) if y >= h - tall else (int(15 * shade), int(14 * shade), int(29 * shade), 255)
                    if y < h - tall and (y == h - tall - roof):
                        c = (34, 36, 62, 255)
                    img.putpixel((x + i, y), c)
        # a chimney
        cx = x + int(wide * (0.22 + 0.5 * _hash(k, 5, 31)))
        for i in range(4):
            for y in range(h - tall - int(wide * 0.30) - 8, h - tall):
                if 0 <= cx + i < w and 0 <= y < h:
                    img.putpixel((cx + i, y), (17, 16, 32, 255))
        # windows
        for j in range(3):
            for i in range(max(1, wide // 11)):
                wx, wy = x + 4 + i * 11, h - tall + 6 + j * 15
                q = _hash(k * 17 + i, j, 37)
                for a in range(5):
                    for b in range(8):
                        if 0 <= wx + a < w and wy + b < h and wx + a < x + wide - 2:
                            lit = q > 0.80
                            cross = a == 2 or b == 3
                            img.putpixel((wx + a, wy + b), (rgb('f6c878') if not cross else rgb('9a6a3c')) if lit else ((28, 30, 54, 255) if not cross else (18, 18, 36, 255)))
        x += wide + (0 if _hash(k, 6, 31) > 0.35 else 5)
        k += 1
    return img


# ------------------------------------------------------------------ the hem
@pic('gui/bed_hem')
def hem():
    """The edge of a blanket that hangs down over a bed, seen from underneath against the light: folds, a stitched hem, light coming through where the cloth is thin."""
    w, h = 256, 64
    img = Image.new('RGBA', (w, h), CLEAR)
    cloth = tones('05040a', '0d0a18', '191430', '2a2350', '40386e', '6a5c94', n=11)
    warm = tones('2a1c18', '5a3a26', '9a6a3a', 'd8a458', 'f6d488', n=7)
    for x in range(w):
        t = x / w * 2 * math.pi
        fold = 0.5 + 0.28 * math.sin(t * 5) + 0.14 * math.sin(t * 11 + 1.3) + 0.08 * math.sin(t * 17 + 0.4)
        low = 47 + int(round(5.0 * math.sin(t * 5 + 0.8) + 2.6 * math.sin(t * 8 + 2.0)))
        for y in range(h):
            if y > low:
                continue
            up = 1.0 - y / low
            v = (0.10 + 0.62 * (1.0 - up) ** 2.0) * (0.45 + 0.75 * fold)
            v += (nz(x, y, 301, 3, 3, w, 64) - 0.5) * 0.05
            c = at(cloth, max(0.0, min(1.0, v)))
            if low - 8 <= y <= low - 7:
                # the seam: big stitches
                c = at(cloth, min(1.0, v + (0.26 if x % 6 < 4 else -0.10)))
            if y >= low - 1:
                # light catches the very edge
                c = at(warm, 0.25 + 0.65 * fold)
            elif y >= low - 3:
                c = blend(c, at(warm, 0.5 * fold + 0.1), 0.45)
            a = 255
            img.putpixel((x, y), (c[0], c[1], c[2], a))
        # tassels: one in every ten dots or so
        if x % 9 in (3, 4):
            for y in range(low + 1, min(h, low + 6 + (x // 9) % 3)):
                img.putpixel((x, y), at(warm, 0.55 - (y - low) * 0.06 + (0.15 if x % 9 == 3 else 0.0)))
    return img


@pic('misc/bed_tape_strip')
def tape_strip():
    """A strip of tape, eight by three: torn at both ends, and what is under it is seen through it."""
    img = Image.new('RGBA', (8, 3), CLEAR)
    for y in range(3):
        for x in range(8):
            if (x, y) not in ((0, 1), (7, 0), (7, 2)):
                img.putpixel((x, y), (*((250, 242, 200) if y == 0 else (240, 230, 186)), 150))
    return img


@pic('entity/underbed/plane')
def plane():
    """A page out of an exercise book, folded: ruled in blue, a red line for a margin, sums that came out wrong."""
    img = Image.new('RGBA', (64, 64), CLEAR)
    p = tones('b8b0b4', 'd8d2cc', 'ece6da', 'f8f3e8', 'fffdf6', n=9)
    b = ramp(DYES['light_blue'], 9)
    for y in range(64):
        for x in range(64):
            v = 0.72 + (nz(x, y, 311, 12, 12, 64, 64) - 0.5) * 0.18
            c = at(p, v if x < 32 else v - 0.24)
            if y % 5 == 3:
                c = blend(c, b[5], 0.6)
            img.putpixel((x, y), c)
    for y in range(64):
        img.putpixel((3, y), blend(img.getpixel((3, y)), rgb('d85a4c'), 0.7)); img.putpixel((36, y), blend(img.getpixel((36, y)), rgb('d85a4c'), 0.5))
    ink = rgb('3a4c86')
    for k, (x, y) in enumerate(((7, 36), (8, 46), (10, 56), (14, 51), (16, 61), (6, 26), (40, 44), (41, 54), (44, 60))):
        for i, (dx, dy) in enumerate(((0, 0), (0, 1), (1, 1), (1, 2), (3, 0), (3, 1), (4, 0), (6, 1), (7, 1), (9, 0), (9, 1), (10, 2))):
            if _hash(k, i, 313) > 0.25 and x + dx < 64 and y + dy < 64:
                img.putpixel((x + dx, y + dy), ink)
    # the folds
    for y in range(64):
        x = int(y * 0.5)
        if 0 <= x < 32:
            img.putpixel((x, y), at(p, 0.35))
    return img


# ------------------------------------------------------------------ the album, open
@pic('gui/bed_album')
def album():
    W, H = 240, 176
    img = Image.new('RGBA', (256, 256), CLEAR)
    c = ramp(DYES['blue'], 13)
    paper = tones('b8a684', 'd8ccb0', 'eee5d0', 'f8f2e2', 'fffcf2', n=9)
    def inside(x, y, x0, y0, x1, y1, r):
        a, b = max(x0 + r - x, x - (x1 - 1 - r), 0), max(y0 + r - y, y - (y1 - 1 - r), 0)
        return x0 <= x < x1 and y0 <= y < y1 and a * a + b * b <= r * r + 0.8
    # the cover it lies on: blue card, its edge worn
    for y in range(H):
        for x in range(W):
            if inside(x, y, 0, 6, W, H, 5):
                rim = not inside(x, y, 1, 7, W - 1, H - 1, 5)
                light = not inside(x, y, 2, 8, W + 9, H + 9, 5)
                v = 0.46 + (nz(x, y, 321, 6, 6, 256, 256) - 0.5) * 0.10 + (0.03 if (x + y) % 2 else 0.0)
                img.putpixel((x, y), at(c, 0.05 if rim else v + 0.22 if light else v))
    # the leaves: some lie under the uppermost and show at its foot
    for k in range(3, -1, -1):
        for y in range(18 - 0, 18 + 140):
            for x in range(52, 52 + 140):
                if inside(x, y, 52, 18, 192, 158, 2):
                    X, Y = x + k, y + k
                    v = 0.80 + (nz(x, y, 323, 14, 14, 256, 256) - 0.5) * 0.10
                    edge = not inside(x, y, 53, 19, 191, 157, 2)
                    img.putpixel((X, Y), at(paper, 0.22 if edge and k else 0.42 if edge else v if k == 0 else v - 0.10))
    # the wire that holds them
    s = ramp(METALS['steel'], 9)
    for i in range(14):
        x = 57 + i * 10
        for y in range(9, 24):
            on = y < 21
            if on:
                img.putpixel((x, y), s[7 if y < 12 else 5]); img.putpixel((x + 1, y), s[4 if y < 12 else 2])
        img.putpixel((x, 21), rgb('4a4038')); img.putpixel((x + 1, 21), rgb('4a4038')); img.putpixel((x, 22), rgb('6a5e50')); img.putpixel((x + 1, 22), rgb('6a5e50'))
    # a tray for the waxes on the left, one for what one does with them on the right
    for (x0, x1) in ((8, 44), (200, 232)):
        for y in range(18, 162):
            for x in range(x0, x1):
                if inside(x, y, x0, 18, x1, 162, 3):
                    deep = not inside(x, y, x0 + 1, 19, x1 + 9, 171, 3)
                    high = not inside(x, y, x0 - 9, 9, x1 - 1, 161, 3)
                    v = 0.26 + (nz(x, y, 325, 7, 7, 256, 256) - 0.5) * 0.06
                    img.putpixel((x, y), at(c, 0.10 if deep else 0.62 if high else v))
    # ---- small pictures under it: what the buttons show, twelve by twelve, in a row
    ic = lambda i: (4 + i * 18, 184)
    ink = tones('2a2440', '4a4068', 'c8c0e0', 'f6f0ff', n=5)
    def dot(i, pts, col=None):
        ox, oy = ic(i)
        for (x, y) in pts:
            img.putpixel((ox + x, oy + y), col or rgb('f4ecd8'))
            if img.getpixel((ox + x, oy + y + 1))[3] == 0:
                img.putpixel((ox + x, oy + y + 1), rgb('2a3358'))
    disc = lambda r: [(x, y) for x in range(12) for y in range(12) if math.hypot(x - 5.5, y - 5.5) <= r]
    dot(0, disc(1.2)); dot(1, disc(2.6)); dot(2, disc(4.3))
    # a bucket tipped over; an arrow that goes back; a leaf crossed out; two arrows; scissors
    dot(3, [(5, 1), (4, 2), (6, 2), (3, 3), (7, 3), (2, 4), (8, 4), (1, 5), (9, 5), (2, 6), (8, 6), (3, 7), (7, 7), (4, 8), (6, 8), (5, 9)] + [(x, 5) for x in range(2, 9)] + [(x, 6) for x in range(3, 8)] + [(x, 7) for x in range(4, 7)] + [(5, 8)])
    dot(3, [(10, 7), (10, 8), (10, 9), (11, 8), (11, 9)], rgb('8ad0f0'))
    dot(4, [(4, 1), (3, 2), (4, 2), (2, 3), (3, 3), (4, 3), (5, 3), (6, 3), (7, 3), (8, 4), (9, 5), (9, 6), (9, 7), (8, 8), (7, 9), (6, 9), (5, 9), (1, 4), (2, 4), (3, 4), (4, 4), (5, 4), (6, 4), (7, 4), (2, 5), (3, 5), (4, 5), (3, 6), (4, 6), (4, 7)])
    dot(5, [(x, y) for x in range(2, 10) for y in range(1, 11) if x in (2, 9) or y in (1, 10)] + [(4, 4), (5, 5), (6, 6), (7, 7), (7, 4), (6, 5), (5, 6), (4, 7)])
    dot(6, [(7, 1), (6, 2), (7, 2), (5, 3), (6, 3), (7, 3), (4, 4), (5, 4), (6, 4), (7, 4), (3, 5), (4, 5), (5, 5), (6, 5), (7, 5), (4, 6), (5, 6), (6, 6), (7, 6), (5, 7), (6, 7), (7, 7), (6, 8), (7, 8), (7, 9)])
    dot(7, [(4, 1), (4, 2), (5, 2), (4, 3), (5, 3), (6, 3), (4, 4), (5, 4), (6, 4), (7, 4), (4, 5), (5, 5), (6, 5), (7, 5), (8, 5), (4, 6), (5, 6), (6, 6), (7, 6), (4, 7), (5, 7), (6, 7), (4, 8), (5, 8), (4, 9)])
    dot(8, [(1, 1), (2, 2), (3, 3), (4, 4), (5, 5), (6, 6), (7, 7), (10, 1), (9, 2), (8, 3), (7, 4), (6, 5), (5, 6), (4, 7), (2, 7), (1, 8), (1, 9), (2, 10), (3, 9), (3, 8), (8, 8), (9, 7), (10, 8), (10, 9), (9, 10), (8, 9)])
    # the button under them, at rest, under the hand, held down: twenty by twenty
    for k, (lo, hi) in enumerate(((0.40, 0.70), (0.55, 0.85), (0.24, 0.30))):
        for y in range(20):
            for x in range(20):
                if inside(x, y, 0, 0, 20, 20, 3):
                    rim = not inside(x, y, 1, 1, 19, 19, 3)
                    up = not inside(x, y, 2, 2, 29, 29, 3)
                    dn = not inside(x, y, -9, -9, 18, 18, 3)
                    img.putpixel((4 + k * 24 + x, 204 + y), at(c, 0.04 if rim else hi if up else lo - 0.14 if dn else lo))
    return img


@pic('gui/bed_waxes')
def waxes():
    """The eight waxes lying in their tray: thirty-two by sixteen each; and under them the same as shadows, for those one has not got."""
    img = Image.new('RGBA', (64, 256), CLEAR)
    for i, c in enumerate(('yellow', 'brown', 'blue', 'green', 'red', 'black', 'pink', 'white')):
        w = WAXES[c]
        r = tones(blend(rgb(w[0]), rgb('0e0a1c'), 0.45), *w, blend(rgb(w[-1]), rgb('fffdf4'), 0.5), n=11)
        lab_ = tones(blend(rgb(w[0]), rgb('0e0a1c'), 0.55), w[0], w[1], w[2], n=11) if c != 'white' else tones('6a6470', '9a94a0', 'bcb6bc', 'dcd8d8', n=11)
        for gone in (0, 1):
            for y in range(12):
                for x in range(32):
                    half = 5.0 if x < 25 else 5.0 - (x - 24) * 0.62
                    d = y - 5.5
                    if abs(d) > half or x < 1:
                        continue
                    v = 0.70 - (d / 5.5) * 0.30 - (d / 5.5) ** 2 * 0.12
                    ramp_ = lab_ if 3 <= x <= 22 else r
                    q = at(ramp_, max(0.05, min(1.0, v)))
                    if x in (4, 21) and abs(d) < 4.8:
                        q = at(lab_, max(0.0, v - 0.34))
                    if 8 <= x <= 17 and abs(d) <= 2.6 and (x - 12.5) ** 2 / 25 + d * d / 7.5 < 1.0:
                        q = at(T('white'), max(0.3, v + 0.12))
                    if abs(d) > half - 1.0 or x == 1:
                        q = at(ramp_, 0.10 if d > 0 else 0.22)
                    if gone:
                        q = (18, 24, 52, 150)
                    img.putpixel((gone * 32 + x, i * 16 + 2 + y), q)
    return img


def main(argv):
    n = 0
    for name, f in MADE.items():
        if argv and not any(a in name for a in argv):
            continue
        save(f(), name + '.png')
        n += 1
    print(n, 'pictures of light, paper and the street')


if __name__ == '__main__':
    main(sys.argv[1:])
