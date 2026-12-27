"""«The quiet hour»: whoever comes by night. Each is told once, here: its parts, the boxes they are made of and what each box is made of. From that come both the geometry
the game builds (quiet/client/QuietForms.java, written by this) and the skin it is drawn with, so the two cannot disagree.
    python3 tools/quiet_mobs.py            all of it
    python3 tools/quiet_mobs.py look out.png name ...   how they look, without the game"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import bed_form
from bed_form import Model, MODELS, SCALE, POSES
from px import rgb, mix
from tone import tones, blend
from skin import Skin, cols, plain, cloth, fur, stone, soft, thread, plates, smoke, _hash, _smooth

HERE = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'quiet', 'client', 'QuietForms.java')
CLEAR = (0, 0, 0, 0)
SIDES = ('right', 'front', 'left', 'back', 'top', 'bottom')

# ================================================================== the mosquito
# dusk-blue horn with chalk bands, as those have that come in at an open window; what it has drunk shines through its belly
HORN = cols('15131f', '211f30', '312f45', '46455f', '5f6080', '7d80a0')
CHALK = cols('7a7e98', '9fa4b8', 'c4c9d6', 'e4e8ee')
MEMB = cols('4a4560', '676283', '8a86a6', 'aeabc6', 'd0cfe0')
m = Model('mosquito', 64, 64)
m.part('body', None, (0, 13, 0))
m.box('body', 'thorax', (-2.5, -3, -3), (5, 5, 6), HORN, fur(2, 0.12), round=0.12)
m.part('hump', 'body', (0, -2.2, -0.4), (14, 0, 0))
m.box('hump', 'hump', (-2, -2.2, -2), (4, 2, 4), HORN, fur(2, 0.12), light=0.05, round=0.10)
m.part('head', 'body', (0, 0.4, -3.0), (20, 0, 0))
m.box('head', 'neck', (-0.5, -0.5, -0.8), (1, 1, 1), HORN, plain)
m.box('head', 'head', (-1, -1.2, -3), (2, 2, 3), HORN, plain, light=0.02)
m.box('head', 'eye', (0.3, -1.8, -3.3), (2, 3, 3), HORN, plain)
m.box('head', 'eye_', (-2.3, -1.8, -3.3), (2, 3, 3), like='eye', mirror=True)
m.part('sting', 'head', (0, 0.9, -2.8), (30, 0, 0))
m.box('sting', 'sting', (-0.5, -0.5, -10), (1, 1, 10), HORN, plain, light=0.05, grow=-0.18)
m.part('feeler_l', 'head', (0.7, -1.3, -2.9), (-30, -26, 0))
m.box('feeler_l', 'feeler', (-1, 0, -6), (3, 0, 6), HORN, plain)
m.part('feeler_r', 'head', (-0.7, -1.3, -2.9), (-30, 26, 0))
m.box('feeler_r', 'feeler_', (-2, 0, -6), (3, 0, 6), like='feeler', mirror=True)
# the belly in three lengths, each hung on the one before: empty it hangs down thin, full it is a lamp
m.part('belly_a', 'body', (0, 0.0, 2.6), (-30, 0, 0))
m.box('belly_a', 'belly_a', (-1.5, -1.5, 0), (3, 3, 5), HORN, plain, round=0.08)
m.part('belly_b', 'belly_a', (0, 0.1, 4.8), (-9, 0, 0))
m.box('belly_b', 'belly_b', (-1.5, -1.5, 0), (3, 3, 4), HORN, plain, round=0.08, grow=-0.12)
m.part('belly_c', 'belly_b', (0, 0.1, 3.7), (-9, 0, 0))
m.box('belly_c', 'belly_c', (-1, -1, 0), (2, 2, 3), HORN, plain, round=0.08)
# the wings: long and narrow, veined; they are drawn several times over at once, for nobody has ever seen them stand still
m.part('wing_l', 'body', (1.2, -3.6, -0.6), (0, 0, 0))
m.box('wing_l', 'wing', (0, 0, -2), (14, 0, 5), MEMB, plain)
m.part('wing_r', 'body', (-1.2, -3.6, -0.6), (0, 0, 0))
m.box('wing_r', 'wing_', (-14, 0, -2), (14, 0, 5), like='wing', mirror=True)
# six legs of three lengths, thin as hairs: thigh, shin, foot. (How they are held, says the game: they hang in the air, and stand when it sits)
for k, z in enumerate((-1.9, 0.0, 1.8)):
    for s, side in ((1, 'l'), (-1, 'r')):
        n = f'leg{k}_{side}'
        m.part(n, 'body', (2.0 * s, 1.4, z), (0, 0, 0))
        first = k == 0 and s == 1
        def limb(part, box, at, size, light=0.0):
            if first: m.box(part, box, at, size, HORN, plain, light=light, grow=-0.24)
            else: m.box(part, box + n, at, size, like=box, mirror=s < 0, grow=-0.24)
        limb(n, 'thigh', (0 if s > 0 else -8, -0.5, -0.5), (8, 1, 1), 0.05)
        m.part(f'shin{k}_{side}', n, (7.6 * s, 0, 0), (0, 0, 0))
        limb(f'shin{k}_{side}', 'shin', (0 if s > 0 else -9, -0.5, -0.5), (9, 1, 1))
        m.part(f'foot{k}_{side}', f'shin{k}_{side}', (8.6 * s, 0, 0), (0, 0, 0))
        limb(f'foot{k}_{side}', 'foot', (0 if s > 0 else -6, -0.5, -0.5), (6, 1, 1))


def legs(sits):
    """How its legs are held, in degrees: {part: rotation}. The same angles stand in MosquitoModel."""
    out = {}
    for k in range(3):
        for s, side in ((1, 'l'), (-1, 'r')):
            air = ((38, 34, 58), (-8, 62, 24), (-46, 30, 40))[k]          # yaw, how far the thigh hangs down, how far the shin
            sit = ((40, -30, 96), (-4, -34, 98), (-48, -26, 86))[k]
            yaw, a, b = [air[i] + (sit[i] - air[i]) * sits for i in range(3)]
            out[f'leg{k}_{side}'] = {'rot': (0, yaw * s, a * s)}
            out[f'shin{k}_{side}'] = {'rot': (0, 0, b * s)}
            out[f'foot{k}_{side}'] = {'rot': (0, 0, (14 + 16 * sits) * s)}
    return out


@m.paint
def _(s, v):
    ink, deep = rgb('06050b'), rgb('100d1a')
    # eyes: two black drops, without a bottom; one point of the moon in each
    for f in SIDES:
        fx, fy, fw, fh = s.faces('eye')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = ink if (x + y) % 2 or f != 'front' else deep
    s.put('eye', 'left', 0, 0, rgb('b9c2de')); s.put('eye', 'front', 1, 0, rgb('6d7596')); s.put('eye', 'top', 1, 1, rgb('3a3850'))
    # chalk bands: a lyre on the back of the hump, about every joint of the legs, at the root of each length of the belly
    for x, y in ((0, 0), (3, 0), (0, 1), (3, 1), (1, 2), (2, 2), (1, 3), (2, 3)):
        s.put('hump', 'top', x, y, CHALK[2 if y < 3 else 1])
    for f in ('left', 'right'):
        s.put('thorax', f, 2, 1, CHALK[1]); s.put('thorax', f, 3, 1, CHALK[1]); s.put('thorax', f, 2, 3, CHALK[0])
    for n in ('thigh', 'shin', 'foot'):
        for f in ('top', 'bottom', 'front', 'back'):
            fx, fy, fw, fh = s.faces(n)[f]
            for x in range(fw):
                band = {'thigh': (3, fw - 1), 'shin': (0, 4, 8), 'foot': (0, 1, 3)}[n]
                if x in band and f != 'back' or (f == 'back' and (fw - 1 - x) in band):
                    s.px[fx + x, fy] = CHALK[2 if f == 'top' else 1]
    for n in ('belly_a', 'belly_b', 'belly_c'):
        for f in ('right', 'left', 'top', 'bottom'):
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    along = x if f == 'left' else fw - 1 - x if f == 'right' else fh - 1 - y
                    if along == 0:
                        s.px[fx + x, fy + y] = CHALK[1 if f == 'bottom' else 2]
                    elif f == 'bottom' or f in ('left', 'right') and y == fh - 1:
                        # beneath, the skin is thin
                        s.px[fx + x, fy + y] = MEMB[2 if along % 2 else 3]
    # the sting: dark, and lighter towards its end
    for f in ('top', 'bottom', 'right', 'left'):
        fx, fy, fw, fh = s.faces('sting')[f]
        for y in range(fh):
            for x in range(fw):
                far = {'top': y, 'bottom': y, 'right': x, 'left': fw - 1 - x}[f]
                s.px[fx + x, fy + y] = HORN[4] if far > 6 else CHALK[0] if far in (5, 6) else HORN[2]
    # feathered feelers
    for f in ('top', 'bottom'):
        fx, fy, fw, fh = s.faces('feeler')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = HORN[3] if x == 1 else HORN[2] if (y + x // 2) % 2 == 0 and y < fh - 1 else CLEAR
    # the wings: a clear skin between veins, and a fringe
    for f in ('top', 'bottom'):
        fx, fy, fw, fh = s.faces('wing')[f]
        for y in range(fh):
            for x in range(fw):
                yy = y if f == 'top' else fh - 1 - y
                wide = 1 if x < 2 else 2 if x < 5 else 3 if x < 11 else 2 if x < 13 else 1
                mid = 2
                off = abs(yy - mid)
                if off * 2 > wide + 1:
                    c = CLEAR
                elif off * 2 >= wide or x == fw - 1:
                    c = MEMB[1][:3] + (225,)
                elif yy == mid and x < 11 or (x == 6 and yy == 1) or (x == 8 and yy == 3):
                    c = MEMB[2][:3] + (200,)
                else:
                    c = MEMB[4][:3] + (96,)
                s.px[fx + x, fy + y] = c


def mosquito_glow(sk):
    """What it has drunk: sleep, and that shines. On the belly only; how bright, says the game."""
    g = Skin(sk.w, sk.h); g.boxes = dict(sk.boxes)
    warm = tones('4a3a86', '7a6cc0', 'a9b2ee', 'd8e8ff', 'ffffff', n=7)
    for n, b in (('belly_a', 2), ('belly_b', 4), ('belly_c', 3)):
        for f in SIDES:
            fx, fy, fw, fh = g.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    along = {'left': x, 'right': fw - 1 - x, 'bottom': fh - 1 - y, 'top': fh - 1 - y}.get(f, 2)
                    d = math.hypot(x - (fw - 1) / 2, y - (fh - 1) / 2)
                    if along == 0 and f not in ('front', 'back'):
                        continue
                    g.px[fx + x, fy + y] = warm[max(0, min(6, int(b + 1.6 - d * 0.9 + (1 if f == 'bottom' else -1 if f == 'top' else 0))))]
    return g


m.glow = mosquito_glow

# ================================================================== the drop
# water out of a tap at night: dark at its rim and light within, and deep in it hangs the room, upside down
WATER = cols('1d4a7e', '2b6ca8', '3f92cc', '64b6e2', '98d8f0', 'd2f4fb')
m = Model('drop', 128, 64)
m.part('body', None, (0, 24, 0))
m.box('body', 'foot', (-4, -1, -4), (8, 1, 8), WATER, plain, light=-0.05)
# two boxes through one another make one body without corners; of each only that is painted which is not inside the other
m.box('body', 'long', (-5, -9, -6), (10, 8, 12), WATER, plain, round=0.14)
m.box('body', 'wide', (-6, -9, -5), (12, 8, 10), WATER, plain, round=0.14)
# it rounds off in low steps, and ends in a tip that hangs a little to one side
m.part('neck', 'body', (0, -9, 0))
m.box('neck', 'neck', (-4.5, -1, -4.5), (9, 1, 9), WATER, plain, light=0.05)
m.box('neck', 'crown', (-3, -2, -3), (6, 1, 6), WATER, plain, light=0.09)
m.part('throat', 'neck', (0, -2, 0), (0, 0, 5))
m.box('throat', 'throat', (-1.5, -1.6, -1.5), (3, 2, 3), WATER, plain, light=0.12)
m.part('tip', 'throat', (0, -1.6, 0), (0, 0, 16))
m.box('tip', 'tip', (-0.5, -2.2, -0.5), (1, 3, 1), WATER, plain, light=0.18)
m.part('room', 'body', (0, -4.8, 0))
m.box('room', 'room', (-3.5, -3, -3.5), (7, 6, 7), WATER, plain)
m.part('eye_l', 'body', (2.5, -4.6, -6.04))
m.box('eye_l', 'eye', (-1, -1.5, 0), (2, 3, 1), HORN, plain)
m.part('eye_r', 'body', (-2.5, -4.6, -6.04))
m.box('eye_r', 'eye_', (-1, -1.5, 0), (2, 3, 1), like='eye', mirror=True)

ROOM = """
fffffff
mbbbbmc
mqqqpmc
mmwwmmm
mmwomdd
ccccccc"""


@m.paint
def _(s, v):
    # water: one sees into its middle, and its rim is dark; what lies inside another box, or under one, is not painted
    how = {'foot': 210, 'long': 116, 'wide': 116, 'neck': 150, 'crown': 170, 'throat': 196, 'tip': 225}
    for n, a in how.items():
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    dx, dy = abs(x - (fw - 1) / 2) / (fw / 2), abs(y - (fh - 1) / 2) / (fh / 2)
                    rim = max(dx, dy)
                    c = s.px[fx + x, fy + y]
                    if n in ('long', 'wide'):
                        within = {'long': ('left', 'right'), 'wide': ('front', 'back')}[n]
                        if f in within and 0 < x < fw - 1:
                            c = CLEAR                                             # inside the other of the two
                        elif f in ('top', 'bottom'):
                            i, j = x - (fw - 1) / 2, y - (fh - 1) / 2
                            if n == 'wide' and abs(i) < 5 or max(abs(i), abs(j)) < (3.6 if f == 'top' else 3.6):
                                c = CLEAR
                            else:
                                c = c[:3] + (190,)
                        else:
                            low = y / (fh - 1)
                            c = c[:3] + (min(235, int(a * (0.72 + 0.55 * rim ** 3 + 0.25 * low))),)
                    elif f == 'bottom' and n != 'foot' or f == 'top' and n == 'foot':
                        c = CLEAR
                    elif f == 'top' and n in ('neck', 'crown') and rim < (0.62 if n == 'neck' else 0.4):
                        c = CLEAR
                    else:
                        c = c[:3] + (a,)
                    s.px[fx + x, fy + y] = c
    # where the light comes in, above on the left, and where it goes out again, below on the right: hard-edged, as on glass
    white, pale, out = rgb('ffffff', 236), rgb('d6f0f8', 210), rgb('9bdcec', 214)
    for n, f in (('long', 'front'), ('long', 'back'), ('wide', 'left'), ('wide', 'right')):
        for x, y, c in ((1, 1, white), (2, 1, white), (1, 2, pale), (8, 6, out), (7, 6, out), (8, 5, out)):
            s.put(n, f, x, y, c)
    for f in ('front', 'right', 'left', 'back'):
        s.put('neck', f, 1, 0, pale); s.put('neck', f, 2, 0, pale); s.put('throat', f, 0, 0, white); s.put('tip', f, 0, 0, white)
    # the room: a floor for a ceiling, a bed that hangs from it, a lamp-lit window, a door; it goes pale towards its rim
    pal = {'f': cols('3a2a22', '54402f', '6c543d'), 'm': cols('2a2c4a', '34375a', '40446a'), 'b': cols('7a2c38', '9a3c46', 'b45058'), 'q': cols('c8c2d0', 'dcd8e0', 'ece9ee'), 'p': cols('f2eef2', 'f8f6f8', 'ffffff'),
           'w': cols('ffd27a', 'ffe09a', 'ffefc0'), 'o': cols('fff2cc', 'fff6dc', 'fffbf0'), 'c': cols('1c1a30', '24223c', '2c2a48'), 'd': cols('52382a', '644634', '765540')}
    rows = ROOM.strip('\n').split('\n')
    for k, f in enumerate(('front', 'right', 'back', 'left')):
        for y in range(6):
            for x in range(7):
                q = rows[y][x if k % 2 == 0 else 6 - x]
                if k in (1, 3) and q in 'wod': q = 'm'
                c = pal[q][1 + (1 if _hash(x + k * 8, y, 5) > 0.72 else -1 if _hash(x + k * 8, y, 6) > 0.72 else 0)]
                edge = (x in (0, 6)) + (y in (0, 5))
                s.px[s.faces('room')[f][0] + x, s.faces('room')[f][1] + y] = c[:3] + ((255, 200, 120)[edge],)
    for f, q in (('top', 'f'), ('bottom', 'c')):
        fx, fy, fw, fh = s.faces('room')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = pal[q][1 if (x // 2 + y) % 2 else 0][:3] + (200,)
    # eyes: black and without a bottom, with one point of light
    for f in SIDES:
        fx, fy, fw, fh = s.faces('eye')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = rgb('05060c') if f == 'front' else CLEAR
    s.put('eye', 'front', 0, 0, rgb('0e1420')); s.put('eye', 'front', 1, 0, rgb('a9d9ea'))


# ================================================================== the quilt
# five lengths of patchwork, so that it can be drawn up, slide, hang and lie in a heap; on both sides of each a hem that hangs. In the colour of the bed it belongs to
DYE = [('white', 'c9cfd2', 'f2f5f5'), ('orange', 'c4570c', 'f79433'), ('magenta', '8f3486', 'd070c6'), ('light_blue', '2380b0', '62c3e6'), ('yellow', 'd69a18', 'fcd550'), ('lime', '4f8f16', '92cf3a'), ('pink', 'c96a88', 'f6b3c4'),
       ('gray', '2f3337', '565c61'), ('light_gray', '7c7c74', 'b0b0a8'), ('cyan', '0f6a74', '2ba6a8'), ('purple', '5a2090', '9548c8'), ('blue', '26298a', '4f57c4'), ('brown', '523018', '8a5a34'), ('green', '3a5012', '6c8a2c'),
       ('red', '821e1c', 'c8403a'), ('black', '121216', '34343c')]
CREAM = tones('a08a6c', 'c4ae8c', 'e2d2b2', 'f4ead2', 'fffaec', n=7)
# with what other colours each goes
WITH = {'white': ('light_blue', 'pink'), 'orange': ('brown', 'yellow'), 'magenta': ('purple', 'pink'), 'light_blue': ('blue', 'white'), 'yellow': ('orange', 'white'), 'lime': ('green', 'yellow'), 'pink': ('magenta', 'white'),
        'gray': ('light_gray', 'cyan'), 'light_gray': ('gray', 'white'), 'cyan': ('blue', 'lime'), 'purple': ('magenta', 'light_blue'), 'blue': ('light_blue', 'purple'), 'brown': ('orange', 'light_gray'), 'green': ('lime', 'brown'),
        'red': ('orange', 'pink'), 'black': ('gray', 'purple')}


def dyed(name):
    _, lo, hi = next(d for d in DYE if d[0] == name)
    return tones(blend(rgb(lo), rgb('140c24'), 0.42), lo, blend(rgb(lo), rgb(hi), 0.5), hi, blend(rgb(hi), rgb('fffaf0'), 0.45), n=7)


m = Model('quilt', 64, 64)
m.variants = 16
m.part('all', None, (0, 0, 0))
for i in range(5):
    m.part(f'seg{i}', 'all', (0, 0, i * 5))
    m.box(f'seg{i}', f'top{i}', (-9, -1, -2.5), (18, 2, 5), lambda v: dyed(DYE[v][0]), plain)
    for s, side in ((1, 'l'), (-1, 'r')):
        m.part(f'hem{i}_{side}', f'seg{i}', (8.6 * s, -0.4, 0))
        if i == 0 and s == 1:
            m.box(f'hem{i}_{side}', 'hem', (0, -0.5, -2.5), (4, 1, 5), lambda v: dyed(DYE[v][0]), plain)
        else:
            m.box(f'hem{i}_{side}', f'hem{i}{side}', (0 if s > 0 else -4, -0.5, -2.5), (4, 1, 5), like='hem', mirror=s < 0)


@m.paint
def _(s, v):
    own = dyed(DYE[v][0]); a, b = (dyed(n) for n in WITH[DYE[v][0]])
    # which stuff each patch is of, three by five: 0 the bed's own, 1 and 2 what goes with it, 3 cream; and how it is woven
    stuff = ((0, 3, 1), (2, 0, 3), (3, 1, 0), (0, 2, 3), (1, 0, 2))
    weave = ((0, 1, 0), (2, 3, 0), (4, 0, 1), (0, 1, 2), (3, 4, 0))
    for i in range(5):
        fx, fy, fw, fh = s.faces(f'top{i}')['top']
        for y in range(fh):
            for x in range(fw):
                row = fh - 1 - y if False else y
                col = x // 6; px_, py = x % 6, row
                r = (own, a, b, CREAM)[stuff[i][col]]; w = weave[i][col]; t = 4
                if w == 1: t = 4 if (px_ + py) % 2 else 3                          # checked
                elif w == 2: t = 5 if px_ % 3 == 1 else 4                           # striped
                elif w == 3: t = 6 if (px_ % 3, py % 3) == (1, 1) else 4            # with dots
                elif w == 4: t = 4 if py % 2 else 3                                 # striped across
                r2 = r
                if px_ == 0 or py == 0: t = max(1, t - 2)                          # the seam lies deeper
                elif px_ == 5 or py == 4: t = min(6, t + 1)                         # and the stuff swells beside it
                if (px_ == 0 and py % 2 == 1) or (py == 0 and px_ % 2 == 1): r2, t = CREAM, 4   # stitches
                s.px[fx + x, fy + y] = r2[t]
        for f in ('bottom', 'left', 'right', 'front', 'back'):
            fx, fy, fw, fh = s.faces(f'top{i}')[f]
            for y in range(fh):
                for x in range(fw):
                    s.px[fx + x, fy + y] = CREAM[(4 if (x + y) % 5 else 3) - (2 if f == 'bottom' else 0)] if f == 'bottom' else own[3 if y == 0 else 2]
    for f in SIDES:
        fx, fy, fw, fh = s.faces('hem')[f]
        for y in range(fh):
            for x in range(fw):
                far = x if f in ('top',) else fw - 1 - x if f == 'bottom' else 1
                if f == 'top': c = own[4] if far < 2 else blend(own[5], CREAM[4], 0.55) if far == 2 and y % 2 else own[3] if far == 2 else own[2]
                elif f == 'bottom': c = CREAM[3]
                else: c = own[2]
                s.px[fx + x, fy + y] = c


# ================================================================== the creak
# a man of floorboards: grey with age where feet have gone, darker at the edges, nailed; where his eyes would be two knots have fallen out
BOARD = cols('33281f', '4a3b2e', '64513f', '7d6852', '958069', 'ad9983', 'c4b29c')
NAIL = cols('26262c', '4a4b54', '74767f', 'a3a5ac')
m = Model('creak', 64, 64)
m.part('hips', None, (0, 11, 0))
m.part('body', 'hips', (0, 0, 0), (6, 0, 0))
for k, (x, h, w, d, z, roll) in enumerate(((-4.2, 11, 3, 2, -0.9, 3), (-1.4, 12, 3, 2, -1.3, -2), (1.5, 11, 3, 2, -0.8, 2))):
    m.part(f'board{k}', 'body', (x + w / 2, 0, z), (0, 0, roll))
    m.box(f'board{k}', f'board{k}', (-w / 2, -h, 0), (w, h, d), BOARD, plain, light=(0.0, 0.05, -0.04)[k])
m.box('body', 'batten', (-4.5, -9, 0.9), (9, 2, 1), BOARD, plain, light=-0.08)
m.part('head', 'body', (0.3, -11.6, -0.4), (0, 0, 5))
m.box('head', 'neck', (-1, -2, -0.5), (2, 3, 1), BOARD, plain, light=-0.10)
m.box('head', 'head', (-3.5, -7.5, -1.2), (7, 6, 2), BOARD, plain, light=0.06)
for s_, side in ((1, 'l'), (-1, 'r')):
    first = s_ == 1
    def bar(part, name, at, size, **kw):
        if first: m.box(part, name, at, size, BOARD, plain, **kw)
        else: m.box(part, name + '_', (-at[0] - size[0], at[1], at[2]), size, like=name, mirror=True)
    m.part(f'arm_{side}', 'body', (4.4 * s_, -10.4, 0), (4, 0, -7 * s_))
    bar(f'arm_{side}', 'upper', (-1, -0.5, -0.5), (2, 9, 1), light=0.02)
    m.part(f'fore_{side}', f'arm_{side}', (0, 8, 0), (-16, 0, 3 * s_))
    bar(f'fore_{side}', 'fore', (-1, 0, -0.6), (2, 9, 1), light=-0.02)
    bar(f'fore_{side}', 'splint', (-1, 8.6, -0.1), (2, 4, 0), light=0.05)
    m.part(f'leg_{side}', 'hips', (2.0 * s_, -0.5, 0), (0, 0, -2 * s_))
    bar(f'leg_{side}', 'thigh', (-1, 0, -1), (2, 7, 2), light=-0.02)
    m.part(f'shin_{side}', f'leg_{side}', (0, 6.6, 0), (3, 0, 2 * s_))
    bar(f'shin_{side}', 'shin', (-1, 0, -0.6), (2, 6, 1), light=0.0)
    m.part(f'foot_{side}', f'shin_{side}', (0, 5.9, 0), (-3, -8 * s_, 0))
    bar(f'foot_{side}', 'foot', (-1.5, 0, -5), (3, 1, 7), light=0.03)


@m.paint
def _(s, v):
    # the grain runs along every board; its ends are dark, its edge is worn light
    for n in list(s.boxes):
        w, h, d = s.boxes[n][2:5]
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            along_x = n == 'batten' or n == 'head' or n == 'foot' and f in ('left', 'right')
            for y in range(fh):
                for x in range(fw):
                    a, b, long = (x, y, fw) if along_x else (y, x, fh)
                    g = (_smooth(a * 0.45, b * 1.7 + ord(n[0]) * 3, len(n) + 7, 2.2) - 0.5) * 1.9 + (_hash(b, len(n), 5) - 0.5) * 1.1
                    t = 3.2 + g + (0.9 if b == 0 else 0) - (1.0 if b == (fh if along_x else fw) - 1 and (fh if along_x else fw) > 1 else 0) - (1.3 if a in (0, long - 1) and long > 5 else 0)
                    t += {'top': 0.8, 'bottom': -1.6, 'back': -0.7}.get(f, 0)
                    s.px[fx + x, fy + y] = BOARD[max(0, min(6, int(round(t))))]
    for n, spots in (('board0', ((1, 1), (1, 9))), ('board1', ((1, 1), (1, 10))), ('board2', ((1, 1), (1, 9))), ('batten', ((1, 1), (7, 0))), ('upper', ((0, 0), (1, 8))), ('fore', ((1, 0),)), ('thigh', ((0, 0),)), ('foot', ())):
        for x, y in spots:
            s.put(n, 'front' if n != 'batten' else 'back', x, y, NAIL[2]); s.put(n, 'front' if n != 'batten' else 'back', x, y + 1, NAIL[0]) if y + 1 < s.boxes[n][3] else None
    # the face: two knots gone from the board, with rings about them, and a split that will do for a mouth
    ink, dark = rgb('050407'), rgb('1a130f')
    for x0 in (1, 4):
        for x in (0, 1):
            for y in (1, 2):
                s.put('head', 'front', x0 + x, y, ink)
        s.put('head', 'front', x0, 3, dark); s.put('head', 'front', x0 + 1, 0, BOARD[1]); s.put('head', 'front', x0, 0, BOARD[2])
        s.put('head', 'back', 6 - x0, 1, ink); s.put('head', 'back', 5 - x0, 1, ink)
    for x, y in ((1, 5), (2, 4), (3, 5), (4, 4), (5, 5)):
        s.put('head', 'front', x, y, ink)
    s.put('head', 'front', 0, 0, NAIL[2]); s.put('head', 'front', 6, 5, NAIL[1])
    # splinters for fingers
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('splint')[f]
        for y in range(fh):
            for x in range(fw):
                keep = (x == 0 and y < 4) or (x == 1 and y < 3)
                s.px[fx + x, fy + y] = BOARD[4 if y < 2 else 3] if keep else CLEAR


# ================================================================== the thought
# a tangle of scrawl: a black heart, a cage of loops about it, and loops flung out on three sheets
INK = cols('07060d', '100e1c', '1b182c', '2a2642', '433d63')
m = Model('thought', 128, 64)
m.part('heart', None, (0, 16, 0), (18, 30, 12))
m.box('heart', 'heart', (-3.5, -3.5, -3.5), (7, 7, 7), INK, plain)
m.part('cage', None, (0, 16, 0), (-24, 14, 38))
m.box('cage', 'cage', (-5, -5, -5), (10, 10, 10), INK, plain)
for k, r in enumerate(((0, 0, 0), (0, 90, 0), (90, 0, 0))):
    m.part(f'loop{k}', None, (0, 16, 0), r)
    m.box(f'loop{k}', f'loop{k}', (-8, -8, 0), (16, 16, 0), INK, plain)


def scrawl(w, h, seed, turns, thick=0.55, wide=0.96):
    """A line that is never taken off the paper: round and round, never twice the same way. {(x, y): how dark}"""
    out = {}
    n = turns * 90
    for i in range(n):
        a = i / 90 * 2 * math.pi
        r = 0.42 + 0.30 * math.sin(a * (0.37 + 0.11 * (seed % 3)) + seed) + 0.24 * math.sin(a * 1.93 + seed * 2.1)
        sq = 0.62 + 0.38 * math.sin(a * 0.21 + seed)
        ph = a + 0.8 * math.sin(a * 0.31 + seed)
        x = (w - 1) / 2 * (1 + wide * r * math.cos(ph)); y = (h - 1) / 2 * (1 + wide * r * sq * math.sin(ph))
        k = (int(round(x)), int(round(y)))
        if 0 <= k[0] < w and 0 <= k[1] < h:
            out[k] = i / n
    return out


@m.paint
def _(s, v):
    for f in SIDES:
        fx, fy, fw, fh = s.faces('heart')[f]
        line = scrawl(fw, fh, ord(f[0]) + 3, 5)
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = INK[3 if (x, y) in line and line[x, y] > 0.55 else 2 if (x, y) in line else 0]
        fx, fy, fw, fh = s.faces('cage')[f]
        line = scrawl(fw, fh, ord(f[1]) + 9, 5)
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = INK[1 + int(line[x, y] * 3.2)] if (x, y) in line else CLEAR
    for k in range(3):
        for f in ('front', 'back'):
            fx, fy, fw, fh = s.faces(f'loop{k}')[f]
            line = scrawl(fw, fh, 21 + k * 5, 4)
            for y in range(fh):
                for x in range(fw):
                    q = (x if f == 'front' else fw - 1 - x, y)
                    s.px[fx + x, fy + y] = INK[min(4, 1 + int(line[q] * 3.4))] if q in line else CLEAR


# ================================================================== the alarm clock
MINT = tones('123c40', '1e5e60', '2f8683', '55ada2', '8fd0c0', 'c8ecdc', n=9)
BRASS = tones('3e2206', '6a420e', '96691a', 'bf9128', 'dfb948', 'f3dd82', 'fff6cc', n=9)
DIALP = tones('8a7a60', 'b8a888', 'd8ccae', 'eee6ce', 'fbf7e6', n=6)
BOOT = cols('1e120c', '36221a', '50352a', '6e4d3c', '8c6852')
m = Model('alarm', 64, 64)
m.part('body', None, (0, 15.2, 0))
# the case: a drum on its side, laid from three boxes
for k, (w, h) in enumerate(((10, 4), (8, 8), (4, 10))):
    m.box('body', f'case{k}', (-w / 2, -h / 2, -2), (w, h, 4), MINT, plain, round=0.05, grow=0.012 * k)
m.part('dial', 'body', (0, 0, -2.06))
m.box('dial', 'dial', (-4, -4, 0), (8, 8, 0), DIALP, plain)
m.part('hour', 'body', (0, 0.3, -2.12))
m.box('hour', 'hour', (-0.5, -2.4, 0), (1, 3, 0), BOOT, plain)
m.part('minute', 'body', (0, 0.3, -2.16))
m.box('minute', 'minute', (-0.5, -3.4, 0), (1, 4, 0), BOOT, plain)
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'bell_{side}', 'body', (2.9 * s_, -4.3, 0), (0, 0, 27 * s_))
    if s_ == 1:
        m.box(f'bell_{side}', 'stem', (-0.5, -1, -0.5), (1, 1, 1), BRASS, plain, light=-0.1)
        m.box(f'bell_{side}', 'bell', (-2, -2.6, -2), (4, 2, 4), BRASS, plain, round=0.12)
        m.box(f'bell_{side}', 'cap', (-1, -3.5, -1), (2, 1, 2), BRASS, plain, light=0.10)
    else:
        m.box(f'bell_{side}', 'stem_', (-0.5, -1, -0.5), (1, 1, 1), like='stem', mirror=True)
        m.box(f'bell_{side}', 'bell_', (-2, -2.6, -2), (4, 2, 4), like='bell', mirror=True)
        m.box(f'bell_{side}', 'cap_', (-1, -3.5, -1), (2, 1, 2), like='cap', mirror=True)
    m.part(f'leg_{side}', None, (2.1 * s_, 19.2, 0.2))
    if s_ == 1:
        m.box(f'leg_{side}', 'leg', (-0.5, 0, -0.5), (1, 4, 1), BRASS, plain, light=-0.06)
        m.box(f'leg_{side}', 'boot', (-1.5, 3, -2.5), (3, 2, 4), BOOT, plain, round=0.08)
    else:
        m.box(f'leg_{side}', 'leg_', (-0.5, 0, -0.5), (1, 4, 1), like='leg', mirror=True)
        m.box(f'leg_{side}', 'boot_', (-1.5, 3, -2.5), (3, 2, 4), like='boot', mirror=True)
m.part('hammer', 'body', (0, -4.8, 0))
m.box('hammer', 'rod', (-0.5, -2.4, -0.5), (1, 3, 1), BRASS, plain, light=-0.12, grow=-0.15)
m.box('hammer', 'head', (-1, -3.6, -0.5), (2, 1, 1), BRASS, plain, light=0.08)
m.part('handle', 'body', (0, -5.2, 0))
m.box('handle', 'handle', (-3, -5.4, 0), (6, 5, 0), BRASS, plain)
m.part('key', 'body', (0, 0.6, 2.0))
m.box('key', 'shaft', (-0.5, -0.5, 0), (1, 1, 1), BRASS, plain, light=-0.1)
m.box('key', 'wings', (-2.5, -1, 0.9), (5, 2, 1), BRASS, plain, round=0.1)


@m.paint
def _(s, v):
    # enamel: a rim of brass before and behind, one hard light above, a chip where it has been dropped
    for k in range(3):
        n = f'case{k}'
        for f in ('front', 'back'):
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    d = math.hypot(x - (fw - 1) / 2, y - (fh - 1) / 2)
                    s.px[fx + x, fy + y] = BRASS[int(max(1, min(8, 5.6 - (x - (fw - 1) / 2) * 0.25 - (y - (fh - 1) / 2) * 0.42)))] if d > 3.6 else MINT[2]
    s.put('case0', 'left', 1, 1, MINT[8]); s.put('case0', 'left', 1, 2, MINT[7]); s.put('case2', 'top', 1, 1, MINT[8]); s.put('case2', 'top', 1, 2, MINT[7]); s.put('case1', 'top', 1, 1, MINT[7])
    s.put('case1', 'right', 2, 5, MINT[1]); s.put('case1', 'right', 2, 6, BOOT[3])
    fx, fy, fw, fh = s.faces('dial')['front']
    for y in range(fh):
        for x in range(fw):
            dx, dy = x - 3.5, y - 3.5
            d = math.hypot(dx, dy)
            s.px[fx + x, fy + y] = CLEAR if d > 4.4 else DIALP[5 if d < 3.2 and dx + dy < 1 else 4 if d < 3.7 else 3]
    for x, y in ((3, 0), (4, 0), (0, 3), (0, 4), (7, 3), (7, 4), (3, 7), (4, 7)):
        s.put('dial', 'front', x, y, rgb('5a4a3a'))
    ink = rgb('07060a')
    for x in (1, 5):
        for i in (0, 1):
            for y in (2, 3):
                s.put('dial', 'front', x + i, y, ink)
        s.put('dial', 'front', x + 1, 2, rgb('f4f1e6'))
    for x in (3, 4):
        s.put('dial', 'front', x, 6, ink)                              # its mouth is open: it is out of breath
    s.clear('dial', 'back')
    for n in ('hour', 'minute'):
        for f in ('front', 'back'):
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                s.px[fx, fy + y] = rgb('2a1a14' if n == 'hour' else '1a1210')
    s.put('bell', 'left', 1, 0, BRASS[8]); s.put('bell', 'top', 1, 1, BRASS[8]); s.put('bell', 'front', 1, 0, BRASS[8]); s.put('bell', 'front', 0, 0, BRASS[7])
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('handle')[f]
        for y in range(fh):
            for x in range(fw):
                on = (y == 0 and 1 <= x <= 4) or (y == 1 and x in (0, 1, 4, 5)) or (y >= 2 and x in (0, 5))
                s.px[fx + x, fy + y] = BRASS[6 if y == 0 else 5 if x < 3 else 3] if on else CLEAR
    for f in ('front', 'left', 'right', 'back'):
        fw = s.faces('boot')[f][2]
        for x in range(fw):
            s.put('boot', f, x, 1, BOOT[0])
    s.put('boot', 'top', 1, 1, rgb('e8dcc0')); s.put('boot', 'front', 1, 0, BOOT[4])


# ================================================================== the shadow, as it sits on somebody
DARK = cols('050409', '0a0812', '100d1c', '181428', '241e3a')
m = Model('shadow', 64, 64)
m.part('body', None, (0, 24, 0))
m.box('body', 'seat', (-5, -3, -4), (10, 3, 8), DARK, soft(4, 0.10), round=0.2)
m.part('back', 'body', (0, -2.6, 1.6), (34, 0, 0))
m.box('back', 'back', (-4, -7, -2), (8, 7, 4), DARK, soft(4, 0.10), round=0.2)
m.part('head', 'back', (0, -6.4, -0.6), (44, 0, 0))
m.box('head', 'head', (-2.5, -5, -2.5), (5, 5, 5), DARK, soft(4, 0.10), round=0.25)
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'arm_{side}', 'back', (4.0 * s_, -5.8, -0.6), (-62, 0, -10 * s_))
    if s_ == 1: m.box(f'arm_{side}', 'arm', (-1, -1, -1), (2, 10, 2), DARK, soft(4, 0.10))
    else: m.box(f'arm_{side}', 'arm_', (-1, -1, -1), (2, 10, 2), like='arm', mirror=True)
    m.part(f'hand_{side}', f'arm_{side}', (0, 8.6, 0), (52, 0, 0))
    if s_ == 1: m.box(f'hand_{side}', 'hand', (-2, 0, -0.5), (4, 6, 1), DARK, soft(4, 0.10))
    else: m.box(f'hand_{side}', 'hand_', (-2, 0, -0.5), (4, 6, 1), like='hand', mirror=True)
    m.part(f'knee_{side}', 'body', (3.6 * s_, -1.6, -2.6), (-20, -26 * s_, 0))
    if s_ == 1: m.box(f'knee_{side}', 'knee', (-1.5, -1.5, -7), (3, 3, 8), DARK, soft(4, 0.10), round=0.15)
    else: m.box(f'knee_{side}', 'knee_', (-1.5, -1.5, -7), (3, 3, 8), like='knee', mirror=True)


@m.paint
def _(s, v):
    # it has no face, and hardly a surface; only its rim is a little less black than the rest. Its fingers are long, and there are too many
    for n in list(s.boxes):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    rim = x in (0, fw - 1) or y in (0, fh - 1)
                    s.px[fx + x, fy + y] = DARK[max(0, min(4, int((2.4 if rim else 0.7) + (_smooth(x, y, len(n) + ord(f[0]), 3) - 0.5) * 2.2)))][:3] + (238,)
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('hand')[f]
        for y in range(fh):
            for x in range(fw):
                if y >= 2 and x in (1,) or y == 5 and x == 3:
                    s.px[fx + x, fy + y] = CLEAR


# ================================================================== the draught
# the wind as old charts have it: a face with its cheeks blown up, and nothing behind it but streaks
AIRC = tones('5a78a8', '7e9cc8', 'a6c0e2', 'cadcf2', 'e8f2fc', 'ffffff', n=8)
m = Model('draught', 64, 64)
m.part('head', None, (0, 14, 0))
m.box('head', 'head', (-3.5, -4, -2.5), (7, 8, 5), AIRC, soft(4, 0.10), round=0.16)
m.part('brow', 'head', (0, -2.6, -2.7))
m.box('brow', 'brow', (-3, -1, 0), (6, 2, 1), AIRC, plain, light=0.06)
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'cheek_{side}', 'head', (2.5 * s_, 1.1, -2.2))
    if s_ == 1: m.box(f'cheek_{side}', 'cheek', (-1.5, -1.5, -1.5), (3, 3, 3), AIRC, plain, light=0.05, round=0.12)
    else: m.box(f'cheek_{side}', 'cheek_', (-1.5, -1.5, -1.5), (3, 3, 3), like='cheek', mirror=True)
    m.part(f'lock_{side}', 'head', (3.4 * s_, -2.6, 0.6), (0, -18 * s_, 0))
    if s_ == 1: m.box(f'lock_{side}', 'lock', (0, -3, 0), (6, 7, 0), AIRC, plain)
    else: m.box(f'lock_{side}', 'lock_', (-6, -3, 0), (6, 7, 0), like='lock', mirror=True)
m.part('lips', 'head', (0, 2.2, -2.8))
m.box('lips', 'lips', (-1, -1, -1), (2, 2, 1), AIRC, plain, light=-0.05)
m.part('crest', 'head', (0, -4, 0.4), (-24, 0, 0))
m.box('crest', 'crest', (-3.5, -4, 0), (7, 5, 0), AIRC, plain)
for k in range(3):
    m.part(f'tail{k}', 'head', (0, (-2.0, 0.6, 2.6)[k], 2.2), ((8, -4, -14)[k], (-16, 10, -4)[k], 0))
    if k == 0: m.box('tail0', 'tail', (0, -2, 0), (0, 4, 16), AIRC, plain)
    else: m.box(f'tail{k}', f'tail{k}', (0, -2, 0), (0, 4, 16), like='tail')


@m.paint
def _(s, v):
    alpha = {'head': 150, 'brow': 170, 'cheek': 176, 'lips': 200}
    for n, a in alpha.items():
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    c = s.px[fx + x, fy + y]
                    thin = 0.35 if f == 'back' else 1.0
                    s.px[fx + x, fy + y] = c[:3] + (int(a * thin),)
    ink = rgb('0a0c16', 235)
    # eyes: narrowed with the effort, black, without a bottom
    for x in (1, 5):
        s.put('head', 'front', x, 3, ink); s.put('head', 'front', x + (0 if x == 5 else 1) - (1 if x == 5 else 0), 3, ink); s.put('head', 'front', x, 4, ink)
    s.put('cheek', 'front', 1, 1, rgb('f2b9c4', 170)); s.put('cheek', 'front', 2, 1, rgb('f2b9c4', 120)); s.put('cheek', 'front', 0, 0, rgb('ffffff', 220))
    for x in (0, 1):
        for y in (0, 1):
            s.put('lips', 'front', x, y, ink)
    # locks, crest and tail: long curls of air, thinning to nothing
    def curl(n, f, rowsf):
        fx, fy, fw, fh = s.faces(n)[f]
        for y in range(fh):
            for x in range(fw):
                v = rowsf(x, y, fw, fh)
                s.px[fx + x, fy + y] = AIRC[int(max(0, min(7, 3 + v * 4)))][:3] + (int(v * 190),) if v > 0.05 else CLEAR
    for f in ('front', 'back'):
        curl('lock', f, lambda x, y, w, h: (1 - (x if f == 'front' else w - 1 - x) / w) * (1.0 if (y + int(1.4 * math.sin((x if f == 'front' else w - 1 - x) * 0.9))) % 3 != 2 else 0.0))
        curl('crest', f, lambda x, y, w, h: ((y + 1) / h) * (1.0 if (x + y) % 3 != 1 else 0.0))
    for f in ('left', 'right'):
        curl('tail', f, lambda x, y, w, h: (1 - (x if f == 'left' else w - 1 - x) / w) ** 0.8 * (1.0 if y in ((1, 2) if (x // 4) % 2 else (0, 1, 3)) else 0.0))


SCALE.update({'mosquito': 14, 'drop': 12, 'quilt': 12, 'creak': 10, 'thought': 14, 'alarm': 16, 'shadow': 12, 'draught': 14})
_wings = {'wing_l': {'rot': (0, -18, -16)}, 'wing_r': {'rot': (0, 18, 16)}}
POSES.update({'mosquito': [dict(_wings, **legs(0)), dict(_wings, **legs(1), belly_a={'rot': (14, 0, 0)}, head={'rot': (24, 0, 0)}, body={'rot': (18, 0, 0)})], 'drop': [{}, {'neck': {'scale': (0.9, 1.35, 0.9)}, 'throat': {'scale': (0.86, 1.5, 0.86)}, 'tip': {'scale': (0.9, 1.4, 0.9)}, 'body': {'scale': (0.88, 1.1, 0.88)}}]})

import quiet_cock                                                       # (the First Cockerel, who is large enough for a file of his own)
import quiet_man                                                        # (the Night Watchman and his cart)
import quiet_guards                                                     # (two guards made after his plans)
import quiet_wards                                                      # (whoever comes for things, and a chick)



def write_java():
    body = '\n\n'.join(MODELS[n].java() for n in MODELS)
    text = '''package com.windykindy49.dreamrift.quiet.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Written by tools/quiet_mobs.py, which draws the skins as well: the forms of whoever comes by night. Not to be edited by hand. */
final class QuietForms {
    private QuietForms() {
    }

''' + body + '\n}\n'
    import re
    out = []
    for block in text.split('    static TexturedModelData '):
        for v in set(re.findall(r'ModelPartData (p_\w+) =', block)):
            if len(re.findall(r'\b' + v + r'\b', block)) == 1:
                block = block.replace(f'ModelPartData {v} = ', '')
        out.append(block)
    text = '    static TexturedModelData '.join(out)
    if 'Dilation(' not in text:
        text = text.replace('import net.minecraft.client.model.Dilation;\n', '')
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    if not os.path.exists(JAVA) or open(JAVA, encoding='utf-8').read() != text:
        open(JAVA, 'w', encoding='utf-8').write(text)


def skins():
    n = 0
    for name, m in MODELS.items():
        s = m.skin(0)
        for v in range(getattr(m, 'variants', 1)):
            m.skin(v).save(f'entity/quiet/{name}' + (f'_{v}' if hasattr(m, 'variants') else '') + '.png')
            n += 1
        if hasattr(m, 'glow'):
            m.glow(s).save(f'entity/quiet/{name}_glow.png')
            n += 1
        for more, f in getattr(m, 'more', {}).items():
            f(m.skin(0)).save(f'entity/quiet/{name}_{more}.png')
            n += 1
    print(n, 'skins of the quiet hour')


def look(out, names):
    sys.path.insert(0, os.path.join(HERE, 'preview'))
    from render import quads, draw
    rows = []
    for name in names:
        name, _, v = name.partition(':')
        m = MODELS[name]
        sk = m.skin(int(v or 0))
        tex = [(sk.img, False)] + ([(m.glow(sk).img, True)] if hasattr(m, 'glow') and os.environ.get('GLOW') else [])
        ims = []
        for p in POSES.get(name, [{}]):
            qs = quads(m.tree(p))
            for y, pt in ((-35, 18), (-90, 8), (180, 0), (145, 18)):
                ims.append(draw(qs, tex, yaw=y, pitch=pt, px=SCALE.get(name, 8), bg=(96, 92, 110, 255)))
        w, h = sum(i.width for i in ims) + 8 * len(ims), max(i.height for i in ims)
        r = Image.new('RGBA', (w, h), (96, 92, 110, 255)); x = 0
        for i in ims:
            r.paste(i, (x, h - i.height)); x += i.width + 8
        rows.append(r)
    W, H = max(r.width for r in rows), sum(r.height for r in rows)
    o = Image.new('RGB', (W, H), (96, 92, 110)); y = 0
    for r in rows:
        o.paste(r.convert('RGB'), (0, y)); y += r.height
    o.save(out); print(out, o.size)


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        look(sys.argv[2], sys.argv[3:] or list(MODELS))
    else:
        write_java()
        skins()
