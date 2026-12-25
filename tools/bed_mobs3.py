"""«Under the bed»: the three who matter most of the later nights, told as in bed_mobs.py: the one on the chair, the hand, and the Bogey himself."""
import math
import numpy as np
from bed_form import *
from bed_form import _hash, _smooth
from bed_mobs2 import ramp_, folds, locks, CREAM, STEELR
from form import Stuff, noise3, moved
from tone import at, blend

# ================================================================== the one on the chair
WOOLR = ramp_('2a070d', '520e18', '801a24', 'ad2c30', 'd04a42', 'e97a62', 'f6b094')
WOOLW = ramp_('4a4248', '7a7072', 'aaa09c', 'd2c9bf', 'eee7da', 'fffcf0')
DENIM = ramp_('0a1020', '14213c', '213658', '345078', '53749c', '86a4c2', 'b8cede')
SHIRT = ramp_('565a70', '868ca0', 'b2b8c6', 'd6dae0', 'eff0ee', 'ffffff')
ROBE = ramp_('100c20', '1f1a3a', '332c58', '4c447a', '6c649c', '9a94c0', 'ccc8e0')
SATIN = ramp_('1a2a30', '2c4a50', '447074', '6a9c98', '9cc6b8', 'd2ecd8')
FELT = ramp_('150c08', '2a1a10', '46301e', '664a30', '8a6a48', 'b2946c', 'd6bf98')
WOOLY = ramp_('3a2206', '6a4210', '9c6a1c', 'c8942e', 'e6bc50', 'f8e08c')
WOOLP = ramp_('1c0c2c', '361a4c', '56306e', '7a4c92', 'a478b4', 'd0aed2')
BELT = ramp_('0c0604', '1e100a', '382014', '583420', '805234', 'b08258')
BRASS = ramp_('2c1a04', '5c3c0c', '946a1c', 'c89c38', 'ecc868', 'fff0b0')
PINEW = ramp_('2a160a', '52301a', '7e5230', 'aa7a4c', 'cea472', 'ecd0a0', 'fdf0cc')
VOID = ramp_('020204', '050509', '0a0a12', '10111c', n=12)


def knit(pitch=6, seed=0):
    """Stitches: rows of small v's, up and down it."""
    def f(t, s):
        side = t.f >= 2
        v = ((t.fx + (t.fy % 2)) % 2) * 0.05 - ((t.fx // 2) % 2) * 0.03 + (noise3(t.p, 7.0, s) - 0.5) * 0.16
        return np.where(side, v, (noise3(t.p, 4.0, s) - 0.5) * 0.14)
    return f


def drape(pitch=16.0, depth=0.12, slant=0.0, blots=0.10):
    """Heavy cloth as long as a house: broad folds that run down it and fade towards where it is held."""
    def f(t, seed):
        p = t.p
        across = np.where((t.f == 2) | (t.f == 4), p[:, 2] * 1.15, p[:, 0])
        w = np.sin((across + noise3(p * np.array([1, 0.25, 1]), 14.0, seed) * 9.0 + p[:, 1] * slant) * 6.283 / pitch)
        return (np.where(w > -0.1, w * 0.55, w * 1.2) * depth + (noise3(p, 9.0, seed + 3) - 0.5) * blots + (noise3(p, 3.0, seed + 4) - 0.5) * 0.06)
    return f


m = Model('sitter', 512, 256)
K = lambda s, n: ({} if s > 0 else {'like': n, 'mirror': True})
Q = lambda s: '' if s > 0 else '_'
SIDES = (('l', 1), ('r', -1))
m.part('hips', None, (0, -80, 0))
# trousers
m.part('trousers', 'hips')
m.box('trousers', 'seat', (-19, -7, -11), (38, 20, 22))
for side, s in SIDES:
    m.part('leg_' + side, 'hips', (10 * s, 8, 0), (0, 0, -3 * s))
    m.box('leg_' + side, 'thigh' + Q(s), (-9, -2, -9), (18, 52, 18), **K(s, 'thigh'))
    m.part('shin_' + side, 'leg_' + side, (0, 48, 0), (4, 0, 2 * s))
    m.box('shin_' + side, 'calf' + Q(s), (-8, 0, -8), (16, 44, 17), **K(s, 'calf'))
    m.box('shin_' + side, 'cuff' + Q(s), (-9, 40, -9), (18, 8, 19), **K(s, 'cuff'))
# the belt, whose end hangs down
m.part('belt', 'hips', (0, -8, 0), (0, 0, 4))
m.box('belt', 'strap', (-20, -3, -12), (40, 6, 24))
m.box('belt', 'buckle', (-6, -5, -14), (12, 10, 2))
m.part('strap_end', 'belt', (8, 0, -13), (-10, 0, -18))
m.box('strap_end', 'tongue', (-2.5, 0, -0.5), (5, 34, 1))
# what holds it all up: a broomstick for a spine, hangers for ribs
m.part('spine', 'hips', (0, -8, 2), (10, 0, 0))
m.box('spine', 'stick', (-1.5, -76, -1.5), (3, 78, 3))
for k, (y, wide) in enumerate(((-66, 19), (-52, 17), (-39, 15), (-27, 13))):
    m.part(f'rib{k}', 'spine', (0, y, 0), (0, (6, -7, 5, -4)[k], (2, -3, 2, -2)[k]))
    for side, s in SIDES:
        m.part(f'rib{k}_{side}', f'rib{k}', (0, 0, 0), (0, 0, 16 * s))
        m.box(f'rib{k}_{side}', f'bar{k}' + Q(s), (0 if s > 0 else -wide, -1.5, -1.5), (wide, 3, 3), **K(s, f'bar{k}'))
        m.part(f'end{k}_{side}', f'rib{k}_{side}', (wide * s, 0, 0), (0, 0, 26 * s))
        m.box(f'end{k}_{side}', f'tip{k}' + Q(s), (0 if s > 0 else -5, -1.5, -1.5), (5, 3, 3), **K(s, f'tip{k}'))
    m.box(f'rib{k}', f'wire{k}', (-0.5, -8, -0.5), (1, 8, 1))
# the hook of the topmost: it is his neck
m.part('hook', 'spine', (0, -72, 0), (-6, 0, 0))
m.box('hook', 'neck', (-1, -16, -1), (2, 16, 2))
m.box('hook', 'bend', (-1, -26, -8), (2, 2, 9))
m.box('hook', 'rise', (-1, -25, -1), (2, 10, 2))
m.box('hook', 'fall', (-1, -25, -9), (2, 8, 2))
m.box('hook', 'lip', (-1, -18, -8), (2, 2, 5))
# the shirt
m.part('shirt', 'spine')
m.box('shirt', 'front', (-17, -70, -11), (34, 72, 20))
m.part('tails', 'shirt', (0, 1, 0), (0, 0, 0))
m.box('tails', 'tail', (-18, 0, -12), (36, 13, 22))
for side, s in SIDES:
    m.part('collar_' + side, 'shirt', (3 * s, -71, -10), (-16, -20 * s, 24 * s))
    m.box('collar_' + side, 'collar' + Q(s), (0 if s > 0 else -13, -3, -2), (13, 11, 2), **K(s, 'collar'))
# the jumper, with its sleeves
m.part('jumper', 'spine')
m.box('jumper', 'trunk', (-20, -73, -13), (40, 58, 25))
m.box('jumper', 'rib', (-19, -17, -12), (38, 7, 23))
for side, s in SIDES:
    m.box('jumper', 'yoke' + Q(s), (6 if s > 0 else -22, -76, -11), (16, 5, 21), **K(s, 'yoke'))
    m.part('arm_' + side, 'spine', (21 * s, -69, 0), (0, 0, -9 * s))
    m.box('arm_' + side, 'sleeve' + Q(s), (-7, -4, -7), (14, 50, 14), **K(s, 'sleeve'))
    m.part('fore_' + side, 'arm_' + side, (0, 44, 0), (-14, 0, 5 * s))
    m.box('fore_' + side, 'lower' + Q(s), (-6, 0, -6), (12, 46, 12), **K(s, 'lower'))
    m.box('fore_' + side, 'wrist' + Q(s), (-7, 40, -7), (14, 9, 14), **K(s, 'wrist'))
    m.part('hand_' + side, 'fore_' + side, (0, 46, 0), (-8, 0, 0))
    m.box('hand_' + side, 'dark' + Q(s), (-5, 0, -5), (10, 4, 10), **K(s, 'dark'))
    for j, (x, z, a, b) in enumerate(((3.4, -3, -12, -14), (-0.4, -4, -16, 0), (-4.0, -3, -12, 14), (0.4, 3.6, 26, 0))):
        m.part(f'claw{j}_{side}', 'hand_' + side, (x * s, 2, z), (a, 0, b * s))
        m.box(f'claw{j}_{side}', f'claw{j}' + Q(s), (-1, 0, -1), (2, 15, 2), **K(s, f'claw{j}'))
        m.part(f'nail{j}_{side}', f'claw{j}_{side}', (0, 14, 0), (-46 if j < 3 else 46, 0, 0))
        m.box(f'nail{j}_{side}', f'nail{j}' + Q(s), (-1, 0, -1), (2, 11, 2), **K(s, f'nail{j}'))
# the dressing gown hangs open over all of it
m.part('robe', 'spine')
m.box('robe', 'back', (-26, -76, 8), (52, 70, 7))
m.part('skirt', 'robe', (0, -8, 9), (3, 0, 0))
m.box('skirt', 'train', (-28, 0, -1), (56, 74, 9))
for side, s in SIDES:
    m.box('robe', 'side' + Q(s), (19 if s > 0 else -29, -76, -15), (10, 70, 25), **K(s, 'side'))
    m.box('robe', 'shoulder' + Q(s), (9 if s > 0 else -31, -81, -16), (22, 9, 31), **K(s, 'shoulder'))
    m.part('flap_' + side, 'robe', (24 * s, -8, -2), (0, 0, -4 * s))
    m.box('flap_' + side, 'flap' + Q(s), (-5, 0, -14), (11, 72, 27), **K(s, 'flap'))
    m.box('robe', 'lapel' + Q(s), (13 if s > 0 else -22, -78, -18), (9, 72, 4), **K(s, 'lapel'))
    m.part('cape_' + side, 'arm_' + side)
    m.box('cape_' + side, 'over' + Q(s), (-9, -7, -9), (18, 40, 18), **K(s, 'over'))
    m.box('cape_' + side, 'turn' + Q(s), (-10, 27, -10), (20, 9, 20), **K(s, 'turn'))
# the scarf goes twice round where a neck would be
m.part('scarf', 'spine', (0, -74, -1), (6, 0, 0))
m.box('scarf', 'wrap', (-17, -10, -14), (34, 12, 29))
m.part('wrap2', 'scarf', (0, -10, 0), (-6, 18, 5))
m.box('wrap2', 'wound', (-14, -8, -12), (28, 9, 25))
for side, s, x, z, long in (('l', 1, 9, -15, 24), ('r', -1, -6, -15, 20)):
    m.part('end0_' + side + 's', 'scarf', (x, -2, z), (-6, 6 * s, -6 * s))
    m.box('end0_' + side + 's', 'fall0' + side, (-6, 0, -1.5), (12, long, 3))
    m.part('end1_' + side + 's', 'end0_' + side + 's', (0, long, 0), (4, 0, 4 * s))
    m.box('end1_' + side + 's', 'fall1' + side, (-6, 0, -1.5), (12, long, 3))
    m.part('end2_' + side + 's', 'end1_' + side + 's', (0, long, 0), (4, 0, 3 * s))
    m.box('end2_' + side + 's', 'fall2' + side, (-6, 0, -1.5), (12, 16, 3))
    m.box('end2_' + side + 's', 'fringe' + side, (-6, 16, 0), (12, 6, 0))
# under the hat there is nobody. But it looks, and it has teeth
m.part('head', 'spine', (0, -89, -4), (-4, 0, 0))
m.box('head', 'void', (-14, -25, -13), (28, 24, 25))
m.box('head', 'throat', (-12.4, -3, -12), (25, 10, 21))
m.box('head', 'teeth_u', (-13, -8, -14), (26, 8, 0))
m.box('head', 'teeth_ul', (13.6, -8, -13.5), (0, 8, 15)); m.box('head', 'teeth_ur', (-13.6, -8, -13.5), (0, 8, 15))
m.part('jaw', 'head', (0, -3, 7), (6, 0, 0))
m.box('jaw', 'chin', (-13, 0, -20), (26, 8, 23))
m.box('jaw', 'teeth_d', (-12.6, -7, -20.4), (25, 8, 0))
m.box('jaw', 'teeth_dl', (12.8, -7, -20), (0, 8, 15)); m.box('jaw', 'teeth_dr', (-12.8, -7, -20), (0, 8, 15))
m.part('hat', 'head', (0, -24, 0), (-5, 0, 7))
m.box('hat', 'brim', (-27, -2, -27), (54, 1, 52))
m.box('hat', 'crown', (-16, -20, -15), (32, 18, 28))
m.box('hat', 'ribbon', (-16, -8, -15), (32, 5, 28), grow=0.6)
m.box('hat', 'peak', (-13, -25, -12), (26, 6, 21))


@m.body
def _(f, g, v):
    cloth_ = lambda ramp, **kw: Stuff(ramp, **{**dict(round=0.45, contrast=0.95, grain=drape(), rise=0.05, shade=0.36, lift=0.0), **kw})
    f.lay('.*', cloth_(ROBE))
    f.lay(['back', 'train', 'side', 'shoulder', 'flap', 'over'], cloth_(ROBE, grain=drape(13.0, 0.13)))
    f.lay(['lapel', 'turn'], cloth_(SATIN, contrast=1.25, round=0.7, grain=(6.0, 0.05)))
    f.lay(['seat', 'thigh', 'calf', 'cuff'], cloth_(DENIM, grain=drape(11.0, 0.10, 0.12, 0.14)))
    f.lay('cuff', cloth_(DENIM, lift=0.20, grain=(4.0, 0.08)))
    f.lay(['trunk', 'sleeve', 'lower', 'yoke', 'rib', 'wrist'], cloth_(WOOLR, grain=knit(), round=0.55))
    f.lay(['front', 'tail$', 'collar'], cloth_(SHIRT, grain=drape(9.0, 0.10)))
    f.lay(['strap', 'tongue'], Stuff(BELT, round=0.3, contrast=0.9, grain=(3.0, 0.06), rise=0.0, shade=0.25, lift=0.06))
    f.lay('buckle', Stuff(BRASS, round=0.5, contrast=1.1, grain=None, rise=0.0, shade=0.2, lift=0.04))
    f.lay(['stick', 'bar', 'tip'], Stuff(PINEW, round=0.4, contrast=1.0, grain=(3.0, 0.08), rise=0.0, shade=0.35, lift=0.02))
    f.lay(['wire', 'neck', 'bend', 'rise', 'fall$', 'lip', 'claw', 'nail'], Stuff(STEELR, round=0.4, contrast=1.15, grain=None, rise=0.0, shade=0.12, lift=0.06, solid=False))
    f.lay(['wrap', 'wound', 'fall0', 'fall1', 'fall2'], cloth_(WOOLY, grain=knit(), round=0.6))
    f.lay('fringe', cloth_(WOOLY, grain=None, solid=False))
    f.lay(['void', 'chin', 'dark', 'throat'], Stuff(VOID, round=0.7, contrast=1.0, grain=None, rise=0.0, shade=0.0, lift=-0.06))
    f.lay('teeth', Stuff(VOID, round=0.0, contrast=0.0, grain=None, rise=0.0, shade=0.0, solid=False))
    f.lay(['brim', 'crown', 'peak'], Stuff(FELT, round=0.5, contrast=1.0, grain=(5.0, 0.12), rise=0.0, shade=0.34, lift=0.02))
    f.lay('ribbon', Stuff(ramp_('08060c', '15121e', '262234', '3e3850', '625a78'), round=0.6, contrast=1.1, grain=(5.0, 0.06), rise=0.0, shade=0.2, lift=0.06))
    f.paint(only=set(f.first))

    # stripes of the jumper: they go round it, and round its sleeves
    def stripes(t):
        if t.face in ('top', 'bottom'):
            return None
        y = t.fy
        band = (y + (0 if t.part == 'trunk' else 5)) % 17
        if t.part in ('rib', 'wrist'):
            c = f.px[t.u, t.v]
            return blend(at(WOOLW, min(1.0, sum(c[:3]) / 560.0 + 0.12)), c, 0.0) if t.fx % 3 else at(WOOLW, max(0.05, sum(c[:3]) / 700.0))
        if band < 6:
            c = f.px[t.u, t.v]
            return at(WOOLW, max(0.05, min(1.0, 0.16 + sum(c[:3]) / 470.0)))
    f.over(stripes, ['trunk', 'sleeve', 'lower', 'rib$', 'wrist'])
    f.over(lambda t: 'clear' if t.face in ('top', 'bottom') and False else None, ['trunk'])

    # the shirt: thin blue lines, a row of buttons
    def shirt(t):
        if t.face in ('top', 'bottom'):
            return None
        if t.part == 'front' and t.face == 'front':
            if abs(t.lx) < 0.6 or abs(t.lx - 3.0) < 0.6:
                return -0.12
            if abs(t.lx - 1.5) < 1.1 and t.fy % 12 in (5, 6):
                return at(SHIRT, 0.95 if t.fy % 12 == 5 else 0.42)
        return blend(f.px[t.u, t.v], rgb('4a74b4'), 0.34) if t.fx % 5 == 2 else None
    f.over(shirt, ['front', 'tail$'])
    f.over(lambda t: -0.14 if t.face == 'front' and (t.fy == t.fh - 2 or t.fx in (1, t.fw - 2)) else None, ['collar'])

    # the trousers: seams of yellow thread, a fly, a pocket behind, a patch on one knee
    def jeans(t):
        thread_ = at(WOOLY, 0.62)
        if t.part in ('thigh', 'calf') and t.face == 'left' and t.fx in (t.fw // 2, t.fw // 2 + 2) and t.fy % 3:
            return blend(f.px[t.u, t.v], thread_, 0.7)
        if t.part == 'thigh' and t.face == 'front':
            q = max(abs(t.fx - 8.5) / 6.0, abs(t.fy - 41) / 7.0)
            if q <= 1.0:
                # (worn through, and mended with something of another colour)
                if q > 0.80:
                    return thread_ if (t.fx + t.fy) % 2 else None
                return at(WOOLP, 0.42 + 0.14 * ((t.fx // 2 + t.fy // 2) % 2))
            if 26 < t.fy < 34:
                return 0.06
        if t.part == 'seat':
            if t.face == 'front':
                if abs(t.lx) < 0.6 and t.fy > 3:
                    return -0.16
                if abs(t.lx - 3 - t.fy * 0.12) < 0.6 and t.fy > 4:
                    return blend(f.px[t.u, t.v], thread_, 0.6) if t.fy % 3 else None
                if abs(abs(t.lx) - 12) + t.fy * 0.8 < 6.5 and abs(abs(t.lx) - 12) + t.fy * 0.8 > 5.5:
                    return blend(f.px[t.u, t.v], thread_, 0.6)
            if t.face == 'back' and 3 < abs(t.lx) < 15 and 5 < t.fy < 18:
                edge = abs(abs(t.lx) - 9) > 4.8 or t.fy in (6, 17)
                return blend(f.px[t.u, t.v], thread_, 0.6) if edge and (t.fx + t.fy) % 3 else 0.05
    f.over(jeans, ['thigh$', 'calf$', 'seat'])
    f.over(lambda t: tuple(at(VOID, 0.3)) if t.face == 'bottom' and 1 < t.fx < t.fw - 2 and 1 < t.fy < t.fh - 2 else -0.10 if t.fy == 0 and t.face not in ('top', 'bottom') else None, ['cuff$'])
    f.over(lambda t: tuple(at(VOID, 0.2)) if t.face == 'bottom' and 1 < t.fx < t.fw - 2 and 1 < t.fy < t.fh - 2 else None, ['wrist$', 'turn$', 'over$', 'tail$', 'rib$'])

    def buckle(t):
        if t.face in ('front', 'back') and 1 < t.fx < t.fw - 2 and 1 < t.fy < t.fh - 2:
            return at(STEELR, 0.8) if t.fy in (4, 5) and t.fx > 4 else at(BELT, 0.35)
    f.over(buckle, ['buckle'])
    f.over(lambda t: at(BELT, 0.05) if t.face in ('front', 'back') and t.fx in (2,) and t.fy % 6 == 3 and t.fy > 6 else None, ['tongue'])

    # the gown: a check as wide as a hand, a hem; and inside it is quite dark
    def gown(t):
        c = f.px[t.u, t.v]
        inner = t.part in ('back', 'train') and t.face == 'front' or t.part == 'side' and t.face == 'right' or t.part == 'flap' and t.face == 'right' or t.part in ('side', 'flap') and t.face == 'top'
        if inner:
            return blend(c, at(VOID, 0.6), 0.82)
        if t.face == 'bottom':
            return at(VOID, 0.4)
        if t.face == 'top':
            return None
        a, b = t.fx % 15, (t.fy + (6 if t.part in ('train', 'flap') else 0)) % 15
        if a in (0, 1) and b in (0, 1):
            return blend(c, at(SATIN, 0.75), 0.55)
        if a in (0, 1) or b in (0, 1):
            return blend(c, at(SATIN, 0.55), 0.30)
        if t.part in ('train', 'flap') and t.fy > t.fh - 5:
            return blend(c, at(SATIN, 0.45), 0.5) if t.fy < t.fh - 1 else -0.10
    f.over(gown, ['back', 'train', 'side$', 'flap$', 'over$', 'shoulder$'])
    f.over(lambda t: 0.10 if t.face == 'front' and t.fx in (1, 2) else -0.08 if t.face == 'front' and (t.fy + t.fx) % 9 == 0 else None, ['lapel$'])

    def scarf(t):
        if t.face in ('top', 'bottom') and t.part in ('wrap', 'wound'):
            return blend(f.px[t.u, t.v], at(VOID, 0.6), 0.75) if t.face == 'top' and max(abs(t.lx) / 12.0, abs(t.lz) / 10.0) < 1 else None
        k = t.fx if t.part in ('wrap', 'wound') else t.fy + (0 if '0' in t.part else 7 if '1' in t.part else 3)
        if k % 14 < 6:
            c = f.px[t.u, t.v]
            return at(WOOLP, max(0.05, min(1.0, sum(c[:3]) / 560.0 + 0.06)))
    f.over(scarf, ['wrap', 'wound', 'fall0', 'fall1', 'fall2'])
    f.over(lambda t: 'clear' if t.face not in ('front', 'back') or t.fx % 2 or t.fy > 4 + _hash(t.fx, 1, 77) * 2 else at(WOOLP if (t.fx // 2) % 2 else WOOLY, 0.6), ['fringe'])

    # the hat: its brim is no square, and it has been sat on
    def hat(t):
        if t.part == 'brim':
            q = math.hypot(t.lx / 27.0, (t.lz + 1.0) / 26.0)
            if q > 1.0 + 0.012 * math.sin(math.atan2(t.lz, t.lx) * 7.0) and t.face in ('top', 'bottom'):
                return 'clear'
            if t.face not in ('top', 'bottom'):
                return 'clear' if q > 1.0 else None
            if t.face == 'bottom':
                return blend(f.px[t.u, t.v], at(VOID, 0.6), 0.70)
            return 0.10 if q > 0.93 else -0.03 if q > 0.88 else None
        if t.part == 'peak' and t.face == 'top':
            return -0.20 if abs(t.lx) < 3.0 and t.lz < 6 else 0.03
    f.over(hat, ['brim', 'peak'])
    f.over(lambda t: at(BRASS, 0.8) if t.face == 'left' and t.fx in (12, 13) and t.fy in (1, 2, 3) else None, ['ribbon'])

    # teeth: long and thin, like those of a comb, dark at the root and pale at the end, and none of them quite like its neighbour
    BONE = ramp_('08080c', '1c1a20', '3c3736', '6c6458', 'a49a82', 'd8cfb4', 'fbf6e4', n=26)

    def teeth(t):
        up = '_u' in t.part
        shown = (('front', 'back') if t.part in ('teeth_u', 'teeth_d') else ('left', 'right'))
        if t.face not in shown:
            return 'clear'
        k = t.fx if t.face in ('front', 'left') else t.fw - 1 - t.fx
        i, at_ = divmod(k + (0 if up else 1), 3)
        y = t.fy if up else t.fh - 1 - t.fy                                    # from the root
        long = 4.6 + 3.2 * _hash(i, 3 if up else 5, 811) + (1.2 if i % 4 == 1 else 0.0)
        wide = 3 if y < long * 0.45 else 2 if y < long * 0.8 else 1
        if y >= min(t.fh, long) or at_ >= wide:
            return 'clear'
        return at(BONE, min(1.0, 0.10 + 0.95 * y / long - (0.12 if at_ == wide - 1 and wide > 1 else 0.0)))
    f.over(teeth, ['teeth_u$', 'teeth_ul', 'teeth_ur', 'teeth_d$', 'teeth_dl', 'teeth_dr'])

    # and the eyes: two lamps far in, one a little larger than the other
    g.boxes = dict(f.boxes)
    LAMP = ramp_('140a02', '4a2806', '9a5c10', 'e4a02c', 'ffd878', 'fffbe0', n=24)

    def eyes(t):
        if t.face != 'front':
            return None
        for x, y, r in ((-6.6, 9.4, 3.9), (6.0, 9.0, 3.3)):
            d = math.hypot(t.lx - x, (t.fy + 0.5 - y) * 1.12)
            if d < r + 1.6:
                k = max(0.0, 1.0 - d / (r + 1.6))
                pupil = abs(t.lx - x) < 0.6 and abs(t.fy + 0.5 - y) < r * 0.62
                c = at(LAMP, 0.10 if pupil else min(1.0, 0.18 + 1.25 * k))
                g.px[t.u, t.v] = c[:3] + (255,)
                return c
    f.over(eyes, ['void'])


SCALE['sitter'] = 2
POSES['sitter'] = [{'arm_l': {'rot': (-24, 0, 0)}, 'arm_r': {'rot': (10, 0, 0)}, 'jaw': {'rot': (20, 0, 0)}, 'leg_l': {'rot': (-16, 0, 0)}, 'shin_l': {'rot': (14, 0, 0)}, 'leg_r': {'rot': (12, 0, 0)}},
                   {'robe': {'show': False}, 'cape_l': {'show': False}, 'cape_r': {'show': False}, 'jumper': {'show': False}, 'shirt': {'show': False}, 'arm_l': {'show': False}, 'arm_r': {'show': False}, 'scarf': {'show': False}, 'head': {'show': False}}]


# ================================================================== the hand: a lost glove, and an arm in it that is not anybody's
GLOVE = ramp_('1a1c22', '30343c', '4c525c', '6e7680', '969ea4', 'c0c6c8', 'e6eae8')
MITT = ramp_('3c0e18', '6c1c28', '9a3038', 'c24c4a', 'de7466', 'f2a48c')
PELT = ramp_('020206', '08080f', '11111c', '1c1c2c', '2a2a40', '3e3e5a', '5c5c7e')


def shag(pitch=2.2, depth=0.24, way=0.0):
    """Long hair that lies in tufts, each dark where it grows and paler at its end."""
    def f(t, seed):
        p = t.p
        across = np.where((t.f == 2) | (t.f == 4), p[:, 2], p[:, 0]) + p[:, 1] * way
        along = np.where(t.f < 2, p[:, 2], p[:, 1])
        lock = noise3(np.stack([across / pitch, along * 0.11, across * 0.1], 1), 1.0, seed)
        tip = ((along * 0.16 + lock * 3.0) % 1.0)
        return (lock - 0.5) * depth + (tip - 0.45) * depth * 0.75 + (noise3(p, 11.0, seed + 2) - 0.5) * 0.12
    return f


m = Model('hand', 256, 192)
# laid flat, its palm down: the wrist is at nought and the fingers point ahead (to -z). What is behind it is as long as it has to be
m.part('palm', None, (0, 18, 0))
m.box('palm', 'back', (-15, -7, -32), (30, 11, 32))
m.box('palm', 'heel', (-13, 3, -14), (26, 4, 14))
m.box('palm', 'knuckles', (-14, -9, -31), (28, 4, 8))
m.part('cuff', 'palm', (0, -1, 0))
m.box('cuff', 'band', (-14, -8, 0), (28, 14, 12), grow=0.4)
m.box('cuff', 'frill', (-16, -10, 9), (32, 18, 5))
for j, (x, z, wide, a, b, yaw) in enumerate(((-11.4, -31, 7, 19, 16, 9), (-3.8, -33, 8, 23, 19, 2), (4.2, -32, 8, 21, 18, -4), (11.6, -30, 7, 16, 14, -11))):
    m.part(f'finger{j}', 'palm', (x, -2, z), (10, yaw, 0))
    m.box(f'finger{j}', f'near{j}', (-wide / 2, -4, -a), (wide, 8, a))
    m.part(f'mid{j}', f'finger{j}', (0, 0, -a + 1), (26, 0, 0))
    m.box(f'mid{j}', f'far{j}', (-wide / 2 + 0.5, -3.5, -b), (wide - 1, 7, b))
    m.box(f'mid{j}', f'cap{j}', (-wide / 2 + 0.2, -3.8, -b - 1), (int(wide - 1), 7, 7), grow=0.25)
    m.part(f'claw{j}', f'mid{j}', (0, -1, -b), (24, 0, 0))
    m.box(f'claw{j}', f'nail{j}', (-1.5, -1.5, -9), (3, 3, 10))
m.part('thumb', 'palm', (14, 0, -10), (8, -52, 0))
m.box('thumb', 'ball', (-4, -4, -16), (9, 9, 17))
m.part('thumb2', 'thumb', (0.5, 0, -15), (14, 24, 0))
m.box('thumb2', 'top', (-3.5, -3.5, -14), (7, 8, 14))
m.box('thumb2', 'capt', (-3.8, -3.8, -15), (7, 8, 6), grow=0.25)
m.part('clawt', 'thumb2', (0, 0, -14), (20, 0, 0))
m.box('clawt', 'nailt', (-1.5, -1.5, -8), (3, 3, 9))
# a piece of the arm, which is drawn as many times as it takes to get from under the bed to here
m.part('arm', None, (0, 16, 14))
m.box('arm', 'fur', (-10, -9, 0), (20, 18, 16))
for side, (rot, at_) in enumerate((((0, 0, 0), (0, -9, 0)), ((0, 0, 180), (0, 9, 0)), ((0, 0, 90), (10, 0, 0)), ((0, 0, -90), (-10, 0, 0)))):
    m.part(f'tuft{side}', 'arm', at_, (rot[0], rot[1], rot[2]))
    m.box(f'tuft{side}', f'hair{side}', (-11, -6, 0), (22, 6, 18), **({} if side == 0 else {'like': 'hair0'}))


@m.body
def _(f, g, v):
    wool = Stuff(GLOVE, round=0.55, contrast=0.95, grain=knit(), rise=0.0, shade=0.40, lift=0.02)
    f.lay('.*', wool)
    f.lay(['cap'], wool.but(ramp=MITT, lift=0.06))
    f.lay('band', wool.but(ramp=MITT, lift=0.0))
    f.lay(['nail'], Stuff(ramp_('0a0a10', '1a1a22', '34343e', '5c5c66', '98989c', 'dcdad2'), round=0.5, contrast=1.1, grain=None, rise=0.0, shade=0.1, lift=0.05, solid=False))
    f.lay(['fur', 'hair', 'frill'], Stuff(PELT, round=0.5, contrast=0.9, grain=shag(), rise=0.0, shade=0.22, lift=0.05))
    f.lay('hair', Stuff(PELT, round=0.2, contrast=0.6, grain=shag(1.6, 0.3), rise=0.0, shade=0.0, lift=0.14, solid=False))
    f.paint(only=set(f.first))

    # rows of knitting on the back of it: a star, as on the mittens one is given at the turn of the year; and it is worn through at one knuckle
    def pattern(t):
        if t.part == 'back' and t.face == 'top':
            x, z = abs(t.fx - 14.5), abs(t.fy - 17)
            if (x < 1 or z < 1 or abs(x - z) < 1) and x + z < 13 and not (x + z < 2):
                return at(CREAM, 0.72 if (t.fx + t.fy) % 2 else 0.86)
            if t.fy in (3, 30) and t.fx % 4 < 2:
                return at(MITT, 0.6)
        if t.part == 'knuckles' and t.face == 'top' and math.hypot(t.fx - 20, (t.fy - 3.5) * 1.3) < 3.0:
            return at(PELT, 0.30 + 0.2 * _hash(t.fx, t.fy, 5))
        if t.part.startswith('band') and t.face not in ('front', 'back'):
            return -0.10 if (t.fx // 2) % 2 else 0.04
    f.over(pattern, ['back', 'knuckles', 'band'])

    def tips(t):
        # at the ends the wool has come undone, and one sees what is in it
        if t.face == 'front' or t.fy > t.fh - 2 and False:
            return at(PELT, 0.22 + 0.3 * _hash(t.fx, t.fy, 9))
    f.over(tips, ['cap0', 'cap1', 'cap2', 'cap3', 'capt'])

    def nails(t):
        k = (t.fx if t.face == 'right' else t.fw - 1 - t.fx if t.face == 'left' else t.fy if t.face in ('top', 'bottom') else 9) / 9.0
        if t.face in ('left', 'right'):
            k = (t.lz + 9) / 10.0
        elif t.face in ('top', 'bottom'):
            k = (t.lz + 9) / 10.0
        return at(ramp_('0a0a10', '22222a', '4c4a4e', '8c867c', 'd4cab0', 'fbf4e0', n=24), max(0.0, min(1.0, 1.0 - k * 0.95)))
    f.over(nails, ['nail'])

    def hairs(t):
        if t.face not in ('front', 'back', 'top', 'bottom'):
            return 'clear'
        if t.face in ('front', 'back'):
            long = 6 * (0.35 + 0.65 * _hash(t.fx, 2 if t.face == 'front' else 3, 21))
            return 'clear' if t.fh - 1 - t.fy > long else None
        return 'clear'
    f.over(hairs, ['hair0'])
    f.over(lambda t: 'clear' if t.face == 'back' and False else (0.10 if _hash(t.fx, t.fy // 3, 31) > 0.72 else None), ['frill', 'fur'])


SCALE['hand'] = 5
POSES['hand'] = [{'arm': {'move': (0, 0, 0)}}]


# ================================================================== the Bogey
SOOT = ramp_('010103', '05050a', '0b0b14', '151522', '222234', '34344e', '4c4c6c', '6c6c90')
WAXY = ramp_('6a4a06', 'a87c12', 'dcac24', 'f6d050', 'ffe98c', 'fffad0')
REDP = ramp_('3c0608', '78101a', 'b4202a', 'dc4a40', 'f48a6c', 'ffc8a8')
LEAD = ramp_('08080c', '1c1c24', '3a3a46', '666672', '9a9aa4', 'd0d0d6')
LAMPS = ramp_('0c0602', '3a1c04', '8a4c0a', 'd89020', 'ffd060', 'fff2b0', 'ffffff', n=40)
TOOTH = ramp_('050508', '16151a', '35312f', '655c4e', '9c9078', 'd2c6a6', 'f6eed6', 'fffdf2', n=40)
CHALK = ramp_('8c94a8', 'b8bfce', 'dfe4ec', 'ffffff', n=12)


def rings(m, part, tiers, seed=0):
    """Tiers of hair, one over the other like shingles: sheets that hang from a round, each a little apart from the body. tiers: (height, half-width, half-depth, how many, width, length, tilt)."""
    for k, (y, rx, rz, n, w, long, tilt) in enumerate(tiers):
        for i in range(n):
            a = 2 * math.pi * (i + 0.5 * (k % 2)) / n
            x, z = rx * math.sin(a), -rz * math.cos(a)
            name = f'{part}_t{k}_{i}'
            m.part(name, part, (x, y, z), (0, 0, 0))
            # (yaw first, then the tilt away from the body: two parts, since the game turns about z, y, x in that order)
            m.parts[name]['rot'] = (0.0, -a, 0.0)
            m.part(name + 't', name, (0, 0, 0), (-tilt, 0, 0))
            v = i % 3
            own = f'{part}_hair{k}_{v}'
            first = own not in m.at
            m.box(name + 't', own if first else own + f'_{i}', (-w / 2, 0, 0), (w, long, 0), **({} if first else {'like': own}))


m = Model('bogey', 1024, 512)
m.part('body', None, (0, 24, 0))
m.box('body', 'core0', (-46, -58, -40), (92, 58, 80))
m.box('body', 'core1', (-50, -120, -43), (100, 64, 86))
m.part('upper', 'body', (0, -116, 0))
m.box('upper', 'core2', (-42, -60, -36), (84, 62, 72))
m.box('upper', 'core3', (-28, -98, -24), (56, 40, 48))
m.box('upper', 'core4', (-14, -118, -13), (28, 22, 26))
rings(m, 'body', ((-60, 58, 50, 12, 44, 58, 6), (-90, 60, 52, 12, 44, 56, 12), (-120, 54, 47, 12, 42, 54, 17)))
rings(m, 'upper', ((-34, 50, 43, 12, 38, 48, 16), (-62, 43, 37, 11, 36, 48, 18), (-88, 30, 26, 10, 30, 46, 24), (-108, 17, 16, 8, 24, 42, 32), (-121, 4, 4, 6, 18, 36, 52)))
# feet, each like a doormat
for side, s in SIDES:
    m.part('foot_' + side, 'body', (34 * s, 0, -44))
    m.box('foot_' + side, 'paw' + Q(s), (-22, -13, -30), (44, 13, 46), **K(s, 'paw'))
    for j in range(4):
        m.part(f'toe{j}_{side}', 'foot_' + side, ((-15 + j * 10) * s, -4, -29), (16, (6 - j * 4) * s, 0))
        m.box(f'toe{j}_{side}', f'toe{j}' + Q(s), (-3, -3, -13), (6, 6, 14), **K(s, f'toe{j}'))
# the face: it looks out of the hair, a little lower than one expects
m.part('face', 'upper', (0, -26, -43))
m.box('face', 'mask', (-48, -34, -12), (96, 66, 18))
for side, s, r in (('l', 1, 15), ('r', -1, 15)):
    m.part('eye_' + side, 'face', (25 * s, -17, -12))
    m.box('eye_' + side, 'lamp' + Q(s), (-16, -16, -6), (32, 32, 8), **K(s, 'lamp'))
    m.box('eye_' + side, 'socket' + Q(s), (-18, -18, -3), (36, 36, 5), **K(s, 'socket'))
    m.part('lid_' + side, 'eye_' + side, (0, -17, -3), (0, 0, 0))
    m.box('lid_' + side, 'lid' + Q(s), (-19, -8, -7), (38, 14, 11), **K(s, 'lid'))
    m.part('lash_' + side, 'lid_' + side)
    m.box('lash_' + side, 'lash' + Q(s), (-19, 6, -7.2), (38, 12, 0), **K(s, 'lash'))
    # what comes down over the eye when he shuts it, in three steps, so that nothing of it is left open above
    for n, y, h in (('a', -17, 13), ('b', -4, 12), ('c', 8, 9)):
        m.part(f'shut_{side}_{n}', 'eye_' + side)
        m.box(f'shut_{side}_{n}', f'shut_{n}' + Q(s), (-18, y, -8.6), (36, h, 2), **K(s, f'shut_{n}'))
m.box('face', 'maw', (-42, 6, -13), (84, 30, 10))
m.box('face', 'teeth_u', (-43, 3, -15), (86, 24, 0))
m.box('face', 'teeth_ul', (43.4, 3, -15), (0, 24, 16)); m.box('face', 'teeth_ur', (-43.4, 3, -15), (0, 24, 16))
m.part('jaw', 'face', (0, 26, 2))
m.box('jaw', 'chin', (-41, 4, -19), (82, 16, 24))
m.box('jaw', 'teeth_d', (-40, -15, -18.4), (80, 21, 0))
m.box('jaw', 'teeth_dl', (40.4, -15, -18), (0, 21, 16)); m.box('jaw', 'teeth_dr', (-40.4, -15, -18), (0, 21, 16))
for i in range(5):
    m.part(f'beard{i}', 'jaw', (-32 + i * 16, 18, -19 + abs(i - 2) * 2), (-6 + (i % 2) * 5, 0, (i - 2) * -3))
    m.box(f'beard{i}', f'beard{i % 2}' if i < 2 else f'beard{i % 2}_{i}', (-11, 0, 0), (22, 36, 0), **({} if i < 2 else {'like': f'beard{i % 2}'}))
# arms that reach the ground
for side, s in SIDES:
    m.part('arm_' + side, 'upper', (56 * s, -44, -8), (-8, 0, -14 * s))
    m.box('arm_' + side, 'limb' + Q(s), (-13, -6, -13), (26, 84, 26), **K(s, 'limb'))
    for i in range(4):
        m.part(f'arm_{side}_h{i}', 'arm_' + side, ((13 if i == 1 else -13 if i == 3 else 0) , -8 + i * 3, (-13 if i == 0 else 13 if i == 2 else 0)), (0, 0, 0))
        m.parts[f'arm_{side}_h{i}']['rot'] = (0.0, -math.pi / 2 * i, 0.0)
        m.part(f'arm_{side}_f{i}', f'arm_{side}_h{i}', (0, 0, 0), (-9, 0, 0))
        m.box(f'arm_{side}_f{i}', 'sleeve_hair' if i == 0 and s > 0 else f'sleeve_hair_{side}{i}', (-15, 0, 0), (30, 76, 0), **({} if i == 0 and s > 0 else {'like': 'sleeve_hair'}))
    m.part('fore_' + side, 'arm_' + side, (0, 72, 0), (-26, 0, 6 * s))
    m.box('fore_' + side, 'reach' + Q(s), (-11, 0, -11), (22, 70, 22), **K(s, 'reach'))
    for i in range(4):
        m.part(f'fore_{side}_h{i}', 'fore_' + side, ((11 if i == 1 else -11 if i == 3 else 0), 4 + i * 6, (-11 if i == 0 else 11 if i == 2 else 0)), (0, 0, 0))
        m.parts[f'fore_{side}_h{i}']['rot'] = (0.0, -math.pi / 2 * i, 0.0)
        m.part(f'fore_{side}_f{i}', f'fore_{side}_h{i}', (0, 0, 0), (-8, 0, 0))
        m.box(f'fore_{side}_f{i}', 'fore_hair' if i == 0 and s > 0 else f'fore_hair_{side}{i}', (-13, 0, 0), (26, 58, 0), **({} if i == 0 and s > 0 else {'like': 'fore_hair'}))
# (at the end of the left one there is the glove, which is a model of its own; the right hand is as it is)
m.part('hand_l', 'fore_l', (0, 70, 0))
m.part('hand_r', 'fore_r', (0, 68, 0), (-10, 0, 0))
m.box('hand_r', 'fist', (-15, -4, -14), (30, 20, 28))
for j, (x, z, a) in enumerate(((-10, -12, -18), (0, -13, -22), (10, -12, -18), (0, 12, 26))):
    m.part(f'finger{j}', 'hand_r', (x, 14, z), (a, 0, (-8, 0, 8, 0)[j]))
    m.box(f'finger{j}', f'finger{j}', (-4, 0, -4), (8, 20, 8))
    m.part(f'fclaw{j}', f'finger{j}', (0, 19, 0), (-24 if j < 3 else 24, 0, 0))
    m.box(f'fclaw{j}', f'fclaw{j}', (-2, 0, -2), (4, 15, 4))
# horns: two pencils somebody looked for a long time
for side, s, long in (('l', 1, 66), ('r', -1, 54)):
    m.part('horn_' + side, 'upper', (22 * s, -100, -8), (-16, 0, 30 * s))
    m.box('horn_' + side, 'pencil_' + side, (-7, -long, -7), (14, long, 14))
    m.box('horn_' + side, 'wood_' + side, (-6, -long - 9, -6), (12, 9, 12))
    m.box('horn_' + side, 'cone_' + side, (-4, -long - 17, -4), (8, 8, 8))
    m.box('horn_' + side, 'lead_' + side, (-2, -long - 26, -2), (4, 9, 4))
# what has been lost, and is in there
for n, part, at_, rot, a, size in (('button', 'body', (44, -92, -56), (-10, -38, 14), (-9, -9, -1), (18, 18, 1)), ('comb', 'upper', (-46, -16, -40), (-12, 44, -28), (-6, -24, -2), (12, 46, 3)), ('sock', 'body', (-50, -58, -52), (-14, 40, 10), (-9, 0, -4), (18, 34, 7)),
                                   ('toe_', 'body', (-50, -58, -52), (-14, 40, 10), (-9, 26, -13), (18, 9, 10)), ('key', 'upper', (40, -70, -36), (-16, -44, -22), (-3, -14, -1), (6, 28, 2)), ('bow_', 'upper', (40, -70, -36), (-16, -44, -22), (-8, 12, -0.5), (16, 14, 1)),
                                   ('block', 'body', (56, -36, -44), (12, 28, 22), (-12, -12, -12), (24, 24, 24)), ('coin', 'upper', (-30, -84, -30), (-20, 34, 0), (-8, -8, -1), (16, 16, 1)), ('spoon', 'body', (-62, -100, 10), (0, 88, -20), (-4, -36, -2), (8, 40, 3)),
                                   ('bowl_', 'body', (-62, -100, 10), (0, 88, -20), (-9, 2, -2), (18, 24, 1))):
    p_ = 'thing_' + n.rstrip('_') if not n.endswith('_') else {'toe_': 'thing_sock', 'bow_': 'thing_key', 'bowl_': 'thing_spoon'}[n]
    if p_ not in m.parts:
        m.part(p_, part, at_, rot)
    m.box(p_, 'lost_' + n, a, size)
# what somebody may yet draw on it, with chalk
for i, (n, x, y, w, h) in enumerate((('moustache', -34, -2, 68, 24), ('glasses', -46, -38, 92, 42), ('freckles', -46, -8, 92, 40))):
    m.part('chalk_' + n, 'face')
    m.box('chalk_' + n, 'chalk_' + n, (x, y, -21 - i * 0.5 - (0 if n != 'moustache' else 1.2)), (w, h, 0))


def furry(f):
    """Black hair down to where it ends, unevenly; paler at its ends, as if there were a window behind one."""
    def hair(t):
        if t.face not in ('front', 'back'):
            return 'clear'
        n = sum(ord(c) for c in t.part.split('_hair')[0]) * 7 + (int(t.part[-1]) if t.part[-1].isdigit() else 0) * 31 + (int(t.part.split('hair')[1][0]) if 'hair' in t.part and t.part.split('hair')[1][:1].isdigit() else 0) * 13
        col = t.fx
        lock = 0.6 * _hash(col // 3, n, 811) + 0.4 * _hash(col, n, 813)
        side = abs(col - (t.fw - 1) / 2) / (t.fw / 2)
        long = t.fh * (0.60 + 0.40 * lock) * (1.0 - 0.34 * side ** 2.2)
        if t.fy > long:
            return 'clear'
        if t.fy > long - 7 and (col + n) % 3 == 0 and _hash(col, n, 817) > 0.45:
            return 'clear'
        u = t.fy / t.fh
        val = 0.10 + 0.40 * u * u + (_hash(col // 2, n, 819) - 0.5) * 0.26 + (0.10 if t.fy > long - 3 else 0.0) + 0.07 * math.sin(t.fy * 0.30 + _hash(col // 3, n, 821) * 6.0)
        # each lock is lit from one side
        val += 0.07 if col % 3 == 0 else -0.05 if col % 3 == 2 else 0.0
        return at(SOOT, max(0.0, min(0.92, val - (0.10 if t.face == 'back' else 0.0))))
    return hair


def fang(ramp, wide, low, high, seed, gap=0.0):
    """Teeth: from dark at the root to pale at the point, one ramp all the way; long ones among short ones."""
    def f(t):
        up = '_u' in t.part
        front = t.part in ('teeth_u', 'teeth_d')
        if t.face not in (('front', 'back') if front else ('left', 'right')):
            return 'clear'
        k = t.fx if t.face in ('front', 'left') else t.fw - 1 - t.fx
        i, q = divmod(k + (0 if up else wide // 2), wide)
        y = t.fy if up else t.fh - 1 - t.fy
        long = low + (high - low) * _hash(i, 3 if up else 5, seed) + ((high - low) * 0.35 if i % 3 == 1 else 0.0)
        long = min(t.fh, long)
        half = (wide - gap) / 2.0 * (1.0 - max(0.0, y / long) ** 1.35)
        lean = (_hash(i, 9, seed) - 0.5) * 2.4 * y / long
        d = q + 0.5 - wide / 2.0 - lean
        if y >= long or abs(d) > max(0.55, half):
            return 'clear'
        return at(ramp, max(0.0, min(1.0, 0.06 + 0.98 * (y / long) ** 0.9 - 0.16 * max(0.0, d / max(0.6, half)) + 0.03 * (q % 2))))
    return f


def lamps(f, g, name, r, pupil=0.20):
    """An eye that is a lamp: white in the middle, honey about it, dark at the rim, a slit in it."""
    def eye(t):
        if t.face != 'front':
            return at(SOOT, 0.03)
        cx, cy = (t.fw - 1) / 2, (t.fh - 1) / 2
        d = math.hypot(t.fx - cx, t.fy - cy)
        if d > r + 0.4:
            return 'clear'
        k = 1.0 - d / (r + 0.4)
        slit = abs(t.fx - cx) < max(0.6, r * pupil * (1.0 - ((t.fy - cy) / (r * 0.72)) ** 2)) and abs(t.fy - cy) < r * 0.72
        c = at(LAMPS, 0.03 if slit else min(1.0, 0.10 + 1.18 * k ** 0.72))
        if not slit and math.hypot(t.fx - cx - r * 0.36, t.fy - cy + r * 0.38) < r * 0.17:
            c = rgb('ffffff')
        g.px[t.u, t.v] = tuple(c[:3]) + (255,)
        return tuple(c[:3]) + (255,)
    f.over(eye, name)


@m.body
def _(f, g, v):
    dark = Stuff(SOOT, round=0.7, contrast=0.55, grain=shag(4.0, 0.20), rise=0.10, shade=0.20, lift=-0.30)
    f.lay('.*', dark)
    f.lay(['paw', 'limb', 'reach', 'fist', 'finger', 'lid', 'shut', 'chin', 'mask'], dark.but(lift=-0.22))
    sheet = Stuff(SOOT, round=0.0, contrast=0.0, grain=None, rise=0.0, shade=0.0, solid=False)
    f.lay(['body_hair', 'upper_hair', 'sleeve_hair', 'fore_hair', 'beard', 'lash', 'teeth', 'chalk', 'lamp'], sheet)
    f.lay(['toe', 'fclaw'], Stuff(TOOTH, round=0.4, contrast=0.8, grain=None, rise=0.0, shade=0.1, solid=False))
    f.lay(['maw', 'socket'], Stuff(VOID, round=0.0, contrast=0.2, grain=None, rise=0.0, shade=0.0, lift=-0.4))
    f.lay('pencil_l', Stuff(WAXY, round=0.2, contrast=1.1, grain=(5.0, 0.05), rise=0.0, shade=0.3, lift=0.0))
    f.lay('pencil_r', Stuff(REDP, round=0.2, contrast=1.1, grain=(5.0, 0.05), rise=0.0, shade=0.3, lift=0.0))
    f.lay(['wood', 'cone'], Stuff(PINEW, round=0.4, contrast=0.9, grain=(2.0, 0.08), rise=0.0, shade=0.1, lift=0.08))
    f.lay('lead', Stuff(LEAD, round=0.5, contrast=1.1, grain=None, rise=0.0, shade=0.0))
    f.lay('lost_button', Stuff(REDP, round=0.3, contrast=1.0, grain=None, rise=0.0, shade=0.2))
    f.lay(['lost_comb'], Stuff(ramp_('0c2a2c', '1c5450', '34827a', '62b0a2', 'a4dcc8'), round=0.2, contrast=1.0, grain=(4.0, 0.06), rise=0.0, shade=0.2))
    f.lay(['lost_sock', 'lost_toe'], Stuff(WOOLW, round=0.6, contrast=0.9, grain=knit(), rise=0.0, shade=0.25))
    f.lay(['lost_key', 'lost_bow', 'lost_coin'], Stuff(BRASS, round=0.4, contrast=1.1, grain=(3.0, 0.05), rise=0.0, shade=0.2))
    f.lay('lost_block', Stuff(PINEW, round=0.1, contrast=1.0, grain=(5.0, 0.05), rise=0.0, shade=0.3, lift=0.04))
    f.lay(['lost_spoon', 'lost_bowl'], Stuff(STEELR, round=0.5, contrast=1.1, grain=None, rise=0.0, shade=0.2))
    f.paint(only=set(f.first))
    f.over(furry(f), ['body_hair', 'upper_hair', 'sleeve_hair$', 'fore_hair$', 'beard0$', 'beard1$', 'lash$'])
    # claws pale at the point
    f.over(lambda t: at(TOOTH, max(0.05, min(1.0, 0.95 - (t.lz + 13) / 14.0 * 0.85 - 0.12 * (t.face in ('left', 'bottom'))))), ['toe0$', 'toe1$', 'toe2$', 'toe3$'])
    f.over(lambda t: at(TOOTH, max(0.05, min(1.0, 0.10 + t.ly / 15.0 * 0.88 - 0.12 * (t.face in ('left', 'back'))))), ['fclaw'])
    f.over(fang(TOOTH, 9, 12, 21, 901), ['teeth_u$', 'teeth_ul', 'teeth_ur'])
    f.over(fang(TOOTH, 8, 10, 18, 907), ['teeth_d$', 'teeth_dl', 'teeth_dr'])
    # (the edge of a lid catches a little light)
    f.over(lambda t: 0.16 if t.face == 'front' and t.fy >= t.fh - 2 else None, ['shut_a$', 'shut_b$', 'shut_c$'])
    g.boxes = dict(f.boxes)
    lamps(f, g, ['lamp$'], 15.0)
    f.over(lambda t: 'clear' if t.face in ('front', 'back') and math.hypot(t.fx - 17.5, t.fy - 17.5) > 18.2 else 'clear' if t.face not in ('front', 'back') else None, ['socket$'])

    def pencil(t):
        if t.face in ('top', 'bottom'):
            return None
        # six sides seen as three: a light edge on each side of the middle one; gold letters, a band where it was bitten
        if t.fx in (3, 10):
            return 0.12
        if t.fx in (4, 11):
            return -0.08
        if 10 < t.fy < 34 and t.face == 'front' and 5 < t.fx < 9 and t.fy % 4 < 3 and _hash(t.fx, t.fy // 4, 31) > 0.3:
            return at(BRASS, 0.85)
        if t.fy > t.fh - 14 and _hash(t.fx // 2, t.fy // 2, 33) > 0.80:
            return at(PINEW, 0.5)
    f.over(pencil, ['pencil_l', 'pencil_r'])
    f.over(lambda t: at(WAXY if t.part.endswith('_l') else REDP, 0.6) if t.face not in ('top', 'bottom') and t.fy >= t.fh - 3 - (t.fx % 4 in (1, 2)) * 2 else None, ['wood_l', 'wood_r'])

    def lost(t):
        n = t.part[5:]
        if n in ('button', 'coin', 'bow_', 'bowl_') and t.face not in ('front', 'back'):
            return 'clear'
        if n == 'button' and t.face in ('front', 'back'):
            d = math.hypot(t.fx - 8.5, t.fy - 8.5)
            if d > 9.0:
                return 'clear'
            if (abs(t.fx - 8.5) in (2.5, 1.5)) and (abs(t.fy - 8.5) in (2.5, 1.5)):
                return at(VOID, 0.2)
            return 0.10 if d > 7.4 else -0.10 if 6.2 < d <= 7.4 else None
        if n == 'coin' and t.face in ('front', 'back'):
            d = math.hypot(t.fx - 7.5, t.fy - 7.5)
            return 'clear' if d > 8.0 else 0.12 if d > 6.4 else -0.14 if d > 5.6 else -0.10 if abs(t.fx - 7.5) < 1 and abs(t.fy - 7.5) < 4 else None
        if n == 'comb' and t.face in ('front', 'back'):
            x = t.fx if t.face == 'front' else t.fw - 1 - t.fx
            return 'clear' if x > 3 and t.fy % 3 == 2 and 2 < t.fy < 43 else None
        if n in ('sock', 'toe_'):
            k = t.fy + (4 if n == 'toe_' else 0)
            c = f.px[t.u, t.v]
            if n == 'sock' and t.fy < 6:
                return blend(at(REDP, sum(c[:3]) / 900.0 + 0.1), c, 0.15)
            return blend(at(ramp_('0a2a4c', '1c5488', '3c84bc', '88bce0'), sum(c[:3]) / 900.0 + 0.1), c, 0.15) if k % 8 < 4 and n == 'sock' else blend(at(REDP, sum(c[:3]) / 900.0 + 0.1), c, 0.15) if n == 'toe_' else None
        if n == 'bow_' and t.face in ('front', 'back'):
            d = math.hypot((t.fx - 7.5), (t.fy - 6.5) * 1.1)
            return 'clear' if d > 7.8 or d < 3.6 else None
        if n == 'key' and t.face in ('front', 'back'):
            return 'clear' if abs(t.fx - 2.5) > 1.6 and not (t.fy < 9 and t.fy % 4 < 3 and t.fx > 3) else None
        if n == 'bowl_' and t.face in ('front', 'back'):
            d = math.hypot((t.fx - 8.5) / 9.0, (t.fy - 11.5) / 12.0)
            return 'clear' if d > 1 else -0.16 if d < 0.72 and t.fy > 9 else 0.10 if d < 0.72 else None
        if n == 'spoon' and t.face in ('front', 'back'):
            return 'clear' if abs(t.fx - 3.5) > (3.6 if t.fy < 10 else 1.7) else None
        if n == 'block':
            e = min(t.fx, t.fy, 23 - t.fx, 23 - t.fy)
            if e < 3:
                return at({'front': REDP, 'back': REDP, 'left': WAXY, 'right': WAXY}.get(t.face, ramp_('0a2a4c', '1c5488', '3c84bc', '88bce0')), 0.62 if e else 0.4)
            # a letter on each side
            x, y = t.fx - 7, t.fy - 6
            glyph = ('.####.', '#....#', '#....#', '#####.', '#....#', '#....#', '#####.')                       # (as near to a B as a child has it)
            if 0 <= x < 10 and 0 <= y < 12 and glyph[min(6, y * 7 // 12)][min(5, x * 6 // 10)] == '#':
                return at(ramp_('0a2a4c', '1c5488', '3c84bc', '88bce0'), 0.45)
    f.over(lost, ['lost_'])

    # drawn with chalk, in a hurry, by somebody who hung on by one hand
    def chalk(t):
        if t.face != 'front':
            return 'clear'
        x, y, n = t.fx, t.fy, t.part[6:]
        rough = (_hash(x, y, 71) - 0.5) * 1.6
        line_ = lambda d, w=1.8: abs(d) + rough * 0.6 < w
        on = False
        if n == 'moustache':
            a = abs(x - 33.5)
            top = 6.0 - 4.0 * math.sin(min(1.0, a / 22.0) * math.pi) + max(0.0, a - 24.0) * -0.9
            low = 6.5 + 8.0 * math.sin(min(1.0, a / 26.0) * math.pi) - max(0.0, a - 22.0) * 0.55
            on = a > 1.5 and top <= y + rough <= low + 2 and ((x + y * 2) % 4 < 3 or y < top + 2)
            curl = math.hypot(a - 29.0, y - 5.5)
            on = on or 2.6 < curl + rough * 0.5 < 4.6
        elif n == 'glasses':
            for cx in (20.5, 70.5):
                on = on or line_(math.hypot(x - cx, y - 20.5) - 18.0, 1.6)
            on = on or 38 < x < 53 and line_(y - 17 - 2.0 * math.sin((x - 38) / 15.0 * math.pi), 1.5) or (x < 3 or x > 88) and line_(y - 16, 1.4)
        else:
            for cx, s in ((12, 1), (80, 1)):
                # a flower on each cheek
                d, a = math.hypot(x - cx, y - 22), math.atan2(y - 22, x - cx)
                on = on or line_(d - 5.5 - 3.0 * abs(math.sin(a * 2.5)), 1.3) or d < 2.0
            on = on or 34 < x < 58 and line_(y - 3 - 2.0 * math.sin((x - 34) / 24.0 * math.pi * 3), 1.0)
        if not on:
            return 'clear'
        return at(CHALK, 0.55 + 0.45 * _hash(x // 2, y, 73))
    f.over(chalk, ['chalk_'])


def _teeth(s):
    """His teeth and nothing else, the side of them that shows: with his eyes it is all one sees of him while he is higher than the bed."""
    out = Skin(s.w, s.h)
    side = {'teeth_u': 'front', 'teeth_d': 'front', 'teeth_ul': 'left', 'teeth_dl': 'left', 'teeth_ur': 'right', 'teeth_dr': 'right'}

    def f(t):
        if t.face == side[t.part] and s.px[t.u, t.v][3]:
            out.px[t.u, t.v] = s.px[t.u, t.v]
    s.over(f, list(side))
    return out


m.more = {'teeth': _teeth}
SCALE['bogey'] = 2
SHUTS = {f'shut_{side}_{n}': H for side in 'lr' for n in 'abc'}
SHOWN = {'chalk_moustache': H, 'chalk_glasses': H, 'chalk_freckles': H, **SHUTS}
POSES['bogey'] = [{**SHOWN, 'jaw': {'rot': (10, 0, 0)}}, {'chalk_freckles': H, 'jaw': {'rot': (3, 0, 0)}, 'lid_l': {'move': (0, 3, 0)}, 'lid_r': {'move': (0, 3, 0)}, 'shut_l_b': H, 'shut_l_c': H, 'shut_r_b': H, 'shut_r_c': H}]


# ================================================================== and what is left of him when nobody is afraid any more
m = Model('bogle', 192, 128)
m.part('body', None, (0, 15, 0))
m.box('body', 'ball', (-6, -9, -5.5), (12, 16, 11))
m.box('body', 'top', (-4.5, -13, -4), (9, 5, 8))
rings(m, 'body', ((-2, 8.6, 7.6, 10, 7, 11, 10), (-8, 8.4, 7.4, 10, 7, 10, 18), (-12, 5, 4.6, 8, 6, 9, 30), (-14, 1.4, 1.4, 6, 5, 7, 56)))
m.part('face', 'body', (0, -2, -8))
m.box('face', 'mask', (-7, -6, -1), (14, 12, 3))
for side, s in SIDES:
    m.part('eye_' + side, 'face', (3.6 * s, -1.8, -1.4))
    m.box('eye_' + side, 'lamp' + Q(s), (-3, -3, -1), (6, 6, 2), **K(s, 'lamp'))
    m.part('lid_' + side, 'eye_' + side, (0, -3.2, -0.6))
    m.box('lid_' + side, 'lid' + Q(s), (-3.5, -2, -1.2), (7, 3, 2), **K(s, 'lid'))
    for n, y, h in (('a', -3.2, 3), ('b', -0.2, 2), ('c', 1.8, 2)):
        m.part(f'shut_{side}_{n}', 'eye_' + side)
        m.box(f'shut_{side}_{n}', f'shut_{n}' + Q(s), (-3.5, y, -1.7), (7, h, 1), **K(s, f'shut_{n}'))
    m.part('horn_' + side, 'body', (4.2 * s, -11.6, -1), (-12, 0, 30 * s))
    m.box('horn_' + side, 'pencil_' + side, (-1, -7 if s > 0 else -6, -1), (2, 7 if s > 0 else 6, 2))
    m.box('horn_' + side, 'lead_' + side, (-0.5, (-7 if s > 0 else -6) - 2, -0.5), (1, 2, 1))
    m.part('arm_' + side, 'body', (8 * s, -2, -1), (-12, 0, -22 * s))
    m.box('arm_' + side, 'limb' + Q(s), (-2, -1, -2), (4, 11, 4), **K(s, 'limb'))
    m.part('foot_' + side, 'body', (4 * s, 7, -1))
    m.box('foot_' + side, 'paw' + Q(s), (-3, 0, -6), (6, 2, 8), **K(s, 'paw'))
m.box('face', 'teeth_u', (-5, 1.6, -1.6), (10, 3, 0))
m.part('jaw', 'face', (0, 4.6, -1))
m.box('jaw', 'chin', (-5.5, -0.4, -1.2), (11, 3, 3))
m.box('jaw', 'teeth_d', (-4.5, -2.4, -1.5), (9, 3, 0))
m.part('chalk', 'face')
m.box('chalk', 'chalk_moustache', (-8, -0.6, -2.2), (16, 6, 0))


@m.body
def _(f, g, v):
    dark = Stuff(SOOT, round=0.8, contrast=0.6, grain=shag(1.4, 0.18), rise=0.0, shade=0.12, lift=-0.24)
    f.lay('.*', dark)
    f.lay(['body_hair', 'teeth', 'chalk', 'lamp'], Stuff(SOOT, round=0.0, contrast=0.0, grain=None, rise=0.0, shade=0.0, solid=False))
    f.lay('pencil_l', Stuff(WAXY, round=0.2, contrast=1.0, grain=None, rise=0.0, shade=0.1))
    f.lay('pencil_r', Stuff(REDP, round=0.2, contrast=1.0, grain=None, rise=0.0, shade=0.1))
    f.lay('lead', Stuff(LEAD, round=0.2, contrast=1.0, grain=None, rise=0.0, shade=0.0))
    f.lay(['paw', 'limb', 'lid', 'shut', 'chin', 'mask'], dark.but(lift=-0.16))
    f.paint(only=set(f.first))
    f.over(furry(f), ['body_hair'])
    f.over(fang(TOOTH, 3, 2.0, 3.0, 931), ['teeth_u$'])
    f.over(fang(TOOTH, 3, 1.6, 2.8, 937), ['teeth_d$'])
    f.over(lambda t: 0.16 if t.face == 'front' and t.fy == t.fh - 1 else None, ['shut_a$', 'shut_b$', 'shut_c$'])
    g.boxes = dict(f.boxes)
    lamps(f, g, ['lamp$'], 2.7, 0.16)
    f.over(lambda t: at(PINEW, 0.7) if t.fy < 2 and t.face not in ('top', 'bottom') else None, ['pencil_l', 'pencil_r'])
    f.over(lambda t: at(TOOTH, 0.8) if t.face == 'front' and t.fy == 1 and t.fx % 2 else None, ['paw$'])

    def chalk(t):
        if t.face != 'front':
            return 'clear'
        a = abs(t.fx - 7.5)
        rows = {0: (6, 7), 1: (1, 2, 5, 7), 2: (0, 1, 2, 3, 4, 5, 6), 3: (1, 2, 3, 4), 4: (2, 3)}
        return at(CHALK, 0.7 + 0.3 * _hash(t.fx, t.fy, 3)) if int(a) in rows.get(t.fy, ()) else 'clear'
    f.over(chalk, ['chalk_moustache'])


SCALE['bogle'] = 10
POSES['bogle'] = [{**SHUTS, 'lid_l': {'rot': (0, 0, -14)}, 'lid_r': {'rot': (0, 0, 14)}, 'jaw': {'move': (0, 1.4, 0)}},
                  {**SHUTS, 'horn_l': H, 'horn_r': H, 'arm_l': H, 'arm_r': H, 'foot_l': H, 'foot_r': H, 'chalk': H, 'jaw': {'move': (0, -0.5, 0)}, 'lid_l': {'move': (0, -1, 0)}, 'lid_r': {'move': (0, -1, 0)}}]
