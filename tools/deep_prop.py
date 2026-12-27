"""Props: things put together of boxes (a lamp, a clam, a camera). A texel is always one unit, a sixteenth of a block, and knows where on the thing it lies.
They are painted as the game paints its own: a stuff has one tone, a step up along the upper and the left edge of a face, a step down along the others, and
patches a step darker or lighter; with a glint five or six tones in all, and nothing runs over from one into the next. What light there is on a thing the
game itself lays there.

  p = Prop('lamp')                                      a sheet textures/block/deep_lamp.png and a model models/block/deep_lamp.json
  p.box('foot', (2, 0, 2), (14, 2, 14), BRASS)          from corner to corner, as a block model has it: y up, north is z = 0
  p.box(..., turn=('y', 45, (8, 8, 8)), sides='n s u')  turned about a point; only some of its sides
  p.mark('foot', 'n', 3, 0, '''12.1''', pal)            a small picture on a side, as one sees it who looks at that side
  p.over(lambda t: ...)                                 goes over all its texels; t.x t.y t.z as in the model. What it gives back is a colour, or a whole
                                                        number: so many steps lighter or darker; [2] is two steps above its own tone, whatever it was
  p.model() -> elements and textures; p.paint() -> the picture"""
import math, os, sys, zlib
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

SIDE = {'n': 'front', 's': 'back', 'w': 'right', 'e': 'left', 'u': 'top', 'd': 'bottom'}
JSON = {'n': 'north', 's': 'south', 'w': 'west', 'e': 'east', 'u': 'up', 'd': 'down'}


NAME = {v: k for k, v in SIDE.items()}
FACES = ('top', 'bottom', 'right', 'front', 'left', 'back')                              # (as form.py numbers them)


# ------------------------------------------------------------------ what a box is made of
class Stuff:
    """Its colours from dark to light, and how it is laid (look). base: where between the darkest and the lightest its own tone lies; step: how far from it
    the next one is. It works its tones out only when it is painted: the data needs the boxes alone."""
    def __init__(self, *ramp, look='plain', base=0.5, step=0.125, alpha=255):
        self.ramp, self.look, self.base, self.step, self.alpha, self._tones = ramp, look, base, step, alpha, {}

    def but(self, *ramp, **kw):
        return Stuff(*(ramp or self.ramp), **dict(dict(look=self.look, base=self.base, step=self.step, alpha=self.alpha), **kw))

    def tone(self, k):
        k = max(-3, min(3, k))
        if k not in self._tones:
            from tone import tones, at
            c = at(tones(*self.ramp, n=17), self.base + self.step * k)
            self._tones[k] = tuple(c)[:3] + (self.alpha,)
        return self._tones[k]


def _edge(t):
    """What the light does to the edge of a face."""
    return 1 if t.j == 0 and t.h > 1 else -1 if t.j == t.h - 1 and t.h > 1 else 1 if t.i == 0 and t.w > 2 else -1 if t.i == t.w - 1 and t.w > 2 else 0


def _patch(t, dark, pale, wide=2, high=2):
    from skin import _hash
    k = _hash((t.i + (t.j // high) % 2) // wide, t.j // high, t.seed)
    return -1 if k < dark else 1 if k > 1.0 - pale else 0


def _by_side(t):
    return 1 if t.side == 'u' else -2 if t.side == 'd' else 0


def plain(t):
    """Paint, plaster, skin: one tone, a patch of the next here and there."""
    return _by_side(t) + (min(0, _edge(t)) if t.side == 'u' else 0 if t.side == 'd' else _edge(t) or _patch(t, 0.08, 0.06, 3, 2))


def metal(t):
    """The edge that has the light, the edge that has not, and a glint near the corner."""
    if t.side == 'd':
        return -2
    return _by_side(t) + (min(0, _edge(t)) if t.side == 'u' else _edge(t) or (1 if t.i in (1, 2) and t.i + t.j == 3 and t.w > 4 and t.h > 4 else _patch(t, 0.10, 0.06)))


def wood(t):
    """Strokes along the grain, each line with its own; a board across which one sees more than one is parted from the next by a dark line."""
    from skin import _hash
    sides = t.side not in 'ud'
    lit = (1 if t.j == 0 else -1 if t.j == t.h - 1 else 0) if sides and t.h > 1 else 0
    lit = lit or ((1 if t.i == 0 else -1 if t.i == t.w - 1 else 0) if sides and t.w > 2 else 0)
    if t.way is None and min(t.w, t.h) <= 4:
        return _by_side(t) + lit                                         # sawn across
    way = t.way or ('x' if t.w >= t.h else 'y')
    a, b, across = (t.i, t.j, t.h) if way == 'x' else (t.j, t.i, t.w)
    if across >= 10 and b % 4 == 3 and 0 < b < across - 1:
        return _by_side(t) - 1
    n = 4 + int(_hash(b, 4, t.seed) * 4)
    k = _hash((a + int(_hash(b, 3, t.seed) * 11)) // n, b, t.seed + 1)
    return _by_side(t) + (lit or (-1 if k < 0.26 else 1 if k > 0.86 else 0))


def cloth(t):
    """Soft patches; light above, dark below."""
    return _by_side(t) + ((1 if t.j == 0 else -1 if t.j == t.h - 1 else 0) if t.h > 2 and t.side not in 'ud' else 0 or _patch(t, 0.16, 0.14))


def rough(t):
    """Stone, snow, water, moss: patches everywhere."""
    return _by_side(t) + (_patch(t, 0.22, 0.20, 3, 2) or (_edge(t) if t.side not in 'ud' and t.j == 0 else 0))


def leaves(t):
    return _by_side(t) + (_patch(t, 0.30, 0.30) or (-1 if _patch(t, 0.0, 0.2, 1, 1) else 0))


def glow(t):
    """A light: the farther in, the whiter."""
    e = min(t.i, t.w - 1 - t.i, t.j, t.h - 1 - t.j)
    return -1 + min(e, 3) if min(t.w, t.h) > 4 else min(e, 2)


def ball(t):
    """Something small and round."""
    corner = t.i in (0, t.w - 1) and t.j in (0, t.h - 1)
    return _by_side(t) + (-1 if corner else 2 if (t.i, t.j) == (1, 1) else 0)


def flat(t):
    return 0


def smooth(t):
    """China, enamel, lacquer: one tone and its edges."""
    return _by_side(t) + (_edge(t) if t.side not in 'ud' and t.h > 2 else 0)


class Texel:
    """One texel of a thing: where it is as the model tells it (x y z), and where it was before its box was turned (x_ y_ z_); which way it looks; on what
    box and side, and where on that side: fx fy as the sheet has it, i j as one sees it who looks at the side (w by h texels). way: whether the grain of its
    box runs along i ('x') or along j ('y'). The second of two boxes that were made with both() goes by the name of the first."""


def noise(t, cell, seed):
    """Smooth unevenness in space, 0 to 1: for what has spread over a thing in blots."""
    from form import noise3
    return noise3(np.array([[t.x, t.y, t.z]]), cell, seed)[0]


def _turn(axis, angle):
    a = math.radians(angle); c, s = math.cos(a), math.sin(a)
    return np.array({'y': [[c, 0, s], [0, 1, 0], [-s, 0, c]], 'x': [[1, 0, 0], [0, c, -s], [0, s, c]], 'z': [[c, -s, 0], [s, c, 0], [0, 0, 1.0]]}[axis])


class Prop:
    def __init__(self, name, size=None, kind='block', of='deep_'):
        self.name, self.kind, self.size, self.of = name, kind, size, of          # (of: what the names of its files begin with)
        self.boxes, self.marks, self.after = [], [], []
        self.extra, self.place = {}, None

    def box(self, name, a, b, stuff, turn=None, sides='n s w e u d', shade=True, like=None):
        """like: the box whose place on the sheet it shares (it must be of the same size)."""
        self.boxes.append(dict(name=name, a=[float(v) for v in a], b=[float(v) for v in b], stuff=stuff, turn=turn, sides=sides.split(), shade=shade, like=like))
        return self

    def both(self, name, a, b, stuff, about=8.0, axis='x', **kw):
        """A box and its mirror image: the second shares the picture of the first."""
        self.box(name, a, b, stuff, **kw)
        i = 'xyz'.index(axis)
        a2, b2 = list(a), list(b)
        a2[i], b2[i] = 2 * about - b[i], 2 * about - a[i]
        kw = dict(kw)
        if kw.get('turn'):
            ax, an, o = kw['turn']; o = list(o); o[i] = 2 * about - o[i]
            kw['turn'] = (ax, an if ax == axis else -an, o)
        self.box(name + "'", a2, b2, stuff, **kw)
        return self

    def mark(self, name, side, x, y, rows, pal):
        self.marks.append((name, side, x, y, rows, pal))
        return self

    def over(self, f, what=None):
        self.after.append((f, what))
        return self

    @staticmethod
    def _units(b):
        # a side thinner than a texel still shows one
        return tuple(int(max(1, round(b['b'][i] - b['a'][i]))) if b['b'][i] - b['a'][i] > 1e-6 else 0 for i in range(3))

    def lay(self):
        """Finds every box its place on the sheet: the tallest first, in the first free corner."""
        if self.place is not None:
            return self.place
        need = {}
        for b in self.boxes:
            if not b['like']:
                w, h, d = self._units(b)
                need[b['name']] = (2 * (w + d), h + d)
        for size in ([self.size] if self.size else [16, 32, 64, 128]):
            free, place, ok = [(0, 0, size, size)], {}, True
            for n, (bw, bh) in sorted(need.items(), key=lambda q: (-q[1][1], -q[1][0], q[0])):
                fit = [(fy, fx, fw, fh) for fx, fy, fw, fh in free if fw >= bw and fh >= bh]
                if not fit:
                    ok = False
                    break
                y, x, _, _ = min(fit)
                place[n] = (x, y)
                new = []
                for fx, fy, fw, fh in free:
                    if x >= fx + fw or x + bw <= fx or y >= fy + fh or y + bh <= fy:
                        new.append((fx, fy, fw, fh)); continue
                    if x > fx: new.append((fx, fy, x - fx, fh))
                    if x + bw < fx + fw: new.append((x + bw, fy, fx + fw - x - bw, fh))
                    if y > fy: new.append((fx, fy, fw, y - fy))
                    if y + bh < fy + fh: new.append((fx, y + bh, fw, fy + fh - y - bh))
                free = [p for p in dict.fromkeys(new) if not any(p != q and p[0] >= q[0] and p[1] >= q[1] and p[0] + p[2] <= q[0] + q[2] and p[1] + p[3] <= q[1] + q[3] for q in new)]
            if ok:
                self.size, self.place = size, place
                return place
        raise SystemExit('%s: its boxes do not fit on a sheet of %s' % (self.name, self.size))

    # ---- the model
    def elements(self):
        place = self.lay()
        k = 16.0 / self.size
        out = []
        for b in self.boxes:
            w, h, d = self._units(b)
            u, v = place[b['like'] or b['name']]
            spot = {'u': (u + d, v, w, d), 'd': (u + d + w, v, w, d), 'w': (u, v + d, d, h), 'n': (u + d, v + d, w, h), 'e': (u + d + w, v + d, d, h), 's': (u + d + w + d, v + d, w, h)}
            faces = {}
            for s in b['sides']:
                x0, y0, fw, fh = spot[s]
                if not fw or not fh:
                    continue
                uv = [x0, y0 + fh, x0 + fw, y0] if s == 'u' else [x0, y0, x0 + fw, y0 + fh] if s == 'd' else [x0 + fw, y0, x0, y0 + fh]
                f = {'texture': '#p', 'uv': [round(c * k, 4) for c in uv]}
                i, edge = {'n': (2, 0), 's': (2, 16), 'w': (0, 0), 'e': (0, 16), 'u': (1, 16), 'd': (1, 0)}[s]
                if not b['turn'] and (b['a'] if edge == 0 else b['b'])[i] == edge and self.kind == 'block':
                    f['cullface'] = JSON[s]
                faces[JSON[s]] = f
            e = {'from': b['a'], 'to': b['b'], 'faces': faces}
            if b['turn']:
                e['rotation'] = {'axis': b['turn'][0], 'angle': b['turn'][1], 'origin': list(b['turn'][2])}
            if not b['shade']:
                e['shade'] = False
            out.append(e)
        return out

    def model(self, mod='dreamrift', **extra):
        tex = '%s:%s/%s%s' % (mod, self.kind, self.of, self.name)
        m = {'parent': 'minecraft:block/block', 'textures': {'p': tex, 'particle': tex}, 'elements': self.elements()}
        m.update(self.extra); m.update(extra)
        return m

    # ---- the picture
    def form(self):
        from form import Form, Box
        place = self.lay()
        S, t = np.diag([1.0, -1.0, 1.0]), np.array([-8.0, 16.0, -8.0])
        boxes = []
        for b in self.boxes:
            if b['like']:
                continue
            w, h, d = self._units(b)
            R, T = np.eye(3), np.zeros(3)
            if b['turn']:
                ax, an, o = b['turn']; Rj, o = _turn(ax, an), np.array(o, dtype=float)
                R = S @ Rj @ S
                T = -R @ t - S @ Rj @ o + S @ o + t
            at = np.array([b['a'][0] - 8.0, 16.0 - b['b'][1], b['a'][2] - 8.0])
            u, v = place[b['name']]
            boxes.append(Box(b['name'], u, v, at, (w, h, d), False, R, T, 0.0, None))
        return Form(self.size, self.size, boxes)

    def paint(self):
        f = self.form()
        what = {b['name']: b['stuff'] for b in self.boxes if not b['like']}
        self.steps = {}                                                  # what texel lies how many steps above or below the tone of its stuff
        texels = [(q.u, q.v, q) for n in what for q in self._texels(f, n, what[n])]
        for u, v, q in texels:
            self.steps[u, v] = (what[q.box], globals()[what[q.box].look](q))
        colour = {}
        for g, only in self.after:
            for u, v, q in texels:
                if only is not None and not any(q.part == o or q.part.startswith(o) for o in ([only] if isinstance(only, str) else only)):
                    continue
                self._set(colour, u, v, g(q))
        for name, side, x, y, rows, pal in self.marks:
            fx, fy, fw, fh = f.faces(name)[SIDE[side]]
            for j, row in enumerate(rows.strip('\n').split('\n')):
                for i, ch in enumerate(row):
                    if ch in '. ':
                        continue
                    # as one sees it: on the four sides the sheet runs the other way, on the top its rows run from the south
                    xx, yy = (x + i, y + j) if side == 'd' else (x + i, fh - 1 - y - j) if side == 'u' else (fw - 1 - x - i, y + j)
                    if 0 <= xx < fw and 0 <= yy < fh:
                        self._set(colour, fx + xx, fy + yy, pal[ch] if pal[ch] is not None else (0, 0, 0, 0))
        for at, (st, k) in self.steps.items():
            f.px[at] = colour.get(at) or st.tone(k)
        return f.img

    def _set(self, colour, u, v, c):
        if c is None:
            return
        if isinstance(c, tuple):
            colour[u, v] = c
        elif (u, v) not in colour:
            st, k = self.steps[u, v]
            self.steps[u, v] = (st, c[0] if isinstance(c, list) else k + c)

    def _texels(self, f, name, stuff):
        b = f.geo[name]
        w, h, d = b.size
        long_ = max((h, 1), (w, 0), (d, 2))[1] if stuff.look == 'wood' else 0          # the grain runs along the longest of its edges
        t = f.texels(name)
        for n in range(len(t.u)):
            q = Texel()
            q.u, q.v, q.box, q.part, q.side = int(t.u[n]), int(t.v[n]), name, name.rstrip("'"), NAME[FACES[t.f[n]]]
            q.x, q.y, q.z = t.p[n][0] + 8.0, 16.0 - t.p[n][1], t.p[n][2] + 8.0
            q.x_, q.y_, q.z_ = t.local[n][0] + 8.0, 16.0 - t.local[n][1], t.local[n][2] + 8.0
            q.nx, q.ny, q.nz = t.n[n][0], -t.n[n][1], t.n[n][2]
            q.fx, q.fy, q.fw, q.fh = int(t.fx[n]), int(t.fy[n]), int(t.fw[n]), int(t.fh[n])
            q.w, q.h = q.fw, q.fh
            q.i, q.j = (q.fx, q.fy) if q.side == 'd' else (q.fx, q.fh - 1 - q.fy) if q.side == 'u' else (q.fw - 1 - q.fx, q.fy)
            q.way = {'n': 'xy.', 's': 'xy.', 'w': '.yx', 'e': '.yx', 'u': 'x.y', 'd': 'x.y'}[q.side][long_].strip('.') or None
            q.seed = zlib.crc32((name + q.side).encode()) % 9973
            yield q
