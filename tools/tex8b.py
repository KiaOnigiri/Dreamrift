"""The second pass over the blocks: the stone, wool, wood, leaves, glass and water the dream world is made of, painted again as things with
a form — lumps, planks, puffs, facets — instead of noise. Run after the older tex*.py: python3 tools/tex8b.py [names]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, mix, save
from skin import cols, _hash, _smooth, BAYER

N = 16
K = rgb('0d0a14')
GOLD = cols('7a4a1e', 'b9742a', 'e8a93a', 'ffd966', 'fff6c8')
STONE = cols('5a4e8a', '7466a4', '8f82bc', 'a89cd0', 'c2b8e2', 'dcd4f0')
MADE = {}

def block(f):
    MADE[f.__name__] = f
    return f

def shade(ramp, v, x, y, dither=True):
    t = max(0.0, min(1.0, v)) * (len(ramp) - 1)
    i = int(t)
    f = t - i
    if dither:
        if f > 0.36 + 0.28 * (BAYER[y & 3][x & 3] + 0.5) / 16.0:
            i += 1
    elif f >= 0.5:
        i += 1
    return ramp[min(i, len(ramp) - 1)]

def tile(f, w=N, h=N):
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    px = img.load()
    for y in range(h):
        for x in range(w):
            c = f(x, y)
            if c is not None:
                px[x, y] = c
    return img

def wrapnoise(x, y, seed, cell, n=N):
    """Smooth noise that repeats every n pixels."""
    g = n / cell
    fx, fy = x / cell, y / cell
    x0, y0 = math.floor(fx), math.floor(fy)
    tx, ty = fx - x0, fy - y0
    tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
    h = lambda i, j: _hash(int(i % g), int(j % g), seed)
    return (h(x0, y0) * (1 - tx) + h(x0 + 1, y0) * tx) * (1 - ty) + (h(x0, y0 + 1) * (1 - tx) + h(x0 + 1, y0 + 1) * tx) * ty

def cells(seed, count, n=N, jitter=1.0):
    """Points scattered so that the pattern they make repeats at the edges of the tile."""
    side = max(1, round(math.sqrt(count)))
    pts = []
    for j in range(side):
        for i in range(side):
            pts.append(((i + 0.5 + (_hash(i, j, seed) - 0.5) * jitter) * n / side, (j + 0.5 + (_hash(i, j, seed + 1) - 0.5) * jitter) * n / side, _hash(i, j, seed + 2)))
    return pts

def nearest(x, y, pts, n=N, squash=1.0):
    """The nearest of the points and the next nearest: (distance, index, the point as seen from here), twice."""
    best = []
    for k, (px_, py_, tone) in enumerate(pts):
        dx = (px_ - x + n / 2) % n - n / 2
        dy = ((py_ - y + n / 2) % n - n / 2) * squash
        best.append((math.hypot(dx, dy), k, dx, dy, tone))
    best.sort()
    return best[0], best[1]

def put(img, x, y, c, n=N):
    img.putpixel((x % n, y % n), c)

def tone(img, x, y, by, n=N):
    c = img.getpixel((x % n, y % n))
    t = (255, 255, 255, c[3]) if by > 0 else (8, 4, 20, c[3])
    img.putpixel((x % n, y % n), mix(c, t, abs(by)))

# Vanilla blocks are quiet: four to six shades close together, laid in clean patches by hand, no stippling. So are these.
def flat(ramp, v):
    return ramp[max(0, min(len(ramp) - 1, int(round(max(0.0, min(1.0, v)) * (len(ramp) - 1)))))]

DSTONE = cols('8478b0', '9388be', 'a297cc', 'b0a6d8', 'beb5e2')

# ------------------------------------------------------------------ dreamstone
def _dreamstone(seed, ramp=DSTONE):
    """Like the stone of the End: rounded lumps a shade apart, a darker line where two meet, a lighter one on the upper edge of each."""
    pts = cells(seed, 9, jitter=0.85)
    def f(x, y):
        a, b = nearest(x + 0.5, y + 0.5, pts)
        v = 0.5 + (a[4] - 0.5) * 0.5
        gap = b[0] - a[0]
        if gap < 0.8:
            v = 0.0 if a[3] < 0 or a[2] < 0 else 0.25           # the seam, darkest under and to the right of a lump
        elif gap < 1.7 and a[3] > 1.0:
            v += 0.25                                           # the upper edge catches the light
        return flat(ramp, v)
    return tile(f)

@block
def dreamstone():
    for k, seed in enumerate((11, 23, 37)):
        img = _dreamstone(seed)
        save(img, 'block/dreamstone%s.png' % ('' if k == 0 else '_%d' % k))
        if k == 0:
            save(img, 'block/false_floor.png')         # a false floor is not to be told from the stone
    # gnawed: the same stone, darker, with bites out of it
    dark = cols('5c5088', '6a5e96', '786ca4', '867ab0', '9488bc')
    img = _dreamstone(11, dark)
    bites = [(3, 1, 2.6), (11, 7, 3.0), (15, 14, 2.2), (5, 12, 2.0)]
    hole = cols('1c1434', '2a2048', '3a2e5e')
    for y in range(N):
        for x in range(N):
            for bx, by, r in bites:
                dx, dy = (x - bx + 8) % N - 8, (y - by + 8) % N - 8
                d = math.hypot(dx, dy)
                if d < r:
                    put(img, x, y, hole[0] if dy < 0 else hole[1] if d < r - 1 else hole[2])     # deeper under its upper lip
                elif d < r + 1 and dy > 0:
                    put(img, x, y, dark[4])                                                         # the lower lip of a bite is lit
    save(img, 'block/gnawed_dreamstone.png')

# ------------------------------------------------------------------ cloud wool
@block
def cloud_wool():
    # as wool is drawn: nearly one colour, with short curled strokes a shade darker and a shade lighter
    ramp = cols('c9d0e8', 'dadff0', 'e8ebf6', 'f3f5fb', 'ffffff')
    curl = ['.dd.', 'd..l', '..l.']
    for k, seed in enumerate((5, 17)):
        img = tile(lambda x, y: ramp[3])
        for j in range(4):
            for i in range(4):
                ox = i * 4 + (2 if j % 2 else 0) + int(_hash(i, j, seed) * 2)
                oy = j * 4 + int(_hash(i, j, seed + 1) * 2)
                flip = _hash(i, j, seed + 2) < 0.5
                for yy, row in enumerate(curl):
                    row = row[::-1] if flip else row
                    for xx, ch in enumerate(row):
                        if ch == 'd':
                            put(img, ox + xx, oy + yy, ramp[1] if _hash(i, j, seed + 3) < 0.35 else ramp[2])
                        elif ch == 'l':
                            put(img, ox + xx, oy + yy, ramp[4])
        save(img, 'block/cloud_wool%s.png' % ('' if k == 0 else '_%d' % k))

# ------------------------------------------------------------------ sleep wood
WOOD = cols('7f72ac', '9184ba', 'a195c8', 'b0a5d4', 'bfb5de')
BARK = cols('4a4072', '5a5084', '6c6296', '7e74a6', '9086b4')

@block
def sleep_wood():
    # planks as planks are drawn: four boards, a dark line under each, the joints staggered, a few streaks of grain
    def planks(x, y):
        board = y // 4
        joint = (3, 11, 7, 15)[board]
        if y % 4 == 3:
            return WOOD[0]
        if x == joint:
            return WOOD[1]
        v = 3 if y % 4 == 0 else 2
        g = _hash((x + board * 5) // 3, y, 7)
        if g < 0.16:
            v -= 1
        elif g > 0.86:
            v += 1
        if x == (joint + 1) % N:
            v += 1
        return WOOD[max(1, min(4, v))]
    save(tile(planks), 'block/sleep_planks.png')
    # bark as bark is drawn: upright streaks, each a few pixels long before it breaks
    def bark(x, y):
        col = _hash(x, 0, 31)
        base = 1 if col < 0.3 else 3 if col > 0.72 else 2
        start = int(_hash(x, 1, 31) * 7)
        seg = (y + start) // (4 + int(_hash(x, 2, 31) * 4))
        if _hash(x, seg, 33) < 0.28:
            base -= 1
        elif _hash(x, seg, 35) > 0.8:
            base += 1
        if (y + start) % (4 + int(_hash(x, 2, 31) * 4)) == 0 and col < 0.5:
            base = 0
        return BARK[max(0, min(4, base))]
    img = tile(bark)
    for (x, y) in ((5, 4), (12, 11)):
        put(img, x, y, GOLD[3]); put(img, x, y + 1, GOLD[2])              # a bead of resin
    save(img, 'block/sleep_log.png')
    def top(x, y):
        e = min(x, y, N - 1 - x, N - 1 - y)
        if e == 0:
            return BARK[1] if (x + y) % 3 else BARK[2]
        ring = max(abs(x - 7.5), abs(y - 7.5))
        ring = (ring * 0.6 + math.hypot(x - 7.5, y - 7.5) * 0.4)
        k = int(ring + 0.5)
        if k <= 1:
            return WOOD[1]
        return WOOD[2] if k % 2 == 0 else WOOD[4] if k == 3 else WOOD[3]
    img = tile(top)
    for (x, y) in ((7, 7), (8, 8)):
        put(img, x, y, GOLD[2])                                             # the heart of it is gold
    put(img, 8, 7, GOLD[3]); put(img, 7, 8, GOLD[3])
    save(img, 'block/sleep_log_top.png')
    # leaves as leaves are drawn: clumps of four shades with holes clean through
    leaf = cols('3c2c7c', '503c98', '6650b4', '7e68cc', '9a86e0')
    def leaves(x, y):
        n = wrapnoise(x, y, 53, 4) * 0.6 + _hash(x, y, 55) * 0.4
        if n < 0.30:
            return (0, 0, 0, 0)
        d = wrapnoise(x + 1, y + 1, 53, 4) * 0.6 + _hash(x + 1, y + 1, 55) * 0.4       # what lies down and to the right of this
        v = 1 + int((n - 0.30) / 0.7 * 3.2)
        if d < 0.30:
            v -= 1                                                          # a leaf over a hole is in its own shadow
        return leaf[max(0, min(4, v))]
    img = tile(leaves)
    for (x, y) in ((3, 4), (12, 11)):
        put(img, x, y, GOLD[3]); put(img, x + 1, y, GOLD[2]); put(img, x, y + 1, GOLD[2])
    save(img, 'block/sleep_leaves.png')
    # the sapling
    img = Image.new('RGBA', (N, N), (0, 0, 0, 0))
    rows = """
................
.......dd.......
......dllc......
.....dlLlcc.....
.....dllllc.....
......dccc......
..dd...bB..dd...
.dllc..bB.dllc..
.dlcc..bBbdlcc..
..dc...bBb.dc...
...b...bB.......
...bbbbbB.......
.......bB.......
.......bB.......
.......bB.......
......bbBb......
""".strip('\n').split('\n')
    pal = {'d': leaf[1], 'c': leaf[2], 'l': leaf[3], 'L': leaf[4], 'b': BARK[1], 'B': BARK[3]}
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch in pal:
                img.putpixel((x, y), pal[ch])
    img.putpixel((8, 3), GOLD[3])
    save(img, 'block/sleep_sapling.png')

# ------------------------------------------------------------------ sleep grass
@block
def sleep_grass():
    img = Image.new('RGBA', (N, N), (0, 0, 0, 0))
    blade = cols('34308a', '4a4cac', '6672cc', '8a9ee6', 'b6d2f8')
    # as tall grass is drawn: single blades of different heights, lighter toward the tip, a few leaning
    stems = [(1, 9, 0), (3, 6, 1), (4, 11, 0), (6, 4, -1), (7, 9, 0), (9, 5, 1), (10, 10, 0), (12, 7, -1), (13, 3, 0), (14, 10, 1)]
    for (x0, top_, lean) in stems:
        n = 16 - top_
        for i in range(n):
            y = 15 - i
            x = x0 + (lean if i > n * 0.6 else 0)
            img.putpixel((max(0, min(15, x)), y), blade[min(4, int(i / n * 5))])
    for (x, y) in ((13, 2), (6, 3)):
        img.putpixel((x, y), GOLD[3])                                       # a small bell of light on two of them
    save(img, 'block/sleep_grass.png')

# ------------------------------------------------------------------ what is found in the stone
def _ore(base_seed, ramp, shapes):
    """As ores are drawn: pieces set in the stone, light on their upper left, a dark line of the stone under and to the right."""
    img = _dreamstone(base_seed)
    for (cx, cy, shape) in shapes:
        cells_ = [(cx + dx, cy + dy) for dy, row in enumerate(shape) for dx, ch in enumerate(row) if ch != '.']
        for (x, y) in cells_:
            for dx, dy in ((1, 0), (0, 1), (1, 1)):
                if (x + dx, y + dy) not in cells_:
                    put(img, x + dx, y + dy, DSTONE[0] if (dx + dy) == 1 else mix(DSTONE[0], K, 0.15))
        for dy, row in enumerate(shape):
            for dx, ch in enumerate(row):
                if ch != '.':
                    put(img, cx + dx, cy + dy, ramp[{'h': 3, 'l': 2, 'm': 1, 'd': 0}[ch]])
    return img

@block
def ores():
    gold = cols('c8822e', 'e8a93a', 'ffd966', 'fff6c8')
    save(_ore(11, gold, [(2, 2, ['hl.', 'lmm', '.md']), (9, 1, ['hl', 'md']), (12, 6, ['.hl', 'lmd']), (5, 8, ['hl.', 'lmm', '.md']), (1, 12, ['hl', 'md']),
                         (10, 12, ['hl.', 'lmd'])]), 'block/dream_lode.png')
    teal = cols('1a7a7c', '2eb0a4', '6ee0cc', 'd0fff2')
    save(_ore(23, teal, [(2, 2, ['.h', 'hl', 'lm', 'md']), (6, 3, ['h', 'l', 'm']), (11, 1, ['h.', 'lm', 'md']), (12, 9, ['.h', 'hl', 'lm', 'md']), (9, 11, ['h', 'l', 'm']),
                         (3, 10, ['h.', 'lm', 'md'])]), 'block/onirite_ore.png')

# ------------------------------------------------------------------ glass, glaze and water
@block
def glass():
    def moon(dark):
        # as glass is drawn: a thin frame, clear inside, two short strokes of sheen; the sickle of the moon in one corner is its own
        frame = cols('93a7dc', 'c1cdf0', 'e6ecfb') if not dark else cols('1c2440', '2c3858', '42507a')
        fill = rgb('c8d8fa', 46) if not dark else rgb('1c2644', 218)
        sheen = rgb('ffffff', 200) if not dark else rgb('5a6c98', 235)
        def f(x, y):
            if x == 0 or y == 0:
                return frame[2] if (x, y) != (0, 0) else frame[1]
            if x == N - 1 or y == N - 1:
                return frame[0]
            if (x, y) in ((2, 5), (3, 4), (4, 3), (5, 2), (3, 6), (4, 5)):
                return sheen
            return fill
        img = tile(f)
        moonc = rgb('fff6c8', 235) if not dark else rgb('8a94b8', 240)
        for (x, y) in ((11, 9), (12, 10), (12, 11), (11, 12), (10, 12)):
            img.putpixel((x, y), moonc)
        return img
    save(moon(False), 'block/moon_glass.png'); save(moon(True), 'block/moon_glass_dark.png')
    # glaze: what the paths of a dream are laid of. No tile shows in it: broad soft bands that run on from block to block
    def glaze(ramp, alpha, seed):
        def f(x, y):
            w = math.sin((x + y) * math.pi / 8) * 0.5 + 0.5
            c = flat(ramp, w)
            return (c[0], c[1], c[2], alpha)
        img = tile(f)
        for k in range(2):
            x, y = int(_hash(k, 1, seed + 5) * N), int(_hash(k, 2, seed + 5) * N)
            put(img, x, y, (255, 255, 255, 255))
        return img
    save(glaze(cols('eeb444', 'f6c452', 'fbd060', 'ffdc74', 'ffe890'), 205, 61), 'block/dream_glaze.png')
    save(glaze(cols('a6b6dc', 'b4c2e4', 'c2cfee', 'd0dcf4', 'dee8fa'), 175, 67), 'block/hidden_glaze.png')
    def bridge(x, y):
        # a plank of moonlight: brighter down its middle, a line of silver at each edge
        if y in (0, 15):
            return (255, 255, 255, 235)
        band = cols('aab8e6', 'c2cef2', 'd8e2fa', 'eef2ff')
        k = min(y, 15 - y)
        c = band[min(3, k // 2)]
        return (c[0], c[1], c[2], 150 + min(3, k // 2) * 18)
    img = tile(bridge)
    for (x, y) in ((3, 5), (11, 9)):
        put(img, x, y, (255, 255, 255, 255))
    save(img, 'block/moon_bridge.png')

@block
def water():
    # still water with the sky in it, eight frames: broad ripples drift across it and the stars in it wink
    def frames(ramp, seed, stars, moon):
        F = 8
        img = Image.new('RGBA', (N, N * F), (0, 0, 0, 0))
        for f in range(F):
            for y in range(N):
                for x in range(N):
                    w = wrapnoise(x + f * 2, y, seed, 8) * 0.55 + wrapnoise(x + 16 - f * 2, y + 5, seed + 1, 4) * 0.45
                    img.putpixel((x, y + f * N), flat(ramp, 0.15 + w * 0.7))
            for k in range(stars):
                x, y = int(_hash(k, 1, seed + 3) * N), int(_hash(k, 2, seed + 3) * N)
                on = (f + k * 3) % F
                if on < 4:
                    img.putpixel((x, y + f * N), (255, 255, 255, 255) if on in (1, 2) else ramp[-1])
            if moon:
                for (x, y) in ((6, 3), (7, 3), (5, 4), (5, 5), (6, 6), (7, 6)):
                    xx = (x + (1 if (y + f) % 4 == 0 else 0)) % N          # the moon in it, broken by the ripples
                    img.putpixel((xx, y + f * N), rgb('fff6c8'))
        return img
    import json
    for name, ramp, seed, stars, moon in (('moon_water', cols('9cb0e2', 'a8baea', 'b6c6f0', 'c4d2f6', 'd4e0fc'), 81, 2, True),
                                          ('mirror_water', cols('121c4c', '18265a', '203068', '283c78', '34498a'), 87, 5, False)):
        save(frames(ramp, seed, stars, moon), 'block/%s.png' % name)
        p = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'block', name + '.png.mcmeta')
        json.dump({'animation': {'frametime': 6, 'interpolate': True}}, open(p, 'w'))

# ------------------------------------------------------------------ the older blocks, brought to the same manner
OLD_STONE = {(106, 90, 148, 255), (132, 120, 173, 255), (157, 147, 194, 255), (179, 171, 211, 255), (239, 227, 255, 255)}
OLD_PLANKS = {(157, 143, 192, 255), (191, 176, 222, 255), (205, 191, 232, 255), (220, 207, 240, 255)}
OLD_WOOL = {(223, 229, 242, 255), (242, 245, 251, 255)}
TEX = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures')

def _load(name):
    return Image.open(os.path.join(TEX, 'block', name + '.png')).convert('RGBA')

@block
def rebase():
    """Blocks that were drawn on the old stone, planks or wool get the new ones under what is drawn on them."""
    stone, planks, wool = _load('dreamstone'), _load('sleep_planks'), _load('cloud_wool')
    for name in ('garden_bed_side', 'garden_bed_top', 'lighthouse_hearth', 'lighthouse_hearth_lit', 'plane_cache_side', 'plane_cache_top', 'dream_globe_base', 'order_board_back',
                 'order_board_front', 'rapids_chest_front', 'rapids_chest_side', 'rapids_chest_top', 'sleep_bed_end', 'sleep_bed_head', 'waypost_board', 'whispering_shelf',
                 'workbench_side', 'workbench_top', 'workbench_top_on', 'rain_well', 'riddle_frame', 'first_lectern', 'memory_heart_base', 'moon_dial_top', 'riddle_moon_0',
                 'riddle_moon_1', 'riddle_moon_2', 'riddle_moon_3', 'sleep_bed_foot', 'sleep_bed_side'):
        img = _load(name)
        changed = 0
        for y in range(img.height):
            for x in range(img.width):
                c = img.getpixel((x, y))
                src = stone if c in OLD_STONE else planks if c in OLD_PLANKS else wool if c in OLD_WOOL else None
                if src is not None:
                    img.putpixel((x, y), src.getpixel((x % N, y % N))); changed += 1
        if changed:
            save(img, 'block/%s.png' % name)

def relump(name, seed, share=0.05, count=9):
    """A block whose ground was noise: the same colours, laid in clean lumps; whatever is drawn on that ground stays."""
    img = _load(name)
    px = [img.getpixel((x, y)) for y in range(N) for x in range(N)]
    solid = [c for c in px if c[3] == 255]
    seen = {}
    for c in solid:
        seen[c] = seen.get(c, 0) + 1
    base = sorted([c for c, k in seen.items() if k / max(1, len(solid)) >= share], key=lambda c: c[0] * 0.3 + c[1] * 0.59 + c[2] * 0.11)
    if len(base) < 2:
        return
    ramp = [mix(base[int(i * (len(base) - 1) / 4)], base[min(len(base) - 1, int(i * (len(base) - 1) / 4) + 1)], (i * (len(base) - 1) / 4) % 1) for i in range(5)]
    pts = cells(seed, count, jitter=0.85)
    def lump(x, y):
        a, b = nearest(x + 0.5, y + 0.5, pts)
        v = 0.5 + (a[4] - 0.5) * 0.5
        gap = b[0] - a[0]
        if gap < 0.8:
            v = 0.0 if a[3] < 0 or a[2] < 0 else 0.25
        elif gap < 1.7 and a[3] > 1.0:
            v += 0.25
        return flat(ramp, v)
    bs = set(base)
    for y in range(N):
        for x in range(N):
            if img.getpixel((x, y)) in bs:
                img.putpixel((x, y), lump(x, y))
    save(img, 'block/%s.png' % name)

@block
def relumped():
    for k, name in enumerate(('stone_bed_top', 'stone_bed_side', 'sleep_trap', 'offering_bowl_side', 'offering_bowl_top', None, 'oniric_forge_bottom')):
        if name is None:
            continue
        try:
            relump(name, 101 + k * 7)
        except FileNotFoundError:
            print('no', name)

@block
def cloths():
    # the heart of a memory is wound of thread: a plain weave, over and under, with a stitch of gold here and there
    yarn = cols('6a54b4', '7e68c6', '927ed6', 'a894e2', 'bcaaee')
    def weave(x, y):
        over = ((x // 2) + (y // 2)) % 2 == 0
        if over:
            return yarn[3] if y % 2 == 0 else yarn[2]            # a thread lying across: lit above, shaded below
        return yarn[2] if x % 2 == 0 else yarn[1]                # a thread running down: lit on the left
    top = tile(weave)
    for (x, y) in ((2, 3), (10, 5), (6, 11), (13, 13)):
        put(top, x, y, GOLD[3]); put(top, x + 1, y, GOLD[2])
    save(top, 'block/memory_heart_top.png')
    knot = tile(weave)
    ring = ['..gggg..', '.gG..Gg.', 'gG....Gg', 'g......g', 'g......g', 'gG....Gg', '.gG..Gg.', '..gggg..']
    for yy, row in enumerate(ring):
        for xx, ch in enumerate(row):
            if ch != '.':
                put(knot, 4 + xx, 4 + yy, GOLD[2] if ch == 'g' else GOLD[4])
    for (x, y) in ((7, 7), (8, 8)):
        put(knot, x, y, GOLD[3])
    put(knot, 8, 7, GOLD[4]); put(knot, 7, 8, GOLD[2])
    save(knot, 'block/memory_heart_knot.png')
    # lost rags: a heap of folded cloth, most of it grey with dusk, a few pieces that have kept their colour
    def rags(empty):
        pts = cells(131, 9, jitter=0.9)
        dusk = cols('2c2a44', '3a3856', '4a4868', '5c5a7c')
        kept = {2: cols('1e5a5c', '2a7678', '3a9494', '52b0ac'), 5: cols('6a2438', '8a3048', 'a8425a', 'c05a70'), 7: cols('7a5a1e', '9c7628', 'be9434', 'd8b04a')}
        def f(x, y):
            a, b = nearest(x + 0.5, y + 0.5, pts)
            ramp = dusk if empty or a[1] not in kept else kept[a[1]]
            v = 2
            gap = b[0] - a[0]
            if gap < 0.8:
                v = 0
            elif a[3] > 0.8:
                v = 3                                          # the top of a fold
            elif a[3] < -1.2:
                v = 1
            return ramp[v]
        return tile(f)
    save(rags(False), 'block/lost_rags.png'); save(rags(True), 'block/lost_rags_empty.png')

if __name__ == '__main__':
    for n in (sys.argv[1:] or list(MADE)):
        MADE[n]()
        print('painted', n)
