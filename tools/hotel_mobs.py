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

exec(compile(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_staff.py'), encoding='utf-8').read(), 'hotel_staff.py', 'exec'))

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

exec(compile(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_mobs2.py'), encoding='utf-8').read(), 'hotel_mobs2.py', 'exec'))
exec(compile(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_mobs3.py'), encoding='utf-8').read(), 'hotel_mobs3.py', 'exec'))

if __name__ == '__main__':
    for n, f in MADE.items():
        if not sys.argv[1:] or n in sys.argv[1:]:
            f()
