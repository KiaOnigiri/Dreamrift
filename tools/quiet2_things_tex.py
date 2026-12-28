"""The second half of the quiet hour: the cage of ribs the sleeping heart hangs in, and the cocoon, whole and with holes in it, standing and hanging. Boxes by by_hand.py.
    python3 tools/quiet2_things_tex.py"""
import random
from by_hand import Thing, CLEAR, ramp, rgb

SCULK = ramp('080d12', '0d1a21', '0b2a33', '05404a', '0a7a80', '27d3d6')
BONE = ramp('22383f', '3f5550', '66755a', '8fa07c', 'b8c79c', 'dbe6c0')
SILK = ramp('8d8672', 'aca58f', 'cbc4ac', 'e3ddc6', 'f7f3e2')
DARK = ramp('15131b', '2a2530')
MOTH = ramp('3f7f5c', '6fbf8a', 'b4ecbe')


def sculk(seed):
    def f(b, s):
        r = random.Random(seed + ord(s)); b.fill(SCULK[1])
        for _ in range(b.w * b.h // 5):
            x, y, c = r.randrange(b.w), r.randrange(b.h), SCULK[r.choice((0, 0, 2, 2, 3))]
            b.dot(x, y, c); b.dot(x + r.choice((0, 1)), y, c)
        for _ in range(max(1, b.w * b.h // 26)):
            b.dot(r.randrange(b.w), r.randrange(b.h), SCULK[r.choice((4, 4, 5))])
        if s != 'u':
            b.box(0, b.h - 1, b.w - 1, b.h - 1, SCULK[0])
    return f


def rib(low, high, seed):
    """Bone, dark where it comes out of the sculk: low and high say how light it is below and above."""
    def f(b, s):
        r = random.Random(seed * 5 + ord(s))
        for y in range(b.h):
            for x in range(b.w):
                t = high - (high - low) * (y + .5) / b.h if s not in 'ud' else (high if s == 'u' else low)
                t += (.6 if x == 0 else -.6 if x == b.w - 1 and b.w > 1 else 0) + r.choice((-.5, 0, 0, .5)) + {'e': -.4, 'w': .2}.get(s, 0)
                b.dot(x, y, BONE[max(0, min(5, round(t)))])
    return f


def cage():
    t = Thing('quiet_sleeping_heart', particle='minecraft:block/sculk')
    t.box((1, 0, 1), (15, 2, 15), sculk(1)); t.box((3, 2, 4), (13, 3, 12), sculk(2))
    for i, x in enumerate((1, 7, 13)):
        for way in (1, -1):
            # up and out, up and in, and over to the ridge
            z = lambda v: 8 + (v - 8) * way
            def part(y, at, long, angle, paint):
                a, c = sorted((z(at - 1), z(at + 1)))
                t.box((x, y, a), (x + 2, y + long, c), paint, turn=('x', angle * way, (x + 1, y, z(at))))
            part(1.5, 3.6, 6, -22.5, rib(0, 3, i + 3 * way)); part(7.0, 1.3, 5.4, 22.5, rib(3, 4, i + 5 * way)); part(11.9, 3.3, 5, 45, rib(4, 5, i + 7 * way))
    for x in (0, 3, 6, 9, 12):
        t.box((x + .5, 14.4 if x % 2 else 14.6, 6.5), (x + 3.5, 16.4 if x % 2 else 16.6, 9.5), rib(3, 5, 20 + x))
    return t


HOLES = {0: (), 1: ((0, 4, 5),), 2: ((0, 4, 5), (1, 6, 8), (2, 3, 3)), 3: ((0, 4, 5), (1, 6, 8), (2, 3, 3), (3, 5, 6), (0, 8, 9), (2, 7, 9))}


def silk(turn, top, torn, seed):
    """Threads wound round and round, a little aslant. turn: which side of the cocoon it is, 0 to 3; top: how far from its lower end this piece ends."""
    def f(b, s):
        r = random.Random(seed * 13 + ord(s))
        side = 'nesw'.find(s)
        for y in range(b.h):
            for x in range(b.w):
                q = (top - y) * 2 + (x + side * 3) // 2 if side >= 0 else x + y * 2
                c = SILK[(2, 3, 2, 1, 3, 4)[q % 6]]
                if r.random() < .12:
                    c = SILK[r.choice((1, 3, 4))]
                if s == 'd':
                    c = SILK[0]
                b.dot(x, y, c)
        if side >= 0:
            off = 5 - b.w // 2
            for k, hx, hy in HOLES[torn]:
                if k != side:
                    continue
                for dx, dy in ((0, 0), (1, 0), (-1, 0), (2, 0), (0, 1), (1, 1), (0, -1), (1, -1), (-1, 1), (2, -1)):
                    x, y = hx + dx - off, top - (hy + dy)
                    if 0 <= x < b.w and 0 <= y < b.h:
                        rim = (dx, dy) in ((-1, 0), (2, 0), (-1, 1), (2, -1))
                        b.dot(x, y, SILK[0] if rim else DARK[0] if dy == 1 else MOTH[0 if dy < 0 else 1 + (dx == 0)])
    return f


#        from, to, half its width
BANDS = ((0, 1, 2), (1, 2, 3), (2, 4, 4), (4, 9, 5), (9, 11, 4), (11, 12, 3), (12, 13, 2))


def cocoon(torn=0, hanging=False):
    t = Thing('quiet_cocoon' + ('_hanging' if hanging else '') + ('_torn_%d' % torn if torn else ''), particle='minecraft:block/white_wool')
    up = 1 if hanging else 0
    for n, (y0, y1, h) in enumerate(BANDS):
        # (round: two slabs across one another)
        thin = max(1, h - (2 if h >= 4 else 1))
        for a, c in ((h, thin), (thin, h)) if h > 1 else ((h, h),):
            t.box((8 - a, y0 + up, 8 - c), (8 + a, y1 + up, 8 + c), silk(0, y1, torn, n))
    if hanging:
        t.box((7, 14, 7), (9, 16, 9), silk(0, 16, 0, 40)); t.box((6, 15.5, 6), (10, 16, 10), silk(0, 16, 0, 41))
    return t


def paint():
    cage().save()
    for hanging in (False, True):
        for torn in range(4):
            cocoon(torn, hanging).save()


if __name__ == '__main__':
    paint()
