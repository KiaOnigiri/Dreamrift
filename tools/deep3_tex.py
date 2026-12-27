# The ground of the last two layers: letters that have come down like snow, and the one who sleeps: his skin, his hair, his linen, the quilt. Run from deep_tex.py, whose hand and helpers it has.
PAPERS = tones('a39a94', 'bab1a8', 'cdc5bb', 'ddd6cc', 'eae5dd', 'f4f1eb', 'fdfcf9', n=8)
WRIT = tones('6d6a80', '8d8a9c', 'aaa7b4', 'c3c0c8', n=5)
SEALS = (('8c2f38', 'b84a4c'), ('35507e', '5476a6'), ('3f6b4c', '66936a'), ('8a6424', 'b98d3e'))


def _rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def _sheets(seed, seals=1, many=11):
    """Like snow from afar. From near by sheet lies on sheet, this way and that, each with a near edge that catches the light and a far one in the shade; here and there a line of writing, or a seal."""
    v = [[5 + (1 if nz(x, y, seed, 5, 5) > 0.52 else 0) - (1 if nz(x, y, seed + 9, 4, 4) > 0.74 else 0) for x in range(N)] for y in range(N)]
    ink = {}
    for k in range(many):
        r = lambda i: _hash(k, i, seed)
        w, h = 5 + int(r(1) * 5), 3 + int(r(2) * 3)
        stands, x0, y0, lean = r(10) < 0.45, int(r(3) * N), int(r(4) * N), (r(5) - 0.5) * 0.9
        t = 5 + int(r(6) * 1.99)
        for j in range(h):
            for i in range(w):
                a, b = i + int(round(j * lean)), j
                x, y = ((x0 + b) % N, (y0 + a) % N) if stands else ((x0 + a) % N, (y0 + b) % N)
                ink.pop((x, y), None)
                v[y][x] = t + (1 if (j == 0 or i == 0) and t < 7 else 0) - (1 if j == h - 1 or i == w - 1 else 0) - (1 if j == h - 1 and i > w // 2 else 0)
                if j == h // 2 and 1 < i < w - 1 and r(7) < 0.6 and _hash(i, k, seed + 5) < 0.75:
                    ink[(x, y)] = WRIT[3]
        if k >= many - seals:
            a, b = SEALS[int(r(9) * len(SEALS))]
            for i, j, c in ((1, 1, b), (2, 1, a)):
                ink[((x0 + i) % N, (y0 + j) % N)] = _rgb(c)
    img = paint([[max(0, min(7, q)) for q in row] for row in v], PAPERS)
    for (x, y), c in ink.items():
        img.putpixel((x, y), tuple(c)[:3] + (255,))
    return img


@block('drift', 'drift_1', 'drift_2')
def drift():
    return _sheets(611, 1), _sheets(627, 0), _sheets(643, 1)


@block()
def paper_ice():
    """Paper that has been wet through and frozen: long fibres lie in it this way and that, and there is a light under it."""
    img = blank()
    for y in range(N):
        for x in range(N):
            k = nz(x, y, 657, 6, 6)
            img.putpixel((x, y), (222, 203, 166, 150) if k < 0.42 else (240, 228, 203, 178) if k > 0.60 else (231, 216, 186, 162))
    for k in range(9):
        x, y, a = _hash(k, 1, 661) * N, _hash(k, 2, 661) * N, _hash(k, 3, 661) * math.pi
        for i in range(7 + int(_hash(k, 4, 661) * 9)):
            img.putpixel((int(x) % N, int(y) % N), (255, 252, 240, 214) if k % 3 else (190, 158, 108, 190))
            a += (_hash(k, i + 9, 661) - 0.5) * 0.7
            x += math.cos(a); y += math.sin(a) * 0.8
    return img


@block()
def paper_leaves():
    """Envelopes, hung close: a flap, a fold, now and then a seal; between them one sees through."""
    img = blank()
    small = ('666666', '5.55.5'.replace('.', '4'), '455554', '344443')
    for k, (x0, y0) in enumerate(((0, 1), (6, 0), (11, 3), (3, 5), (9, 6), (14, 8), (0, 10), (6, 10), (11, 12), (3, 14))):
        for j, row in enumerate(small):
            for i, c in enumerate(row):
                img.putpixel(((x0 + i) % N, (y0 + j) % N), PAPERS[max(0, int(c) - (k % 3 == 1))])
        if k % 3 == 0:
            a, b = SEALS[k // 3 % 4]
            img.putpixel(((x0 + 2) % N, (y0 + 2) % N), tuple(int(b[q:q + 2], 16) for q in (0, 2, 4)) + (255,))
            img.putpixel(((x0 + 3) % N, (y0 + 2) % N), tuple(int(a[q:q + 2], 16) for q in (0, 2, 4)) + (255,))
    return img


# ------------------------------------------------------------------ the one who sleeps
SKIN_GOLD = ('452c26', '66432f', '8c5f3c', 'b07c4a', 'cd9a60', 'e2b67a', 'f1d198', 'fbe8be')
SKIN_ROSE = ('4c2a2a', '743f38', 'a05a4a', 'c37862', 'd99679', 'e9b192', 'f5caae', 'fce0c8')
SKIN_DUSK = ('38282f', '573f45', '7a5c5a', '9b7a70', 'b89788', 'd0b09c', 'e2c8b2', 'f1dfcb')
LINENS = ('4e4654', '6f6472', '92868f', 'b1a4a6', 'cbbfba', 'dfd6cd', 'eee8de', 'faf7f0')
HAIRS = ('24181a', '3a2622', '55382a', '724e34', '936a42', 'b78c56', 'd9b278')
PATCHES = {'grass': '6f9a48', 'wood': '3f7538', 'darkwood': '2c4f2e', 'taiga': '47705a', 'snow': 'e4ebee', 'sand': 'd9c78c', 'savanna': 'aca052', 'badlands': 'b5673c', 'swamp': '55633f', 'river': '4d80b8', 'sea': '33629f',
           'deepsea': '24467e', 'rock': '8b8b8f', 'beach': 'e6d3a2', 'flowers': 'd58ba4', 'home': 'b23a3a'}


def _near(c, by):
    """The same stuff a little darker or lighter, and with that a little colder or warmer."""
    return tuple(blend(c, (58, 34, 52, 255) if by < 0 else (255, 246, 222, 255), abs(by)))[:3] + (255,)


def _soft(seed, base, much=0.07, cx=5, cy=4):
    """Four tones close together in calm patches that run into the next block."""
    v = [[nz(x, y, seed, cx, cy) * 0.7 + nz(x, y, seed + 1, 3, 3) * 0.3 for x in range(N)] for y in range(N)]
    t = tidy(ranked(v, (18, 34, 32, 16)), 0.3, seed)
    ramp = [_near(base, -much * 1.3), _near(base, -much * 0.35), _near(base, much * 0.45), _near(base, much * 1.3)]
    return paint(t, ramp)


for _h, _r in enumerate((SKIN_GOLD, SKIN_ROSE, SKIN_DUSK)):
    for _t, _c in enumerate(_r):
        MADE[f'skin_{_h}_{_t}'] = ((lambda c: lambda: _soft(671, _rgb(c)))(_c), (f'skin_{_h}_{_t}',), 'block')


def _woven(base, seed=862, slant=0):
    """Cloth as the game lays its wool: short threads side by side, a step lighter or darker than the rest. slant: a nap that is brushed one way."""
    img = blank()
    ramp = [_near(base, -0.12), _near(base, -0.05), tuple(base), _near(base, 0.10)]
    for y in range(N):
        x, end = int(_hash(y, 7, seed) * 5), 0
        for i in range(8):
            n = 2 + int(_hash(i, y, seed + 1) * 3)
            k = _hash(i, y, seed + 2)
            for j in range(n):
                if end + j < N:
                    img.putpixel(((x + end + j + y * slant) % N, y), ramp[0 if k < 0.14 else 1 if k < 0.42 else 3 if k > 0.74 else 2])
            end += n
    return img


for _t, _c in enumerate(LINENS):
    MADE[f'linen_{_t}'] = ((lambda c: lambda: _woven(_rgb(c)))(_c), (f'linen_{_t}',), 'block')
for _t, _c in enumerate(('3f5288', '566aa4', '7489c0')):
    MADE[f'flannel_{_t}'] = ((lambda c: lambda: _woven(_rgb(c), 602, 1))(_c), (f'flannel_{_t}',), 'block')


def _strands(t):
    """A lock: strands that run along it, part and close again."""
    img = blank()
    for y in range(N):
        for x in range(N):
            s = x + 1.2 * math.sin((y + t * 3) / 16.0 * 2 * math.pi) * nz(x, y, 701, 8, 16)
            w = nz(s % N, y, 703, 2, 16) * 0.75 + nz(s % N, y, 705, 1, 8) * 0.25
            k = t + (1 if w > 0.66 else -1 if w < 0.33 else 0)
            c = _rgb(HAIRS[max(0, min(6, k))])
            img.putpixel((x, y), tuple(blend(_rgb(HAIRS[t]), c, 0.62))[:3] + (255,))
    return img


@block(*[f'hair_{t}' for t in range(7)])
def hair():
    return tuple(_strands(t) for t in range(7))


@block('hair_end')
def hair_end():
    v = [[nz(x, y, 709, 2, 2) for x in range(N)] for y in range(N)]
    return paint(tidy(ranked(v, (30, 40, 30)), 0.2, 709), [_rgb(HAIRS[1]), _rgb(HAIRS[2]), _rgb(HAIRS[3])])


def _knit(base):
    """Knitted: plaits side by side, two to a block, each of loops one in another."""
    img = blank()
    for y in range(N):
        for x in range(N):
            leg = min(x % 8, 7 - x % 8)
            img.putpixel((x, y), _near(base, (0.12, 0.12, 0.0, -0.20)[(y - leg) % 4] if leg else (0.0, 0.0, -0.10, -0.20)[y % 4]))
    return img


for _k, (_n, _c) in enumerate(PATCHES.items()):
    MADE[f'stitch_{_k}'] = ((lambda c: lambda: _knit(_rgb(c)))(_c), (f'stitch_{_k}',), 'block')


@block()
def piping():
    """A cord of gold thread, twisted."""
    img = blank()
    ramp = B_GOLD
    for y in range(N):
        for x in range(N):
            d = (x + y) % 8
            img.putpixel((x, y), ramp[(3, 4, 5, 6, 5, 4, 2, 1)[d]])
    return img


B_GOLD = tones('5a3c16', '7e5820', 'a4772e', 'c69744', 'dfb562', 'f0cf88', 'fae6b4', n=8)


# ------------------------------------------------------------------ what one carries away from there
TINNED = tones('1e262c', '37444c', '586971', '7f929a', 'a9bac0', 'd2dfe2', 'f7fcfc', n=9)


@item
def tin():
    """A tin that something was once in, a hole in the middle of its bottom, and a thread out of it that goes down, farther than one has it in hand."""
    img = draw({'t': P(TINNED, rod(90), lo=2, hi=9, line=(0, 1, 2)), 'l': P(TINNED, level(0.9), lo=5, hi=9, line=(0, 1, 2)), 'm': P(TINNED, fade(0, 1, 0.0, 0.9), lo=0, hi=3, line=(0, 1, 3)),
                'r': P(tones('4e181c', '7a2a2e', 'a8403c', 'cc5f4e', 'e6917a', n=8), rod(90), lo=1, hi=7, line=(0, 1, 2))}, '''
.....######.....
...##llllll##...
..#llmmmmmmll#..
..#lmmmmmmmml#..
..#tllmmmmllt#..
..#tttlllltttt#.
..#rrrttttrrr#..
..#rrrrrrrrrr#..
..#rrrrrrrrrr#..
..#rrrrrrrrrr#..
..#ttrrrrrrtt#..
..#tttttttttt#..
...##tttttt##...
.....######.....
................
................'''.replace('tttt#.', 'ttt#..'))
    rgb_ = lambda c: tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
    # what is left of the label: a fish
    for x, y, c in ((4, 7, 'f4e6cc'), (4, 9, 'e2cfae'), (5, 8, 'f4e6cc'), (6, 7, 'f8eed8'), (6, 8, 'f8eed8'), (6, 9, 'e2cfae'), (7, 7, 'f8eed8'), (7, 8, 'f4e6cc'), (7, 9, 'e2cfae'), (8, 7, 'f4e6cc'), (8, 8, '3a1a1c'), (8, 9, 'd8c39c'), (9, 8, 'e2cfae')):
        img.putpixel((x, y), rgb_(c))
    for x, y, c in ((8, 13, 'b0a080'), (8, 14, 'f6eed8'), (7, 14, 'b0a080'), (7, 15, 'f6eed8'), (6, 15, 'd2c4a2'), (5, 15, 'f6eed8'), (4, 14, 'f6eed8'), (3, 14, 'b0a080'), (3, 15, 'd2c4a2'), (2, 15, 'f6eed8')):
        img.putpixel((x, y), rgb_(c))
    return img


@item
def addressed():
    """An envelope that has lain in the snow: shut with a seal, and where the name should be a line about somebody."""
    img = draw({'p': P(tones('8b8078', 'b5aaa0', 'd3c9be', 'e8e0d6', 'f6f1ea', 'fffdf8', n=8), sheet(0.35), lo=3, hi=8, line=(0, 1, 2)), 'f': P(tones('8b8078', 'b5aaa0', 'd3c9be', 'e8e0d6', 'f6f1ea', 'fffdf8', n=8), sheet(0.35), lo=2, hi=6, line=(0, 1, 2), apart=True)}, '''
................
................
..############..
.#ffffffffffff#.
.#pffffffffffp#.
.#ppffffffffpp#.
.#pppffffffppp#.
.#ppppffffpppp#.
.#pppppffppppp#.
.#pppppppppppp#.
.#pppppppppppp#.
.#pppppppppppp#.
.#pppppppppppp#.
..############..
................
................''')
    edge, red, dark, hot, ink = (158, 146, 134, 255), (184, 74, 76, 255), (124, 40, 48, 255), (232, 134, 122, 255), (109, 106, 128, 255)
    for i in range(6):
        img.putpixel((2 + i, 4 + i if i < 5 else 8), edge) if i < 5 else None
        img.putpixel((13 - i, 4 + i if i < 5 else 8), edge) if i < 5 else None
    for x, y, c in ((7, 7, hot), (8, 7, red), (6, 8, red), (7, 8, red), (8, 8, dark), (9, 8, dark), (7, 9, red), (8, 9, dark), (6, 9, dark), (9, 9, dark)):
        img.putpixel((x, y), c)
    for x in range(3, 13):
        if x not in (5, 9):
            img.putpixel((x, 11), ink)
    return img


# ---------------------------------------------------------------- the lit windows with a curtain drawn aside
CURTAINS = (('f6e6b8', 'cda868'), ('d4704a', '8a3423'), ('9fb0a6', '56707c'))


def _curtained(cloth, right, upper):
    """The window with half of a curtain behind its panes, the lamp shining through it: a valance and a fall of folds from the rail; below, where the ribbon holds it back, and its hem on the sill."""
    img = window()
    light, dark = (_rgb(c) for c in cloth)
    cloths = [tuple(blend(dark, light, k))[:3] + (238,) for k in (0.12, 0.42, 0.72, 0.95)]
    for y in range(1, 15):
        for x in range(1, 15):
            if x in (7, 8) or y == 7:
                continue
            i = 15 - x if right else x                                      # from the side it hangs at
            if upper:
                wide = 8.6 - 0.27 * y
                in_ = i <= wide or y <= 2 or y == 3 and i % 3 != 1
            else:
                wide = 4.4 - 0.45 * y if y < 4 else 2.7 + 0.42 * (y - 4)
                in_ = i <= wide
            if not in_:
                continue
            # folds two wide, one in the light and one not
            t = (2, 3, 1)[(i + (y // 6 if upper else abs(y - 4) // 4)) % 3]
            if upper and y <= 3:
                t = (1, 2, 3)[(i + 1) % 3]
            if upper and y == 4 or not upper and y == 5:
                t -= 1                                                       # under the valance, and under the ribbon
            if not upper and 3 <= y <= 4:
                t = 0
            img.putpixel((x, y), cloths[t])
    return img


for _k, _c in enumerate(CURTAINS):
    for _r in (0, 1):
        for _u in (0, 1):
            _n = f'window_{_k + 1}_{"lr"[_r]}{"bt"[_u]}'
            MADE[_n] = ((lambda c, r, u: lambda: _curtained(c, r, u))(_c, _r, _u), (_n,), 'block')
