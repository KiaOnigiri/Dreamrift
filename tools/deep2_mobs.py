# Those who live in the fourth and the fifth layer, painted as the others are. Run from deep_mobs.py, whose helpers and materials it has.
CARAPACE = Stuff(('0d141e', '182430', '273745', '3b4f5d', '566b76', '7b8c90', 'a9b3ac', 'd2d6c8'), n=13, round=0.45, contrast=1.05, grain=(4.0, 0.06), rise=0.16, shade=0.34, lift=0.0, rim=0.05)
CHITIN = CARAPACE.but(round=0.6, rise=0.05, lift=-0.02)
PALE_UNDER = Stuff(('3f3238', '62504f', '8a716a', 'b0958a', 'd0b8a8', 'ead8c6'), n=9, round=0.4, contrast=0.8, grain=(3.0, 0.05), rise=0.0, shade=0.30)
BARNACLE = Stuff(('6e6a72', '97939a', 'bdb9b8', 'dcd8d0', 'f4f0e6'), n=8, round=0.5, contrast=0.9, grain=(2.0, 0.06), rise=0.0, shade=0.24)
ANCHOR_ = Stuff(('12141a', '1f232b', '30363f', '444c56', '5c656e', '7c868c', 'a3abac'), n=11, round=0.45, contrast=0.95, grain=(3.0, 0.07), rise=0.04, shade=0.28, rim=0.05)
OAK_ = Stuff(('241b18', '3a2c25', '554235', '735c49', '937a62', 'b39a80'), n=9, round=0.35, contrast=0.8, grain=(2.4, 0.09), rise=0.04, shade=0.28)
RUST_ = tones('3a1d17', '552a1f', '74402b', '925a3a', 'ae7850', n=7)


def rusted(f, names, seed=3, least=0.60, low=None):
    """Rust that has begun in the corners of the iron and run down from there."""
    def r(t):
        p = np.array([[t.x, t.y * 0.6, t.z]])
        n = float(noise3(p, 3.4, seed)[0]) * 0.75 + float(noise3(p, 1.5, seed + 5)[0]) * 0.25
        if n > least:
            k = 2 + (n - least) * 9 + (1.0 if t.ny < -0.5 else -0.8 if t.ny > 0.5 else 0.0) + (-0.6 if t.fy == t.fh - 1 else 0.0)
            return RUST_[max(0, min(6, int(k + 0.5)))]
    f.over(r, names)


@skin
def anchorman():
    """A crab as old as the harbour: its shell the colour of wet slate, barnacles on it, pale below; the iron on its back rusty; and under the lid everything it has pinched out of people, which shines."""
    f = Form.read(J % 'Anchorman')
    glow = Skin(f.w, f.h); glow.boxes = f.boxes
    f.lay(['body$', 'lid', 'lip', 'brow'], CARAPACE)
    f.lay(['leg', 'big', 'small'], CHITIN)
    f.lay(['belly', 'face', 'chap'], PALE_UNDER)
    f.lay('eye', CHITIN); f.lay('ball', Stuff(('6e4f22', 'a07a38', 'c8a45a', 'e4cd90', 'f6ecca'), n=8, round=0.9, contrast=0.9, lift=0.04, grain=None, rise=0.0, shade=0.0))
    f.lay('barnacle', BARNACLE)
    f.lay('hoard', Stuff(('2a1420', '4a2430', '743c3c', 'a05c48'), n=6, round=0.1, contrast=0.6, grain=(2.0, 0.10), rise=0.0, shade=0.1))
    f.lay(['anchor$', 'band', 'ring', 'crown', 'fluke', 'palm'], ANCHOR_); f.lay('stock', OAK_)
    f.paint()
    slate, edge = CARAPACE.ramp, BARNACLE.ramp

    def shell(t):
        # plates that have grown one over another: a furrow each side of the middle, ridges round the rim, worn pale along the edges
        ax = abs(t.x)
        if t.face == 'top':
            r = math.hypot(t.x / 1.25, (t.z - 1.0))
            ring_ = math.sin(r * 1.25 + 0.6)
            if abs(ax - (4.2 + 0.18 * abs(t.z + 2))) < 0.55 and t.part in ('lid', 'lid.1', 'body'):
                return -0.13
            if ring_ > 0.90:
                return 0.07
            if ring_ < -0.92:
                return -0.06
        elif t.face in ('front', 'left', 'right', 'back'):
            if t.fy == t.fh - 1 and t.part in ('lid', 'lip', 'body'):
                return -0.10
            if t.part == 'lip' and t.face == 'front' and t.fx % 5 == 2 and t.fy < 2:
                return 0.13                                                   # teeth along the edge of the shell
            if t.part == 'lid' and t.fy == 1 and (t.fx // 3) % 2 == 0:
                return 0.05
        return None
    f.over(shell, ['body', 'lid', 'lid.1', 'lip', 'brow'])

    def weed(t):
        # a rag of weed that has caught on the shell and hangs over its edge on one side
        if t.part == 'lid' and t.x > 3 and t.face in ('right', 'left', 'front') and _hash(t.fx, 7, 3) > 0.55 and t.fy < 2 + int(_hash(t.fx, 9, 3) * 3):
            return ((30, 78, 74, 255), (44, 108, 92, 255), (70, 140, 108, 255))[(t.fx + t.fy) % 3]
        if t.part == 'lid' and t.face == 'top' and t.x > 5 and t.z < -2 and _hash(t.fx // 2, t.fy // 2, 4) > 0.62:
            return (40, 98, 86, 255) if (t.fx + t.fy) % 2 else (56, 122, 98, 255)
    f.over(weed, ['lid'])

    def mouths(t):
        # a barnacle is a small crater
        if t.face == 'top':
            cx, cz = (t.fw - 1) / 2, (t.fh - 1) / 2
            r = max(abs(t.fx - cx), abs(t.fy - cz))
            return rgb('2a2830') if r < 0.6 else 0.10 if r > 1.2 else -0.08
        return 0.06 if t.fx % 2 == 0 else -0.10
    f.over(mouths, ['barnacle_big', 'barnacle_mid', 'barnacle_low'])

    def limbs(t):
        # joints pale, tips dark and worn to the horn
        if '_shin' in t.part:
            k = t.ly
            return rgb('15181f') if k > 10.4 else (-0.16 if k > 8.6 else 0.04 if k < 0.6 else None)
        if t.part.startswith('leg') and t.face not in ('left', 'right'):
            q = abs(t.lx)
            return 0.05 if q > 8.4 else (-0.08 if 6.6 < q < 7.6 else None)
        return None
    f.over(limbs, ['leg'])

    horn = tones('8a7a66', 'b4a48a', 'd8cab0', 'f2e8d2', n=6)

    def claws(t):
        # fingers end in horn, with teeth where they meet; on the palm of the large one a pale scar
        z = t.lz
        tip = {'big_hand.1': -16, 'big_jaw': -9, 'small_hand.1': -12, 'small_jaw': -6}.get(t.part)
        if tip is not None:
            far = z - tip
            if far < 2.6:
                return horn[4 if t.face == 'top' else 2 if t.face == 'bottom' else 3]
            meets = (t.part.endswith('.1') and t.face == 'top') or (t.part.endswith('jaw') and t.face == 'bottom')
            if meets and int(z) % 2 == 0:
                return horn[4]
            if t.face in ('left', 'right') and ((t.fy == 0) if t.part.endswith('.1') else (t.fy == t.fh - 1)) and int(z) % 3 == 0:
                return horn[3]
        if t.part == 'big_hand' and t.face == 'left' and 2 <= t.fx <= 6 and t.fy == 2 + (t.fx - 2) // 2:
            return 0.22
        return None
    f.over(claws, ['big_hand', 'big_hand.1', 'big_jaw', 'small_hand', 'small_hand.1', 'small_jaw'])

    def face(t):
        if t.part == 'face' and t.face == 'front':
            return -0.18 if t.fy >= 2 and 2 < t.fx < 7 else -0.06 if t.fy == 0 else None
        if t.part.startswith('chap') and t.face in ('front', 'bottom') and t.fy == t.fh - 1:
            return horn[3]
        if t.part == 'brow' and t.face == 'front' and t.fy == 2:
            return -0.12
    f.over(face, ['face', 'chap', 'brow'])

    def eyes(t):
        # a slit that lies level, as in goats and in crabs
        if t.part.startswith('ball') and t.face in ('front', 'left', 'right'):
            if t.fy == 2 and t.fx in (1, 2) or t.face == 'front' and t.fy == 1 and t.fx in (1, 2):
                return rgb('0c0a12') if t.fy == 2 else rgb('2c1c18')
            if t.fy == 0 and t.fx == 1:
                return rgb('fffaf0')
    f.over(eyes, ['ball'])

    rusted(f, ['anchor$', 'band', 'ring', 'crown', 'fluke', 'palm'], 9, 0.60)

    def iron(t):
        if t.part == 'ring' and t.face in ('front', 'back') and 1 < t.fx < t.fw - 2 and 0 < t.fy < t.fh - 1:
            return 'clear'
        if t.part == 'stock':
            if abs(t.lx) > 9.6 or 5.0 < abs(t.lx) < 6.4:
                return ANCHOR_.ramp[7 if t.face == 'top' else 4 if t.face != 'bottom' else 2]
            return -0.10 if int(t.lx * 0.9 + 40) % 5 == 0 and t.face != 'bottom' else None
        if t.part.startswith('palm') and t.face in ('left', 'right') and (t.fx in (0, t.fw - 1) or t.fy in (0, t.fh - 1)):
            return 0.10
        if t.part == 'anchor' and t.fx in (0, t.fw - 1) and t.face in ('front', 'back'):
            return 0.06
    f.over(iron, ['ring', 'stock', 'palm', 'anchor'])

    # the hoard: pearls and sparks, each a little light of its own; warm among them, here and there a blue one
    warm = [rgb(c) for c in ('ffcf7a', 'ffe9b4', 'fff8e4', 'f6a860')]; cold = [rgb(c) for c in ('9fdcf0', 'd8f6ff')]
    def hoard(t):
        n = _hash(t.fx * 3 + t.fy * 17, t.fw, 21)
        if t.face == 'top':
            if n > 0.60:
                return (cold if n > 0.93 else warm)[int(n * 97) % (2 if n > 0.93 else 4)]
            return -0.04
        return warm[3] if n > 0.90 else None
    f.over(hoard, ['hoard'])
    f.save('entity/deep/anchorman.png')
    for name in f.names('hoard') + f.names('ball'):
        for face_ in FACES:
            x0, y0, fw, fh = f.faces(name)[face_]
            for y in range(fh):
                for x in range(fw):
                    c = f.px[x0 + x, y0 + y]
                    if not c[3]:
                        continue
                    light_ = max(c[:3])
                    if name == 'hoard' and light_ > 200:
                        glow.set(x0 + x, y0 + y, (c[0], c[1], c[2], 255))
                    elif name.startswith('ball') and light_ > 150:
                        glow.set(x0 + x, y0 + y, (int(c[0] * 0.34), int(c[1] * 0.28), int(c[2] * 0.18), 255))
    glow.save('entity/deep/anchorman_glow.png')


STEEL_ = Stuff(('28303e', '434f5f', '647280', '8a98a3', 'b4c0c8', 'dde5e8'), n=9, round=0.4, contrast=1.0, grain=(3.0, 0.03), rise=0.0, shade=0.22, lift=0.0, rim=0.06)
ASH = Stuff(('3c2a1c', '5e4430', '836246', 'a88462', 'cba985', 'e6cfae'), n=9, round=0.4, contrast=0.9, grain=(2.0, 0.06), rise=0.0, shade=0.22)


@skin
def hook():
    f = Form.read('deep/client/model/ThrownModels.java', 'Hook')
    f.lay(['stem', 'knuckle', 'eyelet', 'limb'], ANCHOR_.but(lift=0.06)); f.paint()
    rusted(f, ['stem', 'knuckle', 'limb'], 13, 0.66)
    f.over(lambda t: STEEL_.ramp[6 if t.face in ('top', 'front') else 5] if t.part.endswith('_tip') and t.lz < -1.5 else None, ['limb'])
    f.over(lambda t: 'clear' if t.face in ('top', 'bottom') and t.fx == 1 and t.fy == 1 else None, ['eyelet'])
    f.save('entity/deep/hook.png')


@skin
def harpoon():
    f = Form.read('deep/client/model/ThrownModels.java', 'Harpoon')
    f.lay('shaft', ASH); f.lay(['socket', 'eyelet'], BRASS); f.lay(['neck', 'head', 'point', 'barb'], STEEL_); f.paint()
    f.over(lambda t: -0.14 if int(t.lz + 20) % 7 == 3 and t.lz < 4 else (rgb('7a2430') if -4.0 < t.lz < -1.0 else None), ['shaft'])        # bound with red thread where one holds it
    f.save('entity/deep/harpoon.png')


@skin
def tether_drawn():
    """The thin chain once more, for what hangs between two that move; to its right the weak link, whole, bent, and about to give."""
    s = Skin(16, 16)
    links_ = tones('1a2230', '2c3848', '455464', '667684', '8c9aa6', 'b8c2ca', 'e6ecee', n=7)
    ring_ = ('453', '4.2', '5.2', '4.2', '321', '.4.', '.5.', '.3.')
    for y in range(16):
        for k, off in ((0, 0), (3, 4)):
            for x, c in enumerate(ring_[(y + off) % 8]):
                if c != '.':
                    s.px[k + x, y] = links_[int(c)]
    pal = {str(i): c for i, c in enumerate(links_)}
    pal.update({'o': rgb('f08a3a'), 'y': rgb('ffd884'), 'w': rgb('fffbe8')})
    for n, rows in enumerate(('.555544.\n5644443.\n54....33\n4433332.\n.332222.', '.55y544.\n564o443.\n54....33\n44333o2.\n.3322y2.', '.55ww44.\n56.yo43.\n54....33\n443oy.2.\n.33ww22.')):
        for y, row in enumerate(rows.split('\n')):
            for x, c in enumerate(row):
                if c != '.':
                    s.px[8 + x, n * 5 + y] = pal[c]
    s.save('entity/deep/tether.png')


# ================================================================ the Silence
HIDE_ = Stuff(('06070b', '0d0f16', '161923', '222632', '303642', '434b56', '5b646c'), n=11, round=0.5, contrast=1.05, grain=(3.6, 0.09), rise=0.10, shade=0.34, rim=0.05)
GUM = Stuff(('0c0407', '1c080d', '321016', '4c1c22', '682c30', '844444'), n=9, round=0.4, contrast=0.9, grain=(2.6, 0.08), rise=0.0, shade=0.30)
FANG = Stuff(('2c2620', '52483a', '80745e', 'aea287', 'd8cfb4', 'f4efdc'), n=9, round=0.35, contrast=0.8, grain=None, rise=0.0, shade=0.26, lift=0.04)


@skin
def angler():
    """Nothing about it is meant to be seen but the teeth: a hide as dark as the ground it lies on, thick with warts; gums like something long under water; teeth like stakes, brown where they go in and clear at the tips."""
    f = Form.read(J % 'Angler')
    f.lay(['jaw$', 'head$', 'head.', 'body', 'back', 'tail$', 'gullet'], HIDE_)
    f.lay(['jaw.1', 'palate'], GUM)
    f.lay(['stake', 'post', 'fang', 'tusk'], FANG)
    f.lay('eye', Stuff(('4a5458', '7e8c8c', 'b4c0ba', 'dfe6da'), n=6, round=0.9, contrast=0.9, grain=None, rise=0.0, shade=0.1, lift=0.05))
    f.lay('wart', HIDE_.but(lift=0.10))
    f.lay(['rod', 'reach'], HIDE_.but(lift=0.12, round=0.3)); f.lay('line', Stuff(('8a9a9c', 'c4d2d0', 'eef6f0'), n=4, round=0.0, contrast=0.4, grain=None, rise=0.0, shade=0.0))
    f.lay(['spine', 'fin', 'tail.1'], HIDE_.but(lift=0.05, round=0.1, grain=(2.0, 0.05)))
    f.paint()

    def teeth(t):
        # brown and ringed at the root, clear at the end; each a little chipped
        h = t.fh
        if t.face in ('top', 'bottom'):
            return None
        root = t.fy / max(1.0, h - 1.0)
        if t.part.startswith(('stake', 'post')):
            root = 1.0 - root
        k = 0.13 if root > 0.78 else 0.06 if root > 0.5 else -0.05 if root > 0.28 else -0.17
        if root < 0.5 and t.fy % 2 == 0:
            k -= 0.05
        return k
    f.over(teeth, ['stake', 'post', 'fang', 'tusk'])

    def hide(t):
        n = _hash(t.fx * 5 + 3, t.fy * 7 + len(t.part), 31)
        if t.part in ('head', 'head.1', 'head.2') and t.face == 'bottom':
            return moved(GUM.ramp[2], 0.0) if n < 0.8 else GUM.ramp[3]
        # warts, each with a pale head and a shadow under it, sown thicker towards the brow
        dense = 0.055 if t.part.startswith('head') else 0.035
        if n < dense:
            return 0.17
        if t.fy > 0 and _hash(t.fx * 5 + 3, (t.fy - 1) * 7 + len(t.part), 31) < dense:
            return -0.10
        if t.part == 'jaw' and t.face == 'top':
            # the rim of the lower lip, with pits along it
            edge = min(t.fx, t.fw - 1 - t.fx, t.fy if t.fy < t.fh / 2 else 99)
            return 0.12 if edge == 0 else -0.12 if edge == 1 else None
        if t.part == 'head' and t.face in ('front', 'left', 'right') and t.fy == t.fh - 1:
            return 0.14
        if t.part in ('body', 'back') and t.face in ('left', 'right') and (t.fx + t.fy // 3) % 7 == 0:
            return -0.07                                                     # skin that hangs in folds
        return None
    f.over(hide, ['jaw$', 'head$', 'head.', 'body', 'back', 'tail$'])

    def mouth(t):
        if t.part == 'gullet':
            if t.face == 'front':
                # the way down: rings of the throat, closer and darker towards the middle
                dx, dy = (t.fx - (t.fw - 1) / 2) / t.fw * 2, (t.fy - (t.fh - 1) / 2) / t.fh * 2
                r = math.hypot(dx, dy)
                return GUM.ramp[max(0, min(4, int(r * 5.2 - 0.6 + (0.6 if int(r * 9) % 2 else 0.0))))] if r > 0.25 else rgb('020103')
            return GUM.ramp[1]
        if t.part == 'palate':
            return (0.10 if t.fy % 4 == 0 else -0.05 if t.fy % 4 == 1 else None) if t.face == 'bottom' else None
        if t.part == 'jaw.1':
            return 0.08 if t.fx % 5 == 2 else None
        return None
    f.over(mouth, ['gullet', 'palate', 'jaw.1'])
    f.over(lambda t: rgb('0a0a10') if t.face in ('front', 'left', 'right') and t.fx == 1 and t.fy == 1 else None, ['eye'])
    f.over(lambda t: (0.045 if t.fx % 3 == 0 else -0.05) if t.face in ('top', 'bottom', 'left', 'right') else None, ['fin', 'tail.1'])

    def ragged(t):
        if t.part == 'tail.1' and t.face in ('left', 'right') and (t.fx == (t.fw - 1 if t.face == 'left' else 0)) and _hash(t.fy, 3, 8) < 0.5:
            return 'clear'
    f.over(ragged, ['tail.1'])
    f.over(lambda t: 0.30 if t.part == 'reach' and t.fy < 2 else 0.10 if t.fy % 5 == 0 else None, ['rod', 'reach'])
    f.save('entity/deep/angler.png')


DEEP_HIDE = Stuff(('070c14', '0e1622', '182432', '253545', '344858', '486070', '627c8a', '86a0aa'), n=13, round=0.35, contrast=1.0, grain=(6.0, 0.05), rise=0.30, shade=0.34, lift=0.04, rim=0.03)


@skin
def passing():
    """The hide of something that has been going by for a very long time: slate above and paler below, with long pleats along the throat, old scars, and down each side a row of small windows with a light in them."""
    f = Form.read(J % 'Passing')
    f.lay('', DEEP_HIDE)
    f.lay(['fin', 'vane', 'flag'], DEEP_HIDE.but(rise=0.05, round=0.15, lift=0.08))
    f.lay(['lip', 'brow', 'ridge'], DEEP_HIDE.but(lift=0.06, rise=0.1))
    f.paint()
    pale = tones('2c3c48', '4c6270', '7a929a', 'aebfc0', n=6)
    warm = [rgb(c) for c in ('4a3420', '8a6234', 'e0a85c', 'fff0c8')]
    HIGH = {'trunk': -2.0, 'waist': -1.6, 'loin': -1.4, 'stem': -1.0, 'stalk': -0.4}

    def hide(t):
        side = t.face in ('left', 'right')
        if side and t.part in HIGH:
            # the little windows, one every ten texels
            for z in (6.0, 16.0, 26.0):
                dz, dy = t.lz - z, t.ly - HIGH[t.part]
                if abs(dz) <= 1.0 and abs(dy) <= 1.0:
                    return warm[3] if abs(dz) <= 0.5 and abs(dy) <= 0.5 else warm[2]
                if abs(dz) <= 2.0 and abs(dy) <= 2.0:
                    return warm[1] if abs(dz) + abs(dy) < 3.0 else warm[0]
        if t.part in ('throat', 'head.2', 'trunk') and t.face in ('bottom', 'left', 'right') and (t.part != 'trunk' or t.face == 'bottom' or t.fy > t.fh - 7):
            # pleats that run the length of the throat
            k = t.fx if t.face == 'bottom' else t.fy
            return 0.09 if k % 3 == 0 else -0.09 if k % 3 == 1 else None
        n = float(noise3(np.array([[t.x, t.y, t.z * 0.6]]), 5.0, 17)[0])
        if side and n > 0.80:
            return 0.07
        if side and n < 0.18:
            return -0.06
        return None
    f.over(hide, ['head$', 'head.', 'trunk', 'throat', 'waist', 'loin', 'stem', 'stalk$'])

    def scars(t):
        # four long scratches over one cheek, that closed a long time ago; and on its flank the mark of a ring
        if t.part == 'head' and t.face == 'left':
            for k in range(4):
                if abs(t.fy - (4 + k * 2) - (t.fx - 8) * 0.35) < 0.5 and 8 <= t.fx <= 19:
                    return pale[3 if (t.fx + k) % 5 else 4]
        if t.part == 'waist' and t.face in ('left', 'right'):
            r = math.hypot(t.fx - 11, (t.fy - 14))
            if abs(r - 3.5) < 0.5 and (t.fx * 3 + t.fy) % 7:
                return pale[2]
        return None
    f.over(scars, ['head$', 'waist'])

    def rays(t):
        if t.face in ('top', 'bottom') and t.part.startswith(('fin', 'vane')):
            k = t.fy % 4
            return 0.05 if k == 0 else -0.045 if k == 1 else None
        if t.part.startswith('flag') and t.face in ('left', 'right'):
            far = t.fx if t.face == 'right' else t.fw - 1 - t.fx
            # rays that spread from the stalk to the edge, and an edge that has been torn often
            out = t.fx if t.face == 'left' else t.fw - 1 - t.fx
            if out > t.fw - 1 - int(_hash(t.fy // 2, 5, 2) * 3.4):
                return 'clear'
            mid = (t.fh - 1) * (0.86 if t.part == 'flag' else 0.14)
            a = (t.fy - mid) / (3.0 + out * 0.5)
            return 0.06 if abs(a * 2.0 - round(a * 2.0)) < 0.16 else -0.03 if out < 3 else None
        return None
    f.over(rays, ['fin', 'vane', 'flag'])
    f.over(lambda t: -0.20 if t.part == 'lip' and t.face in ('left', 'right', 'front') and t.fy == 1 else 0.12 if t.part == 'lip' and t.fy == 0 and t.face != 'bottom' else None, ['lip'])
    f.save('entity/deep/passing.png')


@skin
def passing_eye():
    """The eye itself, as large as a man: a calm round eye, amber going to green at the rim. Beside it the pupil; and what is seen in the pupil when it has noticed somebody, which is them, quite small, with a light behind them."""
    s = Skin(64, 32)
    amber = tones('140d08', '3a2412', '6e4a1c', 'a8782c', 'd6aa4e', 'f2d68c', n=9); moss = tones('0c1410', '1e3226', '3a5a3c', '64885a', n=6)
    for y in range(32):
        for x in range(32):
            dx, dy = x - 15.5, y - 15.5
            r = math.hypot(dx, dy)
            if r > 15.6:
                continue
            a = math.atan2(dy, dx)
            ray = 0.5 + 0.5 * math.sin(a * 19 + math.sin(a * 5) * 2.0) * (0.6 + 0.4 * math.sin(a * 7 + 1.0))
            if r > 14.4:
                c = rgb('0a0c10')
            elif r > 12.6:
                c = moss[1 + int(ray * 2.2)]
            elif r > 10.8:
                c = moss[2 + int(ray * 2.4)]
            else:
                k = 2.2 + ray * 3.4 + (1.6 if 7.4 < r < 9.4 else 0.0) - (1.2 if r < 6.0 else 0.0)
                c = amber[max(1, min(8, int(k)))]
            # it lies under a heavy lid: darker towards the top, and wet, with one light on it
            if dy < -8.0:
                c = tuple(int(v * 0.62) for v in c[:3])
            if math.hypot(dx + 6.5, dy + 6.0) < 1.8:
                c = rgb('fff6dc')
            elif math.hypot(dx - 6.0, dy - 7.0) < 1.1:
                c = tuple(min(255, int(v * 1.35)) for v in c[:3])
            s.px[x, y] = (c[0], c[1], c[2], 255)
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if r < 7.9:
                s.px[32 + x, y] = (6, 6, 10, 255) if r < 7.0 else (22, 16, 12, 230)
    who = '''
................
.......gg.......
.....gghhgg.....
....gghhhhgg....
....gghhhhgg....
.....gg##gg.....
....gg####gg....
....g######g....
....g#.##.#g....
....g#.##.#g....
....gg.##.gg....
.....g.##.g.....
.....g#..#g.....
.....g#..#g.....
.....g#..#g.....
................'''.strip('\n').split('\n')
    pal = {'g': (150, 186, 190, 120), 'h': (24, 26, 34, 255), '#': (16, 18, 26, 255)}
    for y, row in enumerate(who):
        for x, c in enumerate(row):
            if c != '.':
                s.px[48 + x, y] = pal[c]
    s.save('entity/deep/passing_eye.png')


@skin
def goldfish():
    """A kitchen stool, painted once in a colour that is hardly there any more; a bowl; and in it something that is orange, the only such thing within a hundred blocks."""
    f = Form.read(J % 'Goldfish')
    paint = Stuff(('1c2c30', '31484a', '4c6a68', '6e8f88', '97b4a6', 'c3d6c4'), n=9, round=0.35, contrast=0.85, grain=(2.6, 0.08), rise=0.05, shade=0.30)
    f.lay(['stool', 'leg', 'rung'], paint)
    f.lay('bed$', Stuff(('5a6e78', '88a0a4', 'b6cac4', 'dce8da'), n=6, round=0.1, contrast=0.7, grain=(1.2, 0.30), rise=0.0, shade=0.1)); f.lay('bed.1', Stuff(('a8b8c4', 'd4dede', 'fbfaf0'), n=5, round=0.9, contrast=0.9, grain=None, rise=0.0, shade=0.1, lift=0.1))
    f.lay('water', Stuff(('2a7e88', '4aa6a8', '7cccc0'), n=4, round=0.0, contrast=0.4, grain=None, rise=0.2, shade=0.1, alpha=84, solid=False))
    f.lay('bowl', Stuff(('9cc8cc', 'cfe8e4', 'ffffff'), n=4, round=0.0, contrast=0.2, grain=None, rise=0.0, shade=0.0, alpha=40, solid=False))
    fish = Stuff(('7a2208', 'b43e0e', 'e4661a', 'f78f2c', 'ffb950', 'ffe09a'), n=9, round=0.7, contrast=0.9, grain=None, rise=0.0, shade=0.16, lift=0.08)
    f.lay('fish', fish); f.lay('fish.1', fish.but(lift=-0.02)); f.lay('eye', Stuff(('f0ead8', 'ffffff'), n=2, grain=None)); f.lay(['tail', 'veil', 'arm'], fish.but(round=0.0, lift=0.16, alpha=226, solid=False))
    f.paint()

    def worn(t):
        # the paint is gone where one sat and where one put one's feet
        wood = tones('5c4632', '7c6246', '9c8060', n=4)
        if t.part == 'stool' and t.face == 'top':
            r = math.hypot(t.fx - 5.5, t.fy - 5.5)
            if r + _hash(t.fx, t.fy, 5) * 2.4 < 4.6:
                return wood[1 + (t.fx % 3 == 0) + (t.fy % 4 == 0)]
            return 0.10 if t.fx in (0, 11) or t.fy in (0, 11) else None
        if t.part.startswith('rung') and t.face in ('top', 'front', 'back') and 2 < t.fx < 7:
            return wood[2]
        if t.part.startswith('leg') and t.fy > t.fh - 3 and _hash(t.fx, t.fy, 6) < 0.6:
            return wood[0]
        return None
    f.over(worn, ['stool', 'rung', 'leg'])

    def glass(t):
        if t.part == 'bowl' or t.part.startswith('bowl.'):
            edge = t.fx in (0, t.fw - 1) or t.fy in (0, t.fh - 1)
            if t.part == 'bowl.2':
                return (226, 246, 242, 170) if t.face != 'bottom' and t.fy == 0 or t.face == 'top' and edge else ((190, 226, 226, 60) if t.face != 'top' else 'clear')
            if t.face in ('top',):
                return 'clear'
            if t.face in ('left', 'front', 'right', 'back'):
                if t.part == 'bowl' and t.fx == 2 and 1 <= t.fy <= 4 or t.part == 'bowl' and t.fx == 3 and t.fy == 1:
                    return (255, 255, 255, 190)
                if t.part == 'bowl' and t.fx == t.fw - 3 and t.fy == t.fh - 3:
                    return (255, 255, 255, 120)
            return (206, 238, 236, 96) if edge else (190, 230, 230, 26)
        if t.part == 'water':
            return (196, 246, 236, 150) if t.face == 'top' and (t.fx + t.fy) % 5 == 0 else None
        return None
    f.over(glass, ['bowl', 'water'])

    def scales(t):
        if t.part == 'fish':
            if t.face == 'bottom' or t.face in ('left', 'right', 'front') and t.fy == t.fh - 1:
                return rgb('fff0c8')
            if t.face in ('left', 'right') and (t.fx + t.fy) % 2 == 0:
                return 0.09
        if t.part.startswith('eye'):
            return rgb('1a1018') if t.face in ('left', 'right') else None
        if t.part.startswith(('tail', 'veil', 'arm')):
            return 0.12 if t.fy % 2 == 0 else -0.05
        return None
    f.over(scales, ['fish', 'eye', 'tail', 'veil', 'arm'])
    f.save('entity/deep/goldfish.png')


@skin
def swing():
    f = Form.read('deep/client/model/SwingModel.java')
    f.lay('board', Stuff(('2c241e', '4a3e34', '6e6052', '968772', 'beb198'), n=9, round=0.2, contrast=0.8, grain=(2.4, 0.07), rise=0.05, shade=0.26)); f.lay('iron', ANCHOR_.but(lift=0.08)); f.paint()
    # worn pale in the middle by whoever sat there; two grains of the wood run along it
    f.over(lambda t: (0.14 if math.hypot(t.lx / 1.7, t.lz) < 3.0 else -0.09 if t.fy in (2, 5) and (t.fx * 7) % 11 > 2 else None) if t.face == 'top' else (-0.06 if t.face == 'bottom' and t.fy % 3 == 0 else None), ['board'])
    f.save('entity/deep/swing.png')
