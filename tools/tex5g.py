#!/usr/bin/env python3
"""The textures of the places of the plane: the lighthouse, the whispering shelf, mirror water, the heaps of the lost, their trader, the far whales of a migration."""
import math, random, sys, os, colorsys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb, OUT

T = (0, 0, 0, 0)
BLOCKS, MISC = {}, {}
def load(path):
    return Image.open(os.path.join(OUT, path)).convert('RGBA')
STONE, PLANKS = load('block/dreamstone.png'), load('block/sleep_planks.png')

# ---- the hearth of a lighthouse: dreamstone with an arched, grated mouth; dark, or with the dreams burning in it
def hearth(lit):
    img = STONE.copy()
    px = img.load()
    rnd = random.Random(11)
    frame, bar = rgb('2a2444'), rgb('15101f')
    inside = [rgb('0d0a16'), rgb('15112a')]
    fire = [rgb('3a2f7a'), rgb('6f6fe0'), rgb('a9c8ff'), rgb('fff3c0'), rgb('ffffff')]
    for y in range(4, 14):
        for x in range(3, 13):
            arch = y >= 7 or (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 4.6 ** 2
            if not arch:
                continue
            edge = y == 13 or x in (3, 12) or (y < 7 and (x - 7.5) ** 2 + (y - 7.5) ** 2 > 3.5 ** 2)
            if edge:
                px[x, y] = frame
            elif lit:
                heat = max(0.0, 1.0 - math.hypot(x - 7.5, (y - 11.0) * 0.8) / 4.6) + rnd.random() * 0.18
                px[x, y] = ramp(fire, heat)
            else:
                px[x, y] = inside[(x + y) % 2]
    for x in (5, 7, 8, 10):
        for y in range(6, 13):
            if px[x, y] != frame and (x in (5, 10) or y > 5):
                px[x, y] = mix(bar, px[x, y], 0.35 if lit else 0.0)
    if lit:
        for x in range(2, 14):
            for y in (2, 3):
                if rnd.random() < 0.3:
                    px[x, y] = mix(px[x, y], rgb('a9c8ff'), 0.35)
    return img
BLOCKS['lighthouse_hearth'] = hearth(False); BLOCKS['lighthouse_hearth_lit'] = hearth(True)

# ---- its lamp: a great lens cut in facets
def lens(lit):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    dark = [rgb('27304f'), rgb('3a4a78'), rgb('55699c'), rgb('7d93c4')]
    bright = [rgb('8fb4ff'), rgb('c6dcff'), rgb('eef6ff'), rgb('ffffff')]
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5) / 10.6
            facet = ((x + y) // 3 + (x - y) // 3) % 2
            v = max(0.0, min(1.0, 1.0 - d + (0.12 if facet else -0.05)))
            c = ramp(bright if lit else dark, v)
            px[x, y] = (c[0], c[1], c[2], 235 if lit else 170)
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            c = px[x, y]
            px[x, y] = (c[0] // 2, c[1] // 2, c[2] // 2 + 20, 255)
    return img
BLOCKS['lighthouse_lamp'] = lens(False); BLOCKS['lighthouse_lamp_lit'] = lens(True)

# ---- the whispering shelf: sleep wood, books in the colours of dreams, and letters of light that have come loose from them
def shelf():
    img = PLANKS.copy()
    px = img.load()
    rnd = random.Random(23)
    spines = [rgb('4a3f8f'), rgb('6d5bc0'), rgb('2f6f8a'), rgb('8a4a7a'), rgb('3b3360'), rgb('56a6b8'), rgb('c9a227')]
    for row, (y0, y1) in enumerate(((1, 7), (9, 15))):
        for y in range(y0, y1):
            for x in range(1, 15):
                px[x, y] = rgb('120e1e')
        x = 1
        while x < 15:
            wide = rnd.choice((1, 2, 2, 3)) if x < 13 else 15 - x
            wide = min(wide, 15 - x)
            tall = rnd.choice((4, 5, 5, 6))
            c = rnd.choice(spines)
            for bx in range(x, x + wide):
                for y in range(y1 - tall, y1):
                    shade = 0.25 if bx == x + wide - 1 and wide > 1 else 0.0
                    px[bx, y] = mix(c, rgb('0b0814'), shade)
            if wide >= 2:
                px[x, y1 - tall + 1] = mix(c, rgb('ffffff'), 0.45)
                px[x + wide - 1 if wide > 2 else x, y1 - 2] = rgb('ffe08a')
            x += wide
    for _ in range(7):
        x, y = rnd.randrange(1, 15), rnd.randrange(1, 15)
        px[x, y] = rnd.choice((rgb('eaf4ff'), rgb('bfe0ff'), rgb('fff3c0')))
    return img
BLOCKS['whispering_shelf'] = shelf()

# ---- mirror water: dark and still, with the land of the waking world lying far down in it and the stars on top
def mirror():
    n = noise_grid(16, 16, 77, scale=4)
    m = noise_grid(16, 16, 78, scale=8)
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    deep = [rgb('0c1230'), rgb('14204a'), rgb('1d3566'), rgb('2b5a78'), rgb('3f7a6e')]
    for y in range(16):
        for x in range(16):
            v = quantize(n[y][x] * 0.75 + m[y][x] * 0.25, 6)
            c = ramp(deep, v)
            px[x, y] = (c[0], c[1], c[2], 215)
    rnd = random.Random(79)
    for _ in range(6):
        x, y = rnd.randrange(16), rnd.randrange(16)
        px[x, y] = (232, 244, 255, 240)
    for _ in range(5):
        x, y = rnd.randrange(16), rnd.randrange(16)
        px[x, y] = (150, 180, 230, 225)
    return img
BLOCKS['mirror_water'] = mirror()

# ---- the heaps of the lost
def cloth(seed, colors, empty):
    n = noise_grid(16, 16, seed, scale=4)
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            band = colors[(x // 4 + y // 5 + (1 if n[y][x] > 0.55 else 0)) % len(colors)]
            c = mix(band, rgb('0e0b18'), 0.12 + (1.0 - quantize(n[y][x], 5)) * 0.3)
            if (x + y * 3) % 7 == 0:
                c = mix(c, rgb('000000'), 0.25)
            px[x, y] = mix(c, rgb('17132a'), 0.45) if empty else c
    if not empty:
        for _ in range(4):
            px[rnd.randrange(16), rnd.randrange(16)] = rgb('ffe9a8')
    return img
def crate(empty):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    wood = [rgb('5a4634'), rgb('6e5740'), rgb('82684c'), rgb('93785a')]
    n = noise_grid(16, 16, 31, scale=8)
    for y in range(16):
        for x in range(16):
            c = ramp(wood, quantize(n[y][x], 4))
            if y % 5 == 4 or x in (0, 15) or y in (0, 15):
                c = mix(c, rgb('1c140f'), 0.55)
            if abs(x - y) <= 0 or abs(x - (15 - y)) <= 0:
                c = mix(c, rgb('2a1e16'), 0.4)
            px[x, y] = mix(c, rgb('17132a'), 0.5) if empty else c
    if empty:
        for y in range(4, 12):
            for x in range(4, 12):
                px[x, y] = rgb('0d0a16')
    else:
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            px[x, y] = rgb('c9c2b0')
    return img
def pots(empty):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    clay = [rgb('6b3f33'), rgb('8a5642'), rgb('a46d52'), rgb('bb8466')]
    glaze = rgb('3f8fa6')
    n = noise_grid(16, 16, 41, scale=4)
    for y in range(16):
        for x in range(16):
            c = ramp(clay, quantize(n[y][x] * 0.6 + (x % 5) / 8.0, 4))
            if y % 6 == 2:
                c = mix(c, glaze, 0.75)
            if x % 5 == 4:
                c = mix(c, rgb('1c0f0c'), 0.4)
            px[x, y] = mix(c, rgb('17132a'), 0.5) if empty else c
    if empty:
        for cx, cy in ((4, 4), (11, 5), (8, 12)):
            for dy in (-1, 0, 1):
                for dx in (-1, 0, 1):
                    px[cx + dx, cy + dy] = rgb('0d0a16')
    return img
def trunk(empty):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    hide = [rgb('3d2d4f'), rgb('4f3a66'), rgb('63497f'), rgb('775a96')]
    n = noise_grid(16, 16, 51, scale=4)
    for y in range(16):
        for x in range(16):
            c = ramp(hide, quantize(n[y][x], 4))
            if x in (3, 12) or y in (0, 15):
                c = rgb('b08d3a') if not empty else rgb('6a5730')
            if y == 7:
                c = mix(c, rgb('0e0b18'), 0.6)
            px[x, y] = mix(c, rgb('17132a'), 0.45) if empty else c
    for y in range(4, 8):
        for x in (7, 8):
            px[x, y] = rgb('ffe08a') if not empty else rgb('1a1326')
    return img
BLOCKS['lost_rags'] = cloth(61, [rgb('7a4a6e'), rgb('3f6f8a'), rgb('8a7a4a'), rgb('5a5f8f')], False)
BLOCKS['lost_rags_empty'] = cloth(61, [rgb('7a4a6e'), rgb('3f6f8a'), rgb('8a7a4a'), rgb('5a5f8f')], True)
BLOCKS['lost_crate'] = crate(False); BLOCKS['lost_crate_empty'] = crate(True)
BLOCKS['lost_pots'] = pots(False); BLOCKS['lost_pots_empty'] = pots(True)
BLOCKS['lost_trunk'] = trunk(False); BLOCKS['lost_trunk_empty'] = trunk(True)

# ---- the trader of the lost: the Sandman's cut, in the grey-green of things long under water, with weed and shell on him
def trader():
    img = load('entity/sandman.png')
    px = img.load()
    rnd = random.Random(91)
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            h, s, v = colorsys.rgb_to_hsv(r / 255.0, g / 255.0, b / 255.0)
            bright = v > 0.85 and s < 0.35
            h2 = 0.46 + (h - 0.5) * 0.12
            s2 = min(1.0, s * 0.45 + 0.12)
            v2 = v * (0.95 if bright else 0.78)
            nr, ng, nb = colorsys.hsv_to_rgb(h2 % 1.0, s2, v2)
            c = (int(nr * 255), int(ng * 255), int(nb * 255), a)
            roll = rnd.random()
            if roll < 0.035:
                c = mix(c, rgb('2f6b4a'), 0.7)
            elif roll < 0.05:
                c = mix(c, rgb('e6dcc6'), 0.75)
            px[x, y] = c
    return img
MISC['entity/lost_trader'] = trader()

# ---- a whale far off, for the sky of a migration: only its shape
def far_whale():
    w, h = 64, 32
    img = Image.new('RGBA', (w, h), T)
    px = img.load()
    for y in range(h):
        for x in range(w):
            u, v = x / (w - 1.0), y / (h - 1.0)
            body = ((u - 0.42) / 0.36) ** 2 + ((v - 0.56) / (0.2 + 0.06 * math.sin(u * 3.0))) ** 2 <= 1.0
            tail = 0.74 <= u <= 0.97 and abs(v - (0.5 - (u - 0.74) * 0.5)) <= 0.07 * (1.0 - (u - 0.74) / 0.3) + 0.02
            fluke = u >= 0.9 and abs(v - 0.4) <= (u - 0.9) * 2.4 + 0.01
            fin = 0.3 <= u <= 0.5 and 0.7 <= v <= 0.7 + (u - 0.3) * 0.9 and v <= 0.92
            island = 0.28 <= u <= 0.58 and 0.3 <= v <= 0.42 and (v >= 0.36 or (int(u * 40) % 3 == 0))
            if body or tail or fluke or fin or island:
                px[x, y] = (255, 255, 255, 255)
    # soften the rim by one step
    out = img.copy()
    opx = out.load()
    for y in range(1, h - 1):
        for x in range(1, w - 1):
            if px[x, y][3] == 0 and any(px[x + dx, y + dy][3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                opx[x, y] = (255, 255, 255, 90)
    return out
MISC['environment/far_whale'] = far_whale()

for name, img in BLOCKS.items():
    save(img, f'block/{name}.png')
for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet(list(BLOCKS.values()), cols=7, scale=10).save(os.path.join(out, 'sheet5g.png'))
sheet([MISC['entity/lost_trader'], MISC['environment/far_whale']], cols=2, scale=5).save(os.path.join(out, 'sheet5g_entities.png'))
print('textures 5g:', len(BLOCKS) + len(MISC))
