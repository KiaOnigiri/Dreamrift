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


@skin
def giants():
    """The largest of them, whose bodies are of a hundred thousand texels and more."""
    import deep2_giants
    deep2_giants.every()
