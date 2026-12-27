"""The solid things of the last two layers, in the hand of deep_props.py, which reads this file: a letter that lies in the snow, the box at the halt, the bells of the lullaby."""
from deep_prop import Prop
from deep_props import (prop, PROPS, _Late, BRASS, COPPER, IRON, DARK, WOOD, OLD_WOOD, SHELL, PEARL, LIGHT, COLD, PAPER, RED, WHITE, NAVY, PLUM)

NOTE = _Late('b8aca0', 'd6ccc0', 'ece5da', 'f8f4ec', 'fffefa', n=8, round=0.1, contrast=0.6, grain=(3.0, 0.03), rise=0.06, shade=0.22)
ENAMEL = _Late('1c2c52', '2a4274', '3c5e9a', '5a80b8', '86a8d2', 'c2d6ea', n=9, round=0.35, contrast=0.9, grain=(3.0, 0.05), rise=0.10, shade=0.30, rim=0.05)
BRONZE = _Late('2c1c12', '4a301a', '6e4a24', '966a32', 'be8e48', 'dfb66c', 'f7e2a8', n=10, round=0.6, contrast=1.0, grain=(3.0, 0.05), rise=0.10, shade=0.34, rim=0.10)
SEAL = ('b84a4c', '5476a6', '66936a', 'c8953c', '8a5aa0', 'd8d2c4')


def _hex(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def _letter(who):
    """It has come down edge first and leans in the snow: a line about somebody where the name should be, a stamp, and on the back the seal, for each of another colour."""
    p = Prop(f'envelope_{who}')
    p.box('note', (2, 0, 7), (14, 8, 8), NOTE, turn=('x', -22.5, (8, 0, 8)))
    p.box('drift', (3, 0, 8.5), (13, 1, 12), NOTE, sides='n s w e u')
    c = _hex(SEAL[who]); d = tuple(int(v * 0.72) for v in c[:3]) + (255,); ink = _hex('6d6a80')

    def face(t):
        if t.part != 'note':
            return None
        if t.side == 'n':
            if t.fx >= 9 and t.fy <= 2 and t.fx <= 10 and t.fy >= 1:
                return c if t.fx == 9 or t.fy == 1 else d
            if t.fy in (3, 5) and 2 <= t.fx <= (8 if t.fy == 3 else 6) and (t.fx * 7 + t.fy + who) % 5:
                return ink
        if t.side == 's':
            up = 5 - abs(t.fx - 5.5) * 0.72
            if abs(t.fy - up) < 0.6:
                return _hex('b8aca0')
            if t.fx in (5, 6) and t.fy in (4, 5):
                return c if t.fx + t.fy < 11 else d
        return None
    p.over(face)
    return p


for _w in range(6):
    PROPS[f'envelope_{_w}'] = (lambda w: lambda: _letter(w))(_w)


def _box(full):
    """A box on a post, blue enamel with a brass edge, a rounded lid; a slit to put things in, and a red flag that stands up when there is something in it."""
    p = Prop('mailbox_full' if full else 'mailbox', size=64)
    p.box('foot', (5, 0, 5), (11, 1, 11), DARK).box('post', (7, 0, 7), (9, 10, 9), DARK, sides='n s w e')
    p.box('shelf', (4, 9.5, 2), (12, 10.5, 14), DARK)
    p.box('body', (3, 10.5, 1), (13, 16.5, 15), ENAMEL).box('lid', (4, 16.5, 1), (12, 18.5, 15), ENAMEL).box('ridge', (5.5, 18.5, 1), (10.5, 19.5, 15), ENAMEL)
    p.box('rim', (2.5, 10, 0.5), (13.5, 16.8, 2), BRASS).box('rim_up', (3.5, 16.8, 0.5), (12.5, 19, 2), BRASS)
    if full:
        p.box('pole', (13, 13, 9), (14, 21, 10), BRASS).box('flag', (13, 18, 5), (14, 21, 9), RED).box('stuck', (5, 13.5, -0.5), (11, 15, 1), NOTE)
    else:
        p.box('pole', (13, 13, 3), (14, 14, 11), BRASS).box('flag', (13, 12, 3), (14, 15, 6), RED)
    p.mark('rim', 'n', 2, 2, '1111111', {'1': _hex('16120e')})
    p.mark('body', 'e', 4, 2, '''
.1..1.
.1111.
.1..1.
.1111.'''.strip('\n'), {'1': _hex('c2d6ea', 200)})
    return p


PROPS['mailbox'] = lambda: _box(False)
PROPS['mailbox_full'] = lambda: _box(True)

# ------------------------------------------------------------------ the bells of the lullaby: each with the sign of a layer
SIGNS = {
    'umbrella': '..##.|.####|#####|..#..|.##..', 'window': '#####|#.#.#|#####|#.#.#|#####', 'whale': '#...#|.#.#.|..#..|.###.|.###.', 'anchor': '..#..|.###.|..#..|#.#.#|.###.',
    'ear': '.###.|#...#|..#.#|...#.|.##..', 'note': '#####|##.##|#.#.#|#...#|#####', 'lid': '.....|#...#|.###.|#.#.#|.....'}


def _lullaby(i, name):
    """A hand bell without a hand: a mouth, a waist, a crown; a clapper in it; on its side the sign, let into the bronze and filled with pearl."""
    p = Prop(f'lullaby_{i}', size=64)
    p.box('mouth', (2, 2, 2), (14, 4, 14), BRONZE).box('waist', (3, 4, 3), (13, 11, 13), BRONZE, sides='n s w e u').box('shoulder', (4.5, 11, 4.5), (11.5, 13, 11.5), BRONZE, sides='n s w e u')
    p.box('crown', (6.5, 13, 6.5), (9.5, 15, 9.5), BRONZE, sides='n s w e u').box('ring', (7, 15, 7.5), (9, 17, 8.5), BRASS)
    p.box('clapper', (7, 0.5, 7), (9, 6, 9), DARK, sides='n s w e d')
    rows = SIGNS[name].split('|')
    for side in 'nswe':
        p.mark('waist', side, 2.5 if False else 3, 1, '\n'.join(r.replace('#', '1').replace('.', '.') for r in rows), {'1': _hex('f4eed8')})
    return p


for _i, _n in enumerate(SIGNS):
    PROPS[f'lullaby_{_i}'] = (lambda i, n: lambda: _lullaby(i, n))(_i, _n)


def _yoke(p):
    """What such a bell hangs in: a foot, two posts and a beam that is a little thicker in the middle, where the ring goes through it."""
    p.box('sole', (0, 0, 6), (16, 1, 10), WOOD)
    p.both('post', (0, 1, 7), (1.5, 17, 9), WOOD, sides='n s w e')
    p.box('beam', (0, 17, 7), (16, 19, 9), WOOD).box('knot', (6, 16.5, 6.5), (10, 19.5, 9.5), BRASS)
    p.both('shoe', (-0.3, 1, 6.5), (2, 3, 9.5), BRASS, sides='n s e w u')
    return p


PROPS['lullaby_yoke'] = lambda: _yoke(Prop('lullaby_yoke', size=64))


def _whole():
    """In one's pocket it hangs in its yoke and does not swing."""
    p = _lullaby(0, 'umbrella')
    p.name, p.size = 'lullaby_whole', 64
    return _yoke(p)


PROPS['lullaby_whole'] = _whole
