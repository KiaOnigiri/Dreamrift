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
    for name, sleeve, cuff in (('hotel_neighbour', ('07070b', '101018', '1c1c28', '2d2d3c', '454558', '66667a'), ('6a6a78', '9a99a2', 'c5c3c4', 'e6e3dd', 'faf7ee')),
                               ('hotel_giant_arm', ('17141c', '3a343c', '8b8478', 'b9b1a2', 'e4ddcc'), ('2b3a5c', '4e6590', '8ba0c0'))):
        f = Form.read(U, 'Arm')
        f.lay('.*', Stuff(('2a2429', '4c4145', '75676a', '9c8c89', 'c0b0a6', 'dccfc0', 'f0e6d6'), n=18, round=0.70, contrast=1.05, grain=(1.6, 0.04), rise=0.0, shade=0.34, lift=0.0))
        f.lay(['upper', 'fore$'], Stuff(sleeve, n=16, round=0.6, contrast=1.05, grain=(2.4, 0.06), rise=0.0, shade=0.30, lift=0.03)); f.lay(r'fore\.1', Stuff(cuff, n=12, round=0.5, contrast=1.0, grain=(2.0, 0.03), rise=0.0, shade=0.28, lift=0.04))
        f.paint()
        def hand(t):
            if t.part == 'fore.1':
                if t.face == 'front':
                    return (8, 6, 10, 255) if 0 < t.fx < t.fw - 1 and 0 < t.fy < t.fh - 1 else None
                if name == 'hotel_neighbour' and t.face == 'left' and t.fx == 1 and t.fy == 3:
                    return tone(BRASS, 8.5)
            if name == 'hotel_giant_arm' and t.part in ('upper', 'fore') and t.face not in ('front', 'back') and t.fx % 3 == 0:
                return blend(f.px[t.u, t.v], (78, 101, 144, 255), 0.65)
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
