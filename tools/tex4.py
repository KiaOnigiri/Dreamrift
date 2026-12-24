#!/usr/bin/env python3
"""The textures of the fourth stage: the things of midnight, the blocks of the Black Crypt, the Sandman, the guard and the Night Terror."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, surface, box_uv, sheet, rgb, OUT

T = (0, 0, 0, 0)
ITEMS, BLOCKS, MISC = {}, {}, {}

def draw(rows, pal):
    rows = [r for r in rows.strip('\n').split('\n')]
    img = Image.new('RGBA', (len(rows[0]), len(rows)), T)
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                px[x, y] = rgb(pal[ch])
    return img

DARK = {'k': '0b0812', 'd': '1c1630', 'v': '33285a', 'p': '5a4496', 'l': '8f78d0', 'r': 'b3122a', 'R': 'ff4a3a', 'o': 'ff9a4a', 'g': 'c9a227', 'G': 'ffe08a', 'w': 'e8e2f0', 'b': 'a89fb8', 's': '6f6880',
        'i': '3b3f52', 'I': '596078', 'y': 'fff2b0', 'n': '241c3e', 't': 'c7b08a', 'T': '8f7a55'}

ITEMS['nightmare_sting'] = draw('''
................
.............kk.
............kRrk
...........kRrk.
..........krrk..
.........kvrk...
........kpvk....
.......kpvdk....
......klpvk.....
.....klpvdk.....
....klpvdk......
...kkpvdk.......
..kvpkddk.......
..kdvvdk........
...kddk.........
....kk..........
''', DARK)
ITEMS['nightmare_trophy'] = draw('''
................
.....k....k.....
....kdk..kdk....
....kvk..kvk....
...kdvdkkdvdk...
...kvpvddvpvk...
..kdvpvvvvpvdk..
..kvpkkvvkkpvk..
..kvkRrkkrRkvk..
..kvpkkvvkkpvk..
..kdvpvdkvpvdk..
...kvvdkkdvvk...
...kdvkwkwkdk...
....kdkwkwkk....
.....kkkkkk.....
................
''', DARK)
ITEMS['crypt_key'] = draw('''
................
.....kkkk.......
....kIIIIk......
...kIkkkkIk.....
...kIkppkIk.....
...kIklpkIk.....
...kIkkkkIk.....
....kIIIIk......
.....kIIk.......
......kIk.......
......kIk.......
......kIk.......
......kIIkk.....
......kIkIk.....
......kIIkk.....
.......kk.......
''', DARK)
ITEMS['midnight_cloak'] = draw('''
................
....kkk..kkk....
...kvvdkkdvvk...
..kvpvdggdvpvk..
..kvvdkGGkdvvk..
.kdvdknkknkdvdk.
.kvdknnnnnnkdvk.
.kvknnlnnnnnkvk.
.kdknnnnnnlnkdk.
.kdknnnnnnnnkdk.
.kdknlnnnnnnkdk.
.kdknnnnnlnnkdk.
.kdknnnnnnnnkdk.
..kkdnndndnnkk..
...kkdkdkdkdk...
....k.k.k.k.k...
''', DARK)
ITEMS['vigil_lantern'] = draw('''
................
.......kk.......
......kggk......
.....kgkkgk.....
.....kgkkgk.....
....kkgggkkk....
...kggggggggk...
...kgkyyyykgk...
...kgyyGGyygk...
...kgyGkkGygk...
...kgyGkkGygk...
...kgyyGGyygk...
...kgkyyyykgk...
...kggggggggk...
....kkkkkkkk....
................
''', DARK)
ITEMS['nightmare_dagger'] = draw('''
................
.............kk.
............kRlk
...........kRlpk
..........kRlpk.
.........kRlpk..
........kRlpk...
.......kRlpk....
...kk.kRlpk.....
...kgkklpk......
....kggkk.......
....kkggk.......
...ktTkgk.......
..ktTk.kk.......
..kTk...........
...k............
''', DARK)

# ---------------------------------------------------------------- blocks
def seal():
    img = surface(16, 16, 41, [rgb('0d0b14'), rgb('17131f'), rgb('211b2c'), rgb('2a2338')], scale=4, steps=4)
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.sqrt(dx * dx + dy * dy)
            if abs(r - 6.2) < 0.55:
                px[x, y] = rgb('5a4496') if (x + y) % 3 else rgb('c9a227')
            # a shut eye in the middle of the ring
            if abs(dy - 0.35 * (1 - (dx / 4.2) ** 2) * 2.2) < 0.55 and abs(dx) <= 4.2:
                px[x, y] = rgb('8f78d0')
            if 1.0 < dy < 3.6 and abs(dx) in (0.5, 2.5) and r < 5:
                px[x, y] = rgb('5a4496')
            if x in (0, 15) or y in (0, 15):
                px[x, y] = rgb('07060c')
    return img
BLOCKS['crypt_seal'] = seal()

def brazier(lit):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    iron = [rgb('15141c'), rgb('24232e'), rgb('34333f'), rgb('4a4958')]
    n = noise_grid(16, 16, 7, scale=3)
    rnd = random.Random(5)
    for y in range(16):
        for x in range(16):
            c = ramp(iron, quantize(n[y][x], 4))
            if y < 5 and x < 10:                                  # the side of the bowl
                c = ramp(iron, 0.9 if y == 0 else 0.25 if y == 4 else quantize(n[y][x] * 0.7 + 0.15, 4))
                if y == 2 and x % 3 == 1:
                    c = rgb('c9a227')
                if lit and y == 0:
                    c = rgb('ff9a4a')
            elif y < 6 and x >= 10:                               # under the bowl
                c = ramp(iron, 0.2)
            elif y >= 8 and x >= 8:                               # the coals
                if lit:
                    c = rnd.choice([rgb('ff7a1a'), rgb('ffb84a'), rgb('ffe08a'), rgb('d1401a'), rgb('7a1f12')])
                else:
                    c = rnd.choice([rgb('1b1a20'), rgb('26252c'), rgb('34323a'), rgb('121116')])
            px[x, y] = c
    return img
BLOCKS['vigil_brazier'] = brazier(False)
BLOCKS['vigil_brazier_lit'] = brazier(True)

def altar_side():
    img = surface(16, 16, 23, [rgb('0e0c15'), rgb('181420'), rgb('221c2d'), rgb('2c2539')], scale=4, steps=4)
    px = img.load()
    for x in range(16):
        px[x, 4] = rgb('3a3050'); px[x, 6] = rgb('07060c'); px[x, 13] = rgb('3a3050'); px[x, 15] = rgb('07060c')
        if x % 4 == 1:
            px[x, 5] = rgb('c9a227')
    for x, ys in ((5, (8, 9, 10, 11)), (7, (8, 10, 11)), (8, (9, 11)), (10, (8, 9, 10, 11)), (6, (8,)), (9, (10,))):
        for y in ys:
            px[x, y] = rgb('8f78d0') if (x + y) % 2 else rgb('5a4496')
    return img
BLOCKS['black_altar'] = altar_side()
def altar_top():
    img = surface(16, 16, 29, [rgb('100e18'), rgb('1a1624'), rgb('241e30')], scale=4, steps=3)
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.sqrt(dx * dx + dy * dy)
            if abs(r - 6.5) < 0.5:
                px[x, y] = rgb('c9a227') if (x * 3 + y) % 4 else rgb('ffe08a')
            if abs(r - 2.0) < 0.5:
                px[x, y] = rgb('5a4496')
            if x in (0, 15) or y in (0, 15):
                px[x, y] = rgb('07060c')
    return img
BLOCKS['black_altar_top'] = altar_top()

def trophy():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    bone = [rgb('6f6880'), rgb('8f88a2'), rgb('b3acc6'), rgb('d6d0e6')]
    stone = [rgb('15131d'), rgb('201c2b'), rgb('2c2639')]
    n = noise_grid(16, 16, 3, scale=3)
    for y in range(16):
        for x in range(16):
            if y < 7:
                c = ramp(bone, quantize(n[y][x] * 0.7 + 0.2, 4))
                if x < 8:
                    if y in (2, 3) and x in (1, 2, 5, 6):
                        c = rgb('0b0812') if not (y == 3 and x in (2, 5)) else rgb('ff4a3a')
                    if y == 4 and x in (3, 4):
                        c = rgb('2a2238')
                    if y == 6 and x % 2 == 1:
                        c = rgb('2a2238')
                px[x, y] = c
            elif y >= 8 and x >= 8:
                px[x, y] = ramp(stone, quantize(n[y][x], 3))
            elif y >= 14 and x < 8:
                px[x, y] = ramp(stone, 0.8 if y == 14 else 0.2)
            elif 10 <= y < 14 and x < 4:
                px[x, y] = ramp(bone, 0.3 + 0.1 * (x % 2))
            elif 10 <= y < 14 and x == 4:
                px[x, y] = ramp(bone, 0.9 - (y - 10) * 0.2)
    return img
BLOCKS['terror_trophy'] = trophy()

# ---------------------------------------------------------------- the Night Terror
BONE = [rgb('4c4660'), rgb('6f6880'), rgb('948da8'), rgb('b9b2cc'), rgb('dcd6ea')]
SHROUD = [rgb('07060c'), rgb('0e0b18'), rgb('171226'), rgb('221a38'), rgb('2f2450')]
def terror():
    img = Image.new('RGBA', (128, 64), T)
    eyes = Image.new('RGBA', (128, 64), T)
    n = noise_grid(128, 64, 31, scale=5)
    ex = eyes.load()
    def bone(ox, oy):
        return lambda f, x, y, w, h: ramp(BONE, quantize(n[(oy + y) % 64][(ox + x) % 128] * 0.75 + (0.2 if f in ('top', 'front') else 0.05), 5))
    def cloth(ox, oy, ragged=False):
        def paint(f, x, y, w, h):
            if ragged and y >= h - 5:
                # the hem is torn: longer threads and gaps
                if (x * 7 + oy) % 4 == 0 and y >= h - 4 or (x * 5 + ox) % 3 == 0 and y >= h - 2 or y == h - 1 and x % 2 == 0:
                    return None
            v = n[(oy + y) % 64][(ox + x * 2) % 128]
            c = ramp(SHROUD, quantize(v * 0.8 + (0.15 if x % 4 == 0 else 0.0), 5))
            if ragged and y < 2:
                c = ramp(SHROUD, 0.9)
            return c
        return paint
    def skull(f, x, y, w, h):
        c = bone(0, 0)(f, x, y, w, h)
        if f == 'front':
            if y in (3, 4, 5) and x in (1, 2, 5, 6):
                c = rgb('05040a')
                if y == 4 and x in (2, 5):
                    ex[8 + x, 8 + y] = rgb('ff4a3a')
                if y in (3, 5) and x in (2, 5):
                    ex[8 + x, 8 + y] = rgb('b3122a', 200)
            if y in (6, 7) and x in (3, 4):
                c = rgb('1a1526')
            if y == 9 and x % 2 == 0:
                c = rgb('2a2338')
            if y == 0:
                c = ramp(BONE, 0.35)
        elif f in ('left', 'right') and y in (4, 5) and x in (5, 6):
            c = rgb('2a2338')
        elif f == 'top' and (x in (0, 7) or y in (0, 7)):
            c = ramp(BONE, 0.3)
        return c
    box_uv(img, 0, 0, 8, 10, 8, skull)
    box_uv(img, 32, 0, 6, 2, 7, lambda f, x, y, w, h: rgb('2a2338') if f == 'front' and x % 2 == 0 and y == 0 else bone(32, 0)(f, x, y, w, h))
    box_uv(img, 64, 0, 1, 6, 1, lambda f, x, y, w, h: ramp(BONE, 1.0 - y * 0.14))
    def shoulders(f, x, y, w, h):
        c = cloth(0, 18)(f, x, y, w, h)
        if f in ('front', 'back') and y == h - 1:
            c = ramp(SHROUD, 0.95)
        if f == 'front' and y == 1 and x in (2, 13):
            c = rgb('c9a227')
        return c
    box_uv(img, 0, 18, 16, 5, 6, shoulders)
    def ribs(f, x, y, w, h):
        c = ramp(SHROUD, 0.1 + 0.1 * ((x + y) % 2))
        if f in ('front', 'back'):
            if x in (4, 5):
                c = ramp(BONE, 0.55 if x == 4 else 0.4)                       # the spine through the cage
            elif y % 2 == 0 and y < 8:
                c = ramp(BONE, 0.75 - abs(x - 4.5) * 0.09)
            if f == 'front' and y in (3, 5) and x in (4, 5):
                ex[5 + x, 34 + y] = rgb('b3122a', 150)
        elif y % 2 == 0 and y < 8:
            c = ramp(BONE, 0.35)
        return c
    box_uv(img, 0, 29, 10, 9, 5, ribs)
    box_uv(img, 30, 29, 3, 8, 3, lambda f, x, y, w, h: ramp(BONE, 0.55 - (y % 2) * 0.2 - (0.15 if x != 1 else 0)))
    box_uv(img, 44, 18, 4, 16, 1, cloth(44, 18, True))
    box_uv(img, 54, 18, 4, 16, 1, cloth(54, 18, True))
    def arm(f, x, y, w, h):
        return ramp(SHROUD, 0.75) if y < 3 else ramp(BONE, 0.45 - (0.18 if x != 1 else 0) + (0.1 if y % 4 == 0 else 0))
    box_uv(img, 0, 43, 3, 14, 3, arm)
    box_uv(img, 12, 43, 2, 13, 2, lambda f, x, y, w, h: ramp(BONE, 0.5 - x * 0.12 + (0.12 if y in (0, 12) else 0)))
    box_uv(img, 20, 43, 1, 4, 1, lambda f, x, y, w, h: ramp(BONE, 0.95 - y * 0.12) if y < 3 else rgb('1a1526'))
    box_uv(img, 28, 43, 2, 9, 2, lambda f, x, y, w, h: ramp(BONE, 0.4 - x * 0.1) if y < 7 else ramp(BONE, 0.8))
    return img, eyes
nt, nt_eyes = terror()
MISC['entity/night_terror'] = nt
MISC['entity/night_terror_eyes'] = nt_eyes
def shadow_of(img):
    out = Image.new('RGBA', img.size, T)
    a, b = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, bl, al = a[x, y]
            if al:
                v = (r + g + bl) / 3 / 255
                b[x, y] = (int(10 + v * 34), int(6 + v * 20), int(18 + v * 52), 235)
    return out
MISC['entity/terror_shadow'] = shadow_of(nt)

# ---------------------------------------------------------------- the Sandman
def sandman():
    img = Image.new('RGBA', (64, 64), T)
    coat = [rgb('1e1a3c'), rgb('2b2556'), rgb('3b3470'), rgb('4d458c')]
    skin = [rgb('b98d6a'), rgb('d3a982'), rgb('e8c7a0')]
    sack = [rgb('7a6540'), rgb('96805a'), rgb('b39c74'), rgb('cdb88e')]
    n = noise_grid(64, 64, 12, scale=4)
    def cloth(ox, oy):
        return lambda f, x, y, w, h: ramp(coat, quantize(n[(oy + y) % 64][(ox + x) % 64] * 0.8 + 0.1, 4))
    def head(f, x, y, w, h):
        if f == 'front':
            if y >= 5:
                return rgb('efeae0') if (x + y) % 3 else rgb('d6d0c4')            # the beard
            if y == 3 and x in (2, 5):
                return rgb('2a1f3a')
            if y == 2 and x in (1, 2, 5, 6):
                return rgb('efeae0')                                               # white brows
            if y == 4 and x in (3, 4):
                return ramp(skin, 0.1)
            return ramp(skin, quantize(n[y][x] * 0.6 + 0.3, 3))
        if f == 'top':
            return ramp(coat, 0.3)
        return rgb('e2dccf') if y >= 4 else ramp(skin, 0.3)
    box_uv(img, 0, 0, 8, 8, 8, head)
    def brim(f, x, y, w, h):
        c = ramp(coat, quantize(n[y % 64][(x + 20) % 64] * 0.7 + 0.2, 4))
        if f == 'top' and (x * 7 + y * 13) % 23 == 0:
            c = rgb('ffe08a')
        if f == 'top' and (x in (0, w - 1) or y in (0, h - 1)):
            c = ramp(coat, 0.05)
        return c
    box_uv(img, 0, 16, 14, 1, 14, brim)
    box_uv(img, 32, 0, 6, 4, 6, lambda f, x, y, w, h: rgb('c9a227') if y == h - 1 and f != 'top' else cloth(32, 0)(f, x, y, w, h))
    box_uv(img, 0, 31, 4, 3, 4, lambda f, x, y, w, h: rgb('ffe08a') if f == 'top' and x in (1, 2) and y in (1, 2) else cloth(0, 31)(f, x, y, w, h))
    box_uv(img, 16, 31, 6, 4, 1, lambda f, x, y, w, h: None if y == 3 and x in (0, 5) else (rgb('efeae0') if (x + y) % 2 else rgb('d6d0c4')))
    def body(f, x, y, w, h):
        c = cloth(38, 31)(f, x, y, w, h)
        if f == 'front':
            if x in (3, 4) and y % 3 == 1:
                c = rgb('c9a227')
            if y >= 9 and x in (1, 2) and y <= 11:
                c = rgb('6a3f7a')                                                  # a patch
        if y == h - 1:
            c = ramp(coat, 0.0)
        return c
    box_uv(img, 38, 31, 8, 13, 5, body)
    def bag(f, x, y, w, h):
        c = ramp(sack, quantize(n[(40 + y) % 64][x % 64] * 0.8 + 0.1, 4))
        if (x + y * 2) % 5 == 0:
            c = ramp(sack, 0.15)
        if f == 'back' and 3 <= x <= 5 and 4 <= y <= 6:
            c = rgb('6a3f7a') if (x + y) % 2 else rgb('8a5a9a')
        if y == 0:
            c = rgb('5a4a2c')
        return c
    box_uv(img, 0, 40, 9, 10, 6, bag)
    box_uv(img, 30, 49, 3, 11, 3, lambda f, x, y, w, h: ramp(skin, 0.5) if y >= 9 else (rgb('c9a227') if y == 8 else cloth(30, 49)(f, x, y, w, h)))
    box_uv(img, 42, 49, 3, 9, 3, lambda f, x, y, w, h: rgb('2a2030') if y >= 6 else ramp([rgb('3a3048'), rgb('4a405a')], (x + y) % 2))
    return img
MISC['entity/sandman'] = sandman()

# ---------------------------------------------------------------- the guard of the crypt
def guard():
    img = Image.new('RGBA', (64, 64), T)
    plate = [rgb('0c0b12'), rgb('17161f'), rgb('24232e'), rgb('34333f'), rgb('4a4958')]
    n = noise_grid(64, 64, 8, scale=4)
    def metal(ox, oy):
        def paint(f, x, y, w, h):
            c = ramp(plate, quantize(n[(oy + y) % 64][(ox + x) % 64] * 0.7 + 0.1, 5))
            if x in (0, w - 1) or y in (0, h - 1):
                c = ramp(plate, 0.0)
            return c
        return paint
    def helm(f, x, y, w, h):
        c = metal(0, 0)(f, x, y, w, h)
        if f == 'front':
            if y == 3 and 1 <= x <= 6:
                c = rgb('05040a')
                if x in (2, 5):
                    c = rgb('8f78d0')                                             # what looks out of the slit
            if x in (3, 4) and y >= 4:
                c = ramp(plate, 0.9 if x == 3 else 0.6)
            if y >= 5 and x in (1, 6):
                c = rgb('05040a')
        if f == 'top' and x in (3, 4):
            c = rgb('5a4496')                                                     # the crest
        return c
    box_uv(img, 0, 0, 8, 8, 8, helm)
    def chest(f, x, y, w, h):
        c = metal(16, 16)(f, x, y, w, h)
        if f == 'front':
            dx, dy = x - 3.5, y - 4.0
            if abs(math.sqrt(dx * dx + dy * dy) - 2.4) < 0.5:
                c = rgb('5a4496')
            if abs(dy) < 0.6 and abs(dx) < 1.8:
                c = rgb('8f78d0')
            if y == 9:
                c = rgb('c9a227') if x % 2 else rgb('8a6a14')
        return c
    box_uv(img, 16, 16, 8, 12, 4, chest)
    def limb(ox, oy):
        def paint(f, x, y, w, h):
            c = metal(ox, oy)(f, x, y, w, h)
            if y in (3, 8):
                c = ramp(plate, 0.95)
            if y == 4 or y == 9:
                c = ramp(plate, 0.0)
            return c
        return paint
    box_uv(img, 40, 16, 4, 12, 4, limb(40, 16))
    box_uv(img, 32, 48, 4, 12, 4, limb(32, 48))
    box_uv(img, 0, 16, 4, 12, 4, limb(0, 16))
    box_uv(img, 16, 48, 4, 12, 4, limb(16, 48))
    return img
MISC['entity/crypt_guard'] = guard()

# ---------------------------------------------------------------- the cloak as it is worn
def cloak_worn():
    img = Image.new('RGBA', (64, 32), T)
    night = [rgb('0e0b1c'), rgb('17122c'), rgb('221a40'), rgb('2f2458')]
    n = noise_grid(64, 32, 19, scale=4)
    def cloth(ox, oy):
        def paint(f, x, y, w, h):
            c = ramp(night, quantize(n[(oy + y) % 32][(ox + x) % 64] * 0.8 + 0.1, 4))
            if (x * 5 + y * 11 + ox) % 29 == 0:
                c = rgb('b9a2e8')
            return c
        return paint
    def body(f, x, y, w, h):
        c = cloth(16, 16)(f, x, y, w, h)
        if f == 'front':
            if y <= 1 and x in (3, 4):
                c = rgb('ffe08a') if y == 0 else rgb('c9a227')
            if 2 <= y and x in (3, 4):
                return None                                                       # open down the front
        return c
    box_uv(img, 16, 16, 8, 12, 4, body)
    box_uv(img, 40, 16, 4, 12, 4, lambda f, x, y, w, h: cloth(40, 16)(f, x, y, w, h) if y < 7 and f != 'bottom' else None)
    return img

for name, img in ITEMS.items():
    save(img, f'item/{name}.png')
for name, img in BLOCKS.items():
    save(img, f'block/{name}.png')
for name, img in MISC.items():
    save(img, f'{name}.png')
armor = os.path.join(OUT, '..', '..', 'minecraft', 'textures', 'models', 'armor')
os.makedirs(armor, exist_ok=True)
cloak_worn().save(os.path.join(armor, 'dreamrift_midnight_layer_1.png'))
Image.new('RGBA', (64, 32), T).save(os.path.join(armor, 'dreamrift_midnight_layer_2.png'))
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build')
os.makedirs(out, exist_ok=True)
sheet(list(ITEMS.values()) + list(BLOCKS.values()), cols=6, scale=10).save(os.path.join(out, 'sheet4.png'))
sheet([nt, MISC['entity/terror_shadow'], MISC['entity/sandman'], MISC['entity/crypt_guard']], cols=2, scale=4).save(os.path.join(out, 'sheet4_entities.png'))
print('stage 4 textures written:', len(ITEMS) + len(BLOCKS) + len(MISC) + 2)
