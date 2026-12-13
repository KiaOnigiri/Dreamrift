#!/usr/bin/env python3
"""The textures of the fifth stage, second part: the bed of sleep wood."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb

BLOCKS = {}
NIGHT = [rgb('241a5c'), rgb('2f2478'), rgb('3c2f92'), rgb('4b3caa')]
GOLD, PALE = rgb('ffe08a'), rgb('fff6c8')
SHEET = [rgb('c5cde0'), rgb('dfe5f2'), rgb('f2f5fb'), rgb('ffffff')]

def blanket(seed, fold_at=None, stars=()):
    """The blanket: the sky of the plane in wool, deep blue going to violet, with a few gold stars sewn on."""
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    n = noise_grid(16, 16, seed, scale=5)
    for y in range(16):
        for x in range(16):
            v = quantize(n[y][x] * 0.7 + (y / 15.0) * 0.3, 4)
            c = ramp(NIGHT, v)
            if (x + y * 3) % 4 == 0:
                c = mix(c, rgb('1c1630'), 0.25)                    # the weave
            px[x, y] = c
    for sx, sy, big in stars:
        px[sx, sy] = PALE
        if big:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if 0 <= sx + dx < 16 and 0 <= sy + dy < 16:
                    px[sx + dx, sy + dy] = GOLD
    if fold_at is not None:
        for y in range(fold_at, fold_at + 4):
            for x in range(16):
                px[x, y] = ramp(SHEET, quantize(0.45 + n[y][x] * 0.5, 4)) if y < fold_at + 3 else rgb('9aa5c0')
        for x in range(0, 16, 3):
            px[x, fold_at + 1] = GOLD                              # a gold stitch along the hem
    return img

def head_top():
    """The head end from above: the white sheet, and under the pillow its shadow."""
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    n = noise_grid(16, 16, 91, scale=4)
    for y in range(16):
        for x in range(16):
            c = ramp(SHEET, quantize(0.4 + n[y][x] * 0.6, 4))
            if 7 <= y <= 8 and 2 <= x <= 13:
                c = mix(c, rgb('9aa5c0'), 0.55)                    # the shadow the pillow throws
            if y >= 14:
                c = mix(c, rgb('9aa5c0'), 0.3 if y == 14 else 0.6) # the blanket begins here
            px[x, y] = c
    return img

def moon_blanket():
    img = blanket(93, fold_at=0, stars=((3, 6, False), (12, 5, True), (5, 12, True), (13, 13, False), (9, 9, False), (2, 14, False)))
    px = img.load()
    # a crescent sewn in the middle
    for dy, row in enumerate(['..ggg..', '.gpg...', 'gpg....', 'gpg....', 'gpg....', '.gpg..g', '..gggg.']):
        for dx, ch in enumerate(row):
            if ch != '.':
                px[5 + dx, 6 + dy] = GOLD if ch == 'g' else PALE
    return img

def side():
    img = blanket(95, stars=((2, 8, False), (9, 7, False), (13, 9, False)))
    px = img.load()
    for x in range(16):
        px[x, 6] = rgb('dfe5f2') if x % 3 else GOLD                # the hem, where the sheet shows
        px[x, 10] = rgb('1c1630')
    return img

def end_board():
    """The carved board at the head and the foot: sleep wood, with a moon cut into it and a row of stars under."""
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    wood = [rgb('a898cc'), rgb('bfb0de'), rgb('cdbfe8'), rgb('dccff0')]
    n = noise_grid(16, 16, 97, scale=6)
    for y in range(16):
        for x in range(16):
            c = ramp(wood, quantize(n[y][x] * 0.9, 4))
            if x in (0, 15) or y in (0, 1, 10):
                c = rgb('8a7cb4')
            px[x, y] = c
    for y in range(2, 9):
        for x in range(4, 12):
            d1 = math.hypot(x - 7.5, y - 5.0)
            d2 = math.hypot(x - 9.2, y - 4.4)
            if d1 <= 3.0 and d2 > 2.5:
                px[x, y] = rgb('6f5fa0') if d1 > 2.1 else rgb('5a4496')
    for x in (2, 13):
        px[x, 4] = rgb('5a4496'); px[x, 7] = rgb('6f5fa0')
    for x in range(2, 14, 3):
        px[x, 8] = GOLD if x in (5, 11) else rgb('6f5fa0')
    return img

BLOCKS['sleep_bed_head'] = head_top()
BLOCKS['sleep_bed_foot'] = moon_blanket()
BLOCKS['sleep_bed_side'] = side()
BLOCKS['sleep_bed_end'] = end_board()
for name, img in BLOCKS.items():
    save(img, f'block/{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build')
os.makedirs(out, exist_ok=True)
sheet(list(BLOCKS.values()), cols=4, scale=12).save(os.path.join(out, 'sheet5b.png'))
print('stage 5b textures written:', len(BLOCKS))
