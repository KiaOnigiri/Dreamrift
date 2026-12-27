"""«The quiet hour»: the First Cockerel. He is the end of the night himself: his body is the dark of it, stars and all, his neck is dawn, and the sun he has swallowed sits in his throat.
Told as the others are (bed_form.py); quiet_mobs.py writes his form and his skin along with theirs."""
import math
from bed_form import Model, SCALE, POSES
from px import rgb
from tone import tones, blend
from skin import Skin, cols, plain, soft, _hash, _smooth

CLEAR = (0, 0, 0, 0)
SIDES = ('right', 'front', 'left', 'back', 'top', 'bottom')
NIGHT = cols('080a18', '0e1228', '161c3c', '202a56', '2e3c74', '435595', '6379b8')
DAWN = cols('2a1b42', '4b2a5e', '7c3a70', 'b14e6e', 'dd7058', 'f39a4c', 'fdc865', 'ffe9a6')
COMB = tones('3c0a16', '6e1320', 'a02428', 'c93c34', 'e5644c', 'f79a7c', n=9)
HORN = tones('33200d', '5f401a', '94692c', 'c79a48', 'ecc97a', 'fbeab4', n=9)
SCALY = tones('3a2c12', '5e4a1e', '8a6f30', 'b3954a', 'd6bd72', n=8)
CLOTH = cols('8d8d95', 'a9a9b1', 'c6c6cc', 'dedee3', 'f1f1f4', 'ffffff')

m = Model('cockerel', 256, 160)
m.part('hips', None, (0, -1.7, 3))
m.part('body', 'hips', (0, -6, -2), (-10, 0, 0))
m.box('body', 'barrel', (-8, -8, -10), (16, 16, 20), NIGHT, plain, round=0.10)
m.box('body', 'breast', (-7, -9, -16), (14, 15, 7), NIGHT, plain, round=0.12)
m.box('body', 'rump', (-6, -9, 9), (12, 12, 7), NIGHT, plain, round=0.12)
m.box('body', 'crop', (-5, -6, -19), (10, 11, 4), DAWN, plain, round=0.10)
m.box('body', 'saddle', (-7, -9, 4), (14, 13, 12), DAWN, plain, light=0.02, grow=0.35)
# the neck, in three lengths: it is what he crows with
m.part('neck_a', 'body', (0, -8, -11), (22, 0, 0))
m.box('neck_a', 'neck_a', (-5.5, -8, -5.5), (11, 10, 11), DAWN, plain, round=0.08)
m.box('neck_a', 'cape_a', (-7, -4, -7), (14, 12, 14), DAWN, plain, light=0.04)
m.part('neck_b', 'neck_a', (0, -7, 0), (-14, 0, 0))
m.box('neck_b', 'neck_b', (-4.5, -7, -4.5), (9, 8, 9), DAWN, plain, round=0.08)
m.box('neck_b', 'cape_b', (-6, -4, -6), (12, 10, 12), DAWN, plain, light=0.06)
m.part('neck_c', 'neck_b', (0, -6, 0), (-12, 0, 0))
m.box('neck_c', 'neck_c', (-4, -6, -4), (8, 7, 8), DAWN, plain, round=0.08)
m.box('neck_c', 'cape_c', (-5, -3, -5), (10, 8, 10), DAWN, plain, light=0.08)
m.part('head', 'neck_c', (0, -5.5, 0), (14, 0, 0))
m.box('head', 'head', (-3.5, -6, -5.5), (7, 7, 9), DAWN, plain, round=0.06)
m.part('eye_l', 'head', (3.55, -3.4, -2.4))
m.box('eye_l', 'eye', (0, -1.5, -1.5), (0, 3, 3), HORN, plain)
m.part('eye_r', 'head', (-3.55, -3.4, -2.4))
m.box('eye_r', 'eye_', (0, -1.5, -1.5), (0, 3, 3), like='eye', mirror=True)
m.part('beak_up', 'head', (0, -1.6, -5.2))
m.box('beak_up', 'beak', (-2, -2, -5), (4, 3, 5), HORN, plain, round=0.05)
m.box('beak_up', 'nose', (-1, -1.6, -8), (2, 3, 3), HORN, plain, light=0.02)
m.box('beak_up', 'hook', (-0.5, 0.9, -8.2), (1, 2, 2), HORN, plain, light=-0.08)
m.part('beak_low', 'head', (0, -0.4, -5.0))
m.box('beak_low', 'jaw', (-1.5, 0, -5), (3, 2, 5), HORN, plain, light=-0.08)
m.part('sun', 'head', (0, 0.4, -3.6))
m.box('sun', 'sun', (-2, -2, -2), (4, 4, 4), HORN, plain)
# a comb of six points, the third of them the highest, each leaning a little farther back than the one before
m.part('comb', 'head', (0, -5.6, 0))
m.box('comb', 'ridge', (-1, -2, -6), (2, 3, 11), COMB, plain, light=-0.03)
for k, (z, h, a) in enumerate(((-5.0, 4, 14), (-3.0, 6, 6), (-0.8, 7, -4), (1.6, 6, -14), (3.6, 5, -26), (5.0, 3, -40))):
    m.part(f'point{k}', 'comb', (0, -1.6, z), (a, 0, 0))
    m.box(f'point{k}', f'point{k}', (-1, -h, -1), (2, h, 2), COMB, plain, light=0.02, grow=-0.1 if k % 2 else 0.0)
for s_, side in ((1, 'l'), (-1, 'r')):
    first = s_ == 1
    def bar(part, name, at, size, ramp=NIGHT, **kw):
        if first: m.box(part, name, at, size, ramp, plain, **kw)
        else: m.box(part, name + '_', (-at[0] - size[0], at[1], at[2]), size, like=name, mirror=True, grow=kw.get('grow', 0.0))
    m.part(f'wattle_{side}', 'head', (1.4 * s_, 0.6, -4.6), (0, 0, -5 * s_))
    bar(f'wattle_{side}', 'wattle', (-1, 0, -1.5), (2, 7, 3), COMB, light=0.0)
    m.part(f'lobe_{side}', 'head', (3.5 * s_, -0.6, 1.4))
    bar(f'lobe_{side}', 'lobe', (-0.4, 0, -1.5), (1, 4, 2), COMB, light=0.1)
    # a wing is an arm and a hand, with the long feathers behind them; shut, the arm hangs down his side and the hand is folded back along it
    m.part(f'wing_{side}', 'body', (8.2 * s_, -5.5, -8), (0, 0, 84 * s_))
    bar(f'wing_{side}', 'arm', (0, -1.5, -2), (14, 3, 8), light=0.03)
    bar(f'wing_{side}', 'arm_f', (0, 0, 5), (15, 0, 13), light=0.0)
    m.part(f'hand_{side}', f'wing_{side}', (15.0 * s_, -0.9, 0.5), (0, -97 * s_, 0))
    bar(f'hand_{side}', 'hand', (0, -1, -2), (15, 2, 6), light=0.03)
    bar(f'hand_{side}', 'hand_f', (0, 0, 3), (20, 0, 13), light=0.0)
    # legs
    m.part(f'thigh_{side}', 'hips', (4.6 * s_, 0, -0.5), (-6, 0, 0))
    bar(f'thigh_{side}', 'thigh', (-3, -3, -4), (6, 12, 8), light=-0.02, round=0.1)
    bar(f'thigh_{side}', 'trouser', (-3.5, 3, -4.5), (7, 8, 9), light=0.0)
    m.part(f'shank_{side}', f'thigh_{side}', (0, 8.5, 0.5), (6, 0, 0))
    bar(f'shank_{side}', 'shank', (-1.5, 0, -1.5), (3, 15, 3), SCALY, light=0.0)
    m.part(f'spur_{side}', f'shank_{side}', (-0.6 * s_, 9.5, 1.2), (24, 0, 0))
    bar(f'spur_{side}', 'spur', (-0.5, -0.5, 0), (1, 1, 5), HORN, light=0.04)
    m.part(f'foot_{side}', f'shank_{side}', (0, 14.5, 0))
    for k, yaw in enumerate((0, 27, -27)):
        m.part(f'toe{k}_{side}', f'foot_{side}', (0, 2.1, -0.5), (0, yaw * s_, 0))
        if first and k == 0:
            m.box(f'toe{k}_{side}', 'toe', (-1, -1.6, -9), (2, 2, 9), SCALY, plain)
            m.box(f'toe{k}_{side}', 'claw', (-0.5, -1.2, -12), (1, 2, 3), HORN, plain, light=-0.05)
        else:
            m.box(f'toe{k}_{side}', f'toe{k}{side}', (-1, -1.6, -9), (2, 2, 9), like='toe')
            m.box(f'toe{k}_{side}', f'claw{k}{side}', (-0.5, -1.2, -12), (1, 2, 3), like='claw')
    m.part(f'heel_{side}', f'foot_{side}', (0, 2.1, 0.5), (0, 180, 0))
    if first: m.box(f'heel_{side}', 'heel', (-1, -1.4, -6), (2, 2, 6), SCALY, plain)
    else: m.box(f'heel_{side}', 'heel_', (-1, -1.4, -6), (2, 2, 6), like='heel')
# the tail: seven sickles, each of three lengths, that go up and fall over; under them a fan of short stiff ones
m.part('tail', 'body', (0, -7, 14), (12, 0, 0))
SICKLES = ((0, 58, 0), (-9, 50, -8), (9, 50, 8), (-17, 38, -16), (17, 38, 16), (-24, 24, -26), (24, 24, 26))
for k, (yaw, pitch, roll) in enumerate(SICKLES):
    m.part(f'sickle{k}', 'tail', (yaw * 0.10, 0, 0), (pitch, yaw, roll))
    m.part(f'sickle{k}b', f'sickle{k}', (0, 0, 14.5), (-36, 0, 0))
    m.part(f'sickle{k}c', f'sickle{k}b', (0, 0, 12.5), (-42, 0, 0))
    if k == 0:
        m.box('sickle0', 'sickle', (-0.5, -3, 0), (1, 6, 15), NIGHT, plain)
        m.box('sickle0b', 'sickle_b', (-0.5, -3, 0), (1, 6, 13), NIGHT, plain)
        m.box('sickle0c', 'sickle_c', (0, -3, 0), (0, 6, 14), NIGHT, plain)
    else:
        m.box(f'sickle{k}', f'sickle{k}', (-0.5, -3, 0), (1, 6, 15), like='sickle', mirror=k % 2 == 1)
        m.box(f'sickle{k}b', f'sickle{k}b', (-0.5, -3, 0), (1, 6, 13), like='sickle_b', mirror=k % 2 == 1)
        m.box(f'sickle{k}c', f'sickle{k}c', (0, -3, 0), (0, 6, 14), like='sickle_c', mirror=k % 2 == 1)
for k, (yaw, pitch) in enumerate(((-13, 8), (0, 14), (13, 8))):
    m.part(f'stiff{k}', 'tail', (yaw * 0.16, 2.5, 0), (pitch, yaw, 0))
    if k == 0: m.box('stiff0', 'stiff', (-3, 0, 0), (6, 0, 13), NIGHT, plain)
    else: m.box(f'stiff{k}', f'stiff{k}', (-3, 0, 0), (6, 0, 13), like='stiff')
# what one throws over his head
m.part('cloth', 'head', (0, -7.2, -1.6))
m.box('cloth', 'cloth', (-5.5, 0, -9.5), (11, 14, 16), CLOTH, plain)


def along(f, x, y, w, h):
    """How far from his front a texel lies on this side of a box, and how far across."""
    return {'left': (x, y), 'right': (w - 1 - x, y), 'top': (h - 1 - y, x), 'bottom': (y, x), 'front': (0, x), 'back': (0, x)}[f]


def feathers(s, n, pal, wide=4, deep=4, base=2.0, faces=SIDES, seed=1, edge=1.5, run=lambda a, b: 0.0, down=False):
    """Small feathers laid like tiles: each lies over the root of the one behind it, light along its rim and dark where it comes out from under the last. down: they hang instead of pointing back."""
    for f in faces:
        fx, fy, fw, fh = s.faces(n)[f]
        for y in range(fh):
            for x in range(fw):
                if f in ('front', 'back') or down:
                    a, b, la, lb = y, x, fh, fw
                else:
                    a, b = along(f, x, y, fw, fh); la, lb = (fw, fh) if f in ('left', 'right') else (fh, fw)
                row = a // deep; bb = b + (row % 2) * (wide // 2); i, j = a % deep, bb % wide
                mid = abs(j - (wide - 1) / 2) / (wide / 2)
                tip = i - (deep - 1) + mid * mid * 1.6                        # its rim is a bow
                own = (_hash(row, bb // wide, seed) - 0.5) * 0.9
                t = base + own + run(a / max(1, la - 1), b / max(1, lb - 1)) + (edge if -0.9 < tip <= 0.35 else -0.9 if tip > 0.35 else -0.35 * (1 - i / deep)) + (0.25 if j == wide // 2 else 0)
                t += {'top': 0.6, 'bottom': -1.0, 'back': -0.5}.get(f, 0.0) - (0.0 if f in ('top', 'bottom') or down else 0.9 * (y / fh - 0.35))
                s.px[fx + x, fy + y] = pal[max(0, min(len(pal) - 1, int(round(t))))]


def vanes(s, n, pal, faces, count, base=2.0, tips=None, seed=5, shaft=1.2):
    """Long feathers side by side, with a shaft to each; they come out behind one another, and each ends in a point of its own."""
    for f in faces:
        fx, fy, fw, fh = s.faces(n)[f]
        for y in range(fh):
            for x in range(fw):
                # across the wing is x; from its bone back is y, but on its upper side the other way round
                a = fh - 1 - y if f == 'top' else y
                k = int(x * count / fw); w = fw / count; j = x - k * w; mid = abs(j - (w - 1) / 2) / (w / 2)
                long = fh - (_hash(k, 1, seed) * 1.6 + 0.4) - mid * 2.4 - (0 if tips is None else tips(k / max(1, count - 1)) * fh)
                if a >= long:
                    s.px[fx + x, fy + y] = CLEAR; continue
                t = base + (_hash(k, 2, seed) - 0.5) * 0.8 + (shaft if abs(j - (w - 1) / 2) < 0.6 else 0) - (1.0 if j < 0.9 else 0) + (0.7 if long - a < 2 else 0) - (0.8 if a < 2 else 0) + (_smooth(x, a, seed, 2.5) - 0.5) * 0.7
                if f == 'bottom': t -= 0.8
                s.px[fx + x, fy + y] = pal[max(0, min(len(pal) - 1, int(round(t))))]


def stars(s, n, many, seed, faces=('left', 'right', 'top', 'front', 'back')):
    """It is night on him, and here and there one sees a star."""
    for f in faces:
        fx, fy, fw, fh = s.faces(n)[f]
        for k in range(many):
            x, y = int(_hash(k, 1, seed + ord(f[0])) * (fw - 2)) + 1, int(_hash(k, 2, seed + ord(f[0])) * (fh - 2)) + 1
            if _hash(k, 3, seed) > 0.55:
                s.px[fx + x, fy + y] = rgb('dfe6ff')
                for i, j in ((1, 0), (0, 1), (-1, 0), (0, -1)):
                    q = (fx + x + i, fy + y + j)
                    if fx <= q[0] < fx + fw and fy <= q[1] < fy + fh and _hash(k, 4, seed) > 0.6:
                        s.px[q] = blend(s.px[q], rgb('8fa2dc'), 0.55)
            else:
                s.px[fx + x, fy + y] = rgb('8d9ed4')


def fringe(s, n, pal, base, faces=('left', 'right', 'front', 'back'), wide=3, seed=9, run=lambda v: 0.0, keep=0.35):
    """Hackles: long narrow feathers that hang all round, gold along their rims, and end one by one."""
    for f in SIDES:
        fx, fy, fw, fh = s.faces(n)[f]
        for y in range(fh):
            for x in range(fw):
                if f not in faces:
                    s.px[fx + x, fy + y] = CLEAR; continue
                k = x // wide; j = x % wide
                long = fh * (keep + (1 - keep) * (0.45 + 0.55 * _hash(k, ord(f[0]), seed))) - abs(j - (wide - 1) / 2) * 1.4
                if y >= long or y < 1 and _hash(k, 5, seed) > 0.5:
                    s.px[fx + x, fy + y] = CLEAR; continue
                t = base + run(y / fh) + (0.9 if j == wide // 2 else -0.5) + (1.0 if long - y < 2 else 0) + (_hash(k, 7, seed) - 0.5) * 0.9
                s.px[fx + x, fy + y] = pal[max(0, min(len(pal) - 1, int(round(t))))]


@m.paint
def _(s, v):
    # the night of his body: small feathers forward, larger ones back, and over the rump the first long ones, with a hem of blue
    feathers(s, 'barrel', NIGHT, 5, 5, 2.5, seed=11, run=lambda a, b: 0.8 * a)
    feathers(s, 'breast', NIGHT, 4, 4, 2.1, seed=12)
    feathers(s, 'rump', NIGHT, 5, 6, 3.0, seed=13)
    feathers(s, 'crop', DAWN, 4, 3, 2.0, seed=14, run=lambda a, b: 0.0, down=True)
    for n, k, q in (('barrel', 9, 21), ('breast', 4, 22), ('rump', 4, 23)):
        stars(s, n, k, q)
    # where the breast is, it dawns already: a glow from the crop on
    fx, fy, fw, fh = s.faces('breast')['front']
    for y in range(fh):
        for x in range(fw):
            d = math.hypot((x - (fw - 1) / 2) / 8.0, (y - 7) / 8.5)
            if d < 1.0:
                s.px[fx + x, fy + y] = blend(s.px[fx + x, fy + y], DAWN[2], (1 - d) * 0.7)
    # the neck: dawn, from violet at its root to gold at the cheek
    feathers(s, 'neck_a', DAWN, 4, 4, 2.6, seed=15, down=True, run=lambda a, b: -0.6 * a)
    feathers(s, 'neck_b', DAWN, 4, 3, 3.8, seed=16, down=True, run=lambda a, b: -0.4 * a)
    feathers(s, 'neck_c', DAWN, 3, 3, 4.9, seed=17, down=True, run=lambda a, b: -0.3 * a)
    feathers(s, 'head', DAWN, 3, 2, 5.2, seed=18)
    fringe(s, 'cape_a', DAWN, 3.6, seed=31, run=lambda v: 1.0 - 2.2 * v)
    fringe(s, 'saddle', DAWN, 3.2, faces=('left', 'right', 'back'), seed=34, run=lambda v: 1.4 - 2.6 * v, keep=0.3)
    fringe(s, 'cape_b', DAWN, 4.8, seed=32, run=lambda v: 1.0 - 1.8 * v)
    fringe(s, 'cape_c', DAWN, 5.8, seed=33, run=lambda v: 0.8 - 1.4 * v)
    # his face is bare skin
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces('head')[f]
        for y in range(fh):
            for x in range(fw):
                a, _b = along(f, x, y, fw, fh)
                d = math.hypot((a - 3.0) / 4.2, (y - 3.6) / 3.3)
                if d < 1.0:
                    s.px[fx + x, fy + y] = COMB[max(1, min(8, int(round(5.0 + (_smooth(x, y, 6, 2) - 0.5) * 2.0 - 2.4 * d * d + (0.8 if y < 2 else 0)))))]
    # the eye: a black well with a rim of gold. There is nothing in it, and one falls in
    ink = rgb('040307')
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces('eye')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = ink
    fx, fy, fw, fh = s.faces('head')['front']
    for x in range(fw):
        s.px[fx + x, fy + 1] = COMB[4]; s.px[fx + x, fy + 2] = COMB[3]
    # the beak: horn, worn light along its ridge, two nostrils, and inside it is lit
    for f in ('left', 'right'):
        s.put('beak', f, 2 if f == 'left' else 2, 0, HORN[1]); s.put('beak', f, 3 if f == 'left' else 1, 0, HORN[1])
    for n in ('beak', 'nose'):
        fx, fy, fw, fh = s.faces(n)['top']
        for y in range(fh):
            s.px[fx + fw // 2, fy + y] = HORN[8]; s.px[fx + fw // 2 - 1, fy + y] = HORN[7]
        fx, fy, fw, fh = s.faces(n)['bottom']
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = rgb('6e2a1c' if (x + y) % 3 else '8c3a24')
    fx, fy, fw, fh = s.faces('jaw')['top']
    for y in range(fh):
        for x in range(fw):
            s.px[fx + x, fy + y] = rgb('8c3a24' if x != 1 else 'c25a34')
    # comb and wattles: thick, with a bloom on their edges, darker towards the root
    for n in ['ridge'] + [f'point{k}' for k in range(6)] + ['wattle']:
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    up = 1 - y / max(1, fh - 1) if n != 'wattle' else y / max(1, fh - 1)
                    t = 3.0 + 2.6 * (up if n != 'ridge' else 0.3) + (_smooth(x + fx, y, 8, 1.8) - 0.5) * 2.2 + {'top': 1.2, 'bottom': -1.2, 'front': 0.3, 'back': -0.6}.get(f, 0)
                    s.px[fx + x, fy + y] = COMB[max(0, min(8, int(round(t))))]
    fx, fy, fw, fh = s.faces('wattle')['left']
    for f in ('left', 'right', 'front', 'back'):                               # they round off below
        fx, fy, fw, fh = s.faces('wattle')[f]
        if fw > 2: s.px[fx, fy + fh - 1] = CLEAR; s.px[fx + fw - 1, fy + fh - 1] = CLEAR
    for f in SIDES:
        fx, fy, fw, fh = s.faces('lobe')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = cols('b8b3c6', 'd8d4e2', 'f4f2f8')[2 if y in (1, 2) else 1 if y == 0 else 0]
    # wings: a shoulder of copper, a bar of blue that shines, and flights as dark as midnight
    for n, base in (('arm', 3.2), ('hand', 3.0)):
        feathers(s, n, NIGHT, 4, 3, base, faces=('top', 'bottom', 'front', 'back', 'left', 'right'), seed=41 if n == 'arm' else 42)
    fx, fy, fw, fh = s.faces('arm')['top']
    for y in range(fh):
        for x in range(fw):
            a = fh - 1 - y
            if a < 5 and x < 12:
                s.px[fx + x, fy + y] = blend(s.px[fx + x, fy + y], DAWN[4 if (x + a * 2) % 4 else 5], 0.72 - 0.05 * x)
            elif a >= 5:
                s.px[fx + x, fy + y] = cols('1d4a78', '2f7aa8', '5cb6cc', '9fe0dc')[(x + a) % 4 if x % 4 else 2]
    vanes(s, 'arm_f', NIGHT, ('top', 'bottom'), 5, 2.4, seed=43)
    vanes(s, 'hand_f', NIGHT, ('top', 'bottom'), 6, 1.9, tips=lambda k: 0.34 * abs(k - 0.45) ** 1.5, seed=44)
    for n in ('arm_f', 'hand_f'):                                              # a hem of dawn along the ends of the flights
        for f in ('top', 'bottom'):
            fx, fy, fw, fh = s.faces(n)[f]
            for x in range(fw):
                ys = [y for y in range(fh) if s.px[fx + x, fy + y][3]]
                if ys:
                    end = min(ys) if f == 'top' else max(ys); d = 1 if f == 'top' else -1
                    s.px[fx + x, fy + end] = DAWN[5]
                    if fy <= fy + end + d < fy + fh and 0 <= end + d < fh: s.px[fx + x, fy + end + d] = blend(s.px[fx + x, fy + end + d], DAWN[3], 0.8)
    # legs
    feathers(s, 'thigh', NIGHT, 4, 4, 2.4, seed=51, down=True)
    fringe(s, 'trouser', NIGHT, 3.0, seed=52, wide=3, keep=0.2)
    for f in SIDES:
        fx, fy, fw, fh = s.faces('shank')[f]
        for y in range(fh):
            for x in range(fw):
                t = 4.2 + (1.4 if y % 3 == 0 else -1.6 if y % 3 == 2 else 0) + (0.7 if x == 1 else -0.5) + {'front': 0.8, 'back': -1.0}.get(f, 0)
                s.px[fx + x, fy + y] = SCALY[max(0, min(7, int(round(t))))]
    for n in ('toe', 'heel'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    a = {'left': x, 'right': fw - 1 - x, 'top': fh - 1 - y, 'bottom': y}.get(f, 0)
                    t = 4.0 + (1.3 if a % 2 == 0 else -1.0) + {'top': 1.0, 'bottom': -2.0}.get(f, 0)
                    s.px[fx + x, fy + y] = SCALY[max(0, min(7, int(round(t))))]
    # the sickles: a shaft from end to end, barbs that slant off it, green where they catch the light, a hem of dawn at the last tip
    SHEEN = cols('070a16', '0d1730', '12304a', '1b5560', '2f8576', '7cc4a0')
    at = 0
    for n, L in (('sickle', 15), ('sickle_b', 13), ('sickle_c', 14)):
        for f in ('left', 'right', 'top', 'bottom', 'front', 'back'):
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    a = {'left': x, 'right': fw - 1 - x, 'top': fh - 1 - y, 'bottom': y}.get(f, 0) + at
                    whole = 42.0
                    if f in ('left', 'right'):
                        off = abs(y - 2.5) - 0.5; half = 2.6 * min(1.0, 0.55 + a / 14.0) * (1.0 if a < 33 else max(0.0, (whole - a) / 9.0) ** 0.7)
                        if n == 'sickle_c' and (off > half or off > 1 and (a + y) % 5 == 0 and a > 34):
                            s.px[fx + x, fy + y] = CLEAR; continue
                        t = (4.4 if off < 0.2 else 1.2 + 1.9 * (((a + int(off) * 2) % 5) / 4.0) + (0.9 if off > 1.6 else 0))
                        c = SHEEN[max(0, min(5, int(round(t))))]
                        if a > 35: c = blend(c, DAWN[5], min(1.0, (a - 35) / 7.0))
                    else:
                        c = SHEEN[2 if a % 3 else 3]
                    s.px[fx + x, fy + y] = c
        at += L
    vanes(s, 'stiff', NIGHT, ('top', 'bottom'), 2, 2.6, seed=61)
    # the sun
    for f in SIDES:
        fx, fy, fw, fh = s.faces('sun')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = rgb('fffbe6' if 0 < x < 3 and 0 < y < 3 else 'ffdf8a')
    # the cloth: folds from its crown down, a hem with a pattern, and it does not hang evenly
    for f in SIDES:
        fx, fy, fw, fh = s.faces('cloth')[f]
        for y in range(fh):
            for x in range(fw):
                if f == 'bottom':
                    s.px[fx + x, fy + y] = CLEAR; continue
                if f != 'top':
                    long = fh - 1.0 - 2.6 * _smooth(x, ord(f[0]), 71, 4)
                    if y > long:
                        s.px[fx + x, fy + y] = CLEAR; continue
                    fold = math.sin(x * 1.15 + ord(f[0])) * 0.9 * min(1.0, y / 5)
                    t = 3.4 + fold - y * 0.06 + (_smooth(x, y, 72, 3) - 0.5) * 0.8 - (1.8 if 2.4 < long - y < 3.6 else 0)
                else:
                    t = 4.6 + (_smooth(x, y, 73, 4) - 0.5) * 1.4
                s.px[fx + x, fy + y] = CLOTH[max(0, min(5, int(round(t))))]


def glow(sk):
    """What shines through him: the sun he has swallowed. Crop, neck and head from inside, as a hand before a lamp; how much of it at any moment, and where, says the game."""
    g = Skin(sk.w, sk.h); g.boxes = dict(sk.boxes)
    hot = tones('5a1408', 'a83a10', 'e2761e', 'ffb84a', 'ffe49a', 'fffbe0', n=12)
    for n, big in (('crop', 6.5), ('breast', 9.0), ('neck_a', 7.0), ('neck_b', 6.0), ('neck_c', 5.5), ('head', 6.0)):
        for f in SIDES:
            fx, fy, fw, fh = g.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    d = math.hypot(x - (fw - 1) / 2, y - (fh - 1) / 2) / big
                    vein = 0.30 if _smooth(x * 1.6, y * 0.7, ord(n[-1]) + ord(f[0]), 2.0) > 0.62 else 0.0
                    k = (1.0 - d) * (0.72 if f == 'back' else 1.0) - vein
                    if n == 'breast' and f != 'front': k *= 0.35
                    if k > 0.04:
                        g.px[fx + x, fy + y] = hot[max(0, min(11, int(k * 12)))]
    for n in ('beak', 'nose', 'jaw'):
        f = 'top' if n == 'jaw' else 'bottom'
        fx, fy, fw, fh = g.faces(n)[f]
        for y in range(fh):
            for x in range(fw):
                g.px[fx + x, fy + y] = hot[8 if (x + y) % 3 else 10]
    for f in SIDES:
        fx, fy, fw, fh = g.faces('sun')[f]
        for y in range(fh):
            for x in range(fw):
                g.px[fx + x, fy + y] = rgb('ffffff' if 0 < x < 3 and 0 < y < 3 else 'fff0b8')
    return g


m.glow = glow
OPEN = {f'{p}_{q}': r for q, s_ in (('l', 1), ('r', -1)) for p, r in (('wing', {'rot': (0, -8 * s_, -112 * s_)}), ('hand', {'rot': (0, 92 * s_, 0), 'move': (-1.8 * s_, 0, 0)}))}
SCALE['cockerel'] = 7
POSES['cockerel'] = [dict({'cloth': {'show': False}, 'sun': {'show': False}}),
    dict({'cloth': {'show': False}, 'beak_up': {'rot': (-14, 0, 0)}, 'beak_low': {'rot': (34, 0, 0)}, 'neck_a': {'rot': (-12, 0, 0)}, 'neck_b': {'rot': (-6, 0, 0)}, 'head': {'rot': (-10, 0, 0)}}, **OPEN)]
