"""The second pass over the creatures: every skin painted again as lit cloth, fur, bone and stone, with faces one can read.
Run after the older tex*.py (they write the same files): python3 tools/tex8.py [names]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from px import rgb, mix, save
from skin import Skin, cols, cloth, fur, stone, soft, thread, plates, smoke, plain, _hash, _smooth
from form import Form, Stuff, moved, noise3
from tone import blend, tones, lab

GOLD = cols('7a4a1e', 'b9742a', 'e8a93a', 'ffd966', 'fff6c8')
SAND = cols('6b5a34', '8a7748', 'b8a66e', 'dccf9c', 'f4ecc9')
K = rgb('0d0a14')
FACES6 = ('top', 'bottom', 'right', 'front', 'left', 'back')
MADE = {}

def creature(f):
    MADE[f.__name__] = f
    return f

def shine(s, glow, name, face, x, y, c, day=0.45, night=0.72):
    """A spot that gives light of its own. The game adds the shining layer to the skin, so the colour is shared out between the two."""
    s.put(name, face, x, y, tuple(int(v * day) for v in c[:3]) + (255,))
    glow.boxes = s.boxes
    glow.put(name, face, x, y, tuple(int(v * night) for v in c[:3]) + (255,))

def flanks(s, name, faces=('right', 'left')):
    """Both sides of a box with the columns counted from its front: (face, column of the i-th pixel, width)."""
    for face in faces:
        w = s.faces(name)[face][2]
        yield face, (lambda i, w=w: w - 1 - i) if face == 'right' else (lambda i: i), w

# ------------------------------------------------------------------ the Sleepless
SLEEPLESS = dict(robe=(0, 0, 8, 15, 5), finger=(0, 0, 1, 4, 1), finger_m=(21, 0, 1, 4, 1), hood=(26, 0, 9, 9, 8), tip_end=(52, 0, 2, 2, 5), hollow=(60, 0, 8, 8, 7),
    palm=(83, 0, 3, 2, 2), skirt=(90, 0, 9, 9, 6), fore=(120, 0, 2, 9, 2), train=(120, 11, 3, 11, 0), cape=(53, 15, 11, 7, 7), sleeve=(89, 15, 4, 9, 4),
    leg=(105, 15, 3, 9, 3), face=(21, 17, 7, 7, 5), strands=(45, 17, 4, 9, 0), tip=(0, 20, 4, 4, 5), foot=(41, 26, 3, 2, 4), crown=(99, 27, 7, 2, 6))

THREADS = cols('1c2a5c', '35509e', '5f8ad4', '9cc0ee', 'dcecff')

def tangle(s, name, rows, ramp=THREADS):
    """A flat sheet of loose threads, the same from both sides: rows of letters a (dark) to e (light), '.' is nothing."""
    w, h = s.boxes[name][2:4]
    s.clear(name)
    for y, row in enumerate(rows.split()):
        for x, ch in enumerate(row):
            if ch != '.' and y < h:
                s.put(name, 'front', x, y, ramp['abcde'.index(ch)]); s.put(name, 'back', w - 1 - x, y, ramp['abcde'.index(ch)])

@creature
def sleepless():
    s, eyes = Skin(128, 64), Skin(128, 64)
    W = SLEEPLESS
    robe = cols('0b0814', '151028', '211a3e', '2f2656', '42387a', '5e529e')
    skin = cols('2e2a42', '4a4560', '6a6584', '918ca8', 'b9b4ca', 'dad6e4')
    sore = cols('3a1226', '6a1e36', 'a03a4c', 'cc6a72')
    lamp = cols('8a2e14', 'd0661e', 'f6a83c', 'ffd866', 'fff2bc')
    # what is inside the hood: the dark, and a gaunt face with two eyes as round and bright as lanterns
    s.box('hollow', *W['hollow'], cols('050309', '0a0712', '100b1c'), plain, seed=1, edges=0, contrast=0.6)
    s.clear('hollow', 'front')
    s.box('face', *W['face'], skin, soft(3, 0.05), seed=3, light=-0.06, contrast=0.8)
    for x0, out in ((0, 0), (4, 2)):
        for y in range(3):
            for x in range(3):
                v = 0.42 if x != 1 and y != 1 else 0.80 if y != 1 else 0.66
                if (x, y) == (out, 0):
                    s.put('face', 'front', x0 + x, 1, s.shade(sore, 0.55, x, 1))         # a lid that has forgotten how to close
                elif (x, y) != (1, 1):
                    shine(s, eyes, 'face', 'front', x0 + x, 1 + y, s.shade(lamp, v, x, y), day=0.45, night=0.8)
        s.put('face', 'front', x0 + 1, 2, rgb('1a0a14'))                                  # a pupil no wider than a pin
        s.rect('face', 'front', x0, 0, 3, 1, sore, push=-0.25)
        s.rect('face', 'front', x0, 4, 3, 1, sore, push=0.12)                             # the rims are raw
        s.tone('face', 'front', x0 + (0 if out == 0 else 2), 4, -0.25)
        s.tone('face', 'front', x0 + 1, 5, -0.22)                                         # and the cheeks have fallen in
    for y, by in ((0, -0.3), (1, -0.10), (2, -0.05), (3, -0.22)):
        s.tone('face', 'front', 3, y, by)
    for x in range(7):
        s.put('face', 'front', x, 6, THREADS[2] if x in (1, 3, 5) else s.shade(skin, 0.10, x, 6))   # a mouth sewn shut
    # the hood
    s.box('hood', *W['hood'], robe, cloth(3.5, 0.08), seed=5, light=0.05)
    for y in range(9):
        for x in range(9):
            inside = 1 <= x <= 7 and y >= 1 and not (y == 1 and x in (1, 7))
            if inside:
                s.put('hood', 'front', x, y, (0, 0, 0, 0))
            else:
                s.tone('hood', 'front', x, y, 0.13)                                       # the lit rim of the opening
    s.box('crown', *W['crown'], robe, cloth(3.0, 0.08), seed=7, light=0.08)
    s.box('tip', *W['tip'], robe, cloth(2.5, 0.08), seed=9, light=0.05)
    s.box('tip_end', *W['tip_end'], robe, cloth(2.0, 0.06), seed=11, light=0.02)
    for face, col, fw in flanks(s, 'tip_end'):
        for y in range(2):
            s.put('tip_end', face, col(fw - 1), y, THREADS[2 if y == 0 else 1])           # wound at the end with what it could not untangle
    for x in range(2):
        s.put('tip_end', 'top', x, 0, THREADS[3]); s.put('tip_end', 'bottom', x, 0, THREADS[1])
        for y in range(2):
            s.put('tip_end', 'back', x, y, THREADS[2 if (x + y) % 2 else 3])
    # the cape on its bent shoulders, darned along the edge
    s.box('cape', *W['cape'], robe, cloth(3.2, 0.09), seed=13, light=0.05)
    for face, x, y, sx in s.each('cape'):
        if y == 5 and sx % 3 == 1:
            s.put('cape', face, x, y, THREADS[2 if sx % 2 else 1])
    s.ragged('cape', 1, seed=15)
    s.clear('cape', 'bottom')
    s.stamp('cape', 'front', 4, 0, 'dcd\ncbc\n.b.\n.a.', {'a': THREADS[0], 'b': THREADS[1], 'c': THREADS[2], 'd': THREADS[3]})   # the knot it is tied with
    # the robe: a belt of twisted thread, and over it a rent sewn up with the same
    s.box('robe', *W['robe'], robe, cloth(3.0, 0.09), seed=17, light=0.0)
    s.stamp('robe', 'front', 3, 7, 'cd\ndb\ncd\ndb', {'d': -0.35, 'c': THREADS[2], 'b': THREADS[1]})
    for face, x, y, sx in s.each('robe'):
        if y == 12:
            s.put('robe', face, x, y, THREADS[1 + (sx + 1) % 2])
        elif y == 11:
            s.tone('robe', face, x, y, -0.15)
    s.box('skirt', *W['skirt'], robe, cloth(3.0, 0.10), seed=19, light=0.0)
    s.ragged('skirt', 2, seed=21)
    s.clear('skirt', 'bottom')
    # arms: wide sleeves, thin grey forearms with threads wound round them, long fingers
    s.box('sleeve', *W['sleeve'], robe, cloth(2.6, 0.09), seed=23, light=0.04)
    s.ragged('sleeve', 1, seed=25)
    for z in range(4):
        for x in range(4):
            s.put('sleeve', 'bottom', x, z, robe[0])
    s.box('fore', *W['fore'], skin, plain, seed=27, light=-0.02, contrast=0.8, edges=0)
    for face, x, y, sx in s.each('fore'):
        if y in (2, 3, 6):
            s.put('fore', face, x, y, THREADS[(1 if y == 3 else 2) - (1 if face == 'back' else 0)])
    s.box('palm', *W['palm'], skin, plain, seed=29, light=0.02, contrast=0.8)
    for name in ('finger', 'finger_m'):
        s.box(name, *W[name], skin, plain, seed=31, edges=0)
        for face in ('right', 'front', 'left', 'back'):
            for y in range(4):
                s.put(name, face, 0, y, s.shade(skin, (0.72, 0.58, 0.66, 0.30)[y] - (0.10 if face in ('left', 'back') else 0.0), 0, y))
        s.put(name, 'bottom', 0, 0, skin[1])
    s.box('leg', *W['leg'], robe, plain, seed=33, light=-0.10)
    for face, x, y, sx in s.each('leg'):
        if y >= 5:
            s.put('leg', face, x, y, s.shade(skin, 0.42 - (0.16 if (y + sx // 2) % 2 else 0.0) - (0.05 if face == 'back' else 0.0), x, y))   # rags wound to the knee
    s.box('foot', *W['foot'], skin, plain, seed=35, light=-0.14, contrast=0.8)
    s.tone('foot', 'front', 1, 1, -0.3)
    for name, rows in (('strands', 'b.b. c.bb c.b. b.c. bb.c .b.b .c.b .c.. .d..'), ('train', 'b.b b.c c.b c.b bcb .c. bcb b.c c.b c.. d..')):
        s.box(name, *W[name], THREADS, plain, seed=37)
        tangle(s, name, rows)
    s.save('entity/sleepless.png'); eyes.save('entity/sleepless_eyes.png')

# ------------------------------------------------------------------ brushes for those who go on two legs
def calm(depth=0.045, cell=4.0):
    """Quiet stuff: broad patches a tone apart, longer than they are wide."""
    def f(sx, y, face, seed):
        return (_smooth(sx, y if face in ('top', 'bottom') else y * 0.5, seed, cell) - 0.5) * depth * 2
    return f

def drape(folds, depth=0.13, quiet=0.035, cell=4.0):
    """Cloth that hangs, with its folds where they are wanted: {how far round the cuboid: the row where the fold begins}. A fold deepens as it
    goes down, and the cloth beside it catches a little light."""
    still = calm(quiet, cell)
    def f(sx, y, face, seed):
        g = still(sx, y, face, seed)
        if face not in ('top', 'bottom'):
            for at, start in folds.items():
                if y >= start and -1 <= sx - at <= 1:
                    g += {0: -1.0, -1: 0.45, 1: -0.35}[sx - at] * depth * min(1.0, (y - start + 1) / 4.0)
        return g
    return f

def coil(depth=0.05, seam=3, run=5.0):
    """Thread wound round and round in even turns: each turn light on its back and dark where it dips to the next. Somewhere round it a turn
    climbs to the one above, as it must."""
    def f(sx, y, face, seed):
        if face in ('top', 'bottom'):
            return (0.5 if y % 2 else -0.5) * depth
        turn = y + (1 if sx >= seam else 0)
        return (depth if turn % 2 == 0 else -depth) + (_hash(int(sx // run), turn, seed) - 0.5) * depth * 0.5
    return f

def timber(depth=0.07, way='y'):
    """Wood: a few long streaks along the grain."""
    def f(sx, y, face, seed):
        a, b = (sx, y) if way == 'y' else (y, sx)
        return (_hash(a, b // 5, seed) - 0.5) * depth * 2
    return f

WOOD = cols('453224', '66503a', '8b6f52', 'b0916d', 'd0b48e', 'ead6b4')
STEEL = cols('4c4a66', '74729a', 'a3a2c2', 'cfcfe2', 'f4f4fc')
YARN = cols('2c1e5a', '44308a', '6048b4', '8468d4', 'a890ec', 'd0c0fa')
INDIGO = cols('1a1440', '281f60', '3a2d82', '5040a4', '6a58c2', '8c7cdc')

# ------------------------------------------------------------------ the Sandman, and the trader of lost things who wears his shape
def _sandman(coat, hat, trim, skin, beard, sackc, felt, sand, lost=False):
    s = Skin(128, 64)
    lining = [mix(c, K, 0.45) for c in coat[:4]]
    strap = cols('2e1d12', '4c321d', '6e4a2a', '94683e') if not lost else cols('14231c', '22382c', '34503e', '4c6c54')
    legs = cols('16121f', '231c33', '322a48', '443a5e') if not lost else cols('0a1714', '12251f', '1c352d', '294a3e')
    ink = rgb('2a2150') if not lost else rgb('0a2a22')
    # ---- the head: white hair right round under the hat, that runs into the beard along the jaw
    s.box('head', 28, 0, 8, 8, 8, skin, calm(0.03), seed=2, edges=0)
    s.rect('head', 'back', 0, 0, 8, 8, beard, push=-0.10)
    s.rect('head', 'top', 0, 0, 8, 8, hat, push=-0.25)
    s.rect('head', 'bottom', 0, 0, 8, 8, beard, push=-0.10)
    for face in ('right', 'left'):
        for y in range(8):
            for x in range(8):
                f = 7 - x if face == 'right' else x                                      # how far from the face
                if y <= 1 or f >= 4 or (y >= 5 and f <= 3) or (y == 2 and f >= 1):
                    s.rect('head', face, x, y, 1, 1, beard, push=-0.06 - (0.06 if f >= 6 else 0.0))
        ear = 4 if face == 'right' else 3
        s.rect('head', face, ear, 3, 1, 2, skin, push=0.10); s.tone('head', face, ear, 4, -0.15)
    s.stamp('head', 'front', 0, 0, """
HHHHHHHH
h......h
BBb..bBB
bwe..ewb
b.c..c.b
BbbbbbbB
HBBBBBBH
HHHHHHHH
""", {'H': beard[1], 'h': beard[2], 'b': beard[3], 'B': beard[2], 'e': ink, 'w': mix(beard[3], skin[4], 0.3),
      'c': mix(skin[3], rgb('dd8f7c'), 0.0 if lost else 0.55)})
    s.put('head', 'front', 1, 2, beard[4]); s.put('head', 'front', 6, 2, beard[4])
    for face in SIDES:                                                                   # the brim throws its shade on all of it
        for x in range(8):
            s.tone('head', face, x, 0, -0.34); s.tone('head', face, x, 1, -0.14)
    s.box('nose', 16, 27, 2, 3, 2, skin, plain, seed=3, light=0.04, edges=0.4)
    if not lost:
        for face in ('front', 'right', 'left'):
            for x in range(2):
                s.put('nose', face, x, 2, mix(s.get('nose', face, x, 2), rgb('d98474'), 0.4))
    s.box('beard', 34, 35, 7, 4, 3, beard, drape({4: 1, 7: 2, 9: 1}, 0.10, 0.03), seed=10, light=0.10, edges=0)
    s.rect('beard', 'front', 2, 1, 3, 1, (mix(skin[0], rgb('6a2a34'), 0.5) if not lost else skin[0]))
    s.tone('beard', 'front', 1, 0, 0.3); s.tone('beard', 'front', 5, 0, 0.3); s.tone('beard', 'front', 2, 0, 0.2); s.tone('beard', 'front', 4, 0, 0.2)
    s.box('beard_tip', 116, 28, 4, 4, 2, beard, drape({3: 0, 5: 1}, 0.10, 0.03), seed=11, light=0.10, edges=0)
    # ---- the hat
    s.box('brim', 60, 0, 14, 1, 14, hat, calm(0.05, 5), seed=4, edges=0)
    s.rect('brim', 'bottom', 0, 0, 14, 14, hat, push=-0.10)
    for i in range(14):
        for j in range(14):
            if i in (0, 13) or j in (0, 13):
                s.put('brim', 'top', i, j, s.shade(trim, 0.60 + (0.10 if i + j < 13 else -0.06), i, j))
            elif 2 < i < 11 and 2 < j < 11:
                s.tone('brim', 'top', i, j, -0.12)                                      # where the crown stands on it
    for x, y in ((1, 4), (11, 2), (12, 9), (4, 12)):
        s.put('brim', 'top', x, y, sand)
    for face in SIDES:
        s.rect('brim', face, 0, 0, 14, 1, hat, push=0.05)
    s.box('crown', 28, 16, 7, 3, 7, hat, calm(0.05), seed=6, light=0.02, edges=0)
    s.band('crown', 2, 1, trim, push=0.02)
    s.rect('crown', 'front', 2, 1, 3, 2, trim, push=0.22)                               # a buckle, cut like a crescent
    s.put('crown', 'front', 3, 1, s.shade(hat, 0.3, 0, 0))
    s.box('point', 96, 28, 5, 3, 5, hat, calm(0.05), seed=7, light=0.05, edges=0)
    s.box('point_mid', 116, 34, 3, 3, 3, hat, calm(0.05), seed=8, light=0.08, edges=0)
    for name, spots in (('point', (('front', 1, 1), ('left', 3, 0), ('back', 2, 1))), ('point_mid', (('right', 1, 1),))):
        for face, x, y in spots:
            s.put(name, face, x, y, sand)
    s.box('point_tip', 76, 30, 2, 2, 2, trim, plain, seed=9, light=0.10, edges=0.3)     # a small bell of gold
    s.put('point_tip', 'front', 0, 1, trim[0]); s.put('point_tip', 'back', 1, 1, trim[0])
    # ---- the coat: quiet cloth that closes down the middle, a belt, a collar edged with gold
    s.box('body', 0, 0, 8, 11, 6, coat, drape({9: 2, 17: 3, 23: 2, 26: 4}, 0.10), seed=12, edges=0)
    for y in range(11):
        s.tone('body', 'front', 4, y, -0.22)
    s.put('body', 'front', 3, 6, trim[3]); s.put('body', 'front', 3, 4, trim[3])
    s.band('body', 8, 2, strap, push=0.02); s.band('body', 9, 1, strap, push=-0.16)
    s.rect('body', 'front', 2, 8, 2, 2, trim, push=0.10)
    s.box('collar', 26, 26, 9, 2, 7, coat, calm(0.04), seed=13, light=0.10, edges=0)
    s.band('collar', 1, 1, trim, push=0.0)
    s.rect('collar', 'top', 1, 1, 7, 5, lining, push=-0.1)
    s.box('strap', 58, 30, 2, 1, 7, strap, plain, seed=14, light=0.06, edges=0.4)
    s.box('strap_front', 118, 10, 2, 8, 1, strap, plain, seed=15, light=0.05, edges=0)
    s.rect('strap_front', 'front', 0, 3, 2, 1, trim, push=0.05)                          # a buckle on each
    s.box('pouch', 118, 19, 3, 4, 2, sackc, calm(0.04), seed=16, light=0.02, edges=0.5)
    s.band('pouch', 0, 1, strap, push=0.08)
    s.put('pouch', 'front', 1, 1, sand); s.rect('pouch', 'top', 0, 0, 3, 2, [mix(c, sand, 0.55) for c in sackc], push=0.0)
    # the skirts: gold down the edge where they part, and along the hem
    s.box('skirt', 60, 15, 5, 8, 7, coat, drape({2: 2, 5: 3, 9: 2, 21: 1, 23: 3}, 0.13), seed=17, light=-0.02, edges=0)
    s.band('skirt', 7, 1, trim, push=-0.02)
    for y in range(7):
        s.rect('skirt', 'front', 4, y, 1, 1, trim, push=-0.02)
    s.rect('skirt', 'left', 0, 0, 7, 8, lining, push=0.0)                               # the side the other half hides
    s.rect('skirt', 'bottom', 0, 0, 5, 7, lining, push=0.05)
    for face, x, y in (('front', 1, 5), ('right', 4, 5), ('right', 1, 4), ('back', 2, 5)):
        s.put('skirt', face, x, y, sand)
    # ---- the sack: burlap that bellies out at the bottom, a cord about its neck, and in its open mouth the sand
    s.box('sack_top', 0, 17, 7, 5, 5, sackc, drape({1: 1, 3: 0, 7: 1, 10: 0, 14: 1, 18: 0, 21: 1}, 0.10), seed=18, light=0.02, edges=0)
    s.box('sack_low', 84, 15, 10, 6, 7, sackc, calm(0.05, 4), seed=19, light=0.02, edges=0.5)
    for face, x, y, sx in s.each('sack_low'):
        if y == 5:
            s.tone('sack_low', face, x, y, -0.10)
    s.stamp('sack_low', 'back', 5, 0, """
.z..
zPPP
.PppZ
.PppZ
..z..
""", {'z': sackc[0], 'Z': mix(sackc[0], K, 0.2), 'P': hat[3], 'p': hat[2]})              # a patch cut from an old hat, sewn on
    s.stamp('sack_low', 'back', 1, 3, 'x.x', {'x': sackc[1]})
    s.box('neck', 76, 37, 4, 2, 3, strap, plain, seed=20, light=0.04, edges=0)
    s.band('neck', 1, 1, trim, push=-0.05)
    s.box('ruffle', 96, 36, 6, 2, 4, sackc, drape({1: 0, 5: 0, 7: 0, 12: 0, 16: 0}, 0.12), seed=21, light=0.08, edges=0)
    s.rect('ruffle', 'top', 1, 1, 4, 2, [mix(c, sand, 0.7) for c in sackc[1:]], push=0.12)
    s.put('ruffle', 'top', 2, 1, mix(sand, rgb('ffffff'), 0.5)); s.put('ruffle', 'top', 4, 2, mix(sand, rgb('ffffff'), 0.3))
    # ---- arms and legs
    s.box('upper', 84, 28, 3, 6, 3, coat, calm(0.04), seed=22, light=0.0, edges=0)
    s.box('sleeve', 0, 27, 4, 5, 4, coat, drape({2: 1, 9: 1}, 0.09), seed=23, light=0.05, edges=0)
    s.band('sleeve', 4, 1, trim, push=0.0)
    s.rect('sleeve', 'bottom', 0, 0, 4, 4, lining, push=-0.05)
    s.box('hand', 0, 36, 3, 3, 3, skin, plain, seed=24, edges=0.3)
    for face in ('front', 'back', 'right', 'left'):
        s.tone('hand', face, 1, 2, -0.18)
    s.box('leg', 116, 0, 3, 7, 3, legs, calm(0.05, 3), seed=25, edges=0)
    s.box('shoe', 16, 35, 4, 3, 5, felt, calm(0.04), seed=26, edges=0.4)
    s.band('shoe', 0, 1, trim, push=-0.10)
    s.box('toe', 54, 38, 2, 2, 2, felt, plain, seed=27, light=0.08, edges=0.3)
    s.rect('toe', 'top', 0, 0, 2, 2, trim, push=-0.05)
    return s

@creature
def sandman():
    s = _sandman(cols('171748', '21215f', '2d2e79', '3e4096', '5557b2', '7274cc'), cols('25195a', '35257a', '483398', '5e47b4', '7a62cc', '9880e0'), GOLD,
                 cols('8e604a', 'b4825f', 'd8a67e', 'eec69e', 'f9dec2'), cols('8b8fa8', 'b0b5cb', 'd2d6e6', 'eceff8', 'ffffff'),
                 cols('5f4a28', '806839', 'a38a4c', 'c2a966', 'dcc688', 'eeddaa'), cols('3a1e4a', '542c66', '723e86', '9356a4'), rgb('ffd966'))
    s.save('entity/sandman.png')

@creature
def lost_trader():
    # one who went looking for a lost thing and never woke: the same coat and hat, gone the green of old copper, worn to rags, moss in the folds
    s = _sandman(cols('123229', '1b473b', '275f4f', '357a66', '4a9780', '68b49a'), cols('0f2a22', '183e33', '245546', '336e5b', '478a73', '62a68c'),
                 cols('2f5e4e', '4b8a72', '6cb494', '98d8b6', 'c8f6dc'), cols('3a6050', '527c69', '6e9a85', '8db7a2', 'b0d4c1'),
                 cols('47705f', '6c9a86', '96c2ab', 'c0e2ce', 'e4fbee'), cols('343a28', '4d5439', '6a724e', '8a9268', 'aab286', 'c8cfa6'),
                 cols('12302a', '1c463c', '2a5e50', '3c7866'), rgb('c8ffe0'), lost=True)
    moss = cols('35591f', '4d7a2c', '6d9a3e', '93ba58')
    def grow(part, face, spots):
        for x, y, n in spots:                                                            # a cushion of it along an edge, uneven below
            for k in range(n):
                s.rect(part, face, x + k, y, 1, 1, moss, push=0.10 - 0.04 * k)
                if _hash(x + k, y, 19) > 0.45:
                    s.rect(part, face, x + k, y + 1, 1, 1, moss, push=-0.08)
    grow('brim', 'top', ((9, 11, 3), (2, 2, 2))); grow('crown', 'left', ((1, 0, 3),)); grow('body', 'front', ((0, 2, 2),)); grow('collar', 'back', ((2, 0, 4),))
    grow('sack_low', 'back', ((0, 0, 4),)); grow('sack_low', 'left', ((3, 1, 3),)); grow('sack_top', 'back', ((3, 2, 3),)); grow('skirt', 'right', ((1, 1, 3),))
    grow('upper', 'right', ((0, 1, 2),)); grow('shoe', 'right', ((1, 1, 2),)); grow('skirt', 'back', ((2, 3, 2),))
    none = (0, 0, 0, 0)
    for x, y, face, i in ((3, 13, 'front', 3), (4, 13, 'front', 4), (0, 6, 'right', 6), (13, 9, 'left', 4), (13, 10, 'left', 3), (8, 0, 'back', 5)):
        s.put('brim', 'top', x, y, none); s.put('brim', 'bottom', x, y, none); s.put('brim', face, i, 0, none)      # bites out of the brim
    s.put('brim', 'top', 3, 12, none); s.put('brim', 'bottom', 3, 12, none)
    for face, long in (('right', (1, 0, 2, 1, 0, 0, 1)), ('front', (0, 1, 2, 0, 1)), ('left', (1, 0, 0, 2, 1, 0, 1)), ('back', (1, 2, 0, 0, 1))):
        for x, n in enumerate(long):                                                     # and the hem of the coat in tatters
            for k in range(n):
                s.put('skirt', face, x, 7 - k, none)
    s.rect('skirt', 'bottom', 0, 0, 5, 7, none)
    s.save('entity/lost_trader.png')

# ------------------------------------------------------------------ the dream moth
# the fore wing and the hind wing of its right side, seen from above, the tip to the left and the fore edge upward
MOTH_FORE = """
..XXXX.........
.XXXXXXXX......
XXXXXXXXXXX....
XXXXXXXXXXXXX..
.XXXXXXXXXXXXX.
.XXXXXXXXXXXXXX
..XXXXXXXXXXXXX
..XXXXXXXXXXXXX
...XXXXXXXXXXXX
....XXXXXXXXXXX
.....XXXXXXXXXX
.......XXXXXXXX
"""
MOTH_HIND = """
....XXXXXXX
..XXXXXXXXX
.XXXXXXXXXX
XXXXXXXXXXX
XXXXXXXXXXX
XXXXXXXXXXX
XXXXXXXXXX.
.XXXXXXXXX.
.XXXXXXXX..
..XXXXXX...
...XXX.....
...XX......
"""

@creature
def dream_moth():
    f = Form.read('client/model/DreamMothModel.java')
    fuzz = Stuff(('4c3c80', '7560ae', 'a48fd2', 'cdbcec', 'ece2fb', 'fffaf2'), n=9, round=0.55, contrast=0.85, grain=(1.6, 0.12), rise=0.0, shade=0.30, lift=0.02)
    f.lay('body$', fuzz)
    f.lay(r'body\.1', fuzz.but(ramp=('8f7ab0', 'c3aed0', 'e8d8e2', 'fbf1e6', 'fffdf6'), n=8, grain=(1.3, 0.16), lift=0.05))         # the ruff
    f.lay('head$', Stuff(('1c1438', '30245c', '4a3a82', '6b58a8', '9683cc'), n=8, round=0.6, grain=(2.0, 0.05), rise=0.0, shade=0.2))
    f.lay('eye', Stuff(('0a0712', '161026', '2a2146', '4c4078'), n=5, round=0.9, grain=None, rise=0.0, shade=0.0, lift=-0.12))
    tail = Stuff(('43347a', '6853a4', '937cc8', 'bba6e4', 'dfd0f6', 'f8f0fa'), n=9, round=0.6, grain=(1.6, 0.08), rise=0.0, shade=0.25)
    f.lay('abdomen', tail)
    f.paint(only=[n for n in f.geo if n in f.stuff])
    gold = tones('7d4a14', 'b9742a', 'e8a93a', 'ffd966', 'fff2b8', n=8)
    def rings(t):                                                                      # a thin gold ring, a dark one before it, right round the tail
        z = int(t.lz + (0.0 if t.part == 'abdomen' else 4.0))
        if t.face in ('front', 'back'):
            return None
        up = 0.5 - t.ny * 0.45 + (0.16 if t.face in ('left', 'right') and t.fy == 0 else -0.16 if t.face in ('left', 'right') and t.fy == t.fh - 1 else 0.0)
        if z % 3 == 1:
            return gold[max(0, min(7, int(2.0 + 3.6 * up)))]
        if z % 3 == 0:
            return -0.10
    f.over(rings, ['abdomen', 'abdomen_end', 'abdomen_end.1'])
    f.over(lambda t: gold[5] if t.face == 'back' else None, ['abdomen_end.1'])
    for face, x, y in (('front', 0, 0), ('right', 1, 0), ('top', 0, 1)):                # the light in its eyes
        f.put('eye_right', face, x, y, rgb('f6f0ff'))
    # three thin legs a side, hanging: the rest of their box is clear
    f.over(lambda t: 'clear', ['legs'])
    for face in ('right', 'left'):
        for x in (0, 2, 4):
            for y in range(3 if x != 2 else 2):
                f.put('legs', face, x, y, rgb('3a2c68') if y < 1 else rgb('231a44'))
    # feelers: a stem and the barbs of a feather on both sides of it
    plume = """
gg.....
.gg.f..
f.gg.f.
.f.ggf.
..f.fgg
"""
    fx, fy, fw, fh = f.faces('feeler_right')['front']; bx = f.faces('feeler_right')['back'][0]
    for y, row in enumerate(plume.strip('\n').split('\n')):
        for x, ch in enumerate(row):
            if ch != '.':
                c = {'g': gold[6], 'f': gold[4]}[ch]
                f.set(fx + x, fy + y, c); f.set(bx + fw - 1 - x, fy + y, moved(c, -0.10))
    # ---- the wings
    wing = tones('2a1c58', '463191', '6b50c2', '9478e0', 'bda4f4', 'e2d2ff', n=10)
    pale = tones('b9a0e0', 'e6d6f8', 'fff8ea', n=5)
    dark = rgb('1f1544')
    def paint(name, art, eye):
        rows = art.strip('\n').split('\n')
        h, w = len(rows), len(rows[0])
        fx, fy, fw, fh = f.faces(name)['top']; ux = f.faces(name)['bottom'][0]
        solid = lambda x, y: 0 <= x < w and 0 <= y < h and rows[y][x] == 'X'
        # how far each spot is from the free edge of the wing; the side by which it hangs on the body does not count
        def rim(x, y, r):
            return any(not solid(x + i, y + j) and x + i < w for i in range(-r, r + 1) for j in range(-r, r + 1) if abs(i) + abs(j) <= r)
        for y in range(h):
            for x in range(w):
                if not solid(x, y):
                    continue
                out = math.hypot((w - x) / w, (y - h * 0.42) / h * 0.9)                    # 0 at the root
                v = 0.10 + 0.66 * min(1.0, out) + (_smooth(x, y * 1.2, 5 + eye, 3.0) - 0.5) * 0.10
                c = wing[max(0, min(9, int(v * 9 + 0.5)))]
                ang = math.atan2(y - h * 0.40, w + 1.5 - x)                                # veins fan out from the root
                if out < 0.95 and any(abs(ang - a) * (w - x + 1) < 0.55 for a in (-0.42, -0.05, 0.36, 0.80)):
                    c = moved(c, -0.055)
                if rim(x, y, 1):
                    c = dark if (x > 1 or y > 1) else wing[1]
                elif rim(x, y, 2) and x < w * 0.72:
                    c = pale[3 if (x + y) % 2 else 2]                                      # inside the dark hem a pale one
                f.set(fx + x, fy + h - 1 - y, c)
        # on the fore wing an eye, on the hind one a moon
        def spot(cx, cy, art, pal):
            for j, r in enumerate(art.split('/')):
                for i, ch in enumerate(r):
                    if ch != '.':
                        f.set(fx + cx + i, fy + h - 1 - (cy + j), pal[ch])
        pal = {'d': rgb('241850'), 'g': gold[4], 'G': gold[6], 'k': rgb('0d0818'), 'w': rgb('ffffff'), 'l': gold[5]}
        if eye:
            spot(4, 3, '.ddd./dlGld/dGkGd/dgwgd/.ddd.', pal)
        else:
            spot(3, 4, '.ddd./dGldd/dGddd/dgGld/.ddd.', pal)
        for y in range(h):                                                                  # the under side is the same, duller and warmer
            for x in range(w):
                c = f.px[fx + x, fy + y]
                if c[3]:
                    f.px[ux + x, fy + y] = blend(c, rgb('8f7aa8'), 0.42)
    paint('upper_right', MOTH_FORE, 1); paint('lower_right', MOTH_HIND, 0)
    f.save('entity/dream_moth.png')

# ------------------------------------------------------------------ the Drowser: a small heaped cloud with a sleeping face and a light under it
@creature
def drowser():
    f = Form.read('client/model/DrowserModel.java')
    glow, wake = Skin(f.w, f.h), Skin(f.w, f.h)
    cloud = Stuff(('8c80b8', 'b0a2cc', 'd3c4d6', 'efe2d6', 'fbf3dc', 'fffcec'), n=11, round=0.55, contrast=0.72, grain=(3.0, 0.05), rise=0.26, shade=0.50, lift=0.24)
    thick = [n for n in f.geo if n.startswith(('root', 'puff')) and not n.endswith('.1')]
    mist = [n for n in f.geo if n.endswith('.1')]
    f.lay([n + '$' for n in thick], cloud)
    f.lay([n.replace('.', r'\.') + '$' for n in mist], cloud.but(alpha=84, solid=False, shade=0.0, lift=0.24, grain=(3.0, 0.03)))
    # the drop: clear, so that the light in it is seen, and thinner the further down
    f.lay('tail$', cloud.but(alpha=150, solid=False, lift=0.06, shade=0.25)); f.lay('tail_mid$', cloud.but(alpha=132, solid=False, lift=0.02, shade=0.0))
    f.lay('tail_tip$', cloud.but(alpha=92, solid=False, lift=0.0, shade=0.0))
    f.lay('light$', Stuff(('e8a93a', 'ffd966', 'fff2b8', 'ffffff'), n=6, round=0.9, lift=0.25, rise=0.0, shade=0.0, grain=None, solid=False))
    f.paint()
    def wisp(t):
        """Mist has no corners: it thins out from the middle of each side of its box and is gone before the edge."""
        a, b = (t.fx + 0.5) / t.fw * 2 - 1, (t.fy + 0.5) / t.fh * 2 - 1
        r = (abs(a) ** 2.6 + abs(b) ** 2.6) ** (1 / 2.6) + (_smooth(t.x + t.z, t.y * 1.3, 41, 2.2) - 0.5) * 0.30
        o = f.px[t.u, t.v]
        return 'clear' if r > 0.97 else (o[0], o[1], o[2], 52) if r > 0.78 else None
    f.over(wisp, mist)
    warm = [rgb('f6c878'), rgb('ffe2a0')]
    def lit(t):
        """The light under it warms the foot of the cloud."""
        d = math.sqrt((t.x * 0.8) ** 2 + (t.y - 17.6) ** 2 + (t.z * 0.7) ** 2)
        o = f.px[t.u, t.v]
        k = max(0.0, 1.0 - d / 6.2)
        if t.part.endswith('.1') or k <= 0.02:
            return None
        k = round(k * 5) / 5
        c = blend(o, warm[1], min(0.75, k * 0.9))
        return (c[0], c[1], c[2], o[3])
    f.over(lit, thick + ['tail', 'tail_mid'])
    # its face: asleep. Two lids drawn down, a blush, a small mouth fallen open
    lid, soft_lid, mouth, blush = rgb('4c4076'), rgb('7a6c9c'), rgb('5c4878'), rgb('f2b9ae')
    f.stamp('root', 'front', 0, 0, """
............
............
............
.s..s..s..s.
..dd....dd..
bb...oo...bb
.....tt.....
............
""", {'d': lid, 's': soft_lid, 'b': blush, 'o': mouth, 't': rgb('d98f97')})
    # what shines in the dark: the light in its drop, and through the lids a little of it; roused, two wide eyes
    def shine(t):
        d = math.sqrt(t.x ** 2 + (t.y - 17.4) ** 2 + (t.z * 0.9) ** 2)
        k = max(0.0, 1.0 - d / (6.2 if t.part.startswith('tail') else 4.6)) * (1.0 if t.part.startswith('tail') else 0.5)
        k = round(k * 7) / 7
        if k > 0:
            glow.set(t.u, t.v, (int(236 * k), int(170 * k), int(78 * k), 255)); wake.set(t.u, t.v, (int(255 * k), int(170 * k), int(70 * k), 255))
    f.over(shine, ['tail', 'tail_mid', 'root'])
    for face in ('top', 'bottom', 'front', 'back', 'left', 'right'):
        fx, fy, fw, fh = f.faces('light')[face]
        for y in range(fh):
            for x in range(fw):
                glow.px[fx + x, fy + y] = rgb('ffd966'); wake.px[fx + x, fy + y] = rgb('ffe89a')
    for g in (glow, wake):
        g.boxes = f.boxes
    wake.stamp('root', 'front', 0, 0, """
............
..gg....gg..
.gWWg..gWWg.
.gWWg..gWWg.
.gkkg..gkkg.
..gg....gg..
............
............
""", {'g': rgb('b9742a'), 'W': rgb('ffd966'), 'k': rgb('201408')})
    f.save('entity/drowser.png'); glow.save('entity/drowser_glow.png'); wake.save('entity/drowser_glow_roused.png')

# ------------------------------------------------------------------ the cloud sheep
@creature
def cloud_sheep():
    f = Form.read('client/model/CloudSheepModel.java')
    wool = Stuff(('7d88c0', 'a7b3de', 'cbd6f0', 'e4ebfa', 'f6f9ff', 'ffffff'), n=11, round=0.55, contrast=0.68, grain=(3.4, 0.06), rise=0.22, shade=0.34, lift=0.20)
    hide = Stuff(('201d3c', '332f58', '4a4576', '676096', '8a82b6', 'aca4d0'), n=9, round=0.45, contrast=0.8, grain=(2.5, 0.05), rise=0.12, shade=0.30, lift=-0.02)
    f.lay(['body', 'head', 'ear', 'leg'], hide)
    f.lay([r'head\.1'], hide.but(lift=0.22, round=0.3))
    f.lay(['wool', 'puff', 'tail', 'fringe'], wool)
    f.paint()
    for name, face, x, y in (('puff_top', 'top', 5, 4), ('wool', 'top', 1, 2), ('puff_left', 'left', 5, 3), ('puff_right', 'right', 1, 2), ('puff_rump', 'back', 5, 1), ('puff_nape', 'top', 1, 1)):
        f.put(name, face, x, y, rgb('fff0b4'))                                         # motes of dream caught in the wool
    # shorn, there is stubble of cloud on it, left by the shears: short tufts that lie along the body
    def tuft(t):
        if t.part == 'body' and t.face != 'bottom' or t.part == 'head' and t.face == 'top':
            k = _hash(int(round(t.z + 20)) // 2, int(round((t.y if t.face not in ('top',) else t.x) + 20)), 5 if t.x > 0 else 11)
            if k > 0.80:
                return blend(f.px[t.u, t.v], rgb('c4d0f0'), 0.46 if k > 0.90 else 0.26)
    f.over(tuft, ['body', 'head'])
    # the face: heavy lids over mild eyes, a pale muzzle with a pink nose
    f.stamp('head', 'front', 0, 0, """
......
ll..ll
kw..wk
......
......
""", {'l': rgb('8a82b6'), 'w': rgb('f4f6ff'), 'k': rgb('0f0c1e')})
    f.stamp('head.1', 'front', 0, 0, """
.nn.
.mm.
""", {'n': rgb('f0a8bc'), 'm': rgb('4a4576')})
    f.rect('ear_left', 'front', 1, 0, 2, 1, rgb('b57f9f')); f.rect('ear_left', 'front', 1, 1, 2, 1, rgb('9a6a90'))
    f.band('leg0', 3, 1, rgb('141126'))                                                # small hooves
    f.save('entity/cloud_sheep.png')

# ------------------------------------------------------------------ the rag guardian: a doll sewn of patches
@creature
def rag_guardian():
    f = Form.read('client/render/DreamersRenderers.java', 'Doll')
    weave = lambda t, seed: ((t.v % 2) - 0.5) * 0.045 + (noise3(t.p, 2.2, seed) - 0.5) * 0.10
    sack = Stuff(('6a5636', '8d774c', 'b39b68', 'd2bd8a', 'e9d9b0', 'f8efd4'), n=10, round=0.5, contrast=0.8, grain=weave, rise=0.10, shade=0.34, lift=0.06)
    strands = lambda t, seed: np_wave(t.u, t.v, t.f)
    yarn = Stuff(('5a2016', '863420', 'b4522a', 'd9773c', 'f29f5c', 'ffcf92'), n=10, round=0.6, contrast=0.9, grain=strands, rise=0.05, shade=0.30, lift=0.02)
    f.lay(['root', 'head$', 'arm', 'leg'], sack)
    f.lay(['mop', 'bunch'], yarn)
    f.lay('skirt', sack)
    f.lay(r'head\.1', Stuff(('145a5a', '1f8a86', '3cc0b4', '8cecd8'), n=5, round=0.5, grain=None, rise=0, shade=0)); f.lay(r'head\.2', Stuff(('7a1a20', 'b8322e', 'e8604a', 'ffa884'), n=5, round=0.5, grain=None, rise=0, shade=0))
    f.lay('bell', Stuff(('7a4a14', 'b9742a', 'e8a93a', 'ffd966', 'fff6c8'), n=8, round=0.7, contrast=1.2, grain=None, rise=0, shade=0.2))
    f.paint()
    dark = rgb('3a2618')
    # the dress: patches of old cloth, each lit as the sack under it was, sewn with a pale thread
    cloth_ = {'v': tones('33246c', '4d3a94', '6b55b6', '9480d6', n=8), 'b': tones('1f3368', '32549a', '4d7cc4', '86aee6', n=8), 'g': tones('8a5a1a', 'c0862c', 'e6b24a', 'fbdc8c', n=8),
              'r': tones('6a1826', '9c2c34', 'cc4c46', 'f08a70', n=8)}
    def patch(t, k, up=0.0):
        L = lab(f.px[t.u, t.v])[0]                                                       # how light the sack is here, that light the patch is
        r = cloth_[k]
        return r[max(0, min(7, int((L - 0.46 + up) / 0.42 * 7 + 0.5)))]
    def bodice(t):
        if t.face in ('top', 'bottom'):
            return patch(t, 'v')
        s = t.fx + {'right': 0, 'front': 3, 'left': 8, 'back': 11}[t.face]
        if t.fy == 0:
            return None                                                                  # the neck of the sack shows
        k = 'v' if s in (0, 1, 2, 3, 4) else 'b' if s in (5, 6, 7, 8) else 'v' if s in (9, 10, 11) else 'g' if s in (12, 13) else 'b'
        if t.face == 'front' and t.fx == 2:
            return dark if t.fy % 2 else patch(t, 'v', 0.12)                             # the lacing down its front
        return patch(t, k)
    f.over(bodice, ['root'])
    hem = 'vvvbbbbgggrrrrvvvbbbbgggrrr'
    def dress(t):
        if t.face in ('top', 'bottom'):
            return patch(t, 'v', -0.05 if t.face == 'bottom' else 0.0)
        s = t.fx + {'right': 0, 'front': 5, 'left': 12, 'back': 17}[t.face]
        k = hem[s % len(hem)]
        if t.fy == 2 and s % 2 == 0:
            return rgb('f4e9c8')                                                         # running stitches at the hem
        if s and hem[s % len(hem)] != hem[(s - 1) % len(hem)] and t.fy == 1:
            return dark
        return patch(t, k)
    f.over(dress, ['skirt'])
    # sleeves, and hands tied off at the wrist; striped stockings and dark shoes
    for name, k in (('arm_left', 'v'),):
        f.over(lambda t: patch(t, k) if t.fy < 3 and t.face not in ('bottom',) else dark if t.fy == 3 and t.face not in ('top', 'bottom') else None, [name])
    f.over(lambda t: (dark if t.fy == 4 else patch(t, 'r', 0.05) if t.fy % 2 == 0 else None) if t.face not in ('top', 'bottom') else dark if t.face == 'bottom' else None, ['leg_left'])
    # the face: a stitched smile, a blush, a patch on the brow; the buttons are sewn on through two holes
    f.stamp('head', 'front', 0, 0, """
.......
.......
.......
.......
px...xp
..xxx..
.......
""", {'x': rgb('6a3424'), 'p': rgb('e0927e')})
    f.stamp('head', 'left', 1, 3, 'bb\nbb', {'b': cloth_['v'][5]}); f.put('head', 'left', 3, 4, rgb('f4e9c8')); f.put('head', 'left', 0, 3, rgb('f4e9c8'))
    for n, c in (('head.1', 'b8f4e6'), ('head.2', 'ffc4a8')):                          # a glint, and the thread that holds it
        f.put(n, 'front', 0, 0, rgb(c)); f.put(n, 'front', 1, 1, dark)
    # strands that hang over the brow; ribbons on the bunches; the slot of the bell
    for x, y in ((0, 2), (3, 2), (6, 2), (0, 3), (6, 3)):
        f.put('head', 'front', x, y, yarn.ramp[4 if y == 3 else 5])
    for face in ('right', 'left'):
        for x, y in ((0, 2), (1, 2), (2, 2), (3, 2), (4, 2), (5, 2), (1, 3), (4, 3)):
            if not (face == 'left' and y == 3):
                f.put('head', face, x, y, yarn.ramp[4 - y % 2 + (x % 2)])
    f.over(lambda t: -0.09 if t.face == 'top' and t.fx in (3, 4) and t.fy > 0 else None, ['mop'])          # the parting
    f.band('bunch_left', 1, 1, cloth_['v'][5]); f.band('bunch_left', 4, 1, yarn.ramp[3])
    for face in ('front', 'back'):
        f.stamp('bell', face, 0, 0, '...\nddd\n.k.', {'d': rgb('b9742a'), 'k': rgb('4a2a0c')})
    f.save('entity/rag_guardian.png'); f.save('block/rag_guardian.png')

def np_wave(u, v, face):
    """Strands of yarn: each two texels wide, light on its back."""
    import numpy as np
    across = u
    return np.where(face == 0, 0.5, 1.0) * np.where(across % 2 == 0, 0.07, -0.06) + np.where(face == 0, 0.0, 1.0) * ((v * 3 + u) % 5 == 0) * -0.05

# ------------------------------------------------------------------ the raft
@creature
def raft():
    """Logs of sleep wood, two poles lashed over them with golden thread, a pillow of cloud wool."""
    f = Form.read('client/render/ToolRenderers.java', 'Raft')
    bark = Stuff(('44386c', '62538e', '8472b2', 'a593d0', 'c5b5e6', 'e2d7f6'), n=11, round=0.75, contrast=0.9, grain=(3.0, 0.05), rise=0.0, shade=0.30, lift=0.06)
    f.lay(['log', 'inner', 'keel'], bark)
    f.lay('tie', Stuff(('5c4a78', '7f6ba0', 'a591c6', 'c9b8e4', 'e8dcf6'), n=8, round=0.7, grain=(2.0, 0.05), rise=0.0, shade=0.2, lift=0.08))
    f.lay('pillow', Stuff(('8d97c8', 'b4bfe4', 'd6def5', 'eef2fc', 'ffffff'), n=9, round=0.6, contrast=0.8, grain=(2.6, 0.07), rise=0.0, shade=0.36, lift=0.14))
    f.paint()
    rope = tones('8a6428', 'bd9244', 'e6c477', 'f8e4ae', 'fff8dc', n=7)
    ring = tones('8a78b8', 'a897d2', 'c8bae8', 'e4daf8', 'f6f0ff', n=6)
    # bark: long furrows that run with the log, and rings where branches were; the ends are sawn, a golden heart in each
    def wood(t):
        if t.face in ('front', 'back'):
            r = max(abs(t.fx - 1.5), abs(t.fy - 1.5))
            return M_gold[5 if t.fx + t.fy < 3 else 4] if r < 1 else ring[1] if (t.fx in (0, 3)) and (t.fy in (0, 3)) else ring[4 if t.fy < 2 else 2 if t.fy == 3 else 3]
        across, along = (t.fx, t.fy) if t.face in ('top', 'bottom') else (t.fy, t.fx if t.face == 'left' else t.fw - 1 - t.fx)
        seed = {'log_right': 3, 'inner_right': 11, 'keel': 19}.get(t.part, 5)
        knot = (along + seed) % 11
        if knot == 0 and across in (0, 1, 2):
            return -0.13
        if knot == 1 and across in (0, 1, 2):
            return 0.06
        if _hash(across + seed, along // 5, 7) > 0.62:
            return -0.055
    M_gold = tones('8a5a1a', 'c98a2c', 'f0b84a', 'ffdf80', 'fff4c4', n=7)
    f.over(wood, ['log_right', 'inner_right', 'keel'])
    # the lashings: three turns of thread over each log
    logs = (-9.0, -4.6, 0.0, 4.6, 9.0)
    def lash(t):
        for c in logs:
            d = t.x - c
            if abs(d) < 1.1:
                k = 0 if d < 0 else 1
                up = {'top': 1, 'front': 0, 'back': 0, 'bottom': -2}.get(t.face, 0)
                return rope[max(0, min(6, 3 + up - k + (0 if t.fy == 0 else -1)))]
    f.over(lash, 'tie')
    f.over(lambda t: rope[3 if t.fx % 3 else 2] if t.face in ('left', 'right', 'front', 'back') and t.fy == 1 and t.part == 'pillow' else None, ['pillow'])      # piping
    for x, y in ((2, 2), (6, 4)):
        f.put('pillow.1', 'top', x, y, rgb('fff0b4'))
    f.save('entity/raft.png')

# ------------------------------------------------------------------ shared stuff of nightmares
NIGHT = cols('07050c', '0f0a1a', '1a132e', '271e46', '3a2f62', '54478a')
BONE = cols('3a3448', '5e586c', '8a8496', 'b6b0be', 'dcd6de', 'f6f2f4')
EMBER = cols('3a0a14', '7a1622', 'c23a34', 'ff7a4a', 'ffc890')

HIDE = cols('08060e', '120d1e', '1d1532', '2b1e46', '3d2a5c', '553c78')
HORN = cols('1c1430', '372e4e', '5d5474', '8d849c', 'bdb4c2', 'e6dfe4')
COALS = cols('2a0610', '5e101a', 'a82c22', 'ea642e', 'ffb056', 'ffeab0')
GUM = cols('1c0509', '3c0b14', '66141e', '8e2028', 'b83a38')

def thorn(s, name, ramp, steps=(1, 2), light=0.0):
    """A plate that stands on edge: dark at the root, pale at the point, its hind edge cut back in steps."""
    u, v, w, h, d = s.boxes[name][:5]
    for face, col, fw in flanks(s, name):
        for y in range(h):
            for i in range(fw):
                s.put(name, face, col(i), y, s.shade(ramp, 0.98 - y / max(1, h - 1) * 0.80 - i * 0.10 + light, i, y))
        for y, n in enumerate(reversed(steps)):
            for k in range(n):
                s.put(name, face, col(fw - 1 - k), y, (0, 0, 0, 0))
    for y in range(h):
        s.put(name, 'front', 0, y, s.shade(ramp, 1.0 - y / max(1, h - 1) * 0.75 + light, 0, y))
        s.put(name, 'back', 0, y, (0, 0, 0, 0) if y < len(steps) else s.shade(ramp, 0.62 - y / max(1, h - 1) * 0.5 + light, 0, y))
    for z in range(d):                                                                  # its upper edge: only the point is left of it
        s.put(name, 'top', 0, z, s.shade(ramp, 1.0 + light, 0, z) if z >= max(steps) else (0, 0, 0, 0))

# ------------------------------------------------------------------ the Nightmare one dreams oneself
NIGHTMARE_SHEET = (128, 64)
NIGHTMARE = dict(hem_5=(0, 0, 5, 16, 1), fore=(12, 0, 2, 14, 2), cage=(20, 0, 10, 9, 6), claw=(20, 0, 1, 4, 1), tine=(46, 0, 1, 4, 1), upper=(52, 0, 3, 12, 3),
    skull=(64, 0, 8, 6, 7), claw_s=(64, 0, 1, 3, 1), tine_s=(87, 0, 1, 3, 1), jaw=(94, 0, 3, 2, 10), shin=(94, 0, 2, 8, 2), muzzle=(110, 0, 4, 4, 5),
    beam=(120, 9, 1, 8, 1), beam_t=(124, 9, 1, 7, 1), cloak_5=(93, 12, 5, 11, 1), thigh=(105, 12, 3, 9, 3), mantle=(57, 13, 11, 4, 7), heart=(16, 15, 8, 7, 4),
    waist=(40, 15, 3, 8, 3), hoof=(52, 15, 3, 2, 3), neck=(0, 17, 3, 6, 3), nose=(113, 20, 3, 3, 4), pelvis=(48, 24, 5, 4, 4), palm=(62, 24, 3, 2, 2))

def torn(s, name, seed, deep=6, rim=None, faces=('front', 'back')):
    """The lower end of a hanging cloth: torn to tongues of unlike length, two or three pixels wide, with a rim that catches a little light."""
    w, h = s.boxes[name][2:4]
    long, x = [], 0
    while x < w:                                                                        # one tongue after another, no two alike
        n = 1 + int(_hash(x, 1, seed) * 2.99); cut = int(_hash(x, 2, seed) * (deep + 0.99))
        long += [cut] * n; x += n
    for k, cut in enumerate(long[:w]):
        for face in faces:
            c = k if face == 'front' else w - 1 - k
            for y in range(h - cut, h):
                s.put(name, face, c, y, (0, 0, 0, 0))
            if rim:
                s.put(name, face, c, h - cut - 1, rim)
    for z in range(s.boxes[name][4]):
        for x in range(w):
            s.put(name, 'bottom', x, z, (0, 0, 0, 0))
    for face, k in (('right', 0), ('left', w - 1)):
        for y in range(h - long[k], h):
            for z in range(s.boxes[name][4]):
                s.put(name, face, z, y, (0, 0, 0, 0))

@creature
def nightmare():
    s, eyes = Skin(*NIGHTMARE_SHEET), Skin(*NIGHTMARE_SHEET)
    W = NIGHTMARE
    pelt = fur(4, 0.06)
    # the skull of a stag: a broad brow, sockets one could put a fist in, and far down in each of them an ember
    s.box('skull', *W['skull'], BONE, soft(4, 0.05), seed=3, light=0.02, contrast=0.8)
    s.stamp('skull', 'front', 0, 0, """
........
kk....kk
kkk..kkk
kkk..kkk
.k....k.
d......d
""", {'k': rgb('120b1c'), 'd': -0.25})
    for x, y, v in ((1, 2, 0.92), (0, 2, 0.62), (1, 3, 0.45), (6, 2, 0.92), (7, 2, 0.62), (6, 3, 0.45)):
        shine(s, eyes, 'skull', 'front', x, y, s.shade(COALS, v, x, y), day=0.45, night=0.85)
    for face, col, fw in flanks(s, 'skull'):
        for i, y in ((0, 1), (0, 2), (0, 3), (1, 1), (1, 2), (1, 3), (0, 4)):
            s.put('skull', face, col(i), y, rgb('120b1c'))
        shine(s, eyes, 'skull', face, col(0), 2, s.shade(COALS, 0.5, 0, 2), day=0.45, night=0.85)
        for i, y in ((3, 4), (4, 4), (3, 5)):
            s.tone('skull', face, col(i), y, -0.35)                                      # the hollow under the cheekbone
        for i in range(2, 6):
            s.tone('skull', face, col(i), 3, 0.18)                                       # and the cheekbone over it
    s.stamp('skull', 'top', 3, 0, '.c\n.c\nc.\n.c\n.c\nc.\nc.', {'c': -0.18})       # the seam of the brow
    s.box('muzzle', *W['muzzle'], BONE, soft(4, 0.05), seed=5, light=0.03, contrast=0.8)
    s.box('nose', *W['nose'], BONE, soft(4, 0.05), seed=6, light=0.05, contrast=0.8)
    for z in range(1, 4):
        s.put('nose', 'top', 1, z, rgb('1d1428') if z > 1 else s.shade(BONE, 0.3, 1, z))  # the long opening of the nose
    s.stamp('nose', 'front', 0, 0, '.k.\n...\nd.d', {'k': rgb('120b1c'), 'd': -0.2})
    for face, col, fw in flanks(s, 'muzzle'):
        for i in range(fw):
            s.tone('muzzle', face, col(i), 1, 0.08)
            s.tone('muzzle', face, col(i), 2, -0.14)
            s.put('muzzle', face, col(i), 3, BONE[4] if i % 2 else BONE[1])              # the teeth of the cheek
    for name in ('muzzle', 'nose'):
        s.rect(name, 'bottom', 0, 0, W[name][2], W[name][4], GUM, push=-0.05)
    s.box('jaw', *W['jaw'], BONE, plain, seed=7, light=-0.10, contrast=0.8)
    for z in range(10):
        for x in range(3):
            s.put('jaw', 'top', x, z, BONE[3] if x != 1 and z % 2 == 0 and z < 6 else s.shade(GUM, 0.15 + z * 0.04, x, z))
    s.put('jaw', 'top', 0, 9, BONE[4]); s.put('jaw', 'top', 2, 9, BONE[4])
    antlerc = cols('241c30', '463c52', '736a7a', 'a49ca4', 'd2cace', 'f2edee')
    for name, far in (('beam', 0.0), ('beam_t', 0.38), ('tine', 0.30), ('tine_s', 0.42)):
        s.box(name, *W[name], antlerc, plain, seed=9, edges=0)
        h = W[name][3]
        for face in ('right', 'front', 'left', 'back'):
            for y in range(h):
                s.put(name, face, 0, y, s.shade(antlerc, far + 0.12 + (h - 1 - y) / (h - 1) * (0.42 if far < 0.3 else 0.5) - (0.07 if face in ('left', 'back') else 0.0), 0, y))
        s.put(name, 'top', 0, 0, antlerc[5])
    # the shoulders and the neck: a heavy pelt that hangs in locks over the ribs
    s.box('neck', *W['neck'], NIGHT, pelt, seed=11, light=0.02)
    s.box('mantle', *W['mantle'], NIGHT, fur(4, 0.09), seed=13, light=0.06)
    s.ragged('mantle', 2, seed=15)
    s.clear('mantle', 'bottom')
    # the cage of ribs and what burns in it
    s.box('heart', *W['heart'], COALS, plain, seed=17)
    for face in ('right', 'front', 'left', 'back', 'top', 'bottom'):
        fx, fy, fw, fh = s.faces('heart')[face]
        for y in range(fh):
            for x in range(fw):
                r = math.hypot((x - (fw - 1) / 2) / max(2.0, fw / 2), (y - (fh - 1) * 0.55) / (fh / 2)) if face in ('front', 'back') else 0.75
                v = 1.0 - r * 0.72 + (_smooth(x, y, 19, 2.2) - 0.5) * 0.30
                shine(s, eyes, 'heart', face, x, y, s.shade(COALS, max(0.08, min(1.0, v)), x, y))
    s.box('cage', *W['cage'], NIGHT, pelt, seed=21, light=-0.06)
    for r in range(4):
        y = 2 + r * 2
        for x in range(10):
            if x in (4, 5):
                continue
            edge = abs(x - 4.5) > 4
            s.put('cage', 'front', x, y, s.shade(BONE, 0.74 - r * 0.06 - (0.16 if edge else 0.0), x, y))
            if r < 3:
                s.put('cage', 'front', x, y + 1, (0, 0, 0, 0) if not edge else NIGHT[0])
        for face, col, fw in flanks(s, 'cage'):
            for i in range(fw - 1):
                s.put('cage', face, col(i), y, s.shade(BONE, 0.58 - r * 0.05 - i * 0.05, i, y))
                if r < 3 and 1 <= i <= 3:
                    s.put('cage', face, col(i), y + 1, (0, 0, 0, 0))
        for x in range(1, 9):
            s.put('cage', 'back', x, y, s.shade(BONE, 0.36 - r * 0.03, x, y))
    for y in range(2, 9):
        s.put('cage', 'front', 4, y, s.shade(BONE, 0.72 - y * 0.03, 4, y)); s.put('cage', 'front', 5, y, s.shade(BONE, 0.58 - y * 0.03, 5, y))
        s.put('cage', 'back', 4, y, s.shade(BONE, 0.62 if y % 2 else 0.40, 4, y)); s.put('cage', 'back', 5, y, s.shade(BONE, 0.52 if y % 2 else 0.32, 5, y))
    # nothing between ribs and hips but the backbone
    s.box('waist', *W['waist'], BONE, plain, seed=23, light=-0.16, contrast=0.8, edges=0)
    for y in range(W['waist'][3]):
        s.band('waist', y, 1, BONE, push=0.10 if y % 2 == 0 else -0.26)
        for face in ('right', 'front', 'left', 'back'):
            s.tone('waist', face, 1, y, 0.12)
    s.box('pelvis', *W['pelvis'], NIGHT, pelt, seed=25, light=0.0)
    for face in ('right', 'front', 'left', 'back'):                                      # the hip bones stand out of the pelt on either side
        fw = s.faces('pelvis')[face][2]
        for x in range(fw):
            if face not in ('front', 'back') or x in (0, 1, fw - 2, fw - 1):
                s.put('pelvis', face, x, 0, s.shade(BONE, 0.46, x, 0))
            if face in ('front', 'back') and x in (0, fw - 1):
                s.put('pelvis', face, x, 1, s.shade(BONE, 0.32, x, 1))
    # arms: shag to the elbow, bare bone from there, and hands that are mostly claws
    s.box('upper', *W['upper'], NIGHT, pelt, seed=27, light=0.07)
    s.box('fore', *W['fore'], BONE, plain, seed=29, light=-0.02, contrast=0.7, edges=0)
    s.box('palm', *W['palm'], BONE, plain, seed=31, light=-0.08, contrast=0.8)
    for face in ('right', 'front', 'left', 'back'):
        h = W['fore'][3]
        for y in range(h):
            s.tone('fore', face, 0, y, 0.10); s.tone('fore', face, 1, y, -0.16)          # two bones side by side
            if y in (0, 1, h - 2, h - 1):
                s.tone('fore', face, 0, y, 0.18); s.tone('fore', face, 1, y, 0.18)       # and the knobs of the joints
        for x in range(3):
            if _hash(s.strip_x('upper', face, x), 4, 33) < 0.55:
                s.put('upper', face, x, W['upper'][3] - 1, (0, 0, 0, 0))                 # the pelt ends in locks over the elbow
    s.rect('upper', 'bottom', 0, 0, 3, 3, NIGHT[0])
    for name in ('claw', 'claw_s'):
        s.box(name, *W[name], BONE, plain, seed=35, edges=0)
        h = W[name][3]
        for face in ('right', 'front', 'left', 'back'):
            for y in range(h):
                s.put(name, face, 0, y, s.shade(BONE, 0.62, 0, y) if y < h - 2 else rgb('4a4058') if y == h - 2 else rgb('1a1324'))
        s.put(name, 'bottom', 0, 0, rgb('1a1324'))
    # legs of a stag
    s.box('thigh', *W['thigh'], NIGHT, pelt, seed=37, light=0.04)
    s.box('shin', *W['shin'], NIGHT, pelt, seed=39, light=0.02)
    for face in ('right', 'front', 'left', 'back'):
        for y in range(W['shin'][3]):
            for x in range(2):
                if y >= 3 + int(_hash(s.strip_x('shin', face, x), 6, 41) * 2):
                    s.put('shin', face, x, y, s.shade(BONE, 0.40 - x * 0.10 - (0.06 if face == 'back' else 0.0) + (0.10 if y == W['shin'][3] - 1 else 0.0), x, y))
    s.box('hoof', *W['hoof'], HORN, plain, seed=43, light=-0.22, contrast=0.7)
    s.put('hoof', 'front', 1, 0, HORN[0]); s.put('hoof', 'front', 1, 1, HORN[0]); s.put('hoof', 'top', 1, 2, HORN[0])
    # the cloak: heavy and nearly black, its folds just seen, its torn ends rimmed with a paler thread
    smokec = cols('08060f', '100b1c', '1a1330', '261c46', '35295c')
    for name, seed in (('cloak_5', 45), ('hem_5', 47)):
        s.box(name, *W[name], smokec, cloth(2.6, 0.10), seed=45, light=0.04 if name == 'cloak_5' else 0.0, edges=0.3)
    s.band('cloak_5', 0, 1, NIGHT, push=0.18)
    torn(s, 'hem_5', 49, deep=7, rim=smokec[4])
    s.save('entity/nightmare.png'); eyes.save('entity/nightmare_eyes.png')

# ------------------------------------------------------------------ the Night Terror of the crypt, and the shadow it casts off
TERROR = dict(stole=(0, 0, 4, 17, 1), tail_5=(10, 0, 5, 16, 1), tail_4=(22, 0, 4, 16, 1), cage=(32, 0, 10, 10, 6), thumb=(32, 0, 1, 4, 1), small_hand=(58, 0, 1, 4, 2),
    shroud=(64, 0, 18, 14, 1), claw=(110, 0, 1, 6, 1), flame=(114, 0, 1, 2, 1), fore=(118, 0, 3, 11, 2), skull=(94, 7, 7, 7, 8),
    sleeve=(59, 15, 5, 10, 5), elbow=(79, 15, 3, 3, 3), candle_6=(46, 16, 2, 6, 2), mantle=(2, 17, 18, 5, 8), tier=(79, 22, 15, 4, 7), palm=(116, 22, 4, 3, 2),
    spine_end=(52, 28, 2, 8, 2), circlet=(0, 30, 8, 2, 9), small=(0, 30, 1, 7, 1), upper=(27, 30, 2, 7, 2), spine=(36, 30, 3, 8, 3), cheeks=(60, 30, 5, 2, 6),
    neck=(84, 33, 4, 5, 4), heart=(100, 33, 4, 5, 3), candle_5=(114, 33, 2, 5, 2), small_fore=(48, 38, 1, 7, 1), cup=(0, 48, 3, 1, 3), fire=(14, 48, 2, 2, 2), wick=(24, 48, 1, 1, 1), jaw=(56, 39, 5, 2, 5))

# the candles of its crown, there and there: wax as old as the bone, and a quiet fire
OLD_WAX = cols('483c40', '6f6260', '978a7e', 'b8aa94', 'd0c2a4', 'e0d0aa')
CROWN_GOLD = cols('5a3416', '93601f', 'cf9632', 'f2c95a', 'fff0b4')
GLARE = tones('8e2c1c', 'b8481f', 'd47428', 'e69b3c', 'f0bd60', 'f6d88c', n=11)

# the teeth of the Terror, on itself and on its trophy: from the root of the upper ones to the root of the lower
TOOTH = tones('3a2f3c', '6b5f62', '9c8f88', 'c6b9a8', 'e6dcc8', 'fbf6e8', n=13)
TEETH = [[8, 7, 0, 6, 7], [12, 8, 12, 8, 10], [11, 7, 11, 7, 9], [7, 5, 7, 5, 5]]

@creature
def night_terror():
    s, eyes = Skin(128, 128), Skin(128, 128)
    W = TERROR
    velvet = cols('0b0714', '170d28', '281843', '3b2461', '523380', '7450a8')
    lining = cols('08050e', '100a1c', '1a112c', '261a40')
    gold = cols('5a3416', '93601f', 'cf9632', 'f2c95a', 'fff0b4')
    wax = cols('7a5f4a', 'b3977a', 'dcc7a6', 'f4e6ca', 'fffaea')
    old = cols('3a2f42', '655a64', '978a88', 'c2b5aa', 'e2d9c9', 'f7f2e4')
    dark = rgb('120b1c')
    # the skull: a high brow under the circlet, sockets with nothing in them and no bottom, a hole for a nose, long teeth
    s.box('skull', *W['skull'], old, soft(4, 0.05), seed=3, light=0.10, contrast=0.8)
    s.stamp('skull', 'front', 0, 0, """
.......
.......
.......
.kk.kk.
kkk.kkk
kkk.kkk
...k...
""", {'k': dark})
    for x, y, c in ((1, 4, '020104'), (5, 4, '020104'), (2, 4, '040208'), (4, 4, '040208'), (1, 3, '07040d'), (5, 3, '07040d'), (2, 3, '0a0612'), (4, 3, '0a0612'),
                    (0, 4, '0c0715'), (6, 4, '0c0715'), (1, 5, '0b0714'), (5, 5, '0b0714'), (2, 5, '130c1e'), (4, 5, '130c1e'), (0, 5, '1b1229'), (6, 5, '1b1229'), (3, 6, '0a0612')):
        s.put('skull', 'front', x, y, rgb(c))                                           # the deeper, the blacker: only the rims catch a little light
    for face, col, fw in flanks(s, 'skull'):
        s.put('skull', face, col(0), 4, rgb('150e20'))
        for i, y, by in ((3, 4, -0.22), (4, 4, -0.22), (3, 5, -0.16), (4, 5, -0.22), (1, 5, 0.12), (2, 6, 0.12), (1, 6, 0.1), (5, 6, -0.18), (6, 6, -0.18)):
            s.tone('skull', face, col(i), y, by)                                         # the temple, and the cheekbone under it
    s.stamp('skull', 'back', 2, 3, 'c..\n.cc\n...', {'c': -0.18})
    for x in range(7):                                                                  # the crown of the head lies in the shade of the other crown
        for z in range(8): s.put('skull', 'top', x, z, s.shade(old, 0.22 + 0.05 * ((x + z) % 2), x, z))
    # three teeth over three: each comes softly out of the bone and is lightest at its tip, so the row is brightest along the line of the mouth
    s.box('cheeks', *W['cheeks'], old, soft(3, 0.04), seed=5, light=0.04, contrast=0.8)
    s.box('jaw', *W['jaw'], old, plain, seed=7, light=0.0, contrast=0.8)
    for part, rows in (('cheeks', TEETH[:2]), ('jaw', TEETH[2:])):
        for y, row in enumerate(rows):
            for x, v in enumerate(row):
                s.put(part, 'front', x, y, TOOTH[v])
            for face, col, fw in flanks(s, part):
                for i in range(fw):
                    s.put(part, face, col(i), y, TOOTH[max(2, row[(4, 3, 4, 3, 4, 3)[i]] - (i + 1) // 2)])
    s.put('cheeks', 'front', 2, 0, rgb('0a0612'))                                        # the nose goes on down
    # the mouth from within: the same teeth, in the same places and of the same lightness as they are seen from before and from the sides, and between them nothing at all
    for part, face, row, deep in (('cheeks', 'bottom', TEETH[1], 6), ('jaw', 'top', TEETH[2], 5)):
        for z in range(deep):
            for x in range(5):
                i = deep - 1 - z; edge = [row[x]] if i == 0 else []
                if x in (0, 4): edge.append(max(2, row[(4, 3, 4, 3, 4, 3)[i]] - (i + 1) // 2))
                s.put(part, face, x, z, TOOTH[max(edge)] if edge else rgb('0a0612' if i == 1 else '020104'))
    s.box('neck', *W['neck'], old, plain, seed=9, light=-0.14, contrast=0.8, edges=0)
    for y in range(5):
        s.band('neck', y, 1, old, push=0.08 if y % 2 else -0.24)
    for y in range(3):                                                                   # what of the neck is seen through the open mouth is as black as the rest of it
        for x in range(4): s.put('neck', 'front', x, y, rgb('020104' if y < 2 else '0a0612'))
        for face, col, fw in flanks(s, 'neck'):
            for i in range(2 if y < 2 else 1): s.put('neck', face, col(i), y, rgb('0a0612'))
    # the crown: a circlet of old gold, and in it five candles that have burned down unevenly
    s.box('circlet', *W['circlet'], gold, plain, seed=11, light=0.0, edges=0.4)
    s.clear('circlet', 'top'); s.clear('circlet', 'bottom')
    for face, x, y, sx in s.each('circlet'):
        if y == 1:
            s.tone('circlet', face, x, y, -0.22)
        elif sx % 4 == 1:
            s.tone('circlet', face, x, y, 0.35)
    for face, x in (('front', 3), ('front', 4), ('right', 4), ('left', 4), ('back', 3), ('back', 4)):
        s.put('circlet', face, x, 0, EMBER[3 if x == 3 or face != 'front' else 2]); s.put('circlet', face, x, 1, EMBER[1])
    # wax as old as the bone under it: a little warmer near the flame, dull at the foot, and it has run down at every side and set in a bead
    lit = OLD_WAX
    for n in (5, 6):
        name = 'candle_%d' % n
        s.box(name, *W[name], wax, plain, seed=13 + n, light=0.02, edges=0)
        h = W[name][3]
        for face, x, y, sx in s.each(name):
            run = 2 + int(_hash(sx, 2, n) * (h - 3)); v = 0.96 - y * (0.66 / h); side = {'front': 0.0, 'right': -0.03, 'left': -0.09, 'back': -0.14}[face]
            if sx % 2 == 0: v += 0.10 if y < run else 0.16 if y == run else -0.10 if y == run + 1 else -0.02
            else: v -= 0.05
            s.put(name, face, x, y, s.shade(lit, v + side, x, y))
            if y < 2: eyes.boxes = s.boxes; eyes.put(name, face, x, y, tuple(int(q * (0.11 - 0.07 * y)) for q in (255, 160, 70)) + (255,))
        s.rect(name, 'top', 0, 0, 2, 2, [lit[5], lit[4]]); eyes.boxes = s.boxes
        for x in range(2):
            for y in range(2): eyes.put(name, 'top', x, y, (42, 24, 10, 255))
    s.box('cup', *W['cup'], gold, plain, seed=18, light=-0.16, edges=0)
    for face, x, y, sx in s.each('cup'): s.put('cup', face, x, 0, s.shade(gold, 0.62 if sx % 3 == 1 else 0.42, x, 0))
    s.box('wick', *W['wick'], cols('1a1210', '2a1c16', '3a2820'), plain, seed=19, edges=0)
    # fire: dark at the wick, brightest just over it, and orange at the tip
    glare = GLARE
    s.box('fire', *W['fire'], COALS, plain, seed=17, edges=0); s.box('flame', *W['flame'], COALS, plain, seed=17, edges=0)
    burn = lambda name, face, x, y, v: shine(s, eyes, name, face, x, y, glare[v], day=0.35, night=0.66)
    for face in ('right', 'front', 'left', 'back'):
        for x in range(2): burn('fire', face, x, 0, 8 - x); burn('fire', face, x, 1, 5 + x)
        burn('flame', face, 0, 0, 3); burn('flame', face, 0, 1, 6)
    for x in range(2):
        for y in range(2): burn('fire', 'top', x, y, 7); burn('fire', 'bottom', x, y, 4)
    burn('flame', 'top', 0, 0, 2); burn('flame', 'bottom', 0, 0, 6)
    # two capes, one over the other, edged with gold; the upper is closed with a red stone
    s.box('mantle', *W['mantle'], velvet, cloth(3.6, 0.10), seed=19, light=0.06)
    for x in range(18):                                                                 # folds run out from the neck over the shoulders
        for z in range(8):
            d = abs(x - 8.5)
            s.put('mantle', 'top', x, z, s.shade(velvet, 0.80 - d * 0.035 + (0.09 if int(d + z * 0.4) % 3 == 0 else 0.0) - (0.05 if z < 2 else 0.0), x, z))
    s.band('mantle', 4, 1, gold, push=-0.02)
    s.rect('mantle', 'bottom', 0, 0, 18, 8, lining)
    s.stamp('mantle', 'front', 7, 1, """
.gg.
gRrg
gg.g
""", {'g': gold[2], 'R': EMBER[3], 'r': EMBER[2]})
    s.put('mantle', 'front', 9, 3, gold[1])
    s.box('tier', *W['tier'], velvet, cloth(2.8, 0.10), seed=21, light=-0.04)
    for face, x, y, sx in s.each('tier'):
        if y == 2:
            s.put('tier', face, x, y, s.shade(gold, 0.52, x, y))
        elif y == 3:                                                                     # a fringe
            s.put('tier', face, x, y, s.shade(gold, 0.36, x, y) if sx % 2 == 0 else (0, 0, 0, 0))
    s.clear('tier', 'bottom')
    # ribs, and in them a coal where a heart was
    s.box('cage', *W['cage'], old, plain, seed=23, light=0.0, contrast=0.8, edges=0)
    for r in range(5):
        y = r * 2
        for face in ('right', 'front', 'left', 'back'):
            fw = s.faces('cage')[face][2]
            for x in range(fw):
                mid = face in ('front', 'back') and x in (4, 5)
                short = r == 4 and face == 'front' and 2 < x < 7                          # the lowest ribs do not meet
                v = (0.80 if face == 'front' else 0.62 if face != 'back' else 0.44) - r * 0.05 - (0.12 if face == 'front' and x in (0, 9) else 0.0)
                s.put('cage', face, x, y, (0, 0, 0, 0) if short and not mid else s.shade(old, v, x, y))
                s.put('cage', face, x, y + 1, s.shade(old, v - 0.10, x, y) if mid and r < 4 else (0, 0, 0, 0))
    s.clear('cage', 'bottom')
    s.rect('cage', 'top', 0, 0, 10, 6, lining)
    s.box('heart', *W['heart'], COALS, plain, seed=25)
    for face in ('right', 'front', 'left', 'back', 'top', 'bottom'):
        fx, fy, fw, fh = s.faces('heart')[face]
        for y in range(fh):
            for x in range(fw):
                shine(s, eyes, 'heart', face, x, y, s.shade(COALS, max(0.15, min(1.0, 0.85 - 0.18 * (abs(x - (fw - 1) / 2) + abs(y - (fh - 1) / 2)) + (_hash(x, y, 27) - 0.5) * 0.3)), x, y))
    # the backbone goes on where there is nothing else of it: every second bone of it stands out on both sides
    for name in ('spine', 'spine_end'):
        s.box(name, *W[name], old, plain, seed=29, light=-0.05, contrast=0.8, edges=0)
        w, h = W[name][2], W[name][3]
        for face, x, y, sx in s.each(name):
            wide = y % 2 == 0
            c = s.shade(old, 0.72 - y * 0.035 - (0.0 if name == 'spine' else 0.18) - (0.0 if wide else 0.18) - (0.12 if face == 'back' else 0.0), x, y)
            s.put(name, face, x, y, c if wide or w == 2 or x == 1 else (0, 0, 0, 0))
    # the shroud: one great cloth, gold along its sides, a crescent worked in the middle of its back; below it is torn to tongues
    s.box('shroud', *W['shroud'], velvet, cloth(3.0, 0.11), seed=31, light=0.03)
    for y in range(14):
        for x in range(18):
            s.put('shroud', 'front', x, y, s.shade(lining, 0.62 - y * 0.02 + (0.14 if (x + 1) % 4 == 0 else 0.0), x, y))
    crescent = """
..gg....
.gG.....
gG...l..
gG..lGl.
gG...l..
gGg....g
.gGg..gg
..gGGgg.
...ggg..
""".strip().split()
    for y, row in enumerate(crescent):
        for x, ch in enumerate(row):
            if ch != '.':
                s.put('shroud', 'back', 5 + x, 2 + y, {'g': gold[1], 'G': gold[2], 'l': gold[3]}[ch])
    for name, w in (('tail_5', 5), ('tail_4', 4)):
        s.box(name, *W[name], velvet, cloth(3.0, 0.11), seed=33, light=-0.04)
        for y in range(16):
            for x in range(w):
                s.put(name, 'front', x, y, s.shade(lining, 0.36 - y * 0.015 + (0.14 if (x + 1) % 4 == 0 else 0.0), x, y))
                c = s.get(name, 'back', x, y)
                s.put(name, 'back', x, y, mix(c, (11, 7, 20, 255), y / 16 * 0.35))
        if w == 5:                                                                        # the gold of the edge runs on down the outer ones, and wears away
            for y in range(9):
                s.put(name, 'back', 4, y, s.shade(gold, 0.26 - y * 0.02, 4, y) if y < 6 or y % 2 else velvet[2])
        torn(s, name, 35 + w, deep=6, rim=velvet[3])
    for y in range(14):
        for x in (0, 17):
            s.put('shroud', 'back', x, y, s.shade(gold, 0.42 - y * 0.012, x, y))
        s.put('shroud', 'right', 0, y, velvet[1]); s.put('shroud', 'left', 0, y, velvet[1])
    s.rect('shroud', 'back', 1, 0, 16, 1, velvet, push=0.18)
    # the two bands in front
    s.box('stole', *W['stole'], velvet, cloth(2.4, 0.06), seed=37, light=0.05)
    for face in ('front', 'back'):
        for y in range(17):
            for x in (0, 3):
                s.put('stole', face, x, y, s.shade(gold, (0.55 if face == 'front' else 0.3) - y * 0.015, x, y))
        for y in (3, 8):
            s.stamp('stole', face, 1, y, 'Gg\ngG', {'G': gold[3], 'g': gold[1]})
    torn(s, 'stole', 39, deep=5, rim=velvet[4])
    # the long arms: a wide sleeve, the bone of the arm, a knob of an elbow, two bones side by side, a hand that is all claws
    s.box('sleeve', *W['sleeve'], velvet, cloth(2.6, 0.10), seed=41, light=0.04)
    s.band('sleeve', 8, 1, gold, push=-0.04)
    s.band('sleeve', 9, 1, velvet, push=-0.20)
    s.rect('sleeve', 'bottom', 0, 0, 5, 5, lining, push=-0.1)
    s.box('upper', *W['upper'], old, plain, seed=43, light=-0.04, contrast=0.8, edges=0)
    s.box('elbow', *W['elbow'], old, plain, seed=45, light=0.06, contrast=0.8)
    s.box('fore', *W['fore'], old, plain, seed=47, light=0.0, contrast=0.8, edges=0)
    for face in ('front', 'back'):
        for y in range(11):
            s.put('fore', face, 0, y, s.shade(old, 0.74 - y * 0.02 - (0.12 if face == 'back' else 0.0), 0, y))
            s.put('fore', face, 2, y, s.shade(old, 0.56 - y * 0.02 - (0.12 if face == 'back' else 0.0), 2, y))
            s.put('fore', face, 1, y, (0, 0, 0, 0) if 1 <= y <= 9 else s.shade(old, 0.5, 1, y))
    s.box('palm', *W['palm'], old, plain, seed=49, light=0.02, contrast=0.8)
    for name in ('claw', 'thumb'):
        s.box(name, *W[name], old, plain, seed=51, edges=0)
        h = W[name][3]
        for face in ('right', 'front', 'left', 'back'):
            for y in range(h):
                v = 0.70 if y == 0 else 0.60 if y == 1 else 0.68 if y == 2 else 0.46
                s.put(name, face, 0, y, s.shade(old, v - (0.10 if face in ('left', 'back') else 0.0), 0, y) if y < h - 2 else rgb('4a4058') if y == h - 2 else rgb('1a1324'))
        s.put(name, 'bottom', 0, 0, rgb('1a1324'))
    # the small ones, thin as a bird's: a bone, a bone, and a hand of two fingers laid palm to palm with the other
    for name in ('small', 'small_fore'):
        s.box(name, *W[name], old, plain, seed=53, light=0.04, contrast=0.8, edges=0)
        for face in ('right', 'front', 'left', 'back'):
            for y in range(7):
                s.put(name, face, 0, y, s.shade(old, 0.80 - (0.10 if 1 < y < 5 else 0.0) - (0.12 if face in ('left', 'back') else 0.0), 0, y))
    s.box('small_hand', *W['small_hand'], old, plain, seed=55, light=0.06, contrast=0.8, edges=0)
    for face in ('right', 'front', 'left', 'back'):
        w = s.faces('small_hand')[face][2]
        for y, v in enumerate((0.72, 0.84, 0.66)):
            for x in range(w): s.put('small_hand', face, x, y, s.shade(old, v - (0.14 if x == 1 else 0.0) - (0.10 if face in ('left', 'back') else 0.0), x, y))
        for x in range(w): s.put('small_hand', face, x, 3, rgb('2a2038' if x == 0 else '1f1730'))
    s.rect('small_hand', 'bottom', 0, 0, 1, 2, [rgb('1a1324')])
    s.save('entity/night_terror.png'); eyes.save('entity/night_terror_eyes.png')
    # the shadow: the same shape with the light taken out of it
    sh = Skin(128, 128)
    for y in range(128):
        for x in range(128):
            r, g, b, a = s.px[x, y]
            if a:
                v = (r + g + b) / 3 / 255
                sh.px[x, y] = (int(8 + v * 40), int(5 + v * 24), int(16 + v * 62), min(a, 235))
    sh.save('entity/terror_shadow.png')

# ------------------------------------------------------------------ the wandering nightmare, and the great one
WANDERER = dict(chest=(0, 0, 10, 10, 12), horn=(0, 0, 3, 7, 3), tail=(32, 0, 4, 4, 6), fang=(32, 0, 1, 3, 1), core=(44, 0, 8, 8, 10), tusk=(46, 0, 1, 2, 1),
    plate_7=(70, 0, 1, 7, 3), claws=(75, 0, 3, 1, 2), thigh_hind=(80, 0, 3, 10, 5), haunch=(96, 0, 8, 8, 6), neck=(88, 14, 5, 6, 8), plate_5=(106, 14, 1, 5, 3),
    thigh_front=(114, 14, 3, 10, 4), plate_4=(84, 15, 1, 4, 3), loin=(37, 18, 7, 6, 7), ear=(58, 18, 2, 2, 5), hump=(65, 21, 6, 3, 7), skull=(0, 22, 7, 6, 6),
    paw=(20, 22, 3, 2, 3), thigh_mid=(26, 28, 3, 7, 3), shin=(91, 28, 2, 8, 2), jaw=(99, 28, 3, 2, 7), horn_tip=(119, 28, 2, 7, 2), snout=(38, 31, 4, 3, 6),
    tail_mid=(58, 31, 3, 3, 6), plate_6=(76, 31, 1, 6, 3), tail_tip=(0, 34, 2, 2, 6), shin_mid=(16, 34, 2, 6, 2), teeth=(96, 37, 4, 1, 3))

def _wanderer(old=False):
    s, glow = Skin(128, 64), Skin(128, 64)
    W = WANDERER
    hide = HIDE if not old else cols('06050c', '0e0a1a', '17112a', '221839', '31224c', '463264')
    coals = COALS if not old else cols('22062e', '56105a', 'a02a86', 'ee5a86', 'ffa88c', 'fff0d2')
    horn = HORN if not old else cols('140f24', '2c2440', '564c68', '8f8698', 'c9c0c6', 'f2ece6')
    pelt = fur(4, 0.06)
    # the fire inside, seen between the ribs: low and red at the top, hottest where it lies on the breastbone
    s.box('core', *W['core'], coals, plain, seed=3)
    for face in ('right', 'front', 'left', 'back', 'top', 'bottom'):
        fx, fy, fw, fh = s.faces('core')[face]
        for y in range(fh):
            for x in range(fw):
                v = 0.18 + y / (fh - 1) * 0.62 + (_smooth(s.strip_x('core', face, x), y, 5, 2.6) - 0.5) * 0.45 if face not in ('top', 'bottom') else 0.2 if face == 'top' else 0.85
                shine(s, glow, 'core', face, x, y, s.shade(coals, max(0.05, min(1.0, v)), x, y))
    # the chest: a cage. From the front: hide, a rib, the fire, a rib, the fire, a rib
    s.box('chest', *W['chest'], hide, pelt, seed=5, light=-0.02)
    cage = """
hhhhhhhhhhhh
hhhhhhhhhhhh
hhhRhhRhhRhh
hhhR..R..R.h
hhhR..R..R.h
hhhR..R..R.h
hhhR..R..R.h
hhhR..R..Rhh
hhhhR.hR.hhh
hhhhhhhhhhhh
""".strip().split()
    for face, col, fw in flanks(s, 'chest'):
        for y, row in enumerate(cage):
            for i, ch in enumerate(row):
                if ch == 'R':
                    s.put('chest', face, col(i), y, s.shade(BONE, 0.74 - (y - 2) * 0.07, i, y))
                elif ch == '.':
                    s.put('chest', face, col(i), y, (0, 0, 0, 0))
                elif 2 <= y <= 8 and any(0 <= i + d < 12 and row[i + d] == '.' for d in (-1, 1)):
                    s.tone('chest', face, col(i), y, -0.3)
    for y in range(4, 10):                                                              # the breastbone, and the light that comes up over it
        for x in (4, 5):
            s.put('chest', 'front', x, y, s.shade(BONE, 0.45 - (y - 4) * 0.05, x, y))
    for z in range(1, 11):
        for x in (2, 3, 6, 7):
            if z % 3:
                shine(s, glow, 'chest', 'bottom', x, z, s.shade(coals, 0.35 + 0.25 * _smooth(x, z, 9, 2), x, z), night=0.6)
        s.put('chest', 'bottom', 4, z, s.shade(BONE, 0.3, 4, z)); s.put('chest', 'bottom', 5, z, s.shade(BONE, 0.25, 5, z))
    s.box('hump', *W['hump'], hide, pelt, seed=7, light=0.05)
    s.box('neck', *W['neck'], hide, pelt, seed=9, light=0.01)
    s.box('loin', *W['loin'], hide, pelt, seed=11, light=-0.03)
    s.box('haunch', *W['haunch'], hide, pelt, seed=13, light=0.02)
    # the head: a brow over burning eyes, that slant down to the snout; a smaller pair behind them at the temples
    s.box('skull', *W['skull'], hide, pelt, seed=15, light=0.05)
    s.stamp('skull', 'front', 0, 0, """
lldddll
.......
d.....d
ddddddd
ddddddd
ddddddd
""", {'l': 0.10, 'd': -0.25})
    for x, y, v in ((0, 1, 1.0), (1, 1, 0.82), (1, 2, 0.95), (2, 2, 0.7), (6, 1, 1.0), (5, 1, 0.82), (5, 2, 0.95), (4, 2, 0.7)):
        shine(s, glow, 'skull', 'front', x, y, s.shade(coals, v, x, y), day=0.45, night=0.85)
    for face, col, fw in flanks(s, 'skull'):
        shine(s, glow, 'skull', face, col(0), 1, s.shade(coals, 0.9, 0, 1), day=0.45, night=0.85)
        s.tone('skull', face, col(0), 0, 0.12); s.tone('skull', face, col(1), 0, 0.12); s.tone('skull', face, col(1), 1, -0.25)
        shine(s, glow, 'skull', face, col(3), 2, s.shade(coals, 0.72, 0, 1), day=0.45, night=0.8)
        for d in ((2, 2), (4, 2), (3, 3), (3, 1)):
            s.tone('skull', face, col(d[0]), d[1], -0.2)
    s.box('snout', *W['snout'], hide, pelt, seed=17, light=0.02)
    for x in (1, 2):
        for z in range(6):
            s.tone('snout', 'top', x, z, 0.10)                                           # the bridge of the nose
    s.put('snout', 'front', 0, 0, K); s.put('snout', 'front', 3, 0, K)
    for face, col, fw in flanks(s, 'snout'):
        for i in range(fw):
            s.put('snout', face, col(i), 2, s.shade(GUM, 0.75 - i * 0.07, i, 2))         # the lip is drawn back from the gum
    s.stamp('snout', 'front', 0, 2, 'gtgt', {'g': GUM[1], 't': BONE[4]})
    s.rect('snout', 'bottom', 0, 0, 4, 6, GUM, push=0.1)
    s.box('teeth', *W['teeth'], BONE, plain, seed=19, edges=0)
    s.clear('teeth')
    for face, col, fw in flanks(s, 'teeth'):
        for i in (0, 2):
            s.put('teeth', face, col(i), 0, BONE[5] if i == 0 else BONE[4])
    for name in ('fang', 'tusk'):
        s.box(name, *W[name], BONE, plain, seed=21, edges=0)
        h = W[name][3]
        for face in ('right', 'front', 'left', 'back'):
            for y in range(h):
                root = y if name == 'fang' else h - 1 - y
                s.put(name, face, 0, y, BONE[3] if root == 0 else BONE[5] if root == h - 1 else BONE[4])
        s.put(name, 'bottom' if name == 'fang' else 'top', 0, 0, BONE[5])
    s.box('jaw', *W['jaw'], hide, pelt, seed=23, light=-0.04)
    for z in range(7):
        for x in range(3):
            s.put('jaw', 'top', x, z, s.shade(GUM, 0.55 + z * 0.05 + (0.25 if x == 1 and z > 1 else 0), x, z))
    for face in ('right', 'left', 'front'):
        for x in range(s.faces('jaw')[face][2]):
            s.put('jaw', face, x, 0, s.shade(GUM, 0.30, x, 0))
    s.box('ear', *W['ear'], horn, plain, seed=25, edges=0)
    for face, col, fw in flanks(s, 'ear'):
        for i in range(fw):
            for y in range(2):
                s.put('ear', face, col(i), y, s.shade(horn, 0.15 + i * 0.2 - y * 0.12, i, y))
    for z in range(5):
        for x in range(2):
            s.put('ear', 'top', x, 4 - z, s.shade(horn, 0.25 + z * 0.2, x, z)); s.put('ear', 'bottom', x, 4 - z, s.shade(horn, 0.05 + z * 0.12, x, z))
    s.rect('ear', 'back', 0, 0, 2, 2, [horn[4], horn[5]])
    # what grows on its back
    for name in ('plate_7', 'plate_6', 'plate_5', 'plate_4'):
        s.box(name, *W[name], horn, plain, seed=27, edges=0)
        thorn(s, name, horn, light=0.0 if name != 'plate_4' else -0.08)
    for name in ('horn', 'horn_tip'):
        s.box(name, *W[name], horn, plain, seed=29, edges=0)
        h = W[name][3]
        for face in ('right', 'front', 'left', 'back'):
            fw = s.faces(name)[face][2]
            for y in range(h):
                for x in range(fw):
                    v = (0.52 if name == 'horn' else 1.0) - y / (h - 1) * (0.42 if name == 'horn' else 0.45) - (0.12 if y % 3 == 1 and name == 'horn' else 0.0) + (0.10 if x == 0 else -0.05 if x == fw - 1 else 0.02)
                    s.put(name, face, x, y, s.shade(horn, v, x, y))
        s.rect(name, 'top', 0, 0, W[name][2], W[name][4], [horn[4], horn[5]] if name == 'horn_tip' else horn)
    # the tail: it thins out link by link, and its end is a coal
    for name, light in (('tail', 0.0), ('tail_mid', -0.02), ('tail_tip', -0.04)):
        s.box(name, *W[name], hide, pelt, seed=31, light=light)
        w, h, d = W[name][2:]
        for face, col, fw in flanks(s, name):
            for i in range(2, fw, 3):
                for y in range(h):
                    s.tone(name, face, col(i), y, -0.18)
        for z in range(d):
            if (d - 1 - z) % 3 == 2:
                for x in range(w):
                    s.tone(name, 'top', x, z, -0.18); s.tone(name, 'bottom', x, z, -0.18)
    for i, v in ((3, 0.35), (4, 0.62), (5, 0.9)):
        for face, col, fw in flanks(s, 'tail_tip'):
            for y in range(2):
                shine(s, glow, 'tail_tip', face, col(i), y, s.shade(coals, v - y * 0.08, i, y))
        for x in range(2):
            shine(s, glow, 'tail_tip', 'top', x, 5 - i, s.shade(coals, v + 0.05, x, i)); shine(s, glow, 'tail_tip', 'bottom', x, 5 - i, s.shade(coals, v - 0.1, x, i))
    for x in range(2):
        for y in range(2):
            shine(s, glow, 'tail_tip', 'back', x, y, s.shade(coals, 1.0, x, y))
    # legs: hide on the thigh, bare horn below the knee, two long claws
    for name, light in (('thigh_front', 0.07), ('thigh_mid', -0.02), ('thigh_hind', 0.07)):
        s.box(name, *W[name], hide, pelt, seed=33 + len(name), light=light)
        h = W[name][3]
        for face in ('right', 'front', 'left', 'back'):
            for x in range(s.faces(name)[face][2]):
                s.put(name, face, x, h - 1, s.shade(horn, 0.18 if face != 'back' else 0.08, x, h))   # the hide ends unevenly over the knee
                if _hash(s.strip_x(name, face, x), 3, 41) < 0.4:
                    s.put(name, face, x, h - 2, s.shade(horn, 0.12, x, h))
    for name in ('shin', 'shin_mid'):
        s.box(name, *W[name], horn, plain, seed=43, light=-0.18, contrast=0.8)
        h = W[name][3]
        for face in ('right', 'front', 'left', 'back'):
            for y in range(h):
                for x in range(2):
                    s.put(name, face, x, y, s.shade(horn, 0.42 - y * 0.035 - x * 0.09 + (0.14 if y in (1, h - 1) else 0.0) - (0.08 if face == 'back' else 0.0), x, y))
    s.box('paw', *W['paw'], horn, plain, seed=45, light=-0.16, contrast=0.8, edges=0.4)
    for y in range(2):
        s.tone('paw', 'front', 1, y, -0.4)
    s.box('claws', *W['claws'], BONE, plain, seed=47, edges=0)
    for face in ('top', 'bottom'):
        for z in range(2):
            for x in (0, 2):
                s.put('claws', face, x, z, BONE[5 if z == 1 else 3] if face == 'top' else BONE[2])
            s.put('claws', face, 1, z, (0, 0, 0, 0))
    for x, c in ((0, BONE[5]), (1, (0, 0, 0, 0)), (2, BONE[4])):
        s.put('claws', 'front', x, 0, c)
    for face, col, fw in flanks(s, 'claws'):
        s.put('claws', face, col(0), 0, BONE[4]); s.put('claws', face, col(1), 0, BONE[2])
    return s, glow

@creature
def wandering_nightmare():
    s, eyes = _wanderer()
    s.save('entity/wandering_nightmare.png'); eyes.save('entity/wandering_nightmare_eyes.png')
    # the great one: the same beast grown old, its hide darker, the fire in it gone from red to violet and white
    s, eyes = _wanderer(old=True)
    s.save('entity/great_nightmare.png'); eyes.save('entity/great_nightmare_eyes.png')

# ------------------------------------------------------------------ the Eater of dreams
EATER = dict(belly=(0, 0, 22, 19, 20), crystal_11=(0, 0, 4, 11, 4), point_1=(0, 0, 1, 2, 1), point_2=(12, 0, 2, 2, 2), tail_tip=(64, 0, 6, 5, 9), tusk=(64, 0, 2, 7, 2),
    girth=(84, 0, 24, 13, 15), side_lid=(85, 0, 1, 2, 6), crystal_9=(147, 0, 3, 9, 3), crystal_7=(159, 0, 3, 7, 3), core=(162, 0, 8, 11, 12),
    splinter_6=(190, 0, 2, 6, 2), wall=(202, 0, 21, 18, 1), splinter_5=(246, 0, 2, 5, 2), lid=(190, 8, 4, 3, 1),
    claws=(0, 15, 7, 2, 2), pouch=(200, 19, 15, 5, 13), jaw=(145, 23, 19, 5, 17), head=(84, 28, 20, 10, 10),
    tail=(209, 37, 12, 10, 8), thigh=(0, 39, 5, 10, 7), floor=(24, 39, 21, 1, 15), tongue=(130, 45, 8, 2, 14),
    tail_mid=(174, 46, 9, 7, 9), side_teeth=(83, 48, 1, 3, 13), low_teeth=(98, 48, 11, 2, 1), low_side=(111, 49, 1, 2, 12), muzzle=(15, 55, 18, 6, 9),
    fangs=(60, 55, 17, 4, 1), foot=(201, 55, 7, 4, 9), brow=(225, 60, 6, 4, 8), plate_b=(129, 62, 19, 3, 8), plate_a=(61, 64, 16, 3, 8), nose=(178, 68, 12, 3, 5),
    house=(0, 80, 3, 3, 4), eaves=(16, 80, 4, 1, 6), roof=(38, 80, 4, 1, 4), ridge=(56, 80, 4, 1, 2), bed=(70, 80, 3, 2, 5), pillow=(88, 80, 2, 1, 2), headboard=(98, 80, 3, 4, 1),
    footboard=(108, 80, 3, 3, 1), moon_end=(118, 80, 1, 1, 2), moon_mid=(126, 80, 1, 2, 1), star_bar=(132, 80, 1, 1, 3), star_post=(142, 80, 1, 3, 1))

@creature
def dream_eater():
    s, glow = Skin(256, 128), Skin(256, 128)
    W = EATER
    hide = cols('0b0720', '150e30', '221848', '322262', '473080', '64489e')
    skin = cols('1c1030', '32194a', '512a68', '774488', 'a066a4', 'c88cbc')               # where it is stretched thin
    plate = cols('16102a', '2b2244', '4a4064', '736988', 'a198aa', 'd2c9ce')
    maw = cols('14040a', '300814', '5a1020', '8c1c2c', 'c0383a')
    tongue = cols('5a1424', '8c2436', 'c04450', 'e47a74')
    tooth = cols('6e5c44', 'a8946c', 'dccfa4', 'f4ebcb', 'fffbe8')
    dream = cols('38145c', '7a2e80', 'c8568a', 'f79a62', 'ffd47c', 'fff6d4')
    crystal = cols('8a4a1a', 'c8822a', 'f2b544', 'ffdc7a', 'fff5c4')
    pelt = plates(6, 0.05)

    def far(i, y, ic, yc):
        """In how wide a round of pixels a spot lies: 9, 11, 13 ... across."""
        d = (i - ic) ** 2 + (y - yc) ** 2
        return next(k for k in range(1, 60, 2) if d <= (k / 2) ** 2)
    # the belly and the girth of it. In either flank a round window, nine pixels across, where the hide is worn away; the hole in the inner skin is wider, so
    # that the window has an edge and not a second rim
    s.box('belly', *W['belly'], hide, pelt, seed=3)
    s.box('girth', *W['girth'], hide, pelt, seed=5, edges=0)
    at_belly = {}
    for face, col, fw in flanks(s, 'belly'):
        at_belly[face] = col
        for y in range(19):
            for i in range(fw):
                k = far(i, y, 11, 7)
                if k <= 11:
                    s.put('belly', face, col(i), y, (0, 0, 0, 0))
                elif y > 13 or y == 13 and _smooth(i, 2, 4, 3) > 0.5:                        # the pale of its underside, with an uneven edge
                    s.put('belly', face, col(i), y, s.shade(skin, s.value('belly', face, col(i), y) - (0.16 if y < 15 else 0.10), i, y))
    for face, col, fw in flanks(s, 'girth'):
        for y in range(13):
            for i in range(fw):
                k, dx, dy = far(i, y, 7, 6), i - 7, y - 6
                v = s.value('belly', face, at_belly[face](i + 4), y + 1) + 0.03              # it goes on as the hide beside it does
                up = -(dy * 0.8 - dx * 0.0) / max(1.0, math.hypot(dx, dy))                   # 1 at the top of the round, -1 at its foot
                if k <= 9:
                    s.put('girth', face, col(i), y, (0, 0, 0, 0))
                elif k == 11:
                    # the rim: a tight fold, lit from above, and from within at its foot
                    c = s.shade(hide, 0.62 + up * 0.26, i, y) if up > -0.2 else mix(s.shade(hide, 0.52, i, y), dream[2], 0.45)
                    shine(s, glow, 'girth', face, col(i), y, c, day=0.80, night=0.20 if up > -0.2 else 0.34)
                elif k == 13:
                    s.put('girth', face, col(i), y, s.shade(hide, v - (0.30 if up > 0 else 0.20), i, y))   # and the crease round it
                else:
                    s.put('girth', face, col(i), y, s.shade(hide, v + (0.05 if y == 0 else 0.0), i, y))
    for face, h in (('front', 13), ('back', 13), ('top', 15), ('bottom', 15)):              # only its rim is outside the belly; the rest would show in the windows
        s.rect('girth', face, 0, 0, 24, h, hide, push=-0.06 if face == 'top' else 0.0)
        for y in range(h):
            for x in range(2, 22):
                s.put('girth', face, x, y, (0, 0, 0, 0))
    for x in range(22):
        for z in range(20):
            s.put('belly', 'bottom', x, z, s.shade(skin, 0.40 + (0.10 if x % 4 == 1 else 0.0) - abs(x - 10.5) * 0.02, x, z))
    # the gullet, behind the jaws: rings of wet flesh going down, and far down it something still shining
    for y in range(19):
        for x in range(22):
            r = math.hypot((x - 10.5) / 8.4, (y - 8.5) / 6.6)
            ring = 0.10 if int(r * 7) % 2 else -0.05
            if r < 0.34:
                shine(s, glow, 'belly', 'front', x, y, s.shade(dream, 1.0 - r * 1.5, x, y))
            elif r < 1.0:
                s.put('belly', 'front', x, y, s.shade(maw, 0.80 - r * 0.62 + ring, x, y))
            else:
                s.tone('belly', 'front', x, y, -0.30)
    # what is inside: a sky of its own, violet at the walls, warm in the middle, with stars
    for name in ('wall', 'floor'):
        s.box(name, *W[name], dream, plain, seed=6)
        for face, (fx, fy, fw, fh) in s.faces(name).items():
            for y in range(fh):
                for x in range(fw):
                    v = 0.36 + (_smooth(x, y, 8, 5) - 0.5) * 0.30 + (0.12 if face == 'top' else -0.06 if face == 'bottom' else 0.0)
                    star = _hash(x, y, 10)
                    shine(s, glow, name, face, x, y, dream[5] if star > 0.975 else dream[3] if star > 0.95 else s.shade(dream, max(0.04, v), x, y), night=0.62)
    s.box('core', *W['core'], dream, plain, seed=7)
    for face in ('right', 'left', 'front', 'back', 'top', 'bottom'):
        fx, fy, fw, fh = s.faces('core')[face]
        for y in range(fh):
            for x in range(fw):
                r = math.hypot(x - (fw - 1) / 2, y - (fh - 1) / 2 - 0.6) / 6.4
                c = s.shade(dream, max(0.10, 0.84 - r * 0.72 if face in ('right', 'left') else 0.26), x, y)      # rings of light, warm in the middle, and no spots in them
                if face in ('right', 'left') and (x, y) in ((1, 2), (10, 1), (9, 8), (2, 9)):
                    c = dream[5]
                shine(s, glow, 'core', face, x, y, c)
    # and drifting in it, what was swallowed: a house with a light in its window and a moon over it, a bed and a star
    roof, wall = cols('6a2030', '9a3442', 'c8504e', 'ea7c62'), cols('a88460', 'd2b080', 'f0dcac', 'fff4d4')
    lit = lambda name, face, x, y, c: shine(s, glow, name, face, x, y, c, day=0.70, night=0.50)
    def solid(name, ramp, base=0.62):
        s.box(name, *W[name], ramp, plain, seed=13, edges=0)
        for face, (fx, fy, fw, fh) in s.faces(name).items():
            for y in range(fh):
                for x in range(fw):
                    lit(name, face, x, y, s.shade(ramp, base + {'top': 0.34, 'right': 0.10, 'left': 0.10, 'bottom': -0.45}.get(face, -0.10) - y * 0.10, x, y))
    solid('house', wall, 0.72)
    for name, v in (('eaves', 0.42), ('roof', 0.56), ('ridge', 0.72)):
        solid(name, roof, v)
    for face, col, fw in flanks(s, 'house'):
        lit('house', face, col(1), 1, dream[4]); lit('house', face, col(3), 1, rgb('5a3424')); lit('house', face, col(3), 2, rgb('4a281c'))      # a window with a light in it, and a door
    red, linen, wood = cols('8c2436', 'c03c4c', 'e8685e'), cols('c8bca8', 'f0e8d8', 'fffcf4'), cols('4a2e20', '7a5236', 'a87c50')
    solid('bed', red, 0.70); solid('pillow', linen, 0.75); solid('headboard', wood, 0.62); solid('footboard', wood, 0.55)
    for face, col, fw in flanks(s, 'bed'):
        for i in range(fw):
            lit('bed', face, col(i), 1, wood[0] if i % 4 else wood[1])                       # the frame under the blanket
        lit('bed', face, col(fw - 1), 0, linen[1]); lit('bed', face, col(fw - 2), 0, linen[1])
    for name, v in (('moon_end', 0.80), ('moon_mid', 0.92), ('star_bar', 0.94), ('star_post', 0.94)):
        s.box(name, *W[name], crystal, plain, seed=17, edges=0)
        for face, (fx, fy, fw, fh) in s.faces(name).items():
            for y in range(fh):
                for x in range(fw):
                    shine(s, glow, name, face, x, y, s.shade(crystal, v, x, y), day=0.6, night=0.75)
    # plates over its back, each lying on the next, their hind edges worn pale
    for name in ('plate_a', 'plate_b'):
        s.box(name, *W[name], plate, stone(4, 0.05), seed=19, light=0.0, contrast=0.9)
        w, h, d = W[name][2:]
        for x in range(w):
            for z in range(d):                                                             # row 0 is the hind edge
                v = 0.80 - z * 0.055 - abs(x - (w - 1) / 2) * 0.012 + (0.10 if z == 0 else 0.0) - (0.10 if x % 4 == 3 else 0.0)
                s.put(name, 'top', x, z, s.shade(plate, v, x, z))
            s.put(name, 'back', x, 0, s.shade(plate, 0.72 - (0.10 if x % 4 == 3 else 0.0), x, 0))
    # crystals: the ends of dreams that would not go down
    for name in ('crystal_9', 'crystal_11', 'crystal_7', 'splinter_6', 'splinter_5'):
        s.box(name, *W[name], crystal, plain, seed=21, edges=0)
        w, h = W[name][2:4]
        for face in ('right', 'front', 'left', 'back'):
            for y in range(h):
                for x in range(w):
                    v = 0.86 - y / (h - 1) * 0.72 + (0.12 if x == 0 else -0.10 if x == w - 1 else 0.0) - (0.10 if face in ('left', 'back') else 0.0) - (0.12 if (y + x) % 5 == 4 else 0.0)
                    shine(s, glow, name, face, x, y, s.shade(crystal, max(0.0, min(1.0, v)), x, y), day=0.55, night=0.55)
        for x in range(w):
            for z in range(w):
                shine(s, glow, name, 'top', x, z, crystal[4] if x + z < w else crystal[3], day=0.55, night=0.55)
    for name in ('point_1', 'point_2'):
        s.box(name, *W[name], crystal, plain, seed=22, edges=0)
        for face, (fx, fy, fw, fh) in s.faces(name).items():
            for y in range(fh):
                for x in range(fw):
                    shine(s, glow, name, face, x, y, crystal[4] if face == 'top' or y == 0 else crystal[3], day=0.55, night=0.6)
    # the head: a brow that hangs over two eyes, a broad dip, a bump with the nostrils in it, lips drawn back from the gum
    s.box('head', *W['head'], hide, pelt, seed=23, light=0.04)
    s.box('muzzle', *W['muzzle'], hide, pelt, seed=25, light=0.05)
    s.box('nose', *W['nose'], hide, soft(4, 0.05), seed=27, light=0.09)
    s.stamp('nose', 'front', 0, 0, '............\n.kkk....kkk.\n..k......k..', {'k': rgb('0a0614')})
    for x in (2, 9):
        s.tone('nose', 'top', x, 4, -0.3)
    s.box('brow', *W['brow'], hide, soft(4, 0.05), seed=29, light=0.10)
    for x, y, v in ((1, 1, 0.90), (2, 1, 0.98), (1, 2, 0.74), (2, 2, 0.90), (3, 2, 0.70)):   # it looks out from under the brow, the inner corner shut
        shine(s, glow, 'brow', 'front', x, y, s.shade(dream, v, x, y), night=0.8)
    s.put('brow', 'front', 3, 1, s.shade(hide, 0.20, 3, 1))
    for x in range(6):
        s.tone('brow', 'front', x, 0, 0.10); s.tone('brow', 'front', x, 3, -0.30)
    for face, col, fw in flanks(s, 'brow'):
        for i in (2, 5):                                                                  # and a small eye or two behind, on the side
            shine(s, glow, 'brow', face, col(i), 2, s.shade(dream, 0.66, i, 2), night=0.8)
            s.tone('brow', face, col(i), 1, -0.35); s.tone('brow', face, col(i), 3, -0.2)
    for name, y in (('muzzle', 5), ('head', 9)):
        for face in ('right', 'front', 'left'):
            for x in range(s.faces(name)[face][2]):
                s.put(name, face, x, y, s.shade(maw, 0.80 if x % 4 else 0.62, x, y))
                s.tone(name, face, x, y - 1, -0.18)
    for name in ('muzzle', 'head'):
        w, d = W[name][2], W[name][4]
        for z in range(d):
            for x in range(w):
                s.put(name, 'bottom', x, z, s.shade(maw, 0.55 + (0.16 if z % 2 else 0.0) - abs(x - (w - 1) / 2) * 0.025, x, z))   # the ridged roof of the mouth
    s.rect('head', 'back', 0, 5, 20, 5, maw, push=-0.35)
    for name in ('lid', 'side_lid'):                                                       # shut when it sleeps
        s.box(name, *W[name], hide, plain, seed=30, light=0.12, edges=0)
        for face, x, y, sx in s.each(name):
            if y == W[name][3] - 1:
                s.put(name, face, x, y, hide[0])
    # teeth: rows of them, no two neighbours alike, and two tusks that stand up over the lip from below
    def row(name, face, cells, up):
        h = W[name][3]
        for x, n in enumerate(cells):
            for y in range(h):
                k = y if up else h - 1 - y                                                # counted from the gum
                c = (0, 0, 0, 0) if k >= n else tooth[1] if k == 0 else tooth[4] if k == n - 1 else tooth[3]
                s.put(name, face, x, y, c)
    for name, up in (('fangs', True), ('side_teeth', True), ('low_teeth', False), ('low_side', False)):
        s.box(name, *W[name], tooth, plain, seed=31, edges=0)
        s.clear(name)
        w, h, d = W[name][2:]
        if name in ('fangs', 'low_teeth'):
            cells = ([4, 3, 0, 3, 2, 0, 4, 3, 0, 3, 4, 0, 2, 3, 0, 3, 4] if name == 'fangs' else [2, 1, 0, 2, 2, 0, 1, 2, 0, 1, 2])
            row(name, 'front', cells, up); row(name, 'back', cells[::-1], up)
        else:
            cells = [3, 2, 0, 2, 3, 0, 3, 2, 0, 2, 2, 0, 1] if name == 'side_teeth' else [2, 1, 0, 2, 1, 0, 1, 2, 0, 2, 1, 0]
            for face, col, fw in flanks(s, name):
                row(name, face, [cells[col(i)] for i in range(fw)], up)
    s.box('tusk', *W['tusk'], tooth, plain, seed=33, edges=0)
    for face in ('right', 'front', 'left', 'back'):
        for y in range(7):
            for x in range(2):
                s.put('tusk', face, x, y, s.shade(tooth, 1.0 - y * 0.13 - x * 0.12 - (0.08 if face in ('left', 'back') else 0.0), x, y))
    s.rect('tusk', 'top', 0, 0, 2, 2, [tooth[4], tooth[4]])
    # the lower jaw and the pouch under it, pleated like the throat of a whale
    s.box('jaw', *W['jaw'], hide, pelt, seed=35, light=-0.02)
    for face in ('right', 'front', 'left'):
        for x in range(s.faces('jaw')[face][2]):
            s.put('jaw', face, x, 0, s.shade(maw, 0.80 if x % 4 else 0.62, x, 0))
            s.tone('jaw', face, x, 1, 0.08)
    for z in range(17):
        for x in range(19):
            s.put('jaw', 'top', x, z, s.shade(maw, 0.30 + z * 0.022 + (0.08 if (x // 2 + z // 3) % 2 else 0.0), x, z))
    s.box('pouch', *W['pouch'], skin, plain, seed=37, light=-0.10)
    for face, x, y, sx in s.each('pouch'):
        if sx % 3 == 2:
            s.tone('pouch', face, x, y, -0.32)
        elif sx % 3 == 0:
            s.tone('pouch', face, x, y, 0.08)
    for x in range(15):
        if x % 3 == 2:
            for z in range(13):
                s.tone('pouch', 'bottom', x, z, -0.3)
    s.box('tongue', *W['tongue'], tongue, soft(3, 0.05), seed=39, light=-0.02)
    for z in range(14):
        s.tone('tongue', 'top', 3, z, -0.22); s.tone('tongue', 'top', 4, z, -0.12)
    # legs and tail
    s.box('thigh', *W['thigh'], hide, soft(4, 0.04), seed=41, light=0.05)
    for face, x, y, sx in s.each('thigh'):                                                 # three rows of round scales over the shoulder, each lying on the next
        if y < 8:
            r, k = divmod(y, 3)
            c = (sx + r * 2) % 4
            fade = 1.0 - y * 0.09
            s.tone('thigh', face, x, y, (0.07 if k == 0 and c in (1, 2) else -0.20 if k == 2 and c in (1, 2) or k < 2 and c == 0 and k == 1 else 0.02) * fade)
    s.box('foot', *W['foot'], hide, pelt, seed=43, light=0.02)
    s.box('claws', *W['claws'], tooth, plain, seed=45, edges=0)
    gaps = (2, 4)
    for x in range(7):
        for face, n in (('front', 2), ('back', 2), ('top', 2), ('bottom', 2)):
            for y in range(n):
                if x in gaps:
                    s.put('claws', face, x, y, (0, 0, 0, 0))
                elif face == 'front':
                    s.put('claws', face, x, y, tooth[3 if y == 0 else 2])
                elif face == 'top':
                    s.put('claws', face, x, y, tooth[2 if y == 0 else 4])
    for name, light in (('tail', 0.02), ('tail_mid', 0.0), ('tail_tip', -0.02)):
        s.box(name, *W[name], hide, pelt, seed=47, light=light)
        w, h, d = W[name][2:]
        for z in range(d):                                                                 # the plates of the back run on along it, smaller
            for x in range(w // 2 - 2, w // 2 + 2):
                s.put(name, 'top', x, z, s.shade(plate, 0.62 + (0.14 if z % 4 == 0 else -0.18 if z % 4 == 3 else 0.0) - abs(x - w / 2 + 0.5) * 0.06, x, z))
        for x in range(w):
            for z in range(d):
                s.put(name, 'bottom', x, z, s.shade(skin, 0.32 + (0.08 if z % 3 == 0 else 0.0), x, z))
        for face, col, fw in flanks(s, name):
            for i in range(fw):
                s.put(name, face, col(i), h - 1, s.shade(skin, 0.30, i, h))
    s.save('entity/dream_eater.png'); glow.save('entity/dream_eater_glow.png')

# ------------------------------------------------------------------ the sky whale and the island on its back
def _whale(withered):
    import numpy as np
    f = Form.read('client/model/SkyWhaleModel.java')
    # one ramp from the night of its back to the pale of its belly
    hide = tones('121b4a', '1a2863', '26397f', '35509c', '4a6ab8', '6b8bd0', '94b0e4', 'bccff4', 'dfe8fc', 'f8faff', n=20) if not withered \
        else tones('0d0d17', '171826', '232536', '31344a', '43475f', '5b6079', '787d96', '969bb2', 'b4b8ca', 'd0d3e0', n=20)
    bone = tones('4a4458', '7a7288', 'aaa2b4', 'd4ccd8', 'f2ecf0', n=9)
    ink = rgb('070a1c') if not withered else rgb('05050a')

    def line(part, x, y, z):
        """Where the dark of the back gives way to the pale of the belly, and where the back begins, for each spot."""
        wave = (noise3(np.stack([np.zeros_like(z), np.sign(x) * 3.0, z], 1), 9.0, 5) - 0.5) * 4.0 + 1.4 * np.sin(z * 0.08 + 0.6)
        if part.startswith(('head', 'eye')):
            return 23.8 + wave * 0.25, 6.0
        if part.startswith('jaw'):
            return 23.2 + wave * 0.15, 6.0
        if part.startswith('tail'):
            return {'tail': 19.5, 'tail2': 19.0, 'tail3': 18.4}.get(part.split('.')[0], 19.0) + wave * 0.45, 9.0
        return 21.5 + wave, 4.0

    def flank(part):
        def g(t, seed):
            x, y, z = t.p[:, 0], t.p[:, 1], t.p[:, 2]
            if part.startswith(('fin', 'fluke')):
                out = np.clip(np.abs(x) / 50.0, 0, 1) if part.startswith('fin') else np.clip(np.abs(x) / 28.0, 0, 1)
                over = 0.12 + 0.26 * out + (noise3(t.p, 5.0, 9) - 0.5) * 0.10
                under = 0.86 - 0.22 * out + (noise3(t.p, 4.0, 11) - 0.5) * 0.10
                v = np.where(t.f == 1, under, np.where(t.f == 0, over, over + 0.12))
                return v - 0.52
            at, top = line(part, x, y, z)
            k = np.clip((y - top) / np.maximum(1.0, at - top), 0, 1)
            half = np.maximum(8.0, np.abs(x).max())
            v = 0.07 + 0.36 * k ** 1.25 + 0.09 * (np.abs(x) / half) ** 2 * (t.f == 0) + (noise3(t.p, 7.0, 3) - 0.5) * 0.12 + (noise3(t.p, 3.0, 4) - 0.5) * 0.05
            d = y - at
            pale = 0.70 + 0.22 * np.clip(d / 8.0, 0, 1) + (noise3(t.p, 6.0, 8) - 0.5) * 0.10
            v = np.where(d > 1.2, pale, np.where(d > 0, 0.57, v))
            return v - 0.52
        return g

    skin = Stuff(hide, round=0.35, contrast=0.14, rise=0.0, shade=0.22, lift=0.0)
    parts = [n for n in f.geo if n.split('.')[0].split('_')[0] in ('body', 'saddle', 'rim', 'head', 'eye', 'jaw', 'tail', 'tail2', 'tail3', 'fluke', 'fin')]
    for n in parts:
        f.lay(n.replace('.', r'\.') + '$', skin.but(grain=flank(n), solid=not n.startswith(('eye', 'saddle', 'rim'))))
    earth = Stuff(tones('4e4478', '6a5c9a', '8878b6', 'a797d0', 'c4b6e6', n=9) if not withered else tones('2e2a3e', '433e55', '5c566e', '77718a', '918ba2', n=9), round=0.2, contrast=0.6, grain=(4.0, 0.12), rise=0.0, shade=0.2)
    f.lay('island', earth.but(solid=False)); f.lay('boulder', earth)          # a calf has no island, and no shade of one on its back
    f.lay('trunk', Stuff(tones('3e3266', '5a4b86', '7c6ba8', 'a08fc8', 'c2b3e2', n=8) if not withered else bone, round=0.5, grain=(2.0, 0.06), rise=0.0, shade=0.3))
    leaf = Stuff(('33225f', '4c358c', '6b4fb2', '8c6dd2', 'b193ee', 'd9c4ff'), n=11, round=0.7, contrast=1.0, grain=(3.2, 0.10), rise=0.0, shade=0.30, lift=0.02)
    f.lay(['crown', 'bush'], leaf)
    f.paint()

    # ---- the grooves of the throat: from the chin back along the belly, each as long as it likes
    def groove(t):
        if t.face == 'back' or t.face == 'top':
            return None
        at = 25.0 if t.part.startswith('jaw') else 23.5
        if t.y < at + 0.8 + (2.0 + 1.6 * math.sin(t.x * 0.35) if t.face == 'front' else 0.0):
            return None
        s = int(math.floor(t.x if t.face in ('bottom', 'front') else t.y + 40)) + 200
        if t.z > 2 + _hash(s // 4, 1 if t.x > 0 else 2, 7) * 18:
            return None
        soft = 0.6 if t.face == 'front' else 1.0
        return -0.105 * soft if s % 4 == 0 else 0.03 if s % 4 == 1 else None
    f.over(groove, ['jaw', 'jaw.1', 'jaw.2', 'body', 'body.2'])

    # ---- the mouth: the long lip between the head and the jaw, and the corner of it turned up toward the eye
    def lip(t):
        if t.part.startswith('jaw'):
            top = {'jaw': 22.0, 'jaw.1': 23.0}.get(t.part, 23.6)
            if t.face == 'top':
                return ink
            if t.face in ('left', 'right', 'front') and t.y < top + 1.0:
                return 0.08
        elif t.face in ('left', 'right', 'front'):
            if t.face == 'front' and (t.part == 'head' and abs(t.x) < 23 and t.y > 21 or t.part == 'head.1' and abs(t.x) < 17 and t.y > 20.5):
                return ink                                                             # what one sees between the lips
            if t.y > {'head': 21.0, 'head.1': 20.6}.get(t.part, 20.2):
                return -0.08
    f.over(lip, ['jaw', 'jaw.1', 'jaw.2', 'head', 'head.1', 'head.2'])

    # ---- its eye, in a fold of hide: small for its size, and mild
    dim = rgb('0f1638') if not withered else rgb('0a0a12')
    f.stamp('eye_left', 'left', 0, 0, """
.uuuuuuu.
uuudddduu
.ddkkkkd.
.dkGGkwkd
.dkGgkkkd
..dddddd.
.lllllll.
""", {'u': 0.14, 'd': dim, 'k': ink, 'G': rgb('ffe08a') if not withered else rgb('d0202e'), 'g': rgb('d99a34') if not withered else rgb('7a0f1e'),
      'w': rgb('ffffff') if not withered else rgb('ff8a7a'), 'l': 0.22})

    # ---- the blowhole on its mound
    f.stamp('head.3', 'top', 4, 5, """
.dd..dd.
dkkddkkd
dkkddkkd
.dd..dd.
""", {'d': -0.05, 'k': ink})
    f.over(lambda t: 0.05 if t.face == 'top' and abs(t.x) < 1.1 and t.z < -53 else None, ['head', 'head.1', 'head.2'])                   # the ridge down its snout

    # ---- freckles of stars over all its back, and between some of them the lines of constellations
    def starry(t):
        if t.face == 'bottom' or t.part.startswith('rim') and t.face == 'top':
            return None
        lo = {'head': 19.0, 'head.1': 18.0, 'head.2': 17.0, 'tail': 17.0, 'tail2': 17.0, 'tail3': 17.0}.get(t.part, 17.5)
        if t.y > lo:
            return None
        h = _hash(int(math.floor(t.x)) + 300, int(math.floor(t.y)) * 97 + int(math.floor(t.z)) + 900, 17)
        many = 0.0085 if t.face == 'top' else 0.0065
        if h < many:
            return rgb('fff2c0') if h < many * 0.3 else rgb('b4d0ff')
        if h < many * 2.6:
            return 0.07
    if not withered:
        f.over(starry, [n for n in parts if not n.startswith(('jaw', 'eye', 'fin', 'fluke', 'rim', 'tail.'))])
        def sky(name, face, pts, links):
            fx, fy, fw, fh = f.faces(name)[face]
            for a, b in links:
                (x0, y0), (x1, y1) = pts[a], pts[b]
                n = max(abs(x1 - x0), abs(y1 - y0))
                for i in range(1, n):
                    x, y = round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n)
                    if i % 2 == 1 and 0 <= x < fw and 0 <= y < fh:
                        f.px[fx + x, fy + y] = moved(f.px[fx + x, fy + y], 0.10)
            for i, (x, y) in enumerate(pts):
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if i % 2 == 0 else ():
                    if 0 <= x + dx < fw and 0 <= y + dy < fh:
                        f.px[fx + x + dx, fy + y + dy] = moved(f.px[fx + x + dx, fy + y + dy], 0.13)
                f.put(name, face, x, y, rgb('fffbe8') if i % 2 == 0 else rgb('cfe0ff'))
        dipper = [(8, 5), (15, 3), (22, 6), (28, 4), (31, 9), (39, 10), (41, 4)]
        chain = [(0, 1), (1, 2), (2, 3), (3, 4), (4, 5), (5, 6), (6, 3)]
        sky('body', 'left', dipper, chain); sky('body', 'right', [(49 - x, y) for x, y in dipper], chain)
        sky('body.1', 'left', [(8, 4), (15, 7), (22, 3)], [(0, 1), (1, 2)]); sky('body.1', 'right', [(21, 4), (14, 7), (7, 3)], [(0, 1), (1, 2)])
        sky('head', 'top', [(6, 5), (12, 9), (10, 16), (17, 19), (40, 6), (46, 12), (41, 17)], [(0, 1), (1, 2), (2, 3), (4, 5), (5, 6)])
        sky('body', 'top', [(18, 6), (25, 12), (36, 10), (43, 18), (34, 26), (25, 23), (30, 36), (22, 44)], [(0, 1), (1, 2), (2, 3), (3, 4), (4, 5), (5, 1), (4, 6), (6, 7)])
    # ---- what has grown on it in all its years: rings of pale shell on the chin, the brow and the fins
    def shells(name, face, spots):
        for x, y in spots:
            f.stamp(name, face, x, y, '.w.\nwkw\n.s.', {'w': rgb('e8ecf8') if not withered else rgb('9a9cb0'), 'k': rgb('6a78a8') if not withered else rgb('3a3c50'), 's': -0.05})
    shells('jaw.1', 'left', [(1, 3)]); shells('jaw.2', 'front', [(4, 2), (7, 4), (31, 3)]); shells('head.1', 'top', [(1, 3), (42, 2)]); shells('head.2', 'top', [(3, 1), (28, 2)]); shells('jaw', 'left', [(3, 4), (6, 7)]); shells('jaw', 'right', [(20, 5)])

    # ---- the blades of the tail and the fins: swept back, their hind edge notched
    def blade(name, lead, trail, notch):
        """lead, trail: for a share of the way out (0 root, 1 tip) where the blade begins and ends, of its depth."""
        b = f.geo[name]; w, h, d = b.size
        for face in FACES6:
            fx, fy, fw, fh = f.faces(name)[face]
            for y in range(fh):
                for x in range(fw):
                    # (across: 0 at the root; along: 0 at the fore edge)
                    if face in ('top', 'bottom'):
                        out, along = (x + 0.5) / w, d - 1 - y
                    elif face == 'left':
                        out, along = 1.0, x
                    elif face == 'right':
                        out, along = 0.0, d - 1 - x
                    else:
                        out, along = ((x + 0.5) / w if face == 'front' else 1 - (x + 0.5) / w), (0 if face == 'front' else d - 1)
                    a, e = lead(out) * d, trail(out) * d
                    e -= notch(out)
                    if along + 0.5 < a or along + 0.5 > e:
                        f.px[fx + x, fy + y] = (0, 0, 0, 0)
                    elif face == 'top' and along + 0.5 > e - 1.2:
                        f.px[fx + x, fy + y] = moved(f.px[fx + x, fy + y], 0.13)
                    elif face == 'top' and along + 0.5 < a + 1.2:
                        f.px[fx + x, fy + y] = moved(f.px[fx + x, fy + y], 0.07)
    bite = lambda k, s: lambda o: (_hash(int(o * k), 3, s) * 2.4 if o > 0.25 else 0.0)
    # the middle of the flukes: thick, and rounded off behind
    f.over(lambda t: 'clear' if t.face in ('top', 'bottom') and t.lz > 9 - (abs(t.lx) / 10.0) ** 2 * 6 or t.face in ('back',) and abs(t.lx) > 3 or t.face in ('left', 'right') and t.lz > 3 else None, ['flukes'])
    blade('fluke_left', lambda o: 0.04 + 0.52 * o ** 1.7, lambda o: 0.62 + 0.38 * min(1.0, o / 0.45) - 0.10 * max(0.0, o - 0.85) / 0.15, bite(9, 5))
    blade('fin_left', lambda o: 0.0, lambda o: 1.0, lambda o: 0.0)
    blade('fin_tip_left', lambda o: 0.05 + 0.34 * o ** 1.6, lambda o: 1.0 - 0.10 * o, bite(6, 9))
    # knobs along the fore edge of the fins, as the old singers have
    f.over(lambda t: 0.14 if t.face == 'top' and t.lz < f.geo[t.part].at[2] + 2 + 3 * max(0.0, abs(t.lx) - 6) * 0.10 and int(abs(t.x)) % 4 == 0 else None, ['fin_left'])

    # ---- the folds of hide that hold the island: moss creeps over them and hangs down
    moss = tones('4a3c98', '6450b4', '826ace', 'a288e4', 'c6b0f8', n=7) if not withered else tones('322e42', '45405a', '5a556e', '736d86', '8a849c', n=7)
    def drape(t):
        s = int(math.floor(t.z if abs(t.nx) > 0.5 or t.part.startswith(('rim_left', 'rim_right')) else t.x)) + 100
        if t.part in ('rim_left', 'rim_right'):
            if t.face == 'top':
                return moss[3 + (_hash(s // 2, int(abs(t.x)), 5) > 0.6)] if abs(t.x) < 29.0 + (_hash(s // 2, 1, 3) > 0.45) else None
            if abs(t.nx) > 0.5 and t.y - 2.0 < _hash(s // 2, 9, 31) ** 2 * 6.5 - 0.6:
                return moss[max(0, 4 - int((t.y - 2.0) * 0.8))]
        else:
            if t.face == 'top' and abs(t.z) < 29.4 + _hash(s // 2, 4, 3) * 2:
                return moss[3 + (_hash(s // 2, int(abs(t.z)), 5) > 0.6)]
            if abs(t.nz) > 0.5 and t.y - 6.0 < _hash(s // 2, 9, 33) ** 2 * 4.5 - 0.4:
                return moss[max(0, 4 - int(t.y - 6.0))]
    f.over(drape, ['rim'])

    # ---- the island
    grass = tones('4b3e9a', '5f4fb4', '7763c8', '917bd8', 'ae98ea', 'cdbcfa', n=9) if not withered else tones('35313f', '46414f', '5a5563', '716b7a', '8b8594', n=9)
    flag = tones('5e5488', '7a6ea6', '988cc2', 'b6aada', 'd6ccf2', n=8) if not withered else tones('3a3648', '524d62', '6c667e', '88829a', 'a29cb2', n=8)
    wool = tones('aab4dc', 'd2daf2', 'eef2fd', 'ffffff', n=6) if not withered else tones('5e6378', '7c8198', '9aa0b6', 'b4b9cc', n=6)
    import random
    rnd = random.Random(323)
    blossoms = [(rnd.randrange(-23, 23), rnd.randrange(-23, 23)) for _ in range(26)]
    def turf(t):
        if t.face == 'bottom':
            return None
        x, z = int(math.floor(t.x)), int(math.floor(t.z))
        if t.face == 'top':
            edge = min(28 - abs(t.x), 28 - abs(t.z), (52.5 - abs(t.x) - abs(t.z)) * 0.8)
            rag = _smooth(x + 90, z + 90, 13, 3.0) * 3.4
            if edge < 0.9 + rag * 0.75:                                                # a rim of cloud wool, wide here and narrow there
                return wool[max(1, min(5, int(2.2 + _smooth(x + 40, z + 40, 7, 2.6) * 3.6)))]
            # a path of flat stones from the bow to the stern, winding round the tree
            way = 3.0 * math.sin(t.z * 0.10) + 0.4
            off = abs(t.x - way)
            if off < 3.6 + (_smooth(x, z, 19, 4.0) - 0.5) * 2.4 and abs(t.z) < 25:
                cell_z = (z + 100) // 5; cell_x = (x + 100 + (cell_z % 2) * 3) // 6
                gap = (z + 100) % 5 == 0 or (x + 100 + (cell_z % 2) * 3) % 6 == 0
                if gap:
                    return grass[2]
                v = 3.2 + (_hash(cell_x, cell_z, 21) - 0.5) * 2.4 + (0.8 if (z + 100) % 5 == 4 else 0) - (0.8 if (z + 100) % 5 == 1 else 0)
                return flag[max(0, min(7, int(v + 0.5)))]
            shade = 0.0
            for cx, cz, r in ((9, 7, 11.0), (-13, -11, 8.0), (16, -14, 7.0)):              # the shade under what grows there
                d = math.hypot(t.x - cx, t.z - cz)
                shade = max(shade, 1.0 - d / r)
            v = 3.9 + (_smooth(x + 60, z + 60, 29, 6.0) - 0.5) * 4.6 + (_smooth(x + 60, z + 60, 31, 2.4) - 0.5) * 1.6 - max(0.0, shade) * 2.6
            if _hash(x, z, 11) < 0.055 and shade <= 0:
                v += 2.0                                                               # a blade standing up in the light
            c = grass[max(0, min(8, int(v + 0.5)))]
            if not withered and (x, z) in blossoms and shade < 0.5:
                return rgb('ffe08a') if (x + z) % 3 else rgb('fff8dc')
            return c
        s = x if t.face in ('front', 'back') else z
        long = 1 + int(_hash(s // 2 + 50, 3, 17) * 3.2)
        if t.y < long:
            return wool[max(0, 4 - int(t.y * 1.4))]
    f.over(turf, 'island')
    # the stone: a cap of moss on it
    f.over(lambda t: moss[4 if _hash(t.fx, t.fy, 3) > 0.5 else 3] if (t.face == 'top' and _smooth(t.fx, t.fy, 23, 3.0) > 0.42) or (t.face in ('left', 'front', 'right', 'back') and t.fy == 0 and _hash(t.fx, 2, 23) > 0.55) else None, ['boulder'])
    # the trunk: long furrows, and the root of it spread
    f.over(lambda t: -0.07 if (t.fx + (1 if t.face in ('left', 'right') else 0)) % 3 == 0 and _hash(t.fx, t.fy // 5, 9) > 0.35 else None, ['trunk'])

    # ---- leaves: clumps with gaps at their edges, fruit of light among them; or what is left of them
    fruit = {}
    def foliage(t):
        a = min(t.fx, t.fw - 1 - t.fx, t.fy, t.fh - 1 - t.fy)
        if withered:
            return 'clear'
        k = _smooth(t.x + 80, t.y * 1.1 + t.z + 160, 37, 2.6)
        if a == 0 and k < 0.52 or a == 1 and k < 0.24 or k < 0.10:
            return 'clear'
        h = _hash(int(t.x * 2) + 200, int(t.y * 2) * 53 + int(t.z * 2) + 500, 41)
        if h < 0.014 and t.face != 'bottom':
            return rgb('fff0b0')
        if h > 0.90:
            return 0.07
        if h > 0.80:
            return -0.06
    f.over(foliage, '(crown|bush)')
    if withered:
        # bare twigs: on each side of the crown a few that fork outward from the middle of its foot
        for name in f.names('crown') + f.names('bush'):
            for face in FACES6:
                fx, fy, fw, fh = f.faces(name)[face]
                r2 = random.Random(name + face)
                for k in range(4 if fw > 12 else 3):
                    x, y = fw / 2 + r2.uniform(-1, 1), (fh - 1 if face not in ('top', 'bottom') else fh / 2)
                    ang = -math.pi / 2 + (k - 1.5) * 0.62 + r2.uniform(-0.2, 0.2) if face not in ('top', 'bottom') else k * math.pi / 2 + r2.uniform(-0.5, 0.5)
                    for step in range(int(max(fw, fh))):
                        if 0 <= int(x) < fw and 0 <= int(y) < fh:
                            f.px[fx + int(x), fy + int(y)] = bone[2 if step % 5 else 3] if step < 5 else rgb('4a4258') if step < 10 else rgb('38324a')
                        if step % 4 == 3:
                            ang += r2.uniform(-0.7, 0.7)
                        x += math.cos(ang); y += math.sin(ang)

    if withered:
        # the other face of it: behind the shoulder the hide is gone; there are bare ribs, and between them nothing
        def gone(t):
            if t.face in ('left', 'right') and t.part in ('body', 'body.1'):
                a = -17 + _hash(int(t.y) // 2, 3, 5) * 5; e = 27 - _hash(int(t.y) // 2, 4, 5) * 5
                lo = 11.5 + _hash(int(t.z + 60) // 3, 5, 5) * 2.0; hi = 24.5 - _hash(int(t.z + 60) // 3, 6, 5) * 2.0
                if a < t.z < e and lo < t.y < hi:
                    k = (t.z + 60 + (t.y - 11) ** 2 * 0.018) % 8.0
                    if k < 3.0:
                        return bone[max(1, min(8, int(6.4 - abs(k - 1.2) * 1.8 - (t.y - 11) * 0.22)))]
                    return 'clear'
                if a - 1.5 < t.z < e + 1.5 and lo - 1.5 < t.y < hi + 1.5:
                    return -0.10
            if t.part == 'body.1' and t.face == 'front' or t.part == 'body' and t.face == 'back':
                return 'clear' if abs(t.x) < 27.5 and 9.5 < t.y < 25 else None
            if t.part in ('body.2',) and t.face == 'top' or t.part == 'saddle' and t.face == 'bottom':       # what one sees within
                if abs(t.x) < 3.2 and t.part == 'saddle':
                    return bone[4 if int(t.z + 100) % 4 else 1]
                return rgb('0c0b14') if _smooth(t.x + 60, t.z + 60, 3, 4.0) > 0.5 else rgb('12101c')
        f.over(gone, ['body', 'body.1', 'body.2', 'saddle'])
        # and elsewhere the hide is cracked
        f.over(lambda t: -0.09 if t.face != 'bottom' and abs(_smooth(t.x + t.z * 0.5 + 200, t.y * 1.5 + t.z + 200, 53, 6.0) - 0.5) < 0.022 else None, ['head', 'body', 'tail', 'tail2', 'tail3'])
    return f

@creature
def sky_whale():
    f = _whale(False)
    f.save('entity/sky_whale.png')
    _whale(True).save('entity/sky_whale_withered.png')
    # and its shape from far off, for the sky of a migration: the same whale from the side, its flukes raised (tex13.py gives it its light)
    from PIL import Image
    far = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    k, z0, y0 = 0.352, -74.5, -38.0
    fluke = [(80, 14), (90, 10), (98, -8), (104, -10), (103, 4), (99, 14), (106, 25), (104, 29), (96, 24), (86, 21)]
    def inside(z, y):
        for n, q in f.geo.items():
            if n.startswith(('fluke', 'fin_tip')):
                continue
            c = Form._corners(q)
            if c[:, 2].min() <= z <= c[:, 2].max() and c[:, 1].min() <= y <= c[:, 1].max():
                return True
        if -34 <= z <= -14 and 26 <= y <= 26 + (14 - abs(z + 24)) * 1.1:                  # a fin that hangs down
            return True
        hit = False                                                                      # the raised flukes
        for (az, ay), (bz, by) in zip(fluke, fluke[1:] + fluke[:1]):
            if (ay > y) != (by > y) and z < (bz - az) * (y - ay) / (by - ay) + az:
                hit = not hit
        return hit
    for y in range(32):
        for x in range(64):
            n = sum(inside(z0 + (x + i) / k, y0 + (y + j) / k) for i in (0.25, 0.75) for j in (0.25, 0.75))
            if n:
                far.putpixel((x, y), (255, 255, 255, 255 if n > 2 else 150 if n == 2 else 80))
    save(far, 'environment/far_whale.png')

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

# ---- the habit of the abode: its keepers walk in it still, and so does he who founded it
def _habit(s, robe, trim, lining, skin, rope, seed=0):
    s.box('body', 24, 0, 8, 12, 6, robe, drape({8: 4, 12: 5, 22: 4, 25: 5}, 0.09), seed=seed + 7, edges=0)
    for y in range(12):
        s.tone('body', 'front', 4, y, -0.16)
    s.band('body', 9, 1, rope, push=0.02)
    s.box('cowl', 52, 16, 10, 4, 7, robe, drape({9: 1, 14: 1, 26: 1, 31: 1}, 0.07), seed=seed + 9, light=0.05, edges=0)
    s.band('cowl', 3, 1, trim, push=0.02)
    s.rect('cowl', 'top', 1, 1, 8, 5, lining, push=-0.1)                                # the shade about the neck
    s.rect('cowl', 'bottom', 0, 0, 10, 7, lining, push=0.0)
    s.box('upper', 106, 0, 4, 7, 4, robe, calm(0.04), seed=seed + 11, light=0.01, edges=0)
    s.box('sleeve', 84, 0, 5, 6, 6, robe, drape({3: 1, 7: 2, 13: 1, 19: 1}, 0.10), seed=seed + 13, light=0.03, edges=0)
    s.band('sleeve', 5, 1, trim, push=0.0)
    s.rect('sleeve', 'bottom', 0, 0, 5, 6, lining, push=0.0)                            # one looks into it
    s.box('half', 0, 0, 5, 12, 7, robe, drape({1: 4, 4: 2, 8: 3, 10: 5, 19: 4, 22: 3}, 0.11), seed=seed + 15, light=-0.03, edges=0)
    s.band('half', 10, 1, trim, push=0.0)
    for face in SIDES:
        for x in range(s.faces('half')[face][2]):
            s.tone('half', face, x, 11, -0.22)
    s.rect('half', 'left', 0, 0, 7, 12, lining, push=0.02)                              # the side that lies against the other half
    s.rect('half', 'bottom', 0, 0, 5, 7, lining, push=0.05)
    for y in range(12):
        s.tone('half', 'front', 4, y, -0.14)
    s.box('foot', 86, 12, 3, 2, 5, skin, plain, seed=seed + 17, light=0.04, edges=0)
    s.band('foot', 1, 1, cols('2a1c14', '46301f', '66492e', '8a6844'), push=0.05)       # a sole, and a strap over the instep
    s.rect('foot', 'top', 0, 2, 3, 1, cols('2a1c14', '46301f', '66492e', '8a6844'), push=0.0)
    s.tone('foot', 'front', 1, 0, -0.14)
    s.box('hand', 106, 11, 3, 4, 2, skin, plain, seed=seed + 19, edges=0)
    for face in ('front', 'back'):
        s.tone('hand', face, 1, 3, -0.30); s.tone('hand', face, 1, 2, -0.10); s.tone('hand', face, 2, 3, -0.10)
    for face in ('right', 'left'):
        s.tone('hand', face, 0, 3, -0.10)

# ---- the sleepwalker
def _sleepwalker(awake):
    s, glow = Skin(128, 64), Skin(128, 64)
    robe = cols('221d33', '322b49', '443c62', '5a507e', '74699c', '9288ba')
    under = cols('17132a', '211b38', '2d254a', '3b315e')
    skin = cols('6c5c72', '907f92', 'b3a2ae', 'd0c0c6', 'e8dcda')
    cap = cols('2a2358', '3b3278', '4f449a', '685cb8', '877bd2', 'a99fe6')
    cream = cols('857a90', 'ada1b0', 'd2c8cc', 'ece4de', 'fffaf0')
    _habit(s, robe, GOLD, under, skin, SAND)
    s.rect('cowl', 'front', 4, 1, 2, 3, robe, push=-0.05)                               # a clasp: a sickle moon
    s.stamp('cowl', 'front', 4, 1, 'gG\ng.\ngG', {'g': GOLD[3], 'G': GOLD[4]})
    # ---- the face, half hidden under the cap
    s.box('head', 52, 0, 8, 8, 8, skin, calm(0.03), seed=3, edges=0)
    for face in SIDES:
        for x in range(8):
            s.tone('head', face, x, 2, -0.26); s.tone('head', face, x, 3, -0.07)
    for face in ('right', 'left', 'back'):                                              # hair cropped close about the ears and the neck
        for y in range(2, 8):
            for x in range(8):
                f = 7 - x if face == 'right' else x if face == 'left' else 9
                if f >= 3 and not (y >= 7 and f < 6):
                    s.rect('head', face, x, y, 1, 1, cols('2e2838', '40384e', '564c66', '6e6480'), push=-0.05 - (0.06 if y == 2 else 0.0))
        if face != 'back':
            ear = 4 if face == 'right' else 3
            s.rect('head', face, ear, 4, 1, 2, skin, push=0.06)
    if awake:
        s.stamp('head', 'front', 0, 0, """
........
........
.dd..dd.
bEE..EEb
.Eo..oE.
.ss..ss.
..mmmm..
s......s
""", {'d': skin[0], 'b': -0.12, 'E': GOLD[4], 'o': rgb('4a2a18'), 's': -0.16, 'm': rgb('3c2236')})
        for x, y in ((1, 3), (2, 3), (1, 4), (5, 3), (6, 3), (6, 4)):
            glow.boxes['head'] = s.boxes['head']; glow.glow_from(s, 'head', 'front', x, y)
    else:
        s.stamp('head', 'front', 0, 0, """
........
........
........
.ll..ll.
.kk..kk.
.s....s.
...mm...
s......s
""", {'l': 0.14, 'k': mix(skin[0], rgb('3c3048'), 0.45), 's': -0.10, 'm': rgb('5a3a4c')})                 # the lids shut, the mouth a little open
    s.box('nose', 122, 8, 2, 2, 1, skin, plain, seed=4, light=0.06, edges=0.2)
    # ---- the nightcap
    s.box('band', 0, 19, 9, 3, 9, cream, calm(0.05, 3), seed=5, light=0.02, edges=0.3)
    s.rect('band', 'top', 1, 1, 7, 7, cap, push=-0.2)
    for face, x, y, sx in s.each('band'):
        if y == 1 and sx % 6 == 4:
            s.put('band', face, x, y, cap[3])                                           # a stitch of blue in it, all the way round
    s.box('cap_low', 86, 19, 7, 3, 7, cap, calm(0.05), seed=6, light=0.02, edges=0)
    s.box('cap_mid', 36, 27, 5, 4, 5, cap, calm(0.05), seed=8, light=0.05, edges=0)
    s.box('cap_end', 116, 11, 3, 5, 3, cap, calm(0.05), seed=10, light=0.06, edges=0)
    for name, spots in (('cap_low', (('front', 5, 1), ('left', 2, 0), ('back', 3, 1), ('right', 3, 1))), ('cap_mid', (('front', 1, 1), ('back', 2, 2), ('left', 1, 1))), ('cap_end', (('front', 1, 2), ('back', 1, 1)))):
        for face, x, y in spots:
            s.put(name, face, x, y, GOLD[3])                                            # small stars on it
    s.box('pompon', 36, 18, 3, 3, 3, cream, plain, seed=12, light=0.12, edges=0.6, round=0.3)
    # ---- the cord, and the candle in its dish
    for name, u, v, h in (('cord', 122, 0, 7), ('cord_b', 102, 12, 5)):
        s.box(name, u, v, 1, h, 1, SAND, plain, seed=14, edges=0, light=0.05)
        for face in SIDES:
            s.put(name, face, 0, h - 2, SAND[0]); s.put(name, face, 0, h - 1, SAND[4])
    brass = cols('5a3c16', '8a6124', 'b98a38', 'e0b658', 'f8e09a')
    s.box('saucer', 56, 27, 4, 1, 4, brass, plain, seed=16, edges=0.5)
    s.rect('saucer', 'top', 1, 1, 2, 2, brass, push=-0.25)
    s.box('stub', 114, 19, 2, 3, 2, cream, plain, seed=18, light=0.10, edges=0)
    s.put('stub', 'front', 1, 1, cream[4]); s.put('stub', 'right', 0, 2, cream[4])     # wax that has run
    if awake:
        s.put('stub', 'top', 0, 0, rgb('2a2230'))
    else:
        for x in (0, 1):
            for y in (0, 1):
                s.put('stub', 'top', x, y, rgb('fff2c0'))
    for skin_, on in ((s, True), (glow, not awake)):
        if on:
            skin_.boxes['flame'] = (48, 18, 1, 2, 1, GOLD, plain, 1, 0, 1, 0, False, 255, 0.0, 0)
            for face in SIDES:
                skin_.put('flame', face, 0, 0, rgb('ffc24a')); skin_.put('flame', face, 0, 1, rgb('fff3b8'))
            skin_.put('flame', 'top', 0, 0, rgb('ff9c38')); skin_.put('flame', 'bottom', 0, 0, rgb('fff3b8'))
    return s, glow

@creature
def sleepwalker():
    s, glow = _sleepwalker(False)
    s.save('entity/sleepwalker.png'); glow.save('entity/sleepwalker_glow.png')          # asleep, its candle shines
    s, glow = _sleepwalker(True)
    s.save('entity/sleepwalker_awake.png'); glow.save('entity/sleepwalker_awake_glow.png')      # awake, its eyes

# ---- the guard of the crypt
def forged(depth=0.03):
    """Iron plate: it takes the light in one long streak a third of the way down, and is quiet beside it."""
    still = calm(depth, 5)
    def f(sx, y, face, seed):
        return still(sx, y, face, seed) + (0.05 if y == 1 and face not in ('top', 'bottom') else 0.0)
    return f

@creature
def crypt_guard():
    s, eyes = Skin(128, 64), Skin(128, 64)
    iron = cols('0c0c15', '171723', '252534', '37374b', '4e4e66', '6c6c88', '9090ac')
    deep = cols('050509', '0b0b13', '14141f', '1e1e2c')
    mail = cols('0b0b12', '15151f', '20202c', '2e2e3e')
    trim = cols('3e2c14', '6c4f20', '9c7732', 'c9a14c', 'ecce84')
    violet = cols('2c1662', '5a30b0', '9464ea', 'c8a6ff', 'f0e4ff')
    cape = cols('160c26', '22143a', '331f54', '482c74', '603e96')
    none = (0, 0, 0, 0)
    # ---- the helm: the face is a dark slit with a light in it, between a brow and two cheek plates edged with gold
    s.box('head', 0, 0, 8, 8, 8, iron, forged(), seed=3, light=0.0, edges=0.4)
    s.rect('head', 'front', 0, 1, 8, 7, deep, push=0.0)
    for face, fc in (('right', 7), ('left', 0)):
        s.rect('head', face, fc, 2, 1, 2, deep, push=0.0)                               # the slit turns the corner
        d = -1 if face == 'right' else 1
        s.tone('head', face, fc + d, 2, -0.2); s.tone('head', face, fc + d, 3, -0.2)
        for x in range(8):
            s.rect('head', face, x, 7, 1, 1, trim, push=-0.05)
        for x, y in ((fc + 3 * d, 5), (fc + 5 * d, 5)):
            s.put('head', face, x, y, trim[3])                                          # rivets
    for x in range(8):
        s.rect('head', 'back', x, 7, 1, 1, trim, push=-0.05)
    s.stamp('head', 'front', 0, 0, """
........
........
.vv..vv.
.VW..WV.
........
........
""", {'v': violet[1], 'V': violet[3], 'W': violet[4]})
    for x, y in ((1, 3), (2, 3), (5, 3), (6, 3), (1, 2), (2, 2), (5, 2), (6, 2)):
        eyes.boxes['head'] = s.boxes['head']; eyes.glow_from(s, 'head', 'front', x, y)
    s.box('brow', 0, 27, 9, 2, 1, iron, plain, seed=5, light=0.08, edges=0.3)
    for face in SIDES:
        s.rect('brow', face, 0, 1, s.faces('brow')[face][2], 1, trim, push=0.02)
    s.box('cheek', 110, 13, 3, 5, 1, iron, calm(0.03), seed=7, light=0.05, edges=0)
    for y in range(5):
        s.rect('cheek', 'front', 2, y, 1, 1, trim, push=0.0)                            # gold along the edge of the slit
    s.rect('cheek', 'front', 1, 2, 1, 2, deep, push=0.1)                                # a slot to breathe through
    s.tone('cheek', 'front', 0, 4, -0.2)
    s.box('ridge', 88, 13, 2, 2, 9, iron, calm(0.03), seed=9, light=0.06, edges=0)
    s.rect('ridge', 'top', 0, 0, 2, 9, trim, push=0.0)
    s.rect('ridge', 'front', 0, 0, 2, 2, trim, push=0.10)
    hair = cols('24123e', '3c2068', '583494', '7a50bc', 'a07ade')
    s.box('plume', 118, 11, 2, 3, 3, hair, drape({1: 0, 5: 0, 8: 0}, 0.12), seed=11, light=0.10, edges=0)
    s.band('plume', 2, 1, trim, push=0.05)
    s.box('tail', 118, 0, 2, 9, 2, hair, drape({1: 1, 3: 3, 5: 0, 7: 2}, 0.12), seed=13, light=0.02, edges=0)
    s.put('tail', 'back', 0, 8, none); s.put('tail', 'right', 0, 8, none); s.rect('tail', 'bottom', 0, 0, 2, 2, none)
    # ---- mail beneath, and over it a breastplate that rises to a keel, with a stone in it
    s.box('body', 32, 0, 8, 12, 4, mail, calm(0.02), seed=15, edges=0)
    def rings(name, y0, y1):
        for face, x, y, sx in s.each(name):                                             # rings of mail lie in rows, each row over the next
            if y0 <= y < y1:
                s.tone(name, face, x, y, 0.05 if y % 2 == 0 else -0.07 if (sx + y // 2) % 3 == 0 else -0.02)
    rings('body', 6, 12)
    s.box('breast', 88, 0, 9, 7, 6, iron, forged(), seed=17, light=0.03, edges=0)
    for y in range(7):
        s.tone('breast', 'front', 4, y, 0.13); s.tone('breast', 'front', 5, y, -0.12)
    s.band('breast', 0, 1, trim, push=0.0)
    s.band('breast', 6, 1, iron, push=-0.18)
    s.stamp('breast', 'front', 0, 1, 'L.......d\n.L.....d.\n..L...d..', {'L': 0.07, 'd': -0.10})
    s.rect('breast', 'top', 1, 1, 7, 4, mail, push=0.0)
    s.box('gem', 110, 19, 2, 2, 1, violet, plain, seed=19, light=0.10, edges=0)
    s.put('gem', 'front', 0, 0, violet[4]); s.put('gem', 'front', 1, 1, violet[1])
    s.box('fauld', 44, 16, 9, 3, 6, iron, forged(), seed=21, light=0.03, edges=0)
    s.band('fauld', 0, 1, cols('2a1c12', '46301f', '66492e'), push=0.0); s.rect('fauld', 'front', 3, 0, 3, 1, trim, push=0.12)       # a belt and its buckle
    s.band('fauld', 2, 1, trim, push=-0.05)
    # ---- the cape: heavy cloth, worn through at the bottom, with the sign of the crypt upon it nearly gone
    s.box('cape', 0, 16, 10, 10, 1, cape, drape({2: 2, 5: 4, 8: 3, 13: 4, 16: 2, 19: 3}, 0.12), seed=23, light=0.04, edges=0)
    s.box('cape_low', 22, 16, 10, 9, 1, cape, drape({2: 0, 5: 0, 8: 0, 13: 0, 16: 0, 19: 0}, 0.12), seed=25, light=-0.05, edges=0)
    for name, h in (('cape', 10), ('cape_low', 9)):
        s.rect(name, 'front', 0, 0, 10, h, deep, push=0.25)
    for face in ('back', 'front', 'right', 'left'):
        s.rect('cape', face, 0, 0, s.faces('cape')[face][2], 1, trim, push=0.0)
    s.rect('cape', 'back', 0, 0, 2, 2, trim, push=0.12); s.rect('cape', 'back', 8, 0, 2, 2, trim, push=0.12)                         # clasps
    sign = mix(trim[1], cape[3], 0.45)
    s.stamp('cape', 'back', 3, 3, """
.gg.
gggg
g..g
gggg
.gg.
.gg.
""", {'g': sign})                                                                        # an eye? a keyhole? one cannot tell any more
    torn = (2, 0, 1, 3, 1, 0, 0, 2, 4, 1)
    for x, n in enumerate(torn):
        for k in range(n):
            s.put('cape_low', 'back', x, 8 - k, none); s.put('cape_low', 'front', 9 - x, 8 - k, none)
    s.rect('cape_low', 'bottom', 0, 0, 10, 1, none)
    for k in range(2):
        s.put('cape_low', 'left', 0, 8 - k, none)
    s.put('cape_low', 'right', 0, 8, none)
    # ---- arms: mail, a gauntlet with a flared cuff; two plates on the shoulder
    s.box('arm', 56, 0, 4, 12, 4, mail, calm(0.02), seed=27, edges=0)
    rings('arm', 0, 8)
    s.band('arm', 8, 4, iron, push=0.02); s.band('arm', 11, 1, iron, push=-0.18)
    for face in SIDES:
        s.tone('arm', face, 1, 10, -0.12); s.tone('arm', face, 2, 10, -0.12)
    s.rect('arm', 'bottom', 0, 0, 4, 4, iron, push=-0.2)
    s.box('cuff', 98, 24, 5, 3, 5, iron, plain, seed=29, light=0.06, edges=0)
    s.band('cuff', 0, 1, trim, push=0.0)
    s.box('pauldron', 74, 24, 6, 3, 6, iron, forged(), seed=31, light=0.08, edges=0)
    s.band('pauldron', 2, 1, trim, push=0.02)
    for x, z in ((1, 1), (4, 1), (1, 4), (4, 4)):
        s.tone('pauldron', 'top', x, z, -0.25)                                          # rivets sunk in it
    s.box('lame', 22, 26, 5, 2, 5, iron, plain, seed=33, light=0.0, edges=0)
    s.band('lame', 1, 1, iron, push=-0.12)
    # ---- legs: greaves, a plate over the thigh, one at the knee
    s.box('thigh', 72, 0, 4, 7, 4, mail, calm(0.02), seed=35, light=-0.02, edges=0)
    rings('thigh', 0, 7)
    s.box('shin', 18, 33, 4, 5, 4, iron, forged(), seed=36, light=-0.02, edges=0)
    s.band('shin', 2, 1, trim, push=-0.08)
    for name, h in (('thigh', 7), ('shin', 5)):
        for y in range(h):
            s.tone(name, 'front', 3, y, -0.28); s.tone(name, 'back', 0, y, -0.28)       # where one leg stands against the other
    s.box('tasset', 74, 15, 4, 5, 1, iron, calm(0.03), seed=37, light=0.05, edges=0)
    for x in range(4):
        s.rect('tasset', 'front', x, 4, 1, 1, trim, push=0.0)
    s.tone('tasset', 'front', 0, 1, 0.12); s.tone('tasset', 'front', 1, 1, 0.12)
    s.box('knee', 118, 17, 4, 3, 1, iron, plain, seed=39, light=0.08, edges=0.6)
    s.rect('knee', 'front', 1, 1, 2, 1, trim, push=0.02)
    s.box('sabaton', 44, 25, 4, 2, 6, iron, plain, seed=41, light=0.02, edges=0.5)
    for face, xs in (('right', (1, 3)), ('left', (2, 4))):
        for x in xs:
            s.tone('sabaton', face, x, 0, -0.2)                                         # laps of the iron shoe
    for y in range(2):
        s.tone('sabaton', 'front', 3, y, -0.35)
    for y in range(6):
        s.tone('sabaton', 'top', 3, y, -0.35)
    s.save('entity/crypt_guard.png'); eyes.save('entity/crypt_guard_eyes.png')

# ---- the Uninvited
@creature
def uninvited():
    s = Skin(128, 64)
    cloak = cols('0f1a24', '182836', '23394b', '315064', '446a80', '5f8a9e')
    dark = cols('05080c', '0a1017', '101a24', '182632')
    tunic = cols('1a1a24', '262633', '343445', '45455a', '5a5a72')
    leather = cols('22160f', '3a2618', '543a22', '705030', '8f6c42')
    ivory = cols('8a8496', 'b2acb8', 'd6d0d2', 'eee9e2', 'fffcf4')
    cloth = cols('301838', '47244c', '612f63', '7e467c', '9f659a', 'c492ba')
    none = (0, 0, 0, 0)
    # ---- the hood: deep, with nothing in it but dark; its front edge stands out before the face
    s.box('head', 62, 0, 8, 8, 8, dark, plain, seed=3, edges=0)
    s.box('hood', 0, 0, 9, 9, 9, cloak, drape({3: 3, 6: 1, 21: 1, 24: 3, 28: 2, 34: 2}, 0.08), seed=5, light=0.02, edges=0)
    for y in range(1, 9):
        for x in range(1, 8):
            s.put('hood', 'front', x, y, none)
    s.rect('hood', 'bottom', 0, 0, 9, 9, none)
    s.box('rim', 0, 36, 10, 2, 2, cloak, calm(0.04), seed=7, light=0.08, edges=0.3)
    s.rect('rim', 'bottom', 0, 0, 10, 2, dark, push=0.1); s.rect('rim', 'back', 0, 1, 10, 1, dark, push=0.1)
    s.box('cheek', 20, 27, 1, 7, 2, cloak, calm(0.04), seed=9, light=0.04, edges=0)
    s.rect('cheek', 'left', 0, 0, 2, 7, dark, push=0.15)                              # the side toward the face
    s.box('hood_mid', 50, 29, 6, 5, 3, cloak, drape({4: 1, 11: 1, 14: 1}, 0.07), seed=11, edges=0)
    s.box('hood_tip', 98, 29, 4, 4, 3, cloak, calm(0.04), seed=13, light=-0.04, edges=0.3)
    # ---- the mask: smooth porcelain that smiles, whoever is behind it; in the slits, a little violet: he looks at you
    s.box('mask', 0, 44, 8, 8, 1, ivory, plain, seed=15, light=0.1, edges=0)
    clay = tones('6f667c', '938a9c', 'b6afb9', 'd3cdd0', 'e9e4df', 'f6f2ea', 'fffdf6', n=9)
    ink = {'k': rgb('0b0812'), 'v': rgb('7f4fd8'), 'm': rgb('7a6d86'), 'n': rgb('5b4d69')}
    for y, row in enumerate((
            '.677776.',
            '67888876',
            '52277225',
            '5kv77vk5',
            '46677664',
            '4n6666n4',
            '.4mnnm4.',
            '..4554..')):
        for x, c in enumerate(row):
            s.put('mask', 'front', x, y, none if c == '.' else ink[c] if c in ink else clay[int(c)])
    for y in range(8):
        for face in ('left', 'right'):
            s.put('mask', face, 0, y, none if y in (0, 6, 7) else clay[3 if y < 4 else 2])
    for x in range(8):
        s.put('mask', 'top', x, 0, clay[7] if 0 < x < 7 else none); s.put('mask', 'bottom', x, 0, clay[2] if 1 < x < 6 else none)
    s.rect('mask', 'back', 0, 0, 8, 8, dark)
    for x, y in ((0, 0), (7, 0), (0, 6), (7, 6), (0, 7), (1, 7), (6, 7), (7, 7)):
        s.put('mask', 'back', x, y, none)
    # ---- the body: a dark tunic and a belt; the cloak's cape with its edge worn ragged; the bundle's cloth across his chest
    s.box('body', 36, 0, 8, 12, 5, tunic, drape({7: 5, 10: 4, 20: 5}, 0.07), seed=17, edges=0)
    s.band('body', 9, 2, leather, push=0.0); s.band('body', 10, 1, leather, push=-0.14)
    s.rect('body', 'front', 3, 9, 2, 2, STEEL, push=-0.05)
    s.rect('body', 'front', 1, 9, 1, 2, leather, push=0.16); s.rect('body', 'front', 6, 9, 1, 2, leather, push=0.16)
    s.box('mantle', 62, 16, 10, 6, 7, cloak, drape({2: 1, 5: 2, 9: 1, 14: 2, 19: 1, 22: 2, 27: 1, 31: 2}, 0.09), seed=19, light=0.03, edges=0)
    s.rect('mantle', 'bottom', 0, 0, 10, 7, none)
    for face, long in (('right', (0, 1, 0, 0, 1, 0, 0)), ('front', (0, 1, 0, 0, 0, 0, 1, 0, 0, 1)), ('left', (0, 0, 1, 0, 0, 1, 0)), ('back', (1, 0, 0, 1, 0, 0, 0, 1, 0, 0))):
        for x, n in enumerate(long):
            for k in range(n):
                s.put('mantle', face, x, 5 - k, none)
    for x, y in ((0, 0), (1, 0), (1, 1), (2, 1), (2, 2), (3, 2), (3, 3)):
        for k in (x, 9 - x):
            s.rect('mantle', 'front', k, y, 1, 1, cloth, push=0.05 if y % 2 else 0.0)       # the band of the bundle, over both shoulders to the knot
    for y in range(7):
        s.rect('mantle', 'top', 1, y, 2, 1, cloth, push=0.05); s.rect('mantle', 'top', 7, y, 2, 1, cloth, push=0.05)
    s.box('cape', 36, 17, 10, 9, 1, cloak, drape({3: 1, 6: 0, 9: 2, 13: 0, 16: 1, 19: 0}, 0.11), seed=21, edges=0)
    s.box('cape_low', 28, 27, 10, 7, 1, cloak, drape({3: 0, 6: 0, 9: 0, 13: 0, 16: 0, 19: 0}, 0.11), seed=23, light=-0.07, edges=0)
    for name in ('cape', 'cape_low'):
        h = s.boxes[name][3]
        s.rect(name, 'front', 0, 0, 10, h, dark, push=0.2)                              # its lining
    torn = (1, 0, 2, 1, 0, 0, 3, 1, 0, 2)
    for x, n in enumerate(torn):
        for k in range(n):
            s.put('cape_low', 'back', x, 6 - k, none); s.put('cape_low', 'front', 9 - x, 6 - k, none)
    s.rect('cape_low', 'bottom', 0, 0, 10, 1, none)
    s.put('cape_low', 'left', 0, 6, none); s.put('cape_low', 'right', 0, 6, none); s.put('cape_low', 'right', 0, 5, none)
    # ---- the bundle: a plum-coloured cloth with pale dots, and light at the fold where what he took shines through
    s.box('bundle', 96, 16, 8, 7, 6, cloth, calm(0.05, 4), seed=25, light=0.02, edges=0.4)
    for face, x, y in (('right', 1, 2), ('right', 4, 4), ('back', 1, 4), ('back', 3, 2), ('back', 6, 4), ('left', 1, 4), ('left', 4, 2), ('top', 2, 1), ('top', 6, 4)):
        s.put('bundle', face, x, y, cloth[5])
    for x, y in ((2, 0), (3, 0), (4, 0), (5, 0), (3, 1)):
        s.put('bundle', 'back', x, y, GOLD[3] if x in (3, 4) and y == 0 else GOLD[2])
    s.put('bundle', 'top', 3, 0, GOLD[4]); s.put('bundle', 'top', 4, 0, GOLD[3])
    s.box('knot', 112, 29, 3, 2, 2, cloth, plain, seed=27, light=0.08, edges=0.4)
    s.box('knot_end', 124, 16, 1, 3, 1, cloth, plain, seed=29, edges=0.5)
    # ---- arms and legs
    s.box('arm', 94, 0, 4, 12, 4, tunic, calm(0.04), seed=31, edges=0)
    s.band('arm', 9, 3, leather, push=-0.08)
    for face in SIDES:
        s.tone('arm', face, 1, 11, -0.22); s.tone('arm', face, 2, 11, -0.10)
    s.rect('arm', 'bottom', 0, 0, 4, 4, leather, push=-0.2)
    s.box('sleeve', 0, 18, 5, 5, 5, cloak, drape({2: 1, 7: 2, 12: 1, 17: 2}, 0.09), seed=33, light=0.05, edges=0)
    for face, long in (('right', (0, 1, 0, 0, 1)), ('front', (0, 0, 1, 0, 0)), ('left', (1, 0, 0, 1, 0)), ('back', (0, 1, 0, 0, 1))):
        for x, n in enumerate(long):
            for k in range(n):
                s.put('sleeve', face, x, 4 - k, none)
    s.rect('sleeve', 'bottom', 0, 0, 5, 5, none)
    s.box('bracer', 68, 29, 4, 4, 4, leather, calm(0.04), seed=35, light=0.0, edges=0)
    for y in (0, 2):
        s.band('bracer', y, 1, leather, push=0.17)                                        # bound with cord
    s.rect('bracer', 'top', 0, 0, 4, 4, none); s.rect('bracer', 'bottom', 0, 0, 4, 4, none)
    s.box('leg', 110, 0, 4, 7, 4, tunic, calm(0.04), seed=37, light=-0.02, edges=0)
    s.box('boot', 20, 18, 4, 5, 4, leather, calm(0.04), seed=39, light=-0.02, edges=0)
    s.band('boot', 0, 1, leather, push=0.06)
    for y in (2, 4):
        s.band('boot', y, 1, leather, push=0.13)                                          # soft boots, bound so that they make no sound
    s.box('foot', 0, 28, 4, 2, 6, leather, plain, seed=41, light=-0.06, edges=0.4)
    for name, h in (('leg', 7), ('boot', 5), ('foot', 2)):
        for y in range(h):
            s.tone(name, 'front', 3, y, -0.30); s.tone(name, 'back', 0, y, -0.30)       # where one leg stands against the other
    for y in range(6):
        s.tone('foot', 'top', 3, y, -0.30)
    s.save('entity/uninvited.png')

# ---- the First Dreamer
@creature
def first_dreamer():
    s = Skin(128, 64)
    robe = cols('8d86ae', 'aea8ca', 'cbc6e0', 'e2deF0', 'f3f1fa', 'ffffff')
    under = cols('6a6490', '847ea8', '9e98c0', 'b8b2d4')
    skin = cols('7c5c4a', '9f7e66', 'c1a084', 'dabea2', 'efdac4')
    hair = cols('9c9cb4', 'bcbcd0', 'd8d8e6', 'eeeef6', 'ffffff')
    _habit(s, robe, GOLD, under, skin, cols('5a4a8e', '7868b0', '988ad0', 'b8ace6'), seed=40)
    s.rect('cowl', 'front', 4, 1, 2, 2, GOLD, push=0.10); s.put('cowl', 'front', 4, 1, rgb('ffffff'))
    for face, x, y in (('front', 1, 8), ('right', 2, 7), ('right', 5, 8), ('back', 1, 7), ('back', 3, 8)):
        s.put('half', face, x, y, GOLD[3])                                              # stars worked above the hem
    # ---- the face: deep eyes under hanging brows, a brow with lines in it
    s.box('head', 52, 0, 8, 8, 8, skin, calm(0.03), seed=3, edges=0)
    s.rect('head', 'top', 0, 0, 8, 8, hair, push=-0.02); s.rect('head', 'back', 0, 0, 8, 8, hair, push=-0.06); s.rect('head', 'bottom', 0, 0, 8, 8, hair, push=-0.05)
    for face in ('right', 'left'):
        for y in range(8):
            for x in range(8):
                f = 7 - x if face == 'right' else x
                if y <= 1 or f >= 4 or (y >= 5 and f <= 2) or (y <= 4 and f == 0 and y != 3):
                    s.rect('head', face, x, y, 1, 1, hair, push=-0.05)
        ear = 4 if face == 'right' else 3
        s.rect('head', face, ear, 3, 1, 2, skin, push=0.08); s.tone('head', face, ear, 4, -0.14)
    s.stamp('head', 'front', 0, 0, """
HHHHHHHH
hsllllsh
WWW..WWW
wEe..eEw
bcs..scb
bBbbbbBb
HbbbbbbH
HHHHHHHH
""", {'H': hair[1], 'h': hair[2], 's': -0.12, 'l': -0.06, 'W': hair[4], 'w': hair[3], 'E': rgb('f4f6ff'), 'e': rgb('3c62a6'), 'c': mix(skin[3], rgb('d98a7a'), 0.35), 'b': hair[3], 'B': hair[4]})
    s.box('nose', 116, 11, 2, 3, 2, skin, plain, seed=4, light=0.03, edges=0.3)
    # ---- the circlet with its star
    s.box('circlet', 38, 27, 9, 1, 9, GOLD, plain, seed=5, light=0.04, edges=0.4)
    s.rect('circlet', 'top', 1, 1, 7, 7, hair, push=0.0)
    s.box('star', 122, 0, 2, 2, 1, GOLD, plain, seed=6, light=0.30, edges=0)
    s.put('star', 'front', 0, 0, rgb('ffffff')); s.put('star', 'front', 1, 1, GOLD[3])
    # ---- hair down his back; the beard, bound with a ring of gold where it reaches his lap
    s.box('hair', 102, 17, 9, 12, 3, hair, drape({1: 2, 4: 3, 6: 1, 9: 4, 13: 2, 16: 1, 18: 3, 21: 2}, 0.09, 0.03), seed=8, light=0.02, edges=0)
    for face in ('front', 'back'):
        for x, n in enumerate((1, 0, 0, 2, 0, 1, 0, 0, 2)):
            for k in range(n):
                s.put('hair', face, x, 11 - k, (0, 0, 0, 0))
    s.rect('hair', 'bottom', 0, 0, 9, 3, (0, 0, 0, 0))
    s.box('beard', 74, 27, 8, 5, 3, hair, drape({1: 1, 5: 2, 8: 1}, 0.09, 0.03), seed=10, light=0.08, edges=0)
    s.rect('beard', 'front', 3, 1, 2, 1, mix(skin[0], rgb('6a3a3a'), 0.4))
    s.box('beard_mid', 86, 19, 6, 6, 2, hair, drape({3: 0, 6: 1}, 0.09, 0.03), seed=12, light=0.05, edges=0)
    s.band('beard_mid', 4, 1, GOLD, push=0.05)
    s.box('beard_end', 38, 18, 4, 7, 1, hair, plain, seed=14, light=-0.05, edges=0)
    for face in ('front', 'back'):                                                      # it lies along his lap in locks, and comes to a point
        for y in range(7):
            for x, by in enumerate((0.10, -0.12, 0.04, -0.16)):
                s.tone('beard_end', face, x if face == 'front' else 3 - x, y, by)
        for x, y in ((0, 6), (3, 6), (3, 5)):
            s.put('beard_end', face, x if face == 'front' else 3 - x, y, (0, 0, 0, 0))
    s.rect('beard_end', 'bottom', 0, 0, 4, 1, (0, 0, 0, 0)); s.put('beard_end', 'right', 0, 6, (0, 0, 0, 0)); s.put('beard_end', 'left', 0, 6, (0, 0, 0, 0)); s.put('beard_end', 'left', 0, 5, (0, 0, 0, 0))
    # ---- the robe where it lies about him on the ground
    s.box('pool', 0, 19, 11, 4, 8, robe, drape({3: 1, 9: 1, 13: 2, 17: 1, 22: 1, 29: 1, 34: 2}, 0.10), seed=16, light=-0.02, edges=0)
    s.band('pool', 3, 1, GOLD, push=-0.02)
    s.save('entity/first_dreamer.png')

# ---- a passer-by
@creature
def passerby():
    s = Skin(64, 64)
    pale = cols('8492cc', 'a4b2e2', 'c3cff2', 'dde5fb', 'f2f6ff')
    linen = cols('8f9dd4', 'b2bfea', 'd2dcf7', 'eaf0fe', 'ffffff')
    hair = cols('6675b4', '7f8ecb', '9aa9de', 'b6c3ee', 'd2dcf9')
    def fade(part, thick, faces=SIDES):
        """How thick it is at each row, from the top: it thins toward the ground and toward the ends of its hands."""
        for face in faces:
            fx, fy, fw, fh = s.faces(part)[face]
            for y in range(fh):
                for x in range(fw):
                    c = s.px[fx + x, fy + y]
                    if c[3]:
                        s.px[fx + x, fy + y] = (c[0], c[1], c[2], int(c[3] * thick[y] / 255))
    none = (0, 0, 0, 0)
    # ---- a head with no face: smooth, with the least shade where the eyes would be
    pbox(s, 'head', pale, calm(0.03, 5), seed=3, light=0.10, edges=0)
    s.stamp('head', 'front', 0, 0, """
........
........
........
.dd..dd.
.Dd..dD.
...ll...
........
d......d
""", {'d': -0.05, 'D': -0.10, 'l': 0.10})
    # ---- someone's sleeping shirt, open at the neck, down to the knee; bare feet that do not quite come to the ground
    pbox(s, 'body', linen, drape({5: 6, 10: 7, 17: 6, 21: 5}, 0.07, 0.03), seed=5, light=0.04, edges=0)
    s.stamp('body', 'front', 2, 0, 'dddd\n.dd.\n.b..\n....\n.b..\n....\n.b..', {'d': -0.14, 'b': -0.20})
    for part, seed in (('right_arm', 7), ('left_arm', 9)):
        pbox(s, part, linen, drape({3: 4, 7: 5, 11: 4}, 0.07, 0.03), seed=seed, light=0.02, edges=0)
        s.band(part, 9, 3, pale, push=0.04)
        fade(part, (255,) * 8 + (235, 200, 140, 70))
        s.rect(part, 'bottom', 0, 0, 4, 4, none)
    for part, seed in (('right_leg', 11), ('left_leg', 13)):
        pbox(s, part, pale, calm(0.03, 5), seed=seed, light=0.0, edges=0)
        fade(part, (255, 255, 255, 255, 245, 230, 205, 170, 130, 90, 52, 22))
        s.rect(part, 'bottom', 0, 0, 4, 4, none); s.rect(part, 'top', 0, 0, 4, 4, none)
    # ---- on the outer layer: hair, the ends of the sleeves, the skirt of the shirt
    clear_parts(s, 'hat', 'jacket', 'right_sleeve', 'left_sleeve', 'right_pants', 'left_pants')
    pbox(s, 'hat', hair, drape({2: 1, 5: 2, 18: 1, 21: 2, 26: 2, 29: 1}, 0.08, 0.03), seed=15, light=0.06, edges=0)
    long = {'right': (7, 7, 7, 6, 6, 5, 4, 3), 'front': (3, 2, 1, 1, 2, 1, 2, 3), 'left': (3, 4, 5, 6, 6, 7, 7, 7), 'back': (7, 8, 8, 7, 8, 8, 8, 7)}
    for face, cut in long.items():
        for x, n in enumerate(cut):
            for y in range(n, 8):
                s.put('hat', face, x, y, none)
    s.rect('hat', 'bottom', 0, 0, 8, 8, none)
    for part, seed in (('right_pants', 17), ('left_pants', 19)):
        pbox(s, part, linen, drape({2: 1, 6: 2, 9: 1, 14: 1}, 0.09, 0.03), seed=seed, light=0.02, edges=0)
        for face, x, y, sx in s.each(part):
            if y > 6 or (y == 6 and sx % 3 == 1):
                s.put(part, face, x, y, none)
            elif y == 5:
                s.tone(part, face, x, y, -0.06)
        fade(part, (255, 255, 250, 240, 225, 205, 175) + (0,) * 5)
        s.rect(part, 'bottom', 0, 0, 4, 4, none); s.rect(part, 'top', 0, 0, 4, 4, none)
    for part, seed in (('right_sleeve', 21), ('left_sleeve', 23)):
        pbox(s, part, linen, drape({2: 5, 6: 6, 10: 5}, 0.08, 0.03), seed=seed, light=0.04, edges=0)
        for face, x, y, sx in s.each(part):
            if y < 5 or y > 9:
                s.put(part, face, x, y, none)
        fade(part, (0,) * 5 + (170, 215, 225, 205, 170, 0, 0))
        s.rect(part, 'bottom', 0, 0, 4, 4, none); s.rect(part, 'top', 0, 0, 4, 4, none)
    s.save('entity/passerby.png')

# ---- the woven guardian
@creature
def woven_guardian():
    s, eyes = Skin(64, 64), Skin(64, 64)
    linen = cols('9c866e', 'c6b090', 'e4d4b4', 'f6ecd4', 'fffaf0')
    sewn = rgb('3a2a6a')
    # ---- the face: a hoop of light wood, a cloth stretched in it, two gold beads sewn on with dark thread, a mouth of running stitches
    s.box('ring', 4, 23, 9, 9, 2, WOOD, timber(0.05, 'x'), seed=3, light=0.10, edges=0.4)
    hoop = ['..OOOOO..', '.OO...OO.', 'OO.....OO', 'O.......O', 'O.......O', 'O.......O', 'OO.....OO', '.OO...OO.', '..OOOOO..']
    for face in ('front', 'back'):
        for y, row in enumerate(hoop):
            for x, ch in enumerate(row):
                if ch == '.':
                    s.put('ring', face, x, y, (0, 0, 0, 0))
        s.tone('ring', face, 2, 0, 0.12); s.tone('ring', face, 3, 0, 0.2); s.tone('ring', face, 0, 3, 0.1)
    for face in ('top', 'bottom'):
        for x in (0, 1, 7, 8):
            for y in (0, 1):
                s.put('ring', face, x, y, (0, 0, 0, 0))
    for face in ('right', 'left'):
        for y in (0, 1, 7, 8):
            for x in (0, 1):
                s.put('ring', face, x, y, (0, 0, 0, 0))
    s.box('linen', 44, 0, 7, 7, 1, linen, calm(0.04, 3), seed=5, light=0.26, edges=0)
    for x in range(7):
        s.tone('linen', 'front', x, 0, -0.22)                                           # the hoop throws its shade on the cloth
    for y in range(1, 7):
        s.tone('linen', 'front', 0, y, -0.12)
    s.stamp('linen', 'front', 0, 0, """
.......
...m...
.dd.dd.
.Gg.Gg.
.go.go.
.dd.dd.
.......
""", {'G': GOLD[4], 'g': GOLD[3], 'o': GOLD[2], 'd': sewn, 'm': YARN[3]})
    s.rect('linen', 'back', 0, 0, 7, 7, linen, push=-0.12)
    for face in ('front', 'back'):                                                      # cut round, or its corners show beside the hoop
        for x, y in ((0, 0), (6, 0), (0, 6), (6, 6)):
            s.put('linen', face, x, y, (0, 0, 0, 0))
    for face, ends in (('top', ((0, 0), (6, 0))), ('bottom', ((0, 0), (6, 0))), ('right', ((0, 0), (0, 6))), ('left', ((0, 0), (0, 6)))):
        for x, y in ends:
            s.put('linen', face, x, y, (0, 0, 0, 0))
    eyes.boxes['linen'] = s.boxes['linen']
    for (x, y) in ((1, 3), (2, 3), (1, 4), (2, 4), (4, 3), (5, 3), (4, 4), (5, 4)):
        eyes.glow_from(s, 'linen', 'front', x, y)
    s.box('screw', 54, 33, 2, 2, 1, GOLD, plain, seed=7, edges=0)
    s.box('neck', 54, 28, 2, 3, 2, WOOD, timber(), seed=9, light=-0.12, edges=0)
    # ---- the ball of thread behind the face: every side wound another way
    s.box('ball', 24, 12, 7, 6, 5, YARN, plain, seed=11, round=0.35, edges=0)
    for face, way in (('right', 1), ('left', -1), ('top', 1), ('back', 0)):
        fx, fy, fw, fh = s.faces('ball')[face]
        for y in range(fh):
            for x in range(fw):
                k = (x + way * y) % 3 if way else y % 2 * 2
                s.tone('ball', face, x, y, (0.09, 0.0, -0.10)[k])
    for x in range(7):
        s.rect('ball', 'back', x, 2, 1, 1, GOLD, push=0.0)                              # the end of a gold thread goes once round it
    for face in ('right', 'left'):
        s.rect('ball', face, 0, 2, 5, 1, GOLD, push=0.0)
    # ---- the spool: the thread lies round it in even turns, a turn of gold among them
    s.box('spindle', 24, 0, 6, 8, 4, YARN, coil(0.11, 17), seed=13, light=0.05, edges=0)
    s.band('spindle', 2, 1, GOLD, push=0.0); s.band('spindle', 5, 2, INDIGO, push=0.04)
    for face, x, y, sx in s.each('spindle'):
        if y == 0:
            s.tone('spindle', face, x, y, -0.25)                                        # under the upper wheel
    s.box('flange', 26, 23, 8, 2, 6, WOOD, timber(0.05, 'x'), seed=19, light=0.06, edges=0.6)
    s.box('flange_low', 26, 31, 8, 2, 6, WOOD, timber(0.05, 'x'), seed=21, light=0.0, edges=0.6)
    # ---- the loose ends under it
    for name, u, v, w, d in (('fringe', 48, 8, 8, 0), ('fringe_side', 4, 0, 0, 6)):
        s.boxes[name] = (u, v, w, 8, d, YARN, plain, 1, 0, 1, 0, False, 255, 0.0, 0)
    for name, faces, long in (('fringe', ('front', 'back'), (6, 8, 5, 7, 7, 5, 8, 6)), ('fringe_side', ('right', 'left'), (7, 5, 8, 6, 8, 5))):
        for face in faces:
            for x, n in enumerate(long if face in ('front', 'right') else long[::-1]):
                r = GOLD if n == 5 else INDIGO if n == 8 else YARN
                for y in range(n):
                    s.put(name, face, x, y, s.shade(r, 0.62 - y * 0.05 - (0.08 if n == 7 else 0.0), x, y))
    # ---- shoulders: two bobbins of pale thread; arms and legs: rods wound in a deeper blue, with beads of wood for elbows and hands
    pale = cols('6a58b0', '8c78cc', 'ae9ce4', 'cdc0f4', 'eae4ff')
    s.box('spool', 4, 14, 4, 4, 4, pale, plain, seed=23, edges=0.4)
    for face in ('front', 'back', 'top', 'bottom'):
        for y in range(s.faces('spool')[face][3]):
            for x in (0, 3):
                s.rect('spool', face, x, y, 1, 1, WOOD, push=0.04)
            s.tone('spool', face, 2, y, -0.12)
    for face in ('right', 'left'):
        s.rect('spool', face, 0, 0, 4, 4, WOOD, push=0.08)
        s.rect('spool', face, 1, 1, 2, 2, WOOD, push=-0.26)
    for name, u, v, h, seed in (('rod', 48, 16, 5, 25), ('fore', 56, 16, 4, 27), ('leg', 16, 0, 12, 29)):
        s.box(name, u, v, 2, h, 2, INDIGO, coil(0.07, 4, 3.0), seed=seed, light=0.02, edges=0)
    s.band('fore', 3, 1, GOLD, push=-0.05)
    s.band('leg', 10, 1, GOLD, push=-0.12)
    s.box('bead', 26, 39, 3, 2, 3, WOOD, plain, seed=31, light=0.04, edges=0.6)
    s.box('hand', 14, 34, 3, 3, 3, WOOD, plain, seed=33, light=0.06, edges=0.5)
    for face in SIDES:
        s.tone('hand', face, 1, 2, -0.3)
    s.box('foot', 0, 34, 3, 2, 4, WOOD, timber(0.05, 'x'), seed=35, light=-0.02, edges=0.5)
    # ---- the needle: bright at the point, bound with thread where the hand holds it, an eye at the other end
    s.box('needle', 0, 0, 1, 29, 1, STEEL, plain, seed=37, edges=0)
    for face in SIDES:
        side = {'front': 0.10, 'right': 0.0, 'left': -0.14, 'back': -0.22}[face]
        for y in range(29):
            v = 0.98 if y < 2 else 0.74 - y * 0.008
            c = s.shade(STEEL, v + side * 0.8, 0, y)
            if 17 <= y <= 26:
                c = s.shade(INDIGO if y % 2 else YARN, 0.60 + side, 0, y)
            if y in (16, 27):
                c = s.shade(GOLD, 0.66 + side, 0, y)
            s.put('needle', face, 0, y, c)
    s.box('eye', 56, 22, 3, 5, 1, STEEL, plain, seed=39, light=0.04, edges=0.6)
    for face in ('front', 'back'):
        for y in (1, 2, 3):
            s.put('eye', face, 1, y, (0, 0, 0, 0))
        for x in (0, 2):
            s.put('eye', face, x, 4, (0, 0, 0, 0)); s.tone('eye', face, x, 0, -0.1)
    s.put('eye', 'front', 1, 3, GOLD[3]); s.put('eye', 'back', 1, 3, GOLD[2])          # a thread of gold through it
    s.save('entity/woven_guardian.png'); eyes.save('entity/woven_guardian_eyes.png')

if __name__ == '__main__':
    for n in (sys.argv[1:] or list(MADE)):
        MADE[n]()
        print('painted', n)
