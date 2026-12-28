"""«The quiet hour»: how skins are painted here. In one of two ways. Whoever is thin, dark or clear (paint()): a few tones to a colour, laid in clumps with a ragged edge. Whoever has a
large side to show (live()): lit as one body, and covered with what it is made of, stitch, fold, streak and tuft, so that no side of it is of one colour. What matters (eyes, a beak, a
buckle) is set by hand, texel by texel, with art()."""
import math, re
from bed_form import Model, Cover, Cloth, Locks, _own
from px import rgb
from tone import tones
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

    def live(self, f):
        """For whoever is lit as one body: f(form, variant)."""
        self.lit = f
        return f

    def skin(self, variant=0, ramps=None):
        if getattr(self, 'lit', None):
            f = self.shape()
            self.lit(f, variant)
            return f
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


# ------------------------------------------------------------------ what the living ones are covered with
# each pushes the light on a texel up and down by tones, as bed_form.Cover tells it
AROUND = {'right': 0, 'front': 40, 'left': 80, 'back': 120, 'top': 160, 'bottom': 200}
BRASS = tones('46290a', '764a10', 'a6731b', 'cf9b2b', 'ebbf4a', 'fade80', 'fff4c8', n=9)
OAK = tones('3f2f1a', '5e4a29', '7e6237', '9c7f4a', 'b8945f', 'cfb07a', 'e3cb9b', n=9)
BOG = tones('1c1008', '2f1d10', '452d1a', '5e4026', '7a5636', '98724c', n=9)                # oak that has lain in a bog


def key(ramp, **more):
    """For art(): a figure is a tone of a ramp."""
    return {**{str(q): c for q, c in enumerate(ramp[:10])}, **more}


def lay(f, names, ramp, cover=None, **kw):
    """Lays boxes with a stuff: ramp, dark to light; cover, what it is made of (a class, told the name of the box, or a pair for uneven light)."""
    from form import Stuff
    kw = {'round': 0.35, 'contrast': 0.85, 'rise': 0.12, 'shade': 0.28, **kw}
    for n in [names] if isinstance(names, str) else names:
        f.lay(re.escape(n) + '$', Stuff(ramp, grain=cover(n) if callable(cover) and not isinstance(cover, Cover) else cover, **kw))


def step(f, name, face, x, y, by):
    """One texel so many tones lighter or darker than the light has made it, of the same stuff."""
    fx, fy, fw, fh = f.faces(name)[face]
    if not (0 <= x < fw and 0 <= y < fh): return
    ramp = [tuple(c[:3]) for c in f.stuff[name].ramp]; c = f.px[fx + x, fy + y]
    if c[3] and c[:3] in ramp: f.px[fx + x, fy + y] = ramp[max(0, min(len(ramp) - 1, ramp.index(c[:3]) + by))] + (c[3],)


class Stitch(Cover):
    """Knitted, of thick wool: a stitch is a V two texels wide, one stands upon another, and the whole of it sags in soft folds."""
    def __init__(self, name, n=9, deep=0.85, sag=0.5, loose=0.55, every=6, top=0.55):
        super().__init__(n); self.n, self.deep, self.sag, self.loose, self.every, self.top = _own(name), deep, sag, loose, every, top

    def push(self, face, x, y, w, h, at):
        c = x + AROUND[face]; left = c % 2 == 0
        v = ((0.75 if left else -0.25) if y % 2 == 0 else (-0.35 if left else 0.45)) * self.deep
        v += self.sag * math.cos((y + 1.6 * _hash(c // 3, 5, self.n)) / self.every * 2 * math.pi) + (_hash(c // 2, y // 2, self.n) - 0.5) * self.loose * 2
        return v * (self.top if face in ('top', 'bottom') else 1.0)


class Down(Cover):
    """Down: tufts two texels wide, each paler at its tip, and no two rows of them alike."""
    def __init__(self, name, n=9, deep=0.62, loose=1.0):
        super().__init__(n); self.n, self.deep, self.loose = _own(name), deep, loose

    def push(self, face, x, y, w, h, at):
        c = x + AROUND[face]; a = c // 2; r = y + a % 2 + int(_hash(a, 3, self.n) * 1.5)
        return ((1.0 if r % 3 == 2 else -0.9 if r % 3 == 0 else 0.1) + (0.35 if c % 2 == 0 else -0.35) + (_hash(a, r // 3, self.n) - 0.5) * self.loose) * self.deep


class Grain(Cover):
    """Wood: streaks one texel wide and a few long, that run the way it has grown; where it is sawn across, its rings; and its edges are worn pale. along: 'x', 'y' or 'z'."""
    LIES = {'y': ('front', 'back', 'left', 'right'), 'x': ('front', 'back', 'top', 'bottom'), 'z': ('left', 'right', 'top', 'bottom')}

    def __init__(self, name, along='y', n=9, deep=1.0, streak=(3, 6), worn=0.9, much=0.5):
        super().__init__(n); self.n, self.along, self.deep, self.streak, self.worn, self.much = _own(name), along, deep, streak, worn, much

    def push(self, face, x, y, w, h, at):
        if face not in self.LIES[self.along]:
            r = int(max(abs(x - (w - 1) / 2), abs(y - (h - 1) / 2)))
            return (0.6 if r % 2 == 0 else -0.6) + (_hash(x, y, self.n) - 0.5) * 0.6
        up = self.along == 'y' or self.along == 'z' and face in ('top', 'bottom')
        a, c, wide = (y, x, w) if up else (x, y, h)
        q = c + AROUND[face]; k, s = 0, -int(_hash(q, 1, self.n) * self.streak[1])
        while s <= a:
            s += self.streak[0] + int(_hash(q, k, self.n + 3) * (self.streak[1] - self.streak[0] + 0.999)); k += 1
        v = (_hash(q, k, self.n + 5) - 0.5) * 2 * self.deep
        if wide > 2 and c in (0, wide - 1) and _hash(a // 2, c, self.n + 7) < self.much: v += self.worn
        return v


class Weave(Cover):
    """Sacking: threads over and under one another, a slub here and there, and creases that run down from where it is tied. ties: how many texels below its top they reach."""
    def __init__(self, name, n=9, deep=0.45, ties=0, crease=1.6, loose=0.5):
        super().__init__(n); self.n, self.deep, self.ties, self.crease, self.loose = _own(name), deep, ties, crease, loose

    def push(self, face, x, y, w, h, at):
        c = x + AROUND[face]
        v = (self.deep if (c + y) % 2 == 0 else -self.deep) + (_hash(c // 2, y, self.n) - 0.5) * 2 * self.loose
        if self.ties and face not in ('top', 'bottom'):
            q = c + (1 if y > self.ties / 2 and c // 4 % 2 else 0); far = self.ties * (0.6 + 0.4 * _hash(q // 4, 2, self.n))
            if y < far: v += self.crease * (1 - 0.8 * y / far) * (0.9, 0.3, -1.0, -0.2)[q % 4]
        return v


class Hide(Cover):
    """Wet skin, in wrinkles: it lies in small cushions, each light in the middle, with a crease between one and the next. wide, high: of a cushion."""
    def __init__(self, name, n=9, deep=0.9, wide=3, high=2, loose=0.6):
        super().__init__(n); self.n, self.deep, self.wide, self.high, self.loose = _own(name), deep, wide, high, loose

    def push(self, face, x, y, w, h, at):
        r = y // self.high; q = x + AROUND[face] + (r % 2) * (self.wide // 2 + 1) + int(_hash(r, 3, self.n) * 2); k = q // self.wide
        v = -0.9 if q % self.wide == 0 and _hash(k, r, self.n + 3) > 0.25 else -0.55 if y % self.high == self.high - 1 and _hash(k, r, self.n + 5) > 0.4 else 0.5
        return (v + (_hash(k, r, self.n) - 0.5) * 2 * self.loose) * self.deep


class Fur(Locks):
    """Short fur: small locks in rows, each dark where it comes out and pale at its tip."""
    def __init__(self, name, size, long=3, wide=(2, 3), n=9, deep=1.0, ragged=False, lies='down'):
        super().__init__(name, size, long=long, wide=wide, tones=n, dark=1.2 * deep, pale=0.9 * deep, tip=0.7 * deep, side=0.4 * deep, rise=0.3, jag=0.8, uneven=0.7, alike=0.4, ragged=ragged, lies=lies)


def spread(f, name, faces, ramp, cover, base=4.0, where=None):
    """Lays another stuff over sides that are lit already: a head has skin before and hair behind. where(face, x, y): only there."""
    for face in [faces] if isinstance(faces, str) else faces:
        fw, fh = f.faces(name)[face][2:]
        for y in range(fh):
            for x in range(fw):
                if where and not where(face, x, y): continue
                t = base + {'top': 1.0, 'front': 0.0, 'right': -0.3, 'left': -0.3, 'back': -0.8, 'bottom': -2.0}[face] + cover.push(face, x, y, fw, fh, None)
                f.put(name, face, x, y, ramp[max(0, min(len(ramp) - 1, int(math.floor(t + 0.5))))])
