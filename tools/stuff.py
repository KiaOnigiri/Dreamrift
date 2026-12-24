"""What blocks are made of: stone, boards, bark, leaves, wool, metal, laid the way the game lays them — six or seven tones close together, in small
clean patches that lie along the grain, an edge lit from above and to the left, a seam in shadow below. Everything here repeats at the edge of the tile."""
import math
from PIL import Image
from px import rgb, save
from tone import tones, blend, lab, step, at, M
from skin import _hash

N = 16
CLEAR = (0, 0, 0, 0)

# narrow ramps: what a block is made of has little contrast; the same hue shift as in tone.py, over a third of the range
B = {
    'dreamstone': tones('6f63a2', '8478b6', '9b8fca', 'b0a5da', 'c3b9e6', 'd6cdf0', n=7),
    'dreamstone_dark': tones('453a72', '574b86', '6b5f9a', '8074ae', '958ac0', 'aba1d0', n=7),
    'planks': tones('655896', '7c6fae', '9487c2', 'a99dd2', 'bdb2e0', 'd0c7ec', n=7),
    'bark': tones('372e5c', '463c70', '584d86', '6b609a', '7f74ac', '948abc', n=7),
    'heart': tones('8a7dba', 'a093cc', 'b4a9dc', 'c8bee8', 'dad2f2', n=6),
    'leaf': tones('2c2064', '3d2e80', '513f9c', '6856b6', '8372ce', 'a294e4', n=7),
    'wool': tones('cdd5ea', 'dbe1f1', 'e7ebf6', 'f1f4fa', 'fafbfe', 'ffffff', n=6),
    'dusk': tones('17122a', '221c3c', '2f2850', '3e3664', '4f467a', '625990', n=7),
    'black': tones('09070f', '110e1a', '1a1626', '252034', '322c44', '423b56', n=7),
    'slate': tones('4c4c58', '5c5c68', '6e6e7a', '80808c', '93939e', 'a8a8b2', n=7),
    'marble': tones('9a94b4', 'aea8c6', 'c0bbd6', 'd1cde2', 'e0ddec', 'eeecf6', n=7),
    'clay': tones('867e66', '989078', 'aca48c', 'bfb79f', 'd0c9b3', 'e0dac8', n=7),
    'oak': tones('452a14', '5a391c', '714925', '885a30', '9e6c3d', 'b5824f', n=7),
    'dark_oak': tones('2c1b0d', '3c2614', '4e331c', '614126', '755132', '8a6340', n=7),
    'walnut': tones('3a2413', '4c301a', '613f23', '78502d', '8f6338', 'a87a48', n=7),
    'gold': tones('8a5210', 'ab6d18', 'cc8f24', 'e6b036', 'f6cd54', 'fde684', 'fff8c8', n=8),
    'teal': tones('0c4a50', '146468', '1f8482', '2fa89e', '4ccab8', '7fe6d0', 'c4fcea', n=8),
    'rose': tones('3a0a1c', '551026', '731a32', '923042', 'b14a56', 'cf6e70', n=7),
    'ember': tones('6a1a08', '98300a', 'c85012', 'ee7c1e', 'fcaa36', 'fed868', 'fff8c0', n=8),
    'velvet': tones('1e1654', '281e68', '342a7e', '423894', '5248aa', '655cc0', n=7),
    'silver': tones('6a7288', '828aa0', '9ca4b8', 'b6bdce', 'd0d5e2', 'e8ebf4', 'ffffff', n=8),
    'parchment': tones('b08c54', 'c8a76c', 'dcc088', 'ebd6a6', 'f5e8c6', 'fdf8e6', n=7),
}


def nz(x, y, seed, cx, cy, w=N, h=N):
    """Smooth noise in cells cx by cy, that repeats every w by h pixels."""
    gx, gy = max(1, round(w / cx)), max(1, round(h / cy))
    fx, fy = x / w * gx, y / h * gy
    x0, y0 = math.floor(fx), math.floor(fy)
    tx, ty = fx - x0, fy - y0
    tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
    k = lambda i, j: _hash(int(i % gx), int(j % gy), seed)
    return (k(x0, y0) * (1 - tx) + k(x0 + 1, y0) * tx) * (1 - ty) + (k(x0, y0 + 1) * (1 - tx) + k(x0 + 1, y0 + 1) * tx) * ty


def even(v, rx=4, ry=3):
    """Takes the slow swell out of a field, so that no spot of the tile stands out when it is laid over and over."""
    h, w = len(v), len(v[0])
    out = [[0.0] * w for _ in range(h)]
    for y in range(h):
        for x in range(w):
            m = sum(v[(y + j) % h][(x + i) % w] for j in range(-ry, ry + 1) for i in range(-rx, rx + 1)) / ((2 * rx + 1) * (2 * ry + 1))
            out[y][x] = v[y][x] - m * 0.9
    return out


def ranked(v, shares):
    """Turns a field of numbers into tones so that each tone has its share of the pixels: shares, darkest first."""
    h, w = len(v), len(v[0])
    order = sorted((v[y][x], x, y) for y in range(h) for x in range(w))
    total = float(sum(shares))
    out = [[0] * w for _ in range(h)]
    i, acc = 0, shares[0] / total
    for k, (_, x, y) in enumerate(order):
        while (k + 0.5) / (w * h) > acc and i < len(shares) - 1:
            i += 1
            acc += shares[i] / total
        out[y][x] = i
    return out


def tidy(t, keep=0.25, seed=1):
    """Takes out single pixels that differ from all round them; leaves a few, as a hand does."""
    h, w = len(t), len(t[0])
    out = [r[:] for r in t]
    for y in range(h):
        for x in range(w):
            near = [t[(y - 1) % h][x], t[(y + 1) % h][x], t[y][(x - 1) % w], t[y][(x + 1) % w]]
            if t[y][x] not in near and _hash(x, y, seed + 77) > keep:
                out[y][x] = min(near, key=lambda n: (abs(n - t[y][x]), n))
    return out


def paint(t, ramp, alpha=255):
    h, w = len(t), len(t[0])
    img = Image.new('RGBA', (w, h), CLEAR)
    top = len(ramp) - 1
    for y in range(h):
        for x in range(w):
            if t[y][x] is not None:
                c = ramp[max(0, min(top, t[y][x]))]
                img.putpixel((x, y), (c[0], c[1], c[2], alpha))
    return img


def ramp_of(r):
    return B[r] if isinstance(r, str) and r in B else M[r] if isinstance(r, str) else r


# ------------------------------------------------------------------ stone
def stone_tones(seed, cx=4.0, cy=2.0, slant=0.0, shares=(5, 14, 30, 30, 15, 6), chips=6, w=N, h=N, base=0):
    """Natural stone: patches that lie flat, longer than high, and a few chips: a light edge with its shadow under it."""
    v = [[0.0] * w for _ in range(h)]
    for y in range(h):
        for x in range(w):
            sx = x + (slant * y if slant else 0.0)
            if slant and abs(slant) != 1.0:
                sx = x
            v[y][x] = nz(sx, y, seed, cx, cy, w, h) * 0.62 + nz(sx, y, seed + 9, 2, 1, w, h) * 0.36
    t = tidy(ranked(even(v), shares), 0.2, seed)
    top = len(shares) - 1
    n = 0
    for k in range(60):
        if n >= chips:
            break
        x, y = int(_hash(k, 1, seed + 31) * w), int(_hash(k, 2, seed + 31) * h)
        ln = 2 + int(_hash(k, 3, seed + 31) * 2.4)
        if any(t[y][(x + i) % w] >= top or t[(y + 1) % h][(x + i) % w] <= 0 for i in range(ln)):
            continue
        for i in range(ln):
            t[y][(x + i) % w] = min(top, t[y][(x + i) % w] + (2 if i == 0 else 1))
            t[(y + 1) % h][(x + i + 1) % w] = max(0, t[(y + 1) % h][(x + i + 1) % w] - (2 if i == ln - 2 else 1))
        n += 1
    return [[c + base for c in r] for r in t]


def stone(ramp, seed, **kw):
    return paint(stone_tones(seed, **kw), ramp_of(ramp))


def lumps_tones(seed, count=9, jitter=0.85, w=N, h=N, squash=1.0, top=6):
    """Rounded lumps laid close: each lit on its upper left, deep in shadow where it meets the next."""
    side = max(1, round(math.sqrt(count)))
    pts = []
    for j in range(side):
        for i in range(side):
            off = 0.5 if j % 2 else 0.0
            pts.append((((i + 0.5 + off * 0.8 + (_hash(i, j, seed) - 0.5) * jitter) * w / side) % w, ((j + 0.5 + (_hash(i, j, seed + 1) - 0.5) * jitter) * h / side) % h, _hash(i, j, seed + 2)))
    t = [[0] * w for _ in range(h)]
    for y in range(h):
        for x in range(w):
            best = []
            for (px_, py_, tone) in pts:
                dx = (x + 0.5 - px_ + w / 2) % w - w / 2
                dy = ((y + 0.5 - py_ + h / 2) % h - h / 2) * squash
                best.append((math.hypot(dx, dy), dx, dy, tone))
            best.sort()
            a, b = best[0], best[1]
            gap = b[0] - a[0]
            r = max(1.0, (a[0] + b[0]) / 2)
            v = 0.50 + (a[3] - 0.5) * 0.18 - (a[1] * 0.5 + a[2] * 0.62) / r * 0.30 + (_hash(x, y, seed + 5) - 0.5) * 0.10
            if gap < 0.75:
                v = 0.10 if a[1] + a[2] > -0.5 else 0.24
            elif gap < 1.6:
                v += 0.14 if a[1] + a[2] < -0.6 else -0.10
            t[y][x] = max(0, min(top, int(v * top + 0.5)))
    return tidy(t, 0.3, seed)


def bricks_tones(seed, bw=8, bh=4, top=6, seam=0, w=N, h=N, rough=0.16):
    """Courses of brick: the upper and left edge of each lit, the lower and right in shadow, the joint darker still."""
    t = [[0] * w for _ in range(h)]
    for y in range(h):
        row = y // bh
        for x in range(w):
            xx = (x + (bw // 2 if row % 2 else 0)) % w
            i, lx, ly = xx // bw, xx % bw, y % bh
            own = _hash(i, row, seed)
            if ly == bh - 1 or lx == bw - 1:
                t[y][x] = seam
                continue
            v = 0.46 + (own - 0.5) * 0.18 + (nz(x, y, seed + 3, 3, 2, w, h) - 0.5) * rough * 2
            if ly == 0:
                v += 0.20
            if lx == 0:
                v += 0.10
            if ly == bh - 2:
                v -= 0.13
            if lx == bw - 2:
                v -= 0.10
            t[y][x] = max(seam + 1, min(top, int(v * top + 0.5)))
    return t


# ------------------------------------------------------------------ wood
def planks_tones(seed, joints=(3, 11, 7, 14), top=6, bh=4, w=N, h=N, knots=1):
    """Boards: light along the upper edge, a dark seam below, streaks of grain that run a few pixels and break off."""
    t = [[0] * w for _ in range(h)]
    for y in range(h):
        board, ly = y // bh, y % bh
        j = joints[board % len(joints)] if joints else None
        own = (_hash(board, 0, seed) - 0.5) * 0.9
        for x in range(w):
            if ly == bh - 1:
                v = 0.6 + (0.9 if _hash(x // 3, board, seed + 1) > 0.72 else 0.0)
            else:
                v = {0: 4.2, 1: 3.6}.get(ly, 2.9 if ly == bh - 2 else 3.5) + own
                # grain: strokes three to six long, each row its own
                off = int(_hash(y, 5, seed) * 7)
                ln = 3 + int(_hash(y, 6, seed) * 3)
                g = _hash((x + off) % w // ln, y, seed + 2)
                v += -1.0 if g < 0.24 else 1.0 if g > 0.80 else 0.0
                if j is not None and x == j:
                    v = 1.0
                elif j is not None and x == (j + 1) % w:
                    v += 0.9
                elif j is not None and x == (j - 1) % w:
                    v -= 0.6
            t[y][x] = max(0, min(top, int(v + 0.5)))
    return t


def bark_tones(seed, top=6, w=N, h=N):
    """Bark: ridges and grooves that run upright, wander a pixel, break and begin again."""
    t = [[0] * w for _ in range(h)]
    cols_ = []
    x = 0
    k = 0
    while x < w:                                              # ridges one to three wide with a groove between
        wide = 1 + int(_hash(k, 1, seed) * 2.6)
        cols_ += [('r', k, i, wide) for i in range(wide)] + [('g', k, 0, 1)]
        x += wide + 1
        k += 1
    cols_ = cols_[:w]
    for y in range(h):
        for x in range(w):
            sh = 1 if nz(x, y, seed + 4, 5, 5) > 0.62 else 0      # they wander
            kind, k, i, wide = cols_[(x + sh) % w]
            seg = (y + int(_hash(k, 3, seed) * 9)) % h // (4 + int(_hash(k, 4, seed) * 4))
            g = _hash(k, seg, seed + 6)
            if kind == 'g':
                v = 1.0 if g > 0.25 else 2.4
            else:
                v = 3.4 + (g - 0.5) * 1.8 + (0.9 if i == 0 else -0.6 if i == wide - 1 and wide > 1 else 0.1)
            v += (_hash(x, y // 2, seed + 8) - 0.5) * 0.9
            t[y][x] = max(0, min(top, int(v + 0.5)))
    return t


def leaves_tones(seed, holes=0.20, top=6, w=N, h=N):
    """Leaves: small bunches, each light on its upper left and dark beneath, with gaps clean through."""
    v = even([[nz(x, y, seed, 3, 3, w, h) * 0.62 + _hash(x, y, seed + 2) * 0.16 + nz(x, y, seed + 5, 2, 2, w, h) * 0.42 for x in range(w)] for y in range(h)], 3, 3)
    flat = sorted(c for r in v for c in r)
    cut = flat[int(len(flat) * holes)]
    hi = flat[-1]
    t = [[None] * w for _ in range(h)]
    for y in range(h):
        for x in range(w):
            if v[y][x] < cut:
                continue
            up, left = v[(y - 1) % h][x], v[y][(x - 1) % w]
            down, right = v[(y + 1) % h][x], v[y][(x + 1) % w]
            q = 1.2 + (v[y][x] - cut) / (hi - cut) * 4.2
            q += 0.9 if up < v[y][x] and left < v[y][x] else 0.0
            q -= 1.1 if down < cut or right < cut else 0.0
            t[y][x] = max(0, min(top, int(q + 0.5)))
    return t


def wool_tones(seed, top=5, w=N, h=N):
    """Wool: nearly one colour; rows of short strokes, each with a thin shade under it."""
    t = [[3] * w for _ in range(h)]
    for y in range(h):
        off = int(_hash(y, 1, seed) * 16)
        x = 0
        k = 0
        while x < w:
            ln = 2 + int(_hash(y, 10 + k, seed) * 4)
            g = _hash(y, 40 + k, seed)
            tone = 4 if g > 0.62 else 3 if g > 0.34 else 2 if g > 0.10 else 1
            if y % 2:
                tone = min(tone, 3)
            for i in range(ln):
                if x + i < w:
                    t[y][(x + i + off) % w] = tone
            x += ln
            k += 1
    return t


def slab(w, h, ramp, lo=2, hi=5, edge=1, seed=1, rough=0.0):
    """A worked face w by h: lit along the top and left, shadowed along the bottom and right, even between."""
    r = ramp_of(ramp)
    img = Image.new('RGBA', (w, h), CLEAR)
    for y in range(h):
        for x in range(w):
            v = (lo + hi) / 2 + ((w - 1) / 2 - x) / max(1, w) * (hi - lo) * 0.45 + ((h - 1) / 2 - y) / max(1, h) * (hi - lo) * 0.55
            if rough:
                v += (nz(x, y, seed, 3, 2) - 0.5) * rough * 2
            if edge:
                if y == 0 or x == 0:
                    v = hi + (1 if x == 0 and y == 0 else 0)
                if y == h - 1 or x == w - 1:
                    v = lo - (0 if x == 0 or y == 0 else 0.6)
            img.putpixel((x, y), r[max(0, min(len(r) - 1, int(v + 0.5)))])
    return img


def beam(img, x, y, w, h, ramp, lo=1, hi=6, seed=3):
    """A bar laid on a picture: a round or squared beam, lit on its upper or left side."""
    r = ramp_of(ramp)
    across = w >= h
    n = h if across else w
    for j in range(h):
        for i in range(w):
            k = j if across else i
            along = i if across else j
            v = hi - (hi - lo) * (k / max(1, n - 1)) if n > 1 else (hi + lo) / 2
            g = _hash(along // 3, k, seed)
            v += -0.6 if g < 0.2 else 0.6 if g > 0.85 else 0.0
            if 0 <= x + i < img.width and 0 <= y + j < img.height:
                img.putpixel((x + i, y + j), r[max(0, min(len(r) - 1, int(v + 0.5)))])
    return img


def shadow(img, x, y, w, h, by=0.35, tint=(20, 12, 40, 255)):
    """The shade something casts on what is under it."""
    for j in range(y, y + h):
        for i in range(x, x + w):
            if 0 <= i < img.width and 0 <= j < img.height:
                c = img.getpixel((i, j))
                if c[3]:
                    d = blend((c[0], c[1], c[2], 255), tint, by)
                    img.putpixel((i, j), (d[0], d[1], d[2], c[3]))
    return img


def rivet(img, x, y, ramp, size=1):
    r = ramp_of(ramp)
    if size == 1:
        img.putpixel((x, y), r[-2])
        if y + 1 < img.height:
            shadow(img, x, y + 1, 1, 1, 0.4)
    else:
        for (i, j, t) in ((0, 0, -1), (1, 0, -3), (0, 1, -3), (1, 1, 1)):
            img.putpixel((x + i, y + j), r[t])
    return img


def stamp(img, x, y, rows, pal):
    """A small picture, rows of letters laid on another; pal: a letter -> (ramp, tone) or a colour."""
    for j, row in enumerate(rows.strip('\n').split('\n')):
        for i, ch in enumerate(row):
            if ch in '. ':
                continue
            c = pal[ch]
            if len(c) == 2:
                r = ramp_of(c[0])
                c = r[max(0, min(len(r) - 1, c[1]))]
            if 0 <= x + i < img.width and 0 <= y + j < img.height:
                img.putpixel((x + i, y + j), c)
    return img
