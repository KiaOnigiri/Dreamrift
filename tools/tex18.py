"""What the nest of the Eater of Dreams is made of: stone with bites out of it, the wattle it is woven from, the down it is lined with, teeth, and the walls of the small dream inside.
python3 tools/tex18.py [names]   (block/*.png; the models are in data16.py)"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from tone import tones, at, step, blend, M
from skin import _hash
from stuff import B, N, CLEAR, nz, even, ranked, tidy, stone, stone_tones, paint
from tex16 import TOOTH, BONE, DREAM, CRYSTAL

MADE = {}


def block(f):
    MADE[f.__name__] = f
    return f


def blank(h=N):
    return Image.new('RGBA', (N, h), CLEAR)


# ------------------------------------------------------------------ stone with bites out of it
HOLE = tones('1c1434', '261c42', '342956', '463a6e', n=5)


def bitten(k, bites, marks=()):
    """Stone of dreams gone dull. A bite: its middle, how wide and how high, and how many teeth there were along its edge; deep under the upper lip, light on the lower one.
    A mark: where a tooth has slipped, from one spot to another."""
    img = stone('dreamstone_dark', (61, 74, 88, 97, 113)[k], shares=(4, 13, 32, 31, 15, 5), chips=5)
    dark = B['dreamstone_dark']
    for bx, by, rx, ry, teeth in bites:
        for y in range(N):
            for x in range(N):
                dx, dy = x + 0.5 - bx, y + 0.5 - by
                a = math.atan2(dy / ry, dx / rx)
                edge = 1.0 + (0.16 * abs(math.sin(a * teeth / 2.0 + k)) if teeth else 0.0)          # every tooth has left its own small bay
                d = math.hypot(dx / rx, dy / ry) / edge
                if d < 1.0:
                    v = 0.06 + (dy / ry + 1) / 2 * 0.60 + dx / rx * 0.10 + (_hash(x, y, 5 + k) - 0.5) * 0.12
                    img.putpixel((x, y), step(HOLE, max(0.0, min(1.0, v))))
                elif d < 1.0 + 1.1 / min(rx, ry):
                    img.putpixel((x, y), dark[6 if dy > 0.6 and dx < rx * 0.4 else 5] if dy > 0.0 else dark[2 if dy < -0.6 else 3])
    for x0, y0, x1, y1 in marks:
        n = max(abs(x1 - x0), abs(y1 - y0))
        for i in range(n + 1):
            x, y = round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n)
            img.putpixel((x, y), HOLE[2 if 0 < i < n else 3])
            if y + 1 < N:
                img.putpixel((x, y + 1), dark[6 if i < n / 2 else 5])
    return img


@block
def gnawed_dreamstone():
    return bitten(0, ((10.6, 6.4, 3.9, 3.0, 9), (3.4, 12.6, 1.9, 1.5, 0)))


@block
def gnawed_dreamstone_1():
    return bitten(1, (), ((2, 3, 5, 6), (5, 2, 8, 5), (8, 2, 11, 5), (9, 11, 12, 14)))


@block
def gnawed_dreamstone_2():
    return bitten(2, ((5.0, 9.4, 3.1, 2.5, 7),), ((11, 3, 13, 5),))


@block
def gnawed_dreamstone_3():
    return bitten(3, ((12.2, 11.6, 2.0, 1.6, 0), (4.4, 4.2, 1.7, 1.4, 0)))


@block
def gnawed_dreamstone_4():
    return bitten(4, (), ((3, 10, 6, 13), (11, 6, 13, 8)))


# ------------------------------------------------------------------ the down it is lined with
DOWN = tones('7d739f', '968cb9', 'b0a7cf', 'c8c1e0', 'dcd7ee', 'ebe8f7', 'f8f6fd', n=14)


def down(k):
    """Fleece that was dreams once: tufts lain flat, each curled over the next, light where it curls and in shadow where it goes under."""
    s = 131 + k * 17
    tufts = []
    for j in range(4):
        for i in range(4):
            cx, cy = (i + 0.5 + (0.5 if j % 2 else 0.0) + (_hash(i, j, s) - 0.5) * 0.7) * 4.0, (j + 0.5 + (_hash(i, j, s + 1) - 0.5) * 0.6) * 4.0
            tufts.append((_hash(i, j, s + 2), cx, cy, 2.7 + _hash(i, j, s + 3) * 1.3, 2.1 + _hash(i, j, s + 4) * 0.7, (_hash(i, j, s + 5) - 0.5) * 1.6))
    tufts.sort()
    t = [[5.2] * N for _ in range(N)]
    for z, cx, cy, rx, ry, turn in tufts:
        ca, sa = math.cos(turn), math.sin(turn)
        for y in range(N):
            for x in range(N):
                dx, dy = (x + 0.5 - cx + 8) % 16 - 8, (y + 0.5 - cy + 8) % 16 - 8
                u, v = (dx * ca + dy * sa) / rx, (-dx * sa + dy * ca) / ry
                d = math.hypot(u, v)
                if d < 1.0:
                    curl = 0.5 + 0.5 * math.cos((d * 1.25 + math.atan2(v, u) / math.tau) * math.tau)           # each tuft is a curl
                    t[y][x] = 8.0 - (u * 0.8 + v * 1.7) + (curl - 0.5) * 1.5 + (_hash(x, y, s + 7) - 0.5) * 0.9 - (1.5 if d > 0.80 and v > 0.2 else 0.0) + (0.9 if d > 0.72 and v < -0.3 else 0.0)
    t = even(t, 5, 5)
    img = blank()
    for y in range(N):
        for x in range(N):
            img.putpixel((x, y), DOWN[max(2, min(13, int(7.4 + t[y][x] * 0.9 + 0.5)))])
    return img


for _k in range(4):
    MADE['matted_dream' + ('_%d' % _k if _k else '')] = (lambda k: lambda: down(k))(_k)


# ------------------------------------------------------------------ the wattle it is woven of
WITHY = [tones('0d0a18', '1b152c', '2e2547', '443865', '5d4f83', '786aa0', '9688bb', n=12), tones('0e0a16', '1f1628', '36283f', '503d58', '6d5674', '8c7490', 'ac95ab', n=12),
         tones('0b0a1a', '161531', '252549', '383965', '4f5183', '6b6da1', '8b8dbd', n=12)]


def wattle(k):
    """Stakes half a block apart, and withies that go before one and behind the next."""
    img = blank()
    rows = ((0, 3), (3, 3), (6, 4), (10, 3), (13, 3))
    for j, (y0, h) in enumerate(rows):
        kind = WITHY[int(_hash(j, k, 211) * 2.999)] if k else WITHY[(0, 1, 0, 2, 0)[j]]
        lean = _hash(j, k, 213) - 0.5
        for x in range(N):
            # +1 where it passes before a stake, -1 where it is behind one
            w = math.cos((x + 0.5 - 4.0) * math.pi / 8.0) * (1 if j % 2 == 0 else -1)
            for i in range(h):
                q = (i + 0.5) / h
                v = 0.60 - (q - 0.30) * 0.62 + w * 0.17 + (_hash(x // 3 + j * 7, i, 215 + k) - 0.5) * 0.10 + lean * 0.10
                if i == h - 1:
                    v -= 0.16
                img.putpixel((x, y0 + i), kind[max(0, min(11, int(v * 11 + 0.5)))])
    for s, sx in enumerate((3, 11)):                                                              # the stakes, where they are not hidden
        for j, (y0, h) in enumerate(rows):
            if (j + s) % 2 == 0:
                continue
            for i in range(h):
                for a in range(2):
                    v = (0.66, 0.46)[a] - (0.20 if i == 0 else 0.0) - (0.10 if i == h - 1 else 0.0) + (_hash(sx + a, y0 + i, 217 + k) - 0.5) * 0.10
                    img.putpixel((sx + a, y0 + i), WITHY[1][max(0, min(11, int(v * 11 + 0.5)))])
                img.putpixel((sx - 1, y0 + i), WITHY[0][1])                                        # what lies behind it lies in its shadow
                img.putpixel((sx + 2, y0 + i), WITHY[0][1 if i else 0])
    if k == 1:                                                                                     # a bud on one of them that never opened
        for x, y, c in ((7, 7, 9), (8, 7, 7), (7, 8, 6)):
            img.putpixel((x, y), CRYSTAL[c])
    return img


for _k in range(3):
    MADE['nest_wattle' + ('_%d' % _k if _k else '')] = (lambda k: lambda: wattle(k))(_k)


@block
def nest_wattle_top():
    """From above: the ends of the stakes, and withies that go round them."""
    img = blank()
    for y in range(N):
        for x in range(N):
            w = math.sin((x + 0.5) * math.pi / 8.0) * 1.5
            j = (y + w) % 4.0
            kind = WITHY[int(_hash(int((y + w) // 4) % 4, 3, 221) * 2.999)]
            v = 0.62 - abs(j - 1.6) * 0.26 + (_hash(x // 3, y, 223) - 0.5) * 0.10
            img.putpixel((x, y), kind[max(0, min(11, int(v * 11 + 0.5)))])
    for cx, cy in ((3, 3), (11, 11), (11, 3), (3, 11)):
        for dy in range(-1, 3):
            for dx in range(-1, 3):
                x, y = (cx + dx) % N, (cy + dy) % N
                inside = 0 <= dx < 2 and 0 <= dy < 2
                if inside:
                    img.putpixel((x, y), WITHY[1][10 - dx - dy])
                elif 0 <= dx < 2 or 0 <= dy < 2:
                    img.putpixel((x, y), WITHY[1][3 if dx < 0 or dy < 0 else 1])
    return img


@block
def nest_twigs():
    """Bark for what sticks out of it: strips two texels wide, each a twig from its thick end, below, to its tip."""
    img = blank()
    for x in range(N):
        kind = WITHY[(x // 2) % 3]
        for y in range(N):
            v = 0.34 + (N - 1 - y) / N * 0.34 + (0.10 if x % 2 == 0 else -0.10) + (_hash(x, y // 2, 227) - 0.5) * 0.20
            if (y + x // 2 * 5) % 9 == 0:
                v -= 0.16                                                                         # a joint
            img.putpixel((x, y), kind[max(0, min(11, int(v * 11 + 0.5)))])
    return img


# ------------------------------------------------------------------ teeth
# as pale as its horns and as warm as its teeth
IVORY = [blend(at(BONE, k / 19.0), at(TOOTH, k / 19.0), 0.38) for k in range(20)]


def fang(lo, hi, seed):
    """Enamel, paler towards the tip: from lo at the foot of this piece to hi at its head, in few steps, each of them ragged where it meets the next, as bone is drawn; and fine strokes along it."""
    img = blank()
    tone = lambda v: at(IVORY, max(0.0, min(1.0, 0.70 + round((v - 0.70) / 0.05) * 0.05)))[:3] + (255,)
    for x in range(N):
        shift = (_hash(x, 0, seed) - 0.5) * 5.0
        for y in range(N):
            v = lo + (hi - lo) * (N - 1 - y + (shift if 2 < y < N - 3 else 0.0)) / (N - 1.0)
            stroke = _hash(x, (y + int(_hash(x, 1, seed) * 7)) // 6, seed + 5)
            img.putpixel((x, y), tone(v + (0.05 if stroke > 0.86 else -0.05 if stroke < 0.20 else 0.0)))
    return img


@block
def nest_fang_root():
    # (a long tooth is many of these one upon another: of one even tone, or it would be banded)
    return fang(0.70, 0.70, 241)


@block
def nest_fang_base():
    return fang(0.70, 0.79, 251)


@block
def nest_fang_middle():
    return fang(0.79, 0.89, 257)


@block
def nest_fang_tip():
    return fang(0.89, 1.0, 263)


@block
def nest_fang_end():
    """Seen from its end: the same enamel in rings, as a bone has them, worn a little hollow, with a hair crack or two."""
    img = blank()
    for y in range(N):
        for x in range(N):
            d = max(abs(x - 7.5), abs(y - 7.5))
            k = 0.75 if d > 6.8 else 0.70 if d > 5 else 0.75 if d > 3.6 else 0.70 if d > 1.8 else 0.65
            k += 0.05 if _hash(x // 2, y // 2, 271) > 0.86 else -0.05 if _hash(x // 2, y // 2, 271) < 0.10 else 0.0
            img.putpixel((x, y), at(IVORY, k)[:3] + (255,))
    for x, y in ((4, 9), (5, 9), (6, 8), (7, 8), (8, 7), (11, 11), (11, 12), (12, 13)):
        img.putpixel((x, y), at(IVORY, 0.56)[:3] + (255,))
    return img


# ------------------------------------------------------------------ inside it
NIGHT_IN = tones('04020a', '0a0616', '140b26', '221339', '341d50', '4a2a68', '653a80', '84509a', n=16)


def belly(seam):
    """The wall of the small dream inside the Eater: the night in folds, that draw together and let go, four frames of a breath, with stars very far off between them.
    The seam: a line of light sewn shut."""
    img = blank(N * 4)
    stars = [(2, 4, 0, 0), (9, 1, 1, 2), (13, 9, 0, 1), (5, 12, 2, 3), (11, 14, 1, 0), (7, 7, 0, 2)]
    for f in range(4):
        beat = 0.5 + 0.5 * math.sin(f * math.pi / 2.0)
        for y in range(N):
            for x in range(N):
                # folds that hang, and wander as they do
                w = x + math.sin((y + 2) * math.pi / 8.0) * 1.2 + (0.35 * beat if x % 8 > 3 else -0.35 * beat)
                p = (w % 5.333) / 5.333
                v = 0.20 + 0.44 * math.sin(p * math.pi) ** 1.6 + (0.10 if p < 0.5 else -0.06) + (nz(x, y, 283, 4, 4) - 0.5) * 0.14 + 0.07 * beat
                if p < 0.10 or p > 0.94:
                    v = 0.02
                c = at(NIGHT_IN, max(0.0, min(1.0, v)))
                img.putpixel((x, y + f * N), c[:3] + (255,))
        if not seam:
            for x, y, kind, phase in stars:
                b = 0.5 + 0.5 * math.cos((f - phase) * math.pi / 2.0)
                c = ((222, 214, 255, 255), CRYSTAL[10], DREAM[14])[kind]
                was = img.getpixel((x, y + f * N))
                img.putpixel((x, y + f * N), blend(was, c, 0.35 + 0.65 * b))
        else:
            gold = B['gold']
            for y in range(N):
                for x in range(N):
                    off = x - 7.5 - math.sin(y * math.pi / 8) * 1.4
                    a = abs(off)
                    if a < 1.0:
                        img.putpixel((x, y + f * N), gold[max(2, min(7, int((5.6 if off < 0 else 4.4) + beat * 1.6)))])
                    elif a < 2.0:
                        img.putpixel((x, y + f * N), blend(NIGHT_IN[5], DREAM[13], 0.30 + 0.35 * beat))        # its lips, lit from within
                    elif a < 3.4:
                        img.putpixel((x, y + f * N), blend(img.getpixel((x, y + f * N)), DREAM[10], 0.10 + 0.18 * beat))
                    if y % 4 == 1 and 1.0 <= a < 4.0:
                        img.putpixel((x, y + f * N), TOOTH[15 if off < 0 else 12] if a < 3.2 else TOOTH[7])     # the stitches that hold it
    return img


@block
def belly_wall():
    return belly(False)


@block
def belly_seam():
    return belly(True)


# ------------------------------------------------------------------ the maw over its threshold
def maw_throat():
    """The gullet, to be wound into a tube: the same folds as inside, across it from the lip (above) to where nothing is to be seen any more (below), and stars on them."""
    img = Image.new('RGBA', (48, 32), CLEAR)
    for y in range(32):
        for x in range(48):
            w = x + math.sin((y + 3) * math.pi / 11.0) * 1.5
            p = (w % 6.0) / 6.0
            far = (y / 31.0) ** 0.75
            v = 0.24 + 0.46 * math.sin(p * math.pi) ** 1.6 + (0.10 if p < 0.5 else -0.05) + (nz(x, y, 911, 5, 4, 48, 32) - 0.5) * 0.12
            v = v * (1.0 - 0.96 * far)
            if p < 0.10 or p > 0.94:
                v = 0.0
            img.putpixel((x, y), at(NIGHT_IN, max(0.0, min(1.0, v)))[:3] + (255,))
    # the lip itself, lit from inside
    for x in range(48):
        p = ((x + math.sin(3 * math.pi / 11.0) * 1.5) % 6.0) / 6.0
        if 0.10 <= p <= 0.94:
            img.putpixel((x, 0), blend(img.getpixel((x, 0)), DREAM[12], 0.55)); img.putpixel((x, 1), blend(img.getpixel((x, 1)), DREAM[10], 0.30))
    for x, y, kind in ((4, 9, 0), (15, 6, 1), (21, 14, 0), (30, 11, 2), (38, 7, 0), (44, 16, 1), (9, 19, 0), (26, 21, 0), (35, 24, 1), (17, 26, 0), (2, 27, 2), (46, 25, 0), (12, 13, 0), (41, 21, 0), (31, 29, 0), (7, 30, 0)):
        img.putpixel((x, y), ((222, 214, 255, 255), CRYSTAL[10], DREAM[14])[kind])
    return img


def maw_night():
    """Where the gullet ends it does not end: stars, and very far off somebody's light."""
    S = 48
    img = Image.new('RGBA', (S, S), CLEAR)
    for y in range(S):
        for x in range(S):
            d = math.hypot(x - 23.5, y - 23.5) / 24.0
            v = 0.015 + 0.10 * max(0.0, nz(x, y, 923, 9, 9, S, S) - 0.45) * (1.0 - d)
            img.putpixel((x, y), at(NIGHT_IN, v)[:3] + (255,))
    for k in range(46):
        x, y = int(_hash(k, 1, 927) * S), int(_hash(k, 2, 927) * S)
        c = ((222, 214, 255, 255), (150, 140, 210, 255), CRYSTAL[10], (110, 96, 160, 255))[int(_hash(k, 3, 927) * 4)]
        if math.hypot(x - 23.5, y - 23.5) > 4:
            img.putpixel((x, y), c)
    # the light: a window, no bigger than that
    glow = ((0, 0, 1.0), (1, 0, 0.9), (0, 1, 0.8), (1, 1, 0.7))
    for j in range(-4, 6):
        for i in range(-4, 6):
            d = math.hypot(i - 0.5, j - 0.5)
            if d < 4.4:
                x, y = 23 + i, 25 + j
                img.putpixel((x, y), blend(img.getpixel((x, y)), DREAM[9], max(0.0, 0.42 * (1.0 - d / 4.4))))
    for i, j, a in glow:
        img.putpixel((23 + i, 25 + j), blend(DREAM[11], (255, 232, 168, 255), a))
    return img


MADE_ALSO = {'entity/rift_throat': maw_throat, 'entity/rift_night': maw_night}


if __name__ == '__main__':
    for n in (sys.argv[1:] or list(MADE_ALSO)):
        if n in MADE_ALSO:
            save(MADE_ALSO[n](), n + '.png')
    for n in ([a for a in sys.argv[1:] if a in MADE] if len(sys.argv) > 1 else list(MADE)):
        save(MADE[n](), 'block/%s.png' % n)
    print('the nest', len(MADE))
