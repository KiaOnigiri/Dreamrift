# The ground of the fourth and the fifth layer, the iron of the anchors, the thin chain, the things that come from down there. Run from deep_tex.py, whose hand and helpers it has.
SILVER = tones('55616e', '6a7784', '808d99', '96a3ae', 'acb8c1', 'c6d0d6', 'e2e8ea', n=8)
BLACK = tones('040508', '07080c', '0b0d12', '101319', '161a21', '1f252e', n=7)
CAST = tones('191c24', '252a34', '333a46', '434b58', '555f6b', '6b7680', '8b959c', n=8)
OXIDE = tones('3c2019', '532c21', '6d3c2b', '8a5038', 'a56a48', 'c08a60', n=7)
LINKS = tones('1a2230', '2c3848', '455464', '667684', '8c9aa6', 'b8c2ca', 'e6ecee', n=7)


@block()
def silver_silt():
    # flakes that have come off the chains, and a grain here and there that gives the light back
    img = ripples(29, SILVER, (4, 12, 27, 32, 18, 7))
    put(img, CAST, [(4, 3, 2), (5, 3, 3), (11, 12, 2), (12, 12, 3)])
    return put(img, SILVER, [(8, 6, 7), (1, 10, 7), (13, 1, 7)])



@block()
def black_silt():
    # as level as a table, and it takes the light in: the ripples are hardly there
    img = ripples(37, BLACK, (10, 22, 33, 24, 9, 2), bend=0.6)
    return put(img, BLACK, [(5, 9, 5), (12, 3, 5)])


def _cast(seed, rust):
    """Iron as it comes out of sand: lumpy, dark; rust that has begun in the hollows and spread from there, blot by blot."""
    t = [[min(5, max(1, q)) for q in r] for r in stone_tones(seed, cx=4.0, cy=2.5, shares=(8, 24, 38, 22, 8), chips=2)]
    img = paint(t, CAST)
    v = [[nz(x // 2 * 2, y // 2 * 2, seed + 60, 6, 6) for x in range(N)] for y in range(N)]
    flat = sorted(q for r in v for q in r)
    least = flat[int(len(flat) * (1.0 - rust))] if rust < 1 else -1
    for y in range(N):
        for x in range(N):
            if v[y][x] >= least:
                edge = v[(y - 1) % N][x] < least or v[y][(x - 1) % N] < least
                img.putpixel((x, y), OXIDE[4 if edge else 2 if t[y][x] < 3 else 3])
    return img


@block('anchor_iron', 'anchor_iron_1', 'anchor_iron_2')
def anchor_iron():
    return _cast(71, 0.07), _cast(83, 0.24), _cast(97, 0.52)


@block()
def tether():
    """Three blocks of thin chain on one sheet, once from the front and once from the side; to the right of them a shackle that has come open."""
    img = blank(48, 48)
    ring = ('453', '4.2', '5.2', '4.2', '321', '.4.', '.5.', '.3.')
    for y in range(48):
        for k, off in ((0, 0), (3, 4)):
            for x, c in enumerate(ring[(y + off) % 8]):
                if c != '.':
                    img.putpixel((k + x, y), LINKS[int(c)])
    for y, row in enumerate('''
..454....
.4...3...
4.....2..
5.....2..
4........
4........
5.....3..
44...32..
.333222..
...4.....
...5.....
...3.....'''.strip('\n').split('\n')):
        for x, c in enumerate(row):
            if c != '.':
                img.putpixel((8 + x, y), LINKS[int(c)])
    return img


# ------------------------------------------------------------------ in one's pockets
@item
def shackle():
    return draw({'i': P(LEAD, ball(), lo=2, hi=6, line=(0, 1, 2)), 'b': P(BRASS, ball(), lo=2, hi=7, line=(0, 1, 2))}, '''
................
.....######.....
....#iiiiii#....
...#iiiiiiii#...
..#iii####iii#..
..#ii#....#ii#..
..#ii#....#ii#..
..#ii#....#ii#..
..#ii#....#ii#..
..#ii#....#ii#..
.##ii######ii##.
#bbiibbbbbbiibb#
#bbiibbbbbbiibb#
.##ii######ii##.
...##......##...
................''')


def _harpoon_item():
    return draw({'s': P(LEAD, rod(45), lo=5, hi=12, line=(0, 1, 2)), 'w': P(tones('3c2a1c', '5e4430', '836246', 'a88462', 'cba985', 'e6cfae'), rod(45), lo=2, hi=9, line=(0, 1, 2)), 'b': P(BRASS, ball(), lo=2, hi=7, line=(0, 1, 2)), 'r': P(CRIMSON, sheet(0.4), lo=3, hi=8, line=(0, 1, 2)),
                 'l': P(IVORY, sheet(0.3), lo=2, hi=8, line=(1, 2, 3))}, '''
............###.
...........#sss#
.........##ssss#
........#s#sss#.
........#ssss#..
.........#sss##.
........##bs#ss#
.......#wbb##s#.
......#ww##..#..
.....#ww#..##...
....#rw#.##ll##.
...#rr#.#l####l#
..#ww#..#l#..#l#
.#ww#...#l####l#
#bb#.....##ll##.
.##........##...''')


MADE['harpoon_item'] = (_harpoon_item, ('harpoon',), 'item')


def _tether_item():
    return draw({'i': P(LEAD, sheet(0.45), lo=4, hi=10, line=(0, 1, 2)), 'j': P(LEAD, rod(90), lo=3, hi=8, line=(0, 1, 2))}, '''
......###.......
.....#iii#......
.....#i#i#......
.....#i#i#......
.....#iji#......
......#j#.......
.....#iji#......
.....#i#i#......
.....#i#i#......
.....#iji#......
......#j#.......
.....#iji#......
.....#i#i#......
.....#i#i#......
.....#iii#......
......###.......''')


MADE['tether_item'] = (_tether_item, ('tether',), 'item')                       # (a block has the same name)


# ================================================================ the Silence
from px import rgb

BULB = tones('5a3c14', '9a6c24', 'd8a840', 'f8dc84', 'fff6cc', 'ffffff')
DUSKHIDE = tones('07080c', '12141c', '20242e', '343a46', '4e5662', '6e7680')
BLACKGLASS = tones('04050a', '0a0d16', '131a28', '20293a', '34425a')


@item
def lure():
    """The light an Angler holds out, torn off with a piece of its rod: a bulb with something in it like a curled-up wire."""
    img = draw({'b': P(BULB, ball(bounce=0.3), lo=3, hi=9, line=(1, 2, 3)), 'r': P(DUSKHIDE, rod(60), lo=3, hi=9, line=(0, 1, 2)), 'c': P(DUSKHIDE, sheet(0.7), lo=4, hi=9, line=(0, 1, 2))}, '''
................
...........###..
.........##rrr#.
........#rrr##..
.......#rr##....
.......#r#......
......#ccc#.....
.....##ccc##....
....#bbbbbbb#...
...#bbbbbbbbb#..
...#bbbbbbbbb#..
...#bbbbbbbbb#..
...#bbbbbbbbb#..
....#bbbbbbb#...
.....#bbbbb#....
......#####.....''')
    for x, y in ((6, 10), (7, 9), (8, 9), (9, 10), (9, 11), (8, 12), (7, 12), (7, 11)):
        img.putpixel((x, y), rgb('b8701c') if (x + y) % 2 else rgb('8a4a10'))
    img.putpixel((5, 9), rgb('ffffff')); img.putpixel((5, 10), rgb('fffbe8'))
    return img


@item
def silence_bottle():
    """A bottle filled where there is nothing: it is black inside, and looks as if it had been cut out of whatever is behind it; a cork; one mote that does not fall."""
    img = draw({'g': P(tones('3a5a68', '6a909c', '9cc0c6', 'd2ecec', 'ffffff'), ball(), lo=2, hi=8, line=(1, 2, 3)), 'n': P(BLACKGLASS, ball(), lo=1, hi=6, line=(0, 1, 2)), 'k': P(tones('4a3018', '7a5630', 'a8804e', 'd0ac74'), rod(90), lo=2, hi=7, line=(0, 1, 2))}, '''
......####......
......#kk#......
......#kk#......
.....##kk##.....
.....#gggg#.....
......#gg#......
......#gg#......
.....#gnng#.....
....#gnnnng#....
...#gnnnnnng#...
..#gnnnnnnnng#..
..#gnnnnnnnng#..
..#gnnnnnnnng#..
..#gnnnnnnnng#..
...#ggggggggg...
....########....''')
    for x, y, c in ((4, 9, 'eefafa'), (4, 10, 'c4e0e4'), (9, 10, 'ffffff'), (9, 11, '9cb8d0'), (6, 12, '1e2c42'), (12, 14, None)):
        img.putpixel((x, y), rgb(c) if c else rgb('3a5a68'))
    return img


@item
def sounder():
    """A brass box one holds to the wall: a round window with a ring that runs outwards in it, a dot where somebody is, and a horn to call into."""
    img = draw({'b': P(BRASS, ball(), lo=2, hi=9, line=(0, 1, 2)), 'h': P(BRASS, rod(45), lo=3, hi=9, line=(0, 1, 2)), 's': P(tones('06181c', '0c2a30', '124048', '1c5a60', '2a7a7c'), ball(bounce=0.4), lo=0, hi=5, line=(0, 1, 2)), 'w': P(tones('3c2a1c', '5e4430', '836246', 'a88462'), rod(90), lo=2, hi=7, line=(0, 1, 2))}, '''
...........####.
..........#hhhh#
.........#hhhh#.
....#####bhhh#..
...#bbbbbbbh#...
..#bb####bbb#...
.#bb#ssss#bb#...
.#b#ssssss#b#...
.#b#ssssss#b#...
.#b#ssssss#b#...
.#bb#ssss#bb#...
..#bb####bb#....
...#bbbbbb#.....
....##ww##......
....#wwww#......
.....####.......''')
    for x, y, c in ((5, 7, '3fb0a4'), (6, 6, '3fb0a4'), (7, 6, '3fb0a4'), (8, 7, '3fb0a4'), (8, 8, '2f8a86'), (5, 9, '2f8a86'), (7, 8, 'eafff4'), (6, 9, 'ffb45a')):
        img.putpixel((x, y), rgb(c))
    return img


@item
def goldfish_bowl():
    img = draw({'g': P(tones('4a7a84', '86b4b8', 'bcdcda', 'e8f8f4', 'ffffff'), ball(), lo=1, hi=7, line=(1, 2, 3)), 'w': P(tones('1e6a74', '2f8c90', '4eaaa6', '7ccabc'), ball(bounce=0.3), lo=1, hi=6, line=(1, 2, 3)), 's': P(tones('4e6470', '86a0a2', 'bcd0c8'), sheet(0.6), lo=2, hi=6, line=(1, 2, 3))}, '''
................
....########....
....#gggggg#....
...##......##...
..#g........g#..
.#gwwwwwwwwwwg#.
.#gwwwwwwwwwwg#.
.#gwwwwwwwwwwg#.
.#gwwwwwwwwwwg#.
.#gwwwwwwwwwwg#.
.#gwwwwwwwwwwg#.
..#gwwwwwwwwg#..
..#gssssssssg#..
...#gggggggg#...
....########....
................''')
    f = {'o': rgb('f28a2c'), 'd': rgb('c4501a'), 'y': rgb('ffc45c'), 'e': rgb('1a1018'), 'w': rgb('fff0c8')}
    for y, row in enumerate(('....dd....', '.d.oooo...', '.ddooeoo..', '.yyoooow..', '.d..yy....')):
        for x, c in enumerate(row):
            if c in f:
                img.putpixel((3 + x, 6 + y), f[c])
    img.putpixel((3, 6), rgb('ffffff')); img.putpixel((3, 7), rgb('d8f4f0')); img.putpixel((9, 12), rgb('faf6fc'))
    for x in range(4, 12):
        img.putpixel((x, 5), rgb('bfeee4') if x % 3 else rgb('eafff8'))
    return img
