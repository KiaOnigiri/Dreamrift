"""«The quiet hour»: whoever comes for things that need a quiet night, and what comes out of one of them. The Chill, who is cold himself and wants to sit by something warm; the moth that has tied a napkin
round its neck; the snail with a cottage on its back; and the chick that hatches from an egg out of a dream. Told as the others are (bed_form.py); quiet_mobs.py writes their forms and skins with theirs."""
import math
from bed_form import Model, SCALE, POSES
from px import rgb, mix
from tone import tones, blend
from skin import Skin, cols, plain, soft, cloth, fur, thread, plates, _hash, _smooth

CLEAR = (0, 0, 0, 0)
SIDES = ('right', 'front', 'left', 'back', 'top', 'bottom')
INK, DEEP = rgb('050409'), rgb('0e0b18')

# ================================================================== the Chill
# he is blue with cold to the bone; what he has about his shoulders is a sheet off somebody's line, frozen stiff
ICE = cols('26304a', '3c4d6e', '5a7196', '8099bb', 'a9c0d8', 'cfe0ec')
RAW = cols('4a3a5e', '6d5680', '9379a0', 'b79dbd')
LINEN = cols('4d5d7e', '7788a8', 'a2b3ca', 'c9d6e3', 'e6eef4', 'f8fcfd')
FROST = cols('b9d2e6', 'dcebf4', 'f6fcff')
CICLE = cols('7fa3c8', 'a9c8e2', 'd2e6f4', 'f4fbff')
m = Model('chill', 64, 64)
m.part('hips', None, (0, 12.2, 1.6))
m.box('hips', 'pelvis', (-2.5, -2, -1.5), (5, 3, 3), ICE, soft(3, 0.08))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'thigh_{side}', 'hips', (1.5 * s_, 0.6, 0), (-16, 0, 5 * s_))
    m.part(f'shin_{side}', f'thigh_{side}', (0, 5.8, 0), (24, 0, -7 * s_))
    m.part(f'foot_{side}', f'shin_{side}', (0, 5.0, 0.2), (-8, -14 * s_, 2 * s_))
    if s_ == 1:
        m.box('thigh_l', 'thigh', (-1, 0, -1), (2, 6, 2), ICE, plain)
        m.box('shin_l', 'knee', (-1.5, -1.2, -1.6), (3, 3, 3), ICE, plain, light=0.06, round=0.10)
        m.box('shin_l', 'shin', (-1, 0.6, -1), (2, 5, 2), ICE, plain, light=0.02)
        m.box('foot_l', 'foot', (-1.5, 0, -4.4), (3, 1, 6), ICE, plain, light=0.04)
    else:
        m.box('thigh_r', 'thigh_', (-1, 0, -1), (2, 6, 2), like='thigh', mirror=True)
        m.box('shin_r', 'knee_', (-1.5, -1.2, -1.6), (3, 3, 3), like='knee', mirror=True)
        m.box('shin_r', 'shin_', (-1, 0.6, -1), (2, 5, 2), like='shin', mirror=True)
        m.box('foot_r', 'foot_', (-1.5, 0, -4.4), (3, 1, 6), like='foot', mirror=True)
m.part('torso', 'hips', (0, -1.6, 0), (22, 0, 0))
m.box('torso', 'belly', (-2.5, -4, -1.5), (5, 4, 3), ICE, soft(3, 0.08), light=-0.04)
m.part('chest', 'torso', (0, -3.8, 0), (16, 0, 0))
m.box('chest', 'chest', (-3.5, -6, -2), (7, 6, 4), ICE, soft(3, 0.08))
# the sheet: over the shoulders, down the back to the knees, and held together in front with both hands
m.part('shawl', 'chest', (0, -6, 0.2))
m.box('shawl', 'yoke', (-5, -0.9, -3), (10, 2, 7), LINEN, cloth(3.0, 0.07), light=0.05, round=0.10)
m.part('back', 'shawl', (0, 0.7, 3.4), (-22, 0, 0))
m.box('back', 'back', (-5, 0, -0.5), (10, 13, 1), LINEN, cloth(3.0, 0.10))
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'side_{side}', 'shawl', (4.6 * s_, 0.6, 0.4), (-18, 0, -7 * s_))
    m.part(f'front_{side}', 'shawl', (3.0 * s_, 0.8, -2.7), (-26, 6 * s_, 5 * s_))
    if s_ == 1:
        m.box('side_l', 'side', (-0.5, 0, -3), (1, 10, 6), LINEN, cloth(3.0, 0.10), light=-0.02)
        m.box('front_l', 'front', (-2, 0, -0.5), (4, 9, 1), LINEN, cloth(3.0, 0.10), light=0.02)
    else:
        m.box('side_r', 'side_', (-0.5, 0, -3), (1, 10, 6), like='side', mirror=True)
        m.box('front_r', 'front_', (-2, 0, -0.5), (4, 9, 1), like='front', mirror=True)
m.part('neck', 'chest', (0, -5.8, -1.0), (26, 0, 0))
m.box('neck', 'neck', (-1, -3.4, -1), (2, 4, 2), ICE, plain, light=-0.06)
m.part('head', 'neck', (0, -3.0, -0.2), (-50, 0, 0))
m.box('head', 'skull', (-3.5, -6, -4), (7, 6, 7), ICE, soft(3, 0.06), round=0.08)
m.box('head', 'cheeks', (-3, -0.4, -3.6), (6, 1, 5), ICE, plain, light=-0.06)
m.box('head', 'brow', (-4, -5.2, -4.7), (8, 1, 2), FROST, plain, light=-0.05)
m.part('jaw', 'head', (0, 0.4, 0.6), (9, 0, 0))
m.box('jaw', 'jaw', (-2.5, 0, -4), (5, 2, 5), ICE, plain, light=0.02)
m.part('nose', 'head', (0, -3.0, -3.8), (-14, 0, 0))
m.box('nose', 'nose', (-1, 0, -2), (2, 2, 2), RAW, plain, light=0.06)
m.box('nose', 'drip', (-0.5, 1.8, -1.8), (1, 3, 1), CICLE, plain, light=0.10, grow=-0.14)
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'ear_{side}', 'head', (3.4 * s_, -3.4, -0.4), (0, 26 * s_, 6 * s_))
    if s_ == 1:
        m.box('ear_l', 'ear', (0, -1.5, 0), (1, 4, 3), RAW, plain, light=0.05)
    else:
        m.box('ear_r', 'ear_', (-1, -1.5, 0), (1, 4, 3), like='ear', mirror=True)
# his hair was wet when the wind got into it
for k, (x, z, lean, turn, big) in enumerate(((0.0, -2.6, -62, 0, 1), (2.3, -1.4, -66, 26, 1), (-2.3, -1.4, -66, -26, 1), (1.4, 1.2, -78, 14, 0), (-1.4, 1.2, -78, -14, 0), (0.0, 2.4, -92, 0, 0))):
    m.part(f'lock{k}', 'head', (x, -5.6, z), (lean, turn, 0))
    if k == 0:
        m.box('lock0', 'cicle', (-1, -4, -1), (2, 4, 2), CICLE, plain, light=0.02)
        m.box('lock0', 'point', (-0.5, -8, -0.5), (1, 4, 1), CICLE, plain, light=0.12)
    else:
        m.box(f'lock{k}', f'cicle{k}', (-1, -4, -1), (2, 4, 2), like='cicle', grow=0.0 if big else -0.18)
        m.box(f'lock{k}', f'point{k}', (-0.5, -8 if big else -7, -0.5), (1, 4, 1), like='point', grow=0.0 if big else -0.12)
# both arms about himself: each hand on the other shoulder
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'arm_{side}', 'chest', (3.9 * s_, -4.6, -0.6), (-38 if s_ == 1 else -30, 0, -10 * s_))
    m.part(f'fore_{side}', f'arm_{side}', (0, 6.6, 0), (-96, 62 * s_, (4 if s_ == 1 else 14) * s_))
    m.part(f'hand_{side}', f'fore_{side}', (0, 6.7, 0), (-10, 0, 0))
    if s_ == 1:
        m.box('arm_l', 'arm', (-1, 0, -1), (2, 7, 2), ICE, plain)
        m.box('fore_l', 'elbow', (-1.5, -1.2, -1.4), (3, 3, 3), ICE, plain, light=0.05, grow=-0.2)
        m.box('fore_l', 'fore', (-1, 0, -1), (2, 7, 2), ICE, plain, light=0.03)
        m.box('hand_l', 'hand', (-1.5, 0, -1), (3, 4, 2), RAW, plain, light=0.02)
    else:
        m.box('arm_r', 'arm_', (-1, 0, -1), (2, 7, 2), like='arm', mirror=True)
        m.box('fore_r', 'elbow_', (-1.5, -1.2, -1.4), (3, 3, 3), like='elbow', mirror=True, grow=-0.2)
        m.box('fore_r', 'fore_', (-1, 0, -1), (2, 7, 2), like='fore', mirror=True)
        m.box('hand_r', 'hand_', (-1.5, 0, -1), (3, 4, 2), like='hand', mirror=True)


@m.paint
def _(s, v):
    # eyes sunk so deep that there is no bottom to them; frost has settled on whatever is turned up
    for x, y, w, h in ((1, 2, 2, 2), (4, 2, 2, 2)):
        for i in range(w):
            for j in range(h):
                s.put('skull', 'front', x + i, y + j, INK)
    for x in (0, 3, 6):
        s.put('skull', 'front', x, 3, ICE[1])
    s.put('skull', 'front', 0, 2, ICE[1]); s.put('skull', 'front', 6, 2, ICE[1])
    s.put('skull', 'front', 1, 4, ICE[1]); s.put('skull', 'front', 2, 4, ICE[2]); s.put('skull', 'front', 5, 4, ICE[1]); s.put('skull', 'front', 4, 4, ICE[2])
    s.put('skull', 'right', 6, 2, DEEP); s.put('skull', 'right', 6, 3, DEEP); s.put('skull', 'left', 0, 2, DEEP); s.put('skull', 'left', 0, 3, DEEP)
    for f, k in (('right', 5), ('left', 1)):
        s.put('skull', f, k, 4, ICE[1]); s.put('skull', f, k, 5, ICE[1])                          # hollow cheeks
    for y in range(7):
        for x in range(7):
            q = _smooth(x, y, 5, 2.2)
            if q > 0.40: s.put('skull', 'top', x, y, FROST[2 if q > 0.6 else 1])
    for f in ('right', 'left', 'back'):
        for x in range(7):
            if _hash(x, ord(f[0]), 3) > 0.35: s.put('skull', f, x, 0, FROST[1])
            if _hash(x, ord(f[0]), 8) > 0.72: s.put('skull', f, x, 1, FROST[0])
    # teeth, above and below: they never meet for long
    for x in range(6):
        s.put('cheeks', 'front', x, 0, LINEN[5] if x % 2 == 0 else LINEN[3])
    for x in range(5):
        s.put('jaw', 'front', x, 0, LINEN[4] if x % 2 else LINEN[2])
        s.put('jaw', 'top', x, 4, LINEN[4] if x % 2 else LINEN[2])
        for y in range(4): s.put('jaw', 'top', x, y, DEEP)
    for y in range(5):
        for x in range(6): s.put('cheeks', 'bottom', x, y, DEEP if y else LINEN[4])
    # a beard of rime
    for x in range(5):
        if x != 2: s.put('jaw', 'front', x, 1, FROST[1 if x % 2 else 0])
    s.put('jaw', 'bottom', 1, 0, FROST[1]); s.put('jaw', 'bottom', 3, 0, FROST[0])
    # ribs one could count
    for f in ('front', 'back'):
        for y in (1, 3, 5):
            for x in range(7):
                if x == 3: continue
                s.put('chest', f, x, y, ICE[1] if x in (0, 6) else ICE[0] if f == 'front' and x in (2, 4) else ICE[1])
    for f in ('right', 'left'):
        for y in (1, 3, 5):
            for x in range(4): s.put('chest', f, x, y, ICE[1])
    s.put('belly', 'front', 2, 2, ICE[0])
    # the sheet: two stripes along its hem, and somebody's monogram; below it hangs in icicles
    stripe = rgb('7d93c4')
    for n, faces in (('back', ('front', 'back')), ('side', ('left', 'right')), ('front', ('front', 'back'))):
        for f in faces:
            fx, fy, fw, fh = s.faces(n)[f]
            for x in range(fw):
                for y in (fh - 6, fh - 4):
                    s.px[fx + x, fy + y] = blend(s.px[fx + x, fy + y], stripe, 0.62)
                deep = (3, 1, 2, 0, 3, 1, 0, 2, 3, 1)[(x + ord(n[0])) % 10]
                for k in range(3):
                    s.px[fx + x, fy + fh - 1 - k] = CLEAR if 2 - k >= deep else CICLE[3 if 2 - k == 0 else 2]
        for f in ('left', 'right', 'front', 'back'):
            if f in faces: continue
            fx, fy, fw, fh = s.faces(n)[f]
            for x in range(fw):
                for k in range(3): s.px[fx + x, fy + fh - 1 - k] = CLEAR
        fx, fy, fw, fh = s.faces(n)['bottom']
        for y in range(fh):
            for x in range(fw): s.px[fx + x, fy + y] = CLEAR
    s.stamp('back', 'back', 3, 2, 'a.a\naaa\na.a\na.a', {'a': rgb('8c9fcb', 220)})
    for x in range(10):
        for y in range(7):
            q = _smooth(x + 20, y, 9, 2.4)
            if q > 0.46: s.put('yoke', 'top', x, y, FROST[2 if q > 0.64 else 1])
    # hands and feet are raw; each finger by itself
    for f in ('front', 'back'):
        for x in range(3):
            s.put('hand', f, x, 3, RAW[3] if x % 2 == 0 else RAW[0]); s.put('hand', f, x, 2, RAW[2] if x % 2 == 0 else RAW[1])
    for x in range(3):
        s.put('foot', 'top', x, 5, RAW[3] if x % 2 == 0 else RAW[1]); s.put('foot', 'top', x, 4, RAW[2] if x % 2 == 0 else ICE[2]); s.put('foot', 'front', x, 0, RAW[2] if x % 2 == 0 else RAW[0])
    s.put('knee', 'front', 1, 1, RAW[3]); s.put('knee', 'front', 1, 0, RAW[2]); s.put('elbow', 'back', 1, 1, RAW[2])
    s.put('nose', 'front', 0, 0, RAW[3]); s.put('nose', 'top', 0, 1, FROST[2])
    for f in ('left', 'right'):
        for x, y in ((1, 1), (1, 2)): s.put('ear', f, x, y, RAW[1])
    # ice is seen through at its edges
    for n in ('cicle', 'point', 'drip'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    c = CICLE[3 if (x == 0 and f in ('front', 'left')) else 2 if (x + y) % 3 else 1]
                    s.px[fx + x, fy + y] = c[:3] + (255,)


def chill_rug(s):
    """What somebody has put about his shoulders, in grey: the game dips it in whatever dye it had."""
    g = Skin(s.w, s.h); g.boxes = dict(s.boxes); WOOL = cols('8f8f8f', 'b4b4b4', 'd2d2d2', 'ebebeb', 'ffffff')
    for n in ('yoke', 'back', 'side', 'front'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            flat = f in ('front', 'back', 'left', 'right')
            for y in range(fh):
                for x in range(fw):
                    if flat and n != 'yoke' and y >= fh - 2:
                        # a fringe
                        c = WOOL[3 if y == fh - 2 else 4] if x % 2 == 0 else CLEAR
                    else:
                        v = 2.0 + (0.9 if (x + y) % 2 else -0.4) + (_hash(x, y, 77 + ord(n[0])) - 0.5) * 1.2 + (0.8 if y == 0 else 0) - (0.7 if f == 'bottom' else 0)
                        if flat and n != 'yoke' and y in (fh - 5, fh - 4): v += 1.4
                        c = WOOL[max(0, min(4, int(round(v))))]
                    g.px[fx + x, fy + y] = c
        for f in SIDES:
            if n in ('back', 'front') and f in ('left', 'right') or n == 'side' and f in ('front', 'back') or f == 'bottom':
                fx, fy, fw, fh = s.faces(n)[f]
                for y in range(fh):
                    for x in range(fw):
                        if f == 'bottom' or y >= fh - 2: g.px[fx + x, fy + y] = CLEAR
    return g


m.more = {'rug': chill_rug}
SCALE['chill'] = 11
def _chill(kneels=0.0, basks=0.0, warm=0.0):
    """How he is held, in degrees: the same angles stand in ThingFolk.ChillModel."""
    b = basks * kneels
    return {'hips': {'move': (0, 5.6 * kneels, 2.0 * kneels)}, 'thigh_l': {'rot': (-66 * kneels + 9 * warm, 0, 8 * kneels)}, 'thigh_r': {'rot': (-66 * kneels + 9 * warm, 0, -8 * kneels)}, 'shin_l': {'rot': (96 * kneels - 16 * warm, 0, 0)},
        'shin_r': {'rot': (96 * kneels - 16 * warm, 0, 0)}, 'foot_l': {'rot': (-20 * kneels, 0, 0)}, 'foot_r': {'rot': (-20 * kneels, 0, 0)}, 'arm_l': {'rot': (-26 * kneels - 48 * b, 0, -6 * kneels)}, 'arm_r': {'rot': (-26 * kneels - 48 * b, 0, 6 * kneels)},
        'fore_l': {'rot': (58 * kneels + 22 * b, -34 * kneels - 30 * b, 0)}, 'fore_r': {'rot': (58 * kneels + 22 * b, 34 * kneels + 30 * b, 0)}, 'jaw': {'rot': (13 * (1 - warm), 0, 0)}, 'back': {'rot': (-8 * kneels, 0, 0)},
        'front_l': {'rot': (-18 * kneels, 0, 0)}, 'front_r': {'rot': (-18 * kneels, 0, 0)}, 'torso': {'rot': (-19 * warm, 0, 0)}, 'chest': {'rot': (-14 * warm, 0, 0)}, 'neck': {'rot': (10 * kneels + 12 * warm, 0, 0)}, 'head': {'rot': (14 * warm, 0, 0)}}


POSES['chill'] = [{}, _chill(1), _chill(1, 1), _chill(0, 0, 1)]


# ================================================================== the moth that eats
# stuffed like a chair, and patterned like the curtains it has lived on; it has tied a napkin round its neck, and means to stay for the pudding
PELT = cols('2c2019', '48362a', '6c5441', '947a5e', 'bba283', 'dcc9ab', 'f3e8d3')
MANE = cols('6a5542', '937b60', 'bfa684', 'e2d1b2', 'f7eeda')
ROSE = cols('4b2430', '7a3f48', 'a9656a', 'cf9390', 'e9c1b6')
CHECK = cols('b8bcc4', 'dfe2e4', 'f8f8f4')
t = Model('moth', 64, 64)
t.part('body', None, (0, 15, 0))
t.box('body', 'thorax', (-3, -3, -3), (6, 6, 6), PELT, fur(2, 0.12), round=0.14, light=0.04)
t.part('mane', 'body', (0, -0.2, -2.6), (-8, 0, 0))
t.box('mane', 'mane', (-4, -4, -1.5), (8, 7, 3), MANE, fur(2, 0.18), round=0.16)
t.box('mane', 'mane2', (-3.5, -3.4, -2.6), (7, 6, 1), MANE, fur(2, 0.18), light=0.06, round=0.12)
t.part('head', 'body', (0, 0.2, -4.6), (10, 0, 0))
t.box('head', 'head', (-2.5, -2.5, -3.6), (5, 5, 4), PELT, fur(2, 0.12), light=0.03, round=0.08)
t.box('head', 'eye', (1.2, -2.2, -4.2), (2, 3, 3), PELT, plain)
t.box('head', 'eye_', (-3.2, -2.2, -4.2), (2, 3, 3), like='eye', mirror=True)
t.box('head', 'snout', (-1.5, 0.6, -4.4), (3, 2, 2), MANE, fur(2, 0.12), light=0.04)
t.part('tongue', 'head', (0, 2.2, -3.8), (-24, 0, 0))
t.box('tongue', 'tongue', (-0.5, 0, -0.5), (1, 3, 1), ROSE, plain, grow=-0.12)
t.part('tongue2', 'tongue', (0, 2.8, 0), (52, 0, 0))
t.box('tongue2', 'tongue2', (-0.5, 0, -0.5), (1, 3, 1), ROSE, plain, light=0.06, grow=-0.16)
for s_, side in ((1, 'l'), (-1, 'r')):
    t.part(f'horn_{side}', 'head', (1.0 * s_, -2.4, -2.6), (-44, -30 * s_, 0))
    if s_ == 1:
        t.box('horn_l', 'horn', (-1.5, 0, -8), (4, 0, 8), PELT, plain)
    else:
        t.box('horn_r', 'horn_', (-2.5, 0, -8), (4, 0, 8), like='horn', mirror=True)
# the napkin: tucked in under the chin, and knotted behind with two ears to it
t.part('napkin', 'body', (0, 1.6, -5.4), (-14, 0, 0))
t.box('napkin', 'napkin', (-3, 0, 0), (6, 6, 0), CHECK, plain)
t.part('knot', 'mane', (0, -3.6, 0.4), (28, 0, 0))
t.box('knot', 'knot', (-4, -3, 0), (8, 3, 0), CHECK, plain)
# a belly in three rolls
t.part('belly_a', 'body', (0, 0.2, 2.6), (-14, 0, 0))
t.box('belly_a', 'belly_a', (-3.5, -3, 0), (7, 6, 4), PELT, fur(2, 0.12), round=0.14, light=0.06)
t.part('belly_b', 'belly_a', (0, 0.2, 3.7), (-10, 0, 0))
t.box('belly_b', 'belly_b', (-3, -2.5, 0), (6, 5, 4), PELT, fur(2, 0.12), round=0.14, light=0.02)
t.part('belly_c', 'belly_b', (0, 0.2, 3.6), (-10, 0, 0))
t.box('belly_c', 'belly_c', (-2, -1.5, 0), (4, 3, 3), PELT, fur(2, 0.12), round=0.10, light=-0.02)
for s_, side in ((1, 'l'), (-1, 'r')):
    t.part(f'wing_{side}', 'body', (2.0 * s_, -2.8, -1.2))
    t.part(f'hind_{side}', 'body', (2.0 * s_, -2.5, 1.2))
    if s_ == 1:
        t.box('hind_l', 'hind', (0, 0, -2), (12, 0, 12), ROSE, plain)
        t.box('wing_l', 'wing', (0, 0, -6), (17, 0, 13), PELT, plain)
    else:
        t.box('hind_r', 'hind_', (-12, 0, -2), (12, 0, 12), like='hind', mirror=True)
        t.box('wing_r', 'wing_', (-17, 0, -6), (17, 0, 13), like='wing', mirror=True)
for k, z in enumerate((-2.2, -0.2, 1.8)):
    for s_, side in ((1, 'l'), (-1, 'r')):
        first = k == 0 and s_ == 1
        t.part(f'leg{k}_{side}', 'body', (2.2 * s_, 2.4, z), (0, (-24 + 24 * k) * -s_, 40 * s_))
        t.part(f'shin{k}_{side}', f'leg{k}_{side}', (3.6 * s_, 0, 0), (0, 0, 62 * s_))
        if first:
            t.box('leg0_l', 'leg', (0, -0.5, -0.5), (4, 1, 1), PELT, plain, light=-0.04, grow=-0.1)
            t.box('shin0_l', 'shin', (0, -0.5, -0.5), (4, 1, 1), PELT, plain, light=0.02, grow=-0.18)
        else:
            t.box(f'leg{k}_{side}', f'leg{k}{side}', (0 if s_ > 0 else -4, -0.5, -0.5), (4, 1, 1), like='leg', mirror=s_ < 0, grow=-0.1)
            t.box(f'shin{k}_{side}', f'shin{k}{side}', (0 if s_ > 0 else -4, -0.5, -0.5), (4, 1, 1), like='shin', mirror=s_ < 0, grow=-0.18)


def _wingful(s, n, shape, paint):
    """A wing seen from above and from below: shape(x, y) says whether it is there, paint(x, y, edge) of what colour."""
    for f in ('top', 'bottom'):
        fx, fy, fw, fh = s.faces(n)[f]
        for y in range(fh):
            for x in range(fw):
                # y here counts from the front of the wing back, x from the body out
                yy = fh - 1 - y
                if not shape(x, yy):
                    s.px[fx + x, fy + y] = CLEAR
                    continue
                edge = not (shape(x + 1, yy) and shape(x, yy + 1) and shape(x, yy - 1))
                c = paint(x, yy, edge)
                s.px[fx + x, fy + y] = c if f == 'top' else blend(c, PELT[1], 0.42)


@t.paint
def _(s, v):
    for f in SIDES:
        fx, fy, fw, fh = s.faces('eye')[f]
        for y in range(fh):
            for x in range(fw): s.px[fx + x, fy + y] = INK if (x + y) % 2 else DEEP
    s.put('eye', 'front', 0, 0, rgb('8f8aa0')); s.put('eye', 'left', 1, 0, rgb('5d5870')); s.put('eye', 'top', 1, 1, rgb('4a4558'))
    # rolls of the belly: a light edge to each, and a dark crease before the next
    for n in ('belly_a', 'belly_b', 'belly_c'):
        for f in ('right', 'left', 'top', 'bottom'):
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    along = x if f == 'left' else fw - 1 - x if f == 'right' else fh - 1 - y
                    if along == 0: s.px[fx + x, fy + y] = PELT[1]
                    elif along == 1 and _hash(x, y, 4) > 0.3: s.px[fx + x, fy + y] = MANE[3 if f == 'top' else 2]
    # the mane ends in tufts
    for f in ('front', 'back', 'left', 'right'):
        fx, fy, fw, fh = s.faces('mane')[f]
        for x in range(fw):
            if _hash(x, ord(f[0]), 21) > 0.5: s.px[fx + x, fy] = CLEAR
            if _hash(x, ord(f[0]), 22) > 0.5: s.px[fx + x, fy + fh - 1] = CLEAR
    for f in ('top', 'bottom'):
        fx, fy, fw, fh = s.faces('mane')[f]
        for x in range(fw):
            for y in range(fh):
                if (x + y) % 3 == 0: s.px[fx + x, fy + y] = MANE[1]
    # feelers like two feathers
    for f in ('top', 'bottom'):
        fx, fy, fw, fh = s.faces('horn')[f]
        for y in range(fh):
            for x in range(fw):
                yy = fh - 1 - y                                              # 0 at the tip
                wide = 1 if yy < 1 else 2
                off = abs(x - 1.5)
                s.px[fx + x, fy + y] = MANE[2] if x == 1 else (PELT[4] if (yy + x) % 2 == 0 else CLEAR) if off <= wide and yy < 7 else CLEAR
    # the napkin: white with a red check, a corner of it hangs down
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('napkin')[f]
        for y in range(fh):
            for x in range(fw):
                off = abs(x - 2.5)
                there = off < 3.2 - max(0, y - 1) * 0.66
                c = CHECK[2 if (x + y) % 2 == 0 else 1]
                if x in (1, 4) or y in (1, 4): c = blend(c, rgb('b8323a'), 0.55 if (x in (1, 4)) != (y in (1, 4)) else 0.86)
                s.px[fx + x, fy + y] = c if there else CLEAR
        fx, fy, fw, fh = s.faces('knot')[f]
        rows = ['##....##', '.##..##.', '...##...']
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = CLEAR if rows[y][x] == '.' else rgb('b8323a') if y == 2 else CHECK[2 if (x + y) % 2 else 1]
    # and it has been at something already
    s.put('snout', 'front', 0, 1, rgb('c9d47a')); s.put('snout', 'front', 2, 0, rgb('a8bf5a'))

    # forewings: a curtain gathered at the rod, two scalloped bands, a great eye, and a fringe
    def fore(x, y):
        if x < 0 or y < 0 or x > 16 or y > 12: return False
        front = max(0.0, 4.2 - x * 0.62) if x < 7 else max(0.0, (x - 13) * 0.9)
        back = 5.5 + x * 0.52 if x < 12 else 11.8 - (x - 12) * 1.15
        return front <= y <= back
    def forec(x, y, edge):
        far = math.hypot(x, (y - 4.0) * 1.15)
        e = math.hypot(x - 10.0, y - 6.0)
        c = PELT[4 if (x + int(_hash(0, y, 2) * 2)) % 3 else 5]
        w = math.sin(math.atan2(y - 4.0, x + 0.01) * 9.0) * 0.55
        if 5.0 < far + w < 6.4: c = PELT[2]
        if 6.4 <= far + w < 7.2: c = PELT[6]
        if 13.4 < far + w < 14.6: c = ROSE[2]
        if 14.6 <= far + w: c = PELT[3]
        if far < 3: c = PELT[3]
        if e < 3.0: c = PELT[1]
        if e < 2.4: c = MANE[3]
        if e < 1.6: c = INK
        if abs(x - 9.4) < 0.7 and abs(y - 5.2) < 0.7: c = rgb('c9c3d8') if e < 1.6 else c
        if edge: c = MANE[4 if (x + y) % 2 else 2]
        return c
    _wingful(s, 'wing', fore, forec)

    def hind(x, y):
        if x < 0 or y < 0 or x > 11 or y > 11: return False
        return math.hypot((x - 3.6) / 8.4, (y - 5.0) / 6.6) < 1.0 and y >= x * 0.18 - 0.5
    def hindc(x, y, edge):
        far = math.hypot(x, y - 3.0)
        c = ROSE[3 if (x + y) % 3 else 4]
        if 5.2 < far < 6.8: c = ROSE[0]
        if 6.8 <= far < 7.8: c = ROSE[2]
        if far < 2.4: c = ROSE[1]
        if edge: c = MANE[4 if (x + y) % 2 else 2]
        return c
    _wingful(s, 'hind', hind, hindc)


SCALE['moth'] = 12
_fly = {'wing_l': {'rot': (0, 14, -14)}, 'wing_r': {'rot': (0, -14, 14)}, 'hind_l': {'rot': (0, -10, -8)}, 'hind_r': {'rot': (0, 10, 8)}}
_sit = {'wing_l': {'rot': (8, -58, 24)}, 'wing_r': {'rot': (8, 58, -24)}, 'hind_l': {'rot': (0, -52, 14)}, 'hind_r': {'rot': (0, 52, -14)}, 'head': {'rot': (26, 0, 0)}, 'tongue2': {'rot': (-40, 0, 0)}, 'body': {'rot': (10, 0, 0), 'move': (0, 3, 0)}}
POSES['moth'] = [_fly, _sit]


# ================================================================== the snail that has brought its house along
# a cottage rolled up into a shell: shingles along its back, plaster at its sides, and a round window with somebody's lamp in it. When it is frightened it goes in, and shuts the shutters
SLUG = cols('31362c', '4c5341', '70775a', '979d79', 'bdc299', 'dfe2c0')
SHINGLE = cols('3f1b1d', '642c2b', '8b4438', 'b0614c', 'd08a6c', 'e6b190')
PLASTER = cols('7d6c5c', 'a89680', 'ccbca0', 'e6dac0', 'f7efdc')
TIMBER = cols('2d1c13', '4a2f1e', '6b4529', '8f6239')
LAMP = cols('5a2f10', 'b56a1c', 'f2ab3c', 'ffdc82', 'fff6cf')
n_ = Model('snail', 96, 64)
n_.part('rear', None, (0, 24, 6))
n_.box('rear', 'rear', (-3, -3, 0), (6, 3, 5), SLUG, soft(3, 0.10), light=-0.02)
n_.part('tip', 'rear', (0, 0, 4.6))
n_.box('tip', 'tip', (-2, -2, 0), (4, 2, 5), SLUG, soft(3, 0.10))
n_.part('tip2', 'tip', (0, 0, 4.6))
n_.box('tip2', 'tip2', (-1, -1, 0), (2, 1, 3), SLUG, plain)
n_.part('mid', None, (0, 24, 0))
n_.box('mid', 'mid', (-3.5, -4, -2), (7, 4, 8), SLUG, soft(3, 0.10))
n_.part('fore', None, (0, 24, -2))
n_.box('fore', 'fore', (-3, -4, -6), (6, 4, 6), SLUG, soft(3, 0.10), light=0.02)
n_.part('neck', 'fore', (0, -1.8, -4.6), (-34, 0, 0))
n_.box('neck', 'neck', (-2.5, -2.5, -6), (5, 4, 7), SLUG, soft(3, 0.10), light=0.03, round=0.06)
n_.part('head', 'neck', (0, -0.6, -5.4), (40, 0, 0))
n_.box('head', 'head', (-3, -3, -5), (6, 5, 6), SLUG, soft(3, 0.10), light=0.05, round=0.08)
n_.part('lip', 'head', (0, 1.6, -3.6), (6, 0, 0))
n_.box('lip', 'lip', (-2, -0.2, -1.8), (4, 1, 3), SLUG, plain, light=-0.04)
for s_, side in ((1, 'l'), (-1, 'r')):
    n_.part(f'stalk_{side}', 'head', (1.7 * s_, -2.6, -2.8), (-10, 0, 20 * s_))
    n_.part(f'eye_{side}', f'stalk_{side}', (0, -5.6, 0))
    n_.part(f'feel_{side}', 'head', (1.7 * s_, 1.0, -4.8), (16, -18 * s_, 0))
    if s_ == 1:
        n_.box('stalk_l', 'stalk', (-0.5, -6, -0.5), (1, 6, 1), SLUG, plain, light=0.03)
        n_.box('eye_l', 'eye', (-1.5, -2.4, -1.6), (3, 3, 3), SLUG, plain, light=0.08)
        n_.box('feel_l', 'feel', (-0.5, -0.5, -3), (1, 1, 3), SLUG, plain, light=0.02, grow=-0.1)
    else:
        n_.box('stalk_r', 'stalk_', (-0.5, -6, -0.5), (1, 6, 1), like='stalk', mirror=True)
        n_.box('eye_r', 'eye_', (-1.5, -2.4, -1.6), (3, 3, 3), like='eye', mirror=True)
        n_.box('feel_r', 'feel_', (-0.5, -0.5, -3), (1, 1, 3), like='feel', mirror=True, grow=-0.1)
# the house: a wheel fourteen high, laid of three slabs; at each side a boss with the window in it
n_.part('shell', None, (0, 20.6, 2.2), (-7, 0, 0))
n_.part('wheel', 'shell', (0, -7.2, 0))
n_.box('wheel', 'tall', (-4, -7, -3), (8, 14, 6), PLASTER, plain)
n_.box('wheel', 'square', (-4, -5.5, -5.5), (8, 11, 11), PLASTER, plain, grow=0.01)
n_.box('wheel', 'long', (-4, -3, -7), (8, 6, 14), PLASTER, plain, grow=0.02)
for s_, side in ((1, 'l'), (-1, 'r')):
    n_.part(f'boss_{side}', 'wheel', (4.0 * s_, 0, 0))
    n_.part(f'shut_{side}', f'boss_{side}', (1.1 * s_, 0, -2.2))
    if s_ == 1:
        n_.box('boss_l', 'boss', (0, -3, -3), (1, 6, 6), TIMBER, plain)
        n_.box('shut_l', 'shutter', (0, -2, 0), (0, 4, 4), TIMBER, plain)
    else:
        n_.box('boss_r', 'boss_', (-1, -3, -3), (1, 6, 6), like='boss', mirror=True)
        n_.box('shut_r', 'shutter_', (0, -2, 0), (0, 4, 4), like='shutter', mirror=True)
# a chimney, and the porch over the door: out of the door comes its neck
n_.part('stack', 'wheel', (0, -6.4, 2.4), (9, 0, -5))
n_.box('stack', 'stack', (-1.5, -4, -1.5), (3, 4, 3), SHINGLE, plates(2, 0.12), light=-0.06)
n_.box('stack', 'hood', (-2, -4.8, -2), (4, 1, 4), PLASTER, plain, light=-0.1)
n_.part('porch', 'wheel', (0, -1.2, -6.2), (24, 0, 0))
n_.box('porch', 'porch', (-5, -1, -4), (10, 1, 5), SHINGLE, plain, light=0.04)
n_.part('door', 'wheel', (0, 1.0, -7.3))
n_.box('door', 'jamb', (-3.5, -1.4, 0), (7, 5, 1), TIMBER, plain)


@n_.paint
def _(s, v):
    # the body is wet, and speckled like a pebble; a pale hem runs along its foot
    for n in ('rear', 'tip', 'tip2', 'mid', 'fore', 'neck', 'head'):
        for f in ('left', 'right', 'top', 'front', 'back'):
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    h = _hash(x, y, 13 + ord(n[0]) + ord(f[0]))
                    if h > 0.86: s.px[fx + x, fy + y] = SLUG[1]
                    elif h < 0.09: s.px[fx + x, fy + y] = SLUG[5]
                    if n not in ('neck', 'head') and f != 'top' and y == fh - 1: s.px[fx + x, fy + y] = SLUG[4 if (x % 3) else 3]
    # eyes at the ends of its stalks: black, with a lid that hangs half over each. It is only half awake itself
    for f in SIDES:
        fx, fy, fw, fh = s.faces('eye')[f]
        for y in range(fh):
            for x in range(fw):
                if f == 'front': c = SLUG[4] if y == 0 else INK if y == 1 or x != 0 else DEEP
                elif f in ('left', 'right'):
                    front = x == 0 if f == 'left' else x == fw - 1
                    c = SLUG[4] if y == 0 else INK if front else SLUG[3 if y == 1 else 2]
                else: c = SLUG[4 if f == 'top' else 2]
                s.px[fx + x, fy + y] = c
    s.put('eye', 'front', 0, 1, rgb('8d92a4'))
    for x in range(1, 5): s.put('head', 'front', x, 4, SLUG[0])
    s.put('head', 'front', 1, 3, rgb('7fae4a')); s.put('head', 'front', 4, 4, rgb('a7cf62'))      # (somebody's lettuce)
    for x in range(4): s.put('lip', 'top', x, 2, rgb('b98a86')); s.put('lip', 'top', x, 1, rgb('8f5f62'))
    # the house. Along its rim shingles, row over row; its sides are plaster with the beam of the roof winding inwards
    for n in ('tall', 'square', 'long'):
        w, h, d = s.boxes[n][2:5]
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    if f in ('left', 'right'):
                        b = (x if f == 'left' else fw - 1 - x) + 0.5 - d / 2; a = y + 0.5 - h / 2
                        r = math.hypot(a, b); th = math.atan2(a, -b)
                        # a spiral of two turns, from the door in
                        q = (r - th / math.tau * 2.3 + 7.2) % 2.3 if r > 2.8 else 9
                        t = 3 - (0.9 if a > 1.5 else 0) + (_smooth(x, y, 41, 2.5) - 0.5) * 1.6 + (0.5 if a < -3 else 0)
                        c = PLASTER[max(0, min(4, int(round(t))))]
                        if r > 5.9: c = SHINGLE[2 if (int(th * 7) % 2) else 3]
                        elif q < 0.8 and r > 3.0: c = TIMBER[1 if a > 0 else 2]
                    else:
                        run = y if f in ('front', 'back') else y
                        row = (run + (1 if f == 'back' else 0)) // 2; low = (run + (1 if f == 'back' else 0)) % 2 == 1
                        col = (x + (row % 2) * 1) % 3
                        t = 2.7 + (0.9 if not low else -0.7) + (_hash((x + row % 2) // 3, row, 23) - 0.5) * 1.6 + {'top': 0.9, 'bottom': -1.4, 'back': -0.4}.get(f, 0) - (0.9 if col == 2 else 0)
                        c = SHINGLE[max(0, min(5, int(round(t))))]
                    s.px[fx + x, fy + y] = c
    # moss on the shady side of the roof
    for x, y in ((1, 1), (2, 1), (2, 2), (5, 4), (6, 4)):
        s.put('tall', 'top', x, y, rgb('6f8a4c' if x % 2 else '88a45e'))
    # the window: a round frame, a cross in it, and light behind
    for f in SIDES:
        fx, fy, fw, fh = s.faces('boss')[f]
        for y in range(fh):
            for x in range(fw):
                if f in ('left', 'right'):
                    r = math.hypot(x - 2.5, y - 2.5)
                    c = CLEAR if r > 3.3 else TIMBER[2 if y < 3 else 1] if r > 2.3 else TIMBER[1] if x == 3 or y == 3 else LAMP[3 if y < 3 else 2]
                    if r <= 2.3 and (x, y) == (1, 1): c = LAMP[4]
                else:
                    c = CLEAR if (x if fh == 1 or f in ('top', 'bottom') else y) in (0,) else TIMBER[1]
                s.px[fx + x, fy + y] = c
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces('shutter')[f]
        for y in range(fh):
            for x in range(fw):
                c = rgb('5f7f86') if y % 2 == 0 else rgb('48646c')
                if (x, y) in ((1, 1), (2, 1), (1, 2)): c = rgb('2c3f47')
                if (x, y) in ((0, 0), (3, 0), (0, 3), (3, 3)): c = CLEAR
                s.px[fx + x, fy + y] = c
    # the door it comes out of is dark
    for y in range(5):
        for x in range(7):
            s.put('jamb', 'front', x, y, TIMBER[2] if x in (0, 6) or y == 0 else INK)
    for f in ('top', 'front', 'left', 'right', 'back'):
        fx, fy, fw, fh = s.faces('porch')[f]
        for y in range(fh):
            for x in range(fw):
                t = 3.0 + (1.0 if y % 2 == 0 else -0.6) + (_hash((x + y // 2 % 2) // 2, y // 2, 27) - 0.5) * 1.8 - (0.8 if (x + (y // 2) % 2) % 3 == 2 else 0)
                s.px[fx + x, fy + y] = SHINGLE[max(0, min(5, int(round(t))))]
    for x in range(1, 3):
        for y in range(1, 3): s.put('hood', 'top', x, y, INK)


def snail_glow(s):
    """The lamp behind its window."""
    g = Skin(s.w, s.h); g.boxes = dict(s.boxes)
    for f in ('left', 'right'):
        fx, fy, fw, fh = s.faces('boss')[f]
        for y in range(fh):
            for x in range(fw):
                c = s.px[fx + x, fy + y]
                if c in LAMP: g.px[fx + x, fy + y] = c
    return g


n_.glow = snail_glow
SCALE['snail'] = 12
_in = {'neck': {'move': (0, -1.2, 8.6), 'rot': (28, 0, 0), 'scale': (0.9, 0.9, 0.7)}, 'head': {'rot': (-30, 0, 0), 'move': (0, 0, 1)}, 'fore': {'move': (0, 0, 4), 'scale': (1, 0.6, 0.6)}, 'rear': {'move': (0, 0, -4), 'scale': (1, 0.7, 0.6)}, 'stalk_l': {'rot': (8, 0, -14), 'scale': (1, 0.4, 1)}, 'stalk_r': {'rot': (8, 0, 14), 'scale': (1, 0.4, 1)}, 'mid': {'scale': (1, 0.5, 1)}, 'shell': {'move': (0, 3.2, -1)}, 'feel_l': {'show': False}, 'feel_r': {'show': False}}
POSES['snail'] = [{'shut_l': {'rot': (0, 125, 0)}, 'shut_r': {'rot': (0, -125, 0)}}, _in]


# ================================================================== the chick of the First Cockerel
# down of the colour of the sky a little before six, half its egg still on its head for a nightcap, and in its throat a very small sun
DOWN = cols('8a4f3a', 'c07a4a', 'e6a75e', 'f7cd82', 'fde8ae', 'fff8dc')
SHELL = cols('6f6a86', '9d98b2', 'c9c5d6', 'e8e5ec', 'fbfaf6')
HORNY = cols('8a4a16', 'c97a22', 'f0a836', 'ffd77a')
SUN = cols('d9641c', 'ff9a2e', 'ffc85a', 'fff0b0')
k_ = Model('chick', 32, 32)
k_.part('body', None, (0, 19.6, 0.2))
k_.box('body', 'body', (-3, -3, -2.6), (6, 5, 6), DOWN, fur(2, 0.12), round=0.16)
k_.box('body', 'bib', (-2, -2.2, -3.1), (4, 3, 1), DOWN, fur(2, 0.10), light=0.10)
k_.part('rump', 'body', (0, -1.6, 3.0), (32, 0, 0))
k_.box('rump', 'rump', (-1.5, -1, 0), (3, 2, 2), DOWN, fur(2, 0.14), light=0.05)
k_.part('head', 'body', (0, -2.4, -1.2))
k_.box('head', 'head', (-2.5, -5, -2.8), (5, 5, 5), DOWN, fur(2, 0.10), light=0.05, round=0.10)
k_.box('head', 'puff', (-3, -2.2, -2.2), (6, 2, 3), DOWN, fur(2, 0.12), light=0.08)
k_.part('beak', 'head', (0, -1.9, -2.6))
k_.box('beak', 'beak', (-1, -0.8, -1.8), (2, 1, 2), HORNY, plain, light=0.08)
k_.part('low', 'head', (0, -1.7, -2.6))
k_.box('low', 'low', (-1, -0.1, -1.4), (2, 1, 2), HORNY, plain, light=-0.06, grow=-0.14)
k_.part('cap', 'head', (0, -4.0, -0.2), (-7, 0, 7))
k_.box('cap', 'cap', (-3, -2.6, -3), (6, 4, 6), SHELL, soft(3, 0.05))
k_.box('cap', 'crown', (-2, -3.5, -2), (4, 1, 4), SHELL, soft(3, 0.05), light=0.05)
for s_, side in ((1, 'l'), (-1, 'r')):
    k_.part(f'wing_{side}', 'body', (3.0 * s_, -1.8, -0.8), (0, 0, -4 * s_))
    k_.part(f'leg_{side}', 'body', (1.4 * s_, 1.8, 0.4))
    if s_ == 1:
        k_.box('wing_l', 'wing', (0, 0, -1), (1, 3, 4), DOWN, fur(2, 0.14), light=-0.05)
        k_.box('leg_l', 'leg', (-0.5, 0, -0.5), (1, 3, 1), HORNY, plain, grow=-0.1)
        k_.box('leg_l', 'toes', (-1.5, 2.6, -2), (3, 0, 3), HORNY, plain)
    else:
        k_.box('wing_r', 'wing_', (-1, 0, -1), (1, 3, 4), like='wing', mirror=True)
        k_.box('leg_r', 'leg_', (-0.5, 0, -0.5), (1, 3, 1), like='leg', mirror=True, grow=-0.1)
        k_.box('leg_r', 'toes_', (-1.5, 2.6, -2), (3, 0, 3), like='toes', mirror=True)


@k_.paint
def _(s, v):
    # two black beads, wide apart; a spot of pink under each
    for f, x in (('front', 0), ('front', 4)):
        s.put('head', f, x, 2, INK); s.put('head', f, x, 3, INK)
    s.put('head', 'left', 0, 2, INK); s.put('head', 'left', 0, 3, INK); s.put('head', 'right', 4, 2, INK); s.put('head', 'right', 4, 3, INK)
    s.put('head', 'front', 0, 2, rgb('3a3550')); s.put('head', 'front', 4, 2, rgb('3a3550'))
    s.put('puff', 'front', 0, 0, rgb('f0916a')); s.put('puff', 'front', 5, 0, rgb('f0916a'))
    # the shell: chalk-white with specks like a starry sky, broken off in points
    for n in ('cap', 'crown'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    if _hash(x + 3, y, 31 + ord(f[0])) > 0.88: s.px[fx + x, fy + y] = rgb('59609a')
                    elif _hash(x, y + 5, 37 + ord(f[0])) > 0.95: s.px[fx + x, fy + y] = rgb('8f97c8')
    for f in ('right', 'front', 'left', 'back'):
        fx, fy, fw, fh = s.faces('cap')[f]
        for x in range(fw):
            sx = s.strip_x('cap', f, x)
            deep = (0, 1, 2, 1, 0, 1, 1, 2)[sx % 8]
            for q in range(deep): s.px[fx + x, fy + fh - 1 - q] = CLEAR
            if deep < 3: s.px[fx + x, fy + fh - 1 - deep] = SHELL[1]
    fx, fy, fw, fh = s.faces('cap')['bottom']
    for y in range(fh):
        for x in range(fw): s.px[fx + x, fy + y] = CLEAR
    # the sun shines through its throat
    for n, f, spots in (('bib', 'front', ((1, 0, 3), (2, 0, 3), (0, 1, 1), (1, 1, 2), (2, 1, 2), (3, 1, 1), (1, 2, 1), (2, 2, 1), (0, 0, 2), (3, 0, 2))), ('head', 'front', ((1, 4, 1), (2, 4, 2), (3, 4, 1)))):
        for x, y, c in spots: s.put(n, f, x, y, SUN[c])
    for x in range(4): s.put('bib', 'top', x, 0, SUN[2])
    for f in ('top', 'bottom'):
        fx, fy, fw, fh = s.faces('toes')[f]
        for y in range(fh):
            for x in range(fw):
                far = y
                s.px[fx + x, fy + y] = HORNY[2] if far == 0 and x == 1 or far == 1 or far == 2 and x != 1 else HORNY[1] if x == 1 and far == 2 else CLEAR
    for x, y in ((1, 2), (2, 2), (3, 2)): s.put('wing', 'left', x, y, DOWN[1])


def chick_glow(s):
    g = Skin(s.w, s.h); g.boxes = dict(s.boxes)
    for n, f in (('bib', 'front'), ('bib', 'top'), ('head', 'front')):
        fx, fy, fw, fh = s.faces(n)[f]
        for y in range(fh):
            for x in range(fw):
                if s.px[fx + x, fy + y] in SUN: g.px[fx + x, fy + y] = s.px[fx + x, fy + y]
    return g


k_.glow = chick_glow
SCALE['chick'] = 22
_peep = {'low': {'rot': (34, 0, 0)}, 'beak': {'rot': (-14, 0, 0)}, 'head': {'rot': (-20, 0, 0)}, 'wing_l': {'rot': (0, 0, -50)}, 'wing_r': {'rot': (0, 0, 50)}}
POSES['chick'] = [{}, _peep]
