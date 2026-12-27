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
