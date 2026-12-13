#!/usr/bin/env python3
"""The textures of the companions: the cloud sheep, the collar as a thing in the hand and as a ring of light about its wearer."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb, box_uv

T = (0, 0, 0, 0)
MISC = {}

# ---- the cloud sheep: a dark slate body and face, pale eyes; the wool is cloud, white with lilac in its folds
def sheep():
    img = Image.new('RGBA', (64, 64), T)
    n = noise_grid(64, 64, 501, scale=4)
    skin = [rgb('2b2740'), rgb('3a3556'), rgb('4b4670'), rgb('605a8a')]
    cloud = [rgb('b9b2e0'), rgb('d6d1f0'), rgb('ecebfa'), rgb('ffffff')]
    def hide(ox, oy):
        return lambda f, x, y, w, h: ramp(skin, quantize(n[(oy + y) % 64][(ox + x) % 64] * 0.7 + 0.2, 4))
    def fluff(ox, oy):
        def paint(f, x, y, w, h):
            edge = x in (0, w - 1) or y in (0, h - 1)
            v = n[(oy + y) % 64][(ox + x) % 64] * 0.55 + 0.45 + (0.12 if (x + y) % 3 == 0 else 0.0) - (0.22 if edge and (x + y) % 2 == 0 else 0.0)
            if f == 'bottom':
                v -= 0.3
            return ramp(cloud, quantize(max(0.0, min(1.0, v)), 5))
        return paint
    box_uv(img, 0, 0, 6, 5, 9, hide(0, 0))                       # body
    def head(f, x, y, w, h):
        c = hide(0, 14)(f, x, y, w, h)
        if f == 'front':
            if y == 1 and x in (0, 3):
                return rgb('eaf4ff')                                # the eyes: pale, wide apart
            if y == 3 and x in (1, 2):
                return rgb('15121f')                                # the nose
            if y == 0:
                return ramp(cloud, 0.7 + 0.1 * (x % 2))             # a forelock of cloud
        if f == 'top':
            return ramp(cloud, 0.6 + 0.15 * ((x + y) % 2))
        return c
    box_uv(img, 0, 14, 4, 4, 4, head)
    box_uv(img, 16, 14, 2, 1, 2, hide(16, 14))                    # ear
    box_uv(img, 24, 14, 2, 3, 2, lambda f, x, y, w, h: rgb('15121f') if y == h - 1 and f not in ('top', 'bottom') else hide(24, 14)(f, x, y, w, h))   # leg, with a hoof
    box_uv(img, 0, 32, 8, 8, 10, fluff(0, 32))                    # the wool
    box_uv(img, 40, 32, 3, 6, 6, fluff(40, 32))                   # a puff at the side
    box_uv(img, 38, 46, 6, 3, 6, fluff(38, 46))                   # a puff on top
    box_uv(img, 0, 52, 3, 3, 3, fluff(0, 52))                     # the tail
    return img
MISC['entity/cloud_sheep'] = sheep()

# ---- the collar about its wearer: a ring seen from above, onirite green-blue with knots of thread
def ring():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 5.6 <= d <= 7.2:
                a = math.atan2(y - 7.5, x - 7.5)
                knot = abs(math.sin(a * 3.0)) > 0.93
                c = rgb('fff0b0') if knot else mix(rgb('5fe0d0'), rgb('b9fff0'), 0.5 + 0.5 * math.sin(a * 5.0))
                px[x, y] = (c[0], c[1], c[2], 255 if knot else 215)
            elif 5.0 <= d < 5.6 or 7.2 < d <= 7.8:
                px[x, y] = (95, 224, 208, 70)
    return img
MISC['entity/companion_collar'] = ring()

# ---- the collar in the hand: a loop of woven thread with a crystal of ripe onirite set in it
def collar():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    thread = [rgb('6f58a8'), rgb('9a86d8'), rgb('c9bcf4'), rgb('f1ecff')]
    for y in range(16):
        for x in range(16):
            dx, dy = (x - 7.5) / 6.2, (y - 6.5) / 5.0
            d = math.hypot(dx, dy)
            if 0.74 <= d <= 1.0:
                a = math.atan2(dy, dx)
                c = ramp(thread, 0.5 + 0.45 * math.sin(a * 9.0))
                if d > 0.93:
                    c = mix(c, rgb('2a2248'), 0.45)
                px[x, y] = c
    crystal = [rgb('1f8a80'), rgb('3fc8b8'), rgb('8ff0e0'), rgb('e8fffa')]
    for y in range(10, 16):
        for x in range(5, 11):
            w = 2.6 - abs(y - 12.2) * 0.9
            if abs(x - 7.5) <= w:
                px[x, y] = ramp(crystal, max(0.0, min(1.0, 0.85 - abs(x - 6.6) * 0.3 - (y - 10) * 0.08)))
    px[7, 11] = rgb('ffffff')
    for x, y in ((6, 9), (9, 9)):
        px[x, y] = rgb('e8c45a')
    return img
MISC['item/companion_collar'] = collar()

for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet(list(MISC.values()), cols=3, scale=10).save(os.path.join(out, 'sheet5k.png'))
print('textures 5k:', len(MISC))
