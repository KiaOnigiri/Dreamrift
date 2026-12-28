"""Every picture of the deep: python3 tools/deep_tex.py [names]. Run from paint.py after the passes of the mod itself. The solid things are in deep_props.py;
here are the ground, what grows on it, the platings and the glass, the skin of the water, the things in one's pockets."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save
from tone import M, Part as P, draw, blend, at, step, tones, lab, ball, rod, sheet, level, facets, fade, glow, both, puff
from skin import _hash
from stuff import N, CLEAR, nz, even, ranked, tidy, paint, stone_tones, bricks_tones, planks_tones, slab, shadow, stamp
import deep_props

MADE = {}


def block(*names, kind='block'):
    def deco(f):
        for n in names or (f.__name__,):
            MADE[n] = (f, names or (f.__name__,), kind)
        return f
    return deco


def blank(w=N, h=N):
    return Image.new('RGBA', (w, h), CLEAR)


def put(img, ramp, pts):
    for x, y, t in pts:
        img.putpixel((x % img.width, y % img.height), ramp[max(0, min(len(ramp) - 1, t))])
    return img


# what the deep is made of
SILT = tones('1c2838', '263447', '324357', '40536a', '4f637a', '61768b', n=7)
PALE = tones('8b95aa', '9fa9bb', 'b2bbca', 'c5ccd7', 'd6dbe3', 'e6e9ee', n=7)
SOD = tones('0c3440', '124a55', '1a636a', '26807f', '3a9c92', '5cb8a4', '8dd4b8', n=8)
WEED = tones('0a3a44', '10535a', '18716f', '269183', '4cb294', '8dd8ae', 'd2f7cf', n=9)
KELP = tones('0c2f33', '12464a', '1c605c', '2c7c6a', '4a9a76', '7dba86', n=8)
STONE = tones('83735f', '9c8a74', 'b4a28a', 'c9b8a0', 'dbccb5', 'eadec9', 'f7efdf', n=8)
BRASS = tones('5a3c14', '7a551f', '9c722d', 'b98d3e', 'd0a854', 'e4c273', 'f5dc9c', n=8)
COPPER = tones('542012', '743320', '964a2e', 'b46440', 'cc8056', 'e29f74', 'f4c19a', n=8)
VERD = tones('2c5a52', '3f7a6c', '5a9a84', '7fb89e', n=5)
MOTHER = tones('a7a4c2', 'bcb9d2', 'cfcce0', 'dfddeb', 'ecebf4', 'f7f6fb', n=7)
STEEL = tones('171f2c', '232e3f', '324054', '45556b', '5d6e84', '7b8c9f', 'a3b1be', n=8)
AMBER = tones('a8601c', 'd08a2c', 'edb048', 'fbd071', 'ffe8a4', 'fff8dc', n=7)
SEA = tones('0f4a5a', '176a78', '2a8f98', '4cb4b4', '86d6cc', 'c8f4e6', 'f4fffa', n=9)


# ------------------------------------------------------------------ the ground
def ripples(seed, ramp, shares, chips=0, bend=0.9):
    """Silt as the water leaves it: low ripples that run across, wander, fork and die away."""
    v = [[0.0] * N for _ in range(N)]
    for y in range(N):
        for x in range(N):
            w = nz(x, y, seed, 8, 8) * 2.2 + nz(x, y, seed + 3, 4, 5) * bend
            v[y][x] = 0.5 + 0.34 * math.sin((y / 16.0 * 3 + w * 0.42) * 2 * math.pi) * (0.55 + 0.6 * nz(x, y, seed + 5, 5, 4)) + (nz(x, y, seed + 7, 2, 2) - 0.5) * 0.42
    t = tidy(ranked(v, shares), 0.15, seed)
    img = paint(t, ramp)
    for k in range(chips):
        x, y = int(_hash(k, 1, seed + 40) * N), int(_hash(k, 2, seed + 40) * N)
        put(img, ramp, [(x, y, 6), (x + 1, y, 5), (x, y + 1, 1), (x + 1, y + 1, 2)])
    return img


@block()
def silt():
    return ripples(3, SILT, (6, 16, 30, 28, 14, 6))


@block()
def pale_silt():
    img = ripples(19, PALE, (5, 14, 28, 31, 16, 6))
    # crumbs of shell and bone in it
    b = MOTHER
    return put(img, b, [(3, 4, 6), (4, 4, 5), (3, 5, 1), (11, 9, 6), (12, 9, 4), (12, 10, 1), (7, 13, 6), (14, 2, 6), (14, 3, 1)])


@block()
def sod_top():
    v = even([[nz(x, y, 7, 3, 3) * 0.6 + nz(x, y, 12, 2, 2) * 0.4 + _hash(x, y, 9) * 0.10 for x in range(N)] for y in range(N)], 3, 3)
    img = paint([[c + 1 for c in r] for r in tidy(ranked(v, (8, 24, 34, 24, 10)), 0.2, 7)], SOD)
    # here and there a blade catches the light, its foot in shade
    for x, y in ((2, 3), (9, 1), (13, 6), (5, 9), (10, 12), (1, 14)):
        put(img, SOD, [(x, y, 6), (x + 1, y - 1, 5), (x, y + 1, 1)])
    return img


@block()
def sod_side():
    img = silt()
    top = sod_top()
    for x in range(N):
        n = 3 + int(_hash(x // 2, 1, 23) * 2.6) + (1 if _hash(x, 2, 23) > 0.72 else 0)
        for y in range(n):
            c = top.getpixel((x, (y + 5) % N))
            if y == n - 1:
                c = SOD[1]
            elif y == 0:
                c = SOD[5 if _hash(x, 3, 23) > 0.4 else 4]
            img.putpixel((x, y), c)
        shadow(img, x, n, 1, 1, 0.35, (8, 14, 26, 255))
    return img


@block()
def shellstone():
    img = paint(stone_tones(41, cx=5.0, cy=2.4, shares=(4, 12, 28, 32, 17, 7), chips=4), STONE)
    s = STONE
    # what it is pressed together of: a coil, a fan, a sliver
    put(img, s, [(3, 3, 6), (4, 3, 6), (5, 4, 5), (5, 5, 3), (4, 6, 2), (3, 6, 1), (2, 5, 2), (2, 4, 5), (3, 4, 2), (4, 4, 3), (4, 5, 6), (3, 5, 4)])
    put(img, s, [(11, 9, 2), (10, 10, 6), (11, 10, 5), (12, 10, 6), (9, 11, 6), (10, 11, 3), (11, 11, 6), (12, 11, 3), (13, 11, 6), (9, 12, 1), (10, 12, 2), (11, 12, 1), (12, 12, 2), (13, 12, 1)])
    return put(img, s, [(12, 2, 6), (13, 2, 6), (14, 3, 5), (13, 3, 1), (14, 4, 1), (4, 13, 6), (5, 13, 6), (6, 13, 5), (5, 14, 1), (6, 14, 1)])


@block()
def shellstone_bricks():
    img = paint([[min(7, c + 1) if c else 0 for c in r] for r in bricks_tones(17, bw=8, bh=8, top=5, rough=0.12)], STONE)
    # each cut across a shell somewhere
    return put(img, STONE, [(3, 3, 7), (4, 3, 3), (4, 4, 7), (3, 4, 3), (5, 4, 3), (10, 4, 3), (11, 3, 7), (12, 4, 3), (6, 11, 7), (7, 11, 3), (7, 12, 7), (13, 12, 7), (14, 12, 3), (13, 13, 3)])


@block()
def pearl_tile():
    """Four tiles of mother of pearl, each with its own turn of the light in it: rose, green, blue."""
    img = blank()
    warm, cool, sea = tones('d8b8c8', 'efd6dc', 'fcecec', n=5), tones('b8c4e2', 'd2dcf0', 'eaf0fa', n=5), tones('b2d6d0', 'd0ebe2', 'ecfaf4', n=5)
    for y in range(N):
        for x in range(N):
            i, j, lx, ly = x // 8, y // 8, x % 8, y % 8
            if lx == 7 or ly == 7:
                c = MOTHER[0]
            else:
                turn = (i + j) % 2
                d = (lx + ly) if turn else (lx + 6 - ly)
                k = nz(x, y, 5 + i + 2 * j, 4, 4) * 4 + d * 0.9
                band = int(k) % 6
                v = 0.62 + (0.16 if ly == 0 or lx == 0 else 0.0) - (0.18 if ly == 6 or lx == 6 else 0.0) + (nz(x, y, 31, 3, 2) - 0.5) * 0.3
                c = at(MOTHER, v)
                if band in (1, 2):
                    c = blend(c, step((warm, cool, sea)[(i * 2 + j + band) % 3], v), 0.62)
            img.putpixel((x, y), c)
    return img


# ------------------------------------------------------------------ platings, glass
def plating(ramp, seed, stain=None):
    """One plate of a hull: its edge rolled, light above and to the left, a row of rivets along each side, the face brushed; long stains where it has wept."""
    img = blank()
    for y in range(N):
        for x in range(N):
            v = 4.3 - y * 0.075 + (nz(x, y, seed, 8, 1) - 0.5) * 1.5 + (nz(x, y, seed + 5, 5, 4) - 0.5) * 1.1
            if y == 0:
                v = 5.8 + (0.7 if _hash(x // 3, y, seed) > 0.6 else 0.0)
            elif y == 15:
                v = 0.8
            elif x == 0:
                v = 5.3 if y < 12 else 4.4
            elif x == 15:
                v = 1.3
            elif y == 14 or x == 14:
                v -= 0.9
            img.putpixel((x, y), ramp[max(0, min(7, int(v + 0.5)))])
    for x, y in ((2, 2), (7, 2), (12, 2), (2, 7), (12, 7), (2, 12), (7, 12), (12, 12)):
        put(img, ramp, [(x, y, 7), (x + 1, y, 5), (x, y + 1, 4), (x + 1, y + 1, 1)])
    if stain:
        for x0, y0, n in ((3, 4, 5), (8, 4, 3), (13, 9, 4), (7, 14, 1), (12, 4, 2)):
            for i in range(n):
                c = img.getpixel((x0, (y0 + i) % N))
                img.putpixel((x0, (y0 + i) % N), blend(c, stain[3 if i == 0 else 2], 0.62 - i * 0.09))
    return img


@block()
def brass_plating():
    return plating(BRASS, 5)


@block()
def copper_plating():
    return plating(COPPER, 21, VERD)


def ring_light(x, y, cx, cy):
    a = math.atan2(y - cy, x - cx)
    return -math.cos(a - math.pi / 4)                                        # 1 to the upper left


@block()
def porthole():
    """A plate with a round window in it: a heavy ring held by eight bolts, thick glass."""
    img = plating(BRASS, 9)
    for y in range(N):
        for x in range(N):
            r = math.hypot(x - 7.5, y - 7.5)
            if r < 4.9:
                k = nz(x, y, 3, 5, 5)
                g = SEA[5 if x + y in (10, 11) and r < 4 else 7 if x + y == 9 and r < 3.6 else 2]
                img.putpixel((x, y), (g[0], g[1], g[2], 214 if r > 4.1 else 176 if x + y in (9, 10, 11) and r < 4 else 96))
            elif r < 6.7:
                v = 4.2 + ring_light(x, y, 7.5, 7.5) * 2.4 * (1 if r > 5.8 else -0.7)
                img.putpixel((x, y), BRASS[max(0, min(7, int(v + 0.5)))])
            elif r < 7.5:
                img.putpixel((x, y), blend(img.getpixel((x, y)), (30, 18, 8, 255), 0.45))
    for a in range(8):
        x, y = int(round(7.5 + math.cos(a * math.pi / 4 + 0.39) * 5.8)), int(round(7.5 + math.sin(a * math.pi / 4 + 0.39) * 5.8))
        put(img, BRASS, [(x, y, 7)])
        if y < 15:
            img.putpixel((x, y + 1), BRASS[1])
    return img


@block()
def window():
    """A window behind which a lamp burns: four panes, the light strongest low in the middle, frost of salt in the corners."""
    img = blank()
    wood = tones('2a1a12', '46301f', '644730', '85634a', n=5)
    for y in range(N):
        for x in range(N):
            if x in (0, 15) or y in (0, 15):
                img.putpixel((x, y), wood[3 if y == 0 or x == 0 else 1])
            elif x in (7, 8) or y == 7:
                img.putpixel((x, y), wood[3 if x == 7 or y == 7 and x not in (7, 8) else 1])
            else:
                d = math.hypot((x - 7.5) / 8.5, (y - 10.5) / 9.0)
                v = 0.86 - d * 0.52 + (nz(x, y, 14, 4, 3) - 0.5) * 0.16
                if y == 8 or x in (1, 9) and y != 8:
                    v -= 0.10
                c = step(AMBER, v)
                corner = min(math.hypot(x - cx, y - cy) for cx in (1, 6, 9, 14) for cy in (1, 6, 8, 14))
                if corner < 0.5 and _hash(x, y, 4) > 0.35:
                    c = blend(c, (226, 240, 238, 255), 0.4)
                img.putpixel((x, y), (c[0], c[1], c[2], 226))
    return img


@block()
def glass():
    """The glass of a dome: nothing but a hint of green, a long streak of light, and its edge."""
    img = blank()
    for y in range(N):
        for x in range(N):
            e = min(x, y, 15 - x, 15 - y)
            d = (x + y * 1.0)
            if e == 0:
                # a bead of light along two of its edges and a darker one along the others: without them a dome of it could not be seen under the water
                img.putpixel((x, y), (206, 244, 236, 168) if x == 0 or y == 0 else (120, 186, 188, 128))
            elif d in (9, 10) or d == 13 and x > 3:
                img.putpixel((x, y), (236, 254, 248, 104))
            elif d in (24, 25) and 9 < x < 15:
                img.putpixel((x, y), (220, 248, 240, 62))
            else:
                img.putpixel((x, y), (150, 214, 210, 30))
    return img


def frames(n, f):
    out = blank(N, N * n)
    for k in range(n):
        out.paste(f(k / n), (0, N * k))
    return out


@block()
def film():
    """The skin between air and water, moving: bands of light that cross it slowly, with the colours a bubble has."""
    hue = [(118, 214, 206), (150, 196, 240), (208, 178, 236), (240, 206, 214), (190, 236, 206)]

    def one(t):
        img = blank()
        for y in range(N):
            for x in range(N):
                a = math.sin((x / 16.0 + math.sin(y / 16.0 * 2 * math.pi + t * 2 * math.pi) * 0.16 + t) * 2 * math.pi)
                b = math.sin((y / 16.0 * 1 + math.sin(x / 16.0 * 2 * math.pi - t * 2 * math.pi) * 0.13 - t) * 2 * math.pi)
                v = (a * b + 1) / 2
                k = ((x + y) / 32.0 + v * 0.5 + t) % 1.0 * len(hue)
                i = int(k); f = k - i
                c = [hue[i % 5][j] * (1 - f) + hue[(i + 1) % 5][j] * f for j in range(3)]
                q = 34 + int(v * v * 92)
                q = q // 14 * 14                                             # steps, not a smear
                if v > 0.90:
                    c = [min(255, z + 40) for z in c]
                img.putpixel((x, y), (int(c[0]), int(c[1]), int(c[2]), q))
        return img
    return frames(16, one)


@block()
def surface():
    # only for the splinters of it: the skin of the ocean is drawn by the client as one sheet
    img = ripples(5, SEA[1:8], (6, 16, 30, 28, 14, 6))
    return img


# ------------------------------------------------------------------ what grows
def blades(seed, spec, ramp, lamp=0):
    """A tuft of blades: (foot x, height, lean, width at the foot); each lit along its left edge, dark at the foot. lamp: how bright its tips are."""
    img = blank()
    for i, (fx, tall, lean, wide) in enumerate(spec):
        for k in range(tall):
            f = k / max(1, tall - 1)
            x = fx + lean * f * f
            w = max(1, int(round(wide * (1 - f * 0.75))))
            y = 15 - k
            v = 1.4 + f * 3.6 - (0.9 if i < 2 else 0.0)
            for j in range(w):
                xx = int(round(x)) + j
                if 0 <= xx < N and 0 <= y < N:
                    t = v + (0.9 if j == 0 else -0.8 if j == w - 1 and w > 1 else 0.0)
                    if lamp and f > 0.72:
                        t += lamp * (f - 0.72) * 10.0
                    img.putpixel((xx, y), ramp[max(0, min(len(ramp) - 1, int(t + 0.5)))])
        if lamp > 1:
            tx, ty = int(round(fx + lean)), 16 - tall - 1
            side = 1 if lean >= 0 else -1
            for dx, dy, c in ((0, 0, 7), (side, 0, 7), (0, 1, 8), (side, 1, 8), (side, 2, 6)):
                if 0 <= tx + dx < N and 0 <= ty + dy < N:
                    img.putpixel((tx + dx, ty + dy), ramp[c])
    return img


@block()
def grass_0():
    return blades(1, [(4, 3, -1, 1), (11, 3, 1, 1), (7, 4, 0, 1), (9, 3, 1, 1)], WEED)


@block()
def grass_1():
    return blades(2, [(3, 6, -2, 2), (12, 6, 2, 2), (6, 8, -1, 2), (9, 8, 2, 2), (7, 5, 0, 1)], WEED)


@block()
def grass_2():
    return blades(3, [(3, 9, -2, 2), (12, 9, 2, 2), (5, 11, -2, 2), (10, 12, 2, 2), (7, 10, 0, 2), (8, 7, 1, 1)], WEED, 0.5)


@block()
def grass_3():
    return blades(4, [(3, 10, -2, 2), (12, 11, 2, 2), (5, 13, -2, 2), (10, 13, 3, 2), (7, 14, 0, 2), (8, 9, 2, 1)], WEED, 1.6)


@block()
def ribbon():
    """Long weed that sways: a stem, and broad leaves that leave it now to one side and now to the other; it runs on from block to block, and moves."""
    leaf = ['.....6.', '....65.', '...6544', '..65432', '.654321', '654321.', '54321..', '321....']

    def one(t):
        img = blank()
        sway = lambda y: 7.5 + math.sin((y / 16.0 + t) * 2 * math.pi) * 1.1
        for k, (y0, side) in enumerate(((1, 1), (9, -1))):
            lift_ = int(round(math.sin((t + k * 0.5) * 2 * math.pi) * 0.8))
            for j, row in enumerate(leaf):
                for i, ch in enumerate(row):
                    if ch == '.':
                        continue
                    # drawn as one that leaves to the left; from the stem it goes out and up
                    y = (y0 + j - (lift_ if i < 3 else 0)) % N
                    x = int(round(sway(y0 + 6))) + (i - 7 if side < 0 else 7 - i)
                    if 0 <= x < N:
                        img.putpixel((x, y), KELP[max(0, min(7, int(ch) + (1 if side < 0 and i < 4 else 0) - (1 if side > 0 and j > 5 else 0)))])
        for y in range(N):
            x = int(round(sway(y)))
            img.putpixel((x, y), KELP[4 if y % 4 else 5]); img.putpixel((x + 1, y), KELP[1])
        return img
    return frames(16, one)


# ------------------------------------------------------------------ a door that keeps the water out
def hatch_half(top):
    img = blank()
    b, d = BRASS, STEEL
    for y in range(N):
        yy = y if top else y + 16
        for x in range(N):
            e = min(x, 15 - x, yy, 31 - yy)
            if e == 0:
                v = 5.6 if x == 0 or yy == 0 else 1.4
            elif e == 1:
                v = 4.2 if x == 1 or yy == 1 else 2.6
            elif e == 2:
                v = 1.2 if x == 2 or yy == 2 else 4.8
            else:
                v = 3.7 - yy * 0.035 + (nz(x, yy, 6, 7, 2, 16, 32) - 0.5) * 1.3
            img.putpixel((x, y), b[max(0, min(7, int(v + 0.5)))])
        if yy % 5 == 3:
            for x in (1, 14):
                img.putpixel((x, y), b[7 if x == 1 else 5])
    if top:
        # a small round window
        for y in range(N):
            for x in range(N):
                r = math.hypot(x - 7.5, y - 7.5)
                if r < 2.7:
                    g = SEA[6 if x + y in (13, 14) else 2]
                    img.putpixel((x, y), (g[0], g[1], g[2], 190 if x + y in (13, 14) else 120))
                elif r < 4.3:
                    img.putpixel((x, y), b[max(0, min(7, int(4.0 + ring_light(x, y, 7.5, 7.5) * 2.6 * (1 if r > 3.6 else -0.7) + 0.5)))])
                elif r < 5.0:
                    img.putpixel((x, y), blend(img.getpixel((x, y)), (30, 18, 8, 255), 0.4))
    else:
        # the wheel that draws the bolts
        cx, cy = 7.5, 4.5
        for y in range(N):
            for x in range(N):
                r = math.hypot(x - cx, y - cy)
                if 3.3 < r < 4.7:
                    img.putpixel((x, y), d[max(0, min(7, int(4.4 + ring_light(x, y, cx, cy) * 2.2 + 0.5)))])
                elif r <= 3.3 and (abs(x - cx) < 0.6 or abs(y - cy) < 0.6):
                    img.putpixel((x, y), d[5 if x < cx and y < cy + 1 else 3])
                elif r <= 3.3:
                    img.putpixel((x, y), b[1])
                elif 4.7 <= r < 5.5 and y > cy:
                    img.putpixel((x, y), blend(img.getpixel((x, y)), (24, 14, 8, 255), 0.4))
        put(img, d, [(7, 4, 7), (8, 4, 5), (7, 5, 4), (8, 5, 2)])
    return img


@block()
def hatch_top():
    return hatch_half(True)


@block()
def hatch_bottom():
    return hatch_half(False)


# ------------------------------------------------------------------ what one carries
def item(f):
    return block(kind='item')(f)


def spots(img, ramp, pts):
    for x, y, t in pts:
        img.putpixel((x, y), t if isinstance(t, tuple) else ramp[t])
    return img


BR, CO, VE = tones('3a2208', '654012', '92691e', 'bb8f2e', 'd8b250', 'eed384', 'fdf2c4'), tones('3a140a', '66291a', '95452a', 'bf6840', 'e09262', 'f6c196', 'fff0dc'), tones('123c3e', '24605a', '3f8a78', '66b096', '9ad4b4', 'd2f2d8')
CLOTH = tones('3a2c22', '574536', '77624d', '978067', 'b69f82', 'd3bfa2', 'ece0c8')
LEAD = tones('10141e', '1f2632', '323c4b', '4a5767', '677687', '8b9aa8', 'b6c2cb')
CRIMSON = tones('36070f', '640f1c', '962430', 'c4443e', 'e67156', 'f8a884', 'ffdcc0')
DEEPBLUE = tones('0a1030', '172052', '28377c', '4056a6', '6480c8', '98b4e4', 'd6e6fa')
SEAGLASS = tones('0c4450', '176c78', '2f979c', '5cc0ba', '9ce2d4', 'd4f8ea', 'fafffc')
IVORY = tones('6e5e52', '988672', 'bfae96', 'dccfb8', 'f0e6d2', 'fbf5e8', 'ffffff')
STARRY = tones('22305c', '3a5088', '5c7cb4', '88a8d6', 'b6d0ee', 'def0fc', 'ffffff')
GILT = {'g': BR[6]}


@item
def pearl():
    img = draw({'p': P(tones('5a5688', '8682b0', 'b0acd0', 'd2cee6', 'ebe6f4', 'faf6fc', 'ffffff'), ball(bounce=0.22), lo=2, hi=8, line=(1, 2, 3))}, '''
................
................
................
.....######.....
....#pppppp#....
...#pppppppp#...
..#pppppppppp#..
..#pppppppppp#..
..#pppppppppp#..
..#pppppppppp#..
..#pppppppppp#..
...#pppppppp#...
....#pppppp#....
.....######.....
................
................''')
    # rose runs along its shadow, green lies where the ground lights it
    for (x, y, c, k) in ((9, 11, 'f0a8c0', .5), (10, 10, 'f0a8c0', .55), (11, 9, 'f0b0c4', .5), (11, 8, 'f0b8cc', .4), (8, 12, 'f0a8c0', .35), (5, 11, '9ce0d0', .45), (6, 12, '9ce0d0', .5), (4, 10, 'a8e4d8', .35), (7, 12, 'c0dcd8', .4)):
        img.putpixel((x, y), blend(img.getpixel((x, y)), tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (255,), k))
    return spots(img, IVORY, [(5, 6, 6), (6, 5, 6), (5, 7, 6), (6, 6, 6)])


@item
def brass():
    return draw({'t': P(BR, sheet(0.30), lo=5, hi=8, line=(1, 2, 4)), 'f': P(BR, sheet(0.25), lo=3, hi=5, line=(0, 1, 2)), 'e': P(BR, sheet(0.2), lo=2, hi=4, line=(0, 0, 1))}, '''
................
................
................
..........###...
........##ttt#..
......##ttttt##.
....##tttttttf#.
..##tttttttff#..
.#tttttttffff#..
.#ettttffff##...
.#eeetffff#.....
.#eeeefff#......
..##eef##.......
....###.........
................
................''', '''
................
................
................
................
................
.........8......
.......7..7.....
.....7..7.......
...8..7.........
................
................
................
................
................
................
................''')


@item
def scrap():
    # a cog with teeth gone, and a bent length of pipe over it
    img = draw({'c': P(BR, sheet(0.30), lo=3, hi=6, line=(0, 1, 3)), 'h': P(BR, sheet(0.1), lo=1, hi=2, line=(0, 1, 1)), 'p': P(CO, rod(-45), lo=2, hi=8, line=(0, 1, 2)), 'm': P(CO, sheet(0.1), lo=0, hi=1, line=(0, 0, 1))}, '''
................
............##..
...##.##...#pp#.
..#cc#cc#.#ppm#.
.##cccccc#ppm#..
.#cccccc#ppp#...
.#ccc##ccpp##...
..#c#hh#ccc#c#..
.#cc#hh#cccccc#.
.#cccccccccc##..
..#ccccccccc#...
.#cccccccccc#...
.#cc#ccc#ccc#...
..##.#cc#.##....
......##........
................''')
    return spots(img, BR, [(3, 4, 7), (6, 4, 7), (2, 8, 7), (3, 11, 5)])


def _open_umbrella(ramp, hook, dots=None):
    a, b = P(ramp, ball(7.5, 9.5, 9.0, 8.5), lo=3, hi=8, line=(0, 1, 2)), P(ramp, ball(7.5, 9.5, 9.0, 8.5), lo=1, hi=6, line=(0, 1, 2))
    img = draw({'a': a, 'b': b, 'w': P(hook, rod(90), lo=2, hi=6, line=(0, 1, 2))}, '''
.......##.......
.....##ab##.....
...##aaabbb##...
..#baaaaabbba#..
.#bbaaaaabbbaa#.
.#bbaaaaabbbaa#.
#bbaaaaaabbbbaa#
#bbaaaaaabbbbaa#
#b##aa##bb##ba#.
.#..##.#w.##.#..
.......#w#......
.......#w#......
.......#w#......
...##..#w#......
...#w##ww#......
....#www#.......''')
    if dots:
        for x, y in dots:
            img.putpixel((x, y), IVORY[5 if x < 8 else 4])
    return img


@item
def umbrella():
    return _open_umbrella(CRIMSON, 'wood')


@item
def her_umbrella():
    return _open_umbrella(DEEPBLUE, BR, [(6, 3), (9, 3), (4, 5), (7, 5), (11, 5), (2, 7), (5, 7), (9, 7), (13, 7)])


@item
def letter():
    # an envelope that has been under water, its corners soft, sealed with a red wafer
    img = draw({'p': P('paper', sheet(0.28), lo=4, hi=7, line=(1, 2, 3)), 'f': P('paper', sheet(0.2), lo=5, hi=8, line=(2, 2, 3)), 's': P(CRIMSON, ball(), lo=3, hi=7, line=(1, 1, 2))}, '''
................
................
................
..############..
.#ffffffffffff#.
.##ffffffffff##.
.#p##ffffff##p#.
.#ppp##ss##ppp#.
.#pppp#ss#pppp#.
.#ppp#p##p#ppp#.
.#pp#pppppp#pp#.
.#p#pppppppp#p#.
.##pppppppppp##.
..############..
................
................''')
    return spots(img, tones('5a6a7a', '8a9aa4', 'b4c0c0', n=3), [(3, 12, 1), (4, 12, 2), (12, 5, 2), (13, 11, 1)])


@item
def toy():
    # a tin fish with a key in its side
    tin = tones('0c343e', '185862', '2c8486', '54b2a6', '92dcc4', 'd4f8e2', 'ffffff')
    img = draw({'b': P(tin, ball(6.5, 7.0, 7.5, 5.5), lo=2, hi=7, line=(0, 1, 2)), 't': P(CRIMSON, sheet(0.3), lo=3, hi=7, line=(0, 1, 2)), 'k': P(BR, sheet(0.2, 0.15), lo=4, hi=7, line=(0, 1, 2))}, '''
................
.......###......
......#ttt#.....
.....##tt##...##
...##bbbbbb#.#t#
..#bbbbbbbbb#tt#
.#bbbbbbbbbbbtt#
#bbbbbbbbbbbbt#.
#bbbbbbbbbbbbt#.
.#bbbbkkbbbbbtt#
..#bbb#k#bbb#tt#
...###kkkk##.#t#
.....#k##k#...##
.....#kkkk#.....
......####......
................''')
    spots(img, tin, [(6, 6, 7), (8, 6, 7), (7, 7, 2), (9, 7, 6), (8, 8, 2), (10, 6, 3), (10, 8, 3), (6, 8, 5), (7, 5, 7)])
    return spots(img, IVORY, [(3, 6, 6), (4, 6, (14, 20, 34, 255)), (3, 7, 4)])


@item
def tag():
    img = draw({'b': P(BR, sheet(0.32, 0.14), lo=3, hi=7, line=(0, 1, 3)), 's': P('paper', rod(-45), lo=3, hi=6, line=(1, 2, 3))}, '''
................
...........ss...
..........s..s..
.........#s..s..
.......##b#ss...
......#bbb.b#...
.....#bbbbbbb#..
....#bbbbbbbb#..
...#bbbbbbbbb#..
..#bbbbbbbbb#...
..#bbbbbbbb#....
...#bbbbbb#.....
....#bbbb#......
.....#bb#.......
......##........
................''')
    # lines ruled for a name, and none on them
    return spots(img, BR, [(7, 8, 2), (8, 9, 2), (9, 10, 2), (5, 9, 2), (6, 10, 2), (7, 11, 2), (9, 6, 7), (8, 6, 7)])


@item
def net():
    cord = tones('4a5a5a', '738686', 'a4b6b0', 'd6e4da', n=6)
    img = draw({'w': P('wood', rod(-45), lo=2, hi=6, line=(0, 1, 2)), 'r': P(BR, sheet(0.4), lo=3, hi=7, line=(0, 1, 2))}, '''
.........rrrr...
.......rr....rr.
......r........r
.....r.........r
.....r.........r
.....r.........r
.....r........r.
.....#r.......r.
....#w#rr...rr..
...#ww#..rrr....
..#ww#..........
.#ww#...........
#ww#............
#w#.............
##..............
................''')
    for y in range(1, 9):
        for x in range(6, 15):
            if img.getpixel((x, y))[3] == 0 and ((x + y) % 3 == 0 or (x - y) % 3 == 0) and math.hypot(x - 10.4, y - 4.6) < 4.6:
                c = cord[4 if x + y < 14 else 2]
                img.putpixel((x, y), (c[0], c[1], c[2], 235))
    return img


@item
def photo():
    # a photograph with a white rim: the sea at night, a moon, somebody small standing before it
    img = draw({'w': P('paper', sheet(0.12), lo=7, hi=8, line=(2, 3, 4)), 's': P(DEEPBLUE, fade(0, 1, 0.3, 1.0), lo=1, hi=4), 'l': P(SEAGLASS, sheet(0.3), lo=1, hi=3)}, '''
................
................
.##############.
.#wwwwwwwwwwww#.
.#wssssssssssw#.
.#wssssssssssw#.
.#wssssssssssw#.
.#wssssssssssw#.
.#wllllllllllw#.
.#wllllllllllw#.
.#wllllllllllw#.
.#wwwwwwwwwwww#.
.#wwwwwwwwwwww#.
.##############.
................
................''')
    return spots(img, IVORY, [(10, 5, 6), (11, 5, 5), (10, 6, 4), (10, 8, 4), (11, 9, 3), (10, 10, 2), (5, 7, (10, 14, 30, 255)), (5, 8, (10, 14, 30, 255)), (5, 6, (20, 26, 48, 255)), (4, 9, (10, 14, 30, 255)), (5, 9, (10, 14, 30, 255))])


@item
def album():
    plum = tones('260c26', '451a40', '683058', '8e4c72', 'b67490', 'dca8b4', 'f8dcd8')
    img = draw({'c': P(plum, sheet(0.30, 0.10), lo=3, hi=6, line=(0, 1, 2)), 'g': P('paper', level(0.6), lo=4, hi=7, line=(1, 2, 3)), 'o': P(BR, sheet(0.3), lo=4, hi=7, line=(1, 2, 3)), 's': P(plum, level(0.3), lo=1, hi=3, line=(0, 1, 2))}, '''
................
..###########...
.#sccccccccoo#..
.#sccccccccco#..
.#scccccccccc#..
.#scc######cc#..
.#sc#oooooo#c#..
.#sc#o....o#c#..
.#sc#o....o#c#..
.#sc#oooooo#c#..
.#scc######cc#..
.#sccccccccco#..
.#sccccccccoo#..
.##ggggggggggg#.
..#############.
................''')
    spots(img, SEAGLASS, [(x, y, 2 if y == 7 else 1) for x in range(6, 10) for y in (7, 8)])
    return spots(img, IVORY, [(8, 7, 5), (6, 8, (12, 18, 34, 255))])


@item
def dome():
    # folded: a half ball of glass on a ring of brass, no larger than a lamp
    img = draw({'g': P(SEAGLASS, ball(7.5, 9.0, 6.5, 7.0), lo=2, hi=7, line=(1, 2, 4), alpha=205), 'b': P(BR, rod(0), lo=2, hi=7, line=(0, 1, 2)), 'k': P(BR, ball(), lo=4, hi=7, line=(1, 2, 3))}, '''
................
.......##.......
......#kk#......
.....######.....
...##gggggg##...
..#gggggggggg#..
..#gggggggggg#..
.#gggggggggggg#.
.#gggggggggggg#.
.#gggggggggggg#.
.##############.
#bbbbbbbbbbbbbb#
#bbbbbbbbbbbbbb#
.##############.
................
................''')
    spots(img, SEAGLASS, [(4, 6, 6), (4, 7, 6), (5, 5, 6), (3, 8, 5), (7, 4, 5), (7, 5, 4), (7, 6, 4), (7, 7, 3), (7, 8, 3), (7, 9, 2), (11, 6, 4), (12, 7, 3), (12, 8, 3)])
    return spots(img, BR, [(3, 12, 1), (7, 12, 1), (11, 12, 1), (3, 11, 6), (7, 11, 6)])


@item
def passage():
    # folded like a bellows: rings of copper with glass between them
    img = draw({'c': P(CO, fade(0.3, 1, 1.0, 0.1), lo=2, hi=7, line=(0, 1, 2)), 'g': P(SEAGLASS, fade(0.3, 1, 1.0, 0.1), lo=2, hi=7, line=(0, 1, 3)), 'o': P(DEEPBLUE, level(0.2), lo=0, hi=2, line=(0, 0, 1))}, '''
................
................
...##.##.##.##..
..#cc#gc#gc#gc#.
.#ccccgcggcggcc#
.#co#cgcggcggcc#
#coo#cgcggcggcc#
#coo#cgcggcggcc#
#coo#cgcggcggcc#
#coo#cgcggcggcc#
.#co#cgcggcggcc#
.#ccccgcggcggcc#
..#cc#gc#gc#gc#.
...##.##.##.##..
................
................''')
    return img


@item
def suit_helmet():
    img = draw({'c': P(CO, ball(7.5, 7.0, 7.0, 7.0), lo=2, hi=8, line=(0, 1, 2)), 'r': P(BR, sheet(0.45), lo=3, hi=7, line=(0, 1, 2)), 'g': P(SEAGLASS, sheet(0.6), lo=1, hi=5), 'k': P(BR, rod(0), lo=2, hi=7, line=(0, 1, 2))}, '''
......####......
.....#cccc#.....
...##cccccc##...
..#cccccccccc#..
.#cccrrrrrrccc#.
.#ccrrggggrrcc#.
#cccrggggggrccc#
#ccrrggggggrrcc#
#cccrggggggrccc#
#cccrggggggrccc#
.#ccrrggggrrcc#.
.#cccrrrrrrccc#.
..#cccccccccc#..
.#kkkkkkkkkkkk#.
#kkkkkkkkkkkkkk#
.##############.''')
    spots(img, SEAGLASS, [(6, 6, 6), (6, 7, 6), (7, 6, 5), (9, 9, 0), (10, 8, 0)])
    return spots(img, BR, [(5, 5, 7), (10, 5, 5), (5, 10, 5), (10, 10, 2), (3, 14, 1), (7, 14, 1), (11, 14, 1), (3, 13, 6), (7, 13, 6), (11, 13, 5)])


@item
def suit_jacket():
    img = draw({'s': P(CLOTH, sheet(0.30), lo=2, hi=6, line=(0, 1, 2)), 'b': P(CLOTH, puff(3.0), lo=3, hi=7, line=(0, 1, 2)), 'k': P(CO, ball(7.5, 3.0, 5.5, 4.5), lo=3, hi=8, line=(0, 1, 2)), 'l': P(LEAD, sheet(0.3, 0.12), lo=3, hi=6, line=(0, 1, 2)), 'g': P(CO, rod(0), lo=3, hi=6, line=(0, 1, 2))}, '''
.....######.....
..###kkkkkk###..
.#ssk#....#kss#.
#ssskkkkkkkksss#
#sssbkkkkkkbsss#
#sssbbbbbbbbsss#
#sssbbllllbbsss#
#sss#bllllb#sss#
#sss#bllllb#sss#
#sss#bbbbbb#sss#
#ggg#bbbbbb#ggg#
.###.#bbbb#.###.
....#bbbbbb#....
....#bbbbbb#....
....########....
................''')
    return spots(img, BR, [(5, 4, 7), (10, 4, 5), (7, 3, 7), (7, 10, 6), (7, 12, 5), (5, 11, 1)] )


@item
def suit_trousers():
    img = draw({'b': P(CLOTH, puff(2.6), lo=2, hi=7, line=(0, 1, 2)), 'l': P(LEAD, sheet(0.2, 0.15), lo=2, hi=6, line=(0, 1, 2)), 'k': P('wood', rod(0), lo=2, hi=6, line=(0, 1, 2)), 'g': P(CO, rod(0), lo=3, hi=6, line=(0, 1, 2))}, '''
...##########...
..#kkkkkkkkkk#..
..#llkllllkll#..
..#llkllllkll#..
..#bbbbbbbbbb#..
..#bbbbbbbbbb#..
..#bbbbbbbbbb#..
..#bbbb##bbbb#..
..#bbb#..#bbb#..
..#bbb#..#bbb#..
..#bbb#..#bbb#..
..#bbb#..#bbb#..
..#bbb#..#bbb#..
..#ggg#..#ggg#..
..#####..#####..
................''')
    return spots(img, CLOTH, [(4, 10, 3), (5, 10, 3), (11, 10, 2), (12, 10, 2), (4, 9, 6), (11, 9, 5)])


@item
def suit_boots():
    img = draw({'b': P('wood', puff(2.4), lo=2, hi=6, line=(0, 1, 2)), 's': P(LEAD, rod(0), lo=2, hi=6, line=(0, 1, 2)), 't': P(CO, ball(), lo=3, hi=8, line=(0, 1, 2), apart=True), 'k': P(BR, rod(0), lo=3, hi=6, line=(0, 1, 2))}, '''
................
................
..####....####..
.#bbbb#..#bbbb#.
.#bbbb#..#bbbb#.
.#kkkk#..#kkkk#.
.#bbbb#..#bbbb#.
.#bbbb#..#bbbb#.
.#kkkk#..#kkkk#.
#bbbbb#..#bbbbb#
#ttbbb#..#bbbtt#
#tttbb#..#bbttt#
#tttbb#..#bbttt#
#sssss#..#sssss#
#sssss#..#sssss#
.#####....#####.''')
    return img


@item
def whale_shell():
    # a horn of shell the colour of night, wound twice; stars in it where the whale had them, a lip of mother of pearl
    img = draw({'s': P(STARRY, ball(8.5, 8.0, 7.5, 7.0), lo=1, hi=6, line=(0, 1, 2)), 'm': P(tones('5a3a5e', '8e5f80', 'c08ea0', 'e8bcbc', 'fbe2d6', 'fffaf2'), sheet(0.4), lo=3, hi=7, line=(1, 2, 4)), 'o': P(DEEPBLUE, level(0.2), lo=0, hi=2, line=(0, 0, 1))}, '''
................
.........#####..
.......##sssss#.
......#sss###ss#
.....#sss#sss#s#
..####sss#s#s#s#
.#mmm#sss#ss##s#
#moom#ssss##sss#
#mooom#ssssssss#
#moooom#sssssss#
#mmoooom#sssss#.
.#mmooomm#ss##..
..#mmmmmmm##....
...#######......
................
................''')
    return spots(img, IVORY, [(9, 3, 6), (7, 6, 6), (12, 8, 6), (14, 7, 4), (9, 9, 5), (11, 11, 5), (13, 3, 4)])


@item
def chain():
    return draw({'i': P(LEAD, sheet(0.45), lo=3, hi=8, line=(0, 1, 2)), 'j': P(LEAD, rod(90), lo=2, hi=6, line=(0, 1, 2))}, '''
.....######.....
....#iiiiii#....
....#i####i#....
....#i#..#i#....
....#i####i#....
....#i#jj#i#....
....#ii##ii#....
.....##jj##.....
......#jj#......
.....##jj##.....
....#ii##ii#....
....#i#jj#i#....
....#i####i#....
....#i#..#i#....
....#iiiiii#....
.....######.....''')


@item
def hatch():
    img = draw({'b': P(BR, sheet(0.34, 0.12), lo=3, hi=7, line=(0, 1, 2)), 'r': P(BR, sheet(0.5), lo=2, hi=7, line=(0, 1, 2)), 'g': P(SEAGLASS, sheet(0.5), lo=1, hi=5), 'w': P(LEAD, sheet(0.4), lo=3, hi=7, line=(0, 1, 2))}, '''
...##########...
..#bbbbbbbbbb#..
..#bbb####bbb#..
..#bb#gggg#bb#..
..#bb#gggg#bb#..
..#bb#gggg#bb#..
..#bbb####bbb#..
..#bbbbbbbbbb#..
..#bbbbwwbbbb#..
..#bbbw..wbbb#..
..#bbw.ww.wbb#..
..#bbbw..wbbb#..
..#bbbbwwbbbb#..
..#bbbbbbbbbb#..
..#bbbbbbbbbb#..
...##########...''')
    for x, y in ((7, 9), (8, 9), (6, 10), (9, 10), (7, 11), (8, 11)):
        img.putpixel((x, y), LEAD[4 if y == 9 else 3])
    for x, y in ((6, 9), (9, 9), (6, 11), (9, 11)):
        pass
    return spots(img, BR, [(3, 2, 7), (12, 2, 5), (3, 13, 5), (12, 13, 2), (3, 7, 6), (12, 7, 3)])


@item
def frame():
    img = draw({'w': P('wood', sheet(0.4, 0.1), lo=2, hi=6, line=(0, 1, 2)), 'g': P(BR, sheet(0.4), lo=4, hi=7), 's': P(DEEPBLUE, fade(0, 1, 0.3, 1.0), lo=1, hi=4), 'l': P(SEAGLASS, sheet(0.3), lo=1, hi=3)}, '''
................
.......##.......
......#..#......
.##############.
.#wwwwwwwwwwww#.
.#wggggggggggw#.
.#wgssssssssgw#.
.#wgssssssssgw#.
.#wgssssssssgw#.
.#wgllllllllgw#.
.#wgllllllllgw#.
.#wggggggggggw#.
.#wwwwwwwwwwww#.
.##############.
................
................''')
    return spots(img, IVORY, [(9, 7, 6), (10, 7, 4), (9, 9, 4), (10, 10, 3)])


@item
def camera_icon():
    # (the camera is a solid thing in the hand; this is how it lies in a pocket)
    img = draw({'w': P('wood', sheet(0.3, 0.08), lo=2, hi=6, line=(0, 1, 2)), 'b': P(BR, sheet(0.3, 0.12), lo=3, hi=7, line=(0, 1, 2)), 'r': P(BR, sheet(0.5), lo=2, hi=8, line=(0, 1, 3)), 'g': P(SEAGLASS, sheet(0.7), lo=0, hi=5), 'p': P(tones('1c1420', '342636', '52405a', n=6), sheet(0.3), lo=1, hi=5, line=(0, 1, 2)), 'f': P('paper', sheet(0.2), lo=6, hi=8, line=(1, 2, 3))}, '''
................
....####..###...
...#bbbb##fff#..
.##############.
#bbbbbbbbbbbbbb#
#wwww######wwww#
#www#rrrrrr#www#
#ww#rrggggrr#ww#
#ww#rgggggg r#w#
#ww#rggggggr#ww#
#ww#rrggggrr#ww#
#www#rrrrrr#www#
#wwww######wwww#
#bbbbbbbbbbbbbb#
.##############.
................'''.replace('g r#w#', 'gr#ww#'))
    spots(img, SEAGLASS, [(6, 8, 6), (7, 7, 6), (6, 9, 5), (9, 10, 0), (10, 9, 0)])
    return spots(img, BR, [(2, 4, 7), (13, 4, 5), (2, 13, 5), (13, 13, 2)])


exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep2_tex.py'), encoding='utf-8').read())      # the fourth and the fifth layer
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep3_tex.py'), encoding='utf-8').read())      # the last two


if __name__ == '__main__':
    want = sys.argv[1:]
    n = 0
    done = set()
    for name, (f, names, kind) in MADE.items():
        if f in done or want and name not in want:
            continue
        done.add(f)
        r = f()
        for q, img in zip(names, r if len(names) > 1 else (r,)):
            save(img, '%s/deep_%s.png' % (kind, q)); n += 1
    for name, f in deep_props.PROPS.items():
        if not want or name in want:
            p = f()
            save(p.paint(), '%s/deep_%s.png' % (p.kind, p.name)); n += 1
    print('deep pictures', n)
