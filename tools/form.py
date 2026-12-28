"""Form: a skin painted as one body.

The boxes of a creature are read from its own model (the texturedModelData of its Java class), so every texel knows where on the creature it lies and
which way it looks. Light, stripes, belts and blots are laid in that space: they run on from one box into the next, a box that goes into another is
shaded where they meet, and a creature made of ten boxes is lit as one round thing and not as ten.

  f = Form.read('client/model/DrowserModel.java')       a Skin (all its brushes work: put, stamp, rect, band ...) that knows where its boxes are
  f.lay(name or names, Stuff(...))                      what each box is made of and how it takes the light
  f.paint()                                             works out the light and lays the tones down
  f.over(lambda t: ...)                                 goes over the texels in space: t.x t.y t.z (model units, y down), t.nx t.ny t.nz, t.part, t.face
  python3 tools/form.py pack client/model/X.java [Class]    lays the boxes out on the sheet anew and writes the .uv() of the model"""
import math, os, re, sys
import numpy as np
from skin import Skin, _hash
from tone import lab, unlab, tones, blend
from px import rgb

SRC = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift')
FACES = ('top', 'bottom', 'right', 'front', 'left', 'back')
NORMAL = {'top': (0, -1, 0), 'bottom': (0, 1, 0), 'right': (-1, 0, 0), 'left': (1, 0, 0), 'front': (0, 0, -1), 'back': (0, 0, 1)}
LIGHT = np.array([-0.10, -0.86, -0.42]); LIGHT = LIGHT / np.linalg.norm(LIGHT)      # from above and before, a hair to the left


# ------------------------------------------------------------------ reading a model
def _num(s):
    s = s.strip().replace('F', '').replace('f', '')
    return float(eval(s, {'__builtins__': {}}, {})) if re.fullmatch(r'[-+*/ ().\d]+', s) else None


def _body(path, cls=None):
    """The text of texturedModelData in a file (of a class in it), and where it starts."""
    text = open(os.path.join(SRC, path), encoding='utf-8').read()
    at = 0
    if cls:
        at = re.search(r'class %s\b' % cls, text).start()
    a = text.index('TexturedModelData texturedModelData()', at)
    b = text.index('TexturedModelData.of(', a)
    return text, a, text.index(';', b) + 1


CHILD = re.compile(r'(?:ModelPartData\s+(\w+)\s*=\s*)?(data\.getRoot\(\)|\w+)\.addChild\(\s*"(\w+)"\s*,\s*ModelPartBuilder\.create\(\)(.*?),\s*ModelTransform\.(NONE|pivot\([^)]*\)|of\([^)]*\))\s*\)\s*;', re.S)
TOKEN = re.compile(r'\.(uv|mirrored|cuboid)\(((?:[^()]|\([^()]*\))*)\)')


def rot(pitch, yaw, roll):
    cx, sx, cy, sy, cz, sz = math.cos(pitch), math.sin(pitch), math.cos(yaw), math.sin(yaw), math.cos(roll), math.sin(roll)
    x = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]); y = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]); z = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1.0]])
    return z @ y @ x


class Box:
    """One cuboid: its name (that of its part; the second and third of a part are name.1, name.2), its place on the sheet, its size, and how it stands."""
    def __init__(self, name, u, v, at, size, mirror, R, T, grow, span):
        self.name, self.u, self.v, self.at, self.size, self.mirror, self.R, self.T, self.grow, self.span = name, u, v, np.array(at), size, mirror, R, T, grow, span

    def to(self, p):
        return p @ self.R.T + self.T


def read_model(path, cls=None):
    text, a, b = _body(path, cls)
    body = text[a:b]
    body = re.sub(r'//[^\n]*', lambda m: ' ' * len(m.group(0)), body)
    w, h = [int(x) for x in re.search(r'TexturedModelData\.of\(\s*\w+\s*,\s*(\d+)\s*,\s*(\d+)', body).groups()]
    known = {'data.getRoot()': (np.eye(3), np.zeros(3))}
    m = re.search(r'ModelPartData\s+(\w+)\s*=\s*data\.getRoot\(\)\s*;', body)
    if m:
        known[m.group(1)] = known['data.getRoot()']
    boxes = []
    for m in CHILD.finditer(body):
        var, parent, name, chain, how = m.groups()
        R0, T0 = known[parent]
        nums = [_num(x) for x in how[how.index('(') + 1:-1].split(',')] if '(' in how else [0, 0, 0]
        T = R0 @ np.array(nums[:3]) + T0
        R = R0 @ rot(*nums[3:6]) if len(nums) > 3 else R0
        if var:
            known[var] = (R, T)
        u = v = 0; mirror = False; k = 0; span = None
        for t in TOKEN.finditer(chain):
            what, args = t.groups()
            if what == 'uv':
                u, v = [int(_num(x)) for x in args.split(',')]
                span = (a + m.start(4) + t.start(2), a + m.start(4) + t.end(2))
            elif what == 'mirrored':
                mirror = args.strip() != 'false'
            elif re.search(r'\b(HIND|OTHER|UNDER)$', args.strip()):
                # the other side of a sheet, laid a hair behind the first: the two are one box here, in the middle between them
                q = next(b for b in reversed(boxes) if (b.u, b.v) == (u, v))
                q.at = (q.at + np.array([_num(x) for x in args.split(',')[:3]])) / 2
            else:
                g = re.search(r'new Dilation\(([^)]*)\)', args)
                grow = _num(g.group(1)) if g else 0.0
                n = [_num(x) for x in re.sub(r',\s*new Dilation\([^)]*\)', '', args).split(',')[:6]]
                boxes.append(Box(name if k == 0 else '%s.%d' % (name, k), u, v, n[:3], tuple(int(round(x)) for x in n[3:6]), mirror, R, T, grow, span))
                k += 1
    return w, h, boxes


# ------------------------------------------------------------------ what a box is made of
class Stuff:
    """ramp: colours from dark to light. round: how far the box is lit as a ball (1) or as a box (0). lift, contrast: of the light on it.
    grain: (cell, depth) of the unevenness, in model units, or a function (texels, seed) -> pushes. rise: how much lighter its top is than its foot, of the
    whole creature. shade: how dark it gets where another box meets it. solid: whether it shades others."""
    def __init__(self, ramp, n=9, round=0.7, lift=0.0, contrast=1.0, grain=(4.0, 0.05), rise=0.16, shade=0.34, alpha=255, solid=True, rim=0.0, seed=1):
        self.ramp = tones(*ramp, n=n) if isinstance(ramp[0], str) else ramp
        self.round, self.lift, self.contrast, self.grain, self.rise, self.shade, self.alpha, self.solid, self.rim, self.seed = round, lift, contrast, grain, rise, shade, alpha, solid, rim, seed

    def but(self, **kw):
        s = Stuff.__new__(Stuff); s.__dict__.update(self.__dict__)
        if 'ramp' in kw and isinstance(kw['ramp'][0], str):
            kw['ramp'] = tones(*kw['ramp'], n=kw.pop('n', len(self.ramp)))
        s.__dict__.update(kw)
        return s


def noise3(p, cell, seed=1):
    """Smooth unevenness in space, 0 to 1. p: (n, 3)."""
    q = p / cell
    i = np.floor(q).astype(np.int64); f = q - i; f = f * f * (3 - 2 * f)
    def h(a):
        n = (a[:, 0] * 374761393 + a[:, 1] * 668265263 + a[:, 2] * 1440662683 + seed * 2147483647) & 0xffffffff
        n = ((n ^ (n >> 13)) * 1274126177) & 0xffffffff
        return ((n ^ (n >> 16)) & 0xffff) / 65535.0
    out = 0
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                w = (f[:, 0] if dx else 1 - f[:, 0]) * (f[:, 1] if dy else 1 - f[:, 1]) * (f[:, 2] if dz else 1 - f[:, 2])
                out = out + w * h(i + np.array([dx, dy, dz]))
    return out


class Texels:
    """All texels of a box side by side: where they lie on the sheet (u, v), on their face (fx, fy of fw, fh), in the model (p) and which way they look (n)."""


class T:
    """One texel, for those who go over them one by one."""
    __slots__ = ('x', 'y', 'z', 'nx', 'ny', 'nz', 'part', 'face', 'fx', 'fy', 'fw', 'fh', 'u', 'v', 'lx', 'ly', 'lz')


class Form(Skin):
    def __init__(self, w, h, boxes):
        super().__init__(w, h)
        self.geo = {}
        for b in boxes:
            self.geo[b.name] = b
            self.boxes[b.name] = (b.u, b.v) + b.size
        self._apart()
        self.stuff = {}
        self.push = {}                                        # name -> face -> array of pushes to the light, laid by hand
        pts = np.concatenate([self._corners(b) for b in boxes])
        self.lo, self.hi = pts.min(0), pts.max(0)
        self.ground = None

    def _apart(self):
        """Two unlike boxes must not lie over one another on the sheet: that is a model changed and not packed again."""
        spot = {}
        for n, (u, v, w, h, d) in self.boxes.items():
            for a in ((u + d, v, u + d + 2 * w, v + d), (u, v + d, u + 2 * (w + d), v + d + h)):
                for m, (bs, b) in spot.items():
                    if bs != (u, v, w, h, d) and a[0] < b[2] and b[0] < a[2] and a[1] < b[3] and b[1] < a[3]:
                        raise SystemExit('%s lies over %s on the sheet: run  python3 tools/form.py pack <model> [class]' % (n, m[0]))
                spot[n, a] = ((u, v, w, h, d), a)

    @classmethod
    def read(cls, path, name=None):
        w, h, boxes = read_model(path, name)
        return cls(w, h, boxes)

    @staticmethod
    def _corners(b):
        g = b.grow
        a = b.at - g; e = b.at + np.array(b.size) + g
        return b.to(np.array([[x, y, z] for x in (a[0], e[0]) for y in (a[1], e[1]) for z in (a[2], e[2])], dtype=float))

    def names(self, pattern):
        """The boxes a pattern picks: 'wing' takes wing, wing.1, wing_left ...; 'wing$' only wing."""
        rx = re.compile(pattern)
        return [n for n in self.geo if rx.match(n)]

    def lay(self, what, stuff):
        for w in ([what] if isinstance(what, str) else what):
            got = self.names(w)
            if not got:
                raise SystemExit('no box is called ' + w)
            for n in got:
                self.stuff[n] = stuff
        return self

    # ---- where the texels are
    def texels(self, name):
        b = self.geo[name]
        w, h, d = b.size
        g = b.grow
        out = Texels()
        cols = {k: [] for k in ('u', 'v', 'fx', 'fy', 'fw', 'fh', 'p', 'n', 'f')}
        for k, face in enumerate(FACES):
            x0, y0, fw, fh = self.faces(name)[face]
            if not fw or not fh:
                continue
            yy, xx = np.mgrid[0:fh, 0:fw]
            xx, yy = xx.ravel(), yy.ravel()
            s, t = (xx + 0.5) / fw, (yy + 0.5) / fh
            q = np.empty((len(xx), 3))
            lo, hi = b.at - g, b.at + np.array(b.size) + g
            L = lambda a, i: lo[i] + (hi[i] - lo[i]) * a
            if face in ('top', 'bottom'):
                q[:, 0] = L(s, 0); q[:, 2] = L(1 - t, 2); q[:, 1] = lo[1] if face == 'top' else hi[1]
            elif face == 'right':
                q[:, 2] = L(1 - s, 2); q[:, 1] = L(t, 1); q[:, 0] = lo[0]
            elif face == 'left':
                q[:, 2] = L(s, 2); q[:, 1] = L(t, 1); q[:, 0] = hi[0]
            elif face == 'front':
                q[:, 0] = L(s, 0); q[:, 1] = L(t, 1); q[:, 2] = lo[2]
            else:
                q[:, 0] = L(1 - s, 0); q[:, 1] = L(t, 1); q[:, 2] = hi[2]
            nv = np.array(NORMAL[face], dtype=float)
            if b.mirror:
                q[:, 0] = lo[0] + hi[0] - q[:, 0]; nv = nv * np.array([-1, 1, 1])
            cols['u'].append(x0 + xx); cols['v'].append(y0 + yy); cols['fx'].append(xx); cols['fy'].append(yy)
            cols['fw'].append(np.full(len(xx), fw)); cols['fh'].append(np.full(len(xx), fh)); cols['f'].append(np.full(len(xx), k))
            cols['p'].append(q); cols['n'].append(np.tile(nv, (len(xx), 1)))
        for k, v in cols.items():
            setattr(out, k, np.concatenate(v))
        out.local = out.p.copy()
        out.p = b.to(out.p); out.n = out.n @ b.R.T
        c = b.at + np.array(b.size) / 2.0
        half = np.maximum(np.array(b.size) / 2.0 + g, 0.5)
        r = (out.local - c) / half
        r = r / np.maximum(1e-6, np.linalg.norm(r, axis=1))[:, None]
        out.round = r @ b.R.T                                  # which way it would look if the box were a ball
        return out

    def _grid(self):
        """Which spots of space are filled."""
        self.cell = 0.5 if (self.hi - self.lo).max() < 60 else 1.0
        self.org = self.lo - 6
        n = np.ceil((self.hi - self.lo + 12) / self.cell).astype(int)
        g = np.zeros(n, dtype=bool)
        for name, b in self.geo.items():
            st = self.stuff.get(name)
            if st is None or not st.solid or min(b.size) == 0:
                continue
            c = self._corners(b)
            a = np.maximum(0, np.floor((c.min(0) - self.org) / self.cell).astype(int)); e = np.minimum(n, np.ceil((c.max(0) - self.org) / self.cell).astype(int) + 1)
            ii = np.stack(np.meshgrid(*[np.arange(a[k], e[k]) for k in range(3)], indexing='ij'), -1).reshape(-1, 3)
            q = (self.org + (ii + 0.5) * self.cell - b.T) @ b.R
            lo, hi = b.at - b.grow, b.at + np.array(b.size) + b.grow
            ok = np.all((q > lo) & (q < hi), axis=1)
            g[tuple(ii[ok].T)] = True
        self.full = g

    def filled(self, p):
        i = np.floor((p - self.org) / self.cell).astype(int)
        ok = np.all((i >= 0) & (i < np.array(self.full.shape)), axis=1)
        out = np.zeros(len(p), dtype=bool)
        out[ok] = self.full[tuple(i[ok].T)]
        return out

    def shut(self, t, reach=4.0):
        """How much of the light another box keeps from each texel, 0 to 1."""
        dirs = []
        for a in range(8):
            for up in (0.35, 1.1):
                dirs.append((math.cos(a * math.pi / 4) , math.sin(a * math.pi / 4), up))
        dirs.append((0, 0, 1))
        n = t.n
        ax = np.where(np.abs(n[:, 1:2]) < 0.9, np.array([[0, 1.0, 0]]), np.array([[1.0, 0, 0]]))
        s = np.cross(ax, n); s = s / np.linalg.norm(s, axis=1)[:, None]
        r = np.cross(n, s)
        out = np.zeros(len(n)); total = 0.0
        for a, b, up in dirs:
            d = s * a + r * b + n * up
            d = d / np.linalg.norm(d, axis=1)[:, None]
            open_ = np.ones(len(n), dtype=bool)
            weight = 1.0 if up < 1 else 0.7
            for far in (0.8, 1.6, 2.6, 3.8):
                if far > reach:
                    break
                hit = self.filled(t.p + n * 0.25 + d * far) & open_
                out += hit * weight * (1.0 - far / (reach + 1.5))
                open_ &= ~hit
            total += weight
        return np.clip(out / total * 1.9, 0, 1)

    def hidden(self, t):
        """Texels that lie inside another box."""
        return self.filled(t.p + t.n * 0.3)

    # ---- the light
    def paint(self, only=None, tidy=True):
        self._grid()
        self.laid = {}
        for name, st in self.stuff.items():
            if only and name not in only:
                continue
            t = self.texels(name)
            n = t.n * (1 - st.round) + t.round * st.round
            n = n / np.maximum(1e-6, np.linalg.norm(n, axis=1))[:, None]
            v = 0.52 + 0.40 * (n @ LIGHT) * st.contrast
            lo, hi = (self.lo[1], self.hi[1]) if self.ground is None else self.ground
            v = v + (0.5 - (t.p[:, 1] - lo) / max(1e-6, hi - lo)) * st.rise
            shut = self.shut(t) if st.shade else np.zeros(len(v))
            v = v - shut * st.shade
            if st.grain:
                if callable(st.grain):
                    v = v + st.grain(t, st.seed)
                else:
                    cell, depth = st.grain
                    v = v + (noise3(t.p, cell, st.seed) - 0.5) * 2 * depth + (noise3(t.p, cell * 0.45, st.seed + 7) - 0.5) * depth
            if st.rim:
                e = (t.fy == 0) & (t.f >= 2) & (shut < 0.1)
                v = v + e * st.rim
            v = v + st.lift
            for f, a in self.push.get(name, {}).items():
                k = FACES.index(f)
                m = t.f == k
                v[m] = v[m] + a[t.fy[m], t.fx[m]]
            idx = np.clip(np.rint(np.clip(v, 0, 1) * (len(st.ramp) - 1)), 0, len(st.ramp) - 1).astype(int)
            for k in range(6):
                m = t.f == k
                if not m.any():
                    continue
                fw, fh = t.fw[m][0], t.fh[m][0]
                a = idx[m].reshape(fh, fw)
                if tidy:
                    a = clean(a)
                x0, y0 = t.u[m][0], t.v[m][0]
                for y in range(fh):
                    for x in range(fw):
                        c = st.ramp[a[y, x]]
                        self.px[int(x0) + x, int(y0) + y] = (c[0], c[1], c[2], st.alpha)
                self.laid[name, FACES[k]] = a
        return self

    def over(self, f, what=None):
        """Calls f(t) for every texel of the boxes picked. What it gives back, if anything, is the colour laid there; a float lightens or darkens
        what lies there; 'clear' takes it away."""
        # a list names boxes one by one; what is no box in it is a pattern
        for name in (self.names(what) if isinstance(what, str) else list(self.geo) if what is None else [n for w in what for n in ([w] if w in self.geo else self.names(w))]):
            t = self.texels(name)
            for i in range(len(t.u)):
                q = T()
                q.x, q.y, q.z = t.p[i]; q.nx, q.ny, q.nz = t.n[i]; q.lx, q.ly, q.lz = t.local[i]
                q.part, q.face = name, FACES[t.f[i]]
                q.fx, q.fy, q.fw, q.fh, q.u, q.v = int(t.fx[i]), int(t.fy[i]), int(t.fw[i]), int(t.fh[i]), int(t.u[i]), int(t.v[i])
                c = f(q)
                if c is None:
                    continue
                if c == 'clear':
                    self.px[q.u, q.v] = (0, 0, 0, 0)
                elif isinstance(c, float):
                    o = self.px[q.u, q.v]
                    if o[3]:
                        self.px[q.u, q.v] = moved(o, c)
                else:
                    self.set(q.u, q.v, c)
        return self


def moved(c, by):
    """A colour a little lighter (by > 0) or darker, as the eye sees it: 0.08 is one tone."""
    L, a, b = lab(c)
    k = 1.0 + (by * 0.6 if by < 0 else -by * 0.5)
    return unlab(max(0.02, min(0.995, L + by)), a * k, b * k, c[3])


def clean(a):
    """A texel that differs from everything about it is dirt, not light."""
    h, w = a.shape
    out = a.copy()
    for y in range(h):
        for x in range(w):
            near = [a[j, i] for i, j in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)) if 0 <= i < w and 0 <= j < h]
            if len(near) >= 3 and (all(n > a[y, x] for n in near) or all(n < a[y, x] for n in near)):
                out[y, x] = sorted(near)[len(near) // 2]
    return out


# ------------------------------------------------------------------ laying the boxes out on the sheet
def pack(path, cls=None, w=None):
    """Lays the boxes of a model out on its sheet, the tallest first, in rows; a mirrored box shares the place of the one it mirrors (same part name but for
    left and right, or the same number and size). Writes the new .uv() into the model."""
    W, H, boxes = read_model(path, cls)
    size = lambda b: (2 * (b.size[0] + b.size[2]), b.size[1] + b.size[2])
    key = {}
    for b in boxes:
        k = re.sub(r'(left|right)', '*', b.name) if re.search(r'left|right', b.name) else b.name
        k = re.sub(r'^(leg|hoof|log|limb)\d', r'\1*', k)
        key.setdefault((k, b.size), []).append(b)
    groups = sorted(key.values(), key=lambda g: (-size(g[0])[1], -size(g[0])[0]))
    free, place = [(0, 0, W, H)], {}                         # free rectangles, best fit
    for g in groups:
        bw, bh = size(g[0])
        fit = [(min(fw - bw, fh - bh), fy, fx, fw, fh) for fx, fy, fw, fh in free if fw >= bw and fh >= bh]
        if not fit:
            raise SystemExit('the sheet %dx%d is too small: no room for %s %s' % (W, H, g[0].name, (bw, bh)))
        _, y, x, fw, fh = min(fit, key=lambda q: (q[1], q[2]))
        for b in g:
            place[b.name] = (x, y)
        new = []
        for fx, fy, fw, fh in free:                            # cut the place out of every free rectangle it touches
            if x >= fx + fw or x + bw <= fx or y >= fy + fh or y + bh <= fy:
                new.append((fx, fy, fw, fh)); continue
            if x > fx: new.append((fx, fy, x - fx, fh))
            if x + bw < fx + fw: new.append((x + bw, fy, fx + fw - x - bw, fh))
            if y > fy: new.append((fx, fy, fw, y - fy))
            if y + bh < fy + fh: new.append((fx, y + bh, fw, fy + fh - y - bh))
        free = [a for a in new if not any(a != b and a[0] >= b[0] and a[1] >= b[1] and a[0] + a[2] <= b[0] + b[2] and a[1] + a[3] <= b[1] + b[3] for b in new)]
        free = list(dict.fromkeys(free))
    full = os.path.join(SRC, path)
    text = open(full, encoding='utf-8').read()
    for b in sorted(boxes, key=lambda b: -b.span[0]):
        text = text[:b.span[0]] + '%d, %d' % place[b.name] + text[b.span[1]:]
    open(full, 'w', encoding='utf-8').write(text)
    used = max(place[g[0].name][1] + size(g[0])[1] for g in groups)
    print(path, len(boxes), 'boxes on', '%dx%d' % (W, H), 'used down to', used)


if __name__ == '__main__':
    if sys.argv[1] == 'pack':
        pack(*sys.argv[2:4])
