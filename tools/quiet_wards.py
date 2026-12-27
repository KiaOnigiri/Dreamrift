"""«The quiet hour»: whoever comes for things that need a quiet night, and what comes out of one of them. The Chill, who is cold himself and wants to sit by something warm; the moth that has tied a napkin
round its neck; the snail with a cottage on its back; and the chick that hatches from an egg out of a dream. Told as the others are (bed_form.py); quiet_mobs.py writes their forms and skins with theirs."""
from bed_form import SCALE, POSES
from px import rgb
from skin import Skin
from quiet_skin import Mob, pal, clump, flat, art, both, dots, SIDES, ROUND, CLEAR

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
m.box('jaw', 'jaw', (-3, 0, -4), (6, 2, 6))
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
PELT = pal('5a4434', '745a45', '91735a', 'ad8f72')
MANE = pal('c4aa86', 'dcc8a6', 'f0e4c8')
WINGS = pal('7a5344', 'a5766a', 'c99a86', 'e4c3a8')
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


@t.paint
def _(s, v):
    clump(s, 'chest', PELT, 1.8, amp=0.7, cell=2.6, seed=21); clump(s, 'head', PELT, 2.0, amp=0.6, cell=2.6, seed=22)
    clump(s, 'mane', MANE, 1.2, amp=0.8, cell=2.2, seed=23, light={'back': 0}); flat(s, 'mane', CLEAR, ('back',))
    for f in ('left', 'right'): art(s, 'mane', f, ['..', '. ', '..', ' .', '..', '. '] if f == 'left' else ['..', ' .', '..', '. ', '..', ' .'], {}, at=(1 if f == 'left' else 0, 0))
    both(s, 'head', ['..kk', '..kk', '..kk'], {'k': INK}, at=(0, 1)); art(s, 'head', 'front', ['.....', 'k...k', 'k...k', 'k...k', '.mmm.'], {'k': INK, 'm': MANE[1]})
    dots(s, 'head', {'left': [(1, 1)], 'right': [(2, 1)]}, rgb('8b86a0'))
    # rings round its belly
    clump(s, 'belly', PELT, 2.0, amp=0.6, cell=2.6, seed=24)
    for f in ('left', 'right', 'top', 'bottom'):
        fx, fy, fw, fh = s.faces('belly')[f]
        for y in range(fh):
            for x in range(fw):
                a = x if f == 'left' else fw - 1 - x if f == 'right' else fh - 1 - y
                if a in (1, 4, 7): s.px[fx + x, fy + y] = MANE[0 if f == 'bottom' else 1] if a != 7 else PELT[0]
    clump(s, 'leg', PELT, 1.0, amp=0.5, seed=25); flat(s, 'tongue', rgb('c9767a')); dots(s, 'tongue', {'front': [(0, 0)]}, rgb('a3555c'))
    for f in ('top', 'bottom'):
        flat(s, 'horn', CLEAR, (f,)); art(s, 'horn', f, [' a ', 'aaa', ' a ', 'aaa', ' a '], {'a': MANE[0]})
        for n, rows, keys in (('wing', FORE[0], dict(zip('abck', (WINGS[0], WINGS[1], WINGS[3], INK)))), ('hind', FORE[1], dict(zip('abcdk', (WINGS[0], WINGS[1], WINGS[2], WINGS[3], INK))))):
            rows = rows.strip('\n').split('\n'); flat(s, n, CLEAR, (f,)); art(s, n, f, rows[::-1] if f == 'top' else rows, keys)
    # white with a red check; and it has been at something already
    for f in ('front', 'back'): art(s, 'napkin', f, ['wrwrw', 'rwrwr', 'wrwrw', ' wrw ', '  w  '], {'w': rgb('f3f1ea'), 'r': rgb('c4413f')})


SCALE['moth'] = 12
_fly = {'wing_l': {'rot': (0, 6, -14)}, 'wing_r': {'rot': (0, -6, 14)}, 'hind_l': {'rot': (0, -14, -8)}, 'hind_r': {'rot': (0, 14, 8)}}
_sit = {'wing_l': {'rot': (8, -58, 24)}, 'wing_r': {'rot': (8, 58, -24)}, 'hind_l': {'rot': (0, -52, 14)}, 'hind_r': {'rot': (0, 52, -14)}, 'head': {'rot': (26, 0, 0)}, 'body': {'rot': (10, 0, 0), 'move': (0, 2, 0)}}
POSES['moth'] = [_fly, _sit]


# ================================================================== the snail that has brought its house along
# a cottage as the villagers build them: a sill of stone, walls of plaster between beams, a roof in steps, and somebody's lamp in the window. When it is frightened it goes in, and shuts the shutters
SLUG = pal('6d7259', '868b6e', 'a1a585', 'bec19f')
ROOF = pal('5b2a22', '74382c', '8f4a38', 'a86149')
WALL = pal('c9b995', 'ddcfae', 'ece2c6')
BEAM = pal('4a3322', '65472f', '7f5c3d')
STONE = pal('6f6f6f', '868686', '9d9d9d')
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
n_.box('stack', 'stack', (-1, -4, -1), (2, 5, 2))
for s_, side in ((1, 'l'), (-1, 'r')):
    n_.part(f'shut_{side}', 'house', (4.1 * s_, -4, -1))
    if s_ == 1: n_.box('shut_l', 'shutter', (0, -1, 0), (0, 3, 3))
    else: n_.box('shut_r', 'shutter_', (0, -1, 0), (0, 3, 3), like='shutter', mirror=True)


@n_.paint
def _(s, v):
    for k, (n, b) in enumerate((('rear', 1.4), ('tip', 1.6), ('mid', 1.2), ('fore', 1.5), ('neck', 1.7), ('head', 2.0), ('stalk', 1.8), ('eye', 2.4))):
        clump(s, n, SLUG, b, amp=0.8, cell=2.6, seed=31 + k, run=(lambda u, w: 0.0) if n in ('stalk', 'eye') else (lambda u, w: 0.5 - 0.9 * w))
    # eyes at the ends of its stalks, half shut: it is only half awake itself. And somebody's lettuce
    art(s, 'eye', 'front', ['..', 'kk'], {'k': INK}); both(s, 'eye', ['..', '.k'], {'k': INK})
    art(s, 'head', 'front', ['.....', '.....', '.....', '.ddd.', '.....'], {'d': SLUG[0]}); dots(s, 'head', {'front': [(1, 4), (3, 3)]}, rgb('7fae4a'))
    # the walls: a sill of stones, posts at the corners and a beam under the roof, and a window
    flat(s, 'house', WALL[1]); clump(s, 'house', WALL, 1.4, amp=0.8, cell=2.4, seed=41, faces=ROUND)
    wall = ['bbbbbbbbb', 'b.......b', 'b..www..b', 'b..wlw..b', 'b..lww..b', 'bttssttsb', 'sttsstsss']
    key = {'b': BEAM[1], 'w': LAMP[0], 'l': LAMP[1], 's': STONE[1], 't': STONE[2]}
    art(s, 'house', 'right', wall, key, turn=True); art(s, 'house', 'left', wall, key)
    art(s, 'house', 'back', ['bbbbbbbb', 'b......b', 'b..bb..b', 'b......b', 'b......b', 'bttssttb', 'sttsstss'], key)
    art(s, 'house', 'front', ['bbbbbbbb', 'b.bbbb.b', 'b.bkkb.b', 'b.bkkb.b', 'b.bkkb.b', 'bsbkkbtb', 'stbkkbss'], {**key, 'k': INK})
    # the roof in steps, its rows of shingles one over another
    for n, b in (('eaves', 1.3), ('roof', 1.6), ('ridge', 2.2)):
        clump(s, n, ROOF, b, amp=0.8, cell=2.0, seed=44, grain=(0.8, 1.6), light={'top': 0.5, 'bottom': -1.2})
    clump(s, 'stack', STONE, 0.9, amp=0.7, cell=1.8, seed=45); flat(s, 'stack', INK, ('top',))
    for f in ('left', 'right'): art(s, 'shutter', f, ['aaa', 'bab', 'aaa'], {'a': rgb('5d8088'), 'b': rgb('46636b')})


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
_in = {'neck': {'move': (0, -1, 7), 'rot': (24, 0, 0), 'scale': (1, 1, 0.7)}, 'head': {'rot': (-24, 0, 0), 'move': (0, 0, 1)}, 'fore': {'move': (0, 0, 4), 'scale': (1, 0.6, 0.6)}, 'rear': {'move': (0, 0, -4), 'scale': (1, 0.7, 0.6)}, 'stalk_l': {'rot': (8, 0, -14), 'scale': (1, 0.4, 1)}, 'stalk_r': {'rot': (8, 0, 14), 'scale': (1, 0.4, 1)}, 'mid': {'scale': (1, 0.5, 1)}, 'shell': {'move': (0, 4, 0)}}
POSES['snail'] = [{'shut_l': {'rot': (0, 160, 0)}, 'shut_r': {'rot': (0, -160, 0)}}, _in]


# ================================================================== the chick of the First Cockerel
# a chick as they all are, but that its down is of the colour of the sky a little before six, half its egg is still on its head for a nightcap, and in its throat there is a very small sun
DOWN = pal('c98a45', 'e5ab58', 'f6c873', 'fbdf9b')
SHELL = pal('bdb8cc', 'd9d5e1', 'efecf2')
HORNY = pal('b9701f', 'e29a33')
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


@k_.paint
def _(s, v):
    clump(s, 'body', DOWN, 1.8, amp=0.7, cell=2.4, seed=51, run=lambda u, w: 0.5 - 1.0 * w); clump(s, 'head', DOWN, 2.0, amp=0.6, cell=2.4, seed=52); clump(s, 'wing', DOWN, 1.4, amp=0.6, cell=2.0, seed=53)
    art(s, 'head', 'front', ['....', '....', 'k..k', '....', '....'], {'k': INK}); both(s, 'head', ['....', '....', '...k'], {'k': INK})
    flat(s, 'beak', HORNY[1]); flat(s, 'beak', HORNY[0], ('bottom',)); flat(s, 'low', HORNY[0]); flat(s, 'leg', HORNY[1])
    for f in ('top', 'bottom'): flat(s, 'toes', CLEAR, (f,)); art(s, 'toes', f, ['a a', 'aaa', ' a '], {'a': HORNY[1]})
    # the shell: chalk-white, with specks like a starry sky, broken off in points
    clump(s, 'cap', SHELL, 1.4, amp=0.5, cell=2.4, seed=54); flat(s, 'cap', CLEAR, ('bottom',))
    dots(s, 'cap', {'front': [(1, 1)], 'left': [(3, 0), (1, 2)], 'right': [(1, 1), (4, 0)], 'back': [(3, 1)], 'top': [(1, 1), (3, 3)]}, rgb('6b72ac'))
    for f in ROUND:
        for x in range(5):
            for y in range(4 - (1, 2, 0, 1, 2, 0, 1)[(s.strip_x('cap', f, x)) % 7], 4): s.put('cap', f, x, y, CLEAR)
    art(s, 'body', 'front', ['.oo.', '.xx.'], {'o': SUN[0], 'x': SUN[1]}, at=(0, 1)); art(s, 'body', 'front', ['.oxo.', '.oxo.', '.....', '.....'], {'o': SUN[0], 'x': SUN[1]})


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
