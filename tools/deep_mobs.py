"""The skins of those who live in the deep, each painted as one body in space (form.py). python3 tools/deep_mobs.py [names]"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from form import Form, Stuff, noise3, moved, FACES
from skin import Skin, _hash, _smooth
from tone import tones, blend, at, step
from px import rgb

SKINS = {}
J = 'deep/client/model/%sModel.java'


def skin(f):
    SKINS[f.__name__] = f
    return f


def calm(cell=4.0, depth=0.045):
    return (cell, depth)


COPPER = Stuff(('3c150e', '672a1a', '954529', 'bd6a42', 'dd9364', 'f4c298', 'fff0da'), n=11, round=0.75, contrast=1.05, grain=(3.0, 0.05), rise=0.10, shade=0.34, lift=0.02)
BRASS = Stuff(('3a240c', '664314', '936a25', 'bb9038', 'dab65e', 'f1d78f', 'fdf3ca'), n=11, round=0.6, contrast=1.0, grain=(3.0, 0.04), rise=0.08, shade=0.32, lift=0.0)
CANVAS = Stuff(('3d3428', '5c4f3c', '7f6e54', 'a08d6e', 'bfac8a', 'dccbaa'), n=11, round=0.55, contrast=0.85, grain=(3.0, 0.07), rise=0.12, shade=0.38, lift=0.02)
LEAD = Stuff(('121620', '222a36', '37424f', '505d6b', '6e7c89', '93a0ab'), n=9, round=0.4, contrast=0.9, grain=(2.6, 0.06), rise=0.05, shade=0.30, rim=0.05)
LEATHER = Stuff(('26160e', '40271a', '5f3d28', '7e563a', '9d7450'), n=9, round=0.4, contrast=0.9, grain=(3.0, 0.05), rise=0.05, shade=0.30)
INK = rgb('0a1224')


# ------------------------------------------------------------------ the lamp jelly
def _jelly(ramp, trim, bulb, name, bloom):
    f = Form.read(J % 'LampJelly')
    glow = Skin(f.w, f.h); glow.boxes = f.boxes
    cloth = Stuff(ramp, n=11, round=0.6, contrast=0.75, grain=None, rise=0.18, shade=0.30, lift=0.06, alpha=226)
    f.lay(['shade$', 'mid$', 'low$'], cloth)
    f.lay('fringe', Stuff(trim, n=7, round=0.2, contrast=0.6, grain=None, rise=0.0, shade=0.0, solid=False))
    f.lay('knob', BRASS)
    f.lay('bulb', Stuff(bulb, n=6, round=0.9, contrast=0.5, lift=0.26, grain=None, rise=0.0, shade=0.0, solid=False))
    f.lay(['arm', 'end'], Stuff(ramp, n=9, round=0.0, contrast=0.3, grain=None, rise=0.0, shade=0.0, lift=0.10, alpha=200, solid=False))
    f.paint()
    hem = tones(*trim, n=7)
    warm = tones(*bulb, n=6)

    def cloth_(t):
        """Pleats that run from the knob to the hem; a braid along each hem; between the pleats a small flower woven in."""
        if t.part in ('shade', 'mid', 'low'):
            if t.face == 'bottom':
                return moved(f.px[t.u, t.v], -0.10)
            if t.face == 'top':
                r = max(abs(t.x), abs(t.z))
                k = int(math.floor(math.atan2(t.z, t.x) / math.pi * 8.0 + 16.0))
                return 0.04 if k % 2 else -0.04
            if t.fy == t.fh - 1:
                c = hem[5 if t.fx % 2 else 3]
                return (c[0], c[1], c[2], 255)
            k = (t.fx + (2 if t.part == 'mid' else 0)) % 4
            if t.part == 'low' and k == 2 and t.fy == 1 and (t.fx // 4) % 2 == 0:
                c = hem[6]
                return (c[0], c[1], c[2], 255)
            return {0: 0.07, 1: 0.03, 2: -0.03, 3: -0.09}[k]
    f.over(cloth_, ['shade', 'mid', 'low'])

    def tassels(t):
        if t.face in ('top', 'bottom'):
            return 'clear'
        long_ = 3 if t.fx % 4 == 1 else 2 if t.fx % 2 else 1
        if t.fy >= long_:
            return 'clear'
        c = hem[max(0, 5 - t.fy - (1 if t.fx % 4 != 1 else 0))]
        return (c[0], c[1], c[2], 255)
    f.over(tassels, 'fringe')

    def ribbons(t):
        o = f.px[t.u, t.v]
        k = t.fy + (6 if t.part.startswith('end') else 0)
        if t.part.startswith('end') and t.fy == t.fh - 1 and t.fx == 1:
            return 'clear'
        c = moved(o, 0.10 - k * 0.018)
        # a row of points down each: what stings, a colour of its own
        if t.fx == 0 and k % 3 == 1:
            c = hem[6]
        return (c[0], c[1], c[2], max(96, 214 - k * 8))
    f.over(ribbons, ['arm', 'end'])

    def lit(t):
        # the bulb shines through the cloth: strongest low in the middle of each side
        d = math.sqrt((t.x * 0.8) ** 2 + (t.y - 8.0) ** 2 + (t.z * 0.8) ** 2)
        k = max(0.0, 1.0 - d / 9.5)
        if t.part == 'bulb':
            c = warm[-1 if t.fy < 3 else -2]
            glow.set(t.u, t.v, (c[0], c[1], c[2], 255)); return None
        if t.part in ('arm0', 'arm1', 'arm2', 'arm3', 'arm4', 'arm5') or t.part.startswith('end'):
            k2 = 0.24 if t.fx == 0 and (t.fy + (6 if t.part.startswith('end') else 0)) % 3 == 1 else 0.06
            glow.set(t.u, t.v, tuple(int(v * k2) for v in rgb(bloom)[:3]) + (255,)); return None
        if t.face == 'top':
            k *= 0.6
        k = round(k * 8) / 8 * (1.0 if t.part != 'fringe' else 0.5)
        if k > 0 and f.px[t.u, t.v][3]:
            glow.set(t.u, t.v, tuple(int(v * k * 0.62) for v in rgb(bloom)[:3]) + (255,))
    f.over(lit, [n for n in f.geo if n != 'knob'])
    f.save('entity/deep/%s.png' % name); glow.save('entity/deep/%s_glow.png' % name)


@skin
def lamp_jelly():
    _jelly(('6a2a1c', '9c4a26', 'cd7634', 'eca65a', 'fbd08c', 'fff0c8'), ('6a1c1c', 'a83a2a', 'e07a44', 'ffd490'), ('f0a83c', 'ffd670', 'fff2be', 'ffffff'), 'lamp_jelly_0', 'ffb860')
    _jelly(('4c1c44', '7a3260', 'ac5480', 'd4839e', 'f0b6be', 'fde4de'), ('3a1c5a', '6a3a92', 'a878cc', 'ecc8f2'), ('f09a5c', 'ffc890', 'ffecd0', 'ffffff'), 'lamp_jelly_1', 'ff9c9c')
    _jelly(('123c4e', '1e6070', '348e92', '64baae', 'a2dec8', 'e0f8e4'), ('1c3a6a', '3a68a4', '7aaeda', 'd4f0fc'), ('e8b84c', 'ffe08a', 'fff6cc', 'ffffff'), 'lamp_jelly_2', 'a8f0d0')


# ------------------------------------------------------------------ the scissor-fish
@skin
def tailor_fish():
    f = Form.read(J % 'TailorFish')
    cloth = Stuff(('141c34', '22304e', '35496c', '4d668a', '6d88a8', '96aec6'), n=11, round=0.25, contrast=0.6, grain=(3.0, 0.05), rise=0.0, shade=0.22, lift=0.04)
    steel = Stuff(('2c3646', '4c5a6c', '7a8a9a', 'abb9c4', 'd9e2e8', 'ffffff'), n=11, round=0.3, contrast=0.9, grain=None, rise=0.0, shade=0.18, lift=0.10)
    f.lay(['head$', 'mid', 'back', 'tail'], cloth)
    f.lay(['blade', 'tip'], steel); f.lay('bow', Stuff(('3a0f1a', '661c28', '98323a', 'c85650', 'ee8a74', 'ffc4a4'), n=10, round=0.5, contrast=0.9, grain=None, rise=0.0, shade=0.2))
    f.lay('screw', BRASS); f.lay('eye', Stuff(('8c7a5e', 'c0ac8a', 'e8d8b8', 'fff8e6'), n=7, round=0.6, contrast=0.8, grain=None, rise=0.0, shade=0.0, lift=0.10))
    f.paint()
    seam, thread, stripe = rgb('0e1426'), rgb('f0e4c4'), rgb('b8455a')

    def cut(t):
        """Cloth of a checked suit: a red line and a pale one each way; hemmed with big stitches; the tail torn off and frayed."""
        if t.part == 'tail':
            n = 5 - int(_hash(t.fx, 3, 9) * 3.4)
            if t.fy if t.face == 'top' else t.fy:
                pass
            row = (t.fh - 1 - t.fy) if t.face == 'top' else (t.fh - 1 - t.fy)
            if row >= n:
                return 'clear'
            if row >= n - 1:
                return thread if t.fx % 2 else moved(f.px[t.u, t.v], 0.12)
        if t.face in ('top', 'bottom'):
            x, z = int(math.floor(t.x + 100)), int(math.floor(t.z + 100))
            wide = {'head': 3, 'mid': 5, 'back': 4, 'tail': 3}[t.part]
            if t.fx in (0, t.fw - 1) and t.part != 'tail':
                return thread if z % 3 != 0 else seam
            if x % 5 == 2:
                return blend(f.px[t.u, t.v], stripe, 0.75)
            if z % 5 == 1:
                return moved(f.px[t.u, t.v], 0.12)
            return None
        return -0.05
    f.over(cut, ['head$', 'mid', 'back', 'tail'])

    def blades(t):
        # an edge ground bright, a groove along it, dark toward the bow
        inner = t.fw - 1
        if t.face in ('top', 'bottom'):
            if t.part.startswith('tip'):
                return 0.16
            return 0.14 if t.fx == inner else -0.06 if t.fx == 0 else None
        if t.part.startswith('tip') and t.face == 'front':
            return 0.2
    f.over(blades, ['blade', 'tip'])

    def bows(t):
        # an oval of red enamel, open in its middle
        if t.face in ('top', 'bottom'):
            dx, dz = (t.fx - (t.fw - 1) / 2) / (t.fw / 2), (t.fy - (t.fh - 1) / 2) / (t.fh / 2)
            r = math.hypot(dx, dz)
            if r < 0.50 or r > 1.12:
                return 'clear'
            return 0.10 if dx + dz < -0.2 and t.face == 'top' else -0.08 if dx + dz > 0.5 else None
        if t.fx in (0, t.fw - 1):
            return 'clear'
    f.over(bows, ['bow'])

    def buttons(t):
        if t.face == 'top':
            return INK if (t.fx + t.fy) % 2 == 0 else thread
    f.over(buttons, ['eye'])
    f.save('entity/deep/tailor_fish.png')


# ------------------------------------------------------------------ the diver, and the suit for a player
WATER = tones('0a2c44', '10465e', '1a6a7e', '2f949c', '62c4b8', 'aeeed8', n=9)


def _window(f, part, face, w, h, glow=None, flame=None):
    """A round window: a brass ring with bolts, behind it water, a line where it meets the air, and maybe a small flame in it."""
    fx, fy, fw, fh = f.faces(part)[face]
    ring = tones('4a2e10', '7c5520', 'ab8034', 'd4aa56', 'f2d68e', 'fff6d2', n=8)
    cx, cy = (fw - 1) / 2, (fh - 1) / 2
    for y in range(fh):
        for x in range(fw):
            r = math.hypot((x - cx) / (fw / 2), (y - cy) / (fh / 2))
            if r < 0.72:
                v = 5 - y if y > 1 else 7
                c = WATER[max(0, min(8, int(4.5 - (y - cy) * 0.9)))]
                if y < cy - 1.2:
                    c = rgb('142036')                                         # over the water there is a little air, and it is dark
                elif y == math.ceil(cy - 1.2):
                    c = WATER[8]
                f.px[fx + x, fy + y] = c
                if flame and abs(x - cx) < 1.0 and cy - 1 <= y <= cy + 1:
                    k = int(y - (cy - 1))
                    c = rgb(flame[min(len(flame) - 1, k)])
                    f.px[fx + x, fy + y] = c
                    if glow:
                        glow.px[fx + x, fy + y] = c
                elif glow:
                    glow.px[fx + x, fy + y] = tuple(int(v * 0.35) for v in WATER[5][:3]) + (255,)
            else:
                a = math.atan2(y - cy, x - cx)
                v = 4.0 - math.cos(a - math.pi / 4) * -2.0 if False else 3.6 + math.cos(a + 3 * math.pi / 4) * 2.4
                f.px[fx + x, fy + y] = ring[max(0, min(7, int(v + 0.5)))]
    for x, y in ((0, 0), (fw - 1, 0), (0, fh - 1), (fw - 1, fh - 1)):
        f.px[fx + x, fy + y] = moved(f.px[fx + x, fy + y], -0.22)


def _suit(f, helmet, collar, coat, weights, cuffs, boots, belts, legs, sleeves):
    f.lay(helmet, COPPER); f.lay(collar, BRASS); f.lay(coat, CANVAS); f.lay(weights, LEAD); f.lay(cuffs, COPPER); f.lay(boots, LEAD); f.lay(belts, LEATHER)
    f.lay(legs, CANVAS); f.lay(sleeves, CANVAS)


def _riveted(f):
    """What a helmet of beaten copper has: a seam from front to back with rivets on it, green in the lap of its joints, dents."""
    green = rgb('6aa48c')

    def g(t):
        r = noise3(np.array([[t.x, t.y, t.z]]), 2.4, 13)[0]
        if t.face == 'top' and abs(t.x) < 1.0:
            return 0.10 if int(t.z + 50) % 3 == 0 else -0.10
        if t.face in ('left', 'right', 'back', 'front') and t.fy in (0, t.fh - 1) and t.fx % 3 == 1:
            return 0.14 if t.fy == 0 else -0.14
        if r > 0.80 and t.face != 'bottom':
            return blend(f.px[t.u, t.v], green, 0.45)
        if r < 0.17:
            return -0.06
    return g


def _canvas(f, folds=()):
    def g(t):
        if t.face in ('top', 'bottom'):
            return None
        # seams sewn double down the sides, creases where a limb bends
        if t.fx == 0 and t.face in ('left', 'right'):
            return -0.05 if t.fy % 2 else 0.03
        if t.fy % 5 == 3 and 0 < t.fx < t.fw - 1 and _hash(t.fx // 2, t.fy, 5) > 0.35:
            return -0.10
        if t.fy % 5 == 4 and _hash(t.fx // 2, t.fy - 1, 5) > 0.35:
            return 0.06
    return g


@skin
def diver():
    for name, flame in (('diver', ('9ad8f0', '4c9ad8', '2c5cb0')), ('diver_named', ('fff0b0', 'ffb84c', 'f07a2c'))):
        f = Form.read(J % 'Diver')
        glow = Skin(f.w, f.h); glow.boxes = f.boxes
        _suit(f, ['head$', 'crown', 'neck', 'window'], ['collar'], ['body$'], ['weight'], ['right_cuff', 'left_cuff'], ['right_boot', 'left_boot'], ['belt'], ['right_leg$', 'left_leg$', 'right_shin$', 'left_shin$'],
              ['right_arm$', 'left_arm$', 'right_fore$', 'left_fore$'])
        f.lay(['right_mitt', 'left_mitt'], LEATHER); f.lay('hose', Stuff(('1a1418', '342a2c', '564844', '7c6c62', 'a29282'), n=8, round=0.6, grain=None, rise=0.0, shade=0.2)); f.lay('tag', BRASS)
        f.paint()
        f.over(_riveted(f), ['head$', 'crown', 'neck'])
        f.over(_canvas(f), ['body$', 'right_leg$', 'left_leg$', 'right_shin$', 'left_shin$', 'right_arm$', 'left_arm$', 'right_fore$', 'left_fore$'])
        _window(f, 'window', 'front', 7, 7, glow, flame); _window(f, 'window_left', 'left', 6, 6, glow)
        fx, fy, fw, fh = f.faces('window_right')['right'] if f.geo['window_right'].u != f.geo['window_left'].u else (0, 0, 0, 0)
        if fw:
            _window(f, 'window_right', 'right', 6, 6, glow)
        # bolts round the collar, a chain on it, letters nobody can read any more on the lead
        for face in ('front', 'back', 'left', 'right'):
            _, _, fw, fh = f.faces('collar')[face]
            for x in range(1, fw, 3):
                f.put('collar', face, x, 1, rgb('fff2c4')); f.put('collar', face, x, 2, rgb('4a2e10'))
        f.stamp('weight', 'front', 0, 1, 'a.aa\n....\naa.a', {'a': 0.16})
        f.over(lambda t: 0.10 if (t.fy if t.face not in ('top', 'bottom') else t.fx) % 2 == 0 else -0.10, ['hose', 'hose_end'])
        f.over(lambda t: rgb('d8b25a') if t.face == 'front' and t.fx in (5, 6) and t.fy < 3 else -0.06 if t.fy == 1 and t.face != 'top' else None, ['belt'])
        f.over(lambda t: blend(f.px[t.u, t.v], rgb('c46c40'), 0.8) if t.face in ('front', 'top') and t.z < -3.2 and t.y < 23 else -0.12 if t.fy == t.fh - 1 and t.face not in ('top', 'bottom') else None, ['right_boot', 'left_boot'])
        f.stamp('tag', 'front', 0, 1, 'aaa\n...\naa.', {'a': -0.25})
        f.save('entity/deep/%s.png' % name); glow.save('entity/deep/%s_glow.png' % name)


@skin
def suit():
    f = Form.read(J % 'Suit')
    _suit(f, ['helmet$', 'crown', 'window'], ['collar'], ['coat$'], ['weight'], ['right_cuff', 'left_cuff'], ['right_boot', 'left_boot'], ['belt'], ['right_trouser', 'left_trouser'], ['right_sleeve', 'left_sleeve'])
    f.lay(['right_toe', 'left_toe'], COPPER)
    f.paint()
    f.over(_riveted(f), ['helmet$', 'crown'])
    f.over(_canvas(f), ['coat$', 'right_trouser', 'left_trouser', 'right_sleeve', 'left_sleeve'])
    _window(f, 'window', 'front', 7, 7); _window(f, 'window_left', 'left', 6, 6)
    for face in ('front', 'back', 'left', 'right'):
        _, _, fw, fh = f.faces('collar')[face]
        for x in range(1, fw, 3):
            f.put('collar', face, x, 1, rgb('fff2c4')); f.put('collar', face, x, 2, rgb('4a2e10'))
    f.stamp('weight', 'front', 0, 1, 'a.aa\n....\naa.a', {'a': 0.16})
    f.over(lambda t: rgb('d8b25a') if t.face == 'front' and t.fx in (4, 5) and t.fy < 3 else -0.06 if t.fy == 1 and t.face != 'top' else None, ['belt'])
    f.over(lambda t: rgb('bb9038') if t.fy == 1 and t.face not in ('top', 'bottom') else -0.10 if t.fy == t.fh - 1 and t.face not in ('top', 'bottom') else None, ['right_boot', 'left_boot'])
    f.save('models/armor/deep_suit.png')


# ------------------------------------------------------------------ the ferrywoman
@skin
def ferrywoman():
    f = Form.read(J % 'Ferrywoman')
    coat = Stuff(('5a3408', '8a5610', 'ba801c', 'e0ab34', 'f6cf5e', 'fdeb9e'), n=12, round=0.55, contrast=0.9, grain=(4.0, 0.06), rise=0.10, shade=0.36, lift=0.02)
    face_ = Stuff(('6e3e30', '98604a', 'c08a6c', 'dcae8e', 'f0ceb0', 'fbe6d0'), n=11, round=0.6, contrast=0.8, grain=(3.0, 0.04), rise=0.05, shade=0.30, lift=0.06)
    hair = Stuff(('565a6c', '7c8294', 'a4abb8', 'c8ced6', 'e8ecf0'), n=9, round=0.5, contrast=0.8, grain=(2.0, 0.05), rise=0.05, shade=0.30, lift=0.02)
    boot = Stuff(('101c1c', '1c3030', '2e4a46', '46685e', '688c7c'), n=9, round=0.55, contrast=1.0, grain=(3.0, 0.04), rise=0.0, shade=0.30, rim=0.05)
    f.lay(['body$', 'cape', 'knees', 'hem', 'right_arm$', 'left_arm$', 'right_fore$', 'left_fore$', 'hat', 'brim'], coat)
    f.lay(['head$', 'nose', 'right_hand', 'left_hand'], face_); f.lay(['hair', 'plait'], hair); f.lay('neckerchief', Stuff(('0e2c48', '1a4a6c', '2e7090', '58a0b4', '9cd0d2'), n=9, round=0.4, grain=(2.0, 0.06), rise=0.0, shade=0.3))
    f.lay(['right_shin$', 'left_shin$', 'right_toe', 'left_toe'], boot)
    f.lay(['right_needle', 'left_needle'], Stuff(('6a7484', 'a2acba', 'd6dde4', 'ffffff'), n=7, round=0.6, grain=None, rise=0.0, shade=0.0, lift=0.1))
    f.lay(r'hammer$', LEATHER); f.lay(r'hammer\.1', LEAD)
    f.lay('net', Stuff(('8a9a9a', 'b8c6c2', 'e2ece6'), n=5, round=0.0, contrast=0.2, grain=None, rise=0.0, shade=0.0, solid=False))
    f.lay('ball', Stuff(('4a6470', '7a98a0', 'aec6c6', 'dcece6'), n=8, round=0.9, contrast=1.1, grain=None, rise=0.0, shade=0.2))
    f.paint()

    # ---- her face: eyes nearly shut in their folds, cheeks, a small shut mouth; a round pair of glasses
    skin_ = tones('6e3e30', '98604a', 'c08a6c', 'dcae8e', 'f0ceb0', 'fbe6d0', n=11)
    f.stamp('head', 'front', 0, 0, """
hHhhHhHh
hhHHhhHh
.bbb.bb.
eeE..Eee
.s....s.
rr....rr
.r.ff.r.
..mmmm..
""", {'h': rgb('a4abb8'), 'H': rgb('ced4dc'), 'b': rgb('d8dde4'), 'e': rgb('4a3038'), 'E': rgb('7a5048'), 's': 0.05, 'r': rgb('e39a86'), 'f': -0.05, 'm': rgb('a85450')})
    f.put('head', 'front', 2, 7, rgb('c47a6c')); f.put('head', 'front', 5, 7, rgb('c47a6c')); f.put('head', 'front', 0, 3, rgb('c08a6c')); f.put('head', 'front', 7, 3, rgb('c08a6c'))
    f.over(lambda t: blend(f.px[t.u, t.v], rgb('e08a76'), 0.4) if t.face in ('left', 'right') and t.fy == 5 and t.fx == (0 if t.face == 'left' else t.fw - 1) else None, 'head$')
    f.stamp('nose', 'front', 0, 0, '..\n..\naa', {'a': rgb('d89482')})

    # ---- the coat: a storm flap down the front with wooden toggles, seams, the wet shine on its folds; the hat stitched round and round
    def oil(t):
        if t.part == 'body' and t.face == 'front':
            x = t.fx - 4
            if x == 2:
                return -0.16
            if x == 1 and t.fy in (5, 9):
                return rgb('4a2c18')
            if x == 0 and t.fy in (5, 9):
                return rgb('7a5030')
        if t.part == 'cape' and t.face not in ('top', 'bottom'):
            return -0.16 if t.fy == t.fh - 1 else 0.10 if t.fx % 5 == 1 and t.fy > 0 else -0.05 if t.fx % 5 == 3 else None
        if t.part.startswith('brim') and t.face in ('top', 'bottom'):
            r = int(max(abs(t.lx), abs(t.lz)))
            return -0.22 if t.face == 'bottom' else (-0.05 if r % 2 else 0.03)
        if t.part == 'hat' and t.face not in ('top', 'bottom'):
            return rgb('8a5610') if t.fy == t.fh - 1 else -0.10 if t.fx % 4 == 0 else None
        if t.part == 'hat' and t.face == 'top':
            return -0.10 if t.fx == 4 or t.fy == 4 else None
        if t.part in ('right_fore', 'left_fore') and t.fz if False else False:
            return None
        if t.part in ('right_fore', 'left_fore') and t.lz < -5.0:
            return -0.14                                                       # a cuff buttoned tight
        if t.part in ('knees',) and t.face == 'top':
            return -0.08 if t.fx in (5,) else 0.05 if t.fx in (2, 8) else None
        if t.part == 'hem' and t.face == 'front' and t.fy == t.fh - 1:
            return -0.16
    f.over(oil, ['body$', 'cape', 'knees', 'hem', 'right_arm$', 'left_arm$', 'right_fore$', 'left_fore$', 'hat', 'brim'])
    f.over(lambda t: (-0.12 if (t.fx + t.fy) % 2 == 0 else 0.07) if t.face not in ('top', 'bottom') else None, ['plait'])
    f.over(lambda t: rgb('c0484a') if t.fy == t.fh - 1 and t.face not in ('top', 'bottom') else None, ['plait_end'])
    f.over(lambda t: -0.10 if t.fx % 3 == 0 and t.face != 'top' else None, ['hair'])
    f.over(lambda t: (240, 236, 214, 255) if (t.fx + t.fy) % 3 == 0 and t.face not in ('bottom',) else None, ['neckerchief'])
    f.over(lambda t: 0.16 if t.face in ('front', 'left', 'right') and t.fx == 1 and 0 < t.fy < 5 else -0.14 if t.fy == t.fh - 1 and t.face not in ('top', 'bottom') else None, ['right_shin$', 'left_shin$'])

    # ---- the net: a mesh of diamonds, and in it, knotted in with the cord, the letters of other people's names, some of them alight
    names = 'ANNA LEV MIRA OLE IDA TOM VERA'.replace(' ', '')
    small = {'A': '.#.###.#', }
    cord, knot, lit_ = rgb('5f7f86'), rgb('9db8b4'), (rgb('e8b85a'), rgb('6cc8bc'), rgb('e09070'))

    def mesh(t):
        x, y = t.fx, t.fy
        if t.part == 'net_floor':
            # it lies in a heap: its edge uneven
            dx, dy = (x - (t.fw - 1) / 2) / (t.fw / 2), (y - (t.fh - 1) / 2) / (t.fh / 2)
            if math.hypot(dx, dy) > 0.98 - 0.22 * _smooth(x, y, 7, 3):
                return 'clear'
        a, b = (x + y) % 8, (x - y) % 8
        k = ((x + y) // 8 * 7 + (x - y + 80) // 8 * 13) % 9
        if a == 0 and b == 0:
            return knot
        if a == 0 or b == 0:
            return cord if (x + y * 3) % 7 else moved(cord, -0.12)
        # in some of the eyes a letter hangs: two or three texels of light
        if k in (1, 5, 6) and (a, b) in ((3, 3), (5, 5), (3, 5), (4, 2)):
            return lit_[k % 3]
        return 'clear'
    f.over(mesh, ['net'])
    glow = Skin(f.w, f.h); glow.boxes = f.boxes
    glow.glow_where(f, lambda c: tuple(c) in [tuple(v) for v in lit_])
    f.over(lambda t: 0.12 if (t.fx + t.fy * 2) % 4 == 0 else -0.10 if (t.fx + t.fy * 2) % 4 == 2 else None, ['ball'])
    f.save('entity/deep/ferrywoman.png')


@skin
def bundle():
    f = Form.read(J % 'Bundle')
    wool = Stuff(('1c2640', '2e3d60', '475a82', '667ca2', '8ea2c0', 'bccada'), n=11, round=0.65, contrast=0.95, grain=(3.0, 0.07), rise=0.10, shade=0.40, lift=0.02)
    f.lay(['sack', 'top', 'knot', 'sleeve'], wool); f.lay('paper', Stuff(('9a8058', 'c8ae80', 'ecd8b0', 'fdf4da'), n=7, round=0.1, contrast=0.5, grain=(3.0, 0.05), rise=0.0, shade=0.2, lift=0.08))
    f.lay('neck', Stuff(('16503c', '2a7c58', '58b080', 'b4e8bc'), n=7, round=0.6, grain=None, rise=0.0, shade=0.2))
    f.paint()

    def folds(t):
        if t.part in ('sack', 'top') and t.face not in ('top', 'bottom'):
            # drawn up to the knot: creases that lean in as they climb
            k = (t.fx + (t.fh - t.fy) * (1 if t.fx < t.fw / 2 else -1) * 0.4) % 4
            return -0.13 if k < 1 else 0.07 if k < 2 else None
        if t.part.startswith('sleeve') and t.lx * (1 if t.lx > 0 else -1) > 5.6:
            return rgb('d8b25a')
        if t.part == 'sack' and t.face == 'front' and t.fy in (2, 4) and t.fx == 6:
            return rgb('e8c878')
    f.over(folds, ['sack', 'top', 'knot', 'sleeve'])
    f.over(lambda t: -0.25 if t.face in ('front', 'back') and t.fy in (1, 3) and 0 < t.fx < 5 else None, ['paper'])
    f.save('entity/deep/bundle.png')


# ------------------------------------------------------------------ the fallen whale
def _plant(f, part, face, draw_):
    """Paints one side of a sheet of growth: draw_(x, y, w, h) gives a colour or None for nothing."""
    fx, fy, fw, fh = f.faces(part)[face]
    for y in range(fh):
        for x in range(fw):
            f.px[fx + x, fy + y] = draw_(x, y, fw, fh) or (0, 0, 0, 0)


def _tuft(ramp, seed, tall, tips=None):
    """Blades that rise from the foot of a sheet and lean apart: {(x, y): colour} for a sheet w wide and h high."""
    def make(w, h):
        got = {}
        n = max(4, w // 2)
        for i in range(n):
            x0 = 1.0 + (w - 3) * (i + 0.5) / n + (_hash(i, 1, seed) - 0.5) * 1.6
            hi = int(h * (tall * (0.62 + 0.38 * _hash(i, 2, seed))) * (1.0 - 0.25 * abs(x0 - w / 2) / (w / 2)))
            lean = (x0 - w / 2) / (w / 2) * 2.6 + (_hash(i, 3, seed) - 0.5) * 2.0
            for k in range(hi):
                t = k / max(1, hi - 1)
                x = int(round(x0 + lean * t * t)); y = h - 1 - k
                wide = 2 if t < 0.55 else 1
                for j in range(wide):
                    if 0 <= x + j < w:
                        got[x + j, y] = ramp[max(0, min(len(ramp) - 1, int(1.5 + t * (len(ramp) - 3) + (0.8 if j == 0 else -0.7) + 0.5)))]
            if tips and hi > h * 0.4:
                x, y = int(round(x0 + lean)), h - hi
                for dx, dy, c in ((0, 0, 0), (0, 1, 2)) if i % 3 else ((0, 0, 0), (-1, 1, 1), (1, 1, 1), (0, 1, 2), (0, 2, 2)):
                    if 0 <= x + dx < w and 0 <= y + dy < h:
                        got[x + dx, y + dy] = tips[c]
        return got
    return make


@skin
def fallen_whale():
    f = Form.read(J % 'FallenWhale')
    glow = Skin(f.w, f.h); glow.boxes = f.boxes
    bone = Stuff(('4e5266', '727890', '99a0b2', 'bfc4cc', 'dcddd8', 'f1eee0', 'fffdf2'), n=13, round=0.6, contrast=0.95, grain=(5.0, 0.09), rise=0.16, shade=0.42, lift=0.05)
    moss = Stuff(('0f3a40', '1a555a', '2a7672', '44998a', '6fbfa2', 'a4dcb8'), n=10, round=0.3, contrast=0.8, grain=(2.4, 0.16), rise=0.0, shade=0.30, lift=0.02, solid=False)
    bones = [n for n in f.geo if n.split('.')[0].rstrip('0123456789') in ('bone', 'skull', 'snout', 'left_cheek', 'right_cheek', 'left_jaw', 'right_jaw', 'left_blade', 'right_blade', 'left_arm', 'right_arm', 'left_finger', 'right_finger',
             'left_fluke', 'right_fluke') or '_rib' in n]
    f.lay([n.replace('.', r'\.') + '$' for n in bones], bone)
    f.lay(['moss'], moss)
    flat = Stuff(('2a7672', '44998a'), n=3, round=0.0, grain=None, rise=0.0, shade=0.0, solid=False)
    f.lay(['weed', 'sprig', 'bloom'], flat); f.lay('tuft', flat)
    for i in range(5):
        f.lay('tuft%d$' % i, moss)
    f.paint()

    # ---- the bones: pores and long cracks, green where they lie in the silt, moss that has crept down from above
    green, dark = rgb('5c9a88'), rgb('3a4056')
    creep = tones('1a555a', '2a7672', '44998a', '6fbfa2', n=6)

    def old(t):
        p = np.array([[t.x, t.y, t.z]])
        a, b = noise3(p, 7.0, 21)[0], noise3(p, 2.6, 22)[0]
        if t.ny < -0.4 and t.y < 6 and a > 0.62 and b > 0.45:
            c = creep[max(0, min(5, int((a - 0.62) * 10 + b * 3)))]
            return c
        if t.y > 15 and a + (t.y - 15) * 0.05 > 0.95:
            return blend(f.px[t.u, t.v], green, 0.40)
        if b > 0.87:
            return -0.055
        # a crack that runs along the bone
        k = noise3(np.array([[t.x * 0.35, t.y, t.z * 0.35]]), 3.0, 31)[0]
        if abs(k - 0.5) < 0.011 and b < 0.5:
            return blend(f.px[t.u, t.v], dark, 0.30)
    f.over(old, bones)

    # ---- the skull: deep sockets, the seams of its plates, nostrils on the crest
    socket = [rgb('0a1020'), rgb('141c34'), rgb('26304c')]
    ember, star = rgb('ffcf7a'), rgb('fff2c4')
    for part, face in (('skull', 'left'), ('skull', 'right')):
        fx, fy, fw, fh = f.faces(part)[face]
        cx, cy = (6.5, 7.0) if face == 'left' else (fw - 7.5, 7.0)
        for y in range(fh):
            for x in range(fw):
                r = math.hypot((x - cx) / 4.6, (y - cy) / 3.6)
                if r < 1.0:
                    f.px[fx + x, fy + y] = socket[0 if r < 0.62 else 1 if y < cy else 2]
                elif r < 1.3:
                    f.px[fx + x, fy + y] = moved(f.px[fx + x, fy + y], -0.10 if y < cy else 0.10)
        # an ember still there at the bottom of it
        for dx, dy, c in ((0, 0, star), (1, 0, ember), (0, 1, ember), (1, 1, rgb('c8803a'))):
            glow.px[int(fx + cx + dx), int(fy + cy + dy)] = c
            f.px[int(fx + cx + dx), int(fy + cy + dy)] = c
    if 'skull.2' in f.geo:
        fx, fy, fw, fh = f.faces('skull.2')['top']
        for y in range(2, min(fh - 1, 7)):
            for x in (fw // 2 - 2, fw // 2 + 1):
                f.px[fx + x, fy + y] = socket[1 if 2 < y < 6 else 2]
    f.over(lambda t: -0.14 if t.face == 'top' and abs(t.x) < 0.9 or t.face in ('left', 'right') and t.fy == t.fh - 2 and t.fx % 3 else None, ['snout', 'snout.1'])
    f.over(lambda t: 0.08 if t.face == 'top' and t.fx in (0, t.fw - 1) else None, ['left_jaw', 'right_jaw'])

    # ---- the freckles of stars it had in its hide have gone into its bones: one sees them when it sings
    def starry(t):
        if t.y > 10 or t.face == 'bottom':
            return None
        h = _hash(int(math.floor(t.x)) + 300, int(math.floor(t.y)) * 97 + int(math.floor(t.z)) + 900, 17)
        if h < 0.009:
            glow.set(t.u, t.v, rgb('dfe8ff') if h < 0.003 else rgb('6f98d8'))
    f.over(starry, bones)

    # ---- the garden
    def ragged(t):
        if t.part.startswith('moss') and t.face not in ('top', 'bottom') and t.fy == t.fh - 1 and _hash(int(t.x + t.z * 3), 1, 6) > 0.5:
            return 'clear'
        if t.face == 'top':
            h = _hash(int(t.x + 50), int(t.z + 200), 12)
            return rgb('d8f0c0') if h > 0.985 else 0.10 if h > 0.9 else None
    f.over(ragged, [n for n in f.geo if n.startswith('moss')] + ['tuft%d' % i for i in range(5)])
    leaf = tones('0f3a40', '1a5a5c', '2a7f76', '46a48c', '78caa4', 'b4e8bc', n=9)
    tips = [rgb('fff0b8'), rgb('f6d288'), rgb('d89a50')]
    blue = [rgb('f4fbff'), rgb('b8dcff'), rgb('7aa8f0')]
    for n in [k for k in f.geo if k.startswith(('tuft', 'sprig', 'bloom')) and min(f.geo[k].size) == 0]:
        i = int(''.join(c for c in n.split('.')[0] if c.isdigit()))
        base = n.split('.')[0].rstrip('0123456789')
        faces = ('front', 'back') if f.geo[n].size[2] == 0 else ('left', 'right')
        made = None
        for face in faces:
            fw, fh = f.faces(n)[face][2:]
            made = made or _tuft(leaf, 40 + i * 7 + (3 if '.' in n else 0), 0.98 if base == 'tuft' else 0.75, tips if base == 'tuft' else blue if base == 'bloom' else None)(fw, fh)
            _plant(f, n, face, lambda x, y, w, h: made.get((x if face in ('front', 'left') else w - 1 - x, y)))
            if base != 'sprig':
                fx, fy, _, _ = f.faces(n)[face]
                for (x, y), c in made.items():
                    if c in (tips if base == 'tuft' else blue):
                        glow.px[fx + (x if face in ('front', 'left') else fw - 1 - x), fy + y] = tuple(int(q * 0.62) for q in c[:3]) + (255,)
    kelp = tones('0c2f33', '12464a', '1c605c', '2c7c6a', '4a9a76', '7dba86', n=8)
    for n in [k for k in f.geo if k.startswith('weed')]:
        i = int(n[4:])

        def hang(x, y, w, h, i=i):
            c = 2.5 + math.sin(y * 0.55 + i) * 1.1
            d = x - c
            leafy = 1.6 if y % 5 in (1, 2) else 0.8
            if y > h - 3:
                leafy = 0.6
            if abs(d) <= leafy:
                return kelp[max(0, min(7, int(4.4 - d * 1.6 - y * 0.10)))]
        _plant(f, n, 'front', hang); _plant(f, n, 'back', lambda x, y, w, h: hang(w - 1 - x, y, w, h))
    f.save('entity/deep/fallen_whale.png'); glow.save('entity/deep/fallen_whale_glow.png')


# ------------------------------------------------------------------ the diving bell
def _each(f, base):
    """The eight sides are one picture: of parts called limb<n>_base the first is painted."""
    got = sorted(n for n in f.geo if n.startswith('limb') and n.split('.')[0].split('_', 1)[-1] == base)
    d = got[0].split('_')[0]
    return [n for n in got if n.split('_')[0] == d]


@skin
def bell():
    f = Form.read(J % 'Bell')
    glow = Skin(f.w, f.h); glow.boxes = f.boxes
    f.ground = (-52.0, 28.0)
    hull = Stuff(('2a1512', '4c2419', '743b26', '9c5a38', 'bd7f55', 'd8a77c', 'f0d0ac'), n=13, round=0.10, contrast=0.85, grain=(6.0, 0.07), rise=0.14, shade=0.36, lift=0.0)
    brass = Stuff(('2e1d0c', '513710', '7a5a22', 'a37f36', 'c6a354', 'e4c981', 'f9eabc'), n=13, round=0.12, contrast=0.85, grain=(5.0, 0.05), rise=0.12, shade=0.36, lift=0.02)
    iron = Stuff(('10151f', '1e2733', '313e4c', '485867', '637584', '8595a1', 'aab8c0'), n=11, round=0.12, contrast=0.85, grain=(4.0, 0.06), rise=0.06, shade=0.32, lift=0.0)
    wood = Stuff(('1e0f0c', '361b14', '54301f', '74472c', '94623d', 'b48354'), n=11, round=0.08, contrast=0.7, grain=(4.0, 0.05), rise=0.04, shade=0.30, lift=0.08)
    velvet = Stuff(('2a0a1c', '4a1230', '741e42', '9c3450', 'c25a68', 'e08c8c'), n=11, round=0.35, contrast=0.7, grain=(2.0, 0.04), rise=0.0, shade=0.18, lift=0.10)
    lamp = Stuff(('c87a2e', 'f0b050', 'ffdc92', 'fff4d0', 'ffffff'), n=8, round=0.7, contrast=0.4, grain=None, rise=0.0, shade=0.0, lift=0.24, solid=False)
    pane = Stuff(('6aa8b8', '9ad0d4', 'd0f0ec'), n=5, round=0.0, contrast=0.3, grain=None, rise=0.0, shade=0.0, alpha=40, solid=False)
    E = lambda *names: [m for n in names for m in _each(f, n)]
    made = {}
    for stuff, names in ((iron, E('rim', 'skirt', 'weight', 'rib', 'ribbed', 'floor', 'ring', 'finger', 'guard', 'shoe')), (hull, E('wall', 'dome', 'domed', 'crown')),
                         (brass, E('sill', 'corner', 'cornes', 'head', 'cornice', 'post', 'band', 'strap', 'collar', 'dial', 'blade')), (wood, E('seat', 'locker', 'shelf')), (velvet, E('cushion')),
                         (lamp, E('bulb')), (pane, E('glass')), (brass.but(lift=-0.10, contrast=0.7), E('pipe')),
                         (iron, ['gun', 'gun.3', 'sonar', 'sonar.1']), (brass, ['gun.1', 'gun.2', 'gun.4', 'dish', 'dish.1', 'dish.2']),
                         (iron, ['gland', 'stern', 'shoulder', 'claw', 'tong', 'axle', 'cheek', 'cheek.1', 'axle.1', 'shoulder.1', 'stern.1']),
                         (brass, ['limb0_wheel', 'bracket', 'fork', 'fork.1', 'fork.2', 'lamp', 'lamp.1', 'lamp.2', 'hub', 'hub.1', 'pin', 'valve', 'valve.1', 'left_lever.1']), (iron.but(lift=0.16), ['left_lever']),
                         (wood, ['board', 'board.1']), (lamp, ['lens'])):
        for n in names:
            f.stuff[n] = stuff; made[n] = stuff
    f.paint()
    P = lambda *names: [m for m in made if m.split('.')[0].split('_', 1)[-1] in names and m.startswith('limb')]

    green, pale = rgb('4a8c7c'), rgb('86b8a0')

    def patina(t):
        """What water does to copper: green that runs down from under every ledge."""
        if t.face in ('back', 'bottom'):
            return None
        a = noise3(np.array([[t.x + t.z * 0.6, t.y * 0.22, 0.0]]), 2.6, 5)[0]
        b = noise3(np.array([[t.x, t.y, t.z]]), 5.0, 9)[0]
        k = a * 0.62 + b * 0.5 - t.fy / max(4.0, t.fh) * 0.10
        if k > 0.70:
            return blend(f.px[t.u, t.v], green if k < 0.80 else pale, 0.34 if k < 0.76 else 0.50)
    f.over(patina, P('wall', 'dome', 'domed', 'crown', 'skirt', 'cornice', 'head', 'sill', 'collar'))

    def rivet(x, y, light=0.11):
        o = f.px[x, y]
        f.px[x, y] = moved(o, light); f.px[x, y + 1] = moved(f.px[x, y + 1], -0.09)

    def row(part, face, y, step_, first=1, light=0.11):
        fx, fy, fw, fh = f.faces(part)[face]
        x = first
        while x < fw:
            rivet(fx + x, fy + y, light); x += step_

    for part, face, y, st_, first in (('limb0_skirt', 'front', 1, 4, 1), ('limb0_wall', 'front', 1, 4, 2), ('limb0_wall', 'front', 6, 4, 2), ('limb0_head', 'front', 1, 4, 1), ('limb0_head', 'front', 4, 4, 1),
                                      ('limb0_head', 'back', 1, 4, 1), ('limb0_dome', 'front', 1, 4, 2), ('limb0_domed', 'front', 1, 4, 1), ('limb0_band', 'front', 1, 4, 2), ('limb0_band.1', 'front', 1, 4, 2),
                                      ('limb0_sill', 'back', 0, 5, 2)):
        if y + 1 < f.faces(part)[face][3]:
            row(part, face, y, st_, first)
    for part, face in (('limb0_post', 'front'), ('limb0_post', 'back'), ('limb0_rib', 'front')):
        fx, fy, fw, fh = f.faces(part)[face]
        for y in range(2, fh - 2, 5):
            rivet(fx + (1 if (y // 5) % 2 else fw - 2), fy + y)
    for part in ('limb0_post.1', 'limb0_post.2', 'limb0_ribbed', 'limb0_strap'):
        fx, fy, fw, fh = f.faces(part)['front']
        for x, y in ((0, 0), (fw - 1, 0), (0, fh - 2), (fw - 1, fh - 2)):
            rivet(fx + x, fy + y)

    # the lamps within light what looks inwards
    f.over(lambda t: 0.13 if t.face == 'back' else None, ['limb0_head', 'limb0_sill', 'limb0_post', 'limb0_cornice'])
    # ---- within: boards about the walls, a ceiling painted as a night with stars of gold leaf
    boards = tones('2a1610', '452519', '633a26', '835234', 'a37048', n=8)

    def panel(t):
        if t.face != 'back':
            return None
        k = t.fx % 5
        n = noise3(np.array([[t.fx * 1.0, t.fy * 0.3, 3.0]]), 1.6, 4)[0]
        if t.fy in (0, t.fh - 1):
            return boards[5 if t.fy == 0 else 1]
        return boards[1 if k == 0 else int(3 + n * 3 + (0.6 if k == 1 else 0))]
    f.over(panel, ['limb0_wall'])
    night = tones('0a1030', '101a48', '18285e', '243a78', n=6)
    gold = [rgb('ffe9a8'), rgb('e0b45c'), rgb('94703a')]

    def ceiling(t):
        if t.face != 'bottom' and not (t.part in ('limb0_domed', 'limb0_crown') and t.face == 'back') and not (t.part == 'limb0_dome' and t.face == 'back'):
            return None
        n = noise3(np.array([[t.x, t.y, t.z]]), 5.0, 8)[0]
        return night[int(1 + n * 4)]
    f.over(ceiling, ['limb0_dome', 'limb0_domed', 'limb0_crown'])
    for part, spots in (('limb0_dome', ((3, 5, 1), (9, 6, 0), (15, 4, 1), (18, 6, 0), (6, 3, 0))), ('limb0_domed', ((3, 3, 0), (8, 5, 1), (12, 3, 0), (5, 6, 0))), ('limb0_crown', ((3, 4, 1), (8, 6, 0)))):
        fx, fy, fw, fh = f.faces(part)['bottom']
        for x, y, big in spots:
            if x < fw and y < fh:
                f.px[fx + x, fy + y] = gold[0]
                if big:
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        if 0 <= x + dx < fw and 0 <= y + dy < fh:
                            f.px[fx + x + dx, fy + y + dy] = gold[1]

    # ---- the floor: bars laid across, dark between them
    def grate(t):
        if t.face == 'top':
            if t.fx in (0, t.fw - 1):
                return 0.10
            if t.fy % 4 == 0:
                return 0.10
            return None if t.fx % 3 == 0 else -0.24
        if t.face == 'bottom':
            return -0.10 if (t.fx // 2 + t.fy // 2) % 2 else None
    f.over(grate, 'limb0_floor$')
    # the pipe: seams and rings
    f.over(lambda t: (0.12 if t.fy % 12 == 0 else -0.10 if t.fy % 12 == 1 else -0.06 if t.fx == t.fw - 1 else 0.05 if t.fx == 1 else None) if t.face not in ('top', 'bottom') else None, 'limb0_pipe$')
    f.over(lambda t: (0.12 if t.fy == 0 else None) if t.face not in ('top', 'bottom') else None, P('collar'))

    # ---- seats: a carved front, cushions with buttons and a braid
    f.over(lambda t: (-0.14 if t.fx in (2, t.fw - 3) and 1 < t.fy < t.fh - 1 or t.fy in (2, t.fh - 2) and 2 <= t.fx <= t.fw - 3 else None) if t.face in ('front', 'back') else None, ['limb0_seat.1'])
    f.over(lambda t: ((0.16 if (t.fx + t.fy) % 2 == 0 else -0.02) if t.face != 'top' and t.face != 'bottom' else -0.14 if t.fx % 4 == 2 and t.fy % 4 == 2 else 0.05 if t.fx % 4 == 1 and t.fy % 4 == 1 else None), P('cushion'))
    d = _each(f, 'locker')[0]
    f.over(lambda t: (-0.13 if t.fx in (1, t.fw - 2) or t.fy in (1, t.fh - 2) else 0.05 if t.fx == t.fw // 2 else None) if t.face in ('front', 'back') else None, [d])
    fx, fy, fw, fh = f.faces(d)['back']
    for dx, dy, c in ((6, 3, 'e4c981'), (7, 3, 'c6a354'), (6, 4, 'a37f36'), (7, 4, '7a5a22')):
        f.px[fx + dx, fy + dy] = rgb(c)

    # ---- the dials: what is outside and what is left
    d = _each(f, 'dial')[0]
    fx, fy, fw, fh = f.faces(d)['back']
    face_, ink, red = tones('b8a888', 'd8ccac', 'f0e8d0', n=4), rgb('2a2420'), rgb('c0392b')
    for y in range(fh):
        for x in range(fw):
            r = math.hypot(x - 4.5, y - 4.5)
            if r < 3.7:
                f.px[fx + x, fy + y] = face_[2 if x + y < 9 else 1]
            elif r < 4.7:
                f.px[fx + x, fy + y] = moved(f.px[fx + x, fy + y], 0.10 if x + y < 9 else -0.14)
    for x, y in ((4, 1), (5, 1), (1, 4), (8, 4), (2, 2), (7, 2)):
        f.px[fx + x, fy + y] = ink
    for x, y in ((4, 5), (5, 4), (6, 3)):
        f.px[fx + x, fy + y] = red
    f.px[fx + 4, fy + 5] = ink
    for x in range(1, 9):
        for y in range(1, 9):
            if math.hypot(x - 4.5, y - 4.5) < 3.7:
                glow.px[fx + x, fy + y] = tuple(int(q * 0.34) for q in f.px[fx + x, fy + y][:3]) + (255,)

    # ---- the board of the one who takes it down
    f.over(lambda t: (-0.12 if t.fx % 5 == 0 else None) if t.face in ('front', 'back') else None, ['board'])
    fx, fy, fw, fh = f.faces('board.1')['top']
    for x in (1, 2, 13, 14):
        for y in range(1, 5):
            f.px[fx + x, fy + y] = rgb('140c0c') if x in (1, 14) else rgb('241410')
    for x, y, c in ((7, 1, 'e4c981'), (8, 1, 'c6a354'), (7, 4, '3a6a8a'), (8, 4, 'c0392b')):
        f.px[fx + x, fy + y] = rgb(c)
    f.over(lambda t: 'clear' if t.face in ('top', 'bottom') and (t.fx in (0, 5) and t.fy in (0, 5) or t.fx in (1, 4) and t.fy in (2, 3) or t.fx in (2, 3) and t.fy in (1, 4)) and False else None, ['valve'])
    red_ = tones('4a1014', '7c1e20', 'b23a30', 'dc6a4c', n=6)
    for n in ('left_lever.1',):
        for face in FACES:
            x0, y0, fw, fh = f.faces(n)[face]
            for y in range(fh):
                for x in range(fw):
                    f.px[x0 + x, y0 + y] = red_[max(0, min(5, 4 - y - x + (1 if face == 'top' else 0)))]

    # ---- the wheels over it: grooved where the links run
    f.over(lambda t: -0.18 if t.face not in ('left', 'right') and t.fx in (2, 3) else (0.10 if (t.fx - 2.5) ** 2 + (t.fy - 2.5) ** 2 < 2 else None), ['limb0_wheel'])
    # ---- the lantern: a rim, a cross of wire over the glass, light
    def lens(t):
        r = math.hypot(t.fx - 4.5, t.fy - 4.5)
        if t.face != 'front':
            return 'clear'
        c = lampr[max(0, min(5, int(5.4 - r * 0.75)))]
        if t.fx in (4, 5) and r > 2.4 or t.fy in (4, 5) and r > 2.4:
            c = blend(c, rgb('7a5a22'), 0.45)
        glow.set(t.u, t.v, c)
        return c
    lampr = tones('d88a30', 'f6b850', 'ffdf8c', 'fff6cf', 'ffffff', n=6)
    f.over(lens, ['lens'])
    f.over(lambda t: (0.12 if t.fx in (0, t.fw - 1) or t.fy in (0, t.fh - 1) else None) if t.face in ('front', 'back') else 0.05 if t.fy == 0 else None, ['lamp.1'])
    f.over(lambda t: (-0.16 if t.fx % 3 == 1 and 2 < t.fy < 8 else None) if t.face in ('left', 'right', 'top') else None, ['lamp'])
    def bulb(t):
        c = lampr[max(1, 5 - t.fy)] if t.face not in ('top', 'bottom') else lampr[2]
        glow.set(t.u, t.v, c)
        return c
    f.over(bulb, P('bulb'))
    # light of the bulbs on what is close to them
    f.over(lambda t: (blend(f.px[t.u, t.v], rgb('ffc870'), max(0.0, 0.42 - abs(t.fy - 27) * 0.035)) if t.face not in ('top', 'bottom') and abs(t.fy - 27) < 11 else None), 'limb0_pipe$')
    # ---- blades: bronze, worn bright at the edge
    f.over(lambda t: 0.14 if t.face in ('front', 'back') and (t.fx == 0 or t.fy == 0) else None, P('blade'))
    f.over(lambda t: (0.14 if t.fy == 0 else -0.10 if t.fy == t.fh - 1 else None) if t.face in ('front', 'back') else None, P('ring'))
    f.over(lambda t: 0.16 if t.fy in (0, t.fh - 1) else -0.05, ['tong'])
    # ---- the glass: nearly nothing, two slanting gleams
    def glass(t):
        if t.face not in ('front', 'back'):
            return 'clear'
        k = (t.fx + t.fy) % 29
        if k in (3, 4, 5) or k == 8:
            return rgb('e8fbff')[:3] + (64 if k != 8 else 44,)
        edge = min(t.fx, t.fw - 1 - t.fx, t.fy, t.fh - 1 - t.fy)
        return rgb('8cc8d4')[:3] + (70 if edge == 0 else 34 if edge == 1 else 18,)
    f.over(glass, P('glass'))
    f.save('entity/deep/bell.png'); glow.save('entity/deep/bell_glow.png')


# ------------------------------------------------------------------ letter fish: four of them, cut out of scales
@skin
def letters():
    s = Skin(64, 32)
    kinds = (('4a3a2a', '7d6748', 'b39a6c', 'dcc794', 'f4e8c0', 'fffbe6'), ('123a44', '1f6068', '3c9290', '74c2b2', 'b4e6d2', 'ecfff4'), ('3c1a16', '6f3024', 'a8553a', 'd88a5a', 'f4c08a', 'ffeccc'), ('26304e', '445682', '6f88b2', 'a3b8d6', 'd4e2f2', 'ffffff'))
    for k, ramp in enumerate(kinds):
        c = tones(*ramp, n=9)
        u = k * 16
        for y in range(10):
            for x in range(10):
                # rows of scales, each lit at its upper edge; the back darker than the belly
                sx, sy = (x + (2 if (y // 3) % 2 else 0)) % 4, y % 3
                v = 6.2 + (1.4 if sy == 0 else 0.0 if sy == 1 else -1.4) - (1.3 if sx == 0 else 0) - (0.9 if y < 2 else 0) + (0.6 if y > 7 else 0)
                s.px[u + x, y] = c[max(1, min(8, int(round(v))))]
            for x in range(2):
                s.px[u + 12 + x, y] = c[max(0, min(8, (5 if y < 2 else 2) - x))]
        ink, white = rgb('10131c'), rgb('ffffff')
        for (x, y), q in {(0, 0): white, (1, 0): ink, (0, 1): ink, (1, 1): ink}.items():
            s.px[u + 12 + x, 12 + y] = q
        for (x, y), q in {(0, 0): rgb('ffd0b0'), (1, 0): rgb('e0301e'), (0, 1): rgb('a01414'), (1, 1): ink}.items():
            s.px[u + 14 + x, 12 + y] = q
        # a forked tail with rays in it, and two fins
        for y in range(8):
            for x in range(6):
                far = 5 - x
                on = abs(y - 3.5) <= 0.9 + far * 0.62 and not (far > 3 and abs(y - 3.5) < (far - 3) * 1.1)
                if on:
                    s.px[u + x, 16 + y] = c[max(1, min(8, 6 - (y % 2) * 2 + (1 if far > 3 else 0)))]
        for y in range(3):
            for x in range(4):
                if x >= 2 - y or x == 3:
                    s.px[u + 7 + x, 16 + y] = c[max(1, 6 - (x % 2) * 2 - (y == 2))]
            for x in range(3):
                if x <= 2 - y + 0 or y == 0:
                    s.px[u + 7 + x, 20 + y] = c[max(1, 5 - (x % 2) * 2 + (y == 0))]
    s.save('entity/deep/letters.png')


# ------------------------------------------------------------------ somebody who was not there
@skin
def stranger():
    s = Skin(64, 64)
    coat = tones('0c1014', '161d24', '232e37', '34424c', '4a5a64', '667780', n=11)
    skin_ = tones('8a7a70', 'b0a094', 'cfc2b4', 'e4dacc', 'f2ebe0', n=8)
    hair = tones('0e0c0e', '1c181a', '2e282a', '423a3a', n=7)
    scarf = tones('4a1a1e', '7a2a2a', 'a84a3e', 'c87860', n=7)
    boot = tones('0a0a0c', '16161a', '26262c', '3a3a42', n=7)

    def box(u, v, w, h, d, ramp, shade=lambda f, x, y, fw, fh: 0.0, only=None):
        for f, (x0, y0, fw, fh, base) in {'top': (u + d, v, w, d, 0.80), 'bottom': (u + d + w, v, w, d, 0.10), 'right': (u, v + d, d, h, 0.42), 'front': (u + d, v + d, w, h, 0.60), 'left': (u + d + w, v + d, d, h, 0.46), 'back': (u + 2 * d + w, v + d, w, h, 0.34)}.items():
            if only and f not in only:
                continue
            for y in range(fh):
                for x in range(fw):
                    k = base + (0.10 - 0.20 * y / max(1, fh - 1) if f not in ('top', 'bottom') else 0) + (0.05 if x == 0 and f == 'front' else -0.05 if x == fw - 1 else 0) + shade(f, x, y, fw, fh) + (_hash(x0 + x, y0 + y, 5) - 0.5) * 0.07
                    if k > -1:
                        s.px[x0 + x, y0 + y] = ramp[max(0, min(len(ramp) - 1, int(round(k * (len(ramp) - 1)))))]
    # a face with nothing on it, only what light does to something round
    box(0, 0, 8, 8, 8, skin_, lambda f, x, y, w, h: 0.16 - 0.10 * abs(x - 3.5) / 3.5 - (0.05 if y in (2, 3) and f == 'front' else 0) if f == 'front' else 0.04)
    box(32, 0, 8, 8, 8, hair, lambda f, x, y, w, h: 0.10 if f == 'top' else (0.0 if f == 'front' and y < (2 if 1 < x < 6 else 3) else -9 if f in ('front', 'bottom') else 0.05 if y < 6 else -9))
    # a long coat with its collar up, a scarf in the collar
    seam = lambda f, x, y, w, h: -0.22 if f == 'front' and x == 4 else 0.12 if f == 'front' and x == 2 and y in (4, 7, 10) else 0.0
    box(16, 16, 8, 12, 4, coat, seam)
    box(16, 32, 8, 12, 4, coat, lambda f, x, y, w, h: 0.10 if f in ('front', 'back', 'left', 'right') and y < 2 else -9)
    for x in range(20, 28):
        for y in (20, 21):
            if x in (22, 23, 24, 25):
                s.px[x, y] = scarf[5 - (y - 20) * 2 - (x == 25)]
    s.px[23, 22] = scarf[3]; s.px[24, 22] = scarf[4]; s.px[23, 23] = scarf[2]
    for u, v in ((40, 16), (32, 48)):
        box(u, v, 4, 12, 4, coat, lambda f, x, y, w, h: 0.14 if y == 8 and f not in ('top', 'bottom') else 0.0)
        for f in range(16):
            for y in range(10, 12):
                s.px[u + f, v + 4 + y] = skin_[max(1, 5 - (f // 4 == 3) * 2 - (y == 11))]
    for u, v in ((0, 16), (16, 48)):
        box(u, v, 4, 12, 4, coat, lambda f, x, y, w, h: -0.12)
        for f in range(16):
            for y in range(8, 12):
                s.px[u + f, v + 4 + y] = boot[max(0, 4 - (f // 4 == 3) * 1 - (y == 11) * 2 + (y == 8))]
    # the skirts of the coat over the legs
    for u, v in ((0, 32), (0, 48)):
        box(u, v, 4, 12, 4, coat, lambda f, x, y, w, h: -9 if y > 6 or f in ('top', 'bottom') else 0.02 if y < 6 else -0.12)
    s.save('entity/deep/stranger.png')


exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep2_mobs.py'), encoding='utf-8').read())                    # the fourth and the fifth layer


if __name__ == '__main__':
    want = sys.argv[1:]
    for n, g in SKINS.items():
        if not want or n in want:
            g()
    print('skins of the deep', len(SKINS))
