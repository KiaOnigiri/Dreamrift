"""«Under the bed»: how a creature is told. Its parts, the boxes they are made of and what each box is made of; from that come both the geometry the game
builds and the skin it is drawn with, so the two cannot disagree. Those who move there are told in bed_mobs.py and bed_mobs2.py."""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb
from skin import Skin, cols, plain, cloth, fur, stone, soft, thread, plates, smoke, _hash, _smooth
from bed_tex import DYES, WOODS, METALS

MODELS = {}
# for the preview: how large each is drawn, and in which poses
SCALE, POSES = {}, {}
H = {'show': False}


def D(name):
    return cols(*DYES[name])


def Wd(name):
    return cols(*WOODS[name])


def Mt(name):
    return cols(*METALS[name])


class Model:
    def __init__(self, name, w, h, skins=1):
        self.name, self.w, self.h = name, w, h
        self.parts, self.order, self.boxes = {}, [], []
        self.used = [[False] * w for _ in range(h)]
        self.at = {}
        self.paints = []
        MODELS[name] = self

    def part(self, name, parent=None, pivot=(0, 0, 0), rot=(0, 0, 0)):
        self.parts[name] = {'parent': parent, 'pivot': pivot, 'rot': tuple(math.radians(a) for a in rot), 'boxes': []}
        self.order.append(name)
        return name

    def _room(self, w, h):
        for v in range(0, self.h - h + 1):
            u = 0
            while u + w <= self.w:
                hit = None
                for y in range(v, v + h):
                    row = self.used[y]
                    for x in range(u + w - 1, u - 1, -1):
                        if row[x]:
                            hit = x
                            break
                    if hit is not None:
                        break
                if hit is None:
                    for y in range(v, v + h):
                        for x in range(u, u + w):
                            self.used[y][x] = True
                    return u, v
                u = hit + 1
        if w > self.w:
            raise SystemExit(f'{self.name}: a box {w} wide on a skin of {self.w}')
        self.h += 32                                                    # the skin grows downward until it is enough
        self.used += [[False] * self.w for _ in range(32)]
        return self._room(w, h)

    def box(self, part, name, at, size, ramp=None, grain=plain, grow=0.0, like=None, mirror=False, **kw):
        w, h, d = size
        if like:
            u, v = self.at[like]
        else:
            u, v = self._room(2 * (w + d), h + d)
            self.at[name] = (u, v)
            self.boxes.append((name, u, v, w, h, d, ramp, grain, kw))
        self.parts[part]['boxes'].append((name, at, size, (u, v), grow, mirror))
        return name

    def paint(self, f):
        """What is drawn by hand over the lit boxes: f(skin, variant)."""
        self.paints.append(f)
        return f

    def body(self, f):
        """For whoever is painted as one body (tools/form.py) and not box by box: f(form, glow, variant)."""
        self.whole = f
        return f

    def shape(self):
        """The same boxes where they stand in space."""
        import numpy as np
        from form import Form, Box, rot
        frames, boxes, first = {}, [], []

        def frame(n):
            if n is None:
                return np.eye(3), np.zeros(3)
            if n not in frames:
                p = self.parts[n]; R, T = frame(p['parent'])
                frames[n] = (R @ rot(*p['rot']), R @ np.array(p['pivot'], dtype=float) + T)
            return frames[n]
        own = {b[0] for b in self.boxes}
        for n in self.order:
            R, T = frame(n)
            for (name, at, size, (u, v), grow, mirror) in self.parts[n]['boxes']:
                boxes.append(Box(name, u, v, at, tuple(size), mirror, R, T, grow, None))
                if name in own:
                    first.append(name)
        f = Form(self.w, self.h, boxes); f.first = first; f.part_of = {b[0]: n for n in self.order for b in self.parts[n]['boxes']}
        return f

    def skin(self, variant=0, ramps=None):
        if getattr(self, 'whole', None):
            f, g = self.shape(), Skin(self.w, self.h)
            self.whole(f, g, variant)
            f.glow = g
            return f
        s = Skin(self.w, self.h)
        for i, (name, u, v, w, h, d, ramp, grain, kw) in enumerate(self.boxes):
            r = ramp(variant) if callable(ramp) else ramp
            s.box(name, u, v, w, h, d, r, grain, seed=kw.get('seed', 3 + i * 7), **{k: q for k, q in kw.items() if k != 'seed'})
        for f in self.paints:
            f(s, variant)
        return s

    # ---- as the game builds it
    def java(self, seen_through=False):
        """seen_through: it is drawn with nothing culled, and what has no thickness flickers there, its two faces lying in one plane; so each of the two is laid down by itself, a hair apart."""
        out = [f'    static TexturedModelData {self.name}() {{', '        ModelData data = new ModelData();', '        ModelPartData root = data.getRoot();']
        for n in self.order:
            p = self.parts[n]
            b = 'ModelPartBuilder.create()'
            for (name, at, size, (u, v), grow, mirror) in p['boxes']:
                if seen_through and 0 in size:
                    a = size.index(0)
                    pair = (('ONE', 'OTHER'), ('TOP', 'UNDER'), ('FORE', 'HIND'))[a]
                    b += f'.uv({u}, {v})' + ('.mirrored()' if mirror else '')
                    for by, side in zip((-0.02, 0.02), pair):
                        q = [c + (by if i == a else 0) for i, c in enumerate(at)]
                        b += f'.cuboid({q[0]:.4g}F, {q[1]:.4g}F, {q[2]:.4g}F, {size[0]}.0F, {size[1]}.0F, {size[2]}.0F, {side})'
                    b += '.mirrored(false)' if mirror else ''
                    continue
                b += f'.uv({u}, {v})' + ('.mirrored()' if mirror else '') + f'.cuboid({at[0]:.4g}F, {at[1]:.4g}F, {at[2]:.4g}F, {size[0]}.0F, {size[1]}.0F, {size[2]}.0F' + (f', new Dilation({grow}F)' if grow else '') + ')' + ('.mirrored(false)' if mirror else '')
            r = p['rot']
            t = f"ModelTransform.of({p['pivot'][0]:.4g}F, {p['pivot'][1]:.4g}F, {p['pivot'][2]:.4g}F, {r[0]:.6g}F, {r[1]:.6g}F, {r[2]:.6g}F)"
            parent = 'root' if p['parent'] is None else 'p_' + p['parent']
            out.append(f'        ModelPartData p_{n} = {parent}.addChild("{n}", {b}, {t});')
        out.append(f'        return TexturedModelData.of(data, {self.w}, {self.h});')
        out.append('    }')
        return '\n'.join(out)

    # ---- as the preview draws it
    def tree(self, pose=None):
        pose = pose or {}
        def node(n):
            p = self.parts[n]
            q = pose.get(n, {})
            quads = []
            for (name, at, size, (u, v), g, mirror) in p['boxes']:
                x0, y0, z0 = at[0] - g, at[1] - g, at[2] - g
                x1, y1, z1 = at[0] + size[0] + g, at[1] + size[1] + g, at[2] + size[2] + g
                w, h, d = size
                if mirror:
                    x0, x1 = x1, x0
                U = lambda a: a / self.w
                V = lambda a: a / self.h
                def quad(a, b, c, e, u0, v0, u1, v1):
                    quads.append([[*a, U(u1), V(v0)], [*b, U(u0), V(v0)], [*c, U(u0), V(v1)], [*e, U(u1), V(v1)]])
                quad((x1, y0, z1), (x0, y0, z1), (x0, y0, z0), (x1, y0, z0), u + d, v, u + d + w, v + d)
                quad((x1, y1, z0), (x0, y1, z0), (x0, y1, z1), (x1, y1, z1), u + d + w, v + d, u + d + w + w, v)
                quad((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0), u, v + d, u + d, v + d + h)
                quad((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0), u + d, v + d, u + d + w, v + d + h)
                quad((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1), u + d + w, v + d, u + d + w + d, v + d + h)
                quad((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1), u + d + w + d, v + d, u + d + w + d + w, v + d + h)
            rot = [p['rot'][i] + math.radians(q.get('rot', (0, 0, 0))[i]) for i in range(3)]
            piv = [p['pivot'][i] + q.get('move', (0, 0, 0))[i] for i in range(3)]
            return {'name': n, 'pivot': piv, 'rot': rot, 'scale': list(q.get('scale', (1, 1, 1))), 'visible': q.get('show', True), 'quads': quads, 'children': [node(c) for c in self.order if self.parts[c]['parent'] == n]}
        return {'name': 'root', 'pivot': [0, 0, 0], 'rot': [0, 0, 0], 'scale': [1, 1, 1], 'visible': True, 'quads': [], 'children': [node(n) for n in self.order if self.parts[n]['parent'] is None]}


def plush(depth=0.07):
    """short pile: soft blots and a faint nap, no strokes"""
    def f(sx, y, face, seed):
        return (_smooth(sx, y, seed, 3.4) - 0.5) * depth * 1.6 + (_hash(sx, y, seed) - 0.5) * depth * 0.8
    return f


def lint(depth=0.10):
    """matted fluff: large soft clumps, hairs lying across them"""
    def f(sx, y, face, seed):
        v = (_smooth(sx, y, seed, 3.0) - 0.5) * depth * 2.0
        if _hash(sx // 3 + y, y, seed + 9) > 0.80:
            v += depth * 0.7
        return v
    return f


def round_boxes(r):
    """half-sizes of the three boxes a disc of radius r (whole or half) is laid from"""
    d = int(round(r * 2))
    a = int(round(d * 0.42)); a += (d - a) % 2
    b = int(round(d * 0.74)); b += (d - b) % 2
    return ((d, a), (b, b), (a, d))


def slab(m, part, name, r, y, h, ramp, grain=plain, at=(0, 0), **kw):
    """a round slab lying flat"""
    for i, (w, d) in enumerate(round_boxes(r)):
        m.box(part, f'{name}{i}', (at[0] - w / 2, y, at[1] - d / 2), (w, h, d), ramp, grain, grow=0.012 * i, **kw)


def wheel(m, part, name, r, thick, ramp, grain=plain, x=0.0, **kw):
    """a round slab standing on its rim, its axle along x"""
    for i, (h, d) in enumerate(round_boxes(r)):
        m.box(part, f'{name}{i}', (x - thick / 2, -h / 2, -d / 2), (thick, h, d), ramp, grain, grow=0.012 * i, **kw)


def on_slab(s, name, r, f, faces=('top',)):
    """f(distance, angle, x, y) -> colour or None, over the flat of a slab"""
    for i, (w, d) in enumerate(round_boxes(r)):
        for face in faces:
            fx, fy, fw, fh = s.faces(f'{name}{i}')[face]
            for y in range(fh):
                for x in range(fw):
                    a, b = x - (fw - 1) / 2, y - (fh - 1) / 2
                    c = f(math.hypot(a, b), math.degrees(math.atan2(b, a)) % 360, a, b)
                    if c:
                        s.px[fx + x, fy + y] = c


def on_wheel(s, name, r, f):
    on_slab(s, name, r, f, ('left', 'right'))


# ---- as the game itself paints it: a few tones, laid by the pixel
AROUND = {'right': 0, 'front': 100, 'left': 200, 'back': 300}


def _own(name):
    return sum(ord(c) * (i + 3) for i, c in enumerate(name))


def shaggy(name, tones, fringe, low=1.0, rise=2.2, short=3):
    """Hair that hangs: dark where it comes out from under what is above it, paler down to its ends, which are of every length."""
    n, top = _own(name), len(tones) - 1

    def f(t):
        if t.face == 'bottom':
            return 'clear'
        if t.face == 'top':
            h = _hash(t.fx, t.fy // 3 + (t.fx % 2), n + 1)
            return tones[min(top, 3 if h > 0.74 else 1 if h < 0.22 else 2)]
        c = t.fx + AROUND[t.face]
        cut = int(fringe * (0.55 * _hash(c // 2, 3, n) + 0.55 * _hash(c, 4, n)))
        if t.fy >= t.fh - cut:
            return 'clear'
        lock = _hash(c, (t.fy + int(4 * _hash(c, 5, n))) // short, n + 7)
        v = low + rise * t.fy / max(1, t.fh - 1) + (1.0 if lock > 0.72 else -1.0 if lock < 0.30 else 0.0)
        return tones[max(0, min(top, int(round(v))))]
    return f


def sleeve(name, tones, fringe, z0, deep, low=1.0, rise=2.2, short=3):
    """The same on something that lies: the hair points ahead, to where z is least, and ends there. z0, deep: where the box begins, and how long it is."""
    n, top = _own(name), len(tones) - 1

    def f(t):
        if t.face in ('front', 'back'):
            return tones[0]
        ahead = int(t.lz - z0)                                            # 0 at its front end
        c = int(math.floor(t.lx if t.face in ('top', 'bottom') else t.ly)) + {'top': 0, 'left': 100, 'bottom': 200, 'right': 300}[t.face]
        if ahead < int(fringe * (0.55 * _hash(c // 2, 3, n) + 0.55 * _hash(c, 4, n))):
            return 'clear'
        lock = _hash(c, (ahead + int(4 * _hash(c, 5, n))) // short, n + 7)
        v = low + rise * (1.0 - ahead / max(1, deep - 1)) + (1.0 if lock > 0.72 else -1.0 if lock < 0.30 else 0.0)
        return tones[max(0, min(top, int(round(v))))]
    return f


def spotted(name, tones, base=1, cell=2):
    """Something plain: one tone, with a few spots of the next ones; lighter above and darker below."""
    n = sum(ord(c) * (i + 5) for i, c in enumerate(name))

    def f(t):
        h = _hash(t.fx // cell, t.fy // cell, n)
        v = base + (1 if h > 0.80 else -1 if h < 0.18 else 0) + (1 if t.face == 'top' else -1 if t.face == 'bottom' else 0)
        return tones[max(0, min(len(tones) - 1, v))]
    return f


def pelt(name, tones, base=2, much=0.13):
    """Short hair: one tone, and here and there a dash of the next, two pixels long; lighter above and darker below."""
    n = _own(name)

    def f(t):
        c = t.fx + AROUND.get(t.face, 400)
        h = _hash(c, (t.fy + c % 2) // 2, n + 3)
        v = base + (1 if h > 1.0 - much else -1 if h < much else 0) + (1 if t.face == 'top' else -1 if t.face == 'bottom' else 0)
        return tones[max(0, min(len(tones) - 1, v))]
    return f
