"""«Under the bed»: the hand of the sixth night, told as in bed_mobs.py."""
import math
from bed_form import *
from bed_form import _hash
from form import Stuff


# ================================================================== the hand: a lost glove, and an arm in it that is not anybody's (but see bed_bogey.py: it is his other one)
T = lambda *a: [rgb(c) for c in a]
GLOVE = T('1b1e25', '2d3139', '40454f', '555b67', '6c7380', '858d99', 'a0a7b1', 'bcc2c9', 'd9dde0')
MITT = T('3a0a10', '5c1217', '84201f', 'aa302a', 'cb4839', 'e2684f', 'f18f70', 'fab798', 'fedcc4')
PELT = T('04040a', '08080f', '0e0e19', '151524', '1e1e31', '282841', '353554', '47486c', '60628c')
NAIL = T('1c1916', '3a332a', '5f5443', '8a7e64', 'b5aa8a', 'd9cfb0', 'f5efd8')


m = Model('hand', 256, 192)
# laid flat, its palm down: the wrist is at nought and the fingers point ahead (to -z). What is behind it is as long as it has to be
m.part('palm', None, (0, 18, 0))
m.box('palm', 'back', (-15, -7, -32), (30, 11, 32))
m.box('palm', 'heel', (-13, 3, -14), (26, 4, 14))
m.box('palm', 'knuckles', (-14, -9, -31), (28, 4, 8))
m.part('cuff', 'palm', (0, -1, 0))
m.box('cuff', 'band', (-14, -8, 0), (28, 14, 12), grow=0.4)
m.box('cuff', 'frill', (-16, -10, 9), (32, 18, 5))
for j, (x, z, wide, a, b, yaw) in enumerate(((-11.4, -31, 7, 19, 16, 9), (-3.8, -33, 8, 23, 19, 2), (4.2, -32, 8, 21, 18, -4), (11.6, -30, 7, 16, 14, -11))):
    m.part(f'finger{j}', 'palm', (x, -2, z), (10, yaw, 0))
    m.box(f'finger{j}', f'near{j}', (-wide / 2, -4, -a), (wide, 8, a))
    m.part(f'mid{j}', f'finger{j}', (0, 0, -a + 1), (26, 0, 0))
    m.box(f'mid{j}', f'far{j}', (-wide / 2 + 0.5, -3.5, -b), (wide - 1, 7, b))
    m.box(f'mid{j}', f'cap{j}', (-wide / 2 + 0.2, -3.8, -b - 1), (int(wide - 1), 7, 7), grow=0.25)
    m.part(f'claw{j}', f'mid{j}', (0, -1, -b), (24, 0, 0))
    m.box(f'claw{j}', f'nail{j}', (-1.5, -1.5, -9), (3, 3, 10))
m.part('thumb', 'palm', (14, 0, -10), (8, -52, 0))
m.box('thumb', 'ball', (-4, -4, -16), (9, 9, 17))
m.part('thumb2', 'thumb', (0.5, 0, -15), (14, 24, 0))
m.box('thumb2', 'top', (-3.5, -3.5, -14), (7, 8, 14))
m.box('thumb2', 'capt', (-3.8, -3.8, -15), (7, 8, 6), grow=0.25)
m.part('clawt', 'thumb2', (0, 0, -14), (20, 0, 0))
m.box('clawt', 'nailt', (-1.5, -1.5, -8), (3, 3, 9))
# a piece of the arm, which is drawn as many times as it takes to get from under the bed to here
m.part('arm', None, (0, 16, 14))
m.box('arm', 'fur', (-10, -9, 0), (20, 18, 16))
# (hair that stands away from it on every side, its tips toward the hand; and the same over the edge of the cuff)
for of, name, (hx, hy), z, long, tilt in (('arm', 'hair', (10, 9), 16, 15, 13), ('cuff', 'fringe', (15.5, 8.5), 14, 12, 12)):
    # (what is below is what is above turned over, and so are the sides: so the pale side of the hair is always without)
    for side, (x, y, pitch, yaw, roll) in {'t': (0, -hy, -tilt, 0, 0), 'b': (0, hy, -tilt, 0, 180), 'l': (hx, 0, 0, -tilt, 0), 'r': (-hx, 0, 0, -tilt, 180)}.items():
        flat = side in 'tb'
        m.part(f'{name}_{side}', of, (x, y - (1 if of == 'cuff' else 0), z), (pitch, yaw, roll))
        own = f'{name}_{"t" if flat else "l"}'
        w = int(2 * (hx if flat else hy))
        m.box(f'{name}_{side}', f'{name}_{side}', (-w / 2, 0, -long) if flat else (0, -w / 2, -long), (w, 0, long) if flat else (0, w, long), **({'like': own} if own in m.at else {}))


@m.body
def _(f, g, v):
    size = lambda n: f.boxes[n][2:5]
    ramp = lambda r, i: r[max(0, min(len(r) - 1, i))]
    # knitted: ribs that run out to the ends of the fingers, and it bags where they bend
    wool = Stuff(GLOVE, round=0.45, contrast=0.8, grain=Knit('glove', 9, 0.0, 0.0, 0.0), rise=0.0, shade=0.45, lift=-0.05)
    f.lay('.*', wool)
    f.lay(['cap', 'band'], Stuff(MITT, round=0.40, contrast=0.65, grain=Knit('cap', 9, 0.0, 0.0, 0.0), rise=0.0, shade=0.40, lift=-0.15))
    f.lay(['nail'], Stuff(NAIL, round=0.5, contrast=1.0, grain=None, rise=0.0, shade=0.1, lift=0.05, solid=False))
    hair = {n: Locks(n, size(n), long, (3, 5), 9, dark=1.8, pale=1.7, tip=1.0, jag=1.2 if n in ('fur', 'frill') else 1.8, uneven=1.4 if n in ('fur', 'frill') else 3.0, lies='ahead', ragged=n not in ('fur', 'frill'))
            for n, long in (('fur', 8), ('frill', 5), ('hair_t', 11), ('hair_l', 11), ('fringe_t', 9), ('fringe_l', 9))}
    for n, c in hair.items():
        f.lay(n + '$', Stuff(PELT, round=0.0, contrast=0.35, grain=c, rise=0.0, shade=0.25, lift=-0.10, solid=n in ('fur', 'frill')))
    f.paint(only=set(f.first), tidy=False)
    for n, c in hair.items():
        f.over(c.cut, [n])
    again(f, ['hair_t', 'hair_l', 'fringe_t', 'fringe_l'], PELT, lambda t, i: ramp(PELT, i - 4) if t.face in ('bottom', 'right') else None)

    def ribs(t, i):
        if t.part in ('back', 'heel', 'knuckles', 'ball', 'top') or t.part[:4] in ('near', 'far0', 'far1', 'far2', 'far3'):
            if t.face == 'front':
                return None
            c, y = (t.fx, t.fy) if t.face in ('top', 'bottom') else (t.fy, t.fx)
            # two threads up, one down: the one that lies low is dark; and a stitch in it here and there is caught by the light
            k = -1 if c % 3 == 2 else 1 if c % 3 == 0 and _hash(c // 3, y // 3, 11) > 0.70 else -1 if c % 3 == 1 and _hash(c // 3, y // 3, 13) > 0.88 else 0
            if t.part[:3] in ('nea', 'far') and t.face == 'top' and y in (1, 2) and t.part[:3] == 'far':
                k -= 1                                                    # it bags at the joint
            return ramp(GLOVE, i + k) if k else None
    again(f, None, GLOVE, ribs)

    def pattern(t):
        """On the back of it a star, as on the mittens one is given at the turn of the year; and it is worn through at one knuckle, where somebody has begun to darn it."""
        if t.part == 'back' and t.face == 'top':
            x, z = abs(t.fx - 14.5), abs(t.fy - 17)
            if (x < 1 or z < 1 or abs(x - z) < 1 and x + z < 11 or abs(x + z - 8) < 1 and min(x, z) < 3) and x + z < 13 and not x + z < 2:
                return rgb('f3ead2') if (t.fx + t.fy) % 2 or x + z < 4 else rgb('d3c4a0')
            if t.fy in (3, 4, 29, 30) and (t.fx + (t.fy in (4, 30))) % 4 < 2:
                return MITT[5 if t.fy in (3, 29) else 4]
        if t.part == 'knuckles' and t.face == 'top':
            r = math.hypot(t.fx - 20, (t.fy - 3.5) * 1.3)
            if r < 3.0:
                return MITT[6] if (t.fx + 2 * t.fy) % 5 == 0 else PELT[(1, 3, 5)[(t.fx + t.fy) % 3]]
            if r < 4.2:
                return GLOVE[7]
        if t.part == 'band' and t.face not in ('front', 'back'):
            c = t.fx if t.face in ('top', 'bottom') else t.fy
            return None if c % 4 < 2 else 'low'
    f.over(lambda t: (lambda c: None if c == 'low' else c)(pattern(t)), ['back', 'knuckles'])
    again(f, ['band'], MITT, lambda t, i: ramp(MITT, i - 2) if pattern(t) == 'low' else ramp(MITT, i + 1))

    def tip(t, i):
        """At the ends the wool has come undone, and one sees what is in it; where the red begins there is a turned edge."""
        if t.face == 'front':
            return PELT[(1, 2, 4)[(t.fx + t.fy) % 3]] if min(t.fx, t.fy, t.fw - 1 - t.fx, t.fh - 1 - t.fy) > 0 else ramp(MITT, i - 2)
        if t.face == 'back':
            return None
        far = t.fy if t.face in ('top', 'bottom') else t.fx if t.face == 'right' else t.fw - 1 - t.fx       # from the hand
        c = t.fx if t.face in ('top', 'bottom') else t.fy
        long = t.fh if t.face in ('top', 'bottom') else t.fw
        if far >= long - 1 and _hash(c, 3, 19) > 0.55:
            return PELT[2]
        return ramp(MITT, i + (2 if far == 0 else -2 if far == 1 else -1 if c % 3 == 2 else 0))
    again(f, ['cap0', 'cap1', 'cap2', 'cap3', 'capt'], MITT, tip)

    def nails(t):
        if t.face in ('front', 'back'):
            return NAIL[5 if t.face == 'front' else 1]
        k = (t.lz + 9) / 10.0
        c = t.fx if t.face in ('top', 'bottom') else t.fy
        v = 6.4 - 5.6 * k + (0.8 if t.face == 'top' and c == 0 else -0.9 if c == 2 or t.face == 'bottom' else 0.0)
        return NAIL[max(0, min(6, int(round(v))))]
    f.over(nails, ['nail'])


SCALE['hand'] = 5
POSES['hand'] = [{'arm': {'move': (0, 0, 0)}}]
