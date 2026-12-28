"""The eye of the one who sleeps, from outside and from within; and who sits behind the windows of the train. python3 tools/deep3_eyes.py"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image
from deep2_giants import ramp, dice
from form import noise3

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'entity', 'deep')
WHITE = ramp('6e4a40', 'a57e6e', 'cdaea0', 'e9d7c9', 'f7eee2', 'fffaf0', n=16)
BLOOD = ramp('7a2a26', 'a8453c', 'cc7362', 'e2a08c', n=10)
GOLD = ramp('2a1206', '55280c', '8a4a14', 'bd7a24', 'e2ac48', 'f8dc8c', 'fffad6', n=26)
DARK = ramp('050203', '0d0605', '190c08', '2a150c', '41200f', '5e3015', '7f451e', 'a4602c', n=26)
GLASS = ramp('8a5a30', 'c89a62', 'f0d4a0', 'fff6dc', n=10)


def noise(x, y, cell, seed):
    p = np.stack([x.ravel(), y.ravel(), np.zeros(x.size)], 1).astype(float)
    return noise3(p, cell, seed).reshape(x.shape)


def lay(v, r):
    return r[np.clip(np.rint(np.clip(v, 0, 1) * (len(r) - 1)), 0, len(r) - 1).astype(int)]


def save(name, rgb, a=None):
    h, w = rgb.shape[:2]; o = np.dstack([rgb, np.full((h, w), 255) if a is None else a]).astype(np.uint8)
    Image.fromarray(o, 'RGBA').save(os.path.join(OUT, name + '.png'), optimize=True)


def chance(*k):
    """A number from 0 to 1 for a few whole numbers, always the same."""
    n = 2166136261
    for q in k: n = ((n ^ (q & 0xffff)) * 16777619) & 0xffffffff
    n ^= n >> 13; n = (n * 1274126177) & 0xffffffff
    return ((n ^ n >> 16) & 0xffff) / 65535.0


def veins(x, y, seeds, wide=0.7, parts=0.07, least=12):
    """Threads that run in from the rim and part on the way. seeds: (x, y, angle, length)"""
    H, W = x.shape; x0 = x[0, 0]; out = np.zeros(x.shape)
    for i, (px, py, a, L) in enumerate(seeds):
        stack = [(px, py, a, L, wide)]
        while stack:
            px, py, a, L, w = stack.pop()
            for s in range(int(L)):
                a += (chance(s, i, int(L)) - 0.5) * 0.42
                px += math.cos(a); py += math.sin(a)
                k0, k1, j0, j1 = int(max(0, px - x0 - 3)), int(min(W, px - x0 + 4)), int(max(0, py - 3)), int(min(H, py + 4))
                if k0 < k1 and j0 < j1:
                    d = np.hypot(x[j0:j1, k0:k1] - px, y[j0:j1, k0:k1] - py)
                    out[j0:j1, k0:k1] = np.maximum(out[j0:j1, k0:k1], np.clip(w + 0.35 - d, 0, 1) * (1 - s / L * 0.6))
                if s > 5 and L > least and chance(s, i, 7) < parts: stack.append((px, py, a + (0.6 if s % 2 else -0.6), L * 0.45, w * 0.8))
    return out


def sleeper_eye():
    W, H = 320, 192; y, x = np.mgrid[0:H, 0:W].astype(float); dx, dy = (x - W / 2) / (W / 2), (y - H / 2) / (H / 2)
    r = np.hypot(dx * 0.96, dy * 0.90)
    v = 0.98 - 0.55 * np.clip(r - 0.25, 0, 1) ** 1.7 - 0.10 * np.clip(-dy, 0, 1) + (noise(x, y, 26, 3) - 0.5) * 0.06
    rgb = lay(v, WHITE)
    seeds = []
    for k in range(26):
        a = k * 2 * math.pi / 26 + 0.1 * math.sin(k * 5); seeds.append((W / 2 + math.cos(a) * W * 0.50, H / 2 + math.sin(a) * H * 0.50, a + math.pi + 0.3 * math.sin(k * 3), 34 + 26 * abs(math.sin(k * 7))))
    t = veins(x, y, seeds, 0.75)
    m = t > 0.42; rgb[m] = lay(0.35 + 0.65 * np.clip(1 - t, 0, 1), BLOOD)[m]
    # in the corner by the nose it is red
    cx = W - x; c = np.abs(y - H / 2) / (4 + 13 * np.clip(1 - np.abs(cx - 4) / 26, 0, 1) ** 0.6); m = (c < 1) & (cx < 30); rgb[m] = lay(0.86 - 0.28 * c + 0.12 * (y < H / 2) - 0.10 * (cx / 30), BLOOD)[m]
    save('sleeper_eye', rgb)


def iris(x, y, R, fibres, seed=1, pupil=0.36):
    r = np.hypot(x, y) / R; a = np.arctan2(y, x)
    k = np.floor((a / (2 * math.pi) + 0.5) * fibres); one = dice(k, seed=seed); two = dice(np.floor((a / (2 * math.pi) + 0.5) * fibres * 2.3), np.floor(r * 7), seed=seed + 2)
    v = 0.52 + 0.26 * np.cos((r - 0.62) * 6.5) + (one - 0.5) * 0.24 + (two - 0.5) * 0.16 - 0.55 * np.clip((r - 0.84) / 0.16, 0, 1) - 0.40 * np.clip((pupil + 0.10 - r) / 0.10, 0, 1) + 0.10 * (y > 0) * np.clip(1 - abs(r - 0.7) * 3, 0, 1)
    # a wreath about the pupil, in waves
    wreath = np.abs(r - (pupil + 0.17 + 0.025 * np.sin(a * 19))) < 0.018; v = np.where(wreath, v + 0.22, v)
    return r, v


def sleeper_iris():
    N = 136; y, x = np.mgrid[0:N, 0:N].astype(float); x = x - N / 2 + 0.5; y = y - N / 2 + 0.5
    r, v = iris(x, y, N / 2 - 1.0, 120)
    rgb = lay(v, GOLD); rgb[r < 0.36] = (8, 4, 5)
    # what he sees is small and bright in it: a window, and somebody who stands before it
    win = (np.abs(x + 17) < 8.5) & (np.abs(y + 19) < 10.5); bar = win & ((np.abs(x + 17) < 0.9) | (np.abs(y + 19) < 0.9)); rgb[win & ~bar] = (255, 250, 226)
    who = (np.hypot(x + 13, y + 15) < 2.2) | ((np.abs(x + 13) < 2.8) & (y > -13) & (y < -8.5)); rgb[win & who] = (70, 40, 28)
    rgb[(np.hypot(x - 15, y - 17) < 4.2)] = (240, 206, 130)
    save('sleeper_iris', rgb, np.where(r <= 1.0, 255, 0))


def within_wall():
    W, H = 256, 256; y, x = np.mgrid[0:H, 0:W].astype(float)
    # it goes round without a seam: what is on it is reckoned on a ring
    a = x / W * 2 * math.pi; p = np.stack([np.cos(a).ravel() * W / 6.28, np.sin(a).ravel() * W / 6.28, y.ravel()], 1)
    n = noise3(p, 34.0, 3).reshape(x.shape) * 0.6 + noise3(p, 12.0, 5).reshape(x.shape) * 0.4
    v = 0.50 + (n - 0.5) * 0.36 - 0.12 * y / H
    rgb = lay(v, DARK); seeds = []
    for k in range(7): seeds.append((k * W / 7.0 + 9 * math.sin(k * 4), -2, math.pi / 2 + 0.35 * math.sin(k * 2.3), 150 + 60 * abs(math.sin(k))))
    t = np.zeros(x.shape)
    for off in (-W, 0, W): t = np.maximum(t, veins(x + off, y, seeds, 1.3, 0.030, 30))
    m = t > 0.30; rgb[m] = lay(0.62 + 0.38 * t, DARK)[m]
    save('within_wall', rgb)


def within_iris():
    N = 256; y, x = np.mgrid[0:N, 0:N].astype(float); x = x - N / 2 + 0.5; y = y - N / 2 + 0.5
    r, v = iris(x, y, N / 2 - 0.5, 210, seed=4, pupil=0.40)
    # seen from behind it is darker, with the light in its fibres
    rgb = lay(v * 0.72 - 0.02, GOLD); save('within_iris', rgb, np.where((r <= 1.03) & (r > 0.37), 255, 0))


def within_glass():
    N = 64; o = np.zeros((N, 2 * N, 4), np.uint8); y, x = np.mgrid[0:N, 0:N].astype(float); x = x - N / 2 + 0.5; y = y - N / 2 + 0.5; r = np.hypot(x, y) / (N / 2 - 0.5)
    back = lay(0.62 - 0.45 * r ** 1.6 + (dice(np.floor(x / 3), np.floor(y / 3), seed=3) - 0.5) * 0.05, DARK); o[:, :N, :3] = back; o[:, :N, 3] = np.where(r <= 0.97, 255, 0)
    rim = lay(0.35 + 0.6 * np.clip(-(x + y) / 40 + 0.3, 0, 1), GLASS); a = np.where(r > 1.0, 0, np.where(r > 0.90, 235, np.where(r > 0.82, 90, 0)))
    shine = (np.abs(r - 0.70) < 0.075) & (np.arctan2(y, x) > -2.6) & (np.arctan2(y, x) < -1.75); a = np.where(shine, 200, a)
    low = (np.abs(r - 0.72) < 0.035) & (np.arctan2(y, x) > 0.5) & (np.arctan2(y, x) < 1.1); a = np.where(low, 120, a)
    o[:, N:, :3] = np.where((shine | low)[..., None], np.array([255, 246, 220]), rim); o[:, N:, 3] = a
    Image.fromarray(o, 'RGBA').save(os.path.join(OUT, 'within_glass.png'), optimize=True)


WHO = ['''
.............
.............
....#####....
...#######...
...#######...
.o.#######.o.
.oo.#####.oo.
....#####....
...#######...
..#########..
..#########..
..#########..
..#########..
''', '''
.............
...#######...
..#########..
..#########..
..#########..
...#######...
...#ooooo#...
...ooooooo...
..##ooooo##..
.####ooo####.
.###########.
.###########.
.###########.
''', '''
.............
....#####....
....#####....
..#########..
.###########.
....#####....
....#####....
.....###.....
...#######...
..#########..
..#########..
..#########..
..#########..
''', '''
.............
...######....
..#########..
...#######...
...#######...
...o#####o...
....#####....
.....###.....
..#########..
.###########.
.###########.
.###########.
.###########.
''', '''
.............
..#########..
..#########..
...#######...
.##########..
....#####....
....#####....
.....###.....
...#######...
..#########..
..#######oo..
..######oooo.
..#######oo..
''', '''
.............
.............
....#####....
...#######...
...#######...
...#######...
...#######...
....#####....
...#######...
..#########..
..#########..
..#########..
..#########..
''']


def train_who():
    """Who has got in, against the light: the girl with her plaits, the fisherman with his beard, the woman in her hat, the lamplighter, the postman; and one who might be anybody."""
    img = Image.new('RGBA', (78, 13), (0, 0, 0, 0))
    for k, rows in enumerate(WHO):
        for y, row in enumerate(rows.strip('\n').split('\n')):
            for x, c in enumerate(row):
                if c != '.': img.putpixel((k * 13 + x, y), (74, 34, 26, 255) if c == 'o' else (48, 22, 22, 255))
    img.save(os.path.join(OUT, 'train_who.png'), optimize=True)


ALL = {f.__name__: f for f in (sleeper_eye, sleeper_iris, within_wall, within_iris, within_glass, train_who)}
if __name__ == '__main__':
    for n in sys.argv[1:] or ALL: ALL[n]()
