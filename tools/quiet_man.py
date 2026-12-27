"""«The quiet hour»: the Night Watchman, an old villager in a greatcoat with a lantern on a pole, and the cart he pulls along: drawers for what is small, an awning, carpets on top, and on the carpets a cat.
Told as the others are (bed_form.py); quiet_mobs.py writes his form and his skin along with theirs."""
from bed_form import SCALE, POSES
from px import rgb
from skin import Skin
from quiet_skin import Mob, pal, clump, flat, art, both, cut, dots, planks, frame, SIDES, ROUND, CLEAR

COAT = pal('1b3a37', '26504a', '33655c', '437c6e')
FACE = pal('8d5f4b', 'a87359', 'bd8b72')
HAIR = pal('a19fa6', 'c4c2c8', 'e2e0e4')
CAP = pal('34466f', '435a8a', '5673a6')
CREAM = pal('c9bb9b', 'e2d7bd', 'f3ecd9')
SCARF = pal('80291f', 'a33a2b', 'bf5140')
GOLD = pal('a8761f', 'd1a02f', 'eec755')
IRON = pal('2b2c36', '3c3e4b', '55586a')
SPRUCE = pal('4a331d', '5f4427', '735332', '86633d')
OAK = pal('7a6038', '957648', 'ad8c56', 'c2a16a')
FELT = pal('55565f', '6d6e77', '87888f')
FUR = pal('a95f24', 'cc7d35', 'e29f55', 'f3d3a4')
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


def _flannel(s):
    clump(s, 'brim', CREAM, 1.2, amp=0.6, cell=2.6, seed=11)
    for n, b, k in (('cap', 1.2, 12), ('cap_b', 1.4, 13), ('cap_c', 1.5, 14)):
        clump(s, n, CAP, b, amp=0.6, cell=2.6, seed=k)
        for f in ROUND:
            for x in range(s.faces(n)[f][2]): s.put(n, f, x, 1 if n != 'cap_b' else 2, CREAM[1])
    clump(s, 'tassel', CREAM, 1.6, amp=0.4, seed=15)


m = Mob('watchman', 128, 128)
# ---- he himself: as the villagers are, but that he has both his hands free
m.part('hips', None, (0, 12, 0))
m.part('body', 'hips', (0, 0, 0), (3, 0, 0))
m.box('body', 'body', (-4, -12, -3), (8, 12, 6))
m.box('body', 'coat', (-4, -12, -3), (8, 12, 6), grow=0.5)
m.box('body', 'scarf', (-4, -13, -3), (8, 3, 6), grow=0.75)
m.part('tails', 'body', (0, 0, 0))
m.box('tails', 'tails', (-4, 0, -3), (8, 8, 6), grow=0.5)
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
m.box('cat_head', 'cat_head', (-2.5, -2, -4), (5, 4, 4))
m.box('cat_head', 'ear', (-2.5, -3, -1), (1, 1, 2)); m.box('cat_head', 'ear_', (1.5, -3, -1), (1, 1, 2), like='ear')
m.part('cat_tail', 'cat', (3, -1, -3), (0, 90, 0))
m.box('cat_tail', 'cat_tail', (-0.5, 0, -0.5), (1, 1, 8))
RIM = ['    bbbbbb    ', '  bboooooobb  ', ' boo  oo  oob ', ' bo   oo   ob ', 'bo o  oo  o ob', 'bo  o oo o  ob', 'booooohhooooob', 'booooohhooooob', 'bo  o oo o  ob', 'bo o  oo  o ob', ' bo   oo   ob ', ' boo  oo  oob ', '  bboooooobb  ', '    bbbbbb    ']


@m.paint
def _(s, v):
    # his face is that of any old villager: one brow, eyes that have seen many nights, a nose; and white whiskers, which not all of them have
    clump(s, 'head', FACE, 1.4, amp=0.6, cell=3.0, seed=1, run=lambda u, w: 0.4 - 0.8 * w)
    art(s, 'head', 'front', ['.hhhhhh.', 'dwk..kwd', '.dd..dd.'], {'h': HAIR[1], 'w': rgb('f4f1ec'), 'k': INK, 'd': FACE[0]}, at=(0, 5))
    for f in ('left', 'right', 'back'):
        clump(s, 'head', HAIR, 0.9, faces=(f,), amp=0.8, cell=2.2, seed=2, light={'back': -0.3})
    for f in ('left', 'right'):
        x0 = 0 if f == 'left' else 5
        for y in range(10):
            for x in range(3): s.put('head', f, x0 + x, y, FACE[1 if (x + y) % 5 else 0])
        for y in range(8, 10):
            for x in range(8): s.put('head', f, x, y, FACE[1])
    clump(s, 'nose', FACE, 1.6, amp=0.4, seed=3); dots(s, 'nose', {'front': [(0, 3), (1, 3)]}, FACE[0])
    clump(s, 'whiskers', HAIR, 1.6, amp=0.7, cell=2.0, seed=4)
    for f in ('front', 'back'): art(s, 'whiskers', f, [' ...... ', '........', '...  ...'], {})
    for f in ('left', 'right', 'top', 'bottom'): flat(s, 'whiskers', CLEAR if f == 'bottom' else HAIR[1], (f,))
    art(s, 'whiskers', 'left', [' ', '.', '.'], {}); art(s, 'whiskers', 'right', [' ', '.', '.'], {})
    # the coat: buttons, a belt, a dark hem
    clump(s, 'body', COAT, 1.0, amp=0.6, seed=5); clump(s, 'arm', COAT, 1.6, amp=0.7, cell=2.8, seed=6, run=lambda u, w: 0.4 - 0.8 * w)
    clump(s, 'coat', COAT, 1.7, amp=0.7, cell=3.0, seed=7, run=lambda u, w: 0.5 - 1.0 * w); clump(s, 'tails', COAT, 1.4, amp=0.7, cell=3.0, seed=8, run=lambda u, w: 0.4 - 1.0 * w)
    flat(s, 'coat', CLEAR, ('bottom', 'top')); flat(s, 'tails', CLEAR, ('bottom', 'top'))
    for f in ROUND:
        fw = s.faces('coat')[f][2]
        for x in range(fw):
            s.put('coat', f, x, 10, SPRUCE[0]); s.put('coat', f, x, 11, SPRUCE[1]); s.put('tails', f, x, 7, COAT[0])
    for y in range(8): s.put('tails', 'front', 4, y, COAT[0])
    for y in (4, 6, 8):
        for x in (2, 5): s.put('coat', 'front', x, y, GOLD[2])
    art(s, 'coat', 'front', ['gg', 'gg'], {'g': GOLD[1]}, at=(3, 10))
    # his hands, and a cuff to each sleeve; felt boots
    for f in ROUND:
        for x in range(4):
            s.put('arm', f, x, 8, COAT[3]); s.put('arm', f, x, 9, FACE[1 if x % 3 else 2]); s.put('arm', f, x, 10, FACE[1]); s.put('arm', f, x, 11, FACE[0])
    flat(s, 'arm', FACE[0], ('bottom',))
    clump(s, 'leg', COAT, 0.6, amp=0.4, seed=9)
    for f in ROUND:
        for x in range(4):
            for y in range(6, 12): s.put('leg', f, x, y, FELT[2 if y == 6 else 0 if y == 11 else 1])
    flat(s, 'leg', FELT[0], ('bottom',))
    for n in ('scarf', 'scarf_end'): clump(s, n, SCARF, 1.2, amp=0.6, cell=2.4, seed=10)
    for f in ROUND:
        for x in range(s.faces('scarf')[f][2]):
            if (s.strip_x('scarf', f, x)) % 5 == 2:
                for y in range(3): s.put('scarf', f, x, y, CREAM[1])
        for x in range(s.faces('scarf_end')[f][2]): s.put('scarf_end', f, x, 3, CREAM[1]); s.put('scarf_end', f, x, 6, CREAM[1])
    # his cap: cream and blue by turns
    _flannel(s)
    # the lantern: iron, and a light in it
    flat(s, 'top', IRON[1]); flat(s, 'top', IRON[2], ('top',)); flat(s, 'hook', IRON[1]); flat(s, 'lantern', IRON[1])
    for f in ROUND: art(s, 'lantern', f, ['iiii', 'iabi', 'icbi', 'iabi', 'jjjj'], {'i': IRON[1], 'j': IRON[0], 'a': FLAME[1], 'b': FLAME[2], 'c': FLAME[3]})
    clump(s, 'pole', SPRUCE, 1.6, amp=0.8, cell=2.4, seed=16, grain=(1, 0.5)); clump(s, 'paddle', OAK, 2.0, amp=0.6, seed=17); flat(s, 'ball', IRON[2])
    # ---- the cart: spruce, with drawers in it, and a knob to each
    planks(s, 'chest', SPRUCE, 1.6, seed=21); planks(s, 'rim', SPRUCE, 2.4, seed=22); planks(s, 'floor', SPRUCE, 1.6, seed=23)
    for f in ('front', 'back'): art(s, 'chest', f, ['dddddddddddddd', 'doooooddoooood', 'doogooddoogood', 'doooooddoooood', 'dddddddddddddd', 'dddddddddddddd', 'doooooddoooood', 'doogooddoogood', 'doooooddoooood', 'dddddddddddddd'], {'d': SPRUCE[0], 'o': OAK[1], 'g': GOLD[2]})
    for f in ('left', 'right'): art(s, 'chest', f, ['dddddddddddd', 'dooooooooood', 'dooooggooood', 'dooooooooood', 'dddddddddddd'] * 2, {'d': SPRUCE[0], 'o': OAK[1], 'g': GOLD[2]})
    for i, (h, d) in enumerate(((14, 6), (10, 10), (6, 14))):
        flat(s, f'wheel{i}', IRON[1]); flat(s, f'wheel{i}', IRON[2], ('top',)); flat(s, f'wheel{i}', IRON[0], ('bottom',))
        for f in ('left', 'right'):
            fx, fy, fw, fh = s.faces(f'wheel{i}')[f]
            for y in range(fh):
                for x in range(fw):
                    q, r = x + 7 - d // 2, y + 7 - h // 2; mid = 2 <= q <= 11 and 2 <= r <= 11
                    c = RIM[r][q]
                    s.px[fx + x, fy + y] = CLEAR if c == ' ' or mid != (i == 1) else {'b': IRON[1], 'o': OAK[1], 'h': GOLD[0]}[c]
    clump(s, 'shaft', SPRUCE, 2.2, amp=0.6, seed=24, grain=(0.5, 1)); clump(s, 'post', SPRUCE, 1.8, amp=0.6, seed=25, grain=(1, 0.5))
    # the awning is of wool, white and blue; its hem hangs in scallops
    for n in ('awning', 'top_', 'hem'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    k = x // 3 % 2 if f in ('front', 'back', 'top', 'bottom') else 1 if f == 'left' else 0
                    low = f == 'bottom' or n == 'hem' and y == 2 or f in ('front', 'back') and n != 'hem' and fh == 1
                    s.px[fx + x, fy + y] = CLEAR if n == 'hem' and y == 2 and x % 3 != 1 else CAP[1 if low else 2] if k else CREAM[1 if low else 2]
    for k, tones in enumerate((SCARF, CAP, COAT[1:])):
        clump(s, f'roll{k}', tones, 1.0, amp=0.7, cell=2.6, seed=31 + k)
        for f in ('front', 'back'): art(s, f'roll{k}', f, ['....', '.cc.', '.cd.', '....'], {'c': CREAM[1], 'd': tones[0]})
        for f in ('left', 'right'): art(s, f'roll{k}', f, ['.c......c.'] * 4, {'c': CREAM[0]})
        art(s, f'roll{k}', 'top', ['....', 'cccc'] + ['....'] * 6 + ['cccc', '....'], {'c': CREAM[1]})
    # a night light: a paper shade with stars pricked in it
    clump(s, 'shade', FLAME[:3], 1.2, amp=0.5, cell=2.0, seed=35); dots(s, 'shade', {f: [(1, 1), (2, 3)] for f in ROUND}, FLAME[3])
    for f in ROUND:
        for x in range(4): s.put('shade', f, x, 4, SPRUCE[1]); s.put('shade', f, x, 0, SPRUCE[1])
    clump(s, 'sack', OAK, 2.2, amp=0.7, cell=2.4, seed=36, run=lambda u, w: 0.4 - 0.9 * w); clump(s, 'knot', OAK, 1.6, amp=0.5, seed=37)
    # the cat: a red one, with stripes, and his eyes are shut
    clump(s, 'curl', FUR[:3], 1.2, amp=0.5, cell=2.6, seed=41); clump(s, 'cat_head', FUR[:3], 1.6, amp=0.4, seed=42); flat(s, 'ear', FUR[0]); clump(s, 'cat_tail', FUR[:3], 1.0, amp=0.4, seed=43)
    art(s, 'curl', 'top', ['.s.s.s..'] * 6, {'s': FUR[0]}); 
    for f in ('front', 'back'): art(s, 'curl', f, ['.s.s.s..', '.s.s.s..'], {'s': FUR[0]})
    art(s, 'cat_head', 'front', ['..s..', 's...s', '.wpw.', '.www.'], {'s': FUR[0], 'w': FUR[3], 'p': rgb('c9705c')}); art(s, 'cat_head', 'top', ['.s.s.', '.s.s.'], {'s': FUR[0]}, at=(0, 1))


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


@m.paint
def _(s, v):
    _flannel(s)


SILK = pal('17122b', '2a2248', '3e3464', '5a4e88')
m = Mob('sleep_mask', 64, 32)
m.part('mask', None, (0, 0, 0))
m.box('mask', 'mask', (-4, -6, -4), (8, 3, 8), grow=0.75)


@m.paint
def _(s, v):
    flat(s, 'mask', CLEAR)
    art(s, 'mask', 'front', ['kPPPPPPk', 'pggppggp', 'pdp  pdp'], {'k': SILK[1], 'P': SILK[3], 'p': SILK[2], 'd': SILK[1], 'g': rgb('ecca78')})
    for f in ('left', 'right', 'back'): art(s, 'mask', f, ['........', 'rrrrrrrr', '........'], {'r': rgb('6b4f86')})
