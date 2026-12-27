"""«Under the bed»: the two beasts of the later nights, the moth out of the wardrobe and the hamster, as the game itself would draw them: a dozen boxes, four or
five tones to a coat, one eye on each side. Told as in bed_mobs.py, which writes their forms and paints their skins."""
import math
from bed_form import *
from bed_form import _hash

SIDES = (('l', 1), ('r', -1))
K = lambda s, n: ({} if s > 0 else {'like': n, 'mirror': True})
Q = lambda s: '' if s > 0 else '_'
T = lambda *a: [rgb(c) for c in a]

# ================================================================== the moth
FLUFF = T('473c30', '665746', '857560', 'a7967c', 'c9ba9e', 'e4d9c2')
AMBER = T('8a5526', 'b9793a')
NIGHT = T('09080f', '2f2650')
GEM = T('231a4a', '3f3186', '6656c4', 'd9d2ff')

m = Model('moth', 128, 128)
m.part('body', None, (0, 13, 0))
m.box('body', 'thorax', (-5, -5, -6), (10, 9, 11))
m.box('body', 'ruff', (-6, -6, -8), (12, 11, 4))
m.part('head', 'body', (0, -1.5, -8))
m.box('head', 'skull', (-3, -3, -4), (6, 6, 5))
m.box('head', 'eye_l', (2, -2, -5), (2, 4, 4))
m.box('head', 'eye_r', (-4, -2, -5), (2, 4, 4), like='eye_l', mirror=True)
m.part('tongue', 'head', (0, 2, -3.5), (18, 0, 0))
m.box('tongue', 'proboscis', (-0.5, 0, -0.5), (1, 5, 1))
for side, s in SIDES:
    m.part('horn_' + side, 'head', (1.5 * s, -3, -3.5), (-20, -34 * s, 34 * s))
    m.box('horn_' + side, 'feather' + Q(s), (-2.5, -9, 0), (5, 9, 0), **K(s, 'feather'))
    m.part('plume_' + side, 'horn_' + side, (0, -9, 0), (30, 0, 14 * s))
    m.box('plume_' + side, 'tip' + Q(s), (-2.5, -7, 0), (5, 7, 0), **K(s, 'tip'))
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
        m.part(f'shin{j}_{side}', f'leg{j}_{side}', (0, 4.5, 0), (0, 0, (b + 16) * s))
        m.box(f'shin{j}_{side}', f'shin{j}{side}', (-0.5, 0, -0.5), (1, 5, 1), like='thigh0l')

# how far a wing goes at each step from its root: its front edge, its back edge
FORE = ((4, 9),) * 2 + ((3, 11),) * 3 + ((3, 13),) * 3 + ((2, 15),) * 4 + ((1, 17),) * 6 + ((1, 16),) * 3 + ((0, 14),) * 2 + ((1, 12),) * 2 + ((3, 9),)
HIND = ((3, 8),) * 2 + ((2, 11),) * 2 + ((1, 14),) * 3 + ((0, 16),) * 5 + ((1, 15),) * 3 + ((2, 13),) * 2 + ((5, 10),)


@m.body
def _(f, g, v):
    for n, base in (('thorax', 2), ('skull', 2), ('seg0', 2), ('seg1', 2), ('seg2', 2)):
        f.over(pelt(n, FLUFF, base), [n])
    f.over(lambda t: FLUFF[(5 if t.face == 'top' else 4) - (1 if _hash(t.fx + AROUND.get(t.face, 400), t.fy // 3, 23) > 0.62 else 0) - (1 if t.face == 'bottom' else 0)], ['ruff'])

    def ring(t):
        # each ring of its tail is pale at the edge where the hair ends
        k = {'left': t.fw - 1 - t.fx, 'right': t.fx, 'top': t.fy, 'bottom': t.fy}.get(t.face)
        return None if k is None or k > 1 else FLUFF[4 if k == 0 else 3]
    f.over(ring, ['seg0', 'seg1', 'seg2'])
    f.over(lambda t: FLUFF[1 if t.fy % 4 else 0], ['thigh0l', 'proboscis', 'fang'])

    def wing(t):
        shape, eye, r = (FORE, (15, 9), 3) if t.part == 'fore' else (HIND, (9, 8), 3)
        if t.face not in ('top', 'bottom'):
            return 'clear'
        x = int(abs(t.lx)); z = int(t.lz + (9 if t.part == 'fore' else 5))
        there = lambda a, b: 0 <= a < len(shape) and shape[a][0] <= b <= shape[a][1]
        if not there(x, z):
            return 'clear'
        dx, dz = abs(x - eye[0]), abs(z - eye[1])
        ball = lambda q: max(dx, dz) <= q and dx + dz < 2 * q
        if ball(1):
            return NIGHT[1] if (x - eye[0], z - eye[1]) == (0, -1) else NIGHT[0]
        if ball(2):
            return AMBER[1 if t.face == 'top' else 0]
        if ball(3):
            return FLUFF[0]
        if x and not all(there(x + a, z + b) for a, b in ((1, 0), (0, 1), (0, -1))):
            return FLUFF[4 if (x + z) % 3 else 3]                        # a pale fringe
        tone_ = 1 if x < 3 or (x + z // 5) % 9 in (6, 7) else 3 if _hash(x // 2, z, 31) > 0.88 else 2
        return FLUFF[max(0, tone_ - (1 if t.face == 'bottom' else 0))]
    f.over(wing, ['fore', 'hind'])

    def comb(t):
        if t.face not in ('front', 'back'):
            return 'clear'
        up = t.fh - 1 - t.fy
        if t.fx == 2:
            return FLUFF[1]
        wide = 2 if t.part == 'feather' or up < 3 else 1
        return FLUFF[3] if abs(t.fx - 2) <= wide and up % 2 and (t.part == 'tip' or up > 1) else 'clear'
    f.over(comb, ['feather', 'tip'])
    # the light there is runs over its eyes; in the dark they give it back
    g.boxes = dict(f.boxes)

    def eye(t):
        c = 3 if t.face == 'front' and t.fx == 0 and t.fy == 1 else 2 if t.face in ('front', 'left') and t.fy < 2 else 1 if t.face != 'bottom' else 0
        g.px[t.u, t.v] = tuple(int(q * (0.9 if c == 3 else 0.45)) for q in GEM[c][:3]) + (255,)
        return GEM[c]
    f.over(eye, ['eye_l'])


SCALE['moth'] = 8
POSES['moth'] = [{'wing_l': {'rot': (0, 0, -24)}, 'wing_r': {'rot': (0, 0, 24)}, 'hind_l': {'rot': (0, 0, -12)}, 'hind_r': {'rot': (0, 0, 12)}},
                 {'wing_l': {'rot': (6, 58, 20)}, 'wing_r': {'rot': (6, -58, -20)}, 'hind_l': {'rot': (4, 40, 16)}, 'hind_r': {'rot': (4, -40, -16)}, 'tongue': {'rot': (-30, 0, 0)}}]


# ================================================================== the hamster
GOLD_ = T('6b4220', '8a582a', 'a86f37', 'bb8245', 'd09a5a')
MILK = T('b9aa8f', 'd3c6ac', 'e4d9c2', 'f1e9d8')
ROSE = T('a8636a', 'd08c8e', 'e8b0ac')

m = Model('hamster', 128, 128)
m.part('body', None, (0, 10, 2))
m.box('body', 'barrel', (-10, -12, -12), (20, 22, 25))
m.box('body', 'rump', (-11, -8, 0), (22, 17, 12))
m.part('stub', 'body', (0, 1, 13), (24, 0, 0))
m.box('stub', 'tail', (-1.5, -1.5, -0.5), (3, 3, 3))
m.part('head', 'body', (0, -4, -11))
m.box('head', 'skull', (-8, -7, -9), (16, 13, 11))
m.box('head', 'muzzle', (-4, 0, -12), (8, 6, 3))
m.part('teeth', 'head', (0, 5, -11.5))
m.box('teeth', 'incisor', (-1, 0, -0.5), (2, 3, 1))
for side, s in SIDES:
    m.part('cheek_' + side, 'head', (6.5 * s, 3, -5))
    m.box('cheek_' + side, 'cheek' + Q(s), (-3, -3, -3.5), (6, 7, 7), **K(s, 'cheek'))
    m.part('ear_' + side, 'head', (5.5 * s, -7, -2), (-8, 12 * s, 20 * s))
    m.box('ear_' + side, 'ear' + Q(s), (-2.5, -5, -0.5), (5, 5, 1), **K(s, 'ear'))
    m.part('arm_' + side, 'body', (6.5 * s, 7, -9))
    m.box('arm_' + side, 'arm' + Q(s), (-2, -2, -2.5), (4, 9, 5), **K(s, 'arm'))
    m.part('leg_' + side, 'body', (8 * s, 6, 7))
    m.box('leg_' + side, 'thigh' + Q(s), (-3, -5, -5), (6, 11, 9), **K(s, 'thigh'))
    m.box('leg_' + side, 'sole' + Q(s), (-2.5, 5, -7), (5, 3, 9), **K(s, 'sole'))


@m.body
def _(f, g, v):
    def coat(name, line, stripe=False):
        """Gold above and milk below, with a wavy line between them, which lies at the same height on every box; a dark stripe along the back."""
        gold, milk = pelt(name, GOLD_, 2), pelt(name + 'm', MILK, 2, 0.08)

        def p(t):
            if t.face == 'bottom':
                return milk(t)
            if t.face == 'top':
                return GOLD_[0 if stripe and abs(t.lx) < 1 else 1] if stripe and abs(t.lx) < 2 else gold(t)
            c = t.fx + AROUND[t.face]
            low = line + (1 if _hash(c // 3, 1, 71) > 0.5 else 0) - (1 if _hash(c // 2, 2, 73) > 0.6 else 0)
            if t.fy >= low:
                return milk(t)
            return GOLD_[1] if t.fy == low - 1 and _hash(c, 3, 75) > 0.4 else GOLD_[0 if t.fx in (t.fw // 2 - 1, t.fw // 2) and t.fy < 4 else 2] if stripe and t.face == 'back' and t.fy < 4 else gold(t)
        return p
    f.over(coat('barrel', 13, True), ['barrel']); f.over(coat('rump', 9), ['rump']); f.over(coat('skull', 8, True), ['skull'])
    f.over(coat('thigh', 6), ['thigh']); f.over(coat('arm', 5), ['arm'])
    for n in ('muzzle', 'cheek'):
        f.over(pelt(n, MILK, 2, 0.08), [n])
    f.over(lambda t: MILK[1 if t.face != 'top' else 2], ['sole'])
    f.over(lambda t: ROSE[1 if t.face != 'bottom' else 0], ['tail'])
    # its toes, four and three; its ears are rosy within
    f.over(lambda t: ROSE[1 if t.fx % 2 else 0] if t.face == 'front' and t.fy == t.fh - 1 else None, ['arm', 'sole'])
    f.over(lambda t: ROSE[1 if t.fy < 3 else 0] if t.face == 'front' and 1 <= t.fx <= 3 and t.fy >= 1 else GOLD_[1] if t.face != 'front' else GOLD_[2], ['ear'])

    def face(t):
        if t.face != 'front':
            return None
        if t.part == 'muzzle':
            return ROSE[2 if t.fy == 0 else 1] if t.fx in (3, 4) and t.fy < 2 else MILK[0] if t.fx in (3, 4) and t.fy == 2 or t.fy == 3 and t.fx in (2, 5) or (t.fx, t.fy) in ((1, 1), (6, 1)) else None
        # one eye on each side, before, and nowhere else: black, with one white spot
        for x in (2, 11):
            if x <= t.fx < x + 3 and 3 <= t.fy < 7:
                return rgb('ffffff') if (t.fx - x, t.fy) == (0, 3) else rgb('160d12') if t.fy < 6 else rgb('38221f')
        return MILK[2] if t.fx in (7, 8) and 2 <= t.fy else None         # a pale blaze between them
    f.over(face, ['skull', 'muzzle'])
    f.over(lambda t: rgb('e9cf86') if t.fx == 0 else rgb('d3b261'), ['incisor'])


SCALE['hamster'] = 7
POSES['hamster'] = [{}, {'head': {'rot': (-10, 18, 6)}, 'cheek_l': {'scale': (1.5, 1.35, 1.4)}, 'cheek_r': {'scale': (1.5, 1.35, 1.4)}, 'arm_l': {'rot': (-40, 0, 0)}, 'leg_r': {'rot': (24, 0, 0)}}]
