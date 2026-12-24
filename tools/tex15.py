"""The streams of the plane: light that runs. What is laid here is not one block but a piece of a stream four blocks wide and four long, periodic both ways, of which every block shows
its own sixteenth (block/PlaneBlocks.Glaze, data15.py): long threads of light, soft ones and thin ones, and a few quick bright ones that overtake the rest. One picture for the four
straight ways, one for the four slanting ones, one that lies still, one for the sides and one for light that falls."""
import json, math, os, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from tone import tones

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'block')
P = 64                                                                                   # as wide as four blocks
GOLD = tones('d8942f', 'e6a83e', 'f1ba4d', 'f8c961', 'fcd97a', 'ffe898', 'fff6c9', n=8)
MOON = tones('93a4d0', 'a2b3dc', 'b2c2e7', 'c3d2f0', 'd4e1f7', 'e4edfc', 'f8fbff', n=8)
SHARE = (4, 13, 25, 28, 17, 8.5, 3.6, 0.6)                                               # how much of the picture each tone has, darkest first


def threads(seed, count, wide, long, dark=0.3, sway=1.6, high=P):
    """Threads that run down the picture: each begins and ends thin, is thickest a third of the way and sways a little. Periodic across 64 and along `high`."""
    r = np.random.default_rng(seed)
    s, a = np.mgrid[0:high, 0:P] + 0.5
    v = np.zeros((high, P))
    for _ in range(count):
        a0, s0, w, l = r.uniform(0, P), r.uniform(0, high), r.uniform(*wide), min(r.uniform(*long), high * 0.98)
        g, ph, am = r.uniform(0.5, 1.0) * (-1 if r.uniform() < dark else 1), r.uniform(0, 2 * math.pi), r.uniform(0.2, 1.0) * sway
        t = (s - s0) % high / l
        body = np.where(t < 1, np.sin(math.pi * np.clip(t, 0, 1) ** 0.75).clip(0) ** 1.2, 0)
        off = (a - a0 - am * np.sin(2 * math.pi * s / high + ph) + P / 2) % P - P / 2
        v += g * body * np.exp(-(off / w) ** 2)
    return v


def running(slant, frames=64, seed=1):
    """A frame moves the threads on by a pixel, the quick ones by two. On the slant they run down and to the right."""
    k = 1.4 if slant else 1.0
    broad = threads(seed, 26, (3.5 * k, 6.5 * k), (26 / k, 56 / k), 0.5, 2.5)
    fine = threads(seed + 1, 64, (0.9 * k, 1.7 * k), (12 / k, 34 / k), 0.25, 1.8)
    quick = threads(seed + 2, 13, (0.55 * k, 0.8 * k), (8 / k, 18 / k), 0.0, 1.0)
    v, u = np.mgrid[0:P, 0:P]
    out = []
    for f in range(frames):
        x = 0.55 * np.roll(broad, f, 0) + 0.62 * np.roll(fine, f, 0) + 0.75 * np.roll(quick, 2 * f, 0)
        out.append(x[v, (u - v) % P] if slant else x)
    return np.array(out)


def lying(frames=20, seed=7):
    """Light that lies still: slow swells one through another, and where they meet a soft bright line that wanders."""
    r = np.random.default_rng(seed)
    y, x = np.mgrid[0:P, 0:P]
    def swell(count, least, most):
        w = []
        while len(w) < count:
            kx, ky = int(r.integers(-most, most + 1)), int(r.integers(-most, most + 1))
            if least <= math.hypot(kx, ky) <= most: w.append((kx, ky, r.uniform(0, 2 * math.pi), int(r.choice((-1, 1, 1, -1, 0))), r.uniform(0.6, 1.0)))
        return lambda t: sum(g * np.cos(2 * math.pi * ((kx * x + ky * y) / P + m * t) + ph) for kx, ky, ph, m, g in w) / math.sqrt(count)
    slow, lines, small = swell(9, 1, 3), swell(8, 2, 4.3), swell(8, 5, 8)
    return np.array([0.42 * slow(f / frames) + 0.62 * np.exp(-(lines(f / frames) / 0.16) ** 2) + 0.13 * small(f / frames) for f in range(frames)])


def tone(v, share=SHARE):
    cut = np.quantile(v, np.cumsum(share)[:-1] / sum(share))
    return np.searchsorted(cut, v)


def keep(name, index, ramp, alpha, animation=None):
    """index: frames of tones; alpha: one number, or one for every line of a frame (then the picture is kept whole, not by its tones)."""
    f = index.shape[0]
    flat = index.reshape(-1, index.shape[2]).astype(np.uint8)
    path = os.path.join(OUT, name + '.png')
    if isinstance(alpha, int):
        img = Image.fromarray(flat, 'P')
        img.putpalette([c for t in ramp for c in t[:3]])
        img.save(path, optimize=True, transparency=bytes([alpha] * len(ramp)))
    else:
        rgb = np.array([t[:3] for t in ramp], np.uint8)[flat]
        a = np.tile(np.asarray(alpha, np.uint8)[:, None], (f, index.shape[2]))
        Image.fromarray(np.dstack([rgb, a]), 'RGBA').save(path, optimize=True)
    if animation:
        with open(path + '.mcmeta', 'w', encoding='utf-8') as o:
            json.dump({'animation': animation}, o)


def sides():
    """The bank of a stream seen from beside it: its brim catches the light, below it threads hang down and it pales away into the dark."""
    v = 0.8 * threads(31, 60, (1.0, 2.6), (9, 15), 0.45, 0.6, 16) + 0.5 * threads(32, 22, (3.0, 6.0), (15, 16), 0.5, 0.5, 16)
    t = tone(v)
    for y in range(16):
        t[y] = np.clip(t[y] + (3 if y == 0 else 1 if y == 1 else 0 if y < 6 else -1 if y < 12 else -2), 0, 7)
    return t[None], [236, 226, 216, 212, 210, 208, 206, 204, 200, 196, 190, 184, 176, 166, 154, 140]


def falling():
    """Light that goes over an edge: the same threads, sixteen long, so that block hangs under block without a seam."""
    broad, fine, quick = threads(41, 18, (3.0, 6.0), (12, 16), 0.5, 0.6, 16), threads(42, 52, (0.8, 1.6), (7, 15), 0.3, 0.5, 16), threads(43, 9, (0.5, 0.8), (4, 8), 0.0, 0.3, 16)
    return np.array([0.55 * np.roll(broad, f, 0) + 0.62 * np.roll(fine, f, 0) + 0.75 * np.roll(quick, 2 * f, 0) for f in range(16)])


def small(index):
    """One block of it, for the hand and for what flies off when it breaks."""
    return index[:1, 20:36, 8:24]


if __name__ == '__main__':
    run = tone(running(False))
    keep('dream_glaze_run', run, GOLD, 214, {'frametime': 2})
    keep('dream_glaze_slant', tone(running(True)), GOLD, 214, {'frametime': 2})
    keep('dream_glaze_still', tone(lying()), GOLD, 214, {'frametime': 7, 'interpolate': True})
    t, a = sides()
    keep('dream_glaze_side', t, GOLD, a)
    keep('dream_glaze_fall', tone(falling()), GOLD, 200, {'frametime': 1, 'width': P, 'height': 16})
    keep('dream_glaze', small(run), GOLD, 214)
    moon = tone(lying(seed=19))
    keep('hidden_glaze_still', moon, MOON, 180, {'frametime': 7, 'interpolate': True})
    keep('hidden_glaze', small(moon), MOON, 180)
    print('the streams run')
