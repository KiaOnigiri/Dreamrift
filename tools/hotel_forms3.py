"""The hotel, told as in hotel_forms.py, which runs this file: the staff, the cat and those who dance."""
from hotel_form import *
from skin import _hash
from hotel_forms2 import GOLD, STARCH, STEEL, BLACK, RED, TYRE, HIDE, MOSS, CLARET, LIVERY, FACE, LINED, suitcase

BRASS = T('5a3810', '8a5c1a', 'b98526', 'dcab3c', 'f6dc80')
EYES = rgb('ffd27a')


def fringe(t):
    """An epaulette: braid above, and a fringe that hangs from it."""
    if t.face == 'top':
        return GOLD[3 if min(t.fx, t.fy, t.fw - 1 - t.fx, t.fh - 1 - t.fy) else 2]
    if t.face == 'bottom':
        return GOLD[0]
    return GOLD[3] if t.fy == 0 else GOLD[2 if t.fx % 2 else 1]


# ================================================================== Mr Five-To: a tailcoat with two rows of buttons, white gloves, and on the collar the bell of a reception desk
m = Model('porter', 128, 64)
for n, s in SIDES:
    m.part(n + '_leg', None, (2 * s, 8, 0))
    m.box(n + '_leg', 'leg' + Q(s), (-2, 0, -2), (4, 8, 4), **pair(s, 'leg'))
    m.part(n + '_shin', n + '_leg', (0, 8, 0))
    m.box(n + '_shin', 'shin' + Q(s), (-2, 0, -2), (4, 6, 4), **pair(s, 'shin'))
    m.part(n + '_foot', n + '_shin', (0, 6, 0))
    m.box(n + '_foot', 'foot' + Q(s), (-2, 0, -4), (4, 2, 6), **pair(s, 'foot'))
m.part('torso', None, (0, 8, 0))
m.box('torso', 'coat', (-4, -13, -2), (8, 13, 4))
m.box('torso', 'collar', (-3, -15, -3), (6, 2, 6))
m.box('torso', 'bow', (-2, -13, -3), (4, 2, 1))
for n, s in SIDES:
    m.part(n + '_tail', 'torso', (2 * s, -1, 2))
    m.box(n + '_tail', 'tail' + Q(s), (-2, 0, 0), (4, 13, 1), **pair(s, 'tail'))
m.part('keys', 'torso', (-4, -1, -2), (0, 62, 0))
m.box('keys', 'keys', (-2, 0, -1), (5, 7, 0))
m.part('head', 'torso', (0, -15, 0))
m.box('head', 'plate', (-5, -1, -5), (10, 1, 10))
m.box('head', 'gap', (-4, -3, -4), (8, 2, 8))
m.box('head', 'bell', (-5, -6, -5), (10, 3, 10))
m.box('head', 'dome', (-4, -8, -4), (8, 2, 8))
m.part('eyes', 'head')
m.box('eyes', 'eyes', (-3, -3, -4.05), (6, 2, 0))
m.part('knob', 'head', (0, -8, 0))
m.box('knob', 'knob', (-1, -2, -1), (2, 2, 2))
for n, s in SIDES:
    m.part(n + '_arm', 'torso', (6 * s, -12, 0))
    m.box(n + '_arm', 'arm' + Q(s), (-2, -1, -2), (4, 7, 4), **pair(s, 'arm'))
    m.box(n + '_arm', 'epaulette' + Q(s), (-2 if s > 0 else -3, -2, -3), (5, 2, 6), **pair(s, 'epaulette'))
    m.part(n + '_fore', n + '_arm', (0, 6, 0))
    m.box(n + '_fore', 'fore' + Q(s), (-2, 0, -2), (4, 6, 4), **pair(s, 'fore'))
    m.part(n + '_hand', n + '_fore', (0, 6, 0))
    m.box(n + '_hand', 'hand' + Q(s), (-2, 0, -2), (4, 3, 4), **pair(s, 'hand'))
m.part('finger', 'right_hand', (1, 3, 0))
m.box('finger', 'finger', (-1, 0, -1), (2, 3, 2))
m.part('watch', 'left_hand', (0, 2, -2))
m.box('watch', 'watch', (-2, -2, -1), (4, 4, 1))
m.part('watch_lid', 'watch', (0, -2, -1))
m.box('watch_lid', 'watch_lid', (-2, -4, 0), (4, 4, 0))


@m.body
def _(f, g, v):
    g.boxes = dict(f.boxes)
    f.over(folds('coat', LIVERY, 2, dark=0.16, pale=0.12, long=9), ['coat']); f.over(folds('arm', LIVERY, 2, dark=0.16, pale=0.12, long=6), ['arm', 'fore'])
    f.over(folds('leg', LIVERY, 1, dark=0.12, pale=0.14, long=7, foot=0), ['leg', 'shin'])
    # a white shirt between dark red lapels, two rows of buttons, a belt with a clasp
    f.over(card(('.rwwwwr.', '.rrwwrr.', '.rrwwrr.', '..rrrr..', '.GkGGkG.', '..k..k..', '.G.kk.G.', '...kk...', '.G.kk.G.', '...kk...', 'ddddddDd'.replace('D', 'd'), '........', '........'),
                {'r': CLARET[1], 'w': STARCH[3], 'k': LIVERY[0], 'G': GOLD[3], 'd': GOLD[1]}), ['coat'])
    f.over(lambda t: GOLD[1 if t.fy == 10 else 1] if side(t) and t.fy == 10 else None, ['coat']); f.over(lambda t: GOLD[4 if t.fx == 3 else 3] if t.face == 'front' and t.fx in (3, 4) and t.fy == 10 else None, ['coat'])
    f.over(card(('RyB',), {'R': RED[3], 'y': GOLD[3], 'B': rgb('6f8fd8')}, 'front', 5, 3), ['coat'])
    f.over(lambda t: LIVERY[1] if t.face == 'back' and t.fx in (3, 4) and t.fy > 1 else GOLD[3] if t.face == 'back' and t.fx in (2, 5) and t.fy == 9 else None, ['coat'])
    f.over(patches('collar', STARCH, 2, up=0.0, down=0.0, foot=-1), ['collar']); f.over(lambda t: BLACK[0] if t.face == 'top' and 0 < t.fx < 5 and 0 < t.fy < 5 else None, ['collar'])
    f.over(lambda t: RED[1 if t.fx in (1, 2) and t.face == 'front' else 3 if t.fy == 0 else 2], ['bow'])
    f.over(folds('tail', LIVERY, 2, dark=0.2, pale=0.1, long=8, foot=0, edge=0), ['tail']); f.over(lambda t: CLARET[1 if t.fx % 4 else 0] if t.face == 'front' else GOLD[2] if side(t) and t.fy == t.fh - 1 else None, ['tail'])
    f.over(lambda t: GOLD[2 if t.fy % 5 else 3] if t.face == 'left' and t.fx in (1,) else None, ['leg', 'shin'])
    f.over(lambda t: BLACK[3 if t.face == 'top' or t.fy == 0 and side(t) else 1], ['foot'])
    f.over(lambda t: STARCH[1 if t.fy == 1 else 2] if t.face == 'top' and t.fy < 2 else None, ['foot'])
    f.over(fringe, ['epaulette'])
    # the cuffs are turned back: braid, dark red, braid
    f.over(lambda t: GOLD[2 if t.fy == 3 else 1] if side(t) and t.fy in (3, 5) else CLARET[1] if side(t) and t.fy == 4 else None, ['fore'])
    f.over(patches('hand', GLOVE, 2, 2, 2, up=0.1, down=0.1), ['hand', 'finger'])
    # the bell: brass in a few flat tones, light on its shoulder, a dark lip; it is pitch dark under it, and something looks out
    f.over(lambda t: STEEL[2 if t.face == 'top' else 0 if t.face == 'bottom' else 1], ['plate'])
    f.over(lambda t: BLACK[0], ['gap'])

    def brass(t):
        if t.face == 'bottom':
            return BRASS[0]
        if t.face == 'top':
            return BRASS[3 if (t.fx + t.fy) < t.fw - 1 else 2]
        a = t.fx + (0 if t.face == 'front' else t.fw if t.face == 'left' else -t.fw if t.face == 'right' else 2 * t.fw)
        lit = 1 <= a <= 3 or a == 6 and t.part == 'bell'
        return BRASS[1 if t.fy == t.fh - 1 and t.part == 'bell' else 4 if 1 <= a <= 2 and t.fy == (0 if t.part == 'bell' else 1) else 3 if lit else 1 if t.face == 'back' or a > t.fw + 5 else 2]
    f.over(brass, ['bell', 'dome']); f.over(lambda t: BRASS[4 if t.face == 'top' and (t.fx, t.fy) == (0, 0) else 3 if t.face == 'top' or t.fx == 0 else 1], ['knob'])
    f.over(lambda t: EYES if t.face in ('front', 'back') and t.fx in (0, 1, 4, 5) else 'clear', ['eyes'])
    for x in (0, 1, 4, 5):
        for y in (0, 1):
            g.put('eyes', 'front', x, y, rgb('dca046'))
    keys = ('.gGg.', '.G.g.', '.gGg.', 'g.G.g', 'G.g.G', 'gg.G.', '...gG')
    f.over(lambda t: 'clear' if t.face != 'front' or keys[t.fy][t.fx] == '.' else GOLD[3 if keys[t.fy][t.fx] == 'G' else 1], ['keys'])
    f.over(lambda t: GOLD[1] if t.face != 'front' else GOLD[3 if t.fy == 0 or t.fx == 0 else 2] if min(t.fx, t.fy, 3 - t.fx, 3 - t.fy) == 0 else BLACK[2] if (t.fx, t.fy) == (2, 1) else FACE[3], ['watch'])
    f.over(lambda t: GOLD[3 if t.fy == 0 or t.fx == 0 else 2] if t.face == 'front' else 'clear', ['watch_lid'])
    thin(f, ['keys', 'watch_lid', 'eyes'])


POSES['porter'] = [{'left_arm': {'rot': (-24, 0, -3)}, 'left_fore': {'rot': (-70, 0, 28)}, 'right_arm': {'rot': (38, 0, 7)}, 'right_fore': {'rot': (-28, 0, -68)}, 'finger': H, 'watch_lid': {'rot': (-70, 0, 0)}},
                   {'left_arm': {'rot': (-24, 0, -3)}, 'left_fore': {'rot': (-70, 0, 28)}, 'right_arm': {'rot': (-60, 6, 3)}, 'right_fore': {'rot': (-110, 0, 0)}, 'watch_lid': {'rot': (-70, 0, 0)}}]


# ================================================================== the bellhop: three suitcases one on another, a cap, and under the lid of the uppermost a pair of eyes
m = Model('bellhop', 128, 64)
m.part('low', None, (0, 16, 0))
m.box('low', 'low', (-6, -7, -4), (12, 7, 8))
m.part('tag', 'low', (5, -5, -4), (0, 0, 6))
m.box('tag', 'tag', (-1, 0, -1), (2, 4, 1))
m.part('umbrella', 'low', (-4, -1, 5), (0, 0, 9))
m.box('umbrella', 'umbrella', (-1, -12, -1), (2, 12, 2))
m.box('umbrella', 'crook', (-1, -17, 0), (3, 5, 1))
m.part('mid', 'low', (0, -7, 0), (0, 6, 0))
m.box('mid', 'mid', (-5, -6, -3), (10, 6, 6))
m.part('sleeve', 'mid', (5, -5, 2), (0, 0, -20))
m.box('sleeve', 'sleeve', (-1, 0, -1), (2, 5, 2))
m.part('sleeve_b', 'sleeve', (0, 5, 0), (0, 0, 14))
m.box('sleeve_b', 'sleeve_b', (-1, 0, -1), (2, 2, 2))
m.part('top', 'mid', (0, -6, 0), (0, -5, 0))
m.box('top', 'top', (-5, -3, -3), (10, 3, 6))
m.part('eyes', 'top')
m.box('eyes', 'eyes', (-3, -5, -2), (6, 2, 0))
m.part('tie', 'top', (2, -3, -3), (-7, 0, 3))
m.box('tie', 'tie', (-1, 0, -1), (2, 4, 1))
m.part('tie_b', 'tie', (0, 4, 0), (6, 0, 0))
m.box('tie_b', 'tie_b', (-1, 0, -1), (2, 3, 1))
m.part('lid', 'top', (0, -3, 3))
m.box('lid', 'lid', (-5, -3, -6), (10, 3, 6))
m.box('lid', 'fangs', (-5, 0, -6), (10, 1, 0))
m.part('cap', 'lid', (1, -3, -3), (0, 11, 7))
m.box('cap', 'cap', (-3, -3, -3), (6, 3, 6))
for n, s in SIDES:
    m.part(n + '_arm', 'mid', (6 * s, -5, 0))
    m.box(n + '_arm', 'arm' + Q(s), (-1 if s > 0 else -2, -1, -2), (3, 6, 3), **pair(s, 'arm'))
    m.part(n + '_fore', n + '_arm', (0, 5, 0))
    m.box(n + '_fore', 'fore' + Q(s), (-1 if s > 0 else -2, 0, -2), (3, 5, 3), **pair(s, 'fore'))
    m.part(n + '_hand', n + '_fore', (0, 5, 0))
    m.box(n + '_hand', 'hand' + Q(s), (-1 if s > 0 else -2, 0, -2), (3, 3, 3), **pair(s, 'hand'))
    for i in range(3):
        m.part(f'{n}_finger{i}', n + '_hand', ((-0.5 + i) * s, 3, -0.5))
        m.box(f'{n}_finger{i}', f'finger{i}' + Q(s), (-0.5, 0, -0.5), (1, 2, 1), **({'like': 'finger0', 'mirror': s < 0} if i or s < 0 else {}))
    m.part(n + '_leg', None, (3 * s, 16, 0))
    m.box(n + '_leg', 'leg' + Q(s), (-2, 0, -2), (4, 3, 4), **pair(s, 'leg'))
    m.part(n + '_shin', n + '_leg', (0, 3, 0))
    m.box(n + '_shin', 'shin' + Q(s), (-2, 0, -2), (4, 3, 4), **pair(s, 'shin'))
    m.part(n + '_foot', n + '_shin', (0, 3, 0))
    m.box(n + '_foot', 'foot' + Q(s), (-2, 0, -4), (4, 2, 6), **pair(s, 'foot'))


@m.body
def _(f, g, v):
    g.boxes = dict(f.boxes)
    f.over(suitcase('low', HIDE, (2, 9), 3), ['low']); f.over(suitcase('mid', MOSS, (2, 7), 2), ['mid']); f.over(suitcase('top', CLARET, (), 9), ['top']); f.over(suitcase('lid', CLARET, (), 9), ['lid'])
    lock = lambda x, y: card(('GG', 'dd'), {'G': GOLD[3], 'd': GOLD[1]}, 'front', x, y)
    f.over(lock(5, 3), ['low']); f.over(lock(4, 2), ['mid'])
    # (it is dark under the lid)
    f.over(lambda t: BLACK[0] if t.face == ('top' if t.part == 'top' else 'bottom') and min(t.fx, t.fy, t.fw - 1 - t.fx, t.fh - 1 - t.fy) > 0 else CLARET[0] if t.face == ('top' if t.part == 'top' else 'bottom') else None, ['top', 'lid'])
    f.over(lambda t: GOLD[1 if t.fx % 4 else 2] if side(t) and t.fy == (0 if t.part == 'top' else 2) else None, ['top', 'lid'])
    f.over(lambda t: STARCH[3] if t.face in ('front', 'back') and t.fx in (1, 8) else 'clear', ['fangs'])
    # labels of other houses: a moon, a star, a door that stands open
    pale, ink, blue, red = FACE[3], rgb('3a2a30'), LIVERY[3], RED[2]
    f.over(card(('bbbb', 'bpbb', 'bppb', 'yyyy'), {'b': blue, 'p': pale, 'y': GOLD[2]}, 'right', 2, 2), ['low']); f.over(card(('ppp', 'prp', 'ppp'), {'p': pale, 'r': red}, 'back', 6, 3), ['low']); f.over(card(('yyy', 'yry', 'yyy'), {'y': GOLD[3], 'r': red}, 'left', 3, 3), ['low'])
    f.over(card(('bbb', 'bpb'), {'b': rgb('6f8fd8'), 'p': pale}, 'front', 6, 4), ['mid']); f.over(card(('ppp', 'pkp', 'pkp'), {'p': pale, 'k': ink}, 'right', 2, 2), ['mid'])

    def look(t):
        c = {0: 'y', 1: 'y', 4: 'y', 5: 'y'}.get(t.fx)
        if not c or t.face != 'front':
            return 'clear'
        c = rgb('1a0c08') if t.fx in (1, 4) and t.fy == 1 else rgb('ffe486')
        g.put('eyes', t.face, t.fx, t.fy, c)
        return c
    f.over(look, ['eyes']); thin(f, ['eyes', 'fangs'])
    f.over(lambda t: (GOLD[3] if (t.fx + t.fy + (4 if t.part == 'tie_b' else 0)) % 4 == 0 else LIVERY[2]) if side(t) else LIVERY[1], ['tie', 'tie_b'])
    f.over(lambda t: FACE[3 if t.fy else 1] if t.fy != 2 or t.face != 'front' else RED[1], ['tag'])
    f.over(patches('umbrella', TYRE, 1, 1, 5, up=0.25, down=0.0, edge=1), ['umbrella']); f.over(lambda t: GOLD[2] if side(t) and t.fy == t.fh - 1 else None, ['umbrella'])
    crook = ('hhH', 'h.h', 'h..', 'h..', 'h..')
    f.over(lambda t: 'clear' if t.face in ('front', 'back') and crook[t.fy][t.fx if t.face == 'front' else 2 - t.fx] == '.' or t.face in ('left', 'bottom') else HIDE[3 if t.fy == 0 else 2], ['crook'])
    f.over(folds('sleeve', STARCH, 2, dark=0.2, pale=0.1, long=4), ['sleeve']); f.over(lambda t: STARCH[1 if t.fy == 0 else 3] if side(t) else BLACK[0], ['sleeve_b'])
    # a red cap with a band of braid
    f.over(patches('cap', RED, 2, 2, 2, up=0.12, down=0.12), ['cap']); f.over(lambda t: GOLD[3 if t.fx % 3 else 2] if side(t) and t.fy == 2 else GOLD[3] if t.face == 'top' and t.fx in (2, 3) and t.fy in (2, 3) else None, ['cap'])
    f.over(patches('arm', RED, 1, 2, 3, up=0.15, down=0.12), ['arm', 'fore']); f.over(lambda t: GOLD[3 if t.fx else 2] if side(t) and t.fy == 3 else None, ['fore'])
    f.over(patches('hand', GLOVE, 2, 2, 2, up=0.1, down=0.12), ['hand', 'finger0'])
    f.over(folds('leg', LIVERY, 1, dark=0.12, pale=0.14, long=5, foot=0), ['leg', 'shin']); f.over(lambda t: GOLD[2] if t.face == 'left' and t.fx == 1 else None, ['leg', 'shin'])
    f.over(lambda t: BLACK[3 if t.face == 'top' or t.fy == 0 and side(t) else 1], ['foot'])


POSES['bellhop'] = [{'lid': {'rot': (-24, 0, 0)}, 'left_arm': {'rot': (-6, 0, -8)}, 'left_fore': {'rot': (-16, 0, 0)}, 'right_arm': {'rot': (-74, -7, 0)}, 'right_fore': {'rot': (-7, 0, 0)}, 'right_hand': {'rot': (-24, 0, 0)}}]


# ================================================================== the liftman: a cap with a peak, a jacket and two gloves, and nobody in them
m = Model('liftman', 128, 64)
m.part('cap', None, (0, -3.4, 0))
m.box('cap', 'band', (-4, -2, -4), (8, 3, 8))
m.box('cap', 'crown', (-5, -4, -5), (10, 2, 10))
m.part('peak', 'cap', (0, 1, -4), (20, 0, 0))
m.box('peak', 'peak', (-4, -1, -3), (8, 1, 3))
m.part('jacket', None, (0, 2.2, 0))
m.box('jacket', 'jacket', (-4, 0, -2), (8, 13, 4))
m.box('jacket', 'collar', (-3, -2, -3), (6, 2, 6))
for n, s in SIDES:
    m.part(n + '_epaulette', 'jacket')
    m.box(n + '_epaulette', 'epaulette' + Q(s), (3 if s > 0 else -8, -1, -3), (5, 2, 6), **pair(s, 'epaulette'))
m.part('whistle', 'jacket', (-2, 8, -2))
m.box('whistle', 'whistle', (-1, 0, -1), (2, 3, 1))
for n, s in SIDES:
    m.part(n + '_sleeve', None, (6 * s, 3.6, 0))
    m.box(n + '_sleeve', 'sleeve' + Q(s), (-2, -1, -2), (4, 7, 4), **pair(s, 'sleeve'))
    m.part(n + '_cuff', None, (6 * s, 9.4, 0))
    m.box(n + '_cuff', 'cuff' + Q(s), (-2, 0, -2), (4, 6, 4), **pair(s, 'cuff'))
    m.part(n + '_hand', None, (6.5 * s, 9, -2))
    m.box(n + '_hand', 'hand' + Q(s), (-2, -1, -1), (4, 4, 3), **pair(s, 'hand'))
    for i in range(3):
        m.part(f'{n}_finger{i}', n + '_hand', ((-1.5 + i * 1.5) * s, 3, 0.5))
        m.box(f'{n}_finger{i}', f'finger{i}' + Q(s), (-0.5, 0, -0.5), (1, 3, 1), **({'like': 'finger0', 'mirror': s < 0} if i or s < 0 else {}))
    m.part(n + '_thumb', n + '_hand', (-2 * s, 0, 0), (-11, 0, 32 * s))
    m.box(n + '_thumb', 'thumb' + Q(s), (-0.5, 0, -0.5), (1, 3, 1), **pair(s, 'thumb'))
    m.part(n + '_shoe', None, (3 * s, 22, 0))
    m.box(n + '_shoe', 'shoe' + Q(s), (-2, -1, -4), (4, 3, 7), **pair(s, 'shoe'))


@m.body
def _(f, g, v):
    # the cap: red, a dark band, braid under and over it; nothing under it
    f.over(patches('crown', RED, 2, 2, 2, up=0.12, down=0.14), ['crown']); f.over(lambda t: GOLD[3 if t.fx % 5 else 2] if side(t) and t.fy == 1 else BLACK[0] if t.face == 'bottom' else None, ['crown'])
    f.over(lambda t: (GOLD[2 if t.fx % 4 else 3] if t.fy == 2 else BLACK[2 if t.fy == 0 else 1]) if side(t) else BLACK[0], ['band'])
    f.over(card(('GY', 'gG'), {'G': GOLD[3], 'Y': GOLD[4], 'g': GOLD[1]}, 'front', 4, 0), ['crown'])
    f.over(lambda t: BLACK[3 if t.face == 'top' and t.fy == 0 else 2 if t.face == 'top' else 1], ['peak'])
    # the jacket: two rows of buttons that come together; one looks down its collar, and it is dark there
    f.over(folds('jacket', RED, 1, dark=0.16, pale=0.14, long=8), ['jacket']); f.over(folds('sleeve', RED, 1, dark=0.14, pale=0.14, long=5), ['sleeve', 'cuff'])
    f.over(card(('...kk...', '...kk...', '.G.rr.G.', '...rr...', '...rr...', '.G.rr.G.', '...rr...', '...rr...', '..Grr...', '...rr...', '...rr...', '........', '........'), {'k': BLACK[2], 'G': GOLD[3], 'r': RED[0]}), ['jacket'])
    f.over(lambda t: GOLD[2 if t.fx % 4 else 3] if side(t) and t.fy == 12 else BLACK[0] if not side(t) else None, ['jacket'])
    f.over(lambda t: BLACK[0] if t.face == 'top' and 0 < t.fx < 5 and 0 < t.fy < 5 else GOLD[3 if t.face == 'top' else 2] if t.fy == 0 or t.face == 'top' else RED[1] if side(t) else BLACK[0], ['collar'])
    f.over(card(('kk..kk',), {'k': BLACK[2]}, 'front', 0, 1), ['collar'])
    f.over(fringe, ['epaulette'])
    f.over(lambda t: STEEL[4 if t.fy == 0 or t.fx == 0 and side(t) else 3] if (t.fx, t.fy) != (1, 1) or t.face != 'front' else BLACK[1], ['whistle'])
    f.over(lambda t: GOLD[3 if t.fx % 3 else 2] if side(t) and t.fy == 5 else BLACK[0] if t.face == 'bottom' else None, ['cuff'])
    f.over(patches('hand', GLOVE, 2, 2, 2, up=0.1, down=0.12), ['hand', 'finger0', 'thumb'])
    f.over(lambda t: GLOVE[1] if t.face == 'front' and t.fx in (1, 2) and t.fy in (1, 2) and t.fx == 1 else GLOVE[3] if side(t) and t.fy == 0 else BLACK[0] if t.face == 'top' else None, ['hand'])
    f.over(lambda t: BLACK[3 if t.face == 'top' or side(t) and t.fy == 0 else 1], ['shoe']); f.over(lambda t: BLACK[0] if t.face == 'top' and t.fy > 3 and 0 < t.fx < 3 and t.fy < 6 else None, ['shoe'])


POSES['liftman'] = [{'left_hand': {'move': (0, 7, 0)}, 'right_hand': {'move': (0, 7, 0)}}]


# ================================================================== the cat without a number, and the one that has it. Five tones, as the cats of the game have; an eye on each side
COAT = T('0c0a12', '17141f', '221e2c', '302b3b', '3f394b')
m = Model('cat', 64, 64)
m.part('chest', None, (0, 16.6, -0.5))
m.box('chest', 'chest', (-2, -2, -5), (4, 5, 6), grow=0.1)
m.part('collar', 'chest')
m.box('collar', 'collar', (-2, -3, -5), (4, 4, 1), grow=0.3)
m.box('collar', 'tag', (-1, 1, -6), (2, 2, 1))
m.part('hips', 'chest', (0, 0, 1))
m.box('hips', 'hips', (-2, -2, -1), (4, 5, 7))
m.part('head', 'chest', (0, -2.2, -5))
m.box('head', 'head', (-2.5, -3, -3.5), (5, 4, 5))
m.box('head', 'snout', (-1.5, -1, -4.5), (3, 1, 1))
m.part('jaw', 'head', (0, 0, -2.4))
m.box('jaw', 'jaw', (-1, 0, -2), (2, 1, 2))
for n, s in (('right', -1), ('left', 1)):
    m.part(n + '_ear', 'head', (1.5 * s, -2.8, -0.4))
    m.box(n + '_ear', 'ear' + ('' if s < 0 else '_'), (-1, -2, -0.5), (2, 2, 1), **({} if s < 0 else {'like': 'ear', 'mirror': True}))
    m.part(n + '_fore', 'chest', (1.1 * s, 2, -3.4))
    m.box(n + '_fore', 'fore' + ('' if s < 0 else '_'), (-1, -0.6, -1), (2, 6, 2), **({} if s < 0 else {'like': 'fore', 'mirror': True}))
    m.part(n + '_hind', 'hips', (1.1 * s, 1.2, 3.6))
    m.box(n + '_hind', 'hind' + ('' if s < 0 else '_'), (-1, -1.4, -2), (2, 5, 4), **({} if s < 0 else {'like': 'hind', 'mirror': True}))
    m.part(n + '_paw', n + '_hind', (0, 3, 0.8))
    m.box(n + '_paw', 'paw' + ('' if s < 0 else '_'), (-1, -0.7, -1), (2, 4, 2), **({} if s < 0 else {'like': 'paw', 'mirror': True}))
m.part('tail', 'hips', (0, -1.2, 5.6))
m.box('tail', 'tail', (-0.5, -0.5, 0), (1, 1, 5))
m.part('tail_mid', 'tail', (0, 0, 4))
m.box('tail_mid', 'tail_mid', (-0.5, -0.5, 0), (1, 1, 5))
m.part('tail_tip', 'tail_mid', (0, 0, 4))
m.box('tail_tip', 'tail_tip', (-0.5, -0.5, 0), (1, 1, 4))


@m.body
def _(f, g, v):
    g.boxes = dict(f.boxes)
    for n in ('chest', 'hips', 'head', 'snout', 'jaw', 'ear', 'fore', 'hind', 'paw', 'tail', 'tail_mid', 'tail_tip'):
        f.over(patches(n, COAT, 2, 2, 1, up=0.12, down=0.16, foot=-1 if n in ('chest', 'hips', 'head') else 0), [n])
    f.over(lambda t: COAT[3] if side(t) and t.fy == t.fh - 1 else None, ['fore', 'paw']); f.over(lambda t: COAT[4] if t.lz > 2 else None, ['tail_tip'])
    f.over(lambda t: rgb('5c3e52') if t.face == 'front' and t.fy == 1 else None, ['ear']); f.over(lambda t: rgb('96606a') if t.face == 'front' and t.fx == 1 else None, ['snout'])
    f.over(lambda t: rgb('8c323e') if t.face == 'top' else None, ['jaw'])
    f.over(lambda t: RED[2 if t.fy or not side(t) else 3], ['collar']); f.over(lambda t: GOLD[4 if (t.fx, t.fy) == (0, 0) and t.face == 'front' else 3 if t.fy == 0 else 1], ['tag'])
    import copy
    pale, dark = rgb('e8bd4a'), rgb('0c0a12')
    x0, y0, _w, _h = f.faces('head')['front']

    def eyes(img, shut):
        for x, y, c in ((0, 1, pale), (1, 1, dark), (3, 1, dark), (4, 1, pale), (0, 2, pale), (1, 2, pale), (3, 2, pale), (4, 2, pale)):
            img.putpixel((x0 + x, y0 + y), (COAT[2] if y == 1 else COAT[0]) if shut else c)

    def numbered(img):
        """The tag of the other one shines, and something stands on it."""
        a, b, _q, _r = f.faces('tag')['front']
        for x, y, c in ((0, 0, 'fff3a8'), (1, 0, 'f2c84a'), (0, 1, '7a3a14'), (1, 1, 'f2c84a')):
            img.putpixel((a + x, b + y), rgb(c))
        return img
    eyes(f.img, False)
    asleep = f.img.copy(); eyes(asleep, True)
    f.beside = {'asleep': asleep, '/wing_cat': numbered(f.img.copy()), '/wing_cat_asleep': numbered(asleep.copy())}
    for x, y in ((0, 1), (4, 1), (0, 2), (1, 2), (3, 2), (4, 2)):
        g.img.putpixel((x0 + x, y0 + y), rgb('ba973b'))


POSES['cat'] = [{'tail': {'rot': (54, 6, 0)}, 'tail_mid': {'rot': (14, 6, 0)}, 'tail_tip': {'rot': (-40, 6, 0)}, 'left_hind': {'rot': (-11, 0, 0)}, 'right_hind': {'rot': (-11, 0, 0)}, 'left_paw': {'rot': (18, 0, 0)}, 'right_paw': {'rot': (18, 0, 0)}},
                {'chest': {'move': (0, -0.4, 0.9), 'rot': (-45, 0, 0)}, 'hips': {'rot': (-19, 0, 0), 'move': (0, 0.5, 0)}, 'head': {'rot': (45, 0, 0), 'move': (0, -0.6, 0)}, 'left_fore': {'rot': (45, 0, 0), 'move': (0, 0.6, 0.4)}, 'right_fore': {'rot': (45, 0, 0), 'move': (0, 0.6, 0.4)},
                 'left_hind': {'rot': (17, 0, -6)}, 'right_hind': {'rot': (17, 0, 6)}, 'left_paw': {'rot': (46, 0, 0), 'move': (0, -1, -1.2)}, 'right_paw': {'rot': (46, 0, 0), 'move': (0, -1, -1.2)}, 'tail': {'rot': (58, 49, 0)}, 'tail_mid': {'rot': (3, 60, 0)}, 'tail_tip': {'rot': (0, 49, 0)}}]
SCALE['cat'] = 12


# ================================================================== two shadows waltzing as one: he in a tailcoat, she in a skirt as wide as she is tall. Below they run out into nothing
SHADE = T('0e0a17', '1a1528', '28203a', '392f54', '4f436f')
GOWNS = (T('240a16', '3e1424', '5e2238', '823a52'), T('0c1630', '172648', '263a68', '3c568e'), T('241e0e', '3c3218', '5a4c26', '7c6a3a'), T('1c1430', '2e224a', '463668', '62508a'))
m = Model('dancer', 128, 64)
m.variants = 4
m.part('he', None, (0, 12, 6))
m.box('he', 'he', (-4, -12, -2), (8, 12, 4))
m.part('his_head', 'he', (0, -12, 0))
m.box('his_head', 'his_head', (-4, -8, -4), (8, 8, 8))
m.part('his_right', 'he', (-4, -10, 0))
m.box('his_right', 'his_arm', (-3, -2, -2), (3, 12, 4))
m.part('his_left', 'he', (4, -10, 0))
m.box('his_left', 'his_arm_', (0, -2, -2), (3, 12, 4), like='his_arm', mirror=True)
m.part('his_tails', 'he', (0, -1, 2))
m.box('his_tails', 'his_tails', (-4, 0, 0), (8, 9, 1))
m.part('his_leg_right', 'he', (-2, 0, 0))
m.box('his_leg_right', 'his_leg', (-2, 0, -2), (4, 11, 4))
m.part('his_leg_left', 'he', (2, 0, 0))
m.box('his_leg_left', 'his_leg_', (-2, 0, -2), (4, 11, 4), like='his_leg', mirror=True)
m.part('she', None, (0, 12, -5))
m.box('she', 'she', (-3, -10, -2), (6, 10, 4))
m.part('her_head', 'she', (0, -10, 0))
m.box('her_head', 'her_head', (-4, -8, -4), (8, 8, 8))
m.box('her_head', 'bun', (-2, -10, 1), (4, 3, 4))
m.part('her_right', 'she', (-3, -9, 0))
m.box('her_right', 'her_arm', (-3, -1, -1), (3, 10, 3))
m.part('her_left', 'she', (3, -9, 0))
m.box('her_left', 'her_arm_', (0, -1, -1), (3, 10, 3), like='her_arm', mirror=True)
m.part('skirt', 'she')
m.box('skirt', 'skirt', (-5, 0, -4), (10, 4, 8))
m.part('hem', 'skirt', (0, 4, 0))
m.box('hem', 'hem', (-7, 0, -6), (14, 8, 12))


@m.body
def _(f, g, v):
    gown = GOWNS[v]
    g.boxes = dict(f.boxes)
    f.over(folds('he', SHADE, 2, dark=0.2, pale=0.12, long=9), ['he', 'his_arm', 'his_tails'])
    f.over(folds('his_leg', SHADE, 1, dark=0.2, pale=0.2, long=7, hem=5, edge=0), ['his_leg'])
    f.over(card(('..www...'[:8], '...ww...', '...ww...'), {'w': rgb('767092')}), ['he'])
    f.over(lambda t: rgb('8c86a4') if side(t) and t.fy >= t.fh - 2 or t.face == 'bottom' else None, ['his_arm', 'her_arm'])
    f.over(lambda t: 'clear' if side(t) and (t.fy >= 6 and t.fx in (3, 4) and t.face in ('front', 'back') or t.fy >= t.fh - 1 and _hash(t.fx, 3, 8) > 0.5) else None, ['his_tails'])
    f.over(patches('his_head', SHADE, 2, 2, 2, up=0.1, down=0.12), ['his_head']); f.over(patches('her_head', SHADE, 2, 2, 2, up=0.1, down=0.12), ['her_head', 'bun'])
    # their hair, and no face
    f.over(lambda t: SHADE[1] if t.face == 'top' or t.face == 'back' and t.fy < 6 or side(t) and t.fy < 2 or t.face in ('left', 'right') and t.fy < 5 and (t.fx < 3 if t.face == 'right' else t.fx > 4) else None, ['his_head'])
    f.over(lambda t: SHADE[1 if t.face == 'top' or _hash(t.fx // 2, t.fy // 3, 61) > 0.72 else 0] if t.face == 'top' or t.face == 'back' or side(t) and t.fy < 2 or t.face in ('left', 'right') and (t.fx < 4 if t.face == 'right' else t.fx > 3) else None, ['her_head']); f.over(lambda t: SHADE[2 if t.face == 'top' else 1], ['bun'])
    f.over(folds('she', gown, 2, dark=0.2, pale=0.14, long=6), ['she']); f.over(lambda t: SHADE[2] if side(t) and t.fy < 2 or t.face == 'top' else None, ['she'])
    f.over(patches('her_arm', SHADE, 2, 1, 3, up=0.1, down=0.1), ['her_arm']); f.over(lambda t: rgb('767092') if side(t) and t.fy >= 7 or t.face == 'bottom' else None, ['her_arm'])
    f.over(folds('skirt', gown, 2, dark=0.26, pale=0.2, long=9, foot=0), ['skirt']); f.over(folds('hem', gown, 1, dark=0.26, pale=0.26, long=9, hem=5, edge=1), ['hem'])
    f.over(lambda t: gown[0] if t.face == 'bottom' and t.part == 'skirt' else None, ['skirt'])
    for n in ('his_head', 'her_head'):
        for x in (1, 2, 5, 6):
            g.put(n, 'front', x, 4, rgb('ecf0ff' if x in (1, 6) else 'c4ccf0'))


POSES['dancer'] = [{'his_right': {'rot': (-58, -31, 0)}, 'his_left': {'rot': (-79, 54, 0)}, 'she': {'rot': (0, 180, 0)}, 'her_left': {'rot': (-74, 20, 0)}, 'her_right': {'rot': (-83, -54, 0)}, 'his_head': {'rot': (0, 10, 0)}, 'her_head': {'rot': (-9, 24, 6)}}]
