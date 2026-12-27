"""The guards of a stranger kind: the door to nowhere, the hungry rug, the scarecrow. Painted by hand as the game's own blocks are: one texel is one sixteenth of a block, four to six tones to a colour, set in
clusters, light from above and from the left.
    python3 tools/guard_strange_tex.py [name ...]"""
import random, sys
from PIL import Image
from px import save, rgb

MADE = {}
def made(f):
    MADE[f.__name__] = f
    return f
CLEAR = (0, 0, 0, 0)

class Board:
    """A piece of a sheet that is painted on by its own coordinates, from its upper left corner; whatever would fall beside it does not."""
    def __init__(self, w, h, img=None, x=0, y=0):
        self.w, self.h, self.x, self.y = w, h, x, y
        self.img = img or Image.new('RGBA', (w, h), CLEAR)
    def part(self, x, y, w, h):
        return Board(w, h, self.img, self.x + x, self.y + y)
    def dot(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.img.putpixel((self.x + x, self.y + y), c)
    def at(self, x, y):
        return self.img.getpixel((self.x + x, self.y + y))
    def box(self, x0, y0, x1, y1, c):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                self.dot(x, y, c)
    def fill(self, c):
        self.box(0, 0, self.w - 1, self.h - 1, c)
    def strokes(self, box, tones, seed, many=0.5, long=(2, 5), across=False):
        """The grain of a board: short strokes of a neighbouring tone along it, with room between them."""
        r = random.Random(seed); x0, y0, x1, y1 = box
        for a in range(y0, y1 + 1) if across else range(x0, x1 + 1):
            b, end = (x0, x1) if across else (y0, y1)
            b += r.randint(0, 4)
            while b <= end:
                n = r.randint(*long)
                if r.random() < many:
                    t = r.choice(tones)
                    for k in range(b, min(end, b + n - 1) + 1):
                        self.dot(*((k, a) if across else (a, k)), t)
                b += n + r.randint(1, 5)

def faces(sheet, u, v, w, h, d):
    """The six faces of a box of a creature's model, as they lie on its skin; each as whoever looks at it sees it."""
    return {'top': sheet.part(u + d, v, w, d), 'bottom': sheet.part(u + d + w, v, w, d), 'right': sheet.part(u, v + d, d, h), 'front': sheet.part(u + d, v + d, w, h),
            'left': sheet.part(u + d + w, v + d, d, h), 'back': sheet.part(u + 2 * d + w, v + d, w, h)}

def ramp(*hexes):
    return [rgb(h) for h in hexes]

# ------------------------------------------------------------------------------------------------ the door
LACQUER = ramp('2a1d50', '473278', '58408a', '6d539f', '8269b1', '9b84c5')
CASING = ramp('24160c', '38230f', '4a3018', '5e4023', '7a5530')
BRASS = ramp('6e4212', 'a87424', 'd9a441', 'f7dc8a')

def leaf(b, handle_left):
    """One side of the leaf: as in the corridors of the hotel, but that its number is gone. The lacquer has not faded where it was; of the two screws one is there still."""
    L, Y, w, h = LACQUER, BRASS, b.w, b.h
    b.fill(L[3]); b.strokes((1, 1, w - 2, h - 2), (L[2],), 5, 0.45)
    b.box(0, 0, w - 1, 0, L[4]); b.box(0, 0, 0, h - 1, L[4]); b.box(w - 1, 1, w - 1, h - 1, L[1]); b.box(0, h - 1, w - 1, h - 1, L[1])
    for y0, y1, seed in ((2, 14, 12), (19, 26, 21)):
        b.box(2, y0, w - 3, y1, L[2]); b.strokes((4, y0 + 2, w - 4, y1 - 1), (L[1], L[3]), seed, 0.5)
        b.box(3, y0 + 1, w - 4, y0 + 1, L[3]); b.box(3, y0 + 1, 3, y1 - 1, L[3])
        b.box(2, y0, w - 3, y0, L[0]); b.box(2, y0, 2, y1 - 1, L[0]); b.box(2, y1, w - 3, y1, L[4]); b.box(w - 3, y0 + 1, w - 3, y1, L[4])
    b.box(4, 5, 9, 7, L[5]); b.box(4, 7, 9, 7, L[4]); b.dot(4, 6, Y[2]); b.dot(9, 6, L[1])
    x, way = (1, 1) if handle_left else (w - 2, -1)
    b.box(x, 15, x, 20, Y[1]); b.box(x, 15, x, 16, Y[2]); b.dot(x, 20, Y[0])
    b.box(min(x, x + 2 * way), 17, max(x, x + 2 * way), 17, Y[3]); b.dot(x + way, 18, Y[0]); b.dot(x + 2 * way, 18, Y[0])
    hinge = w - 1 if handle_left else 0
    for y in (4, 23):
        b.dot(hinge, y, Y[2]); b.dot(hinge, y + 1, Y[0])

@made
def nowhere_door():
    s = Board(64, 64); L, C = LACQUER, CASING
    # ---- the leaf, 14 x 30 x 2
    f = faces(s, 0, 0, 14, 30, 2)
    leaf(f['front'], False); leaf(f['back'], True)
    f['top'].fill(L[4]); f['top'].box(0, 1, 13, 1, L[3]); f['bottom'].fill(L[0])
    f['right'].fill(L[3]); f['right'].strokes((0, 0, 1, 29), (L[2],), 7); f['left'].fill(L[1]); f['left'].strokes((0, 0, 1, 29), (L[2],), 9)
    # ---- the frame: two posts, 1 x 32 x 4, and what lies on them, 14 x 1 x 4
    for u, seed, sunny in ((32, 31, True), (42, 47, False)):
        f = faces(s, u, 0, 1, 32, 4)
        for n, tone, by in (('front', 3 if sunny else 1, (C[2],)), ('back', 1 if sunny else 3, (C[2],)), ('right', 2, (C[1], C[3])), ('left', 2, (C[1], C[3]))):
            f[n].fill(C[tone]); f[n].strokes((0, 1, f[n].w - 1, 30), by, seed + len(n), 0.6, (3, 7))
            f[n].box(0, 0, f[n].w - 1, 0, C[4]); f[n].box(0, 31, f[n].w - 1, 31, C[1])
        f['left' if sunny else 'right'].box(0, 0, 3, 31, C[1]); f['left' if sunny else 'right'].strokes((0, 1, 3, 31), (C[0], C[2]), seed + 3, 0.5, (3, 7))
        f['top'].fill(C[4]); f['top'].box(0, 2, 0, 3, C[3]); f['bottom'].fill(C[0])
    f = faces(s, 0, 36, 14, 1, 4)
    f['front'].fill(C[4]); f['back'].fill(C[4]); f['front'].strokes((0, 0, 13, 0), (C[3],), 3, 0.7, (2, 4), True); f['back'].strokes((0, 0, 13, 0), (C[3],), 6, 0.7, (2, 4), True)
    f['top'].fill(C[4]); f['top'].strokes((0, 0, 13, 3), (C[3],), 11, 0.7, (3, 6), True); f['bottom'].fill(C[1])
    # (a corner of plain white: what is behind the door, and the light under it, is drawn with it, in colours of its own)
    s.box(60, 60, 63, 63, (255, 255, 255, 255))
    save(s.img, 'entity/nowhere_door.png')

@made
def nowhere_door_item():
    """The same door as doors lie in a pocket, and light under it."""
    b = Board(16, 16); L, Y = LACQUER, BRASS
    b.box(3, 1, 12, 13, L[3]); b.box(3, 1, 12, 1, L[4]); b.box(3, 1, 3, 13, L[4]); b.box(12, 2, 12, 13, L[1])
    for y0, y1 in ((2, 7), (9, 12)):
        b.box(5, y0 + 1, 10, y1, L[2]); b.box(4, y0, 10, y0, L[0]); b.box(4, y0, 4, y1, L[0]); b.box(11, y0, 11, y1, L[3])
    b.box(6, 4, 9, 5, L[5]); b.box(6, 5, 9, 5, L[4]); b.dot(8, 7, L[1]); b.dot(6, 11, L[1]); b.dot(9, 10, L[3])
    b.box(10, 8, 11, 8, Y[3]); b.dot(11, 7, Y[2]); b.dot(11, 9, Y[0])
    b.dot(3, 3, Y[2]); b.dot(3, 4, Y[0]); b.dot(3, 10, Y[2]); b.dot(3, 11, Y[0])
    b.box(3, 14, 12, 14, rgb('ffd98a')); b.box(5, 14, 10, 14, rgb('fff3c4'))
    save(b.img, 'item/nowhere_door.png')

# ------------------------------------------------------------------------------------------------ the rug
WINE = ramp('4f121e', '6b1b2a', '852737', '9f3a47')
YARN = ramp('a99368', 'cdb98a', 'e9dab0')
EDGE = ramp('151c3a', '222c54', '33406f')
THREAD = ramp('8a5a1a', 'b98526', 'dcab3c')
JUTE = ramp('6a5434', '86703f', 'a08a55', 'b9a26c')
# what is woven into the middle of it. As it lies there, a figure like any other; stood on its end it has teeth
FIGURE = ('.gggggggg.',
          'geeeneeeng',
          'gnennnenng',
          'gnnnnnnnng',
          'gnnnnnnnng',
          'gnnennneng',
          'gneeeneeeg',
          '.gggggggg.')

def pile(b, seed, x0=0, y0=0, x1=15, y1=15):
    """The red of it: one tone, and patches of the next, two threads wide."""
    r = random.Random(seed)
    b.box(x0, y0, x1, y1, WINE[2])
    for y in range(y0, y1 + 1):
        for x in range(x0 - (y % 2), x1 + 1, 2):
            k = r.random(); t = WINE[1] if k < 0.17 else WINE[3] if k > 0.86 else None
            if t:
                for q in (x, x + 1):
                    if x0 <= q <= x1:
                        b.dot(q, y, t)

def weave(b):
    """Its back: coarse thread, line by line."""
    b.fill(JUTE[2])
    for y in range(0, 16, 2):
        b.box(0, y, 15, y, JUTE[1]); b.strokes((0, y, 15, y), (JUTE[0], JUTE[2]), 83 + y, 0.5, (2, 4), True)

def figure(b, x0, y0, turned=False):
    ink = {'g': THREAD[1], 'n': EDGE[0], 'e': YARN[2]}
    for y, row in enumerate(FIGURE):
        for x, c in enumerate(row):
            if c != '.':
                t = THREAD[2] if c == 'g' and y < 4 else ink[c]
                b.dot(*((x0 + y, y0 + x) if turned else (x0 + x, y0 + y)), t)

def rug_top(b):
    """As it lies: fringe at two ends, a dark edge, a line of yellow, the red, and the figure."""
    pile(b, 71)
    b.box(0, 1, 15, 1, EDGE[1]); b.box(0, 14, 15, 14, EDGE[1]); b.box(0, 1, 0, 14, EDGE[1]); b.box(15, 1, 15, 14, EDGE[0])
    for x, y in ((3, 1), (4, 1), (10, 1), (6, 14), (7, 14), (0, 5), (0, 6), (0, 11)):
        b.dot(x, y, EDGE[2])
    b.box(1, 2, 14, 2, THREAD[1]); b.box(1, 13, 14, 13, THREAD[1]); b.box(1, 2, 1, 13, THREAD[1]); b.box(14, 2, 14, 13, THREAD[1])
    for x, y in ((2, 2), (3, 2), (9, 2), (1, 7), (1, 8), (12, 13), (14, 10)):
        b.dot(x, y, THREAD[0])
    figure(b, 4, 3, True)
    for x in range(16):
        # (two threads and a gap)
        for y, k in ((0, x), (15, x + 1)):
            b.dot(x, y, CLEAR if k % 3 == 2 else YARN[2 if k % 3 == 0 else 1])

@made
def hungry_rug():
    """The rug rolled up about somebody: a side of it with the figure, one without, its back, and the rug itself; under them its upper edge, and the fringe where it ends."""
    s = Board(64, 32)
    for u, seed, drawn in ((0, 73, True), (16, 79, False)):
        b = s.part(u, 0, 16, 16); pile(b, seed)
        b.box(0, 0, 15, 0, EDGE[1]); b.box(0, 1, 15, 1, THREAD[1]); b.box(0, 14, 15, 14, THREAD[1]); b.box(0, 15, 15, 15, EDGE[0])
        for x in (2, 3, 9, 13):
            b.dot((x + seed) % 16, 0, EDGE[2]); b.dot((x * 3 + seed) % 16, 1, THREAD[2]); b.dot((x * 5 + seed) % 16, 14, THREAD[0])
        if drawn:
            figure(b, 3, 4)
    weave(s.part(32, 0, 16, 16))
    rug_top(s.part(48, 0, 16, 16))
    # (whatever of its fringe would be seen from above is not there: there it is folded under)
    b = s.part(0, 16, 16, 1); b.fill(EDGE[2]); [b.dot(x, 0, EDGE[1]) for x in (1, 2, 7, 11, 12)]
    b = s.part(16, 16, 1, 16)
    for y in range(16):
        b.dot(0, y, CLEAR if y % 3 == 2 else YARN[2 if y % 3 == 0 else 1])
    save(s.img, 'entity/hungry_rug.png')

@made
def hungry_rug_block():
    b = Board(16, 16); rug_top(b); save(b.img, 'block/hungry_rug.png')
    # its edge, one texel high: along the sides dark, at the two ends the fringe
    b = Board(16, 16); b.box(0, 15, 15, 15, EDGE[1]); [b.dot(x, 15, EDGE[0]) for x in (0, 5, 6, 12, 15)]
    for x in range(16):
        b.dot(x, 13, CLEAR if x % 3 == 2 else YARN[1 if x % 3 == 0 else 0])
    save(b.img, 'block/hungry_rug_side.png')
    b = Board(16, 16); weave(b); save(b.img, 'block/hungry_rug_back.png')

# ------------------------------------------------------------------------------------------------ the scarecrow
SACK = ramp('6b5433', '8a6d43', 'a58654', 'bb9b66', 'cfb380')
HAY = ramp('7d5c12', 'a37e1c', 'c49f2c', 'dcbc4a', 'eed77c')
COAT = ramp('1d2433', '293247', '36415a', '45516d', '566381')
CLOTH = ramp('2c2017', '3d2d20', '4f3b29', '624a34')
PATCH = ramp('6e3a20', '8f5129', 'ad6a35')
ROPE = ramp('7a6538', 'a89058', 'cdb980')
VOID = rgb('08070b')

def cloth(b, c, seed, sunny=0):
    """Worn stuff: one tone, folds two or three columns wide, a light edge above and a dark one below. sunny: 1 for the side the light falls on, -1 for the one it does not."""
    n = 2 + sunny * (1 if len(c) > 4 else 0); b.fill(c[n]); r = random.Random(seed)
    x = r.randint(0, 2)
    while x < b.w:
        y0 = r.randint(1, max(1, b.h // 3)); y1 = r.randint(b.h * 2 // 3, b.h - 1); b.box(x, y0, x, y1, c[n - 1])
        if r.random() < 0.5: b.box(x + 1, y0 + 1, x + 1, y0 + max(1, (y1 - y0) // 2), c[min(n + 1, len(c) - 1)])
        x += r.randint(3, 4)
    b.box(0, 0, b.w - 1, 0, c[min(n + 1, len(c) - 1)])

def straw(b, y0, seed):
    """What sticks out of a sleeve: a few stalks, no two beside each other of one length or of one tone."""
    for x in range(b.w):
        long, t = ((3, 2), (1, 1), (2, 3), (3, 1), (2, 2))[(x + seed) % 5]
        b.box(x, y0, x, b.h - 1, CLEAR); b.box(x, y0, x, y0 + long - 1, HAY[t]); b.dot(x, y0, HAY[max(0, t - 1)])

def patched(b, x, y, w, h):
    b.box(x, y, x + w - 1, y + h - 1, PATCH[1]); b.box(x, y, x + w - 1, y, PATCH[2]); b.box(x, y + h - 1, x + w - 1, y + h - 1, PATCH[0])

def limb(s, u, v, c, seed, cuff, patch=None):
    """An arm or a leg, 4 x 12 x 4, with straw in it."""
    f = faces(s, u, v, 4, 12, 4)
    for k, (n, sunny) in enumerate((('front', 0), ('left', -1), ('back', 0), ('right', 1 if len(c) > 4 else 0))):
        b = f[n]; cloth(b.part(0, 0, 4, 9), c, seed + k * 7, sunny); b.box(0, 8, 3, 8, c[0] if sunny < 0 else c[1]); straw(b, 9, seed + k)
        if cuff: b.box(0, 7, 3, 7, c[3])
        if patch and n in patch: patched(b, *patch[n])
    f['top'].fill(c[3]); f['bottom'].fill(CLEAR)

@made
def scarecrow():
    s = Board(64, 64)
    # ---- the head: a sack with a rope round it. Two holes to look out of, and somebody has sewn its mouth up
    f = faces(s, 0, 0, 8, 8, 8)
    for n, seed, tone in (('front', 3, 3), ('right', 5, 3), ('left', 9, 2), ('back', 13, 2)):
        b = f[n]; b.fill(SACK[tone]); r = random.Random(seed)
        for _ in range(7):
            x, y = r.randint(0, 6), r.randint(1, 5); b.box(x, y, x + 1, y, SACK[tone - 1 if r.random() < 0.65 else min(4, tone + 1)])
        b.box(0, 0, 7, 0, SACK[min(4, tone + 1)]); b.box(0, 6, 7, 6, SACK[tone - 1]); b.box(0, 7, 7, 7, ROPE[1]); [b.dot(x, 7, ROPE[0 if x % 3 == 0 else 2 if x % 3 == 1 else 1]) for x in range(8)]
    b = f['front']
    b.box(0, 1, 7, 5, SACK[3]); b.box(0, 4, 0, 5, SACK[2]); b.box(7, 1, 7, 5, SACK[2]); b.box(3, 1, 4, 1, SACK[4]); b.box(3, 3, 3, 3, SACK[2])
    b.box(1, 2, 2, 3, VOID); b.box(5, 2, 6, 3, VOID)
    b.box(2, 5, 5, 5, SACK[0]); b.dot(1, 4, SACK[0]); b.dot(6, 4, SACK[0]); b.dot(3, 6, SACK[0]); b.dot(5, 6, SACK[0])
    for n in ('left', 'right'):                                                              # the seam
        for y in range(1, 6): f[n].dot(4, y, SACK[0 if y % 2 else 1])
    f['top'].fill(SACK[3]); f['bottom'].fill(SACK[0])
    # ---- the hat: plaited straw with a ribbon about it
    f = faces(s, 32, 0, 8, 4, 8)
    for n, tone in (('front', 2), ('right', 3), ('left', 1), ('back', 2)):
        b = f[n]; b.fill(HAY[tone]); [b.dot(x, y, HAY[tone + (1 if (x + y) % 4 == 0 else -1)]) for x in range(8) for y in range(3) if (x + y) % 2 == 0 and (x * 5 + y * 3 + len(n)) % 3 == 0]
        b.box(0, 0, 7, 0, HAY[tone + 1]); b.box(0, 3, 7, 3, CLOTH[1]); b.dot(5, 3, CLOTH[3])
    b = f['top']; b.fill(HAY[3]); b.box(1, 1, 6, 6, HAY[2]); b.box(2, 2, 5, 5, HAY[3]); b.box(3, 3, 4, 4, HAY[1]); b.box(0, 7, 7, 7, HAY[2]); b.box(7, 0, 7, 7, HAY[2]); f['bottom'].fill(HAY[0])
    f = faces(s, 0, 32, 12, 1, 12)
    for n, light, dark in (('top', 3, 2), ('bottom', 1, 0)):
        b = f[n]; b.fill(HAY[dark]); b.box(1, 1, 10, 10, HAY[light]); b.box(2, 2, 9, 9, HAY[dark])
        for x, y in ((3, 1), (4, 1), (8, 1), (1, 4), (1, 8), (10, 3), (10, 6), (10, 7), (5, 10), (6, 10)): b.dot(x, y, HAY[dark])
        for x, y in ((2, 0), (3, 0), (9, 0), (0, 6), (11, 2), (11, 9), (7, 11), (8, 11)): b.dot(x, y, HAY[light])
        # (its rim is frayed)
        for x, y in ((0, 0), (11, 0), (0, 11), (11, 11), (6, 0), (0, 3), (11, 5), (3, 11), (10, 11)): b.dot(x, y, CLEAR)
    for n in ('front', 'back', 'left', 'right'):
        f[n].fill(HAY[1]); [f[n].dot(x, 0, HAY[2]) for x in (2, 3, 7, 8)]; f[n].dot(0, 0, CLEAR); f[n].dot(11, 0, CLEAR)
    # ---- the coat, and what is under it: straw at the neck, a rope about the waist
    f = faces(s, 16, 16, 8, 12, 4)
    for n, seed, sunny in (('front', 21, 0), ('back', 23, 0), ('right', 25, 1), ('left', 27, -1)):
        cloth(f[n], COAT, seed, sunny)
    b = f['front']
    b.box(3, 0, 4, 0, HAY[3]); b.dot(2, 0, HAY[2]); b.dot(3, 1, HAY[2]); b.dot(4, 1, HAY[1]); b.dot(5, 0, HAY[1])
    b.box(1, 0, 1, 1, COAT[4]); b.dot(2, 1, COAT[4]); b.dot(2, 2, COAT[4]); b.box(6, 0, 6, 1, COAT[3]); b.dot(5, 1, COAT[3]); b.dot(5, 2, COAT[3]); b.dot(3, 2, COAT[0]); b.dot(4, 2, COAT[0])
    b.box(4, 3, 4, 11, COAT[0]); [b.dot(3, y, BRASS[2]) for y in (4, 7)]; patched(b, 5, 5, 2, 3)
    for n in ('front', 'back', 'right', 'left'):
        w = f[n].w; f[n].box(0, 10, w - 1, 10, ROPE[1]); [f[n].dot(x, 10, ROPE[2 if x % 3 == 0 else 0 if x % 3 == 2 else 1]) for x in range(w)]
    b.box(2, 10, 3, 11, ROPE[2]); b.dot(2, 11, ROPE[0])
    f['top'].fill(COAT[3]); f['top'].box(2, 1, 5, 2, HAY[1]); f['bottom'].fill(COAT[0])
    f = faces(s, 0, 45, 10, 5, 6)
    for n, seed, sunny in (('front', 31, 0), ('back', 33, 0), ('right', 35, 1), ('left', 37, -1)):
        b = f[n]; cloth(b, COAT, seed, sunny); r = random.Random(seed); b.box(0, 0, b.w - 1, 0, COAT[2 + sunny])
        for x in range(b.w):
            k = r.choice((0, 0, 0, 1, 1, 2)); [b.dot(x, 4 - y, CLEAR) for y in range(k)]; b.dot(x, 4 - k, COAT[1 + max(0, sunny)] if k < 2 else COAT[1])
    f['front'].box(5, 0, 5, 4, COAT[0]); f['front'].dot(5, 4, CLEAR); f['top'].fill(COAT[1]); f['bottom'].fill(CLEAR)
    # ---- arms and legs
    limb(s, 40, 16, COAT, 41, True); limb(s, 32, 48, COAT, 51, True, {'front': (1, 3, 2, 3), 'left': (0, 3, 2, 3)})
    limb(s, 0, 16, CLOTH, 61, False, {'front': (1, 4, 3, 3)}); limb(s, 48, 48, CLOTH, 71, False)
    # (and in the middle of what sticks out of each of them, more of it)
    f = faces(s, 32, 12, 2, 2, 2)
    for n in f: f[n].fill(HAY[1])
    for n in ('front', 'back', 'left', 'right', 'bottom'): f[n].dot(0, 1, HAY[2]); f[n].dot(1, 0, HAY[0])
    # ---- what is left on the ground
    b = s.part(48, 32, 16, 16); r = random.Random(11)
    for k in range(16):
        x, y = 1 + k % 4 * 3 + r.randint(0, 2), 1 + k // 4 * 3 + r.randint(0, 2); t = HAY[r.choice((1, 2, 2, 3))]; way = r.choice(((1, 0), (0, 1), (1, 1), (1, -1)))
        for q in range(r.randint(2, 4) if abs(x - 7) + abs(y - 7) < 9 else 0):
            if 1 <= x + way[0] * q <= 14 and 1 <= y + way[1] * q <= 14: b.dot(x + way[0] * q, y + way[1] * q, t)
    save(s.img, 'entity/scarecrow.png')

ICON = ('''
................
.....HHHHhh.....
.....RRRRRr.....
...HHHhHHhhhh...
.....SSSSSs.....
.....SESSEs.....
.....SsMMss.....
.ycCCCyYYcCCcy..
yYcCCCCaCCCCcYy.
.y.yaCcaPcay.y..
....aCcaPca.....
....oOoOOoo.....
....aCcaCca.....
....a.aW.ca.....
......WWw.......
......WWw.......
''').strip('\n').split('\n')

@made
def scarecrow_item():
    ink = {'H': HAY[3], 'h': HAY[2], 'R': CLOTH[2], 'r': CLOTH[1], 'S': SACK[3], 's': SACK[2], 'E': VOID, 'M': SACK[0], 'Y': HAY[3], 'y': HAY[2], 'C': COAT[3], 'c': COAT[2], 'a': COAT[1], 'P': PATCH[1],
           'O': ROPE[2], 'o': ROPE[1], 'W': CASING[4], 'w': CASING[2]}
    b = Board(16, 16)
    for y, row in enumerate(ICON):
        for x, c in enumerate(row):
            if c != '.': b.dot(x, y, ink[c])
    save(b.img, 'item/scarecrow.png')

if __name__ == '__main__':
    for n in sys.argv[1:] or list(MADE):
        MADE[n]()
