#!/usr/bin/env python3
"""The textures of the riddles of the oddities, the garden bed, the fire of a lighthouse and a note in chalk."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb, OUT

T = (0, 0, 0, 0)
BLOCKS, MISC = {}, {}
def load(path):
    return Image.open(os.path.join(OUT, path)).convert('RGBA')

# ---- the frame of a door without walls: pale stone, fluted, with a thread of moon in it
def frame():
    n = noise_grid(16, 16, 301, scale=4)
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    stone = [rgb('8f8aa8'), rgb('aaa6c0'), rgb('c8c5da'), rgb('e6e4f2')]
    for y in range(16):
        for x in range(16):
            v = quantize(n[y][x] * 0.5 + 0.35 + (0.15 if x % 4 == 1 else -0.1 if x % 4 == 3 else 0.0), 5)
            c = ramp(stone, v)
            if y % 8 == 7:
                c = mix(c, rgb('5d5878'), 0.45)
            px[x, y] = c
    for y in range(16):
        if y % 8 != 7 and (y * 5) % 7 < 4:
            px[0, y] = mix(px[0, y], rgb('fff3c0'), 0.5)
    return img
BLOCKS['riddle_frame'] = frame()

# ---- the moons over the doors: new, crescent, half, full. Drawn in the upper part; the band at rows 6-9 is the face of the lintel
def moon(phase):
    img = BLOCKS['riddle_frame'].copy()
    px = img.load()
    for y in range(6, 10):
        for x in range(16):
            px[x, y] = mix(px[x, y], rgb('3a3560'), 0.55)
    # the little sign on the lintel
    for x in range(6, 10):
        lit = phase == 3 or phase == 2 and x >= 8 or phase == 1 and x >= 9
        px[x, 7] = rgb('fff3c0') if lit else rgb('1c1838')
        px[x, 8] = rgb('fff3c0') if lit else rgb('1c1838')
    # the moon itself: an 8 by 6 piece at columns 4..11, rows 0..5
    for y in range(6):
        for x in range(4, 12):
            dx, dy = (x - 7.5) / 3.6, (y - 2.5) / 2.9
            inside = dx * dx + dy * dy <= 1.0
            if not inside:
                px[x, y] = T
                continue
            lit = phase == 3 or phase == 2 and dx >= 0.0 or phase == 1 and dx > 0.4
            rim = dx * dx + dy * dy > 0.62
            if lit:
                px[x, y] = mix(rgb('fffbe0'), rgb('c9c2ff'), 0.35 if rim else 0.0)
            else:
                px[x, y] = mix(rgb('2a2550'), rgb('4a447a'), 0.6 if rim else 0.0)
    for x in range(16):
        for y in range(6):
            if x < 4 or x > 11:
                px[x, y] = T
    return img
for phase in range(4):
    BLOCKS[f'riddle_moon_{phase}'] = moon(phase)

# ---- the table of the moon dial: the four moons round a ring
def dial():
    img = BLOCKS['riddle_frame'].copy()
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 5.2 <= d <= 6.4:
                px[x, y] = rgb('3a3560')
            elif d < 1.6:
                px[x, y] = rgb('fff3c0')
            elif d < 2.4:
                px[x, y] = rgb('8f86d6')
    for k, (cx, cy) in enumerate(((7.5, 2.0), (13.0, 7.5), (7.5, 13.0), (2.0, 7.5))):
        for y in range(16):
            for x in range(16):
                if math.hypot(x - cx, y - cy) <= 1.5:
                    lit = k == 3 or k == 2 and x >= cx or k == 1 and x > cx + 0.6
                    px[x, y] = rgb('fffbe0') if lit else rgb('1c1838')
    return img
BLOCKS['moon_dial_top'] = dial()

# ---- a garden bed: dreamstone curbs about dark soil shot through with cloud wool
def bed_top():
    n = noise_grid(16, 16, 311, scale=4)
    img = load('block/dreamstone.png')
    px = img.load()
    soil = [rgb('241c38'), rgb('33284d'), rgb('44365f'), rgb('574672')]
    rnd = random.Random(313)
    for y in range(2, 14):
        for x in range(2, 14):
            c = ramp(soil, quantize(n[y][x], 4))
            if (y % 4) == 1:
                c = mix(c, rgb('120e20'), 0.35)
            px[x, y] = c
    for _ in range(9):
        x, y = rnd.randrange(3, 13), rnd.randrange(3, 13)
        px[x, y] = rnd.choice((rgb('e9e4ff'), rgb('b9a9ff'), rgb('8de0c8')))
    for i in range(1, 15):
        for x, y in ((i, 1), (i, 14), (1, i), (14, i)):
            px[x, y] = mix(px[x, y], rgb('15101f'), 0.5)
    return img
def bed_side():
    img = load('block/dreamstone.png')
    px = img.load()
    soil = [rgb('241c38'), rgb('33284d'), rgb('44365f')]
    n = noise_grid(16, 16, 317, scale=4)
    for y in range(0, 4):
        for x in range(1, 15):
            px[x, y] = ramp(soil, quantize(n[y][x], 3))
    for x in range(16):
        px[x, 4] = mix(px[x, 4], rgb('15101f'), 0.5)
        if x % 5 == 2:
            px[x, 0] = rgb('b9a9ff')
    return img
BLOCKS['garden_bed_top'] = bed_top(); BLOCKS['garden_bed_side'] = bed_side()

# ---- the fire of a lighthouse, carried: a pale blue flame with a gold heart, cupped in a shard of the hearth
def fire():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    flame = [rgb('3a2f7a'), rgb('6f6fe0'), rgb('a9c8ff'), rgb('eaf4ff'), rgb('fff3c0')]
    for y in range(1, 12):
        for x in range(3, 13):
            w = 4.6 * math.sin(max(0.0, (y - 0.5) / 11.0) * math.pi * 0.62) + 0.2
            lean = math.sin(y * 0.9) * 0.6
            d = abs(x - 7.5 - lean)
            if d <= w:
                heat = (1.0 - d / (w + 0.01)) * 0.75 + (y / 11.0) * 0.25
                c = ramp(flame, heat)
                px[x, y] = (c[0], c[1], c[2], 255)
    stone = [rgb('2a2444'), rgb('3d3560'), rgb('554b80')]
    for y in range(11, 15):
        for x in range(3, 13):
            if abs(x - 7.5) <= 4.8 - (y - 11) * 0.9:
                px[x, y] = ramp(stone, ((x * 3 + y * 5) % 7) / 6.0)
    return img
MISC['item/lighthouse_fire'] = fire()

# ---- a note in chalk: lines of writing where a mark is a single sign
def note():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    rnd = random.Random(331)
    chalk = (255, 250, 225)
    for row, y in enumerate((3, 6, 9, 12)):
        x = 2
        end = 14 if row < 3 else 9
        while x < end:
            word = rnd.choice((2, 3, 3, 4))
            for i in range(word):
                if x + i < end:
                    px[x + i, y + (1 if rnd.random() < 0.25 else 0)] = chalk + (rnd.choice((255, 230, 200)),)
            x += word + 1
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            if (i * 7) % 5 < 2:
                px[x, y] = chalk + (120,)
    return img
MISC['entity/chalk_note'] = note()

for name, img in BLOCKS.items():
    save(img, f'block/{name}.png')
for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet(list(BLOCKS.values()) + list(MISC.values()), cols=6, scale=10).save(os.path.join(out, 'sheet5h.png'))
print('textures 5h:', len(BLOCKS) + len(MISC))
