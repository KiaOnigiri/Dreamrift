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

@mob
def matron():
    f = Form.read(U, 'Matron')
    f.lay('.*', LINEN_)
    f.lay(['apron', 'belt'], SNOWY.but(grain=hanging(0.07), round=0.4, lift=0.0, ramp=('3c4456', '5c6576', '7f8894', 'a3abb1', 'c4c9c8', 'dfe0d9', 'f2efe4'), n=18))
    f.lay(['head', 'left_corner', 'right_corner', 'left_lop', 'right_lop', 'mask', 'left_edge', 'right_edge', 'jaw', 'left_brow', 'right_brow'], CASE_)
    f.lay(['left_fore', 'right_fore', 'left_hand', 'right_hand', 'left_thumb', 'right_thumb', 'left_finger', 'right_finger', 'left_tip', 'right_tip', 'neck'], GREYSKIN)
    f.lay(['keys', 'key'], OLD_BRASS); f.lay('stack', SNOWY)
    f.paint()
    def wet(t):
        side = t.face not in ('top', 'bottom')
        if t.part.split('.')[0] in ('skirt', 'left_front', 'right_front', 'left_back', 'right_back', 'left_side_a', 'left_side_b', 'right_side_a', 'right_side_b', 'apron'):
            if side:                                                                  # it has drunk the water of the passages: dark from below, in tongues
                a = math.atan2(t.x, -t.z) * 5.0
                up = (23.0 - t.y) + 1.0 - 5.0 * _smooth(int(a * 2) + 60, 3, 21, 4)
                if up < 5.0:
                    return -0.03 - 0.014 * (5.0 - up)
            if t.part == 'apron' and t.face == 'front':
                if t.fx in (0, t.fw - 1) or t.fy == t.fh - 1:
                    return -0.10
                if t.fx in (1, t.fw - 2):
                    return 0.05
        if t.part == 'apron.1' and t.face == 'front':
            return -0.07 if t.fy == 0 or t.fx in (0, t.fw - 1) else None              # the pocket
        if t.part.split('.')[0] in ('cape',) and side:
            if t.fy == t.fh - 1:
                return blend(f.px[t.u, t.v], (70, 14, 26, 255), 0.75)
            if t.fy == t.fh - 2:
                return 0.06
        if t.part in ('left_flap', 'right_flap') and t.face == 'front':
            if t.fx == (0 if t.part.startswith('left') else t.fw - 1):
                return blend(f.px[t.u, t.v], (70, 14, 26, 255), 0.70)
        if t.part in ('left_sleeve', 'right_sleeve'):
            if t.face == 'bottom':
                return (6, 7, 12, 255)
            if side and t.fy == t.fh - 1:
                return blend(f.px[t.u, t.v], (70, 14, 26, 255), 0.70)
        if t.part.startswith('stack') and side:
            if t.part == 'stack.1':
                return -0.07
            if t.face == 'front' and t.fx in (3, 4) or t.face in ('left', 'right') and t.fx in (3, 4):
                return tone(DYE['red'], 5.0 if t.fx == 3 else 4.0)                   # a ribbon about the pile
        if t.part.startswith('stack') and t.face == 'top' and t.fx in (3, 4):
            return tone(DYE['red'], 6.5 if t.fx == 3 else 5.5)
        if t.part.split('.')[0] in ('left_fore', 'right_fore') and side:               # sinews
            return -0.06 if t.fx % 2 else 0.03
        if t.part[:-1] in ('left_tip', 'right_tip') and t.fy >= t.fh - 1:
            return -0.16                                                               # nails, blue with cold
        return None
    f.over(wet)
    # ------------------------------------------------ the pillowcase: it has no face, but there is one under it, and it breathes in
    def face_(t):
        if t.part == 'head.2':                                                        # the cord, twice about the neck
            return tone(DYE['red'], 6.0 - (t.fx % 3) * 1.1) if t.face not in ('top', 'bottom') else None
        if t.part == 'head.3' and t.face in ('left', 'right', 'back', 'front'):                    # and the frill below it
            return (-0.09 if t.fx % 3 == 1 else 0.03) - (0.06 if t.fy == 0 else 0.0)
        if t.part == 'head' and t.face == 'front':                                    # what is behind the cloth: nothing, and it is black
            x, y = abs(t.lx), t.ly
            if -9.5 < y < -5.5 or -5.2 < y < -0.5:
                return (4, 5, 9, 255) if y < -6.5 or -4.5 < y < -2 else (12, 14, 21, 255)
        if t.part == 'head' and t.face in ('left', 'right', 'back', 'top'):
            return -0.10 if t.face == 'back' and abs(t.lx) < 0.6 else None               # the seam
        if t.part.split('.')[0] in ('mask', 'left_edge', 'right_edge', 'jaw'):
            if t.face != 'front':                                                     # the cloth goes in there and does not come out
                return -0.30 if t.face != 'back' and (abs(t.lx) < 4.2 if t.face in ('left', 'right') else -12.5 < t.ly < 0 and t.part != 'jaw') else None
            x, y = t.lx, t.ly + (-2 if t.part == 'jaw' else 0)
            v = 0.0
            for s in (-1, 1):
                d = math.hypot((x - s * 2.5) / 2.6, (y + 7.4) / 3.2)
                v -= max(0.0, 1.0 - d) * 0.34
            d = math.hypot(x / 3.6, (y + 3.2) / 3.4)
            v -= max(0.0, 1.0 - d) * 0.30
            if d < 1.35 and abs(x) > 1.4 and int(round(math.degrees(math.atan2(y + 3.2, x)) / 24.0)) % 2 == 0:
                v -= 0.10                                                             # folds that run into the mouth
            if y < -10 and int(t.fx) % 4 == 1:
                v -= 0.05                                                             # and down over the brow
            return float(v) if abs(v) > 0.01 else None
        if t.part.split('.')[0] in ('left_corner', 'right_corner', 'left_lop', 'right_lop') and t.face not in ('top', 'bottom'):
            return -0.07 if t.fy == t.fh - 1 else (0.04 if t.fx == 0 else None)
        return None
    f.over(face_)
    f.save('entity/hotel_matron.png')

# ------------------------------------------------------------------------------------------------ those who have overslept
SLEEPY = (   # the stripes of the shirt and the cap (dark, light), and the velvet of the chair he has grown into
    (('2b3a5c', '4e6590', '8ba0c0'), ('8b8478', 'b9b1a2', 'e4ddcc'), ('1c040a', '3a0812', '5e121e', '86222e', 'ac3e42', 'cc6a60')),
    (('4a1626', '7c2e3e', 'b06468'), ('8a8076', 'b8ada0', 'e6dccb'), ('04120f', '0a2620', '123f35', '205c4c', '397a66', '609c86')),
    (('22402c', '446a48', '86a67c'), ('85806c', 'b4ad92', 'e0d9bc'), ('160c02', '35200a', '5c3c12', '87601e', 'b28836', 'd4b264')),
    (('3a2e52', '625080', '9c8cb4'), ('7f7a86', 'aaa5ae', 'd6d1d4'), ('060a1a', '0e1734', '182a56', '29427c', '45639e', '7390c0')),
)
@mob
def oversleeper():
    for k, (dark, pale, velvet) in enumerate(SLEEPY):
        f = Form.read(U, 'Oversleeper')
        shade = lambda r, lo: ('0c0b12', lo) + r
        shirt = Stuff(('17141c', '3a343c') + pale, n=20, round=0.55, contrast=1.0, grain=hanging(0.08), rise=0.18, shade=0.36, lift=0.0)
        f.lay('.*', shirt)
        skin = Stuff(('2a2428', '4a3f42', '716262', '978581', 'b9a79d', 'd6c7b8', 'ebe0d0'), n=18, round=0.70, contrast=1.0, grain=(1.6, 0.045), rise=0.08, shade=0.32, lift=0.0)
        f.lay(['neck', 'head', 'left_lid', 'right_lid', 'jaw', 'left_hand', 'right_hand', 'left_thumb', 'right_thumb', 'left_finger', 'right_finger', 'left_tip', 'right_tip', 'left_leg', 'right_leg', 'left_shin', 'right_shin'], skin)
        hair = Stuff(('2e2d33', '504f56', '777679', '9d9b99', 'c0bdb6', 'dedad0', 'f3f0e6'), n=20, round=0.45, contrast=0.95, grain=hanging(0.16, 2.4, 0.10, 1.6), rise=0.10, shade=0.18, lift=0.17)
        f.lay(['beard'], hair)
        f.lay(['left_foot', 'right_foot'], Stuff(('140c0a', '2c1c16', '4a3226', '6b4c38', '8d6b50', 'ae8e70'), n=14, round=0.4, contrast=1.1, grain=(2.0, 0.05), rise=0.0, shade=0.3, lift=0.05))
        f.lay(['cap', 'cap_'], Stuff(('0c0a12',) + dark, n=16, round=0.6, contrast=1.05, grain=(2.6, 0.05), rise=0.06, shade=0.30, lift=0.03)); f.lay('tassel', hair.but(round=0.8, grain=(1.0, 0.10)))
        f.lay(['chair', 'left_wing', 'right_wing'], Stuff(velvet, n=20, round=0.42, contrast=1.05, grain=(3.0, 0.07), rise=0.12, shade=0.40, lift=0.0, rim=0.05))
        f.lay(['left_stump', 'right_stump'], Stuff(('100806', '27150d', '45281a', '673f2a', '8b5c40'), n=12, round=0.5, contrast=1.1, grain=(1.5, 0.05), rise=0, shade=0.3))
        f.lay('spring', Stuff(('17161c', '34333c', '5b5a64', '8b8a92', 'bfbec2', 'ededea'), n=12, round=0.7, contrast=1.3, grain=None, rise=0, shade=0.25, lift=0.04)); f.lay('stuffing', hair.but(ramp=('5a5044', '857a68', 'b0a48c', 'd4c9ae', 'ece4cc'), n=12, grain=(1.2, 0.14), round=0.7))
        f.paint()
        stripe = lambda t: (int(round(math.degrees(math.atan2(t.x, -t.z)) / 13.0)) if t.part.split('.')[0] in ('body', 'hem_front', 'hem_back', 'left_hem', 'right_hem') else t.fx) % 2 == 0
        warm = tones(*(('0c0a12',) + dark), n=20)
        def dress(t):
            p = t.part.split('.')[0]; side = t.face not in ('top', 'bottom')
            if p in ('body', 'hem_front', 'hem_back', 'left_hem', 'right_hem', 'left_arm', 'right_arm') or t.part in ('left_fore', 'right_fore'):
                if t.part == 'body.3':                                                 # the band the buttons are on
                    return (tone(BRASS, 6.5) if side and t.face == 'front' and t.fy % 3 == 1 and t.fx == 0 else 0.04 if t.fx == 0 else -0.06)
                c = f.px[t.u, t.v]
                if side and stripe(t):
                    L = (0.30 * c[0] + 0.59 * c[1] + 0.11 * c[2]) / 255.0
                    return at(warm, min(1.0, L * 1.02 + 0.04))
                if p.endswith(('hem', 'front', 'back')) and side and t.fy == t.fh - 1:
                    return -0.14
            if t.part in ('left_fore.1', 'right_fore.1'):
                return blend(f.px[t.u, t.v], at(warm, 0.62), 0.55) if side else ((10, 8, 14, 255) if t.face == 'bottom' else None)
            if p in ('cap_b', 'cap_c', 'cap_d') or t.part == 'cap.1':
                if side and (t.fy + {'cap': 0, 'cap_b': 1, 'cap_c': 0, 'cap_d': 1}[p]) % 4 in (0, 1):
                    c = f.px[t.u, t.v]; L = (0.30 * c[0] + 0.59 * c[1] + 0.11 * c[2]) / 255.0
                    return at(tones(*(('3a343c',) + pale), n=14), min(1.0, L * 1.35 + 0.12))
            if t.part == 'cap':                                                       # the turned up edge of the cap
                return blend(f.px[t.u, t.v], at(tones(*(('3a343c',) + pale), n=14), 0.72), 0.75) if side else None
            if p in ('left_shin', 'right_shin') and side:
                return -0.05 if t.fx == 0 else None
            if p in ('left_foot', 'right_foot') and t.face == 'top' and t.part.endswith('foot') and t.fy < 2:
                return at(warm, 0.55)
            if p == 'chair':
                if t.part == 'chair.1' and side and t.fy == t.fh - 1:
                    return tone(BRASS, 6.0 - (t.fx % 2) * 2.5)                         # the row of tacks
                if t.part == 'chair' and t.face == 'back':
                    x, y = t.fx - 6, t.fy
                    if (y % 5 == 2 and (x % 6 == (0 if y % 10 == 2 else 3))):
                        return tone(BRASS, 5.0)
                    if abs(((x + 60) % 6) - ((y + 3) % 10 if (y + 3) % 10 < 5 else 10 - (y + 3) % 10) * 0.6) < 0.5 and t.fx not in (0, t.fw - 1):
                        return -0.08
                if t.part == 'chair' and side and t.fy >= t.fh - 2:                     # torn off below: shreds of it
                    return 'clear' if t.fy == t.fh - 1 and _smooth(t.fx + 9, 4, 33 + k, 2) > 0.5 else -0.16
            if p in ('left_wing', 'right_wing') and t.part.endswith('wing') and side and t.fy == 0:
                return 0.10
            if t.part in ('left_wing.1', 'right_wing.1') and t.face == 'front':
                return tone(WOOD['walnut'], 5.0 - t.fy)
            if p.startswith('spring') and side:
                return None
            return None
        f.over(dress)
        def asleep(t):
            if t.part == 'head':
                if t.face == 'front':
                    x, y = t.lx, t.ly
                    if y > -5.2 and abs(x) > 2.8:
                        return -0.05                                                  # hollow cheeks
                    if y < -6.6 and int(y * 2) % 2 == 0:
                        return -0.05                                                  # wrinkles above
            if t.part == 'head.2':
                return 0.06 if t.face in ('front', 'top') else (-0.10 if t.face == 'bottom' else None)
            if t.part in ('left_lid', 'right_lid'):                                   # shut, and grown shut: a line of lashes, and below it the bags of a hundred years
                if t.face == 'front':
                    return 0.09 if t.fy == 0 else blend(f.px[t.u, t.v], (92, 60, 92, 255), 0.45)
                if t.face == 'bottom':
                    return -0.2
            if t.part in ('left_lid.1', 'right_lid.1'):                               # brows
                return at(tones('504f56', '9d9b99', 'dedad0', n=10), 0.75 if t.face == 'top' else 0.55 - 0.1 * (t.fx % 2))
            if t.part.startswith('jaw') and t.face == 'top':
                return (9, 7, 12, 255)
            if t.part == 'head.1' and t.face in ('front', 'bottom'):
                return (14, 10, 16, 255) if t.face == 'bottom' else -0.10
            return None
        f.over(asleep)
        def lashes(t):
            if t.part in ('left_lid', 'right_lid') and t.face == 'front' and t.fy == t.fh - 1:
                return (34, 26, 36, 255)
            return None
        f.over(lashes)
        def dust(t):                                                                  # it has lain down wherever something looks up
            if t.ny < -0.55 and t.part.split('.')[0] not in ('head', 'neck', 'left_finger0', 'spring0', 'spring1', 'spring2'):
                n = _smooth(int(t.x * 1.0) + 40, int(t.z * 1.0) + 40, 51, 3)
                return blend(f.px[t.u, t.v], (170, 164, 158, 255), 0.22 + 0.30 * n)
            return None
        f.over(dust)
        f.save('entity/hotel_oversleeper_%d.png' % k)

# ------------------------------------------------------------------------------------------------ an arm out of the wall
@mob
def neighbour():
    for name, sleeve, cuff in (('hotel_neighbour', ('07070b', '101018', '1c1c28', '2d2d3c', '454558', '66667a'), ('6a6a78', '9a99a2', 'c5c3c4', 'e6e3dd', 'faf7ee')),):
        f = Form.read(U, 'Arm')
        f.lay('.*', Stuff(('2a2429', '4c4145', '75676a', '9c8c89', 'c0b0a6', 'dccfc0', 'f0e6d6'), n=18, round=0.70, contrast=1.05, grain=(1.6, 0.04), rise=0.0, shade=0.34, lift=0.0))
        f.lay(['upper', 'fore$'], Stuff(sleeve, n=16, round=0.6, contrast=1.05, grain=(2.4, 0.06), rise=0.0, shade=0.30, lift=0.03)); f.lay(r'fore\.1', Stuff(cuff, n=12, round=0.5, contrast=1.0, grain=(2.0, 0.03), rise=0.0, shade=0.28, lift=0.04))
        f.paint()
        def hand(t):
            if t.part == 'fore.1':
                if t.face == 'front':
                    return (8, 6, 10, 255) if 0 < t.fx < t.fw - 1 and 0 < t.fy < t.fh - 1 else None
                if t.face == 'left' and t.fx == 1 and t.fy == 3:
                    return tone(BRASS, 8.5)
            if t.part.startswith('tip') or t.part == 'thumb_b':
                if t.face == 'top' and t.lz < -2.0:
                    return blend(f.px[t.u, t.v], (232, 214, 206, 255), 0.55)           # the nail
                if t.face == 'front':
                    return 0.04
            if t.part.startswith('finger') and t.face == 'top' and t.fy == t.fh - 1:
                return 0.06                                                           # knuckles
            return None
        f.over(hand)
        f.save('entity/%s.png' % name)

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

@mob
def giant():
    import form
    old = form.LIGHT
    # ------------------------------------------------ the head. He lies on his back: what looks to the ceiling is his face, and there the light comes from
    form.LIGHT = np.array([-0.22, -0.30, -0.93]) / np.linalg.norm([-0.22, -0.30, -0.93])
    f = Form.read(U, 'GiantHead')
    skin = Stuff(GSKIN, n=26, round=0.72, contrast=1.05, grain=(8.0, 0.05), rise=0.0, shade=0.40, lift=-0.02)
    f.lay('.*', skin)
    f.lay(['nose', 'left_wing', 'right_wing', 'left_cheek', 'right_cheek'], skin.but(ramp=('1c1016', '3a2028', '5e3438', '864c48', 'a96a5e', 'c68c78', 'dcae96', 'eeceb6', 'f8e4d0'), n=26, round=0.85))
    f.lay(['left_ear', 'right_ear'], skin.but(ramp=('180e14', '321c24', '523034', '76463f', '98645a', 'b48474', 'cda48e', 'e0c2aa'), n=24))
    f.lay(['left_lid', 'right_lid', 'left_bag', 'right_bag'], skin.but(ramp=('1a1018', '34222e', '523a46', '745660', '96767a', 'b49894', 'ceb8ac'), n=24, round=0.8))
    hair = Stuff(('1c1a20', '38353a', '5a5654', '7f7a74', 'a49d90', 'c6bfac', 'e2dcc8', 'f6f1e0'), n=26, round=0.45, contrast=0.95, grain=strands(0.23), rise=0.0, shade=0.30, lift=0.0)
    f.lay(['beard', 'beard_b', 'beard_c'], hair)
    f.lay(['left_moustache', 'right_moustache', 'left_moustache_b', 'right_moustache_b', 'left_moustache_c', 'right_moustache_c'], hair.but(grain=strands(0.22, along=0), round=0.7, lift=0.03))
    f.lay(['left_brow', 'right_brow'], hair.but(grain=strands(0.24, along=0, way=5.0), round=0.6, lift=-0.06))
    f.lay(['upper_teeth', 'lower_teeth'], Stuff(('3a2a1c', '6a5236', '9a7f56', 'c4aa7a', 'e2d0a4', 'f5ead0'), n=22, round=0.45, contrast=0.8, grain=None, rise=0.0, shade=0.10, lift=0.02))
    f.lay(['left_eye', 'right_eye'], Stuff(('5a4a48', '8c7c74', 'b8aa9a', 'd8ceba', 'f0e8d6'), n=20, round=0.8, contrast=0.8, grain=None, rise=0.0, shade=0.30))
    wool = Stuff(('100818', '241440', '3e2662', '5a3e84', '7a5ca0', 'a084c2', 'ccb6e0'), n=26, round=0.62, contrast=1.0, grain=(11.0, 0.07), rise=0.0, shade=0.36, lift=0.02)
    f.lay(['cap', 'cap_b', 'cap_c', 'cap_d'], wool)
    f.lay('pompon', Stuff(('4a4038', '7a6c5c', 'a8987f', 'cdbd9f', 'e6d9bf', 'f8f0de'), n=24, round=0.9, contrast=1.05, grain=(3.4, 0.17), rise=0.0, shade=0.22, lift=0.05))
    f.paint()
    ring = {'cap.1': 0, 'cap_b': 7, 'cap_c': 3, 'cap_d': 9}
    def cloth_(t):
        side = t.face not in ('top', 'bottom')
        if t.part in ring:
            c = f.px[t.u, t.v]
            y = t.ly + ring[t.part] + 200 + 1.2 * math.sin((t.lx + t.lz) / 9.0)
            if side and int(y // 11) % 2 == 0:
                c = at(CREAM_, min(1.0, _lum(c) * 1.55 + 0.16))
            elif side and y % 11 < 1.0:
                c = moved(c, -0.05)
            # knitted: rows of little tongues
            k = (t.fx + (t.fy // 3) * 2) % 4
            c = moved(c, (-0.030 if k == 0 else 0.018 if k == 2 else 0.0) - (0.020 if t.fy % 3 == 2 else 0.0))
            # a patch where the moths have been, with stitches round it
            if t.part == 'cap.1' and t.face == 'front':
                px_, py_ = t.fx - 12, t.fy - 3
                if 0 <= px_ < 17 and 0 <= py_ < 15:
                    edge = px_ in (0, 16) or py_ in (0, 14)
                    return moved(tone(DYE['yellow'], 5.0 + ((px_ // 2 + py_ // 2) % 2) * 1.0), -0.05 if edge else 0.0)
                if (-2 <= px_ < 19 and -2 <= py_ < 17) and (px_ + py_) % 4 < 2 and (px_ in (-2, -1, 17, 18) or py_ in (-2, -1, 15, 16)):
                    return at(CREAM_, 0.80)
            return c
        if t.part == 'cap' and side:                                                  # the band: ribs, and it is turned up
            c = at(CREAM_, min(1.0, _lum(f.px[t.u, t.v]) * 1.45 + 0.14))
            r = t.fx % 5
            c = moved(c, (0.05, 0.03, 0.0, -0.07, -0.13)[r])
            return moved(c, -0.09) if t.fy >= t.fh - 2 else moved(c, 0.05) if t.fy < 1 else c
        if t.part == 'cap' and t.face == 'bottom':
            return -0.18
        return None
    f.over(cloth_)
    wavy = lambda x, a, b, c: a * math.sin(x / b + c)
    def face_(t):
        p, x, y = t.part, t.lx, t.ly
        base = p.split('.')[0]
        if p == 'head' and t.face == 'front':
            v = 0.0
            for y0, w, a in ((-56.0, 25.0, 1.1), (-53.0, 27.0, 0.9), (-50.4, 20.0, 0.8)):          # three long furrows over the brows
                d = y - (y0 + wavy(x, a, 7.0, y0) + abs(x) * 0.05)
                if abs(x) < w:
                    v += -0.17 if 0 <= d < 1 else 0.06 if -1 <= d < 0 else -0.05 if 1 <= d < 2 else 0.0
            if -48 < y < -40 and abs(abs(x) - 2.6 - (y + 48) * 0.05) < 0.7:                        # and two that stand between them
                v -= 0.16
            for s in (-1, 1):                                                                       # hollows of the eyes
                d = math.hypot((x - s * 15) / 13.5, (y + 36) / 9.5)
                if d < 1.0:
                    v -= 0.26 * (1.0 - d * 0.5)
            return float(v) if abs(v) > 0.004 else None
        if p == 'head.1' and t.face in ('left', 'right'):                                             # crow's feet, and a temple gone in
            z = t.lz
            v = 0.0
            for k in range(4):
                d = (y + 36.0) - (k - 1.5) * (2.0 + (z + 25.0) * 0.42)
                if -25 < z < -25 + 13 - abs(k - 1.5) * 2 and abs(d) < 0.6:
                    v -= 0.15
            d = math.hypot((z + 12) / 9.0, (y + 45) / 6.0)
            v -= max(0.0, 1.0 - d) * 0.12
            for (sz, sy, r) in ((-4, -30, 2.6), (4, -36, 1.8), (-12, -27, 1.6), (10, -28, 2.2)):            # the spots of old age
                if math.hypot(z - sz, (y - sy) * 1.2) < r:
                    v -= 0.07
            return float(v) if abs(v) > 0.004 else None
        if p == 'head.2':
            if t.face == 'bottom':
                return (7, 5, 9, 255)                                                               # the roof of the mouth: nothing but dark
            if t.face == 'front' and y > -11:
                return (12, 8, 12, 255) if y > -9.5 else -0.20
            return -0.05 if _hash(t.fx, t.fy, 71) > 0.80 else None                                   # stubble
        if base in ('left_lid', 'right_lid'):
            if t.face == 'front':
                fy, fx = t.fy, t.fx
                arc = 1.3 * ((fx - (t.fw - 1) / 2.0) / (t.fw / 2.0)) ** 2
                if fy == t.fh - 1:
                    return (22, 14, 20, 255)                                                        # shut, and grown shut
                if fy == t.fh - 2:
                    return (40, 26, 32, 255) if fx % 3 else -0.10
                if abs(fy - 2.0 - arc) < 0.6 or abs(fy - 5.0 - arc * 0.7) < 0.5:
                    return -0.13
                if abs(fy - 3.2 - arc) < 0.6:
                    return 0.05
            if t.face == 'bottom':
                return (24, 16, 22, 255)
            return None
        if base in ('left_eye', 'right_eye') and t.face == 'front':
            ex, ey = t.fx - (t.fw - 1) / 2.0, t.fy - (t.fh - 1) / 2.0 - 0.5
            d = math.hypot(ex, ey)
            if d < 2.1:
                return (6, 4, 7, 255)
            if d < 4.9:
                if math.hypot(ex + 1.6, ey + 1.8) < 1.0:
                    return (255, 250, 232, 255)
                return at(tones('2c1404', '6e3a0c', 'b0701c', 'dca23c', 'f4d47c', n=12), 0.30 + 0.40 * (d - 2.1) / 2.8 + 0.12 * (int(math.degrees(math.atan2(ey, ex)) / 24) % 2))
            if d < 5.7:
                return (34, 18, 14, 255)
            if abs(ex) > 6 and (int(ex * 1.7 + ey * 2.3) % 5 == 0):
                return blend(f.px[t.u, t.v], (150, 60, 54, 255), 0.40)                               # it has not been open for a long time
            return None
        if base in ('left_bag', 'right_bag') and t.face == 'front':
            return -0.14 if t.fy == t.fh - 1 or t.fy == 2 and 2 < t.fx < t.fw - 3 else 0.05 if t.fy == 0 else None
        if p == 'nose.1':
            if t.face == 'bottom':
                for s in (-1, 1):
                    d = math.hypot((t.lx - s * 5.0) / 3.4, (t.lz + 8.0) / 4.6)
                    if d < 1.0:
                        return (10, 6, 9, 255)
                    if d < 1.35:
                        return -0.12
            if t.face in ('front', 'left', 'right') and _hash(t.fx, t.fy, 77) > 0.955:
                return -0.08                                                                        # pores
            if t.face in ('front', 'left', 'right'):                                                  # and small veins
                g = math.sin(t.fx * 0.9 + math.sin(t.fy * 0.7) * 1.6)
                if g > 0.965 and t.fy > 3:
                    return blend(f.px[t.u, t.v], (140, 44, 50, 255), 0.45)
        if p == 'nose' and t.face == 'front':
            return -0.12 if t.fy in (1, 4) else None
        if base in ('left_wing', 'right_wing') and t.face == 'bottom':
            return -0.18
        if base in ('left_cheek', 'right_cheek') and t.face == 'front':
            d = math.hypot((t.fx - t.fw / 2.0) / 7.0, (t.fy - t.fh / 2.0) / 5.0)
            c = blend(f.px[t.u, t.v], (190, 84, 78, 255), max(0.0, 0.34 * (1.0 - d)))
            return moved(c, -0.05) if _hash(t.fx, t.fy, 79) > 0.90 else c
        if base in ('left_ear', 'right_ear'):
            if not p.endswith('.1') and t.face in ('left', 'right') and (t.nx > 0.5) == (t.x > 0):                        # the shell of the ear
                d = math.hypot((t.fx - t.fw / 2.0) / (t.fw / 2.0), (t.fy - t.fh / 2.0) / (t.fh / 2.0))
                d2 = math.hypot((t.fx - t.fw * 0.60) / (t.fw * 0.16), (t.fy - t.fh * 0.60) / (t.fh * 0.13))
                if d2 < 1.0:
                    return (30, 16, 20, 255)
                if d < 0.70:
                    return -0.17 + 0.10 * abs(math.sin(d * 7.0))
                if d < 0.88:
                    return 0.08
                if t.fy > t.fh * 0.35 and _hash(t.fx, t.fy // 3, 81) > 0.86:
                    return (150, 146, 142, 255)                                                      # hair grows out of it
            return None
        if base in ('upper_teeth', 'lower_teeth'):
            if t.face in ('top', 'bottom'):
                return 0.06 if (t.face == 'bottom') == (base == 'upper_teeth') else (60, 40, 30, 255)
            k = (t.fy + 0.5) / t.fh                                                                  # brown at the root and pale at the edge, evenly
            k = k if base == 'upper_teeth' else 1.0 - k
            c = at(tones('4a3018', '7a5a30', 'a8874e', 'cfb47c', 'eadcb0', 'f9f0d8', n=24), 0.10 + 0.85 * k)
            return moved(c, -0.08) if t.fx in (0, t.fw - 1) else moved(c, 0.03) if t.fx == 1 else c
        if p == 'jaw':
            if t.face == 'top':
                return (8, 6, 10, 255)
            return -0.06 if t.face == 'front' and _hash(t.fx, t.fy, 83) > 0.80 else None
        if p == 'jaw.1':                                                                              # the lip hangs
            return blend(f.px[t.u, t.v], (96, 52, 54, 255), 0.55) if t.face != 'top' or t.fy > 1 else (46, 26, 30, 255)
        return None
    f.over(face_)
    def frayed(t):
        base = t.part.split('.')[0]
        if base in ('beard', 'beard_b', 'beard_c'):
            if t.face == 'bottom':
                return 'clear'
            if t.face in ('front', 'back', 'left', 'right'):                                          # it ends in points
                long = 1 + int(7 * _hash(t.fx // 2, 5, 91 + len(t.part) * 3 + ord(t.part[-1])) * (1.4 if base == 'beard_c' else 1.0))
                if t.fy >= t.fh - long:
                    return 'clear'
                if t.fy >= t.fh - long - 2:
                    return -0.05
            if t.face == 'front' and t.part == 'beard_b' and _hash(t.fx // 3, t.fy // 4, 97) > 0.975:
                return (206, 188, 142, 255)                                                          # crumbs of some supper
        if base.endswith('_moustache_c') and t.face not in ('left', 'right') and t.part.startswith('left') and t.fx >= t.fw - int(3 * _hash(t.fy, 3, 95)):
            return 'clear' if t.face in ('front', 'back') else None
        if base in ('left_brow', 'right_brow') and t.face == 'front' and (t.fy == 0 or t.fy == t.fh - 1) and _hash(t.fx, t.fy, 99) > 0.55:
            return 'clear'
        return None
    f.over(frayed)
    f.save('entity/hotel_giant.png')
    # ------------------------------------------------ the arm: it is held out level, and the light comes from above
    form.LIGHT = old
    f = Form.read(U, 'GiantArm')
    skin = Stuff(GSKIN, n=26, round=0.70, contrast=1.05, grain=(5.0, 0.05), rise=0.0, shade=0.36, lift=0.0)
    f.lay('.*', skin)
    f.lay(['upper', 'fore$'], Stuff(('2c241f', '5a4c40', '8a7966', 'b3a288', 'd2c3a6', 'e8dcc2', 'f8f0de'), n=26, round=0.66, contrast=1.0, grain=folds_(0.075), rise=0.0, shade=0.32, lift=0.02))
    f.lay(r'fore\.1', Stuff(('100818', '241440', '3e2662', '5a3e84', '7a5ca0', 'a084c2', 'ccb6e0'), n=24, round=0.6, contrast=1.0, grain=(9.0, 0.05), rise=0.0, shade=0.26, lift=0.02))
    f.paint()
    def sleeve(t):
        if t.part in ('upper', 'fore') and t.face not in ('front', 'back'):
            a = math.atan2(t.lx, -t.ly) / math.pi * 8.0 + 0.5                                        # sixteen stripes, along the arm, and as wide on its edges as in the middle
            if int(math.floor(a)) % 2 == 0:
                return at(VIOLET_, min(1.0, _lum(f.px[t.u, t.v]) * 0.96))
            if a - math.floor(a) < 0.09:
                return -0.05
            return None
        if t.part == 'fore' and t.face == 'front' or t.part == 'upper' and t.face == 'back':
            return (12, 9, 13, 255)
        if t.part == 'fore.1':
            if t.face == 'front':
                e = min(t.fx, t.fy, t.fw - 1 - t.fx, t.fh - 1 - t.fy)
                return (9, 6, 10, 255) if e > 3 else None
            if t.face == 'back':
                return -0.10
            if t.face == 'left':                                                                     # a button as large as a plate
                d = math.hypot(t.fx - 7.0, t.fy - 21.0)
                if d < 5.2:
                    if (abs(abs(t.fx - 7.0) - 1.5) < 0.8 and abs(abs(t.fy - 21.0) - 1.5) < 0.8):
                        return tone(BRASS, 1.0)
                    return tone(BRASS, 8.0 if d > 4.2 and t.fx + t.fy < 28 else 3.6 if d > 4.2 else 6.0 - (t.fx + t.fy - 28) * 0.22)
            along = t.fy if t.face in ('top', 'bottom') else t.fx                                       # the seam at either end of the band
            if along in (2, 12) and (t.fx + t.fy) % 3 < 2:
                return 0.10
        return None
    f.over(sleeve)
    def hand(t):
        p = t.part
        if p == 'hand.1':                                                                           # the knuckles, a hill each
            near = min(abs(t.lx - x0) for x0 in (-14.4, -4.9, 4.7, 14.0))
            return 0.07 if near < 2.4 else -0.10 if near > 3.8 else None
        if p == 'hand' and t.face == 'top':
            v = 0.0
            for k, x0 in enumerate((-14.4, -4.9, 4.7, 14.0)):                                          # sinews from the wrist to the knuckles, and between them veins
                w = 1.0 - (t.lz + 36.0) / 40.0
                d = t.lx - x0 * (0.42 + 0.58 * w)
                v += 0.05 if abs(d) < 1.6 else -0.035 if abs(d) < 3.0 else 0.0
            c = moved(f.px[t.u, t.v], v)
            for x0, bend in ((-9.0, 2.2), (6.0, -2.6)):
                if abs(t.lx - x0 - bend * math.sin(t.lz * 0.16)) < 0.9:
                    c = blend(c, (92, 90, 120, 255), 0.30)
            for sx, sz, r in ((-6, -9, 1.9), (8, -14, 1.4), (-1, -20, 1.6), (13, -6, 1.7), (-13, -24, 1.4)):
                if math.hypot(t.lx - sx, t.lz - sz) < r:
                    c = moved(blend(c, (112, 72, 54, 255), 0.40), -0.01)
            return c
        if p == 'hand' and t.face == 'bottom':                                                          # the lines of the palm
            x, z = t.lx, t.lz
            v = 0.03
            for d in (z + 26 - 0.012 * (x - 8) ** 2, z + 19 + 0.25 * x, abs(x - 7 + 0.03 * (z + 18) ** 2) - 0.2 if z > -20 else 9):
                if abs(d) < 0.9:
                    v -= 0.17
            return float(v)
        base = p.split('.')[0]
        nail = base.startswith('tip') and p.endswith('.1') or p == 'thumb_b.1'
        if nail:
            if t.face == 'top':
                k = t.fy / max(1.0, t.fh - 1.0)                                                       # (the picture of a top has its front at its foot)
                c = at(tones('8a7258', 'b8a284', 'dccbaa', 'f0e6cc', 'fcf6e4', n=20), 0.70 + 0.14 * math.sin(k * 3.0) - (0.06 if t.fx % 2 else 0.0))
                return blend(c, (206, 140, 124, 255), 0.30) if k < 0.62 else c
            return (150, 128, 102, 255) if t.face == 'front' else (178, 154, 126, 255)
        if base.startswith(('finger', 'middle', 'tip', 'thumb')):
            if t.face == 'top':
                z = t.fh - 1 - t.fy                                                                  # from the tip backwards
                if base.startswith(('middle', 'tip')) and t.fy < 6 and t.fy % 2 == 1 or base in ('thumb_b',) and t.fy < 6 and t.fy % 2 == 1:
                    return -0.13                                                                    # the skin over a joint
                if base.startswith(('finger', 'thumb')) and z < 5:
                    return 0.06
                if base.startswith('finger') and 2 < t.fy < t.fh - 5 and _hash(t.fx, t.fy // 3, 107) > 0.92:
                    return -0.09
            if t.face == 'bottom':
                return -0.12 if t.fy in (3, 4) else 0.04
        return None
    f.over(hand)
    f.save('entity/hotel_giant_arm.png')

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
