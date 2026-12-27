"""How a body of half a million texels is painted, a texel to a sixteenth of a block, as the train of the last station is (deep3_giants.py): not gone over one by one, but what a box is made of and what is drawn
on it are worked out for all of its texels at a time (Giant.coat). The great creatures of the deep are told and painted each by itself, in few large texels: deep_plain.py."""
import math, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from form import Form, FACES, LIGHT, noise3, read_model
from tone import tones
from px import rgb, calmed
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'entity', 'deep')


def ramp(*hexes, n=20):
    return np.array([c[:3] for c in tones(*hexes, n=n)], dtype=np.uint8)


def dice(*k, seed=1):
    """A number from 0 to 1 for every set of whole numbers, always the same."""
    n = np.zeros_like(np.asarray(k[0]), dtype=np.int64) + seed * 2147483647
    for i, a in enumerate(k):
        n = (n + np.asarray(a).astype(np.int64) * (374761393, 668265263, 1440662683, 1274126177)[i]) & 0xffffffff
    n = ((n ^ (n >> 13)) * 1274126177) & 0xffffffff
    n = ((n ^ (n >> 16)) * 2246822519) & 0xffffffff
    return ((n ^ (n >> 15)) & 0xffff) / 65535.0


def tidy(a):
    """A texel that differs from all four about it is dirt: it takes the middle of them."""
    p = np.pad(a, 1, mode='edge')
    near = np.stack([p[:-2, 1:-1], p[2:, 1:-1], p[1:-1, :-2], p[1:-1, 2:]])
    near.sort(0)
    lone = (near[0] > a) | (near[3] < a)
    return np.where(lone, near[2], a)


class Coat:
    """What a box is made of. ramp: its tones from dark to light. round, lift, contrast, rise, shade: as in form.Stuff. detail(g, t, v): gives back the light with what is drawn on it, and
    layers of another colour over it, [(where, ramp, light)]; where may be None for everywhere."""
    def __init__(self, ramp, round=0.45, lift=0.0, contrast=1.0, rise=0.1, shade=0.34, grain=(6.0, 0.05), solid=True, detail=None, seed=1):
        self.ramp, self.round, self.lift, self.contrast, self.rise, self.shade, self.grain, self.solid, self.detail, self.seed = ramp, round, lift, contrast, rise, shade, grain, solid, detail, seed

    def but(self, **kw):
        c = Coat.__new__(Coat); c.__dict__.update(self.__dict__); c.__dict__.update(kw); return c


# which boxes keep all their faces though they lie inside others as the body stands (what moves uncovers them), and which are no cover for others
BODIES = {}


class Giant(Form):
    """A body whose boxes share their places on the sheet: those of one kind are painted once, and faces nobody sees have no place at all."""
    def _apart(self):
        pass

    @staticmethod
    def kind(b):
        """Boxes whose names differ but in the side or in a number at the end, and which are of one size, are of one kind."""
        n = re.sub(r'_(left|right)', '_*', b.name); m = re.match(r'(.*?)_(\d+)(\.\d+)?$', n)
        return ((m.group(1) + '#' + (m.group(3) or '')) if m else n, tuple(b.size))

    @classmethod
    def of(cls, java):
        W, H, boxes = read_model('deep/client/model/' + java)
        f = cls(W, H, boxes); f.w, f.h = W, H
        keep, soft = BODIES[java]
        was = {n: re.match(soft, n) is None for n in f.geo}
        f.stuff = {n: Coat(None, solid=v) for n, v in was.items()}
        f._grid(); f.stuff = {}
        out = {}
        for n, b in f.geo.items():
            k = f.kind(b); mine = set()
            if not re.match(keep, n):
                t = f.texels(n); hid = f.hidden(t)
                mine = {face for i, face in enumerate(FACES) if (t.f == i).any() and hid[t.f == i].all()}
            if 0 in b.size:                                                    # of a sheet without thickness one face is drawn (client/model/Flat.java)
                mine = set(FACES) - {('right', 'top', 'front')[b.size.index(0)]}
            out[k] = out[k] & mine if k in out else mine
        f.skip = out                                                           # kind -> the faces that nobody sees of any of them
        return f

    def coat(self, what, c):
        for w in ([what] if isinstance(what, str) else what):
            got = self.names(w)
            if not got: raise SystemExit('no box is called ' + w)
            for n in got: self.stuff[n] = c
        return self

    def brush(self, only=None):
        img = np.zeros((self.h, self.w, 4), dtype=np.uint8)
        done = set()
        for name, c in self.stuff.items():
            k = self.kind(self.geo[name])
            if k in done or only and not re.match(only, name): continue
            done.add(k)
            t = self.texels(name)
            if not hasattr(t, 'p') or not len(t.u): continue
            t.name, t.size = name, self.geo[name].size
            seen = ~np.isin(t.f, [FACES.index(q) for q in self.skip[k]])        # (their place may belong to somebody else)
            n = t.n * (1 - c.round) + t.round * c.round
            n = n / np.maximum(1e-6, np.linalg.norm(n, axis=1))[:, None]
            v = 0.52 + 0.40 * (n @ LIGHT) * c.contrast
            v = v + (0.5 - (t.p[:, 1] - self.lo[1]) / max(1e-6, self.hi[1] - self.lo[1])) * c.rise
            t.shut = self.shut(t) if c.shade else np.zeros(len(v))
            v = v - t.shut * c.shade + c.lift
            if c.grain:
                cell, depth = c.grain
                v = v + (noise3(t.p, cell, c.seed) - 0.5) * 2 * depth + (noise3(t.p, cell * 0.45, c.seed + 7) - 0.5) * depth
            layers = []
            if c.detail:
                v, layers = c.detail(self, t, v)
            col = np.zeros((len(v), 4), dtype=np.uint8); col[:, 3] = 255
            for where, rp, val in [(None, c.ramp, v)] + layers:
                if rp is None:                                                 # cut away
                    col[where] = 0; continue
                val = np.broadcast_to(np.asarray(val, dtype=float), v.shape)
                idx = np.clip(np.rint(np.clip(val, 0, 1) * (len(rp) - 1)), 0, len(rp) - 1).astype(int)
                if where is None:
                    for f in range(6):
                        m = t.f == f
                        if m.any(): idx[m] = tidy(idx[m].reshape(t.fh[m][0], t.fw[m][0])).ravel()
                    col[:, :3] = rp[idx]
                else: col[where, :3] = rp[idx[where]]
            img[t.v[seen], t.u[seen]] = col[seen]
        self.img = img
        return self

    def save(self, name):
        path = os.path.join(OUT, name + '.png')
        calmed(Image.fromarray(self.img, 'RGBA'), path).save(path, optimize=True)
