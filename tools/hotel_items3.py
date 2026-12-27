"""What is found above the sixtieth number and won in the hundredth, as it lies in a pocket. Read by hotel_items.py before it draws, in its names."""

MIDNIGHT_ = tones('060817', '0d1230', '18204a', '263366', '3a4a86', '586aa8', '8a9ac8')

@it
def livery_trousers():
    """Midnight blue with a stripe of braid down the outside of either leg, and turned up at the foot."""
    img = draw({'t': P(MIDNIGHT_, fade(0.7, 1.0, 1.0, 0.1), lo=3, hi=8, line=(0, 1, 2)), 'b': P(JET, rod(0), lo=2, hi=6, line=(0, 1, 2)), 'g': P(GOLD, rod(90), lo=4, hi=9, line=(1, 2, 3)), 'u': P(MIDNIGHT_, rod(0), lo=5, hi=9, line=(0, 1, 2))}, '''
................
...##########...
...#bbbbbbbb#...
...##########...
...#gttttttg#...
...#gttttttg#...
..#ggtttttttg#..
..#gttt##tttg#..
..#gtt#..#ttg#..
..#gtt#..#ttg#..
..#gtt#..#ttg#..
..#gtt#..#ttg#..
..#gtt#..#ttg#..
..#uuu#..#uuu#..
..#####..#####..
................
''')
    dots(img, GOLD, [(7, 2, 10), (8, 2, 7)])
    for y in range(8, 13):                                                    # a crease in front
        img.putpixel((4, y), tone(MIDNIGHT_, 8.5 - (y - 8) * 0.4)); img.putpixel((10, y), tone(MIDNIGHT_, 7.5 - (y - 8) * 0.4))
    return img

@it
def livery_shoes():
    """A pair of black shoes in white spats, the one a little before the other, toes to the left."""
    one = {'j': P(JET, ball(bounce=0.1), lo=1, hi=8, line=(0, 0, 1)), 's': P(PEARL, fade(0.7, 1.0, 1.0, 0.1), lo=5, hi=10, line=(1, 2, 3)), 'w': P(tones('2a120a', '4a2412', '6e3a1e', '8e5630'), rod(0), lo=2, hi=5, line=(0, 1, 2))}
    shoe = draw(one, '''
................
................
................
................
................
................
................
.......#####....
.......#sss#....
.......#sss#....
...#####sss#....
..#jjjj#ssss#...
.#jjjjjjsssj#...
.#jjjjjjjjjj#...
.#wwwww##www#...
..#####..###....
''')
    dots(shoe, JET, [(4, 11, 10), (3, 12, 10), (5, 11, 9), (9, 9, 2), (9, 11, 2)])
    img = new()
    img.alpha_composite(shoe.crop((0, 7, 13, 16)), (3, 1)); img.alpha_composite(shoe.crop((0, 7, 13, 16)), (0, 7))
    return img

@it
def luggage_cart():
    """Brass on four wheels, a red carpet, an arch over it; two cases and a hatbox."""
    img = draw({'g': P(GOLD, rod(90), lo=4, hi=9, line=(1, 2, 3)), 'a': P(GOLD, rod(0), lo=5, hi=9, line=(1, 2, 3)), 'c': P(WINE, sheet(), lo=5, hi=8, line=(0, 1, 2)), 'l': P(LEATHER, fade(0.7, 1.0, 1.0, 0.1), lo=4, hi=8, line=(0, 1, 2), apart=True),
                'n': P(DYE['green'], fade(0.7, 1.0, 1.0, 0.1), lo=4, hi=8, line=(0, 1, 2), apart=True), 'h': P(DYE['pink'], ball(), lo=5, hi=9, line=(1, 2, 3), apart=True), 'w': P(JET, ball(), lo=2, hi=7, line=(0, 1, 2), apart=True)}, '''
......####......
...###aaaa###...
..#aaa####aaa#..
..#a##....##a#..
.#g#........#g#.
.#g#..####..#g#.
.#g#.#hhhh#.#g#.
.#g#.#hhhh#.#g#.
.#g#########ng#.
.#g#llllll#nng#.
.#g#llllll#nng#.
.#g#llllll#nng#.
.#aaaaaaaaaaaa#.
.##############.
..#ww#....#ww#..
...##......##...
''')
    for x in range(2, 14):
        img.putpixel((x, 12), tone(WINE, 6.5 if x % 2 else 4.5))
        img.putpixel((x, 13), tone(GOLD, 7.5 if x < 8 else 5.0))
    dots(img, GOLD, [(5, 10, 8), (8, 10, 6), (12, 10, 7)])
    for x in (6, 8):
        for y in (6, 7):
            img.putpixel((x, y), tone(DYE['magenta'], 6))
    return img

@it
def strange_key():
    """A key out of no metal of this house, and on its fob a number that is not one's own."""
    img = draw({'k': P(FELLOW, rod(-45), lo=4, hi=9, line=(1, 2, 3)), 'o': P(FELLOW, ball(), lo=4, hi=10, line=(1, 2, 3)), 'f': P(PEARL, fade(0.5, 1.0, 1.0, 0.1), lo=7, hi=10, line=(1, 2, 3)), 'r': P(BRASS, level(0.7), lo=4, hi=8, line=(1, 2, 3))}, '''
...####.........
..#oooo#........
.#oo##oo#.......
.#o#..#oo#......
.#oo##oo#k#.....
..#oooo##kk#....
...###r##kkk#...
....#rr#.#kkk#..
.######r#.#kkk#.
.#fffffff#.#kkk#
.#fffffff##k#kk#
.#fffffff##kk#k#
.#fffffff#.#kk#.
.#fffffff#..##..
.#########......
................
''')
    ink = tone(WINE, 4)
    for x0, digit in ((2, 'xx..x.xx..x.xx.'), (5, 'xxx..x.x..x..x.')):
        for k, ch in enumerate(digit):
            if ch == 'x':
                img.putpixel((x0 + k % 3, 9 + k // 3), ink)
    dots(img, FELLOW, [(3, 1, 10), (2, 3, 10)])
    return img

@it
def watch():
    """A gold watch on its chain: thirteen hours, and the hands on five to the last of them."""
    img = new()
    cx, cy = 6.0, 9.0
    for y in range(16):
        for x in range(16):
            d, lit = math.hypot(x - cx, y - cy), (cx - x + cy - y) / 8.0
            if d < 3.6:
                img.putpixel((x, y), tone(PAPER, 9.2 if y > 6 else 8.0))
            elif d < 5.3:
                img.putpixel((x, y), tone(GOLD, max(2.5, min(6.0, 4.4 + lit * 1.8))))
            elif d < 6.4:
                img.putpixel((x, y), tone(GOLD, 0.6 if lit < 0 else 1.2))
    for x, y, t in ((5, 2, 1.5), (6, 2, 5.0), (7, 2, 1.0), (4, 1, 1.5), (5, 1, 5.5), (7, 1, 4.0), (8, 1, 1.0), (5, 0, 1.5), (6, 0, 5.0), (7, 0, 1.0)):              # its crown and its ring
        img.putpixel((x, y), tone(GOLD, t))
    for k, (x, y) in enumerate(((9, 1), (10, 2), (11, 2), (12, 3), (13, 4), (13, 5), (14, 6), (14, 7), (14, 8), (13, 9), (13, 10), (14, 11), (14, 12))):          # link by link
        img.putpixel((x, y), tone(GOLD, 5.6 if k % 2 == 0 else 2.6))
    ink = tone(JET, 1.5)
    for x, y in ((6, 9), (6, 8), (5, 7), (5, 8), (7, 9)):
        img.putpixel((x, y), ink)
    img.putpixel((6, 6), tone(WINE, 5)); img.putpixel((3, 9), tone(PAPER, 3.5)); img.putpixel((9, 9), tone(PAPER, 3.5)); img.putpixel((6, 12), tone(PAPER, 3.5))
    img.putpixel((8, 11), tone(PAPER, 5.5)); img.putpixel((4, 11), tone(PAPER, 5.5)); img.putpixel((8, 7), tone(PAPER, 5.5))
    return img

@it
def cane():
    """A cane somebody has left in the stand by the door: black wood with a crook to it, a ring of silver, a silver foot."""
    wood = tones('0c0608', '1e0f10', '361c1a', '553028', '7a4a3a', 'a8735a')
    img = draw({'w': P(wood, rod(-45), lo=2, hi=8, line=(0, 1, 2)), 's': P(SILVER, rod(-45), lo=4, hi=10, line=(1, 2, 3)), 'f': P(SILVER, rod(-45), lo=4, hi=9, line=(1, 2, 3))}, '''
.........####...
........#wwww#..
.......#ww##ww#.
.......#w#..#ww#
........#...#ww#
...........#ww#.
..........#sw#..
.........#sss#..
........#ws#....
.......#ww#.....
......#ww#......
.....#ww#.......
....#ww#........
...#ff#.........
..#ff#..........
...##...........
''')
    dots(img, wood, [(10, 1, 9), (11, 1, 8.5)])
    return img
