"""«Under the bed»: the Bogey, large and small. The pixels are large (those of the large one four times as large as anybody else's, as a ghast's are) and there is a lot to
be seen in them: his hair hangs in locks, tier over tier, dark at the root and pale at the tip, and it stands away from him all round. Told as in bed_mobs.py, which writes
his form and paints his skins."""
import math
from bed_form import *
from bed_form import _hash
from form import Stuff

SIDES = (('l', 1), ('r', -1))
K = lambda s, n: ({} if s > 0 else {'like': n, 'mirror': True})
Q = lambda s: '' if s > 0 else '_'
T = lambda *a: [rgb(c) for c in a]

FURS = T('04040a', '08080f', '0e0e19', '151524', '1e1e31', '282841', '353554', '47486c', '60628c')
SKIN_ = T('0a0711', '120d1b', '1b1428', '271c37', '352849', '45365d', '594974', '71618d')
S_ = dict(zip('01234567', SKIN_))
CLAW = T('5b523f', '887d62', 'b5aa8a', 'd9cfb0', 'f5efd8')
EYE = {'a': rgb('5e260a'), 'd': rgb('9a4e10'), 'o': rgb('d47818'), 'O': rgb('f09c28'), 'y': rgb('ffc43c'), 'Y': rgb('ffe47c'), 'w': rgb('fffbe2'), 'k': rgb('0b0709')}
TEETH = T('2b2623', '574e42', '8e836c', 'c6bb99', 'f2ead0')
TEETH_ = dict(zip('01234', TEETH))
VOID = T('020204', '07060c')
YELLOW = T('7a520c', 'b27e16', 'dcac28', 'f4cf48', 'fdec8c')
RED = T('561016', '8a1e22', 'b8322e', 'd9543f', 'f28a68')
WOOD_ = T('7a5230', 'a87a48', 'cfa56c', 'ecd09c')
LEAD_ = T('1a1a22', '34343f', '5a5a68', '8e8e9c')
TEAL = T('123a38', '1d5a54', '2f8276', '52b0a0')
WHITE = T('a9a39b', 'd2ccc0', 'f0ebdf')
GOLD = T('8a5a14', 'c8922a', 'f0c850')
GREY = T('2b2f38', '3f444e', '555b66', '6d7480', '888f9b', 'a5acb6', 'c9ced5')
CHALK_ = T('aeb6c6', 'd5dbe5', 'ffffff')
CORAL = T('93372e', 'c85a48', 'ec8a70')
SKY = T('1f4f7e', '2f78ae', '58a6d2')
TONGUE = T('2c0a14', '4a1220', '6e1f2e', '93343f')


def coat(f, what):
    """Lays hair in locks on boxes. what: box -> how long and how wide its locks are, and what else is to be said of them."""
    f.hair = {n: Locks(n, f.boxes[n][2:5], long=w[0], wide=w[1], tones=len(FURS), **(w[2] if len(w) > 2 else {})) for n, w in what.items()}
    for n, c in f.hair.items():
        f.lay(n + '$', Stuff(FURS, round=0.0, contrast=0.30, grain=c, rise=0.12, shade=0.30, lift=-0.14, solid=min(f.boxes[n][2:5]) > 0))


def furs(f):
    for n, c in f.hair.items():
        f.over(c.cut, [n])


def stands(name, jag, top=6):
    """Hair that stands up: its roots are below, its tips above, and between them there is nothing."""
    held = {}

    def f(t):
        if t.face not in ('front', 'back'):
            return 'clear'
        c = held.setdefault(name, Locks(name, (t.fw, t.fh, 0), t.fh + 1, (2, 3), len(FURS), jag=jag, uneven=1.6))
        x = t.fx if t.face == 'front' else t.fw - 1 - t.fx
        if c.ends(0, x) <= t.fh - 1 - t.fy:
            return 'clear'
        return FURS[max(0, min(8, top - t.fy + (1 if x % 3 == 0 else -1 if x % 3 == 2 else 0) - (2 if t.face == 'back' else 0)))]
    return f


EYE8 = ('--addd--',
        '-aaddda-',
        'adokkoda',
        'dowkkyOd',
        'dOwkkYyd',
        'dOykkYyd',
        '-dyYYyd-',
        '--dOOd--')


def eye(g, rows, glows='doOyYw'):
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


def drawn(rows, inks, faces=('front',), others=None):
    """Drawn pixel by pixel on a face or more: a dot is left as it is, a dash is a hole. others: what the faces not named are."""
    def f(t):
        if t.face not in faces:
            return others
        if t.fy >= len(rows) or t.fx >= len(rows[t.fy]):
            return None
        c = rows[t.fy][t.fx]
        return None if c == '.' else 'clear' if c == '-' else inks[c]
    return f


UPPER = ('11211221112211211221',
         '22322332223322322332',
         '3432343-3443-432343-',
         '-43--43--43--43--43-',
         '-4---43--4---4---4--',
         '-----4---4----------')
LOWER = ('----------------4---',
         '4--4---4---4---43--4',
         '3-443-443-443-443-43',
         '32433243324332433243',
         '21322132213221322132')


def skirts(m, part, name, y, half, long, tilt, corner=8, sides='fbrl', corners=('fl', 'fr', 'bl', 'br')):
    """Hair that stands away from a body all round: a sheet to each side and one over each corner. half: of the body, to x and to z."""
    hx, hz = half
    for k, (side, a) in enumerate((('f', 0), ('r', 90), ('b', 180), ('l', 270))):
        if side not in sides:
            continue
        w = 2 * (hx if side in 'fb' else hz)
        x, z = {'f': (0, -hz), 'b': (0, hz), 'l': (hx, 0), 'r': (-hx, 0)}[side]
        n = f'{name}_{side}'
        own = f'{name}_{("f" if "f" in sides else "b") if side in "fb" else "l"}'
        m.part(n, part, (x, y, z), (-tilt, {'f': 0, 'l': -90, 'b': 180, 'r': 90}[side], 0))
        m.box(n, n if own not in m.at else n, (-w / 2, 0, 0), (int(w), long, 0), **({'like': own} if own in m.at else {}))
    for n, x, z, a in (('fl', 1, -1, -45), ('fr', -1, -1, 45), ('bl', 1, 1, -135), ('br', -1, 1, 135)):
        if n not in corners:
            continue
        q, own = f'{name}_{n}', f'{name}_{corners[0]}'
        m.part(q, part, (x * (hx - 1), y, z * (hz - 1)), (-tilt - 3, a, 0))
        m.box(q, q, (-corner / 2, 0, 0), (corner, long, 0), **({'like': own} if own in m.at else {}))


# ================================================================== large: 59 of his texels high
m = Model('bogey', 256, 128)
m.part('body', None, (0, 24, 0))
m.box('body', 'core', (-10, -15, -8), (20, 14, 16))
m.part('tier0', 'body')
m.box('tier0', 'fur0', (-12, -17, -10), (24, 17, 20))
m.part('tier1', 'body')
m.box('tier1', 'fur1', (-13, -32, -11), (26, 18, 22))
m.part('upper', 'body', (0, -29, 0))
m.part('tier2', 'upper')
m.box('tier2', 'fur2', (-11, -16, -9), (22, 19, 18))
m.part('tier3', 'upper')
m.box('tier3', 'fur3', (-8, -25, -7), (16, 13, 14))
m.part('tuft', 'upper')
m.box('tuft', 'fur4', (-5, -30, -5), (10, 8, 10))
skirts(m, 'tier0', 'hem', -12, (12, 10), 11, 8, 9)
skirts(m, 'tier1', 'coat', -21, (13, 11), 12, 10, 9)
skirts(m, 'tier1', 'cape', -32, (13, 11), 13, 13, 9)
skirts(m, 'tier2', 'mane', -14, (11, 9), 13, 18, 8, 'brl')
skirts(m, 'tier3', 'crown', -24, (8, 7), 12, 22, 7)
skirts(m, 'tuft', 'comb', -30, (5, 5), 9, 26, 5)
# and on top it stands up
for i, (x, z, a, tilt) in enumerate(((0, -3, 0, 14), (0, 3, 180, 14), (3, 0, -90, 20), (-3, 0, 90, 20))):
    m.part(f'crest{i}', 'tuft', (x, -29, z), (tilt, a, 0))
    m.box(f'crest{i}', f'crest{i}', (-4, -5, 0), (8, 5, 0), **({'like': 'crest0'} if i else {}))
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
    m.part('brow_' + side, 'lid_' + side, (0, -2, -3), (24, 0, 0))
    m.box('brow_' + side, 'brow' + Q(s), (-5, -3, 0), (10, 4, 0), **K(s, 'brow'))
    for n, y, h in (('a', -4, 3), ('b', -1, 3), ('c', 2, 2)):
        m.part(f'shut_{side}_{n}', 'eye_' + side)
        m.box(f'shut_{side}_{n}', f'shut_{n}' + Q(s), (-4, y, -2), (8, h, 1), **K(s, f'shut_{n}'))
    # the hair at his cheeks
    m.part('cheek_' + side, 'face', (11 * s, -7, -2), (-10, -68 * s, 0))
    m.box('cheek_' + side, 'cheek' + Q(s), (-3, 0, 0), (6, 17, 0), **K(s, 'cheek'))
m.box('face', 'maw', (-10, 8, -2), (20, 5, 3))
m.box('face', 'teeth_u', (-10, 1, -4), (20, 6, 1))
m.part('jaw', 'face', (0, 9, 0))
m.box('jaw', 'chin', (-11, 0, -5), (22, 4, 7))
m.box('jaw', 'teeth_d', (-10, -5, -5), (20, 5, 1))
m.part('beard', 'jaw', (0, 2, -5), (-9, 0, 0))
m.box('beard', 'beard', (-10, 0, 0), (20, 9, 0))
# arms that reach the ground
for side, s in SIDES:
    m.part('arm_' + side, 'upper', (14 * s, -11, -2), (-8, 0, -14 * s))
    m.box('arm_' + side, 'sleeve' + Q(s), (-4, -3, -4), (8, 22, 8), **K(s, 'sleeve'))
    m.part('fore_' + side, 'arm_' + side, (0, 17, 0), (-26, 0, 6 * s))
    m.box('fore_' + side, 'reach' + Q(s), (-3, -3, -3), (6, 21, 6), **K(s, 'reach'))
    for n, part, y, h, long, tilt in (('cloak', 'arm_', 1, 4, 11, 11), ('ruff', 'arm_', 11, 4, 9, 9), ('fluff', 'fore_', 6, 3, 9, 9)):
        for j, (x, z, a) in enumerate(((0, -h, 0), (h, 0, -90), (0, h, 180), (-h, 0, 90))):
            q = f'{n}{j}_{side}'
            m.part(q, part + side, (x, y, z), (-tilt, a, 0))
            m.box(q, q, (-h, 0, 0), (2 * h, long, 0), **({'like': f'{n}0_l'} if f'{n}0_l' in m.at else {}))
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
for side, s, long in (('l', 1, 21), ('r', -1, 18)):
    m.part('horn_' + side, 'upper', (6 * s, -23, -2), (-14, 0, 28 * s))
    m.box('horn_' + side, 'pencil_' + side, (-2, -long, -2), (4, long, 4))
    m.box('horn_' + side, 'point_' + side, (-1, -long - 4, -1), (2, 4, 2))
# what has been lost, and is in there
for n, part, at_, rot_, a, size in (('button', 'tier1', (10, -18, -14), (-8, 0, 12), (-3.5, -3.5, -1), (7, 7, 1)), ('comb', 'tier2', (-14, -7, -11), (-10, 32, -20), (-2, -6, -1), (4, 11, 1)),
                                    ('sock', 'tier0', (-9, -12, -12), (-6, 8, 8), (-2, 0, -2), (4, 8, 2)), ('heel', 'tier0', None, None, (-2, 6, -5), (4, 2, 3)),
                                    ('block', 'tier0', (13, -9, -13), (10, 28, 20), (-3.5, -3.5, -3.5), (7, 7, 7)), ('coin', 'tier3', (-3, -20, -9.2), (-20, 0, -8), (-3, -3, -1), (6, 6, 1))):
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
    hang = dict(jag=2.0, uneven=2.6, dark=1.8, pale=2.0, tip=1.1)
    coat(f, {'fur0': (8, (3, 5)), 'fur1': (8, (4, 6)), 'fur2': (8, (4, 6)), 'fur3': (7, (3, 5)), 'fur4': (6, (3, 4)), 'sleeve': (8, (3, 4)), 'reach': (7, (3, 4)),
             **{n: (9, (3, 5), hang) for n in ('hem_f', 'hem_l', 'hem_fl', 'coat_f', 'coat_l', 'coat_fl', 'cape_f', 'cape_l', 'cape_fl', 'mane_b', 'mane_l', 'mane_fl')},
             **{n: (8, (3, 4), hang) for n in ('crown_f', 'crown_l', 'crown_fl', 'cloak0_l', 'ruff0_l', 'fluff0_l', 'cheek', 'beard')}, **{n: (7, (2, 4), hang) for n in ('comb_f', 'comb_l', 'comb_fl')}})
    f.lay(['mask', 'lid', 'chin', 'paw', 'fist', 'finger', 'shut_'], Stuff(SKIN_, round=0.45, grain=(3.0, 0.07), rise=0.10, shade=0.50, lift=-0.02, seed=5))
    f.lay(['mitt', 'cuff'], Stuff(GREY, round=0.45, grain=(2.0, 0.10), rise=0.0, shade=0.45, lift=0.02, seed=9))
    f.lay(['core', 'maw'], Stuff(SKIN_[:2], grain=None))
    f.paint(tidy=False)
    furs(f)
    f.over(stands('crest', 1.7), ['crest0']); f.over(stands('brow', 1.4), ['brow'])
    f.over(lambda t: VOID[0], ['core', 'maw'])
    # his mouth is dark, and so it is round his eyes
    f.over(lambda t: VOID[1] if t.face == 'front' and t.fy >= 9 and 1 <= t.fx <= 20 else None, ['mask'])
    g.boxes = dict(f.boxes)
    f.over(eye(g, EYE8), ['lamp'])
    f.over(drawn(UPPER, TEETH_, others='clear'), ['teeth_u'])
    f.over(drawn(LOWER, TEETH_, others='clear'), ['teeth_d'])
    # (one of them is of gold)
    f.over(lambda t: (GOLD + [rgb('fff0a4')])[max(0, min(3, t.fy + 13 - t.fx))] if t.face == 'front' and 12 < t.fx < 16 and t.fy and f.px[t.u, t.v][3] else None, ['teeth_u'])
    # wrinkles: on his brows, between his eyes, along his lips
    f.over(drawn(('5665656554', '4354434433', '3423322321', '1111110110'), S_), ['lid'])
    f.over(drawn(('6566556655', '5555655544', '4454544443'), S_, ('top',)), ['lid'])
    f.over(drawn(('.........5445..........', '.........3223.........', '.........5444.........', '.........2322.........', '.........4543.........', '.........3223.........', '.........4444.........',
                  '3........2002........2', '4555654565445565545543'), S_), ['mask'])
    f.over(drawn(('5665656655656566565554', '4434454344344437443343', '3323332323332331323322', '1121111211111211112110'), S_), ['chin'])
    f.over(lambda t: SKIN_[5 if t.fy == 6 else 4] if t.face == 'top' and (t.fy > 4 or t.fx in (0, 21)) else (TONGUE[min(3, 1 + t.fy // 2 - (1 if t.fx in (6, 11) else 0))] if 6 <= t.fx <= 15 else VOID[1]) if t.face == 'top' else None, ['chin'])
    for n, rows in (('a', ('55565545', '43443433', '21212111')), ('b', ('45544544', '33433333', '12122111')), ('c', ('44544443', '11111110'))):
        f.over(drawn(rows, S_), ['shut_' + n])
    # his hand, bare from the wrist, and his feet, with hair on the instep
    f.over(lambda t: FURS[2 + (t.fx * 2 + t.fy) % 3] if t.face not in ('top', 'bottom') and t.fy < 1 + int(2.4 * _hash(t.fx // 2, 3, 61)) else SKIN_[6 if t.fx % 3 == 0 else 4] if t.face == 'front' and t.fy == 3 else None, ['fist'])
    f.over(lambda t: SKIN_[(6, 5, 2, 6, 4)[t.fy] - (1 if (t.fx if t.face != 'back' else 1) else 0) - (1 if t.face == 'back' else 0)] if t.face not in ('top', 'bottom') else None, ['finger0'])
    f.over(lambda t: CLAW[max(0, (2, 3, 4)[t.fy] - (1 if t.fx else 0) - (1 if t.face != 'front' else 0))] if t.face not in ('top', 'bottom') else CLAW[2], ['nail0'])
    f.over(lambda t: CLAW[{'front': 4 - t.fx - t.fy, 'top': 1 + min(2, t.fy) + (1 if t.fx == 0 else 0), 'left': max(0, 3 - t.fx - t.fy), 'right': 1 + t.fx, 'bottom': 1, 'back': 0}[t.face]], ['toe0'])
    f.over(lambda t: FURS[max(1, min(7, 1 + t.fy // 2 + (1 if t.fx % 3 == 0 else -1 if t.fx % 3 == 2 else 0)))] if t.face == 'top' and t.fy < 5 + int(4 * _hash(t.fx // 2, 5, 67)) - (t.fx % 2)
           else FURS[1 + (t.fx + t.fy) % 3] if t.face in ('left', 'right') and (t.fx if t.face == 'right' else t.fw - 1 - t.fx) < 6 - t.fy * 2 else SKIN_[1] if t.face in ('top', 'front') and t.fx in (3, 6) and (t.face == 'front' or t.fy > 9) else None, ['paw'])
    # the glove: grey cloth, darned with red
    f.over(lambda t: GREY[(5, 2, 4, 1)[t.fx % 4]] if t.face not in ('top', 'bottom') and t.fy < 2 else GREY[2 if t.fx % 2 else 1] if t.face not in ('top', 'bottom') else GREY[4 if (t.fx + t.fy) % 2 else 3] if t.face == 'top' else GREY[0], ['cuff'])
    f.over(lambda t: GREY[1] if t.face not in ('top', 'bottom') and (t.fx * 3 + t.fy * 5) % 11 == 0 else None, ['mitt'])
    f.over(lambda t: (RED[3 - t.fx] if t.fy == 4 else RED[2 - t.fx]) if t.fy >= 4 and t.face not in ('top', 'bottom') else RED[2] if t.face == 'bottom' else GREY[(4, 3, 2, 4)[t.fy] - t.fx] if t.face != 'top' else None, ['mitten0'])
    f.over(drawn(('........', '.wrwr...', '.RrRrw..', '.rRrR...', '.wRwRw..'), {'r': RED[3], 'R': RED[2], 'w': GREY[6]}), ['mitt'])
    f.over(drawn(('...w....', '.w.w.w..', '..www...', 'wwwwwww.', '..www...', '.w.w.w..'), {'w': WHITE[2]}, ('left', 'back')), ['mitt'])

    def pencil(r, name, bitten):
        """Six sides, the light on one of them; cut to a point above, where the paint ends in a wave; a name in gold, and tooth marks where somebody has thought."""
        def p(t):
            if t.face in ('top', 'bottom'):
                return WOOD_[2 if (t.fx + t.fy) % 2 else 1]
            x, y, n = t.fx, t.fy, AROUND[t.face]
            if y == 0 or y == 1 and x in (1, 2) or y == 2 and x == 1 + n // 100 % 2:
                return WOOD_[(1, 3, 2, 0)[x]]
            if t.face == 'front' and name <= y < name + 7 and x in (1, 2) and not (y - name) % 2:
                return GOLD[2 if x == 1 else 1]
            if y > t.fh - 7 and _hash(x + n, y, bitten) > 0.80:
                return WOOD_[1 if x < 2 else 0]
            if y > t.fh - 7 and _hash(x + n, y - 1, bitten) > 0.80:
                return r[0]
            return r[max(0, (2, 4, 3, 1)[x] - (1 if (y * 7 + x * 3 + n) % 17 == 0 else 0))]
        return p
    f.over(pencil(YELLOW, 5, 211), ['pencil_l']); f.over(pencil(RED, 4, 223), ['pencil_r'])
    for n in 'lr':
        f.over(lambda t: (LEAD_[2] if t.face == 'top' else WOOD_[0]) if t.face in ('top', 'bottom') else (LEAD_ if t.fy < 2 else WOOD_)[max(0, (3 if t.fy < 2 else 3) - (t.fy % 2) - (2 if t.fx else 0))], ['point_' + n])
    # what has been lost
    f.over(drawn(('--RRR--', '-RrrrD-', 'RrkrkrD', 'RrrwrrD', 'rrkrkrD', '-rrrDD-', '--DDD--'), {'R': SKY[2], 'r': SKY[1], 'D': SKY[0], 'k': VOID[1], 'w': WHITE[2]}, others='clear'), ['lost_button'])
    f.over(lambda t: 'clear' if t.face not in ('front', 'back') or (t.fx if t.face == 'front' else t.fw - 1 - t.fx) > 1 and t.fy % 2 else TEAL[max(0, min(3, 3 - (t.fx if t.face == 'front' else t.fw - 1 - t.fx) + (0 if t.fy else 1)))], ['lost_comb'])
    f.over(lambda t: VOID[1] if t.face == 'top' else (WHITE[2 - (t.fx > 2)] if t.fy == 0 else (CORAL, WHITE, SKY, WHITE)[(t.fy - 1) // 1 % 4][max(0, 2 - (1 if t.fx > 1 else 0) - (1 if t.face in ('back', 'left') else 0))]), ['lost_sock'])
    f.over(lambda t: CORAL[2 if t.face == 'top' or t.fy == 0 and t.fx < 2 else 1 if t.face != 'bottom' else 0], ['lost_heel'])
    rim = {'front': RED, 'back': RED, 'left': SKY, 'right': SKY, 'top': YELLOW, 'bottom': YELLOW}
    letter = {'front': ('xxxx.', 'x...x', 'xxxx.', 'x...x', 'xxxx.'), 'left': ('..x..', '.x.x.', '.xxx.', 'x...x', 'x...x'), 'top': ('.xxx.', 'x...x', 'x....', 'x...x', '.xxx.')}

    def block(t):
        x, y, r = t.fx, t.fy, rim[t.face]
        if x in (0, 6) or y in (0, 6):
            return r[min(len(r) - 1, 3 if y == 0 or x == 0 and y < 6 else 1)]
        rows = letter.get(t.face) or letter['front']
        return (YELLOW[0] if r is SKY else SKY[0]) if rows[y - 1][x - 1] == 'x' else WOOD_[3 if y == 1 or x == 1 else 2]
    f.over(block, ['lost_block'])
    f.over(drawn(('-gyyg-', 'gyYYyo', 'yYxgyo', 'yYxgyo', 'gyyyoo', '-oooo-'), {'Y': rgb('fff0a4'), 'y': GOLD[2], 'g': GOLD[1], 'o': GOLD[0], 'x': rgb('a86f16')}, others='clear'), ['lost_coin'])

    # drawn with chalk, in a hurry, by somebody who hung on by one hand
    def chalk(rows):
        def c(t):
            if t.face != 'front' or t.fy >= len(rows) or t.fx >= len(rows[t.fy]) or rows[t.fy][t.fx] != 'x':
                return 'clear'
            return CHALK_[2 if _hash(t.fx, t.fy, 73) > 0.45 else 1 if _hash(t.fx, t.fy, 73) > 0.15 else 0]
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
m.box('tier0', 'fur0', (-6, -3, -5), (12, 11, 10))
m.part('tier1', 'body')
m.box('tier1', 'fur1', (-5, -10, -4), (10, 10, 8))
m.part('tuft', 'body')
m.box('tuft', 'fur2', (-3, -13, -3), (6, 5, 6))
skirts(m, 'tier0', 'hem', -2, (6, 5), 10, 9, 6)
skirts(m, 'tier1', 'cape', -9, (5, 4), 10, 17, 6)
skirts(m, 'tuft', 'comb', -13, (3, 3), 7, 30, 4)
for i, (x, z, a, tilt) in enumerate(((0, -2, 0, 14), (0, 2, 180, 14), (2, 0, -90, 20), (-2, 0, 90, 20))):
    m.part(f'crest{i}', 'tuft', (x, -12.5, z), (tilt, a, 0))
    m.box(f'crest{i}', f'crest{i}', (-3, -3, 0), (6, 3, 0), **({'like': 'crest0'} if i else {}))
m.part('face', 'body', (0, -2, -6))
m.box('face', 'mask', (-5, -5, -1), (10, 10, 2))
for side, s in SIDES:
    m.part('eye_' + side, 'face', (3 * s, -2, -1))
    m.box('eye_' + side, 'lamp' + Q(s), (-2, -2, -1), (4, 4, 1), **K(s, 'lamp'))
    m.part('lid_' + side, 'eye_' + side, (0, -2, 0))
    m.box('lid_' + side, 'lid' + Q(s), (-2, -1, -2), (4, 1, 2), **K(s, 'lid'))
    m.part('brow_' + side, 'lid_' + side, (0, 0, -2), (24, 0, 0))
    m.box('brow_' + side, 'brow' + Q(s), (-3, -3, 0), (5, 3, 0), **K(s, 'brow'))
    for n, y, h in (('a', -2, 2), ('b', 0, 1), ('c', 1, 1)):
        m.part(f'shut_{side}_{n}', 'eye_' + side)
        m.box(f'shut_{side}_{n}', f'shut_{n}' + Q(s), (-2, y, -2), (4, h, 1), **K(s, f'shut_{n}'))
    m.part('cheek_' + side, 'face', (5.4 * s, -4, 0.4), (-12, -72 * s, 0))
    m.box('cheek_' + side, 'cheek' + Q(s), (-2, 0, 0), (4, 10, 0), **K(s, 'cheek'))
    m.part('horn_' + side, 'body', (4 * s, -9, -1), (-12, 0, 28 * s))
    m.box('horn_' + side, 'pencil_' + side, (-1, -8 if s > 0 else -7, -1), (2, 8 if s > 0 else 7, 2))
    m.box('horn_' + side, 'point_' + side, (-0.5, (-8 if s > 0 else -7) - 2, -0.5), (1, 2, 1))
    m.part('arm_' + side, 'body', (6 * s, -5, -1), (-12, 0, -22 * s))
    m.box('arm_' + side, 'sleeve' + Q(s), (-2, -1, -2), (3, 11, 3), **K(s, 'sleeve'))
    for j, (x, z, a) in enumerate(((-0.5, -2, 0), (1, -0.5, -90), (-0.5, 1, 180), (-2, -0.5, 90))):
        m.part(f'cloak{j}_{side}', 'arm_' + side, (x, 0, z), (-13, a, 0))
        m.box(f'cloak{j}_{side}', f'cloak{j}_{side}', (-2, 0, 0), (4, 9, 0), **({'like': 'cloak0_l'} if 'cloak0_l' in m.at else {}))
    m.part('foot_' + side, 'body', (4 * s, 7, -2))
    m.box('foot_' + side, 'paw' + Q(s), (-2, 0, -6), (4, 2, 7), **K(s, 'paw'))
m.box('face', 'teeth_u', (-4, 2, -2), (8, 2, 1))
m.part('jaw', 'face', (0, 4, 0))
m.box('jaw', 'chin', (-5, 0, -2), (10, 2, 3))
m.box('jaw', 'teeth_d', (-4, -2, -2.4), (8, 2, 0))
m.part('beard', 'jaw', (0, 1, -2), (-9, 0, 0))
m.box('beard', 'beard', (-4, 0, 0), (8, 4, 0))
m.part('chalk', 'face')
m.box('chalk', 'chalk_moustache', (-5, 0, -2.6), (10, 3, 0))

EYE4 = ('adda',
        'okwO',
        'Okky',
        'dyYo')


@m.body
def _(f, g, v):
    hang = dict(jag=1.8, uneven=1.8, dark=1.8, pale=2.0, tip=1.1)
    coat(f, {'fur0': (6, (2, 4)), 'fur1': (6, (2, 4)), 'fur2': (5, (2, 3)), 'sleeve': (6, (2, 3)), **{n: (7, (2, 4), hang) for n in ('hem_f', 'hem_l', 'hem_fl', 'cape_f', 'cape_l', 'cape_fl')},
             **{n: (6, (2, 3), hang) for n in ('comb_f', 'comb_l', 'comb_fl', 'cloak0_l', 'cheek', 'beard')}})
    f.lay(['mask', 'lid', 'chin', 'paw', 'shut_'], Stuff(SKIN_, round=0.45, grain=(2.0, 0.08), rise=0.10, shade=0.40, lift=0.04, seed=5))
    f.paint(tidy=False)
    furs(f)
    f.over(stands('crest', 1.5, 5), ['crest0']); f.over(stands('brow', 1.0, 5), ['brow'])
    f.over(drawn(('..........', '..........', '....53....', '....42....', '....53....', '..........', '4555555544', '3........2', '3........2', '3333333332'), S_), ['mask'])
    f.over(lambda t: VOID[1] if t.face == 'front' and 7 <= t.fy <= 8 and 1 <= t.fx <= 8 else None, ['mask'])
    f.over(drawn(('5565655654', '3233232322'), S_), ['chin'])
    f.over(lambda t: (TONGUE[2 if t.fy else 1] if 3 <= t.fx <= 6 else VOID[1]) if t.face == 'top' and 0 < t.fx < 9 and t.fy < 2 else None, ['chin'])
    f.over(drawn(('6554', ), S_), ['lid'])
    for n, rows in (('a', ('5554', '3332')), ('b', ('4443',)), ('c', ('2221',))):
        f.over(drawn(rows, S_), ['shut_' + n])
    g.boxes = dict(f.boxes)
    f.over(eye(g, EYE4), ['lamp'])
    f.over(drawn(('23223232', '3-43-4-3'), TEETH_, others='clear'), ['teeth_u'])
    f.over(drawn(('-4--4-4-', '34334343'), TEETH_, others='clear'), ['teeth_d'])
    f.over(lambda t: FURS[1 + (t.fx + t.fy) % 3 + (1 if t.fy == 2 else 0)] if t.face == 'top' and t.fy < 3 + t.fx % 2 else CLAW[4 if t.fx == 0 else 3] if t.face == 'front' and t.fx in (0, 2) and t.fy else SKIN_[(6, 3, 6, 3)[t.fx] - 2 * t.fy] if t.face == 'front' else None, ['paw'])
    f.over(lambda t: SKIN_[5 - t.fx] if t.face == 'front' and t.fy == t.fh - 1 and f.px[t.u, t.v][3] else None, ['sleeve'])

    def pencil(r, bitten):
        def p(t):
            if t.face in ('top', 'bottom'):
                return WOOD_[2]
            x, y = t.fx, t.fy
            if y == 0:
                return WOOD_[3 if x == 0 else 1]
            if y == 3:
                return GOLD[2 if x == 0 else 1]
            return WOOD_[1] if y > 4 and _hash(x + AROUND[t.face], y, bitten) > 0.86 else r[(4, 2)[x]]
        return p
    f.over(pencil(YELLOW, 227), ['pencil_l']); f.over(pencil(RED, 229), ['pencil_r'])
    for n in 'lr':
        f.over(lambda t: LEAD_[2 if t.face in ('top', 'front', 'right') else 1] if t.face == 'top' or t.fy == 0 and t.face != 'bottom' else WOOD_[2 if t.face in ('front', 'right') else 1], ['point_' + n])

    def chalk(t):
        rows = ('x--------x', 'xxxx--xxxx', '-xxxxxxxx-')
        return CHALK_[2 if _hash(t.fx, t.fy, 79) > 0.35 else 1] if t.face == 'front' and rows[t.fy][t.fx] == 'x' else 'clear'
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
skirts(m, 'tier0', 'hem', -2, (4, 3), 5, 10, 3)
skirts(m, 'tier1', 'cape', -6, (3, 3), 6, 18, 3, 'brl', ('bl', 'br'))
skirts(m, 'tuft', 'comb', -8, (2, 2), 4, 30, 2)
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
    hang = dict(jag=1.6, uneven=1.2, dark=1.4, pale=2.0, tip=1.0)
    coat(f, {'fur0': (4, (2, 3)), 'fur1': (4, (2, 3)), 'fur2': (3, (2, 2)), 'sleeve': (4, (1, 2)), **{n: (4, (2, 3), hang) for n in ('hem_f', 'hem_l', 'hem_fl', 'cape_b', 'cape_l', 'cape_bl', 'comb_f', 'comb_l', 'comb_fl')}})
    f.lay(['mask', 'chin', 'paw', 'shut_'], Stuff(SKIN_, round=0.45, grain=(2.0, 0.08), rise=0.10, shade=0.30, lift=0.06, seed=5))
    f.paint(tidy=False)
    furs(f)
    f.over(lambda t: SKIN_[4] if t.face == 'front' and t.fy == t.fh - 1 and t.fx == 0 else None, ['sleeve'])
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
        return FURS[4] if y == 0 and x < 2 else (TEETH[4] if t.fx in (1, 4) else VOID[1]) if y == 4 else None
    f.over(looks, ['mask'])
    f.over(lambda t: CLAW[3] if t.face == 'front' else None, ['paw'])
    for n, r in (('pencil_l', YELLOW), ('pencil_r', RED)):
        f.over(lambda t: LEAD_[0] if t.face == 'top' or t.fy == 0 and t.face != 'bottom' else WOOD_[3] if t.fy == 1 else r[3 if t.fy == 2 else 2], [n])
    f.over(lambda t: CHALK_[1] if t.face == 'front' and t.fx not in (2, 3) else 'clear', ['chalk_moustache'])


SHUTS_ = {f'shut_{side}_{n}': H for side in 'lr' for n in 'ab'}
SCALE['bogling'] = 16
POSES['bogling'] = [{**SHUTS_}, {'shut_l_b': H, 'shut_r_b': H, 'jaw': {'move': (0, 1, 0)}, 'chalk': H}]
