"""«The quiet hour»: two guards that are made after the Night Watchman's plans. The pillow thrower, put together out of the legs of a bed and a pair of braces, and the box that sings one to sleep and stands
on the feet of a bird. Told as the others are (bed_form.py); quiet_mobs.py writes their forms and skins along with theirs."""
import math
from bed_form import Model, SCALE, POSES
from px import rgb
from tone import tones, blend
from skin import Skin, cols, plain, soft, cloth, _hash, _smooth

CLEAR = (0, 0, 0, 0)
SIDES = ('right', 'front', 'left', 'back', 'top', 'bottom')
WOOD = tones('2a170e', '452a1a', '644026', '845734', 'a27148', 'bf8f64', 'd8b08a', n=9)
BRASS = tones('3e2206', '6a420e', '96691a', 'bf9128', 'dfb948', 'f3dd82', 'fff6cc', n=9)
BAND = cols('7a1f24', 'a83234', 'cf5a4e', 'e98a74')
CREAM = cols('a8977c', 'cbbd9e', 'e6dcc2', 'f7f1e0')
BLUE = cols('24355a', '37507f', '5474a6', '7f9ec8', 'b3cbe6')

# ================================================================== the pillow thrower
m = Model('thrower', 96, 64)
m.part('foot', None, (0, 24, 0))
# a stump out of a headboard, on three turned legs that stand apart
m.box('foot', 'plate', (-4, -7, -4), (8, 2, 8), WOOD, plain, round=0.06)
m.box('foot', 'hub', (-2, -9, -2), (4, 2, 4), BRASS, plain)
for k in range(3):
    m.part(f'spread{k}', 'foot', (0, -6, 0), (0, 120 * k, 0))
    m.part(f'leg{k}', f'spread{k}', (0, 0, -3.2), (-24, 0, 0))
    if k == 0:
        m.box('leg0', 'leg', (-1, 0, -1), (2, 6, 2), WOOD, plain, light=0.02)
        m.box('leg0', 'knob', (-1.5, 2, -1.5), (3, 2, 3), WOOD, plain, light=0.08)
        m.box('leg0', 'toe', (-1.5, 5.4, -1.5), (3, 1, 3), BRASS, plain)
    else:
        m.box(f'leg{k}', f'leg{k}', (-1, 0, -1), (2, 6, 2), like='leg')
        m.box(f'leg{k}', f'knob{k}', (-1.5, 2, -1.5), (3, 2, 3), like='knob')
        m.box(f'leg{k}', f'toe{k}', (-1.5, 5.4, -1.5), (3, 1, 3), like='toe')
# what turns: a post, a fork of two bedposts with balls on them, and a ratchet at the side
m.part('turns', None, (0, 15, 0))
m.box('turns', 'post', (-1.5, -4, -1.5), (3, 4, 3), WOOD, plain)
m.box('turns', 'cheek', (-3.5, -5, -2), (7, 2, 4), WOOD, plain, light=0.05)
m.part('yoke', 'turns', (0, -4.4, 0))
m.box('yoke', 'cross', (-6, -1.5, -1), (12, 2, 2), WOOD, plain, light=0.03)
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'arm_{side}', 'yoke', (5.6 * s_, -0.6, 0), (0, 0, 10 * s_))
    if s_ == 1:
        m.box('arm_l', 'arm', (-1, -9, -1), (2, 9, 2), WOOD, plain, light=0.05)
        m.box('arm_l', 'ring', (-1.5, -6.5, -1.5), (3, 1, 3), WOOD, plain, light=0.12)
        m.box('arm_l', 'ball', (-1.5, -12, -1.5), (3, 3, 3), BRASS, plain, round=0.14)
    else:
        m.box('arm_r', 'arm_', (-1, -9, -1), (2, 9, 2), like='arm', mirror=True)
        m.box('arm_r', 'ring_', (-1.5, -6.5, -1.5), (3, 1, 3), like='ring', mirror=True)
        m.box('arm_r', 'ball_', (-1.5, -12, -1.5), (3, 3, 3), like='ball', mirror=True)
m.part('wheel', 'yoke', (3.0, 0.6, 1.4))
m.box('wheel', 'wheel', (-0.5, -2, -2), (1, 4, 4), BRASS, plain)
m.part('crank', 'wheel', (0.8, 0, 0))
m.box('crank', 'crank', (-0.5, -0.5, 0), (1, 1, 4), BRASS, plain, light=-0.06)
m.part('spoon', 'yoke', (0, -0.8, 0.8))
m.box('spoon', 'beam', (-1, -8, -0.5), (2, 8, 1), WOOD, plain, light=-0.03)
m.box('spoon', 'cup', (-4, -9, -1.0), (8, 5, 1), WOOD, plain, light=0.06)

# ================================================================== the box that sings one to sleep
b = Model('lullabox', 96, 64)
b.part('legs', None, (0, 24, 0))
for s_, side in ((1, 'l'), (-1, 'r')):
    b.part(f'thigh_{side}', 'legs', (2.6 * s_, -7.4, 0.6), (-32, 0, 0))
    b.part(f'shank_{side}', f'thigh_{side}', (0, 3.4, 0), (56, 0, 0))
    b.part(f'claw_{side}', f'shank_{side}', (0, 4.2, 0), (-24, 0, 0))
    if s_ == 1:
        b.box('thigh_l', 'thigh', (-1, 0, -1), (2, 4, 2), BRASS, plain, light=0.03)
        b.box('shank_l', 'shank', (-0.5, 0, -0.5), (1, 5, 1), BRASS, plain, light=-0.04)
        b.box('claw_l', 'claw', (-1.5, -0.4, -3), (3, 1, 4), BRASS, plain)
    else:
        b.box('thigh_r', 'thigh_', (-1, 0, -1), (2, 4, 2), like='thigh', mirror=True)
        b.box('shank_r', 'shank_', (-0.5, 0, -0.5), (1, 5, 1), like='shank', mirror=True)
        b.box('claw_r', 'claw_', (-1.5, -0.4, -3), (3, 1, 4), like='claw', mirror=True)
b.part('case', None, (0, 17.4, 0))
b.box('case', 'case', (-6, -6, -4.5), (12, 6, 9), BLUE, plain)
b.box('case', 'lip', (-6.5, -6.6, -5), (13, 1, 10), WOOD, plain, light=0.06)
b.box('case', 'sole', (-6.5, -0.6, -5), (13, 1, 10), WOOD, plain, light=-0.04)
b.part('lid', 'case', (0, -6.4, 4.6), (-68, 0, 0))
b.box('lid', 'lid', (-6, -1.4, -9), (12, 2, 9), BLUE, plain, light=0.03)
b.part('drum', 'case', (-1.5, -6.2, 1.2))
b.box('drum', 'drum', (-3, -1, -1), (6, 2, 2), BRASS, plain, light=0.04)
b.part('stage', 'case', (3.2, -6.4, 0.8))
b.box('stage', 'stage', (-1.5, -0.6, -1.5), (3, 1, 3), BRASS, plain, light=0.08)
b.part('moon', 'stage', (0, -0.6, 0))
b.box('moon', 'pin', (-0.5, -2, -0.5), (1, 2, 1), BRASS, plain, light=-0.08)
b.box('moon', 'moon', (-2.5, -7, -0.5), (5, 5, 1), CREAM, plain)
b.part('key', 'case', (6.4, -3, 0))
b.box('key', 'stem', (0, -0.5, -0.5), (2, 1, 1), BRASS, plain, light=-0.08)
b.box('key', 'wing', (1.4, -1, -2.5), (1, 2, 5), BRASS, plain, light=0.05)


@m.paint
def _(s, v):
    for n in ('plate', 'leg', 'knob', 'post', 'cheek', 'cross', 'arm', 'ring', 'beam', 'cup'):
        w, h, d = s.boxes[n][2:5]
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            up = h > max(w, d)
            for y in range(fh):
                for x in range(fw):
                    a, q = (y, x) if up else (x, y)
                    g = (_smooth(a * 0.45, q * 1.8 + ord(n[0]), 17, 2.0) - 0.5) * 2.2
                    t = 4.4 + g + {'top': 1.4, 'bottom': -2.0, 'back': -0.4}.get(f, 0) + (0.9 if x == 0 or y == 0 else 0) - (1.1 if (x == fw - 1 and fw > 1) or (y == fh - 1 and fh > 1) else 0)
                    s.px[fx + x, fy + y] = WOOD[max(0, min(8, int(round(t))))]
    # a moon is sawn into the plate, as into the back of the watchman's chair; nails
    for x, y in ((3, 2), (2, 3), (2, 4), (3, 5), (4, 5), (4, 2)):
        s.put('plate', 'top', x, y, WOOD[1])
    for x in (0, 7):
        s.put('plate', 'front', x, 0, BRASS[7]); s.put('plate', 'back', x, 0, BRASS[6])
    # the bowl of the spoon is lined with quilted stuff
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('cup')[f]
        for y in range(fh):
            for x in range(fw):
                if 0 < x < fw - 1 and 0 < y < fh - 1:
                    s.px[fx + x, fy + y] = BAND[1 if (x + y) % 2 else 2]
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces('wheel')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = CLEAR if (x in (0, 3) and y in (0, 3)) else BRASS[7 if (x + y) % 2 == 0 and (x in (0, 3) or y in (0, 3)) else 3 if x in (1, 2) and y in (1, 2) else 5]


ROSES = """
............
.r..g..r..g.
.gr..rg..rg.
..g.g..g.g..
.r..r.g..r..
............"""


@b.paint
def _(s, v):
    # night-blue lacquer with a wreath painted on it, worn at the corners
    for n in ('case', 'lid'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    t = 1.6 + {'top': 0.8, 'bottom': -1.0, 'back': -0.3}.get(f, 0) + (0.8 if y == 0 else 0) + (_smooth(x, y, 31, 3) - 0.5) * 1.0
                    c = BLUE[max(0, min(4, int(round(t))))]
                    if x in (0, fw - 1) and y in (0, fh - 1): c = WOOD[5]
                    s.px[fx + x, fy + y] = c
    fx, fy, fw, fh = s.faces('case')['front']
    for y, line in enumerate(ROSES.strip('\n').split('\n')):
        for x, ch in enumerate(line):
            if ch != '.' and y < fh and x < fw:
                s.px[fx + x, fy + y] = rgb('e58a90') if ch == 'r' else rgb('7fb287')
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces('case')[f]
        for x, y in ((2, 2), (6, 2), (4, 3), (2, 4), (6, 4)):
            s.px[fx + x, fy + y] = CREAM[3 if (x, y) != (4, 3) else 2]
    # within the lid it is evening: stars, and a hill
    fx, fy, fw, fh = s.faces('lid')['bottom']
    for y in range(fh):
        for x in range(fw):
            c = blend(BLUE[0], rgb('6a4a86'), y / max(1, fh - 1) * 0.8)
            if (x * 7 + y * 11) % 23 == 0: c = CREAM[3]
            s.px[fx + x, fy + y] = c
    # what is in it: a comb of steel, wheels, and red felt
    fx, fy, fw, fh = s.faces('case')['top']
    for y in range(fh):
        for x in range(fw):
            c = BAND[0 if (x + y) % 2 else 1]
            if 1 <= x <= 7 and y == 5: c = cols('9aa3b2', 'd4dbe6')[x % 2]
            s.px[fx + x, fy + y] = c
    fx, fy, fw, fh = s.faces('lip')['top']
    for y in range(fh):
        for x in range(fw):
            if 0 < x < fw - 1 and 0 < y < fh - 1: s.px[fx + x, fy + y] = CLEAR
    for f in SIDES:
        fx, fy, fw, fh = s.faces('drum')[f]
        for y in range(fh):
            for x in range(fw):
                if (x * 5 + y * 3 + ord(f[0])) % 7 == 0: s.px[fx + x, fy + y] = BRASS[8]
    # a moon that turns, with its eyes shut
    for f in SIDES:
        fx, fy, fw, fh = s.faces('moon')[f]
        for y in range(fh):
            for x in range(fw):
                if f in ('front', 'back'):
                    d = math.hypot(x - 2, y - 2); e = math.hypot(x - (3.4 if f == 'front' else 0.6), y - 1.6)
                    s.px[fx + x, fy + y] = CLEAR if d > 2.6 or e < 1.5 else CREAM[3 if e > 2.4 else 2]
                else:
                    s.px[fx + x, fy + y] = CLEAR if (x + y) in (0, fw + fh - 2) else CREAM[1]
    s.put('moon', 'front', 1, 2, cols('6a5a48')[0]); s.put('moon', 'back', 3, 2, cols('6a5a48')[0])
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces('wing')[f]
        for y in range(fh):
            for x in range(fw):
                if x == 2: s.px[fx + x, fy + y] = BRASS[3]
    fx, fy, fw, fh = s.faces('claw')['top']
    for y in range(fh):
        for x in range(fw):
            if x == 1 and y > 1 or y == fh - 1 and x != 1 and fh > 3: s.px[fx + x, fy + y] = s.px[fx + x, fy + y]
    for f in ('top', 'bottom'):
        fx, fy, fw, fh = s.faces('claw')[f]
        for y in range(fh):
            for x in range(fw):
                far = fh - 1 - y if f == 'top' else y                       # from its toes back
                if far < 2 and x == 1 and False: pass
                if far < 2 and x % 2 == 1 and far == 0: s.px[fx + x, fy + y] = CLEAR


SCALE['thrower'] = 16
SCALE['lullabox'] = 16
