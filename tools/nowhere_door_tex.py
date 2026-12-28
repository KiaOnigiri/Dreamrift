"""The door to nowhere: the leaf with its window, the frame, what of it is light, and the corridor behind it, lit beforehand. Boxes and sheets by by_hand.py; guard/strange/client/NowhereDoorRenderer.java and Hall.java draw them.
    python3 tools/nowhere_door_tex.py"""
import random
from PIL import Image
import numpy as np
from by_hand import Board, Thing, CLEAR, ramp, rgb, save

L = ramp('1f1540', '30235e', '41307a', '544093', '6a55aa', '8a76c6')
C = ramp('22140b', '351f10', '4a2e18', '624022', '7d5630', '997244')
BR = ramp('6e4212', 'a87424', 'd9a441', 'f7dc8a')
GLASS = ramp('130f26', '1c1638', '30265a')
GLOW = ramp('e08a35', 'f6b24c', 'ffd982', 'fff3c4')
WALL = ramp('241a45', '30245a', '3d2f6e', '4b3b82', '5c4b98')
RUNNER = ramp('4a1026', '661a35', '832745', 'a03a56')
ARCH = {3: (5, 8), 4: (4, 9), 5: (3, 10), 6: (3, 10), 7: (3, 10), 8: (3, 10)}
LOW = 8         # by how much lower than it stands the model is made: a model may not reach higher than two blocks


def leaf(b, left):
    """One side of the leaf, 14 by 30. left: whether the handle is on the left for whoever looks at it."""
    w, h = b.w, b.h
    b.fill(L[3]); b.strokes((1, 1, w - 2, h - 2), (L[2], L[2], L[4]), 5, .6, (3, 7))
    b.box(0, 0, w - 1, 0, L[5]); b.box(0, 1, 0, h - 1, L[4]); b.box(w - 1, 1, w - 1, h - 1, L[1]); b.box(0, h - 1, w - 1, h - 1, L[1])
    # the window: an arch of glass in a moulding, and a sill
    for y, (a, z) in ARCH.items():
        b.box(a - 1, y - 1, z + 1, y - 1, L[1])
    for y, (a, z) in ARCH.items():
        b.dot(a - 1, y, L[1]); b.dot(z + 1, y, L[4])
        for x in range(a, z + 1):
            b.dot(x, y, GLASS[2 if (x + y) % 7 == 0 else 1])
    for x in (5, 8):
        b.box(x, 4, x, 8, L[4])
    b.box(3, 6, 10, 6, L[4]); b.dot(5, 6, L[5]); b.dot(8, 6, L[5])
    b.box(2, 9, 11, 9, L[5]); b.box(2, 10, 11, 10, L[1])
    # where its number was the lacquer has not faded; of the two screws one is there still
    b.box(4, 12, 9, 13, L[1]); b.box(4, 12, 9, 12, L[0]); b.dot(4, 13, BR[2]); b.dot(9, 13, L[4])
    b.box(2, 16, w - 3, 16, L[2]); b.box(1, 17, w - 2, 17, L[4])
    # the lower panel, raised
    y0, y1 = 20, 27
    b.box(2, y0, w - 3, y1, L[1]); b.box(3, y0 + 1, w - 4, y1 - 1, L[3]); b.strokes((3, y0 + 1, w - 4, y1 - 1), (L[2], L[4]), 17, .6, (2, 4))
    b.box(3, y0 + 1, w - 4, y0 + 1, L[5]); b.box(3, y0 + 1, 3, y1 - 1, L[4]); b.box(3, y1 - 1, w - 4, y1 - 1, L[2])
    b.box(w - 3, y0 + 1, w - 3, y1, L[4]); b.box(3, y1, w - 3, y1, L[4])
    # a plate of brass, a handle, a keyhole
    x, way = (1, 1) if left else (w - 2, -1)
    b.box(x, 14, x, 19, BR[1]); b.dot(x, 14, BR[3]); b.dot(x, 19, BR[0]); b.dot(x, 18, rgb('1a0f08'))
    for k in range(3):
        b.dot(x + k * way, 16, BR[3 if k < 2 else 2])
    for k in (1, 2):
        b.dot(x + k * way, 17, L[0])
    hinge = w - 1 if left else 0
    for y in (4, 23):
        b.dot(hinge, y, BR[2]); b.dot(hinge, y + 1, BR[0])


def shine(b, left, who):
    """What of that side is light: the panes and the keyhole; who: with somebody behind it."""
    for y, (a, z) in ARCH.items():
        for x in range(a, z + 1):
            if not (x in (5, 8) and y > 3 or y == 6):
                b.dot(x, y, GLOW[max(0, (3 if y >= 8 else 2 if y >= 6 else 1) - (abs(x - 6.5) > 3))])
    if who:
        for x, y in ((6, 4), (7, 4), (6, 5), (7, 5), (6, 7), (7, 7), (4, 8), (6, 8), (7, 8), (9, 8)):
            b.dot(x, y, rgb('4a2614'))
    b.dot(1 if left else b.w - 2, 18, GLOW[2])


def edge(b, tone, latch=False):
    r = random.Random(7 + tone); b.fill(L[tone])
    if b.w > b.h:
        b.strokes((0, 0, b.w - 1, b.h - 1), (L[tone - 1],), 3, .6, (2, 5), True)
        return
    for y in range(b.h):
        if r.random() < .45: b.dot(0, y, L[tone - 1])
        if r.random() < .3: b.dot(b.w - 1, y, L[tone + 1])
    b.box(0, 0, b.w - 1, 0, L[tone + 1])
    if latch:
        for y0, y1, c in ((14, 19, BR[1]), (14, 14, BR[3]), (16, 17, rgb('1a0f08')), (19, 19, BR[0])):
            b.box(0, y0, b.w - 1, y1, c)


def the_leaf():
    """Its front looks north, its hinges are at greater x."""
    paint = {'n': lambda b: leaf(b, False), 's': lambda b: leaf(b, True), 'u': lambda b: edge(b, 4), 'd': lambda b: edge(b, 1), 'w': lambda b: edge(b, 3, True), 'e': lambda b: edge(b, 3)}
    return Thing('nowhere_door_leaf', particle='minecraft:block/dark_oak_planks').box((1, 1 - LOW, 7), (15, 31 - LOW, 9), lambda b, s: paint[s](b))


def case(seed, tone=3):
    def f(b, s):
        w, h = b.w, b.h; t = tone - (s == 'd')
        b.fill(C[t]); b.strokes((0, 0, w - 1, h - 1), (C[t - 1], C[t - 1], C[t + 1]), seed + ord(s), .6, (3, 7), across=h < w)
        if s in 'ns' and w == 2 and h > 8:
            r = random.Random(seed * 7 + ord(s))
            for y in range(h):
                b.dot(0, y, C[t if r.random() < .4 else t + 1])
            b.box(0, h - 2, 1, h - 1, C[t - 1]); b.box(0, h - 3, 1, h - 3, C[t + 1])
        if s in 'ns' and w > 8 and h >= 2:
            # the board above it, a boss of brass in the middle and one over either post
            b.box(0, 0, w - 1, 0, C[t + 1]); b.box(0, h - 1, w - 1, h - 1, C[t - 1]); m = w // 2
            for x, y, c in ((m - 1, 0, 3), (m, 0, 2), (m - 1, 1, 2), (m, 1, 1), (1, 0, 2), (1, 1, 0), (w - 2, 0, 2), (w - 2, 1, 0)):
                b.dot(x, y, BR[c])
        if s == 'u':
            b.box(0, 0, w - 1, 0, C[min(5, t + 2)])
    return f


def the_frame():
    """Two posts and a lintel, a casing before them and behind, a cornice on top."""
    t = Thing('nowhere_door_frame', particle='minecraft:block/dark_oak_planks')
    def box(a, b, paint):
        t.box((a[0] + 8, a[1] - LOW, a[2] + 8), (b[0] + 8, b[1] - LOW, b[2] + 8), paint)
    for x, s in ((-8, 1), (7, 2)):
        box((x, 0, -2), (x + 1, 32, 2), case(s, 2))
    box((-7, 31, -2), (7, 32, 2), case(3, 2))
    for z in (-3, 2):
        for x, s in ((-9, 4), (7, 5)):
            box((x, 0, z), (x + 2, 31, z + 1), case(s, 3))
        box((-9, 31, z), (9, 33, z + 1), case(6, 3))
    box((-10, 33, -3.5), (10, 34, 3.5), case(8, 4))
    return t


def item():
    """The same door as doors lie in a pocket, and light under it."""
    b = Board(16, 16)
    b.box(2, 0, 13, 15, C[2]); b.box(2, 0, 13, 0, C[4]); b.box(2, 1, 2, 15, C[3]); b.dot(7, 0, BR[3]); b.dot(8, 0, BR[2]); b.box(13, 1, 13, 15, C[1])
    b.box(4, 1, 11, 14, L[3]); b.box(4, 1, 11, 1, L[5]); b.box(4, 2, 4, 14, L[4]); b.box(11, 2, 11, 14, L[1]); b.box(3, 1, 3, 15, C[1]); b.box(12, 1, 12, 15, C[1])
    b.box(6, 2, 9, 2, L[1]); b.box(5, 3, 10, 5, L[1]); b.box(6, 3, 9, 3, GLOW[1]); b.box(5, 4, 10, 4, GLOW[2]); b.box(5, 5, 10, 5, GLOW[3])
    b.box(7, 3, 8, 3, GLOW[1]); b.dot(7, 4, L[4]); b.dot(7, 5, L[4]); b.box(5, 6, 10, 6, L[5])
    b.box(6, 7, 8, 7, L[1]); b.dot(6, 8, BR[1])
    b.box(9, 8, 10, 8, BR[3]); b.dot(10, 7, BR[2]); b.dot(10, 9, BR[0])
    b.box(5, 10, 10, 13, L[1]); b.box(6, 11, 10, 13, L[4]); b.box(6, 11, 9, 12, L[2]); b.dot(6, 11, L[4])
    b.box(4, 15, 11, 15, GLOW[2]); b.box(6, 15, 9, 15, GLOW[3])
    return b


# ------------------------------------------------------------------------------------------------ what is behind it
def wall():
    """48 along, 36 from the ceiling down: paper with moons on it, boards below; a door, and a lamp between it and the next."""
    b = Board(48, 36); b.fill(WALL[2])
    for x in range(0, 48, 8):
        b.box(x, 0, x, 35, WALL[1])
    for j, y in enumerate(range(4, 22, 6)):
        for x in range(4, 48, 8):
            a = x + (4 if j % 2 else 0)
            for dx, dy in ((1, 0), (0, 1), (0, 2), (1, 3)):
                b.dot((a + dx) % 48, y + dy, WALL[4])
            b.dot((a + 3) % 48, y + 1, WALL[3])
    b.box(0, 0, 47, 1, C[3]); b.box(0, 2, 47, 2, C[1])
    b.box(0, 23, 47, 35, C[2]); b.box(0, 23, 47, 23, C[5]); b.box(0, 24, 47, 24, C[1])
    for x in range(0, 48, 8):
        b.box(x + 1, 26, x + 6, 33, C[1]); b.box(x + 2, 27, x + 6, 33, C[3]); b.box(x + 2, 27, x + 6, 27, C[4]); b.strokes((x + 2, 28, x + 6, 33), (C[2],), x, .5, (2, 3))
    b.box(0, 34, 47, 35, C[1])
    x = 8
    b.box(x - 1, 5, x + 13, 35, C[1]); b.box(x - 1, 5, x + 13, 5, C[4]); b.box(x, 6, x + 12, 35, L[2]); b.box(x, 6, x + 12, 6, L[4]); b.strokes((x, 7, x + 12, 34), (L[1], L[3]), 4, .5)
    for y0, y1 in ((9, 17), (23, 32)):
        b.box(x + 2, y0, x + 10, y1, L[1]); b.box(x + 3, y0 + 1, x + 10, y1, L[3]); b.box(x + 3, y0 + 1, x + 9, y1 - 1, L[2])
    b.box(x + 10, 19, x + 11, 21, BR[1]); b.dot(x + 10, 19, BR[3]); b.box(x, 35, x + 12, 35, GLOW[2]); b.box(x + 4, 19, x + 7, 20, BR[1]); b.box(x + 4, 19, x + 7, 19, BR[2])
    x = 34
    b.box(x, 13, x + 1, 17, BR[1]); b.box(x - 1, 12, x + 2, 12, BR[2]); b.box(x - 1, 8, x + 2, 11, GLOW[2]); b.box(x, 8, x + 1, 11, GLOW[3]); b.box(x - 1, 8, x + 2, 8, GLOW[1])
    return b


def floor():
    """20 across, 16 along: boards, and a runner with a border of gold."""
    b = Board(20, 16); R = RUNNER
    for x in range(20):
        b.box(x, 0, x, 15, C[2 if x // 2 % 2 else 3])
    b.strokes((0, 0, 19, 15), (C[1], C[2]), 3, .4)
    b.box(4, 0, 15, 15, R[1]); b.strokes((6, 0, 13, 15), (R[2],), 8, .4, (1, 3))
    for x, c in ((4, BR[1]), (15, BR[1]), (5, R[0]), (14, R[0])):
        b.box(x, 0, x, 15, c)
    for y in (3, 11):
        for x, k in ((9, 0), (10, 0), (8, 1), (11, 1), (9, 2), (10, 2)):
            b.dot(x, y + k, BR[2])
        b.box(9, y + 1, 10, y + 1, R[3])
    return b


def ceiling():
    b = Board(20, 16); b.fill(WALL[1]); b.strokes((0, 0, 19, 15), (WALL[0],), 6, .4); b.box(0, 0, 19, 1, C[2]); b.box(0, 2, 19, 2, C[0])
    return b


def far():
    """The end of it, 20 by 36: a door that stands ajar, light behind it, and somebody in the light."""
    b = Board(20, 36); w = wall()
    for x in range(20):
        for y in range(36):
            a = (x + 24) % 48
            b.dot(x, y, WALL[2] if 32 <= a <= 37 and 7 <= y <= 18 else w.at(a, y))
    b.box(3, 4, 16, 35, C[1]); b.box(3, 4, 16, 4, C[5]); b.box(4, 5, 15, 35, GLOW[1]); b.box(6, 6, 14, 34, GLOW[2]); b.box(8, 8, 13, 33, GLOW[3])
    b.box(4, 5, 7, 35, L[3]); b.box(7, 5, 7, 35, L[5]); b.box(4, 5, 4, 35, L[1])
    dark = rgb('3a2030')
    b.box(10, 14, 11, 33, dark); b.box(9, 20, 9, 27, dark); b.box(12, 20, 12, 27, dark)
    return b


HALF, HIGH, LONG = 10, 36, 192


def hall():
    """All four sides of the corridor for its whole length and the end of it, with the light of its lamps on them: the right wall, the left one, the floor, the ceiling, one below the other, and the end beside them."""
    of = lambda b: np.asarray(b.img.convert('RGB'), float) / 255
    side, low, high, end = of(wall()), of(floor()), of(ceiling()), of(far())
    def light(x, y, z):
        l = np.full(np.broadcast(x, y, z).shape, .34)
        for way, off in ((1, 35.5), (-1, 11.5)):
            for k in range(-1, 5):
                l = l + .95 / (1 + ((z - off - 48 * k) ** 2 + (x - way * HALF) ** 2 * .8 + (y - 25) ** 2 * .7) / 70)
        l = l + .6 * np.clip((z - 120) / 72, 0, 1) ** 1.5
        return np.round(np.minimum(l, 1.25) * 10) / 10
    warm, z, out = np.array([1.06, .94, .80]), np.arange(LONG) + .5, np.zeros((128, 256, 3))
    for n, way in enumerate((1, -1)):
        t = side[:, np.arange(LONG) % 48 if way > 0 else 47 - (np.arange(LONG) + 24) % 48]
        c = np.clip(t * light(way * HALF, (HIGH - np.arange(36) - .5)[:, None], z[None])[..., None] * warm, 0, 1)
        own = (t[..., 0] > .95) & (t[..., 1] > .6); c[own] = t[own]; out[n * 36:n * 36 + 36, :LONG] = c
    for n, (t, y) in enumerate(((low, 0), (high, HIGH))):
        c = np.clip(np.tile(t, (LONG // 16, 1, 1)) * light((np.arange(20) - 9.5)[None], y, z[:, None])[..., None] * warm, 0, 1)
        out[72 + n * 20:92 + n * 20, :LONG] = c.transpose(1, 0, 2)
    out[:36, LONG:LONG + 20] = end
    return Image.fromarray(np.dstack([np.round(out * 255), np.full(out.shape[:2], 255)]).astype(np.uint8), 'RGBA')


def lights():
    """What is drawn on the leaf as light: its front and its back, and both with somebody behind them; and a corner of plain white for the slit under it and for what it throws on the ground."""
    b = Board(64, 64)
    for i, (left, who) in enumerate(((False, False), (True, False), (False, True), (True, True))):
        shine(b.part(i * 16, 0, 14, 30), left, who)
    b.box(60, 60, 63, 63, (255, 255, 255, 255))
    return b


def paint():
    the_frame().save(); the_leaf().save()
    save(lights().img, 'entity/nowhere_door.png'); save(hall(), 'entity/nowhere_hall.png'); save(item().img, 'item/nowhere_door.png')


if __name__ == '__main__':
    paint()
