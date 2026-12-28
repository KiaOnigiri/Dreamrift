"""«Under the bed»: what the child's room is made of, sixteen by sixteen. The room is so large that every one of these is seen by the thousand, so each is
quiet: five to seven tones close together, a grain that says what it is, nothing that catches the eye when it is laid side by side.
    python3 tools/bed_tex.py [part of a name ...]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from tone import tones, blend, lab, unlab, step, at
from skin import _hash
from stuff import N, CLEAR, nz, even, ranked, tidy, paint, stone_tones, wool_tones

# the sixteen colours of the toys, and the five of the carpet: dark to light, a little faded, as things are that have been loved
DYES = {
    'white': ('a79a88', 'cbbfac', 'e8decd', 'f7f0e2', 'fffaf0'), 'light_gray': ('807d7c', 'a19d99', 'bfbab4', 'd8d3cc', 'e8e4dd'),
    'gray': ('3a3b45', '50525d', '686a76', '838692', 'a0a3ad'), 'black': ('14121b', '201e29', '2e2c39', '403e4d', '565465'),
    'red': ('6a1a24', '922830', 'b83c3a', 'd25a4c', 'e88470'), 'orange': ('8a4218', 'b86024', 'dc8038', 'ee9f58', 'f8c088'),
    'yellow': ('a07420', 'c99a30', 'e9bd4c', 'f6d474', 'fce8a4'), 'lime': ('4c7a30', '6a9c42', '8cbc58', 'acd27a', 'cce6a4'),
    'green': ('244628', '356438', '4b8248', '6a9e60', '90bc84'), 'cyan': ('1a525a', '2a7074', '408e90', '66aca8', '96cac2'),
    'light_blue': ('54809c', '749eb8', '96bcd2', 'b6d4e2', 'd6e8ee'), 'blue': ('24356a', '344e8c', '4a6aac', '6a8cc6', '94b0da'),
    'purple': ('402e68', '5a4486', '7660a2', '9680bc', 'b8a4d4'), 'magenta': ('6c2a5c', '8e4078', 'ae5c96', 'ca80b2', 'e2a8ce'),
    'pink': ('a05c6c', 'c47e8a', 'e0a0a6', 'eebcbe', 'f8d8d6'), 'brown': ('42291b', '603e28', '7e5638', '9c7250', 'ba9270'),
}
YARN = {'burgundy': ('48121f', '661f30', '862f42', 'a34656', 'be6470'), 'cream': ('ad9468', 'cdb689', 'e6d5ae', 'f5ead0', 'fffaec'),
    'navy': ('121a38', '1c2850', '2a3a68', '3e5082', '58699a'), 'gold': ('8a5c1c', 'b2822c', 'd6a644', 'eac46a', 'f8de9a'), 'teal': ('103c42', '1a565c', '2c7274', '478e8e', '6caaa6')}
WOODS = {'pine': ('a4793f', 'bf9252', 'd3a968', 'e2bd80', 'eecf9a'), 'honey': ('7e4c20', '9a622c', 'b37a3d', 'c79052', 'd8a66c'),
    'walnut': ('38200f', '4c2e18', '603d22', '754e2f', '8a6140'), 'cherry': ('56211a', '6e2f24', '864032', '9c5342', 'b26a56')}
INKS = {'plain': ('d8c8a4', 'e2d4b2', 'eadec0', 'f0e6cc'), 'stripe': ('b6c4b8', 'c2cec2', 'ccd7cb', 'd6dfd4'), 'gold': ('b88430', 'c99642', 'd8a854', 'e4ba6c'),
    'white': ('e2dac8', 'ece5d6', 'f5efe2', 'fcf8ee'), 'blue': ('58789a', '6888a8', '7a98b6', '8ea8c2'), 'rose': ('ac5a58', 'bc6a66', 'ca7c76', 'd89088')}
MADE = {}


def pic(*names):
    def deco(f):
        for n in names or (f.__name__,):
            MADE[n] = (f, names or (f.__name__,))
        return f
    return deco


def many(pattern, keys):
    """One painter, a picture for each key: pattern has a * where the key goes, the painter is given the key."""
    def deco(f):
        for k in keys:
            MADE[pattern.replace('*', k)] = ((lambda k=k: f(k)), (pattern.replace('*', k),))
        return f
    return deco


def field(f, w=N, h=N):
    return [[f(x, y) for x in range(w)] for y in range(h)]


def lay(v, ramp, lo=0.0, hi=1.0):
    """A field of numbers 0..1 laid in even steps of a ramp."""
    n = len(ramp)
    img = Image.new('RGBA', (len(v[0]), len(v)), CLEAR)
    for y, r in enumerate(v):
        for x, q in enumerate(r):
            if q is not None:
                img.putpixel((x, y), ramp[max(0, min(n - 1, int(round((lo + (hi - lo) * max(0.0, min(1.0, q))) * (n - 1)))))])
    return img


def ramp(c, n=9):
    return tones(*c, n=n)


def warm(img, k=1.0):
    """The same thing where the light from the door falls on it: brighter, golden, its shadows lifted."""
    out = img.copy()
    for y in range(out.height):
        for x in range(out.width):
            p = out.getpixel((x, y))
            if p[3]:
                L, a, b = lab(p)
                # what is dark stays the darker, but nothing in the light is black
                up = 0.19 * (1.0 - L) ** 0.8 + 0.05
                # (blue stays blue, only lighter: a full measure of gold would make it grey, and that is another wool)
                gold = 1.0 - 0.85 * min(1.0, max(0.0, -b) * 14.0)
                q = unlab(min(0.95, L + up), a * 0.86 + 0.010 * gold, b * (1.0 - 0.20 * gold + 0.45 * (1.0 - gold)) + 0.048 * gold, p[3])
                out.putpixel((x, y), blend(p, q, k))
    return out


# ------------------------------------------------------------------ the floor: boards that run down the picture
def board(tone, seam, seed):
    r = ramp({0: ('8a5a2a', 'a06c36', 'b27d44', 'c28f55', 'd0a068'), 1: ('80522a', '966434', 'a87440', 'b88550', 'c79662'), 2: ('94642e', 'ac773c', 'be8a4c', 'cd9b5e', 'dbac72')}[tone], 11)
    def f(x, y):
        # long soft strokes along the board, and here and there a finer one
        v = 0.50 + (nz(x, y, seed, 2.2, 16) - 0.5) * 0.34 + (nz(x, y, seed + 5, 1.1, 8) - 0.5) * 0.22 + (nz(x, y, seed + 9, 6, 6) - 0.5) * 0.10
        if seam in ('side', 'both'):
            v = 0.02 + 0.05 * nz(x, y, seed + 2, 1, 5) if x == 0 else v + 0.14 if x == 1 else v
        if seam in ('end', 'both'):
            v = 0.02 if y == 0 else v + 0.10 if y == 1 else v
        return v
    return lay(field(f), r)


for _t in range(3):
    for _s in ('none', 'side', 'end', 'both'):
        MADE[f'bed_boards_{_t}_{_s}'] = ((lambda t=_t, s=_s: board(t, s, 100 + t * 7)), (f'bed_boards_{_t}_{_s}',))
        MADE[f'bed_boards_{_t}_{_s}_lit'] = ((lambda t=_t, s=_s: warm(board(t, s, 100 + t * 7))), (f'bed_boards_{_t}_{_s}_lit',))
    for _v in (1, 2):
        MADE[f'bed_boards_{_t}_none{_v}'] = ((lambda t=_t, v=_v: board(t, 'none', 140 + t * 7 + v * 31)), (f'bed_boards_{_t}_none{_v}',))
        MADE[f'bed_boards_{_t}_none{_v}_lit'] = ((lambda t=_t, v=_v: warm(board(t, 'none', 140 + t * 7 + v * 31))), (f'bed_boards_{_t}_none{_v}_lit',))


# ------------------------------------------------------------------ walls and ceiling
@many('bed_wallpaper_*', INKS)
def wallpaper(k):
    r = ramp(INKS[k], 7)
    # laid paper: fine lines across, hardly to be seen
    return lay(field(lambda x, y: 0.52 + (nz(x, y, 21, 5, 1) - 0.5) * 0.42 + (nz(x, y, 22, 1, 4) - 0.5) * 0.22), r)


@pic('bed_plaster')
def plaster():
    r = ramp(('d6cdbd', 'e0d8c9', 'e9e2d5', 'f1ebdf', 'f8f3e9'), 7)
    return lay(field(lambda x, y: 0.5 + (nz(x, y, 31, 4, 4) - 0.5) * 0.4 + (nz(x, y, 32, 2, 1.5) - 0.5) * 0.3), r)


@pic('bed_plaster_star')
def plaster_star():
    r = ramp(('c4d490', 'd6e2a4', 'e6eeba', 'f2f6d0', 'fbfce4'), 7)
    return lay(field(lambda x, y: 0.62 + (nz(x, y, 33, 5, 5) - 0.5) * 0.3 - (0.2 if x in (0, 15) or y in (0, 15) else 0.0)), r)


def brushed(k, cut=False, seed=41):
    r = ramp(DYES[k], 11)
    def f(x, y):
        v = 0.60 + (nz(x, y, seed, 1.6, 12) - 0.5) * 0.20 + (nz(x, y, seed + 3, 5, 7) - 0.5) * 0.12
        if cut:
            v = 0.24 if x == 7 else 0.34 if x == 8 else v + 0.16 if x == 9 else v - 0.08 if x == 6 else v
        return v
    return lay(field(f), r)


@many('bed_paint_*', DYES)
def painted(k):
    return brushed(k)


@many('bed_paint_cut_*', DYES)
def painted_cut(k):
    return brushed(k, True)


# ------------------------------------------------------------------ wood: long grain, and the end of a beam
@many('bed_wood_*', WOODS)
def wood(k):
    r = ramp(WOODS[k], 11)
    def f(x, y):
        bend = math.sin((x + 3) / 16 * 2 * math.pi) * 1.1
        return 0.50 + (nz(x, y + bend, 51, 16, 2.4) - 0.5) * 0.42 + (nz(x, y + bend, 52, 9, 1.2) - 0.5) * 0.28 + (nz(x, y, 53, 5, 6) - 0.5) * 0.10
    return lay(field(f), r)


@many('bed_wood_*_end', WOODS)
def wood_end(k):
    r = ramp(WOODS[k], 11)
    def f(x, y):
        d = math.hypot(x - 22, (y - 26) * 0.9)
        return 0.42 + 0.20 * math.sin(d * 1.35 + nz(x, y, 55, 5, 5) * 2.2) + (nz(x, y, 56, 3, 3) - 0.5) * 0.18
    return lay(field(f), r)


# ------------------------------------------------------------------ cloth, wool, fur
@many('bed_cloth_*', DYES)
def cloth(k):
    r = ramp(DYES[k], 11)
    def f(x, y):
        over_ = (x // 2 + y // 2) % 2 == 0
        v = 0.60 + (0.05 if over_ else -0.05) + (0.045 if (x if over_ else y) % 2 == 0 else -0.03)
        return v + (nz(x, y, 61, 5, 5) - 0.5) * 0.16
    return lay(field(f), r)


@many('bed_knit_*', DYES)
def knit(k):
    r = ramp(DYES[k], 11)
    def f(x, y):
        # stitches: a small v, four across and four high
        u, w = x % 4, (y + (0 if (x // 4) % 1 == 0 else 2)) % 4
        left = u < 2
        s = (w + (1 - u if left else u - 2)) % 4
        v = (0.74, 0.62, 0.50, 0.30)[s]
        if u in (0, 3) and s == 3:
            v = 0.18
        return v + (nz(x, y, 63, 6, 6) - 0.5) * 0.08
    return lay(field(f), r)


@many('bed_plush_*', DYES)
def plush(k):
    r = ramp(DYES[k], 11)
    v = field(lambda x, y: nz(x + y * 0.6, y, 65, 2.0, 3.2) * 0.62 + nz(x - y * 0.4, y, 66, 1.3, 2.2) * 0.38)
    t = tidy(ranked(even(v, 3, 3), (7, 16, 26, 26, 17, 8)), 0.35, 5)
    return lay([[0.30 + c * 0.095 for c in row] for row in t], r)


@many('bed_rubber_*', DYES)
def rubber(k):
    r = ramp(DYES[k], 11)
    return lay(field(lambda x, y: 0.56 + (nz(x, y, 71, 8, 8) - 0.5) * 0.16 + (nz(x, y, 72, 3, 2) - 0.5) * 0.10), r)


@many('bed_tin_*', DYES)
def tin(k):
    r = ramp(DYES[k], 11)
    def f(x, y):
        v = 0.58 + (nz(x, y, 74, 8, 3) - 0.5) * 0.14
        s = _hash(x // 3, y, 75)
        return v + (0.16 if s > 0.975 else -0.12 if s < 0.012 else 0.0)
    return lay(field(f), r)


# ------------------------------------------------------------------ the carpet
def woven(k):
    r = ramp(YARN[k], 11)
    def f(x, y):
        s = (x + (y // 4 % 2) * 2) % 4
        v = (0.40, 0.56, 0.62, 0.48)[s] + (0.08, 0.02, -0.04, -0.16)[y % 4]
        return v + (nz(x, y, 81, 5, 5) - 0.5) * 0.14
    return lay(field(f), r)


def strand(k, part):
    """Thick yarn that stands up: twisted threads, dark at the root, the ends light and a little open."""
    r = ramp(YARN[k], 13)
    def f(x, y):
        tw = math.sin((x * 1.0 + y * 0.62) / 16 * 2 * math.pi * 3.0)
        base = {'low': 0.18 + (15 - y) / 15 * 0.16, 'mid': 0.35 + (15 - y) / 15 * 0.12, 'top': 0.48 + (15 - y) / 15 * 0.26}[part]
        v = base + tw * 0.13 + (nz(x, y, 83, 1.5, 4) - 0.5) * 0.20
        return v
    return lay(field(f), r)


def tuft(k):
    r = ramp(YARN[k], 13)
    def f(x, y):
        a, b = (x % 8) - 3.5, (y % 8) - 3.5
        d = math.hypot(a, b)
        return 0.86 - d * 0.075 + math.sin(math.atan2(b, a) * 3 + d) * 0.07 + (nz(x, y, 85, 2, 2) - 0.5) * 0.16
    return lay(field(f), r)


for _k in YARN:
    for _lit in ('', '_lit'):
        _go = (lambda i: i) if not _lit else warm
        MADE[f'bed_carpet_{_k}{_lit}'] = ((lambda k=_k, g=_go: g(woven(k))), (f'bed_carpet_{_k}{_lit}',))
        MADE[f'bed_pile_{_k}_tuft{_lit}'] = ((lambda k=_k, g=_go: g(tuft(k))), (f'bed_pile_{_k}_tuft{_lit}',))
        for _p in ('low', 'mid', 'top'):
            MADE[f'bed_pile_{_k}_{_p}{_lit}'] = ((lambda k=_k, p=_p, g=_go: g(strand(k, p))), (f'bed_pile_{_k}_{_p}{_lit}',))


@pic('bed_fringe')
def fringe():
    # one tassel lying on the floor, its knot to the left
    r = ramp(YARN['cream'], 9)
    img = Image.new('RGBA', (N, N), CLEAR)
    for x in range(N):
        half = 2 if x < 2 else 3 if x < 4 else 2 if x == 4 else 3 + (x > 8)
        for y in range(8 - half, 8 + half):
            if x > 11 and _hash(y, 0, 87) * 5 + 11 < x:
                continue
            v = 0.62 + (0.16 if (y + x // 5) % 2 == 0 else -0.10) - (0.22 if x == 4 else 0.0) - (0.12 if y == 7 + half else 0.0)
            img.putpixel((x, y), r[max(0, min(8, int(round(v * 8))))])
    return img


# ------------------------------------------------------------------ books, paper, card
@many('bed_cover_*', DYES)
def cover(k):
    r = ramp(DYES[k], 11)
    return lay(field(lambda x, y: 0.44 + ((x + y) % 2) * 0.07 + (nz(x, y, 91, 4, 4) - 0.5) * 0.18), r)


@many('bed_cover_*_gilt', DYES)
def cover_gilt(k):
    img = cover(k)
    g = tones('8a5a18', 'b88a30', 'e0b850', 'f6dc88', n=5)
    for x in range(N):
        img.putpixel((x, 5), g[2 + (x * 7 % 5 == 0)])
        img.putpixel((x, 6), g[1])
        img.putpixel((x, 10), g[2 + (x * 5 % 7 == 0)])
        if x % 8 in (3, 4):
            for y in (7, 8, 9):
                if abs(y - 8) + abs(x % 8 - 3.5) < 1.6:
                    img.putpixel((x, y), g[3])
    return img


@pic('bed_pages')
def pages():
    r = ramp(('b8a684', 'd2c3a2', 'e6dabd', 'f3ead4', 'fcf7ea'), 9)
    return lay(field(lambda x, y: (0.66, 0.42, 0.70, 0.52)[y % 4] + (nz(x, y, 93, 7, 1) - 0.5) * 0.26), r)


SHEET = tones('cfc4ac', 'e2d9c4', 'efe8d8', 'f8f3e8', 'fffdf6', n=7)


@pic('bed_sheet_white')
def sheet_white():
    return lay(field(lambda x, y: 0.72 + (nz(x, y, 95, 6, 6) - 0.5) * 0.2), SHEET)


@pic('bed_sheet_fold')
def sheet_fold():
    img = sheet_white()
    for y in range(N):
        for x, d in ((6, 5), (7, 3), (8, 1), (9, 4)):
            img.putpixel((x, y), SHEET[d])
    return img


@pic('bed_sheet_red')
def sheet_red():
    r = ramp(DYES['red'], 9)
    return lay(field(lambda x, y: (0.5 + ((x + y) % 2) * 0.06) if 4 <= y <= 11 else None), r)


@pic(*['bed_sheet_house%d' % i for i in range(9)])
def sheet_house():
    """What was drawn in the sketchbook: a house, a sun and somebody small beside it, in wax, on nine leaves that lie together."""
    big = Image.new('RGBA', (48, 48), CLEAR)
    base = sheet_white()
    for j in range(3):
        for i in range(3):
            big.paste(base, (i * 16, j * 16))
    def ink(c, pts, w=1):
        r = tones(*DYES[c], n=5)
        for x, y in pts:
            for a in range(w):
                for b in range(w):
                    if 0 <= x + a < 48 and 0 <= y + b < 48 and _hash(x + a, y + b, 97) > 0.12:
                        big.putpixel((x + a, y + b), r[1 + int(_hash(x + a, y + b, 98) * 2.6)])
    line = lambda x0, y0, x1, y1: [(round(x0 + (x1 - x0) * t / 40), round(y0 + (y1 - y0) * t / 40)) for t in range(41)]
    ink('lime', line(1, 42, 46, 41) + line(2, 43, 45, 43) + line(1, 44, 40, 45), 2)
    ink('brown', line(12, 41, 12, 24) + line(12, 41, 30, 41) + line(30, 41, 30, 24) + line(12, 24, 30, 24), 2)
    ink('red', line(9, 24, 21, 11) + line(21, 11, 33, 24) + line(12, 22, 30, 22) + line(15, 18, 27, 19), 2)
    ink('blue', line(19, 40, 19, 32) + line(24, 40, 24, 32) + line(19, 32, 24, 32), 1)
    ink('yellow', [(38 + round(math.cos(a / 8 * 6.283) * 3), 9 + round(math.sin(a / 8 * 6.283) * 3)) for a in range(8)] + [(38, 9), (37, 9), (38, 10)], 2)
    ink('yellow', line(38, 2, 38, 4) + line(45, 9, 47, 9) + line(30, 9, 32, 9) + line(43, 14, 45, 16) + line(32, 14, 34, 13), 1)
    ink('purple', line(38, 40, 38, 33) + line(35, 35, 41, 34) + line(38, 40, 36, 43) + line(38, 40, 41, 43) + [(37, 30), (38, 29), (39, 30), (38, 31), (37, 31), (39, 31)], 1)
    return [big.crop((i % 3 * 16, i // 3 * 16, i % 3 * 16 + 16, i // 3 * 16 + 16)) for i in range(9)]


@pic('bed_card')
def card():
    r = ramp(('8a663c', 'a07a4a', 'b48e5c', 'c5a171', 'd4b388'), 9)
    return lay(field(lambda x, y: 0.55 + (0.07 if y % 4 < 2 else -0.04) + (nz(x, y, 99, 6, 2) - 0.5) * 0.22), r)


@pic('bed_crumple')
def crumple():
    r = SHEET
    v = field(lambda x, y: nz(x, y, 101, 5, 5))
    def f(x, y):
        gx = v[y][(x + 1) % 16] - v[y][x - 1]
        gy = v[(y + 1) % 16][x] - v[y - 1][x]
        return 0.55 + (gx + gy) * 1.4 + (0.2 if abs(gx - gy) > 0.35 else 0.0)
    return lay(field(f), r)


@pic('bed_wicker')
def wicker():
    r = ramp(('6e4826', '8a5e34', 'a67846', 'c0935c', 'd6ae78'), 9)
    def f(x, y):
        c, j = x // 4, y // 4
        up = (c + j) % 2 == 0
        a, b = x % 4, y % 4
        if up:
            return (0.40, 0.72, 0.62, 0.28)[a] - (0.12 if b in (0, 3) else 0.0)
        return (0.68, 0.58, 0.46, 0.22)[b] - (0.10 if a in (0, 3) else 0.0)
    return lay(field(f), r)


# ------------------------------------------------------------------ metal, glass, light
METALS = {'brass': ('6a4a16', '97702a', 'bf9540', 'dcb85e', 'f2da92'), 'steel': ('4a4e5c', '6c7180', '9095a4', 'b2b7c4', 'd6dae4'), 'copper': ('6e3018', '96492a', 'bb6640', 'd8875c', 'eeb08a')}


@many('bed_metal_*', METALS)
def metal(k):
    r = ramp(METALS[k], 11)
    return lay(field(lambda x, y: 0.54 + (nz(x, y, 103, 10, 1) - 0.5) * 0.30 + (nz(x, y, 104, 6, 6) - 0.5) * 0.18), r)


@pic('bed_pane')
def pane():
    img = Image.new('RGBA', (N, N), (196, 222, 236, 26))
    for i in range(N):
        for d, a in ((0, 60), (1, 38), (5, 30)):
            x = (i + 9 + d) % 32
            if x < 16 and 3 <= i <= 12:
                img.putpixel((x, 15 - i), (240, 250, 255, a))
    return img


def shine(c, seed=105):
    r = tones(*c, n=9)
    return lay(field(lambda x, y: 0.72 + (nz(x, y, seed, 6, 6) - 0.5) * 0.3), r)


@pic('bed_glow_corridor')
def glow_corridor():
    return shine(('eab25e', 'f6cc80', 'fde2a4', 'fff2cc'))


@pic('bed_glow_bulb')
def glow_bulb():
    return shine(('f2c878', 'fbe0a0', 'fff2cc', 'fffdf0'))


@pic('bed_glow_moon')
def glow_moon():
    return shine(('e2b464', 'f2cf88', 'fbe6b2', 'fff8dc'), 106)


@pic('bed_glow_window')
def glow_window():
    return shine(('d8923e', 'eab05a', 'f6cc80', 'fee6aa'), 107)


@pic('bed_shade')
def shade():
    r = ramp(('b0a084', 'ccbea2', 'e2d7c0', 'f1e9d8', 'fbf6ea'), 9)
    return lay(field(lambda x, y: 0.62 + (-0.16 if y % 8 == 0 else 0.06 if y % 8 == 1 else 0.0) + (nz(x, y, 109, 2, 7) - 0.5) * 0.2), r)


@pic('bed_shade_lit')
def shade_lit():
    r = tones('eac078', 'f6d898', 'feecc0', 'fffaea', n=9)
    return lay(field(lambda x, y: 0.66 + (-0.2 if y % 8 == 0 else 0.0) + (nz(x, y, 109, 2, 7) - 0.5) * 0.2), r)


@pic('bed_dark')
def dark():
    r = tones('0a070f', '0e0b15', '13101c', '191524', n=5)
    return lay(field(lambda x, y: 0.4 + (nz(x, y, 111, 5, 5) - 0.5) * 0.7), r)


@pic('bed_dust')
def dust():
    r = tones('6e6872', '837d86', '9a949a', 'b1abae', 'c8c3c4', n=9)
    v = field(lambda x, y: nz(x + y * 0.5, y, 113, 3, 2) * 0.6 + nz(x - y * 0.7, y, 114, 1.4, 1.6) * 0.4)
    t = ranked(even(v, 3, 3), (6, 14, 26, 28, 17, 9))
    img = lay([[0.18 + c * 0.13 for c in row] for row in t], r)
    # threads of fluff
    for (x, y, dx, dy, n) in ((2, 4, 1, 0, 5), (9, 11, 1, 1, 4), (11, 3, 0, 1, 4), (4, 12, 1, -1, 3)):
        for i in range(n):
            img.putpixel(((x + dx * i) % 16, (y + dy * i) % 16), r[8 if i % 2 else 7])
    return img


# ------------------------------------------------------------------ pencils and wax
def sticks(k, part):
    r = ramp(DYES[k], 11)
    w = ramp(WOODS['pine'], 9)
    g = ramp(METALS['brass'], 9)
    lead = ramp(DYES[k], 9)
    def body(x, y):
        # six sides: three seen, the light on the upper one. It lies along x
        return (0.62, 0.70, 0.80, 0.86, 0.78, 0.60, 0.58, 0.56, 0.54, 0.52, 0.50, 0.38, 0.34, 0.32, 0.30, 0.26)[y] + (nz(x, y, 121, 9, 2) - 0.5) * 0.06
    img = lay(field(body), r)
    if part == 'end':
        for y in range(16):
            for x in range(16):
                v = body(x, y)
                if x < 5:
                    img.putpixel((x, y), ramp(DYES['pink'], 9)[max(0, min(8, int(v * 9)))])
                elif x < 9:
                    img.putpixel((x, y), g[max(0, min(8, int(v * 9) - (1 if x % 2 else 0)))])
    if part == 'cone':
        for y in range(16):
            edge = 3 + (2 if y in (4, 5, 10, 11) else 0) - (1 if y in (0, 7, 8, 15) else 0)
            for x in range(edge, 16):
                img.putpixel((x, y), w[max(0, min(8, int(body(x, y) * 8.5) + (1 if x == edge else 0)))])
    if part == 'tip':
        for y in range(16):
            for x in range(16):
                img.putpixel((x, y), (w if x < 7 else lead)[max(0, min(8, int(body(x, y) * 8.0)))])
    return img


for _k in DYES:
    for _p in ('body', 'end', 'cone', 'tip'):
        MADE[f'bed_pencil_{_k}_{_p}'] = ((lambda k=_k, p=_p: sticks(k, p)), (f'bed_pencil_{_k}_{_p}',))


@pic('bed_pencil_cut')
def pencil_cut():
    w = ramp(WOODS['pine'], 9)
    return lay(field(lambda x, y: 0.55 + math.sin(math.hypot(x - 7.5, y - 7.5) * 1.6) * 0.12 if math.hypot(x - 7.5, y - 7.5) > 2.6 else 0.0), w)


def waxen(k, part):
    r = ramp(DYES[k], 11)
    lab_ = ramp(DYES[k], 11)
    def body(x, y):
        a = (y - 5.0) / 10.5
        return 0.78 - a * a * 0.42 - (0.10 if y > 10 else 0.0) + (nz(x, y, 125, 5, 3) - 0.5) * 0.08
    img = lay(field(body), r)
    if part == 'body':
        # the paper about it: a paler band with a dark wave at each edge
        for y in range(16):
            for x in range(16):
                img.putpixel((x, y), at(lab_, min(1.0, body(x, y) * 0.72 + 0.10)) if (x not in (1, 14)) else at(lab_, 0.12 + body(x, y) * 0.2))
                if 4 <= y <= 9 and 4 <= x <= 11 and (x + y) % 3:
                    img.putpixel((x, y), at(ramp(DYES['white'], 9), body(x, y)))
    return img


WAX = ('yellow', 'brown', 'blue', 'green', 'red', 'black', 'pink', 'white')
for _k in WAX:
    for _p in ('body', 'end', 'tip'):
        MADE[f'bed_wax_{_k}_{_p}'] = ((lambda k=_k, p=_p: waxen(k, p)), (f'bed_wax_{_k}_{_p}',))


# ------------------------------------------------------------------ toy blocks of wood: pictures two blocks across, cut in four
PICS = {
    0: ('red', ['................................'] * 0, 'sun'), 1: ('blue', [], 'moon'), 2: ('green', [], 'boat'), 3: ('orange', [], 'star'), 4: ('purple', [], 'cat'), 5: ('yellow', [], 'house'),
    6: ('cyan', [], 'fish'), 7: ('pink', [], 'key')}


def big_picture(n):
    c, _, what = PICS[n]
    w = ramp(WOODS['pine'], 9)
    r = ramp(DYES[c], 9)
    img = Image.new('RGBA', (32, 32), CLEAR)
    for y in range(32):
        for x in range(32):
            e = min(x, y, 31 - x, 31 - y)
            v = 0.62 + (nz(x, y, 131 + n, 20, 2.4, 32, 32) - 0.5) * 0.36
            if e < 4:
                v2 = 0.62 + (nz(x, y, 141, 9, 9, 32, 32) - 0.5) * 0.14 + (0.12 if (y < 4 and x > y and x < 31 - y) or (x < 4 and y > x and y < 31 - x) else -0.12)
                p = r[max(0, min(8, int(v2 * 8.5)))]
                if e == 0:
                    p = r[2 if (x == 31 or y == 31) else 6]
            else:
                p = w[max(0, min(8, int(v * 8.5) - (2 if e == 4 and (x == 4 or y == 4) else 0)))]
            img.putpixel((x, y), p)
    ink = ramp(DYES[c], 9)
    X = lambda x, y: x - 15.5
    def inside(x, y):
        a, b = x - 15.5, y - 15.5
        q = math.hypot(a, b)
        if what == 'sun':
            return q < 4.6 or (6.0 < q < 9.0 and abs(math.remainder(math.atan2(b, a), math.pi / 4)) * q < 1.1)
        if what == 'moon':
            return q < 8.2 and math.hypot(a - 4.2, b + 1.0) > 6.8
        if what == 'star':
            t = abs(math.remainder(math.atan2(b, a) + math.pi / 2, math.pi * 2 / 5))
            return q < 9.4 * (1.0 - t * 0.92)
        if what == 'boat':
            return (4 <= b <= 7 and abs(a) < 9.5 - (b - 4) * 1.2) or (-9 <= b < 3 and 0.5 < a < 0.5 + (b + 9.5) * 0.62) or (-7 <= b < 3 and -(b + 7.5) * 0.55 < a < -0.6)
        if what == 'cat':
            return (abs(a) < 7 and -4 <= b <= 7 and not (abs(a) > 5 and (b > 5))) or (b < -3 and b > -9 and 7 - (abs(b) - 3) * 0.8 > abs(a) > 1.6 + (abs(b) - 3) * 0.85)
        if what == 'house':
            return (abs(a) < 6.5 and 0 <= b <= 8 and not (abs(a) < 1.6 and b > 2)) or (-9 <= b < 0 and abs(a) < (b + 9.5) * 1.05)
        if what == 'fish':
            return (a / 7.2) ** 2 + (b / 4.8) ** 2 < 1.0 and a < 6.8 and not math.hypot(a + 4, b + 1.4) < 1.0 or (a > 5 and a < 10 and abs(b) < (a - 4) * 1.05)
        return (q < 0) or (math.hypot(a + 5, b) < 4.4 and math.hypot(a + 5, b) > 1.8) or (-1 < a < 10 and abs(b) < 1.2) or (5 < a < 6.6 and 0 < b < 4.2) or (8.2 < a < 9.9 and 0 < b < 4.8)
    for y in range(5, 27):
        for x in range(5, 27):
            if inside(x, y):
                v = 0.42 + (0.18 if not inside(x, y - 1) else 0.0) - (0.16 if not inside(x, y + 1) else 0.0)
                img.putpixel((x, y), ink[max(0, min(8, int(v * 8.5)))])
    if what == 'cat':
        for x, y in ((12, 15), (12, 16), (19, 15), (19, 16)):
            img.putpixel((x, y), w[7])
        for x in (15, 16):
            img.putpixel((x, 19), w[6])
    return img


for _n in PICS:
    MADE_NAMES = tuple(f'bed_cube_{_n}_{q}' for q in range(4))
    def _quarters(n=_n):
        big = big_picture(n)
        return [big.crop((q % 2 * 16, q // 2 * 16, q % 2 * 16 + 16, q // 2 * 16 + 16)) for q in range(4)]
    for _q in MADE_NAMES:
        MADE[_q] = (_quarters, MADE_NAMES)


# ------------------------------------------------------------------ things to hold on to
@pic('bed_loops')
def loops():
    # stitches that have come loose: loops of wool a hand fits into
    r = ramp(DYES['white'], 9)
    img = Image.new('RGBA', (N, N), CLEAR)
    for j in range(2):
        for i in range(2):
            ox, oy = 1 + i * 8 + (j * 3), 1 + j * 8
            for k in range(26):
                a = k / 26 * math.pi * 2
                x, y = ox + 3 + round(math.cos(a) * 2.6), oy + 3 + round(math.sin(a) * 2.8)
                img.putpixel((x % 16, y % 16), r[6 if math.sin(a) < 0.2 else 4])
    return img


@pic('bed_ribbon')
def ribbon():
    r = ramp(DYES['red'], 11)
    def f(x, y):
        if x < 3 or x > 12:
            return None
        return (0.34 if x in (3, 12) else 0.72 if x == 4 else 0.56) + (0.06 if (x + y) % 2 else -0.03) + math.sin(y / 16 * 2 * math.pi) * 0.08
    return lay(field(f), r)


@pic('bed_tape')
def tape():
    r = ramp(DYES['yellow'], 11)
    ink = ramp(DYES['black'], 5)
    def f(x, y):
        return None if x < 2 or x > 13 else (0.42 if x in (2, 13) else 0.66) + (nz(x, y, 151, 3, 6) - 0.5) * 0.10
    img = lay(field(f), r)
    for y in range(0, 16, 2):
        for x in range(3, 6 if y % 8 else 9):
            img.putpixel((x, y), ink[1 if y % 8 == 0 else 2])
    for (x, y) in ((10, 3), (11, 3), (11, 4), (11, 5), (11, 6), (10, 11), (11, 11), (12, 11), (12, 12), (11, 13), (10, 14), (11, 14), (12, 14)):
        img.putpixel((x, y), ramp(DYES['red'], 5)[1])
    return img


@pic('bed_tape_wound')
def tape_wound():
    # the same tape where it goes round something and no edge of it is to be seen: no holes beside it
    img, r = tape(), ramp(DYES['yellow'], 11)
    for y in range(16):
        for x, k in ((0, 3), (1, 4), (14, 4), (15, 2)):
            img.putpixel((x, y), r[k + (y // 2 + x) % 2])
    return img


@pic('bed_tape_roll')
def tape_roll():
    r = ramp(DYES['yellow'], 11)
    return lay(field(lambda x, y: 0.52 + 0.24 * math.sin(math.hypot(x - 7.5, y - 7.5) * 1.9 + math.atan2(y - 7.5, x - 7.5))), r)


@many('bed_yarn_*', ('white', 'yellow', 'red'))
def yarn(k):
    r = ramp(DYES[k], 9)
    return lay(field(lambda x, y: 0.56 + 0.22 * math.sin((x + y) / 16 * 2 * math.pi * 4) + (nz(x, y, 155, 4, 4) - 0.5) * 0.1), r)


@pic('bed_domino')
def domino():
    r = DYES['black']
    img = Image.new('RGBA', (N, N), rgb(r[2]))
    for i in range(N):
        img.putpixel((i, 15), rgb(r[1])); img.putpixel((i, 0), rgb(r[3]))
    return img


@pic(*['bed_domino_%d' % i for i in range(7)])
def domino_pips():
    """Its face is the eight pixels in the middle of the picture, as wide as the stone itself: an edge that catches the light, one that does not, and between them room for three spots."""
    out = []
    spots = {0: [], 1: [(1, 1)], 2: [(0, 0), (2, 2)], 3: [(0, 0), (1, 1), (2, 2)], 4: [(0, 0), (2, 0), (0, 2), (2, 2)], 5: [(0, 0), (2, 0), (1, 1), (0, 2), (2, 2)], 6: [(0, 0), (2, 0), (0, 1), (2, 1), (0, 2), (2, 2)]}
    r, w = DYES['black'], DYES['white']
    for n in range(7):
        img = domino()
        for y in range(1, 16):
            img.putpixel((4, y), rgb(r[3])); img.putpixel((11, y), rgb(r[1]))
        for half in range(2):
            for (i, j) in spots[(n + half * 3) % 7]:
                for k in range(2):
                    img.putpixel((5 + i * 2 + k, 1 + half * 8 + j * 2), rgb(w[3]))
        for x in range(5, 11):
            img.putpixel((x, 7), rgb(w[0]))
        out.append(img)
    return out


def main(argv):
    done = set()
    names = [n for n in MADE if not argv or any(a in n for a in argv)]
    for n in names:
        f, group = MADE[n]
        if group in done:
            continue
        done.add(group)
        r = f()
        for k, img in zip(group, r if len(group) > 1 else [r]):
            save(img, 'block/' + k + '.png')
    print(len(names), 'pictures of the room')


if __name__ == '__main__':
    main(sys.argv[1:])
