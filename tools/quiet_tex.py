"""The pictures of the quiet hour: the watchman's chair with the moon sawn out of its back, the pillow, moonlight; the clock that hangs in the sky and the houses far off whose windows go dark; and
what hangs in the air of such a night. The creatures are in quiet_mobs.py. Run after the other tex*.py: python3 tools/quiet_tex.py [names]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from tone import M, tones, blend, at, step
from stuff import B, nz
from skin import _hash, _smooth, cols

PICS = {}
CLEAR = (0, 0, 0, 0)


def pic(path):
    def keep(f):
        PICS[path] = f
        return f
    return keep


def new(w, h=None):
    return Image.new('RGBA', (w, h or w), CLEAR)


def rows(text, pal):
    """A small picture, rows of letters; '.' is nothing."""
    r = [q for q in text.strip('\n').split('\n')]
    img = new(len(r[0]), len(r))
    for y, line in enumerate(r):
        for x, ch in enumerate(line):
            if ch not in '. ':
                img.putpixel((x, y), pal[ch])
    return img


def clamp(v, a=0.0, b=1.0):
    return max(a, min(b, v))


# ------------------------------------------------------------------------------------------------ the chair
WOOD = tones('2f1c10', '45291a', '5d3a25', '764d32', '8f6242', 'a97b56', 'c39a72', n=9)


def boards(seed, seams=(5, 10)):
    """Upright boards, planed smooth: a long grain that wanders a little, a dark seam, and beside it an edge that catches the light."""
    img = new(16)
    edges = (0,) + tuple(seams) + (16,)
    for x in range(16):
        k = max(i for i, e in enumerate(edges) if x >= e)
        a, b = edges[k], edges[k + 1]
        for y in range(16):
            own = (_hash(k, 3, seed) - 0.5) * 1.2
            bend = _smooth(0, y, seed + k, 7) * 1.6
            grain = (nz(x + bend, y, seed + 5, 1.6, 9) - 0.5) * 2.6 + (_smooth(x, y * 0.35, seed + 9, 2.2) - 0.5) * 1.2
            t = 4.4 + own + grain
            if x == a:
                t += 0.9
            if x == b - 1:
                t -= 1.9
            img.putpixel((x, y), WOOD[int(clamp(round(t), 0, 8))])
    # one knot
    for (x, y), t in {(7, 11): 1, (8, 11): 2, (7, 10): 5, (8, 12): 3, (7, 12): 3, (8, 10): 5, (6, 11): 4}.items():
        img.putpixel((x, y), WOOD[t])
    return img


@pic('block/quiet_chair')
def chair():
    img = boards(31)
    # what is cut out of it for the feet and the posts has a light edge before and a dark one behind
    for y in range(16):
        for x, by in ((2, 1), (3, -1), (12, 1), (13, -1)):
            c = img.getpixel((x, y))
            img.putpixel((x, y), blend(c, WOOD[7] if by > 0 else WOOD[1], 0.34 if by > 0 else 0.30))
    return img


BACK = """
eeeeeeee
dccccccb
dcc..ccb
dc..cccb
dc..cccb
dcc..c.b
dccccccb
eeeeeeee
.d.cb.d.
.d.cb.d.
.d.cb.d.
ddddddda"""


@pic('block/quiet_chair_back')
def chair_back():
    """One board, eight by twelve: a moon sawn out of it, with one star, and three bars."""
    img = new(16)
    small = [r for r in BACK.strip('\n').split('\n')]
    tone = {'a': 1, 'b': 2, 'c': 4, 'd': 5, 'e': 6}
    for y, r in enumerate(small):
        for x, ch in enumerate(r):
            if ch == '.':
                continue
            g = (nz(x, y, 77, 2, 6) - 0.5) * 1.8 if ch in 'cd' else 0
            t = tone[ch] + g
            # under a hole the sawn edge shows
            if y > 0 and small[y - 1][x] == '.' and y < 8:
                t += 1.4
            if y < 11 and small[y + 1][x] == '.' and y < 7:
                t -= 1.2
            img.putpixel((x + 4, y + 2), WOOD[int(clamp(round(t), 0, 8))])
    return img


# ------------------------------------------------------------------------------------------------ the pillow
LINEN = tones('6c6a92', '9290b4', 'b6b4d0', 'd2d0e2', 'e6e4ee', 'f5f2f4', 'fffdf6', n=9)
TICK = tones('5c6aa2', '7f8ec0', 'a5b2d8', n=5)


def puff(w, h, x, y, stripes=True, seed=3, flat=1.0):
    """Linen over down: it swells from its seams, is hollow by its corners, and has a dent where a head has lain."""
    u, v = (x + 0.5) / w * 2 - 1, (y + 0.5) / h * 2 - 1
    r = (abs(u) ** 2.6 + abs(v) ** 2.6) ** (1 / 2.6)
    light = 0.80 - 0.42 * r ** 3 * flat - (u * 0.10 + v * 0.16)
    dent = math.exp(-((u - 0.12) ** 2 + (v + 0.05) ** 2) * 5.0) * 0.13
    folds = 0.0
    for cu, cv in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
        d = math.hypot(u - cu, v - cv)
        folds -= max(0.0, 0.14 * math.cos(math.atan2(v - cv, u - cu) * 6.0)) * clamp(1.0 - d)
    val = light - dent + folds + (_smooth(x, y, seed, 3) - 0.5) * 0.06
    if stripes and x % 4 == 2:
        return TICK[int(clamp(round(val * 4.6), 0, 4))]
    return LINEN[int(clamp(round(val * 8.2), 0, 8))]


@pic('block/quiet_pillow')
def pillow_block():
    img = new(16)
    for y in range(2, 12):
        for x in range(2, 14):
            img.putpixel((x, y), puff(12, 10, x - 2, y - 2))
    for x in range(16):
        for y in range(13, 16):
            img.putpixel((x, y), LINEN[(6, 5, 3)[y - 13] - (1 if x in (2, 12, 13) else 0)] if x % 4 != 2 else TICK[(3, 2, 1)[y - 13]])
    return img


@pic('item/quiet_pillow')
def pillow_item():
    """The skin of the pillow one has in one's hands: its broad side twelve by fourteen, its rim, and the seam that runs round it."""
    img = new(32)
    for y in range(14):
        for x in range(12):
            img.putpixel((x, y), puff(12, 14, x, y))
            img.putpixel((x + 12, y), puff(12, 14, x, 13 - y, seed=8))
    for y in range(14):
        for x in range(5):
            c = LINEN[(4, 6, 7, 6, 4)[x] - (1 if y > 10 else 0)]
            img.putpixel((x + 24, y), TICK[1] if x == 2 and y % 2 else c if x != 2 else LINEN[3])
    for x in range(12):
        for y in range(5):
            img.putpixel((x, y + 16), TICK[1] if y == 2 and x % 2 else LINEN[(7, 7, 4, 6, 5)[y]])
            img.putpixel((x + 12, y + 16), TICK[0] if y == 2 and x % 2 else LINEN[(4, 4, 2, 3, 3)[y]])
    # the piping about its edge
    for x in range(4):
        for y in range(4):
            img.putpixel((x + 28, y + 16), LINEN[4 if (x + y) % 2 else 3])
    return img


# ------------------------------------------------------------------------------------------------ moonlight
LIGHT = tones('3c4a92', '5a72bc', '86a4e0', 'b6d0f6', 'e0eefe', 'ffffff', n=8)


@pic('item/quiet_moonlight')
def moonlight():
    """A drop of it: in its middle the crescent it has fallen from, and round it a little of its shine."""
    img = new(16)
    cx, cy = 7.6, 9.4
    for y in range(16):
        for x in range(16):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            # a drop: round below, drawn out above
            half = 4.6 if dy >= 0 else 4.6 * clamp(1.0 - (-dy / 7.6)) ** 0.78
            d = math.hypot(dx, dy) / 4.6 if dy >= 0 else abs(dx) / max(0.01, half)
            if d <= 1.0 and dy > -7.4:
                rim = d > 0.80 or dy > 3.6
                val = 0.52 - dx * 0.055 - dy * 0.045 + (0.10 if not rim else -0.20)
                img.putpixel((x, y), LIGHT[int(clamp(round(val * 7), 0, 7))])
    # the crescent
    for x, y in ((8, 7), (6, 8), (7, 8), (6, 9), (5, 10), (6, 10), (6, 11), (7, 11), (7, 12), (8, 12), (5, 9), (9, 12)):
        img.putpixel((x, y), LIGHT[7])
    img.putpixel((9, 5), LIGHT[7]); img.putpixel((6, 6), LIGHT[6])
    # what shines about it: hard small crumbs
    for (x, y), c in {(12, 3): 6, (13, 9): 4, (2, 5): 5, (3, 14): 4, (12, 13): 5}.items():
        img.putpixel((x, y), LIGHT[c])
    for x, y in ((12, 2), (12, 4), (11, 3), (13, 3)):
        img.putpixel((x, y), LIGHT[3][:3] + (190,))
    return img


@pic('entity/quiet/light')
def light_drop():
    pal = {'o': LIGHT[2], 'b': LIGHT[4], 'w': LIGHT[7], 'l': LIGHT[5], 'd': LIGHT[1]}
    return rows("""
...o....
...bo...
..obbo..
..owlb..
.owwlbo.
.bwwlbd.
.obwlbd.
..dbbd..""", pal)


@pic('entity/quiet/light_glow')
def light_glow():
    img = new(32)
    for y in range(32):
        for x in range(32):
            d = math.hypot(x - 15.5, y - 15.5) / 15.5
            v = clamp(1.0 - d) ** 1.9 * 0.85
            # in even steps, not a smear
            v = math.floor(v * 9) / 9
            if v > 0:
                img.putpixel((x, y), (int(118 * v), int(156 * v), int(240 * v), 255))
    return img


# ------------------------------------------------------------------------------------------------ in the air
INK = rgb('1a1638', 210)


def outlined(text, pal, ink=INK):
    """A sign with a dark line about it, so that it is read against anything."""
    img = rows(text, pal)
    out = new(img.width + 2, img.height + 2)
    for y in range(img.height):
        for x in range(img.width):
            if img.getpixel((x, y))[3]:
                for dx in (-1, 0, 1):
                    for dy in (-1, 0, 1):
                        if dx == 0 or dy == 0:
                            out.putpixel((x + 1 + dx, y + 1 + dy), ink)
    out.alpha_composite(img, (1, 1))
    return out


_w = {'#': rgb('ffffff'), '+': rgb('d6d6de'), '-': rgb('b0b0c0')}
LETTERS = ("""
#######.
#######.
+...##+.
...##+..
..##+...
.##+..#.
#######.
-------.""", """
#######
+----##
....##+
...##+.
..##+..
.##+...
#######""", """
#####
---#+
..#+.
.#+..
#####""", """
.####
...#+
..#+.
.#+..
####.""")


@pic('particle/quiet_letter')
def letters():
    out = []
    for t in LETTERS:
        i = outlined(t, _w)
        n = max(i.size)
        q = new(n)
        q.alpha_composite(i, ((n - i.width) // 2, (n - i.height) // 2))
        out.append(q)
    return out


@pic('particle/quiet_mist')
def mist():
    """The dark: clots with torn edges, in three depths."""
    out = []
    for k in range(4):
        img = new(16)
        for y in range(16):
            for x in range(16):
                dx, dy = (x - 7.5) / 7.8, (y - 7.5) / 7.8
                a = math.atan2(dy, dx)
                r = math.hypot(dx, dy) + (_smooth(x, y, 51 + k, 4) - 0.5) * 0.62 + math.sin(a * 3 + k * 1.7) * 0.07
                if r < 0.86:
                    deep = 0 if r > 0.66 else 1 if r > 0.42 else 2
                    c = (235, 255, 214)[deep]
                    img.putpixel((x, y), (c, c, c, (96, 176, 236)[deep]))
        out.append(img)
    return out


@pic('particle/quiet_moon')
def moon_bits():
    p = {'a': rgb('ffffff'), 'b': rgb('cfdcff', 230), 'c': rgb('8fa6ee', 140)}
    return [rows("""
...c....
...b....
..cac...
cbaaabc.
..cac...
...b....
...c....
........""", p), rows("""
........
........
..cbc...
..bab...
..cbc...
........
........
........""", p), rows("""
........
..bb....
.ba.....
.a......
.ba.....
..bb....
........
........""", p)]


@pic('particle/quiet_feather')
def feathers():
    p = {'w': rgb('fffdf6'), 'l': rgb('e9e6ee'), 'g': rgb('c3c2d6'), 'q': rgb('9a98b8')}
    return [rows("""
......ww
....wwwl
...wwlgw
..wwgwl.
.wwgwwl.
.wgwwl..
.qwll...
q.......""", p), rows("""
........
..www...
.wwlww..
wwgggwl.
.lwwwwlg
..llll.q
........
........""", p), rows("""
.....w..
....ww..
...wgw..
..wwg...
..wgw...
..gwl...
..ql....
..q.....""", p)]


@pic('particle/quiet_wet')
def wet():
    p = {'w': rgb('f4fdff', 240), 'b': rgb('9ed6ea', 225), 'd': rgb('4f8fb8', 215)}
    return [rows("""
........
...b....
...bb...
..bwbd..
..bwbd..
..bbbd..
...dd...
........""", p), rows("""
........
........
...b....
..bwd...
..bbd...
...d....
........
........""", p)]


# ------------------------------------------------------------------------------------------------ the clock in the sky
MOON = tones('3e4a80', '6272a8', '8e9cca', 'b4c0e0', 'd2daee', 'e8ebf2', 'f8f5ee', 'fffdf2', n=12)
DIAL = rgb('2b2a5c'); GOLD = M['gold']


def disc(awake):
    """The moon as a dial: seas and craters under a pale skin, a rim with twelve marks, and a face that sleeps."""
    img = new(64)
    craters = ((14, 40, 4.2), (47, 45, 5.0), (38, 13, 3.4), (20, 17, 3.0), (52, 25, 3.4), (27, 53, 3.0), (10, 28, 2.4), (43, 54, 2.2), (33, 21, 1.8))
    for y in range(64):
        for x in range(64):
            dx, dy = x + 0.5 - 32, y + 0.5 - 32
            r = math.hypot(dx, dy)
            if r > 31.0:
                continue
            u, v = dx / 31.0, dy / 31.0
            z = math.sqrt(max(0.0, 1.0 - u * u - v * v))
            val = 0.50 + 0.30 * z - 0.13 * u - 0.17 * v
            sea = _smooth(x, y, 91, 13) * 0.6 + _smooth(x, y, 92, 6) * 0.4
            if sea > 0.56:
                val -= 0.10 + (0.05 if sea > 0.64 else 0.0)
            for cx, cy, cr in craters:
                d = math.hypot(x + 0.5 - cx, y + 0.5 - cy) / cr
                if d < 0.80:
                    val -= 0.09 - ((x - cx) + (y - cy)) / cr * 0.05
                elif d < 1.12:
                    val += 0.07 * (1 if (x - cx) + (y - cy) > 0 else -0.6)
            t = int(clamp(round(val * 11.5), 0, 11))
            img.putpixel((x, y), MOON[t])
            if r > 29.6:
                g = 0.55 - u * 0.28 - v * 0.34                     # the rim is of old gold
                img.putpixel((x, y), GOLD[int(clamp(round(g * 7 + 1), 1, 8))])
            elif r > 28.6:
                img.putpixel((x, y), MOON[max(0, t - 5)])
    put = lambda x, y, c: img.putpixel((x, y), c)
    # twelve marks; those of the quarters are double
    for h in range(12):
        a = h * math.pi / 6
        long = h % 3 == 0
        for k in range(8 if long else 5):
            r = 27.4 - k * 0.5
            x, y = 32 + math.sin(a) * r, 32 - math.cos(a) * r
            for w in ((-0.5, 0.5) if long else (0.0,)):
                put(int(math.floor(x + math.cos(a) * w - (0.0 if long else 0.0))), int(math.floor(y + math.sin(a) * w)), DIAL)
    lash, shade, blush = rgb('3a3a6e'), MOON[4], rgb('e6bcc6')
    if not awake:
        for s in (0, 1):
            m = lambda x: x if s == 0 else 63 - x
            for x, y in ((17, 30), (18, 31), (19, 32), (20, 32), (21, 32), (22, 32), (23, 32), (24, 31), (25, 30)):
                put(m(x), y, lash)
            for x, y in ((18, 30), (19, 31), (20, 31), (21, 31), (22, 31), (23, 31), (24, 30)):
                put(m(x), y, MOON[6])
            for x, y in ((17, 33), (19, 34), (22, 34), (25, 32)):
                put(m(x), y, lash)
            for x, y in ((17, 38), (18, 38), (19, 38), (18, 39), (19, 39), (20, 39), (20, 38)):
                put(m(x), y, blush)
        for x, y in ((28, 43), (29, 44), (30, 44), (31, 44), (32, 44), (33, 44), (34, 44), (35, 43)):
            put(x, y, lash)
    else:
        black = rgb('07060f')
        for s in (0, 1):
            m = lambda x: x if s == 0 else 63 - x
            for y in range(24, 37):
                for x in range(16, 27):
                    if ((x + 0.5 - 21.5) / 5.4) ** 2 + ((y + 0.5 - 30.5) / 6.4) ** 2 <= 1.0:
                        put(m(x), y, black)
            for x, y in ((18, 20), (19, 19), (20, 19), (21, 19), (22, 19), (23, 19), (24, 20)):
                put(m(x), y, lash)
        for bx in (19, 40):
            put(bx, 27, rgb('ffffff')); put(bx + 1, 27, rgb('ffffff')); put(bx, 28, rgb('cfd8f2'))
        for y in range(42, 48):
            for x in range(29, 35):
                if ((x + 0.5 - 32) / 2.9) ** 2 + ((y + 0.5 - 45) / 3.0) ** 2 <= 1.0:
                    put(x, y, black)
    return img


@pic('environment/quiet_moon')
def dial():
    return disc(False)


@pic('environment/quiet_moon_awake')
def dial_awake():
    return disc(True)


@pic('environment/quiet_hands')
def hands():
    """Both point straight up, each in its half: a short one like a leaf, a long one like a needle with a star near its end. They turn about the middle."""
    img = new(128, 64)
    ink, edge, lit = rgb('1c1a44'), rgb('4a4890'), rgb('8f92d6')
    def bar(ox, y0, y1, wide):
        for y in range(y0, y1 + 1):
            w = wide(y)
            for x in range(-w, w):
                c = (edge if x == -1 else ink) if w == 1 else lit if x == -w else edge if x == w - 1 else ink
                img.putpixel((ox + 32 + x, y), c)
    bar(0, 14, 38, lambda y: 1 if y < 17 or y > 33 else 2 if y < 20 or y > 27 else 3)
    for y in range(20, 25):
        img.putpixel((31, y), CLEAR); img.putpixel((32, y), CLEAR)
    bar(64, 6, 40, lambda y: 1 if y < 36 else 2)
    for x, y in ((-2, 13), (1, 13), (-3, 14), (2, 14), (-2, 15), (1, 15)):
        img.putpixel((96 + x, y), edge)
    # the pin they turn on
    for dx in range(-3, 3):
        for dy in range(-3, 3):
            if math.hypot(dx + 0.5, dy + 0.5) < 2.9:
                img.putpixel((96 + dx, 32 + dy), GOLD[int(clamp(round(5.5 - (dx + dy) * 0.9), 1, 8))])
    return img


@pic('environment/quiet_ring')
def ring():
    img = new(128)
    for y in range(128):
        for x in range(128):
            d = math.hypot(x - 63.5, y - 63.5)
            v = math.exp(-((d - 58) / 1.6) ** 2) + 0.35 * math.exp(-((d - 53) / 5.0) ** 2) * (d < 58)
            if v > 0.03:
                img.putpixel((x, y), (255, 255, 255, int(255 * clamp(v))))
    return img


# ------------------------------------------------------------------------------------------------ other islands, other houses
EARTH, TURF, WALL, ROOF = tones('2a2836', '3c3a48', '514e5c', '686472', n=6), tones('2c3a3c', '3e5250', '56706a', '74918a', n=6), tones('4a4654', '66616c', '848088', 'a19da2', n=6), tones('241f30', '383044', '50455a', '6a5d70', n=6)
# for each island the houses on it: (left, floor, wide, high, roof: how it is built); and its windows, in the order in which they go dark
PLACES = (
    dict(top=26, half=26, houses=((18, 26, 16, 8, 'gable'), (35, 26, 8, 6, 'side')), trees=((9, 26, 5), (49, 26, 4)), lit=((38, 21), (22, 20), (28, 20))),
    dict(top=27, half=20, houses=((24, 27, 13, 14, 'tall'),), trees=((17, 27, 4), (42, 27, 5)), lit=((31, 15), (27, 21), (32, 21))),
    dict(top=25, half=29, houses=((10, 25, 11, 7, 'gable'), (24, 25, 17, 9, 'side'), (45, 25, 9, 6, 'gable')), trees=((57, 25, 3), (21, 25, 3)), lit=((48, 20), (13, 19), (34, 18))),
    dict(top=28, half=17, houses=((23, 28, 15, 7, 'side'),), trees=((42, 28, 6),), lit=((26, 22), (33, 22), (30, 22))))


def island(k):
    q = PLACES[k]
    img = new(64, 48)
    top, half = q['top'], q['half']
    for x in range(64):
        u = (x + 0.5 - 32) / half
        if abs(u) > 1.0:
            continue
        low = top + 3 + int((1 - abs(u) ** 1.7) * (15 + 4 * math.sin(k * 2.0 + x * 0.35)) + _hash(x // 2, k, 7) * 4)
        rise = 1 if abs(u) < 0.72 + 0.1 * _hash(x // 3, k, 3) else 0
        for y in range(top + 1 - rise, min(47, low)):
            d = y - (top + 1 - rise)
            if d == 0: c = TURF[4 if x % 5 else 5]
            elif d == 1: c = TURF[3]
            elif d == 2: c = TURF[1] if _hash(x, y, 5) > 0.4 else EARTH[2]
            else: c = EARTH[int(clamp(round(3.4 - u * 1.0 - d * 0.10 + (_smooth(x, y * 1.4, 11 + k, 3) - 0.5) * 2.4), 0, 5))]
            img.putpixel((x, y), c)
    for tx, ty, r in q['trees']:
        for y in range(ty - r * 2 - 2, ty + 1):
            for x in range(tx - r, tx + r + 1):
                d = math.hypot(x - tx, (y - (ty - r - 2)) * 0.95)
                if d <= r + 0.2 * math.sin(x * 2 + y) and 0 <= x < 64:
                    img.putpixel((x, y), TURF[int(clamp(round(3 - (x - tx + y - ty + r + 2) * 0.45), 0, 4))])
                elif x == tx and y >= ty - 3:
                    img.putpixel((x, y), EARTH[1])
    for left, floor, wide, high, how in q['houses']:
        for y in range(floor - high, floor + 1):
            for x in range(left, left + wide):
                img.putpixel((x, y), WALL[4 if x == left else 1 if x == left + wide - 1 else 3 if (y - floor) % 3 else 2])
        tall = {'gable': wide // 2 + 1, 'side': 4, 'tall': wide // 2 + 3}[how]
        for j in range(tall):
            y = floor - high - 1 - j
            if how == 'side': a, b = left - 1 + (j > 1), left + wide - (j > 1)
            else:
                f = j / tall; a, b = int(round(left - 1 + (wide / 2 + 1) * f)), int(round(left + wide - (wide / 2 + 1) * f))
            for x in range(a, b + 1):
                if 0 <= x < 64:
                    img.putpixel((x, y), ROOF[4 if x == a or j == tall - 1 else 1 if x == b else 2 + (x + j) % 2])
        # a chimney
        cx = left + wide - 4
        for y in range(floor - high - tall - 1, floor - high - 1):
            img.putpixel((cx, y), WALL[3]); img.putpixel((cx + 1, y), WALL[1])
    for x, y in q['lit']:
        for dx in (0, 1):
            for dy in (0, 1, 2):
                img.putpixel((x + dx, y + dy), rgb('1b1a2c'))
    return img


@pic('environment/quiet_far')
def far():
    img = new(64, 192)
    for k in range(4):
        img.alpha_composite(island(k), (0, k * 48))
    return img


@pic('environment/quiet_far_lit')
def far_lit():
    """The same windows with light in them: all three, two of them, the last."""
    img = new(192, 192)
    for k in range(4):
        for out in range(3):
            for x, y in PLACES[k]['lit'][out:]:
                for dx in range(-4, 6):
                    for dy in range(-4, 7):
                        d = math.hypot(max(0, -dx, dx - 1), max(0, -dy, dy - 2))
                        c = (255, 226, 150, 255) if d == 0 else (255, 176, 84, int(120 * clamp(1 - d / 4.6) ** 1.6))
                        if c[3] > 6:
                            px_ = (out * 64 + x + dx, k * 48 + y + dy)
                            if img.getpixel(px_)[3] < c[3]:
                                img.putpixel(px_, c)
    return img


@pic('environment/quiet_cloud')
def cloud():
    """Three long thin clouds, one under the other: flat beneath, torn at their ends, with light along the top."""
    img = new(128, 96)
    for k in range(3):
        for x in range(128):
            u = (x + 0.5) / 64 - 1
            env = clamp(1 - abs(u) ** (1.6 + 0.4 * k)) ** 0.7
            top = 17 - env * (2.5 + 5 * _smooth(x, 0, 21 + k, 19) + 3 * _smooth(x, 0, 31 + k, 7))
            low = 17 + env * (2 + 3 * _smooth(x, 0, 41 + k, 14))
            for y in range(32):
                if env < 0.12 or y < top or y > low:
                    continue
                gap = _smooth(x * 0.42, y * 2.2, 61 + k, 5)
                a = clamp((min(y - top, (low - y) * 1.4) + 1) / 4.0) * clamp(env * 1.8)
                if gap > 0.60 + env * 0.10:
                    a *= 0.35
                lit = 1.0 if y - top < 1.6 else 0.78 if y - top < 3.2 else 0.52
                a = math.ceil(a * 5) / 5
                img.putpixel((x, k * 32 + y), (int(255 * lit), int(255 * lit), int(255 * min(1.0, lit * 1.06)), int(235 * a)))
    return img


# ------------------------------------------------------------------------------------------------ on somebody
@pic('entity/quiet/stain')
def stain():
    """What a wall looks like while one of them is in it: a hood, shoulders, hands pressed flat, and the dark runs down from them."""
    img = new(20, 33)
    solid = {}
    def blob(cx, cy, rx, ry):
        for y in range(33):
            for x in range(20):
                d = ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - cy) / ry) ** 2
                if d <= 1.25:
                    solid[x, y] = max(solid.get((x, y), 0.0), 1.25 - d)
    blob(10, 6.5, 4.6, 5.6); blob(10, 2.6, 2.6, 2.6); blob(10, 17, 6.0, 9.0); blob(10, 27, 5.0, 6.5)
    blob(3.2, 13.5, 2.0, 2.4); blob(16.8, 12.2, 2.0, 2.4); blob(5.0, 16, 2.2, 5.0); blob(15.2, 15, 2.2, 5.0)
    for hx, hy in ((3, 13), (17, 12)):
        for f in (-2, 0, 2):                                      # fingers
            for j in range(1, 5 - abs(f) // 2):
                solid[int(clamp(hx + f * (0.5 + j * 0.10) - 0.5, 0, 19)), hy - 1 - j] = 1.0
    for x in range(20):                                           # it runs down
        bottom = max([y for (a, y) in solid if a == x] or [-1])
        for j in range(int(_hash(x, 2, 9) * 5)):
            if 0 <= bottom + j < 33 and bottom > 0:
                solid[x, bottom + j] = 0.35
    dark = tones('050409', '0c0a16', '161228', '241d3e', n=5)
    for (x, y), v in solid.items():
        ragged = v < 0.28 and _hash(x, y, 4) > 0.62
        if not ragged:
            img.putpixel((x, y), dark[int(clamp(round(3.2 - v * 3.0 + (_smooth(x, y, 6, 3) - 0.5) * 1.6), 0, 4))][:3] + (int(clamp(0.42 + v * 0.9) * 255),))
    for x in (8, 12):
        img.putpixel((x, 7), rgb('8f94b8')); img.putpixel((x, 8), rgb('4a4d6c'))
    return img


@pic('entity/quiet/lids_villager')
def lids_villager():
    """Shut eyes for a villager: over the skin the game gives them."""
    img = new(64)
    for x in (9, 10, 13, 14):
        img.putpixel((x, 14), rgb('a86f56'))
        img.putpixel((x, 15), rgb('6e4030'))
    return img


@pic('entity/quiet/lids_cat')
def lids_cat():
    img = new(64, 32)
    for x in (5, 6, 8, 9):
        img.putpixel((x, 6), rgb('241c1a'))
    return img


# ------------------------------------------------------------------------------------------------ what the rest of them need besides a skin
@pic('block/quiet_torch_spent')
def torch_spent():
    """A torch that has been blown out: the head of it is coal, and in the coal there is one spark that will be gone in a moment."""
    img = new(16)
    wood = [('8a6640', '63452a'), ('9a7449', '6d4d2f'), ('8a6640', '5c4027'), ('a27c50', '6d4d2f'), ('93703f', '5f4228'), ('8a6640', '63452a'), ('7a5836', '4c3420')]
    for k, (l, r) in enumerate(wood):
        img.putpixel((7, 9 + k), rgb(l)); img.putpixel((8, 9 + k), rgb(r))
    for x, y, c in ((7, 6, '3a3437'), (8, 6, '232024'), (7, 7, '1b181b'), (8, 7, '7a3a1c'), (7, 8, '2c211c'), (8, 8, '1d1613')):
        img.putpixel((x, y), rgb(c))
    return img


SHADE = {'w': 22, 'h': 44}
HAND = """
.x...x..
.x.x.x.x
.x.x.x.x
..xx.xx.
x.xxxxx.
.xxxxx..
..xxx..."""


@pic('entity/quiet/shadow_flat')
def shadow_flat():
    """Somebody's shadow, as a low lamp throws it on a floor: drawn out and thin, and before it goes a hand with fingers that are too long; the other drags behind. Four pictures, in which it creeps."""
    w, h = SHADE['w'], SHADE['h']
    img = new(w * 4, h)
    spans = {8: (9, 12), 9: (8, 13), 10: (8, 13), 11: (8, 13), 12: (8, 13), 13: (9, 12), 14: (9, 12), 15: (10, 11), 16: (9, 12), 17: (7, 14), 18: (6, 15), 19: (6, 15), 20: (7, 14), 21: (7, 14), 22: (8, 13), 23: (8, 13), 24: (8, 13),
             25: (9, 12), 26: (9, 12), 27: (8, 13), 28: (8, 13), 29: (8, 13)}
    hand = [q for q in HAND.strip('\n').split('\n')]
    def limb(got, points, thick):
        for (x0, y0), (x1, y1) in zip(points, points[1:]):
            n = max(abs(x1 - x0), abs(y1 - y0), 1)
            for k in range(n + 1):
                x, y = round(x0 + (x1 - x0) * k / n), round(y0 + (y1 - y0) * k / n)
                for j in range(thick):
                    got.add((x + j, y) if abs(y1 - y0) >= abs(x1 - x0) else (x, y + j))
    def palm(got, x, y, up):
        for j, line in enumerate(hand if up else hand[::-1]):
            for i, ch in enumerate(line):
                if ch == 'x':
                    got.add((x + i, y + j))
    for f in range(4):
        got = {(x, y) for y, (l, r) in spans.items() for x in range(l, r + 1)}
        if f % 2 == 0:
            # the one hand far out, and the other left behind; one knee under it
            limb(got, ((6, 18), (3, 14), (4, 7)), 2); palm(got, 1, 0, True)
            limb(got, ((15, 18), (18, 22), (17, 28)), 2); palm(got, 14, 28, False)
            limb(got, ((8, 29), (6, 35), (8, 43)), 2); limb(got, ((12, 29), (13, 36), (12, 40)), 2)
        else:
            # they pass one another
            limb(got, ((6, 18), (2, 17), (2, 11)), 2); palm(got, 0, 4, True)
            limb(got, ((15, 18), (19, 18), (18, 24)), 2); palm(got, 14, 24, False)
            limb(got, ((8, 29), (8, 36), (8, 43)), 2); limb(got, ((12, 29), (12, 36), (12, 43)), 2)
        rim = {(x + i, y + j) for x, y in got for i, j in ((1, 0), (0, 1), (-1, 0))} - got
        for (x, y), v in [(q, 1) for q in got] + [(q, 0) for q in rim]:
            if f >= 2:
                x = w - 1 - x
            if 0 <= x < w and 0 <= y < h:
                # its feet belong to nobody: it thins out towards them
                out = 1.0 - 0.70 * clamp((y - 29) / 14)
                c = rgb('07060d' if _smooth(x, y, 5 + f, 3) > 0.42 else '0d0a18')
                img.putpixel((f * w + x, y), c[:3] + (int((250 if v else 74) * out),))
    return img


@pic('entity/quiet/breeze')
def breeze():
    """One long streak of wind: thin at both ends, and worn through here and there."""
    img = new(32, 2)
    for x in range(32):
        k = math.sin(math.pi * (x + 0.5) / 32) ** 0.7
        for y in range(2):
            v = k * (0.55 + 0.45 * _smooth(x, y * 5, 12, 4)) * (1.0 if y == 0 else 0.55)
            if _hash(x // 2, y, 3) > 0.16:
                img.putpixel((x, y), blend(rgb('a9c4ea'), rgb('ffffff'), clamp(v * 1.1))[:3] + (int(clamp(v) * 235),))
    return img


@pic('entity/quiet/thread')
def thread():
    """The end of a thought: ink, and paler the nearer it is to its end, so that one sees where to take hold of it."""
    img = new(16, 2)
    top = tones('2a2642', '3a3560', '5a5288', '8f86c4', 'd6cff6', n=16)
    low = tones('100e1c', '1b182c', '2a2642', '4a4376', '8f86c4', n=16)
    for x in range(16):
        k = int(clamp(x / 15) ** 1.6 * 15)
        img.putpixel((x, 0), top[k]); img.putpixel((x, 1), low[k])
    return img


@pic('particle/quiet_streak')
def streaks():
    """A puff that can be seen: it shoots out, coils up at its end, and comes apart."""
    path = []
    for k in range(60):
        path.append((0.5 + k * 0.165, 9.2 - 0.25 * math.sin(k * 0.11)))
    x0, y0 = path[-1]
    for k in range(1, 70):
        a = k / 69 * 4.9; r = 3.6 * (1 - k / 69 * 0.62)
        path.append((x0 + r * math.sin(a), y0 - 3.6 + r * math.cos(a)))
    out = []
    for a, b, gap in ((0.0, 0.42, 0), (0.12, 0.78, 0), (0.38, 1.0, 3), (0.62, 1.0, 2)):
        img = new(16)
        n = len(path)
        for i in range(int(a * n), min(n, int(b * n))):
            if gap and (i // 5) % (gap + 1) == 0:
                continue
            x, y = int(path[i][0]), int(path[i][1])
            t = (i / n - a) / (b - a)
            if 0 <= x < 16 and 0 <= y < 16:
                c = 'ffffff' if t > 0.6 else 'dfeafa' if t > 0.3 else 'b4c9ea'
                img.putpixel((x, y), rgb(c, int(110 + 140 * t)))
                if y + 1 < 16 and img.getpixel((x, y + 1))[3] == 0 and t > 0.5:
                    img.putpixel((x, y + 1), rgb('a9c0e6', 90))
        out.append(img)
    return out


@pic('particle/quiet_fluff')
def fluff():
    """Dust from under a bed: grey, soft, and a hair in it."""
    p = {'a': rgb('d9d5e2', 235), 'b': rgb('b2adc0', 225), 'c': rgb('8781a0', 200), 'h': rgb('5d5876', 190)}
    return [rows("""
........
...cb...
..baab.h
.cbaabh.
..bbahc.
..hcbb..
.h..c...
........""", p), rows("""
........
.h.cbc..
..hbaab.
..baabc.
.cbaahb.
..cbb.h.
...c...h
........""", p), rows("""
........
........
..bab.h.
.cbabbh.
h.cbabc.
.hhcb...
........
........""", p)]


@pic('particle/quiet_scrap')
def scraps():
    """A scrap of paper with half a word on it, and a leaf of last year's: each from three sides."""
    p = {'w': rgb('fbf6e6'), 'l': rgb('e6ddc4'), 'g': rgb('b9ac8c'), 'i': rgb('4b4658'), 'o': rgb('b9763a'), 'r': rgb('8a4d26'), 'y': rgb('dca55a'), 'd': rgb('5c3219')}
    return [rows("""
........
.wwww...
.wiiwww.
.wwwiiw.
.lwwwww.
..liilw.
...gllg.
........""", p), rows("""
........
........
..wwww..
.wwiiww.
.lliilg.
..gggg..
........
........""", p), rows("""
........
........
........
.gwwwwl.
..llggg.
........
........
........""", p), rows("""
........
...yy...
..yoroy.
.yorroo.
.oorooy.
..oroo..
...rd...
....d...""", p), rows("""
........
........
..yyo...
.yorroo.
..oorrd.
.....d..
........
........""", p), rows("""
........
........
........
.yooorrd
..rrdd..
........
........
........""", p)]


# ------------------------------------------------------------------------------------------------ the First Cockerel: what is about him, and what is kept of him
@pic('entity/quiet/noose')
def noose():
    """A thread of dream, drawn tight: two strands laid round one another."""
    img = new(16, 2)
    for x in range(16):
        k = (x // 2) % 2
        img.putpixel((x, 0), rgb('fff6d8' if k else 'd9c8ff')); img.putpixel((x, 1), rgb('a58ee0' if k else 'f0dfae'))
    return img


@pic('entity/quiet/sun')
def sun():
    """The sun, small as yet: a disc with teeth of light round it. (It is laid over what is behind it as light is: black is nothing.)"""
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 255))
    hot = tones('3a1402', '9a4208', 'e88a1c', 'ffd35c', 'fff3b8', 'ffffff', n=12)
    for y in range(32):
        for x in range(32):
            dx, dy = x - 15.5, y - 15.5
            d = math.hypot(dx, dy); a = math.atan2(dy, dx)
            teeth = 12.4 + 2.6 * max(0.0, math.cos(a * 8)) ** 2
            if d < 9.5:
                img.putpixel((x, y), hot[11 if d < 7.6 else 10])
            elif d < 10.6:
                img.putpixel((x, y), hot[7])
            elif d < teeth:
                img.putpixel((x, y), hot[int(clamp(8 - (d - 10.6) * 1.7, 2, 8))])
    return img


@pic('entity/quiet/sun_halo')
def sun_halo():
    img = Image.new('RGBA', (48, 48), (0, 0, 0, 255))
    for y in range(48):
        for x in range(48):
            d = math.hypot(x - 23.5, y - 23.5) / 23.5
            v = clamp(1 - d) ** 1.7
            v = int(v * 9) / 9.0                                            # in steps, as everything here is
            img.putpixel((x, y), (int(190 * v), int(112 * v), int(40 * v), 255))
    return img


@pic('entity/quiet/ray')
def ray():
    img = Image.new('RGBA', (8, 32), (0, 0, 0, 255))
    for y in range(32):
        for x in range(8):
            v = (1 - y / 31) ** 1.3 * (1 - abs(x - 3.5) / 4.6)
            v = int(v * 8) / 8.0
            img.putpixel((x, y), (int(255 * v), int(214 * v), int(122 * v), 255))
    return img


@pic('particle/quiet_plume')
def plumes():
    """His feathers: one of the night on him, one of the dawn, one from the root of his neck, one of his tail."""
    shape = ["""
......ab
....aabc
...abcb.
..abcba.
.abccb..
.bccb...
.qbb....
q.......""", """
........
..aaa...
.abcba..
abcccba.
.bccccbb
..bbbb.q
........
........""", """
.....a..
....ab..
...acb..
..abca..
..bcb...
..cba...
..qb....
..q.....""", """
.......a
.....aab
...aabcb
..abccb.
.abccb..
.bcbb...
qbb.....
........"""]
    pal = [{'a': rgb('6379b8'), 'b': rgb('2e3c74'), 'c': rgb('161c3c'), 'q': rgb('8d9ed4')}, {'a': rgb('ffe9a6'), 'b': rgb('f39a4c'), 'c': rgb('dd7058'), 'q': rgb('fdc865')},
           {'a': rgb('dd7058'), 'b': rgb('b14e6e'), 'c': rgb('7c3a70'), 'q': rgb('4b2a5e')}, {'a': rgb('7cc4a0'), 'b': rgb('2f8576'), 'c': rgb('1b5560'), 'q': rgb('12304a')}]
    return [rows(s_, p) for s_, p in zip(shape, pal)]


@pic('block/cockerel_vane')
def vane():
    """Old brass, gone green in every corner where the rain stands."""
    img = new(16)
    br = tones('2e2210', '56401a', '86662a', 'b48f42', 'd8b868', 'f2dc9c', n=10)
    gr = cols('1f4a40', '34705e', '58987e')
    def fill(x0, y0, x1, y1, lit):
        for y in range(y0, y1):
            for x in range(x0, x1):
                t = lit(x - x0, y - y0, x1 - x0, y1 - y0) + (_smooth(x, y, 21, 2.0) - 0.5) * 2.2
                c = br[int(clamp(round(t), 0, 9))]
                if _smooth(x * 1.3, y * 1.3, 22, 2.4) > 0.63: c = gr[int(clamp(t / 3.2, 0, 2))]
                img.putpixel((x, y), c)
    fill(0, 0, 6, 6, lambda x, y, w, h: 5.5 + (1.5 if x == 0 or y == 0 else -1.6 if x == w - 1 or y == h - 1 else 0))
    fill(0, 6, 6, 7, lambda x, y, w, h: 3.4)
    fill(0, 7, 4, 8, lambda x, y, w, h: 4.4)
    fill(6, 0, 8, 7, lambda x, y, w, h: 6.0 - x * 2.4)
    fill(8, 0, 11, 3, lambda x, y, w, h: 7.0 - x - y * 0.8)
    fill(8, 3, 11, 5, lambda x, y, w, h: 6.2 - x * 1.4 - y * 1.6)
    fill(15, 0, 16, 15, lambda x, y, w, h: 6.6)
    fill(0, 8, 15, 9, lambda x, y, w, h: 4.8)
    head = ["...x", ".xxx", "xxxx", ".xxx", "...x"]; tail = ["xx..", "xxx.", ".xxx", "xxx.", "xx.."]
    for j in range(5):
        for i in range(4):
            for x0, sh in ((0, head), (4, tail)):
                if sh[j][i] == 'x':
                    img.putpixel((x0 + i, 9 + j), br[int(clamp(7 - j * 0.9 + (_hash(i + x0, j, 5) - 0.5) * 1.6, 0, 9))] if _hash(i + x0, j, 7) > 0.18 else gr[1])
    return img


@pic('block/cockerel_vane_bird')
def vane_bird():
    """He himself, beaten out of copper and gilt: his beak wide open, his tail up, and he looks where the wind comes from."""
    img = new(16)
    p = {'r': rgb('d0603c'), 'R': rgb('8e3422'), 'b': rgb('f6e3a4'), 'g': rgb('e2bd5c'), 'G': rgb('f7e09a'), 'd': rgb('a87c30'), 'D': rgb('6c4c1c'), 'e': rgb('1a120a'), 't': rgb('5a9a80'), 'T': rgb('2f6656'), 'u': rgb('9ccab0'), 'o': rgb('86662a')}
    art = rows("""
.r.r........
.Rrrr....uu.
b.Geg...uttt
.bggg..utTtt
b.Rgg.utT.Tt
..Rggggd..Tt
..gGggggd.T.
..gGgdgggd..
..dggddggd..
...dggggd...
....do.d....
....oo.oo...""", p)
    img.paste(art, (0, 0))
    return img


@pic('entity/quiet/rings_villager')
def rings_villager():
    """Somebody has not slept: rings under the eyes, blue as a plum, and the lids are heavy."""
    img = new(64)
    for x in (9, 10, 13, 14):
        img.putpixel((x, 13), rgb('6a4a4c', 120))
        img.putpixel((x, 15), rgb('5b3d5e', 215))
        img.putpixel((x, 16), rgb('77506a', 120))
    for x in (8, 15):
        img.putpixel((x, 15), rgb('6c4a64', 110))
    return img


@pic('entity/quiet/rosy_villager')
def rosy_villager():
    """And somebody has."""
    img = new(64)
    for x in (8, 9, 14, 15):
        img.putpixel((x, 16), rgb('ec8a86', 150 if x in (9, 14) else 110))
        img.putpixel((x, 15), rgb('f0a097', 70))
    return img


# ------------------------------------------------------------------------------------------------ what one is paid with, and what one can have for it
SILVER = tones('2c3040', '565c72', '868fa8', 'b6bfd4', 'dfe6f2', 'ffffff', n=10)
FELT_ = tones('34343c', '505059', '6f7079', '929299', 'b5b5bb', 'd2d2d6', n=8)
PAPER = tones('7c6a4a', 'a8946c', 'cdbb92', 'e8dab6', 'f8f0d8', n=8)
INK_ = rgb('221c2e')


def outline(img, c=INK_):
    """A dark rim about whatever is there, where nothing is."""
    w, h = img.size; out = img.copy()
    for y in range(h):
        for x in range(w):
            if img.getpixel((x, y))[3] == 0 and any(0 <= x + i < w and 0 <= y + j < h and img.getpixel((x + i, y + j))[3] > 0 for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out.putpixel((x, y), c)
    return out


@pic('item/quiet_silver_hour')
def silver_hour():
    """A coin that is a clock with one hand: what it is worth, it says itself."""
    img = new(16)
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5; d = math.hypot(dx, dy)
            if d < 6.4:
                t = 6.2 - (dx + dy) * 0.30
                if d > 5.3: t = 7.4 - (dx + dy) * 0.42                         # a raised rim
                elif d > 4.5: t = 3.4 - (dx + dy) * 0.12
                img.putpixel((x, y), SILVER[int(clamp(round(t), 1, 9))])
    for x, y in ((7, 3), (8, 3), (12, 7), (12, 8), (7, 12), (8, 12), (3, 7), (3, 8)):
        img.putpixel((x, y), SILVER[2])
    for x, y in ((7, 8), (8, 7), (8, 8), (9, 6), (10, 5)):                     # and its one hand
        img.putpixel((x, y), rgb('2a3a72'))
    img.putpixel((7, 7), rgb('5a78c0')); img.putpixel((10, 4), rgb('5a78c0')); img.putpixel((4, 4), SILVER[9]); img.putpixel((5, 3), SILVER[9])
    return outline(img)


@pic('item/quiet_felt_soles')
def felt_soles():
    """A pair of soles cut out of felt, sewn round the edge."""
    img = new(16)
    a = ["..xxx..", ".xxxxx.", ".xxxxx.", ".xxxxx.", "..xxxx.", "..xxx..", "..xxx..", ".xxxx..", ".xxxxx.", ".xxxxx.", "..xxx.."]
    for ox, oy, lift in ((8, 1, 0.8), (1, 4, 0.0)):
        for j, line in enumerate(a):
            for i, ch in enumerate(line):
                if ch == 'x':
                    rim = any(not (0 <= j + dj < len(a) and 0 <= i + di < 7 and a[j + dj][i + di] == 'x') for di, dj in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                    t = 4.4 + lift - (i - 3) * 0.35 - j * 0.10 + (_smooth(i + ox, j + oy, 5, 1.6) - 0.5) * 2.0
                    c = FELT_[int(clamp(round(t), 0, 7))]
                    if rim: c = rgb('b0506c') if (i + j) % 2 else FELT_[2]
                    img.putpixel((ox + i, oy + j), c)
    return outline(img)


@pic('item/quiet_owl_lens')
def owl_lens():
    """A lens in a brass ring, ground for an eye that is larger than anybody's; there is an owl's pupil in it."""
    img = new(16)
    br = tones('5a3a10', '9a6c22', 'd0a040', 'f4dc8c', n=7)
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.0; d = math.hypot(dx, dy)
            if d < 6.6:
                if d > 5.2: c = br[int(clamp(round(3.4 - (dx + dy) * 0.36), 0, 6))]
                elif d > 2.4: c = blend(rgb('f2b23a'), rgb('8a4a12'), clamp((d - 2.4) / 3.2 + (dx + dy) * 0.05))
                else: c = rgb('08070c')
                img.putpixel((x, y), c)
    for x, y in ((5, 3), (4, 4), (5, 4), (4, 5)): img.putpixel((x, y), rgb('fff6d8', 230))
    for x, y in ((10, 10), (11, 9)): img.putpixel((x, y), rgb('ffe2a0', 220))
    for x in (7, 8): img.putpixel((x, 14), br[2]); img.putpixel((x, 13), br[4])
    return outline(img)


@pic('item/quiet_moon_feed')
def moon_feed():
    """A small sack, tied, and what comes out of it shines."""
    img = new(16)
    sack = tones('3a2c50', '57457a', '7a66a4', 'a08fc8', 'c8bce4', n=7)
    shape = ["......xxxx......", ".....xxxxxx.....", "......xxxx......", ".....rrrrrr.....", "....xxxxxxxx....", "...xxxxxxxxxx...", "..xxxxxxxxxxxx..", "..xxxxxxxxxxxx..", "..xxxxxxxxxxxx..", "..xxxxxxxxxxxx..", "...xxxxxxxxxx...", "....xxxxxxxx...."]
    for j, line in enumerate(shape):
        for i, ch in enumerate(line):
            if ch == 'x':
                t = 3.6 - (i - 7.5) * 0.30 - (j - 6) * 0.18 + (_smooth(i, j, 8, 2) - 0.5) * 1.4
                img.putpixel((i, j + 2), sack[int(clamp(round(t), 0, 6))])
            elif ch == 'r':
                img.putpixel((i, j + 2), rgb('e8d28a' if i % 2 else 'c2a052'))
    for x, y in ((7, 9), (8, 9), (6, 10), (9, 8), (6, 8), (8, 11), (7, 11)):   # a crescent sewn on
        img.putpixel((x, y), rgb('f4f0ff'))
    for x, y in ((3, 2), (12, 1), (13, 4), (2, 5)): img.putpixel((x, y), rgb('dfe8ff')); 
    img.putpixel((12, 2), rgb('9fb4ee')); img.putpixel((3, 3), rgb('9fb4ee'))
    return outline(img)


def plan(draw):
    """A sheet that has been folded in four many times, blue as plans are, with something drawn on it in white."""
    img = new(16)
    blue = tones('142a56', '1f3f7a', '2f5a9e', '4a7cc0', '78a6dc', n=8)
    for y in range(1, 15):
        for x in range(1, 15):
            t = 4.0 + (0.8 if (x in (1, 7) or y in (1, 7)) else 0) - (1.0 if x in (8, 14) or y in (8, 14) else 0) + (_smooth(x, y, 14, 3) - 0.5) * 1.0
            img.putpixel((x, y), blue[int(clamp(round(t), 0, 7))])
    for x, y in ((14, 1), (13, 1), (14, 2)): img.putpixel((x, y), CLEAR)
    img.putpixel((13, 2), rgb('dfe8f8')); img.putpixel((12, 1), rgb('b8cce8')); img.putpixel((13, 3), blue[2])
    for x, y in draw: img.putpixel((x, y), rgb('eef4ff'))
    return outline(img)


@pic('item/quiet_plan_thrower')
def plan_thrower():
    return plan([(4, 3), (10, 3), (4, 4), (10, 4), (5, 5), (9, 5), (5, 6), (9, 6), (6, 7), (8, 7), (7, 8), (7, 9), (7, 10), (5, 12), (6, 11), (8, 11), (9, 12), (6, 3), (7, 3), (8, 3), (12, 12), (12, 10)])


@pic('item/quiet_plan_box')
def plan_box():
    return plan([(x, 6) for x in range(3, 11)] + [(x, 9) for x in range(3, 11)] + [(3, 7), (3, 8), (10, 7), (10, 8), (4, 5), (5, 4), (6, 3), (7, 3), (8, 3), (9, 3), (10, 4), (5, 10), (5, 11), (4, 12), (8, 10), (8, 11), (9, 12), (12, 7), (12, 11), (11, 7)])


@pic('item/quiet_earplugs')
def earplugs():
    """Two plugs of wax, with a thread between them, so that one does not lose the one without the other."""
    img = new(16)
    wax = tones('7a5426', 'b0823e', 'e0b464', 'f8dc9c', n=6)
    def plug(ox, oy):
        for j, line in enumerate([".xxx.", "xxxxx", "xxxxx", ".xxx.", ".xxx.", ".xxx."]):
            for i, ch in enumerate(line):
                if ch == 'x': img.putpixel((ox + i, oy + j), wax[int(clamp(round(3.6 - (i - 2) * 0.8 - (j - 2) * 0.35), 0, 5))])
    plug(2, 7); plug(9, 3)
    for x, y in ((4, 13), (5, 14), (6, 14), (7, 14), (8, 13), (9, 12), (10, 11), (11, 10), (11, 9)):
        img.putpixel((x, y), rgb('b0506c' if (x + y) % 2 else 'dc7a94'))
    return outline(img)


@pic('item/quiet_rattle')
def rattle():
    """Wood turned by hand, painted, with teeth marks on the ring."""
    img = new(16)
    wd = tones('5a3a22', '8a5e38', 'b98a58', 'e2ba84', n=6)
    red, blu = tones('6e1c1c', 'a83430', 'da6450', 'f49c80', n=6), tones('1f3f6a', '3a6ea6', '6ea6d2', 'aed6ee', n=6)
    for y in range(16):
        for x in range(16):
            dx, dy = x - 10.0, y - 5.0; d = math.hypot(dx, dy)
            if d < 4.6:
                t = 3.4 - (dx + dy) * 0.42
                band = (x - y) % 6
                pal = red if band < 2 else wd if band < 4 else blu
                img.putpixel((x, y), pal[int(clamp(round(t), 0, 5))])
    for k in range(5): img.putpixel((6 - k // 1, 9 + k // 1), wd[3]); img.putpixel((5 - k if 5 - k > 0 else 0, 9 + k), wd[2])
    for x, y in ((1, 13), (2, 12), (3, 13), (3, 14), (2, 15), (1, 15), (0, 14)): img.putpixel((x, y), wd[4 if y < 14 else 2])
    img.putpixel((9, 3), rgb('ffffff', 220))
    return outline(img)


@pic('block/quiet_night_light')
def night_light():
    """The shade: oiled paper with holes pricked in it, and a brass foot."""
    img = new(16)
    warm_ = tones('a8682a', 'd4943e', 'f0bc62', 'fbdc92', 'fff2c4', n=9)
    for y in range(8):
        for x in range(8):
            t = 5.6 - abs(x - 3.5) * 0.55 - abs(y - 4.2) * 0.35 + (0.5 if x in (0, 7) else 0)
            if x in (0, 7) or y in (0, 7): t = 2.2
            img.putpixel((x, y), warm_[int(clamp(round(t), 0, 8))])
    star, moon_, fish = [(3, 1), (3, 2), (2, 3), (3, 3), (4, 3), (3, 4), (3, 5), (1, 3), (5, 3), (6, 6), (1, 6)], [(4, 1), (3, 2), (2, 3), (2, 4), (3, 5), (4, 6), (5, 6), (5, 1), (6, 3)], [(1, 3), (1, 5), (2, 4), (3, 3), (3, 4), (3, 5), (4, 3), (4, 4), (4, 5), (5, 4), (6, 1), (5, 2)]
    for k, holes in enumerate((star, moon_, fish)):
        for y in range(8):
            for x in range(8):
                img.putpixel(((8, 0, 8)[k] + x, (0, 8, 8)[k] + y), img.getpixel((x, y)) if k else img.getpixel((x, y)))
        for x, y in holes: img.putpixel(((8, 0, 8)[k] + x, (0, 8, 8)[k] + y), rgb('fffdf0'))
    br = tones('5a3a10', '9a6c22', 'd0a040', 'f4dc8c', n=7)
    for y in range(8):
        for x in range(8):
            t = 3.6 - (x + y) * 0.22 + (1.4 if x == 0 or y == 0 else 0)
            img.putpixel((x, y), br[int(clamp(round(t), 0, 6))])
    return img


@pic('block/quiet_cat_cushion')
def cushion():
    """Red velvet with a gold cord, and in the middle a hollow, just as large as a cat."""
    img = new(16)
    red = tones('4a1220', '741c2c', 'a02e3a', 'c64e50', 'e0807a', n=9)
    gold = tones('8a6420', 'c99a3e', 'f0d078', n=4)
    for y in range(12):
        for x in range(12):
            d = math.hypot((x - 5.5) / 6.0, (y - 5.5) / 6.0)
            t = 5.4 - 2.6 * clamp(1.0 - d) ** 0.8 - (x + y - 11) * 0.10 + (_smooth(x, y, 9, 2.4) - 0.5) * 1.4
            c = red[int(clamp(round(t), 0, 8))]
            if x in (0, 11) or y in (0, 11): c = gold[(x + y) % 3 + (1 if x + y < 11 else 0) if (x + y) % 3 + (1 if x + y < 11 else 0) < 4 else 3]
            img.putpixel((x, y), c)
    for y in range(4):
        for x in range(16):
            t = 5.0 - y * 1.1 + (_smooth(x, y, 10, 2.4) - 0.5) * 1.4
            img.putpixel((x, 12 + y), gold[(x + y) % 3] if y in (0, 3) else red[int(clamp(round(t), 0, 8))])
    paw = [(5, 5), (6, 5), (5, 6), (6, 6), (3, 4), (4, 2), (7, 2), (8, 4)]
    for x, y in paw: img.putpixel((x, y), gold[2])
    return img


@pic('particle/quiet_ripple')
def ripple():
    """A ring that runs out over a wall as over still water: thin, whole at first, and in pieces before it is gone."""
    out = []
    for k, r in enumerate((1.6, 3.1, 4.6, 6.0, 7.2)):
        img = new(16); px = img.load()
        for y in range(16):
            for x in range(16):
                dx, dy = x - 7.5, y - 7.5; far = math.hypot(dx, dy); a = math.atan2(dy, dx)
                if abs(far - r) < 0.62 and (k < 2 or math.sin(a * (3 + k) + k * 1.3) > -1.15 + 0.42 * (k - 1)):
                    px[x, y] = (255, 255, 255, (255, 255, 235, 205, 170)[k])
                elif k in (2, 3) and abs(far - (r - 2.4)) < 0.5 and math.sin(a * 4 + k) > 0.1:
                    px[x, y] = (255, 255, 255, 90)
        out.append(img)
    return out


@pic('particle/quiet_spot')
def spots():
    p = {'x': rgb('ffffff')}
    return [rows("""
...x....
...x....
.xxxxx..
..xxx...
..xxx...
.xx.xx..
.x...x..
........""", p), rows("""
..xxx...
.xx.....
xx......
xx......
xx....x.
.xx..xx.
..xxxx..
........""", p), rows("""
........
x..xxx..
xxxxx.x.
.xxxxxxx
xxxxxxx.
x..xxx..
........
........""", p)]


@pic('entity/quiet/band')
def band():
    """A pair of braces, striped, as grandfathers wear them."""
    img = new(16, 3)
    for x in range(16):
        for y, c in enumerate(('cf5a4e', 'f4ead2', 'a83234')):
            img.putpixel((x, y), blend(rgb(c), rgb('3a1418'), 0.18 * (x % 3 == 0)))
    return img


@pic('block/quiet_cap')
def cap_cloth():
    """Two cloths beside one another, for things that are worn on the head: striped flannel, and dark silk with shut eyes on it."""
    img = new(16)
    cream, blue = tones('b0a284', 'd8ccae', 'f4ead2', n=4), tones('33486e', '5474a6', '86a6cc', n=4)
    for y in range(8):
        for x in range(16):
            pal = cream if y // 2 % 2 == 0 else blue
            img.putpixel((x, y), pal[int(clamp(round(1.6 + (_smooth(x, y, 12, 2) - 0.5) * 2.0), 0, 3))])
    silk = tones('1a1530', '2a2248', '3e3464', '5a4e88', n=6)
    for y in range(8, 16):
        for x in range(16):
            img.putpixel((x, y), silk[int(clamp(round(3.4 - (y - 8) * 0.34 + (_smooth(x, y, 13, 3) - 0.5) * 1.6), 0, 5))])
    gold = rgb('ecca78')
    for x, y in ((1, 11), (2, 12), (3, 12), (4, 12), (5, 11), (10, 11), (11, 12), (12, 12), (13, 12), (14, 11), (2, 14), (4, 14), (11, 14), (13, 14)):
        img.putpixel((x, y), gold)
    return img


@pic('misc/quiet_tab')
def tab():
    """What the deeds of the chapter hang on: night-blue linen, quilted in lozenges, with a star sewn on here and there."""
    pal = tones('141832', '1c2244', '262f5a', '334072', '46558c', n=8)
    img = new(32)
    for y in range(32):
        for x in range(32):
            a, b = (x + y) % 16, (x - y) % 16
            seam = a == 0 or b == 0
            hill = min(min(a, 16 - a), min(b, 16 - b)) / 8.0
            t = 2.0 + hill * 2.6 - (1.8 if seam else 0) + (0.6 if (x + y * 2) % 4 == 0 else 0)
            img.putpixel((x, y), pal[int(clamp(round(t), 0, 7))])
    for cx, cy, big in ((8, 0, 1), (24, 16, 1), (0, 24, 0), (16, 8, 0)):
        for dx, dy in ((0, 0),) + (((1, 0), (-1, 0), (0, 1), (0, -1)) if big else ()):
            img.putpixel(((cx + dx) % 32, (cy + dy) % 32), rgb('ecdca0' if (dx, dy) == (0, 0) else 'a89a72'))
    return img


@pic('item/quiet_folding_chair')
def folding_chair():
    """The same chair, laid flat: the back with its moon, the seat folded up against it, a strap to carry it by."""
    img = new(16)
    for y in range(1, 15):
        for x in range(4, 12):
            edge = x in (4, 11) or y in (1, 14)
            img.putpixel((x, y), WOOD[int(clamp(round((6.4 if edge else 4.6) - (x - 4) * 0.16 - (y - 1) * 0.10 + (_smooth(x, y, 71, 2.4) - 0.5) * 1.4), 0, 8))])
    for x, y in ((7, 3), (6, 4), (6, 5), (7, 6), (8, 6), (8, 3)): img.putpixel((x, y), WOOD[0])
    for x in range(5, 11): img.putpixel((x, 8), WOOD[1])
    for y in range(9, 14):
        for x in range(5, 11): img.putpixel((x, y), LINEN[6 if (x + y) % 5 else 7] if y < 13 else TICK[2])
    for x, y in ((12, 4), (13, 5), (13, 6), (13, 7), (13, 8), (13, 9), (13, 10), (12, 11)): img.putpixel((x, y), rgb('8a3a34' if y < 8 else '6d2b2a'))
    img.putpixel((12, 4), rgb('dfb948')); img.putpixel((12, 11), rgb('bf9128'))
    return outline(img)


# ================================================================== things that need a quiet night, and what becomes of them
SHELLY = tones('6b6486', '938cae', 'bcb4cc', 'ded8e2', 'f3efee', 'fffdf6', n=10)
RIM = ((0, 5, 11), (1, 4, 12), (2, 4, 12), (3, 3, 13), (4, 3, 13), (5, 3, 13), (6, 3, 13), (7, 3, 13), (8, 4, 12), (9, 4, 12), (10, 5, 11), (11, 5, 11), (12, 6, 10))
STARS_ = ((5, 4), (9, 3), (7, 6), (11, 7), (4, 8), (8, 9), (10, 11), (6, 11), (12, 9), (7, 13), (9, 14))


def _egg(paint):
    """The egg seen from the side, where it stands in its block: dot for dot what the model takes from it. paint(x, y, from the left edge, from the right, how high 0 to 1)."""
    img = new(16)
    for low, a, b in RIM:
        y = 15 - low
        for x in range(a, b):
            c = paint(x, y, x - a, b - 1 - x, low / 12.0)
            if c is not None:
                img.putpixel((x, y), c)
    return img


@pic('block/quiet_egg')
def egg_side():
    """Chalk with the night on it: specks as in the sky, and where two of them stand close there is a line between."""
    def f(x, y, l, r, up):
        t = 5.2 + (up - 0.45) * 3.4 - (1.4 if r == 0 else 0.5 if r == 1 else 0) + (0.7 if l == 1 else 0) + (_smooth(x, y, 91, 2.6) - 0.5) * 1.4
        return SHELLY[int(clamp(round(t), 0, 9))]
    img = _egg(f)
    dark, mid = rgb('39407c'), rgb('7f86bb')
    for x, y in STARS_:
        if img.getpixel((x, y))[3]: img.putpixel((x, y), dark)
    for x, y in ((6, 5), (10, 5), (5, 6), (9, 8), (9, 10), (11, 10), (7, 12), (4, 11)):
        if img.getpixel((x, y))[3]: img.putpixel((x, y), mid)
    return img


@pic('block/quiet_egg_top')
def egg_top():
    img = new(16)
    for y in range(3, 13):
        for x in range(3, 13):
            d = max(abs(x - 7.5), abs(y - 7.5))
            t = 9.0 - max(0.0, d - 1.5) * 0.9 + (_smooth(x, y, 92, 2.4) - 0.5) * 1.2
            img.putpixel((x, y), SHELLY[int(clamp(round(t), 0, 9))])
    for x, y in ((6, 6), (9, 8), (4, 9), (11, 5), (8, 11), (5, 4)): img.putpixel((x, y), rgb('39407c'))
    for x, y in ((8, 5), (10, 10), (3, 6)): img.putpixel((x, y), rgb('8f96c6'))
    return img


@pic('block/quiet_egg_shine')
def egg_shine():
    """What shines through it from within; and dark before the light, curled up, whoever is in there: a round head, a beak, a stub of a wing."""
    glow = tones('000000', '4a1c06', '8f3d0c', 'd9761e', 'ffb648', 'ffe09a', n=9)
    who = """
..##..
.####.
#####.
.#####
..####
.####.
..##..
"""
    rows_ = [r for r in who.strip().split(chr(10))]
    def f(x, y, l, r, up):
        d = math.hypot((x - 7.5) / 4.6, (y - 9.6) / 5.4)
        t = 9.4 * (1.0 - d) + 2.0
        i, j = x - 5, y - 7
        if 0 <= j < len(rows_) and 0 <= i < 6 and rows_[j][i] == '#': t *= 0.16
        return glow[int(clamp(round(t), 0, 8))]
    return _egg(f)


@pic('block/quiet_egg_shine_top')
def egg_shine_top():
    img = new(16)
    for y in range(3, 13):
        for x in range(3, 13):
            t = 1.0 - math.hypot(x - 7.5, y - 7.5) / 5.4
            img.putpixel((x, y), blend(rgb('120602'), rgb('c26a1c'), clamp(t)))
    return img


def _frost(k):
    """Ferns of ice: they come up from below, and each time a little farther, till it is all white but for a spot or two."""
    ice = {1: rgb('9cc0de'), 2: rgb('cfe5f4'), 3: rgb('f6fcff')}
    img, at = _egg(lambda x, y, l, r, up: (1, 1, 1, 255)), {}
    inside = lambda x, y: 0 <= x < 16 and 0 <= y < 16 and img.getpixel((x, y))[3] > 0
    def put(x, y, v):
        if inside(x, y): at[x, y] = max(at.get((x, y), 0), v)
    # each fern: a stem that leans, a twig to either side at every other dot, its tip bright
    ferns = (((5, 15), (0, -1), 5), ((8, 15), (0, -1), 6), ((10, 15), (0, -1), 4), ((3, 12), (1, -1), 4), ((12, 12), (-1, -1), 5), ((3, 9), (1, 0), 4), ((12, 8), (-1, 0), 4), ((6, 9), (0, -1), 5), ((10, 9), (0, -1), 5), ((8, 8), (0, -1), 5), ((4, 6), (1, -1), 3), ((11, 6), (-1, -1), 3))
    for n, ((x, y), (dx, dy), long) in enumerate(ferns[:(4, 8, 12)[k]]):
        for j in range(long):
            px_, py = x + dx * j, y + dy * j
            put(px_, py, 3 if j >= long - 2 else 2)
            if j % 2 == 1:
                for s_ in (-1, 1):
                    put(px_ + (s_ if dy else 0), py + (0 if dy and not dx else s_), 2 if j < long - 2 else 1)
    for low, a, b in RIM:
        y = 15 - low
        for x in range(a, b):
            if low <= (0, 2, 4)[k]: put(x, y, 1 + (_hash(x, y, 95) > 0.45) + (_hash(x, y, 96) > 0.8))
            elif k == 2 and _hash(x, y, 99) > 0.22: put(x, y, 1 + (_hash(x, y, 95) > 0.35))
    out = new(16)
    for (x, y), v in at.items(): out.putpixel((x, y), ice[min(3, v)])
    return out


@pic('block/quiet_egg_frost')
def egg_frost():
    return [_frost(0), _frost(1), _frost(2)]


@pic('block/quiet_egg_frost_top')
def egg_frost_top():
    out = []
    for k in range(3):
        img = new(16)
        for y in range(3, 13):
            for x in range(3, 13):
                d = max(abs(x - 7.5), abs(y - 7.5)); at = (4.0, 2.6, -1.0)[k]
                if d + (_smooth(x, y, 97, 1.7) - 0.5) * 1.6 > at: img.putpixel((x, y), rgb('dcedf8') if (x + y) % 3 else rgb('f7fcff'))
        out.append(img)
    return out


# ---- a flame, as it burns on the island: four beats of it, and below the same when it has all but gone out
@pic('entity/quiet/flame')
def flame():
    fire = tones('7a2a10', 'c9561a', 'f59a2c', 'ffcf62', 'fff0b4', 'fffdf0', n=10)
    cold = tones('1c2a6e', '3352a8', '5f8fd8', 'a7cdf2', 'e6f5ff', n=10)
    img = new(32, 32)
    for row, pal in ((0, fire), (1, cold)):
        for k in range(4):
            for y in range(16):
                v = 15 - y                                                  # from the wick up
                tall = 15.0 if k in (0, 2) else 14.0
                if v > tall: continue
                u = v / tall
                wide = 3.3 * (math.sin(min(1.0, u * 2.1 + 0.16) * math.pi / 2) if u < 0.4 else (1.0 - ((u - 0.4) / 0.6) ** 1.35))
                sway = (0.0, 0.55, 0.0, -0.55)[k] * u * u * 2.0
                for x in range(8):
                    d = abs(x - 3.5 - sway) / max(0.5, wide)
                    if d > 1.0: continue
                    t = 9.4 - d * d * 5.4 - u * 3.6
                    if u < 0.16: t = 1.2 + (1 - d) * 2.0                   # blue at the wick, or dark
                    c = pal[int(clamp(round(t), 0, 9))]
                    if u < 0.16 and row == 0: c = blend(rgb('38579f'), c, 0.35)
                    img.putpixel((k * 8 + x, row * 16 + y), c)
    return img


# ---- the candle that does not go out: its wax in grey, for the game dips it in its colour; silver wound about it; and a flame that stands still
@pic('block/quiet_unfading_wax')
def unfading_wax():
    wax = tones('7a7a7a', 'a4a4a4', 'c8c8c8', 'e4e4e4', 'ffffff', n=8)
    img = new(16)
    for y in range(6, 16):
        for x in range(2):
            t = 6.6 - (y - 8) * 0.42 - (1.2 if x == 1 else 0) if y >= 8 else 7.0
            img.putpixel((x, y), wax[int(clamp(round(t), 0, 7))])
    img.putpixel((0, 9), wax[7]); img.putpixel((1, 10), wax[7])            # (it has run a little)
    return img


@pic('block/quiet_unfading_silver')
def unfading_silver():
    img = new(16)
    for k, (x, y) in enumerate(((0, 13), (1, 12), (0, 11), (1, 10), (0, 9))):
        img.putpixel((x, y), SILVER[9 if k % 2 else 7])
    for x in range(2): img.putpixel((x, 15), SILVER[6]); img.putpixel((x, 14), SILVER[8])
    img.putpixel((0, 5), rgb('2a2436'))
    return img


STILL = """
...a....
..aba...
..aba...
.abcba..
.abcba..
.acdca..
.acdca..
..aca...
"""


@pic('block/quiet_still_flame')
def still_flame():
    pal = {'a': rgb('6f9be6', 200), 'b': rgb('b6d6ff'), 'c': rgb('eef7ff'), 'd': rgb('ffffff')}
    img = new(16)
    for y, r in enumerate(STILL.strip(chr(10)).split(chr(10))):
        for x, ch in enumerate(r):
            if ch != '.': img.putpixel((x, y), pal[ch])
    return img


@pic('item/quiet_unfading_candle')
def unfading_item():
    """Two pictures one over the other: the wax, and what is not wax."""
    wax = tones('5e5e5e', '8c8c8c', 'b4b4b4', 'd6d6d6', 'f0f0f0', 'ffffff', n=8)
    img = new(16)
    for y in range(7, 14):
        for x in range(6, 10):
            img.putpixel((x, y), wax[int(clamp(round(6.4 - (x - 6) * 1.2 - (y - 7) * 0.24 + (0.9 if y == 7 else 0)), 0, 7))])
    img.putpixel((5, 9), wax[5]); img.putpixel((5, 10), wax[4]); img.putpixel((10, 8), wax[2])
    return outline(img, rgb('2a2436', 255))


@pic('item/quiet_unfading_candle_flame')
def unfading_item_flame():
    img = new(16)
    pal = {'a': rgb('6f9be6'), 'b': rgb('b6d6ff'), 'c': rgb('eef7ff'), 'd': rgb('ffffff')}
    for y, r in enumerate(('...a.', '..ab.', '.abb.', '.acba', '.acca', '..aa.')):
        for x, ch in enumerate(r):
            if ch != '.': img.putpixel((5 + x, y), pal[ch])
    for k, (x, y) in enumerate(((6, 13), (7, 12), (8, 11), (9, 10), (6, 10), (7, 9), (8, 8))): img.putpixel((x, y), SILVER[8 if k % 2 else 9])
    for x in range(3, 13): img.putpixel((x, 14), SILVER[6 if x in (3, 12) else 8 if x < 9 else 7])
    for x in range(4, 12): img.putpixel((x, 15), SILVER[3])
    img.putpixel((12, 13), SILVER[7]); img.putpixel((13, 13), SILVER[5]); img.putpixel((13, 12), SILVER[7]); img.putpixel((12, 12), SILVER[3])
    return img


def main(names):
    n = 0
    for path, f in PICS.items():
        if names and not any(q in path for q in names):
            continue
        img = f()
        if isinstance(img, list):
            for i, one in enumerate(img):
                save(one, f'{path}_{i}.png'); n += 1
        else:
            save(img, path + '.png'); n += 1
    print(n, 'pictures of the quiet hour')


if __name__ == '__main__':
    main(sys.argv[1:])
