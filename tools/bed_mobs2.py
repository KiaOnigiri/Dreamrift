"""«Under the bed»: whoever moves there in the later nights, told as in bed_mobs.py, which writes them out with the others:
    python3 tools/bed_mobs.py look out.png doll:1 ..."""
import math
from bed_form import *
from bed_form import _hash, _smooth

from form import Stuff, noise3, moved
from tone import tones, at, blend


def ramp_(*c, n=20):
    return tones(*c, n=n)


def folds(pitch=3.2, depth=0.10, slant=0.0):
    """Cloth that hangs in folds: they run down it, in space, from one box into the next. Broad and light on the back, narrow and deep in the crease."""
    import numpy as np

    def f(t, seed):
        p = t.p
        turn = np.arctan2(p[:, 0], -p[:, 2]) * 5.2 + noise3(p, 9.0, seed) * 2.4 + p[:, 1] * slant
        w = np.sin(turn * 6.283 / pitch)
        return (np.where(w > -0.2, w * 0.5, w * 1.15) * depth * (0.55 + 0.45 * np.clip((p[:, 1] - 2) / 20.0, 0, 1)) + (noise3(p, 4.0, seed + 3) - 0.5) * 0.10) * (t.f >= 2) + (noise3(p, 4.0, seed + 5) - 0.5) * 0.10 * (t.f < 2)
    return f


def locks(pitch=1.5, depth=0.10, way=0.0):
    """Hair that is combed: strands down it, a sheen across them."""
    import numpy as np

    def f(t, seed):
        across = np.where((t.f == 2) | (t.f == 4), t.p[:, 2], t.p[:, 0]) + t.p[:, 1] * way
        return (noise3(np.stack([across * 2.2 / pitch, t.p[:, 1] * 0.16, across * 0.2], 1), 1.6, seed) - 0.5) * depth * 2.4 + np.exp(-((t.p[:, 1] - t.p[:, 1].min() - 3.0) / 2.6) ** 2) * depth * 0.9
    return f


# ================================================================== the mistress of the doll's house
CHINA = ramp_('6d5560', '9c848a', 'c9b4b2', 'e8d8d2', 'f8efe9', 'fffaf6')
AUBURN = ramp_('1c0b08', '3a1a10', '5e2c18', '844628', 'a9663f', 'cf9462')
DRESS = ramp_('240610', '460f20', '6e1c32', '963248', 'b85464', 'dc8a92')
LACE = ramp_('8d828a', 'b8adae', 'd9d0ca', 'f0eae2', 'fdfaf4')
SASH = ramp_('06242a', '0f424a', '1f646c', '3b8a90', '72b2b2', 'b4dcd6')
APRON = ramp_('7c8698', 'a8b0bc', 'cdd3d8', 'e8eae8', 'fbfbf7')
SHOE = ramp_('07060b', '15131c', '272430', '3e3a4a', '66617a')

m = Model('doll', 160, 160)
m.part('body', None, (0, 3, 0))
m.box('body', 'waist', (-3, -4, -2), (6, 5, 4))
m.box('body', 'bodice', (-4, -10, -2.5), (8, 7, 5))
m.box('body', 'bust', (-3.5, -8.4, -3.4), (7, 4, 2))
m.box('body', 'yoke', (-4.5, -10.6, -3), (9, 2, 6), grow=0.1)
m.box('body', 'sash', (-3.5, -1.2, -2.5), (7, 2, 5), grow=0.15)
m.part('bow_back', 'body', (0, -0.4, 2.6), (12, 0, 0))
m.box('bow_back', 'tie', (-1.5, -1.5, 0), (3, 3, 2))
for side, s in (('l', 1), ('r', -1)):
    m.part('loop_' + side, 'bow_back', (0.8 * s, 0, 1), (0, 0, 18 * s))
    m.box('loop_' + side, 'ribbon' + ('' if s > 0 else '_'), (0 if s > 0 else -6, -2.5, -0.8), (6, 5, 2), **({} if s > 0 else {'like': 'ribbon', 'mirror': True}))
    m.part('tail_' + side, 'bow_back', (1.4 * s, 1, 1), (10, 0, -10 * s))
    m.box('tail_' + side, 'end' + ('' if s > 0 else '_'), (-1.5, 0, 0), (3, 9, 1), **({} if s > 0 else {'like': 'end', 'mirror': True}))
m.part('neck', 'body', (0, -10, 0))
m.box('neck', 'throat', (-1.5, -2.6, -1.5), (3, 4, 3))
m.part('head', 'neck', (0, -1.6, 0))
m.box('head', 'face', (-4.5, -10, -4.2), (9, 10, 8))
m.box('head', 'chin', (-2.5, -1.2, -4.0), (5, 2, 5), grow=-0.05)
m.box('head', 'nose', (-0.5, -4.6, -5.0), (1, 2, 1))
m.box('head', 'crown', (-5, -11.6, -4), (10, 4, 9))
m.box('head', 'top', (-4, -12.6, -3), (8, 2, 7))
m.box('head', 'nape', (-5, -8.6, 1.4), (10, 9, 4))
m.box('head', 'fringe_l', (0.3, -11.2, -5.2), (5, 4, 2))
m.box('head', 'fringe_r', (-5.3, -11.2, -5.2), (5, 4, 2), like='fringe_l', mirror=True)
# ringlets: each of three pieces that stand a little out of line, so that it winds
for side, s in (('l', 1), ('r', -1)):
    for k, (x, z, y, h, tilt) in enumerate(((4.9, -2.6, -7.6, 1.0, -4), (5.3, 0.4, -8.0, 1.15, 2), (4.4, 3.4, -7.4, 1.05, 8))):
        a = f'curl{k}_{side}'
        m.part(a, 'head', (x * s, y, z), (tilt, 0, -5 * s))
        for j, (dx, dz, w, l) in enumerate(((0.0, 0.0, 3, 4), (0.5, -0.3, 3, 4), (-0.3, 0.4, 2, 4))):
            n = f'ring{k}{j}'
            m.box(a, n + ('' if s > 0 else '_'), ((dx - w / 2) if s > 0 else (-dx - w / 2), j * 3.3 * h, dz - w / 2), (w, l, w), **({} if s > 0 else {'like': n, 'mirror': True}))
m.part('bow', 'head', (0, -12.0, 0.5), (-6, 0, 0))
m.box('bow', 'knot', (-1.5, -2, -1.5), (3, 3, 3))
for side, s in (('l', 1), ('r', -1)):
    m.part('wing_' + side, 'bow', (1.0 * s, -0.8, 0), (0, -8 * s, -24 * s))
    m.box('wing_' + side, 'wing' + ('' if s > 0 else '_'), (0 if s > 0 else -7, -2.5, -1), (7, 5, 2), **({} if s > 0 else {'like': 'wing', 'mirror': True}))
for side, s in (('l', 1), ('r', -1)):
    k = lambda n, **kw: ({'like': n, 'mirror': True, **kw} if s < 0 else kw)
    q = '_' if s < 0 else ''
    m.part('arm_' + side, 'body', (4.4 * s, -8.8, 0))
    m.box('arm_' + side, 'puff' + q, (-1.4 if s > 0 else -3.6, -1.6, -2.5), (5, 5, 5), **k('puff'))
    m.box('arm_' + side, 'band' + q, (-0.9 if s > 0 else -3.1, 3.0, -2), (4, 1, 4), **k('band'))
    m.box('arm_' + side, 'upper' + q, (-0.4 if s > 0 else -2.6, 3.4, -1.5), (3, 5, 3), grow=-0.1, **k('upper'))
    # the cord she is strung on: it is seen when she reaches further than she is long
    m.box('arm_' + side, 'cord' + q, (0.6 if s > 0 else -1.6, 5, -0.5), (1, 7, 1), **k('cord'))
    m.part('fore_' + side, 'arm_' + side, (1.1 * s, 8.4, 0))
    m.box('fore_' + side, 'elbow' + q, (-1, -1, -1), (2, 2, 2), **k('elbow', grow=0.4))
    m.box('fore_' + side, 'fore' + q, (-1.5, 0.4, -1.5), (3, 6, 3), **k('fore'))
    m.box('fore_' + side, 'cuff' + q, (-2, 4.2, -2), (4, 2, 4), **k('cuff'))
    m.part('hand_' + side, 'fore_' + side, (0, 6.6, 0))
    m.box('hand_' + side, 'palm' + q, (-1.5, -0.2, -1), (3, 3, 2), **k('palm'))
    for j, x in enumerate((-1.5, -0.5, 0.5)):
        m.part(f'finger{j}_{side}', 'hand_' + side, (x + 0.5, 2.6, 0), (0, 0, (j - 1) * -7))
        m.box(f'finger{j}_{side}', f'tip{j}' + q, (-0.5, 0, -0.5), (1, 4 - (j == 0) - (j == 2), 1), **k(f'tip{j}'))
    m.box('hand_' + side, 'thumb' + q, (-2.2 if s > 0 else 1.2, 0.4, -1.3), (1, 3, 1), **k('thumb'))
# three tiers, each wider than the one above; the two lower ones hang from the knee, so that she can sit
m.part('lap', None, (0, 3, 0))
m.box('lap', 'tier1', (-4.5, -0.4, -3.5), (9, 6, 7))
m.box('lap', 'tier2', (-5.5, 4.4, -4.5), (11, 6, 9))
m.box('lap', 'bustle', (-3.5, 0.2, 2.6), (7, 7, 4))
m.part('hem', 'lap', (0, 9.4, 0))
m.box('hem', 'tier3', (-6.5, -0.8, -5.5), (13, 7, 11))
m.box('hem', 'tier4', (-7.5, 4.8, -6.5), (15, 5, 13))
m.box('hem', 'lace', (-8, 8.6, -7), (16, 2, 14))
for side, s in (('l', 1), ('r', -1)):
    m.part('foot_' + side, 'hem', (2.8 * s, 9.6, 0.5))
    m.box('foot_' + side, 'shoe' + ('' if s > 0 else '_'), (-1.5, 0, -6), (3, 2, 7), **({} if s > 0 else {'like': 'shoe', 'mirror': True}))
    m.box('foot_' + side, 'ankle' + ('' if s > 0 else '_'), (-1, -4, -1), (2, 5, 2), **({} if s > 0 else {'like': 'ankle', 'mirror': True}))
m.variants = 2


@m.body
def _(f, g, v):
    china = Stuff(CHINA, round=0.35, contrast=0.55, grain=(5.0, 0.025), rise=0.0, shade=0.22, lift=0.10)
    dress = Stuff(DRESS, round=0.42, contrast=0.9, grain=folds(1.9, 0.12), rise=0.08, shade=0.32, lift=-0.02, rim=0.05)
    hair = Stuff(AUBURN, round=0.5, contrast=0.85, grain=locks(1.3, 0.11), rise=0.06, shade=0.30, lift=-0.02)
    lace = Stuff(LACE, round=0.3, contrast=0.6, grain=folds(1.0, 0.05), rise=0.0, shade=0.22, lift=0.06)
    f.lay('.*', china)
    f.lay(['waist', 'bodice', 'bust', 'puff', 'tier', 'bustle'], dress)
    f.lay(['bodice', 'bust', 'waist'], dress.but(grain=(3.0, 0.05)))
    f.lay(['crown', 'top$', 'nape', 'fringe', 'ring'], hair)
    f.lay('ring', hair.but(grain=(1.6, 0.10), round=0.7, contrast=1.05))
    f.lay(['yoke', 'cuff', 'lace', 'band'], lace)
    f.lay(['sash', 'tie$', 'ribbon', 'end', 'knot', 'wing'], Stuff(SASH, round=0.5, contrast=0.95, grain=(2.6, 0.08), rise=0.0, shade=0.28, lift=-0.02, rim=0.06))
    f.lay('shoe', Stuff(SHOE, round=0.5, contrast=1.0, grain=None, rise=0.0, shade=0.2, lift=-0.02))
    f.lay('cord', Stuff(ramp_('4a3422', '7c5c3c', 'a88454', n=8), round=0.0, contrast=0.4, grain=None, rise=0.0, shade=0.0, solid=False))
    f.paint(only=set(f.first))
    ink, red = rgb('120d16'), rgb('b23044')

    def face(t):
        x, y = t.fx, t.fy                                                    # nine by ten, from her right to her left, from above
        if t.face != 'front':
            # her hair lies along her temples
            return at(AUBURN, 0.34 + 0.10 * ((t.fx + t.fy // 3) % 2)) if t.face in ('left', 'right') and y < 9 else None
        if y < 3:
            return at(AUBURN, 0.30)
        if x in (0, 8) and y < 7:
            return at(AUBURN, 0.38 if y < 5 else 0.30)
        if x in (1, 7) and y == 3 or x in (2, 6) and y == 3:
            return at(CHINA, 0.44) if x in (1, 7) else at(AUBURN, 0.40)         # brows
        eye = {(1, 4): 0, (2, 4): 1, (3, 4): 0, (1, 5): 1, (2, 5): 2, (3, 5): 1, (1, 6): 0, (2, 6): 1, (3, 6): 0}
        for left in (0, 1):
            q = eye.get((x if not left else 8 - x, y))
            if q is None:
                continue
            if left or v == 1:                                                   # a button: round, with a cross of thread in its middle
                return blend(at(CHINA, 0.62), ink, 0.36) if q == 0 else ink if q == 1 else rgb('3a3346')
            return blend(at(CHINA, 0.56), rgb('2a0c18'), 0.40) if q == 0 else rgb('1a0610') if q == 1 else rgb('07020a')
        if y in (8, 9) and x in (3, 4, 5):                                       # a painted mouth, no wider than an eye
            return {(4, 8): red, (3, 8): rgb('cc5a66'), (5, 8): rgb('cc5a66'), (4, 9): rgb('e09a9a')}.get((x, y), at(CHINA, 0.76))
        if x in (1, 2, 6, 7) and y in (7, 8):
            return blend(at(CHINA, 0.84), rgb('e88a88'), 0.55 if y == 7 and x in (1, 2, 6, 7) else 0.26)
        if v == 0 and (x, y) in ((3, 3), (4, 2)):
            return at(CHINA, 0.34)
        if y == 9:
            return at(CHINA, 0.70)
    f.over(face, ['face$'])

    f.over(lambda t: at(CHINA, 0.74) if t.face == 'front' else at(CHINA, 0.92) if t.face == 'top' else at(CHINA, 0.60), ['nose'])
    if v == 0:
        # what is left of the thread that held her other eye; a crack runs from the hollow down her cheek and up under her hair
        for (x, y), c in {(2, 7): 'a02438', (1, 8): 'b8324a'}.items():
            f.put('face', 'front', x, y, rgb(c))
        for x, y in ((3, 7), (1, 3), (1, 9), (0, 9)):
            f.put('face', 'front', x, y, blend(at(CHINA, 0.4), rgb('3a2430'), 0.45))
    # lace: every second thread of its edge is open; flowers along the hems, a row of small buttons down her back
    def edged(t):
        if t.face in ('top', 'bottom'):
            return None
        if t.fy == t.fh - 1:
            return at(LACE, 0.30) if (t.fx % 2) else None
        if t.part == 'lace' and t.fy == 0:
            return at(SASH, 0.55 + 0.1 * (t.fx % 2))
    f.over(edged, ['lace', 'cuff', 'yoke'])

    def hems(t):
        if t.face in ('top', 'bottom'):
            return None
        if t.fy == t.fh - 1:
            return at(DRESS, 0.86 if t.fx % 2 else 0.72)                          # a piping
        if t.fy == t.fh - 2:
            return -0.10
        i, j = t.fx % 5, t.fy
        if t.part in ('tier2', 'tier3') and j == 2 and i in (1, 2, 3) or t.part in ('tier2', 'tier3') and i == 2 and j in (1, 3):
            return rgb('f2c8c4') if i == 2 and j == 2 else rgb('d98c98') if j == 2 else rgb('7fa284')
    f.over(hems, ['tier'])
    f.over(lambda t: at(LACE, 0.86) if t.face == 'back' and t.fx in (3, 4) and t.fy % 2 == 1 and t.fx == 4 else -0.12 if t.face == 'back' and t.fx == 3 else None, ['bodice', 'waist'])
    f.over(lambda t: at(LACE, 0.8) if t.face == 'front' and t.fy == 0 else at(SASH, 0.6) if t.face == 'front' and t.fx == 3 else None, ['bust'])
    # her joints are drawn round with a darker line, where one piece of her goes into another
    f.over(lambda t: at(CHINA, 0.40), ['elbow'])
    f.over(lambda t: at(CHINA, 0.50) if t.face not in ('top', 'bottom') and t.fy == t.fh - 1 else None, ['upper'])
    f.over(lambda t: blend(at(CHINA, 0.8), rgb('e88a88'), 0.35) if t.face not in ('top',) and t.fy >= t.fh - 1 else None, ['tip', 'thumb'])
    if v == 1:
        # she has put on an apron with a pocket, a tape about her neck, pins where they are at hand
        def apron(t):
            if t.face != 'front':
                return None
            half = {'tier1': 3, 'tier2': 4, 'tier3': 5, 'tier4': 5}[t.part]
            d = abs(t.lx)
            if d > half or t.part == 'tier4' and t.fy > 2:
                return None
            if d > half - 1 or t.part == 'tier4' and t.fy == 2:
                return at(LACE, 0.72 if t.fx % 2 else 0.95)
            if t.part == 'tier2' and t.fy == 1 and d < 2.5:
                return at(APRON, 0.42)
            return at(APRON, 0.80 - 0.05 * ((t.fx + t.fy) % 3 == 0) - 0.02 * t.fy)
        f.over(apron, ['tier'])
        f.put('tier2', 'front', 5, 0, rgb('d25a4c')); f.put('tier2', 'front', 6, 0, rgb('e9bd4c')); f.put('tier2', 'front', 4, 0, rgb('4a6aac'))
        for y in range(7):
            for x in (1, 6):
                f.put('bodice', 'front', x, y, rgb('f2cf6a') if y % 2 else rgb('caa040'))
        for x in (1, 3, 5):
            f.put('sash', 'front', x, 0, rgb('eef0f6')); f.put('sash', 'front', x, 1, rgb('d25a4c') if x == 3 else rgb('4a6aac'))
    else:
        # in the dark: what light there is lies on her button; in the hollow beside it something is a little red
        g.boxes = dict(f.boxes)
        g.put('face', 'front', 6, 4, rgb('d4d6f4')); g.put('face', 'front', 7, 4, rgb('6a6c8c')); g.put('face', 'front', 5, 5, rgb('34364c'))
        g.put('face', 'front', 2, 5, rgb('7a1c2a')); g.put('face', 'front', 2, 6, rgb('46101c')); g.put('face', 'front', 1, 5, rgb('2c0a14')); g.put('face', 'front', 3, 5, rgb('2c0a14'))


SCALE['doll'] = 6
POSES['doll'] = [{'arm_l': {'rot': (6, 0, -8)}, 'arm_r': {'rot': (6, 0, 8)}, 'fore_l': {'rot': (-10, 0, 0)}, 'fore_r': {'rot': (-10, 0, 0)}},
                 {'arm_l': {'rot': (-78, 10, 0)}, 'arm_r': {'rot': (-86, -14, 0)}, 'fore_l': {'rot': (-14, 0, 0), 'move': (0, 2, 0)}, 'fore_r': {'rot': (-8, 0, 0), 'move': (0, 2.4, 0)}, 'hand_l': {'rot': (-30, 0, 0)}, 'hand_r': {'rot': (-24, 0, 0)}, 'neck': {'move': (0, -1.4, -0.5)}, 'head': {'rot': (8, 20, 14)}, 'foot_l': {'move': (0, -1, -3)}},
                 {'body': {'move': (0, 10, 2)}, 'lap': {'move': (0, 10, 2), 'rot': (-82, 0, 0)}, 'hem': {'rot': (80, 0, 0)}, 'arm_l': {'rot': (-24, 0, -6)}, 'arm_r': {'rot': (-24, 0, 6)}, 'fore_l': {'rot': (-40, 30, 0)}, 'fore_r': {'rot': (-40, -30, 0)}, 'head': {'rot': (6, 0, 0)}}]


# ================================================================== the moth
MOTHF = ramp_('1d1712', '3a2f26', '5e4f40', '867462', 'ae9c86', 'd4c6b0', 'f2e8d6')
WINGS = ramp_('2a211c', '4a3c34', '6e5c4e', '94806c', 'b8a48c', 'd8c8ae', 'f0e6d0')
EYEM = ramp_('050409', '100c18', '1f1830', '3a2c54', '6c58a0', n=14)

m = Model('moth', 160, 128)
m.part('body', None, (0, 13, 0))
m.box('body', 'thorax', (-5, -5, -6), (10, 9, 11))
m.box('body', 'ruff', (-5.5, -5.6, -7.4), (11, 9, 3), grow=0.2)
m.box('body', 'mane', (-4, -6.6, -4), (8, 2, 8))
# (hair that stands away from the neck and lies back over what comes after: sheets, whose ends are uneven)
for k, (rot, y) in enumerate((((46, 0, 0), -5.0), ((-40, 0, 0), 3.4))):
    m.part(f'collar{k}', 'body', (0, y, -6.6), rot)
    m.box(f'collar{k}', f'hair{k}', (-7, 0, 0), (14, 0, 9))
for side, s in (('l', 1), ('r', -1)):
    m.part('collar_' + side, 'body', (5.2 * s, -1, -6.8), (0, 40 * s, 0))
    m.box('collar_' + side, 'hairs' + ('' if s > 0 else '_'), (0, -5.5, 0), (0, 11, 9), **({} if s > 0 else {'like': 'hairs', 'mirror': True}))
m.part('head', 'body', (0, -1.6, -7))
m.box('head', 'skull', (-3.5, -3.2, -4), (7, 6, 5))
m.box('head', 'eye_l', (1.8, -2.8, -4.8), (3, 4, 4))
m.box('head', 'eye_r', (-4.8, -2.8, -4.8), (3, 4, 4), like='eye_l', mirror=True)
m.box('head', 'tuft', (-2.5, -4.6, -3.6), (5, 2, 3))
m.part('tongue', 'head', (0, 2.2, -3.6), (18, 0, 0))
m.box('tongue', 'proboscis', (-0.5, 0, -0.5), (1, 5, 1))
for side, s in (('l', 1), ('r', -1)):
    m.part('horn_' + side, 'head', (1.8 * s, -3.4, -3.6), (-20, -34 * s, 34 * s))
    m.box('horn_' + side, 'feather' + ('' if s > 0 else '_'), (-4.5, -11, 0), (9, 11, 0), **({} if s > 0 else {'like': 'feather', 'mirror': True}))
    m.part('plume_' + side, 'horn_' + side, (0, -11, 0), (30, 0, 14 * s))
    m.box('plume_' + side, 'tip' + ('' if s > 0 else '_'), (-4.5, -11, 0), (9, 11, 0), **({} if s > 0 else {'like': 'tip', 'mirror': True}))
    m.part('jaw_' + side, 'head', (1.6 * s, 2.0, -4.2), (0, 0, 0))
    m.box('jaw_' + side, 'fang' + ('' if s > 0 else '_'), (-0.5, -0.5, -3), (1, 2, 4), **({} if s > 0 else {'like': 'fang', 'mirror': True}))
m.part('tail', 'body', (0, -0.6, 4.4), (10, 0, 0))
m.box('tail', 'seg0', (-4, -3.6, 0), (8, 8, 6))
m.part('tail2', 'tail', (0, 0.2, 5.4), (12, 0, 0))
m.box('tail2', 'seg1', (-3.5, -3.2, 0), (7, 7, 6))
m.part('tail3', 'tail2', (0, 0.2, 5.4), (12, 0, 0))
m.box('tail3', 'seg2', (-2.5, -2.4, 0), (5, 5, 5))
for side, s in (('l', 1), ('r', -1)):
    k = lambda n: ({} if s > 0 else {'like': n, 'mirror': True})
    q = '' if s > 0 else '_'
    m.part('wing_' + side, 'body', (3.6 * s, -4.4, -3), (0, 0, 0))
    m.box('wing_' + side, 'fore' + q, (0 if s > 0 else -28, 0, -9), (28, 0, 20), **k('fore'))
    m.part('hind_' + side, 'body', (3.6 * s, -4.0, 2.4), (0, 0, 0))
    m.box('hind_' + side, 'hind' + q, (0 if s > 0 else -20, 0, -5), (20, 0, 19), **k('hind'))
    for j, (z, a, b) in enumerate(((-4.5, -26, 34), (-1.2, 0, 40), (2.2, 28, 34))):
        m.part(f'leg{j}_{side}', 'body', (3.4 * s, 3.0, z), (a, 0, -b * s))
        m.box(f'leg{j}_{side}', f'thigh{j}' + q, (-0.5, 0, -0.5), (1, 5, 1), **k(f'thigh{j}'))
        m.part(f'shin{j}_{side}', f'leg{j}_{side}', (0, 4.6, 0), (0, 0, (b + 16) * s))
        m.box(f'shin{j}_{side}', f'shin{j}' + q, (-0.5, 0, -0.5), (1, 5, 1), **k(f'shin{j}'))


@m.body
def _(f, g, v):
    import numpy as np

    def fuzz(t, seed):
        # long hairs that lie back from the head: pale at their ends
        along = np.where(t.f < 2, t.p[:, 2], t.p[:, 1])
        return (noise3(np.stack([t.p[:, 0] * 1.5, t.p[:, 1] * 0.5, t.p[:, 2] * 0.45], 1), 1.4, seed) - 0.5) * 0.34 + np.sin(along * 1.9 + noise3(t.p, 3.0, seed + 1) * 4.0) * 0.05
    fur_ = Stuff(MOTHF, round=0.6, contrast=0.95, grain=fuzz, rise=0.04, shade=0.30, lift=0.02, rim=0.05)
    f.lay('.*', fur_)
    f.lay(['ruff', 'tuft'], fur_.but(lift=0.24))
    f.lay('mane', fur_.but(lift=0.12))
    f.lay('eye_', Stuff(EYEM, round=1.0, contrast=1.2, grain=None, rise=0.0, shade=0.1, lift=0.02))
    f.lay(['thigh', 'shin', 'proboscis'], Stuff(MOTHF, round=0.3, contrast=0.7, grain=None, rise=0.0, shade=0.2, lift=-0.18, solid=False))
    f.lay(['fore', 'hind', 'feather', 'tip', 'hair'], Stuff(WINGS, round=0.0, contrast=0.2, grain=None, rise=0.0, shade=0.0, solid=False))
    f.lay('fang', Stuff(ramp_('0c0a08', '2a211a', '5a4a38', '9a8464', n=14), round=0.4, contrast=0.8, grain=None, rise=0.0, shade=0.1, solid=False))
    f.paint(only=set(f.first))
    # rings round its tail, each pale at the edge where the hair ends
    f.over(lambda t: 0.16 if t.face not in ('front', 'back') and (t.fx if t.face in ('left',) else t.fw - 1 - t.fx if t.face == 'right' else t.fh - 1 - t.fy if t.face == 'top' else t.fy) == t.fw - 1 and t.face in ('left', 'right') else None, ['seg'])

    def edge(u, v_, fore):
        """Whether a wing is there: u from its root to its tip, v_ from its front edge to its back one, 0 to 1."""
        if fore:
            top = 0.10 + 0.10 * (1 - u) + 0.34 * max(0.0, u - 0.80) ** 1.2 * 3.0 - 0.05 * math.sin(u * 3.1)
            low = 0.52 + 0.46 * math.sin(min(1.0, u * 1.12) * 1.62) - 0.30 * max(0.0, u - 0.86) * 4.0
            return top <= v_ <= low + 0.02 * math.sin(u * 40)
        r = math.hypot((u - 0.42) / 0.60, (v_ - 0.42) / 0.58)
        return r <= 1.0 + 0.035 * math.sin(math.atan2(v_ - 0.42, u - 0.42) * 14) and v_ < 1.02 or u < 0.25 and 0.1 < v_ < 0.55

    def wing(t):
        fore = t.part == 'fore'
        w, d = t.fw, t.fh
        x, z = t.lx if t.lx >= 0 else -t.lx, t.lz + (9 if fore else 5)
        u, v_ = x / (28.0 if fore else 20.0), z / (20.0 if fore else 19.0)
        if t.face not in ('top', 'bottom') or not edge(u, v_, fore):
            return 'clear'
        under = 0.10 if t.face == 'bottom' else 0.0
        # an eye on each: a black ball, a pale crescent on it, rings about it
        ex, ey, er = (0.56, 0.50, 0.150) if fore else (0.46, 0.46, 0.200)
        q = math.hypot((u - ex) * (28.0 if fore else 20.0), (v_ - ey) * (20.0 if fore else 19.0)) / (er * 28.0 if fore else er * 20.0)
        if q < 0.52:
            return rgb('07060c') if (u - ex) + (ey - v_) < 0.03 else rgb('2c2444')
        if q < 0.70:
            return at(WINGS, 0.98)
        if q < 0.98:
            return rgb('b4783c') if t.face == 'top' else at(WINGS, 0.62)
        if q < 1.22:
            return at(WINGS, 0.08)
        # bands that run across, a check like that of a good tweed between them, veins, a pale fringe
        out = not edge(u + 0.045, v_, fore) or not edge(u, v_ + 0.06, fore) or not edge(u, v_ - 0.05, fore)
        if out:
            return at(WINGS, 0.92 - under if (t.fx + t.fy) % 3 else 0.60)
        band = math.sin(u * 13.0 + math.sin(v_ * 7.0) * 0.7)
        val = 0.54 + (_smooth(int(x * 2) + 40, int(z * 2) + 40, 601, 7) - 0.5) * 0.30 - under
        if band > 0.72:
            val -= 0.26
        elif u < 0.36 and ((t.fx // 2 + t.fy // 2) % 2 == 0 or (t.fx + t.fy) % 4 == 0 and t.fx % 2):
            val -= 0.13
        if abs((v_ - 0.30) - (u * 0.22 * (1 if fore else 2))) < 0.022 or abs((v_ - 0.24) + u * 0.06) < 0.02:
            val -= 0.10
        val -= 0.14 * max(0.0, 0.18 - u) / 0.18
        return at(WINGS, max(0.03, min(1.0, val)))
    f.over(wing, ['fore$', 'hind$'])

    def feather(t):
        """A comb with two rows of teeth, that slant upward; widest in the middle, a point at the end."""
        if t.face not in ('front', 'back'):
            return 'clear'
        x, y = t.lx, -t.ly + (11 if t.part == 'tip' else 0)                   # y from the root of the whole
        wide = 4.4 * math.sin(min(1.0, (y + 2.0) / 23.5) * math.pi) ** 0.75
        if abs(x) < 0.6:
            return at(MOTHF, 0.34 + 0.01 * y)
        k = int(y - abs(x) * 0.8 + 40)
        if abs(x) > wide or k % 2:
            return 'clear'
        return at(MOTHF, 0.56 + 0.07 * abs(x) + (0.08 if k % 4 else 0.0))
    f.over(feather, ['feather$', 'tip$'])

    def collar(t):
        side = t.part.startswith('hairs')
        if t.face not in (('left', 'right') if side else ('top', 'bottom')):
            return 'clear'
        a, z = (t.ly + 5.5, t.lz) if side else (t.lx + 7.0, t.lz)
        col = int(a)
        long = 9.0 * (0.62 + 0.38 * _hash(col, 3, 641)) * (1.0 - 0.35 * abs(col - (5 if side else 6.5)) / 7.0)
        if z > long:
            return 'clear'
        val = 0.44 + 0.42 * z / 9.0 + (_hash(col, 0, 643) - 0.5) * 0.26 - (0.16 if t.face == 'bottom' or t.part.endswith('1') else 0.0)
        return at(MOTHF, max(0.05, min(1.0, val + (0.12 if z > long - 1.0 else 0.0))))
    f.over(collar, ['hair'])
    # the light there is runs over its eyes; in the dark they give it back
    g.boxes = dict(f.boxes)

    def eye(t):
        c = f.px[t.u, t.v]
        spark = t.face in ('front', 'left') and (t.fx, t.fy) in (((1, 1), (1, 0)) if t.face == 'front' else ((2, 1), (1, 1)))
        glowing = blend(rgb('241a4c'), rgb('9a86ff'), 0.9 if spark else 0.32 + 0.3 * ((t.fx + t.fy) % 2)) if t.face in ('front', 'left', 'top') else rgb('150f30')
        g.px[t.u, t.v] = tuple(int(q * (0.95 if spark else 0.42)) for q in glowing[:3]) + (255,)
        return rgb('d8d0ff') if spark else moved(c, 0.05 if (t.fx + t.fy) % 2 else -0.02)
    f.over(eye, ['eye_l'])


SCALE['moth'] = 6
POSES['moth'] = [{'wing_l': {'rot': (0, 0, -24)}, 'wing_r': {'rot': (0, 0, 24)}, 'hind_l': {'rot': (0, 0, -12)}, 'hind_r': {'rot': (0, 0, 12)}},
                 {'wing_l': {'rot': (6, 58, 20)}, 'wing_r': {'rot': (6, -58, -20)}, 'hind_l': {'rot': (4, 40, 16)}, 'hind_r': {'rot': (4, -40, -16)}, 'tongue': {'rot': (-30, 0, 0)}}]

# ================================================================== the hamster
GOLDH = ramp_('2e180a', '58301a', '8a5228', 'b87a3e', 'dca45e', 'f2cc90', 'fff0cc')
CREAM = ramp_('8c7862', 'b8a48a', 'dccab0', 'f2e6d2', 'fffaf0')
PINKH = ramp_('8a4a4c', 'b87070', 'dc9c96', 'f4c6bc', 'ffe6de')

m = Model('hamster', 224, 160)
m.part('body', None, (0, 10, 2))
m.box('body', 'barrel', (-10, -11, -12), (20, 20, 24))
m.box('body', 'rump', (-11.5, -8, -1), (23, 18, 14))
m.box('body', 'back', (-8, -13, -9), (16, 4, 20))
m.box('body', 'belly', (-8, 5, -11), (16, 6, 22))
m.box('body', 'stern', (-8, -6, 11.4), (16, 14, 4))
m.part('stub', 'body', (0, 2, 15), (24, 0, 0))
m.box('stub', 'tail', (-1.5, -1.5, -0.5), (3, 3, 4))
m.part('head', 'body', (0, -3.4, -11))
m.box('head', 'skull', (-8, -7.5, -10), (16, 14, 13))
m.box('head', 'brow', (-6, -9, -7), (12, 3, 9))
m.box('head', 'muzzle', (-4.5, -1.5, -13.4), (9, 7, 5))
m.box('head', 'nose', (-1.5, -2.6, -14.2), (3, 2, 2))
m.part('teeth', 'head', (0, 4.6, -12.6))
m.box('teeth', 'incisor', (-1.5, 0, -0.5), (3, 3, 1))
for side, s in (('l', 1), ('r', -1)):
    k = lambda n: ({} if s > 0 else {'like': n, 'mirror': True})
    q = '' if s > 0 else '_'
    m.part('cheek_' + side, 'head', (6.4 * s, 3.0, -5.0))
    m.box('cheek_' + side, 'cheek' + q, (-3 if s > 0 else -4, -4, -4.6), (7, 8, 9), **k('cheek'))
    m.part('ear_' + side, 'head', (5.4 * s, -8.0, -1.5), (-8, 12 * s, 24 * s))
    m.box('ear_' + side, 'ear' + q, (-2.5, -5, -0.5), (5, 6, 1), **k('ear'))
    m.box('ear_' + side, 'lobe' + q, (-1.5, -6, -0.45), (3, 1, 1), **k('lobe'))
    m.box('head', 'eye' + q, (4.8 if s > 0 else -8.8, -6.2, -10.6), (4, 5, 6), **k('eye'))
    m.box('head', 'whisk' + q, (4.4 if s > 0 else -12.4, -1.4, -12.4), (8, 6, 0), **k('whisk'))
    m.part('arm_' + side, 'body', (6.4 * s, 7, -9))
    m.box('arm_' + side, 'arm' + q, (-2, -1.5, -2.5), (4, 6, 5), **k('arm'))
    m.box('arm_' + side, 'hand' + q, (-2, 4.2, -4), (4, 3, 5), **k('hand'))
    m.part('leg_' + side, 'body', (8 * s, 6, 7))
    m.box('leg_' + side, 'thigh' + q, (-3, -5, -5), (6, 11, 10), **k('thigh'))
    m.box('leg_' + side, 'sole' + q, (-2.5, 5, -7.6), (5, 3, 11), **k('sole'))


@m.body
def _(f, g, v):
    import numpy as np

    def coat_(t, seed):
        # soft locks that lie backwards and down
        q = np.stack([t.p[:, 0] * 0.8, t.p[:, 1] * 0.8, t.p[:, 2] * 0.42], 1)
        return (noise3(q, 1.7, seed) - 0.5) * 0.30 + (noise3(t.p, 6.0, seed + 1) - 0.5) * 0.12
    fur_ = Stuff(GOLDH, round=0.62, contrast=0.85, grain=coat_, rise=0.05, shade=0.26, lift=0.06, rim=0.0)
    f.lay('.*', fur_)
    f.lay(['muzzle', 'belly', 'hand', 'sole'], Stuff(CREAM, round=0.6, contrast=0.85, grain=coat_, rise=0.0, shade=0.26, lift=0.04))
    f.lay(['tail', 'nose'], Stuff(PINKH, round=0.6, contrast=0.8, grain=(2.0, 0.05), rise=0.0, shade=0.2))
    f.lay('eye', Stuff(ramp_('030205', '0c0810', '1c1420', '3a2c3c', n=10), round=1.0, contrast=1.0, grain=None, rise=0.0, shade=0.0, lift=0.0))
    f.lay('incisor', Stuff(ramp_('a87a30', 'd8a84c', 'f2d480', 'fff2c4', n=14), round=0.2, contrast=0.5, grain=None, rise=0.0, shade=0.0, solid=False))
    f.lay('whisk', Stuff(CREAM, round=0.0, contrast=0.0, grain=None, rise=0.0, shade=0.0, solid=False))
    f.paint(only=set(f.first))

    def markings(t):
        """Its colour is laid in space and not box by box: cream below and over the cheeks, a dark stripe along the back, a pale band behind the shoulder."""
        c = f.px[t.u, t.v]
        L = noise3(np.array([[t.x, t.y, t.z]]), 3.2, 611)[0]
        low = (t.y - 12.5 + (L - 0.5) * 5.0) / 3.0                              # everything below a wavy line
        if t.part == 'cheek' or t.part == 'skull' and t.y > 7.5 + (L - 0.5) * 3:
            low = max(low, 0.75 if t.part == 'cheek' else 0.9)
        if low > 0:
            lum = sum(c[:3]) / 765.0
            c = blend(c, at(CREAM, max(0.12, min(1.0, 0.30 + lum * 0.95))), min(1.0, low))
        d = abs(t.x)
        if t.y < 0.5 and d < 2.6 + (L - 0.5) * 1.6 and t.z > -14:
            c = blend(c, at(GOLDH, 0.20), 0.62 if d < 1.8 else 0.34)
        return tuple(c[:3]) + (255,)
    f.over(markings, ['barrel', 'rump', 'back', 'stern', 'skull', 'brow', 'cheek$', 'thigh$', 'arm$'])

    def face(t):
        if t.part == 'muzzle' and t.face == 'front':
            if t.fx == 4 and t.fy >= 1 or t.fy == 4 and t.fx in (3, 5) or t.fy == 5 and t.fx in (2, 6):
                return at(CREAM, 0.16)
            if t.fy in (2, 3) and t.fx in (1, 7) and t.fy == 3:
                return at(CREAM, 0.34)
        if t.part == 'skull' and t.face == 'front' and t.fy < 9 and abs(t.lx) < 2.4 - t.fy * 0.12:
            return blend(f.px[t.u, t.v], at(CREAM, 0.72), 0.55)
    f.over(face, ['muzzle', 'skull'])

    def eye(t):
        # black, a white spark where the light comes from, a little brown at the bottom, a pale rim
        if t.fy in (0, 4) and t.fx in (0, t.fw - 1) and t.face in ('left', 'front'):
            return at(GOLDH, 0.66)
        if (t.face, t.fx, t.fy) in (('left', 4, 1), ('left', 3, 1), ('left', 4, 2), ('front', 1, 1), ('front', 2, 1), ('front', 1, 2)):
            return rgb('ffffff')
        if t.fy == 3 and t.face in ('left', 'front'):
            return rgb('4a2c26')
        if t.face == 'top':
            return at(GOLDH, 0.60)
    f.over(eye, ['eye$'])
    f.over(lambda t: at(PINKH, 0.62 - 0.08 * abs(t.lx)) if t.face == 'front' and abs(t.lx) < 1.9 and t.fy > 0 else at(GOLDH, 0.40) if t.face != 'front' else None, ['ear$'])
    f.over(lambda t: at(PINKH, 0.7 if t.fx % 2 else 0.5) if t.face == 'front' and t.fy == t.fh - 1 or t.face == 'top' and t.fy == t.fh - 1 and t.fx % 2 else None, ['hand$', 'sole$'])
    f.over(lambda t: at(ramp_('a87a30', 'd8a84c', 'f2d480', 'fff2c4', n=14), 0.35 if t.fx == 1 else 0.95 - t.fy * 0.18) if t.face == 'front' else None, ['incisor'])

    def whisk(t):
        if t.face not in ('front', 'back'):
            return 'clear'
        x = abs(t.lx) - 4.4; y = t.ly + 1.4
        for a, b in ((0.6, 0.10), (2.6, 0.02), (4.6, -0.16)):
            if abs(y - (a - x * b * 1.6)) < 0.5:
                return at(CREAM, 0.95 - x * 0.03)
        return 'clear'
    f.over(whisk, ['whisk$'])


SCALE['hamster'] = 5
POSES['hamster'] = [{}, {'head': {'rot': (-10, 18, 6)}, 'cheek_l': {'scale': (1.5, 1.35, 1.4)}, 'cheek_r': {'scale': (1.5, 1.35, 1.4)}, 'arm_l': {'rot': (-40, 0, 0)}, 'leg_r': {'rot': (24, 0, 0)}}]


# ================================================================== small things of the wardrobe: the bent pin, a slipper, a handkerchief for a parachute
STEELR = ramp_('1c2028', '3c444e', '69747e', 'a0abb2', 'd6dee0', 'ffffff')
REDR = ramp_('3c0a10', '6e141c', 'a4242a', 'd04038', 'f07058', 'ffb8a0')
BLUER = ramp_('10223a', '1f4468', '2f6a94', '4a94b8', '7cc0d4', 'c2eaec')

m = Model('pin', 48, 32)
m.part('pin')
m.box('pin', 'shaft', (-0.5, -0.5, -7), (1, 1, 10))
m.box('pin', 'bend', (-0.5, -4.5, -8), (1, 5, 1))
m.box('pin', 'barb', (-0.5, -4.5, -7), (1, 1, 4))
m.box('pin', 'point', (-0.5, -3.5, -4), (1, 1, 1))
m.box('pin', 'bead', (-1.5, -1.5, 3), (3, 3, 3))


@m.body
def _(f, g, v):
    f.lay('.*', Stuff(STEELR, round=0.4, contrast=1.1, grain=None, rise=0.0, shade=0.1, lift=0.05))
    f.lay('bead', Stuff(REDR, round=1.0, contrast=1.0, grain=None, rise=0.0, shade=0.0, lift=0.05))
    f.paint(only=set(f.first))
    # (one white spot in the corner, from which the thread takes its colour: Look.PIN_U, PIN_V)
    f.px[47, 31] = (255, 255, 255, 255)


SCALE['pin'] = 14

m = Model('slipper', 64, 32)
m.part('foot')
m.box('foot', 'sole', (-2.5, 11.2, -5), (5, 1, 8))
m.box('foot', 'toe', (-2.5, 8.4, -5), (5, 3, 5), grow=0.12)
m.box('foot', 'heel', (-2.5, 9.4, 0), (5, 2, 3), grow=0.1)
m.box('foot', 'trim', (-2.5, 8.0, -0.6), (5, 1, 1), grow=0.25)
m.box('foot', 'pompon', (-1.5, 6.4, -5.2), (3, 3, 3))


@m.body
def _(f, g, v):
    f.lay('.*', Stuff(BLUER, round=0.6, contrast=0.9, grain=(1.6, 0.10), rise=0.0, shade=0.2, lift=0.04))
    f.lay('sole', Stuff(ramp_('24140c', '4a2e1c', '74502f', '9c7448'), round=0.1, contrast=0.7, grain=(1.5, 0.05), rise=0.0, shade=0.1))
    f.lay(['heel', 'trim', 'pompon'], Stuff(CREAM, round=0.8, contrast=0.8, grain=(1.1, 0.20), rise=0.0, shade=0.2, lift=0.06))
    f.paint(only=set(f.first))


SCALE['slipper'] = 12

m = Model('kerchief', 128, 96)
m.part('top')
m.box('top', 'crown', (-8, 0, -8), (16, 0, 16))
for i, (n, x, z, ry) in enumerate((('n', 0, -8, 0), ('s', 0, 8, 180), ('w', -8, 0, 90), ('e', 8, 0, -90))):
    m.part('side_' + n, 'top', (x, 0, z), (0, ry, 0))
    m.part('flap_' + n, 'side_' + n, (0, 0, 0), (34, 0, 0))
    m.box('flap_' + n, 'flap' if i == 0 else 'flap_' + n, (-8, 0, -10), (16, 0, 10), **({} if i == 0 else {'like': 'flap'}))
for i, (n, x, z, ry) in enumerate((('nw', -8, -8, 45), ('ne', 8, -8, -45), ('sw', -8, 8, 135), ('se', 8, 8, -135))):
    m.part('turn_' + n, 'top', (x, 0, z), (0, ry, 0))
    m.part('corner_' + n, 'turn_' + n, (0, 0, 0), (52, 0, 0))
    m.box('corner_' + n, 'corner' if i == 0 else 'corner_' + n, (-8, 0, -13), (16, 0, 13), **({} if i == 0 else {'like': 'corner'}))


@m.body
def _(f, g, v):
    f.lay('.*', Stuff(REDR, round=0.0, contrast=0.6, grain=(3.0, 0.10), rise=0.0, shade=0.0, lift=0.02, solid=False))
    f.paint(only=set(f.first))
    white = CREAM

    def print_(t):
        """A red handkerchief: white spots in rows, a white line along its hem."""
        if t.face not in ('top', 'bottom'):
            return 'clear'
        x, z = t.lx, t.lz
        c = f.px[t.u, t.v]
        dim = 0.78 if t.face == 'bottom' else 1.0
        base = lambda q: tuple(int(k * dim) for k in q[:3]) + (255,)
        if t.part == 'corner':
            # a wedge between two flaps
            wide = 7.2 * (1.0 - 0.10 * abs(z) / 13.0) * min(1.0, (abs(z) + 0.6) / 9.0)
            if abs(x) > wide + 0.4 or abs(z) > 13:
                return 'clear'
            rim = abs(z) > 10.8 and abs(z) < 12.0
        elif t.part == 'flap':
            rim = 7.6 < abs(z) < 8.8
        else:
            rim = False
        if rim:
            return base(at(white, 0.80))
        a, b = int(math.floor(x + 32)), int(math.floor(z + 32))
        if t.part == 'crown' and max(abs(x), abs(z)) < 3.2 and (abs(x) + abs(z) < 3.4):
            return base(at(white, 0.86 if abs(x) + abs(z) > 1.6 else 0.62))
        if (a % 5 in (1, 2)) and (b % 5 in (1, 2)) and (a // 5 + b // 5) % 2:
            return base(at(white, 0.88))
        return base(c)
    f.over(print_, ['crown', 'flap$', 'corner$'])


SCALE['kerchief'] = 7
