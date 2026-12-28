"""«The quiet hour», the second part: the plush giant, who stands guard; a heart that sleeps. Told as the others are (bed_form.py); quiet_mobs.py writes the forms and the skins along with theirs."""
from bed_form import SCALE, POSES, Cloth, _hash
from px import rgb
from tone import tones
from skin import Skin
from quiet_skin import Mob, pal, clump, flat, art, both, dots, lay, key, step, Stitch, Weave, Down, Grain, SIDES, ROUND, CLEAR, AROUND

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
# of the tones the sculk has, and no others. It is a heart as there is one in every breast: two halves, one larger than the other, with a groove where they lean together, an ear upon each, and vessels that come out of it
# above, bend, and lead nowhere; light runs through it in veins that branch, and more so with every beat
SCULK = pal('070c11', '0d171e', '12252e', '0c3440', '07495a', '116273')
VEIN = pal('05625d', '009295', '29dfeb')
m = Mob('heart', 64, 32)
m.part('heart', None, (0, 16, 0))
m.box('heart', 'core', (-1, -2, -2), (2, 5, 4))
m.part('large', 'heart', (-1.9, -0.2, 0), (0, 10, -12))
m.box('large', 'large', (-2.5, -3.2, -3), (5, 7, 6))
m.part('small', 'heart', (2.3, -0.7, 0.3), (0, -14, 17))
m.box('small', 'small', (-2, -2.6, -2.5), (4, 5, 5))
m.part('tip', 'large', (0.7, 3.5, 0), (0, 0, -8))
m.box('tip', 'tip', (-1.5, 0, -1.5), (3, 2, 3))
m.part('ear_l', 'large', (-0.4, -3.0, -0.6), (0, 0, -9))
m.box('ear_l', 'ear_l', (-1.8, -1.2, -1.5), (3, 2, 3))
m.part('ear_s', 'small', (0.6, -2.4, -0.6), (0, 0, 12))
m.box('ear_s', 'ear_s', (-1, -1.3, -1.5), (2, 2, 3))


def _vessel(name, parent, pivot, pieces):
    """Round, and bent: two boxes across one another to each piece of it, and every piece leans on from the one below and is a hair thinner. pieces: (how long, by how much it turns)."""
    for k, (long, rot) in enumerate(pieces):
        n = f'{name}_{k}'; m.part(n, parent, pivot, rot)
        m.box(n, n, (-1, -long, -0.5), (2, long, 1), grow=-0.05 * k); m.box(n, n + 'x', (-0.5, -long + 0.02, -1), (1, long, 2), grow=-0.05 * k)
        parent, pivot = n, (0, -long + 0.45, 0)


_vessel('arch', 'heart', (-0.3, -2.6, 0.2), ((2, (6, 0, 8)), (2, (0, 0, 42)), (3, (0, 0, 46))))
_vessel('bough', 'heart', (1.3, -2.2, 0.9), ((2, (-16, 0, 16)), (2, (-18, 0, 34))))
_BIG = {'front': ['...v.', '..v..', '..V.v', '..cv.', '.V...', 'v.V..', '...v.'], 'back': ['.v...', '..v..', '..v.v', '.v.v.', '.v...', 'v....', '.....'], 'right': ['..v...', '..v...', '.v.v..', 'v...v.', '....v.', '...v..', '......'], 'top': ['.....', '..v..', '...v.', '...v.', '.....', '.....']}
_SMALL = {'front': ['.v..', '.V..', '..v.', '.v.v', '.v..'], 'back': ['..v.', '..v.', '.v..', 'v...', '....'], 'left': ['..v..', '..v..', '.v.v.', '....v', '.....'], 'top': ['....', '.v..', '..v.', '....', '....']}
_MORE = {'tip': {'front': ['.v.', '...'], 'right': ['.v.', '...']}, 'arch_0': {'front': ['.v', 'v.']}, 'arch_1': {'front': ['v.', '.v']}, 'bough_0': {'front': ['.v', '.v']}}


def _veins(s, key):
    for n, faces in (('large', _BIG), ('small', _SMALL), *_MORE.items()):
        for f, rows_ in faces.items(): art(s, n, f, rows_, key)


@m.paint
def _(s, v):
    for k, (n, b) in enumerate((('core', 0.6), ('large', 2.3), ('small', 2.1), ('tip', 1.6), ('ear_l', 2.7), ('ear_s', 2.6), ('arch_0', 2.7), ('arch_0x', 2.7), ('arch_1', 3.0), ('arch_1x', 3.0), ('arch_2', 3.2), ('arch_2x', 3.2), ('bough_0', 2.6), ('bough_0x', 2.6), ('bough_1', 3.0), ('bough_1x', 3.0))):
        clump(s, n, SCULK, b, amp=1.35, cell=1.9, seed=700 + k, run=lambda u, w: 0.5 - 1.0 * w)
    _veins(s, {'v': VEIN[0], 'V': VEIN[1], 'c': VEIN[2]})
    # (where the vessels end one looks into them)
    for n in ('arch_2', 'arch_2x', 'bough_1', 'bough_1x'): flat(s, n, SCULK[0], ('top',))


def heart_glow(sk):
    """What of it glows, and nothing else."""
    g = Skin(64, 32); g.boxes = dict(sk.boxes)
    _veins(g, {'v': VEIN[1], 'V': VEIN[2], 'c': rgb('b7f7f5')})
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
COAL = tones('0a090e', '14121a', '1f1d29', '2d2b3b', '403e54', '5a5872', n=9)
SHEEN = tones('0f1830', '182a4c', '24426f', '356292', '4f88b4', '7fb2d2', n=9)
GLOSS = tones('0d1f22', '15363a', '205452', '33766a', '55a088', '8ccaa9', n=9)
CHALK = tones('6f7280', '9396a3', 'b4b6c0', 'd0d2d9', 'e6e7eb', 'f7f7f6', n=9)
m = Mob('magpie', 64, 32)
m.part('body', None, (0, 19, 0), (0, 0, 0))
m.box('body', 'body', (-2, -2, -4), (4, 4, 6))
m.box('body', 'rump', (-1.5, -1.8, 2), (3, 3, 2), grow=0.06)
m.part('head', 'body', (0, -1, -4))
m.box('head', 'head', (-1.5, -3, -2), (3, 3, 3))
m.box('head', 'beak', (-0.5, -2, -4), (1, 1, 2))
m.part('tail', 'body', (0, -1, 3), (-8, 0, 0))
m.box('tail', 'tail', (-1.5, 0, 0), (3, 1, 6))
m.box('tail', 'train', (-0.5, 0.1, 4), (1, 1, 5))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'wing_{side}', 'body', (2 * s_, -2, -2))
    m.box(f'wing_{side}', f'wing_{side}', (0 if s_ > 0 else -1, 0, -1), (1, 4, 6))
    m.part(f'leg_{side}', 'body', (1 * s_, 2, 0))
    m.box(f'leg_{side}', f'leg_{side}', (-0.5, 0, -0.5), (1, 3, 1))


@m.live
def _(f, v):
    for n in ('body', 'rump', 'head'): lay(f, n, COAL, lambda q: Down(q, 9, 0.8, 0.9), round=0.4, contrast=0.5, rise=0.08, shade=0.2, lift=-0.14)
    lay(f, ('beak', 'leg_l', 'leg_r'), COAL, (1.2, 0.2), rise=0.1, lift=0.12); lay(f, ('wing_l', 'wing_r'), SHEEN, (1.4, 0.15), rise=0.1, shade=0.3); lay(f, ('tail', 'train'), GLOSS, (1.4, 0.12), rise=0.0, shade=0.25)
    f.paint(tidy=False)
    c = {**key(CHALK), 'k': COAL[1], 'K': COAL[2]}
    # black down to the breast, and white below, with a ragged edge between the two
    art(f, 'body', 'front', ['....', '....', '5.65', '7876'], c); art(f, 'rump', 'bottom', ['454', '343'], c)
    for y in range(6):
        for x in range(4): f.put('body', 'bottom', x, y, CHALK[(5, 6, 4, 5)[(x + y * 3) % 4]])
    both(f, 'body', ['......', '......', '.6.56.', '576765'], c)
    # its shoulders are white; the feathers of its wing lie one over the other, each with a light edge, and the longest are black at their ends
    b = {**key(SHEEN), 'W': CHALK[8], 'w': CHALK[6], 'v': CHALK[4], 'k': COAL[0], 'K': COAL[2]}
    for n, turn in (('wing_l', True), ('wing_r', False)):
        for face in ('left', 'right'):
            art(f, n, face, ['k5vwWw', 'K6354w', 'K46263', 'kkK4k2'], b, turn=face == 'left')
        art(f, n, 'top', ['w', 'W', 'w', 'v', '5', 'K'][::-1], b); art(f, n, 'bottom', ['K'] * 6, b); art(f, n, 'back', ['5', '4', '3', 'k'], b)
    # a tail longer than the rest of it: green, then blue, then all but black, with a quill down each feather
    for face in ('top', 'bottom'):
        less = 0 if face == 'top' else 2
        for y in range(6):
            for x in range(3):
                ramp = GLOSS if y > 2 else SHEEN
                f.put('tail', face, x, y, ramp[max(0, (3, 6, 4)[x] - less - (y + x) % 2 - (y == 0) * 2)])
        for y in range(5): f.put('train', face, 0, y, (COAL[1], SHEEN[2], SHEEN[4], GLOSS[4], GLOSS[5])[y] if face == 'top' else COAL[2])
    f.put('beak', 'top', 0, 0, COAL[5]); f.put('beak', 'top', 0, 1, COAL[7]); f.put('beak', 'left', 0, 0, COAL[6]); f.put('beak', 'right', 1, 0, COAL[6])
    f.put('head', 'left', 1, 1, CHALK[7]); f.put('head', 'right', 1, 1, CHALK[7]); f.put('head', 'left', 0, 1, rgb('050507')); f.put('head', 'right', 2, 1, rgb('050507'))


SCALE['magpie'] = 13
POSES['magpie'] = [{}, {'wing_l': {'rot': (0, 0, -80)}, 'wing_r': {'rot': (0, 0, 80)}, 'leg_l': {'rot': (70, 0, 0)}, 'leg_r': {'rot': (70, 0, 0)}}]


# ================================================================== the moon moth
# pale green, a red-brown edge to its wings before, an eye on each of the four, and two long tails; furred white. It is drawn half as large again as it is told here, as whatever is large is
FUR = tones('8c8468', 'aba386', 'c6c0a6', 'dcd7c2', 'ece9da', 'faf8ef', n=9)
LEAF = pal('6fae86', '8fcb9f', 'afe0b6', 'cdefca')
EDGE = pal('5a2c45', '7d4460')
SPOT = {'e': rgb('f0d58a'), 'k': rgb('3b2c4c'), 'p': rgb('c98aa0')}
_KEY = {'m': EDGE[0], 'n': EDGE[1], 'd': LEAF[0], 'g': LEAF[1], 'G': LEAF[2], 'L': LEAF[3], **SPOT}
FORE = ['nnnmmmmmmmmnn.....', 'ggggggggggnnnmnn..', 'gGGGGGGGGGggggnnmn', 'gGLLLLGGGGGGGGgggd', '.gGLLLLGeeGGGGGgd.', '.gGGLLLGekGGGGgd..', '..gGGLLLppGGGGgd..', '..ggGGLLGGGGGgd...', '...ggGGGGGGGgd....', '....dggGGGggd.....', '......dddddd......', '..................']
HIND = ['gggggggg....', 'gGGGGGGGgd..', 'gGLLLLGGGgd.', 'gGLLLLGGGGgd', '.gGLLeeGGGgd', '.gGLLekGGGd.', '.dgGGppGGgd.', '..gGGGGGGd..', '..dgGGGGgd..', '...dgGGGgd..', '....dgGGd...', '....dgGgd...', '.....gGgd...', '.....gGd....', '.....dGgd...', '......gGd...', '......dGgd..', '.......gGgd.', '.......dgGd.', '........dd..']
m = Mob('moon_moth', 128, 64, scale=1.5)
m.part('body', None, (0, 19, 0))
m.box('body', 'chest', (-2.5, -2.5, -3), (5, 5, 6))
m.box('body', 'ruff', (-3, -3, -3.4), (6, 6, 3))
m.part('head', 'body', (0, -0.5, -3))
m.box('head', 'head', (-2, -2, -3), (4, 3, 3))
m.part('tail', 'body', (0, -0.5, 3))
m.box('tail', 'tail', (-2, -2, 0), (4, 4, 5))
m.box('tail', 'tip', (-1.5, -1.6, 5), (3, 3, 3))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'feeler_{side}', 'head', (1 * s_, -2, -2), (0, 0, 0))
    m.box(f'feeler_{side}', f'feeler_{side}', (0 if s_ > 0 else -5, 0, -4), (5, 0, 4))
    m.part(f'fore_{side}', 'body', (2 * s_, -2, -1))
    m.box(f'fore_{side}', f'fore_{side}', (0 if s_ > 0 else -18, 0, -5), (18, 0, 12))
    m.part(f'hind_{side}', 'body', (2 * s_, -1.8, 2))
    m.box(f'hind_{side}', f'hind_{side}', (0 if s_ > 0 else -12, 0, -2), (12, 0, 20))


@m.live
def _(s, v):
    # thick fur in locks, a ruff about its neck, and bands of a darker one round what it trails behind it
    for n, deep in (('chest', 1.0), ('ruff', 1.3), ('head', 0.7), ('tail', 0.9), ('tip', 0.8)): lay(s, n, FUR, lambda q, d=deep: Down(q, 9, d, 1.1), round=0.45, contrast=0.8, rise=0.15, shade=0.4, lift=0.06)
    for n in ('feeler_l', 'feeler_r', 'fore_l', 'fore_r', 'hind_l', 'hind_r'): lay(s, n, FUR)
    s.paint(tidy=False)
    for n, many in (('tail', 5), ('tip', 3)):
        for f in ('left', 'right', 'top', 'bottom'):
            w = s.faces(n)[f]
            for k in range(many):
                if k % 2: continue
                for q in range(w[2] if f in ('top', 'bottom') else w[3]): step(s, n, f, *((q, k) if f in ('top', 'bottom') else (k, q)), -2 - (q + k) % 2)
    for f in ROUND:
        # (the locks of the ruff hang over what is beneath)
        fw, fh = s.faces('ruff')[f][2:]
        for x in range(fw): step(s, 'ruff', f, x, fh - 1, -3 if x % 2 else -1)
    # it is all eyes
    for f, xs in (('front', (0, 3)),):
        for x in xs: s.put('head', f, x, 0, rgb('0b0a12')); s.put('head', f, x, 1, rgb('0b0a12'))
    for n in ('feeler_l', 'feeler_r'):
        for f in ('top', 'bottom'): flat(s, n, CLEAR, (f,)); art(s, n, f, ['..a.a', '.aAaA', 'aAaA.', 'A.a..'], {'a': rgb('8a7a4a'), 'A': rgb('b39f62')}, turn=n.endswith('r'))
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
m = Mob('sack', 96, 64)
m.part('sack', None, (0, 24, 0))
m.box('sack', 'belly', (-7, -9, -6), (14, 9, 12))
m.box('sack', 'neck', (-5.5, -12, -4.5), (11, 3, 9))
# above the rope it stands open: its rim falls outward on all four sides
for n_, at_, rot_, box_ in (('front', (0, -11.5, -4.5), (30, 0, 0), ((-6, -4, -0.5), (12, 4, 1))), ('back', (0, -11.5, 4.5), (-26, 0, 0), ((-6, -4, -0.5), (12, 4, 1))),
                            ('left', (5.5, -11.5, 0), (0, 0, 28), ((-0.5, -4, -5), (1, 4, 10))), ('right', (-5.5, -11.5, 0), (0, 0, -32), ((-0.5, -4, -5), (1, 4, 10)))):
    m.part(f'rim_{n_}', 'sack', at_, rot_)
    m.box(f'rim_{n_}', f'rim_{n_}', *box_)
m.part('sand', 'sack', (0, -14, 0))
m.box('sand', 'heap', (-6, 0, -5), (12, 2, 10), grow=-0.06)
m.part('mound', 'sand', (0.4, 0, -0.2), (0, 45, 0))
m.box('mound', 'mound', (-3.5, -1.4, -3.5), (7, 2, 7))
m.part('peak', 'sand', (-0.3, -1.4, 0.3), (0, 18, 0))
m.box('peak', 'peak', (-2.5, -1.6, -2.5), (5, 2, 5))
RIM = ('rim_front', 'rim_back', 'rim_left', 'rim_right')


@m.live
def _(f, v):
    lay(f, 'belly', JUTE, Weave('belly', 9, 0.16, 8, 1.3, 0.22), round=0.55, contrast=0.95, rise=0.10, shade=0.25, lift=0.04); lay(f, 'neck', JUTE, Weave('neck', 9, 0.2, 3, 1.5, 0.3), rise=0.0, shade=0.3, lift=-0.06)
    for n in RIM: lay(f, n, JUTE, Weave(n, 9, 0.25, 4, 1.4, 0.35), round=0.2, rise=0.10, shade=0.2, lift=0.06)
    lay(f, ('heap', 'mound', 'peak'), GRAIN, (1.3, 0.24), round=0.4, contrast=0.8, rise=0.0, shade=0.15, lift=0.10, solid=False)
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
    # its shoulders lie in folds that run to where it is tied, and are dark under the rope
    for y in range(12):
        for x in range(14):
            near = 1 <= x < 13 and 1 <= y < 11; q = x if min(y, 11 - y) <= min(x, 13 - x) else y
            step(f, 'belly', 'top', x, y, (-3 if near else 0) + (1, -1, 0, -2)[(q + (y > 5) + 2 * (x > 6)) % 4])
    # where one looks into it when it is all but empty
    for y in range(9):
        for x in range(11): f.put('neck', 'top', x, y, CORD[0 if (x + y) % 3 else 1])
    # the rim has a hem with stitches on it, and is dark within, the darker the farther down
    out_, in_ = {'rim_front': 'front', 'rim_back': 'back', 'rim_left': 'left', 'rim_right': 'right'}, {'rim_front': 'back', 'rim_back': 'front', 'rim_left': 'right', 'rim_right': 'left'}
    for n in RIM:
        for x in range(f.faces(n)[out_[n]][2]):
            step(f, n, out_[n], x, 0, 2); f.put(n, out_[n], x, 1, CORD[1]) if x % 2 else step(f, n, out_[n], x, 1, -1)
            for y in range(4): step(f, n, in_[n], x, y, -1 - y)
    # the moon somebody has embroidered on it, in satin stitch, and three stars; and a patch on its side
    art(f, 'belly', 'front', ['..1221.', '.1343..', '1354...', '1354...', '1354..1', '.134431', '..1221.'], key(MOON), at=(3, 1))
    dots(f, 'belly', {'front': [(9, 2), (11, 4)]}, MOON[4])
    _patch(f, 'belly', 'left', (4, 3), 4, 3, BLUE, 'dots')
    # sand: it has run down in tongues, and a grain of it shines here and there
    for n, at in (('heap', {'top': [(1, 1), (10, 8), (9, 1)]}), ('mound', {'top': [(1, 6), (5, 2), (0, 1)], 'front': [(5, 0)], 'left': [(2, 0)]}), ('peak', {'top': [(1, 3), (3, 1)], 'front': [(3, 0)], 'left': [(1, 1)]})): dots(f, n, at, GRAIN[7])
    for n in ('mound', 'peak'):
        for face in ROUND:
            for x in range(f.faces(n)[face][2]): step(f, n, face, x, 1, -1 if x % 3 else 1)


SCALE['sack'] = 9
POSES['sack'] = [{}, {'sand': {'move': (0, 4.5, 0)}}]


# ================================================================== the flag at the foot of whoever stands guard, with a stripe for what it has learnt
# five of them: one stripe, two, three; and three on blue, for whoever goes about it quietly, and on red, for whoever goes about it grimly
NAVY = tones('141b30', '1f2a47', '2c3a5e', '3b4d79', '526898', '7389b6', n=9)
CALM = tones('173e4e', '225868', '317486', '4591a4', '66b1c0', '98d2da', n=9)
FIERCE = tones('401213', '5f1e1d', '802d2a', 'a0423a', 'c0604f', 'dd8a72', n=9)
PEG = tones('2e1d0d', '4a3118', '684724', '876036', 'a67d4c', 'c59c69', n=9)
m = Mob('flag', 32, 16)
m.part('flag', None, (0, 24, 0))
m.box('flag', 'peg', (-1, -9, -1), (1, 9, 1))
m.box('flag', 'cloth', (0, -9, -1), (7, 5, 1))


@m.live
def _(f, v):
    stuff, many = (NAVY, v + 1) if v < 3 else (CALM if v == 3 else FIERCE, 3)
    lay(f, 'peg', PEG, lambda q: Grain(q, 'y', 9, 1.1, (2, 4)), rise=0.1, lift=0.04); lay(f, 'cloth', stuff, (1.2, 0.10), round=0.0, rise=0.05, shade=0.1)
    f.paint(tidy=False)
    for face in ROUND: f.put('peg', face, 0, 0, PEG[7]); f.put('peg', face, 0, 5, PEG[1])
    f.put('peg', 'top', 0, 0, PEG[8])
    for face in ('front', 'back'):
        turn = face == 'back'
        # it hangs in soft folds from the peg, light where they come forward; its lower edge is frayed
        for x in range(7):
            q = 6 - x if turn else x
            for y in range(5):
                f.put('cloth', face, x, y, stuff[max(0, min(8, (4, 5, 3, 4, 6, 4, 3)[q] + (y == 0) - (y == 3) - 2 * (y == 4) + ((q + y) % 3 == 0) - turn))])
        # stripes as one makes them on a wall, one for each, sewn on: they follow the folds
        for k in range(many):
            for y in range(1, 4):
                q = 1 + k * 2; f.put('cloth', face, 6 - q if turn else q, y, (rgb('f3ead1'), rgb('e6dabb'), rgb('cbbd9b'))[min(2, y - 1 + (q == 3 and y > 1))])


m.variants = 5
SCALE['flag'] = 16
