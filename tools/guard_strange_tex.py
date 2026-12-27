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
    """One side of the leaf: as in the corridors of the hotel, but that its number is gone. The lacquer has not faded where it was, and the two screws have left their holes."""
    L, Y, w, h = LACQUER, BRASS, b.w, b.h
    b.fill(L[3]); b.strokes((1, 1, w - 2, h - 2), (L[2],), 5, 0.45)
    b.box(0, 0, w - 1, 0, L[4]); b.box(0, 0, 0, h - 1, L[4]); b.box(w - 1, 1, w - 1, h - 1, L[1]); b.box(0, h - 1, w - 1, h - 1, L[1])
    for y0, y1, seed in ((2, 14, 12), (19, 26, 21)):
        b.box(2, y0, w - 3, y1, L[2]); b.strokes((4, y0 + 2, w - 4, y1 - 1), (L[1], L[3]), seed, 0.5)
        b.box(3, y0 + 1, w - 4, y0 + 1, L[3]); b.box(3, y0 + 1, 3, y1 - 1, L[3])
        b.box(2, y0, w - 3, y0, L[0]); b.box(2, y0, 2, y1 - 1, L[0]); b.box(2, y1, w - 3, y1, L[4]); b.box(w - 3, y0 + 1, w - 3, y1, L[4])
    b.box(4, 5, 9, 7, L[5]); b.box(4, 7, 9, 7, L[4]); b.dot(4, 6, L[0]); b.dot(9, 6, L[0])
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

if __name__ == '__main__':
    for n in sys.argv[1:] or list(MADE):
        MADE[n]()
