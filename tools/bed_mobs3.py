"""«Under the bed»: the hand of the sixth night, told as in bed_mobs.py."""
import math
import numpy as np
from bed_form import *
from bed_form import _hash
from bed_mobs2 import ramp_, CREAM
from form import Stuff, noise3
from tone import at


def knit(pitch=6, seed=0):
    """Stitches: rows of small v's, up and down it."""
    def f(t, s):
        side = t.f >= 2
        v = ((t.fx + (t.fy % 2)) % 2) * 0.05 - ((t.fx // 2) % 2) * 0.03 + (noise3(t.p, 7.0, s) - 0.5) * 0.16
        return np.where(side, v, (noise3(t.p, 4.0, s) - 0.5) * 0.14)
    return f


# ================================================================== the hand: a lost glove, and an arm in it that is not anybody's
GLOVE = ramp_('1a1c22', '30343c', '4c525c', '6e7680', '969ea4', 'c0c6c8', 'e6eae8')
MITT = ramp_('3c0e18', '6c1c28', '9a3038', 'c24c4a', 'de7466', 'f2a48c')
PELT = ramp_('020206', '08080f', '11111c', '1c1c2c', '2a2a40', '3e3e5a', '5c5c7e')


def shag(pitch=2.2, depth=0.24, way=0.0):
    """Long hair that lies in tufts, each dark where it grows and paler at its end."""
    def f(t, seed):
        p = t.p
        across = np.where((t.f == 2) | (t.f == 4), p[:, 2], p[:, 0]) + p[:, 1] * way
        along = np.where(t.f < 2, p[:, 2], p[:, 1])
        lock = noise3(np.stack([across / pitch, along * 0.11, across * 0.1], 1), 1.0, seed)
        tip = ((along * 0.16 + lock * 3.0) % 1.0)
        return (lock - 0.5) * depth + (tip - 0.45) * depth * 0.75 + (noise3(p, 11.0, seed + 2) - 0.5) * 0.12
    return f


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
for side, (rot, at_) in enumerate((((0, 0, 0), (0, -9, 0)), ((0, 0, 180), (0, 9, 0)), ((0, 0, 90), (10, 0, 0)), ((0, 0, -90), (-10, 0, 0)))):
    m.part(f'tuft{side}', 'arm', at_, (rot[0], rot[1], rot[2]))
    m.box(f'tuft{side}', f'hair{side}', (-11, -6, 0), (22, 6, 18), **({} if side == 0 else {'like': 'hair0'}))


@m.body
def _(f, g, v):
    wool = Stuff(GLOVE, round=0.55, contrast=0.95, grain=knit(), rise=0.0, shade=0.40, lift=0.02)
    f.lay('.*', wool)
    f.lay(['cap'], wool.but(ramp=MITT, lift=0.06))
    f.lay('band', wool.but(ramp=MITT, lift=0.0))
    f.lay(['nail'], Stuff(ramp_('0a0a10', '1a1a22', '34343e', '5c5c66', '98989c', 'dcdad2'), round=0.5, contrast=1.1, grain=None, rise=0.0, shade=0.1, lift=0.05, solid=False))
    f.lay(['fur', 'hair', 'frill'], Stuff(PELT, round=0.5, contrast=0.9, grain=shag(), rise=0.0, shade=0.22, lift=0.05))
    f.lay('hair', Stuff(PELT, round=0.2, contrast=0.6, grain=shag(1.6, 0.3), rise=0.0, shade=0.0, lift=0.14, solid=False))
    f.paint(only=set(f.first))

    # rows of knitting on the back of it: a star, as on the mittens one is given at the turn of the year; and it is worn through at one knuckle
    def pattern(t):
        if t.part == 'back' and t.face == 'top':
            x, z = abs(t.fx - 14.5), abs(t.fy - 17)
            if (x < 1 or z < 1 or abs(x - z) < 1) and x + z < 13 and not (x + z < 2):
                return at(CREAM, 0.72 if (t.fx + t.fy) % 2 else 0.86)
            if t.fy in (3, 30) and t.fx % 4 < 2:
                return at(MITT, 0.6)
        if t.part == 'knuckles' and t.face == 'top' and math.hypot(t.fx - 20, (t.fy - 3.5) * 1.3) < 3.0:
            return at(PELT, 0.30 + 0.2 * _hash(t.fx, t.fy, 5))
        if t.part.startswith('band') and t.face not in ('front', 'back'):
            return -0.10 if (t.fx // 2) % 2 else 0.04
    f.over(pattern, ['back', 'knuckles', 'band'])

    def tips(t):
        # at the ends the wool has come undone, and one sees what is in it
        if t.face == 'front' or t.fy > t.fh - 2 and False:
            return at(PELT, 0.22 + 0.3 * _hash(t.fx, t.fy, 9))
    f.over(tips, ['cap0', 'cap1', 'cap2', 'cap3', 'capt'])

    def nails(t):
        k = (t.fx if t.face == 'right' else t.fw - 1 - t.fx if t.face == 'left' else t.fy if t.face in ('top', 'bottom') else 9) / 9.0
        if t.face in ('left', 'right'):
            k = (t.lz + 9) / 10.0
        elif t.face in ('top', 'bottom'):
            k = (t.lz + 9) / 10.0
        return at(ramp_('0a0a10', '22222a', '4c4a4e', '8c867c', 'd4cab0', 'fbf4e0', n=24), max(0.0, min(1.0, 1.0 - k * 0.95)))
    f.over(nails, ['nail'])

    def hairs(t):
        if t.face not in ('front', 'back', 'top', 'bottom'):
            return 'clear'
        if t.face in ('front', 'back'):
            long = 6 * (0.35 + 0.65 * _hash(t.fx, 2 if t.face == 'front' else 3, 21))
            return 'clear' if t.fh - 1 - t.fy > long else None
        return 'clear'
    f.over(hairs, ['hair0'])
    f.over(lambda t: 'clear' if t.face == 'back' and False else (0.10 if _hash(t.fx, t.fy // 3, 31) > 0.72 else None), ['frill', 'fur'])


SCALE['hand'] = 5
POSES['hand'] = [{'arm': {'move': (0, 0, 0)}}]
