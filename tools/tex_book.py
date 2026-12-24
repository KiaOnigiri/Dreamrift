#!/usr/bin/env python3
"""The dream book, open: its two pages inside the cover, and the small things drawn on it: arrows, the way back, a lock, the mark
of a new chapter, a ribbon, a slot, the arrow of a recipe, the tab of a ribbon that sticks out."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, noise_grid, rgb
from tone import tones, blend, M
from skin import _hash

T = (0, 0, 0, 0)
FAINT = rgb('9a8aa8')

LEAF = tones('a08a5c', 'c2ae80', 'dccba2', 'eee0bf', 'f8efd8', 'fdf8ea', n=25)
COVER = tones('191034', '2c1f5c', '46338a', '6249ae', '8167ca', 'a890e2', n=9)

def book():
    img = Image.new('RGBA', (512, 256), T)
    px = img.load()
    W, H = 310, 200
    n, m = noise_grid(512, 256, 3, scale=8), noise_grid(512, 256, 5, scale=3)
    for y in range(H):
        for x in range(W):
            e = min(x, y, W - 1 - x, H - 1 - y)
            if (x < 2 or x >= W - 2) and (y < 2 or y >= H - 2):
                continue                                           # the corners of the cover are a little round
            if e < 7:
                # a board bound in cloth: lit along the top and the left, dark along the foot and the right
                lit = e == y or e == x
                v = (0, 3, 5, 6, 5, 3, 0)[e] if lit else (0, 1, 3, 4, 4, 2, 0)[e]
                v += 1 if _hash(x // 2, y // 2, 11) > 0.86 else -1 if _hash(x // 2, y // 2, 11) < 0.12 else 0
                c = COVER[max(0, min(8, v))]
            else:
                side = abs(x - (W - 1) / 2)
                page = (side - 78) / 78.0                           # -1 in the gutter, 1 at the outer edge: a leaf bellies up between them
                v = 0.865 - page * page * 0.055 + (n[y][x] - 0.5) * 0.10 + (m[y][x] - 0.5) * 0.035
                v += -0.007 if x > W / 2 else 0.007                 # the left leaf turns to the light
                v -= (y - H / 2) / H * 0.05
                if side < 13:
                    v -= ((13 - side) / 13) ** 1.7 * 0.46          # the gutter
                if e < 12:
                    v -= ((12 - e) / 5) ** 1.5 * 0.13               # the edges of the leaves, a little yellowed
                # the pages under the open ones show at the foot as thin lines
                if y >= H - 11 and (y - (H - 11)) % 2 == 1 and side > 6:
                    v -= 0.10
                c = LEAF[int(max(0.0, min(1.0, v)) * 24 + 0.5)]
            px[x, y] = c
    # a small moon in each corner of the cover, and stitches of gold thread down the spine
    g = M['gold']
    for cx, cy in [(4, 4), (W - 5, 4), (4, H - 5), (W - 5, H - 5)]:
        for dx, dy, t in ((0, 0, 8), (-1, 0, 6), (0, -1, 6), (1, 0, 4), (0, 1, 4), (1, 1, 3), (-1, -1, 5)):
            px[cx + dx, cy + dy] = g[t]
    for y in range(12, H - 12, 6):
        px[W // 2, y] = blend(px[W // 2, y], g[4], 0.75)
        px[W // 2, y + 1] = blend(px[W // 2, y + 1], g[2], 0.75)
    return img, px

def shaded(px, ox, oy, rows, ramp, hi, lo):
    """A sign lit from above: from tone hi at its top to tone lo at its foot; what has nothing over it catches a tone more."""
    ys = [y for y, r in enumerate(rows) if '#' in r]
    y0, y1 = ys[0], ys[-1]
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == '#':
                t = hi - (hi - lo) * (y - y0) / max(1, y1 - y0)
                if y == 0 or rows[y - 1][x] != '#':
                    t += 0.9
                px[ox + x, oy + y] = ramp[max(0, min(len(ramp) - 1, int(t + 0.5)))]

def glyph(px, ox, oy, rows, colors):
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in colors:
                px[ox + x, oy + y] = colors[ch]

img, px = book()
Y = 208
ARROW = ['....#.............',
         '...##.............',
         '..###.............',
         '.#################',
         '##################',
         '##################',
         '.#################',
         '..###.............',
         '...##.............',
         '....#.............']
INKS, HOT, PALE = tones('241730', '3b2a4a', '5a4570', '7d6596', n=6), M['gold'], tones('6e6080', '8c7ea0', 'aa9cbc', 'c6bad4', n=6)
for k, (r_, hi, lo) in enumerate(((INKS, 3, 1), (INKS, 3, 1), (HOT, 6, 3), (HOT, 6, 3))):
    rows = ARROW if k % 2 == 0 else [r[::-1] for r in ARROW]
    shaded(px, 18 * k, Y, rows, r_, hi, lo)
# the way back: a bent arrow
BACK = ['...#........',
        '..##........',
        '.#########..',
        '##########..',
        '.#########..',
        '..##....##..',
        '...#....##..',
        '........##..',
        '....######..',
        '....######..']
shaded(px, 72, Y, BACK, INKS, 3, 1)
shaded(px, 86, Y, BACK, HOT, 6, 3)
# a lock
LOCK = ['..####..',
        '.#....#.',
        '.#....#.',
        '.#....#.',
        '########',
        '###..###',
        '###..###',
        '###.####',
        '########',
        '.######.']
shaded(px, 100, Y, LOCK, PALE, 4, 1)
# the mark of a chapter not yet read: a small gold star
NEW = ['..#..',
       '.###.',
       '#####',
       '.###.',
       '..#..']
shaded(px, 110, Y, NEW, HOT, 6, 4)
# a ribbon: empty (an outline) and laid in
for k in range(2):
    for y in range(14):
        for x in range(10):
            notch = y >= 10 and abs(x - 4.5) < (y - 9) * 1.1
            if notch:
                continue
            edge = x in (0, 9) or y == 0 or (y >= 10 and abs(abs(x - 4.5) - (y - 9) * 1.1) < 1.1) or y == 13
            if k == 0:
                if edge:
                    px[118 + x, Y + y] = FAINT
            else:
                px[130 + x, Y + y] = M['red'][1 if edge else 4 if x < 3 else 3 if x < 7 else 2]
# a slot
for y in range(18):
    for x in range(18):
        e = min(x, y, 17 - x, 17 - y)
        px[142 + x, Y + y] = rgb('8f7d58') if e == 0 and (x == 0 or y == 0) else rgb('fff9ea') if e == 0 else rgb('d2c29a')
# the arrow of a recipe
RA = ['..............#.......',
      '..............##......',
      '..............###.....',
      '..............####....',
      '###################...',
      '####################..',
      '#####################.',
      '######################',
      '#####################.',
      '####################..',
      '###################...',
      '..............####....',
      '..............###.....',
      '..............##......',
      '..............#.......']
shaded(px, 162, Y, RA, LEAF, 2, 0)
# the tab of a ribbon that sticks out of the book: at rest, and of the chapter that lies open
for k, (base, edge) in enumerate(((2, 0), (4, 1))):
    for y in range(18):
        for x in range(22):
            if x >= 20 and (y < 2 or y >= 16):
                continue
            e = x == 21 or y in (0, 17) or (x == 20 and (y == 1 or y == 16))
            t = base + (1 if y in (1, 2) else -1 if y in (15, 16) else 0) - (1 if x < 5 else 0)          # silk: light above, in shadow where it leaves the book
            px[186 + 22 * k + x, Y + y] = M['red'][edge if e else max(1, t)]
save(img, 'gui/book.png')
print('book gui written')
