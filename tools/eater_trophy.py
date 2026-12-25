"""The trophy of the Eater: its head on a cushion, the mouth open, its horns and its moon as they are on it. The boxes are named here once; data6.py writes the model from them and
tex16.py the pictures: every side of every box has its own spot on one of the sheets (a texel to a pixel of the block), and is painted by where it lies on the head.
    python3 tools/eater_trophy.py out.png     the sheets, large"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np

N = 32
SIDES = ('north', 'south', 'west', 'east', 'up', 'down')
NORMAL = {'up': (0, 1, 0), 'down': (0, -1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0)}


def corners(a, b, side):
    """Where the upper left, the upper right and the lower left of the picture come to lie on this side of a box."""
    (x1, y1, z1), (x2, y2, z2) = a, b
    return {'up': [(x1, y2, z1), (x2, y2, z1), (x1, y2, z2)], 'down': [(x1, y1, z2), (x2, y1, z2), (x1, y1, z1)], 'north': [(x2, y2, z1), (x1, y2, z1), (x2, y1, z1)],
            'south': [(x1, y2, z2), (x2, y2, z2), (x1, y1, z2)], 'west': [(x1, y2, z1), (x1, y2, z2), (x1, y1, z1)], 'east': [(x2, y2, z2), (x2, y2, z1), (x2, y1, z2)]}[side]


def turned(p, turn):
    if not turn:
        return p
    axis, angle, o = turn
    c, s = math.cos(math.radians(angle)), math.sin(math.radians(angle)); x, y, z = p[0] - o[0], p[1] - o[1], p[2] - o[2]
    x, y, z = {'x': (x, y * c - z * s, y * s + z * c), 'y': (x * c + z * s, y, -x * s + z * c), 'z': (x * c - y * s, x * s + y * c, z)}[axis]
    return x + o[0], y + o[1], z + o[2]


class Texel:
    __slots__ = ('part', 'side', 'i', 'j', 'w', 'h', 'x', 'y', 'z', 'at', 'n')


class Carving:
    def __init__(self):
        self.boxes = []                # (name, from, to, sides, turn, shade, spots or None, whose likeness it is)
        self.sheets = []

    def box(self, name, a, b, sides='nswedu', turn=None, shade=True):
        keep = [s for s in SIDES if s[0] in sides]
        self.boxes.append([name, tuple(a), tuple(b), keep, turn, shade, {}, None])

    def pair(self, name, a, b, sides='nswedu', turn=None, shade=True):
        """A box on the right of the head (x under 8) and its likeness on the left, which shows the same pictures turned about."""
        self.box(name, a, b, sides, turn, shade); of = self.boxes[-1]
        t = turn and ((turn[0], turn[1] if turn[0] == 'x' else -turn[1], (16 - turn[2][0], turn[2][1], turn[2][2])))
        flip = {'west': 'east', 'east': 'west'}
        self.boxes.append([name + "'", (16 - b[0], a[1], a[2]), (16 - a[0], b[1], b[2]), [flip.get(s, s) for s in of[3]], t, shade, {}, of])

    def lay(self):
        """Finds every side a spot on a sheet, the large ones first."""
        todo = []
        for k, (name, a, b, sides, turn, shade, spots, of) in enumerate(self.boxes):
            if of is None:
                dx, dy, dz = (max(1, int(round(b[i] - a[i] + 1e-6))) for i in range(3))
                for s in sides:
                    todo.append((k, s, *((dx, dz) if s in ('up', 'down') else (dx, dy) if s in ('north', 'south') else (dz, dy))))
        todo.sort(key=lambda q: (-max(q[2], q[3]), -q[2] * q[3], q[0], SIDES.index(q[1])))
        taken = []
        for k, s, w, h in todo:
            for n in range(len(taken) + 1):
                if n == len(taken):
                    taken.append(np.zeros((N, N), bool))
                spot = next(((x, y) for y in range(N - h + 1) for x in range(N - w + 1) if not taken[n][y:y + h, x:x + w].any()), None)
                if spot:
                    taken[n][spot[1]:spot[1] + h, spot[0]:spot[0] + w] = True
                    self.boxes[k][6][s] = (n, spot[0], spot[1], w, h)
                    break
        self.sheets = taken
        return self

    def elements(self):
        out = []
        for name, a, b, sides, turn, shade, spots, of in self.boxes:
            faces = {}
            for s in sides:
                if of is None:
                    n, u, v, w, h = spots[s]; uv = [q * 16 / N for q in (u, v, u + w, v + h)]
                else:
                    n, u, v, w, h = of[6][{'west': 'east', 'east': 'west'}.get(s, s)]; uv = [q * 16 / N for q in (u + w, v, u, v + h)]
                faces[s] = {'uv': uv, 'texture': '#s%d' % n}
            e = {'from': [round(q, 3) for q in a], 'to': [round(q, 3) for q in b], 'faces': faces}
            if turn:
                e['rotation'] = {'origin': [round(q, 3) for q in turn[2]], 'axis': turn[0], 'angle': turn[1]}
            if not shade:
                e['shade'] = False
            out.append(e)
        return out

    def paint(self, brush):
        """brush(texel) gives the colour of every texel, or None for one that is not there."""
        from PIL import Image
        ims = [Image.new('RGBA', (N, N), (0, 0, 0, 0)) for _ in self.sheets]
        for name, a, b, sides, turn, shade, spots, of in self.boxes:
            if of is not None:
                continue
            for s in sides:
                n, u, v, w, h = spots[s]; c0, c1, c2 = (np.array(q, float) for q in corners(a, b, s))
                o = turned((0, 0, 0), turn); q = turned(NORMAL[s], turn); normal = tuple(q[i] - o[i] for i in range(3))
                for j in range(h):
                    for i in range(w):
                        t = Texel(); t.part, t.side, t.i, t.j, t.w, t.h, t.n = name, s, i, j, w, h, normal
                        t.at = tuple(c0 + (c1 - c0) * (i + 0.5) / w + (c2 - c0) * (j + 0.5) / h); t.x, t.y, t.z = turned(t.at, turn)
                        c = brush(t)
                        if c:
                            ims[n].putpixel((u + i, v + j), tuple(c[:3]) + (c[3] if len(c) > 3 else 255,))
        return ims


HINGE = (8, 8.2, 11.4)
UP, DOWN = ('x', 7, HINGE), ('x', -20, HINGE)


def carved():
    c = Carving()
    # what it lies on: black stone with a line of gold let into it, and a cushion of the night, like that of the other trophy
    c.box('slab', (3, 0, 3), (13, 1, 13))
    c.box('cushion', (4, 1, 4), (12, 2.5, 12), 'nsweu')
    for x in (3.5, 11.5):
        for z in (3.5, 11.5):
            c.box('tassel%d%d' % (x > 8, z > 8), (x, 1.3, z), (x + 1, 2.3, z + 1), 'nsweu')
    # the neck, with the gullet in it, and the plate it is let into
    c.box('neck', (4.6, 2.5, 10.6), (11.4, 9.6, 13), 'nweu')
    c.box('plate', (3.5, 2.5, 12.5), (12.5, 13.5, 13.6))
    # the lower jaw rests with its chin on the cushion
    c.box('jaw', (3.6, 5.0, 1.8), (12.4, 7.0, 11.4), 'nsweud', DOWN)
    c.pair('gum', (3.3, 6.5, 2.4), (4.5, 7.6, 10.4), 'nsweu', DOWN)
    c.box('gum_front', (3.3, 6.5, 1.4), (12.7, 7.6, 2.5), 'nsweu', DOWN)
    c.box('tongue', (6.1, 6.8, 3.2), (9.9, 7.5, 10.6), 'nweu', DOWN)
    c.pair('tusk', (2.9, 7.0, 2.0), (4.5, 10.0, 3.6), 'nsweu', DOWN); c.pair('tusk_tip', (3.3, 10.0, 2.4), (4.1, 12.2, 3.2), 'nsweu', DOWN)
    c.pair('low0', (6.1, 7.4, 1.5), (7.1, 9.2, 2.4), 'nsweu', DOWN); c.pair('low1', (3.4, 7.4, 5.2), (4.4, 9.3, 6.2), 'nsweu', DOWN); c.pair('low2', (3.4, 7.4, 7.6), (4.4, 8.8, 8.6), 'nsweu', DOWN)
    # the head thrown back a little
    c.box('skull', (3.6, 8.2, 6.8), (12.4, 14.0, 12.4), 'nweud', UP)
    c.box('snout', (4.6, 8.2, 1.2), (11.4, 11.0, 6.8), 'nsweud', UP)
    c.box('nose', (5.4, 9.2, 0.5), (10.6, 11.4, 2.6), 'nsweud', UP)
    c.box('ridge', (6.9, 10.9, 2.8), (9.1, 11.8, 6.9), 'nsweu', UP)
    c.pair('cheek', (2.8, 6.4, 8.4), (4.2, 12.4, 12.3), 'nweud')
    c.pair('brow', (3.0, 13.6, 5.7), (7.0, 14.8, 9.9), 'nsweud', ('z', -10, (5.0, 14.2, 8)))
    c.pair('fang', (5.0, 5.8, 1.5), (6.5, 8.3, 3.0), 'nswed', UP); c.pair('fang_tip', (5.35, 4.2, 1.85), (6.15, 5.8, 2.65), 'nswed', UP)
    c.pair('up0', (6.9, 6.9, 1.2), (7.8, 8.3, 2.1), 'nswed', UP); c.pair('up1', (4.5, 6.4, 3.9), (5.5, 8.3, 4.9), 'nswed', UP); c.pair('up2', (4.5, 6.9, 5.6), (5.5, 8.3, 6.6), 'nswed', UP)
    # its horns, a ring that is broken; each piece starts where the one before it ends
    x, y = 4.0, 12.6
    for k, (angle, long, w) in enumerate(((66, 2.3, 2.6), (30, 2.2, 2.2), (-4, 2.0, 1.7), (-32, 1.6, 1.1))):
        a = math.radians(angle)
        c.pair('horn%d' % k, (x - w / 2, y - 0.3, 10.4 - w / 2), (x + w / 2, y + long, 10.4 + w / 2), 'nsweu', ('z', angle, (round(x, 3), round(y, 3), 10.4)))
        x, y = x - math.sin(a) * long, y + math.cos(a) * long
    # and the moon that hangs before it, between them, with a star in its arm
    y, z = 13.8, 8.8
    for k, (angle, long) in enumerate(((-22, 3.7), (-78, 3.3))):
        a = math.radians(angle)
        c.box('lure%d' % k, (7.5, y - 0.3, z - 0.5), (8.5, y + long, z + 0.5), 'nsweu', ('x', angle, (8, round(y, 3), round(z, 3))))
        y, z = y + math.cos(a) * long, z + math.sin(a) * long
    q = 0.8; left, top, z = 8 - 3.2 * q, round(y - 0.2, 2), round(z, 2)
    for k, (x0, x1, y0, y1) in enumerate(((2, 5, 0, 1), (1, 3, 1, 2), (0, 2, 2, 4), (1, 3, 4, 5), (2, 5, 5, 6), (5, 6, 1, 1.7), (5, 6, 4.3, 5))):
        c.box('moon%d' % k, (left + x0 * q, top - y1 * q, z - 0.45), (left + x1 * q, top - y0 * q, z + 0.45), shade=False)
    c.box('star0', (left + 3.2 * q, top - 3.5 * q, z - 0.3), (left + 5.2 * q, top - 2.5 * q, z + 0.3), shade=False)
    c.box('star1', (left + 3.7 * q, top - 4.0 * q, z - 0.32), (left + 4.7 * q, top - 2.0 * q, z + 0.32), shade=False)
    return c.lay()


def brushes():
    from tex16 import HIDE, NIGHT, BONE, TOOTH, DREAM, CRYSTAL, MAW, TONGUE
    from tone import tones, at, blend
    from skin import _hash, _smooth
    BLACK, VOID = (3, 1, 8), (11, 5, 20)
    STONE = tones('0b0912', '191522', '2a2536', '3c364b', '544d64', n=9); GOLD = tones('5c3410', '935a1a', 'c98a2c', 'edb84a', 'ffdf86', 'fff4c8', n=9)
    VELVET = tones('0a0c26', '131a44', '1f2c68', '30448e', '4a63b4', '7390d6', n=9)
    up = {'up': 0.16, 'down': -0.20}

    def hide(t, v):
        """Night along the top, plum towards the throat."""
        v += (_hash(int(t.x * 3) + 40, int(t.y * 3) + int(t.z * 5) + 40, 5) - 0.5) * 0.09
        k = max(0.0, min(1.0, (t.y - 6.5) / 5.5)); a, b = at(HIDE, max(0, min(1, v))), at(NIGHT, max(0, min(1, v * 0.94)))
        return blend(a, b, k * 0.9)

    def tooth(t, a, b, back=0.0):
        far = max(0.0, min(1.0, (t.at[1] - a) / (b - a)))
        return at(TOOTH, max(0.0, min(1.0, 0.40 + far * 0.62 - (0.08 if t.i == t.w - 1 and t.w > 1 else 0.0))))

    def brush(t):
        n, s = t.part.rstrip('0123456789'), t.side
        edge = min(t.i, t.j, t.w - 1 - t.i, t.h - 1 - t.j)
        if n == 'slab':
            if s == 'up':
                return at(GOLD, 0.62 - (t.i + t.j) * 0.018 + (0.10 if (t.i * 5 + t.j * 3) % 7 == 0 else 0.0)) if edge == 0 else at(STONE, 0.42 + (_hash(t.i, t.j, 7) - 0.5) * 0.2)
            return at(STONE, 0.60 - (t.i % 4 == 3) * 0.12)
        if n == 'cushion':
            v = 0.62 - (t.i + t.j) * 0.018 - (0.12 if edge == 0 else 0.0) + (_smooth(t.i + 9, t.j + 9, 11, 3) - 0.5) * 0.2 if s == 'up' else (0.62 if t.j == 0 else 0.34) - t.i * 0.02
            if s != 'up' and t.i in (0, t.w - 1):
                return at(GOLD, 0.55 if t.i == 0 else 0.42)
            return at(VELVET, max(0.0, min(1.0, v)))
        if n == 'tassel':
            return at(GOLD, 0.86 if s == 'up' else 0.62)
        if n == 'plate':
            if s in ('south', 'north'):
                if edge == 0:
                    return at(GOLD, 0.70 - t.j * 0.035 + (0.10 if (t.i + t.j) % 5 == 0 else 0.0))
                star = {(2, 3): 0.95, (6, 2): 0.7, (4, 5): 1.0, (6, 7): 0.75}.get((t.i, t.j))
                return at(CRYSTAL, star) if star else at(VELVET, 0.42 - t.j * 0.02 + (_hash(t.i, t.j, 9) - 0.5) * 0.10)
            return at(GOLD, 0.80 if s == 'up' else 0.56 - 0.02 * t.j)
        if n == 'neck':
            if s == 'north':                                              # the gullet: a light, very far down
                r = math.hypot((t.x - 8) / 3.4, (t.y - 7.7) / 1.6)
                return at(DREAM, 1.0) if r < 0.28 else at(DREAM, 0.80) if r < 0.52 else at(DREAM, 0.46) if r < 0.85 else at(MAW, 0.42) if r < 1.15 else BLACK
            return hide(t, 0.34 - t.j * 0.02)
        if n == 'jaw':
            if s == 'up':
                star = _hash(t.i + 3, t.j + 5, 62)
                return at(DREAM, 0.9 if star > 0.96 else 0.62) if star > 0.92 and 0 < t.i < t.w - 1 else BLACK
            if s == 'down':
                return hide(t, 0.30)
            return hide(t, (0.60 if t.j == 0 else 0.44) - (0.10 if t.i % 3 == 2 else 0.0) + (0.04 if s == 'north' else 0.0))
        if n.startswith('gum'):
            return at(MAW, (0.90 if s == 'up' else 0.74) - (0.16 if (t.i + t.j) % 3 == 2 else 0.0))
        if n == 'tongue':
            if s != 'up':
                return at(TONGUE, 0.36)
            far = t.j / (t.h - 1)                                         # (its tip is before, and the picture begins there)
            return at(TONGUE, 0.56 - far * 0.34 - (0.12 if t.i in (1, 2) else 0.0))
        if n == 'tusk':
            return tooth(t, 6.6, 12.4)
        if n == 'tusk_tip':
            return tooth(t, 6.6, 12.4)
        if n == 'low':
            return tooth(t, 7.0, 9.4)
        if n in ('fang', 'fang_tip'):
            return tooth(t, 8.6, 4.0)
        if n == 'up':
            return tooth(t, 8.6, 6.4)
        if n == 'skull':
            if s == 'north' and t.j < 4:                                   # eyes far back under the brows, slanted inwards
                x = t.i if t.i < 4 else 8 - t.i                             # 0 at the outer end
                if x < 4 and t.j:
                    return {(1, 1): at(DREAM, 0.74), (2, 1): at(DREAM, 0.86), (2, 2): at(DREAM, 0.96), (3, 2): at(DREAM, 0.84), (1, 2): at(DREAM, 0.50), (3, 1): at(DREAM, 0.42)}.get((x, t.j), BLACK)
            if s == 'down':
                return BLACK
            star = _hash(t.i + 13, t.j + 7, SIDES.index(s) + 70)
            if s in ('up', 'south') and star > 0.955:
                return (232, 226, 255)
            return hide(t, 0.52 + up.get(s, 0.0) - t.j * (0.0 if s == 'up' else 0.035))
        if n in ('snout', 'nose'):
            if s == 'down':
                star = _hash(t.i + 5, t.j + 3, 63)
                return at(MAW, 0.70) if edge == 0 else at(DREAM, 0.85) if star > 0.93 else BLACK
            if s != 'up' and t.j == t.h - 1 and n == 'snout':
                return at(MAW, 0.76 - 0.14 * (t.i % 2))                     # the lip drawn back from the gum
            if n == 'nose' and s == 'north' and t.j == 0 and t.i in (1, t.w - 2):
                return at(NIGHT, 0.20)                                       # nostrils
            return hide(t, 0.60 + up.get(s, 0.0) - t.j * (0.0 if s == 'up' else 0.05) + (0.05 if n == 'nose' else 0.0))
        if n == 'cheek':
            star = _hash(t.i + 23, t.j + 17, 72)
            if s == 'west' and star > 0.93:
                return (214, 210, 255)
            return hide(t, 0.50 + up.get(s, 0.0) - t.j * 0.028)
        if n in ('brow', 'ridge'):
            crack = _hash(t.i + 31, t.j + 29, 74) > 0.86
            return at(BONE, max(0.0, min(1.0, 0.64 + up.get(s, 0.0) * 0.9 - (0.08 * t.j if s != 'up' else 0.0) - (0.14 if crack else 0.0))))
        if n == 'horn':
            k = int(t.part[4]); base = (0, 2.3, 4.5, 6.5)[k]; lo = t.at[1] - next(b[1][1] for b in SHAPE.boxes if b[0] == t.part) - 0.3
            far = (base + max(0.0, lo)) / 8.1
            c = at(BONE, max(0.0, min(1.0, 0.24 + far * 0.58 + up.get(s, 0.0) * 0.6 - (0.10 if int(base + lo + 10) % 2 else 0.0))))
            return blend(c, at(CRYSTAL, min(1.0, 0.5 + far * 0.4)), max(0.0, (far - 0.70) / 0.30) * 0.85) if far > 0.70 else c
        if n == 'lure':
            far = (int(t.part[4]) * 3.7 + max(0.0, t.at[1] - next(b[1][1] for b in SHAPE.boxes if b[0] == t.part))) / 7.0
            return blend(hide(t, 0.50), at(CRYSTAL, 0.62), max(0.0, min(1.0, far * 1.3 - 0.35)))
        if n == 'star':
            return at(CRYSTAL, 1.0)
        if n == 'moon':
            return at(CRYSTAL, (0.96 if s in ('up',) else 0.60 if s == 'down' else 0.84) - (0.12 if (t.i + t.j * 2 + int(t.part[4])) % 4 == 3 else 0.0))
        raise ValueError(t.part)
    return brush


SHAPE = carved()


def pictures():
    return SHAPE.paint(brushes())


if __name__ == '__main__':
    print(len(SHAPE.elements()), 'boxes on', len(SHAPE.sheets), 'sheets,', sum(int(t.sum()) for t in SHAPE.sheets), 'texels')
    if len(sys.argv) > 1:
        from PIL import Image
        ims = pictures(); big = Image.new('RGBA', (len(ims) * (N * 10 + 10), N * 10 + 10), (60, 60, 60, 255))
        for i, im in enumerate(ims):
            q = im.resize((N * 10, N * 10), 0); big.paste(q, (i * (N * 10 + 10) + 5, 5), q)
        big.save(sys.argv[1])
