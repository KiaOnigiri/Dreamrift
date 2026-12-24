"""The pictures of the chapter of false awakenings: the coin and its two faces, the cloth a dream is made of, the signs sewn for a lucid moment,
what is wrong in the sky, and the small things in the air. Run after the other tex*.py: python3 tools/waking_tex.py [names]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageFilter
from px import rgb, save
from tone import M, tones, blend, at, step
from skin import _hash as _part


def _hash(x, y, seed):
    """A whole number that a spot always has."""
    return int(_part(x, y, seed) * 1000003) % 9973

PICS = {}


def pic(path):
    def keep(f):
        PICS[path] = f
        return f
    return keep


# old silver that has lain long under something: cool in the shade, warm where the light falls
SILVER = tones('14162a', '2c3050', '4e567e', '7c85aa', 'aab2cc', 'd2d6e2', 'f0f0ee', 'fffbe6')
GOLD = M['gold']

# ------------------------------------------------------------------ the coin
ROUND = [4, 8, 10, 10, 12, 12, 12, 12, 10, 10, 8, 4]
# heads: the sun of the waking world; tails: the moon. In a dream it falls on neither. A digit is a tone of the silver, '.' leaves the metal as it is
SUN = """
............
.....7......
..7..7..7...
...6....6...
.....77.....
.77.7888.77.
....7887.62.
.....776....
...6.22.6...
..6..7..26..
.....62.....
............"""
MOON = """
............
............
....777.....
...7862.....
..7862...7..
..782...787.
..7862...72.
..67862..2..
...667777...
....2666....
............
............"""


def face(motif):
    img = Image.new('RGBA', (12, 12), (0, 0, 0, 0))
    rows = motif.strip('\n').split('\n')
    for y in range(12):
        half = ROUND[y] // 2
        for x in range(6 - half, 6 + half):
            dx, dy = (x + 0.5 - 6) / 6.0, (y + 0.5 - 6) / 6.0
            r = math.hypot(dx, dy)
            light = -(dx * 0.55 + dy * 0.75)
            if x in (6 - half, 5 + half) or y in (0, 11) or r > 0.9:
                t = 5.7 + light * 1.9                                     # the raised border
            else:
                t = 4.45 + light * 0.75                                     # the field, a little sunk
            m = rows[y][x]
            img.putpixel((x, y), SILVER[int(m)] if m != '.' and r < 0.9 else SILVER[max(0, min(8, int(round(t))))])
    return img


@pic('entity/waking_coin')
def coin_faces():
    img = Image.new('RGBA', (32, 16), (0, 0, 0, 0))
    img.paste(face(SUN), (0, 0))
    img.paste(face(MOON), (12, 0))
    for y in range(16):
        img.putpixel((24, y), SILVER[6 if y < 5 else 5 if y < 9 else 4])
        img.putpixel((25, y), SILVER[3 if y < 5 else 2])
    return img


@pic('item/waking_coin')
def coin_item():
    """Half turned to one who looks at it and standing on its edge: the sun on its face, and behind it the ribbed rim."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    cx, cy, rx, ry, thick = 6.6, 8.0, 4.9, 6.4, 2.4
    def on(x, y, shift, grow=0.0):
        return ((x + 0.5 - cx - shift) / (rx + grow)) ** 2 + ((y + 0.5 - cy) / (ry + grow)) ** 2 <= 1.0
    body = set()
    for y in range(16):
        for x in range(16):
            if any(on(x, y, k * thick / 6) for k in range(7)):
                body.add((x, y))
    motif = {(6, 4): 7, (6, 5): 6, (6, 11): 6, (6, 10): 7, (3, 7): 7, (3, 8): 6, (9, 7): 6, (9, 8): 2, (4, 5): 6, (8, 5): 6, (4, 10): 6, (8, 10): 6, (8, 11): 2,
             (5, 6): 7, (6, 6): 8, (7, 6): 7, (5, 7): 8, (6, 7): 8, (7, 7): 7, (5, 8): 8, (6, 8): 7, (7, 8): 6, (5, 9): 7, (6, 9): 6, (7, 9): 2}
    for (x, y) in body:
        if on(x, y, 0):
            dx, dy = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
            light = -(dx * 0.5 + dy * 0.8)
            edge = not on(x, y, 0, -1.05)
            t = motif.get((x, y), 5.7 + light * 2.0 if edge else 4.35 + light * 0.8)
        else:
            t = (4 if y % 2 else 2) - (1 if y > 10 else 0) + (1 if y < 5 else 0)
        img.putpixel((x, y), SILVER[max(0, min(8, int(round(t))))])
    line = {}
    for (x, y) in body:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = (x + dx, y + dy)
            if q not in body and 0 <= q[0] < 16 and 0 <= q[1] < 16:
                line[q] = SILVER[2 if q[0] + q[1] < 13 else 1 if q[0] + q[1] < 21 else 0]
    for q, c in line.items():
        img.putpixel(q, c)
    return img


# ------------------------------------------------------------------ cloth
@pic('misc/waking_cloth')
def cloth():
    """The weave, to be laid over a picture: threads over and under, a tile of eight by eight crossings."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            over = (x // 2 + y // 2) % 2
            edge = (x % 2 == 1) if over else (y % 2 == 1)
            n = _hash(x // 2, y // 2, 5) % 5
            if edge:
                img.putpixel((x, y), (24, 14, 34, 74 + n * 5))
            else:
                img.putpixel((x, y), (255, 250, 236, 30 + n * 4) if over else (255, 250, 236, 12 + n * 3))
    return img


# ------------------------------------------------------------------ the sky, and the night in a window
@pic('environment/waking_moon')
def moon():
    n = 64
    img = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    seas = [(22, 20, 9, 0.9), (34, 15, 6, 0.7), (40, 26, 7, 0.8), (18, 34, 6, 0.6), (30, 38, 9, 0.55), (45, 40, 5, 0.6), (26, 50, 4, 0.5)]
    pits = [(14, 24, 2), (46, 18, 2), (36, 48, 3), (20, 46, 2), (50, 32, 2), (28, 28, 1), (41, 11, 1), (12, 38, 1)]
    ramp = tones('8f9ec4', 'a9b6d6', 'c3cee6', 'd9e1f0', 'e9eef7', 'f6f7f8', 'fffdf2')
    for y in range(n):
        for x in range(n):
            dx, dy = x + 0.5 - 32, y + 0.5 - 32
            r = math.hypot(dx, dy)
            if r > 29.2:
                continue
            t = 6.0 - (dx * 0.4 + dy * 0.62) / 29 * 1.5
            for sx, sy, sr, deep in seas:
                d = math.hypot(x + 0.5 - sx + (_hash(x // 3, y // 3, 3) % 3 - 1) * 0.9, y + 0.5 - sy)
                t -= max(0.0, min(1.0, (sr - d) / 3.2)) * 2.4 * deep
            for sx, sy, sr in pits:
                d = math.hypot(x + 0.5 - sx, y + 0.5 - sy)
                if d <= sr:
                    t -= 1.3 if dx + dy < (sx + sy - 64) + 0.5 else 0.2
                elif d <= sr + 1.1:
                    t += 0.9
            t -= max(0.0, (r - 23) / 6.2) * 0.9
            c = ramp[max(0, min(8, int(round(t))))]
            a = 255 if r < 28.2 else 150
            img.putpixel((x, y), c[:3] + (a,))
    return img


@pic('misc/waking_night')
def night():
    """What one sees through one window of a morning: hills, a thin moon, and more stars than there are."""
    n = 64
    sky = tones('0a0c22', '0f1434', '172048', '22305e', '324676', '48628e', '6c86a8')
    img = Image.new('RGBA', (n, n))
    for y in range(n):
        for x in range(n):
            t = y / 63 * 5.4 + (0.5 if (x + y) % 2 and (y * 5.4 / 63) % 1 > 0.55 else 0.0)
            img.putpixel((x, y), sky[max(0, min(8, int(t)))])
    for k in range(64):
        x, y = _hash(k, 7, 11) % 64, _hash(k, 3, 29) % 44
        b = _hash(k, 1, 17) % 10
        img.putpixel((x, y), (255, 250, 232, 255) if b < 2 else (190, 204, 236, 255) if b < 6 else (118, 136, 186, 255))
        if b == 0:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if 0 <= x + dx < 64 and 0 <= y + dy < 64:
                    img.putpixel((x + dx, y + dy), (112, 132, 186, 255))
    for y in range(64):
        for x in range(64):
            d, e = math.hypot(x + 0.5 - 45, y + 0.5 - 14), math.hypot(x + 0.5 - 48.6, y + 0.5 - 12.4)
            if d < 7.6 and e >= 7.0:
                img.putpixel((x, y), (255, 251, 226, 255) if d < 6.6 else (226, 224, 214, 255))
            elif 7.6 <= d < 9.4 and e >= 7.0:
                c = img.getpixel((x, y))
                img.putpixel((x, y), tuple(int(c[i] * 0.72 + (150, 166, 208)[i] * 0.28) for i in range(3)) + (255,))
    for x in range(64):
        far = 49 + 2.6 * math.sin(x * 0.11 + 1.0) + 1.3 * math.sin(x * 0.29)
        near = 55 + 2.2 * math.sin(x * 0.085 + 4.0) + 0.8 * math.sin(x * 0.4 + 1)
        fir = 4.2 * max(0.0, 1 - abs((x + 3) % 9 - 4) / 3.2) * (0.6 + (_hash(x // 9, 2, 5) % 5) / 8)
        for y in range(64):
            if y >= near - fir * (0.55 if x > 22 else 1.0):
                img.putpixel((x, y), (9, 13, 28, 255) if y < near + 2 else (7, 10, 22, 255))
            elif y >= far:
                img.putpixel((x, y), (22, 32, 60, 255) if y > far + 1 else (30, 42, 74, 255))
    # one light, far off, in a house that stands where one's own does
    for x, y, c in ((13, 53, (255, 206, 110, 255)), (14, 53, (255, 232, 160, 255)), (13, 54, (220, 148, 66, 255)), (14, 54, (255, 206, 110, 255))):
        img.putpixel((x, y), c)
    return img


# ------------------------------------------------------------------ shadows
@pic('misc/waking_shade')
def shade():
    return Image.new('RGBA', (8, 8), (255, 255, 255, 255))


@pic('misc/waking_shadow')
def man():
    """The shadow of a man who stands with his hands at his sides and his head a little to one side. Feet below."""
    w, h, k = 32, 64, 8
    from PIL import ImageDraw
    big = Image.new('L', (w * k, h * k), 0)
    d = ImageDraw.Draw(big)
    def curve(pts, steps=10):
        """A closed smooth line through the points."""
        out, n = [], len(pts)
        for i in range(n):
            p0, p1, p2, p3 = pts[i - 1], pts[i], pts[(i + 1) % n], pts[(i + 2) % n]
            for s_ in range(steps):
                t = s_ / steps
                out.append(tuple(0.5 * (2 * p1[j] + (p2[j] - p0[j]) * t + (2 * p0[j] - 5 * p1[j] + 4 * p2[j] - p3[j]) * t * t + (3 * p1[j] - p0[j] - 3 * p2[j] + p3[j]) * t ** 3) * k for j in (0, 1)))
        d.polygon(out, fill=255)
    # the head, tilted, and the neck under it
    curve([(15.4, 1.6), (18.4, 1.4), (20.4, 3.4), (20.6, 6.4), (19.2, 9.2), (17.0, 10.6), (14.8, 9.4), (13.4, 6.6), (13.6, 3.4)])
    curve([(14.8, 8.0), (18.4, 8.0), (18.2, 12.6), (20.0, 14.6), (12.4, 14.6), (14.4, 12.6)])
    # shoulders that slope, the sides, the hips
    curve([(12.6, 13.4), (16.2, 12.8), (20.2, 13.4), (23.4, 15.4), (23.8, 19.0), (22.4, 25.0), (22.0, 30.0), (22.8, 36.0), (22.2, 40.0), (10.4, 40.0), (9.8, 36.0), (10.6, 30.0), (10.2, 25.0), (8.8, 19.0), (9.2, 15.4)])
    # the arms, a finger's breadth from the sides, and the hands
    curve([(9.6, 15.2), (7.4, 17.2), (6.2, 22.0), (5.4, 28.0), (4.6, 34.0), (4.4, 37.6), (5.4, 39.8), (6.8, 39.2), (7.4, 36.6), (7.6, 33.0), (8.6, 27.4), (9.6, 21.0)])
    curve([(23.0, 15.2), (25.2, 17.2), (26.4, 22.0), (27.0, 28.0), (27.8, 34.0), (28.2, 37.4), (27.4, 40.0), (25.8, 39.6), (25.2, 36.8), (25.0, 33.0), (24.0, 27.4), (23.0, 21.0)])
    # the legs and the shoes
    curve([(10.2, 38.0), (16.4, 38.0), (16.0, 44.0), (15.0, 50.0), (14.6, 56.0), (14.2, 60.4), (14.4, 62.8), (9.0, 63.0), (9.4, 61.0), (10.8, 59.4), (10.4, 53.0), (10.0, 46.0)])
    curve([(16.4, 38.0), (22.4, 38.0), (22.8, 46.0), (22.6, 53.0), (22.4, 59.4), (24.0, 61.2), (24.2, 63.0), (18.8, 62.8), (18.8, 60.4), (18.2, 56.0), (17.8, 50.0), (17.0, 44.0)])
    small = big.resize((w, h), Image.BOX)
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    for y in range(h):
        for x in range(w):
            a = small.getpixel((x, y))
            # an edge of one half tone, as the game draws its own round shadow; the further from the feet the thinner
            step = 1.0 if a > 170 else 0.5 if a > 70 else 0.0
            if step:
                img.putpixel((x, y), (10, 8, 20, int(255 * step * (0.64 + 0.36 * y / 63))))
    return img


# ------------------------------------------------------------------ signs, sewn
THREAD = {'w': tones('6a5a48', '9c8a70', 'cbbd9e', 'ece2c8', 'fffaf0'), 'g': tones('6a3c08', 'a5670f', 'd99a26', 'f5c752', 'fff0b0'), 'r': tones('4c0a1c', '861a2a', 'c03a38', 'ea6a50', 'ffc0a0'),
          'b': tones('162a5c', '2c5096', '4c82c8', '86b8ec', 'd8f0fe'), 'v': tones('2e1c58', '55389a', '8660cc', 'b896ea', 'ecdcfa'), 'l': tones('123a24', '246a38', '46a04a', '8acc64', 'dcf6b0')}
SIGNS = [
    # eye: look at it
    """
    ..........
    ..........
    ...wwww...
    .wwwbbwww.
    wwwb..bwww
    wwwb..bwww
    .wwwbbwww.
    ...wwww...
    ..........
    ..........""",
    # flame: carry it
    """
    ....g.....
    ....gg....
    ...ggg....
    ...gggg.g.
    ..ggrggg..
    ..grrrgg..
    ..grwrrg..
    ..grwwrg..
    ...rwwr...
    ....rr....""",
    # heart: to here
    """
    ..........
    .rrr..rrr.
    rrwrrrrrrr
    rwwrrrrrrr
    rrrrrrrrrr
    .rrrrrrrr.
    ..rrrrrr..
    ...rrrr...
    ....rr....
    ..........""",
    # back: the way one came
    """
    ..g.......
    .gg.......
    gggggggg..
    ggggggggg.
    .gg....ggg
    ..g.....gg
    ........gg
    .......ggg
    ..ggggggg.
    ..gggggg..""",
    # fall: let go
    """
    ....ww....
    ....ww....
    ....ww....
    .b..ww..b.
    ....ww....
    .w..ww..w.
    .wwwwwwww.
    ..wwwwww..
    b..wwww..b
    ....ww....""",
    # bell: strike it
    """
    ....gg....
    ...gggg...
    ..gwgggg..
    ..gwgggg..
    ..gwgggg..
    ..gwgggg..
    .gggggggg.
    gggggggggg
    ....rr....
    ....rr....""",
    # stand: till the last stroke
    """
    ..wwwwww..
    .ww.bb.ww.
    ww..bb..ww
    w...bb...w
    w...bbbb.w
    w...bbbb.w
    w........w
    ww......ww
    .ww....ww.
    ..wwwwww..""",
    # sheathe: put the blade away
    """
    ........ww
    .......www
    ......www.
    .....www..
    .g..www...
    .gggww....
    ..ggg.....
    ..rggg....
    .rr..g....
    rr........""",
    # still: do not pull
    """
    ..........
    ...bbbb...
    .bb....bb.
    b..bbbb..b
    b.b.ww.b.b
    b.b.ww.b.b
    b..bbbb..b
    .bb....bb.
    ...bbbb...
    ..........""",
    # shadow: the one that casts none
    """
    ...www....
    ...www....
    ...www....
    ..wwwww...
    .w.www.w..
    ...www....
    ...w.w....
    ...w.w....
    ..........
    vvv.vvv.vv""",
    # door: this one lies
    """
    ..gggggg..
    ..grrrrg..
    ..grrrrg..
    ..grrrrg..
    ..grrgrg..
    ..grrrrg..
    ..grrrrg..
    ..grrrrg..
    ..gggggg..
    ..........""",
    # coat: it is only a thing
    """
    ....gg....
    ...g..g...
    ......g...
    .....g....
    ..vvvvvv..
    .vvvvvvvv.
    vvvvvvvvvv
    v.vvvvvv.v
    ..vvvvvv..
    ..vvvvvv..""",
    # return: what was forgotten
    """
    ..........
    ..llllll..
    .ll....ll.
    .l......l.
    .l...l....
    ....ll....
    ...lllllll
    ....ll....
    .....l....
    ..........""",
    # knot
    """
    ..........
    .gg....gg.
    g..g..g..g
    g...gg...g
    .g..gg..g.
    ..gggggg..
    ....gg....
    ...g..g...
    ..g....g..
    .g......g.""",
    # hand
    """
    ..w.w.w...
    ..w.w.w.w.
    ..w.w.w.w.
    ..w.w.w.w.
    ..wwwwwww.
    w.wwwwwww.
    wwwwwwwww.
    .wwwwwwww.
    ..wwwwww..
    ...wwww...""",
    # moon
    """
    ...wwww...
    ..www.....
    .www......
    .ww.......
    .ww.......
    .ww.......
    .www......
    ..www...w.
    ...wwwww..
    ..........""",
]


@pic('misc/waking_signs')
def signs():
    """Each a small round patch of dark cloth, hemmed with gold, with a figure in cross-stitch: a stitch is two dots by two, light where the upper thread lies."""
    img = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
    cloth_ramp = tones('120c26', '1d1538', '2b204e', '3b2e66', '4e3f80')
    for n, rows in enumerate(SIGNS):
        ox, oy = (n % 4) * 32, (n // 4) * 32
        fig = [r.strip() for r in rows.strip('\n').split('\n')]
        assert len(fig) == 10 and all(len(r) == 10 for r in fig), (n, [len(r) for r in fig])
        for cy in range(16):
            for cx in range(16):
                r = math.hypot(cx - 7.5, cy - 7.5)
                if r > 7.9:
                    continue
                hem = r > 6.75
                inside = 3 <= cx < 13 and 3 <= cy < 13
                ch = fig[cy - 3][cx - 3] if inside else '.'
                for dy in range(2):
                    for dx in range(2):
                        p = (ox + cx * 2 + dx, oy + cy * 2 + dy)
                        lit = dx == dy
                        light = 1 if (cx + cy) < 13 else 0
                        if hem:
                            if (int(math.degrees(math.atan2(cy - 7.5, cx - 7.5)) + 360) // 15) % 2:
                                img.putpixel(p, THREAD['g'][(6 if lit else 4) + light])
                            else:
                                img.putpixel(p, cloth_ramp[2 if lit else 1])
                        elif ch != '.':
                            img.putpixel(p, THREAD[ch][(7 if lit else 4) + (light if not lit else 0)])
                        else:
                            img.putpixel(p, cloth_ramp[(4 if lit else 3) if (cx * 2 + dx + cy * 2 + dy) % 4 < 2 else 3 if lit else 2])
    return img


@pic('misc/waking_rim')
def rim():
    """What the rim of one's sight pales to while a dream stands still: thin at first, and in the corners almost white, with threads in it."""
    n = 256
    img = Image.new('RGBA', (n, n))
    for y in range(n):
        for x in range(n):
            dx, dy = abs(x + 0.5 - 128) / 128, abs(y + 0.5 - 128) / 128
            r = (dx ** 3.2 + dy ** 3.2) ** (1 / 3.2)
            a = max(0.0, (r - 0.62) / 0.42)
            weave = 0.93 + 0.07 * (1 if (x // 2 + y // 2) % 2 else -1)
            img.putpixel((x, y), (214, 222, 246, int(min(1.0, a * a * 0.85) * 205 * weave)))
    return img


# ------------------------------------------------------------------ in the air
def small(rows, pal):
    rows = rows.strip('\n').split('\n')
    img = Image.new('RGBA', (8, 8), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.':
                img.putpixel((x, y), pal[ch])
    return img


STITCH = {'a': rgb('fff6cc'), 'b': rgb('f6cf62'), 'c': rgb('c98a22'), 'd': rgb('6b3f10', 210)}


@pic('particle/waking_stitch_0')
def stitch0():
    return small("""
........
.ab...ab
.bbb.bbc
..bbbbc.
...abc..
..bbbbc.
.bbcdbbc
.cc...cc""", STITCH)


@pic('particle/waking_stitch_1')
def stitch1():
    return small("""
........
......ab
.....abc
....abc.
...abc..
..abc...
.abc....
.cc.....""", STITCH)


LEAF = {'a': (255, 255, 255, 255), 'b': (222, 222, 222, 255), 'c': (182, 182, 182, 255), 'd': (138, 138, 138, 255)}


@pic('particle/waking_leaf_0')
def leaf0():
    return small("""
........
.....ab.
...aabb.
..aabcb.
..abcbb.
..bcbb..
.cbb....
.d......""", LEAF)


@pic('particle/waking_leaf_1')
def leaf1():
    return small("""
........
..ab....
.aabb...
.abcbb..
..bbcbb.
...bbcb.
....bbc.
.......d""", LEAF)


@pic('particle/waking_leaf_2')
def leaf2():
    return small("""
........
........
..aaab..
.aabbbb.
dcccbbbb
.bbbbcc.
..bbcc..
........""", LEAF)


if __name__ == '__main__':
    only = sys.argv[1:]
    for path, f in PICS.items():
        if not only or path.split('/')[-1] in only:
            save(f(), path + '.png')
    print('waking:', len(PICS) if not only else only, 'pictures')
