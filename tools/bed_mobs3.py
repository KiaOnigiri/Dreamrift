"""«Under the bed»: the hand of the sixth night, told as in bed_mobs.py."""
import math
from bed_form import *
from bed_form import _hash

# ================================================================== the hand: a lost glove, and an arm in it that is not anybody's
m = Model('hand', 256, 192)
# laid flat, its palm down: the wrist is at nought and the fingers point ahead (to -z). What is behind it is as long as it has to be
m.part('palm', None, (0, 18, 0))
m.box('palm', 'back', (-15, -7, -32), (30, 11, 32))
m.box('palm', 'heel', (-13, 3, -14), (26, 4, 14))
m.box('palm', 'knuckles', (-14, -9, -31), (28, 4, 8))
m.part('cuff', 'palm', (0, -1, 0))
m.box('cuff', 'band', (-14, -8, 0), (28, 14, 12), grow=0.4)
m.box('cuff', 'frill', (-16, -10, 7), (32, 18, 8))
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
CLOTH, MENDED = [cols(*q) for q in (('4a5059', '5c636c', '6b727b', '79818a', '939aa0'), ('6a1518', '9c2426', 'c83c34', 'e4695a'))]
BLACK, BONE = cols('07070d', '0d0d16', '141421', '1d1d2e', '292940', '3a3a58'), cols('6d6553', '9c927a', 'c9bf9f', 'ece4c8')


@m.body
def _(f, g, v):
    f.over(lambda t: spotted(t.part, CLOTH, 2, 3)(t), [n for n in f.first if not n.startswith(('nail', 'cap', 'band', 'frill', 'fur'))])
    f.over(lambda t: spotted(t.part, MENDED, 2, 3)(t), [n for n in f.first if n.startswith('cap')])
    f.over(lambda t: MENDED[2 if t.fx % 4 < 2 else 1] if t.face in ('top', 'bottom') else MENDED[2 if t.fy % 4 < 2 else 1] if t.face in ('left', 'right') else MENDED[1], ['band'])
    f.over(sleeve('frill', BLACK, 5, 7, 8, low=1.2), ['frill'])
    f.over(sleeve('arm', BLACK, 5, 0, 16, low=1.0), ['fur'])
    # rows of knitting on the back of it: a star, as on the mittens one is given at the turn of the year; and it is worn through at one knuckle
    white = rgb('f0ebdf')

    def star(t):
        if t.face != 'top':
            return None
        x, z = int(abs(t.fx - 14.5) + 0.5), int(abs(t.fy - 16.5) + 0.5)
        if x + z < 13 and (x <= 1 or z <= 1 or abs(x - z) <= 0) and x + z > 2:
            return white
        return MENDED[2] if t.fy in (3, 30) and t.fx % 4 < 2 else None
    f.over(star, ['back'])
    f.over(lambda t: BLACK[1] if t.face == 'top' and 17 <= t.fx <= 22 and 2 <= t.fy <= 5 and (t.fx not in (17, 22) or t.fy in (3, 4)) else None, ['knuckles'])
    # at the ends the wool has come undone, and one sees what is in it
    f.over(lambda t: BLACK[2] if t.face == 'front' else None, ['cap0', 'cap1', 'cap2', 'cap3', 'capt'])
    f.over(lambda t: BONE[max(0, min(3, 3 - int(t.lz + 9) // 3))] if t.face != 'back' else BONE[0], [n for n in f.first if n.startswith('nail')])


SCALE['hand'] = 5
POSES['hand'] = [{'arm': {'move': (0, 0, 0)}}]
