"""Those of the floors above the sixtieth number: the manager, his bills, the great hand, the luggage cart, the service door. hotel_mobs.py runs this file after hotel_mobs2.py.
Painted as one body each on the models of hotel/client/LateModels.java."""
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
        g.save(f'entity/hotel_manager_{name}.png')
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
