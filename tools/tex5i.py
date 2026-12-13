#!/usr/bin/env python3
"""The textures of another's memory and of the end of the story of the First Dreamer."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb, box_uv, OUT

T = (0, 0, 0, 0)
BLOCKS, MISC = {}, {}
def load(path):
    return Image.open(os.path.join(OUT, path)).convert('RGBA')

THREAD = [rgb('4a3a78'), rgb('6f58a8'), rgb('9a86d8'), rgb('c9bcf4'), rgb('f1ecff')]
GOLD = [rgb('7a5a1c'), rgb('b88a2c'), rgb('e8c45a'), rgb('fff0b0')]

# ---- a seam drawn tight: cloth woven of thread, three patches of it sewn to one another with gold stitches
def seam():
    n = noise_grid(16, 16, 401, scale=4)
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    patches = ([rgb('3b2f66'), rgb('54458c'), rgb('7260b0'), rgb('9484cf')],
               [rgb('2f4466'), rgb('43608c'), rgb('5f82b0'), rgb('86a8d2')],
               [rgb('5a3566'), rgb('7b4a8a'), rgb('9d68ad'), rgb('bf8fce')])
    def patch(x, y):
        # a seam running down at x = 6 with a jog, and one across at y = 10 on the right of it
        left = x < (6 if y < 8 else 5)
        return 0 if left else (1 if y < 10 else 2)
    for y in range(16):
        for x in range(16):
            p = patch(x, y)
            weave = 0.18 if (x + y * (1 if p != 1 else -1)) % 4 == 0 else -0.08 if (x + y) % 2 == 0 else 0.0
            px[x, y] = ramp(patches[p], quantize(n[y][x] * 0.55 + 0.3 + weave, 5))
    # the stitches: short gold dashes across each seam
    for y in range(16):
        edge = 6 if y < 8 else 5
        if y % 3 != 2:
            px[edge - 1, y] = ramp(GOLD, 0.55 if y % 3 == 0 else 0.85)
            px[edge, y] = ramp(GOLD, 0.85 if y % 3 == 0 else 0.55)
        else:
            px[edge - 1, y] = mix(px[edge - 1, y], rgb('15102a'), 0.45)
            px[edge, y] = mix(px[edge, y], rgb('15102a'), 0.45)
    for x in range(6, 16):
        if x % 3 != 1:
            px[x, 9] = ramp(GOLD, 0.6 if x % 3 == 0 else 0.9)
            px[x, 10] = ramp(GOLD, 0.9 if x % 3 == 0 else 0.6)
        else:
            px[x, 9] = mix(px[x, 9], rgb('15102a'), 0.45)
            px[x, 10] = mix(px[x, 10], rgb('15102a'), 0.45)
    # a glint of light caught in the weave
    for x, y in ((2, 3), (11, 4), (13, 13), (3, 12)):
        px[x, y] = mix(px[x, y], rgb('f1ecff'), 0.6)
    return img
BLOCKS['memory_seam'] = seam()

# ---- a seam undone: loose threads hanging. Each column of the picture is one thread, drawn top to bottom
def threads():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    rnd = random.Random(409)
    for x in range(16):
        gold = x % 4 == 2
        colours = GOLD if gold else THREAD
        for y in range(16):
            v = 0.45 + 0.35 * math.sin(y * 0.9 + x * 1.7) + (0.2 if rnd.random() < 0.15 else 0.0)
            c = ramp(colours, max(0.0, min(1.0, v)))
            # a knot here and there shows brighter; here and there the thread thins to nothing for a pixel
            alpha = 255 if rnd.random() > 0.08 else 120
            px[x, y] = (c[0], c[1], c[2], alpha)
    return img
BLOCKS['memory_thread'] = threads()

# ---- the knot in the middle of the maze. Its plinth: dark stone with a band of stitches
def heart_base():
    img = load('block/dreamstone.png')
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = mix(px[x, y], rgb('1a1430'), 0.35)
    for x in range(16):
        px[x, 12] = mix(px[x, 12], rgb('0c0918'), 0.5)
        if x % 3 != 1:
            px[x, 13] = ramp(GOLD, 0.5 + 0.3 * (x % 2))
    return img
# the ball of thread itself: strands wound across one another, lit from within
def heart_knot(seed, twist):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    n = noise_grid(16, 16, seed, scale=4)
    for y in range(16):
        for x in range(16):
            a = (x * twist + y * (2 - twist) * 1.3) % 5.0
            b = (x * (2 - twist) * 1.1 - y * twist + 40) % 6.0
            strand = a < 1.6 or b < 1.4
            v = n[y][x] * 0.35 + (0.55 if strand else 0.15) + (0.2 if a < 0.8 and b < 0.7 else 0.0)
            c = ramp(THREAD, quantize(max(0.0, min(1.0, v)), 6))
            if (x * 7 + y * 3 + seed) % 23 == 0:
                c = ramp(GOLD, 0.9)
            elif strand and (x + y * 2 + seed) % 11 == 0:
                c = mix(c, rgb('fff0b0'), 0.55)
            px[x, y] = c
    return img
BLOCKS['memory_heart_base'] = heart_base()
BLOCKS['memory_heart_knot'] = heart_knot(419, 1.0)
BLOCKS['memory_heart_top'] = heart_knot(421, 0.6)

# ---- the reading stand of the last pier: pale sleep wood, and an open book that is all written through
def stand_wood():
    img = load('block/sleep_planks.png')
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = mix(px[x, y], rgb('efe8ff'), 0.22)
    for i in range(16):
        px[i, 0] = mix(px[i, 0], rgb('2a2248'), 0.4)
        px[i, 15] = mix(px[i, 15], rgb('2a2248'), 0.4)
    return img
def stand_book():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    rnd = random.Random(431)
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            page = rgb('f4ecd6') if not edge else rgb('5a3f86')
            if not edge and x in (7, 8):
                page = rgb('cbbf9e')
            px[x, y] = page
    for y in range(2, 14, 2):
        for half in (range(2, 7), range(9, 14)):
            for x in half:
                if rnd.random() < 0.78:
                    px[x, y] = mix(rgb('3a2a5a'), rgb('f4ecd6'), 0.15 if rnd.random() < 0.7 else 0.5)
    # the ribbon, and one line in gold where the last page ends
    for y in range(8, 15):
        px[11, y] = rgb('b8404c')
    for x in range(9, 13):
        px[x, 12] = ramp(GOLD, 0.8)
    return img
BLOCKS['first_lectern'] = stand_wood()
BLOCKS['first_lectern_book'] = stand_book()

# ---- the first dream: a small light in a cup of old gold
def keep_base():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    n = noise_grid(16, 16, 433, scale=4)
    for y in range(16):
        for x in range(16):
            px[x, y] = ramp(GOLD, quantize(n[y][x] * 0.6 + 0.2 + (0.15 if (x + y) % 5 == 0 else 0.0), 4))
    for i in range(16):
        px[i, 0] = mix(px[i, 0], rgb('fff0b0'), 0.4)
        px[i, 15] = mix(px[i, 15], rgb('3a2a10'), 0.5)
    return img
def keep_orb(core):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5) / 8.0
            if core:
                c = mix(rgb('fffdf0'), rgb('ffe9a0'), min(1.0, d * 1.2))
                px[x, y] = (c[0], c[1], c[2], 255)
            else:
                c = mix(rgb('fff6d0'), rgb('b9a9ff'), min(1.0, d * 1.1))
                glint = (x, y) in ((4, 4), (5, 3), (4, 5))
                px[x, y] = (255, 255, 255, 230) if glint else (c[0], c[1], c[2], int(70 + 110 * min(1.0, d) ** 2))
    return img
BLOCKS['first_dream_base'] = keep_base()
BLOCKS['first_dream_orb'] = keep_orb(False)
BLOCKS['first_dream_core'] = keep_orb(True)
def keep_icon():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    # the cup
    for y in range(11, 15):
        for x in range(4, 12):
            if abs(x - 7.5) <= 4.2 - (y - 11) * 0.8:
                px[x, y] = ramp(GOLD, 0.25 + 0.2 * ((x + y) % 3))
    for x in range(4, 12):
        px[x, 11] = ramp(GOLD, 0.95 if x in (5, 6) else 0.7)
    # the light over it, and its halo
    for y in range(0, 12):
        for x in range(1, 15):
            d = math.hypot(x - 7.5, y - 6.0)
            if d <= 3.3:
                c = mix(rgb('fffdf0'), rgb('ffe08a'), min(1.0, d / 3.3))
                px[x, y] = (c[0], c[1], c[2], 255)
            elif d <= 5.2 and px[x, y][3] == 0:
                c = mix(rgb('ffe9a0'), rgb('b9a9ff'), (d - 3.3) / 1.9)
                px[x, y] = (c[0], c[1], c[2], int(150 - 110 * (d - 3.3) / 1.9))
    px[6, 4] = (255, 255, 255, 255)
    px[6, 5] = (255, 255, 255, 255)
    px[5, 5] = (255, 255, 255, 255)
    return img
MISC['item/first_dream'] = keep_icon()

# ---- the First Dreamer: an old man who has waited long. A pale robe with a hem of gold stitches, white hair and a long beard
def sleeper():
    img = Image.new('RGBA', (64, 64), T)
    robe = [rgb('8f86b0'), rgb('aba3c8'), rgb('c6c0de'), rgb('e2def2')]
    skin = [rgb('b9a492'), rgb('cdb9a6'), rgb('dfccba')]
    hair = [rgb('b8b6c8'), rgb('d6d4e2'), rgb('f2f1f8')]
    n = noise_grid(64, 64, 439, scale=4)
    def cloth(ox, oy, hem=False, cuff=False):
        def paint(face, x, y, w, h):
            fold = 0.14 if x % 3 == 1 else -0.06 if x % 3 == 2 else 0.0
            c = ramp(robe, quantize(n[(oy + y) % 64][(ox + x * 2) % 64] * 0.6 + 0.3 + fold, 5))
            if hem and y >= h - 2 and face not in ('top', 'bottom'):
                return ramp(GOLD, 0.8) if y == h - 2 and x % 2 == 0 else mix(c, rgb('5a4a88'), 0.35)
            if cuff and y >= h - 3 and face not in ('top', 'bottom'):
                return ramp(skin, 0.55 + 0.2 * (x % 2)) if y >= h - 2 else ramp(GOLD, 0.7)
            return c
        return paint
    def head(face, x, y, w, h):
        if face == 'front':
            if y <= 1:
                return ramp(hair, 0.5 + 0.25 * (x % 2))
            if x in (0, 7) and y <= 4:
                return ramp(hair, 0.4 + 0.2 * (y % 2))
            if y == 3 and x in (1, 2, 5, 6):
                return ramp(hair, 0.95)                                 # white brows
            if y == 4 and x in (1, 2, 5, 6):
                return rgb('eef0f6') if x in (1, 6) else rgb('5a6a8a')   # the eyes: pale, and open
            if y == 5 and x in (3, 4):
                return ramp(skin, 0.15)                                 # the nose
            if y >= 6:
                return ramp(hair, 0.45 + 0.3 * ((x + y) % 2)) if not (y == 6 and x in (3, 4)) else rgb('8a6f66')   # the beard, the mouth in it
            return ramp(skin, quantize(n[y][x] * 0.7 + 0.2, 3))
        if face == 'bottom':
            return ramp(hair, 0.5 + 0.25 * ((x + y) % 2))
        return ramp(hair, quantize(n[y + 8][x + 8] * 0.6 + 0.3 + (0.12 if x % 2 == 0 else 0.0), 4))
    box_uv(img, 0, 0, 8, 8, 8, head)
    def body(face, x, y, w, h):
        c = cloth(16, 16)(face, x, y, w, h)
        if face == 'front':
            # the beard lies on the chest, narrowing
            half = 3 - y // 2
            if y <= 5 and abs(x - 3.5) <= half + 0.5:
                return ramp(hair, 0.4 + 0.3 * ((x + y) % 2))
            if y == 8:
                return ramp(GOLD, 0.55 + 0.3 * (x % 2))                 # a cord about the waist
        return c
    box_uv(img, 16, 16, 8, 12, 4, body)
    box_uv(img, 40, 16, 4, 12, 4, cloth(40, 16, cuff=True))
    box_uv(img, 32, 48, 4, 12, 4, cloth(32, 48, cuff=True))
    box_uv(img, 0, 16, 4, 12, 4, cloth(0, 16, hem=True))
    box_uv(img, 16, 48, 4, 12, 4, cloth(16, 48, hem=True))
    return img
MISC['entity/first_dreamer'] = sleeper()

for name, img in BLOCKS.items():
    save(img, f'block/{name}.png')
for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet(list(BLOCKS.values()) + list(MISC.values()), cols=6, scale=10).save(os.path.join(out, 'sheet5i.png'))
print('textures 5i:', len(BLOCKS) + len(MISC))
