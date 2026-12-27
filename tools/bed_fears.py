"""«Under the bed»: what the children of other rooms are afraid of, as the game itself would draw it: he who lives where the water goes out, he who is there for
as long as a flash lasts, she who is soft and says nothing, and she who stands under the floor and has no end to her legs.
They are as large as the rooms are, so their pixels are large: a quarter of a block, and half a block for him in the flash."""
import math
from bed_form import *
from bed_form import _hash, _smooth

SIDES = (('l', 1), ('r', -1))
K = lambda s, n: ({} if s > 0 else {'like': n, 'mirror': True})
Q = lambda s: '' if s > 0 else '_'
T = lambda *a: [rgb(c) for c in a]


def torn(deep, seed):
    """The lower edge of something that hangs is uneven, and there is nothing below it."""
    def f(t):
        if t.face == 'top':
            return None
        return 'clear' if t.face == 'bottom' or t.fy >= t.fh - int(deep * _hash(t.fx + AROUND[t.face], 2, seed)) else None
    return f


def patches(name, tones, base):
    """Felt, and cotton wool: one tone, with a few large soft patches of the two beside it; lighter above, darker below."""
    n = sum(ord(c) * (i + 3) for i, c in enumerate(name))

    def f(t):
        if t.face == 'bottom':
            return tones[0]
        x, y = t.fx + (AROUND[t.face] if t.face != 'top' else 0), t.fy
        h = _smooth(x, y * 1.2, n, 4)
        k = base + (1 if h > 0.66 else -1 if h < 0.30 else 0) + (1 if t.face == 'top' else 0)
        return tones[max(0, min(len(tones) - 1, k))]
    return f


# ================================================================== he who swims: ninety-six of his texels from the snout to the root of the tail; each length of him goes by itself
BACK = T('18231a', '22301f', '2f4229', '405935')
FLANK = T('3c5432', '516d3e', '6b874c', '87a05c')
SPOT = rgb('c3cc84')
BELLY = T('8c8c68', 'aca982', 'c8c39c', 'ddd8b6')
FIN = T('5a3218', '7b4822', '9c6230', 'b97e44')
MAW = T('050408', '0c0a10')
IVORY = T('b4aa8a', 'dcd4b8', 'f6f1e0')
EYE_ = T('8a5c14', 'e0b23a', 'ffe88a', '08070b')

m = Model('pike', 128, 128)
m.part('head')
m.box('head', 'skull', (-6, -5, -12), (12, 5, 13))
m.box('head', 'snout', (-4, -4, -23), (8, 4, 11))
m.box('head', 'teeth_u', (-4, 0, -23), (8, 2, 11))
m.part('jaw', 'head')
m.box('jaw', 'chin', (-5, 0, -12), (10, 4, 13))
m.box('jaw', 'lip', (-3, 0, -22), (6, 3, 10))
m.box('jaw', 'teeth_d', (-3, -2, -22), (6, 2, 10))
for k, (w, h, up, d) in enumerate(((14, 10, 5, 16), (14, 10, 5, 16), (12, 9, 5, 16), (10, 8, 4, 15), (6, 6, 3, 14))):
    m.part(f'seg{k}')
    m.box(f'seg{k}', f'body{k}', (-w // 2, -up, 0), (w, h, d))
for side, s in SIDES:
    m.part('fin_' + side, 'seg0', (6.5 * s, 3, 4), (0, 0, 24 * s))
    m.box('fin_' + side, 'fin' + Q(s), (0 if s > 0 else -8, 0, 0), (8, 0, 7), **K(s, 'fin'))
m.box('seg3', 'dorsal', (0, -13, 2), (0, 9, 11))
m.box('seg3', 'anal', (0, 4, 3), (0, 7, 9))
m.part('tail')
m.box('tail', 'fan', (0, -10, -1), (0, 20, 14))


@m.body
def _(f, g, v):
    def scaly(n):
        def p(t):
            if t.face == 'top':
                h = _hash(t.fx // 2, t.fy // 2, n + 3)
                return BACK[1 if h < 0.25 else 3 if h > 0.82 else 2]
            if t.face == 'bottom':
                return BELLY[2 if _hash(t.fx // 2, t.fy // 2, n + 5) < 0.75 else 1]
            if t.face in ('front', 'back'):
                return BACK[0]
            y, h, z = t.fy, t.fh, int(t.lz)
            # dark above, pale below, and rows of pale spots down the flank, as pikes have
            if y >= h - 2:
                return BELLY[1 if y == h - 2 else 2]
            if y == 0:
                return BACK[2]
            if y in (2, 5) and (z + y + n * 16) % 5 < 2:
                return SPOT
            return FLANK[max(0, min(3, (0 if y < 2 else 1 if y < 5 else 2) + (1 if _hash(z // 2, y, n + 7) > 0.82 else 0)))]
        return p
    for k in range(5):
        f.over(scaly(k), [f'body{k}'])
    # the gill, a dark sickle behind his head
    f.over(lambda t: BACK[0] if t.face in ('left', 'right') and int(t.lz) == 1 and 1 <= t.fy <= 8 else FLANK[3] if t.face in ('left', 'right') and int(t.lz) == 2 and 2 <= t.fy <= 7 else None, ['body0'])
    bone = lambda n: (lambda t: BACK[2 if _hash(t.fx // 2, t.fy // 2, n) < 0.8 else 1] if t.face == 'top' else MAW[1] if t.face == 'bottom' else FLANK[0] if t.fy < 3 else FLANK[1])
    f.over(bone(31), ['skull']); f.over(bone(33), ['snout'])
    f.over(lambda t: MAW[0] if t.face == 'top' else BELLY[2] if t.face == 'bottom' else FLANK[1] if t.fy == 0 else BELLY[1 if t.fy == 1 else 2], ['chin', 'lip'])
    f.over(lambda t: BACK[0] if t.face == 'top' and int(t.lz) == -22 and t.fx in (2, 5) else None, ['snout'])      # nostrils

    def saw(up):
        def p(t):
            if t.face not in ('left', 'right', 'front'):
                return 'clear'
            c = t.fx if t.face == 'front' else int(-t.lz)
            long = (2, 0, 1, 0)[c % 4] if up else (2, 1, 0)[c % 3]
            y = t.fy if up else t.fh - 1 - t.fy
            return IVORY[2 if y else 1] if y < long else 'clear'
        return p
    f.over(saw(True), ['teeth_u']); f.over(saw(False), ['teeth_d'])
    # one eye on each side, gold, with a slit
    g.boxes = dict(f.boxes)
    pic = ('.yy.', 'ykky', 'ykky', '.oo.')

    def eye(t):
        x, y = int(-t.lz) - 6, t.fy
        if t.face not in ('left', 'right') or not (0 <= x < 4 and 0 <= y < 4) or pic[y][x] == '.':
            return None
        c = {'y': EYE_[2 if y == 0 else 1], 'o': EYE_[0], 'k': EYE_[3]}[pic[y][x]]
        if pic[y][x] != 'k':
            g.px[t.u, t.v] = tuple(int(q * 0.6) for q in c[:3]) + (255,)
        return c
    f.over(eye, ['skull'])

    def fin(shape):
        def p(t):
            ok = ('left', 'right') if t.fw and t.part in ('dorsal', 'anal', 'fan') else ('top', 'bottom')
            if t.face not in ok:
                return 'clear'
            a, b = (int(t.lz), t.fy) if t.part in ('dorsal', 'anal', 'fan') else (int(abs(t.lx)), int(t.lz))
            if not shape(a, b):
                return 'clear'
            return FIN[max(0, min(3, (2 if (a if t.part != 'fin' else b) % 3 else 0) + (1 if _hash(a, b, 41) > 0.85 else 0)))]
        return p
    f.over(fin(lambda a, b: b >= max(0, 3 - (a - 2)) and b >= (a - 2) // 4), ['dorsal'])
    f.over(fin(lambda a, b: b <= 6 - max(0, 2 - (a - 3)) - (a - 3) // 4), ['anal'])
    f.over(fin(lambda a, b: a + 1 <= 13 - (3 - abs(b - 9.5) // 3 if abs(b - 9.5) < 9 else 0) and abs(b - 9.5) <= 3 + (a + 1) * 0.6), ['fan'])
    f.over(fin(lambda a, b: b >= a // 3 and b <= 6 - max(0, a - 5)), ['fin'])


SCALE['pike'] = 7
_z = lambda t: (t - 0.42) * 96
_AT = (0.24, 0.40, 0.56, 0.72, 0.86)
POSES['pike'] = [{'head': {'move': (0, 0, _z(0.24))}, 'jaw': {'rot': (16, 0, 0)}, **{f'seg{k}': {'move': (0, 0, _z(t))} for k, t in enumerate(_AT)}, 'tail': {'move': (0, 0, _z(1.0))}}]


# ================================================================== he who comes with the thunder: fifty-two of his texels high, a coat with nobody to be seen in it but what grins
OIL = T('0a0c15', '141828', '20263c', '303953', '465273')
RAIN = rgb('8094bb')
PALE = T('49536f', '7484a6', 'a3b3cd')

m = Model('lug', 128, 128)
m.part('coat')
m.box('coat', 'skirt', (-10, 7, -7), (20, 16, 14))
m.box('coat', 'chest', (-9, -14, -6), (18, 22, 12))
m.box('coat', 'yoke', (-10, -15, -6), (20, 4, 12), grow=0.3)
for side, s in SIDES:
    m.part('boot_' + side, None, (4.5 * s, 24, 0))
    m.box('boot_' + side, 'boot' + Q(s), (-2.5, -5, -8), (5, 5, 11), **K(s, 'boot'))
    m.part('arm_' + side, 'coat', (10.5 * s, -12, 0))
    m.box('arm_' + side, 'sleeve' + Q(s), (-3.5, -1, -3.5), (7, 24, 7), **K(s, 'sleeve'))
    m.part('hand_' + side, 'arm_' + side, (0, 22, 0), (-16, 0, 0))
    m.box('hand_' + side, 'palm' + Q(s), (-3, 0, -2), (6, 6, 4), **K(s, 'palm'))
    for j, (x, long) in enumerate(((-3, 5), (-1, 6), (1, 5))):
        m.box('hand_' + side, f'finger{j}{side}', (x, 6, -1.5), (2, long, 2), **({'like': f'finger{j}l'} if s < 0 else {}))
m.part('hood', 'coat', (0, -14, -1))
m.box('hood', 'cowl', (-7, -13, -6), (14, 14, 12))
m.box('hood', 'peak', (-4, -15, -2), (8, 2, 8))


@m.body
def _(f, g, v):
    def oil(name, base=2):
        n = sum(ord(c) * (i + 3) for i, c in enumerate(name))

        def p(t):
            if t.face == 'bottom':
                return OIL[0]
            if t.face == 'top':
                return OIL[3]
            c = t.fx + AROUND[t.face]
            fold = _hash(c // 2, 1, n)
            if _hash(c, t.fy // 4, n + 9) > 0.93:
                return RAIN                                               # water that runs down it
            return OIL[max(0, min(4, base + (1 if fold > 0.72 else -1 if fold < 0.34 else 0)))]
        return p
    for n in ('skirt', 'chest', 'yoke', 'sleeve', 'cowl', 'peak'):
        f.over(oil(n), [n])
    f.over(torn(3.3, 51), ['skirt'])
    f.over(lambda t: OIL[0] if t.face == 'top' else None, ['skirt'])
    # two edges that do not quite meet, buttons as large as plates, one of them missing; pockets
    f.over(lambda t: OIL[0] if t.face == 'front' and t.fx == t.fw // 2 - 1 else None, ['skirt', 'chest'])
    f.over(lambda t: RAIN if t.face == 'front' and t.fx in (10, 11) and t.fy % 7 in (3, 4) and not 10 <= t.fy <= 11 else None, ['chest'])
    f.over(lambda t: OIL[4] if t.face == 'front' and t.fy == 3 and (2 <= t.fx <= 6 or 13 <= t.fx <= 17) else OIL[0] if t.face == 'front' and t.fy == 4 and (2 <= t.fx <= 6 or 13 <= t.fx <= 17) else None, ['skirt'])
    f.over(lambda t: OIL[0 if t.fy > 3 or t.face == 'bottom' else 1], ['boot'])
    f.over(lambda t: PALE[2 if t.face == 'front' and t.fy < 4 else 1], ['palm'])
    f.over(lambda t: PALE[0 if t.fy >= t.fh - 1 else 1 if t.face != 'front' else 2], ['finger0l', 'finger1l', 'finger2l'])
    # what is in the hood
    pic = ('..............',
           '..............',
           '..kkkkkkkkkk..',
           '.kkkkkkkkkkkk.',
           '.kkwwkkkkwwkk.',
           '.kkwpkkkkpwkk.',
           '.kkkkkkkkkkkk.',
           '.kwkkkkkkkkwk.',
           '.kwtwtwtwtwwk.',
           '.kkwtwtwtwtkk.',
           '.kkkwwwwwwkkk.',
           '..kkkkkkkkkk..',
           '...kkkkkkkk...',
           '..............')
    ink = {'k': rgb('05060b'), 'w': rgb('eef2fa'), 'p': rgb('05060b'), 't': rgb('9aa8c4')}
    f.over(lambda t: ink.get(pic[t.fy][t.fx]) if t.face == 'front' else None, ['cowl'])


SCALE['lug'] = 9
POSES['lug'] = [{'arm_l': {'rot': (-14, 0, -10)}, 'arm_r': {'rot': (-22, 0, 10)}, 'hood': {'rot': (12, 0, 0)}}]


# ================================================================== she near whom nothing is to be heard: thirty-four of her texels high
FELT_ = T('8794b1', 'a0acc6', 'b8c3d8', 'cfd7e5', 'e6ebf3')
THREAD = T('46506e', '7f6f86')

m = Model('hush', 128, 128)
m.part('stands')
m.part('robe', 'stands')
m.box('robe', 'hem', (-7, 16, -6), (14, 8, 12))
m.box('robe', 'skirt', (-6, 9, -5), (12, 8, 10))
m.box('robe', 'waist', (-4, 0, -3), (8, 10, 6))
m.part('mantle', 'stands')
m.box('mantle', 'cape', (-6, -1, -4), (12, 11, 9))
m.part('arm_r', 'stands', (-5, 2, 0), (0, 0, 8))
m.box('arm_r', 'sleeve', (-2, 0, -1.5), (3, 11, 3))
m.box('arm_r', 'mitten', (-1.5, 11, -1), (2, 3, 2))
m.part('arm_l', 'stands', (4, 3, -1), (-58, 0, 0))
m.box('arm_l', 'upper', (-1.5, 0, -1.5), (3, 7, 3))
m.part('fore_l', 'stands', (4, 8, -7), (0, 0, 158))
m.box('fore_l', 'lower', (-1.5, -1, -1.5), (3, 8, 3))
m.box('fore_l', 'fist', (-1, 7, -1), (2, 3, 2))
m.box('fore_l', 'finger', (-0.5, 10, -0.5), (1, 2, 1))
# as she lies on something: a heap of felt, and her arms before her
m.part('lies')
m.box('lies', 'heap0', (-11, 16, -10), (22, 9, 21))
m.box('lies', 'heap1', (-8, 8, -5), (15, 9, 14))
for side, s in SIDES:
    m.part('reach_' + side, 'lies', (5.5 * s, 17, -4), (-68, 14 * s, 0))
    m.box('reach_' + side, 'long' + Q(s), (-1.5, 0, -1.5), (3, 11, 3), **K(s, 'long'))
    m.box('reach_' + side, 'glove' + Q(s), (-1, 11, -1), (2, 3, 2), **K(s, 'glove'))
m.part('head', None, (0, 0, 0))
m.box('head', 'egg', (-4, -10, -4), (8, 10, 8))
m.box('head', 'shawl', (-5, -11, -5), (10, 12, 10))


@m.body
def _(f, g, v):
    for n, base in (('hem', 2), ('skirt', 2), ('waist', 2), ('sleeve', 2), ('upper', 2), ('lower', 2), ('long', 2)):
        f.over(patches(n, FELT_, base), [n])
    f.over(torn(2.4, 61), ['hem'])
    for n in ('heap0', 'heap1'):
        f.over(patches(n, FELT_, 2), [n]); f.over(torn(2.4, 71 + int(n[-1])), [n])
    f.over(lambda t: FELT_[3 if t.face != 'bottom' else 2], ['mitten', 'fist', 'finger', 'glove'])
    f.over(patches('cape', FELT_, 3), ['cape']); f.over(torn(3.4, 65), ['cape'])
    f.over(patches('shawl', FELT_, 3), ['shawl']); f.over(torn(2.4, 66), ['shawl'])
    # the shawl is open before her
    f.over(lambda t: 'clear' if t.face == 'front' and 4 <= t.fx <= 7 and t.fy > 1 else None, ['cape'])
    f.over(lambda t: 'clear' if t.face == 'front' and 2 <= t.fx <= 7 and t.fy >= 3 else FELT_[2] if t.face == 'front' and t.fy == 2 and 2 <= t.fx <= 7 else None, ['shawl'])
    # her face: eyes that are sewn shut, and nothing else
    f.over(lambda t: FELT_[4 if t.face == 'front' else 3], ['egg'])
    pic = {(1, 4): 0, (2, 4): 0, (5, 4): 0, (6, 4): 0, (1, 5): 0, (6, 5): 0, (1, 6): 1, (6, 6): 1}
    f.over(lambda t: THREAD[0] if t.face == 'front' and pic.get((t.fx, t.fy)) == 0 else rgb('d9b9c4') if t.face == 'front' and pic.get((t.fx, t.fy)) == 1 else None, ['egg'])
    # (a white spot in the corner: flakes of cotton are drawn with it)
    for x in (126, 127):
        for y in (126, 127):
            f.px[x, y] = tuple(FELT_[4][:3]) + (255,)


SCALE['hush'] = 11
POSES['hush'] = [{'lies': H}, {'stands': H, 'head': {'move': (2, 12, -5), 'rot': (0, 0, 66)}}]


# ================================================================== she who stands under the floor: a heron. Her neck is ten pieces that are laid along wherever it goes, and her legs go on for as long as they are drawn
ASH = T('4b5461', '626c7a', '7c8794', '99a3ae')
DOWN_ = T('a8aeb4', 'c4c9cc', 'dadddc', 'edeeea')
SOOT = T('14151b', '20222a', '31343f')
HORN = T('9c6a1a', 'cb9128', 'eab83e', 'f8d870')
NECK = (8, 8, 7, 7, 6, 6, 6, 5, 5, 5)

m = Model('heron', 128, 128)
m.part('body')
m.box('body', 'trunk', (-9, -10, -12), (18, 16, 28))
m.box('body', 'chest', (-7, -8, -16), (14, 13, 4))
m.part('rump', 'body', (0, -3, 16), (-18, 0, 0))
m.box('rump', 'tail', (-5, 0, -2), (10, 2, 14))
for side, s in SIDES:
    m.part('wing_' + side, 'body', (9 * s, -9, -8), (-7, 0, -5 * s))
    m.box('wing_' + side, 'wing' + Q(s), (0 if s > 0 else -2, 0, 0), (2, 12, 24), **K(s, 'wing'))
    m.box('wing_' + side, 'plume' + Q(s), (0.5 if s > 0 else -1.5, 4, 20), (1, 7, 15), **K(s, 'plume'))
    m.part('leg_' + side, 'body', (4.5 * s, 6, -1))
    m.box('leg_' + side, 'thigh' + Q(s), (-2.5, -2, -2.5), (5, 12, 5), **K(s, 'thigh'))
    m.box('leg_' + side, 'shin' + Q(s), (-1, 10, -1), (2, 38, 2), **K(s, 'shin'))
    m.box('leg_' + side, 'knee' + Q(s), (-2, 46, -2), (4, 4, 4), **K(s, 'knee'))
m.part('cane')
m.box('cane', 'cane', (-1, 0, -1), (2, 46, 2))
for k, w in enumerate(NECK):
    m.part(f'neck{k}')
    m.box(f'neck{k}', f'neck{k}', (-w / 2, -w / 2, -16), (w, w, 16))
m.part('head')
m.box('head', 'skull', (-4, -4, -7), (8, 7, 12))
m.part('crest', 'head', (0, -4, 4), (-14, 0, 0))
m.box('crest', 'crest', (-1.5, 0, 0), (3, 1, 6))
m.box('crest', 'wisp', (-0.5, 0, 6), (1, 1, 5))
m.part('lids', 'head')
m.box('lids', 'lids', (-4, -3, -4), (8, 3, 3), grow=0.12)
m.part('beak_u', 'head', (0, 0, -7))
m.box('beak_u', 'bill_u', (-2, -2, -7), (4, 2, 7))
m.box('beak_u', 'tip_u', (-1, -1, -18), (2, 1, 11))
m.part('beak_d', 'head', (0, 0, -7))
m.box('beak_d', 'bill_d', (-2, 0, -7), (4, 1, 7))
m.box('beak_d', 'tip_d', (-1, 0, -17), (2, 1, 10))


@m.body
def _(f, g, v):
    f.over(pelt('trunk', ASH, 2, 0.12), ['trunk']); f.over(pelt('chest', DOWN_, 2, 0.12), ['chest'])
    f.over(lambda t: DOWN_[1 if t.fy == t.fh - 4 else 2] if t.face in ('left', 'right', 'front', 'back') and t.fy >= t.fh - 4 else DOWN_[1] if t.face == 'bottom' else None, ['trunk'])
    f.over(lambda t: SOOT[1] if t.face == 'front' and t.fx in (4, 9) and t.fy % 4 < 2 else None, ['chest'])
    f.over(pelt('tail', ASH, 1, 0.10), ['tail']); f.over(lambda t: SOOT[1] if t.lz > 7 else None, ['tail'])
    f.over(pelt('thigh', DOWN_, 1, 0.12), ['thigh'])
    f.over(lambda t: SOOT[2 if t.face != 'back' else 1], ['shin', 'cane']); f.over(lambda t: SOOT[2] if t.face == 'top' else SOOT[1], ['knee'])

    def feathers(t):
        # rows of feathers, each row a tone darker than the one above it, and the last ones black
        if t.face in ('top', 'front', 'back'):
            return ASH[2]
        z, y = int(t.lz), t.fy
        row = y // 4
        edge = y % 4 == 3 and z % 4 != 1
        return SOOT[1] if row == 2 and z > 14 else ASH[max(0, 2 - row + (0 if edge else 1))]
    f.over(feathers, ['wing'])
    f.over(lambda t: SOOT[2 if t.fy % 3 == 0 and t.face in ('left', 'right') else 1], ['plume'])
    for k in range(len(NECK)):
        f.over(pelt(f'neck{k}', DOWN_, 2, 0.12), [f'neck{k}'])
        # down her throat go two rows of black dashes
        f.over(lambda t: SOOT[1] if t.face == 'bottom' and t.fx in (1, t.fw - 2) and int(-t.lz) % 6 < 3 else ASH[3] if t.face == 'top' and 1 <= t.fx < t.fw - 1 else None, [f'neck{k}'])
    f.over(lambda t: DOWN_[3 if t.face == 'top' else 2 if t.fy < 5 else 1], ['skull'])
    f.over(lambda t: SOOT[1], ['crest', 'wisp'])
    f.over(lambda t: HORN[3 if t.face == 'top' else 2 if t.fy == 0 else 1], ['bill_u', 'tip_u']); f.over(lambda t: HORN[1 if t.face != 'bottom' else 0], ['bill_d', 'tip_d'])
    f.over(lambda t: ('clear' if t.face not in ('left', 'right') else SOOT[1] if t.fy == 2 else DOWN_[1]), ['lids'])
    # a black stripe over each eye, and the eye itself: a moon with a small pupil
    pic = ('kkkkkkk....', '.www.......', '.wkw.......', '.www.......')
    MOON = T('dfe6f2', 'ffffff')

    def eye(t):
        x, y = int(t.lz) + 5, t.fy - 1
        if t.face not in ('left', 'right') or not (0 <= x < 11 and 0 <= y < 4) or pic[y][x] == '.':
            return None
        if y == 0 or pic[y][x] == 'k':
            return SOOT[0]
        g.px[t.u, t.v] = tuple(int(q * 0.75) for q in MOON[0][:3]) + (255,)
        return MOON[1 if y == 1 else 0]
    g.boxes = dict(f.boxes)
    f.over(eye, ['skull'])


def _neck():
    """For the preview: the pieces one after another along a bow, and the head at its end."""
    pose, (y, z), a = {}, (-6.0, -15.0), 60.0
    for k in range(len(NECK)):
        turn = (62, 80, 96, 108, 112, 104, 84, 58, 30, 6)[k]
        pose[f'neck{k}'] = {'move': (0, y, z), 'rot': (-turn, 0, 0)}
        y -= 15 * math.sin(math.radians(turn)); z -= 15 * math.cos(math.radians(turn))
    pose['head'] = {'move': (0, y, z - 3), 'rot': (12, 0, 0)}
    pose['cane'] = H
    return pose


SCALE['heron'] = 5
POSES['heron'] = [{**_neck(), 'lids': H, 'beak_u': {'rot': (-6, 0, 0)}, 'beak_d': {'rot': (6, 0, 0)}}]
