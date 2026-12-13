#!/usr/bin/env python3
"""The textures of the oniric forge: the block, the three notches, the screen."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb

T = (0, 0, 0, 0)
ITEMS, BLOCKS, MISC = {}, {}, {}

def draw(rows, pal):
    rows = rows.strip('\n').split('\n')
    for i, r in enumerate(rows):
        if len(r) != len(rows[0]):
            raise SystemExit(f'row {i} is {len(r)} wide: {r!r}')
    img = Image.new('RGBA', (len(rows[0]), len(rows)), T)
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                px[x, y] = rgb(pal[ch])
    return img

P = {'k': '1a1326', 'G': 'ffe08a', 'g': 'c9a227', 'y': 'fff6c8', 'n': '7a4a1e', 'M': '9db7e8', 'm': '5f7fc4', 'L': 'd6e6ff', 'C': '6fe3d8', 'T': '2aa7a7', 't': '167a7c',
     'R': 'd6453f', 'r': '8f1f2a', 'd': '3a3360', 'D': '2c2748', 'w': 'e8fbff'}
# a notch is a small die: a shank to strike and a face that cuts the socket
def notch(a, b, c, mark):
    pal = dict(P, A=a, B=b, S=c, X=mark)
    return draw('''
................
................
.....kkkkkk.....
....kAAAAAAk....
....kABBBBBk....
....kkkkkkkk....
.....kABBk......
.....kABBk......
.....kABBk......
....kkABBkk.....
...kSSSSSSSk....
...kSXSXSXSk....
...kSSXSXSSk....
....kkkkkkk.....
................
................''', pal)
ITEMS['small_notch'] = notch('ffe08a', 'c9a227', '7a4a1e', 'fff6c8')
ITEMS['moon_notch'] = notch('d6e6ff', '9db7e8', '5f7fc4', 'ffffff')
ITEMS['weaver_notch'] = notch('6fe3d8', '2aa7a7', '8f1f2a', 'ff8a7a')

METAL = [rgb('231f38'), rgb('2c2748'), rgb('3a3360'), rgb('4a4278'), rgb('5c5490')]
def plate(seed):
    n = noise_grid(16, 16, seed, scale=4)
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = ramp(METAL, quantize(n[y][x], 5))
    return img, px
def top(primed):
    img, px = plate(401)
    edge, lit = rgb('2aa7a7'), rgb('6fe3d8')
    for i in range(16):
        for (x, y) in ((i, 0), (i, 15), (0, i), (15, i)):
            px[x, y] = rgb('1a1326')
    for i in range(1, 15):
        for (x, y) in ((i, 1), (1, i)):
            px[x, y] = rgb('5c5490')
    # the bed the thing is laid in, with three sockets cut round it
    for y in range(4, 12):
        for x in range(4, 12):
            d = max(abs(x - 7.5), abs(y - 7.5))
            px[x, y] = edge if d > 3 else (rgb('fff6c8') if primed and d < 1 else lit if primed and d < 2 else rgb('1a1326') if d < 3 else rgb('231f38'))
    for (x, y) in ((2, 7), (2, 8), (13, 7), (13, 8), (7, 2), (8, 2)):
        px[x, y] = lit if primed else edge
    for (x, y) in ((7, 13), (8, 13)):
        px[x, y] = rgb('c9a227')
    return img
BLOCKS['oniric_forge_top'] = top(False); BLOCKS['oniric_forge_top_primed'] = top(True)
def side(front):
    img, px = plate(409 if front else 419)
    for x in range(16):
        px[x, 0] = rgb('5c5490'); px[x, 1] = rgb('1a1326'); px[x, 4] = rgb('2aa7a7'); px[x, 5] = rgb('1a1326'); px[x, 15] = rgb('1a1326')
    for y in range(6, 15):
        for x in (1, 2, 13, 14):
            px[x, y] = rgb('7a4a1e') if x in (1, 14) else rgb('c9a227')
    if front:
        # a hammer and a chisel hang on the front, and a crystal is set over them
        for (x, y) in ((7, 2), (8, 2), (7, 3), (8, 3)):
            px[x, y] = rgb('6fe3d8')
        for y in range(7, 14):
            px[5, y] = rgb('9a8a6a'); px[10, y] = rgb('b9c2dc')
        for x in range(4, 8):
            px[x, 7] = rgb('b9c2dc'); px[x, 8] = rgb('8f98b4')
        px[10, 13] = rgb('e8ecf5'); px[10, 6] = rgb('9a8a6a')
    else:
        for (x, y) in ((6, 9), (7, 8), (8, 8), (9, 9), (7, 10), (8, 10), (6, 10), (9, 10)):
            px[x, y] = rgb('2aa7a7')
        px[7, 9] = px[8, 9] = rgb('6fe3d8')
    return img
BLOCKS['oniric_forge_side'] = side(False); BLOCKS['oniric_forge_front'] = side(True)
def bottom():
    img, px = plate(431)
    for i in range(16):
        for (x, y) in ((i, 0), (i, 15), (0, i), (15, i)):
            px[x, y] = rgb('1a1326')
    return img
BLOCKS['oniric_forge_bottom'] = bottom()

def screen():
    img = Image.new('RGBA', (256, 256), T)
    px = img.load()
    W, H = 176, 166
    face, lite, dark, edge = rgb('cdc4dc'), rgb('efe9f7'), rgb('7a6e96'), rgb('2a2040')
    for y in range(H):
        for x in range(W):
            if (x < 2 and y < 2) or (x >= W - 2 and y < 2) or (x < 2 and y >= H - 2) or (x >= W - 2 and y >= H - 2):
                continue
            px[x, y] = edge if x == 0 or y == 0 or x == W - 1 or y == H - 1 else lite if x < 3 or y < 3 else dark if x >= W - 3 or y >= H - 3 else face
    def slot(sx, sy, tint=None):
        for y in range(18):
            for x in range(18):
                c = tint or rgb('9a90b4')
                if x == 0 or y == 0:
                    c = rgb('3a3058')
                elif x == 17 or y == 17:
                    c = rgb('f6f1fc')
                px[sx - 1 + x, sy - 1 + y] = c
    slot(26, 26)
    slot(62, 16, rgb('8fb4c4'))
    slot(53, 38); slot(71, 38)
    slot(134, 26, rgb('b8ac9a'))
    for row in range(3):
        for col in range(9):
            slot(8 + col * 18, 84 + row * 18)
    for col in range(9):
        slot(8 + col * 18, 142)
    # lines from the crystal and the catalysts to the thing: what is laid goes into it
    for x in range(44, 52):
        px[x, 34] = rgb('7a6e96')
    for y in range(24, 46):
        px[48, y] = rgb('7a6e96')
    for x in range(48, 61):
        px[x, 24] = rgb('7a6e96')
    for x in range(48, 52):
        px[x, 45] = rgb('7a6e96')
    def arrow(ox, oy, col, rim=None):
        for x in range(24):
            for y in range(17):
                on = 6 <= y <= 10 if x < 15 else abs(y - 8) <= (23 - x)
                if on:
                    px[ox + x, oy + y] = col
                    if rim and (y == 6 or (x >= 15 and abs(y - 8) == 23 - x)):
                        px[ox + x, oy + y] = rim
    arrow(98, 26, rgb('9a90b4'))
    arrow(176, 0, rgb('6fe3d8'), rgb('e8fbff'))
    return img
MISC['gui/oniric_forge'] = screen()

for name, img in ITEMS.items():
    save(img, f'item/{name}.png')
for name, img in BLOCKS.items():
    save(img, f'block/{name}.png')
for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build')
os.makedirs(out, exist_ok=True)
sheet(list(ITEMS.values()) + list(BLOCKS.values()), cols=8, scale=8).save(os.path.join(out, 'sheet5f.png'))
print('forge textures written:', len(ITEMS) + len(BLOCKS) + len(MISC))
