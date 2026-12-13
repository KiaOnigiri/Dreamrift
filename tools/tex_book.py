#!/usr/bin/env python3
"""The dream book, open: its two pages inside the cover, and the small things drawn on it: arrows, the way back, a lock, the mark
of a new chapter, a ribbon, a slot, the arrow of a recipe, the tab of a ribbon that sticks out."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, rgb

T = (0, 0, 0, 0)
PAPER = [rgb('a89468'), rgb('d9c9a0'), rgb('f3e9cf'), rgb('fbf5e3')]
INK, FAINT, GOLD, GOLD_HOT = rgb('3b2a4a'), rgb('9a8aa8'), rgb('8a5a12'), rgb('d08a1e')

def book():
    img = Image.new('RGBA', (512, 256), T)
    px = img.load()
    W, H = 310, 200
    n = noise_grid(512, 256, 3, scale=8)
    for y in range(H):
        for x in range(W):
            e = min(x, y, W - 1 - x, H - 1 - y)
            if (x < 2 or x >= W - 2) and (y < 2 or y >= H - 2):
                continue                                           # the corners of the cover are a little round
            if e < 7:
                c = [rgb('1e1640'), rgb('37286e'), rgb('5d43a6'), rgb('6b50b8'), rgb('5d43a6'), rgb('37286e'), rgb('1e1640')][e]
            else:
                v = 0.74 + (n[y][x] - 0.5) * 0.3
                side = abs(x - (W - 1) / 2)
                if side < 11:
                    v -= (11 - side) / 11 * 0.38                   # the gutter
                if e < 11:
                    v -= 0.1 * (11 - e) / 4                        # the edges of the leaves, a little yellowed
                # the pages under the open ones show at the foot as thin lines
                if y >= H - 10 and (y - (H - 10)) % 2 == 1 and side > 6:
                    v -= 0.12
                c = ramp(PAPER, quantize(max(0, min(1, v)), 8))
            px[x, y] = c
    # a small moon in each corner of the cover, and stitches of gold thread down the spine
    for cx, cy in [(4, 4), (W - 5, 4), (4, H - 5), (W - 5, H - 5)]:
        for dx in range(-1, 2):
            for dy in range(-1, 2):
                if abs(dx) + abs(dy) <= 1:
                    px[cx + dx, cy + dy] = rgb('ffd966')
    for y in range(12, H - 12, 6):
        px[W // 2, y] = mix(px[W // 2, y], rgb('b8862c'), 0.6)
        px[W // 2, y + 1] = mix(px[W // 2, y + 1], rgb('b8862c'), 0.6)
    return img, px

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
for k, col in enumerate((INK, INK, GOLD_HOT, GOLD_HOT)):
    rows = ARROW if k % 2 == 0 else [r[::-1] for r in ARROW]
    glyph(px, 18 * k, Y, rows, {'#': col})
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
glyph(px, 72, Y, BACK, {'#': INK})
glyph(px, 86, Y, BACK, {'#': GOLD_HOT})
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
glyph(px, 100, Y, LOCK, {'#': FAINT})
# the mark of a chapter not yet read: a small gold star
NEW = ['..#..',
       '.###.',
       '#####',
       '.###.',
       '..#..']
glyph(px, 110, Y, NEW, {'#': rgb('d9a02a')})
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
                px[130 + x, Y + y] = rgb('8a1f2a') if edge else (rgb('c8323f') if x < 5 else rgb('a82733'))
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
glyph(px, 162, Y, RA, {'#': rgb('8f7d58')})
# the tab of a ribbon that sticks out of the book: at rest, and of the chapter that lies open
for k, (face, edge) in enumerate(((rgb('a82733'), rgb('6e1620')), (rgb('d9434f'), rgb('8a1f2a')))):
    for y in range(18):
        for x in range(22):
            if x >= 20 and (y < 2 or y >= 16):
                continue
            e = x == 21 or y in (0, 17) or (x == 20 and (y == 1 or y == 16))
            px[186 + 22 * k + x, Y + y] = edge if e else mix(face, rgb('000000'), 0.18 if x < 5 else 0.0)
save(img, 'gui/book.png')
print('book gui written')
