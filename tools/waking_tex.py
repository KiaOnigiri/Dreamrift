"""The pictures of the chapter of false awakenings: the coin and its two faces, the cloth a dream is made of, the signs sewn for a lucid moment,
what is wrong in the sky, and the small things in the air. Run after the other tex*.py: python3 tools/waking_tex.py [names]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageFilter
from even import strokes
from px import rgb, save
from tone import M, tones, blend, at, step
from skin import _hash as _part, _smooth


def _hash(x, y, seed):
    """A whole number that a spot always has."""
    return int(_part(x, y, seed) * 1000003) % 9973

PICS = {}


def pic(path):
    def keep(f):
        PICS[path] = f
        return f
    return keep


def clumps(x, y, seed, cell=3.0, low=0.36, high=0.64):
    """-1, 0 or 1: which clump a spot lies in."""
    v = _smooth(x, y, seed, cell)
    return -1 if v < low else 1 if v > high else 0


# old silver that has lain long under something: cool in the shade, warm where the light falls
SILVER = tones('14162a', '2c3050', '4e567e', '7c85aa', 'aab2cc', 'd2d6e2', 'f0f0ee', 'fffbe6')
GOLD = M['gold']

# ------------------------------------------------------------------ the coin
ROUND = [4, 8, 10, 10, 12, 12, 12, 12, 10, 10, 8, 4]
# heads: the sun of the waking world; tails: the moon. In a dream it falls on neither. A digit is a tone of the silver, '.' leaves the metal as it is
SUN = """
............
............
.....77.....
...7....7...
.....87.....
..7.8887.6..
..7.8877.6..
.....77.....
...6....6...
.....66.....
............
............"""
MOON = """
............
............
....777.....
...887......
..887...7...
..887..787..
..887...7...
..7887......
...7877.76..
....7776....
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
                t = 3.05 + light * 0.85                                     # the field, sunk and tarnished: what is struck on it stands out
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
    """Half turned to one who looks at it and standing on its edge: the sun on its face, and behind it a little of the ribbed rim."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    cx, cy, rx, ry, thick = 6.9, 8.0, 5.1, 6.1, 1.5
    def on(x, y, shift, grow=0.0):
        return ((x + 0.5 - cx - shift) / (rx + grow)) ** 2 + ((y + 0.5 - cy) / (ry + grow)) ** 2 <= 1.0
    body = set()
    for y in range(16):
        for x in range(16):
            if any(on(x, y, k * thick / 6) for k in range(7)):
                body.add((x, y))
    sun = ('...7...',
           '.7.7.6.',
           '..888..',
           '7788876',
           '..887..',
           '.6.7.6.',
           '...6...')
    motif = {(3 + i, 4 + j): int(c) for j, row in enumerate(sun) for i, c in enumerate(row) if c != '.'}
    for (x, y) in body:
        if on(x, y, 0):
            dx, dy = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
            light = -(dx * 0.5 + dy * 0.8)
            edge = not on(x, y, 0, -1.05)
            t = motif.get((x, y), 5.7 + light * 2.0 if edge else 2.7 + light * 0.9)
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


@pic('misc/waking_tab')
def tab():
    """What the deeds are pinned to: a quilt of dusky linen, a patch to a tile, sewn to its neighbours with a red thread along two of its sides."""
    linen = tones('1b1a30', '24243f', '2e2f4e', '393b5e', '46496f')
    thread = tones('3a1626', '5c2032', '7c3040', '99484f')
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            over = (x + y) % 2
            t = 3.0 + (0.7 if over else 0.0) + (_hash(x // 2, y, 41) % 3 - 1) * 0.35
            # the patch swells a little in the middle and sinks to its seams
            t += 1.5 * (1 - max(abs(x - 7) / 8.0, abs(y - 7) / 8.0) ** 2)
            if x == 15 or y == 15:
                t = 1.0
            elif x == 14 or y == 14:
                t -= 1.1
            elif x == 0 or y == 0:
                t += 0.6
            img.putpixel((x, y), linen[max(0, min(8, int(round(t))))])
    for k in range(16):
        # three dots of thread, two of cloth, and none where four patches meet
        if k % 5 in (1, 2, 3) and k < 15:
            c = thread[(5, 7, 4)[k % 5 - 1]]
            img.putpixel((15, k), c)
            img.putpixel((k, 15), c)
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


@pic('misc/waking_deep')
def deep():
    """What one sees through one window of a morning: water, up to over the roof. Light comes down through it aslant, weed stands, and something very large goes by far off and is in no hurry."""
    n = 64
    sea = tones('04101f', '06203a', '0b3558', '124f78', '1f7196', '3d99b4', '7cc6cf', 'c4ecdf')
    img = Image.new('RGBA', (n, n))
    for y in range(n):
        for x in range(n):
            t = 6.3 - y / 63 * 5.3 + 0.35 * math.sin(x * 0.12 + y * 0.03)
            # shafts of light, wider and fainter the deeper they reach
            for at_, lean, wide, g in ((6, 0.34, 3.4, 1.0), (19, 0.3, 2.2, 0.7), (33, 0.26, 4.2, 1.1), (50, 0.22, 2.6, 0.8)):
                mid = at_ + y * lean
                w = wide * (1 + y / 40)
                t += max(0.0, 1 - abs(x - mid) / w) * g * max(0.0, 1 - y / 54) * 1.25
            dither = 0.35 if (x + y) % 2 and (t % 1) > 0.8 else 0.0
            img.putpixel((x, y), sea[max(0, min(8, int(t + dither)))])
    # far off: a whale, only a darker blue than the blue it swims in
    from PIL import ImageDraw
    def shape(*lines, k=8):
        """Closed smooth lines, drawn large and brought down: what is more than half covered is a pixel of the shape."""
        big = Image.new('L', (n * k, n * k), 0)
        for pts in lines:
            out, m = [], len(pts)
            for i in range(m):
                p0, p1, p2, p3 = pts[i - 1], pts[i], pts[(i + 1) % m], pts[(i + 2) % m]
                for s_ in range(12):
                    u = s_ / 12
                    out.append(tuple(0.5 * (2 * p1[j] + (p2[j] - p0[j]) * u + (2 * p0[j] - 5 * p1[j] + 4 * p2[j] - p3[j]) * u * u + (3 * p1[j] - p0[j] - 3 * p2[j] + p3[j]) * u ** 3) * k for j in (0, 1)))
            ImageDraw.Draw(big).polygon(out, fill=255)
        return big.resize((n, n), Image.BOX)
    body = shape([(57.4, 29.4), (56.6, 25.4), (52.6, 22.4), (45.0, 21.0), (36.0, 21.2), (28.0, 22.8), (20.6, 24.6), (14.4, 22.6), (12.6, 23.8), (16.6, 27.4), (22.6, 29.6), (29.0, 31.8), (36.0, 34.0), (44.0, 35.2), (51.4, 34.6), (56.0, 32.6)],
                 [(13.6, 24.6), (9.6, 22.2), (5.4, 21.6), (3.6, 19.6), (6.6, 17.8), (11.0, 18.8), (13.6, 21.2), (15.2, 18.4), (18.8, 15.8), (22.0, 15.8), (21.6, 18.4), (18.6, 21.4), (15.8, 24.4)],
                 [(27.4, 23.4), (25.0, 21.4), (24.0, 21.8), (24.6, 24.2)])
    belly = shape([(57.2, 30.2), (50.0, 31.0), (43.0, 31.0), (35.0, 30.4), (28.0, 29.4), (28.0, 31.8), (35.0, 34.2), (43.0, 35.6), (51.0, 35.0), (56.4, 32.8)])
    arm = shape([(46.0, 32.0), (44.6, 35.4), (41.0, 39.4), (37.0, 41.6), (37.0, 39.6), (39.8, 35.6), (41.6, 31.8)])
    def into(x, y, to, k):
        c = img.getpixel((x, y))
        img.putpixel((x, y), tuple(int(c[i] * (1 - k) + to[i] * k) for i in range(3)) + (255,))
    for y in range(n):
        for x in range(n):
            if arm.getpixel((x, y)) > 127:
                into(x, y, (8, 46, 76), 0.86)
            elif body.getpixel((x, y)) > 127:
                if belly.getpixel((x, y)) > 127:
                    into(x, y, (36, 104, 140) if (x + 2 * y) % 5 else (24, 82, 118), 0.8)
                else:
                    into(x, y, (14, 62, 98) if y > 24 or body.getpixel((x, y - 1)) > 127 else (26, 84, 120), 0.86)
    img.putpixel((52, 28), rgb('a9dcd6'))            # it has seen the window, too
    img.putpixel((53, 28), rgb('07283f'))
    # a few small ones, nearer, all going one way
    for x, y in ((9, 36), (13, 34), (14, 39), (18, 37), (21, 41), (24, 36)):
        for dx, dy, c in ((0, 0, '8ed0d2'), (1, 0, 'b6e6da'), (2, 0, '5fa9b8'), (-1, -1, '4d93a8'), (-1, 1, '3f8098')):
            if 0 <= x + dx < 64:
                img.putpixel((x + dx, y + dy), rgb(c))
    # the bottom, and what grows on it
    for x in range(64):
        floor = 58 + 1.6 * math.sin(x * 0.13 + 2) + 0.9 * math.sin(x * 0.37)
        for y in range(64):
            if y >= floor:
                img.putpixel((x, y), rgb('071a2c') if y < floor + 1.2 else rgb('040f1c'))
    # ribbons of weed, each with leaves that hang to both sides of it, all drawn one way by the same slow water
    for foot, high, lean, dark, lit in ((3, 25, 1.1, '062833', '0c4048'), (13, 15, 0.9, '0a3344', '125460'), (29, 11, 0.8, '0a3344', '125460'), (46, 17, 0.9, '0a3344', '125460'), (53, 31, 1.2, '062833', '0c4048'), (60, 20, 1.0, '062833', '0c4048')):
        stem = [(foot + 2.0 * math.sin(k * 0.2 + foot) * (k / high) + lean * (k / 9) ** 1.5, 60 - k) for k in range(high)]
        for k in range(4, high - 1, 4):
            x, y = stem[k]
            side = 1 if (k // 4 + foot) % 2 else -1
            blade = ((1, 0, 0), (1, -1, 0), (2, -1, 0), (2, -2, 1), (3, -2, 0), (3, -3, 1), (4, -4, 1))      # it rises beside the stem and its end stands off
            for dx, dy, on in blade[:7 if k < high * 0.75 else 4]:
                px, py = int(round(x)) + side * dx, y + dy
                if 0 <= px < n and 0 <= py < n:
                    img.putpixel((px, py), rgb(lit if on else dark))
        for k, (x, y) in enumerate(stem):
            if 0 <= int(round(x)) < n:
                img.putpixel((int(round(x)), y), rgb(dark if k % 4 else lit))
    # bubbles, from nowhere
    for x, y in ((28, 53), (29, 48), (27, 43), (29, 38), (28, 16), (29, 9)):
        img.putpixel((x, y), rgb('b6e6da'))
        img.putpixel((x + 1, y), rgb('5fa9b8'))
    return img


@pic('misc/waking_print')
def wet_foot():
    """One bare wet foot, the left, seen from above, its toes away from one: darker than the boards it was set on, with a little light at one edge."""
    rows = """
...3.2..
2.33.22.
22.....2
.2222...
.333332.
.333333.
.233333.
..23333.
...2333.
...2332.
...2332.
..23332.
..33333.
..33333.
..23332.
...222..""".strip('\n').split('\n')
    img = Image.new('RGBA', (8, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.':
                rim = x + 1 < 8 and r[x + 1] == '.'
                img.putpixel((x, y), (150, 182, 214, 120) if rim and ch == '2' else (18, 26, 44, 118 if ch == '2' else 156))
    return img


@pic('misc/waking_drop')
def drop():
    """A drop of water that has not fallen."""
    return small("""
...a....
...bb...
..abc...
..bbcc..
.abbccd.
.bacccd.
.bbccdd.
..cddd..""", {'a': rgb('f4fdff'), 'b': rgb('a8dcf4'), 'c': rgb('5aa6dc'), 'd': rgb('2f6cb4')})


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
    """Each a small round patch of dark cloth, sixteen texels wide, hemmed with gold, with a figure sewn on it."""
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    dark, gold = [rgb(c) for c in ('1d1538', '2b204e', '352860')], [rgb(c) for c in ('a5670f', 'e0a42c', 'f8d468')]
    two = {'w': ('cdbf9f', 'f4ead0'), 'g': ('dc9c28', 'f8d468'), 'r': ('b83434', 'e8604a'), 'b': ('4c82c8', '8cc0f0'), 'v': ('8660cc', 'b896ea'), 'l': ('46a04a', '8acc64')}
    for n, rows in enumerate(SIGNS):
        ox, oy = (n % 4) * 16, (n // 4) * 16
        fig = [r.strip() for r in rows.strip('\n').split('\n')]
        assert len(fig) == 10 and all(len(r) == 10 for r in fig), (n, [len(r) for r in fig])
        for y in range(16):
            for x in range(16):
                r = math.hypot(x - 7.5, y - 7.5)
                if r > 7.9: continue
                ch = fig[y - 3][x - 3] if 3 <= x < 13 and 3 <= y < 13 else '.'
                if r > 6.75: c = gold[2 if x + y < 12 else 1 if x + y < 20 else 0]
                elif ch != '.': c = rgb(two[ch][1 if x + y < 15 else 0])
                else: c = dark[1 + clumps(x, y, 3 + n, 3.0)]
                img.putpixel((ox + x, oy + y), c)
    return img


@pic('misc/waking_rim')
def rim():
    """What the rim of one's sight pales to while a dream stands still: in four steps, their borders ragged, as frost is round the eyes of whoever sinks in snow."""
    n = 96
    img = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    for y in range(n):
        for x in range(n):
            dx, dy = abs(x + 0.5 - n / 2) / (n / 2), abs(y + 0.5 - n / 2) / (n / 2)
            r = (dx ** 3.2 + dy ** 3.2) ** (1 / 3.2) + (_smooth(x, y, 9, 3.0) - 0.5) * 0.16
            k = 0 if r < 0.78 else 1 if r < 0.88 else 2 if r < 0.96 else 3 if r < 1.05 else 4
            if k: img.putpixel((x, y), (214, 222, 246, (0, 46, 92, 138, 184)[k]))
    return img


# ------------------------------------------------------------------ the second face
# unglazed clay that has been handled: warm on the side the light falls on; the other half is of another day, cooler, and sewn on
CLAY = tones('2a1522', '4c2a34', '7a4a4a', 'a87664', 'cc9f82', 'e4c4a2', 'f3dfc2', 'fbf0dc', 'fffaf0')
MASK = """
................
.....122221.....
....14677631....
...1467887631...
..R1578877531R..
.Rr1577877531rR.
.r.15kk78kk41.r.
...14kk78kk31...
...1567787531...
...1467866431...
....14577531....
....13mmmm31....
.....146531.....
.....123321.....
......1111......
................"""


@pic('item/waking_face')
def mask():
    """A face with nobody behind it: two halves that do not quite agree, a golden seam where they meet, and the ribbons it is tied on by."""
    rows = MASK.strip('\n').split('\n')
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    red = tones('2c0a18', '5e1526', '9c2a30', 'd05a48', 'f29a78')
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch == '.':
                continue
            if ch in 'Rr':
                img.putpixel((x, y), red[5 if ch == 'R' else 3])
            elif ch == 'k':
                # what is behind it is dark, and a little of the rim shows in the hole
                img.putpixel((x, y), rgb('1a0e1c') if y == 6 else rgb('32203a'))
            elif ch == 'm':
                img.putpixel((x, y), CLAY[2 if x in (7, 8) else 3])
            else:
                c = CLAY[int(ch)]
                if x >= 8:
                    c = blend(c, rgb('6f86c8'), 0.24 if ch != '1' else 0.12)
                img.putpixel((x, y), c)
    # cross-stitch down the middle: each stitch a light dot over a dark one
    for x, y, k in ((7, 2, 7), (8, 3, 5), (8, 5, 7), (7, 5, 4), (7, 9, 7), (8, 9, 5), (8, 10, 4), (7, 12, 6), (8, 13, 4)):
        img.putpixel((x, y), GOLD[k])
    return img


# ------------------------------------------------------------------ bare canvas: what is there where nobody looks
# (the colour of it is the colour of the distance as well: WakingEffects.WHITE. Whatever is drawn here has to come out as this on the whole, or its edges show from afar)
CANVAS = (244, 240, 232)
WEAVE = ((2, 3, 2, -2), (3, 2, 3, -1), (2, 3, 2, -2), (-2, -1, -2, -10))


def canvas_with(over):
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = WEAVE[y % 4][x % 4]
            c = tuple(max(0, min(255, v + d)) for v in CANVAS) + (255,)
            o = over(x, y)
            img.putpixel((x, y), blend(c, o[0], o[1]) if o else c)
    return img


@pic('block/waking_blank')
def canvas():
    return canvas_with(lambda x, y: None)


TACKS, DEEP = rgb('b9a988'), rgb('8d7a58')


@pic('block/waking_blank_drawn')
def canvas_drawn():
    """The outline of what is to come, in long running stitches, two of its corners tacked with a cross, and one thread laid across to be followed later."""
    def over(x, y):
        if (x, y) in ((1, 1), (2, 2), (1, 2), (2, 1)):
            return (DEEP, 0.85 if x == y else 0.55)
        if y == 0 and x % 5 not in (0,):
            return (TACKS, 0.9 if x % 5 != 4 else 0.55)
        if x == 0 and y % 5 not in (0,):
            return (TACKS, 0.9 if y % 5 != 4 else 0.55)
        if x + y == 17 and x % 3 != 0:
            return (TACKS, 0.35)
        return None
    return canvas_with(over)


@pic('block/waking_blank_bed')
def canvas_bed():
    """Hemmed all round, so that close by one can tell that something stands there."""
    def over(x, y):
        rim = min(x, y, 15 - x, 15 - y)
        return (TACKS, 0.5 if (x + y) % 4 < 3 else 0.2) if rim == 0 else (TACKS, 0.10) if rim == 1 else None
    return canvas_with(over)


# ------------------------------------------------------------------ the mouse of the house, and the key
@pic('entity/waking_mouse')
def mouse():
    from form import Form, Stuff, moved
    f = Form.read('waking/client/MouseModel.java')
    fur = Stuff(('3a2c2a', '5b4740', '7f6656', 'a08772', 'c0a88e', 'd8c6ac'), n=10, round=0.75, contrast=0.95, grain=(1.5, 0.11), rise=0.10, shade=0.32, lift=0.02)
    f.lay('body', fur)
    f.lay('head', fur.but(lift=0.04))
    skin = Stuff(('8a4f4c', 'b87870', 'd9a096', 'edc4b8'), n=8, round=0.5, grain=(1.2, 0.05), rise=0.0, shade=0.2)
    f.lay('ear', fur.but(round=0.3))
    f.lay('fore', skin)
    f.lay('hind', skin)
    f.lay('tail', skin.but(lift=-0.05, grain=(0.8, 0.10)))
    f.lay('whiskers', fur)
    f.paint()
    pale = tones('8d7a68', 'c9b9a2', 'ece2d0', n=6)
    # the belly and the chin are pale, and pass into the back without an edge
    def under(t):
        if t.part in ('body', 'body.1', 'head', 'head.1') and t.ny > 0.75:
            return pale[4]
        if t.part in ('body', 'body.1') and abs(t.nx) > 0.6 and t.fy >= t.fh - 2:
            return pale[3 if t.fy == t.fh - 1 else 2]
        if t.part in ('head', 'head.1') and t.fy == t.fh - 1 and abs(t.ny) < 0.5:
            return pale[3]
    f.over(under)
    # within the ears it is pink, and one sees the light through them
    fx, fy, fw, fh = f.faces('ear_right')['front']
    ear = tones('9c5c58', 'd39a8e', 'f0cbbd', n=6)
    for y in range(fh):
        for x in range(fw):
            r = math.hypot((x - 2) / 2.6, (y - 1.8) / 2.6)
            if r < 0.86:
                f.set(fx + x, fy + y, ear[4 if r < 0.35 else 3 if y < 3 else 2])
    for name in ('front', 'back'):                                                          # rounded: the two upper corners are not there
        fx, fy, fw, fh = f.faces('ear_right')[name]
        for x in (0, fw - 1):
            f.px[fx + x, fy] = (0, 0, 0, 0)
    # eyes like two drops of ink, set wide; a nose; a mouth one hardly sees
    ink, shine = rgb('120c12'), rgb('f4efe8')
    f.put('head', 'right', 0, 1, ink); f.put('head', 'right', 1, 1, ink); f.put('head', 'right', 0, 2, ink); f.put('head', 'right', 1, 2, ink); f.put('head', 'right', 0, 1, shine)
    f.put('head', 'left', 2, 1, ink); f.put('head', 'left', 3, 1, ink); f.put('head', 'left', 2, 2, ink); f.put('head', 'left', 3, 2, ink); f.put('head', 'left', 3, 1, shine)
    f.put('head', 'front', 0, 1, ink); f.put('head', 'front', 0, 2, ink); f.put('head', 'front', 4, 1, ink); f.put('head', 'front', 4, 2, ink)
    f.put('head.1', 'front', 1, 0, rgb('e79a94')); f.put('head.1', 'front', 0, 0, moved(rgb('d9a096'), -0.05)); f.put('head.1', 'front', 2, 0, moved(rgb('d9a096'), -0.05)); f.put('head.1', 'front', 1, 1, rgb('7c4a48'))
    f.put('head.1', 'top', 1, 2, rgb('e79a94'))
    # whiskers: three hairs a side, and the rest of the sheet they are on is clear
    hair = rgb('efe6d8')
    for name in ('front', 'back'):
        fx, fy, fw, fh = f.faces('whiskers')[name]
        for y in range(fh):
            for x in range(fw):
                f.px[fx + x, fy + y] = (0, 0, 0, 0)
        for x in range(fw):
            d = min(x, fw - 1 - x)                                                          # 0 at the tip
            if d < 4:
                f.set(fx + x, fy + (0 if d < 2 else 1), hair if d else (239, 230, 216, 150))
                f.set(fx + x, fy + (3 if d < 2 else 2), hair if d else (239, 230, 216, 150))
    # claws
    for name in ('fore_right', 'hind_right'):
        fx, fy, fw, fh = f.faces(name)['front']
        for x in range(fw):
            f.set(fx + x, fy + fh - 1, rgb('f2dcd0'))
    return f.img


@pic('item/waking_key')
def key_item():
    """The key of an old lock: a ring worn bright where the thumb takes it, a shank, and a bit with one tooth broken out."""
    rows = """
................
..3443..........
.4666653........
.6732365........
.67..256........
.66..256........
.5622563........
..3556654.......
...3346654......
......36654.....
.......36654....
......5536654...
.....654.36654..
......4.55.3664.
.......654..34..
................"""
    brass = tones('2a1a0c', '5a3a16', '8d6224', 'bd8c38', 'dfb55a', 'f6dc93', 'fff6cf', n=8)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    grid = rows.strip('\n').split('\n')
    for y, r in enumerate(grid):
        for x, ch in enumerate(r):
            if ch != '.':
                img.putpixel((x, y), brass[int(ch)])
    line = {}
    for y, r in enumerate(grid):
        for x, ch in enumerate(r):
            if ch == '.':
                near = [grid[y + b][x + a] for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + a < 16 and 0 <= y + b < 16]
                if any(c != '.' for c in near):
                    line[x, y] = brass[0]
    for at_, c in line.items():
        img.putpixel(at_, c)
    return img


# ------------------------------------------------------------------ the kitchen table
@pic('block/waking_cup')
def cup():
    """The sheet two cups are cut from: the glaze (0,0 8x5), the saucer (8,0 6x6), the cup from above with the tea in it (0,8 4x4), a little of the handle (4,8)."""
    glaze = tones('5c5a78', '8a8aa6', 'b8bccf', 'dde0e8', 'f4f3ee', 'fffdf6')
    red = tones('5c1a28', '8f2f3c', 'b9484c', n=4)
    tea = tones('3a1a10', '6b3218', '9a5424', 'c67f3a', n=5)
    img = Image.new('RGBA', (16, 16), glaze[5])
    for y in range(5):
        for x in range(8):
            light = 6.4 - abs((x % 4) - 1.2) * 1.0 - y * 0.55
            img.putpixel((x, y), glaze[max(0, min(8, int(round(light))))])
    for x in range(8):                                                                      # a red thread round it, crossed like a stitch
        img.putpixel((x, 1), red[2] if x % 2 else red[1])
        if x % 4 == 1:
            img.putpixel((x, 2), red[3])
    for y in range(6):
        for x in range(6):
            rim = min(x, y, 5 - x, 5 - y)
            img.putpixel((8 + x, y), red[2 if (x + y) % 2 else 1] if rim == 0 and (x + y) % 3 == 0 else glaze[8 if rim == 0 else 6 if x + y < 5 else 5])
    for y in range(4):
        for x in range(4):
            inner = 0 < x < 3 and 0 < y < 3
            img.putpixel((x, 8 + y), tea[3 if (x, y) == (1, 1) else 2 if y == 1 else 1] if inner else glaze[8 if x + y < 3 else 6])
    for y in range(4):
        for x in range(4):
            img.putpixel((4 + x, 8 + y), glaze[5 if x < 2 else 4])
    return img


LINEN = tones('6b5c4a', 'a8977c', 'd2c3a6', 'e8dcc4', 'f3ead8', 'fbf5e8')


THREADS = strokes(48, 48, 3, 0.05, (2, 5), 0.6)


def even_linen(x, y):
    """A spot of linen: one tone, and here and there a thread that is a little lighter or darker."""
    k = THREADS[y % 48, x % 48]
    return LINEN[6] if k == 0 else blend(LINEN[6], LINEN[7 if k > 0 else 5], 0.5)


def linen(x, y, seed=3):
    """A spot of plain weave: threads over and under, and here and there one that is thicker."""
    over = (x + y) % 2
    t = 5.6 + (0.5 if over else -0.3) + (_hash(x // 3, y, seed) % 5 - 2) * 0.14 + (_hash(x, y // 4, seed + 7) % 5 - 2) * 0.12
    return LINEN[max(0, min(8, int(round(t))))]


@pic('gui/waking_talk')
def talk():
    """0,0: the strip of linen he speaks on, 48 by 48, a hem of twelve; 48,0: three stitches of nine by nine, none, gold, torn; 0,48 and 24,48: the tag of an answer and the same under one's hand."""
    img = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    thread = tones('3f1220', '74293b', '9c4454', n=4)
    for y in range(48):
        for x in range(48):
            rim = min(x, y, 47 - x, 47 - y)
            if (x in (0, 47)) and (y in (0, 47)):
                continue
            c = even_linen(x, y)
            if rim == 0:
                c = LINEN[2] if y < 47 and x < 47 else LINEN[1]
            elif rim == 1:
                c = LINEN[7] if x == 1 or y == 1 else LINEN[4]
            elif rim < 6:                                                                   # the hem is folded over: a little lighter, and it throws a shade inwards
                c = LINEN[8]
            elif rim == 6:
                c = LINEN[4]
            img.putpixel((x, y), c)
    # the running stitch that holds the hem
    for k in range(6, 42):
        if (k - 6) % 6 < 4:
            for (x, y) in ((k, 4), (k, 43), (4, k), (43, k)):
                img.putpixel((x, y), thread[2] if (k - 6) % 6 in (1, 2) else thread[1])
    signs = ('''
.........
..#...#..
.........
.........
....#....
.........
.........
..#...#..
.........''', '''
.........
.ab...ba.
.bcb.bcb.
..bcbcb..
...bdb...
..bcbcb..
.bcb.bcb.
.ab...ba.
.........''', '''
.........
.rr...r..
..rr.....
...r..r..
....t.rr.
..r....r.
.rr.r....
.r...rr..
.........''')
    pal = {'#': LINEN[1], 'a': GOLD[3], 'b': GOLD[5], 'c': GOLD[7], 'd': GOLD[4], 'r': thread[1], 't': thread[0]}
    for k, rows in enumerate(signs):
        for y, r in enumerate(rows.strip('\n').split('\n')):
            for x, ch in enumerate(r):
                if ch != '.':
                    img.putpixel((48 + k * 9 + x, y), pal[ch])
    for k in range(2):
        for y in range(18):
            for x in range(24):
                rim = min(x, y, 23 - x, 17 - y)
                if (x in (0, 23)) and (y in (0, 17)):
                    continue
                c = LINEN[8 if k else 5]
                if rim == 0:
                    c = thread[0] if k else LINEN[1]
                elif rim == 1:
                    c = (LINEN[8] if k else LINEN[7]) if y == 1 or x == 1 else (LINEN[5] if k else LINEN[3])
                elif rim == 2 and ((x if y in (2, 15) else y) % 4 < 2 or k and (x if y in (2, 15) else y) % 4 == 2):
                    c = thread[2] if k else LINEN[2]
                img.putpixel((k * 24 + x, 48 + y), c)
    return img


PAPER = tones('5a4630', '9a8260', 'c4ae84', 'dccaa0', 'ecdfbe', 'f6edd4', 'fcf7e8')


FIBRES = strokes(64, 64, 11, 0.012, (2, 4), 0.35)


def even_sheet(x, y):
    """A spot of cheap paper: even, and here and there a fibre in it."""
    k = FIBRES[y % 64, x % 64]
    return PAPER[7] if k == 0 else blend(PAPER[7], PAPER[8 if k > 0 else 6], 0.6)


def sheet(x, y, seed=11):
    """A spot of cheap paper: nearly even, with a fibre here and there, slantwise, and a cloudy place."""
    c = blend(PAPER[7], PAPER[6], 0.18 + (_hash(x // 9, y // 7, seed + 3) % 5) * 0.05)
    cx, cy = x // 8, y // 6
    ox, oy, way = _hash(cx, cy, seed) % 5, _hash(cx, cy, seed + 1) % 4, 1 if _hash(cx, cy, seed + 2) % 2 else -1
    dx, dy = x % 8 - ox, y % 6 - oy
    if 0 <= dx < 4 and dy == (dx // 2) * way and _hash(cx, cy, seed + 5) % 3:
        c = blend(c, PAPER[5] if _hash(cx, cy, seed + 6) % 4 else PAPER[4], 0.55)
    return c


@pic('gui/waking_note')
def note():
    """0,0: a sheet of paper torn out of a book, 64 by 64, an edge of twenty: torn along the left side, one corner turned down, creased where it was folded."""
    img = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    side = 64
    # (the edge that is drawn out over and over, from 20 to 43, has to end as it begins)
    torn = [2, 1, 2, 3, 2, 1, 1, 2, 3, 3, 2, 1, 0, 1, 2, 2, 3, 2, 1, 2] + [2, 3, 2, 1, 1, 0, 1, 2, 3, 2, 2, 1, 2, 3, 3, 2, 1, 1, 0, 1, 2, 3, 2, 2] + [2, 1, 1, 2, 3, 2, 1, 0, 1, 2, 2, 3, 2, 1, 1, 2, 3, 2, 1, 2]
    for y in range(side):
        for x in range(side):
            left = torn[y]
            if x < left or y == 0 or y == side - 1 or x == side - 1:
                continue
            # the corner that is turned down
            if x - (side - 1) + 11 > y + 0:
                continue
            c = even_sheet(x, y)
            if x == left:
                c = PAPER[7]
            elif x == left + 1:
                c = blend(c, PAPER[4], 0.5)
            if y == 1:
                c = blend(c, PAPER[8], 0.7)
            if y == side - 2 or x == side - 2:
                c = blend(c, PAPER[2], 0.75)
            elif y == side - 3 or x == side - 3:
                c = blend(c, PAPER[4], 0.45)
            img.putpixel((x, y), c)
    # the shade under the sheet, and its outline
    solid = img.copy()
    for y in range(side):
        for x in range(side):
            if solid.getpixel((x, y))[3]:
                continue
            by = [(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + dx < side and 0 <= y + dy < side]
            if any(solid.getpixel(q)[3] for q in by):
                img.putpixel((x, y), blend(PAPER[0], PAPER[1], 0.35))
    # what is turned down: the back of the sheet, darker, with its own edge
    for y in range(1, 11):
        for x in range(side - 11, side - 1):
            if x - (side - 1) + 11 <= y and x - (side - 12) <= 10 and y <= 10 and x - (side - 1) + 11 > y - 11 and x <= side - 2:
                d = y - (x - (side - 1) + 11)
                if x >= side - 11 and d >= 0 and x - (side - 11) >= 0 and y <= 10:
                    c = PAPER[3] if d > 1 else PAPER[6]
                    if y == 10 or x == side - 11:
                        c = PAPER[1]
                    img.putpixel((x, y), c)
    return img


@pic('entity/waking_note')
def note_small():
    """The same as it lies on a table: twelve by sixteen, written over, the rest of the picture empty."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    ink = tones('4a1826', '74293b', '9c5a62', n=4)
    rows = ['.PPPPPPPPP..', '.PPPPPPPPPd.', 'PPPPPPPPPPdd', '.PIiIPIiPPPP', 'PPPPPPPPPPPP', '.PPIiIiPiIPP', '.PPPPPPPPPPP', 'PPIiPIiIPPPP', '.PPPPPPPPPPP', '.PPIPIiIiPPP', 'PPPPPPPPPPPP', '.PIiIPiPPPPP', '.PPPPPPPPPPP', 'PPPIiIPPPPPP', '.PPPPPPPPPPP', '.EEEEEEEEEEE']
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch == '.':
                continue
            c = sheet(x * 3, y * 3) if ch == 'P' else PAPER[3] if ch == 'd' else PAPER[2] if ch == 'E' else blend(ink[1 if ch == 'I' else 2], PAPER[6], 0.12)
            if ch == 'P' and x == 11:
                c = blend(c, PAPER[2], 0.5)
            img.putpixel((x, y), c)
    return img


# what he is under what he has of one: linen, a seam along its edges, and here and there a stitch that has been left in
def unpicked(regions, art=None):
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    seam = tones('74293b', 'a34e5c', n=3)
    for n, (u, v, w, h, y0, y1) in enumerate(regions):
        for y in range(y0, y1):
            for x in range(w):
                c = linen(u + x, v + y, 11 + n)
                c = blend(c, LINEN[1], 0.10 + 0.16 * (y / max(1, h - 1)))
                if x in (0, w - 1) and w > 2:
                    c = blend(c, LINEN[1], 0.42)
                    if (y + n) % 3 == 1:
                        c = seam[1]
                if (y == y0 and y0 > 0) or (y == y1 - 1 and y1 < h):
                    c = blend(c, LINEN[0], 0.45) if (x + n) % 2 else seam[0]
                img.putpixel((u + x, v + y), c)
    if art:
        for (x, y), c in art(seam).items():
            img.putpixel((x, y), c)
    return img


def _limb(u, v, y0, y1, ends):
    """An arm or a leg of a skin, from this row of it to that: the four long sides, and the end that goes with them."""
    out = [(u + k * 4, v + 4, 4, 12, y0, y1) for k in range(4)]
    if 'top' in ends:
        out.append((u + 4, v, 4, 4, 0, 4))
    if 'end' in ends:
        out.append((u + 8, v, 4, 4, 0, 4))
    return out


UNPICKED = {
    # the hair and the crown of the head; the face is still there
    'head': lambda: unpicked([(8, 0, 8, 8, 0, 8), (0, 8, 8, 8, 0, 8), (16, 8, 8, 8, 0, 8), (24, 8, 8, 8, 0, 8), (8, 8, 8, 8, 0, 2)]),
    'chest': lambda: unpicked([(20, 16, 8, 4, 0, 4), (16, 20, 4, 12, 0, 12), (20, 20, 8, 12, 0, 12), (28, 20, 4, 12, 0, 12), (32, 20, 8, 12, 0, 12)] + _limb(40, 16, 0, 4, 'top') + _limb(32, 48, 0, 4, 'top'),
        lambda t: {(23 + (k % 2), 22 + k): t[1] for k in range(0, 9, 2)}),
    'legs': lambda: unpicked([(28, 16, 8, 4, 0, 4)] + _limb(0, 16, 0, 8, 'top') + _limb(16, 48, 0, 8, 'top')),
    'feet': lambda: unpicked(_limb(0, 16, 8, 12, 'end') + _limb(16, 48, 8, 12, 'end')),
    'arm_right': lambda: unpicked(_limb(40, 16, 4, 12, 'end')),
    'arm_left': lambda: unpicked(_limb(32, 48, 4, 12, 'end')),
    # three crosses over the lips
    'mouth': lambda: unpicked([], lambda t: dict([((x, 14), t[0]) for x in range(10, 14)] + [((x, y), t[1]) for x in (10, 12) for y in (13, 15)] + [((x, y), t[2]) for x in (11, 13) for y in (13, 15)])),
    # nothing: the weave, and one long seam from the brow to the chin
    'face': lambda: unpicked([(8, 8, 8, 8, 0, 8), (16, 0, 8, 8, 0, 8), (0, 8, 8, 8, 0, 8), (16, 8, 8, 8, 0, 8)], lambda t: {(11 + (1 if y % 3 == 1 else 0), 8 + y): t[1 if y % 2 else 0] for y in range(1, 8)}),
}
for _name, _f in UNPICKED.items():
    pic('entity/waking_unpicked/' + _name)(_f)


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


def wisp(rows):
    img = Image.new('RGBA', (8, 8), (0, 0, 0, 0))
    for y, r in enumerate(rows.strip('\n').split('\n')):
        for x, ch in enumerate(r):
            if ch != '.':
                img.putpixel((x, y), {'b': (222, 218, 212, 255), 'c': (250, 247, 241, 255)}[ch])
    return img


@pic('particle/waking_steam_0')
def steam0():
    return wisp("""
........
...b....
..bc....
...cb...
....bb..
...bc...
..bc....
...b....""")


@pic('particle/waking_steam_1')
def steam1():
    return wisp("""
........
....bb..
....cb..
...bb...
..bc....
...bb...
....b...
........""")


if __name__ == '__main__':
    only = sys.argv[1:]
    for path, f in PICS.items():
        if not only or path.split('/')[-1] in only:
            save(f(), path + '.png')
    print('waking:', len(PICS) if not only else only, 'pictures')
