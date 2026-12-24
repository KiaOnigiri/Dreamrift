"""Painting the skins of creatures: every cuboid of a model is lit as a small solid thing (lighter above and to the left, darker below, its edges
picked out), given the grain of what it is made of, and then drawn on by hand. The few colours one names are drawn out into a dozen even tones, the
shadows a little deeper and cooler, the lights a little warmer; nothing is dithered: one tone passes into the next in small clean patches."""
import math, random
from PIL import Image
from px import rgb, mix, save

BAYER = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]
FACE_LIGHT = {'top': 0.74, 'front': 0.58, 'right': 0.50, 'left': 0.50, 'back': 0.43, 'bottom': 0.26}


def cols(*hexes):
    """A ramp from dark to light."""
    return [rgb(h) for h in hexes]


_FINE = {}


def lift(ramp):
    """Dark stuffs are lit a little more than they would be, or no form is seen in them."""
    fine(ramp)
    return _FINE[tuple(ramp), 'lift']


def fine(ramp):
    """A ramp of a few colours drawn out into even small steps, as the eye sees them."""
    key = tuple(ramp)
    if key not in _FINE:
        from tone import lab, unlab
        pts = [lab(c) for c in ramp]
        n = max(len(ramp) + 1, min(15, int(round(abs(pts[-1][0] - pts[0][0]) / 0.042)) + 1))
        out = []
        for i in range(n):
            t = i / (n - 1) * (len(ramp) - 1)
            k = min(int(t), len(ramp) - 2)
            f = t - k
            L, a, b = [pts[k][j] + (pts[k + 1][j] - pts[k][j]) * f for j in range(3)]
            w = i / (n - 1) - 0.5                       # -0.5 in the dark, 0.5 in the light
            a, b = a * (1 - w * 0.10) - 0.000 * w, b * (1 - w * 0.10) + 0.010 * w
            al = ramp[k][3] if len(ramp[k]) > 3 else 255
            out.append(unlab(L, a, b, al))
        _FINE[key] = out
        _FINE[key, 'lift'] = max(0.0, 0.36 - pts[len(pts) // 2][0]) * 0.62
    return _FINE[key]


def _hash(x, y, seed):
    n = (x * 374761393 + y * 668265263 + seed * 2147483647) & 0xffffffff
    n = (n ^ (n >> 13)) * 1274126177 & 0xffffffff
    return ((n ^ (n >> 16)) & 0xffff) / 65535.0


def _smooth(x, y, seed, cell):
    fx, fy = x / cell, y / cell
    x0, y0 = math.floor(fx), math.floor(fy)
    tx, ty = fx - x0, fy - y0
    tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
    a, b = _hash(x0, y0, seed), _hash(x0 + 1, y0, seed)
    c, d = _hash(x0, y0 + 1, seed), _hash(x0 + 1, y0 + 1, seed)
    return (a * (1 - tx) + b * tx) * (1 - ty) + (c * (1 - tx) + d * tx) * ty


# ---- what things are made of: each gives a small push to the light at a spot. sx runs around the cuboid, y down it ----
def plain(sx, y, face, seed):
    return (_hash(sx, y, seed) - 0.5) * 0.05


def cloth(folds=3.0, depth=0.10):
    def f(sx, y, face, seed):
        if face in ('top', 'bottom'):
            return (_smooth(sx, y, seed, 3) - 0.5) * 0.10
        # a fold is broad and light on its back, narrow and deep in the crease; it wanders a little and deepens as the cloth hangs
        p = (sx + _smooth(0, y, seed, 6) * 1.1 + _smooth(sx, y, seed + 2, 5) * 0.8) / folds + _hash(int(sx // folds), 3, seed) * 0.12
        p -= math.floor(p)
        wave = 1.0 - 2.4 * p if p < 0.62 else -0.49 - (p - 0.62) * 1.2 if p < 0.84 else -0.9 + (p - 0.84) * 9.0
        return wave * depth * (0.95 + min(y, 14) * 0.035) + (_hash(sx, y // 2, seed) - 0.5) * 0.05
    return f


def fur(length=3, depth=0.16):
    def f(sx, y, face, seed):
        # short locks that lie down over one another: each light where it leaves the one above, dark where it goes under the next
        o = int(_hash(sx, 0, seed) * length * 2)
        k, q = divmod(y + o, length)
        lock = (_hash(sx, k, seed + 5) - 0.5) * depth * 1.5
        return lock + (0.5 - q / max(1, length - 1)) * depth * 0.9 + (_hash(sx, y, seed) - 0.5) * 0.03
    return f


def stone(cell=4, depth=0.16):
    def f(sx, y, face, seed):
        # patches, and here and there a chip: a light edge with its shade below
        c = _hash(sx // 2, y, seed + 9)
        chip = 0.09 if c > 0.93 else -0.09 if _hash(sx // 2, y - 1, seed + 9) > 0.93 else 0.0
        return (_smooth(sx, y * 1.4, seed, cell) - 0.5) * depth * 2 + (_hash(sx // 2, y, seed) - 0.5) * 0.07 + chip
    return f


def soft(cell=5, depth=0.12):
    def f(sx, y, face, seed):
        return (_smooth(sx, y, seed, cell) - 0.5) * depth * 2
    return f


def thread(pitch=2, depth=0.10):
    def f(sx, y, face, seed):
        if face in ('top', 'bottom'):
            return (0.5 - ((sx + y) % pitch) / max(1, pitch - 1)) * depth
        return (0.5 - (y % pitch) / max(1, pitch - 1)) * depth * 2 + (_hash(sx, y, seed) - 0.5) * 0.05
    return f


def plates(size=4, depth=0.12):
    def f(sx, y, face, seed):
        row = y // size
        px_ = (sx + (size // 2 if row % 2 else 0)) % size
        py = y % size
        edge = -depth * 1.4 if (px_ == 0 or py == size - 1) else depth * (0.9 - 1.1 * py / max(1, size - 1)) + (depth * 0.35 if px_ == 1 else 0.0)
        return edge + (_hash((sx + (size // 2 if row % 2 else 0)) // size, row, seed) - 0.5) * depth
    return f


def smoke(cell=5, depth=0.18):
    def f(sx, y, face, seed):
        return (_smooth(sx, y * 0.6, seed, cell) - 0.5) * depth * 2 + (_smooth(sx, y, seed + 3, 2) - 0.5) * depth
    return f


class Skin:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
        self.px = self.img.load()
        self.boxes = {}

    # ---- where things are ----
    def faces(self, name):
        u, v, w, h, d = self.boxes[name][:5]
        return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h),
                'left': (u + d + w, v + d, d, h), 'back': (u + d + w + d, v + d, w, h)}

    def strip_x(self, name, face, x):
        """How far round the cuboid a column of a side face is: right, front, left, back."""
        u, v, w, h, d = self.boxes[name][:5]
        return {'right': 0, 'front': d, 'left': d + w, 'back': d + w + d}.get(face, 0) + x

    def set(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h and c is not None:
            if len(c) == 4 and c[3] < 255 and c[3] > 0:
                o = self.px[x, y]
                a = c[3] / 255.0
                self.px[x, y] = (int(o[0] * (1 - a) + c[0] * a), int(o[1] * (1 - a) + c[1] * a), int(o[2] * (1 - a) + c[2] * a), max(o[3], c[3]))
            else:
                self.px[x, y] = c

    # ---- the lit cuboid ----
    def box(self, name, u, v, w, h, d, ramp, grain=plain, seed=1, light=0.0, contrast=1.0, edges=1.0, dither=False, alpha=255, only=None, round=0.0, soft_edge=0):
        """Paints all six faces of a cuboid of w x h x d whose texture starts at (u, v)."""
        self.boxes[name] = (u, v, w, h, d, ramp, grain, seed, light, contrast, edges, dither, alpha, round, soft_edge)
        for face, (fx, fy, fw, fh) in self.faces(name).items():
            if only and face not in only:
                continue
            for y in range(fh):
                for x in range(fw):
                    c = self._lit(name, face, x, y)
                    if soft_edge and (x in (0, fw - 1) or y in (0, fh - 1)):
                        c = (c[0], c[1], c[2], max(0, c[3] - soft_edge))      # the rim of a face thinner: a soft thing has no hard corners
                    self.set(fx + x, fy + y, c)

    def value(self, name, face, x, y):
        u, v, w, h, d, ramp, grain, seed, light, contrast, edges = self.boxes[name][:11]
        fx, fy, fw, fh = self.faces(name)[face]
        val = FACE_LIGHT[face]
        if face in ('top', 'bottom'):
            # nearer the front and the left is a little lighter; the rim catches the light
            val += (y / max(1, fh - 1) - 0.5) * 0.08 + (0.5 - x / max(1, fw - 1)) * 0.05
            if edges and fw > 2 and fh > 2 and (x in (0, fw - 1) or y in (0, fh - 1)):
                val += (0.05 if face == 'top' else -0.04) * edges
            g = grain(x, y, face, seed)
        else:
            val += (0.5 - y / max(1, fh - 1)) * 0.22 if fh > 1 else 0.0
            if edges and fh > 2:
                if y == 0:
                    val += 0.08 * edges
                elif y == fh - 1:
                    val -= 0.10 * edges
                elif fh > 5 and y == 1:
                    val += 0.03 * edges
                elif fh > 5 and y == fh - 2:
                    val -= 0.04 * edges
            if fw > 2:                                   # it rounds away from the light: the left side keeps it, the right loses it
                val += (0.5 - x / (fw - 1)) * 0.07
                if edges:
                    val -= {0: 0.02, fw - 1: 0.06}.get(x, 0.025 if fw > 5 and x == fw - 2 else 0.0) * edges
            g = grain(self.strip_x(name, face, x), y, face, seed)
        rnd = self.boxes[name][13] if len(self.boxes[name]) > 13 else 0.0
        if rnd and fw > 1 and fh > 1:
            # a round thing: each face falls away from its middle
            dx, dy = (x - (fw - 1) / 2) / (fw / 2), (y - (fh - 1) / 2) / (fh / 2)
            val -= rnd * (dx * dx + dy * dy) * 0.5 - rnd * 0.15
        return 0.5 + (val - 0.5 + g) * contrast * 1.22 + light

    def shade(self, ramp, val, x, y, dither=False, alpha=255):
        f = fine(ramp) if len(ramp) > 1 else ramp
        val += lift(ramp) if len(ramp) > 1 else 0.0
        c = f[max(0, min(len(f) - 1, int(max(0.0, min(1.0, val)) * (len(f) - 1) + 0.5)))]
        return (c[0], c[1], c[2], alpha if c[3] == 255 else c[3])

    def _lit(self, name, face, x, y, ramp=None, push=0.0):
        b = self.boxes[name]
        fx, fy, fw, fh = self.faces(name)[face]
        return self.shade(ramp or b[5], self.value(name, face, x, y) + push, fx + x, fy + y, b[11], b[12])

    # ---- drawing on a cuboid ----
    def put(self, name, face, x, y, c):
        fx, fy, fw, fh = self.faces(name)[face]
        if 0 <= x < fw and 0 <= y < fh:
            self.set(fx + x, fy + y, c)

    def get(self, name, face, x, y):
        fx, fy, fw, fh = self.faces(name)[face]
        return self.px[fx + x, fy + y]

    def rect(self, name, face, x, y, w, h, ramp, push=0.0):
        """A patch of another stuff on a face, lit like the cuboid it lies on. ramp may be one colour."""
        fx, fy, fw, fh = self.faces(name)[face]
        for j in range(y, y + h):
            for i in range(x, x + w):
                if 0 <= i < fw and 0 <= j < fh:
                    self.set(fx + i, fy + j, self._lit(name, face, i, j, ramp, push) if isinstance(ramp, list) else ramp)

    def band(self, name, y, h, ramp, push=0.0, faces=('right', 'front', 'left', 'back')):
        """A band right round the cuboid: a belt, a hem, a collar."""
        for face in faces:
            fw = self.faces(name)[face][2]
            self.rect(name, face, 0, y, fw, h, ramp, push)

    def tone(self, name, face, x, y, by):
        """Makes one spot lighter (by > 0) or darker."""
        fx, fy, fw, fh = self.faces(name)[face]
        if 0 <= x < fw and 0 <= y < fh:
            c = self.px[fx + x, fy + y]
            t = (255, 255, 255, c[3]) if by > 0 else (8, 4, 20, c[3])
            self.px[fx + x, fy + y] = mix(c, t, abs(by))

    def stamp(self, name, face, x, y, rows, pal, flip=False):
        """A small picture, rows of letters; '.' leaves what is there. pal maps a letter to a colour, or to a float to tone by."""
        rows = [r for r in rows.strip('\n').split('\n')]
        for j, r in enumerate(rows):
            r = r[::-1] if flip else r
            for i, ch in enumerate(r):
                if ch == '.' or ch == ' ':
                    continue
                c = pal[ch]
                if isinstance(c, float):
                    self.tone(name, face, x + i, y + j, c)
                else:
                    self.put(name, face, x + i, y + j, c)

    def each(self, name, faces=('right', 'front', 'left', 'back')):
        for face in faces:
            fx, fy, fw, fh = self.faces(name)[face]
            for y in range(fh):
                for x in range(fw):
                    yield face, x, y, self.strip_x(name, face, x)

    def ragged(self, name, depth, seed=3, faces=('right', 'front', 'left', 'back'), top=False):
        """Tears the lower (or upper) edge of the side faces into tatters: those pixels become clear."""
        for face in faces:
            fx, fy, fw, fh = self.faces(name)[face]
            for x in range(fw):
                sx = self.strip_x(name, face, x)
                n = int(_hash(sx, 7, seed) * (depth + 1))
                for k in range(n):
                    yy = k if top else fh - 1 - k
                    self.px[fx + x, fy + yy] = (0, 0, 0, 0)

    def clear(self, name, face=None):
        for f, (fx, fy, fw, fh) in self.faces(name).items():
            if face is None or f == face:
                for y in range(fh):
                    for x in range(fw):
                        self.px[fx + x, fy + y] = (0, 0, 0, 0)

    def glow_from(self, other, name, face, x, y, w=1, h=1):
        """Copies a patch of another skin: for the layer that shines in the dark."""
        fx, fy, fw, fh = other.faces(name)[face]
        for j in range(y, y + h):
            for i in range(x, x + w):
                if 0 <= i < fw and 0 <= j < fh:
                    self.px[fx + i, fy + j] = other.px[fx + i, fy + j]

    def glow_where(self, other, test):
        """Copies every pixel of another skin that the test picks."""
        for y in range(self.h):
            for x in range(self.w):
                c = other.px[x, y]
                if c[3] and test(c):
                    self.px[x, y] = c

    def save(self, path):
        save(self.img, path)
