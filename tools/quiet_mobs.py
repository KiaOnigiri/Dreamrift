"""«The quiet hour»: whoever comes by night. Each is told once, here: its parts, the boxes they are made of and what each box is made of. From that come both the geometry
the game builds (quiet/client/QuietForms.java, written by this) and the skin it is drawn with, so the two cannot disagree.
    python3 tools/quiet_mobs.py            all of it
    python3 tools/quiet_mobs.py look out.png name ...   how they look, without the game"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import bed_form
from bed_form import Model, MODELS, SCALE, POSES
from px import rgb, mix
from tone import tones, blend
from skin import Skin, cols, plain, cloth, fur, stone, soft, thread, plates, smoke, _hash, _smooth
from quiet_skin import Mob, pal, clump, flat, art, both, cut, dots, lay, key, BRASS

HERE = os.path.dirname(os.path.abspath(__file__))
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'quiet', 'client', 'QuietForms.java')
CLEAR = (0, 0, 0, 0)
SIDES = ('right', 'front', 'left', 'back', 'top', 'bottom')
ROUNDS = SIDES[:4]

# ================================================================== the mosquito
# dusk-blue, with pale bands, as those have that come in at an open window; what it has drunk shines through its belly
DUSK = pal('1f1e2c', '2d2c40', '3f3e57', '565672', '74748f')
PALE = pal('a3a5b8', 'cdced9')
BLACK, GLINT = pal('07060c', '8d92b4')
m = Mob('mosquito', 64, 32)
m.part('body', None, (0, 15, 0))
m.box('body', 'chest', (-1.5, -2, -2), (3, 4, 4))
m.part('head', 'body', (0, 0, -2), (12, 0, 0))
m.box('head', 'head', (-1.5, -1.5, -3), (3, 3, 3), grow=-0.03)
m.part('sting', 'head', (0, 1, -3), (30, 0, 0))
m.box('sting', 'sting', (-0.5, -0.5, -5), (1, 1, 5))
m.part('belly', 'body', (0, 0, 2), (-28, 0, 0))
m.box('belly', 'belly', (-1, -1, 0), (2, 2, 7))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'wing_{side}', 'body', (1 * s_, -2, -1))
    if s_ == 1: m.box('wing_l', 'wing', (0, 0, -1), (9, 0, 4))
    else: m.box('wing_r', 'wing_', (-9, 0, -1), (9, 0, 4), like='wing', mirror=True)
# six legs of two lengths. How they are held says the game: they hang in the air, and stand when it sits
for k, z in enumerate((-1.5, 0, 1.5)):
    for s_, side in ((1, 'l'), (-1, 'r')):
        n, q = f'leg{k}_{side}', f'shin{k}_{side}'
        m.part(n, 'body', (1 * s_, 1, z))
        m.part(q, n, (4 * s_, 0, 0))
        if k == 0 and s_ == 1:
            m.box(n, 'thigh', (0, -0.5, -0.5), (4, 1, 1)); m.box(q, 'shin', (0, -0.5, -0.5), (7, 1, 1), grow=-0.03)
        else:
            m.box(n, 'thigh' + n, (0 if s_ > 0 else -4, -0.5, -0.5), (4, 1, 1), like='thigh', mirror=s_ < 0); m.box(q, 'shin' + q, (0 if s_ > 0 else -7, -0.5, -0.5), (7, 1, 1), like='shin', mirror=s_ < 0, grow=-0.03)


def legs(sits):
    """How its legs are held, in degrees: {part: rotation}. The same angles stand in QuietModels.Mosquito."""
    out = {}
    for k in range(3):
        for s, side in ((1, 'l'), (-1, 'r')):
            air = ((38, -22, 92), (-6, -30, 104), (-46, -18, 84))[k]          # yaw, how far the thigh hangs down, how far the shin
            sit = ((40, -40, 108), (-4, -44, 112), (-48, -38, 104))[k]
            yaw, a, b = [air[i] + (sit[i] - air[i]) * sits for i in range(3)]
            out[f'leg{k}_{side}'] = {'rot': (0, yaw * s, a * s)}
            out[f'shin{k}_{side}'] = {'rot': (0, 0, b * s)}
    return out


@m.paint
def _(s, v):
    clump(s, 'chest', DUSK, 2.2, amp=0.8, cell=2.4, seed=3, run=lambda u, w: 0.8 - 1.4 * w)
    clump(s, 'head', DUSK, 1.8, amp=0.6, cell=2.2, seed=4)
    clump(s, 'belly', DUSK, 2.2, amp=0.5, cell=2.4, seed=5)
    clump(s, 'thigh', DUSK, 1.6, amp=0.4, cell=2.4, seed=6); clump(s, 'shin', DUSK, 1.4, amp=0.4, cell=2.4, seed=7)
    clump(s, 'sting', DUSK, 2.6, amp=0.4, cell=2.0, seed=8)
    # its eyes take up most of its head
    art(s, 'head', 'front', ['k.k', 'k.k', '...'], {'k': BLACK})
    art(s, 'chest', 'top', ['...', 'p.p', '.p.', '...'], {'p': PALE[0]})
    # pale bands: round the belly, and at every joint of its legs
    for a in (0, 3, 6):
        for y in range(2):
            s.put('belly', 'left', a, y, PALE[1 - y]); s.put('belly', 'right', 6 - a, y, PALE[1 - y]); s.put('belly', 'top', y, 6 - a, PALE[1]); s.put('belly', 'bottom', y, 6 - a, PALE[0])
    for n, at in (('thigh', (3,)), ('shin', (3, 6))):
        for f in ('top', 'bottom', 'front', 'back'):
            w = s.faces(n)[f][2]
            for x in at: s.put(n, f, x if f != 'back' else w - 1 - x, 0, PALE[1 if f == 'top' else 0])
    # its wings as the bees have theirs: a rim and two veins, and nothing between
    for f in ('top', 'bottom'):
        flat(s, 'wing', CLEAR, (f,)); rows = ['  aaaaaa ', 'aa  b  ba', 'aaaaaaaaa', ' aa b  a ']
        art(s, 'wing', f, rows if f == 'top' else rows[::-1], dict(zip('ab', pal('dfe0ea', 'a9abc0'))))


def mosquito_glow(sk):
    """What it has drunk: sleep, and that shines. On the belly only, between the bands; how bright, says the game."""
    g = Skin(sk.w, sk.h); g.boxes = dict(sk.boxes); lit, core = pal('8f9ff0', 'cfdcff')
    for f in ('left', 'right', 'top', 'bottom'):
        fx, fy, fw, fh = g.faces('belly')[f]
        for y in range(fh):
            for x in range(fw):
                a = x if f == 'left' else fw - 1 - x if f == 'right' else fh - 1 - y
                if a % 3: g.px[fx + x, fy + y] = core if f == 'bottom' or f in ('left', 'right') and y == 1 else lit
    return g


m.glow = mosquito_glow

# ================================================================== the drop
# water out of a tap at night. It is to the slimes as those are to one another: a clear skin, something darker in it that looks at one, and a tip that hangs a little to one side
WATER = pal('2f6fb0', '3f8ac8', '58a6de', '7cc3ee')
DEEP = pal('1c4683', '24569a', '2f69b0')
m = Mob('drop', 64, 64)
m.part('body', None, (0, 24, 0))
m.box('body', 'body', (-5, -10, -5), (10, 10, 10))
m.part('neck', 'body', (0, -10, 0))
m.box('neck', 'neck', (-3, -2, -3), (6, 2, 6))
m.part('tip', 'neck', (0, -2, 0), (0, 0, 8))
m.box('tip', 'tip', (-1, -3, -1), (2, 3, 2))
m.part('core', 'body', (0, -5, 0))
m.box('core', 'core', (-3, -3, -3), (6, 6, 6))
m.part('eye_l', 'core', (2, -1, -3))
m.box('eye_l', 'eye', (-1, -1, -0.5), (2, 2, 1), grow=-0.03)
m.part('eye_r', 'core', (-2, -1, -3))
m.box('eye_r', 'eye_', (-1, -1, -0.5), (2, 2, 1), like='eye', mirror=True, grow=-0.03)


@m.paint
def _(s, v):
    for n, b, k in (('body', 1.4, 5), ('neck', 1.8, 6), ('tip', 2.2, 7)):
        clump(s, n, WATER, b, amp=0.8, cell=3.0, seed=k, run=lambda u, w: 0.8 - 1.4 * w)
    # one hard light above on the left, as on the slimes
    for f in ('front', 'left', 'right', 'back'): art(s, 'body', f, ['aa', 'a.'], {'a': rgb('d8f2ff')}, at=(1, 1))
    for n in ('body', 'neck', 'tip'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            hidden = f == 'bottom' and n != 'body' or f == 'top' and n != 'tip'
            for y in range(fh):
                for x in range(fw):
                    # (where one box stands on another there is nothing)
                    under = f == 'top' and (n == 'body' and 2 <= x <= 7 and 2 <= y <= 7 or n == 'neck' and 2 <= x <= 3 and 2 <= y <= 3) or f == 'bottom' and n != 'body'
                    c = s.px[fx + x, fy + y]; s.px[fx + x, fy + y] = CLEAR if under else c[:3] + (140,)
    clump(s, 'core', DEEP, 1.2, amp=0.7, cell=2.6, seed=9)
    flat(s, 'eye', rgb('060a14')); dots(s, 'eye', {'front': [(0, 0)]}, rgb('9fd4f2'))
    art(s, 'core', 'front', ['k'], {'k': rgb('0c2247')}, at=(3, 4))


# ================================================================== the quilt
# five lengths of patchwork, so that it can be drawn up, slide, hang and lie in a heap; on both sides of each a hem that hangs. In the colour of the bed it belongs to
DYE = [('white', 'c9cfd2', 'f2f5f5'), ('orange', 'c4570c', 'f79433'), ('magenta', '8f3486', 'd070c6'), ('light_blue', '2380b0', '62c3e6'), ('yellow', 'd69a18', 'fcd550'), ('lime', '4f8f16', '92cf3a'), ('pink', 'c96a88', 'f6b3c4'),
       ('gray', '2f3337', '565c61'), ('light_gray', '7c7c74', 'b0b0a8'), ('cyan', '0f6a74', '2ba6a8'), ('purple', '5a2090', '9548c8'), ('blue', '26298a', '4f57c4'), ('brown', '523018', '8a5a34'), ('green', '3a5012', '6c8a2c'),
       ('red', '821e1c', 'c8403a'), ('black', '121216', '34343c')]
CREAM = pal('b09a7a', 'cdb997', 'e4d6b8', 'f4ebd6')
# with what other colours each goes
WITH = {'white': ('light_blue', 'pink'), 'orange': ('brown', 'yellow'), 'magenta': ('purple', 'pink'), 'light_blue': ('blue', 'white'), 'yellow': ('orange', 'white'), 'lime': ('green', 'yellow'), 'pink': ('magenta', 'white'),
        'gray': ('light_gray', 'cyan'), 'light_gray': ('gray', 'white'), 'cyan': ('blue', 'lime'), 'purple': ('magenta', 'light_blue'), 'blue': ('light_blue', 'purple'), 'brown': ('orange', 'light_gray'), 'green': ('lime', 'brown'),
        'red': ('orange', 'pink'), 'black': ('gray', 'purple')}


def dyed(name):
    """Seven tones of a dye: a seam and its neighbour, a shade, the stuff itself (3), and three lights."""
    _, lo, hi = next(d for d in DYE if d[0] == name)
    lo, hi = rgb(lo), rgb(hi); seam = blend(lo, rgb('140c24'), 0.35); own = blend(lo, hi, 0.55)
    return [seam, blend(seam, lo, 0.55), lo, own, blend(own, hi, 0.6), blend(hi, rgb('ffffff'), 0.10), blend(hi, rgb('ffffff'), 0.40)]


m = Mob('quilt', 64, 64)
m.variants = 16
m.part('all', None, (0, 0, 0))
for i in range(5):
    m.part(f'seg{i}', 'all', (0, 0, i * 5))
    m.box(f'seg{i}', f'top{i}', (-9, -1, -2.5), (18, 2, 5))
    for s, side in ((1, 'l'), (-1, 'r')):
        m.part(f'hem{i}_{side}', f'seg{i}', (8.6 * s, -0.4, 0))
        if i == 0 and s == 1: m.box(f'hem{i}_{side}', 'hem', (0, -0.5, -2.5), (4, 1, 5))
        else: m.box(f'hem{i}_{side}', f'hem{i}{side}', (0 if s > 0 else -4, -0.5, -2.5), (4, 1, 5), like='hem', mirror=s < 0)


# what is printed on each of its stuffs, a row of tones to a row of texels: 0 the seam, 6 the lightest. The bed's own colour has a star in it; one of the others is checked, one striped; and on the cream somebody has worked a cross
PRINT = (('020202', '233533', '035653', '233532', '013321'), ('020202', '243434', '032323', '243433', '012321'), ('020202', '252525', '052525', '242424', '014141'), ('020202', '2x545x', '05x5x4', '254x54', '03x4x3'))


@m.paint
def _(s, v):
    own, a, b = (dyed(n) for n in (DYE[v][0],) + WITH[DYE[v][0]]); cream = tones('7d6a50', 'a89272', 'cdb997', 'e4d6b8', 'f4ebd6', 'fffaf0', n=7)
    # which stuff each patch is of, three by five: 0 the bed's own, 1 and 2 what goes with it, 3 cream
    stuff = ((0, 3, 1), (2, 0, 3), (3, 1, 0), (0, 2, 3), (1, 0, 2))
    for i in range(5):
        fx, fy, fw, fh = s.faces(f'top{i}')['top']
        for y in range(fh):
            for x in range(fw):
                k = stuff[i][x // 6]; c = PRINT[k][y][x % 6]
                s.px[fx + x, fy + y] = own[3] if c == 'x' else (own, a, b, cream)[k][int(c)]
        # the side of it is bound with its own colour, stitch by stitch; beneath it is lined, and the lining puckers where the seams are
        for f in ROUNDS:
            w = s.faces(f'top{i}')[f][2]
            for x in range(w):
                end = f in ('front', 'back') and x in (0, w - 1)                    # (there the hem lies in one plane with it, and is of the same colour)
                s.put(f'top{i}', f, x, 0, own[2 if end else 4 if x % 3 else 3]); s.put(f'top{i}', f, x, 1, own[2 if end or x % 3 == 0 else 1])
        fx, fy, fw, fh = s.faces(f'top{i}')['bottom']
        for y in range(fh):
            for x in range(fw): s.px[fx + x, fy + y] = cream[2 if x % 6 == 0 or y == 0 else 4 if 2 <= x % 6 <= 4 and 2 <= y <= 3 and (x + y * 3 + i) % 5 else 3]
    # the hem hangs in folds, and ends in lace
    for f in ROUNDS: flat(s, 'hem', own[2], (f,))
    art(s, 'hem', 'top', ['432c', '543e', '321d', '543e', '432c'], key(own, c=cream[4], d=cream[3], e=cream[6]))
    art(s, 'hem', 'bottom', ['c321', 'd321', 'e432', 'd321', 'c321'], key(own, c=cream[3], d=cream[2], e=cream[4]))


# ================================================================== the creak
# a man of floorboards: grey with age where feet have gone, and nailed; where his eyes would be two knots have fallen out
BOARD = pal('3d3026', '524234', '6a5745', '806b56', '978268')
NAIL = pal('2a2a30', '8b8d96')
m = Mob('creak', 64, 64)
m.part('hips', None, (0, 11, 0))
m.part('body', 'hips', (0, 0, 0), (6, 0, 0))
for k, (x, h, z, roll) in enumerate(((-3, 11, -1, 2), (0, 12, -1.5, -1), (3, 11, -1, 1))):
    m.part(f'board{k}', 'body', (x, 0, z), (0, 0, roll))
    m.box(f'board{k}', f'board{k}', (-1.5, -h, 0), (3, h, 2))
m.box('body', 'batten', (-4, -9, 1), (8, 2, 1))
m.part('head', 'body', (0, -12, 0), (0, 0, 5))
m.box('head', 'neck', (-1, -2, -0.5), (2, 3, 1), grow=-0.03)
m.box('head', 'head', (-3, -8, -1), (6, 7, 2))
for s_, side in ((1, 'l'), (-1, 'r')):
    def bar(part, name, at, size):
        if s_ == 1: m.box(part, name, at, size)
        else: m.box(part, name + '_', (-at[0] - size[0], at[1], at[2]), size, like=name, mirror=True)
    m.part(f'arm_{side}', 'body', (5 * s_, -10, 0), (4, 0, -6 * s_))
    bar(f'arm_{side}', 'upper', (-1, -1, -0.5), (2, 9, 1))
    m.part(f'fore_{side}', f'arm_{side}', (0, 8, 0), (-16, 0, 3 * s_))
    bar(f'fore_{side}', 'fore', (-1, 0, -1), (2, 11, 1))
    m.part(f'leg_{side}', 'hips', (2 * s_, 0, 0), (0, 0, -2 * s_))
    bar(f'leg_{side}', 'thigh', (-1, 0, -1), (2, 7, 2))
    m.part(f'shin_{side}', f'leg_{side}', (0, 7, 0), (0, 0, 2 * s_))
    bar(f'shin_{side}', 'shin', (-1, 0, -0.5), (2, 5, 1))
    m.part(f'foot_{side}', f'shin_{side}', (0, 5, 0), (0, -8 * s_, 0))
    bar(f'foot_{side}', 'foot', (-1.5, 0, -4), (3, 1, 6))


@m.paint
def _(s, v):
    for k, n in enumerate(s.boxes):
        flatly = n in ('batten', 'foot'); w, h, d = s.boxes[n][2:5]
        clump(s, n, BOARD, 2.4 + (0.4, -0.3, 0.1)[k % 3], amp=1.0, cell=2.6, seed=20 + k, rag=0.4, grain=(0.35, 1.3) if flatly else (1.5, 0.35), light={'bottom': -1.0, 'back': -0.5})
        # sawn ends are dark
        for f in ROUNDS:
            fw, fh = s.faces(n)[f][2:]
            if not flatly and fh > 3:
                for x in range(fw): s.put(n, f, x, fh - 1, BOARD[0 if x % 2 else 1])
    for n, spots in (('board0', ((1, 1), (1, 8))), ('board1', ((1, 1), (1, 9))), ('board2', ((1, 1), (1, 8))), ('upper', ((0, 1),)), ('fore', ((1, 1),)), ('thigh', ((0, 1),))):
        for x, y in spots: s.put(n, 'front', x, y, NAIL[1]); s.put(n, 'front', x, y + 1, NAIL[0])
    # the face: two knots gone from the board, and a split that will do for a mouth
    art(s, 'head', 'front', ['......', '.dd.dd', '.kk.kk', '.kk.kk', '......', '.k.k..', '..k.k.'], {'k': BLACK, 'd': BOARD[1]})
    # splinters for fingers
    for f in ('front', 'back'): art(s, 'fore', f, ['. ', '. '], {}, at=(0, 9), turn=f == 'back')
    art(s, 'fore', 'left', [' ', ' '], {}, at=(0, 9)); flat(s, 'fore', CLEAR, ('bottom',))



# ================================================================== the thought
# somebody has scrawled on the night with a thick pen, and gone round and round: a block of ink, and about it what the pen has done, as the slime has its skin about it. (As large as this is the least of them;
# the others are larger in the grain, as the slimes are)
INK = pal('0b0a12', '16141f', '242130', '4a4463', '665e84')
m = Mob('thought', 64, 32)
m.part('heart', None, (0, 16, 0))
m.box('heart', 'heart', (-3, -3, -3), (6, 6, 6))
m.part('shell', None, (0, 16, 0))
m.box('shell', 'shell', (-4, -4, -4), (8, 8, 8))
SCRAWL = [[*r] for r in """
.bbbbb..
b.....b.
b.aaa..b
b.a..a.b
b.a.aa.b
b..a...b
.b....b.
..bbbb..""".strip('\n').split('\n')]
SCRAWL2 = [[*r] for r in """
..bbbbb.
.b.....b
b..aaa.b
b.a...ab
b.a.a.a.
b..aa..b
.b....b.
..bbbb..""".strip('\n').split('\n')]


def _round(rows, quarters):
    """The same scrawl, begun from another side."""
    for _ in range(quarters): rows = [list(r) for r in zip(*rows[::-1])]
    return [''.join(r) for r in rows]


@m.paint
def _(s, v):
    clump(s, 'heart', INK[:3], 0.6, amp=0.9, cell=2.6, seed=31, light={'top': 0.5, 'bottom': -0.3, 'back': 0, 'left': 0, 'right': 0})
    for k, f in enumerate(SIDES):
        flat(s, 'shell', CLEAR, (f,)); art(s, 'shell', f, _round((SCRAWL, SCRAWL2)[k % 2], (0, 1, 3, 2, 1, 0)[k]), {'a': INK[3], 'b': INK[4], '.': CLEAR}, turn=k in (2, 3))


# ================================================================== the alarm clock
ENAMEL = tones('123c40', '1f585a', '327a76', '4d9c93', '74bcae', 'a5d9c9', 'd8f3e6', n=9)
DIAL = tones('9b8a62', 'bcab83', 'd6c9a4', 'e9dfc1', 'f6f0db', 'fffcf0', n=7)
BOOT = tones('1e110c', '351f16', '4f3223', '6c4934', '8c6549', 'b08a69', n=8)
m = Mob('alarm', 64, 32)
m.part('body', None, (0, 15, 0))
m.box('body', 'case', (-4, -4, -2), (8, 8, 4))
m.box('body', 'rim', (-4, -4, -2), (8, 8, 4), grow=0.4)
m.part('hour', 'body', (0, 0, -2.5))
m.box('hour', 'hour', (-0.5, -2, 0), (1, 2, 0))
m.part('minute', 'body', (0, 0, -2.55))
m.box('minute', 'minute', (-0.5, -3, 0), (1, 3, 0))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'bell_{side}', 'body', (2.5 * s_, -4, 0), (0, 0, 20 * s_))
    m.part(f'leg_{side}', None, (2 * s_, 19, 0))
    if s_ == 1:
        m.box('bell_l', 'bell', (-2, -3, -2), (4, 2, 4)); m.box('leg_l', 'leg', (-0.5, 0, -0.5), (1, 3, 1)); m.box('leg_l', 'boot', (-1.5, 3, -2.5), (3, 2, 4))
    else:
        m.box('bell_r', 'bell_', (-2, -3, -2), (4, 2, 4), like='bell', mirror=True); m.box('leg_r', 'leg_', (-0.5, 0, -0.5), (1, 3, 1), like='leg', mirror=True); m.box('leg_r', 'boot_', (-1.5, 3, -2.5), (3, 2, 4), like='boot', mirror=True)
m.part('hammer', 'body', (0, -4, 0))
m.box('hammer', 'hammer', (-0.5, -4, -0.5), (1, 4, 1))
m.part('key', 'body', (0, 0, 2))
m.box('key', 'key', (-1.5, -1, 0), (3, 2, 2))


@m.live
def _(f, v):
    lay(f, 'case', ENAMEL, (2.2, 0.06), round=0.25, contrast=0.9, rise=0.14, shade=0.20)
    lay(f, ('bell', 'leg', 'hammer', 'key'), BRASS, (2.0, 0.07), round=0.6, contrast=1.1, rise=0.05, shade=0.25)
    lay(f, 'boot', BOOT, (1.6, 0.10), round=0.45, contrast=0.9, rise=0.0, shade=0.2, lift=0.06)
    lay(f, ('rim', 'hour', 'minute'), BRASS, None, shade=0.0, solid=False)
    f.paint(tidy=False)
    # enamel: a streak of light down each side of it, and at the corners it has come off and the metal shows
    for face, x in (('left', 1), ('right', 2)):
        for y in range(1, 6): f.put('case', face, x, y, ENAMEL[8 if y == 1 else 7 if y < 4 else 6])
        dots(f, 'case', {face: [(0, 7), (3, 7), (0, 0)]}, BRASS[3]); dots(f, 'case', {face: [(1, 7), (3, 6)]}, BRASS[2])
    for x in range(8): f.put('case', 'top', x, 1, ENAMEL[7 if x in (2, 3, 4) else 6])
    dots(f, 'case', {'top': [(0, 0), (7, 3), (6, 3)], 'back': [(0, 7), (1, 7), (0, 6), (7, 0)]}, BRASS[3]); dots(f, 'case', {'back': [(2, 2), (5, 2), (2, 5), (5, 5)]}, BRASS[5])
    # its face: a dial of paper gone yellow at its rim, with two eyes that have no bottom, and a mouth that is out of breath
    art(f, 'case', 'front', ['12233221', '24522542', '2kk55kk3', '2kk55kk3', '32555523', '245kk542', '23454432', '12232221'], key(DIAL, k=BLACK))
    # a rim of brass before and behind: light above and on the left, dark beneath
    for face in SIDES: flat(f, 'rim', CLEAR, (face,))
    m_ = key(BRASS)
    for face in ('front', 'back'): art(f, 'rim', face, ['67765565', '6      3', '5      4', '5      3', '4      3', '5      2', '4      2', '32232211'], m_, turn=face == 'back')
    for face, x, less in (('left', 0, 1), ('right', 3, 0)):
        for y in range(8): f.put('rim', face, x, y, BRASS[(6, 5, 5, 4, 4, 3, 3, 2)[y] - less]); f.put('rim', face, 3 - x, y, BRASS[(4, 4, 3, 3, 3, 2, 2, 1)[y]])
    for y, row in ((3, '67876676'), (0, '55655455')): art(f, 'rim', 'top', [row], m_, at=(0, y))
    for y in (0, 3): art(f, 'rim', 'bottom', ['11212112'], m_, at=(0, y))
    # the bells: one hard light on each, and a dark lip
    for face in ROUNDS: art(f, 'bell', face, ['5864', '3432'] if face in ('front', 'right') else ['4653', '2321'], m_)
    art(f, 'bell', 'top', ['5665', '6786', '5775', '4554'], m_)
    # boots, worn at the toe, and laced
    art(f, 'boot', 'top', ['232', '3c3', '454', '565'], key(BOOT, c=DIAL[1]))
    for face in ROUNDS: art(f, 'boot', face, ['464', '222'] if face == 'front' else ['4433', '2221'], key(BOOT))
    flat(f, 'hour', BOOT[0]); flat(f, 'minute', BOOT[0])


# ================================================================== the shadow, as it sits on somebody
# it has no face, and hardly a surface; only its rim is a little less black than the rest
DARK = pal('07060c', '0d0b15', '15121f', '1f1a2d')
m = Mob('shadow', 64, 64)
m.part('body', None, (0, 24, 0))
m.box('body', 'seat', (-5, -3, -4), (10, 3, 8))
m.part('back', 'body', (0, -3, 2), (34, 0, 0))
m.box('back', 'back', (-4, -7, -2), (8, 7, 4))
m.part('head', 'back', (0, -6, -1), (44, 0, 0))
m.box('head', 'head', (-3, -6, -3), (6, 6, 6))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'arm_{side}', 'back', (4 * s_, -6, -1), (-62, 0, -10 * s_))
    m.part(f'hand_{side}', f'arm_{side}', (0, 9, 0), (52, 0, 0))
    m.part(f'knee_{side}', 'body', (4 * s_, -2, -3), (-20, -26 * s_, 0))
    if s_ == 1:
        m.box('arm_l', 'arm', (-1, -1, -1), (2, 10, 2)); m.box('hand_l', 'hand', (-2, 0, -0.5), (4, 6, 1)); m.box('knee_l', 'knee', (-1.5, -1.5, -7), (3, 3, 8))
    else:
        m.box('arm_r', 'arm_', (-1, -1, -1), (2, 10, 2), like='arm', mirror=True); m.box('hand_r', 'hand_', (-2, 0, -0.5), (4, 6, 1), like='hand', mirror=True); m.box('knee_r', 'knee_', (-1.5, -1.5, -7), (3, 3, 8), like='knee', mirror=True)


@m.paint
def _(s, v):
    for k, n in enumerate(s.boxes):
        clump(s, n, DARK, 1.0, amp=1.1, cell=3.0, seed=50 + k, light={'top': 0.5, 'bottom': -0.5, 'back': 0})
    # its fingers are long
    for f in ('front', 'back'): art(s, 'hand', f, ['. . ', '. . ', '. . ', '. . '], {}, at=(0, 2), turn=f == 'back')
    flat(s, 'hand', CLEAR, ('bottom',)); art(s, 'hand', 'left', [' '] * 4, {}, at=(0, 2))


# ================================================================== the draught
# the wind as old charts have it: a face with its cheeks blown up, and nothing behind it but streaks
AIRY = pal('8fb0d8', 'aec8e6', 'cbdef2', 'e6f0fa', 'fbfdff')
m = Mob('draught', 64, 64)
m.part('head', None, (0, 14, 0))
m.box('head', 'head', (-4, -4, -3), (8, 8, 6))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'cheek_{side}', 'head', (2.5 * s_, 1.5, -3))
    m.part(f'lock_{side}', 'head', (4 * s_, -1, 0), (0, -18 * s_, 0))
    if s_ == 1: m.box('cheek_l', 'cheek', (-1.5, -1.5, -1), (3, 3, 2), grow=-0.03); m.box('lock_l', 'lock', (0, -3, 0), (6, 6, 0))
    else: m.box('cheek_r', 'cheek_', (-1.5, -1.5, -1), (3, 3, 2), like='cheek', mirror=True, grow=-0.03); m.box('lock_r', 'lock_', (-6, -3, 0), (6, 6, 0), like='lock', mirror=True)
m.part('lips', 'head', (0, 2, -3))
m.box('lips', 'lips', (-1, -1, -1), (2, 2, 1))
for k in range(3):
    m.part(f'tail{k}', 'head', (0, (-2, 0, 3)[k], 3), ((8, -4, -14)[k], (-16, 10, -4)[k], 0))
    if k == 0: m.box('tail0', 'tail', (0, -2, 0), (0, 4, 14))
    else: m.box(f'tail{k}', f'tail{k}', (0, -2, 0), (0, 4, 14), like='tail')


@m.paint
def _(s, v):
    clump(s, 'head', AIRY, 1.8, amp=0.9, cell=3.0, seed=61, run=lambda u, w: 0.9 - 1.8 * w)
    clump(s, 'cheek', AIRY, 2.8, amp=0.4, cell=2.0, seed=62, run=lambda u, w: 0.4 - 0.8 * w)
    # eyes screwed up with the effort
    art(s, 'head', 'front', ['dd....dd', 'kkd..dkk', '.kk..kk.'], {'k': BLACK, 'd': AIRY[0]}, at=(0, 1))
    art(s, 'cheek', 'front', ['...', '.r.', '...'], {'r': rgb('e9b9c6')})
    flat(s, 'lips', AIRY[0]); flat(s, 'lips', BLACK, ('front',))
    for n in ('head', 'cheek', 'lips'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    c = s.px[fx + x, fy + y]
                    if c != BLACK: s.px[fx + x, fy + y] = c[:3] + (184,)
    # and what it draws after it
    key = {k: c[:3] + (184,) for k, c in zip('abc', (AIRY[1], AIRY[2], AIRY[3]))}; key['.'] = CLEAR
    for f in ('left', 'right'):
        flat(s, 'tail', CLEAR, (f,)); art(s, 'tail', f, ['cccbbb..aa....', 'ccccbbbbb..aa.', '...cccbbbbaa..', 'ccbb...bb...a.'], key, turn=f == 'right')
    for f in ('front', 'back'):
        flat(s, 'lock', CLEAR, (f,)); art(s, 'lock', f, ['cbb...', 'ccbba.', '......', 'cbbaa.', 'ccb...', '......'], key, turn=f == 'back')


SCALE.update({'mosquito': 14, 'drop': 12, 'quilt': 12, 'creak': 10, 'thought': 14, 'alarm': 16, 'shadow': 12, 'draught': 14})
_wings = {'wing_l': {'rot': (0, -18, -16)}, 'wing_r': {'rot': (0, 18, 16)}}
POSES.update({'mosquito': [dict(_wings, **legs(0)), dict(_wings, **legs(1), belly={'rot': (14, 0, 0)}, head={'rot': (24, 0, 0)}, body={'rot': (18, 0, 0)})], 'drop': [{}, {'neck': {'scale': (0.9, 1.35, 0.9)}, 'tip': {'scale': (0.9, 1.4, 0.9)}, 'body': {'scale': (0.88, 1.1, 0.88)}}]})

import quiet_cock                                                       # (the First Cockerel, who is large enough for a file of his own)
import quiet_man                                                        # (the Night Watchman and his cart)
import quiet_guards                                                     # (two guards made after his plans)
import quiet_wards                                                      # (whoever comes for things, and a chick)
import quiet2_mobs                                                      # (the second part of the chapter)



def write_java():
    body = '\n\n'.join(MODELS[n].java() for n in MODELS)
    text = '''package com.windykindy49.dreamrift.quiet.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.util.math.Direction;
import java.util.Set;

/** Written by tools/quiet_mobs.py, which draws the skins as well: the forms of whoever comes by night. Not to be edited by hand. */
final class QuietForms {
    /** (what is flat is laid twice, once for each of its faces, a hair apart) */
    private static final Set<Direction> TOP = Set.of(Direction.DOWN), UNDER = Set.of(Direction.UP), FORE = Set.of(Direction.NORTH), HIND = Set.of(Direction.SOUTH), ONE = Set.of(Direction.WEST), OTHER = Set.of(Direction.EAST);

    private QuietForms() {
    }

''' + body + '\n}\n'
    import re
    out = []
    for block in text.split('    static TexturedModelData '):
        for v in set(re.findall(r'ModelPartData (p_\w+) =', block)):
            if len(re.findall(r'\b' + v + r'\b', block)) == 1:
                block = block.replace(f'ModelPartData {v} = ', '')
        out.append(block)
    text = '    static TexturedModelData '.join(out)
    if 'Dilation(' not in text:
        text = text.replace('import net.minecraft.client.model.Dilation;\n', '')
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    if not os.path.exists(JAVA) or open(JAVA, encoding='utf-8').read() != text:
        open(JAVA, 'w', encoding='utf-8').write(text)


def skins():
    n = 0
    for name, m in MODELS.items():
        s = m.skin(0)
        for v in range(getattr(m, 'variants', 1)):
            m.skin(v).save(f'entity/quiet/{name}' + (f'_{v}' if hasattr(m, 'variants') else '') + '.png')
            n += 1
        if hasattr(m, 'glow'):
            m.glow(s).save(f'entity/quiet/{name}_glow.png')
            n += 1
        for more, f in getattr(m, 'more', {}).items():
            f(m.skin(0)).save(f'entity/quiet/{name}_{more}.png')
            n += 1
    print(n, 'skins of the quiet hour')


def look(out, names):
    sys.path.insert(0, os.path.join(HERE, 'preview'))
    from render import quads, draw
    rows = []
    for name in names:
        name, _, v = name.partition(':')
        m = MODELS[name]
        sk = m.skin(int(v or 0))
        tex = [(sk.img, False)] + ([(m.glow(sk).img, True)] if hasattr(m, 'glow') and os.environ.get('GLOW') else [])
        ims = []
        for p in POSES.get(name, [{}]):
            qs = quads(m.tree(p))
            for y, pt in ((-35, 18), (-90, 8), (180, 0), (145, 18)):
                ims.append(draw(qs, tex, yaw=y, pitch=pt, px=SCALE.get(name, 8), bg=(96, 92, 110, 255)))
        w, h = sum(i.width for i in ims) + 8 * len(ims), max(i.height for i in ims)
        r = Image.new('RGBA', (w, h), (96, 92, 110, 255)); x = 0
        for i in ims:
            r.paste(i, (x, h - i.height)); x += i.width + 8
        rows.append(r)
    W, H = max(r.width for r in rows), sum(r.height for r in rows)
    o = Image.new('RGB', (W, H), (96, 92, 110)); y = 0
    for r in rows:
        o.paste(r.convert('RGB'), (0, y)); y += r.height
    o.save(out); print(out, o.size)


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'look':
        look(sys.argv[2], sys.argv[3:] or list(MODELS))
    else:
        write_java()
        skins()
