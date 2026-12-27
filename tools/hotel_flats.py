"""What of the hotel is drawn by hand and lies flat: the plate, the light and the eye on a door, what one sees behind one, shadows on a sheet, dials, a bill. As the game itself draws: a few tones, laid in
patches, and a pixel no finer than those of a block; what is larger than a room has larger ones. (Whoever walks there, and what they push or wear: hotel_forms.py.)
    python3 tools/hotel_flats.py [name ...]"""
import math, os, sys
from PIL import Image
from hotel_kit import *
from hotel_kit import _hash
from hotel_gui import DIGIT as DIGIT_
from px import rgb, save

MADE = {}
def pic(f):
    MADE[f.__name__] = f
    return f


@pic
def door_plate():
    """The plate the number of a door stands on, 8 by 5."""
    gold = [rgb(c) for c in ('6b4312', '9c6a1c', 'c9922c', 'e8bd4a', 'fbe58c')]
    img = new()
    for y in range(5):
        for x in range(8):
            put(img, x, y, gold[4 if (x, y) == (0, 0) else 3 if y == 0 or x == 0 else 1 if y == 4 or x == 7 else 2])
    save(img, 'entity/hotel_door_plate.png')

@pic
def door_light():
    """What comes from under a shut door: a bright line, and a fan of light on the floor in three steps; below, the same with somebody standing behind the door. 16 by 8 each."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 255))
    light = [rgb(c) for c in ('000000', '1e1206', '3e260e', '6e4418', 'e8a850')]
    for k in range(2):
        for y in range(8):
            for x in range(16):
                e = min(x, 15 - x)
                v = 4 if y == 0 else 3 if y < 3 else 2 if y < 5 else 1 if y < 7 else 0
                if y and e < (y + 1) // 3:
                    v = max(0, v - 1 - (e == 0))
                if k and (4 <= x <= 5 or 10 <= x <= 11):
                    v = 0 if y < 5 else max(0, v - 1)
                put(img, x, k * 8 + y, light[v])
    save(img, 'entity/hotel_door_light.png')

@pic
def door_eye():
    """An eye behind a spy hole, 5 by 4 each: shut, half open, open and looking straight, aside and to the other side, wide open. A ring of brass, and in it what looks."""
    ink = {'G': rgb('e8bd4a'), 'g': rgb('9c6a1c'), 'w': rgb('eee6d2'), 'k': rgb('140c08'), 'l': rgb('5e4a3a'), 'o': rgb('c98a2c')}
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    eyes = ((('.GGG.', 'GlllG', 'glllg', '.ggg.'),), (('.GGG.', 'GlllG', 'gwkwg', '.ggg.'),), (('.GGG.', 'GwkwG', 'gwkwg', '.ggg.'), ('.GGG.', 'GkwwG', 'gkwwg', '.ggg.'), ('.GGG.', 'GwwkG', 'gwwkg', '.ggg.')), (('.GGG.', 'GokoG', 'gokog', '.ggg.'), ('.GGG.', 'GkooG', 'gkoog', '.ggg.'), ('.GGG.', 'GookG', 'gookg', '.ggg.')))
    for row, line in enumerate(eyes):
        for look, art_ in enumerate(line):
            for y, r in enumerate(art_):
                for x, ch in enumerate(r):
                    if ch != '.':
                        img.putpixel((look * 5 + x, row * 4 + y), ink[ch])
    save(img, 'entity/hotel_door_eye.png')

@pic
def beyond():
    """A doorway behind a doorway: on the left the frame of one with the paper of a corridor in it, on the right the end of it all, dark, with a lamp. 16 by 32 each."""
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    wood, paper_, red = [[rgb(c) for c in q] for q in (('2c160c', '4a2816', '6e4226', '94603a'), ('3a1622', '5a2632'), ('641622', '8e2a34'))]
    for y in range(32):
        for x in range(16):
            e = min(x, 15 - x)
            c = wood[3 if x < 8 else 1] if e == 0 and y else wood[3] if y == 0 else wood[2] if e == 1 or y == 1 else wood[0] if y == 2 and e > 1 else None
            if c is None and y >= 30:
                c = red[1 if y == 30 else 0] if 4 <= x < 12 else wood[0]
            if c is None and e == 2:
                c = paper_[1 if y % 4 < 2 else 0] if y < 21 else wood[1]
            if c:
                img.putpixel((x, y), c)
            # (the end: a lamp, two rings of light about it, and what can still be seen of the carpet)
            i, j = abs(x - 7.5), abs(y - 12.5)
            far = i + j * 0.8
            c = rgb('050309')
            if y > 24 and i < 3.6 + (y - 24) * 0.4:
                c = rgb('2a0f14')
            c = rgb('ffecb0') if i < 1 and j < 1 else rgb('96602a') if far < 2.7 else rgb('4a2c16') if far < 4.6 else rgb('1e1210') if far < 7.0 else c
            img.putpixel((16 + x, y), c)
    save(img, 'entity/hotel_beyond.png')

@pic
def shades():
    """Three who walk behind the washing, each in three steps, and standing with the head turned: a gentleman in a hat, a lady with a parasol, and somebody with far too long a back.
    A cell is 24 by 40 texels, that is one and a half blocks by two and a half; the feet are at its foot. One tone, and an edge as hard as everything has here."""
    CW, CH, K = 24, 40, 4
    img = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
    def stick(x, y, a, b, r0, r1=None):
        r1 = r0 if r1 is None else r1
        dx, dy = b[0] - a[0], b[1] - a[1]
        k = min(1.0, max(0.0, ((x - a[0]) * dx + (y - a[1]) * dy) / max(1e-6, dx * dx + dy * dy)))
        return math.hypot(x - a[0] - dx * k, y - a[1] - dy * k) - (r0 + (r1 - r0) * k)
    def legs(x, y, s, hip, w, long=1.0):
        a = {0: 0.0, 1: 4.2, 2: -4.2, 3: 1.4}[s]
        f = 39.0
        k = (hip + f) / 2.0
        return min(stick(x, y, (12, hip), (12 + a * 0.55 + 0.5, k), w), stick(x, y, (12 + a * 0.55 + 0.5, k), (12 + a - (1.2 if a > 0 else 0), f - 1.2), w * 0.8), stick(x, y, (12 + a - (1.2 if a > 0 else 0), f - 0.8), (12 + a + 2.0, f - 0.8), 0.9),
                   stick(x, y, (12, hip), (12 - a * 0.55, k), w), stick(x, y, (12 - a * 0.55, k), (12 - a, f - 1.2), w * 0.8), stick(x, y, (12 - a, f - 0.8), (12 - a + 2.0, f - 0.8), 0.9))
    def gentleman(x, y, s):
        d = min(legs(x, y, s, 24, 1.7), stick(x, y, (12, 13.5), (12, 23), 3.4, 2.9))
        d = min(d, stick(x, y, (12, 24), (12, 28), 3.3, 3.9))                                       # the skirts of a coat
        sw = {0: 0, 1: 2.6, 2: -2.6, 3: 0}[s]
        d = min(d, stick(x, y, (12, 14), (12 + sw, 19.5), 1.4), stick(x, y, (12 + sw, 19.5), (12.8 + sw * 1.7, 25), 1.2), stick(x, y, (13.4 + sw * 1.7, 24.5), (16.6 + sw * 1.4, 38), 0.45))   # and a cane
        d = min(d, stick(x, y, (12, 11), (12.4, 8.6), 1.4), stick(x, y, (12.3, 7.6), (12.5, 6.4), 2.5))
        if s != 3:
            d = min(d, stick(x, y, (14.4, 7.6), (15.6, 8.0), 0.6))                                   # a nose
        d = min(d, stick(x, y, (8.6, 4.4), (16.4, 4.4), 0.6), max(abs(x - 12.5) - 2.6, abs(y - 2.4) - 2.1))
        return d
    def lady(x, y, s):
        d = min(stick(x, y, (12, 14), (12, 19), 2.7, 2.0), stick(x, y, (12, 20), (12 + (0.6 if s == 1 else -0.6 if s == 2 else 0), 36.4), 2.4, 6.2))
        if y > 37.6 + 0.5 * math.sin(x * 1.3 + s * 2):
            d = max(d, 1.0)
        d = min(d, stick(x, y, (12, 11.5), (12.2, 9.4), 1.0), stick(x, y, (12.2, 8.2), (12.4, 7.6), 2.2), stick(x, y, (10.0, 6.4), (10.4, 6.8), 1.9))      # hair put up
        if s != 3:
            d = min(d, stick(x, y, (14.2, 8.2), (15.0, 8.5), 0.5))
        d = min(d, stick(x, y, (12, 14.4), (15.0, 18.0), 1.0), stick(x, y, (15.0, 18.0), (17.2, 14.8), 0.9), stick(x, y, (17.4, 16.5), (14.6, 1.6), 0.4))
        c = math.hypot((x - 14.4) / 9.4, (y - 5.4) / 5.0)                                            # the parasol
        if y < 5.4 - 0.7 * abs(math.sin((x - 14.4) * 0.67)):
            d = min(d, (c - 1.0) * 5.0)
        return d
    def long_one(x, y, s):
        d = legs(x, y, s, 27, 1.2)
        d = min(d, stick(x, y, (11.4, 27), (10.0, 18), 1.9, 2.0), stick(x, y, (10.0, 18), (12.4, 9.5), 2.0, 2.1), stick(x, y, (12.4, 9.5), (16.0, 5.6), 1.6, 0.9))
        d = min(d, stick(x, y, (16.6, 6.4), (17.6, 9.2), 1.9, 1.1) if s != 3 else stick(x, y, (16.4, 5.4), (16.4, 8.4), 1.9))
        sw = {0: 0, 1: 1.6, 2: -1.6, 3: 0}[s]
        d = min(d, stick(x, y, (12.2, 11.5), (15.4 + sw, 19.5), 0.95), stick(x, y, (15.4 + sw, 19.5), (15.0 + sw * 2.4, 31), 0.8))
        for k in range(3):
            d = min(d, stick(x, y, (15.0 + sw * 2.4, 31), (14.0 + k * 1.2 + sw * 2.4, 35.5), 0.35))
        return d
    for row, who in enumerate((gentleman, lady, long_one)):
        for s in range(4):
            for j in range(CH):
                for i in range(CW):
                    a = 0.0
                    for q in range(K):
                        for r in range(K):
                            d = who(i + (q + 0.5) / K, j + (r + 0.5) / K, s)
                            a += min(1.0, max(0.0, 0.5 - d / 1.5))
                    a = a / (K * K)
                    if a > 0.36:
                        img.putpixel((s * 32 + 4 + i, row * 42 + 1 + j), (16, 15, 26, 255))
    save(img, 'entity/hotel_shades.png')

@pic
def service_door():
    """The frame of a door that has no wall: half of the sheet for the posts, half for the lintel, a pixel for a pixel. And the passage one looks into, 16 by 32."""
    navy = [rgb(c) for c in ('1b2747', '263660', '32487c', '43609a')]
    img = Image.new('RGBA', (32, 34), (0, 0, 0, 0))
    for y in range(34):
        for x in range(16):
            k = _hash(x, (y + int(7 * _hash(x, 3, 811))) // 8, 813)
            img.putpixel((x, y), navy[3 if x % 11 == 0 else 1 if x % 11 == 5 or y == 33 else 2 - (k < 0.22)])
            k = _hash((x + int(6 * _hash(y, 3, 815))) // 7, y, 817)
            img.putpixel((16 + x, y), navy[3 if y % 11 == 0 else 1 if y % 11 == 1 else 2 - (k < 0.22)])
    save(img, 'entity/hotel_service_frame.png')
    # pipes under the ceiling, a lamp, and a lift at the end of it with light behind its grille
    wall, floor, pipe, steel = [[rgb(c) for c in q] for q in (('141e1a', '1d2b25', '2a3d34', '3a5346'), ('1a1514', '2a2320', '3c322a', '54463a'), ('4a2412', '7a4020', 'a86034'), ('33333f', '5a5a6a', '8c8c9c'))]
    w, h = 16, 32
    img = Image.new('RGBA', (w, h), (0, 0, 0, 255))
    for y in range(h):
        for x in range(w):
            dx, dy = (x + 0.5 - 8.0) / 8.0, (y + 0.5 - 13.5) / 18.5
            side_, ground = abs(dx), dy if dy > 0 else -dy * 1.40
            k = max(side_, ground)
            step = 0 if k > 0.80 else 1 if k > 0.60 else 3 if k > 0.42 else 2 if k > 0.28 else 1
            if side_ >= ground:
                c = wall[max(0, step - (1 if (y + x) % 7 == 0 and k > 0.4 else 0))]
            elif dy > 0:
                c = floor[max(0, step - (1 if int(8 * k) % 2 and k > 0.4 else 0))]
            else:
                u = dx / max(k, 0.01)
                c = pipe[min(2, max(0, step - 1))] if abs(u + 0.45) < 0.2 else steel[min(2, max(0, step - 1))] if abs(u - 0.45) < 0.2 else wall[max(0, step - 1)]
            img.putpixel((x, y), c)
    for x, y, c in [(i, j, 'ffd070' if i in (7, 8) and j < 16 else '7a4a1e') for i in range(6, 10) for j in range(11, 17)] + [(i, j, 'fff2c4') for i in (7, 8) for j in (6, 7)] + [(i, 5, '3c322a') for i in (7, 8)] + [(6, 6, 'd89a4a'), (9, 6, 'd89a4a'), (6, 7, 'd89a4a'), (9, 7, 'd89a4a'), (7, 8, 'd89a4a'), (8, 8, 'd89a4a')]:
        img.putpixel((x, y), rgb(c))
    save(img, 'entity/hotel_service_passage.png')

FEAR_SIGNS = ['''
....xxx...
....xxx...
.xx..x....
x..xxxx.x.
...xxx.xx.
...xx.....
..xxxx....
.xx..xx...
x.....xx..
........x.
rr.r..r...
''', '''
.xxxxxxxx.
xxxxxxxxxx
xxxxxxxxxx
xxxxxxxxxx
x...xx...x
x.r.xx.r.x
x...xx...x
xxxxxxxxxx
xxxxxxxxxx
xxxxxxxxxx
.xxxxxxxx.
''', '''
xxxxxxxx..
x.....xx..
x....xxx..
x...xxxx..
x...xxxx..
x...xrxx..
x...xxxx..
x...xxxx..
x...xxxx..
x....xxx..
xxxxxxxxxx
''', '''
.....x..x.
...x..xx..
..x...x...
...xxxxx..
.....xx.x.
..xxxx...x
.x..x.....
x..x......
..........
.r..r..r..
..r..r..r.
''', '''
....xx...r
...xxxx.rr
..xxxx.rr.
..xxx.rr..
..xx.rr...
.xx.rr.xx.
xx.rr.xxxx
..rr......
.rr.xx....
rr..xx....
r.........
''', '''
...xxxx...
.xx....xx.
.x...r..x.
x....r...x
x....r...x
x....rrr.x
x........x
.x......x.
.xx....xx.
...xxxx...
..x....x..
''', '''
.xx....rr.
xxxx..rrrr
xxxx..rrrr
.xx....rr.
xxxx..rrrr
xxxxxrrrrr
xxxxxrrrrr
xxxx..rrrr
.xx....rr.
.xx....rr.
.xx....rr.
''', '''
...xxx....
...xxx....
...xxx....
...xxxx...
...xxxxxx.
...xxxxxxx
rr..rr..rr
..rr..rr..
rr..rr..rr
..rr..rr..
..........
''', '''
....xx....
...xxxx...
..xxxxxx..
.xxxxxxxx.
xxxxxxxxxx
.x......x.
.x.rr.xxx.
.x.rr.x.x.
.x....x.x.
.x....x.x.
.xxxxxxxx.
''']

@pic
def fear_plates():
    """A sign to a fear, as it hangs on the handle of the door behind which it is: 16 by 24, half a pixel to a texel, as whatever has to be read."""
    violet, gold, paper_, red, ink = [rgb('3a2566'), rgb('5a3c94')], [rgb('9c6a1c'), rgb('e8bd4a')], [rgb('e4d3aa'), rgb('f5ebcf')], [rgb('7e1a24'), rgb('a8222e')], rgb('2a1f30')
    img = Image.new('RGBA', (80, 48), (0, 0, 0, 0))
    for n, art_ in enumerate(FEAR_SIGNS):
        x0, y0 = n % 5 * 16, n // 5 * 24
        for y in range(3, 24):
            for x in range(16):
                if (x in (0, 15)) and (y in (3, 23)):
                    continue
                e = min(x, 15 - x, y - 3, 23 - y)
                img.putpixel((x0 + x, y0 + y), violet[x < 15 and y < 23] if e == 0 else gold[x < 14 and y < 22] if e == 1 else paper_[0 if y == 21 or x == 13 else 1])
        for x, y, c in [(6, j, red[1]) for j in (1, 2, 3)] + [(9, j, red[0]) for j in (1, 2, 3)] + [(7, 0, red[1]), (8, 0, red[0])] + [(i, 4, gold[0]) for i in (6, 7, 8, 9)]:       # the cord, and the eye it goes through
            img.putpixel((x0 + x, y0 + y), c)
        for j, row in enumerate(art_.strip('\n').split('\n')):
            for i, ch in enumerate(row):
                if ch in 'xr':
                    img.putpixel((x0 + 3 + i, y0 + 9 + j), ink if ch == 'x' else red[1])
    save(img, 'entity/hotel_fear_plates.png')

def big_digits(img, cx, cy, s, c, size=1, shade_=None):
    """A number out of the brass digits of the house, round about a point."""
    g = [DIGIT_[d].split('\n') for d in s]
    w = sum(5 * size + size for _ in g) - size
    x, cy = int(math.floor(cx - w / 2.0 + 0.5)), int(math.floor(cy + 0.5))
    for art_ in g:
        for j, row in enumerate(art_):
            for i, ch in enumerate(row):
                if ch != 'x':
                    continue
                for a in range(size):
                    for b in range(size):
                        px_, py_ = x + i * size + a, cy - 4 * size + j * size + b
                        if 0 <= px_ < img.width and 0 <= py_ < img.height:
                            img.putpixel((px_, py_), c(px_, py_) if callable(c) else c)
        x += 6 * size

@pic
def great_dial():
    """The dial of the great clock, twelve blocks and more across: a ring of enamel with thirteen numbers on it, and in the middle of it the night. A pixel of it is two of a block: what is as large as
    that the game draws in large pixels. Thirteen is at the upper edge."""
    n = 104
    img = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    m = (n - 1) / 2.0
    gold, enamel, night = [rgb(c) for c in ('6b4312', '9c6a1c', 'c9922c', 'e8bd4a', 'fbe58c')], [rgb(c) for c in ('cbb286', 'e4d3aa', 'f5ebcf')], [rgb(c) for c in ('1d1240', '2b1a5a', '3c2673', '4d338c')]
    for y in range(n):
        for x in range(n):
            dx, dy = x - m, y - m
            d, a = math.hypot(dx, dy), math.atan2(dx, -dy) / (2 * math.pi) % 1.0
            if d > 51.9:
                continue
            lit = -dx - dy
            if d > 47.5:                                                                   # the rim: light where the light comes from, dark on the other side
                k = 3 if lit > 26 else 1 if lit < -26 else 2
                c = gold[max(0, k - 1)] if d < 49 else gold[k + 1 if d < 50.4 and lit > 26 else k]
            elif d > 46.4:
                c = gold[0]
            elif d > 28:
                c = enamel[1 if d > 45 or d < 29.2 or _hash((x + y // 3) // 4, y // 2, 831) < 0.07 else 2]
                s_ = a * 13 % 1.0
                off = min(s_, 1 - s_) * d * 2 * math.pi / 13
                if 42 < d < 45.4 and off < 1.05:                                           # a stroke for each hour
                    c = rgb('a8222e') if round(a * 13) % 13 == 0 else rgb('4a3440')
            elif d > 26:
                c = gold[3 if lit > 14 else 1 if lit < -14 else 2]
            else:                                                                          # the night
                c = night[max(0, min(3, int(3.4 - d / 9.0 + (0.8 if _hash((x + y // 2) // 5, y // 3, 833) > 0.76 else -0.8 if _hash((x + y // 2) // 5, y // 3, 833) < 0.2 else 0.0))))]
            img.putpixel((x, y), c)
    for k in range(13):
        a = k / 13.0 * 2 * math.pi
        r = 35.8 - 0.7 * abs(math.sin(a)) * (k > 9)
        big_digits(img, m + 0.5 + math.sin(a) * r, m + 0.5 - math.cos(a) * r, str(k or 13), rgb('a8222e') if k == 0 else rgb('2a1f30'), 1)
    for x, y, big in ((40, 38, 1), (61, 35, 0), (66, 46, 1), (52, 44, 0), (33, 49, 0), (70, 57, 0), (58, 66, 1), (47, 61, 0), (64, 69, 0), (55, 30, 0), (37, 43, 0), (50, 72, 0), (73, 50, 0)):
        for i, j in ((0, 0),) + (((1, 0), (-1, 0), (0, 1), (0, -1)) if big else ()):
            img.putpixel((x + i, y + j), rgb('fffae2') if (i, j) == (0, 0) else rgb('a894dc'))
    moon = ('...cccc.', '..cccdd.', '.cccd...', 'cccd....', 'cccd....', 'cccd....', 'ccccd..c', '.ccccccc', '..cccdd.')       # and a moon, over the five
    for j, row in enumerate(moon):
        for i, ch in enumerate(row):
            if ch != '.':
                img.putpixel((34 + i, 58 + j), rgb('f5ebcf') if ch == 'c' else rgb('d8b45a'))
    save(img, 'entity/hotel_great_dial.png')
    # its hands, as his cane is: a shaft, a diamond, a point. 16 by 64 each, a pixel as large as those of the dial; they turn about the eighth pixel from below
    img = Image.new('RGBA', (32, 64), (0, 0, 0, 0))
    def hand(x0, ring, half, top):
        def wide(up):
            if abs(up) < 3.6:
                return 3.6 if abs(up) < 2 else 2.6
            if up < 0:
                return 1.6 if up > -7.6 else 0
            if abs(up - ring) < half:
                return max(1.6, half - abs(up - ring))
            return 1.6 if up < top - 1 else 0
        for y in range(64):
            for x in range(16):
                up, off = 55.5 - y, x - 7.5
                w = wide(up)
                if abs(off) >= w:
                    continue
                edge = abs(off) >= w - 1.0 or abs(off) >= wide(up + 1) or abs(off) >= wide(up - 1)
                c = rgb('3a1f10') if edge and (w > 2 or up > top - 3) else gold[4 if off < 0 else 2] if w < 2 else gold[3 if off < 0 else 1]
                if abs(up - ring) + abs(off) < half - 3.2:
                    c = night[1]
                img.putpixel((x0 + x, y), c)
    hand(0, 24, 6.4, 41); hand(16, 36, 5.4, 53)
    save(img, 'entity/hotel_great_hands.png')

@pic
def ghost_dial():
    """The dial that goes by when time is put back: nothing but light, in three strengths. And its two hands."""
    n = 64
    img = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    m = (n - 1) / 2.0
    light = {1: rgb('2c1a48'), 2: rgb('8a5ec4'), 3: rgb('fff0ff')}
    for y in range(n):
        for x in range(n):
            dx, dy = x - m, y - m
            d, a = math.hypot(dx, dy), math.atan2(dx, -dy) / (2 * math.pi) % 1.0
            s_ = a * 13 % 1.0; off = min(s_, 1 - s_) * d * 2 * math.pi / 13
            v = 3 if abs(d - 30.6) < 0.8 else 2 if abs(d - 17.5) < 0.55 or abs(d - 8.0) < 0.8 or 27 < d < 29.4 and off < 0.8 or 8 < d < 17.5 and off < 0.5 else 1 if d < 29.8 else 0
            if v:
                img.putpixel((x, y), light[v])
    small = {'0': 'xxx x.x x.x x.x xxx', '1': '.x. xx. .x. .x. xxx', '2': 'xx. ..x .x. x.. xxx', '3': 'xxx ..x .xx ..x xxx', '4': 'x.x x.x xxx ..x ..x', '5': 'xxx x.. xx. ..x xx.', '6': '.xx x.. xxx x.x xxx', '7': 'xxx ..x .x. .x. .x.', '8': 'xxx x.x xxx x.x xxx', '9': 'xxx x.x xxx ..x xx.'}
    for k in range(13):
        a, t = k / 13.0 * 2 * math.pi, str(k or 13)
        x0, y0 = int(round(m + 0.5 + math.sin(a) * 23.0 - (4 * len(t) - 1) / 2.0)), int(round(m + 0.5 - math.cos(a) * 23.0 - 2.5))
        for q, ch in enumerate(t):
            for j, row in enumerate(small[ch].split()):
                for i, dot in enumerate(row):
                    if dot == 'x':
                        img.putpixel((x0 + q * 4 + i, y0 + j), light[3])
    save(img, 'entity/hotel_ghost_dial.png')
    img = Image.new('RGBA', (32, 64), (0, 0, 0, 0))
    def beam(x0, high, ring):
        for y in range(64 - high, 64):
            for x in range(16):
                up, off = 63.5 - y, abs(x - 7.5)
                w = max(1.0, 5.0 - abs(up - ring)) if abs(up - ring) < 5 else 2.0 if ring < up < high - 4 else 1.0
                if off < w:
                    img.putpixel((x0 + x, y), light[2 if w > 1.5 and off < w - 1.0 else 3])
    beam(0, 58, 35); beam(16, 63, 42)
    save(img, 'entity/hotel_ghost_hands.png')

@pic
def bill():
    """What he presents: a sheet with sums on it and a red number under them, and one corner turned down. 10 by 14, as a sheet of the game's own would be."""
    ink = {'p': rgb('f5ebcf'), 'q': rgb('dcc89a'), 'd': rgb('b89c68'), 'k': rgb('4a3a48'), 'r': rgb('a8222e')}
    art_ = ('pppppppq..', 'prrrrrpdq.', 'pppppppddq', 'pkkkkpkkpq', 'pppppppppq', 'pkkkppkkpq', 'pppppppppq', 'pkkkkpkkpq', 'pppppppppq', 'ppppprrrrq', 'pppppprrpq', 'ppppprrrrq', 'pppppppppq', 'qqqqqqqqqd')
    img = Image.new('RGBA', (10, 14), (0, 0, 0, 0))
    for y, row in enumerate(art_):
        for x, ch in enumerate(row):
            if ch != '.':
                img.putpixel((x, y), ink[ch])
    save(img, 'entity/hotel_bill.png')


if __name__ == '__main__':
    for n, f in MADE.items():
        if not sys.argv[1:] or n in sys.argv[1:]:
            f()
