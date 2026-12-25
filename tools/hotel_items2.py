"""What is found above the twentieth number, as it lies in a pocket. Read by hotel_items.py before it draws, in its names."""
SKETCHES['lift'] = '''
.xxxxxxx.
.x.x.x.x.
.x.xxx.x.
.x.x.x.x.
.x..x..x.
.x.xxx.x.
.x..x..x.
.xxxxxxx.
'''
MADE['hotel_plan_lift'] = plan('lift')

MINTY = tones('1c4a44', '2f7266', '4f9c8a', '86c6b2', 'bfe6d4', 'e6f8ee', 'ffffff')
@it
def mint():
    """One sweet in a twist of paper with a wine-red stripe, as it lies on a pillow."""
    img = draw({'p': P(PEARL, fade(0.6, 1.0, 1.0, 0.1), lo=5, hi=10, line=(1, 2, 3), apart=True), 'm': P(MINTY, ball(bounce=0.1), lo=3, hi=10, line=(0, 1, 2), apart=True)}, '''
................
................
................
.##.........##..
.#pp#.....#pp#..
.#ppp#####ppp#..
..#pp#mmm#pp#...
...##mmmmm##....
...#mmmmmmm#....
..##mmmmmmm##...
.#pp#mmmmm#pp#..
.#ppp#mmm#ppp#..
.#pp#.###.#pp#..
.##.........##..
................
................
''')
    for x, y, t in ((6, 6, 6), (7, 7, 7), (8, 8, 6), (9, 9, 5), (5, 9, 5), (6, 10, 5), (9, 6, 6), (10, 8, 5)):
        img.putpixel((x, y), tone(WINE, t))
    dots(img, MINTY, [(6, 8, 10), (5, 8, 10), (6, 9, 9.5)])
    return img

@it
def livery_cap():
    img = draw({'c': P(WINE, ball(bounce=0.05), lo=4, hi=8.5, line=(0, 1, 2)), 'g': P(GOLD, rod(0), lo=4, hi=9, line=(1, 2, 3)), 'b': P(WINE, sheet(), lo=3, hi=6, line=(0, 1, 2)), 'p': P(JET, fade(0.4, 1.0, 1.0, 0.1), lo=3, hi=9, line=(0, 1, 2), apart=True)}, '''
................
................
................
...##########...
..#cccccccccc#..
.#cccccccccccc#.
.#cccccccccccc#.
.#cccccccccccc#.
..############..
...#bbbbbbbb#...
...#gggggggg#...
...##########...
..#pppppppppp#..
...#pppppppp#...
....########....
................
''')
    dots(img, GOLD, [(7, 5, 10), (8, 5, 8), (7, 6, 8), (8, 6, 6), (6, 6, 7), (9, 6, 5), (7, 7, 6), (8, 7, 4)])
    return img

@it
def livery_coat():
    img = draw({'w': P(WINE, fade(0.7, 1.0, 1.0, 0.1), lo=4, hi=8.5, line=(0, 1, 2)), 'g': P(GOLD, rod(0), lo=4, hi=9, line=(1, 2, 3)), 'k': P(WINE, sheet(), lo=2, hi=5, line=(0, 1, 2)), 'b': P(tones('1f0f07', '38200f', '55351b', '78502c', '9c7244'), rod(0), lo=3, hi=7, line=(0, 1, 2))}, '''
................
....###..###....
..##www##www##..
.#ggwwwkkwwwgg#.
#gggwwwkkwwwggg#
#www#wwkkww#www#
#www#wwkkww#www#
#www#wwkkww#www#
#ggg#bbbbbb#ggg#
.##.#wwkkww#.##.
....#wwkkww#....
...#www##www#...
...#www##www#...
...#www..www#...
...#ggg..ggg#...
....###..###....
''')
    dots(img, GOLD, [(5, 5, 9), (10, 5, 7), (5, 7, 9), (10, 7, 7), (5, 10, 8), (10, 10, 6), (7, 8, 10), (8, 8, 8)])
    return img

COPPER_ = tones('2e120a', '5a2614', '8a4224', 'b8643a', 'da8e5e', 'f0b98c', 'fce2c4')
@it
def watering_can():
    img = draw({'c': P(COPPER_, ball(bounce=0.08), lo=3, hi=9, line=(0, 1, 2)), 'h': P(COPPER_, rod(0), lo=4, hi=8, line=(0, 1, 2), apart=True), 's': P(COPPER_, rod(1), lo=4, hi=9, line=(0, 1, 2), apart=True), 'r': P(GOLD, rod(0), lo=4, hi=9, line=(1, 2, 3), apart=True)}, '''
................
......####......
.....#hhhh#.....
##..#h#..#h#....
#r#.#h#..#h#....
#rr##h####h##...
#rrs#ccccccch#..
.##ss#cccccc#h#.
..#sscccccccc#h#
...#scccccccc#h#
....#cccccccc#h#
....#cccccccchh#
....#cccccccc##.
....#cccccccc#..
.....########...
................
''')
    dots(img, COPPER_, [(6, 8, 10), (6, 9, 9.5), (7, 8, 9)])
    return img

@it
def through_door():
    """A door that stands ajar, and through it the dark of another place with a lamp in it."""
    img = door_icon('through')()
    glow = {(6, 3): 'f8d890', (7, 3): '3a2a54', (6, 4): '2c1e44', (7, 4): '4a3868', (6, 5): '1c1230', (7, 5): '2c1e44', (6, 6): '140c24', (7, 6): '1c1230'}
    for y in range(1, 14):
        for x in range(4, 8):
            v = min(1.0, max(0.0, (7.5 - x) / 3.5))
            img.putpixel((x, y), blend((14, 8, 26, 255), (70, 48, 96, 255), max(0.0, 0.75 - abs(y - 6) * 0.13) * (1 - v * 0.6)))
    for x, y, c in ((5, 5, 'ffe9a8'), (5, 6, 'e8a850'), (6, 5, 'e8a850'), (4, 5, 'b07838'), (5, 4, 'e8a850'), (6, 9, 'cbb8ee'), (4, 11, 'a894d8'), (6, 2, 'cbb8ee')):
        img.putpixel((x, y), rgb(c))
    for y in range(1, 14):
        img.putpixel((8, y), tone(BRASS, 8.5 - y * 0.35))                                      # the edge of the leaf, lit from within
    dots(img, BRASS, [(10, 4, 9), (11, 4, 7), (10, 5, 6), (11, 5, 5)])
    return img
