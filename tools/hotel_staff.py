"""The staff of the house: the Porter, the bellhop, the Liftman, the cart, the Paperer. hotel_mobs.py runs this file; each is painted as one body on its model in
hotel/client/HotelModels.java, the light and the folds running on from one box into the next."""
import numpy as np
from form import noise3
from tone import tones, at, blend
from skin import _smooth

NIGHTBLUE = Stuff(('04050c', '080b1b', '0e142c', '161e40', '1f2b55', '2d3b6b', '435487', '6b7fab'), n=22, round=0.55, contrast=1.0, grain=(3.0, 0.045), rise=0.12, shade=0.34, lift=-0.05, rim=0.03)
BELL = Stuff(('1d0d03', '46260a', '774812', 'a9741e', 'd4a238', 'efc95e', 'fbe69a', 'fffce6'), n=26, round=0.92, contrast=1.22, grain=None, rise=0.0, shade=0.30, lift=-0.02)
GILT = Stuff(('2a1404', '5c360a', '91611a', 'bd8c2c', 'dfb548', 'f4d97e', 'fff4c4'), n=20, round=0.6, contrast=1.2, grain=None, rise=0.03, shade=0.26, lift=0.02)
KID = Stuff(('6e6878', '98929e', 'bdb8bf', 'dad6d8', 'eeebe8', 'fbf9f4'), n=18, round=0.70, contrast=1.0, grain=(2.0, 0.02), rise=0.04, shade=0.28, lift=0.08)
LACQUER = Stuff(('020204', '07070b', '101016', '1d1d26', '33333f', '56566a', '9090a8'), n=20, round=0.55, contrast=1.3, grain=None, rise=0.04, shade=0.25, lift=0.0)
VOID = Stuff(('000001', '030207', '07050c'), n=5, round=0.2, contrast=0.4, grain=None, rise=0.0, shade=0.2, lift=-0.1, solid=False)
IVORY = ('5a3f22', '96713e', 'c9a668', 'e8d3a0', 'f8eecb', 'fffcee')
PLUM_ = Stuff(('12020a', '2a0814', '4a1122', '6e1d30', '943245', 'b8545f', 'd88a88'), n=22, round=0.5, contrast=1.05, grain=(3.0, 0.045), rise=0.12, shade=0.32, lift=0.0, rim=0.03)
HIDE_ = Stuff(('170904', '321a0b', '542f16', '784822', '9c6635', 'bf8a54', 'dfb685'), n=22, round=0.32, contrast=1.05, grain=(2.4, 0.07), rise=0.10, shade=0.34, lift=0.0, rim=0.04)
MOSSY = HIDE_.but(ramp=('04100b', '0b2217', '153a28', '225540', '38745a', '5b987c', '90c0a8'), n=22)
WINEHIDE = HIDE_.but(ramp=('14030a', '300a14', '521420', '762330', '9a3c44', 'bc6462', 'dc9a8e'), n=22)
BLUEHIDE = HIDE_.but(ramp=('060a18', '101b36', '1c3056', '2c4a78', '466a9a', '6f92ba', 'a6c0d8'), n=22)

G_ = lambda t: tone(BRASS, max(0, min(9.5, t)))
TEETH = Stuff(IVORY, n=16, round=0.3, contrast=0.6, grain=None, rise=0, shade=0.12, solid=False)

def ivory(f):
    """Teeth: one even run of colour from the gum to the point, and nothing else."""
    A = tones(*IVORY, n=24)
    def one(t):
        n = int((t.part.split('.') + ['0'])[1]) % 2; up = t.part.startswith('low')
        k = (t.fh - 1 - t.fy if up else t.fy) if t.face not in ('top', 'bottom') else 0
        return at(A, min(1.0, 0.46 + 0.30 * n + 0.16 * k + (0.04 if t.face in ('front', 'top') else 0.0)))
    f.over(one, [n for n in f.geo if 'teeth' in n])


def dome(f, names, c, r, ramp):
    """What is round is lit as one round thing, whatever steps it is built of: c its middle (in the part), r its half sizes; and a window is seen in it."""
    A = tones(*ramp, n=30); L = np.array([-0.42, -0.80, -0.43]); L = L / np.linalg.norm(L); H = np.array([-0.40, -0.55, -0.73]); H = H / np.linalg.norm(H)
    def one(t):
        n = np.array([(t.lx - c[0]) / r[0] ** 2, (t.ly - c[1]) / r[1] ** 2, (t.lz - c[2]) / r[2] ** 2]); n = n / max(1e-6, np.linalg.norm(n))
        v = 0.44 + 0.42 * float(n @ L) + 0.50 * max(0.0, float(n @ H)) ** 26 + 0.16 * max(0.0, float(n @ np.array([0.80, 0.18, -0.57]))) ** 6
        return at(A, max(0.0, min(1.0, v + (0.035 if t.face == 'top' else 0.0))))
    f.over(one, names)

# ------------------------------------------------------------------------------------------------ the Porter
FACES_ = ('front', 'back', 'left', 'right', 'top', 'bottom')

# ------------------------------------------------------------------------------------------------ brass on the corners of a case
def corners(f, name, faces=('front', 'back', 'right', 'left')):
    for face in faces:
        x0, y0, w, h = f.faces(name)[face]
        for x, y, t in ((0, 0, 8), (1, 0, 7), (0, 1, 7), (w - 1, 0, 7), (w - 2, 0, 6), (w - 1, 1, 5), (0, h - 1, 5), (1, h - 1, 4), (0, h - 2, 6), (w - 1, h - 1, 3), (w - 2, h - 1, 4), (w - 1, h - 2, 4)):
            f.px[x0 + x, y0 + y] = G_(t)

# ------------------------------------------------------------------------------------------------ the bellhop
def label(f, n, face, x, y, rows_, pal):
    """A label stuck on a case, drawn row by row."""
    x0, y0, w, h = f.faces(n)[face]
    for j, row in enumerate(rows_):
        for i, ch in enumerate(row):
            if ch != '.' and x + i < w and y + j < h:
                f.px[x0 + x + i, y0 + y + j] = pal[ch]

def seam(f, n, y):
    """Where a case opens: a dark line all round, and a light one under it."""
    for face in ('front', 'back', 'left', 'right'):
        x0, y0, w, h = f.faces(n)[face]
        for x in range(w):
            f.px[x0 + x, y0 + y] = moved(f.px[x0 + x, y0 + y], -0.16)
            if y + 1 < h:
                f.px[x0 + x, y0 + y + 1] = moved(f.px[x0 + x, y0 + y + 1], 0.06)

B_, C_, Y_, R_, N_ = tone(DYE['light_blue'], 6), tone(PAPER, 9), tone(BRASS, 8), tone(DYE['red'], 6), tone(DYE['cyan'], 5)

# ------------------------------------------------------------------------------------------------ the cart
# ------------------------------------------------------------------------------------------------ the Liftman
# ------------------------------------------------------------------------------------------------ the Paperer
# ------------------------------------------------------------------------------------------------ the livery, for a guest to put on
@mob
def livery():
    f = Form.read('hotel/client/HotelWorn.java', 'Cap')
    f.lay('head', PLUM_); f.lay('peak', LACQUER.but(lift=0.06)); f.lay('badge', GILT)
    f.paint()
    def cap(t):
        side = t.face not in ('top', 'bottom')
        if t.part == 'head':
            return (G_(7.6 - (t.fx % 4) * 0.8) if t.fy == 2 else None) if side else ('clear' if t.face == 'bottom' else None)
        if t.part == 'head.1':
            if side and t.fy == 1:
                return G_(5.4 - (t.fx % 5) * 0.2)
            if t.face == 'top' and (t.fx in (0, t.fw - 1) or t.fy in (0, t.fh - 1)):
                return 0.05
        return None
    f.over(cap)
    f.save('entity/hotel_livery_cap.png')
    f = Form.read('hotel/client/HotelWorn.java', 'Coat')
    f.lay('.*', PLUM_); f.lay(['belt', 'right_epaulette', 'left_epaulette'], GILT); f.lay('belt$', PLUM_.but(ramp=('0c0503', '1f0f07', '38200f', '55351b', '78502c', '9c7244'), n=16))
    f.paint()
    def coat(t):
        side = t.face not in ('top', 'bottom')
        if t.part == 'body' and t.face == 'front':
            x = abs(t.lx)
            if x < 0.6:
                return -0.12
            if 1.4 < x < 2.6 and t.fy % 3 == 1:
                return G_(8.6 if t.lx < 0 else 7.2)
        if t.part in ('body', 'collar', 'right_arm', 'left_arm', 'right_cuff', 'left_cuff') and not side:
            return 'clear' if not (t.part.endswith('arm') and t.face == 'top') else None
        if t.part == 'collar' and side:
            return G_(6.8) if t.fy == 0 else None
        if t.part in ('right_cuff', 'left_cuff') and side and t.fy == 0:
            return G_(7.2 - (t.fx % 3) * 0.5)
        if t.part in ('right_epaulette.1', 'left_epaulette.1') and side:
            return G_(7.4 - t.fy * 1.6) if t.fx % 2 == 0 else G_(3.4 - t.fy)
        if t.part in ('right_epaulette', 'left_epaulette') and t.face == 'top':
            return G_(8.6 if 0 < t.fx < t.fw - 1 and 0 < t.fy < t.fh - 1 and (t.fx + t.fy) % 2 == 0 else 6.0)
        if t.part in ('right_tail', 'left_tail'):
            if side and t.fy == t.fh - 1:
                return G_(5.6)
            if t.face == 'back' and t.fy == 1 and t.fx in (1, 2):
                return G_(8.0) if t.fx == 1 else None
            if t.face == 'front':
                return -0.20
        return None
    f.over(coat)
    f.save('entity/hotel_livery_coat.png')

# ------------------------------------------------------------------------------------------------ on doors
@mob
def door_eye():
    """An eye behind a spy hole, 10 by 8 each: shut, half open, open and looking straight, aside and to the other side, wide open."""
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    white, iris = tones('8a7a6a', 'c8bba4', 'eee6d2', 'fbf8ea', n=8), tones('1c1008', '5e3a14', 'a87428', 'dca84c', n=8)
    for row in range(4):
        for look in range(3):
            if row < 2 and look:
                continue
            gap = (0.0, 0.42, 0.80, 1.0)[row]
            for y in range(8):
                for x in range(10):
                    u, v = (x - 4.5) / 4.9, (y - 3.5) / 3.9
                    r = math.hypot(u, v)
                    if r > 1.02:
                        continue
                    if r > 0.78:
                        c = G_(8.4 - (x + y) * 0.42) if r < 0.98 else G_(3.6)
                    else:
                        lid = 0.64 * gap * math.sqrt(max(0.0, 1.0 - (u / 0.80) ** 2))
                        if abs(v) > lid + 0.02:
                            c = at(tones('2a1a1a', '5c4038', '8c6a5a', 'b08c78', n=8), 0.62 - v * 0.35 + (0.12 if v < 0 else 0))
                            if abs(abs(v) - lid) < 0.16:
                                c = (30, 16, 18, 255)
                        else:
                            px = u - (0.0, -0.30, 0.30)[look]
                            q = math.hypot(px, v * 0.95)
                            c = (6, 4, 8, 255) if q < (0.17 if row < 3 else 0.10) else at(iris, 0.95 - q * 1.6) if q < 0.40 else at(white, 0.95 - r * 0.7)
                            if abs(px + 0.13) < 0.12 and abs(v + 0.13) < 0.12 and q < 0.36:
                                c = (255, 255, 250, 255)
                    img.putpixel((look * 10 + x, row * 8 + y), tuple(c[:3]) + (255,))
    save(img, 'entity/hotel_door_eye.png')

@mob
def beyond():
    """A doorway behind a doorway: on the left the frame of one with the paper of a corridor in it, on the right the end of it all, dark, with a lamp. 32 by 64 each."""
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    wood, paper_ = tones('120806', '2c160c', '4a2816', '6e4226', '94603a', 'ba8a5c', n=16), tones('1c0a12', '3a1622', '5a2632', '783844', n=12)
    for y in range(64):
        for x in range(32):
            e = min(x, 31 - x); top = y
            if e < 4 or top < 5:
                d = min(e, top) if top < 5 else e
                v = (0.90, 0.62, 0.70, 0.30)[min(3, int(d))] if e < 4 and top >= min(4, e) else (0.96, 0.66, 0.74, 0.60, 0.26)[min(4, top)]
                img.putpixel((x, y), at(wood, max(0.0, v - (0.10 if x > 15 else 0.0) - 0.08 * _smooth(x + 9, y // 3 + 9, 5, 2))))
            elif y > 60:
                img.putpixel((x, y), at(tones('30080e', '641622', '8e2a34', n=8), 0.85 - (y - 61) * 0.2) if 8 <= x < 24 else at(wood, 0.35))
            elif e < 6 and (y < 40 or True):
                img.putpixel((x, y), at(paper_, 0.62 - 0.25 * (e - 4) + (0.16 if (y // 2 + e) % 4 == 0 else 0.0)) if y < 44 else at(wood, 0.42 - 0.1 * (e - 4)))
    for y in range(64):
        for x in range(32):
            d = math.hypot((x - 15.5) / 9.0, (y - 26.0) / 15.0)
            c = blend((5, 3, 9, 255), (150, 92, 38, 255), max(0.0, 1.0 - d) ** 1.7)
            if math.hypot(x - 15.5, (y - 25.5) * 0.8) < 1.8:
                c = (255, 236, 176, 255)
            if y > 50 and abs(x - 15.5) < 7 + (y - 50) * 0.5:
                c = blend(c, (120, 36, 40, 255), 0.35)
            img.putpixel((32 + x, y), tuple(c[:3]) + (255,))
    save(img, 'entity/hotel_beyond.png')
