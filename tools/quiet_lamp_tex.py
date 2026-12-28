"""The night light of the watchman: a globe of blue tin with stars, moons or fish cut out of it, and a lamp in it, on a foot of wood. Boxes by by_hand.py.
    python3 tools/quiet_lamp_tex.py"""
import random
from by_hand import Thing, CLEAR, ramp

TIN = ramp('121736', '1b2350', '27316a', '364385', '4c5ba3')
GOLD = ramp('7a4c16', 'b07d2a', 'dcaa48', 'f8e08e')
LIT = ramp('f0a03a', 'ffd473', 'fff1b8')
WOOD = ramp('402714', '573820', '6e4a2b', '875f39')
CUT = ('''
..##..
..##..
######
.####.
.####.
##..##''', '''
..###.
.##...
##....
##....
.##...
..###.''', '''
......
.###.#
##.###
######
.###.#
......''')


def cut(shape):
    """A side of the globe with something cut out of it: at its edge the light is deeper."""
    rows = CUT[shape].split()
    def f(b, s):
        for y in range(6):
            for x in range(6):
                on = lambda i, j: 0 <= i < 6 and 0 <= j < 6 and rows[j][i] == '#'
                if on(x, y):
                    n = on(x - 1, y) + on(x + 1, y) + on(x, y - 1) + on(x, y + 1)
                    b.dot(x, y, LIT[2 if n >= 3 else 1 if n == 2 else 0])
                else:
                    b.dot(x, y, TIN[3 if y == 0 else 1 if y == 5 else 2])
    return f


def tin(seed, holes=0.0):
    def f(b, s):
        r = random.Random(seed + ord(s)); t = {'u': 3, 'd': 0}.get(s, 2)
        for y in range(b.h):
            for x in range(b.w):
                b.dot(x, y, LIT[1] if r.random() < holes else TIN[min(4, max(0, t + (s != 'u' and s != 'd') * ((y == 0) - (y == b.h - 1)) - (r.random() < .2)))])
        if s == 'u':
            b.box(0, 0, b.w - 1, 0, TIN[4])
    return f


def gold(b, s):
    b.fill(GOLD[2 if s == 'u' else 1]); b.box(0, 0, b.w - 1, 0, GOLD[3 if s == 'u' else 2]); b.dot(0, 0, GOLD[3])
    if b.h > 1:
        b.box(0, b.h - 1, b.w - 1, b.h - 1, GOLD[0 if s != 'u' else 1])


def foot(b, s):
    b.fill(WOOD[2]); b.strokes((0, 0, b.w - 1, b.h - 1), (WOOD[1], WOOD[3]), 3 + ord(s), .6, (2, 4), True)
    if s != 'd':
        b.box(0, 0, b.w - 1, 0, WOOD[3])


def lamp(shape):
    t = Thing('quiet_night_light_%d' % shape)
    t.box((4, 0, 4), (12, 1, 12), foot); t.box((5, 1, 5), (11, 2, 11), foot); t.box((5, 2, 5), (11, 3, 11), gold)
    t.box((4, 3, 4), (12, 11, 12), tin(1, .06))
    t.box((5, 4, 3), (11, 10, 13), lambda b, s: cut(shape)(b, s) if s in 'ns' else tin(2)(b, s), shade=False)
    t.box((3, 4, 5), (13, 10, 11), lambda b, s: cut(shape)(b, s) if s in 'we' else tin(3)(b, s), shade=False)
    t.box((5, 11, 5), (11, 12, 11), lambda b, s: tin(4, .12)(b, s) if s == 'u' else gold(b, s))
    t.box((7, 12, 7), (9, 13, 9), gold); t.box((7.5, 13, 7.5), (8.5, 14, 8.5), gold)
    return t


def paint():
    for k in range(3):
        lamp(k).save()


if __name__ == '__main__':
    paint()
