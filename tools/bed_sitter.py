"""«Under the bed»: the one on the chair. A heap of clothes that gets up: a broomstick, four hangers, and over them everything that hung on the back of the chair.
As coarse as the Bogey is (bed_bogey.py): four sixteenths of a block to a texel, so that he is sixty-three of them high. Each thing he wears is a part of its
own, since one pulls them off him one by one."""
import math
from bed_form import *
from bed_form import _hash
from form import Stuff

SIDES = (('l', 1), ('r', -1))
K = lambda s, n: ({} if s > 0 else {'like': n, 'mirror': True})
Q = lambda s: '' if s > 0 else '_'
T = lambda *a: [rgb(c) for c in a]

GOWN = T('17122a', '221b3c', '2f2650', '3e3367', '504380', '65569b', '7f70b6', '9d90cf')
CHECK = T('16262f', '20353f', '2d4851', '3e5f67', '54797e', '709597', '92b4b0', 'b6d1c8')
SATIN_ = T('15302f', '204743', '2f625b', '427f75', '5b9c8f', '7cb9a8', 'a6d5c2', 'd2ecdc')
JEANS = T('101d33', '182c4a', '234063', '32577f', '46719b', '5f8cb5', '80a9cc', 'a9c9e0')
WOOL = T('420a12', '63121b', '8a1b25', 'b02c30', 'cf463f', 'e4695a', 'f29782')
WHITE_ = T('5f574f', '80766b', 'a1968a', 'c0b5a6', 'dad0c0', 'ece4d6', 'faf6ec')
SHIRT_ = T('5c6680', '7d88a2', '9ea9bf', 'bec7d6', 'd9dfe8', 'edf0f3', 'ffffff')
MUSTARD = T('4e330b', '704b10', '966817', 'bb8724', 'd7a43a', 'ebc05c', 'f8dd8e')
VIOLET = T('2a163c', '3e2456', '563571', '71498e', '8d63aa', 'aa83c4', 'c9a9dc')
HATTER = T('24170d', '382515', '503820', '6b4d2e', '876641', 'a38158', 'be9f76', 'd9bf98')
BAND = T('0f0d1a', '1b1829', '2c2842', '413c5e')
LEATHER = T('24130a', '3c2212', '58351d', '774b2b', '98673f')
BRASS_ = T('6a430e', 'a3731f', 'd6a63a', 'f6d876')
STICK_ = T('4c301a', '6d482a', '8f663c', 'b38853', 'd3ac74')
WIRE = T('4d555e', '7d858c', 'aab2b8', 'd9dee0', 'ffffff')
VOID = T('020204', '07060c', '0e0c16')
EYE = {'r': rgb('5e260a'), 'd': rgb('b8690f'), 'o': rgb('ec9a24'), 'y': rgb('ffcc44'), 'w': rgb('fff6cc'), 'k': rgb('0b0709')}
TEETH = T('2b2623', '5a5042', '8e836c', 'c6bb99', 'f2ead0')


def drawn_(rows):
    """Teeth, drawn pixel by pixel; a dash is a hole."""
    return lambda t: 'clear' if t.face != 'front' or rows[t.fy][t.fx] == '-' else TEETH[int(rows[t.fy][t.fx])]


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
    for j, (x, z, a, b) in enumerate(((1.4, -0.7, -16, -15), (0, -1.2, -24, 0), (-1.4, -0.7, -16, 15), (0.3, 1.2, 28, 0))):
        m.part(f'claw{j}_{side}', 'hand_' + side, (x * s, 1.6, z), (a, 0, b * s))
        m.box(f'claw{j}_{side}', f'claw{j}{side}', (-0.5, 0, -0.5), (1, 4, 1), **({} if j == 0 and s > 0 else {'like': 'claw0l'}))
        m.part(f'bent{j}_{side}', f'claw{j}_{side}', (0, 3.5, 0), (38 if j < 3 else -44, 0, 0))
        m.box(f'bent{j}_{side}', f'bent{j}{side}', (-0.5, 0, -0.5), (1, 3, 1), **({} if j == 0 and s > 0 else {'like': 'bent0l'}))
# the dressing gown hangs open over all of it
m.part('robe', 'spine')
m.box('robe', 'back', (-7, -19, 2), (14, 18, 2))
m.part('skirt', 'robe', (0, -2, 2.5), (3, 0, 0))
m.box('skirt', 'train', (-7, 0, -0.5), (14, 18, 2))
m.box('robe', 'collar', (-5, -22, 1.5), (10, 3, 2))
for side, s in SIDES:
    m.box('robe', 'side' + Q(s), (5 if s > 0 else -7, -19, -4), (2, 18, 6), **K(s, 'side'))
    m.box('robe', 'shoulder' + Q(s), (2 if s > 0 else -8, -20, -4.2), (6, 2, 8), **K(s, 'shoulder'))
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
m.box('head', 'void', (-4.5, -8, -4), (9, 8, 7))
m.box('head', 'teeth_u', (-4.5, -3, -4.3), (9, 3, 0))
m.part('jaw', 'head', (0, 0, 2), (6, 0, 0))
m.box('jaw', 'chin', (-4.5, 0, -6.5), (9, 2, 7))
m.box('jaw', 'teeth_d', (-4.5, -2, -6.5), (9, 2, 0))
m.part('hat', 'head', (0, -7, 0), (-5, 0, 7))
m.box('hat', 'brim', (-7, -1, -7), (14, 1, 13))
m.box('hat', 'crown', (-4, -6, -4), (8, 5, 7), grow=0.3)
m.box('hat', 'peak', (-3, -7, -3), (6, 1, 5), grow=0.3)


@m.body
def _(f, g, v):
    size = lambda n: f.boxes[n][2:5]
    for n, every in (('back', (3, 5)), ('train', (3, 5)), ('side', (3, 4)), ('flap', (3, 4)), ('over', (2, 4)), ('shoulder', (3, 5))):
        f.lay(n + '_?$', Stuff(GOWN, round=0.15, contrast=0.75, rise=0.10, shade=0.60, lift=0.05, grain=Cloth(n, size(n), every, 1.5, 0.9, 0.5, 8, 0.45)))
    for n in ('lapel', 'turn', 'collar'):
        f.lay(n + '_?$', Stuff(SATIN_, round=0.35, contrast=1.0, rise=0.10, shade=0.50, lift=0.02, grain=Cloth(n, size(n), (2, 3), 1.0, 0.8, 0.3, 8, 0.8, False)))
    for n in ('seat', 'thigh', 'calf', 'cuff'):
        f.lay(n + '_?$', Stuff(JEANS, round=0.30, contrast=0.9, rise=0.06, shade=0.55, lift=0.02, grain=Cloth(n, size(n), (2, 4), 1.1, 1.0, 0.9, 8, 0.6)))
    f.lay(['trunk', 'sleeve', 'lower', 'wrist'], Stuff(WOOL, round=0.45, contrast=0.9, rise=0.04, shade=0.60, lift=0.02, grain=Knit('jumper', 7, 0.35, 0.55)))
    f.lay(['wrap', 'wound', 'fall'], Stuff(MUSTARD, round=0.45, contrast=0.9, rise=0.0, shade=0.55, lift=0.04, grain=Knit('scarf', 7, 0.45)))
    f.lay(['front', 'tail'], Stuff(SHIRT_, round=0.25, contrast=0.9, rise=0.0, shade=0.55, lift=0.10, grain=Cloth('front', size('front'), (2, 4), 1.0, 0.4, 0.3, 7, 0.7)))
    f.lay(['brim', 'crown', 'peak'], Stuff(HATTER, round=0.30, contrast=0.9, rise=0.0, shade=0.45, lift=0.02, grain=(2.0, 0.16), seed=61))
    f.lay(['strap', 'tongue'], Stuff(LEATHER, round=0.4, rise=0.0, shade=0.30, lift=0.04, grain=(1.5, 0.14), seed=7))
    f.lay(['stick', 'bar'], Stuff(STICK_, round=0.5, rise=0.0, shade=0.20, grain=(1.5, 0.12), seed=3))
    f.lay(['void', 'chin'], Stuff(VOID, grain=None))
    f.paint(tidy=False)
    ramp = lambda r, i: r[max(0, min(len(r) - 1, i))]

    # the gown: a check of green threads, each with its shadow beside it; inside it is quite dark; the pocket is trimmed with satin
    def gown(dy):
        inner = {'back': ('front',), 'train': ('front',), 'side': ('right',), 'flap': ('right',)}

        def p(t, i):
            n = t.part.rstrip('_')
            if t.face in inner.get(n, ()):
                return GOWN[0 if t.fx % 3 else 1]
            if t.face == 'bottom':
                return GOWN[0]
            if n == 'flap' and t.face == 'left' and 1 <= t.fx <= 4 and 3 <= t.fy <= 8:
                return ramp(SATIN_, i + 1) if t.fy == 3 else GOWN[max(0, i - 2)] if t.fx in (1, 4) or t.fy == 8 else ramp(GOWN, i + 1)
            if n in ('train', 'flap') and t.fy == t.fh - 1 and _hash(t.fx + AROUND.get(t.face, 0), 3, 97) > 0.72:
                return 'clear'                                           # (frayed)
            if t.face == 'top':
                return ramp(CHECK, i) if t.fx % 6 == 2 else None
            a, b = t.fx % 6, (t.fy + dy) % 6
            if a == 2 and b == 2:
                return ramp(CHECK, i + 1)
            if a == 2 or b == 2:
                return ramp(CHECK, i - (1 if (t.fx + t.fy) % 2 else 0))
            return ramp(GOWN, i - 1) if a == 3 or b == 3 else None
        return p
    for n, dy in (('back', 0), ('train', 5), ('side', 0), ('flap', 4), ('over', 1), ('shoulder', 0)):
        again(f, [n], GOWN, gown(dy))
    again(f, ['lapel'], SATIN_, lambda t, i: ramp(SATIN_, i + 2) if t.face == 'front' and (t.fx + t.fy) % 7 == 0 else ramp(SATIN_, i - 2) if t.face == 'front' and t.fx == 1 else None)
    f.over(lambda t: VOID[2] if t.face == 'bottom' else None, ['turn', 'cuff', 'sleeve', 'lower', 'wrist'])

    # the trousers: seams sewn with yellow thread, a patch on each knee, a fly, pockets
    thread = lambda t, i: ramp(MUSTARD, i - 1)
    again(f, ['seat'], JEANS, lambda t, i: ramp(JEANS, i - 2) if t.face == 'front' and t.fx == 5 and t.fy > 0 else ramp(JEANS, i - 2) if t.face == 'front' and (t.fx, t.fy) in ((1, 1), (2, 2), (8, 1), (7, 2)) else thread(t, i) if t.face == 'back' and (t.fy in (1, 4) and t.fx in (1, 2, 3, 6, 7, 8)) and (t.fx + t.fy) % 2 == 0 else ramp(JEANS, i - 1) if t.face == 'back' and t.fx in (1, 3, 6, 8) else None)
    patch = {(x, y) for x in range(0, 4) for y in range(7, 12)}
    again(f, ['thigh'], JEANS, lambda t, i: (thread(t, i + 1) if (t.fx in (0, 3) or t.fy in (7, 11)) and (t.fx + t.fy) % 2 else ramp(VIOLET, i + (1 if (t.fx + t.fy) % 2 else -1))) if t.face == 'front' and (t.fx, t.fy) in patch
          else thread(t, i) if t.face == 'left' and t.fx == 2 and t.fy % 2 else ramp(JEANS, i - 2) if t.face == 'left' and t.fx == 3 else ramp(JEANS, i + 1) if t.face == 'front' and t.fy < 7 and t.fx in (2, 3) else None)
    again(f, ['calf'], JEANS, lambda t, i: thread(t, i) if t.face == 'left' and t.fx == 1 and t.fy % 2 else ramp(JEANS, i - 2) if t.face == 'left' and t.fx == 2 else None)
    again(f, ['cuff'], JEANS, lambda t, i: ramp(JEANS, i + (2 if t.fy == 0 else 1)) if t.face not in ('top', 'bottom') else None)
    # the belt
    again(f, ['strap'], LEATHER, lambda t, i: ramp(LEATHER, i + (1 if t.fy == 0 else -1)) if t.face not in ('top', 'bottom') else None)
    f.over(lambda t: VOID[1] if t.face == 'front' and t.fy in (2, 4) else None, ['tongue'])
    f.over(lambda t: VOID[1] if t.face == 'front' and (t.fx, t.fy) == (1, 1) else BRASS_[3 if t.face == 'top' or t.face == 'front' and t.fx + t.fy < 2 else 1 if t.fx + t.fy > 2 else 2], ['buckle'])
    f.over(lambda t: WIRE[{'front': 3, 'top': 4, 'right': 2, 'left': 1}.get(t.face, 1)], ['neck', 'bend', 'fall'])
    # the shirt: thin blue lines, a row of buttons
    again(f, ['front', 'tail'], SHIRT_, lambda t, i: ramp(SHIRT_, i - 2) if t.fx % 3 == 1 and t.face not in ('top', 'bottom') else None)
    again(f, ['front'], SHIRT_, lambda t, i: (BAND[2] if t.fy % 4 == 2 and t.fx == 3 else ramp(SHIRT_, i + (2 if t.fx == 3 else 1))) if t.face == 'front' and t.fx in (3, 4) else None)

    # the jumper: stripes that go round it, and round its sleeves; ribbed below and at the wrists
    def stripes(by, low):
        def p(t, i):
            if t.face in ('top', 'bottom'):
                return None
            if low and t.fy >= t.fh - 2:
                return ramp(WHITE_, i + (1 if t.fx % 2 else -1))
            return ramp(WHITE_, i + 1) if (t.fy + by) % 5 < 2 else None
        return p
    for n, by, low in (('trunk', 0, True), ('sleeve', 1, False), ('lower', 3, False)):
        again(f, [n], WOOL, stripes(by, low))
    again(f, ['wrist'], WOOL, lambda t, i: ramp(WHITE_, i + (1 if t.fx % 2 else -1)) if t.face != 'bottom' else None)
    f.over(lambda t: VOID[1], ['palm'])
    f.over(lambda t: WIRE[min(4, 1 + t.fy) - (1 if t.face in ('left', 'back') else 0)] if t.face not in ('top', 'bottom') else WIRE[1], ['claw0l'])
    f.over(lambda t: WIRE[max(0, 3 - t.fy) + (1 if t.face in ('front', 'right') else 0)] if t.face not in ('top', 'bottom') else WIRE[1], ['bent0l'])

    # the scarf, striped, with a fringe
    def scarf(t, i):
        k = t.fx + {'front': 0, 'left': 8, 'back': 16, 'right': 24}.get(t.face, 0) if t.part in ('wrap', 'wound') else t.fy + (0 if '0' in t.part else 6 if '1' in t.part else 12)
        if t.part.startswith('fall2') and t.fy >= t.fh - 1 and (t.fx % 2 or t.face in ('left', 'right', 'bottom')):
            return 'clear'
        if t.face in ('top', 'bottom') and t.part in ('wrap', 'wound'):
            return VOID[2] if 1 < t.fx < t.fw - 2 and 1 < t.fy < t.fh - 2 else None
        return ramp(VIOLET, i) if k % 5 < 2 else None
    again(f, ['wrap', 'wound', 'fall0l', 'fall1l', 'fall2l', 'fall0r', 'fall1r', 'fall2r'], MUSTARD, scarf)

    # the hat: felt; its corners are worn off, it has been sat on, and in its band there is still the ticket of the cloakroom
    def hat(t, i):
        rim = min(t.fx, t.fy, t.fw - 1 - t.fx, t.fh - 1 - t.fy)
        if t.part == 'brim':
            if t.face in ('top', 'bottom') and min(t.fx, t.fw - 1 - t.fx) + min(t.fy, t.fh - 1 - t.fy) < 2:
                return 'clear'
            if t.face not in ('top', 'bottom') and not 1 < t.fx < t.fw - 2:
                return 'clear'
            return HATTER[1 if (t.fx + t.fy) % 3 else 0] if t.face == 'bottom' else ramp(HATTER, i + 1) if t.face != 'top' or rim == 0 else ramp(HATTER, i - 1) if rim == 1 else None
        if t.face in ('top', 'bottom'):
            return ramp(HATTER, i - 3) if t.part == 'peak' and t.fx in (2, 3) and t.fy > 0 else ramp(HATTER, i + 1) if rim == 0 else None
        if t.part == 'crown' and t.fy >= 3:
            if t.face == 'front' and t.fx in (5, 6) and t.fy < 5:
                return (rgb('8b3a34') if (t.fx, t.fy) == (5, 4) else rgb('efe3c0') if t.fx == 5 else rgb('cdbd95'))
            return BAND[3 if t.fy == 3 and (t.fx + AROUND[t.face]) % 3 else 2 if t.fy == 3 else 1]
        return ramp(HATTER, i + 1) if t.fx in (0, t.fw - 1) and _hash(t.fy, t.fx, 63) > 0.3 else None
    again(f, ['brim', 'crown', 'peak'], HATTER, hat)

    # there is nobody; but there are teeth, long and thin as needles, dark at the root and pale at the end, and none of them quite like its neighbour
    f.over(lambda t: VOID[0 if t.face != 'top' else 1], ['void']); f.over(lambda t: VOID[1 if t.face in ('front', 'left', 'right') else 0], ['chin'])
    f.over(drawn_(('121212121', '3-3-3-2-3', '4-3-4-4-3')), ['teeth_u'])
    f.over(drawn_(('-4-3-4-4-', '232323232')), ['teeth_d'])
    # and the eyes: two lamps far in
    g.boxes = dict(f.boxes)
    # (the light falls into both from the same side; below they are dark)
    look = {(1, 2): 'w', (2, 2): 'y', (3, 2): 'y', (1, 3): 'y', (2, 3): 'k', (3, 3): 'o', (1, 4): 'd', (2, 4): 'd', (3, 4): 'd'}

    def eyes(t):
        c = look.get((t.fx if t.fx < 4 else t.fx - 4, t.fy)) if t.face == 'front' and t.fx != 4 else None
        if c:
            if c != 'k':
                g.px[t.u, t.v] = tuple(EYE[c][:3]) + (255,)
            return EYE[c]
    f.over(eyes, ['void'])


SCALE['sitter'] = 8
POSES['sitter'] = [{'arm_l': {'rot': (-24, 0, 0)}, 'arm_r': {'rot': (10, 0, 0)}, 'jaw': {'rot': (14, 0, 0)}, 'leg_l': {'rot': (-16, 0, 0)}, 'shin_l': {'rot': (14, 0, 0)}, 'leg_r': {'rot': (12, 0, 0)}},
                   {'robe': H, 'cape_l': H, 'cape_r': H, 'jumper': H, 'shirt': H, 'arm_l': H, 'arm_r': H, 'scarf': H, 'head': H}]
