"""What is kept of the last ones of the chapters beside the way, built of boxes (hotel_kit.Piece): the case with the pendulum of the manager of the hotel, the horns of the Bogey on their cardboard, and the
cup one did not finish. Each looks north. python3 tools/trophies.py paints them; night_data.py writes their models out of the same pieces, so the two agree."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hotel_kit import *
from hotel_kit import _hash

BLACK = tones('030206', '050309', '08050c', '0c0811', '120d18', n=11)
MAHOGANY = WOOD['mahogany']
wood = m_wood(MAHOGANY, 5.0, name='mahogany')
HAND = tones('1e2c44', '36506e', '557494', '7d9cba', 'a8c2d8', 'd2e2ee', 'f6fbff', n=11)                     # blued steel
ENAMEL = tones('a49a8e', 'c4bcb2', 'ddd7ce', 'efebe4', 'f9f7f2', 'ffffff', n=11)
CARD = tones('5c3e20', '7e5a32', 'a07a48', 'bd9862', 'd3b280', 'e6cda2', 'f4e4c4', n=11)
FUR = tones('07070e', '0e0e18', '161623', '20202f', '2c2c3e', '3c3c52', '52526c', n=11)
RED = tones('4e0a0c', '7e1618', 'ae2a28', 'd0483c', 'e4705c', 'f4a08a', n=11)
YELLOW = tones('6a4406', '9a6c0e', 'c89620', 'e8bc3e', 'f8da74', 'fef0b4', n=11)
PINE = tones('6e4a26', '966c3c', 'b98e58', 'd6b07c', 'ecd0a2', 'faeacb', n=11)
GLAZE = tones('5c5a78', '8a8aa6', 'b8bccf', 'dde0e8', 'f4f3ee', 'fffdf6', n=11)
TEA = tones('2a1208', '4a200e', '743a18', 'a05a26', 'c6823e', 'e4ae6a', n=11)
STITCH = tones('5c1a28', '8f2f3c', 'b9484c', 'd8746c', n=11)
SILVER = STEEL
KEPT = ('manager_trophy', 'bogey_trophy', 'double_trophy')


def flat(r, t, name):
    return m_flat(r, t, name)


# ------------------------------------------------------------------------------------------------ the pendulum
def _dial(img, x, y, w, h):
    """The dial: enamel going grey towards its edge, a gilt corner in each corner of it, strokes for the hours, and the twelfth of them red."""
    for j in range(h):
        for i in range(w):
            u, v = (i + 0.5 - w / 2) / (w / 2), (j + 0.5 - h / 2) / (h / 2)
            d = math.hypot(u, v)
            if d <= 1.06:
                put(img, x + i, y + j, tone(ENAMEL, round((8.6 - d * 1.6 - (u + v) * 0.7) * 2) / 2))
            else:
                put(img, x + i, y + j, tone(BRASS, 7.0 if (i < w / 2) == (j < h / 2) else 5.4))
    for i, j in ((1, 1), (7, 1), (0, 4), (8, 4), (1, 6), (7, 6)):
        put(img, x + i, y + j, tone(BLACK, 6.0))
    put(img, x + 4, y, tone(RED, 4.0))


def _coat(mirrored):
    """One side of what he wears: a lapel along the window, and brass buttons down the other edge."""
    def f(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                k = w - 1 - i if mirrored else i                                                      # 0 is the outer edge
                t = 6.4 - j * 0.28 if k == w - 1 else 4.2 - j * 0.24 if k == 1 else 3.2
                put(img, x + i, y + j, tone(DYE['purple'], max(0.0, round(t * 2) / 2)))
            if j in (1, 3):
                put(img, x + (w - 1 if mirrored else 0), y + j, tone(BRASS, 7.5 - j * 0.5))
    return f


def _night(img, x, y, w, h):
    """What there is behind the pendulum: it is dark in there, and goes on farther than the case does."""
    for j in range(h):
        for i in range(w):
            put(img, x + i, y + j, tone(tones('07050f', '100b20', '1b1334', '291d4b', n=11), min(10.0, 2.0 + j * 1.0 + (1.0 if _hash(i, j, 71) > 0.7 else 0.0))))
    for i, j in ((1, 1), (4, 2), (2, 4)):
        put(img, x + i, y + j, rgb('b9b0ea') if i != 4 else rgb('fff0c0'))


def _glint(img, x, y, w, h):
    for i, j in ((1, 1), (0, 2), (4, 2), (3, 3)):
        put(img, x + i, y + j, rgb('eef4ff') if j < 3 else rgb('b8c6e4'))


def _thirteen(p, a, b):
    """The number he was so fond of, in enamel. Numbers of the hotel are drawn finer than the rest, half a pixel to each of theirs."""
    x, y = p.place(8, 6)
    for j in range(6):
        for i in range(8):
            put(p.img, x + i, y + j, tone(ENAMEL, 8.0 if i + j < 9 else 6.5))
    for j, row in enumerate(('.#..##.', '##....#', '.#..##.', '.#....#', '.#..##.')):
        for i, c in enumerate(row):
            if c == '#':
                put(p.img, x + 1 + i, y + j + (1 if j < 5 else 0) - 0, tone(RED, 2.6))
    k = 16.0 / p.size
    f = {'north': {'texture': '#t', 'uv': [x * k, y * k, (x + 8) * k, (y + 6) * k]}}
    for side in ('up', 'down', 'east', 'west'):
        f[side] = {'texture': '#t', 'uv': [x * k, y * k, (x + 1) * k, (y + 1) * k]}
    p.els.append({'from': list(a), 'to': list(b), 'faces': f})


def manager():
    p = Piece('manager_trophy', 64, 1301, cutout=True)
    coat = flat(DYE['purple'], 2.6, 'coat')
    inside = flat(BLACK, 6.0, 'inside')
    # the lower half: a ledge with a strip of brass, the two sides of his coat, and between them the window
    p.box((2.4, 0, 9.4), (13.6, 1.4, 16), wood)
    p.box((2.2, 0.5, 9.2), (13.8, 0.9, 16), m_brass(5.5), skip=('south',))
    p.box((3, 1.4, 10.4), (5.2, 6.6, 16), coat, over={'north': _coat(True)}, mats={'west': coat, 'east': inside, 'south': wood}, skip=('up', 'down'))
    p.box((10.8, 1.4, 10.4), (13, 6.6, 16), coat, over={'north': _coat(False)}, mats={'west': inside, 'east': coat, 'south': wood}, skip=('up', 'down'))
    p.box((5.2, 1.4, 14.6), (10.8, 6.6, 16), inside, over={'north': _night}, mats={'south': wood}, skip=('up', 'down', 'east', 'west'))
    p.box((5.2, 1.4, 10.1), (10.8, 1.9, 11), m_brass(6.5), skip=('down',))
    for x in (5.2, 10.4):
        p.box((x, 1.9, 10.1), (x + 0.4, 6.6, 10.8), m_brass(6.5), skip=('up', 'down'))
    p.sheet((5.6, 1.9, 10.5), (10.4, 6.6, 10.5), _glint, ('north',), shade=False)
    # his tie
    tie = m_cloth(VELVET, 6.0, name='tie')
    p.box((4.9, 5.5, 9.0), (7.3, 7.5, 10.2), tie)
    p.box((8.7, 5.5, 9.0), (11.1, 7.5, 10.2), tie)
    p.box((7.2, 5.8, 8.7), (8.8, 7.2, 10.2), m_cloth(VELVET, 4.5, name='knot'))
    # the head, with its dial, and what there is on that: two holes to wind it by, a pair of hands that stopped at twenty past eight, and the number
    p.box((2.6, 6.6, 9.6), (13.4, 15.2, 16), wood)
    p.box((3.5, 6.9, 9.4), (12.5, 14.9, 9.6), m_brass(5.5), over={'north': _dial}, skip=('south',))
    for x, s in ((10.3, 1), (5.7, -1)):
        p.box((x - 1.2, 11.5, 9.1), (x + 1.2, 13.5, 9.4), m_brass(6.5), skip=('south',))
        p.box((x - 0.7, 11.95, 9.0), (x + 0.7, 13.05, 9.15), flat(BLACK, 0.0, 'hole'), skip=('south',), shade=False)
        p.box((x - 1.6, 13.6, 8.9), (x + 1.6, 14.2, 9.4), m_brass(7.0), skip=('south',), turn=((x, 13.9, 9.2), 'z', -14 * s))
        a, b = sorted((8.0, 8.0 + s * 4.6)); c, d = sorted((8.0, 8.0 + s * 2.9)); e, g = sorted((8.0 + s * 3.8, 8.0 + s * 4.7))
        turn = ((8, 11.0, 9.1), 'z', -27 * s)
        p.box((a, 10.55, 8.8), (b, 11.35, 9.2), m_smooth(HAND, 6.5, name='hand'), turn=turn)
        p.box((c, 10.3, 8.7), (d, 11.7, 9.25), m_smooth(HAND, 5.5, name='broad'), turn=turn)
        p.box((e, 11.35, 8.8), (g, 12.2, 9.2), m_smooth(HAND, 7.0, name='curl'), turn=turn)
    p.box((7.3, 10.4, 8.4), (8.7, 11.8, 9.4), m_brass(7.5), skip=('south',))
    _thirteen(p, (6, 7.4, 9.2), (10, 10.4, 9.4))
    # over that a cornice, and his two bells
    p.box((2, 15.2, 9), (14, 16, 16), m_wood(MAHOGANY, 6.0, name='cornice'))
    p.box((3.2, 16, 10), (12.8, 16.5, 16), wood, skip=('down',))
    for x in (4.0, 9.2):
        p.box((x, 16.5, 11), (x + 2.8, 17.7, 13.8), m_brass(6.5), skip=('down',))
        p.box((x + 0.6, 17.7, 11.6), (x + 2.2, 18.2, 13.2), m_brass(7.5), skip=('down',))
    p.box((7.6, 16.5, 12), (8.4, 18.4, 12.8), m_brass(4.5), skip=('down',))
    # and what goes behind the glass, hung by its upper end from the middle of a block of its own
    more = Piece('manager_trophy', 64, 1302)
    more.img, more.shelves, more.known = p.img, p.shelves, p.known
    _bob(more)
    return p, {'pendulum': more}


def _bob(p, at=(0, 0, 0)):
    p.at(*at)
    p.box((7.7, 3.0, 7.9), (8.3, 8, 8.1), m_brass(5.5), skip=('up',))
    p.box((6.9, 1.2, 7.6), (9.1, 3.2, 8.4), m_brass(6.5)); p.box((7.2, 0.9, 7.65), (8.8, 3.5, 8.35), m_brass(6.0))
    p.box((7.6, 1.8, 7.5), (8.4, 2.6, 8.5), m_brass(9.0))
    p.at(0, 0, 0)


# ------------------------------------------------------------------------------------------------ the horns
def m_card(base=6.0):
    """Cardboard: smooth from the front, and along its cut edge the wave there is between its two skins."""
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                if side in ('north', 'south'):
                    t = base + (_hash((x + i) // 4, y + j, seed) - 0.5) * 0.9 - (1.4 if side == 'south' else 0.0) + (0.8 if j == 0 or i == 0 else -0.9 if j == h - 1 or i == w - 1 else 0.0)
                else:
                    k = j if side in ('east', 'west') else i
                    t = (base - 0.6 if k % 2 else base - 3.6) - (1.2 if side == 'down' else 0.0)
                put(img, x + i, y + j, tone(CARD, max(0.0, min(10.0, round(t * 2) / 2))))
    return Mat(f, ('card', base))


def m_fur(base=4.0):
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                k = _hash(x + i, (y + j) // 3, seed + 5)
                t = base + (2.2 if k > 0.86 else 1.0 if k > 0.6 else -1.2 if k < 0.2 else 0.0) + (1.4 if side == 'up' else -1.6 if side == 'down' else 0.8 - j * 0.35)
                put(img, x + i, y + j, tone(FUR, max(0.0, min(10.0, round(t * 2) / 2))))
    return Mat(f, ('fur', base))


def _fringe(seed, deep):
    """Hair that hangs over the edge: strands of every length."""
    def f(img, x, y, w, h):
        for i in range(w):
            n = h - int(_hash(i, 3, seed) * deep) - (1 if i in (0, w - 1) else 0)
            for j in range(max(1, n)):
                put(img, x + i, y + j, tone(FUR, max(0.0, min(10.0, round((5.0 - j * 0.7 + (_hash(i, 1, seed + 1) - 0.5) * 3.0) * 2) / 2))))
    return f


def _drawn(img, x, y, w, h):
    """A face, drawn on the cardboard by somebody who was afraid of it once: two eyes gone over again and again with a black crayon, and a grin that is all teeth."""
    ink, soft, white = tone(BLACK, 3.0), rgb('3a2a22'), rgb('f6f0e2')
    for j, row in enumerate(('.o##..##o.', '.###..###.', '..#o..o#..', '#o......o#', '##w##w##w#', '.o#w##w#o.')):
        for i, c in enumerate(row):
            if c != '.':
                put(img, x + i, y + j, ink if c == '#' else white if c == 'w' else soft)


def _pencil(p, r, x, lean, name):
    """One of the two crayons: six-sided as far as one can tell, sharpened, and the lead of it has been in somebody's mouth."""
    turn = ((x, 10, 13), 'z', lean)
    def body(img, x0, y0, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                t = {'north': 6.6, 'west': 5.0, 'east': 5.0, 'south': 3.4, 'up': 7.0, 'down': 2.0}[side] + (1.4 if i == 0 else -1.0 if i == w - 1 else 0.0)
                put(img, x0 + i, y0 + j, tone(r, t))
        if side not in ('up', 'down') and h > 3:
            for i in range(w):
                # a scrap of gold on it, where its number was
                put(img, x0 + i, y0 + h - 2, tone(BRASS, 7.0 - i * 1.4))
    p.box((x - 1, 10, 12.05), (x + 1, 15.6, 14.05), Mat(body, (name, 'body')), skip=('down',), turn=turn)
    p.box((x - 0.8, 15.6, 12.25), (x + 0.8, 16.7, 13.85), m_smooth(PINE, 6.5, name='pine'), skip=('down',), turn=turn)
    p.box((x - 0.45, 16.7, 12.6), (x + 0.45, 17.6, 13.5), m_smooth(r, 4.5, name=name + '_lead'), skip=('down',), turn=turn)


def bogey():
    p = Piece('bogey_trophy', 64, 1311, cutout=True)
    card = m_card()
    for a, b in (((3, 10, 14.8), (13, 11, 16)), ((2, 2, 14.8), (14, 10, 16)), ((3, 1, 14.8), (13, 2, 16)), ((5, 0, 14.8), (11, 1, 16))):
        p.box(a, b, card)
    p.sheet((3, 1, 14.72), (13, 7, 14.72), _drawn, ('north',))
    # it is held to the wall by sticky tape
    def tape(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, rgb('f1e2b4') if j == 0 else rgb('dcc68c') if (i + j) % 3 else rgb('e8d6a2'))
    p.sheet((0.9, 9.4, 14.6), (3.9, 11.4, 14.6), tape, ('north',), turn=((2.4, 10.4, 14.6), 'z', 38))
    p.sheet((12.1, 9.4, 14.6), (15.1, 11.4, 14.6), tape, ('north',), turn=((13.6, 10.4, 14.6), 'z', -38))
    # the crown of his head, and the hair that hangs from it
    fur = m_fur()
    p.box((4, 8.4, 11.6), (12, 11.4, 14.8), fur)
    p.box((5, 11.4, 12.2), (11, 12.2, 14.6), fur, skip=('down',))
    p.sheet((3.6, 7.0, 11.5), (12.4, 10.0, 11.5), _fringe(1313, 2.4), ('north',))
    p.sheet((3.9, 7.0, 11.6), (3.9, 10.0, 14.8), _fringe(1317, 2.4), ('west',))
    p.sheet((12.1, 7.0, 11.6), (12.1, 10.0, 14.8), _fringe(1319, 2.4), ('east',))
    # a button somebody has sewn on
    def button(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, tone(YELLOW, 8.0 - (i + j) * 1.3))
    p.box((7.0, 9.3, 11.2), (9.0, 11.3, 11.6), flat(YELLOW, 4.0, 'button'), over={'north': button})
    _pencil(p, RED, 10.4, -22, 'red')
    _pencil(p, YELLOW, 5.6, 22, 'yellow')
    # (out of breath: the crayons hang)
    q = Piece('bogey_trophy', 64, 1311, cutout=True)
    q.img, q.shelves, q.known = p.img, p.shelves, p.known
    q.els, q.out = [dict(e) for e in p.els], list(p.out)
    for e in q.els:
        r = e.get('rotation')
        if r and r['axis'] == 'z' and abs(r['angle']) == 22:
            e['rotation'] = dict(r, angle=r['angle'] / 22 * 58)
    return p, {'tired': q}


# ------------------------------------------------------------------------------------------------ the tea
def _thread(img, x, y, w, h):
    """A red thread goes round it, in long even stitches."""
    for i in range(w):
        if i % 3 != 2:
            put(img, x + i, y + 1, tone(STITCH, 6.5 if i % 3 == 0 else 5.0))


def _surface(img, x, y, w, h):
    """The tea: and whoever bends over it is looked at out of it, by two eyes and no more, so that they are eyes from whichever side one bends."""
    for j in range(h):
        for i in range(w):
            u, v = i - (w - 1) / 2, j - (h - 1) / 2
            put(img, x + i, y + j, tone(TEA, 4.4 + (0.5 if v < 0 else -0.3 if v > 0 else 0.0) if max(abs(u), abs(v)) < 2 else 2.4))
    put(img, x + 1, y + 2, tone(TEA, 0.0)); put(img, x + 3, y + 2, tone(TEA, 0.0))


def double():
    p = Piece('double_trophy', 64, 1321, cutout=True)
    p.backs = False
    glaze, rim = m_smooth(GLAZE, 8.0, name='glaze'), m_smooth(GLAZE, 9.0, name='rim')
    def edge(img, x, y, w, h):
        for i in range(w):
            for j in range(h):
                e = min(i, j, w - 1 - i, h - 1 - j)
                if e == 0:
                    put(img, x + i, y + j, tone(STITCH, 5.5) if (i + j) % 3 == 0 else tone(GLAZE, 9.5 if i + j < w else 8.0))
    p.box((5, 0, 5), (11, 0.5, 11), glaze, skip=('up',))
    p.box((4, 0.5, 4), (12, 1.1, 12), rim, over={'up': edge}); p.box((3, 0.5, 5.4), (13, 1.05, 10.6), rim, over={'up': edge}); p.box((5.4, 0.5, 3), (10.6, 1.05, 13), rim, over={'up': edge})
    # the cup is hollow, and half full
    p.box((6, 1.1, 6), (10, 1.7, 10), glaze, skip=('up', 'down'))
    p.box((5.4, 1.7, 5.4), (10.6, 2.6, 10.6), m_smooth(GLAZE, 7.0, name='belly'))
    for a, b, inner in (((5, 2.6, 5), (11, 6.4, 5.8), 'south'), ((5, 2.6, 10.2), (11, 6.4, 11), 'north'), ((5, 2.6, 5.8), (5.8, 6.4, 10.2), 'east'), ((10.2, 2.6, 5.8), (11, 6.4, 10.2), 'west')):
        p.box(a, b, glaze, mats={inner: m_smooth(GLAZE, 5.0, name='within'), 'up': rim}, over={s: _thread for s in ('north', 'south', 'east', 'west') if s != inner}, skip=() if a[2] in (5, 10.2) else ('north', 'south'))
    p.box((5.8, 2.6, 5.8), (10.2, 5.0, 10.2), flat(TEA, 2.0, 'tea'), over={'up': _surface}, only=('up',))
    # it has a handle for each of the two
    for x0, x1, x2 in ((11, 12.1, 13), (5, 3.9, 3)):
        a, b = sorted((x0, x1)); c, d = sorted((x1, x2))
        p.box((a, 5.0, 7.5), (b, 5.8, 8.5), rim); p.box((a, 2.9, 7.5), (b, 3.7, 8.5), glaze); p.box((c, 2.9, 7.5), (d, 5.8, 8.5), glaze)
    # and there are two spoons, each lying the other way round
    silver = m_brass(7.0, name='gilt')
    p.box((5.9, 1.05, 3.5), (7.3, 1.5, 4.7), silver, skip=('down',)); p.box((7.3, 1.05, 3.9), (11.6, 1.4, 4.3), silver, skip=('down',))
    p.box((8.7, 1.05, 11.3), (10.1, 1.5, 12.5), silver, skip=('down',)); p.box((4.4, 1.05, 11.7), (8.7, 1.4, 12.1), silver, skip=('down',))
    return p, {}


MAKE = {'manager_trophy': manager, 'bogey_trophy': bogey, 'double_trophy': double}
# how each is shown in the pockets and in the hand: (gui: turn, shift, size), (in the hand: size)
SHOWN = {'manager_trophy': (([22, 212, 0], [0, -0.8, 0], 0.72), 0.44), 'bogey_trophy': (([22, 208, 0], [0, -0.6, 0], 0.76), 0.46), 'double_trophy': (([30, 215, 0], [0, 3.0, 0], 1.0), 0.55)}


def _display(name):
    (turn, shift, size), hand = SHOWN[name]
    three = lambda v: [v, v, v]
    return {'gui': {'rotation': turn, 'translation': shift, 'scale': three(size)}, 'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': three(0.32)},
            'fixed': {'rotation': [0, 180, 0], 'translation': [0, 0, -4] if name != 'double_trophy' else [0, 2, 0], 'scale': three(0.72)}, 'head': {'rotation': [0, 180, 0], 'translation': [0, 13, 0], 'scale': three(0.8)},
            'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': three(0.375)}, 'firstperson_righthand': {'rotation': [0, 135, 0], 'translation': [0, 1, 0], 'scale': three(hand)},
            'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, 1, 0], 'scale': three(hand)}}


_MADE = {}
def made(name):
    if name not in _MADE:
        p, more = MAKE[name]()
        p.sealed()
        for q in more.values():
            q.sealed()
        if name == 'manager_trophy':
            # in the pocket the pendulum hangs still
            hung = Piece(name, 64, 1302)
            hung.img, hung.shelves, hung.known = p.img, p.shelves, p.known
            _bob(hung, (0, 1, 4))
            item = p.els + hung.sealed().els
        else:
            item = p.els
        _MADE[name] = p, more, item
    return _MADE[name]


def kept(name):
    """Its boxes; what it is in the hand, and how it is held there; and the boxes of its other looks."""
    p, more, item = made(name)
    return p.els, (item, _display(name)), {k: q.els for k, q in more.items()}


if __name__ == '__main__':
    for n in KEPT:
        save(made(n)[0].img, f'block/{n}.png')
