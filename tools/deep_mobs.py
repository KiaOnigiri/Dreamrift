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
    f.lay('blade', steel); f.lay('bow', Stuff(('3a0f1a', '661c28', '98323a', 'c85650', 'ee8a74', 'ffc4a4'), n=10, round=0.5, contrast=0.9, grain=None, rise=0.0, shade=0.2))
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
        if t.part.startswith('blade'):
            if t.face in ('top', 'bottom'):
                along = t.fy if t.face == 'bottom' else t.fh - 1 - t.fy
                along = t.fh - 1 - (t.fy if t.face == 'top' else t.fh - 1 - t.fy)
                tip = t.z < -13.5
                if tip and t.fx == 0:
                    return 'clear'
                return 0.12 if t.fx == 1 else -0.08
            if t.face == 'front':
                return 0.1
    f.over(blades, ['blade'])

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
            return -0.14 if t.fy % 2 else 0.05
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
    f.save('entity/deep/ferrywoman.png'); glow.save('entity/deep/ferrywoman_glow.png')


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


if __name__ == '__main__':
    want = sys.argv[1:]
    for n, g in SKINS.items():
        if not want or n in want:
            g()
    print('skins of the deep', len(SKINS))
