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
            c = blend((214, 190, 146, 255), (246, 238, 220, 255), 0.25 + 0.55 * nz(x, y, 657, 8, 8))
            img.putpixel((x, y), tuple(c)[:3] + (138 + int(40 * nz(x, y, 655, 5, 5)),))
    for k in range(9):
        x, y, a = _hash(k, 1, 661) * N, _hash(k, 2, 661) * N, _hash(k, 3, 661) * math.pi
        for i in range(7 + int(_hash(k, 4, 661) * 9)):
            px = (int(x) % N, int(y) % N)
            img.putpixel(px, ((255, 252, 240, 214) if k % 3 else (190, 158, 108, 190)))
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


def _woven(base, seed=683):
    """Linen: a thread over and a thread under, and a fold so slight that one feels it more than one sees it."""
    img = blank()
    for y in range(N):
        for x in range(N):
            k = (0.045 if (x + y) % 2 == 0 else -0.03) + (nz(x, y, seed, 8, 5) - 0.5) * 0.12
            if (x + 2 * (y // 2)) % 8 == 0 and _hash(x, y, seed) < 0.4:
                k -= 0.05
            img.putpixel((x, y), _near(base, k))
    return img


for _t, _c in enumerate(LINENS):
    MADE[f'linen_{_t}'] = ((lambda c: lambda: _woven(_rgb(c)))(_c), (f'linen_{_t}',), 'block')
for _t, _c in enumerate(('3f5288', '566aa4', '7489c0')):
    MADE[f'flannel_{_t}'] = ((lambda c: lambda: _woven(_rgb(c), 691))(_c), (f'flannel_{_t}',), 'block')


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
    """Knitted: rows of small hearts one in another, four to a block."""
    heart = ('.21..12.', '3221122.', '32311231', '.3211123'.replace('.', '0'))
    img = blank()
    for y in range(N):
        for x in range(N):
            i, j = x % 4, y % 4
            left = i < 2
            d = (j + (i if left else 3 - i)) % 4
            k = (0.13, 0.05, -0.03, -0.16)[d] + (nz(x, y, 719, 8, 8) - 0.5) * 0.08
            img.putpixel((x, y), _near(base, k))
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
