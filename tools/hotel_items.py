"""The small things of the hotel, as they lie in a pocket. Drawn like the other things of the mod (tone.py): a map of letters, each part lit by its form.
    python3 tools/hotel_items.py            all of them
The models that show them, and those of the hotel's blocks in the hand, are written by hotel_shown.py."""
import math, os, sys
from PIL import Image
from hotel_kit import *
from tone import Part as P, draw, rod, ball, sheet, fade, level, puff, facets, both
from px import rgb

WHITE = tones('8c7f8e', 'aea2ac', 'ccc2c4', 'e2dad6', 'f1ebe2', 'faf6ee', 'fffdf8')                     # terry cloth, china: warm in the light, grey violet in the shade
WINE = DYE['red']
NAVY = DYE['blue']
BRONZE = tones('32100a', '5c2614', '8c4622', 'b46a36', 'd49258', 'eebc86', 'fce4bc')
SILVER = tones('2c3140', '4c5264', '737a8c', '9ea5b4', 'c8cdd8', 'e6e9ef', 'fdfdfd')
GOLD = tones('5a2606', '8f4a0e', 'c77f16', 'ecae26', 'fbd654', 'fdf28a', 'fffde4')
JET = tones('08070e', '15131f', '262334', '3b384e', '57546e', '7c7a94', 'aeacc0')
PEARL = tones('5c4a72', '8a7aa0', 'b8a8c4', 'dccedc', 'f2e8ec', 'fdf8f6', 'ffffff')
BLUEPRINT = tones('122a52', '1c3d70', '28528e', '3768a8', '4c80be', '6c9ad0', '98bce2')
SKETCH = (232, 242, 252, 255)
COCOA = tones('1e0c08', '3a180e', '582a18', '744024', '905a38', 'b07c54', 'd2a880')
MADE = {}

def it(f):
    MADE['hotel_' + f.__name__] = f
    return f

def dots(img, r, pts):
    for x, y, t in pts:
        img.putpixel((x, y), tone(r, t))
    return img

# ------------------------------------------------------------------------------------------------ the guest's own papers
CARD_ = '''
................
................
................
.##############.
.#cccccccccccc#.
.#cccccccccccc#.
.#cccccccccccc#.
.#cccccccccccc#.
.#cccccccccccc#.
.#cccccccccccc#.
.#cccccccccccc#.
.#cccccccccccc#.
.##############.
................
................
................
'''
BELL_SIGN = '''
...k...
..kkk..
.kkkkk.
.kkkkk.
kkkkkkk
'''

def bell_on(img, x, y, r, hi, lo):
    for j, row in enumerate(BELL_SIGN.strip('\n').split('\n')):
        for i, ch in enumerate(row):
            if ch == 'k':
                img.putpixel((x + i, y + j), tone(r, hi if i + j < 5 else lo))
    return img

@it
def card():
    # two cards, one slipped out from behind the other; the bell of the house on the upper one
    img = draw({'c': P(PAPER, fade(0.5, 1.0, 0.95, 0.35), lo=6, hi=10, line=(3, 4, 5)), 'b': P(WINE, sheet(), lo=3, hi=6, line=(1, 2, 3))}, '''
................
................
....##########..
....#bbbbbbbb#..
.###########b#..
.#ccccccccc#b#..
.#ccccccccc#b#..
.#ccccccccc#b#..
.#ccccccccc#b#..
.#ccccccccc#b#..
.#ccccccccc#b#..
.#ccccccccc#b#..
.#ccccccccc###..
.###########....
................
................
''')
    for i in range(3, 10):                                                    # a line of gold round it
        for y in (6, 11):
            img.putpixel((i, y), tone(BRASS, 6 if y == 6 else 5))
    img.putpixel((2, 6), tone(BRASS, 5)); img.putpixel((10, 6), tone(BRASS, 5)); img.putpixel((2, 11), tone(BRASS, 4)); img.putpixel((10, 11), tone(BRASS, 4))
    dots(img, WINE, [(6, 7, 5), (5, 8, 5), (6, 8, 6), (7, 8, 4), (4, 9, 5), (5, 9, 6), (6, 9, 5), (7, 9, 4), (8, 9, 3)])
    dots(img, WINE, [(4, 10, 3), (5, 10, 3), (6, 10, 3), (7, 10, 2), (8, 10, 2)])
    dots(img, BRASS, [(10, 4, 0)]) if False else None
    return img

def guest_card(r, sign, step):
    def make():
        img = draw({'c': P(r, fade(0.75, 1.0, 1.0, 0.0), lo=3, hi=8, line=(0, 1, 2))}, CARD_)
        for x, y in ((1, 3), (14, 3), (1, 12), (14, 12)):
            img.putpixel((x, y), CLEAR)
        for x in range(2, 14):
            img.putpixel((x, 4), tone(r, 9 if x < 9 else 7.5))                   # the light along its upper edge
        for y in range(5, 12):
            img.putpixel((2, y), tone(r, 8 if y < 9 else 6))
        # a gleam goes over it aslant
        for k in range(8):
            for d, t in ((0, 1.6), (1, 1.0)):
                x, y = 9 - k + d + 2, 4 + k
                if 2 < x < 14 and y < 12:
                    img.putpixel((x, y), blend(img.getpixel((x, y)), tone(r, 10), 0.30 * t))
        dark, light = tone(r, 1.5), tone(r, 9)
        for j, row in enumerate(BELL_SIGN.strip('\n').split('\n')):               # the bell pressed into it
            for i, ch in enumerate(row):
                if ch == 'k':
                    img.putpixel((3 + i, 5 + j), sign[0] if sign else dark)
        img.putpixel((5, 6), sign[1] if sign else tone(r, 3.5)); img.putpixel((5, 7), sign[1] if sign else tone(r, 3.0))
        for k in range(step):                                                 # as many studs as the card has steps
            img.putpixel((12 - k * 2, 10), light); img.putpixel((12 - k * 2, 11), dark) if False else None
        for x in range(8, 13):
            img.putpixel((x, 7), sign[0] if sign and x % 2 else dark) if x in (11, 12) else None
        return img
    return make
_G = lambda t: tone(GOLD, t)
MADE['hotel_guest_card'] = MADE['hotel_guest_card_1'] = guest_card(BRONZE, None, 1)
MADE['hotel_guest_card_2'] = guest_card(SILVER, None, 2)
MADE['hotel_guest_card_3'] = guest_card(GOLD, None, 3)
MADE['hotel_guest_card_4'] = guest_card(JET, (_G(6), _G(8)), 4)
MADE['hotel_guest_card_5'] = guest_card(DYE['purple'], (_G(7), _G(9)), 5)

@it
def booklet():
    img = draw({'c': P(WINE, fade(0.6, 1.0, 0.9, 0.2), lo=3, hi=7, line=(0, 1, 2)), 'p': P(PAPER, level(0.6), lo=6, hi=9, line=(2, 3, 4)), 's': P(WINE, level(0.3), lo=2, hi=5, line=(0, 1, 1))}, '''
................
..###########...
..#sccccccccc#..
..#sccccccccc#..
..#sccccccccc#..
..#sccccccccc#..
..#sccccccccc#..
..#sccccccccc#..
..#sccccccccc#..
..#sccccccccc#..
..#sccccccccc#..
..#sccccccccc#..
..#sccccccccc#..
..#spppppppp##..
...##########...
................
''')
    for x in range(5, 12):
        img.putpixel((x, 3), tone(BRASS, 6.5)); img.putpixel((x, 11), tone(BRASS, 4.5))
    for y in range(4, 11):
        img.putpixel((5, y), tone(BRASS, 6)); img.putpixel((11, y), tone(BRASS, 4.5))
    dots(img, BRASS, [(8, 5, 8), (7, 6, 8), (8, 6, 7), (9, 6, 5), (7, 7, 7), (8, 7, 6), (9, 7, 5), (6, 8, 6), (7, 8, 6), (8, 8, 5), (9, 8, 4), (10, 8, 4) if False else (9, 8, 4)])
    dots(img, PAPER, [(7, 10, 8), (8, 10, 8), (9, 10, 7)])
    return img

# ------------------------------------------------------------------------------------------------ money and keys
@it
def tip():
    # a counter of the house with the bell struck on it, and another behind it
    img = draw({'a': P(BRASS, fade(0.7, 1.0, 1.0, 0.0), lo=5, hi=9, line=(1, 2, 3)), 'b': P(BRASS, fade(0.7, 1.0, 0.9, 0.0), lo=3, hi=7, line=(0, 1, 2))}, '''
................
...#####........
..#bbbbb##......
.#bbbbbbb#......
#bbbbbb######...
#bbbbb#aaaaaa#..
#bbbb#aaaaaaaa#.
#bbb#aaaaaaaaaa#
.#bb#aaaaaaaaaa#
..##aaaaaaaaaaa#
....#aaaaaaaaaa#
....#aaaaaaaaaa#
.....#aaaaaaaa#.
......#aaaaaa#..
.......######...
................
''')
    img.putpixel((3, 9), CLEAR); img.putpixel((4, 9), tone(BRASS, 2))
    for x, y in ((6, 6), (7, 5), (8, 5), (9, 5), (5, 7), (5, 8), (6, 6)):                                             # its raised rim
        img.putpixel((x, y), tone(BRASS, 10))
    for x, y in ((13, 12), (14, 11), (14, 10), (14, 9), (12, 13), (11, 13), (10, 13)):
        img.putpixel((x, y), tone(BRASS, 3.5))
    dots(img, BRASS, [(9, 7, 3), (10, 7, 3), (8, 8, 3), (9, 8, 9.5), (10, 8, 7), (11, 8, 3), (8, 9, 3), (9, 9, 8.5), (10, 9, 6), (11, 9, 3), (7, 10, 3), (8, 10, 8), (9, 10, 7), (10, 10, 6), (11, 10, 5), (12, 10, 3), (7, 11, 2.5), (8, 11, 2.5), (9, 11, 2.5), (10, 11, 2.5), (11, 11, 2.5), (12, 11, 2.5)])
    return img

@it
def key():
    # a key with a long bit, and the pear-shaped fob every key of the house hangs on, so that nobody forgets it in a pocket
    img = draw({'k': P(BRASS, rod(-45), lo=4, hi=9, line=(1, 2, 3)), 'o': P(BRASS, ball(), lo=4, hi=9, line=(1, 2, 3)), 'f': P(WINE, ball(), lo=3, hi=7, line=(0, 1, 2)), 'r': P(BRASS, level(0.7), lo=4, hi=8, line=(1, 2, 3))}, '''
................
..........####..
.........#oooo#.
........#oo##oo#
........#oo.#oo#
........#oo##oo#
.......#kkoooo#.
......#kkk####..
.....#kkk#rr#...
....#kkk#..#f#..
...#kkk#..#fff#.
..#kkkk##.#fff#.
.#kk#kkk##fffff#
.#kkk#kk##fffff#
..###.##..#fff#.
...........###..
''')
    dots(img, BRASS, [(12, 12, 8), (12, 11, 7), (12, 13, 6)])
    return img

# ------------------------------------------------------------------------------------------------ what is taken home
HANGER = '''
................
.....######.....
....#ssssss#....
....#ss##ss#....
....#s#..#s#....
....#s#..#s#....
....#ss##ss#....
....#ssssss#....
....#ssssss#....
....#ssssss#....
....#ssssss#....
....#ssssss#....
....#ssssss#....
....#ssssss#....
.....######.....
................
'''
@it
def sign_quiet():
    img = draw({'s': P(WINE, fade(0.4, 1.0, 0.9, 0.25), lo=4, hi=7, line=(0, 1, 2))}, HANGER)
    dots(img, PAPER, [(7, 8, 10), (8, 8, 9), (6, 9, 9), (7, 9, 10), (6, 10, 9), (6, 11, 8), (7, 11, 9), (7, 12, 8), (8, 12, 8), (9, 11, 7)])          # a moon
    dots(img, BRASS, [(9, 9, 9)])
    return img
@it
def sign_tidy():
    img = draw({'s': P(DYE['green'], fade(0.4, 1.0, 0.9, 0.25), lo=4, hi=7, line=(0, 1, 2))}, HANGER)
    dots(img, BRASS, [(9, 7, 7), (8, 8, 7), (8, 9, 6)])                                      # a broom
    dots(img, PAPER, [(7, 10, 9), (8, 10, 8), (6, 11, 9), (7, 11, 10), (8, 11, 8), (6, 12, 8), (7, 12, 8), (8, 12, 7), (9, 12, 6)])
    return img
MADE['hotel_sign'] = MADE['hotel_sign_quiet']

@it
def robe():
    cloth_ = P(WHITE, fade(0.7, 1.0, 1.0, 0.1), lo=4, hi=9, line=(1, 2, 3))
    img = draw({'w': cloth_, 'l': P(WHITE, fade(0.4, 1.0, 1.0, 0.3), lo=5, hi=9, line=(1, 2, 3)), 'c': P(WINE, sheet(), lo=4, hi=7, line=(1, 2, 3)), 'b': P(WINE, sheet(), lo=3, hi=7, line=(0, 1, 2))}, '''
................
....##....##....
..##wcc##ccw##..
.#wwwwccccwwww#.
.#wwwwwccwwwww#.
#www#wwwcwww#ww#
#ww##wwwcwww##w#
#ww##wwwcwww##w#
#cc##bbbbbbb##c#
.##.#bbbbbbb#.#.
....#wwwcbww#...
....#wwwcbww#...
...#wwwwcwbww#..
...#wwwwcwwww#..
...#cccccccccc#.
....##########..
''')
    # the fold where one side lies over the other, and the loops of the terry
    dots(img, WHITE, [(8, 5, 4), (8, 6, 4), (8, 7, 4), (8, 10, 4), (8, 11, 4), (8, 12, 4), (8, 13, 4), (6, 6, 8.5), (10, 5, 6), (6, 12, 7), (11, 12, 4), (5, 13, 7), (2, 5, 8), (3, 4, 9)])
    return img

@it
def slippers():
    # the pair as it stands by the bed, seen from above: a cap of terry over the toes, the rest open
    img = draw({'w': P(WHITE, ball(bounce=0.0), lo=5, hi=10, line=(1, 2, 3), apart=True), 'i': P(WINE, fade(0.4, 1.0, 0.8, 0.2), lo=3, hi=6, line=(0, 1, 2), apart=True), 'c': P(WINE, sheet(), lo=5, hi=8, line=(1, 2, 3))}, '''
................
..####...####...
.#wwww#.#wwww#..
#wwwwww##wwwww#.
#wwwwww##wwwwww#
#wwwwww##wwwwww#
#wwwwww##wwwwww#
#cccccc##cccccc#
#iiiiii##iiiiii#
#iiiiii##iiiiii#
#iiiiii##iiiiii#
.#iiii#.#iiiiii#
.#iiii#..#iiii#.
.#iiii#..#iiii#.
..####....####..
................
''')
    dots(img, BRASS, [(3, 4, 8), (3, 5, 6), (11, 4, 8), (11, 5, 6), (2, 5, 7) if False else (4, 5, 5), (12, 5, 5)])
    return img

@it
def tea():
    img = draw({'w': P(WHITE, rod(0), lo=4, hi=10, line=(1, 2, 3)), 't': P(COCOA, sheet(), lo=5, hi=8, line=(2, 3, 4)), 's': P(WHITE, fade(1.0, 0.6, 1.0, 0.3), lo=4, hi=9, line=(1, 2, 3)), 'h': P(WHITE, level(0.6), lo=5, hi=8, line=(1, 2, 3))}, '''
................
................
................
................
...########.....
..#tttttttt###..
..#wttttttw#hh#.
..#wwwwwwww#.#h#
..#wwwwwwww#.#h#
..#wwwwwwww##h#.
...#wwwwww###...
....#wwww#......
.#############..
#sssssssssssss#.
.#############..
................
''')
    dots(img, BRASS, [(3, 7, 7), (4, 7, 7), (5, 7, 6), (6, 7, 6), (7, 7, 5), (8, 7, 5), (9, 7, 4)])          # a gilt line round the cup
    dots(img, WINE, [(5, 9, 6), (6, 9, 6), (6, 8, 7), (5, 8, 5) if False else (7, 9, 4), (6, 10, 4)])
    dots(img, BRASS, [(1, 13, 7), (13, 13, 4)])
    for x, y, a in ((5, 3, 150), (6, 2, 130), (5, 1, 90), (8, 3, 140), (9, 2, 120), (8, 1, 80), (8, 0, 40), (5, 0, 40)):          # it is hot
        img.putpixel((x, y), (244, 240, 236, a))
    return img

@it
def cocoa():
    img = draw({'m': P(WINE, rod(0), lo=2, hi=8, line=(0, 1, 2)), 'g': P(BRASS, rod(0), lo=4, hi=9, line=(1, 2, 3)), 't': P(COCOA, sheet(), lo=3, hi=6, line=(1, 2, 3)), 'h': P(WINE, level(0.6), lo=4, hi=7, line=(0, 1, 2)), 'z': P(WHITE, ball(), lo=6, hi=10, line=(3, 4, 5), apart=True)}, '''
................
................
................
....########....
...#ttzzttzt#...
...#tzzzttzz#...
...#gggggggg###.
...#mmmmmmmm#hh#
...#mmmmmmmm##h#
...#mmmmmmmm#.h#
...#mmmmmmmm##h#
...#mmmmmmmm#hh#
...#mmmmmmmm###.
...#gggggggg#...
....########....
................
''')
    dots(img, PAPER, [(7, 8, 9), (6, 9, 9), (7, 9, 9), (6, 10, 8), (7, 11, 8), (8, 11, 7), (8, 8, 8)])          # the moon of the house on it
    for x, y, a in ((6, 2, 140), (7, 1, 110), (6, 0, 60), (9, 2, 130), (10, 1, 100), (9, 0, 50)):
        img.putpixel((x, y), (244, 240, 236, a))
    return img

@it
def supper():
    # a silver cover on a tray, a napkin beside it; under the edge it is still hot
    img = draw({'d': P(SILVER, ball(), lo=2, hi=7.5, line=(1, 2, 3)), 'r': P(SILVER, fade(1.0, 0.35, 1.0, 0.0), lo=3, hi=9, line=(1, 2, 3)), 'k': P(BRASS, ball(), lo=4, hi=10, line=(1, 2, 3)), 't': P(SILVER, fade(1.0, 0.45, 1.0, 0.2), lo=3, hi=8, line=(0, 1, 2)),
                'n': P(WINE, fade(1.0, 0.5, 1.0, 0.4), lo=4, hi=8, line=(1, 2, 3))}, '''
................
................
......##........
.....#kk#.......
.....#kk#.......
....######......
..##dddddd##....
.#dddddddddd#...
.#dddddddddd#...
#dddddddddddd#..
#dddddddddddd##.
#rrrrrrrrrrrr#n#
################
#tttttttttttttt#
.##############.
................
''')
    # the bell of the house in the shine of the cover, a window's light, and the dark line of the table it reflects
    dots(img, SILVER, [(4, 7, 9), (5, 7, 10), (3, 8, 9), (4, 8, 10), (3, 9, 8), (2, 9, 8), (2, 10, 7), (6, 7, 8), (5, 8, 8), (9, 9, 3), (10, 9, 3), (8, 10, 3.5), (9, 10, 2.5), (10, 10, 2.5), (11, 10, 3), (11, 9, 3.5), (10, 8, 4), (6, 6, 8), (5, 6, 8.5), (7, 6, 7)])
    dots(img, BRASS, [(3, 13, 7), (4, 13, 7), (11, 13, 5), (12, 13, 5), (6, 3, 10)])
    dots(img, WINE, [(14, 11, 8), (14, 12, 6), (13, 12, 7), (13, 10, 7), (12, 12, 5), (14, 10, 6)])
    for x, y, a in ((2, 4, 90), (3, 3, 110), (2, 2, 70), (11, 4, 110), (12, 3, 90), (11, 2, 60), (12, 1, 35)):
        img.putpixel((x, y), (244, 240, 236, a))
    return img

# ------------------------------------------------------------------------------------------------ the three things of the room that is not there
@it
def umbrella():
    # rolled up, held together by a ribbon; the handle a crook of cane
    img = draw({'c': P(NAVY, rod(-45), lo=2, hi=8, line=(0, 1, 2)), 'g': P(BRASS, rod(-45), lo=5, hi=9, line=(1, 2, 3)), 'h': P(M['wood'], rod(-45), lo=3, hi=7, line=(0, 1, 2)), 'b': P(WINE, rod(-45), lo=4, hi=8, line=(0, 1, 2))}, '''
..............##
.............#g#
............#g#.
..........##c#..
.........#ccc#..
........#cccc#..
.......#cccc#...
......#bbcc#....
.....#ccbb#.....
.....#ccc#......
....#g###.......
...#hh#.........
..#hh#..........
#h##hh#.........
#hhhhh#.........
.#####..........
''')
    dots(img, NAVY, [(10, 5, 9), (9, 6, 9), (12, 4, 2.5), (11, 5, 3), (11, 6, 1.5), (10, 7, 2), (6, 9, 8), (7, 8, 7), (8, 9, 2)])
    dots(img, WINE, [(7, 7, 9), (8, 7, 7), (8, 8, 6), (9, 8, 3)])
    return img

@it
def lighter():
    img = draw({'b': P(BRASS, rod(0), lo=3, hi=9, line=(1, 2, 3)), 'l': P(BRASS, rod(0), lo=4, hi=9, line=(1, 2, 3)), 'i': P(STEEL, rod(0), lo=3, hi=8, line=(1, 2, 3)), 'f': P(EMBER, fade(0.0, -1.0, 1.0, 0.2), lo=5, hi=10, line=(3, 4, 5))}, '''
................
......#.........
.....#f#........
.....#ff#.......
....#fff#.###...
....#fff##lll#..
.....#f#.#lll#..
.....###.#lll#..
....#iii##lll#..
...########ll#..
...#bbbbbbb##...
...#bbbbbbb#....
...#bbbbbbb#....
...#bbbbbbb#....
...#bbbbbbb#....
....#######.....
''')
    dots(img, EMBER, [(6, 5, 10), (6, 4, 10), (5, 5, 9), (6, 6, 6)])
    dots(img, BRASS, [(7, 11, 2), (6, 12, 2), (7, 12, 8), (8, 12, 2), (6, 13, 2), (7, 13, 5), (8, 13, 2), (5, 14, 2), (6, 14, 2), (7, 14, 2), (8, 14, 2), (9, 14, 2)] if False else [(6, 12, 2.5), (7, 11, 2.5), (8, 12, 2.5), (7, 13, 2.5), (7, 12, 9)])
    return img

@it
def hairpin():
    # two legs of wire, one of them waved, bent out of one piece; a pearl where it is bent
    img = Image.new('RGBA', (16, 16), CLEAR)
    straight = [(11, 4), (10, 5), (9, 6), (8, 7), (7, 8), (6, 9), (5, 10), (4, 11), (3, 12), (2, 13)]
    waved = [(12, 6), (11, 7), (11, 8), (10, 9), (9, 9), (8, 10), (8, 11), (7, 12), (6, 12), (5, 13), (5, 14)]
    for pts, base in ((straight, 8.0), (waved, 6.5)):
        for x, y in pts:
            for dx, dy in ((1, 0), (0, 1)):
                if 0 <= x + dx < 16 and 0 <= y + dy < 16 and not img.getpixel((x + dx, y + dy))[3]:
                    img.putpixel((x + dx, y + dy), tone(STEEL, 1.5))
        for k, (x, y) in enumerate(pts):
            img.putpixel((x, y), tone(STEEL, base + (1.5 if k < 3 else 0.5 if k % 4 == 0 else 0.0)))
    dots(img, STEEL, [(2, 13, 5), (1, 14, 3), (5, 14, 4), (4, 15, 2)])
    pearl = draw({'p': P(PEARL, ball(), lo=4, hi=10, line=(1, 2, 3)), 'g': P(BRASS, ball(), lo=4, hi=9, line=(1, 2, 3))}, '''
.####.
#pppp#
#pppp#
#pppp#
#gppp#
.####.
''')
    img.alpha_composite(pearl, (10, 1))
    dots(img, BRASS, [(11, 5, 8), (10, 5, 6), (12, 6, 5)])
    return img

# ------------------------------------------------------------------------------------------------ for builders
SHEET_ = '''
................
................
.#############..
#rbbbbbbbbbbbr#.
#rbbbbbbbbbbbr#.
#rbbbbbbbbbbbr#.
#rbbbbbbbbbbbr#.
#rbbbbbbbbbbbr#.
#rbbbbbbbbbbbr#.
#rbbbbbbbbbbbr#.
#rbbbbbbbbbbbr#.
#rbbbbbbbbbbbr#.
#rbbbbbbbbbbbr#.
.#############..
................
................
'''
SKETCHES = {
    'doors': '''
..xxxxx..
..x...x..
..x.x.x..
..x...x..
..x..xx..
..x...x..
..x...x..
.xxxxxxx.
''',
    'walls': '''
xx.x.x.xx
x.x.x.x.x
.x..x..x.
x.x.x.x.x
xx.x.x.xx
.........
xxxxxxxxx
x...x...x
''',
    'lights': '''
....x....
....x....
..xxxxx..
.x.x.x.x.
.x..x..x.
.x..x..x.
..x...x..
...xxx...
''',
    'furniture': '''
.xx......
.x.x.....
.x.x.....
.x.xxxxx.
.x.....x.
.xxxxxxx.
.x.....x.
.x.....x.
''',
    'service': '''
....x....
...xxx...
..x...x..
.x.....x.
.x.....x.
.xxxxxxx.
xxxxxxxxx
.........
''',
}
def plan(name):
    def make():
        # a sheet of a drawing, its two ends still rolled
        img = draw({'b': P(BLUEPRINT, fade(0.5, 1.0, 0.75, 0.3), lo=3, hi=7, line=(0, 1, 2)), 'r': P(BLUEPRINT, rod(0), lo=5, hi=10, line=(1, 2, 3))}, SHEET_)
        for y, row in enumerate(SKETCHES[name].strip('\n').split('\n')):
            for x, ch in enumerate(row):
                if ch == 'x':
                    b = img.getpixel((3 + x, 4 + y))
                    img.putpixel((3 + x, 4 + y), blend(b, SKETCH, 0.9))
        return img
    return make
for _n in SKETCHES:
    MADE['hotel_plan_' + _n] = plan(_n)

@it
def digit():
    img = draw({'g': P(BRASS, fade(0.5, 1.0, 1.0, 0.1), lo=4, hi=9, line=(1, 2, 3), apart=True)}, '''
................
................
...###..#####...
..#gg#.#ggggg#..
.#ggg#.#ggggg#..
.#ggg#..###gg#..
..#gg#....#gg#..
..#gg#..###gg#..
..#gg#.#gggg#...
..#gg#..###gg#..
..#gg#....#gg#..
..#gg#..###gg#..
.#gggg##ggggg#..
.#gggg##gggg#...
..####..####....
................
''')
    dots(img, BRASS, [(3, 13, 2), (11, 4, 2) if False else (8, 3, 9), (3, 3, 10)])
    return img

def door_icon(wood):
    def make():
        r = WOOD[wood]
        img = draw({'w': P(r, fade(0.6, 1.0, 0.95, 0.2), lo=4, hi=7, line=(0, 1, 2)), 'b': P(BRASS, rod(0), lo=4, hi=8, line=(1, 2, 3))}, '''
...##########...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#wwwwwwww#...
...#bbbbbbbb#...
...##########...
''')
        def pane(x0, y0, x1, y1):
            for x in range(x0, x1 + 1):
                img.putpixel((x, y0), tone(r, 2)); img.putpixel((x, y1), tone(r, 7.5))
            for y in range(y0, y1 + 1):
                img.putpixel((x0, y), tone(r, 2.5)); img.putpixel((x1, y), tone(r, 7))
            for y in range(y0 + 1, y1):
                for x in range(x0 + 1, x1):
                    img.putpixel((x, y), tone(r, 6.5 - (y - y0) * 0.25))
        pane(5, 2, 10, 7); pane(5, 10, 10, 12)
        dots(img, BRASS, [(7, 4, 9), (8, 4, 8), (7, 5, 7), (8, 5, 6), (10, 8, 9), (11, 8, 6), (11, 9, 4)])          # the number, the handle
        return img
    return make
for _w in WOOD:
    MADE['hotel_door_' + _w] = door_icon(_w)

@it
def effect():
    """The sign of the tremble: a hand that shakes, 18 by 18."""
    img = draw({'h': P(tones('4a3c5c', '6e5c80', '9484a4', 'b8aac4', 'd8cedc', 'f0eaee', 'ffffff'), fade(0.6, 1.0, 1.0, 0.1), lo=3, hi=9, line=(0, 1, 2))}, '''
..................
.......#.#........
......#h#h#.......
......#h#h##......
....#.#h#h#h#.....
...#h##h#h#h#.....
...#h##h#h#h#.....
...#h##hhhhh#.....
...#hh#hhhhh#.....
....#hhhhhhh#.....
....#hhhhhhh#.....
.....#hhhhhh#.....
......#hhhhh#.....
......#hhhh#......
......#hhhh#......
......#hhhh#......
.......####.......
..................
''')
    s = tone(tones('4a3c5c', '6e5c80', '9484a4', 'b8aac4', 'd8cedc'), 7)
    for x, y in ((1, 3), (0, 4), (1, 5), (0, 6), (14, 3), (15, 4), (14, 5), (15, 6), (14, 11), (15, 12), (14, 13), (2, 11), (1, 12), (2, 13)):
        img.putpixel((x, y), s)
    return img

if __name__ == '__main__':
    for n, f in MADE.items():
        if sys.argv[1:] and n not in sys.argv[1:]:
            continue
        if n == 'hotel_effect':
            save(f(), 'mob_effect/hotel_tremble.png')
        else:
            save(f(), f'item/{n}.png')
