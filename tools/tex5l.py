#!/usr/bin/env python3
"""The texture of the Uninvited: a dreamer out of somewhere else, in a patched cloak the colour of a dream gone stale, his face lost in
the hood but for two pale eyes."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb, box_uv

T = (0, 0, 0, 0)
MISC = {}

def uninvited():
    img = Image.new('RGBA', (64, 64), T)
    n = noise_grid(64, 64, 611, scale=4)
    cloak = [rgb('1c2230'), rgb('262f42'), rgb('323d55'), rgb('435069')]
    patch = [rgb('3b3350'), rgb('4d4468'), rgb('62587f')]
    wrap = [rgb('8c8a94'), rgb('a9a7b2'), rgb('c7c5d0')]
    dark = rgb('0b0d14')
    eye = rgb('d9f2ff')
    thread = rgb('8fa3c9')
    rnd = random.Random(611)
    patches = [(rnd.randrange(0, 64), rnd.randrange(16, 64), rnd.randrange(2, 4), rnd.randrange(2, 4)) for _ in range(14)]
    def cloth(ox, oy, ragged=False, hand=False, foot=False):
        def paint(face, x, y, w, h):
            gx, gy = ox + x, oy + y
            fold = 0.12 if x % 3 == 0 else -0.05 if x % 3 == 2 else 0.0
            c = ramp(cloak, quantize(n[gy % 64][(gx * 2) % 64] * 0.6 + 0.25 + fold, 5))
            for px_, py_, pw, ph in patches:
                if px_ <= gx < px_ + pw and py_ <= gy < py_ + ph:
                    c = ramp(patch, quantize(n[gx % 64][gy % 64] * 0.6 + 0.3, 3))
                    if gx == px_ or gy == py_:
                        c = mix(c, thread, 0.55)                 # the stitches that hold the patch
            if face in ('top', 'bottom'):
                return mix(c, dark, 0.25)
            if hand and y >= h - 3:
                # hands wound in strips of cloth
                return ramp(wrap, 0.3 + 0.3 * ((x + y) % 2)) if y < h - 1 or x % 2 == 0 else ramp(wrap, 0.1)
            if foot and y >= h - 2:
                return ramp(wrap, 0.15 + 0.25 * (x % 2))
            if ragged and y >= h - 2 and (x + (y - h)) % 2 == 0:
                return mix(c, dark, 0.6) if y == h - 2 else None  # the hem is in tatters
            return c
        return paint
    def head(face, x, y, w, h):
        # inside the hood: dark, and the eyes
        if face == 'front':
            if y in (0, 7) or x in (0, 7):
                return ramp(cloak, 0.25)
            if y == 4 and x in (2, 5):
                return eye
            if y == 4 and x in (1, 6):
                return mix(eye, dark, 0.7)
            if y == 6 and 2 <= x <= 5:
                return ramp(wrap, 0.2 + 0.2 * (x % 2))            # a strip of cloth over the mouth
            return mix(dark, rgb('1a1f2c'), n[y][x] * 0.6)
        return ramp(cloak, quantize(n[y + 8][x + 8] * 0.6 + 0.2, 4))
    box_uv(img, 0, 0, 8, 8, 8, head)
    def hood(face, x, y, w, h):
        # the outer layer: a hood that stands out round the face and hangs to a point behind
        c = ramp(cloak, quantize(n[(y + 3) % 64][(x * 2 + 32) % 64] * 0.6 + 0.35 + (0.1 if x % 3 == 1 else 0.0), 5))
        if face == 'front':
            if 1 <= x <= 6 and 2 <= y <= 7:
                return None                                      # the face is open
            return mix(c, thread, 0.25) if (x in (0, 7) and y % 3 == 1) else c
        if face == 'bottom':
            return None
        if face == 'back' and y >= 6 and abs(x - 3.5) > 7 - y + 1.5:
            return None
        return c
    box_uv(img, 32, 0, 8, 8, 8, hood)
    def body(face, x, y, w, h):
        c = cloth(16, 16)(face, x, y, w, h)
        if face == 'front':
            if x + y == 9 or x + y == 10 and y > 2:
                return ramp(wrap, 0.25) if x + y == 9 else mix(c, dark, 0.4)   # the strap of his bundle, shoulder to hip
            if y == 9 and 1 <= x <= 6:
                return mix(c, dark, 0.5)                          # a cord about the waist
        if face == 'back' and 2 <= x <= 5 and 3 <= y <= 8:
            # the bundle on his back
            return ramp(patch, quantize(n[y][x + 20] * 0.7 + 0.2, 3)) if not (x in (2, 5) and y in (3, 8)) else c
        return c
    box_uv(img, 16, 16, 8, 12, 4, body)
    box_uv(img, 40, 16, 4, 12, 4, cloth(40, 16, hand=True))
    box_uv(img, 32, 48, 4, 12, 4, cloth(32, 48, hand=True))
    box_uv(img, 0, 16, 4, 12, 4, cloth(0, 16, foot=True))
    box_uv(img, 16, 48, 4, 12, 4, cloth(16, 48, foot=True))
    # the outer layer of the body: the skirt of the cloak, in tatters
    box_uv(img, 16, 32, 8, 12, 4, lambda f, x, y, w, h: cloth(16, 32, ragged=True)(f, x, y, w, h) if y >= 7 and f not in ('top', 'bottom') else None)
    return img
MISC['entity/uninvited'] = uninvited()

for name, img in MISC.items():
    save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet(list(MISC.values()), cols=2, scale=10).save(os.path.join(out, 'sheet5l.png'))
print('textures 5l:', len(MISC))
