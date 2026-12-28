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
        self.thin = False                                                # whether it is drawn with nothing culled (see java())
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
                if (seen_through or self.thin) and 0 in size:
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
                    q = [[*a, U(u1), V(v0)], [*b, U(u0), V(v0)], [*c, U(u0), V(v1)], [*e, U(u1), V(v1)]]
                    quads.append(q[::-1] if mirror else q)                # (as the game does it, so that each looks outward)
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


def skirts(m, part, name, y, half, long, tilt, corner=8, sides='fbrl', corners=('fl', 'fr', 'bl', 'br')):
    """What stands away from a body all round, hair or a hem: a sheet to each side and one over each corner. half: of the body, to x and to z."""
    hx, hz = half
    for side in 'flbr':                                                  # (what is like another comes after it)
        if side not in sides:
            continue
        w = 2 * (hx if side in 'fb' else hz)
        x, z = {'f': (0, -hz), 'b': (0, hz), 'l': (hx, 0), 'r': (-hx, 0)}[side]
        n = f'{name}_{side}'
        own = f'{name}_{("f" if "f" in sides else "b") if side in "fb" else "l"}'
        m.part(n, part, (x, y, z), (-tilt, {'f': 0, 'l': -90, 'b': 180, 'r': 90}[side], 0))
        m.box(n, n, (-w / 2, 0, 0), (int(w), long, 0), **({'like': own} if own in m.at else {}))
    for n, x, z, a in (('fl', 1, -1, -45), ('fr', -1, -1, 45), ('bl', 1, 1, -135), ('br', -1, 1, 135)):
        if n not in corners:
            continue
        q, own = f'{name}_{n}', f'{name}_{corners[0]}'
        m.part(q, part, (x * (hx - 1), y, z * (hz - 1)), (-tilt - 3, a, 0))
        m.box(q, q, (-corner / 2, 0, 0), (corner, long, 0), **({'like': own} if own in m.at else {}))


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


# ---- alive: the light of tools/form.py on the whole body, and over it what the thing is covered with, told by the pixel. A cover is laid as the grain of
# its Stuff (it pushes the light up and down by whole tones) and is asked again afterwards where it ends: over(cover.cut).
SIDES4 = ('right', 'front', 'left', 'back')


class Cover:
    """What pushes the light by tones. tones: of the ramp it is laid with."""
    def __init__(self, tones=9):
        self.one = 1.0 / (tones - 1)

    def __call__(self, t, seed):
        import numpy as np
        from form import FACES
        out = np.zeros(len(t.u))
        for i in range(len(out)):
            out[i] = self.push(FACES[t.f[i]], int(t.fx[i]), int(t.fy[i]), int(t.fw[i]), int(t.fh[i]), t.local[i]) * self.one
        return out

    def push(self, face, x, y, w, h, at):
        return 0.0

    def cut(self, t):
        return None


class Locks(Cover):
    """Hair in locks that lie over one another as shingles do. A lock is a few pixels wide and comes to a point; it comes out dark from under the one above, grows
    paler down to its tip, takes the light on its left side and has its shadow on the right. size: (w, h, d) of the box. long, wide: of a lock. ragged: whether
    the last ones hang free, with nothing between their tips. lies: 'down', or 'back' for hair
    that lies along a body with its tips to where z is greatest, or 'ahead', to where it is least."""
    def __init__(self, name, size, long=7, wide=(3, 5), tones=9, dark=1.9, pale=1.5, tip=0.9, side=0.5, rise=0.5, jag=1.2, uneven=1.4, alike=0.45, ragged=True, lies='down'):
        super().__init__(tones)
        self.n, self.lies, (self.w, self.h, self.d) = _own(name), lies, size if lies == 'down' else (size[0], size[2], size[1])
        self.long, self.wide, self.dark, self.pale, self.tip, self.side, self.rise, self.jag, self.uneven, self.alike, self.ragged = long, wide, dark, pale, tip, side, rise, jag, uneven, alike, ragged
        self.round = 2 * (self.w + self.d)
        self.rows = {}
        self.last = max(0, int(math.ceil(self.h / long)) - 1)            # the row whose tips are the edge of it

    def row(self, k):
        """What is at each column of a row: which lock, where in it, how wide it is and how far down it reaches there."""
        if k not in self.rows:
            out, i = [], 0
            c = -int(_hash(k, 1, self.n) * self.wide[1]) if k % 2 else -int(_hash(k, 1, self.n) * 2)
            while c < self.round:
                w = self.wide[0] + int(_hash(i, k, self.n + 5) * (self.wide[1] - self.wide[0] + 0.999))
                fall = (_hash(i, k, self.n + 9) - 0.5) * 2 * self.uneven
                at = (w - 1) * (0.35 + 0.4 * _hash(i, k, self.n + 21))        # where its tip is
                for x in range(max(0, c), min(self.round, c + w)):
                    out.append((i, x - c, w, fall - abs(x - c - at) * self.jag))
                c += w; i += 1
            self.rows[k] = out
        return self.rows[k]

    def ends(self, k, c):
        """The first pixel below the lock of a row at a column."""
        y = int(math.floor(self.h - (self.last - k) * self.long + self.row(k)[c % self.round][3] + 0.5))
        return min(y, self.h) if k == self.last else y

    def spot(self, face, x, y, w, h):
        """Column round the box, and how far down it is; a top is combed outward to its edges."""
        if self.lies == 'ahead':
            return {'top': (x, y), 'left': (self.w + y, w - 1 - x), 'bottom': (2 * self.w + self.d - 1 - x, y), 'right': (2 * self.w + 2 * self.d - 1 - y, x)}[face]
        if self.lies == 'back':
            # (here h is how long it is, and d how high; before it is combed outward, as it is on the top of what hangs)
            if face == 'front':
                m = min(y, h - 1 - y, x, w - 1 - x)
                return (x if m == y else self.w + y if m == w - 1 - x else 2 * self.w + self.d - 1 - x if m == h - 1 - y else 2 * self.w + 2 * self.d - 1 - y), -1 - m
            return {'top': (x, h - 1 - y), 'left': (self.w + y, x), 'bottom': (2 * self.w + self.d - 1 - x, h - 1 - y), 'right': (2 * self.w + 2 * self.d - 1 - y, w - 1 - x)}[face]
        off = {'right': 0, 'front': self.d, 'left': self.d + self.w, 'back': 2 * self.d + self.w}
        if face != 'top':
            return (w - 1 - x if self.d == 0 and face == 'back' else off[face] + x), y
        m = min(h - 1 - y, y, x, w - 1 - x)
        return (off['front'] + x if m == h - 1 - y else off['right'] + y if m == x else off['left'] + h - 1 - y if m == w - 1 - x else off['back'] + w - 1 - x), -1 - m

    def push(self, face, x, y, w, h, at):
        if self.lies == 'back' and face == 'back' or self.lies == 'ahead' and face in ('front', 'back'):
            return 0.6 if face == 'front' or self.lies == 'back' else -3.0
        if self.lies == 'down' and (face == 'bottom' or self.d == 0 and face == 'back'):
            return -4.0
        c, y = self.spot(face, x, y, w, h)
        k = -8
        while k < self.last and y >= self.ends(k, c):
            k += 1
        i, a, w_, _ = self.row(k)[c % self.round]
        end, start = self.ends(k, c), self.ends(k - 1, c)
        far = (y - start + 0.5) / max(1.0, end - start)                      # 0 where it comes out, 1 at its tip
        v = -self.dark + (self.dark + self.pale) * far + (self.tip if end - 1 - y == 0 else 0.0)
        v += self.side if a == 0 else -self.side * 1.6 if a == w_ - 1 else 0.0
        return v + (_hash(i, k, self.n + 13) - 0.5) * 2 * self.alike + self.rise * (y / max(1, self.h - 1) - 0.5) * 2

    def cut(self, t):
        if self.lies != 'down':
            if t.face in ('front', 'back'):
                return 'clear' if self.w * self.d == 0 else None
            c, y = self.spot(t.face, t.fx, t.fy, t.fw, t.fh)
            return 'clear' if self.ragged and y >= self.ends(self.last, c) else None
        if t.face == 'bottom':
            return 'clear'
        if t.face == 'top' or not self.ragged:
            return None
        c, y = self.spot(t.face, t.fx, t.fy, t.fw, t.fh)
        return 'clear' if y >= self.ends(self.last, c) else None


class Cloth(Cover):
    """Cloth that hangs: folds that begin faintly above and are deep below, each light on its back and dark in the crease beside it, that wander a little; its corners
    and its hem are worn pale. every: how wide a fold is. deep: of the crease. worn: of the edges. weave: of the threads."""
    def __init__(self, name, size, every=(3, 5), deep=1.4, worn=0.8, weave=0.5, tones=9, start=0.25, hem=True, wander=True):
        super().__init__(tones)
        self.n, (self.w, self.h, self.d) = _own(name), size
        self.deep, self.worn, self.weave, self.start, self.hem, self.wander = deep, worn, weave, start, hem, wander
        self.cols, c, i = [], 0, 0
        while c < 2 * (self.w + self.d) + 8:
            w = every[0] + int(_hash(i, 2, self.n) * (every[1] - every[0] + 0.999))
            self.cols += [(i, a, w) for a in range(w)]
            c += w; i += 1

    def round(self, face, x):
        return {'right': 0, 'front': self.d, 'left': self.d + self.w, 'back': 2 * self.d + self.w}[face] + x

    def push(self, face, x, y, w, h, at):
        if face in ('top', 'bottom'):
            return (_hash(x // 2, y, self.n) - 0.5) * self.weave * 2 + (self.worn * 0.7 if face == 'top' and (x in (0, w - 1) or y == h - 1) else 0.0)
        c = self.round(face, x)
        i, a, wide = self.cols[c + (1 if self.wander and _hash(c // 4, 7, self.n) > 0.5 and y > h * 0.55 else 0)]
        k = self.deep * (self.start + (1.0 - self.start) * y / max(1, h - 1)) * (0.7 + 0.6 * _hash(i, 9, self.n))
        v = k * (0.75 if a == 0 else -1.0 if a == wide - 1 else 0.25 - 0.5 * a / wide)
        v += (_hash(c, y, self.n + 3) - 0.5) * self.weave
        if x in (0, w - 1) and _hash(y // 2, x, self.n + 5) > 0.40:
            v += self.worn
        if self.hem and y == h - 1 and _hash(c, 1, self.n + 6) > 0.35:
            v += self.worn * 1.2
        return v


class Knit(Cover):
    """Something knitted: ribs that run down it, a row of stitches here and there, and it sags in rings where it is bent."""
    def __init__(self, name, tones=7, rib=0.45, rings=0.0, loose=0.7):
        super().__init__(tones)
        self.n, self.rib, self.rings, self.loose = _own(name), rib, rings, loose

    def push(self, face, x, y, w, h, at):
        if face in ('top', 'bottom') and self.rib:
            return 0.3 if (x + y) % 2 else -0.3
        v = self.rib if (x + AROUND.get(face, 400)) % 2 == 0 else -self.rib
        if self.rings:
            v += self.rings * math.cos((y + 1.3 * _hash(x // 2, 1, self.n)) * 2.1)
        return v + (_hash(x + AROUND.get(face, 400), y // 2, self.n) - 0.5) * self.loose


def again(f, boxes, ramp, pick):
    """Goes once more over what has been lit: pick(t, i) is told how light each texel came out, i of the ramp it is laid with, and says what colour it is to have, if another."""
    at = {tuple(c[:3]): i for i, c in enumerate(ramp)}

    def g(t):
        p = f.px[t.u, t.v]
        return pick(t, at[p[:3]]) if p[3] and p[:3] in at else None
    f.over(g, boxes)


class Feathers(Locks):
    """Feathers that lie over one another in rows: each has a pale rim, a shaft down its middle, and lies in the shadow of the one above it."""
    def __init__(self, name, size, long=5, wide=(3, 4), tones=9, rim=1.4, shade=1.5, shaft=0.5, alike=0.35, jag=0.9, uneven=0.4, ragged=False, lies='back'):
        super().__init__(name, size, long, wide, tones, uneven=uneven, jag=jag, alike=alike, ragged=ragged, lies=lies)
        self.rim, self.shade, self.shaft = rim, shade, shaft

    def push(self, face, x, y, w, h, at):
        if self.lies == 'down' and (face == 'bottom' or self.d == 0 and face == 'back'):
            return -4.0
        if self.lies == 'back' and face == 'back':
            return 0.0
        c, y = self.spot(face, x, y, w, h)
        k = -8
        while k < self.last and y >= self.ends(k, c):
            k += 1
        i, a, w_, _ = self.row(k)[c % self.round]
        to_tip, from_root = self.ends(k, c) - 1 - y, y - self.ends(k - 1, c)
        v = (_hash(i, k, self.n + 13) - 0.5) * 2 * self.alike
        if to_tip == 0:
            return v + self.rim * (1.0 if a < w_ - 1 else 0.4)
        if from_root == 0:
            return v - self.shade
        return v - (self.shaft if a == w_ // 2 else 0.0) - (0.6 if a == w_ - 1 else 0.0) + (0.3 if a == 0 else 0.0)
