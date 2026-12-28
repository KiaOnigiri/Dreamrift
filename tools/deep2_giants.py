"""The three largest of the deep, painted a texel to a sixteenth of a block: the one who goes by, the Angler and the Fallen Whale.
python3 tools/deep2_giants.py [passing | windows | angler | whale]     (the models: PassingModel, AnglerModel, FallenWhaleModel in deep/client/model)

A body of half a million texels is not gone over one by one: what a box is made of and what is drawn on it are worked out for all of its texels at a time (Giant.coat)."""
import math, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from form import Form, FACES, LIGHT, noise3, read_model
from tone import tones
from px import rgb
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


L0, L1 = (np.array(q) / np.linalg.norm(q) for q in ((0.2, -1.0, -0.7), (-0.2, -1.0, 0.7)))


def lit(n):
    """How much of the light of the game falls on a side that looks this way (y goes down)."""
    return np.minimum(1.0, 0.4 + 0.6 * (np.maximum(0, n @ L0) + np.maximum(0, n @ L1)))


def seen(v, rp, step, n):
    """v made lighter or darker just so far that one sees it from near by: so many steps of 255 as it looks lit, be it on the dark or on the pale end of the ramp. Fewer than seven are lost on whoever looks."""
    m = len(rp) - 1; tone = rp @ np.array([0.299, 0.587, 0.114]); step = np.broadcast_to(np.asarray(step, dtype=float), v.shape)
    i = np.rint(np.clip(v, 0, 1) * m).astype(int); want = tone[i] + step / lit(n)
    return np.where(np.abs(step) < 0.5, v, np.abs(tone[None, :] - want[:, None]).argmin(1) / m)


def flecks(t, seed, many=0.5, pale=0.5, cell=(6, 5), crowd=0.0):
    """Wear, fleck by fleck: two to four texels each, 1 where it is rubbed pale, -1 where it has darkened, else 0. many: how often there is one in a field of this size; crowd: how far they keep together."""
    w, h = cell; f = t.f.astype(int); cx = np.floor(t.fx / w).astype(int); y = t.fy + (cx % 2) * (h // 2); cy = np.floor(y / h).astype(int); d = lambda k: dice(cx, cy, f, seed=seed + k)
    dx, dy = t.fx - cx * w - np.floor(d(1) * (w - 2)), y - cy * h - np.floor(d(2) * (h - 1)); kind = np.floor(d(3) * 5).astype(int)
    on = np.select([kind == 0, kind == 1, kind == 2, kind == 3], [(dy == 0) & (dx >= 0) & (dx < 2), (dy == 0) & (dx >= 0) & (dx < 3), (dx >= 0) & (dx < 2) & (dy >= 0) & (dy < 2) & (dx + dy < 2), (dx == 0) & (dy >= 0) & (dy < 2)],
                   (dx >= 0) & (dx < 2) & (dy >= 0) & (dy < 2))
    here = d(4) < many * (1.0 if not crowd else np.clip(1.0 + crowd * (noise3(t.p, 14.0, seed) - 0.5) * 4, 0, 2))
    return np.where(on & here, np.where(d(5) < pale, 1, -1), 0)


def drips(t, seed, many=0.16, long=(3, 9), start=0):
    """What has run down an upright side from its upper edge: in some columns, to where it dried."""
    along = np.floor(np.where(np.abs(t.n[:, 0]) > 0.5, t.p[:, 2], t.p[:, 0])).astype(int); face = t.f.astype(int)
    down = t.fy - start - (dice(along, face, seed=seed + 1) * 2.0)
    return (np.abs(t.n[:, 1]) < 0.5) & (dice(along, face, seed=seed) < many) & (down >= 0) & (down < long[0] + dice(along, face, seed=seed + 2) * (long[1] - long[0]))


class Coat:
    """What a box is made of. ramp: its tones from dark to light. round, lift, contrast, rise, shade: as in form.Stuff. detail(g, t, v): gives back the light with what is drawn on it, and
    layers of another colour over it, [(where, ramp, light)]; where may be None for everywhere."""
    def __init__(self, ramp, round=0.45, lift=0.0, contrast=1.0, rise=0.1, shade=0.34, grain=(6.0, 0.05), solid=True, detail=None, seed=1):
        self.ramp, self.round, self.lift, self.contrast, self.rise, self.shade, self.grain, self.solid, self.detail, self.seed = ramp, round, lift, contrast, rise, shade, grain, solid, detail, seed

    def but(self, **kw):
        c = Coat.__new__(Coat); c.__dict__.update(self.__dict__); c.__dict__.update(kw); return c


# which boxes keep all their faces though they lie inside others as the body stands (what moves uncovers them), and which are no cover for others
BODIES = {'PassingModel.java': ('jaw|head|cover|arches|ball|sail|web|span|.*fan|fan_|finger|toe|feeler|bud|chain|ring|fang|fore|hang|upper|lid|underlid|lip|chinlip', r'sail|web|span|fan_|lobefan|dewlapfan|chain|ring|feeler|thread|lid|cover|fang|fore|hang|upper|bud|lamp|finger|toe'),
          'FallenWhaleModel.java': ('.*', r'weed|sprig|bloom|moss|tuft|comb'),
          'AnglerModel.java': ('.*', 'stake|post|inner|fang|tusk|under|eye|fringe|forelock|beard|cheek|rod|line|bulb|hair|fan|sail|crest|anal|arm|hand|finger|web|tassel')}

# faces that lie inside others as the body stands, and come to light when it bends or when one looks up at it from close by
SEEN = {'PassingModel.java': {'throat': 'bottom front', 'trunk': 'front', 'under0': 'front', 'under2': 'front', 'under3': 'front', 'flew0': 'left front', 'flew1': 'left bottom front back', 'socket': 'front bottom', 'hump1': 'front', 'side0': 'front', 'platet': 'front',
                              'keelt': 'bottom', 'nostril': 'left', 'board0': 'front'}}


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
        for k in out:
            out[k] = out[k] - set(SEEN.get(java, {}).get(k[0].split('_*')[0], '').split())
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
        Image.fromarray(self.img, 'RGBA').save(os.path.join(OUT, name + '.png'), optimize=True)


# ================================================================ the one who goes by
HIDE = ramp('04070c', '080f18', '0f1a27', '182a3a', '233c4e', '325062', '456777', '5d7f8c', '7d9ca3', 'a6bdbd', n=24)
PALE = ramp('10151a', '1f272c', '354045', '515f63', '728083', '949f9e', 'b5bdb7', 'd3d8cd', n=20)
BONE = ramp('0d0d10', '1d1d1e', '363531', '555248', '777262', '9a947d', 'bdb69a', 'dcd6ba', 'f1edd8', n=20)
TOOTH = ramp('17130f', '3a2d20', '6b553a', '9d8359', 'c8b184', 'e6d8b4', 'f8f3e0', 'fffdf6', n=24)
WEED = ramp('07120f', '10261f', '1b3d32', '2a5847', '3f755e', '5f967a', '8ab89a', n=16)
IRON = ramp('0b0c0f', '171a1e', '262b31', '3a4249', '535d64', '707b80', '949d9e', n=16)
RUST = ramp('17100e', '302019', '4c3226', '6a4834', '8a6248', 'aa8464', n=12)
GOLD = ramp('2a1a0c', '5a3a18', '966428', 'd0983e', 'f4cc72', 'fff2c4', n=12)
WEB = ramp('070b12', '0e1722', '172737', '233b4d', '335467', '4a7084', '6a93a2', '95b9c0', n=20)


def scales(s, r, W, H, seed=1):
    """Scales that lie one on another like the tiles of a roof, the free edge to the rear. s: how far back, r: how far round. Gives the push to the light, and the number of the scale."""
    row = np.floor(r / H); q = (s + (row % 2) * W / 2.0) / W; col = np.floor(q)
    fs, fr = (q - col) * W, (r / H - row)
    edge = W - 0.6 - (np.abs(fr - 0.5) * 2) ** 2.6 * W * 0.34
    under = fs > edge
    one = dice(col + under, row, seed=seed)
    push = (one - 0.5) * 0.10 + np.where(under, -0.105, (fs / W - 0.5) * 0.06)
    push = push + np.where(~under & (fs > edge - 1.15), 0.075, 0.0) + np.where((fr * H < 1.0) & ~under, -0.030, 0.0)
    return push, one


LINK = {'trunk': (11, 8), 'waist': (10, 8), 'loin': (9, 7), 'stem': (8, 6), 'stalk': (7, 5), 'whip': (6, 4)}
OF = {'0': 'trunk', '1': 'waist', '2': 'loin', '3': 'stem'}


def around(t):
    """How far back a texel lies, and how far round the body: up and down on its sides, across on its back and under it."""
    flat = np.abs(t.n[:, 1]) > 0.6
    return t.p[:, 2], np.where(flat, t.p[:, 0], t.p[:, 1])


def weedy(t, least=0.70, seed=31):
    """Weed that has taken where the light would fall: on what looks up, and down over the edges of it."""
    n = noise3(t.p, 9.0, seed) * 0.65 + noise3(t.p, 3.2, seed + 3) * 0.35
    return n - (0.10 * (t.n[:, 1] > 0.3) + 0.30 * (t.n[:, 1] > 0.6)) + 0.10 * (t.n[:, 1] < -0.6) > least


# the windows along its side, link after link: how wide and how high the pane, how high its middle lies, and where along the link each is
PANES = {'side0': (11, 15, 4.5, (22.5, 46.5, 70.5, 94.5)), 'side1': (11, 15, 3.5, (14.5, 38.5, 62.5, 86.5)), 'side2': (7, 10, 3.0, (17.5, 37.5, 57.5, 77.5)), 'side3': (5, 6, 2.0, (14.5, 30.5, 46.5, 62.5)),
         'stalk': (3, 4, 1.0, (10.5, 26.5, 42.5, 58.5)), 'whip': (2, 2, 0.0, (8.0, 22.0, 36.0))}
WALL_ = ramp('0a0c10', '181c22', '2b3138', '434b52', '626a6e', '868c8a', 'b0b3aa', 'd8d8ca', n=16)


def windows(t, v, layers):
    """A pane as dark as the water, let into a fold of the hide, with a cross in the larger ones and a sill under it. The light in them is not painted here: see Sparks and SilenceRenderers."""
    w, h, up, at = PANES[t.name]
    z, y = t.local[:, 2], t.local[:, 1] - up
    side = np.abs(t.n[:, 0]) > 0.6
    for a in at:
        x = z - a; ax, ay = np.abs(x), np.abs(y)
        bow = (ax > w / 2 - 2) & (y < -h / 2 + 1) if w > 5 else np.zeros(len(v), bool)          # its upper corners are round
        pane = side & (ax < w / 2) & (ay < h / 2) & ~bow
        near = side & (ax < w / 2 + 1) & (ay < h / 2 + 1) & ~pane
        fold = side & (ax < w / 2 + (2 if w > 3 else 1.6)) & (ay < h / 2 + (2 if w > 3 else 1.6)) & ~pane & ~near & ~((ax > w / 2 + 1) & (y < -h / 2 - 1))
        layers.append((fold, WALL_, 0.62 - 0.10 * (y / h) + (dice(np.floor(z), np.floor(y), seed=12) - 0.5) * 0.12))
        layers.append((near, WALL_, 0.16 + 0.10 * (y > 0)))
        layers.append((pane, HIDE, 0.05 + 0.05 * (np.abs(x + y * 0.8 - 1) < 1.4)))
        if w > 3:
            bar = pane & ((ax < 0.6) | (np.abs(y + h / 2 - (h // 3) - 0.5) < 0.6))
            layers.append((bar, WALL_, 0.30))
            layers.append((side & (ax < w / 2 + 3) & (y > h / 2 + 1) & (y < h / 2 + 2), WALL_, 0.86))
            layers.append((side & (ax < w / 2 + 3) & (y > h / 2 + 2) & (y < h / 2 + 3), WALL_, 0.12))


def pleats(t, v, rp, step=12.0):
    """Folds three and four texels wide that run the length of a throat or a belly: a furrow, a slope, a pale ridge. They wander a little on their way, each a little otherwise than the next; else they were drawn
    with a ruler."""
    across = np.where(np.abs(t.n[:, 1]) > 0.6, t.p[:, 0], t.p[:, 1]); z = t.p[:, 2]; wander = noise3(np.stack([across * 0.25, z * 0, z], 1), 23.0, 111)
    k = np.floor(across + 200 + np.floor(wander * 5.0)).astype(int) % 8; worn = noise3(t.p * np.array([1, 1, 0.40]), 6.0, 113)
    way = np.select([k == 0, k == 1, k == 2, k == 4, k == 5, k == 6], [-0.95, -1.1, -0.5, 0.45, 0.85, 0.70], 0.0)
    return seen(v, rp, np.where((k > 3) & (worn < 0.34), 0.0, way) * step, t.n)


def hide(g, t, v):
    base = t.name.split('.')[0]
    link = base if base in LINK else OF.get(base[-1], 'trunk') if base[:-1] in ('side', 'hump', 'under') else 'trunk'
    W, H = LINK[link]
    s, r = around(t)
    push, one = scales(s, r, W, H, seed=3)
    # lighter blots along the flanks, as on fish that have been about for a very long time
    blot = noise3(t.p, 17.0, 5) * 0.7 + noise3(t.p, 6.0, 6) * 0.3
    v = v + push - 0.13 * (t.n[:, 1] < -0.6) + np.where(blot > 0.64, 0.10, np.where(blot > 0.60, 0.05, 0.0)) - np.where(blot < 0.32, 0.05, 0.0)
    layers = []
    belly = t.name.endswith('.2') or base.startswith('under')
    if belly:
        low = 0.52 + (v - push - 0.35) * 0.55 + (noise3(t.p * np.array([1, 1, 0.3]), 5.0, 8) - 0.5) * 0.10
        layers.append((np.ones(len(v), bool), PALE, pleats(t, low, PALE)))
    grown = weedy(t, 0.76)
    if grown.any() and not belly:
        layers.append((grown, WEED, 0.42 + (v - 0.45) * 0.9))
    if t.name in PANES: windows(t, v, layers)
    return v, layers


def skull(g, t, v):
    """The skin of the head has no scales: it is drawn tight over the bone, pitted, and creased where it bends."""
    s, r = around(t)
    pit = dice(np.floor(s / 2), np.floor(r / 2), np.floor(t.p[:, 0] / 2) * (np.abs(t.n[:, 1]) > 0.6), seed=9)
    blot = noise3(t.p, 13.0, 15)
    v = v + np.where(pit > 0.965, -0.13, 0.0) + np.where(blot > 0.66, 0.07, 0.0) - 0.13 * (t.n[:, 1] < -0.6)
    layers = []
    base = t.name.split('.')[0]
    if base == 'head' or base == 'socket_left' or base == 'socket_right':
        # wrinkles about the eye, ring within ring
        side = np.abs(t.n[:, 0]) > 0.6
        d = np.hypot(t.p[:, 2] - 85.0, (t.p[:, 1] + 39.0) * 1.05)
        ring = np.floor(d + (noise3(t.p, 7.0, 21) - 0.5) * 5.0).astype(int) % 5
        near = side & (d < 34) & (d > 14)
        v = v + np.where(near & (ring == 0), -0.12, np.where(near & (ring == 1), 0.05, 0.0)) * np.clip((36 - d) / 14.0, 0, 1)
    side = np.abs(t.n[:, 0]) > 0.6
    if base.startswith('cover'):
        # the cheek, a shutter of old hide: the wrinkles about the eye go on over it, and it is flecked all over
        d = np.hypot(t.p[:, 2] - 85.0, (t.p[:, 1] + 39.0) * 1.05) + (noise3(t.p, 9.0, 23) - 0.5) * 9.0; ring = np.floor(d).astype(int) % 9; there = side & (d < 66) & (noise3(t.p, 10.0, 25) > 0.36)
        way = flecks(t, 121, 0.80, 0.55, (6, 5), 0.6) * 1.0; v = seen(v, HIDE, np.where(there & (ring < 2), -1.0, np.where(there & (ring == 2), 0.85, way)) * 11.0, t.n)
    if base.startswith(('lid', 'underlid')):
        # a lid is creased along its length, and pale where it is worn against the other
        swerve = np.floor(noise3(np.stack([t.p[:, 2], t.p[:, 2] * 0, t.p[:, 2] * 0], 1), 6.0, 27) * 3.0); y = t.fy - swerve if base.startswith('lid') else t.fh - 1 - t.fy - swerve
        rim = (t.fy == t.fh - 1) if base.startswith('lid') else (t.fy == 0); way = flecks(t, 125, 0.75, 0.6, (6, 4)) * 1.0
        way = np.where(side & ((y == 2) | (y == 3)), -1.0, np.where(side & (y == 4), 0.85, way)); v = seen(v, HIDE, np.where(side & rim & (dice(np.floor(t.fx / 3), seed=129) > 0.30), 1.1, way) * 11.0, t.n)
    if base in ('throat',) or t.name in ('jaw.3',):
        low = 0.46 + (v - 0.35) * 0.55
        layers.append(((t.n[:, 1] > 0.6) | (t.p[:, 1] > (-28 + 24)), PALE, pleats(t, low, PALE)))
    # what is inside the mouth is not to be made out
    if base == 'head': layers.append(((t.n[:, 1] > 0.9) & (t.name != 'head.4'), HIDE, 0.0))
    if base == 'jaw': layers.append(((t.n[:, 1] < -0.9), HIDE, 0.0))
    if base in ('board0_left', 'board1_left', 'board0_right', 'board1_right', 'chin'):
        # a row of pits along the jaw, by which it feels the water
        for z, y in ((-14, 6), (6, 5), (26, 3), (46, 4), (66, 6), (86, 9), (106, 12)):
            dz, dy = t.p[:, 2] - z - 6, t.p[:, 1] + 28 - y - 18
            r = np.hypot(dz, dy); side = np.abs(t.n[:, 0]) > 0.6
            layers.append((side & (r < 3.4), HIDE, 0.62)); layers.append((side & (r < 2.4), HIDE, 0.04))
    grown = weedy(t, 0.79)
    if base not in ('throat',): layers.append((grown, WEED, 0.40 + (v - 0.45) * 0.9))
    return v, layers


def boned(g, t, v):
    """Bone grown out of the hide: worn pale along its edges, cracked, dark at the foot."""
    crack = np.abs(noise3(t.p, 6.0, 41) - 0.5) < 0.022
    edge = ((t.fx == 0) | (t.fx == t.fw - 1) | (t.fy == 0)) & (t.fw > 4) & (t.fh > 3)
    v = v + np.where(edge, 0.09, 0.0) - np.where(crack, 0.16, 0.0) + (noise3(t.p * np.array([1, 1, 0.35]), 3.0, 43) - 0.5) * 0.12
    return v, [(weedy(t, 0.77, 51), WEED, 0.44 + (v - 0.45) * 0.8)]


def toothed(g, t, v):
    """Dark where it comes out of the gum, and clearer the nearer the point; no bands."""
    b = g.geo[t.name]; name = t.name.split('.')[0]
    lo = min(g.geo[n].at[1] for n in g.geo if n.split('.')[0] == name); hi = max(g.geo[n].at[1] + g.geo[n].size[1] for n in g.geo if n.split('.')[0] == name)
    up = lo < -4
    far = np.clip(np.abs(t.local[:, 1]) / max(-lo if up else hi, 1e-6), 0, 1)
    side = np.select([t.f == FACES.index('front'), t.f == FACES.index('back'), t.f == FACES.index('top'), t.f == FACES.index('right')], [0.04, -0.10, 0.08, 0.02], -0.03)
    return 0.14 + far ** 0.75 * 0.80 + side + (noise3(t.p * np.array([1.6, 0.5, 1.6]), 2.0, 61) - 0.5) * 0.08, []


def webbed(g, t, v):
    """Skin stretched between rays, thin, darker towards the root, with veins, and torn along its free edge."""
    w, h, d = t.size
    if w == 0: along, out, L, O = t.local[:, 2] - t.local[:, 2].min(), t.local[:, 1].max() - t.local[:, 1], d, h
    else: along, out, L, O = t.local[:, 2] - t.local[:, 2].min(), t.local[:, 0] - t.local[:, 0].min(), d, w
    a, o = along / max(L, 1), out / max(O, 1)
    vein = np.abs((along * 0.7 + out * 0.18 + noise3(t.p, 6.0, 71) * 5) % 7 - 3.5) < 0.6
    v = 0.30 + o * 0.30 + (noise3(t.p, 5.0, 73) - 0.5) * 0.14 + np.where(vein, 0.09, 0.0) - np.where(along < 1.5, 0.08, 0.0)
    # the free edge: drawn in between two rays, and frayed
    fray = dice(np.floor(along), seed=77) * 3.0 + noise3(np.stack([along, along * 0, along * 0], 1), 4.0, 79) * 5
    cut = O - out < fray + 0.22 * L * np.sin(np.pi * np.clip(a, 0, 1)) * (1.2 if w == 0 else 1.7)
    hole = (noise3(np.stack([along, out, along * 0 + O], 1), 4.6, 83) > 0.885) & (o > 0.35)
    return v, [(cut | hole, None, 0)]


def rayed(g, t, v):
    """The great fans of the tail and of the two that stand before it: rays that spread from the root, skin between them, the edge torn to rags."""
    y, z = t.local[:, 1], t.local[:, 2]
    up = y.min() < -10
    h = -y if up else y
    ang = np.arctan2(z + 3.0, h + 6.0); far = np.hypot(z + 3.0, h + 6.0)
    k = ang / (math.pi / 2) * 9.0
    ray = np.abs(k - np.rint(k)) < 0.10 + 1.0 / np.maximum(far, 4)
    H, D = h.max(), z.max()
    # as far out as a ray goes; between two of them the skin hangs back
    reach = (0.60 + 0.42 * np.cos((ang - 0.42) * 1.5)) * H * (1.0 - 0.13 * np.abs(np.sin(k * np.pi))) + (dice(np.rint(k * 3), seed=91) - 0.5) * 9
    v = 0.26 + far / max(H, 1) * 0.34 + (noise3(t.p, 6.0, 93) - 0.5) * 0.12 + np.where(ray, 0.13, 0.0)
    hole = (noise3(np.stack([h, z, z * 0], 1), 5.4, 95) > 0.875) & (far > H * 0.4) & ~ray
    return v, [((far > reach) | hole, None, 0)]


def linked(g, t, v):
    rust = noise3(t.p, 5.0, 101) * 0.7 + noise3(t.p, 2.0, 103) * 0.3
    return v, [(rust > 0.56, RUST, 0.30 + (v - 0.35) * 0.9), (weedy(t, 0.80, 105), WEED, 0.42 + (v - 0.45) * 0.8)]


def passing(only=None):
    f = Giant.of('PassingModel.java')
    body = Coat(HIDE, round=0.40, contrast=1.0, rise=0.34, shade=0.30, lift=0.02, grain=(9.0, 0.04), detail=hide)
    f.coat(['trunk', 'waist', 'loin', 'stem', 'stalk', 'whip', 'side', 'hump', 'under'], body)
    head = Coat(HIDE, round=0.42, contrast=1.0, rise=0.30, shade=0.34, lift=0.03, grain=(7.0, 0.05), detail=skull)
    f.coat(['head', 'slope', 'socket', 'throat', 'jaw$', r'jaw\.', 'chin$', 'underjaw', 'board', 'muzzle', 'nostril', 'arches', 'cover', 'arm', 'palm', 'leg', 'lobe$', 'dewlap$'], head)
    f.coat(['lid', 'underlid', 'flew', 'lip', 'chinlip'], head.but(lift=0.09))
    f.coat(['thread', 'finger', 'toe', 'feeler'], head.but(lift=0.10, detail=None))
    bone = Coat(BONE, round=0.35, contrast=0.95, rise=0.10, shade=0.32, lift=-0.02, grain=(4.0, 0.05), detail=boned)
    f.coat(['crest', 'brow', 'cheekbone', 'plate', 'keel', 'coverkeel', 'coverrim', 'jawbone', 'girdle', 'collar', 'armplate'], bone)
    f.coat(['fang', 'fore', 'hang', 'upper'], Coat(TOOTH, round=0.3, contrast=0.4, rise=0.0, shade=0.0, grain=None, solid=False, detail=toothed))
    f.coat(['sail', 'web', 'span'], Coat(WEB, solid=False, shade=0.0, grain=None, detail=webbed))
    f.coat([r'sail_\d+\.1'], Coat(BONE, round=0.3, contrast=0.6, rise=0.0, shade=0.10, lift=-0.04, grain=(3.0, 0.05), solid=False))
    f.coat(['lobefan$', 'dewlapfan$', 'fan_top$', 'fan_low$'], Coat(WEB, solid=False, shade=0.0, grain=None, detail=rayed))
    f.coat([r'lobefan\.1', r'dewlapfan\.1', r'fan_top\.1', r'fan_low\.1'], Coat(BONE, round=0.3, contrast=0.6, rise=0.0, shade=0.10, lift=-0.06, grain=(3.0, 0.05), solid=False))
    f.coat(['ring', 'chain'], Coat(IRON, round=0.3, contrast=0.9, rise=0.0, shade=0.26, lift=0.02, grain=(3.0, 0.06), solid=False, detail=linked))
    f.coat('ball', Coat(HIDE, round=0.2, contrast=0.3, rise=0.0, shade=0.2, lift=-0.40, grain=None))
    f.coat(['bud', 'lamp'], Coat(GOLD, round=0.3, contrast=0.6, rise=0.0, shade=0.0, lift=0.22, grain=None, solid=False))
    f.brush(only)
    return f


# ================================================================ the Angler
DARK = ramp('030305', '08070b', '100e16', '1a1722', '26222f', '342f3e', '464050', '5d5666', '7a7380', '9c949c', n=26)
DEAD = ramp('08070a', '15121a', '26222b', '3c3740', '575058', '776e72', '9a9090', 'bdb4ae', n=20)                    # where it is stretched thin, and under it
NEEDLE = ramp('0f0c0c', '261d1a', '4c3b2f', '7e6a54', 'b3a084', 'dccfb4', 'f5efdf', 'ffffff', n=26)
MILK = ramp('10141a', '2c3640', '566670', '8a9ca0', 'bccac6', 'e6ede4', n=12)


def gaping(g, t, v):
    """A hide as dark as the ground it lies on, one skin over the whole of it: blotched, pitted, thick with small warts, paler where it hangs. Inside the mouth nothing is to be made out at all."""
    base = t.name.split('.')[0]; side = np.abs(t.n[:, 0]) > 0.6
    s, r = around(t)
    blot = noise3(t.p, 13.0, 201) * 0.62 + noise3(t.p, 5.0, 203) * 0.38
    v = v + np.where(blot > 0.60, 0.085, np.where(blot > 0.55, 0.045, 0.0)) - np.where(blot < 0.36, 0.055, 0.0)
    # warts, each with a pale head and a shadow behind it
    a, b = np.floor(s), np.floor(r); c = np.floor(np.where(np.abs(t.n[:, 1]) > 0.6, t.p[:, 1], t.p[:, 0]) / 6)
    wart, under = dice(a, b, c, seed=207) > 0.962, (dice(a - 1, b, c, seed=207) > 0.962) | (dice(a, b - 1, c, seed=207) > 0.962)
    v = v + np.where(wart, 0.15, np.where(under, -0.07, 0.0))
    layers = []
    # a line of pale spots along its side, by which it feels whatever stirs
    if base in ('body', 'back', 'stalk', 'flank_left', 'flank_right', 'taper_left', 'taper_right'):
        line = side & (np.abs(t.p[:, 1] - (-10 + 3.0 * np.sin(t.p[:, 2] * 0.05))) < 1.1) & (np.floor(t.p[:, 2]) % 7 < 2)
        layers.append((line, DEAD, 0.80))
        low = np.clip((t.p[:, 1] - 12) / 14.0, 0, 1)
        fold = np.floor(t.p[:, 2] + 3.0 * noise3(t.p, 8.0, 209) + 200).astype(int) % 6
        v = v + np.where(side & (fold == 0), -0.07 * low - 0.02, np.where(side & (fold == 2), 0.04 * low, 0.0))
    if base in ('head', 'lip_left', 'lip_right', 'temple_left', 'temple_right', 'rim_left', 'rim_right', 'jaw'):
        # it is creased all round the mouth, towards the hinge of it
        d = np.hypot(t.p[:, 2] - 2, t.p[:, 1] - 12); crease = np.floor(d + noise3(t.p, 7.0, 211) * 4).astype(int) % 7
        v = v + np.where(side & (d < 40) & (crease == 0), -0.08, np.where(side & (d < 40) & (crease == 1), 0.045, 0.0))
    if base in ('lip_left', 'lip_right', 'rim_left', 'rim_right') or t.name in ('head.3', 'jaw', 'jaw.2'):
        edge = (t.fy == 0) if base.startswith(('rim', 'jaw')) else (t.fy == t.fh - 1)
        v = v + np.where(edge & (np.abs(t.n[:, 1]) < 0.5), 0.12, 0.03)
    if base.startswith(('body', 'flank', 'temple', 'stalk', 'taper', 'back', 'chamfer', 'arch', 'head', 'lip', 'rim', 'jaw')):
        # where it lives there is hardly any light: its flanks are a shade paler than its back would have them, and flecked, large flecks and small ones, in crowds, so that one makes out what it is that hangs there
        up = np.abs(t.n[:, 1]) < 0.6; face = base.startswith(('head', 'lip', 'rim', 'jaw')); large = flecks(t, 241, 0.75, 0.70, (9, 7), 1.0); large = np.where(large != 0, large, flecks(t, 243, 0.60, 0.70, (9, 7), 1.0)); small = flecks(t, 247, 0.70, 0.62, (6, 5), 0.8)
        if face: v = v + np.where(side, 0.08, np.where(t.n[:, 1] > 0.6, 0.06, 0.0)); much = np.where(t.n[:, 1] < -0.6, 0.0, np.where(side, 0.9, 0.75))   # (the top of the head is lively enough as it is)
        else: v = v + np.where(up, 0.11, 0.0); much = np.where(up, 1.0, 0.75)
        v = seen(v, DARK, np.where(large != 0, large * 17.0, small * 12.0) * much, t.n)
    # what is inside
    black = np.zeros(len(v), bool)
    if t.name.split('.')[0] == 'head': black |= t.n[:, 1] > 0.9
    if t.name == 'jaw.1': black |= t.n[:, 1] < -0.9                                 # (the floor of the mouth; from below it is skin like all the rest)
    if t.name in ('body', 'body.2'): black |= (t.n[:, 2] < -0.9) & (np.abs(t.p[:, 0]) < 27)
    if base in ('rim_left', 'rim_right') and t.name.endswith('.1'): layers.append((np.ones(len(v), bool), DEAD, 0.12 + (v - 0.4) * 0.5))
    if t.name == 'jaw.2': layers.append((np.ones(len(v), bool), DEAD, 0.12 + (v - 0.4) * 0.5))
    if black.any(): layers.append((black, DARK, 0.0))
    return v, layers


def needled(g, t, v):
    """Dark where it goes in, and clear as glass at the end; no bands."""
    name = t.name.split('.')[0]; mine = [g.geo[n] for n in g.geo if n.split('.')[0] == name]
    lo, hi = min(b.at[1] for b in mine), max(b.at[1] + b.size[1] for b in mine)
    far = np.clip(np.abs(t.local[:, 1]) / max(-lo, hi), 0, 1)
    side = np.select([t.f == FACES.index('front'), t.f == FACES.index('back'), t.f == FACES.index('right')], [0.05, -0.10, 0.02], -0.03)
    return 0.12 + far ** 0.8 * 0.84 + side + (noise3(t.p * np.array([1.6, 0.4, 1.6]), 2.0, 213) - 0.5) * 0.07, []


def fringed(g, t, v):
    """Strands of skin, no two of a length."""
    w, h, d = t.size
    along = (t.local[:, 0] - t.local[:, 0].min()) if w > d else (t.local[:, 2] - t.local[:, 2].min())
    hang = t.local[:, 1] - t.local[:, 1].min()
    if t.name.startswith('beard'): hang = h - hang
    k = np.floor(along / 2.0); gap = (np.floor(along) % 2 == 1) & (dice(k, seed=217) > 0.35)
    long = h * (0.35 + 0.65 * dice(k, seed=219)) * (1.0 - 0.25 * (np.floor(along) % 2))
    return 0.30 + hang / h * 0.34 + (dice(k, seed=221) - 0.5) * 0.10, [((hang > long) | gap & (hang > 1.5), None, 0)]


def cheeked(g, t, v):
    """Skin stretched to tearing between the two jaws."""
    back = t.local[:, 2].max() - t.local[:, 2] + 0.5; up = t.local[:, 1] - t.local[:, 1].min(); H = t.size[1]
    vein = np.abs((up * 0.9 + noise3(t.p, 7.0, 223) * 7) % 5.5 - 2.7) < 0.55
    k = 0.30 + (noise3(t.p, 6.0, 225) - 0.5) * 0.16 + np.where(vein, 0.12, 0.0) - 0.10 * np.clip(back / 40.0, 0, 1)
    reach = 30.0 + 9.0 * np.abs(up / H - 0.5) * 2 + (dice(np.floor(up), int(t.name[5]) * np.ones(len(up)), seed=227) - 0.5) * 9
    hole = (noise3(t.p, 5.0, 229) > 0.86) & (back > 14)
    return k, [((back > reach) | hole, None, 0)]


def eyed(g, t, v):
    front = t.f == FACES.index('front'); x, y = t.local[:, 0], t.local[:, 1]; r = np.hypot(x, y)
    return v, [(front & (r < 3.9), MILK, 0.98 - r * 0.12), (front & (np.hypot(x - 0.2, y - 0.4) < 1.1), MILK, 0.05), (front & (np.abs(x + 1.5) < 0.6) & (np.abs(y + 1.5) < 0.6), MILK, 1.0)]


def rodded(g, t, v):
    ring = np.floor(t.local[:, 1] + 100).astype(int) % 6
    return v + np.where(ring == 0, -0.10, np.where(ring == 1, 0.06, 0.0)), []


def angler(only=None):
    f = Giant.of('AnglerModel.java')
    skin = Coat(DARK, round=0.50, contrast=1.0, rise=0.16, shade=0.36, lift=-0.05, grain=(8.0, 0.05), detail=gaping)
    f.coat(['jaw', 'rim', 'head', 'lip', 'temple', 'hump', 'body', 'flank', 'back', 'stalk', 'arm', 'hand', 'arch', 'chamfer', 'taper'], skin)
    f.coat(['nostril', 'wart', 'knob', 'eyelid', 'underlid'], skin.but(detail=None, lift=0.10))
    f.coat(['peak', 'thorn'], Coat(DEAD, round=0.4, contrast=0.9, rise=0.0, shade=0.26, lift=0.02, grain=(3.0, 0.06)))
    f.coat(['stake', 'post', 'inner', 'fang', r'under\d', 'tusk'], Coat(NEEDLE, round=0.3, contrast=0.4, rise=0.0, shade=0.0, grain=None, solid=False, detail=needled))
    f.coat(['fringe', 'forelock', 'beard'], Coat(DARK, solid=False, shade=0.0, grain=None, detail=fringed))
    f.coat('hair', Coat(MILK, solid=False, shade=0.0, grain=None, detail=fringed))
    f.coat('tassel', Coat(DARK, solid=False, shade=0.0, grain=(2.0, 0.05), lift=0.06))
    f.coat('cheek', Coat(DEAD, solid=False, shade=0.0, grain=None, detail=cheeked))
    f.coat('eye_', Coat(DARK, round=0.4, shade=0.1, lift=-0.1, detail=eyed, solid=False))
    f.coat('rod', skin.but(detail=rodded, lift=0.16, rise=0.0, solid=False)); f.coat(['line'], Coat(MILK, round=0.0, contrast=0.2, rise=0.0, shade=0.0, lift=0.10, grain=None, solid=False))
    f.coat('bulb', Coat(GOLD, round=0.3, contrast=0.4, rise=0.0, shade=0.0, lift=0.30, grain=None, solid=False))
    web = Coat(DARK, solid=False, shade=0.0, grain=None, lift=0.0, detail=webbed)
    f.coat(['web', 'crest', 'anal', r'sail_\d$'], web); f.coat(r'sail_\d\.1', Coat(DEAD, round=0.3, contrast=0.6, rise=0.0, shade=0.1, grain=(3.0, 0.05), solid=False))
    f.coat('finger', skin.but(detail=None, lift=0.12, solid=False)); f.coat('fan$', Coat(DARK, solid=False, shade=0.0, grain=None, detail=tailed)); f.coat(r'fan\.1', skin.but(detail=None, lift=0.04, solid=False))
    f.brush(only)
    return f


def tailed(g, t, v):
    """The tail: seven thick rays, the skin between them in rags."""
    y, z = t.local[:, 1], t.local[:, 2]; k = (y / (12.0 + z * 0.55)) * 3.0
    ray = np.abs(k - np.rint(k)) < 0.17; reach = 34.0 - 5.0 * np.abs(np.sin(k * np.pi)) - np.abs(k) * 1.5 + (dice(np.rint(k * 4) + 40, seed=231) - 0.5) * 7
    return 0.24 + z / 36.0 * 0.22 + np.where(ray, 0.13, 0.0) + (noise3(t.p, 5.0, 233) - 0.5) * 0.12, [((np.abs(k) > 3.2) | (z > reach) | (noise3(t.p, 5.0, 235) > 0.87) & ~ray & (z > 14), None, 0)]


# ================================================================ the fallen whale
WHALE = ramp('34384e', '565c76', '7f869c', 'a8aebb', 'cccfd0', 'e6e4d6', 'f7f2e0', 'fffdf4', n=26)
SILTED = ramp('24403f', '3a5f5a', '5a837a', '82a598', 'aac4b2', 'cedcc6', 'e8eeda', 'f8faee', n=26)
MOSS = ramp('0b2a30', '134347', '1e5f5f', '2f7f76', '4c9f8b', '78c0a2', 'aadcb8', n=18)


class Whole(Giant):
    """A body whose boxes share a place only with their own mirror image."""
    @staticmethod
    def kind(b):
        return (re.sub(r'left|right', '*', b.name), tuple(b.size))


def old_bone(g, t, v):
    """Bone that has lain for a very long time: grain along it, pores and long cracks, green where it lies in the silt, moss that has crept down from above."""
    p = t.p / 2.0; b = g.geo[t.name]; base = t.name.split('.')[0]
    a, c = noise3(p, 7.0, 21), noise3(p, 2.6, 22)
    q = t.local.copy(); q[:, int(np.argmax(b.size))] *= 0.16
    grain = noise3(q, 2.2, 301); v = v + (grain - 0.5) * 0.15
    long = t.local.copy(); long[:, int(np.argmax(b.size))] *= 0.30
    split = noise3(long, 5.0, 303) - 0.5
    v = v + np.where((np.abs(split) < 0.014) & (c < 0.56), -0.20, np.where((split >= 0.014) & (split < 0.034) & (c < 0.56), 0.06, 0.0))
    pore = (dice(np.floor(t.local[:, 0]), np.floor(t.local[:, 1]), np.floor(t.local[:, 2]), seed=305) > 0.955) & (c > 0.52)
    v = v + np.where(pore, -0.15, 0.0)
    edge = ((t.fx == 0) | (t.fx == t.fw - 1) | (t.fy == 0)) & (t.fw > 5) & (t.fh > 5)
    v = v + np.where(edge, 0.055, 0.0)
    layers = []
    if base.startswith('bone') and '.' not in t.name:                                    # the face of a vertebra: ring within ring, and spongy in the middle
        end = np.abs(t.n[:, 2]) > 0.7
        r = np.hypot(t.fx - (t.fw - 1) / 2.0, t.fy - (t.fh - 1) / 2.0)
        v = v + np.where(end & (np.floor(r + c * 1.5).astype(int) % 3 == 0), -0.10, 0.0) - np.where(end & (r < 3.4), 0.13, 0.0)
    low = a + (p[:, 1] - 15.0) * 0.05 > 0.86
    layers.append((low, SILTED, v - 0.05))
    if base.startswith('shell'):
        r = np.hypot(t.fx - (t.fw - 1) / 2.0, t.fy - (t.fh - 1) / 2.0); top = t.f == 0
        ribs = np.floor(np.where(top, np.arctan2(t.fy - (t.fh - 1) / 2.0, t.fx - (t.fw - 1) / 2.0) * 2.5, t.fx)).astype(int) % 2 == 0
        layers = [(np.ones(len(v), bool), BONE, v - 0.02 + np.where(ribs, 0.06, -0.06)), (top & (r < 1.3), HIDE, 0.08)]
        return v, layers
    if base == 'skull' or base.startswith('snout'):
        # the seams of its plates run to and fro
        x, z, top = t.local[:, 0], t.local[:, 2], t.n[:, 1] < -0.6
        zig = 1.6 * (np.abs((z * 0.5) % 4 - 2) - 1); seam = top & (np.abs(x - zig) < 0.8)
        zag = 1.8 * (np.abs((x * 0.5) % 4 - 2) - 1); seam |= top & (np.abs(z + 24 - zag - np.abs(x) * 0.25) < 0.8) if base == 'skull' else False
        v = v + np.where(seam, -0.17, 0.0)
        for i, (w, rp, val) in enumerate(layers): layers[i] = (w, rp, val + np.where(seam, -0.17, 0.0))
    creep = (t.n[:, 1] < -0.4) & (p[:, 1] < 6) & (a > 0.60) & (c > 0.42) | (t.n[:, 1] > -0.4) & (t.n[:, 1] < 0.5) & (p[:, 1] < 4) & (a > 0.72) & (c > 0.50)
    layers.append((creep, MOSS, 0.20 + (a - 0.58) * 1.2 + c * 0.45 + (dice(t.u, t.v, seed=307) - 0.5) * 0.14))
    if t.name == 'skull':
        # deep sockets, light at the lower rim, and at the bottom of each an ember still there
        side = np.abs(t.n[:, 0]) > 0.7; z, y = t.local[:, 2] + 27.5, t.local[:, 1] + 1.5
        r = np.hypot(z / 10.0, y / 7.6)
        layers.append((side & (r < 1.24), WHALE, 0.46 + np.clip(y / 8.0, -1, 1) * 0.40))
        layers.append((side & (r < 1.0), HIDE, 0.34 - (1.0 - r) * 0.10 + 0.14 * (y > 2.5)))
        layers.append((side & (r < 0.78), HIDE, 0.06 + 0.05 * (y > 2)))
        d = np.hypot(z - 0.5, y - 0.5)
        layers.append((side & (d < 2.6), GOLD, 0.40)); layers.append((side & (d < 1.6), GOLD, 0.72)); layers.append((side & (d < 0.8), GOLD, 1.0))
    return v, layers


def freckles(t):
    """The stars it had in its hide have gone into its bones: one sees them when it sings. Gives back what shines, and how."""
    y = t.p[:, 1] / 2.0; a, b = t.fx // 8, t.fy // 8
    one = dice(a, b, t.f, np.full(len(a), sum(ord(c) for c in t.name)), seed=309)
    cx, cy = 1 + np.floor(dice(a, b, t.f + 7, seed=311) * 6), 1 + np.floor(dice(a, b, t.f + 9, seed=313) * 6)
    dx, dy = np.abs(t.fx % 8 - cx), np.abs(t.fy % 8 - cy); ok = (y < 10) & (t.f != 1)
    return [(ok & (one < 0.13) & (dx + dy == 1), (54, 78, 120)), (ok & (one < 0.13) & (dx + dy == 0), (236, 242, 255)), (ok & (one >= 0.13) & (one < 0.34) & (dx + dy == 0), (110, 150, 214))]


def mossy(g, t, v):
    """A pad of moss, thick at the top and hanging over the edge in threads; here and there a flower no larger than a grain."""
    p = t.p / 2.0; top = t.n[:, 1] < -0.6
    n = noise3(p, 2.0, 315) * 0.6 + noise3(p, 0.8, 317) * 0.4
    k = 0.22 + n * 0.50 + np.where(top, 0.12, 0.0) - np.where(t.f >= 2, 0.05 * t.fy, 0.0)
    one = dice(t.fx, t.fy, t.f, seed=319)
    thread = (t.f >= 2) & (t.fy >= t.fh - 1 - np.floor(dice(t.fx, t.f, seed=321) * 2.6)) & (dice(t.fx, t.f, seed=323) > 0.35)
    return v, [(np.ones(len(v), bool), MOSS, k), (top & (one > 0.988), GOLD, 0.95), (thread, None, 0)]


def blades(w, h, seed, tall, tips=None):
    """Grass that rises from the foot of a sheet and leans apart: {(x, y): (r, g, b)}, and what of it shines."""
    leaf = [tuple(int(v) for v in c) for c in ramp('0b2f35', '124a4c', '1c6864', '2e8a7e', '4bab90', '7bcda6', 'b6e9be', n=14)]
    got, lit = {}, {}; r = lambda *k: float(dice(*[np.array([q]) for q in k], seed=seed)[0]); n = max(5, w // 3)
    for i in range(n):
        x0 = 1.5 + (w - 4) * (i + 0.5) / n + (r(i, 1) - 0.5) * 2.6
        hi = int(h * tall * (0.55 + 0.45 * r(i, 2)) * (1.0 - 0.28 * abs(x0 - w / 2) / (w / 2))); lean = (x0 - w / 2) / (w / 2) * 5.0 + (r(i, 3) - 0.5) * 4.0
        for k in range(hi):
            f = k / max(1, hi - 1); x = int(round(x0 + lean * f * f)); y = h - 1 - k; wide = 3 if f < 0.35 else 2 if f < 0.78 else 1
            for j in range(wide):
                if 0 <= x + j < w and 0 <= y: got[x + j, y] = leaf[max(0, min(13, int(1.0 + f * 9.5 + (1.6 if j == 0 else 0.0 if j == 1 else -1.6))))]
        if tips and hi > h * 0.45 and r(i, 4) < 0.8:
            x, y = int(round(x0 + lean)), h - hi
            form = ((0, -1, 1), (-1, 0, 1), (1, 0, 1), (0, 0, 0), (0, 1, 1), (0, 2, 2)) if r(i, 5) < 0.6 else ((0, 0, 0), (0, 1, 1), (0, 2, 2)) if r(i, 5) < 0.8 else ((-1, 0, 1), (0, 0, 0), (1, 0, 1), (-2, 1, 2), (2, 1, 2), (0, 1, 1), (0, 2, 1), (0, 3, 2))
            for dx, dy, c in form:
                if 0 <= x + dx < w and 0 <= y + dy < h: got[x + dx, y + dy] = tips[c]; lit[x + dx, y + dy] = tips[c]
    return got, lit


def ribbon(w, h, i):
    """A strand of weed that hangs down, with leaves to the left and to the right of it by turns."""
    green = [tuple(int(v) for v in c) for c in ramp('0a272b', '103f42', '185a56', '267664', '43956f', '78b985', n=12)]; got = {}
    for y in range(h):
        c = w / 2.0 - 0.5 + math.sin(y * 0.27 + i) * 1.8
        for x in range(w):
            if abs(x - c) < 1.0: got[x, y] = green[max(0, min(11, int(6 - y * 0.12 + (1 if x < c else 0))))]
        if y % 4 == 1 and y < h - 3:
            s = 1 if (y // 4 + i) % 2 else -1
            for k in range(1, 5):
                for d in range(-1 if k in (2, 3) else 0, 2 if k < 4 else 1):
                    x, yy = int(round(c + s * k)), y + d + k // 3
                    if 0 <= x < w and 0 <= yy < h: got[x, yy] = green[max(0, min(11, int(8 - y * 0.10 - abs(d) * 1.6 - k * 0.3)))]
    return got


def fallen_whale():
    f = Whole.of('FallenWhaleModel.java'); W, H = f.w, f.h
    plant = [n for n in f.geo if n.startswith(('weed', 'sprig', 'bloom')) or n.startswith('tuft') and '.' in n]
    pads = [n for n in f.geo if n.startswith('moss') or n.startswith('tuft') and '.' not in n]
    bone = Coat(WHALE, round=0.55, contrast=0.95, rise=0.16, shade=0.42, lift=0.05, grain=(10.0, 0.08), detail=old_bone)
    for n in sorted(f.geo): f.stuff[n] = Coat(MOSS, solid=False, shade=0.0, grain=None) if n in plant or n.startswith('comb') else Coat(MOSS, round=0.3, contrast=0.8, rise=0.0, shade=0.3, grain=None, solid=False, detail=mossy) if n in pads else bone
    f.brush()
    img, glow = f.img, np.zeros((H, W, 4), dtype=np.uint8)
    for n in f.geo:
        t = f.texels(n)
        if n in plant or n in pads or n.startswith('comb') or not len(t.u): continue
        t.name = n
        shine = freckles(t)
        if n == 'skull':
            side = np.abs(t.n[:, 0]) > 0.7; d = np.hypot(t.local[:, 2] + 27.0, t.local[:, 1] + 1.0)
            shine += [(side & (np.hypot((t.local[:, 2] + 27.5) / 10.0, (t.local[:, 1] + 1.5) / 7.6) < 1.0), (0, 0, 0)), (side & (d < 2.6), (120, 66, 24)), (side & (d < 1.6), (214, 140, 60)), (side & (d < 0.8), (255, 242, 196))]
        for where, c in shine:
            glow[t.v[where], t.u[where]] = c + (255,) if c != (0, 0, 0) else (0, 0, 0, 0)
    tips, blue = [(255, 240, 184), (246, 210, 136), (216, 154, 80)], [(244, 251, 255), (184, 220, 255), (122, 168, 240)]
    for n in plant + [k for k in f.geo if k.startswith('comb')]:
        b = f.geo[n]; base = re.match(r'[a-z]+', n).group(0); i = int(re.search(r'\d+', n).group(0)) if re.search(r'\d', n) else 0
        faces = ('front',) if b.size[2] == 0 else ('right',); made = None
        for face in faces:
            x0, y0, w, h = f.faces(n)[face]
            if made is None:
                if base == 'weed': made = (ribbon(w, h, i), {})
                elif base.startswith('comb'):
                    # what is left of the sieve: plates like the teeth of a comb, frayed, some of them gone
                    made = ({}, {})
                    for x in range(w):
                        gone = dice(np.array([x // 3]), seed=331)[0] < 0.14; long = h * (0.60 + 0.40 * dice(np.array([x // 3]), seed=333)[0]) - (x % 3 == 2) * 1.0
                        for y in range(h):
                            if not gone and x % 3 < 2 and y < long: made[0][x, y] = tuple(int(v) for v in DEAD[max(0, min(19, int(13 - y * 0.62 + (2 if x % 3 == 0 else 0))))])
                else: made = blades(w, h, 40 + i * 7 + (3 if n.endswith('.1') and base != 'tuft' or n.endswith('.2') else 0), 0.98 if base == 'tuft' else 0.78, tips if base == 'tuft' else blue if base == 'bloom' else None)
            img[y0:y0 + h, x0:x0 + w] = 0
            for which, to, dim in ((made[0], img, 1.0), (made[1], glow, 0.66)):
                for (x, y), c in which.items():
                    to[y0 + y, x0 + (x if face in ('front', 'left') else w - 1 - x)] = tuple(int(q * dim) for q in c[:3]) + (255,)
    f.save('fallen_whale')
    Image.fromarray(glow, 'RGBA').save(os.path.join(OUT, 'fallen_whale_glow.png'), optimize=True)
    return f


# ---------------- what is seen in its windows: rooms in which somebody is still up; and the same rooms when it has noticed one, and they have all come up to the glass
ROOMS = [
    # a lamp over a table, and one chair drawn back
    """cC...#...Cc
cC..lll..Cc
c..lllll..c
c....L....c
c.........c
...........
...........
...........
...........
...........
.#.........
.#..#######
.###..#..#.
.#.#..#..#.
.#.#..#..#.""",
    # somebody reads, and has forgotten the time
    """...........
...........
.lll.......
llLll......
..#........
..#...##...
..#..####..
..#..####..
..#...##..#
..#..#####.
..#.bb####.
..#.bb#####
..#...#####
..#.#######
.###.##.##.""",
    # a cat on the sill
    """cC.......Cc
cC.......Cc
c.........c
c.........c
...........
...........
...#.#.....
...###.....
...###.....
....##.....
...####....
...####..#.
...#####.#.
...#######.
bbbbbbbbbbb""",
    # a plant in a pot, a curtain half drawn
    """cCcC.......
cCcC.......
cCcC.....g.
cCcC...g.gg
cCcC..gg.g.
cCc....ggg.
cCc...g.gg.
cC...ggggg.
cC....gggg.
cC......g..
cC.....pppp
cCc....pppp
cCc.....pp.
cCcC....pp.
bbbbbbbbbbb""",
    # a tall clock
    """...........
...###.....
..#####....
..#LLL#....
..#L#L#....
..#LLL#....
..#####....
...###.....
...#L#.....
...#L#...#.
...#L#...#.
...#L#...#.
...###...##
..#####..##
..#####..##""",
    # two at a table, who do not speak
    """....lll....
...lllll...
.....L.....
...........
...........
.##.....##.
###.....###
###.....###
.#.......#.
###.....###
####...####
###########
##..#.#..##
##..#.#..##
##..#.#..##""",
    # someone stands with their back to one
    """...........
...........
....###....
...#####...
...#####...
...#####...
....###....
..#######..
.#########.
.#########.
.##.###.##.
.##.###.##.
.##.###.##.
....###....
....###....""",
    # a blind, let down
    """bbbbbbbbbbb
...........
bbbbbbbbbbb
...........
bbbbbbbbbbb
...........
bbbbbbbbbbb
...........
bbbbbbbbbbb
...........
bbbbbbbbbbb
...........
bbbbbbbbbbb
...........
..........."""]
FACES_ = [
    """cC.......Cc
cC..###..Cc
c..#####..c
c..#####..c
...#####...
...#####...
....###....
..#######..
.#########.
###########
###########
###########
###########
###########
###########""",
    """...........
......###..
.....#####.
.....#####.
.....#####.
......####.
.......##..
....#######
.#.########
###########
###########
###########
.##########
...########
...########""",
    """cC.......Cc
cC..##...Cc
c..####...c
c..####...c
...####....
....##.....
..######...
.########.#
.######.###
#######.###
########.##
########.##
########.##
########.##
bbbbbbbbbbb""",
    """cCcC.......
cCcC.......
cCcC..##...
cCc..####..
cCc..####..
cCc..####..
cC....##...
cC..#######
cC.########
cC.########
cC.########
cCc########
cCc########
cCcC#######
bbbbbbbbbbb""",
    """...........
...........
...........
..###......
.#####.....
.#####.....
.#####.....
..###......
.######....
########.#.
########.##
###########
###########
########.##
########.##""",
    """...........
..##...##..
.####.####.
.####.####.
.####.####.
..##...##..
.####.####.
###########
###########
###########
###########
###########
###########
###########
###########""",
    """...........
....###....
...#####...
...#####...
...#####...
....###....
.#.#####.#.
###########
###########
.#########.
..#######..
..#######..
..#######..
..#######..
..#######..""",
    """bbbbbbbbbbb
...........
bbbbbbbbbbb
...........
bbbb...bbbb
...#####...
..##LLL##..
..#LL#LL#..
..##LLL##..
...#####...
bbbb...bbbb
...........
bbbbbbbbbbb
...........
bbbbbbbbbbb"""]
# in the lesser ones there is room for less
SMALL = ["""c.....c
..lll..
.......
.......
.......
...##..
..####.
...##..
..####.
.######""", """.......
.#.....
.##....
.###...
.####..
.####.#
.####.#
.#####.
bbbbbbb
bbbbbbb""", """cCc....
cCc..g.
cC..ggg
cC...g.
c...ggg
c....g.
c...ppp
cC..ppp
cCc..p.
bbbbbbb""", """.......
...l...
..lll..
.......
.......
.......
.......
#######
.#...#.
.#...#."""]
SMALL_ = ["""c.....c
...##..
..####.
..####.
...##..
.######
#######
#######
#######
#######""", """.......
.##....
####...
####...
.##....
#####..
#####..
#####..
#####..
bbbbbbb""", """cCc....
cC.##..
c.####.
c.####.
c..##..
c######
c######
c######
c######
bbbbbbb""", """.......
..###..
.#####.
.#####.
..###..
#######
#######
#######
#######
#######"""]


def panes():
    """passing_windows.png: eight rooms, a row of them as they are and a row as they are when it has noticed one; beneath, four lesser ones, and those in which one sees no more than that there is light."""
    glow = [rgb(c)[:3] for c in ('c07a34', 'd6924a', 'e8ac5c', 'f4c476', 'fbd992', 'ffe9b4')]
    pal = {'#': rgb('2a160e'), 'l': rgb('fff3c8'), 'L': rgb('fffdf0'), 'c': rgb('8a4f34'), 'C': rgb('6a3826'), 'g': rgb('4a5a2e'), 'p': rgb('7a3f28'), 'b': rgb('8c5c36')}
    im = Image.new('RGBA', (128, 64), (0, 0, 0, 0)); px = im.load()
    def lay(rows, x0, y0, cross, dim=0.0):
        rows = rows.split('\n'); h, w = len(rows), len(rows[0])
        lamps = [(x, y) for y, r in enumerate(rows) for x, c in enumerate(r) if c in 'lL'] or [(w * 0.5, h * 0.35)]
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if cross and (y == 0 and x in (0, 1, w - 2, w - 1)): continue                       # its corners are round
                far = min(math.hypot(x - a, y - b) for a, b in lamps) / math.hypot(w, h)
                q = glow[max(0, min(5, int(5.4 - far * 7.5 - dim)))] if c == '.' else pal[c][:3]
                if c in 'cC': q = tuple(int(v * (1.25 - far * 0.6)) for v in q)
                if cross and (x == w // 2 or y == h // 3): q = tuple(int(v * 0.34 + a * 0.66) for v, a in zip(q, (58, 40, 28)))
                px[x0 + x, y0 + y] = tuple(min(255, int(v)) for v in q) + (255,)
    for k in range(8):
        lay(ROOMS[k], k * 16, 0, True); lay(FACES_[k], k * 16, 16, True, 0.6)
        lay(SMALL[k % 4], k * 16, 32, True); lay(SMALL_[k % 4], k * 16, 48, True, 0.6)
        for row, who in ((32, False), (48, True)):
            for y in range(6):
                for x in range(5):
                    bar = x == 2 or y == 2; there = who and (1 <= x <= 3 and y >= 1 if k % 2 else x >= 2 and y >= 2) or not who and k % 3 == 1 and x < 2 and y > 3
                    q = (42, 22, 14) if there else (110, 72, 42) if bar else glow[4 if y < 3 else 3]
                    px[k * 16 + 8 + x, row + y] = tuple(q) + (255,)
            for y in range(4):
                for x in range(3): px[k * 16 + 8 + x, row + 8 + y] = ((42, 22, 14) if who and y > 1 and x == k % 3 else glow[4 - (y > 1)]) + (255,)
            for y in range(2):
                for x in range(2): px[k * 16 + 13 + x, row + 8 + y] = glow[4] + (255,)
    im.save(os.path.join(OUT, 'passing_windows.png'), optimize=True)
    return im


EVERY = {'passing': lambda: passing().save('passing'), 'windows': panes, 'angler': lambda: angler().save('angler'), 'whale': fallen_whale}


def every(want=()):
    for name, f in EVERY.items():
        if not want or name in want:
            f()


if __name__ == '__main__':
    every(sys.argv[1:])
