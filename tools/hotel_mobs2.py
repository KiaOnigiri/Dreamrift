"""Those of the floors 21 to 60: the Matron, the Oversleeper in his four nightshirts, and the arm of the Neighbour. hotel_mobs.py runs this file after its own.
Everything here is painted as one body on the models of hotel/client/UpperModels.java."""
import numpy as np
from form import noise3
from tone import tones, at, blend
from skin import _smooth

U = 'hotel/client/UpperModels.java'

def hanging(depth, wide=1.5, long=0.16, cell=2.2):
    """Cloth that hangs: its folds run down and on from one box into the next."""
    def g(t, seed):
        side = t.f >= 2
        a = np.arctan2(t.p[:, 0], -t.p[:, 2]) * 6.0                                 # round the body, so that a fold does not break at an edge
        q = np.stack([a * wide, t.p[:, 1] * long, np.zeros(len(a))], 1)
        return (noise3(q, cell, seed) - 0.5) * 2 * depth * side + (noise3(t.p, 4.5, seed + 3) - 0.5) * depth * 0.7
    return g

LINEN_ = Stuff(('121826', '1c2534', '293546', '394859', '536375', '738493', '98a6b0', 'bfc9cc', 'e2e6e1'), n=22, round=0.55, contrast=1.0, grain=hanging(0.13), rise=0.30, shade=0.36, lift=-0.03, rim=0.03)
CASE_ = Stuff(('2a3040', '454d5f', '687182', '8d96a2', 'b2b9bd', 'd2d6d2', 'ebebe2', 'faf8ee'), n=22, round=0.80, contrast=0.95, grain=(3.0, 0.03), rise=0.10, shade=0.30, lift=0.03)
GREYSKIN = Stuff(('14131c', '272632', '40404e', '5e5f6c', '80828a', 'a3a4a6', 'c4c3bf'), n=18, round=0.75, contrast=1.1, grain=(1.6, 0.05), rise=0.10, shade=0.30, lift=-0.02)
SNOWY = Stuff(('5c6474', '828a98', 'a8aeb6', 'c9cdcf', 'e2e3df', 'f5f3ea'), n=16, round=0.35, contrast=1.0, grain=(2.5, 0.03), rise=0.06, shade=0.30, lift=0.06)
OLD_BRASS = BRASSY.but(ramp=('241204', '4a2a08', '76500f', 'a57a20', 'cda43c', 'ecd070', 'fdf2b8'), n=16, lift=0.0)

# ------------------------------------------------------------------------------------------------ those who have overslept
SLEEPY = (   # the stripes of the shirt and the cap (dark, light), and the velvet of the chair he has grown into
    (('2b3a5c', '4e6590', '8ba0c0'), ('8b8478', 'b9b1a2', 'e4ddcc'), ('1c040a', '3a0812', '5e121e', '86222e', 'ac3e42', 'cc6a60')),
    (('4a1626', '7c2e3e', 'b06468'), ('8a8076', 'b8ada0', 'e6dccb'), ('04120f', '0a2620', '123f35', '205c4c', '397a66', '609c86')),
    (('22402c', '446a48', '86a67c'), ('85806c', 'b4ad92', 'e0d9bc'), ('160c02', '35200a', '5c3c12', '87601e', 'b28836', 'd4b264')),
    (('3a2e52', '625080', '9c8cb4'), ('7f7a86', 'aaa5ae', 'd6d1d4'), ('060a1a', '0e1734', '182a56', '29427c', '45639e', '7390c0')),
)
# ------------------------------------------------------------------------------------------------ an arm out of the wall
# ------------------------------------------------------------------------------------------------ the giant. A texel of him is no larger than one of a block, so there is room for every wrinkle
def strands(depth, along=1, fine=0.62, long=0.055, wave=3.0, way=11.0):
    """Hair: long strokes that run down one axis of the body, sway, and part here and there."""
    def g(t, seed):
        p = t.p.copy()
        q = np.empty_like(p)
        run = p[:, along]
        others = [k for k in range(3) if k != along]
        sway = np.sin(run / way) * wave * 0.5 + (noise3(p, 17.0, seed + 5) - 0.5) * wave * 2.4
        q[:, 0] = (p[:, others[0]] + sway) * fine; q[:, 1] = run * long; q[:, 2] = p[:, others[1]] * fine
        locks = noise3(np.stack([(p[:, others[0]] + sway) * 0.16, run * 0.018, p[:, others[1]] * 0.16], 1), 1.0, seed + 9)
        return (noise3(q, 1.0, seed) - 0.5) * 2 * depth + (locks - 0.5) * depth * 1.5
    return g

def folds_(depth, axis=2, every=9.0):
    """Cloth on a bent arm: creases that run round it, close together where it bends and far apart where it does not."""
    def g(t, seed):
        run = t.p[:, axis] + (noise3(t.p, 15.0, seed) - 0.5) * 16.0
        w = np.sin(run / every * 2.4) * (0.35 + 0.65 * noise3(t.p, 34.0, seed + 2))
        return w * depth + (noise3(t.p, 6.0, seed + 3) - 0.5) * depth * 0.7
    return g

GSKIN = ('1a1216', '33222a', '50383a', '70504a', '926c5e', 'b18a76', 'cbaa92', 'e2c8ae', 'f2e2cc')
VIOLET_, CREAM_ = tones('140a22', '2a1846', '43286a', '5f4388', '8062a6', 'a78cc6', 'd2bee4', n=24), tones('2c241f', '5a4c40', '8a7966', 'b3a288', 'd2c3a6', 'e8dcc2', 'f8f0de', n=24)

def _lum(c):
    return (0.30 * c[0] + 0.59 * c[1] + 0.11 * c[2]) / 255.0

# ------------------------------------------------------------------------------------------------ shadows on a sheet
@mob
def shades():
    """Three who walk behind the washing, each in three steps, and standing with the head turned: a gentleman in a hat, a lady with a parasol, and somebody with far too long a back.
    A cell is 24 by 40 texels, that is one and a half blocks by two and a half; the feet are at its foot. Paler towards the edge, as a shadow on cloth is."""
    CW, CH, K = 24, 40, 4
    img = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
    def stick(x, y, a, b, r0, r1=None):
        r1 = r0 if r1 is None else r1
        dx, dy = b[0] - a[0], b[1] - a[1]
        k = min(1.0, max(0.0, ((x - a[0]) * dx + (y - a[1]) * dy) / max(1e-6, dx * dx + dy * dy)))
        return math.hypot(x - a[0] - dx * k, y - a[1] - dy * k) - (r0 + (r1 - r0) * k)
    def legs(x, y, s, hip, w, long=1.0):
        a = {0: 0.0, 1: 4.2, 2: -4.2, 3: 1.4}[s]
        f = 39.0
        k = (hip + f) / 2.0
        return min(stick(x, y, (12, hip), (12 + a * 0.55 + 0.5, k), w), stick(x, y, (12 + a * 0.55 + 0.5, k), (12 + a - (1.2 if a > 0 else 0), f - 1.2), w * 0.8), stick(x, y, (12 + a - (1.2 if a > 0 else 0), f - 0.8), (12 + a + 2.0, f - 0.8), 0.9),
                   stick(x, y, (12, hip), (12 - a * 0.55, k), w), stick(x, y, (12 - a * 0.55, k), (12 - a, f - 1.2), w * 0.8), stick(x, y, (12 - a, f - 0.8), (12 - a + 2.0, f - 0.8), 0.9))
    def gentleman(x, y, s):
        d = min(legs(x, y, s, 24, 1.7), stick(x, y, (12, 13.5), (12, 23), 3.4, 2.9))
        d = min(d, stick(x, y, (12, 24), (12, 28), 3.3, 3.9))                                       # the skirts of a coat
        sw = {0: 0, 1: 2.6, 2: -2.6, 3: 0}[s]
        d = min(d, stick(x, y, (12, 14), (12 + sw, 19.5), 1.4), stick(x, y, (12 + sw, 19.5), (12.8 + sw * 1.7, 25), 1.2), stick(x, y, (13.4 + sw * 1.7, 24.5), (16.6 + sw * 1.4, 38), 0.45))   # and a cane
        d = min(d, stick(x, y, (12, 11), (12.4, 8.6), 1.4), stick(x, y, (12.3, 7.6), (12.5, 6.4), 2.5))
        if s != 3:
            d = min(d, stick(x, y, (14.4, 7.6), (15.6, 8.0), 0.6))                                   # a nose
        d = min(d, stick(x, y, (8.6, 4.4), (16.4, 4.4), 0.6), max(abs(x - 12.5) - 2.6, abs(y - 2.4) - 2.1))
        return d
    def lady(x, y, s):
        d = min(stick(x, y, (12, 14), (12, 19), 2.7, 2.0), stick(x, y, (12, 20), (12 + (0.6 if s == 1 else -0.6 if s == 2 else 0), 36.4), 2.4, 6.2))
        if y > 37.6 + 0.5 * math.sin(x * 1.3 + s * 2):
            d = max(d, 1.0)
        d = min(d, stick(x, y, (12, 11.5), (12.2, 9.4), 1.0), stick(x, y, (12.2, 8.2), (12.4, 7.6), 2.2), stick(x, y, (10.0, 6.4), (10.4, 6.8), 1.9))      # hair put up
        if s != 3:
            d = min(d, stick(x, y, (14.2, 8.2), (15.0, 8.5), 0.5))
        d = min(d, stick(x, y, (12, 14.4), (15.0, 18.0), 1.0), stick(x, y, (15.0, 18.0), (17.2, 14.8), 0.9), stick(x, y, (17.4, 16.5), (14.6, 1.6), 0.4))
        c = math.hypot((x - 14.4) / 9.4, (y - 5.4) / 5.0)                                            # the parasol
        if y < 5.4 - 0.7 * abs(math.sin((x - 14.4) * 0.67)):
            d = min(d, (c - 1.0) * 5.0)
        return d
    def long_one(x, y, s):
        d = legs(x, y, s, 27, 1.2)
        d = min(d, stick(x, y, (11.4, 27), (10.0, 18), 1.9, 2.0), stick(x, y, (10.0, 18), (12.4, 9.5), 2.0, 2.1), stick(x, y, (12.4, 9.5), (16.0, 5.6), 1.6, 0.9))
        d = min(d, stick(x, y, (16.6, 6.4), (17.6, 9.2), 1.9, 1.1) if s != 3 else stick(x, y, (16.4, 5.4), (16.4, 8.4), 1.9))
        sw = {0: 0, 1: 1.6, 2: -1.6, 3: 0}[s]
        d = min(d, stick(x, y, (12.2, 11.5), (15.4 + sw, 19.5), 0.95), stick(x, y, (15.4 + sw, 19.5), (15.0 + sw * 2.4, 31), 0.8))
        for k in range(3):
            d = min(d, stick(x, y, (15.0 + sw * 2.4, 31), (14.0 + k * 1.2 + sw * 2.4, 35.5), 0.35))
        return d
    for row, who in enumerate((gentleman, lady, long_one)):
        for s in range(4):
            for j in range(CH):
                for i in range(CW):
                    a = 0.0
                    for q in range(K):
                        for r in range(K):
                            d = who(i + (q + 0.5) / K, j + (r + 0.5) / K, s)
                            a += min(1.0, max(0.0, 0.5 - d / 1.5))
                    a = a / (K * K)
                    # softer towards the head, which is farther from the cloth than the feet
                    if a > 0.02:
                        img.putpixel((s * 32 + 4 + i, row * 42 + 1 + j), (16, 15, 26, int(255 * min(1.0, a) ** 0.9)))
    save(img, 'entity/hotel_shades.png')
