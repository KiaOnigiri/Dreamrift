"""«Under the bed»: what the child of another room is afraid of who fears to fall: she who stands under the floor and has no end to her legs. She is as large as
the room is, so her pixels are large: a quarter of a block. (The three others are put together by client/Dreads.java, and painted by bed_page5.py.)"""
import math
from bed_form import *
from bed_form import _hash, _smooth

SIDES = (('l', 1), ('r', -1))
K = lambda s, n: ({} if s > 0 else {'like': n, 'mirror': True})
Q = lambda s: '' if s > 0 else '_'
T = lambda *a: [rgb(c) for c in a]


# ================================================================== she who stands under the floor: a heron. Her neck is ten pieces that are laid along wherever it goes, and her legs go on for as long as they are drawn
ASH = T('4b5461', '626c7a', '7c8794', '99a3ae')
DOWN_ = T('a8aeb4', 'c4c9cc', 'dadddc', 'edeeea')
SOOT = T('14151b', '20222a', '31343f')
HORN = T('9c6a1a', 'cb9128', 'eab83e', 'f8d870')
NECK = (8, 8, 7, 7, 6, 6, 6, 5, 5, 5)

m = Model('heron', 128, 128)
m.part('body')
m.box('body', 'trunk', (-9, -10, -12), (18, 16, 28))
m.box('body', 'chest', (-7, -8, -16), (14, 13, 4))
m.part('rump', 'body', (0, -3, 16), (-18, 0, 0))
m.box('rump', 'tail', (-5, 0, -2), (10, 2, 14))
for side, s in SIDES:
    m.part('wing_' + side, 'body', (9 * s, -9, -8), (-7, 0, -5 * s))
    m.box('wing_' + side, 'wing' + Q(s), (0 if s > 0 else -2, 0, 0), (2, 12, 24), **K(s, 'wing'))
    m.box('wing_' + side, 'plume' + Q(s), (0.5 if s > 0 else -1.5, 4, 20), (1, 7, 15), **K(s, 'plume'))
    m.part('leg_' + side, 'body', (4.5 * s, 6, -1))
    m.box('leg_' + side, 'thigh' + Q(s), (-2.5, -2, -2.5), (5, 12, 5), **K(s, 'thigh'))
    m.box('leg_' + side, 'shin' + Q(s), (-1, 10, -1), (2, 38, 2), **K(s, 'shin'))
    m.box('leg_' + side, 'knee' + Q(s), (-2, 46, -2), (4, 4, 4), **K(s, 'knee'))
m.part('cane')
m.box('cane', 'cane', (-1, 0, -1), (2, 46, 2))
for k, w in enumerate(NECK):
    m.part(f'neck{k}')
    m.box(f'neck{k}', f'neck{k}', (-w / 2, -w / 2, -16), (w, w, 16))
m.part('head')
m.box('head', 'skull', (-4, -4, -7), (8, 7, 12))
m.part('crest', 'head', (0, -4, 4), (-14, 0, 0))
m.box('crest', 'crest', (-1.5, 0, 0), (3, 1, 6))
m.box('crest', 'wisp', (-0.5, 0, 6), (1, 1, 5))
m.part('lids', 'head')
m.box('lids', 'lids', (-4, -3, -4), (8, 3, 3), grow=0.12)
m.part('beak_u', 'head', (0, 0, -7))
m.box('beak_u', 'bill_u', (-2, -2, -7), (4, 2, 7))
m.box('beak_u', 'tip_u', (-1, -1, -18), (2, 1, 11))
m.part('beak_d', 'head', (0, 0, -7))
m.box('beak_d', 'bill_d', (-2, 0, -7), (4, 1, 7))
m.box('beak_d', 'tip_d', (-1, 0, -17), (2, 1, 10))


@m.body
def _(f, g, v):
    f.over(pelt('trunk', ASH, 2, 0.12), ['trunk']); f.over(pelt('chest', DOWN_, 2, 0.12), ['chest'])
    f.over(lambda t: DOWN_[1 if t.fy == t.fh - 4 else 2] if t.face in ('left', 'right', 'front', 'back') and t.fy >= t.fh - 4 else DOWN_[1] if t.face == 'bottom' else None, ['trunk'])
    f.over(lambda t: SOOT[1] if t.face == 'front' and t.fx in (4, 9) and t.fy % 4 < 2 else None, ['chest'])
    f.over(pelt('tail', ASH, 1, 0.10), ['tail']); f.over(lambda t: SOOT[1] if t.lz > 7 else None, ['tail'])
    f.over(pelt('thigh', DOWN_, 1, 0.12), ['thigh'])
    f.over(lambda t: SOOT[2 if t.face != 'back' else 1], ['shin', 'cane']); f.over(lambda t: SOOT[2] if t.face == 'top' else SOOT[1], ['knee'])

    def feathers(t):
        # rows of feathers, each row a tone darker than the one above it, and the last ones black
        if t.face in ('top', 'front', 'back'):
            return ASH[2]
        z, y = int(t.lz), t.fy
        row = y // 4
        edge = y % 4 == 3 and z % 4 != 1
        return SOOT[1] if row == 2 and z > 14 else ASH[max(0, 2 - row + (0 if edge else 1))]
    f.over(feathers, ['wing'])
    f.over(lambda t: SOOT[2 if t.fy % 3 == 0 and t.face in ('left', 'right') else 1], ['plume'])
    for k in range(len(NECK)):
        f.over(pelt(f'neck{k}', DOWN_, 2, 0.12), [f'neck{k}'])
        # down her throat go two rows of black dashes
        f.over(lambda t: SOOT[1] if t.face == 'bottom' and t.fx in (1, t.fw - 2) and int(-t.lz) % 6 < 3 else ASH[3] if t.face == 'top' and 1 <= t.fx < t.fw - 1 else None, [f'neck{k}'])
    f.over(lambda t: DOWN_[3 if t.face == 'top' else 2 if t.fy < 5 else 1], ['skull'])
    f.over(lambda t: SOOT[1], ['crest', 'wisp'])
    f.over(lambda t: HORN[3 if t.face == 'top' else 2 if t.fy == 0 else 1], ['bill_u', 'tip_u']); f.over(lambda t: HORN[1 if t.face != 'bottom' else 0], ['bill_d', 'tip_d'])
    f.over(lambda t: ('clear' if t.face not in ('left', 'right') else SOOT[1] if t.fy == 2 else DOWN_[1]), ['lids'])
    # a black stripe over each eye, and the eye itself: a moon with a small pupil
    pic = ('kkkkkkk....', '.www.......', '.wkw.......', '.www.......')
    MOON = T('dfe6f2', 'ffffff')

    def eye(t):
        x, y = int(t.lz) + 5, t.fy - 1
        if t.face not in ('left', 'right') or not (0 <= x < 11 and 0 <= y < 4) or pic[y][x] == '.':
            return None
        if y == 0 or pic[y][x] == 'k':
            return SOOT[0]
        g.px[t.u, t.v] = tuple(int(q * 0.75) for q in MOON[0][:3]) + (255,)
        return MOON[1 if y == 1 else 0]
    g.boxes = dict(f.boxes)
    f.over(eye, ['skull'])


def _neck():
    """For the preview: the pieces one after another along a bow, and the head at its end."""
    pose, (y, z), a = {}, (-6.0, -15.0), 60.0
    for k in range(len(NECK)):
        turn = (62, 80, 96, 108, 112, 104, 84, 58, 30, 6)[k]
        pose[f'neck{k}'] = {'move': (0, y, z), 'rot': (-turn, 0, 0)}
        y -= 15 * math.sin(math.radians(turn)); z -= 15 * math.cos(math.radians(turn))
    pose['head'] = {'move': (0, y, z - 3), 'rot': (12, 0, 0)}
    pose['cane'] = H
    return pose


SCALE['heron'] = 5
POSES['heron'] = [{**_neck(), 'lids': H, 'beak_u': {'rot': (-6, 0, 0)}, 'beak_d': {'rot': (6, 0, 0)}}]
