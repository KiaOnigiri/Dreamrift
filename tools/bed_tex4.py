"""«Under the bed»: what is held in the later nights, and the blocks of them that are not of the doll's house (those: bed_doll.py).
    python3 tools/bed_tex4.py [part of a name ...]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from tone import tones, blend, at, draw, Part as P, rod, ball, sheet, puff, level, fade, facets, both, grain, glow, M
from skin import _hash, _smooth
from stuff import N, CLEAR, nz
from bed_tex import DYES, WOODS, METALS, field, lay, ramp
from bed_tex2 import T, dots, thing, badge

BLOCK, ITEM = {}, {}


def block(*names):
    def deco(f):
        for n in names or (f.__name__,):
            BLOCK['bed_' + n] = (f, names or (f.__name__,))
        return f
    return deco


def item(*names):
    def deco(f):
        for n in names or (f.__name__,):
            ITEM['bed_' + n] = (f, names or (f.__name__,))
        return f
    return deco


CHINA = tones('6a7488', '93a0b0', 'bcc8d2', 'dde4e8', 'f1f5f5', 'ffffff', n=9)
BLUE = tones('2c4678', '46699c', '6c90be', '9ab6d6', n=5)
STEEL = T('steel')


# ================================================================== out of the doll's house
@item('black_button')
def black_button():
    c = tones('08070c', '14121b', '211f2b', '34313f', '4d4a5c', '726e86', n=9)
    img = thing({'b': P(c, ball(), lo=2, hi=7), 'c': P(c, ball(bounce=0.0), lo=1, hi=4)}, '''
................
.....######.....
...##bbbbbb##...
..#bbbbbbbbbb#..
..#bbbccccbbb#..
.#bbbccccccbbb#.
.#bbccccccccbb#.
.#bbccccccccbb#.
.#bbccccccccbb#.
.#bbccccccccbb#.
.#bbbccccccbbb#.
..#bbbccccbbb#..
..#bbbbbbbbbb#..
...##bbbbbb##...
.....######.....
................
''')
    for x, y in ((6, 6), (9, 6), (6, 9), (9, 9)):
        img.putpixel((x, y), rgb('030205')); img.putpixel((x, y + 1), c[6])
    # the end of the thread it hung by
    return dots(img, [(7, 7, 6), (8, 8, 5), (9, 10, 6), (10, 11, 6), (11, 12, 5), (12, 12, 4), (13, 13, 5), (13, 14, 4), (4, 3, 8)], T('red')) if False else dots(dots(img, [(4, 4, 8), (5, 3, 8), (4, 5, 7)], c), [(7, 7, 5), (8, 8, 5), (10, 10, 5), (11, 11, 6), (12, 12, 5), (13, 12, 4), (14, 13, 5)], T('red'))


CUP_ROWS = '''
................
................
................
..##########....
.#tttttttttt#...
.#cttttttttc###.
.#cccccccccc##c#
.#cccccccccc#.c#
.#cccccccccc##c#
.#cccccccccc###.
..#cccccccc#....
..##cccccc##....
.#ss######ss#...
#ssssssssssss#..
.############...
................
'''


@item('cup')
def cup():
    img = thing({'c': P(CHINA, rod(90), lo=3, hi=8), 't': P(CHINA, level(3), lo=3, hi=3), 's': P(CHINA, rod(0), lo=4, hi=7)}, CUP_ROWS)
    return dots(dots(img, [(x, 5, 3) for x in range(2, 11)] + [(x, 13, 3) for x in range(2, 12)], BLUE), [(4, 8, 2), (5, 7, 3), (5, 9, 3), (6, 8, 2), (5, 8, 4), (9, 8, 2), (8, 9, 3)], BLUE)


@item('cocoa')
def cocoa():
    brown = tones('3a1c10', '5a2f1a', '7c4628', '9c6238', 'c08a58', n=7)
    img = thing({'c': P(CHINA, rod(90), lo=3, hi=8), 't': P(brown, level(3), lo=3, hi=3), 's': P(CHINA, rod(0), lo=4, hi=7)}, CUP_ROWS)
    img = dots(img, [(3, 4, 5), (4, 4, 4), (9, 4, 2), (10, 4, 2)], brown)
    # two sweets that melt in it, and steam
    img = dots(img, [(5, 3, 8), (6, 3, 7), (5, 4, 6), (6, 4, 5), (8, 3, 7), (8, 4, 5), (7, 4, 6)], T('white'))
    img = dots(dots(img, [(x, 5, 3) for x in range(2, 11)] + [(x, 13, 3) for x in range(2, 12)], BLUE), [(4, 8, 2), (5, 7, 3), (5, 9, 3), (6, 8, 2), (5, 8, 4), (9, 8, 2), (8, 9, 3)], BLUE)
    for x, y, a in ((4, 2, 150), (3, 1, 120), (4, 0, 80), (9, 2, 150), (10, 1, 120), (9, 0, 80)):
        img.putpixel((x, y), (*rgb('f4eee8')[:3], a))
    return img


@item('needle')
def needle():
    img = thing({'n': P(STEEL, rod(45), lo=4, hi=8)}, '''
..............##
.............#n#
............#nn#
...........#nn#.
..........#nn#..
.........#nn#...
........#nn#....
.......#nn#.....
......#nn#......
.....#nn#.......
....#nn#........
...#nnn#........
..#n#nn#........
..#nnn#.........
...###..........
................
''')
    img.putpixel((4, 12), CLEAR)
    return dots(img, [(3, 13, 5), (2, 14, 5), (1, 14, 4), (0, 13, 5), (4, 12, 6), (5, 13, 5), (6, 14, 4), (7, 14, 5), (8, 13, 6)], T('red'))


@item('scrap')
def scrap():
    c, w = T('pink'), T('white')
    img = thing({'c': P(c, sheet(), lo=4, hi=7)}, '''
................
..#.#.#.#.#.#...
.#c#c#c#c#c#c#..
..ccccccccccc...
.#ccccccccccc#..
..ccccccccccc...
.#ccccccccccc#..
..ccccccccccc...
.#ccccccccccc#..
..cccccccccccc#.
.#cccccccccccc..
..ccccccccccc#..
.#cccccccccc#...
..#c#c#c#c##....
...#.#.#.#......
................
''')
    for y in range(16):
        for x in range(16):
            p = img.getpixel((x, y))
            if p[3] and p != rgb('000000'):
                q = (x % 4 == 2) + (y % 4 == 3)
                if q and 1 < x < 13 and 1 < y < 13:
                    img.putpixel((x, y), blend(p, w[7], 0.38 * q))
    return img


@item('rapier')
def rapier():
    img = thing({'n': P(STEEL, rod(45), lo=4, hi=8), 'g': P(T('blue'), ball(), lo=3, hi=7), 'h': P(T('red'), rod(45, twist=0.16), lo=2, hi=6), 'e': P(STEEL, ball(), lo=3, hi=7)}, '''
..............##
.............#n#
............#n#.
...........#n#..
..........#n#...
.........#n#....
........#n#.....
...##..#n#......
..#gg##n#.......
..#ggggg#.......
...#gggg#.......
....#ggg##......
...#hh#ggg#.....
..#hh#.#gg#.....
.#eh#...##......
.###............
''')
    return dots(img, [(4, 9, 0), (6, 11, 0), (13, 1, 8), (9, 5, 8)], T('blue')[:1] + STEEL[1:])


# ================================================================== out of the wardrobe
@item('fur')
def fur():
    c = tones('3a2416', '5c3a22', '7e5434', 'a07048', 'c09064', 'dcb488', n=9)
    img = thing({'f': P(c, puff(2.6), lo=2, hi=8)}, '''
................
......#..#......
....#f#f#ff#.#..
...#ffffffffff#.
..#fffffffffff#.
.#ffffffffffff#.
..#ffffffffffff#
.#fffffffffffff#
.#ffffffffffff#.
#fffffffffffff#.
.#fffffffffffff#
.#ffffffffffff#.
..#ffffffffff#..
.#ff#fff#fff#...
..##.###.##.....
................
''')
    return dots(img, [(5, 5, 8), (6, 6, 7), (9, 5, 7), (10, 6, 6), (4, 9, 7), (5, 10, 6), (8, 9, 7), (9, 10, 6), (12, 9, 6), (6, 5, 2), (7, 6, 1), (10, 5, 2), (5, 9, 2), (6, 10, 1), (9, 9, 2), (10, 10, 1)], c)


@item('silk')
def silk():
    c = tones('6a5a94', '8c7ab4', 'b0a0d0', 'd0c4e6', 'ece4f6', 'ffffff', n=9)
    img = thing({'a': P(c, sheet(), lo=5, hi=8), 'b': P(c, sheet(), lo=3, hi=6), 'c': P(c, rod(0), lo=2, hi=7)}, '''
................
................
...##########...
..#aaaaaaaaaa#..
.#aaaaaaaaaaaa#.
.#aaaaaaaaaaaa#.
.#cccccccccccc#.
.#bbbbbbbbbbbb#.
.#cccccccccccc#.
.#bbbbbbbbbbbb#.
.#cccccccccccc#.
..#bbbbb#bbbb#..
...#####.#bbb#..
..........#bb#..
...........##...
................
''')
    return dots(img, [(4, 4, 8), (5, 4, 8), (6, 5, 8), (7, 5, 7), (10, 4, 8), (11, 5, 7), (3, 7, 7), (4, 9, 7)], c)


@item('hook')
def hook():
    c = T('brass')
    return dots(thing({'k': P(c, puff(1.6), lo=3, hi=8)}, '''
................
.........###....
........#kkk#...
.......#kk#kk#..
.......#k#.#k#..
.......#kk##k#..
........#kkkk#..
.........##kk#..
..........#kk#..
...........#k#..
..##.......#k#..
.#kk#......#k#..
.#kk#.....#kk#..
..#kk#####kk#...
...#kkkkkkk#....
....#######.....
''')
        , [(9, 2, 8), (11, 7, 8), (4, 14, 8)], c)


@item('seed')
def seed():
    # of a sunflower: dark with pale stripes, a point below
    c, w = tones('0e0c14', '1e1b26', '312d3a', '474250', '625c6c', n=7), T('white')
    img = thing({'s': P(c, rod(60), lo=1, hi=5)}, '''
................
.........###....
.......##sss#...
......#sssss#...
.....#ssssss#...
....#sssssss#...
....#sssssss#...
...#sssssss#....
...#sssssss#....
..#sssssss#.....
..#ssssss#......
..#sssss#.......
..#sss##........
..#s##..........
...#............
................
''')
    return dots(img, [(9, 3, 6), (8, 4, 7), (7, 5, 7), (6, 6, 7), (5, 7, 7), (5, 8, 6), (4, 9, 7), (4, 10, 6), (3, 11, 6), (11, 3, 5), (10, 4, 6), (10, 5, 6), (9, 6, 6), (8, 7, 6), (8, 8, 5), (7, 9, 5), (6, 10, 5), (5, 11, 4)], w)


@item('lavender')
def lavender():
    s, v, g = T('white'), T('purple'), T('green')
    img = thing({'s': P(s, ball(), lo=3, hi=7), 't': P(T('purple'), rod(0), lo=4, hi=7), 'n': P(s, puff(1.2), lo=4, hi=8)}, '''
................
................
................
................
.....#nnnn#.....
......#nn#......
.....#tttt#.....
....#ssssss#....
...#ssssssss#...
..#ssssssssss#..
..#ssssssssss#..
..#ssssssssss#..
..#ssssssssss#..
...#ssssssss#...
....########....
................
''')
    # three stalks out of its neck, and one drawn on it
    img = dots(img, [(6, 3, 4), (6, 2, 5), (8, 3, 4), (8, 2, 4), (8, 1, 5), (10, 3, 4), (10, 2, 5)], g)
    img = dots(img, [(5, 2, 6), (6, 1, 7), (5, 1, 6), (6, 0, 6), (7, 1, 6), (8, 0, 8), (9, 1, 6), (9, 0, 7), (10, 1, 7), (11, 2, 6), (11, 1, 6), (10, 0, 6), (7, 0, 5)], v)
    return dots(dots(img, [(7, 9, 5), (7, 10, 6), (8, 9, 6), (8, 8, 7), (7, 8, 6), (6, 9, 5), (9, 10, 5)], v), [(8, 11, 4), (8, 12, 4), (7, 11, 5)], g)


@item('candle')
def candle():
    w = tones('8c7a5c', 'b8a480', 'd8c8a4', 'eee2c4', 'fbf4e0', 'ffffff', n=9)
    img = thing({'w': P(w, rod(90), lo=3, hi=8), 'd': P(T('brass'), rod(0), lo=3, hi=7)}, '''
................
................
................
................
................
......####......
.....#wwww#.....
.....#wwwww#....
....#wwwwww#....
....#wwwwww#....
....#wwwwww#....
....#wwwwww#....
.###wwwwwww###..
#dddddddddddddd#
.#dddddddddddd#.
..############..
''')
    img = dots(img, [(7, 5, '2a2028'), (7, 4, '2a2028')], None)
    return dots(img, [(7, 3, 'f28a2c'), (8, 3, 'ffb23c'), (7, 2, 'ffd25c'), (8, 2, 'ffc048'), (7, 1, 'fff0b0'), (7, 0, 'ffe08a'), (6, 3, 'e8742a'), (6, 2, 'ffb23c'), (8, 1, 'ffd25c')], None)


@item('slippers')
def slippers():
    f, r = tones('6a4a34', '9c7450', 'c8a27a', 'e6c8a0', 'f8e6c8', n=9), T('cyan')
    return thing({'f': P(f, puff(1.8), lo=4, hi=8), 'r': P(r, ball(), lo=2, hi=7), 's': P(T('brown'), level(3), lo=2, hi=4)}, '''
................
.....####.......
....#ffff##.....
...#fffffrr##...
...#ffffrrrrr#..
...#fffrrrrrr#..
...#sssssssss#..
...###########..
.#ffff##........
#fffffrr##......
#ffffrrrrr#.....
#fffrrrrrrr#....
#ffrrrrrrrr#....
#ssssssssss#....
.##########.....
................
''')


@item('parachute')
def parachute():
    r, w = T('red'), T('white')
    img = thing({'r': P(r, ball(cy=9, ry=9), lo=3, hi=8)}, '''
................
.....######.....
...##rrrrrr##...
..#rrrrrrrrrr#..
.#rrrrrrrrrrrr#.
.#rrrrrrrrrrrr#.
#rrrrrrrrrrrrrr#
#rr#rrr##rrr#rr#
.##.###..###.##.
................
................
................
................
................
................
................
''')
    for x, y in ((5, 3), (9, 3), (3, 5), (7, 5), (11, 5), (5, 7) if False else (13, 6), (2, 6)):
        img.putpixel((x, y), w[7]);
        if x + 1 < 15: img.putpixel((x + 1, y), w[6])
    for k in range(6):
        for x in (1 + k, 14 - k):
            img.putpixel((x, 8 + k), w[4 if k % 2 else 5])
    return dots(img, [(7, 13, 5), (8, 13, 4), (7, 14, 6), (8, 14, 5), (6, 14, 4), (9, 14, 3), (7, 15, 4), (8, 15, 3), (7, 12, 6), (8, 12, 5), (7, 9, 5), (7, 10, 4), (7, 11, 5), (8, 9, 4), (8, 10, 5), (8, 11, 4)], T('pine'))


def _reel(out):
    w, b = T('pine'), T('blue')
    img = thing({'t': P(w, ball(cy=2, ry=3), lo=5, hi=8), 'w': P(w, rod(90), lo=3, hi=7), 'r': P(b, rod(90), lo=2, hi=7), 'h': P(w, level(0), lo=1, hi=1)}, '''
................
................
................
................
................
.########.......
#ttthhttt#......
#tttttttt#......
.#w####w#.......
..#rrrr#........
..#rrrr#........
..#rrrr#........
..#rrrr#........
.#wwwwww#.......
#wwwwwwww#......
.########.......
''' if not out else '''
................
................
................
................
................
.########.......
#ttthhttt#......
#tttttttt#......
.#w####w#.......
..##rr##........
...#rr#.........
...#rr#.........
..##rr##........
.#wwwwww#.......
#wwwwwwww#......
.########.......
''')
    for y in (10, 12):
        for x in range(3, 7):
            p = img.getpixel((x, y))
            if p[3]:
                img.putpixel((x, y), blend(p, b[1], 0.35))
    if out:
        return dots(img, [(7, 10, 5), (8, 9, 5), (9, 8, 6), (10, 7, 5), (11, 6, 6), (12, 5, 5), (13, 4, 6), (14, 3, 5), (15, 2, 6)], b)
    # the thread goes up to a pin that has been bent into a hook
    img = dots(img, [(7, 10, 5), (8, 10, 6), (9, 9, 5), (10, 8, 6), (10, 7, 5), (11, 6, 6)], b)
    return dots(dots(img, [(11, 5, 6), (11, 4, 7), (11, 3, 6), (12, 2, 7), (13, 1, 8), (14, 2, 6), (15, 3, 5), (15, 4, 5), (14, 5, 6), (13, 5, 7), (12, 5, 4), (12, 4, 3), (12, 3, 3), (13, 2, 3), (14, 3, 3)], STEEL), [(10, 5, 7), (10, 4, 6), (9, 5, 5)], T('red'))


@item('grapple', 'grapple_out')
def grapple():
    return [_reel(False), _reel(True)]


@item('vial')
def vial():
    g = tones('5a7c94', '86aabc', 'b4d2dc', 'dcf0f2', 'ffffff', n=9)
    q = tones('7a2c78', 'aa4aa0', 'd67cc0', 'f2b0dc', 'ffe4f4', n=9)
    img = thing({'g': P(g, ball(), lo=4, hi=8), 'q': P(q, ball(), lo=2, hi=7), 'k': P(T('honey'), rod(90), lo=3, hi=7), 'l': P(T('white'), sheet(), lo=6, hi=8)}, '''
................
......####......
......#kk#......
......#kk#......
.....#gggg#.....
......#gg#......
......#gg#......
.....#gggg#.....
....#gqqqqg#....
...#gqqqqqqg#...
...#qllllllq#...
...#qllllllq#...
...#qllllllq#...
...#gqqqqqqg#...
....#qqqqqq#....
.....######.....
''')
    # a small figure on the label, and an arrow down beside it
    return dots(dots(img, [(6, 11, 1), (6, 12, 1), (6, 10, 2), (9, 10, 2), (9, 11, 2), (8, 11, 3), (10, 11, 3), (9, 12, 2)], T('purple')), [(5, 8, 8), (4, 9, 8), (7, 4, 8)], g)


@item('star_lamp')
def star_lamp():
    c, b = tones('2a3a6c', '44589a', '6c84c4', 'a0b6e4', 'd8e4fa', n=9), T('white')
    img = thing({'c': P(c, ball(), lo=2, hi=7), 'b': P(b, rod(0), lo=3, hi=7), 'f': P(T('brass'), rod(0), lo=3, hi=7)}, '''
................
................
.....######.....
...##cccccc##...
..#cccccccccc#..
.#cccccccccccc#.
.#cccccccccccc#.
.#cccccccccccc#.
.#cccccccccccc#.
.#cccccccccccc#.
..############..
..#bbbbbbbbbb#..
.#bbbbbbbbbbbb#.
.#ffffffffffff#.
..############..
................
''')
    for x, y, big in ((5, 5, 1), (10, 6, 1), (7, 8, 0), (3, 8, 0), (12, 8, 0), (8, 4, 0)):
        img = dots(img, [(x, y, 'fff6d0')], None)
        if big:
            img = dots(img, [(x - 1, y, 'ffe08a'), (x + 1, y, 'ffe08a'), (x, y - 1, 'ffe08a'), (x, y + 1, 'ffe08a')], None)
    # and some that have got out
    return dots(img, [(2, 1, 'ffe9a4'), (13, 2, 'fff6d0'), (0, 4, 'c8d4ff'), (15, 5, 'c8d4ff'), (8, 0, 'fff6d0')], None)


# ------------------------------------------------------------------ what comes off the one on the chair, folded or hung up
PLAID, SATIN_ = tones('1c1834', '332c58', '4c447a', '6c649c', '948cba', 'bcb6d8', n=9), tones('2a4a4e', '447074', '6a9c98', '9cc6b8', 'cfe8d8', n=9)
FELT_ = tones('2a1a10', '46301e', '664a30', '8a6a48', 'b2946c', 'd6bf98', n=9)
JEAN = tones('14213c', '213658', '345078', '53749c', '86a4c2', 'b8cede', n=9)


@item('wear_hat')
def wear_hat():
    return thing({'f': P(FELT_, ball(cy=5, ry=7), lo=3, hi=8), 'b': P(T('black'), rod(90), lo=2, hi=7), 'r': P(FELT_, level(0), lo=5, hi=7), 'u': P(FELT_, level(0), lo=1, hi=2)}, '''
................
................
.....##..##.....
....#ff##ff#....
....#ffffff#....
...#ffffffff#...
...#ffffffff#...
...#ffffffff#...
...#bbbbbbbb#...
...#bbbbbbbb#...
.##rrrrrrrrrr##.
#rrrrrrrrrrrrrr#
.##uuuuuuuuuu##.
...##########...
................
................
''')


@item('wear_scarf')
def wear_scarf():
    y, p = T('yellow'), T('purple')
    return thing({'y': P(y, rod(90), lo=3, hi=7), 'p': P(p, rod(90), lo=3, hi=7), 'l': P(y, rod(0), lo=2, hi=7), 'm': P(p, rod(0), lo=2, hi=7)}, '''
................
...#########....
..#llmmllmml#...
.#lmmllmmllmm#..
.#mml#####mll#..
.#ml#.....#lm#..
.#lmm####mmll#..
..#lmmllmmll##..
...#yyyy##yyy#..
...#pppp##ppp#..
...#pppp##ppp#..
...#yyyy##yyy#..
...#yyyy##pyp#..
...#pppp#.#.#...
...#y#p#........
....#.#.........
''')


@item('wear_robe')
def wear_robe():
    img = thing({'p': P(PLAID, puff(3.0), lo=2, hi=7), 's': P(SATIN_, rod(90), lo=3, hi=7), 'd': P(T('black'), level(0), lo=1, hi=1), 'c': P(SATIN_, rod(0), lo=2, hi=6)}, '''
.....##..##.....
...##ps##sp##...
..#pppsddsppp#..
.#ppppsddspppp#.
.#ppppsddspppp#.
#pppppsddsppppp#
#pp#ppsddspp#pp#
#pp#ppsddspp#pp#
#cc#cccccccc#cc#
.##.#psddsp#.##.
....#psddsp#....
...#ppsddspp#...
...#ppsddspp#...
...#ppsddspp#...
...#ppsddspp#...
....########....
''')
    for y in range(16):
        for x in range(16):
            if (x % 4 == 1 or y % 4 == 3) and img.getpixel((x, y))[3] and img.getpixel((x, y))[:3] in [tuple(c[:3]) for c in PLAID]:
                img.putpixel((x, y), blend(img.getpixel((x, y)), SATIN_[6], 0.28))
    return img


@item('wear_jumper')
def wear_jumper():
    r, w = T('red'), T('white')
    return thing({'r': P(r, puff(3.0), lo=3, hi=7), 'w': P(w, puff(3.0), lo=4, hi=8), 'd': P(r, level(0), lo=1, hi=1), 'c': P(w, rod(0), lo=4, hi=7)}, '''
................
.....#cccc#.....
...##rcddcr##...
..#rrrrccrrrr#..
.#wwwwwwwwwwww#.
.#wwwwwwwwwwww#.
#rrrrrrrrrrrrrr#
#rr#rrrrrrrr#rr#
#ww#wwwwwwww#ww#
#ww#wwwwwwww#ww#
#rr#rrrrrrrr#rr#
#cc#rrrrrrrr#cc#
.##.#wwwwww#.##.
....#wwwwww#....
....#cccccc#....
.....######.....
''')


@item('wear_shirt')
def wear_shirt():
    w = T('white')
    img = thing({'w': P(w, puff(3.0), lo=4, hi=8), 'c': P(w, facets(), lo=6, hi=8) if False else P(w, level(0), lo=7, hi=8), 'd': P(T('blue'), level(0), lo=2, hi=2), 'b': P(w, level(0), lo=2, hi=3)}, '''
................
....##....##....
...#ccc##ccc#...
..#wwccccccww#..
.#wwwwcccwwwww#.
#wwwwwwbwwwwwww#
#www#wwwwww#www#
#ww##wwbwww##ww#
.##.#wwwwww#.##.
....#wwbwww#....
....#wwwwww#....
....#wwbwww#....
....#wwwwww#....
....#wwwwww#....
.....##ww##.....
.......##.......
''')
    for y in range(16):
        for x in range(1, 15, 3):
            c = img.getpixel((x, y))
            if c[3] and sum(c[:3]) > 420:
                img.putpixel((x, y), blend(c, rgb('5a86c4'), 0.35))
    return img


@item('wear_belt')
def wear_belt():
    l = tones('1e100a', '382014', '583420', '805234', 'b08258', n=9)
    return thing({'l': P(l, ball(), lo=2, hi=7), 'g': P(T('brass'), facets() if False else rod(0), lo=4, hi=8), 'd': P(l, level(0), lo=0, hi=0)}, '''
................
................
....######......
..##llllll##....
.#lll####lll#...
.#ll#....#ll#...
#ll#......#ll#..
#ll#......#ll#..
#ll#....#gggg###
#ll#....#gddgll#
.#ll#...#gddgld#
.#lll####gggg###
..##llllllll#...
....########....
................
................
''')


@item('wear_trousers')
def wear_trousers():
    img = thing({'j': P(JEAN, puff(3.0), lo=2, hi=7), 'c': P(JEAN, rod(0), lo=5, hi=8), 'p': P(T('purple'), level(0), lo=4, hi=5), 'b': P(JEAN, rod(0), lo=3, hi=6)}, '''
................
...##########...
...#bbbbbbbb#...
...#jjjjjjjj#...
...#jjjjjjjj#...
...#jjjjjjjj#...
..#jjjj##jjjj#..
..#jjjj##jjjj#..
..#jjpp#.#jjj#..
..#jjpp#.#jjj#..
..#jjjj#.#jjjj#.
..#jjj#..#jjjj#.
..#jjj#..#jjjj#.
..#ccc#..#cccc#.
..#####..######.
................
''')
    y = T('yellow')
    return dots(img, [(7, 3, 5), (7, 4, 4), (8, 5, 4), (4, 4, 5), (5, 4, 5), (10, 4, 5), (11, 4, 5), (3, 8, 4), (3, 10, 4), (12, 8, 4), (12, 10, 4)], y)


# ------------------------------------------------------------------ the later badges
@item('badge_4', 'badge_5', 'badge_6', 'badge_7')
def badges():
    w, y, r, k, p, b = T('white'), T('yellow'), T('red'), T('black'), T('purple'), T('brown')
    # a black button; a moth; a shirt on a hanger; a black thing with two eyes that is not at all angry
    a = badge('pink', lambda i: dots(dots(i, [(x, yy, 2 if x + yy < 15 else 1) for x in range(5, 11) for yy in range(5, 11) if (x, yy) not in ((5, 5), (10, 5), (5, 10), (10, 10))], k), [(6, 7, 6), (9, 7, 6), (7, 6, 5), (7, 7, 8), (8, 8, 8)], w))
    c = badge('purple', lambda i: dots(dots(i, [(4, 5, 5), (5, 5, 6), (6, 6, 6), (4, 6, 6), (5, 6, 7), (5, 7, 6), (6, 7, 7), (5, 8, 5), (6, 8, 5), (11, 5, 4), (10, 5, 5), (9, 6, 5), (11, 6, 5), (10, 6, 6), (10, 7, 5), (9, 7, 6), (10, 8, 4), (9, 8, 4), (4, 7, 5), (11, 7, 4)], w), [(7, 6, 5), (8, 6, 4), (7, 7, 5), (8, 7, 4), (7, 8, 4), (8, 8, 3), (7, 9, 4), (7, 10, 3), (6, 4, 5), (9, 4, 5), (7, 5, 5), (8, 5, 4)], b))
    d = badge('cyan', lambda i: dots(dots(i, [(7, 3, 7), (8, 4, 6), (7, 5, 6)], T('brass')), [(6, 6, 7), (7, 6, 7), (8, 6, 7), (9, 6, 6), (5, 6, 7), (10, 6, 5), (4, 7, 6), (11, 7, 4), (5, 7, 6), (10, 7, 5)] + [(x, yy, 7 if x < 8 else 6) for x in range(6, 10) for yy in range(7, 12)] + [(7, 7, 3), (8, 7, 3), (8, 9, 3), (8, 11, 3)], w))
    e = badge('green', lambda i: dots(dots(i, [(x, yy, 1 + (x + yy) % 2) for yy in range(5, 12) for x in range(4 + (yy < 6), 12 - (yy < 6))] + [(5, 4, 2), (7, 4, 1), (9, 4, 2), (4, 4, 1), (11, 4, 1), (3, 8, 1), (12, 9, 1)], k), [(6, 7, 8), (9, 7, 8), (6, 8, 7), (9, 8, 7), (7, 10, 6), (8, 10, 6)], w))
    return [a, c, d, e]


# ================================================================== blocks
@block('sewn_button')
def sewn_button():
    img = black_button()
    return img


@block('camphor')
def camphor():
    # crystals pressed together: soft lumps, and here and there a facet that catches what light there is
    r = ramp(('a9b2d2', 'c2cbe4', 'dae1f2', 'eef2fb', 'ffffff'), 13)
    img = lay(field(lambda x, y: 0.56 + (nz(x, y, 511, 5, 5) - 0.5) * 0.44 + (nz(x, y, 513, 2.4, 2.4) - 0.5) * 0.24), r)
    for x, y in ((2, 3), (9, 1), (13, 6), (6, 8), (1, 12), (11, 13), (15, 10)):
        img.putpixel((x, y), r[12]); img.putpixel(((x + 1) % 16, (y + 1) % 16), r[2]); img.putpixel(((x + 1) % 16, y), r[9])
    return img


@block('looking_glass', 'looking_glass_glint')
def looking_glass():
    r = ramp(('5c7488', '7d96a8', 'a2b8c4', 'c6d8dc', 'eaf4f2'), 15)
    plain = lay(field(lambda x, y: 0.44 + (nz(x, y, 517, 8, 8) - 0.5) * 0.10), r)
    glint = lay(field(lambda x, y: 0.44 + (nz(x, y, 517, 8, 8) - 0.5) * 0.10 + (0.40 if (x + y) % 16 in (5, 6, 7) else 0.20 if (x + y) % 16 in (4, 8, 11) else 0.0)), r)
    return [plain, glint]


@block('candle_wax', 'candle_flame')
def candle_block():
    w = ramp(('b49c74', 'd2bf98', 'e8dab8', 'f6eed6', 'fffaf0'), 13)
    wax = lay(field(lambda x, y: 0.66 - 0.020 * y + (nz(x, y, 521, 3, 7) - 0.5) * 0.26 + (0.12 if x % 5 == 1 else 0.0)), w)
    f = Image.new('RGBA', (16, 16), CLEAR)
    rows = ('.......a........', '......ab........', '......bb........', '.....abbc.......', '.....bccb.......', '....abccb.......', '....bcddcb......', '....bcddcb......', '....becdcb......', '.....beeb.......', '......kk........', '......kk........')
    pal = {'a': 'ff9a3c', 'b': 'ffb84c', 'c': 'ffe08a', 'd': 'fff8d8', 'e': 'f0762c', 'k': '2a2028'}
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c in pal:
                f.putpixel((x, y + 4), rgb(pal[c]))
    return [wax, f]


@block('glow_moon_off', 'glow_bulb_off')
def lights_out():
    # the same things with nothing burning in them: milky plastic and grey glass
    m = ramp(('6c6a76', '85828c', '9e9aa0', 'b6b0b0', 'cac2ba'), 11)
    b = ramp(('5a6070', '727a8a', '8c94a2', 'a8b0ba', 'c8d0d4'), 11)
    moon = lay(field(lambda x, y: 0.58 + (nz(x, y, 106, 6, 6) - 0.5) * 0.34), m)
    bulb = lay(field(lambda x, y: 0.50 + (nz(x, y, 105, 6, 6) - 0.5) * 0.30 + (0.22 if (x + y) % 16 in (6, 7) else 0.0)), b)
    return [moon, bulb]


@block('switch_plate', 'switch_key', 'switch_key_lit', 'switch_button', 'switch_button_lit', 'switch_box', 'switch_cord')
def switches():
    """The plate of a switch, its key (with a little lamp in it that burns while the thing does), the button of the lamp, the box on the cord of the coloured lights."""
    ivory = ramp(('9a8c74', 'b8ab90', 'd2c7ac', 'e6ddc6', 'f6f0e0'), 13)
    plate = lay(field(lambda x, y: 0.62 + (nz(x, y, 641, 7, 7) - 0.5) * 0.16 - 0.018 * (y - 8)), ivory)
    for x, y in ((8, 1), (7, 1), (8, 14), (7, 14)):
        plate.putpixel((x, y), rgb('8f8a86')); plate.putpixel((x, y + (0 if y == 1 else 0)), rgb('a8a4a0' if x == 7 else '6c6864'))

    def key(lit):
        img = lay(field(lambda x, y: 0.70 + (nz(x, y, 643, 6, 6) - 0.5) * 0.12 - 0.020 * (y - 6)), ivory)
        # (a window in it, two texels by five, with a lamp behind)
        for y in range(2, 6):
            for x in (3, 4):
                img.putpixel((x, y), rgb(('ffd27a', 'ffb648', 'ff9a34', 'f2822a')[y - 2] if lit else ('6e4a3e', '603c34', '52322e', '482a2a')[y - 2]))
        return img

    def button(lit):
        r = ramp(('5c1414', '8a2222', 'b43634', 'd45a4c', 'f08a74'), 13) if not lit else ramp(('a83a22', 'd25e2c', 'f0863a', 'ffb25a', 'ffe09a'), 13)
        return lay(field(lambda x, y: 0.62 - 0.05 * math.hypot(x - 2.5, y - 2.0) + (nz(x, y, 645, 5, 5) - 0.5) * 0.14), r)
    g = ramp(('0f2a1c', '1a4029', '275838', '3a7449', '58925e'), 13)
    box = lay(field(lambda x, y: 0.56 + (nz(x, y, 647, 6, 6) - 0.5) * 0.18 - 0.02 * (y - 6) + (0.16 if y in (0, 5) else 0.0)), g)
    cord = lay(field(lambda x, y: 0.52 + (0.24 if (x + y) % 4 in (0, 1) else -0.14) + (nz(x, y, 649, 3, 3) - 0.5) * 0.1), g)
    return [plate, key(False), key(True), button(False), button(True), box, cord]


HUES = (('7a1420', 'c4283a', 'f2566a', 'ffa4a8', 'ffe4dc'), ('7c3a08', 'd2700e', 'ffa02e', 'ffd074', 'fff2cc'), ('6a5a06', 'c4a812', 'f8dc3a', 'fff08a', 'fffbdc'),
        ('0c4a22', '1c8a3e', '46c862', '9cf0a0', 'e6ffe4'), ('0e2a72', '2458c8', '4e94f8', '9accff', 'e6f6ff'), ('46127a', '8434c0', 'be6cf0', 'e4b0ff', 'faeaff'))


@block(*[f'fairy_{k}_{h}' for k in ('lit', 'dull') for h in range(6)])
def fairies():
    """Six bulbs, each as large as a thumb is there: eight texels by eleven, a drop with its point down. With a light in it, and without."""
    out = []
    for lit in (True, False):
        for cols in HUES:
            r = ramp(cols if lit else [blend(rgb(c), rgb('1c1c2c'), 0.50) for c in cols[:4]] + [blend(rgb(cols[4]), rgb('5a5a72'), 0.4)], 13)

            def f(x, y):
                k = 0.70 - 0.055 * math.hypot(x % 8 - 2.6, (y - 4.0) * 0.8) - 0.02 * max(0, y - 6) + (nz(x, y, 655, 4, 4) - 0.5) * 0.06
                if lit:
                    # the wire that burns in it
                    k += 0.42 * math.exp(-((x % 8 - 3.5) ** 2 / 3.4 + (y - 4.6) ** 2 / 9.0))
                if x % 8 in (1, 2) and y in (1, 2, 3) and not (x % 8 == 2 and y == 3):
                    k = 0.98 if lit else 0.86
                return k
            out.append(lay(field(f), r))
    return out


@block('star_lamp_dome', 'star_lamp_dome_off', 'star_lamp_foot')
def star_lamp_block():
    """A dome of dark blue tin with stars cut out of it, and the painted wood it stands on."""
    blue = ramp(('16204a', '22306a', '32468c', '4a64ae', '7c96d0'), 13)

    def dome(lit):
        img = lay(field(lambda x, y: 0.50 + (nz(x, y, 651, 5, 5) - 0.5) * 0.20 - 0.018 * (y - 6) + (0.20 if y == 0 else 0.0)), blue)
        a, b, c = ('ffffff', 'ffe9a4', 'f6b84a') if lit else ('5a5c70', '484a62', '3a3c56')
        for x, y, big in ((3, 3, 1), (10, 2, 0), (13, 5, 1), (7, 6, 0), (1, 8, 0), (5, 11, 1), (11, 10, 0), (14, 12, 0), (8, 14, 0), (2, 14, 0), (15, 0, 0), (6, 1, 0), (0, 4, 0), (9, 5, 0), (4, 7, 0), (15, 8, 0), (9, 9, 0), (2, 11, 0)):
            img.putpixel((x, y), rgb(a if big else b))
            if big:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    img.putpixel(((x + dx) % 16, (y + dy) % 16), rgb(b))
                for dx, dy in ((1, 1), (-1, -1)):
                    img.putpixel(((x + dx) % 16, (y + dy) % 16), rgb(c))
        return img
    w = ramp(('8a7458', 'b09a78', 'd2c09c', 'ebdfc2', 'fbf5e4'), 13)
    foot = lay(field(lambda x, y: 0.62 + (nz(x, y, 653, 9, 2) - 0.5) * 0.28 + (0.14 if y % 16 == 0 else 0.0)), w)
    for x in range(16):
        foot.putpixel((x, 3), at_brass(x)); foot.putpixel((x, 4), at_brass(x + 5, -2))
    return [dome(True), dome(False), foot]


def at_brass(x, d=0):
    r = ramp(('5a3c10', '8a6420', 'b88c34', 'dcb658', 'f8e29a'), 13)
    return r[max(0, min(12, 7 + d + (2 if x % 5 == 1 else -1 if x % 5 == 3 else 0)))]


def stars():
    """What the lamp throws on the walls: a large star, a small one, the moon, a spark. White: whoever draws them gives them their tint."""
    img = Image.new('RGBA', (32, 16), (0, 0, 0, 0))
    big = ('....1....', '....2....', '...131...', '12.343.21', '.2344432.', '..34543..', '.2344432.', '.13...31.', '.2.....2.')
    moon = ('..23331..', '.2443....', '2443.....', '344......', '344......', '344......', '2443.....', '.2443..1.', '..23332..')
    little = ('..2..', '.242.', '24542', '.242.', '..2..')
    spark = ('.2.', '242', '.2.')
    for rows, ox in ((big, 0), (little, 10), (moon, 16), (spark, 26)):
        for y, row in enumerate(rows):
            for x, c in enumerate(row):
                if c != '.':
                    v = (0, 70, 120, 170, 215, 255)[int(c)]
                    img.putpixel((ox + x, y), (v, v, v, 255))
    save(img, 'entity/bed/stars.png')


def effects():
    """The sign of being small, beside those of the other effects (18 by 18): somebody, and the same one again beside them, a good deal less of them."""
    p = tones('3c1a50', '6c3a88', '9a62b4', 'c892d8', 'ecc8f4', 'ffffff', n=9)
    img = draw({'b': P(p, ball(), lo=3, hi=7), 'h': P(p, ball(), lo=4, hi=8), 'a': P(T('yellow'), level(0), lo=6, hi=6)}, '''
..................
....####..........
...#hhhh#.........
...#hhhh#.........
...#hhhh#...a.....
....####....a.....
...#bbbb#...a.....
..#bbbbbb#.aaa....
..#bbbbbb#..a.....
..#b#bb#b#........
..#b#bb#b#..##....
..###bb###.#hh#...
...#bbbb#..#hh#...
...#b##b#..####...
...#b##b#.#bbbb#..
...#b##b#..#bb#...
...#b##b#..#bb#...
...##..##..####...
''')
    save(img, 'mob_effect/bed_small.png')


def main(argv):
    done, n = set(), 0
    for table, folder in ((BLOCK, 'block'), (ITEM, 'item')):
        for name in table:
            if argv and not any(a in name for a in argv):
                continue
            f, group = table[name]
            if (folder, group) in done:
                continue
            done.add((folder, group))
            q = f()
            for k, img in zip(group, q if isinstance(q, list) else [q]):
                save(img, f'{folder}/bed_{k}.png')
                n += 1
    if not argv or 'small' in argv:
        effects()
    if not argv or 'stars' in argv:
        stars()
    print(n, 'pictures of the later nights')


if __name__ == '__main__':
    main(sys.argv[1:])
