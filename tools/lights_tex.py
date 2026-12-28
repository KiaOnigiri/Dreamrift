#!/usr/bin/env python3
"""What is nothing but light, or little else: the rift in its six looks, the glow that lies round it, the threads one is sealed with; the firefly with its lamp, and the spark
a companion is by day. All of it in whole pixels, a sixteenth of a block each, in three tones and no gradient, as the game's own portals and beams are: python3 tools/lights_tex.py"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from tone import M

CLEAR = (0, 0, 0, 0)

# ------------------------------------------------------------------ the rift: a crack 42 pixels high, on a picture of 28 by 48
W, H, TOP, LONG = 28, 48, 3, 42
# where its middle line runs: (row, how far across)
RUNS = ((0, 16), (5, 13), (9, 15), (14, 12), (19, 15), (25, 11), (30, 14), (35, 12), (41, 13))
# rim, body, heart
LOOKS = {'rift': ('d07a1e', 'fbd35a', 'fffbe2'), 'rift_back': ('4668cf', '96b6f4', 'f2f7ff'), 'rift_deeper': ('1d8a74', '6bdcb6', 'eafff4'),
         'rift_ragged': ('8c1a2c', 'e0503e', 'ffc79a'), 'rift_sealed': ('5a5478', '9a94b8', 'd9d5e8'), 'rift_bitten': ('2c1c58', '5c3fa5', '9470db')}


def crack():
    """The cells the crack takes."""
    cells = set()
    for y in range(LONG):
        k = next(i for i in range(len(RUNS) - 1) if RUNS[i + 1][0] >= y)
        (y0, x0), (y1, x1) = RUNS[k], RUNS[k + 1]
        middle, t = x0 + (x1 - x0) * (y - y0) / (y1 - y0), abs(y - (LONG - 1) / 2) / (LONG / 2)
        half = 4.0 * (1.0 - t ** 1.9)
        cells |= {(x, y + TOP) for x in range(round(middle - half), round(middle + half) + 1)}
    return cells


def bitten(cells):
    """What the Eater of Dreams leaves of it: a mouthful is gone from one side, and a smaller one from the other."""
    jaws = ((21, 21, 8), (6, 34, 5))
    return {(x, y) for x, y in cells if all(max(abs(x - a), abs(y - b)) + min(abs(x - a), abs(y - b)) // 2 >= r + y % 2 for a, b, r in jaws)}


def deep(cells):
    """How many pixels it is from each cell to the nearest place outside."""
    out, k = {}, 1
    left = set(cells)
    while left:
        rim = {(x, y) for x, y in left if any((x + i, y + j) not in left for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))}
        out.update(dict.fromkeys(rim, k)); left -= rim; k += 1
    return out


def rift(name):
    cells = bitten(crack()) if name == 'rift_bitten' else crack()
    img = Image.new('RGBA', (W, H), CLEAR)
    for at, k in deep(cells).items():
        img.putpixel(at, rgb(LOOKS[name][min(k, 3) - 1]))
    return img


def glow():
    """The air about it, two pixels wide and of one tone; white, for it takes the colour of the rift."""
    cells = crack()
    img = Image.new('RGBA', (W, H), CLEAR)
    for y in range(H):
        for x in range(W):
            if any((x + i, y + j) in cells for i in range(-2, 3) for j in range(-2, 3) if abs(i) + abs(j) < 4):
                img.putpixel((x, y), (255, 255, 255, 255))
    return img


def threads():
    """Stitches: a cross over the crack every eight rows, pale, and gold where the thread is knotted."""
    img = Image.new('RGBA', (W, H), CLEAR)
    pale, shade, gold = M['lilac'][7], M['lilac'][4], M['gold'][4]
    for y0 in range(TOP + 3, TOP + LONG - 5, 8):
        for k in range(-6, 7):
            for way in (1, -1):
                x, y = 13 + k, y0 + 2 + way * round(k * 0.4)
                img.putpixel((x, y), shade if way < 0 and abs(k) > 1 else pale)
        for x in (7, 19):
            for y in (y0 + 2 - round(6 * 0.4), y0 + 2 + round(6 * 0.4)):
                img.putpixel((x, y), gold)
    return img


# ------------------------------------------------------------------ the firefly (client/model/FireflyModel.java): a body and a lamp of 3 by 3 by 3, a glow about the lamp
def rows(img, ox, oy, text, pal):
    for y, row in enumerate(text.split()):
        for x, ch in enumerate(row):
            if ch != '.':
                img.putpixel((ox + x, oy + y), pal[ch])


def firefly():
    img = Image.new('RGBA', (32, 16), CLEAR)
    gold, pale, dusk = M['gold'], M['pale'], M['dusk']
    d = {**{str(i): dusk[i] for i in range(9)}, 'k': rgb('0a0712')}
    g = {str(i): gold[i] for i in range(8)}
    # (as the game folds a box out: above, the top and the underside; below, the right side, the front, the left side, the back)
    rows(img, 0, 0, """
...666333...
...566322...
...566322...
665666566555
554k5k455444
443444344333""", d)
    rows(img, 12, 0, """
...356544...
...356544...
...356544...
653333356666
653333356776
542222245555""", g)
    rows(img, 20, 10, """
...443222...
...433221...
...433221...
432222234333
322222223322
211111112211""", d)
    for y in range(6, 16):                                                       # the glow is of one tone all over; how clear it is, the renderer says
        for x in range(20):
            if y >= 11 or 5 <= x < 15:
                img.putpixel((x, y), gold[6])
    rows(img, 23, 6, """
.ppPPpp.
ppPPPPpp
pPP..PPp""", {'p': pale[5], 'P': pale[7]})
    rows(img, 24, 0, """
..32..
..32..
323222""", d)
    return img


def spark():
    """A companion that has gone into a light, eight pixels across with its glow; white, for each has a colour of its own."""
    img = Image.new('RGBA', (8, 8), CLEAR)
    rows(img, 1, 1, """
..aa..
.aooa.
aoWWoa
aoWWoa
.aooa.
..aa..""", {'a': (255, 255, 255, 80), 'o': rgb('d8cfc0'), 'W': rgb('ffffff')})
    return img


if __name__ == '__main__':
    for n in LOOKS:
        save(rift(n), f'entity/{n}.png')
    save(glow(), 'entity/rift_glow.png'); save(threads(), 'entity/rift_threads.png'); save(firefly(), 'entity/dream_firefly.png'); save(spark(), 'entity/companion_spark.png')
    print('lights painted')
