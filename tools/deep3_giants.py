"""Insomnia, painted a texel to a sixteenth of a block: python3 tools/deep3_giants.py [insomnia]     (the model: InsomniaModel in deep/client/model; how a coat is laid: deep2_giants.py)

The wings are one picture each, though they are drawn in strips: what is on them goes by where a texel lies on the wing and not by which strip it is on. Their outlines are told here, and
nowhere else; so are the sizes of the eyes. Where the eyes are is read from the model."""
import math, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
import deep2_giants as D
from deep2_giants import Coat, Giant, ramp, dice
from form import FACES, noise3

# ================================================================ the wings: outlines (x out from the shoulder, z backwards), and in how many strips each bends
def curve(pts):
    xs, ys = [p[0] for p in pts], [p[1] for p in pts]
    n = len(xs); h = [xs[i + 1] - xs[i] for i in range(n - 1)]; d = [(ys[i + 1] - ys[i]) / h[i] for i in range(n - 1)]
    t = [d[0]] + [0 if d[i - 1] * d[i] <= 0 else 2 * d[i - 1] * d[i] / (d[i - 1] + d[i]) for i in range(1, n - 1)] + [d[-1]]
    def at(x):
        x = np.clip(np.asarray(x, dtype=float), xs[0], xs[-1]); i = np.clip(np.searchsorted(xs, x, side='right') - 1, 0, n - 2)
        X, Y, H_, T_ = (np.array(q, dtype=float) for q in (xs, ys, h, t)); s = (x - X[i]) / H_[i]
        return (2 * s ** 3 - 3 * s * s + 1) * Y[i] + (s ** 3 - 2 * s * s + s) * H_[i] * T_[i] + (-2 * s ** 3 + 3 * s * s) * Y[i + 1] + (s ** 3 - s * s) * H_[i] * T_[i + 1]
    return at


FORE = dict(cuts=[0, 40, 80, 118, 154, 188], lead=curve([(0, -13), (30, -25), (70, -38), (110, -46), (150, -47), (174, -41), (184, -33), (188, -26)]),
            trail=curve([(0, 30), (18, 50), (48, 64), (80, 70), (108, 68), (134, 58), (156, 40), (172, 18), (183, -6), (188, -20)]), root=(14.0, -10.0, -7.0))
HIND = dict(cuts=[0, 36, 70, 100, 128], lead=curve([(0, -4), (40, 4), (80, 16), (110, 36), (124, 56), (128, 66)]),
            trail=curve([(0, 58), (16, 90), (36, 110), (58, 120), (82, 117), (102, 104), (118, 86), (128, 70)]), root=(13.0, -7.0, 5.0))
SIZES = {'x': 26, 'l': 17, 'm': 12, 's': 8}


def edge(w, x):
    """From where to where the wing goes at x, with its scalloped hem."""
    x = np.asarray(x, dtype=float)
    return w['lead'](x), w['trail'](x) + 2.6 * np.abs(np.sin(x * math.pi / 19.0)) * (0.35 + 0.65 * np.minimum(1.0, x / 40.0))


D.BODIES['InsomniaModel.java'] = ('.*', r'fore\d|hind\d|.*ball|.*iris|.*lid|.*vein|train|feeler|horn|tuft|link|watch|brush|over|under|coil|foot|shin')

FUR = ramp('16131f', '28243a', '433e58', '67627d', '908b9f', 'b8b3bd', 'd9d4d5', 'f0ebe4', 'fdf9f0', n=26)
ASH = ramp('17111d', '291f33', '40324b', '5b4a63', '78667b', '988692', 'b8a9ab', 'd6cbc4', 'efe7da', n=26)
PLUM = ramp('0d0913', '1a1124', '2a1b38', '3e2a4e', '563f66', '745a80', '957b9b', 'b8a2b6', n=22)
SAND = ramp('2a1c14', '4d3521', '7a5733', 'a87f4c', 'cfa96e', 'ead09a', 'faeccb', n=18)
INK = ramp('07050b', '0f0b16', '1a1322', '2a2033', n=8)
LAMP = ramp('5a3412', '94591c', 'd0892e', 'f2b950', 'ffdf86', 'fff4bd', 'fffdec', n=18)
WHITE = ramp('5c4f5e', '8a7b86', 'b9acae', 'ddd4cd', 'f3ede2', 'fffcf4', n=16)
BLOOD = ramp('5a1f2a', '8e3640', 'be5f5e', 'dd9288', n=10)
ICE = ramp('0b2230', '134257', '1f6d84', '37a0b0', '6bd0d2', 'b4f0e8', 'f0fffb', n=18)
BRUISE = ramp('1d1220', '35203a', '523453', '735070', '967491', 'b898ae', n=16)
BRASS = ramp('20150c', '46301a', '7a5526', 'b3823a', 'dfb560', 'f8e0a0', n=16)


def hairs(t, along, across, seed, long_=9.0, deep=0.16):
    """Fur: single strokes that lie the way it grows, each a little lighter or darker than the next, and thinner than long."""
    col = np.floor(across).astype(int); off = dice(col, seed=seed) * long_
    stroke = np.floor((along + off) / long_)
    one = dice(col, stroke, seed=seed + 1); at = ((along + off) / long_) - stroke
    return (one - 0.5) * deep * 2 + (at - 0.5) * deep * 0.8


def eyes(g, wing):
    """Where the eyes of a wing are, and half of how wide each is."""
    out = []
    for n, b in g.geo.items():
        m = re.match(wing + r'ball(\w)_left', n)
        if m: out.append((b.T[0], b.T[2], SIZES[m.group(1)] / 2, m.group(1)))
    return out


def winged(g, t, v):
    name = 'fore' if t.name.startswith('fore') else 'hind'; W = FORE if name == 'fore' else HIND
    x, z = np.abs(t.p[:, 0]) - W['root'][0], t.p[:, 2] - W['root'][2]
    a, b = edge(W, x); hem = b - z; lead = z - a; far = np.hypot(x, z - 12); span = W['cuts'][-1]
    # the hem beyond which there is nothing; the outermost texels are a fringe
    tip = np.where(x > span - 9, np.hypot(x - span, 0), 99)
    fringe = np.floor(x * 0.5).astype(int) % 2 == 0
    cut = (hem < np.where(fringe, 1.2, 0.0)) | (lead < 0) | (x > span) | (x < -0.5)
    wob = (noise3(np.stack([x, z, x * 0], 1), 17.0, 3) - 0.5) * 9.0
    q = np.clip(far / (span * 0.62), 0, 1.4)
    # from the root outwards: plum fur, then ashes, then a pale band, then ashes again that lighten to the hem
    v = 0.40 + 0.10 * np.sin(q * 3.0) + (noise3(np.stack([x, z, x * 0], 1), 7.0, 5) - 0.5) * 0.12
    # scales lie on it in rows across the way it grows: rows a texel apart hardly to be seen
    v = v + (dice(np.floor(x), np.floor(z), seed=8) - 0.5) * 0.045
    # veins run out from the shoulder and part from one another
    ang = np.arctan2(z - (6 if name == 'fore' else 18), x + 26.0); k = ang * (13.0 if name == 'fore' else 10.0) + 0.35 * np.sin(x / 38.0)
    vein = np.abs(k - np.rint(k)) * far / (13.0 if name == 'fore' else 10.0)
    v = v - np.where(vein < 0.55, 0.10, 0.0) + np.where((vein >= 0.55) & (vein < 1.5), 0.035, 0.0)
    layers = []
    root = q * 1.0 + wob * 0.006
    deep = root < 0.30
    layers.append((deep, PLUM, 0.42 + (v - 0.45) * 0.9 + hairs(t, x, z, 21, 11.0, 0.12) + 0.28 * np.clip((root - 0.16) / 0.14, 0, 1)))
    layers.append(((root >= 0.30) & (root < 0.318), INK, 0.5)); layers.append(((root >= 0.318) & (root < 0.345), SAND, 0.66 + (v - 0.45) * 0.5))
    # the band along the hem: a dark line that goes in bows, a pale one, and a row of dark crescents, one to each scallop
    bow = 3.4 * np.abs(np.sin(x * math.pi / 19.0)) + wob * 0.35
    h = hem + (0 if name == 'fore' else 0)
    line = h - 27 - bow
    outer = line < 0
    layers.append((outer, ASH, 0.60 + 0.26 * np.clip(1 - h / 27.0, 0, 1) + (v - 0.45) * 0.55))
    layers.append((np.abs(line) < 1.1, INK, 0.55)); layers.append(((line < -1.1) & (line > -3.6), ASH, 0.92 + (v - 0.45) * 0.3)); layers.append(((line < -3.6) & (line > -4.8), SAND, 0.55))
    c = (x % 19.0) - 9.5; moon = (np.hypot(c / 1.15, h - 4.2) < 4.6) & (np.hypot(c / 1.15, h - 1.6) > 4.9) & (h > 2)
    layers.append((moon, PLUM, 0.30)); layers.append((h < 2.2, PLUM, 0.44 + 0.2 * fringe))
    # the fore edge of it is furred and pale
    layers.append(((lead < 6.5) & (x < span - 12), FUR, 0.62 + hairs(t, x, z, 31, 9.0, 0.12) - 0.04 * lead))
    if name == 'fore':
        # at the tip a smudge like the head of a snake, as such moths have
        s = np.hypot((x - 170) / 11.0, (z + 24) / 9.0)
        layers.append((s < 1.0, SAND, 0.72 - 0.35 * s)); layers.append((np.hypot((x - 172) / 3.4, (z + 27) / 3.0) < 1.0, INK, 0.3))
    # about each eye there are rings, as on the wings of those that wish to be taken for owls
    for ex, ez, r, kind in eyes(g, name):
        dx, dz = t.p[:, 0] - ex, t.p[:, 2] - ez; d = np.hypot(dx, dz) - r
        k = {'x': 1.35, 'l': 1.0, 'm': 0.75, 's': 0.55}[kind]; lit = (dx * -0.4 + dz * -0.9) / np.maximum(d + r, 1)
        near = d < 9 * k
        if not near.any(): continue
        layers.append((near & (d >= 6.4 * k), ASH, 0.70 + 0.08 * lit)); layers.append(((d >= 4.6 * k) & (d < 6.4 * k), PLUM, 0.34 + 0.10 * lit))
        layers.append(((d >= 2.2 * k) & (d < 4.6 * k), SAND, 0.66 + 0.20 * lit)); layers.append((d < 2.2 * k, INK, 0.35 + 0.15 * lit))
    layers.append((cut, None, 0))
    return v, layers


def trained(g, t, v):
    """The two ribbons that hang from her hind wings: narrow, pale down the middle, and wider again at the end."""
    n = int(t.name[5]); L = [28, 30, 32][n]; s = (t.local[:, 2] - t.local[:, 2].min()); along = sum([28, 30][:n]) + s - (8 if n == 0 else 0)
    x = np.abs(t.local[:, 0]); tw = 3.6 * np.sin(along / 9.0) * 0
    half = 8.4 - 3.6 * np.clip(along / 46.0, 0, 1) + np.clip((along - 58) / 16.0, 0, 1) * 5.2 - np.clip((along - 76) / 13.0, 0, 1) ** 2 * 10.0 + 0.5 * np.sin(along * 0.9)
    v = 0.62 - 0.05 * x + (noise3(t.p, 5.0, 9) - 0.5) * 0.12 - np.where(x < 0.8, 0.14, 0.0)
    end = np.hypot(t.local[:, 0] / 4.6, (along - 73) / 5.6)
    return v, [(half - x < 1.4, PLUM, 0.36), (end < 1.25, INK, 0.4), (end < 1.0, SAND, 0.62), (end < 0.55, INK, 0.2), (x > half, None, 0)]


def furry(way, ends=None, stripe=None, seed=1):
    """A coat of hair. way: along which axis it lies (0 x, 1 y, 2 z of the box); ends: how much lighter it is towards its ends; stripe: a function that darkens."""
    def d(g, t, v):
        f = t.f; q = t.local
        along = q[:, way]; side = np.where(np.isin(f, (0, 1)), q[:, 0] if way != 0 else q[:, 2], np.where(np.isin(f, (2, 4)), q[:, 1] if way != 1 else q[:, 2], q[:, 0] if way != 0 else q[:, 1]))
        v = v + hairs(t, along + 40, side + 100, seed + 10, 7.0, 0.13)
        if ends is not None:
            lo, hi = along.min(), along.max(); s = (along - lo) / max(1e-6, hi - lo); v = v + ends * (s - 0.5)
        return (v, []) if stripe is None else stripe(g, t, v)
    return d


def breast(g, t, v):
    # a dark line down the back, and darker flanks: the pattern of the one the plane of dreams knows is on nobody's back but hers
    x, z = np.abs(t.p[:, 0]), t.p[:, 2]; up = t.n[:, 1] < -0.5
    return v, [(up & (x < 2.6 + 0.8 * np.sin(z * 0.7)), PLUM, 0.40 + (v - 0.5) * 0.6), (up & (np.abs(x - 7.5 - 0.10 * z) < 1.3), PLUM, 0.52 + (v - 0.5) * 0.6)]


def tufted(g, t, v):
    # white at the ends, dark at the root, and the ends are ragged
    q = t.local; L = [15, 17, 17][int(t.name[4])] + 3; s = -q[:, 1] / L
    v = 0.30 + 0.62 * np.clip(s, 0, 1) ** 0.8 + (v - 0.5) * 0.45 + hairs(t, q[:, 1] + 40, np.where(np.isin(t.f, (2, 4)), q[:, 2], q[:, 0]) + 60, 41, 8.0, 0.12)
    layers = [(s < 0.16, PLUM, 0.42 + (v - 0.4) * 0.5)]
    if t.name.endswith('.1'): layers.append((((np.floor(q[:, 0] + 60).astype(int) % 3 == 1) & (s > 0.93)) & ~np.isin(t.f, (0, 1)), None, 0))
    return v, layers


def faced(g, t, v):
    """The face: feathers that stand out like rays from about each eye, cream at the rim, dusky by the eye."""
    q = t.p; front = t.n[:, 2] < -0.5
    layers = []
    X, Y = np.abs(q[:, 0]) - 11.0, q[:, 1] + 4.0
    d = np.hypot(X, Y); a = np.arctan2(Y, X); ray = dice(np.floor(a * 9.0 + 40), np.floor(d / 5.0), seed=3) - 0.5
    v = v + ray * 0.12 + 0.05 * np.clip((d - 9) / 6.0, 0, 1)
    # under the eyes it is as under the eyes of anybody who has not slept
    low = np.clip((Y - 1.0) / 6.0, 0, 1) * np.clip(1.0 - np.abs(X) / 13.0, 0, 1)
    layers.append((front & (d < 9.8 + 1.4 * ray + 3.4 * low), BRUISE, 0.36 + 0.036 * d + ray * 0.12 + 0.18 * (Y < 0)))
    # the rim of the disc is drawn round with a dark line, as with a pencil
    if t.name.startswith('disc'): layers.append((front & (d > 12.1) & (X > -10.4), PLUM, 0.62 + 0.1 * ray)); layers.append((~front, FUR, 0.50 + (v - 0.5) * 0.7))
    return v, layers


def orb(g, t, v):
    b = g.geo[t.name]; q = t.local; r = np.hypot(q[:, 0], q[:, 1]); a = np.arctan2(q[:, 1], q[:, 0])
    v = 0.86 - 0.05 * r + (0.10 * (-q[:, 1] / 6.0))
    vein = (np.abs(np.sin(a * 5.5 + 0.7 * np.sin(r * 1.1))) < 0.15) & (r > 5.2)
    return v, [(vein, BLOOD, 0.80), (r > 8.2, PLUM, 0.30)]


def irised(g, t, v):
    """An iris with a black middle and a spot of light in it; a ring of dark about it. Its corners are cut."""
    q = t.local; w = max(t.size[0], 1); flat = t.name.startswith('iris')                       # (her own look out of her face, those on the wings up and down)
    x, y = q[:, 0], q[:, 1] if flat else q[:, 2]
    r = np.hypot(x, y) / (w / 2.0); a = np.arctan2(y, x); ray = dice(np.floor(a * 5 + 30), seed=5) - 0.5
    v = 0.92 - 0.55 * np.abs(r - 0.62) + ray * 0.22 + 0.12 * (y > 0)
    pupil = 0.44 if w > 6 else 0.5
    side = np.isin(t.f, (2, 3, 4, 5)) if not flat else ~np.isin(t.f, (3, 5))
    spark = (np.abs(x + w * 0.16) < (1.0 if w > 9 else 0.6)) & (np.abs(y + w * 0.16) < (1.0 if w > 9 else 0.6))
    return v, [(r > 0.86, ICE, 0.16), (r < pupil, INK, 0.0), (spark, WHITE, 1.0), ((r > 1.02) | side, None, 0)]


def balled(g, t, v):
    """The white of an eye on the wing, not white: it has been awake too long."""
    q = t.local; w = t.size[0]; x, y = q[:, 0], q[:, 2]; r = np.hypot(x, y) / (w / 2.0); a = np.arctan2(y, x)
    v = 0.94 - 0.42 * r ** 2.2 - 0.06 * (y < 0)
    n = 5 if w < 12 else 9; vein = (np.abs(np.sin(a * n / 2.0 + 1.1 * np.sin(r * 4.0))) < (0.22 if w < 12 else 0.15)) & (r > 0.60)
    side = np.isin(t.f, (2, 3, 4, 5))
    return v, [(vein, BLOOD, 0.92 - 0.2 * r), (r > 0.88, PLUM, 0.24), ((r > 1.03) | side, None, 0)]


def lidded(g, t, v):
    """What comes down over an eye on the wing: skin of the wing, a fold in it, and lashes along the end where it meets the other."""
    q = t.local; w = t.size[0]; x, y = q[:, 0], q[:, 2]; c = w / 2.0; r = np.hypot(x, y - c) / c
    v = 0.56 + 0.18 * np.cos((y - c * 0.8) / c * 1.5) + (dice(np.floor(x), np.floor(y / 2), seed=9) - 0.5) * 0.06
    fold = np.abs(y - c * 0.62 + 0.10 * x * x / c) < 0.7; meet = c * 1.32 - 0.34 * x * x / c; lash = np.abs(y - meet) < 0.75
    hair = (y > meet) & (y < meet + (2.6 if w > 14 else 1.8)) & (np.floor(x + 60).astype(int) % 2 == 0) & (np.abs(x) < c * 0.8)
    side = np.isin(t.f, (2, 3, 4, 5))
    return v, [(fold, BRUISE, 0.42), (r > 0.88, PLUM, 0.42), (lash | hair, INK, 0.3), ((r > 1.0) | side, None, 0)]


def covered(g, t, v):
    """Her own lids: heavy, dusky, creased where they fold."""
    q = t.local; up = t.name.startswith('over')
    y = q[:, 1] if up else 0 - q[:, 1]
    v = 0.55 + (v - 0.5) * 0.5 - 0.02 * np.abs(q[:, 0]) + np.where(np.floor(y) % 3 == 1, -0.09, 0.0)
    return v, [(t.name.endswith('.1') | ((t.fy == t.fh - 1) & (t.f == 3)) & up, INK, 0.4)]


def bagged(g, t, v):
    q = t.local
    return 0.40 + 0.05 * q[:, 1] + (v - 0.5) * 0.4 - np.where((q[:, 1] > 3) & (q[:, 1] < 4.2), 0.16, 0.0), []


def combed(g, t, v):
    """A feeler: a stalk with teeth to both sides, like a comb, the longest in the middle."""
    if 0 not in t.size: return v + 0.04 * (np.floor(t.local[:, 1]) % 3 == 0), []
    q = t.local; h = t.size[1]; s = -q[:, 1] / h; n = {'r': 0, 'b': 1, 'c': 2}[t.name.split('_')[0][-1]]; far = (n + np.clip(s, 0, 1)) / 3.0
    wide = 10.5 * np.sin(np.pi * np.clip(far * 0.92 + 0.06, 0, 1)) ** 0.7
    tooth = np.floor(q[:, 1] - np.abs(q[:, 0]) * 0.55 + 200).astype(int) % 3 == 0
    return 0.58 + 0.03 * np.abs(q[:, 0]) + (v - 0.5) * 0.2, [(~tooth | (np.abs(q[:, 0]) > wide), None, 0)]


def bellied(g, t, v):
    """A band of fur, and a band of light seen through skin as thin as a lampshade, with threads in it."""
    q = t.local; n = t.name
    if not n.endswith('.2'):
        ends = (q[:, 2] - q[:, 2].min()) / max(1e-6, q[:, 2].max() - q[:, 2].min())
        return v + hairs(t, q[:, 2] + 30, np.where(np.isin(t.f, (0, 1)), q[:, 0], q[:, 1]) + 80, 61, 6.0, 0.16) + 0.16 * (ends - 0.6), []
    s = (q[:, 2] - q[:, 2].min()) / max(1e-6, q[:, 2].max() - q[:, 2].min()); c = np.where(np.isin(t.f, (0, 1)), q[:, 0] / (t.size[0] / 2.0), q[:, 1] / (t.size[1] / 2.0))
    rib = np.floor(np.where(np.isin(t.f, (0, 1)), q[:, 0], q[:, 1]) + 90).astype(int) % 5 == 0
    lit = 0.62 + 0.40 * np.sin(np.pi * np.clip(s, 0, 1)) - 0.26 * c * c + 0.05 * (t.n[:, 1] > 0.5)
    return v, [(np.ones(len(v), bool), LAMP, lit - 0.16 * rib)]


def watched(g, t, v):
    """The watch: brass, and a white face with two hands. It is ten to four, and will go on being."""
    q = t.local
    if t.name != 'watch': return v, []
    front = t.f == FACES.index('front'); x, y = q[:, 0], q[:, 1] - 8.0; r = np.hypot(x, y); a = np.arctan2(x, -y)
    dial = front & (r < 5.6); mark = dial & (r > 4.0) & (np.abs(np.sin(a * 6)) < 0.30)
    def hand(turn, long_): return dial & (np.abs(x * math.cos(turn) + y * math.sin(turn)) < 0.62) & (x * math.sin(turn) - y * math.cos(turn) > -0.4) & (r < long_)
    return v, [(dial, WHITE, 0.92 - 0.02 * r), (mark, INK, 0.7), (hand(math.radians(115), 3.2), INK, 0.2), (hand(math.radians(300), 4.8), INK, 0.2), (dial & (r < 0.8), BLOOD, 0.4)]


def shinned(g, t, v):
    if 0 not in t.size: return v, []
    q = t.local; hair = np.floor(q[:, 0] - np.abs(q[:, 1]) * 0.6 + 60).astype(int) % 2 == 0
    return v, [(~hair | (np.abs(q[:, 1]) > 3.0 - 0.10 * q[:, 0]), None, 0)]


def insomnia():
    g = Giant.of('InsomniaModel.java')
    fur = Coat(FUR, round=0.55, contrast=1.0, rise=0.12, shade=0.45, grain=(5.0, 0.05), seed=2); dark = fur.but(ramp=PLUM, lift=-0.02)
    g.coat('.*', fur)
    g.coat('thorax|ruff|bib', fur.but(detail=furry(2, 0.10, breast), lift=-0.05)); g.coat('tegula', fur.but(detail=furry(2, 0.22), lift=0.06)); g.coat('neck$', dark)
    g.coat('tuft', fur.but(detail=tufted, shade=0.30)); g.coat('head|disc|chin', fur.but(detail=faced, lift=0.12, shade=0.3)); g.coat('nose', fur.but(ramp=SAND, lift=-0.04)); g.coat('coil', dark)
    g.coat('orb', fur.but(ramp=WHITE, detail=orb, shade=0.0)); g.coat('iris', fur.but(ramp=ICE, detail=irised, shade=0.0)); g.coat('over|under', fur.but(ramp=BRUISE, detail=covered, shade=0.1)); g.coat('bag', fur.but(ramp=BRUISE, detail=bagged, shade=0.1))
    g.coat('horn', fur.but(detail=lambda g, t, v: (v + 0.10 * (-t.local[:, 1] / 17.0) + hairs(t, t.local[:, 1] + 40, t.local[:, 0] + t.local[:, 2] + 40, 71, 6.0, 0.12), [(np.floor(-t.local[:, 1] / 4.0).astype(int) % 2 == 0, PLUM, 0.46 + (v - 0.5) * 0.5)])))
    g.coat('feeler', fur.but(ramp=SAND, detail=combed, shade=0.1, lift=-0.02)); g.coat('link', fur.but(ramp=BRASS, shade=0.0)); g.coat('watch', fur.but(ramp=BRASS, detail=watched, shade=0.1))
    g.coat('belly', dark.but(detail=bellied, lift=0.06)); g.coat('brush', fur.but(detail=furry(2, 0.35), lift=0.04)); g.coat('thigh', dark.but(detail=furry(0, 0.1))); g.coat('shin|foot', dark.but(detail=shinned, lift=0.05))
    flat = Coat(ASH, round=0.0, contrast=0.0, rise=0.0, shade=0.0, grain=None)
    g.coat(r'(fore|hind)\d', flat.but(detail=winged)); g.coat('train', flat.but(detail=trained)); g.coat('.*rib', fur.but(detail=furry(0, -0.1), lift=0.04)); g.coat('.*vein', fur.but(ramp=ASH, lift=-0.12))
    g.coat('(fore|hind)ball', flat.but(ramp=WHITE, detail=balled)); g.coat('(fore|hind)iris', flat.but(ramp=ICE, detail=irised)); g.coat('(fore|hind)lid', flat.but(ramp=BRUISE, detail=lidded))
    g.brush(); g.save('insomnia')
    # what of her gives light of its own: the bands of her belly, and the irises
    img = g.img.copy(); keep = np.zeros(img.shape[:2], bool)
    for n in g.geo:
        lamp = re.match(r'belly\d\.2$', n); eye = re.match(r'((fore|hind)?iris)', n)
        if not lamp and not eye: continue
        t = g.texels(n); c = img[t.v, t.u].astype(int); on = c[:, 3] > 0
        if eye: on = on & (c[:, 1] > c[:, 0] + 24)
        keep[t.v[on], t.u[on]] = True
    img[~keep] = 0; g.img = img; g.save('insomnia_glow')
    print('insomnia', g.w, g.h)


ALL = {'insomnia': insomnia}
if __name__ == '__main__':
    for n in sys.argv[1:] or ALL: ALL[n]()
