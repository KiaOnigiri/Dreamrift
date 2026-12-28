#!/usr/bin/env python3
"""The textures of the fifth stage, first part: sleep wood, moon glass, shifting brick, onirite, the needle, the rift."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, surface, sheet, rgb

T = (0, 0, 0, 0)
ITEMS, BLOCKS, MISC = {}, {}, {}

def draw(rows, pal):
    rows = rows.strip('\n').split('\n')
    img = Image.new('RGBA', (len(rows[0]), len(rows)), T)
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                px[x, y] = rgb(pal[ch])
    return img

P = {'k': '0b0812', 'd': '1c1630', 'g': 'c9a227', 'G': 'ffe08a', 'y': 'fff6c8', 'p': '5a4496', 'l': '8f78d0', 'L': 'c9b8f4', 'c': '2aa7a7', 'C': '6fe3d8', 'w': 'e8fbff', 't': '15606a',
     'r': 'b3122a', 'o': 'ff9a4a', 's': '6f6880', 'b': '2a4f8a', 'B': '5a8fd8', 'a': 'a8c8ff'}

ITEMS['unfinished_needle'] = draw('''
................
.............kk.
............kgGk
...........kgkGk
..........kgGgk.
.........kgGgk..
........kgGgk...
.......kgGgk....
......kgGgk.....
.....kgGgk......
....kgGgk.......
...kgGgk........
..kgGgk.........
.kgGgk..........
.kggk...........
..kk............
''', P)
ITEMS['dreamer_needle'] = draw('''
................
.........lll.kk.
........l...kyGk
.......l...kykGk
.......l..kyGgk.
......l..kyGgk..
......l.kyGgk...
.....l.kyGgk....
.....lkyGgk.....
....lkyGgkl.....
...lkyGgk.l.....
...kyGgk..l.....
..kyGgk..l......
.kyGgk..l.......
.kggk..ll.......
..kk............
''', P)
ITEMS['raw_onirite'] = draw('''
................
.......kk.......
......ktck......
.....ktccsk.....
....ktcsctkk....
....kcctcktck...
...ktcsckttcsk..
...kctckktccck..
..kstckkctcstk..
..ktcskkcctcck..
..kctctkktcstk..
...kcsctkkctk...
....ktccstkk....
.....kkctkk.....
.......kk.......
................
''', P)
ITEMS['mature_onirite'] = draw('''
................
.......kk.......
......kCwk......
.....kcCwCk.....
....kcCwCcCk....
....kCwCkcCwk...
...kcCwCkcCwCk..
...kCwCkkCwCck..
..kcCCkkCwCcCk..
..kCwckkcCwCck..
..kcCwCkkCwCCk..
...kCwCckkcCk...
....kcCwCckk....
.....kkcCkk.....
.......kk.......
................
''', P)
ITEMS['reinforced_onirite'] = draw('''
................
.......kk.......
......kCwk......
.....kgCwCgk....
....kcCwCcCk....
....kCwCgcCwk...
...kgCwCkcCwgk..
...kCwCkkCwCck..
..kcCgkkCwCcCk..
..kCwckkgCwCck..
..kgCwCkkCwCgk..
...kCwCckkcCk...
....kcgwCckk....
.....kkgCkk.....
.......kk.......
................
''', P)

# ---------------------------------------------------------------- blocks
def log_side():
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    bark = [rgb('8f86b0'), rgb('a39ac4'), rgb('b8b0d6'), rgb('cfc8e6')]
    n = noise_grid(16, 16, 61, scale=3)
    for y in range(16):
        for x in range(16):
            v = n[y][x] * 0.5 + (0.5 if (x * 3 + (y // 4)) % 5 else 0.0)
            px[x, y] = ramp(bark, quantize(v, 4))
            if (x + y // 3) % 7 == 0 and y % 5 != 0:
                px[x, y] = rgb('6f6690')
    for (x, y) in ((4, 6), (11, 11)):
        px[x, y] = rgb('ffe08a'); px[x, y + 1] = rgb('c9a227')
    return img
BLOCKS['sleep_log'] = log_side()
def log_top():
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            r = math.sqrt((x - 7.5) ** 2 + (y - 7.5) ** 2)
            c = rgb('8f86b0') if r > 6.6 else ramp([rgb('e6ddf2'), rgb('d2c6ea'), rgb('bfb0de')], (math.sin(r * 2.1) * 0.5 + 0.5))
            if r < 1.2:
                c = rgb('ffe08a')
            px[x, y] = c
    return img
BLOCKS['sleep_log_top'] = log_top()
def planks():
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    wood = [rgb('bfb0de'), rgb('cdbfe8'), rgb('dccff0'), rgb('e8def6')]
    n = noise_grid(16, 16, 67, scale=5)
    for y in range(16):
        for x in range(16):
            c = ramp(wood, quantize(n[y][(x + (y // 4) * 5) % 16] * 0.9, 4))
            if y % 4 == 3 or (x + (y // 4) * 7) % 16 == 0:
                c = rgb('9d8fc0')
            px[x, y] = c
    return img
BLOCKS['sleep_planks'] = planks()
def leaves():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    rnd = random.Random(71)
    leaf = [rgb('5a3f9a'), rgb('7453b8'), rgb('8f6fd6'), rgb('b196ee')]
    for y in range(16):
        for x in range(16):
            v = rnd.random()
            if v < 0.2:
                continue
            px[x, y] = ramp(leaf, quantize(rnd.random(), 4))
            if v > 0.95:
                px[x, y] = rgb('ffe08a')
    return img
BLOCKS['sleep_leaves'] = leaves()
BLOCKS['sleep_sapling'] = draw('''
................
................
.......ll.......
......lLLl......
.....lLpLLl.....
.....pLLLpl.....
......plLp......
....ll.sp.ll....
...lLLlslLLl....
...pLLpspLLp....
....pp.s.pp.....
.......s........
.......s........
......ss........
.......s........
.......s........
''', P)
def glass(lit):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            if edge:
                px[x, y] = rgb('a8c8ff' if lit else '4a5878', 255)
            elif (x - y) % 7 == 0 and 2 < x < 13:
                px[x, y] = rgb('e8f4ff' if lit else '6a7896', 190 if lit else 120)
            else:
                px[x, y] = rgb('8fb4f0' if lit else '2a3450', 90 if lit else 70)
    # a sliver of moon in the pane
    for (x, y) in ((10, 4), (11, 5), (11, 6), (10, 7), (9, 8)):
        px[x, y] = rgb('fff6c8' if lit else '56607a', 230 if lit else 140)
    return img
BLOCKS['moon_glass'] = glass(True)
BLOCKS['moon_glass_dark'] = glass(False)
def brick(open_):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    stone = [rgb('2c2a3a'), rgb('3a3850'), rgb('4a4866'), rgb('5c5a7c')]
    n = noise_grid(16, 16, 83, scale=4)
    for y in range(16):
        for x in range(16):
            row = y // 4
            mortar = y % 4 == 3 or (x + row * 4) % 8 == 7
            c = rgb('1a1826') if mortar else ramp(stone, quantize(n[y][x] * 0.8 + 0.1, 4))
            if not mortar and (x * 5 + y * 3) % 23 == 0:
                c = rgb('8f78d0')
            a = 255
            if open_:
                # by day it is hardly there: the mortar stays, the bricks are a haze
                a = 150 if mortar else (70 if (x + y) % 2 else 40)
            px[x, y] = (c[0], c[1], c[2], a)
    return img
BLOCKS['shifting_brick'] = brick(False)
BLOCKS['shifting_brick_open'] = brick(True)
def ore():
    img = surface(16, 16, 91, [rgb('6f6690'), rgb('8478a6'), rgb('9a8ebc'), rgb('b0a4d0')], scale=4, steps=4)
    px = img.load()
    for (cx, cy) in ((4, 4), (11, 6), (6, 11), (12, 12)):
        for (dx, dy, c) in ((0, 0, 'e8fbff'), (-1, 0, '6fe3d8'), (1, 0, '2aa7a7'), (0, -1, '6fe3d8'), (0, 1, '15606a'), (1, 1, '15606a'), (-1, -1, 'e8fbff')):
            if 0 <= cx + dx < 16 and 0 <= cy + dy < 16:
                px[cx + dx, cy + dy] = rgb(c)
    return img
BLOCKS['onirite_ore'] = ore()
def well():
    img = surface(16, 16, 97, [rgb('8f86b0'), rgb('a39ac4'), rgb('b8b0d6')], scale=4, steps=3)
    px = img.load()
    for y in range(2, 14):
        for x in range(2, 14):
            if 4 <= x < 12 and 4 <= y < 10:
                px[x, y] = ramp([rgb('2a4f8a'), rgb('5a8fd8'), rgb('a8c8ff')], ((x * 3 + y * 5) % 7) / 6)
    for x in range(16):
        px[x, 0] = rgb('cfc8e6'); px[x, 1] = rgb('6f6690')
    return img
BLOCKS['rain_well'] = well()

# ---------------------------------------------------------------- the rift
def rift():
    w, h = 32, 64
    img = Image.new('RGBA', (w, h), T)
    px = img.load()
    rnd = random.Random(3)
    # the middle line of the crack wanders; its width swells in the middle and pinches at both ends
    cx = 15.5
    line = []
    for y in range(h):
        cx += rnd.uniform(-1.3, 1.3)
        cx = max(11.0, min(20.0, cx + (15.5 - cx) * 0.12))
        line.append(cx)
    rainbow = [rgb('ff6a6a'), rgb('ffb45a'), rgb('fff07a'), rgb('7af0a0'), rgb('7ac8ff'), rgb('b48aff')]
    for y in range(h):
        t = y / (h - 1)
        half = 0.4 + 4.6 * math.sin(t * math.pi) ** 0.7 * (0.75 + 0.25 * math.sin(y * 0.9))
        for x in range(w):
            d = abs(x - line[y])
            if d <= half:
                q = d / max(half, 0.01)
                # white heart, warm body, the light broken into colours at the rim
                if q < 0.35:
                    c = rgb('fffdf0')
                elif q < 0.75:
                    c = mix(rgb('fffdf0'), rgb('ffe08a'), (q - 0.35) / 0.4)
                else:
                    c = rainbow[(y // 3 + (0 if x < line[y] else 3)) % 6]
                px[x, y] = (c[0], c[1], c[2], 255)
            elif d <= half + 1.2:
                c = rainbow[(y // 3 + (0 if x < line[y] else 3)) % 6]
                px[x, y] = (c[0], c[1], c[2], 120)
    return img
MISC['entity/rift'] = rift()
def glow():
    w, h = 32, 64
    img = Image.new('RGBA', (w, h), T)
    px = img.load()
    for y in range(h):
        for x in range(w):
            dx, dy = (x - 15.5) / 15.5, (y - 31.5) / 31.5
            r = math.sqrt(dx * dx + dy * dy)
            a = max(0.0, 1.0 - r) ** 2.2
            px[x, y] = (255, 240, 205, int(a * 150))
    return img
MISC['entity/rift_glow'] = glow()
def threads():
    w, h = 32, 64
    img = Image.new('RGBA', (w, h), T)
    px = img.load()
    rnd = random.Random(9)
    for k in range(11):
        y = 5 + k * 5 + rnd.randint(-1, 1)
        slope = rnd.uniform(-0.35, 0.35)
        for x in range(4, 28):
            yy = int(round(y + (x - 16) * slope + math.sin(x * 0.7 + k) * 0.8))
            if 0 <= yy < h:
                px[x, yy] = rgb('e8e2f0', 235) if (x + k) % 5 else rgb('c9a227', 255)
    return img
MISC['entity/rift_threads'] = threads()

for name, img in ITEMS.items():
    save(img, f'item/{name}.png')
for name, img in BLOCKS.items():
    save(img, f'block/{name}.png')
for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build')
os.makedirs(out, exist_ok=True)
sheet(list(ITEMS.values()) + list(BLOCKS.values()), cols=8, scale=8).save(os.path.join(out, 'sheet5.png'))
sheet([MISC['entity/rift'], MISC['entity/rift_glow'], MISC['entity/rift_threads']], cols=3, scale=5).save(os.path.join(out, 'sheet5_rift.png'))
print('stage 5 textures written:', len(ITEMS) + len(BLOCKS) + len(MISC))
