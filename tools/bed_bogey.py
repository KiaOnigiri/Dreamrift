"""«Under the bed»: the Bogey, large and small. Few boxes and large pixels, five tones of hair and no shading but what is drawn: the large one is four times as
coarse as he is high, as the ghast is, and the small one has the pixels everybody has. Told as in bed_mobs.py, which writes his form and paints his skins."""
import math
from bed_form import *
from bed_form import _hash

SIDES = (('l', 1), ('r', -1))
K = lambda s, n: ({} if s > 0 else {'like': n, 'mirror': True})
Q = lambda s: '' if s > 0 else '_'
T = lambda *a: [rgb(c) for c in a]

FUR = T('07070d', '0d0d16', '141421', '1d1d2e', '292940', '3a3a58')
HIDE = T('15111f', '1f192d', '2b233d', '3a3052', '4d416a')
CLAW = T('6d6553', '9c927a', 'c9bf9f', 'ece4c8')
EYE = {'d': rgb('9a4e10'), 'o': rgb('e08c1c'), 'y': rgb('ffcc44'), 'w': rgb('fff6cc'), 'k': rgb('0b0709')}
TEETH = T('2b2623', '574e42', '8e836c', 'c6bb99', 'f2ead0')
VOID = T('020204', '07060c')
YELLOW = T('8a6410', 'c4931c', 'e8bd34', 'fadc66')
RED = T('6a1518', '9c2426', 'c83c34', 'e4695a')
WOOD_ = T('8a6238', 'b48a54', 'd8b27c')
LEAD_ = T('24242c', '46464f')
TEAL = T('1d4f4a', '2f7a70', '4aa294')
WHITE = T('a9a39b', 'd2ccc0', 'f0ebdf')
BLUE = T('23507c', '3a78b0')
GOLD = T('8a5a14', 'c8922a', 'f0c850')
GREY = T('3e434b', '555b64', '6f767f', '8d949b')
CHALK_ = T('cfd5df', 'ffffff')


def fur(name, fringe, **kw):
    return shaggy(name, FUR, fringe, **kw)


def hide(name, base=1):
    """Bare skin, on his face, his hands and his feet."""
    return spotted(name, HIDE, base)


def card(rows, inks, face='front', x0=0, y0=0):
    """Drawn pixel by pixel; a dot is left as it is, a dash is a hole."""
    def f(t):
        if t.face != face:
            return None
        x, y = t.fx - x0, t.fy - y0
        if 0 <= y < len(rows) and 0 <= x < len(rows[y]):
            c = rows[y][x]
            return None if c == '.' else 'clear' if c == '-' else inks[c]
    return f


def only(face, f):
    return lambda t: f(t) if t.face == face else 'clear'


EYE8 = ('--dddd--',
        '-dooood-',
        'doykkyod',
        'dywkkyyd',
        'dyykkyyd',
        'doykkyod',
        '-dokkod-',
        '--dddd--')


def eye(g, rows, glows='doyw'):
    def f(t):
        if t.face != 'front':
            return 'clear'
        c = rows[t.fy][t.fx]
        if c == '-':
            return 'clear'
        if c in glows:
            g.px[t.u, t.v] = tuple(EYE[c][:3]) + (255,)
        return EYE[c]
    return f


def teeth(points, up, pale=0):
    """Teeth like a saw's, a dark root and a pale point. points: the length of each column."""
    def f(t):
        if t.face in ('back', 'top', 'bottom'):
            return 'clear'
        x = t.fx if t.face == 'front' else 0 if t.face == 'right' else t.fw - 1
        long = points[x % len(points)] if t.face == 'front' else points[0 if t.face == 'right' else -1]
        y = t.fy if up else t.fh - 1 - t.fy
        if y >= long:
            return 'clear'
        return TEETH[max(0, min(4, y + pale + (0 if up else 1)))]
    return f


# ================================================================== large: 59 of his texels high
m = Model('bogey', 256, 128)
m.part('body', None, (0, 24, 0))
m.box('body', 'core', (-10, -15, -8), (20, 14, 16))
m.part('tier0', 'body')
m.box('tier0', 'fur0', (-13, -17, -11), (26, 17, 22))
m.part('tier1', 'body')
m.box('tier1', 'fur1', (-14, -32, -12), (28, 19, 24))
m.part('upper', 'body', (0, -29, 0))
m.part('tier2', 'upper')
m.box('tier2', 'fur2', (-12, -16, -10), (24, 19, 20))
m.part('tier3', 'upper')
m.box('tier3', 'fur3', (-9, -25, -8), (18, 13, 16))
m.part('tuft', 'upper')
m.box('tuft', 'fur4', (-5, -30, -5), (10, 8, 10))
for side, s in SIDES:
    m.part('foot_' + side, 'body', (8 * s, 0, -9))
    m.box('foot_' + side, 'paw' + Q(s), (-5, -3, -8), (10, 3, 13), **K(s, 'paw'))
    for j in range(3):
        m.box('foot_' + side, f'toe{j}' + Q(s), (-4 + j * 3, -2, -10), (2, 2, 3), **({'like': 'toe0'} if j or s < 0 else {}))
# the face
m.part('face', 'upper', (0, -6, -10))
m.box('face', 'mask', (-11, -9, -3), (22, 18, 5))
for side, s in SIDES:
    m.part('eye_' + side, 'face', (6 * s, -4, -3))
    m.box('eye_' + side, 'lamp' + Q(s), (-4, -4, -1), (8, 8, 1), **K(s, 'lamp'))
    m.part('lid_' + side, 'eye_' + side, (0, -4, 0))
    m.box('lid_' + side, 'lid' + Q(s), (-5, -3, -3), (10, 4, 3), **K(s, 'lid'))
    for n, y, h in (('a', -4, 3), ('b', -1, 3), ('c', 2, 2)):
        m.part(f'shut_{side}_{n}', 'eye_' + side)
        m.box(f'shut_{side}_{n}', f'shut_{n}' + Q(s), (-4, y, -2), (8, h, 1), **K(s, f'shut_{n}'))
m.box('face', 'maw', (-10, 8, -2), (20, 5, 3))
m.box('face', 'teeth_u', (-10, 1, -4), (20, 6, 1))
m.part('jaw', 'face', (0, 9, 0))
m.box('jaw', 'chin', (-11, 0, -5), (22, 4, 7))
m.box('jaw', 'teeth_d', (-10, -5, -5), (20, 5, 1))
m.part('beard', 'jaw', (0, 3, -5), (-6, 0, 0))
m.box('beard', 'beard', (-9, 0, 0), (18, 6, 0))
# arms that reach the ground
for side, s in SIDES:
    m.part('arm_' + side, 'upper', (14 * s, -11, -2), (-8, 0, -14 * s))
    m.box('arm_' + side, 'sleeve' + Q(s), (-4, -3, -4), (8, 22, 8), **K(s, 'sleeve'))
    m.part('fore_' + side, 'arm_' + side, (0, 17, 0), (-26, 0, 6 * s))
    m.box('fore_' + side, 'reach' + Q(s), (-3, -3, -3), (6, 21, 6), **K(s, 'reach'))
    m.part('hand_' + side, 'fore_' + side, (0, 17, 0), (-10, 0, 0))
m.box('hand_r', 'fist', (-4, -1, -4), (8, 5, 8))
m.box('hand_l', 'mitt', (-4, 0, -4), (8, 6, 8))
m.box('hand_l', 'cuff', (-5, -3, -5), (10, 3, 10))
for j, (x, z, a) in enumerate(((-3, -3, -18), (0, -3, -22), (3, -3, -18), (0, 3, 26))):
    m.part(f'finger{j}', 'hand_r', (x, 3, z), (a, 0, (-8, 0, 8, 0)[j]))
    m.box(f'finger{j}', f'finger{j}', (-1, 0, -1), (2, 5, 2), **({'like': 'finger0'} if j else {}))
    m.box(f'finger{j}', f'nail{j}', (-1, 5, -1), (2, 3, 1), **({'like': 'nail0'} if j else {}))
    m.part(f'mitten{j}', 'hand_l', (x, 5, z), (a, 0, (-8, 0, 8, 0)[j]))
    m.box(f'mitten{j}', f'mitten{j}', (-1, 0, -1), (2, 6, 2), **({'like': 'mitten0'} if j else {}))
# horns: two pencils somebody looked for a long time
for side, s, long in (('l', 1, 18), ('r', -1, 15)):
    m.part('horn_' + side, 'upper', (6 * s, -23, -2), (-14, 0, 28 * s))
    m.box('horn_' + side, 'pencil_' + side, (-2, -long, -2), (4, long, 4))
    m.box('horn_' + side, 'point_' + side, (-1, -long - 4, -1), (2, 4, 2))
# what has been lost, and is in there
for n, part, at_, rot_, a, size in (('button', 'tier1', (11, -17, -12), (0, 0, 12), (-3, -3, -1), (5, 5, 1)), ('comb', 'tier2', (-12, -7, -9), (-10, 50, -26), (-2, -6, -1), (4, 11, 1)),
                                    ('sock', 'tier1', (-10, -15, -12), (-6, 8, 8), (-2, 0, -2), (4, 8, 2)), ('heel', 'tier1', None, None, (-2, 6, -5), (4, 2, 3)),
                                    ('block', 'tier0', (13, -8, -11), (10, 28, 20), (-3, -3, -3), (6, 6, 6)), ('coin', 'tier3', (-4, -18, -8), (0, 0, 0), (-2, -2, -1), (4, 4, 1))):
    p_ = 'thing_' + ('sock' if n == 'heel' else n)
    if at_:
        m.part(p_, part, at_, rot_)
    m.box(p_, 'lost_' + n, a, size)
# what somebody may yet draw on it, with chalk
for n, x, y, z, w, h in (('moustache', -10, -1, -5.6, 20, 5), ('glasses', -12, -10, -6.6, 24, 11), ('freckles', -11, -1, -5.6, 22, 7)):
    m.part('chalk_' + n, 'face')
    m.box('chalk_' + n, 'chalk_' + n, (x, y, z), (w, h, 0))

@m.body
def _(f, g, v):
    f.over(lambda t: FUR[0], ['core'])
    for i, fringe in enumerate((4, 5, 5, 5, 4)):
        f.over(fur(f'fur{i}', fringe, low=(0.6, 0.8, 1.0, 1.2, 1.8)[i]), [f'fur{i}'])
    f.over(fur('sleeve', 5, low=1.0), ['sleeve'])
    f.over(fur('reach', 4, low=0.8), ['reach'])
    f.over(only('front', fur('beard', 5, low=1.2)), ['beard'])
    for n, base in (('mask', 1), ('lid', 1), ('chin', 1), ('paw', 1), ('fist', 1), ('finger0', 2), ('shut_a', 2), ('shut_b', 2), ('shut_c', 2)):
        f.over(hide(n, base), [n])
    f.over(lambda t: VOID[0], ['maw'])
    # round his eyes and in his mouth it is dark
    f.over(lambda t: VOID[1] if t.face == 'front' and t.fy >= 9 and 1 <= t.fx <= 20 else HIDE[0] if t.face == 'front' and t.fy < 9 and max(abs(abs(t.fx - 10.5) - 6.0) - 4.6, abs(t.fy - 4.5) - 4.6) < 0 else None, ['mask'])
    # (the last row of a lid is the edge of it)
    f.over(lambda t: HIDE[3] if t.face == 'front' and t.fy == 0 else HIDE[0] if t.face == 'front' and t.fy == t.fh - 1 else None, ['lid'])
    f.over(lambda t: HIDE[0] if t.face == 'front' and t.fy == t.fh - 1 else None, ['shut_a', 'shut_b', 'shut_c'])
    g.boxes = dict(f.boxes)
    f.over(eye(g, EYE8), ['lamp'])
    f.over(teeth((2, 4, 6, 4, 2), True), ['teeth_u'])
    f.over(teeth((5, 3, 1, 3, 5), False), ['teeth_d'])
    f.over(lambda t: CLAW[{'front': 3, 'back': 0, 'bottom': 1, 'top': 1 + t.fy // 2 + t.fy % 2, 'left': 3 - t.fx, 'right': 1 + t.fx}[t.face]], ['toe0'])
    f.over(lambda t: CLAW[min(3, 1 + t.fy)] if t.face not in ('top', 'bottom') else CLAW[1 if t.face == 'top' else 3], ['nail0'])
    # the glove: grey cloth, mended with red
    grey = lambda n, b: (lambda t: GREY[max(0, min(3, b + (1 if _hash(t.fx // 2, t.fy // 2, n) > 0.78 else -1 if _hash(t.fx // 2, t.fy // 2, n) < 0.24 else 0)))])
    f.over(grey(31, 2), ['mitt']); f.over(grey(33, 1), ['mitten0'])
    f.over(lambda t: GREY[3 if t.fx % 2 else 2] if t.face not in ('top', 'bottom') else GREY[1], ['cuff'])
    f.over(lambda t: RED[1] if t.fy >= 4 and t.face not in ('top',) else None, ['mitten0'])
    f.over(card(('........', '.xXx....', '.XxX....', '.xXx....', '........'), {'x': RED[2], 'X': RED[1]}), ['mitt'])
    f.over(card(('........', '....w...', '..w.w.w.', '...www..', '..w.w.w.', '....w...'), {'w': WHITE[2]}, 'left'), ['mitt'])

    def pencil(r):
        def p(t):
            if t.face in ('top', 'bottom'):
                return WOOD_[1]
            if t.fy < 2:
                # cut to a point: the paint ends in a wave
                return WOOD_[2 if t.fx in (1, 2) else 1] if t.fy == 0 or t.fx in (1, 2) else r[1]
            return r[(1, 3, 2, 0)[t.fx]]
        return p
    f.over(pencil(YELLOW), ['pencil_l']); f.over(pencil(RED), ['pencil_r'])
    for n in 'lr':
        f.over(lambda t: LEAD_[0 if t.face == 'top' else t.fx % 2] if t.face == 'top' or t.fy < 2 and t.face != 'bottom' else WOOD_[2 if t.fx == 0 else 1], ['point_' + n])
    f.over(card(('-xXx-', 'xkxkx', 'XxxxX', 'xkxkx', '-XXX-'), {'x': RED[2], 'X': RED[1], 'k': VOID[1]}), ['lost_button'])
    f.over(lambda t: 'clear' if t.face != 'front' else None, ['lost_button'])
    f.over(lambda t: 'clear' if t.face not in ('front', 'back') or (t.fx if t.face == 'front' else t.fw - 1 - t.fx) > 1 and t.fy % 2 else TEAL[2 if t.fy == 0 else 0 if (t.fx if t.face == 'front' else t.fw - 1 - t.fx) == 0 else 1], ['lost_comb'])
    f.over(lambda t: (RED[2] if t.fy % 4 < 2 else WHITE[2 if t.fx % 3 else 1]) if t.face != 'top' else VOID[1], ['lost_sock'])
    f.over(lambda t: RED[2 if t.face != 'bottom' else 1], ['lost_heel'])
    rim = {'front': RED, 'back': RED, 'left': BLUE + BLUE, 'right': BLUE + BLUE, 'top': YELLOW, 'bottom': YELLOW}
    f.over(lambda t: rim[t.face][1] if min(t.fx, t.fy, 5 - t.fx, 5 - t.fy) in (0, 2) else WOOD_[2], ['lost_block'])
    f.over(card(('-gG-', 'GxgG', 'ggxG', '-GG-'), {'g': GOLD[2], 'G': GOLD[1], 'x': GOLD[0]}), ['lost_coin'])
    f.over(lambda t: 'clear' if t.face != 'front' else None, ['lost_coin'])

    # drawn with chalk, in a hurry, by somebody who hung on by one hand
    def chalk(rows):
        def c(t):
            if t.face != 'front' or t.fy >= len(rows) or t.fx >= len(rows[t.fy]) or rows[t.fy][t.fx] != 'x':
                return 'clear'
            return CHALK_[1 if _hash(t.fx, t.fy, 73) > 0.3 else 0]
        return c
    f.over(chalk(('x------------------x',
                  'x--xxxxx----xxxxx--x',
                  '-xxxxxxxxxxxxxxxxxx-',
                  '--xxxxxxx--xxxxxxx--',
                  '----xxx------xxx----')), ['chalk_moustache'])
    f.over(chalk(('---xxxxxx------xxxxxx---',
                  '--x------x----x------x--',
                  '-x--------x--x--------x-',
                  'xx--------xxxx--------xx',
                  '-x--------x--x--------x-',
                  '-x--------x--x--------x-',
                  '-x--------x--x--------x-',
                  '-x--------x--x--------x-',
                  '-x--------x--x--------x-',
                  '--x------x----x------x--',
                  '---xxxxxx------xxxxxx---')), ['chalk_glasses'])
    # a flower on each cheek, and freckles between them
    f.over(chalk(('--x----------------x--',
                  'x-x-x---x----x---x-x-x',
                  '-xxx--------------xxx-',
                  'xx-xx-x---xx---x-xx-xx',
                  '-xxx--------------xxx-',
                  'x-x-x---x----x---x-x-x',
                  '--x----------------x--')), ['chalk_freckles'])


def _teeth(s):
    """His teeth and nothing else: with his eyes it is all one sees of him while he is higher than the bed."""
    out = Skin(s.w, s.h)

    def f(t):
        if t.face == 'front' and s.px[t.u, t.v][3]:
            out.px[t.u, t.v] = s.px[t.u, t.v]
    s.over(f, ['teeth_u', 'teeth_d'])
    return out


m.more = {'teeth': _teeth}
SCALE['bogey'] = 9
SHUTS = {f'shut_{side}_{n}': H for side in 'lr' for n in 'abc'}
SHOWN = {'chalk_moustache': H, 'chalk_glasses': H, 'chalk_freckles': H, **SHUTS}
ANGRY = {'lid_l': {'rot': (0, 0, -8)}, 'lid_r': {'rot': (0, 0, 8)}}
POSES['bogey'] = [{**SHOWN, **ANGRY, 'jaw': {'rot': (8, 0, 0)}}, {'chalk_freckles': H, 'jaw': {'rot': (24, 0, 0)}, 'lid_l': {'move': (0, 1, 0)}, 'lid_r': {'move': (0, 1, 0)}, 'shut_l_b': H, 'shut_l_c': H, 'shut_r_b': H, 'shut_r_c': H}]


# ================================================================== and what is left of him when nobody is afraid any more
m = Model('bogle', 128, 64)
m.part('body', None, (0, 15, 0))
m.part('tier0', 'body')
m.box('tier0', 'fur0', (-7, -3, -6), (14, 11, 12))
m.part('tier1', 'body')
m.box('tier1', 'fur1', (-6, -10, -5), (12, 10, 10))
m.part('tuft', 'body')
m.box('tuft', 'fur2', (-3, -13, -3), (6, 5, 6))
m.part('face', 'body', (0, -2, -6))
m.box('face', 'mask', (-5, -5, -1), (10, 10, 2))
for side, s in SIDES:
    m.part('eye_' + side, 'face', (3 * s, -2, -1))
    m.box('eye_' + side, 'lamp' + Q(s), (-2, -2, -1), (4, 4, 1), **K(s, 'lamp'))
    m.part('lid_' + side, 'eye_' + side, (0, -2, 0))
    m.box('lid_' + side, 'lid' + Q(s), (-2, -1, -2), (4, 1, 2), **K(s, 'lid'))
    for n, y, h in (('a', -2, 2), ('b', 0, 1), ('c', 1, 1)):
        m.part(f'shut_{side}_{n}', 'eye_' + side)
        m.box(f'shut_{side}_{n}', f'shut_{n}' + Q(s), (-2, y, -2), (4, h, 1), **K(s, f'shut_{n}'))
    m.part('horn_' + side, 'body', (4 * s, -9, -1), (-12, 0, 28 * s))
    m.box('horn_' + side, 'pencil_' + side, (-1, -6 if s > 0 else -5, -1), (2, 6 if s > 0 else 5, 2))
    m.box('horn_' + side, 'point_' + side, (-0.5, (-6 if s > 0 else -5) - 2, -0.5), (1, 2, 1))
    m.part('arm_' + side, 'body', (7 * s, -3, -1), (-12, 0, -22 * s))
    m.box('arm_' + side, 'sleeve' + Q(s), (-2, -1, -2), (3, 10, 3), **K(s, 'sleeve'))
    m.part('foot_' + side, 'body', (4 * s, 7, -2))
    m.box('foot_' + side, 'paw' + Q(s), (-2, 0, -6), (4, 2, 7), **K(s, 'paw'))
m.box('face', 'teeth_u', (-4, 2, -2), (8, 2, 1))
m.part('jaw', 'face', (0, 4, 0))
m.box('jaw', 'chin', (-5, 0, -2), (10, 2, 3))
m.box('jaw', 'teeth_d', (-4, -2, -2.4), (8, 2, 0))
m.part('chalk', 'face')
m.box('chalk', 'chalk_moustache', (-5, 0, -2.6), (10, 3, 0))

EYE4 = ('dyyd',
        'ywky',
        'ykky',
        'dyyd')


@m.body
def _(f, g, v):
    for i, fringe in enumerate((4, 4, 3)):
        f.over(fur(f'little{i}', fringe, low=(0.8, 1.0, 1.6)[i], short=2), [f'fur{i}'])
    f.over(fur('sleeve', 3, low=1.0, short=2), ['sleeve'])
    for n, base in (('mask', 1), ('lid', 2), ('chin', 1), ('paw', 1), ('shut_a', 2), ('shut_b', 2), ('shut_c', 2)):
        f.over(hide('little' + n, base), [n])
    f.over(lambda t: VOID[1] if t.face == 'front' and t.fy >= 7 and 1 <= t.fx <= 8 else None, ['mask'])
    f.over(lambda t: HIDE[0] if t.face == 'front' and t.fy == t.fh - 1 else None, ['shut_c'])
    g.boxes = dict(f.boxes)
    f.over(eye(g, EYE4, 'yw'), ['lamp'])
    f.over(teeth((1, 2, 1, 2, 2, 1, 2, 1), True, 2), ['teeth_u'])
    f.over(teeth((2, 1, 2, 1, 1, 2, 1, 2), False, 2), ['teeth_d'])
    f.over(lambda t: CLAW[3] if t.face == 'front' and t.fy == 1 and t.fx in (0, 2) else None, ['paw'])
    for n, r in (('pencil_l', YELLOW), ('pencil_r', RED)):
        f.over(lambda t: WOOD_[1] if t.face in ('top', 'bottom') or t.fy == 0 else r[(3, 1)[t.fx]], [n])
    for n in 'lr':
        f.over(lambda t: LEAD_[0] if t.face == 'top' or t.fy == 0 and t.face != 'bottom' else WOOD_[2], ['point_' + n])

    def chalk(t):
        rows = ('x--------x', 'xxxx--xxxx', '-xxxxxxxx-')
        return CHALK_[1] if t.face == 'front' and rows[t.fy][t.fx] == 'x' else 'clear'
    f.over(chalk, ['chalk_moustache'])


SCALE['bogle'] = 14
POSES['bogle'] = [{**SHUTS, 'lid_l': {'rot': (0, 0, -10)}, 'lid_r': {'rot': (0, 0, 10)}, 'jaw': {'move': (0, 1, 0)}},
                  {**SHUTS, 'horn_l': H, 'horn_r': H, 'arm_l': H, 'arm_r': H, 'foot_l': H, 'foot_r': H, 'chalk': H, 'lid_l': {'move': (0, -1, 0)}, 'lid_r': {'move': (0, -1, 0)}}]


# ================================================================== and as he goes at somebody's heels: half of that again, and so with half as many pixels, for a pixel is as large on everybody
m = Model('bogling', 64, 32)
m.part('body', None, (0, 20, 0))
m.part('tier0', 'body')
m.box('tier0', 'fur0', (-4, -2, -3), (8, 5, 6))
m.part('tier1', 'body')
m.box('tier1', 'fur1', (-3, -6, -3), (6, 5, 6))
m.part('tuft', 'body')
m.box('tuft', 'fur2', (-2, -8, -2), (4, 3, 4))
m.part('face', 'body', (0, -2, -3))
m.box('face', 'mask', (-3, -3, -1), (6, 5, 1))
for side, s in SIDES:
    m.part('eye_' + side, 'face', (2 * s, -1, -1))
    for n, y in (('a', -1), ('b', 0)):
        m.part(f'shut_{side}_{n}', 'eye_' + side)
        m.box(f'shut_{side}_{n}', f'shut_{n}' + Q(s), (-1, y, -0.2), (2, 1, 0), **K(s, f'shut_{n}'))
    m.part('horn_' + side, 'body', (2.5 * s, -6, 0), (-12, 0, 26 * s))
    m.box('horn_' + side, 'pencil_' + side, (-0.5, -4 if s > 0 else -3, -0.5), (1, 4 if s > 0 else 3, 1))
    m.part('arm_' + side, 'body', (4 * s, -2, 0), (-12, 0, -20 * s))
    m.box('arm_' + side, 'sleeve' + Q(s), (-1, 0, -1), (2, 5, 2), **K(s, 'sleeve'))
    m.part('foot_' + side, 'body', (2 * s, 3, -1))
    m.box('foot_' + side, 'paw' + Q(s), (-1, 0, -3), (2, 1, 3), **K(s, 'paw'))
m.part('jaw', 'face', (0, 2, 0))
m.box('jaw', 'chin', (-3, 0, -1), (6, 1, 1))
m.part('chalk', 'face')
m.box('chalk', 'chalk_moustache', (-3, 0, -1.2), (6, 1, 0))


@m.body
def _(f, g, v):
    for i, fringe in enumerate((2, 2, 2)):
        f.over(fur(f'less{i}', fringe, low=(0.8, 1.2, 1.8)[i], short=2), [f'fur{i}'])
    f.over(fur('sleeve', 1, low=1.0, short=2), ['sleeve'])
    f.over(lambda t: HIDE[2] if t.face == 'front' and t.fy == t.fh - 1 else None, ['sleeve'])
    for n, base in (('mask', 1), ('chin', 2), ('paw', 1), ('shut_a', 2), ('shut_b', 1)):
        f.over(hide('less' + n, base), [n])
    g.boxes = dict(f.boxes)

    def looks(t):
        """A brow, an eye to a side, two by two, with a pupil by his nose; and lowest his mouth, with a tooth here and there."""
        if t.face != 'front':
            return None
        x, y = min(t.fx, 5 - t.fx), t.fy
        if x < 2 and y in (1, 2):
            c = 'k' if (x, y) == (1, 2) else 'o' if (x, y) == (0, 2) else 'y'
            if c != 'k':
                g.px[t.u, t.v] = tuple(EYE[c][:3]) + (255,)
            return EYE[c]
        return HIDE[3] if y == 0 and x < 2 else (TEETH[4] if t.fx in (1, 4) else VOID[1]) if y == 4 else None
    f.over(looks, ['mask'])
    f.over(lambda t: CLAW[3] if t.face == 'front' else None, ['paw'])
    for n, r in (('pencil_l', YELLOW), ('pencil_r', RED)):
        f.over(lambda t: LEAD_[0] if t.face == 'top' or t.fy == 0 and t.face != 'bottom' else WOOD_[2] if t.fy == 1 else r[2], [n])
    f.over(lambda t: CHALK_[1] if t.face == 'front' and t.fx not in (2, 3) else 'clear', ['chalk_moustache'])


SHUTS_ = {f'shut_{side}_{n}': H for side in 'lr' for n in 'ab'}
SCALE['bogling'] = 16
POSES['bogling'] = [{**SHUTS_}, {'shut_l_b': H, 'shut_r_b': H, 'jaw': {'move': (0, 1, 0)}, 'chalk': H}]
