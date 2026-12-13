#!/usr/bin/env python3
"""The textures of the seventh stage: the anchor of a dream."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb, sprite, box_uv, PAL, OUT

T = (0, 0, 0, 0)
MISC = {}
LODE = [rgb('17141f'), rgb('262233'), rgb('3a3550'), rgb('554f72'), rgb('7a74a0')]
ONI = [rgb('3a1a66'), rgb('6a34b0'), rgb('a868f0'), rgb('e0b8ff')]
GOLD = [rgb('7a3a12'), rgb('c9741e'), rgb('ffb93a'), rgb('ffe9a8')]

def anchor(kind):
    """Lodestone bound in onirite: dark slate with a band of the crystal round it, and on top the eye of a lodestone with a thread of gold going in."""
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    n = noise_grid(16, 16, 733 + len(kind) * 7, scale=3)
    for y in range(16):
        for x in range(16):
            c = ramp(LODE, quantize(n[y][x] * 0.65 + 0.12, 5))
            if kind == 'side':
                if y in (0, 15) or x in (0, 15):
                    c = mix(c, LODE[0], 0.5)                                     # the edges are worn dark
                if 6 <= y <= 9:
                    band = ONI[1] if y in (6, 9) else ONI[2]
                    c = mix(band, ONI[3], 0.5) if (x + y * 3) % 7 == 0 else band   # the band of onirite, with lights in it
                if y in (5, 10):
                    c = mix(c, GOLD[1], 0.55)                                   # set in gold
                if x in (3, 12) and (y < 5 or y > 10):
                    c = mix(c, LODE[4], 0.35)                                   # the grooves of a lodestone
            elif kind == 'top':
                d = math.hypot(x - 7.5, y - 7.5)
                if d < 1.6:
                    c = GOLD[3]
                elif d < 2.8:
                    c = GOLD[2]
                elif d < 4.2:
                    c = ONI[2] if (x + y) % 2 == 0 else ONI[1]
                elif d < 5.2:
                    c = GOLD[1]
                elif x in (0, 15) or y in (0, 15):
                    c = mix(c, LODE[0], 0.5)
                elif abs(x - 7.5) < 1.0 or abs(y - 7.5) < 1.0:
                    c = mix(c, LODE[4], 0.3)                                    # four grooves run out from the eye
            else:
                # the foot: stone of dreams, with the crystal showing at the corners
                c = mix(c, rgb('5a4a86'), 0.35)
                if (x in (0, 1, 14, 15)) and (y in (0, 1, 14, 15)):
                    c = ONI[2]
                elif x in (0, 15) or y in (0, 15):
                    c = mix(c, LODE[0], 0.4)
            px[x, y] = c
    return img
for k in ('side', 'top', 'base'):
    MISC[f'block/dream_anchor_{k}'] = anchor(k)

def spike():
    """What stands on top of the anchor: a needle of onirite with a ring of gold, drawn as a strip that goes round a thin post."""
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = y / 15.0
            c = mix(ONI[3], ONI[1], t)
            if x % 4 == 0:
                c = mix(c, rgb('ffffff'), 0.35 * (1.0 - t))
            if y in (9, 10):
                c = GOLD[2] if x % 2 == 0 else GOLD[1]
            px[x, y] = c
    return img
MISC['block/dream_anchor_spike'] = spike()

for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet(list(MISC.values()), cols=4, scale=10).save(os.path.join(out, 'sheet7.png'))
print('textures 7:', len(MISC))
