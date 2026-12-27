"""The hotel: whoever serves there and whoever walks there, each told once: the parts, the boxes they are made of, on whole units and few of them, and what is painted on the boxes, in as few tones as the
game's own creatures have. From that come both the geometry the game builds (hotel/client/HotelForms.java, written by this) and the skin it is drawn with, so the two cannot disagree.
    python3 tools/hotel_forms.py                       all of it
    python3 tools/hotel_forms.py look out.png name ... how they look, without the game"""
import os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from bed_form import MODELS, SCALE, POSES, H, Model
from skin import Skin, _hash
from px import rgb

HERE = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'hotel', 'client', 'HotelForms.java')
SIDES = (('left', 1), ('right', -1))
AROUND = {'right': 0, 'front': 100, 'left': 200, 'back': 300}
T = lambda *a: [rgb(c) for c in a]


def own(name):
    return sum(ord(c) * (i + 3) for i, c in enumerate(name))


def pair(s, n):
    """The box of the other side: the same place on the skin, mirrored."""
    return {} if s > 0 else {'like': n, 'mirror': True}


def Q(s):
    return '' if s > 0 else '_'


# ------------------------------------------------------------------ how the game paints: one tone, and patches of the next
def pick(tones, v):
    return tones[max(0, min(len(tones) - 1, int(v)))]


def patches(name, tones, base=2, wide=2, high=2, up=0.20, down=0.22, top=1, foot=0, edge=0):
    """Something plain. up, down: how much of it lies a tone higher or lower, in patches; top: how much lighter its upper face is; edge, foot: what its first and its last row are lifted by."""
    n = own(name)

    def f(t):
        if t.face == 'bottom':
            return pick(tones, base - 2)
        a = t.fx + AROUND.get(t.face, 400)
        h = _hash(a // wide, (t.fy + int(3 * _hash(a // wide, 9, n))) // high, n)
        v = base + (1 if h > 1 - up else -1 if h < down else 0)
        if t.face == 'top':
            return pick(tones, v + top)
        return pick(tones, v + (edge if t.fy == 0 else foot if t.fy == t.fh - 1 else 0))
    return f


def folds(name, tones, base=2, dark=0.24, pale=0.16, long=8, top=1, edge=1, foot=-1, hem=0, skirts=0):
    """Cloth that hangs: upright strokes a tone darker or lighter, that break off and begin again. hem: how many of its last rows are ragged; skirts: how many before the last are a tone darker."""
    n = own(name)

    def f(t):
        if t.face == 'bottom':
            return 'clear' if hem else pick(tones, base - 2)
        a = t.fx + AROUND.get(t.face, 400)
        if t.face == 'top':
            h = _hash(t.fx // 2, t.fy // 2, n + 5)
            return pick(tones, base + top - (1 if h < 0.25 else 0))
        if hem and t.fy >= t.fh - int(hem * (0.4 * _hash(a // 2, 3, n) + 0.8 * _hash(a, 4, n))):
            return 'clear'
        h = _hash(a, 1, n)
        v = base
        if _hash(a, (t.fy + int(long * _hash(a, 2, n))) // long, n + 3) > 0.25:
            v += 1 if h > 1 - pale else -1 if h < dark else 0
        if t.fy >= t.fh - skirts:
            v -= 1
        return pick(tones, v + (edge if t.fy == 0 else foot if t.fy == t.fh - 1 and not hem else 0))
    return f


def card(rows, inks, face='front', x0=0, y0=0):
    """Drawn texel by texel; a dot is left as it is, a dash is a hole."""
    faces = (face,) if isinstance(face, str) else face

    def f(t):
        if t.face not in faces:
            return None
        x, y = t.fx - x0, t.fy - y0
        if 0 <= y < len(rows) and 0 <= x < len(rows[y]):
            c = rows[y][x]
            return None if c == '.' else 'clear' if c == '-' else inks[c]
    return f


def only(faces, f):
    faces = (faces,) if isinstance(faces, str) else faces
    return lambda t: f(t) if t.face in faces else 'clear'


def side(t):
    return t.face not in ('top', 'bottom')


# ------------------------------------------------------------------ what they have in common
GLOVE = T('8a8794', 'b0aeb8', 'd4d3d8', 'eeeeee')
GOLD = T('6b4312', '9c6a1c', 'c9922c', 'e8bd4a', 'fbe58c')
RED = T('4a121c', '6e1c28', '962a35', 'b8434a')
STEEL = T('23232e', '383844', '525160', '716f80', '9795a4')
BLACK = T('08070d', '12111a', '1d1b28', '2b2938')


# ================================================================== the Matron: nearly three blocks of wet linen on nothing in particular
LINEN = T('343f52', '4f5d72', '73849a', '97a7b7', 'b8c5cf', 'd8e0e4')
CASE = T('8593a4', 'a9b5c0', 'c9d2d7', 'e2e7e8', 'f4f6f3')
SKIN_ = T('3a3b4a', '555767', '777a88', '9a9da6')
m = Model('matron', 128, 64)
m.part('root', None, (0, 24, 0))
m.part('skirt', 'root', (0, -20, 0))
m.box('skirt', 'waist', (-5, -1, -4), (10, 6, 8))
m.box('skirt', 'hem', (-6, 4, -5), (12, 16, 10))
m.part('train', 'skirt', (0, 3, 4), (10, 0, 0))
m.box('train', 'train', (-6, 0, 0), (12, 17, 1))
m.part('apron', 'skirt', (0, 1, -4), (-6, 0, 0))
m.box('apron', 'apron', (-4, 0, -1), (8, 13, 1))
m.part('keys', 'skirt', (7, 3, -1), (0, 90, 0))
m.box('keys', 'keys', (-3, 0, 0), (6, 9, 0))
m.part('torso', 'root', (0, -20, 0), (11, 0, 0))
m.box('torso', 'chest', (-4, -13, -3), (8, 13, 6))
m.box('torso', 'cape', (-6, -14, -4), (12, 11, 8))
m.part('neck', 'torso', (0, -13, -1), (24, 0, 0))
m.box('neck', 'neck', (-2, -4, -2), (4, 5, 4))
m.part('head', 'neck', (0, -4, 0), (-35, 0, 0))
m.box('head', 'pillow', (-5, -12, -4), (10, 12, 8))
m.box('head', 'frill', (-6, 0, -5), (12, 3, 10))
m.part('gasp', 'head')
m.box('gasp', 'gasp', (-2, -6, -5), (4, 4, 1))
for n, s in SIDES:
    m.part(n + '_corner', 'head', (4 * s, -11, 0), (0, 0, 118 * s))
    m.box(n + '_corner', 'corner' + Q(s), (-1 if s > 0 else -2, -6, -2), (3, 7, 4), **pair(s, 'corner'))
    m.part(n + '_arm', 'torso', (6 * s, -12, 0), (-17, 0, -9 * s))
    m.box(n + '_arm', 'sleeve' + Q(s), (-2 if s > 0 else -3, -1, -3), (5, 13, 5), **pair(s, 'sleeve'))
    m.part(n + '_fore', n + '_arm', (0, 11, 0), (-36, 0, 3 * s))
    m.box(n + '_fore', 'fore' + Q(s), (-1, 0, -2), (3, 12, 3), **pair(s, 'fore'))
    m.part(n + '_hand', n + '_fore', (0, 12, 0), (17, 0, 0))
    m.box(n + '_hand', 'hand' + Q(s), (-2, 0, -2), (4, 4, 3), **pair(s, 'hand'))
    for i in range(3):
        m.part(f'{n}_finger{i}', n + '_hand', ((-1.5 + i * 1.5) * s, 4, -0.5), (7, 0, 0))
        m.box(f'{n}_finger{i}', f'finger{i}' + Q(s), (-0.5, 0, -0.5), (1, 3, 1), **({'like': 'finger0'} if i or s < 0 else {}))
m.part('stack', 'left_fore', (0, 7, -2))
m.box('stack', 'stack', (-4, -4, -6), (8, 4, 6))


@m.body
def _(f, g, v):
    f.over(folds('waist', LINEN, 3), ['waist'])
    f.over(folds('hem', LINEN, 3, hem=3, skirts=6), ['hem'])
    f.over(folds('train', LINEN, 3, hem=4, skirts=7), ['train'])
    f.over(folds('chest', LINEN, 2), ['chest'])
    f.over(folds('cape', LINEN, 4, dark=0.2), ['cape'])
    f.over(folds('sleeve', LINEN, 4, dark=0.2), ['sleeve'])
    # a red border round whatever ends: the cape, the sleeves
    f.over(lambda t: RED[1 + (t.fx // 3 % 2)] if side(t) and t.fy == t.fh - 2 else None, ['cape', 'sleeve'])
    f.over(lambda t: RED[1] if t.face == 'front' and t.fx in (5, 6) and t.fy < t.fh - 1 else None, ['cape'])
    f.over(patches('apron', CASE, 2, edge=1, foot=-1), ['apron'])
    f.over(lambda t: CASE[0] if t.face == 'front' and t.fy == 6 and 2 <= t.fx <= 5 or t.face == 'front' and t.fx in (1, 6) and 6 <= t.fy <= 9 else None, ['apron'])
    # the pillowcase, tied with a red cord
    f.over(folds('pillow', CASE, 3, dark=0.16, pale=0.12, foot=0), ['pillow'])
    f.over(lambda t: RED[2 if t.fx % 3 else 3] if side(t) and t.fy >= t.fh - 2 and t.fy < t.fh else None, ['pillow'])
    f.over(folds('frill', CASE, 2, dark=0.3, hem=2, foot=0), ['frill'])
    f.over(patches('corner', CASE, 3, foot=-1), ['corner'])
    # what looks through it: two holes, and one it breathes through
    f.over(card(('.kk....kk.', '.kk....kk.', '.kk....kk.', '..........', '....kk....', '....kk....'), {'k': BLACK[0]}, y0=2), ['pillow'])
    f.over(card(('.gg....gg.',), {'g': CASE[1]}, y0=1), ['pillow'])
    f.over(only('front', lambda t: BLACK[0]), ['gasp'])
    # her arms: something grey and thin
    f.over(patches('fore', SKIN_, 2, 1, 4), ['fore']); f.over(patches('neck', SKIN_, 1, 1, 3), ['neck'])
    f.over(patches('hand', SKIN_, 2), ['hand'])
    f.over(lambda t: SKIN_[0] if t.fy >= 2 or t.face == 'bottom' else SKIN_[2], ['finger0'])
    # the keys, on a ring
    keys = ('.gGGg.', 'gG--Gg', 'G----G', 'gG--Gg', '.gGGg.', '.G-.G.', '.g-.Gg', '.gG.g-', '.G-.Gg')
    f.over(lambda t: 'clear' if t.face not in ('front', 'back') or keys[t.fy][t.fx] in '.-' else GOLD[3 if keys[t.fy][t.fx] == 'G' else 1], ['keys'])
    # sheets, folded, with a ribbon about them
    f.over(lambda t: (CASE[4 if t.fx % 5 else 3] if t.face == 'top' else CASE[1 if t.fy % 2 else 3]) if t.face != 'bottom' else CASE[0], ['stack'])
    f.over(lambda t: RED[2 if t.fx == 3 else 3] if t.face != 'bottom' and t.fx in (3, 4) and t.face != 'left' and t.face != 'right' else None, ['stack'])


# ================================================================== one who has overslept: in his nightshirt, with the back of the armchair he has slept in, for a hundred years
FLESH = T('6a4a44', '94706a', 'b8948a', 'd2b4a6', 'e6cfc0')
HAIR = T('85868a', 'aaaaa8', 'cfcdc6', 'e8e5db', 'f8f5ed')
WOODEN = T('2c1a10', '4a2d1a', '6a4326', '8a5c36')
# the warm stripe of the shirt and of the cap, the pale one, and the velvet of the chair
SLEEPERS = ((T('1c2c4e', '2c4474', '40609a', '5c80b8'), T('8c8a86', 'b4b0a6', 'd6d1c4', 'eeeadd'), T('4a1018', '6c1a24', '8e2832', 'b04246')),
            (T('4a1a1c', '702a2a', '964038', 'b65c50'), T('94887a', 'bcae98', 'dccfb6', 'f0e6d0'), T('12302c', '1e4a42', '2e685a', '468874')),
            (T('1c3a2a', '2e573c', '447852', '629a6e'), T('8a8c84', 'b2b4a6', 'd4d5c4', 'ecedde'), T('2e1a44', '452a64', '614086', '8260a8')),
            (T('3a2450', '553a74', '745496', '9676b6'), T('90868e', 'b8aeb2', 'd8d0d0', 'f0eae6'), T('4a3010', '6e4a18', '946a26', 'b88c3e')))
m = Model('oversleeper', 128, 64)
m.variants = 4
m.part('root', None, (0, 24, 0))
for n, s in SIDES:
    m.part(n + '_leg', 'root', (3 * s, -12, 0))
    m.box(n + '_leg', 'leg' + Q(s), (-2, 0, -2), (4, 7, 4), **pair(s, 'leg'))
    m.part(n + '_shin', n + '_leg', (0, 7, 0))
    m.box(n + '_shin', 'slipper' + Q(s), (-2, 3, -4), (4, 2, 6), **pair(s, 'slipper'))
    m.box(n + '_shin', 'shin' + Q(s), (-1, 0, -1), (2, 3, 2), **pair(s, 'shin'))
m.part('body', 'root', (0, -12, 0), (8, 0, 0))
m.box('body', 'shirt', (-5, -13, -3), (10, 19, 6))
m.part('neck', 'body', (0, -13, -1), (11, 0, 0))
m.part('head', 'neck', (0, 0, 0), (7, 0, 0))
m.box('head', 'head', (-4, -9, -4), (8, 9, 8))
m.box('head', 'nose', (-1, -5, -6), (2, 3, 2))
m.part('jaw', 'head', (0, -1, -3), (9, 0, 0))
m.part('beard', 'jaw', (0, 0, 0), (-3, 0, 0))
m.box('beard', 'beard', (-4, -1, -2), (8, 9, 3))
m.part('cap', 'head', (0, -8, 0), (-7, 0, 3))
m.box('cap', 'brim', (-5, -2, -5), (10, 3, 10))
m.box('cap', 'cap', (-4, -5, -4), (8, 3, 8))
m.part('cap_b', 'cap', (0, -5, 1), (-31, 0, 24))
m.box('cap_b', 'cap_b', (-2, -5, -2), (5, 6, 5))
m.part('cap_c', 'cap_b', (0, -4, 0), (-31, 0, 40))
m.box('cap_c', 'cap_c', (-1, -6, -1), (3, 7, 3))
m.part('tassel', 'cap_c', (0, -6, 0))
m.box('tassel', 'tassel', (-2, -3, -2), (4, 4, 4))
for n, s in SIDES:
    m.part(n + '_arm', 'body', (6 * s, -12, 0), (-11, 0, -6 * s))
    m.box(n + '_arm', 'arm' + Q(s), (-1 if s > 0 else -3, -1, -2), (4, 8, 4), **pair(s, 'arm'))
    m.part(n + '_fore', n + '_arm', (1 * s, 7, 0), (-17, 0, 0))
    m.box(n + '_fore', 'cuff' + Q(s), (-2, 0, -2), (4, 7, 4), **pair(s, 'cuff'))
    m.part(n + '_hand', n + '_fore', (0, 7, 0), (6, 0, 0))
    m.box(n + '_hand', 'hand' + Q(s), (-2, 0, -2), (4, 4, 3), **pair(s, 'hand'))
m.part('chair', 'body', (0, 1, 3), (-5, 0, 0))
m.box('chair', 'back', (-7, -18, 0), (14, 19, 4))
m.box('chair', 'springs', (-5, 1, 2), (10, 4, 0))
for n, s in SIDES:
    m.part(n + '_wing', 'chair', (7 * s, -9, 0), (0, -8 * s, 0))
    m.box(n + '_wing', 'wing' + Q(s), (-1, -6, -5), (2, 14, 6), **pair(s, 'wing'))


@m.body
def _(f, g, v):
    warm, pale, velvet = SLEEPERS[v]
    # two texels of the one, two of the other, all the way round
    def striped(t):
        c = warm if (t.fx + (1 if t.face in ('front', 'back') else 0)) // 2 % 2 == 0 else pale
        h = _hash(t.fx + AROUND.get(t.face, 400), t.fy // 5, 17)
        return pick(c, 2 + (1 if t.fy == 0 and not t.part.startswith('cuff') or t.face == 'top' else -1 if t.fy == t.fh - 1 or t.face == 'bottom' or h < 0.2 else 0))
    f.over(striped, ['shirt', 'arm', 'cuff'])
    f.over(lambda t: 'clear' if t.face != 'bottom' and t.fy == t.fh - 1 and _hash(t.fx, 5, 11) > 0.6 and side(t) else None, ['shirt'])
    f.over(lambda t: (pale[2] if t.fy % 4 != 1 else GOLD[3] if t.fx == 5 else pale[2]) if t.face == 'front' and t.fx in (4, 5) and t.fy < 12 else None, ['shirt'])
    f.over(lambda t: pick(warm, 3 if t.fy == 4 else 2) if side(t) and t.fy >= 4 else None, ['cuff'])
    f.over(lambda t: BLACK[1] if t.face == 'bottom' else None, ['cuff', 'arm'])
    for n, b in (('leg', 2), ('shin', 2), ('hand', 3)):
        f.over(patches(n, FLESH, b, down=0.15, up=0.12), [n])
    f.over(lambda t: FLESH[1] if t.face == 'front' and t.fx in (1, 2) and t.fy == 3 else None, ['hand'])
    f.over(lambda t: pick(WOODEN, 3 if t.face == 'top' else 2 if t.fy == 0 else 1), ['slipper'])
    f.over(lambda t: warm[2] if t.face == 'top' and t.fy < 3 else None, ['slipper'])
    f.over(patches('head', FLESH, 3, down=0.12, up=0.1), ['head'])
    f.over(patches('nose', FLESH, 3, up=0.0, down=0.0, foot=-1), ['nose'])
    # shut, and grown shut: a dark line under a grey brow, and the bags of a hundred years
    f.over(card(('hhh..hhh', 'ddd..ddd', 'bbb..bbb'), {'h': HAIR[2], 'd': FLESH[0], 'b': FLESH[1]}, y0=3), ['head'])
    f.over(card(('e',), {'e': FLESH[1]}, ('left', 'right'), 4, 5), ['head'])
    f.over(lambda t: FLESH[2] if t.face in ('left', 'right') and 3 <= t.fx <= 4 and 4 <= t.fy <= 6 else None, ['head'])
    f.over(folds('beard', HAIR, 3, dark=0.3, pale=0.25, long=4, hem=3, edge=0), ['beard'])
    f.over(lambda t: FLESH[0] if t.face == 'front' and t.fy == 1 and 3 <= t.fx <= 4 else HAIR[4] if t.face == 'front' and t.fy == 0 else None, ['beard'])
    f.over(lambda t: 'clear' if t.face == 'top' else None, ['beard'])
    f.over(lambda t: pick(pale, 2 if t.fx % 3 else 1) if side(t) else pick(pale, 2), ['brim'])
    ring = lambda k: (lambda t: pick(warm if (t.fy + k) // 2 % 2 == 0 else pale, 2 + (1 if t.face == 'top' else 0)) if side(t) else warm[2 if t.face == 'top' else 1])
    f.over(ring(0), ['cap_b']); f.over(ring(1), ['cap_c']); f.over(lambda t: warm[2 if side(t) and t.fy else 3], ['cap'])
    f.over(patches('tassel', HAIR, 3, 1, 1, up=0.3, down=0.3), ['tassel'])
    # the armchair: velvet with buttons, a row of brass tacks, and below it is torn off
    f.over(patches('back', velvet, 1, 2, 3, up=0.14, down=0.14, edge=1), ['back']); f.over(patches('wing', velvet, 2, 2, 3, up=0.12, down=0.14, edge=1), ['wing'])
    f.over(lambda t: velvet[0] if t.face == 'back' and (t.fx, t.fy) in ((3, 5), (10, 5), (6, 9), (7, 9), (3, 13), (10, 13)) else GOLD[2 + t.fx % 2] if side(t) and t.fy == 1 and t.face != 'front' else None, ['back'])
    f.over(lambda t: 'clear' if t.face == 'bottom' or side(t) and t.fy >= t.fh - 1 - (_hash(t.fx // 2, 3, 5) > 0.5) else None, ['back'])
    f.over(lambda t: WOODEN[2 if t.fy < 13 else 1] if t.face == 'front' or t.face == 'bottom' else None, ['wing'])
    coil = ('sS......Ss', '.Ss....sS.', 'sS......Ss', '.Ss....sS.')
    f.over(lambda t: STEEL[4 if coil[t.fy][t.fx] == 'S' else 2] if t.face in ('front', 'back') and coil[t.fy][t.fx] != '.' else 'clear', ['springs'])


# ================================================================== the Paperer: his skin is the paper of the wall he comes out of
BACK = T('6e5c40', '9c8660', 'c2ad82', 'dccba2', 'f0e4c4')
WALL = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'block', 'hotel_wallpaper_damask_red.png')
m = Model('paperer', 128, 64)
m.part('spine', None, (0, 10, 3))
m.box('spine', 'belly', (-3, -7, -2), (6, 17, 4))
m.part('chest', 'spine', (0, -6, 0))
m.box('chest', 'chest', (-6, -10, -3), (12, 10, 6))
m.part('neck', 'chest', (0, -10, -1))
m.box('neck', 'neck', (-2, -4, -2), (4, 5, 4))
m.part('head', 'neck', (0, -3, 0))
m.box('head', 'head', (-4, -9, -4), (8, 8, 8))
m.box('head', 'brim', (-5, -12, -5), (10, 3, 10))
m.box('head', 'crown', (-4, -15, -2), (8, 3, 4))
m.box('head', 'point', (-2, -17, -1), (4, 2, 2))
m.part('eyes', 'head')
m.box('eyes', 'eyes', (-3, -6, -4.05), (6, 1, 0))
m.part('jaw', 'head', (0, -1, 3))
m.box('jaw', 'jaw', (-4, 0, -7), (8, 3, 7))
m.box('jaw', 'teeth', (-4, -2, -7), (8, 2, 1))
for i, (x, y, r, long) in enumerate(((-4, -3, -11, 15), (0, -4, 3, 17), (4, -3, 14, 14))):
    m.part(f'roll{i}', 'chest', (x, y, 5), (-6, 0, r))
    m.box(f'roll{i}', f'roll{i}', (-1.5, 4 - long, -1.5), (3, long, 3))
for i, x in enumerate((-4, 4)):
    m.part(f'rag{i}', 'chest', (x, -4, -3))
    m.box(f'rag{i}', f'rag{i}', (-2, 0, -0.1), (4, 14, 0))
for n, s in SIDES:
    m.part(n + '_arm', None, (7 * s, -4, 0))
    m.box(n + '_arm', 'arm' + Q(s), (-1.5, -2, -1.5), (3, 12, 3), **pair(s, 'arm'))
    m.part(n + '_fore', None, (7 * s, 6, 0))
    m.box(n + '_fore', 'fore' + Q(s), (-1, 0, -1), (2, 12, 2), **pair(s, 'fore'))
    m.part(n + '_hand', None, (7 * s, 18, 0))
    m.box(n + '_hand', 'hand' + Q(s), (-2, 0, -1), (4, 4, 2), **pair(s, 'hand'))
    for i in range(3):
        m.part(f'{n}_finger{i}', n + '_hand', ((-1.5 + i * 1.5) * s, 4, 0), (0, 0, (7 - i * 7) * s))
        m.box(f'{n}_finger{i}', f'finger{i}' + Q(s), (-0.5, 0, -0.5), (1, 5, 1), **({'like': 'finger0'} if i or s < 0 else {}))
    m.part(n + '_thumb', n + '_hand', (-2 * s, 1, 0), (-11, 0, 40 * s))
    m.box(n + '_thumb', 'thumb' + Q(s), (-0.5, 0, -0.5), (1, 4, 1), **pair(s, 'thumb'))
# the hole he has torn in the wall, and four tongues of it that hang out
m.part('hole', None, (0, 0, 0.6))
m.box('hole', 'hole', (-8, -11, 0), (16, 22, 0))
for i, (x, y, r) in enumerate(((0, -10, 0), (0, 10, 180), (7, 0, 90), (-7, 0, -90))):
    m.part(f'burst{i}', 'hole', (x, y, -0.2), (0, 0, r))
    m.box(f'burst{i}', f'burst{i}', (-4, 0, 0), (8, 6, 0), **({'like': 'burst0'} if i else {}))


@m.body
def _(f, g, v):
    import math
    import numpy as np
    wall = Image.open(WALL).convert('RGBA')
    where = Image.new('RGBA', (f.w, f.h), (0, 0, 0, 0))
    VOID = rgb('040307')
    LIT = {'front': 0.98, 'back': 0.90, 'left': 0.90, 'right': 0.90, 'top': 1.10, 'bottom': 0.62}

    def printed(t, d=0.0):
        """A texel of the wallpaper; which one, and how light, goes into the map, and the game looks it up in the paper of the wall he is in."""
        b = f.geo[t.part]; lo, hi = b.at, b.at + np.array(b.size)
        u = t.x if t.face in ('front', 'top', 'bottom') else t.x + (t.lz - lo[2]) if t.face == 'left' else t.x - (t.lz - lo[2]) if t.face == 'right' else hi[0] + (hi[2] - lo[2]) + (hi[0] - t.lx)
        w = t.y + (0 if side(t) else t.lz)
        u, w = int(math.floor(u)) % 16, int(math.floor(w)) % 16
        a = t.fx + AROUND.get(t.face, 400)
        s = LIT[t.face] + d + (-0.13 if _hash(a // 2, t.fy // 3, own(t.part)) < 0.2 else 0.0) + (0.10 if side(t) and t.fy == 0 else -0.12 if side(t) and t.fy == t.fh - 1 else 0.0)
        where.putpixel((t.u, t.v), (u, w, int(min(255, s * 160)), 255))
        return tuple(int(min(255, q * s)) for q in wall.getpixel((u, w))[:3]) + (255,)
    plain = lambda t, v=3: pick(BACK, v + (1 if t.face == 'top' else -1 if t.face in ('bottom',) else 0))
    f.over(printed, ['belly', 'chest', 'neck', 'head', 'crown', 'point', 'jaw', 'roll0', 'roll1', 'roll2', 'arm', 'fore', 'hand'])
    f.over(lambda t: plain(t, 1 if t.fy == 0 else 3) if side(t) and t.fy < 2 else printed(t), ['neck'])
    # where one strip ends over the next: the torn edge shows the back of the paper
    f.over(lambda t: plain(t, 3) if side(t) and t.fy == t.fh - 1 - (t.fx // 2 % 2) and _hash(t.fx // 2, 1, own(t.part)) > 0.3 else None, ['chest', 'arm', 'belly'])
    f.over(lambda t: plain(t, 3 if t.fy > 9 else 2) if side(t) and t.fy >= 9 else None, ['fore'])
    f.over(lambda t: plain(t, 3) if t.fy >= 3 or t.face == 'bottom' else printed(t), ['finger0', 'thumb'])
    # a hat folded out of a sheet: its white edges
    f.over(lambda t: plain(t, 4 if t.fy == 0 else 3 if t.fy == 1 else 2) if side(t) else plain(t, 2), ['brim'])
    f.over(lambda t: plain(t, 4) if t.face in ('left', 'right') and t.fx in (0, t.fw - 1) or t.face in ('front', 'back') and t.fx in (0, t.fw - 1) else None, ['crown', 'point'])
    # his face: the paper is torn off about the eyes, and he has teeth
    f.over(card(('........', 'pp....pp', 'kkp..pkk', 'kkk..kkk', 'pkk..kkp', '.pp..pp.', 'kkkkkkkk', 'pkpkpkpk'), {'p': BACK[3], 'k': VOID}), ['head'])
    f.over(lambda t: VOID if t.face in ('left', 'right') and t.fy == 6 and (t.fx < 4 if t.face == 'left' else t.fx >= 4) else BACK[3 if t.fx % 2 else 1] if t.face in ('left', 'right') and t.fy == 7 and (t.fx < 4 if t.face == 'left' else t.fx >= 4) else VOID if t.face == 'bottom' else None, ['head'])
    f.over(lambda t: VOID if t.face == 'top' else plain(t, 3) if side(t) and t.fy == 0 else None, ['jaw'])
    f.over(lambda t: 'clear' if t.face != 'front' or t.fy == 0 and t.fx % 2 == 0 else BACK[4 if t.fy == 0 else 3], ['teeth'])
    f.over(lambda t: rgb('ffecb0') if t.face == 'front' and t.fx in (1, 4) else 'clear', ['eyes'])
    g.boxes = dict(f.boxes)
    for x in (1, 4):
        g.put('eyes', 'front', x, 0, rgb('e2cc96'))
    # rolls of it on his back, seen from their ends; strips that have come off
    f.over(lambda t: (BACK[1] if t.fx == 1 and t.fy == 1 else BACK[4]) if t.face == 'top' else plain(t, 3) if side(t) and t.fy == 0 else None, ['roll0', 'roll1', 'roll2'])
    f.over(lambda t: 'clear' if t.fy >= t.fh - int(4 * _hash(t.fx, 3, own(t.part))) - 1 else plain(t, 3 if t.fx else 2) if t.face == 'back' else BACK[3] if t.fy >= t.fh - int(4 * _hash(t.fx, 3, own(t.part))) - 2 else printed(t, 0.05), ['rag0', 'rag1'])

    def torn(t):
        x, y = abs(t.fx - 7.5), abs(t.fy - 10.5)
        far = max(x / 8.0, y / 11.0, (x / 8.0 + y / 11.0) * 0.68) + 0.12 * _hash((t.fx if y > x else t.fy) // 2, 1 if t.fx > 7 else 2, 5)
        return 'clear' if far > 1.0 else BACK[3] if far > 0.90 else BACK[1] if far > 0.84 else VOID
    f.over(torn, ['hole'])
    f.over(lambda t: 'clear' if abs(t.fx - 3.5) > 4.5 - t.fy * 0.6 - _hash(t.fy // 2, 3, 9) else BACK[3 if t.fy % 5 else 2] if t.face == 'back' else BACK[4] if abs(t.fx - 3.5) > 3.5 - t.fy * 0.6 - _hash(t.fy // 2, 3, 9) else printed(t), ['burst0'])
    f.beside = {'map': where}


# ================================================================== the Neighbour: all there is to be seen of him is an arm out of the wall. Built pointing north
SUIT = T('14141e', '20202e', '2e2e40', '404056', '5a5a72')
LINEN2 = T('9a98a4', 'c2c0c6', 'e0dfe0', 'f6f4f0')


m = Model('neighbour', 64, 64)
m.part('upper')
m.box('upper', 'upper', (-3, -3, -11), (6, 6, 14))
m.part('fore', 'upper', (0, 0, -10))
m.box('fore', 'fore', (-3, -3, -9), (6, 6, 8))
m.box('fore', 'cuff', (-3, -3, -12), (6, 6, 3))
m.part('hand', 'fore', (0, 0, -12))
m.box('hand', 'hand', (-2, -1, -4), (4, 3, 5))
for i in range(3):
    m.part(f'finger{i}', 'hand', (-1.5 + i * 1.5, 0, -4), (6, 0, 0))
    m.box(f'finger{i}', f'finger{i}', (-0.5, -1, -4), (1, 2, 4), **({'like': 'finger0'} if i else {}))
m.part('thumb', 'hand', (2, 0, -1), (6, -43, 0))
m.box('thumb', 'thumb', (-1, -1, -4), (2, 2, 4))


@m.body
def _(f, g, v):
    # a dark suit with a pin stripe that runs along it
    f.over(lambda t: SUIT[0] if t.face in ('front', 'back') else pick(SUIT, (3 if t.fx % 3 == 1 else 2) + (1 if t.face == 'top' else 0)) if t.face in ('top', 'bottom') else SUIT[3 if t.fy % 3 == 1 else 1 if t.fy == t.fh - 1 else 2], ['upper', 'fore'])
    f.over(patches('cuff', LINEN2, 2, up=0.15, down=0.15), ['cuff'])
    f.over(lambda t: SUIT[0] if t.face == 'front' and 0 < t.fx < 5 and 0 < t.fy < 5 else GOLD[3 if t.fy == 2 else 2] if t.face == 'left' and t.fx == 1 and t.fy in (2, 3) else None, ['cuff'])
    for n in ('hand', 'finger0', 'thumb'):
        f.over(patches(n, FLESH, 3, up=0.1, down=0.15), [n])
    f.over(lambda t: FLESH[4] if t.face == 'top' and t.fy < 1 else FLESH[1] if t.face == 'top' and t.fy == t.fh - 1 else None, ['finger0', 'thumb'])


# ================================================================== somebody who sleeps in a bed as high as a house. Four of his texels are as wide as a block, as with all giants: he is drawn four times as large as he is told here
PLUM = T('34204e', '4c3172', '6a4898', '8c68ba', 'ac8cd4')
CREAM = T('9c8a72', 'c4b294', 'e2d3b4', 'f4ead0')
m = Model('giant', 128, 128)
SCALE['giant'] = 7
m.part('head')
m.box('head', 'head', (-8, -16, -8), (16, 14, 15))
m.box('head', 'teeth_u', (-5, -2, -7), (10, 2, 1))
m.part('nose', 'head', (0, -10, -8))
m.box('nose', 'nose', (-2, 0, -4), (4, 6, 4))
for n, s in SIDES:
    m.part(n + '_brow', 'head', (4 * s, -12, -8), (0, 0, 6 * s))
    m.box(n + '_brow', 'brow' + Q(s), (-3, -1, -2), (6, 2, 3), **pair(s, 'brow'))
    m.part(n + '_eye', 'head', (4 * s, -9, -8))
    m.box(n + '_eye', 'eye' + Q(s), (-2, -1, -1), (4, 3, 1), **pair(s, 'eye'))
    m.part(n + '_lid', 'head', (4 * s, -11, -9))
    m.box(n + '_lid', 'lid' + Q(s), (-3, 0, -1), (6, 4, 1), **pair(s, 'lid'))
    m.part(n + '_ear', 'head', (8 * s, -8, 0), (0, 14 * s, 0))
    m.box(n + '_ear', 'ear' + Q(s), (0 if s > 0 else -2, -2, -2), (2, 5, 3), **pair(s, 'ear'))
    m.part(n + '_moustache', 'head', (1 * s, -4, -8), (0, -6 * s, 9 * s))
    m.box(n + '_moustache', 'moustache' + Q(s), (-1 if s > 0 else -5, -1, -3), (6, 3, 3), **pair(s, 'moustache'))
    m.part(n + '_moustache_b', n + '_moustache', (5 * s, 0, -1), (0, -12 * s, 24 * s))
    m.box(n + '_moustache_b', 'moustache_b' + Q(s), (0 if s > 0 else -4, -1, -1), (4, 2, 2), **pair(s, 'moustache_b'))
m.part('jaw', 'head', (0, -2, 0), (3, 0, 0))
m.box('jaw', 'jaw', (-6, 0, -7), (12, 3, 11))
m.box('jaw', 'teeth_d', (-5, -2, -6), (10, 2, 1))
m.part('beard', 'jaw', (0, 2, -6), (6, 0, 0))
m.box('beard', 'beard', (-7, -1, -2), (14, 13, 4))
m.part('beard_b', 'beard', (0, 11, 0), (6, 0, 0))
m.box('beard_b', 'beard_b', (-5, 0, -1), (10, 12, 3))
m.part('beard_c', 'beard_b', (0, 10, 0), (5, 0, 6))
m.box('beard_c', 'beard_c', (-3, 0, -1), (6, 9, 2))
m.part('cap', 'head', (0, -15, 0), (-5, 0, 3))
m.box('cap', 'brim', (-9, -3, -9), (18, 4, 17))
m.box('cap', 'crown', (-8, -8, -8), (16, 5, 15))
m.part('cap_b', 'cap', (0, -8, 1), (11, 0, 36))
m.box('cap_b', 'cap_b', (-6, -8, -6), (12, 10, 12))
m.part('cap_c', 'cap_b', (0, -8, 0), (13, 0, 38))
m.box('cap_c', 'cap_c', (-4, -10, -4), (8, 11, 8))
m.part('cap_d', 'cap_c', (0, -9, 0), (9, 0, 30))
m.box('cap_d', 'cap_d', (-2, -8, -2), (4, 9, 4))
m.part('pompon', 'cap_d', (0, -8, 0))
m.box('pompon', 'pompon', (-3, -6, -3), (6, 6, 6))


@m.body
def _(f, g, v):
    rose = T('b06a60', 'cc8878')
    f.over(patches('head', FLESH, 3, 3, 2, up=0.10, down=0.14), ['head'])
    f.over(patches('jaw', FLESH, 2, 3, 2), ['jaw'])
    f.over(lambda t: BLACK[0] if t.face == 'top' else None, ['jaw'])
    f.over(lambda t: BLACK[0] if t.face == 'bottom' else None, ['head'])
    # wrinkles on his forehead and rosy cheeks
    f.over(card(('................',) * 5 + ('..www..ww..www..', '................', '................', '................', '................', '.rr..........rr.', '.rrr........rrr.', '..r..........r..'), {'w': FLESH[1], 'r': rose[1]}), ['head'])
    f.over(patches('nose', FLESH, 3, 2, 2, up=0.0, down=0.15), ['nose'])
    f.over(lambda t: rose[1] if side(t) and t.fy >= 3 else rose[0] if t.face == 'bottom' else None, ['nose'])
    f.over(lambda t: BLACK[1] if t.face == 'bottom' and t.fy == 2 and t.fx in (0, 3) else None, ['nose'])
    f.over(patches('ear', FLESH, 3, up=0, down=0), ['ear']); f.over(lambda t: FLESH[1] if t.face in ('left', 'right') and t.fx == 1 and 1 <= t.fy <= 3 else None, ['ear'])
    f.over(card(('wwww', 'wkkw', 'wkkw'), {'w': HAIR[4], 'k': BLACK[1]}), ['eye']); f.over(lambda t: HAIR[2] if t.face != 'front' else None, ['eye'])
    f.over(lambda t: FLESH[1] if t.fy == t.fh - 1 and side(t) else BLACK[2] if t.fy == t.fh - 2 and t.face == 'front' else FLESH[2], ['lid'])
    f.over(lambda t: FLESH[2] if t.face == 'front' and t.fy == 3 else None, ['lid'])
    for n in ('brow', 'moustache', 'moustache_b'):
        f.over(lambda t, n=n: pick(HAIR, 3 + (1 if t.face == 'top' or t.fy == 0 and side(t) else -1 if t.face == 'bottom' or _hash(t.fx, t.fy, own(n)) < 0.25 else 0)), [n])
    f.over(folds('beard', HAIR, 3, dark=0.3, pale=0.25, long=5, hem=3, edge=0), ['beard'])
    f.over(folds('beard_b', HAIR, 2, dark=0.3, pale=0.3, long=5, hem=3, edge=0), ['beard_b'])
    f.over(folds('beard_c', HAIR, 2, dark=0.3, pale=0.3, long=4, hem=4, edge=0), ['beard_c'])
    f.over(lambda t: 'clear' if t.face != 'front' or t.fx % 3 == 2 or t.fx % 5 == 3 and t.fy == 1 else CREAM[2 if t.fy == 0 else 3], ['teeth_u'])
    f.over(lambda t: 'clear' if t.face != 'front' or t.fx % 4 == 1 or t.fx % 3 == 0 and t.fy == 0 else CREAM[2], ['teeth_d'])
    # the cap: a ribbed edge, stripes of plum and of cream, a patch
    f.over(lambda t: CREAM[1 if side(t) and t.fx % 2 else 2] if t.face != 'bottom' else CREAM[0], ['brim'])

    def ring(k, wide=2):
        return lambda t: (PLUM if (t.fy + k) // wide % 2 == 0 else CREAM)[2 if _hash((t.fx + AROUND[t.face]) // 2, t.fy, 41) > 0.2 else 1] if side(t) else PLUM[3 if t.face == 'top' else 0]
    f.over(ring(0, 3), ['crown']); f.over(ring(0, 3), ['cap_b']); f.over(ring(1), ['cap_c']); f.over(ring(0), ['cap_d'])
    f.over(card(('gGgG', 'GggG', 'gGgg'), {'g': GOLD[2], 'G': GOLD[1]}, x0=4, y0=1), ['crown'])
    f.over(patches('pompon', HAIR, 3, 1, 1, up=0.3, down=0.3), ['pompon'])


m = Model('giant_arm', 128, 64)
SCALE['giant_arm'] = 7
m.part('upper')
m.box('upper', 'upper', (-5, -5, -17), (10, 10, 22))
m.part('fore', 'upper', (0, 0, -16))
m.box('fore', 'fore', (-4, -4, -15), (8, 8, 16))
m.box('fore', 'cuff', (-5, -5, -18), (10, 10, 4))
m.part('hand', 'fore', (0, 0, -20))
m.box('hand', 'wrist', (-3, -2, -2), (6, 4, 6))
m.box('hand', 'hand', (-5, -2, -10), (10, 4, 9))
for i in range(3):
    m.part(f'finger{i}', 'hand', (-3.5 + i * 3.5, 0, -10), (6, 0, 0))
    m.box(f'finger{i}', f'finger{i}', (-1.5, -2, -6), (3, 3, 6), **({'like': 'finger0'} if i else {}))
    m.part(f'tip{i}', f'finger{i}', (0, 0, -6), (9, 0, 0))
    m.box(f'tip{i}', f'tip{i}', (-1.5, -2, -5), (3, 3, 5), **({'like': 'tip0'} if i else {}))
m.part('thumb', 'hand', (5, 0, -4), (6, -43, 0))
m.box('thumb', 'thumb', (-1, -2, -8), (3, 3, 9))


@m.body
def _(f, g, v):
    def striped(t):
        k = (t.fx if t.face in ('top', 'bottom') else t.fy) // 2 % 2
        if t.face in ('front', 'back'):
            return PLUM[0]
        return (PLUM if k == 0 else CREAM)[(3 if t.face == 'top' else 1 if t.face == 'bottom' else 2) - (1 if _hash(t.fx // 3, t.fy // 3, 23) < 0.15 else 0)]
    f.over(striped, ['upper', 'fore'])
    f.over(lambda t: BLACK[0] if t.face == 'front' and 0 < t.fx < 9 and 0 < t.fy < 9 else pick(PLUM, 3 if t.face == 'top' or side(t) and t.fy == 0 else 2), ['cuff'])
    f.over(card(('.G.', 'GgG', '.G.'), {'G': GOLD[3], 'g': GOLD[1]}, 'left', 0, 4), ['cuff'])
    for n in ('wrist', 'hand', 'finger0', 'tip0', 'thumb'):
        f.over(patches(n, FLESH, 3, 2, 2, up=0.1, down=0.18), [n])
    f.over(lambda t: FLESH[4] if t.face == 'top' and t.fy < 3 and t.fx == 1 else FLESH[1] if t.face == 'top' and t.fy == t.fh - 1 else None, ['tip0', 'thumb'])


# ------------------------------------------------------------------ writing it down
POSES['paperer'] = [{'spine': {'move': (0, 4, 0), 'rot': (10, 0, 0)}, 'jaw': {'rot': (14, 0, 0)}, 'hole': H, 'left_arm': {'rot': (0, 0, -8)}, 'left_fore': {'rot': (-20, 0, 0)}, 'left_hand': {'move': (0, 0, -4)}, 'right_arm': {'rot': (0, 0, 8)}, 'right_fore': {'rot': (-20, 0, 0)}, 'right_hand': {'move': (0, 0, -4)}}]

def write_java():
    body = '\n\n'.join(MODELS[n].java() for n in MODELS)
    text = '''package com.windykindy49.dreamrift.hotel.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Written by tools/hotel_forms.py, which draws the skins as well: the forms of whoever serves in the hotel, or walks there. Not to be edited by hand. */
final class HotelForms {
    private HotelForms() {
    }

''' + body + '\n}\n'
    # (a part nothing hangs on need not have a name)
    out = []
    for block in text.split('    static TexturedModelData '):
        for v in set(re.findall(r'ModelPartData (p_\w+) =', block)):
            if len(re.findall(r'\b' + v + r'\b', block)) == 1:
                block = block.replace(f'ModelPartData {v} = ', '')
        out.append(block)
    open(JAVA, 'w', encoding='utf-8').write('    static TexturedModelData '.join(out))


def skins(names=None):
    n = 0
    for name, m in MODELS.items():
        if names and name not in names:
            continue
        many = getattr(m, 'variants', 1)
        for v in range(many):
            s = m.skin(v)
            s.save(f'entity/hotel_{name}' + (f'_{v}' if many > 1 else '') + '.png'); n += 1
            if v == 0 and s.glow.img.getbbox():
                s.glow.save(f'entity/hotel_{name}_{getattr(m, "shines", "eyes")}.png'); n += 1
            for more, img in getattr(s, 'beside', {}).items():
                img.save(os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'entity', f'hotel_{name}_{more}.png')); n += 1
    print(n, 'skins of the hotel')


def look(out, names):
    sys.path.insert(0, os.path.join(HERE, 'preview'))
    from render import quads, draw
    BG = (96, 92, 110, 255)
    rows = []
    for spec in names:
        name, _, v = spec.partition(':')
        m = MODELS[name]; sk = m.skin(int(v or 0))
        tex = [(sk.img, False), (sk.glow.img, True)]
        ims = [draw(quads(m.tree(p)), tex, yaw=y, pitch=pt, px=SCALE.get(name, 9), bg=BG) for p in POSES.get(name, [{}]) for y, pt in ((0, 0), (-35, 15), (90, 5), (145, 15))]
        r = Image.new('RGBA', (sum(i.width for i in ims) + 8 * len(ims), max(i.height for i in ims)), BG); x = 0
        for i in ims:
            r.paste(i, (x, r.height - i.height)); x += i.width + 8
        rows.append(r)
    o = Image.new('RGB', (max(r.width for r in rows), sum(r.height for r in rows)), BG[:3]); y = 0
    for r in rows:
        o.paste(r.convert('RGB'), (0, y)); y += r.height
    o.save(out); print(out, o.size)


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        look(sys.argv[2], sys.argv[3:] or list(MODELS))
    else:
        write_java()
        skins(sys.argv[1:])
