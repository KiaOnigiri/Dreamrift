"""The storyteller: a rocking chair with a patched cushion, a shawl over one arm and a candle on the other. The book that sits in it is drawn by guard/shade/client/StorytellerRenderer.java, and stands here only for the
pocket. Its front looks north. Boxes by by_hand.py.
    python3 tools/storyteller_tex.py"""
import random
from by_hand import Thing, CLEAR, ramp, rgb

WOOD = ramp('2a180c', '402714', '573820', '6e4a2b', '875f39', 'a27a4c')
BRASS = ramp('6e4212', 'a87424', 'd9a441', 'f7dc8a')
WAX = ramp('b59c78', 'd8c49c', 'efe2c2', 'fffaf0')
FIRE = ramp('d9782a', 'f7b043', 'ffe08a', 'fffbe0')
QUILT = [ramp('6b2230', '8f3340', 'b04a50', 'cc6a66'), ramp('8a5a1e', 'b57d2c', 'd6a146', 'ecc874'), ramp('26365e', '364d80', '4b68a0', '6d8cc0'),
         ramp('2f5040', '43705a', '5c9074', '82b096'), ramp('4b2f6b', '66458c', '8460ac', 'a686c8'), ramp('9a8a6a', 'bfae8a', 'dccfae', 'f2e9d0')]
SHAWL = ramp('2b2350', '3f3472', '574a94', '7567b4', '9a8fd0')
CREAM = ramp('b9a888', 'e0d3b2', 'f6edd4')
NIGHT = ramp('1c1238', '2a1e52', '3d2d72', '56438f', '7360ad')
PAGE = ramp('a8906a', 'd3c19a', 'efe3c6', 'fffaea')


def wood(seed, tone=3):
    """A board, its grain along it; a stick one texel thick is of short lengths of one tone."""
    def f(b, s):
        w, h = b.w, b.h; t = tone - (s == 'd'); r = random.Random(seed * 31 + ord(s)); b.fill(WOOD[t])
        if min(w, h) == 1:
            n, i = max(w, h), 0
            while i < n:
                k = r.randint(1, 4); c = WOOD[min(5, t + r.choice((-1, 0, 0, 1)))]
                for j in range(i, min(n, i + k)):
                    b.dot(*((0, j) if h >= w else (j, 0)), c)
                i += k
            b.dot(0, 0, WOOD[min(5, t + 1)])
            return
        b.strokes((0, 0, w - 1, h - 1), (WOOD[t - 1], WOOD[t - 1], WOOD[min(5, t + 1)]), seed + ord(s), .55, (2, 6), across=h < w)
        b.box(0, 0, w - 1, 0, WOOD[min(5, t + 1)]); b.box(0, h - 1, w - 1, h - 1, WOOD[t - 1])
        for x in range(w):
            if r.random() < .25:
                b.dot(x, 0, WOOD[t])
    return f


def patch(b, x, y, w, h, c, kind):
    b.box(x, y, x + w - 1, y + h - 1, c[2])
    for i in range(w):
        for j in range(h):
            if kind == 0 and (i + j) % 2 == 0: b.dot(x + i, y + j, c[1])         # a check
            elif kind == 1 and i % 2 == 0: b.dot(x + i, y + j, c[3])              # stripes
            elif kind == 2: b.dot(x + i, y + j, c[1])                             # a dot
    if kind == 2:
        b.dot(x + w // 2, y + h // 2, c[3]); b.dot(x + w // 2 - 1, y + h // 2, c[2])
    b.dot(x, y, c[3]); b.dot(x + w - 1, y + h - 1, c[0])


def quilt(b, s):
    for j, y in enumerate(range(0, b.h, 3)):
        for i, x in enumerate(range(0, b.w, 3)):
            patch(b, x, y, min(3, b.w - x), min(3, b.h - y), QUILT[(i * 2 + j * 3 + 1) % 6], (i + 2 * j + 1) % 3)
    if s == 'd':
        b.fill(QUILT[0][0])
    elif s != 'u':
        for x in range(b.w):
            b.dot(x, 0, QUILT[0][2 - x % 2]); b.dot(x, b.h - 1, QUILT[0][x % 2])


def shawl(first=0, fringe=False):
    """Knitted: rows of little loops, a band of cream, and tassels at the end of it."""
    def f(b, s):
        for y in range(b.h):
            for x in range(b.w):
                q = y + first
                b.dot(x, y, CREAM[1 + (x + 1) % 2] if q % 6 == 1 else SHAWL[4 - (x + q) % 2] if q % 6 == 3 else SHAWL[2 if (x + q) % 2 else 1])
        if fringe and s in 'nswe' and b.h > 2:
            for x in range(b.w):
                b.dot(x, b.h - 2, CREAM[x % 2]); b.dot(x, b.h - 1, CREAM[0] if x % 2 else CLEAR)
    return f


def rail(b, s):
    """The board at the top of its back, carved: a moon in the middle, a star of brass on either side."""
    wood(77)(b, s)
    if s in 'ns':
        m = b.w // 2
        for x, y, t in ((m, 0, 1), (m - 1, 1, 1), (m, 2, 1), (m - 1, 0, 0), (m - 2, 1, 0), (m - 1, 2, 0)):
            b.dot(x, y, WOOD[t])
        for x in (2, b.w - 3):
            b.dot(x, 1, BRASS[2]); b.dot(x, 2, WOOD[1])


def brass(b, s):
    b.fill(BRASS[2 if s == 'u' else 1]); b.box(0, 0, b.w - 1, 0, BRASS[3 if s == 'u' else 2]); b.dot(0, 0, BRASS[3])
    if s == 'u':
        b.dot(b.w - 1, b.h - 1, BRASS[0])


def wax(b, s):
    b.fill(WAX[2]); b.dot(0, 0, WAX[3])
    if b.h > 2:
        b.dot(0, 1, WAX[3]); b.dot(0, b.h - 1, WAX[1])


def flame(b, s):
    b.fill(FIRE[2]); b.dot(0, 0, FIRE[1] if b.h > 1 else FIRE[2]); b.dot(0, 1, FIRE[3])


def cover(b, s):
    w, h = b.w, b.h; b.fill(NIGHT[2]); b.strokes((0, 0, w - 1, h - 1), (NIGHT[1], NIGHT[3]), 5, .35); b.box(0, 0, w - 1, 0, NIGHT[3]); b.box(0, h - 1, w - 1, h - 1, NIGHT[1])
    if w >= 6 and h >= 8:
        for x, y in ((0, 0), (1, 0), (0, 1), (w - 1, 0), (w - 2, 0), (w - 1, 1), (0, h - 1), (1, h - 1), (0, h - 2), (w - 1, h - 1), (w - 2, h - 1), (w - 1, h - 2)):
            b.dot(x, y, BRASS[2 if y < h // 2 else 1])
        x, y = w // 2 - 1, h // 2 - 2
        for i, j, c in ((1, 0, 3), (0, 1, 3), (0, 2, 3), (1, 3, 3), (2, 0, 2), (2, 3, 2)):
            b.dot(x + i, y + j, BRASS[c])


def leaves(b, s):
    for y in range(b.h):
        for x in range(b.w):
            b.dot(x, y, PAGE[2 if (x + y) % 3 else 1])


BACK = ('x', 22.5, (8, 6, 11))


def chair():
    t = Thing('storyteller', particle='minecraft:block/spruce_planks')
    for x in (2, 13):
        # what it rocks on, in three pieces, bent up towards both ends
        t.box((x, 0, 4), (x + 1, 1, 12), wood(3 + x, 2)); t.box((x, 0, 0), (x + 1, 1, 4), wood(4 + x, 2), turn=('x', 22.5, (8, 0, 4))); t.box((x, 0, 12), (x + 1, 1, 17), wood(5 + x, 2), turn=('x', -22.5, (8, 0, 12)))
        t.box((x, 1, 3), (x + 1, 10, 4), wood(6 + x)); t.box((x, 1, 11), (x + 1, 6, 12), wood(7 + x, 2))
        t.box((x, 6, 11), (x + 1, 17, 12), wood(8 + x), turn=BACK)
    t.box((3, 3, 3.25), (13, 4, 3.75), wood(20, 2))
    t.box((2, 5, 3), (14, 6, 12), wood(9))
    t.box((1, 10, 2.5), (4, 11, 11.5), wood(10, 4)); t.box((12, 10, 2.5), (15, 11, 11.5), wood(11, 4))
    for x in (4, 7, 8, 11):
        t.box((x, 6, 11.3), (x + 1, 15, 11.7), wood(12 + x), turn=BACK)
    t.box((2, 15, 10.8), (14, 18, 12.2), rail, turn=BACK)
    t.box((3, 6, 2.6), (13, 8, 10.6), quilt)
    t.box((12, 11, 5), (15, 11.5, 9), shawl()); t.box((15, 6, 5), (15.5, 11.5, 9), shawl(1, True)); t.box((11.5, 8, 5), (12, 11.5, 9), shawl(1, True))
    t.box((1, 11, 4), (4, 11.5, 7), brass); t.box((2, 11.5, 5), (3, 14, 6), wax); t.box((2, 14, 5), (3, 14.6, 6), lambda b, s: b.fill(rgb('241a20')))
    t.box((2, 14, 5), (3, 16, 6), flame, shade=False, of='flame', sides='n s w e u')
    # (the book: only for whoever has it in their pocket)
    lies = ('x', 22.5, (8, 8, 7.5))
    t.box((5, 8, 8), (11, 17, 8.5), cover, turn=lies, of='book'); t.box((5.5, 8.4, 8.5), (11, 16.6, 9.5), leaves, turn=lies, of='book')
    t.box((5, 8, 9.5), (11, 17, 10), cover, turn=lies, of='book'); t.box((4.9, 8, 8.2), (5.4, 17, 9.8), cover, turn=lies, of='book')
    return t


def paint():
    chair().save({'storyteller': ('',), 'storyteller_book': ('', 'book'), 'storyteller_flame': ('flame',)})


if __name__ == '__main__':
    paint()
