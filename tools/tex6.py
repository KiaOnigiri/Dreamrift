#!/usr/bin/env python3
"""The textures of the sixth stage: the nest of the Eater of Dreams, the Eater itself, and the things it leaves."""
import math, random, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import save, mix, ramp, noise_grid, quantize, sheet, rgb, sprite, box_uv, PAL, OUT

T = (0, 0, 0, 0)
MISC = {}
BONE = [rgb('8f8672'), rgb('b9b096'), rgb('dcd5bd'), rgb('f3eedc')]
HIDE = [rgb('0b0714'), rgb('150d26'), rgb('21143a'), rgb('2e1c4e'), rgb('3d2764')]
GOLD = [rgb('7a3a12'), rgb('c9741e'), rgb('ffb93a'), rgb('ffe9a8')]
FLESH = [rgb('2a0718'), rgb('4a0d2a'), rgb('6e163c'), rgb('93244f')]

# ---------------------------------------------------------------- blocks
def gnawed():
    """Dreamstone with the marks of teeth in it: scallops bitten out along two edges, and the scratches of fangs across."""
    base = Image.open(os.path.join(OUT, 'block', 'dreamstone.png')).convert('RGBA')
    img = base.copy()
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = mix(px[x, y], rgb('24122e'), 0.42)
            bite = min(math.hypot(x - 3.5, y + 1.0), math.hypot(x - 11.5, y + 1.5), math.hypot(x + 1.5, y - 10.0), math.hypot(x - 17.0, y - 13.0))
            if bite < 3.2:
                c = mix(c, rgb('07030c'), 0.75)
            elif bite < 4.1:
                c = mix(c, rgb('5a3a66'), 0.5)
            if (x - y) % 7 == 0 and 5 <= x <= 12 and 5 <= y <= 13:
                c = mix(c, BONE[2], 0.22)
            px[x, y] = c
    return img
MISC['block/gnawed_dreamstone'] = gnawed()

def bowl(kind):
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    n = noise_grid(16, 16, 61 + len(kind), scale=3)
    for y in range(16):
        for x in range(16):
            if kind == 'side':
                c = ramp(BONE, quantize(n[y][x] * 0.6 + 0.2 + (0.15 if y in (7, 11, 13) else 0.0), 5))
                if y >= 7 and (x * 3 + y) % 5 == 0:
                    c = mix(c, rgb('4a3f38'), 0.35)                       # old cracks
                if 8 <= y <= 10 and x % 4 == 1:
                    c = mix(BONE[3], rgb('ffffff'), 0.3)                   # a row of small teeth set in the rim
            elif kind == 'top':
                c = ramp(BONE, quantize(n[y][x] * 0.5 + 0.35, 5))
                if x in (1, 14) or y in (1, 14):
                    c = mix(c, rgb('4a3f38'), 0.3)
            else:
                d = math.hypot(x - 7.5, y - 7.5)
                swirl = 0.5 + 0.5 * math.sin(d * 1.3 - math.atan2(y - 7.5, x - 7.5) * 2.0)
                c = mix(rgb('0a0308'), rgb('8f1f2a'), max(0.0, 0.8 - d / 7.0) * (0.4 + 0.6 * swirl))
                if d < 1.6:
                    c = rgb('ff8a7a')
            px[x, y] = c
    return img
for k in ('side', 'top', 'inside'):
    MISC[f'block/offering_bowl_{k}'] = bowl(k)

def belly(seam):
    """The wall of the small dream inside the Eater: dark flesh with slow veins, four frames. The seam is the same with a stitched line of light down it."""
    img = Image.new('RGBA', (16, 64), T)
    px = img.load()
    n = noise_grid(16, 16, 311, scale=4)
    for f in range(4):
        beat = 0.5 + 0.5 * math.sin(f * math.pi / 2.0)
        for y in range(16):
            for x in range(16):
                v = n[y][x] * 0.7 + 0.1 + 0.12 * beat
                c = ramp(FLESH, quantize(v, 5))
                vein = abs(n[(y + 5) % 16][(x + 9) % 16] - 0.5)
                if vein < 0.04:
                    c = mix(c, rgb('d6453f'), 0.35 + 0.35 * beat)
                if seam:
                    off = abs(x - 7.5 - math.sin(y * 0.8) * 1.2)
                    if off < 1.0:
                        c = ramp(GOLD, 0.55 + 0.45 * beat)
                    elif off < 2.0:
                        c = mix(c, GOLD[1], 0.45)
                    if y % 4 == 1 and 2.0 <= off < 4.0:
                        c = BONE[3]                                        # the stitches that hold it shut
                px[x, f * 16 + y] = c
    return img
MISC['block/belly_wall'] = belly(False)
MISC['block/belly_seam'] = belly(True)

def trophy():
    img = Image.new('RGBA', (16, 16), T)
    px = img.load()
    n = noise_grid(16, 16, 97, scale=3)
    for y in range(16):
        for x in range(16):
            if x < 10:
                c = ramp(HIDE, quantize(n[y][x] * 0.7 + 0.2, 5))
                if y >= 13 and x % 3 == 0:
                    c = mix(c, GOLD[1], 0.5)
            else:
                c = ramp(BONE, quantize(0.35 + 0.5 * (x - 10) / 5.0 + n[y][x] * 0.2 - y * 0.02, 5))
                if (x + y * 2) % 9 == 0:
                    c = mix(c, rgb('6e5a38'), 0.35)
            px[x, y] = c
    return img
MISC['block/eater_trophy'] = trophy()

# ---------------------------------------------------------------- the things it leaves
PAL.update({'1': rgb('2a0718'), '2': rgb('6e163c'), '3': rgb('b32a52'), '4': rgb('ff6a7a'), '5': rgb('ffd0b0'), '6': rgb('ffb93a'), '7': rgb('f3eedc'), '8': rgb('b9b096'), '9': rgb('6e6654'),
            '0': rgb('150d26'), '!': rgb('2e1c4e'), '@': rgb('4a3380'), '$': rgb('7f62c8'), '%': rgb('c9bcf4')})
MISC['item/eater_heart'] = sprite('''
................
.....11....11...
....1321..1361..
...132321132661.
...1233322333661
..12333333333321
..12334433333321
..12344433336321
..12334333366321
...123333336321.
...12333336321..
....123333321...
.....1233321....
......12321.....
.......121......
........1.......
''', 'eater_heart')
MISC['item/sleepwalker_mask'] = sprite('''
................
................
...9999999999...
..978777777879..
.97777777777779.
.97777777777779.
.97000777700079.
.97000077000079.
.97877777777879.
.97777877877779.
..977777777779..
..978777777879..
...9777777779...
....97788779....
.....999999.....
................
''', 'sleepwalker_mask')
MISC['item/weaver_mantle'] = sprite('''
................
....00....00....
...0@@0..0@@0...
..0@$$@00@$$@0..
.0@$$$@66@$$$@0.
.0@$%$@!!@$%$@0.
.0@$$$@!!@$$$@0.
.0@$$@!!!!@$$@0.
..0@$@!!!!@$@0..
..0@$@!!!!@$@0..
..0@$@!!!!@$@0..
..0@$$@!!@$$@0..
..0@$%@!!@%$@0..
..0@$$@00@$$@0..
...0@@0..0@@0...
....00....00....
''', 'weaver_mantle')
MISC['item/eater_fang'] = sprite('''
................
.............99.
...........9977.
..........97779.
.........97789..
........97779...
.......97789....
......97779.....
.....97789......
....06779.......
...0!6@9........
..0!@6@0........
.0!@@00.........
.0@@0...........
..00............
................
''', 'eater_fang')

# ---------------------------------------------------------------- what is left of a bitten rift
def bitten():
    """The crack of a rift with a mouthful gone out of one side, and the edge of the bite torn."""
    base = Image.open(os.path.join(OUT, 'entity', 'rift.png')).convert('RGBA')
    img = base.copy()
    px = img.load()
    rnd = random.Random(431)
    for y in range(img.height):
        for x in range(img.width):
            d = math.hypot((x - 27.0) * 1.15, y - 26.0)
            ragged = 11.0 + 1.6 * math.sin(y * 1.9) + rnd.random() * 0.8
            if d < ragged:
                px[x, y] = T
            elif d < ragged + 1.6 and px[x, y][3] > 0:
                px[x, y] = (255, 255, 255, min(255, px[x, y][3] + 60))
            d2 = math.hypot((x - 4.0) * 1.3, y - 47.0)
            if d2 < 5.5 + rnd.random():
                px[x, y] = T
    return img
MISC['entity/rift_bitten'] = bitten()

def maw():
    """The rift over the threshold of a nest: not a crack but a mouth held open, a torn rim that smoulders, teeth down both lips and the dark of a throat between them."""
    size = 48
    img = Image.new('RGBA', (size, size), T)
    px = img.load()
    rnd = random.Random(977)
    rag = [0.05 * math.sin(y * 1.3) + 0.04 * math.sin(y * 0.47 + 1.0) + (rnd.random() - 0.5) * 0.05 for y in range(size)]
    for y in range(size):
        v = (y + 0.5) / size * 2.0 - 1.0
        if abs(v) >= 0.96:
            continue
        half = 0.80 * (1.0 - abs(v) ** 1.8) ** 0.62 + rag[y]
        # a tooth to every six rows, long in the middle of the lips and short towards the corners
        phase = (y % 6) / 5.0
        tooth = (1.0 - abs(phase * 2.0 - 1.0)) * (0.30 * (1.0 - abs(v)) + 0.05)
        for x in range(size):
            u = (x + 0.5) / size * 2.0 - 1.0
            inside = half - abs(u)
            if inside < -0.05:
                continue
            if inside < 0.0:
                if rnd.random() < 0.45:
                    px[x, y] = (255, 120, 90, 150)                                   # the rim frays outwards
                continue
            if inside < 0.07:
                c = mix(rgb('ff5a4a'), rgb('ffd9a0'), 0.35 + 0.4 * rnd.random())        # the rim itself
                px[x, y] = c[:3] + (255,)
            elif inside < 0.07 + tooth:
                k = (inside - 0.07) / max(tooth, 0.001)
                c = ramp(BONE, quantize(0.95 - k * 0.55, 4))
                px[x, y] = c[:3] + (255,)
            else:
                deep = min(1.0, inside / max(half, 0.001))
                c = mix(rgb('8e1d3a'), rgb('0b0308'), min(1.0, deep * 1.25))
                if rnd.random() < 0.05 * (1.0 - deep):
                    c = mix(c, rgb('ff6a5a'), 0.4)
                px[x, y] = c[:3] + (255 if deep > 0.25 else 235,)
    return img
MISC['entity/rift_maw'] = maw()

# ---------------------------------------------------------------- the Eater
def eater():
    img, glow = Image.new('RGBA', (128, 128), T), Image.new('RGBA', (128, 128), T)
    gp = glow.load()
    n = noise_grid(128, 128, 733, scale=6)
    v = noise_grid(128, 128, 734, scale=11, octaves=2)
    def lit(x, y, c):
        if 0 <= x < 128 and 0 <= y < 128:
            gp[x, y] = c
    def hide(ox, oy, veins=True, belly=False):
        def paint(face, x, y, w, h):
            gx, gy = ox + x, oy + y
            k = n[gy % 128][gx % 128] * 0.75 + 0.1
            # scales, dark at their lower edge
            if (x + (y // 3) * 2) % 5 == 0 or y % 3 == 2:
                k -= 0.12
            if face == 'bottom' or belly and y > h * 0.7:
                k += 0.12
            if face == 'top':
                k += 0.06
            c = ramp(HIDE, quantize(k, 6))
            ridge = abs(v[gy % 128][gx % 128] - 0.5)
            if veins and ridge < 0.022 and face != 'bottom':
                heat = 1.0 - ridge / 0.022
                c = ramp(GOLD, 0.3 + 0.7 * heat)
                lit(None if False else gx_of(face, x), gy_of(face, y), ramp(GOLD, 0.2 + 0.8 * heat))
            return c
        return paint
    # the painter is told where on the sheet it is, so that what shines can be put on the second sheet at the same spot
    spot = {}
    def gx_of(face, x):
        return spot['fx'] + x
    def gy_of(face, y):
        return spot['fy'] + y
    def paint_box(u, vv, w, h, d, painter):
        faces = {'top': (u + d, vv, w, d), 'bottom': (u + d + w, vv, w, d), 'right': (u, vv + d, d, h), 'front': (u + d, vv + d, w, h),
                 'left': (u + d + w, vv + d, d, h), 'back': (u + d + w + d, vv + d, w, h)}
        px = img.load()
        for face, (fx, fy, fw, fh) in faces.items():
            spot['fx'], spot['fy'] = fx, fy
            for y in range(fh):
                for x in range(fw):
                    c = painter(face, x, y, fw, fh)
                    if c is not None and 0 <= fx + x < 128 and 0 <= fy + y < 128:
                        px[fx + x, fy + y] = c
    # body
    paint_box(0, 0, 22, 18, 26, hide(0, 0, belly=True))
    # head: eyes along the brow, the roof of the mouth alight
    def head(face, x, y, w, h):
        c = hide(0, 44, veins=False)(face, x, y, w, h)
        if face == 'bottom':
            d = math.hypot(x - w / 2.0, (y - h * 0.4) * 1.2)
            c = ramp([rgb('3a0716'), rgb('8f1f2a'), rgb('d6453f'), rgb('ffb93a')], max(0.0, 1.0 - d / 10.0))
            lit(gx_of(face, x), gy_of(face, y), mix(c, rgb('000000'), 0.15))
        if face == 'front' and y == 2 and x in (3, 6, 9, 10, 13, 16):
            c = rgb('fff0d0')
            lit(gx_of(face, x), gy_of(face, y), c)
        if face == 'front' and y == 3 and x in (3, 6, 9, 10, 13, 16):
            c = GOLD[2]
            lit(gx_of(face, x), gy_of(face, y), c)
        if face in ('left', 'right') and y == 3 and x in (2, 5):
            c = rgb('fff0d0')
            lit(gx_of(face, x), gy_of(face, y), c)
        if face == 'front' and y >= h - 2:
            c = mix(c, rgb('5a0f1c'), 0.6)                                  # the lip
        return c
    paint_box(0, 44, 20, 10, 16, head)
    def jaw(face, x, y, w, h):
        c = hide(0, 70, veins=False)(face, x, y, w, h)
        if face == 'top':
            d = math.hypot(x - w / 2.0, (y - h * 0.45) * 1.1)
            c = ramp([rgb('3a0716'), rgb('8f1f2a'), rgb('d6453f'), rgb('ff8a7a')], max(0.0, 1.0 - d / 9.0))
            if abs(x - w / 2.0) < 2.5 and y > 3:
                c = mix(c, rgb('ff8a7a'), 0.45)                             # the tongue
            lit(gx_of(face, x), gy_of(face, y), mix(c, rgb('000000'), 0.25))
        if face == 'front' and y <= 1:
            c = mix(c, rgb('5a0f1c'), 0.6)
        return c
    paint_box(0, 70, 18, 4, 15, jaw)
    paint_box(72, 44, 6, 9, 6, lambda f, x, y, w, h: (ramp(BONE, 0.3 + 0.2 * (x % 2)) if f != 'top' and y >= h - 2 and x % 2 == 0 else hide(72, 44, veins=False)(f, x, y, w, h)))
    paint_box(0, 89, 12, 10, 10, hide(0, 89))
    paint_box(44, 89, 7, 6, 10, hide(44, 89))
    # teeth
    paint_box(100, 44, 2, 3, 2, lambda f, x, y, w, h: ramp(BONE, 0.9 - y * 0.25 - (0.2 if x else 0.0)))
    # what it has not finished: pieces of dreams, still bright
    def shard(face, x, y, w, h):
        c = ramp([rgb('c98b2a'), rgb('ffd966'), rgb('fff6c8')], 0.3 + 0.7 * ((x * 2 + y * 3) % 5) / 4.0)
        lit(gx_of(face, x), gy_of(face, y), c)
        return c
    paint_box(96, 0, 4, 5, 4, shard)
    return img, glow
MISC['entity/dream_eater'], MISC['entity/dream_eater_glow'] = eater()

for name, img in MISC.items():
    save(img, f'{name}.png')

# the mask and the mantle as they are worn
def worn():
    img = Image.new('RGBA', (64, 32), T)
    n = noise_grid(64, 32, 41, scale=4)
    weave = [rgb('1a1230'), rgb('2e1c4e'), rgb('4a3380'), rgb('7f62c8')]
    def mask(f, x, y, w, h):
        if f != 'front':
            return rgb('6e6654') if f in ('left', 'right') and y == 4 else None     # the cord round the head
        if y in (0, 7) and x in (0, 7):
            return None
        if y in (3, 4) and x in (1, 2, 5, 6):
            return rgb('0b0714')                                                     # the eyes are shut holes
        return ramp(BONE, quantize(0.55 + n[y][x] * 0.4 - (0.2 if x in (0, 7) or y in (0, 7) else 0.0), 5))
    box_uv(img, 0, 0, 8, 8, 8, mask)
    def cloth(ox, oy):
        def paint(f, x, y, w, h):
            c = ramp(weave, quantize(n[(oy + y) % 32][(ox + x) % 64] * 0.7 + 0.15 + (0.15 if (x + y) % 4 == 0 else 0.0), 5))
            if (x - y) % 6 == 0:
                c = mix(c, rgb('c9bcf4'), 0.35)                                      # the thread it is woven of shows
            return c
        return paint
    def body(f, x, y, w, h):
        c = cloth(16, 16)(f, x, y, w, h)
        if f == 'front' and x in (3, 4):
            return rgb('ffb93a') if y == 0 else None if y >= 2 else c               # clasped at the throat, open below
        return c
    box_uv(img, 16, 16, 8, 12, 4, body)
    box_uv(img, 40, 16, 4, 12, 4, lambda f, x, y, w, h: cloth(40, 16)(f, x, y, w, h) if y < 8 and f != 'bottom' else None)
    return img
armor = os.path.join(OUT, '..', '..', 'minecraft', 'textures', 'models', 'armor')
os.makedirs(armor, exist_ok=True)
worn().save(os.path.join(armor, 'dreamrift_weave_layer_1.png'))
Image.new('RGBA', (64, 32), T).save(os.path.join(armor, 'dreamrift_weave_layer_2.png'))

out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'build', 'sheets')
os.makedirs(out, exist_ok=True)
sheet([MISC[k] for k in MISC if k.startswith('item/') or k.startswith('block/') and 'belly' not in k], cols=5, scale=10).save(os.path.join(out, 'sheet6.png'))
sheet([MISC['entity/dream_eater'], MISC['entity/dream_eater_glow']], cols=2, scale=5).save(os.path.join(out, 'sheet6_eater.png'))
sheet([MISC['block/belly_wall'], MISC['block/belly_seam'], MISC['entity/rift_bitten'], MISC['entity/rift_maw']], cols=4, scale=6).save(os.path.join(out, 'sheet6_more.png'))
print('textures 6:', len(MISC))
