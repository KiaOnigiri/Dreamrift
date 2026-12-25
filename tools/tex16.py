"""The Eater of Dreams, painted as one body: a hide with the night in it, bone that has grown through, a mouth with no bottom, and behind the ribs the light of what it has swallowed.
python3 tools/tex16.py   (entity/dream_eater.png and dream_eater_glow.png; the model: client/model/EaterModel.java; and the trophy, see eater_trophy.py)"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from form import Form, Stuff, moved, noise3
from skin import Skin, _hash, _smooth
from tone import tones, at, blend
from px import rgb

BLACK = rgb('030108')
HIDE = tones('05030d', '0c071d', '170d33', '24154a', '342060', '472e78', '5d4090', '7657a8', '9474c0', 'b89cda', n=26)
NIGHT = tones('02040f', '050a20', '0a1336', '121f50', '1c2e6b', '2b4186', '3f59a2', '5a76bd', '7f99d6', 'adc0ec', n=26)      # and the same along its back
SKIN = tones('150a28', '2b123f', '4a1d58', '70306f', '9c4b84', 'c8749a', 'eba6b4', n=18)                    # where it is stretched thin
BONE = tones('241b34', '3f3350', '64566f', '8f8090', 'b9aba9', 'dccfc0', 'f3ead8', 'fffaf0', n=20)
TOOTH = tones('2e1f22', '5c4238', '927256', 'c4a67e', 'e6d1a8', 'f8eccf', 'fffdf4', n=18)
DREAM = tones('1c0b3a', '3c1763', '6d2688', 'a83e92', 'e0628a', 'f9946c', 'ffc873', 'ffedb0', 'fffdf0', n=26)     # the light in its belly, from the walls to the heart
CRYSTAL = tones('7a3c14', 'b8701f', 'e8a338', 'ffce62', 'ffeda6', 'fffbe6', n=14)
MAW = tones('030108', '0b0514', '1a0a26', '34123c', '5a1f52', '8a3464', n=14)
TONGUE = tones('0a0514', '1c0a2a', '3a1448', '5e2162', '8a3672', 'b85886', 'e08aa0', n=16)

# the window in either flank, in the measures of the body: its middle, and how far it reaches along and up
WIN = (1.4, 6.2, 9.0, 13.0)


def window(y, z):
    """How far a spot of the flank lies from the middle of the window: under 1 it is in it."""
    cy, cz, ry, rz = WIN
    return (abs((y - cy) / ry) ** 2.6 + abs((z - cz) / rz) ** 2.6) ** (1 / 2.6)


def dream_eater():
    f = Form.read('client/model/EaterModel.java')
    g = Skin(f.w, f.h)

    def lit(t, c, day=0.62, night=0.62):
        """A texel that shines by itself: so much of it by day, so much in the dark."""
        g.px[t.u, t.v] = tuple(int(q * night) for q in c[:3]) + (255,)
        return tuple(int(q * day) for q in c[:3]) + (255,)

    # ------------------------------------------------ the hide: the night, darkest along the back, and scales in it
    def pelt(t, seed):
        x, y, z = t.p[:, 0], t.p[:, 1], t.p[:, 2]
        v = (noise3(t.p, 7.0, 3) - 0.5) * 0.10 + (noise3(t.p, 2.6, 5) - 0.5) * 0.08
        side = t.f >= 2
        # rows of scales, each lying on the next: a dark seam under every one
        across = np.where((t.f == 3) | (t.f == 5), t.local[:, 0], t.local[:, 2])
        row = np.floor(t.local[:, 1] / 3.0); off = np.where(row.astype(int) % 2 == 0, 0.0, 2.0)
        k = (across + off) % 4.0; r = t.local[:, 1] % 3.0
        v = v + side * (np.where((r > 2.0) & (k > 0.9) & (k < 3.1), -0.055, 0.0) + np.where((k < 1.0) & (r > 1.0), -0.045, 0.0) + np.where((r < 1.0) & (k > 0.9) & (k < 3.1), 0.030, 0.0))
        return v
    hide = Stuff(HIDE, round=0.50, contrast=0.92, grain=pelt, rise=0.02, shade=0.36, lift=-0.05, rim=0.05)
    f.lay('.*', hide)
    bone = Stuff(BONE, round=0.45, contrast=0.85, grain=(3.0, 0.05), rise=0.0, shade=0.30, lift=0.06)
    f.lay(['rib_', 'brow_', 'ridge', 'spike', 'elbow_'], bone)
    f.lay(['horn_', 'blade', 'claw_', 'talon_'], bone.but(lift=0.02))
    f.lay(['plate', 'fin'], bone.but(lift=-0.10))
    f.lay(['fang_', 'tusk_', 'tooth_'], Stuff(TOOTH, round=0.35, contrast=0.5, grain=None, rise=0.0, shade=0.12, solid=False))
    f.lay('shard', Stuff(CRYSTAL, round=0.3, contrast=0.7, grain=None, rise=0.0, shade=0.10))
    f.lay(['moon$', 'moon\\.', 'star'], Stuff(CRYSTAL, round=0.4, contrast=0.4, grain=None, rise=0.0, shade=0.0, solid=False, lift=0.25))
    f.lay('moon_dark', bone.but(lift=-0.22, solid=False))
    f.lay('dream', Stuff(CRYSTAL, round=0.2, contrast=0.8, grain=None, rise=0.0, shade=0.0, solid=False))
    f.lay('hollow', Stuff(DREAM, round=0.0, contrast=0.0, grain=None, rise=0.0, shade=0.0, solid=False))
    f.lay('lid_', hide.but(lift=0.10, solid=False, shade=0.0))
    f.lay('tongue', Stuff(MAW, round=0.4, contrast=0.8, grain=(3.0, 0.06), rise=0.0, shade=0.20, lift=0.12))
    f.paint()

    # ------------------------------------------------ the belly: pale where it hangs, and the windows in its flanks
    def flank(t):
        b = t.part
        if t.face in ('right', 'left') and b in ('body', 'body.1'):
            k = window(t.ly, t.lz)
            if k < (0.93 if b == 'body.1' else 1.02):
                return 'clear'
            if b == 'body.1' and k < 1.10:                                                                # the rim: a tight fold, lit from within
                up = (WIN[0] - t.ly) / WIN[2]
                return lit(t, at(SKIN, 0.55 - up * 0.10), 0.72, 0.30) if k < 1.02 else at(HIDE, 0.62 + up * 0.16)
            if b == 'body.1' and k < 1.26:
                return -0.13
            if b == 'body' and k < 1.12:
                return -0.20
        if b == 'body' and t.face in ('right', 'left', 'front', 'back') and t.ly > 9 + 2.0 * _smooth(int(t.lz + t.lx) + 60, 3, 4, 5):
            v = 0.42 - (t.ly - 9) * 0.035 + (_smooth(int(t.lz) + 60, int(t.ly), 7, 3) - 0.5) * 0.16                 # the thin skin under it, with veins in it
            return at(SKIN, max(0.05, v))
        if b in ('body.2',) or b == 'body' and t.face == 'bottom':
            vein = abs(_smooth(int(t.lx) + 60, int(t.lz) + 60, 11, 6) - 0.5)
            return at(SKIN, 0.30 + (0.16 if vein < 0.03 else 0.0) - abs(t.lx) * 0.006 - (0.10 if t.face == 'bottom' else 0.0))
    f.over(flank, ['body', 'body.1', 'body.2'])

    # what is seen in there: a sky of its own, violet at the walls, warm at the heart, with stars
    def inside(t):
        if t.part == 'hollow':
            if t.face not in ('right', 'left'):
                return lit(t, at(DREAM, 0.30), 0.5, 0.4)
            r = math.hypot((t.lz - 6.2) / 12.5, (t.ly - 1.6) / 10.0)
            v = 0.86 - r * 0.62 + (_smooth(int(t.lz) + 40, int(t.ly) + 40, 21, 5) - 0.5) * 0.12
            star = _hash(int(t.lz) + 50, int(t.ly) + 50, 22)
            return lit(t, DREAM[-1] if star > 0.985 and r > 0.45 else at(DREAM, max(0.12, v)), 0.60, 0.66)
        r = abs(t.lx) / 17.5
        star = _hash(int(t.lx * 2) + 90, int(t.lz) + int(t.ly) * 3 + 90, 23)
        return lit(t, DREAM[-2] if star > 0.975 else at(DREAM, 0.46 - r * 0.26 + (_smooth(int(t.lx) + 40, int(t.lz + t.ly) + 40, 24, 4) - 0.5) * 0.12), 0.52, 0.52)
    f.over(inside, 'hollow')

    # and what drifts there, each thing made as it was: a house with lights in it and a moon over it; a bed, and a star
    ROOF, WALL, WOOD = tones('4a1626', '7c2438', 'b03e4c', 'dc6a5c', 'f49a78', n=9), tones('7a5a44', 'b08c66', 'dcc094', 'f8e6bc', 'fffbe8', n=9), tones('3a2018', '60402a', '8c6240', 'b88c5c', n=7)
    RED, LINEN = tones('6a1830', 'a82e44', 'd8545a', 'f28a7c', n=7), tones('b0a090', 'dccfbe', 'f6eee2', 'fffefa', n=6)
    def toned(t, ramp, base):
        v = base + {'top': 0.26, 'bottom': -0.34, 'front': -0.04, 'back': -0.16}.get(t.face, 0.06) - t.fy * 0.05
        return lit(t, at(ramp, max(0.0, min(1.0, v))), 0.74, 0.46)
    def swallowed(t):
        n = t.part
        if n == 'dream0':
            out = t.face in ('right', 'left')
            if t.face in ('right', 'left') and t.fy in (1, 2) and t.fx in (1, 5) or t.face in ('front', 'back') and t.fy in (1, 2) and t.fx == 2:
                return lit(t, rgb('fff0a8') if t.fy == 1 else rgb('ffc860'), 0.9, 0.95)
            if out and t.fy >= 2 and t.fx == 3:
                return toned(t, WOOD, 0.45)
            return toned(t, WALL, 0.66)
        if n in ('dream0.1', 'dream0.2', 'dream0.3', 'dream0.4'):
            return toned(t, ROOF, 0.40 + 0.09 * int(n[-1]) + (0.07 if t.fx % 2 else 0.0))
        if n == 'dream0.5':
            return toned(t, WOOD, 0.55)
        if n.startswith('dream1') or n.startswith('dream3'):
            return lit(t, at(CRYSTAL, 0.92 if t.face != 'bottom' else 0.7), 0.7, 0.9)
        if n == 'dream2':
            return toned(t, RED, 0.62) if t.lz < 0.5 else toned(t, LINEN, 0.66)
        if n == 'dream2.3':
            return toned(t, LINEN, 0.80)
        return toned(t, WOOD, 0.60)
    f.over(swallowed, 'dream')

    # ------------------------------------------------ bone: pale at its ends, dark where it comes out of the hide
    def ribbed(t):
        # lit from within along the edges that look at the window
        k = window(t.y + 22 - 24, t.z - 2)
        warm = 0.0
        if t.face in ('front', 'back') and k < 1.05:
            warm = 0.55 * (1.0 - k * 0.5)
        c = f.px[t.u, t.v]
        if t.part.split('.')[0].endswith(('0', '1', '2', '3')) and t.ly < 2:
            c = moved(c, -0.20 + t.ly * 0.08)
        if t.part.endswith('_d') and t.ly > 5:
            c = moved(c, -0.12 * (t.ly - 4) / 3)
        if warm:
            c2 = blend(c, at(DREAM, 0.62), warm) if len(c) == 3 else blend(c[:3] + (255,), at(DREAM, 0.62), warm)
            g.px[t.u, t.v] = tuple(int(q * 0.22) for q in c2[:3]) + (255,)
            return tuple(c2[:3]) + (255,)
        return c
    f.over(ribbed, 'rib_')
    LONG = {'': (0, 11), '_b': (8.4, 10), '_c': (16.8, 10), '_d': (25.2, 9), '_e': (32.6, 8)}
    def horned(t):
        """Rings of growth, and from the dark of the root to a tip of old gold."""
        part = t.part.split('.')[0]
        end = part[-2:] if part[-2:] in LONG else ''
        far = (LONG[end][0] + max(0.0, -t.ly)) / 41.0
        ring = (LONG[end][0] - t.ly) % 4.0
        v = 0.20 + far * 0.62 + (-0.11 if ring < 1.0 else 0.04 if ring < 2.0 else 0.0) + {'top': 0.10, 'bottom': -0.12, 'front': 0.05, 'back': -0.10, 'left': 0.0, 'right': 0.02}[t.face]
        v += (_smooth(int(t.lx * 2) + 30, int(t.ly) + 60, 31, 3) - 0.5) * 0.08
        c = at(BONE, max(0.02, min(1.0, v)))
        gold = max(0.0, (far - 0.70) / 0.30)
        return blend(c, at(CRYSTAL, min(1.0, v + 0.05)), gold * 0.75) if gold > 0 else c
    f.over(horned, 'horn_')
    def bladed(t):
        far = min(1.0, (abs(t.ly) - 2) / 10.0)
        if far <= 0:
            return -0.10
        c = at(BONE, max(0.0, min(1.0, 0.36 + far * 0.5 + {'top': 0.1, 'bottom': -0.12, 'front': -0.05, 'back': 0.06}.get(t.face, 0.0) - (0.07 if t.fy % 3 == 2 else 0.0))))
        return blend(c, at(CRYSTAL, 0.8), max(0.0, far - 0.6) * 1.6)
    f.over(bladed, 'blade')
    def nailed(t):
        """Claws: black where they leave the paw, and pale at the point."""
        z0 = -10.0 if t.part.startswith('claw') else -6.0
        far = min(1.0, max(0.0, t.lz / z0))
        return at(BONE, max(0.02, min(1.0, 0.10 + far * 0.84 + {'top': 0.08, 'bottom': -0.18, 'front': 0.10}.get(t.face, -0.04))))
    f.over(nailed, ['claw_', 'talon_'])
    def plated(t):
        """Every plate is worn pale along its keel, and cracked."""
        h = {'plate': 1.0, 'fin': 1.0}.get(t.part[:5].rstrip('0123456789.'), 1.0)
        crack = abs(_smooth(int(t.x * 1.3) + 50, int(t.z * 1.3) + 90, 41, 5) - 0.5) < 0.018
        up = 0.20 if t.part.endswith('.2') or t.part.startswith('fin') and t.part.endswith('.1') else 0.08 if t.part.endswith('.1') else -0.04
        return up - (0.16 if crack else 0.0)
    f.over(plated, ['plate', 'fin'])
    def browed(t):
        crack = abs(_smooth(int(t.lx * 1.2) + 60, int(t.lz * 1.2) + int(t.ly) + 60, 43, 5) - 0.5) < 0.020
        if crack:
            return -0.22
        if t.face == 'bottom':
            return -0.30
        if t.face == 'front':
            return 0.06 - 0.05 * t.fy
    f.over(browed, ['brow_', 'ridge'])

    # ------------------------------------------------ teeth: dark out of the gum, and the whiter the nearer the point
    ends = {}
    for n in f.geo:
        if n.startswith(('fang_', 'tusk_', 'tooth_')):
            b = f.geo[n]; k = n.split('.')[0]
            a, e = ends.get(k, (0.0, 0.0)); ends[k] = (min(a, b.at[1]), max(e, b.at[1] + b.size[1]))
    def toothed(t):
        a, e = ends[t.part.split('.')[0]]
        far = abs(t.ly) / max(-a, e)
        v = 0.10 + far ** 0.8 * 0.92 + {'front': 0.05, 'top': 0.08, 'bottom': 0.05, 'back': -0.12, 'right': 0.0, 'left': -0.04}[t.face]
        v += (_smooth(int(t.lx * 2) + 40, int(t.ly * 1.0) + 40, 51, 3) - 0.5) * 0.08
        return at(TOOTH, max(0.0, min(1.0, v)))
    f.over(toothed, ['fang_', 'tusk_', 'tooth_'])

    # ------------------------------------------------ the head: eyes far back under the brow, and the mouth
    def faced(t):
        n = t.part
        if n == 'head' and t.face == 'front':                                                             # sockets, and in each a slit of light that looks out
            for s in (-1, 1):
                x, y = (t.lx * s) - 8.6, t.ly + 10.4
                if abs(x) < 5.4 and -2.6 < y < 2.6 and abs(x) / 5.8 + abs(y) / 3.6 < 1.05:
                    tilt = y + x * 0.22 + 0.1                                                              # slanted inwards and down
                    if abs(tilt) < 0.8 and -4.0 < x < 3.4:
                        k = 1.0 - abs(x + 0.4) / 4.6
                        return lit(t, at(DREAM, 0.66 + 0.24 * k), 0.62, 0.55)
                    if abs(tilt) < 1.7 and -4.4 < x < 4.0:
                        return lit(t, at(DREAM, 0.44), 0.30, 0.26)
                    return BLACK
        if n == 'head' and t.face in ('right', 'left'):                                                    # and two small ones behind, on the side
            for z, y, w in ((-9.5, -11.4, 1.9), (-5.5, -12.0, 1.4)):
                dz, dy = t.lz - z, t.ly - y
                if abs(dz) < w and abs(dy) < 0.9:
                    return lit(t, at(DREAM, 0.84 if abs(dz) < w * 0.6 else 0.66), 0.6, 0.55)
                if abs(dz) < w + 1.1 and abs(dy) < 1.9:
                    return BLACK
        if n == 'head.2' and t.face == 'front':                                                            # nostrils, with a breath of light in them
            for s in (-1, 1):
                x, y = t.lx * s - 5.0, t.ly + 6.2
                if abs(x) < 2.6 - max(0, y) * 0.7 and -1.2 < y < 1.6:
                    return BLACK
                if abs(x) < 3.6 and -2.2 < y <= -1.2:
                    return 0.10
        if n in ('head.1', 'head.2') and t.face in ('right', 'left', 'front') and t.fy >= t.fh - 2:             # the lip drawn back from the gum
            return at(MAW, 0.62 - 0.22 * (t.fy == t.fh - 1) + 0.10 * ((t.fx // 2) % 2))
        if n in ('head.1', 'head.2') and t.face in ('right', 'left') and t.fy in (3, 5) and (t.fx + t.fy) % 7 < 4:
            return -0.10                                                                                   # the snout is wrinkled above it
        if n in ('head', 'head.1', 'head.2') and t.face == 'bottom':                                        # the roof of the mouth: nothing, and stars in it
            star = _hash(int(t.lx) + 60, int(t.lz) + 60, 61)
            if star > 0.975:
                return lit(t, at(DREAM, 0.95 if star > 0.99 else 0.62), 0.6, 0.7)
            rim = abs(t.lx) > (11 if n != 'head.2' else 7.4) or t.lz < -31.5 and n == 'head.1'
            return at(MAW, 0.34) if rim else BLACK
    f.over(faced, ['head', 'head.1', 'head.2'])
    f.over(lambda t: at(MAW, 0.30) if t.face in ('front',) and t.ly > 2 else None, 'cheek_')

    def jawed(t):
        n = t.part
        if n == 'jaw' and t.face == 'top':
            star = _hash(int(t.lx) + 70, int(t.lz) + 90, 62)
            if star > 0.978:
                return lit(t, at(DREAM, 0.95 if star > 0.991 else 0.60), 0.6, 0.7)
            return at(MAW, 0.26) if abs(t.lx) > 11.6 or t.lz < -33 else BLACK
        if n in ('jaw.1', 'jaw.2', 'jaw.3'):                                                                # the gum
            v = 0.72 + (0.10 if t.face == 'top' else 0.0) - 0.12 * t.fy - (0.14 if (t.fx // 2) % 3 == 0 else 0.0)
            inward = t.face == ('left' if n == 'jaw.1' else 'right' if n == 'jaw.2' else 'back')
            return at(MAW, max(0.1, v - (0.30 if inward else 0.0)))
        if n == 'jaw.5':                                                                                    # the pouch, pleated like the throat of a whale; what goes down shines through it
            if t.face == 'top':
                return BLACK
            along = t.lz if t.face in ('right', 'left') else t.lx
            fold = int(math.floor((t.ly if t.face in ('right', 'left') else t.lx) + 60)) % 3
            v = 0.34 + (0.10 if fold == 0 else -0.16 if fold == 2 else 0.0) - (0.10 if t.face == 'bottom' else 0.0) + (_smooth(int(t.lx) + 60, int(t.lz) + 60, 63, 5) - 0.5) * 0.14
            glowing = max(0.0, 1.0 - math.hypot((t.lz + 9) / 11.0, (t.ly - 9) / 5.0)) if t.face in ('right', 'left') else 0.0
            c = at(SKIN, max(0.03, min(1.0, v)))
            if glowing > 0.05:
                c = blend(c, at(DREAM, 0.58), glowing * 0.55)
                g.px[t.u, t.v] = tuple(int(q * 0.34 * glowing) for q in c[:3]) + (255,)
            return c
    f.over(jawed, ['jaw', 'jaw.1', 'jaw.2', 'jaw.3', 'jaw.5'])

    # its tongue is a strip of the evening: dark where it comes up out of the throat, violet towards the tip, a furrow along it, and stars that have stuck to it
    def tongued(t):
        far = ({'tongue': 0.0, 'tongue_b': 12.0, 'tongue_c': 21.6}[t.part] - t.lz) / 31.0
        v = 0.16 + max(0.0, min(1.0, far)) * 0.46 + (_smooth(int(t.lx * 2) + 60, int(t.lz * 1.5) + 90, 65, 4) - 0.5) * 0.12
        if t.face == 'top':
            if abs(t.lx) < 0.9:
                v -= 0.16
            elif abs(t.lx) < 1.9:
                v += 0.06
            if t.fx in (0, t.fw - 1):
                v -= 0.10
            star = _hash(int(t.lx) + 90, int(t.lz + far * 40) + 130, 66)
            if star > 0.955 and abs(t.lx) > 1.6:
                return lit(t, at(DREAM, 0.93 if star > 0.98 else 0.66), 0.75, 0.6)
        else:
            v -= 0.14 if t.face == 'bottom' else 0.06
        return at(TONGUE, max(0.0, min(1.0, v)))
    f.over(tongued, 'tongue')

    # the gullet: rings going down into the dark, and at the end of it, very far, a light
    def gullet(t):
        if t.face != 'front':
            return None
        r = math.hypot(t.lx / 13.0, (t.ly - 1.0) / 10.0)
        if r > 1.0:
            return -0.28
        if r < 0.10:
            return lit(t, DREAM[-1], 0.9, 1.0)
        if r < 0.34:
            return lit(t, at(DREAM, 0.94 - (r - 0.10) * 2.6), 0.75, 0.85)
        ring = 0.10 if int(r * 9) % 2 else 0.0
        c = at(MAW, max(0.02, 0.62 - r * 0.62 + ring))
        star = _hash(int(t.lx) + 80, int(t.ly) + 80, 64)
        if star > 0.972 and r > 0.45:
            return lit(t, at(DREAM, 0.85), 0.6, 0.6)
        return lit(t, c, 0.9, 0.25)
    f.over(gullet, 'body.5')

    # ------------------------------------------------ crystals, the lure and its moon
    def crystal(t):
        top = t.part.endswith('.1')
        h = 13.0
        v = 0.92 + min(0.0, (t.ly + 9) * -0.055) if not top else 1.0
        v = 1.0 if top else max(0.04, min(1.0, 0.18 - (t.ly - 2) * 0.075))
        v += (0.12 if t.fx == 0 else -0.10 if t.fx == t.fw - 1 else 0.0) - (0.10 if t.face in ('left', 'back') else 0.0) - (0.10 if (t.fx + t.fy) % 6 == 5 else 0.0)
        return lit(t, at(CRYSTAL, max(0.0, min(1.0, v))), 0.62, 0.50)
    f.over(crystal, 'shard')
    def lured(t):
        k = {'lure': 0, 'lure_b': 1, 'lure_c': 2, 'lure_d': 3}[t.part.split('.')[0]]
        far = (k * 8.5 - t.ly) / 34.0
        if far > 0.45:
            c = blend(f.px[t.u, t.v], at(CRYSTAL, 0.55), min(1.0, (far - 0.45) * 1.7))
            g.px[t.u, t.v] = tuple(int(q * max(0.0, far - 0.55) * 0.9) for q in c[:3]) + (255,)
            return c
    f.over(lured, 'lure')
    def moonlit(t):
        v = 0.86 + (0.10 if t.face in ('top', 'front') else -0.14 if t.face == 'bottom' else 0.0) - (0.16 if _hash(int(t.lx) + 20, int(t.ly) + 20, 71) > 0.80 else 0.0)
        return lit(t, at(CRYSTAL, min(1.0, v)), 0.62, 0.48)
    f.over(moonlit, ['moon$', 'moon\\.', 'star'])

    # ------------------------------------------------ the night in its hide: stars, more of them the nearer the back, and here and there two or three that belong together
    dark = {tuple(c[:3]): i for i, c in enumerate(HIDE)}
    def nightly(t):
        i = dark.get(tuple(f.px[t.u, t.v][:3]))
        if i is None:
            return None
        k = (24 - t.y - 20) / 20.0 + (0.22 if t.face == 'top' else -0.30 if t.face == 'bottom' else 0.0) + (_smooth(int(t.x) + 90, int(t.z + t.y) + 90, 83, 7) - 0.5) * 0.5
        k = max(0.0, min(1.0, k))
        return blend(HIDE[i], NIGHT[max(0, int(i * 0.90 - 1))], k * 0.92) if k > 0.02 else None
    marks = {}
    def starry(t):
        if tuple(f.px[t.u, t.v][:3]) not in dark or t.face == 'bottom':
            return None
        high = max(0.0, min(1.0, (t.y * -1 + 24 - 8) / 34.0))
        s = _hash(int(t.u), int(t.v), 81)
        if s > 0.9975 - 0.0060 * high * (1.6 if t.face == 'top' else 1.0):
            return lit(t, rgb('ffe9b8') if s > 0.9985 else rgb('8f86d8'), 0.70, 0.50 if s > 0.9985 else 0.22)
    hides = [n for n in f.geo if f.stuff[n] is hide]
    bare = set()
    f.over(lambda t: bare.add((t.u, t.v)) if tuple(f.px[t.u, t.v][:3]) in dark else None, hides)
    f.over(starry, hides)
    f.over(nightly, hides)

    # and signs, a few stars that somebody has joined up, on the broad sides of it: on its back, its arms, its haunches and along the tail
    def signs(names, faces, seed, stars=4):
        """Lays one sign on each of these faces: stars well apart from one another, and a thread from each to the next."""
        spots = {}
        f.over(lambda t: spots.setdefault((t.part, t.face), {}).__setitem__((t.fx, t.fy), (t.u, t.v, t.fw, t.fh)) if t.face in faces else None, names)
        for (part, face), at_ in spots.items():
            fw, fh = next(iter(at_.values()))[2:]
            key = seed + sum(ord(c) for c in part) * 7 + len(face); apart = 0.42 * math.hypot(fw, fh) / math.sqrt(stars) * 1.25; found = []
            for k in range(600):
                x, y = 1 + int(_hash(key + k, 11, 92) * (fw - 2)), 1 + int(_hash(key + k, 17, 93) * (fh - 2))
                if len(found) < stars and at_[(x, y)][:2] in bare and all(math.hypot(x - a, y - b) > apart for a, b in found):
                    found.append((x, y))
            if len(found) < 3:
                continue
            # from star to star, always to the nearest of those that are left, so that the thread does not cross itself
            found.sort(); way = [found.pop(0)]
            while found:
                found.sort(key=lambda q: math.hypot(q[0] - way[-1][0], q[1] - way[-1][1])); way.append(found.pop(0))
            for (x0, y0), (x1, y1) in zip(way, way[1:]):
                n = max(abs(x1 - x0), abs(y1 - y0))
                for i in range(1, n):
                    q = at_[(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n))][:2]
                    if q in bare:
                        c = blend(f.px[q], rgb('9aa0f0'), 0.26); f.px[q] = tuple(c[:3]) + (255,); g.px[q] = tuple(int(v * 0.16) for v in c[:3]) + (255,)
            for i, q in enumerate(way):
                c = rgb('fff2cc') if i == len(way) // 2 else rgb('cfcaff'); q = at_[q][:2]
                f.px[q] = tuple(c[:3]) + (255,); g.px[q] = tuple(int(v * 0.66) for v in c[:3]) + (255,)
    signs(['saddle'], ('top',), 5, 6)
    signs(['body.3'], ('right', 'left'), 9, 4)
    signs(['arm_right', 'arm_left'], ('right', 'left'), 13, 5)
    signs(['thigh_right', 'thigh_left'], ('right', 'left'), 15, 5)
    signs(['tail', 'tail_b'], ('top', 'right', 'left'), 21, 4)
    signs(['head'], ('top',), 27, 5)
    signs(['cheek_right', 'cheek_left'], ('right', 'left'), 29, 4)
    return f, g


if __name__ == '__main__':
    f, g = dream_eater()
    f.save('entity/dream_eater.png'); g.save('entity/dream_eater_glow.png')
    # its trophy, in the same colours
    import eater_trophy
    from px import save
    for k, im in enumerate(eater_trophy.pictures()):
        save(im, 'block/eater_trophy%s.png' % ('_%d' % k if k else ''))
