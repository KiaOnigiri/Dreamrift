"""Pictures of what there is beyond the hundredth number: the parcel, the sign over the way out, the case, the window with a view, the chain, the tag, and the door that turns in the river of dreams.
    python3 tools/own_tex2.py"""
import math, os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hotel_kit import *
from hotel_kit import _hash
from own_tex import SHEEN, NIGHT, bow
from px import save

MADE = {}
def pic(path):
    def f(make):
        MADE[path] = make
        return make
    return f

EXIT = tones('041c12', '0a3a24', '12603a', '1f8a54', '3cb878', '82e0ac', 'd4fce4', n=11)
WRAP = tones('8a7a66', 'a89a84', 'c8bca6', 'e2d8c4', 'f2ebdc', 'fcf9f2', n=11)

# ------------------------------------------------------------------------------------------------ the parcel: cream paper with the bell of the house on it, and a ribbon of wine red
def ribbon(img, x0, y0, w, h, across):
    for j in range(h):
        for i in range(w):
            k = j if across else i
            n = h if across else w
            put(img, x0 + i, y0 + j, tone(DYE['red'], (6.5, 5.5, 4.0, 3.0)[min(3, k * 4 // n)]))

def paper(img, w, h, base, seed):
    for j in range(h):
        for i in range(w):
            t = base + (nz(i, j, seed, 5, 5, 16, 16) - 0.5) * 1.0 - j * 0.05
            if (i + j * 2) % 7 == 3 and (i * 3 + j) % 5 == 1:
                t -= 1.4                                                        # little bells, or dots that might be
            put(img, i, j, tone(WRAP, round(t * 2) / 2))

@pic('block/wing_gift_side.png')
def gift_side():
    img = new(); paper(img, 16, 16, 7.6, 3)
    for i in range(16):
        put(img, i, 0, tone(WRAP, 9)); put(img, i, 2, tone(WRAP, 4.5)); put(img, i, 9, tone(WRAP, 4.5))
    ribbon(img, 6, 0, 4, 16, False)
    return img

@pic('block/wing_gift_top.png')
def gift_top():
    img = new(); paper(img, 16, 16, 8.4, 5)
    ribbon(img, 6, 0, 4, 16, False); ribbon(img, 0, 6, 16, 4, True)
    for j in range(16):
        for i in range(16):
            if (i in (0, 15) or j in (0, 15)):
                put(img, i, j, tone(WRAP, 9.5 if i == 0 or j == 0 else 5))
    return img

@pic('block/wing_gift_bow.png')
def gift_bow():
    """The loops of the bow, seen from the side: they stand crosswise on the lid."""
    img = new()
    rows(img, 0, 8, '''
..aaa......aaa..
.abbba....abbba.
.ab.bba..abb.ba.
.abb.bbaabb.bba.
..abbbbccbbbba..
...aaabccbaaa...
.....abccba.....
....abb..bba....
''', {'a': (DYE['red'], 3.0), 'b': (DYE['red'], 6.5), 'c': (DYE['red'], 8.0)})
    return img

@pic('block/wing_gift_in.png')
def gift_in():
    """Opened: tissue paper, and nothing under it any more."""
    img = new()
    for j in range(16):
        for i in range(16):
            n = nz(i, j, 11, 4, 4, 16, 16)
            t = 6.0 + (n - 0.5) * 5.0
            if min(i, j, 15 - i, 15 - j) == 0:
                t = 3.0
            put(img, i, j, tone(DYE['pink'], round(t)))
    return img

# ------------------------------------------------------------------------------------------------ the way out
RUNNER = '''
..............................
.....##.............########..
.....##.............#......#..
...####..#..........#......#..
..#.###.#....#......#......#..
.#..####.....##.....#......#..
...###.....#####....#....#.#..
..##.##......##.....#......#..
.##...##.....#......#......#..
.#.....#............########..
'''
@pic('block/wing_exit.png')
def exit_():
    """32 wide by 16 high: the face of the sign is 16 of a block wide and 8 high, at twice the fineness of a block, or nobody would know him for a man."""
    img = new(32, 32)
    for j in range(16):
        for i in range(32):
            e = min(i, j, 31 - i, 15 - j)
            t = 3.4 + 0.6 * math.sin(i * 0.2) if e > 1 else 1.0 if e == 0 else 2.0
            put(img, i, j, tone(EXIT, round(t * 2) / 2))
    art = RUNNER.strip('\n').split('\n')
    for j, row in enumerate(art):
        for i, ch in enumerate(row):
            if ch == '#':
                put(img, 1 + i, 3 + j, tone(EXIT, 10))
    for j, row in enumerate(art):                                                 # what glows has a rim of light
        for i, ch in enumerate(row):
            if ch != '#':
                near = sum(1 for a in (-1, 0, 1) for b in (-1, 0, 1) if 0 <= j + b < len(art) and 0 <= i + a < len(row) and art[j + b][i + a] == '#')
                if near:
                    put(img, 1 + i, 3 + j, tone(EXIT, 4.5 + min(2, near * 0.4)))
    for j in range(16, 32):                                                        # its case, of brass
        for i in range(32):
            put(img, i, j, tone(BRASS, 5.5 - (j - 16) * 0.12 + (1.5 if j == 16 else 0)))
    return img

@pic('item/wing_exit.png')
def exit_item():
    img = new()
    for j in range(8):
        for i in range(16):
            e = min(i, j, 15 - i, 7 - j)
            put(img, i, 4 + j, tone(EXIT, 1.0 if e == 0 else 3.5))
    rows(img, 1, 5, '''
..o.....ooooo.
.oo..o..o...o.
o.oo.oo.o...o.
.oo..o..o..oo.
o..o....o...o.
o..o....ooooo.
''', {'o': (EXIT, 10)})
    for i in range(16):
        put(img, i, 3, tone(BRASS, 7)); put(img, i, 12, tone(BRASS, 3))
    for x in (4, 11):
        put(img, x, 2, tone(BRASS, 5)); put(img, x, 1, tone(BRASS, 4))
    return img

# ------------------------------------------------------------------------------------------------ things
@pic('item/wing_case.png')
def case():
    """A cloakroom in a suitcase: the leather of the house, its number on a brass plate, and a claim ticket on the handle."""
    img = draw({'l': Part(LEATHER, fade(0.6, 1.0, 1.0, 0.15), lo=4, hi=8, line=(1, 2, 3)), 'g': Part(BRASS, level(0.8), lo=5, hi=9, line=(1, 2, 3)), 'h': Part(LEATHER, level(0.4), lo=2, hi=5, line=(0, 1, 2)), 't': Part(PAPER, level(0.8), lo=7, hi=10, line=(3, 4, 5))}, """
................
.....######.....
....#hhhhhh#....
....#h####h#....
.##############.
#gglllllllllltt#
#glllllllllllttt
#lllllllllllltt#
################
#llllggggggllll#
#lllgggggggglll#
#lllgggggggglll#
#gllgggggggglgg#
#ggllggggggllgg#
.##############.
................
""")
    for x, y in ((6, 10), (6, 11), (6, 12), (8, 10), (9, 10), (9, 11), (8, 12), (9, 12)):                    # 13, or so
        put(img, x, y, tone(BRASS, 1.5))
    put(img, 3, 8, tone(BRASS, 8)); put(img, 12, 8, tone(BRASS, 8)); put(img, 3, 9, tone(BRASS, 4)); put(img, 12, 9, tone(BRASS, 4))
    put(img, 13, 6, tone(DYE['red'], 5)); put(img, 14, 6, tone(DYE['red'], 5))
    return img

SKY = tones('10143a', '232a66', '3e4a94', '6a72ba', '9aa0d8', 'd0c8e8', 'f8e8dc', n=11)
@pic('item/wing_view.png')
def view():
    """The frame, and in it a hill and a moon that are somewhere else."""
    img = new()
    for j in range(16):
        for i in range(16):
            e = min(i, j, 15 - i, 15 - j)
            if e < 2:
                t = (7.5 if i == 0 or j == 0 else 3.0 if i == 15 or j == 15 else 5.5 if i == 1 or j == 1 else 4.5)
                put(img, i, j, tone(BRASS, t))
            else:
                put(img, i, j, tone(SKY, 2.5 + (j - 2) * 0.55))
    for i in range(2, 14):
        top = round(10.5 - 2.2 * math.sin((i - 1) * 0.42))
        for j in range(top, 14):
            put(img, i, j, tone(LEAF, 5.5 if j == top else 4.0 if j < top + 2 else 3.0))
    for x, y in ((10, 4), (11, 4), (10, 5), (11, 5)):
        put(img, x, y, tone(PAPER, 9.5))
    put(img, 4, 4, tone(SKY, 9)); put(img, 7, 3, tone(SKY, 8)); put(img, 6, 6, tone(SKY, 7))
    for i in range(3, 7):                                                         # a gleam over the pane
        put(img, i, 9 - i, blend(img.getpixel((i, 9 - i)), (255, 255, 255, 255), 0.22))
    return img

@pic('item/wing_chain.png')
def chain():
    img = new()
    link = lambda x, y, up: rows(img, x, y, ('''
.aa.
a..b
a..b
.bb.
''' if up else '''
.aaa.
a...b
.bbb.
'''), {'a': (BRASS, 7.5), 'b': (BRASS, 3.5)})
    rows(img, 0, 2, '''
dddddd
dccccd
dchhcd
dccccd
dddddd
''', {'d': (BRASS, 2), 'c': (BRASS, 7), 'h': (BRASS, 1)})
    rows(img, 11, 9, '''
ddddd
dcccd
dchcd
dcccd
ddddd
''', {'d': (BRASS, 2), 'c': (BRASS, 7), 'h': (BRASS, 1)})
    for x, y, up in ((2, 6, True), (3, 9, False), (6, 10, True), (7, 12, False), (9, 9, True)):
        link(x, y, up)
    return img

@pic('item/wing_tag.png')
def tag():
    """A round tag for a collar, with the number struck on it that was not to be had anywhere."""
    img = draw({'g': Part(SHEEN, ball(), lo=5, hi=10, line=(1, 2, 3)), 'r': Part(BRASS, level(0.7), lo=4, hi=8, line=(1, 2, 3))}, """
......####......
.....#rrrr#.....
.....#r##r#.....
.....#rrrr#.....
....########....
...#gggggggg#...
..#gggggggggg#..
..#gggggggggg#..
.#gggggggggggg#.
.#gggggggggggg#.
.#gggggggggggg#.
..#gggggggggg#..
..#gggggggggg#..
...#gggggggg#...
....########....
................
""")
    cut = ('.#..###.', '##....#.', '.#..##..', '.#....#.', '###.###.')
    for j, row in enumerate(cut):
        for i, ch in enumerate(row):
            if ch == '#':
                put(img, 4 + i, 7 + j, tone(SHEEN, 0.5))
                if j == 4 or cut[j + 1][i] != '#':
                    put(img, 4 + i, 8 + j, tone(SHEEN, 9.5))
    return img

# ------------------------------------------------------------------------------------------------ entities
@pic('entity/wing_view.png')
def view_frame():
    img = new(64, 64)
    for j in range(32):
        for i in range(32):
            e = min(i, j, 31 - i, 31 - j)
            if e < 2:
                t = (7.6 if (j == 0 or i == 0) else 3.2) if e == 0 else (5.2 if (i == 1 or j == 1) and i < 31 and j < 31 else 6.2)
                if (i + j) % 11 == 0:
                    t += 0.8
                put(img, i, j, tone(BRASS, t))
    for x, y in ((0, 0), (30, 0), (0, 30), (30, 30)):                              # a rose in each corner
        put(img, x, y, tone(BRASS, 8.5)); put(img, x + 1, y, tone(BRASS, 6)); put(img, x, y + 1, tone(BRASS, 6)); put(img, x + 1, y + 1, tone(BRASS, 3))
    for i in range(32):
        put(img, i, 32, tone(BRASS, 6.5)); put(img, i, 33, tone(BRASS, 4))
    for j in range(28):                                                           # the pane while there is nothing to be seen in it: haze, and a light somewhere behind
        for i in range(28):
            d = math.hypot(i - 17, j - 10)
            t = 3.4 + max(0.0, 3.6 - d * 0.28) + (nz(i, j, 7, 9, 9, 28, 28) - 0.5) * 1.6
            put(img, 34 + i, 2 + j, tone(SKY, round(t * 2) / 2))
    for k in range(10):
        for d in (0, 1, 4):
            put(img, 34 + 4 + k + d, 2 + 20 - k, blend(img.getpixel((34 + 4 + k + d, 2 + 20 - k)), (255, 255, 255, 255), 0.16))
    return img

@pic('entity/wing_chain.png')
def chain_skin():
    img = new(16, 16)
    for j in range(8):
        for i in range(16):
            put(img, i, j, tone(BRASS, 6.5 - j * 0.35 + (0.8 if (i + j) % 5 == 0 else 0)))
    for i in range(2, 6):                                                          # the slit the chain runs in
        put(img, i, 2, tone(BRASS, 1))
    for i in range(6, 16):
        for j in range(3, 6):
            put(img, i, j, tone(BRASS, 7.5 if j == 3 else 5))
    return img

def panelled(img, x0, y0, w, h, r, base, seed):
    for j in range(h):
        for i in range(w):
            n = _hash(i // 9 + j * 3, seed, 5)
            put(img, x0 + i, y0 + j, tone(r, round((base + (n - 0.5) * 1.1 - 0.02 * j) * 2) / 2))

GLEAM = {(9 - k, 4 + k) for k in range(6)} | {(10 - k, 6 + k) for k in range(3)} | {(13 - k, 19 + k) for k in range(4)}

@pic('entity/wing_door.png')
def door():
    MAH = WOOD['mahogany']
    img = new(128, 128)
    # the floor: a ring of brass round a mat (a box 42 by 2 by 17: its top lies at 17, its sides under it)
    for j in range(17):
        for i in range(42):
            e = min(i, 41 - i)
            put(img, 17 + i, j, tone(BRASS, 7 - (j == 16) * 2) if e < 3 else tone(VELVET, 4.5 + ((i // 2 + j) % 2) * 0.8))
            put(img, 59 + i, j, tone(WOOD['walnut'], 2))
    for i in range(118):
        put(img, i, 17, tone(BRASS, 8)); put(img, i, 18, tone(BRASS, 3.5))
    # the roof: dark wood, a brass line under its edge (44 by 5 by 18 at 0,19)
    for j in range(18):
        for i in range(44):
            e = min(i, 43 - i)
            put(img, 18 + i, 19 + j, tone(MAH, 6 if e < 2 else 4.5 + (_hash(i, j // 3, 9) - 0.5)))
            put(img, 62 + i, 19 + j, tone(MAH, 2.5) if min(i, 43 - i, 8) < 8 or True else CLEAR)
    for j in range(5):
        for i in range(124):
            put(img, i, 37 + j, tone(BRASS, 8.5) if j == 3 else tone(BRASS, 4) if j == 4 else tone(MAH, 7 - j * 1.4 + (0.6 if i % 6 == 0 else 0)))
    # the dome on it (28 by 3 by 12 at 0,42)
    for j in range(12):
        for i in range(28):
            put(img, 12 + i, 42 + j, tone(BRASS, 6.5 + 1.5 * math.cos((i - 9) * 0.22) - j * 0.08)); put(img, 40 + i, 42 + j, tone(BRASS, 3))
    for j in range(3):
        for i in range(80):
            put(img, i, 54 + j, tone(BRASS, 7.5 - j * 2))
    # the lamp on top (5 by 5 by 5 at 80,42)
    for j in range(10):
        for i in range(20):
            put(img, 80 + i, 42 + j, tone(WARM, 7.5 - abs(i % 5 - 2) * 0.7 - (j - 5) * 0.25 if j >= 5 else 8))
    # the sign over either way in (12 by 5 by 1 at 80,52): a night with a moon, and the hours round it
    for j in range(6):
        for i in range(26):
            put(img, 80 + i, 52 + j, tone(BRASS, 6 - j * 0.5))
    for f in (81, 94):
        for j in range(5):
            for i in range(12):
                e = min(i, j, 11 - i, 4 - j)
                put(img, f + i, 53 + j, tone(BRASS, 8 if j == 0 or i == 0 else 4) if e == 0 else tone(NIGHT, 2.5))
        put(img, f + 5, 54, tone(PAPER, 10)); put(img, f + 6, 54, tone(PAPER, 9)); put(img, f + 5, 55, tone(PAPER, 9)); put(img, f + 5, 56, tone(PAPER, 9)); put(img, f + 6, 56, tone(PAPER, 8)); put(img, f + 2, 55, tone(NIGHT, 9)); put(img, f + 9, 55, tone(NIGHT, 9))
    # the walls of the drum (17 by 44 by 1 at 0,58) and the wings (18 by 43 by 1 at 36,58): a panel of wood below, glass above, a rail of brass between
    def leaf(x0, w, h, wood):
        for j in range(h + 1):
            for i in range(2 * (w + 1)):
                put(img, x0 + i, 58 + j, tone(wood, 3.5))
        for f in (x0 + 1, x0 + 2 + w):
            for j in range(h):
                for i in range(w):
                    y = 59 + j; e = min(i, w - 1 - i)
                    if e < 2 or j < 2 or j >= h - 2:
                        c = tone(wood, 6.5 if i == 0 or j == 0 else 3.0 if i == w - 1 or j == h - 1 else 5.0)
                    elif j == 26 or j == 27:
                        c = tone(BRASS, 8 if j == 26 else 4.5)
                    elif j > 27:
                        ee = min(i - 2, w - 3 - i, j - 28, h - 3 - j)
                        c = tone(wood, 6.0 if ee == 1 and (i < w / 2 or j < 32) else 2.5 if ee == 1 else 4.2 + (_hash(i // 5, j, 4) - 0.5) * 0.8)
                    else:
                        # (glass is what little shines on it: two strokes above, one below; on the one face only, for one sees either through the other)
                        c = CLEAR if f != x0 + 1 else (226, 234, 250, 255) if (i, j) in GLEAM else CLEAR
                    put(img, f + i, y, c)
    leaf(0, 17, 44, MAH); leaf(36, 18, 43, MAH)
    for j in range(46):                                                           # the pole, and the posts
        for i in range(8):
            put(img, 76 + i, 58 + j, tone(BRASS, (4.5, 8.5, 6.0, 3.0)[i % 4])); put(img, 84 + i, 58 + j, tone(MAH, (3.5, 7.0, 5.0, 2.5)[i % 4]))
    return img

@pic('entity/wing_door_light.png')
def door_light():
    """What burns of itself: the lamp, the moon on the sign, and the warmth under the roof. Drawn as light, so black is nothing."""
    img = new(128, 128); d = door()
    for j in range(10):
        for i in range(20):
            c = d.getpixel((80 + i, 42 + j))
            put(img, 80 + i, 42 + j, tuple(int(v * 0.8) for v in c[:3]) + (255,))
    for f in (81, 94):
        for j in range(1, 4):
            for i in range(1, 11):
                c = d.getpixel((f + i, 53 + j))
                if c[0] > 150:
                    put(img, f + i, 53 + j, tuple(int(v * 0.8) for v in c[:3]) + (255,))
    for x0, w in ((0, 17), (36, 18)):                                             # and in the glass the hall behind it: warm above, where the lamps hang
        for f in (x0 + 1, x0 + 2 + w):
            for j in range(2, 26):
                for i in range(2, w - 2):
                    k = 0.30 + 0.70 * (1.0 - j / 26.0) ** 1.6
                    put(img, f + i, 59 + j, (int(58 * k), int(37 * k), int(15 * k), 255))
    for j in range(18):                                                           # the under side of the roof
        for i in range(44):
            k = max(0.0, 1.0 - math.hypot((i - 21.5) / 20.0, (j - 8.5) / 9.0))
            if k > 0.05:
                put(img, 62 + i, 19 + j, (int(210 * k), int(140 * k), int(64 * k), 255))
    return img

def cat(asleep):
    def make():
        img = Image.open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'entity', 'hotel_cat' + ('_asleep' if asleep else '') + '.png')).convert('RGBA')
        for x, y, t in ((37, 11, 10), (38, 11, 9.5), (36, 12, 9.5), (39, 12, 8), (37, 13, 7.5), (38, 13, 7), (37, 12, 1.5), (38, 12, 2.5)):     # the tag shines, and something stands on it
            if img.getpixel((x, y))[3]:
                img.putpixel((x, y), tone(SHEEN, t))
        return img
    return make
MADE['entity/wing_cat.png'] = cat(False)
MADE['entity/wing_cat_asleep.png'] = cat(True)

@pic('gui/wing_marks.png')
def marks():
    """What stands beside a name in the guest book, in the ink of the desk: the clock that has been stopped, and the paw of a cat that has walked over the wet page."""
    img = new(32, 16)
    ink, pale, red = (74, 44, 28, 255), (154, 126, 98, 255), (142, 34, 48, 255)
    rows(img, 0, 0, '''
..aaaaa..
.a.....a.
a...r...a
a...r...a
a...rr..a
a.......a
a.......a
.a.....a.
..aaaaa..''', {'a': ink, 'r': red})
    rows(img, 9, 0, '''
..aa.aa..
..aa.aa..
aa.....aa
aa.aaa.aa
..aaaaa..
.aaaaaaa.
.aaaaaaa.
..aa.aa..''', {'a': pale})
    return img

if __name__ == '__main__':
    for path, make in MADE.items():
        save(make(), path)
    print(len(MADE), 'pictures of what there is beyond the hundredth number')
