"""«The quiet hour»: two guards that are made after the Night Watchman's plans. The pillow thrower, put together out of a bed and a pair of braces, and the box that sings one to sleep and stands
on the feet of a bird. Told as the others are (bed_form.py); quiet_mobs.py writes their forms and skins along with theirs."""
from bed_form import SCALE, POSES
from px import rgb
from tone import tones
from quiet_skin import Mob, flat, art, dots, lay, key, step, Grain, SIDES, ROUND, CLEAR, BRASS, OAK, BOG

RED = tones('3d0f12', '5f181a', '842524', 'a8372f', 'c4524a', 'dc7a6c', n=8)
IVORY = tones('8f8061', 'b3a37f', 'cfc09c', 'e6dcc2', 'f7f1e0', 'fffdf4', n=8)
LACQUER = tones('121a34', '1f2d55', '2f4577', '45629c', '6484ba', '8fabd6', 'cadcf0', n=9)
STEEL = tones('5d6472', '838a99', 'aab0bd', 'd4d8e0', 'f4f6fa', n=7)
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
m.box('wheel', 'wheel', (-0.5, -2, -2), (1, 4, 4), grow=-0.04)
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


@m.live
def _(f, v):
    for n, along in (('plate', 'x'), ('stem', 'y'), ('cheek', 'x'), ('arm', 'y'), ('beam', 'y'), ('cross', 'x'), ('cup', 'x')): lay(f, n, OAK, lambda q, a=along: Grain(q, a), lift=0.04)
    lay(f, ('knob', 'wheel'), BRASS, (2.0, 0.06), round=0.8, contrast=1.2, rise=0.0, shade=0.2)
    lay(f, 'crank', BOG, lambda q: Grain(q, 'x'))
    f.paint(tidy=False)
    w = key(OAK, k=OAK[0], b=BRASS[6], d=BRASS[2])
    # its foot is of three boards, nailed
    for x in range(10):
        for y, by in ((3, -4), (6, -4), (2, 1), (7, 1)): step(f, 'plate', 'top', x, y, by)
    dots(f, 'plate', {'top': [(0, 1), (9, 1), (0, 4), (9, 4), (0, 8), (9, 8)]}, BRASS[5]); dots(f, 'plate', {'top': [(0, 0), (9, 0), (0, 5), (9, 5), (0, 7), (9, 7)]}, OAK[1])
    for face in ROUND:
        for x in range(10): step(f, 'plate', face, x, 1, -2 if x % 4 else -3)
    # what is turned on a lathe has rings: a light one and a dark one under it
    for n, rings in (('stem', ((0, -3), (1, 2), (4, -2))), ('arm', ((0, -3), (1, 2), (2, -1), (6, 2), (7, -3)))):
        for face in ROUND:
            for x in range(f.faces(n)[face][2]):
                for y, by in rings: step(f, n, face, x, y, by)
    # a strap of brass about the block, and bolts where the fork is joined
    for face in ROUND: art(f, 'cheek', face, ['5', '4', '2'] if face in ('front', 'right') else ['4', '3', '1'], key(BRASS), at=(2, 0)); art(f, 'cheek', face, ['6', '5', '3'] if face in ('front', 'right') else ['5', '4', '2'], key(BRASS), at=(3, 0))
    for face in ('front', 'back'): art(f, 'cross', face, ['b............b', 'd............d'], w)
    # the knobs: a light on each, and dark beneath
    for face in ROUND: art(f, 'knob', face, ['575', '464', '232'] if face in ('front', 'right') else ['465', '354', '121'], key(BRASS))
    art(f, 'knob', 'top', ['565', '687', '576'], key(BRASS)); art(f, 'knob', 'bottom', ['121'] * 3, key(BRASS))
    # its bowl is lined with red velvet, in ribs
    for face in ('front', 'back'): art(f, 'cup', face, ['646464', '535353', '424242'] if face == 'front' else ['535353', '424242', '313131'], key(RED), at=(1, 1))
    for face in ('left', 'right'): art(f, 'wheel', face, [' 64 ', '5236', '4125', ' 43 '], key(BRASS))
    for face in ('top', 'bottom', 'front', 'back'): art(f, 'wheel', face, ['3', '5', '4', '2'] if face in ('front', 'back') else ['5', '6', '6', '5'] if face == 'top' else ['1'] * 4, key(BRASS))


# a wreath, as the villagers paint them on their chests: two flowers, and leaves between them. (p, P a petal, y the heart of it, g, G a leaf)
WREATH = ['..P......P..', '.pyP.gG.pyP.', '..pG.....pg.']
# and within the lid it is evening: stars, a hill, and on it a house where somebody is still up
EVENING = ['111111111111', '111211111211', '1121w1111111', '1w1111111w11', '222211w12222', '233222222332', '33w333333333', '444433344444', 'kk4444kkkk44', 'kkkkkkkhkkkk']


@b.live
def _(f, v):
    lay(f, ('case', 'lid'), LACQUER, (2.4, 0.07), round=0.2, contrast=0.7, shade=0.18, lift=-0.16)
    lay(f, ('drum', 'stage', 'pin', 'thigh', 'shank', 'claw', 'pivot', 'wing'), BRASS, (1.8, 0.08), round=0.6, contrast=1.1, rise=0.0, shade=0.25)
    lay(f, 'moon', IVORY, (2.0, 0.06), round=0.3, shade=0.0, lift=0.1)
    f.paint(tidy=False)
    # blue lacquer: light lies across one corner of it, aslant
    for n, faces in (('case', ROUND), ('lid', ('top',))):
        for face in faces:
            fw, fh = f.faces(n)[face][2:]
            for y in range(fh):
                for x in range(fw):
                    d = x + (fh - 1 - y if face == 'top' else y)
                    if d in (2, 3, 5): step(f, n, face, x, y, 2 if d < 5 else 1)
    # in a frame of dark oak, whose corners are worn, with a corner of brass to each
    g = Grain('frame', 'x', 9, 1.2)
    for n in ('case', 'lid'):
        for face in SIDES:
            fw, fh = f.faces(n)[face][2:]
            for y in range(fh):
                for x in range(fw):
                    edge = min(x, fw - 1 - x) == 0 or min(y, fh - 1 - y) == 0
                    if edge:
                        q = 4 + (1 if face == 'top' else -2 if face in ('bottom', 'back') else 0) + g.push('front', x if y in (0, fh - 1) else y, 0 if y == 0 else 1 if y == fh - 1 else 2 if x == 0 else 3, 12, 4, None) * 9 / 9
                        f.put(n, face, x, y, BOG[max(0, min(8, int(round(q))))])
            if n == 'case' and face in ROUND: dots(f, n, {face: [(0, 0), (fw - 1, 0), (0, fh - 1), (fw - 1, fh - 1)]}, BRASS[5 if face in ('front', 'right') else 4]); dots(f, n, {face: [(1, 0), (fw - 2, 0), (0, 1), (fw - 1, 1)]}, BRASS[3])
    paint = {'p': rgb('b8505f'), 'P': rgb('e08a92'), 'y': BRASS[7], 'g': rgb('4f7f55'), 'G': rgb('86b27c'), 'c': IVORY[6], 'C': IVORY[4]}
    art(f, 'case', 'front', WREATH, paint, at=(0, 1)); art(f, 'case', 'back', ['..G.gP.g...', '.g.pyP..G..', '....p......'], paint, at=(0, 1))
    for face in ('left', 'right'): art(f, 'case', face, ['...cc.....', '..cC....c.', '..cc......', '...cc.c...'], paint, at=(0, 1))
    art(f, 'lid', 'top', ['....cCC.....', '...cc....c..', '...cC.......', '...cC.......', '...ccC......', '....ccc.c...'], paint, at=(0, 2))
    # within
    sky = tones('141a3c', '1f2856', '323a78', '5a4f90', '8f6a9c', n=5)
    for y in range(1, 9):
        for x in range(1, 11): f.put('lid', 'bottom', x, y, {**{str(q + 1): c for q, c in enumerate(sky)}, '4': sky[3], 'w': IVORY[7], 'k': rgb('0b0d1e'), 'h': BRASS[7]}[EVENING[9 - y][x]])
    # the box itself is lined with red felt; a comb of steel lies in it, and the drum plucks that with its pins
    for y in range(1, 9):
        for x in range(1, 11): f.put('case', 'top', x, y, RED[(3, 4, 2, 3, 4, 3, 2)[(x * 3 + y * 5) % 7]])
    art(f, 'case', 'top', ['6353635', '4242424', '1111111'], key(STEEL, **{'1': RED[0]}), at=(1, 4))
    for face in ('front', 'back', 'top'): art(f, 'drum', face, ['.8..8.', '...8..'], key(BRASS))
    # feet of a bird
    for face in ROUND:
        for x in range(f.faces('shank')[face][2]): f.put('shank', face, x, 0, BRASS[2]); f.put('shank', face, x, 2, BRASS[6 if face == 'front' else 4])
        for x in range(2): f.put('thigh', face, x, 0, BRASS[6 - x]); f.put('thigh', face, x, 2, BRASS[2])
    art(f, 'claw', 'top', ['7 6', '6.5', '545', '.4.'], key(BRASS)); art(f, 'claw', 'bottom', ['...', '...', '...', '. .'], {}); art(f, 'claw', 'front', ['4 4'], key(BRASS))
    # a moon that turns, with its eye shut
    for face in ('front', 'back'): art(f, 'moon', face, [' 566 ', '567  ', '4i6  ', '456  ', ' 345 '], key(IVORY, i=BOG[2]), turn=face == 'back')
    flat(f, 'moon', IVORY[4], ('left', 'right', 'top', 'bottom'))
    for face, rows in (('left', [' '] * 5), ('right', [' ', '.', '.', '.', ' ']), ('top', [' ... ']), ('bottom', [' ... '])): art(f, 'moon', face, rows, {})


SCALE['thrower'] = 16
SCALE['lullabox'] = 16
