"""The pieces of the floors above the sixtieth number: suitcases as large as houses and what hangs in them, bell-pulls, clocks as tall as a man, the marble of the ballroom. Read by
hotel_pieces.py at its end, in its names."""

# ================================================================================================ leather
# Five hides, and for each the hide of its straps, its thread and what is stamped into it
HIDE = {
    'tan': tones('2a1608', '4a2a12', '6a401e', '8a5c2e', 'aa7e42', 'c8a264', 'e4c896', n=11),
    'oxblood': tones('1c060a', '360c12', '54161a', '702626', '8c3e34', 'ac624e', 'cc9078', n=11),
    'green': tones('08140e', '12261a', '1e3a28', '2e5238', '466c4e', '688c6c', '96b294', n=11),
    'navy': tones('080c1a', '12182e', '1e2746', '2e395e', '46537a', '68769a', '98a4c2', n=11),
    'black': tones('08060a', '141116', '221e26', '322e38', '464250', '625e6e', '8a8694', n=11),
}
STRAP = {'tan': HIDE['oxblood'], 'oxblood': HIDE['tan'], 'green': HIDE['tan'], 'navy': HIDE['tan'], 'black': HIDE['oxblood']}
SEAM = tones('6a5638', '8c7650', 'b09a70', 'd0bc92', 'e8d8b4', 'f8eed4', n=11)

def binding(c, along):
    """A strap sewn on along an edge: rounded, with a seam near both of its rims. along: which way it runs on the picture."""
    r = STRAP[c]
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                a, b = (i, j) if along == 'x' else (j, i)
                n = h if along == 'x' else w
                v = (b + 0.5) / n
                t = 6.2 - abs(v - 0.36) * 5.0 + (0.6 if side == 'up' else -0.8 if side == 'down' else 0.0)
                if n >= 3 and b == n // 2 and a % 4 in (1, 2):            # the thread: two stitches out of four pixels lie on top
                    put(img, x + i, y + j, tone(SEAM, 7.0 if a % 4 == 1 else 5.0)); continue
                if n >= 3 and b == n // 2:
                    t -= 1.6
                t += -0.5 if _hash(a // 3, b, seed + 7) > 0.8 else 0.0
                put(img, x + i, y + j, tone(r, max(0.0, min(10.0, round(t * 2) / 2))))
    return Mat(f, ('binding', c, along))

def hide(c, seed=0, base=5.0):
    """Leather that has travelled: a quiet grain, creases that run out, here and there a scratch gone dark."""
    r = HIDE[c]
    def f(img, x, y, w, h, side, s):
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, tone(r, hide_at(x + i, y + j, seed) + base - 5.0))
    return Mat(f, ('hide', c, seed, base))

def hide_at(x, y, seed):
    """The tone of the leather at a place of a tile of sixteen that goes on into the next on all four sides."""
    t = 5.0 + (nz(x, y, 501 + seed, 5, 5) - 0.5) * 2.6 + (nz(x, y, 507 + seed, 2, 2) - 0.5) * 1.3
    k = _hash(x % 16, y % 16, 511 + seed)
    t += -0.8 if k < 0.07 else 0.6 if k > 0.95 else 0.0
    return max(2.5, min(7.5, round(t * 2) / 2))

def rivet(c):
    """A corner of brass: three rivets, a turned rim."""
    def f(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                e = min(i, j, w - 1 - i, h - 1 - j)
                put(img, x + i, y + j, tone(BRASS, (7.8 if i == 0 or j == 0 else 3.6) if e == 0 else 6.0 - (i + j) * 0.18))
        if w > 3 and h > 3:
            put(img, x + 1, y + 1, tone(BRASS, 9.0)); put(img, x + w - 2, y + h - 2, tone(BRASS, 2.4)); put(img, x + 2, y + 2, tone(BRASS, 3.0))
    return f

def edge_x(p, c, y, z, up, near_):
    """The binding of an edge that runs from left to right. up: whether it is the upper one, near_: whether it is the one to the north."""
    s = 1 if up else -1
    top = (y, y + 0.6) if up else (y - 0.6, y)
    za, zb = (z - 0.6, z + 3.4) if near_ else (z - 3.4, z + 0.6)
    p.box((0, top[0], za), (16, top[1], zb), binding(c, 'x'), skip=(('down',) if up else ('up',)))
    ya, yb = (y - 3.4, y) if up else (y, y + 3.4)
    za, zb = (z - 0.6, z) if near_ else (z, z + 0.6)
    p.box((0, ya, za), (16, yb, zb), binding(c, 'x'), skip=(('south',) if near_ else ('north',)) + (('up',) if up else ('down',)))

def _leather_edge(name, c):
    p = Piece(name, 64, 503)
    p.backs = False
    edge_x(p, c, 16, 0, True, True)
    return p

def _leather_post(name, c):
    p = Piece(name, 64, 505)
    p.backs = False
    p.box((-0.6, 0, -0.6), (3.4, 16, 0), binding(c, 'y'), skip=('south',)); p.box((-0.6, 0, 0), (0, 16, 3.4), binding(c, 'y'), skip=('east', 'north'))
    return p

def _leather_corner(name, c):
    p = Piece(name, 32, 507)
    p.backs = False
    b = m_brass(6.0)
    p.box((-0.9, 11.6, -0.9), (4.4, 16.9, 4.4), b, over={s: rivet(c) for s in ('north', 'west', 'up')})
    return p

for _c in HIDE:
    ALL[f'leather_{_c}_edge'] = (_leather_edge, {'c': _c}, False)
    ALL[f'leather_{_c}_post'] = (_leather_post, {'c': _c}, False)
ALL['leather_corner'] = (_leather_corner, {'c': None}, False)

def _leather_whole(name, c):
    """One block of it with all of its straps, for the hand: a suitcase of its own."""
    p = Piece(name, 128, 509)
    p.box((0, 0, 0), (16, 16, 16), hide(c))
    for up in (True, False):
        for near_ in (True, False):
            edge_x(p, c, 16 if up else 0, 0 if near_ else 16, up, near_)
    for x in (0, 16):
        for z in (0, 16):
            a, b = (x - 0.6, x + 3.4) if x == 0 else (x - 3.4, x + 0.6), (z - 0.6, z + 3.4) if z == 0 else (z - 3.4, z + 0.6)
            p.box((a[0], 0, -0.6 if z == 0 else 16), (a[1], 16, 0 if z == 0 else 16.6), binding(c, 'y'), skip=('south' if z == 0 else 'north', 'up', 'down'))
            p.box((-0.6 if x == 0 else 16, 0, b[0]), (0 if x == 0 else 16.6, 16, b[1]), binding(c, 'y'), skip=('east' if x == 0 else 'west', 'up', 'down'))
    br = m_brass(6.0)
    for x in (0, 16):
        for y in (0, 16):
            for z in (0, 16):
                lo = [-0.9 if v == 0 else 11.6 for v in (x, y, z)]
                p.box(lo, [v + 5.3 for v in lo], br, over={s: rivet(c) for s in ('north', 'west', 'up', 'south', 'east')})
    p.box((5, 4, -1.4), (11, 11, -0.0), br, over={'north': lock_face}, skip=('south',))
    return p
for _c in HIDE:
    ALL[f'leather_{_c}_whole'] = (_leather_whole, {'c': _c}, False)

def lock_face(img, x, y, w, h):
    """The plate of a lock: a keyhole in it, a rim round it."""
    for j in range(h):
        for i in range(w):
            e = min(i, j, w - 1 - i, h - 1 - j)
            put(img, x + i, y + j, tone(BRASS, (8.4 if i == 0 or j == 0 else 3.6) if e == 0 else 6.6 - (i + j) * 0.2))
    a, b = w // 2 - 1, h // 2 - 1
    put(img, x + a, y + b, tone(IRON, 0.5)); put(img, x + a + 1, y + b, tone(IRON, 0.5)); put(img, x + a, y + b + 1, tone(IRON, 1.0)); put(img, x + a, y + b + 2, tone(IRON, 1.0))

@piece('latch')
def latch(name):
    """The lock of a large suitcase: a plate, a hasp that comes down over it, a ring to pull it by."""
    p = Piece(name, 64, 513)
    p.box((3, 2, 15.2), (13, 14, 16), m_brass(5.0), skip=('south',), over={'north': lambda img, x, y, w, h: _plate(img, x, y, w, h)})
    p.box((5, 7, 14.4), (11, 13.4, 15.2), m_brass(6.5), skip=('south',), over={'north': lambda img, x, y, w, h: _hasp(img, x, y, w, h)})
    p.box((4.6, 12.4, 14.0), (11.4, 14, 15.2), m_brass(7.0), skip=('south',))
    for x in (3.8, 11.4):
        for y in (3, 12.2) if x == 0 else (3,):
            p.box((x, y, 14.8), (x + 0.8, y + 0.8, 15.2), m_brass(8.5), skip=('south',))
    p.box((6.2, 3.0, 14.2), (7, 6.6, 14.8), m_brass(6.0)); p.box((9, 3.0, 14.2), (9.8, 6.6, 14.8), m_brass(5.0)); p.box((6.2, 2.4, 14.2), (9.8, 3.2, 14.8), m_brass(6.5)); p.box((6.8, 6.2, 14.2), (9.2, 7.2, 15.2), m_brass(5.0), skip=('south',))
    return p

def _plate(img, x, y, w, h):
    for j in range(h):
        for i in range(w):
            e = min(i, j, w - 1 - i, h - 1 - j)
            if (i in (0, w - 1)) and (j in (0, h - 1)):
                put(img, x + i, y + j, CLEAR if False else tone(BRASS, 4.0)); continue
            put(img, x + i, y + j, tone(BRASS, (8.0 if i == 0 or j == 0 else 3.4) if e == 0 else (3.6 if i == 1 or j == 1 else 6.8) if e == 1 else 5.6 - (i + j) * 0.12))

def _hasp(img, x, y, w, h):
    for j in range(h):
        for i in range(w):
            e = min(i, w - 1 - i)
            put(img, x + i, y + j, tone(BRASS, (8.8 if i == 0 else 4.0) if e == 0 else 7.2 - abs(i - 2) * 0.6 - j * 0.2))
    put(img, x + 2, y + 2, tone(IRON, 0.5)); put(img, x + 3, y + 2, tone(IRON, 0.5)); put(img, x + 2, y + 3, tone(IRON, 1.0)); put(img, x + 3, y + 3, tone(IRON, 1.5)); put(img, x + 2, y + 4, tone(IRON, 1.0))

# the stacks: which cases they are of, from below, with the hide of each and how far it is off to the right and to the front
STACKS = (
    (('large', 'tan', 0, 0), ('medium', 'navy', 0.6, -0.4), ('small', 'oxblood', -0.8, 0.3)), (('large', 'oxblood', 0, 0), ('medium', 'green', -0.6, 0.4)), (('medium', 'green', 0, 0), ('small', 'tan', 0.8, -0.4)),
    (('large', 'navy', 0, 0), ('medium', 'tan', -0.4, 0.4), ('medium', 'oxblood', 0.6, -0.3)), (('large', 'black', 0, 0), ('small', 'oxblood', -1.2, 0.4)), (('large', 'green', 0, 0), ('large', 'oxblood', 0, -0.4)),
)
_CASE = {'large': (0, 2, 16, 11, 14), 'medium': (1, 3, 15, 7, 13), 'small': (3, 4, 13, 5, 12)}
def _stack(name, n, o):
    p = Piece(name, 256, 531 + n)
    y = 0
    for k, (size, c, dx, dz) in enumerate(STACKS[n]):
        x0, z0, x1, hh, z1 = _CASE[size]
        x0, x1 = max(0, x0 + dx), min(16, x1 + dx)
        p.name = f'{name}_{k}'                                                    # (each of its own leather)
        suitcase(p, x0, y, z0 + dz, x1, y + hh, z1 + dz, HIDE[c], o and k == len(STACKS[n]) - 1, size != 'small')
        y += hh
    p.name = name
    return p
for _n in range(6):
    for _o in (False, True):
        ALL[f'luggage_{_n}' + ('_open' if _o else '')] = (_stack, {'n': _n, 'o': _o}, False)

@piece('shelf')
def shelf(name):
    """Where cases are put: four slats of wood on two brackets of brass."""
    p = Piece(name, 64, 517)
    w = wood('walnut', 5.5)
    for z in (0.5, 4.5, 8.5, 12.5):
        p.box((0, 15, z), (16, 16, z + 3), w)
    for x in (2.5, 12):
        p.box((x, 14, 0.5), (x + 1.5, 15, 16), m_brass(6.0), skip=('up', 'south')); p.box((x, 9, 14.8), (x + 1.5, 14, 16), m_brass(5.5), skip=('up', 'south'))
        p.box((x + 0.25, 9.6, 8.8), (x + 1.25, 10.6, 15.6), m_brass(5.0), turn=((x + 0.75, 10.1, 15.2), 'x', 45), skip=('south',))
        p.box((x, 14, -0.1), (x + 1.5, 16.6, 0.6), m_brass(7.0))
    return p

# ================================================================================================ coats on a rail
FUR = tones('2a1a0e', '442c18', '644626', '866238', 'a8854f', 'caab74', 'e8d2a4', n=11)
CAMEL = tones('4a3018', '6c4a26', '906838', 'b28a52', 'cfa974', 'e6c89c', 'f6e4c6', n=11)
# the coats of one rail: how wide each hangs, its cloth, how far down it goes, whether it has a collar of fur or buttons, how far it stands out
_RAIL = (
    ((3.4, DYE['red'], 5, 'button', 0.0), (2.8, DYE['blue'], 2, '', 0.6), (3.6, CAMEL, 6, 'button', -0.5), (2.6, DYE['black'], 3, 'fur', 0.4), (3.2, DYE['green'], 7, '', 0.0)),
    ((3.0, DYE['gray'], 3, '', 0.4), (3.6, DYE['purple'], 6, 'fur', -0.3), (2.6, DYE['brown'], 2, 'button', 0.5), (3.4, DYE['light_gray'], 5, 'button', 0.0), (3.0, DYE['red'], 4, '', 0.3)),
    ((3.6, DYE['cyan'], 6, 'button', 0.0), (2.6, DYE['black'], 2, '', 0.6), (3.0, DYE['orange'], 5, 'button', 0.2), (3.6, DYE['blue'], 4, 'fur', -0.4), (2.8, CAMEL, 3, '', 0.4)),
)

def coat_side(r, low, trim, sleeve=False):
    """A coat seen from its side: a deep fold down its middle, the light on its left, buttons down the front edge."""
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                u = (i + 0.5) / w
                if side in ('north', 'south'):
                    t = 5.6 - abs(u - 0.34) * 4.6 + (0.7 if j == 0 and not low else 0.0)
                    t += -1.0 if w > 2 and i == w - 1 else 0.0
                elif side in ('east', 'west'):
                    t = 4.0 + math.sin((i + seed) * 1.3) * 0.8
                elif side == 'up':
                    t = 6.4
                else:
                    t = 1.5
                if low and side not in ('up', 'down') and h - 1 - j < 2:
                    t += 0.9 if h - 1 - j == 0 else -0.7
                t += -0.5 if _hash(x + i, (y + j) // 3, seed + 21) > 0.82 else 0.0
                put(img, x + i, y + j, tone(r, max(0.0, min(10.0, round(t * 2) / 2))))
        if trim == 'button' and side in ('north', 'south') and w >= 3:
            for j in range(2 if low else 5, h - 2, 5):
                put(img, x + w // 2, y + j, tone(BRASS, 8.0))
    return Mat(f, ('coat', id(r), low, trim, sleeve))

@piece('coats', **{f'{h}_{k}': {'low': h == 'lower', 'n': n} for h in ('lower', 'upper') for n, k in enumerate('abc')})
def coats_(name, low, n):
    """A rail of coats so close that one cannot see between them; both sides are alike, for one comes at them from either."""
    p = Piece(name, 128, 521 + n)
    p.backs = False
    x = 0.15
    if not low:
        p.box((0, 14.2, 7.4), (16, 15.4, 8.6), m_brass(6.5), skip=('east', 'west'))
    for k, (w, r, hem, trim, out) in enumerate(_RAIL[n]):
        z0, z1 = 2.2 - out, 13.8 + out
        if low:
            p.box((x, hem, z0), (x + w, 16, z1), coat_side(r, True, trim), skip=('up',), seed=k)
            for z, s in ((z0 - 0.8, ('south',)), (z1, ('north',))):                                    # a sleeve on either side
                if trim != 'fur':
                    p.box((x + 0.5, 11, z), (x + w - 0.5, 16, z + 0.8), coat_side(r, True, ''), skip=s + ('up',), seed=k + 9)
        else:
            p.box((x, 0, z0), (x + w, 10.6, z1), coat_side(r, False, trim), skip=('down', 'up'), seed=k)
            p.box((x, 10.6, z0 + 1.6), (x + w, 12.2, z1 - 1.6), coat_side(r, False, ''), skip=('down',), seed=k + 3); p.box((x + 0.3, 12.2, 5.4), (x + w - 0.3, 13.4, 10.6), coat_side(r, False, ''), skip=('down',), seed=k + 5)
            for z, s in ((z0 - 0.8, ('south',)), (z1, ('north',))):
                p.box((x + 0.5, 0, z), (x + w - 0.5, 9.4, z + 0.8), coat_side(r, False, ''), skip=s + ('down',), seed=k + 9)
            if trim == 'fur':
                fur = m_cloth(FUR, 6.0, 0.6, 'fur')
                p.box((x - 0.05, 9.6, z0 - 1.0), (x + w + 0.05, 13.2, z0 + 2.6), fur); p.box((x - 0.05, 9.6, z1 - 2.6), (x + w + 0.05, 13.2, z1 + 1.0), fur)
            p.box((x + w / 2 - 0.3, 13.2, 7.6), (x + w / 2 + 0.3, 15.8, 8.4), m_smooth(STEEL, 6.5, 0.4, 0.0, 'hook'), skip=('down',))
        x += w + 0.06
    return p

# ================================================================================================ a door for somebody smaller
def small_leaf(w_, h_):
    def f(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, tone(MAH, 5.0 + grain_at(i, j, 31, 'y', 4, 0.6) + (1.4 if j == 0 else 0.8 if i == 0 else -1.2 if j == h - 1 else -0.9 if i == w - 1 else 0.0)))
        if w >= 6:
            for a, b in ((2, h // 2 - 1), (h // 2 + 1, h - 3)):
                for j in range(a, b + 1):
                    for i in range(1, w - 1):
                        edge = i in (1, w - 2) or j in (a, b)
                        put(img, x + i, y + j, tone(MAH, (2.4 if i == 1 or j == a else 7.0) if edge else 5.6))
            for i in range(w):
                put(img, x + i, y + h - 1, tone(BRASS, 6.0))
    return f

@piece('small_door', mouse={'half_': False}, half={'half_': True})
def small_door(name, half_):
    """A door of the house in every point, only that it is no higher than a skirting; or no higher than a chair."""
    p = Piece(name, 64, 541)
    w = wood()
    a, b, h = (3, 13, 15) if half_ else (5, 11, 9)
    k = 1.2 if half_ else 0.8
    p.box((a, 0, 15.0), (a + k, h, 16), w, skip=('south', 'down')); p.box((b - k, 0, 15.0), (b, h, 16), w, skip=('south', 'down')); p.box((a - 0.4, h, 14.8), (b + 0.4, h + k, 16), w, skip=('south',))
    p.box((a + k, 0, 15.3), (b - k, h, 16), w, skip=('south', 'up', 'down', 'east', 'west'), over={'north': small_leaf(b - a, h)})
    kn = 0.9 if half_ else 0.6
    p.box((b - k - kn - 0.8, h * 0.44, 14.5), (b - k - 0.8, h * 0.44 + kn, 15.3), m_brass(7.5), skip=('south',))
    c = (a + b) / 2
    n = 1.9 if half_ else 1.2
    p.box((c - n, h * 0.70, 15.05), (c + n, h * 0.70 + n * 1.1, 15.3), m_brass(6.5), skip=('south',))
    if half_:
        p.box((c - 1, h + k, 14.6), (c + 1, h + k + 0.4, 16), m_brass(6.0), skip=('south',))
    return p

# ================================================================================================ a bell-pull
@piece('cord', up={'down': False}, down={'down': True})
def cord(name, down):
    """A band of brocade with a tassel, from a rosette on the wall; pulled, it is three pixels lower, and shows the wire it hangs on."""
    p = Piece(name, 64, 551, cutout=True)
    by = -3 if down else 0
    red = DYE['red']
    def band(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                if side in ('north', 'south') and w > 2:
                    t = 6.0 - abs(i - 1) * 0.8
                    if i in (0, w - 1):
                        put(img, x + i, y + j, tone(BRASS, 7.0 if i == 0 else 4.6)); continue
                    d = abs((j % 6) - 2.5)
                    if d < 1:
                        put(img, x + i, y + j, tone(BRASS, 7.6 if i == 1 else 6.0)); continue
                else:
                    t = 4.0
                put(img, x + i, y + j, tone(red, t))
    p.box((6.4, 6 + by, 14.6), (9.6, 14.6 + min(0, by + 0), 15.4), Mat(band, ('band',)))
    if down:
        p.box((7.7, 11.4, 14.8), (8.3, 15, 15.2), m_brass(6.0), skip=('up', 'down'))
    p.box((6, 13.4, 13.8), (10, 16, 16), m_brass(6.0), skip=('south',)); p.box((7, 14, 13.2), (9, 15.6, 13.8), m_brass(7.5), skip=('south',))
    p.box((5.8, 5 + by, 14.2), (10.2, 6.2 + by, 15.8), m_brass(6.5)); p.box((6.6, 4 + by, 14.0), (9.4, 5 + by, 16), m_cloth(red, 5.0, 0.6, 'head'), skip=('up',))
    def tassel(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                t = 7.4 if i % 2 == 0 else 5.0
                t -= j * 0.35
                put(img, x + i, y + j, tone(BRASS if (i // 2) % 2 == 0 else red, t if j < h - 1 or i % 2 == 0 else t - 2))
    p.box((6.2, max(-1.0, 0.4 + by), 13.7), (9.8, 4 + by, 16), Mat(tassel, ('tassel',)), skip=('up',) if not down else ('up', 'down'))
    return p

@piece('wire', hold={'part': 'hold'}, crank={'part': 'crank'}, up={'part': 'up'}, down={'part': 'down'}, lamp={'part': 'lamp'}, east={'part': 'east'}, west={'part': 'west'}, round_east={'part': 'round_east'}, round_west={'part': 'round_west'})
def wire(name, part):
    """The wire it pulls, for a wall to the south: a staple holds it in the middle of every block, and where it turns there is a crank."""
    p = Piece(name, 32, 556)
    w, (a, b), (n, f) = m_brass(6.5), (7.6, 8.4), (14.7, 15.5)
    if part == 'hold':
        p.box((7.2, 7.0, 14.4), (8.8, 9.0, 16), m_brass(5.0), skip=('south',))
    elif part == 'crank':
        p.box((6.2, 6.2, 14.2), (9.8, 9.8, 14.7), m_brass(5.5), turn=((8, 8, 14.5), 'z', 45)); p.box((7.0, 7.0, 13.7), (9.0, 9.0, 16), m_brass(8.0), skip=('south',))
    elif part == 'up':
        p.box((a, 8, n), (b, 16, f), w, skip=('down', 'up'))
    elif part in ('down', 'lamp'):
        p.box((a, 0 if part == 'down' else -4.2, n), (b, 8, f), w, skip=('down', 'up'))
    elif part == 'east':
        p.box((8, a, n), (16, b, f), w, skip=('west', 'east'))
    elif part == 'west':
        p.box((0, a, n), (8, b, f), w, skip=('west', 'east'))
    elif part == 'round_east':                                                    # along this wall as far as the corner, and along the other one out of the block
        p.box((8, a, n), (15.5, b, f), w, skip=('west',)); p.box((14.7, a, 0), (15.5, b, n), w, skip=('north', 'south')); p.box((14.4, 7.2, 14.4), (15.8, 8.8, 15.8), m_brass(8.0))
    else:
        p.box((0.5, a, n), (8, b, f), w, skip=('east',)); p.box((0.5, a, 0), (1.3, b, n), w, skip=('north', 'south')); p.box((0.2, 7.2, 14.4), (1.6, 8.8, 15.8), m_brass(8.0))
    return p

# ================================================================================================ a way that is boarded up, and what lies before it
def plank(seed, r=None, base=5.0):
    """A rough board: long grain, a knot, dark ends, two nails."""
    r = r or tones('241a10', '3e2e1c', '5a452c', '78603e', '967c54', 'b69c72', 'd6c098', n=11)
    def f(img, x, y, w, h, side, s):
        for j in range(h):
            for i in range(w):
                a, b = (i, j) if w >= h else (j, i)
                n = w if w >= h else h
                t = base + grain_at(a + seed * 3, b + seed, seed + 61, 'x', 6, 1.2)
                if side in ('north', 'south'):
                    t += 1.2 if j == 0 else -1.6 if j == h - 1 else 0.0
                    if n > 8 and min(w, h) > 2:
                        k = math.hypot((a - 5 - seed % 5) * 0.7, (b - 1.5) * 1.2)
                        t += -2.4 if k < 0.9 else 0.9 if k < 1.7 else 0.0
                        if a in (1, n - 2) and b in (1, min(w, h) - 2):
                            put(img, x + i, y + j, tone(IRON, 7.5 if b == 1 else 3.0)); continue
                else:
                    t += 0.8 if side == 'up' else -1.6
                put(img, x + i, y + j, tone(r, max(0.0, min(10.0, round(t * 2) / 2))))
    return Mat(f, None)

@piece('boards', lower={'low': True}, upper={'low': False})
def boards(name, low):
    """Boards nailed over a way by somebody in a hurry."""
    p = Piece(name, 128, 561 + low)
    p.backs = False
    if low:
        p.box((-1, 1.4, 6.6), (17, 5.6, 8), plank(1)); p.box((-1, 9.2, 7.2), (17, 13.0, 8.4), plank(2, base=4.4)); p.box((-1.4, 7.0, 5.4), (17.4, 10.6, 6.6), plank(5, base=5.6), turn=((8, 8.8, 6), 'z', 22.5))
    else:
        p.box((-1, 1.2, 6.8), (17, 5.2, 8), plank(3, base=4.6)); p.box((-1, 10.2, 7.0), (17, 14.6, 8.4), plank(4)); p.box((-1.4, 5.6, 5.6), (17.4, 9.4, 6.8), plank(6, base=5.4), turn=((8, 7.4, 6.2), 'z', -22.5))
    return p

@piece('rubble', a={'n': 0}, b={'n': 1}, c={'n': 2})
def rubble(name, n):
    """Plaster that has come down, with the laths it held on to, and a corner of a brick."""
    p = Piece(name, 128, 571 + n)
    pl = m_smooth(PLASTER, 6.0, 1.0, 1.0, 'lump')
    dust = Mat(lambda img, x, y, w, h, side, seed: [put(img, x + i, y + j, tone(PLASTER, 5.5 + (1 if _hash(i, j, 577 + n) > 0.6 else -1)) if math.hypot((i - w / 2) / (w / 2), (j - h / 2) / (h / 2)) < 0.72 + _hash(i // 2, j // 2, 579 + n) * 0.4 else CLEAR) for i in range(w) for j in range(h)], None)
    p.cutout = True
    p.box((0.5, 0.05, 0.5), (15.5, 0.3, 15.5), dust, only=('up',))
    sets = (
        ((3, 2, 6, 4, 3, 0, 5), (8, 7, 5, 3, 5, 22.5, 5), (5, 9, 3.4, 2.4, 3, -22.5, 4), (11, 3, 3, 2, 3, 45, 5), (2, 11, 2.4, 1.6, 2.4, 0, 6)),
        ((6, 4, 5, 3.6, 5, 22.5, 5), (2, 8, 4, 2.4, 4, 0, 4), (10, 9, 4.4, 3, 4, -22.5, 5), (3, 2.6, 2.4, 1.8, 2.4, 45, 6), (12, 4, 2, 1.4, 2, 0, 5)),
        ((4, 6, 7, 2.6, 5, 0, 5), (6.4, 7, 4, 4.2, 3.4, 22.5, 6), (11, 2.4, 3.4, 2.4, 3.4, -22.5, 4), (2, 2.4, 2.8, 2, 2.6, 22.5, 5), (10.6, 11, 3, 1.6, 2.6, 45, 5)),
    )[n]
    for x, z, w, h, d, a, base in sets:
        p.box((x, 0, z), (x + w, h, z + d), m_smooth(PLASTER, base, 1.2, 1.2, f'lump{base}'), turn=((x + w / 2, 0, z + d / 2), 'y', a) if a else None, skip=('down',))
    for x, z, ln, a, tl in (((1, 13, 12, 22.5, 0), (4, 5, 11, -22.5, 0)), ((2, 1.4, 12, -22.5, 0), (3, 13, 10, 22.5, 0)), ((2, 13, 12, 0, 0), (1.4, 4.6, 11, 45, 0)))[n]:
        p.box((x, 0.3, z), (x + ln, 1.1, z + 1.3), plank(8 + n, base=5.4), turn=((x + ln / 2, 0, z), 'y', a) if a else None)
    br = m_smooth(tones('2c0e0a', '4a1c14', '6c2e20', '8c4632', 'aa664c', 'c88e72', n=11), 5.0, 1.0, 1.0, 'brick')
    p.box((12, 0, 11.6), (15, 2, 13.4), br, turn=((13.5, 0, 12.5), 'y', (22.5, -22.5, 45)[n]), skip=('down',))
    return p

def fallen(seed, base=6.0):
    """A slab of the ceiling: painted on its one side, with a crack across it and a corner knocked off; where it broke one sees the lime and the sand."""
    def f(img, x, y, w, h, side, s):
        big = min(w, h) > 3
        for j in range(h):
            for i in range(w):
                if big:
                    t = base + 1.0 - (i / w + j / h - 1.0) * 1.6 + (nz(x + i, y + j, seed + 11, 4, 5) - 0.5) * 1.6
                    k = abs((i - w * 0.3) * 0.8 - (j - h * 0.5) + (_hash(i // 2, 3, seed) - 0.5) * 3.0)
                    t += -3.0 if k < 0.6 else 1.0 if k < 1.6 and i > w * 0.3 - j else 0.0
                    t += 0.8 if j == 0 or i == 0 else -1.2 if j == h - 1 or i == w - 1 else 0.0
                    if _hash(i // 2, j // 2, seed + 5) > 0.93:
                        t -= 1.6
                else:
                    t = base - 0.6 + (_hash(i, j, seed + 9) - 0.5) * 3.0 + (0.7 if side == 'up' else -1.4 if side == 'down' else 0.0)
                put(img, x + i, y + j, tone(PLASTER, max(0.0, min(10.0, round(t * 2) / 2))))
    return Mat(f, ('fallen', seed, base))

@piece('rubble_heap', a={'n': 0}, b={'n': 1}, c={'n': 2})
def rubble_heap(name, n):
    """So much of it that nobody gets by: slabs on end and across one another, a beam that came down with them, laths, and grit in between."""
    p = Piece(name, 128, 591 + n)
    p.backs = False
    dark = m_smooth(PLASTER, 2.6, 1.0, 0.4, 'heap')
    beam = m_wood(WOOD['mahogany'], 4.0, 1.0)
    p.box((1.2, 0, 1.2), (14.8, 9.5, 14.8), dark, skip=('down',))                 # what is seen between them
    slabs = (
        (((-0.6, -0.4, 1.0), (10.0, 10.6, 3.0), ('x', -22.5), 1), ((6.4, 0, 0.2), (16.2, 13.0, 2.2), ('z', 22.5), 2), ((0.4, 5, 4), (13, 7.4, 15.4), ('z', -22.5), 3), ((8, 7.4, 3), (15.8, 9.6, 13), ('x', 22.5), 4),
         ((0.2, 0, 12.8), (11.6, 12.0, 15.0), ('x', 22.5), 5), ((13.4, 0, 3), (15.8, 11, 13.8), ('z', 22.5), 6), ((1, 0, 4), (3, 10.8, 13), ('z', -22.5), 7), ((3.4, 10.6, 4.6), (12, 12.4, 12), ('z', 22.5), 8)),
        (((1.4, -0.4, 0.4), (14.6, 9.0, 2.6), ('z', -22.5), 1), ((7.4, 2, 2.4), (15.6, 14.6, 4.4), ('x', -22.5), 2), ((0.6, 6.4, 3), (11, 8.6, 14.6), ('x', -22.5), 3), ((5, 8.8, 5), (15.6, 10.8, 15), ('z', 22.5), 4),
         ((3.6, 0, 13.2), (16, 11.6, 15.2), ('z', 22.5), 5), ((13.6, 0, 1.6), (15.6, 12.6, 11), ('x', 22.5), 6), ((0.6, 0, 3.6), (2.8, 9.6, 14.6), ('x', -22.5), 7), ((2, 9.6, 2.4), (9.4, 11.4, 9), ('z', -22.5), 8)),
        (((-0.4, 0, 0.6), (8.4, 13.4, 2.6), ('z', 22.5), 1), ((5.8, -0.4, 1.6), (16.4, 9.4, 3.8), ('x', -22.5), 2), ((2.4, 7, 2), (15.4, 9, 12), ('z', 22.5), 3), ((0.4, 9, 5), (9.6, 11, 15.4), ('x', 22.5), 4),
         ((1, 0, 13.0), (13, 10.4, 15.2), ('z', -22.5), 5), ((13.2, 0, 4), (15.4, 10, 15.6), ('x', 22.5), 6), ((0.8, 0, 2), (3, 12.0, 11), ('z', -22.5), 7), ((6, 11, 4), (13.6, 12.8, 11.6), ('x', -22.5), 8)),
    )[n]
    for a, b, (axis, by), k in slabs:
        p.box(a, b, fallen(601 + n * 10 + k, 4.4 + (k * 7 + n) % 4 * 0.6), turn=(tuple((a[i] + b[i]) / 2 for i in range(3)), axis, by))
    for a, b, axis, by in ((((-3, 9.4, 5.4), (17.6, 12.0, 8.0), 'z', 22.5), ((9.6, 3, -2.6), (11.6, 5, 12), 'x', -22.5)), (((4.4, 8.4, -3.4), (7.0, 11.0, 17), 'x', 22.5), ((-2, 3.4, 9.6), (13, 5.4, 11.6), 'z', -22.5)),
                           (((-13, 8.0, 7.6), (25, 11.4, 11.0), 'z', -22.5), ((3, 6, -14), (6, 9, 15), 'x', 22.5)))[n]:
        p.box(a, b, beam, turn=(tuple((a[i] + b[i]) / 2 for i in range(3)), axis, by))
    for a, b, axis, by in ((((1, 12.4, 2.6), (15, 13.1, 4.0), 'z', -22.5), ((6, 12.0, 9.6), (17, 12.7, 11), 'z', 45), ((2, 6, -1.6), (3.3, 6.7, 11), 'x', 45)),
                           (((0, 12.6, 11), (13.6, 13.3, 12.4), 'z', 22.5), ((9, 11.4, 0), (10.3, 12.1, 14), 'x', -22.5), ((12, 5, -2), (13.3, 5.7, 10), 'x', 45)),
                           (((2, 12.8, 5), (17, 13.5, 6.3), 'z', 22.5), ((5, 11.8, 2), (6.3, 12.5, 16), 'x', 22.5), ((10.6, 4.6, -2), (11.9, 5.3, 10), 'x', 45)))[n]:
        p.box(a, b, plank(8 + n, base=5.4), turn=(tuple((a[i] + b[i]) / 2 for i in range(3)), axis, by))
    return p

# ================================================================================================ a card from the Porter
@piece('note')
def note(name):
    """A card folded once, standing open like a small tent; the crest of the house on it, and three lines in a clear hand."""
    p = Piece(name, 64, 581)
    def face(img, x, y, w, h):
        for j in range(h):
            for i in range(w):
                put(img, x + i, y + j, tone(PAPER, 9.4 - j * 0.12 - (1.6 if i == w - 1 or j == h - 1 else 0.0)))
        rows(img, x, y, ".........\n...bb....\n.........\n.iii.iii.\n.........\n.iiii.i..\n.........", {'b': (BRASS, 5.5), 'i': (DYE['blue'], 5.0)})
    pap = m_flat(PAPER, 8.6, 'card')
    p.box((3.4, -0.4, 7.7), (12.4, 6.6, 8.0), pap, over={'north': face}, turn=((8, 6.6, 7.85), 'x', 22.5), skip=('south',)); p.box((3.4, -0.4, 8.0), (12.4, 6.6, 8.3), m_flat(PAPER, 7.6, 'card2'), turn=((8, 6.6, 8.15), 'x', -22.5), skip=('north',))
    p.box((3.4, -0.4, 7.99), (12.4, 6.6, 8.0), m_flat(PAPER, 5.0, 'in1'), turn=((8, 6.6, 7.85), 'x', 22.5), only=('south',)); p.box((3.4, -0.4, 8.0), (12.4, 6.6, 8.01), m_flat(PAPER, 4.4, 'in2'), turn=((8, 6.6, 8.15), 'x', -22.5), only=('north',))
    # what it is held down with: a sweet in a twist of paper
    p.box((11.4, 0, 3.6), (13.4, 1.4, 5), m_smooth(DYE['pink'], 6.5, 1.0, 1.0, 'sweet'), skip=('down',)); p.box((10.4, 0.2, 4), (11.4, 1.2, 4.6), m_flat(LINEN, 8.0, 'twist')); p.box((13.4, 0.2, 4), (14.4, 1.2, 4.6), m_flat(LINEN, 7.0, 'twist2'))
    return p

# ================================================================================================ a clock as tall as a man
def carved(r, base=5.0):
    """The front of a plinth: a sunk field with a lozenge in it."""
    def f(img, x, y, w, h):
        wood_piece(img, x, y, w, h, r, base, 'y', 71, (1.4, 0.8, -1.4, -1.0), 0.6)
        for i in range(2, w - 2):
            put(img, x + i, y + 1, tone(r, 2.0)); put(img, x + i, y + h - 2, tone(r, 7.4))
        for j in range(1, h - 1):
            put(img, x + 2, y + j, tone(r, 2.0)); put(img, x + w - 3, y + j, tone(r, 7.4))
        cx, cy = x + (w - 1) / 2.0, y + (h - 1) / 2.0
        for j in range(2, h - 2):
            for i in range(3, w - 3):
                d = abs(x + i - cx) * 0.6 + abs(y + j - cy)
                if d < 1.6:
                    put(img, x + i, y + j, tone(BRASS, 7.4 - (i + j) * 0.12))
    return f

@piece('grand_clock', lower={'low': True}, upper={'low': False})
def grand_clock(name, low):
    """Its case. The pendulum behind the glass and the hands on the dial go, and are drawn by hand (client): the window of the trunk is an open box, dark inside."""
    p = Piece(name, 128, 591 + low)
    w, dk = wood(), wood('mahogany', 3.4)
    inside = m_wood(MAH, 1.6, 0.4, name='inside')
    if low:
        p.box((0.5, 0, 2.5), (15.5, 2, 16), w, skip=('south',)); p.box((1.2, 2, 3.2), (14.8, 7, 16), w, over={'north': carved(MAH)}, skip=('up', 'down', 'south')); p.box((0.7, 7, 2.7), (15.3, 8, 16), w, skip=('south',))
        # the trunk: two stiles, a back, and between them the window
        p.box((2.4, 8, 4.4), (4.6, 16, 16), w, skip=('up', 'down', 'south')); p.box((11.4, 8, 4.4), (13.6, 16, 16), w, skip=('up', 'down', 'south')); p.box((4.6, 8, 13.4), (11.4, 16, 16), inside, mats={'south': w}, skip=('up', 'down', 'south', 'east', 'west'))
        p.box((4.6, 8, 4.8), (11.4, 9, 13.4), w, skip=('down', 'south')); p.box((4.6, 9, 4.6), (5.1, 16, 5.2), m_brass(6.0), skip=('up', 'down')); p.box((10.9, 9, 4.6), (11.4, 16, 5.2), m_brass(5.0), skip=('up', 'down'))
        p.box((5.1, 9, 4.6), (10.9, 9.5, 5.2), m_brass(6.5), skip=('down',))
    else:
        p.box((2.4, 0, 4.4), (4.6, 1.6, 16), w, skip=('up', 'down', 'south')); p.box((11.4, 0, 4.4), (13.6, 1.6, 16), w, skip=('up', 'down', 'south')); p.box((4.6, 0, 13.4), (11.4, 1.6, 16), inside, mats={'south': w}, skip=('up', 'down', 'south', 'east', 'west')); p.box((4.6, 0.4, 4.6), (11.4, 1.6, 6), w, skip=('south', 'up'))
        # the hood: a cornice under it, the head with the dial, two columns, a roof that swings up to a knob
        p.box((1.4, 1.6, 3.2), (14.6, 2.8, 16), w, skip=('south',)); p.box((2, 2.8, 4.2), (14, 12.8, 16), w, skip=('south', 'up', 'down'))
        def dial(img, x, y, ww, h):
            for i in range(ww):
                for j in range(h):
                    d = math.hypot(i + 0.5 - ww / 2, j + 0.5 - h / 2)
                    if d <= 4.7:
                        put(img, x + i, y + j, tone(BRASS, 7.8 - (i + j) * 0.16) if d > 4.0 else tone(PAPER, 9.3 - (i + j) * 0.06))
                    elif i in (0, ww - 1) or j in (0, h - 1):
                        put(img, x + i, y + j, tone(MAH, 2.0 if i == 0 or j == 0 else 7.0))
                    else:
                        put(img, x + i, y + j, tone(BRASS, 5.6 if (i + j) % 2 else 7.0) if min(abs(i - 0), abs(ww - 1 - i)) + min(j, h - 1 - j) < 4 else tone(MAH, 4.0))
            for i, j, k in ((4, 1, 0), (5, 1, 0), (8, 4, 1), (8, 5, 1), (4, 8, 1), (5, 8, 1), (1, 4, 1), (1, 5, 1), (7, 2, 2), (7, 7, 2), (2, 7, 2), (2, 2, 2)):
                put(img, x + i, y + j, tone(DYE['red'], 6.0) if k == 0 else tone(IRON, 2.5 if k == 1 else 6.5))
        p.box((3, 2.8, 4.0), (13, 12.8, 4.2), w, over={'north': dial}, only=('north',))
        for x in (1.8, 12.8):
            p.box((x, 2.8, 3.2), (x + 1.4, 3.6, 4.6), m_brass(6.0), skip=('down',)); p.box((x + 0.2, 3.6, 3.4), (x + 1.2, 12, 4.4), dk, skip=('up', 'down')); p.box((x, 12, 3.2), (x + 1.4, 12.8, 4.6), m_brass(6.0), skip=('up',))
        p.box((1.2, 12.8, 3), (14.8, 14, 16), w, skip=('south',)); p.box((2.4, 14, 3.8), (6.2, 15.2, 16), w, skip=('south', 'down')); p.box((9.8, 14, 3.8), (13.6, 15.2, 16), w, skip=('south', 'down')); p.box((4.4, 15.2, 3.8), (6.8, 16, 16), w, skip=('south', 'down')); p.box((9.2, 15.2, 3.8), (11.6, 16, 16), w, skip=('south', 'down'))
        p.box((7, 14, 4.2), (9, 15, 6.2), m_brass(5.5), skip=('down',)); p.box((7.3, 15, 4.5), (8.7, 16, 5.9), m_brass(7.5), skip=('down',))
        for x in (1.4, 13.2):
            p.box((x, 14, 3.4), (x + 1.4, 15.4, 4.8), m_brass(6.5), skip=('down',))
    return p

@piece('pendulum')
def pendulum(name):
    """What goes in it: a rod and a bob as bright as a coin, as long as the window is high, hung by its upper end from the middle of its block (client)."""
    p = Piece(name, 16, 599)
    def coin(img, x, y, w, h):
        rows(img, x, y, "hhm\nhmm\nmml", {'h': (BRASS, 9), 'm': (BRASS, 7), 'l': (BRASS, 5)})
    p.box((7.5, 4, 7.5), (8.5, 8, 8.5), m_brass(5.0), skip=('up',)); p.box((6.5, 1, 7.5), (9.5, 4, 8.5), m_brass(5.5), over={'north': coin, 'south': coin})
    return p

# ================================================================================================ the ballroom
def m_marble(r=None, base=6.6, name='bmarble'):
    """Polished stone on a turned piece: light down its left third."""
    r = r or BALL
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                u, v = (i + 0.5) / w, (j + 0.5) / h
                t = base + 1.4 - abs(u - 0.32) * 4.0 if side not in ('up', 'down') else base + (1.6 - (u + v) * 0.9 if side == 'up' else -2.4)
                if side not in ('up', 'down') and h > 2:
                    t += 1.0 if j == 0 else -1.4 if j == h - 1 else 0.0
                put(img, x + i, y + j, tone(r, max(0.0, min(10.0, round(t * 2) / 2))))
    return Mat(f, (name, base))
# warm white with a breath of the violet of the plane in its shadows
BALL = tones('6a5c80', '8e80a0', 'b0a4bc', 'cec4d2', 'e4dde2', 'f4f0ec', 'fffdf6', n=11)
NIGHT = tones('0c0818', '181030', '281c4a', '3c2c66', '574484', '7c68a8', 'b0a0d2', n=11)

def baluster(p, x, z, m=None):
    m = m or m_marble()
    for y0, y1, r in ((2, 3, 1.7), (3, 4, 1.1), (4, 7.6, 1.9), (7.6, 9, 1.4), (9, 11, 0.9), (11, 12, 1.5), (12, 13, 1.9)):
        p.box((x - r, y0, z - r), (x + r, y1, z + r), m, skip=() if r > 1.2 else ('up', 'down'))

@piece('balustrade', side={'part': 'side'}, post={'part': 'post'}, end={'part': 'end'})
def balustrade(name, part):
    """side: from the middle of the block to its northern edge; post: a pedestal where the row turns or ends; end: nothing but the rail over the middle."""
    p = Piece(name, 64, 601)
    p.backs = False
    m, rail = m_marble(), m_marble(base=7.2, name='rail')
    if part == 'side':
        p.box((4.6, 0, 0), (11.4, 2, 8), m, skip=('north', 'south')); p.box((4.2, 13, 0), (11.8, 15, 8), rail, skip=('north', 'south')); p.box((5.2, 15, 0), (10.8, 16, 8), rail, skip=('north', 'south', 'down'))
        baluster(p, 8, 4)
    elif part == 'post':
        p.box((3.6, 0, 3.6), (12.4, 2.4, 12.4), m); p.box((4.4, 2.4, 4.4), (11.6, 12.6, 11.6), m, over={s: _sunk for s in ('north', 'south', 'east', 'west')}, skip=('up', 'down')); p.box((3.6, 12.6, 3.6), (12.4, 15, 12.4), rail); p.box((4.6, 15, 4.6), (11.4, 16, 11.4), rail, skip=('down',))
    else:
        p.box((4.6, 0, 4.6), (11.4, 2, 11.4), m); p.box((4.2, 13, 4.2), (11.8, 15, 11.8), rail); p.box((5.2, 15, 5.2), (10.8, 16, 10.8), rail, skip=('down',)); baluster(p, 8, 8)
    return p

def _sunk(img, x, y, w, h):
    for j in range(h):
        for i in range(w):
            e = min(i, j, w - 1 - i, h - 1 - j)
            t = 7.0 - (i + j) * 0.12
            if e == 1:
                t = 3.4 if i == 1 or j == 1 else 9.0
            put(img, x + i, y + j, tone(BALL, max(0.0, min(10.0, round(t * 2) / 2))))
    put(img, x + w // 2, y + h // 2, tone(BRASS, 8.0)); put(img, x + w // 2 - 1, y + h // 2, tone(BRASS, 6.0))

ICE = tones('4a4470', '6e6a9c', '9a9ac8', 'c4c8e8', 'e4ecfa', 'fafcff', 'ffffff', n=11)
def drop_of(base):
    """A cut drop: every side of it another tone, a spark where two meet."""
    def f(img, x, y, w, h, side, seed):
        for j in range(h):
            for i in range(w):
                t = {'north': 7.4, 'west': 8.4, 'up': 9.4, 'east': 5.6, 'south': 4.8, 'down': 3.6}[side] + base - 7.0 + (1.2 if (i + j) % 3 == 0 else -0.6 if (i + j) % 3 == 2 else 0.0)
                put(img, x + i, y + j, tone(ICE, max(0.0, min(10.0, t))))
        if w > 1 and side in ('north', 'west'):
            put(img, x, y, tone(ICE, 10.0))
    return Mat(f, ('drop', base))

@piece('crystal', a={'n': 0}, b={'n': 1}, c={'n': 2})
def crystal_(name, n):
    """Strings of cut glass, hung close: beads on a thread, and at the end of each a long drop."""
    p = Piece(name, 64, 611 + n)
    p.backs = False
    sets = (((8, 8, 1.0), (4, 5, 5.0), (12, 6, 3.0), (5, 12, 2.5), (11.4, 11.6, 6.0)), ((7, 6, 0.0), (11.6, 9, 4.0), (4, 10, 3.0), (8.4, 13, 6.0), (12.4, 4, 6.5)), ((9, 9, 2.0), (4.4, 4.4, 3.5), (12, 12, 0.5), (4, 12.4, 6.0), (11.6, 4, 5.0)))[n]
    for x, z, y0 in sets:
        p.box((x - 0.12, y0 + 3, z - 0.12), (x + 0.12, 16, z + 0.12), m_flat(BRASS, 7.0, 'wire'), skip=('up', 'down'), shade=False)
        p.box((x - 0.7, y0 + 1.0, z - 0.7), (x + 0.7, y0 + 3.4, z + 0.7), drop_of(8.0), shade=False, turn=((x, y0 + 2, z), 'y', 45)); p.box((x - 0.4, y0, z - 0.4), (x + 0.4, y0 + 1.0, z + 0.4), drop_of(7.0), shade=False, turn=((x, y0 + 2, z), 'y', 45), skip=('up',))
        y = y0 + 4.6
        while y < 15.4:
            p.box((x - 0.5, y, z - 0.5), (x + 0.5, y + 1.0, z + 0.5), drop_of(7.6), shade=False); y += 2.6
    return p

@piece('great_boss')
def great_boss(name):
    """The middle of the great clock: all that is a block of it. Dial and hands are drawn by hand (client)."""
    p = Piece(name, 64, 621)
    p.backs = False
    p.box((2, 0, 2), (14, 3, 14), m_brass(5.0)); p.box((4, 3, 4), (12, 6, 12), m_brass(6.5), skip=('down',)); p.box((6, 6, 6), (10, 8, 10), m_brass(8.0), skip=('down',))
    return p

if __name__ == '__main__':
    print('read by hotel_pieces.py')
