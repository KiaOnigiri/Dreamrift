#!/usr/bin/env python3
"""The textures of the dreams that are bottled to be run: the chest of a trial, the board of a quiet backwater, the flask."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb, sprite, PAL, OUT

T = (0, 0, 0, 0)
MISC = {}
WOOD = [rgb('3b3358'), rgb('554a7c'), rgb('6f6690'), rgb('8f86b0'), rgb('b3a9d0')]
THREAD = [rgb('5a4a9c'), rgb('8a78d0'), rgb('b9a8f0'), rgb('e6dcff')]
GOLD = [rgb('7a3a12'), rgb('c9741e'), rgb('ffb93a'), rgb('ffe9a8')]
HEART = [rgb('4a0d2a'), rgb('93244f'), rgb('e0405a'), rgb('ff9a8a')]

def chest(part):
    """The chest of a trial: boards of sleep wood, bands of gold, a lid of woven cloth, and for a lock a knot the colour of the Eater's heart."""
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    n = noise_grid(16, 16, 941 + len(part), scale=5)
    for y in range(16):
        for x in range(16):
            if part == 'top':
                # the cloth of the loom, stretched over the lid: a twill with a gold pick
                c = THREAD[1] if (x + y) % 2 == 0 else THREAD[0]
                if (x - y) % 4 == 0:
                    c = THREAD[2]
                if y % 5 == 2:
                    c = mix(c, GOLD[2], 0.45)
                if x in (0, 15) or y in (0, 15):
                    c = GOLD[1]
                elif x in (1, 14) or y in (1, 14):
                    c = WOOD[1]
            else:
                c = ramp(WOOD, quantize(n[y][(x + (y // 4) * 5) % 16] * 0.6 + 0.2, 5))
                if y % 4 == 3:
                    c = WOOD[0]                                                    # the seam between two boards
                if x in (2, 13):
                    c = GOLD[1] if y % 4 != 3 else GOLD[0]                         # the bands
                if x in (3, 12) and y % 4 == 0:
                    c = GOLD[3]
                if y in (3, 4, 5):
                    # under the lid: its cloth hangs over the edge
                    c = THREAD[1] if (x + y) % 2 == 0 else THREAD[0]
                    if y == 5:
                        c = mix(c, WOOD[0], 0.45)
                    if x % 4 == 1 and y == 4:
                        c = GOLD[2]
            px[x, y] = c
    if part == 'front':
        # the knot: red thread wound round the hasp
        for (x, y, c) in [(7, 0, GOLD[1]), (8, 0, GOLD[1]), (7, 1, HEART[2]), (8, 1, HEART[3]), (7, 2, HEART[1]), (8, 2, HEART[2]), (7, 3, HEART[0]), (8, 3, HEART[1])]:
            px[x, y] = c
        for (x, y, c) in [(7, 8, HEART[1]), (8, 8, HEART[2]), (6, 9, HEART[1]), (7, 9, HEART[3]), (8, 9, HEART[2]), (9, 9, HEART[1]), (7, 10, HEART[2]), (8, 10, HEART[1]), (7, 11, HEART[0]), (8, 11, HEART[0])]:
            px[x, y] = c
    return img
for part in ('front', 'side', 'top'):
    MISC[f'block/trial_chest_{part}'] = chest(part)

def board():
    """The face of the board: planks of sleep wood, three slips pinned to them, and on each a flask and the strokes of a tally."""
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    n = noise_grid(16, 16, 953, scale=5)
    paper = [rgb('a89468'), rgb('d9c9a0'), rgb('f3e9cf')]
    for y in range(16):
        for x in range(16):
            c = ramp(WOOD[1:], quantize(n[(y + (x // 5) * 3) % 16][x] * 0.6 + 0.2, 4))
            if x % 5 == 4:
                c = WOOD[0]
            if x in (0, 15) or y in (0, 10):
                c = WOOD[0]
            px[x, y] = c
    for k, x0 in enumerate((2, 6, 11)):
        tall = (7, 6, 7)[k]
        for y in range(2, 2 + tall):
            for x in range(x0, x0 + 3):
                px[x, y] = paper[2] if x < x0 + 2 else paper[1]
        px[x0 + 1, 1] = GOLD[2]                                                    # the pin
        px[x0 + 1, 3] = THREAD[1]; px[x0 + 1, 4] = THREAD[2]; px[x0, 4] = THREAD[1]  # the flask
        for y in range(6, 2 + tall - 1, 2):
            px[x0, y] = paper[0]; px[x0 + 1, y] = paper[0]                         # the tally
    for y in range(11, 16):
        for x in range(16):
            px[x, y] = px[x, y - 11] if y < 13 else T
    return img
MISC['block/trial_board_front'] = board()

PAL.update({'1': rgb('eaf6ff', 235), '2': rgb('b9dcf2', 215), '3': rgb('86b5dc', 215), '4': rgb('587fb8', 230), '5': rgb('2f4578'),
            '7': rgb('d6f0ff', 120), '8': rgb('a9cdea', 150), '9': rgb('2aa7a7'), '0': rgb('6fe3d8')})
# an empty flask: a vial with a foot of onirite and a stopper of sleep wood
MISC['item/dream_flask'] = sprite('''
................
......dbd.......
......dcd.......
.......5........
......5125......
......5175......
.....531725.....
....53177825....
....53177825....
...5317777825...
...5317777835...
...5328778835...
....54338845....
.....590095.....
....59000095....
................
''', 'dream_flask')
# and a full one: the dream stands in it, gold going to violet, with a light in the middle
MISC['item/dream_flask_full'] = sprite('''
................
......dbd.......
......dcd.......
.......5........
......5125......
......51b5......
.....53bc25.....
....53bBcd25....
....5bBABcd5....
...53BAOABc25...
...53cBABcd35...
...5dcbBbcd35...
....5dccbd45....
.....590095.....
....59000095....
................
''', 'dream_flask_full')

for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet([MISC[k] for k in MISC], cols=6, scale=12).save(os.path.join(out, 'sheet10.png'))
print('textures 10:', len(MISC))
