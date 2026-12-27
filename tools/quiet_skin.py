"""«The quiet hour»: how skins are painted here. As those of the game itself are: four to six tones to a colour, laid in clumps with a ragged edge; nothing that shades from texel
to texel, no texel by itself, no hair and no feather drawn one by one. What matters (eyes, a beak, a buckle) is set by hand, texel by texel, with art()."""
import math, re
from bed_form import Model
from px import rgb
from skin import Skin, _hash, _smooth

CLEAR = (0, 0, 0, 0)
SIDES = ('right', 'front', 'left', 'back', 'top', 'bottom')
ROUND = ('right', 'front', 'left', 'back')
# how much lighter or darker, in tones, each side of a box lies
LIGHT = {'top': 0.9, 'front': 0.0, 'right': -0.25, 'left': -0.25, 'back': -0.6, 'bottom': -1.6}


class Mob(Model):
    """A creature whose boxes are bare until they are painted; scale: how many times as large as its own units the game draws it (a large one has a larger grain, as the ghast and the Wither have)."""
    def __init__(self, name, w, h, scale=1):
        super().__init__(name, w, h)
        self.scale = scale

    def java(self):
        """What is flat has two faces in one place, and neither is before the other: they flicker. So each is laid by itself, a hair apart, and nothing at their edges."""
        def two(m):
            at = [float(v.strip().rstrip('F')) for v in m[2].split(',')]
            if len(at) != 6 or 0.0 not in at[3:]: return m[0]
            k = at[3:].index(0.0); names = (('ONE', 'OTHER'), ('TOP', 'UNDER'), ('FORE', 'HIND'))[k]; out = m[1] or ''
            for name, off in zip(names, (-0.01, 0.01)):
                p = at[:3]; p[k] += off * (-1 if m[1] and k == 0 else 1)
                out += '.cuboid(' + ', '.join(f'{v:.4g}F' for v in p) + ', ' + ', '.join(f'{v:.1f}F' for v in at[3:]) + f', {name})'
            return out + (m[3] or '')
        return re.sub(r'(\.mirrored\(\))?\.cuboid\(([^()]*)\)(\.mirrored\(false\))?', two, super().java())

    def skin(self, variant=0, ramps=None):
        s = Skin(self.w, self.h)
        for (name, u, v, w, h, d, *_rest) in self.boxes:
            s.boxes[name] = (u, v, w, h, d)
        for f in self.paints:
            f(s, variant)
        return s

    def tree(self, pose=None):
        t = super().tree(pose)
        t['pivot'], t['scale'] = [0, 24.0 * (1 - self.scale), 0], [self.scale] * 3
        return t


def pal(*hexes):
    """Four to six tones, dark to light."""
    return [rgb(h) for h in hexes]


def clean(grid, w, h, times=2):
    """Whoever stands alone joins a neighbour: the one above or below first, for that is how hair and cloth lie."""
    for _ in range(times):
        old = [r[:] for r in grid]
        for y in range(h):
            for x in range(w):
                c = old[y][x]
                if c is None: continue
                near = [old[y + b][x + a] for a, b in ((0, -1), (0, 1), (-1, 0), (1, 0)) if 0 <= x + a < w and 0 <= y + b < h and old[y + b][x + a] is not None]
                if near and c not in near:
                    grid[y][x] = max(near, key=lambda n: (near.count(n), -abs(n - c)))
    return grid


def clump(s, name, tones, base=2.0, faces=SIDES, amp=0.9, cell=3.0, seed=1, rag=1.0, run=None, light=None, lo=0, hi=None, times=1, grain=(1.0, 1.0)):
    """Covers a box with clumps of a few tones. base: the tone in the middle of its front; run(u, v): by how much lighter it is at u across and v down (0 to 1), with a ragged border between one tone and the next.
    grain: how close the clumps lie across and down (wood that stands on end is long in y: (1.6, 0.4))."""
    hi = len(tones) - 1 if hi is None else hi; light = LIGHT if light is None else {**LIGHT, **light}
    for f in faces:
        fx, fy, fw, fh = s.faces(name)[f]
        if fw <= 0 or fh <= 0: continue
        grid = []
        for y in range(fh):
            row = []
            for x in range(fw):
                sx = s.strip_x(name, f, x) if f in ROUND else x + 40
                yy = y + (_hash(sx, 3, seed) - 0.5) * 2.2 * rag
                t = base + light[f] + (_smooth(sx * 1.4 * grain[0], yy * 1.2 * grain[1], seed + (0 if f in ROUND else 7), cell) - 0.5) * 2.4 * amp
                if run:
                    v = min(1.0, max(0.0, (yy + 0.5) / fh)) if f in ROUND else 0.0 if f == 'top' else 1.0
                    t += run((x + 0.5) / fw, v)
                row.append(max(lo, min(hi, int(math.floor(t + 0.5)))))
            grid.append(row)
        clean(grid, fw, fh, times)
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = tones[grid[y][x]]


def flat(s, name, colour, faces=SIDES):
    for f in faces:
        fx, fy, fw, fh = s.faces(name)[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = colour


def art(s, name, face, rows, key, at=(0, 0), turn=False):
    """Set by hand: a row of signs to a row of texels; a dot leaves what is there, a blank cuts it out. turn: the other way round."""
    fx, fy, fw, fh = s.faces(name)[face]
    for y, row in enumerate(rows):
        for x, c in enumerate(row[::-1] if turn else row):
            q, r = at[0] + x, at[1] + y
            if c == '.' and c not in key or not (0 <= q < fw and 0 <= r < fh): continue
            s.px[fx + q, fy + r] = CLEAR if c == ' ' else key[c]


def both(s, name, rows, key, at=(0, 0)):
    """The same on both flanks, told as one sees it with the head to the right (its left flank would be the other way round)."""
    w = s.faces(name)['right'][2]; n = max(len(r) for r in rows)
    art(s, name, 'right', rows, key, at)
    art(s, name, 'left', rows, key, (w - at[0] - n, at[1]), turn=True)


def cut(s, name, face, long, up=False, seed=1, faces=None):
    """A ragged hem: every column of a face ends where long(x) says (in texels), and nothing hangs below."""
    fx, fy, fw, fh = s.faces(name)[face]
    for x in range(fw):
        for y in range(fh):
            a = fh - 1 - y if up else y
            if a >= long(x): s.px[fx + x, fy + y] = CLEAR


def dots(s, name, where, colour):
    """Single lights: {face: [(x, y), ...]}."""
    for f, at in where.items():
        fx, fy, fw, fh = s.faces(name)[f]
        for x, y in at:
            if 0 <= x < fw and 0 <= y < fh: s.px[fx + x, fy + y] = colour


def planks(s, name, tones, base=2.0, faces=SIDES, seed=1, high=4, light=None):
    """Boards as the game has them: each four texels high, a dark line under it, a seam here and there; on whatever stands on end they stand too."""
    light = LIGHT if light is None else {**LIGHT, **light}; hi = len(tones) - 1
    for f in faces:
        fx, fy, fw, fh = s.faces(name)[f]
        for y in range(fh):
            for x in range(fw):
                row, low = y // high, y % high == high - 1 and fh > 2
                seam = fw > 5 and (x + 3 + row * 7) % 11 == 10
                t = base + light[f] + (_smooth(x * 0.5, row * 5 + (y % high) * 0.9, seed + ord(f[0]), 2.2) - 0.5) * 1.7 + (_hash(row, seed, 5) - 0.5) * 0.8 - (1.5 if low else 0) - (1.2 if seam else 0)
                s.px[fx + x, fy + y] = tones[max(0, min(hi, int(math.floor(t + 0.5))))]


def frame(s, name, colour, faces=SIDES, wide=1):
    """An edge of one colour round every side."""
    for f in faces:
        fx, fy, fw, fh = s.faces(name)[f]
        for y in range(fh):
            for x in range(fw):
                if min(x, fw - 1 - x) < wide or min(y, fh - 1 - y) < wide: s.px[fx + x, fy + y] = colour
