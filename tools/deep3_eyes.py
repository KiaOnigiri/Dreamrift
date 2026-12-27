"""The eye of the one who sleeps, from outside and from within; and who sits behind the windows of the train. python3 tools/deep3_eyes.py
An eye as large as a pond has large texels: four to a block, in five or six flat tones; its rays and its vessels are few, and as broad as a texel."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from deep_plain import T, line
from deep_plain import _hash

WHITE = T('c79f92', 'dcbfb0', 'eedccd', 'f8efe2', 'fffaf0')
BLOOD = T('9c3f38', 'c4695c', 'dc9484')
GOLD = T('2a1206', '5a2e0e', '925018', 'c98a2c', 'eebd54', 'fde79a')
DARK = T('24110a', '34190e', '452313', '5a3019')
VESSEL = T('7a4022', 'a4602c', 'c98a4a')
GLASS = T('8a5a30', 'c89a62', 'f0d4a0', 'fff6dc')
BLACK, LIT, WHO_ = rgb('080405'), rgb('fffae2'), rgb('46281c')


def blots(x, y, w, cell, seed):
    """Soft blots that go round without a seam in w texels, 0 to 1."""
    n = w // cell; a, b = x / cell, y / cell; i, j = int(a), int(b); f, g = a - i, b - j; f, g = f * f * (3 - 2 * f), g * g * (3 - 2 * g)
    h = lambda p, q: _hash(p % n, q, seed)
    return (h(i, j) * (1 - f) + h(i + 1, j) * f) * (1 - g) + (h(i, j + 1) * (1 - f) + h(i + 1, j + 1) * f) * g


def vessels(w, h, seeds, seam=False, turns=1.1):
    """Vessels that run in from an edge, a texel broad, in jerks, and part once or twice. seeds: (x, y, angle, how far, how often it parts). Gives {(x, y): how near its end, 0 to 1}."""
    got = {}

    def run(x, y, a, long, parts, i):
        n = 0
        while n < long:
            step = 3 + int(_hash(n, i, 3) * 3); a += (_hash(n, i, 5) - 0.5) * turns
            nx, ny = x + math.cos(a) * step, y + math.sin(a) * step
            for q in line(x, y, nx, ny):
                q = (q[0] % w, q[1]) if seam else q
                if 0 <= q[0] < w and 0 <= q[1] < h:
                    got[q] = min(got.get(q, 1.0), n / long)
            x, y, n = nx, ny, n + step
            if parts and n > long * 0.35 and _hash(n, i, 7) > 0.55:
                parts -= 1; run(x, y, a + (0.9 if _hash(n, i, 9) > 0.5 else -0.9), long * 0.4, 0, i + 31)
    for i, (x, y, a, long, parts) in enumerate(seeds):
        run(x, y, a, long, parts, i)
    return got


def sleeper_eye():
    w, h = 160, 96; im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            dx, dy = (x + 0.5 - w / 2) / (w / 2), (y + 0.5 - h / 2) / (h / 2)
            r = math.hypot(dx * 0.96, dy * 0.90) - 0.10 * dy + 0.05 * (_hash(x // 5, y // 4, 3) - 0.5)
            im.putpixel((x, y), WHITE[4 if r < 0.46 else 3 if r < 0.68 else 2 if r < 0.86 else 1 if r < 1.02 else 0])
    seeds = []
    for k in range(15):
        a = k * 2 * math.pi / 15 + 0.12 * math.sin(k * 5)
        seeds.append((w / 2 + math.cos(a) * w * 0.50, h / 2 + math.sin(a) * h * 0.50, a + math.pi + 0.3 * math.sin(k * 3), 17 + 14 * abs(math.sin(k * 7)), k % 3))
    for q, far in vessels(w, h, seeds).items():
        im.putpixel(q, BLOOD[0 if far < 0.35 else 1 if far < 0.75 else 2])
    # in the corner by the nose it is red
    for y in range(h):
        for x in range(w - 15, w):
            c = abs(y + 0.5 - h / 2) / (2 + 7 * max(0.0, 1 - abs(w - x - 2) / 13.0) ** 0.6)
            if c < 1:
                im.putpixel((x, y), BLOOD[2 if c < 0.45 and y < h / 2 else 1])
    save(im, 'entity/deep/sleeper_eye.png')


def iris(n, rays, pupil, dark=0, seed=1):
    """A ring of gold: dark at its rim and about the pupil, rays of three tones between, each as long as it likes, and about the pupil a wreath in steps."""
    im = Image.new('RGBA', (n, n)); half = n / 2.0
    for y in range(n):
        for x in range(n):
            dx, dy = x + 0.5 - half, y + 0.5 - half; r = math.hypot(dx, dy) / (half - 0.4); a = (math.atan2(dy, dx) / (2 * math.pi) + 0.5) * rays; k = int(a) % rays
            if r > 1.0:
                continue
            q, from_, to = _hash(k, 1, seed), 0.52 + 0.16 * _hash(k, 2, seed), 0.74 + 0.18 * _hash(k, 3, seed)
            v = 3 + (1 if q > 0.62 and from_ < r < to else -1 if q < 0.34 and from_ - 0.06 < r else 0)
            v = 0 if r > 0.93 else 1 if r > 0.86 + 0.03 * (k % 2) else 1 if r < pupil + 0.05 else 2 if r < pupil + 0.11 else v
            wreath = pupil + 0.17 + (0.035 if k % 3 == 0 else 0.0)
            if abs(r - wreath) < 0.032:
                v = 5
            im.putpixel((x, y), GOLD[max(0, v - dark)])
    return im


def sleeper_iris():
    n = 68; im = iris(n, 40, 0.36)
    for y in range(n):
        for x in range(n):
            if math.hypot(x + 0.5 - n / 2, y + 0.5 - n / 2) < 0.36 * n / 2:
                im.putpixel((x, y), BLACK)
    # what he sees is small and bright in it: a window, and somebody who stands before it
    for y, row in enumerate('wwww-wwww wwww-wwww wwww-wwww wwww-wwww --------- wwww-wkkw wwww-wkkw wwww-kkkk wwww-kkkk'.split()):
        for x, c in enumerate(row):
            im.putpixel((21 + x, 20 + y), {'w': LIT, '-': BLACK, 'k': WHO_}[c])
    for x, y in ((41, 41), (42, 41), (40, 42), (41, 42), (42, 42), (43, 42), (40, 43), (41, 43), (42, 43), (43, 43), (41, 44), (42, 44)):
        im.putpixel((x, y), GOLD[4])
    save(im, 'entity/deep/sleeper_iris.png')


def within_wall():
    w = h = 128; im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            q = blots(x, y, w, 16, 3) * 0.55 + blots(x // 2 * 2, y // 2 * 2, w, 8, 5) * 0.45
            im.putpixel((x, y), DARK[3 if q > 0.64 else 2 if q > 0.45 else 1 if q > 0.30 else 0])
    # it goes round without a seam
    broad = vessels(w, h, [(k * w / 5.0 + 5 * math.sin(k * 4), 0, math.pi / 2 + 0.3 * math.sin(k * 2.3), 96 + 40 * abs(math.sin(k)), 2) for k in range(5)], True, 0.8)
    for (x, y), far in broad.items():
        for dx, c in ((0, VESSEL[1 if far < 0.6 else 0]), (1, VESSEL[0])):
            if dx == 0 or far < 0.6 and ((x + 1) % w, y) not in broad:
                im.putpixel(((x + dx) % w, y), c)
    for (x, y), far in broad.items():
        if far < 0.3 and _hash(x // 2, y // 3, 11) > 0.6:
            im.putpixel((x, y), VESSEL[2])
    save(im, 'entity/deep/within_wall.png')


def within_iris():
    # seen from behind it is darker, with the light in its rays
    im = iris(80, 44, 0.40, dark=1, seed=4)
    for y in range(80):
        for x in range(80):
            if math.hypot(x - 39.5, y - 39.5) < 0.37 * 40:
                im.putpixel((x, y), (0, 0, 0, 0))
    save(im, 'entity/deep/within_iris.png')


def within_glass():
    n = 32; im = Image.new('RGBA', (2 * n, n))
    for y in range(n):
        for x in range(n):
            dx, dy = x - n / 2 + 0.5, y - n / 2 + 0.5; r = math.hypot(dx, dy) / (n / 2 - 0.2)
            if r <= 0.96:
                im.putpixel((x, y), DARK[3 if r < 0.40 else 2 if r < 0.72 else 1])
            if 0.84 < r <= 1.0:
                im.putpixel((n + x, y), GLASS[2 if dx + dy < -6 else 1 if dx + dy < 8 else 0])
            elif 0.74 < r <= 0.84:
                im.putpixel((n + x, y), GLASS[1][:3] + (90,))
    for x, y in ((6, 8), (7, 7), (8, 6), (9, 5), (10, 5), (7, 8), (8, 7), (9, 6), (6, 9), (5, 10)):
        im.putpixel((n + x, y), GLASS[3][:3] + (205,))
    for x, y in ((23, 25), (24, 24), (25, 23)):
        im.putpixel((n + x, y), GLASS[3][:3] + (140,))
    save(im, 'entity/deep/within_glass.png')


WHO = ['''
.............
.............
....#####....
...#######...
...#######...
.o.#######.o.
.oo.#####.oo.
....#####....
...#######...
..#########..
..#########..
..#########..
..#########..
''', '''
.............
...#######...
..#########..
..#########..
..#########..
...#######...
...#ooooo#...
...ooooooo...
..##ooooo##..
.####ooo####.
.###########.
.###########.
.###########.
''', '''
.............
....#####....
....#####....
..#########..
.###########.
....#####....
....#####....
.....###.....
...#######...
..#########..
..#########..
..#########..
..#########..
''', '''
.............
...######....
..#########..
...#######...
...#######...
...o#####o...
....#####....
.....###.....
..#########..
.###########.
.###########.
.###########.
.###########.
''', '''
.............
..#########..
..#########..
...#######...
.##########..
....#####....
....#####....
.....###.....
...#######...
..#########..
..#######oo..
..######oooo.
..#######oo..
''', '''
.............
.............
....#####....
...#######...
...#######...
...#######...
...#######...
....#####....
...#######...
..#########..
..#########..
..#########..
..#########..
''']


def train_who():
    """Who has got in, against the light: the girl with her plaits, the fisherman with his beard, the woman in her hat, the lamplighter, the postman; and one who might be anybody."""
    img = Image.new('RGBA', (78, 13), (0, 0, 0, 0))
    for k, rows in enumerate(WHO):
        for y, row in enumerate(rows.strip('\n').split('\n')):
            for x, c in enumerate(row):
                if c != '.': img.putpixel((k * 13 + x, y), (74, 34, 26, 255) if c == 'o' else (48, 22, 22, 255))
    save(img, 'entity/deep/train_who.png')


ALL = {f.__name__: f for f in (sleeper_eye, sleeper_iris, within_wall, within_iris, within_glass, train_who)}
if __name__ == '__main__':
    for n in sys.argv[1:] or ALL: ALL[n]()
