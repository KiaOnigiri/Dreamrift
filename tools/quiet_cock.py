"""«The quiet hour»: the First Cockerel. He is a cock as the hens of the game would have him, and twice as large in the grain, as the Wither is: the end of the night himself, dark as it
and with a few stars on him, his neck the dawn, and in his throat the sun he has swallowed. Told as the others are (bed_form.py); quiet_mobs.py writes his form and his skin along with theirs."""
from bed_form import SCALE, POSES
from skin import Skin
from quiet_skin import Mob, pal, clump, flat, art, both, cut, dots, SIDES, ROUND, CLEAR

NIGHT = pal('10132a', '181d3d', '222a55', '2e3a70', '3d4d8c')
GOLD = pal('8c3d1c', 'b9591f', 'dc8427', 'f2ac3c', 'fbd267')
COMB = pal('7d1518', 'a81f1d', 'd23325', 'ee5a3f')
HORN = pal('8a5a20', 'b98230', 'd9ab4a', 'f0d07a')
TEAL = pal('0c2230', '123845', '1b545a', '2b7a70', '4aa286')
WOOL = pal('b9b9c0', 'd2d2d8', 'e8e8ec', 'fafafa')
INK, STAR, FAINT = pal('08070c', 'e6ecff', '8f9ed8')

m = Mob('cockerel', 128, 64, scale=2)
m.part('hips', None, (0, 13, 1))
m.part('body', 'hips', (0, -4, 0), (-12, 0, 0))
m.box('body', 'body', (-4, -4, -6), (8, 8, 12))
# the neck, in two lengths: it is what he crows with
m.part('neck_a', 'body', (0, -3, -4), (14, 0, 0))
m.box('neck_a', 'neck_a', (-3.5, -6, -3.5), (7, 8, 7))
m.part('neck_b', 'neck_a', (0, -5, 0), (-6, 0, 0))
m.box('neck_b', 'neck_b', (-2.5, -6, -2.5), (5, 6, 5))
m.part('head', 'neck_b', (0, -5, 0), (4, 0, 0))
m.box('head', 'head', (-2, -5, -3), (4, 5, 5))
# (low in his face, as those of the hens are: over it there is room for his eyes)
m.part('beak_up', 'head', (0, -1, -3))
m.box('beak_up', 'beak', (-2, -2, -3), (4, 2, 3), grow=-0.03)
m.part('beak_low', 'head', (0, -1, -3))
m.box('beak_low', 'jaw', (-2, 0, -3), (4, 1, 3), grow=-0.03)
m.part('sun', 'head', (0, -1, -4))
m.box('sun', 'sun', (-1, -1, -1), (2, 2, 2))
m.part('comb', 'head', (0, -5, -1))
m.box('comb', 'comb', (-1, -1, -3), (2, 2, 6), grow=-0.03)
for k, (z, h, d) in enumerate(((-3, 1, 1), (-1, 3, 2), (2, 2, 1))):
    m.box('comb', f'point{k}', (-1, -1 - h, z), (2, h, d))
m.part('wattle', 'head', (0, 0, -3))
m.box('wattle', 'wattle', (-1, 0, -1), (2, 3, 1))
for s_, side in ((1, 'l'), (-1, 'r')):
    first = s_ == 1
    def bar(part, name, at, size, grow=0.0):
        if first: m.box(part, name, at, size, grow=grow)
        else: m.box(part, name + '_', (-at[0] - size[0], at[1], at[2]), size, like=name, mirror=True, grow=grow)
    # a wing is an arm and a hand; shut, the arm hangs down his side and the hand is folded back along it, a hair thinner than that: in one plane the two would flicker (grow, here and below)
    m.part(f'wing_{side}', 'body', (4 * s_, -3, -3), (0, 0, 84 * s_))
    bar(f'wing_{side}', 'arm', (0, -1, -2), (7, 1, 9))
    m.part(f'hand_{side}', f'wing_{side}', (7 * s_, 0, 0), (0, -97 * s_, 0))
    bar(f'hand_{side}', 'hand', (0, -1, -2), (9, 1, 7), -0.04)
    m.part(f'thigh_{side}', 'hips', (2.5 * s_, 0, 0))
    bar(f'thigh_{side}', 'thigh', (-1.5, -1, -2), (3, 5, 4), -0.03)
    m.part(f'shank_{side}', f'thigh_{side}', (0, 4, 0))
    bar(f'shank_{side}', 'shank', (-1, 0, -1), (2, 7, 2))
    m.part(f'foot_{side}', f'shank_{side}', (0, 7, 0))
    bar(f'foot_{side}', 'foot', (-2, -1, -4), (4, 1, 6))
# the tail: three sickles that go up and fall over, each of three lengths
m.part('tail', 'body', (0, -3, 6), (12, 0, 0))
m.box('tail', 'root', (-2, -1, -2), (4, 5, 4))
for k, (yaw, pitch, x) in enumerate(((0, 78, 0), (-21, 54, -1.5), (21, 54, 1.5))):
    m.part(f'sickle{k}', 'tail', (x, 0, 1), (pitch, yaw, 0))
    m.part(f'sickle{k}b', f'sickle{k}', (0, 0, 9), (-50, 0, 0))
    m.part(f'sickle{k}c', f'sickle{k}b', (0, 0, 6), (-52, 0, 0))
    for q, long, high in (('', 10, 3), ('b', 7, 3), ('c', 5, 2)):
        thin = {'': 0.0, 'b': -0.03, 'c': -0.06}[q]
        if k == 0: m.box(f'sickle0{q}', f'sickle{q}', (-1, -1, 0), (2, high, long), grow=thin)
        else: m.box(f'sickle{k}{q}', f'sickle{k}{q}', (-1, -1, 0), (2, high, long), like=f'sickle{q}', grow=thin)
# what one throws over his head
m.part('cloth', 'head', (0, -8, -1))
m.box('cloth', 'cloth', (-3, 0, -5.5), (6, 8, 9))

@m.paint
def _(s, v):
    clump(s, 'body', NIGHT, 2.0, amp=0.8, cell=3.2, seed=11, run=lambda u, w: 0.9 - 1.8 * w)
    clump(s, 'neck_a', GOLD, 2.0, amp=0.7, cell=2.6, seed=15, run=lambda u, w: 1.0 - 2.4 * w, light={'top': 0.2, 'bottom': -2})
    clump(s, 'neck_b', GOLD, 3.0, amp=0.7, cell=2.4, seed=16, run=lambda u, w: 0.6 - 1.4 * w, light={'top': 0})
    clump(s, 'head', GOLD, 3.0, amp=0.6, cell=2.4, seed=18, run=lambda u, w: 0.5 - 0.9 * w)
    # his face is bare and red, and his eyes are in the front of it, one on each side
    both(s, 'head', ['...rr', '..rrr', '..rrr', '...r.'], {'r': COMB[1]})
    art(s, 'head', 'front', ['krrk', 'krrk', 'rrrr'], {'r': COMB[1], 'k': INK})
    # his beak is as broad as his head, as theirs are
    clump(s, 'beak', HORN, 1.8, amp=0.3, cell=2.0, seed=21, light={'bottom': -1.0, 'back': 0})
    art(s, 'beak', 'front', ['....', 'dddd'], {'d': HORN[1]}); art(s, 'beak', 'top', ['d..d'], {'d': HORN[0]}, at=(0, 1))
    clump(s, 'jaw', HORN, 0.6, amp=0.2, cell=2.0, seed=22, light={'top': 0})
    for n, b in (('comb', 1.4), ('point0', 2.0), ('point1', 2.2), ('point2', 2.0)):
        clump(s, n, COMB, b, amp=0.5, cell=2.0, seed=23, run=lambda u, w: 0.5 - 0.8 * w)
    clump(s, 'wattle', COMB, 1.6, amp=0.4, cell=2.0, seed=24, run=lambda u, w: 0.6 - 0.9 * w)
    # his wings: the last of the night, and it is getting light along their edge
    for n, b, k in (('arm', 2.0, 41), ('hand', 1.7, 42)):
        clump(s, n, NIGHT, b, amp=0.8, cell=3.0, seed=k, light={'top': 0, 'bottom': -0.4})
    clump(s, 'thigh', NIGHT, 1.6, amp=0.6, cell=2.4, seed=51, run=lambda u, w: 0.6 - 1.2 * w)
    clump(s, 'shank', HORN, 2.0, amp=0.5, cell=1.8, seed=52, run=lambda u, w: 0.4 - 0.8 * w)
    clump(s, 'foot', HORN, 1.8, amp=0.3, cell=2.0, seed=53, light={'top': 0.2})
    art(s, 'foot', 'top', ['    ', '.tt.', '....', '....', 't..t', 't..t'], {'t': HORN[1]})
    clump(s, 'root', TEAL, 1.4, amp=0.7, cell=2.4, seed=60)
    clump(s, 'sickle', TEAL, 1.9, amp=0.6, cell=2.6, seed=61)
    clump(s, 'sickleb', TEAL, 2.4, amp=0.6, cell=2.4, seed=62)
    clump(s, 'sicklec', TEAL, 2.9, amp=0.6, cell=2.4, seed=63)
    # a few stars
    dots(s, 'body', {'left': [(2, 2), (7, 4), (10, 2)], 'right': [(1, 2), (5, 3), (9, 5)], 'top': [(2, 9), (5, 7)], 'back': [(5, 3)], 'front': [(1, 6), (6, 5)]}, STAR)
    dots(s, 'body', {'left': [(4, 5), (9, 6)], 'right': [(3, 5), (7, 1)], 'top': [(6, 10), (1, 6)]}, FAINT)
    dots(s, 'arm', {'top': [(1, 7), (4, 3), (5, 6)], 'bottom': [(2, 2), (5, 5)]}, STAR); dots(s, 'arm', {'top': [(3, 5)], 'bottom': [(4, 1)]}, FAINT)
    dots(s, 'hand', {'top': [(2, 1), (6, 4)], 'bottom': [(3, 4), (7, 1)]}, STAR); dots(s, 'hand', {'top': [(4, 5), (8, 2)]}, FAINT)
    flat(s, 'sun', GOLD[4])
    clump(s, 'cloth', WOOL, 2.0, amp=0.6, cell=3.0, seed=71, run=lambda u, w: 0.4 - 0.8 * w)


def glow(sk):
    """What shines in him: a sun of a few texels, down in his crop, in his throat or in his beak. Which of them, and how much, says the game."""
    g = Skin(sk.w, sk.h); g.boxes = dict(sk.boxes)
    key = dict(zip('ox', pal('ffb43c', 'fff2b4')))
    art(g, 'neck_a', 'front', ['..o..', '.oxo.', 'oxxxo', '.oxo.', '..o..'], key, at=(1, 2))
    art(g, 'neck_b', 'front', ['.o.', 'oxo', '.o.'], key, at=(1, 3))
    flat(g, 'sun', key['x'])
    return g


m.glow = glow
OPEN = {f'{p}_{q}': r for q, s_ in (('l', 1), ('r', -1)) for p, r in (('wing', {'rot': (0, -8 * s_, -112 * s_)}), ('hand', {'rot': (0, 92 * s_, 0)}))}
SCALE['cockerel'] = 7
POSES['cockerel'] = [dict({'cloth': {'show': False}, 'sun': {'show': False}}),
    dict({'cloth': {'show': False}, 'beak_up': {'rot': (-14, 0, 0)}, 'beak_low': {'rot': (34, 0, 0)}, 'neck_a': {'rot': (-12, 0, 0)}, 'neck_b': {'rot': (-6, 0, 0)}, 'head': {'rot': (-10, 0, 0)}}, **OPEN)]
