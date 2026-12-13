"""The second pass over the creatures: every skin painted again as lit cloth, fur, bone and stone, with faces one can read.
Run after the older tex*.py (they write the same files): python3 tools/tex8.py [names]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from px import rgb, mix, save
from skin import Skin, cols, cloth, fur, stone, soft, thread, plates, smoke, plain, _hash, _smooth

GOLD = cols('7a4a1e', 'b9742a', 'e8a93a', 'ffd966', 'fff6c8')
SAND = cols('6b5a34', '8a7748', 'b8a66e', 'dccf9c', 'f4ecc9')
K = rgb('0d0a14')
MADE = {}

def creature(f):
    MADE[f.__name__] = f
    return f

# ------------------------------------------------------------------ the Sleepless
@creature
def sleepless():
    s, eyes = Skin(64, 64), Skin(64, 64)
    robe = cols('0b0814', '140f28', '1f183c', '2c2354', '3d3372', '574b96')
    skin = cols('2e2a42', '4a4560', '6a6584', '8f8aa6', 'b5b0c6', 'd6d2e0')
    rope = cols('4a3a22', '6b5a34', '8a7748', 'b8a66e')
    # the head inside the hood: a gaunt pale face, everything else in shadow
    s.box('head', 0, 0, 8, 8, 8, robe, cloth(4), seed=3, light=-0.12)
    s.rect('head', 'front', 0, 0, 8, 8, skin, push=-0.05)
    s.stamp('head', 'front', 0, 0, '''
dddddddd
d......d
.ss..ss.
sBBssBBs
sBBssBBs
.ss..ss.
d..hh..d
dd.mm.dd
''', {'d': -0.45, 's': rgb('17122a'), 'B': GOLD[3], 'h': -0.25, 'm': rgb('1a1326')})
    for x, y in ((1, 3), (5, 3)):
        s.put('head', 'front', x, y, GOLD[4])
    s.put('head', 'front', 3, 5, skin[1]); s.put('head', 'front', 4, 5, skin[1])     # the hollow of the nose
    for x in (2, 4):                                                                    # a mouth sewn shut
        s.put('head', 'front', x, 7, skin[4])
    for (x, y) in ((1, 3), (2, 3), (1, 4), (2, 4), (5, 3), (6, 3), (5, 4), (6, 4)):
        eyes.glow_from(s, 'head', 'front', x, y)
    # the hood
    s.box('hood', 32, 0, 8, 8, 8, robe, cloth(5, 0.12), seed=5, light=0.04)
    opening = ['.oooooo.', 'oo....oo', 'o......o', 'o......o', 'o......o', 'o......o', 'o......o', 'oo....oo']
    for y, row in enumerate(opening):
        for x, ch in enumerate(row):
            if ch == '.' and y > 0:
                s.put('hood', 'front', x, y, (0, 0, 0, 0))
            elif ch == 'o' and y > 0 and 0 < x < 7:
                s.tone('hood', 'front', x, y, 0.16)                                    # the lit rim of the opening
    for x in range(8):
        s.tone('hood', 'front', x, 0, 0.10)
    s.stamp('hood', 'back', 2, 1, '''
.ll.
l..l
....
.dd.
''', {'l': 0.10, 'd': -0.3})                                                           # the fold where the hood hangs behind
    # the robe
    s.box('body', 0, 16, 8, 13, 4, robe, cloth(3.2, 0.13), seed=7)
    s.band('body', 0, 1, robe, push=0.12)                                              # the collar
    s.band('body', 7, 1, rope)
    s.stamp('body', 'front', 2, 8, '''
r.
r.
rr
''', {'r': rope[2]})
    # nights without sleep, scratched on the breast: four strokes and one across them
    s.stamp('body', 'front', 1, 2, '''
l.l.l.l
l.l.lxl
l.lxl.l
lxl.l.l
''', {'l': skin[2], 'x': skin[4]})
    for arm, u in (('right_arm', 24), ('left_arm', 36)):
        s.box(arm, u, 16, 3, 15, 3, robe, cloth(2.5, 0.12), seed=11 if u == 24 else 13)
        s.band(arm, 11, 4, skin, push=-0.02)                                           # a long thin hand
        s.band(arm, 10, 1, robe, push=-0.2)
        for face in ('right', 'front', 'left', 'back'):                                # a torn cuff
            for x in range(3):
                if _hash(x, hash(face) % 7, u) < 0.45:
                    s.put(arm, face, x, 11, s.get(arm, face, x, 10))
            s.tone(arm, face, 1, 13, -0.3); s.tone(arm, face, 1, 14, -0.3)          # fingers
        s.rect(arm, 'bottom', 0, 0, 3, 3, skin, push=-0.1)
    for leg, u in (('right_leg', 0), ('left_leg', 12)):
        s.box(leg, u, 33, 3, 14, 3, robe, cloth(2.2, 0.12), seed=17 if u == 0 else 19, light=-0.03)
        s.band(leg, 12, 2, skin, push=-0.12)                                           # bare feet under the hem
        for face in ('right', 'front', 'left', 'back'):
            for x in range(3):
                if _hash(x, hash(face) % 5, u + 2) < 0.5:
                    s.put(leg, face, x, 12, s.get(leg, face, x, 11))
                s.tone(leg, face, x, 11, -0.15)
        s.rect(leg, 'bottom', 0, 0, 3, 3, skin, push=-0.15)
    s.save('entity/sleepless.png'); eyes.save('entity/sleepless_eyes.png')

# ------------------------------------------------------------------ the Sandman, and the trader of lost things who wears his shape
def _sandman(name, coat, hat, trim, skin, beard, sackc, boots, star, lost=False):
    s = Skin(64, 64)
    s.box('head', 0, 0, 8, 8, 8, skin, soft(4, 0.05), seed=2)
    # hair goes right round the head under the hat, and joins the beard along the jaw: no face of the head ends it short
    s.rect('head', 'back', 0, 0, 8, 7, beard, push=-0.08)
    s.rect('head', 'back', 1, 7, 6, 1, beard, push=-0.2)
    for face in ('right', 'left'):
        front = (lambda x: 7 - x) if face == 'right' else (lambda x: x)        # how far a column is from the face
        for y in range(8):
            for x in range(8):
                f = front(x)
                hair = (y <= 1) or (y <= 3 and f >= 1) or (y <= 5 and f >= 5) or (y == 6 and f >= 6)
                jaw = (y >= 4 and f <= 1) or (y >= 6 and f <= 3) or (y == 7 and f <= 4)
                if hair or jaw:
                    s.rect('head', face, x, y, 1, 1, beard, push=-0.08 if hair else 0.02)
        ex = 5 if face == 'right' else 2                                           # an ear in the gap
        s.put('head', face, ex, 4, skin[2]); s.put('head', face, ex, 5, skin[3])
    s.rect('head', 'bottom', 0, 0, 8, 8, beard, push=-0.05)
    s.rect('head', 'top', 0, 0, 8, 8, hat, push=-0.2)
    eye = rgb('2a2440') if not lost else rgb('0c241e')
    s.stamp('head', 'front', 0, 0, """
HHhHHhHH
H......H
wwW..Www
hee..eeh
b..nn..b
bbnnnnbb
bbbmmbbb
bbbbbbbb
""", {'H': beard[2], 'h': beard[3], 'w': beard[3], 'W': beard[4], 'e': eye, 'n': mix(skin[3], rgb('d98a7a'), 0.55 if not lost else 0.0), 'c': mix(skin[3], rgb('e09a8a'), 0.5 if not lost else 0.0),
      'b': beard[3], 'm': mix(skin[1], rgb('7a3a3a'), 0.4)})
    s.put('head', 'front', 1, 3, skin[1]); s.put('head', 'front', 6, 3, skin[1])       # heavy lids: he is half asleep himself
    for x in range(8):
        s.tone('head', 'front', x, 7, -0.12 if x % 2 else 0.06)
    for x in (0, 7):
        s.put('head', 'front', x, 5, beard[2])
    s.put('head', 'front', 1, 4, mix(skin[3], rgb('e09a8a'), 0.5 if not lost else 0.0)); s.put('head', 'front', 6, 4, mix(skin[3], rgb('e09a8a'), 0.5 if not lost else 0.0))
    # the hat: a wide brim, a crown with a band, a bent point
    s.box('brim', 0, 16, 14, 1, 14, hat, soft(5, 0.08), seed=4)
    s.rect('brim', 'bottom', 0, 0, 14, 14, hat, push=-0.22)
    for i in range(14):
        for j in range(14):
            if i in (0, 13) or j in (0, 13):
                s.put('brim', 'top', i, j, s.shade(trim, 0.55 + (0.1 if (i + j) % 3 == 0 else 0), i, j))
    for (x, y) in ((2, 3), (10, 2), (11, 9), (3, 10), (6, 11)):
        s.put('brim', 'top', x, y, star)
    s.box('crown', 32, 0, 6, 4, 6, hat, cloth(4, 0.08), seed=6)
    s.band('crown', 3, 1, trim)
    s.put('crown', 'front', 2, 1, star); s.put('crown', 'left', 3, 0, star); s.put('crown', 'back', 4, 1, star); s.put('crown', 'right', 1, 1, star)
    s.stamp('crown', 'front', 2, 3, 'ss', {'s': trim[4]})                              # the buckle of the band
    s.box('point', 0, 31, 4, 3, 4, hat, cloth(3, 0.08), seed=8, light=0.03)
    s.put('point', 'top', 1, 1, star); s.put('point', 'top', 2, 2, trim[3])
    s.put('point', 'front', 1, 1, star)
    s.box('beard', 16, 31, 6, 4, 1, beard, fur(2, 0.10), seed=10, light=0.08)
    for x in (0, 5):
        s.put('beard', 'front', x, 3, (0, 0, 0, 0)); s.put('beard', 'back', x, 3, (0, 0, 0, 0))
    s.put('beard', 'front', 0, 2, (0, 0, 0, 0)); s.put('beard', 'front', 5, 2, (0, 0, 0, 0))
    s.put('beard', 'back', 0, 2, (0, 0, 0, 0)); s.put('beard', 'back', 5, 2, (0, 0, 0, 0))
    # the coat
    s.box('body', 38, 31, 8, 13, 5, coat, cloth(3.4, 0.11), seed=12)
    s.band('body', 0, 1, trim, push=-0.05)                                             # collar
    for y in range(1, 13):                                                             # the coat closes down the middle
        s.tone('body', 'front', 4, y, -0.22)
        s.tone('body', 'front', 3, y, 0.07)
    for y in (2, 5, 9):
        s.put('body', 'front', 2, y, star)
        s.put('body', 'front', 5, y, mix(star, K, 0.25))
    s.band('body', 7, 1, cols('2a1d12', '4a301b', '6e4a2a', '94683e'))                # belt
    s.stamp('body', 'front', 3, 7, 'gg', {'g': trim[3]})
    s.stamp('body', 'left', 1, 8, """
ppp
pkp
ppp
""", {'p': sackc[2], 'k': sackc[0]})                                                   # a pouch of sand at the hip
    s.band('body', 12, 1, trim, push=-0.1)                                             # hem
    for face, x, y, sx in s.each('body'):
        if y == 11 and sx % 4 == 1:
            s.put('body', face, x, y, star)
    # the sack: burlap, tied at the neck, mended, leaking a little
    s.box('sack', 0, 40, 9, 10, 6, sackc, thread(2, 0.07), seed=14)
    for face, x, y, sx in s.each('sack'):
        if (sx + y) % 2 == 0:
            s.tone('sack', face, x, y, -0.07)                                          # the weave
    s.band('sack', 1, 1, cols('4a301b', '6e4a2a', '94683e'))                            # the cord about its neck
    s.stamp('sack', 'back', 4, 4, """
zzzz
zPPz
zPPz
zzzz
""", {'z': mix(sackc[0], K, 0.3), 'P': hat[3]})                                         # a patch cut from an old hat
    s.stamp('sack', 'back', 1, 7, 'x.x.x', {'x': sackc[0]})                            # a mended tear
    for (x, y) in ((1, 9), (2, 8), (7, 9), (5, 9)):
        s.put('sack', 'back', x, y, star)                                              # grains that got out
    for (x, y) in ((2, 1), (6, 3), (4, 0)):
        s.put('sack', 'top', x, y, star)
    for u, seed in ((30, 16),):
        s.box('arm', u, 49, 3, 11, 3, coat, cloth(2.6, 0.10), seed=seed)
        s.band('arm', 7, 1, trim)                                                      # a cuff
        s.band('arm', 8, 3, skin, push=-0.03)                                          # a hand
        for face in ('right', 'front', 'left', 'back'):
            s.tone('arm', face, 1, 10, -0.2)
        s.rect('arm', 'bottom', 0, 0, 3, 3, skin, push=-0.1)
        s.rect('arm', 'top', 0, 0, 3, 3, coat, push=0.05)
    s.box('leg', 42, 49, 3, 9, 3, cols('100c1c', '1c1630', '2a2244', '3a305c'), cloth(2.5, 0.08), seed=18)
    s.band('leg', 6, 3, boots)
    s.band('leg', 6, 1, boots, push=0.12)
    s.rect('leg', 'bottom', 0, 0, 3, 3, boots, push=-0.2)
    for face in ('right', 'front', 'left', 'back'):
        for x in range(3):
            s.tone('leg', face, x, 8, -0.2)
    return s

@creature
def sandman():
    s = _sandman('sandman', cols('14143a', '1e1e52', '2a2a6c', '3a3c8a', '5054a8'), cols('1a1440', '281e5c', '3a2c7c', '4e3e9c', '6a58b8'), GOLD,
                 cols('8a5f48', 'b07e5e', 'd4a27c', 'ecc29c', 'f8dcc0'), cols('8f92a8', 'b4b8cc', 'd4d8e6', 'eef0f8', 'ffffff'),
                 cols('5e4a28', '7c6638', '9c8448', 'baa25e', 'd6c07e'), cols('2a1a10', '4a301b', '6e4a2a', '8e6238'), GOLD[3])
    s.save('entity/sandman.png')

@creature
def lost_trader():
    # one who went looking for a lost thing and never woke: the same coat and hat, gone the green of old copper, moss in the folds
    s = _sandman('lost_trader', cols('0e2a24', '164038', '205a4c', '2e7662', '46967c'), cols('0c241e', '143a30', '1e5244', '2a6c58', '3c8a70'),
                 cols('2c5a4a', '4a8a70', '6cb894', '9ee0b8', 'd0ffe4'), cols('4e7a68', '6c9c86', '8ebca4', 'b2dcc4', 'd6f4e2'),
                 cols('173c30', '24574a', '347462', '4a947c', '6cb69a'), cols('1a3a30', '27503f', '366a54', '4a866c', '64a488'),
                 cols('0a1c18', '12302a', '1c463c', '2a5e50'), rgb('c8ffe0'), lost=True)
    # moss and verdigris gather where the cloth folds
    for part in ('body', 'sack', 'crown', 'arm', 'leg'):
        for face, x, y, sx in s.each(part):
            if _smooth(sx, y, 41, 3) > 0.72 and _hash(sx, y, 9) > 0.4:
                s.put(part, face, x, y, s.shade(cols('3a6a2a', '5a8a3a', '86b05a'), 0.3 + _hash(sx, y, 5) * 0.6, x, y))
    for (x, y) in ((3, 4), (9, 7), (5, 2), (11, 11)):
        s.put('brim', 'top', x, y, rgb('86b05a'))
    s.save('entity/lost_trader.png')

# ------------------------------------------------------------------ the dream moth
@creature
def dream_moth():
    s = Skin(64, 32)
    fuzz = cols('4a3a7a', '6d58a6', '9a84cc', 'c8b6ea', 'efe6ff')
    ring = cols('2a1e50', '443278', '6a50a8', '9a7ed0')
    s.box('abdomen', 0, 0, 3, 3, 8, ring, plain, seed=3)
    for face in ('top', 'bottom'):
        for z in range(8):
            for x in range(3):
                if z % 2 == 0:
                    s.put('abdomen', face, x, z, s.shade(GOLD, 0.45 + (0.2 if face == 'top' else -0.1) + (0.1 if x == 1 else 0), x, z))
    for face in ('right', 'left'):
        for z in range(8):
            zz = (7 - z) if face == 'right' else z          # the tail end is the same end on both sides
            for y in range(3):
                if zz % 2 == 1:
                    s.put('abdomen', face, z, y, s.shade(GOLD, 0.5 - y * 0.15, z, y))
    s.rect('abdomen', 'back', 0, 0, 3, 3, ring, push=-0.2)
    s.box('thorax', 24, 0, 4, 4, 4, fuzz, fur(2, 0.14), seed=5, light=0.05)
    s.stamp('thorax', 'top', 1, 1, 'gg\ngg', {'g': GOLD[3]})                           # a mark like a closed eye on its back
    s.put('thorax', 'top', 1, 2, GOLD[2]); s.put('thorax', 'top', 2, 2, GOLD[2])
    s.box('head', 42, 0, 3, 3, 2, cols('1a1236', '2e2258', '4a3a80', '6d58a6'), plain, seed=7)
    s.stamp('head', 'front', 0, 0, 'e.e\ne.e\n.m.', {'e': rgb('0d0a14'), 'm': fuzz[3]})
    s.put('head', 'front', 0, 0, rgb('fff6c8')); s.put('head', 'front', 2, 0, rgb('fff6c8'))
    s.rect('head', 'right', 1, 0, 1, 2, rgb('0d0a14')); s.rect('head', 'left', 0, 0, 1, 2, rgb('0d0a14'))
    # feelers: two small plumes
    plume = ['.g...', 'gfg..', '.gfg.', '..gff']
    for y, row in enumerate(plume):
        for x, ch in enumerate(row):
            c = {'g': GOLD[3], 'f': fuzz[3]}.get(ch)
            if c:
                s.set(54 + x, y, c); s.set(59 + (4 - x), y, mix(c, K, 0.25))
    # ---- wings: x runs from the tip (0) to the root, y from the hind edge (0) to the fore edge
    def wing(u, v, mask, big):
        h, w = len(mask), len(mask[0])
        for side in (0, 1):                                 # the upper face, then the under one
            for y in range(h):
                for x in range(w):
                    if mask[y][x] == '.':
                        continue
                    edge = any(not (0 <= x + dx < w and 0 <= y + dy < h) or mask[y + dy][x + dx] == '.' for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                    out = 1.0 - x / (w - 1)                   # 0 at the root, 1 at the tip
                    base = [rgb('2a1e50'), rgb('4a3690'), rgb('7a5cc8'), rgb('b49ae8'), rgb('e6d8ff')]
                    v0 = 0.25 + out * 0.5 + (_hash(x, y, 31 + big) - 0.5) * 0.12 + (y / (h - 1) - 0.5) * 0.15
                    c = s.shade(base, v0, x, y)
                    if big:
                        # veins from the root
                        if (y in (2, 5, 8) and x > 3 and (x + y) % 2 == 0):
                            c = mix(c, K, 0.35)
                        band = abs(x - (4 + (y % 3 == 1))) < 1
                        if band:
                            c = mix(c, rgb('fff6c8'), 0.75)        # the pale bar across the wing
                        ex, ey = 8, 5
                        r = max(abs(x - ex), abs(y - ey))
                        if (x, y) == (ex, ey):
                            c = rgb('0d0a14')
                        elif r == 1 and abs(x - ex) + abs(y - ey) < 2:
                            c = GOLD[3]
                        elif r == 1:
                            c = GOLD[2]
                        elif r == 2 and abs(x - ex) + abs(y - ey) < 4:
                            c = mix(rgb('1a1236'), c, 0.25)
                        if (x, y) == (ex - 1, ey - 1):
                            c = rgb('ffffff')
                    else:
                        gold = [rgb('7a4a1e'), rgb('b9742a'), rgb('e8a93a'), rgb('ffd966')]
                        c = mix(c, s.shade(gold, 0.3 + (1.0 - out) * 0.6, x, y), 0.55 + 0.35 * (1.0 - out))
                        if (x, y) in ((3, 3), (4, 3), (3, 4), (2, 4)):
                            c = rgb('fff6c8')                    # a small moon
                        if (x, y) == (4, 4):
                            c = rgb('2a1e50')
                    if edge:
                        c = mix(c, rgb('1a1236'), 0.7) if (x + y) % 3 else rgb('efe6ff')    # a dark hem with pale fringe
                    if side == 1:
                        c = mix(c, rgb('8a80a8'), 0.45)              # the under side is duller
                    s.set(u + side * w + x, v + y, c)
    upper = ['......XXXXXXXX', '....XXXXXXXXXX', '...XXXXXXXXXXX', '..XXXXXXXXXXXX', '.XXXXXXXXXXXXX', '.XXXXXXXXXXXXX', 'XXXXXXXXXXXXXX', 'XXXXXXXXXXXXXX',
             '.XXXXXXXXXXXXX', '...XXXXXXXXXXX']
    lower = ['...XXXX...', '.XXXXXXX..', 'XXXXXXXXX.', 'XXXXXXXXXX', 'XXXXXXXXXX', 'XXXXXXXXXX', '.XXXXXXXXX', '...XXXXXXX']
    wing(10, 12, upper, 1)
    wing(38, 22, lower, 0)
    s.save('entity/dream_moth.png')

# ------------------------------------------------------------------ the Drowser: a small cloud of sleep with a light in it
@creature
def drowser():
    s, glow, wake = Skin(64, 64), Skin(64, 64), Skin(64, 64)
    cloud = cols('9a90b0', 'c4b8a8', 'e6d8b0', 'f6ecc8', 'fffdf0')
    def puff(name, u, v, w, h, d, seed, alpha, light=0.0):
        s.box(name, u, v, w, h, d, cloud, soft(4, 0.10), seed=seed, alpha=alpha, round=0.22, soft_edge=40, light=light + 0.14)
    puff('root', 0, 0, 10, 8, 10, 3, 205)
    puff('puff_left', 0, 18, 6, 5, 6, 5, 185, 0.03); puff('puff_right', 24, 18, 6, 5, 6, 7, 185, -0.02)
    puff('puff_top', 0, 29, 6, 4, 6, 9, 190, 0.06)
    puff('tail', 0, 40, 6, 5, 6, 11, 160, -0.05); puff('tail_tip', 24, 40, 4, 4, 4, 13, 120, -0.10)
    core = cols('e8a93a', 'ffd966', 'fff6c8', 'ffffff')
    s.box('light', 40, 0, 4, 4, 4, core, plain, seed=2, round=0.8, light=0.25, edges=0)
    for y in range(64):
        for x in range(40, 56):
            if y < 8 and s.px[x, y][3]:
                glow.px[x, y] = s.px[x, y]; wake.px[x, y] = s.px[x, y]
    # its face: asleep, two closed lids the light shows through; roused, two wide eyes
    lids = {'g': GOLD[3], 'd': GOLD[1], 'm': rgb('6f6690', 200)}
    s.stamp('root', 'front', 0, 0, """
..........
..........
..........
.g.g..g.g.
..g....g..
..........
....mm....
..........
""", lids)
    for (x, y) in ((1, 3), (3, 3), (2, 4), (6, 3), (8, 3), (7, 4)):
        glow.glow_from(s, 'root', 'front', x, y)
    open_eyes = Skin(64, 64)
    open_eyes.boxes = s.boxes
    for (x, y, c) in ((1, 2, GOLD[2]), (2, 2, GOLD[2]), (3, 3, GOLD[2]), (1, 3, GOLD[4]), (2, 3, GOLD[4]), (1, 4, GOLD[3]), (2, 4, GOLD[3]),
                      (8, 2, GOLD[2]), (7, 2, GOLD[2]), (6, 3, GOLD[2]), (8, 3, GOLD[4]), (7, 3, GOLD[4]), (8, 4, GOLD[3]), (7, 4, GOLD[3]),
                      (4, 6, GOLD[2]), (5, 6, GOLD[2])):
        fx, fy, fw, fh = s.faces('root')['front']
        wake.px[fx + x, fy + y] = c
    # wisps on its sides: a few lighter curls
    for name in ('root', 'puff_left', 'puff_right', 'puff_top', 'tail'):
        for face, x, y, sx in s.each(name):
            if _smooth(sx, y * 1.5, 77, 3) > 0.74:
                s.tone(name, face, x, y, 0.22)
    s.save('entity/drowser.png'); glow.save('entity/drowser_glow.png'); wake.save('entity/drowser_glow_roused.png')

# ------------------------------------------------------------------ the cloud sheep
@creature
def cloud_sheep():
    s = Skin(64, 64)
    wool = cols('8a93c0', 'b4bce0', 'd8def4', 'f1f4fd', 'ffffff')
    skin = cols('2a2848', '3d3a64', '565284', '7672a6', '9a96c4')
    s.box('body', 0, 0, 6, 5, 9, skin, soft(3, 0.06), seed=3)                          # shorn, it is a small dusk-blue thing
    for face, x, y, sx in s.each('body'):
        if (sx * 3 + y) % 5 == 0:
            s.tone('body', face, x, y, 0.18)                                           # stubble of cloud left by the shears
    s.box('head', 0, 14, 4, 4, 4, skin, soft(3, 0.05), seed=5, light=0.04)
    s.stamp('head', 'front', 0, 0, """
wwww
e..e
.nn.
.mm.
""", {'w': wool[3], 'e': rgb('0d0a14'), 'n': skin[4], 'm': rgb('e9a0b8')})
    s.rect('head', 'top', 0, 0, 4, 4, wool, push=0.05)
    for face in ('right', 'left', 'back'):
        s.rect('head', face, 0, 0, 4, 1 if face != 'back' else 2, wool)
    s.put('head', 'right', 3, 1, rgb('0d0a14')); s.put('head', 'left', 0, 1, rgb('0d0a14'))   # the eyes sit on the corners of the face
    s.box('ear', 16, 14, 2, 1, 2, skin, plain, seed=7, light=0.05)
    s.rect('ear', 'bottom', 0, 0, 2, 2, rgb('e9a0b8'))
    s.box('leg', 24, 14, 2, 3, 2, skin, plain, seed=9, light=-0.06)
    s.band('leg', 2, 1, cols('15132a', '232044'))                                      # small hooves
    def puff(name, u, v, w, h, d, seed, light=0.0):
        s.box(name, u, v, w, h, d, wool, soft(3, 0.09), seed=seed, round=0.4, light=light, edges=0.6)
        for face in list(s.faces(name)):
            fx, fy, fw, fh = s.faces(name)[face]
            for y in range(fh):
                for x in range(fw):
                    # curls: small arcs of shadow with light above them
                    k = _smooth(x + fx, (y + fy) * 1.2, seed + 50, 2.5)
                    if 0.48 < k < 0.56:
                        s.tone(name, face, x, y, -0.16)
                    elif k > 0.80:
                        s.tone(name, face, x, y, 0.5)
    puff('wool', 0, 32, 8, 8, 10, 11)
    puff('puff_side', 40, 32, 3, 6, 6, 13, 0.02)
    puff('puff_top', 38, 46, 6, 3, 6, 15, 0.06)
    puff('tail', 0, 52, 3, 3, 3, 17, 0.03)
    for (x, y) in ((1, 2), (5, 1), (3, 6), (6, 5)):
        s.put('wool', 'top', x, y, rgb('fff6c8'))                                      # motes of dream caught in the wool
    s.save('entity/cloud_sheep.png')

# ------------------------------------------------------------------ the rag guardian: a doll sewn of patches
@creature
def rag_guardian():
    s = Skin(32, 32)
    sack = cols('7c6a42', '9c8856', 'baa670', 'd6c48e', 'ece0b4')
    yarn = cols('6e2a1c', '9a4226', 'c4622e', 'e08a48')
    s.box('head', 0, 0, 6, 6, 6, sack, thread(2, 0.05), seed=3, round=0.2)
    # yarn hair: a mop on top that hangs down the sides and the back, and a fringe on the brow
    s.rect('head', 'top', 0, 0, 6, 6, yarn, push=0.05)
    for x in range(6):
        for z in range(6):
            if (x + z * 2) % 3 == 0:
                s.tone('head', 'top', x, z, -0.25)
    for face, long in (('right', (3, 2, 3, 2, 2, 1)), ('left', (1, 2, 2, 3, 2, 3)), ('back', (4, 3, 4, 4, 3, 4)), ('front', (1, 1, 2, 1, 1, 1))):
        for x, n in enumerate(long):
            for y in range(n):
                s.put('head', face, x, y, s.shade(yarn, 0.75 - y * 0.14 - (0.15 if x % 2 else 0), x, y))
    s.stamp('head', 'front', 0, 2, """
......
.T..r.
p....p
.x..x.
..xx..
""", {'T': rgb('2e9a92'), 'r': rgb('c8413a'), 'x': rgb('4a301b'), 'p': rgb('e0a09a')})
    s.put('head', 'front', 1, 2, rgb('0d0a14')); s.put('head', 'front', 4, 2, rgb('0d0a14'))   # the thread each button hangs by
    s.stamp('head', 'back', 2, 4, 'x.x', {'x': rgb('4a301b')})                         # a seam at the back of the head
    # the body: patches of old cloth, sewn with a dark thread
    s.box('body', 0, 12, 5, 6, 3, sack, thread(2, 0.05), seed=5)
    vio = cols('3a2a78', '5a44a8', '8068cc'); blue = cols('24386e', '3a58a0', '5a80c8'); gold = GOLD[1:4]
    s.rect('body', 'front', 0, 0, 2, 3, vio); s.rect('body', 'front', 3, 2, 2, 4, blue); s.rect('body', 'front', 0, 4, 2, 2, gold)
    s.rect('body', 'back', 0, 0, 3, 3, blue); s.rect('body', 'back', 2, 3, 3, 3, vio)
    s.rect('body', 'right', 0, 2, 3, 2, gold); s.rect('body', 'left', 0, 0, 3, 2, vio); s.rect('body', 'left', 0, 4, 3, 2, blue)
    s.stamp('body', 'front', 2, 0, """
x
.
x
h
x
.
""", {'x': rgb('2a1a10'), 'h': rgb('c8413a')})                                           # the seam down its front, and a red heart-knot
    s.put('body', 'front', 1, 3, rgb('2a1a10')); s.put('body', 'front', 3, 1, rgb('2a1a10'))
    s.box('arm', 16, 12, 2, 5, 2, sack, thread(2, 0.05), seed=7)
    s.band('arm', 0, 2, vio)
    s.band('arm', 2, 1, cols('2a1a10', '2a1a10'))
    s.band('arm', 4, 1, sack, push=0.12)
    s.box('leg', 24, 12, 2, 4, 2, sack, thread(2, 0.05), seed=9)
    for y in range(4):                                                                 # striped stockings
        s.band('leg', y, 1, [yarn[2], yarn[3]] if y % 2 == 0 else [sack[3], sack[4]])
    s.band('leg', 3, 1, cols('2a1a10', '4a301b'))
    s.save('entity/rag_guardian.png'); s.save('block/rag_guardian.png')

# ------------------------------------------------------------------ shared stuff of nightmares
NIGHT = cols('07050c', '0f0a1a', '1a132e', '271e46', '3a2f62', '54478a')
BONE = cols('3a3448', '5e586c', '8a8496', 'b6b0be', 'dcd6de', 'f6f2f4')
EMBER = cols('3a0a14', '7a1622', 'c23a34', 'ff7a4a', 'ffc890')

def _claw(s, name, u, v, h):
    s.box(name, u, v, 1, h, 1, BONE, plain, seed=3, light=0.1, edges=0)
    for face in ('right', 'front', 'left', 'back'):
        s.put(name, face, 0, h - 1, K)
        s.tone(name, face, 0, h - 2, -0.35)

def _ribs(s, name, x0, y0, w, rows, glow=None, gap=2):
    """A cage of ribs on the front of a cuboid, embers between them; the breastbone down the middle."""
    mid = x0 + w // 2
    for r in range(rows):
        y = y0 + r * gap
        for x in range(x0, x0 + w):
            if x in (mid - 1, mid):
                continue
            droop = 1 if abs(x - mid + 0.5) > w / 2 - 1.5 else 0
            s.put(name, 'front', x, y + droop, BONE[4] if droop == 0 else BONE[3])
            s.put(name, 'front', x, y + droop + 1, EMBER[2] if (x + r) % 3 else EMBER[3]) if r < rows - 1 else None
    for y in range(y0 - 1, y0 + rows * gap):
        s.put(name, 'front', mid - 1, y, BONE[3]); s.put(name, 'front', mid, y, BONE[4])
    if glow is not None:
        fx, fy, fw, fh = s.faces(name)['front']
        for y in range(fh):
            for x in range(fw):
                c = s.px[fx + x, fy + y]
                if c in (EMBER[2], EMBER[3]):
                    glow.px[fx + x, fy + y] = c

# ------------------------------------------------------------------ the Nightmare one dreams oneself
@creature
def nightmare():
    s, eyes = Skin(96, 96), Skin(96, 96)
    # the head: shag and smoke, and over the face of it a long mask of bone
    s.box('head', 0, 0, 8, 9, 8, NIGHT, fur(3, 0.20), seed=3, light=0.03)
    s.rect('head', 'front', 1, 0, 6, 9, BONE, push=0.02)
    s.stamp('head', 'front', 0, 0, """
.dllllb.
dllllllb
lssllssl
sEEssEEs
sEEssEEs
lssllssl
dllnnlld
.lllllld
.tktktk.
""", {'d': BONE[2], 'l': BONE[4], 'b': BONE[3], 's': K, 'E': EMBER[3], 'n': K, 't': BONE[5], 'k': K})
    s.put('head', 'front', 1, 3, EMBER[4]); s.put('head', 'front', 5, 3, EMBER[4])
    s.put('head', 'front', 2, 4, EMBER[2]); s.put('head', 'front', 6, 4, EMBER[2])
    s.stamp('head', 'front', 3, 0, 'c\n.c', {'c': BONE[1]})                              # a crack down the brow
    for (x, y) in ((1, 3), (2, 3), (1, 4), (2, 4), (5, 3), (6, 3), (5, 4), (6, 4)):
        eyes.glow_from(s, 'head', 'front', x, y)
    # the mask goes round the corners a little way: it is a thing with thickness, tied on
    for face, col in (('right', 7), ('left', 0)):
        for y in range(1, 8):
            s.put('head', face, col, y, BONE[2] if y in (1, 7) else BONE[3])
        for x in range(8):
            if x != col:
                s.put('head', face, x, 4, mix(s.get('head', face, x, 4), BONE[1], 0.6) if x % 2 else s.get('head', face, x, 4))   # the cord
    for x in range(8):
        if x % 2 == 0:
            s.put('head', 'back', x, 4, BONE[1])
    s.put('head', 'back', 4, 5, BONE[2]); s.put('head', 'back', 3, 5, BONE[1]); s.put('head', 'back', 4, 6, BONE[1])           # and its knot
    for x in range(1, 7):
        s.put('head', 'top', x, 7, BONE[3])                                             # the upper edge of the mask
    s.box('jaw', 44, 0, 6, 3, 6, BONE, plain, seed=5, light=-0.06)
    s.rect('jaw', 'top', 0, 0, 6, 6, cols('1a0408', '3a0a14', '5a1220'))
    for x in range(6):
        s.put('jaw', 'top', x, 5, BONE[5] if x % 2 == 0 else K)                         # the lower teeth stand along the front edge
        s.put('jaw', 'front', x, 0, BONE[5] if x % 2 == 0 else BONE[2])
    for z in (1, 3):
        s.put('jaw', 'top', 0, z, BONE[4]); s.put('jaw', 'top', 5, z, BONE[4])
    horn = cols('1a132e', '3a3448', '6a6478', 'a09aa8', 'd8d2da', 'f6f2f4')
    s.box('horn', 32, 0, 1, 9, 1, horn, plain, seed=7, edges=0)
    for face in ('right', 'front', 'left', 'back'):
        for y in range(9):
            s.put('horn', face, 0, y, s.shade(horn, 0.95 - y * 0.1 - (0.08 if y % 3 == 2 else 0), 0, y))   # pale at the tip, ringed
    s.box('prong', 36, 0, 1, 1, 3, horn, plain, seed=9, light=0.2, edges=0)
    # the body: shag, and an open cage of ribs with embers in it
    s.box('body', 0, 17, 10, 14, 5, NIGHT, fur(3, 0.20), seed=11)
    _ribs(s, 'body', 2, 3, 6, 4, eyes)
    for y in range(1, 13):                                                              # the spine shows through behind
        s.put('body', 'back', 4, y, BONE[2] if y % 2 else BONE[1]); s.put('body', 'back', 5, y, BONE[3] if y % 2 else BONE[1])
    s.band('body', 0, 1, NIGHT, push=0.14)
    # the cloak: smoke that hangs from its shoulders and frays to nothing
    smokec = cols('05040a', '0c0816', '151026', '20183a', '2e2452')
    s.box('cloak', 30, 17, 12, 24, 1, smokec, smoke(5, 0.22), seed=13, edges=0.4)
    for face in ('front', 'back'):
        fx, fy, fw, fh = s.faces('cloak')[face]
        for x in range(fw):
            n = 2 + int(_hash(x // 2, 3, 13) * 7) + (2 if x in (0, fw - 1) else 0)
            for k in range(n):
                a = 0 if k < n - 3 else (90 if k == n - 3 else 160 if k == n - 2 else 215)
                c = s.px[fx + x, fy + fh - 1 - k]
                s.px[fx + x, fy + fh - 1 - k] = (c[0], c[1], c[2], a) if a else (0, 0, 0, 0)
        for y in range(fh):
            for x in range(fw):
                if s.px[fx + x, fy + y][3] and _smooth(x, y * 0.5, 91, 2.5) > 0.78:
                    s.px[fx + x, fy + y] = mix(s.px[fx + x, fy + y], rgb('54478a'), 0.4)   # the light catches a fold
    for name, u in (('right_arm', 0), ('left_arm', 12)):
        s.box(name, u, 42, 3, 24, 3, NIGHT, fur(3, 0.18), seed=15 + u)
        s.band(name, 0, 2, NIGHT, push=0.12)                                            # a knob of shoulder
        for y in range(13, 24):                                                         # below the elbow it is bare bone
            s.band(name, y, 1, BONE, push=-0.1 - (0.12 if y % 4 == 0 else 0))
        s.band(name, 12, 1, NIGHT, push=-0.1)
        for face in ('right', 'front', 'left', 'back'):
            for y in range(13, 24):
                s.tone(name, face, 1, y, 0.12)
            for x in range(3):
                if _hash(x, hash(face) % 9, u) < 0.5:
                    s.put(name, face, x, 13, s.get(name, face, x, 12))                   # shag hangs over the bone unevenly
        s.rect(name, 'bottom', 0, 0, 3, 3, BONE, push=-0.2)
    _claw(s, 'claw', 48, 42, 4)
    for name, u in (('right_leg', 24), ('left_leg', 36)):
        s.box(name, u, 42, 3, 16, 3, NIGHT, fur(3, 0.18), seed=21 + u, light=-0.03)
        s.band(name, 13, 3, BONE, push=-0.15)                                           # cloven feet of bone
        for face in ('front', 'back'):
            s.put(name, face, 1, 14, K); s.put(name, face, 1, 15, K)
        s.band(name, 12, 1, NIGHT, push=-0.12)
    s.save('entity/nightmare.png'); eyes.save('entity/nightmare_eyes.png')

# ------------------------------------------------------------------ the Night Terror of the crypt, and the shadow it casts off
@creature
def night_terror():
    s, eyes = Skin(128, 64), Skin(128, 64)
    velvet = cols('0a0612', '140c22', '22143a', '341e56', '4a2c78', '6a44a0')
    # a skull, long, crowned; cracked across the brow
    s.box('head', 0, 0, 8, 10, 8, BONE, stone(4, 0.08), seed=3, light=0.06)
    s.stamp('head', 'front', 0, 0, """
........
..c.....
...cc...
.ss..ss.
ssss.sss
ssRs.sRs
.ss..ss.
...nn...
h..nn..h
tktktktk
""", {'c': BONE[1], 's': K, 'R': EMBER[3], 'n': K, 'h': -0.3, 't': BONE[5], 'k': BONE[1]})
    s.put('head', 'front', 2, 4, EMBER[2]); s.put('head', 'front', 6, 4, EMBER[2])
    for (x, y) in ((2, 5), (6, 5), (2, 4), (6, 4)):
        eyes.glow_from(s, 'head', 'front', x, y)
    for face, front_col in (('right', 7), ('left', 0)):
        d = -1 if face == 'right' else 1
        for (x, y) in ((0, 4), (0, 5), (d, 5), (0, 9), (d * 2, 9)):
            s.put('head', face, front_col + x, y, K if y < 9 else BONE[1])              # the sockets and the teeth turn the corner
        s.stamp('head', face, 2, 2, 'cc.\n..c', {'c': BONE[2]})                        # the seams of the skull
        s.put('head', face, front_col + d * 3, 6, BONE[1]); s.put('head', face, front_col + d * 3, 7, BONE[1])   # the hollow of the temple
    s.stamp('head', 'back', 1, 2, '.c..c.\nc....c\n..cc..', {'c': BONE[2]})
    s.stamp('head', 'top', 1, 2, 'c.c..c\n.c.cc.', {'c': BONE[2]})
    s.box('jaw', 32, 0, 6, 2, 7, BONE, plain, seed=5, light=-0.05)
    s.rect('jaw', 'top', 0, 0, 6, 7, cols('12060c', '2a0c16', '44121e'))
    for x in range(6):
        s.put('jaw', 'top', x, 6, BONE[5] if x % 2 else K); s.put('jaw', 'front', x, 0, BONE[5] if x % 2 else BONE[2])
    spike = cols('5e586c', '8a8496', 'b6b0be', 'dcd6de', 'f6f2f4', 'fff6c8')
    s.box('spike', 64, 0, 1, 6, 1, spike, plain, seed=7, edges=0)
    for face in ('right', 'front', 'left', 'back'):
        for y in range(6):
            s.put('spike', face, 0, y, s.shade(spike, 1.0 - y * 0.17, 0, y))
        s.put('spike', face, 0, 5, GOLD[2])                                             # each is set in a band of old gold
    # the mantle on its shoulders
    s.box('mantle', 0, 18, 16, 5, 6, velvet, cloth(4, 0.12), seed=9, light=0.03)
    s.band('mantle', 4, 1, GOLD, push=-0.12)
    s.band('mantle', 0, 1, velvet, push=0.14)
    s.stamp('mantle', 'front', 6, 1, """
.gg.
gRRg
.gg.
""", {'g': GOLD[3], 'R': EMBER[2]})                                                      # the clasp: a red stone
    eyes.glow_from(s, 'mantle', 'front', 7, 2, 2, 1)
    for face, x, y, sx in s.each('mantle'):
        if y == 3 and sx % 4 == 2:
            s.put('mantle', face, x, y, GOLD[2])
    for x in range(16):
        for z in range(6):
            if (x + z) % 5 == 0:
                s.tone('mantle', 'top', x, z, 0.12)
    # under it the ribs, and nothing in them
    s.box('chest', 0, 29, 10, 9, 5, NIGHT, plain, seed=11, light=-0.1)
    for r in range(4):
        y = 1 + r * 2
        for face in ('right', 'front', 'left', 'back'):
            fw = s.faces('chest')[face][2]
            for x in range(fw):
                if face in ('front', 'back') and x in (4, 5):
                    continue
                s.put('chest', face, x, y, BONE[4] if face == 'front' else BONE[3] if face != 'back' else BONE[2])
                s.put('chest', face, x, y + 1, mix(NIGHT[1], BONE[0], 0.4))
    for y in range(9):
        s.put('chest', 'front', 4, y, BONE[3]); s.put('chest', 'front', 5, y, BONE[5])
        s.put('chest', 'back', 4, y, BONE[2] if y % 2 else BONE[4]); s.put('chest', 'back', 5, y, BONE[2] if y % 2 else BONE[3])
    s.stamp('chest', 'front', 4, 3, 'RR\nRR', {'R': EMBER[2]})                         # where a heart was, a coal
    s.put('chest', 'front', 4, 3, EMBER[4])
    eyes.glow_from(s, 'chest', 'front', 4, 3, 2, 2)
    s.box('spine', 30, 29, 3, 8, 3, BONE, plain, seed=13, light=-0.05)
    for y in range(8):
        s.band('spine', y, 1, BONE, push=0.1 if y % 2 == 0 else -0.25)
    # the tatters that hang from it
    for name, u, seed in (('tail_back', 44, 15), ('tail_front', 54, 17)):
        s.box(name, u, 18, 4, 16, 1, velvet, cloth(2.5, 0.14), seed=seed, light=-0.04 if 'front' in name else 0.0)
        for face in ('front', 'back'):
            fx, fy, fw, fh = s.faces(name)[face]
            for x in range(fw):
                n = 1 + int(_hash(x, 5, seed) * 6)
                for k in range(n):
                    c = s.px[fx + x, fy + fh - 1 - k]
                    s.px[fx + x, fy + fh - 1 - k] = (0, 0, 0, 0) if k < n - 2 else (c[0], c[1], c[2], 120 if k == n - 2 else 200)
            for y in range(fh):
                for x in range(fw):
                    c = s.px[fx + x, fy + y]
                    if c[3]:
                        s.px[fx + x, fy + y] = mix(c, (7, 5, 12, c[3]), y / fh * 0.5)        # darker toward the ends
            s.put(name, face, 1, 0, GOLD[2]); s.put(name, face, 2, 0, GOLD[1])
    # arms: an upper arm in a sleeve of the mantle, a forearm of bare bone, three claws
    s.box('upper', 0, 43, 3, 14, 3, BONE, plain, seed=19, light=-0.06)
    s.band('upper', 0, 4, velvet); s.band('upper', 4, 1, GOLD, push=-0.15)
    for face in ('right', 'front', 'left', 'back'):
        for y in range(5, 14):
            s.tone('upper', face, 1, y, 0.14)
            s.tone('upper', face, 0, y, -0.1)
        for x in range(3):
            s.tone('upper', face, x, 13, 0.2); s.tone('upper', face, x, 5, -0.2)
    s.box('fore', 12, 43, 2, 13, 2, BONE, plain, seed=21)
    for face in ('right', 'front', 'left', 'back'):
        for y in (0, 12):
            for x in range(2):
                s.tone('fore', face, x, y, 0.25)                                         # the knobs of the joints
        for y in range(2, 11):
            s.tone('fore', face, 1, y, -0.18)                                            # two bones side by side
    _claw(s, 'claw', 20, 43, 4)
    s.box('small', 28, 43, 2, 9, 2, BONE, plain, seed=23, light=-0.12)
    s.band('small', 7, 2, BONE, push=0.2)
    for face in ('right', 'front', 'left', 'back'):
        s.put('small', face, 0, 8, K)
    s.save('entity/night_terror.png'); eyes.save('entity/night_terror_eyes.png')
    # the shadow: the same shape with the light taken out of it
    sh = Skin(128, 64)
    for y in range(64):
        for x in range(128):
            r, g, b, a = s.px[x, y]
            if a:
                v = (r + g + b) / 3 / 255
                sh.px[x, y] = (int(8 + v * 40), int(5 + v * 24), int(16 + v * 62), min(a, 235))
    sh.save('entity/terror_shadow.png')

# ------------------------------------------------------------------ the wandering nightmare, and the great one
HIDE = cols('08060e', '110c1c', '1c1430', '2a1c42', '3c2656', '54346e')

def _wanderer():
    s, eyes = Skin(64, 64), Skin(64, 64)
    s.box('body', 0, 0, 10, 8, 18, HIDE, stone(4, 0.10), seed=3)
    # plates of horn lie along its back like roof tiles; the trough of the spine between them
    for z in range(18):
        for x in range(10):
            edge = (z % 4 == 3)
            v = 0.62 - abs(x - 4.5) * 0.05 + (0.12 if z % 4 == 0 else 0.0) - (0.3 if edge else 0.0)
            s.put('body', 'top', x, z, s.shade(HIDE, v, x, z))
            if x in (4, 5):
                s.put('body', 'top', x, z, HIDE[0] if z % 4 else HIDE[1])
    for face in ('right', 'left'):
        for x in range(18):
            # the plates hang a little way over the flank
            for y in range(2):
                if not (y == 1 and x % 4 == 3):
                    s.put('body', face, x, y, s.shade(HIDE, 0.6 - y * 0.12 - (0.2 if x % 4 == 3 else 0), x, y))
            if x % 3 == 1 and 3 <= x <= 14:
                for y in range(3, 7):
                    s.put('body', face, x, y, s.shade(BONE, 0.42 - (y - 3) * 0.08, x, y))       # ribs under the hide
            s.put('body', face, x, 7, mix(HIDE[1], EMBER[2], 0.25 + 0.35 * _smooth(x, 0, 5, 3)))  # the belly burns low
    for z in range(18):
        for x in range(10):
            heat = _smooth(x, z, 7, 3)
            c = s.shade(EMBER, 0.1 + heat * 0.75, x, z) if heat > 0.45 else HIDE[1]
            s.put('body', 'bottom', x, z, c)
            if heat > 0.6:
                fx, fy, fw, fh = s.faces('body')['bottom']
                eyes.px[fx + x, fy + z] = (c[0], c[1], c[2], 170)
    s.rect('body', 'back', 0, 0, 10, 8, HIDE, push=-0.08)
    s.box('plate', 0, 54, 1, 4, 4, cols('2a1c42', '4a3a68', '7a6c94', 'aaa0bc'), plain, seed=5, edges=0.5)
    for face in ('right', 'left'):
        for x in range(4):
            for y in range(4):
                s.put('plate', face, x, y, s.shade(cols('2a1c42', '4a3a68', '7a6c94', 'aaa0bc', 'd8d0e0'), 0.9 - y * 0.22 - abs(x - 1.5) * 0.12, x, y))
        s.put('plate', face, 0, 0, (0, 0, 0, 0)); s.put('plate', face, 3, 0, (0, 0, 0, 0)); s.put('plate', face, 0, 1, (0, 0, 0, 0))   # each comes to a point
    # the head: a wedge, four eyes, the teeth of the upper jaw along its lower edge and round the corners
    s.box('head', 0, 26, 8, 6, 7, HIDE, stone(3, 0.09), seed=7, light=0.03)
    s.stamp('head', 'front', 0, 0, """
........
dRR..RRd
dRr..rRd
r..nn..r
........
tktkktkt
""", {'R': EMBER[3], 'r': EMBER[2], 'd': -0.35, 'n': K, 't': BONE[5], 'k': K})
    s.put('head', 'front', 1, 1, EMBER[4]); s.put('head', 'front', 6, 1, EMBER[4])
    for (x, y) in ((1, 1), (2, 1), (1, 2), (2, 2), (5, 1), (6, 1), (5, 2), (6, 2), (0, 3), (7, 3)):
        eyes.glow_from(s, 'head', 'front', x, y)
    for face, fc in (('right', 6), ('left', 0)):
        d = -1 if face == 'right' else 1
        s.put('head', face, fc, 3, EMBER[2]); eyes.glow_from(s, 'head', face, fc, 3)     # the lower pair of eyes sits on the corners
        for x in range(7):
            s.put('head', face, x, 5, BONE[4] if (x + (0 if face == 'left' else 1)) % 2 == 0 else K)
        s.stamp('head', face, 2 if face == 'right' else 1, 1, 'll..\n..ll', {'l': 0.14}, flip=(face == 'right'))   # a ridge of the brow
    for z in range(7):
        s.put('head', 'top', 3, z, HIDE[0]); s.put('head', 'top', 4, z, HIDE[1])
        s.tone('head', 'top', 1, z, 0.1); s.tone('head', 'top', 6, z, 0.1)
    s.rect('head', 'bottom', 0, 0, 8, 7, cols('1a0408', '3a0a14', '6a1420', '9a2430'))
    s.box('jaw', 30, 26, 7, 2, 6, HIDE, stone(3, 0.08), seed=9, light=-0.06)
    for z in range(6):
        for x in range(7):
            edge = x in (0, 6) or z == 5
            s.put('jaw', 'top', x, z, (BONE[5] if (x + z) % 2 == 0 else cols('2a0a12')[0]) if edge else s.shade(cols('3a0a14', '6a1420', '9a2430', 'c84a4a'), 0.3 + z * 0.1, x, z))
    for x in range(7):
        s.put('jaw', 'front', x, 0, BONE[5] if x % 2 == 1 else K)
    # legs: three joints, the lowest of bare horn ending in two claws
    s.box('leg', 0, 40, 3, 10, 3, HIDE, stone(3, 0.08), seed=11)
    s.band('leg', 0, 1, HIDE, push=0.15); s.band('leg', 4, 1, HIDE, push=-0.25); s.band('leg', 5, 1, HIDE, push=0.12)
    s.band('leg', 8, 2, BONE, push=-0.08)
    for face in ('right', 'front', 'left', 'back'):
        s.put('leg', face, 1, 8, HIDE[1]); s.put('leg', face, 1, 9, HIDE[0])
        s.tone('leg', face, 0, 9, 0.2); s.tone('leg', face, 2, 9, 0.2)
    s.box('tail', 12, 40, 3, 3, 10, HIDE, stone(3, 0.08), seed=13)
    s.box('tail_tip', 38, 40, 2, 2, 8, HIDE, stone(3, 0.08), seed=15, light=-0.04)
    for name, n in (('tail', 10), ('tail_tip', 8)):
        w = s.boxes[name][2]
        for z in range(n):
            ring = z % 3 == 2
            for x in range(w):
                if ring:
                    s.tone(name, 'top', x, z, -0.3); s.tone(name, 'bottom', x, z, -0.3)
            for face in ('right', 'left'):
                for y in range(s.boxes[name][3]):
                    if ring:
                        s.tone(name, face, z, y, -0.3)
    # the barb at the end of the tail glows like the belly
    for face in ('top', 'bottom', 'right', 'left'):
        fx, fy, fw, fh = s.faces('tail_tip')[face]
        cells = [(x, z) for x in range(fw) for z in range(fh)]
        for (x, z) in cells:
            along = z if face in ('top', 'bottom') else (x if face == 'left' else fw - 1 - x)
            far = along <= 1 if face in ('top',) else along >= (fh - 2 if face == 'bottom' else fw - 2)
            if face == 'top':
                far = z <= 1
            elif face == 'bottom':
                far = z <= 1
            if far:
                s.px[fx + x, fy + z] = EMBER[3] if (x + z) % 2 == 0 else EMBER[2]
                eyes.px[fx + x, fy + z] = s.px[fx + x, fy + z]
    s.rect('tail_tip', 'back', 0, 0, 2, 2, EMBER[4]); eyes.glow_from(s, 'tail_tip', 'back', 0, 0, 2, 2)
    return s, eyes

@creature
def wandering_nightmare():
    s, eyes = _wanderer()
    s.save('entity/wandering_nightmare.png'); eyes.save('entity/wandering_nightmare_eyes.png')
    # the great one: the same beast grown old, its hide darker and split by cracks with a violet fire in them, its eyes white-hot
    g, glow = Skin(64, 64), Skin(64, 64)
    fire = cols('5a0f6e', 'b02a8a', 'ff5a6a', 'ffd9a0')
    for y in range(64):
        for x in range(64):
            c = s.px[x, y]
            if not c[3]:
                continue
            c = mix(c, (10, 6, 18, c[3]), 0.35)
            ridge = abs(_smooth(x, y, 977, 7) - 0.5)
            wide = _smooth(x, y, 978, 12) > 0.32
            if ridge < 0.03 and wide:
                c = g.shade(fire, 0.35 + 0.65 * (1 - ridge / 0.03), x, y, dither=False)
                glow.px[x, y] = c
            elif ridge < 0.065 and wide:
                c = mix(c, rgb('3a0a3e'), 0.6)
            e = eyes.px[x, y]
            if e[3]:
                c = mix(e, rgb('fff0d0'), 0.6)
                glow.px[x, y] = c
            g.px[x, y] = c
    g.save('entity/great_nightmare.png'); glow.save('entity/great_nightmare_eyes.png')

# ------------------------------------------------------------------ the Eater of dreams
@creature
def dream_eater():
    s, glow = Skin(128, 128), Skin(128, 128)
    hide = cols('09061a', '120c2a', '1d143e', '2b1c56', '3d286e', '553a8c')
    dream = cols('7a4a1e', 'c8822e', 'ffc24a', 'ffe89a', 'ffffff')
    maw = cols('14040a', '300814', '5a1020', '8c1c2c', 'c0383a')
    def veins(name, seed, faces, thresh=0.035):
        # what it has eaten shines through the hide in branching seams, thickest low on the belly
        for face in faces:
            fx, fy, fw, fh = s.faces(name)[face]
            for y in range(fh):
                for x in range(fw):
                    sx = s.strip_x(name, face, x) if face not in ('top', 'bottom') else x + 200
                    yy = y if face not in ('top', 'bottom') else y + 300
                    low = y / max(1, fh - 1) if face not in ('top', 'bottom') else (0.2 if face == 'top' else 1.0)
                    ridge = abs(_smooth(sx, yy, seed, 6) - 0.5)
                    lim = thresh * (0.4 + low * 1.3)
                    if ridge < lim and _smooth(sx, yy, seed + 1, 11) > 0.35:
                        c = s.shade(dream, 0.25 + 0.7 * (1 - ridge / lim), x, y, dither=False)
                        s.px[fx + x, fy + y] = c; glow.px[fx + x, fy + y] = c
                    elif ridge < lim * 2 and _smooth(sx, yy, seed + 1, 11) > 0.35:
                        s.px[fx + x, fy + y] = mix(s.px[fx + x, fy + y], rgb('6a3a2a'), 0.35)
    s.box('body', 0, 0, 22, 18, 26, hide, plates(6, 0.09), seed=3)
    for z in range(26):
        for x in range(22):
            if x in (10, 11):
                s.tone('body', 'top', x, z, -0.3 if z % 5 else 0.1)                       # knuckles of a spine
    veins('body', 41, ('right', 'left', 'back', 'bottom', 'top'))
    s.rect('body', 'front', 0, 0, 22, 18, maw, push=-0.15)                              # the gullet, behind the jaws
    for y in range(18):
        for x in range(22):
            r = math.hypot(x - 10.5, y - 9) / 9
            if r < 0.45:
                c = s.shade(dream, 0.9 - r * 1.6, x, y)
                s.put('body', 'front', x, y, c); glow.glow_from(s, 'body', 'front', x, y)  # far down it something still shines
    crystal = cols('b06a1e', 'e8a93a', 'ffd966', 'fff6c8', 'ffffff')
    s.box('shard', 96, 0, 4, 5, 4, crystal, plain, seed=5, light=0.12, edges=0.7)
    for face in ('right', 'front', 'left', 'back'):
        fx, fy, fw, fh = s.faces('shard')[face]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = s.shade(crystal, 0.95 - y * 0.15 + (0.12 if x == 1 else -0.05), x, y)
    for y in range(10):
        for x in range(96, 112):
            if s.px[x, y][3]:
                glow.px[x, y] = s.px[x, y]
    # the upper jaw is most of its head: small eyes in a row down each side, slits of nostrils, a lip of raw gum
    s.box('head', 0, 44, 20, 10, 16, hide, plates(5, 0.09), seed=7, light=0.03)
    for face in ('right', 'left'):
        fw = 16
        for i in range(4):
            x = (3 + i * 3) if face == 'left' else (fw - 4 - i * 3)
            s.put('head', face, x, 3, dream[3]); s.put('head', face, x, 4, dream[1])
            s.tone('head', face, x, 2, -0.4)
            glow.glow_from(s, 'head', face, x, 3, 1, 2)
        for x in range(fw):
            s.put('head', face, x, 9, maw[3] if x % 3 else maw[2]); s.tone('head', face, x, 8, -0.2)
    for x in range(20):
        s.put('head', 'front', x, 9, maw[3] if x % 3 else maw[2]); s.tone('head', 'front', x, 8, -0.2)
    s.stamp('head', 'front', 7, 2, 'k....k\nk....k\n.k..k.', {'k': K})                    # nostrils
    for x in (3, 16):
        s.put('head', 'front', x, 3, dream[3]); s.put('head', 'front', x, 4, dream[1]); glow.glow_from(s, 'head', 'front', x, 3, 1, 2)
    veins('head', 51, ('top',), 0.03)
    for z in range(16):
        for x in range(20):
            s.put('head', 'bottom', x, z, s.shade(maw, 0.25 + (z / 15) * 0.6 - abs(x - 9.5) * 0.02 + (0.12 if (x // 2 + z // 2) % 2 else 0), x, z))   # the ridged roof of the mouth
    s.rect('head', 'back', 0, 0, 20, 10, hide, push=-0.15)
    s.box('jaw', 0, 70, 18, 4, 15, hide, plates(5, 0.08), seed=9, light=-0.05)
    for z in range(15):
        for x in range(18):
            t = s.shade(maw, 0.3 + (z / 14) * 0.55, x, z)
            if 5 <= x <= 12 and z > 3:
                t = s.shade(cols('6a1020', '9a2030', 'c8404a', 'e8707a'), 0.3 + (z / 14) * 0.5 + (0.2 if x in (8, 9) else 0), x, z)   # a tongue
                if x in (8, 9) and z % 3 == 0:
                    t = mix(t, K, 0.3)
            s.put('jaw', 'top', x, z, t)
    for face in ('right', 'front', 'left'):
        fw = s.faces('jaw')[face][2]
        for x in range(fw):
            s.put('jaw', face, x, 0, maw[3] if x % 3 else maw[2])
    veins('jaw', 61, ('bottom',), 0.04)
    tooth = cols('8a7a5a', 'c8b88e', 'ece2c0', 'fffbe8')
    # four kinds of tooth: (name, u, v, w, h, d). Each is ivory, yellowed at the gum and bright at the point
    for name, u, v, w, h, d, up in (('tooth_uf', 100, 44, 2, 3, 1, True), ('tooth_us', 108, 44, 1, 3, 2, True), ('tooth_lf', 100, 50, 2, 2, 1, False), ('tooth_ls', 108, 50, 1, 2, 2, False)):
        s.box(name, u, v, w, h, d, tooth, plain, seed=11, light=0.1, edges=0)
        for face in ('right', 'front', 'left', 'back'):
            fw = s.faces(name)[face][2]
            for x in range(fw):
                for y in range(h):
                    from_gum = y if up else h - 1 - y
                    s.put(name, face, x, y, tooth[1] if from_gum == 0 else tooth[3] if from_gum == h - 1 else tooth[2])
        s.rect(name, 'bottom' if up else 'top', 0, 0, w, d, tooth[3])
    s.box('tail', 0, 89, 12, 10, 10, hide, plates(5, 0.09), seed=13, light=-0.03)
    s.box('tail_tip', 44, 89, 7, 6, 10, hide, plates(4, 0.09), seed=15, light=-0.06)
    veins('tail', 71, ('right', 'left', 'bottom')); veins('tail_tip', 81, ('right', 'left', 'bottom'))
    s.box('leg', 72, 44, 6, 9, 6, hide, plates(4, 0.09), seed=17, light=-0.04)
    s.band('leg', 7, 2, hide, push=-0.22)
    for face in ('front', 'right', 'left'):
        for x in (0, 2, 4) if face == 'front' else (1, 4):
            s.put('leg', face, x, 7, tooth[2]); s.put('leg', face, x, 8, tooth[3]); s.put('leg', face, x + 1, 8, tooth[1])     # claws
    s.save('entity/dream_eater.png'); glow.save('entity/dream_eater_glow.png')

# ------------------------------------------------------------------ the sky whale and the island on its back
def _whale(withered):
    import random
    s = Skin(512, 256)
    rnd = random.Random(323)
    back = cols('101a44', '18265e', '22347a', '2e4596', '3e5ab0', '5674c6')
    belly = cols('6f86c8', '8fa3dc', 'b4c3ee', 'd6defa', 'f2f5ff')
    groove = rgb('5a6fb0')
    if withered:
        back = cols('0e0e18', '161824', '202334', '2c3046', '3a3e58', '4c516c')
        belly = cols('484c64', '5e637c', '7b8098', '9aa0b6', 'b8bdd0')
        groove = rgb('3a3e58')
    bone = cols('6a6478', '8a8498', 'bdb6c8', 'e6e0ee')
    def hide(name, u, v, w, h, d, seed, long_axis=False, grooves=True):
        s.box(name, u, v, w, h, d, back, soft(9, 0.10), seed=seed, edges=0.5)
        F = s.faces(name)
        # the belly, and the grooves of the throat that run along it
        fx, fy, fw, fh = F['bottom']
        for y in range(fh):
            for x in range(fw):
                c = s.shade(belly, 0.45 + (_smooth(x, y, seed + 1, 8) - 0.5) * 0.3 - abs(x - (fw - 1) / 2) / fw * 0.25, x, y)
                if grooves and x % 5 == 2:
                    c = mix(c, groove, 0.5)
                elif grooves and x % 5 == 3:
                    c = mix(c, (255, 255, 255, 255), 0.12)
                s.px[fx + x, fy + y] = c
        for face in ('right', 'left', 'front', 'back'):
            fx, fy, fw, fh = F[face]
            for y in range(fh):
                t = y / max(1, fh - 1)
                for x in range(fw):
                    sx = s.strip_x(name, face, x)
                    line = 0.56 + (_smooth(sx, 0, seed + 2, 10) - 0.5) * 0.12          # where the dark of the back meets the pale of the belly
                    if t > line + 0.04 or (t > line - 0.04 and (x + y) % 2 == 0):
                        c = s.shade(belly, 0.62 - (t - line) * 0.9 + (_smooth(sx, y, seed + 3, 6) - 0.5) * 0.2, x, y)
                        if grooves and t > line + 0.1 and y % 4 == 1:
                            c = mix(c, groove, 0.45)
                        s.px[fx + x, fy + y] = c
                    front = x if face == 'left' else fw - 1 - x                      # how far back from the head this column is
                    torn = _hash(y, 3, seed) * 4
                    if withered and long_axis and face in ('left', 'right') and t > 0.22 and 37 + torn <= front <= 77 - torn:
                        # the other face of it: behind the shoulder the hide is gone, bare ribs, and between them nothing.
                        # the shoulder itself is whole, so the fins have a body to be set in; so is the root of the tail
                        k = (front - 37) % 9
                        if k < 3:
                            s.px[fx + x, fy + y] = s.shade(bone, 0.5 + 0.3 * (k == 1) - 0.4 * t, x, y)
                        elif t < 0.92:
                            s.px[fx + x, fy + y] = (0, 0, 0, 0)
    hide('body', 0, 0, 48, 22, 88, 3, long_axis=True)
    # its back is a night sky: freckles of stars, and here and there a constellation drawn between them
    fx, fy, fw, fh = s.faces('body')['top']
    for z in range(fh):
        for x in range(fw):
            if abs(x - 23.5) < 1.2:
                s.tone('body', 'top', x, z, 0.10 if z % 6 else -0.12)                  # the ridge of the spine
    if not withered:
        stars = [(rnd.randrange(3, 45), rnd.randrange(3, 85)) for _ in range(70)]
        for group in range(5):
            pts = [stars[group * 5 + i] for i in range(4)]
            pts.sort(key=lambda p: p[1])
            pts = [p for i, p in enumerate(pts) if i == 0 or math.hypot(p[0] - pts[i - 1][0], p[1] - pts[i - 1][1]) < 40]
            for a, b in zip(pts, pts[1:]):
                n = int(max(abs(a[0] - b[0]), abs(a[1] - b[1])))
                for i in range(1, n):
                    if i % 2 == 0:
                        x, z = round(a[0] + (b[0] - a[0]) * i / n), round(a[1] + (b[1] - a[1]) * i / n)
                        s.tone('body', 'top', x, z, 0.16)
        for i, (x, z) in enumerate(stars):
            s.put('body', 'top', x, z, rgb('fff6c8') if i % 3 == 0 else rgb('a8c8ff'))
            if i % 7 == 0:
                for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    s.tone('body', 'top', x + dx, z + dz, 0.25)                        # a few of them are bright
    # old scars along one flank, and pale things grown on it near the head
    for face in ('right', 'left'):
        fw2 = 88
        for k in range(3):
            x0 = 20 + k * 22 + (4 if face == 'left' else 0)
            for i in range(7):
                if not withered:
                    s.tone('body', face, x0 + i, 5 + (i // 3) + k % 2, 0.18)
        for k in range(9):
            bx = (rnd.randrange(0, 10) if face == 'left' else fw2 - 1 - rnd.randrange(0, 10)); by = rnd.randrange(8, 14)
            if s.get('body', face, bx, by)[3]:
                s.put('body', face, bx, by, belly[4]); s.tone('body', face, bx, by + 1, -0.2)
    # the head
    hide('head', 272, 60, 40, 18, 20, 5)
    dark = rgb('0c1230') if not withered else rgb('09090f')
    for x in range(40):                                                                # the long line of the mouth, turned up at the corners
        y = 11 if 3 <= x <= 36 else 10
        s.put('head', 'front', x, y, dark); s.tone('head', 'front', x, y + 1, 0.15)
    for face in ('right', 'left'):
        for i in range(20):
            x = (19 - i) if face == 'right' else i                                     # i counts back from the nose
            y = 10 - (i // 4 if i < 12 else 3 + (i - 12) // 2)
            if i < 16:
                s.put('head', face, x, y, dark); s.tone('head', face, x, y + 1, 0.12)  # and it runs on back along the cheek toward the eye
        ex = 3 if face == 'right' else 16
        s.stamp('head', face, ex - 2, 4, """
.ddd.
dkkkd
dkEkd
.lll.
""", {'d': -0.35, 'k': rgb('07060c'), 'E': rgb('ffe08a') if not withered else rgb('b3122a'), 'l': 0.18})
        s.put('head', face, ex - 1 if face == 'left' else ex + 1, 5, rgb('ffffff') if not withered else rgb('ff8a7a'))
    s.stamp('head', 'top', 17, 6, """
.dddd.
dkkkkd
.dddd.
""", {'d': -0.3, 'k': dark})                                                             # the blowhole
    for x in range(40):
        for z in range(20):
            if abs(x - 19.5) < 1.2:
                s.tone('head', 'top', x, z, 0.08)
    hide('tail', 392, 60, 28, 14, 24, 7)
    hide('tail2', 404, 98, 16, 8, 20, 9)
    def blade(name, u, v, w, h, d, seed, tips):
        hide(name, u, v, w, h, d, seed, grooves=False)
        for face in ('top', 'bottom'):
            fx, fy, fw, fh = s.faces(name)[face]
            for y in range(fh):
                for x in range(fw):
                    out = tips(x, fw)                                               # 0 at the root, 1 at the tip
                    edge_back = y / (fh - 1) if face == 'top' else 1 - y / (fh - 1)
                    # notched along the trailing edge, and worn thin at the tips
                    notch = int(1 + _hash(x // 3, 2, seed) * 2.5 + out * 3)
                    row_from_back = y if face == 'top' else fh - 1 - y
                    if row_from_back < notch and out > 0.15:
                        s.px[fx + x, fy + y] = (0, 0, 0, 0)
                    elif row_from_back == notch and out > 0.15:
                        s.tone(name, face, x, y, -0.25)
                    elif (x + y * 2) % 7 == 0:
                        s.tone(name, face, x, y, -0.10)
    blade('flukes', 272, 98, 52, 3, 14, 11, lambda x, w: abs(x - (w - 1) / 2) / (w / 2))
    blade('fin', 0, 110, 26, 3, 16, 13, lambda x, w: x / (w - 1))
    # ---- the island
    stonec = cols('7468a0', '8f84b8', 'a79cd0', 'bdb3e2', 'd2caf0')
    grass = cols('5a4aa8', '6f5fc0', '8f78d0', 'a894e6', 'c9b8f4')
    wool = cols('b4bce0', 'd8def4', 'f1f4fd', 'ffffff')
    wood = cols('5a4e80', '7d6fa8', '9a8cc0', 'b3a6d6')
    leaf = cols('3c2a70', '5a3f9a', '7453b8', '8f6fd6', 'b196ee')
    if withered:
        stonec = cols('44405a', '55506a', '6a6580', '807b96', '9893aa')
        grass = cols('3c3848', '4a4658', '5d586c', '706b80', '847f94')
        wool = cols('6a6f86', '8a8fa6', '9aa0b6', 'b0b6c8')
    s.box('island', 272, 0, 56, 4, 56, stonec, stone(5, 0.10), seed=15)
    fx, fy, fw, fh = s.faces('island')['top']
    flowers = {(rnd.randrange(5, 51), rnd.randrange(5, 51)) for _ in range(18)}
    for y in range(56):
        for x in range(56):
            edge = min(x, y, 55 - x, 55 - y)
            g = _smooth(x, y, 329, 7)
            if edge < 2 or (edge == 2 and _hash(x, y, 3) < 0.4):
                c = s.shade(wool, 0.55 + _smooth(x, y, 7, 3) * 0.5, x, y)              # a rim of cloud wool
            elif g > 0.40:
                c = s.shade(grass, 0.25 + (g - 0.40) * 1.6 + (_hash(x, y, 9) - 0.5) * 0.25, x, y)
                if _hash(x, y, 11) < 0.07:
                    c = grass[4]                                                        # a blade standing up in the light
                if (x, y) in flowers and not withered:
                    c = rgb('ffe08a') if (x + y) % 2 else rgb('fff6c8')
            else:
                c = s.shade(stonec, 0.3 + g * 1.2, x, y)
                if _hash(x // 3, y // 3, 13) < 0.12 and (x % 3 == 0 or y % 3 == 0):
                    c = mix(c, K, 0.25)                                                 # cracks between slabs
            s.px[fx + x, fy + y] = c
    for face, x, y, sx in s.each('island'):
        if y == 0 or (y == 1 and _hash(sx, 1, 17) < 0.55) or (y == 2 and _hash(sx, 2, 17) < 0.2):
            s.put('island', face, x, y, s.shade(wool, 0.9 - y * 0.25, x, y))           # the wool hangs over the edge in tufts
    s.box('trunk', 84, 110, 4, 22, 4, wood if not withered else bone, plain, seed=19)
    for face, x, y, sx in s.each('trunk'):
        if (sx * 3 + y // 4) % 4 == 0:
            s.tone('trunk', face, x, y, -0.22)                                         # furrows of bark
        if (sx, y) in ((5, 9), (6, 9), (5, 10), (12, 15)):
            s.tone('trunk', face, x, y, -0.4)                                          # a knot
    def crown(name, u, v, w, h, d, seed):
        s.box(name, u, v, w, h, d, leaf, soft(4, 0.16), seed=seed, round=0.25, edges=0.4)
        for face in list(s.faces(name)):
            fx, fy, fw, fh = s.faces(name)[face]
            for y in range(fh):
                for x in range(fw):
                    r = _hash(x + fx, y + fy, seed)
                    if withered:
                        twig = (x * 5 + y * 3) % 11 == 0 or (x == y and x % 2 == 0) or (x + y == fw - 1 and y % 3 == 0)
                        s.px[fx + x, fy + y] = rgb('2a2338') if twig else (0, 0, 0, 0)
                    elif r < 0.10 or (min(x, y, fw - 1 - x, fh - 1 - y) == 0 and r < 0.4):
                        s.px[fx + x, fy + y] = (0, 0, 0, 0)                           # gaps, most of them at the edges
                    elif r > 0.965:
                        s.px[fx + x, fy + y] = rgb('ffe08a')                           # fruit of light
                    elif r > 0.90:
                        s.tone(name, face, x, y, 0.22)
    crown('crown', 100, 110, 20, 14, 20, 21)
    crown('bush', 180, 110, 12, 8, 12, 23)
    return s

@creature
def sky_whale():
    _whale(False).save('entity/sky_whale.png')
    _whale(True).save('entity/sky_whale_withered.png')

# ------------------------------------------------------------------ those built on the frame of a person
PERSON = {'head': (0, 0, 8, 8, 8), 'hat': (32, 0, 8, 8, 8), 'right_leg': (0, 16, 4, 12, 4), 'body': (16, 16, 8, 12, 4), 'right_arm': (40, 16, 4, 12, 4),
          'right_pants': (0, 32, 4, 12, 4), 'jacket': (16, 32, 8, 12, 4), 'right_sleeve': (40, 32, 4, 12, 4), 'left_pants': (0, 48, 4, 12, 4),
          'left_leg': (16, 48, 4, 12, 4), 'left_arm': (32, 48, 4, 12, 4), 'left_sleeve': (48, 48, 4, 12, 4)}
SIDES = ('right', 'front', 'left', 'back')

def pbox(s, part, ramp, grain=plain, **kw):
    u, v, w, h, d = PERSON[part]
    s.box(part, u, v, w, h, d, ramp, grain, **kw)

def hood_opening(s, part='hat', rim=0.18, top=1):
    """Cuts the face out of a hood drawn on the outer layer of the head, and lights the rim of the opening."""
    arch = ['oooooooo', 'oo....oo', 'o......o', 'o......o', 'o......o', 'o......o', 'o......o', 'oo....oo']
    for y, row in enumerate(arch):
        for x, ch in enumerate(row):
            if ch == '.' and y >= top:
                s.put(part, 'front', x, y, (0, 0, 0, 0))
            elif y >= top and 0 < y and (row[max(0, x - 1)] == '.' or row[min(7, x + 1)] == '.' or (y + 1 < 8 and arch[y + 1][x] == '.')):
                s.tone(part, 'front', x, y, rim)
    s.rect(part, 'bottom', 0, 0, 8, 8, (0, 0, 0, 0))

def hands(s, skin, rows=3, arms=('right_arm', 'left_arm')):
    for arm in arms:
        s.band(arm, 12 - rows, rows, skin, push=-0.03)
        for face in SIDES:
            s.tone(arm, face, 1, 11, -0.2); s.tone(arm, face, 2, 11, -0.2) if face in ('front', 'back') else None
        s.rect(arm, 'bottom', 0, 0, 4, 4, skin, push=-0.12)

def clear_parts(s, *parts):
    for part in parts:
        u, v, w, h, d = PERSON[part]
        for y in range(v, v + d + h):
            for x in range(u, u + 2 * (w + d)):
                s.px[x, y] = (0, 0, 0, 0)

# ---- the sleepwalker
def _sleepwalker(awake):
    s = Skin(128, 64)
    robe = cols('1e1a2c', '2c2640', '3e3658', '544a74', '6e6492', '8e84b0')
    skin = cols('6a5a6e', '8c7a8a', 'b09ca6', 'cfbcc0', 'e6d8d8')
    under = cols('14111e', '1f1a2e', '2c2640')
    pbox(s, 'head', skin, soft(4, 0.04), seed=3)
    for face in ('right', 'left', 'back', 'top'):
        s.rect('head', face, 0, 0, 8, 8, robe, push=-0.2)                              # in the shadow of the hood
    if awake:
        s.stamp('head', 'front', 0, 0, """
dddddddd
d......d
.bb..bb.
.wE..Ew.
.ss..ss.
...nn...
..mmmm..
d......d
""", {'d': -0.3, 'b': skin[1], 'w': rgb('f4f0ff'), 'E': GOLD[3], 's': -0.2, 'n': -0.12, 'm': rgb('4a2a3a')})
    else:
        s.stamp('head', 'front', 0, 0, """
dddddddd
d......d
........
.b....b.
..bb.bb.
...nn...
...mm...
d......d
""", {'d': -0.3, 'b': skin[0], 'n': -0.12, 'm': rgb('4a2a3a')})                         # the lids shut, the mouth a little open
        s.put('head', 'front', 2, 3, skin[0]); s.put('head', 'front', 5, 3, skin[0])
    pbox(s, 'hat', robe, cloth(5, 0.11), seed=5, light=0.03)
    hood_opening(s)
    for x in range(1, 7):
        s.put('hat', 'front', x, 0, s.shade(GOLD, 0.45, x, 0))                          # a braid of gold along the brow of the hood
    for face in ('right', 'left'):
        fc = 7 if face == 'right' else 0
        s.put('hat', face, fc, 0, GOLD[2])
        s.stamp('hat', face, 2, 2, '..l.\n.l..\nl...' if face == 'left' else '.l..\n..l.\n...l', {'l': 0.10})      # folds that run back to the tip
    s.stamp('hat', 'back', 2, 1, '.ll.\nl..l\nl..l\n.dd.', {'l': 0.10, 'd': -0.25})
    pbox(s, 'body', robe, cloth(3.3, 0.11), seed=7)
    for y in range(12):
        s.tone('body', 'front', 4, y, -0.2); s.tone('body', 'front', 3, y, 0.06)
    s.stamp('body', 'front', 2, 2, """
.gg.
g...
g...
.gg.
""", {'g': GOLD[3]})                                                                     # a sickle moon on the breast
    s.put('body', 'front', 5, 3, GOLD[4])
    s.band('body', 9, 1, SAND, push=-0.1)
    s.put('body', 'front', 5, 9, SAND[4]); s.put('body', 'front', 6, 9, SAND[1])
    s.stamp('body', 'back', 2, 2, 'l..l\n.ll.', {'l': -0.18})                         # the hood's weight pulls a fold between the shoulders
    # the cowl over the shoulders, on the outer layer
    clear_parts(s, 'jacket', 'right_sleeve', 'left_sleeve', 'right_pants', 'left_pants')
    pbox(s, 'jacket', robe, cloth(4, 0.10), seed=9, light=0.05)
    u, v, w, h, d = PERSON['jacket']
    for face, x, y, sx in s.each('jacket'):
        depth = 3 + (1 if (face in ('front', 'back') and 2 <= x <= 5) else 0)
        if y >= depth:
            s.put('jacket', face, x, y, (0, 0, 0, 0))
        elif y == depth - 1:
            s.put('jacket', face, x, y, s.shade(GOLD, 0.4 + (0.15 if sx % 2 else 0), x, y))
    s.rect('jacket', 'bottom', 0, 0, 8, 4, (0, 0, 0, 0))
    for arm, seed in (('right_arm', 11), ('left_arm', 13)):
        pbox(s, arm, robe, cloth(2.8, 0.10), seed=seed)
    hands(s, skin, 3)
    for leg, seed in (('right_leg', 15), ('left_leg', 17)):
        pbox(s, leg, robe, cloth(2.5, 0.08), seed=seed, light=-0.10)                    # under the skirt, more of the robe: a leg that shows is a fold
        s.band(leg, 10, 2, skin, push=-0.1)                                             # bare feet in sandals
        s.band(leg, 10, 1, cols('3a2a1a', '5a4228', '7a5c38'))
        s.rect(leg, 'bottom', 0, 0, 4, 4, cols('3a2a1a', '5a4228'))
    # ---- what hangs on the frame
    s.box('hood_tip', 64, 0, 4, 4, 5, robe, cloth(3, 0.10), seed=19, light=0.02)
    s.rect('hood_tip', 'back', 1, 1, 2, 2, GOLD[1:4])                                   # a tassel-knot at its end
    s.box('robe', 64, 16, 8, 11, 4, robe, cloth(3.3, 0.13), seed=21)
    for y in range(11):
        s.tone('robe', 'front', 4, y, -0.2); s.tone('robe', 'front', 3, y, 0.06)
    s.band('robe', 9, 1, GOLD, push=-0.08)
    for face, x, y, sx in s.each('robe'):
        if y == 8 and sx % 3 == 1:
            s.put('robe', face, x, y, GOLD[2])                                          # small moons worked along the hem
        if y == 10:
            s.tone('robe', face, x, y, -0.25)
    s.rect('robe', 'bottom', 0, 0, 8, 4, under); s.rect('robe', 'top', 0, 0, 8, 4, robe, push=-0.1)
    s.box('cuff', 90, 16, 4, 4, 4, robe, cloth(3, 0.10), seed=23, light=0.04)
    s.band('cuff', 3, 1, GOLD, push=-0.1)
    s.rect('cuff', 'bottom', 0, 0, 4, 4, under)
    s.box('cord', 108, 16, 1, 5, 1, SAND, plain, seed=25, edges=0)
    for face in SIDES:
        s.put('cord', face, 0, 4, SAND[4]); s.put('cord', face, 0, 3, SAND[1])        # the knot at the end of the cord
    return s

@creature
def sleepwalker():
    _sleepwalker(False).save('entity/sleepwalker.png')
    _sleepwalker(True).save('entity/sleepwalker_awake.png')

# ---- the guard of the crypt
@creature
def crypt_guard():
    s = Skin(128, 64)
    plate = cols('07070c', '10101a', '1c1c2a', '2c2c3e', '424258', '60607a')
    trim = cols('3a2a12', '6a4e1e', '9a7630', 'c8a04a')
    glowc = cols('3a1e78', '6a3cc0', 'a070f0', 'd8c0ff')
    cape = cols('0a0612', '140c22', '22143a', '341e56', '4a2c78')
    pbox(s, 'head', plate, plates(4, 0.06), seed=3, light=0.03)
    # the helm: a slit for the eyes with a light behind it, breathing holes, a ridge down the middle
    s.stamp('head', 'front', 0, 0, """
tttttttt
...rr...
...rr...
kGGkkGGk
...rr...
.h.rr.h.
.h.rr.h.
tttttttt
""", {'t': trim[2], 'r': 0.16, 'k': K, 'G': glowc[2], 'h': K})
    s.put('head', 'front', 1, 3, glowc[3]); s.put('head', 'front', 6, 3, glowc[3])
    for face, fc in (('right', 7), ('left', 0)):
        d = -1 if face == 'right' else 1
        s.put('head', face, fc, 3, K); s.put('head', face, fc + d, 3, K)             # the slit turns the corner
        for x in range(8):
            s.put('head', face, x, 0, trim[1] if x % 2 else trim[2]); s.put('head', face, x, 7, trim[1])
        s.stamp('head', face, 3, 4, 'rr\nrr', {'r': 0.14})                              # a boss over the ear
    for x in range(8):
        s.put('head', 'back', x, 0, trim[1]); s.put('head', 'back', x, 7, trim[1])
        s.tone('head', 'top', 3, x, 0.14); s.tone('head', 'top', 4, x, 0.2)
    clear_parts(s, 'hat', 'jacket', 'right_sleeve', 'left_sleeve', 'right_pants', 'left_pants')
    pbox(s, 'body', plate, plates(4, 0.06), seed=5)
    s.stamp('body', 'front', 0, 0, """
tttttttt
l..rr..l
l.rGGr.l
..rGGr..
...rr...
.d.rr.d.
........
.d....d.
........
bbbbbbbb
bbbggbbb
........
""", {'t': trim[2], 'l': 0.12, 'r': 0.16, 'G': glowc[1], 'd': -0.3, 'b': trim[1], 'g': trim[3]})
    s.put('body', 'front', 3, 2, glowc[3])
    s.band('body', 9, 1, trim, push=-0.1, faces=('right', 'left', 'back'))
    s.stamp('body', 'back', 1, 1, 'l....l\n.l..l.\n..ll..', {'l': 0.12})
    for arm, seed in (('right_arm', 7), ('left_arm', 9)):
        pbox(s, arm, plate, plates(3, 0.06), seed=seed)
        s.band(arm, 5, 1, plate, push=-0.25); s.band(arm, 6, 1, plate, push=0.12)    # the joint of the elbow
        s.band(arm, 9, 3, plate, push=0.06)                                             # a gauntlet
        s.band(arm, 9, 1, trim, push=-0.1)
        for face in SIDES:
            s.tone(arm, face, 1, 11, -0.3); s.tone(arm, face, 2, 11, -0.3)
    for leg, seed in (('right_leg', 11), ('left_leg', 13)):
        pbox(s, leg, plate, plates(3, 0.06), seed=seed, light=-0.02)
        s.band(leg, 4, 1, plate, push=0.16); s.band(leg, 5, 1, plate, push=-0.25)    # the knee
        s.put(leg, 'front', 1, 4, trim[2]); s.put(leg, 'front', 2, 4, trim[2])
        s.band(leg, 9, 3, plate, push=0.04)
        s.band(leg, 9, 1, trim, push=-0.15)
        s.rect(leg, 'bottom', 0, 0, 4, 4, plate, push=-0.2)
    # the crest: a fin of stiff violet hair
    crestc = cols('1e1040', '3a1e78', '5a34a8', '7e54d0', 'a888ec')
    s.box('crest', 64, 0, 1, 4, 9, crestc, fur(2, 0.2), seed=15, edges=0)
    for face in ('right', 'left'):
        for x in range(9):
            for y in range(4):
                front = (8 - x) if face == 'right' else x
                tall = 4 if 1 <= front <= 6 else 3 if front in (0, 7) else 2
                if y < 4 - tall:
                    s.put('crest', face, x, y, (0, 0, 0, 0))
                elif y == 3:
                    s.put('crest', face, x, y, trim[2])
    s.box('pauldron', 86, 0, 5, 4, 6, plate, plates(3, 0.06), seed=17, light=0.05)
    s.band('pauldron', 3, 1, trim, push=-0.05)
    for (x, z) in ((1, 1), (3, 1), (1, 4), (3, 4)):
        s.put('pauldron', 'top', x, z, trim[3])                                         # rivets
    s.box('fauld', 64, 16, 8, 4, 4, plate, plates(4, 0.06), seed=19)
    for face, x, y, sx in s.each('fauld'):
        if sx % 4 == 0:
            s.tone('fauld', face, x, y, -0.3)                                           # hanging plates, a gap between each
        if y == 3:
            s.put('fauld', face, x, y, trim[1] if sx % 4 else K)
    s.box('cape', 64, 26, 10, 18, 1, cape, cloth(3, 0.14), seed=21, edges=0.4)
    for face in ('front', 'back'):
        fx, fy, fw, fh = s.faces('cape')[face]
        for x in range(fw):
            n = 1 + int(_hash(x // 2, 5, 21) * 6)
            for k in range(n):
                s.px[fx + x, fy + fh - 1 - k] = (0, 0, 0, 0)
        for x in range(fw):
            s.put('cape', face, x, 0, trim[2] if x % 3 else trim[3])
    s.stamp('cape', 'back', 3, 4, """
.gg.
g..g
g..g
.gg.
.gg.
""", {'g': mix(trim[1], cape[3], 0.3)})                                                   # the sign of the crypt, worn nearly away
    s.save('entity/crypt_guard.png')

# ---- the Uninvited
@creature
def uninvited():
    s = Skin(128, 64)
    cloak = cols('0c1218', '141e28', '1e2c3a', '2a3c4e', '3a5066', '507086')
    tunic = cols('16161e', '22222e', '303040', '424256')
    leather = cols('2a1a10', '46301c', '66482a', '8a6438')
    skin = cols('6a5448', '8c7260', 'b0947e', 'd0b49c')
    pbox(s, 'head', skin, soft(4, 0.04), seed=3)
    for face in ('right', 'left', 'back', 'top'):
        s.rect('head', face, 0, 0, 8, 8, cloak, push=-0.22)
    mask = cols('1a1a24', '2a2a38', '3c3c4e')
    s.rect('head', 'front', 0, 4, 8, 4, mask)                                           # a cloth tied over the lower face
    for face, fc in (('right', 7), ('left', 0)):
        for x in range(8):
            s.put('head', face, x, 4, mask[1]); s.put('head', face, x, 5, mask[0] if (x % 3 == 0) else mask[1])
    for x in range(8):
        s.put('head', 'back', x, 4, mask[1]); s.put('head', 'back', x, 5, mask[0])
    s.put('head', 'back', 3, 4, mask[2]); s.put('head', 'back', 4, 4, mask[2])
    s.stamp('head', 'front', 0, 0, """
dddddddd
d......d
.bb..bb.
.wk..kw.
........
..f..f..
...ff...
........
""", {'d': -0.35, 'b': skin[0], 'w': rgb('e8eef4'), 'k': rgb('0c1218'), 'f': -0.18})
    pbox(s, 'hat', cloak, cloth(5, 0.11), seed=5, light=0.02)
    hood_opening(s, rim=0.14)
    s.stamp('hat', 'back', 2, 1, '.ll.\nl..l\n....\n.dd.', {'l': 0.10, 'd': -0.25})
    pbox(s, 'body', tunic, cloth(3.5, 0.08), seed=7)
    for i in range(8):                                                                  # the strap of his satchel, shoulder to hip, front and back
        s.put('body', 'front', i, 1 + i, leather[2]); s.put('body', 'front', i, 2 + i, leather[1])
        s.put('body', 'back', 7 - i, 1 + i, leather[2]); s.put('body', 'back', 7 - i, 2 + i, leather[1])
    s.put('body', 'front', 3, 4, GOLD[2])
    s.band('body', 9, 2, leather, push=-0.05)
    s.stamp('body', 'front', 0, 9, 'pp.gg.pp\npp....pp\n.h....h.', {'p': leather[3], 'g': GOLD[2], 'h': BONE[3]})   # pouches, a buckle, and two picks
    clear_parts(s, 'jacket', 'right_sleeve', 'left_sleeve', 'right_pants', 'left_pants')
    pbox(s, 'jacket', cloak, cloth(4, 0.11), seed=9, light=0.03)                        # the cloak: open in front, whole behind
    for face, x, y, sx in s.each('jacket'):
        if face == 'front' and 2 <= x <= 5:
            s.put('jacket', face, x, y, (0, 0, 0, 0))
        elif face == 'front' and x in (1, 6):
            s.tone('jacket', face, x, y, 0.12)
    for face in SIDES:
        fx, fy, fw, fh = s.faces('jacket')[face]
        for x in range(fw):
            n = int(_hash(s.strip_x('jacket', face, x), 3, 9) * 3)
            for k in range(n):
                s.px[fx + x, fy + fh - 1 - k] = (0, 0, 0, 0)
    s.put('jacket', 'front', 1, 0, BONE[3]); s.put('jacket', 'front', 6, 0, BONE[3])  # a clasp of bone at the throat
    s.rect('jacket', 'bottom', 0, 0, 8, 4, (0, 0, 0, 0))
    for arm, seed in (('right_arm', 11), ('left_arm', 13)):
        pbox(s, arm, tunic, cloth(2.8, 0.08), seed=seed)
        s.band(arm, 7, 5, leather, push=-0.1)                                           # long gloves, wrapped at the wrist
        s.band(arm, 7, 1, leather, push=0.15)
        for face in SIDES:
            s.tone(arm, face, 1, 11, -0.25)
    for sl, seed in (('right_sleeve', 15), ('left_sleeve', 17)):
        pbox(s, sl, cloak, cloth(3, 0.10), seed=seed, light=0.03)
        for face, x, y, sx in s.each(sl):
            if y >= 5 + int(_hash(sx, 1, seed) * 2):
                s.put(sl, face, x, y, (0, 0, 0, 0))                                     # the cloak falls to the elbow
        s.rect(sl, 'bottom', 0, 0, 4, 4, (0, 0, 0, 0))
    for leg, seed in (('right_leg', 19), ('left_leg', 21)):
        pbox(s, leg, tunic, cloth(2.6, 0.07), seed=seed, light=-0.03)
        s.band(leg, 7, 5, leather, push=-0.15)                                          # soft boots, bound with cord so they make no sound
        for y in (8, 10):
            s.band(leg, y, 1, SAND, push=-0.25)
        s.rect(leg, 'bottom', 0, 0, 4, 4, leather, push=-0.25)
    s.box('hood_tip', 64, 0, 4, 3, 4, cloak, cloth(3, 0.10), seed=23)
    s.box('ties', 84, 0, 1, 6, 1, mask, plain, seed=25, edges=0)
    s.box('satchel', 64, 10, 6, 6, 3, leather, soft(3, 0.06), seed=27)
    s.band('satchel', 0, 2, leather, push=0.12)                                         # the flap
    s.rect('satchel', 'back', 2, 2, 2, 1, GOLD[2:4])
    for x in range(6):
        if x % 2 == 0:
            s.put('satchel', 'back', x, 2, GOLD[3])                                     # what he has taken shines along the seam of the flap
    s.rect('satchel', 'top', 0, 0, 6, 3, leather, push=0.1)
    s.save('entity/uninvited.png')

# ---- the First Dreamer
@creature
def first_dreamer():
    s = Skin(128, 64)
    robe = cols('8a84a8', 'aaa4c4', 'c8c2dc', 'e0dcee', 'f4f2fb', 'ffffff')
    skin = cols('7a5a48', '9c7a62', 'be9c80', 'd8ba9e', 'ecd6be')
    hair = cols('a8a8bc', 'c6c6d6', 'e0e0ea', 'f6f6fa', 'ffffff')
    pbox(s, 'head', skin, soft(4, 0.05), seed=3)
    # white hair right round, long behind; brows that hang; the beard begins on the cheeks
    s.rect('head', 'top', 0, 0, 8, 8, hair, push=0.02)
    s.rect('head', 'back', 0, 0, 8, 8, hair, push=-0.05)
    for face in ('right', 'left'):
        front = (lambda x: 7 - x) if face == 'right' else (lambda x: x)
        for y in range(8):
            for x in range(8):
                f = front(x)
                if y <= 1 or (y <= 4 and f >= 2) or f >= 5 or (y >= 5 and f <= 2) or y == 7:
                    s.rect('head', face, x, y, 1, 1, hair, push=-0.06 + (0.08 if (x + y) % 3 == 0 else 0))
        ex = 5 if face == 'right' else 2
        s.put('head', face, ex, 3, skin[2]); s.put('head', face, ex, 4, skin[3])
    s.stamp('head', 'front', 0, 0, """
hhHhhHhh
h......h
WWw..wWW
hk....kh
h.cnnc.h
bbnnnnbb
bBbmmbBb
bbBbbBbb
""", {'h': hair[2], 'H': hair[3], 'W': hair[4], 'w': hair[3], 'k': rgb('3a3050'), 'c': mix(skin[3], rgb('d98a7a'), 0.4), 'n': skin[2], 'b': hair[3], 'B': hair[2],
      'm': mix(skin[1], rgb('6a3a3a'), 0.5)})
    s.put('head', 'front', 3, 1, skin[2]); s.put('head', 'front', 4, 1, skin[2]); s.put('head', 'front', 2, 1, skin[2])     # lines on the brow
    s.rect('head', 'bottom', 0, 0, 8, 8, hair, push=-0.1)
    clear_parts(s, 'hat', 'jacket', 'right_sleeve', 'left_sleeve', 'right_pants', 'left_pants')
    # a thin band of gold round the brow with a star at the front, on the outer layer
    u, v, w, h, d = PERSON['hat']
    s.boxes['hat'] = (u, v, w, h, d, GOLD, plain, 5, 0.0, 1.0, 1.0, True, 255, 0.0, 0)
    s.band('hat', 1, 1, GOLD, push=0.05)
    s.put('hat', 'front', 3, 0, GOLD[4]); s.put('hat', 'front', 4, 0, GOLD[4]); s.put('hat', 'front', 3, 1, rgb('ffffff')); s.put('hat', 'front', 4, 1, GOLD[4])
    pbox(s, 'body', robe, cloth(3.4, 0.09), seed=7)
    for y in range(12):
        s.tone('body', 'front', 4, y, -0.14)
    for (x, y) in ((1, 3), (6, 5), (2, 8), (5, 10), (6, 1)):
        s.put('body', 'front', x, y, GOLD[3])                                           # stars worked into the robe
    for (x, y) in ((2, 2), (5, 6), (1, 9), (6, 10)):
        s.put('body', 'back', x, y, GOLD[3])
    s.band('body', 0, 1, GOLD, push=-0.1)
    s.band('body', 8, 1, cols('6a5a9a', '8a7aba', 'aa9cd6'))
    pbox(s, 'jacket', robe, cloth(4, 0.08), seed=9, light=0.05)                         # a mantle across the shoulders
    for face, x, y, sx in s.each('jacket'):
        if y >= 3:
            s.put('jacket', face, x, y, (0, 0, 0, 0))
        elif y == 2:
            s.put('jacket', face, x, y, s.shade(GOLD, 0.45 + (0.15 if sx % 2 else 0), x, y))
    s.rect('jacket', 'bottom', 0, 0, 8, 4, (0, 0, 0, 0))
    for arm, seed in (('right_arm', 11), ('left_arm', 13)):
        pbox(s, arm, robe, cloth(2.8, 0.08), seed=seed)
    hands(s, skin, 3)
    for sl, seed in (('right_sleeve', 15), ('left_sleeve', 17)):
        pbox(s, sl, robe, cloth(3, 0.09), seed=seed, light=0.04)                        # wide sleeves
        for face, x, y, sx in s.each(sl):
            if y >= 9:
                s.put(sl, face, x, y, (0, 0, 0, 0))
            elif y == 8:
                s.put(sl, face, x, y, s.shade(GOLD, 0.45, x, y))
        s.rect(sl, 'bottom', 0, 0, 4, 4, (0, 0, 0, 0))
    for leg, seed in (('right_leg', 19), ('left_leg', 21)):
        pbox(s, leg, robe, cloth(2.6, 0.09), seed=seed, light=-0.03)
        s.band(leg, 9, 1, GOLD, push=-0.12)
        s.band(leg, 10, 2, skin, push=-0.08)                                            # bare old feet
        s.rect(leg, 'bottom', 0, 0, 4, 4, skin, push=-0.15)
        for face in ('front',):
            s.tone(leg, face, 1, 11, -0.2); s.tone(leg, face, 2, 11, -0.2)
    s.box('beard', 64, 0, 6, 7, 1, hair, fur(3, 0.10), seed=23, light=0.06)
    for face in ('front', 'back'):
        for x in range(6):
            cut = (3, 1, 0, 0, 1, 3)[x]
            for k in range(cut):
                s.put('beard', face, x, 6 - k, (0, 0, 0, 0))                           # it comes to a point
        s.put('beard', face, 2, 3, GOLD[3]); s.put('beard', face, 3, 3, GOLD[2])      # a ring of gold holds it, half way down
    s.save('entity/first_dreamer.png')

# ---- a passer-by
@creature
def passerby():
    s = Skin(64, 64)
    pale = cols('8a98d0', 'aab8e6', 'c8d4f4', 'e2e9fb', 'f6f8ff')
    for part, seed in (('head', 3), ('body', 5), ('right_arm', 7), ('left_arm', 9), ('right_leg', 11), ('left_leg', 13)):
        pbox(s, part, pale, soft(5, 0.10), seed=seed, round=0.25, edges=0.5)
    # no face: only a shallow hollow where one would be
    s.stamp('head', 'front', 0, 0, """
........
..dddd..
.dDDDDd.
.dDDDDd.
.dDDDDd.
..dddd..
........
........
""", {'d': -0.08, 'D': -0.17})
    # it thins toward the ground, and toward the ends of its hands
    for part in ('right_leg', 'left_leg'):
        for face, x, y, sx in s.each(part):
            fx, fy, fw, fh = s.faces(part)[face]
            c = s.px[fx + x, fy + y]
            a = 255 if y < 4 else max(0, int(255 * (1 - (y - 3) / 9.5)))
            if y >= 6 and _hash(sx, y, 17) < (y - 5) * 0.09:
                a = 0
            s.px[fx + x, fy + y] = (c[0], c[1], c[2], a)
        s.rect(part, 'bottom', 0, 0, 4, 4, (0, 0, 0, 0))
    for part in ('right_arm', 'left_arm'):
        for face, x, y, sx in s.each(part):
            fx, fy, fw, fh = s.faces(part)[face]
            c = s.px[fx + x, fy + y]
            if y >= 8:
                s.px[fx + x, fy + y] = (c[0], c[1], c[2], max(60, int(255 * (1 - (y - 7) / 6.5))))
    # wisps that stand off it, on the outer layer
    for part, seed in (('hat', 21), ('jacket', 23), ('right_sleeve', 25), ('left_sleeve', 27), ('right_pants', 29), ('left_pants', 31)):
        u, v, w, h, d = PERSON[part]
        s.boxes[part] = (u, v, w, h, d, pale, plain, seed, 0.1, 1.0, 0.0, True, 255, 0.0, 0)
        for face, x, y, sx in s.each(part):
            k = _smooth(sx, y * 0.5, seed, 2.5)
            if k > 0.74 and not (part == 'hat' and face == 'front'):
                fx, fy, fw, fh = s.faces(part)[face]
                s.px[fx + x, fy + y] = (236, 241, 255, int(70 + (k - 0.74) * 500))
    s.save('entity/passerby.png')

# ---- the woven guardian
@creature
def woven_guardian():
    s, eyes = Skin(64, 64), Skin(64, 64)
    yarn = cols('2c1e5a', '44308a', '6048b4', '8468d4', 'a890ec', 'd0c0fa')
    steel = cols('5e5a78', '8a86a4', 'b8b4cc', 'e2e0ee', 'ffffff')
    woodc = cols('4a301b', '6e4a2a', '94683e', 'b98a5a')
    def wound(name, seed, turns=2):
        # thread wound round and round: bands that slant, each with a light side and a dark
        for face, x, y, sx in s.each(name):
            k = (y * turns + sx) % (2 * turns)
            s.tone(name, face, x, y, 0.16 if k == 0 else -0.16 if k == turns else 0.0)
            if (sx * 7 + y * 13 + seed) % 23 == 0:
                s.put(name, face, x, y, GOLD[3])                                        # a thread of gold comes up here and there
    s.box('head', 0, 0, 7, 7, 7, yarn, plain, seed=3, round=0.5)
    for face in list(s.faces('head')):
        fx, fy, fw, fh = s.faces('head')[face]
        way = {'front': 1, 'back': -1, 'right': 2, 'left': -2, 'top': 3, 'bottom': 3}[face]
        for y in range(fh):
            for x in range(fw):
                k = (x + y * (1 if way > 0 else -1)) % 3 if abs(way) == 1 else (x * 2 + y * (1 if way > 0 else -1)) % 4 if abs(way) == 2 else (x - y) % 3
                s.tone('head', face, x, y, 0.15 if k == 0 else -0.14 if k == 1 else 0.0)   # a ball of thread: every side wound a different way
    s.stamp('head', 'front', 0, 2, """
x.x.x.x
.x...x.
x.x.x.x
.......
.sssss.
""", {'x': GOLD[3], 's': rgb('1a1236')})
    s.put('head', 'front', 1, 3, GOLD[4]); s.put('head', 'front', 5, 3, GOLD[4])       # two stitched crosses for eyes
    for y in (5, 7):
        for x in (1, 3, 5):
            s.put('head', 'front', x, y - 1 if y == 7 else y, GOLD[1]) if y == 7 else None
    for (x, y) in ((0, 2), (2, 2), (1, 3), (0, 4), (2, 4), (4, 2), (6, 2), (5, 3), (4, 4), (6, 4)):
        eyes.glow_from(s, 'head', 'front', x, y)
    # loose loops stand off the head
    s.boxes['hat'] = (28, 0, 7, 7, 7, yarn, plain, 5, 0.1, 1.0, 0.0, True, 255, 0.0, 0)
    for face in list(s.faces('hat')):
        fx, fy, fw, fh = s.faces('hat')[face]
        for y in range(fh):
            for x in range(fw):
                k = _smooth(x + fx, y + fy, 55, 2.2)
                if 0.50 < k < 0.58 and not (face == 'front' and 2 <= y <= 6):
                    s.px[fx + x, fy + y] = yarn[4] if (x + y) % 2 else yarn[3]
    s.box('needle', 0, 30, 1, 1, 16, steel, plain, seed=7, light=0.1, edges=0)
    for face in ('top', 'bottom', 'right', 'left'):
        fx, fy, fw, fh = s.faces('needle')[face]
        long = fh if face in ('top', 'bottom') else fw
        for i in range(long):
            x, y = (0, i) if face in ('top', 'bottom') else (i, 0)
            from_point = i if face in ('top', 'bottom', 'left') else long - 1 - i
            if face in ('top', 'bottom'):
                from_point = long - 1 - i                                               # the point is at the front
            c = s.shade(steel, 0.85 - abs(from_point - 6) * 0.03, x, y)
            if from_point >= 13:
                c = GOLD[3] if from_point != 14 else K                                 # the eye of the needle, gilt
            if from_point == 0:
                c = steel[4]
            s.px[fx + x, fy + y] = c
    s.box('body', 0, 14, 6, 12, 3, yarn, plain, seed=9)
    wound('body', 1)
    for i in range(6):                                                                  # a band of gold thread crosses it like a sash
        s.put('body', 'front', i, 2 + i, GOLD[3]); s.put('body', 'front', i, 3 + i, GOLD[1])
        s.put('body', 'back', 5 - i, 2 + i, GOLD[3]); s.put('body', 'back', 5 - i, 3 + i, GOLD[1])
    s.band('body', 11, 1, yarn, push=-0.25)
    s.box('spool', 18, 14, 4, 6, 3, yarn, thread(2, 0.14), seed=11, light=0.05)
    s.band('spool', 0, 1, woodc); s.band('spool', 5, 1, woodc)
    s.rect('spool', 'top', 0, 0, 4, 3, woodc); s.rect('spool', 'bottom', 0, 0, 4, 3, woodc, push=-0.1)
    s.put('spool', 'top', 1, 1, K); s.put('spool', 'top', 2, 1, K)
    s.box('arm', 32, 14, 2, 14, 2, yarn, plain, seed=13)
    wound('arm', 5, 1)
    s.band('arm', 6, 1, yarn, push=-0.3)                                                # a knot for an elbow
    s.band('arm', 13, 1, GOLD, push=-0.05)
    s.box('leg', 40, 14, 2, 12, 2, yarn, plain, seed=15, light=-0.04)
    wound('leg', 9, 1)
    s.band('leg', 5, 1, yarn, push=-0.3)
    s.band('leg', 10, 2, yarn, push=-0.22)
    s.box('finger', 56, 0, 1, 3, 1, steel, plain, seed=17, light=0.15, edges=0)
    for face in SIDES:
        s.put('finger', face, 0, 2, steel[4])
    # the loose ends that hang from its wrists
    for side in (0, 1):
        for x in range(4):
            long = (7, 9, 5, 8)[x] if side == 0 else (8, 5, 9, 7)[x]
            for y in range(long):
                if x in (0, 1, 3) or y < 3:
                    c = yarn[4] if x != 1 else GOLD[3]
                    s.set(48 + side * 4 + x, 14 + y, mix(c, K, 0.3 * side) if y < long - 1 else (c[0], c[1], c[2], 150))
    s.save('entity/woven_guardian.png'); eyes.save('entity/woven_guardian_eyes.png')

if __name__ == '__main__':
    for n in (sys.argv[1:] or list(MADE)):
        MADE[n]()
        print('painted', n)
