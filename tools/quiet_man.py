"""«The quiet hour»: the Night Watchman, an old villager in a greatcoat with a lantern on a pole, and the cart he pulls along: drawers for what is small, an awning, carpets on top, and on the carpets a cat.
Told as the others are (bed_form.py); quiet_mobs.py writes his form and his skin along with theirs."""
from bed_form import SCALE, POSES, Cloth, Knit, Locks, _hash
from px import rgb
from tone import tones
from skin import Skin
from quiet_skin import Mob, pal, flat, art, dots, lay, key, step, spread, Stitch, Down, Grain, Weave, Fur, SIDES, ROUND, CLEAR, BRASS, OAK, AROUND

COAT = tones('0f2523', '1b3a37', '26504a', '33655c', '437c6e', '5c9683', '84b39e', n=9)
FACE = tones('5b3527', '7c4e3b', '9a6750', 'b38069', 'c99a82', 'ddb59e', n=8)
HAIR = tones('6f6d76', '8f8d96', 'adabb3', 'c9c7ce', 'e2e0e4', 'fbfafc', n=9)
CAP = tones('1c2846', '2a3a62', '3c5181', '5470a3', '7391c0', '9db5d8', n=9)
CREAM = tones('83724f', 'a89672', 'cabb96', 'e4d9bc', 'f6efdb', 'fffdf5', n=9)
SCARF = tones('4a130e', '6e211a', '93332a', 'b54a3c', 'cf6a58', 'e3958a', n=9)
IRON = tones('15161d', '24252f', '363845', '4c4e5e', '686b7d', '8a8ea0', 'b5b9c6', n=9)
SPRUCE = tones('24170c', '3a2614', '52381f', '6b4b2b', '866239', 'a17c4c', 'bd9a68', n=9)
FELT = tones('2c2d34', '43444c', '5c5d66', '777881', '93949b', 'b1b2b6', n=9)
FUR = tones('6b3510', '94521d', 'bb7230', 'db9348', 'efb46a', 'f9d69c', 'fff0cf', n=9)
FLAME = pal('d9822b', 'f6b13c', 'ffdf7a', 'fff6cf')
INK = rgb('07060a')

def _nightcap(m, on, high, wide):
    """A nightcap, bent as the hats of the witches are, with a tassel at its tip."""
    m.part('cap', on, (0, high, 0))
    m.box('cap', 'brim', (-4, -2, -4), (8, 2, 8), grow=wide)
    m.box('cap', 'cap', (-3.5, -5, -3.5), (7, 3, 7))
    m.part('cap_b', 'cap', (0, -5, 0), (-14, 0, 14))
    m.box('cap_b', 'cap_b', (-2, -4, -2), (5, 5, 5))
    m.part('cap_c', 'cap_b', (0, -3, 1), (-34, 0, 30))
    m.box('cap_c', 'cap_c', (-1, -4, -1), (3, 5, 3))
    m.part('tassel', 'cap_c', (0.5, -4, 0.5))
    m.box('tassel', 'tassel', (-1, -2, -1), (2, 2, 2))


def _flannel(f):
    """Blue flannel with a stripe of cream round it at every bend, a brim of cream wool, and a tassel of the same."""
    lay(f, 'brim', CREAM, lambda n: Stitch(n, 9, 0.75, 0.2, 0.5), solid=False, shade=0.15, lift=0.02)
    for n, size in (('cap', (7, 3, 7)), ('cap_b', (5, 5, 5)), ('cap_c', (3, 5, 3))): lay(f, n, CAP, Cloth(n, size, (2, 3), 1.0, 0.7, 0.4), lift=0.02)
    lay(f, 'tassel', CREAM, lambda n: Down(n, 9, 0.9))


def _stripes(f):
    for n, y in (('cap', 1), ('cap_b', 2), ('cap_c', 1)):
        for face in ROUND:
            for x in range(f.faces(n)[face][2]): f.put(n, face, x, y, CREAM[(6 if (x + AROUND[face]) % 3 else 5) - {'back': 2, 'left': 1, 'right': 1}.get(face, 0)])


m = Mob('watchman', 128, 128)
# ---- he himself: as the villagers are, but that he has both his hands free
m.part('hips', None, (0, 12, 0))
m.part('body', 'hips', (0, 0, 0), (3, 0, 0))
m.box('body', 'body', (-4, -12, -3), (8, 12, 6))
m.box('body', 'coat', (-4, -12, -3), (8, 12, 6), grow=0.5)
m.box('body', 'scarf', (-4, -13, -3), (8, 3, 6), grow=0.75)
m.part('tails', 'body', (0, 0, 0))
m.box('tails', 'tails', (-4, 0, -3), (8, 8, 6), grow=0.4)                    # (a little within the coat, so that they do not flicker through one another at the belt)
m.part('scarf_end', 'body', (2, -11, -4))
m.box('scarf_end', 'scarf_end', (-1, 0, -0.5), (2, 7, 1))
m.part('head', 'body', (0, -12, 0))
m.box('head', 'head', (-4, -10, -4), (8, 10, 8))
m.part('nose', 'head', (0, -2, 0))
m.box('nose', 'nose', (-1, -1, -6), (2, 4, 2))
m.part('whiskers', 'head', (0, -2, -4))
m.box('whiskers', 'whiskers', (-4, 0, -1), (8, 3, 1))
_nightcap(m, 'head', -8, 0.6)
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'arm_{side}', 'body', (6 * s_, -10, 0))
    m.part(f'leg_{side}', 'hips', (2 * s_, 0, 0))
    if s_ == 1: m.box('arm_l', 'arm', (-2, -2, -2), (4, 12, 4)); m.box('leg_l', 'leg', (-2, 0, -2), (4, 12, 4))
    else: m.box('arm_r', 'arm_', (-2, -2, -2), (4, 12, 4), like='arm', mirror=True); m.box('leg_r', 'leg_', (-2, 0, -2), (4, 12, 4), like='leg', mirror=True)
# what he has in his left hand: a pole taller than himself, and at the top of it a lantern on a hook
m.part('pole', 'arm_l', (0, 9, 0), (45, 0, 0))
m.box('pole', 'pole', (-0.5, -26, -0.5), (1, 40, 1))
m.box('pole', 'hook', (-0.5, -26, -5.5), (1, 1, 5))
m.part('lantern', 'pole', (0, -25, -5))
m.box('lantern', 'lantern', (-2, 2, -2), (4, 5, 4))
m.box('lantern', 'top', (-1, 0, -1), (2, 2, 2))
# and at his belt a clapper: a board, and a ball on a string that strikes it
m.part('clapper', 'body', (-5, -1, -1), (0, 0, 6))
m.box('clapper', 'paddle', (-0.5, 0, -1.5), (1, 6, 3))
m.part('ball', 'clapper', (-1, 1, 0))
m.box('ball', 'ball', (-0.5, 0, -0.5), (1, 2, 1))

# ---- and the cart, which goes after him by itself: it stands with its axle over nought, and looks the way he does
m.part('cart', None, (0, 24, 0))
m.part('box', 'cart', (0, -8, 0), (-3, 0, 0))
m.box('box', 'chest', (-7, -10, -6), (14, 10, 12))
m.box('box', 'rim', (-8, -11, -7), (16, 1, 14))
m.box('box', 'floor', (-8, 0, -7), (16, 1, 14))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'shaft_{side}', 'box', (6 * s_, 0.5, -7), (9, 0, 0))
    m.part(f'wheel_{side}', 'cart', (9 * s_, -7, 0))
    if s_ == 1: m.box('shaft_l', 'shaft', (-0.5, -0.5, -16), (1, 1, 16))
    else: m.box('shaft_r', 'shaft_', (-0.5, -0.5, -16), (1, 1, 16), like='shaft')
    # (a wheel is laid of three boxes that go through one another; of each only that is painted which is not in the next)
    for i, (h, d) in enumerate(((14, 6), (10, 10), (6, 14))):
        if s_ == 1: m.box('wheel_l', f'wheel{i}', (-1, -h // 2, -d // 2), (2, h, d))
        else: m.box('wheel_r', f'wheel{i}_', (-1, -h // 2, -d // 2), (2, h, d), like=f'wheel{i}')
    for z in (-6, 6):
        n = f'post_{side}{"f" if z < 0 else "b"}'
        m.part(n, 'box', (7 * s_, -11, z))
        m.box(n, 'post' if s_ == 1 and z < 0 else n, (-0.5, -12, -0.5), (1, 12, 1), like=None if s_ == 1 and z < 0 else 'post')
m.part('awning', 'box', (0, -23, 0))
m.box('awning', 'awning', (-9, -1, -8), (18, 1, 16))
m.box('awning', 'top_', (-9, -2, -4), (18, 1, 8))
for k, z in enumerate((-8, 8)):
    m.part(f'hem{k}', 'awning', (0, 0, z))
    m.box(f'hem{k}', 'hem' if k == 0 else 'hem_', (-9, 0, 0), (18, 3, 0), like=None if k == 0 else 'hem')
# wares: three carpets in rolls, a night light, a sack
for k, (x, y, z) in enumerate(((-5, -11, 0), (-1, -11, 0), (-3, -15, 0))):
    m.part(f'roll{k}', 'box', (x, y, z))
    m.box(f'roll{k}', f'roll{k}', (-2, -4, -5), (4, 4, 10))
m.part('light', 'box', (4, -11, -3))
m.box('light', 'shade', (-2, -5, -2), (4, 5, 4))
m.part('sack', 'box', (4, -11, 3))
m.box('sack', 'sack', (-2.5, -5, -2.5), (5, 5, 5))
m.box('sack', 'knot', (-1, -7, -1), (2, 2, 2))
# and on the awning a cat, who does not care where he is pulled to
m.part('cat', 'awning', (2, -2, 0), (0, 28, 0))
m.box('cat', 'curl', (-4, -4, -3), (8, 4, 6))
m.part('cat_head', 'cat', (-3, -2, -2), (0, 24, 0))
m.box('cat_head', 'cat_head', (-2.5, -2, -4), (5, 4, 4), grow=0.04)
m.box('cat_head', 'ear', (-2.5, -3, -1), (1, 1, 2)); m.box('cat_head', 'ear_', (1.5, -3, -1), (1, 1, 2), like='ear')
m.part('cat_tail', 'cat', (3, -1, -3), (0, 90, 0))
m.box('cat_tail', 'cat_tail', (-0.5, 0, -0.5), (1, 1, 8))
RIM = ['    bbbbbb    ', '  bboooooobb  ', ' boo  oo  oob ', ' bo   oo   ob ', 'bo o  oo  o ob', 'bo  o oo o  ob', 'booooohhooooob', 'booooohhooooob', 'bo  o oo o  ob', 'bo o  oo  o ob', ' bo   oo   ob ', ' boo  oo  oob ', '  bboooooobb  ', '    bbbbbb    ']


# a drawer of oak: light along its upper edge, dark along its lower, and a knob with a shadow under it. (d the frame, h light, o wood, u dark, g the knob, s its shadow)
FRONT = ['dddddddddddddd', 'dhhhhhddhhhhhd', 'doogooddoogood', 'duusuudduusuud', 'dddddddddddddd', 'dddddddddddddd', 'dhhhhhddhhhhhd', 'doogooddoogood', 'duusuudduusuud', 'dddddddddddddd']
FLANK = ['dddddddddddd', 'dhhhhhhhhhhd', 'doooggoooood', 'duuussuuuuud', 'dddddddddddd'] * 2
# what is woven into the carpets on his cart: a border, and lozenges in it
CARPET = ['c.cc.cc.cc', '.b..aa..b.', '.b.aeea.b.', 'c.cc.cc.cc']


@m.live
def _(f, v):
    g = lambda along, deep=1.0: lambda n: Grain(n, along, 9, deep)
    lay(f, ('head', 'nose'), FACE, (1.8, 0.07), round=0.35, rise=0.04, lift=0.0); lay(f, 'whiskers', HAIR, None, lift=0.1)
    lay(f, 'body', COAT, None)
    lay(f, 'coat', COAT, Cloth('coat', (8, 12, 6), (3, 4), 0.9, 0.8, 0.5), solid=False); lay(f, 'tails', COAT, Cloth('tails', (8, 8, 6), (2, 4), 1.2, 0.8, 0.4, start=0.4), solid=False)
    lay(f, 'arm', COAT, Cloth('arm', (4, 12, 4), (2, 3), 1.0, 0.8, 0.5, hem=False), lift=0.03); lay(f, 'leg', FELT, (1.6, 0.09), lift=-0.02)
    lay(f, ('scarf', 'scarf_end'), SCARF, lambda n: Stitch(n, 9, 0.8, 0.35, 0.5), solid=False)
    _flannel(f)
    lay(f, ('top', 'hook', 'lantern', 'ball'), IRON, (1.6, 0.08), round=0.4, contrast=1.1, shade=0.1, solid=False); lay(f, 'pole', SPRUCE, g('y', 1.3), lift=0.05); lay(f, 'paddle', OAK, g('y'))
    lay(f, ('chest', 'rim', 'floor'), SPRUCE, g('x', 0.9), shade=0.2); lay(f, 'shaft', SPRUCE, g('z'), lift=0.05); lay(f, 'post', SPRUCE, g('y'), lift=0.05)
    lay(f, ('wheel0', 'wheel1', 'wheel2'), IRON, (1.6, 0.09), shade=0.1)
    lay(f, ('awning', 'top_', 'hem'), CREAM, None, shade=0.0)
    for k, ramp in enumerate((SCARF, CAP, COAT)): lay(f, f'roll{k}', ramp, lambda n: Weave(n, 9, 0.5, 0, 0, 0.4), round=0.6, shade=0.25, lift=0.02)
    lay(f, 'shade', CREAM, None); lay(f, 'sack', OAK, lambda n: Weave(n, 9, 0.22, 5, 1.6, 0.45), round=0.5, lift=0.08); lay(f, 'knot', OAK, lambda n: Weave(n, 9, 0.2, 2, 1.2, 0.4), lift=0.04)
    lay(f, 'curl', FUR, Fur('curl', (8, 4, 6), 3, (2, 3), deep=0.6), round=0.5, shade=0.2); lay(f, 'cat_head', FUR, lambda n: Down(n, 9, 0.6), shade=0.15, lift=0.04); lay(f, ('ear', 'cat_tail'), FUR, None, shade=0.1)
    f.paint(tidy=False)

    # his face is that of any old villager: one brow, eyes that have seen many nights, creases beside them; and white whiskers, which not all of them have
    art(f, 'head', 'front', ['........', '.23.323.', '........', 'h45hh54h', '1wk32kw1', '23....32', '..1..1..'], key(FACE, h=HAIR[5], w=rgb('f4f1ec'), k=INK), at=(0, 3))
    for x in range(1, 7): f.put('head', 'front', x, 6, HAIR[(6, 5, 7, 7, 5, 6)[x - 1]])
    hair = Locks('hair', (8, 10, 8), 4, (1, 3), 9, 1.2, 1.0, 0.6, 0.5, ragged=False)
    spread(f, 'head', ('left', 'right', 'back'), HAIR, hair, 4.6, lambda face, x, y: y < 8 and (face == 'back' or (x if face == 'right' else 7 - x) < 5 - (1 if y > 6 else 0)))
    for face, x0, turn in (('left', 2, False), ('right', 4, True)): art(f, 'head', face, ['34', '25', '13'], key(FACE), at=(x0, 5), turn=turn)          # (an ear)
    art(f, 'nose', 'front', ['56', '45', '56', '34'], key(FACE)); f.put('nose', 'front', 1, 2, rgb('c98273')); f.put('nose', 'front', 0, 2, rgb('b9705f'))
    for face in ('front', 'back'): art(f, 'whiskers', face, [' 675768 '.replace('8 ', '7 '), '56786857', '4 565 45'], key(HAIR))
    flat(f, 'whiskers', HAIR[7], ('top',)); flat(f, 'whiskers', CLEAR, ('bottom',)); art(f, 'whiskers', 'left', [' ', '5', '4'], key(HAIR)); art(f, 'whiskers', 'right', [' ', '5', '4'], key(HAIR))

    # the coat, of loden: open at the neck, a row of buttons on each side, a pocket under each, a belt; a seam down its back
    flat(f, 'coat', CLEAR, ('bottom', 'top')); flat(f, 'tails', CLEAR, ('bottom', 'top'))
    for y in range(2, 10): step(f, 'coat', 'front', 4, y, -3); step(f, 'coat', 'front', 3, y, 1); step(f, 'coat', 'back', 4, y, -2)
    for y in range(8): step(f, 'tails', 'front', 4, y, -4); step(f, 'tails', 'front', 3, y, 1); step(f, 'tails', 'back', 4, y, -3 if y > 1 else -1)
    for y in (4, 7):
        for x in (2, 5): f.put('coat', 'front', x, y, BRASS[7]); step(f, 'coat', 'front', x, y + 1, -2)
    for x in (0, 1, 6, 7): f.put('tails', 'front', x, 1, COAT[6 if x % 3 else 5]); f.put('tails', 'front', x, 2, COAT[1])                    # (flaps)
    LEATHER = key(SPRUCE, g=BRASS[6], G=BRASS[8], b=BRASS[4])
    for face in ROUND: art(f, 'coat', face, ['55655546' if face in ('front', 'back') else '556554', '33233323' if face in ('front', 'back') else '332333'], LEATHER, at=(0, 10))
    art(f, 'coat', 'front', ['Gg', 'gb'], LEATHER, at=(3, 10)); f.put('coat', 'front', 6, 10, SPRUCE[1])
    for face in ROUND:
        for x in range(f.faces('tails')[face][2]): f.put('tails', face, x, 6, COAT[5 if x % 2 else 2]); f.put('tails', face, x, 7, COAT[1 if x % 3 else 2])       # (a seam round the hem)
    # sleeves: a patch of leather at the elbow, a cuff with a button; and old hands
    art(f, 'arm', 'back', ['5656', '4545', '3434'], LEATHER, at=(0, 4))
    for face in ROUND:
        for x in range(4):
            f.put('arm', face, x, 8, COAT[(7, 6, 7, 5)[x] - (1 if face == 'back' else 0)]); step(f, 'arm', face, x, 7, -2)
            for y in (9, 10, 11): f.put('arm', face, x, y, FACE[(5, 4, 3)[y - 9] - (1 if x in (0, 3) else 0) - (1 if y == 11 and x % 2 else 0)])
    f.put('arm', 'left', 1, 8, BRASS[6]); art(f, 'arm', 'bottom', ['2322', '1211', '2322', '1211'], key(FACE))
    # trousers, and boots of felt with a seam, a fold and a sole
    for face in ROUND:
        for x in range(4):
            for y in range(6): f.put('leg', face, x, y, COAT[max(0, (3 if (x + y // 2) % 3 else 2) - (1 if face == 'back' else 0) - (1 if y == 5 else 0))])
            f.put('leg', face, x, 6, FELT[7 if x % 2 else 6]); f.put('leg', face, x, 7, FELT[2]); f.put('leg', face, x, 11, FELT[0 if x % 2 else 1])
    for y in (8, 9, 10): step(f, 'leg', 'front', 1, y, 1); step(f, 'leg', 'back', 1, y, -2)
    flat(f, 'leg', FELT[0], ('bottom',))
    # his scarf, knitted, with stripes, and a fringe to it
    for face in ROUND:
        for x in range(f.faces('scarf')[face][2]):
            if f.strip_x('scarf', face, x) % 5 == 2:
                for y in range(3): f.put('scarf', face, x, y, CREAM[(6, 5, 6)[y] - (1 if face != 'front' else 0)])
        for x in range(f.faces('scarf_end')[face][2]):
            f.put('scarf_end', face, x, 3, CREAM[6 - x]); f.put('scarf_end', face, x, 5, CREAM[5 + x]); f.put('scarf_end', face, x, 6, (CREAM[4], SCARF[2])[(x + (1 if face == 'back' else 0)) % 2])
    _stripes(f)

    # the lantern: iron with rivets, and behind its glass a light
    for face in ROUND: art(f, 'lantern', face, ['5675', '4ab3', '4cb3', '4ab2', '2321'], key(IRON, a=FLAME[1], b=FLAME[2], c=FLAME[3]))
    art(f, 'lantern', 'top', ['3453', '4664', '4664', '3453'], key(IRON)); art(f, 'top', 'top', ['56', '67'], key(IRON)); art(f, 'ball', 'front', ['7', '3'], key(IRON)); art(f, 'ball', 'left', ['5', '2'], key(IRON))
    for y in (2, 9, 17, 26, 33):                                                     # (rings of cord about the pole, where he holds it)
        for face in ROUND: f.put('pole', face, 0, y, CREAM[2] if y > 20 else SPRUCE[1])

    # ---- the cart, of spruce and oak, with drawers in it
    wood = Grain('drawers', 'x', 9, 1.2)
    for face, rows in (('front', FRONT), ('back', FRONT), ('left', FLANK), ('right', FLANK)):
        less = {'back': 1, 'left': 0, 'right': 0, 'front': 0}[face]
        for y, row in enumerate(rows):
            for x, c in enumerate(row):
                w = wood.push('front', x, y, 14, 10, None)
                f.put('chest', face, x, y, SPRUCE[max(0, min(8, int(round(2.4 + w * 0.8 - less))))] if c == 'd' else {'g': BRASS[7 if x % 2 else 6], 's': OAK[1]}.get(c) or OAK[max(0, min(8, int(round({'h': 5.8, 'o': 4.6, 'u': 3.2}[c] + w * 0.9 - less))))])
    for n in ('rim', 'floor'):
        for x in range(16):
            for y in (0, 4, 5, 9, 10, 13): step(f, n, 'top', x, y, -2 if y in (4, 9) else 1)
        dots(f, n, {'top': [(0, 2), (15, 2), (0, 7), (15, 7), (0, 11), (15, 11)], 'front': [(0, 0), (15, 0), (8, 0)], 'back': [(0, 0), (15, 0), (8, 0)]}, IRON[6])
    for i, (h, d) in enumerate(((14, 6), (10, 10), (6, 14))):
        for face in ('left', 'right'):
            fx, fy, fw, fh = f.faces(f'wheel{i}')[face]
            for y in range(fh):
                for x in range(fw):
                    q, r = x + 7 - d // 2, y + 7 - h // 2; mid = 2 <= q <= 11 and 2 <= r <= 11
                    c = RIM[r][q]; lit = (13 - q + 13 - r) / 26 if face == 'left' else (q + 13 - r) / 26              # (light from above)
                    n = _hash(q, r, 77)
                    f.px[fx + x, fy + y] = CLEAR if c == ' ' or mid != (i == 1) else IRON[int(2 + 4 * lit + 1.4 * n)] if c == 'b' else BRASS[5 + (1 if r == 6 else -1)] if c == 'h' else OAK[int(2.4 + 3.2 * lit + 2.2 * n)]
        for face in ('top', 'front', 'back', 'bottom'):
            fw, fh = f.faces(f'wheel{i}')[face][2:]
            for y in range(fh):
                for x in range(fw): f.put(f'wheel{i}', face, x, y, IRON[{'top': 6, 'front': 4, 'back': 3, 'bottom': 1}[face] - (0 if x else 1) + (1 if y % 3 == 0 else 0)])
    # the awning is of wool, white and blue, and sags between its posts; its hem hangs in scallops, bound with tape
    for n in ('awning', 'top_', 'hem'):
        for face in SIDES:
            fx, fy, fw, fh = f.faces(n)[face]
            for y in range(fh):
                for x in range(fw):
                    k = x // 3 % 2 if face in ('front', 'back', 'top', 'bottom') else 1 if face == 'left' else 0; a = x % 3
                    t = {'top': 6.4, 'bottom': 2.4, 'front': 5.4, 'back': 4.4, 'left': 5.0, 'right': 5.0}[face] + (0.7 if a == 0 else -0.8 if a == 2 else 0) + (_hash(x, y // 2, 9 + len(n)) - 0.5) * 1.6
                    if n == 'hem': t = 6.2 - y * 1.0 + (0.5 if a == 1 else -0.4) - (0.8 if face == 'back' else 0)
                    if n == 'top_' and face == 'top' and y in (0, 7): t -= 1.2
                    f.px[fx + x, fy + y] = CLEAR if n == 'hem' and y == 2 and a != 1 else (CAP if k else CREAM)[max(0, min(8, int(round(t))))]
    # carpets, rolled, each with what is woven into it; at their ends one sees how they are wound
    for k, ramp in enumerate((SCARF, CAP, COAT)):
        n = f'roll{k}'; o = (BRASS, SCARF, BRASS)[k]; paint = {'c': CREAM[6], 'b': o[5], 'a': ramp[7], 'e': o[7]}
        for face in ('left', 'right'): art(f, n, face, CARPET, paint)
        art(f, n, 'top', [''.join(r) for r in zip(*CARPET)], paint)
        for face in ('front', 'back'): art(f, n, face, ['5665', '6c34', '63c4', '4433'], {**key(ramp), 'c': CREAM[5]})
    # a night light: a paper shade in ribs, with stars pricked in it
    for face in ROUND: art(f, 'shade', face, ['4353', 'bcba', 'babb', 'bbca', '3242'], key(SPRUCE, a=FLAME[0], b=FLAME[1], c=FLAME[3]))
    art(f, 'shade', 'top', ['3453', '4bb4', '4bb4', '3453'], key(SPRUCE, b=FLAME[2]))
    # the cat: a red one, with stripes, and his eyes are shut
    for x in range(8):
        for y in range(6):
            if (x + (1 if y in (0, 5) else 0)) % 3 == 1: step(f, 'curl', 'top', x, y, -3)
        for face in ('front', 'back'):
            for y in (0, 1, 2):
                if x % 3 == 1: step(f, 'curl', face, x, y, -3)
            f.put('curl', face, x, 3, FUR[7 if x % 2 else 6])
    art(f, 'cat_head', 'front', ['.2.2.', '2...2', '67p76', '.787.'], key(FUR, p=rgb('c9705c'))); art(f, 'cat_head', 'top', ['.2.2.', '.2.2.'], key(FUR), at=(0, 1)); flat(f, 'ear', FUR[2]); art(f, 'ear', 'top', ['5', '4'], key(FUR))
    for z in (1, 3, 5): f.put('cat_tail', 'top', 0, z, FUR[2]); f.put('cat_tail', 'left', z, 0, FUR[1]); f.put('cat_tail', 'right', 7 - z, 0, FUR[1])


def glow(sk):
    """Two lights he has about him."""
    g = Skin(sk.w, sk.h); g.boxes = dict(sk.boxes)
    for n in ('lantern', 'shade'):
        for f in ROUND:
            fx, fy, fw, fh = g.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    if sk.px[fx + x, fy + y] in (FLAME if n == 'lantern' else FLAME[2:]): g.px[fx + x, fy + y] = sk.px[fx + x, fy + y]
    return g


m.glow = glow
SCALE['watchman'] = 8
POSES['watchman'] = [{'cart': {'move': (0, 0, 26)}, 'arm_l': {'rot': (-45, 0, 0)}, 'arm_r': {'rot': (20, 0, 0)}}]

# ================================================================== what one can wear oneself
# his cap, for a head as people have them; and a mask of silk with somebody else's shut eyes on it, tied behind with a ribbon. (Over the hair: that lies half a texel off the head)
m = Mob('nightcap', 64, 32)
_nightcap(m, None, -6, 0.75)


@m.live
def _(f, v):
    _flannel(f)
    f.paint(tidy=False)
    _stripes(f)


SILK = pal('17122b', '2a2248', '3e3464', '5a4e88')
m = Mob('sleep_mask', 64, 32)
m.part('mask', None, (0, 0, 0))
m.box('mask', 'mask', (-4, -6, -4), (8, 3, 8), grow=0.75)


@m.paint
def _(s, v):
    flat(s, 'mask', CLEAR)
    art(s, 'mask', 'front', ['kPPPPPPk', 'pggppggp', 'pdp  pdp'], {'k': SILK[1], 'P': SILK[3], 'p': SILK[2], 'd': SILK[1], 'g': rgb('ecca78')})
    for f in ('left', 'right', 'back'): art(s, 'mask', f, ['........', 'rrrrrrrr', '........'], {'r': rgb('6b4f86')})
