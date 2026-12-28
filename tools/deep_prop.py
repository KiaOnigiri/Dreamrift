"""Props: things put together of boxes (a lamp, a clam, a camera), whose picture is painted as that of a creature is, by form.py: every texel knows where on the
thing it lies, a box that goes into another is shaded where they meet, and a texel is always one unit, a sixteenth of a block.

  p = Prop('lamp')                                      a sheet textures/block/deep_lamp.png and a model models/block/deep_lamp.json
  p.box('foot', (2, 0, 2), (14, 2, 14), BRASS)          from corner to corner, as a block model has it: y up, north is z = 0
  p.box(..., turn=('y', 45, (8, 8, 8)), sides='n s u')  turned about a point; only some of its sides
  p.mark('foot', 'n', 3, 0, '''12.1''', pal)            a small picture on a side, as one sees it who looks at that side
  p.over(lambda t: ...)                                 goes over all its texels; t.x t.y t.z as in the model
  p.model() -> elements and textures; p.paint() -> the picture"""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

SIDE = {'n': 'front', 's': 'back', 'w': 'right', 'e': 'left', 'u': 'top', 'd': 'bottom'}
JSON = {'n': 'north', 's': 'south', 'w': 'west', 'e': 'east', 'u': 'up', 'd': 'down'}


NAME = {v: k for k, v in SIDE.items()}


class Texel:
    """One texel of a thing: where it is as the model tells it, which way it looks, on what box and side, and where on that side."""


def _turn(axis, angle):
    a = math.radians(angle); c, s = math.cos(a), math.sin(a)
    return np.array({'y': [[c, 0, s], [0, 1, 0], [-s, 0, c]], 'x': [[1, 0, 0], [0, c, -s], [0, s, c]], 'z': [[c, -s, 0], [s, c, 0], [0, 0, 1.0]]}[axis])


HAIR = 0.02


def apart(out):
    """Where sides of two boxes lie in one plane, or as good as in one, look the same way and are over one another, they flicker through one another in the game: the later box stands a hair before the
    earlier; at the edge of the block, beyond which nothing may stand, a hair behind it."""
    ends, seen = {'north': (2, 'from'), 'south': (2, 'to'), 'west': (0, 'from'), 'east': (0, 'to'), 'up': (1, 'to'), 'down': (1, 'from')}, []
    g = np.stack(np.meshgrid((np.arange(12) + 0.5) / 12, (np.arange(12) + 0.5) / 12), -1).reshape(-1, 2)
    for e in out:
        r = e.get('rotation'); R, o = (_turn(r['axis'], r['angle']), np.array(r['origin'], dtype=float)) if r else (np.eye(3), np.zeros(3))
        lo, hi = np.array(e['from'], dtype=float), np.array(e['to'], dtype=float); mine = []; e['from'], e['to'] = list(e['from']), list(e['to'])
        for s in e['faces']:
            i, end = ends[s]; j, k = [q for q in range(3) if q != i]; way = 1.0 if end == 'to' else -1.0; n = R[:, i] * way
            p = np.zeros((len(g), 3)); p[:, i] = e[end][i]; p[:, j] = lo[j] + g[:, 0] * (hi - lo)[j]; p[:, k] = lo[k] + g[:, 1] * (hi - lo)[k]; p = (p - o) @ R.T + o
            at = p[0] @ n; near = []
            for n2, d2, R2, o2, lo2, hi2, i2 in seen:
                if n @ n2 < 0.9999: continue
                q = (p - o2) @ R2 + o2; on = np.ones(len(q), bool)
                for a in range(3):
                    if a != i2: on &= (q[:, a] > lo2[a] + 1e-3) & (q[:, a] < hi2[a] - 1e-3)
                if on.any(): near.append(d2)
            to, inward = at, e[end][i] in (0.0, 16.0)
            for d in sorted(near, reverse=inward):
                if abs(d - to) < HAIR - 1e-6: to = d - HAIR if inward else d + HAIR
            if to != at: e[end][i] = round(e[end][i] + way * (to - at), 4)
            mine.append((n, to, R, o, lo, hi, i))
        seen += mine
    return out


class Prop:
    def __init__(self, name, size=None, kind='block', of='deep_'):
        self.name, self.kind, self.size, self.of = name, kind, size, of          # (of: what the names of its files begin with)
        self.boxes, self.marks, self.after, self.pushes = [], [], [], []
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
        return apart(out)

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
        f = Form(self.size, self.size, boxes)
        for b in self.boxes:
            if not b['like']:
                f.stuff[b['name']] = b['stuff']
        return f

    def paint(self):
        f = self.form()
        for name, side, a in self.pushes:
            f.push.setdefault(name, {})[SIDE[side]] = a
        f.paint()
        for g, what in self.after:
            def h(t, g=g):
                q = Texel()
                q.x, q.y, q.z, q.nx, q.ny, q.nz = t.x + 8.0, 16.0 - t.y, t.z + 8.0, t.nx, -t.ny, t.nz
                q.part, q.side, q.fx, q.fy, q.fw, q.fh = t.part, NAME[t.face], t.fx, t.fy, t.fw, t.fh
                return g(q)
            f.over(h, what)
        for name, side, x, y, rows, pal in self.marks:
            fx, fy, fw, fh = f.faces(name)[SIDE[side]]
            for j, row in enumerate(rows.strip('\n').split('\n')):
                for i, ch in enumerate(row):
                    if ch in '. ':
                        continue
                    c = pal[ch]
                    # as one sees it: on the four sides the sheet runs the other way, on the top its rows run from the south
                    xx, yy = (x + i, y + j) if side == 'd' else (x + i, fh - 1 - y - j) if side == 'u' else (fw - 1 - x - i, y + j)
                    if 0 <= xx < fw and 0 <= yy < fh:
                        if isinstance(c, float):
                            from form import moved
                            o = f.px[fx + xx, fy + yy]
                            if o[3]:
                                f.px[fx + xx, fy + yy] = moved(o, c)
                        else:
                            f.px[fx + xx, fy + yy] = tuple(c) if c is not None else (0, 0, 0, 0)
        return f.img
