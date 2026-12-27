"""The hotel, told as in hotel_forms.py, which runs this file: Mr Thirteen, the long hand of his great clock, and what goes on wheels."""
from hotel_form import *
from skin import _hash

MAHOGANY = T('2a0c0d', '45161a', '64231f', '84372a', 'a65440')
NAVY = T('0f0f1e', '191932', '252547', '33335e', '47477a')
SATIN = T('2b1a4e', '43296f', '5e3e90', '7b5bae')
STARCH = T('8c8a98', 'b6b4be', 'd9d8dc', 'f2f1ef')
FACE = T('a88e62', 'cbb286', 'e4d3aa', 'f5ebcf')
BLUED = T('1a2338', '2c3c5c', '445c86', '6684b0', 'a3bcd8')
LINED = T('0f0819', '1d1030', '2e1a49', '42276a')


def grained(name, tones, base=2, long=9, dark=0.22, pale=0.12):
    """Polished wood: upright strokes, long ones, one tone darker or lighter; a light upper edge and a dark lower one."""
    n = own(name)

    def f(t):
        if t.face == 'bottom':
            return tones[max(0, base - 2)]
        if t.face == 'top':
            return pick(tones, base + 1 - (1 if _hash(t.fx // 6, t.fy // 2, n) < 0.25 else 0))
        a = t.fx + AROUND.get(t.face, 400)
        h = _hash(a // 2, (t.fy + int(long * _hash(a // 2, 7, n))) // long, n)
        return pick(tones, base + (1 if h > 1 - pale else -1 if h < dark else 0) + (1 if t.fy == 0 else -1 if t.fy == t.fh - 1 else 0))
    return f


def panel(tones, x0, y0, x1, y1, face=('left', 'right'), base=2):
    """A field let into wood: its upper and its near edge lie in shadow, the lower one takes the light."""
    def f(t):
        if t.face not in face or not (x0 <= t.fx <= x1 and y0 <= t.fy <= y1):
            return None
        if t.fy == y0 or t.fx == x0:
            return tones[base - 2]
        if t.fy == y1 or t.fx == x1:
            return tones[base + 1]
        return None
    return f


# ================================================================== Mr Thirteen: a grandfather clock of nearly six blocks in a tailcoat
m = Model('manager', 256, 128)
SCALE['manager'] = 6
m.part('root', None, (0, 24, 0))
for n, s in SIDES:
    m.part(n + '_leg', 'root', (5 * s, -24, 0))
    m.box(n + '_leg', 'leg' + Q(s), (-3, 0, -3), (6, 12, 6), **pair(s, 'leg'))
    m.part(n + '_shin', n + '_leg', (0, 12, 0))
    m.box(n + '_shin', 'shin' + Q(s), (-3, 0, -3), (6, 9, 6), **pair(s, 'shin'))
    m.part(n + '_foot', n + '_shin', (0, 9, 0))
    m.box(n + '_foot', 'foot' + Q(s), (-3, 0, -7), (6, 3, 10), **pair(s, 'foot'))
# the case: a plinth, two sides and a back in a coat; between them there is nothing, and in it hangs the pendulum
m.part('body', 'root', (0, -24, 0))
m.box('body', 'plinth', (-14, -4, -9), (28, 4, 18))
m.box('body', 'back', (-6, -31, 4), (12, 27, 4))
m.box('body', 'collar', (-7, -34, -7), (14, 4, 13))
for n, s in SIDES:
    m.part(n + '_side', 'body')
    m.box(n + '_side', 'side' + Q(s), (6 if s > 0 else -12, -31, -7), (6, 27, 15), **pair(s, 'side'))
    m.box(n + '_side', 'lapel' + Q(s), (6 if s > 0 else -11, -31, -8), (5, 14, 1), **pair(s, 'lapel'))
m.part('door', 'body', (6, -30, -7))
m.box('door', 'door', (-12, 0, -1), (12, 26, 1))
m.part('pendulum', 'body', (0, -29, -2))
m.box('pendulum', 'rod', (-1, 0, 0), (2, 13, 1))
m.box('pendulum', 'bob', (-4, 13, -1), (8, 8, 3))
m.part('tie', 'body', (0, -32, -8))
m.box('tie', 'bow', (-5, -2, 0), (10, 4, 1))
m.box('tie', 'knot', (-1, -1, -1), (2, 2, 1))
for n, s in SIDES:
    m.part(n + '_tail', 'body', (6 * s, -5, 7), (6, 0, -2 * s))
    m.box(n + '_tail', 'tail' + Q(s), (-6 if s > 0 else -5, 0, 0), (11, 12, 1), **pair(s, 'tail'))
    m.part(n + '_tip', n + '_tail', (0, 12, 0))
    m.box(n + '_tip', 'tip' + Q(s), (-6 if s > 0 else -2, 0, 0), (8, 9, 1), **pair(s, 'tip'))
# what he is wound up by sticks out of his back, and goes round
m.part('key', 'body', (0, -20, 8))
m.box('key', 'stem', (-1, -1, 0), (2, 2, 4))
m.box('key', 'wings', (-6, -3, 4), (12, 6, 1))
for n, s in SIDES:
    m.part(n + '_arm', 'body', (15 * s, -29, 0))
    m.box(n + '_arm', 'arm' + Q(s), (-3, -2, -3), (6, 16, 6), **pair(s, 'arm'))
    m.part(n + '_fore', n + '_arm', (0, 14, 0))
    m.box(n + '_fore', 'fore' + Q(s), (-2, 0, -2), (4, 11, 4), **pair(s, 'fore'))
    m.box(n + '_fore', 'cuff' + Q(s), (-3, 11, -3), (6, 3, 6), **pair(s, 'cuff'))
    m.part(n + '_hand', n + '_fore', (0, 14, 0))
    m.box(n + '_hand', 'hand' + Q(s), (-2, 0, -3), (4, 5, 6), **pair(s, 'hand'))
    m.part(n + '_thumb', n + '_hand', (0, 1, -3), (-28, 0, 0))
    m.box(n + '_thumb', 'thumb' + Q(s), (-1, 0, -2), (2, 4, 2), **pair(s, 'thumb'))
    for i in range(3):
        m.part(f'{n}_finger{i}', n + '_hand', (0, 5, -2 + i * 2), (0, 0, 6 * s))
        m.box(f'{n}_finger{i}', f'finger{i}' + Q(s), (-1, 0, -1), (2, 5, 2), **({'like': 'finger0', 'mirror': s < 0} if i or s < 0 else {}))
m.part('watch', 'left_hand', (-3, 4, 0))
m.box('watch', 'watch', (-3, 1, -1), (6, 6, 2))
m.box('watch', 'crown', (-1, 0, 0), (2, 1, 1))
m.part('bell', 'left_hand', (-2, 4, 0))
m.box('bell', 'grip', (-1, 0, -1), (2, 4, 2))
m.box('bell', 'bell', (-3, 4, -3), (6, 5, 6))
m.part('sheaf', 'left_hand', (-2, 3, 0))
m.box('sheaf', 'sheaf', (-1, 0, -3), (1, 9, 6))
# his cane is the longest hand of a very large clock
m.part('cane', 'right_hand', (2, 4, 0))
m.box('cane', 'pommel', (-2, -5, -2), (4, 4, 4))
m.box('cane', 'shaft', (-1, -1, -1), (2, 40, 2))
m.part('blade', 'cane', (0, 26, 0), (45, 0, 0))
m.box('blade', 'blade', (-2, -4, -4), (4, 8, 8))
# the hood is his head: a dial in a case, over it a broken gable like a pair of horns
m.part('hood', 'body', (0, -33, 0))
m.box('hood', 'case', (-12, -22, -8), (24, 22, 15))
m.box('hood', 'cornice', (-14, -25, -10), (28, 3, 18))
m.box('hood', 'dial', (-10, -22, -9), (20, 20, 1))
m.box('hood', 'finial', (-2, -32, -8), (4, 7, 4))
m.box('hood', 'spike', (-1, -35, -7), (2, 3, 2))
for n, s in SIDES:
    m.part(n + '_horn', 'hood')
    m.box(n + '_horn', 'step' + Q(s), (8 if s > 0 else -13, -28, -9), (5, 3, 6), **pair(s, 'step'))
    m.box(n + '_horn', 'scroll' + Q(s), (3 if s > 0 else -9, -31, -9), (6, 6, 6), **pair(s, 'scroll'))
    m.part(n + '_lid', 'hood', (4 * s, -18, -9))
    m.box(n + '_lid', 'lid' + Q(s), (-2, 0, -1), (4, 4, 1), **pair(s, 'lid'))
# the hands of the dial are his moustache
for i, (n, long) in enumerate((('hour', 3), ('minute', 4))):
    m.part(n, 'hood', (0, -12, -10 - i))
    m.box(n, n, (-2, -6, -1), (4, 7, 1))
    m.box(n, n + '_tip', (-1, -6 - long, -1), (2, long, 1))

# the dial: a frame of brass; thirteen strokes, of which the one at the top is red; where the eyes would be, the holes he is wound by; and below, where a mouth would be, a little window for the date
DIAL = ('GGGGGGGGGGGGGGGGGGGg',
        'GgggddddddddddddgggG',
        'Ggggwwwwwrrwwwwwgggd',
        'Gggwwwkwwrrwwkwwwggd',
        'Gdwwggggwwwwggggwwdd',
        'GdwkgdddwwwwgdddkwGd',
        'GdwwgddGwwwwgddGwwGd',
        'GdwwgdGGwwwwgdGGwwGd',
        'GdwwwwwwwwwwwwwwwwGd',
        'GdkkwwwwwwwwwwwwkkGd',
        'GdwwwwwwwwwwwwwwwwGd',
        'GdwwwwwwwwwwwwwwwwGd',
        'GdwkwwwwwwwwwwwwkwGd',
        'GdwwwwgggggggdwwwwGd',
        'GdwwwwgbbbbbbGwwwwGd',
        'GdwwkwgbbbbbbGwkwwGd',
        'GgwwwwgbbbbbbGwwwwgd',
        'GggwwwdGGGGGGGwwwggd',
        'GgggGGGGGGGGGGGGgggd',
        'gddddddddddddddddddd')


@m.body
def _(f, g, v):
    # ---- the case
    for n, long in (('plinth', 6), ('case', 10), ('cornice', 6)):
        f.over(grained(n, MAHOGANY, 2, long), [n])
    f.over(grained('step', MAHOGANY, 3, 9, 0.1, 0.0), ['step']); f.over(grained('scroll', MAHOGANY, 3, 9, 0.1, 0.0), ['scroll'])
    # a line of brass round the plinth and round the cornice
    f.over(lambda t: GOLD[3 if t.fx % 9 < 6 else 2] if side(t) and t.fy == 1 else GOLD[1] if side(t) and t.fy == 2 and t.part == 'plinth' else None, ['plinth', 'cornice'])
    f.over(panel(MAHOGANY, 3, 3, 11, 18), ['case']); f.over(panel(MAHOGANY, 3, 3, 20, 18, 'back'), ['case'])
    f.over(lambda t: GOLD[3 if t.fx in (0, 23) else 1] if t.face == 'front' and t.fx in (0, 1, 22, 23) and t.fy not in (0, 21) else None, ['case'])
    # the gable: each scroll ends in a rose of brass
    f.over(card(('......', '.GGg..', '.GYgd.', '.ggdd.', '..dd..', '......'), {'G': GOLD[3], 'Y': GOLD[4], 'g': GOLD[2], 'd': GOLD[1]}), ['scroll'])
    f.over(patches('finial', GOLD, 2, 2, 3, up=0.2, down=0.2, edge=1, foot=-1), ['finial', 'spike'])
    # ---- the dial
    ink = {'G': GOLD[3], 'g': GOLD[2], 'd': GOLD[1], 'w': FACE[3], 'k': rgb('4a3440'), 'r': rgb('a8222e'), 'b': BLACK[1]}
    f.over(card(DIAL, ink), ['dial'])
    f.over(lambda t: FACE[2] if t.face == 'front' and DIAL[t.fy][t.fx] == 'w' and (t.fy == 2 or t.fx == 2 or t.fy > 15 or t.fx > 16) else None, ['dial'])
    f.over(lambda t: BLACK[0] if t.face == 'front' and t.fx in (5, 6, 13, 14) and t.fy in (5, 6) else GOLD[2] if t.face != 'front' else None, ['dial'])
    f.over(lambda t: GOLD[1 if t.fy == 3 else 3 if t.fy == 0 else 2] if t.face == 'front' else GOLD[1], ['lid'])
    f.over(lambda t: BLUED[4 if t.fx == 0 and t.fy < t.fh - 1 else 1 if t.fx == t.fw - 1 or t.fy == t.fh - 1 else 3] if t.face == 'front' else BLUED[2], ['hour', 'hour_tip', 'minute', 'minute_tip'])
    f.over(lambda t: GOLD[3 if t.fy == 5 else 1] if t.face == 'front' and t.fx in (1, 2) and t.fy >= 5 else None, ['minute'])
    # ---- the glass before his heart, and what goes behind it
    def door(t):
        if t.face not in ('front', 'back'):
            return MAHOGANY[3 if t.face == 'top' else 1]
        e = min(t.fx, t.fy, 11 - t.fx, 25 - t.fy)
        if e == 0:
            return MAHOGANY[3 if t.fy == 0 or t.fx == 0 and t.face == 'front' else 1]
        if e == 1:
            return GOLD[3 if t.fy == 1 or t.fx == (1 if t.face == 'front' else 10) else 1]
        return T('d8e2f4')[0] if t.face == 'front' and (t.fx + t.fy in (9, 10) and 3 < t.fy < 8 or t.fx + t.fy == 25 and 15 < t.fy < 20) else 'clear'
    f.over(door, ['door'])
    f.over(lambda t: GOLD[1 if t.fx else 3], ['rod'])
    f.over(card(('.gGGGg..', 'gGYYGGg.', 'GYYGGGg.', 'GYGGGGgd', 'GGGGGggd', 'gGGGgggd', '.gggggdd', '..dddd..'), {'G': GOLD[3], 'Y': GOLD[4], 'g': GOLD[2], 'd': GOLD[1], '.': GOLD[1]}, ('front', 'back')), ['bob'])
    f.over(lambda t: GOLD[1] if t.face in ('front', 'back') and (t.fx in (0, 7) and t.fy in (0, 7)) else GOLD[2] if t.face not in ('front', 'back') else None, ['bob'])
    f.over(lambda t: GOLD[0] if t.face in ('front', 'back') and (t.fx, t.fy) in ((0, 0), (7, 0), (0, 6), (0, 7), (1, 7), (6, 7), (7, 7), (6, 0), (7, 1)) else None, ['bob'])
    # the lining of his case; two weights on their chains hang before it
    f.over(patches('lining', LINED, 2, 2, 4, up=0.15, down=0.25), ['back'])
    f.over(lambda t: LINED[1] if t.face == 'front' and t.fy < 5 else None, ['back'])
    f.over(lambda t: GOLD[2 if t.fy < 11 else 3 if t.fx in (1, 9) else 1] if t.face == 'front' and (t.fx in (1, 10) and 0 <= t.fy < 11 and t.fy % 2 == 0 or t.fx in (1, 2, 9, 10) and 11 <= t.fy < 19) else None, ['back'])
    # ---- the coat
    f.over(folds('coat', NAVY, 2, dark=0.18, pale=0.10, long=11), ['side'])
    f.over(lambda t: folds('coat_', NAVY, 2, dark=0.18, pale=0.10, long=11)(t) if t.face == 'back' else None, ['back'])
    f.over(lambda t: NAVY[0] if t.face == 'back' and t.fx in (5, 6) and t.fy > 2 else None, ['back'])
    f.over(lambda t: GOLD[3 if t.fx == 2 else 1] if t.face == 'back' and t.fx in (2, 3) and t.fy in (20, 21) else GOLD[3 if t.fx == 8 else 1] if t.face == 'back' and t.fx in (8, 9) and t.fy in (20, 21) else None, ['back'])
    f.over(lambda t: LINED[2 if t.fy % 9 else 1] if t.face == 'right' else None, ['side'])                              # (the inner side, seen past the pendulum)
    f.over(lambda t: SATIN[2] if t.face == 'front' and t.fx == 0 else (GOLD[3] if t.fy % 5 == 2 else GOLD[1]) if t.face == 'front' and t.fx in (2, 3) and t.fy >= 15 and t.fy % 5 in (2, 3) else None, ['side'])
    f.over(lambda t: SATIN[3 if t.fy == 0 or t.face == 'top' else 1 if t.fx == 0 or t.fy == 13 else 2] if t.face != 'bottom' else SATIN[0], ['lapel'])
    # (each lapel narrows downward; a notch in its outer edge, a flower in the left one)
    f.over(lambda t: NAVY[2] if t.face == 'front' and t.fx > 4 - (t.fy - 7) * 0.5 and t.fy > 7 else SATIN[0] if t.face == 'front' and (t.fx, t.fy) in ((4, 5), (3, 5)) else None, ['lapel'])
    f.over(folds('collar', STARCH, 2, dark=0.12, pale=0.0, foot=-1), ['collar'])
    f.over(lambda t: STARCH[1] if t.face == 'front' and abs(t.fx - 6.5) > 3 and abs(abs(t.fx - 6.5) - (3.5 + t.fy)) < 0.6 else None, ['collar'])
    f.over(card(('R....r...R', 'RRr..r.rRR', 'RRr..r.rRr', 'r........r'), {'R': RED[3], 'r': RED[1]}), ['bow'])
    f.over(lambda t: None if t.face in ('front', 'back') else RED[1], ['bow'])
    f.over(lambda t: RED[2] if t.fx < 3 or t.fx > 6 else STARCH[1], ['bow'])
    f.over(lambda t: (RED[3] if t.fy == 0 or t.fx in (0, 9) else RED[1] if t.fy == 3 or t.fx in (2, 7) else None) if (t.fx < 3 or t.fx > 6) and t.face in ('front', 'back') else None, ['bow'])
    f.over(lambda t: RED[2] if t.face in ('front', 'back') and t.fx in (3, 6) and t.fy in (1, 2) else RED[1] if t.face in ('front', 'back') and t.fx in (4, 5) and t.fy in (1, 2) else None, ['bow'])
    f.over(lambda t: RED[3 if t.fy == 0 or t.face == 'top' else 2], ['knot'])
    f.over(folds('tail', NAVY, 2, dark=0.2, pale=0.1, long=9, foot=0), ['tail']); f.over(folds('tip', NAVY, 2, dark=0.2, pale=0.1, long=9, foot=-1, edge=0), ['tip'])
    f.over(lambda t: SATIN[1 if t.fx % 4 == 1 else 2] if t.face == 'front' else None, ['tail', 'tip'])
    f.over(patches('stem', GOLD, 2, up=0.0, down=0.0), ['stem'])
    wings = ('.gGg....gGg.', 'gG.Gg..gG.Gg', 'G...GggG...G', 'G...GggG...G', 'gG.Gg..gG.Gg', '.gdg....gdg.')
    f.over(lambda t: 'clear' if t.face not in ('front', 'back') or wings[t.fy][t.fx] == '.' else GOLD[{'G': 3, 'g': 2, 'd': 1}[wings[t.fy][t.fx]]], ['wings'])
    # ---- arms and legs
    f.over(folds('arm', NAVY, 2, dark=0.16, pale=0.12, long=7), ['arm']); f.over(folds('fore', NAVY, 2, dark=0.16, pale=0.1, long=6, edge=-1), ['fore'])
    f.over(patches('cuff', STARCH, 2, up=0.1, down=0.12), ['cuff'])
    f.over(lambda t: GOLD[3] if t.face == 'left' and t.fx in (2, 3) and t.fy == 1 else None, ['cuff'])
    f.over(patches('hand', GLOVE, 2, 2, 2, up=0.12, down=0.12), ['hand']); f.over(patches('finger', GLOVE, 2, 2, 3, up=0.0, down=0.0), ['finger0', 'thumb'])
    f.over(lambda t: GLOVE[0] if t.face == 'left' and t.fx in (2, 4) and 2 <= t.fy <= 3 else None, ['hand'])
    stripe = lambda t: STEEL[3 if t.fx % 3 == 1 else 1] if side(t) else STEEL[1]
    f.over(stripe, ['leg', 'shin'])
    f.over(lambda t: STARCH[3 if t.fy == 6 else 1 if t.fy == 8 else 2] if side(t) and t.fy >= 6 else None, ['shin'])     # his spats, and a button on each
    f.over(lambda t: BLACK[1] if t.face == 'left' and t.fx == 2 and t.fy in (7,) else None, ['shin'])
    f.over(lambda t: BLACK[3 if t.face == 'top' or side(t) and t.fy == 0 else 1], ['foot'])
    f.over(lambda t: STARCH[2] if t.face == 'top' and t.fy < 4 else BLUED[3] if t.face == 'top' and t.fy in (8,) and t.fx in (1, 2) else None, ['foot'])
    # ---- what he holds
    f.over(patches('pommel', GOLD, 2, 2, 2, up=0.2, down=0.2, edge=1, foot=-1), ['pommel'])
    f.over(lambda t: BLUED[3 if t.fx == 0 else 1] if side(t) else BLUED[2], ['shaft'])
    f.over(lambda t: GOLD[3 if t.fx == 0 else 1] if side(t) and t.fy in (3, 4) else None, ['shaft'])

    def blade(t):
        if t.face not in ('left', 'right'):
            return BLUED[3 if t.face in ('top', 'back') else 1]
        e = min(t.fx, t.fy, 7 - t.fx, 7 - t.fy)
        return BLUED[3 if t.fy == 0 else 1 if t.fy == 7 else 2] if e == 0 else GOLD[3 if t.fy < 4 else 2] if e == 1 else LINED[1]
    f.over(blade, ['blade'])
    f.over(lambda t: GOLD[2] if t.face not in ('front', 'back') else GOLD[3 if t.fy == 0 or t.fx == 0 else 1] if min(t.fx, t.fy, 5 - t.fx, 5 - t.fy) == 0 else FACE[3], ['watch'])
    f.over(card(('......', '...k..', '...k..', '..kk..'), {'k': BLACK[2]}, ('front', 'back')), ['watch']); f.over(lambda t: GOLD[3], ['crown'])
    f.over(patches('grip', MAHOGANY, 3, 1, 3), ['grip']); f.over(patches('bell', GOLD, 2, 2, 2, up=0.2, down=0.15, edge=1, foot=-2), ['bell'])
    f.over(lambda t: FACE[2 if t.fy % 2 else 3] if t.face in ('front', 'back') else None, ['sheaf'])
    f.over(card(('......', '.rrrr.', '......', '.kkkk.', '......', '.kkk..', '......', '.kkkk.', '......'), {'r': RED[2], 'k': rgb('6a5a50')}, ('left', 'right')), ['sheaf'])
    f.over(lambda t: FACE[3] if f.px[t.u, t.v][3] == 0 else None, ['sheaf'])
    # ---- what of him shines by itself: his eyes, another colour in each hour of the fight; what is behind the glass when it is open; his cane before it strikes
    f.beside = {}

    def shine(name, *of):
        s = Skin(f.w, f.h); s.boxes = dict(f.boxes)
        for what, boxes in of:
            for b in boxes:
                for face, (x0, y0, w, h) in s.faces(b).items():
                    for y in range(h):
                        for x in range(w):
                            c = what(b, face, x, y, w, h)
                            if c:
                                s.img.putpixel((x0 + x, y0 + y), rgb(c))
        f.beside[name] = s.img
    for k, c in enumerate(('ffc45c', 'c48cff', 'ff5c48')):
        shine(f'eyes_{k}', (lambda b, face, x, y, w, h: c if face == 'front' and x in (5, 6, 13, 14) and y in (5, 6) else None, ['dial']))
    shine('chest', (lambda b, face, x, y, w, h: ('ffeca0' if 2 <= x <= 5 and 2 <= y <= 5 else 'e0a848') if face in ('front', 'back') else 'a06c28', ['bob']), (lambda b, face, x, y, w, h: 'a06c28', ['rod']),
          (lambda b, face, x, y, w, h: ('7a4ab0' if abs(y - 17) < 6 else '4a2a74' if abs(y - 17) < 10 else None) if face == 'front' else None, ['back']), (lambda b, face, x, y, w, h: '3a2060' if face == 'right' else None, ['side']))
    shine('cane', (lambda b, face, x, y, w, h: 'ffb458', ['blade']), (lambda b, face, x, y, w, h: 'e08c3c' if y > 8 else None, ['shaft']))


POSES['manager'] = [{'right_arm': {'rot': (-34, 6, 9)}, 'right_fore': {'rot': (-58, 0, 0)}, 'right_hand': {'rot': (24, 0, 0)}, 'cane': {'rot': (68, 0, 0)}, 'left_arm': {'rot': (-20, 0, -13)}, 'left_fore': {'rot': (-24, 0, 12)},
                     'hour': {'rot': (0, 0, -108)}, 'minute': {'rot': (0, 0, 108)}, 'left_lid': {'scale': (1, 0.2, 1)}, 'right_lid': {'scale': (1, 0.2, 1)}, 'watch': H, 'bell': H, 'sheaf': H}]
