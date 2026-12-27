"""Those of the floors above the sixtieth number: the manager, his bills, the great hand, the luggage cart, the service door. hotel_mobs.py runs this file after hotel_mobs2.py.
Painted as one body each on the models of hotel/client/LateModels.java."""
from hotel_gui import DIGIT as DIGIT_
L_ = 'hotel/client/LateModels.java'

def polished(depth, along=1, fine=0.75, long=0.10):
    """Wood that has been polished for a hundred years: long quiet strokes that run on from one box into the next."""
    def g(t, seed):
        q = np.stack([t.p[:, k] * (long if k == along else fine) for k in range(3)], 1)
        return (noise3(q, 1.6, seed) - 0.5) * 2 * depth + (noise3(t.p, 7.0, seed + 5) - 0.5) * depth * 0.8
    return g

CASEWOOD = Stuff(('100203', '220706', '39100c', '521a12', '6e2819', '8c3b23', 'ae5834', 'd2855a', 'f0b88c'), n=26, round=0.28, contrast=1.05, grain=polished(0.10), rise=0.20, shade=0.42, lift=-0.05, rim=0.12)
INWARD = Stuff(('0a0204', '180507', '2a0a0c', '3e1210', '561d17', '702c20'), n=16, round=0.1, contrast=0.8, grain=polished(0.06), rise=0.08, shade=0.55, lift=-0.16)
TAILCOAT = Stuff(('030309', '070713', '0c0c1e', '13132c', '1b1b3c', '262650', '363668', '505084', '7a7aac'), n=26, round=0.50, contrast=1.10, grain=hanging(0.05), rise=0.22, shade=0.34, lift=-0.05, rim=0.12)
SATIN = Stuff(('0a0620', '150d36', '241850', '37276c', '4e3a88', '6c58a6', '9682c6', 'c8bae6'), n=22, round=0.45, contrast=1.5, grain=(3.0, 0.03), rise=0.16, shade=0.28, lift=-0.10, rim=0.08)
STARCHED = Stuff(('4c5068', '757a92', 'a0a4b6', 'c6c9d2', 'e4e5e6', 'f8f6ee', 'ffffff'), n=20, round=0.55, contrast=1.0, grain=(2.2, 0.02), rise=0.08, shade=0.32, lift=0.07, rim=0.05)
STRIPED = Stuff(('0c0c14', '181822', '262632', '363644', '4a4a5a', '626274', '808094'), n=18, round=0.60, contrast=1.1, grain=(2.6, 0.02), rise=0.10, shade=0.34, lift=-0.02)
PATENT = Stuff(('020206', '06060c', '0b0b14', '12121e', '1c1c2c', '2a2a3e', '40405a', '6a6a88', 'a4a4c4'), n=26, round=0.45, contrast=1.2, grain=None, rise=0.0, shade=0.30, lift=-0.16, rim=0.10)
GOLDEN = BRASSY.but(ramp=('2a1404', '55300a', '855a14', 'b48628', 'dbb04a', 'f4d880', 'fff6cc'), n=22, lift=0.02, contrast=1.35, round=0.7, rim=0.08)
BLUED = Stuff(('04060e', '0a0e1c', '121a30', '1e2a48', '2e4068', '48608e', '7690b8', 'b8cce4'), n=20, round=0.45, contrast=1.5, grain=None, rise=0.06, shade=0.22, lift=-0.04, rim=0.12)
WINE = Stuff(('1c0208', '38060f', '5a0e1a', '7e1c28', 'a4343c', 'c85c58', 'e89484'), n=18, round=0.7, contrast=1.3, grain=(1.8, 0.04), rise=0.04, shade=0.28, lift=0.0, rim=0.06)
CREAMY = Stuff(('8a7450', 'b09a70', 'd0bc92', 'e8d8b4', 'f6ecd2', 'fffaec'), n=16, round=0.1, contrast=0.6, grain=(4.0, 0.03), rise=0.04, shade=0.14, lift=0.12)

INK_, RED_ = (26, 22, 34, 255), (172, 28, 34, 255)
MANAGER_EYES = ((255, 196, 92), (196, 140, 255), (255, 92, 72))

def as_light(g):
    """What is drawn over a thing as light is added to what is there, and nobody asks how opaque it is: whatever is half there is half as bright."""
    img = g if isinstance(g, Image.Image) else None
    w, h = (img.size if img else (g.w, g.h))
    for y in range(h):
        for x in range(w):
            c = img.getpixel((x, y)) if img else g.px[x, y]
            if c[3] < 255:
                k = c[3] / 255.0
                c = (int(c[0] * k), int(c[1] * k), int(c[2] * k), 255 if c[3] else 0)
                if img:
                    img.putpixel((x, y), c)
                else:
                    g.px[x, y] = c
    return g

# ------------------------------------------------------------------------------------------------ the great hand
HAND_LIGHT = (255, 206, 118)

# ------------------------------------------------------------------------------------------------ a cart to keep
# ------------------------------------------------------------------------------------------------ the rest of the livery
@mob
def livery_lower():
    f = Form.read('hotel/client/HotelWorn.java', 'Trousers')
    f.lay('.*', TROUSER.but(round=0.5, lift=0.03, grain=(2.6, 0.03))); f.lay('body', LACQUER.but(lift=0.05)); f.paint()
    def trousers(t):
        side = t.face not in ('top', 'bottom')
        if not side:
            return 'clear'
        outer = 'right' if t.part.startswith('right') else 'left'
        if t.part.startswith(('right_leg', 'left_leg')):
            if t.face == outer and t.fx in (1, 2):
                return G_(7.6 - t.fy * 0.18 if t.fx == 1 else 5.6 - t.fy * 0.15)            # the stripe
            if t.part.endswith('.1'):
                return G_(6.6 - (t.fx % 3) * 0.4) if t.fy == 1 else 0.04                   # what is turned up at the foot is piped
            if t.face in ('front', 'back') and t.fx == 1:
                return 0.10                                                                # the crease
            if t.face in ('front', 'back') and t.fx == 2:
                return -0.05
        if t.part == 'body':
            if t.fy == 0:
                return G_(6.8 - (t.fx % 4) * 0.4)
            if t.face == 'front' and t.fx in (3, 4) and t.fy < 3:
                return G_(8.4 if (t.fx, t.fy) == (3, 1) else 6.4)
        return None
    f.over(trousers)
    f.save('entity/hotel_livery_trousers.png')
    f = Form.read('hotel/client/HotelWorn.java', 'Shoes')
    f.lay('.*', PATENT.but(lift=-0.06)); f.lay([r'right_leg\.2', r'left_leg\.2'], KID.but(lift=0.10)); f.paint()
    def shoes(t):
        side = t.face not in ('top', 'bottom')
        outer = 'right' if t.part.startswith('right') else 'left'
        if t.part.endswith('.2'):                                                          # the spats
            if not side:
                return 'clear'
            if t.face == outer and t.fx == 1:
                return (28, 26, 38, 255) if t.fy in (0, 2) else None
            return -0.14 if t.fy == t.fh - 1 and t.face != 'front' else -0.08 if t.face == 'front' and t.fx in (1, 2) and t.fy == 2 else None
        if t.part.endswith('.1'):
            if t.face == 'top':
                return (206, 212, 238, 255) if (t.fx, t.fy) in ((1, 1), (1, 0)) else (120, 124, 160, 255) if (t.fx, t.fy) == (2, 1) else None
            return 'clear' if t.face == 'bottom' else None
        if side:
            return (74, 40, 22, 255) if t.fx % 5 else (54, 28, 14, 255)                    # a welt
        if t.face == 'bottom':
            return (40, 22, 14, 255) if t.fy < 4 else (24, 14, 12, 255)
        return None
    f.over(shoes)
    f.save('entity/hotel_livery_shoes.png')

# ------------------------------------------------------------------------------------------------ what lies, hangs and flies
NAVY_ = WOOD['navy']

@mob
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

@mob
def fear_plates():
    """A sign to a fear, as it hangs on the handle of the door behind which it is: 16 by 24, half a pixel to a texel."""
    img = Image.new('RGBA', (80, 48), (0, 0, 0, 0))
    for n, art_ in enumerate(FEAR_SIGNS):
        x0, y0 = n % 5 * 16, n // 5 * 24
        for y in range(3, 24):
            for x in range(16):
                corner = (x in (0, 15)) + (y in (3, 23))
                if corner == 2:
                    continue
                e = min(x, 15 - x, y - 3, 23 - y)
                c = tone(DYE['purple'], 2.4 if (x + y) > 24 else 3.6) if e == 0 else tone(PAPER, 9.0 - (x + y) * 0.06 + (nz(x + n * 16, y, 821, 7, 7) - 0.5) * 0.9) if e > 1 else tone(BRASS, 7.4 if x + y < 20 else 5.0)
                img.putpixel((x0 + x, y0 + y), c)
        for y in range(0, 7):                                                              # the cord, and the eye it goes through
            for x in (6, 9):
                if 0 < y < 4:
                    img.putpixel((x0 + x, y0 + y), tone(DYE['red'], 6.0 if x == 6 else 4.0))
        img.putpixel((x0 + 7, y0), tone(DYE['red'], 7.0)); img.putpixel((x0 + 8, y0), tone(DYE['red'], 5.0))
        for x in (6, 7, 8, 9):
            img.putpixel((x0 + x, y0 + 4), tone(BRASS, 5.0)); img.putpixel((x0 + x, y0 + 5), tone(PAPER, 4.5))
        rows(img, x0 + 3, y0 + 9, art_, {'x': (DYE['black'], 2.5), 'r': (DYE['red'], 5.0)})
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

@mob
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

@mob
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

@mob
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
