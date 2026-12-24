"""Tone: how the small things of the mod are lit.

A picture is drawn as a map of its parts, one letter a part; the light on each part is reckoned from its form (a ball, a rod, a sheet, a facet),
falls from the upper left as it does on the game's own things, and is laid down in even steps of a ramp of nine tones. What makes a ramp look
like the game's and not like paint mixed with white and black:
  - the steps are even in lightness as the eye sees it (OKLab), about 0.08 apart;
  - the hue moves along it: shadows go deep and cool or red, lights go warm, pink or lemon;
  - the outline is the darkest tones of the thing itself, lighter where the light falls, never one black line round everything.
Then the hand goes over it: single pixels are raised, lowered or set."""
import math
from PIL import Image
from px import rgb, save

TONES = 9


# ------------------------------------------------------------------ colour as the eye sees it
def _lin(u):
    u /= 255.0
    return u / 12.92 if u <= 0.04045 else ((u + 0.055) / 1.055) ** 2.4


def _gam(u):
    u = max(0.0, min(1.0, u))
    return int(round((u * 12.92 if u <= 0.0031308 else 1.055 * u ** (1 / 2.4) - 0.055) * 255))


def lab(c):
    r, g, b = _lin(c[0]), _lin(c[1]), _lin(c[2])
    l = (0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b) ** (1 / 3)
    m = (0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b) ** (1 / 3)
    s = (0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b) ** (1 / 3)
    return (0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s, 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
            0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s)


def unlab(L, a, b, alpha=255):
    l, m, s = (L + 0.3963377774 * a + 0.2158037573 * b) ** 3, (L - 0.1055613458 * a - 0.0638541728 * b) ** 3, (L - 0.0894841775 * a - 1.2914855480 * b) ** 3
    return (_gam(4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s), _gam(-1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s),
            _gam(-0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s), alpha)


def blend(a, b, t):
    """Between two colours, as the eye sees it (px.mix goes through mud)."""
    la, lb = lab(a), lab(b)
    alpha = int(round((a[3] if len(a) > 3 else 255) * (1 - t) + (b[3] if len(b) > 3 else 255) * t))
    return unlab(*[la[i] + (lb[i] - la[i]) * t for i in range(3)], alpha)


def tones(*hexes, n=TONES):
    """n tones from dark to light through the colours given: even steps of lightness, the hue moving with them."""
    pts = [lab(rgb(h) if isinstance(h, str) else h) for h in hexes]
    lo, hi = pts[0][0], pts[-1][0]
    out = []
    for i in range(n):
        want = lo + (hi - lo) * i / (n - 1)
        for p, q in zip(pts, pts[1:]):
            if want <= q[0] or q is pts[-1]:
                t = 0.0 if q[0] == p[0] else max(0.0, min(1.0, (want - p[0]) / (q[0] - p[0])))
                out.append(unlab(want, p[1] + (q[1] - p[1]) * t, p[2] + (q[2] - p[2]) * t))
                break
    return out


def at(ramp, v):
    """A colour of a ramp at v from 0 to 1, between its tones where it falls between them."""
    t = max(0.0, min(1.0, v)) * (len(ramp) - 1)
    i = min(int(t), len(ramp) - 2)
    return blend(ramp[i], ramp[i + 1], t - i)


def step(ramp, v):
    """The nearest tone of a ramp to v from 0 to 1."""
    return ramp[max(0, min(len(ramp) - 1, int(round(max(0.0, min(1.0, v)) * (len(ramp) - 1)))))]


# ------------------------------------------------------------------ what things are made of
M = {
    'gold': tones('5a2606', '8f4a0e', 'c77f16', 'ecae26', 'fbd654', 'fdf28a', 'fffde4'),
    'brass': tones('3e2206', '6a420e', '96691a', 'bf9128', 'dfb948', 'f3dd82', 'fff6cc'),
    'violet': tones('2c1c58', '4d3494', '7552c0', '9f7ae4', 'c9a2f4', 'f0c8ee', 'fff4e6'),
    'lilac': tones('3b2c62', '5f4c90', '8571b6', 'a896d4', 'c8b8e8', 'e6d8f4', 'fffaf4'),
    'blue': tones('16205a', '29449a', '4672c8', '74a2ea', 'a8cef8', 'daf0fe', 'fffffa'),
    'pale': tones('3c4c80', '5f78ae', '88a4d2', 'b2caec', 'd6e6f8', 'f0f8ff', 'ffffff'),
    'teal': tones('06343e', '0d5a64', '168c8c', '2cc0ae', '6ae8c8', 'b4fadc', 'f8fff0'),
    'red': tones('38061a', '6a0e28', 'a41c30', 'da3e38', 'f47850', 'fdb488', 'ffeccc'),
    'dusk': tones('0c0818', '1a1232', '2c2050', '443272', '624e96', '8874b6', 'b6a4dc'),
    'night': tones('07050f', '100b20', '1b1434', '2a204c', '3e3168', '584a86', '7c6cac'),
    'wood': tones('2c1608', '4f2c10', '784620', 'a06632', 'c28a4c', 'dcae74', 'f4d6a4'),
    'dark_wood': tones('1a0d08', '301a0e', '4a2c18', '684224', '865c34', 'a67c4c', 'c8a070'),
    'cloud': tones('566698', '8090c0', 'aab8dc', 'ccd6ee', 'e6ecf9', 'f7f9fe', 'ffffff'),
    'paper': tones('6c4a28', '9a7440', 'c6a268', 'e2c78c', 'f3e1b4', 'fcf3d8', 'fffff4'),
    'sand': tones('604620', '8c6c34', 'b69656', 'd8bd7c', 'eedaa4', 'faf0ca', 'fffef0'),
    'bone': tones('564a3c', '7e705a', 'a89a7e', 'cbbf9f', 'e4dbc0', 'f6f0de', 'fffef8'),
    'iron': tones('1a1a28', '323446', '53586c', '7a8094', 'a4aaba', 'cdd2dc', 'f6f8fc'),
    'steel': tones('12121c', '22232f', '363848', '4f5264', '6d7184', '9096a6', 'b8becb'),
    'copper': tones('3c140a', '6e2c16', 'a65028', 'd47a42', 'eea468', 'fbcd98', 'fff0d4'),
    'brew': tones('301206', '58260c', '864416', 'b06828', 'd08e44', 'e8b46e', 'fadca4'),
    'leaf': tones('0e2c18', '1c4e22', '387a2e', '60a43e', '92ca56', 'c4e87e', 'f2fcba'),
    'glass': tones('3a5a8e', '5a88bc', '86aed6', 'b0cfea', 'd3e6f6', 'effaff', 'ffffff'),
    'ember': tones('5c1606', '9a3008', 'd45c10', 'f58a1c', 'fdba3c', 'fee47c', 'fffcd8'),
    'wax': tones('101a4a', '1e3278', '3454a6', '5a80cc', '8cb0e8', 'c0dcf8', 'f4fbff'),
    'stone': tones('24242e', '3c3c48', '585866', '777786', '9797a6', 'b8b8c4', 'dadae2'),
}


# ------------------------------------------------------------------ forms: where a part is lit. Each gives 0 (dark) to 1 (light)
LX, LY, LZ = -0.50, -0.62, 0.60


def _lambert(nx, ny, nz):
    d = nx * LX + ny * LY + nz * LZ
    return 0.5 + 0.5 * d


def ball(cx=None, cy=None, rx=None, ry=None, bounce=0.10):
    """A round thing. Where not told, its middle and size are those of the part."""
    def f(x, y, b):
        mx, my = cx if cx is not None else b.cx, cy if cy is not None else b.cy
        ax, ay = rx or b.w / 2, ry or b.h / 2
        u, v = (x - mx) / max(ax, 0.5), (y - my) / max(ay, 0.5)
        r2 = u * u + v * v
        z = math.sqrt(max(0.0, 1.0 - min(1.0, r2)))
        k = 1.0 / max(1e-6, math.sqrt(r2 + z * z))
        d = _lambert(u * k, v * k, z * k)
        # the ground throws a little light back at the under side
        return d + bounce * max(0.0, (u + v) * 0.7 - 0.55) * 1.6
    return f


def rod(angle=0.0, half=None, twist=0.0, along=0.0):
    """A straight round thing. angle: how it runs, in degrees (0 across, 90 upright, -45 from lower left to upper right)."""
    a = math.radians(angle)
    ax, ay = math.cos(a), math.sin(a)
    nx, ny = -ay, ax
    if nx * LX + ny * LY < 0:
        nx, ny = -nx, -ny                     # n points to the side the light comes from

    def f(x, y, b):
        s = (x - b.cx) * nx + (y - b.cy) * ny
        h = half or max(0.6, b.across(nx, ny))
        u = max(-1.0, min(1.0, s / h))
        z = math.sqrt(1.0 - u * u)
        t = ((x - b.cx) * ax + (y - b.cy) * ay) / max(1.0, b.across(ax, ay))
        return _lambert(nx * u, ny * u, z) + along * t + (twist * math.sin((x - y) * math.pi / 2) if twist else 0.0)
    return f


def sheet(slope=0.22, bevel=0.0):
    """A flat thing: lighter to the upper left; with a bevel its upper and left edges catch the light and the others lose it."""
    def f(x, y, b):
        t = ((x - b.cx) / max(1.0, b.w) + (y - b.cy) / max(1.0, b.h))
        v = 0.5 - t * slope * 2
        if bevel:
            if not b.has(x - 1, y) or not b.has(x, y - 1):
                v += bevel
            elif not b.has(x + 1, y) or not b.has(x, y + 1):
                v -= bevel
        return v
    return f


def level(v=0.5):
    return lambda x, y, b: v


def facets(rows, ox=0, oy=0):
    """Light laid by hand: rows of digits 0..9, tenths of the way from the part's darkest to its lightest."""
    rows = [r for r in rows.strip('\n').split('\n')]

    def f(x, y, b):
        j, i = y - oy, x - ox
        if 0 <= j < len(rows) and 0 <= i < len(rows[j]) and rows[j][i].isdigit():
            return int(rows[j][i]) / 9.0
        return 0.5
    return f


def fade(dx, dy, start=1.0, end=0.0):
    """Light that goes from one side of a part to the other along (dx, dy)."""
    n = math.hypot(dx, dy)
    dx, dy = dx / n, dy / n

    def f(x, y, b):
        t = ((x - b.cx) * dx + (y - b.cy) * dy) / max(0.5, b.across(dx, dy))
        t = (max(-1.0, min(1.0, t)) + 1) / 2
        return start + (end - start) * t
    return f


def glow(cx, cy, r, core=1.0, rim=0.0, squash=1.0):
    """A thing that shines of itself: lightest in its middle."""
    def f(x, y, b):
        d = math.hypot(x - cx, (y - cy) * squash) / r
        return core + (rim - core) * max(0.0, min(1.0, d))
    return f


def puff(r=4.0, flat=0.0, warp=None):
    """A thing blown up from its own outline: it rises from its edge over r pixels. Small r: a flat thing with a round edge."""
    def f(x, y, b):
        h = b.heights(r)
        g = lambda i, j: h.get((i, j), 0.0)
        dx = (g(x + 1, y) - g(x - 1, y)) * 0.5 + (g(x + 1, y + 1) - g(x - 1, y + 1) + g(x + 1, y - 1) - g(x - 1, y - 1)) * 0.125
        dy = (g(x, y + 1) - g(x, y - 1)) * 0.5 + (g(x + 1, y + 1) - g(x + 1, y - 1) + g(x - 1, y + 1) - g(x - 1, y - 1)) * 0.125
        nx, ny, nz = -dx, -dy, 1.0
        k = 1.0 / math.sqrt(nx * nx + ny * ny + nz * nz)
        v = _lambert(nx * k, ny * k, nz * k)
        t = ((x - b.cx) / max(1.0, b.w) + (y - b.cy) / max(1.0, b.h))
        v -= t * (0.16 + flat)
        return v + (warp(x, y) if warp else 0.0)
    return f


def both(*fs):
    """The mean of several forms."""
    return lambda x, y, b: sum(f(x, y, b) for f in fs) / len(fs)


def grain(form, amount=0.10, seed=1, cell=1, stretch=1):
    """A form with the unevenness of what it is made of."""
    from skin import _hash
    return lambda x, y, b: form(x, y, b) + (_hash(int(x // cell), int(y // (cell * stretch)), seed) - 0.5) * 2 * amount


class Body:
    """The pixels of one part, and what is asked of them."""
    def __init__(self, pts):
        self.pts = pts
        xs, ys = [p[0] for p in pts], [p[1] for p in pts]
        self.x0, self.x1, self.y0, self.y1 = min(xs), max(xs), min(ys), max(ys)
        self.w, self.h = self.x1 - self.x0 + 1, self.y1 - self.y0 + 1
        self.cx, self.cy = (self.x0 + self.x1) / 2, (self.y0 + self.y1) / 2
        self._a = {}
        self._h = {}

    def has(self, x, y):
        return (x, y) in self.pts

    def heights(self, r):
        """How high each pixel stands when the part is blown up from its outline over r pixels."""
        if r not in self._h:
            rim = {(x + dx, y + dy) for x, y in self.pts for dx in (-1, 0, 1) for dy in (-1, 0, 1)} - set(self.pts)
            out = {}
            for x, y in self.pts:
                d = min(math.hypot(x - i, y - j) for i, j in rim) - 0.5
                t = min(1.0, d / r)
                out[x, y] = math.sqrt(1.0 - (1.0 - t) ** 2) * r
            self._h[r] = out
        return self._h[r]

    def across(self, nx, ny):
        k = (round(nx, 3), round(ny, 3))
        if k not in self._a:
            self._a[k] = max(abs((x - self.cx) * nx + (y - self.cy) * ny) for x, y in self.pts) + 0.5
        return self._a[k]


class Part:
    """What a part is made of, its form, and the darkest and lightest tone the light may give it. line: the tones of its outline, from the
    side away from the light to the side toward it. alpha: how much of what is behind it hides."""
    def __init__(self, stuff, form=None, lo=3, hi=7, line=(0, 1, 2), alpha=255, apart=False):
        self.ramp = M[stuff] if isinstance(stuff, str) else stuff
        self.form = form or sheet()
        self.lo, self.hi, self.line, self.alpha, self.apart = lo, hi, line, alpha, apart


def _grid(rows):
    rows = [r for r in rows.strip('\n').split('\n')]
    w = len(rows[0])
    for i, r in enumerate(rows):
        if len(r) != w:
            raise SystemExit(f'row {i} is {len(r)} wide, not {w}: {r!r}')
    return rows, w, len(rows)


def _pieces(pts):
    """The parts of a part that do not touch: each is lit by itself."""
    left, out = set(pts), []
    while left:
        todo, got = [left.pop()], set()
        while todo:
            p = todo.pop()
            got.add(p)
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    q = (p[0] + dx, p[1] + dy)
                    if q in left:
                        left.discard(q); todo.append(q)
        out.append(got)
    return out


def draw(parts, rows, touch=None, pal=None, clean=True):
    """parts: letter -> Part. rows: the map; '.' is nothing, '#' the outline (it takes the tones of the part it runs along).
    touch: a second map laid over the first: a digit sets the tone, '+' and '-' move it by one, a letter takes its colour from pal."""
    rows, w, h = _grid(rows)
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    px = img.load()
    where = {}
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch not in '.#':
                if ch not in parts:
                    raise SystemExit(f'no part {ch!r} at {x},{y}')
                where[x, y] = ch
    tone = {}
    for ch, part in parts.items():
        pts = {p for p, c in where.items() if c == ch}
        if not pts:
            continue
        for piece in (_pieces(pts) if part.apart else [pts]):
            b = Body(piece)
            for (x, y) in piece:
                v = max(0.0, min(1.0, part.form(x, y, b)))
                tone[x, y] = part.lo + v * (part.hi - part.lo)
    tone = {p: int(math.floor(t + 0.5)) for p, t in tone.items()}
    if clean:
        # a pixel that differs from everything about it is dirt, not light
        for (x, y), t in list(tone.items()):
            near = [tone[q] for q in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)) if q in tone and where[q] == where[x, y]]
            if len(near) >= 3 and all(abs(n - t) >= 1 for n in near) and (all(n > t for n in near) or all(n < t for n in near)):
                tone[x, y] = sorted(near)[len(near) // 2]
    # the outline: whose it is, and how the light falls on it
    solid = lambda x, y: 0 <= x < w and 0 <= y < h and rows[y][x] != '.'
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '#':
                continue
            votes = {}
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    q = (x + dx, y + dy)
                    if q in where and (dx or dy):
                        votes[where[q]] = votes.get(where[q], 0) + (2.0 if dx == 0 or dy == 0 else 1.0)
            if not votes:
                # a corner that touches nothing but outline: the nearest part
                near = min(where, key=lambda p: (p[0] - x) ** 2 + (p[1] - y) ** 2)
                votes = {where[near]: 1.0}
            who = max(votes, key=lambda c: (votes[c], c))
            ox = sum(dx for dx in (-1, 0, 1) for dy in (-1, 0, 1) if not solid(x + dx, y + dy))
            oy = sum(dy for dx in (-1, 0, 1) for dy in (-1, 0, 1) if not solid(x + dx, y + dy))
            n = math.hypot(ox, oy)
            lit = 0.0 if n == 0 else (ox * -0.62 + oy * -0.78) / n
            line = parts[who].line
            where[x, y] = who
            tone[x, y] = line[2] if lit > 0.35 else line[0] if lit < -0.35 else line[1]
    if touch:
        trows, tw, th = _grid(touch)
        for y, r in enumerate(trows):
            for x, ch in enumerate(r):
                if ch in '. ':
                    continue
                if ch.isdigit():
                    tone[x, y] = int(ch)
                elif ch == '+':
                    tone[x, y] += 1
                elif ch == '-':
                    tone[x, y] -= 1
                elif ch == '_':
                    where.pop((x, y), None); tone.pop((x, y), None)
                else:
                    c = (pal or {})[ch]
                    tone.pop((x, y), None)
                    px[x, y] = c if isinstance(c, tuple) and len(c) == 4 else M[c[0]][c[1]]
    for (x, y), t in tone.items():
        p = parts[where[x, y]]
        c = p.ramp[max(0, min(len(p.ramp) - 1, t))]
        px[x, y] = (c[0], c[1], c[2], p.alpha if rows[y][x] != '#' else max(p.alpha, 235))
    return img


def swatches(names=None, size=14):
    """The ramps, to look at."""
    names = names or list(M)
    img = Image.new('RGBA', (TONES * size, len(names) * size))
    for j, n in enumerate(names):
        for i, c in enumerate(M[n]):
            img.paste(c, (i * size, j * size, (i + 1) * size, (j + 1) * size))
    return img
