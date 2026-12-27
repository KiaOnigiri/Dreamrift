"""«The quiet hour»: two guards that are made after the Night Watchman's plans. The pillow thrower, put together out of a bed and a pair of braces, and the box that sings one to sleep and stands
on the feet of a bird. Told as the others are (bed_form.py); quiet_mobs.py writes their forms and skins along with theirs."""
from bed_form import SCALE, POSES
from px import rgb
from skin import Skin
from quiet_skin import Mob, pal, clump, flat, art, both, dots, planks, frame, SIDES, ROUND, CLEAR

OAK = pal('6d5532', '8a6d42', 'a58551', 'bc9a63', 'cfae76')
DARK = pal('3d2a17', '543a20', '6b4b2b')
GOLD = pal('a8761f', 'd1a02f', 'eec755', 'fbe793')
RED = pal('872a26', 'a8372f', 'c4493c')
CREAM = pal('cbbd9e', 'e6dcc2', 'f7f1e0')
BLUE = pal('2c3f6b', '3a5187', '4d68a3', '6683bb')
INK = rgb('07060c')

# ================================================================== the pillow thrower
m = Mob('thrower', 64, 64)
m.part('foot', None, (0, 24, 0))
m.box('foot', 'plate', (-5, -2, -5), (10, 2, 10))
m.box('foot', 'stem', (-2, -7, -2), (4, 5, 4))
# what turns: a block on the stem, a fork of two bedposts with knobs on them, and a crank at the side
m.part('turns', None, (0, 17, 0))
m.box('turns', 'cheek', (-3, -3, -3), (6, 3, 6))
m.part('yoke', 'turns', (0, -3, 0))
m.box('yoke', 'cross', (-7, -2, -1), (14, 2, 2))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'arm_{side}', 'yoke', (6 * s_, -2, 0))
    if s_ == 1: m.box('arm_l', 'arm', (-1, -8, -1), (2, 8, 2)); m.box('arm_l', 'knob', (-1.5, -11, -1.5), (3, 3, 3))
    else: m.box('arm_r', 'arm_', (-1, -8, -1), (2, 8, 2), like='arm', mirror=True); m.box('arm_r', 'knob_', (-1.5, -11, -1.5), (3, 3, 3), like='knob', mirror=True)
m.part('wheel', 'yoke', (4, 0, 2))
m.box('wheel', 'wheel', (-0.5, -2, -2), (1, 4, 4))
m.box('wheel', 'crank', (0.5, -2, -0.5), (2, 1, 1))
m.part('spoon', 'yoke', (0, -1, 1))
m.box('spoon', 'beam', (-1, -7, -0.5), (2, 7, 1))
m.box('spoon', 'cup', (-4, -10, -1), (8, 5, 1))

# ================================================================== the box that sings one to sleep
b = Mob('lullabox', 64, 64)
b.part('legs', None, (0, 24, 0))
for s_, side in ((1, 'l'), (-1, 'r')):
    b.part(f'thigh_{side}', 'legs', (3 * s_, -7, 1), (-30, 0, 0))
    b.part(f'shank_{side}', f'thigh_{side}', (0, 3, 0), (52, 0, 0))
    b.part(f'claw_{side}', f'shank_{side}', (0, 4, 0), (-22, 0, 0))
    if s_ == 1: b.box('thigh_l', 'thigh', (-1, 0, -1), (2, 3, 2)); b.box('shank_l', 'shank', (-0.5, 0, -0.5), (1, 5, 1)); b.box('claw_l', 'claw', (-1.5, 0, -3), (3, 1, 4))
    else: b.box('thigh_r', 'thigh_', (-1, 0, -1), (2, 3, 2), like='thigh', mirror=True); b.box('shank_r', 'shank_', (-0.5, 0, -0.5), (1, 5, 1), like='shank', mirror=True); b.box('claw_r', 'claw_', (-1.5, 0, -3), (3, 1, 4), like='claw', mirror=True)
b.part('case', None, (0, 17, 0))
b.box('case', 'case', (-6, -6, -5), (12, 6, 10))
b.part('lid', 'case', (0, -6, 5), (-68, 0, 0))
b.box('lid', 'lid', (-6, -2, -10), (12, 2, 10))
b.part('drum', 'case', (-2, -6, 1))
b.box('drum', 'drum', (-3, -1, -1), (6, 2, 2))
b.part('stage', 'case', (4, -6, 1))
b.box('stage', 'stage', (-1.5, -1, -1.5), (3, 1, 3))
b.part('moon', 'stage', (0, -1, 0))
b.box('moon', 'pin', (-0.5, -1, -0.5), (1, 1, 1))
b.box('moon', 'moon', (-2.5, -6, -0.5), (5, 5, 1))
b.part('key', 'case', (6, -3, 0))
b.box('key', 'pivot', (0, -0.5, -0.5), (1, 1, 1))
b.box('key', 'wing', (1, -1, -2), (1, 2, 4))


@m.paint
def _(s, v):
    planks(s, 'plate', OAK, 2.0, seed=1, high=5); frame(s, 'plate', OAK[0], ('top',))
    for n, b_, k in (('stem', 1.6, 2), ('cheek', 2.0, 3), ('arm', 2.2, 5), ('beam', 1.8, 6)): clump(s, n, OAK, b_, amp=0.9, cell=2.4, seed=k, grain=(1.5, 0.45))
    clump(s, 'cross', OAK, 2.0, amp=0.9, cell=2.4, seed=4, grain=(0.45, 1.4)); planks(s, 'cup', OAK, 2.2, seed=7, high=5)
    clump(s, 'knob', GOLD, 1.4, amp=0.6, cell=2.0, seed=8, run=lambda u, w: 0.5 - 1.0 * w); dots(s, 'knob', {'top': [(0, 1)], 'front': [(0, 0)]}, GOLD[3])
    # its bowl is lined with red stuff
    for f in ('front', 'back'): art(s, 'cup', f, ['.rrrrrr.', '.rqrrqr.', '.rrrrrr.'], {'r': RED[1], 'q': RED[2]}, at=(0, 1))
    for f in ('left', 'right'): art(s, 'wheel', f, [' ab ', 'bcca', 'accb', ' ba '], {'a': GOLD[1], 'b': GOLD[2], 'c': GOLD[0]})
    for f in ('top', 'bottom', 'front', 'back'): flat(s, 'wheel', GOLD[0], (f,))
    flat(s, 'crank', DARK[2])


@b.paint
def _(s, v):
    # blue lacquer in a frame of dark wood, and a wreath painted on it
    for n in ('case', 'lid'):
        clump(s, n, BLUE, 1.6, amp=0.6, cell=2.8, seed=11 + len(n)); frame(s, n, DARK[1]); frame(s, n, DARK[2], ('top',))
    art(s, 'case', 'front', ['...r..g.r..', '..gyg.rgygr.', '...g..g..g..'], {'r': rgb('d9737f'), 'g': rgb('6f9f72'), 'y': GOLD[2]}, at=(0, 1))
    for f in ('left', 'right'): art(s, 'case', f, ['...cc.....', '..cc......', '...cc..c..'], {'c': CREAM[1]}, at=(1, 1))
    art(s, 'lid', 'top', ['....cc......', '...cc....c..', '...cc.......', '....cc..c...'], {'c': CREAM[1]}, at=(0, 3))
    # within the lid it is evening; in the box there is red felt, and a comb of steel
    flat(s, 'lid', BLUE[0], ('bottom',)); frame(s, 'lid', DARK[1], ('bottom',)); dots(s, 'lid', {'bottom': [(2, 2), (5, 4), (9, 3), (3, 7), (8, 7)]}, CREAM[2])
    clump(s, 'case', RED, 0.8, faces=('top',), amp=0.6, seed=15, light={'top': 0}); frame(s, 'case', DARK[2], ('top',)); art(s, 'case', 'top', ['wvwvwvw'], {'w': rgb('d4d8e0'), 'v': rgb('9ba1ae')}, at=(1, 4))
    clump(s, 'drum', GOLD, 1.4, amp=0.4, seed=16); dots(s, 'drum', {f: [(1, 0), (4, 1)] for f in ('front', 'back', 'top')}, GOLD[3])
    for n, k in (('stage', 17), ('pin', 18), ('thigh', 19), ('shank', 20), ('claw', 21), ('wing', 22), ('pivot', 23)): clump(s, n, GOLD[:3], 1.2, amp=0.5, cell=2.0, seed=k)
    art(s, 'claw', 'top', ['. .'], {}, at=(0, 0)); art(s, 'claw', 'bottom', ['. .'], {}, at=(0, 3)); art(s, 'claw', 'front', ['. .'], {})
    # a moon that turns, with its eye shut
    for f in ('front', 'back'): art(s, 'moon', f, [' ccc ', 'ccc  ', 'cic  ', 'ccc  ', ' ccc '], {'c': CREAM[2], 'i': DARK[1]}, turn=f == 'back')
    flat(s, 'moon', CREAM[1], ('left', 'right', 'top', 'bottom'))
    for f, rows in (('left', [' ', ' ', ' ', ' ', ' ']), ('right', [' ', '.', '.', '.', ' ']), ('top', [' ... ']), ('bottom', [' ... '])): art(s, 'moon', f, rows, {}, turn=False)


SCALE['thrower'] = 16
SCALE['lullabox'] = 16
