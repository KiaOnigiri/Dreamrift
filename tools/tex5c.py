#!/usr/bin/env python3
"""The textures of the fifth stage, second part: those who live on the plane, and the Sandman's board."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, box_uv, sheet, rgb

T = (0, 0, 0, 0)
BLOCKS, MISC = {}, {}

# ---------------------------------------------------------------- the firefly: halo, heart, husk
def firefly():
    img = Image.new('RGBA', (48, 16), T)
    px = img.load()
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 7.5) / 8.0
            if r < 1.0:
                px[x, y] = (255, 226, 150, int((1.0 - r) ** 1.8 * 210))
            r2 = math.hypot(x - 7.5, y - 7.5)
            if r2 < 6.5:
                c = mix(rgb('fffbe6'), rgb('ffd966'), min(1.0, r2 / 6.0))
                px[16 + x, y] = (c[0], c[1], c[2], 255 if r2 < 4.5 else int(255 * (6.5 - r2) / 2.0))
    husk = ['................', '................', '................', '.....k....k.....', '......k..k......', '.....dkddkd.....', '....dwdkkdwd....', '...dwwdkkdwwd...',
            '...dwwdggdwwd...', '....dddggddd....', '......dggd......', '......dggd......', '.......gg.......', '.......dd.......', '................', '................']
    pal = {'k': '15101e', 'd': '2a2338', 'w': '4a4460', 'g': '3a3350'}
    for y, row in enumerate(husk):
        for x, ch in enumerate(row):
            if ch != '.':
                px[32 + x, y] = rgb(pal[ch])
    return img
MISC['entity/dream_firefly'] = firefly()

# ---------------------------------------------------------------- the passer-by: a person's shape of pale light, with no face
def passerby():
    img = Image.new('RGBA', (64, 64), T)
    px = img.load()
    n = noise_grid(64, 64, 301, scale=8)
    pale = [rgb('8fa3dc'), rgb('b4c3ee'), rgb('d6defa'), rgb('f2f5ff')]
    for y in range(64):
        for x in range(64):
            if y < 16 and x >= 32 or y >= 32 and y < 48:
                continue                                                # no hat, no second layer
            c = ramp(pale, quantize(0.25 + n[y][x] * 0.75, 5))
            a = 255
            if 16 <= y < 32 and (x < 16 or 40 <= x < 56) and y >= 20:    # legs and arms thin out towards their ends
                a = int(255 * max(0.18, 1.0 - (y - 20 - 4) / 9.0)) if y >= 24 else 255
            if y >= 48 and y >= 52:                                      # the left limbs of the newer layout the same
                a = int(255 * max(0.18, 1.0 - (y - 52 - 4) / 9.0)) if y >= 56 else 255
            px[x, y] = (c[0], c[1], c[2], a)
    # where a face would be there is only a hollow of shadow
    for y in range(8, 16):
        for x in range(8, 16):
            d = math.hypot(x - 11.5, y - 12.0) / 4.2
            if d < 1.0:
                px[x, y] = mix(rgb('5a6fb0'), px[x, y], d ** 1.5)
    return img
MISC['entity/passerby'] = passerby()

# ---------------------------------------------------------------- the wandering nightmare
def wanderer():
    img = Image.new('RGBA', (64, 64), T)
    eyes = Image.new('RGBA', (64, 64), T)
    ex = eyes.load()
    n = noise_grid(64, 64, 311, scale=6)
    HIDE = [rgb('0b0812'), rgb('15101e'), rgb('221830'), rgb('33223f'), rgb('46294a')]
    BONE = [rgb('6b6478'), rgb('a39cae'), rgb('d9d3e0')]
    RED = rgb('d6453f')
    def hide(u, v, k=1.0):
        return lambda f, x, y, w, h: ramp(HIDE, quantize(n[(v + y) % 64][(u + x * 3 + (7 if f in ('left', 'back') else 0)) % 64] * k, 5))
    def body(f, x, y, w, h):
        c = hide(0, 0)(f, x, y, w, h)
        if f == 'top':
            if x in (4, 5):
                c = ramp(HIDE, 0.0)                                      # the trough of the spine
            elif y % 3 == 0:
                c = mix(c, rgb('0b0812'), 0.5)
        elif f in ('left', 'right'):
            if x % 3 == 1 and 1 <= y <= 5:
                c = ramp(BONE, 0.15 + 0.12 * (5 - y) / 4)                # ribs showing through
            if y == h - 1:
                c = mix(c, RED, 0.35)                                    # and something burning low in the belly
        elif f == 'bottom':
            c = mix(c, RED, 0.25 + 0.3 * (n[y][x] > 0.55))
            if n[y][x] > 0.62:
                ex[28 + x, y] = (214, 69, 63, 150)
        return c
    box_uv(img, 0, 0, 10, 8, 18, body)
    def head(f, x, y, w, h):
        c = hide(0, 26, 0.8)(f, x, y, w, h)
        if f == 'front':
            if y in (1, 2) and x in (1, 2, 5, 6):
                c = RED if y == 1 or x in (1, 6) else rgb('ffb199')
                ex[7 + x, 33 + y] = c
            if y == 3 and x in (0, 7):
                c = rgb('8f1f2a')                                       # a second, smaller pair lower down
                ex[7 + x, 33 + y] = c
            if y == h - 1:
                c = ramp(BONE, 0.9) if x % 2 == 0 else rgb('0b0812')     # the upper teeth
        elif f in ('left', 'right') and y == h - 1 and x % 2 == (0 if f == 'left' else 1):
            c = ramp(BONE, 0.7)
        elif f == 'top' and x in (3, 4):
            c = ramp(HIDE, 0.05)
        return c
    box_uv(img, 0, 26, 8, 6, 7, head)
    def jaw(f, x, y, w, h):
        if f == 'top':
            edge = x in (0, w - 1) or y == 0
            return (ramp(BONE, 0.95) if (x + y) % 2 == 0 else rgb('2a0a12')) if edge else mix(rgb('4f0f1c'), rgb('8f1f2a'), n[y][x])
        if f == 'front' and y == 0:
            return ramp(BONE, 0.9) if x % 2 == 1 else rgb('0b0812')
        return hide(30, 26, 0.7)(f, x, y, w, h)
    box_uv(img, 30, 26, 7, 2, 6, jaw)
    def leg(f, x, y, w, h):
        if f in ('top', 'bottom'):
            return ramp(HIDE, 0.3)
        if y >= h - 2:
            return ramp(BONE, 0.5 + 0.4 * (y - (h - 2))) if x != 1 else ramp(HIDE, 0.1)   # claws
        return ramp(HIDE, 0.55 - y * 0.05 + (0.12 if x == 1 else 0.0))
    box_uv(img, 0, 40, 3, 10, 3, leg)
    box_uv(img, 12, 40, 3, 3, 10, lambda f, x, y, w, h: ramp(HIDE, 0.5 - (y if f in ('top', 'bottom') else x) * 0.04 + n[y][x] * 0.2))
    box_uv(img, 38, 40, 2, 2, 8, lambda f, x, y, w, h: ramp(HIDE, 0.25 + n[y + 9][x] * 0.2) if (x + y) % 5 else mix(RED, rgb('0b0812'), 0.5))
    box_uv(img, 0, 54, 1, 4, 4, lambda f, x, y, w, h: mix(ramp(BONE, 0.5 - y * 0.12), rgb('46294a'), 0.45 if (x + y) % 2 else 0.25))
    return img, eyes
wn, wn_eyes = wanderer()
MISC['entity/wandering_nightmare'] = wn
MISC['entity/wandering_nightmare_eyes'] = wn_eyes

# ---------------------------------------------------------------- the sky whale and its island
def whale(withered):
    img = Image.new('RGBA', (512, 256), T)
    n = noise_grid(512, 256, 321, scale=16)
    rnd = random.Random(323)
    BACK = [rgb('18224f'), rgb('22306e'), rgb('2f428c'), rgb('3f56a8')]
    BELLY = [rgb('8fa3dc'), rgb('b4c3ee'), rgb('d6defa')]
    if withered:
        BACK = [rgb('14141f'), rgb('1e2030'), rgb('2a2d42'), rgb('383c56')]
        BELLY = [rgb('5a5f78'), rgb('7b8098'), rgb('9aa0b6')]
    BONE = [rgb('8a8498'), rgb('bdb6c8'), rgb('e6e0ee')]
    stars = {(rnd.randrange(48), rnd.randrange(88)) for _ in range(60)}
    def skin(u, v, long_axis):
        def paint(f, x, y, w, h):
            nn = n[(v + y) % 256][(u + x) % 512]
            if f == 'top':
                c = ramp(BACK, quantize(0.2 + nn * 0.6, 5))
                if not withered and (x, y) in stars:
                    c = rgb('fff6c8') if (x + y) % 3 == 0 else rgb('a8c8ff')        # freckles like a night sky
                return c
            if f == 'bottom':
                c = ramp(BELLY, quantize(0.3 + nn * 0.6, 4))
                if x % 5 == 2:
                    c = mix(c, rgb('5a6fb0'), 0.45)                                 # the grooves of the throat run its whole length
                return c
            t = y / max(1, h - 1)
            c = mix(ramp(BACK, quantize(0.35 + nn * 0.5, 5)), ramp(BELLY, quantize(0.3 + nn * 0.6, 4)), 0.0 if t < 0.5 else min(1.0, (t - 0.5) * 2.6))
            if t > 0.62 and y % 4 == 1:
                c = mix(c, rgb('5a6fb0'), 0.4)
            if withered and f in ('left', 'right') and long_axis and t > 0.22:
                # the other face: bare ribs, and between them nothing
                k = x % 9
                if k < 3:
                    c = ramp(BONE, 0.35 + 0.3 * (k == 1) - 0.15 * t)
                elif t < 0.92:
                    return T
            return c
        return paint
    box_uv(img, 0, 0, 48, 22, 88, skin(0, 0, True))
    def head(f, x, y, w, h):
        c = skin(272, 60, False)(f, x, y, w, h)
        if f == 'front':
            if y == 11 and 3 <= x <= 36 or y == 10 and (x < 3 or x > 36):
                c = rgb('0f1638') if not withered else rgb('0b0b12')                # the long line of the mouth
        if f in ('left', 'right'):
            ex = 4 if f == 'right' else w - 5
            if abs(x - ex) <= 1 and y in (7, 8):
                c = rgb('0b0812')
            if x == ex and y == 7:
                c = rgb('ffe08a') if not withered else rgb('b3122a')                # a small bright eye
        return c
    box_uv(img, 272, 60, 40, 18, 20, head)
    box_uv(img, 392, 60, 28, 14, 24, skin(392, 60, False))
    box_uv(img, 404, 98, 16, 8, 20, skin(404, 98, False))
    box_uv(img, 272, 98, 52, 3, 14, lambda f, x, y, w, h: ramp(BACK, 0.3 + n[98 + y][272 + x] * 0.5) if f != 'bottom' else ramp(BELLY, 0.4))
    box_uv(img, 0, 110, 26, 3, 16, lambda f, x, y, w, h: ramp(BACK, 0.25 + n[110 + y][x] * 0.5) if f != 'bottom' else ramp(BELLY, 0.3 + n[y][x] * 0.4))
    # the island on its back
    STONE = [rgb('8f84b8'), rgb('a79cd0'), rgb('bdb3e2'), rgb('d2caf0')]
    GRASS = [rgb('6f5fc0'), rgb('8f78d0'), rgb('a894e6'), rgb('c9b8f4')]
    if withered:
        STONE = [rgb('55506a'), rgb('6a6580'), rgb('807b96'), rgb('9893aa')]
        GRASS = [rgb('4a4658'), rgb('5d586c'), rgb('706b80'), rgb('847f94')]
    g = noise_grid(56, 56, 329, scale=7)
    flowers = {(rnd.randrange(4, 52), rnd.randrange(4, 52)) for _ in range(16)}
    def island(f, x, y, w, h):
        if f == 'top':
            edge = min(x, y, w - 1 - x, h - 1 - y)
            if edge < 2:
                return rgb('f2f5fb') if not withered else rgb('9aa0b6')             # a rim of cloud wool
            if g[y][x] > 0.42:
                c = ramp(GRASS, quantize((g[y][x] - 0.42) * 2.2, 4))
                if (x, y) in flowers and not withered:
                    c = rgb('ffe08a') if (x + y) % 2 else rgb('fff6c8')
                return c
            return ramp(STONE, quantize(g[y][x] * 2.0, 4))
        if f == 'bottom':
            return ramp(STONE, 0.1)
        return (rgb('f2f5fb') if (x * 7 + y * 3) % 5 else rgb('dfe5f2')) if not withered else rgb('8a8fa6')
    box_uv(img, 272, 0, 56, 4, 56, island)
    WOOD = [rgb('7d6fa8'), rgb('9a8cc0'), rgb('b3a6d6')]
    box_uv(img, 84, 110, 4, 22, 4, lambda f, x, y, w, h: ramp(WOOD, 0.3 + 0.5 * ((x + y // 3) % 2)) if not withered else ramp(BONE, 0.1 + 0.2 * (x % 2)))
    LEAF = [rgb('5a3f9a'), rgb('7453b8'), rgb('8f6fd6'), rgb('b196ee')]
    def crown(f, x, y, w, h):
        r = rnd.random()
        if withered:
            return rgb('2a2338') if (x * 5 + y * 3) % 11 == 0 or (x == y and x % 2 == 0) else T      # bare twigs
        if r < 0.12:
            return T
        return ramp(LEAF, quantize(r, 4)) if r < 0.96 else rgb('ffe08a')
    box_uv(img, 100, 110, 20, 14, 20, crown)
    box_uv(img, 180, 110, 12, 8, 12, lambda f, x, y, w, h: crown(f, x, y, w, h))
    return img
MISC['entity/sky_whale'] = whale(False)
MISC['entity/sky_whale_withered'] = whale(True)

# ---------------------------------------------------------------- a lost dream: nothing but light
def glow():
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    n = noise_grid(16, 16, 331, scale=4)
    for y in range(16):
        for x in range(16):
            px[x, y] = mix(rgb('dfeaff'), rgb('ffffff'), n[y][x])
    return img
MISC['entity/lost_dream'] = glow()

# ---------------------------------------------------------------- the board of orders
def board(front):
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    wood = [rgb('a898cc'), rgb('bfb0de'), rgb('cdbfe8'), rgb('dccff0')]
    n = noise_grid(16, 16, 337, scale=5)
    for y in range(16):
        for x in range(16):
            c = ramp(wood, quantize(n[y][x] * 0.9, 4))
            if y % 5 == 4 or x in (0, 15) or y in (0, 15):
                c = rgb('8a7cb4')
            px[x, y] = c
    if front:
        for (x0, y0, w, h, tilt) in ((2, 2, 5, 6, 0), (9, 3, 5, 5, 1), (4, 9, 6, 5, 0)):
            for y in range(h):
                for x in range(w):
                    xx = x0 + x + (tilt if y > h // 2 else 0)
                    px[xx, y0 + y] = rgb('f3e9cf') if (x + y) % 7 else rgb('d9c9a0')
                    if 0 < y < h - 1 and y % 2 == 1 and 0 < x < w - 1:
                        px[xx, y0 + y] = rgb('8a7748')                 # lines of writing
            px[x0 + w // 2, y0] = rgb('c9a227')                        # a gold pin
    return img
BLOCKS['order_board_front'] = board(True)
BLOCKS['order_board_back'] = board(False)

for name, img in BLOCKS.items():
    save(img, f'block/{name}.png')
for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build')
os.makedirs(out, exist_ok=True)
sheet([MISC['entity/dream_firefly'], MISC['entity/passerby'], MISC['entity/wandering_nightmare'], MISC['entity/wandering_nightmare_eyes'], MISC['entity/lost_dream'],
       BLOCKS['order_board_front'], BLOCKS['order_board_back']], cols=4, scale=6).save(os.path.join(out, 'sheet5c.png'))
sheet([MISC['entity/sky_whale'], MISC['entity/sky_whale_withered']], cols=1, scale=2).save(os.path.join(out, 'sheet5c_whale.png'))
print('stage 5c textures written:', len(BLOCKS) + len(MISC))
