"""The pieces of the floors above the twentieth number: sheets on a line, doors that are not ripe, what grows in the winter garden. Read by hotel_pieces.py at its end, in its names."""

# ================================================================================================ sheets on a line
def linen(r, x0, base, foot=False, slant=0.0):
    """A clean sheet as it hangs: two broad folds in sixteen pixels, the light through it, a hem with a double seam."""
    prof = (0.2, 0.7, 1.0, 0.9, 0.4, -0.2, -0.9, -1.2, -0.7, 0.0, 0.5, 0.8, 0.6, 0.1, -0.5, -0.4)
    def f(img, x, y, w, h, side='north', seed=0):
        for j in range(h):
            for i in range(w):
                t = base + prof[int(i + x0 + slant * j) % 16]
                if side in ('east', 'west'):
                    t = base - 1.4
                if side in ('up', 'down'):
                    t = base + 1.0 if side == 'up' else base - 2.6
                if foot and side not in ('up', 'down'):
                    k = h - 1 - j                                         # rows from the hem up: the turned edge, its seam, the cloth thinner where it is single again
                    t += (0.9, 0.3, -1.3, 0.5, -0.6)[k] if k < 5 else 0.0
                    if k == 2 and (i + x0) % 2:
                        t += 1.1
                put(img, x + i, y + j, tone(r, round(max(0.0, min(10.0, t)) * 2) / 2))
    return Mat(f, None)

def _base(d):
    return {'white': 8.6, 'black': 4.0, 'gray': 5.0, 'light_gray': 7.0, 'yellow': 7.0, 'light_blue': 7.0, 'pink': 7.2, 'lime': 6.6}.get(d, 5.6)

@piece('sheet', True, whole={}, hem={'foot': True}, apart={'apart': True}, apart_hem={'apart': True, 'foot': True})
def sheet_(name, d, foot=False, apart=False):
    """Linen from side to side; or pushed to both sides by somebody who has just gone through."""
    p = Piece(name, 64, 301)
    r, b = DYE[d], _base(d)
    y0 = 3 if foot else 0
    if not apart:
        for x0, x1, z in ((0, 5, 7.4), (5, 8, 7.9), (8, 13, 7.5), (13, 16, 8.0)):
            p.box((x0, y0, z), (x1, 16, z + 0.9), linen(r, x0, b, foot), skip=('up',), seed=x0)
    else:
        for x0, x1, z, by in ((0, 2, 6.6, 0.4), (2, 4, 7.8, -0.4), (4, 5, 7.0, 0.7), (11, 12, 7.0, 0.6), (12, 14, 7.9, -0.5), (14, 16, 6.7, 0.3)):
            p.box((x0, y0, z), (x1, 16, z + 1.4), linen(r, x0 * 3, b + by, foot), skip=('up',), seed=x0)
    return p

@piece('sheet_line')
def sheet_line(name):
    """The line it hangs from, and three pegs."""
    p = Piece(name, 32, 303)
    rope = tones('5a4630', '7e6648', 'a48c68', 'c6b08a', 'e2d0ac', 'f6ead0', n=11)
    def twist(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, tone(rope, 6.5 if (i + j) % 3 else 3.5))
    p.box((0, 14.6, 7.6), (16, 15.4, 8.4), Mat(twist, ('rope',)))
    for x in (1.5, 7.2, 13):
        p.box((x, 12.4, 6.9), (x + 1, 15.8, 7.7), m_wood(WOOD['cream'], 5.5, name='peg')); p.box((x, 12.4, 8.3), (x + 1, 15.8, 9.1), m_wood(WOOD['cream'], 4.5, name='peg2'))
        p.box((x - 0.1, 14.0, 6.8), (x + 1.1, 14.4, 9.2), m_brass(5.0), skip=('up',))
    return p

# ================================================================================================ the rod of a chandelier, where water stands under the ceiling
@piece('water_rod', **{'': {'end': False}, 'end': {'end': True}})
def water_rod(name, end):
    p = Piece(name, 32, 349)
    p.box((7.5, 0, 7.5), (8.5, 16, 8.5), brass, skip=('up', 'down'))
    if end:
        p.box((6, 14.5, 6), (10, 16, 10), brass)
    return p

# ================================================================================================ linen that has been folded
def folded(r, base, border=None, seed_=0, key=None):
    """One folded sheet of a pile. To the north lies the fold itself, round and whole; to the other sides the layers are open; on top a crease goes across. border: a ramp and a tone for the stripe woven into a towel."""
    def f(img, x, y, w, h, side='north', seed=0):
        for j in range(h):
            for i in range(w):
                q, t = r, base
                if side == 'up':
                    t += 0.9 if j == h - 1 else -1.1 if i == w // 2 else 0.5 if i == w // 2 + 1 else 0.0         # (the picture of a top has its north at its foot)
                    t += 0.6 if i == 0 else -0.9 if i == w - 1 else 0.0
                    t += -0.6 if j == 1 and i % 2 else 0.0
                elif side == 'down':
                    t -= 3.0
                elif side == 'north':
                    v = (j + 0.5) / h
                    t += 1.4 - 1.0 * v - (3.4 if j == h - 1 else 0.0) - (0.8 if i in (0, w - 1) else 0.0)
                    t -= 0.6 if _hash(i + seed_ * 3, 5, 907) > 0.84 and 0 < j < h - 1 else 0.0
                else:
                    t += 0.8 if j == 0 else -4.2 if j == h - 1 else -2.0 if j % 2 else 0.3
                    t -= 0.5 if _hash(i // 3, j + seed_ * 5, 911) > 0.7 else 0.0
                if border and side in ('north', 'up') and i in (w - 4, w - 3, w - 1 - 5):
                    q, t = border[0], border[1] + t - base - (0.0 if i != w - 3 else 0.8)
                put(img, x + i, y + j, tone(q, round(max(0.0, min(10.0, t)) * 2) / 2))
    return Mat(f, key)

@piece('linen', True, a={'n': 0}, b={'n': 1}, c={'n': 2})
def linen_pile(name, d, n):
    """A block of folded linen: two piles as the laundress has laid them, no fold quite over the other; some white, some in the colour of the house."""
    p = Piece(name, 64, 351 + n)
    own, b = (DYE[d], _base(d)) if d != 'white' else (tones('9a8668', 'b8a484', 'd4c3a4', 'e8dabe', 'f4ead4', 'fcf6e8', n=11), 7.6)
    white = (LINEN, 7.6)
    # each pile from the floor up: how thick a fold is, whose colour it has, how far it is off to the side and to the back
    piles = (
        ((0.3, 7.7, ((4, 0, 0.2, 0.0), (3, 1, -0.2, 0.4), (3, 0, 0.1, 0.1), (3, 2, -0.1, 0.5), (3, 0, 0.2, 0.2))), (8.2, 15.7, ((3, 0, 0.0, 0.3), (3, 2, 0.2, 0.0), (4, 1, -0.2, 0.4), (3, 0, 0.1, 0.1), (3, 1, 0.0, 0.5)))),
        ((0.3, 7.7, ((3, 1, 0.0, 0.3), (4, 0, 0.2, 0.0), (3, 2, -0.2, 0.4), (3, 1, 0.1, 0.1), (3, 0, -0.1, 0.4))), (8.2, 15.7, ((4, 0, -0.1, 0.2), (3, 0, 0.2, 0.5), (3, 1, 0.0, 0.0), (3, 0, -0.2, 0.4), (3, 2, 0.1, 0.2)))),
        ((0.4, 15.6, ((5, 1, 0.0, 0.2), (4, 0, 0.2, 0.0), (4, 1, -0.2, 0.4), (3, 0, 0.0, 0.1))),),
    )[n]
    for k, (x0, x1, folds_) in enumerate(piles):
        y = 0
        for q, (h, whose, dx, dz) in enumerate(folds_):
            r, base = (own, b) if whose == 1 else white
            last = q == len(folds_) - 1                                   # (of those beneath it one sees no more than a lip, and one picture does for all of them)
            p.box((x0 + dx, y, 0.6 + dz), (x1 + dx, y + h, 15.2 + dz), folded(r, base, (own, max(1.5, b - 1.0)) if whose == 2 else None, q + k * 7 + n * 13), skip=() if q == 0 else ('down',),
                  mats={} if last else {'up': folded(r, base - 0.8, key=f'lip{whose == 1}')})
            y += h
    return p

# ================================================================================================ doors that are not ripe
UNRIPE = (tones('10260c', '1e4014', '34601e', '55842c', '80a844', 'b0ca70', 'dce8a8', n=11), tones('281e08', '44380e', '6c6018', '988a2a', 'beb04a', 'dcd07c', 'f2ecb4', n=11), WOOD['walnut'])

@piece('bud', small={'n': 0}, middle={'n': 1}, large={'n': 2})
def bud(name, n):
    """A door on its bough: green and no larger than a hand, then yellow, then nearly a door."""
    p = Piece(name, 64, 311 + n)
    r = UNRIPE[n]
    w, h, d = ((3, 7, 1.0), (4.5, 11, 1.5), (6, 13, 2.0))[n]
    x0, x1, y0, y1 = 8 - w, 8 + w, 14 - h, 14
    m = m_wood(r, 5.0, name=f'bud{n}')
    p.box((x0, y0, 8 - d), (x1, y1, 8 + d), m, over={s: bud_face(r, n) for s in ('north', 'south')})
    k = max(1, n)
    p.box((x1 - 1.6 - k * 0.3, y0 + h * 0.42, 8 - d - 0.7), (x1 - 0.9, y0 + h * 0.42 + 0.8 + k * 0.2, 8 + d + 0.7), brass)
    # its stalk, and the leaves it has not lost yet
    stalk = m_wood(tones('1c2a0e', '30441a', '4c6428', '708642', '9aa868', n=11), 5.0, name='stalk')
    p.box((7.5, 14, 7.5), (8.5, 16, 8.5), stalk, skip=('up', 'down'))
    p.cutout = True
    def leaf(img, x, y, ww, hh):
        art_ = ".ll....\nlLLl...\nlLDLll.\n.lLDLLl\n..lLDLl\n....ll." if n < 2 else ".ll....\nlLLl...\n.lLDl..\n..lll.."
        rows(img, x, y, art_, {'l': (LEAF, 5.5), 'L': (LEAF, 7.0), 'D': (LEAF, 4.0)})
    p.sheet((8.2, 10, 8 - d - 0.4), (15.2, 16, 8 - d - 0.4), leaf, ('north', 'south'), turn=((8.2, 14, 8 - d - 0.4), 'z', -22.5))
    p.sheet((0.8, 10, 8 + d + 0.4), (7.8, 16, 8 + d + 0.4), leaf, ('south', 'north'), turn=((7.8, 14, 8 + d + 0.4), 'z', 22.5))
    return p

def bud_face(r, n):
    """Two fields and a plate without a number: the older the more of a door."""
    def f(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                e = min(i, j, w - 1 - i, h - 1 - j)
                put(img, x + i, y + j, tone(r, (6.4 if i == 0 or j == 0 else 3.4) if e == 0 else 5.2 + grain_at(i, j, 5 + n, 'y', 4, 0.5)))
        if n:
            q = h // 2
            for a, b in ((2, q - 1), (q + 1, h - 2)):
                for j in range(a, b + 1):
                    for i in range(2, w - 2):
                        edge = i in (2, w - 3) or j in (a, b)
                        put(img, x + i, y + j, tone(r, (3.6 if i == 2 or j == a else 6.8) if edge else 5.6))
        if n == 2:
            for i in range(4, w - 4):
                put(img, x + i, y + 4, tone(BRASS, 7.0 - (i - 4) * 0.4)); put(img, x + i, y + 5, tone(BRASS, 5.0 - (i - 4) * 0.3))
    return f

# ================================================================================================ what grows on the walls of the winter garden
@piece('ivy', thin={'n': 0}, thick={'n': 1}, bloom={'n': 2})
def ivy(name, n):
    """Ivy on a wall: hangs on it by its back, goes on into whatever is above and beneath. Some of it flowers, white and lilac."""
    p = Piece(name, 64, 331 + n, cutout=True)
    def cover(img, x, y, w, h, part=0):
        s = 340 + n * 7 + part
        stem = tones('24180c', '3a2814', '54401f', '74602f', '988646', n=11)
        for k, (x0, sway) in enumerate(((3, 1.6), (8, -1.4), (13, 1.2))):
            if n == 0 and k == 1 and part:
                continue
            for j in range(h):
                put(img, x + int(round(x0 + math.sin((j + k * 5) / 16.0 * 2 * math.pi) * sway)) % w, y + j, tone(stem, 4.5 + (j % 5 == 0)))
        many = (13, 24, 20)[n] - part * 6
        for q in range(many):
            cx, cy = int(_hash(q, 1, s) * 16), int(_hash(q, 2, s) * 16)
            big = _hash(q, 3, s) > 0.45
            t = 4.0 + _hash(q, 4, s) * 2.6 + (0.8 if cy < 6 else 0.0)
            shape = ((0, 0, 1.0), (1, 0, 0.6), (-1, 0, 0.8), (0, 1, -0.4), (0, -1, 1.4), (1, 1, -1.2), (-1, 1, -0.8)) if big else ((0, 0, 0.8), (1, 0, 0.2), (0, 1, -0.8))
            for dx, dy, by in shape:
                put(img, x + (cx + dx) % w, y + (cy + dy) % h, tone(LEAF, max(1.0, min(9.5, round((t + by) * 2) / 2))))
        if n == 2 and not part:
            for q in range(4):
                cx, cy = 2 + int(_hash(q, 7, s) * 12), 2 + int(_hash(q, 8, s) * 12)
                c = DYE['white'] if q % 2 else DYE['purple']
                for dx, dy, by in ((0, -1, 0.6), (-1, 0, 0.0), (1, 0, -0.6), (0, 1, -1.2)):
                    put(img, x + (cx + dx) % w, y + (cy + dy) % h, tone(c, 8.6 + by))
                put(img, x + cx, y + cy, tone(BRASS, 8.0))
    p.sheet((0, 0, 15.6), (16, 16, 15.6), lambda img, x, y, w, h: cover(img, x, y, w, h, 0), ('north', 'south'))
    if n:
        p.sheet((0, 0, 14.4), (16, 16, 14.4), lambda img, x, y, w, h: cover(img, x, y, w, h, 1), ('north', 'south'))
    return p

# ================================================================================================ rain that has been stopped
def m_water(base, alpha=168, deep=('0e2440', '1c4066', '34648e', '5a8cb4', '8cb6d4', 'c4e0f0', 'f6fcff')):
    """Water one can see into: dark at its foot, bright where the light goes in, a white spark near its upper left."""
    r = tones(*deep, n=11)
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                u, v = (i + 0.5) / w, (j + 0.5) / h
                t = base + (0.6 - v) * 2.4 + (0.45 - u) * 1.2
                if side == 'up':
                    t = base + 2.2 - (u + v - 1.0) * 1.4
                elif side == 'down':
                    t = base - 2.6 + (abs(u - 0.5) + abs(v - 0.5)) * 1.6
                e = min(i, j, w - 1 - i, h - 1 - j)
                a = alpha + (54 if e == 0 else 0)
                spark = side != 'down' and w > 4 and h > 4 and (i, j) in ((2, 2), (3, 2), (2, 3))
                if spark:
                    t, a = 9.6, 236
                if side not in ('up', 'down') and w > 6 and h > 6 and (i, j) in ((w - 3, h - 3), (w - 4, h - 3), (w - 3, h - 4)):
                    t, a = base + 2.6, alpha + 34
                c = tone(r, max(0.0, min(10.0, round(t * 2) / 2)))
                put(img, x + i, y + j, (c[0], c[1], c[2], min(255, a)))
    return Mat(f, ('water', base, alpha, deep))

@piece('drop')
def drop(name):
    """One drop, as wide as a chair: round as far as boxes can be, flat enough on top to stand on. There is a little light in it, that of the hour when it stopped."""
    p = Piece(name, 64, 351)
    w = m_water(5.4, 176, ('0a2c66', '1a549e', '3484d2', '5cb0ee', '94d6fa', 'ccf0ff', 'ffffff'))
    p.box((2, 4, 2), (14, 12, 14), w); p.box((4, 1.5, 4), (12, 4, 12), w, skip=('up',)); p.box((3.5, 12, 3.5), (12.5, 14, 12.5), w, skip=('down',))
    p.box((1, 6, 4), (2, 10.5, 12), w, skip=('east',)); p.box((14, 6, 4), (15, 10.5, 12), w, skip=('west',)); p.box((4, 6, 1), (12, 10.5, 2), w, skip=('south',)); p.box((4, 6, 14), (12, 10.5, 15), w, skip=('north',))
    return p

@piece('drizzle', a={'n': 0}, b={'n': 1}, c={'n': 2})
def drizzle(name, n):
    """The small drops between the large ones: threads of water that hang where they were."""
    p = Piece(name, 32, 361 + n)
    w = m_water(6.5, 196)
    for k in range(6):
        x, y, z, ln = (_hash(k, q, 371 + n) for q in (1, 2, 3, 4))
        x, y, z, ln = round(1 + x * 13.4, 2), round(y * 12, 2), round(1 + z * 13.4, 2), round(1.4 + ln * 2.8, 2)
        p.box((x, y, z), (x + 0.6, min(16.0, y + ln), z + 0.6), w, shade=False, seed=0)
    return p

# ================================================================================================ inside of a picture everything is flat
WET = lambda r, t: tone(r, max(0.0, min(10.0, round(t * 2) / 2)))
def daubed(img, x0, y0, w, h, seed, shape):
    """A thing painted with a broad brush: shape(u, v) gives (ramp, tone) or None in the thing's own sixteenths; the strokes run aslant, and their ends are thick."""
    for j in range(h):
        for i in range(w):
            k = _hash((i + j) // 3, (j - i) // 2, seed)
            q = shape(i + (0.7 if k > 0.8 else 0.0), j + (0.6 if k < 0.2 else 0.0))
            if q:
                put(img, x0 + i, y0 + j, WET(q[0], q[1] + (1.0 if k > 0.86 else -0.8 if k < 0.14 else 0.0)))

def _flat_thing(n):
    """Six things of a room as they are in a picture, two blocks high at the most: an armchair, a lamp on a stand, a palm, a table with a vase, a gentleman, a door."""
    R_, B_, G_, K_, L_, P_, U_ = DYE['red'], BRASS, LEAF, DYE['black'], WARM, PAPER, DYE['purple']
    inside = lambda a, b, c, d: (lambda i, j: a <= i < c and b <= j < d)
    def shape(i, j):                                                      # i 0..15, j 0..31 from the top
        if n == 0:                                                        # (its lines are drawn with the point of the brush, dark, as he does who has only one red)
            if j >= 30 and (2 <= i < 3.6 or 12.4 <= i < 14):
                return WOOD['mahogany'], 2.0
            if inside(1, 21, 4.4, 30)(i, j) or inside(11.6, 21, 15, 30)(i, j):
                return (R_, 1.6) if (3.6 <= i < 4.4 or 11.6 <= i < 12.4) else (R_, 8.0 if j < 23 else 5.4 - (j - 23) * 0.22)
            if inside(4.4, 24, 11.6, 27)(i, j):
                return R_, 8.4 - (j - 24) * 0.9
            if inside(4.4, 27, 11.6, 30)(i, j):
                return R_, 3.4 if j >= 28 else 1.8
            top = 14.0 + ((i - 8) / 6.0) ** 2 * 3.4
            if 2.6 <= i < 13.4 and top <= j < 24:
                return (R_, 7.6) if j < top + 1.2 else (R_, 2.2) if abs(i - 8) < 0.6 and j % 4 < 2 else (R_, 5.4 - (j - 17) * 0.24 - abs(i - 7) * 0.12)
            return None
        if n == 1:
            if 2 <= j < 10 and abs(i - 7.5) < 2.4 + (j - 2) * 0.48:
                return L_, 8.6 - abs(i - 6.5) * 0.5
            if 10 <= j < 29 and abs(i - 7.5) < 1.0:
                return B_, 6.0 - (0.8 if i > 7.5 else 0.0)
            return (B_, 4.6) if j >= 29 and abs(i - 7.5) < 4.0 else None
        if n == 2:
            for a, ln in ((-1.25, 9.5), (-0.7, 9.0), (-0.1, 10.0), (0.5, 9.0), (1.1, 9.5)):
                dx, dy = i - 7.5, 12 - j
                along = dx * math.sin(a) + dy * math.cos(a); off = abs(dx * math.cos(a) - dy * math.sin(a) + along * along * 0.022 * (1 if a > 0 else -1))
                if 0 < along < ln and off < 1.7 - along * 0.13:
                    return G_, 6.6 - off * 1.5 + along * 0.1
            if 11 <= j < 23 and abs(i - 7.5) < 0.9:
                return WOOD['walnut'], 5.0
            return (DYE['orange'], 5.6 - abs(i - 6) * 0.3) if 23 <= j < 31 and abs(i - 7.5) < 4.6 - (j - 23) * 0.25 else None
        if n == 3:
            for cx, cy, c in ((5, 9, DYE['pink']), (8, 6, DYE['white']), (10.5, 9, DYE['yellow']), (7.5, 11, DYE['magenta'])):
                if math.hypot(i - cx, j - cy) < 2.3:
                    return c, 7.6 - (j - cy) * 0.7
            if 9 <= j < 13 and abs(i - 7.5) < 3.4:
                return G_, 5.0
            if 13 <= j < 19 and abs(i - 7.5) < 2.2 + math.sin((j - 13) / 6 * math.pi) * 1.1:
                return DYE['light_blue'], 7.4 - abs(i - 6) * 0.7
            if 19 <= j < 21 and 1 <= i < 15:
                return WOOD['walnut'], 7.0
            return (WOOD['walnut'], 4.6) if j >= 21 and (2 <= i < 3.6 or 12.4 <= i < 14) else None
        if n == 4:
            if 1 <= j < 5 and abs(i - 7.5) < 3.0 or 5 <= j < 6.4 and abs(i - 7.5) < 4.6:
                return K_, 3.4
            if 6 <= j < 12 and abs(i - 7.5) < 2.8:
                return P_, 7.0 - abs(i - 6.5) * 0.4                       # no face: the painter has left it for later
            if 12 <= j < 22 and abs(i - 7.5) < 4.6 - (12.6 - j if j < 13 else 0.0):
                return (LINEN, 8.0) if abs(i - 7.5) < 1.1 and j < 18 else (K_, 3.8 - (0.8 if i > 9 else 0.0))
            return (K_, 2.8) if 22 <= j and (4.4 <= i < 7 or 8 <= i < 10.6) else None
        if not (1 <= i < 15 and j >= 2):
            return None
        if i < 2.4 or i >= 13.6 or j < 3.4:
            return WOOD['mahogany'], 7.0
        if math.hypot(i - 12, j - 18) < 1.2:
            return B_, 8.4
        if (4 <= i < 12) and (5 <= j < 14 or 20 <= j < 29) and (min(i - 4, 11.9 - i) < 1 or min(abs(j - 5), abs(j - 13.4), abs(j - 20), abs(j - 28.4)) < 1):
            return WOOD['mahogany'], 3.0
        return WOOD['mahogany'], 5.0
    return shape

for _k in range(6):
    def _flat(k):
        def f(name):
            p = Piece(name, 64, 381 + k, cutout=True)
            shape = _flat_thing(k)
            p.sheet((0, 0, 8), (16, 32, 8), lambda img, x, y, w, h: daubed(img, x, y, w, h, 391 + k, shape), ('north', 'south'), shade=False)
            # its back: raw canvas on a lath, as scenery has
            return p
        return f
    ALL[f'flat_{_k}'] = (_flat(_k), {}, False)

if __name__ == '__main__':
    print('read by hotel_pieces.py')
