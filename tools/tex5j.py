#!/usr/bin/env python3
"""The stars of the constellation page of the dream book: lit, the next one (dim and bright, to blink between), and one not yet to be had."""
import math, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, rgb, sheet

T = (0, 0, 0, 0)
def star(core, ray, halo, rays=True):
    img = Image.new('RGBA', (11, 11), T)
    px = img.load()
    for y in range(11):
        for x in range(11):
            dx, dy = x - 5, y - 5
            d = math.hypot(dx, dy)
            on_ray = rays and (dx == 0 or dy == 0) and d <= 5
            diag = rays and abs(dx) == abs(dy) and d <= 2.9
            if d <= 1.5:
                px[x, y] = core
            elif on_ray:
                c = mix(core, ray, min(1.0, d / 5.0))
                px[x, y] = (c[0], c[1], c[2], 255 if d <= 3.5 else 170)
            elif diag:
                px[x, y] = ray
            elif d <= 3.2 and halo is not None:
                px[x, y] = (halo[0], halo[1], halo[2], 70)
    return img
lit = star(rgb('fff6c8'), rgb('c8922c'), rgb('e8c45a'))
nxt = star(rgb('b9a9e8'), rgb('7a66b8'), None)
nxt_bright = star(rgb('efe8ff'), rgb('9a86d8'), rgb('c9bcf4'))
dark = star(rgb('b9adc6'), rgb('b9adc6'), None, rays=False)
strip = Image.new('RGBA', (64, 16), T)
for i, img in enumerate((lit, nxt, nxt, nxt_bright, dark)):
    strip.paste(img, (i * 11, 0))
# the second place is the small star that stands by the count in the book: pale, like the ink
strip.paste(star(rgb('5a4a7a'), rgb('8a7aa8'), None), (11, 0))
save(strip, 'gui/stars.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet([lit, nxt, nxt_bright, dark], cols=4, scale=12).save(os.path.join(out, 'sheet5j.png'))
print('textures 5j: 1')
