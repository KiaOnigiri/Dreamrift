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
