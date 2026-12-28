"""«The quiet hour»: whoever comes for things that need a quiet night, and what comes out of one of them. The Chill, who is cold himself and wants to sit by something warm; the moth that has tied a napkin
round its neck; the snail with a cottage on its back; and the chick that hatches from an egg out of a dream. Told as the others are (bed_form.py); quiet_mobs.py writes their forms and skins with theirs."""
import math
from bed_form import SCALE, POSES
from px import rgb
from skin import Skin
from quiet_skin import Mob, pal, clump, flat, art, both, dots, lay, key, step, Fur, Down, Hide, Grain, SIDES, ROUND, CLEAR, BOG, AROUND
from tone import tones
from bed_form import _hash

INK = rgb('07060c')

# ================================================================== the Chill
# he is blue with cold to the bone; what he has about his shoulders is a sheet off somebody's line, frozen stiff
ICE = pal('4a5f86', '6079a2', '7c96bb', '9db4d0', 'bfd1e2')
RAW = pal('6d5680', '8d729b', 'ab90b4')
LINEN = pal('93a4c0', 'b4c2d6', 'd3dde8', 'eef3f7')
SNOW = pal('c3d8ea', 'e2eef6', 'fbfeff')
m = Mob('chill', 64, 64)
m.part('hips', None, (0, 12, 1))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'thigh_{side}', 'hips', (2 * s_, 0, 0), (-16, 0, 3 * s_))
    m.part(f'shin_{side}', f'thigh_{side}', (0, 6, 0), (18, 0, -4 * s_))
    if s_ == 1:
        m.box('thigh_l', 'thigh', (-1.5, 0, -1.5), (3, 6, 3)); m.box('shin_l', 'shin', (-1.5, 0, -1.5), (3, 6, 3))
    else:
        m.box('thigh_r', 'thigh_', (-1.5, 0, -1.5), (3, 6, 3), like='thigh', mirror=True); m.box('shin_r', 'shin_', (-1.5, 0, -1.5), (3, 6, 3), like='shin', mirror=True)
m.part('torso', 'hips', (0, 1, 0), (28, 0, 0))
m.box('torso', 'torso', (-3, -12, -2), (6, 12, 4))
# the sheet goes round him from his shoulders to his knees, and its hem is icicles
m.part('sheet', 'torso', (0, -12, 0))
m.box('sheet', 'sheet', (-4, -1, -3), (8, 14, 6), grow=0.25)
m.part('head', 'torso', (0, -12, -1), (-18, 0, 0))
m.box('head', 'head', (-4, -7, -5), (8, 7, 8))
m.box('head', 'rime', (-4, -7, -5), (8, 7, 8), grow=0.5)
m.part('jaw', 'head', (0, 0, 0))
m.box('jaw', 'jaw', (-3, 0, -4), (6, 2, 6), grow=-0.03)
m.part('nose', 'head', (0, -3, -5))
m.box('nose', 'nose', (-1, 0, -2), (2, 2, 2))
m.box('nose', 'drip', (-0.5, 2, -2), (1, 2, 1))
# both arms about himself: each hand on the other shoulder
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'arm_{side}', 'torso', (4.5 * s_, -10, 0), (-50 if s_ == 1 else -40, 0, -8 * s_))
    m.part(f'fore_{side}', f'arm_{side}', (0, 6, 0), (-90, 62 * s_, 6 * s_))
    if s_ == 1:
        m.box('arm_l', 'arm', (-1.5, -1, -1.5), (3, 7, 3)); m.box('fore_l', 'fore', (-1.5, 0, -1.5), (3, 8, 3))
    else:
        m.box('arm_r', 'arm_', (-1.5, -1, -1.5), (3, 7, 3), like='arm', mirror=True); m.box('fore_r', 'fore_', (-1.5, 0, -1.5), (3, 8, 3), like='fore', mirror=True)
HEM = (3, 1, 2, 0, 3, 2, 1, 3, 0, 2, 1, 3, 2, 0)


@m.paint
def _(s, v):
    for k, (n, b) in enumerate((('thigh', 1.6), ('shin', 1.8), ('torso', 1.4), ('head', 2.2), ('jaw', 1.6), ('arm', 1.8), ('fore', 2.0))):
        clump(s, n, ICE, b, amp=0.9, cell=2.8, seed=3 + k, run=lambda u, w: 0.5 - 1.0 * w)
    # eyes sunk so deep that there is no bottom to them, and teeth that never meet for long
    art(s, 'head', 'front', ['........', '........', 'dkk..kkd', 'dkk..kkd', '.d....d.', '........', 'dt.tt.td'], {'k': INK, 'd': ICE[0], 't': SNOW[1]})
    flat(s, 'jaw', ICE[0], ('top',)); art(s, 'jaw', 'front', ['t.tt.t'], {'t': SNOW[1]})
    # hands and feet are raw, and so is his nose
    for n, a in (('fore', 5), ('shin', 4)):
        for f in ROUND:
            for x in range(3):
                for y in range(a + (x % 2), s.faces(n)[f][3]): s.put(n, f, x, y, RAW[1 if x != 1 else 2])
        flat(s, n, RAW[0], ('bottom',))
    clump(s, 'nose', RAW, 1.4, amp=0.4, seed=12); flat(s, 'drip', SNOW[1]); dots(s, 'drip', {'front': [(0, 0)]}, SNOW[0])
    # his hair was wet when the wind got into it: frost lies on it, and hangs down at the sides
    for f in SIDES: flat(s, 'rime', CLEAR, (f,))
    clump(s, 'rime', SNOW, 1.6, faces=('top',), amp=0.7, cell=2.6, seed=13, light={'top': 0})
    for f, rows in (('front', ['babbabba', 'b.b..b.a']), ('left', ['bbabbabb', 'abb.babb', '.b..a.bb', '......a.']), ('right', ['bbabbabb', 'bbab.bba', 'bb.a..b.', '.a......']), ('back', ['babbabba', 'bbabbabb', 'ab.bb.ba', '.b..b..a'])):
        art(s, 'rime', f, rows, {'a': SNOW[1], 'b': SNOW[2]})
    clump(s, 'sheet', LINEN, 1.8, amp=0.9, cell=3.0, seed=14, grain=(1.3, 0.6), run=lambda u, w: 0.7 - 1.2 * w)
    flat(s, 'sheet', CLEAR, ('bottom',))
    for f in ROUND:
        fx, fy, fw, fh = s.faces('sheet')[f]
        for x in range(fw):
            long = HEM[s.strip_x('sheet', f, x) % 14]
            s.put('sheet', f, x, 8, rgb('7f93c0'))
            for k in range(3): s.put('sheet', f, x, 11 + k, CLEAR if k >= long else SNOW[1 if k < long - 1 else 2])
    # it is open before, where he holds it together
    art(s, 'sheet', 'front', ['.  ', '   ', '   ', '   ', '   '] + ['.  '] * 9, {}, at=(2, 0))
    for y in range(14): s.px[s.faces('sheet')['front'][0] + 5, s.faces('sheet')['front'][1] + y] = s.px[s.faces('sheet')['front'][0] + 5, s.faces('sheet')['front'][1] + y]


def chill_rug(s):
    """What somebody has put about his shoulders, in grey: the game dips it in whatever dye it had."""
    g = Skin(s.w, s.h); g.boxes = dict(s.boxes); WOOL = pal('b0b0b0', 'cccccc', 'e6e6e6', 'ffffff')
    clump(g, 'sheet', WOOL, 1.6, amp=0.9, cell=2.2, seed=15)
    flat(g, 'sheet', CLEAR, ('bottom',))
    for f in ROUND:
        fw = g.faces('sheet')[f][2]
        for x in range(fw):
            g.put('sheet', f, x, 10, WOOL[3]); g.put('sheet', f, x, 13, CLEAR if x % 2 else WOOL[2])
    return g


m.more = {'rug': chill_rug}
SCALE['chill'] = 11
def _chill(kneels=0.0, basks=0.0, warm=0.0):
    """How he is held, in degrees: the same angles stand in ThingFolk.ChillModel."""
    b = basks * kneels
    return {'hips': {'move': (0, 6 * kneels, 2 * kneels)}, 'thigh_l': {'rot': (-66 * kneels + 9 * warm, 0, 8 * kneels)}, 'thigh_r': {'rot': (-66 * kneels + 9 * warm, 0, -8 * kneels)}, 'shin_l': {'rot': (92 * kneels - 12 * warm, 0, 0)},
        'shin_r': {'rot': (92 * kneels - 12 * warm, 0, 0)}, 'arm_l': {'rot': (-26 * kneels - 40 * b, 0, -6 * kneels)}, 'arm_r': {'rot': (-26 * kneels - 40 * b, 0, 6 * kneels)},
        'fore_l': {'rot': (50 * kneels + 22 * b, -34 * kneels - 28 * b, 0)}, 'fore_r': {'rot': (50 * kneels + 22 * b, 34 * kneels + 28 * b, 0)}, 'jaw': {'move': (0, 1 - warm, 0)}, 'torso': {'rot': (-24 * warm, 0, 0)}, 'head': {'rot': (14 * warm, 0, 0)}}


POSES['chill'] = [{}, _chill(1), _chill(1, 1), _chill(0, 0, 1)]


# ================================================================== the moth that eats
# as soft as a chair, and patterned like the curtains it has lived on; it has tied a napkin round its neck, and means to stay for the pudding
PELT = tones('2f2119', '4a3529', '68503d', '876b53', 'a68a6d', 'c3aa8c', 'dfcbb0', n=9)
MANE = tones('77603f', '9f8560', 'c4aa86', 'dcc8a6', 'f0e4c8', 'fffaf0', n=9)
WINGS = tones('4e2f28', '7a5344', 'a5766a', 'c99a86', 'e4c3a8', 'f8e6d2', n=9)
t = Mob('moth', 64, 64)
t.part('body', None, (0, 15, 0))
t.box('body', 'chest', (-3, -3, -3), (6, 6, 5))
t.box('body', 'mane', (-3, -3, -3), (6, 6, 3), grow=0.5)
t.part('head', 'body', (0, 0, -3), (10, 0, 0))
t.box('head', 'head', (-2.5, -2, -4), (5, 5, 4))
t.part('tongue', 'head', (0, 3, -3))
t.box('tongue', 'tongue', (-0.5, 0, -1), (1, 3, 1))
for s_, side in ((1, 'l'), (-1, 'r')):
    t.part(f'horn_{side}', 'head', (1 * s_, -2, -3), (-40, -30 * s_, 0))
    if s_ == 1: t.box('horn_l', 'horn', (-1, 0, -5), (3, 0, 5))
    else: t.box('horn_r', 'horn_', (-2, 0, -5), (3, 0, 5), like='horn', mirror=True)
# the napkin: tucked in under the chin
t.part('napkin', 'body', (0, 2, -4), (-14, 0, 0))
t.box('napkin', 'napkin', (-2.5, 0, 0), (5, 5, 0))
t.part('belly', 'body', (0, 0, 2), (-20, 0, 0))
t.box('belly', 'belly', (-2.5, -2.5, 0), (5, 5, 8))
for s_, side in ((1, 'l'), (-1, 'r')):
    t.part(f'wing_{side}', 'body', (2 * s_, -3, -2)); t.part(f'hind_{side}', 'body', (2 * s_, -2.5, 1))
    if s_ == 1:
        t.box('hind_l', 'hind', (0, 0, -1), (9, 0, 9)); t.box('wing_l', 'wing', (0, 0, -3), (14, 0, 9))
    else:
        t.box('hind_r', 'hind_', (-9, 0, -1), (9, 0, 9), like='hind', mirror=True); t.box('wing_r', 'wing_', (-14, 0, -3), (14, 0, 9), like='wing', mirror=True)
for k, z in enumerate((-2, 0, 2)):
    for s_, side in ((1, 'l'), (-1, 'r')):
        t.part(f'leg{k}_{side}', 'body', (2 * s_, 3, z - 0.5), ((-14 + 14 * k), 0, -24 * s_))
        t.box(f'leg{k}_{side}', 'leg' if k == 0 and s_ == 1 else f'leg{k}{side}', (-0.5, 0, -0.5), (1, 5, 1), like=None if k == 0 and s_ == 1 else 'leg')
# wings from above: a dark rim, a band, and an eye that looks at whoever would eat it; the front edge is the lowest row
FORE = ["""
      aaaaa   
   aaabbbbba  
 aabbbccccbba 
abbcccckkccbba
bbccccakkaccba
bcccccaaaaccba
bbcccbbccccba 
abbbbaabbbba  
 aaaa  aaaa   """, """
  aaaaa  
 abbbbba 
abcdddcba
bcdddddca
bcddkddca
bccdddcba
bbccccba 
abbbbba  
 aaaaa   """]


def _wing(f, name, rows, face):
    """The scales on a wing lie along its veins, which run out from where it is fastened: pale between them, darker on them, and its rim is frayed. The letters say what is where: a the rim, b a band,
    c and d what is pale, k the eye on it."""
    rows = rows.strip('\n').split('\n'); rows = rows[::-1] if face == 'top' else rows; high = len(rows)
    for y, row in enumerate(rows):
        for x, c in enumerate(row.ljust(f.faces(name)[face][2])):
            if c == ' ': f.put(name, face, x, y, CLEAR); continue
            if c == 'k': f.put(name, face, x, y, INK); continue
            r = (y if face == 'top' else high - 1 - y) - high * 0.55; a = math.degrees(math.atan2(r, x + 2.5)); vein = min(abs(a - g) for g in (-40, -18, 2, 22, 44)) < 60.0 / (x + 4)
            t = {'a': 1.4, 'b': 3.4, 'c': 6.4, 'd': 7.2}[c] - (1.3 if vein and c != 'a' else 0) + (_hash(x + 31, y, len(name)) - 0.5) * (1.5 if c in 'ab' else 0.9) - (0.8 if x == 0 else 0)
            f.put(name, face, x, y, WINGS[max(0, min(8, int(round(t - (1 if face == 'bottom' else 0)))))])


@t.live
def _(f, v):
    lay(f, 'chest', PELT, Fur('chest', (6, 6, 5)), lift=0.02)
    lay(f, 'mane', MANE, Fur('mane', (6, 6, 3), 3, (1, 2), deep=1.2, ragged=True), contrast=0.7, rise=0.0, lift=0.02, solid=False)
    lay(f, 'head', PELT, lambda n: Down(n, 9, 0.8), lift=0.04); lay(f, 'belly', PELT, Fur('belly', (5, 5, 8), 3, (1, 2), lies='back'), lift=0.04)
    lay(f, 'leg', PELT, lambda n: Grain(n, 'y', 9, 0.8), lift=-0.10); lay(f, 'horn', MANE, None, solid=False); lay(f, 'tongue', tones('8a3f48', 'b05a60', 'd17f80', 'eeb0a8', n=5), None, round=0.5)
    f.paint(tidy=False)
    f.over(f.stuff['mane'].grain.cut, ['mane']); flat(f, 'mane', CLEAR, ('back',))
    # a large eye on each side of its face, and a pale muzzle
    art(f, 'head', 'front', ['.4.4.', 'k...k', 'k.5.k', 'k565k', '.454.'], key(MANE, k=INK))
    for face, x in (('left', 0), ('right', 3)):
        for y in (1, 2, 3): f.put('head', face, x, y, INK)
    art(f, 'belly', 'back', ['43434', '32223', '42124', '32223', '43434'], key(PELT))
    # rings round its belly, ragged as the fur is
    for face in ('left', 'right', 'top', 'bottom'):
        fw, fh = f.faces('belly')[face][2:]
        for y in range(fh):
            for x in range(fw):
                a, q = (x, y) if face == 'left' else (fw - 1 - x, y) if face == 'right' else (fh - 1 - y, x)
                b = a + (1 if _hash(q + AROUND[face], a // 3, 8) > 0.7 else 0)
                if b in (1, 4): f.put('belly', face, x, y, MANE[(5 if b == a else 4) - (2 if face == 'bottom' else 0) + (1 if q % 2 else 0)])
                elif b >= 7: step(f, 'belly', face, x, y, -2)
    for face in ('top', 'bottom'):
        flat(f, 'horn', CLEAR, (face,)); art(f, 'horn', face, [' 5 ', '363', ' 5 ', '363', ' 4 '], key(MANE))
        for n, rows in (('wing', FORE[0]), ('hind', FORE[1])): _wing(f, n, rows, face)
    # white with a red check, tucked in; and it has been at something already
    L = tones('b8323a', 'd9696a', 'efb3ab', 'f6efe6', 'ffffff', n=6)
    for face in ('front', 'back'): art(f, 'napkin', face, ['42424', '20202', '42424', ' 202 ', '  4  '] if face == 'front' else ['31313', '20202', '31313', ' 202 ', '  3  '], key(L)); dots(f, 'napkin', {face: [(3, 2)]}, rgb('8a5a34'))


SCALE['moth'] = 12
_fly = {'wing_l': {'rot': (0, 6, -14)}, 'wing_r': {'rot': (0, -6, 14)}, 'hind_l': {'rot': (0, -14, -8)}, 'hind_r': {'rot': (0, 14, 8)}}
_sit = {'wing_l': {'rot': (8, -58, 24)}, 'wing_r': {'rot': (8, 58, -24)}, 'hind_l': {'rot': (0, -52, 14)}, 'hind_r': {'rot': (0, 52, -14)}, 'head': {'rot': (26, 0, 0)}, 'body': {'rot': (10, 0, 0), 'move': (0, 2, 0)}}
POSES['moth'] = [_fly, _sit]


# ================================================================== the snail that has brought its house along
# a cottage as the villagers build them: a sill of stone, walls of plaster between beams, a roof in steps, and somebody's lamp in the window. When it is frightened it goes in, and shuts the shutters
SLUG = tones('3d422e', '59603f', '788058', '979e75', 'b5ba94', 'd3d6b6', 'eff0da', n=9)
ROOF = tones('3a1512', '5b241c', '80372a', 'a04d39', 'bd6b50', 'd8906f', 'efbb9c', n=9)
WALL = tones('9c8a68', 'c0ad88', 'ddcfae', 'ece2c6', 'f9f3e0', n=7)
STONE = tones('45454a', '606065', '7d7d80', '9a9a9b', 'b8b8b6', 'd4d4d0', n=8)
SHUT = tones('27434b', '3b5c65', '557a83', '7a9da3', 'a4c0c2', n=6)
LAMP = pal('f0a93a', 'ffd978')
n_ = Mob('snail', 64, 64)
n_.part('rear', None, (0, 24, 5))
n_.box('rear', 'rear', (-3, -3, 0), (6, 3, 5))
n_.part('tip', 'rear', (0, 0, 5))
n_.box('tip', 'tip', (-2, -2, 0), (4, 2, 4))
n_.part('mid', None, (0, 24, 0))
n_.box('mid', 'mid', (-3, -4, -2), (6, 4, 7))
n_.part('fore', None, (0, 24, -2))
n_.box('fore', 'fore', (-3, -4, -5), (6, 4, 5))
n_.part('neck', 'fore', (0, -2, -4), (-30, 0, 0))
n_.box('neck', 'neck', (-2, -2, -5), (4, 4, 6))
n_.part('head', 'neck', (0, 0, -5), (30, 0, 0))
n_.box('head', 'head', (-2.5, -3, -4), (5, 5, 5))
for s_, side in ((1, 'l'), (-1, 'r')):
    n_.part(f'stalk_{side}', 'head', (1.5 * s_, -3, -2), (-10, 0, 18 * s_))
    n_.part(f'eye_{side}', f'stalk_{side}', (0, -5, 0))
    if s_ == 1: n_.box('stalk_l', 'stalk', (-0.5, -5, -0.5), (1, 5, 1)); n_.box('eye_l', 'eye', (-1, -1, -1), (2, 2, 2))
    else: n_.box('stalk_r', 'stalk_', (-0.5, -5, -0.5), (1, 5, 1), like='stalk', mirror=True); n_.box('eye_r', 'eye_', (-1, -1, -1), (2, 2, 2), like='eye', mirror=True)
n_.part('shell', None, (0, 20, 2), (-5, 0, 0))
n_.part('house', 'shell', (0, 0, 0))
n_.box('house', 'house', (-4, -7, -4), (8, 7, 9))
n_.box('house', 'eaves', (-5, -9, -5), (10, 2, 11))
n_.box('house', 'roof', (-3, -11, -5), (6, 2, 11))
n_.box('house', 'ridge', (-1, -12, -5), (2, 1, 11))
n_.part('stack', 'house', (2, -11, 3))
n_.box('stack', 'stack', (-1, -4, -1), (2, 5, 2), grow=-0.03)
for s_, side in ((1, 'l'), (-1, 'r')):
    n_.part(f'shut_{side}', 'house', (4.1 * s_, -4, -1))
    if s_ == 1: n_.box('shut_l', 'shutter', (0, -1, 0), (0, 3, 3))
    else: n_.box('shut_r', 'shutter_', (0, -1, 0), (0, 3, 3), like='shutter', mirror=True)


def _shingles(f, name, face, ramp, base):
    """A row of them to every two texels, each two wide and of a tone of its own, light along its upper edge; the next row begins half a shingle further on."""
    fw, fh = f.faces(name)[face][2:]
    out = face in ('top', 'bottom')                                              # (there the rows run along the house, and each lies over the one further out)
    for y in range(fh):
        for x in range(fw):
            a, q = (y, min(x, fw - 1 - x)) if out else (x, y)
            row = q // 2 if out else (q + (0 if fh > 1 else 1)) // 2; s = a + row % 2; one = _hash(s // 2, row + len(name) * 7, AROUND[face] + 5)
            t = base + (one - 0.5) * 2.6 + (0.9 if q % 2 == 0 else -0.9) - (0.7 if s % 2 else 0)
            f.put(name, face, x, y, ramp[max(0, min(len(ramp) - 1, int(round(t))))])


@n_.live
def _(f, v):
    for n in ('rear', 'tip', 'mid', 'fore', 'neck', 'head'): lay(f, n, SLUG, Hide, round=0.45, rise=0.0, lift=0.02)
    lay(f, ('stalk', 'eye'), SLUG, (1.6, 0.10), round=0.5, rise=0.0, lift=0.06)
    lay(f, 'house', WALL, (1.8, 0.10), round=0.1, contrast=0.7, rise=0.0, shade=0.30, lift=0.06); lay(f, ('eaves', 'roof', 'ridge'), ROOF, None, shade=0.0); lay(f, 'stack', STONE, None); lay(f, 'shutter', SHUT, None, solid=False)
    f.paint(tidy=False)
    # the edge of its foot is pale and frilled; and it is wet, so that the light sits on its back in spots
    for n in ('rear', 'tip', 'mid', 'fore'):
        for face in ROUND:
            fw, fh = f.faces(n)[face][2:]
            for x in range(fw): f.put(n, face, x, fh - 1, SLUG[7 if (x + AROUND[face]) % 3 else 5])
    for n, at in (('fore', ((1, 3), (4, 1))), ('head', ((1, 2), (3, 3))), ('neck', ((1, 2),)), ('rear', ((2, 1), (4, 3))), ('tip', ((1, 2),))): dots(f, n, {'top': at}, SLUG[8])
    # eyes at the ends of its stalks, half shut: it is only half awake itself. A mouth like a crease; and somebody's lettuce
    art(f, 'eye', 'front', ['67', 'kk'], key(SLUG, k=INK)); art(f, 'eye', 'top', ['67', '78'], key(SLUG))
    art(f, 'head', 'front', ['.....', '.....', '.....', '.222.', '.....'], key(SLUG)); f.put('head', 'front', 3, 4, rgb('8fbe55')); f.put('head', 'front', 2, 4, rgb('5f8f3a'))
    # the walls: plaster that has cracked, posts at the corners and a beam under the roof with the grain in them, a sill of stones, a window
    g = Grain('beams', 'x', 9, 1.4)
    wall = ['bbbbbbbbb', 'b.....c.b', 'b.fwwwc.b', 'b.fwlw..b', 'bcflww..b', 'b.ffff..b', 'stsstssts']
    seen = {'right': [r[::-1] for r in wall], 'left': wall, 'back': ['bbbbbbbb', 'b..c...b', 'b.c.b..b', 'b...b..b', 'b...bc.b', 'b...b..b', 'stsststs'], 'front': ['bbbbbbbb', 'b.ffff.b', 'bcfkkf.b', 'b.fkkfcb', 'b.fkkf.b', 'b.fkkf.b', 'stskkstt']}
    for face, rows in seen.items():
        fw = f.faces('house')[face][2]; dark = {'front': 0, 'left': 0, 'right': 0, 'back': 1}[face]
        for y, row in enumerate(rows):
            for x, c in enumerate(row):
                if c == 'b': f.put('house', face, x, y, BOG[max(0, min(8, int(round(5 - dark + g.push('front', x if y == 0 else y, 0 if y == 0 else 1 + x, 9, 9, None)))))])
                elif c == 'f': f.put('house', face, x, y, BOG[3 if (x + y) % 2 else 4])
                elif c in 'wl': f.put('house', face, x, y, LAMP['wl'.index(c)])
                elif c == 'k': f.put('house', face, x, y, INK)
                elif c == 'c': step(f, 'house', face, x, y, -3)
                elif c in 'st': f.put('house', face, x, y, STONE[(6 if c == 't' else 4) - dark - (1 if x and row[x - 1] == c else 0)])
    for x in range(1, 8): step(f, 'house', 'left', x, 1, -1); step(f, 'house', 'right', x, 1, -1)                    # (the shadow of the roof)
    # the roof in steps, its rows of shingles one over another, and moss on it where nobody looks
    for n, b in (('eaves', 4.0), ('roof', 4.6), ('ridge', 4.8)):
        for face in ROUND + ('top',): _shingles(f, n, face, ROOF, b + (0.8 if face == 'top' else -0.6 if face == 'back' else 0))
        flat(f, n, ROOF[1], ('bottom',))
    moss = (rgb('4f6b34'), rgb('6f8c45'))
    dots(f, 'eaves', {'back': [(1, 0), (2, 0), (2, 1)], 'right': [(1, 1), (2, 1), (2, 0)], 'left': [(9, 0)]}, moss[1]); dots(f, 'eaves', {'back': [(1, 1)], 'right': [(3, 1)], 'left': [(9, 1), (8, 1)]}, moss[0])
    # the chimney of bricks, with soot at its mouth
    for face in ROUND: art(f, 'stack', face, ['22', '53', '46', '64', '35'] if face in ('front', 'left') else ['11', '42', '35', '53', '24'], key(STONE))
    flat(f, 'stack', INK, ('top',))
    for face in ('left', 'right'): art(f, 'shutter', face, ['434', '252', '323'], key(SHUT))


def snail_glow(s):
    """The lamp behind its window."""
    g = Skin(s.w, s.h); g.boxes = dict(s.boxes)
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces('house')[f]
        for y in range(fh):
            for x in range(fw):
                if s.px[fx + x, fy + y] in LAMP: g.px[fx + x, fy + y] = s.px[fx + x, fy + y]
    return g


n_.glow = snail_glow
SCALE['snail'] = 12
_in = {'neck': {'move': (0, -1, 7), 'rot': (24, 0, 0), 'scale': (1, 1, 0.7)}, 'head': {'rot': (-24, 0, 0), 'move': (0, 0, 1)}, 'fore': {'move': (0, 0, 4), 'scale': (0.98, 0.6, 0.6)}, 'rear': {'move': (0, 0, -4), 'scale': (0.96, 0.7, 0.6)}, 'stalk_l': {'rot': (8, 0, -14), 'scale': (1, 0.4, 1)}, 'stalk_r': {'rot': (8, 0, 14), 'scale': (1, 0.4, 1)}, 'mid': {'scale': (1, 0.5, 1)}, 'shell': {'move': (0, 4, 0)}}
POSES['snail'] = [{'shut_l': {'rot': (0, 160, 0)}, 'shut_r': {'rot': (0, -160, 0)}}, _in]


# ================================================================== the chick of the First Cockerel
# a chick as they all are, but that its down is of the colour of the sky a little before six, half its egg is still on its head for a nightcap, and in its throat there is a very small sun
DOWN = tones('b06a24', 'd48f35', 'eeb146', 'fac95c', 'fedb7c', 'ffe9a6', 'fff6d4', n=9)
SHELL = tones('8580a0', 'a7a2bc', 'c5c1d3', 'dedbe6', 'f1eff5', 'ffffff', n=8)
HORNY = tones('7c3f12', 'a55c18', 'c97d24', 'e59f38', 'f7c05c', 'ffdc92', n=7)
SUN = pal('ff9a2e', 'fff0b0')
k_ = Mob('chick', 64, 32)
k_.part('body', None, (0, 19, 0))
k_.box('body', 'body', (-2.5, -2, -2), (5, 4, 5))
k_.part('head', 'body', (0, -1, -2))
k_.box('head', 'head', (-2, -5, -2), (4, 5, 4))
k_.part('beak', 'head', (0, -3, -2))
k_.box('beak', 'beak', (-1, 0, -2), (2, 1, 2))
k_.part('low', 'head', (0, -2, -2))
k_.box('low', 'low', (-1, 0, -1), (2, 1, 1))
k_.part('cap', 'head', (0, -4, 0), (-6, 0, 6))
k_.box('cap', 'cap', (-2.5, -3, -2.5), (5, 4, 5))
for s_, side in ((1, 'l'), (-1, 'r')):
    k_.part(f'wing_{side}', 'body', (2.5 * s_, -2, 0)); k_.part(f'leg_{side}', 'body', (1.5 * s_, 2, 1))
    if s_ == 1: k_.box('wing_l', 'wing', (0, 0, -1), (1, 3, 3)); k_.box('leg_l', 'leg', (-0.5, 0, -0.5), (1, 3, 1)); k_.box('leg_l', 'toes', (-1.5, 3, -2), (3, 0, 3))
    else: k_.box('wing_r', 'wing_', (-1, 0, -1), (1, 3, 3), like='wing', mirror=True); k_.box('leg_r', 'leg_', (-0.5, 0, -0.5), (1, 3, 1), like='leg', mirror=True); k_.box('leg_r', 'toes_', (-1.5, 3, -2), (3, 0, 3), like='toes', mirror=True)


@k_.live
def _(f, v):
    lay(f, ('body', 'head'), DOWN, lambda n: Down(n, 9, 0.95, 0.7), round=0.35, contrast=0.7, rise=0.0, shade=0.22, lift=0.10); lay(f, 'wing', DOWN, None, lift=0.04)
    lay(f, ('beak', 'low', 'leg', 'toes'), HORNY, None, round=0.4, rise=0.05, shade=0.2); lay(f, 'cap', SHELL, (1.6, 0.05), round=0.55, contrast=0.9, shade=0.0, lift=0.08, solid=False)
    f.paint(tidy=False)
    # its wings have quills already: two rows of them, pale at the ends; and beneath it the down is palest
    for face in ('left', 'right'): art(f, 'wing', face, ['676', '343', '676'], key(DOWN))
    for face in ROUND:
        for x in range(5): step(f, 'body', face, x, 3, 2 if x % 2 else 1)
    for x in (0, 3): f.put('head', 'front', x, 2, INK)
    f.put('head', 'right', 3, 2, INK); f.put('head', 'left', 0, 2, INK)
    art(f, 'beak', 'front', ['43'], key(HORNY)); art(f, 'beak', 'top', ['65', '54'], key(HORNY)); art(f, 'low', 'front', ['22'], key(HORNY))
    for face in ROUND: art(f, 'leg', face, ['4', '3', '2'] if face != 'back' else ['3', '2', '1'], key(HORNY))
    for face in ('top', 'bottom'): flat(f, 'toes', CLEAR, (face,)); art(f, 'toes', face, ['5 5', '434', ' 3 '], key(HORNY))
    # the shell: chalk-white, with specks like a starry sky, broken off in points; along the break one sees how thin it is
    flat(f, 'cap', CLEAR, ('bottom',))
    for face in ROUND:
        for x in range(5):
            n = (1, 2, 0, 1, 2, 0, 1)[f.strip_x('cap', face, x) % 7]
            for y in range(4 - n, 4): f.put('cap', face, x, y, CLEAR)
            f.put('cap', face, x, 3 - n, SHELL[3 if face != 'back' else 2])
    dots(f, 'cap', {'front': [(1, 1)], 'left': [(3, 0), (1, 1)], 'right': [(1, 1), (4, 0)], 'back': [(3, 1)], 'top': [(1, 1), (3, 3), (3, 0)]}, rgb('6b72ac'))
    dots(f, 'cap', {'front': [(3, 1)], 'top': [(0, 3)], 'left': [(4, 1)], 'right': [(2, 0)]}, rgb('a3a7cd'))
    art(f, 'body', 'front', ['.oo.', '.xx.'], {'o': SUN[0], 'x': SUN[1]}, at=(0, 1)); art(f, 'body', 'front', ['.oxo.', '.oxo.'], {'o': SUN[0], 'x': SUN[1]})


def chick_glow(s):
    g = Skin(s.w, s.h); g.boxes = dict(s.boxes)
    fx, fy, fw, fh = s.faces('body')['front']
    for y in range(fh):
        for x in range(fw):
            if s.px[fx + x, fy + y] in SUN: g.px[fx + x, fy + y] = s.px[fx + x, fy + y]
    return g


k_.glow = chick_glow
SCALE['chick'] = 22
_peep = {'low': {'rot': (34, 0, 0)}, 'beak': {'rot': (-14, 0, 0)}, 'head': {'rot': (-20, 0, 0)}, 'wing_l': {'rot': (0, 0, -50)}, 'wing_r': {'rot': (0, 0, 50)}}
POSES['chick'] = [{}, _peep]
