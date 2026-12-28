"""«Under the bed»: the two beasts of the later nights, the moth out of the wardrobe and the hamster, as the game itself would draw them: a dozen boxes, four or
five tones to a coat, one eye on each side. Told as in bed_mobs.py, which writes their forms and paints their skins."""
import math
from bed_form import *
from bed_form import _hash
from form import Stuff

SIDES = (('l', 1), ('r', -1))
K = lambda s, n: ({} if s > 0 else {'like': n, 'mirror': True})
Q = lambda s: '' if s > 0 else '_'
T = lambda *a: [rgb(c) for c in a]


def drawn_(rows, inks, faces=('front',)):
    """Drawn pixel by pixel; a dot is left as it is."""
    return lambda t: inks.get(rows[t.fy][t.fx]) if t.face in faces else None


# ================================================================== the moth
FLUFF = T('2c211b', '43332a', '5e4a3c', '7b6452', '977f69', 'b39c82', 'cdb99c', 'e3d4b8', 'f6ecd6')
AMBER = T('6d3b16', '985524', 'c27a35', 'e0a055')
NIGHT = T('07060d', '1d1840', '3a2f7a', '6a5ac8')
GEM = T('160f33', '2a2060', '43379a', '6656c4', '9384ea', 'e6e0ff')

m = Model('moth', 128, 128)
m.part('body', None, (0, 13, 0))
m.box('body', 'thorax', (-5, -5, -6), (10, 9, 11))
m.box('body', 'ruff', (-6, -6, -8), (12, 11, 4))
# the collar: long pale hair, that stands away from its shoulders
m.part('mane_t', 'body', (0, -5.5, -8), (18, 0, 0)); m.box('mane_t', 'mane_t', (-6, 0, 0), (12, 0, 9))
m.part('mane_b', 'body', (0, 4.5, -8), (-20, 0, 0)); m.box('mane_b', 'mane_b', (-6, 0, 0), (12, 0, 8))
for side, s in SIDES:
    m.part('mane_' + side, 'body', (5.5 * s, -0.5, -8), (0, 18 * s, 0))
    m.box('mane_' + side, 'mane' + Q(s), (0, -6, 0), (0, 11, 9), **({} if s > 0 else {'like': 'mane', 'mirror': True}))
m.part('head', 'body', (0, -1.5, -8))
m.box('head', 'skull', (-3, -3, -4), (6, 6, 5))
m.box('head', 'eye_l', (2, -2, -5), (2, 4, 4))
m.box('head', 'eye_r', (-4, -2, -5), (2, 4, 4))
m.part('tongue', 'head', (0, 2, -3.5), (18, 0, 0))
m.box('tongue', 'proboscis', (-0.5, 0, -0.5), (1, 5, 1))
for side, s in SIDES:
    m.part('horn_' + side, 'head', (1.5 * s, -3, -3.5), (-20, -34 * s, 34 * s))
    m.box('horn_' + side, 'feather' + Q(s), (-3.5, -9, 0), (7, 9, 0), **K(s, 'feather'))
    m.part('plume_' + side, 'horn_' + side, (0, -9, 0), (30, 0, 14 * s))
    m.box('plume_' + side, 'tip' + Q(s), (-3.5, -7, 0), (7, 7, 0), **K(s, 'tip'))
    m.part('jaw_' + side, 'head', (1.5 * s, 2, -4))
    m.box('jaw_' + side, 'fang' + Q(s), (-0.5, 0, -2), (1, 2, 3), **K(s, 'fang'))
m.part('tail', 'body', (0, -0.5, 4.5), (10, 0, 0))
m.box('tail', 'seg0', (-4, -4, 0), (8, 8, 6))
m.part('tail2', 'tail', (0, 0, 5.5), (12, 0, 0))
m.box('tail2', 'seg1', (-3, -3, 0), (6, 6, 6))
m.part('tail3', 'tail2', (0, 0, 5.5), (12, 0, 0))
m.box('tail3', 'seg2', (-2, -2, 0), (4, 4, 5))
for side, s in SIDES:
    m.part('wing_' + side, 'body', (4 * s, -4.5, -3))
    m.box('wing_' + side, 'fore' + Q(s), (0 if s > 0 else -26, 0, -9), (26, 0, 18), **K(s, 'fore'))
    m.part('hind_' + side, 'body', (4 * s, -4, 2.5))
    m.box('hind_' + side, 'hind' + Q(s), (0 if s > 0 else -18, 0, -5), (18, 0, 17), **K(s, 'hind'))
    for j, (z, a, b) in enumerate(((-4.5, -26, 34), (-1, 0, 40), (2.5, 28, 34))):
        m.part(f'leg{j}_{side}', 'body', (3.5 * s, 3, z), (a, 0, -b * s))
        m.box(f'leg{j}_{side}', f'thigh{j}{side}', (-0.5, 0, -0.5), (1, 5, 1), **({} if j == 0 and s > 0 else {'like': 'thigh0l'}))
        m.part(f'shin{j}_{side}', f'leg{j}_{side}', (0, 4.5, 0.04), (0, 0, (b + 16) * s))
        m.box(f'shin{j}_{side}', f'shin{j}{side}', (-0.5, 0, -0.5), (1, 5, 1), like='thigh0l')

# how far a wing goes at each step from its root: its front edge, its back edge
FORE = ((4, 9),) * 2 + ((3, 11),) * 3 + ((3, 13),) * 3 + ((2, 15),) * 4 + ((1, 17),) * 6 + ((1, 16),) * 3 + ((0, 14),) * 2 + ((1, 12),) * 2 + ((3, 9),)
HIND = ((3, 8),) * 2 + ((2, 11),) * 2 + ((1, 14),) * 3 + ((0, 16),) * 5 + ((1, 15),) * 3 + ((2, 13),) * 2 + ((5, 10),)


@m.body
def _(f, g, v):
    size = lambda n: f.boxes[n][2:5]
    hair = {'thorax': Locks('thorax', size('thorax'), 5, (2, 4), 9, dark=1.1, pale=0.7, tip=0.7, side=0.2, uneven=1.0, alike=0.25, lies='back', ragged=False), 'ruff': Locks('ruff', size('ruff'), 3, (2, 3), 9, dark=1.4, pale=1.6, tip=0.8, uneven=0.8, lies='back', ragged=False)}
    hair.update({n: Locks(n, size(n), 9, (2, 4), 9, dark=1.6, pale=1.6, tip=0.8, jag=1.5, uneven=2.0, lies='back') for n in ('mane_t', 'mane_b', 'mane')})
    hair.update({n: Locks(n, size(n), 6, (2, 4), 9, dark=1.9, pale=1.2, tip=0.8, side=0.2, jag=0.7, uneven=0.6, alike=0.2, lies='back', ragged=False) for n in ('seg0', 'seg1', 'seg2')})
    for n, c in hair.items():
        f.lay(n + '$', Stuff(FLUFF, round=0.35, contrast=0.55, grain=c, rise=0.06, shade=0.45, lift={'ruff': 0.12, 'mane_t': 0.10, 'mane_b': 0.08, 'mane': 0.12}.get(n, -0.08), solid=min(size(n)) > 0))
    f.lay(['skull', 'fang', 'proboscis', 'thigh'], Stuff(FLUFF, round=0.4, grain=(1.5, 0.12), rise=0.0, shade=0.45, lift=-0.06, seed=3))
    f.paint(tidy=False)
    ramp = lambda r, i: r[max(0, min(len(r) - 1, i))]
    for n, c in hair.items():
        f.over(c.cut, [n])
    # (what is within the collar lies in its shadow)
    again(f, ['mane_t', 'mane_b', 'mane'], FLUFF, lambda t, i: ramp(FLUFF, i - 4) if (t.part, t.face) in (('mane_t', 'bottom'), ('mane_b', 'top'), ('mane', 'right')) else None)
    # a dark stripe down its back, broken where one ring of hair lies over the next; and two spots on its shoulders
    again(f, ['thorax', 'seg0', 'seg1', 'seg2'], FLUFF, lambda t, i: ramp(FLUFF, i - 3) if t.face == 'top' and (abs(t.lx) < 1 and i < 7 or t.part == 'thorax' and 2 <= abs(t.lx) < 4 and 2 <= t.fy < 4) else None)
    f.over(drawn_(('.1111.', '2.11.2', '3.22.3', '4.33.4', '53..35', '.4554.'), dict(zip('12345', FLUFF[1:6]))), ['skull'])
    f.over(lambda t: FLUFF[(4, 2, 3, 2, 1)[min(4, t.fy)] + (1 if t.face in ('front', 'right') else 0)] if t.face not in ('top', 'bottom') else FLUFF[2], ['thigh0l'])

    def wing(t):
        """Scales in bands that wave from its front edge to its back one, veins that run out from its root, a pale fringe, and on it an eye that looks at whoever comes from behind."""
        shape, eye, k = (FORE, (15, 9), 1.0) if t.part == 'fore' else (HIND, (9, 8), 0.86)
        if t.face not in ('top', 'bottom'):
            return 'clear'
        x = int(abs(t.lx)); z = int(t.lz + (9 if t.part == 'fore' else 5))
        there = lambda a, b: 0 <= a < len(shape) and shape[a][0] <= b <= shape[a][1]
        if not there(x, z):
            return 'clear'
        under = t.face == 'bottom'
        dx, dz = x - eye[0], z - eye[1]
        r = math.hypot(dx, dz) / k
        if r < 5.2:
            c = (rgb('ffffff') if (dx, dz) == (-1, -1) and not under else NIGHT[0]) if r < 1.7 else (NIGHT[3 if dz > 0 else 2]) if r < 2.5 else FLUFF[7 if under else 8] if r < 3.4 else AMBER[2 if dz < 0 else 1] if r < 4.4 else FLUFF[1]
            return c
        rim = x and not all(there(x + a, z + b) for a, b in ((1, 0), (0, 1), (0, -1)))
        if rim and z > shape[x][0]:
            return FLUFF[8 if (x + z) % 2 else 6]
        # dark at the root and about the eye, light toward its end; two lines go across it
        n = len(shape)
        v = 1.8 + 4.6 * (x / (n - 1.0)) ** 0.8 - 1.7 * max(0.0, 1.0 - (r - 5.2) / 3.6)
        wave = x + (1 if z % 6 in (1, 2, 3) else 0)
        if wave == int(n * 0.24):
            v += 1.8
        elif wave == int(n * 0.86):
            v -= 2.2
        elif wave == int(n * 0.86) + 1:
            v += 1.0
        if (z - 8) * 5 % max(1, x) == 0 and x > 6:
            v -= 0.7                                                      # a vein
        v += (_hash(x // 2, z, 31) - 0.5) * 1.1
        if z == shape[x][0]:
            v = 2.0 if x % 4 else 3.0                                     # its front edge is stiff and dark
        return FLUFF[max(1, min(7, int(round(v)) - (1 if under else 0)))]
    f.over(wing, ['fore', 'hind'])

    def comb(t):
        if t.face not in ('front', 'back'):
            return 'clear'
        up, a = t.fh - 1 - t.fy, abs(t.fx - 3)
        if a == 0:
            return FLUFF[3 if up % 3 else 2]
        wide = 3 if t.part == 'feather' or up < 3 else 2 if up < 5 else 1
        return FLUFF[8 - a if t.face == 'front' else 7 - a] if a <= wide and (up + a) % 2 and (t.part == 'tip' or up > 1) else 'clear'
    f.over(comb, ['feather', 'tip'])
    # the light there is runs over its eyes, facet by facet; in the dark they give it back
    g.boxes = dict(f.boxes)

    def eye(t):
        c = 1 + (t.fx + t.fy) % 2 + (1 if t.fy < 2 else 0) if t.face != 'bottom' else 0
        if t.face == 'top':
            c = 3 + (t.fx + t.fy) % 2
        if t.face == 'front':
            c = {(0, 0): 4, (0, 1): 5, (1, 0): 3}.get((t.fx, t.fy), c)
        if t.face in ('left', 'right') and (t.fx, t.fy) in ((1, 0), (2, 1)):
            c = 4
        g.px[t.u, t.v] = tuple(int(q * (0.9 if c > 3 else 0.45)) for q in GEM[c][:3]) + (255,)
        return GEM[c]
    f.over(eye, ['eye_l', 'eye_r'])


SCALE['moth'] = 8
POSES['moth'] = [{'wing_l': {'rot': (0, 0, -24)}, 'wing_r': {'rot': (0, 0, 24)}, 'hind_l': {'rot': (0, 0, -12)}, 'hind_r': {'rot': (0, 0, 12)}},
                 {'wing_l': {'rot': (6, 58, 20)}, 'wing_r': {'rot': (6, -58, -20)}, 'hind_l': {'rot': (4, 40, 16)}, 'hind_r': {'rot': (4, -40, -16)}, 'tongue': {'rot': (-30, 0, 0)}}]


# ================================================================== the hamster
COAT = T('43240f', '633715', '844c1c', 'a36228', 'bd7a36', 'd29348', 'e5ad62', 'f2c785', 'fce1b0')
MILK = T('8d7660', 'ab957d', 'c6b299', 'dac9b1', 'e8dac5', 'f1e7d6', 'f8f2e6', 'fdfaf3', 'ffffff')
ROSE = T('8a4a54', 'ab666e', 'c9868a', 'e2a7a8', 'f3c9c6')

m = Model('hamster', 128, 128)
m.part('body', None, (0, 10, 2))
m.box('body', 'barrel', (-10, -11, -12), (20, 21, 25))
m.box('body', 'back', (-8, -13, -10), (16, 2, 21))
m.box('body', 'rump', (-11, -8, 0), (22, 17, 12))
m.part('stub', 'body', (0, 1, 13), (24, 0, 0))
m.box('stub', 'tail', (-1.5, -1.5, -0.5), (3, 3, 3))
m.part('head', 'body', (0, -4, -11))
m.box('head', 'skull', (-8, -7, -9), (16, 13, 11))
m.box('head', 'crown', (-6, -8, -7), (12, 1, 8))
m.box('head', 'muzzle', (-4, 0, -12), (8, 6, 3))
m.box('head', 'nose', (-1, -0.5, -12.5), (2, 2, 1))
m.part('teeth', 'head', (0, 5, -11.6))
m.box('teeth', 'incisor', (-1, 0, -0.5), (2, 3, 1))
for side, s in SIDES:
    m.part('cheek_' + side, 'head', (6.5 * s, 3, -5))
    m.box('cheek_' + side, 'cheek' + Q(s), (-3, -3, -3.5), (6, 7, 7), **K(s, 'cheek'))
    m.part('hairs_' + side, 'head', (4 * s, 2, -11), (0, 24 * s, 0))
    m.box('hairs_' + side, 'hairs' + Q(s), (0 if s > 0 else -7, -2, 0), (7, 5, 0), **K(s, 'hairs'))
    m.part('ear_' + side, 'head', (5.5 * s, -7, -2), (-8, 12 * s, 20 * s))
    m.box('ear_' + side, 'ear' + Q(s), (-2.5, -5, -0.5), (5, 6, 1), **K(s, 'ear'))
    m.part('arm_' + side, 'body', (6.5 * s, 7, -9))
    m.box('arm_' + side, 'arm' + Q(s), (-2, -2, -2.5), (4, 9, 5), **K(s, 'arm'))
    m.part('leg_' + side, 'body', (8.5 * s, 6, 7))
    m.box('leg_' + side, 'thigh' + Q(s), (-3, -5, -5), (6, 11, 9), **K(s, 'thigh'))
    m.box('leg_' + side, 'sole' + Q(s), (-2.5, 5, -7), (5, 3, 9), **K(s, 'sole'))


@m.body
def _(f, g, v):
    short = lambda n: Locks(n, f.boxes[n][2:5], 5, (3, 4), 9, dark=0.75, pale=0.45, tip=0.55, side=0.12, rise=0.0, uneven=1.2, jag=0.9, alike=0.35, ragged=False)
    for n in ('barrel', 'back', 'rump', 'skull', 'crown', 'cheek', 'muzzle', 'arm', 'thigh', 'sole'):
        # (round as he is: light on his back, dark where he comes near the ground)
        f.lay(n + '_?$', Stuff(COAT, round=0.55, contrast=0.95, grain=short(n), rise=0.10, shade=0.42, lift=0.05 if n not in ('cheek', 'muzzle', 'sole', 'arm') else 0.10))
    f.lay(['tail', 'nose', 'ear'], Stuff(ROSE, round=0.4, grain=None, rise=0.0, shade=0.30, lift=0.06))
    f.paint(tidy=False)
    line = {n: Locks('line' + n, f.boxes[n][2:5], 8, (3, 5), 9, uneven=1.1, jag=1.0) for n in ('barrel', 'rump', 'skull')}
    ramp = lambda r, i: r[max(0, min(len(r) - 1, i))]

    def stripe(t, i):
        x = abs(t.x)
        return ramp(COAT, i - 4) if x < 1 or x < 2 and _hash(int(math.floor(t.z)) // 2, int(t.x > 0), 81) > 0.45 else ramp(COAT, i - 1) if x < 3 and _hash(int(math.floor(t.z)), int(t.x > 0), 83) > 0.6 else None

    def coat(t, i):
        """Gold above and milk below: the gold ends in tufts, which lie over the milk and throw a little shadow on it; and a dark stripe goes along his back."""
        if t.face == 'bottom':
            return ramp(MILK, i + 1)
        if t.face == 'top':
            return stripe(t, i)
        c = t.fx + {'right': 0, 'front': t.fw, 'left': 60, 'back': 90}[t.face]
        k = line[t.part].row(0)[c % line[t.part].round]
        end = {'barrel': 14.0, 'rump': 14.5, 'skull': 10.0}[t.part] + k[3]
        if t.y > end:
            return ramp(MILK, i - 2 if t.y - end < 1.0 else i)
        if t.y > end - 1.0:
            return ramp(COAT, i + 1)
        if t.face == 'back' and abs(t.x) < 1 and t.fy < 5:
            return ramp(COAT, i - 3)
        return None
    again(f, ['barrel', 'rump', 'skull'], COAT, coat)
    again(f, ['back', 'crown'], COAT, lambda t, i: stripe(t, i) if t.face == 'top' else ramp(COAT, i - 4) if t.face == 'back' and abs(t.x) < 1 else None)
    again(f, ['cheek', 'muzzle', 'arm', 'thigh', 'sole'], COAT, lambda t, i: ramp(MILK, i))
    again(f, ['thigh'], MILK, lambda t, i: ramp(COAT, i - 1) if t.fy < 2 + (t.fx % 3 == 1) and t.face != 'bottom' else None)

    # a pale blaze up his forehead; his eyes, one on each side of it, each with a light in the same corner; a dark line under each, where the tears run
    def face(t):
        if t.face != 'front':
            return None
        p = f.px[t.u, t.v]
        for x in (1, 11):
            if x <= t.fx < x + 4 and 3 <= t.fy < 7:
                c = ('.kk.', 'kWkk', 'kwnk', '.bb.')[t.fy - 3][t.fx - x]
                return COAT[3] if c == '.' else rgb({'k': '120b10', 'W': 'ffffff', 'w': 'b9b0c0', 'n': '2e1e24', 'b': '543628'}[c])
            if x <= t.fx < x + 4 and t.fy == 2:
                return COAT[7]
        if (7 <= t.fx <= 8 or 6 <= t.fx <= 9 and t.fy > 4) and t.fy >= 1:
            return MILK[max(3, min(8, 7 - t.fy // 3 - (1 if t.fx > 7 else 0)))]
    f.over(face, ['skull'])
    f.over(lambda t: ROSE[(4, 3, 3, 1)[t.fx + 2 * t.fy] if t.face == 'front' else 4 if t.face == 'top' else 2], ['nose'])
    # (no smile: one stroke under his nose, and his teeth)
    f.over(drawn_(('........', '........', '...22...', '........', '........', '........'), {'2': rgb('a98578')}), ['muzzle'])
    f.over(lambda t: MILK[7 if t.fy else 5] if t.face in ('front', 'back') and (t.fy == 1 and t.fx < 6 or t.fy == 3) else 'clear', ['hairs'])
    # his toes, four and three
    f.over(lambda t: ROSE[(3 if t.fx % 2 else 2) - (1 if t.face == 'bottom' else 0)] if t.face == 'front' and t.fy == t.fh - 1 or t.face == 'bottom' and t.fy < 2 else None, ['arm', 'sole'])
    f.over(lambda t: (ROSE[(0, 2, 3, 3, 2, 1)[t.fy]] if 1 <= t.fx <= 3 and t.fy >= 1 else 'clear' if (t.fx, t.fy) in ((0, 0), (4, 0)) else COAT[(5, 6, 6, 5, 4)[t.fx] - t.fy // 3]) if t.face == 'front'
           else ('clear' if t.face == 'back' and (t.fx, t.fy) in ((0, 0), (4, 0)) else COAT[3 - t.fy // 3 + (1 if t.fx in (0, 4) else 0)]) if t.face in ('back',) else COAT[4 if t.face == 'top' else 3], ['ear'])
    f.over(lambda t: rgb(('f6e6b4', 'dcc07a', 'b8965a')[min(2, t.fx + (1 if t.fy == 2 else 0))]), ['incisor'])


SCALE['hamster'] = 7
POSES['hamster'] = [{}, {'head': {'rot': (-10, 18, 6)}, 'cheek_l': {'scale': (1.5, 1.35, 1.4)}, 'cheek_r': {'scale': (1.5, 1.35, 1.4)}, 'arm_l': {'rot': (-40, 0, 0)}, 'leg_r': {'rot': (24, 0, 0)}}]
