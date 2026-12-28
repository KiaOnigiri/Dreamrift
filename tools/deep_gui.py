"""What is drawn flat in the deep: the skin of its water, the streams over it, the hud, the screens, the motes. python3 tools/deep_gui.py"""
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image
from px import OUT, rgb, save
from tone import tones, blend

ASSETS = os.path.join(OUT, '..')
RNG = np.random.default_rng


def tile_noise(w, h, cx, cy, seed):
    """Smooth unevenness that wraps, 0 to 1; cells cx by cy."""
    g = RNG(seed).random((max(1, h // cy), max(1, w // cx)))
    gh, gw = g.shape
    y, x = np.mgrid[0:h, 0:w]
    fx, fy = x / cx, y / cy
    ix, iy = np.floor(fx).astype(int), np.floor(fy).astype(int)
    tx, ty = fx - ix, fy - iy
    tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
    a = lambda i, j: g[(iy + j) % gh, (ix + i) % gw]
    return (a(0, 0) * (1 - tx) + a(1, 0) * tx) * (1 - ty) + (a(0, 1) * (1 - tx) + a(1, 1) * tx) * ty


def strokes(w, h, seed, many=0.006, lengths=(4, 12), up=0.5):
    """All the unevenness the boards, the pages and the plates of the screens have, as those of the game's own: here and there a short stroke along the grain, a tone lighter (1) or darker (-1); the rest is
    even (0). many: how much of it all is strokes; up: how many of them are the lighter ones."""
    r = RNG(seed)
    v = np.zeros((h, w))
    left = int(w * h * many)
    while left > 0:
        n = int(r.integers(lengths[0], lengths[1] + 1)); x, y = int(r.integers(0, max(1, w - n))), int(r.integers(0, h))
        if not v[max(0, y - 1):y + 2, max(0, x - 1):x + n + 1].any():
            v[y, x:x + n] = 1 if r.random() < up else -1
        left -= n
    return v


def image(a):
    return Image.fromarray(np.clip(np.rint(a), 0, 255).astype(np.uint8), 'RGBA')


# ------------------------------------------------------------------ the water
def skin_of_water():
    """A web of light, as it lies on the bottom of a bath: cells with bright seams, bent by slow waves."""
    n = 128
    r = RNG(11)
    pts = np.array([[(i + 0.15 + 0.7 * r.random()) * 16, (j + 0.15 + 0.7 * r.random()) * 16] for i in range(8) for j in range(8)])
    y, x = np.mgrid[0:n, 0:n].astype(float)
    bx, by = (tile_noise(n, n, 32, 32, 3) - 0.5) * 22, (tile_noise(n, n, 32, 32, 4) - 0.5) * 22
    x, y = x + bx, y + by
    d = []
    for px, py in pts:
        dx, dy = np.abs(x - px) % n, np.abs(y - py) % n
        dx, dy = np.minimum(dx, n - dx), np.minimum(dy, n - dy)
        d.append(np.hypot(dx, dy))
    d = np.sort(np.array(d), axis=0)
    seam = np.clip(1.0 - (d[1] - d[0]) / 7.0, 0, 1) ** 2.2
    v = 0.16 + 0.84 * np.clip(seam * (0.55 + 0.9 * tile_noise(n, n, 16, 16, 9)), 0, 1)
    v = np.rint(v * 6) / 6
    a = np.zeros((n, n, 4))
    a[..., :3] = 255
    a[..., 3] = v * 255
    save(image(a), 'environment/deep_skin.png')


def stream():
    """Fire that flows: the upper half is the stream itself, threads of it running along; the lower half the shine about it."""
    w, h = 128, 64
    a = np.zeros((h, w, 4)); a[..., :3] = 255
    y, x = np.mgrid[0:h, 0:w].astype(float)
    top = y < 32
    v = (y[:32] - 15.5) / 15.5
    warp = (tile_noise(w, 32, 32, 16, 5) - 0.5) * 9
    yy = np.clip(np.rint(np.arange(32)[:, None] + warp), 0, 31).astype(int)
    threads = 0.55 * tile_noise(w, 32, 32, 4, 6) + 0.45 * tile_noise(w, 32, 16, 2, 7)
    threads = np.take_along_axis(threads, yy, axis=0)
    body = np.clip(1.15 - np.abs(v) ** 2.0 * 1.35, 0, 1)
    f = np.clip((threads - 0.30) * 2.1, 0, 1) * body + np.clip(0.55 - np.abs(v) * 1.1, 0, 1) * 0.8
    a[:32, :, 3] = np.clip(f, 0, 1) * 255
    a[:32, :, 1] = 200 + 55 * np.clip(f, 0, 1)
    a[:32, :, 2] = 150 + 105 * np.clip(f - 0.3, 0, 1)
    v = (y[32:] - 47.5) / 15.5
    a[32:, :, 3] = np.clip(1 - np.abs(v), 0, 1) ** 1.8 * (0.75 + 0.25 * tile_noise(w, 32, 32, 32, 8)) * 255
    save(image(a), 'environment/deep_stream.png')
    json.dump({'texture': {'blur': True}}, open(os.path.join(OUT, 'environment', 'deep_stream.png.mcmeta'), 'w'))


# ------------------------------------------------------------------ boards, brass, paper
class Sheet:
    def __init__(self, w, h):
        self.a = np.zeros((h, w, 4))

    def rect(self, x, y, w, h, c):
        self.a[y:y + h, x:x + w] = c

    def put(self, x, y, c):
        if 0 <= y < self.a.shape[0] and 0 <= x < self.a.shape[1]:
            self.a[y, x] = c

    def lift(self, x, y, w, h, by):
        self.a[y:y + h, x:x + w, :3] = np.clip(self.a[y:y + h, x:x + w, :3] + by, 0, 255)

    def paint(self, x, y, w, h, ramp, v):
        """v: h by w, 0 to 1, along the ramp."""
        r = np.array([c[:3] + (255,) for c in ramp], dtype=float)
        i = np.clip(np.rint(v * (len(ramp) - 1)), 0, len(ramp) - 1).astype(int)
        self.a[y:y + h, x:x + w] = r[i]

    def rows(self, x, y, text, colours):
        for j, line in enumerate(text.strip('\n').split('\n')):
            for i, c in enumerate(line):
                if c in colours:
                    self.put(x + i, y + j, colours[c])

    def save(self, path):
        save(image(self.a), path)


MAHOGANY = tones('1a0e0b', '2c1712', '42231a', '5a3222', '74452d', '8f5c3b', n=12)
DRIFT = tones('1c211f', '2f3733', '47504a', '626b61', '808776', 'a3a68e', n=12)
BRASS = tones('2e1d0c', '513710', '7a5a22', 'a37f36', 'c6a354', 'e4c981', 'f9eabc', n=12)
PAPER = tones('8f7f5f', 'b3a27c', 'cfbf98', 'e2d5b2', 'efe5c8', 'f8f1dc', n=12)


def planks(s, x, y, w, h, ramp, seed, high=16, lie=0.42):
    """Boards laid across: each of a tone of its own, grain along it, a dark seam under it, nails at its ends."""
    r = RNG(seed)
    v = np.zeros((h, w))
    rows = math.ceil(h / high)
    grain = strokes(w, h, seed + 1, 0.09, (5, 16), 0.4) / (len(ramp) - 1)
    for k in range(rows):
        a, b = k * high, min(h, (k + 1) * high)
        tone = lie + (r.random() - 0.5) * 0.12
        v[a:b] = tone + grain[a:b]
        v[a] += 0.09
        v[b - 1] -= 0.20
        cut = int(r.integers(w // 5, w * 4 // 5))
        v[a:b, cut] -= 0.17
        if cut + 1 < w:
            v[a:b, cut + 1] += 0.05
        for nx in (cut - 3, cut + 4):
            for ny in (a + 3, b - 4):
                if a <= ny < b - 1 and 0 <= nx < w:
                    v[ny, nx] -= 0.24
    s.paint(x, y, w, h, ramp, v)


def rim(s, x, y, w, h, ramp=BRASS, thick=4, seed=1, rivets=True):
    """A frame of brass: rounded, lit from above and the left, riveted."""
    for i in range(thick):
        prof = (0.50, 0.86, 0.66, 0.44, 0.24)[i if thick > 3 else i + (thick < 3)]
        for (xx, yy, ww, hh, light) in ((x + i, y + i, w - 2 * i, 1, 0.10), (x + i, y + i, 1, h - 2 * i, 0.04), (x + i, y + h - 1 - i, w - 2 * i, 1, -0.20), (x + w - 1 - i, y + i, 1, h - 2 * i, -0.12)):
            k = prof if light > 0 else 1.0 - prof
            v = np.full((hh, ww), min(1.0, max(0.0, k * 0.72 + 0.16 + light)))
            s.paint(xx, yy, ww, hh, ramp, v)
    # a hard line round it, and round off the corners
    dark = ramp[0]
    s.rect(x, y, w, 1, dark); s.rect(x, y + h - 1, w, 1, dark); s.rect(x, y, 1, h, dark); s.rect(x + w - 1, y, 1, h, dark)
    for cx, cy in ((x, y), (x + w - 1, y), (x, y + h - 1), (x + w - 1, y + h - 1)):
        s.put(cx, cy, (0, 0, 0, 0))
    if rivets:
        for px in list(range(x + 8, x + w - 8, 24)) + [x + w - 9]:
            for py in (y + 1, y + h - 3):
                s.put(px, py, ramp[-1]); s.put(px + 1, py, ramp[-3]); s.put(px, py + 1, ramp[-4]); s.put(px + 1, py + 1, ramp[2])
        for py in list(range(y + 12, y + h - 12, 26)):
            for px in (x + 1, x + w - 3):
                s.put(px, py, ramp[-1]); s.put(px + 1, py, ramp[-3]); s.put(px, py + 1, ramp[-4]); s.put(px + 1, py + 1, ramp[2])


def well(s, x, y, w, h, ramp, deep=0.10, seed=5):
    """A place let into the wood."""
    s.paint(x, y, w, h, ramp, np.full((h, w), deep))
    s.rect(x, y, w, 1, ramp[0]); s.rect(x, y, 1, h, ramp[0])
    s.rect(x + 1, y + h - 1, w - 1, 1, ramp[min(len(ramp) - 1, 6)]); s.rect(x + w - 1, y + 1, 1, h - 1, ramp[min(len(ramp) - 1, 5)])


def slots(s, x, y, ramp):
    for r in range(3):
        for c in range(9):
            well(s, x - 1 + c * 18, y - 1 + r * 18, 18, 18, ramp)
    for c in range(9):
        well(s, x - 1 + c * 18, y - 1 + 58, 18, 18, ramp)


# ------------------------------------------------------------------ the board in the bell
def bell():
    s = Sheet(256, 256)
    w, h = 176, 190
    planks(s, 2, 2, w - 4, h - 4, MAHOGANY, 21)
    rim(s, 0, 0, w, h, seed=3)
    # the tube at the side: the waters one under another, the white air under them and the gold at the bottom, in a brass cage
    well(s, 10, 14, 12, 78, MAHOGANY)
    tones_ = [tones('1f6e6c', '37a79c', '86dccb', n=7), tones('0f3c60', '1d6794', '4a9cc0', n=7), tones('0a1734', '142c5c', '2c4f8c', n=7), tones('4a5864', '7d8e9a', 'b8c6ce', n=7), tones('020306', '07080c', '14161e', n=7),
              tones('b9b2ac', 'e6e2da', 'ffffff', n=7), tones('6e4c12', 'c8922c', 'ffe08a', n=7)]
    ends = [0, 150, 300, 450, 600, 750, 848, 900]
    for k in range(7):
        a, b = 16 + round(74 * ends[k] / 900), 16 + round(74 * ends[k + 1] / 900)
        for yy in range(a, b):
            for xx in range(12, 20):
                t = {12: 5, 13: 6, 14: 4, 15: 3, 16: 3, 17: 2, 18: 2, 19: 1}[xx]
                s.put(xx, yy, tones_[k][t])
        s.rect(11, b, 10, 1, BRASS[7])
    s.rect(11, 15, 10, 1, BRASS[9]); s.rect(10, 13, 12, 2, BRASS[6]); s.rect(10, 91, 12, 2, BRASS[4])
    # the shelf: a board with a lip, a place for each photograph
    s.paint(32, 46, 136, 5, MAHOGANY, np.repeat(np.array([[0.86], [0.70], [0.54], [0.36], [0.10]]), 136, axis=1))
    for i in range(6):
        well(s, 33 + i * 22, 27, 18, 18, MAHOGANY)
    # below: what they keep, on a strip of slate
    slate = tones('0c1216', '162027', '22303a', '314552', n=8)
    well(s, 32, 51, 136, 30, slate, deep=0.30)
    slots(s, 8, 108, MAHOGANY)
    s.rect(24, 97, w - 30, 1, MAHOGANY[1]); s.rect(24, 98, w - 30, 1, MAHOGANY[9])
    # a place on the shelf there is no board for: nailed over
    planks(s, 176, 0, 18, 18, MAHOGANY, 33, high=6, lie=0.30)
    for x, y in ((178, 2), (191, 2), (178, 14), (191, 14)):
        s.put(x, y, BRASS[9]); s.put(x + 1, y + 1, MAHOGANY[0])
    # the mark that goes down the tube
    s.rows(176, 18, """
.bB......Bb.
bBBb....bBBb
BWBBBBBBBBBB
BBBbbbbbbBBB
bBbdddddddBb
.bb......bb.
............""", {'b': BRASS[5], 'B': BRASS[8], 'W': BRASS[11], 'd': BRASS[2]})
    # the switch of the sounder: a plate with a lever and a glass; on, off
    lit = tones('14504e', '2f9c92', '8fe6d4', 'f0fff8', n=8); out = tones('0c1a1a', '1a2e2c', '34504a', '6a8a80', n=8)
    for k in range(2):
        x0, y0 = 176, 32 + k * 16
        yy, xx = np.mgrid[0:14, 0:24]
        s.paint(x0, y0, 24, 14, BRASS, np.clip(0.60 - yy / 14.0 * 0.22 + (1 - xx / 24.0) * 0.10, 0, 1))
        s.rect(x0, y0, 24, 1, BRASS[10]); s.rect(x0, y0, 1, 14, BRASS[9]); s.rect(x0, y0 + 13, 24, 1, BRASS[1]); s.rect(x0 + 23, y0, 1, 14, BRASS[2])
        for qx, qy in ((0, 0), (23, 0), (0, 13), (23, 13)):
            s.put(x0 + qx, y0 + qy, (0, 0, 0, 0))
        # the slot and the lever in it: up and down
        bone = tones('6a4a34', 'a8865c', 'd8bc8a', 'f6e8c4', n=8)
        s.rect(x0 + 3, y0 + 2, 6, 10, BRASS[3]); s.rect(x0 + 4, y0 + 3, 4, 8, MAHOGANY[0]); s.rect(x0 + 3, y0 + 11, 6, 1, BRASS[10])
        ky = y0 + (3 if k == 0 else 7)
        s.rect(x0 + 4, ky, 4, 4, bone[5]); s.rect(x0 + 4, ky, 4, 1, bone[7]); s.rect(x0 + 4, ky + 3, 4, 1, bone[1]); s.put(x0 + 7, ky + 1, bone[3]); s.put(x0 + 7, ky + 2, bone[3])
        # the glass
        glass = lit if k == 0 else out
        for y in range(8):
            for x in range(8):
                r = math.hypot(x - 3.5, y - 3.5)
                if r < 4.2:
                    s.put(x0 + 12 + x, y0 + 3 + y, BRASS[3] if r > 3.1 else glass[int(np.clip(6.4 - (x + y) * 0.55, 0, 7))])
    s.save('gui/deep_bell.png')


# ------------------------------------------------------------------ the ferrywoman's bench
def ferry():
    s = Sheet(512, 256)
    w, h = 280, 220
    planks(s, 2, 2, w - 4, h - 4, DRIFT, 41, high=20, lie=0.34)
    rim(s, 0, 0, w, h, seed=9)
    # a strip of oilcloth for what stands above
    oil = tones('2a2008', '5a4410', '8a6a18', 'b48c26', 'd4ac42', n=9)
    s.paint(40, 4, 200, 14, oil, np.repeat((0.36 + np.linspace(0.12, -0.14, 14))[:, None], 200, axis=1))
    for x in range(40, 240):
        if x % 4 < 2:
            s.put(x, 17, oil[1])
        s.put(x, 4, oil[6])
    # two trays let into the bench, between them a groove
    dark = tones('0e1412', '18201d', '242e29', '34403a', '4a574d', n=10)
    well(s, 6, 31, 118, 185, dark, deep=0.16); well(s, 126, 31, 148, 185, dark, deep=0.16)
    for k, (x, ww) in enumerate(((284, 114), (400, 71))):
        for state in range(3):
            y = state * 20
            ramp = DRIFT if state == 0 else MAHOGANY
            lie = (0.16, 0.50, 0.62)[state]
            s.paint(x, y, ww, 19, ramp, np.clip(lie + strokes(ww, 19, 50 + k * 3 + state, 0.05, (5, 14)) / 11, 0, 1))
            edge = (DRIFT[4], MAHOGANY[10], BRASS[9])[state]; low = (DRIFT[0], MAHOGANY[1], BRASS[4])[state]
            s.rect(x, y, ww, 1, edge); s.rect(x, y, 1, 19, edge); s.rect(x, y + 18, ww, 1, low); s.rect(x + ww - 1, y, 1, 19, low)
            for cx, cy in ((x, y), (x + ww - 1, y), (x, y + 18), (x + ww - 1, y + 18)):
                s.put(cx, cy, (0, 0, 0, 0))
    ink = {'k': rgb('0e1218'), 'd': BRASS[2], 'm': BRASS[5], 'b': BRASS[7], 'l': BRASS[9], 'w': BRASS[11], 'g': rgb('3c4a58'), 'G': rgb('66798a'), 'H': rgb('9fb2bf'), 'y': rgb('ffe08a'), 'Y': rgb('fff6cf'), 'o': rgb('f0a83c'),
           'r': rgb('6a3a22'), 'R': rgb('94603a'), 'e': rgb('e9e3d2'), 't': rgb('4f9a94'), 'T': rgb('2b6470'), 'q': rgb('8fd0c0')}
    icons = ("""
................
..kkkkkkkkkkkk..
.klllllllllllbk.
.klwbbbbbbbbwmk.
.klbdbbbbbbdbmk.
.klbbbbbbbbbbmk.
.klbbbbbbbbbbmk.
.klbbbbbbbbbbmk.
.klbbbbbbbbbbmk.
.klbbbbbbbbbbmk.
.klbdbbbbbbdbmk.
.klwbbbbbbbbwmk.
.kbmmmmmmmmmmdk.
..kkkkkkkkkkkk..
................
................""", """
..kkk......kkk..
.kHGgk....kHGgk.
.kHGgkkkkkkHGgk.
.kHGgllllllHGgk.
.kHGgwbbbbwHGgk.
.kHGgbdbbdbHGgk.
.kHGgbbbbbbHGgk.
.kHGgbbbbbbHGgk.
.kHGgbbbbbbHGgk.
.kHGgbbbbbbHGgk.
.kHGgbdbbdbHGgk.
.kHGgwbbbbwHGgk.
.kHGgmmmmmmHGgk.
.kHGgkkkkkkHGgk.
.kHGgk....kHGgk.
..kkk......kkk..""", """
..kkkkkkkkkkkk..
.kHGgkHHHHkHGgk.
.kHGgkGGGGkHGgk.
.kHGgkkkkkkHGgk.
.kHGgwbbbbwHGgk.
.kHGgbbbbbbHGgk.
kkkkkkkkkkkkkkkk
kHHHHHHHHHHHHHHk
kGdGGGGddGGGGdGk
kggggggggggggggk
kkkkkkkkkkkkkkkk
.kHGgbbbbbbHGgk.
.kHGgwbbbbwHGgk.
.kHGgkkkkkkHGgk.
.kHGgkGGGGkHGgk.
..kkkkkkkkkkkk..""", """
................
.....kkkkk......
....klllbbk.....
...kkkkkkkkk....
..klwllllbbbk...
..klyYYYYyobk...
..kbYYYYYYyok...
..kbYYYYYYyok...
..kbYYYYYYyok...
..kbyYYYYyoOk...
..kbbyyyyoomk...
..kmmbbbbmmdk...
...kkkkkkkkk....
.....kdddk......
.....kkkkk......
................""", """
......kkkk......
.....klbmk......
.....klbmdk.....
.....kllbmk.....
......klbmk.kkk.
.kkkk..klbkklbk.
klllbkkkllkllbmk
klbbbbbkwwkbbbmk
kmbbbdkwwkkbbbdk
.kmmdkkbbkkkddk.
..kkk.kmbbk.kk..
......kmblbk....
......kdmblk....
.......kdmbk....
........kkkk....
................""", """
................
.kkk............
kGGgk....kkkk...
kGkgkk..kGGGgk..
.kkGGgkkGGkkGgk.
...kGGgGGk..kgk.
....kGbgk...kk..
...kGGgGGk......
..kGgkkGGgkkkk..
.kGgk..kGGGbgk..
.kgk....kkGGGgk.
..k.......kkGGgk
.........kkGGkgk
........kGGGk.kk
.........kkk....
................""", """
................
................
...kkkkkkkkk....
...keeeeeeek....
...ketttqqek....
...ketttttek....
...keTTtttek....
...keTTTTtek....
...keeeeeeek....
...kkkkkkkkk....
.kkkkkkkkkkkkkk.
kRRRRRRRRRRRRRrk
krrrrrrrrrrrrrrk
.kkmkkkkkkkkmkk.
..kbk......kbk..
..kk........kk..""", """
............kkk.
...........kHHGk
.........kkkHGgk
........kHHkGgk.
.......kkkGGgk..
........kGGgGk..
.......kRrkkHk..
......kRrk.kk...
.....kRrk.......
....kRrk.kkk....
...kRrk.keeek...
..kRrk.kekkkek..
.kRrk..kekekek..
.krk...kekkkek..
..k.....keeek...
.........kkk....""", """
................
.....kkkkkk.....
...kkllllllkk...
..klllTTTTbbbk..
..klTTTqTTTTbk..
.klTTTTTqTTTTbk.
.klTTqTTTqTTTmk.
.klTTTqTTqTTTmk.
.kbTwTTqTqTTTmk.
.kbTTTqTTqTTTmk.
.kbTTqTTTqTTTdk.
..kbTTTTqTTTmk..
..kbbTTqTTTTdk..
...kkmmmmmdkk...
.....kkkkkk.....
................""")
    for i, t in enumerate(icons):
        s.rows(284 + i * 16, 64, t, ink)
    for k, c in enumerate((rgb('5c645c'), BRASS[9])):
        s.rows(480, 64 + k * 8, """
.......w....
.......ww...
wwwwwwwwww..
wwwwwwwwwww.
wwwwwwwwww..
.......ww...
.......w....
............""", {'w': c})
    # what the parts are made of, eight dots each: brass, a pearl, a chain, a shackle, a letter
    signs = {'k': rgb('140f10'), 'd': BRASS[2], 'm': BRASS[5], 'b': BRASS[8], 'l': BRASS[10],
             'p': rgb('7a76a6'), 'q': rgb('bdb8da'), 'w': rgb('e6e2f2'), 'r': rgb('dcb0c4'), 'g': rgb('3a4656'), 'G': rgb('66788a'), 'H': rgb('aebcc8'),
             'e': rgb('94703e'), 'o': rgb('d2ae70'), 'h': rgb('f2e0b0'), 's': rgb('e8785c')}
    for i, t in enumerate(("""
.....mbm
...mblbm
.mblblmd
mblblmdk
mlbbmdk.
dmmmdk..
.kddk...
...k....""", """
..pppp..
.pwwwqp.
pwwwwwqp
pwwwwwqp
pwwwwrqp
pqwwqrqp
.pqqqqp.
..pppp..""", """
.HHGk...
.Hk.Gk..
.Hk.Gk..
.GGHHGk.
..kHk.Gk
...Hk.Gk
...GGGGk
....kkkk""", """
..HHGk..
.HGkkGk.
.Hk..Gk.
.Hk..Gk.
blbbbbmd
kHkkkGkk
.Gk..gk.
........""", """
........
eeeeeeee
ehhhhooe
eehhooee
eoessoeo
eooeeooe
eeeeeeee
........""")):
        s.rows(284 + i * 8, 84, t, signs)
    s.save('gui/deep_ferry.png')


# ------------------------------------------------------------------ an album, a letter, a tag
def album():
    s = Sheet(512, 256)
    w, h = 292, 180
    hide = tones('081a1e', '0e2a30', '163e44', '20555a', '2f7072', '4a8e88', n=10)
    s.paint(0, 0, w, h, hide, 0.42 + strokes(w, h, 3, 0.04, (1, 2)) / 9)
    s.rect(0, 0, w, 1, hide[7]); s.rect(0, h - 1, w, 1, hide[0]); s.rect(0, 0, 1, h, hide[6]); s.rect(w - 1, 0, 1, h, hide[0])
    for cx, cy in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        s.put(cx, cy, (0, 0, 0, 0))
    # stitches along its edge, brass on its corners
    for x in range(12, w - 12, 5):
        s.rect(x, 3, 3, 1, hide[8]); s.rect(x, h - 4, 3, 1, hide[7])
    for fx in (False, True):
        for fy in (False, True):
            for i in range(11):
                for j in range(11 - i):
                    x, y = (w - 1 - i if fx else i), (h - 1 - j if fy else j)
                    if (i, j) != (0, 0):
                        s.put(x, y, BRASS[max(1, min(11, 7 + (2 if j == 0 and not fy or i == 0 and not fx else 0) - (4 if i + j == 10 else 0) - (1 if fy else 0) + (1 if (i + j) % 5 == 1 else 0)))])
    # the leaves: a few edges, then the page, darker towards the back of the book
    page = tones('8c7c5a', 'ab9a74', 'c4b48c', 'd6c8a2', 'e2d6b4', n=12)
    for side in (0, 1):
        x = 8 if side == 0 else w // 2
        ww = w // 2 - 8
        for k in range(3):
            s.rect(x - (2 - k if side == 0 else 0), 6 + k, ww + 2 - k, h - 10 - k, page[2 + k * 2])
        yy, xx = np.mgrid[0:h - 16, 0:ww]
        near = (ww - 1 - xx) if side == 0 else xx
        v = 0.82 - 0.60 * np.exp(-near / 5.0) + strokes(ww, h - 16, 60 + side, 0.004, (2, 5), 0.7) / 11
        s.paint(x, 8, ww, h - 16, page, np.clip(v, 0, 1))
        s.rect(x, 8, ww, 1, page[11]); s.rect(x, h - 9, ww, 1, page[4])
    s.rect(w // 2 - 1, 6, 2, h - 12, page[0])
    # the paper corners that hold a photograph: dark, folded
    dark = tones('16241f', '24382f', '365046', n=5)
    for k in range(4):
        for i in range(10):
            for j in range(10 - i):
                x, y = (300 + k % 2 * 10 + (9 - i if k % 2 else i)), (k // 2 * 10 + (9 - j if k // 2 else j))
                s.put(x, y, dark[1 if i + j == 9 else 4 if i == 0 or j == 0 else 3])
    s.save('gui/deep_album.png')


def ledger():
    """The book of the office: bound in worn calf, its pages ruled in blue and red; on the right a strip that shows how a line has been torn out."""
    s = Sheet(512, 256)
    w, h = 292, 180
    calf = tones('1c0f0c', '331a14', '4e2a1e', '6c3e2a', '8a573b', 'a97650', n=10)
    s.paint(0, 0, w, h, calf, 0.40 + strokes(w, h, 13, 0.04, (1, 2)) / 9)
    s.rect(0, 0, w, 1, calf[7]); s.rect(0, h - 1, w, 1, calf[0]); s.rect(0, 0, 1, h, calf[6]); s.rect(w - 1, 0, 1, h, calf[0])
    for cx, cy in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        s.put(cx, cy, (0, 0, 0, 0))
    page = tones('86714e', 'a99068', 'c6b088', 'dccaa4', 'ebdfc0', 'f5edd6', n=12)
    blue, red, faint = (150, 178, 190, 255), (196, 116, 100, 255), (196, 190, 164, 255)
    for side in (0, 1):
        x = 8 if side == 0 else w // 2
        ww = w // 2 - 8
        for k in range(3):
            s.rect(x - (2 - k if side == 0 else 0), 6 + k, ww + 2 - k, h - 10 - k, page[2 + k * 2])
        yy, xx = np.mgrid[0:h - 16, 0:ww]
        near = (ww - 1 - xx) if side == 0 else xx
        v = 0.82 - 0.55 * np.exp(-near / 5.0) + strokes(ww, h - 16, 70 + side, 0.004, (2, 5), 0.7) / 11
        s.paint(x, 8, ww, h - 16, page, np.clip(v, 0, 1))
        s.rect(x, 8, ww, 1, page[11]); s.rect(x, h - 9, ww, 1, page[4])
        # ruled by hand: a line under each entry, two red ones for the numbers and under the head of the page
        px = 13 if side == 0 else 151
        for r in range(8):
            s.rect(px, 45 + r * 20 - 20, 128, 1, blue if r else red)
        s.rect(px + 23, 14, 1, 151, red)
        s.rect(px, 23, 128, 1, red)
    s.rect(w // 2 - 1, 6, 2, h - 12, page[0])
    # where the line was: the next page shows through, and the edge of what was left is torn
    r = RNG(17)
    top, low = 3, 16
    for x in range(130):
        top = int(np.clip(top + r.integers(-1, 2), 2, 5)); low = int(np.clip(low + r.integers(-1, 2), 14, 18))
        whole = x < 24
        for y in range(20):
            if whole or y < top or y > low:
                continue
            c = page[4] if y == top else page[5] if y == top + 1 else page[10] if y == low else page[6]
            s.put(292 + x, y, c)
        if not whole and x % 9 == 4:
            s.put(292 + x, (top + low) // 2, faint)
    for y in range(3, 16):
        if y % 3 != 1:
            s.put(292 + 24, y, page[3])
    s.save('gui/deep_ledger.png')


def letter():
    s = Sheet(256, 256)
    w, h = 180, 200
    r = RNG(8)
    yy, xx = np.mgrid[0:h, 0:w]
    v = 0.77 + strokes(w, h, 1, 0.004, (2, 5), 0.7) / 13
    # rings where water has dried on it
    for cx, cy, rad in ((132, 160, 34), (26, 44, 22), (150, 40, 14)):
        d = np.hypot(xx - cx + (tile_noise(w, h, 12, 12, int(cx)) - 0.5) * 10, yy - cy)
        v -= np.where(np.abs(d - rad) < 0.8, 2, np.where(d < rad, 1, 0)) / 13
    # where it was folded
    for fy in (h // 3, 2 * h // 3):
        v[fy] -= 1 / 13; v[fy + 1] += 1 / 13
    v[:, w // 2] -= 1 / 13; v[:, w // 2 + 1] += 1 / 13
    ramp = tones('6c5f48', '94866a', 'b8aa8a', 'd2c6a6', 'e4dac0', 'f1ead6', n=14)
    s.paint(0, 0, w, h, ramp, np.clip(v, 0, 1))
    # faint lines to write along
    line = rgb('9fb6c4')
    for y in range(44, h - 18, 11):
        for x in range(14, w - 14):
            if (x * 7 + y) % 23:
                s.a[y, x, :3] = s.a[y, x, :3] * 0.80 + np.array(line[:3]) * 0.20
    # edges gone soft in the water
    for side in range(4):
        n = w if side < 2 else h
        d = np.rint(tile_noise(max(n, 24), 4, 8, 4, 20 + side)[1][:n] * 3.4 - 0.6).astype(int)
        for i in range(n):
            for k in range(max(0, d[i])):
                x, y = [(i, k), (i, h - 1 - k), (k, i), (w - 1 - k, i)][side]
                s.put(x, y, (0, 0, 0, 0))
            x, y = [(i, max(0, d[i])), (i, h - 1 - max(0, d[i])), (max(0, d[i]), i), (w - 1 - max(0, d[i]), i)][side]
            if s.a[y, x, 3]:
                s.put(x, y, ramp[8 if side in (0, 2) else 2])
    # a stamp nobody has struck: a fish under a moon
    fy, fx = 8, w - 36
    st = tones('1c4a54', '2f7076', '5aa29a', 'b8dccc', n=7)
    s.rect(fx, fy, 24, 20, ramp[13])
    for x in range(0, 24, 2):
        s.put(fx + x, fy, ramp[7]); s.put(fx + x, fy + 19, ramp[7])
    for y in range(0, 20, 2):
        s.put(fx, fy + y, ramp[7]); s.put(fx + 23, fy + y, ramp[7])
    s.paint(fx + 2, fy + 2, 20, 16, st, np.clip(0.55 - np.mgrid[0:16, 0:20][0] / 26.0, 0, 1))
    s.rows(fx + 4, fy + 3, """
...........mm...
..........mm....
..........mm....
...........mm...
................
....fff.........
..ffffff..f.....
.fkffffffff.....
..ffffff..f.....
....fff.........
................
.~~..~~..~~..~~.""", {'m': rgb('fff0b8'), 'f': rgb('f2d9a0'), 'k': rgb('1c4a54'), '~': st[5]})
    # and the ring of an ink stamp over the corner of it
    ink = np.array(rgb('3a3a6a')[:3])
    for a in range(200):
        t = a / 200 * math.tau
        for rad in (10, 13):
            x, y = int(round(fx - 2 + math.cos(t) * rad)), int(round(fy + 14 + math.sin(t) * rad))
            if 0 <= x < w and 0 <= y < h and s.a[y, x, 3] and r.random() > 0.25:
                s.a[y, x, :3] = s.a[y, x, :3] * 0.5 + ink * 0.5
    s.save('gui/deep_letter.png')


def tag():
    s = Sheet(256, 64)
    w, h = 176, 52
    yy, xx = np.mgrid[0:h, 0:w]
    v = 0.60 - (yy / h - 0.5) * 0.18 + strokes(w, h, 5, 0.03, (4, 12)) / 11
    s.paint(0, 0, w, h, BRASS, np.clip(v, 0, 1))
    for x in range(w):
        for y in range(h):
            dx, dy = min(x, w - 1 - x), min(y, h - 1 - y)
            r = 12
            out = dx < r and dy < r and math.hypot(r - dx - 0.5, r - dy - 0.5) > r
            hole = math.hypot(x - 11, y - h / 2 + 0.5)
            if out or hole < 4.2:
                s.put(x, y, (0, 0, 0, 0))
            elif hole < 5.6:
                s.put(x, y, BRASS[2 if y < h / 2 else 9])
            elif dx == 0 or dy == 0 or dx < r and dy < r and math.hypot(r - dx - 0.5, r - dy - 0.5) > r - 1.3:
                s.put(x, y, BRASS[10] if y < h / 2 and x < w - 4 else BRASS[1])
            elif dx == 2 or dy == 2:
                s.lift(x, y, 1, 1, -26)
    dark = tones('1a1006', '2a1c0a', '3c2a12', '55401e', n=8)
    well(s, 22, 14, 138, 20, dark, deep=0.30)
    s.rect(22, 33, 138, 1, BRASS[10]); s.rect(159, 15, 1, 19, BRASS[8])
    # scratches, where names have been before
    r = RNG(4)
    for _ in range(26):
        x, y, l = int(r.integers(24, 150)), int(r.integers(38, 48)), int(r.integers(3, 12))
        for i in range(l):
            if x + i < w - 8 and s.a[y, x + i, 3]:
                s.lift(x + i, y, 1, 1, 16)
    s.save('gui/deep_tag.png')


# ------------------------------------------------------------------ the hud
def hud():
    s = Sheet(128, 64)
    k = rgb('0c1a2a'); e = rgb('2a4a5c', 200)
    full = {'k': k, 'd': rgb('2f86a0'), 'm': rgb('62bcc6'), 'l': rgb('a8e8e0'), 'w': rgb('ffffff'), 'p': rgb('f6e6c0'), 'e': e, 'v': rgb('16283a', 170)}
    ball = """
..kkkkk..
.klllmmk.
klwwmmmdk
klwmmmmdk
klmmmmmdk
kmmmmmpdk
kmmmmpddk
.kddddDk.
..kkkkk..""".replace('D', 'd')
    empty = """
..kkkkk..
.keeeevk.
kevvvvvek
kevvvvvvk
kevvvvvvk
kvvvvvvvk
kevvvvvek
.kvvvvek.
..kkkkk..""".replace('kvvvvek', 'kvvvvvk')
    s.rows(0, 0, empty, full)
    lines = ball.strip('\n').split('\n'); hollow = empty.strip('\n').split('\n')
    for step in range(1, 5):
        # it is filled from below, and what is in it has a bright line on top
        rows = {1: 6, 2: 4, 3: 2, 4: 0}[step]
        out = [hollow[y] if y < rows else lines[y] for y in range(9)]
        if step < 4:
            out[rows] = ''.join('l' if c not in 'k.' else c for c in lines[rows])
        s.rows(step * 9, 0, '\n'.join(out), full)
    red = {'k': rgb('16141c'), 'r': rgb('d6452f'), 'R': rgb('ff8a62'), 'w': rgb('f4ead6'), 'y': rgb('ffe9a0')}
    s.rows(54, 0, """
...y...
..kyk..
.kRrrk.
.kwwwk.
.krrrk.
..kkk..
.......""", red)
    b = {'k': rgb('140f0a'), 'd': BRASS[3], 'm': BRASS[6], 'l': BRASS[9], 'g': rgb('8fe0d8'), 'G': rgb('4fa8ac')}
    s.rows(64, 0, """
....kk....
...kldk...
..kllmdk..
.klllmmdk.
.kmmmmmdk.
.kgGkgGkk.
.kgGkgGkk.
.kgGkgGkk.
.klmmmmdk.
kllmmmmddk
.kkkkkkkk.""", b)
    s.save('gui/deep_hud.png')


# ------------------------------------------------------------------ the card a photograph is printed on
def card():
    s = Sheet(32, 32)
    p = tones('a79c84', 'c8bea6', 'e2dac4', 'f2ecda', 'fffaec', n=9)
    s.paint(0, 0, 14, 13, p, np.clip(0.80 + (tile_noise(14, 13, 3, 3, 2) - 0.5) * 0.12, 0, 1))
    s.rect(0, 0, 14, 1, p[8]); s.rect(0, 12, 14, 1, p[3]); s.rect(13, 0, 1, 13, p[4])
    s.paint(0, 16, 14, 13, p, np.clip(0.60 + (tile_noise(14, 13, 4, 4, 3) - 0.5) * 0.16, 0, 1))
    s.rect(0, 28, 14, 1, p[2]); s.rect(13, 16, 1, 13, p[3])
    for y, l in ((19, 8), (21, 10), (23, 6)):
        s.rect(2, y, l, 1, rgb('8a93a0'))
    s.save('item/deep_photo_paper.png')


# ------------------------------------------------------------------ motes
def dot(n, f):
    a = np.zeros((n, n, 4)); c = (n - 1) / 2
    for y in range(n):
        for x in range(n):
            a[y, x] = f(x - c, y - c)
    return image(a)


def motes():
    def soft(x, y, r, c, top=255):
        d = math.hypot(x, y) / r
        return c[:3] + (top * max(0.0, 1 - d) ** 0.9,) if d < 1 else (0, 0, 0, 0)
    save(dot(4, lambda x, y: (235, 250, 246, 255 if abs(x) < 1 and abs(y) < 1 else 110 if abs(x) < 1 or abs(y) < 1 else 0)), 'particle/deep_mote_0.png')
    save(dot(3, lambda x, y: (226, 244, 240, 255 if x == 0 and y == 0 else 130 if x == 0 or y == 0 else 0)), 'particle/deep_mote_1.png')
    save(dot(2, lambda x, y: (240, 246, 232, 210)), 'particle/deep_mote_2.png')
    for i, r in enumerate((2.6, 3.4, 4.0, 4.0)):
        n = tile_noise(8, 8, 4, 4, 5 + i)
        save(dot(8, lambda x, y: (232, 240, 240, 190 * max(0, 1 - math.hypot(x, y) / r) * (0.6 + 0.8 * n[int(y + 3.5), int(x + 3.5)]) if math.hypot(x, y) < r else 0)), f'particle/deep_steam_{i}.png')
    for i, (r, w) in enumerate(((2.2, 1.2), (3.6, 1.1), (5.2, 1.0), (6.8, 0.9))):
        save(dot(16, lambda x, y: (190, 232, 255, 255 * max(0, 1 - abs(math.hypot(x, y) - r) / w))), f'particle/deep_song_{i}.png')
    save(dot(8, lambda x, y: (255, 226, 150, 255 if abs(x) + abs(y) < 1.6 else 150 if abs(x) + abs(y) < 2.6 else 60 if abs(x) < 1 or abs(y) < 1 else 0)), 'particle/deep_trail_0.png')
    save(dot(8, lambda x, y: (255, 240, 200, 255 if abs(x) + abs(y) < 1.6 else 110 if abs(x) < 1 or abs(y) < 1 else 0)), 'particle/deep_trail_1.png')
    # a pale moth, its wings open and shut
    pale = {'a': (206, 214, 222, 255), 'b': (236, 238, 232, 255), 'c': (255, 250, 226, 255), 'd': (150, 162, 178, 255)}
    for i, rows in enumerate(('.a....a.\nabb..bba\nabbccbba\n.abccba.\n..dccd..\n.abddba.\n..a..a..\n........', '...aa...\n..abba..\n..abba..\n...cc...\n...cc...\n...dd...\n........\n........')):
        a = np.zeros((8, 8, 4))
        for y, row in enumerate(rows.split('\n')):
            for x, c in enumerate(row):
                if c != '.':
                    a[y, x] = pale[c]
        save(image(a), f'particle/deep_moth_{i}.png')
    where = os.path.join(ASSETS, 'particles')
    for name, n in (('mote', 3), ('steam', 4), ('song', 4), ('trail', 2), ('moth', 2)):
        json.dump({'textures': [f'dreamrift:deep_{name}_{i}' for i in range(n)]}, open(os.path.join(where, f'deep_{name}.json'), 'w'), indent=2)


def sparks():
    """A spark in the Silence: hard and white in the middle, and about it a glow in four steps, no more, as a lamp has on a wet night. And the steps one leaves on the black ground: a boot, and beside it a bare foot."""
    glow = ((1.5, (255, 255, 255, 255)), (2.6, (255, 246, 222, 210)), (4.1, (255, 224, 168, 104)), (6.0, (255, 196, 120, 44)), (7.8, (255, 170, 96, 17)))
    def at(x, y):
        r = math.hypot(x, y)
        a = next((c for q, c in glow if r <= q), (0, 0, 0, 0))
        # two fine rays, level and upright
        if (abs(x) < 0.6 or abs(y) < 0.6) and 2.6 < r <= 7.0:
            a = (255, 236, 200, 150 if r < 4.6 else 84)
        return a
    save(dot(16, at), 'environment/deep_spark.png')
    a = np.zeros((16, 16, 4))
    boot = ('..xxxx..', '.xxxxxx.', '.xxxxxx.', '.xoooox.', '.xxxxxx.', '.xoooox.', '.xxxxxx.', '..xxxx..', '........', '........', '..xxxx..', '..xoox..', '..xoox..', '..xxxx..', '...xx...', '........')
    foot = ('.....x..', '.x.x.xx.', '.x.x.xx.', '........', '.xxxxxx.', '.xxxxxx.', '..xxxxx.', '...xxxx.', '....xxx.', '....xxx.', '....xx..', '...xxx..', '..xxxx..', '..xxxx..', '..xxxx..', '...xx...')
    for k, rows in enumerate((boot, foot)):
        for y, row in enumerate(rows):
            for x, c in enumerate(row):
                if c != '.':
                    edge = any(not (0 <= y + dy < 16 and 0 <= x + dx < 8) or rows[y + dy][x + dx] == '.' for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                    a[y, x + k * 8] = (255, 255, 255, 92 if c == 'o' else 255 if edge else 190)
    save(image(a), 'environment/deep_prints.png')


def goldfish():
    """The counter of the goldfish: three places cut into a slab of green glass, water behind them; the bubbles of its memory at the top right, whole, bursting, gone."""
    s = Sheet(256, 256)
    w, h = 176, 92
    glass = tones('0a2a30', '11404a', '1b5a62', '2a7a7e', '46a09c', '7cc8ba', 'c4eedc', n=14)
    yy, xx = np.mgrid[0:h, 0:w]
    # (the deeper the darker; and the light that comes through water is a few short waves on it)
    s.paint(0, 0, w, h, glass, np.clip(0.40 - yy / h * 0.20, 0, 1))
    r = RNG(5)
    for _ in range(26):
        x, y = int(r.integers(6, w - 16)), int(r.integers(24, h - 6))
        for i, dy in enumerate((0, -1, -1, 0, 0, 1, 1, 0)[:int(r.integers(4, 9))]):
            s.put(x + i, y + dy, glass[6 if y < 60 else 5])
    s.rect(0, 0, w, 1, glass[12]); s.rect(0, 0, 1, h, glass[11]); s.rect(0, h - 1, w, 1, glass[1]); s.rect(w - 1, 0, 1, h, glass[2])
    s.rect(1, 1, w - 2, 1, glass[10]); s.rect(1, h - 2, w - 2, 1, glass[2]); s.rect(1, 1, 1, h - 2, glass[8]); s.rect(w - 2, 1, 1, h - 2, glass[3])
    for cx, cy in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        s.put(cx, cy, (0, 0, 0, 0))
    for x in range(8, 100):                                                       # under its name a line of sand
        s.put(x, 19, glass[4] if x % 5 else glass[6])
    # a place on the counter: nothing to pay with, enough to pay with, under one's hand
    for k in range(3):
        x0, y0 = k * 52, 96
        ramp = tones(*(('0c2026', '14323a', '1e464e', '2c5e64'), ('12383e', '1c5a5e', '2c7e7e', '54aaa0'), ('4a3414', '7c5a22', 'b4883a', 'f0cc7a'))[k], n=9)
        s.paint(x0, y0, 50, 54, ramp, 0.34 + (np.mgrid[0:54, 0:50][0] / 54.0) * 0.12)
        s.rect(x0, y0, 50, 1, ramp[1]); s.rect(x0, y0, 1, 54, ramp[1]); s.rect(x0, y0 + 53, 50, 1, ramp[8]); s.rect(x0 + 49, y0, 1, 54, ramp[7])
        # what it is stands in a round of light, what it costs in a trough under that
        for y in range(32):
            for x in range(50):
                r = math.hypot(x - 24.5, y - 15.5)
                if r < 16.0:
                    s.put(x0 + x, y0 + y + 1, ramp[5 if r < 14.6 else 6 if y < 16 else 3])
        s.rect(x0 + 5, y0 + 34, 40, 18, ramp[1]); s.rect(x0 + 5, y0 + 51, 40, 1, ramp[5]); s.rect(x0 + 5, y0 + 34, 40, 1, ramp[0])
        for cx, cy in ((0, 0), (49, 0), (0, 53), (49, 53)):
            s.put(x0 + cx, y0 + cy, (0, 0, 0, 0))
    pal = {'o': (196, 240, 232, 255), 'w': (255, 255, 255, 255), 'i': (124, 200, 196, 120), 'x': (210, 246, 240, 200)}
    for k, rows in enumerate(('..ooo../.oiiio./oiwiiio/oiiiiio/oiiiiio/.oiiio./..ooo..', 'x..o..x/.o...o./......./o..x..o/......./.o...o./x..o..x', '......./......./......./...x.../......./......./.......')):
        for y, row in enumerate(rows.split('/')):
            for x, c in enumerate(row):
                if c != '.':
                    s.put(180 + k * 8 + x, y, pal[c])
    s.save('gui/deep_goldfish.png')


def pearl_table():
    """The pearl table: a sheet of nacre in a rim of shell; on its left a niche for the thing with three dents for pearls under it, on the right room for what it tells; below, one's pockets in a tray."""
    s = Sheet(512, 512)
    w, h = 286, 218
    nacre = tones('9a94b4', 'bcb4cc', 'd8cfe0', 'ece4ec', 'f8f2f2', 'ffffff', n=16)
    valve = tones('3e3246', '5e4c5e', '86707a', 'b0938a', 'd4b8a2', 'f0dcc4', n=12)
    dark = tones('2c2838', '443e54', '625a74', '8a82a0', n=9)
    yy, xx = np.mgrid[0:h, 0:w]
    # nacre lies in long wavering bands, one with rose in it and the next with green, and its light in strokes along them
    s.paint(0, 0, w, h, nacre, 0.60 + strokes(w, h, 5, 0.012, (8, 26), 0.8) / 15)
    band = np.sin(yy * 0.075 + tile_noise(w, h, 70, 40, 21) * 5.0 + xx * 0.013)
    a = s.a[:h, :w]
    for i in range(3):
        a[..., i] = np.where(band > 0.35, a[..., i] * 0.88 + (246, 206, 220)[i] * 0.12, np.where(band < -0.35, a[..., i] * 0.88 + (198, 236, 224)[i] * 0.12, a[..., i]))
    # the rim: ribs of the shell all round
    for x in range(w):
        for k in range(5):
            t = 0.55 + (0.16 if (x // 2) % 2 == 0 else -0.12) - k * 0.05
            s.put(x, k, valve[int(np.clip(t + 0.16, 0, 1) * 11)]); s.put(x, h - 1 - k, valve[int(np.clip(t - 0.22, 0, 1) * 11)])
    for y in range(5, h - 5):
        for k in range(5):
            t = 0.52 + (0.16 if (y // 2) % 2 == 0 else -0.12) - k * 0.05
            s.put(k, y, valve[int(np.clip(t + 0.10, 0, 1) * 11)]); s.put(w - 1 - k, y, valve[int(np.clip(t - 0.16, 0, 1) * 11)])
    s.rect(0, 0, w, 1, valve[11]); s.rect(0, 0, 1, h, valve[10]); s.rect(0, h - 1, w, 1, valve[0]); s.rect(w - 1, 0, 1, h, valve[1])
    s.rect(5, 5, w - 10, 1, valve[2]); s.rect(5, 5, 1, h - 10, valve[3]); s.rect(5, h - 6, w - 10, 1, nacre[15]); s.rect(w - 6, 5, 1, h - 10, nacre[15])
    for cx, cy in ((0, 0), (1, 0), (0, 1), (w - 1, 0), (w - 2, 0), (w - 1, 1), (0, h - 1), (1, h - 1), (0, h - 2), (w - 1, h - 1), (w - 2, h - 1), (w - 1, h - 2)):
        s.put(cx, cy, (0, 0, 0, 0))
    def tray(x, y, ww, hh, deep=0.0):
        s.paint(x, y, ww, hh, nacre, np.full((hh, ww), min(1.0, 0.42 + deep)))
        s.rect(x, y, ww, 1, dark[5]); s.rect(x, y, 1, hh, dark[6]); s.rect(x, y + hh - 1, ww, 1, nacre[15]); s.rect(x + ww - 1, y, 1, hh, nacre[14])
    def slot(x, y):
        s.rect(x - 1, y - 1, 18, 18, dark[5]); s.rect(x, y, 17, 17, nacre[15]); s.rect(x, y, 16, 16, nacre[4])
        s.rect(x, y, 16, 1, nacre[2]); s.rect(x, y, 1, 16, nacre[2])
    # the shell the thing lies in: a fan of ribs spread out behind its place
    cx, cy = 51, 50
    for y in range(18, 54):
        for x in range(24, 79):
            dx, dy = x - cx + 0.5, cy - y + 0.5
            r = math.hypot(dx, dy * 1.05)
            if dy < 0 or r > 27.5:
                continue
            ang = math.atan2(dx, dy + 0.001)
            rib = math.cos(ang * 13.0)
            edge = 26.0 + 1.5 * rib
            if r > edge or abs(ang) > 1.42:
                continue
            t = 0.66 + 0.16 * rib - 0.16 * (1 - r / 27.0) + (0.10 if r > edge - 2.0 else 0.0) - 0.08 * abs(ang)
            ramp = valve if r > edge - 2.6 else nacre
            s.put(x, y, ramp[int(np.clip(t if ramp is valve else t + 0.02, 0, 1) * (len(ramp) - 1))])
    s.rect(41, 50, 21, 4, valve[6]); s.rect(41, 50, 21, 1, valve[9]); s.rect(41, 53, 21, 1, valve[2])
    slot(43, 32); slot(43, 63)
    # room for what it tells
    tray(98, 10, 180, 120, 0.24)
    for r in range(3):
        for c in range(9):
            slot(62 + c * 18, 136 + r * 18)
    for c in range(9):
        slot(62 + c * 18, 194)
    # a dent, empty and with its pearl
    for k in (0, 1):
        for y in range(8):
            for x in range(8):
                r = math.hypot(x - 3.5, y - 3.5)
                if r < 4.1:
                    s.put(k * 9 + x, 220 + y, dark[3 if y < 3 else 6] if r > 3.0 or not k else nacre[15 if x + y < 5 else 11 if x + y < 9 else 6])
    # the button: at rest, to be pressed, under one's hand
    for k in range(3):
        y0 = 230 + k * 16
        ramp = tones(*(('8c86a0', 'aaa4ba', 'c4bece', 'd8d2de'), ('5a9a94', '84bcb0', 'aedacb', 'd6f2e4'), ('c49a4a', 'e0bc6c', 'f4da98', 'fff2cc'))[k], n=9)
        s.paint(0, y0, 74, 15, ramp, 0.62 - np.mgrid[0:15, 0:74][0] / 15.0 * 0.22)
        s.rect(0, y0, 74, 1, ramp[8]); s.rect(0, y0, 1, 15, ramp[7]); s.rect(0, y0 + 14, 74, 1, ramp[0]); s.rect(73, y0, 1, 15, ramp[1])
        for qx, qy in ((0, 0), (73, 0), (0, 14), (73, 14)):
            s.put(qx, y0 + qy, (0, 0, 0, 0))
    # how much it has lived through: a groove, and what fills it
    s.rect(0, 280, 172, 5, dark[6]); s.rect(1, 281, 170, 3, dark[3]); s.rect(0, 284, 172, 1, nacre[14])
    sea = tones('2a6a72', '4a9a96', '86cab4', 'd2f0d8', n=9)
    s.rect(0, 286, 172, 5, sea[1]); s.rect(0, 287, 172, 1, sea[7]); s.rect(0, 288, 172, 2, sea[5])
    for x in range(0, 172, 16):
        s.rect(x, 286, 1, 5, sea[2])
    # a memory to be chosen: a strip of paper laid on the nacre
    for k in range(2):
        y0 = 292 + k * 32
        pap = tones(*(('c8c0b4', 'ded6c6', 'eee8d8', 'fbf8ec'), ('d8b878', 'f0d89a', 'fcebbc', 'fffbe6'))[k], n=9)
        s.paint(0, y0, 172, 31, pap, 0.66 + strokes(172, 31, 70 + k, 0.01, (2, 6), 0.7) / 8)
        s.rect(0, y0, 172, 1, pap[8]); s.rect(0, y0 + 30, 172, 1, pap[0]); s.rect(0, y0, 1, 31, pap[7]); s.rect(171, y0, 1, 31, pap[1])
        for qx, qy in ((0, 0), (171, 0), (0, 30), (171, 30)):
            s.put(qx, y0 + qy, (0, 0, 0, 0))
    s.save('gui/deep_pearl_table.png')


def shader():
    d = {'targets': ['swap'], 'passes': [{'name': 'color_convolve', 'intarget': 'minecraft:main', 'outtarget': 'swap', 'uniforms': [{'name': 'Saturation', 'values': [1.0]}]}, {'name': 'blit', 'intarget': 'swap', 'outtarget': 'minecraft:main'}]}
    json.dump(d, open(os.path.join(ASSETS, 'shaders', 'post', 'deep.json'), 'w'), indent=2)


def main():
    for f in (skin_of_water, stream, bell, ferry, album, ledger, letter, tag, hud, card, motes, sparks, goldfish, pearl_table, shader):
        f()
    import deep3_gui
    for f in deep3_gui.ALL.values():
        f()
    print('drawn flat', 15 + len(deep3_gui.ALL))


if __name__ == '__main__':
    main()
