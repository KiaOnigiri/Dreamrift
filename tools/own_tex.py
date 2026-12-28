"""Pictures of a number of one's own: the window, the plaster behind the wallpaper, the key and its likeness, the plate and its digits, the sheet on the desk.
    python3 tools/own_tex.py"""
import math, os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hotel_kit import *
from hotel_kit import _hash
from px import save

MADE = {}
def pic(path):
    def f(make):
        MADE[path] = make
        return make
    return f

def few(n):
    """In no more colours than n, as the pictures of the game are: what lies nearest together becomes one."""
    def way(make):
        def made():
            img = make().convert('RGBA'); a = img.getchannel('A'); q = img.convert('RGB'); keep = [c for c, v in zip(q.getdata(), a.getdata()) if v]
            strip = Image.new('RGB', (len(keep), 1)); strip.putdata(keep); pal = strip.quantize(n, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
            two = q.quantize(palette=pal, dither=Image.Dither.NONE).convert('RGBA'); two.putalpha(a)
            two.putdata([c if c[3] else (0, 0, 0, 0) for c in two.getdata()]); return two
        made.__doc__ = make.__doc__
        return made
    return way


# ------------------------------------------------------------------------------------------------ blocks
@pic('block/own_window.png')
def window():
    """Clear glass in thin brass: one bar to a block, above and to the left, so that a wall of it is a net of single lines; and a breath of light aslant."""
    img = new()
    for j in range(16):
        for i in range(16):
            k = (i + j) % 32
            put(img, i, j, (222, 232, 250, 26 if k in (9, 10, 11, 14) else 9))
    for i in range(16):
        put(img, i, 0, tone(BRASS, 7.5 if 2 < i < 9 else 6.5)); put(img, 0, i, tone(BRASS, 7 if i < 8 else 6))
        if i:
            put(img, i, 1, (40, 22, 10, 70)); put(img, 1, i, (40, 22, 10, 70))
    for x, y, t in ((0, 0, 9), (1, 0, 8), (0, 1, 8)):
        put(img, x, y, tone(BRASS, t))
    return img

@pic('block/own_window_top.png')
def window_top():
    img = new()
    for j in range(16):
        for i in range(16):
            put(img, i, j, tone(BRASS, {7: 7, 8: 4.5}.get(i, 5.5) - (1 if j % 8 == 7 else 0)))
    return img

@pic('block/own_shell.png')
def shell():
    """Rough plaster with the laths showing through where it is thin: what is behind any wallpaper in the house."""
    img = new()
    R_ = tones('6e6252', '86796a', '9c8f7e', 'b0a390', 'c1b5a1', 'd0c5b2', 'ddd4c3', n=11)
    for j in range(16):
        for i in range(16):
            n = nz(i, j, 5, 4, 4, 16, 16) + 0.5 * nz(i, j, 9, 2, 2, 16, 16)
            t = 5.6 + (n - 0.75) * 2.2
            if j % 5 == 4:
                t -= 0.9 if _hash(i // 3, j, 3) > 0.25 else 0.0              # a lath's edge
            if j % 5 == 0 and _hash(i // 4, j, 8) > 0.5:
                t += 0.5
            put(img, i, j, tone(R_, round(t * 2) / 2))
    for pts in (((3, 2), (4, 3), (4, 4), (5, 5)), ((11, 9), (12, 10), (12, 11), (13, 12), (13, 13))):   # cracks
        for x, y in pts:
            put(img, x, y, tone(R_, 2.5)); put(img, x + 1, y, tone(R_, 7.5))
    return img


# ------------------------------------------------------------------------------------------------ things
NIGHT = tones('0c1030', '161c4a', '232c68', '34438a', '4c62ac', '7490cc', 'aac4e8', n=11)
SHEEN = tones('4a2604', '7e4a0c', 'b27a1c', 'dcaa34', 'f6d25a', 'fdeb92', 'fffce0', n=11)            # brighter than the brass of the house: it is polished by hand

def bow(img, x, y, r):
    """The disc of night enamel in the bow of a key, and in it a door ajar with the light on behind it."""
    for j, row in enumerate(('.aab.', 'aabbb', 'abbbc', 'bbbcc', '.bcc.')):
        for i, ch in enumerate(row):
            if ch != '.':
                put(img, x + i, y + j, tone(NIGHT, {'a': 2.0, 'b': 3.0, 'c': 4.2}[ch]))
    for i, j, t in ((2, 1, 9), (3, 1, 7.5), (2, 2, 9.5), (3, 2, 8), (2, 3, 8.5), (3, 3, 7), (2, 4, 7), (3, 4, 5.5)):
        put(img, x + i, y + j, tone(WARM, t))
    put(img, x + 1, y + 1, tone(NIGHT, 9))                                          # a star

@pic('item/own_key.png')
@few(12)
def own_key():
    """The key without a number: heavier than those of the house, and with a night of its own in the bow."""
    img = draw({'k': Part(SHEEN, rod(-45), lo=4, hi=10, line=(1, 2, 3)), 'o': Part(SHEEN, ball(), lo=4, hi=10, line=(1, 2, 3)), 'n': Part(NIGHT, level(0.4), lo=2, hi=4, line=(0, 1, 2))}, """
.........#####..
........#ooooo#.
.......#oo###oo#
.......#o#####o#
.......#o#####o#
.......#o#####o#
.......#oo###oo#
.......##ooooo#.
......#kk#####..
.....#kkk#......
....#kkk#.......
...#kkkk#.......
..#kkk#kk#......
.#kkkk##k#......
.#kk#kk##.......
..##.##.........
""")
    bow(img, 9, 2, NIGHT)
    return img

@pic('item/own_key_second.png')
@few(14)
def own_key_second():
    """Its likeness for a friend: of steel, slighter, and with a paper tag to write a name on."""
    img = draw({'k': Part(STEEL, rod(-45), lo=4, hi=9, line=(1, 2, 3)), 'o': Part(STEEL, ball(), lo=4, hi=10, line=(1, 2, 3)), 'p': Part(PAPER, fade(0.5, 1.0, 0.95, 0.4), lo=6, hi=10, line=(2, 3, 4))}, """
................
.........#####..
........#ooooo#.
.......#oo###oo#
.......#o#####o#
.......#o#####o#
.......#o#####o#
.......#oo###oo#
......#k#ooooo#.
.....#kk######..
....#kk#.#pppp#.
...#kkk#.#pppp#.
..#kk#k#.#pppp#.
.#kkk##..#pppp#.
..#k#k#..#pppp#.
...#.#....####..
""")
    bow(img, 9, 3, NIGHT)
    put(img, 9, 10, CLEAR); put(img, 14, 10, CLEAR)                                 # the tag's clipped corners
    put(img, 10, 10, tone(PAPER, 3)); put(img, 13, 10, tone(PAPER, 2.5))
    for x, y in ((10, 12), (11, 12), (12, 12), (10, 14), (11, 14)):
        put(img, x, y, tone(PAPER, 3.5))
    put(img, 12, 9, tone(DYE['red'], 7)); put(img, 12, 10, tone(DYE['red'], 5))        # the thread it hangs by
    return img

@pic('item/own_plate.png')
def own_plate():
    """The plate for a door of one's own: an oblong of brass with two screws, "No" cut into it."""
    img = draw({'g': Part(SHEEN, fade(0.6, 1.0, 1.0, 0.0), lo=5, hi=9, line=(1, 2, 3))}, """
................
................
................
.##############.
#gggggggggggggg#
#gggggggggggggg#
#gggggggggggggg#
#gggggggggggggg#
#gggggggggggggg#
#gggggggggggggg#
#gggggggggggggg#
#gggggggggggggg#
.##############.
................
................
................
""")
    for x in range(1, 15):
        put(img, x, 4, tone(SHEEN, 10 if x < 9 else 9)); put(img, x, 11, tone(SHEEN, 4))
    for y in range(5, 11):
        put(img, 1, y, tone(SHEEN, 9.5 if y < 8 else 8)); put(img, 14, y, tone(SHEEN, 4.5))
    for j, row in enumerate(('#..#.###', '##.#.#.#', '####.###', '#.##....', '#..#.###')):
        for i, ch in enumerate(row):
            if ch == '#':
                put(img, 4 + i, 5 + j, tone(SHEEN, 1.0))
                if j == 4:
                    put(img, 4 + i, 6 + j, tone(SHEEN, 9.5))                         # the light on the lower lip of what is cut
    for x in (2, 13):                                                             # its screws
        put(img, x, 7, tone(SHEEN, 3)); put(img, x, 8, tone(SHEEN, 2))
    return img

# ------------------------------------------------------------------------------------------------ on the door
@pic('entity/own_plate.png')
@few(10)
def plate():
    img = new(32, 32)
    for y0, fresh in ((0, False), (8, True)):
        r = SHEEN if not fresh else tones('2c1608', '4c2a12', '70451e', '94652e', 'b48644', 'd0a866', 'e8cc96', n=11)
        for j in range(6):
            for i in range(10):
                t = 6.4 - j * 0.35 - i * 0.05
                if j == 0:
                    t = 9.0 - i * 0.12
                elif j == 5:
                    t = 3.0
                elif i == 0:
                    t = 8.0 - j * 0.3
                elif i == 9:
                    t = 3.8
                put(img, i, y0 + j, tone(r, round(t * 2) / 2))
        for x, y in ((0, 0), (9, 0), (0, 5), (9, 5)):
            put(img, x, y0 + y, tone(r, {(0, 0): 7, (9, 0): 5, (0, 5): 4.5, (9, 5): 2}[(x, y)]))
        put(img, 1, y0 + 2, tone(r, 2.0)); put(img, 1, y0 + 3, tone(r, 9.0 if not fresh else 4))      # a screw on either side
        put(img, 8, y0 + 2, tone(r, 2.0) if not fresh else (24, 12, 6, 255)); put(img, 8, y0 + 3, tone(r, 8.5) if not fresh else (40, 22, 10, 255))
    return img

FIGURES = [
    ('.###.', '#...#', '#...#', '#...#', '#...#', '#...#', '#...#', '#...#', '.###.'),
    ('..#..', '.##..', '#.#..', '..#..', '..#..', '..#..', '..#..', '..#..', '#####'),
    ('.###.', '#...#', '....#', '....#', '...#.', '..#..', '.#...', '#....', '#####'),
    ('.###.', '#...#', '....#', '....#', '..##.', '....#', '....#', '#...#', '.###.'),
    ('...#.', '..##.', '..##.', '.#.#.', '.#.#.', '#..#.', '#####', '...#.', '...#.'),
    ('#####', '#....', '#....', '####.', '....#', '....#', '....#', '#...#', '.###.'),
    ('..##.', '.#...', '#....', '####.', '#...#', '#...#', '#...#', '#...#', '.###.'),
    ('#####', '....#', '....#', '...#.', '...#.', '..#..', '..#..', '.#...', '.#...'),
    ('.###.', '#...#', '#...#', '#...#', '.###.', '#...#', '#...#', '#...#', '.###.'),
    ('.###.', '#...#', '#...#', '#...#', '.####', '....#', '....#', '...#.', '.##..'),
]
@pic('entity/own_digits.png')
def figures():
    """Row 0: as they are cut into the brass, five by nine. Row 1: the same burning, with a breath of light round them (drawn as light, so black is nothing)."""
    img = new(128, 32)
    for d, art in enumerate(FIGURES):
        on = lambda x, y: 0 <= y < 9 and 0 <= x < 5 and art[y][x] == '#'
        for y in range(9):
            for x in range(5):
                if on(x, y):
                    put(img, d * 8 + 1 + x, 1 + y, tone(SHEEN, 0.0 if on(x, y - 1) or y == 0 else 0.5))
        for y in range(-1, 10):
            for x in range(-1, 6):
                if on(x, y):
                    hot = sum(on(x + a, y + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                    c = tone(WARM, 7.5 + 0.5 * min(3, hot))
                else:
                    near = sum((1.0 if a == 0 or b == 0 else 0.6) for a in (-1, 0, 1) for b in (-1, 0, 1) if on(x + a, y + b))
                    if not near:
                        continue
                    k = min(1.0, 0.10 + near * 0.085)
                    c = tuple(int(v * k) for v in (255, 158, 58)) + (255,)
                put(img, d * 8 + 1 + x, 13 + y, c)
    return img

# ------------------------------------------------------------------------------------------------ the sheet on the desk
from hotel_gui import planks, frame, brass_line, stud, round_off, rect, INK
BLUE = tones('122a52', '1c3d70', '28528e', '3768a8', '4c80be', '6c9ad0', '98bce2', n=11)
CROSS = ('#.....#', '##...##', '.##.##.', '..###..', '.##.##.', '##...##', '#.....#')
@pic('gui/own_sheet.png')
def own_sheet():
    img = new(512, 256)
    W, H, PLAN = 304, 190, 114
    MAH, WAL = WOOD['mahogany'], WOOD['walnut']
    planks(img, 0, 0, W, H, WAL, 3.6, 21)
    planks(img, 0, 0, W, 18, MAH, 4.4, 22)
    frame(img, 1, 1, W - 2, H - 2, WAL, 6.5, 1.5)
    frame(img, 0, 0, W, H, WAL, 2.0, 0.5)
    round_off(img, 0, 0, W, H)
    brass_line(img, 2, 18, W - 4)
    # ---- the architect's plan: the sheet lies on the wood, held by a pin in each corner, and one corner of it has rolled up a little
    x0, y0 = 8, 24
    for j in range(PLAN):
        for i in range(PLAN):
            n = nz(i, j, 4, 19, 19, PLAN, PLAN)
            t = 3.4 + (n - 0.5) * 1.3 - 0.008 * j
            if (i - 7) % 10 == 0 or (j - 6) % 10 == 0:
                t += 0.75                                                         # its squares
            if (i - 7) % 50 == 0 or (j - 6) % 50 == 0:
                t += 0.6
            if i in (57, 58) and j % 24 in (2, 3) or j in (57, 58) and i % 24 in (2, 3):
                t -= 0.0
            e = min(i, j, PLAN - 1 - i, PLAN - 1 - j)
            if e == 0:
                t = 6.8 if i == 0 or j == 0 else 2.0
            elif e == 1:
                t += 0.6
            put(img, x0 + i, y0 + j, tone(BLUE, round(t * 2) / 2))
    for i in range(PLAN + 1):                                                     # its shadow on the wood
        put(img, x0 + i + 1, y0 + PLAN, tone(WAL, 1.0))
        if i < PLAN:
            put(img, x0 + PLAN, y0 + i + 1, tone(WAL, 1.0))
    for a, b in ((3, 3), (PLAN - 5, 3), (3, PLAN - 5), (PLAN - 5, PLAN - 5)):
        stud(img, x0 + a, y0 + b)
    # ---- the leaf of paper with the doors and the keys
    x1, y1, w1, h1 = 130, 22, 166, 113
    for j in range(h1):
        for i in range(w1):
            n = nz(i, j, 6, 23, 17, w1, h1) * 0.9 - 0.45
            t = 8.2 + n - j * 0.006
            e = min(i, j, w1 - 1 - i, h1 - 1 - j)
            if e == 0:
                t -= 2.6 if (i == w1 - 1 or j == h1 - 1) else 0.6
            elif e == 1:
                t -= 0.5
            put(img, x1 + i, y1 + j, tone(PAPER, round(t * 2) / 2))
    for i in range(w1 + 1):
        put(img, x1 + i + 1, y1 + h1, tone(WAL, 1.0))
    for j in range(h1):
        put(img, x1 + w1, y1 + 1 + j, tone(WAL, 1.0))
    for a, b in ((0, 0), (w1 - 1, 0), (0, h1 - 1), (w1 - 1, h1 - 1)):
        put(img, x1 + a, y1 + b, tone(WAL, 2.5))
    for y in (34, 84):                                                            # a red rule under either heading, a doubled one as in ledgers
        for i in range(6, w1 - 6):
            put(img, x1 + i, y, tone(DYE['red'], 7.0 if (i + y) % 31 else 8.0))
        for i in range(6, w1 - 6):
            put(img, x1 + i, y + 2, blend(tone(PAPER, 8), tone(DYE['red'], 8), 0.35))
    # ---- the little crosses: at rest, under the hand, asked
    for k, (face, ink) in enumerate(((None, blend(tone(PAPER, 6), tone(DYE['brown'], 4), 0.6)), (tone(PAPER, 6.5), tone(DYE['red'], 4.5)), (tone(DYE['red'], 5), tone(PAPER, 10)))):
        ox = 312 + 12 * k
        if face:
            for j in range(11):
                for i in range(11):
                    if (i in (0, 10)) and (j in (0, 10)):
                        continue
                    rim = i in (0, 10) or j in (0, 10)
                    put(img, ox + i, j, tone(DYE['red'], 3 if k == 2 else 6) if rim else face)
        for j, row in enumerate(CROSS):
            for i, ch in enumerate(row):
                if ch == '#':
                    put(img, ox + 2 + i, 2 + j, ink)
    # ---- the little board by the inner door, wide enough for where a door stands: its head (21), one row (23), its foot (7)
    bx, by, bw = 312, 16, 196
    planks(img, bx, by, bw, 51, MAH, 4.2, 31, 23)
    for j in range(51):
        for i, t in ((0, 1.0), (1, 7.0), (2, 5.5), (bw - 3, 2.5), (bw - 2, 1.5), (bw - 1, 0.5)):
            put(img, bx + i, by + j, tone(MAH, t))
    for i in range(bw):
        put(img, bx + i, by, tone(MAH, 1.0)); put(img, bx + i, by + 50, tone(MAH, 0.5))
        if 0 < i < bw - 1:
            put(img, bx + i, by + 1, tone(MAH, 8.0)); put(img, bx + i, by + 49, tone(MAH, 1.5))
    brass_line(img, bx + 2, by + 17, bw - 4)
    for x, y in ((bx + 4, by + 4), (bx + bw - 6, by + 4)):
        stud(img, x, y)
    round_off(img, bx, by, bw, 51)
    # ---- the slip on which the Porter answers
    for j in range(19):
        for i in range(168):
            t = 8.4 + (nz(i, j, 8, 21, 7, 168, 19) - 0.5) * 0.9 - j * 0.03
            if j == 0:
                t = 9.6
            if j == 18 or i == 167:
                t = 4.5
            if i == 0:
                t = 9.2
            put(img, i, 200 + j, tone(PAPER, round(t * 2) / 2))
    for i in range(2, 166, 3):                                                    # torn off a block of them along the holes
        put(img, i, 200, CLEAR)
    round_off(img, 0, 200, 168, 19)
    return img

if __name__ == '__main__':
    for path, make in MADE.items():
        save(make(), path)
    print(len(MADE), 'pictures of a number of one\'s own')
