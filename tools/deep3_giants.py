"""The train of the last station: python3 tools/deep3_giants.py     (the model: TrainModel in deep/client/model; how a coat is laid: deep2_giants.py)

The wings are one picture each, though they are drawn in strips: what is on them goes by where a texel lies on the wing and not by which strip it is on. Their outlines are told here, and
nowhere else; so are the sizes of the eyes. Where the eyes are is read from the model."""
import math, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
import deep2_giants as D
from deep2_giants import Coat, Giant, ramp, dice
from form import FACES, noise3

# ================================================================ the wings: outlines (x out from the shoulder, z backwards), and in how many strips each bends
D.BODIES['TrainModel.java'] = (r'drive|idle|rod|piston|cab|link|pad|buffer|lamp|step', r'drive|idle|rod|piston|rail|coach_post|coach_rail|step|link|pad|buffer|lamp|tail_lamp|van_lamp|chimney|fire')

LAMP = ramp('5a3412', '94591c', 'd0892e', 'f2b950', 'ffdf86', 'fff4bd', 'fffdec', n=18)
BRASS = ramp('20150c', '46301a', '7a5526', 'b3823a', 'dfb560', 'f8e0a0', n=16)


# ================================================================ the train
GREEN = ramp('07130f', '0e251c', '17392b', '21503b', '30694d', '478565', '6aa383', '98c4a6', n=24)
WINE = ramp('17070c', '301019', '4c1a27', '6c2937', '8c3f4a', 'ab5f62', 'c98b85', 'e3bcb0', n=24)
IRON = ramp('08090c', '12151a', '1f242b', '30373f', '454e57', '5f6a72', '7f8a90', 'a5aeb0', n=22)
WOOD = ramp('1c110a', '362113', '55371f', '77512f', '9a7045', 'bd9463', 'dcbb8b', n=20)
CREAM = ramp('4a3c2a', '7d6a4c', 'b09a72', 'd8c69c', 'f1e4c4', 'fffaea', n=18)
FIRE = ramp('5a1c08', 'a8380c', 'e8741c', 'ffb648', 'ffe79c', 'fffbe0', n=14)
PAPER = ramp('8e99a8', 'a9b3c0', 'c2cad4', 'd6dce3', 'e6eaee', 'f2f4f5', 'fbfbf9', n=16)
TRAIN_WINDOWS = dict(w=13, h=13, y=-14.5, first=69.0, next=20.0, many=7)


def snowed(t, v, layers, deep=0.0):
    """What lies on whatever looks up, and hangs over its edges a little."""
    n = noise3(t.p, 6.0, 91)
    layers.append(((t.n[:, 1] < -0.7) & (n > 0.30 - deep), PAPER, 0.80 + (n - 0.5) * 0.5))
    layers.append(((np.abs(t.n[:, 1]) < 0.5) & (t.fy < 1 + (n > 0.55) + (n > 0.68)) & (n > 0.34 - deep), PAPER, 0.74 + (n - 0.5) * 0.4))
    return v, layers


def boilered(g, t, v):
    z = t.p[:, 2]; layers = []; band = np.abs(((z + 700) % 23.0) - 11.5) < 1.3
    layers.append((band & ~np.isin(t.f, (3, 5)), BRASS, 0.55 + (v - 0.45) * 0.9))
    rivet = band & (np.floor(np.where(np.abs(t.n[:, 1]) > 0.5, t.p[:, 0], t.p[:, 1]) + 60).astype(int) % 4 == 0)
    layers.append((rivet, BRASS, 0.86))
    return snowed(t, v, layers)


def ironed(g, t, v):
    n = noise3(t.p, 2.2, 13); v = v + np.where(n > 0.72, 0.06, 0.0)
    return snowed(t, v, [])


def blackened(g, t, v):
    return v + np.where((np.floor(t.fx) % 6 == 1) & (np.floor(t.fy) % 6 == 1), 0.12, 0.0), []


def wheeled(g, t, v):
    """A wheel is round though its box is not: a rim, spokes, a hub with a weight on one side."""
    side = np.isin(t.f, (2, 4)); y, z = t.local[:, 1], t.local[:, 2]; R = t.size[1] / 2.0; r = np.hypot(y, z); a = np.arctan2(y, z); n = 10 if R > 7 else 8
    spoke = np.abs(np.sin(a * n / 2.0)) * r < 0.75; rim = r > R - 1.7; hub = r < R * 0.28; weight = (r < R - 1.7) & (z > R * 0.45) & (R > 7)
    layers = [(rim, IRON, 0.60 + 0.2 * (r > R - 0.9)), (hub, IRON, 0.52), (spoke & ~rim & ~hub, WINE, 0.55 - 0.15 * (z > 0)), (weight, WINE, 0.42), (hub & (r < 1.2), BRASS, 0.7)]
    layers.append((side & ((r > R) | ~(rim | spoke | hub | weight)), None, 0)); layers.append((~side, None, 0))
    return v, layers


def cabbed(g, t, v):
    y, x = t.p[:, 1], np.abs(t.p[:, 0]); layers = []; n = t.name
    line = (np.abs(t.n[:, 0]) > 0.5) & (n in ('cab.2', 'cab.3')) & ((t.fy == 2) | (t.fy == t.fh - 3)) & (t.fx > 1) & (t.fx < t.fw - 2)
    layers.append((line, BRASS, 0.72))
    if n == 'cab':                                                             # two round windows look ahead over the boiler
        d = np.hypot(x - 9.5, y + 23.5); layers.append((d < 4.2, BRASS, 0.62)); layers.append((d < 3.2, LAMP, 0.72 - 0.05 * d))
    if n == 'cab.10':
        layers.append(((np.abs(x) < 9) & (y > -22) & (y < -10), LAMP, 0.58 - 0.012 * np.abs(x) * 2)); layers.append(((np.abs(x) < 9) & (y > -22) & (y < -10) & ((np.floor(x) == 0) | (np.floor(x) == 8)), WOOD, 0.4))
    return snowed(t, v, layers)


def walled(g, t, v):
    """The side of a carriage: boards that stand upright, a line of gold under the roof and over the sill."""
    side = np.abs(t.n[:, 0]) > 0.5; end = np.abs(t.n[:, 2]) > 0.5; z, y = t.p[:, 2], t.p[:, 1]; run = np.where(side, z, t.p[:, 0]) + 600
    board = np.floor(run).astype(int) % 5; v = v + np.where((side | end) & (board == 0), -0.13, np.where((side | end) & (board == 1), 0.045, 0.0)) + (dice(np.floor(run / 5), seed=5) - 0.5) * 0.07
    layers = []; van = t.name.startswith('van')
    layers.append(((side | end) & (np.abs(y + 23.5) < 0.6), BRASS, 0.70)); layers.append(((side | end) & (np.abs(y - 3.5) < 0.6), BRASS, 0.62))
    if van and t.name == 'van_body':
        # a horn, and a letter in it
        for c in (-60.0, 20.0):
            dz, dy = z - c, y + 11.0; r = np.hypot(dz * 0.92, dy)
            layers.append((side & (r < 9.5), CREAM, 0.62)); layers.append((side & (r < 8.3), WINE, 0.34))
            layers.append((side & (np.abs(dz) < 5.5) & (np.abs(dy) < 3.6), CREAM, 0.86)); flap = np.abs(dy + 3.6 - (5.5 - np.abs(dz)) * 0.72) < 0.62
            layers.append((side & (np.abs(dz) < 5.5) & (np.abs(dy) < 3.6) & flap, CREAM, 0.40)); layers.append((side & (np.hypot(dz, dy - 0.2) < 1.3), WINE, 0.62))
    if t.name == 'coach_body':
        w = TRAIN_WINDOWS
        for i in range(w['many']):
            c = w['first'] + i * w['next']; dz, dy = np.abs(z - c), np.abs(y - w['y'])
            layers.append((side & (dz < w['w'] / 2 + 2) & (dy < w['h'] / 2 + 2), BRASS, 0.50 + 0.18 * (y < w['y']))); layers.append((side & (dz < w['w'] / 2 + 1) & (dy < w['h'] / 2 + 1), WOOD, 0.32))
            pane = side & (dz < w['w'] / 2) & (dy < w['h'] / 2)
            layers.append((pane, LAMP, 0.80 - 0.0035 * dz * dz - 0.012 * dy + 0.10 * (y < w['y'] - 2))); cur = pane & (dz > w['w'] / 2 - 2.6 - 0.8 * np.sin(y * 0.9)) & (y < w['y'] + 3); layers.append((cur, WINE, 0.50 + 0.10 * (np.floor(z) % 2)))
    return v, layers


def roofed(g, t, v):
    v, l = snowed(t, v, [], 0.5); return v, l


def doored(g, t, v):
    side = np.abs(t.n[:, 0]) > 0.5; y, z = t.local[:, 1], t.local[:, 2]
    if t.name.startswith('van_door') and not t.name.endswith('.1'):
        cross = np.minimum(np.abs(z / 15.0 - (y - 1) / 14.0), np.abs(z / 15.0 + (y - 1) / 14.0)) < 0.055
        rim = (np.abs(z) > 13) | (y < -11.5) | (y > 13.2)
        return v - 0.12 * (np.floor(z + 60).astype(int) % 5 == 0), [(side & (cross | rim), WINE, 0.66 + (v - 0.5) * 0.4), (side & (np.abs(z - 11) < 1) & (np.abs(y) < 2.2), BRASS, 0.72)]
    if t.name == 'coach_door':
        x = t.local[:, 0]; return v, [((np.abs(x) < 4) & (y > -18) & (y < -8), LAMP, 0.60), ((np.abs(x - 4.5) < 0.8) & (np.abs(y + 5) < 1), BRASS, 0.8)]
    return v, []


def lamped(g, t, v):
    f = t.f == 3; x, y = t.p[:, 0], t.p[:, 1] + 27.0; r = np.hypot(x, y)
    if t.name == 'lamp.2': return v, [(f & (r < 3.2), LAMP, 0.96 - 0.05 * r)]
    if t.name.startswith('van_lamp') or t.name.startswith('tail_lamp'): return v, [((t.fy > 0) & (t.fy < t.fh - 1) & (np.abs(t.n[:, 1]) < 0.5), LAMP if t.name.startswith('van') else FIRE, 0.7)]
    return v, []


def train():
    g = Giant.of('TrainModel.java')
    base = Coat(IRON, round=0.25, contrast=1.0, rise=0.10, shade=0.40, grain=(5.0, 0.05), seed=4)
    g.coat('.*', base); g.coat('boiler', base.but(ramp=GREEN, round=0.55, detail=boilered, lift=0.02)); g.coat('smokebox|chimney|cylinder|bunker', base.but(round=0.5, detail=ironed)); g.coat('face', base.but(detail=ironed, lift=0.05)); g.coat(r'lamp$|lamp\.', base.but(ramp=BRASS, detail=lamped))
    g.coat('dome', base.but(ramp=BRASS, round=0.7, detail=ironed)); g.coat('rail', base.but(ramp=BRASS)); g.coat('boards', base.but(detail=ironed)); g.coat('cab', base.but(ramp=GREEN, detail=cabbed)); g.coat('cab_roof', base.but(ramp=GREEN, detail=roofed)); g.coat('fire', base.but(ramp=FIRE, lift=0.3, shade=0.0))
    g.coat('coal', base.but(lift=-0.12, grain=(1.6, 0.25))); g.coat('beam', base.but(ramp=WINE, lift=0.05)); g.coat('drive|idle', base.but(detail=wheeled, shade=0.1)); g.coat('rod|piston', base.but(lift=0.25))
    g.coat('van_body|coach_body', base.but(ramp=WINE, round=0.05, detail=walled, contrast=0.7)); g.coat('coach_body', base.but(ramp=GREEN, round=0.05, detail=walled, contrast=0.7)); g.coat('van_roof|coach_roof', base.but(detail=roofed)); g.coat('van_door', base.but(ramp=WINE, detail=doored, lift=0.04)); g.coat('coach_door', base.but(ramp=WOOD, detail=doored))
    g.coat('van_lamp|tail_lamp', base.but(ramp=BRASS, detail=lamped)); g.coat('coach_vent|coach_box|van_box', base.but(detail=ironed)); g.coat('coach_post|coach_rail', base.but(ramp=BRASS)); g.coat('van$|coach$|engine$|link|pad|buffer|step', base)
    g.brush(); g.save('train')
    # what of it gives light: the panes, the lamps, the fire
    img = g.img.copy(); keep = np.zeros(img.shape[:2], bool)
    for n in g.geo:
        if not re.match(r'coach_body$|coach_door|lamp|van_lamp|tail_lamp|fire|cab$|cab\.10', n): continue
        t = g.texels(n); c = img[t.v, t.u].astype(int); keep[t.v, t.u] |= (c[:, 0] > 190) & (c[:, 1] > 120) & (c[:, 2] < 240) & (c[:, 0] - c[:, 2] > 20) & ((c[:, 1] > 150) | bool(re.match('fire|tail', n)))
    img[~keep] = 0; g.img = img; g.save('train_glow'); print('train', g.w, g.h)


ALL = {'train': train}
if __name__ == '__main__':
    for n in sys.argv[1:] or ALL: ALL[n]()
