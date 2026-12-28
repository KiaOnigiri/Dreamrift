"""The Great Nightmare, painted as one body: a hide like cold smoke, a face that is nothing but skull, horns like burnt branches, and the fire in the cage of its ribs, burnt down to violet and white.
python3 tools/tex17.py   (entity/great_nightmare.png and great_nightmare_eyes.png; the model: client/model/GreatNightmareModel.java)"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from form import Form, Stuff, moved, noise3
from skin import Skin, _hash, _smooth
from tone import tones, at, blend
from px import rgb
from tex16 import TOOTH

HIDE = tones('030207', '09060f', '130d1d', '1f172e', '2d2341', '3f3357', '564870', '72628d', '9485ad', n=24)
BONE = tones('1d1722', '383040', '5b5060', '857a86', 'afa5a8', 'd3cac4', 'ece5d8', 'fbf7ec', n=20)
BURNT = tones('050307', '0e0a10', '1b151d', '2c242e', '423843', '5e525d', n=14)
FIRE = tones('12051c', '340c4c', '6a1a90', 'a835c8', 'dc62e8', 'f79cf4', 'ffd0fb', 'fff3ff', n=24)
BLACK = rgb('020105')


def great_nightmare():
    f = Form.read('client/model/GreatNightmareModel.java')
    g = Skin(f.w, f.h)

    def lit(t, c, day=0.66, night=0.62):
        """A texel that shines by itself: so much of it by day, so much in the dark."""
        g.px[t.u, t.v] = tuple(int(q * night) for q in c[:3]) + (255,)
        return tuple(int(q * day) for q in c[:3]) + (255,)

    # ------------------------------------------------ the hide: strands of it, that hang; paler along the back, where light finds the ends of them
    def strands(t, seed):
        across = np.where((t.f == 3) | (t.f == 5), t.p[:, 0], t.p[:, 2]); side = t.f >= 2
        q = np.stack([across * 1.7, t.p[:, 1] * 0.32, t.p[:, 0] * 0.1], 1)
        v = (noise3(q, 2.2, 3) - 0.5) * 0.26 * side + (noise3(t.p, 5.0, 5) - 0.5) * 0.12
        return v
    hide = Stuff(HIDE, round=0.45, contrast=0.95, grain=strands, rise=0.05, shade=0.38, lift=-0.05, rim=0.05)
    f.lay('.*', hide)
    bone = Stuff(BONE, round=0.45, contrast=0.85, grain=(3.0, 0.05), rise=0.0, shade=0.28, lift=0.08)
    f.lay(['rib_', 'head', 'ridge_', 'cheek_', 'jaw'], bone)
    f.lay(['fang_', 'fore_', 'molar_', 'tusk_', 'low_'], Stuff(TOOTH, round=0.35, contrast=0.5, grain=None, rise=0.0, shade=0.10, solid=False))
    f.lay(['claw_', 'quill', 'nape', 'rump', 'barb', 'knot'], bone.but(lift=0.0, solid=False))
    f.lay(['antler_', 'tine_'], Stuff(BURNT, round=0.4, contrast=0.8, grain=(2.0, 0.10), rise=0.0, shade=0.10, lift=0.10, solid=False))
    f.lay(['fire', 'coal'], Stuff(FIRE, round=0.0, contrast=0.0, grain=None, rise=0.0, shade=0.0, solid=False))
    f.lay('tongue', Stuff(FIRE, round=0.3, contrast=0.5, grain=None, rise=0.0, shade=0.1, solid=False, lift=-0.3))
    f.paint()

    # ------------------------------------------------ the fire: tongues of it about a heart that is nearly white
    def burning(t):
        if t.part == 'fire.1':
            r = max(abs(t.lz) / 7.5, abs(t.ly - 1) / 4.5) if t.face in ('right', 'left') else 0.5
            v = 1.0 - r * 0.42 + (_smooth(int(t.lz) + 40, int(t.ly * 1.4) + 40, 3, 4) - 0.5) * 0.24
            return lit(t, at(FIRE, max(0.45, min(1.0, v))), 0.86, 0.90)
        if t.part == 'fire':
            if t.face == 'bottom':
                return lit(t, at(FIRE, 0.55))
            along = t.lz if t.face in ('right', 'left') else t.lx
            up = (7 - t.ly) / 12.0 if t.face != 'top' else 1.0                      # 0 at its foot, 1 at the ends of the flames
            tall = 0.42 + 0.62 * _smooth(int(along * 2) + 80, 7, 5, 5)
            if up > tall:
                return 'clear'
            v = 0.72 - up / tall * 0.52 + (_smooth(int(along * 2) + 50, int(t.ly) + 50, 9, 3) - 0.5) * 0.2
            if v > 0.62 and _hash(int(along) + 9, int(t.ly) + 9, 11) > 0.45:
                return 'clear'                                                           # the heart is seen through it
            return lit(t, at(FIRE, max(0.12, min(1.0, v))), 0.80, 0.80)
        far = t.lz / 8.0
        return lit(t, at(FIRE, max(0.2, min(1.0, 0.50 + far * 0.5 + (_smooth(int(t.lx * 2) + 30, int(t.lz * 2 + t.ly) + 30, 13, 3) - 0.5) * 0.35))), 0.84, 0.85)
    f.over(burning, ['fire', 'coal'])

    # what stands about it takes its light: the hide round the cage from within, and the ribs along their edges
    def warmed(t):
        c = f.px[t.u, t.v]
        if t.part.startswith('rib_'):
            down = {'': 0, '_b': 1, '_c': 2}[t.part.split('.')[0][-2:] if t.part.split('.')[0][-2] == '_' else '']
            v = 0.74 - down * 0.10 + (0.08 if t.fx == 0 else -0.06) - (0.12 if (t.fy + down) % 5 == 4 else 0.0)
            if abs(t.nx) < 0.5 or t.nx * t.x < 0:                                       # the edges, and what looks inwards
                c2 = blend(at(BONE, v - 0.24), at(FIRE, 0.62), 0.34 if abs(t.nz) > 0.5 else 0.66)
                g.px[t.u, t.v] = tuple(int(q * 0.20) for q in c2[:3]) + (255,)
                return tuple(c2[:3]) + (255,)
            return at(BONE, v)
        near = None
        if t.part == 'body' and t.face == 'bottom':
            near = 0.75
        elif t.part == 'body.1' and t.face == 'back' or t.part == 'body.2' and t.face == 'front':
            near = 0.75 - math.hypot(t.lx / 9.0, (t.ly - 1) / 9.0) * 0.4
        elif t.part == 'body.3' and t.face in ('top', 'right', 'left'):
            near = 0.62 if t.face == 'top' else 0.36
        elif t.part == 'body' and t.face in ('right', 'left') and t.fy >= t.fh - 2:
            near = 0.20 if t.fy == t.fh - 1 else 0.10
        if near:
            c2 = blend(c, at(FIRE, 0.52), near)
            g.px[t.u, t.v] = tuple(int(q * 0.34 * near) for q in c2[:3]) + (255,)
            return tuple(c2[:3]) + (255,)
    f.over(warmed, ['rib_', 'body'])

    # ------------------------------------------------ the skull
    def skull(t):
        n, s = t.part, t.face
        if n == 'head':
            if s == 'front':                                                              # sockets, and far back in each a spark
                for k in (-1, 1):
                    x, y = t.lx * k - 3.6, t.ly + 2.6                                      # (the snout stands before the inner half of them)
                    if -2.6 < x < 2.2 and -2.2 < y < 2.4 and abs(x) / 2.9 + abs(y) / 2.9 < 1.3:
                        return lit(t, at(FIRE, 0.97), 0.95, 1.0) if -0.6 < x < 1.2 and -1.1 < y < 0.1 else BLACK
            if s in ('right', 'left'):
                z, y = t.lz + 5.0, t.ly + 2.2
                if abs(z) < 2.1 and abs(y) < 2.2 and abs(z) / 2.5 + abs(y) / 2.6 < 1.2:
                    return BLACK
                if t.lz > -1 and t.ly > 0.6:
                    return -0.16
            if s == 'bottom':
                return BLACK
            crack = abs(_smooth(int(t.lx * 1.6) + 60, int(t.lz * 1.6) + int(t.ly * 1.6) + 60, 43, 5) - 0.5) < 0.022
            return at(BONE, 0.32) if crack else -0.10 if s == 'top' else None
        if n in ('head.1', 'head.2', 'head.3'):
            if n == 'head.1' and s == 'front' and abs(t.lx) < 2 and t.ly < 0:                # what is left of its nose
                return BLACK
            if n == 'head.1' and s in ('right', 'left'):
                if t.fy >= t.fh - 1:
                    return at(BONE, 0.40 + 0.10 * (t.fx % 2))
                if t.fy == 1 and t.lz < -14:
                    return -0.18
                if t.fy == 2 and t.fx % 4 == 1:
                    return -0.14
            if s == 'bottom':
                return BLACK if abs(t.lx) < 2.4 else at(BONE, 0.26)
            if s == 'top':
                return -0.06 if n == 'head.3' else -0.10
    f.over(skull, 'head')
    f.over(lambda t: at(BONE, 0.30) if abs(_smooth(int(t.lx * 1.6) + 60, int(t.lz * 1.6) + 60, 45, 4) - 0.5) < 0.03 else -0.20 if t.face == 'bottom' else -0.08 if t.face == 'top' else None, ['ridge_', 'cheek_'])
    def jawed(t):
        if t.face == 'bottom':
            return -0.16
        if t.part == 'jaw' and t.face == 'top':
            return at(BONE, 0.30)
        if t.face in ('right', 'left') and t.fy == 0 and t.part in ('jaw.1', 'jaw.2'):
            return at(BONE, 0.40 + 0.10 * (t.fx % 2))
        if t.part in ('jaw.1', 'jaw.2') and t.face == ('left' if t.part == 'jaw.1' else 'right'):
            return -0.22
    f.over(jawed, 'jaw')
    ends = {}
    for n in f.geo:
        if n.startswith(('fang_', 'fore_', 'molar_', 'tusk_', 'low_')):
            b = f.geo[n]; k = n.split('.')[0]; a, e = ends.get(k, (0.0, 0.0)); ends[k] = (min(a, b.at[1]), max(e, b.at[1] + b.size[1]))
    def toothed(t):
        a, e = ends[t.part.split('.')[0]]; far = abs(t.ly) / max(-a, e)
        v = max(0.0, min(1.0, 0.20 + far ** 0.8 * 0.82 + {'front': 0.05, 'back': -0.12, 'left': -0.04}.get(t.face, 0.0)))
        return blend(at(BONE, v), at(TOOTH, v), 0.38)
    f.over(toothed, ['fang_', 'fore_', 'molar_', 'tusk_', 'low_'])                        # (of the same bone as the skull, only a little yellower)
    def tongued(t):
        far = ((0.0 if t.part == 'tongue' else 7.0) - t.lz) / 15.0
        return lit(t, at(FIRE, max(0.08, min(1.0, 0.14 + far * 0.62))), 0.8, 0.2 + max(0.0, far) * 0.6)
    f.over(tongued, 'tongue')

    # ------------------------------------------------ horns: charred, split, and a glow in the splits that grows towards the ends
    LEN = {'': (0.0, 10), '_b': (8.6, 10), '_c': (17.2, 9), '_d': (24.8, 7)}
    def charred(t):
        p = t.part.split('.')[0]
        if p.startswith('tine'):
            far = 0.42 + max(0.0, -t.ly) / 9.0 * 0.58
        else:
            end = p[-2:] if p[-2:] in LEN else ''
            far = (LEN[end][0] + max(0.0, -t.ly)) / 31.0
        if far > 0.86:
            return lit(t, at(FIRE, min(1.0, 0.60 + (far - 0.86) * 2.9)), 0.9, 0.95)
        if far > 0.36 and _hash(t.u * 3 + 7, t.v * 5 + 3, 51) > 0.985 - (far - 0.36) * 0.14:
            return lit(t, at(FIRE, 0.34 + far * 0.36), 0.8, 0.5)                              # sparks that have not gone out
        if far > 0.66:
            c = blend(f.px[t.u, t.v], at(FIRE, 0.42), (far - 0.66) * 2.2); g.px[t.u, t.v] = tuple(int(q * (far - 0.66) * 1.4) for q in c[:3]) + (255,)
            return tuple(c[:3]) + (255,)
    f.over(charred, ['antler_', 'tine_'])

    # ------------------------------------------------ quills and claws: black where they come out of the hide, pale at the point
    tall = {}
    for n in f.geo:
        if n.startswith(('quill', 'nape', 'rump', 'barb', 'knot')):
            k = n.split('.')[0]; tall[k] = max(tall.get(k, 0.0), -f.geo[n].at[1])
    def quilled(t):
        far = max(0.0, -t.ly) / tall[t.part.split('.')[0]]
        v = 0.02 + far ** 1.5 * 0.86 + {'front': 0.05, 'top': 0.06, 'back': -0.08}.get(t.face, 0.0) - (0.06 if t.fy % 3 == 2 else 0.0)
        c = at(BONE, max(0.0, min(1.0, v)))
        return blend(at(HIDE, 0.30), c, min(1.0, far * 1.8)) if far < 0.55 else c
    f.over(quilled, ['quill', 'nape', 'rump', 'barb', 'knot'])
    f.over(lambda t: at(BONE, max(0.02, min(1.0, 0.06 + max(0.0, -t.lz) / 6.6 * 0.88 + {'top': 0.08, 'bottom': -0.18}.get(t.face, 0.0)))), 'claw_')

    # ------------------------------------------------ the legs burn out towards the ground: ash below the knee
    def ashen(t):
        p = t.part.split('.')[0]
        if p.startswith(('shin_', 'paw_')):
            low = max(0.0, min(1.0, (t.y - 6) / 18.0))
            return blend(f.px[t.u, t.v], at(BURNT, 0.55 + (_hash(t.u, t.v, 59) - 0.5) * 0.16), 0.30 + low * 0.45)
    f.over(ashen, ['shin_', 'paw_'])
    return f, g


if __name__ == '__main__':
    f, g = great_nightmare()
    f.save('entity/great_nightmare.png'); g.save('entity/great_nightmare_eyes.png')
