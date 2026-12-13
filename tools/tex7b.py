#!/usr/bin/env python3
"""The textures of the seventh stage, second part: the loom of dreams and what comes off it."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb, sprite, box_uv, PAL, OUT

T = (0, 0, 0, 0)
MISC = {}
def old(name):
    return Image.open(os.path.join(OUT, name)).convert('RGBA')
WOOD = [rgb('3b3358'), rgb('554a7c'), rgb('6f6690'), rgb('8f86b0'), rgb('b3a9d0')]
THREAD = [rgb('5a4a9c'), rgb('8a78d0'), rgb('b9a8f0'), rgb('e6dcff')]
GOLD = [rgb('7a3a12'), rgb('c9741e'), rgb('ffb93a'), rgb('ffe9a8')]
HEART = [rgb('4a0d2a'), rgb('93244f'), rgb('e0405a'), rgb('ff9a8a')]

def loom(kind):
    """The loom: a frame of sleep wood, the warp standing in it, cloth of dreams growing on the breast beam, and the Eater's heart set in the front of it."""
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    n = noise_grid(16, 16, 811 + len(kind) * 5, scale=3)
    on = kind.endswith('_on')
    for y in range(16):
        for x in range(16):
            frame = x in (0, 1, 14, 15) or y in (0, 1, 14, 15)
            c = ramp(WOOD, quantize(n[y][x] * 0.5 + (0.35 if frame else 0.1), 5))
            if kind.startswith('top'):
                if not frame:
                    # the cloth: a twill of violet with a gold thread every fourth pick, and where the work is going on, lights
                    c = THREAD[1] if (x + y) % 2 == 0 else THREAD[0]
                    if (x - y) % 4 == 0:
                        c = THREAD[2]
                    if y % 4 == 3:
                        c = mix(c, GOLD[2], 0.55)
                    if on and (x * 7 + y * 3) % 11 == 0:
                        c = THREAD[3]
                    if y in (2, 13):
                        c = mix(c, WOOD[0], 0.4)                               # the shadow of the beams
            elif kind == 'side':
                if not frame:
                    c = (0, 0, 0, 0) if x % 2 == 1 else None                     # the warp: every other thread, and air between
                    if c is None:
                        c = mix(THREAD[2], THREAD[3], (y % 5) / 6.0)
                        if y in (6, 7):
                            c = mix(c, GOLD[2], 0.6)                            # where the shed opens the weft shows
            elif kind == 'front':
                if not frame:
                    c = (0, 0, 0, 0) if x % 2 == 1 else mix(THREAD[2], THREAD[3], (y % 5) / 6.0)
                    if 9 <= y <= 12:
                        c = ramp(WOOD, quantize(n[y][x] * 0.4 + 0.45, 5))        # the breast beam
                d = math.hypot(x - 7.5, y - 10.5)
                if d < 1.3:
                    c = HEART[3]
                elif d < 2.3:
                    c = HEART[2]
                elif d < 3.1:
                    c = HEART[1]
            px[x, y] = c
    return img
for k in ('top', 'top_on', 'side', 'front'):
    MISC[f'block/dream_loom_{k}'] = loom(k)

def snare(sprung):
    """Threads drawn across the ground, a shade paler than nothing. Sprung, they are pulled into a knot."""
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(16):
        for x in range(16):
            if sprung:
                d = math.hypot(x - 7.5, y - 7.5)
                if d < 2.2:
                    px[x, y] = THREAD[3]
                elif d < 3.2 or abs(x - y) < 1 and d < 7 or abs(x + y - 15) < 1 and d < 7:
                    px[x, y] = THREAD[2][:3] + (230,)
            elif (x % 5 == 2 or y % 5 == 2):
                knot = x % 5 == 2 and y % 5 == 2
                px[x, y] = (THREAD[3] if knot else THREAD[2])[:3] + (170 if knot else 90,)
    return img
MISC['block/dream_snare'] = snare(False)
MISC['block/dream_snare_sprung'] = snare(True)

def loop():
    """A ring of thread with its end tucked under: gold, since a loop wants to be found again by the one who laid it."""
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            a = math.atan2(y - 7.5, x - 7.5)
            if 4.6 <= d <= 6.2:
                c = GOLD[2] if int((a + math.pi) * 6) % 2 == 0 else GOLD[1]
                px[x, y] = c
            elif 2.0 <= d <= 2.9 and a > 0.3:
                px[x, y] = THREAD[2]
            elif d < 0.9:
                px[x, y] = GOLD[3]
    return img
MISC['block/dream_loop'] = loop()

def floor():
    """Stone of dreams, to anyone who does not look twice: only the corners are stitched."""
    img = old('block/dreamstone.png')
    px = img.load()
    for (x, y) in [(0, 0), (1, 0), (0, 1), (15, 15), (14, 15), (15, 14), (15, 0), (0, 15)]:
        px[x, y] = mix(px[x, y], THREAD[2], 0.55)
    for k in range(3, 13, 4):
        px[k, k] = mix(px[k, k], THREAD[1], 0.35)
    return img
MISC['block/false_floor'] = floor()

def post():
    """A stake of sleep wood wound with thread, and a knot of gold at the top of it."""
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    n = noise_grid(16, 16, 853, scale=3)
    for y in range(16):
        for x in range(16):
            c = ramp(WOOD, quantize(n[y][x] * 0.5 + 0.2, 5))
            if (y + x // 2) % 4 == 0 and y > 2:
                c = THREAD[2] if x % 3 else THREAD[3]
            if y <= 2:
                c = GOLD[2] if (x + y) % 2 == 0 else GOLD[3]
            if y >= 13:
                c = mix(c, WOOD[0], 0.45)
            px[x, y] = c
    return img
MISC['block/guardian_post'] = post()

MISC['item/woven_island'] = sprite('''
................
................
.....tTTTt......
...tTTccTTTt....
..tTccTTccTTt...
.wTTTTTTTTTTTw..
.wwsSSSSSSSsww..
..wssSSSSSssw...
...wsssSsssw....
....wssssww.....
.....wwsw..g....
......ww..gGg...
.........gGg....
........gg......
................
................
''', None) if False else None

def island_item():
    """A small island rolled in its own thread: the green of nothing yet, stone under it, wool at the rim, and the end of the thread hanging."""
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    stone = [rgb('3a2f5c'), rgb('5a4a86'), rgb('7a68b0')]
    for y in range(16):
        for x in range(16):
            dx = x - 7.5
            top = 4.0 + abs(dx) * 0.08
            half = 6.5 - max(0.0, (y - 6.0)) * 0.95
            if 3 <= y <= 12 and abs(dx) <= half and y >= top - 1:
                if y <= 5:
                    c = THREAD[2] if (x + y) % 3 else THREAD[3]
                elif abs(dx) > half - 1.2:
                    c = rgb('e8e2ff')
                else:
                    c = stone[min(2, max(0, int((12 - y) / 2.5)))]
                if (x + y * 2) % 7 == 0 and y > 5:
                    c = mix(c, GOLD[2], 0.6)
                px[x, y] = c
    for (x, y) in [(11, 12), (12, 13), (12, 14), (13, 14)]:
        px[x, y] = GOLD[2]
    return img
MISC['item/woven_island'] = island_item()

def guardian():
    """A figure wound out of thread: no face but two lights, seams of gold where it was joined, and the weave showing everywhere else."""
    img = Image.new('RGBA', (64, 32), T)
    n = noise_grid(64, 32, 877, scale=3)
    def weave(ox, oy, dark=0.0):
        def paint(f, x, y, w, h):
            # thread wound round and round: bands that run across the limb, each a little lighter along its upper edge
            v = n[(oy + y) % 32][(ox + x) % 64] * 0.3 + (0.42 if y % 3 == 0 else 0.26 if y % 3 == 1 else 0.14) - dark
            c = ramp(THREAD, quantize(max(0.0, min(1.0, v)), 4))
            if (x + y // 3) % 6 == 0:
                c = mix(c, rgb('3a2f6c'), 0.3)                                    # where one turn crosses another
            return c
        return paint
    def head(f, x, y, w, h):
        c = weave(0, 0)(f, x, y, w, h)
        if f == 'front':
            if y in (3, 4) and x in (1, 2, 5, 6):
                return GOLD[3] if y == 3 else GOLD[2]                             # two lights where eyes would be
            if y == 6 and 2 <= x <= 5:
                return mix(c, rgb('3a2f6c'), 0.5)                                 # and a stitched line for a mouth
        if f == 'top' and (x in (3, 4) or y in (3, 4)):
            return mix(c, GOLD[2], 0.5)
        return c
    box_uv(img, 0, 0, 8, 8, 8, head)
    def body(f, x, y, w, h):
        c = weave(16, 16)(f, x, y, w, h)
        if f in ('front', 'back') and x in (3, 4):
            return GOLD[2] if y % 2 == 0 else GOLD[1]                             # the seam down the middle
        if y in (0, 11):
            return mix(c, GOLD[1], 0.45)
        return c
    box_uv(img, 16, 16, 8, 12, 4, body)
    def limb(ox):
        def paint(f, x, y, w, h):
            c = weave(ox, 16, 0.05)(f, x, y, w, h)
            if y in (0, 10, 11):
                return mix(c, GOLD[1], 0.5 if y else 0.3)
            return c
        return paint
    box_uv(img, 40, 16, 4, 12, 4, limb(40))
    box_uv(img, 0, 16, 4, 12, 4, limb(0))
    return img
MISC['entity/woven_guardian'] = guardian()

def gui():
    img = old('gui/station_spinning_wheel.png')
    px = img.load()
    for y in range(14, 30):
        for x in range(80, 96):
            px[x, y] = rgb('cdc4dc')
    img.alpha_composite(MISC['block/dream_loom_top_on'], (80, 14))
    return img
MISC['gui/station_loom'] = gui()

for name, img in MISC.items():
    if img is not None:
        save(img, f'{name}.png')
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet([MISC[k] for k in MISC if MISC[k] is not None and MISC[k].size == (16, 16)], cols=6, scale=10).save(os.path.join(out, 'sheet7b.png'))
sheet([MISC['entity/woven_guardian']], cols=1, scale=8).save(os.path.join(out, 'sheet7b_guardian.png'))
print('textures 7b:', sum(1 for v in MISC.values() if v is not None))
