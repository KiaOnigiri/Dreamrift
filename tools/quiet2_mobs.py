"""«The quiet hour», the second part: the plush giant, who stands guard; a heart that sleeps. Told as the others are (bed_form.py); quiet_mobs.py writes the forms and the skins along with theirs."""
from bed_form import SCALE, POSES
from px import rgb
from skin import Skin
from quiet_skin import Mob, pal, clump, flat, art, both, dots, SIDES, ROUND, CLEAR

INK = rgb('0b0a12')

# ================================================================== the plush giant
# a golem, as somebody has sewn him who was fond of him: wool stuffed with wool, and where it has worn through there is a patch. He has the brow of the golems, and their nose, and somebody has sewn a poppy on him
WOOL = pal('8f8576', 'a59b89', 'bab09d', 'cec6b4', 'dfd9ca')
THREAD = rgb('4d4237')
RED = pal('8f332f', 'ad473f', 'c9685c')
BLUE = pal('34466f', '435a8a', '5673a6')
MUSTARD = pal('a57a26', 'c4983a', 'd9b45c')
YARN = pal('46612f', '5f7f40', '7a9c55')
FELT = pal('b07a63', 'c79580', 'dab09c')
BROW = pal('4a3527', '5f4736')
m = Mob('plush', 128, 128)
m.part('hips', None, (0, 14, 0))
m.part('body', 'hips', (0, 0, 0))
m.box('body', 'body', (-8.5, -13, -5.5), (17, 13, 11))
m.part('head', 'body', (0, -13, -1))
m.box('head', 'head', (-5.5, -10, -5), (11, 10, 9))
m.box('head', 'nose', (-1.5, -5, -8), (3, 5, 3))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'arm_{side}', 'body', (11 * s_, -11, 0), (0, 0, 0))
    m.box(f'arm_{side}', f'arm_{side}', (-2.5, -2, -3), (5, 18, 6))
    m.part(f'leg_{side}', 'hips', (4.5 * s_, 0, 0))
    m.box(f'leg_{side}', f'leg_{side}', (-3.5, 0, -3.5), (7, 10, 7))


def _patch(s, name, face, at, wide, high, tones, plaid=False):
    """A piece of something else, sewn on with large stitches."""
    x0, y0 = at
    for y in range(high):
        for x in range(wide):
            t = 1 + ((1 if x % 3 == 1 else 0) - (1 if y % 3 == 1 else 0) if plaid else (1 if (x + y * 2) % 7 == 0 else 0) - (1 if y == high - 1 else 0))
            s.put(name, face, x0 + x, y0 + y, tones[max(0, min(len(tones) - 1, t))])
    for x in range(-1, wide + 1):
        if x % 2 == 0: s.put(name, face, x0 + x, y0 - 1, THREAD); s.put(name, face, x0 + x, y0 + high, THREAD)
    for y in range(high):
        if y % 2 == 1: s.put(name, face, x0 - 1, y0 + y, THREAD); s.put(name, face, x0 + wide, y0 + y, THREAD)


@m.paint
def _(s, v):
    for k, (n, b) in enumerate((('body', 2.4), ('head', 2.7), ('arm_l', 2.4), ('arm_r', 2.3), ('leg_l', 2.0), ('leg_r', 2.1))):
        clump(s, n, WOOL, b, amp=0.8, cell=3.4, seed=300 + k, run=(lambda u, w: 0.5 - 0.9 * w) if n != 'head' else None)
    clump(s, 'nose', FELT, 1.1, amp=0.4, cell=2.4, seed=310)
    # his seams: one down the middle of him, before and behind, one round each arm and leg
    for f in ('front', 'back'):
        for y in range(13):
            if y % 3 != 2: s.put('body', f, 8, y, THREAD if y % 3 == 0 else WOOL[1])
    for n, y in (('arm_l', 13), ('arm_r', 13), ('leg_l', 7), ('leg_r', 7)):
        for f in ROUND:
            for x in range(s.faces(n)[f][2]):
                if s.strip_x(n, f, x) % 2 == 0: s.put(n, f, x, y, THREAD)
    # the face: a brow in one piece, two buttons, and a mouth of five stitches
    for x in range(1, 10): s.put('head', 'front', x, 3, BROW[1 if x % 4 else 0])
    art(s, 'head', 'front', ['kk.....kk', 'kk.....kk'], {'k': INK}, at=(1, 4))
    art(s, 'head', 'front', ['t.t.t.t'], {'t': THREAD}, at=(2, 8))
    # what he has been mended with
    _patch(s, 'body', 'front', (2, 7), 5, 4, RED, plaid=True)
    _patch(s, 'arm_l', 'left', (1, 4), 4, 4, BLUE)
    _patch(s, 'leg_r', 'front', (1, 2), 4, 3, MUSTARD)
    _patch(s, 'head', 'left', (3, 2), 4, 3, BLUE, plaid=True)
    _patch(s, 'body', 'back', (10, 3), 5, 5, MUSTARD, plaid=True)
    # the vines the others have; his are of yarn
    art(s, 'body', 'front', ['g..', 'gG.', '.g.', '.gG', '..g', '.Gg', '.g.', '.g.'], {'g': YARN[1], 'G': YARN[2]}, at=(13, 0))
    art(s, 'arm_r', 'right', ['.g..', '.gG.', '..g.', '.Gg.', '.g..', 'Gg..', '.g..'], {'g': YARN[1], 'G': YARN[2]}, at=(1, 0))
    art(s, 'body', 'left', ['..g.', '.Gg.', '.g..', '.gG.', '..g.'], {'g': YARN[0], 'G': YARN[1]}, at=(4, 0))
    # and a poppy, sewn on where his heart would be
    art(s, 'body', 'front', ['.r.', 'rkr', '.r.', '.g.'], {'r': RED[2], 'k': INK, 'g': YARN[1]}, at=(10, 3))


SCALE['plush'] = 8
_seated = {'hips': {'move': (0, 8, 0)}, 'leg_l': {'rot': (-83, -8, 0)}, 'leg_r': {'rot': (-83, 8, 0)}, 'arm_l': {'rot': (-28, 0, -8)}, 'arm_r': {'rot': (-28, 0, 8)}, 'head': {'rot': (14, 0, 0)}}
POSES['plush'] = [{}, _seated, {'arm_l': {'rot': (-82, 26, 0)}, 'arm_r': {'rot': (-82, -26, 0)}, 'head': {'rot': (16, 0, 0)}}]


# ================================================================== a heart out of the sculk
# of the tones the sculk has, and no others: two chambers, the point below, and two vessels that lead nowhere; the veins on it glow, and more so with every beat
SCULK = pal('0d1217', '111b21', '052a32', '034150')
VEIN = pal('05625d', '009295', '29dfeb')
m = Mob('heart', 32, 32)
m.part('heart', None, (0, 16, 0))
m.box('heart', 'mid', (-4, -3, -3), (8, 6, 6))
m.box('heart', 'tip', (-2, 3, -2), (4, 2, 4))
m.box('heart', 'pipe_a', (-3, -6, -1), (2, 3, 2))
m.box('heart', 'pipe_b', (1, -5, -1), (2, 2, 2))
VEINS = {'front': ['...v....', 'v..vv...', '.v..v.v.', '..vvvv..', '...v..v.', '...v....'], 'back': ['....v...', '..v.v..v', '..vvv.v.', '....vv..', '...v....', '...v....'],
    'left': ['.v....', '.vv.v.', '..vv..', '...v..', '..v...', '..v...'], 'right': ['....v.', '.v.vv.', '..vv..', '..v...', '...v..', '...v..'], 'top': ['........', '..v.....', '..v..v..', '...vvv..', '.....v..', '........']}


@m.paint
def _(s, v):
    for k, (n, b) in enumerate((('mid', 1.7), ('tip', 1.1), ('pipe_a', 2.0), ('pipe_b', 1.9))):
        clump(s, n, SCULK, b, amp=0.9, cell=2.6, seed=700 + k)
    for f, rows_ in VEINS.items():
        art(s, 'mid', f, [r.replace('v', 'w') for r in rows_], {'w': VEIN[0]}, at=(0, 0))
    art(s, 'mid', 'front', ['v', 'c', 'v'], {'v': VEIN[1], 'c': VEIN[2]}, at=(3, 1)); art(s, 'mid', 'left', ['v', 'v'], {'v': VEIN[1]}, at=(2, 1)); art(s, 'mid', 'right', ['v', 'v'], {'v': VEIN[1]}, at=(3, 1)); art(s, 'mid', 'back', ['vv'], {'v': VEIN[1]}, at=(3, 2))
    for f in ('front', 'back'): art(s, 'tip', f, ['.v..', '..v.'], {'v': VEIN[0]}, at=(0, 0))
    # (where the vessels end one looks into them)
    for n in ('pipe_a', 'pipe_b'): flat(s, n, rgb('0b212a'), ('top',))


def heart_glow(sk):
    """What of it glows, and nothing else."""
    g = Skin(32, 32); g.boxes = dict(sk.boxes)
    for f, rows_ in VEINS.items(): art(g, 'mid', f, rows_, {'v': VEIN[1]}, at=(0, 0))
    art(g, 'mid', 'front', ['v', 'c', 'v'], {'v': VEIN[2], 'c': rgb('b7f7f5')}, at=(3, 1))
    for f in ('front', 'back'): art(g, 'tip', f, ['.v..', '..v.'], {'v': VEIN[1]}, at=(0, 0))
    return g


m.glow = heart_glow
SCALE['heart'] = 12


# ================================================================== the thieves
# small, with a hood over their ears and the nose that everybody has in this land. Those who come for the forge are black with soot and have tongs; those who come for the sack have sand in every fold, and a spoon
GREY = pal('6d7377', '848b8d', '959b9b', 'a6abaa')
SOOT = pal('1d1a22', '28242e', '35303d', '443e4d')
SINGED = pal('7a3a1e', 'b0572a')
DUNE = pal('6b5636', '86703f', 'a28a55', 'bda56c')
SASH = pal('2f4763', '43628a')
DARK = rgb('0b0a12')
m = Mob('thief', 64, 32)
m.part('body', None, (0, 13, 0), (0, 0, 0))
m.box('body', 'robe', (-3, 0, -2), (6, 8, 4))
m.part('head', 'body', (0, 0, -0.5))
m.box('head', 'head', (-3, -7, -3), (6, 7, 6))
m.box('head', 'hood', (-3, -7, -3), (6, 7, 6), grow=0.5)
m.box('head', 'nose', (-1, -3, -5), (2, 3, 2))
m.part('tail', 'head', (0, -6, 3), (0, 0, 0))
m.box('tail', 'tail', (-1.5, 0, 0), (3, 5, 2))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'arm_{side}', 'body', (4 * s_, 1, 0))
    m.box(f'arm_{side}', f'arm_{side}', (-1, -1, -1), (2, 7, 2))
    m.part(f'leg_{side}', None, (1.5 * s_, 21, 0))
    m.box(f'leg_{side}', f'leg_{side}', (-1, 0, -1), (2, 3, 2))


@m.paint
def _(s, v):
    cloth, hem = (SOOT, SINGED) if v == 0 else (DUNE, SASH)
    clump(s, 'robe', cloth, 1.7, amp=0.8, cell=2.6, seed=810 + v, run=lambda u, w: 0.4 - 0.9 * w)
    for f in ROUND:
        for x in range(s.faces('robe')[f][2]): s.put('robe', f, x, 7, hem[(x // 2) % 2]); s.put('robe', f, x, 3, hem[0] if v else cloth[0])
    clump(s, 'head', GREY, 2.0, amp=0.6, cell=2.4, seed=820)
    flat(s, 'nose', GREY[2]); flat(s, 'nose', GREY[1], ('bottom', 'left', 'right')); s.put('nose', 'front', 0, 0, GREY[3]); s.put('nose', 'front', 1, 0, GREY[3])
    # one brow over both eyes, as those have who mean no good
    art(s, 'head', 'front', ['......', 'bbbbbb', 'ee..ee', '......', '......', '......', '.mmmm.'], {'b': rgb('3c3f45'), 'e': DARK, 'm': GREY[0]})
    clump(s, 'hood', cloth, 2.1, amp=0.8, cell=2.6, seed=830 + v)
    # (the hood is open before the face)
    art(s, 'hood', 'front', ['......', '      ', '      ', '      ', '      ', '      ', '      '], {}); flat(s, 'hood', CLEAR, ('bottom',))
    for f in ('left', 'right'):
        for y in range(1, 7): s.put('hood', f, 5 if f == 'right' else 0, y, cloth[3])
    for x in range(6): s.put('hood', 'front', x, 0, cloth[3])
    clump(s, 'tail', cloth, 1.6, amp=0.6, cell=2.4, seed=840 + v)
    for k, n in enumerate(('arm_l', 'arm_r')):
        clump(s, n, cloth, 1.9, amp=0.6, cell=2.4, seed=850 + k + v)
        for f in ROUND:
            for x in range(2): s.put(n, f, x, 5, GREY[2]); s.put(n, f, x, 6, GREY[1]); s.put(n, f, x, 4, hem[0])
        flat(s, n, GREY[1], ('bottom',))
    for n in ('leg_l', 'leg_r'): clump(s, n, cloth, 0.8, amp=0.4, cell=2.4, seed=860)


m.variants = 2
SCALE['thief'] = 11
POSES['thief'] = [{}, {'body': {'rot': (24, 0, 0)}, 'head': {'rot': (-20, 0, 0)}, 'arm_r': {'rot': (-88, 0, 0)}, 'arm_l': {'rot': (-88, 0, 0)}, 'leg_l': {'rot': (-30, 0, 0)}, 'leg_r': {'rot': (30, 0, 0)}}]


# ================================================================== a magpie
# black and white, with a blue sheen on its wings and a tail longer than the rest of it; it has seen something glitter
COAL = pal('121118', '1e1c27', '2c2a38')
SHEEN = pal('223a58', '2f5277', '43709a')
CHALK = pal('a9abb4', 'c9cad1', 'e3e4e8')
m = Mob('magpie', 64, 32)
m.part('body', None, (0, 19, 0), (0, 0, 0))
m.box('body', 'body', (-2, -2, -4), (4, 4, 7))
m.part('head', 'body', (0, -1, -4))
m.box('head', 'head', (-1.5, -3, -2), (3, 3, 3))
m.box('head', 'beak', (-0.5, -2, -4), (1, 1, 2))
m.part('tail', 'body', (0, -1, 3), (-8, 0, 0))
m.box('tail', 'tail', (-1.5, 0, 0), (3, 1, 8))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'wing_{side}', 'body', (2 * s_, -2, -2))
    m.box(f'wing_{side}', f'wing_{side}', (0 if s_ > 0 else -1, 0, -1), (1, 4, 6))
    m.part(f'leg_{side}', 'body', (1 * s_, 2, 0))
    m.box(f'leg_{side}', f'leg_{side}', (-0.5, 0, -0.5), (1, 3, 1))


@m.paint
def _(s, v):
    clump(s, 'body', COAL, 1.2, amp=0.5, cell=2.6, seed=900)
    # white below, and over the shoulders
    flat(s, 'body', CHALK[2], ('bottom',)); flat(s, 'body', CHALK[1], ('front',))
    for f in ('left', 'right'):
        for x in range(7): s.put('body', f, x, 3, CHALK[1]); s.put('body', f, x, 2, CHALK[2] if 1 <= x <= 5 else COAL[1])
    clump(s, 'head', COAL, 1.4, amp=0.4, cell=2.4, seed=910); flat(s, 'beak', rgb('3a3844')); s.put('beak', 'top', 0, 0, rgb('55535f'))
    s.put('head', 'left', 1, 1, CHALK[2]); s.put('head', 'right', 1, 1, CHALK[2]); s.put('head', 'left', 0, 1, rgb('050507')); s.put('head', 'right', 2, 1, rgb('050507'))
    clump(s, 'tail', SHEEN, 0.9, amp=0.5, cell=2.6, seed=920)
    for f in ('top', 'bottom'):
        for x in range(3): s.put('tail', f, x, 7 if f == 'top' else 7, COAL[1])
    for n in ('wing_l', 'wing_r'):
        clump(s, n, SHEEN, 1.4, amp=0.6, cell=2.4, seed=930)
        for f in ('left', 'right'):
            for x in range(6): s.put(n, f, x, 0, CHALK[2] if x in (1, 2, 3, 4) else CHALK[1]); s.put(n, f, x, 3, COAL[1])
    for n in ('leg_l', 'leg_r'): flat(s, n, COAL[2])


SCALE['magpie'] = 13
POSES['magpie'] = [{}, {'wing_l': {'rot': (0, 0, -80)}, 'wing_r': {'rot': (0, 0, 80)}, 'leg_l': {'rot': (70, 0, 0)}, 'leg_r': {'rot': (70, 0, 0)}}]


# ================================================================== the moon moth
# pale green, a red-brown edge to its wings before, an eye on each of the four, and two long tails; furred white. It is drawn half as large again as it is told here, as whatever is large is
FUR = pal('b5af97', 'cfc9b2', 'e4dfcb', 'f3f0e2')
LEAF = pal('6fae86', '8fcb9f', 'afe0b6', 'cdefca')
EDGE = pal('5a2c45', '7d4460')
SPOT = {'e': rgb('f0d58a'), 'k': rgb('3b2c4c'), 'p': rgb('c98aa0')}
_KEY = {'m': EDGE[0], 'n': EDGE[1], 'd': LEAF[0], 'g': LEAF[1], 'G': LEAF[2], 'L': LEAF[3], **SPOT}
FORE = ['nnnmmmmmmmmnn.....', 'ggggggggggnnnmnn..', 'gGGGGGGGGGggggnnmn', 'gGLLLLGGGGGGGGgggd', '.gGLLLLGeeGGGGGgd.', '.gGGLLLGekGGGGgd..', '..gGGLLLppGGGGgd..', '..ggGGLLGGGGGgd...', '...ggGGGGGGGgd....', '....dggGGGggd.....', '......dddddd......', '..................']
HIND = ['gggggggg....', 'gGGGGGGGgd..', 'gGLLLLGGGgd.', 'gGLLLLGGGGgd', '.gGLLeeGGGgd', '.gGLLekGGGd.', '.dgGGppGGgd.', '..gGGGGGGd..', '..dgGGGGgd..', '...dgGGGgd..', '....dgGGd...', '....dgGgd...', '.....gGgd...', '.....gGd....', '.....dGgd...', '......gGd...', '......dGgd..', '.......gGgd.', '.......dgGd.', '........dd..']
m = Mob('moon_moth', 128, 64, scale=1.5)
m.part('body', None, (0, 19, 0))
m.box('body', 'chest', (-2.5, -2.5, -3), (5, 5, 6))
m.part('head', 'body', (0, -0.5, -3))
m.box('head', 'head', (-2, -2, -3), (4, 3, 3))
m.part('tail', 'body', (0, -0.5, 3))
m.box('tail', 'tail', (-2, -2, 0), (4, 4, 8))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'feeler_{side}', 'head', (1 * s_, -2, -2), (0, 0, 0))
    m.box(f'feeler_{side}', f'feeler_{side}', (0 if s_ > 0 else -5, 0, -4), (5, 0, 4))
    m.part(f'fore_{side}', 'body', (2 * s_, -2, -1))
    m.box(f'fore_{side}', f'fore_{side}', (0 if s_ > 0 else -18, 0, -5), (18, 0, 12))
    m.part(f'hind_{side}', 'body', (2 * s_, -1.8, 2))
    m.box(f'hind_{side}', f'hind_{side}', (0 if s_ > 0 else -12, 0, -2), (12, 0, 20))


@m.paint
def _(s, v):
    clump(s, 'chest', FUR, 2.2, amp=0.7, cell=2.6, seed=950); clump(s, 'head', FUR, 2.0, amp=0.5, cell=2.4, seed=951)
    clump(s, 'tail', FUR, 1.7, amp=0.6, cell=2.6, seed=952, run=lambda u, w: 0.2 - 0.4 * w)
    for f in ('left', 'right', 'top'):
        w = s.faces('tail')[f]
        for k in range(1, 8, 2):
            for q in range(w[2] if f == 'top' else w[3]): s.put('tail', f, *((q, k) if f == 'top' else (k, q)), FUR[1])
    # it is all eyes
    for f, xs in (('front', (0, 3)),):
        for x in xs: s.put('head', f, x, 0, rgb('0b0a12')); s.put('head', f, x, 1, rgb('0b0a12'))
    for n in ('feeler_l', 'feeler_r'):
        for f in ('top', 'bottom'): art(s, n, f, ['..a.a', '.aAaA', 'aAaA.', 'A.a..'], {'a': rgb('8a7a4a'), 'A': rgb('b39f62')}, turn=n.endswith('r'))
    for n, rows_ in (('fore', FORE), ('hind', HIND)):
        for side in 'lr':
            for f in ('top', 'bottom'):
                key = _KEY if f == 'top' else {**_KEY, 'L': LEAF[2], 'G': LEAF[1], 'g': LEAF[0], 'm': EDGE[1]}
                # (told from the body outwards, and from before backwards; the game lays the hindmost row uppermost)
                flat(s, f'{n}_{side}', CLEAR, (f,)); art(s, f'{n}_{side}', f, rows_[::-1], key, turn=side == 'r')


SCALE['moon_moth'] = 7
POSES['moon_moth'] = [{}, {'fore_l': {'rot': (0, 0, -30)}, 'fore_r': {'rot': (0, 0, 30)}, 'hind_l': {'rot': (0, 0, -22)}, 'hind_r': {'rot': (0, 0, 22)}}, {'fore_l': {'rot': (0, 0, -78)}, 'fore_r': {'rot': (0, 0, 78)}, 'hind_l': {'rot': (0, 0, -74)}, 'hind_r': {'rot': (0, 0, 74)}}]


# ================================================================== the sack of the Sandman, as it stands open on the island, and what is left in it
# of the same cloth as the one on his back; the sand is a piece by itself, which sinks as it grows less
JUTE = pal('7d6538', '9d8449', 'b9a05f', 'dec88b')
CORD = pal('482f1c', '734e2c', 'c9852f')
GRAIN = pal('a78a4c', 'cbb06c', 'e8d796', 'fbf3c8')
m = Mob('sack', 64, 64)
m.part('sack', None, (0, 24, 0))
m.box('sack', 'belly', (-7, -9, -6), (14, 9, 12))
m.box('sack', 'neck', (-6, -12, -5), (12, 3, 10))
m.box('sack', 'lip', (-7, -14, -6), (14, 2, 12))
m.part('sand', 'sack', (0, -14, 0))
m.box('sand', 'heap', (-5, -2, -4), (10, 4, 8))
m.box('sand', 'peak', (-3, -4, -3), (6, 2, 5))


@m.paint
def _(s, v):
    clump(s, 'belly', JUTE, 2.0, amp=0.8, cell=3.4, seed=970, run=lambda u, w: 0.5 - 1.0 * w)
    clump(s, 'neck', JUTE, 1.0, amp=0.6, cell=2.6, seed=971); clump(s, 'lip', JUTE, 2.6, amp=0.5, cell=3.0, seed=972)
    for f in ROUND:
        for x in range(s.faces('neck')[f][2]): s.put('neck', f, x, 1, CORD[2] if s.strip_x('neck', f, x) % 3 else CORD[1])
    # where one looks into it
    for y in range(12):
        for x in range(14):
            if 2 <= x < 12 and 2 <= y < 10: s.put('lip', 'top', x, y, CORD[0])
    # a patch, and the moon somebody has embroidered on it
    art(s, 'belly', 'front', ['..kkk.', '.kmmk.', 'kmmk..', 'kmmk..', '.kmmk.', '..kkk.'], {'k': rgb('5943ad'), 'm': rgb('a79be0')}, at=(4, 1))
    clump(s, 'heap', GRAIN, 1.8, amp=0.7, cell=2.6, seed=973); clump(s, 'peak', GRAIN, 2.4, amp=0.6, cell=2.4, seed=974)


SCALE['sack'] = 9
POSES['sack'] = [{}, {'sand': {'move': (0, 4.5, 0)}}]


# ================================================================== the flag at the foot of whoever stands guard, with a stripe for what it has learnt
# five of them: one stripe, two, three; and three on blue, for whoever goes about it quietly, and on red, for whoever goes about it grimly
NAVY = pal('27324f', '34466f', '435a8a')
CALM = pal('2f6f86', '3f8fa6', '62b0c0')
FIERCE = pal('7a2b2a', '9c3b35', 'c05548')
m = Mob('flag', 32, 16)
m.part('flag', None, (0, 24, 0))
m.box('flag', 'peg', (-1, -9, -1), (1, 9, 1))
m.box('flag', 'cloth', (0, -9, -1), (7, 5, 1))


@m.paint
def _(s, v):
    flat(s, 'peg', rgb('6b4a26'))
    for f in ROUND: s.put('peg', f, 0, 0, rgb('93693a')); s.put('peg', f, 0, 4, rgb('4d3319'))
    tones, many = (NAVY, v + 1) if v < 3 else (CALM if v == 3 else FIERCE, 3)
    flat(s, 'cloth', tones[1]); flat(s, 'cloth', tones[2], ('top',)); flat(s, 'cloth', tones[0], ('bottom', 'left'))
    for f in ('front', 'back'):
        # stripes as one makes them on a wall, one for each
        for k in range(many):
            for y in range(1, 4): s.put('cloth', f, 1 + k * 2 if f == 'front' else 5 - k * 2, y, rgb('e9dfc4'))
        for x in range(7): s.put('cloth', f, x, 4, tones[0])


m.variants = 5
SCALE['flag'] = 16
