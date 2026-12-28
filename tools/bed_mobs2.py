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


# ================================================================== small things of the wardrobe: the bent pin, a slipper, a handkerchief for a parachute
CREAM = ramp_('8c7862', 'b8a48a', 'dccab0', 'f2e6d2', 'fffaf0')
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
