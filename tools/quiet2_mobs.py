"""«The quiet hour», the second part: the plush giant, who stands guard; a heart that sleeps. Told as the others are (bed_form.py); quiet_mobs.py writes the forms and the skins along with theirs."""
from bed_form import SCALE, POSES, Cloth, _hash
from px import rgb
from tone import tones
from skin import Skin
from quiet_skin import Mob, pal, clump, flat, art, both, dots, lay, key, step, Stitch, Weave, SIDES, ROUND, CLEAR, AROUND

INK = rgb('0b0a12')

# ================================================================== the plush giant
# a golem, as somebody has sewn him who was fond of him: wool stuffed with wool, and where it has worn through there is a patch. He has the brow of the golems, and their nose, and somebody has sewn a poppy on him
WOOL = tones('544b40', '6f6556', '8b7f6e', 'a69a87', 'beb39f', 'd3cab8', 'e4ddce', 'f3eee3', n=11)
THREAD = rgb('3e342b')
FELT = tones('7d4c3a', '9a6350', 'b57d68', 'cb9884', 'dfb5a2', 'eecfbe', n=8)
BROW = tones('2b1d14', '46301f', '62452d', '7d5b3d', '987551', n=6)
RED = tones('5e1c1c', '7d2a28', '9c3d38', 'b9544c', 'd2756a', 'e89d90', n=7)
BLUE = tones('22304f', '32456c', '455d8b', '5f7aa9', '819ac2', 'a9bfdc', n=7)
MUSTARD = tones('6e4c13', '8e661f', 'ad812f', 'c79c47', 'dcb868', 'edd392', n=7)
YARN = tones('24381a', '3a5426', '547236', '71914b', '93b167', 'b8cd8e', n=7)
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


def _patch(f, name, face, at, wide, high, ramp, kind):
    """A piece of something else, plaid, dotted or woven, sewn on with large stitches; it is light along the top and throws a shadow on the wool beneath."""
    x0, y0 = at
    for y in range(high):
        for x in range(wide):
            t = {'plaid': 3 + (x % 3 == 1) + (y % 3 == 1) - (x % 3 == 2), 'dots': 6 if x % 2 and y % 2 else 3, 'woven': 4 if (x + y) % 2 else 2}[kind] + (1 if y == 0 else -1 if y == high - 1 or x == wide - 1 else 0)
            f.put(name, face, x0 + x, y0 + y, ramp[max(0, min(6, t))])
    for x in range(-1, wide + 1):
        for y, by in ((y0 - 1, 0), (y0 + high, -3)):
            if x % 2 == 0: f.put(name, face, x0 + x, y, THREAD)
            else: step(f, name, face, x0 + x, y, by)
    for y in range(high):
        for x, by in ((x0 - 1, 0), (x0 + wide, -2)):
            if y % 2: f.put(name, face, x, y0 + y, THREAD)
            else: step(f, name, face, x, y0 + y, by)


def _vine(f, name, face, rows, at):
    """What grows on the others of his kind; his is of yarn. A figure is a tone of it, s its shadow on the wool."""
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c == 's': step(f, name, face, at[0] + x, at[1] + y, -2)
            elif c != '.': f.put(name, face, at[0] + x, at[1] + y, YARN[int(c)])


@m.live
def _(f, v):
    for n in ('body', 'head', 'arm_l', 'arm_r', 'leg_l', 'leg_r'): lay(f, n, WOOL, lambda q, h=n == 'head': Stitch(q, 11, 0.85, 0.25 if h else 0.55, 0.55), round=0.30, contrast=0.72, rise=0.14, shade=0.34, lift=0.10)
    lay(f, 'nose', FELT, (1.6, 0.10), round=0.45, rise=0.05, shade=0.25, lift=0.04)
    f.paint(tidy=False)
    # his seams, which draw the wool in on both sides of them: one down the middle of him, before and behind, one round each arm and leg, and below that a cuff in ribs
    for face in ('front', 'back'):
        for y in range(13):
            step(f, 'body', face, 7, y, -2); step(f, 'body', face, 9, y, -1); step(f, 'body', face, 8, y, -4)
            if y % 3 == 0:
                f.put('body', face, 8, y, THREAD)
                if face == 'back' or y < 6: f.put('body', face, 7, y, THREAD)       # (the patch has stitches of its own there)
    for n, y in (('arm_l', 13), ('arm_r', 13), ('leg_l', 7), ('leg_r', 7)):
        for face in ROUND:
            for x in range(f.faces(n)[face][2]):
                step(f, n, face, x, y - 1, 1); step(f, n, face, x, y + 1, -2)
                f.put(n, face, x, y, THREAD if f.strip_x(n, face, x) % 2 == 0 else WOOL[3])
                if y == 13:
                    for q in (15, 16, 17): f.put(n, face, x, q, WOOL[(7 if f.strip_x(n, face, x) % 2 else 4) - (q == 17) - (face == 'back')])
    # the face: a brow of felt in one piece, two buttons, and a mouth of a few stitches
    art(f, 'head', 'front', ['.343334344.'.replace('344', '334'), '.212212212.'], key(BROW), at=(0, 2))
    art(f, 'head', 'front', ['gk.....gk', 'kk.....kk'], {'k': INK, 'g': rgb('4d5166')}, at=(1, 4))
    for x in (2, 4, 6, 8): f.put('head', 'front', x, 8, THREAD); step(f, 'head', 'front', x, 9, -2)
    for y in range(5): f.put('nose', 'front', 0, y, FELT[6 if y < 3 else 5])
    f.put('nose', 'front', 0, 0, FELT[7])
    # what he has been mended with
    _patch(f, 'body', 'front', (2, 7), 5, 4, RED, 'plaid'); _patch(f, 'arm_l', 'left', (1, 4), 4, 4, BLUE, 'dots'); _patch(f, 'leg_r', 'front', (1, 2), 4, 3, MUSTARD, 'woven')
    _patch(f, 'head', 'left', (3, 2), 4, 3, BLUE, 'plaid'); _patch(f, 'body', 'back', (10, 3), 5, 5, MUSTARD, 'plaid')
    _vine(f, 'body', 'front', ['.4s.', '.35.', '.s36', '..35', '.54s', '63s.', '.3s.', '..4.', '..36', '..s3'], (13, 0))
    _vine(f, 'arm_r', 'right', ['.3s...', '.35...', '.s46..', '..3s..', '.63s..', '..35..', '..s3..', '...46.', '...3s.'], (0, 0))
    _vine(f, 'body', 'left', ['...3s.', '..53..', '.63s..', '..3s..', '..45..', '...36.', '...3s.'], (3, 0))
    # and a poppy, sewn on where his heart would be
    art(f, 'body', 'front', ['.32.', '32k2', '2kk1', '.21.', '.3..', '.24.'], {'3': rgb('ec5f42'), '2': rgb('d03a28'), '1': rgb('a8231a'), 'k': rgb('120a0c'), '4': YARN[4]}, at=(9, 2))
    f.put('body', 'front', 10, 6, YARN[3]); f.put('body', 'front', 10, 7, YARN[2])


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
GREY = tones('444a4e', '5d6468', '787f82', '929899', 'acb1b0', 'c6cac8', n=8)
SOOT = tones('09080d', '131018', '1e1a24', '2a2531', '383240', '4a4354', '625a6d', n=10)
SINGED = tones('3a170a', '5e2911', '8a431c', 'b5642c', 'd78c4a', n=6)
DUNE = tones('43331b', '5f4a28', '7b623a', '96794a', 'b0935f', 'c9ae7c', 'e0ca9e', n=10)
SASH = tones('1c2c42', '2c4562', '426386', '6286aa', '8dadcb', n=6)
DARK = rgb('0b0a12')
m = Mob('thief', 64, 32)
m.part('body', None, (0, 13, 0), (0, 0, 0))
m.box('body', 'robe', (-3, 0, -2), (6, 8, 4))
m.part('head', 'body', (0, 0, -0.5))
m.box('head', 'head', (-3, -7, -3), (6, 7, 6), grow=-0.03)
m.box('head', 'hood', (-3, -7, -3), (6, 7, 6), grow=0.5)
m.box('head', 'nose', (-1, -3, -5), (2, 3, 2))
m.part('tail', 'head', (0, -6, 3), (0, 0, 0))
m.box('tail', 'tail', (-1.5, 0, 0), (3, 5, 2))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'arm_{side}', 'body', (4 * s_, 1, 0))
    m.box(f'arm_{side}', f'arm_{side}', (-1, -1, -1), (2, 7, 2))
    m.part(f'leg_{side}', None, (1.5 * s_, 21, 0))
    m.box(f'leg_{side}', f'leg_{side}', (-1, 0, -1), (2, 3, 2))


@m.live
def _(f, v):
    cloth, hem = (SOOT, SINGED) if v == 0 else (DUNE, SASH)
    for n, size, every, deep in (('robe', (6, 8, 4), (2, 3), 1.3), ('hood', (6, 7, 6), (2, 4), 0.9), ('tail', (3, 5, 2), (1, 2), 0.8), ('arm_l', (2, 7, 2), (2, 2), 0.8), ('arm_r', (2, 7, 2), (2, 2), 0.8), ('leg_l', (2, 3, 2), (1, 2), 0.6), ('leg_r', (2, 3, 2), (1, 2), 0.6)):
        lay(f, n, cloth, Cloth(n, size, every, deep, 0.7, 0.3, 10, 0.35), rise=0.16, lift=-0.05 if n[:3] == 'leg' else 0.05, solid=n != 'hood')
    lay(f, ('head', 'nose'), GREY, (1.8, 0.09), round=0.4, rise=0.10, shade=0.25, lift=0.02)
    f.paint(tidy=False)
    # a hem of another stuff, and a rope about his middle with a knot in it
    for face in ROUND:
        for x in range(f.faces('robe')[face][2]):
            q = f.strip_x('robe', face, x)
            f.put('robe', face, x, 7, hem[(3, 3, 2, 2)[q % 4]]); f.put('robe', face, x, 6, hem[1] if q % 4 == 0 else cloth[2]); f.put('robe', face, x, 3, hem[3 if q % 3 else 1])
    f.put('robe', 'front', 4, 4, hem[4]); f.put('robe', 'front', 4, 5, hem[2]); f.put('robe', 'front', 3, 4, hem[1])
    # one brow over both eyes, as those have who mean no good; a mouth that is no more than a crease
    art(f, 'head', 'front', ['......', 'bBbbBb', 'ee..ee', '......', '5....5', '.4..4.', '..11..'], key(GREY, b=rgb('26282d'), B=rgb('45494f'), e=DARK))
    art(f, 'nose', 'front', ['65', '54', '43'], key(GREY))
    # the hood is open before the face; its edge is turned over, and worn
    art(f, 'hood', 'front', ['......', '      ', '      ', '      ', '      ', '      ', '      '], {}); flat(f, 'hood', CLEAR, ('bottom',))
    for face, x, by in (('left', 0, 1), ('right', 5, -1)):
        for y in range(1, 7): f.put('hood', face, x, y, cloth[(8, 7, 7, 6, 7, 5, 6)[y]]); f.put('hood', face, x + by, y, cloth[2 if y % 2 else 3])
    art(f, 'hood', 'front', ['788786'], key(cloth))
    # a patch at the back of it, sewn with coarse thread
    for y in range(3):
        for x in range(3): f.put('hood', 'back', 1 + x, 3 + y, cloth[6 if (x + y) % 2 else 5])
    dots(f, 'hood', {'back': [(0, 3), (0, 5), (4, 4), (2, 2), (2, 6)]}, hem[4])
    for n in ('arm_l', 'arm_r'):
        for face in ROUND: art(f, n, face, ['32'], key(hem), at=(0, 4)); art(f, n, face, ['54', '32'] if face != 'back' else ['43', '32'], key(GREY), at=(0, 5))
        flat(f, n, GREY[2], ('bottom',))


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
JUTE = tones('4d3a1c', '6b5429', '887039', 'a48a4e', 'bfa465', 'd8c085', 'efdeae', n=9)
CORD = tones('341f10', '55341b', '7d5129', 'a87238', 'cf9650', 'eabd7c', n=7)
GRAIN = tones('8d7038', 'ab8c4c', 'c9ab66', 'e0c884', 'f2e2ac', 'fffbdc', n=9)
MOON = tones('33256b', '4a3896', '6a57bd', '9384da', 'bfb4ee', 'e6e0fc', n=6)
m = Mob('sack', 64, 64)
m.part('sack', None, (0, 24, 0))
m.box('sack', 'belly', (-7, -9, -6), (14, 9, 12))
m.box('sack', 'neck', (-6, -12, -5), (12, 3, 10))
m.box('sack', 'lip', (-7, -14, -6), (14, 2, 12))
m.part('sand', 'sack', (0, -14, 0))
m.box('sand', 'heap', (-5, -2, -4), (10, 4, 8))
m.box('sand', 'peak', (-3, -4, -3), (6, 2, 5))


@m.live
def _(f, v):
    lay(f, 'belly', JUTE, Weave('belly', 9, 0.16, 8, 1.3, 0.22), round=0.55, contrast=0.95, rise=0.10, shade=0.25, lift=0.04); lay(f, 'neck', JUTE, Weave('neck', 9, 0.2, 3, 1.5, 0.3), rise=0.0, shade=0.3, lift=-0.06); lay(f, 'lip', JUTE, Weave('lip', 9, 0.35, 0, 0, 0.5), rise=0.0, lift=0.10)
    lay(f, ('heap', 'peak'), GRAIN, (1.3, 0.20), round=0.4, contrast=0.8, rise=0.0, shade=0.15, lift=0.10, solid=False)
    f.paint(tidy=False)
    # it sags where it stands, and is worn along its edges; the rope about its neck is laid of two strands
    for face in ROUND:
        fw, fh = f.faces('belly')[face][2:]
        for x in range(fw):
            step(f, 'belly', face, x, 8, -2); step(f, 'belly', face, x, 7, -1 if (x + AROUND[face]) % 3 else 1)
        for y in (2, 3, 5): step(f, 'belly', face, 0, y, 1)
        for x in range(f.faces('neck')[face][2]):
            q = f.strip_x('neck', face, x); less = 1 if face == 'back' else 0
            f.put('neck', face, x, 1, CORD[(5, 4, 2)[q % 3] - less]); f.put('neck', face, x, 2, CORD[(2, 3, 1)[(q + 1) % 3] - less]) if q % 3 == 1 else step(f, 'neck', face, x, 2, -2)
        for x in range(f.faces('lip')[face][2]): step(f, 'lip', face, x, 1, -2 if x % 2 else -1)
    # where one looks into it; and a hem with stitches round that
    for y in range(12):
        for x in range(14):
            if 2 <= x < 12 and 2 <= y < 10: f.put('lip', 'top', x, y, CORD[0])
            elif (x in (1, 12) or y in (1, 10)) and (x + y) % 2: step(f, 'lip', 'top', x, y, -3)
    # the moon somebody has embroidered on it, in satin stitch, and three stars; and a patch on its side
    art(f, 'belly', 'front', ['..1221.', '.1343..', '1354...', '1354...', '1354..1', '.134431', '..1221.'], key(MOON), at=(3, 1))
    dots(f, 'belly', {'front': [(9, 2), (11, 4)]}, MOON[4])
    _patch(f, 'belly', 'left', (4, 3), 4, 3, BLUE, 'dots')
    # sand: it has run down in tongues, and a grain of it shines here and there
    for n, at in (('heap', {'top': [(1, 1), (8, 6), (7, 1)], 'front': [(2, 0), (7, 1)], 'left': [(5, 0)], 'right': [(2, 1)], 'back': [(6, 0)]}), ('peak', {'top': [(1, 3), (4, 1)], 'front': [(4, 0)], 'left': [(1, 1)]})): dots(f, n, at, GRAIN[7])
    for face in ROUND:
        for x in range(f.faces('peak')[face][2]): step(f, 'peak', face, x, 1, -1 if x % 3 else 1)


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
