"""The pictures of the chapter of false awakenings: the coin and its two faces, the cloth a dream is made of, the signs sewn for a lucid moment,
what is wrong in the sky, and the small things in the air. Run after the other tex*.py: python3 tools/waking_tex.py [names]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageFilter
from px import rgb, save
from tone import M, tones, blend, at, step
from skin import _hash as _part, _smooth


def _hash(x, y, seed):
    """A whole number that a spot always has."""
    return int(_part(x, y, seed) * 1000003) % 9973

PICS = {}


def pic(path):
    def keep(f):
        PICS[path] = f
        return f
    return keep


def clumps(x, y, seed, cell=3.0, low=0.36, high=0.64):
    """-1, 0 or 1: which clump a spot lies in. What is of one stuff is of three tones laid so, and there is nothing between them."""
    v = _smooth(x, y, seed, cell)
    return -1 if v < low else 1 if v > high else 0


def drawn(rows, key):
    """Set texel by texel; a dot is nothing."""
    rows = rows.strip('\n').split('\n'); img = Image.new('RGBA', (max(len(r) for r in rows), len(rows)), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': img.putpixel((x, y), key[ch])
    return img


# old silver that has lain long under something: cool in the shade, warm where the light falls
SILVER = tones('14162a', '2c3050', '4e567e', '7c85aa', 'aab2cc', 'd2d6e2', 'f0f0ee', 'fffbe6')
GOLD = M['gold']

# ------------------------------------------------------------------ the coin
ROUND = [4, 8, 10, 10, 12, 12, 12, 12, 10, 10, 8, 4]
# heads: the sun of the waking world; tails: the moon. In a dream it falls on neither. A digit is a tone of the silver, '.' leaves the metal as it is
SUN = """
............
............
.....77.....
...7....7...
.....87.....
..7.8887.6..
..7.8877.6..
.....77.....
...6....6...
.....66.....
............
............"""
MOON = """
............
............
....777.....
...887......
..887...7...
..887..787..
..887...7...
..7887......
...7877.76..
....7776....
............
............"""


def face(motif):
    img = Image.new('RGBA', (12, 12), (0, 0, 0, 0))
    rows = motif.strip('\n').split('\n')
    for y in range(12):
        half = ROUND[y] // 2
        for x in range(6 - half, 6 + half):
            dx, dy = (x + 0.5 - 6) / 6.0, (y + 0.5 - 6) / 6.0
            r = math.hypot(dx, dy)
            light = -(dx * 0.55 + dy * 0.75)
            if x in (6 - half, 5 + half) or y in (0, 11) or r > 0.9:
                t = 5.7 + light * 1.9                                     # the raised border
            else:
                t = 3.05 + light * 0.85                                     # the field, sunk and tarnished: what is struck on it stands out
            m = rows[y][x]
            img.putpixel((x, y), SILVER[int(m)] if m != '.' and r < 0.9 else SILVER[max(0, min(8, int(round(t))))])
    return img


@pic('entity/waking_coin')
def coin_faces():
    img = Image.new('RGBA', (32, 16), (0, 0, 0, 0))
    img.paste(face(SUN), (0, 0))
    img.paste(face(MOON), (12, 0))
    for y in range(16):
        img.putpixel((24, y), SILVER[6 if y < 5 else 5 if y < 9 else 4])
        img.putpixel((25, y), SILVER[3 if y < 5 else 2])
    return img


@pic('item/waking_coin')
def coin_item():
    """Half turned to one who looks at it and standing on its edge: the sun on its face, and behind it a little of the ribbed rim."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    cx, cy, rx, ry, thick = 6.9, 8.0, 5.1, 6.1, 1.5
    def on(x, y, shift, grow=0.0):
        return ((x + 0.5 - cx - shift) / (rx + grow)) ** 2 + ((y + 0.5 - cy) / (ry + grow)) ** 2 <= 1.0
    body = set()
    for y in range(16):
        for x in range(16):
            if any(on(x, y, k * thick / 6) for k in range(7)):
                body.add((x, y))
    sun = ('...7...',
           '.7.7.6.',
           '..888..',
           '7788876',
           '..887..',
           '.6.7.6.',
           '...6...')
    motif = {(3 + i, 4 + j): int(c) for j, row in enumerate(sun) for i, c in enumerate(row) if c != '.'}
    for (x, y) in body:
        if on(x, y, 0):
            dx, dy = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
            light = -(dx * 0.5 + dy * 0.8)
            edge = not on(x, y, 0, -1.05)
            t = motif.get((x, y), 5.7 + light * 2.0 if edge else 2.7 + light * 0.9)
        else:
            t = (4 if y % 2 else 2) - (1 if y > 10 else 0) + (1 if y < 5 else 0)
        img.putpixel((x, y), SILVER[max(0, min(8, int(round(t))))])
    line = {}
    for (x, y) in body:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = (x + dx, y + dy)
            if q not in body and 0 <= q[0] < 16 and 0 <= q[1] < 16:
                line[q] = SILVER[2 if q[0] + q[1] < 13 else 1 if q[0] + q[1] < 21 else 0]
    for q, c in line.items():
        img.putpixel(q, c)
    return img


# ------------------------------------------------------------------ cloth
@pic('misc/waking_cloth')
def cloth():
    """The weave, to be laid over a picture: threads over and under, four texels wide, each with a shade along one edge."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            over = (x // 4 + y // 4) % 2; edge = (x if over else y) % 4 == 3
            img.putpixel((x, y), (24, 14, 34, 84) if edge else (255, 250, 236, 38 if over else 16))
    return img


@pic('misc/waking_tab')
def tab():
    """What the deeds are pinned to: a quilt of dusky linen, a patch to a tile, sewn to its neighbours with a red thread along two of its sides."""
    linen_, thread = [rgb(c) for c in ('1f1e36', '2b2c4a', '34355a', '3e4069')], [rgb(c) for c in ('6a2c40', '94505c')]
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), linen_[0 if 15 in (x, y) else 1 if 14 in (x, y) else 3 if 0 in (x, y) else 2 + (1 if clumps(x, y, 41, 3.4) > 0 else 0)])
    for k in range(15):
        # three dots of thread, two of cloth, and none where four patches meet
        if k % 5 in (1, 2, 3):
            for at_ in ((15, k), (k, 15)): img.putpixel(at_, thread[1 if k % 5 == 2 else 0])
    return img


# ------------------------------------------------------------------ the sky, and the night in a window
@pic('environment/waking_moon')
def moon():
    """The moon as it is in this world, square and with its seas on it; only it is far too large, and it is day."""
    rows = """
4434444444433222
4443344444443222
3444334434443322
4444444433444322
4334444433344322
4333444444444222
4333444443344322
4434444443344322
4444433444444322
4444333344444222
3344333344334322
3344433444334322
4444444444444322
3322333322233222
2222223222222322
2232222222322222"""
    return drawn(rows, dict(zip('234', [rgb(c) for c in ('8d9bc0', 'bcc8e0', 'e3eaf6')])))


@pic('misc/waking_night')
def night():
    """What one sees through one window of a morning: hills, a thin moon, and more stars than there are."""
    n = 32; sky = [rgb(c) for c in ('0c0f28', '141a3c', '1f2a55', '2f4070')]
    img = Image.new('RGBA', (n, n)); put = lambda x, y, c: img.putpixel((x, y), c) if 0 <= x < n and 0 <= y < n else None
    for y in range(n):
        for x in range(n):
            v = (y + clumps(x, y, 7, 4.0) * 1.2) / n
            put(x, y, sky[0 if v < 0.30 else 1 if v < 0.52 else 2 if v < 0.72 else 3])
    for k in range(26):
        put(_hash(k, 7, 11) % n, _hash(k, 3, 29) % 21, rgb('f4f2e4') if k % 4 == 0 else rgb('8f9fce'))
    # the moon is square, and what is dark of it is dark
    for y in range(4, 11):
        for x in range(20, 27):
            put(x, y, rgb('10142f') if x > 21 and 5 <= y <= 8 and x < 27 or x > 23 and y in (4, 9) else rgb('fff6d2') if x < 26 and y < 11 else rgb('10142f'))
    for x in range(n):
        far, near = 24 + (0, 0, 1, 1, 0, -1, -1, 0)[x // 3 % 8], 28 + (0, 1, 0, -1, 0, 1, 1, 0)[x // 3 % 8]
        for y in range(far, n): put(x, y, rgb('131c38') if y < near else rgb('0a0f20'))
    for x in (2, 9, 15, 27):                                                        # firs on the near hill
        for y, w in ((25, 0), (26, 1), (27, 1), (28, 2)):
            for d in range(-w, w + 1): put(x + d, y, rgb('0a0f20'))
    # one light, far off, in a house that stands where one's own does
    put(6, 26, rgb('ffce6e')); put(6, 27, rgb('dc9442'))
    return img


@pic('misc/waking_deep')
def deep():
    """What one sees through one window of a morning: water, up to over the roof. Light comes down through it aslant, weed stands, and something very large goes by far off and is in no hurry."""
    n = 32; sea = [rgb(c) for c in ('082a48', '0f4568', '1a6488', '2f86a4', '58abbb')]
    img = Image.new('RGBA', (n, n)); put = lambda x, y, c: img.putpixel((x, y), c) if 0 <= x < n and 0 <= y < n else None
    for y in range(n):
        for x in range(n):
            v = 4.4 - y / n * 4.6 + clumps(x, y, 5, 5.0) * 0.35
            for at_, wide in ((3, 3), (15, 4), (26, 2)):                            # shafts of light
                if at_ <= x - y // 4 < at_ + wide and y < 20: v += 0.9
            put(x, y, sea[max(0, min(4, int(v)))])
    whale = """
bb..b...............
.bbbb.......bbbbbb..
..bbb...bbbbbbbbbbb.
...bbbbbbbbbbbbbbbbb
....bbbbbbbbbbbbbkbb
......bbbbbbwwwwwwww
.........wwwwwwwwww.
............bb......
...........bb......."""
    img.alpha_composite(drawn(whale, {'b': rgb('0d3d62'), 'w': rgb('1b5b80'), 'k': rgb('9fd8d4')}), (6, 9))
    for x, y in ((4, 21), (7, 20), (9, 22), (12, 21)):                              # a few small ones, all going one way
        put(x, y, rgb('9fd8d4')); put(x - 1, y, rgb('58abbb'))
    for x in range(n):
        for y in range(29 + (0, 0, 1, 0, 0, -1, 0, 1)[x // 4 % 8], n): put(x, y, rgb('06182a'))
    for foot, high in ((2, 13), (16, 7), (23, 9), (28, 16)):                        # weed, as it stands in the sea of the game
        for k in range(high):
            y = 29 - k; x = foot + (k // 3) % 2
            put(x, y, rgb('1c5a4a')); 
            if k % 3 == 1: put(x + (1 if k % 2 else -1), y, rgb('14463e'))
    for x, y in ((19, 26), (20, 23), (19, 19)): put(x, y, rgb('9fd8d4'))            # bubbles, from nowhere
    return img


@pic('misc/waking_print')
def wet_foot():
    """One bare wet foot, the left, seen from above, its toes away from one: as large as its texels are on a floor, and no finer."""
    return drawn("""
a.a.
bbba
.bbb
.ab.
.bb.
.ba.""", {'a': (18, 26, 44, 110), 'b': (18, 26, 44, 165)})


@pic('misc/waking_drop')
def drop():
    """A drop of water that has not fallen."""
    return drawn("""
.ab.
.ab.
abbc
bacd
.cd.""", {'a': rgb('e4f6fd'), 'b': rgb('9fd4f0'), 'c': rgb('5aa6dc'), 'd': rgb('2f6cb4')})


# ------------------------------------------------------------------ shadows
@pic('misc/waking_shade')
def shade():
    return Image.new('RGBA', (8, 8), (255, 255, 255, 255))


@pic('misc/waking_shadow')
def man():
    """The shadow of a man who stands with his hands at his sides and his head a little to one side. Feet below; as everybody here he is made of boxes."""
    img = Image.new('RGBA', (16, 48), (0, 0, 0, 0))
    for x0, y0, x1, y1 in ((5, 0, 12, 10), (4, 11, 11, 29), (0, 11, 3, 29), (12, 11, 15, 29), (4, 30, 7, 47), (8, 30, 11, 47)):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                if x == 7 and y > 31: continue
                img.putpixel((x, y), (10, 8, 20, 200))
    return img


# ------------------------------------------------------------------ signs, sewn
THREAD = {'w': tones('6a5a48', '9c8a70', 'cbbd9e', 'ece2c8', 'fffaf0'), 'g': tones('6a3c08', 'a5670f', 'd99a26', 'f5c752', 'fff0b0'), 'r': tones('4c0a1c', '861a2a', 'c03a38', 'ea6a50', 'ffc0a0'),
          'b': tones('162a5c', '2c5096', '4c82c8', '86b8ec', 'd8f0fe'), 'v': tones('2e1c58', '55389a', '8660cc', 'b896ea', 'ecdcfa'), 'l': tones('123a24', '246a38', '46a04a', '8acc64', 'dcf6b0')}
SIGNS = [
    # eye: look at it
    """
    ..........
    ..........
    ...wwww...
    .wwwbbwww.
    wwwb..bwww
    wwwb..bwww
    .wwwbbwww.
    ...wwww...
    ..........
    ..........""",
    # flame: carry it
    """
    ....g.....
    ....gg....
    ...ggg....
    ...gggg.g.
    ..ggrggg..
    ..grrrgg..
    ..grwrrg..
    ..grwwrg..
    ...rwwr...
    ....rr....""",
    # heart: to here
    """
    ..........
    .rrr..rrr.
    rrwrrrrrrr
    rwwrrrrrrr
    rrrrrrrrrr
    .rrrrrrrr.
    ..rrrrrr..
    ...rrrr...
    ....rr....
    ..........""",
    # back: the way one came
    """
    ..g.......
    .gg.......
    gggggggg..
    ggggggggg.
    .gg....ggg
    ..g.....gg
    ........gg
    .......ggg
    ..ggggggg.
    ..gggggg..""",
    # fall: let go
    """
    ....ww....
    ....ww....
    ....ww....
    .b..ww..b.
    ....ww....
    .w..ww..w.
    .wwwwwwww.
    ..wwwwww..
    b..wwww..b
    ....ww....""",
    # bell: strike it
    """
    ....gg....
    ...gggg...
    ..gwgggg..
    ..gwgggg..
    ..gwgggg..
    ..gwgggg..
    .gggggggg.
    gggggggggg
    ....rr....
    ....rr....""",
    # stand: till the last stroke
    """
    ..wwwwww..
    .ww.bb.ww.
    ww..bb..ww
    w...bb...w
    w...bbbb.w
    w...bbbb.w
    w........w
    ww......ww
    .ww....ww.
    ..wwwwww..""",
    # sheathe: put the blade away
    """
    ........ww
    .......www
    ......www.
    .....www..
    .g..www...
    .gggww....
    ..ggg.....
    ..rggg....
    .rr..g....
    rr........""",
    # still: do not pull
    """
    ..........
    ...bbbb...
    .bb....bb.
    b..bbbb..b
    b.b.ww.b.b
    b.b.ww.b.b
    b..bbbb..b
    .bb....bb.
    ...bbbb...
    ..........""",
    # shadow: the one that casts none
    """
    ...www....
    ...www....
    ...www....
    ..wwwww...
    .w.www.w..
    ...www....
    ...w.w....
    ...w.w....
    ..........
    vvv.vvv.vv""",
    # door: this one lies
    """
    ..gggggg..
    ..grrrrg..
    ..grrrrg..
    ..grrrrg..
    ..grrgrg..
    ..grrrrg..
    ..grrrrg..
    ..grrrrg..
    ..gggggg..
    ..........""",
    # coat: it is only a thing
    """
    ....gg....
    ...g..g...
    ......g...
    .....g....
    ..vvvvvv..
    .vvvvvvvv.
    vvvvvvvvvv
    v.vvvvvv.v
    ..vvvvvv..
    ..vvvvvv..""",
    # return: what was forgotten
    """
    ..........
    ..llllll..
    .ll....ll.
    .l......l.
    .l...l....
    ....ll....
    ...lllllll
    ....ll....
    .....l....
    ..........""",
    # knot
    """
    ..........
    .gg....gg.
    g..g..g..g
    g...gg...g
    .g..gg..g.
    ..gggggg..
    ....gg....
    ...g..g...
    ..g....g..
    .g......g.""",
    # hand
    """
    ..w.w.w...
    ..w.w.w.w.
    ..w.w.w.w.
    ..w.w.w.w.
    ..wwwwwww.
    w.wwwwwww.
    wwwwwwwww.
    .wwwwwwww.
    ..wwwwww..
    ...wwww...""",
    # moon
    """
    ...wwww...
    ..www.....
    .www......
    .ww.......
    .ww.......
    .ww.......
    .www......
    ..www...w.
    ...wwwww..
    ..........""",
]


@pic('misc/waking_signs')
def signs():
    """Each a small round patch of dark cloth, sixteen texels wide, hemmed with gold, with a figure sewn on it."""
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    dark, gold = [rgb(c) for c in ('1d1538', '2b204e', '352860')], [rgb(c) for c in ('a5670f', 'e0a42c', 'f8d468')]
    two = {'w': ('cdbf9f', 'f4ead0'), 'g': ('dc9c28', 'f8d468'), 'r': ('b83434', 'e8604a'), 'b': ('4c82c8', '8cc0f0'), 'v': ('8660cc', 'b896ea'), 'l': ('46a04a', '8acc64')}
    for n, rows in enumerate(SIGNS):
        ox, oy = (n % 4) * 16, (n // 4) * 16
        fig = [r.strip() for r in rows.strip('\n').split('\n')]
        assert len(fig) == 10 and all(len(r) == 10 for r in fig), (n, [len(r) for r in fig])
        for y in range(16):
            for x in range(16):
                r = math.hypot(x - 7.5, y - 7.5)
                if r > 7.9: continue
                ch = fig[y - 3][x - 3] if 3 <= x < 13 and 3 <= y < 13 else '.'
                if r > 6.75: c = gold[2 if x + y < 12 else 1 if x + y < 20 else 0]
                elif ch != '.': c = rgb(two[ch][1 if x + y < 15 else 0])
                else: c = dark[1 + clumps(x, y, 3 + n, 3.0)]
                img.putpixel((ox + x, oy + y), c)
    return img


@pic('misc/waking_rim')
def rim():
    """What the rim of one's sight pales to while a dream stands still: in four steps, their borders ragged, as frost is round the eyes of whoever sinks in snow."""
    n = 96
    img = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    for y in range(n):
        for x in range(n):
            dx, dy = abs(x + 0.5 - n / 2) / (n / 2), abs(y + 0.5 - n / 2) / (n / 2)
            r = (dx ** 3.2 + dy ** 3.2) ** (1 / 3.2) + (_smooth(x, y, 9, 3.0) - 0.5) * 0.16
            k = 0 if r < 0.78 else 1 if r < 0.88 else 2 if r < 0.96 else 3 if r < 1.05 else 4
            if k: img.putpixel((x, y), (214, 222, 246, (0, 46, 92, 138, 184)[k]))
    return img


# ------------------------------------------------------------------ the second face
# unglazed clay that has been handled: warm on the side the light falls on; the other half is of another day, cooler, and sewn on
CLAY = tones('2a1522', '4c2a34', '7a4a4a', 'a87664', 'cc9f82', 'e4c4a2', 'f3dfc2', 'fbf0dc', 'fffaf0')
MASK = """
................
.....122221.....
....14677631....
...1467887631...
..R1578877531R..
.Rr1577877531rR.
.r.15kk78kk41.r.
...14kk78kk31...
...1567787531...
...1467866431...
....14577531....
....13mmmm31....
.....146531.....
.....123321.....
......1111......
................"""


@pic('item/waking_face')
def mask():
    """A face with nobody behind it: two halves that do not quite agree, a golden seam where they meet, and the ribbons it is tied on by."""
    rows = MASK.strip('\n').split('\n')
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    red = tones('2c0a18', '5e1526', '9c2a30', 'd05a48', 'f29a78')
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch == '.':
                continue
            if ch in 'Rr':
                img.putpixel((x, y), red[5 if ch == 'R' else 3])
            elif ch == 'k':
                # what is behind it is dark, and a little of the rim shows in the hole
                img.putpixel((x, y), rgb('1a0e1c') if y == 6 else rgb('32203a'))
            elif ch == 'm':
                img.putpixel((x, y), CLAY[2 if x in (7, 8) else 3])
            else:
                # (four tones to either half)
                k = {'1': 0, '2': 0, '3': 1, '4': 1, '5': 2, '6': 2, '7': 3, '8': 3}[ch]
                img.putpixel((x, y), rgb((('5a343a', '9a6656', 'cfa184', 'f0dabd'), ('4a3446', '80647a', 'ab9098', 'cbbdc0'))[x >= 8][k]))
    # cross-stitch down the middle: each stitch a light dot over a dark one
    for x, y, k in ((7, 2, 7), (8, 3, 4), (8, 5, 7), (7, 5, 4), (7, 9, 7), (8, 9, 4), (8, 10, 4), (7, 12, 7), (8, 13, 4)):
        img.putpixel((x, y), GOLD[k])
    return img


# ------------------------------------------------------------------ bare canvas: what is there where nobody looks
# (the colour of it is the colour of the distance as well: WakingEffects.WHITE. Whatever is drawn here has to come out as this on the whole, or its edges show from afar)
CANVAS = (244, 240, 232)
WEAVE = ((2, 3, 2, -2), (3, 2, 3, -1), (2, 3, 2, -2), (-2, -1, -2, -10))


def canvas_with(over):
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = WEAVE[y % 4][x % 4]
            c = tuple(max(0, min(255, v + d)) for v in CANVAS) + (255,)
            o = over(x, y)
            img.putpixel((x, y), blend(c, o[0], o[1]) if o else c)
    return img


@pic('block/waking_blank')
def canvas():
    return canvas_with(lambda x, y: None)


TACKS, DEEP = rgb('b9a988'), rgb('8d7a58')


@pic('block/waking_blank_drawn')
def canvas_drawn():
    """The outline of what is to come, in long running stitches, two of its corners tacked with a cross, and one thread laid across to be followed later."""
    def over(x, y):
        if (x, y) in ((1, 1), (2, 2), (1, 2), (2, 1)):
            return (DEEP, 0.85 if x == y else 0.55)
        if y == 0 and x % 5 not in (0,):
            return (TACKS, 0.9 if x % 5 != 4 else 0.55)
        if x == 0 and y % 5 not in (0,):
            return (TACKS, 0.9 if y % 5 != 4 else 0.55)
        if x + y == 17 and x % 3 != 0:
            return (TACKS, 0.35)
        return None
    return canvas_with(over)


@pic('block/waking_blank_bed')
def canvas_bed():
    """Hemmed all round, so that close by one can tell that something stands there."""
    def over(x, y):
        rim = min(x, y, 15 - x, 15 - y)
        return (TACKS, 0.5 if (x + y) % 4 < 3 else 0.2) if rim == 0 else (TACKS, 0.10) if rim == 1 else None
    return canvas_with(over)


# ------------------------------------------------------------------ the mouse of the house, and the key
@pic('entity/waking_mouse')
def mouse():
    """A house mouse, as small as the silverfish are and of texels as large as everybody's: brown above, pale below, pink where there is no fur. Its boxes stand in MouseModel."""
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); px = img.load()
    fur, pale, pink = [rgb(c) for c in ('6b5648', '836b59', '9c826c')], rgb('c9b8a2'), [rgb(c) for c in ('b87870', 'dba398')]
    def box(u, v, w, h, d, tone):
        """tone(side, x, y, w, h) for every texel of a box whose sheet begins here."""
        for side, (x0, y0, fw, fh) in {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}.items():
            for y in range(fh):
                for x in range(fw): px[x0 + x, y0 + y] = tone(side, x, y, fw, fh)
    def coat(seed):
        def f(side, x, y, w, h):
            if side == 'bottom' or side != 'top' and y == h - 1: return pale
            return fur[1 + clumps(x + {'left': 7, 'right': 13}.get(side, 0), y, seed, 2.0) if side != 'top' else 2 if clumps(x, y, seed, 2.0) >= 0 else 1]
        return f
    box(0, 0, 4, 4, 5, coat(3)); box(0, 9, 3, 3, 3, coat(5))
    box(18, 0, 1, 1, 1, lambda side, x, y, w, h: pink[0])
    box(22, 0, 2, 2, 1, lambda side, x, y, w, h: pink[1] if side == 'front' and y == 1 else fur[0 if side == 'front' else 1])
    box(18, 3, 1, 1, 1, lambda side, x, y, w, h: pink[1])
    box(12, 9, 1, 1, 6, lambda side, x, y, w, h: pink[0])
    # one black eye on either side of its head, and nothing before
    px[1, 12] = px[7, 12] = rgb('120c12')
    return img


@pic('item/waking_key')
def key_item():
    """The key of an old lock: a ring worn bright where the thumb takes it, a shank, and a bit with one tooth broken out."""
    rows = """
................
..3443..........
.4666653........
.6732365........
.67..256........
.66..256........
.5622563........
..3556654.......
...3346654......
......36654.....
.......36654....
......5536654...
.....654.36654..
......4.55.3664.
.......654..34..
................"""
    brass = tones('2a1a0c', '5a3a16', '8d6224', 'bd8c38', 'dfb55a', 'f6dc93', 'fff6cf', n=8)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    grid = rows.strip('\n').split('\n')
    for y, r in enumerate(grid):
        for x, ch in enumerate(r):
            if ch != '.':
                img.putpixel((x, y), brass[int(ch)])
    line = {}
    for y, r in enumerate(grid):
        for x, ch in enumerate(r):
            if ch == '.':
                near = [grid[y + b][x + a] for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + a < 16 and 0 <= y + b < 16]
                if any(c != '.' for c in near):
                    line[x, y] = brass[0]
    for at_, c in line.items():
        img.putpixel(at_, c)
    return img


# ------------------------------------------------------------------ the kitchen table
@pic('block/waking_cup')
def cup():
    """The sheet two cups are cut from: the side (0,0 4x3) with a red thread round it, the saucer (8,0 6x6) and its edge (8,6), the cup from above with the tea in it (0,8 4x4), a little of the handle (4,8)."""
    img = drawn("""
WWWw....rWWrWW..
rrdr....WwwwwW..
wwwl....WwwwwW..
........rwwwwr..
........WwwwwW..
........WWrWWr..
........llllll..
................
WWWW WW.........
WtTW wl.........
WTTw............
WWww............""".replace('WWWW WW', 'WWWWWW').replace('WtTW wl', 'WtTWwl'), {'W': rgb('f9f7f1'), 'w': rgb('e6e8ef'), 'l': rgb('c9cede'), 'r': rgb('b9484c'), 'd': rgb('8f2f3c'), 't': rgb('a05a26'), 'T': rgb('743a18')})
    out = Image.new('RGBA', (16, 16), rgb('e6e8ef')); out.alpha_composite(img.crop((0, 0, 16, 12)))
    return out


LINEN = tones('6b5c4a', 'a8977c', 'd2c3a6', 'e8dcc4', 'f3ead8', 'fbf5e8')


def linen(x, y, seed=3):
    """A spot of plain weave: threads over and under, and here and there one that is thicker."""
    over = (x + y) % 2
    t = 5.6 + (0.5 if over else -0.3) + (_hash(x // 3, y, seed) % 5 - 2) * 0.14 + (_hash(x, y // 4, seed + 7) % 5 - 2) * 0.12
    return LINEN[max(0, min(8, int(round(t))))]


@pic('gui/waking_talk')
def talk():
    """0,0: the strip of linen he speaks on, 48 by 48, a hem of twelve; 48,0: three stitches of nine by nine, none, gold, torn; 0,48 and 24,48: the tag of an answer and the same under one's hand."""
    img = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    thread = tones('3f1220', '74293b', '9c4454', n=4)
    for y in range(48):
        for x in range(48):
            rim = min(x, y, 47 - x, 47 - y)
            if (x in (0, 47)) and (y in (0, 47)):
                continue
            c = linen(x, y)
            if rim == 0:
                c = LINEN[2] if y < 47 and x < 47 else LINEN[1]
            elif rim == 1:
                c = LINEN[7] if x == 1 or y == 1 else LINEN[4]
            elif rim < 6:                                                                   # the hem is folded over: a little lighter, and it throws a shade inwards
                c = blend(c, LINEN[8], 0.45)
            elif rim == 6:
                c = blend(c, LINEN[1], 0.38)
            elif rim == 7:
                c = blend(c, LINEN[2], 0.16)
            img.putpixel((x, y), c)
    # the running stitch that holds the hem
    for k in range(6, 42):
        if (k - 6) % 6 < 4:
            for (x, y) in ((k, 4), (k, 43), (4, k), (43, k)):
                img.putpixel((x, y), thread[2] if (k - 6) % 6 in (1, 2) else thread[1])
    signs = ('''
.........
..#...#..
.........
.........
....#....
.........
.........
..#...#..
.........''', '''
.........
.ab...ba.
.bcb.bcb.
..bcbcb..
...bdb...
..bcbcb..
.bcb.bcb.
.ab...ba.
.........''', '''
.........
.rr...r..
..rr.....
...r..r..
....t.rr.
..r....r.
.rr.r....
.r...rr..
.........''')
    pal = {'#': LINEN[1], 'a': GOLD[3], 'b': GOLD[5], 'c': GOLD[7], 'd': GOLD[4], 'r': thread[1], 't': thread[0]}
    for k, rows in enumerate(signs):
        for y, r in enumerate(rows.strip('\n').split('\n')):
            for x, ch in enumerate(r):
                if ch != '.':
                    img.putpixel((48 + k * 9 + x, y), pal[ch])
    for k in range(2):
        for y in range(18):
            for x in range(24):
                rim = min(x, y, 23 - x, 17 - y)
                if (x in (0, 23)) and (y in (0, 17)):
                    continue
                c = blend(linen(x + 5, y + 9, 5), LINEN[8] if k else LINEN[4], 0.55 if k else 0.30)
                if rim == 0:
                    c = blend(LINEN[1], thread[1], 0.35 if k else 0.0)
                elif rim == 1:
                    c = blend(c, LINEN[8], 0.5) if y == 1 or x == 1 else blend(c, LINEN[2], 0.35)
                elif rim == 2 and ((x if y in (2, 15) else y) % 4 < 2 or k and (x if y in (2, 15) else y) % 4 == 2):
                    c = thread[2] if k else blend(c, LINEN[1], 0.75)
                img.putpixel((k * 24 + x, 48 + y), c)
    return img


PAPER = tones('5a4630', '9a8260', 'c4ae84', 'dccaa0', 'ecdfbe', 'f6edd4', 'fcf7e8')


def sheet(x, y, seed=11):
    """A spot of cheap paper: nearly even, with a fibre here and there, slantwise, and a cloudy place."""
    c = blend(PAPER[7], PAPER[6], 0.18 + (_hash(x // 9, y // 7, seed + 3) % 5) * 0.05)
    cx, cy = x // 8, y // 6
    ox, oy, way = _hash(cx, cy, seed) % 5, _hash(cx, cy, seed + 1) % 4, 1 if _hash(cx, cy, seed + 2) % 2 else -1
    dx, dy = x % 8 - ox, y % 6 - oy
    if 0 <= dx < 4 and dy == (dx // 2) * way and _hash(cx, cy, seed + 5) % 3:
        c = blend(c, PAPER[5] if _hash(cx, cy, seed + 6) % 4 else PAPER[4], 0.55)
    return c


@pic('gui/waking_note')
def note():
    """0,0: a sheet of paper torn out of a book, 64 by 64, an edge of twenty: torn along the left side, one corner turned down, creased where it was folded."""
    img = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    side = 64
    # (the edge that is drawn out over and over, from 20 to 43, has to end as it begins)
    torn = [2, 1, 2, 3, 2, 1, 1, 2, 3, 3, 2, 1, 0, 1, 2, 2, 3, 2, 1, 2] + [2, 3, 2, 1, 1, 0, 1, 2, 3, 2, 2, 1, 2, 3, 3, 2, 1, 1, 0, 1, 2, 3, 2, 2] + [2, 1, 1, 2, 3, 2, 1, 0, 1, 2, 2, 3, 2, 1, 1, 2, 3, 2, 1, 2]
    for y in range(side):
        for x in range(side):
            left = torn[y]
            if x < left or y == 0 or y == side - 1 or x == side - 1:
                continue
            # the corner that is turned down
            if x - (side - 1) + 11 > y + 0:
                continue
            c = sheet(x, y)
            if x == left:
                c = PAPER[7]
            elif x == left + 1:
                c = blend(c, PAPER[4], 0.5)
            if y == 1:
                c = blend(c, PAPER[8], 0.7)
            if y == side - 2 or x == side - 2:
                c = blend(c, PAPER[2], 0.75)
            elif y == side - 3 or x == side - 3:
                c = blend(c, PAPER[4], 0.45)
            img.putpixel((x, y), c)
    # the shade under the sheet, and its outline
    solid = img.copy()
    for y in range(side):
        for x in range(side):
            if solid.getpixel((x, y))[3]:
                continue
            by = [(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + dx < side and 0 <= y + dy < side]
            if any(solid.getpixel(q)[3] for q in by):
                img.putpixel((x, y), blend(PAPER[0], PAPER[1], 0.35))
    # what is turned down: the back of the sheet, darker, with its own edge
    for y in range(1, 11):
        for x in range(side - 11, side - 1):
            if x - (side - 1) + 11 <= y and x - (side - 12) <= 10 and y <= 10 and x - (side - 1) + 11 > y - 11 and x <= side - 2:
                d = y - (x - (side - 1) + 11)
                if x >= side - 11 and d >= 0 and x - (side - 11) >= 0 and y <= 10:
                    c = PAPER[3] if d > 1 else PAPER[6]
                    if y == 10 or x == side - 11:
                        c = PAPER[1]
                    img.putpixel((x, y), c)
    return img


@pic('entity/waking_note')
def note_small():
    """The same as it lies on a table: twelve by sixteen, written over, the rest of the picture empty."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    ink = tones('4a1826', '74293b', '9c5a62', n=4)
    rows = ['.PPPPPPPPP..', '.PPPPPPPPPd.', 'PPPPPPPPPPdd', '.PIiIPIiPPPP', 'PPPPPPPPPPPP', '.PPIiIiPiIPP', '.PPPPPPPPPPP', 'PPIiPIiIPPPP', '.PPPPPPPPPPP', '.PPIPIiIiPPP', 'PPPPPPPPPPPP', '.PIiIPiPPPPP', '.PPPPPPPPPPP', 'PPPIiIPPPPPP', '.PPPPPPPPPPP', '.EEEEEEEEEEE']
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch == '.':
                continue
            c = sheet(x * 3, y * 3) if ch == 'P' else PAPER[3] if ch == 'd' else PAPER[2] if ch == 'E' else blend(ink[1 if ch == 'I' else 2], PAPER[6], 0.12)
            if ch == 'P' and x == 11:
                c = blend(c, PAPER[2], 0.5)
            img.putpixel((x, y), c)
    return img


# what he is under what he has of one: linen, a darker edge to every piece of it, and long red stitches along the seams
SACK = [rgb(c) for c in ('97856a', 'b8a686', 'cfbf9f', 'e0d3b6')]


def unpicked(regions, art=None):
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    seam = [rgb('7c2c3e'), rgb('a8485a')]
    for n, (u, v, w, h, y0, y1) in enumerate(regions):
        for y in range(y0, y1):
            for x in range(w):
                c = SACK[2 + clumps(u + x, v + y, 11, 2.4, 0.30, 0.68)]
                if x in (0, w - 1) and w > 2: c = seam[0] if (y + n) % 4 in (1, 2) and x == 0 else SACK[0 if y % 4 == 3 else 1]
                if y == y0 and y0 > 0 or y == y1 - 1 and y1 < h: c = seam[1] if (x + n) % 4 in (1, 2) else SACK[0]
                img.putpixel((u + x, v + y), c)
    if art:
        for (x, y), c in art([seam[0], seam[1], seam[1], seam[0]]).items():
            img.putpixel((x, y), c)
    return img


def _limb(u, v, y0, y1, ends):
    """An arm or a leg of a skin, from this row of it to that: the four long sides, and the end that goes with them."""
    out = [(u + k * 4, v + 4, 4, 12, y0, y1) for k in range(4)]
    if 'top' in ends:
        out.append((u + 4, v, 4, 4, 0, 4))
    if 'end' in ends:
        out.append((u + 8, v, 4, 4, 0, 4))
    return out


UNPICKED = {
    # the hair and the crown of the head; the face is still there
    'head': lambda: unpicked([(8, 0, 8, 8, 0, 8), (0, 8, 8, 8, 0, 8), (16, 8, 8, 8, 0, 8), (24, 8, 8, 8, 0, 8), (8, 8, 8, 8, 0, 2)]),
    'chest': lambda: unpicked([(20, 16, 8, 4, 0, 4), (16, 20, 4, 12, 0, 12), (20, 20, 8, 12, 0, 12), (28, 20, 4, 12, 0, 12), (32, 20, 8, 12, 0, 12)] + _limb(40, 16, 0, 4, 'top') + _limb(32, 48, 0, 4, 'top'),
        lambda t: {(23 + (k % 2), 22 + k): t[1] for k in range(0, 9, 2)}),
    'legs': lambda: unpicked([(28, 16, 8, 4, 0, 4)] + _limb(0, 16, 0, 8, 'top') + _limb(16, 48, 0, 8, 'top')),
    'feet': lambda: unpicked(_limb(0, 16, 8, 12, 'end') + _limb(16, 48, 8, 12, 'end')),
    'arm_right': lambda: unpicked(_limb(40, 16, 4, 12, 'end')),
    'arm_left': lambda: unpicked(_limb(32, 48, 4, 12, 'end')),
    # three crosses over the lips
    'mouth': lambda: unpicked([], lambda t: dict([((x, 14), t[0]) for x in range(10, 14)] + [((x, y), t[1]) for x in (10, 12) for y in (13, 15)] + [((x, y), t[2]) for x in (11, 13) for y in (13, 15)])),
    # nothing: the weave, and one long seam from the brow to the chin
    'face': lambda: unpicked([(8, 8, 8, 8, 0, 8), (16, 0, 8, 8, 0, 8), (0, 8, 8, 8, 0, 8), (16, 8, 8, 8, 0, 8)], lambda t: {(11 + (1 if y % 3 == 1 else 0), 8 + y): t[1 if y % 2 else 0] for y in range(1, 8)}),
}
for _name, _f in UNPICKED.items():
    pic('entity/waking_unpicked/' + _name)(_f)


# ------------------------------------------------------------------ in the air
def small(rows, pal):
    rows = rows.strip('\n').split('\n')
    img = Image.new('RGBA', (8, 8), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.':
                img.putpixel((x, y), pal[ch])
    return img


STITCH = {'a': rgb('fff6cc'), 'b': rgb('f6cf62'), 'c': rgb('c98a22'), 'd': rgb('6b3f10', 210)}


@pic('particle/waking_stitch_0')
def stitch0():
    return small("""
........
.ab...ab
.bbb.bbc
..bbbbc.
...abc..
..bbbbc.
.bbcdbbc
.cc...cc""", STITCH)


@pic('particle/waking_stitch_1')
def stitch1():
    return small("""
........
......ab
.....abc
....abc.
...abc..
..abc...
.abc....
.cc.....""", STITCH)


LEAF = {'a': (255, 255, 255, 255), 'b': (222, 222, 222, 255), 'c': (182, 182, 182, 255), 'd': (138, 138, 138, 255)}


@pic('particle/waking_leaf_0')
def leaf0():
    return small("""
........
.....ab.
...aabb.
..aabcb.
..abcbb.
..bcbb..
.cbb....
.d......""", LEAF)


@pic('particle/waking_leaf_1')
def leaf1():
    return small("""
........
..ab....
.aabb...
.abcbb..
..bbcbb.
...bbcb.
....bbc.
.......d""", LEAF)


@pic('particle/waking_leaf_2')
def leaf2():
    return small("""
........
........
..aaab..
.aabbbb.
dcccbbbb
.bbbbcc.
..bbcc..
........""", LEAF)


def wisp(rows):
    img = Image.new('RGBA', (8, 8), (0, 0, 0, 0))
    for y, r in enumerate(rows.strip('\n').split('\n')):
        for x, ch in enumerate(r):
            if ch != '.':
                img.putpixel((x, y), (255, 252, 246, {'a': 70, 'b': 130, 'c': 190}[ch]))
    return img


@pic('particle/waking_steam_0')
def steam0():
    return wisp("""
...a....
..ab....
..bca...
...bca..
...abb..
..abca..
..bca...
...a....""")


@pic('particle/waking_steam_1')
def steam1():
    return wisp("""
....a...
...bba..
...cba..
..abb...
..bca...
...bba..
....ba..
........""")


if __name__ == '__main__':
    only = sys.argv[1:]
    for path, f in PICS.items():
        if not only or path.split('/')[-1] in only:
            save(f(), path + '.png')
    print('waking:', len(PICS) if not only else only, 'pictures')
