"""The staff of the hotel, its guests who are not there, and what is drawn by hand on its doors. The skins are painted on the models themselves (form.py reads them
out of hotel/client/HotelModels.java), so that light, seams and stripes run on from one box into the next.
    python3 tools/hotel_mobs.py [name ...]"""
import math, os, sys
from PIL import Image
from hotel_kit import *
from hotel_kit import _hash
from form import Form, Stuff, moved
from px import save

J = 'hotel/client/HotelModels.java'
MADE = {}
def mob(f):
    MADE[f.__name__] = f
    return f

# ------------------------------------------------------------------------------------------------ on the doors
@mob
def door_plate():
    img = new()
    for y in range(5):
        for x in range(8):
            t = 6.6 - (x + y) * 0.16
            if y == 0 or x == 0:
                t = 9.0
            if y == 4 or x == 7:
                t = 3.2 if not (y == 0 or x == 0) else 6.0
            put(img, x, y, tone(BRASS, round(t * 2) / 2))
    put(img, 0, 0, tone(BRASS, 9.5))
    save(img, 'entity/hotel_door_plate.png')

@mob
def door_light():
    """What comes from under a shut door: a bright line, and a fan of light on the floor; below, the same with somebody standing behind the door."""
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 255))
    for k in range(2):
        feet = lambda x: k == 1 and (8 <= x <= 12 or 18 <= x <= 22)
        for y in range(16):
            for x in range(32):
                if y < 2:
                    v = (1.0 if y == 1 else 0.7) * (0.55 + 0.45 * min(1.0, min(x, 31 - x) / 5.0))
                    if feet(x):
                        v *= 0.10
                else:
                    d = (y - 2) / 14.0
                    side = min(1.0, min(x, 31 - x) / (3.0 + d * 8.0))
                    v = 0.62 * (1.0 - d) ** 1.7 * side
                    if k == 1:
                        # two shadows, that run wider and paler with the distance
                        for c in (10, 20):
                            c2 = 15.5 + (c - 15.5) * (1.0 + d * 0.25)
                            v *= 1.0 - max(0.0, 1.0 - abs(x - c2) / (3.0 + d * 2.0)) * (0.95 - d * 0.35)
                v = round(v * 14) / 14.0
                put(img, x, k * 16 + y, (int(255 * v), int(178 * v ** 1.12), int(84 * v ** 1.4), 255))
    save(img, 'entity/hotel_door_light.png')


# ------------------------------------------------------------------------------------------------ stuffs
MIDNIGHT = Stuff(('05060f', '0b1028', '131a3e', '1d2756', '2c3a72', '445492', '7082b8'), n=11, round=0.55, contrast=1.05, grain=(3.0, 0.035), rise=0.14, shade=0.30)
TROUSER = MIDNIGHT.but(ramp=('05060f', '0b0f24', '131a3a', '1e2852', '2f3c6e', '4a5a90'), n=10)
BRASSY = Stuff(('3e1e06', '6e400c', 'a06c18', 'cc9a30', 'eac454', 'f9e48e', 'fffbe2'), n=11, round=0.85, contrast=1.35, grain=None, rise=0.05, shade=0.30, lift=0.02)
GLOVE = Stuff(('7c748c', 'a49cae', 'c8c2cc', 'e4e0e2', 'f6f3f0', 'ffffff'), n=10, round=0.75, contrast=1.0, grain=(2.0, 0.02), rise=0.05, shade=0.24, lift=0.10)
BLACK = Stuff(('050409', '0e0d15', '1a1924', '2b2a39', '444357', '6c6b84'), n=9, round=0.6, contrast=1.1, grain=None, rise=0.06, shade=0.25)
WINE_ = Stuff(('1c040a', '3a0812', '5e121e', '86222e', 'ac3e42', 'cc6a60', 'e8a08a'), n=11, round=0.55, contrast=1.05, grain=(3.0, 0.04), rise=0.12, shade=0.30)
LEATHER_ = Stuff(('200e06', '3c1e0c', '5e3416', '804e26', 'a26e3e', 'c4965e', 'e2be8c'), n=11, round=0.35, contrast=1.0, grain=(2.6, 0.06), rise=0.10, shade=0.32)
GREEN_ = LEATHER_.but(ramp=('061610', '0e2a1e', '184430', '266246', '3e825e', '64a47e', '98c8a8'), n=11)
GOLD_ = lambda t: tone(BRASS, t)
SHIRT = (238, 232, 226, 255)

def flat_on(f, name, face, pts, c):
    """Sets texels of a face by their place on it."""
    x0, y0, w, h = f.faces(name)[face]
    for x, y in pts:
        if 0 <= x < w and 0 <= y < h:
            f.px[x0 + x, y0 + y] = c

# ------------------------------------------------------------------------------------------------ the Porter
@mob
def porter():
    f = Form.read(J, 'Porter')
    f.lay(['torso', 'right_arm$', 'left_arm$', 'right_fore$', 'left_fore$', 'right_tail', 'left_tail'], MIDNIGHT)
    f.lay(['right_arm.1', 'left_arm.1', 'right_fore.1', 'left_fore.1'], BRASSY.but(round=0.5, lift=-0.05))
    f.lay(['right_fore.2', 'right_fore.3', 'left_fore.2', 'left_fore.3', 'right_finger'], GLOVE)
    f.lay('neck', GLOVE.but(round=0.4)); f.lay('bow', WINE_.but(lift=0.04))
    f.lay(['right_leg$', 'left_leg$'], TROUSER); f.lay(['right_leg.1', 'left_leg.1'], BLACK.but(lift=0.04, contrast=1.3))
    f.lay(['head$', r'head\.1'], BLACK); f.lay([r'head\.[2-6]', 'knob'], BRASSY.but(round=0.95, contrast=1.25, lift=-0.02))
    f.lay('watch', BRASSY.but(round=0.4))
    f.paint()
    def dress(t):
        chest, waist = t.part == 'torso.1', t.part == 'torso'
        if (chest or waist) and t.face == 'front':
            x = abs(t.x)
            v = (t.y - (-2.0)) / 7.0                                              # 0 at the top of the chest
            if chest and x < 2.6 - v * 3.4:                                       # the shirt in the opening of the coat
                return SHIRT if x > 0.6 or t.fy % 2 else (214, 206, 206, 255)
            if chest and x < 3.4 - v * 3.4 and x >= 2.6 - v * 3.4:                # its edge, in gold
                return GOLD_(6.5 - v)
            if 1.6 < x < 2.6 and t.fy % 2 == (1 if chest else 0) and (not chest or v > 0.35):          # two rows of buttons
                return GOLD_(8.5 if t.x < 0 else 6.5)
            if x < 0.5:
                return -0.10                                                       # where one side lies over the other
        if t.part in ('torso',) and t.y > 10.0 and t.face not in ('top', 'bottom'):
            return GOLD_(4.5) if t.face == 'front' and abs(t.x) > 3 else None
        if t.part in ('right_leg', 'left_leg') and t.face == ('right' if t.part == 'right_leg' else 'left') and t.fx == 1:
            return GOLD_(6.0 - t.fy * 0.10)                                       # braid down the seam
        if t.part in ('right_tail', 'left_tail'):
            if t.fy == t.fh - 1 and t.face in ('front', 'back', 'left', 'right'):
                return GOLD_(5.0)
            if t.face in ('front', 'bottom'):
                return moved(tone(DYE['red'], 4.0), 0.0) if t.face == 'front' else None
        if t.part in ('right_arm.1', 'left_arm.1') and t.face in ('front', 'left', 'right', 'back'):
            return GOLD_(4.0) if t.fx % 2 else None                               # the fringe of the epaulettes
        if t.part == 'neck' and t.face == 'front' and t.fy == 1 and 1 <= t.fx <= 2:
            return -0.12
        return None
    f.over(dress)
    # the bell: a dark lip where the dome stands off its foot, one bright pane of a window on its left shoulder
    f.over(lambda t: -0.16 if t.face in ('front', 'back', 'left', 'right') and t.fy == t.fh - 1 else None, ['head.2', 'head.3'])
    flat_on(f, 'head.3', 'front', [(1, 0), (2, 0)], GOLD_(9.0)); flat_on(f, 'head.5', 'front', [(0, 1), (0, 0)], GOLD_(9.0)); flat_on(f, 'head.6', 'front', [(1, 0)], GOLD_(9.0))
    # the watch: its glass, and both hands near the top
    flat_on(f, 'watch', 'front', [(0, 0), (1, 0), (2, 0), (0, 1), (2, 1), (0, 2), (1, 2), (2, 2)], (246, 240, 224, 255)); flat_on(f, 'watch', 'front', [(1, 1), (1, 0)], (40, 26, 30, 255))
    f.save('entity/hotel_porter.png')

# ------------------------------------------------------------------------------------------------ the bellhop
def corners(f, name, c=None, faces=('front', 'back', 'right', 'left')):
    """Brass on the corners of a case."""
    for face in faces:
        x0, y0, w, h = f.faces(name)[face]
        for x, y, t in ((0, 0, 8), (1, 0, 7), (0, 1, 7), (w - 1, 0, 7), (w - 2, 0, 6), (w - 1, 1, 5), (0, h - 1, 5), (1, h - 1, 4), (0, h - 2, 6), (w - 1, h - 1, 3), (w - 2, h - 1, 4), (w - 1, h - 2, 4)):
            f.px[x0 + x, y0 + y] = GOLD_(t)

def straps(f, name, xs, r, faces=('front', 'back', 'top', 'bottom')):
    for face in faces:
        x0, y0, w, h = f.faces(name)[face]
        for x in xs:
            for y in range(h):
                f.px[x0 + x, y0 + y] = tone(r, 4.5 - y * 0.18 + (0.8 if y == 0 else 0))

@mob
def bellhop():
    f = Form.read(J, 'Bellhop')
    f.lay('low$', LEATHER_); f.lay('mid$', GREEN_); f.lay(['top$', 'lid$'], WINE_.but(round=0.35, grain=(2.6, 0.05)))
    f.lay(r'top\.1', Stuff(('020103', '060308', '0c060c'), n=4, round=0.2, grain=None, rise=0, shade=0.0, lift=-0.2))
    f.lay(['low_locks', 'mid_locks', r'lid\.1', 'button'], BRASSY); f.lay('eyes', Stuff(('b06a10', 'e8a828', 'ffdc6a', 'fff6c0'), n=6, round=0.3, grain=None, rise=0, shade=0, lift=0.2))
    f.lay('cap', WINE_.but(lift=0.04)); f.lay(['right_arm', 'left_arm', 'right_fore$', 'left_fore$'], WINE_.but(ramp=('14040c', '2c0a18', '4a1424', '6c2232', '903a46', 'b2605e'), n=10))
    f.lay(['right_fore.1', 'left_fore.1'], BRASSY.but(lift=-0.05)); f.lay(['right_fore.2', 'left_fore.2'], GLOVE)
    f.lay(['right_leg$', 'left_leg$'], TROUSER); f.lay(['right_leg.1', 'left_leg.1'], BLACK.but(lift=0.05, contrast=1.3))
    f.paint()
    for n, xs, r in (('low', (2, 9), LEATHER), ('mid', (1, 8), LEATHER)):
        straps(f, n, xs, r)
    corners(f, 'low'); corners(f, 'mid')
    for face in ('front', 'back', 'left', 'right'):                              # a seam all round, where each of them opens
        for n, y in (('low', 2), ('mid', 2)):
            x0, y0, w, h = f.faces(n)[face]
            for x in range(w):
                f.px[x0 + x, y0 + y] = moved(f.px[x0 + x, y0 + y], -0.13)
                if y + 1 < h:
                    f.px[x0 + x, y0 + y + 1] = moved(f.px[x0 + x, y0 + y + 1], 0.05)
    # labels of other houses: a moon over the sea, a star, a door
    def label(n, face, x, y, rows_, pal):
        x0, y0, w, h = f.faces(n)[face]
        for j, row in enumerate(rows_):
            for i, ch in enumerate(row):
                if ch != '.' and x + i < w and y + j < h:
                    f.px[x0 + x + i, y0 + y + j] = pal[ch]
    B, C, Y, R, G = tone(DYE['light_blue'], 6), tone(PAPER, 9), tone(BRASS, 8), tone(DYE['red'], 6), tone(DYE['cyan'], 5)
    label('low', 'right', 2, 1, ['BBBB', 'BCCB', 'BCBB', 'GGGG'], {'B': tone(DYE['blue'], 5), 'C': C, 'G': G}); label('low', 'back', 4, 2, ['CCCC', 'CRRC', 'CCCC'], {'C': C, 'R': R}); label('low', 'left', 3, 2, ['YYY', 'YRY', 'YYY'], {'Y': tone(DYE['yellow'], 7), 'R': R})
    label('mid', 'right', 1, 1, ['CCC', 'CYC', 'CCC'], {'C': tone(DYE['pink'], 7), 'Y': Y}); label('mid', 'left', 2, 1, ['CCC', 'CBC', 'CCC'], {'C': C, 'B': tone(DYE['blue'], 4)}); label('top', 'back', 2, 0, ['CCCC', 'CGGC'], {'C': C, 'G': G})
    label('top', 'right', 1, 1, ['CCC', 'CRC'], {'C': tone(DYE['yellow'], 8), 'R': R})
    def trim(t):
        if t.part == 'lid' and t.fy == t.fh - 1 and t.face in ('front', 'left', 'right', 'back'):
            return GOLD_(6.5 - t.fx * 0.15)
        if t.part == 'top' and t.fy == 0 and t.face in ('front', 'left', 'right', 'back'):
            return GOLD_(5.0 - t.fx * 0.12)
        if t.part == 'cap' and t.fy == 2 and t.face in ('front', 'left', 'right', 'back'):
            return GOLD_(7.5 - t.fx * 0.5)
        return None
    f.over(trim, ['lid', 'top', 'cap'])
    flat_on(f, 'eyes', 'front', [(1, 1)], (30, 14, 10, 255)); flat_on(f, 'eyes.1', 'front', [(0, 1)], (30, 14, 10, 255))
    f.over(lambda t: (5, 2, 6, 255) if t.face == 'bottom' else None, ['lid'])
    f.save('entity/hotel_bellhop.png')
    g = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    for n in ('eyes', 'eyes.1'):
        x0, y0, w, h = f.faces(n)['front']
        for y in range(h):
            for x in range(w):
                c = f.px[x0 + x, y0 + y]
                g.putpixel((x0 + x, y0 + y), (c[0], c[1], c[2], 255) if c[0] > 60 else (24, 10, 6, 255))
    save(g, 'entity/hotel_bellhop_eyes.png')

# ------------------------------------------------------------------------------------------------ the cart
@mob
def cart():
    f = Form.read(J, 'Cart')
    f.lay('body$', WINE_.but(round=0.1)); f.lay(r'body\.1', BRASSY.but(round=0.3, contrast=1.0)); f.lay(['front_hoop', 'back_hoop', 'ridge', 'rail'], BRASSY.but(round=0.7))
    f.lay('wheel\\d$', BLACK.but(lift=0.06)); f.lay('wheel\\d\\.1', BLACK.but(lift=0.06)); f.lay('wheel\\d\\.2', BRASSY)
    f.lay('lantern', BRASSY.but(lift=-0.10)); f.lay(r'lantern\.2', Stuff(('a85a14', 'e09a2c', 'fccb5e', 'fff0b0', 'fffdf0'), n=8, round=0.5, grain=None, rise=0, shade=0, lift=0.2)); f.lay('flame', Stuff(('ff9a20', 'ffd860', 'fffbe0'), n=5, round=0.5, grain=None, rise=0, shade=0, lift=0.3))
    f.lay('load$', GREEN_); f.lay('case', LEATHER_); f.lay('hatbox$', Stuff(('8a5a62', 'b8868c', 'dcb4b4', 'f2d8d2', 'fdf0ea'), n=9, round=0.4, grain=(2.0, 0.03), rise=0.1, shade=0.3)); f.lay(r'hatbox\.1', Stuff(('6a3a48', '92566a', 'b87a8c', 'd8a4ae'), n=8, round=0.4, grain=None, rise=0.1, shade=0.3))
    f.lay('bag', WINE_.but(ramp=('160c1c', '2a1a34', '442e50', '624a6e', '86708e', 'ac9ab0'), n=10)); f.lay('coat', MIDNIGHT); f.lay(['right_sleeve', 'left_sleeve'], MIDNIGHT); f.lay('coat$', BRASSY)
    f.paint()
    corners(f, 'load'); straps(f, 'load', (2, 8), LEATHER, ('front', 'back', 'top')); corners(f, 'case'); straps(f, 'case', (2, 6), WOOD['walnut'], ('front', 'back', 'top'))
    def deck(t):
        if t.part == 'body':
            if t.face == 'top':
                e = min(t.fx, t.fw - 1 - t.fx, t.fy, t.fh - 1 - t.fy)
                if e == 1:
                    return GOLD_(6.0)
                if (t.fx + t.fy) % 6 == 0 and (t.fx - t.fy) % 6 == 0 and e > 2:
                    return tone(DYE['red'], 7.5)
            elif t.face in ('front', 'back', 'left', 'right') and t.fy == 1:
                return GOLD_(6.5 if t.fx % 2 else 3.5)                              # the fringe of the carpet
        if t.part in ('load', 'case') and t.face in ('front', 'back', 'left', 'right') and t.fy == (3 if t.part == 'load' else 1):
            return -0.14
        if t.part == 'hatbox' and t.face not in ('top', 'bottom') and t.fx % 2:
            return tone(DYE['pink'], 5.5 - t.fy * 0.3)
        if t.part == 'bag' and t.face not in ('top', 'bottom') and (t.fx + t.fy) % 3 == 0:
            return tone(DYE['yellow'], 5.0 - t.fy * 0.4)
        if t.part == 'bag' and t.fy == 0 and t.face not in ('top', 'bottom'):
            return GOLD_(6.0)
        if t.part in ('coat.1', 'coat.2'):
            if t.face == 'back' or t.face == 'front':
                x = abs(t.x)
                if x < 0.5:
                    return -0.14
                if 1.0 < x < 2.0 and t.fy % 2 == 0:
                    return GOLD_(7.5)
            if t.part == 'coat.1' and t.fy == 0 and t.face not in ('top', 'bottom'):
                return tone(DYE['red'], 5)
            if t.part == 'coat.2' and t.fy == t.fh - 1 and t.face not in ('top', 'bottom'):
                return GOLD_(5.0)
        if t.part in ('right_sleeve', 'left_sleeve'):
            if t.fy == t.fh - 1 and t.face not in ('top', 'bottom'):
                return GOLD_(6.5)
            if t.face == 'bottom':
                return (3, 2, 6, 255)                                              # nobody's hand
        if t.part.startswith('wheel') and not t.part.endswith('.2') and t.face in ('left', 'right'):
            d = math.hypot(t.lz, t.ly)
            if d < 2.2:
                return GOLD_(6.5 - d) if (abs(t.lz) < 0.6 or abs(t.ly) < 0.6 or d < 1.2) else (18, 12, 18, 255)
        return None
    f.over(deck)
    for n in ('front', 'back', 'left', 'right'):                                   # the frame of the lantern
        x0, y0, w, h = f.faces('lantern.2')[n]
        for y in range(h):
            f.px[x0, y0 + y] = GOLD_(5.5); f.px[x0 + w - 1, y0 + y] = GOLD_(3.0)
    f.save('entity/hotel_cart.png')
    g = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
    for n in ('lantern.2', 'flame'):
        for face in ('front', 'back', 'left', 'right'):
            x0, y0, w, h = f.faces(n)[face]
            for y in range(h):
                for x in range(w):
                    if n == 'flame' or 0 < x < w - 1:
                        c = f.px[x0 + x, y0 + y]
                        g.putpixel((x0 + x, y0 + y), (c[0], c[1], c[2], 255))
    save(g, 'entity/hotel_cart_light.png')

# ------------------------------------------------------------------------------------------------ the Liftman
@mob
def liftman():
    f = Form.read(J, 'Liftman')
    f.lay(['cap'], WINE_.but(contrast=0.75, lift=-0.03)); f.lay('peak', BLACK.but(contrast=1.8, lift=0.05)); f.lay('badge', BRASSY); f.lay(['right_', 'left_'], GLOVE); f.lay(['right_hand.1', 'left_hand.1'], GLOVE.but(lift=0.0, round=0.4))
    f.paint()
    def trim(t):
        if t.part == 'cap' and t.face not in ('top', 'bottom'):
            if t.fy == 2:
                return GOLD_(7.5 - (t.fx % 4) * 0.6)
            if t.fy == 1:
                return tone(DYE['black'], 3.0 - t.fx * 0.05)
        if t.part == 'cap' and t.face == 'bottom':
            return (6, 3, 8, 255)                                                  # nothing under it
        if t.part == 'cap.1' and t.fy == 1 and t.face not in ('top', 'bottom'):
            return GOLD_(5.0 - t.fx * 0.1)
        if t.part in ('right_hand', 'left_hand') and t.face == 'front' and t.fy in (1, 2) and t.fx in (1, 2):
            return -0.05 if t.fx == 1 else -0.03                                   # the seams on the back of a glove
        if t.part in ('right_hand.1', 'left_hand.1'):
            if t.face == 'top':
                return (10, 6, 12, 255)                                            # and nothing in them
            if t.face == 'back' and t.fx == 1 and t.fy == 1:
                return GOLD_(8.0)
        return None
    f.over(trim)
    f.save('entity/hotel_liftman.png')

# ------------------------------------------------------------------------------------------------ the cat
@mob
def cat():
    f = Form.read(J, 'Cat')
    fur = Stuff(('040307', '09080d', '110f16', '19171f', '25222d', '363240', '4e495a'), n=11, round=0.7, contrast=1.15, grain=(2.4, 0.05), rise=0.12, shade=0.22, lift=0.02)
    f.lay(['chest', 'hips', 'head', 'jaw', 'right_ear', 'left_ear', 'right_fore', 'left_fore', 'right_hind', 'left_hind', 'right_paw', 'left_paw', 'tail'], fur)
    f.lay('collar$', WINE_.but(lift=0.08)); f.lay(r'collar\.1', BRASSY)
    f.paint()
    def face_(t):
        if t.part == 'head' and t.face == 'front' and t.fy in (1, 2):
            if t.fx in (0, 4):
                return tone(BRASS, 8.5 if t.fy == 1 else 6.5)
            if t.fx in (1, 3) and t.fy == 2:
                return tone(BRASS, 7.0)
            if t.fx in (1, 3) and t.fy == 1:
                return (8, 6, 12, 255)
        if t.part == 'head.1' and t.face == 'front' and t.fx == 1:
            return (150, 96, 104, 255)
        if t.part == 'jaw' and t.face == 'top':
            return (140, 50, 62, 255)
        if t.part in ('right_ear', 'left_ear') and t.face == 'front' and t.fy == 1:
            return (92, 62, 82, 255)
        if t.part == 'tail_tip' and t.lz > 2.4:
            return 0.05
        return None
    f.over(face_)
    f.save('entity/hotel_cat.png')
    x0, y0, w, h = f.faces('head')['front']                                        # asleep: two lines where the eyes are
    keep = {}
    for x, y in ((0, 1), (1, 1), (3, 1), (4, 1), (0, 2), (1, 2), (3, 2), (4, 2)):
        keep[x, y] = f.px[x0 + x, y0 + y]
        f.px[x0 + x, y0 + y] = f.px[x0 + 2, y0 + y] if y == 1 else (6, 4, 10, 255)
    f.save('entity/hotel_cat_asleep.png')
    for (x, y), c in keep.items():
        f.px[x0 + x, y0 + y] = c
    g = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    x0, y0, w, h = f.faces('head')['front']
    for x, y in ((0, 1), (4, 1), (0, 2), (4, 2), (1, 2), (3, 2)):
        c = f.px[x0 + x, y0 + y]
        g.putpixel((x0 + x, y0 + y), (int(c[0] * 0.8), int(c[1] * 0.8), int(c[2] * 0.8), 255))
    save(g, 'entity/hotel_cat_eyes.png')

# ------------------------------------------------------------------------------------------------ the dancers
@mob
def dancers():
    gowns = (('0a0310', '1c0818', '340e24', '541a34', '7a304a', 'a4586a'), ('050814', '0a1228', '142042', '223464', '3a5288', '6280b0'), ('0a0a08', '1a180e', '302a16', '4c4222', '6e6236', '9a8c58'), ('08060f', '141022', '241c3a', '3a2e58', '56487a', '8072a4'))
    for k, gown in enumerate(gowns):
        f = Form.read(J, 'Dancers')
        dark = Stuff(('040308', '0a0812', '14101e', '201a30', '322a48', '4e4468', '766a92'), n=11, round=0.6, contrast=1.1, grain=(3.0, 0.03), rise=0.22, shade=0.28, rim=0.06)
        f.lay(['he$', r'he\.', 'his_'], dark); f.lay(['she$', r'she\.1', 'her_'], dark.but(lift=0.03)); f.lay(['she$', 'skirt', 'hem', r'she\.1'], dark.but(ramp=gown, n=11, lift=0.05))
        f.paint()
        def fold(t):
            if t.part in ('hem', 'hem.1', 'skirt', 'skirt.1') and t.face not in ('top', 'bottom'):
                return 0.05 if t.fx % 4 == 0 else -0.05 if t.fx % 4 == 2 else None
            if t.part == 'he.1' and t.face == 'front' and abs(t.x) < 1.6 - (t.fy) * 0.3:
                return (118, 110, 140, 255)
            if t.part in ('his_right', 'his_left', 'her_right', 'her_left') and t.fy >= t.fh - 2 and t.face not in ('top', 'bottom'):
                return (150, 142, 172, 255) if t.part.startswith('his') else (120, 112, 142, 255)
            return None
        f.over(fold)
        # they are all but solid above, and below they are not there any more
        for n in f.geo:
            t = f.texels(n)
            for i in range(len(t.u)):
                u, v = int(t.u[i]), int(t.v[i]); c = f.px[u, v]
                y = t.p[i][1]
                a = 236 if y < 8 else 236 - (y - 8) / 16.0 * 215
                if n in ('hem.1',):
                    a = min(a, 110 - (y - 20) * 26)
                f.px[u, v] = (c[0], c[1], c[2], int(max(0, min(255, a))))
        f.save(f'entity/hotel_dancer_{k}.png')
    g = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
    for n, xs in (('his_head', (1, 4)), ('her_head', (1, 3))):
        x0, y0, w, h = f.faces(n)['front']
        for x in xs:
            for y, c in ((2, (196, 204, 240, 255)), (3, (236, 240, 255, 255))):
                g.putpixel((x0 + x, y0 + y), c)
    save(g, 'entity/hotel_dancer_eyes.png')

# ------------------------------------------------------------------------------------------------ what is worn
W_ = 'hotel/client/HotelWorn.java'
TERRY = Stuff(('8a7e8e', 'aca2ac', 'cbc3c6', 'e2dcd8', 'f1ece4', 'faf6ee', 'fffef9'), n=11, round=0.5, contrast=1.0, grain=(1.5, 0.07), rise=0.12, shade=0.28, lift=0.06)
@mob
def robe():
    f = Form.read(W_, 'Robe')
    f.lay(['body$', 'right_arm$', 'left_arm$', 'right_leg', 'left_leg'], TERRY); f.lay(['collar', 'lapel', 'belt', 'tie', 'right_cuff', 'left_cuff'], WINE_.but(lift=0.06, grain=(1.5, 0.05)))
    f.paint()
    def over(t):
        if t.part in ('right_leg', 'left_leg') and t.fy >= t.fh - 1 and t.face not in ('top', 'bottom'):
            return tone(DYE['red'], 6 - t.fx * 0.2)                                # the hem
        if t.part in ('right_leg', 'left_leg') and t.face in ('top', 'bottom'):
            return 'clear'
        if t.part == 'body' and t.face == 'front' and t.fx in (2, 3) and t.fy in (4, 5, 6):
            return tone(DYE['red'], 6.5 if t.fx == 2 else 5.0) if t.fy != 4 or t.fx == 3 else None          # a pocket mark with the bell of the house
        if t.part == 'body' and t.face in ('top', 'bottom'):
            return 'clear'
        if t.part in ('collar', 'belt') and t.face in ('top', 'bottom') or t.part in ('right_arm', 'left_arm', 'right_cuff', 'left_cuff') and t.face == 'bottom':
            return 'clear'
        if t.part == 'collar' and t.face == 'front' and 2 <= t.fx <= 5 and t.fy < 3:
            return 'clear' if 3 <= t.fx <= 4 or t.fy < 2 else None                 # open at the throat
        return None
    f.over(over)
    f.save('entity/hotel_robe.png')
@mob
def slippers():
    f = Form.read(W_, 'Slippers')
    f.lay(['right_leg$', 'left_leg$'], WINE_.but(ramp=('24100c', '40201a', '603428', '80503a', 'a4745a'), n=8, round=0.2)); f.lay(['right_leg.1', 'left_leg.1'], TERRY)
    f.paint()
    def over(t):
        if t.part.endswith('.1'):
            if t.face == 'back':
                return 'clear'
            if t.face == 'top' and t.fy == t.fh - 1 or t.face in ('left', 'right') and (t.lz > -0.3):
                return tone(DYE['red'], 6)
            if t.face == 'top' and t.fy in (1, 2) and t.fx in (1, 2):
                return GOLD_(8.0 if t.fx == 1 and t.fy == 1 else 6.0)
            if t.face == 'bottom':
                return 'clear'
        elif t.face == 'top':
            return tone(DYE['red'], 4.0)
        return None
    f.over(over)
    f.save('entity/hotel_slippers.png')

# ------------------------------------------------------------------------------------------------ over somebody asleep, and on the handle of a door
QUILT = Stuff(('5e5a66', '7f7a86', 'a29da6', 'c2bec4', 'd6d2d4', 'e6e3e2', 'f4f2ef'), n=11, round=0.45, contrast=1.0, grain=None, rise=0.05, shade=0.18, lift=0.05)
@mob
def cover():
    """A quilt with stitches crosswise; it takes the colour of the bed in the game, so here it is only light and shade."""
    f = Form.read(J, 'Cover')
    f.lay(['cover'], QUILT); f.lay(['sheet'], TERRY)
    f.paint()
    def stitch(t):
        if not t.part.startswith('cover') or t.face == 'bottom':
            return None
        if t.face != 'top':
            return -0.12 if t.fy == t.fh - 1 and t.part == 'cover' else None            # the hem
        # the stitches run on over all the heaps, for they are of one cloth
        a, b = round(t.x + t.z) % 8, round(t.x - t.z) % 8
        if a == 0 or b == 0:
            return -0.11 if a != b else -0.17
        return 0.06 if a in (3, 4, 5) and b in (3, 4, 5) else None                     # the down swells in the middle of a diamond
    f.over(stitch)
    f.over(lambda t: -0.10 if t.part.startswith('sheet') and t.face in ('top', 'front') and t.fy == t.fh - 1 else None)
    f.save('entity/hotel_cover.png')

@mob
def sign():
    """Both sides of the card: the moon on wine red begs for quiet, the broom on green for a tidy room. The side that hangs outward is the front."""
    def side(px, x0, quiet):
        r = DYE['red'] if quiet else DYE['green']
        for y in range(8):
            for x in range(5):
                t = 5.2 - y * 0.18 - x * 0.12
                edge = x in (0, 4) or y in (0, 7)
                px[x0 + x, 1 + y] = tone(r, 7.4 - (x + y) * 0.30) if edge else tone(r, round(t * 2) / 2)
        for x, y in ((0, 0), (4, 0), (0, 7), (4, 7)):
            px[x0 + x, 1 + y] = tone(BRASS, 8 - y * 0.4)
        px[x0 + 2, 1] = (18, 10, 14, 255)                                             # the eyelet
        if quiet:
            for x, y, c in ((2, 2, 8), (1, 3, 9), (1, 4, 8), (2, 5, 7), (3, 5, 6)):
                px[x0 + x, 1 + y] = tone(BRASS, c)
            px[x0 + 3, 1 + 2] = (250, 244, 226, 255)
        else:
            for x, y, c in ((2, 1, (226, 182, 124, 255)), (2, 2, (204, 156, 100, 255)), (2, 3, (182, 132, 80, 255)), (1, 4, tone(BRASS, 5)), (2, 4, tone(BRASS, 6)), (3, 4, tone(BRASS, 4)),
                            (1, 5, tone(BRASS, 8.5)), (2, 5, tone(BRASS, 9)), (3, 5, tone(BRASS, 7.5)), (1, 6, tone(BRASS, 7)), (2, 6, tone(BRASS, 6)), (3, 6, tone(BRASS, 5))):
                px[x0 + x, 1 + y] = c
    for name, first in (('hotel_sign', True), ('hotel_sign_tidy', False)):
        img = Image.new('RGBA', (32, 16), (0, 0, 0, 0)); px = img.load()
        side(px, 1, first); side(px, 7, not first)
        for x in range(5):
            px[1 + x, 0] = tone(BRASS, 8.0 - x * 0.3); px[6 + x, 0] = tone(BRASS, 3.0)
        for y in range(8):
            px[0, 1 + y] = tone(BRASS, 7.0 - y * 0.4); px[6, 1 + y] = tone(BRASS, 5.0 - y * 0.35)
        # the cord: over the handle and down to the eyelet
        for face in (13, 17):
            for x, y in ((1, 0), (0, 1), (2, 1), (0, 2), (2, 2)):
                px[face + x, 1 + y] = tone(DYE['red'], 7.5 - y)
        save(img, f'entity/{name}.png')

if __name__ == '__main__':
    for n, f in MADE.items():
        if not sys.argv[1:] or n in sys.argv[1:]:
            f()
