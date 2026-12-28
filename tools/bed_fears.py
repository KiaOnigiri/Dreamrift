"""«Under the bed»: what the child of another room is afraid of who fears to fall: she who stands under the floor and has no end to her legs. She is as large as
the room is, so her pixels are large: a quarter of a block. (The three others are put together by client/Dreads.java, and painted by bed_page5.py.)"""
import math
from bed_form import *
from bed_form import _hash
from form import Stuff

SIDES = (('l', 1), ('r', -1))
K = lambda s, n: ({} if s > 0 else {'like': n, 'mirror': True})
Q = lambda s: '' if s > 0 else '_'
T = lambda *a: [rgb(c) for c in a]


# ================================================================== she who stands under the floor: a heron. Her neck is ten pieces that are laid along wherever it goes, and her legs go on for as long as they are drawn
ASH = T('1c222c', '2c3541', '3d4856', '51606f', '687888', '8291a0', '9fadb9', 'bcc8d0', 'dbe4e8')
DOWN_ = T('666c78', '848b95', 'a2a8af', 'bbc0c5', 'd0d5d8', 'e1e5e6', 'eef0ef', 'f9faf8', 'ffffff')
SOOT = T('08090d', '101218', '1a1c25', '282b38', '3c4152', '5a6278')
HORN = T('5e380c', '8c5a14', 'b9801f', 'dca932', 'f3cc55', 'fdea9a')
GAZE = {'k': rgb('0b0709'), 'r': rgb('7a3a0c'), 'o': rgb('e08c1c'), 'y': rgb('ffcc44'), 'Y': rgb('ffec9c'), 'w': rgb('ffffff')}
NECK = (8, 8, 7, 7, 6, 6, 6, 5, 5, 5)

m = Model('heron', 128, 128)
m.part('body')
m.box('body', 'trunk', (-9, -10, -12), (18, 16, 28))
m.box('body', 'chest', (-7, -8, -16), (14, 13, 4))
# long white plumes hang from the foot of her neck
m.part('bib', 'body', (0, 2, -16), (-7, 0, 0))
m.box('bib', 'bib', (-6, 0, 0), (12, 11, 0))
for side, s in SIDES:
    m.part('bib_' + side, 'body', (7 * s, 0, -14), (-8, -70 * s, 0))
    m.box('bib_' + side, 'bib_s' + Q(s), (-3, 0, 0), (6, 10, 0), **K(s, 'bib_s'))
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
m.box('crest', 'wisp', (-0.5, 0, 6), (1, 1, 6))
m.part('crest2', 'head', (0, -3, 4.5), (-32, 0, 0))
m.box('crest2', 'wisp2', (-0.5, 0, 0), (1, 1, 9))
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
    size = lambda n: f.boxes[n][2:5]
    ramp = lambda r, i: r[max(0, min(len(r) - 1, i))]
    lay = lambda ns, r, c, **kw: [f.lay(n + '_?$', Stuff(r, grain=c(n) if c else None, **{**dict(round=0.30, contrast=0.8, rise=0.0, shade=0.55, lift=0.0), **kw})) for n in ns]
    soft = lambda n, long, lies='back', much=0.9: Locks(n, size(n), long, (2, 4), 9, dark=much, pale=0.5, tip=0.6 * much, side=0.2, rise=0.0, alike=0.4, ragged=False, lies=lies)
    lay(['trunk'], ASH, lambda n: Feathers(n, size(n), 5, (4, 5), rim=1.1, shade=1.3))
    lay(['tail'], ASH, lambda n: Feathers(n, size(n), 7, (3, 4), uneven=1.0), lift=-0.10)
    lay(['wing'], ASH, lambda n: Feathers(n, size(n), 5, (3, 3), rim=1.6, shade=1.6), lift=0.04, round=0.1)
    lay(['plume'], ASH, None, lift=-0.2, round=0.1)
    lay(['chest'], DOWN_, lambda n: Feathers(n, size(n), 4, (3, 4), lies='down'), lift=0.02)
    lay(['bib', 'bib_s'], DOWN_, lambda n: Locks(n, size(n), 11, (2, 3), 9, dark=1.6, pale=1.4, tip=0.6, jag=2.4, uneven=2.6), lift=0.0, solid=False)
    lay(['thigh'], DOWN_, lambda n: soft(n, 5, 'down'), lift=-0.04)
    lay(['shin', 'knee'], SOOT, None, round=0.5, lift=0.0)
    # (what is put together only as it moves throws no shadow on anything while it lies in a heap)
    far = dict(shade=0.0, solid=False)
    lay([f'neck{k}' for k in range(len(NECK))], DOWN_, lambda n: soft(n, 6, much=0.65), round=0.45, lift=0.10, **far)
    lay(['skull'], DOWN_, lambda n: soft(n, 4), round=0.4, lift=0.06, **far)
    lay(['cane'], SOOT, None, round=0.5, **far)
    lay(['bill_u', 'tip_u', 'bill_d', 'tip_d'], HORN, None, round=0.35, contrast=1.1, lift=0.02, **far)
    lay(['crest', 'wisp', 'wisp2'], SOOT, None, round=0.3, lift=-0.05, **far)
    f.paint(tidy=False)
    for n in ('bib', 'bib_s'):
        f.over(Locks(n, size(n), 11, (2, 3), 9, dark=1.6, pale=1.4, tip=0.6, jag=2.4, uneven=2.6).cut, [n])
    # white below, with a row of feathers that hang over the edge
    again(f, ['trunk'], ASH, lambda t, i: ramp(DOWN_, i + 1) if t.face == 'bottom' or t.face != 'top' and t.fy >= t.fh - 3 - (1 if t.fx % 4 in (1, 2) else 0) else None)
    again(f, ['chest'], DOWN_, lambda t, i: SOOT[1 + (t.fy % 4 == 0)] if t.face == 'front' and t.fx in (3, 4, 9, 10) and (t.fy + t.fx) % 5 < 2 else None)

    # of a wing: small feathers above, and under them the longest, which grow black toward the tail
    long = Feathers('quills', size('wing'), 9, (2, 2), rim=1.0, shade=1.0, shaft=0.0, uneven=2.0)

    def feathers(t, i):
        if t.face == 'top':
            return ramp(ASH, i + 1)
        if t.face in ('front', 'back', 'bottom'):
            return ramp(ASH, i - 1)
        z = int(t.lz)
        if t.fy < 7 - (z % 5 == 4):
            return ramp(ASH, i - (1 if t.face == 'right' else 0) - (2 if t.fy == 6 else 0))
        if t.fy == t.fh - 1 and z % 9 in (0, 8):
            return 'clear'
        k = 3 + int(round(long.push(t.face, t.fx, t.fy, t.fw, t.fh, None))) - (1 if t.face == 'right' else 0)
        return ramp(SOOT, k) if z > 8 + t.fy // 2 else ramp(ASH, k)
    again(f, ['wing'], ASH, feathers)
    # the long ones that stand out behind: black, with a blue light along each
    f.over(lambda t: 'clear' if t.face in ('front', 'back') or t.face in ('left', 'right') and int(t.lz - 20) > 14 - (0, 1, 3, 2, 4, 6, 7)[t.fy] or t.face == 'bottom' and t.lz > 27 else SOOT[(4, 2, 1, 4, 2, 1, 1)[t.fy] - (1 if int(t.lz) % 7 == 3 else 0)] if t.face in ('left', 'right')
           else SOOT[3 if t.face == 'top' else 1], ['plume'])
    again(f, ['tail'], ASH, lambda t, i: ramp(SOOT, i - 1) if t.lz > 6 + t.fx % 2 else None)
    f.over(lambda t: SOOT[max(0, (4 if t.face in ('front', 'left') else 2) - (2 if t.fy % 5 == 0 else 1 if t.fy % 5 == 1 else 0) + (1 if t.fx == 0 else 0))], ['shin', 'cane'])
    again(f, ['knee'], SOOT, lambda t, i: ramp(SOOT, i + (1 if t.fy == 0 or t.fx == 0 else -1 if t.fy == t.fh - 1 else 0)))
    for k in range(len(NECK)):
        # down her throat go two rows of black dashes, and her nape is grey
        def throat(t, i):
            far_ = int(-t.lz)
            if t.face in ('front', 'back'):
                return DOWN_[3]
            if t.face == 'bottom':
                late = far_ + (3 if t.fx > t.fw // 2 else 0)
                return (SOOT[2 if late % 6 == 0 else 1] if late % 6 < 3 else ramp(DOWN_, i - 2) if late % 6 == 3 else None) if t.fx in (1, t.fw - 2) else None
            if t.face == 'top':
                return ramp(ASH, i + 1) if 1 <= t.fx < t.fw - 1 else ramp(ASH, i + 2)
            return ramp(ASH, i + 1) if t.fy == 0 or t.fy == 1 and (far_ // 2 + k) % 3 == 0 else None
        again(f, [f'neck{k}'], DOWN_, throat)
    f.over(lambda t: SOOT[(3 if t.fx == 0 else 1) + (1 if t.fy % 4 == 0 else 0)] if t.face == 'top' else SOOT[2 if t.fy % 3 else 3], ['crest', 'wisp', 'wisp2'])
    # her beak: a ridge that takes the light, a groove with the nostril in it, a dark tip
    f.over(lambda t: SOOT[1] if t.part == 'bill_u' and t.face in ('left', 'right') and (t.fx if t.face == 'left' else t.fw - 1 - t.fx) in (3, 4) and t.fy == 1 else HORN[5 if t.fx in (1, 2) and t.part == 'bill_u' else 4] if t.face == 'top' else None, ['bill_u', 'tip_u'])
    f.over(lambda t: HORN[0 if t.lz < -16 else 1] if t.lz < -14 and t.face not in ('top',) else None, ['tip_u', 'tip_d'])
    f.over(lambda t: 'clear' if t.face not in ('left', 'right') else SOOT[1] if t.fy == 2 else DOWN_[4 - t.fy], ['lids'])
    # a black stripe over each eye and behind it, and the eye: a lamp with a black slit
    pic = ('kkkkkkkkkk.', 'koYo.kkkkkk', 'kYky...kkk.', '.ryo.......')

    def eye(t):
        x, y = int(math.floor(t.lz)) + 5, t.fy - 1
        if t.face not in ('left', 'right') or not (0 <= x < 11 and 0 <= y < 4) or pic[y][x] == '.':
            return None
        c = pic[y][x]
        if c == 'k' and not (x == 2 and y == 2):
            return SOOT[2 if y == 0 and x % 3 == 1 else 1]
        if c != 'k':
            g.px[t.u, t.v] = tuple(int(q * 0.85) for q in GAZE[c][:3]) + (255,)
        return GAZE[c]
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


# ================================================================== he who comes with the thunder: fifty-two of his texels high, and each is half a block: a raincoat, wet through, and in its hood what grins
OIL = T('05060c', '0b0e18', '131828', '1d243a', '29334f', '394667', '4f5f86', '6f82ac', '9bb0d4')
RAIN = T('6c82b0', '9db4da', 'd3e2f6')
PALE = T('1c2438', '2e3a56', '465677', '63769c', '8799bf', 'aebddb', 'd3deef', 'f0f5fc')
GRIN = {'k': rgb('04050a'), 'g': rgb('140d18'), 'W': rgb('ffffff'), 'p': rgb('04050a'), 't': rgb('f2f6fc'), 'T': rgb('b9c6de'), 'u': rgb('8391b0')}

m = Model('lug', 128, 128)
m.thin = True
m.part('coat')
m.box('coat', 'skirt', (-10, 7, -7), (20, 14, 14))
m.box('coat', 'chest', (-9, -13, -6), (18, 21, 12))
m.box('coat', 'yoke', (-10, -14, -7), (20, 5, 14))
m.box('coat', 'lapel', (2, -9, -7), (5, 9, 1))
m.box('coat', 'lapel_', (-7, -9, -7), (5, 9, 1), like='lapel', mirror=True)
for side, s in SIDES:
    m.box('coat', 'flap' + Q(s), (4 if s > 0 else -9, 12, -8), (5, 2, 1), **K(s, 'flap'))
skirts(m, 'coat', 'hem', 15, (10, 7), 9, 7, 9)
for side, s in SIDES:
    m.part('boot_' + side, None, (4.5 * s, 24, 0))
    m.box('boot_' + side, 'boot' + Q(s), (-2.5, -5, -9), (5, 5, 12), **K(s, 'boot'))
    m.part('arm_' + side, 'coat', (10.5 * s, -12, 0))
    m.box('arm_' + side, 'sleeve' + Q(s), (-3.5, -1, -3.5), (7, 21, 7), **K(s, 'sleeve'))
    m.box('arm_' + side, 'cuff' + Q(s), (-4, 18, -4), (8, 5, 8), **K(s, 'cuff'))
    m.part('hand_' + side, 'arm_' + side, (0, 22, 0), (-16, 0, 0))
    m.box('hand_' + side, 'palm' + Q(s), (-3.5, 0, -2), (7, 6, 4), **K(s, 'palm'))
    for j, (x, long, a, b) in enumerate(((-3, 5, -10, 9), (-1, 6, -14, 3), (1, 6, -14, -3), (3, 5, -10, -9), (-4, 4, -6, 38))):
        n = f'f{j}_{side}'
        m.part(n, 'hand_' + side, (x * s, 5 if j < 4 else 2, -0.5), (a, 0, b * s))
        m.box(n, f'finger{j}{side}', (-0.5, 0, -1), (1, long, 2), **({} if j in (0, 1, 4) and s > 0 else {'like': ('finger0l', 'finger1l', 'finger1l', 'finger0l', 'finger4l')[j]}))
        m.part(n + 'b', n, (0, long - 0.4, 0), (-26, 0, 0))
        m.box(n + 'b', f'nail{j}{side}', (-0.5, 0, -1), (1, 4, 2), **({} if j == 0 and s > 0 else {'like': 'nail0l'}))
m.part('hood', 'coat', (0, -13, -1))
m.box('hood', 'cowl', (-8, -15, -4), (16, 16, 12))
m.box('hood', 'brow', (-9, -17, -8), (18, 3, 9))
for side, s in SIDES:
    m.box('hood', 'side' + Q(s), (7 if s > 0 else -9, -14, -8), (2, 15, 8), **K(s, 'side'))
m.box('hood', 'chin', (-7, 1, -7), (14, 2, 5))
m.box('hood', 'peak', (-5, -18, 0), (10, 4, 9))
m.box('hood', 'tail', (-3, -16, 8), (6, 7, 4))


@m.body
def _(f, g, v):
    size = lambda n: f.boxes[n][2:5]
    ramp = lambda r, i: r[max(0, min(len(r) - 1, i))]
    for n, every in (('skirt', (3, 5)), ('chest', (3, 5)), ('yoke', (4, 6)), ('sleeve', (2, 4)), ('cuff', (3, 4)), ('cowl', (3, 5)), ('brow', (4, 6)), ('side', (3, 4)), ('chin', (4, 6)), ('peak', (3, 4)), ('tail', (2, 3)), ('hem_f', (3, 5)), ('hem_l', (3, 5)), ('hem_fl', (3, 4))):
        f.lay(n + '_?$', Stuff(OIL, round=0.25, contrast=0.55, rise=0.10, shade=0.60, lift=-0.05, grain=Cloth(n, size(n), every, 1.9, 0.4, 0.0, 9, 0.7, False, False), solid=min(size(n)) > 0))
    f.lay(['lapel', 'flap'], Stuff(OIL, round=0.2, rise=0.0, shade=0.3, lift=0.04, grain=(2.0, 0.10)))
    f.lay(['boot'], Stuff(OIL, round=0.4, rise=0.0, shade=0.45, lift=-0.10, grain=(2.0, 0.06)))
    f.lay(['palm', 'finger', 'nail'], Stuff(PALE, round=0.35, contrast=0.8, rise=0.0, shade=0.40, lift=0.03, grain=(1.5, 0.08), seed=3))
    f.paint(tidy=False)
    coats = ['skirt', 'chest', 'yoke', 'sleeve', 'cuff', 'cowl', 'brow', 'side', 'chin', 'peak', 'tail', 'hem_f', 'hem_l', 'hem_fl']

    def wet(t, i):
        """Water runs down it in threads, the brighter the higher the fold it runs on, and gathers in drops at their ends."""
        if t.face in ('top', 'bottom'):
            return RAIN[0] if t.face == 'top' and _hash(t.fx, t.fy, 91) > 0.92 else ramp(OIL, i - 2)
        c = t.fx + AROUND[t.face] + sum(map(ord, t.part)) * 7
        h, start, long = _hash(c, 1, 87), int(_hash(c, 2, 87) * t.fh), 4 + int(_hash(c, 3, 87) * 7)
        if h > 0.84 and start <= t.fy < start + long:
            return RAIN[2] if t.fy == start + long - 1 else RAIN[1] if i > 4 else RAIN[0]
        return None
    # the hem hangs in rags, and water falls from it
    rag = {n: Locks('rag' + n, size(n), 9, (3, 5), 9, jag=0.8, uneven=2.4) for n in ('hem_f', 'hem_l', 'hem_fl')}
    for n, c in rag.items():
        f.over(c.cut, [n])
        again(f, [n], OIL, lambda t, i: OIL[max(0, i - 4)] if t.face == 'back' else None)
    # two edges that lie one over the other, with buttons as large as plates: of one there is only the thread
    def front(t, i):
        if t.face != 'front':
            return None
        x, y = t.fx - t.fw // 2, t.fy
        if x == 1:
            return OIL[0]
        if x == 0:
            return ramp(OIL, i + 1)
        for top, there in ((15, 1),) if t.part == 'chest' else ((2, 1), (9, 0)):
            a, b = x + 4, y - top
            if 0 <= a < 3 and 0 <= b < 3:
                return (OIL[0] if a == b == 1 else PALE[(6, 6, 4, 6, 0, 3, 4, 3, 2)[a + 3 * b]]) if there else RAIN[1] if (a, b) in ((1, 0), (1, 1), (2, 2)) else None
            if there and 0 <= a < 3 and b == 3:
                return OIL[0]
        return None
    again(f, ['skirt', 'chest'], OIL, front)
    again(f, coats, OIL, wet)
    again(f, ['lapel'], OIL, lambda t, i: 'clear' if t.face == 'front' and (t.fx > 4 - max(0, t.fy - 4) or t.fy == 3 and t.fx > 2) else ramp(OIL, i + 2) if t.face == 'front' and (t.fx == 4 - max(0, t.fy - 4) or t.fy == 0) else ramp(OIL, i - 2) if t.face == 'front' and t.fy == 4 and t.fx > 2 else 'clear' if t.face in ('left', 'bottom') and t.fy > 4 else None)
    again(f, ['flap'], OIL, lambda t, i: ramp(OIL, i + 2) if t.fy == 0 and t.face == 'front' else ramp(OIL, i - 1) if t.face == 'front' else None)
    again(f, ['cuff'], OIL, lambda t, i: OIL[0] if t.face == 'bottom' else ramp(OIL, i + 2) if t.fy == 0 and t.face != 'top' else None)
    again(f, ['boot'], OIL, lambda t, i: ramp(OIL, i + 3) if t.face == 'front' and t.fy == 0 or t.face == 'top' and t.fy > t.fh - 4 and t.fx in (1, 2) else OIL[0] if t.fy == 4 and t.face not in ('top', 'bottom') else None)
    # his hands: long bones under grey skin, a joint in each finger, and a black nail
    again(f, ['palm'], PALE, lambda t, i: ramp(PALE, i + 1) if t.face == 'front' and t.fx % 2 == 0 and t.fy > 1 else ramp(PALE, i - 2) if t.face == 'front' and t.fx % 2 and t.fy > 2 else None)
    again(f, ['finger0l', 'finger1l', 'finger4l', 'nail0l'], PALE, lambda t, i: rgb('0a0c14') if t.part == 'nail0l' and t.fy > 1 else ramp(PALE, i + (1 if t.fy % 3 == 0 else -1 if t.fy % 3 == 2 else 0)) if t.face not in ('top', 'bottom') else None)
    # what is in the hood
    pic = [list(r) for r in ('kkkkkkkkkkkkkkkk',
                             'kkkkkk1221kkkkkk',
                             'kkkk12333321kkkk',
                             'kkk1234444321kkk',
                             'kk1kkkk34kkkk1kk',
                             'kk1kWWk44kWWk1kk',
                             'kk2kWpk44kWpk2kk',
                             'kk23kk4554kk32kk',
                             'kkk3445555443kkk',
                             'kkk2344554432kkk',
                             'kkk1233443321kkk',
                             'kkkk12333321kkkk',
                             'kkkkk122221kkkkk',
                             'kkkkkk1111kkkkkk',
                             'kkkkkkkkkkkkkkkk',
                             'kkkkkkkkkkkkkkkk')]
    # it goes from ear to ear, and every tooth in it is by itself
    for x in range(1, 15):
        c = ((x - 7.5) / 6.5) ** 2
        top, low = int(round(10.4 - 3.4 * c)), int(round(13.6 - 5.0 * c))
        for y in range(top, low + 1):
            pic[y][x] = 'g' if low - top > 2 and y == (top + low + 1) // 2 else 't' if x % 2 else 'u'
    f.over(lambda t: (GRIN[pic[t.fy][t.fx]] if pic[t.fy][t.fx] in GRIN else PALE[int(pic[t.fy][t.fx]) - (0 if pic[t.fy][t.fx] in '45' else 1)]) if t.face == 'front' else None, ['cowl'])
    f.over(lambda t: OIL[0] if t.face == 'bottom' or t.part == 'side' and t.face == 'right' else None, ['brow', 'side'])
    f.over(lambda t: OIL[1] if t.face == 'top' else None, ['chin'])


SCALE['lug'] = 9
POSES['lug'] = [{'arm_l': {'rot': (-14, 0, -10)}, 'arm_r': {'rot': (-22, 0, 10)}, 'hood': {'rot': (12, 0, 0)}}]


# ================================================================== she near whom nothing is to be heard: thirty-four of her texels high: all white, in a long shirt with lace, her hair down to her knees, her eyes shut, a finger before her lips
CHINA = T('5b617d', '7a819f', '9aa1bd', 'b7bdd3', 'cfd4e4', 'e2e6f0', 'eff2f8', 'f9fafd', 'ffffff')
LOCKS = T('5c668c', '7c86aa', '9ba4c4', 'b6bed8', 'cdd3e6', 'dfe4f0', 'eef1f8', 'f8f9fd', 'ffffff')
SKIN = T('8d8aa0', 'b0abbc', 'cbc6d2', 'e0dce4', 'efecf0', 'f9f7f9', 'ffffff')
LASH = T('1c2444', '34406c', '5a6a9c')
BLUSH = T('cf98a6', 'e3b6c0', 'efd0d6')
STITCH = T('3d5a9e', '6a8cc8')

m = Model('hush', 128, 128)
m.part('stands')
m.part('robe', 'stands')
m.box('robe', 'waist', (-4, 0, -3), (8, 9, 6))
# three tiers, each wider than the one above, and at the foot of each a strip of lace
for k, (y, h, w, d) in enumerate(((8, 5, 10, 8), (12, 5, 12, 10), (16, 6, 14, 12))):
    m.box('robe', f'tier{k}', (-w / 2, y, -d / 2), (w, h, d))
    skirts(m, 'robe', f'lace{k}', y + h - 1.6, (w / 2, d / 2), 4, 13, 4, corners=())
m.part('collar', 'stands')
m.box('collar', 'collar', (-5, -1, -3.5), (10, 3, 7))
m.part('arm_r', 'stands', (-5, 2, 0), (0, 0, 14))
m.box('arm_r', 'sleeve', (-2, 0, -1.5), (3, 10, 3))
m.box('arm_r', 'frill', (-3, 9, -2.5), (5, 2, 5))
m.box('arm_r', 'mitten', (-1.5, 11, -1), (2, 3, 2))
m.part('arm_l', 'stands', (4, 3, -1), (-58, 0, 0))
m.box('arm_l', 'upper', (-1.5, 0, -1.5), (3, 7, 3))
m.part('fore_l', 'stands', (4, 8, -7), (0, 0, 158))
m.box('fore_l', 'lower', (-1.5, -1, -1.5), (3, 7, 3))
m.box('fore_l', 'frill_l', (-2.5, 5, -2.5), (5, 2, 5), like='frill')
m.box('fore_l', 'fist', (-1, 7, -1), (2, 3, 2))
m.box('fore_l', 'finger', (-0.5, 10, -0.5), (1, 3, 1))
# as she lies on something: a heap of white, and her arms before her
m.part('lies')
m.box('lies', 'heap0', (-10, 17, -9), (20, 6, 18))
m.box('lies', 'heap1', (-7, 10, -6), (14, 8, 12))
skirts(m, 'lies', 'edge0', 21.6, (10, 9), 4, 20, 4, corners=())
skirts(m, 'lies', 'edge1', 16.4, (7, 6), 4, 24, 4, corners=())
for side, s in SIDES:
    m.part('reach_' + side, 'lies', (5.5 * s, 17, -4), (-68, 14 * s, 0))
    m.box('reach_' + side, 'long' + Q(s), (-1.5, 0, -1.5), (3, 9, 3), **K(s, 'long'))
    m.box('reach_' + side, 'ruche' + Q(s), (-2.5, 8, -2.5), (5, 2, 5), like='frill')
    m.box('reach_' + side, 'glove' + Q(s), (-1, 10, -1), (2, 4, 2), **K(s, 'glove'))
m.part('head', None, (0, 0, 0))
m.box('head', 'egg', (-4, -10, -4), (8, 10, 8))
m.box('head', 'hair', (-5, -11, -5), (10, 12, 10))
m.box('head', 'crown', (-4, -12, -4), (8, 1, 8))
m.part('back', 'head', (0, -1, 3.2), (5, 0, 0))
m.box('back', 'braid', (-4.5, 0, 0), (9, 15, 2))
for side, s in SIDES:
    m.part('strand_' + side, 'head', (4.6 * s, -2, -3.6), (-3, -62 * s, 0))
    m.box('strand_' + side, 'strand' + Q(s), (-3, 0, 0), (6, 16, 0), **K(s, 'strand'))
    m.part('side_' + side, 'head', (5.2 * s, -2, 0.4), (5, -90 * s, 0))
    m.box('side_' + side, 'side' + Q(s), (-4, 0, 0), (8, 14, 0), **K(s, 'side'))


@m.body
def _(f, g, v):
    size = lambda n: f.boxes[n][2:5]
    ramp = lambda r, i: r[max(0, min(len(r) - 1, i))]
    # (she stands and she lies: what is of the one throws no shadow on the other, nor her head, which is somewhere else, on either)
    laces = [f'lace{k}_{c}' for k in range(3) for c in 'fl'] + [f'edge{k}_{c}' for k in range(2) for c in 'fl']
    cloth = {'waist': (2, 4), 'tier0': (2, 4), 'tier1': (3, 4), 'tier2': (3, 5), 'collar': (2, 3), 'sleeve': (2, 3), 'upper': (2, 3), 'lower': (2, 3), 'long': (2, 3), 'heap0': (3, 5), 'heap1': (3, 5)}
    for n, every in cloth.items():
        body = n in ('waist', 'tier0', 'tier1', 'tier2', 'collar')
        f.lay(n + '$', Stuff(CHINA, round=0.20, contrast=0.6, rise=0.0, shade=0.45 if body else 0.0, lift=0.10, grain=Cloth(n, size(n), every, 1.6, 0.3, 0.2, 9, 0.7, False), solid=body))
    for n in laces:
        f.lay(n + '$', Stuff(CHINA, round=0.0, contrast=0.4, rise=0.0, shade=0.0, lift=0.22, grain=None, solid=False))
    f.lay(['frill'], Stuff(CHINA, round=0.2, contrast=0.6, rise=0.0, shade=0.0, lift=0.14, grain=None, solid=False))
    hair = {'hair': (7, (2, 3)), 'braid': (8, (2, 3)), 'strand': (9, (2, 2)), 'side': (8, (2, 3))}
    for n, (long, wide) in hair.items():
        f.lay(n + '$', Stuff(LOCKS, round=0.2, contrast=0.6, rise=0.0, shade=0.0, lift=0.12, solid=False, grain=Locks(n, size(n), long, wide, 9, dark=1.8, pale=1.0, tip=0.7, side=0.55, alike=0.2, jag=1.6 if min(size(n)) == 0 else 0.9, uneven=2.6 if min(size(n)) == 0 else 1.6)))
    f.lay(['crown'], Stuff(LOCKS, round=0.3, contrast=0.6, rise=0.0, shade=0.0, lift=0.08, solid=False, grain=(1.6, 0.10)))
    f.lay(['egg', 'mitten', 'fist', 'finger', 'glove'], Stuff(SKIN, round=0.45, contrast=0.7, rise=0.0, shade=0.0, lift=0.26, solid=False, grain=None))
    f.paint(tidy=False)
    for n in ('braid', 'strand', 'side'):
        f.over(Locks(n, size(n), hair[n][0], hair[n][1], 9, jag=1.6 if min(size(n)) == 0 else 0.9, uneven=2.6 if min(size(n)) == 0 else 1.6).cut, [n])
    # her hair is parted before her face
    again(f, ['hair'], LOCKS, lambda t, i: 'clear' if t.face == 'bottom' or t.face == 'front' and t.fy >= 2 + (0, 3, 1, 0, 0, 0, 0, 1, 2, 3)[t.fx] and 1 <= t.fx <= 8 else ramp(LOCKS, i - 3) if t.face == 'front' and 1 <= t.fx <= 8 else ramp(LOCKS, i - 2) if t.face == 'top' and t.fx in (4, 5) else None)
    again(f, ['crown'], LOCKS, lambda t, i: ramp(LOCKS, i - 3) if t.fx in (3, 4) and t.face in ('top', 'front') else None)
    # her face: eyes that are shut, with long lashes; a blush; and no mouth
    pic = ('........', '........', '........', '.22..22.', '........', '.00..00.', '0......0', '.b....b.', 'BB....BB', '........')
    ink = {'0': LASH[0], '1': LASH[1], '2': LASH[2], 'b': BLUSH[1], 'B': BLUSH[2]}
    f.over(lambda t: ink.get(pic[t.fy][t.fx]) if t.face == 'front' else None, ['egg'])
    # lace: a row of holes and a torn edge
    def lace(t, i):
        if t.face not in ('front', 'back'):
            return 'clear'
        c, y = (t.fx if t.face == 'front' else t.fw - 1 - t.fx) + sum(map(ord, t.part)), t.fy
        if y == 3 and c % 2 or y == 2 and c % 4 == 1 or y == 3 and _hash(c, 1, 61) > 0.75:
            return 'clear'
        return ramp(CHINA, i - 4 if t.face == 'back' else i - 3 if y == 1 and c % 2 else i - (c % 2))
    again(f, laces, CHINA, lace)

    def sewn(t, i):
        """On the lowest tier a row of blue crosses, on the one above it a running stitch."""
        if t.face in ('top', 'bottom'):
            return None
        c = t.fx + {'front': 0, 'left': 14, 'back': 26, 'right': 40}[t.face] + (1 if t.face in ('front', 'back') else 0)
        if t.part == 'tier1':
            return STITCH[1] if t.fy == 2 and c % 3 < 2 else None
        k = c % 5
        return STITCH[0 if k == 2 else 1] if (k, t.fy) in ((1, 1), (3, 1), (2, 2), (1, 3), (3, 3)) else None
    again(f, ['tier1', 'tier2', 'heap0'], CHINA, sewn)
    again(f, ['collar', 'frill'], CHINA, lambda t, i: 'clear' if t.face == 'bottom' or t.fy == t.fh - 1 and t.face != 'top' and t.fx % 2 else ramp(CHINA, i + 1) if t.fy == 0 else None)
    again(f, ['waist'], CHINA, lambda t, i: STITCH[1] if t.face == 'front' and t.fx in (3, 4) and t.fy % 3 == 1 and t.fy < 9 else None)
    # (a white spot in the corner: flakes of cotton are drawn with it)
    for x in (126, 127):
        for y in (126, 127):
            f.px[x, y] = tuple(CHINA[7][:3]) + (255,)


SCALE['hush'] = 11
POSES['hush'] = [{'lies': H}, {'stands': H, 'head': {'move': (2, 12, -5), 'rot': (0, 0, 66)}}]


# ================================================================== he who swims: ninety-six of his texels from the snout to the root of the tail; each length of him goes by itself
BACK = T('0a1410', '112019', '1a3024', '254330', '33593a', '457146', '5e8c55', '82ac69', 'afcf8a')
FLANK = T('14281e', '1f3b28', '2f5333', '436d3f', '5b874b', '78a15a', '99bb6e', 'bcd48a', 'dfeab2')
GLINT = T('1c5a58', '2c7f74', '4aa892', '7fd0b0')
SPOT = T('8a9a4c', 'b3bf68', 'd6dc90', 'f0f0bc')
BELLY = T('5f6250', '85866a', 'a8a686', 'c5c1a0', 'dcd7ba', 'ece8d2', 'f7f5e8')
FIN = T('2e1610', '4c2416', '70361c', '964c24', 'ba6830', 'd98a44', 'f0b26a')
MAW = T('050408', '120a10', '3a1420', '6a2230', '96383f')
IVORY = T('7d7258', 'b4aa8a', 'dcd4b8', 'f6f1e0', 'ffffff')
GOLDEN = {'k': rgb('060509'), 'r': rgb('5a3408'), 'o': rgb('b47a18'), 'y': rgb('ecbc3a'), 'Y': rgb('ffe88a'), 'w': rgb('ffffff')}

m = Model('pike', 128, 128)
m.part('head')
m.box('head', 'skull', (-6, -5, -12), (12, 5, 13))
m.box('head', 'pate', (-4, -6, -9), (8, 1, 10))
m.box('head', 'snout', (-4, -4, -23), (8, 4, 11))
m.box('head', 'teeth_u', (-4, 0, -23), (8, 3, 11))
m.part('jaw', 'head')
m.box('jaw', 'chin', (-5, 0, -12), (10, 4, 13))
m.box('jaw', 'lip', (-3, 0, -23), (6, 3, 11))
m.box('jaw', 'teeth_d', (-3, -3, -23), (6, 3, 11))
for k, (w, h, up, d) in enumerate(((14, 10, 5, 16), (14, 10, 5, 16), (12, 9, 5, 16), (10, 8, 4, 15), (6, 6, 3, 14))):
    m.part(f'seg{k}')
    # (every other one stands a hair aside: where two of them lie in one plane they flicker)
    by = 0.03 * (k % 2)
    m.box(f'seg{k}', f'body{k}', (-w // 2 + by, -up + by, 0), (w, h, d))
    # (he is round: a narrower box above and below)
    m.box(f'seg{k}', f'keel{k}', (-w // 2 + 2 + by, -up - 1 + by, 0), (w - 4, h + 2, d))
for side, s in SIDES:
    m.part('fin_' + side, 'seg0', (6.5 * s, 3, 4), (0, 0, 24 * s))
    m.box('fin_' + side, 'fin' + Q(s), (0 if s > 0 else -9, 0, 0), (9, 0, 8), **K(s, 'fin'))
    m.part('pelvic_' + side, 'seg2', (4.5 * s, 4, 3), (0, 0, 40 * s))
    m.box('pelvic_' + side, 'pelvic' + Q(s), (0 if s > 0 else -7, 0, 0), (7, 0, 7), **K(s, 'pelvic'))
    m.part('gill_' + side, 'head', (6 * s, -4, -3), (0, 12 * s, 0))
    m.box('gill_' + side, 'gill' + Q(s), (0 if s > 0 else -1, 0, 0), (1, 8, 5), **K(s, 'gill'))
m.box('seg3', 'dorsal', (0, -14, 2), (0, 10, 12))
m.box('seg3', 'anal', (0, 4, 3), (0, 8, 10))
m.part('tail')
m.box('tail', 'fan', (0, -11, -1), (0, 22, 15))


@m.body
def _(f, g, v):
    size = lambda n: f.boxes[n][2:5]
    ramp = lambda r, i: r[max(0, min(len(r) - 1, i))]
    # (what is put together only as it swims throws no shadow while it lies in a heap)
    far = dict(shade=0.0, solid=False, rise=0.0)
    for k in range(5):
        for n in (f'body{k}', f'keel{k}'):
            f.lay(n + '$', Stuff(FLANK, round=0.45, contrast=0.9, lift=-0.02, grain=Feathers(n, size(n), 3, (2, 2), rim=1.1, shade=0.9, shaft=0.0, alike=0.2, jag=0.6, uneven=0.0), **far))
    f.lay(['skull', 'pate', 'snout', 'gill'], Stuff(BACK, round=0.45, contrast=1.0, lift=0.04, grain=(2.2, 0.12), seed=31, **far))
    f.lay(['chin', 'lip'], Stuff(BELLY, round=0.40, contrast=0.8, lift=0.10, grain=(2.2, 0.08), seed=33, **far))
    f.paint(tidy=False)

    def flank(t, i):
        """Dark above and pale below, in scales; along his side rows of pale spots, as pikes have, and here and there a scale that gives the light back blue."""
        k = int(t.part[-1])
        z = int(math.floor(t.lz)) + k * 16
        if t.face in ('front', 'back'):
            return BACK[1]
        if t.face == 'top':
            return ramp(BACK, i - (1 if abs(t.lx) < 1 else 0))
        if t.face == 'bottom':
            return ramp(BELLY, i + 2)
        y = t.ly + (0, 0, 0, 1, 2)[k]                                      # -5 his back, 5 his belly
        if y > 3:
            return ramp(BELLY, i)
        if y > 2:
            return ramp(BELLY, i - 2) if (z + int(y)) % 3 else ramp(FLANK, i)
        row = {-3: 0, -1: 3, 1: 1}.get(int(math.floor(y)))
        if row is not None and (z + row) % 6 < (3 if row == 3 else 2):
            return ramp(SPOT, (3, 3, 2)[(z + row) % 6] - (0 if row == 3 else 1))
        if y < -3:
            return ramp(BACK, i)
        if _hash(z // 3, int(y + 20) // 2, 57) > 0.86:
            return ramp(GLINT, i - 2)
        return None
    again(f, [f'body{k}' for k in range(5)] + [f'keel{k}' for k in range(5)], FLANK, flank)
    # his head: plates of bone, a pale line along his lip, bars that run back from his eye
    again(f, ['skull', 'snout', 'pate'], BACK, lambda t, i: MAW[2 if t.fy % 2 else 1] if t.face == 'bottom' else SPOT[1] if t.face in ('left', 'right') and t.fy == t.fh - 1 and t.part != 'pate' else BACK[0] if t.face == 'top' and t.part == 'snout' and (int(-t.lz) == 21 and t.fx in (2, 5) or t.fx in (3, 4) and int(-t.lz) % 5 == 4)
          else ramp(BACK, i - 2) if t.face in ('left', 'right') and t.part == 'skull' and (int(-t.lz) + 2 * t.fy) % 6 == 0 and -t.lz < 6 else ramp(FLANK, i) if t.face in ('left', 'right') and t.fy > 1 else None)
    again(f, ['chin', 'lip'], BELLY, lambda t, i: MAW[3 if 1 < t.fx < t.fw - 2 else 2] if t.face == 'top' else ramp(FLANK, i - 1) if t.fy == 0 and t.face != 'bottom' else ramp(BELLY, i - 2) if t.face in ('left', 'right') and t.fy == 1 and int(-t.lz) % 4 == 1 else None)
    # the gill: a lid of bone, and behind its edge it is red
    again(f, ['gill'], BACK, lambda t, i: 'clear' if t.face in ('left', 'right') and (t.fy in (0, 7) and t.lz > 3) else MAW[4] if t.face == 'back' else (MAW[0] if t.lz > 4 else ramp(FLANK, i + (2 if t.lz > 3 else 0))) if t.face in ('left', 'right') else None)

    def saw(up):
        long = (3, 1, 0, 2, 0, 1, 3, 0, 2, 1, 0) if up else (2, 0, 3, 0, 1, 2, 0, 3, 0, 2, 0)

        def p(t):
            if t.face not in ('left', 'right', 'front'):
                return 'clear'
            c = t.fx if t.face == 'front' else int(-t.lz) - 12
            y = t.fy if up else t.fh - 1 - t.fy
            n = long[c % 11] if t.face != 'front' else (3, 0, 2, 0, 0, 2, 0, 3)[c % 8] if up else (3, 0, 1, 1, 0, 3)[c % 6]
            return IVORY[min(4, 1 + y + (1 if t.face == 'front' else 0))] if y < n else 'clear'
        return p
    f.over(saw(True), ['teeth_u']); f.over(saw(False), ['teeth_d'])
    # one eye on each side: a gold ring, a black slit, a light in it
    g.boxes = dict(f.boxes)
    pic = ('.oYYo.', 'rYkkyr', 'oykwyo', 'ryykyr', '.royr.')

    def eye(t):
        x, y = int(math.floor(-t.lz)) - 5, t.fy
        if t.face not in ('left', 'right') or not (0 <= x < 6 and 0 <= y < 5) or pic[y][x] == '.':
            return None
        c = pic[y][x]
        if c not in 'k':
            g.px[t.u, t.v] = tuple(int(q * 0.7) for q in GOLDEN[c][:3]) + (255,)
        return GOLDEN[c]
    f.over(eye, ['skull'])

    def fin(shape, upright, ray=3):
        """Rays with a skin between them, darker at the root, with dark spots, and torn at the edge."""
        def p(t):
            if t.face not in (('left', 'right') if upright else ('top', 'bottom')):
                return 'clear'
            a, b = (int(t.lz + 1), t.fy) if upright else (int(abs(t.lx)), int(t.lz))
            if not shape(a, b):
                return 'clear'
            along, across = (a, b) if t.part == 'fan' else (t.fh - 1 - b, a) if t.part == 'dorsal' else (b, a) if t.part == 'anal' else (a, b)
            k = 1 + along * 4 // (t.fw if t.part == 'fan' else t.fh if upright else t.fw) + (1 if across % ray == 0 else 0) - (1 if across % ray == 2 else 0)
            return FIN[0] if (across // 2 * 5 + along * 3) % 13 == 0 and along > 2 else FIN[max(0, min(6, k))]
        return p
    f.over(fin(lambda a, b: b >= max(0, 4 - a) + (a % 3 == 2) + max(0, a - 9), True), ['dorsal'])
    f.over(fin(lambda a, b: b <= 7 - max(0, 3 - a) - (a % 3 == 2) - max(0, a - 8), True), ['anal'])
    f.over(fin(lambda a, b: abs(b - 10.5) <= 3 + a * 0.62 and a <= 14 - max(0, 4 - abs(b - 10.5) * 0.6) - (b % 3 == 2), True), ['fan'])
    f.over(fin(lambda a, b: b >= a // 4 and b <= 7 - max(0, a - 6) - (a % 3 == 2), False), ['fin'])
    f.over(fin(lambda a, b: b >= a // 3 and b <= 6 - max(0, a - 4) - (a % 3 == 2), False), ['pelvic'])


SCALE['pike'] = 7
_z = lambda t: (t - 0.42) * 96
_AT = (0.24, 0.40, 0.56, 0.72, 0.86)
POSES['pike'] = [{'head': {'move': (0, 0, _z(0.24))}, 'jaw': {'rot': (16, 0, 0)}, **{f'seg{k}': {'move': (0, 0, _z(t))} for k, t in enumerate(_AT)}, 'tail': {'move': (0, 0, _z(1.0))}}]
