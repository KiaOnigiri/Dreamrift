"""Those of the floors above the sixtieth number: the manager, his bills, the great hand, the luggage cart, the service door. hotel_mobs.py runs this file after hotel_mobs2.py.
Painted as one body each on the models of hotel/client/LateModels.java."""
from hotel_gui import DIGIT as DIGIT_
L_ = 'hotel/client/LateModels.java'

def polished(depth, along=1, fine=0.75, long=0.10):
    """Wood that has been polished for a hundred years: long quiet strokes that run on from one box into the next."""
    def g(t, seed):
        q = np.stack([t.p[:, k] * (long if k == along else fine) for k in range(3)], 1)
        return (noise3(q, 1.6, seed) - 0.5) * 2 * depth + (noise3(t.p, 7.0, seed + 5) - 0.5) * depth * 0.8
    return g

CASEWOOD = Stuff(('100203', '220706', '39100c', '521a12', '6e2819', '8c3b23', 'ae5834', 'd2855a', 'f0b88c'), n=26, round=0.28, contrast=1.05, grain=polished(0.10), rise=0.20, shade=0.42, lift=-0.05, rim=0.12)
INWARD = Stuff(('0a0204', '180507', '2a0a0c', '3e1210', '561d17', '702c20'), n=16, round=0.1, contrast=0.8, grain=polished(0.06), rise=0.08, shade=0.55, lift=-0.16)
TAILCOAT = Stuff(('030309', '070713', '0c0c1e', '13132c', '1b1b3c', '262650', '363668', '505084', '7a7aac'), n=26, round=0.50, contrast=1.10, grain=hanging(0.05), rise=0.22, shade=0.34, lift=-0.05, rim=0.12)
SATIN = Stuff(('0a0620', '150d36', '241850', '37276c', '4e3a88', '6c58a6', '9682c6', 'c8bae6'), n=22, round=0.45, contrast=1.5, grain=(3.0, 0.03), rise=0.16, shade=0.28, lift=-0.10, rim=0.08)
STARCHED = Stuff(('4c5068', '757a92', 'a0a4b6', 'c6c9d2', 'e4e5e6', 'f8f6ee', 'ffffff'), n=20, round=0.55, contrast=1.0, grain=(2.2, 0.02), rise=0.08, shade=0.32, lift=0.07, rim=0.05)
STRIPED = Stuff(('0c0c14', '181822', '262632', '363644', '4a4a5a', '626274', '808094'), n=18, round=0.60, contrast=1.1, grain=(2.6, 0.02), rise=0.10, shade=0.34, lift=-0.02)
PATENT = Stuff(('020206', '06060c', '0b0b14', '12121e', '1c1c2c', '2a2a3e', '40405a', '6a6a88', 'a4a4c4'), n=26, round=0.45, contrast=1.2, grain=None, rise=0.0, shade=0.30, lift=-0.16, rim=0.10)
GOLDEN = BRASSY.but(ramp=('2a1404', '55300a', '855a14', 'b48628', 'dbb04a', 'f4d880', 'fff6cc'), n=22, lift=0.02, contrast=1.35, round=0.7, rim=0.08)
BLUED = Stuff(('04060e', '0a0e1c', '121a30', '1e2a48', '2e4068', '48608e', '7690b8', 'b8cce4'), n=20, round=0.45, contrast=1.5, grain=None, rise=0.06, shade=0.22, lift=-0.04, rim=0.12)
WINE = Stuff(('1c0208', '38060f', '5a0e1a', '7e1c28', 'a4343c', 'c85c58', 'e89484'), n=18, round=0.7, contrast=1.3, grain=(1.8, 0.04), rise=0.04, shade=0.28, lift=0.0, rim=0.06)
CREAMY = Stuff(('8a7450', 'b09a70', 'd0bc92', 'e8d8b4', 'f6ecd2', 'fffaec'), n=16, round=0.1, contrast=0.6, grain=(4.0, 0.03), rise=0.04, shade=0.14, lift=0.12)

INK_, RED_ = (26, 22, 34, 255), (172, 28, 34, 255)
MANAGER_EYES = ((255, 196, 92), (196, 140, 255), (255, 92, 72))

def as_light(g):
    """What is drawn over a thing as light is added to what is there, and nobody asks how opaque it is: whatever is half there is half as bright."""
    img = g if isinstance(g, Image.Image) else None
    w, h = (img.size if img else (g.w, g.h))
    for y in range(h):
        for x in range(w):
            c = img.getpixel((x, y)) if img else g.px[x, y]
            if c[3] < 255:
                k = c[3] / 255.0
                c = (int(c[0] * k), int(c[1] * k), int(c[2] * k), 255 if c[3] else 0)
                if img:
                    img.putpixel((x, y), c)
                else:
                    g.px[x, y] = c
    return g

def dial_face(t, sheet):
    """The dial he has for a face. Thirteen strokes on a ring; a hole to be wound by where each eye would be; and below, where a mouth would be, a little window for the date."""
    x, y = t.lx, t.ly
    d, a = math.hypot(x, y), math.atan2(x, -y) / (2 * math.pi)
    if d > 9.6:                                                                       # the corners are chased brass
        k = abs(abs(x) - 7.5) + abs(abs(y) - 7.5)
        return tone(BRASS, 9.0 if k < 1.2 and x + y < 9 else 7.6 if k < 1.2 else 3.6 if max(abs(x), abs(y)) > 9 and (x + y > 0) else 6.0 - (x + y) * 0.08)
    if d > 8.7:
        return tone(BRASS, 8.6 if x + y < 0 else 4.4)
    s = (a * 13) % 1.0
    near = min(s, 1 - s) * d * 2 * math.pi / 13
    if 6.6 < d <= 8.4 and near < 0.55:
        k = int(round(a * 13)) % 13
        return RED_ if k == 0 else INK_ if k % 3 == 0 else tuple(int(v) for v in (92, 78, 78, 255))
    ex, ey = abs(x) - 4.0, y + 4.0
    if max(abs(ex), abs(ey)) < 2.0:                                                   # an eye: a rim of brass, a square hole, and right in it something that shines
        return tone(BRASS, 8.0 if (x if x > 0 else -x) * 0 + ex + ey < -1 else 4.6) if max(abs(ex), abs(ey)) > 1.0 else (18, 8, 10, 255)
    if abs(x) < 3.6 and 3.2 < y < 7.0:                                                # the window
        edge = abs(x) > 2.6 or y < 4.2 or y > 6.0
        return tone(BRASS, 7.6 if y < 4.2 or x < -2.6 else 4.8) if edge else (250, 240, 214, 255)
    if 5.7 < d < 6.3:
        return blend(tone(PAPER, 8.6), INK_, 0.30)
    if abs(d - 2.6) < 0.45:
        return blend(tone(PAPER, 8.8), tone(BRASS, 5.0), 0.55)
    return tone(PAPER, 9.4 - (x + y + 10) * 0.05 - max(0.0, d - 6.0) * 0.18)

@mob
def manager():
    f = Form.read(L_, 'Manager')
    f.lay('.*', TAILCOAT)
    f.lay(['body', 'left_stile', 'right_stile', 'door', 'hood', 'left_horn', 'right_horn'], CASEWOOD)
    f.lay(['body.2'], INWARD.but(grain=polished(0.05)))
    f.lay(['body.3', 'body.4'], CASEWOOD.but(lift=-0.05))
    f.lay(['left_column', 'right_column'], CASEWOOD.but(round=0.7, lift=-0.16, contrast=1.3))
    f.lay(['left_lapel', 'right_lapel'], SATIN)
    f.lay(['collar'], STARCHED); f.lay('tie', WINE)
    f.lay(['left_leg', 'right_leg', 'left_shin', 'right_shin'], STRIPED)
    f.lay(['left_foot', 'right_foot'], PATENT); f.lay(['left_foot.1', 'right_foot.1'], STARCHED.but(lift=-0.06))
    f.lay(['left_fore.1', 'right_fore.1'], STARCHED)
    f.lay(['left_hand', 'right_hand', 'left_thumb', 'right_thumb', 'left_finger', 'right_finger'], STARCHED.but(round=0.6, lift=0.14))
    f.lay(['pendulum', 'left_weight', 'right_weight', 'key', 'urn', 'left_ball', 'right_ball', 'watch', 'bell', 'pin', 'door.1', 'coat.1', 'left_lid', 'right_lid'], GOLDEN)
    f.lay(['hour', 'minute', 'cane'], BLUED); f.lay(['cane$'], GOLDEN)
    f.lay(['dial'], CREAMY); f.lay('sheaf', CREAMY)
    f.lay('flower', WINE.but(ramp=('1c0a3a', '34175e', '542c86', '7848ac', 'a070cc', 'caa2e6', 'f0dcfa'), n=16))
    f.paint()
    def finish(t):
        b = t.part.split('.')[0]
        side = t.face not in ('top', 'bottom')
        # ---- the case
        if t.part == 'body' and side:
            return 0.07 if t.fy == 0 else -0.16 if t.fy == t.fh - 1 else None
        if t.part == 'body.1' and side:                                               # a line of brass let into the plinth
            return tone(BRASS, 7.4 - (t.fx % 7) * 0.25) if t.fy == 1 else None
        if t.part == 'body.2':
            if t.face == 'front' and abs(t.x) < 6.2:                                  # the lining behind the pendulum: buttoned velvet, dark as the inside of a mouth is not
                u, v = (int(t.lx + 30) + int(t.ly + 60)) % 6, (int(t.lx + 30) - int(t.ly + 60)) % 6
                k = 1.8 + min(u, 6 - u, v, 6 - v) * 0.75
                return tone(BRASS, 5.6) if u == 0 and v == 0 else tone(DYE['purple'], k * (0.55 + 0.45 * min(1.0, (t.ly + 31) / 18.0)))
            return None
        if b in ('left_stile', 'right_stile') and t.face == ('right' if b == 'left_stile' else 'left'):
            return tone(DYE['purple'], 1.6 + (0.6 if t.fy % 4 == 0 else 0.0))          # (the inner side of a stile, seen past the pendulum)
        if t.part == 'door':
            if t.face in ('front', 'back'):
                e = min(t.fx, t.fy, t.fw - 1 - t.fx, t.fh - 1 - t.fy)
                if e == 0:
                    return tone(WOOD['mahogany'], 6.6 if t.fx == 0 or t.fy == 0 else 3.2)
                if e == 1:
                    return tone(BRASS, 8.0 if t.fx == 1 or t.fy == 1 else 4.8)
                shine = (t.fx + t.fy) in (9, 10) and 3 < t.fy < 8 or (t.fx + t.fy) == 22 and 12 < t.fy < 17
                return (214, 224, 246, 255) if shine and t.face == 'front' else 'clear'
            return None
        if t.part == 'hood.1' and t.face in ('left', 'right'):                        # a round-headed panel on each side of the hood
            x, y = t.lz, t.ly + 12
            d = max(abs(x) / 4.6, abs(y + 1) / 7.0) if y > -5 else math.hypot(x / 4.6, (y + 4.6) / 3.6)
            return -0.13 if 0.86 < d < 1.04 else 0.05 if d < 0.86 else None
        if t.part in ('hood', 'hood.2', 'hood.3') and side:
            if t.part == 'hood.2' and t.fy == 1:
                return -0.15 if t.fx % 3 == 1 else 0.02                               # dentils
            return 0.06 if t.fy == 0 else None
        if t.part.startswith(('left_horn', 'right_horn')):
            if t.face == 'front' and t.part.endswith('.2'):                           # the scroll ends in a rose of brass
                d = math.hypot(t.fx - (t.fw - 1) / 2.0, t.fy - (t.fh - 1) / 2.0)
                return tone(BRASS, 9.0 if d < 0.8 else 6.8 if d < 1.6 else 4.6) if d < 2.3 else -0.05
            if t.face == 'front' and t.fy == 0:
                return 0.10
        if b in ('left_column', 'right_column'):
            if t.face == 'top' or t.face == 'bottom' or t.fy < 2 or t.fy > t.fh - 3 or t.fy in (9, 10):
                return tone(BRASS, 8.0 if t.fx == 0 else 5.4)
        if t.part == 'dial' and t.face == 'front':
            return dial_face(t, None)
        if t.part == 'dial' and side:
            return tone(BRASS, 5.4)
        # ---- the coat
        if t.part == 'coat' and t.face == 'back':
            if abs(t.lx) < 0.6:
                return -0.12
            if t.fy == t.fh - 1:
                return -0.10
            if abs(abs(t.lx) - (3.2 + (t.ly + 31) * 0.10)) < 0.5:                     # the two seams that make its waist
                return -0.07
        if b in ('left_flank', 'right_flank') and t.part.endswith('.1') and t.face == 'front':
            inner = t.fx == (0 if b == 'left_flank' else t.fw - 1)
            if inner:
                return tone(DYE['purple'], 6.2)
            if t.fy in (2, 6, 10) and t.fx == (1 if b == 'left_flank' else t.fw - 2):
                return tone(BRASS, 8.0)
        if b in ('left_lapel', 'right_lapel') and t.face == 'front':
            inner = t.fx if b == 'left_lapel' else t.fw - 1 - t.fx
            if t.part.count('.') == 0 and inner == 0:
                return 0.14
            if t.part.endswith('.1') and (t.fy == 0 or t.fy == t.fh - 1):
                return -0.13 if t.fy else 0.10
        if b in ('left_shoulder', 'right_shoulder') and t.face == 'top':
            return -0.06 if abs(t.lz) < 0.6 else None
        if b in ('left_arm', 'right_arm') and side and t.face == ('left' if b == 'left_arm' else 'right') and abs(t.lz) < 0.6:
            return -0.07
        if t.part in ('left_fore', 'right_fore') and t.fy in (7, 9) and t.face == 'back' and t.fx == 1:
            return tone(BRASS, 8.0)
        if t.part in ('left_fore.1', 'right_fore.1') and side:
            if t.face in ('left', 'right') and t.fx == 2 and t.fy == 1:
                return tone(BRASS, 9.0)
            return -0.08 if t.fy == t.fh - 1 else None
        if b in ('left_tail', 'right_tail', 'left_tip', 'right_tip'):
            if t.face == 'front':                                                     # the lining of the tails: violet satin
                return tone(DYE['purple'], 4.2 - (t.fx % 4 == 1) * 0.9 + (t.fy < 2) * -0.8)
            if t.face == 'back' and t.fx in (0, t.fw - 1):
                return -0.09
        if b == 'collar' and t.face == 'front':
            if abs(t.lx) < 1.2:
                return -0.14
            if t.fy == 0:
                return 0.05
            if abs(abs(t.lx) - (1.6 + t.fy * 1.0)) < 0.5:
                return -0.10                                                          # the wings of the collar, turned down
        if b == 'tie' and t.part != 'tie' and t.face in ('front', 'back'):
            return -0.10 if t.fx in (1, 3) and t.fy in (1, 2) else None
        # ---- legs
        if b in ('left_leg', 'right_leg', 'left_shin', 'right_shin') and side:
            if (t.fx + (0 if b.endswith('leg') else 0)) % 2 == 1:
                return tone(STEEL, 4.6 if t.face in ('front',) else 3.4)
            return -0.03
        if t.part in ('left_foot', 'right_foot'):
            if t.face == 'top' and t.fy > t.fh - 4 and 1 <= t.fx <= t.fw - 2:
                return (190, 196, 224, 255) if (t.fx, t.fy) in ((1, t.fh - 2), (2, t.fh - 2), (1, t.fh - 3)) else None
            if side and t.fy == t.fh - 1:
                return (10, 6, 8, 255)
        if t.part in ('left_foot.1', 'right_foot.1') and t.face in ('left', 'right') and t.fx % 2 == 0 and t.face == ('left' if 'left' in b else 'right'):
            return (30, 28, 40, 255) if t.fy == 1 else None                           # the buttons of his spats
        # ---- hands
        if b in ('left_hand', 'right_hand') and t.face == ('left' if b == 'left_hand' else 'right'):
            return -0.10 if t.fx in (1, 3) and t.fy > 1 else None                     # three lines on the back of each glove
        if t.part[:-1] in ('left_finger', 'right_finger') and side and t.fx == 0 and t.face in ('left', 'right') and t.fy > 0:
            return -0.05
        # ---- things
        if t.part == 'cane.2' and t.face in ('left', 'right'):                        # a ring, pierced like that on the hand of a watch
            d = math.hypot(t.fx - 3.5, t.fy - 3.5)
            return 'clear' if d > 4.2 or d < 1.9 else tone(BRASS, 8.4 if t.fx + t.fy < 6 else 5.0) if 2.0 < d < 2.9 else None
        if t.part == 'cane.3' and t.face in ('left', 'right'):
            return 'clear' if t.fy > 4 and t.fx == (0 if t.fy < 7 else 0) and t.fy > 5 else None
        if t.part == 'cane.1' and side and t.fy in (2, 3, 12):
            return tone(BRASS, 7.4 if t.fx == 0 else 5.2)
        if t.part == 'watch' and t.face in ('front', 'back'):
            d = math.hypot(t.fx - 3.0, t.fy - 3.0)
            if d > 3.9:
                return 'clear'
            if d < 2.6:
                return INK_ if (t.fx, t.fy) in ((3, 1), (3, 2), (3, 3), (4, 4)) else tone(PAPER, 9.2)
        if t.part in ('key.1', 'key.2') and t.face in ('front', 'back'):
            d = math.hypot(t.fx - 2.0, t.fy - 2.0)
            return 'clear' if d > 2.7 or d < 0.6 else None
        if b == 'pendulum' and t.part != 'pendulum' and t.face in ('front', 'back'):
            d = math.hypot(t.lx, t.ly - 15.5)
            return tone(BRASS, 10.0 if math.hypot(t.lx + 1.2, t.ly - 14.3) < 1.1 else 8.6 - d * 0.75 if d < 3.4 else 4.4)
        if b == 'sheaf' and side:
            if t.face in ('left', 'right'):
                return RED_ if t.fy == 1 and t.fx > 1 else INK_ if t.fy in (3, 5, 7) and t.fx % 5 else None
            return -0.12 if t.fx % 2 else None
        return None
    f.over(finish)
    f.save('entity/hotel_manager.png')
    # ---- what of him shines by itself: his eyes, another colour in each hour of the fight; what is behind the glass when it is open; his cane before it strikes
    def shine(name, pick):
        g = Form.read(L_, 'Manager')
        g.over(pick)
        as_light(g).save(f'entity/hotel_manager_{name}.png')
    for k, c in enumerate(MANAGER_EYES):
        def eyes(t, c=c):
            if t.part == 'dial' and t.face == 'front':
                ex, ey = abs(t.lx) - 4.0, t.ly + 4.0
                if max(abs(ex), abs(ey)) < 1.0:
                    return c + (255,)
                if max(abs(ex), abs(ey)) < 2.0:
                    return c + (70,)
                if abs(t.lx) < 2.6 and 4.2 < t.ly < 6.0:
                    return (255, 236, 190, 120)
            return None
        shine(f'eyes_{k}', eyes)
    def chest(t):
        b = t.part.split('.')[0]
        if b == 'pendulum':
            d = math.hypot(t.lx, t.ly - 15.5)
            return (255, 236, 160, 255) if t.part != 'pendulum' and t.face in ('front', 'back') and d < 2.2 else (255, 206, 110, 230) if t.part != 'pendulum' else (255, 200, 110, 120)
        if t.part == 'body.2' and t.face == 'front' and abs(t.x) < 6.2:
            d = math.hypot(t.lx / 1.2, (t.ly + 13))
            return (214, 150, 255, int(max(0.0, 190 - d * 12)))
        if b in ('left_stile', 'right_stile') and t.face == ('right' if b == 'left_stile' else 'left'):
            return (190, 130, 250, 60)
        if b in ('left_weight', 'right_weight'):
            return (255, 206, 120, 90)
        return None
    shine('chest', chest)
    def edge(t):
        if t.part.split('.')[0] == 'cane' and t.part != 'cane':
            rim = t.fx in (0, t.fw - 1)
            o = f.px[t.u, t.v]
            return None if o[3] == 0 else (255, 226, 150, 255) if rim else (255, 170, 80, 150)
        return None
    shine('cane', edge)

# ------------------------------------------------------------------------------------------------ the great hand
HAND_LIGHT = (255, 206, 118)

def hand_half(z):
    """How wide the head of the great hand is on either side, so far from where its ring begins."""
    if z < 40:
        return 3.0
    if z < 51:
        k = (z - 40) / 11.0
        return 3.0 + 4.0 * math.sin(k * math.pi / 2)
    if z < 76:
        k = (z - 51) / 25.0
        return 7.0 - 5.6 * k ** 0.85
    return max(0.6, 1.5 - (z - 76) / 12.0 * 1.0)

@mob
def clock_hand():
    f = Form.read(L_, 'Hand')
    f.lay('.*', BLUED.but(round=0.15, lift=-0.30, contrast=0.8, shade=0.1)); f.lay([r'hub\.3'], GOLDEN.but(round=0.4))
    f.paint()
    lit = Image.new('RGBA', (f.w, f.h), (0, 0, 0, 0))
    def cut(t):
        side = t.face not in ('top', 'bottom')
        rim = None
        if t.part == 'head':                                                               # a ring, and in it a moon three days old
            d, m = math.hypot(t.lx, t.lz - 12.0), math.hypot(t.lx - 2.6, t.lz - 10.4)
            if side:
                return 'clear' if min(abs(t.lx), abs(t.lz - 12.0)) > 3.4 else G_(7.0 if t.fy == 0 else 4.0)
            if d > 12.0 or d < 8.4 and m > 6.0:
                return 'clear'
            rim = d > 10.9 or 8.4 <= d < 9.3 or d < 8.4 and m < 6.9
        elif t.part.startswith('head.'):
            w = hand_half(t.lz)
            if t.face in ('left', 'right'):
                return 'clear' if w < {'head.1': 2.6, 'head.2': 6.4, 'head.3': 3.6, 'head.4': 1.2}[t.part] else G_(6.6 if t.fy == 0 else 3.8)
            if t.face in ('front', 'back'):
                return 'clear' if abs(t.lx) > w else None
            if abs(t.lx) > w:
                return 'clear'
            rim = w - abs(t.lx) < 1.1 and t.part != 'head.4' or t.part == 'head.4'
            if t.part in ('head.2', 'head.3') and not rim and abs(t.lx) < 0.6 and t.fy % 6 in (2, 3):
                rim = True                                                                 # a row of points down its middle
        elif t.part == 'shaft':
            if side:
                return G_(6.4 if t.fy == 0 else 3.6) if t.face in ('left', 'right') else None
            rim = t.fx in (0, t.fw - 1) or t.fx in (2, 3) and int(t.lz) % 8 in (3, 4)
        elif t.part.startswith('hub'):
            if side:
                return G_(7.4 if t.fy == 0 else 5.0 if t.fy < t.fh - 1 else 3.0)
            d = math.hypot(t.lx, t.lz)
            if t.part != 'hub.3':
                if d > 12.2:
                    return 'clear'
                rim = d > 11.0 or 7.0 < d < 7.9
            else:
                return G_(9.0 - (t.lx + t.lz + 8) * 0.28) if d < 5.2 else 'clear' if d > 6.4 else G_(4.0)
        if rim:
            if t.face == 'top':
                lit.putpixel((t.u, t.v), HAND_LIGHT + (255,))
            return G_(8.0 if (t.lx < 0) == (t.face == 'top') else 6.0)
        if t.face == 'top' and rim is not None:
            lit.putpixel((t.u, t.v), (96, 58, 150, 90))
        return None
    f.over(cut)
    f.save('entity/hotel_clock_hand.png')
    save(as_light(lit), 'entity/hotel_clock_hand_light.png')

# ------------------------------------------------------------------------------------------------ a cart to keep
@mob
def luggage_cart():
    f = Form.read(L_, 'Trolley')
    f.lay('.*', GILT.but(round=0.7)); f.lay('root$', GILT.but(round=0.25, contrast=1.0)); f.lay(r'root\.1', PLUM_.but(round=0.1))
    f.lay([r'wheel\d$'], LACQUER.but(lift=0.05)); f.lay([r'wheel\d\.1'], GILT)
    f.lay('load0', HIDE_); f.lay('load1', MOSSY); f.lay('load2', WINEHIDE); f.lay('load3', Stuff(('7c4c58', 'ac7a84', 'd4a8ac', 'eed0cc', 'fcebe4'), n=14, round=0.5, grain=(2.0, 0.03), rise=0.05, shade=0.3))
    f.lay([r'load0\.1', r'load1\.1', r'load2\.1'], LACQUER.but(lift=0.10)); f.lay(r'load3\.1', Stuff(('562a3a', '844a60', 'b07288', 'd4a0ac'), n=12, round=0.5, grain=None, rise=0.05, shade=0.3))
    f.paint()
    for n, y in (('load0', 3), ('load1', 2), ('load2', 2)):
        seam(f, n, y); corners(f, n)
    label(f, 'load0', 'front', 2, 5, ['CCCC', 'CRRC', 'CCCC'], {'C': C_, 'R': R_}); label(f, 'load1', 'left', 2, 3, ['BBB', 'BYB'], {'B': tone(DYE['blue'], 5), 'Y': Y_})
    def finish(t):
        side = t.face not in ('top', 'bottom')
        if t.part == 'root.1':
            if t.face == 'top':                                                            # a carpet with a border and a diamond in every field
                e = min(t.fx, t.fw - 1 - t.fx, t.fy, t.fh - 1 - t.fy)
                if e == 1:
                    return G_(6.4)
                if e > 2 and (abs(t.fx - 6.5) + abs((t.fy - 3) % 8 - 3.5)) < 2.2:
                    return tone(DYE['red'], 7.6)
            elif side:
                return G_(6.5 if t.fx % 2 else 3.5)
        if t.part == 'root' and side:                                                      # the deck: a bumper of dark wood between two lines of brass
            return tone(WOOD['mahogany'], 4.2 - (t.fx % 5) * 0.2) if t.fy == 1 else G_(7.6)
        if t.part.startswith('wheel') and not t.part.endswith('.1') and t.face in ('left', 'right'):
            d = math.hypot(t.lz, t.ly)
            if d < 2.1:
                return G_(6.8 - d) if (abs(t.lz) < 0.6 or abs(t.ly) < 0.6 or d < 1.2) else (18, 12, 18, 255)
        if t.part == 'load3' and side and t.fx % 2:
            return tone(DYE['pink'], 5.5 - t.fy * 0.3)
        if t.part == 'load3.1' and t.face == 'top' and abs(t.fx - 3) < 1:
            return tone(DYE['pink'], 8.5)
        if t.part == 'ball.1' and side:
            return 0.10 if t.fx == 0 else None
        return None
    f.over(finish)
    f.save('entity/hotel_luggage_cart.png')

# ------------------------------------------------------------------------------------------------ the rest of the livery
@mob
def livery_lower():
    f = Form.read('hotel/client/HotelWorn.java', 'Trousers')
    f.lay('.*', TROUSER.but(round=0.5, lift=0.03, grain=(2.6, 0.03))); f.lay('body', LACQUER.but(lift=0.05)); f.paint()
    def trousers(t):
        side = t.face not in ('top', 'bottom')
        if not side:
            return 'clear'
        outer = 'right' if t.part.startswith('right') else 'left'
        if t.part.startswith(('right_leg', 'left_leg')):
            if t.face == outer and t.fx in (1, 2):
                return G_(7.6 - t.fy * 0.18 if t.fx == 1 else 5.6 - t.fy * 0.15)            # the stripe
            if t.part.endswith('.1'):
                return G_(6.6 - (t.fx % 3) * 0.4) if t.fy == 1 else 0.04                   # what is turned up at the foot is piped
            if t.face in ('front', 'back') and t.fx == 1:
                return 0.10                                                                # the crease
            if t.face in ('front', 'back') and t.fx == 2:
                return -0.05
        if t.part == 'body':
            if t.fy == 0:
                return G_(6.8 - (t.fx % 4) * 0.4)
            if t.face == 'front' and t.fx in (3, 4) and t.fy < 3:
                return G_(8.4 if (t.fx, t.fy) == (3, 1) else 6.4)
        return None
    f.over(trousers)
    f.save('entity/hotel_livery_trousers.png')
    f = Form.read('hotel/client/HotelWorn.java', 'Shoes')
    f.lay('.*', PATENT.but(lift=-0.06)); f.lay([r'right_leg\.2', r'left_leg\.2'], KID.but(lift=0.10)); f.paint()
    def shoes(t):
        side = t.face not in ('top', 'bottom')
        outer = 'right' if t.part.startswith('right') else 'left'
        if t.part.endswith('.2'):                                                          # the spats
            if not side:
                return 'clear'
            if t.face == outer and t.fx == 1:
                return (28, 26, 38, 255) if t.fy in (0, 2) else None
            return -0.14 if t.fy == t.fh - 1 and t.face != 'front' else -0.08 if t.face == 'front' and t.fx in (1, 2) and t.fy == 2 else None
        if t.part.endswith('.1'):
            if t.face == 'top':
                return (206, 212, 238, 255) if (t.fx, t.fy) in ((1, 1), (1, 0)) else (120, 124, 160, 255) if (t.fx, t.fy) == (2, 1) else None
            return 'clear' if t.face == 'bottom' else None
        if side:
            return (74, 40, 22, 255) if t.fx % 5 else (54, 28, 14, 255)                    # a welt
        if t.face == 'bottom':
            return (40, 22, 14, 255) if t.fy < 4 else (24, 14, 12, 255)
        return None
    f.over(shoes)
    f.save('entity/hotel_livery_shoes.png')

# ------------------------------------------------------------------------------------------------ what lies, hangs and flies
NAVY_ = WOOD['navy']

@mob
def service_door():
    """The frame of a door that has no wall: half of the sheet for the posts, half for the lintel, a pixel for a pixel. And the passage one looks into."""
    img = Image.new('RGBA', (32, 34), (0, 0, 0, 0))
    for y in range(34):
        for x in range(16):
            t = 5.0 + grain_at(x + 3, y, 811, 'y', 9, 0.6) + (2.2 if x == 0 else 0.8 if x == 1 else -1.2 if x == 5 else 0.0) + (-1.4 if y in (30, 33) else 1.0 if y == 31 else 0.0)
            img.putpixel((x, y), tone(NAVY_, max(0.0, min(10.0, round(t * 2) / 2))))
            t = 5.4 + grain_at(x, y + 5, 813, 'x', 9, 0.6) + (2.0 if y == 0 else -1.6 if y == 1 else -0.4)
            img.putpixel((16 + x, y), tone(NAVY_, max(0.0, min(10.0, round(t * 2) / 2))))
    save(img, 'entity/hotel_service_frame.png')
    w, h = 32, 64
    img = Image.new('RGBA', (w, h), (0, 0, 0, 255))
    cx, cy = 16.5, 27.0                                                                    # where the lines of the passage run to
    tile, floor = tones('0a100e', '141e1a', '22302a', '34463c', '4c6254', '6c8472', n=11), tones('0c0a0a', '1a1514', '2c2420', '42362c', '5c4c3c', n=11)
    for y in range(h):
        for x in range(w):
            dx, dy = (x + 0.5 - cx) / 16.0, (y + 0.5 - cy) / 37.0
            wall, ground = abs(dx), dy if dy > 0 else -dy * 1.42
            k = max(wall, ground, 0.115)                                                   # how near it is: 1 at the threshold, 0.115 at the far end
            far = 1.0 / k
            lamp = math.exp(-((far - 3.0) / 1.5) ** 2) * 3.4 + math.exp(-((far - 7.2) / 1.3) ** 2) * 2.4
            if k <= 0.115:                                                                 # a lift at the end, its grille lit from within
                c = (255, 214, 132, 255) if (x + 0) % 2 == 0 and abs(dx) < 0.09 else (120, 74, 30, 255)
            elif wall >= ground:
                v = dy * far
                t = 2.4 + lamp - (0.9 if int(far * 2.6) % 2 == int(v * 7 + 40) % 2 else 0.0) * 0.5 - (1.6 if abs(v - 0.28) < 0.05 else 0.0)
                c = tone(tile, max(0.0, min(10.0, t)))
            elif dy > 0:
                t = 2.2 + lamp * 0.9 - (0.8 if (int(dx * far * 3 + 30) + int(far * 2.2)) % 2 else 0.0)
                c = tone(floor, max(0.0, min(10.0, t)))
            else:                                                                          # three pipes under the ceiling
                u = dx * far
                pipe = min(abs(u + 0.55), abs(u + 0.12), abs(u - 0.40))
                if pipe < 0.14:
                    t = 6.6 - pipe * 22 + lamp * 0.8 - (2.0 if int(far * 1.7) % 3 == 0 and (far * 1.7) % 1 < 0.35 else 0.0)
                    c = tone(tones('1c0c06', '3c1c0e', '6a3418', '9c5428', 'cc8450', 'f0bc8c', n=11) if abs(u - 0.40) >= 0.14 else STEEL, max(0.0, min(10.0, t - 1.2)))
                else:
                    c = tone(tile, max(0.0, 1.2 + lamp * 0.5))
            img.putpixel((x, y), c)
    for y, x, r in ((13, 16, 3), (21, 16, 1)):                                             # two lamps in cages
        for j in range(-r, r + 1):
            for i in range(-r, r + 1):
                if i * i + j * j <= r * r + 1:
                    img.putpixel((x + i, y + j), (255, 244, 206, 255) if i * i + j * j <= max(1, r * r - 3) else (232, 170, 84, 255))
        for j in range(-r, r + 1):
            img.putpixel((x, y + j), (120, 74, 30, 255) if r > 1 else img.getpixel((x, y + j)))
        if r > 1:
            for i in (-r, r):
                img.putpixel((x + i, y - 1), (70, 48, 36, 255)); img.putpixel((x + i, y + 1), (70, 48, 36, 255))
    save(img, 'entity/hotel_service_passage.png')

FEAR_SIGNS = ['''
....xxx...
....xxx...
.xx..x....
x..xxxx.x.
...xxx.xx.
...xx.....
..xxxx....
.xx..xx...
x.....xx..
........x.
rr.r..r...
''', '''
.xxxxxxxx.
xxxxxxxxxx
xxxxxxxxxx
xxxxxxxxxx
x...xx...x
x.r.xx.r.x
x...xx...x
xxxxxxxxxx
xxxxxxxxxx
xxxxxxxxxx
.xxxxxxxx.
''', '''
xxxxxxxx..
x.....xx..
x....xxx..
x...xxxx..
x...xxxx..
x...xrxx..
x...xxxx..
x...xxxx..
x...xxxx..
x....xxx..
xxxxxxxxxx
''', '''
.....x..x.
...x..xx..
..x...x...
...xxxxx..
.....xx.x.
..xxxx...x
.x..x.....
x..x......
..........
.r..r..r..
..r..r..r.
''', '''
....xx...r
...xxxx.rr
..xxxx.rr.
..xxx.rr..
..xx.rr...
.xx.rr.xx.
xx.rr.xxxx
..rr......
.rr.xx....
rr..xx....
r.........
''', '''
...xxxx...
.xx....xx.
.x...r..x.
x....r...x
x....r...x
x....rrr.x
x........x
.x......x.
.xx....xx.
...xxxx...
..x....x..
''', '''
.xx....rr.
xxxx..rrrr
xxxx..rrrr
.xx....rr.
xxxx..rrrr
xxxxxrrrrr
xxxxxrrrrr
xxxx..rrrr
.xx....rr.
.xx....rr.
.xx....rr.
''', '''
...xxx....
...xxx....
...xxx....
...xxxx...
...xxxxxx.
...xxxxxxx
rr..rr..rr
..rr..rr..
rr..rr..rr
..rr..rr..
..........
''', '''
....xx....
...xxxx...
..xxxxxx..
.xxxxxxxx.
xxxxxxxxxx
.x......x.
.x.rr.xxx.
.x.rr.x.x.
.x....x.x.
.x....x.x.
.xxxxxxxx.
''']

@mob
def fear_plates():
    """A sign to a fear, as it hangs on the handle of the door behind which it is: 16 by 24, half a pixel to a texel."""
    img = Image.new('RGBA', (80, 48), (0, 0, 0, 0))
    for n, art_ in enumerate(FEAR_SIGNS):
        x0, y0 = n % 5 * 16, n // 5 * 24
        for y in range(3, 24):
            for x in range(16):
                corner = (x in (0, 15)) + (y in (3, 23))
                if corner == 2:
                    continue
                e = min(x, 15 - x, y - 3, 23 - y)
                c = tone(DYE['purple'], 2.4 if (x + y) > 24 else 3.6) if e == 0 else tone(PAPER, 9.0 - (x + y) * 0.06 + (nz(x + n * 16, y, 821, 7, 7) - 0.5) * 0.9) if e > 1 else tone(BRASS, 7.4 if x + y < 20 else 5.0)
                img.putpixel((x0 + x, y0 + y), c)
        for y in range(0, 7):                                                              # the cord, and the eye it goes through
            for x in (6, 9):
                if 0 < y < 4:
                    img.putpixel((x0 + x, y0 + y), tone(DYE['red'], 6.0 if x == 6 else 4.0))
        img.putpixel((x0 + 7, y0), tone(DYE['red'], 7.0)); img.putpixel((x0 + 8, y0), tone(DYE['red'], 5.0))
        for x in (6, 7, 8, 9):
            img.putpixel((x0 + x, y0 + 4), tone(BRASS, 5.0)); img.putpixel((x0 + x, y0 + 5), tone(PAPER, 4.5))
        rows(img, x0 + 3, y0 + 9, art_, {'x': (DYE['black'], 2.5), 'r': (DYE['red'], 5.0)})
    save(img, 'entity/hotel_fear_plates.png')

def big_digits(img, cx, cy, s, c, size=1, shade_=None):
    """A number out of the brass digits of the house, round about a point."""
    g = [DIGIT_[d].split('\n') for d in s]
    w = sum(5 * size + size for _ in g) - size
    x, cy = int(math.floor(cx - w / 2.0 + 0.5)), int(math.floor(cy + 0.5))
    for art_ in g:
        for j, row in enumerate(art_):
            for i, ch in enumerate(row):
                if ch != 'x':
                    continue
                for a in range(size):
                    for b in range(size):
                        px_, py_ = x + i * size + a, cy - 4 * size + j * size + b
                        if 0 <= px_ < img.width and 0 <= py_ < img.height:
                            img.putpixel((px_, py_), c(px_, py_) if callable(c) else c)
        x += 6 * size

@mob
def great_dial():
    """The dial of the great clock: a ring of enamel with thirteen numbers on it, and in the middle of it the night. A pixel to a sixteenth of a block; thirteen is at the upper edge."""
    n = 208
    img = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    m = (n - 1) / 2.0
    for y in range(n):
        for x in range(n):
            dx, dy = x - m, y - m
            d, a = math.hypot(dx, dy), math.atan2(dx, -dy) / (2 * math.pi) % 1.0
            if d > 103.6:
                continue
            lit = (-dx - dy) / max(1.0, d * 1.42)                                         # 1 towards the light, -1 away from it
            if d > 97:                                                                     # the rim, turned like a rope
                k = abs((d - 100.3) / 3.4)
                c = tone(BRASS, 6.6 + lit * 2.0 - k * 2.6 + (0.9 if (a * 156 + d * 0.35) % 1.0 < 0.5 else -0.6))
            elif d > 95:
                c = tone(BRASS, 2.0)
            elif d > 56:                                                                   # enamel
                t = 9.3 - lit * 0.25 - (0.8 if d > 92 or d < 59 else 0.0) + (nz(x, y, 831, 23, 19, n, n) - 0.5) * 0.8
                c = tone(PAPER, t)
                s = a * 65 % 1.0
                off = min(s, 1 - s) * d * 2 * math.pi / 65
                hour = round(a * 65) % 5 == 0
                if 86 < d < 92 and off < (1.5 if hour else 0.6):
                    c = tone(DYE['red'], 4.5) if hour else (62, 48, 52, 255)
                if 85 <= d < 86 or 92 <= d < 93:
                    c = (78, 60, 60, 255)
            elif d > 52:
                k = abs(d - 54) / 2.0
                c = tone(BRASS, 7.8 + lit * 1.6 - k * 2.6)
            else:                                                                          # the night: stars on circles that all turn about one point
                t = 2.2 + (1 - d / 52.0) * 2.2 + (nz(x, y, 833, 31, 27, n, n) - 0.5) * 1.4
                c = tone(DYE['purple'], t) if (nz(x, y, 835, 41, 37, n, n)) > 0.52 else tone(DYE['blue'], t - 0.4)
                for r in (18, 31, 44):
                    if abs(d - r) < 0.5 and int(a * r * 6.283 / 3) % 2 == 0:
                        c = blend(c, tone(BRASS, 7.0), 0.55)
            img.putpixel((x, y), c)
    for k in range(13):
        a = k / 13.0 * 2 * math.pi
        r = 71.5 - 1.5 * abs(math.sin(a)) * (k > 9)
        cx, cy = m + 0.5 + math.sin(a) * r, m + 0.5 - math.cos(a) * r
        big_digits(img, cx, cy, str(k or 13), tone(DYE['red'], 4.0) if k == 0 else (34, 26, 40, 255), 2)
    for k in range(60):                                                                    # stars, the greater with a cross of light
        r, a = 10 + 38 * math.sqrt(_hash(k, 1, 837)), _hash(k, 2, 837) * 2 * math.pi
        x, y, big = int(m + math.cos(a) * r), int(m + math.sin(a) * r), _hash(k, 3, 837) > 0.78
        img.putpixel((x, y), (255, 250, 226, 255))
        if big:
            for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                img.putpixel((x + i, y + j), (206, 186, 240, 255))
            for i, j in ((2, 0), (-2, 0), (0, 2), (0, -2)):
                img.putpixel((x + i, y + j), blend(img.getpixel((x + i, y + j)), (206, 186, 240, 255), 0.45))
    for y in range(n):                                                                     # a moon in the night, over the five
        for x in range(n):
            d, q = math.hypot(x - m + 27, y - m - 24), math.hypot(x - m + 22, y - m - 20.5)
            if d < 10.2 and q > 8.6:
                img.putpixel((x, y), tone(PAPER, 9.6 - (x + y - 2 * m + 12) * 0.10) if d < 9.3 else tone(BRASS, 6.6))
    save(img, 'entity/hotel_great_dial.png')
    # its hands: 32 by 112 each, the point they turn about so far from the lower edge as the drawer says
    img = Image.new('RGBA', (64, 112), (0, 0, 0, 0))
    def hand(x0, high, half):
        """high: how many blocks the picture is tall; half: its half width at a height above the pin, in blocks."""
        per, wide = 112 / high, 32 / 1.8
        def inside(x, y):
            up, off = (111.5 - y) / per - 0.9, (x - 15.5) / wide
            w = half(up)
            return w is not None and (w[0] < abs(off) < w[1] if isinstance(w, tuple) else abs(off) < w)
        for y in range(112):
            for x in range(32):
                if inside(x, y):
                    edge = not all(inside(x + i, y + j) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                    img.putpixel((x0 + x, y), (30, 14, 20, 255) if edge else tone(BRASS, 8.8 if x < 15 else 5.6 if x > 16 else 7.2))
    def leaf(foot, top, w):
        return lambda u: w * math.sin(max(0.0, min(1.0, (u - foot) / (top - foot))) ** 0.75 * math.pi) if foot < u < top else 0.0
    def hour(u):
        if abs(u) < 0.42:
            return math.sqrt(0.42 ** 2 - u * u)
        if 2.05 < u < 3.35:                                                                # a ring in it
            r = math.sqrt(max(0.0, 0.65 ** 2 - (u - 2.7) ** 2)); q = 0.40 ** 2 - (u - 2.7) ** 2
            return (math.sqrt(q), r) if q > 0 else r
        if 3.2 < u < 4.55:
            return max(0.03, leaf(3.2, 4.55, 0.42)(u))
        return 0.13 if -0.75 < u < 3.3 else None
    def minute(u):
        if abs(u) < 0.36:
            return math.sqrt(0.36 ** 2 - u * u)
        if 3.4 < u < 4.5:
            r = math.sqrt(max(0.0, 0.55 ** 2 - (u - 3.95) ** 2)); q = 0.33 ** 2 - (u - 3.95) ** 2
            return (math.sqrt(q), r) if q > 0 else r
        if 4.4 < u < 5.95:
            return max(0.03, leaf(4.4, 5.95, 0.30)(u))
        return 0.10 if -0.80 < u < 4.5 else None
    hand(0, 5.5, hour); hand(32, 6.9, minute)
    save(img, 'entity/hotel_great_hands.png')

@mob
def ghost_dial():
    """The dial that goes by when time is put back: nothing but light. And its two hands."""
    n = 128
    img = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    m = (n - 1) / 2.0
    def lay(x, y, v):
        v = max(0.0, min(1.0, v))
        if v > 0.02:
            c = (255, 244, 255) if v > 0.9 else (226, 190, 255) if v > 0.6 else (176, 128, 236)
            img.putpixel((x, y), tuple(int(k * v) for k in c) + (255,))
    for y in range(n):
        for x in range(n):
            dx, dy = x - m, y - m
            d, a = math.hypot(dx, dy), math.atan2(dx, -dy) / (2 * math.pi) % 1.0
            v = 0.0
            for r, w, s in ((61.5, 1.2, 1.0), (57.0, 0.7, 0.55), (37.0, 0.8, 0.7), (15.0, 0.8, 0.8)):
                v = max(v, s * (1.0 if abs(d - r) < w else 0.35 if abs(d - r) < w + 1.0 else 0.0))
            s = a * 65 % 1.0; off = min(s, 1 - s) * d * 2 * math.pi / 65; hour = round(a * 65) % 5 == 0
            if 53 < d < 57 and off < 0.55:
                v = max(v, 0.9 if hour else 0.5)
            s = a * 26 % 1.0; off = min(s, 1 - s) * d * 2 * math.pi / 26
            if 15 < d < 37 and off < 0.6 and round(a * 26) % 2 == 0:                       # rays between the inner rings
                v = max(v, 0.62 - (d - 15) * 0.018)
            if 15.8 < d < 18.6 and a * 26 % 1.0 < 0.5:                                     # and a wheel with thirteen teeth twice over
                v = max(v, 0.8)
            if d < 60:
                v = max(v, 0.05)
            lay(x, y, v)
    for k in range(13):
        a = k / 13.0 * 2 * math.pi
        big_digits(img, m + 0.5 + math.sin(a) * 45.5, m + 0.5 - math.cos(a) * 45.5, str(k or 13), (246, 224, 255, 255), 1)
    save(img, 'entity/hotel_ghost_dial.png')
    img = Image.new('RGBA', (64, 128), (0, 0, 0, 0))
    def beam(x0, high, ring, w):
        for y in range(128 - high, 128):
            for x in range(32):
                up, off = 127.5 - y, abs(x - 15.5)
                v = 0.0
                d = math.hypot(off, up - ring)
                if abs(d - 7.0) < 1.1:
                    v = 1.0
                if d >= 6.0:
                    k = up / high
                    half = w * (1.0 - k) + 0.8 if up < ring else (0.8 + 4.2 * math.sin(min(1.0, (up - ring - 6) / (high - ring - 6)) ** 0.7 * math.pi) if up > ring + 6 else 1.0)
                    if off < half:
                        v = max(v, 1.0 if off > half - 1.2 else 0.62)
                    elif off < half + 1.0:
                        v = max(v, 0.3)
                if v:
                    c = (255, 240, 255) if v > 0.9 else (214, 172, 255)
                    img.putpixel((x0 + x, y), tuple(int(q * v) for q in c) + (255,))
    beam(0, 116, 70, 2.6); beam(32, 126, 84, 2.0)
    save(img, 'entity/hotel_ghost_hands.png')

@mob
def bill():
    """What he presents: a sheet with sums on it, a double line and a number under it, and one corner turned down."""
    img = Image.new('RGBA', (20, 28), (0, 0, 0, 0))
    for y in range(28):
        for x in range(20):
            if x + (27 - y) > 41:
                continue
            c = tone(PAPER, 9.4 - (x + y) * 0.05 + (nz(x, y, 841, 7, 5, 20, 28) - 0.5) * 0.6)
            if x in (0, 19) or y in (0, 27):
                c = tone(PAPER, 5.6)
            img.putpixel((x, y), c)
    for k in range(4):                                                                     # one corner of it is turned down
        for x in range(16 + k + 1, 20):
            img.putpixel((x, k), (0, 0, 0, 0))
        img.putpixel((16 + k, k), tone(PAPER, 5.0))
        for x in range(16, 16 + k):
            img.putpixel((x, k), tone(PAPER, 6.8))
    ink, red = (52, 40, 58, 255), tone(DYE['red'], 5.0)
    for y, a, b in ((3, 3, 12), (4, 5, 10)):                                               # his name over it
        for x in range(a, b):
            img.putpixel((x, y), red)
    for k, y in enumerate(range(7, 15, 2)):
        for x in range(2, 2 + 6 + (k * 5) % 4):
            if x != 5 + k % 2:
                img.putpixel((x, y), ink)
        for x in range(14 + (k % 2), 18):
            img.putpixel((x, y), ink)
    for x in range(8, 18):
        img.putpixel((x, 15), ink); img.putpixel((x, 17), ink)
    big_digits(img, 13, 22, '13', red, 1)
    save(img, 'entity/hotel_bill.png')
