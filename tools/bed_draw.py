#!/usr/bin/env python3
"""«Under the bed»: the drawings in the dream book. They are done in seven waxes by a hand that is five years old: it presses hard, does not lift the
wax in time, colours over the line, and knows exactly what matters in each thing. One dot of the picture is one dot of the page; the paper is the page's own."""
import math, os
import numpy as np
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'gui', 'bed')
W = 128
Y, N, U, G, R, K, P = 'F2B92C', '8A5A34', '4A78C4', '5C9E4C', 'CC4438', '2F2A38', 'E47F98'       # yellow, brown, blue, green, red, black, pink


def rgb(c):
    return np.array([int(c[i:i + 2], 16) for i in (0, 2, 4)], float)


class Page:
    def __init__(self, high, seed):
        self.h = high
        self.r = np.random.default_rng(seed)
        self.c = np.zeros((high, W, 3))
        self.a = np.zeros((high, W))
        # the tooth of the paper: wax stays on what stands up of it
        g = self.r.random((high, W)) * 0.6 + np.kron(self.r.random((high // 2 + 1, W // 2 + 1)), np.ones((2, 2)))[:high, :W] * 0.4
        self.tooth = g
        self.yy, self.xx = np.mgrid[0:high, 0:W] + 0.5

    # ------------------------------------------------------------------ the wax
    def line(self, pts, c=K, w=1.7, press=1.0, wob=0.45, smooth=True):
        """A stroke through these points, as steady as such a hand is."""
        p = np.array(pts, float)
        if smooth and len(p) > 2:
            q = [p[0]]
            e = np.vstack([p[0] * 2 - p[1], p, p[-1] * 2 - p[-2]])
            for i in range(1, len(e) - 2):
                for t in np.linspace(0, 1, 7)[1:]:
                    q.append(0.5 * (2 * e[i] + (e[i + 1] - e[i - 1]) * t + (2 * e[i - 1] - 5 * e[i] + 4 * e[i + 1] - e[i + 2]) * t * t + (3 * e[i] - e[i - 1] - 3 * e[i + 1] + e[i + 2]) * t ** 3))
            p = np.array(q)
        else:
            q = [p[0]]
            for i in range(len(p) - 1):
                n = max(1, int(np.hypot(*(p[i + 1] - p[i])) / 4))
                q += [p[i] + (p[i + 1] - p[i]) * k / n for k in range(1, n + 1)]
            p = np.array(q)
        p = p + self.r.normal(0, wob, p.shape)
        d = np.full((self.h, W), 1e9)
        for a, b in zip(p[:-1], p[1:]):
            x0, x1, y0, y1 = int(min(a[0], b[0]) - w - 2), int(max(a[0], b[0]) + w + 3), int(min(a[1], b[1]) - w - 2), int(max(a[1], b[1]) + w + 3)
            x0, x1, y0, y1 = max(0, x0), min(W, x1), max(0, y0), min(self.h, y1)
            if x0 >= x1 or y0 >= y1:
                continue
            X, Yv = self.xx[y0:y1, x0:x1], self.yy[y0:y1, x0:x1]
            v = b - a
            t = np.clip(((X - a[0]) * v[0] + (Yv - a[1]) * v[1]) / max(1e-9, v @ v), 0, 1)
            d[y0:y1, x0:x1] = np.minimum(d[y0:y1, x0:x1], np.hypot(X - a[0] - v[0] * t, Yv - a[1] - v[1] * t))
        self.lay(np.clip(w / 2 + 0.5 - d, 0, 1), c, press)
        return self

    def lay(self, cover, c, press):
        a = np.clip((cover * press * 1.5 - self.tooth * 0.75) / 0.55, 0, 1) * np.clip(cover * 1.6, 0, 1)
        shade = 1.0 + (self.tooth - 0.5)[..., None] * 0.16
        new = np.clip(rgb(c) * shade, 0, 255)
        out = a + self.a * (1 - a)
        with np.errstate(divide='ignore', invalid='ignore'):
            self.c = np.where(out[..., None] > 0, (new * a[..., None] + self.c * (self.a * (1 - a))[..., None]) / np.maximum(out, 1e-9)[..., None], self.c)
        self.a = out

    def fill(self, poly, c, ang=35, gap=2.5, w=1.9, press=0.72, over=0.8):
        """Colours a shape in, to and fro, without looking too closely where it ends."""
        p = np.array(poly, float)
        t = math.radians(ang)
        ux, uy = np.array([math.cos(t), math.sin(t)]), np.array([-math.sin(t), math.cos(t)])
        s, v = p @ ux, p @ uy
        zig, k = [], 0
        for at in np.arange(v.min() + gap * 0.4, v.max(), gap):
            xs = []
            for i in range(len(p)):
                a, b = i, (i + 1) % len(p)
                if (v[a] - at) * (v[b] - at) < 0:
                    xs.append(s[a] + (s[b] - s[a]) * (at - v[a]) / (v[b] - v[a]))
            xs.sort()
            if len(xs) < 2:
                continue
            for j in range(0, len(xs) - 1, 2):
                a, b = xs[j] - over * self.r.random(), xs[j + 1] + over * self.r.random()
                if b - a < 0.8:
                    continue
                e = [ux * a + uy * at, ux * b + uy * (at + gap * 0.35)]
                if len(xs) == 2:
                    zig += e if k % 2 == 0 else e[::-1]
                else:
                    self.line(e, c, w, press, 0.3, False)
            k += 1
        if len(zig) > 1:
            self.line(zig, c, w, press, 0.3, False)
        return self

    # ------------------------------------------------------------------ figures
    def ring(self, cx, cy, rx, ry=None, c=K, w=1.7, turn=None, press=1.0):
        ry = rx if ry is None else ry
        t0 = self.r.random() * 6.28 if turn is None else turn
        n = 14
        self.line([(cx + math.cos(t0 + i / n * 6.6) * rx * (1 + 0.04 * math.sin(i * 2.1)), cy + math.sin(t0 + i / n * 6.6) * ry * (1 + 0.04 * math.cos(i * 1.7))) for i in range(n + 1)], c, w, press, 0.25)
        return self

    def disc(self, cx, cy, rx, ry=None, c=K, edge=None, ang=35, gap=2.4, press=0.75, w=1.7):
        ry = rx if ry is None else ry
        self.fill([(cx + math.cos(i / 20 * 6.2832) * rx * 0.95, cy + math.sin(i / 20 * 6.2832) * ry * 0.95) for i in range(20)], c, ang, gap, 1.9, press)
        return self.ring(cx, cy, rx, ry, edge or c, w)

    def box(self, x0, y0, x1, y1, c=K, inside=None, w=1.7, ang=35, gap=2.6, press=0.72):
        if inside:
            self.fill([(x0, y0), (x1, y0), (x1, y1), (x0, y1)], inside, ang, gap, 1.9, press)
        j = lambda: self.r.normal(0, 0.7)
        self.line([(x0 + j(), y0 + j()), (x1 + j(), y0 + j()), (x1 + j(), y1 + j()), (x0 + j(), y1 + j()), (x0 + j(), y0 - 0.6 + j())], c, w, 1.0, 0.35, False)
        return self

    def dot(self, x, y, r=1.1, c=K):
        self.lay(np.clip(r + 0.5 - np.hypot(self.xx - x, self.yy - y), 0, 1), c, 1.3)
        return self

    def face(self, cx, cy, s=1.0, mood=1, c=K):
        """Two dots and a line: 1 glad, 0 not sure, -1 sad."""
        self.dot(cx - 2.6 * s, cy - 0.8 * s, 0.9 * s ** 0.5, c).dot(cx + 2.6 * s, cy - 0.8 * s, 0.9 * s ** 0.5, c)
        self.line([(cx - 2.8 * s, cy + 2.2 * s), (cx, cy + (2.2 + 1.6 * mood) * s), (cx + 2.8 * s, cy + 2.2 * s)], c, 1.2, 1.0, 0.15)
        return self

    def head(self, x, y, r, mood=1, eyes='open'):
        """Pink laid on evenly, a thin line round it, dots and a mouth: a face has to be read however small it is."""
        self.lay(np.clip(r + 0.4 - np.hypot(self.xx - x, self.yy - y), 0, 1), 'F4C3BE', 1.25)
        self.ring(x, y, r + 0.3, r + 0.3, K, 1.15 if r < 5 else 1.6)
        e, h = r * 0.42, max(0.55, r * 0.13)
        for s in (-1, 1):
            if eyes == 'open':
                self.dot(x + s * e, y - r * 0.15, h)
            else:
                self.line([(x + s * e - r * 0.24, y - r * 0.05), (x + s * e, y + r * 0.12), (x + s * e + r * 0.24, y - r * 0.05)], K, 1.0, 1.0, 0.05)
        if mood is not None:
            self.line([(x - r * 0.42, y + r * (0.44 - 0.10 * mood)), (x, y + r * (0.44 + 0.22 * mood)), (x + r * 0.42, y + r * (0.44 - 0.10 * mood))], K if r > 4 else 'A8443F', 1.0 if r < 6 else 1.3, 1.0, 0.05)
        return self

    def man(self, x, y, h=24, shirt=R, arms=(0.3, 0.3), mood=1, legs=U):
        """Somebody: a head, a body, arms where they are wanted (up: 1, down: -1), legs. (x, y): between their feet."""
        s = h / 24.0
        self.line([(x - 1.6 * s, y - 8 * s), (x - 2.4 * s, y)], legs, 1.9 * s ** 0.5).line([(x + 1.6 * s, y - 8 * s), (x + 2.6 * s, y)], legs, 1.9 * s ** 0.5)
        self.line([(x - 2.4 * s, y), (x - 4.6 * s, y + 0.2)], K, 1.7).line([(x + 2.6 * s, y), (x + 4.8 * s, y + 0.2)], K, 1.7)
        self.fill([(x - 3 * s, y - 16 * s), (x + 3 * s, y - 16 * s), (x + 4 * s, y - 7.5 * s), (x - 4 * s, y - 7.5 * s)], shirt, 80, 1.8, 2.0, 0.95)
        for side, up in ((-1, arms[0]), (1, arms[1])):
            self.line([(x + side * 3 * s, y - 14.5 * s), (x + side * 7.5 * s, y - (14.5 + 5.5 * up) * s)], shirt, 1.6)
        r = max(3.5, 4.6 * s)
        top = y - 15.6 * s - r
        self.head(x, top, r, mood)
        for k in (-3, -1, 1, 3):
            self.line([(x + k * r * 0.24, top - r * 0.86), (x + k * r * 0.32, top - r * 1.4)], N, 1.3, 1.0, 0.15, False)
        return self

    def floor(self, y, c=N, from_=2, to=126):
        return self.line([(from_, y), ((from_ + to) / 2, y + 0.8), (to, y - 0.2)], c, 1.6, 0.9, 0.5)

    def sun(self, x, y, r=6, c=Y, rays=8):
        self.disc(x, y, r, r, c)
        for i in range(rays):
            a = i / rays * 6.2832 + 0.2
            self.line([(x + math.cos(a) * (r + 2.5), y + math.sin(a) * (r + 2.5)), (x + math.cos(a) * (r + 6), y + math.sin(a) * (r + 6))], c, 1.6, 1.0, 0.3, False)
        return self

    def moon(self, x, y, r=6, c=Y):
        n = 9
        a = [(x + math.cos(t) * r, y + math.sin(t) * r) for t in np.linspace(-2.1, 2.1, n)]
        b = [(x + r * 0.55 + math.cos(t) * r * 0.85 - r * 0.62, y + math.sin(t) * r * 0.82) for t in np.linspace(1.75, -1.75, n)]
        self.fill(a + b, c, 60, 1.9, 1.8, 0.95)
        return self.line(a + b + a[:1], c, 1.4)

    def star(self, x, y, r=2.6, c=Y):
        for a in (0.2, 1.25, 2.3):
            self.line([(x - math.cos(a) * r, y - math.sin(a) * r), (x + math.cos(a) * r, y + math.sin(a) * r)], c, 1.2, 1.0, 0.1, False)
        return self

    def bed(self, x0, y0, x1, y1, quilt=(R, U, Y, G)):
        """A bed from its side: posts, a mattress, a quilt in patches. y1 is the floor."""
        m = y0 + (y1 - y0) * 0.42
        self.line([(x0, y0 - 5), (x0, y1)], N, 2.4).line([(x1, y0 + 1), (x1, y1)], N, 2.4)
        self.line([(x0, y0 + 1), (x0 + 1, m)], N, 2.0)
        self.box(x0 + 2, y0 + 4, x1 - 1, m + 2, K)
        n = 5
        w = (x1 - x0 - 16) / n
        for i in range(n):
            self.fill([(x0 + 14 + i * w, y0 + 3), (x0 + 14 + (i + 1) * w, y0 + 3), (x0 + 14 + (i + 1) * w, m + 5), (x0 + 14 + i * w, m + 5)], quilt[i % len(quilt)], 30 + 50 * (i % 2), 2.2)
        self.line([(x0 + 14, y0 + 3), (x1 - 2, y0 + 3), (x1 - 2, m + 5), (x0 + 14, m + 5), (x0 + 14, y0 + 3)], K, 1.4, 1.0, 0.4, False)
        return self

    def save(self, name):
        a = self.a
        im = np.dstack([self.c, np.where(a < 0.06, 0, a * 255)]).clip(0, 255).astype('uint8')
        im[im[..., 3] == 0] = 0
        os.makedirs(OUT, exist_ok=True)
        Image.fromarray(im, 'RGBA').save(os.path.join(OUT, name + '.png'))


MADE = []


def draws(name, high):
    def go(f):
        p = Page(high, sum(ord(ch) * (i + 3) for i, ch in enumerate(name)))
        f(p)
        p.save(name)
        MADE.append(name)
    return go


# ================================================================ the room
@draws('light', 76)
def _(p):
    p.fill([(38, 63), (116, 63), (104, 75), (16, 75)], Y, 8, 2.6, 2.3, 0.8)      # the light pours out along the floor
    p.fill([(40, 46), (114, 46), (114, 62), (40, 62)], Y, 3, 2.0, 2.4, 1.0)
    p.bed(36, 22, 118, 62)
    p.head(45.5, 25.5, 4.6, 1, 'shut')
    p.floor(62)
    p.man(17, 70, 24, U, (0.1, 0.9), 1, N)
    for x, y in ((29, 38), (22, 24), (31, 15)):              # music
        p.dot(x, y, 1.7, R).line([(x + 1.5, y), (x + 1.5, y - 7), (x + 4.4, y - 5.2)], R, 1.3, 1.0, 0.15, False)


@draws('room', 80)
def _(p):
    p.box(3, 3, 124, 74, K, None, 1.8)
    p.line([(3, 52), (30, 50), (124, 51)], N, 1.5)
    p.bed(8, 26, 58, 66)
    p.head(16, 30, 4.8, 1, 'shut')
    p.box(70, 10, 98, 32, N, U, 1.9, 20)
    p.line([(84, 10), (84, 32)], N, 1.6).line([(70, 21), (98, 21)], N, 1.6)
    p.moon(91, 16, 4)
    p.box(104, 14, 120, 58, N, None, 1.9)
    p.line([(112, 15), (112, 57)], N, 1.4).dot(110, 38, 1.2, Y).dot(114, 38, 1.2, Y)
    p.disc(84, 62, 16, 6, R, U, 10)
    p.dot(64, 69, 1.4, K)
    p.line([(60, 78), (62, 72)], R, 1.4).line([(60, 74.5), (62, 72), (64.6, 73.8)], R, 1.4, 1.0, 0.1, False)


@draws('night', 72)
def _(p):
    p.fill([(4, 4), (124, 4), (124, 50), (4, 50)], K, 28, 3.4, 2.4, 0.55)
    p.box(92, 8, 118, 60, N, Y, 2.0, 70, 2.1, press=1.0)
    p.line([(92, 8), (101, 12), (101, 64), (92, 60)], N, 2.0, 1.0, 0.4, False).dot(98.5, 38, 1.4, K)
    for k in range(6):
        p.line([(94 - k, 60 + k * 1.6), (12, 60 + k * 2.0 - 3)], Y, 2.0, 0.8, 0.5)
    p.box(24, 12, 56, 40, N, U, 1.9, 60)
    p.moon(43, 24, 6)
    p.star(31, 18).star(51, 34).star(32, 33, 2)
    p.floor(61, N, 2, 92)
    p.man(74, 69, 17, R, (0.9, 0.9), 1, K)


@draws('child', 76)
def _(p):
    p.box(6, 20, 122, 66, N, None, 2.2)
    p.disc(38, 34, 27, 14, U, U, 10, 3.4, 0.3)               # the pillow
    p.lay(np.clip(1 - (np.hypot((p.xx - 38) / 14, (p.yy - 33) / 13) - 1) * 13, 0, 1), 'F4C3BE', 1.15)
    p.ring(38, 33, 14, 13, K, 1.8)
    for x in (32, 44):
        p.line([(x - 3, 32), (x, 34.4), (x + 3, 32)], K, 1.5, 1.0, 0.15)
        p.disc(x - 1 + (x > 38) * 2, 38, 2.4, 1.6, P, P, press=0.7)
    p.line([(35, 40), (38, 41.8), (41, 40)], K, 1.4, 1.0, 0.15)
    for k in range(7):
        a = -2.7 + k * 0.36
        p.line([(38 + math.cos(a) * 12.5, 33 + math.sin(a) * 12), (38 + math.cos(a + 0.12) * 17, 33 + math.sin(a + 0.12) * 16.5)], N, 1.9, 1.0, 0.3)
    cs = (R, Y, G, U, P)
    for i in range(6):
        for j in range(2):
            x, y = 54 + i * 11.2, 41 + j * 11.5
            p.fill([(x, y), (x + 11, y), (x + 11, y + 11), (x, y + 11)], cs[(i * 2 + j * 3) % 5], 25 + 65 * ((i + j) % 2), 2.3)
    p.line([(53, 64), (53, 41), (70, 38), (121, 41)], K, 1.8)
    for k, (x, y, s) in enumerate(((62, 27, 3), (72, 19, 4), (85, 11, 5.4))):
        p.line([(x, y), (x + s, y), (x, y + s * 1.1), (x + s * 1.1, y + s * 1.1)], U, 1.5, 1.0, 0.15, False)


@draws('shoebox', 66)
def _(p):
    p.fill([(26, 24), (100, 24), (100, 56), (26, 56)], N, 12, 3.0, 2.2, 0.55)
    p.box(26, 24, 100, 56, N, None, 2.2)
    p.line([(26, 24), (38, 12), (112, 12), (100, 24)], N, 2.0, 1.0, 0.4, False).line([(112, 12), (112, 44), (100, 56)], N, 2.0, 1.0, 0.4, False)
    p.box(48, 33, 78, 46, K, None, 1.3)
    p.line([(52, 41), (56, 37), (60, 41), (64, 37), (68, 41), (74, 38)], R, 1.6)
    p.disc(56, 17, 4.6, 4.6, R, K)                            # what peeps out: a button, a top, a badge
    p.dot(54.4, 16, 0.7).dot(57.6, 16, 0.7).dot(54.4, 18.6, 0.7).dot(57.6, 18.6, 0.7)
    p.fill([(70, 16), (84, 16), (77, 25)], U, 60, 1.9).line([(70, 16), (84, 16), (77, 25), (70, 16)], K, 1.3, 1.0, 0.3, False).line([(77, 16), (77, 9)], K, 1.5)
    p.star(95, 16, 4.4)
    p.floor(57)
    p.line([(12, 50), (18, 40), (22, 32)], R, 1.6).line([(17.6, 34), (22, 31.5), (23.6, 36.5)], R, 1.6, 1.0, 0.1, False)


@draws('badges', 64)
def _(p):
    # seven, in two rows, each with a ribbon; the last is black, and looks back
    at = [(17, 14), (48, 14), (80, 14), (111, 14), (32, 42), (64, 42), (96, 42)]
    for i, ((x, y), c, d) in enumerate(zip(at, (R, U, G, P, N, '7E5AA6', K), (Y, R, U, G, Y, P, R))):
        p.fill([(x - 5, y + 7), (x - 1, y + 9), (x - 3, y + 18), (x - 7, y + 16)], d, 75, 1.8).fill([(x + 5, y + 7), (x + 1, y + 9), (x + 3, y + 18), (x + 7, y + 16)], d, 105, 1.8)
        for k in range(10):
            a = k / 10 * 6.283
            p.disc(x + math.cos(a) * 8.6, y + math.sin(a) * 8.6, 2.0, 2.0, c, c, press=1.0, gap=1.8, w=1.4)
        if i < 6:
            p.disc(x, y, 7, 7, Y, K, press=0.9, gap=2.0, w=1.3)
            for k in range(i + 1):
                p.dot(x + (k % 3 - (min(i, 2) if k < 3 else i - 3) / 2) * 3.8, y + (0 if i < 3 else -1.8 if k < 3 else 2.2), 1.0, K)
        else:
            p.disc(x, y, 7, 7, K, K, press=1.2, gap=1.6, w=1.4).disc(x - 2.7, y - 0.6, 1.7, 1.8, Y, Y, press=1.6, gap=1.1).disc(x + 2.7, y - 0.6, 1.7, 1.8, Y, Y, press=1.6, gap=1.1)


@draws('carpet', 70)
def _(p):
    cs = (R, R, U, Y, R, G)
    for i in range(26):
        x = 5 + i * 4.8 + p.r.normal(0, 0.8)
        top = 16 + p.r.random() * 14
        if 52 < x < 78:
            continue
        c = cs[int(p.r.integers(0, len(cs)))]
        p.line([(x, 60), (x + p.r.normal(0, 1.2), (60 + top) / 2), (x + p.r.normal(0, 1.8), top)], c, 3.0, 0.95, 0.4)
        p.ring(x, top - 1.5, 2.3, 2.6, c, 1.8)
    p.line([(56, 62), (60, 48), (68, 38), (64, 26)], N, 2.0, 0.6).line([(76, 62), (72, 50), (77, 38), (73, 27)], N, 2.0, 0.6)
    p.man(65, 62, 22, Y, (0.8, 0.2), 1, K)
    p.disc(84, 57, 3.4, 3.4, U, K).dot(83, 56.4, 0.6).dot(85.4, 57.8, 0.6)
    p.floor(63)
    p.sun(12, 8, 4.5)


@draws('town', 72)
def _(p):
    def house(x, y, w, h, wall, roof):
        p.box(x, y, x + w, y + h, K, wall, 1.6, 80)
        p.fill([(x - 3, y), (x + w / 2, y - h * 0.62), (x + w + 3, y)], roof, 20, 2.1).line([(x - 3, y), (x + w / 2, y - h * 0.62), (x + w + 3, y), (x - 3, y)], K, 1.6, 1.0, 0.4, False)
        p.box(x + w * 0.36, y + h * 0.42, x + w * 0.64, y + h, K, N, 1.3)
        p.box(x + w * 0.10, y + h * 0.18, x + w * 0.32, y + h * 0.40, K, Y, 1.0, press=1.0)
    house(10, 24, 22, 20, Y, R)
    house(40, 19, 19, 25, P, U)
    house(67, 25, 24, 19, G, R)
    p.disc(107, 26, 11, 11, None or 'FFFFFF', R, press=0.0).line([(107, 26), (107, 18.5)], K, 1.7).line([(107, 26), (112.5, 28)], K, 1.7).line([(100, 36), (98, 43)], R, 1.8).line([(114, 36), (116, 43)], R, 1.8)
    p.line([(3, 45), (125, 45)], G, 2.0)
    p.line([(3, 64), (60, 66), (125, 64)], K, 1.6).line([(3, 68), (60, 70), (125, 68)], K, 1.4)
    for x in range(8, 124, 8):
        p.line([(x, 63.5), (x + 1, 70)], N, 1.6, 0.9, 0.2, False)
    p.box(84, 50, 102, 62, K, R, 1.6).box(98, 45, 107, 62, K, R, 1.6).line([(88, 50), (88, 44)], K, 2.2)
    for k, c in enumerate((U, Y)):
        p.box(60 - k * 24, 52, 80 - k * 24, 62, K, c, 1.6)
        p.line([(80 - k * 24, 59), (84 - k * 24, 59)], K, 1.5)
    for x in (88, 96, 104, 65, 75, 41, 51):
        p.ring(x, 63, 2.6, 2.6, K, 1.5)
    for k in range(3):
        p.ring(82 - k * 9, 41 - k * 2.6, 2.6 + k, 2.2 + k * 0.7, K, 1.2, press=0.6)


@draws('desk', 74)
def _(p):
    p.box(30, 26, 116, 33, N, N, 2.0, 5)
    p.line([(36, 33), (35, 68)], N, 2.8).line([(110, 33), (111, 68)], N, 2.8)
    p.box(80, 36, 106, 50, N, None, 1.8).dot(93, 43, 1.5, Y)
    p.line([(98, 25), (98, 15), (88, 8)], K, 1.8, 1.0, 0.3, False)
    p.fill([(90, 3), (97, 9), (84, 17), (77, 9)], R, 40, 1.9).line([(90, 3), (97, 9), (84, 17), (77, 9), (90, 3)], K, 1.5, 1.0, 0.3, False)
    for k in range(5):
        p.line([(78 - k * 2.2, 12 + k * 1.3), (70 - k * 5.5, 25)], Y, 1.8, 0.8, 0.4, False)
    p.line([(46, 25), (58, 12)], G, 2.6).line([(58, 12), (60, 10)], N, 1.6)
    p.line([(62, 25), (66, 14)], R, 2.6).box(38, 21, 52, 26, K, U, 1.3)
    p.line([(31, 28), (24, 30), (22, 50), (20, 69)], Y, 3.4, 1.0, 0.4)
    for k in range(8):
        p.line([(21.5 - k * 0.2 + (0 if k > 3 else 1), 34 + k * 4.4), (24.4 - k * 0.2, 34 + k * 4.4)], K, 1.1, 1.0, 0.1, False)
    p.man(11, 69, 17, U, (0.6, 0.9), 1, R)
    p.floor(69)


@draws('mending', 66)
def _(p):
    p.disc(70, 42, 30, 15, R, K, 15, 2.3, 0.9)
    for x in (52, 62, 78, 88):
        p.line([(70, 28), (x, 42), (70 + (x - 70) * 0.6, 56)], K, 1.2, 0.8)
    p.fill([(62, 27), (70, 24), (78, 27), (70, 30)], G, 10, 1.6).line([(70, 26), (70, 21)], G, 1.8)
    for x, y, tx, ty, c in ((54, 32, 47, 14, U), (88, 32, 95, 13, Y), (97, 40, 110, 27, G)):
        p.line([(x, y), (tx, ty)], K, 1.3, 1.0, 0.2, False).disc(tx, ty, 2.7, 2.7, c, c)
    p.line([(20, 52), (24, 38), (34, 34), (44, 38), (53, 33)], U, 1.5)       # a needle with its thread
    p.line([(11, 60), (23, 45)], K, 1.8)
    p.disc(25, 18, 8.5, 8.5, Y, K)
    for dx, dy in ((-2.6, -2.6), (2.6, -2.6), (-2.6, 2.6), (2.6, 2.6)):
        p.dot(25 + dx, 18 + dy, 1.1)
    p.floor(60, N, 30, 124)


# ================================================================ toys
@draws('torch', 66)
def _(p):
    p.fill([(38, 32), (96, 6), (98, 58), (38, 38)], Y, 8, 2.6, 2.4, 0.85)
    p.man(20, 58, 30, U, (0.2, 0.0), 1, N)
    p.box(29, 31, 38, 39, K, R, 1.6)
    p.line([(101, 58), (99, 40), (104, 28), (112, 26), (119, 33), (121, 58)], K, 1.8)       # it is only a jacket
    p.fill([(101, 58), (99, 40), (104, 28), (112, 26), (119, 33), (121, 58)], G, 70, 2.4)
    p.line([(110, 28), (110, 58)], K, 1.4).dot(112.5, 36, 0.9).dot(112.5, 43, 0.9).dot(112.5, 50, 0.9)
    p.line([(110, 26), (110, 21), (107, 19), (109, 16)], K, 1.4)
    p.floor(59)


@draws('yoyo', 56)
def _(p):
    p.man(20, 50, 28, G, (0.0, 0.3), 1, K)
    p.line([(29, 27), (48, 22), (72, 30), (92, 26)], K, 1.2)
    p.disc(102, 25, 11, 11, R, K).disc(102, 25, 4.6, 4.6, Y, K)
    for k in range(3):
        p.line([(84 - k * 9, 13 + k), (78 - k * 9, 18 + k * 0.6), (82 - k * 9, 24)], U, 1.4, 0.8)
    p.floor(51)


@draws('sling', 56)
def _(p):
    p.line([(26, 53), (27, 36)], N, 4.4).line([(27, 37), (16, 24), (15, 12)], N, 4.0).line([(27, 37), (38, 25), (39, 12)], N, 4.0)
    p.line([(15, 13), (28, 24), (39, 13)], R, 2.0).box(25, 22, 32, 28, K, N, 1.4)
    for k, (x, y, c) in enumerate(((56, 25, U), (74, 18, G), (92, 24, P), (106, 14, Y))):
        p.disc(x, y, 4.2, 4.2, c, K)
        p.line([(x - 12, y + 1.5), (x - 7, y + 0.4)], K, 1.1, 0.7, 0.2, False)
    p.line([(118, 4), (118, 40)], K, 2.0).line([(113, 10), (117, 13)], R, 1.5).line([(112, 16), (117, 15)], R, 1.5)
    p.floor(54)


@draws('pistol', 56)
def _(p):
    p.box(20, 18, 56, 31, K, G, 1.8).box(24, 31, 35, 48, K, G, 1.8).box(26, 9, 42, 18, K, U, 1.6)
    p.box(56, 21, 63, 27, K, Y, 1.6).line([(38, 31), (41, 38), (35, 39)], K, 1.6)
    for k in range(9):
        t = k / 8
        p.disc(68 + k * 4.4, 24 - math.sin(t * 2.6) * 5 + t * t * 17, 1.4 + 0.12 * k, 1.8 + 0.12 * k, U, U, press=1.0)
    p.disc(114, 45, 9, 7, K, K, 20, 2.6, 0.45).face(114, 44, 0.9, -1)
    p.line([(101, 37), (97, 32)], U, 1.4).line([(107, 33), (106, 27)], U, 1.4).line([(121, 35), (124, 30)], U, 1.4)
    p.floor(53)


@draws('top', 56)
def _(p):
    p.line([(64, 4), (64, 14)], N, 3.0)
    p.fill([(40, 18), (88, 18), (84, 28), (44, 28)], R, 0, 2.1, press=0.95).fill([(44, 28), (84, 28), (76, 38), (52, 38)], Y, 0, 2.1, press=0.95).fill([(52, 38), (76, 38), (64, 50)], U, 0, 2.0, press=0.95)
    p.line([(40, 18), (64, 13), (88, 18), (64, 50), (40, 18)], K, 1.8, 1.0, 0.4, False)
    for s in (-1, 1):
        for k in range(3):
            x = 64 + s * (32 + k * 8)
            p.line([(x, 14 + k * 2), (x + s * 4, 25), (x, 36 - k * 2)], U, 1.5, 0.85)
    p.line([(48, 52), (64, 54), (80, 52)], N, 1.6)
    for x, y in ((14, 14), (112, 40)):
        p.dot(x, y, 1.6, G).line([(x + 1.4, y), (x + 1.4, y - 7), (x + 4.4, y - 5.4)], G, 1.2, 1.0, 0.1, False)


@draws('plane', 56)
def _(p):
    p.line([(4, 46), (22, 36), (40, 40), (56, 28), (70, 26)], U, 1.4, 0.7)
    p.fill([(66, 32), (118, 12), (84, 36)], U, 20, 3.2, 1.6, 0.4)
    p.line([(66, 32), (118, 12), (84, 36), (66, 32)], K, 1.8, 1.0, 0.3, False).line([(118, 12), (90, 47), (84, 36)], K, 1.8, 1.0, 0.3, False)
    p.man(92, 27, 15, R, (0.95, 0.95), 1, K)
    p.disc(18, 12, 9, 5, U, U, 5, 2.4, 0.5).disc(29, 14, 8, 4.4, U, U, 5, 2.4, 0.5)
    p.sun(112, 46, 4, rays=6)


@draws('car', 56)
def _(p):
    p.fill([(22, 30), (38, 28), (48, 16), (78, 16), (88, 28), (108, 31), (108, 43), (22, 43)], R, 25, 2.3, press=0.95)
    p.line([(22, 43), (22, 30), (38, 28), (48, 16), (78, 16), (88, 28), (108, 31), (108, 43), (22, 43)], K, 1.8, 1.0, 0.35, False)
    p.fill([(49, 18), (77, 18), (84, 29), (43, 29)], 'F6EFDF', 0, 1.6, 2.4, 1.3)
    p.line([(43, 29), (50, 18), (77, 18), (84, 29), (43, 29)], K, 1.5, 1.0, 0.3, False).line([(63.5, 18), (63.5, 29)], K, 1.5, 1.0, 0.2, False)
    p.head(56, 23.6, 3.9, 1).head(71, 23.6, 3.9, 0)
    for x in (39, 90):
        p.disc(x, 44, 7, 7, K, K).disc(x, 44, 2.6, 2.6, Y, Y, press=1.0)
    p.line([(22, 36), (13, 36)], N, 2.0).ring(8, 31.5, 4, 4, Y, 2.2).ring(8, 40.5, 4, 4, Y, 2.2)
    p.disc(107, 35, 2.4, 3, Y, K)
    p.floor(52)


@draws('bear', 70)
def _(p):
    for s in (-1, 1):
        p.disc(64 + s * 12, 10, 5, 5, N, K)
        p.disc(64 + s * 22, 40, 6, 10, N, K, 60)
        p.disc(64 + s * 14, 60, 9, 6, N, K, 10).disc(64 + s * 15, 60, 3.6, 3, P, P, press=0.8)
    p.disc(64, 44, 20, 18, N, K, 25, 2.3).disc(64, 46, 11, 11, Y, Y, 25, 2.5, 0.5)
    p.disc(64, 19, 15, 13, N, K, 40, 2.3)
    p.disc(64, 24, 6.4, 4.8, Y, K, press=0.6).dot(64, 22, 1.9)
    p.line([(64, 24), (64, 26.4)], K, 1.2).line([(60.6, 27), (64, 28.2), (67.4, 27)], K, 1.3)
    for ex in (57, 71):
        p.lay(np.clip(3.7 - np.hypot(p.xx - ex, p.yy - 16), 0, 1), 'F6EFDF', 1.3)
    p.dot(57.4, 16, 1.7).disc(71, 16, 2.4, 2.4, U, K, press=1.1)                      # one eye is a button
    p.line([(78, 34), (82, 38)], R, 1.4).line([(82, 33), (79, 39)], R, 1.4).line([(76, 30), (84, 42)], K, 1.1)
    p.floor(67)


@draws('squad', 66)
def _(p):
    for i, (x, y) in enumerate(((20, 58), (46, 58), (72, 58), (104, 60))):
        late = i == 3
        p.box(x - 5, y - 27, x + 5, y - 13, K, R, 1.6, 75, press=0.95)
        p.line([(x - 5, y - 26), (x + 5, y - 14)], 'F4EFE2', 1.6, 1.4).line([(x + 5, y - 26), (x - 5, y - 14)], 'F4EFE2', 1.6, 1.4)
        a = 5 if i % 2 == 0 else -4
        p.line([(x - 2, y - 13), (x - 3 - a * 0.7, y)], U, 3.0).line([(x + 2, y - 13), (x + 2 + a, y - (2 if late else 0))], U, 3.0)
        p.head(x, y - 31.6, 4.4, 1 if late else 0)
        p.box(x - 4.6, y - 48, x + 4.6, y - 36, K, K, 1.4, press=0.95)
        p.line([(x, y - 48), (x + 1, y - 53)], Y, 2.0)
        p.line([(x + 7, y - 14), (x + (13 if late else 9), y - 44)], N, 2.0)
    p.floor(61)


@draws('captain', 72)
def _(p):
    x, y = 60, 64
    p.box(x - 9, y - 34, x + 9, y - 16, K, U, 1.8, 75, press=0.95)
    for k in range(3):
        p.dot(x, y - 31 + k * 5.4, 1.3, Y)
    p.disc(x - 11, y - 33, 3.6, 2.4, Y, K).disc(x + 11, y - 33, 3.6, 2.4, Y, K)
    p.line([(x, y - 16), (x, y)], K, 4.6)                     # one leg
    p.line([(x - 8, y - 15), (x + 8, y - 15)], R, 3.0)
    p.line([(x - 9, y - 31), (x - 18, y - 22), (x - 15, y - 14)], U, 3.2)
    p.line([(x + 9, y - 31), (x + 20, y - 36), (x + 11, y - 46)], U, 3.2)       # he salutes
    p.head(x, y - 42, 7, None)
    p.line([(x - 5, y - 39.5), (x - 1, y - 40.6), (x, y - 39.4), (x + 1, y - 40.6), (x + 5, y - 39.5)], N, 2.0)
    p.fill([(x - 13, y - 48), (x, y - 58), (x + 13, y - 48)], K, 10, 1.9, press=0.95).line([(x - 13, y - 48), (x, y - 58), (x + 13, y - 48), (x - 13, y - 48)], K, 1.6, 1.0, 0.3, False)
    p.line([(x, y - 57), (x + 3, y - 62)], R, 3.0)
    p.fill([(88, 62), (102, 30), (116, 62)], 'E9DEC4', 60, 2.2).line([(86, 63), (102, 28), (118, 63)], R, 2.0, 1.0, 0.3, False).line([(102, 28), (102, 18)], N, 1.6)
    p.fill([(102, 18), (113, 21), (102, 25)], R, 30, 1.7)
    p.floor(65)


# ================================================================ building
@draws('fort', 72)
def _(p):
    p.fill([(18, 62), (30, 24), (46, 16), (64, 24), (84, 15), (100, 23), (112, 62), (82, 62), (76, 38), (54, 38), (48, 62)], U, 70, 2.5)
    for x, y, c in ((32, 36, R), (28, 50, Y), (98, 34, G), (102, 50, R), (64, 30, Y)):
        p.box(x - 5, y - 5, x + 5, y + 5, K, c, 1.2, press=0.95)
    p.line([(18, 62), (30, 24), (46, 16), (64, 24), (84, 15), (100, 23), (112, 62)], K, 1.9)
    p.line([(48, 62), (54, 38), (76, 38), (82, 62)], K, 1.7)
    p.line([(46, 16), (46, 8)], N, 3.0).line([(84, 15), (84, 7)], N, 3.0)
    p.fill([(52, 61), (56, 40), (74, 40), (79, 61)], Y, 20, 2.2, press=0.8)
    p.man(65, 62, 18, R, (-0.4, -0.4), 1, K)
    p.disc(12, 55, 7, 6, K, K, 20, 2.6, 0.4).face(12, 54, 0.8, -1)
    p.line([(7, 49), (5, 43)], K, 1.6).line([(16, 49), (18, 43)], K, 1.6)
    p.floor(63)


@draws('defence', 66)
def _(p):
    for i in range(7):
        x = 18 + i * 11
        lean = max(0, 1.0 - i / 5.0)
        dx = lean * 13
        p.fill([(x + dx, 34 + lean * 5), (x + dx + 5, 34 + lean * 5), (x + 5, 58), (x, 58)], K, 80, 2.0, press=0.8)
        p.line([(x, 58), (x + dx, 34 + lean * 5), (x + dx + 5, 34 + lean * 5), (x + 5, 58)], K, 1.6, 1.0, 0.3, False)
        p.dot(x + dx * 0.7 + 2.5, 42 + lean * 3, 1.0, 'F6EFDF').dot(x + dx * 0.35 + 2.5, 50 + lean, 1.0, 'F6EFDF')
    p.disc(111, 50, 9, 8, K, K, 20, 2.7, 0.42)
    p.ring(108, 48, 2.0, 2.0, K, 1.1).ring(114, 48, 2.0, 2.0, K, 1.1).ring(111, 54, 2.2, 1.7, R, 1.4)
    p.line([(105, 43), (102, 34)], K, 1.8).line([(115, 42), (118, 33)], K, 1.8)
    p.line([(7, 40), (14, 40)], R, 1.6).line([(6, 46), (13, 46)], R, 1.6)
    for k, a in enumerate((-2.4, -1.9, -1.4, -0.9)):
        p.line([(98 + math.cos(a) * 9, 30 + math.sin(a) * 9), (98 + math.cos(a) * 16, 30 + math.sin(a) * 16)], R, 1.8, 1.0, 0.3, False)
    p.line([(6, 10), (30, 17), (56, 10), (82, 16)], G, 1.4)
    for x, y, c in ((16, 15, R), (30, 19, Y), (43, 15.5, U), (57, 12, P), (70, 15.5, Y)):
        p.disc(x, y + 2, 2.4, 3.0, c, c, press=1.1)
    p.floor(59)


# ================================================================ drawing
@draws('crayons', 76)
def _(p):
    cs = (Y, N, U, G, R, K, P)
    for i, c in enumerate(cs):
        x, y = 10 + i * 17.4, 58
        p.fill([(x - 3.6, y - 20), (x + 3.6, y - 20), (x + 3.6, y + 10), (x - 3.6, y + 10)], c, 85, 1.9, 2.2, 1.0)
        p.fill([(x - 3.2, y - 20), (x + 3.2, y - 20), (x + 0.6, y - 28), (x - 0.6, y - 28)], c, 85, 1.6, 2.0, 1.0)
        p.line([(x - 3.8, y + 10), (x - 3.8, y - 20), (x, y - 28.6), (x + 3.8, y - 20), (x + 3.8, y + 10), (x - 3.8, y + 10)], K, 1.2, 0.9, 0.2, False)
        p.line([(x - 3.6, y - 12), (x + 3.6, y - 12)], K, 1.1, 0.9, 0.1, False).line([(x - 3.6, y + 3), (x + 3.6, y + 3)], K, 1.1, 0.9, 0.1, False)
    p.sun(10, 13, 3.6, rays=7)
    for k in range(3):
        p.line([(21, 6 + k * 5.6), (34, 7 + k * 5.6)], N, 2.0)
    p.line([(23, 4), (23, 20)], N, 1.7).line([(32, 4), (32, 20)], N, 1.7)
    p.line([(38, 15), (43, 11), (48, 15), (53, 11)], U, 2.2)
    for x in (57, 61, 65, 69):
        p.line([(x, 19), (x - 1, 12), (x + 1.4, 7)], G, 1.7)
    p.line([(73, 14), (87, 13)], R, 2.8)
    p.disc(97, 13, 6, 7, K, K, 20, 1.6, 1.1)
    p.ring(114, 13, 7, 7, P, 2.0).dot(111.6, 11, 1.1, P).dot(116.6, 11, 1.1, P).line([(110.4, 15), (114, 17.6), (117.8, 15)], P, 1.7)


@draws('friend', 74)
def _(p):
    p.line([(8, 58), (32, 48), (62, 58), (38, 70), (8, 58)], K, 1.5, 1.0, 0.3, False)       # the leaf he has jumped off
    p.line([(28, 62), (33, 57), (38, 62), (43, 57)], U, 1.2, 0.5)
    x, y = 74, 60
    p.fill([(x - 9, y - 34), (x + 9, y - 34), (x + 10, y - 13), (x - 10, y - 13)], R, 0, 3.6, 2.4, 0.95)
    p.line([(x - 9, y - 34), (x + 9, y - 34), (x + 10, y - 13), (x - 10, y - 13), (x - 9, y - 34)], K, 1.7, 1.0, 0.3, False)
    p.line([(x - 9, y - 31), (x - 21, y - 40), (x - 26, y - 51)], R, 2.8).line([(x + 9, y - 31), (x + 21, y - 23)], R, 2.8)
    p.line([(x - 5, y - 13), (x - 7, y - 1), (x - 12, y)], U, 2.6).line([(x + 5, y - 13), (x + 7, y - 1), (x + 12, y)], U, 2.6)
    p.disc(x, y - 45, 11, 11, Y, K, 30, 2.8, 0.6).face(x, y - 46, 1.7, 1)
    for k in range(5):
        p.line([(x - 8 + k * 4, y - 55), (x - 10 + k * 5, y - 60)], N, 1.8)
    for k in range(3):
        p.line([(42 - k * 1.5, 14 + k * 5), (38 - k * 1.5, 10 + k * 5)], K, 1.2)
    p.man(108, 62, 19, G, (0.9, 0.1), 1, N)
    p.floor(63, N, 60, 126)


# ================================================================ who gets up in the dark
@draws('dust', 72)
def _(p):
    def dust(x, y, r, mood):
        for s in (-1, 1):
            p.fill([(x + s * r * 0.25, y - r * 0.7), (x + s * r * 0.75, y - r * 0.6), (x + s * r * 0.9, y - r * 1.9), (x + s * r * 0.45, y - r * 1.75)], K, 85, 2.4, 1.9, 0.5)
            p.line([(x + s * r * 0.25, y - r * 0.8), (x + s * r * 0.45, y - r * 1.8), (x + s * r * 0.92, y - r * 1.9), (x + s * r * 0.75, y - r * 0.6)], K, 1.5)
        n = 26
        pts = [(x + math.cos(i / n * 6.6) * r * (1.10 if i % 2 else 0.88), y + math.sin(i / n * 6.6) * r * (1.05 if i % 2 else 0.86)) for i in range(n + 1)]
        p.fill([(x + math.cos(i / 16 * 6.283) * r * 0.92, y + math.sin(i / 16 * 6.283) * r * 0.9) for i in range(16)], K, 30, 2.7, 1.9, 0.45)
        p.line(pts, K, 1.6, 1.0, 0.3, False)
        e = r / 11
        for s in (-1, 1):
            p.lay(np.clip(3.5 * e - np.hypot(p.xx - x - s * 4.6 * e, p.yy - y + 2.4 * e), 0, 1), Y, 1.4)
            p.ring(x + s * 4.6 * e, y - 2.4 * e, 3.5 * e, 3.5 * e, K, 1.2).dot(x + s * 4.2 * e, y - 1.8 * e, 0.9 * e)
        p.lay(np.clip(1.2 - np.maximum(np.abs(p.xx - x) - 3.4 * e, np.abs(p.yy - y - 4.6 * e) - 0.9), 0, 1), 'F6EFDF', 1.3)
        p.line([(x - 3.6 * e, y + (4.6 - 0.8 * mood) * e), (x, y + (4.6 + 0.8 * mood) * e), (x + 3.6 * e, y + (4.6 - 0.8 * mood) * e)], K, 1.2, 1.0, 0.1)
    dust(28, 47, 14, 1.0)
    dust(64, 53, 10, -1.0)
    dust(101, 46, 15.5, 1.2)
    p.line([(56, 40), (60, 36), (64, 40)], K, 1.1, 0.6).line([(48, 62), (52, 58), (56, 62)], K, 1.1, 0.6)
    p.line([(4, 12), (124, 11)], N, 2.6)
    p.line([(4, 5), (124, 4)], N, 2.6).line([(63, 5), (63, 11)], N, 1.6)          # the wardrobe they live under
    p.floor(64)


@draws('sock', 66)
def _(p):
    path = [(8, 54), (22, 44), (36, 50), (50, 58), (64, 50), (76, 38), (90, 34)]
    cs = (R, U, Y, G, R, U)
    for i in range(len(path) - 1):
        a, b = path[i], path[i + 1]
        p.line([a, ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2 + (1 if i % 2 else -1)), b], cs[i], 11, 0.62, 0.3)
        mx, my = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
        d = math.atan2(b[1] - a[1], b[0] - a[0]) + 1.57
        p.line([(mx + math.cos(d) * 6, my + math.sin(d) * 6), (mx - math.cos(d) * 6, my - math.sin(d) * 6)], K, 1.4, 1.0, 0.2, False)
    p.disc(102, 29, 13, 10, R, K, 25, 2.2, 0.95)
    p.disc(98, 21, 4, 4, 'F6EFDF', K, press=1.2).disc(109, 21, 4, 4, 'F6EFDF', K, press=1.2).dot(99, 22, 1.2).dot(110, 22, 1.2)
    p.line([(94, 33), (103, 36), (114, 32)], K, 1.7).line([(112, 33), (120, 38), (124, 36)], P, 1.7).line([(120, 38), (123, 41)], P, 1.5)
    p.line([(14, 12), (14, 24), (26, 28), (27, 22), (21, 19), (21, 12), (14, 12)], U, 1.8, 1.0, 0.3, False)       # the one it is looking for
    p.line([(14, 15), (21, 15)], R, 1.7).line([(14, 19), (21, 19)], R, 1.7)
    p.line([(34, 12), (37, 9), (40, 12), (37, 17), (37, 19)], K, 1.5).dot(37, 23, 1.0)
    p.floor(63)


@draws('broken', 72)
def _(p):
    x, y = 58, 64
    p.line([(x - 6, y - 20), (x - 15, y - 9), (x - 20, y - 2)], U, 4.0).line([(x + 5, y - 20), (x + 8, y - 8), (x + 4, y)], U, 4.0)
    p.fill([(x - 10, y - 40), (x + 9, y - 44), (x + 11, y - 21), (x - 8, y - 18)], R, 70, 2.2, press=0.95)
    p.line([(x - 10, y - 40), (x + 9, y - 44), (x + 11, y - 21), (x - 8, y - 18), (x - 10, y - 40)], K, 1.8, 1.0, 0.35, False)
    p.lay(np.clip(7.0 - np.hypot(p.xx - x - 5, p.yy - y + 50), 0, 1), 'E9E2D2', 1.25)
    p.ring(x + 5, y - 50, 6.8, 6.8, K, 1.5).dot(x + 2.4, y - 51.4, 1.5, R).dot(x + 7.8, y - 51.8, 1.5, R)
    p.line([(x + 1, y - 46.6), (x + 3.4, y - 47.8), (x + 5.4, y - 46.2), (x + 7.4, y - 47.8), (x + 9.4, y - 46.6)], K, 1.0, 1.0, 0.05, False)
    p.line([(x + 9, y - 55), (x + 7, y - 53.4), (x + 10, y - 51)], K, 1.0, 0.9, 0.1, False)
    p.fill([(x, y - 56), (x + 13, y - 57), (x + 15, y - 65), (x + 3, y - 66)], K, 15, 1.9, press=0.95)
    p.line([(x + 9, y - 36), (x + 22, y - 32), (x + 34, y - 33)], R, 3.4)
    p.line([(x + 12, y - 28), (x + 44, y - 37)], N, 3.0).line([(x + 44, y - 37), (x + 60, y - 42)], K, 1.8)
    pts = [(x - 10 - k * 1.55, y - 32 + (4.4 if k % 2 else -4.4) + k * 0.4) for k in range(15)]       # the spring that sticks out of his back
    p.line(pts, K, 1.7, 1.0, 0.15)
    p.dot(x - 34, y - 26, 1.6)
    for k in range(3):
        p.line([(18 + k * 5, 14 - k * 3), (22 + k * 5, 19 - k * 3)], R, 1.5)
    p.floor(65)


@draws('branch', 72)
def _(p):
    p.fill([(3, 3), (125, 3), (125, 66), (3, 66)], U, 60, 4.2, 1.8, 0.28)
    def twig(x, y, a, l, w, n):
        bx, by = x + math.cos(a) * l, y + math.sin(a) * l
        p.line([(x, y), ((x + bx) / 2 + math.sin(a) * l * 0.10, (y + by) / 2 - math.cos(a) * l * 0.10), (bx, by)], K, w, 1.1, 0.4)
        if n:
            for d in ((-0.55, 0.5) if n > 1 else (-0.45, 0.02, 0.5)):
                twig(bx, by, a + d + p.r.normal(0, 0.08), l * 0.66, w * 0.68, n - 1)
    twig(2, 10, 0.42, 30, 6.4, 2)
    twig(2, 34, 0.12, 26, 5.0, 2)
    p.bed(84, 42, 124, 66)
    p.head(91.6, 44.6, 4.6, -1)
    p.floor(67)


# ================================================================ what one carries home
@draws('door', 70)
def _(p):
    p.line([(48, 64), (47, 14), (56, 8), (74, 8), (82, 14), (81, 64)], K, 3.0, 1.1, 0.5)
    p.fill([(50, 63), (50, 15), (58, 11), (73, 11), (79, 16), (78, 63)], Y, 65, 2.6, 2.0, 0.55)
    p.box(54, 18, 75, 35, K, None, 1.6).box(54, 40, 75, 58, K, None, 1.6)
    p.disc(74, 38, 1.8, 1.8, K, K, press=1.2)
    p.man(28, 64, 22, U, (-0.3, 0.6), 1, R)
    p.line([(36, 47), (43, 43)], K, 3.0)
    p.moon(108, 17, 8.5).star(96, 32).star(118, 38, 2.2).star(14, 14).star(28, 24, 2.0)
    p.floor(65)


print('drawings of the room:', len(MADE))
