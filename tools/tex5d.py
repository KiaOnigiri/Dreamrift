#!/usr/bin/env python3
"""The textures of the fifth stage, third part: the things of players' dreams."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, box_uv, sheet, rgb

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

P = {'k': '1a1326', 'd': '2a2338', 'g': 'c9a227', 'G': 'ffe08a', 'y': 'fff6c8', 'p': '5a4496', 'l': '8f78d0', 'L': 'c9b8f4', 'c': '2aa7a7', 'C': '6fe3d8', 'w': 'e8fbff', 's': '6f6880',
     'r': 'b3122a', 'R': 'ff8a7a', 'b': '3a4f96', 'B': '9db7e8', 'o': 'b98a5a', 'O': '94683e', 't': 'e9defa', 'n': '7a4a1e', 'h': 'f3e9cf', 'f': 'd9c9a0'}

ITEMS['dream_key'] = draw('''
................
..........kkk...
.........kGGGk..
........kGgkgGk.
........kGk.kGk.
........kGgkgGk.
.........kGGGk..
........kGgkk...
.......kGgk.....
......kGgk......
.....kGgk.......
....kGgkk.......
...kGgkGk.......
..kGgk.kk.......
...kk...........
................''', P)
ITEMS['dreamer_amulet'] = draw('''
................
....kk....kk....
...kLlk..klLk...
..kLk.kkkk.kLk..
..kl.......klk..
..kL........Lk..
...kl......lk...
....kLkkkkLk....
.....kGGGGk.....
....kGgyygGk....
....kGyCCyGk....
....kGyCCyGk....
....kGgyygGk....
.....kGGGGk.....
......kkkk......
................''', P)
ITEMS['sleep_thread'] = draw('''
................
.......kkk......
.....kkLLLkk....
....kLLtLLLLk...
...kLLtLLlLLLk..
...kLtLLlLLtLk..
..kLLLLlLLtLLLk.
..kLLLlLLtLLlLk.
..kLLlLLtLLlLLk.
..kLlLLtLLlLLLk.
...kLLtLLlLLLk..
...kLtLLlLLLLkk.
....kLLlLLLkkGk.
.....kkLLLk..kGk
.......kkk....kk
................''', P)
ITEMS['viewing_mirror'] = draw('''
................
.....kkkkkk.....
....kGGGGGGk....
...kGgBBwBgGk...
..kGgBBwBBBgGk..
..kGBBwBBBBBGk..
..kGBwBBBBBbGk..
..kGBBBBBBbbGk..
..kGgBBBBbbgGk..
...kGgBBbbgGk...
....kGGGGGGk....
.....kkGGkk.....
......kGgk......
......kGgk......
......kGGk......
.......kk.......''', P)
ITEMS['memory_shard'] = draw('''
................
.......kk.......
......kywk......
......kyGk......
.....kyyGGk.....
.....kywGgk.....
....kyywGGgk....
....kywGGggk....
...kyywGGgggk...
....kyGGgggk....
....kyGGggnk....
.....kGggnk.....
.....kGgnnk.....
......kgnk......
.......kk.......
................''', P)
ITEMS['dream_catcher'] = draw('''
.....kkkkkk.....
...kkOoooOOkk...
..kOoktkktkoOk..
.kOokt.tt.tkoOk.
.kokt.tLLt.tkok.
.kotttLCCLtttok.
.kokt.tLLt.tkok.
.kOokt.tt.tkoOk.
..kOoktkktkoOk..
...kkOoooOOkk...
....kkkkkkkk....
....t..t...t....
...kLk.t..kLk...
...kLk.kLk.kLk..
....k..kLk..k...
........k.......''', P)

def compass(k):
    """The moon compass with its needle at one of sixteen angles: 8 points up, and it goes round with the clock."""
    img = draw('''
................
.....kkkkkk.....
...kkGGGGGGkk...
..kGGddddddGGk..
..kGddddddddGk..
.kGddddddddddGk.
.kGddddddddddGk.
.kGddddddddddGk.
.kGddddddddddGk.
.kGddddddddddGk.
.kGddddddddddGk.
..kGddddddddGk..
..kGGddddddGGk..
...kkGGGGGGkk...
.....kkkkkk.....
................''', P)
    px = img.load()
    a = (k - 8) / 16.0 * 2 * math.pi
    dx, dy = math.sin(a), -math.cos(a)
    for step in range(1, 9):
        t = step / 2.0
        x, y = int(round(7.5 + dx * t)), int(round(7.5 + dy * t))
        if px[x, y][:3] == rgb(P['d'])[:3] or step < 3:
            px[x, y] = rgb(P['w']) if step > 5 else rgb(P['B'])
        xb, yb = int(round(7.5 - dx * t * 0.6)), int(round(7.5 - dy * t * 0.6))
        if px[xb, yb][:3] == rgb(P['d'])[:3]:
            px[xb, yb] = rgb(P['p'])
    for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8)):
        px[x, y] = rgb(P['G'])
    return img
for k in range(16):
    ITEMS[f'moon_compass_{k:02d}'] = compass(k)

def catcher(disturbed):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    hoop = rgb('94683e') if not disturbed else rgb('3a2a24')
    web = rgb('e9defa') if not disturbed else rgb('6f6880')
    bead = rgb('6fe3d8') if not disturbed else rgb('b3122a')
    cx, cy, r = 7.5, 5.5, 5.0
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if abs(d - r) < 0.7:
                px[x, y] = hoop if (x + y) % 3 else mix(hoop, rgb('ffe08a'), 0.4 if not disturbed else 0.0)
            elif d < r - 0.6:
                a = math.atan2(y - cy, x - cx)
                spoke = abs(math.sin(a * 4)) < 0.22
                ring = abs(d - 2.4) < 0.45 or abs(d - 3.9) < 0.3
                if spoke or ring:
                    px[x, y] = web
    for (x, y) in ((7, 5), (8, 5), (7, 6), (8, 6)):
        px[x, y] = bead
    for fx, top, length in ((4, 11, 4), (8, 11, 5), (11, 11, 4)):
        px[fx, top] = web
        for i in range(1, length):
            c = rgb('c9b8f4') if not disturbed else rgb('4a4460')
            px[fx, top + i] = c
            if i > 1 and i < length - 1 and fx - 1 >= 0:
                px[fx - 1, top + i] = mix(c, rgb('ffffff') if not disturbed else rgb('000000'), 0.3)
    return img
BLOCKS['dream_catcher'] = catcher(False)
BLOCKS['dream_catcher_disturbed'] = catcher(True)

def mirror(dream):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    n = noise_grid(16, 16, 401, scale=6)
    for y in range(1, 16):
        for x in range(2, 14):
            frame = x in (2, 3, 12, 13) or y in (1, 2, 14, 15)
            if frame:
                c = ramp([rgb('b9742a'), rgb('e8a93a'), rgb('ffd966')], 0.2 + 0.6 * ((x * 3 + y * 5) % 4) / 3)
                if (x, y) in ((2, 1), (13, 1), (2, 15), (13, 15)):
                    continue
            else:
                glass = [rgb('3a4f96'), rgb('5f7fc4'), rgb('9db7e8'), rgb('dfeaff')] if not dream else [rgb('5a4496'), rgb('8f78d0'), rgb('c9b8f4'), rgb('fff6c8')]
                c = ramp(glass, quantize(0.25 + n[y][x] * 0.5 + (0.25 if x - y in (-2, -1) else 0.0), 5))
            px[x, y] = c
    return img
BLOCKS['watch_mirror'] = mirror(False)
BLOCKS['watch_mirror_dream'] = mirror(True)

def mail(kind):
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    n = noise_grid(16, 16, 409, scale=5)
    wood = [rgb('7a4a1e'), rgb('94683e'), rgb('b98a5a'), rgb('c9a070')]
    cloth = [rgb('3c2f92'), rgb('4b3caa'), rgb('5a4ab8')]
    for y in range(16):
        for x in range(16):
            if kind == 'top':
                c = ramp(cloth, quantize(n[y][x], 3))
                if (x + y) % 5 == 0:
                    c = rgb('ffe08a')
            else:
                c = ramp(wood, quantize(n[y][(x // 3) * 3 % 16] * 0.9, 4))
                if x % 3 == 0:
                    c = rgb('5a3a1c')
                if y in (3, 9):
                    c = rgb('8a8498') if x % 4 else rgb('c9c9d2')          # iron hoops
            px[x, y] = c
    if kind == 'front':
        for x in range(5, 11):
            px[x, 5] = rgb('1a1326'); px[x, 6] = rgb('0d0a14')
        for (x, y) in ((6, 7), (9, 7)):
            px[x, y] = rgb('c9a227')
        # a feather drawn under the slot
        for i, (x, y) in enumerate(((10, 8), (9, 8), (8, 8), (7, 8), (6, 8))):
            px[x, y] = rgb('e9defa')
    return img
BLOCKS['dream_mail_side'] = mail('side')
BLOCKS['dream_mail_front'] = mail('front')
BLOCKS['dream_mail_top'] = mail('top')

def doll():
    """The rag guardian, as a model sheet: head, body, arm, leg, and the sitting leg of the block."""
    img = Image.new('RGBA', (32, 32), T)
    n = noise_grid(32, 32, 419, scale=4)
    LINEN = [rgb('c9b99a'), rgb('dccfb0'), rgb('ece2c8')]
    PATCH = [rgb('5a4ab8'), rgb('8f78d0'), rgb('b3122a'), rgb('2aa7a7')]
    def cloth(u, v, patch=None):
        def paint(f, x, y, w, h):
            c = ramp(LINEN, quantize(n[(v + y) % 32][(u + x) % 32], 3))
            if (x + y) % 4 == 0:
                c = mix(c, rgb('a89468'), 0.35)                              # the weave
            if patch is not None and f == patch[0] and patch[1] <= x <= patch[2] and patch[3] <= y <= patch[4]:
                c = PATCH[patch[5]]
                if x in (patch[1], patch[2]) or y in (patch[3], patch[4]):
                    c = rgb('1a1326') if (x + y) % 2 else c                  # stitches round the patch
            return c
        return paint
    def head(f, x, y, w, h):
        c = cloth(0, 0)(f, x, y, w, h)
        if f == 'front':
            if (x, y) in ((1, 2), (4, 2)):
                c = rgb('1a1326')                                            # button eyes
            if (x, y) in ((1, 1), (4, 1)):
                c = rgb('4a4460')
            if y == 4 and 1 <= x <= 4:
                c = rgb('b3122a') if x % 2 else rgb('7a4a1e')                # a mouth of stitches
        if f == 'top':
            c = mix(rgb('7a4a1e'), rgb('b98a5a'), n[y][x])                   # hair of yarn
        if f in ('left', 'right', 'back') and y < 2:
            c = mix(rgb('7a4a1e'), rgb('b98a5a'), n[y][x])
        return c
    box_uv(img, 0, 0, 6, 6, 6, head)
    box_uv(img, 0, 12, 5, 6, 3, cloth(0, 12, ('front', 1, 3, 2, 4, 0)))
    box_uv(img, 16, 12, 2, 5, 2, cloth(16, 12, ('front', 0, 1, 3, 4, 2)))
    box_uv(img, 24, 12, 2, 4, 2, cloth(24, 12, ('front', 0, 1, 2, 3, 3)))
    box_uv(img, 16, 21, 2, 2, 4, cloth(16, 21, ('top', 0, 1, 0, 1, 1)))
    return img
dl = doll()
MISC['entity/rag_guardian'] = dl
BLOCKS['rag_guardian'] = dl

def shard_sheet():
    """Left half: the splinter. Right half: its glow."""
    img = Image.new('RGBA', (32, 16), T)
    px = img.load()
    for y in range(16):
        half = max(0.0, 3.4 - abs(y - 7.5) * 0.45)
        for x in range(16):
            d = abs(x - 7.5)
            if d <= half:
                t = d / max(half, 0.01)
                c = mix(rgb('ffffff'), rgb('d8d8e8'), t)
                if x < 7.5 and y < 9:
                    c = rgb('ffffff')
                px[x, y] = (c[0], c[1], c[2], 255)
            r = math.hypot(x - 7.5, y - 7.5) / 8.0
            if r < 1.0:
                px[16 + x, y] = (255, 255, 255, int((1.0 - r) ** 2.0 * 200))
    return img
MISC['entity/memory_shard'] = shard_sheet()

def echo():
    """A standing shape with no features: a head, shoulders, and a body that thins out towards the ground."""
    img = Image.new('RGBA', (16, 32), T)
    px = img.load()
    for y in range(32):
        for x in range(16):
            if y < 9:
                d = math.hypot(x - 7.5, y - 4.5) / 4.0
            else:
                width = 5.6 if y < 14 else 5.6 - (y - 14) * 0.13
                d = abs(x - 7.5) / max(width, 0.5)
            if d < 1.0:
                a = (1.0 - d) ** 0.8 * (1.0 if y < 20 else max(0.0, 1.0 - (y - 20) / 13.0))
                px[x, y] = (255, 255, 255, int(a * 235))
    return img
MISC['entity/echo'] = echo()

for name, img in ITEMS.items():
    save(img, f'item/{name}.png')
for name, img in BLOCKS.items():
    save(img, f'block/{name}.png')
for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build')
os.makedirs(out, exist_ok=True)
sheet([ITEMS[k] for k in ('dream_key', 'dreamer_amulet', 'sleep_thread', 'viewing_mirror', 'memory_shard', 'dream_catcher', 'moon_compass_08', 'moon_compass_11', 'moon_compass_14', 'moon_compass_02')]
      + [BLOCKS[k] for k in ('dream_catcher', 'dream_catcher_disturbed', 'watch_mirror', 'watch_mirror_dream', 'dream_mail_side', 'dream_mail_front', 'dream_mail_top')]
      + [MISC['entity/rag_guardian'], MISC['entity/memory_shard'], MISC['entity/echo']], cols=10, scale=8).save(os.path.join(out, 'sheet5d.png'))
print('stage 5d textures written:', len(ITEMS) + len(BLOCKS) + len(MISC))
