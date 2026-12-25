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
    """Iron as it comes out of sand: lumpy, dark; rust that has begun in the hollows and spread from there."""
    t = stone_tones(seed, cx=3.0, cy=3.0, shares=(6, 16, 32, 28, 13, 5), chips=3)
    img = paint(t, CAST)
    v = [[nz(x, y, seed + 60, 5, 5) * 0.75 + nz(x, y, seed + 61, 2, 2) * 0.25 for x in range(N)] for y in range(N)]
    flat = sorted(q for r in v for q in r)
    least = flat[int(len(flat) * (1.0 - rust))] if rust < 1 else -1
    for y in range(N):
        for x in range(N):
            if v[y][x] >= least:
                k = min(5, max(0, t[y][x] - 1 + (1 if v[y][x] > least + 0.10 else 0)))
                img.putpixel((x, y), OXIDE[k])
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
