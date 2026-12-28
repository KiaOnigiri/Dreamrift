"""The third pass over what is small and what is far: signs of effects, motes, the little things of the plane, the moon and the islands of its sky,
the pictures on the screens and the pages of the book. Run after the older tex*.py, tex8.py and tex12.py: python3 tools/tex13.py [names]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from tone import M, Part as P, draw, blend, at, step, tones, ball, rod, sheet, level, facets, fade, glow, both, puff
from skin import Skin, _hash, _smooth, cloth, soft
from stuff import B, CLEAR, nz, ranked, even, tidy, paint, ramp_of, planks_tones, bark_tones, stamp
from tex12 import digits, put, blank, over, ring, TEX

MADE = {}


def made(path):
    def deco(f):
        MADE[path] = f
        return f
    return deco


def put_white(img, pts):
    for p in pts:
        img.putpixel(p, (255, 255, 255, 255))
    return img


def old(path):
    return Image.open(os.path.join(TEX, path + '.png')).convert('RGBA')


# ------------------------------------------------------------------ signs of effects, 18 by 18
def eye(white, iris, pupil=None, lid=None, cover=0, line=(0, 1, 2)):
    """An open eye. lid: a ramp for the lid; cover: how many rows of the eye it hides."""
    rows = """
..................
..................
..................
..................
..................
......######......
...###wwwwww###...
.##wwwwwwwwwwww##.
#wwwwwwwwwwwwwwww#
#wwwwwwwwwwwwwwww#
.##wwwwwwwwwwww##.
...###wwwwww###...
......######......
..................
..................
..................
..................
..................
"""
    img = draw({'w': P(white, lambda x, y, b: 0.95 - abs(x - 8.5) / 9 * 0.40 - (y - 6) * 0.06 - (0.26 if y == 6 else 0), lo=4, hi=8, line=line)}, rows)
    r = ramp_of(iris)
    for y in range(18):
        for x in range(18):
            d = math.hypot(x - 8.5, y - 8.5)
            if d < 2.95 and img.getpixel((x, y))[3]:
                t = 5.2 - ((x - 8.5) + (y - 8.5)) * 0.42 - (1.6 if d > 2.2 else 0)
                img.putpixel((x, y), r[max(0, min(len(r) - 1, int(t + 0.5)))])
    for x, y in ((8, 8), (9, 8), (8, 9), (9, 9)):
        img.putpixel((x, y), pupil or M['dusk'][0])
    img.putpixel((7, 7), rgb('ffffff'))
    if lid:
        l = ramp_of(lid)
        for y in range(5, 5 + cover):
            for x in range(18):
                if img.getpixel((x, y))[3]:
                    edge = y == 4 + cover
                    t = 5.4 - (y - 5) * 0.8 - (x - 8.5) * 0.12
                    img.putpixel((x, y), l[1 if edge else max(1, min(len(l) - 1, int(t + 0.5)))])
    return img


@made('mob_effect/dream_sight')
def dream_sight():
    img = eye('lilac', 'violet', M['gold'][8])
    put(img, M['gold'], [(8, 7, 6), (9, 10, 5), (7, 8, 6), (10, 9, 5)])
    return put(img, M['violet'], [(4, 14, 5), (5, 15, 4), (8, 14, 6), (8, 15, 5), (13, 14, 5), (12, 15, 4)])


@made('mob_effect/lucidity')
def lucidity():
    img = eye('paper', 'gold', line=(1, 2, 3))
    g = M['gold']
    rays = [(8, 0, 7), (8, 1, 6), (4, 1, 6), (5, 2, 5), (12, 1, 6), (11, 2, 5), (1, 3, 5), (2, 4, 4), (15, 3, 5), (14, 4, 4), (8, 15, 5), (8, 16, 6), (4, 15, 5), (5, 14, 4), (12, 15, 5), (11, 14, 4), (2, 13, 4), (15, 13, 4)]
    return put(img, g, rays)


@made('mob_effect/drowsiness')
def drowsiness():
    img = eye('cloud', 'wax', lid='violet', cover=4)
    put(img, M['violet'], [(2, 12, 2), (4, 13, 3), (7, 14, 3), (10, 14, 2), (13, 13, 2), (15, 12, 1)])
    return put(img, M['gold'], [(14, 15, 7), (13, 15, 5), (15, 15, 5), (14, 14, 6), (14, 16, 4)])


@made('mob_effect/deep_sleep')
def deep_sleep():
    img = draw({'v': P('violet', puff(5), lo=0, hi=5)}, """
..................
..................
..................
..................
..................
.....########.....
...##vvvvvvvv##...
..#vvvvvvvvvvvv#..
.#vvvvvvvvvvvvvv#.
.#vvvvvvvvvvvvvv#.
.#vvvvvvvvvvvvvv#.
..#vvvvvvvvvvvv#..
...##vvvvvvvv##...
.....########.....
..................
..................
..................
..................
""")
    v = M['violet']
    for x in range(2, 16):                                                    # the lids shut, and lashes under them
        y = 9 + int(round((1 - ((x - 8.5) / 7) ** 2) * 1.6))
        img.putpixel((x, y), v[0])
        if y + 1 < 13:
            img.putpixel((x, y + 1), v[4 if x < 9 else 3])
    put(img, v, [(5, 14, 2), (4, 15, 3), (8, 14, 2), (8, 15, 3), (12, 14, 2), (13, 15, 2)])
    w = M['wax']
    return put(img, w, [(12, 0, 7), (13, 0, 7), (14, 0, 6), (14, 1, 5), (13, 2, 6), (12, 3, 5), (13, 3, 6), (14, 3, 5), (9, 2, 5), (10, 2, 5), (10, 3, 4), (9, 4, 4), (10, 4, 4)])


@made('mob_effect/bad_dream')
def bad_dream():
    img = draw({'r': P('red', ball(), lo=0, hi=5, line=(0, 0, 0))}, """
..................
.....########.....
...##rrrrrrrr##...
..#rrrrrrrrrrrr#..
.#rrrrrrrrrrrrrr#.
.#rrrrrrrrrrrrrr#.
#rrrrrrrrrrrrrrrr#
#rrrrrrrrrrrrrrrr#
#rrrrrrrrrrrrrrrr#
#rrrrrrrrrrrrrrrr#
#rrrrrrrrrrrrrrrr#
.#rrrrrrrrrrrrrr#.
.#rrrrrrrrrrrrrr#.
..#rrrrrrrrrrrr#..
...##rrrrrrrr##...
.....########.....
..................
..................
""")
    d, e = M['dusk'], M['ember']
    for x, y in ((4, 6), (5, 6), (3, 7), (4, 7), (5, 7), (6, 7), (4, 8), (5, 8), (6, 8), (13, 6), (12, 6), (14, 7), (13, 7), (12, 7), (11, 7), (13, 8), (12, 8), (11, 8)):
        img.putpixel((x, y), M['red'][0])
    put(img, e, [(4, 7, 5), (5, 7, 7), (5, 8, 5), (13, 7, 5), (12, 7, 7), (12, 8, 5)])
    for x, y in ((9, 2), (9, 3), (8, 4), (8, 5), (9, 6), (9, 9), (8, 10), (9, 11), (9, 12), (8, 13)):          # it is cracked through
        img.putpixel((x, y), M['red'][0])
        img.putpixel((x + 1, y), M['red'][5 if y < 8 else 3])
    return img


@made('mob_effect/fearless')
def fearless():
    img = draw({'c': P('copper', lambda x, y, b: 0.68 - (x - 8.5) * 0.065 - (y - 8) * 0.03, lo=2, hi=7)}, """
..................
...############...
...#cccccccccc#...
...#cccccccccc#...
...#cccccccccc#...
...#cccccccccc#...
...#cccccccccc#...
...#cccccccccc#...
...#cccccccccc#...
...#cccccccccc#...
....#cccccccc#....
....#cccccccc#....
.....#cccccc#.....
......#cccc#......
.......#cc#.......
........##........
..................
..................
""")
    return put(img, M['gold'], [(8, 4, 6), (9, 4, 7), (7, 5, 7), (8, 5, 6), (6, 6, 7), (7, 6, 6), (6, 7, 7), (7, 7, 5), (6, 8, 6), (7, 8, 5), (7, 9, 5), (8, 9, 4), (8, 10, 4), (9, 10, 5), (10, 9, 4), (10, 5, 5)])


@made('mob_effect/inspiration')
def inspiration():
    return digits(('wax', {}), """
........4.........
........5.........
........6.........
.4.....465.....4..
..5....575....5...
...6...586...5....
......57875.......
....55688876554...
4556788888888765 4
....45688876544...
......47875.......
...5...476...5....
..5....465....4...
.4......5......4..
........5.........
........4.........
..................
..................
""".replace('65 4', '6554'))


@made('mob_effect/inversion')
def inversion():
    img = draw({'g': P('leaf', rod(0), lo=2, hi=6), 'd': P('wood', rod(0), lo=1, hi=5), 'a': P('wax', lambda x, y, b: 0.75 - (x - 8.5) * 0.09 - (y - 7) * 0.05, lo=2, hi=7)}, """
.################.
.#dddddddddddddd#.
.#dddddddddddddd#.
.#gggggggggggggg#.
.################.
........##........
.......#aa#.......
......#aaaa#......
.....#aaaaaa#.....
....#aaaaaaaa#....
....###aaaa###....
......#aaaa#......
......#aaaa#......
......#aaaa#......
......#aaaa#......
......#aaaa#......
.......####.......
..................
""")
    return put(img, M['wood'], [(4, 1, 2), (8, 2, 2), (12, 1, 2), (14, 2, 5), (6, 1, 5)])


@made('mob_effect/quiet_step')
def quiet_step():
    img = draw({'f': P('cloud', rod(-60), lo=3, hi=8, line=(0, 1, 2))}, """
...........###....
..........#fff#...
.........#ffff#...
........#fffff#...
.......#ffffff#...
......#ffffff#....
......#ffffff#....
.....#ffffff#.....
.....#fffff#......
....#fffff#.......
....#ffff#........
...#ffff#.........
...#fff#..........
..#ff##...........
..#f#.............
.#f#..............
.##...............
..................
""")
    put(img, M['pale'], [(12, 2, 2), (11, 3, 2), (11, 4, 2), (10, 5, 2), (9, 6, 2), (9, 7, 2), (8, 8, 2), (7, 9, 2), (6, 10, 2), (6, 11, 2), (5, 12, 2), (4, 13, 2)])           # the quill
    return put(img, M['pale'], [(8, 15, 5), (9, 15, 4), (12, 13, 5), (13, 13, 4), (15, 16, 4), (16, 16, 3), (12, 16, 3)])


@made('mob_effect/rested')
def rested():
    img = draw({'s': P('gold', lambda x, y, b: 0.92 - math.hypot(x - 7.5, y - 7.5) * 0.11, lo=3, hi=8), 'h': P('copper', both(rod(0), sheet(0.4)), lo=1, hi=6)}, """
..................
..................
..................
..................
.....########.....
....#ssssssss#....
...#ssssssssss#...
...#ssssssssss#...
...#ssssssssss#...
...#ssssssssss#...
.################.
#hhhhhhhhhhhhhhhh#
#hhhhhhhhhhhhhhhh#
.################.
..................
..................
..................
..................
""")
    return put(img, M['gold'], [(8, 0, 7), (8, 1, 6), (3, 1, 6), (4, 2, 5), (14, 1, 5), (13, 2, 5), (0, 5, 5), (1, 6, 4), (17, 5, 4), (16, 6, 4), (8, 2, 5)])


@made('mob_effect/sleep')
def sleep():
    img = draw({'m': P('gold', lambda x, y, b: 0.95 - (x - 2) * 0.05 - (y - 4) * 0.045, lo=3, hi=8)}, """
..................
......###.........
....##mm#.........
...#mmm#..........
..#mmm#...........
..#mmm#...........
.#mmmm#...........
.#mmmm#...........
.#mmmm#...........
.#mmmmm#..........
.#mmmmmm#.....##..
..#mmmmmm######m#.
..#mmmmmmmmmmmm#..
...#mmmmmmmmmm#...
....##mmmmmm##....
......######......
..................
..................
""")
    v = M['violet']
    z = """
44443
...43
..43.
.43..
44333
"""
    for j, row in enumerate(z.strip('\n').split('\n')):
        for i, ch in enumerate(row):
            if ch != '.':
                img.putpixel((12 + i, 0 + j), v[int(ch) + 2])
    return put(img, v, [(9, 5, 5), (10, 5, 5), (11, 5, 4), (11, 6, 4), (10, 7, 4), (9, 8, 4), (10, 8, 4), (11, 8, 3)])


@made('mob_effect/sleepwalking')
def sleepwalking():
    img = draw({'h': P('wax', ball(), lo=2, hi=8), 'b': P('wax', rod(90), lo=2, hi=7), 'a': P('wax', rod(0), lo=2, hi=7), 'l': P('blue', rod(90), lo=1, hi=5, apart=True)}, """
......####........
.....#hhhh#.......
.....#hhhh#.......
.....#hhhh#.......
......####........
.....#bbb######...
.....#bbbaaaaaa#..
.....#bbbaaaaaa#..
.....#bbb######...
.....#bbb#........
.....#bbb#........
.....#####........
....#ll#ll#.......
...#ll#.#ll#......
..#ll#...#ll#.....
..#ll#....#ll#....
.#lll#....#lll#...
..###......###....
""")
    return put(img, M['dusk'], [(8, 2, 1), (9, 2, 2)])


@made('mob_effect/vigor')
def vigor():
    img = draw({'s': P('gold', ball(), lo=4, hi=8)}, """
..................
..................
..................
..................
......######......
.....#ssssss#.....
....#ssssssss#....
....#ssssssss#....
....#ssssssss#....
....#ssssssss#....
....#ssssssss#....
....#ssssssss#....
.....#ssssss#.....
......######......
..................
..................
..................
..................
""")
    g = M['gold']
    rays = [(8, 0, 6), (9, 0, 5), (8, 1, 7), (9, 1, 6), (8, 2, 6), (9, 2, 5), (8, 15, 5), (9, 15, 4), (8, 16, 5), (9, 16, 3), (0, 8, 6), (1, 8, 7), (2, 8, 6), (0, 9, 4), (1, 9, 5), (2, 9, 5), (15, 8, 5), (16, 8, 6), (17, 8, 5),
            (15, 9, 4), (16, 9, 4), (17, 9, 3), (2, 2, 5), (3, 3, 6), (4, 4, 5), (15, 2, 4), (14, 3, 5), (13, 4, 4), (2, 15, 4), (3, 14, 5), (4, 13, 4), (15, 15, 3), (14, 14, 4), (13, 13, 3)]
    return put(img, g, rays)


@made('mob_effect/weariness')
def weariness():
    img = draw({'f': P('stone', ball(), lo=2, hi=7)}, """
..................
.....########.....
...##ffffffff##...
..#ffffffffffff#..
.#ffffffffffffff#.
.#ffffffffffffff#.
#ffffffffffffffff#
#ffffffffffffffff#
#ffffffffffffffff#
#ffffffffffffffff#
#ffffffffffffffff#
.#ffffffffffffff#.
.#ffffffffffffff#.
..#ffffffffffff#..
...##ffffffff##...
.....########.....
..................
..................
""")
    s = M['stone']
    for x, y, t in ((4, 7, 0), (5, 7, 0), (6, 7, 0), (7, 7, 1), (10, 7, 1), (11, 7, 0), (12, 7, 0), (13, 7, 0), (4, 8, 2), (5, 9, 2), (6, 9, 2), (11, 9, 1), (12, 9, 1), (13, 8, 1), (6, 12, 0), (7, 12, 0), (8, 12, 0),
                    (9, 12, 0), (10, 12, 0), (11, 12, 0), (5, 13, 1), (12, 13, 0), (4, 5, 6), (5, 4, 6), (12, 4, 3), (13, 5, 3)):
        img.putpixel((x, y), s[t])
    return img


# ------------------------------------------------------------------ motes, 8 by 8
def specks(name, ramp, *ways):
    """A speck of dust as it ages, from the largest it is to its last pixel: whole pixels in three tones of one colour, and nothing half there."""
    r = ramp_of(ramp)
    for k, way in enumerate(ways):
        def paint_it(rows=way.split()):
            img = blank(8, 8)
            for y, row in enumerate(rows):
                for x, ch in enumerate(row):
                    if ch != '.':
                        img.putpixel((x, y), r[int(ch)])
            return img
        MADE['particle/%s_%d' % (name, k)] = paint_it


# a spark that opens into four points and shuts again
specks('dream_dust', 'gold', """
........
...4....
...6....
.46764..
...6....
...4....""", """
........
........
...6....
..476...
...4....""", """
........
........
...7....
..54....""", """
........
........
........
...6....""")
# a flake of something burnt
specks('nightmare_dust', 'red', """
........
...3....
..344...
..2432..
.1.22...
...1....""", """
........
........
...34...
..232...
...1....""", """
........
........
...3....
...21...""", """
........
........
........
...2....""")
# a few grains of the dark, that keep together
specks('night_dust', 'violet', """
........
....4...
..45....
..4653..
...43.3.
..3.....""", """
........
........
...5....
..464...
....3...""", """
........
........
...5....
....3...""", """
........
........
........
...4....""")


def zzz(k):
    v = M['violet']
    rows = (["777766", "...766", "..765.", ".765..", "766655"], ["66665", "..655", ".654.", "65544"], ["5554", ".54.", "5443"])[k]
    img = blank(8, 8)
    ox, oy = ((1, 1), (2, 2), (2, 2))[k]
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch != '.':
                img.putpixel((ox + i, oy + j), v[int(ch)])
                if oy + j + 1 < 8 and (j + 1 >= len(rows) or rows[j + 1][i] == '.'):
                    q = v[1]
                    img.putpixel((ox + i, oy + j + 1), (q[0], q[1], q[2], 120))
    return img


for _k in range(3):
    MADE['particle/zzz_%d' % _k] = (lambda k: lambda: zzz(k))(_k)


def sand_cloud(k):
    """A puff of sand that thins out: the grains nearer the middle go last."""
    a = old('particle/sand_cloud_%d' % k)
    img = blank(8, 8)
    s = M['sand']
    for y in range(8):
        for x in range(8):
            c = a.getpixel((x, y))
            if c[3]:
                t = 5.6 - (x - 3.5) * 0.32 - (y - 3.5) * 0.42 + (_hash(x, y, 7 + k) - 0.5) * 2.0
                q = s[max(2, min(8, int(t + 0.5)))]
                img.putpixel((x, y), (q[0], q[1], q[2], c[3]))
    return img


for _k in range(4):
    MADE['particle/sand_cloud_%d' % _k] = (lambda k: lambda: sand_cloud(k))(_k)


# ------------------------------------------------------------------ small things of the plane
@made('entity/dream_bobber')
def dream_bobber():
    img = draw({'t': P('gold', ball(7.5, 6.5, 6, 6.5), lo=3, hi=8), 'b': P('gold', ball(7.5, 5.5, 6, 7), lo=1, hi=5), 'w': P('wax', rod(90), lo=2, hi=7)}, '''
................
......####......
.....#tttt#.....
....#tttttt#....
...#tttttttt#...
...#tttttttt#...
...##########...
...#wwwwwwww#...
...##########...
...#bbbbbbbb#...
....#bbbbbb#....
.....#bbbb#.....
......####......
.......##.......
.......##.......
................
''')
    return put(img, M['gold'], [(5, 4, 8), (6, 3, 8), (7, 14, 6), (8, 14, 4)])


@made('entity/omen')
def omen():
    # an eye that hangs over what is to come, a beam of gold above and below it
    a = old('entity/omen')
    img = blank(16, 32)
    g, v, l = M['gold'], M['violet'], M['lilac']
    for y in range(32):
        for x in range(16):
            c = a.getpixel((x, y))
            if not c[3]:
                continue
            if c[3] < 100:                                                    # the faint threads that cross the beam
                q = v[5 if (x + y) % 3 else 6]
                img.putpixel((x, y), (q[0], q[1], q[2], c[3]))
            elif c[3] < 255:
                k = min(y, 31 - y)
                q = g[max(4, min(8, 5 + k // 4 - (x == 8)))]
                img.putpixel((x, y), (q[0], q[1], q[2], c[3]))
            elif c[:3] == (0x1e, 0x16, 0x40):
                img.putpixel((x, y), M['dusk'][0 if y < 16 else 1])
            elif c[:3] == (0xb9, 0xa2, 0xe8):
                img.putpixel((x, y), v[5 if y < 16 else 3])
            else:
                t = 8.4 - abs(x - 7.5) * 0.24 - max(0, y - 14) * 0.24
                img.putpixel((x, y), g[max(5, min(8, int(t + 0.5)))])
    for x, y, t in ((6, 14, 6), (9, 14, 5), (5, 15, 5), (10, 15, 4), (5, 16, 5), (10, 16, 4), (6, 17, 4), (9, 17, 3)):      # the iris
        img.putpixel((x, y), v[t])
    img.putpixel((7, 14), rgb('ffffff'))
    return img


@made('entity/companion_collar')
def companion_collar():
    """The collars of the companions (client/model/CollarModel.java): a thread twisted out of two, light above and dark below, as onirite shines, and one bead of gold for all of them. Of a ring only
    the thread itself is painted, and there is nothing in the middle. On the right below, the thread of a firefly, who is a picture."""
    img = blank(128, 64)
    thread = [rgb(c) for c in ('1fa29b', '2ec1af', '5cddc1', '9ef4d5', 'f8fff0')]
    gold = [rgb(c) for c in ('c98117', 'e09e21', 'f2be3a', 'fce069', 'fffde4')]

    def faces(u, v, w, h, d):
        return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + d + w + d, v + d, w, h)}

    def ring(u, v, w, h, d, through):
        """through: the two faces one looks through."""
        lit = {'top': 2, 'front': 2, 'right': 2, 'left': 1, 'back': 1, 'bottom': 1}
        for f, (x, y, fw, fh) in faces(u, v, w, h, d).items():
            for j in range(fh):
                for i in range(fw):
                    if f in through and through[f] <= i < fw - through[f] and through[f] <= j < fh - through[f]:
                        continue
                    t = lit[f] + (1, 0, -1)[(i + j) % 3]
                    img.putpixel((x + i, y + j), thread[4 if (i * 7 + j * 5) % 23 == 3 else t])

    ring(0, 0, 28, 22, 2, {'front': 1, 'back': 1})
    ring(66, 0, 18, 15, 2, {'front': 1, 'back': 1})
    ring(66, 18, 22, 10, 2, {'front': 1, 'back': 1})
    ring(0, 28, 12, 2, 12, {'top': 2, 'bottom': 2})
    # the bead: a glint at one corner, and dark at the other
    for f, (x, y, fw, fh) in faces(50, 28, 3, 3, 3).items():
        for j in range(fh):
            for i in range(fw):
                t = {'top': 3, 'front': 2, 'right': 3, 'left': 2, 'back': 1, 'bottom': 0}[f] + (1 if (i, j) == (0, 0) else -1 if (i, j) == (2, 2) else 0)
                img.putpixel((x + i, y + j), gold[max(0, min(4, t))])
    # and a firefly's, under its head
    for y, row in enumerate(('3232132321', '2121321212')):
        for x, ch in enumerate(row):
            img.putpixel((96 + 11 + x, 32 + 7 + y), thread[int(ch)])
    for y, row in enumerate(('4332', '3221', '.10.')):
        for x, ch in enumerate(row):
            if ch != '.':
                img.putpixel((96 + 14 + x, 32 + 9 + y), gold[int(ch)])
    return img


@made('entity/sleepy_dart')
def sleepy_dart():
    img = blank(32, 32)
    v, w, b = M['violet'], M['wood'], M['bone']
    for x, y, t in ((0, 1, 5), (1, 1, 6), (2, 1, 5), (0, 2, 4), (1, 2, 5), (2, 2, 4), (0, 3, 3), (1, 3, 4), (2, 3, 2)):
        img.putpixel((x, y), v[t])
    for x in range(5, 13):
        img.putpixel((x, 2), w[5 - (x % 3 == 0) + (x % 4 == 1)])
    for x, t in ((13, 6), (14, 7), (15, 8)):
        img.putpixel((x, 2), b[t])
    for x, y, t in ((2, 5, 6), (2, 6, 5), (0, 7, 6), (1, 7, 5), (2, 7, 7), (3, 7, 5), (4, 7, 4), (2, 8, 4), (2, 9, 3)):
        img.putpixel((x, y), v[t])
    return img


@made('entity/wisp')
def wisp():
    return put_white(digits(('gold', {}), """
................
.......6........
.......7........
......676.......
......787.......
.....67876......
.....78887......
....6788876.....
....7888887.....
....6888886.....
....5788875.....
.....67776......
.....45665......
......454.......
.......4........
................
"""), ((7, 6), (6, 7), (7, 7), (8, 7), (6, 8), (7, 8), (8, 8), (7, 9), (6, 9), (8, 9), (7, 10)))


@made('entity/dream_window')
def dream_window():
    a = old('entity/dream_window')
    img = blank(16, 32)
    g = B['gold']
    n = tones('1c2458', '2a3778', '3c5096', '5571b4', '7698d0', 'a6c4ea', n=7)
    for y in range(32):
        for x in range(16):
            c = a.getpixel((x, y))
            if not c[3]:
                continue
            bar = c[0] > 150 and c[2] < 120
            if bar:
                up = y == 0 or not a.getpixel((x, y - 1))[3] or not (a.getpixel((x, y - 1))[0] > 150 and a.getpixel((x, y - 1))[2] < 120)
                left = x == 0 or not a.getpixel((x - 1, y))[3] or not (a.getpixel((x - 1, y))[0] > 150 and a.getpixel((x - 1, y))[2] < 120)
                t = 6 if up or left else 3
                q = g[t - (y > 20) - (x > 11)]
            else:
                s = (x + y) % 11
                t = 3.4 - (y % 15) * 0.10 + (2.0 if s in (3, 4) else 0.8 if s == 5 else 0) - (0.6 if (x + y * 3) % 17 == 0 else 0)
                q = n[max(0, min(6, int(t + 0.5)))]
            img.putpixel((x, y), (q[0], q[1], q[2], c[3]))
    return img


@made('entity/place_memory')
def place_memory():
    a = old('entity/place_memory')
    img = blank(16, 32)
    g = M['gold']
    for y in range(32):
        for x in range(16):
            c = a.getpixel((x, y))
            if c[3]:
                t = 7.6 - abs(y - 14) * 0.18 - (x > 8) * 0.7 + (0.5 if c[0] + c[1] + c[2] > 700 else -0.5)
                q = rgb('ffffff') if c[:3] == (255, 255, 255) else g[max(4, min(8, int(t + 0.5)))]
                img.putpixel((x, y), (q[0], q[1], q[2], c[3]))
    return img


@made('entity/memory_shard')
def memory_shard():
    # drawn in greys, for the game gives it its colour: a cut stone, and the light about it
    a = old('entity/memory_shard')
    r = tones('7e7e8c', '9c9caa', 'bcbcc8', 'dadae2', 'f2f2f8', 'ffffff', n=9)
    shard = """
................
................
.......5........
.......7........
......784.......
......883.......
.....88743......
.....88742......
.....87642......
.....87532......
......7532......
......643.......
.......42.......
.......3........
................
................
"""
    img = a.copy()
    for y, row in enumerate(shard.strip('\n').split('\n')):
        for x, ch in enumerate(row):
            if ch != '.' and a.getpixel((x, y))[3]:
                img.putpixel((x, y), r[int(ch)])
            elif ch == '.' and x < 16 and a.getpixel((x, y))[3]:
                img.putpixel((x, y), r[3])
    return img


@made('entity/lost_dream')
def lost_dream():
    # the stuff of a lost dream: a small cloud, for the game gives it its colour
    img = blank()
    r = tones('d2d8ea', 'dfe4f1', 'ebeff8', 'f7f9fd', 'ffffff', n=7)
    v = even([[nz(x, y, 311, 5.3, 4) * 0.6 + nz(x, y, 313, 2.7, 2) * 0.4 for x in range(16)] for y in range(16)], 5, 4)
    t = tidy(ranked(v, (5, 12, 20, 26, 20, 12, 5)), 0.1, 5)
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), r[t[y][x]])
    a = old('entity/lost_dream')
    for y in range(16):
        for x in range(16):
            c = img.getpixel((x, y))
            img.putpixel((x, y), (c[0], c[1], c[2], a.getpixel((x, y))[3]))
    return img


def chalk(path):
    """Chalk drawn on a wall: thicker where the hand pressed, worn where the wall is rough."""
    a = old(path)
    img = Image.new('RGBA', a.size, CLEAR)
    r = tones('b8b2a2', 'd2ccba', 'e8e3d2', 'f7f3e6', 'ffffff', n=6)
    for y in range(a.height):
        for x in range(a.width):
            c = a.getpixel((x, y))
            if c[3]:
                near = sum(1 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + dx < a.width and 0 <= y + dy < a.height and a.getpixel((x + dx, y + dy))[3])
                t = 2.2 + near * 0.75 + (_hash(x, y, 317) - 0.5) * 1.8
                q = r[max(0, min(5, int(t + 0.5)))]
                img.putpixel((x, y), (q[0], q[1], q[2], c[3]))
    return img


MADE['entity/chalk_mark'] = lambda: chalk('entity/chalk_mark')
MADE['entity/chalk_note'] = lambda: chalk('entity/chalk_note')


@made('entity/rift_threads')
def rift_threads():
    a = old('entity/rift_threads')
    img = Image.new('RGBA', a.size, CLEAR)
    l, g = M['lilac'], M['gold']
    for y in range(a.height):
        for x in range(a.width):
            c = a.getpixel((x, y))
            if c[3]:
                gold = c[2] < 100
                t = (6 if (x // 2 + y) % 3 else 5) if gold else 7 - (x + y * 2) % 4 // 2 - (1 if x > a.width * 0.6 else 0)
                q = (g if gold else l)[t]
                img.putpixel((x, y), (q[0], q[1], q[2], c[3]))
    return img


HUES = [rgb(c) for c in ('ff7470', 'ffb862', 'fff084', '7ef0a4', '7ecaff', 'b892ff')]


def tear(path):
    """The rift: a white heart, and the light broken into colours toward its rim, each passing into the next. Where it was bitten the edge is bare."""
    a = old(path)
    W, H = a.size
    img = Image.new('RGBA', a.size, CLEAR)
    al = lambda x, y: a.getpixel((x, y))[3] if 0 <= x < W and 0 <= y < H else 0
    heart = rgb('fffef6')
    mid = {}
    for y in range(H):
        xs = [x for x in range(W) if al(x, y) == 255]
        mid[y] = (xs[0] + xs[-1]) / 2 if xs else W / 2
    for y in range(H):
        for x in range(W):
            if not al(x, y):
                continue
            s = (y / 3.2 + (0.0 if x < mid[y] else 3.0) + math.sin(y * 0.7) * 0.3) % 6
            k = int(s) % 6
            hue = blend(HUES[k], HUES[(k + 1) % 6], s - int(s))
            if al(x, y) < 255:
                img.putpixel((x, y), (hue[0], hue[1], hue[2], al(x, y)))
                continue
            d, bare = 9.0, False
            for j in range(-5, 6):
                for i in range(-5, 6):
                    if al(x + i, y + j) < 255:
                        q = math.hypot(i, j)
                        if q < d:
                            d, bare = q, al(x + i, y + j) == 0
            if bare and 'bitten' in path and d < 1.5:
                c = rgb('ffffff')
            else:
                c = blend(hue, heart, max(0.0, min(1.0, (d - 0.9) / 1.4)) ** 0.7 if d > 0.9 else 0.0)
                if 1.3 < d < 2.3:
                    c = blend(c, rgb('ffe7a6'), 0.30)                          # a warm ring round the heart
            img.putpixel((x, y), (c[0], c[1], c[2], 255))
    return img


MADE['entity/rift'] = lambda: tear('entity/rift')
MADE['entity/rift_bitten'] = lambda: tear('entity/rift_bitten')


@made('entity/dream_firefly')
def dream_firefly():
    """Four squares of 32: the halo, that thins out to nothing before its edge; the firefly itself, 8 by 8 pixels; its husk, 16 by 16; and a bare light, for a companion
    that has gone into a spark."""
    img = Image.new('RGBA', (128, 32), CLEAR)
    g = M['gold']
    for y in range(32):
        for x in range(32):
            d = math.hypot(x - 15.5, y - 15.5) / 15.5
            if d < 1.0:
                k = (1.0 - d) ** 1.6
                q = blend(g[6], g[8], k)
                img.putpixel((x, y), (q[0], q[1], q[2], int(k * 225)))
            if d < 0.86:
                k = 1.0 - d / 0.86
                q = g[min(8, int(6.2 + k * 3))]
                img.putpixel((96 + x, y), (q[0], q[1], q[2], 255 if d < 0.70 else 170))
    pale, dusk = M['pale'], M['dusk']
    pal = {'w': (*pale[6][:3], 110), 'W': (*pale[8][:3], 190), 'h': dusk[5], 'H': dusk[3], 'a': dusk[2], 'o': g[4], 'O': g[6], 'L': g[8]}
    for j, row in enumerate("""
a......a
.a.hh.a.
wWhhHHWw
WWwhHwWW
wW.oO.Ww
..oLLO..
..OLLo..
...Oo...
""".strip('\n').split('\n')):
        for i, ch in enumerate(row):
            if ch != '.':
                for dy in range(4):
                    for dx in range(4):
                        img.putpixel((32 + i * 4 + dx, j * 4 + dy), pal[ch])
    d = M['dusk']                                                              # the husk: a shell in two halves with a line of light down it
    for y, row in enumerate("""
................
................
................
...5......5.....
....4....4......
.....4334.......
....365543......
...35655431.....
...45654331.....
...3565432......
....454321......
.....4321.......
.....3221.......
......21........
................
................
""".strip('\n').split('\n')):
        for x, ch in enumerate(row):
            c = g[{10: 5, 11: 6, 12: 5}[y]] if (x, y) in ((7, 10), (7, 11), (6, 12)) else d[int(ch)] if ch != '.' else None
            if c:
                for k in range(4):
                    img.putpixel((64 + x * 2 + k % 2, y * 2 + k // 2), c)
    return img


# ------------------------------------------------------------------ the sky of the plane
@made('environment/dream_moon')
def dream_moon():
    a = old('environment/dream_moon')
    img = Image.new('RGBA', a.size, CLEAR)
    r = tones('b8a6c8', 'd0c0cc', 'e4d6c8', 'f2e8c8', 'fbf3d2', 'fffae4', 'ffffff', n=9)
    seas = [(10.5, 12.0, 4.6), (20.5, 18.0, 5.2), (13.0, 21.5, 3.0), (21.5, 9.0, 2.6)]
    pits = [(8, 18, 1.6), (17, 8, 1.4), (24, 14, 1.7), (15, 15, 1.2), (18, 24, 1.8), (11, 7, 1.2), (24, 21, 1.1)]
    for y in range(32):
        for x in range(32):
            c = a.getpixel((x, y))
            if not c[3]:
                continue
            u, w = (x - 15.5) / 13.5, (y - 15.5) / 13.5
            t = 6.6 - (u * 0.55 + w * 0.7) * 1.7 - max(0.0, u * u + w * w - 0.55) * 2.4
            for cx, cy, q in seas:
                d = math.hypot(x - cx, (y - cy) * 1.15) + (nz(x, y, 341, 4, 4, 32, 32) - 0.5) * 2.4
                if d < q:
                    t -= 1.9
            for cx, cy, q in pits:
                dx, dy = x - cx, y - cy
                d = math.hypot(dx, dy)
                if d < q:
                    t -= 1.3 if dx + dy < 0 else -0.5                          # the near wall of a pit is dark, the far one lit
                elif d < q + 1.0:
                    t += 0.8 if dx + dy < 0 else -0.3
            t += (nz(x, y, 343, 2, 2, 32, 32) - 0.5) * 1.1
            q = r[max(0, min(8, int(t + 0.5)))]
            img.putpixel((x, y), (q[0], q[1], q[2], c[3]))
    return img


def far_island(k):
    """An island far off: earth lit at the top, rock that darkens as it hangs, its left side catching a little of the moon."""
    a = old('environment/far_island_%d' % k)
    img = Image.new('RGBA', a.size, CLEAR)
    rock = tones('0c0a1e', '15122e', '201b42', '2e2858', '40386e', '564c88', n=8)
    g = M['gold']
    W, H = a.size
    solid = lambda x, y: 0 <= x < W and 0 <= y < H and a.getpixel((x, y))[3] > 0
    top = {}
    for x in range(W):
        for y in range(H):
            if solid(x, y):
                top[x] = y
                break
    ground = sorted(top.values())[int(len(top) * 0.7)]                       # where the earth begins: towers and trees stand on it
    for y in range(H):
        for x in range(W):
            c = a.getpixel((x, y))
            if not c[3]:
                continue
            if c[0] > 180:                                                      # what the light of the plane falls on, and windows
                t = 6 if solid(x + 1, y) and solid(x - 1, y) else 5
                q = g[t - (1 if _hash(x // 2, y, 351) < 0.3 else 0)]
            else:
                deep = y - ground if y >= ground else (y - top.get(x, y)) * 0.5
                t = 5.4 - deep * 0.26 + (nz(x, y, 353 + k, 4, 3, W, H) - 0.5) * 2.4
                t += 1.4 if not solid(x - 1, y) else -1.2 if not solid(x + 1, y) else 0.0
                t -= 1.0 if not solid(x, y + 1) else 0.0
                q = rock[max(0, min(7, int(t + 0.5)))]
            img.putpixel((x, y), (q[0], q[1], q[2], c[3]))
    return img


for _k in range(3):
    MADE['environment/far_island_%d' % _k] = (lambda k: lambda: far_island(k))(_k)


@made('environment/far_whale')
def far_whale():
    """White, for the game gives it its colour; but round: light on its back, shade under it."""
    a = old('environment/far_whale')
    img = Image.new('RGBA', a.size, CLEAR)
    W, H = a.size
    for x in range(W):
        ys = [y for y in range(H) if a.getpixel((x, y))[3]]
        if not ys:
            continue
        y0, y1 = ys[0], ys[-1]
        for y in ys:
            k = (y - y0) / max(1, y1 - y0)
            v = 255 - int(round(k * k * 5)) * 16 - (10 if _hash(x // 3, y, 361) < 0.18 else 0)
            if k > 0.72 and (x + 1) % 4 == 0 and x < W * 0.6:
                v -= 18                                                        # the folds of its throat
            img.putpixel((x, y), (max(150, v - 6), max(150, v - 3), max(160, v), a.getpixel((x, y))[3]))
    return img


@made('environment/eye')
def far_eye():
    red = tones('3a0812', '6e0e1c', 'ac1a22', 'dc3a2a', 'f6703a', 'ffb060', 'ffe6a8', n=9)
    return digits((red, {'k': ('black', 0), 'd': ('rose', 0), 'e': ('rose', 1)}), """
....dddddddd....
..dd23455432dd..
.d23456kk65432d.
d234567kk765432e
d123456kk654321e
.d12345kk54321d.
..dd12344321dd..
....dddddddd....
""")


# ------------------------------------------------------------------ screens
def arrow_on(img, ox, oy, ramp):
    """The arrow that fills as a thing is made: light along its upper edge, dark along the lower."""
    r = ramp_of(ramp)
    for x in range(24):
        for y in range(17):
            if img.getpixel((ox + x, oy + y))[3] == 0:
                continue
            on = 6 <= y <= 10 if x < 15 else abs(y - 8) <= (23 - x)
            if not on:
                continue
            y0 = 6 if x < 15 else 8 - (23 - x)
            y1 = 10 if x < 15 else 8 + (23 - x)
            k = (y - y0) / max(1, y1 - y0)
            t = 6.9 - k * 3.6 + (1.0 if y == y0 else 0) - (0.8 if y == y1 and y1 > y0 else 0)
            img.putpixel((ox + x, oy + y), r[max(2, min(len(r) - 1, int(t + 0.5)))])
    return img


# small pictures over the arrow: what the station is, as a thing one could hold
SIGNS = {
    'station_spinning_wheel': ({'a': ('walnut', 0), 'b': ('walnut', 1), 'c': ('walnut', 2), 'd': ('walnut', 3), 'e': ('walnut', 5), 'f': ('walnut', 6), 'g': ('gold', 5), 'G': ('gold', 3),
                                'v': ('violet', 5), 'V': ('violet', 7), 'w': ('violet', 3), 'W': ('cloud', 7), 'q': ('cloud', 5)}, """
.....effed......
...ee.d.cee.WW..
..e..dd.c..cWWq.
.e.d..d.c.b.cqq.
.f..d.d.c.b..cb.
e....ddcb....cb.
eddddVvvbbbb.b..
f....vwwb....cVv
dcccc.wbbbbb.cvw
d....c.b.b...cb.
.d..c..b..b.c.b.
.d.c...b...bc.b.
..dc...b...cb.b.
...ccb.bbccb..b.
.ddccccccccccbba
..ab........ab..
"""),
    'station_dream_still': ({'a': ('copper', 1), 'b': ('copper', 2), 'c': ('copper', 4), 'd': ('copper', 5), 'e': ('copper', 7), 'g': ('glass', 4), 'G': ('glass', 7), 'h': ('glass', 5),
                             'v': ('violet', 5), 'V': ('violet', 7), 'w': ('violet', 3), 's': ('dusk', 1), 'S': ('dusk', 3), 'o': ('ember', 5), 'O': ('ember', 7), 'y': ('gold', 6)}, """
....y...........
...eddccccccb...
..GGhhg.....cb..
.GG...hg....cb..
.G.VV..g....cb..
.hvVvvwg....cb..
..hvvwg.....cb..
...hgg.....GGg..
...cb.......g...
.eddcccb...Ghg..
edcccccbb.G..hg.
dcccccccbahVvvwg
dccccccbbahvvwwg
.bcccbbba.ghwwg.
.sSOoOoSs..ggg..
.ssssssss.......
"""),
    'station_loom': ({'a': ('dusk', 1), 'b': ('lilac', 2), 'c': ('lilac', 4), 'd': ('lilac', 6), 'e': ('lilac', 7), 'n': ('blue', 1), 'N': ('violet', 2), 'm': ('violet', 3), 'g': ('gold', 6),
                      'G': ('gold', 4), 't': ('cloud', 7), 'u': ('pale', 4), 'r': ('red', 5), 'R': ('red', 3), 'k': ('walnut', 3)}, """
.ec..........dc.
.dcedddrRdddcdb.
.dcbbbbRRbbbbcb.
.dc.t.t.t.t.tcb.
.dc.t.t.t.t.tcb.
.dcGgGgGgGgGgcb.
.dc.t.t.t.t.tcb.
.dc.tktttt.t.cb.
.dcNNmNNNNmNNcb.
.dcNgNNNmNNgNcb.
.dcNNNNgNNNNNcb.
.dcmNNNNNNmNNcb.
.dcNNgNNNNNNmcb.
.dcGgGgGgGgGgcb.
.dc..........cb.
ddcb........ccba
"""),
}


def emboss(img, x, y, rows):
    """An ornament pressed into the panel: '#' a shade darker than it, and a light edge below and to the right."""
    dark, light = rgb('bdb1d2'), rgb('ddd5e9')
    pts = {(x + i, y + j) for j, row in enumerate(rows.strip('\n').split('\n')) for i, ch in enumerate(row) if ch == '#'}
    for (i, j) in pts:
        if (i + 1, j + 1) not in pts and img.getpixel((i + 1, j + 1))[:3] == PANEL[:3]:
            img.putpixel((i + 1, j + 1), light)
    for (i, j) in pts:
        if img.getpixel((i, j))[:3] in (PANEL[:3], light[:3]):
            img.putpixel((i, j), dark)


PANEL = rgb('cdc4dc')
STAR, SPARK, MOON = "..#..\n..#..\n##.##\n..#..\n..#..", ".#.\n#.#\n.#.", "..###.\n.##...\n##....\n##....\n##....\n.##...\n..###."


def screen(name, art, ramp='gold'):
    """The panel of a station: a night pressed into its upper half, gold studs in its corners, the place of what is made set in a gold border."""
    img = old('gui/' + name)
    g, d = M['gold'], M['violet']
    W, H = 176, 166
    for y in range(4, 72):                                                    # what stood over the arrow goes
        for x in range(4, 172):
            if 78 <= x < 98 and 12 <= y < 32 and art:
                img.putpixel((x, y), PANEL)
    for x, y, what in ((8, 20, SPARK), (24, 22, STAR), (52, 19, SPARK), (62, 56, SPARK), (12, 54, MOON), (34, 58, SPARK), (80, 20, STAR) if art else (108, 18, STAR), (160, 20, MOON), (154, 50, SPARK), (163, 58, STAR), (104, 58, SPARK),
                       (130, 18, SPARK), (146, 21, SPARK)):
        emboss(img, x, y, what)
    for x, y in ((5, 5), (W - 7, 5), (5, H - 7), (W - 7, H - 7)):              # studs
        put(img, g, [(x, y, 7), (x + 1, y, 5), (x, y + 1, 5), (x + 1, y + 1, 3)])
    sx, sy, s_ = (133, 25, 18) if name == 'oniric_forge' else (121, 30, 26)
    for i in range(s_ + 2):                                                   # the border: light above and to the left, as a raised thing has it
        for x, y, t in ((sx - 1 + i, sy - 1, 6), (sx - 1, sy - 1 + i, 6), (sx - 1 + i, sy + s_, 3), (sx + s_, sy - 1 + i, 3)):
            img.putpixel((x, y), g[t])
    for x, y in ((sx - 2, sy - 2), (sx + s_ - 1, sy - 2), (sx - 2, sy + s_ - 1), (sx + s_ - 1, sy + s_ - 1)):
        put(img, g, [(x, y, 7), (x + 1, y, 6), (x, y + 1, 5), (x + 1, y + 1, 3)])
        put(img, d, [])
    if art:
        pal, rows = SIGNS.get(name, (None, None))
        if rows:
            stamp(img, 95, 17, rows, {k: (ramp_of(r), t) for k, (r, t) in pal.items()})
        else:
            img.alpha_composite(old('block/' + art).crop((0, 0, 16, 16)), (95, 17))                # between the name and the arrow
    return arrow_on(img, 176, 0, ramp)


MADE['gui/station_loom'] = lambda: screen('station_loom', 'dream_loom_top')
MADE['gui/station_spinning_wheel'] = lambda: screen('station_spinning_wheel', 'spinning_wheel')
MADE['gui/station_workbench'] = lambda: screen('station_workbench', 'workbench_top_on')
MADE['gui/station_dream_still'] = lambda: screen('station_dream_still', 'dream_still')
MADE['gui/oniric_forge'] = lambda: screen('oniric_forge', None, 'teal')


# ------------------------------------------------------------------ the picture of the mod itself
def icon():
    """A night over a dream: the moon, and the crack of light that runs under it. 64 by 64, doubled."""
    n = 64
    sky = tones('0b0918', '151130', '221a4a', '342768', '4b3686', '6447a4', '8260bc', n=22)
    img = Image.new('RGBA', (n, n))
    for y in range(n):
        for x in range(n):
            t = y / (n - 1) * 20.4 + (nz(x, y, 401, 9, 4, n, n) - 0.5) * 2.6
            d = math.hypot(x - 43.5, y - 22.5)                                 # the light of the moon on the air
            t += max(0.0, 1.0 - (d - 13) / 17) * 3.4 if d > 13 else 0
            img.putpixel((x, y), sky[max(0, min(21, int(t + 0.5)))])
    for k in range(46):
        x, y = int(_hash(k, 1, 403) * n), int(_hash(k, 2, 403) ** 1.4 * 46)
        g = _hash(k, 3, 403)
        img.putpixel((x, y), blend(img.getpixel((x, y)), rgb('fff6d8'), 0.95 if g > 0.8 else 0.6 if g > 0.45 else 0.32))
        if g > 0.93:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if 0 <= x + dx < n and 0 <= y + dy < n:
                    img.putpixel((x + dx, y + dy), blend(img.getpixel((x + dx, y + dy)), rgb('cfd8ff'), 0.45))
    img.alpha_composite(dream_moon(), (28, 7))
    # the crack: a wandering line, wide in the middle and pinched at both ends
    pts = [(3, 57), (11, 48), (17, 51), (25, 42), (32, 49), (42, 40), (49, 45), (61, 41)]
    best = {}
    total = sum(math.dist(a, b) for a, b in zip(pts, pts[1:]))
    run = 0.0
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        ln = math.dist((x0, y0), (x1, y1))
        for i in range(int(ln * 6) + 1):
            f = i / (ln * 6)
            px_, py_, at_ = x0 + (x1 - x0) * f, y0 + (y1 - y0) * f, (run + ln * f) / total
            half = 0.5 + 2.7 * math.sin(math.pi * at_) ** 0.8
            for y in range(int(py_) - 9, int(py_) + 10):
                for x in range(int(px_) - 9, int(px_) + 10):
                    if 0 <= x < n and 0 <= y < n:
                        q = math.hypot(x - px_, y - py_) / half
                        if q < best.get((x, y), (9, 0))[0]:
                            best[x, y] = (q, y - py_)
        run += ln
    g = M['gold']
    for (x, y), (q, side) in best.items():
        c = img.getpixel((x, y))
        if q < 1.0:
            t = 8.6 - q * 4.4 - (0.7 if side > 0.6 else -0.2 if side < -0.6 else 0)
            img.putpixel((x, y), g[max(2, min(8, int(t + 0.5)))])
        elif q < 3.2:
            img.putpixel((x, y), blend(c, rgb('f2a83c') if q < 1.7 else rgb('b06ad0'), 0.55 * (1 - (q - 1.0) / 2.2) ** 1.4))
    return img.resize((128, 128), Image.NEAREST)


# ------------------------------------------------------------------ what one wears, as it is worn: laid out as the game lays its armour, 64 by 32
WORN = os.path.join(TEX, '..', '..', 'minecraft', 'textures', 'models', 'armor')


def cut_as(s, name):
    """The clear places of the picture as it stood: where a cloak is open, where a sleeve ends."""
    was = Image.open(os.path.join(WORN, name + '.png')).convert('RGBA')
    for y in range(32):
        for x in range(64):
            if was.getpixel((x, y))[3] == 0:
                s.px[x, y] = (0, 0, 0, 0)
    return s.img


def worn_midnight():
    s = Skin(64, 32)
    night = [rgb(c) for c in ('0b0918', '15102a', '20183e', '2f2458', '433676', '5d4e98')]
    g = M['gold']
    s.box('body', 16, 16, 8, 12, 4, night, cloth(3.4, 0.17), seed=21, light=0.02)
    s.box('arm', 40, 16, 4, 12, 4, night, cloth(3.0, 0.15), seed=23, light=0.02)
    s.band('body', 0, 1, night, push=0.16)
    s.band('body', 11, 1, night, push=-0.08)
    s.band('arm', 6, 1, night, push=0.14)
    for face, x, y, c in (('front', 1, 4, g[6]), ('front', 6, 7, M['lilac'][6]), ('front', 2, 9, M['lilac'][5]), ('front', 6, 2, M['lilac'][5]), ('back', 2, 3, g[6]), ('back', 5, 5, M['lilac'][6]),
                          ('back', 3, 8, M['lilac'][5]), ('back', 6, 9, g[5]), ('back', 1, 6, M['lilac'][4]), ('left', 1, 5, M['lilac'][6]), ('left', 2, 9, g[5]), ('right', 2, 4, g[5]), ('right', 1, 8, M['lilac'][6])):
        s.put('body', face, x, y, c)
    for face, x, y in (('front', 1, 3), ('left', 2, 4), ('back', 2, 2), ('right', 1, 5)):
        s.put('arm', face, x, y, M['lilac'][6 if face == 'left' else 5])
    for y in range(2, 12):                                                    # the edges of the opening catch the light, and what is behind them does not
        s.tone('body', 'front', 2, y, 0.10)
        s.tone('body', 'front', 5, y, -0.12)
    s.put('body', 'front', 3, 0, g[7]); s.put('body', 'front', 4, 0, g[6]); s.put('body', 'front', 3, 1, g[4]); s.put('body', 'front', 4, 1, g[3])
    return cut_as(s, 'dreamrift_midnight_layer_1')


def worn_weave():
    s = Skin(64, 32)
    w = [rgb(c) for c in ('1c1236', '33205c', '4b3486', '6a4eb0', '8c70d0', 'b69cec')]
    bone = [rgb(c) for c in ('5e5242', '8c7e64', 'b8aa88', 'dad0b2', 'f0e8d2', 'fffaec')]
    g = M['gold']
    s.box('body', 16, 16, 8, 12, 4, w, cloth(3.2, 0.14), seed=27)
    s.box('arm', 40, 16, 4, 12, 4, w, cloth(3.0, 0.13), seed=29)
    for part in ('body', 'arm'):                                              # the threads it is woven of show, aslant
        for face, x, y, sx in s.each(part, ('right', 'front', 'left', 'back', 'top')):
            k = (sx - y) % 4
            s.tone(part, face, x, y, 0.12 if k == 0 else -0.10 if k == 2 else 0.0)
    s.band('body', 0, 1, w, push=0.14)
    s.band('body', 11, 1, w, push=-0.10)
    s.band('arm', 7, 1, w, push=0.10)
    s.put('body', 'front', 3, 0, g[7]); s.put('body', 'front', 4, 0, g[5]); s.tone('body', 'front', 3, 1, -0.2); s.tone('body', 'front', 4, 1, -0.2)
    s.box('mask', 0, 0, 8, 8, 8, bone, soft(4, 0.05), seed=31, light=0.10, round=0.35)
    d = M['dusk']
    for x, y, c in ((1, 3, bone[2]), (2, 3, bone[2]), (5, 3, bone[2]), (6, 3, bone[1]), (1, 4, d[1]), (2, 4, d[0]), (5, 4, d[0]), (6, 4, d[1]), (0, 4, bone[1]), (3, 4, bone[2]), (4, 4, bone[4]),
                    (3, 5, bone[4]), (4, 5, bone[2]), (3, 6, d[2]), (4, 6, d[1]), (6, 0, bone[0]), (5, 1, bone[1])):
        s.put('mask', 'front', x, y, c)
    for face in ('left', 'right'):                                            # the cord round the head
        for x in range(8):
            s.put('mask', face, x, 4, M['wood'][4 if x % 2 else 3])
    return cut_as(s, 'dreamrift_weave_layer_1')


def worn_cloud():
    s = Skin(64, 32)
    c = [rgb(h) for h in ('8a98c4', 'aab6da', 'c8d2ec', 'e2e8f6', 'f6f8fd', 'ffffff')]
    s.box('boot', 0, 16, 4, 12, 4, c, soft(2.4, 0.16), seed=33, light=0.12)
    s.band('boot', 6, 1, c, push=0.18)
    s.band('boot', 7, 1, c, push=0.02)
    s.band('boot', 11, 1, [rgb('6f7fb2'), rgb('8c9bc8'), rgb('a9b6da')], push=0.0)
    s.put('boot', 'front', 1, 8, M['gold'][6]); s.put('boot', 'front', 2, 8, M['gold'][4])
    return cut_as(s, 'dreamrift_cloud_layer_1')


if __name__ == '__main__':
    for n in (sys.argv[1:] or list(MADE)):
        img = MADE[n]()
        was = old(n) if os.path.exists(os.path.join(TEX, n + '.png')) else img
        if img.size != was.size and n not in ('entity/dream_firefly', 'entity/companion_collar'):             # (those are laid out anew)
            raise SystemExit('%s is %s, was %s' % (n, img.size, was.size))
        save(img, n + '.png')
    if len(sys.argv) < 2:
        for name, f in (('dreamrift_midnight_layer_1', worn_midnight), ('dreamrift_weave_layer_1', worn_weave), ('dreamrift_cloud_layer_1', worn_cloud)):
            f().save(os.path.join(WORN, name + '.png'))
        save(icon(), '../icon.png')
    print('small and far things', len(MADE))
