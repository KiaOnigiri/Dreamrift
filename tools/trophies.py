"""What is kept of the last ones of the chapters beside the way, built of boxes (hotel_kit.Piece): the case with the pendulum of the manager of the hotel, the horns of the Bogey on their board, the cup one
did not finish, and Insomnia, asleep on the wall. Each looks north. python3 tools/trophies.py paints them; night_data.py and deep3_data.py write their models out of the same pieces, so the two agree."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hotel_kit import *
from hotel_kit import _hash

KEPT = ('manager_trophy', 'bogey_trophy', 'double_trophy')


def flat(r, t, name):
    return m_flat(r, t, name)


# ------------------------------------------------------------------------------------------------ the pendulum
_C = lambda *a: [rgb(c) for c in a]
CASE, COAT_, SATIN = _C('2a0c0d', '45161a', '64231f', '84372a', 'a65440'), _C('0f0f1e', '191932', '252547', '33335e', '47477a'), _C('2b1a4e', '43296f', '5e3e90', '7b5bae')
GILT_, NIGHT, STEEL_ = _C('6b4312', '9c6a1c', 'c9922c', 'e8bd4a', 'fbe58c'), _C('0f0819', '1d1030', '2e1a49', '42276a'), _C('1a2338', '2c3c5c', '445c86', '6684b0', 'a3bcd8')
_PAL = {'m': CASE[1], 'M': CASE[3], 'c': COAT_[1], 'C': COAT_[2], 's': SATIN[1], 'S': SATIN[3], 'G': GILT_[3], 'g': GILT_[2], 'd': GILT_[1], 'D': GILT_[0], 'F': rgb('f5ebcf'), 'f': rgb('e4d3aa'), 'k': rgb('12111a'), 'r': rgb('a8222e'), 'R': rgb('b8434a'),
        'q': rgb('6e1c28'), 'n': NIGHT[1], 'N': NIGHT[2], 'w': rgb('d8e2f4')}


def _plain(r, base, seed_=1, strokes=0):
    """One tone, and patches of the next: lighter above and darker below. strokes: as long as that they stand upright, like the grain of a board."""
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                k = _hash(i, (j + i % 2) // strokes, seed_) if strokes else _hash(i // 2, j // 2, seed_)
                v = base + (1 if side == 'up' else -2 if side == 'down' else 0) + (1 if k > 0.84 else -1 if k < 0.2 else 0)
                if side not in ('up', 'down') and h > 2:
                    v += 1 if j == 0 else -1 if j == h - 1 else 0
                put(img, x + i, y + j, r[max(0, min(len(r) - 1, v))])
    return Mat(f, ('plain', id(r), base, seed_, strokes))


def manager():
    """Mr Thirteen, down to the waist: his head with the dial, his tie and the window he had for a heart. Whole pixels, as he has them himself (tools/hotel_forms2.py)."""
    p = Piece('manager_trophy', 64, 1301, cutout=True)
    case, coat, gilt = _plain(CASE, 2, 1301, 5), _plain(COAT_, 2, 1303), _plain(GILT_, 2, 1305)
    # a ledge with a line of brass; on it the two sides of his coat, a lapel along the window and a button on each, and between them the window
    p.box((2, 0, 9), (14, 2, 16), case, over={q: art(_PAL, 'GGgGGGgGGGGg') for q in ('north', 'east', 'west')})
    p.box((3, 2, 10), (5, 7, 16), coat, over={'north': art(_PAL, 'SC', 'sC', 'sG', 'sC', 'sC')}, mats={'east': _plain(NIGHT, 1, 1307)}, skip=('up', 'down'))
    p.box((11, 2, 10), (13, 7, 16), coat, over={'north': art(_PAL, 'CS', 'Cs', 'Gs', 'Cs', 'Cs')}, mats={'west': _plain(NIGHT, 1, 1307)}, skip=('up', 'down'))
    p.box((5, 2, 14), (11, 7, 16), _plain(NIGHT, 1, 1309), mats={'south': case}, skip=('up', 'down', 'east', 'west'))
    p.sheet((5, 2, 10.5), (11, 7, 10.5), art(_PAL, '......', '...w..', '..w...', '......', '......'), ('north',), shade=False)
    p.box((6, 6, 9), (10, 8, 10), _plain(_C('4a121c', '6e1c28', '962a35', 'b8434a'), 2, 1311), over={'north': art(_PAL, 'RqqR', 'RrrR')})
    # the head: the dial, on it the holes he is wound by and the little window; the hands stopped at twenty past eight
    p.box((3, 7, 10), (13, 15, 16), case, over={'north': art(_PAL, 'dGGGGGGGGd', 'dgFFrrFFgd', 'dGkkFFkkgd', 'dGkkFFkkgd', 'dGFFFFFFgd', 'dGFFFFFFgd', 'dGFkkkkFgd', 'ddggggggdd')})
    for s in (1, -1):
        x0, x1 = sorted((8, 8 + 4 * s))
        p.box((x0, 10, 9), (x1, 11, 10), _plain(STEEL_, 3, 1313), turn=((8, 11, 9.5), 'z', -22.5 * s))
    # a cornice, and over it the broken gable with a knob between its halves
    p.box((2, 15, 9), (14, 16, 16), case, over={'north': art(_PAL, 'MMMmMMMMmMMM')})
    for x in (4, 9):
        p.box((x, 16, 10), (x + 3, 18, 13), case, over={'north': art(_PAL, '.G.', '.d.')}, skip=('down',))
    p.box((7, 16, 11), (9, 19, 13), gilt, skip=('down',))
    # and what goes behind the glass, hung by its upper end from the middle of a block of its own
    more = Piece('manager_trophy', 64, 1302)
    more.img, more.shelves, more.known = p.img, p.shelves, p.known
    _bob(more)
    return p, {'pendulum': more}


def _bob(p, at=(0, 0, 0)):
    p.at(*at)
    p.box((7.5, 4, 7.5), (8.5, 8, 8.5), Mat(lambda img, x, y, w, h, side, seed: [put(img, x + i, y + j, GILT_[1]) for i in range(w) for j in range(h)], ('rod',)), skip=('up',))
    p.box((6.5, 1, 7.5), (9.5, 4, 8.5), Mat(lambda img, x, y, w, h, side, seed: [put(img, x + i, y + j, GILT_[4 if (i, j) == (0, 0) and w == 3 else 1 if i == w - 1 or j == h - 1 else 3]) for i in range(w) for j in range(h)], ('bob',)))
    p.at(0, 0, 0)


# ------------------------------------------------------------------------------------------------ the horns
BOARD = _C('33230f', '432f18', '5b4324', '6f5230', '82613a', '936f44')
HAIR = _C('07070d', '0d0d16', '141421', '1d1d2e', '292940', '3a3a58')
PAINT = {'red': _C('6a1518', '9c2426', 'c83c34', 'e4695a'), 'yellow': _C('8a6410', 'c4931c', 'e8bd34', 'fadc66')}
CUT, POINT = _C('8a6238', 'b48a54', 'd8b27c'), _C('24242c', '46464f')
COIN = _C('8a5a14', 'c8922a', 'f0c850')


def _planks(img, x, y, w, h, side, seed):
    """Boards in a dark rim: four pixels high, as the game's own planks are, a dark line under each and one end somewhere in it."""
    for j in range(h):
        for i in range(w):
            if side in ('up', 'down', 'east', 'west'):
                c = 2 if side == 'up' else 0 if side == 'down' else 1
            elif min(i, j, w - 1 - i, h - 1 - j) == 0:
                c = 2 if j == 0 else 0 if j == h - 1 else 1
            elif (j - 1) % 4 == 3 or i == (3 if (j - 1) // 4 % 2 else 7):
                c = 2
            else:
                k = _hash(i // 2, j, 1311)
                c = 5 if k > 0.80 else 3 if k < 0.30 else 4
            put(img, x + i, y + j, BOARD[c])
    if side == 'north':
        for i, c in enumerate((2, 2, 1, 1)):
            # a plate for a name nobody has written there
            put(img, x + 4 + i, y + h - 3, COIN[c])


def _locks(seed, fringe):
    """Hair that hangs down over the edge, dark above and paler at its ends."""
    def f(img, x, y, w, h):
        for i in range(w):
            long = h - int(_hash(i, 3, seed) * (fringe + 0.99))
            for j in range(long):
                lock = _hash(i, (j + int(3 * _hash(i, 5, seed))) // 3, seed + 7)
                v = 1.7 + 2.2 * j / (h - 1) + (1 if lock > 0.70 else -1 if lock < 0.30 else 0)
                put(img, x + i, y + j, HAIR[max(0, min(5, int(round(v))))])
    return f


def _crown(img, x, y, w, h, side, seed):
    for j in range(h):
        for i in range(w):
            k = _hash(i, j // 2 + i % 2, seed + 11)
            put(img, x + i, y + j, HAIR[0 if side == 'down' else 3 if k > 0.7 else 1 if k < 0.25 else 2])


def _coined(under):
    """The coin somebody lost in there."""
    def f(img, x, y, w, h):
        under(img, x, y, w, h)
        for i, j, c in ((3, 1, 2), (4, 1, 1), (3, 2, 1), (4, 2, 0)):
            put(img, x + i, y + j, COIN[c])
    return f


def _pencil(p, name, x, lean):
    """One of the two pencils: the paint ends in a wave where it was sharpened, and the lead of it has been in somebody's mouth."""
    r, turn = PAINT[name], ((x, 10, 12), 'z', lean)

    def body(img, x0, y0, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                if side in ('up', 'down'):
                    c = CUT[1]
                elif j == 0:
                    c = CUT[2] if i == 0 else CUT[1]
                else:
                    c = r[{'north': (3, 2), 'west': (2, 1), 'east': (1, 0), 'south': (2, 1)}[side][i]]
                put(img, x0 + i, y0 + j, c)

    def tip(img, x0, y0, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                put(img, x0 + i, y0 + j, POINT[0 if side == 'up' else 1] if side == 'up' or j == 0 else CUT[2])
    p.box((x - 1, 9, 11), (x + 1, 16, 13), Mat(body, (name, 'body')), skip=('down',), turn=turn)
    p.box((x - 0.5, 16, 11.5), (x + 0.5, 18, 12.5), Mat(tip, (name, 'tip')), skip=('down',), turn=turn)


def bogey():
    p = Piece('bogey_trophy', 64, 1311, cutout=True)
    board = Mat(_planks, ('board',))
    p.box((2, 1, 14), (14, 13, 16), board)
    # the crown of his head, and the hair that hangs from it
    crown = Mat(_crown, ('crown',))
    p.box((4, 7, 10), (12, 11, 14), crown, only=('up', 'down'))
    p.box((6, 11, 11), (10, 12, 14), crown, skip=('down',))
    p.sheet((4, 5, 10), (12, 11, 10), _coined(_locks(1313, 2)), ('north', 'south'))
    p.sheet((4, 5, 10), (4, 11, 14), _locks(1317, 2), ('west', 'east'))
    p.sheet((12, 5, 10), (12, 11, 14), _locks(1319, 2), ('east', 'west'))
    _pencil(p, 'red', 10.5, -24)
    _pencil(p, 'yellow', 5.5, 24)
    # (out of breath: they hang)
    q = Piece('bogey_trophy', 64, 1311, cutout=True)
    q.img, q.shelves, q.known = p.img, p.shelves, p.known
    q.els, q.out = [dict(e) for e in p.els], list(p.out)
    for e in q.els:
        r = e.get('rotation')
        if r and r['axis'] == 'z':
            e['rotation'] = dict(r, angle=r['angle'] / 24 * 58)
    return p, {'tired': q}


# ------------------------------------------------------------------------------------------------ the tea
_POT, _TEA, _SEAM, _GILT = _C('a9afc6', 'c9cede', 'e6e8ef', 'f9f7f1'), _C('4a200e', '743a18', 'a05a26'), _C('8f2f3c', 'b9484c'), _C('a8761f', 'd1a02f', 'eec755')


def _pot(stitched=False, base=2):
    """White ware: one tone to a side with a clump of the next, a light rim; and round it a red thread in long stitches."""
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                t = base + (1 if side == 'up' or j == 0 and h > 2 else -1 if side == 'down' or j == h - 1 and h > 2 or side in ('east', 'west') and i == w - 1 and w > 2 else 0)
                put(img, x + i, y + j, _POT[max(0, min(3, t))])
                if stitched and j == 2 and i % 3 != 2: put(img, x + i, y + j, _SEAM[1 if i % 3 == 0 else 0])
    return Mat(f, ('pot', stitched, base))


def _saucer(img, x, y, w, h):
    for i in range(w):
        for j in range(h):
            if min(i, j, w - 1 - i, h - 1 - j) == 0: put(img, x + i, y + j, _SEAM[1] if (i + j) % 3 == 0 else _POT[3])


def _drunk(img, x, y, w, h):
    """The tea: and whoever bends over it is looked at out of it, by two eyes and no more, so that they are eyes from whichever side one bends."""
    for j in range(h):
        for i in range(w): put(img, x + i, y + j, _TEA[2 if (i + j) in (2, 3) else 1])
    for i in (0, 3): put(img, x + i, y + 1, rgb('120a08')); put(img, x + i, y + 2, rgb('120a08'))


def _ear(img, x, y, w, h):
    """A handle seen from the side: a hole in it, where one's finger goes."""
    for j in range(h):
        for i in range(w): put(img, x + i, y + j, _POT[3 if j == 0 else 1 if j == h - 1 else 2])


def _hole(mirrored):
    def f(img, x, y, w, h):
        _ear(img, x, y, w, h)
        for j in (1, 2): put(img, x + (w - 1 if mirrored else 0), y + j, (0, 0, 0, 0))
    return f


def double():
    p = Piece('double_trophy', 64, 1321, cutout=True)
    p.backs = False
    p.box((3, 0, 3), (13, 1, 13), _pot(), over={'up': _saucer})
    # the cup is hollow, and half full
    for a, b, inner in (((5, 1, 5), (11, 7, 6), 'south'), ((5, 1, 10), (11, 7, 11), 'north'), ((5, 1, 6), (6, 7, 10), 'east'), ((10, 1, 6), (11, 7, 10), 'west')):
        p.box(a, b, _pot(True), mats={inner: _pot(False, 0)}, skip=('down',) if a[2] in (5, 10) else ('down', 'north', 'south'))
    p.box((6, 1, 6), (10, 5, 10), _pot(), over={'up': _drunk}, only=('up',))
    # it has a handle for each of the two
    for x0, x1, near in ((11, 13, 'west'), (3, 5, 'east')):
        out = near == 'east'
        p.box((x0, 2, 7), (x1, 6, 9), _pot(), over={'north': _hole(not out), 'south': _hole(out)}, skip=(near,))
    # and there are two spoons, each lying the other way round
    gilt = Mat(lambda img, x, y, w, h, side, seed: [put(img, x + i, y + j, _GILT[0 if side == 'down' else 2 if side == 'up' and (i + j) % 3 else 1]) for i in range(w) for j in range(h)], ('gilt',))
    p.box((4, 1, 3), (6, 2, 5), gilt, skip=('down',)); p.box((6, 1, 3), (11, 2, 4), gilt, skip=('down', 'west'))
    p.box((10, 1, 11), (12, 2, 13), gilt, skip=('down',)); p.box((5, 1, 12), (10, 2, 13), gilt, skip=('down', 'east'))
    return p, {}


# ------------------------------------------------------------------------------------------------ the sleepless one, asleep
_FUR, _PLUM, _GOLD, _LAMP = (_C(*a) for a in (('6a647c', '938da6', 'bab4c4', 'dcd6dc', 'f5f0ea'), ('1c1226', '2e1e3c', '432d55', '5b4070', '775a8c', '9a7dac'), ('7a4a12', 'b87a1c', 'e6ae34', 'ffdc6a'), ('d68a1a', 'f8c33a', 'ffe873', 'fffbd0')))
_INKS = {'f': _FUR[2], 'F': _FUR[3], 'W': _FUR[4], 's': _FUR[1], 'v': _PLUM[3], 'V': _PLUM[4], 'u': _PLUM[2], 'd': _PLUM[1], 'k': _PLUM[0], 'L': _PLUM[5], 'g': _GOLD[2], 'G': _GOLD[3], 'a': _GOLD[1], 'b': _GOLD[0], '-': (0, 0, 0, 0)}
# a wing from the ridge outwards, and from above: its pale fore edge, an eye that is shut, the hem cut into scallops
_WING = """
uvvvF---
uvVvvF--
uvvvvvF-
uvgggvvF
ugLLLgvF
ugVLLgvf
ugkkkgvF
vkVkVkvf
udvvdvf-
-dsd-d--""".split()
_FEATHER = '----aG --aGgb -aGgba --gba- -gba-- -b----'.split()


def _drawn(rows, mirrored=False):
    def f(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, _INKS[rows[j][w - 1 - i if mirrored else i]])
    return f


def _three(top, side, under):
    return Mat(lambda img, x, y, w, h, face, seed: [put(img, x + i, y + j, top if face == 'up' else under if face == 'down' else side) for i in range(w) for j in range(h)], (top, side, under))


def _cut(rows, left):
    """A box one unit thick with a picture on it: along its edges it has the colours of the picture's own edge, and is not there where that is cut out."""
    def f(img, x, y, w, h, face, seed):
        for j in range(h):
            for i in range(w):
                r = {'up': 0, 'down': -1}.get(face, j)
                c = -1 if face == ('east' if left else 'west') else 0 if face in ('east', 'west') else w - 1 - i if (face == 'north') == left else i
                put(img, x + i, y + j, _INKS[rows[r][c]])
    return Mat(f, (tuple(rows), left))


def sleepless():
    """Insomnia as she hangs by day: her wings laid together like a roof, on each an eye, shut; a white ruff, a white face with heavy lids and a yellow beak, two feathers; and under the hem her lamp, not quite out."""
    p = Piece('deep_folded', 64, 1331, cutout=True)
    fur = _three(_FUR[4], _FUR[3], _FUR[1])
    p.box((6, 0, 11), (10, 2, 14), _three(_LAMP[2], _LAMP[1], _LAMP[2]), over={'north': lambda img, x, y, w, h: [put(img, x + i, y + j, _LAMP[(1 if i in (0, 3) else 2) + j]) for i in range(w) for j in range(h)]}, shade=False)
    for left in (True, False):
        side = lambda a, b: ((16 - b[0], a[1], a[2]), (16 - a[0], b[1], b[2])) if left else (a, b)
        s = -1 if left else 1
        turn = ((8, 0, 12), 'y', 22.5 * s)
        p.box(*side((2, 8, 12), (8, 10, 13)), _cut([r[:6] for r in _WING[:2]], left), turn=turn)
        p.box(*side((0, 0, 12), (8, 8, 13)), _cut(_WING[2:], left), turn=turn)
        # a feather, a tuft, a lid
        p.sheet(*side((0, 12, 12.5), (6, 18, 12.5)), _drawn(_FEATHER, left), ('north', 'south'))
        p.box(*side((3, 14, 11), (5, 16, 12)), fur, over={'north': _drawn('vW Wf'.split(), left)})
        p.box(*side((4, 10, 9), (7, 13, 10)), _three(_PLUM[5], _PLUM[3], _PLUM[0]), over={'north': _drawn('VVV LVv kkk'.split(), left)}, skip=('south',))
    p.box((3, 7, 11), (13, 10, 14), fur, over={'north': _drawn('fFFssssFFf FWFfFFfFWF -Ff-FF-fF-'.split())})
    p.box((4, 9, 10), (12, 15, 14), fur, over={'north': _drawn('FWWFFWWF WWWWWWWW FFFWWFFF FFFWWFFF FFFWWFFF fWFFFFWf'.split())})
    p.box((7, 9, 8), (9, 12, 10), _three(_GOLD[3], _GOLD[2], _GOLD[0]), over={'north': _drawn('GG gg aa'.split())}, skip=('south',))
    return p, {}


MAKE = {'manager_trophy': manager, 'bogey_trophy': bogey, 'double_trophy': double, 'deep_folded': sleepless}
# how each is shown in the pockets and in the hand: (gui: turn, shift, size), in the hand: size and, where it is not one, how far up
SHOWN = {'manager_trophy': (([22, 212, 0], [0, -0.8, 0], 0.72), 0.44), 'bogey_trophy': (([22, 208, 0], [0, -0.6, 0], 0.76), 0.46), 'double_trophy': (([30, 215, 0], [0, 3.0, 0], 1.0), 0.55), 'deep_folded': (([12, 196, 0], [0, -0.8, 0], 0.86), 0.42, 2.4)}


def _display(name):
    (turn, shift, size), hand, *up = SHOWN[name]
    up = up[0] if up else 1
    three = lambda v: [v, v, v]
    return {'gui': {'rotation': turn, 'translation': shift, 'scale': three(size)}, 'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': three(0.32)},
            'fixed': {'rotation': [0, 180, 0], 'translation': [0, 0, -4] if name != 'double_trophy' else [0, 2, 0], 'scale': three(0.72)}, 'head': {'rotation': [0, 180, 0], 'translation': [0, 13, 0], 'scale': three(0.8)},
            'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': three(0.375)}, 'firstperson_righthand': {'rotation': [0, 135, 0], 'translation': [0, up, 0], 'scale': three(hand)},
            'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, up, 0], 'scale': three(hand)}}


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
    for n in MAKE:
        save(made(n)[0].img, f'block/{n}.png')
