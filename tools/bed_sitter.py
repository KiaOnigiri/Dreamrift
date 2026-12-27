"""«Under the bed»: the one on the chair. A heap of clothes that gets up: a broomstick, four hangers, and over them everything that hung on the back of the chair.
As coarse as the Bogey is (bed_bogey.py): four sixteenths of a block to a texel, so that he is sixty-three of them high. Each thing he wears is a part of its
own, since one pulls them off him one by one."""
import math
from bed_form import *
from bed_form import _hash

SIDES = (('l', 1), ('r', -1))
K = lambda s, n: ({} if s > 0 else {'like': n, 'mirror': True})
Q = lambda s: '' if s > 0 else '_'
T = lambda *a: [rgb(c) for c in a]

GOWN = T('2a2447', '3a3262', '4a4179', '5c5190', '7166a6')
CHECK = T('4d6787', '6f8fa6')
SATIN_ = T('356462', '4a827d', '6aa39a', '93c4b6')
JEANS = T('1d3152', '294469', '365a84', '4a729d', '6289b2')
WOOL = T('7c1a22', 'a2272c', 'c33c3a', 'd85a4c')
WHITE_ = T('b3a99e', 'd4cabb', 'ece4d6')
SHIRT_ = T('9aa4bd', 'c3cbd9', 'e3e7ec', 'f5f6f4')
MUSTARD = T('8c6117', 'b98526', 'd9a93a', 'ecc760')
VIOLET = T('4c2a66', '6b4186', '8a5ea5')
HATTER = T('4a3420', '6a4d31', '8a6a48', 'a68759')
BAND = T('1b1829', '2c2842')
LEATHER = T('3a2114', '5a3620', '7a4e30')
BRASS_ = T('8a5f16', 'cc9c34', 'f2cd66')
STICK_ = T('6d482a', '96683e', 'b98a58')
WIRE = T('7d858c', 'aab2b8', 'd9dee0')
VOID = T('020204', '07060c', '0e0c16')
EYE = {'d': rgb('b8690f'), 'y': rgb('ffcc44'), 'w': rgb('fff6cc')}
TEETH = T('4a443c', '8e836c', 'c6bb99', 'f2ead0')


def woven(name, tones, base, folds=0):
    """Cloth: one tone, folds of the next darker one down it, a lighter row where it lies over something, a darker one at its hem."""
    n = sum(ord(c) * (i + 3) for i, c in enumerate(name))

    def f(t):
        v = base
        if t.face in ('top', 'bottom'):
            return tones[max(0, min(len(tones) - 1, v + (1 if t.face == 'top' else -2)))]
        c = t.fx + AROUND[t.face]
        if folds and _hash(c, 1, n) < 0.30 and t.fy > int(4 * _hash(c, 2, n)):
            v -= 1
        elif _hash(c // 2, t.fy // 3, n + 7) > 0.84:
            v += 1
        if t.fy == t.fh - 1:
            v -= 1
        return tones[max(0, min(len(tones) - 1, v))]
    return f


m = Model('sitter', 128, 128)
m.part('hips', None, (0, -2, 0))
# trousers
m.part('trousers', 'hips')
m.box('trousers', 'seat', (-5, -2, -3), (10, 5, 6))
for side, s in SIDES:
    m.part('leg_' + side, 'hips', (2.5 * s, 2, 0), (0, 0, -3 * s))
    m.box('leg_' + side, 'thigh' + Q(s), (-2.5, 0, -2.5), (5, 13, 5), **K(s, 'thigh'))
    m.part('shin_' + side, 'leg_' + side, (0, 12, 0), (4, 0, 2 * s))
    m.box('shin_' + side, 'calf' + Q(s), (-2, 0, -2), (4, 11, 4), **K(s, 'calf'))
    m.box('shin_' + side, 'cuff' + Q(s), (-2.5, 10, -2.5), (5, 2, 5), **K(s, 'cuff'))
# the belt, whose end hangs down
m.part('belt', 'hips', (0, -2, 0), (0, 0, 4))
m.box('belt', 'strap', (-5, -1, -3), (10, 2, 6), grow=0.25)
m.box('belt', 'buckle', (-1.5, -1.5, -4), (3, 3, 1))
m.part('strap_end', 'belt', (2.5, 0, -3.5), (-10, 0, -18))
m.box('strap_end', 'tongue', (-0.5, 0, -0.5), (1, 8, 1))
# what holds it all up: a broomstick for a spine, hangers for ribs
m.part('spine', 'hips', (0, -2, 0.5), (10, 0, 0))
m.box('spine', 'stick', (-0.5, -19, -0.5), (1, 20, 1))
for k, (y, wide) in enumerate(((-16, 5), (-13, 4), (-10, 4), (-7, 3))):
    m.part(f'rib{k}', 'spine', (0, y, 0), (0, (6, -7, 5, -4)[k], 0))
    for side, s in SIDES:
        m.part(f'rib{k}_{side}', f'rib{k}', (0, 0, 0), (0, 0, 18 * s))
        m.box(f'rib{k}_{side}', f'bar{k}' + Q(s), (0 if s > 0 else -wide, -0.5, -0.5), (wide, 1, 1), **K(s, f'bar{k}'))
# the hook of the topmost: it is his neck
m.part('hook', 'spine', (0, -18, 0), (-6, 0, 0))
m.box('hook', 'neck', (-0.5, -5, -0.5), (1, 5, 1))
m.box('hook', 'bend', (-0.5, -6, -2.5), (1, 1, 3))
m.box('hook', 'fall', (-0.5, -5, -2.5), (1, 2, 1))
# the shirt
m.part('shirt', 'spine')
m.box('shirt', 'front', (-4, -17, -3), (8, 18, 5))
m.part('tails', 'shirt', (0, 1, 0))
m.box('tails', 'tail', (-4.5, 0, -3), (9, 3, 5))
# the jumper, with its sleeves
m.part('jumper', 'spine')
m.box('jumper', 'trunk', (-5, -18, -3.5), (10, 16, 6))
for side, s in SIDES:
    m.part('arm_' + side, 'spine', (6 * s, -17, 0), (0, 0, -9 * s))
    m.box('arm_' + side, 'sleeve' + Q(s), (-2, -1, -2), (4, 13, 4), **K(s, 'sleeve'))
    m.part('fore_' + side, 'arm_' + side, (0, 11, 0), (-14, 0, 5 * s))
    m.box('fore_' + side, 'lower' + Q(s), (-1.5, 0, -1.5), (3, 11, 3), **K(s, 'lower'))
    m.box('fore_' + side, 'wrist' + Q(s), (-2, 10, -2), (4, 2, 4), **K(s, 'wrist'))
    m.part('hand_' + side, 'fore_' + side, (0, 12, 0), (-8, 0, 0))
    m.box('hand_' + side, 'palm' + Q(s), (-1.5, 0, -1.5), (3, 2, 3), **K(s, 'palm'))
    for j, (x, z, a) in enumerate(((1, -1, -12), (0, -1, -12), (-1, -1, -12), (0, 1, 26))):
        m.part(f'claw{j}_{side}', 'hand_' + side, (x * s, 2, z), (a, 0, 0))
        m.box(f'claw{j}_{side}', f'claw{j}{side}', (-0.5, 0, -0.5), (1, 4, 1), **({} if j == 0 and s > 0 else {'like': 'claw0l'}))
# the dressing gown hangs open over all of it
m.part('robe', 'spine')
m.box('robe', 'back', (-7, -19, 2), (14, 18, 2))
m.part('skirt', 'robe', (0, -2, 2.5), (3, 0, 0))
m.box('skirt', 'train', (-7, 0, -0.5), (14, 18, 2))
for side, s in SIDES:
    m.box('robe', 'side' + Q(s), (5 if s > 0 else -7, -19, -4), (2, 18, 6), **K(s, 'side'))
    m.box('robe', 'shoulder' + Q(s), (2 if s > 0 else -8, -20, -4), (6, 2, 8), **K(s, 'shoulder'))
    m.part('flap_' + side, 'robe', (6 * s, -2, -0.5), (0, 0, -4 * s))
    m.box('flap_' + side, 'flap' + Q(s), (-1, 0, -3.5), (2, 18, 6), **K(s, 'flap'))
    m.box('robe', 'lapel' + Q(s), (3 if s > 0 else -5, -19, -4.5), (2, 18, 1), **K(s, 'lapel'))
    m.part('cape_' + side, 'arm_' + side)
    m.box('cape_' + side, 'over' + Q(s), (-2.5, -1.5, -2.5), (5, 9, 5), **K(s, 'over'))
    m.box('cape_' + side, 'turn' + Q(s), (-2.5, 7, -2.5), (5, 2, 5), grow=0.25, **K(s, 'turn'))
# the scarf goes twice round where a neck would be
m.part('scarf', 'spine', (0, -18, 0), (6, 0, 0))
m.box('scarf', 'wrap', (-4, -3, -4), (8, 3, 8))
m.part('wrap2', 'scarf', (0, -3, 0), (-6, 14, 4))
m.box('wrap2', 'wound', (-3.5, -2, -3.5), (7, 2, 7))
for side, s, x, long in (('l', 1, 2.5, 6), ('r', -1, -1.5, 5)):
    m.part('end0_' + side + 's', 'scarf', (x, -1, -4), (-6, 0, -6 * s))
    m.box('end0_' + side + 's', 'fall0' + side, (-1.5, 0, -1), (3, long, 1))
    m.part('end1_' + side + 's', 'end0_' + side + 's', (0, long, 0), (4, 0, 4 * s))
    m.box('end1_' + side + 's', 'fall1' + side, (-1.5, 0, -1), (3, long, 1))
    m.part('end2_' + side + 's', 'end1_' + side + 's', (0, long, 0), (4, 0, 3 * s))
    m.box('end2_' + side + 's', 'fall2' + side, (-1.5, 0, -1), (3, 5, 1))
# under the hat there is nobody. But it looks, and it has teeth
m.part('head', 'spine', (0, -22, -1), (-4, 0, 0))
m.box('head', 'void', (-4, -8, -4), (8, 8, 7))
m.box('head', 'teeth_u', (-4, -3, -4.3), (8, 3, 0))
m.part('jaw', 'head', (0, 0, 2), (6, 0, 0))
m.box('jaw', 'chin', (-4, 0, -6.5), (8, 2, 7))
m.box('jaw', 'teeth_d', (-4, -2, -6.5), (8, 2, 0))
m.part('hat', 'head', (0, -7, 0), (-5, 0, 7))
m.box('hat', 'brim', (-7, -1, -7), (14, 1, 13))
m.box('hat', 'crown', (-4, -6, -4), (8, 5, 7), grow=0.3)
m.box('hat', 'peak', (-3, -7, -3), (6, 1, 5), grow=0.3)


@m.body
def _(f, g, v):
    # the gown: a check as wide as a hand; inside it is quite dark
    def gown(name, dy=0):
        w = woven(name, GOWN, 2, 1)
        inner = {'back': ('front',), 'train': ('front',), 'side': ('right', 'top'), 'flap': ('right', 'top')}.get(name, ())

        def p(t):
            if t.face in inner:
                return GOWN[0]
            if t.face == 'bottom':
                return VOID[2]
            if t.face == 'top':
                return GOWN[3]
            a, b = t.fx % 5 == 2, (t.fy + dy) % 5 == 2
            return CHECK[1] if a and b else CHECK[0] if (a or b) else w(t)
        return p
    for n, dy in (('back', 0), ('train', 3), ('side', 0), ('flap', 3), ('over', 1)):
        f.over(gown(n, dy), [n])
    f.over(lambda t: GOWN[3 if t.face == 'top' and _hash(t.fx // 2, t.fy // 2, 5) > 0.3 else 4 if t.face == 'top' else 2 if t.fy == 0 else 1], ['shoulder'])
    f.over(lambda t: SATIN_[2 if t.fx == 0 or t.face != 'front' else 1] if t.fy % 9 != 8 else SATIN_[0], ['lapel'])
    f.over(lambda t: SATIN_[3 if t.face == 'top' else 2 if t.fy == 0 else 1] if t.face != 'bottom' else VOID[2], ['turn'])
    # the trousers: a patch on each knee, a fly, a pocket behind
    for n in ('seat', 'thigh', 'calf'):
        f.over(woven(n, JEANS, 2, 1), [n])
    f.over(lambda t: JEANS[4 if t.fy == 0 or t.face == 'top' else 3] if t.face != 'bottom' else VOID[1], ['cuff'])
    f.over(lambda t: (VIOLET[1 + (t.fx + t.fy) % 2]) if t.face == 'front' and 1 <= t.fx <= 3 and 8 <= t.fy <= 11 else None, ['thigh'])
    f.over(lambda t: JEANS[0] if t.face == 'front' and t.fx == 5 and t.fy > 0 else JEANS[4] if t.face == 'back' and t.fy in (1, 4) and t.fx in (1, 2, 3, 6, 7, 8) else None, ['seat'])
    # the belt
    f.over(lambda t: LEATHER[2 if t.fy == 0 or t.face == 'top' else 1], ['strap']); f.over(lambda t: LEATHER[0] if t.fy in (3, 5) and t.face == 'front' else LEATHER[1 if t.fy < 7 else 0], ['tongue'])
    f.over(lambda t: LEATHER[0] if t.face == 'front' and (t.fx, t.fy) == (1, 1) else BRASS_[2 if t.fy == 0 or t.face == 'top' else 1], ['buckle'])
    f.over(lambda t: STICK_[2 if t.face == 'front' else 1 if t.fy % 7 else 0], ['stick', 'bar0', 'bar1', 'bar2', 'bar3'])
    f.over(lambda t: WIRE[2 if t.face in ('front', 'top') else 1], ['neck', 'bend', 'fall'])
    # the shirt: thin blue lines, a row of buttons
    f.over(lambda t: (SHIRT_[0] if t.fx % 3 == 1 else SHIRT_[2 if t.fy < 13 else 1]) if t.face not in ('top', 'bottom') else SHIRT_[2], ['front', 'tail'])
    f.over(lambda t: SHIRT_[3] if t.face == 'front' and t.fx in (3, 4) else None, ['front'])
    f.over(lambda t: BAND[1] if t.face == 'front' and t.fx == 3 and t.fy % 4 == 2 else None, ['front'])

    # the jumper: stripes that go round it, and round its sleeves
    def stripes(name, by, low):
        def p(t):
            if t.face in ('top', 'bottom'):
                return WOOL[2] if t.face == 'top' else VOID[1]
            if low and t.fy >= t.fh - 2:
                return WHITE_[1 + (t.fx % 2)]
            shade = 1 if _hash((t.fx + AROUND[t.face]) // 2, t.fy // 2, 41) > 0.78 else 0
            return (WHITE_[2 - shade] if (t.fy + by) % 5 < 2 else WOOL[2 - shade])
        return p
    f.over(stripes('trunk', 0, True), ['trunk']); f.over(stripes('sleeve', 1, False), ['sleeve']); f.over(stripes('lower', 3, False), ['lower'])
    f.over(lambda t: WHITE_[1 + t.fx % 2] if t.face not in ('top', 'bottom') else WHITE_[1] if t.face == 'top' else VOID[1], ['wrist'])
    f.over(lambda t: VOID[1], ['palm']); f.over(lambda t: WIRE[min(2, t.fy)] if t.face not in ('top', 'bottom') else WIRE[2 if t.face == 'bottom' else 0], ['claw0l'])

    # the scarf
    def scarf(t):
        k = t.fx if t.part in ('wrap', 'wound') else t.fy + (0 if '0' in t.part else 6 if '1' in t.part else 12)
        ramp = VIOLET if k % 5 < 2 else MUSTARD
        if t.part.startswith('fall2') and t.fy == t.fh - 1 and (t.fx % 2 or t.face in ('left', 'right', 'bottom')):
            return 'clear'                                                # (its fringe)
        if t.face in ('top', 'bottom') and t.part in ('wrap', 'wound'):
            return VOID[2] if 1 < t.fx < t.fw - 2 and 1 < t.fy < t.fh - 2 else MUSTARD[1]
        return ramp[2 if t.fy == 0 or t.face == 'top' else 1]
    f.over(scarf, ['wrap', 'wound', 'fall0l', 'fall1l', 'fall2l', 'fall0r', 'fall1r', 'fall2r'])

    # the hat: its corners are worn off, and it has been sat on
    def hat(t):
        if t.part == 'brim':
            if t.face in ('top', 'bottom') and min(t.fx, t.fw - 1 - t.fx) + min(t.fy, t.fh - 1 - t.fy) < 2:
                return 'clear'
            if t.face not in ('top', 'bottom') and not 1 < t.fx < t.fw - 2:
                return 'clear'
            return HATTER[0] if t.face == 'bottom' else HATTER[3] if t.face != 'top' or min(t.fx, t.fy, t.fw - 1 - t.fx, t.fh - 1 - t.fy) == 0 else HATTER[2]
        if t.part == 'crown' and t.fy >= 3 and t.face not in ('top', 'bottom'):
            return BAND[1 if t.fy == 3 else 0] if not (t.face == 'left' and t.fx == 3 and t.fy == 3) else BRASS_[2]
        k = _hash((t.fx + AROUND.get(t.face, 400)) // 2, t.fy // 2, 61)
        if t.part == 'peak' and t.face == 'top' and t.fx in (2, 3) and t.fy > 1:
            return HATTER[1]
        return HATTER[(3 if t.face == 'top' else 2) - (1 if k < 0.25 else 0)]
    f.over(hat, ['brim', 'crown', 'peak'])

    f.over(lambda t: VOID[0 if t.face != 'top' else 1], ['void']); f.over(lambda t: VOID[1 if t.face in ('front', 'left', 'right') else 0], ['chin'])
    # teeth: long and thin, dark at the root and pale at the end, and none of them quite like its neighbour
    f.over(lambda t: TEETH[min(3, t.fy + 1)] if t.face == 'front' and t.fy < (2, 3, 1, 3, 2, 3, 1, 2)[t.fx] else 'clear', ['teeth_u'])
    f.over(lambda t: TEETH[min(3, 1 - t.fy + 1)] if t.face == 'front' and 1 - t.fy < (1, 1, 2, 1, 2, 1, 2, 1)[t.fx] else 'clear', ['teeth_d'])
    # and the eyes: two lamps far in
    g.boxes = dict(f.boxes)
    rows = {(1, 2): 'y', (2, 2): 'w', (1, 3): 'd', (2, 3): 'y', (5, 2): 'y', (6, 2): 'y', (5, 3): 'y', (6, 3): 'd'}

    def eyes(t):
        c = rows.get((t.fx, t.fy)) if t.face == 'front' else None
        if c:
            g.px[t.u, t.v] = tuple(EYE[c][:3]) + (255,)
            return EYE[c]
    f.over(eyes, ['void'])


SCALE['sitter'] = 8
POSES['sitter'] = [{'arm_l': {'rot': (-24, 0, 0)}, 'arm_r': {'rot': (10, 0, 0)}, 'jaw': {'rot': (14, 0, 0)}, 'leg_l': {'rot': (-16, 0, 0)}, 'shin_l': {'rot': (14, 0, 0)}, 'leg_r': {'rot': (12, 0, 0)}},
                   {'robe': H, 'cape_l': H, 'cape_r': H, 'jumper': H, 'shirt': H, 'arm_l': H, 'arm_r': H, 'scarf': H, 'head': H}]
